package com.example.ecommerce.service;

import com.example.ecommerce.entity.Users;

import java.util.List;

public interface UsersService {

    void addUser(Users user);
    void updateUser(Users user);
    void deleteUser(Long id);
    Users getUserById(Long id);
    List<Users> getAllUsers();
}
