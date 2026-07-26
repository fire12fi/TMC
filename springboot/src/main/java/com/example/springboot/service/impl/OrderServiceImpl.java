package com.example.springboot.service.impl;

import cn.hutool.core.date.DateUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.springboot.entity.ChineseMedicine;
import com.example.springboot.entity.Order;
import com.example.springboot.entity.Refund;
import com.example.springboot.entity.User;
import com.example.springboot.exception.ServiceException;
import com.example.springboot.mapper.ChineseMedicineMapper;
import com.example.springboot.mapper.OrdersMapper;
import com.example.springboot.mapper.RefundMapper;
import com.example.springboot.mapper.UserMapper;
import com.example.springboot.service.OrderService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cache.Cache;
import org.springframework.cache.CacheManager;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.concurrent.TimeUnit;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
public class OrderServiceImpl implements OrderService {

    @Autowired
    private OrdersMapper ordersMapper;

    @Autowired
    private ChineseMedicineMapper chineseMedicineMapper;

    @Autowired
    private UserMapper userMapper;

    @Autowired
    private RefundMapper refundMapper;

    @Autowired
    private CacheManager cacheManager;

    @Autowired
    private StringRedisTemplate stringRedisTemplate;

    /***
     * 库存扣减后，更新缓存
     * @param goodsId
     */
    private void clearGoodsCacheAfterStockChanged(Integer goodsId) {
        // 删除商品详情缓存
        Cache goodsDetailCache = cacheManager.getCache("goodsDetail");
        if (goodsDetailCache != null) {
            goodsDetailCache.evict(goodsId);
        }

        // 删除商品分页缓存
        Cache goodsPageCache = cacheManager.getCache("goodsPage");
        if (goodsPageCache != null) {
            goodsPageCache.clear();
        }

        // 删除热销/新品榜缓存，因为销量变了
        Cache goodsRankCache = cacheManager.getCache("goodsRank");
        if (goodsRankCache != null) {
            goodsRankCache.clear();
        }
    }

    /**
     * 构建下单防重复提交 key
     * key 设计：
     * 用户id + 商品id + 购买数量
     * 同一个用户，在短时间内，对同一个商品提交同样数量的下单请求，只允许成功一次。
     */
    private String buildOrderSubmitKey(Order orders) {
        return "tmc:order:submit:"
                + orders.getUserId() + ":"
                + orders.getGoodsId() + ":"
                + orders.getNums();
    }

    /**
     * 检查是否重复提交
     * setIfAbsent 的含义：
     * 如果 Redis 里没有这个 key，就写入成功，返回 true；
     * 如果 Redis 里已经有这个 key，说明短时间内提交过，返回 false。
     */
    private void checkRepeatSubmit(Order orders) {
        String key = buildOrderSubmitKey(orders);

        Boolean success = stringRedisTemplate.opsForValue()
                .setIfAbsent(key, "1", 3, TimeUnit.SECONDS);

        if (!Boolean.TRUE.equals(success)) {
            throw new ServiceException("请勿重复提交订单");
        }
    }


    /***
     * 生成订单方法，只要出现异常，就回滚事务
     * @param orders
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void save(Order orders) {

        if (orders == null) {
            throw new ServiceException("201", "订单信息不能为空");
        }

        if (orders.getGoodsId() == null) {
            throw new ServiceException("201", "商品ID不能为空");
        }

        if (orders.getNums() == null || orders.getNums() <= 0) {
            throw new ServiceException("201", "购买数量必须大于0");
        }
        // 防止用户短时间内重复点击下单
        checkRepeatSubmit(orders);

        // 1. 查询商品，主要用于判断商品是否存在，以及从数据库拿商品名称和价格
        ChineseMedicine goods = chineseMedicineMapper.selectById(orders.getGoodsId());
        if (goods == null) {
            throw new ServiceException("201", "商品不存在");
        }

        // 2. 原子扣库存，这是防止并发超卖的核心
        int affectedRows = chineseMedicineMapper.decreaseStock(orders.getGoodsId(), orders.getNums());
        if (affectedRows == 0) {
            throw new ServiceException("201", goods.getName() + "库存不足");
        }

        // 3. 订单价格和商品名以后端数据库为准，不能完全相信前端传来的数据
        orders.setName(goods.getName());
        orders.setPrice(goods.getPrice());

        // 4. 生成更安全的订单号，避免高并发时订单号重复
        orders.setOrderNo(generateOrderNo());

        // 5. 设置下单时间
        orders.setTime(DateUtil.now());

        // 6. 默认未支付
        if (orders.getPayState() == null) {
            orders.setPayState(0);
            orders.setState("待付款");
        }

        // 7. 插入订单
        ordersMapper.insert(orders);

        // 下单扣库存后，删除商品相关缓存，避免前端看到旧库存
        clearGoodsCacheAfterStockChanged(orders.getGoodsId());
    }

    private String generateOrderNo() {
        return "TMC" + System.currentTimeMillis()
                + UUID.randomUUID().toString().replace("-", "").substring(0, 8).toUpperCase();
    }

    @Override
    public void update(Order orders) {
        ordersMapper.updateById(orders);
    }

    @Override
    public void remove(Integer id) {
        ordersMapper.deleteById(id);
    }
    //查询所有订单
    @Override
    public List<Order> selectAll() {
        return ordersMapper.selectList(null);
    }

    @Override
    public Order selectById(Integer id) {
        return ordersMapper.selectById(id);
    }
    //用户分页查询订单
    @Override
    public IPage<Order> selectPage(Integer pageNum, Integer pageSize, String name, String orderNo, Integer userId) {
        Page<Order> page = new Page<>(pageNum, pageSize);

        LambdaQueryWrapper<Order> queryWrapper = new LambdaQueryWrapper<>();


        // 只查当前登录用户自己的订单
        queryWrapper.eq(Order::getUserId, userId);

        // 商品名/订单号搜索
        if (name != null && !name.isEmpty()) {
            queryWrapper.like(Order::getName, name);
        }
        if (orderNo != null && !orderNo.isEmpty()) {
            queryWrapper.like(Order::getOrderNo, orderNo);
        }

        Page<Order> ordersPage = ordersMapper.selectPage(page, queryWrapper);

//        ordersPage.getRecords().forEach(order -> {
//            order.setGoods(chineseMedicineMapper.selectById(order.getGoodsId()));
//            order.setUser(userMapper.selectById(order.getUserId()));
//            // 查询退货信息（按创建时间倒序，取最新的一条）
//            List<Refund> refundList = refundMapper.selectList(new LambdaQueryWrapper<Refund>()
//                    .eq(Refund::getOrderId, order.getId())
//                    .orderByDesc(Refund::getCreateTime));
//            if (refundList != null && !refundList.isEmpty()) {
//                Refund refund = refundList.get(0);
//                order.setRefundStatus(refund.getStatus());
//                order.setRefundReason(refund.getReason());
//                order.setRefundRejectReason(refund.getRejectReason());
//            }
//        });

       // 取出分页里当前页的订单集合
        List<Order> records = ordersPage.getRecords();

        if (records == null || records.isEmpty()) {
            return ordersPage;
        }

        // 1. 收集商品ID、用户ID、订单ID
        List<Integer> goodsIds = records.stream()
                .map(Order::getGoodsId)
                .filter(Objects::nonNull)
                .distinct()
                .collect(Collectors.toList());

        List<Integer> userIds = records.stream()
                .map(Order::getUserId)
                .filter(Objects::nonNull)
                .distinct()
                .collect(Collectors.toList());

        List<Integer> orderIds = records.stream()
                .map(Order::getId)
                .filter(Objects::nonNull)
                .distinct()
                .collect(Collectors.toList());

        // 2. 批量查商品
        Map<Integer, ChineseMedicine> goodsMap = goodsIds.isEmpty()
                ? Collections.emptyMap()
                : chineseMedicineMapper.selectBatchIds(goodsIds).stream()
                .collect(Collectors.toMap(ChineseMedicine::getId, Function.identity()));

        // 3. 批量查用户
        Map<Integer, User> userMap = userIds.isEmpty()
                ? Collections.emptyMap()
                : userMapper.selectBatchIds(userIds).stream()
                .collect(Collectors.toMap(User::getId, Function.identity()));

        // 4. 批量查退款，按创建时间倒序，保留每个订单最新的一条退款记录
        List<Refund> refundList = orderIds.isEmpty()
                ? Collections.emptyList()
                : refundMapper.selectList(new LambdaQueryWrapper<Refund>()
                .in(Refund::getOrderId, orderIds)
                .orderByDesc(Refund::getCreateTime));

        Map<Integer, Refund> refundMap = refundList.stream()
                .collect(Collectors.toMap(
                        Refund::getOrderId,
                        Function.identity(),
                        (oldValue, newValue) -> oldValue
                ));

       // 5. 组装数据
        records.forEach(order -> {
            order.setGoods(goodsMap.get(order.getGoodsId()));
            order.setUser(userMap.get(order.getUserId()));

            Refund refund = refundMap.get(order.getId());
            if (refund != null) {
                order.setRefundStatus(refund.getStatus());
                order.setRefundReason(refund.getReason());
                order.setRefundRejectReason(refund.getRejectReason());
            }
        });

        return ordersPage;
    }

    @Override
    public List<Order> selectAdminSearch(String name, String orderNo) {
        QueryWrapper<Order> wrapper = new QueryWrapper<>();

        if (!name.isEmpty()) {
            wrapper.like("name", name);
        }

        if (!orderNo.isEmpty()) {
            wrapper.eq("order_no", orderNo);
        }

        wrapper.orderByDesc("time");

        return ordersMapper.selectList(wrapper);
    }

    /***
     * 保证多次支付都不会造成订单状态异常
     * @param id
     * @return
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean paySuccess(Integer id) {
        Order order = ordersMapper.selectById(id);
        if (order == null) {
            return false;
        }
    // 检查订单是否已经支付
        if (order.getPayState() != null && order.getPayState() == 1 &&  "已支付".equals(order.getState())) {
            return true;
        }
        ordersMapper.markPaidIfUnpaid(id);
        return true;
    }
}
