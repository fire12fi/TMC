package com.example.springboot.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.example.springboot.entity.Order;

import java.util.List;

public interface OrderService {

    /**
     * 新增
     */
    void save(Order orders);

    /**
     * 修改
     */
    void update(Order orders);

    /**
     * 删除
     */
    void remove(Integer id);

    /**
     * 查询全部数据
     */
    List<Order> selectAll();

    /**
     * 根据ID查询
     */
    Order selectById(Integer id);

    /**
     * 分页查询
     */
    IPage<Order> selectPage(Integer pageNum, Integer pageSize, String name, String orderNo,Integer userId);

    List<Order> selectAdminSearch(String name, String orderNo);

    /***
     * 支付成功接口
     * @param id
     * @return
     */
    boolean paySuccess(Integer id);
}
