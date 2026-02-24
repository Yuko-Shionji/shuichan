<template>
  <div class="page-container">
    <div class="page-header">
      <div class="header-content">
        <h1 class="page-title">养殖环境智能监测系统</h1>
        <p class="page-subtitle">空-水-岸协同感知 · 多源数据融合 · 智能预警闭环</p>
      </div>
      <div class="header-actions">
        <el-button type="primary" :icon="Refresh" @click="refreshData" :loading="loading">实时刷新</el-button>
        <el-button type="warning" :icon="Bell" @click="showAlertCenter">
          预警中心
          <el-badge :value="alertCount" :max="99" v-if="alertCount > 0" />
        </el-button>
        <el-button type="success" :icon="Operation" @click="showBatchOperation">批量操作</el-button>
        <el-button type="info" :icon="Download" @click="exportData">导出数据</el-button>
      </div>
    </div>

    <div class="stats-grid">
      <div class="stat-item env-stat" :class="getParameterStatus('temperature')">
        <div class="stat-icon">🌡️</div>
        <div class="stat-value">{{ parameters.temperature }}°C</div>
        <div class="stat-label">水温</div>
        <div class="stat-trend" :class="getTrendClass('temperature')">
          {{ trends.temperature > 0 ? '↑' : '↓' }}{{ Math.abs(trends.temperature) }}°C/h
        </div>
      </div>

      <div class="stat-item env-stat" :class="getParameterStatus('oxygen')">
        <div class="stat-icon">💨</div>
        <div class="stat-value">{{ parameters.oxygen }} mg/L</div>
        <div class="stat-label">溶解氧</div>
        <div class="stat-trend" :class="getTrendClass('oxygen')">
          {{ trends.oxygen > 0 ? '↑' : '↓' }}{{ Math.abs(trends.oxygen) }}/h
        </div>
      </div>

      <div class="stat-item env-stat" :class="getParameterStatus('ph')">
        <div class="stat-icon">🧪</div>
        <div class="stat-value">{{ parameters.ph }}</div>
        <div class="stat-label">pH值</div>
        <div class="stat-trend" :class="getTrendClass('ph')">
          {{ trends.ph > 0 ? '↑' : '↓' }}{{ Math.abs(trends.ph) }}/h
        </div>
      </div>

      <div class="stat-item env-stat" :class="getParameterStatus('salinity')">
        <div class="stat-icon">🧂</div>
        <div class="stat-value">{{ parameters.salinity }}‰</div>
        <div class="stat-label">盐度</div>
        <div class="stat-trend" :class="getTrendClass('salinity')">
          {{ trends.salinity > 0 ? '↑' : '↓' }}{{ Math.abs(trends.salinity) }}‰/h
        </div>
      </div>

      <div class="stat-item env-stat warning-stat">
        <div class="stat-icon">⚠️</div>
        <div class="stat-value">{{ alertCount }}</div>
        <div class="stat-label">活跃预警</div>
        <div class="stat-trend negative">待处理</div>
      </div>

      <div class="stat-item env-stat">
        <div class="stat-icon">📡</div>
        <div class="stat-value">{{ onlineDevices }}/{{ totalDevices }}</div>
        <div class="stat-label">设备在线</div>
        <div class="stat-trend positive">正常</div>
      </div>
    </div>

    <div class="content-grid env-grid">
      <div class="left-column">
        <div class="tech-card">
          <div class="card-header">
            <h3>🗺️ 监测点位分布热力图</h3>
          </div>
          <div class="card-body">
            <div class="map-container">
              <div class="map-placeholder">
                <div class="map-grid-bg"></div>
                <div 
                  v-for="point in monitorPoints" 
                  :key="point.id"
                  class="monitor-point"
                  :class="point.qualityClass"
                  :style="{ left: point.x + '%', top: point.y + '%' }"
                  @click="selectPoint(point)">
                  <div class="point-marker">{{ point.name.substring(0, 2) }}</div>
                </div>
              </div>
            </div>
          </div>
        </div>

        <div class="tech-card">
          <div class="card-header">
            <h3>📡 空-水-岸协同感知</h3>
          </div>
          <div class="card-body">
            <div class="source-grid">
              <div class="source-item air">
                <div class="source-header">
                  <span class="source-icon">🛸</span>
                  <span class="source-name">无人机监测</span>
                  <el-tag size="small" type="success">在线</el-tag>
                </div>
                <div class="source-stats">
                  <div class="stat"><span class="stat-value">1256</span><span class="stat-label">数据点</span></div>
                  <div class="stat"><span class="stat-value">95%</span><span class="stat-label">覆盖率</span></div>
                </div>
              </div>
              <div class="source-item water">
                <div class="source-header">
                  <span class="source-icon">🚢</span>
                  <span class="source-name">无人船采样</span>
                  <el-tag size="small" type="success">在线</el-tag>
                </div>
                <div class="source-stats">
                  <div class="stat"><span class="stat-value">89</span><span class="stat-label">采样点</span></div>
                  <div class="stat"><span class="stat-value">98%</span><span class="stat-label">精确度</span></div>
                </div>
              </div>
              <div class="source-item shore">
                <div class="source-header">
                  <span class="source-icon">📡</span>
                  <span class="source-name">岸基传感器</span>
                  <el-tag size="small" type="success">在线</el-tag>
                </div>
                <div class="source-stats">
                  <div class="stat"><span class="stat-value">24</span><span class="stat-label">传感器</span></div>
                  <div class="stat"><span class="stat-value">实时</span><span class="stat-label">采样</span></div>
                </div>
              </div>
            </div>
          </div>
        </div>
      </div>

      <div class="right-column">
        <div class="tech-card">
          <div class="card-header">
            <h3>📈 多参数趋势分析</h3>
          </div>
          <div class="card-body">
            <div ref="trendChartRef" class="chart-container"></div>
          </div>
        </div>

        <div class="tech-card">
          <div class="card-header">
            <h3>⚠️ 预警中心</h3>
          </div>
          <div class="card-body">
            <div class="alert-list">
              <div 
                class="alert-item" 
                v-for="alert in alerts" 
                :key="alert.id"
                :class="alert.level">
                <div class="alert-content">
                  <div class="alert-type">{{ alert.type }}</div>
                  <div class="alert-detail">{{ alert.detail }}</div>
                  <div class="alert-meta">
                    <span>{{ alert.location }}</span>
                    <span>{{ alert.time }}</span>
                  </div>
                </div>
              </div>
            </div>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, onUnmounted, nextTick } from 'vue'
import { Refresh, Bell, Download, Operation } from '@element-plus/icons-vue'
import { ElMessage } from 'element-plus'
import * as echarts from 'echarts'

const loading = ref(false)
const alertCount = ref(5)
const onlineDevices = ref(18)
const totalDevices = ref(20)

const parameters = reactive({
  temperature: 25.2,
  oxygen: 6.5,
  ph: 7.9,
  salinity: 28.5
})

const trends = reactive({
  temperature: 0.3,
  oxygen: -0.2,
  ph: 0.1,
  salinity: 0.2
})

const monitorPoints = reactive([
  { id: 1, name: 'A区1号点', x: 20, y: 30, qualityClass: 'excellent' },
  { id: 2, name: 'A区2号点', x: 40, y: 25, qualityClass: 'good' },
  { id: 3, name: 'B区1号点', x: 60, y: 40, qualityClass: 'moderate' },
  { id: 4, name: 'B区2号点', x: 80, y: 35, qualityClass: 'good' },
  { id: 5, name: 'C区1号点', x: 30, y: 60, qualityClass: 'excellent' },
  { id: 6, name: 'C区2号点', x: 70, y: 70, qualityClass: 'poor' }
])

const alerts = reactive([
  { id: 1, type: '溶解氧偏低', detail: 'A区溶解氧浓度低于标准值', location: 'A区1号点', time: '10:30', level: 'warning' },
  { id: 2, type: '水温异常', detail: 'B区水温超出正常范围', location: 'B区2号点', time: '09:45', level: 'danger' },
  { id: 3, type: 'pH值波动', detail: 'C区pH值波动较大', location: 'C区1号点', time: '08:20', level: 'info' }
])

const trendChartRef = ref(null)
let trendChart = null

const getParameterStatus = (key) => {
  const value = parameters[key]
  const thresholds = {
    temperature: { min: 22, max: 28 },
    oxygen: { min: 5, max: 10 },
    ph: { min: 7.5, max: 8.5 },
    salinity: { min: 25, max: 32 }
  }
  const t = thresholds[key]
  if (!t) return ''
  if (value < t.min || value > t.max) return 'danger'
  return ''
}

const getTrendClass = (key) => {
  return trends[key] > 0 ? 'positive' : 'negative'
}

const refreshData = () => {
  loading.value = true
  setTimeout(() => {
    parameters.temperature = 25 + Math.random() * 2
    parameters.oxygen = 6 + Math.random() * 1
    parameters.ph = 7.8 + Math.random() * 0.3
    parameters.salinity = 28 + Math.random() * 2
    loading.value = false
    ElMessage.success('数据已刷新')
  }, 1000)
}

const showAlertCenter = () => ElMessage.info('预警中心已打开')
const showBatchOperation = () => ElMessage.info('批量操作')
const exportData = () => ElMessage.success('数据导出成功')
const selectPoint = (point) => ElMessage.success(`已选择: ${point.name}`)

const initTrendChart = () => {
  if (!trendChartRef.value) return
  trendChart = echarts.init(trendChartRef.value)
  const option = {
    backgroundColor: 'transparent',
    tooltip: { trigger: 'axis' },
    legend: {
      data: ['水温', '溶解氧', 'pH值'],
      textStyle: { color: '#a0d0ff' }
    },
    grid: { left: '3%', right: '4%', bottom: '3%', containLabel: true },
    xAxis: {
      type: 'category',
      boundaryGap: false,
      data: ['00:00', '04:00', '08:00', '12:00', '16:00', '20:00', '24:00'],
      axisLine: { lineStyle: { color: '#304056' } },
      axisLabel: { color: '#a0d0ff' }
    },
    yAxis: {
      type: 'value',
      axisLine: { lineStyle: { color: '#304056' } },
      axisLabel: { color: '#a0d0ff' },
      splitLine: { lineStyle: { color: '#304056' } }
    },
    series: [
      { name: '水温', type: 'line', smooth: true, data: [24, 24.5, 25, 25.5, 26, 25.5, 25], lineStyle: { color: '#f56c6c' }, itemStyle: { color: '#f56c6c' } },
      { name: '溶解氧', type: 'line', smooth: true, data: [6.2, 6.5, 6.8, 6.5, 6.3, 6.6, 6.5], lineStyle: { color: '#67c23a' }, itemStyle: { color: '#67c23a' } },
      { name: 'pH值', type: 'line', smooth: true, data: [7.8, 7.9, 8.0, 7.9, 7.8, 7.9, 7.9], lineStyle: { color: '#409eff' }, itemStyle: { color: '#409eff' } }
    ]
  }
  trendChart.setOption(option)
}

onMounted(() => {
  nextTick(() => {
    initTrendChart()
  })
})

onUnmounted(() => {
  if (trendChart) trendChart.dispose()
})
</script>

<style scoped>
.stats-grid {
  display: grid;
  grid-template-columns: repeat(6, 1fr);
  gap: 15px;
  margin-bottom: 20px;
}

.env-stat {
  background: linear-gradient(135deg, rgba(26, 42, 74, 0.8) 0%, rgba(13, 31, 60, 0.9) 100%);
  border-radius: 12px;
  padding: 20px;
  border: 1px solid rgba(64, 158, 255, 0.15);
  text-align: center;
  transition: all 0.3s;
}

.env-stat:hover {
  transform: translateY(-2px);
  box-shadow: 0 8px 25px rgba(0, 0, 0, 0.3);
}

.env-stat.danger {
  border-color: rgba(245, 108, 108, 0.5);
}

.warning-stat {
  border-color: rgba(245, 108, 108, 0.5);
}

.stat-trend.positive {
  color: #67c23a;
}

.stat-trend.negative {
  color: #f56c6c;
}

.content-grid.env-grid {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 20px;
  flex: 1;
  min-height: 0;
  overflow: auto;
}

.left-column,
.right-column {
  display: flex;
  flex-direction: column;
  gap: 20px;
}

.map-container {
  height: 250px;
  background: linear-gradient(135deg, rgba(0, 50, 100, 0.3), rgba(0, 30, 60, 0.5));
  border-radius: 8px;
  position: relative;
  overflow: hidden;
}

.map-placeholder {
  position: relative;
  width: 100%;
  height: 100%;
}

.map-grid-bg {
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background:
    repeating-linear-gradient(0deg, transparent, transparent 20px, rgba(0, 100, 200, 0.1) 20px, rgba(0, 100, 200, 0.1) 21px),
    repeating-linear-gradient(90deg, transparent, transparent 20px, rgba(0, 100, 200, 0.1) 20px, rgba(0, 100, 200, 0.1) 21px);
}

.monitor-point {
  position: absolute;
  cursor: pointer;
  transform: translate(-50%, -50%);
  z-index: 10;
}

.point-marker {
  width: 30px;
  height: 30px;
  border-radius: 50%;
  background: #409eff;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 10px;
  color: #fff;
  font-weight: bold;
  transition: all 0.3s;
}

.monitor-point.excellent .point-marker { background: #27ae60; }
.monitor-point.good .point-marker { background: #2ecc71; }
.monitor-point.moderate .point-marker { background: #f1c40f; }
.monitor-point.poor .point-marker { background: #e74c3c; }

.source-grid {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 15px;
}

.source-item {
  background: rgba(10, 30, 60, 0.5);
  border-radius: 8px;
  padding: 15px;
  border: 1px solid rgba(0, 150, 255, 0.15);
}

.source-header {
  display: flex;
  align-items: center;
  gap: 8px;
  margin-bottom: 10px;
}

.source-icon {
  font-size: 20px;
}

.source-name {
  flex: 1;
  color: #e0f7ff;
  font-size: 13px;
}

.source-stats {
  display: flex;
  gap: 15px;
}

.source-stats .stat {
  text-align: center;
}

.source-stats .stat-value {
  display: block;
  color: #00ffff;
  font-size: 16px;
  font-weight: 600;
}

.source-stats .stat-label {
  font-size: 11px;
  color: #8a9ab0;
}

.chart-container {
  height: 250px;
}

.alert-list {
  display: flex;
  flex-direction: column;
  gap: 10px;
}

.alert-item {
  background: rgba(10, 30, 60, 0.5);
  border-radius: 8px;
  padding: 12px;
  border-left: 3px solid #409eff;
}

.alert-item.warning {
  border-left-color: #e6a23c;
}

.alert-item.danger {
  border-left-color: #f56c6c;
}

.alert-type {
  color: #e0f7ff;
  font-weight: 500;
  margin-bottom: 4px;
}

.alert-detail {
  color: #a0d0ff;
  font-size: 12px;
  margin-bottom: 6px;
}

.alert-meta {
  display: flex;
  gap: 15px;
  font-size: 11px;
  color: #8a9ab0;
}

@media (max-width: 1200px) {
  .stats-grid {
    grid-template-columns: repeat(3, 1fr);
  }
  
  .content-grid.env-grid {
    grid-template-columns: 1fr;
  }
  
  .source-grid {
    grid-template-columns: 1fr;
  }
}
</style>
