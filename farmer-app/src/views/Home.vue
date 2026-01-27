<template>
  <div class="home-container">
    <div class="home-header">
<<<<<<< HEAD
      <h1>基于空-水-岸协同感知的水产养殖质量安全提升管理系统</h1>
      <div class="demo-site-info">
        <el-tag type="primary">恒兴示范点</el-tag>
        <el-tag type="success">太二示范点</el-tag>
      </div>
=======
      <h1>欢迎使用水产养殖管理系统</h1>
>>>>>>> 14f98122adc0e36a1614231645ab1e38410aaff0
    </div>
    
    <div class="dashboard">
      <div class="card">
        <h3>养殖数据概览</h3>
        <div class="data-grid">
          <div class="data-item">
<<<<<<< HEAD
            <div class="data-value">28</div>
            <div class="data-label">恒兴示范点养殖网箱数</div>
          </div>
          <div class="data-item">
            <div class="data-value">15</div>
            <div class="data-label">太二示范点养殖网箱数</div>
          </div>
          <div class="data-item">
            <div class="data-value">186</div>
            <div class="data-label">今日投喂记录</div>
          </div>
          <div class="data-item">
            <div class="data-value">23</div>
            <div class="data-label">今日环境监测点</div>
          </div>
        </div>
      </div>
      
      <div class="card">
        <h3>示范点信息</h3>
        <div class="site-grid">
          <div class="site-item" v-for="site in demoSites" :key="site.id">
            <div class="site-header">
              <div class="site-name">{{ site.name }}</div>
              <el-tag :type="site.status === 'normal' ? 'success' : 'warning'" size="small">
                {{ site.status === 'normal' ? '正常' : '需关注' }}
              </el-tag>
            </div>
            <div class="site-type">{{ site.type }}</div>
=======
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
>>>>>>> 14f98122adc0e36a1614231645ab1e38410aaff0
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
<<<<<<< HEAD
      
      <div class="new-features">
        <h3>智能养殖服务</h3>
        <div class="feature-grid">
          <div class="feature-item" @click="navigateTo('environment')">
            <div class="feature-icon">🌡️</div>
            <div class="feature-title">环境监测</div>
            <div class="feature-desc">实时监测养殖环境数据</div>
          </div>
          <div class="feature-item" @click="navigateTo('disease-warning')">
            <div class="feature-icon">🦠</div>
            <div class="feature-title">病害预警</div>
            <div class="feature-desc">早期预警与诊断建议</div>
          </div>
          <div class="feature-item" @click="navigateTo('smart-feeding')">
            <div class="feature-icon">🍽️</div>
            <div class="feature-title">智能投喂</div>
            <div class="feature-desc">基于数据的投喂决策</div>
          </div>
          <div class="feature-item" @click="navigateTo('disaster-warning')">
            <div class="feature-icon">⚠️</div>
            <div class="feature-title">灾害预警</div>
            <div class="feature-desc">监测预警与应急指导</div>
          </div>
          <div class="feature-item" @click="navigateTo('disease-treatment')">
            <div class="feature-icon">💊</div>
            <div class="feature-title">病害处置</div>
            <div class="feature-desc">标准化处置流程</div>
          </div>
        </div>
      </div>
=======
>>>>>>> 14f98122adc0e36a1614231645ab1e38410aaff0
    </div>
  </div>
</template>

<script setup>
import { onMounted, ref } from 'vue'
import { Plus, List } from '@element-plus/icons-vue'
<<<<<<< HEAD
import { ElMessage } from 'element-plus'

const dashboardData = ref({
  hengxingCageCount: 28,
  taierCageCount: 15,
  todayFeedCount: 186,
  todayMonitorCount: 23
})

const demoSites = ref([
  {
    id: 1,
    name: '恒兴惠州养殖基地',
    type: '网箱养殖',
    status: 'normal'
  },
  {
    id: 2,
    name: '恒兴南沙养殖基地',
    type: '网箱养殖',
    status: 'normal'
  },
  {
    id: 3,
    name: '恒兴番禺养殖基地',
    type: '网箱养殖',
    status: 'warning'
  },
  {
    id: 4,
    name: '太二河源东源工厂化基地',
    type: '工厂化养殖',
    status: 'normal'
  },
  {
    id: 5,
    name: '太二佛山土塘养殖基地',
    type: '土塘养殖',
    status: 'normal'
  }
])

const navigateTo = (feature) => {
  // 在实际应用中，这里应该导航到相应的页面
  // router.push(`/${feature}`)
  ElMessage.info(`正在开发${getFeatureName(feature)}功能，敬请期待！`)
}

const getFeatureName = (feature) => {
  const featureMap = {
    'environment': '环境监测',
    'disease-warning': '病害预警',
    'smart-feeding': '智能投喂',
    'disaster-warning': '灾害预警',
    'disease-treatment': '病害处置'
  }
  return featureMap[feature] || feature
}

=======

const dashboardData = ref({
  cageCount: 12,
  feedCount: 256,
  medicationCount: 89,
  todayCount: 15
})

>>>>>>> 14f98122adc0e36a1614231645ab1e38410aaff0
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
<<<<<<< HEAD
  font-size: 20px;
  font-weight: 600;
  color: #303133;
  margin-bottom: 12px;
}

.demo-site-info {
  display: flex;
  gap: 10px;
  margin-top: 8px;
=======
  font-size: 24px;
  font-weight: 600;
  color: #303133;
>>>>>>> 14f98122adc0e36a1614231645ab1e38410aaff0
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
<<<<<<< HEAD
.new-features {
  background-color: white;
  border-radius: 8px;
  padding: 16px;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.05);
  margin-top: 16px;
}

.new-features h3 {
  font-size: 16px;
  font-weight: 500;
  margin-bottom: 16px;
  color: #606266;
}

.feature-grid {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 12px;
}

.feature-item {
  display: flex;
  flex-direction: column;
  align-items: center;
  padding: 16px;
  background-color: #f5f7fa;
  border-radius: 8px;
  cursor: pointer;
  transition: all 0.3s ease;
  text-align: center;
}

.feature-item:hover {
  background-color: #ecf5ff;
  transform: translateY(-2px);
  box-shadow: 0 4px 12px rgba(64, 158, 255, 0.15);
}

.feature-icon {
  font-size: 32px;
  margin-bottom: 8px;
}

.feature-title {
  font-size: 14px;
  font-weight: 500;
  color: #303133;
  margin-bottom: 4px;
}

.feature-desc {
  font-size: 12px;
  color: #909399;
}

/* 示范点信息样式 */
.site-grid {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 12px;
}

.site-item {
  padding: 12px;
  background-color: #f5f7fa;
  border-radius: 8px;
  transition: all 0.3s ease;
}

.site-item:hover {
  background-color: #ecf5ff;
  transform: translateY(-2px);
  box-shadow: 0 4px 12px rgba(64, 158, 255, 0.15);
}

.site-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 8px;
}

.site-name {
  font-size: 14px;
  font-weight: 500;
  color: #303133;
}

.site-type {
  font-size: 12px;
  color: #909399;
}

@media (min-width: 768px) {
  .feature-grid {
    grid-template-columns: repeat(5, 1fr);
  }
  
  .site-grid {
    grid-template-columns: repeat(3, 1fr);
  }
}

@media (min-width: 1024px) {
  .site-grid {
    grid-template-columns: repeat(5, 1fr);
  }
}
=======
>>>>>>> 14f98122adc0e36a1614231645ab1e38410aaff0
</style>