package com.example.springboot.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

@Data
@TableName("refund")
public class Refund {

    @TableId(type = IdType.AUTO)
    private Integer id;
    
    private Integer orderId;
    private Integer userId;
    private Integer goodsId;
    private String orderNo;
    private String goodsName;
    private Double price;
    private Integer nums;
    private String reason;
    private String detail;
    private String status;
    private String rejectReason;
    private String createTime;
    private String auditTime;
    private Integer auditorId;

    @TableField(exist = false)
    private ChineseMedicine goods;

    @TableField(exist = false)
    private User user;
}