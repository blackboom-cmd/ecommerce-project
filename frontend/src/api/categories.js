import { get, post, put, del } from '../utils/request'

const BASE_URL = '/categories'

export default {

    // 查询所有分类
    getAllCategories() {
        return get(BASE_URL)
    },

    // 根据ID查询分类
    getCategoryById(id) {
        return get(`${BASE_URL}/${id}`)
    },

    // 新增分类
    createCategory(category) {
        return post(BASE_URL, category)
    },

    // 修改分类
    updateCategory(category) {
        return put(BASE_URL, category)
    },

    // 删除分类
    deleteCategory(id) {
        return del(`${BASE_URL}/${id}`, null)
    }

}