import axios from 'axios'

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

export default instance
