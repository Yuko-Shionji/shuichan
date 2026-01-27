// src/main.js
import { createApp } from 'vue'
import ElementPlus from 'element-plus'
import 'element-plus/dist/index.css'
import { ElMessage } from 'element-plus'
import App from './App.vue'
import router from './router'
import { createPinia } from 'pinia'
import axios from 'axios'
import * as echarts from 'echarts'
import './styles/dark-components.scss'
import './styles/table-global.scss'

const app = createApp(App)
const pinia = createPinia()

// 全局样式
import './styles/global.scss'
import './styles/page-styles.scss' // 新增
// src/main.js
// 在现有的import后面添加
/* import './styles/tech-pages.scss' */

// 配置Axios
axios.defaults.baseURL = import.meta.env.VITE_API_BASE_URL || '/api'
axios.defaults.timeout = 10000

// 请求拦截器
axios.interceptors.request.use(config => {
  const token = localStorage.getItem('token')
  if (token) {
    config.headers.Authorization = `Bearer ${token}`
  }
  return config
}, error => {
  return Promise.reject(error)
})

// 响应拦截器
axios.interceptors.response.use(response => {
  return response.data
}, error => {
  if (error.response) {
    switch (error.response.status) {
      case 401:
        router.push('/login')
        break
      case 403:
        ElMessage.error('没有权限访问该资源')
        break
      case 404:
        ElMessage.error('请求的资源不存在')
        break
      case 500:
        ElMessage.error('服务器错误，请稍后重试')
        break
      default:
        ElMessage.error(error.response.data.message || '请求失败')
    }
  } else if (error.request) {
    ElMessage.error('网络错误，请检查网络连接')
  } else {
    ElMessage.error('请求配置错误')
  }
  return Promise.reject(error)
})

// 全局注册ECharts
app.config.globalProperties.$echarts = echarts

// 全局组件注册
app.use(ElementPlus)
app.use(router)
app.use(pinia)
app.provide('axios', axios)

app.mount('#app')