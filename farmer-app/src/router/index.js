import { createRouter, createWebHistory } from 'vue-router'

const routes = [
  {
    path: '/',
    name: 'Home',
    component: () => import('@/views/Home.vue'),
    meta: {
      title: '首页',
      requiresAuth: true
    }
  },
  {
    path: '/login',
    name: 'Login',
    component: () => import('@/views/Login.vue'),
    meta: {
      title: '登录',
      requiresAuth: false
    }
  },
  {
    path: '/feed-records',
    name: 'FeedRecords',
    component: () => import('@/views/FeedRecords.vue'),
    meta: {
      title: '投喂记录',
      requiresAuth: true
    }
  },
  {
    path: '/add-feed',
    name: 'AddFeed',
    component: () => import('@/views/AddFeed.vue'),
    meta: {
      title: '添加投喂记录',
      requiresAuth: true
    }
  },
  {
    path: '/medication-records',
    name: 'MedicationRecords',
    component: () => import('@/views/MedicationRecords.vue'),
    meta: {
      title: '用药记录',
      requiresAuth: true
    }
  },
  {
    path: '/add-medication',
    name: 'AddMedication',
    component: () => import('@/views/AddMedication.vue'),
    meta: {
      title: '添加用药记录',
      requiresAuth: true
    }
  },
  {
    path: '/cages',
    name: 'Cages',
    component: () => import('@/views/Cages.vue'),
    meta: {
      title: '网箱管理',
      requiresAuth: true
    }
  },
  {
    path: '/settings',
    name: 'Settings',
    component: () => import('@/views/Settings.vue'),
    meta: {
      title: '设置',
      requiresAuth: true
    }
<<<<<<< HEAD
  },
  {
    path: '/ar-farming',
    name: 'ARFarming',
    component: () => import('@/views/ARFarming.vue'),
    meta: {
      title: 'AR辅助养殖',
      requiresAuth: true
    }
  },
  {
    path: '/voice-assistant',
    name: 'VoiceAssistant',
    component: () => import('@/views/VoiceAssistant.vue'),
    meta: {
      title: '语音助手',
      requiresAuth: true
    }
  },
  {
    path: '/offline-mode',
    name: 'OfflineMode',
    component: () => import('@/views/OfflineMode.vue'),
    meta: {
      title: '离线功能',
      requiresAuth: true
    }
=======
>>>>>>> 14f98122adc0e36a1614231645ab1e38410aaff0
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

// 路由守卫
router.beforeEach((to, from, next) => {
  // 设置页面标题
  document.title = `${to.meta.title} - 养殖户APP`
  
<<<<<<< HEAD
  // 暂时禁用认证检查，方便测试
  // if (to.meta.requiresAuth) {
  //   const token = localStorage.getItem('token')
  //   if (token) {
  //     next()
  //   } else {
  //     next({ name: 'Login' })
  //   }
  // } else {
  //   next()
  // }
  next()
=======
  // 检查是否需要认证
  if (to.meta.requiresAuth) {
    const token = localStorage.getItem('token')
    if (token) {
      next()
    } else {
      next({ name: 'Login' })
    }
  } else {
    next()
  }
>>>>>>> 14f98122adc0e36a1614231645ab1e38410aaff0
})

export default router