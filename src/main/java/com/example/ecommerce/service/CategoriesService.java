package com.example.ecommerce.service;

import com.example.ecommerce.entity.Categories;

import java.util.List;

public interface CategoriesService {

    void addCategory(Categories category);
    void updateCategory(Categories category);
    void deleteCategory(Long id);
    Categories getCategoryById(Long id);
    List<Categories> getAllCategories();
}
