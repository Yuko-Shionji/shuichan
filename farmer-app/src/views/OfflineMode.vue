<!-- src/views/OfflineMode.vue -->
<template>
  <div class="offline-mode-container">
    <!-- 页面标题 -->
    <div class="page-header">
      <div class="header-content">
        <h1 class="page-title">离线功能</h1>
        <p class="page-subtitle">在无网络环境下依然可以使用核心功能</p>
      </div>
      <div class="header-actions">
        <el-button type="primary" :icon="Cloud" @click="syncData">同步数据</el-button>
        <el-button type="success" :icon="Download" @click="downloadData">下载数据</el-button>
        <el-button type="warning" :icon="Setting" @click="showSettings">设置</el-button>
      </div>
    </div>

    <!-- 示范点信息 -->
    <div class="demo-site-info">
      <el-tag type="primary" effect="dark">恒兴示范点</el-tag>
      <el-tag type="success" effect="dark">太二示范点</el-tag>
    </div>

    <!-- 网络状态 -->
    <div class="network-status" :class="{ offline: !isOnline }">
      <div class="status-icon">{{ isOnline ? '📶' : '📴' }}</div>
      <div class="status-content">
        <div class="status-title">{{ isOnline ? '在线' : '离线' }}</div>
        <div class="status-desc">{{ isOnline ? '已连接到网络' : '无网络连接，使用离线模式' }}</div>
      </div>
      <el-button type="primary" size="small" @click="toggleNetworkMode" v-if="isOnline">切换到离线模式</el-button>
      <el-button type="success" size="small" @click="toggleNetworkMode" v-else>切换到在线模式</el-button>
    </div>

    <!-- 离线功能主界面 -->
    <div class="offline-main">
      <!-- 离线数据概览 -->
      <div class="offline-overview">
        <h3>离线数据概览</h3>
        <div class="overview-grid">
          <div class="overview-item">
            <div class="overview-icon">💾</div>
            <div class="overview-content">
              <div class="overview-value">{{ offlineDataSize }}</div>
              <div class="overview-label">离线数据大小</div>
            </div>
          </div>
          <div class="overview-item">
            <div class="overview-icon">📊</div>
            <div class="overview-content">
              <div class="overview-value">{{ pendingSyncCount }}</div>
              <div class="overview-label">待同步数据</div>
            </div>
          </div>
          <div class="overview-item">
            <div class="overview-icon">⏰</div>
            <div class="overview-content">
              <div class="overview-value">{{ lastSyncTime }}</div>
              <div class="overview-label">最后同步时间</div>
            </div>
          </div>
          <div class="overview-item">
            <div class="overview-icon">🔄</div>
            <div class="overview-content">
              <div class="overview-value">{{ syncStatus }}</div>
              <div class="overview-label">同步状态</div>
            </div>
          </div>
        </div>
      </div>

      <!-- 离线功能列表 -->
      <div class="offline-features">
        <h3>离线功能</h3>
        <div class="feature-grid">
          <div class="feature-item" :class="{ active: selectedFeature === 'feed' }" @click="selectFeature('feed')">
            <div class="feature-icon">🍽️</div>
            <div class="feature-content">
              <div class="feature-title">投喂记录</div>
              <div class="feature-desc">添加和查看投喂记录</div>
              <div class="feature-status" :class="getFeatureStatus('feed')">
                {{ getFeatureStatusText('feed') }}
              </div>
            </div>
          </div>
          <div class="feature-item" :class="{ active: selectedFeature === 'medication' }" @click="selectFeature('medication')">
            <div class="feature-icon">💊</div>
            <div class="feature-content">
              <div class="feature-title">用药记录</div>
              <div class="feature-desc">添加和查看用药记录</div>
              <div class="feature-status" :class="getFeatureStatus('medication')">
                {{ getFeatureStatusText('medication') }}
              </div>
            </div>
          </div>
          <div class="feature-item" :class="{ active: selectedFeature === 'cages' }" @click="selectFeature('cages')">
            <div class="feature-icon">📦</div>
            <div class="feature-content">
              <div class="feature-title">网箱管理</div>
              <div class="feature-desc">查看网箱信息和状态</div>
              <div class="feature-status" :class="getFeatureStatus('cages')">
                {{ getFeatureStatusText('cages') }}
              </div>
            </div>
          </div>
          <div class="feature-item" :class="{ active: selectedFeature === 'environment' }" @click="selectFeature('environment')">
            <div class="feature-icon">🌡️</div>
            <div class="feature-content">
              <div class="feature-title">环境数据</div>
              <div class="feature-desc">查看历史环境数据</div>
              <div class="feature-status" :class="getFeatureStatus('environment')">
                {{ getFeatureStatusText('environment') }}
              </div>
            </div>
          </div>
        </div>
      </div>

      <!-- 离线数据管理 -->
      <div class="offline-data">
        <h3>离线数据管理</h3>
        <div class="data-management">
          <div class="data-section">
            <h4>数据同步</h4>
            <div class="data-actions">
              <el-button type="primary" :icon="CloudUpload" @click="uploadData">上传数据</el-button>
              <el-button type="success" :icon="CloudDownload" @click="downloadData">下载数据</el-button>
              <el-button type="warning" :icon="RefreshLeft" @click="syncAllData">全部同步</el-button>
            </div>
          </div>

          <div class="data-section">
            <h4>数据清理</h4>
            <div class="data-actions">
              <el-button type="danger" :icon="Delete" @click="clearOldData">清理旧数据</el-button>
              <el-button type="info" :icon="Delete" @click="clearAllData">清空所有数据</el-button>
            </div>
          </div>

          <div class="data-section">
            <h4>数据备份</h4>
            <div class="data-actions">
              <el-button type="primary" :icon="DocumentCopy" @click="backupData">备份数据</el-button>
              <el-button type="success" :icon="DocumentRestore" @click="restoreData">恢复数据</el-button>
            </div>
          </div>
        </div>
      </div>

      <!-- 离线历史记录 -->
      <div class="offline-history">
        <h3>离线历史记录</h3>
        <div class="history-list">
          <div v-for="history in offlineHistory" :key="history.id" class="history-item">
            <div class="history-header">
              <div class="history-type" :class="history.type">
                <span class="type-icon">{{ history.type === 'sync' ? '🔄' : history.type === 'backup' ? '💾' : '📱' }}</span>
                <span class="type-text">{{ getHistoryTypeText(history.type) }}</span>
              </div>
              <div class="history-time">{{ history.time }}</div>
            </div>
            <div class="history-content">
              <div class="history-text">{{ history.description }}</div>
              <div class="history-status" :class="history.status">
                {{ history.status === 'success' ? '成功' : history.status === 'failed' ? '失败' : '进行中' }}
              </div>
            </div>
          </div>
        </div>
      </div>
    </div>

    <!-- 控制面板 -->
    <div class="control-panel">
      <div class="panel-title">离线设置</div>
      <div class="panel-controls">
        <div class="control-group">
          <div class="control-label">自动同步</div>
          <el-switch v-model="autoSync" active-text="开启" inactive-text="关闭" />
        </div>
        <div class="control-group">
          <div class="control-label">同步频率</div>
          <el-select v-model="syncFrequency" size="small" style="width: 140px;">
            <el-option label="每次操作后" value="immediate" />
            <el-option label="每小时" value="hourly" />
            <el-option label="每天" value="daily" />
            <el-option label="手动" value="manual" />
          </el-select>
        </div>
        <div class="control-group">
          <div class="control-label">数据缓存</div>
          <el-select v-model="cacheSize" size="small" style="width: 140px;">
            <el-option label="50MB" value="50" />
            <el-option label="100MB" value="100" />
            <el-option label="200MB" value="200" />
            <el-option label="500MB" value="500" />
          </el-select>
        </div>
        <div class="control-group">
          <div class="control-label">离线模式</div>
          <el-switch v-model="offlineModeEnabled" active-text="开启" inactive-text="关闭" />
        </div>
        <el-button type="primary" :icon="Save" @click="saveSettings">保存设置</el-button>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted, onUnmounted } from 'vue'
import {
  Cloud, Download, Setting, CloudUpload, CloudDownload, RefreshLeft, Delete, DocumentCopy, DocumentRestore, Save
} from '@element-plus/icons-vue'
import { ElMessage, ElMessageBox } from 'element-plus'

// 数据
const isOnline = ref(true)
const selectedFeature = ref('feed')
const autoSync = ref(true)
const syncFrequency = ref('hourly')
const cacheSize = ref('100')
const offlineModeEnabled = ref(true)

// 离线数据概览
const offlineDataSize = ref('85.2 MB')
const pendingSyncCount = ref('12')
const lastSyncTime = ref('2024-01-01 10:30')
const syncStatus = ref('就绪')

// 离线功能状态
const featureStatuses = reactive({
  feed: 'available',
  medication: 'available',
  cages: 'available',
  environment: 'available'
})

// 离线历史记录
const offlineHistory = reactive([
  {
    id: 1,
    type: 'sync',
    description: '成功同步12条投喂记录',
    time: '2024-01-01 10:30',
    status: 'success'
  },
  {
    id: 2,
    type: 'backup',
    description: '成功备份所有离线数据',
    time: '2024-01-01 09:00',
    status: 'success'
  },
  {
    id: 3,
    type: 'sync',
    description: '同步5条用药记录',
    time: '2024-01-01 08:15',
    status: 'success'
  },
  {
    id: 4,
    type: 'offline',
    description: '切换到离线模式',
    time: '2024-01-01 07:45',
    status: 'success'
  }
])

// 方法
const toggleNetworkMode = () => {
  isOnline.value = !isOnline.value
  ElMessage.success(`已切换到${isOnline.value ? '在线' : '离线'}模式`)
}

const showSettings = () => {
  ElMessage.info('离线设置功能开发中...')
}

const selectFeature = (feature) => {
  selectedFeature.value = feature
  ElMessage.success(`已选择${getFeatureName(feature)}功能`)
}

const getFeatureName = (feature) => {
  const featureMap = {
    'feed': '投喂记录',
    'medication': '用药记录',
    'cages': '网箱管理',
    'environment': '环境数据'
  }
  return featureMap[feature] || feature
}

const getFeatureStatus = (feature) => {
  return featureStatuses[feature] || 'available'
}

const getFeatureStatusText = (feature) => {
  const statusMap = {
    'available': '可用',
    'syncing': '同步中',
    'updating': '更新中'
  }
  return statusMap[getFeatureStatus(feature)] || '可用'
}

const syncData = () => {
  ElMessageBox.confirm('是否立即同步数据？', '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'info'
  }).then(() => {
    syncStatus.value = '同步中'
    ElMessage.success('开始同步数据')
    
    // 模拟同步过程
    setTimeout(() => {
      syncStatus.value = '已完成'
      lastSyncTime.value = new Date().toLocaleString()
      pendingSyncCount.value = '0'
      ElMessage.success('数据同步成功')
      
      // 添加到历史记录
      offlineHistory.unshift({
        id: Date.now(),
        type: 'sync',
        description: '成功同步所有数据',
        time: new Date().toLocaleString(),
        status: 'success'
      })
    }, 2000)
  }).catch(() => {
    // 取消操作
  })
}

const uploadData = () => {
  ElMessage.success('开始上传数据')
  
  // 模拟上传过程
  setTimeout(() => {
    ElMessage.success('数据上传成功')
    
    // 添加到历史记录
    offlineHistory.unshift({
      id: Date.now(),
      type: 'sync',
      description: '成功上传离线数据',
      time: new Date().toLocaleString(),
      status: 'success'
    })
  }, 1500)
}

const downloadData = () => {
  ElMessage.success('开始下载数据')
  
  // 模拟下载过程
  setTimeout(() => {
    ElMessage.success('数据下载成功')
    
    // 添加到历史记录
    offlineHistory.unshift({
      id: Date.now(),
      type: 'sync',
      description: '成功下载最新数据',
      time: new Date().toLocaleString(),
      status: 'success'
    })
  }, 1500)
}

const syncAllData = () => {
  ElMessage.success('开始全部同步')
  
  // 模拟同步过程
  setTimeout(() => {
    ElMessage.success('全部同步完成')
    
    // 添加到历史记录
    offlineHistory.unshift({
      id: Date.now(),
      type: 'sync',
      description: '成功同步所有数据',
      time: new Date().toLocaleString(),
      status: 'success'
    })
  }, 2000)
}

const clearOldData = () => {
  ElMessageBox.confirm('确定要清理30天前的旧数据吗？', '警告', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(() => {
    ElMessage.success('旧数据已清理')
  }).catch(() => {
    // 取消操作
  })
}

const clearAllData = () => {
  ElMessageBox.confirm('确定要清空所有离线数据吗？此操作不可恢复！', '危险', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'danger'
  }).then(() => {
    ElMessage.success('所有离线数据已清空')
  }).catch(() => {
    // 取消操作
  })
}

const backupData = () => {
  ElMessage.success('开始备份数据')
  
  // 模拟备份过程
  setTimeout(() => {
    ElMessage.success('数据备份成功')
    
    // 添加到历史记录
    offlineHistory.unshift({
      id: Date.now(),
      type: 'backup',
      description: '成功备份所有离线数据',
      time: new Date().toLocaleString(),
      status: 'success'
    })
  }, 1500)
}

const restoreData = () => {
  ElMessageBox.confirm('是否恢复最近的备份数据？', '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'info'
  }).then(() => {
    ElMessage.success('数据恢复成功')
  }).catch(() => {
    // 取消操作
  })
}

const getHistoryTypeText = (type) => {
  const typeMap = {
    'sync': '同步',
    'backup': '备份',
    'offline': '离线操作'
  }
  return typeMap[type] || type
}

const saveSettings = () => {
  ElMessage.success('离线设置已保存')
}

// 生命周期
onMounted(() => {
  // 检查网络连接状态
  checkNetworkStatus()
  
  // 监听网络状态变化
  window.addEventListener('online', handleNetworkChange)
  window.addEventListener('offline', handleNetworkChange)
})

const checkNetworkStatus = () => {
  isOnline.value = navigator.onLine
}

const handleNetworkChange = () => {
  isOnline.value = navigator.onLine
  ElMessage.info(`网络状态已${isOnline.value ? '连接' : '断开'}`)
}

onUnmounted(() => {
  // 移除网络状态监听器
  window.removeEventListener('online', handleNetworkChange)
  window.removeEventListener('offline', handleNetworkChange)
})
</script>

<style scoped>
/* 基础样式 */
.offline-mode-container {
  padding: 16px;
  padding-bottom: 80px;
}

.page-header {
  margin-bottom: 24px;
}

.page-title {
  font-size: 20px;
  font-weight: 600;
  color: #303133;
  margin-bottom: 8px;
}

.page-subtitle {
  font-size: 14px;
  color: #909399;
  margin-bottom: 16px;
}

.header-actions {
  display: flex;
  gap: 10px;
  flex-wrap: wrap;
}

.demo-site-info {
  display: flex;
  gap: 8px;
  margin-bottom: 24px;
}

.demo-site-info .el-tag {
  font-size: 12px;
  padding: 4px 12px;
}

/* 网络状态 */
.network-status {
  background-color: #f0f9eb;
  border: 1px solid #e1f5e8;
  border-radius: 12px;
  padding: 20px;
  margin-bottom: 24px;
  display: flex;
  align-items: center;
  gap: 16px;
  transition: all 0.3s ease;
}

.network-status.offline {
  background-color: #fef0f0;
  border-color: #fde2e2;
}

.status-icon {
  font-size: 32px;
}

.status-content {
  flex: 1;
}

.status-title {
  font-size: 16px;
  font-weight: 600;
  color: #67c23a;
  margin-bottom: 4px;
}

.network-status.offline .status-title {
  color: #f56c6c;
}

.status-desc {
  font-size: 14px;
  color: #606266;
}

/* 离线主界面 */
.offline-main {
  margin-bottom: 32px;
}

/* 离线数据概览 */
.offline-overview {
  background-color: white;
  border-radius: 12px;
  padding: 20px;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.05);
  margin-bottom: 24px;
}

.offline-overview h3 {
  font-size: 16px;
  font-weight: 600;
  color: #303133;
  margin-bottom: 16px;
}

.overview-grid {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 16px;
}

.overview-item {
  background-color: #f5f7fa;
  border-radius: 12px;
  padding: 20px;
  display: flex;
  align-items: center;
  gap: 16px;
  transition: all 0.3s ease;
}

.overview-item:hover {
  background-color: #ecf5ff;
  transform: translateY(-2px);
  box-shadow: 0 4px 12px rgba(64, 158, 255, 0.15);
}

.overview-icon {
  font-size: 32px;
}

.overview-content {
  flex: 1;
}

.overview-value {
  font-size: 18px;
  font-weight: 600;
  color: #303133;
  margin-bottom: 4px;
}

.overview-label {
  font-size: 14px;
  color: #909399;
}

/* 离线功能列表 */
.offline-features {
  background-color: white;
  border-radius: 12px;
  padding: 20px;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.05);
  margin-bottom: 24px;
}

.offline-features h3 {
  font-size: 16px;
  font-weight: 600;
  color: #303133;
  margin-bottom: 16px;
}

.feature-grid {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 12px;
}

.feature-item {
  background-color: #f5f7fa;
  border-radius: 12px;
  padding: 16px;
  cursor: pointer;
  transition: all 0.3s ease;
  display: flex;
  gap: 12px;
}

.feature-item:hover {
  background-color: #ecf5ff;
  transform: translateY(-2px);
  box-shadow: 0 4px 12px rgba(64, 158, 255, 0.15);
}

.feature-item.active {
  background-color: #ecf5ff;
  border: 1px solid #409eff;
}

.feature-icon {
  font-size: 24px;
  flex-shrink: 0;
}

.feature-content {
  flex: 1;
}

.feature-title {
  font-size: 14px;
  font-weight: 600;
  color: #303133;
  margin-bottom: 4px;
}

.feature-desc {
  font-size: 12px;
  color: #909399;
  margin-bottom: 8px;
}

.feature-status {
  font-size: 11px;
  font-weight: 500;
  padding: 2px 8px;
  border-radius: 8px;
  display: inline-block;
}

.feature-status.available {
  background-color: #f0f9eb;
  color: #67c23a;
}

.feature-status.syncing {
  background-color: #ecf5ff;
  color: #409eff;
}

.feature-status.updating {
  background-color: #fdf6ec;
  color: #e6a23c;
}

/* 离线数据管理 */
.offline-data {
  background-color: white;
  border-radius: 12px;
  padding: 20px;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.05);
  margin-bottom: 24px;
}

.offline-data h3 {
  font-size: 16px;
  font-weight: 600;
  color: #303133;
  margin-bottom: 16px;
}

.data-management {
  display: flex;
  flex-direction: column;
  gap: 20px;
}

.data-section {
  background-color: #f5f7fa;
  border-radius: 12px;
  padding: 16px;
}

.data-section h4 {
  font-size: 14px;
  font-weight: 600;
  color: #303133;
  margin-bottom: 12px;
}

.data-actions {
  display: flex;
  gap: 10px;
  flex-wrap: wrap;
}

/* 离线历史记录 */
.offline-history {
  background-color: white;
  border-radius: 12px;
  padding: 20px;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.05);
  margin-bottom: 24px;
}

.offline-history h3 {
  font-size: 16px;
  font-weight: 600;
  color: #303133;
  margin-bottom: 16px;
}

.history-list {
  display: flex;
  flex-direction: column;
  gap: 12px;
  max-height: 300px;
  overflow-y: auto;
}

.history-item {
  background-color: #f5f7fa;
  border-radius: 12px;
  padding: 16px;
  transition: all 0.3s ease;
}

.history-item:hover {
  background-color: #ecf5ff;
  transform: translateY(-2px);
  box-shadow: 0 4px 12px rgba(64, 158, 255, 0.15);
}

.history-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 8px;
}

.history-type {
  display: flex;
  align-items: center;
  gap: 6px;
  padding: 4px 12px;
  border-radius: 12px;
  font-size: 12px;
  font-weight: 500;
}

.history-type.sync {
  background-color: #ecf5ff;
  color: #409eff;
}

.history-type.backup {
  background-color: #f0f9eb;
  color: #67c23a;
}

.history-type.offline {
  background-color: #fdf6ec;
  color: #e6a23c;
}

.type-icon {
  font-size: 14px;
}

.history-time {
  font-size: 12px;
  color: #909399;
}

.history-content {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.history-text {
  font-size: 14px;
  color: #303133;
  line-height: 1.5;
}

.history-status {
  font-size: 12px;
  font-weight: 500;
  padding: 2px 8px;
  border-radius: 8px;
}

.history-status.success {
  background-color: #f0f9eb;
  color: #67c23a;
}

.history-status.failed {
  background-color: #fef0f0;
  color: #f56c6c;
}

.history-status.processing {
  background-color: #ecf5ff;
  color: #409eff;
}

/* 控制面板 */
.control-panel {
  background-color: white;
  border-radius: 12px;
  padding: 20px;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.05);
}

.panel-title {
  font-size: 16px;
  font-weight: 600;
  color: #303133;
  margin-bottom: 16px;
}

.panel-controls {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(200px, 1fr));
  gap: 16px;
  align-items: center;
}

.control-group {
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.control-label {
  font-size: 14px;
  font-weight: 500;
  color: #606266;
}

/* 响应式调整 */
@media (max-width: 768px) {
  .overview-grid {
    grid-template-columns: 1fr;
  }

  .feature-grid {
    grid-template-columns: 1fr;
  }

  .panel-controls {
    grid-template-columns: repeat(2, 1fr);
  }

  .data-actions {
    flex-wrap: wrap;
  }
}

@media (max-width: 480px) {
  .network-status {
    flex-direction: column;
    text-align: center;
  }

  .overview-grid {
    grid-template-columns: 1fr;
  }

  .feature-grid {
    grid-template-columns: 1fr;
  }

  .panel-controls {
    grid-template-columns: 1fr;
  }

  .header-actions {
    flex-wrap: wrap;
  }
}
</style>