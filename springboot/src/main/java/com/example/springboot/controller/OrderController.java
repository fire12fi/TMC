package com.example.springboot.controller;


import com.example.springboot.common.Result;
import com.example.springboot.entity.Order;
import com.example.springboot.entity.User;
import com.example.springboot.service.OrderService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import com.example.springboot.utils.TokenUtils;
import java.util.List;


@CrossOrigin
@RestController
@RequestMapping("/orders")
public class OrderController {

    @Autowired
    private OrderService ordersService;

    // 工具方法：从token获取当前登录用户
    private User getCurrentUser() {
        return TokenUtils.getCurrentUser();
    }

    /**
     * 新增
     */
    @PostMapping("/add")
    public Result add(@RequestBody Order orders) {
        User user = getCurrentUser();

        if (user == null) {
            return Result.error("401", "用户未登录，请先登录");
        }

        // 用户ID以后端 token 为准，防止前端伪造 userId
        orders.setUserId(user.getId());

        ordersService.save(orders);
        return Result.success();
    }

    /**
     * 修改
     */
    @PutMapping("/update")
    public Result update(@RequestBody Order orders){
        ordersService.update(orders);
        return Result.success();
    }

    /**
     * 删除
     */
    @DeleteMapping("/delete")
    public Result delete(@RequestParam Integer id){
        ordersService.remove(id);
        return Result.success();
    }

    /**
     * 管理员查询全部数据
     */
    @GetMapping("/selectAll")
    public Result selectAll(){
        return Result.success(ordersService.selectAll());
    }

    /**
     * 根据ID查询
     */
    @GetMapping("/selectById")
    public Result selectById(@RequestParam Integer id){
        return Result.success(ordersService.selectById(id));
    }

    /**
     * 用户查看自己的订单
     */
    @GetMapping("/selectPage")
    public Result selectPage(
            @RequestParam(defaultValue = "") String name,
            @RequestParam(defaultValue = "") String orderNo,
            @RequestParam Integer pageNum,
            @RequestParam Integer pageSize
    ) {
        // 从 token 获取用户！
        User user = getCurrentUser();

        if (user == null) {
            return Result.error("用户未登录，请先登录");
        }

        Integer userId = user.getId();
        return Result.success(ordersService.selectPage(pageNum, pageSize, name, orderNo, userId));
    }
    /**
     * 【管理端专用】搜索订单（商品名称 + 订单号）
     */
    @GetMapping("/adminSearch")
    public Result adminSearch(
            @RequestParam(defaultValue = "") String name,
            @RequestParam(defaultValue = "") String orderNo
    ) {
        List<Order> list = ordersService.selectAdminSearch(name, orderNo);
        return Result.success(list);
    }
    @PostMapping("/paySuccess")
    public Result paySuccess(@RequestParam("id") Integer id) {
        boolean flag = ordersService.paySuccess(id);
        return flag ? Result.success("支付成功") : Result.error("订单不存在");
    }
}
