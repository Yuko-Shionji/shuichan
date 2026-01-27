<template>
  <div id="app" :class="{ 'offline': !isOnline }">
    <!-- 网络状态指示器 -->
    <div v-if="!isOnline" class="network-indicator offline">
      <el-icon><Cellphone /></el-icon>
      当前处于离线状态，数据将在联网后自动同步
    </div>
    
    <!-- 主内容区域 -->
    <div class="main-container">
      <router-view />
    </div>
    
    <!-- 底部导航栏 -->
    <nav v-if="showNavbar" class="bottom-navbar">
      <router-link to="/" class="nav-item">
        <el-icon><HomeFilled /></el-icon>
        <span>首页</span>
      </router-link>
      <router-link to="/feed-records" class="nav-item">
        <el-icon><Food /></el-icon>
        <span>投喂</span>
      </router-link>
      <div class="nav-item add-btn" @click="showAddMenu = !showAddMenu">
        <el-icon><Plus /></el-icon>
      </div>
      <router-link to="/medication-records" class="nav-item">
        <el-icon><List /></el-icon>
        <span>用药记录</span>
      </router-link>
      <router-link to="/settings" class="nav-item">
        <el-icon><Setting /></el-icon>
        <span>设置</span>
      </router-link>
    </nav>
    
    <!-- 添加菜单弹窗 -->
    <div v-if="showAddMenu" class="add-menu-overlay" @click="showAddMenu = false">
      <div class="add-menu" @click.stop>
        <router-link to="/add-feed" @click="showAddMenu = false">
          <el-icon><Food /></el-icon>
          <span>添加投喂记录</span>
        </router-link>
        <router-link to="/add-medication" @click="showAddMenu = false">
          <el-icon><MedicineBox /></el-icon>
          <span>添加用药记录</span>
        </router-link>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted, onUnmounted } from 'vue'
import { useRoute } from 'vue-router'
import { HomeFilled, Food, List, Setting, Plus, Cellphone } from '@element-plus/icons-vue'
import { getSyncStatus } from '@/services/cacheService'

const route = useRoute()
const isOnline = ref(navigator.onLine)
const showNavbar = ref(true)
const showAddMenu = ref(false)
const syncStatus = ref({ pendingCount: 0 })

// 监听网络状态变化
const updateNetworkStatus = () => {
  isOnline.value = navigator.onLine
}

// 检查是否显示底部导航栏
const checkNavbarVisibility = () => {
  const hiddenRoutes = ['/login']
  showNavbar.value = !hiddenRoutes.includes(route.path)
}

// 更新同步状态
const updateSyncStatus = async () => {
  syncStatus.value = await getSyncStatus()
}

// 监听路由变化
route.path

onMounted(() => {
  window.addEventListener('online', updateNetworkStatus)
  window.addEventListener('offline', updateNetworkStatus)
  window.addEventListener('popstate', checkNavbarVisibility)
  
  checkNavbarVisibility()
  updateSyncStatus()
  
  // 定期更新同步状态
  setInterval(updateSyncStatus, 30000)
})

onUnmounted(() => {
  window.removeEventListener('online', updateNetworkStatus)
  window.removeEventListener('offline', updateNetworkStatus)
  window.removeEventListener('popstate', checkNavbarVisibility)
})
</script>

<style scoped>
#app {
  min-height: 100vh;
  background-color: #f5f7fa;
  position: relative;
}

.main-container {
  padding-bottom: 60px;
}

/* 网络状态指示器 */
.network-indicator {
  position: fixed;
  top: 0;
  left: 0;
  right: 0;
  padding: 8px 16px;
  font-size: 14px;
  z-index: 1000;
  display: flex;
  align-items: center;
  gap: 8px;
}

.network-indicator.offline {
  background-color: #f56c6c;
  color: white;
}

/* 底部导航栏 */
.bottom-navbar {
  position: fixed;
  bottom: 0;
  left: 0;
  right: 0;
  height: 60px;
  background-color: white;
  display: flex;
  justify-content: space-around;
  align-items: center;
  box-shadow: 0 -2px 10px rgba(0, 0, 0, 0.1);
  z-index: 100;
}

.nav-item {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 4px;
  color: #606266;
  text-decoration: none;
  font-size: 12px;
  padding: 8px;
  border-radius: 4px;
  transition: all 0.3s;
}

.nav-item.router-link-active {
  color: #409eff;
}

.nav-item:hover {
  background-color: #f0f0f0;
}

.nav-item .el-icon {
  font-size: 24px;
}

/* 添加按钮 */
.add-btn {
  width: 56px;
  height: 56px;
  background-color: #409eff;
  color: white;
  border-radius: 50%;
  display: flex;
  justify-content: center;
  align-items: center;
  box-shadow: 0 4px 12px rgba(64, 158, 255, 0.3);
  margin-bottom: 20px;
  transition: all 0.3s;
}

.add-btn:hover {
  transform: scale(1.1);
  box-shadow: 0 6px 16px rgba(64, 158, 255, 0.4);
}

.add-btn .el-icon {
  font-size: 28px;
}

/* 添加菜单 */
.add-menu-overlay {
  position: fixed;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background-color: rgba(0, 0, 0, 0.5);
  display: flex;
  justify-content: center;
  align-items: flex-end;
  z-index: 200;
}

.add-menu {
  background-color: white;
  border-radius: 16px 16px 0 0;
  padding: 20px;
  width: 100%;
  max-width: 500px;
  box-shadow: 0 -4px 20px rgba(0, 0, 0, 0.15);
  animation: slideUp 0.3s ease-out;
}

@keyframes slideUp {
  from {
    transform: translateY(100%);
  }
  to {
    transform: translateY(0);
  }
}

.add-menu a {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 16px;
  text-decoration: none;
  color: #303133;
  font-size: 16px;
  border-radius: 8px;
  transition: all 0.3s;
  margin-bottom: 12px;
}

.add-menu a:hover {
  background-color: #f5f7fa;
}

.add-menu a .el-icon {
  font-size: 24px;
  color: #409eff;
}
</style>