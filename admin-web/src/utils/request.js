import axios from 'axios'

// 创建axios实例
const request = axios.create({
  baseURL: '/api', // ✅ 保留不动！保留不动！保留不动！
  timeout: 15000,
  headers: {
    'Content-Type': 'application/json;charset=UTF-8'
  },
  // ✅ ✅ ✅ 核心新增这1行：解决跨域预检请求导致的代理匹配失效，必加！
  withCredentials: true
})

// 请求拦截器 完全不变
request.interceptors.request.use(
  config => {
    const token = localStorage.getItem('token')
    if (token) {
      config.headers['Authorization'] = `Bearer ${token}`
    }
    return config
  },
  error => {
    return Promise.reject(error)
  }
)

// 响应拦截器 完全不变
request.interceptors.response.use(
  response => {
    const res = response.data
    if (res.code !== 200) {
      return Promise.reject(new Error(res.msg || '请求失败'))
    } else {
      return res
    }
  },
  error => {
    return Promise.reject(error)
  }
)

export default request