package com.example.ecommerce.mapper;

import com.example.ecommerce.entity.Categories;
import org.apache.ibatis.annotations.*;

import java.util.List;

@Mapper
public interface CategoriesMapper {

    // 新增分类
    @Insert("INSERT INTO categories(name, parent_id, create_time) " +
            "VALUES(#{name}, #{parentId}, #{createTime})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    void insertCategory(Categories category);

    // 修改分类
    @Update("UPDATE categories SET name=#{name}, parent_id=#{parentId} WHERE id=#{id}")
    void updateCategory(Categories category);

    // 删除分类
    @Delete("DELETE FROM categories WHERE id=#{id}")
    void deleteCategory(Long id);

    // 根据ID查询分类
    @Select("SELECT id, name, parent_id AS parentId, create_time AS createTime " +
            "FROM categories WHERE id=#{id}")
    Categories selectCategoryById(Long id);

    // 查询所有分类
    @Select("SELECT id, name, parent_id AS parentId, create_time AS createTime FROM categories")
    List<Categories> selectAllCategories();
}