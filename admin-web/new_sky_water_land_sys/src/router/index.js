import { createRouter, createWebHistory } from 'vue-router'

const routes = [
  {
    path: '/',
    redirect: '/supervision/dashboard'
  },
  {
    path: '/supervision',
    component: () => import('@/layouts/SupervisionLayout.vue'),
    meta: { title: '监管端' },
    children: [
      {
        path: 'dashboard',
        name: 'SupervisionDashboard',
        component: () => import('@/views/supervision/Dashboard.vue'),
        meta: { title: '全域渔业态势一张图' }
      },
      {
        path: 'warning',
        name: 'WarningCenter',
        component: () => import('@/views/supervision/WarningCenter.vue'),
        meta: { title: '智能预警中心' }
      },
      {
        path: 'violation',
        name: 'ViolationTracking',
        component: () => import('@/views/supervision/ViolationTracking.vue'),
        meta: { title: '违规行为追踪' }
      },
      {
        path: 'enforcement',
        name: 'Enforcement',
        component: () => import('@/views/supervision/Enforcement.vue'),
        meta: { title: '闭环执法管理' }
      },
      {
        path: 'traceability',
        name: 'Traceability',
        component: () => import('@/views/supervision/Traceability.vue'),
        meta: { title: '质量安全溯源' }
      },
      {
        path: 'device',
        name: 'DeviceManagement',
        component: () => import('@/views/supervision/DeviceManagement.vue'),
        meta: { title: '设备智能运维' }
      }
    ]
  },
  {
    path: '/service',
    component: () => import('@/layouts/ServiceLayout.vue'),
    meta: { title: '服务端' },
    children: [
      {
        path: 'pond',
        name: 'PondMonitor',
        component: () => import('@/views/service/PondMonitor.vue'),
        meta: { title: '塘口监测' }
      },
      {
        path: 'water-quality',
        name: 'WaterQuality',
        component: () => import('@/views/service/WaterQuality.vue'),
        meta: { title: '水质监测预警' }
      },
      {
        path: 'fish-health',
        name: 'FishHealth',
        component: () => import('@/views/service/FishHealth.vue'),
        meta: { title: '鱼群健康管理' }
      },
      {
        path: 'feeding',
        name: 'PrecisionFeeding',
        component: () => import('@/views/service/PrecisionFeeding.vue'),
        meta: { title: '精准投喂' }
      },
      {
        path: 'farming-recommend',
        name: 'FarmingRecommend',
        component: () => import('@/views/service/FarmingRecommend.vue'),
        meta: { title: '农事活动智能推荐' }
      },
      {
        path: 'cost-benefit',
        name: 'CostBenefit',
        component: () => import('@/views/service/CostBenefit.vue'),
        meta: { title: '成本收益分析' }
      },
      {
        path: 'market',
        name: 'MarketInfo',
        component: () => import('@/views/service/MarketInfo.vue'),
        meta: { title: '市场行情' }
      }
    ]
  },
  {
    path: '/ai-assistant',
    name: 'AIAssistant',
    component: () => import('@/views/AIAssistant.vue'),
    meta: { title: 'AI智能问答系统' }
  },
  {
    path: '/login',
    name: 'Login',
    component: () => import('@/views/Login.vue'),
    meta: { title: '登录' }
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

router.beforeEach((to, from, next) => {
  document.title = to.meta.title ? `${to.meta.title} - 水产养殖管理系统` : '水产养殖管理系统'
  next()
})

export default router
