package com.example.springboot.service.impl;

import cn.hutool.core.date.DateUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.springboot.entity.ChineseMedicine;
import com.example.springboot.entity.Refund;
import com.example.springboot.entity.User;
import com.example.springboot.mapper.ChineseMedicineMapper;
import com.example.springboot.mapper.RefundMapper;
import com.example.springboot.mapper.UserMapper;
import com.example.springboot.service.RefundService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class RefundServiceImpl implements RefundService {

    @Autowired
    private RefundMapper refundMapper;

    @Autowired
    private ChineseMedicineMapper chineseMedicineMapper;

    @Autowired
    private UserMapper userMapper;

    @Override
    public void save(Refund refund) {
        refund.setStatus("PENDING");
        refund.setCreateTime(DateUtil.now());
        refundMapper.insert(refund);
    }

    @Override
    public void update(Refund refund) {
        refundMapper.updateById(refund);
    }

    @Override
    public Refund selectById(Integer id) {
        return refundMapper.selectById(id);
    }

    @Override
    public List<Refund> selectByUserId(Integer userId) {
        LambdaQueryWrapper<Refund> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(Refund::getUserId, userId);
        queryWrapper.orderByDesc(Refund::getCreateTime);
        List<Refund> list = refundMapper.selectList(queryWrapper);
        list.forEach(refund -> {
            refund.setGoods(chineseMedicineMapper.selectById(refund.getGoodsId()));
            refund.setUser(userMapper.selectById(refund.getUserId()));
        });
        return list;
    }

    @Override
    public IPage<Refund> selectAdminPage(Integer pageNum, Integer pageSize, String orderNo) {
        Page<Refund> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<Refund> queryWrapper = new LambdaQueryWrapper<>();
        
        if (orderNo != null && !orderNo.isEmpty()) {
            queryWrapper.like(Refund::getOrderNo, orderNo);
        }
        
        queryWrapper.orderByDesc(Refund::getCreateTime);
        Page<Refund> refundPage = refundMapper.selectPage(page, queryWrapper);
        
        refundPage.getRecords().forEach(refund -> {
            refund.setGoods(chineseMedicineMapper.selectById(refund.getGoodsId()));
            refund.setUser(userMapper.selectById(refund.getUserId()));
        });
        
        return refundPage;
    }

    @Override
    public void audit(Integer id, String status, String rejectReason, Integer auditorId) {
        Refund refund = refundMapper.selectById(id);
        if (refund != null) {
            refund.setStatus(status);
            refund.setRejectReason(rejectReason);
            refund.setAuditTime(DateUtil.now());
            refund.setAuditorId(auditorId);
            refundMapper.updateById(refund);
            
            if ("APPROVED".equals(status)) {
                ChineseMedicine goods = chineseMedicineMapper.selectById(refund.getGoodsId());
                if (goods != null) {
                    goods.setStore(goods.getStore() + refund.getNums());
                    chineseMedicineMapper.updateById(goods);
                }
            }
        }
    }
}