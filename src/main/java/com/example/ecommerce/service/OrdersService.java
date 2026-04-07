package com.example.ecommerce.service;

import com.example.ecommerce.entity.Orders;

import java.util.List;

public interface OrdersService {

    Orders create(Orders orders);

    List<Orders> list(Long userId);

    Orders getById(Long id);

    void update(Orders orders);

    void payOrder(Long id);

    void cancelOrder(Long id);

    void shipOrder(Long id);

    void completeOrder(Long id);
}
