package com.example.springboot.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.example.springboot.common.Result;
import com.example.springboot.entity.Order;
import com.example.springboot.entity.Refund;
import com.example.springboot.entity.User;
import com.example.springboot.exception.ServiceException;
import com.example.springboot.mapper.OrdersMapper;
import com.example.springboot.service.RefundService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@CrossOrigin
@RestController
@RequestMapping("/refund")
public class RefundController {

    @Autowired
    private RefundService refundService;

    @Autowired
    private OrdersMapper ordersMapper;

    private User getCurrentUser(HttpServletRequest request) {
        String token = request.getHeader("token");
        if (token == null) return null;
        User user = (User) request.getSession().getAttribute("user");
        return user;
    }

    @PostMapping("/apply")
    public Result apply(@RequestBody Refund refund, HttpServletRequest request) {
        User user = getCurrentUser(request);
        if (user == null) {
            return Result.error("用户未登录");
        }

        Order order = ordersMapper.selectById(refund.getOrderId());
        if (order == null) {
            return Result.error("订单不存在");
        }

        if (!order.getUserId().equals(user.getId())) {
            return Result.error("无权操作此订单");
        }

        if (order.getPayState() != 1) {
            return Result.error("未支付订单不能申请退货");
        }

        refund.setUserId(user.getId());
        refund.setOrderNo(order.getOrderNo());
        refund.setGoodsId(order.getGoodsId());
        refund.setGoodsName(order.getName());
        refund.setPrice(order.getPrice());
        refund.setNums(order.getNums());

        refundService.save(refund);
        return Result.success("申请提交成功，等待审核");
    }

    @GetMapping("/my")
    public Result getMyRefunds(HttpServletRequest request) {
        User user = getCurrentUser(request);
        if (user == null) {
            return Result.error("用户未登录");
        }
        List<Refund> list = refundService.selectByUserId(user.getId());
        return Result.success(list);
    }

    @GetMapping("/admin/page")
    public Result adminPage(
            @RequestParam(defaultValue = "") String orderNo,
            @RequestParam Integer pageNum,
            @RequestParam Integer pageSize
    ) {
        IPage<Refund> page = refundService.selectAdminPage(pageNum, pageSize, orderNo);
        return Result.success(page);
    }

    @PostMapping("/audit")
    public Result audit(@RequestBody Map<String, Object> params) {
        Integer id = (Integer) params.get("id");
        String status = (String) params.get("status");
        String rejectReason = (String) params.get("rejectReason");
        Integer auditorId = (Integer) params.get("auditorId");

        if (!"APPROVED".equals(status) && !"REJECTED".equals(status)) {
            return Result.error("无效的审核状态");
        }

        if ("REJECTED".equals(status) && (rejectReason == null || rejectReason.trim().isEmpty())) {
            return Result.error("拒绝时请填写拒绝原因");
        }

        refundService.audit(id, status, rejectReason, auditorId);
        return "APPROVED".equals(status) ? Result.success("审核通过") : Result.success("已拒绝");
    }
}