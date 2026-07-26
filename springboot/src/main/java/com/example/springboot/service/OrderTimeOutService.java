package com.example.springboot.service;

import com.example.springboot.entity.Order;
import com.example.springboot.mapper.ChineseMedicineMapper;
import com.example.springboot.mapper.OrdersMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class OrderTimeOutService {
    @Autowired
    private OrdersMapper ordersMapper;

    @Autowired
    private ChineseMedicineMapper chineseMedicineMapper;

    @Transactional(rollbackFor = Exception.class)
    public void cancelTimeoutOrder(Order order) {
        int rows = ordersMapper.cancelUnpaidOrder(order.getId());
        if (rows == 0) {
            return;
        }

        chineseMedicineMapper.increaseStock(order.getGoodsId(), order.getNums());
    }
}
