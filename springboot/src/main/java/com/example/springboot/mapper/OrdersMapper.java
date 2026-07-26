package com.example.springboot.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.example.springboot.entity.Order;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Update;

public interface OrdersMapper extends BaseMapper<Order> {
    // 标记订单为已支付（如果订单未支付）
    // 重复支付不会造成订单状态异常
    //数据库底层悲观锁
    @Update("""
            update orders
            set pay_state = 1, state = '已支付'
            where id = #{id}
              and (pay_state is null or pay_state = 0)
              and state = '待付款'
            """)
    int markPaidIfUnpaid(@Param("id") Integer id);

    // 取消未支付的订单
    @Update("""
        update orders
        set state = '已取消'
        where id = #{id}
          and pay_state = 0
          and state = '待付款'
        """)
    int cancelUnpaidOrder(@Param("id") Integer id);

}
