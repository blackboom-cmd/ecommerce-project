package com.example.ecommerce.mapper;

import com.example.ecommerce.entity.OrderItems;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface OrderItemsMapper {

    @Insert("INSERT INTO order_items(order_id, product_id, quantity, price) " +
            "VALUES(#{orderId}, #{productId}, #{quantity}, #{price})")
    void insert(OrderItems item);

    @Select("SELECT id, order_id AS orderId, product_id AS productId, quantity, price " +
            "FROM order_items WHERE order_id = #{orderId}")
    List<OrderItems> selectByOrderId(Long orderId);
}
