package com.example.ecommerce.service;

import com.example.ecommerce.entity.Products;

import java.util.List;
import java.util.Map;

public interface ProductsService {

    void addProduct(Products product);
    void updateProduct(Products product);
    void deleteProduct(Long id);
    Products getProductById(Long id);
    List<Products> getAllProducts();
    Map<String, Object> page(int page, int size, String name);
}
