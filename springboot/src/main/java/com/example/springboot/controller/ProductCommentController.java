package com.example.springboot.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.example.springboot.common.Result;
import com.example.springboot.entity.Order;
import com.example.springboot.entity.ProductComment;
import com.example.springboot.entity.User;
import com.example.springboot.service.OrderService;
import com.example.springboot.service.ProductCommentService;
import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;


@CrossOrigin
@RestController
@RequestMapping("/comments")
public class ProductCommentController {

    @Resource
    private ProductCommentService commentService;

    // 新增
    @PostMapping("/add")
    public Result add(@RequestBody ProductComment comment) {
        commentService.save(comment);
        return Result.success();
    }

    // 修改
    @PutMapping("/update")
    public Result update(@RequestBody ProductComment comment) {
        commentService.update(comment);
        return Result.success();
    }

    // 删除
    @DeleteMapping("/delete")
    public Result delete(@RequestParam String id) {
        commentService.remove(id);
        return Result.success();
    }

    // 管理员查询全部评价
    @GetMapping("/all")
    public Result all() {
        return Result.success(commentService.selectAll());
    }




    // 查询某个商品的全部评价
    @GetMapping("/list")
    public Result list(@RequestParam Long goodsId) {
        List<ProductComment> list = commentService.selectByGoodsId(goodsId);
        return Result.success(list);
    }

    // 分页查询
    @GetMapping("/page")
    public Result page(@RequestParam Integer pageNum,
                       @RequestParam Integer pageSize,
                       @RequestParam(required = false) String content) {
        IPage<ProductComment> page = commentService.selectPage(pageNum, pageSize, content);
        return Result.success(page);
    }
}


