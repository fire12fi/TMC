package com.example.springboot.service.impl;

import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.CollectionUtils;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.springboot.entity.ChineseMedicine;
import com.example.springboot.entity.Type;
import com.example.springboot.entity.User;
import com.example.springboot.entity.vo.ChineseMedicineVO;
import com.example.springboot.mapper.ChineseMedicineMapper;

import com.example.springboot.mapper.CollectMapper;
import com.example.springboot.mapper.TypeMapper;
import com.example.springboot.mapper.UserMapper;
import com.example.springboot.service.ChineseMedicineService;
import com.example.springboot.service.TypeService;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.cache.annotation.Caching;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

/**
 * 中药商品Service实现类（和TypeServiceImpl风格完全一致）
 */
@Service
public class ChineseMedicineServiceImpl implements ChineseMedicineService {


    @Autowired
    private ChineseMedicineMapper chineseMedicineMapper;




    @Autowired
    private TypeService typeService;

    @Autowired
    private TypeMapper typeMapper;

    @Autowired
    private UserMapper userMapper;



    /**
     * 新增中药
     */
    @Override
    @Caching(evict = {
            @CacheEvict(value = "goodsPage", allEntries = true),
            @CacheEvict(value = "goodsRank", allEntries = true)
    })
    public void save(ChineseMedicine chineseMedicine) {
        chineseMedicineMapper.insert(chineseMedicine);
    }

    /**
     * 修改中药信息
     *
     * @return
     */
    @Override
    @Caching(evict = {
            @CacheEvict(value = "goodsDetail", key = "#chineseMedicine.id", condition = "#chineseMedicine.id != null"),
            @CacheEvict(value = "goodsPage", allEntries = true),
            @CacheEvict(value = "goodsRank", allEntries = true)
    })
    public boolean update(ChineseMedicine chineseMedicine) {
        int rows = chineseMedicineMapper.updateById(chineseMedicine);
        return rows > 0;
    }

    /**
     * 删除中药
     */
    @Override
    @Caching(evict = {
            @CacheEvict(value = "goodsDetail", key = "#id"),
            @CacheEvict(value = "goodsPage", allEntries = true),
            @CacheEvict(value = "goodsRank", allEntries = true)
    })
    public void remove(Integer id) {
        chineseMedicineMapper.deleteById(id);
    }

    /**
     * 查询全部中药数据
     */
    @Override
    @Cacheable(value = "goods", key = "'selectAll'")
    public List<ChineseMedicine> selectAll() {
        return chineseMedicineMapper.selectList(null);
    }

    /**
     * 根据ID查询中药数据
     */
    @Override
    @Cacheable(value = "goodsDetail", key = "#id", unless = "#result == null")
    public ChineseMedicine selectById(Integer id) {

        System.out.println("【Redis缓存未命中，正在查询MySQL商品详情】商品id = " + id);
        // 构造查询条件，显式指定要查询的字段（包含marketing_content和isPrescription）
        LambdaQueryWrapper<ChineseMedicine> wrapper = new LambdaQueryWrapper<>();
        wrapper.select(
                ChineseMedicine::getId,
                ChineseMedicine::getName,
                ChineseMedicine::getCover,
                ChineseMedicine::getStore,
                ChineseMedicine::getOrigin,
                ChineseMedicine::getPrice,
                ChineseMedicine::getSales,
                ChineseMedicine::getCreateDate,
                ChineseMedicine::getMarketingContent,  // 新增：查询营销详情字段
                ChineseMedicine::getContent,
                ChineseMedicine::getIsCollect,
                ChineseMedicine::getIsPrescription  // 新增：处方药标识字段
        ).eq(ChineseMedicine::getId, id);

        return chineseMedicineMapper.selectOne(wrapper);
    }

    /**
     * 分页查询全部商品
     */
    @Override
    @Cacheable(value = "goods", key = "'selectPage:' + #pageNum + ':' + #pageSize + ':' + #name")
    public IPage<ChineseMedicineVO> selectPage(Integer pageNum, Integer pageSize, String name) {
        // 1. 构建分页对象
        Page<ChineseMedicine> page = new Page<>(pageNum, pageSize);

        // 2. 构建查询条件：指定查询字段（包含typeId）
        LambdaQueryWrapper<ChineseMedicine> queryWrapper = Wrappers.lambdaQuery();
        if (name != null && !name.trim().isEmpty()) {
            queryWrapper.like(ChineseMedicine::getName, name);
        }
        queryWrapper.select(ChineseMedicine::getId,
                ChineseMedicine::getName,
                ChineseMedicine::getContent,
                ChineseMedicine::getOrigin,
                ChineseMedicine::getPrice,
                ChineseMedicine::getCreateDate,
                ChineseMedicine::getEffect,
                ChineseMedicine::getStore,
                ChineseMedicine::getState,
                ChineseMedicine::getSales,
                ChineseMedicine::getCover,
                ChineseMedicine::getTypeId); // 分类ID必须查

        // 3. 执行分页查询
        IPage<ChineseMedicine> medicinePage = chineseMedicineMapper.selectPage(page, queryWrapper);
        List<ChineseMedicine> medicineList = medicinePage.getRecords();

        // ========== 核心适配：基于你的TypeService.selectById实现批量查询 ==========
        // 声明为final，满足lambda语法规则（引用不可变）
        final Map<Integer, String> typeIdToNameMap = new HashMap<>();

        if (!CollectionUtils.isEmpty(medicineList)) {
            // 提取所有非空的分类ID
            Set<Integer> typeIds = medicineList.stream()
                    .map(ChineseMedicine::getTypeId)
                    .filter(Objects::nonNull)
                    .collect(Collectors.toSet());

            // 基于你的自定义selectById方法，遍历查询分类名称
            if (!CollectionUtils.isEmpty(typeIds)) {
                for (Integer typeId : typeIds) {
                    // 调用你自定义的TypeService.selectById
                    Type type = typeService.selectById(typeId);
                    // 填充Map：ID→名称（无则设为"未知分类"）
                    if (type != null) {
                        typeIdToNameMap.put(typeId, type.getName());
                    } else {
                        typeIdToNameMap.put(typeId, "未知分类");
                    }
                }
            }
        }

        // 4. 转换为VO对象（lambda引用final的typeIdToNameMap，无报错）
        IPage<ChineseMedicineVO> voPage = new Page<>(pageNum, pageSize);
        BeanUtils.copyProperties(medicinePage, voPage);

        List<ChineseMedicineVO> voList = medicineList.stream()
                .map(medicine -> {
                    ChineseMedicineVO vo = new ChineseMedicineVO();
                    BeanUtils.copyProperties(medicine, vo);

                    // 赋值分类名称（无类型错误，无爆红）
                    Integer typeId = medicine.getTypeId();
                    String typeName = typeId != null
                            ? typeIdToNameMap.getOrDefault(typeId, "未知分类")
                            : "未知分类";
                    vo.setTypeName(typeName);

                    return vo;
                })
                .collect(Collectors.toList());
        voPage.setRecords(voList);

        // 5. 返回VO分页对象
        return voPage;
    }

    // 实现 times() 方法
    @Override
    @Cacheable(value = "goodsRank", key = "'newest'")
    public List<ChineseMedicine> times() {
        LambdaQueryWrapper<ChineseMedicine> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.orderByDesc(ChineseMedicine::getCreateDate)
                .last("LIMIT 4");
        return chineseMedicineMapper.selectList(queryWrapper);
    }

    // 实现 sales() 方法
    @Override
    @Cacheable(value = "goodsRank", key = "'sales'")
    public List<ChineseMedicine> sales() {
        LambdaQueryWrapper<ChineseMedicine> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.orderByDesc(ChineseMedicine::getSales)
                .last("LIMIT 4");
        return chineseMedicineMapper.selectList(queryWrapper);
    }

    /***
     * 分页查询商品类型
     * @param pageNum
     * @param pageSize
     * @param name
     * @param typeId
     * @return
     */
    @Override
    @Cacheable(
            value = "goodsPage",
            key = "'type:' + #typeId + ':page:' + #pageNum + ':' + #pageSize + ':' + (#name == null ? '' : #name)"
    )
    public Page<ChineseMedicineVO> selectPageType(Integer pageNum, Integer pageSize, String name, Integer typeId) {
        // 1. 构建原实体的分页对象（Page<ChineseMedicine>），因为 Mapper 只认原实体
        Page<ChineseMedicine> originalPage = new Page<>(pageNum, pageSize);

        // 2. 构建查询条件（针对原实体 ChineseMedicine）
        LambdaQueryWrapper<ChineseMedicine> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.like(StrUtil.isNotBlank(name), ChineseMedicine::getName, name);
        queryWrapper.eq(typeId != 0, ChineseMedicine::getTypeId, typeId);

        // 3. 执行分页查询（返回 Page<ChineseMedicine>，而非 VO）
        chineseMedicineMapper.selectPage(originalPage, queryWrapper);

        // 4. 构建 VO 分页对象，复制分页元数据（总条数、当前页等）
        Page<ChineseMedicineVO> goodsPage = new Page<>();
        goodsPage.setCurrent(originalPage.getCurrent()); // 当前页
        goodsPage.setSize(originalPage.getSize());       // 每页条数
        goodsPage.setTotal(originalPage.getTotal());     // 总条数
        goodsPage.setPages(originalPage.getPages());     // 总页数

        // 5. 转换原实体列表为 VO 列表，并补充 typeName/userName
        List<ChineseMedicineVO> voList = originalPage.getRecords().stream()
                .map(goods -> {
                    // 新建 VO 对象
                    ChineseMedicineVO vo = new ChineseMedicineVO();
                    // 复制原实体的所有字段（id/name/typeId/userId 等）
                    BeanUtils.copyProperties(goods, vo);

                    // 错误修正1：用 typeId（而非 typeName）查询类型名称
                    Type type = typeMapper.selectById(goods.getTypeId());
                    vo.setTypeName(Objects.nonNull(type) ? type.getName() : "未知类型");

                    // 错误修正2：用 userId（而非 userName）查询用户名
                    User user = userMapper.selectById(goods.getUserId());
                    vo.setUserName(Objects.nonNull(user) ? user.getName() : "未知用户");

                    return vo;
                })
                .collect(Collectors.toList());

        // 6. 将转换后的 VO 列表设置到分页对象中
        goodsPage.setRecords(voList);

        return goodsPage;
    }

    @Override
    public Map<Integer, String> getMedicineNamesByIds(Collection<Integer> ids) {
        if (ids == null || ids.isEmpty()) {
            return Collections.emptyMap();
        }
        // 使用 Mapper 的 selectBatchIds（最稳妥）
        List<ChineseMedicine> medicines = chineseMedicineMapper.selectBatchIds(ids);
        return medicines.stream()
                .collect(Collectors.toMap(
                        ChineseMedicine::getId,
                        m -> m.getName() != null ? m.getName() : "未知",
                        (a, b) -> a
                ));
    }

}