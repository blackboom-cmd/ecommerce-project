package com.example.ecommerce.mapper;

import com.example.ecommerce.entity.Users;
import org.apache.ibatis.annotations.*;

import java.util.List;

@Mapper
public interface UsersMapper {

    // 新增用户
    @Insert("INSERT INTO users(username, password, email, phone, role, create_time) " +
            "VALUES(#{username}, #{password}, #{email}, #{phone}, #{role}, #{createTime})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    void insertUser(Users user);

    // 修改用户
    @Update("UPDATE users SET username=#{username}, password=#{password}, email=#{email}, " +
            "phone=#{phone}, role=#{role} WHERE id=#{id}")
    void updateUser(Users user);

    // 删除用户
    @Delete("DELETE FROM users WHERE id=#{id}")
    void deleteUser(Long id);

    // 根据ID查询用户
    @Select("SELECT id, username, password, email, phone, role, create_time AS createTime FROM users WHERE id=#{id}")
    Users selectUserById(Long id);

    // 更新密码
    @Update("UPDATE users SET password=#{password} WHERE id=#{id}")
    void updatePassword(@Param("id") Long id, @Param("password") String password);

    // 查询所有用户
    @Select("SELECT id, username, password, email, phone, role, create_time AS createTime FROM users")
    List<Users> selectAllUsers();
}