import axios from 'axios'

// 创建axios实例
const request = axios.create({
<<<<<<< HEAD
  baseURL: '/api',
  timeout: 15000,
  headers: {
    'Content-Type': 'application/json;charset=UTF-8',
    'X-Requested-With': 'XMLHttpRequest',
    'X-CSRF-Token': document.querySelector('meta[name="csrf-token"]')?.getAttribute('content') || ''
  },
  withCredentials: true
})

// 请求缓存映射
const cache = new Map()
const pendingRequests = new Map()

// 请求拦截器
=======
  baseURL: '/api', // ✅ 保留不动！保留不动！保留不动！
  timeout: 15000,
  headers: {
    'Content-Type': 'application/json;charset=UTF-8'
  },
  // ✅ ✅ ✅ 核心新增这1行：解决跨域预检请求导致的代理匹配失效，必加！
  withCredentials: true
})

// 请求拦截器 完全不变
>>>>>>> 14f98122adc0e36a1614231645ab1e38410aaff0
request.interceptors.request.use(
  config => {
    const token = localStorage.getItem('token')
    if (token) {
      config.headers['Authorization'] = `Bearer ${token}`
    }
<<<<<<< HEAD
    
    // 取消重复请求
    const requestKey = `${config.method}-${config.url}-${JSON.stringify(config.params || {})}`
    if (pendingRequests.has(requestKey)) {
      pendingRequests.get(requestKey).cancel()
    }
    
    const source = axios.CancelToken.source()
    config.cancelToken = source.token
    pendingRequests.set(requestKey, source)
    
=======
>>>>>>> 14f98122adc0e36a1614231645ab1e38410aaff0
    return config
  },
  error => {
    return Promise.reject(error)
  }
)

<<<<<<< HEAD
// 响应拦截器
request.interceptors.response.use(
  response => {
    const res = response.data
    
    // 清理重复请求标记
    const config = response.config
    const requestKey = `${config.method}-${config.url}-${JSON.stringify(config.params || {})}`
    pendingRequests.delete(requestKey)
    
=======
// 响应拦截器 完全不变
request.interceptors.response.use(
  response => {
    const res = response.data
>>>>>>> 14f98122adc0e36a1614231645ab1e38410aaff0
    if (res.code !== 200) {
      return Promise.reject(new Error(res.msg || '请求失败'))
    } else {
      return res
    }
  },
  error => {
<<<<<<< HEAD
    // 清理重复请求标记
    if (error.config) {
      const requestKey = `${error.config.method}-${error.config.url}-${JSON.stringify(error.config.params || {})}`
      pendingRequests.delete(requestKey)
    }
    
    // 网络错误重试
    if (error.message.includes('Network Error') && error.config && !error.config._retry) {
      error.config._retry = true
      return new Promise(resolve => {
        setTimeout(() => {
          resolve(request(error.config))
        }, 1000)
      })
    }
    
=======
>>>>>>> 14f98122adc0e36a1614231645ab1e38410aaff0
    return Promise.reject(error)
  }
)

export default request