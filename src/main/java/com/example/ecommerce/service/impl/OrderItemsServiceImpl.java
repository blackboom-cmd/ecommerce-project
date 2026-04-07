package com.example.ecommerce.service.impl;

import com.example.ecommerce.entity.OrderItems;
import com.example.ecommerce.mapper.OrderItemsMapper;
import com.example.ecommerce.service.OrderItemsService;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class OrderItemsServiceImpl implements OrderItemsService {

    private OrderItemsMapper mapper;

    public OrderItemsServiceImpl(OrderItemsMapper mapper) {
        this.mapper = mapper;
    }

    @Override
    public List<OrderItems> list(Long orderId) {
        return mapper.selectByOrderId(orderId);
    }
}
