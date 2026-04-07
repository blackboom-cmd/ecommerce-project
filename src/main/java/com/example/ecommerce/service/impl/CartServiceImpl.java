package com.example.ecommerce.service.impl;

import com.example.ecommerce.entity.Cart;
import com.example.ecommerce.mapper.CartMapper;
import com.example.ecommerce.service.CartService;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class CartServiceImpl implements CartService {

    private CartMapper cartMapper;

    public CartServiceImpl(CartMapper cartMapper) {
        this.cartMapper = cartMapper;
    }

    @Override
    public void add(Cart cart) {
        if (cart.getUserId() == null) {
            throw new RuntimeException("userId 不能为空");
        }
        if (cart.getQuantity() == null || cart.getQuantity() < 1) {
            cart.setQuantity(1);
        }
        Cart existing = cartMapper.selectByUserIdAndProductId(cart.getUserId(), cart.getProductId());
        if (existing != null) {
            existing.setQuantity(existing.getQuantity() + cart.getQuantity());
            cartMapper.updateQuantity(existing);
        } else {
            cartMapper.insert(cart);
        }
    }

    @Override
    public List<Cart> list(Long userId) {
        return cartMapper.selectByUserId(userId);
    }

    @Override
    public void update(Cart cart) {
        cartMapper.updateQuantity(cart);
    }

    @Override
    public void delete(Long id) {
        cartMapper.deleteById(id);
    }

    @Override
    public List<Cart> listAll() {
        return cartMapper.selectAll();
    }
}