package com.example.springboot.controller;

import com.example.springboot.common.Result;
import com.example.springboot.entity.User;
import com.example.springboot.mapper.CollectMapper;
import com.example.springboot.mapper.OrdersMapper;
import com.example.springboot.mapper.OrdersMapper;
import com.example.springboot.mapper.TypeMapper;
import com.example.springboot.service.IUserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.Map;

/**
 * 数据统计控制器
 */
@RestController
@RequestMapping("/statistics")
public class StatisticsController {

    @Autowired
    private IUserService userService;

    @Autowired
    private OrdersMapper orderMapper;

    @Autowired
    private TypeMapper typeMapper;

    @Autowired
    private CollectMapper collectMapper;

    /**
     * 获取概览统计数据
     */
    @GetMapping("/overview")
    public Result overview() {
        Map<String, Object> data = new HashMap<>();
        
        // 用户总数
        data.put("userCount", userService.count());
        
        // 商品分类数
        data.put("typeCount", typeMapper.selectCount(null));
        
        // 订单总数
        data.put("orderCount", orderMapper.selectCount(null));
        
        // 收藏总数
        data.put("collectCount", collectMapper.selectCount(null));
        
        return Result.success(data);
    }

    /**
     * 获取用户角色分布
     */
    @GetMapping("/userRole")
    public Result userRole() {
        Map<String, Object> data = new HashMap<>();
        data.put("admin", userService.count(new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<User>().eq(User::getRole, "ADMIN")));
        data.put("doctor", userService.count(new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<User>().eq(User::getRole, "DOCTOR")));
        data.put("user", userService.count(new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<User>().eq(User::getRole, "USER")));
        return Result.success(data);
    }

    /**
     * 获取月度订单统计
     */
    @GetMapping("/orderByMonth")
    public Result orderByMonth() {
        Map<String, Object> data = new HashMap<>();
        // 查询当前年份1-12月的订单数量
        java.time.LocalDate now = java.time.LocalDate.now();
        int year = now.getYear();
        
        for (int month = 1; month <= 12; month++) {
            String monthStr = String.format("%04d-%02d", year, month);
            // 统计当月订单数
            long count = orderMapper.selectCount(new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<com.example.springboot.entity.Order>()
                .like(com.example.springboot.entity.Order::getTime, monthStr));
            data.put("month" + month, count);
        }
        
        return Result.success(data);
    }
}
