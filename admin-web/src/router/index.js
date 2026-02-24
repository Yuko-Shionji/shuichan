// src/router/index.js
import { createRouter, createWebHistory } from 'vue-router'
import { ElMessage } from 'element-plus'

const routes = [
  {
    path: '/login',
    name: 'Login',
    component: () => import('@/views/Login.vue'),
    meta: {
      title: '登录 - 智慧水产管理系统',
      requiresAuth: false,
      hidden: true
    }
  },

  // 主布局路由
  {
    path: '/',
    name: 'MainLayout',
    component: () => import('@/views/layout/Layout.vue'),
    redirect: '/supervision/dashboard',
    children: [
      // ============ 监管端 ============
      // 监管端首页
      {
        path: '/supervision',
        name: 'Supervision',
        redirect: '/supervision/dashboard',
        meta: {
          title: '监管端',
          requiresAuth: true,
          icon: '🏢',
          showInMenu: true,
          section: '监管端',
          hasChildren: true
        },
        children: [
          {
            path: 'dashboard',
            name: 'SupervisionDashboard',
            component: () => import('@/views/dashboard/Aquarium.vue'),
            meta: {
              title: '监管态势一张图',
              requiresAuth: true
            }
          },
          {
            path: 'device-management',
            name: 'DeviceManagement',
            component: () => import('@/views/supervision/DeviceManagement.vue'),
            meta: {
              title: '设备管理',
              requiresAuth: true
            }
          },
          {
            path: 'enforcement',
            name: 'Enforcement',
            component: () => import('@/views/supervision/Enforcement.vue'),
            meta: {
              title: '执法管理',
              requiresAuth: true
            }
          },
          {
            path: 'traceability',
            name: 'SupervisionTraceability',
            component: () => import('@/views/supervision/Traceability.vue'),
            meta: {
              title: '溯源管理',
              requiresAuth: true
            }
          },
          {
            path: 'violation-tracking',
            name: 'ViolationTracking',
            component: () => import('@/views/supervision/ViolationTracking.vue'),
            meta: {
              title: '违规追踪',
              requiresAuth: true
            }
          },
          {
            path: 'warning-center',
            name: 'WarningCenter',
            component: () => import('@/views/supervision/WarningCenter.vue'),
            meta: {
              title: '预警中心',
              requiresAuth: true
            }
          }
        ]
      },

      // 综合看板
      {
        path: '/main-dashboard',
        name: 'MainDashboard',
        component: () => import('@/views/dashboard/Index.vue'),
        meta: {
          title: '综合看板',
          requiresAuth: true,
          icon: '📊',
          showInMenu: true,
          section: '养殖管理'
        }
      },

      // 养殖户端
      {
        path: '/farmer-dashboard',
        name: 'FarmerDashboard',
        component: () => import('@/views/dashboard/FarmerDashboard.vue'),
        meta: {
          title: '养殖户端',
          requiresAuth: true,
          icon: '👨‍🌾',
          showInMenu: true,
          section: '养殖管理'
        }
      },

      // 公众端
      {
        path: '/public-dashboard',
        name: 'PublicDashboard',
        component: () => import('@/views/dashboard/PublicDashboard.vue'),
        meta: {
          title: '公众端',
          requiresAuth: true,
          icon: '👥',
          showInMenu: true,
          section: '养殖管理'
        }
      },

      // ============ 核心功能 ============

      // 数据看板
      {
        path: '/data-dashboard',
        name: 'DataDashboard',
        component: () => import('@/views/dashboard/Index.vue'),
        meta: {
          title: '数据看板',
          requiresAuth: true,
          icon: '📈',
          showInMenu: true,
          section: '核心功能'
        }
      },

      // 海域监管（有子菜单）
      {
        path: '/marine-supervision',
        name: 'MarineSupervision',
        redirect: '/marine-supervision/illegal-breeding',
        meta: {
          title: '海域监管',
          requiresAuth: true,
          icon: '🌊',
          showInMenu: true,
          section: '核心功能',
          hasChildren: true
        },
        children: [
          {
            path: 'illegal-breeding',
            name: 'IllegalBreeding',
            component: () => import('@/views/marine-supervision/IllegalBreeding.vue'),
            meta: {
              title: '违规养殖识别',
              requiresAuth: true
            }
          },
          {
            path: 'density-control',
            name: 'DensityControl',
            component: () => import('@/views/marine-supervision/DensityControl.vue'),
            meta: {
              title: '养殖密度管控',
              requiresAuth: true
            }
          },
          {
            path: 'trash-management',
            name: 'TrashManagement',
            component: () => import('@/views/marine-supervision/TrashManagement.vue'),
            meta: {
              title: '海漂垃圾治理',
              requiresAuth: true
            }
          },
          {
            path: 'tailwater-monitor',
            name: 'TailwaterMonitor',
            component: () => import('@/views/marine-supervision/TailwaterMonitoring.vue'),
            meta: {
              title: '尾水排放监测',
              requiresAuth: true
            }
          }
        ]
      },

      // 精准养殖（有子菜单）
      {
        path: '/precision-breeding',
        name: 'PrecisionBreeding',
        redirect: '/precision-breeding/environment-monitor',
        meta: {
          title: '精准养殖',
          requiresAuth: true,
          icon: '🎯',
          showInMenu: true,
          section: '核心功能',
          hasChildren: true
        },
        children: [
          {
            path: 'environment-monitor',
            name: 'EnvironmentMonitor',
            component: () => import('@/views/precision-breeding/EnvironmentMonitor.vue'),
            meta: {
              title: '环境监测',
              requiresAuth: true
            }
          },
          {
            path: 'disease-warning',
            name: 'DiseaseWarning',
            component: () => import('@/views/precision-breeding/DiseaseWarning.vue'),
            meta: {
              title: '病害预警',
              requiresAuth: true
            }
          },
          {
            path: 'smart-feeding',
            name: 'SmartFeeding',
            component: () => import('@/views/precision-breeding/SmartFeeding.vue'),
            meta: {
              title: '智能投喂',
              requiresAuth: true
            }
          }
        ]
      },

      // 溯源管理（有子菜单）
      {
        path: '/traceability',
        name: 'Traceability',
        redirect: '/traceability/seed-trace',
        meta: {
          title: '溯源管理',
          requiresAuth: true,
          icon: '🔍',
          showInMenu: true,
          section: '核心功能',
          hasChildren: true
        },
        children: [
          {
            path: 'seed-trace',
            name: 'SeedTrace',
            component: () => import('@/views/traceability/SeedTrace.vue'),
            meta: {
              title: '苗种溯源',
              requiresAuth: true
            }
          },
          {
            path: 'breeding-record',
            name: 'BreedingRecord',
            component: () => import('@/views/traceability/BreedingRecord.vue'),
            meta: {
              title: '养殖记录',
              requiresAuth: true
            }
          },
          {
            path: 'product-grade',
            name: 'ProductGrade',
            component: () => import('@/views/traceability/ProductGrade.vue'),
            meta: {
              title: '产品分级',
              requiresAuth: true
            }
          }
        ]
      },

      // 应急管理（有子菜单）
      {
        path: '/emergency-management',
        name: 'EmergencyManagement',
        redirect: '/emergency-management/disaster-warning',
        meta: {
          title: '应急管理',
          requiresAuth: true,
          icon: '🚨',
          showInMenu: true,
          section: '核心功能',
          hasChildren: true
        },
        children: [
          {
            path: 'disaster-warning',
            name: 'DisasterWarning',
            component: () => import('@/views/emergency-management/DisasterWarning.vue'),
            meta: {
              title: '灾害预警',
              requiresAuth: true
            }
          },
          {
            path: 'disease-disposal',
            name: 'DiseaseDisposal',
            component: () => import('@/views/emergency-management/DiseaseDisposal.vue'),
            meta: {
              title: '病害处置',
              requiresAuth: true
            }
          },
          {
            path: 'law-enforcement',
            name: 'LawEnforcement',
            component: () => import('@/views/emergency-management/LawEnforcement.vue'),
            meta: {
              title: '执法调度',
              requiresAuth: true
            }
          }
        ]
      },

      // 产业服务（有子菜单）
      {
        path: '/industry-service',
        name: 'IndustryService',
        redirect: '/industry-service/technical-training',
        meta: {
          title: '产业服务',
          requiresAuth: true,
          icon: '🏭',
          showInMenu: true,
          section: '核心功能',
          hasChildren: true
        },
        children: [
          {
            path: 'technical-training',
            name: 'TechnicalTraining',
            component: () => import('@/views/industry-service/TechnicalTraining.vue'),
            meta: {
              title: '技术培训',
              requiresAuth: true
            }
          },
          {
            path: 'financial-insurance',
            name: 'FinancialInsurance',
            component: () => import('@/views/industry-service/FinancialInsurance.vue'),
            meta: {
              title: '金融保险',
              requiresAuth: true
            }
          },
          {
            path: 'policy-docking',
            name: 'PolicyDocking',
            component: () => import('@/views/industry-service/PolicyDocking.vue'),
            meta: {
              title: '政策对接',
              requiresAuth: true
            }
          }
        ]
      },

      // 智能决策增强（有子菜单）
      {
        path: '/intelligent-decision',
        name: 'IntelligentDecision',
        redirect: '/intelligent-decision/multimodal-analysis',
        meta: {
          title: '智能决策',
          requiresAuth: true,
          icon: '🤖',
          showInMenu: true,
          section: '核心功能',
          hasChildren: true
        },
        children: [
          {
            path: 'multimodal-analysis',
            name: 'MultimodalAnalysis',
            component: () => import('@/views/intelligent-decision/MultimodalAnalysis.vue'),
            meta: {
              title: '多模态数据融合分析',
              requiresAuth: true
            }
          },
          {
            path: 'disease-prediction',
            name: 'DiseasePrediction',
            component: () => import('@/views/intelligent-decision/DiseasePrediction.vue'),
            meta: {
              title: '预测性病害预警',
              requiresAuth: true
            }
          },
          {
            path: 'breeding-suggestion',
            name: 'BreedingSuggestion',
            component: () => import('@/views/intelligent-decision/BreedingSuggestion.vue'),
            meta: {
              title: '智能养殖建议',
              requiresAuth: true
            }
          }
        ]
      },

      // 供应链管理（有子菜单）
      {
        path: '/supply-chain',
        name: 'SupplyChain',
        redirect: '/supply-chain/inventory-management',
        meta: {
          title: '供应链管理',
          requiresAuth: true,
          icon: '📦',
          showInMenu: true,
          section: '核心功能',
          hasChildren: true
        },
        children: [
          {
            path: 'inventory-management',
            name: 'InventoryManagement',
            component: () => import('@/views/supply-chain/InventoryManagement.vue'),
            meta: {
              title: '智能物资管理',
              requiresAuth: true
            }
          },
          {
            path: 'sales-prediction',
            name: 'SalesPrediction',
            component: () => import('@/views/supply-chain/SalesPrediction.vue'),
            meta: {
              title: '产品销售预测',
              requiresAuth: true
            }
          },
          {
            path: 'collaboration-platform',
            name: 'CollaborationPlatform',
            component: () => import('@/views/supply-chain/CollaborationPlatform.vue'),
            meta: {
              title: '供应链协同平台',
              requiresAuth: true
            }
          }
        ]
      },

      // 生态环境保护（有子菜单）
      {
        path: '/eco-environment',
        name: 'EcoEnvironment',
        redirect: '/eco-environment/carbon-footprint',
        meta: {
          title: '生态环境',
          requiresAuth: true,
          icon: '🌱',
          showInMenu: true,
          section: '核心功能',
          hasChildren: true
        },
        children: [
          {
            path: 'carbon-footprint',
            name: 'CarbonFootprint',
            component: () => import('@/views/eco-environment/CarbonFootprint.vue'),
            meta: {
              title: '碳足迹监测与管理',
              requiresAuth: true
            }
          },
          {
            path: 'environment-assessment',
            name: 'EnvironmentAssessment',
            component: () => import('@/views/eco-environment/EnvironmentAssessment.vue'),
            meta: {
              title: '生态环境评估',
              requiresAuth: true
            }
          },
          {
            path: 'tailwater-treatment',
            name: 'TailwaterTreatment',
            component: () => import('@/views/eco-environment/TailwaterTreatment.vue'),
            meta: {
              title: '尾水智能处理',
              requiresAuth: true
            }
          }
        ]
      },

      // 区块链溯源系统（有子菜单）
      {
        path: '/blockchain',
        name: 'Blockchain',
        redirect: '/blockchain/full-traceability',
        meta: {
          title: '区块链溯源',
          requiresAuth: true,
          icon: '⛓️',
          showInMenu: true,
          section: '核心功能',
          hasChildren: true
        },
        children: [
          {
            path: 'full-traceability',
            name: 'FullTraceability',
            component: () => import('@/views/blockchain/FullTraceability.vue'),
            meta: {
              title: '全链条溯源',
              requiresAuth: true
            }
          },
          {
            path: 'smart-contract',
            name: 'SmartContract',
            component: () => import('@/views/blockchain/SmartContract.vue'),
            meta: {
              title: '智能合约',
              requiresAuth: true
            }
          },
          {
            path: 'traceability-analysis',
            name: 'TraceabilityAnalysis',
            component: () => import('@/views/blockchain/TraceabilityAnalysis.vue'),
            meta: {
              title: '溯源数据分析',
              requiresAuth: true
            }
          }
        ]
      },

      // ============ 智能监测系统 ============
      // 无人船监测系统
      {
        path: '/unmanned-ship',
        name: 'UnmannedShip',
        component: () => import('@/views/intelligent-monitoring/UnmannedShip.vue'),
        meta: {
          title: '无人船监测系统',
          requiresAuth: true,
          icon: '🚤',
          showInMenu: true,
          section: '智能监测系统'
        }
      },

      // 无人机监测系统
      {
        path: '/drone',
        name: 'Drone',
        component: () => import('@/views/intelligent-monitoring/Drone.vue'),
        meta: {
          title: '无人机监测系统',
          requiresAuth: true,
          icon: '🚁',
          showInMenu: true,
          section: '智能监测系统'
        }
      },

      // ============ AI智能决策 ============
      // AI智能决策模型（有子菜单）
      {
        path: '/ai-decision',
        name: 'AiDecision',
        redirect: '/ai-decision/water-quality-prediction',
        meta: {
          title: 'AI智能决策',
          requiresAuth: true,
          icon: '🧠',
          showInMenu: true,
          section: 'AI智能决策',
          hasChildren: true
        },
        children: [
          {
            path: 'water-quality-prediction',
            name: 'WaterQualityPrediction',
            component: () => import('@/views/ai-decision/WaterQualityPrediction.vue'),
            meta: {
              title: '水质预测预警',
              requiresAuth: true
            }
          },
          {
            path: 'fish-health-assessment',
            name: 'FishHealthAssessment',
            component: () => import('@/views/ai-decision/FishHealthAssessment.vue'),
            meta: {
              title: '鱼群健康评估',
              requiresAuth: true
            }
          },
          {
            path: 'violation-detection',
            name: 'ViolationDetection',
            component: () => import('@/views/ai-decision/ViolationDetection.vue'),
            meta: {
              title: '违规行为识别',
              requiresAuth: true
            }
          },
          {
            path: 'farming-recommendation',
            name: 'FarmingRecommendation',
            component: () => import('@/views/ai-decision/FarmingRecommendation.vue'),
            meta: {
              title: '农事活动推荐',
              requiresAuth: true
            }
          }
        ]
      },

      // ============ 监管端 ============
      // WebGIS平台
      {
        path: '/webgis',
        name: 'WebGIS',
        component: () => import('@/views/supervision/WebGIS.vue'),
        meta: {
          title: 'WebGIS平台',
          requiresAuth: true,
          icon: '🗺️',
          showInMenu: true,
          section: '监管端'
        }
      },

      // 监控一张图
      {
        path: '/monitoring-map',
        name: 'MonitoringMap',
        component: () => import('@/views/supervision/MonitoringMap.vue'),
        meta: {
          title: '监控一张图',
          requiresAuth: true,
          icon: '📊',
          showInMenu: true,
          section: '监管端'
        }
      },

      // ============ 服务端 ============
      // 智能预警中心
      {
        path: '/smart-warning',
        name: 'SmartWarning',
        component: () => import('@/views/service/SmartWarning.vue'),
        meta: {
          title: '智能预警中心',
          requiresAuth: true,
          icon: '⚠️',
          showInMenu: true,
          section: '服务端'
        }
      },

      // 精准养殖助手
      {
        path: '/precision-farming',
        name: 'PrecisionFarming',
        component: () => import('@/views/service/PrecisionFarming.vue'),
        meta: {
          title: '精准养殖助手',
          requiresAuth: true,
          icon: '🎯',
          showInMenu: true,
          section: '服务端'
        }
      },

      // 成本收益助手
      {
        path: '/cost-benefit',
        name: 'CostBenefit',
        component: () => import('@/views/service/CostBenefit.vue'),
        meta: {
          title: '成本收益助手',
          requiresAuth: true,
          icon: '💰',
          showInMenu: true,
          section: '服务端'
        }
      },

      // ============ 农事活动智能推荐 ============
      // 农事活动智能推荐系统
      {
        path: '/farming-assistant',
        name: 'FarmingAssistant',
        component: () => import('@/views/farming-assistant/FarmingAssistant.vue'),
        meta: {
          title: '农事活动智能推荐',
          requiresAuth: true,
          icon: '🤖',
          showInMenu: true,
          section: '农事活动智能推荐'
        }
      }
    ]
  },

  // 404页面
  {
    path: '/404',
    name: 'NotFound',
    component: () => import('@/views/Error/404.vue'),
    meta: {
      title: '页面不存在',
      hidden: true
    }
  },
  {
    path: '/:pathMatch(.*)*',
    redirect: '/404'
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes,
  scrollBehavior(to, from, savedPosition) {
    if (savedPosition) {
      return savedPosition
    } else {
      return { top: 0 }
    }
  }
})

// 路由守卫
router.beforeEach(async (to, from, next) => {
  const token = localStorage.getItem('token')
  const userInfo = JSON.parse(localStorage.getItem('userInfo') || '{}')

  // 设置页面标题
  if (to.meta.title) {
    document.title = `${to.meta.title} - 基于空-水-岸协同感知的水产养殖质量安全提升管理系统`
  }

  // 检查是否需要认证
  if (to.meta.requiresAuth && !token) {
    next('/login')
    return
  }

  // 已登录用户访问登录页时重定向到首页
  if (to.path === '/login' && token) {
    next('/supervision/dashboard')
    return
  }

  // 检查管理员权限（如果需要的话）
  if (to.meta.requiresAdmin && userInfo.role !== 'admin') {
    ElMessage.error('无权限访问该页面')
    next(from.path || '/dashboard')
    return
  }

  next()
})

// 全局路由错误处理
router.onError((error) => {
  console.error('路由加载失败:', error)
  if (error.message.includes('Failed to fetch dynamically imported module')) {
    ElMessage.error('页面加载失败，请刷新重试')
  }
})

export default router
