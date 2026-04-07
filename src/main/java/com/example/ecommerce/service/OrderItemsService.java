package com.example.ecommerce.service;

import com.example.ecommerce.entity.OrderItems;

import java.util.List;

public interface OrderItemsService {

    List<OrderItems> list(Long orderId);
}
