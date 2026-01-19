<!-- src/views/layout/Layout.vue -->
<template>
  <el-container class="main-layout">
    <!-- 侧边栏 -->
    <el-aside
        :width="isCollapse ? '60px' : '220px'"
        class="sidebar"
        :class="{ 'collapsed': isCollapse }"
    >
      <div class="logo" :class="{ 'collapsed': isCollapse }">
        <img src="@/assets/logo.png" alt="Logo" />
        <span v-if="!isCollapse">宁德智慧水产</span>
      </div>
      <el-menu
          :default-active="$route.path"
          :collapse="isCollapse"
          :collapse-transition="false"
          router
          background-color="#0a2e5c"
          text-color="#bfcbd9"
          active-text-color="#409EFF"
          class="sidebar-menu"
      >
        <template v-for="item in routes" :key="item.path">
          <el-sub-menu v-if="item.children" :index="item.path">
            <template #title>
              <component :is="item.meta.icon" />
              <span>{{ item.meta.title }}</span>
            </template>
            <el-menu-item
                v-for="child in item.children"
                :key="child.path"
                :index="child.path"
            >
              <component :is="child.meta.icon" />
              <span>{{ child.meta.title }}</span>
            </el-menu-item>
          </el-sub-menu>
          <el-menu-item v-else :index="item.path">
            <component :is="item.meta.icon" />
            <span>{{ item.meta.title }}</span>
          </el-menu-item>
        </template>
      </el-menu>
    </el-aside>

    <!-- 主内容区 -->
    <el-container>
      <el-header class="header">
        <div class="header-left">
          <el-button icon="Menu" @click="toggleCollapse" circle size="small" />
          <span class="page-title">{{ $route.meta.title }}</span>
        </div>
        <div class="header-right">
          <el-dropdown>
            <span class="user-info">
              <el-avatar size="small" :src="userInfo.avatar || defaultAvatar" />
              {{ userInfo.name || '管理员' }}
            </span>
            <template #dropdown>
              <el-dropdown-menu>
                <el-dropdown-item @click="logout">退出登录</el-dropdown-item>
              </el-dropdown-menu>
            </template>
          </el-dropdown>
        </div>
      </el-header>
      <el-main class="main-content">
        <router-view />
      </el-main>
    </el-container>
  </el-container>
</template>

<script setup>
import { ref, computed } from 'vue'
import { useRouter } from 'vue-router'
import {
  Menu,
  House,
  Monitor,
  Warning,
  Location,
  Collection,
  DocumentChecked,
  EditPen,
  Document,
  Bell,
  User,
  Setting,
  School,
  Wallet,
  Policy
} from '@element-plus/icons-vue'

const router = useRouter()
const isCollapse = ref(false)
const defaultAvatar = 'https://cube.elemecdn.com/3/7c/3ea6beec64369c2642b92c6726f1epng.png'

// 获取用户信息（从 localStorage）
const userInfo = computed(() => {
  const info = localStorage.getItem('userInfo')
  return info ? JSON.parse(info) : {}
})

// 切换侧边栏
const toggleCollapse = () => {
  isCollapse.value = !isCollapse.value
}

// 退出登录
const logout = () => {
  localStorage.removeItem('token')
  localStorage.removeItem('userInfo')
  router.push('/login')
}

// 构建带图标的路由（简化版，实际可从 router.options.routes 提取）
const routes = [
  { path: '/dashboard', meta: { title: '政府监管端看板', icon: House }, children: [] },
  {
    path: '/marine-supervision',
    meta: { title: '海域监管', icon: Monitor },
    children: [
      { path: '/marine-supervision/illegal-breeding', meta: { title: '违规养殖识别', icon: Warning } },
      { path: '/marine-supervision/density-control', meta: { title: '养殖密度管控', icon: Location } },
      { path: '/marine-supervision/trash-management', meta: { title: '海漂垃圾治理', icon: Collection } },
      { path: '/marine-supervision/tailwater-monitor', meta: { title: '尾水排放监测', icon: DocumentChecked } }
    ]
  },
  {
    path: '/precision-breeding',
    meta: { title: '精准养殖', icon: EditPen },
    children: [
      { path: '/precision-breeding/environment-monitor', meta: { title: '环境监测', icon: Monitor } },
      { path: '/precision-breeding/disease-warning', meta: { title: '病害预警', icon: Warning } },
      { path: '/precision-breeding/smart-feeding', meta: { title: '智能投喂', icon: Document } }
    ]
  },
  {
    path: '/traceability',
    meta: { title: '溯源管理', icon: Document },
    children: [
      { path: '/traceability/seed-trace', meta: { title: '苗种溯源', icon: Document } },
      { path: '/traceability/breeding-record', meta: { title: '养殖记录', icon: EditPen } },
      { path: '/traceability/product-grade', meta: { title: '产品分级', icon: DocumentChecked } }
    ]
  },
  {
    path: '/emergency-management',
    meta: { title: '应急管理', icon: Bell },
    children: [
      { path: '/emergency-management/disaster-warning', meta: { title: '灾害预警', icon: Warning } },
      { path: '/emergency-management/disease-disposal', meta: { title: '病害处置', icon: Document } },
      { path: '/emergency-management/law-enforcement', meta: { title: '执法调度', icon: Location } }
    ]
  },
  {
    path: '/industry-service',
    meta: { title: '产业服务', icon: School },
    children: [
      { path: '/industry-service/technical-training', meta: { title: '技术培训', icon: School } },
      { path: '/industry-service/financial-insurance', meta: { title: '金融保险', icon: Wallet } },
      { path: '/industry-service/policy-docking', meta: { title: '政策对接', icon: Policy } }
    ]
  }
]
</script>

<style scoped lang="scss">
.main-layout {
  height: 100vh;
}

.sidebar {
  background-color: #0a2e5c;
  transition: width 0.3s;
  overflow-x: hidden;
  display: flex;
  flex-direction: column;

  &.collapsed {
    width: 60px;
  }

  .logo {
    height: 60px;
    display: flex;
    align-items: center;
    justify-content: center;
    color: white;
    font-size: 18px;
    font-weight: bold;
    background-color: #0d3b77;
    transition: all 0.3s;

    &.collapsed {
      justify-content: center;
      span {
        display: none;
      }
    }

    img {
      width: 32px;
      height: 32px;
      margin-right: 10px;
    }
  }

  .sidebar-menu {
    flex: 1;
    border-right: none;
    :deep(.el-sub-menu__title),
    :deep(.el-menu-item) {
      height: 50px;
      line-height: 50px;
    }
    :deep(.el-menu-item.is-active) {
      background-color: #1890ff !important;
      color: white !important;
    }
  }
}

.header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  background-color: white;
  box-shadow: 0 1px 4px rgba(0, 0, 0, 0.1);
  padding: 0 20px;

  .header-left {
    display: flex;
    align-items: center;
    gap: 15px;
    .page-title {
      font-size: 18px;
      font-weight: 600;
      color: #333;
    }
  }

  .header-right {
    .user-info {
      display: flex;
      align-items: center;
      gap: 8px;
      cursor: pointer;
      font-size: 14px;
      color: #666;
    }
  }
}

.main-content {
  background-color: #f8fbfd; /* 海洋浅蓝背景，非纯白 */
  padding: 20px;
  overflow-y: auto;
}
</style>