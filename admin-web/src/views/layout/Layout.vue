<!-- src/views/layout/Layout.vue -->
<template>
  <el-container class="main-layout">
    <!-- 左侧养殖管理菜单 -->
    <el-aside width="280px" class="left-aside">
      <div class="aside-header">
        <div class="logo-container">
          <div class="logo-icon">
            <div class="logo-wave"></div>
            <div class="logo-circle"></div>
          </div>
          <div class="logo-text">
            <h3>智慧水产</h3>
            <p>综合管理系统</p>
          </div>
        </div>
      </div>

      <div class="menu-section">
        <div class="section-title">养殖管理</div>
        <el-menu
            :default-active="activeMenu"
            class="vertical-menu"
            :router="true"
        >
          <el-menu-item index="/dashboard" class="menu-item">
            <div class="menu-icon">🏠</div>
            <span class="menu-text">鱼缸首页</span>
            <div class="menu-indicator"></div>
          </el-menu-item>

          <el-menu-item index="/main-dashboard" class="menu-item">
            <div class="menu-icon">📊</div>
            <span class="menu-text">综合看板</span>
            <div class="menu-indicator"></div>
          </el-menu-item>

          <el-menu-item index="/farmer-dashboard" class="menu-item">
            <div class="menu-icon">👨‍🌾</div>
            <span class="menu-text">养殖户端</span>
            <div class="menu-indicator"></div>
          </el-menu-item>

          <el-menu-item index="/public-dashboard" class="menu-item">
            <div class="menu-icon">👥</div>
            <span class="menu-text">公众端</span>
            <div class="menu-indicator"></div>
          </el-menu-item>
        </el-menu>
      </div>

      <div class="menu-section">
        <div class="section-title">核心功能</div>
        <el-menu
            :default-active="activeMenu"
            class="vertical-menu"
            :router="true"
        >
          <el-submenu index="marine-supervision" class="submenu">
            <template #title>
              <div class="menu-icon">🌊</div>
              <span class="menu-text">海域监管</span>
              <div class="menu-badge" v-if="warningCount.marine > 0">{{ warningCount.marine }}</div>
            </template>
            <el-menu-item index="/marine-supervision/illegal-breeding" class="submenu-item">
              <span class="submenu-text">违规养殖识别</span>
            </el-menu-item>
            <el-menu-item index="/marine-supervision/density-control" class="submenu-item">
              <span class="submenu-text">养殖密度管控</span>
            </el-menu-item>
            <el-menu-item index="/marine-supervision/trash-management" class="submenu-item">
              <span class="submenu-text">海漂垃圾治理</span>
            </el-menu-item>
            <el-menu-item index="/marine-supervision/tailwater-monitor" class="submenu-item">
              <span class="submenu-text">尾水排放监测</span>
            </el-menu-item>
          </el-submenu>

          <el-submenu index="precision-breeding" class="submenu">
            <template #title>
              <div class="menu-icon">🎯</div>
              <span class="menu-text">精准养殖</span>
            </template>
            <el-menu-item index="/precision-breeding/environment-monitor" class="submenu-item">
              <span class="submenu-text">环境监测</span>
            </el-menu-item>
            <el-menu-item index="/precision-breeding/disease-warning" class="submenu-item">
              <span class="submenu-text">病害预警</span>
            </el-menu-item>
            <el-menu-item index="/precision-breeding/smart-feeding" class="submenu-item">
              <span class="submenu-text">智能投喂</span>
            </el-menu-item>
          </el-submenu>

          <el-submenu index="traceability" class="submenu">
            <template #title>
              <div class="menu-icon">🔍</div>
              <span class="menu-text">溯源管理</span>
            </template>
            <el-menu-item index="/traceability/seed-trace" class="submenu-item">
              <span class="submenu-text">苗种溯源</span>
            </el-menu-item>
            <el-menu-item index="/traceability/breeding-record" class="submenu-item">
              <span class="submenu-text">养殖记录</span>
            </el-menu-item>
            <el-menu-item index="/traceability/product-grade" class="submenu-item">
              <span class="submenu-text">产品分级</span>
            </el-menu-item>
          </el-submenu>

          <el-submenu index="emergency-management" class="submenu">
            <template #title>
              <div class="menu-icon">🚨</div>
              <span class="menu-text">应急管理</span>
              <div class="menu-badge" v-if="warningCount.emergency > 0">{{ warningCount.emergency }}</div>
            </template>
            <el-menu-item index="/emergency-management/disaster-warning" class="submenu-item">
              <span class="submenu-text">灾害预警</span>
            </el-menu-item>
            <el-menu-item index="/emergency-management/disease-disposal" class="submenu-item">
              <span class="submenu-text">病害处置</span>
            </el-menu-item>
            <el-menu-item index="/emergency-management/law-enforcement" class="submenu-item">
              <span class="submenu-text">执法调度</span>
            </el-menu-item>
          </el-submenu>

          <el-submenu index="industry-service" class="submenu">
            <template #title>
              <div class="menu-icon">🏭</div>
              <span class="menu-text">产业服务</span>
            </template>
            <el-menu-item index="/industry-service/technical-training" class="submenu-item">
              <span class="submenu-text">技术培训</span>
            </el-menu-item>
            <el-menu-item index="/industry-service/financial-insurance" class="submenu-item">
              <span class="submenu-text">金融保险</span>
            </el-menu-item>
            <el-menu-item index="/industry-service/policy-docking" class="submenu-item">
              <span class="submenu-text">政策对接</span>
            </el-menu-item>
          </el-submenu>
        </el-menu>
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
import { ref, reactive, computed } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { SwitchButton, Search, Download, Setting, Bell } from '@element-plus/icons-vue'

const router = useRouter()
const route = useRoute()
const activeMenu = computed(() => route.path)
const defaultAvatar = 'https://cube.elemecdn.com/3/7c/3ea6beec64369c2642b92c6726f1epng.png'

// 用户信息
const userInfo = computed(() => {
  const info = localStorage.getItem('userInfo')
  return info ? JSON.parse(info) : {}
})

// 警告计数
const warningCount = reactive({
  marine: 3,
  emergency: 2
})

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
  { id: 1, type: 'warning', icon: '⚠️', message: '宁德三号养殖区水质异常', time: '5分钟前' },
  { id: 2, type: 'danger', icon: '🚨', message: '霞浦网箱密度超标', time: '15分钟前' },
  { id: 3, type: 'info', icon: 'ℹ️', message: '设备离线: 蕉城监测站', time: '30分钟前' },
  { id: 4, type: 'success', icon: '✅', message: '尾水处理已完成', time: '1小时前' }
]

// 快捷操作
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
</script>

<style scoped lang="scss">
.main-layout {
  height: 100vh;
  background: linear-gradient(135deg, #0a1929 0%, #0c1e32 30%, #0a1426 70%, #050c1a 100%);
  display: flex;
  position: relative;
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

  :deep(.el-submenu__title) {
    margin: 5px 10px;
    border-radius: 8px;
    height: 50px;
    transition: all 0.3s;
    position: relative;
    overflow: hidden;

    &:hover {
      background: rgba(0, 168, 232, 0.1);
      transform: translateX(5px);
    }

    .menu-icon {
      font-size: 20px;
      margin-right: 12px;
      transition: transform 0.3s;
    }

    .menu-text {
      font-size: 14px;
      color: #e0f7ff;
      font-weight: 500;
    }

    .menu-badge {
      position: absolute;
      right: 40px;
      top: 50%;
      transform: translateY(-50%);
      background: #ff4d4f;
      color: white;
      font-size: 10px;
      padding: 2px 6px;
      border-radius: 10px;
      min-width: 18px;
      text-align: center;
    }
  }

  :deep(.el-menu-item) {
    margin: 5px 10px;
    border-radius: 8px;
    height: 50px;
    transition: all 0.3s;
    position: relative;
    overflow: hidden;

    &:hover {
      background: rgba(0, 168, 232, 0.1);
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
      }
    }

    .menu-icon {
      font-size: 20px;
      margin-right: 12px;
      transition: transform 0.3s;
    }

    .menu-text {
      font-size: 14px;
      color: #e0f7ff;
      font-weight: 500;
    }

    .menu-badge {
      position: absolute;
      right: 15px;
      top: 50%;
      transform: translateY(-50%);
      background: #ff4d4f;
      color: white;
      font-size: 10px;
      padding: 2px 6px;
      border-radius: 10px;
      min-width: 18px;
      text-align: center;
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

  .submenu-item {
    height: 40px !important;
    margin: 2px 10px !important;
    border-radius: 6px !important;

    &:hover {
      background: rgba(0, 168, 232, 0.05) !important;
    }

    &.is-active {
      background: rgba(0, 168, 232, 0.1) !important;
      border-left: 2px solid #00a8e8 !important;
    }

    .submenu-text {
      font-size: 13px;
      color: rgba(224, 247, 255, 0.8);
    }
  }
}

.aside-footer {
  padding: 20px;
  border-top: 1px solid rgba(0, 150, 255, 0.1);
  background: rgba(0, 30, 60, 0.5);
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

/* 右侧边栏样式 */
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
</style>