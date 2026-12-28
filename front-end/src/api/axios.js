import axios from 'axios'
import { Message } from 'element-ui'

// 401 只提示、跳转一次，避免同页多个并发请求重复弹窗
let redirecting = false

// 创建axios实例
const instance = axios.create({
  baseURL: 'http://localhost:18007',
  timeout: 10000,
  headers: {
    'Content-Type': 'application/x-www-form-urlencoded'
  }
})

// 请求拦截器：统一处理 FormData 头与令牌注入
instance.interceptors.request.use(
  config => {
    // 如果是FormData，删除Content-Type让浏览器自动设置multipart/form-data
    if (config.data instanceof FormData) {
      delete config.headers['Content-Type']
    }
    const token = localStorage.getItem('token')
    if (token) {
      config.headers.Authorization = `Bearer ${token}`
    }
    return config
  },
  error => {
    return Promise.reject(error)
  }
)

// 响应拦截器：令牌失效（401）时清理本地登录态并回到登录页
instance.interceptors.response.use(
  response => response,
  error => {
    const status = error.response && error.response.status
    if (status === 401) {
      localStorage.removeItem('token')
      localStorage.removeItem('userInfo')
      const path = window.location.pathname
      // 登录页与注册页本身不需要再跳转，避免循环
      if (path !== '/' && path !== '/register' && !redirecting) {
        redirecting = true
        Message.warning('登录已过期，请重新登录')
        window.location.href = '/'
      }
    }
    return Promise.reject(error)
  }
)

export default instance
