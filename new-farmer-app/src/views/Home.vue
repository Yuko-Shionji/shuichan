<template>
  <div class="home-container">
    <div class="home-header">
      <h1>欢迎使用水产养殖管理系统</h1>
    </div>
    
    <div class="dashboard">
      <div class="card">
        <h3>养殖数据概览</h3>
        <div class="data-grid">
          <div class="data-item">
            <div class="data-value">12</div>
            <div class="data-label">养殖网箱数</div>
          </div>
          <div class="data-item">
            <div class="data-value">256</div>
            <div class="data-label">投喂记录</div>
          </div>
          <div class="data-item">
            <div class="data-value">89</div>
            <div class="data-label">用药记录</div>
          </div>
          <div class="data-item">
            <div class="data-value">15</div>
            <div class="data-label">今日新增</div>
          </div>
        </div>
      </div>
      
      <div class="quick-actions">
        <h3>快捷操作</h3>
        <div class="action-grid">
          <router-link to="/add-feed" class="action-item">
            <el-icon><Plus /></el-icon>
            <span>添加投喂记录</span>
          </router-link>
          <router-link to="/add-medication" class="action-item">
            <el-icon><Plus /></el-icon>
            <span>添加用药记录</span>
          </router-link>
          <router-link to="/feed-records" class="action-item">
            <el-icon><List /></el-icon>
            <span>查看投喂记录</span>
          </router-link>
          <router-link to="/medication-records" class="action-item">
            <el-icon><List /></el-icon>
            <span>查看用药记录</span>
          </router-link>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { onMounted, ref } from 'vue'
import { Plus, List } from '@element-plus/icons-vue'

const dashboardData = ref({
  cageCount: 12,
  feedCount: 256,
  medicationCount: 89,
  todayCount: 15
})

onMounted(() => {
  // 在实际应用中，这里应该从服务器获取最新数据
  // getDashboardData().then(data => {
  //   dashboardData.value = data
  // })
})
</script>

<style scoped>
.home-container {
  padding: 16px;
  padding-bottom: 80px;
}

.home-header {
  margin-bottom: 24px;
}

.home-header h1 {
  font-size: 24px;
  font-weight: 600;
  color: #303133;
}

.dashboard {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.card {
  background-color: white;
  border-radius: 8px;
  padding: 16px;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.05);
}

.card h3 {
  font-size: 16px;
  font-weight: 500;
  margin-bottom: 16px;
  color: #606266;
}

.data-grid {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 16px;
}

.data-item {
  text-align: center;
  padding: 16px;
  background-color: #f5f7fa;
  border-radius: 4px;
}

.data-value {
  font-size: 24px;
  font-weight: 600;
  color: #409eff;
  margin-bottom: 8px;
}

.data-label {
  font-size: 12px;
  color: #909399;
}

.quick-actions {
  background-color: white;
  border-radius: 8px;
  padding: 16px;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.05);
}

.action-grid {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 12px;
}

.action-item {
  display: flex;
  flex-direction: column;
  align-items: center;
  padding: 16px;
  background-color: #f5f7fa;
  border-radius: 8px;
  text-decoration: none;
  color: #606266;
  transition: all 0.3s ease;
}

.action-item:hover {
  background-color: #ecf5ff;
  color: #409eff;
  transform: translateY(-2px);
  box-shadow: 0 4px 12px rgba(64, 158, 255, 0.15);
}

.action-item .el-icon {
  font-size: 24px;
  margin-bottom: 8px;
}

.action-item span {
  font-size: 14px;
}
</style>