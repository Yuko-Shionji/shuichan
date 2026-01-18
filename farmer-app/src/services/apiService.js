import axios from 'axios'
import { checkNetwork, saveFeedRecord, saveMedicationRecord } from './cacheService'

// 创建axios实例
const api = axios.create({
  baseURL: '/api',
  timeout: 15000, // 延长超时时间，适配弱网环境
  retry: 3, // 重试次数
  retryDelay: 1000, // 重试延迟
  retryCondition: (error) => {
    // 只有在网络错误或超时错误时才重试
    return !error.response || (error.response && error.response.status >= 500)
  }
})

// 请求拦截器
api.interceptors.request.use(
  config => {
    // 添加认证信息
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

// 响应拦截器
api.interceptors.response.use(
  response => response,
  async error => {
    // 如果是网络错误且支持离线缓存，则保存到本地
    if (!navigator.onLine && error.config.method === 'post') {
      const url = error.config.url
      const data = JSON.parse(error.config.data)
      
      try {
        if (url.includes('/feeds')) {
          await saveFeedRecord(data)
          return Promise.resolve({ data: { success: true, message: '记录已保存到本地，将在联网后同步' } })
        } else if (url.includes('/medications')) {
          await saveMedicationRecord(data)
          return Promise.resolve({ data: { success: true, message: '记录已保存到本地，将在联网后同步' } })
        }
      } catch (saveError) {
        console.error('保存到本地失败:', saveError)
      }
    }
    
    return Promise.reject(error)
  }
)

// 获取投喂记录
export async function getFeedRecords(params) {
  try {
    const response = await api.get('/feeds', { params })
    return response.data
  } catch (error) {
    console.error('获取投喂记录失败:', error)
    throw error
  }
}

// 提交投喂记录
export async function submitFeedRecord(record) {
  try {
    const response = await api.post('/feeds', record)
    return response.data
  } catch (error) {
    console.error('提交投喂记录失败:', error)
    throw error
  }
}

// 获取用药记录
export async function getMedicationRecords(params) {
  try {
    const response = await api.get('/medications', { params })
    return response.data
  } catch (error) {
    console.error('获取用药记录失败:', error)
    throw error
  }
}

// 提交用药记录
export async function submitMedicationRecord(record) {
  try {
    const response = await api.post('/medications', record)
    return response.data
  } catch (error) {
    console.error('提交用药记录失败:', error)
    throw error
  }
}

// 获取养殖户信息
export async function getFarmerInfo() {
  try {
    const response = await api.get('/farmers/info')
    return response.data
  } catch (error) {
    console.error('获取养殖户信息失败:', error)
    throw error
  }
}

// 获取养殖网箱列表
export async function getCages() {
  try {
    const response = await api.get('/cages')
    return response.data
  } catch (error) {
    console.error('获取养殖网箱列表失败:', error)
    throw error
  }
}

// 获取养殖品种列表
export async function getSpecies() {
  try {
    const response = await api.get('/species')
    return response.data
  } catch (error) {
    console.error('获取养殖品种列表失败:', error)
    throw error
  }
}

// 获取药品列表
export async function getMedications() {
  try {
    const response = await api.get('/medications/catalog')
    return response.data
  } catch (error) {
    console.error('获取药品列表失败:', error)
    throw error
  }
}

// 获取饲料列表
export async function getFeeds() {
  try {
    const response = await api.get('/feeds/catalog')
    return response.data
  } catch (error) {
    console.error('获取饲料列表失败:', error)
    throw error
  }
}

export default api