package com.example.springboot.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.example.springboot.entity.ChineseMedicine;
import com.example.springboot.entity.vo.ChineseMedicineVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Update;
import org.apache.ibatis.annotations.Param;
@Mapper
public interface ChineseMedicineMapper extends BaseMapper<ChineseMedicine> {

    /**
     * 下单之后自动原子扣减库存：
     * 只有当库存 >= 购买数量时，才允许扣减。
     * affectedRows = 1 表示扣减成功。
     * affectedRows = 0 表示库存不足或商品不存在。
     */
    @Update("""
            update chinese_medicine
            set store = store - #{nums},
                sales = ifnull(sales, 0) + #{nums}
            where id = #{goodsId}
              and store >= #{nums}
            """)
    int decreaseStock(@Param("goodsId") Integer goodsId,
                      @Param("nums") Integer nums);
    //归还超时的订单
    @Update("""
        update chinese_medicine
        set store = store + #{nums},
            sales = ifnull(sales, 0) - #{nums}
        where id = #{goodsId}
        """)
    int increaseStock(@Param("goodsId") Integer goodsId,
                      @Param("nums") Integer nums);
}