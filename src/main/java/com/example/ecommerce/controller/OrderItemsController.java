package com.example.ecommerce.controller;

import com.example.ecommerce.entity.OrderItems;
import com.example.ecommerce.service.OrderItemsService;
import com.example.ecommerce.vo.Result;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/order-items")
@CrossOrigin(origins = "http://localhost:5173", allowCredentials = "true")
public class OrderItemsController {

    private final OrderItemsService service;

    public OrderItemsController(OrderItemsService service) {
        this.service = service;
    }

    @GetMapping
    public Result<List<OrderItems>> list(@RequestParam String orderId) {
        if (orderId == null || orderId.trim().isEmpty()) {
            throw new RuntimeException("orderId 不能为空");
        }
        try {
            Long id = Long.parseLong(orderId.trim());
            return Result.success(service.list(id));
        } catch (NumberFormatException e) {
            throw new RuntimeException("orderId 参数格式错误");
        }
    }
}
