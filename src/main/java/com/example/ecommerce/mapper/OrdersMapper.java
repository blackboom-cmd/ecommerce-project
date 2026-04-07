package com.example.ecommerce.mapper;

import com.example.ecommerce.entity.Orders;
import org.apache.ibatis.annotations.*;

import java.util.List;

@Mapper
public interface OrdersMapper {

    @Insert("INSERT INTO orders(user_id, total_price, status, create_time) " +
            "VALUES(#{userId}, #{totalPrice}, #{status}, NOW())")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    void insert(Orders orders);

    @Select("SELECT id, user_id AS userId, total_price AS totalPrice, status, create_time AS createTime " +
            "FROM orders WHERE user_id = #{userId} ORDER BY create_time DESC")
    List<Orders> selectByUserId(Long userId);

    @Select("SELECT id, user_id AS userId, total_price AS totalPrice, status, create_time AS createTime " +
            "FROM orders WHERE id = #{id}")
    Orders selectById(Long id);

    @Update("UPDATE orders SET status = #{status} WHERE id = #{id}")
    void updateStatus(Orders orders);
}
