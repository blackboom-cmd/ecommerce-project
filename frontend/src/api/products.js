import { get, post, put, del } from '../utils/request'

const BASE_URL = '/products'

export default {

    // 查询所有商品
    getAllProducts() {
        return get(BASE_URL)
    },

    // 根据ID查询商品
    getProductById(id) {
        return get(`${BASE_URL}/${id}`)
    },

    // 新增商品
    createProduct(product) {
        return post(BASE_URL, product)
    },

    // 修改商品
    updateProduct(product) {
        return put(BASE_URL, product)
    },

    // 删除商品
    deleteProduct(id) {
        return del(`${BASE_URL}/${id}`)
    },

    // 分页查询
    page(params){
        // 手动构建查询字符串，确保参数正确发送
        let query = []
        if (params.page !== undefined && params.page !== null) {
            query.push(`page=${encodeURIComponent(params.page)}`)
        }
        if (params.size !== undefined && params.size !== null) {
            query.push(`size=${encodeURIComponent(params.size)}`)
        }
        if (params.name !== undefined && params.name !== null && params.name !== '') {
            query.push(`name=${encodeURIComponent(params.name)}`)
        }
        const queryString = query.length ? '?' + query.join('&') : ''
        return get(`${BASE_URL}/page${queryString}`)
    }
}