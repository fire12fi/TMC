package com.example.springboot.entity.vo;


import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serializable;

/**
 * 返回给前端
 * @TableName chinese_medicine
 */
@Data
@TableName("chinese_medicine")
public class ChineseMedicineVO implements Serializable {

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
    private String createDate;
    //分类
    private String typeName;
    private String userName;
    private String state;
    private Integer sales;
    // 新增字段：关键是@TableField注解，指定数据库字段名
    @TableField("marketing_content")
    private String marketingContent;
    // 其他原有字段（如 name、price、stock 等）
    @TableField("is_collect")
    private Integer isCollect; // 新增：对应数据库的 is_collect 字段

    // 生成 getter/setter 方法（必须！）
    public Integer getIsCollect() {
        return isCollect;
    }
    public void setIsCollect(Integer isCollect) {
        this.isCollect = isCollect;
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

    public String getCreateDate() {
        return createDate;
    }

    public void setCreateDate(String createDate) {
        this.createDate = createDate;
    }

    public String getTypeName() {
        return typeName;
    }

    public void setTypeName(String typeName) {
        this.typeName = typeName;
    }

    public String getUserName() {
        return userName;
    }

    public void setUserName(String userName) {
        this.userName = userName;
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
