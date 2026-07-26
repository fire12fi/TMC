package com.example.springboot.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.springboot.entity.ChineseMedicine;
import com.example.springboot.entity.vo.ChineseMedicineVO;

import java.util.Collection;
import java.util.List;
import java.util.Map;

/**
 * 中药商品Service接口（和TypeService风格完全一致）
 */
public interface ChineseMedicineService {

    /**
     * 新增中药
     */
    void save(ChineseMedicine chineseMedicine);

    /**
     * 修改中药信息
     *
     * @return
     */
    boolean update(ChineseMedicine chineseMedicine);

    /**
     * 删除中药
     */
    void remove(Integer id);

    /**
     * 查询全部中药数据
     */
    List<ChineseMedicine> selectAll();

    /**
     * 根据ID查询中药数据
     */
    ChineseMedicine selectById(Integer id);

    /**
     * 分页查询中药数据（支持名称模糊查询）
     */
    IPage<ChineseMedicineVO> selectPage(Integer pageNum, Integer pageSize, String name);


    List<ChineseMedicine> times();

    List<ChineseMedicine> sales();

    // 新增：分页查询（带名称/类型筛选）方法声明
    Page<ChineseMedicineVO> selectPageType(Integer pageNum, Integer pageSize, String name, Integer typeId);

    // 根据id批量查询中药名称返回给前端
    Map<Integer, String> getMedicineNamesByIds(Collection<Integer> ids);


}