package com.example.ecommerce.service.impl;

import com.example.ecommerce.entity.Categories;
import com.example.ecommerce.mapper.CategoriesMapper;
import com.example.ecommerce.service.CategoriesService;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class CategoriesServiceImpl implements CategoriesService {

    private CategoriesMapper categoriesMapper;

    public CategoriesServiceImpl(CategoriesMapper categoriesMapper) {
        this.categoriesMapper = categoriesMapper;
    }

    @Override
    public void addCategory(Categories category) {
        categoriesMapper.insertCategory(category);
    }

    @Override
    public void updateCategory(Categories category) {
        categoriesMapper.updateCategory(category);
    }

    @Override
    public void deleteCategory(Long id) {
        categoriesMapper.deleteCategory(id);
    }

    @Override
    public Categories getCategoryById(Long id) {
        return categoriesMapper.selectCategoryById(id);
    }

    @Override
    public List<Categories> getAllCategories() {
        return categoriesMapper.selectAllCategories();
    }
}