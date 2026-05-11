import axios from 'axios'

const API_BASE = import.meta.env.VITE_API_BASE || '/api'

const http = axios.create({
  baseURL: API_BASE,
  timeout: 10000
})

http.interceptors.request.use((config) => {
  // 每次请求自动带上登录令牌，后端据此识别当前用户
  const token = localStorage.getItem('token')
  if (token) {
    config.headers.Authorization = `Bearer ${token}`
  }
  return config
})

http.interceptors.response.use(
  (response) => {
    const body = response.data
    // 后端统一返回 ApiResponse，这里直接拆出 data，页面代码更清爽
    if (body && typeof body.success === 'boolean') {
      if (!body.success) {
        throw new Error(body.message || '请求失败')
      }
      return body.data
    }
    return body
  },
  (error) => {
    const message = error.response?.data?.message || error.response?.data?.error || error.message || '请求失败'
    if (error.response?.status === 401) {
      localStorage.removeItem('token')
      localStorage.removeItem('userInfo')
    }
    return Promise.reject(new Error(message))
  }
)

export default http
