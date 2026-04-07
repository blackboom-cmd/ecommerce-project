package com.example.ecommerce.service;

import com.example.ecommerce.entity.Users;

public interface AuthService {

    /**
     * 登录验证（明文密码验证，兼容旧数据）
     */
    Users login(Users user);

    /**
     * 注册用户（密码加密存储）
     */
    Users register(Users user);

    /**
     * 验证用户密码（密码加密验证）
     */
    boolean verifyPassword(String rawPassword, String encodedPassword);

}
