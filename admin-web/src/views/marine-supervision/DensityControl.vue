<!-- src/views/marine-supervision/DensityControl.vue -->
<template>
  <div class="page-container">
    <!-- 页面标题 -->
    <div class="page-header">
      <div class="header-content">
        <h1 class="page-title">养殖密度管控</h1>
        <p class="page-subtitle">实时监测养殖密度，预警超标区域，优化养殖布局</p>
      </div>
      <div class="header-actions">
        <el-button type="primary" :icon="Refresh" @click="refreshData">刷新数据</el-button>
        <el-button type="warning" :icon="Warning" @click="showAlertConfig">报警设置</el-button>
        <el-button type="success" :icon="Download" @click="exportReport">导出报告</el-button>
      </div>
    </div>

    <!-- 密度统计概览 -->
    <div class="stats-grid">
      <div class="stat-item density-stat">
        <div class="stat-icon">📊</div>
        <div class="stat-value">82%</div>
        <div class="stat-label">总体合规率</div>
        <div class="stat-trend positive">+3.2%</div>
      </div>
      <div class="stat-item density-stat">
        <div class="stat-icon">⚠️</div>
        <div class="stat-value">7</div>
        <div class="stat-label">密度超标区域</div>
        <div class="stat-trend negative">+2</div>
      </div>
      <div class="stat-item density-stat">
        <div class="stat-icon">📍</div>
        <div class="stat-value">24</div>
        <div class="stat-label">监控点位</div>
        <div class="stat-trend positive">+3</div>
      </div>
      <div class="stat-item density-stat">
        <div class="stat-icon">⚡</div>
        <div class="stat-value">92.5%</div>
        <div class="stat-label">数据实时率</div>
        <div class="stat-trend positive">+0.8%</div>
      </div>
    </div>

    <!-- 主要内容区域 -->
    <div class="content-grid density-grid">
      <!-- 热力图区域 -->
      <div class="left-column">
        <div class="tech-card">
          <div class="card-header">
            <h3>养殖密度热力图</h3>
            <div class="card-actions">
              <el-select v-model="densityLayer" size="small" style="width: 140px;">
                <el-option label="网箱密度" value="cage" />
                <el-option label="池塘密度" value="pond" />
                <el-option label="总养殖密度" value="total" />
              </el-select>
              <el-button type="text" :icon="FullScreen" @click="toggleFullscreen">全屏</el-button>
            </div>
          </div>
          <div class="card-body">
            <div class="density-map-container">
              <div class="map-header">
<<<<<<< HEAD
                <div class="map-title">恒兴、太二养殖区域密度分布</div>
=======
                <div class="map-title">宁德市养殖密度分布</div>
>>>>>>> 14f98122adc0e36a1614231645ab1e38410aaff0
                <div class="map-time">更新时间: {{ currentTime }}</div>
              </div>

              <!-- 模拟热力图 -->
              <div class="heatmap-container">
                <div class="heatmap-grid">
                  <div v-for="cell in heatmapCells" :key="cell.id"
                       class="heatmap-cell"
                       :style="getHeatmapStyle(cell)"
                       :class="getDensityClass(cell.density)"
                       @click="handleCellClick(cell)">
                    <div class="cell-tooltip">
                      <div class="tooltip-location">{{ cell.location }}</div>
                      <div class="tooltip-density">密度: {{ cell.density }}%</div>
                      <div class="tooltip-status" :class="getDensityClass(cell.density)">
                        {{ getDensityStatus(cell.density) }}
                      </div>
                    </div>
                  </div>
                </div>
              </div>

              <div class="map-legend">
                <div class="legend-title">密度等级</div>
                <div class="legend-items">
                  <div class="legend-item">
                    <span class="legend-color normal"></span>
                    <span class="legend-text">正常(0-60%)</span>
                  </div>
                  <div class="legend-item">
                    <span class="legend-color warning"></span>
                    <span class="legend-text">预警(60-80%)</span>
                  </div>
                  <div class="legend-item">
                    <span class="legend-color danger"></span>
                    <span class="legend-text">超标(80-100%)</span>
                  </div>
                </div>
              </div>
            </div>
          </div>
        </div>
      </div>

      <!-- 数据表格区域 -->
      <div class="right-column">
        <div class="tech-card">
          <div class="card-header">
            <h3>密度超标区域</h3>
            <div class="card-actions">
              <el-input v-model="searchQuery" placeholder="搜索区域..." size="small" style="width: 180px;" clearable>
                <template #prefix>
                  <el-icon><Search /></el-icon>
                </template>
              </el-input>
            </div>
          </div>
          <div class="card-body">
            <div class="density-table">
              <el-table :data="filteredOverflowData" class="data-table" style="width: 100%" stripe>
                <el-table-column prop="zone" label="区域" width="120">
                  <template #default="scope">
                    <div class="zone-info">
                      <div class="zone-name">{{ scope.row.zone }}</div>
                      <div class="zone-coord">{{ scope.row.coordinate }}</div>
                    </div>
                  </template>
                </el-table-column>
                <el-table-column prop="density" label="当前密度" width="100">
                  <template #default="scope">
                    <div class="density-display" :class="getDensityClass(scope.row.density)">
                      {{ scope.row.density }}%
                    </div>
                  </template>
                </el-table-column>
                <el-table-column prop="limit" label="限定密度" width="100">
                  <template #default="scope">
                    <div class="limit-display">{{ scope.row.limit }}%</div>
                  </template>
                </el-table-column>
                <el-table-column prop="exceed" label="超标幅度" width="100">
                  <template #default="scope">
                    <div class="exceed-display" :class="getExceedClass(scope.row.exceed)">
                      +{{ scope.row.exceed }}%
                    </div>
                  </template>
                </el-table-column>
                <el-table-column prop="type" label="养殖类型" width="100">
                  <template #default="scope">
                    <el-tag :type="getTypeTag(scope.row.type)" size="small">
                      {{ scope.row.type }}
                    </el-tag>
                  </template>
                </el-table-column>
                <el-table-column prop="duration" label="超标时长" width="100">
                  <template #default="scope">
                    <div class="duration-display">{{ scope.row.duration }}</div>
                  </template>
                </el-table-column>
                <el-table-column label="操作" width="120" fixed="right">
                  <template #default="scope">
                    <el-button size="small" type="primary" @click="handleViewDetail(scope.row)">详情</el-button>
                    <el-button size="small" type="warning" @click="handleSendNotice(scope.row)">通知</el-button>
                  </template>
                </el-table-column>
              </el-table>
            </div>

            <!-- 统计摘要 -->
            <div class="summary-cards">
              <div class="summary-card">
                <div class="summary-title">平均超标幅度</div>
                <div class="summary-value danger">+18.5%</div>
              </div>
              <div class="summary-card">
                <div class="summary-title">最长超标时长</div>
                <div class="summary-value">15天</div>
              </div>
              <div class="summary-card">
                <div class="summary-title">预警处理率</div>
                <div class="summary-value success">76.3%</div>
              </div>
            </div>
          </div>
        </div>

        <!-- 趋势图表 -->
        <div class="tech-card">
          <div class="card-header">
            <h3>密度变化趋势</h3>
            <div class="card-actions">
              <el-select v-model="trendPeriod" size="small" style="width: 120px;">
                <el-option label="7天" value="7" />
                <el-option label="30天" value="30" />
                <el-option label="90天" value="90" />
              </el-select>
            </div>
          </div>
          <div class="card-body">
            <div class="trend-chart-placeholder">
              <div class="trend-header">
                <div class="trend-title">月度密度变化</div>
<<<<<<< HEAD
                <div class="trend-subtitle">恒兴南沙养殖基地</div>
=======
                <div class="trend-subtitle">霞浦县网箱养殖区</div>
>>>>>>> 14f98122adc0e36a1614231645ab1e38410aaff0
              </div>
              <div class="trend-lines">
                <div class="trend-line current" :style="{ width: '85%' }"></div>
                <div class="trend-line limit" :style="{ width: '60%' }"></div>
              </div>
              <div class="trend-legend">
                <div class="legend-item">
                  <span class="legend-dot current"></span>
                  <span>当前密度</span>
                </div>
                <div class="legend-item">
                  <span class="legend-dot limit"></span>
                  <span>标准限值</span>
                </div>
              </div>
            </div>
          </div>
        </div>
      </div>
    </div>

    <!-- 控制面板 -->
    <div class="control-panel">
      <div class="panel-title">密度管控设置</div>
      <div class="panel-controls">
        <div class="control-group">
          <div class="control-label">预警阈值</div>
          <el-slider v-model="warningThreshold" :max="100" :min="0" :step="5" show-input />
        </div>
        <div class="control-group">
          <div class="control-label">超标阈值</div>
          <el-slider v-model="overflowThreshold" :max="100" :min="0" :step="5" show-input />
        </div>
        <div class="control-group">
          <div class="control-label">刷新频率</div>
          <el-select v-model="refreshRate" size="small" style="width: 120px;">
            <el-option label="实时(5s)" value="5" />
            <el-option label="快速(30s)" value="30" />
            <el-option label="标准(1min)" value="60" />
            <el-option label="节能(5min)" value="300" />
          </el-select>
        </div>
        <el-button type="primary" :icon="Setting" @click="saveSettings">保存设置</el-button>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted, onUnmounted } from 'vue'
import { Refresh, Warning, Download, Search, Setting, FullScreen } from '@element-plus/icons-vue'
import { ElMessage } from 'element-plus'

// 数据
const densityLayer = ref('cage')
const searchQuery = ref('')
const trendPeriod = ref('30')
const warningThreshold = ref(60)
const overflowThreshold = ref(80)
const refreshRate = ref('60')
const currentTime = ref('')

// 热力图数据
const heatmapCells = reactive([
<<<<<<< HEAD
  { id: 1, location: '恒兴惠州养殖基地', density: 45, x: 15, y: 20, status: 'normal' },
  { id: 2, location: '恒兴南沙养殖基地', density: 72, x: 35, y: 25, status: 'warning' },
  { id: 3, location: '恒兴番禺养殖基地', density: 88, x: 60, y: 40, status: 'danger' },
  { id: 4, location: '太二河源东源工厂化基地', density: 65, x: 45, y: 60, status: 'warning' },
  { id: 5, location: '太二佛山土塘养殖基地', density: 92, x: 75, y: 30, status: 'danger' },
  { id: 6, location: '太二河源西源工厂化基地', density: 38, x: 85, y: 50, status: 'normal' },
  { id: 7, location: '恒兴阳江养殖基地', density: 55, x: 25, y: 70, status: 'normal' },
  { id: 8, location: '恒兴湛江养殖基地', density: 78, x: 55, y: 75, status: 'warning' }
=======
  { id: 1, location: '霞浦县东区', density: 45, x: 15, y: 20, status: 'normal' },
  { id: 2, location: '霞浦县西区', density: 72, x: 35, y: 25, status: 'warning' },
  { id: 3, location: '蕉城区南区', density: 88, x: 60, y: 40, status: 'danger' },
  { id: 4, location: '蕉城区北区', density: 65, x: 45, y: 60, status: 'warning' },
  { id: 5, location: '福鼎市沿海', density: 92, x: 75, y: 30, status: 'danger' },
  { id: 6, location: '福鼎市内陆', density: 38, x: 85, y: 50, status: 'normal' },
  { id: 7, location: '福安市中心', density: 55, x: 25, y: 70, status: 'normal' },
  { id: 8, location: '福安市郊区', density: 78, x: 55, y: 75, status: 'warning' }
>>>>>>> 14f98122adc0e36a1614231645ab1e38410aaff0
])

// 超标数据
const overflowData = reactive([
<<<<<<< HEAD
  { zone: '恒兴番禺养殖基地', coordinate: '恒兴集团', density: 88, limit: 60, exceed: 28, type: '网箱养殖', duration: '3天' },
  { zone: '太二佛山土塘养殖基地', coordinate: '太二集团', density: 92, limit: 70, exceed: 22, type: '池塘养殖', duration: '5天' },
  { zone: '恒兴南沙养殖基地', coordinate: '恒兴集团', density: 85, limit: 65, exceed: 20, type: '网箱养殖', duration: '2天' },
  { zone: '恒兴湛江养殖基地', coordinate: '恒兴集团', density: 78, limit: 60, exceed: 18, type: '网箱养殖', duration: '1天' },
  { zone: '太二河源东源工厂化基地', coordinate: '太二集团', density: 95, limit: 70, exceed: 25, type: '工厂化养殖', duration: '7天' },
  { zone: '恒兴阳江养殖基地', coordinate: '恒兴集团', density: 82, limit: 65, exceed: 17, type: '网箱养殖', duration: '4天' }
=======
  { zone: '霞浦三号网箱', coordinate: '119.3°E, 26.8°N', density: 88, limit: 60, exceed: 28, type: '网箱养殖', duration: '3天' },
  { zone: '蕉城五号池塘', coordinate: '119.5°E, 26.6°N', density: 92, limit: 70, exceed: 22, type: '池塘养殖', duration: '5天' },
  { zone: '福鼎一号海域', coordinate: '120.1°E, 27.1°N', density: 85, limit: 65, exceed: 20, type: '网箱养殖', duration: '2天' },
  { zone: '蕉城七号网箱', coordinate: '119.4°E, 26.7°N', density: 78, limit: 60, exceed: 18, type: '网箱养殖', duration: '1天' },
  { zone: '霞浦九号池塘', coordinate: '119.2°E, 26.9°N', density: 95, limit: 70, exceed: 25, type: '池塘养殖', duration: '7天' },
  { zone: '福安三号海域', coordinate: '119.8°E, 27.0°N', density: 82, limit: 65, exceed: 17, type: '网箱养殖', duration: '4天' }
>>>>>>> 14f98122adc0e36a1614231645ab1e38410aaff0
])

// 计算属性
const filteredOverflowData = computed(() => {
  if (!searchQuery.value) return overflowData
  return overflowData.filter(item =>
      item.zone.toLowerCase().includes(searchQuery.value.toLowerCase()) ||
      item.type.includes(searchQuery.value)
  )
})

// 方法
const getHeatmapStyle = (cell) => ({
  left: `${cell.x}%`,
  top: `${cell.y}%`,
  opacity: cell.density / 100 * 0.7 + 0.3
})

const getDensityClass = (density) => {
  if (density >= 80) return 'danger'
  if (density >= 60) return 'warning'
  return 'normal'
}

const getDensityStatus = (density) => {
  if (density >= 80) return '超标'
  if (density >= 60) return '预警'
  return '正常'
}

const getTypeTag = (type) => {
  const typeMap = {
    '网箱养殖': 'primary',
    '池塘养殖': 'success',
    '围网养殖': 'warning',
    '底播养殖': 'info'
  }
  return typeMap[type] || 'default'
}

const getExceedClass = (exceed) => {
  if (exceed >= 25) return 'danger'
  if (exceed >= 15) return 'warning'
  return 'info'
}

const refreshData = () => {
  ElMessage.success('密度数据已刷新')
  updateTime()
}

const showAlertConfig = () => {
  ElMessage.info('报警设置功能开发中...')
}

const exportReport = () => {
  ElMessage.success('密度管控报告导出成功')
}

const toggleFullscreen = () => {
  ElMessage.info('全屏模式开发中...')
}

const handleCellClick = (cell) => {
  ElMessage.info(`点击了 ${cell.location}，当前密度 ${cell.density}%`)
}

const handleViewDetail = (row) => {
  ElMessage.info(`查看 ${row.zone} 的详细密度信息`)
}

const handleSendNotice = (row) => {
  ElMessage.success(`已向 ${row.zone} 发送密度超标通知`)
}

const saveSettings = () => {
  ElMessage.success('密度管控设置已保存')
}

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

// 定时更新
let timer
onMounted(() => {
  updateTime()
  timer = setInterval(updateTime, 5000)
})

onUnmounted(() => {
  if (timer) clearInterval(timer)
})
</script>

<style scoped>
@import '@/styles/page-styles.scss';

/* 密度统计卡片特殊样式 */
.density-stat {
  background: linear-gradient(135deg, rgba(0, 100, 200, 0.25), rgba(0, 50, 150, 0.35));
}

/* 布局调整 */
.density-grid {
  display: grid;
  grid-template-columns: 1fr 400px;
  gap: 20px;
  margin-bottom: 20px;
}

/* 热力图容器 */
.density-map-container {
  background: linear-gradient(135deg, #0a1e3a, #0c2444);
  border-radius: 12px;
  padding: 20px;
  position: relative;
  overflow: hidden;
  min-height: 400px;
}

.map-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
}

.map-title {
  color: #00ffff;
  font-size: 18px;
  font-weight: 600;
}

.map-time {
  color: rgba(160, 208, 255, 0.7);
  font-size: 12px;
  background: rgba(0, 40, 80, 0.5);
  padding: 4px 8px;
  border-radius: 4px;
}

/* 热力图网格 */
.heatmap-container {
  position: relative;
  height: 300px;
  background: rgba(0, 30, 60, 0.5);
  border-radius: 8px;
  overflow: hidden;
}

.heatmap-grid {
  position: relative;
  width: 100%;
  height: 100%;
}

.heatmap-cell {
  position: absolute;
  width: 50px;
  height: 50px;
  border-radius: 50%;
  transform: translate(-50%, -50%);
  cursor: pointer;
  transition: all 0.3s;
  border: 2px solid transparent;
}

.heatmap-cell:hover {
  transform: translate(-50%, -50%) scale(1.3);
  border-color: rgba(255, 255, 255, 0.5);
  z-index: 10;
}

.heatmap-cell.normal {
  background: radial-gradient(circle, rgba(0, 255, 136, 0.6), rgba(0, 255, 136, 0.3));
  box-shadow: 0 0 15px rgba(0, 255, 136, 0.4);
}

.heatmap-cell.warning {
  background: radial-gradient(circle, rgba(255, 170, 0, 0.6), rgba(255, 170, 0, 0.3));
  box-shadow: 0 0 15px rgba(255, 170, 0, 0.4);
}

.heatmap-cell.danger {
  background: radial-gradient(circle, rgba(255, 77, 79, 0.6), rgba(255, 77, 79, 0.3));
  box-shadow: 0 0 15px rgba(255, 77, 79, 0.4);
}

.cell-tooltip {
  position: absolute;
  bottom: 100%;
  left: 50%;
  transform: translateX(-50%);
  background: rgba(0, 30, 60, 0.95);
  color: #e0f7ff;
  padding: 8px 12px;
  border-radius: 6px;
  font-size: 12px;
  white-space: nowrap;
  opacity: 0;
  transition: opacity 0.3s;
  pointer-events: none;
  border: 1px solid rgba(0, 150, 255, 0.3);
  z-index: 100;
}

.heatmap-cell:hover .cell-tooltip {
  opacity: 1;
}

.tooltip-location {
  font-weight: 600;
  color: #00ffff;
  margin-bottom: 2px;
}

.tooltip-density {
  margin-bottom: 2px;
}

.tooltip-status {
  font-size: 11px;
  padding: 2px 6px;
  border-radius: 3px;
  display: inline-block;
}

.tooltip-status.normal {
  background: rgba(0, 255, 136, 0.2);
  color: #00ff88;
}

.tooltip-status.warning {
  background: rgba(255, 170, 0, 0.2);
  color: #ffaa00;
}

.tooltip-status.danger {
  background: rgba(255, 77, 79, 0.2);
  color: #ff4d4f;
}

/* 图例样式 */
.map-legend {
  margin-top: 20px;
  padding: 15px;
  background: rgba(0, 40, 80, 0.4);
  border-radius: 8px;
}

.legend-title {
  color: #a0d0ff;
  font-size: 14px;
  font-weight: 600;
  margin-bottom: 10px;
}

.legend-items {
  display: flex;
  gap: 20px;
}

.legend-item {
  display: flex;
  align-items: center;
  gap: 8px;
}

.legend-color {
  width: 16px;
  height: 16px;
  border-radius: 4px;
}

.legend-color.normal {
  background: rgba(0, 255, 136, 0.6);
  box-shadow: 0 0 8px rgba(0, 255, 136, 0.4);
}

.legend-color.warning {
  background: rgba(255, 170, 0, 0.6);
  box-shadow: 0 0 8px rgba(255, 170, 0, 0.4);
}

.legend-color.danger {
  background: rgba(255, 77, 79, 0.6);
  box-shadow: 0 0 8px rgba(255, 77, 79, 0.4);
}

.legend-text {
  color: rgba(160, 208, 255, 0.8);
  font-size: 12px;
}

/* 表格相关样式 */
.zone-info {
  line-height: 1.4;
}

.zone-name {
  color: #e0f7ff;
  font-weight: 500;
}

.zone-coord {
  color: rgba(160, 208, 255, 0.6);
  font-size: 11px;
}

.density-display {
  font-weight: 600;
  padding: 4px 8px;
  border-radius: 4px;
  text-align: center;
}

.density-display.normal {
  background: rgba(0, 255, 136, 0.15);
  color: #00ff88;
}

.density-display.warning {
  background: rgba(255, 170, 0, 0.15);
  color: #ffaa00;
}

.density-display.danger {
  background: rgba(255, 77, 79, 0.15);
  color: #ff4d4f;
}

.limit-display {
  color: #a0d0ff;
  text-align: center;
}

.exceed-display {
  font-weight: 600;
  text-align: center;
}

.exceed-display.danger {
  color: #ff4d4f;
}

.exceed-display.warning {
  color: #ffaa00;
}

.exceed-display.info {
  color: #00a8e8;
}

.duration-display {
  color: rgba(160, 208, 255, 0.8);
  text-align: center;
}

/* 统计摘要 */
.summary-cards {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 15px;
  margin-top: 20px;
}

.summary-card {
  background: rgba(0, 40, 80, 0.4);
  border: 1px solid rgba(0, 150, 255, 0.2);
  border-radius: 8px;
  padding: 15px;
  text-align: center;
}

.summary-title {
  color: rgba(160, 208, 255, 0.8);
  font-size: 12px;
  margin-bottom: 8px;
}

.summary-value {
  color: #00ffff;
  font-size: 20px;
  font-weight: 700;
}

.summary-value.success {
  color: #00ff88;
}

.summary-value.danger {
  color: #ff4d4f;
}

/* 趋势图表占位 */
.trend-chart-placeholder {
  background: linear-gradient(135deg, rgba(0, 50, 100, 0.3), rgba(0, 30, 60, 0.5));
  border-radius: 8px;
  padding: 20px;
  height: 150px;
}

.trend-header {
  margin-bottom: 20px;
}

.trend-title {
  color: #e0f7ff;
  font-size: 16px;
  font-weight: 600;
}

.trend-subtitle {
  color: rgba(160, 208, 255, 0.7);
  font-size: 12px;
}

.trend-lines {
  height: 60px;
  position: relative;
  margin-bottom: 20px;
}

.trend-line {
  height: 4px;
  border-radius: 2px;
  position: absolute;
  top: 20px;
  transition: width 0.5s ease;
}

.trend-line.current {
  background: linear-gradient(90deg, #00a8e8, #00ffff);
  box-shadow: 0 0 10px rgba(0, 168, 232, 0.5);
}

.trend-line.limit {
  background: linear-gradient(90deg, #ffaa00, #ffcc00);
  box-shadow: 0 0 10px rgba(255, 170, 0, 0.5);
  top: 40px;
}

.trend-legend {
  display: flex;
  gap: 20px;
  justify-content: center;
}

.trend-legend .legend-item {
  display: flex;
  align-items: center;
  gap: 8px;
  color: rgba(160, 208, 255, 0.8);
  font-size: 12px;
}

.legend-dot {
  width: 12px;
  height: 12px;
  border-radius: 50%;
}

.legend-dot.current {
  background: #00a8e8;
  box-shadow: 0 0 8px #00a8e8;
}

.legend-dot.limit {
  background: #ffaa00;
  box-shadow: 0 0 8px #ffaa00;
}

/* 控制面板 */
.control-panel {
  background: rgba(0, 40, 80, 0.4);
  border: 1px solid rgba(0, 150, 255, 0.2);
  border-radius: 12px;
  padding: 20px;
  margin-top: 20px;
}

.panel-title {
  color: #00ffff;
  font-size: 16px;
  font-weight: 600;
  margin-bottom: 20px;
}

.panel-controls {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(200px, 1fr));
  gap: 20px;
}

.control-group {
  display: flex;
  flex-direction: column;
  gap: 10px;
}

.control-label {
  color: #a0d0ff;
  font-size: 14px;
  font-weight: 500;
}

@media (max-width: 1200px) {
  .density-grid {
    grid-template-columns: 1fr;
  }

  .summary-cards {
    grid-template-columns: repeat(2, 1fr);
  }

  .panel-controls {
    grid-template-columns: 1fr;
  }
}

@media (max-width: 768px) {
  .summary-cards {
    grid-template-columns: 1fr;
  }

  .legend-items {
    flex-direction: column;
    gap: 10px;
  }
}
</style>