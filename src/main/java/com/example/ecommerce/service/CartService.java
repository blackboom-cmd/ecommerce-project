package com.example.ecommerce.service;

import com.example.ecommerce.entity.Cart;

import java.util.List;

public interface CartService {

    void add(Cart cart);

    List<Cart> list(Long userId);

    void update(Cart cart);

    void delete(Long id);

    List<Cart> listAll();
}