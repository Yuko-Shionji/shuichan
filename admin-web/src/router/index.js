// src/router/index.js
import { createRouter, createWebHistory } from 'vue-router'

const routes = [
  {
    path: '/login',
    name: 'Login',
    component: () => import('../views/Login.vue'),
    meta: { title: '登录' }
  },

  // 主布局路由 - 三栏科技布局
  {
    path: '/',
    name: 'MainLayout',
    component: () => import('../views/layout/Layout.vue'),
    redirect: '/dashboard',
    children: [
      // 鱼缸首页
      {
        path: 'dashboard',
        name: 'Dashboard',
        component: () => import('../views/dashboard/Aquarium.vue'),
        meta: {
          title: '智慧水产综合看板',
          showInMenu: false // 不在菜单显示
        }
      },

      // 主看板页面
      {
        path: 'main-dashboard',
        name: 'MainDashboard',
        component: () => import('../views/dashboard/Index.vue'),
        meta: {
          title: '智慧水产综合看板',
          icon: '📊',
          showInMenu: true
        }
      },

      // 企业/养殖户端看板
      {
        path: 'farmer-dashboard',
        name: 'FarmerDashboard',
        component: () => import('../views/dashboard/FarmerDashboard.vue'),
        meta: {
          title: '企业/养殖户端看板',
          icon: '👨‍🌾',
          showInMenu: true
        }
      },

      // 公众端看板
      {
        path: 'public-dashboard',
        name: 'PublicDashboard',
        component: () => import('../views/dashboard/PublicDashboard.vue'),
        meta: {
          title: '公众端看板',
          icon: '👥',
          showInMenu: true
        }
      },

      // 海域监管
      {
        path: 'marine-supervision',
        name: 'MarineSupervision',
        redirect: '/marine-supervision/illegal-breeding',
        meta: {
          title: '海域监管',
          icon: '🌊',
          showInMenu: true
        }
      },
      {
        path: 'marine-supervision/illegal-breeding',
        name: 'IllegalBreeding',
        component: () => import('../views/marine-supervision/IllegalBreeding.vue'),
        meta: {
          title: '违规养殖识别',
          parent: 'MarineSupervision'
        }
      },
      {
        path: 'marine-supervision/density-control',
        name: 'DensityControl',
        component: () => import('../views/marine-supervision/DensityControl.vue'),
        meta: {
          title: '养殖密度管控',
          parent: 'MarineSupervision'
        }
      },
      {
        path: 'marine-supervision/trash-management',
        name: 'TrashManagement',
        component: () => import('../views/marine-supervision/TrashManagement.vue'),
        meta: {
          title: '海漂垃圾治理',
          parent: 'MarineSupervision'
        }
      },
      {
        path: 'marine-supervision/tailwater-monitor',
        name: 'TailwaterMonitor',
        component: () => import('../views/marine-supervision/TailwaterMonitor.vue'),
        meta: {
          title: '尾水排放监测',
          parent: 'MarineSupervision'
        }
      },

      // 精准养殖
      {
        path: 'precision-breeding',
        name: 'PrecisionBreeding',
        redirect: '/precision-breeding/environment-monitor',
        meta: {
          title: '精准养殖',
          icon: '🎯',
          showInMenu: true
        }
      },
      {
        path: 'precision-breeding/environment-monitor',
        name: 'EnvironmentMonitor',
        component: () => import('../views/precision-breeding/EnvironmentMonitor.vue'),
        meta: {
          title: '环境监测',
          parent: 'PrecisionBreeding'
        }
      },
      {
        path: 'precision-breeding/disease-warning',
        name: 'DiseaseWarning',
        component: () => import('../views/precision-breeding/DiseaseWarning.vue'),
        meta: {
          title: '病害预警',
          parent: 'PrecisionBreeding'
        }
      },
      {
        path: 'precision-breeding/smart-feeding',
        name: 'SmartFeeding',
        component: () => import('../views/precision-breeding/SmartFeeding.vue'),
        meta: {
          title: '智能投喂',
          parent: 'PrecisionBreeding'
        }
      },

      // 溯源管理
      {
        path: 'traceability',
        name: 'Traceability',
        redirect: '/traceability/seed-trace',
        meta: {
          title: '溯源管理',
          icon: '🔍',
          showInMenu: true
        }
      },
      {
        path: 'traceability/seed-trace',
        name: 'SeedTrace',
        component: () => import('../views/traceability/SeedTrace.vue'),
        meta: {
          title: '苗种溯源',
          parent: 'Traceability'
        }
      },
      {
        path: 'traceability/breeding-record',
        name: 'BreedingRecord',
        component: () => import('../views/traceability/BreedingRecord.vue'),
        meta: {
          title: '养殖记录',
          parent: 'Traceability'
        }
      },
      {
        path: 'traceability/product-grade',
        name: 'ProductGrade',
        component: () => import('../views/traceability/ProductGrade.vue'),
        meta: {
          title: '产品分级',
          parent: 'Traceability'
        }
      },

      // 应急管理
      {
        path: 'emergency-management',
        name: 'EmergencyManagement',
        redirect: '/emergency-management/disaster-warning',
        meta: {
          title: '应急管理',
          icon: '🚨',
          showInMenu: true
        }
      },
      {
        path: 'emergency-management/disaster-warning',
        name: 'DisasterWarning',
        component: () => import('../views/emergency-management/DisasterWarning.vue'),
        meta: {
          title: '灾害预警',
          parent: 'EmergencyManagement'
        }
      },
      {
        path: 'emergency-management/disease-disposal',
        name: 'DiseaseDisposal',
        component: () => import('../views/emergency-management/DiseaseDisposal.vue'),
        meta: {
          title: '病害处置',
          parent: 'EmergencyManagement'
        }
      },
      {
        path: 'emergency-management/law-enforcement',
        name: 'LawEnforcement',
        component: () => import('../views/emergency-management/LawEnforcement.vue'),
        meta: {
          title: '执法调度',
          parent: 'EmergencyManagement'
        }
      },

      // 产业服务
      {
        path: 'industry-service',
        name: 'IndustryService',
        redirect: '/industry-service/technical-training',
        meta: {
          title: '产业服务',
          icon: '🏭',
          showInMenu: true
        }
      },
      {
        path: 'industry-service/technical-training',
        name: 'TechnicalTraining',
        component: () => import('../views/industry-service/TechnicalTraining.vue'),
        meta: {
          title: '技术培训',
          parent: 'IndustryService'
        }
      },
      {
        path: 'industry-service/financial-insurance',
        name: 'FinancialInsurance',
        component: () => import('../views/industry-service/FinancialInsurance.vue'),
        meta: {
          title: '金融保险',
          parent: 'IndustryService'
        }
      },
      {
        path: 'industry-service/policy-docking',
        name: 'PolicyDocking',
        component: () => import('../views/industry-service/PolicyDocking.vue'),
        meta: {
          title: '政策对接',
          parent: 'IndustryService'
        }
      }
    ]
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