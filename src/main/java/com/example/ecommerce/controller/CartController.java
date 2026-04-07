package com.example.ecommerce.controller;

import com.example.ecommerce.entity.Cart;
import com.example.ecommerce.entity.Users;
import com.example.ecommerce.service.CartService;
import com.example.ecommerce.vo.Result;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import java.util.List;

@RestController
@RequestMapping("/cart")
@CrossOrigin(origins = "http://localhost:5173", allowCredentials = "true")
public class CartController {

    private final CartService cartService;

    public CartController(CartService cartService) {
        this.cartService = cartService;
    }

    @PostMapping
    public Result<Void> add(@RequestBody Cart cart, HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        if (userId != null) {
            cart.setUserId(userId);
        }
        cartService.add(cart);
        return Result.success(null);
    }

    @GetMapping
    public Result<List<Cart>> list(@RequestParam(required = false) String userId, HttpServletRequest request) {
        Long uid = (Long) request.getAttribute("userId");

        // 如果request中没有用户ID，则尝试从请求参数中获取
        if (uid == null && userId != null && !userId.trim().isEmpty()) {
            try {
                uid = Long.parseLong(userId.trim());
            } catch (NumberFormatException e) {
                throw new RuntimeException("userId 参数格式错误");
            }
        }
        if (uid == null) {
            throw new RuntimeException("未登录或缺少 userId");
        }
        return Result.success(cartService.list(uid));
    }

    @PutMapping
    public Result<Void> update(@RequestBody Cart cart) {
        cartService.update(cart);
        return Result.success(null);
    }

    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        cartService.delete(id);
        return Result.success(null);
    }

    @GetMapping("/all")
    public Result<List<Cart>> listAll() {
        return Result.success(cartService.listAll());
    }
}