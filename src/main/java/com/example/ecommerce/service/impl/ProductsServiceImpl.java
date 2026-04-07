package com.example.ecommerce.service.impl;

import com.example.ecommerce.entity.Products;
import com.example.ecommerce.mapper.ProductsMapper;
import com.example.ecommerce.service.ProductsService;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class ProductsServiceImpl implements ProductsService {

    private ProductsMapper productsMapper;

    public ProductsServiceImpl(ProductsMapper productsMapper) {
        this.productsMapper = productsMapper;
    }

    @Override
    public void addProduct(Products product) {
        productsMapper.insertProduct(product);
    }

    @Override
    public void updateProduct(Products product) {
        productsMapper.updateProduct(product);
    }

    @Override
    public void deleteProduct(Long id) {
        productsMapper.deleteProduct(id);
    }

    @Override
    public Products getProductById(Long id) {
        return productsMapper.selectProductById(id);
    }

    @Override
    public List<Products> getAllProducts() {
        return productsMapper.selectAllProducts();
    }

    @Override
    public Map<String, Object> page(int page, int size, String name) {

        int offset = (page - 1) * size;

        List<Products> list = productsMapper.selectPage(offset, size, name);
        int total = productsMapper.count(name);

        Map<String, Object> result = new HashMap<String, Object>();
        result.put("data", list);
        result.put("total", total);

        return result;
    }
}