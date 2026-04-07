package com.example.ecommerce.controller;

import com.example.ecommerce.entity.Products;
import com.example.ecommerce.service.ProductsService;
import com.example.ecommerce.vo.Result;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/products")
@CrossOrigin(origins = "http://localhost:5173", allowCredentials = "true")
public class ProductsController {

    private final ProductsService productsService;

    public ProductsController(ProductsService productsService) {
        this.productsService = productsService;
    }

    // 查询所有商品
    @GetMapping
    public Result<List<Products>> listProducts() {
        return Result.success(productsService.getAllProducts());
    }

    // 根据ID查询商品
    @GetMapping("/{id}")
    public Result<Products> getProduct(@PathVariable Long id) {
        return Result.success(productsService.getProductById(id));
    }

    // 新增商品
    @PostMapping
    public Result<Void> createProduct(@RequestBody Products product) {
        productsService.addProduct(product);
        return Result.success(null);
    }

    // 修改商品
    @PutMapping
    public Result<Void> updateProduct(@RequestBody Products product) {
        productsService.updateProduct(product);
        return Result.success(null);
    }

    // 删除商品
    @DeleteMapping("/{id}")
    public Result<Void> deleteProduct(@PathVariable Long id) {
        productsService.deleteProduct(id);
        return Result.success(null);
    }

    // 分页查询
    @GetMapping("/page")
    public Map<String, Object> page(
            @RequestParam String page,
            @RequestParam String size,
            @RequestParam(required = false) String name
    ) {
        int pageNum, sizeNum;
        try {
            pageNum = Integer.parseInt(page.trim());
            sizeNum = Integer.parseInt(size.trim());
        } catch (NumberFormatException e) {
            throw new RuntimeException("page或size参数格式错误");
        }
        if (pageNum < 1) pageNum = 1;
        if (sizeNum < 1) sizeNum = 10;
        if (sizeNum > 100) sizeNum = 100; // 限制最大分页大小
        return productsService.page(pageNum, sizeNum, name);
    }
}