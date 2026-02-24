<template>
  <div class="supervision-layout">
    <aside class="sidebar">
      <div class="logo">
        <el-icon class="logo-icon"><Drizzling /></el-icon>
        <span class="logo-text">监管端</span>
      </div>
      <el-menu
        :default-active="activeMenu"
        class="sidebar-menu"
        background-color="transparent"
        text-color="#c0c4cc"
        active-text-color="#409EFF"
        router
      >
        <el-menu-item index="/supervision/dashboard">
          <el-icon><DataBoard /></el-icon>
          <span>全域态势一张图</span>
        </el-menu-item>
        <el-menu-item index="/supervision/warning">
          <el-icon><Bell /></el-icon>
          <span>智能预警中心</span>
        </el-menu-item>
        <el-menu-item index="/supervision/violation">
          <el-icon><Warning /></el-icon>
          <span>违规行为追踪</span>
        </el-menu-item>
        <el-menu-item index="/supervision/enforcement">
          <el-icon><DocumentChecked /></el-icon>
          <span>闭环执法管理</span>
        </el-menu-item>
        <el-menu-item index="/supervision/traceability">
          <el-icon><Link /></el-icon>
          <span>质量安全溯源</span>
        </el-menu-item>
        <el-menu-item index="/supervision/device">
          <el-icon><Monitor /></el-icon>
          <span>设备智能运维</span>
        </el-menu-item>
      </el-menu>
      <div class="sidebar-footer">
        <el-button type="primary" text @click="switchToService">
          <el-icon><Switch /></el-icon>
          切换服务端
        </el-button>
      </div>
    </aside>
    <main class="main-content">
      <header class="header">
        <div class="header-left">
          <h1 class="page-title">{{ pageTitle }}</h1>
          <span class="page-subtitle">基于空-水-岸协同的水产养殖环境质量安全提升管理系统</span>
        </div>
        <div class="header-right">
          <div class="header-info">
            <el-icon><Location /></el-icon>
            <span>广东省 · 广州/佛山/肇庆</span>
          </div>
          <div class="header-info">
            <el-icon><Clock /></el-icon>
            <span>{{ currentTime }}</span>
          </div>
          <el-badge :value="alertCount" :max="99" class="alert-badge">
            <el-button :icon="Bell" circle />
          </el-badge>
          <el-dropdown trigger="click">
            <div class="user-info">
              <el-avatar :size="32" src="">
                <el-icon><User /></el-icon>
              </el-avatar>
              <span class="user-name">管理员</span>
            </div>
            <template #dropdown>
              <el-dropdown-menu>
                <el-dropdown-item>个人中心</el-dropdown-item>
                <el-dropdown-item>系统设置</el-dropdown-item>
                <el-dropdown-item divided @click="logout">退出登录</el-dropdown-item>
              </el-dropdown-menu>
            </template>
          </el-dropdown>
        </div>
      </header>
      <div class="content-wrapper">
        <router-view v-slot="{ Component }">
          <transition name="fade" mode="out-in">
            <component :is="Component" />
          </transition>
        </router-view>
      </div>
    </main>
  </div>
</template>

<script setup>
import { ref, computed, onMounted, onUnmounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { 
  Drizzling, DataBoard, Bell, Warning, DocumentChecked, 
  Link, Monitor, Switch, Location, Clock, User 
} from '@element-plus/icons-vue'

const route = useRoute()
const router = useRouter()

const activeMenu = computed(() => route.path)
const pageTitle = computed(() => route.meta.title || '监管端')
const alertCount = ref(12)
const currentTime = ref('')

let timer = null

const updateTime = () => {
  const now = new Date()
  currentTime.value = now.toLocaleString('zh-CN', {
    year: 'numeric',
    month: '2-digit',
    day: '2-digit',
    hour: '2-digit',
    minute: '2-digit',
    second: '2-digit'
  })
}

const switchToService = () => {
  router.push('/service/pond')
}

const logout = () => {
  router.push('/login')
}

onMounted(() => {
  updateTime()
  timer = setInterval(updateTime, 1000)
})

onUnmounted(() => {
  if (timer) clearInterval(timer)
})
</script>

<style lang="scss" scoped>
.supervision-layout {
  display: flex;
  width: 100%;
  height: 100%;
  background: linear-gradient(135deg, #0d1b2a 0%, #1b2838 50%, #0d1b2a 100%);
}

.sidebar {
  width: $sidebar-width;
  height: 100%;
  background: rgba(6, 18, 32, 0.95);
  border-right: 1px solid $border-color-base;
  display: flex;
  flex-direction: column;
  box-shadow: 2px 0 10px rgba(0, 0, 0, 0.3);
  
  .logo {
    height: $header-height;
    display: flex;
    align-items: center;
    justify-content: center;
    padding: 0 16px;
    border-bottom: 1px solid $border-color-light;
    
    .logo-icon {
      font-size: 28px;
      color: $primary-color;
      margin-right: 8px;
    }
    
    .logo-text {
      font-size: $font-size-large;
      font-weight: 700;
      background: linear-gradient(135deg, #00c6fb 0%, #005bea 100%);
      -webkit-background-clip: text;
      -webkit-text-fill-color: transparent;
      background-clip: text;
    }
  }
  
  .sidebar-menu {
    flex: 1;
    border-right: none;
    padding: 8px 0;
    
    .el-menu-item {
      height: 48px;
      line-height: 48px;
      margin: 4px 8px;
      border-radius: 8px;
      transition: $transition-base;
      
      &:hover {
        background: rgba(64, 158, 255, 0.1) !important;
      }
      
      &.is-active {
        background: linear-gradient(90deg, rgba(64, 158, 255, 0.2) 0%, transparent 100%) !important;
        border-left: 3px solid $primary-color;
        
        .el-icon {
          color: $primary-color;
        }
      }
      
      .el-icon {
        font-size: 18px;
        margin-right: 8px;
      }
    }
  }
  
  .sidebar-footer {
    padding: 16px;
    border-top: 1px solid $border-color-light;
  }
}

.main-content {
  flex: 1;
  display: flex;
  flex-direction: column;
  overflow: hidden;
  
  .header {
    height: $header-height;
    background: rgba(6, 18, 32, 0.8);
    border-bottom: 1px solid $border-color-base;
    display: flex;
    align-items: center;
    justify-content: space-between;
    padding: 0 24px;
    backdrop-filter: blur(10px);
    
    .header-left {
      display: flex;
      align-items: baseline;
      
      .page-title {
        font-size: $font-size-extra-large;
        font-weight: 600;
        color: $text-color-primary;
        margin-right: 16px;
      }
      
      .page-subtitle {
        font-size: $font-size-small;
        color: $text-color-secondary;
      }
    }
    
    .header-right {
      display: flex;
      align-items: center;
      gap: 20px;
      
      .header-info {
        display: flex;
        align-items: center;
        gap: 6px;
        font-size: $font-size-small;
        color: $text-color-regular;
        
        .el-icon {
          color: $primary-color;
        }
      }
      
      .alert-badge {
        :deep(.el-badge__content) {
          background: $danger-color;
        }
      }
      
      .user-info {
        display: flex;
        align-items: center;
        gap: 8px;
        cursor: pointer;
        
        .user-name {
          font-size: $font-size-base;
          color: $text-color-regular;
        }
      }
    }
  }
  
  .content-wrapper {
    flex: 1;
    overflow: hidden;
    padding: 16px;
  }
}
</style>
