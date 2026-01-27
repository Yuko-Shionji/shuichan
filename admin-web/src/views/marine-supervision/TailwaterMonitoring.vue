<!-- src/views/marine-supervision/TailwaterMonitoring.vue -->
<template>
  <div class="page-container">
    <!-- 页面标题 -->
    <div class="page-header">
      <div class="header-content">
        <h1 class="page-title">尾水排放监测</h1>
        <p class="page-subtitle">构建尾水排放实时监测与超标预警系统</p>
      </div>
      <div class="header-actions">
        <el-button type="primary" :icon="Refresh" @click="refreshData">刷新数据</el-button>
        <el-button type="warning" :icon="Warning" @click="showAlertConfig">预警设置</el-button>
        <el-button type="success" :icon="Download" @click="exportReport">导出报告</el-button>
      </div>
    </div>

    <!-- 排放统计概览 -->
    <div class="stats-grid">
      <div class="stat-item tailwater-stat">
        <div class="stat-icon">💧</div>
        <div class="stat-value">18.5</div>
        <div class="stat-label">平均COD浓度 (mg/L)</div>
        <div class="stat-trend negative">+0.8</div>
      </div>
      <div class="stat-item tailwater-stat">
        <div class="stat-icon">⚠️</div>
        <div class="stat-value">3</div>
        <div class="stat-label">超标排放点</div>
        <div class="stat-trend negative">+1</div>
      </div>
      <div class="stat-item tailwater-stat">
        <div class="stat-icon">📍</div>
        <div class="stat-value">12</div>
        <div class="stat-label">监测点位</div>
        <div class="stat-trend positive">+2</div>
      </div>
      <div class="stat-item tailwater-stat">
        <div class="stat-icon">⚡</div>
        <div class="stat-value">94.2%</div>
        <div class="stat-label">数据实时率</div>
        <div class="stat-trend positive">+0.6%</div>
      </div>
    </div>

    <!-- 主要内容区域 -->
    <div class="content-grid tailwater-grid">
      <!-- 排放监测地图 -->
      <div class="left-column">
        <div class="tech-card">
          <div class="card-header">
            <h3>尾水排放监测地图</h3>
            <div class="card-actions">
              <el-select v-model="monitoringParameter" size="small" style="width: 140px;">
                <el-option label="COD" value="cod" />
                <el-option label="氨氮" value="ammonia" />
                <el-option label="总磷" value="phosphorus" />
                <el-option label="pH值" value="ph" />
              </el-select>
              <el-button type="text" :icon="FullScreen" @click="toggleFullscreen">全屏</el-button>
            </div>
          </div>
          <div class="card-body">
            <div class="tailwater-map-container">
              <div class="map-header">
                <div class="map-title">恒兴、太二养殖区域尾水排放监测</div>
                <div class="map-time">更新时间: {{ currentTime }}</div>
              </div>

              <!-- 模拟地图 -->
              <div class="mock-map">
                <div class="tailwater-point"
                     v-for="point in tailwaterPoints"
                     :key="point.id"
                     :style="{ left: point.x + '%', top: point.y + '%' }"
                     :class="point.status"
                     @click="handlePointClick(point)">
                  <div class="point-tooltip">
                    <div class="tooltip-location">{{ point.location }}</div>
                    <div class="tooltip-parameter">COD: {{ point.cod }} mg/L</div>
                    <div class="tooltip-ammonia">氨氮: {{ point.ammonia }} mg/L</div>
                    <div class="tooltip-phosphorus">总磷: {{ point.phosphorus }} mg/L</div>
                    <div class="tooltip-ph">pH值: {{ point.ph }}</div>
                    <div class="tooltip-status" :class="point.status">
                      {{ getStatusText(point.status) }}
                    </div>
                  </div>
                </div>
              </div>

              <div class="map-legend">
                <div class="legend-title">排放状态</div>
                <div class="legend-items">
                  <div class="legend-item">
                    <span class="legend-dot normal"></span>
                    <span class="legend-text">正常</span>
                  </div>
                  <div class="legend-item">
                    <span class="legend-dot warning"></span>
                    <span class="legend-text">预警</span>
                  </div>
                  <div class="legend-item">
                    <span class="legend-dot danger"></span>
                    <span class="legend-text">超标</span>
                  </div>
                </div>
              </div>
            </div>
          </div>
        </div>
      </div>

      <!-- 排放数据表格 -->
      <div class="right-column">
        <div class="tech-card">
          <div class="card-header">
            <h3>排放监测数据</h3>
            <div class="card-actions">
              <el-input v-model="searchQuery" placeholder="搜索排放点..." size="small" style="width: 180px;" clearable>
                <template #prefix>
                  <el-icon><Search /></el-icon>
                </template>
              </el-input>
            </div>
          </div>
          <div class="card-body">
            <div class="tailwater-table">
              <el-table :data="filteredTailwaterData" class="data-table" style="width: 100%" stripe>
                <el-table-column prop="location" label="排放点" width="150">
                  <template #default="scope">
                    <div class="location-info">
                      <div class="location-name">{{ scope.row.location }}</div>
                      <div class="location-owner">{{ scope.row.owner }}</div>
                    </div>
                  </template>
                </el-table-column>
                <el-table-column prop="cod" label="COD" width="100">
                  <template #default="scope">
                    <div class="parameter-display" :class="getStatusClass(scope.row.cod, 20)">
                      {{ scope.row.cod }} mg/L
                    </div>
                  </template>
                </el-table-column>
                <el-table-column prop="ammonia" label="氨氮" width="100">
                  <template #default="scope">
                    <div class="parameter-display" :class="getStatusClass(scope.row.ammonia, 2)">
                      {{ scope.row.ammonia }} mg/L
                    </div>
                  </template>
                </el-table-column>
                <el-table-column prop="phosphorus" label="总磷" width="100">
                  <template #default="scope">
                    <div class="parameter-display" :class="getStatusClass(scope.row.phosphorus, 0.5)">
                      {{ scope.row.phosphorus }} mg/L
                    </div>
                  </template>
                </el-table-column>
                <el-table-column prop="ph" label="pH值" width="100">
                  <template #default="scope">
                    <div class="parameter-display" :class="getPHClass(scope.row.ph)">
                      {{ scope.row.ph }}
                    </div>
                  </template>
                </el-table-column>
                <el-table-column prop="lastUpdate" label="最后更新" width="120">
                  <template #default="scope">
                    <div class="update-time">{{ scope.row.lastUpdate }}</div>
                  </template>
                </el-table-column>
                <el-table-column label="操作" width="120" fixed="right">
                  <template #default="scope">
                    <el-button size="small" type="primary" @click="handleViewDetail(scope.row)">详情</el-button>
                    <el-button size="small" type="warning" @click="handleAlert(scope.row)">预警</el-button>
                  </template>
                </el-table-column>
              </el-table>
            </div>

            <!-- 统计摘要 -->
            <div class="summary-cards">
              <div class="summary-card">
                <div class="summary-title">平均COD浓度</div>
                <div class="summary-value normal">15.2 mg/L</div>
              </div>
              <div class="summary-card">
                <div class="summary-title">平均氨氮浓度</div>
                <div class="summary-value warning">1.8 mg/L</div>
              </div>
              <div class="summary-card">
                <div class="summary-title">平均总磷浓度</div>
                <div class="summary-value normal">0.35 mg/L</div>
              </div>
            </div>
          </div>
        </div>

        <!-- 趋势图表 -->
        <div class="tech-card">
          <div class="card-header">
            <h3>排放浓度变化趋势</h3>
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
                <div class="trend-title">月度COD浓度变化</div>
                <div class="trend-subtitle">恒兴南沙养殖基地</div>
              </div>
              <div class="trend-lines">
                <div class="trend-line current" :style="{ width: '65%' }"></div>
                <div class="trend-line limit" :style="{ width: '80%' }"></div>
              </div>
              <div class="trend-legend">
                <div class="legend-item">
                  <span class="legend-dot current"></span>
                  <span>当前浓度</span>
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

    <!-- 超标记录 -->
    <div class="tech-card">
      <div class="card-header">
        <h3>超标排放记录</h3>
        <div class="card-actions">
          <el-date-picker
            v-model="dateRange"
            type="daterange"
            range-separator="至"
            start-placeholder="开始日期"
            end-placeholder="结束日期"
            size="small"
          />
        </div>
      </div>
      <div class="card-body">
        <div class="overflow-table">
          <el-table :data="overflowRecords" class="data-table" style="width: 100%" stripe>
            <el-table-column prop="id" label="记录编号" width="100" />
            <el-table-column prop="location" label="排放点" width="150" />
            <el-table-column prop="parameter" label="超标参数" width="100">
              <template #default="scope">
                <el-tag type="danger" size="small">
                  {{ scope.row.parameter }}
                </el-tag>
              </template>
            </el-table-column>
            <el-table-column prop="actualValue" label="实际值" width="100">
              <template #default="scope">
                <div class="actual-value danger">{{ scope.row.actualValue }}</div>
              </template>
            </el-table-column>
            <el-table-column prop="limitValue" label="标准值" width="100">
              <template #default="scope">
                <div class="limit-value">{{ scope.row.limitValue }}</div>
              </template>
            </el-table-column>
            <el-table-column prop="exceedRate" label="超标率" width="100">
              <template #default="scope">
                <div class="exceed-rate danger">+{{ scope.row.exceedRate }}%</div>
              </template>
            </el-table-column>
            <el-table-column prop="recordTime" label="记录时间" width="120" />
            <el-table-column label="操作" width="120" fixed="right">
              <template #default="scope">
                <el-button size="small" type="primary" @click="handleViewRecord(scope.row)">详情</el-button>
                <el-button size="small" type="warning" @click="handleProcess(scope.row)">处理</el-button>
              </template>
            </el-table-column>
          </el-table>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted, onUnmounted } from 'vue'
import { Refresh, Warning, Download, Search, Setting, FullScreen } from '@element-plus/icons-vue'
import { ElMessage } from 'element-plus'

// 数据
const monitoringParameter = ref('cod')
const searchQuery = ref('')
const trendPeriod = ref('30')
const currentTime = ref('')
const dateRange = ref([])

// 尾水排放数据
const tailwaterPoints = reactive([
  { id: 1, location: '恒兴惠州养殖基地', owner: '恒兴集团', cod: 12.5, ammonia: 1.2, phosphorus: 0.3, ph: 7.2, status: 'normal', x: 25, y: 30 },
  { id: 2, location: '恒兴南沙养殖基地', owner: '恒兴集团', cod: 22.8, ammonia: 1.9, phosphorus: 0.45, ph: 7.0, status: 'warning', x: 50, y: 45 },
  { id: 3, location: '恒兴番禺养殖基地', owner: '恒兴集团', cod: 28.5, ammonia: 2.3, phosphorus: 0.6, ph: 6.8, status: 'danger', x: 70, y: 35 },
  { id: 4, location: '太二河源东源工厂化基地', owner: '太二集团', cod: 15.2, ammonia: 1.5, phosphorus: 0.35, ph: 7.3, status: 'normal', x: 40, y: 60 },
  { id: 5, location: '太二佛山土塘养殖基地', owner: '太二集团', cod: 25.6, ammonia: 2.1, phosphorus: 0.55, ph: 6.9, status: 'danger', x: 20, y: 50 },
  { id: 6, location: '恒兴阳江养殖基地', owner: '恒兴集团', cod: 18.3, ammonia: 1.7, phosphorus: 0.4, ph: 7.1, status: 'normal', x: 60, y: 65 }
])

// 尾水排放监测数据
const tailwaterData = reactive([
  { id: 1, location: '恒兴惠州养殖基地', owner: '恒兴集团', cod: 12.5, ammonia: 1.2, phosphorus: 0.3, ph: 7.2, lastUpdate: '2024-01-15 08:30' },
  { id: 2, location: '恒兴南沙养殖基地', owner: '恒兴集团', cod: 22.8, ammonia: 1.9, phosphorus: 0.45, ph: 7.0, lastUpdate: '2024-01-14 14:20' },
  { id: 3, location: '恒兴番禺养殖基地', owner: '恒兴集团', cod: 28.5, ammonia: 2.3, phosphorus: 0.6, ph: 6.8, lastUpdate: '2024-01-13 11:45' },
  { id: 4, location: '太二河源东源工厂化基地', owner: '太二集团', cod: 15.2, ammonia: 1.5, phosphorus: 0.35, ph: 7.3, lastUpdate: '2024-01-12 09:15' },
  { id: 5, location: '太二佛山土塘养殖基地', owner: '太二集团', cod: 25.6, ammonia: 2.1, phosphorus: 0.55, ph: 6.9, lastUpdate: '2024-01-11 16:40' },
  { id: 6, location: '恒兴阳江养殖基地', owner: '恒兴集团', cod: 18.3, ammonia: 1.7, phosphorus: 0.4, ph: 7.1, lastUpdate: '2024-01-10 10:25' }
])

// 超标记录数据
const overflowRecords = reactive([
  { id: 'OR001', location: '恒兴番禺养殖基地', parameter: 'COD', actualValue: '28.5 mg/L', limitValue: '20 mg/L', exceedRate: '42.5', recordTime: '2024-01-13 11:45' },
  { id: 'OR002', location: '恒兴番禺养殖基地', parameter: '氨氮', actualValue: '2.3 mg/L', limitValue: '2 mg/L', exceedRate: '15', recordTime: '2024-01-13 11:45' },
  { id: 'OR003', location: '恒兴番禺养殖基地', parameter: '总磷', actualValue: '0.6 mg/L', limitValue: '0.5 mg/L', exceedRate: '20', recordTime: '2024-01-13 11:45' },
  { id: 'OR004', location: '太二佛山土塘养殖基地', parameter: 'COD', actualValue: '25.6 mg/L', limitValue: '20 mg/L', exceedRate: '28', recordTime: '2024-01-11 16:40' },
  { id: 'OR005', location: '太二佛山土塘养殖基地', parameter: '氨氮', actualValue: '2.1 mg/L', limitValue: '2 mg/L', exceedRate: '5', recordTime: '2024-01-11 16:40' },
  { id: 'OR006', location: '恒兴南沙养殖基地', parameter: 'COD', actualValue: '22.8 mg/L', limitValue: '20 mg/L', exceedRate: '14', recordTime: '2024-01-14 14:20' }
])

// 计算属性
const filteredTailwaterData = computed(() => {
  if (!searchQuery.value) return tailwaterData
  return tailwaterData.filter(item =>
      item.location.toLowerCase().includes(searchQuery.value.toLowerCase()) ||
      item.owner.includes(searchQuery.value)
  )
})

// 方法
const getStatusText = (status) => {
  const statusMap = {
    'normal': '正常',
    'warning': '预警',
    'danger': '超标'
  }
  return statusMap[status] || '未知'
}

const getStatusClass = (value, limit) => {
  if (value > limit) return 'danger'
  if (value > limit * 0.8) return 'warning'
  return 'normal'
}

const getPHClass = (ph) => {
  if (ph < 6.5 || ph > 8.5) return 'danger'
  if (ph < 6.8 || ph > 8.2) return 'warning'
  return 'normal'
}

const refreshData = () => {
  ElMessage.success('尾水排放数据已刷新')
  updateTime()
}

const showAlertConfig = () => {
  ElMessage.info('预警设置功能开发中...')
}

const exportReport = () => {
  ElMessage.success('尾水排放监测报告导出成功')
}

const toggleFullscreen = () => {
  ElMessage.info('全屏模式开发中...')
}

const handlePointClick = (point) => {
  ElMessage.info(`点击了 ${point.location}，COD浓度 ${point.cod} mg/L`)
}

const handleViewDetail = (row) => {
  ElMessage.info(`查看 ${row.location} 的详细排放信息`)
}

const handleAlert = (row) => {
  ElMessage.success(`已为 ${row.location} 发送预警通知`)
}

const handleViewRecord = (record) => {
  ElMessage.info(`查看超标记录 ${record.id} 的详细信息`)
}

const handleProcess = (record) => {
  ElMessage.success(`开始处理超标记录 ${record.id}`)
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

/* 排放统计卡片特殊样式 */
.tailwater-stat {
  background: linear-gradient(135deg, rgba(0, 150, 200, 0.25), rgba(0, 100, 150, 0.35));
}

/* 布局调整 */
.tailwater-grid {
  display: grid;
  grid-template-columns: 1fr 400px;
  gap: 20px;
  margin-bottom: 20px;
}

/* 地图容器 */
.tailwater-map-container {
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

/* 模拟地图 */
.mock-map {
  position: relative;
  height: 300px;
  background: linear-gradient(135deg, rgba(0, 50, 100, 0.3), rgba(0, 30, 60, 0.5));
  border-radius: 8px;
  overflow: hidden;
}

.tailwater-point {
  position: absolute;
  width: 40px;
  height: 40px;
  border-radius: 50%;
  transform: translate(-50%, -50%);
  cursor: pointer;
  transition: all 0.3s;
  border: 2px solid transparent;
}

.tailwater-point:hover {
  transform: translate(-50%, -50%) scale(1.3);
  border-color: rgba(255, 255, 255, 0.5);
  z-index: 10;
}

.tailwater-point.normal {
  background: radial-gradient(circle, rgba(0, 255, 136, 0.6), rgba(0, 255, 136, 0.3));
  box-shadow: 0 0 15px rgba(0, 255, 136, 0.4);
}

.tailwater-point.warning {
  background: radial-gradient(circle, rgba(255, 170, 0, 0.6), rgba(255, 170, 0, 0.3));
  box-shadow: 0 0 15px rgba(255, 170, 0, 0.4);
}

.tailwater-point.danger {
  background: radial-gradient(circle, rgba(255, 77, 79, 0.6), rgba(255, 77, 79, 0.3));
  box-shadow: 0 0 15px rgba(255, 77, 79, 0.4);
}

.point-tooltip {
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

.tailwater-point:hover .point-tooltip {
  opacity: 1;
}

.tooltip-location {
  font-weight: 600;
  color: #00ffff;
  margin-bottom: 2px;
}

.tooltip-parameter {
  margin-bottom: 2px;
}

.tooltip-ammonia {
  margin-bottom: 2px;
}

.tooltip-phosphorus {
  margin-bottom: 2px;
}

.tooltip-ph {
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

.legend-dot {
  width: 16px;
  height: 16px;
  border-radius: 50%;
}

.legend-dot.normal {
  background: rgba(0, 255, 136, 0.6);
  box-shadow: 0 0 8px rgba(0, 255, 136, 0.4);
}

.legend-dot.warning {
  background: rgba(255, 170, 0, 0.6);
  box-shadow: 0 0 8px rgba(255, 170, 0, 0.4);
}

.legend-dot.danger {
  background: rgba(255, 77, 79, 0.6);
  box-shadow: 0 0 8px rgba(255, 77, 79, 0.4);
}

.legend-text {
  color: rgba(160, 208, 255, 0.8);
  font-size: 12px;
}

/* 表格相关样式 */
.location-info {
  line-height: 1.4;
}

.location-name {
  color: #e0f7ff;
  font-weight: 500;
}

.location-owner {
  color: rgba(160, 208, 255, 0.6);
  font-size: 11px;
}

.parameter-display {
  font-weight: 600;
  padding: 4px 8px;
  border-radius: 4px;
  text-align: center;
}

.parameter-display.normal {
  background: rgba(0, 255, 136, 0.15);
  color: #00ff88;
}

.parameter-display.warning {
  background: rgba(255, 170, 0, 0.15);
  color: #ffaa00;
}

.parameter-display.danger {
  background: rgba(255, 77, 79, 0.15);
  color: #ff4d4f;
}

.update-time {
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

.summary-value.warning {
  color: #ffaa00;
}

.summary-value.danger {
  color: #ff4d4f;
}

.summary-value.normal {
  color: #00ff88;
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

.legend-dot.current {
  background: #00a8e8;
  box-shadow: 0 0 8px #00a8e8;
}

.legend-dot.limit {
  background: #ffaa00;
  box-shadow: 0 0 8px #ffaa00;
}

/* 超标记录表格 */
.overflow-table {
  margin-top: 10px;
}

.actual-value {
  font-weight: 600;
  text-align: center;
}

.actual-value.danger {
  color: #ff4d4f;
}

.limit-value {
  color: #a0d0ff;
  text-align: center;
}

.exceed-rate {
  font-weight: 600;
  text-align: center;
}

.exceed-rate.danger {
  color: #ff4d4f;
}

@media (max-width: 1200px) {
  .tailwater-grid {
    grid-template-columns: 1fr;
  }

  .summary-cards {
    grid-template-columns: repeat(2, 1fr);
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
