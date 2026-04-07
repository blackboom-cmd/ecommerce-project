package com.example.ecommerce.mapper;

import com.example.ecommerce.entity.Products;
import org.apache.ibatis.annotations.*;

import java.util.List;

@Mapper
public interface ProductsMapper {

    // 新增商品
    @Insert("INSERT INTO products(name, description, price, stock, category_id, image_url, create_time) " +
            "VALUES(#{name}, #{description}, #{price}, #{stock}, #{categoryId}, #{imageUrl}, #{createTime})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    void insertProduct(Products product);

    // 修改商品
    @Update("UPDATE products SET name=#{name}, description=#{description}, price=#{price}, stock=#{stock}, " +
            "category_id=#{categoryId}, image_url=#{imageUrl} WHERE id=#{id}")
    void updateProduct(Products product);

    // 删除商品
    @Delete("DELETE FROM products WHERE id=#{id}")
    void deleteProduct(Long id);

    // 根据ID查询商品
    @Select("SELECT id, name, description, price, stock, category_id AS categoryId, " +
            "image_url AS imageUrl, create_time AS createTime FROM products WHERE id=#{id}")
    Products selectProductById(Long id);

    // 查询所有商品
    @Select("SELECT id, name, description, price, stock, category_id AS categoryId, " +
            "image_url AS imageUrl, create_time AS createTime FROM products")
    List<Products> selectAllProducts();

    // 分页查询
    @Select({
            "<script>",
            "SELECT id, name, description, price, stock,",
            "category_id AS categoryId,",
            "image_url AS imageUrl,",
            "create_time AS createTime",
            "FROM products",
            "<where>",
            "1=1",
            "<if test='name != null and name.trim() != \"\"'>",
            "AND name LIKE CONCAT('%', #{name}, '%')",
            "</if>",
            "</where>",
            "LIMIT #{offset}, #{size}",
            "</script>"
    })
    List<Products> selectPage(@Param("offset") int offset,
                              @Param("size") int size,
                              @Param("name") String name);

    @Select({
            "<script>",
            "SELECT COUNT(*) FROM products",
            "<where>",
            "1=1",
            "<if test='name != null and name.trim() != \"\"'>",
            "AND name LIKE CONCAT('%', #{name}, '%')",
            "</if>",
            "</where>",
            "</script>"
    })
    int count(@Param("name") String name);

    @Update("UPDATE products SET stock = stock - #{quantity} WHERE id = #{id} AND stock >= #{quantity}")
    int decreaseStock(@Param("id") Long id, @Param("quantity") Integer quantity);

    @Update("UPDATE products SET stock = stock + #{quantity} WHERE id = #{id}")
    int increaseStock(@Param("id") Long id, @Param("quantity") Integer quantity);
}