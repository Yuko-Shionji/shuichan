import { createRouter, createWebHistory } from 'vue-router'

// 静态路由
const routes = [
  {
    path: '/login',
    name: 'Login',
    component: () => import('../views/Login.vue'),
    meta: { title: '登录' }
  },
  {
    path: '/',
    redirect: '/dashboard'
  },
  {
    path: '/dashboard',
    name: 'Dashboard',
    component: () => import('../views/dashboard/Index.vue'),
    meta: { title: '政府监管端看板' }
  },
  {
    path: '/farmer-dashboard',
    name: 'FarmerDashboard',
    component: () => import('../views/dashboard/FarmerDashboard.vue'),
    meta: { title: '企业/养殖户端看板' }
  },
  {
    path: '/public-dashboard',
    name: 'PublicDashboard',
    component: () => import('../views/dashboard/PublicDashboard.vue'),
    meta: { title: '公众端看板' }
  },
  // 海域监管
  {
    path: '/marine-supervision',
    name: 'MarineSupervision',
    redirect: '/marine-supervision/illegal-breeding',
    meta: { title: '海域监管' }
  },
  {
    path: '/marine-supervision/illegal-breeding',
    name: 'IllegalBreeding',
    component: () => import('../views/marine-supervision/IllegalBreeding.vue'),
    meta: { title: '违规养殖识别' }
  },
  {
    path: '/marine-supervision/density-control',
    name: 'DensityControl',
    component: () => import('../views/marine-supervision/DensityControl.vue'),
    meta: { title: '养殖密度管控' }
  },
  {
    path: '/marine-supervision/trash-management',
    name: 'TrashManagement',
    component: () => import('../views/marine-supervision/TrashManagement.vue'),
    meta: { title: '海漂垃圾治理' }
  },
  {
    path: '/marine-supervision/tailwater-monitor',
    name: 'TailwaterMonitor',
    component: () => import('../views/marine-supervision/TailwaterMonitor.vue'),
    meta: { title: '尾水排放监测' }
  },
  // 精准养殖
  {
    path: '/precision-breeding',
    name: 'PrecisionBreeding',
    redirect: '/precision-breeding/environment-monitor',
    meta: { title: '精准养殖' }
  },
  {
    path: '/precision-breeding/environment-monitor',
    name: 'EnvironmentMonitor',
    component: () => import('../views/precision-breeding/EnvironmentMonitor.vue'),
    meta: { title: '环境监测' }
  },
  {
    path: '/precision-breeding/disease-warning',
    name: 'DiseaseWarning',
    component: () => import('../views/precision-breeding/DiseaseWarning.vue'),
    meta: { title: '病害预警' }
  },
  {    path: '/precision-breeding/smart-feeding',    name: 'SmartFeeding',    component: () => import('../views/precision-breeding/SmartFeeding.vue'),    meta: { title: '智能投喂' }  },
  // 溯源管理
  {
    path: '/traceability',
    name: 'Traceability',
    redirect: '/traceability/seed-trace',
    meta: { title: '溯源管理' }
  },
  {
    path: '/traceability/seed-trace',
    name: 'SeedTrace',
    component: () => import('../views/traceability/SeedTrace.vue'),
    meta: { title: '苗种溯源' }
  },
  {
    path: '/traceability/breeding-record',
    name: 'BreedingRecord',
    component: () => import('../views/traceability/BreedingRecord.vue'),
    meta: { title: '养殖记录' }
  },
  {
    path: '/traceability/product-grade',
    name: 'ProductGrade',
    component: () => import('../views/traceability/ProductGrade.vue'),
    meta: { title: '产品分级' }
  },
  // 应急管理
  {
    path: '/emergency-management',
    name: 'EmergencyManagement',
    redirect: '/emergency-management/disaster-warning',
    meta: { title: '应急管理' }
  },
  {
    path: '/emergency-management/disaster-warning',
    name: 'DisasterWarning',
    component: () => import('../views/emergency-management/DisasterWarning.vue'),
    meta: { title: '灾害预警' }
  },
  {
    path: '/emergency-management/disease-disposal',
    name: 'DiseaseDisposal',
    component: () => import('../views/emergency-management/DiseaseDisposal.vue'),
    meta: { title: '病害处置' }
  },
  {
    path: '/emergency-management/law-enforcement',
    name: 'LawEnforcement',
    component: () => import('../views/emergency-management/LawEnforcement.vue'),
    meta: { title: '执法调度' }
  },

  // 产业服务
  {
    path: '/industry-service',
    name: 'IndustryService',
    redirect: '/industry-service/technical-training',
    meta: { title: '产业服务' }
  },
  {
    path: '/industry-service/technical-training',
    name: 'TechnicalTraining',
    component: () => import('../views/industry-service/TechnicalTraining.vue'),
    meta: { title: '技术培训' }
  },
  {
    path: '/industry-service/financial-insurance',
    name: 'FinancialInsurance',
    component: () => import('../views/industry-service/FinancialInsurance.vue'),
    meta: { title: '金融保险' }
  },
  {
    path: '/industry-service/policy-docking',
    name: 'PolicyDocking',
    component: () => import('../views/industry-service/PolicyDocking.vue'),
    meta: { title: '政策对接' }
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

// 路由守卫
router.beforeEach((to, from, next) => {
  // 设置页面标题
  document.title = `${to.meta.title || '智慧水产养殖系统'}`
  
  // 检查是否登录
  const token = localStorage.getItem('token')
  if (to.path !== '/login' && !token) {
    // 未登录，跳转到登录页
    next('/login')
  } else {
    next()
  }
})

export default router