<template>
  <div id="app">
    <el-container v-if="!isLogin">
      <el-header class="app-header">
        <div class="logo">
          <span>福建宁德智慧水产养殖综合管理系统</span>
        </div>
        <div class="user-info">
          <el-dropdown>
            <span class="el-dropdown-link">
              <el-avatar :size="32">
                <img src="https://wpimg.wallstcn.com/f778738c-e4f8-4870-b634-56703b4acafe.gif">
              </el-avatar>
              <span>{{ userInfo.username }}</span>
              <el-icon class="el-icon--right"><arrow-down /></el-icon>
            </span>
            <template #dropdown>
              <el-dropdown-menu>
                <el-dropdown-item>
                  <el-icon><user /></el-icon>
                  个人中心
                </el-dropdown-item>
                <el-dropdown-item>
                  <el-icon><setting /></el-icon>
                  系统设置
                </el-dropdown-item>
                <el-dropdown-item divided>
                  <el-icon><switch-button /></el-icon>
                  退出登录
                </el-dropdown-item>
              </el-dropdown-menu>
            </template>
          </el-dropdown>
        </div>
      </el-header>
      <el-container>
        <el-aside width="200px" class="app-aside">
          <el-menu
            :default-active="activeMenu"
            class="el-menu-vertical-demo"
            background-color="#304156"
            text-color="#bfcbd9"
            active-text-color="#409EFF"
            router
          >
            <el-menu-item index="/dashboard">
              <el-icon><data-analysis /></el-icon>
              <template #title>数据看板</template>
            </el-menu-item>
            <el-sub-menu index="/marine-supervision">
              <template #title>
                <el-icon><location /></el-icon>
                <span>海域监管</span>
              </template>
              <el-menu-item index="/marine-supervision/illegal-breeding">违规养殖识别</el-menu-item>
              <el-menu-item index="/marine-supervision/density-control">养殖密度管控</el-menu-item>
              <el-menu-item index="/marine-supervision/trash-management">海漂垃圾治理</el-menu-item>
              <el-menu-item index="/marine-supervision/tailwater-monitor">尾水排放监测</el-menu-item>
            </el-sub-menu>
            <el-sub-menu index="/precision-breeding">
              <template #title>
                <el-icon><monitor /></el-icon>
                <span>精准养殖</span>
              </template>
              <el-menu-item index="/precision-breeding/environment-monitor">环境监测</el-menu-item>
              <el-menu-item index="/precision-breeding/disease-warning">病害预警</el-menu-item>
              <el-menu-item index="/precision-breeding/smart-feeding">智能投喂</el-menu-item>
            </el-sub-menu>
            <el-sub-menu index="/traceability">
              <template #title>
                <el-icon><ticket /></el-icon>
                <span>溯源管理</span>
              </template>
              <el-menu-item index="/traceability/seed-trace">苗种溯源</el-menu-item>
              <el-menu-item index="/traceability/breeding-record">养殖记录</el-menu-item>
              <el-menu-item index="/traceability/product-grade">产品分级</el-menu-item>
            </el-sub-menu>
            <el-sub-menu index="/emergency-management">
              <template #title>
                <el-icon><warning /></el-icon>
                <span>应急管理</span>
              </template>
              <el-menu-item index="/emergency-management/disaster-warning">灾害预警</el-menu-item>
              <el-menu-item index="/emergency-management/disease-disposal">病害处置</el-menu-item>
              <el-menu-item index="/emergency-management/law-enforcement">执法调度</el-menu-item>

            </el-sub-menu>
            <el-sub-menu index="/industry-service">
              <template #title>
                <el-icon><service /></el-icon>
                <span>产业服务</span>
              </template>
              <el-menu-item index="/industry-service/technical-training">技术培训</el-menu-item>
              <el-menu-item index="/industry-service/financial-insurance">金融保险</el-menu-item>
              <el-menu-item index="/industry-service/policy-docking">政策对接</el-menu-item>
            </el-sub-menu>
          </el-menu>
        </el-aside>
        <el-main class="app-main">
          <router-view />
        </el-main>
      </el-container>
    </el-container>
    <div v-else>
      <router-view />
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRoute } from 'vue-router'
import {
  DataAnalysis,
  Location,
  Monitor,
  Ticket,
  Warning,
  Service,
  User,
  Setting,
  SwitchButton,
  ArrowDown
} from '@element-plus/icons-vue'

const route = useRoute()
const isLogin = computed(() => route.path === '/login')
const activeMenu = computed(() => route.path)
const userInfo = ref({
  username: 'admin'
})

onMounted(() => {
  // 可以在这里获取用户信息
})
</script>

<style scoped>
.app-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  height: 60px;
  background-color: #409EFF;
  color: #fff;
  padding: 0 20px;
  box-shadow: 0 2px 4px rgba(0, 0, 0, 0.1);
}

.logo span {
  font-size: 20px;
  font-weight: bold;
}

.user-info {
  display: flex;
  align-items: center;
}

.user-info span {
  margin: 0 10px;
}

.app-aside {
  background-color: #304156;
  height: calc(100vh - 60px);
  overflow-y: auto;
}

.app-main {
  padding: 20px;
  background-color: #f5f7fa;
  height: calc(100vh - 60px);
  overflow-y: auto;
}
</style>