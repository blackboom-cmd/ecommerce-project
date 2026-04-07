package com.example.ecommerce.service.impl;

import com.example.ecommerce.entity.Users;
import com.example.ecommerce.mapper.AuthMapper;
import com.example.ecommerce.mapper.UsersMapper;
import com.example.ecommerce.service.AuthService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.sql.Timestamp;
import java.time.LocalDateTime;

@Service
public class AuthServiceImpl implements AuthService {

    private final AuthMapper authMapper;
    private final UsersMapper usersMapper;
    private final PasswordEncoder passwordEncoder;

    public AuthServiceImpl(AuthMapper authMapper, UsersMapper usersMapper, PasswordEncoder passwordEncoder) {
        this.authMapper = authMapper;
        this.usersMapper = usersMapper;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public Users login(Users user) {
        // 根据用户名查询用户
        Users dbUser = authMapper.selectUserByUsername(user.getUsername());
        if (dbUser == null) {
            return null;
        }

        // 验证密码（兼容明文密码和加密密码）
        String rawPassword = user.getPassword();
        String dbPassword = dbUser.getPassword();

        if (dbPassword.startsWith("$2a$") || dbPassword.startsWith("$2b$") || dbPassword.startsWith("$2y$")) {
            // 密码已加密，使用BCrypt验证
            if (!passwordEncoder.matches(rawPassword, dbPassword)) {
                return null;
            }
        } else {
            // 明文密码，直接比较
            if (!rawPassword.equals(dbPassword)) {
                return null;
            }
            // 如果是旧明文密码，可以在这里加密更新（可选）
            // String encodedPassword = passwordEncoder.encode(rawPassword);
            // dbUser.setPassword(encodedPassword);
            // usersMapper.updatePassword(dbUser.getId(), encodedPassword);
        }

        return dbUser;
    }

    @Override
    public boolean verifyPassword(String rawPassword, String encodedPassword) {
        return passwordEncoder.matches(rawPassword, encodedPassword);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Users register(Users user) {
        // 检查用户名是否已存在
        Users existing = authMapper.selectUserByUsername(user.getUsername());
        if (existing != null) {
            throw new RuntimeException("用户名已存在");
        }

        // 设置默认角色和创建时间
        if (user.getRole() == null || user.getRole().trim().isEmpty()) {
            user.setRole("USER");
        }
        user.setCreateTime(Timestamp.valueOf(LocalDateTime.now()));

        // 加密密码
        String rawPassword = user.getPassword();
        String encodedPassword = passwordEncoder.encode(rawPassword);
        user.setPassword(encodedPassword);

        // 插入用户
        usersMapper.insertUser(user);

        // 返回用户信息（不包含密码）
        Users newUser = new Users();
        newUser.setId(user.getId());
        newUser.setUsername(user.getUsername());
        newUser.setEmail(user.getEmail());
        newUser.setPhone(user.getPhone());
        newUser.setRole(user.getRole());
        newUser.setCreateTime(user.getCreateTime());
        return newUser;
    }
}