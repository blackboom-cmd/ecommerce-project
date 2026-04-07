import { createRouter, createWebHistory } from 'vue-router'

import Login from '../components/Login.vue'
import Layout from '../Layout/Layout.vue'
import UsersList from '../components/UsersList.vue'
import ProductsList from '../components/ProductsList.vue'
import CategoriesList from '../components/CategoriesList.vue'
import CartList from '../components/CartList.vue'
import OrdersList from '../components/OrdersList.vue'
import OrderItems from '../components/OrderItems.vue'

const routes = [
    {
        path: '/',
        redirect: '/login'
    },
    {
        path: '/login',
        component: Login
    },
    // 后台布局，所有后台页面都放在 Layout 里面
    {
        path: '/',
        component: Layout,
        children: [
            { path: 'users', component: UsersList },
            { path: 'products', component: ProductsList },
            { path: 'categories', component: CategoriesList },
            { path: 'cart', component: CartList },
            { path: 'orders', component: OrdersList },
            { path: 'order-items', component: OrderItems }
        ]
    }
]

const router = createRouter({
    history: createWebHistory(),
    routes
})

/* 登录拦截
router.beforeEach((to, from) => {
    const user = localStorage.getItem('user')

    if (to.path !== '/login' && !user) {
        return '/login' // vue-router 4 写法，不用 next()
    }
})*/

router.beforeEach((to, from) => {
    // 获取存储的用户信息
    const userStr = sessionStorage.getItem('user')
    let user = null
    if (userStr) {
        try {
            user = JSON.parse(userStr)
        } catch (e) {
            console.error('解析用户信息失败:', e)
            // 解析失败，视为未登录
            user = null
        }
    }
    const isAuthenticated = user && user.token

    // 如果目标是登录页
    if (to.path === '/login') {
        // 如果已登录，重定向到用户页面
        if (isAuthenticated) {
            return '/users'
        }
        // 未登录，允许访问登录页
        return true
    }

    // 非登录页面需要认证
    if (!isAuthenticated) {
        return '/login'
    }

    // 已认证，允许访问
    return true
})

export default router