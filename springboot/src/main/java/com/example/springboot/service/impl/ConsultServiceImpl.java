package com.example.springboot.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.example.springboot.entity.Consult;
import com.example.springboot.mapper.ConsultMapper;
import com.example.springboot.service.ConsultService;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class ConsultServiceImpl extends ServiceImpl<ConsultMapper, Consult> implements ConsultService {

    @Override
    public boolean add(Consult consult) {
        return save(consult);
    }

    @Override
    public List<Consult> getMyList(Integer userId) {
        QueryWrapper<Consult> wrapper = new QueryWrapper<>();
        wrapper.eq("user_id", userId);
        wrapper.orderByDesc("id");
        return list(wrapper);
    }

    @Override
    public List<Consult> getAllList() {
        QueryWrapper<Consult> wrapper = new QueryWrapper<>();
        wrapper.orderByDesc("id");
        return list(wrapper);
    }

    @Override
    public boolean reply(Integer id, String reply) {
        Consult consult = getById(id);
        if (consult == null) return false;
        consult.setReply(reply);
        return updateById(consult);
    }
    @Override
    public boolean deleteById(Integer id) {
        return removeById(id);
    }

    @Override
    public boolean hasApprovedConsult(Integer userId, Integer goodsId) {
        QueryWrapper<Consult> wrapper = new QueryWrapper<>();
        wrapper.eq("user_id", userId);
        wrapper.eq("goods_id", goodsId);
        wrapper.isNotNull("reply");
        return count(wrapper) > 0;
    }
}
