<!-- src/views/layout/Layout.vue -->
<template>
    <!-- 汉堡菜单按钮 -->
  <button class="mobile-menu-toggle" @click="toggleLeftSidebar">
    ☰
  </button>
  
  <!-- 遮罩层 -->
  <div class="sidebar-overlay" @click="closeAllSidebars"></div>
  
  <el-container class="main-layout">
    <!-- 左侧菜单栏 -->
    <el-aside 
      :width="isCollapsed ? '64px' : '280px'" 
      class="left-aside"
      :class="{ 'is-collapsed': isCollapsed, 'is-hovering': isHovering }"
      @mouseenter="handleAsideEnter"
      @mouseleave="handleAsideLeave"
    >
        <div class="aside-header">
          <div class="logo-container">
            <div class="logo-icon">
              <div class="logo-wave"></div>
              <div class="logo-circle"></div>
            </div>
            <div class="logo-text" v-show="!isCollapsed || isHovering">
              <h3>空-水-岸协同</h3>
              <p>水产养殖管理系统</p>
            </div>
          </div>
          <!-- 折叠控制按钮 -->
          <button class="collapse-toggle" @click="toggleCollapse" :title="isCollapsed ? '展开菜单' : '折叠菜单'">
            <span class="toggle-icon" :class="{ 'is-collapsed': isCollapsed }">◀</span>
          </button>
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
            <!-- 有子菜单的核心功能 -->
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
            
            <!-- 无子菜单的核心功能（如AI智能问答） -->
            <template v-for="route in singleRoutes" :key="route.path">
              <el-menu-item 
                :index="route.path"
                class="menu-item"
              >
                <div class="menu-icon">{{ route.meta.icon }}</div>
                <span class="menu-text">{{ route.meta.title }}</span>
                <div class="menu-indicator"></div>
              </el-menu-item>
            </template>
          </el-menu>
        </div>
      </div>

    </el-aside>

    <!-- 中间主内容区域 -->
    <el-main class="center-main expanded">
      <router-view v-slot="{ Component, route }">
        <transition name="fade-transform" mode="out-in">
          <component :is="Component" :key="route.fullPath" class="router-view-content" />
        </transition>
      </router-view>
    </el-main>
  </el-container>
</template>

<script setup>
import { ref, reactive, computed ,onMounted, onUnmounted } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { SwitchButton } from '@element-plus/icons-vue'

const router = useRouter()
const route = useRoute()

// 侧边栏状态
const leftSidebarOpen = ref(false)

// 菜单折叠状态
const isCollapsed = ref(false)
const isHovering = ref(false)
let hoverTimer = null

// 从localStorage读取折叠状态
const getStoredCollapseState = () => {
  const stored = localStorage.getItem('menuCollapsed')
  if (stored !== null) {
    return stored === 'true'
  }
  // 默认根据屏幕宽度决定
  return window.innerWidth < 1024
}

// 初始化折叠状态
isCollapsed.value = getStoredCollapseState()

// 切换折叠状态
const toggleCollapse = () => {
  isCollapsed.value = !isCollapsed.value
  localStorage.setItem('menuCollapsed', isCollapsed.value)
}

// 鼠标进入侧边栏
const handleAsideEnter = () => {
  if (hoverTimer) {
    clearTimeout(hoverTimer)
    hoverTimer = null
  }
  if (isCollapsed.value) {
    isHovering.value = true
  }
}

// 鼠标离开侧边栏
const handleAsideLeave = () => {
  if (isCollapsed.value) {
    hoverTimer = setTimeout(() => {
      isHovering.value = false
    }, 300)
  }
}

// 切换侧边栏
const toggleLeftSidebar = () => {
  leftSidebarOpen.value = !leftSidebarOpen.value
}

const closeAllSidebars = () => {
  leftSidebarOpen.value = false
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
  const toggleBtn = document.querySelector('.mobile-menu-toggle')
  
  if (
    leftSidebarOpen.value &&
    !leftAside.contains(event.target) &&
    !toggleBtn.contains(event.target)
  ) {
    leftSidebarOpen.value = false
  }
}

onMounted(() => {
  document.addEventListener('click', handleClickOutside)
  // 监听窗口大小变化，自动调整折叠状态
  window.addEventListener('resize', handleWindowResize)
})

onUnmounted(() => {
  document.removeEventListener('click', handleClickOutside)
  window.removeEventListener('resize', handleWindowResize)
  if (hoverTimer) {
    clearTimeout(hoverTimer)
  }
})

// 窗口大小变化处理
const handleWindowResize = () => {
  // 如果用户没有手动设置过折叠状态，则根据屏幕宽度自动调整
  const stored = localStorage.getItem('menuCollapsed')
  if (stored === null) {
    isCollapsed.value = window.innerWidth < 1024
  }
}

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

// 无子菜单的独立路由（如AI智能问答）
const singleRoutes = computed(() => {
  return coreRoutes.value.filter(route => 
    !route.children || route.children.length === 0
  )
})

// 退出登录
const logout = () => {
  localStorage.removeItem('token')
  localStorage.removeItem('userInfo')
  router.push('/login')
}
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
  transition: width 0.3s ease-in-out;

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
  
  /* 折叠状态 */
  &.is-collapsed {
    .logo-text,
    .section-title,
    .menu-text,
    .submenu-text,
    .menu-indicator {
      opacity: 0;
      visibility: hidden;
    }
    
    .aside-header {
      padding: 20px 12px;
    }
    
    .menu-section {
      .section-title {
        height: 0;
        padding: 0 12px;
        margin-bottom: 0;
        border-bottom: none;
        overflow: hidden;
      }
    }
    
    :deep(.el-menu-item) {
      &.menu-item {
        justify-content: center;
        padding: 0 !important;
        
        .menu-icon {
          margin-right: 0;
        }
      }
    }
    
    :deep(.el-sub-menu) {
      &.parent-menu {
        .el-sub-menu__title {
          justify-content: center;
          padding: 0 !important;
          
          .menu-icon {
            margin-right: 0;
          }
          
          .el-sub-menu__icon-arrow {
            display: none;
          }
        }
      }
    }
    
    /* 悬停展开状态 */
    &.is-hovering {
      width: 280px !important;
      
      .logo-text,
      .section-title,
      .menu-text,
      .submenu-text,
      .menu-indicator {
        opacity: 1;
        visibility: visible;
      }
      
      .aside-header {
        padding: 30px 20px;
      }
      
      .menu-section {
        .section-title {
          height: auto;
          padding: 0 20px 15px;
          margin-bottom: 10px;
          border-bottom: 1px solid rgba(0, 150, 255, 0.1);
        }
      }
      
      :deep(.el-menu-item) {
        &.menu-item {
          justify-content: flex-start;
          padding: 0 15px !important;
          
          .menu-icon {
            margin-right: 12px;
          }
        }
      }
      
      :deep(.el-sub-menu) {
        &.parent-menu {
          .el-sub-menu__title {
            justify-content: flex-start;
            padding: 0 15px !important;
            
            .menu-icon {
              margin-right: 12px;
            }
            
            .el-sub-menu__icon-arrow {
              display: block;
            }
          }
        }
      }
    }
  }
}

.aside-header {
  padding: 30px 20px;
  border-bottom: 1px solid rgba(0, 150, 255, 0.1);
  transition: padding 0.3s ease-in-out;
  position: relative;
}

.logo-container {
  display: flex;
  align-items: center;
  gap: 15px;

  .logo-icon {
    position: relative;
    width: 50px;
    height: 50px;
    flex-shrink: 0;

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
    transition: opacity 0.3s ease-in-out, visibility 0.3s ease-in-out;
    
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

.collapse-toggle {
  position: absolute;
  top: 20px;
  right: -12px;
  width: 24px;
  height: 24px;
  border-radius: 50%;
  background: rgba(0, 168, 232, 0.3);
  border: 1px solid rgba(0, 168, 232, 0.5);
  color: #00a8e8;
  cursor: pointer;
  display: flex;
  align-items: center;
  justify-content: center;
  transition: all 0.3s ease;
  z-index: 20;
  
  &:hover {
    background: rgba(0, 168, 232, 0.5);
    transform: scale(1.1);
  }
  
  .toggle-icon {
    font-size: 10px;
    transition: transform 0.3s ease;
    
    &.is-collapsed {
      transform: rotate(180deg);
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
    transition: all 0.3s ease-in-out;
    white-space: nowrap;
    overflow: hidden;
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
      background: rgba(5, 20, 40, 0.8);

      &:hover {
        background: rgba(0, 168, 232, 0.15);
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
        transition: opacity 0.3s ease-in-out, visibility 0.3s ease-in-out;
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
        background: rgba(5, 20, 40, 0.8);
        padding: 0 15px;

        &:hover {
          background: rgba(0, 168, 232, 0.15);
          transform: translateX(5px);

          .menu-indicator {
            opacity: 1;
            transform: translateX(0);
          }
        }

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
          transition: opacity 0.3s ease-in-out, visibility 0.3s ease-in-out;
        }

        .menu-indicator {
          display: none;
        }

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

      .el-menu {
        background: rgba(0, 15, 30, 0.9);
        border-radius: 0 0 8px 8px;
        overflow: hidden;
        margin: 0 10px;
        padding: 5px 0;
        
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
            background: rgba(5, 25, 45, 0.8);
            color: rgba(224, 247, 255, 0.8);

            &:hover {
              background: rgba(0, 168, 232, 0.1) !important;
              color: #e0f7ff;
              transform: translateX(3px);
            }

            &.is-active {
              background: rgba(0, 168, 232, 0.15) !important;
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
              transition: opacity 0.3s ease-in-out, visibility 0.3s ease-in-out;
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

  &.expanded {
    flex: auto; /* 扩展占据更多空间 */
  }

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

/* 平板设备：默认折叠菜单 */
@media (max-width: 1024px) {
  .left-aside {
    &.is-collapsed {
      width: 64px !important;
      
      .collapse-toggle {
        .toggle-icon {
          transform: rotate(180deg);
        }
      }
    }
  }
}

/* 桌面设备：默认展开菜单 */
@media (min-width: 1025px) {
  .left-aside {
    &:not(.is-collapsed) {
      width: 280px !important;
    }
  }
}

/* 动画关键帧 */
@keyframes wavePulse {
  0%, 100% {
    transform: translate(-50%, -50%) scale(1);
    opacity: 0.6;
  }
  50% {
    transform: translate(-50%, -50%) scale(1.2);
    opacity: 0.3;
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

/* 过渡动画 */
.fade-transform-enter-active,
.fade-transform-leave-active {
  transition: all 0.3s ease;
}

.fade-transform-enter-from,
.fade-transform-leave-to {
  opacity: 0;
  transform: translateX(-20px);
}
</style>