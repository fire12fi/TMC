package com.example.springboot.entity;


import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serializable;

/**
 * 中药商品表
 * @TableName chinese_medicine
 */
@Data
@TableName("chinese_medicine")
public class ChineseMedicine  implements Serializable {

    /**
     * 主键ID
     */
    @TableId(type= IdType.AUTO)
    private Integer id;

    private String name;
    private String effect;
    private String content;
    private String cover;
    private Double price;
    private Integer store;
    private String origin;
    private Integer userId;
    private String createDate;
    private Integer typeId;
    private String state;
    private Integer sales;
    // 新增字段：关键是@TableField注解，指定数据库字段名
    @TableField("marketing_content")
    private String marketingContent;


    // 其他原有字段（如 name、price、stock 等）
    @TableField("is_collect")
    private Integer isCollect; // 新增：对应数据库的 is_collect 字段

    @TableField("is_prescription")
    private Integer isPrescription; // 是否为处方药：0=否，1=是

    // 生成 getter/setter 方法（必须！）
    public Integer getIsCollect() {
        return isCollect;
    }
    public void setIsCollect(Integer isCollect) {
        this.isCollect = isCollect;
    }

    public Integer getIsPrescription() {
        return isPrescription;
    }
    public void setIsPrescription(Integer isPrescription) {
        this.isPrescription = isPrescription;
    }

    public String getMarketingContent() {
        return marketingContent;
    }

    public void setMarketingContent(String marketingContent) {
        this.marketingContent = marketingContent;
    }


    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getEffect() {
        return effect;
    }

    public void setEffect(String effect) {
        this.effect = effect;
    }

    public String getContent() {
        return content;
    }

    public void setContent(String content) {
        this.content = content;
    }

    public String getCover() {
        return cover;
    }

    public void setCover(String cover) {
        this.cover = cover;
    }

    public Double getPrice() {
        return price;
    }

    public void setPrice(Double price) {
        this.price = price;
    }

    public Integer getStore() {
        return store;
    }

    public void setStore(Integer store) {
        this.store = store;
    }

    public String getOrigin() {
        return origin;
    }

    public void setOrigin(String origin) {
        this.origin = origin;
    }

    public Integer getUserId() {
        return userId;
    }

    public void setUserId(Integer userId) {
        this.userId = userId;
    }

    public String getCreateDate() {
        return createDate;
    }

    public void setCreateDate(String createDate) {
        this.createDate = createDate;
    }

    public Integer getTypeId() {
        return typeId;
    }

    public void setTypeId(Integer typeId) {
        this.typeId = typeId;
    }

    public String getState() {
        return state;
    }

    public void setState(String state) {
        this.state = state;
    }

    public Integer getSales() {
        return sales;
    }

    public void setSales(Integer sales) {
        this.sales = sales;
    }
}
