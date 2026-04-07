package com.example.ecommerce.controller;

import com.example.ecommerce.dto.LoginResponse;
import com.example.ecommerce.entity.Users;
import com.example.ecommerce.service.AuthService;
import com.example.ecommerce.util.JwtUtil;
import com.example.ecommerce.vo.Result;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/auth")
@CrossOrigin(origins = "http://localhost:5173", allowCredentials = "true")
public class AuthController {

    private final AuthService authService;
    private final JwtUtil jwtUtil;

    public AuthController(AuthService authService, JwtUtil jwtUtil) {
        this.authService = authService;
        this.jwtUtil = jwtUtil;
    }

    @PostMapping("/login")
    public Result<LoginResponse> login(@RequestBody Users user) {

        Users dbUser = authService.login(user);

        if (dbUser == null) {
            return Result.fail("用户名或密码错误");
        }

        // 生成JWT token
        String token = jwtUtil.generateToken(dbUser.getId(), dbUser.getUsername(), dbUser.getRole());

        // 创建登录响应
        LoginResponse loginResponse = new LoginResponse(
                token,
                dbUser.getId(),
                dbUser.getUsername(),
                dbUser.getRole(),
                dbUser.getEmail(),
                dbUser.getPhone()
        );

        System.out.println("返回数据：" + loginResponse);

        return Result.success(loginResponse);
    }

    @PostMapping("/register")
    public Result<Users> register(@RequestBody Users user) {
        Users registeredUser = authService.register(user);
        registeredUser.setPassword(null);
        return Result.success(registeredUser);
    }
}