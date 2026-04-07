package com.example.ecommerce.mapper;

import com.example.ecommerce.entity.Cart;
import org.apache.ibatis.annotations.*;

import java.util.List;

@Mapper
public interface CartMapper {

    @Insert("INSERT INTO cart(product_id, quantity, user_id, create_time) " +
            "VALUES(#{productId}, #{quantity}, #{userId}, NOW())")
    void insert(Cart cart);

    @Select("SELECT id, product_id AS productId, quantity, user_id AS userId, create_time AS createTime " +
            "FROM cart WHERE user_id = #{userId}")
    List<Cart> selectByUserId(Long userId);

    @Select("SELECT id, product_id AS productId, quantity, user_id AS userId, create_time AS createTime " +
            "FROM cart WHERE user_id = #{userId} AND product_id = #{productId}")
    Cart selectByUserIdAndProductId(@Param("userId") Long userId, @Param("productId") Long productId);

    @Update("UPDATE cart SET quantity = #{quantity} WHERE id = #{id}")
    void updateQuantity(Cart cart);

    @Delete("DELETE FROM cart WHERE id = #{id}")
    void deleteById(Long id);

    @Delete("DELETE FROM cart WHERE user_id = #{userId}")
    int deleteByUserId(Long userId);

    @Select("SELECT id, product_id AS productId, quantity, user_id AS userId, create_time AS createTime FROM cart")
    List<Cart> selectAll();
}