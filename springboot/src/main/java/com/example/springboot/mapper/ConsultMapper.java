package com.example.springboot.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.example.springboot.entity.Consult;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface ConsultMapper extends BaseMapper<Consult> {
}
