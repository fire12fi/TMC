package com.example.springboot.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.example.springboot.entity.ProductComment;
import com.example.springboot.entity.Type;

import java.util.List;

public interface ProductCommentService {

    // 新增
    void save(ProductComment comment);

    // 修改
    void update(ProductComment comment);

    // 删除
    void remove(String id);

    // 查询某个商品的全部
    List<ProductComment> selectByGoodsId(Long id);

    // 查询全部
    List<ProductComment> selectAll();

    // 分页查询
    IPage<ProductComment> selectPage(Integer pageNum, Integer pageSize, String content);
}
