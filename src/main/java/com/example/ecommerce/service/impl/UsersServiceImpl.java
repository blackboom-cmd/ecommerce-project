package com.example.ecommerce.service.impl;

import com.example.ecommerce.entity.Users;
import com.example.ecommerce.mapper.UsersMapper;
import com.example.ecommerce.service.UsersService;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class UsersServiceImpl implements UsersService {

    private UsersMapper usersMapper;

    public UsersServiceImpl(UsersMapper usersMapper) {
        this.usersMapper = usersMapper;
    }

    @Override
    public void addUser(Users user) {
        usersMapper.insertUser(user);
    }

    @Override
    public void updateUser(Users user) {
        usersMapper.updateUser(user);
    }

    @Override
    public void deleteUser(Long id) {
        usersMapper.deleteUser(id);
    }

    @Override
    public Users getUserById(Long id) {
        return usersMapper.selectUserById(id);
    }

    @Override
    public List<Users> getAllUsers() {
        return usersMapper.selectAllUsers();
    }
}