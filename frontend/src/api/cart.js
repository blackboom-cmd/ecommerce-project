import { get, post, put, del } from '../utils/request'

const BASE_URL = '/cart'

export default {

    // 获取购物车（按用户；已登录可走 session，可不传 userId）
    getCart(userId) {
        const params = {}
        if (userId != null && userId !== '') {
            params.userId = userId
        }
        return get(BASE_URL, params)
    },

    // 加入购物车
    addCart(cart) {
        return post(BASE_URL, cart)
    },

    // 修改数量
    updateCart(cart) {
        return put(BASE_URL, cart)
    },

    // 删除
    deleteCart(id) {
        return del(`${BASE_URL}/${id}`, null)
    },

    // 获取所有购物车（管理员）
    getCartAll() {
        return get(BASE_URL + "/all")
    }
}