package com.example.springboot.service.impl;

import cn.hutool.core.date.DateUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.springboot.common.Result;
import com.example.springboot.entity.ChineseMedicine;
import com.example.springboot.entity.Collect;
import com.example.springboot.entity.User;
import com.example.springboot.exception.ServiceException;
import com.example.springboot.mapper.ChineseMedicineMapper;
import com.example.springboot.mapper.CollectMapper;
import com.example.springboot.mapper.UserMapper;
import com.example.springboot.service.ChineseMedicineService;
import com.example.springboot.service.CollectService;
import com.example.springboot.utils.TokenUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Objects;

@Service
public class CollectServiceImpl implements CollectService {

    @Autowired
    private CollectMapper collectMapper;

    @Autowired
    private ChineseMedicineMapper chineseMedicineMapper;

    @Autowired
    private UserMapper userMapper;

    @Autowired
    private ChineseMedicineService chineseMedicineService;



    @Override
    public void save(Collect collect) {
        Integer userId = TokenUtils.getCurrentUser().getId();
        Integer medicineId = collect.getGoodsId(); // 你的collect表中存的是中药材ID（字段名goodsId可后续改）

        // 1. 校验中药材ID
        if (medicineId == null || medicineId <= 0) {
            throw new ServiceException("400", "中药材ID不能为空且必须为正整数");
        }

        // 2. 查询是否已收藏
        LambdaQueryWrapper<Collect> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(Collect::getUserId, userId)
                .eq(Collect::getGoodsId, medicineId);
        Collect one = collectMapper.selectOne(queryWrapper);

        // 3. 已收藏 → 删除记录 + 直接更新中药材收藏状态（内联逻辑，无独立方法）
        if (Objects.nonNull(one)) {
            collectMapper.delete(queryWrapper);

            // ===== 直接内联：更新中药材表 is_collect = 0（取消收藏）=====
            try {
                ChineseMedicine chineseMedicine = new ChineseMedicine();
                chineseMedicine.setId(medicineId);
                chineseMedicine.setIsCollect(0); // 取消收藏
                chineseMedicineService.update(chineseMedicine);
            } catch (Exception e) {
                System.err.println("取消收藏时更新中药材状态异常：" + e.getMessage());
            }
            // ==========================================================

            throw new ServiceException("201", "已取消收藏");
        }

        // 4. 未收藏 → 插入记录 + 直接更新中药材收藏状态（内联逻辑）
        collect.setUserId(userId);
        collect.setTime(DateUtil.now());
        collectMapper.insert(collect);

        // ===== 直接内联：更新中药材表 is_collect = 1（收藏）=====
        try {
            ChineseMedicine chineseMedicine = new ChineseMedicine();
            chineseMedicine.setId(medicineId);
            chineseMedicine.setIsCollect(1); // 收藏
            chineseMedicineService.update(chineseMedicine);
        } catch (Exception e) {
            System.err.println("收藏时更新中药材状态异常：" + e.getMessage());
        }
        // =======================================================
    }

    @Override
    public void update(Collect collect) {
        collectMapper.updateById(collect);
    }

    @Override
    public void remove(Integer goodsId) { // 关键1：参数名改为goodsId（匹配前端传的商品ID）
        if (goodsId == null || goodsId <= 0) {
            throw new ServiceException("400", "中药材ID不能为空且必须为正整数");
        }

        Integer userId = TokenUtils.getCurrentUser().getId();
        LambdaQueryWrapper<Collect> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(Collect::getUserId, userId)
                .eq(Collect::getGoodsId, goodsId);
        collectMapper.delete(queryWrapper);

        // 调用统一的更新方法，传String类型"0"
        updateMedicineCollectStatus(goodsId, 0);
    }
    @Override
    public void removeById(Integer id) {
        collectMapper.deleteById(id);
    }
    // 新增独立方法：统一更新中药材收藏状态
    private void updateMedicineCollectStatus(Integer medicineId, Integer status) {
        try {
            ChineseMedicine medicine = new ChineseMedicine();
            medicine.setId(medicineId);
            medicine.setIsCollect(status); // 确保是String类型

            boolean success = chineseMedicineService.update(medicine);
        } catch (Exception e) {
            System.err.println("更新中药材收藏状态失败：" + e.getMessage());
            e.printStackTrace();
        }
    }


    @Override
    public List<Collect> selectAll() {
        return collectMapper.selectList(null);
    }

    @Override
    public Collect selectById(Integer id) {
        return collectMapper.selectById(id);
    }

    @Override
    public IPage<Collect> selectPage(Integer pageNum, Integer pageSize, String name) {
        Page<Collect> page = new Page<>(pageNum, pageSize);

        Page<Collect> collectPage = collectMapper.selectPage(page, null);
        collectPage.getRecords().stream().forEach(collect -> {
            User user = userMapper.selectById(collect.getUserId());
            collect.setUserName(Objects.nonNull(user) ? user.getName() : "未知用户");

            ChineseMedicine goods = chineseMedicineMapper.selectById(collect.getGoodsId());
            collect.setGoodsName(Objects.nonNull(goods) ? goods.getName() : "未知商品");
        });
        return collectPage;
    }

    @Override
    public List<Collect> myCollect() {
        // 1. 获取当前登录用户ID
        Integer userId = TokenUtils.getCurrentUser().getId();

        // 2. 查询该用户的所有收藏记录
        LambdaQueryWrapper<Collect> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Collect::getUserId, userId)
                .orderByDesc(Collect::getTime); // 按收藏时间倒序
        // 核心修改：用 collectMapper.selectList 替代 collectService.list
        List<Collect> collectList = collectMapper.selectList(wrapper);

        // 3. 关键：给每条收藏记录关联中药材信息，封装到goods字段
        for (Collect collect : collectList) {
            Integer goodsId = collect.getGoodsId();
            // 查询中药材详情（包含cover、name、price、content等字段）
            ChineseMedicine goods = chineseMedicineService.selectById(goodsId);
            // 把中药材信息设置到收藏记录的goods属性中
            collect.setChineseMedicine(goods);
        }

        // 4. 返回包含goods字段的收藏数据
        return collectList;
    }

}
