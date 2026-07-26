package com.example.springboot.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.example.springboot.entity.Consult;

import java.util.List;

public interface ConsultService{
    // 提交咨询
    boolean add(Consult consult);

    // 查询某个用户的咨询
    List<Consult> getMyList(Integer userId);

    // 查询所有咨询（给药师看）
    List<Consult> getAllList();

    // 药师回复
    boolean reply(Integer id, String reply);

    // 删除咨询
    boolean deleteById(Integer id);

    // 检查用户是否有针对某药品的已回复咨询
    boolean hasApprovedConsult(Integer userId, Integer goodsId);
}




