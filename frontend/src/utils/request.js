import axios from 'axios'
import { ElMessage } from 'element-plus'

// 创建axios实例
const service = axios.create({
  baseURL: '/api', // 基础URL，后续请求会自动拼接
  timeout: 10000, // 请求超时时间
  withCredentials: true // 携带cookie
})

// 请求拦截器
service.interceptors.request.use(
  config => {
    // 从sessionStorage获取用户信息，添加token到请求头
    const userStr = sessionStorage.getItem('user')
    if (userStr) {
      try {
        const user = JSON.parse(userStr)
        if (user.token) {
          config.headers.Authorization = `Bearer ${user.token}`
        }
      } catch (e) {
        console.error('解析用户信息失败:', e)
      }
    }
    return config
  },
  error => {
    console.error('请求错误:', error)
    return Promise.reject(error)
  }
)

// 响应拦截器
service.interceptors.response.use(
  response => {
    const res = response.data
    // 如果返回的是Result对象
    if (res && typeof res === 'object' && 'code' in res) {
      const { code, message, data } = res
      if (code === 200) {
        // 成功，返回data字段
        return data
      } else {
        // 业务错误，显示错误信息
        ElMessage.error(message || '操作失败')
        return Promise.reject(new Error(message || '操作失败'))
      }
    }
    // 如果没有code字段，直接返回整个响应数据（兼容性）
    return res
  },
  error => {
    // HTTP错误（网络错误、状态码非2xx等）
    console.error('请求失败:', error)
    let errMsg = '请求失败，请检查网络'
    if (error.response) {
      // 服务器返回了错误状态码
      const { status, data } = error.response
      if (data && typeof data === 'object' && data.message) {
        errMsg = data.message
      } else if (status === 401) {
        errMsg = '未授权，请登录'
      } else if (status === 403) {
        errMsg = '禁止访问'
      } else if (status === 404) {
        errMsg = '请求的资源不存在'
      } else if (status >= 500) {
        errMsg = '服务器错误'
      }
    } else if (error.request) {
      errMsg = '网络错误，请检查网络连接'
    } else {
      errMsg = error.message || '未知错误'
    }
    ElMessage.error(errMsg)
    return Promise.reject(error)
  }
)

// 包装函数，支持自动管理loading状态
export function request(config, loadingRef) {
  if (loadingRef && typeof loadingRef.value === 'boolean') {
    loadingRef.value = true
  }
  return service(config)
    .finally(() => {
      if (loadingRef && typeof loadingRef.value === 'boolean') {
        loadingRef.value = false
      }
    })
}

// 快捷方法
export const get = (url, params, loadingRef) => {
  return request({ method: 'get', url, params }, loadingRef)
}

export const post = (url, data, loadingRef) => {
  return request({ method: 'post', url, data }, loadingRef)
}

export const put = (url, data, loadingRef) => {
  return request({ method: 'put', url, data }, loadingRef)
}

export const del = (url, params, loadingRef) => {
  return request({ method: 'delete', url, params }, loadingRef)
}

// 默认导出axios实例（不建议直接使用，除非特殊需求）
export default service