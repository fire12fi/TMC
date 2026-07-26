package com.example.springboot.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.example.springboot.entity.ProductComment;
import com.example.springboot.entity.User;
import com.example.springboot.mapper.ProductCommentMapper;
import com.example.springboot.mapper.UserMapper;
import com.example.springboot.service.ProductCommentService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
@Service
public class ProductCommentServiceImpl implements ProductCommentService {
    @Autowired
    private UserMapper userMapper;
    @Autowired
    private ProductCommentMapper productCommentMapper;

    @Override
    public void save(ProductComment comment) {
        productCommentMapper.insert(comment);
    }

    @Override
    public void update(ProductComment comment) {
        productCommentMapper.updateById(comment);
    }

    @Override
    public void remove(String id) {
        productCommentMapper.deleteById(Long.parseLong(id));
    }

    @Override
    public List<ProductComment> selectByGoodsId(Long goodsId) {
        // 1. 查询该商品的评价
        QueryWrapper<ProductComment> wrapper = new QueryWrapper<>();
        wrapper.eq("goods_id", goodsId);
        wrapper.orderByDesc("create_time");
        List<ProductComment> list = productCommentMapper.selectList(wrapper);

        // 2. 循环设置用户名（临时设置，不存库）
        for (ProductComment comment : list) {
            // 根据评价里的 user_id 查询对应用户
            User user = userMapper.selectById(comment.getUserId());

            if (user != null) {
                // 把用户名 set 给 comment 的 userName 字段
                comment.setUserName(user.getName());
            }

            // 3. 处理匿名：没有值就设为 0
            if (comment.getAnonymous() == null) {
                comment.setAnonymous(0);
            }
        }

        return list;
    }


    @Override
    public List<ProductComment> selectAll() {
        return productCommentMapper.selectList(null);
    }

    @Override
    public IPage<ProductComment> selectPage(Integer pageNum, Integer pageSize, String content) {
        return null;
    }
}
