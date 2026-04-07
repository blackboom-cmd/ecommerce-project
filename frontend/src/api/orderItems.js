import { get } from '../utils/request'

const BASE_URL = '/order-items'

export default {

    // 查询订单详情
    getItems(orderId) {
        return get(BASE_URL, { orderId })
    }
}