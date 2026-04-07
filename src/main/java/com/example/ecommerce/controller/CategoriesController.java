package com.example.ecommerce.controller;

import com.example.ecommerce.entity.Categories;
import com.example.ecommerce.service.CategoriesService;
import com.example.ecommerce.vo.Result;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/categories")
@CrossOrigin(origins = "http://localhost:5173", allowCredentials = "true")
public class CategoriesController {

    private final CategoriesService categoriesService;

    public CategoriesController(CategoriesService categoriesService) {
        this.categoriesService = categoriesService;
    }

    // 查询所有分类
    @GetMapping
    public Result<List<Categories>> listCategories() {
        return Result.success(categoriesService.getAllCategories());
    }

    // 根据ID查询分类
    @GetMapping("/{id}")
    public Result<Categories> getCategory(@PathVariable Long id) {
        return Result.success(categoriesService.getCategoryById(id));
    }

    // 新增分类
    @PostMapping
    public Result<Void> createCategory(@RequestBody Categories category) {
        categoriesService.addCategory(category);
        return Result.success(null);
    }

    // 修改分类
    @PutMapping
    public Result<Void> updateCategory(@RequestBody Categories category) {
        categoriesService.updateCategory(category);
        return Result.success(null);
    }

    // 删除分类
    @DeleteMapping("/{id}")
    public Result<Void> deleteCategory(@PathVariable Long id) {
        categoriesService.deleteCategory(id);
        return Result.success(null);
    }
}