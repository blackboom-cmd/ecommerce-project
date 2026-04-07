// src/api/users.js
import { get, post, put, del } from '../utils/request'

// 设置后端基础地址（Spring Boot 默认端口 8080）
const BASE_URL = '/users'

export default {
    // 查询所有用户
    getAllUsers() {
        return get(BASE_URL)
    },

    // 根据ID查询用户
    getUserById(id) {
        return get(`${BASE_URL}/${id}`)
    },

    // 新增用户
    createUser(user) {
        return post(BASE_URL, user)
    },

    // 修改用户
    updateUser(user) {
        return put(BASE_URL, user)
    },

    // 删除用户
    deleteUser(id) {
        return del(`${BASE_URL}/${id}`, null)
    },

}