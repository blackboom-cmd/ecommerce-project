package com.example.ecommerce.mapper;

import com.example.ecommerce.entity.Users;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

@Mapper
public interface AuthMapper {

    // 登录查询（根据用户名查询用户）
    @Select("SELECT * FROM users WHERE username = #{username}")
    Users selectUserByUsername(String username);

    // 根据用户名查询用户
    @Select("SELECT * FROM users WHERE username = #{username}")
    Users selectByUsername(String username);

}
