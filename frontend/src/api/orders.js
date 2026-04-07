import { get, post, put } from '../utils/request'

const BASE_URL = '/orders'

export default {

    // 查询订单（已登录可走 session）
    getOrders(userId) {
        const params = {}
        if (userId != null && userId !== '') {
            params.userId = userId
        }
        return get(BASE_URL, params)
    },

    // 创建订单
    createOrder(order) {
        return post(BASE_URL, order)
    },

    // 修改状态
    updateOrder(order) {
        return put(BASE_URL, order)
    },

    // 根据ID获取订单
    getOrderById(id) {
        return get(`${BASE_URL}/${id}`)
    },

    // 支付订单
    payOrder(id) {
        return post(`${BASE_URL}/${id}/pay`)
    },

    // 取消订单
    cancelOrder(id) {
        return post(`${BASE_URL}/${id}/cancel`)
    },

    // 发货订单
    shipOrder(id) {
        return post(`${BASE_URL}/${id}/ship`)
    },

    // 完成订单
    completeOrder(id) {
        return post(`${BASE_URL}/${id}/complete`)
    }
}