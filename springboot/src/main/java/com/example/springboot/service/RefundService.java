package com.example.springboot.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.example.springboot.entity.Refund;

import java.util.List;

public interface RefundService {

    void save(Refund refund);

    void update(Refund refund);

    Refund selectById(Integer id);

    List<Refund> selectByUserId(Integer userId);

    IPage<Refund> selectAdminPage(Integer pageNum, Integer pageSize, String orderNo);

    void audit(Integer id, String status, String rejectReason, Integer auditorId);
}