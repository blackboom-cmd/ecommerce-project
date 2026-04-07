package com.example.ecommerce.controller;

import com.example.ecommerce.entity.Users;
import com.example.ecommerce.service.UsersService;
import com.example.ecommerce.vo.Result;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import java.util.ArrayList;
import java.util.List;

@RestController
@RequestMapping("/users")
@CrossOrigin(origins = "http://localhost:5173", allowCredentials = "true")
public class UsersController {

    private final UsersService usersService;

    public UsersController(UsersService usersService) {
        this.usersService = usersService;
    }

    // 查询用户列表（权限隔离）
    @GetMapping
    public Result<List<Users>> listUsers(HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        String userRole = (String) request.getAttribute("userRole");

        if (userId == null || userRole == null) {
            throw new RuntimeException("未登录");
        }

        // 管理员：返回所有用户
        if ("ADMIN".equals(userRole)) {
            return Result.success(usersService.getAllUsers());
        }

        // 普通用户：只返回自己的信息
        Users currentUser = usersService.getUserById(userId);
        if (currentUser == null) {
            throw new RuntimeException("用户不存在");
        }

        List<Users> singleUserList = new ArrayList<>();
        singleUserList.add(currentUser);
        return Result.success(singleUserList);
    }

    // 根据ID查询用户（权限校验）
    @GetMapping("/{id}")
    public Result<Users> getUser(@PathVariable String id, HttpServletRequest request) {
        Long currentUserId = (Long) request.getAttribute("userId");
        String currentUserRole = (String) request.getAttribute("userRole");

        if (currentUserId == null || currentUserRole == null) {
            throw new RuntimeException("未登录");
        }

        try {
            Long userId = Long.parseLong(id.trim());

            // 权限检查：管理员可以查看任何用户，普通用户只能查看自己
            if (!"ADMIN".equals(currentUserRole) && !currentUserId.equals(userId)) {
                throw new RuntimeException("无权查看其他用户信息");
            }

            return Result.success(usersService.getUserById(userId));
        } catch (NumberFormatException e) {
            throw new RuntimeException("用户ID格式错误");
        }
    }

    // 新增用户（仅管理员）
    @PostMapping
    public Result<Void> createUser(@RequestBody Users user, HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        String userRole = (String) request.getAttribute("userRole");

        if (userId == null || userRole == null) {
            throw new RuntimeException("未登录");
        }

        if (!"ADMIN".equals(userRole)) {
            throw new RuntimeException("无权创建用户");
        }

        usersService.addUser(user);
        return Result.success(null);
    }

    // 修改用户（权限校验）
    @PutMapping
    public Result<Void> updateUser(@RequestBody Users user, HttpServletRequest request) {
        Long currentUserId = (Long) request.getAttribute("userId");
        String currentUserRole = (String) request.getAttribute("userRole");

        if (currentUserId == null || currentUserRole == null) {
            throw new RuntimeException("未登录");
        }

        // 管理员可以修改任何用户，普通用户只能修改自己
        if (!"ADMIN".equals(currentUserRole) && !currentUserId.equals(user.getId())) {
            throw new RuntimeException("无权修改其他用户信息");
        }

        usersService.updateUser(user);
        return Result.success(null);
    }

    // 删除用户（仅管理员）
    @DeleteMapping("/{id}")
    public Result<Void> deleteUser(@PathVariable String id, HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        String userRole = (String) request.getAttribute("userRole");

        if (userId == null || userRole == null) {
            throw new RuntimeException("未登录");
        }

        if (!"ADMIN".equals(userRole)) {
            throw new RuntimeException("无权删除用户");
        }

        try {
            Long targetUserId = Long.parseLong(id.trim());
            usersService.deleteUser(targetUserId);
            return Result.success(null);
        } catch (NumberFormatException e) {
            throw new RuntimeException("用户ID格式错误");
        }
    }

}