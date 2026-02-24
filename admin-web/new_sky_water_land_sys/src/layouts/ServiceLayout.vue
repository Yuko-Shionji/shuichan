<template>
  <div class="service-layout">
    <aside class="sidebar">
      <div class="logo">
        <el-icon class="logo-icon"><Drizzling /></el-icon>
        <span class="logo-text">服务端</span>
      </div>
      <el-menu
        :default-active="activeMenu"
        class="sidebar-menu"
        background-color="transparent"
        text-color="#c0c4cc"
        active-text-color="#67C23A"
        router
      >
        <el-sub-menu index="monitor">
          <template #title>
            <el-icon><Monitor /></el-icon>
            <span>养殖监测</span>
          </template>
          <el-menu-item index="/service/pond">塘口监测</el-menu-item>
          <el-menu-item index="/service/water-quality">水质监测预警</el-menu-item>
          <el-menu-item index="/service/fish-health">鱼群健康管理</el-menu-item>
        </el-sub-menu>
        <el-sub-menu index="farming">
          <template #title>
            <el-icon><Opportunity /></el-icon>
            <span>智能养殖</span>
          </template>
          <el-menu-item index="/service/feeding">精准投喂</el-menu-item>
          <el-menu-item index="/service/farming-recommend">农事推荐</el-menu-item>
        </el-sub-menu>
        <el-menu-item index="/service/cost-benefit">
          <el-icon><TrendCharts /></el-icon>
          <span>成本收益分析</span>
        </el-menu-item>
        <el-menu-item index="/service/market">
          <el-icon><DataLine /></el-icon>
          <span>市场行情</span>
        </el-menu-item>
      </el-menu>
      <div class="sidebar-footer">
        <el-button type="success" text @click="switchToSupervision">
          <el-icon><Switch /></el-icon>
          切换监管端
        </el-button>
      </div>
    </aside>
    <main class="main-content">
      <header class="header">
        <div class="header-left">
          <h1 class="page-title">{{ pageTitle }}</h1>
        </div>
        <div class="header-right">
          <div class="pond-selector">
            <el-select v-model="selectedPond" placeholder="选择塘口" size="default">
              <el-option label="全部塘口" value="all" />
              <el-option label="1号塘 - 生鱼" value="pond1" />
              <el-option label="2号塘 - 生鱼" value="pond2" />
              <el-option label="3号塘 - 罗虾" value="pond3" />
              <el-option label="4号塘 - 罗虾" value="pond4" />
              <el-option label="5号塘 - 罗虾" value="pond5" />
            </el-select>
          </div>
          <div class="header-info">
            <el-icon><Location /></el-icon>
            <span>恒兴南沙基地 · 500亩</span>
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
              <span class="user-name">养殖户</span>
            </div>
            <template #dropdown>
              <el-dropdown-menu>
                <el-dropdown-item>个人中心</el-dropdown-item>
                <el-dropdown-item>塘口管理</el-dropdown-item>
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
    <div class="ai-assistant-btn" @click="openAIAssistant">
      <el-icon><ChatDotRound /></el-icon>
      <span>AI助手</span>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted, onUnmounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { 
  Drizzling, Monitor, Opportunity, TrendCharts, DataLine,
  Switch, Location, Clock, User, Bell, ChatDotRound
} from '@element-plus/icons-vue'

const route = useRoute()
const router = useRouter()

const activeMenu = computed(() => route.path)
const pageTitle = computed(() => route.meta.title || '服务端')
const alertCount = ref(5)
const currentTime = ref('')
const selectedPond = ref('all')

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

const switchToSupervision = () => {
  router.push('/supervision/dashboard')
}

const openAIAssistant = () => {
  router.push('/ai-assistant')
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
.service-layout {
  display: flex;
  width: 100%;
  height: 100%;
  background: linear-gradient(135deg, #0d1b2a 0%, #1b2838 50%, #0d1b2a 100%);
  position: relative;
}

.sidebar {
  width: $sidebar-width;
  height: 100%;
  background: rgba(6, 18, 32, 0.95);
  border-right: 1px solid rgba(103, 194, 58, 0.3);
  display: flex;
  flex-direction: column;
  box-shadow: 2px 0 10px rgba(0, 0, 0, 0.3);
  
  .logo {
    height: $header-height;
    display: flex;
    align-items: center;
    justify-content: center;
    padding: 0 16px;
    border-bottom: 1px solid rgba(103, 194, 58, 0.15);
    
    .logo-icon {
      font-size: 28px;
      color: $success-color;
      margin-right: 8px;
    }
    
    .logo-text {
      font-size: $font-size-large;
      font-weight: 700;
      background: linear-gradient(135deg, #11998e 0%, #38ef7d 100%);
      -webkit-background-clip: text;
      -webkit-text-fill-color: transparent;
      background-clip: text;
    }
  }
  
  .sidebar-menu {
    flex: 1;
    border-right: none;
    padding: 8px 0;
    
    :deep(.el-sub-menu__title) {
      height: 48px;
      line-height: 48px;
      margin: 4px 8px;
      border-radius: 8px;
      
      &:hover {
        background: rgba(103, 194, 58, 0.1) !important;
      }
    }
    
    .el-menu-item {
      height: 44px;
      line-height: 44px;
      margin: 2px 8px 2px 20px;
      border-radius: 8px;
      transition: $transition-base;
      
      &:hover {
        background: rgba(103, 194, 58, 0.1) !important;
      }
      
      &.is-active {
        background: linear-gradient(90deg, rgba(103, 194, 58, 0.2) 0%, transparent 100%) !important;
        border-left: 3px solid $success-color;
        
        .el-icon {
          color: $success-color;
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
    border-top: 1px solid rgba(103, 194, 58, 0.15);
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
    border-bottom: 1px solid rgba(103, 194, 58, 0.3);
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
      }
    }
    
    .header-right {
      display: flex;
      align-items: center;
      gap: 20px;
      
      .pond-selector {
        :deep(.el-input__wrapper) {
          background: rgba(103, 194, 58, 0.1) !important;
          border-color: rgba(103, 194, 58, 0.3) !important;
        }
      }
      
      .header-info {
        display: flex;
        align-items: center;
        gap: 6px;
        font-size: $font-size-small;
        color: $text-color-regular;
        
        .el-icon {
          color: $success-color;
        }
      }
      
      .alert-badge {
        :deep(.el-badge__content) {
          background: $warning-color;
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

.ai-assistant-btn {
  position: fixed;
  right: 24px;
  bottom: 24px;
  width: 56px;
  height: 56px;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  border-radius: 50%;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  cursor: pointer;
  box-shadow: 0 4px 20px rgba(102, 126, 234, 0.4);
  transition: $transition-base;
  z-index: 100;
  
  &:hover {
    transform: scale(1.1);
    box-shadow: 0 6px 30px rgba(102, 126, 234, 0.6);
  }
  
  .el-icon {
    font-size: 24px;
    color: #fff;
  }
  
  span {
    font-size: 10px;
    color: #fff;
    margin-top: 2px;
  }
}
</style>
