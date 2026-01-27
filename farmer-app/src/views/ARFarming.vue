<!-- src/views/ARFarming.vue -->
<template>
  <div class="ar-farming-container">
    <!-- 页面标题 -->
    <div class="page-header">
      <div class="header-content">
        <h1 class="page-title">AR辅助养殖</h1>
        <p class="page-subtitle">通过增强现实技术辅助养殖管理</p>
      </div>
      <div class="header-actions">
        <el-button type="primary" :icon="Play" @click="startAR">开始AR</el-button>
        <el-button type="success" :icon="Camera" @click="captureAR">拍照</el-button>
        <el-button type="warning" :icon="Setting" @click="showSettings">设置</el-button>
      </div>
    </div>

    <!-- 示范点信息 -->
    <div class="demo-site-info">
      <el-tag type="primary" effect="dark">恒兴示范点</el-tag>
      <el-tag type="success" effect="dark">太二示范点</el-tag>
    </div>

    <!-- AR主界面 -->
    <div class="ar-main">
      <!-- AR预览区域 -->
      <div class="ar-preview">
        <div class="ar-camera" v-if="!isARStarted">
          <div class="ar-placeholder">
            <el-icon class="ar-icon"><VideoCamera /></el-icon>
            <p class="ar-message">点击开始AR按钮启动摄像头</p>
            <p class="ar-submessage">请确保摄像头权限已开启</p>
          </div>
        </div>
        <div class="ar-camera active" v-else>
          <div class="ar-overlay">
            <div class="ar-grid"></div>
            <div class="ar-markers">
              <div class="ar-marker" v-for="marker in arMarkers" :key="marker.id" :style="{ top: marker.top, left: marker.left }">
                <div class="marker-content">
                  <div class="marker-title">{{ marker.title }}</div>
                  <div class="marker-value">{{ marker.value }}</div>
                  <div class="marker-unit">{{ marker.unit }}</div>
                </div>
              </div>
            </div>
          </div>
          <div class="ar-controls">
            <el-button type="primary" circle :icon="Capture" @click="captureAR"></el-button>
            <el-button type="danger" circle :icon="Close" @click="stopAR"></el-button>
          </div>
        </div>
      </div>

      <!-- AR功能选择 -->
      <div class="ar-features">
        <h3>AR功能</h3>
        <div class="feature-grid">
          <div class="feature-item" :class="{ active: selectedFeature === 'environment' }" @click="selectFeature('environment')">
            <div class="feature-icon">🌡️</div>
            <div class="feature-title">环境监测</div>
            <div class="feature-desc">实时监测水质参数</div>
          </div>
          <div class="feature-item" :class="{ active: selectedFeature === 'disease' }" @click="selectFeature('disease')">
            <div class="feature-icon">🦠</div>
            <div class="feature-title">病害识别</div>
            <div class="feature-desc">识别鱼类病害</div>
          </div>
          <div class="feature-item" :class="{ active: selectedFeature === 'feeding' }" @click="selectFeature('feeding')">
            <div class="feature-icon">🍽️</div>
            <div class="feature-title">投喂指导</div>
            <div class="feature-desc">智能投喂建议</div>
          </div>
          <div class="feature-item" :class="{ active: selectedFeature === 'growth' }" @click="selectFeature('growth')">
            <div class="feature-icon">📈</div>
            <div class="feature-title">生长监测</div>
            <div class="feature-desc">监测鱼类生长情况</div>
          </div>
        </div>
      </div>

      <!-- AR数据面板 -->
      <div class="ar-data-panel">
        <h3>实时数据</h3>
        <div class="data-grid">
          <div class="data-item">
            <div class="data-label">水温</div>
            <div class="data-value">{{ waterTemperature }}°C</div>
            <div class="data-status" :class="getWaterTemperatureStatus()">{{ getWaterTemperatureStatusText() }}</div>
          </div>
          <div class="data-item">
            <div class="data-label">溶解氧</div>
            <div class="data-value">{{ dissolvedOxygen }}mg/L</div>
            <div class="data-status" :class="getDissolvedOxygenStatus()">{{ getDissolvedOxygenStatusText() }}</div>
          </div>
          <div class="data-item">
            <div class="data-label">pH值</div>
            <div class="data-value">{{ phValue }}</div>
            <div class="data-status" :class="getPhStatus()">{{ getPhStatusText() }}</div>
          </div>
          <div class="data-item">
            <div class="data-label">氨氮</div>
            <div class="data-value">{{ ammoniaNitrogen }}mg/L</div>
            <div class="data-status" :class="getAmmoniaStatus()">{{ getAmmoniaStatusText() }}</div>
          </div>
        </div>
      </div>
    </div>

    <!-- AR历史记录 -->
    <div class="ar-history">
      <h3>AR历史记录</h3>
      <div class="history-grid">
        <div v-for="history in arHistory" :key="history.id" class="history-item">
          <div class="history-header">
            <div class="history-title">{{ history.title }}</div>
            <div class="history-date">{{ history.date }}</div>
          </div>
          <div class="history-content">
            <div class="history-image">
              <img :src="history.image" :alt="history.title" />
            </div>
            <div class="history-info">
              <div class="history-desc">{{ history.description }}</div>
              <div class="history-meta">
                <span class="history-location">{{ history.location }}</span>
                <span class="history-type">{{ history.type }}</span>
              </div>
            </div>
          </div>
          <div class="history-actions">
            <el-button size="small" @click="viewHistory(history)">查看</el-button>
            <el-button size="small" type="primary" @click="shareHistory(history)">分享</el-button>
          </div>
        </div>
      </div>
    </div>

    <!-- 控制面板 -->
    <div class="control-panel">
      <div class="panel-title">AR设置</div>
      <div class="panel-controls">
        <div class="control-group">
          <div class="control-label">AR模式</div>
          <el-select v-model="arMode" size="small" style="width: 140px;">
            <el-option label="标准模式" value="standard" />
            <el-option label="增强模式" value="enhanced" />
            <el-option label="专业模式" value="professional" />
          </el-select>
        </div>
        <div class="control-group">
          <div class="control-label">摄像头</div>
          <el-select v-model="cameraType" size="small" style="width: 140px;">
            <el-option label="后置摄像头" value="back" />
            <el-option label="前置摄像头" value="front" />
          </el-select>
        </div>
        <div class="control-group">
          <div class="control-label">标记显示</div>
          <el-switch v-model="showMarkers" active-text="开启" inactive-text="关闭" />
        </div>
        <div class="control-group">
          <div class="control-label">声音提示</div>
          <el-switch v-model="soundAlerts" active-text="开启" inactive-text="关闭" />
        </div>
        <el-button type="primary" :icon="Save" @click="saveSettings">保存设置</el-button>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted, onUnmounted } from 'vue'
import {
  Play, Camera, Setting, VideoCamera, Capture, Close, Save
} from '@element-plus/icons-vue'
import { ElMessage, ElMessageBox } from 'element-plus'

// 数据
const isARStarted = ref(false)
const selectedFeature = ref('environment')
const arMode = ref('standard')
const cameraType = ref('back')
const showMarkers = ref(true)
const soundAlerts = ref(true)

// 水质数据
const waterTemperature = ref('25.5')
const dissolvedOxygen = ref('6.8')
const phValue = ref('7.2')
const ammoniaNitrogen = ref('0.2')

// AR标记
const arMarkers = reactive([
  { id: 1, title: '水温', value: '25.5', unit: '°C', top: '20%', left: '20%' },
  { id: 2, title: '溶解氧', value: '6.8', unit: 'mg/L', top: '20%', left: '70%' },
  { id: 3, title: 'pH值', value: '7.2', unit: '', top: '60%', left: '20%' },
  { id: 4, title: '氨氮', value: '0.2', unit: 'mg/L', top: '60%', left: '70%' }
])

// AR历史记录
const arHistory = reactive([
  {
    id: 1,
    title: '水质监测',
    date: '2024-01-01 10:00',
    image: 'https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=aquaculture%20water%20quality%20monitoring%20using%20AR%20technology%20with%20data%20overlays&image_size=square',
    description: '监测到水质参数正常，适合养殖',
    location: '恒兴惠州海域',
    type: '环境监测'
  },
  {
    id: 2,
    title: '病害识别',
    date: '2024-01-02 14:30',
    image: 'https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=fish%20disease%20detection%20using%20AR%20technology&image_size=square',
    description: '未检测到明显病害症状',
    location: '太二河源海域',
    type: '病害识别'
  }
])

// 方法
const startAR = () => {
  ElMessageBox.confirm('是否开始AR模式？', '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'info'
  }).then(() => {
    isARStarted.value = true
    ElMessage.success('AR模式已启动')
  }).catch(() => {
    // 取消操作
  })
}

const stopAR = () => {
  ElMessageBox.confirm('是否停止AR模式？', '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(() => {
    isARStarted.value = false
    ElMessage.success('AR模式已停止')
  }).catch(() => {
    // 取消操作
  })
}

const captureAR = () => {
  if (isARStarted.value) {
    ElMessage.success('AR拍照成功')
  } else {
    ElMessage.warning('请先启动AR模式')
  }
}

const showSettings = () => {
  ElMessage.info('AR设置功能开发中...')
}

const selectFeature = (feature) => {
  selectedFeature.value = feature
  ElMessage.success(`已切换到${getFeatureName(feature)}模式`)
}

const getFeatureName = (feature) => {
  const featureMap = {
    'environment': '环境监测',
    'disease': '病害识别',
    'feeding': '投喂指导',
    'growth': '生长监测'
  }
  return featureMap[feature] || feature
}

const getWaterTemperatureStatus = () => {
  const temp = parseFloat(waterTemperature.value)
  if (temp >= 20 && temp <= 30) return 'normal'
  if (temp < 20 || temp > 30) return 'warning'
  return 'normal'
}

const getWaterTemperatureStatusText = () => {
  const status = getWaterTemperatureStatus()
  if (status === 'normal') return '正常'
  if (status === 'warning') return '需关注'
  return '正常'
}

const getDissolvedOxygenStatus = () => {
  const oxygen = parseFloat(dissolvedOxygen.value)
  if (oxygen >= 5) return 'normal'
  if (oxygen >= 3 && oxygen < 5) return 'warning'
  if (oxygen < 3) return 'danger'
  return 'normal'
}

const getDissolvedOxygenStatusText = () => {
  const status = getDissolvedOxygenStatus()
  if (status === 'normal') return '正常'
  if (status === 'warning') return '需关注'
  if (status === 'danger') return '危险'
  return '正常'
}

const getPhStatus = () => {
  const ph = parseFloat(phValue.value)
  if (ph >= 6.5 && ph <= 8.5) return 'normal'
  if (ph < 6.5 || ph > 8.5) return 'warning'
  return 'normal'
}

const getPhStatusText = () => {
  const status = getPhStatus()
  if (status === 'normal') return '正常'
  if (status === 'warning') return '需关注'
  return '正常'
}

const getAmmoniaStatus = () => {
  const ammonia = parseFloat(ammoniaNitrogen.value)
  if (ammonia <= 0.5) return 'normal'
  if (ammonia > 0.5 && ammonia <= 1.0) return 'warning'
  if (ammonia > 1.0) return 'danger'
  return 'normal'
}

const getAmmoniaStatusText = () => {
  const status = getAmmoniaStatus()
  if (status === 'normal') return '正常'
  if (status === 'warning') return '需关注'
  if (status === 'danger') return '危险'
  return '正常'
}

const viewHistory = (history) => {
  ElMessage.info(`查看AR历史: ${history.title}`)
}

const shareHistory = (history) => {
  ElMessage.success(`分享AR历史: ${history.title}`)
}

const saveSettings = () => {
  ElMessage.success('AR设置已保存')
}

// 生命周期
onMounted(() => {
  // 检查摄像头权限
  if (navigator.mediaDevices && navigator.mediaDevices.getUserMedia) {
    // 摄像头权限检查逻辑
  }
})

onUnmounted(() => {
  // 清理AR资源
  if (isARStarted.value) {
    isARStarted.value = false
  }
})
</script>

<style scoped>
/* 基础样式 */
.ar-farming-container {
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

/* AR主界面 */
.ar-main {
  margin-bottom: 32px;
}

/* AR预览区域 */
.ar-preview {
  margin-bottom: 24px;
}

.ar-camera {
  width: 100%;
  height: 400px;
  background-color: #000;
  border-radius: 12px;
  overflow: hidden;
  position: relative;
  display: flex;
  align-items: center;
  justify-content: center;
}

.ar-camera.active {
  background-color: #1a1a1a;
}

.ar-placeholder {
  text-align: center;
  color: #666;
}

.ar-icon {
  font-size: 48px;
  margin-bottom: 16px;
}

.ar-message {
  font-size: 16px;
  margin-bottom: 8px;
}

.ar-submessage {
  font-size: 14px;
  color: #999;
}

.ar-overlay {
  position: absolute;
  top: 0;
  left: 0;
  width: 100%;
  height: 100%;
  pointer-events: none;
}

.ar-grid {
  position: absolute;
  top: 0;
  left: 0;
  width: 100%;
  height: 100%;
  background-image: linear-gradient(rgba(255, 255, 255, 0.1) 1px, transparent 1px),
                    linear-gradient(90deg, rgba(255, 255, 255, 0.1) 1px, transparent 1px);
  background-size: 50px 50px;
}

.ar-markers {
  position: absolute;
  top: 0;
  left: 0;
  width: 100%;
  height: 100%;
}

.ar-marker {
  position: absolute;
  width: 120px;
  background: rgba(0, 0, 0, 0.7);
  border: 1px solid rgba(0, 168, 232, 0.8);
  border-radius: 8px;
  padding: 12px;
  color: white;
  backdrop-filter: blur(10px);
  transition: all 0.3s;
}

.ar-marker:hover {
  background: rgba(0, 0, 0, 0.9);
  border-color: rgba(0, 200, 255, 1);
  transform: scale(1.05);
}

.marker-title {
  font-size: 12px;
  color: rgba(255, 255, 255, 0.8);
  margin-bottom: 4px;
}

.marker-value {
  font-size: 18px;
  font-weight: 600;
  color: #00ffff;
  margin-bottom: 2px;
}

.marker-unit {
  font-size: 10px;
  color: rgba(255, 255, 255, 0.6);
}

.ar-controls {
  position: absolute;
  bottom: 20px;
  left: 50%;
  transform: translateX(-50%);
  display: flex;
  gap: 20px;
}

/* AR功能选择 */
.ar-features {
  background-color: white;
  border-radius: 12px;
  padding: 20px;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.05);
  margin-bottom: 24px;
}

.ar-features h3 {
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

.feature-item.active {
  background-color: #ecf5ff;
  border: 1px solid #409eff;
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

/* AR数据面板 */
.ar-data-panel {
  background-color: white;
  border-radius: 12px;
  padding: 20px;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.05);
}

.ar-data-panel h3 {
  font-size: 16px;
  font-weight: 600;
  color: #303133;
  margin-bottom: 16px;
}

.data-grid {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 12px;
}

.data-item {
  padding: 16px;
  background-color: #f5f7fa;
  border-radius: 8px;
  transition: all 0.3s ease;
}

.data-item:hover {
  background-color: #ecf5ff;
  transform: translateY(-2px);
  box-shadow: 0 4px 12px rgba(64, 158, 255, 0.15);
}

.data-label {
  font-size: 12px;
  color: #909399;
  margin-bottom: 8px;
}

.data-value {
  font-size: 20px;
  font-weight: 600;
  color: #303133;
  margin-bottom: 4px;
}

.data-status {
  font-size: 12px;
  font-weight: 500;
}

.data-status.normal {
  color: #67c23a;
}

.data-status.warning {
  color: #e6a23c;
}

.data-status.danger {
  color: #f56c6c;
}

/* AR历史记录 */
.ar-history {
  background-color: white;
  border-radius: 12px;
  padding: 20px;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.05);
  margin-bottom: 24px;
}

.ar-history h3 {
  font-size: 16px;
  font-weight: 600;
  color: #303133;
  margin-bottom: 16px;
}

.history-grid {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.history-item {
  background-color: #f5f7fa;
  border-radius: 8px;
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
  margin-bottom: 12px;
}

.history-title {
  font-size: 14px;
  font-weight: 600;
  color: #303133;
}

.history-date {
  font-size: 12px;
  color: #909399;
}

.history-content {
  display: flex;
  gap: 12px;
  margin-bottom: 12px;
}

.history-image {
  flex-shrink: 0;
  width: 80px;
  height: 80px;
  border-radius: 4px;
  overflow: hidden;
}

.history-image img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.history-info {
  flex: 1;
}

.history-desc {
  font-size: 13px;
  color: #606266;
  margin-bottom: 8px;
  line-height: 1.4;
}

.history-meta {
  display: flex;
  gap: 10px;
  font-size: 11px;
  color: #909399;
}

.history-actions {
  display: flex;
  justify-content: flex-end;
  gap: 10px;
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
  .ar-camera {
    height: 300px;
  }

  .feature-grid {
    grid-template-columns: repeat(2, 1fr);
  }

  .data-grid {
    grid-template-columns: repeat(2, 1fr);
  }

  .panel-controls {
    grid-template-columns: repeat(2, 1fr);
  }
}

@media (max-width: 480px) {
  .ar-camera {
    height: 250px;
  }

  .feature-grid {
    grid-template-columns: repeat(2, 1fr);
  }

  .data-grid {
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