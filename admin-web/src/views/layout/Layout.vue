<!-- src/views/layout/Layout.vue -->
<template>
    <!-- 汉堡菜单按钮 -->
  <button class="mobile-menu-toggle" @click="toggleLeftSidebar">
    ☰
  </button>
  <button class="mobile-menu-toggle right" @click="toggleRightSidebar">
    ⚙️
  </button>
  
  <!-- 遮罩层 -->
  <div class="sidebar-overlay" @click="closeAllSidebars"></div>
  
  <el-container class="main-layout">
    <!-- 左侧菜单栏 -->
    <el-aside width="280px" class="left-aside">
      <div class="aside-header">
        <div class="logo-container">
          <div class="logo-icon">
            <div class="logo-wave"></div>
            <div class="logo-circle"></div>
          </div>
          <div class="logo-text">
            <h3>空-水-岸协同</h3>
            <p>水产养殖管理系统</p>
          </div>
        </div>
      </div>

      <!-- 菜单内容 -->
      <div class="menu-content">
        <!-- 监管端 -->
        <div class="menu-section" v-if="supervisionRoutes.length > 0">
          <div class="section-title">监管端</div>
          <el-menu
            :default-active="activeMenu"
            class="vertical-menu"
            :router="true"
            :unique-opened="true"
            :collapse-transition="false"
          >
            <!-- 监管端菜单（有子菜单） -->
            <template v-for="route in supervisionRoutes" :key="route.path">
              <el-sub-menu 
                :index="route.path"
                class="parent-menu"
              >
                <template #title>
                  <div class="menu-icon">{{ route.meta.icon || '📋' }}</div>
                  <span class="menu-text">{{ route.meta.title }}</span>
                  <!-- 父菜单指示器 -->
                  <div class="menu-indicator"></div>
                </template>
                
                <!-- 子菜单项（没有图标） -->
                <el-menu-item
                  v-for="child in route.children"
                  :key="child.path"
                  :index="getChildFullPath(route, child)" 
                  class="submenu-item"
                >
                  <span class="submenu-text">{{ child.meta.title }}</span>
                </el-menu-item>
              </el-sub-menu>
            </template>
          </el-menu>
        </div>

        <!-- 养殖管理 -->
        <div class="menu-section" v-if="farmingRoutes.length > 0">
          <div class="section-title">养殖管理</div>
          <el-menu
            :default-active="activeMenu"
            class="vertical-menu"
            :router="true"
            :unique-opened="true"
            :collapse-transition="false"
          >
            <el-menu-item 
              v-for="route in farmingRoutes" 
              :key="route.path"
              :index="route.path"
              class="menu-item"
            >
              <div class="menu-icon">{{ route.meta.icon }}</div>
              <span class="menu-text">{{ route.meta.title }}</span>
              <div class="menu-indicator"></div>
            </el-menu-item>
          </el-menu>
        </div>

        <!-- 核心功能 -->
        <div class="menu-section" v-if="coreRoutes.length > 0">
          <div class="section-title">核心功能</div>
          <el-menu
            :default-active="activeMenu"
            class="vertical-menu"
            :router="true"
            :unique-opened="true"
            :collapse-transition="false"
          >
            <!-- 五个核心菜单（有子菜单） -->
            <template v-for="route in parentRoutes" :key="route.path">
              <el-sub-menu 
                :index="route.path"
                class="parent-menu"
              >
                <template #title>
                  <div class="menu-icon">{{ route.meta.icon || '📋' }}</div>
                  <span class="menu-text">{{ route.meta.title }}</span>
                  <!-- 父菜单指示器 -->
                  <div class="menu-indicator"></div>
                </template>
                
                <!-- 子菜单项（没有图标） -->
                <el-menu-item
                  v-for="child in route.children"
                  :key="child.path"
                  :index="getChildFullPath(route, child)" 
                  class="submenu-item"
                >
                  <span class="submenu-text">{{ child.meta.title }}</span>
                </el-menu-item>
              </el-sub-menu>
            </template>
          </el-menu>
        </div>
      </div>

      <div class="aside-footer">
        <div class="data-stats">
          <div class="stat-item">
            <span class="stat-label">在线设备</span>
            <span class="stat-value">247</span>
          </div>
          <div class="stat-item">
            <span class="stat-label">今日预警</span>
            <span class="stat-value">12</span>
          </div>
        </div>
      </div>
    </el-aside>

    <!-- 中间主内容区域 -->
    <el-main class="center-main">
      <router-view v-slot="{ Component }">
        <transition name="fade-transform" mode="out-in">
          <component :is="Component" class="router-view-content" />
        </transition>
      </router-view>
    </el-main>

    <!-- 右侧系统状态栏 -->     
    <el-aside width="280px" class="right-aside">
      <div class="right-header">
        <h3>系统状态</h3>
        <div class="system-status">
          <span class="status-dot active"></span>
          <span class="status-text">运行正常</span>
        </div>
      </div>

      <div class="status-section">
        <div class="status-item" v-for="status in systemStatus" :key="status.label">
          <div class="status-icon">{{ status.icon }}</div>
          <div class="status-content">
            <div class="status-label">{{ status.label }}</div>
            <div class="status-value" :class="status.status">{{ status.value }}</div>
          </div>
          <div class="status-progress">
            <el-progress
                :percentage="status.percentage"
                :status="status.status"
                :stroke-width="6"
                :show-text="false"
            />
          </div>
        </div>
      </div>

      <div class="quick-actions">
        <div class="action-title">快捷操作</div>
        <div class="action-buttons">
          <el-button
              v-for="action in quickActions"
              :key="action.label"
              :type="action.type"
              size="small"
              class="action-btn"
              @click="handleQuickAction(action)"
          >
            <el-icon><component :is="action.icon" /></el-icon>
            {{ action.label }}
          </el-button>
        </div>
      </div>

      <div class="recent-alerts">
        <div class="alert-title">
          <span>实时预警</span>
          <el-badge :value="alerts.length" :max="99" type="danger" />
        </div>
        <div class="alert-list">
          <div class="alert-item" v-for="alert in alerts.slice(0, 4)" :key="alert.id">
            <div class="alert-icon" :class="alert.type">{{ alert.icon }}</div>
            <div class="alert-content">
              <div class="alert-message">{{ alert.message }}</div>
              <div class="alert-time">{{ alert.time }}</div>
            </div>
          </div>
        </div>
      </div>

      <div class="user-info">
        <el-avatar :size="40" :src="userInfo.avatar || defaultAvatar" />
        <div class="user-details">
          <div class="user-name">{{ userInfo.name || '管理员' }}</div>
          <div class="user-role">{{ userInfo.role || '系统管理员' }}</div>
        </div>
        <el-button type="text" size="small" @click="logout" class="logout-btn">
          <el-icon><SwitchButton /></el-icon>
        </el-button>
      </div>
    </el-aside>
  </el-container>
</template>

<script setup>
import { ref, reactive, computed ,onMounted, onUnmounted } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { SwitchButton, Search, Download, Setting, Bell } from '@element-plus/icons-vue'

const router = useRouter()
const route = useRoute()

// 侧边栏状态
const leftSidebarOpen = ref(false)
const rightSidebarOpen = ref(false)

// 切换侧边栏
const toggleLeftSidebar = () => {
  leftSidebarOpen.value = !leftSidebarOpen.value
  rightSidebarOpen.value = false
}

const toggleRightSidebar = () => {
  rightSidebarOpen.value = !rightSidebarOpen.value
  leftSidebarOpen.value = false
}

const closeAllSidebars = () => {
  leftSidebarOpen.value = false
  rightSidebarOpen.value = false
}

// 获取子菜单的完整路径
const getChildFullPath = (parentRoute, childRoute) => {
  // 确保路径格式正确：去掉可能的前导斜杠
  const parentPath = parentRoute.path
  const childPath = childRoute.path.replace(/^\//, '') // 移除子路径前导斜杠
  return `${parentPath}/${childPath}`
}

// 点击外部关闭侧边栏
const handleClickOutside = (event) => {
  const leftAside = document.querySelector('.left-aside')
  const rightAside = document.querySelector('.right-aside')
  const toggleBtn = document.querySelector('.mobile-menu-toggle')
  const rightToggleBtn = document.querySelector('.mobile-menu-toggle.right')
  
  if (
    leftSidebarOpen.value &&
    !leftAside.contains(event.target) &&
    !toggleBtn.contains(event.target)
  ) {
    leftSidebarOpen.value = false
  }
  
  if (
    rightSidebarOpen.value &&
    !rightAside.contains(event.target) &&
    !rightToggleBtn.contains(event.target)
  ) {
    rightSidebarOpen.value = false
  }
}

onMounted(() => {
  document.addEventListener('click', handleClickOutside)
})

onUnmounted(() => {
  document.removeEventListener('click', handleClickOutside)
})

// 获取当前激活的菜单
const activeMenu = computed(() => {
  // 处理嵌套路由的情况
  const matched = route.matched
  if (matched.length > 1) {
    // 如果是子路由，返回父路由的路径来激活父菜单
    const parentRoute = matched[matched.length - 2]
    return parentRoute.path
  }
  return route.path
})

const defaultAvatar = 'https://cube.elemecdn.com/3/7c/3ea6beec64369c2642b92c6726f1epng.png'

// 用户信息
const userInfo = computed(() => {
  const info = localStorage.getItem('userInfo')
  return info ? JSON.parse(info) : {}
})

// 获取所有路由
const allRoutes = computed(() => {
  const mainRoute = router.options.routes.find(r => r.name === 'MainLayout')
  return mainRoute?.children || []
})

// 按模块分组路由
const farmingRoutes = computed(() => {
  return allRoutes.value.filter(route => 
    route.meta?.section === '养殖管理' && 
    route.meta?.showInMenu !== false &&
    !route.children // 只显示没有子菜单的路由
  )
})

// 监管端路由（单独处理带子菜单的监管端）
const supervisionRoutes = computed(() => {
  return allRoutes.value.filter(route => 
    route.meta?.section === '监管端' && 
    route.meta?.showInMenu !== false &&
    route.children && route.children.length > 0
  )
})

// 核心功能路由（排除养殖管理）
const coreRoutes = computed(() => {
  return allRoutes.value.filter(route => 
    route.meta?.section === '核心功能' && 
    route.meta?.showInMenu !== false
  )
})

// 有子菜单的父级路由（五个核心菜单）
const parentRoutes = computed(() => {
  return coreRoutes.value.filter(route => 
    route.children && route.children.length > 0 &&
    route.meta?.hasChildren
  ).map(route => {
    // 确保每个父路由都有redirect到第一个子菜单
    if (!route.redirect && route.children && route.children.length > 0) {
      return {
        ...route,
        redirect: route.path + '/'+ route.children[0].path
      }
    }
    return route
  })
})

// =========== 从第一个文件移动的代码 ===========
// 系统状态
const systemStatus = [
  { label: '水质监测', value: '良好', icon: '💧', percentage: 92, status: 'success' },
  { label: '设备在线率', value: '95%', icon: '📡', percentage: 95, status: 'success' },
  { label: '数据存储', value: '78%', icon: '💾', percentage: 78, status: 'warning' },
  { label: '系统负载', value: '42%', icon: '⚙️', percentage: 42, status: 'success' }
]

// 快捷操作
const quickActions = [
  { label: '数据查询', type: 'primary', icon: Search, action: 'search' },
  { label: '报表导出', type: 'success', icon: Download, action: 'export' },
  { label: '系统设置', type: 'info', icon: Setting, action: 'settings' },
  { label: '预警中心', type: 'warning', icon: Bell, action: 'alerts' }
]

// 实时预警
const alerts = [
  { id: 1, type: 'warning', icon: '⚠️', message: '恒兴惠州养殖基地水质异常', time: '5分钟前' },
  { id: 2, type: 'danger', icon: '🚨', message: '太二河源东源工厂化基地网箱密度超标', time: '15分钟前' },
  { id: 3, type: 'info', icon: 'ℹ️', message: '设备离线: 恒兴南沙养殖基地', time: '30分钟前' },
  { id: 4, type: 'success', icon: '✅', message: '太二佛山土塘养殖基地尾水处理已完成', time: '1小时前' }
]

// 快捷操作处理
const handleQuickAction = (action) => {
  switch (action.action) {
    case 'alerts':
      router.push('/emergency-management')
      break
    case 'search':
      // 打开搜索面板
      break
    case 'export':
      // 导出数据
      break
    case 'settings':
      // 系统设置
      break
  }
}

// 退出登录
const logout = () => {
  localStorage.removeItem('token')
  localStorage.removeItem('userInfo')
  router.push('/login')
}
// =========== 结束移动的代码 ===========
</script>

<style scoped lang="scss">
.main-layout {
  height: 100vh;
  background: linear-gradient(135deg, #0a1929 0%, #0c1e32 30%, #0a1426 70%, #050c1a 100%);
  display: flex;
  position:relative;
  overflow: hidden;

  &::before {
    content: '';
    position: absolute;
    top: 0;
    left: 0;
    right: 0;
    bottom: 0;
    background:
        radial-gradient(circle at 20% 30%, rgba(0, 100, 200, 0.1) 0%, transparent 50%),
        radial-gradient(circle at 80% 70%, rgba(0, 150, 255, 0.08) 0%, transparent 50%),
        repeating-linear-gradient(0deg,
            transparent,
            transparent 2px,
            rgba(0, 100, 200, 0.03) 2px,
            rgba(0, 100, 200, 0.03) 4px);
    pointer-events: none;
    z-index: 0;
  }
}

/* 左侧边栏样式 */
.left-aside {
  background: rgba(10, 30, 60, 0.8);
  backdrop-filter: blur(10px);
  border-right: 1px solid rgba(0, 150, 255, 0.1);
  box-shadow: 5px 0 30px rgba(0, 0, 0, 0.3);
  display: flex;
  flex-direction: column;
  z-index: 10;
  position: relative;

  &::after {
    content: '';
    position: absolute;
    top: 0;
    right: 0;
    bottom: 0;
    width: 1px;
    background: linear-gradient(to bottom,
        transparent,
        rgba(0, 200, 255, 0.3),
        transparent);
  }
}

.aside-header {
  padding: 30px 20px;
  border-bottom: 1px solid rgba(0, 150, 255, 0.1);
}

.logo-container {
  display: flex;
  align-items: center;
  gap: 15px;

  .logo-icon {
    position: relative;
    width: 50px;
    height: 50px;

    .logo-wave {
      position: absolute;
      top: 50%;
      left: 50%;
      transform: translate(-50%, -50%);
      width: 40px;
      height: 40px;
      background: radial-gradient(circle,
          rgba(0, 168, 232, 0.6) 0%,
          transparent 70%);
      border-radius: 50%;
      animation: wavePulse 3s infinite;
    }

    .logo-circle {
      position: absolute;
      top: 50%;
      left: 50%;
      transform: translate(-50%, -50%);
      width: 30px;
      height: 30px;
      border: 2px solid #00a8e8;
      border-radius: 50%;

      &::before {
        content: '';
        position: absolute;
        top: 50%;
        left: 50%;
        transform: translate(-50%, -50%);
        width: 15px;
        height: 15px;
        border: 2px solid #00a8e8;
        border-radius: 50%;
        opacity: 0.7;
      }
    }
  }

  .logo-text {
    h3 {
      margin: 0;
      font-size: 18px;
      font-weight: 700;
      color: #00a8e8;
      letter-spacing: 1px;
    }

    p {
      margin: 5px 0 0;
      font-size: 12px;
      color: rgba(160, 208, 255, 0.6);
    }
  }
}

.menu-content {
  flex: 1;
  overflow-y: auto;
  overflow-x: hidden;
  /* 确保滚动区域背景为深色 */
  background: transparent;
}

.menu-section {
  padding: 20px 0;

  .section-title {
    color: rgba(160, 208, 255, 0.5);
    font-size: 12px;
    text-transform: uppercase;
    letter-spacing: 1px;
    padding: 0 20px 15px;
    border-bottom: 1px solid rgba(0, 150, 255, 0.1);
    margin-bottom: 10px;
  }
}

.vertical-menu {
  border-right: none;
  background: transparent;

  /* 普通菜单项样式（养殖管理） */
  :deep(.el-menu-item) {
    &.menu-item {
      margin: 5px 10px;
      border-radius: 8px;
      height: 50px;
      line-height: 50px;
      transition: all 0.3s;
      position: relative;
      overflow: hidden;
      display: flex;
      align-items: center;
      padding: 0 15px;
      background: rgba(5, 20, 40, 0.8); /* 普通菜单深色背景 */

      &:hover {
        background: rgba(0, 168, 232, 0.15); /* hover深色背景 */
        transform: translateX(5px);

        .menu-indicator {
          opacity: 1;
          transform: translateX(0);
        }
      }

      &.is-active {
        background: linear-gradient(90deg,
            rgba(0, 168, 232, 0.2),
            rgba(0, 168, 232, 0.1));
        border-left: 3px solid #00a8e8;
        box-shadow: 0 2px 10px rgba(0, 168, 232, 0.2);

        .menu-text {
          color: #00ffff;
        }

        .menu-icon {
          transform: scale(1.1);
          color: #00ffff;
        }
      }

      .menu-icon {
        font-size: 20px;
        margin-right: 12px;
        transition: all 0.3s;
        flex-shrink: 0;
        width: 24px;
        height: 24px;
        display: flex;
        align-items: center;
        justify-content: center;
        color: rgba(224, 247, 255, 0.8);
      }

      .menu-text {
        font-size: 14px;
        color: #e0f7ff;
        font-weight: 500;
        flex: 1;
        white-space: nowrap;
        overflow: hidden;
        text-overflow: ellipsis;
      }

      .menu-indicator {
        position: absolute;
        right: 15px;
        top: 50%;
        transform: translateX(-10px) translateY(-50%);
        width: 6px;
        height: 6px;
        background: #00ffff;
        border-radius: 50%;
        opacity: 0;
        transition: all 0.3s;
        box-shadow: 0 0 10px #00ffff;
      }
    }
  }
  
  :deep(.el-sub-menu) {
    &.parent-menu {
      .el-sub-menu__title {
        margin: 5px 10px;
        border-radius: 8px;
        height: 50px;
        transition: all 0.3s;
        position: relative;
        overflow: hidden;
        display: flex;
        align-items: center;
        background: rgba(5, 20, 40, 0.8); /* 深色背景 */
        padding: 0 15px;

        &:hover {
          background: rgba(0, 168, 232, 0.15); /* hover深色背景 */
          transform: translateX(5px);

          .menu-indicator {
            opacity: 1;
            transform: translateX(0);
          }
        }

        /* 父菜单激活状态 */
        &.is-active,
        &.is-opened {
          background: linear-gradient(90deg,
              rgba(0, 168, 232, 0.2),
              rgba(0, 168, 232, 0.1));
          border-left: 3px solid #00a8e8;
          box-shadow: 0 2px 10px rgba(0, 168, 232, 0.2);

          .menu-text {
            color: #00ffff;
          }

          .menu-icon {
            transform: scale(1.1);
            color: #00ffff;
          }
        }

        .menu-icon {
          font-size: 20px;
          margin-right: 12px;
          transition: all 0.3s;
          flex-shrink: 0;
          width: 24px;
          height: 24px;
          display: flex;
          align-items: center;
          justify-content: center;
          color: rgba(224, 247, 255, 0.8);
        }

        .menu-text {
          font-size: 14px;
          color: #f5f4f2;
          font-weight: 500;
          flex: 1;
          white-space: nowrap;
          overflow: hidden;
          text-overflow: ellipsis;
        }

        .menu-indicator {
          display: none; /* 父菜单不需要指示器，用箭头代替 */
        }

        /* 箭头图标 */
        .el-sub-menu__icon-arrow {
          position: absolute;
          right: 15px;
          top: 50%;
          transform: translateY(-50%);
          color: rgba(160, 208, 255, 0.6);
          font-size: 12px;
          margin-top: 0;
        }
      }

      /* 子菜单容器样式 */
      .el-menu {
        background: rgba(0, 15, 30, 0.9); /* 更深的子菜单背景 */
        border-radius: 0 0 8px 8px;
        overflow: hidden;
        margin: 0 10px;
        padding: 5px 0;
        
        /* 子菜单项样式 */
        .el-menu-item {
          &.submenu-item {
            height: 36px !important;
            line-height: 36px !important;
            margin: 1px 0 !important;
            border-radius: 4px !important;
            padding-left: 46px !important;
            padding-right: 10px !important;
            transition: all 0.2s;
            position: relative;
            background: rgba(5, 25, 45, 0.8); /* 子菜单深色背景 */
            color: rgba(224, 247, 255, 0.8);

            &:hover {
              background: rgba(0, 168, 232, 0.1) !important; /* hover深色背景 */
              color: #e0f7ff;
              transform: translateX(3px);
            }

            &.is-active {
              background: rgba(0, 168, 232, 0.15) !important; /* 激活态深色背景 */
              color: #00ffff;
              font-weight: 500;
              
              &::before {
                content: '';
                position: absolute;
                left: 30px;
                top: 50%;
                transform: translateY(-50%);
                width: 4px;
                height: 4px;
                background: #00ffff;
                border-radius: 50%;
                box-shadow: 0 0 8px #00ffff;
              }
            }

            .submenu-text {
              font-size: 13px;
              color: inherit;
              transition: all 0.2s;
              display: block;
              white-space: nowrap;
              overflow: hidden;
              text-overflow: ellipsis;
            }
          }
        }
      }
    }
  }
}

.aside-footer {
  padding: 20px;
  border-top: 1px solid rgba(0, 150, 255, 0.1);
  background: rgba(0, 20, 40, 0.9); /* 底部深色背景增强 */
  margin-top: auto;

  .data-stats {
    .stat-item {
      display: flex;
      justify-content: space-between;
      align-items: center;
      margin-bottom: 12px;

      &:last-child {
        margin-bottom: 0;
      }

      .stat-label {
        color: rgba(160, 208, 255, 0.6);
        font-size: 13px;
      }

      .stat-value {
        color: #00ffff;
        font-size: 16px;
        font-weight: 600;
      }
    }
  }
}

/* 中间主内容区域 */
.center-main {
  flex: 1;
  padding: 20px;
  display: flex;
  position: relative;
  z-index: 1;
  overflow: auto;

  &::before {
    content: '';
    position: absolute;
    top: 0;
    left: 0;
    right: 0;
    bottom: 0;
    background:
        radial-gradient(circle at center,
            rgba(0, 100, 200, 0.15) 0%,
            transparent 70%);
    pointer-events: none;
    z-index: 0;
  }

  .router-view-content {
    width: 100%;
    height: 100%;
    position: relative;
    z-index: 2;
  }
}

/* =========== 从第一个文件移动的右侧边栏样式 =========== */
.right-aside {
  background: rgba(10, 30, 60, 0.8);
  backdrop-filter: blur(10px);
  border-left: 1px solid rgba(0, 150, 255, 0.1);
  box-shadow: -5px 0 30px rgba(0, 0, 0, 0.3);
  display: flex;
  flex-direction: column;
  z-index: 10;
  position: relative;

  &::before {
    content: '';
    position: absolute;
    top: 0;
    left: 0;
    bottom: 0;
    width: 1px;
    background: linear-gradient(to bottom,
        transparent,
        rgba(0, 200, 255, 0.3),
        transparent);
  }
}

.right-header {
  padding: 25px 20px;
  border-bottom: 1px solid rgba(0, 150, 255, 0.1);

  h3 {
    margin: 0 0 10px;
    font-size: 18px;
    color: #00a8e8;
    font-weight: 700;
  }

  .system-status {
    display: flex;
    align-items: center;
    gap: 8px;

    .status-dot {
      width: 8px;
      height: 8px;
      border-radius: 50%;

      &.active {
        background: #00ff88;
        box-shadow: 0 0 10px #00ff88;
        animation: statusPulse 2s infinite;
      }
    }

    .status-text {
      color: rgba(160, 208, 255, 0.7);
      font-size: 14px;
    }
  }
}

.status-section {
  padding: 20px;
  border-bottom: 1px solid rgba(0, 150, 255, 0.1);

  .status-item {
    display: flex;
    align-items: center;
    gap: 15px;
    margin-bottom: 20px;

    &:last-child {
      margin-bottom: 0;
    }

    .status-icon {
      font-size: 24px;
      width: 40px;
      height: 40px;
      display: flex;
      align-items: center;
      justify-content: center;
      background: rgba(0, 100, 200, 0.2);
      border-radius: 10px;
    }

    .status-content {
      flex: 1;

      .status-label {
        color: #e0f7ff;
        font-size: 13px;
        margin-bottom: 4px;
      }

      .status-value {
        color: #00ff88;
        font-size: 16px;
        font-weight: 600;

        &.warning {
          color: #ffaa00;
        }

        &.danger {
          color: #ff4d4f;
        }
      }
    }

    .status-progress {
      width: 60px;
    }
  }
}

.quick-actions {
  padding: 20px;
  border-bottom: 1px solid rgba(0, 150, 255, 0.1);

  .action-title {
    color: rgba(160, 208, 255, 0.7);
    font-size: 14px;
    margin-bottom: 15px;
  }

  .action-buttons {
    display: grid;
    grid-template-columns: 1fr 1fr;
    gap: 10px;

    .action-btn {
      width: 100%;
      justify-content: flex-start;
      padding: 8px 12px;
      border-radius: 6px;
      transition: all 0.3s;

      &:hover {
        transform: translateY(-2px);
        box-shadow: 0 5px 15px rgba(0, 0, 0, 0.2);
      }
    }
  }
}

.recent-alerts {
  padding: 20px;
  border-bottom: 1px solid rgba(0, 150, 255, 0.1);
  flex: 1;

  .alert-title {
    display: flex;
    justify-content: space-between;
    align-items: center;
    color: rgba(160, 208, 255, 0.7);
    font-size: 14px;
    margin-bottom: 15px;
  }

  .alert-list {
    .alert-item {
      display: flex;
      align-items: center;
      gap: 12px;
      padding: 10px 0;
      border-bottom: 1px solid rgba(0, 150, 255, 0.1);

      &:last-child {
        border-bottom: none;
      }

      .alert-icon {
        font-size: 18px;
        width: 36px;
        height: 36px;
        display: flex;
        align-items: center;
        justify-content: center;
        border-radius: 8px;

        &.warning {
          background: rgba(255, 170, 0, 0.2);
          color: #ffaa00;
        }

        &.danger {
          background: rgba(255, 77, 79, 0.2);
          color: #ff4d4f;
        }

        &.info {
          background: rgba(0, 168, 232, 0.2);
          color: #00a8e8;
        }

        &.success {
          background: rgba(0, 255, 136, 0.2);
          color: #00ff88;
        }
      }

      .alert-content {
        flex: 1;

        .alert-message {
          color: #e0f7ff;
          font-size: 13px;
          margin-bottom: 2px;
        }

        .alert-time {
          color: rgba(160, 208, 255, 0.6);
          font-size: 11px;
        }
      }
    }
  }
}

.user-info {
  padding: 15px 20px;
  display: flex;
  align-items: center;
  gap: 12px;
  border-top: 1px solid rgba(0, 150, 255, 0.1);

  .user-details {
    flex: 1;

    .user-name {
      color: #e0f7ff;
      font-size: 14px;
      font-weight: 600;
    }

    .user-role {
      color: rgba(160, 208, 255, 0.6);
      font-size: 12px;
    }
  }

  .logout-btn {
    color: rgba(255, 77, 79, 0.7);

    &:hover {
      color: #ff4d4f;
    }
  }
}
/* =========== 结束移动的样式 =========== */

/* 动画定义 */
@keyframes wavePulse {
  0%, 100% {
    opacity: 0.5;
    transform: translate(-50%, -50%) scale(1);
  }
  50% {
    opacity: 1;
    transform: translate(-50%, -50%) scale(1.1);
  }
}

@keyframes statusPulse {
  0%, 100% {
    opacity: 1;
  }
  50% {
    opacity: 0.5;
  }
}

/* 页面切换动画 */
.fade-transform-enter-active,
.fade-transform-leave-active {
  transition: all 0.3s ease;
}

.fade-transform-enter-from {
  opacity: 0;
  transform: translateY(-10px);
}

.fade-transform-leave-to {
  opacity: 0;
  transform: translateY(10px);
}

/* 响应式设计 */
@media (max-width: 1200px) {
  .main-layout {
    flex-direction: column;
  }

  .left-aside,
  .right-aside {
    width: 100%;
    height: auto;
    border-right: none;
    border-left: none;
  }

  .left-aside {
    border-bottom: 1px solid rgba(0, 150, 255, 0.1);
  }

  .right-aside {
    border-top: 1px solid rgba(0, 150, 255, 0.1);
  }

  .center-main {
    min-height: 500px;
  }
}

/* =========== 优化响应式设计 =========== */

/* 中等屏幕：侧边栏缩小 */
@media (max-width: 1200px) {
  .main-layout {
    flex-direction: row !important; /* 保持水平布局 */
  }
  
  .left-aside {
    width: 70px !important; /* 缩小的侧边栏 */
    overflow: hidden;
    transition: width 0.3s ease;
  }
  
  .right-aside {
    width: 70px !important;
    overflow: hidden;
  }
  
  .center-main {
    flex: 1;
    min-width: 0; /* 重要：允许内容收缩 */
    padding: 15px !important;
  }
  
  /* 隐藏菜单文字，只显示图标 */
  .menu-text,
  .section-title,
  .logo-text,
  .aside-footer,
  .right-header h3,
  .status-label,
  .action-title,
  .alert-title span,
  .user-details,
  .quick-actions .action-btn span,
  .system-status .status-text {
    display: none !important;
  }
  
  /* 调整图标位置 */
  .menu-icon,
  .status-icon,
  .alert-icon {
    margin: 0 auto !important;
    text-align: center !important;
  }
  
  /* 调整菜单项 */
  .menu-item,
  .parent-menu .el-sub-menu__title {
    padding: 0 !important;
    justify-content: center !important;
    height: 50px !important;
  }
  
  /* 隐藏子菜单 */
  .el-menu--inline {
    display: none !important;
  }
  
  /* 鼠标悬停时展开 */
  .left-aside:hover {
    width: 280px !important;
  }
  
  .left-aside:hover .menu-text,
  .left-aside:hover .logo-text,
  .left-aside:hover .section-title {
    display: block !important;
  }
}

/* 平板设备：侧边栏可切换 */
@media (max-width: 992px) {
  .main-layout {
    position: relative;
  }
  
  /* 添加汉堡菜单按钮 */
  .mobile-menu-toggle {
    display: block !important;
    position: fixed;
    top: 15px;
    left: 15px;
    z-index: 1001;
    background: #00a8e8;
    color: white;
    border: none;
    padding: 10px 12px;
    border-radius: 4px;
    cursor: pointer;
    font-size: 18px;
  }
  
  /* 右侧汉堡菜单按钮 */
  .mobile-menu-toggle.right {
    left: auto;
    right: 15px;
  }
  
  /* 默认隐藏侧边栏 */
  .left-aside,
  .right-aside {
    position: fixed;
    top: 0;
    bottom: 0;
    z-index: 1000;
    width: 280px;
    transform: translateX(-100%);
    transition: transform 0.3s ease;
  }
  
  .right-aside {
    left: auto;
    right: 0;
    transform: translateX(100%);
  }
  
  /* 侧边栏激活状态 */
  .left-aside.active,
  .right-aside.active {
    transform: translateX(0);
  }
  
  /* 主内容区全宽 */
  .center-main {
    width: 100% !important;
    margin: 0 !important;
    padding: 60px 15px 15px !important; /* 为菜单按钮留出空间 */
  }
  
  /* 遮罩层 */
  .sidebar-overlay {
    display: none;
    position: fixed;
    top: 0;
    left: 0;
    right: 0;
    bottom: 0;
    background: rgba(0, 0, 0, 0.5);
    z-index: 999;
  }
  
  .sidebar-overlay.active {
    display: block;
  }
}

/* 手机设备：进一步优化 */
@media (max-width: 768px) {
  .center-main {
    padding: 60px 10px 10px !important;
  }
  
  /* 隐藏侧边栏中的一些次要内容 */
  .aside-footer,
  .quick-actions,
  .recent-alerts {
    display: none;
  }
  
  /* 调整用户信息区域 */
  .user-info {
    padding: 10px;
    justify-content: center;
  }
}

/* 小手机设备 */
@media (max-width: 480px) {
  .center-main {
    padding: 50px 8px 8px !important;
  }
  
  .mobile-menu-toggle {
    padding: 8px 10px;
    font-size: 16px;
  }
}

</style>