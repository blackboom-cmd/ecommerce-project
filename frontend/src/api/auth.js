import { post } from '../utils/request'

const BASE_URL = '/auth'

export default {
    login(data) {
        return post(`${BASE_URL}/login`, data)
    },

    logout() {
        localStorage.removeItem('user')
    }
}