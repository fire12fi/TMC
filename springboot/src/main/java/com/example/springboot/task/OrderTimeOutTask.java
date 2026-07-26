package com.example.springboot.task;

import cn.hutool.core.date.DateUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.example.springboot.entity.Order;
import com.example.springboot.mapper.OrdersMapper;
import com.example.springboot.service.OrderTimeOutService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class OrderTimeOutTask {

    @Autowired
    private OrdersMapper ordersMapper;

    @Autowired
    private OrderTimeOutService orderTimeoutService;

    @Scheduled(fixedDelay = 60000)
    public void cancelTimeoutOrders() {
        String timeoutTime = DateUtil.offsetMinute(DateUtil.date(), -30).toString();

        List<Order> orders = ordersMapper.selectList(
                new LambdaQueryWrapper<Order>()
                        .eq(Order::getPayState, 0)
                        .eq(Order::getState, "待付款")
                        .lt(Order::getTime, timeoutTime)
                        .last("LIMIT 100")
        );

        for (Order order : orders) {
            orderTimeoutService.cancelTimeoutOrder(order);
        }
    }
}
