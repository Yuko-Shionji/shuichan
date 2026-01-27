<!-- src/views/precision-breeding/EnvironmentMonitor.vue -->
<template>
  <div class="page-container">
    <!-- 页面标题 -->
    <div class="page-header">
      <div class="header-content">
        <h1 class="page-title">养殖环境监测</h1>
        <p class="page-subtitle">实时监测养殖环境参数，保障养殖安全与高效</p>
      </div>
      <div class="header-actions">
        <el-button type="primary" :icon="Refresh" @click="refreshData">实时刷新</el-button>
        <el-button type="success" :icon="TrendCharts" @click="toggleCharts">图表视图</el-button>
        <el-button type="warning" :icon="Bell" @click="showAlerts">预警中心</el-button>
        <el-button type="info" :icon="Download" @click="exportData">导出数据</el-button>
      </div>
    </div>

    <!-- 环境参数统计 -->
    <div class="stats-grid">
      <div class="stat-item env-stat" :class="getParameterStatus('temperature')">
        <div class="stat-icon">🌡️</div>
        <div class="stat-value">{{ parameters.temperature }}°C</div>
        <div class="stat-label">水温</div>
        <div class="stat-range">标准: 22-28°C</div>
        <div class="stat-trend" :class="getTrendClass('temperature')">
          {{ trends.temperature > 0 ? '+' : '' }}{{ trends.temperature }}°C
        </div>
      </div>

      <div class="stat-item env-stat" :class="getParameterStatus('oxygen')">
        <div class="stat-icon">💨</div>
        <div class="stat-value">{{ parameters.oxygen }} mg/L</div>
        <div class="stat-label">溶解氧</div>
        <div class="stat-range">标准: >5.0 mg/L</div>
        <div class="stat-trend" :class="getTrendClass('oxygen')">
          {{ trends.oxygen > 0 ? '+' : '' }}{{ trends.oxygen }}
        </div>
      </div>

      <div class="stat-item env-stat" :class="getParameterStatus('ph')">
        <div class="stat-icon">🧪</div>
        <div class="stat-value">{{ parameters.ph }}</div>
        <div class="stat-label">pH值</div>
        <div class="stat-range">标准: 7.5-8.5</div>
        <div class="stat-trend" :class="getTrendClass('ph')">
          {{ trends.ph > 0 ? '+' : '' }}{{ trends.ph }}
        </div>
      </div>

      <div class="stat-item env-stat" :class="getParameterStatus('salinity')">
        <div class="stat-icon">🧂</div>
        <div class="stat-value">{{ parameters.salinity }}‰</div>
        <div class="stat-label">盐度</div>
        <div class="stat-range">标准: 25-32‰</div>
        <div class="stat-trend" :class="getTrendClass('salinity')">
          {{ trends.salinity > 0 ? '+' : '' }}{{ trends.salinity }}‰
        </div>
      </div>
    </div>

    <!-- 监测点选择 -->
    <div class="monitor-selector">
      <div class="selector-title">监测点位</div>
      <div class="selector-buttons">
        <el-button v-for="point in monitorPoints"
                   :key="point.id"
                   :type="activePoint === point.id ? 'primary' : 'default'"
                   size="small"
                   @click="selectMonitorPoint(point)">
          {{ point.name }}
        </el-button>
      </div>
    </div>

    <!-- 主要内容区域 -->
    <div class="content-grid env-grid">
      <!-- 实时仪表盘 -->
      <div class="left-column">
        <div class="tech-card">
          <div class="card-header">
            <h3>环境参数实时仪表盘</h3>
            <div class="card-actions">
              <div class="auto-refresh">
                <el-switch v-model="autoRefresh" active-text="自动刷新" />
                <span class="refresh-status">{{ autoRefresh ? '开启' : '关闭' }}</span>
              </div>
            </div>
          </div>
          <div class="card-body">
            <div class="dashboard-container">
              <!-- 水温仪表 -->
              <div class="gauge-card">
                <div class="gauge-header">
                  <div class="gauge-title">水温监测</div>
                  <div class="gauge-status" :class="getParameterStatus('temperature')">
                    {{ getParameterStatusText('temperature') }}
                  </div>
                </div>
                <div class="gauge-wrapper">
                  <div class="gauge-circle" :style="getGaugeStyle('temperature')">
                    <div class="gauge-value">{{ parameters.temperature }}°C</div>
                    <div class="gauge-label">当前温度</div>
                  </div>
                  <div class="gauge-info">
                    <div class="info-item">
                      <span class="info-label">最低:</span>
                      <span class="info-value">22°C</span>
                    </div>
                    <div class="info-item">
                      <span class="info-label">最高:</span>
                      <span class="info-value">28°C</span>
                    </div>
                    <div class="info-item">
                      <span class="info-label">变化:</span>
                      <span class="info-value" :class="getTrendClass('temperature')">
                        {{ trends.temperature > 0 ? '+' : '' }}{{ trends.temperature }}°C/小时
                      </span>
                    </div>
                  </div>
                </div>
              </div>

              <!-- 溶解氧仪表 -->
              <div class="gauge-card">
                <div class="gauge-header">
                  <div class="gauge-title">溶解氧监测</div>
                  <div class="gauge-status" :class="getParameterStatus('oxygen')">
                    {{ getParameterStatusText('oxygen') }}
                  </div>
                </div>
                <div class="gauge-wrapper">
                  <div class="gauge-circle" :style="getGaugeStyle('oxygen')">
                    <div class="gauge-value">{{ parameters.oxygen }} mg/L</div>
                    <div class="gauge-label">溶解氧含量</div>
                  </div>
                  <div class="gauge-info">
                    <div class="info-item">
                      <span class="info-label">临界:</span>
                      <span class="info-value">5.0 mg/L</span>
                    </div>
                    <div class="info-item">
                      <span class="info-label">最佳:</span>
                      <span class="info-value">6.0-8.0 mg/L</span>
                    </div>
                    <div class="info-item">
                      <span class="info-label">变化:</span>
                      <span class="info-value" :class="getTrendClass('oxygen')">
                        {{ trends.oxygen > 0 ? '+' : '' }}{{ trends.oxygen }}/小时
                      </span>
                    </div>
                  </div>
                </div>
              </div>

              <!-- pH值仪表 -->
              <div class="gauge-card">
                <div class="gauge-header">
                  <div class="gauge-title">pH值监测</div>
                  <div class="gauge-status" :class="getParameterStatus('ph')">
                    {{ getParameterStatusText('ph') }}
                  </div>
                </div>
                <div class="gauge-wrapper">
                  <div class="gauge-circle" :style="getGaugeStyle('ph')">
                    <div class="gauge-value">{{ parameters.ph }}</div>
                    <div class="gauge-label">酸碱度</div>
                  </div>
                  <div class="gauge-info">
                    <div class="info-item">
                      <span class="info-label">范围:</span>
                      <span class="info-value">7.5-8.5</span>
                    </div>
                    <div class="info-item">
                      <span class="info-label">中性:</span>
                      <span class="info-value">7.0</span>
                    </div>
                    <div class="info-item">
                      <span class="info-label">变化:</span>
                      <span class="info-value" :class="getTrendClass('ph')">
                        {{ trends.ph > 0 ? '+' : '' }}{{ trends.ph }}/小时
                      </span>
                    </div>
                  </div>
                </div>
              </div>

              <!-- 盐度仪表 -->
              <div class="gauge-card">
                <div class="gauge-header">
                  <div class="gauge-title">盐度监测</div>
                  <div class="gauge-status" :class="getParameterStatus('salinity')">
                    {{ getParameterStatusText('salinity') }}
                  </div>
                </div>
                <div class="gauge-wrapper">
                  <div class="gauge-circle" :style="getGaugeStyle('salinity')">
                    <div class="gauge-value">{{ parameters.salinity }}‰</div>
                    <div class="gauge-label">海水盐度</div>
                  </div>
                  <div class="gauge-info">
                    <div class="info-item">
                      <span class="info-label">范围:</span>
                      <span class="info-value">25-32‰</span>
                    </div>
                    <div class="info-item">
                      <span class="info-label">海水:</span>
                      <span class="info-value">35‰</span>
                    </div>
                    <div class="info-item">
                      <span class="info-label">变化:</span>
                      <span class="info-value" :class="getTrendClass('salinity')">
                        {{ trends.salinity > 0 ? '+' : '' }}{{ trends.salinity }}‰/小时
                      </span>
                    </div>
                  </div>
                </div>
              </div>
            </div>
          </div>
        </div>
      </div>

      <!-- 历史数据和预警 -->
      <div class="right-column">
        <!-- 历史趋势图表 -->
        <div class="tech-card">
          <div class="card-header">
            <h3>环境参数历史趋势</h3>
            <div class="card-actions">
              <el-select v-model="historyPeriod" size="small" style="width: 120px;">
                <el-option label="24小时" value="24" />
                <el-option label="7天" value="168" />
                <el-option label="30天" value="720" />
              </el-select>
            </div>
          </div>
          <div class="card-body">
            <div class="trend-chart-container">
              <div class="chart-header">
                <div class="chart-title">多参数趋势图</div>
                <div class="chart-time">最近更新: {{ lastUpdateTime }}</div>
              </div>

              <!-- 模拟趋势图 -->
              <div class="trend-graph">
                <div class="graph-lines">
                  <div class="line-container" v-for="param in parameterList" :key="param.key">
                    <div class="line-label">{{ param.name }}</div>
                    <div class="line-track">
                      <div class="line-value" :style="getLineStyle(param.key)" :class="getParameterClass(param.key)"></div>
                    </div>
                  </div>
                </div>

                <div class="graph-legend">
                  <div class="legend-item" v-for="param in parameterList" :key="param.key">
                    <span class="legend-dot" :class="getParameterClass(param.key)"></span>
                    <span class="legend-text">{{ param.name }}</span>
                  </div>
                </div>
              </div>
            </div>
          </div>
        </div>

        <!-- 实时预警列表 -->
        <div class="tech-card">
          <div class="card-header">
            <h3>环境预警信息</h3>
            <div class="card-actions">
              <el-badge :value="alerts.length" :max="99" type="danger" />
            </div>
          </div>
          <div class="card-body">
            <div class="alert-list">
              <div v-for="alert in alerts" :key="alert.id" class="alert-item" :class="alert.level">
                <div class="alert-icon">{{ alert.icon }}</div>
                <div class="alert-content">
                  <div class="alert-title">{{ alert.title }}</div>
                  <div class="alert-desc">{{ alert.description }}</div>
                  <div class="alert-time">{{ alert.time }}</div>
                </div>
                <div class="alert-actions">
                  <el-button size="small" @click="handleAlert(alert)">处理</el-button>
                </div>
              </div>

              <div v-if="alerts.length === 0" class="no-alerts">
                <div class="no-alert-icon">✅</div>
                <div class="no-alert-text">当前无环境预警信息</div>
                <div class="no-alert-subtext">所有参数均在正常范围内</div>
              </div>
            </div>
          </div>
        </div>

        <!-- 数据记录表 -->
        <div class="tech-card">
          <div class="card-header">
            <h3>最近监测记录</h3>
            <div class="card-actions">
              <el-input v-model="recordSearch" placeholder="搜索记录..." size="small" style="width: 180px;" clearable>
                <template #prefix>
                  <el-icon><Search /></el-icon>
                </template>
              </el-input>
            </div>
          </div>
          <div class="card-body">
            <div class="record-table">
              <el-table :data="filteredRecords" class="data-table" style="width: 100%" stripe>
                <el-table-column prop="time" label="时间" width="120" />
                <el-table-column prop="location" label="监测点" width="100" />
                <el-table-column prop="temperature" label="水温(°C)" width="90">
                  <template #default="scope">
                    <div class="param-value" :class="getValueClass('temperature', scope.row.temperature)">
                      {{ scope.row.temperature }}
                    </div>
                  </template>
                </el-table-column>
                <el-table-column prop="oxygen" label="溶解氧(mg/L)" width="110">
                  <template #default="scope">
                    <div class="param-value" :class="getValueClass('oxygen', scope.row.oxygen)">
                      {{ scope.row.oxygen }}
                    </div>
                  </template>
                </el-table-column>
                <el-table-column prop="ph" label="pH值" width="80">
                  <template #default="scope">
                    <div class="param-value" :class="getValueClass('ph', scope.row.ph)">
                      {{ scope.row.ph }}
                    </div>
                  </template>
                </el-table-column>
                <el-table-column prop="salinity" label="盐度(‰)" width="90">
                  <template #default="scope">
                    <div class="param-value" :class="getValueClass('salinity', scope.row.salinity)">
                      {{ scope.row.salinity }}
                    </div>
                  </template>
                </el-table-column>
                <el-table-column label="状态" width="80">
                  <template #default="scope">
                    <el-tag :type="getRecordStatus(scope.row)" size="small">
                      {{ getRecordStatusText(scope.row) }}
                    </el-tag>
                  </template>
                </el-table-column>
              </el-table>
            </div>
          </div>
        </div>
      </div>
    </div>

    <!-- 控制面板 -->
    <div class="control-panel env-controls">
      <div class="panel-title">环境监测控制</div>
      <div class="panel-controls">
        <div class="control-group">
          <div class="control-label">监测频率</div>
          <el-select v-model="monitorFrequency" size="small" style="width: 140px;">
            <el-option label="高频(10秒)" value="10" />
            <el-option label="标准(30秒)" value="30" />
            <el-option label="常规(1分钟)" value="60" />
            <el-option label="节能(5分钟)" value="300" />
          </el-select>
        </div>

        <div class="control-group">
          <div class="control-label">预警阈值</div>
          <div class="threshold-controls">
            <div class="threshold-item">
              <span class="threshold-label">水温:</span>
              <el-slider v-model="thresholds.temperature" :min="20" :max="30" :step="0.5" show-input />
            </div>
            <div class="threshold-item">
              <span class="threshold-label">溶解氧:</span>
              <el-slider v-model="thresholds.oxygen" :min="3" :max="10" :step="0.1" show-input />
            </div>
          </div>
        </div>

        <div class="control-group">
          <div class="control-label">数据存储</div>
          <el-radio-group v-model="dataStorage" size="small">
            <el-radio-button label="实时">实时存储</el-radio-button>
            <el-radio-button label="压缩">压缩存储</el-radio-button>
            <el-radio-button label="周期">周期存储</el-radio-button>
          </el-radio-group>
        </div>

        <el-button type="primary" :icon="Setting" @click="saveSettings">保存设置</el-button>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted, onUnmounted } from 'vue'
import { Refresh, TrendCharts, Bell, Download, Search, Setting } from '@element-plus/icons-vue'
import { ElMessage } from 'element-plus'

// 数据
const activePoint = ref(1)
const autoRefresh = ref(true)
const historyPeriod = ref('24')
const recordSearch = ref('')
const monitorFrequency = ref('30')
const dataStorage = ref('实时')
const lastUpdateTime = ref('')

// 环境参数
const parameters = reactive({
  temperature: 24.5,
  oxygen: 6.8,
  ph: 7.8,
  salinity: 28
})

// 趋势数据
const trends = reactive({
  temperature: 0.2,
  oxygen: -0.1,
  ph: 0.05,
  salinity: 0.3
})

// 阈值设置
const thresholds = reactive({
  temperature: 28,
  oxygen: 5.0
})

// 监测点
const monitorPoints = reactive([
<<<<<<< HEAD
  { id: 1, name: '恒兴惠州网箱A', location: '114.3°E, 22.8°N' },
  { id: 2, name: '恒兴南沙网箱B', location: '113.5°E, 22.6°N' },
  { id: 3, name: '太二河源池塘C', location: '114.1°E, 23.1°N' },
  { id: 4, name: '太二佛山池塘D', location: '113.8°E, 23.0°N' }
=======
  { id: 1, name: '霞浦三号网箱', location: '119.3°E, 26.8°N' },
  { id: 2, name: '蕉城五号池塘', location: '119.5°E, 26.6°N' },
  { id: 3, name: '福鼎一号海域', location: '120.1°E, 27.1°N' },
  { id: 4, name: '福安三号网箱', location: '119.8°E, 27.0°N' }
>>>>>>> 14f98122adc0e36a1614231645ab1e38410aaff0
])

// 预警信息
const alerts = reactive([
<<<<<<< HEAD
  { id: 1, icon: '🌡️', title: '水温偏高预警', description: '恒兴南沙网箱B水温达到28.5°C', time: '10分钟前', level: 'warning' },
  { id: 2, icon: '💨', title: '溶解氧偏低', description: '太二河源池塘C溶解氧降至4.8mg/L', time: '25分钟前', level: 'danger' },
  { id: 3, icon: '🧪', title: 'pH值异常', description: '太二佛山池塘DpH值8.6', time: '1小时前', level: 'warning' }
=======
  { id: 1, icon: '🌡️', title: '水温偏高预警', description: '霞浦三号网箱水温达到28.5°C', time: '10分钟前', level: 'warning' },
  { id: 2, icon: '💨', title: '溶解氧偏低', description: '蕉城五号池塘溶解氧降至4.8mg/L', time: '25分钟前', level: 'danger' },
  { id: 3, icon: '🧪', title: 'pH值异常', description: '福鼎一号海域pH值8.6', time: '1小时前', level: 'warning' }
>>>>>>> 14f98122adc0e36a1614231645ab1e38410aaff0
])

// 监测记录
const records = reactive([
<<<<<<< HEAD
  { time: '14:30', location: '恒兴惠州', temperature: 24.5, oxygen: 6.8, ph: 7.8, salinity: 28 },
  { time: '14:15', location: '恒兴南沙', temperature: 25.2, oxygen: 5.8, ph: 7.6, salinity: 29 },
  { time: '14:00', location: '太二河源', temperature: 23.8, oxygen: 7.2, ph: 8.0, salinity: 27 },
  { time: '13:45', location: '恒兴惠州', temperature: 24.3, oxygen: 6.9, ph: 7.9, salinity: 28 },
  { time: '13:30', location: '太二佛山', temperature: 25.0, oxygen: 5.9, ph: 7.7, salinity: 29 },
  { time: '13:15', location: '太二河源', temperature: 23.6, oxygen: 7.3, ph: 8.1, salinity: 27 }
=======
  { time: '14:30', location: '霞浦三号', temperature: 24.5, oxygen: 6.8, ph: 7.8, salinity: 28 },
  { time: '14:15', location: '蕉城五号', temperature: 25.2, oxygen: 5.8, ph: 7.6, salinity: 29 },
  { time: '14:00', location: '福鼎一号', temperature: 23.8, oxygen: 7.2, ph: 8.0, salinity: 27 },
  { time: '13:45', location: '霞浦三号', temperature: 24.3, oxygen: 6.9, ph: 7.9, salinity: 28 },
  { time: '13:30', location: '蕉城五号', temperature: 25.0, oxygen: 5.9, ph: 7.7, salinity: 29 },
  { time: '13:15', location: '福鼎一号', temperature: 23.6, oxygen: 7.3, ph: 8.1, salinity: 27 }
>>>>>>> 14f98122adc0e36a1614231645ab1e38410aaff0
])

// 参数列表
const parameterList = reactive([
  { key: 'temperature', name: '水温', unit: '°C', min: 22, max: 28 },
  { key: 'oxygen', name: '溶解氧', unit: 'mg/L', min: 5, max: 8 },
  { key: 'ph', name: 'pH值', unit: '', min: 7.5, max: 8.5 },
  { key: 'salinity', name: '盐度', unit: '‰', min: 25, max: 32 }
])

// 计算属性
const filteredRecords = computed(() => {
  if (!recordSearch.value) return records
  return records.filter(record =>
      record.location.toLowerCase().includes(recordSearch.value.toLowerCase())
  )
})

// 方法
const getParameterStatus = (key) => {
  const value = parameters[key]
  const param = parameterList.find(p => p.key === key)

  if (!param) return 'normal'

  if (key === 'temperature') {
    if (value > 28) return 'danger'
    if (value > 26) return 'warning'
  } else if (key === 'oxygen') {
    if (value < 5.0) return 'danger'
    if (value < 5.5) return 'warning'
  } else if (key === 'ph') {
    if (value < 7.5 || value > 8.5) return 'warning'
  } else if (key === 'salinity') {
    if (value < 25 || value > 32) return 'warning'
  }

  return 'normal'
}

const getParameterStatusText = (key) => {
  const status = getParameterStatus(key)
  const statusMap = {
    normal: '正常',
    warning: '预警',
    danger: '危险'
  }
  return statusMap[status] || '正常'
}

const getParameterClass = (key) => {
  return getParameterStatus(key)
}

const getTrendClass = (key) => {
  const trend = trends[key]
  if (key === 'temperature') {
    return trend > 0.3 ? 'danger' : trend > 0.1 ? 'warning' : 'normal'
  } else if (key === 'oxygen') {
    return trend < -0.2 ? 'danger' : trend < -0.1 ? 'warning' : 'normal'
  }
  return 'normal'
}

const getGaugeStyle = (key) => {
  const value = parameters[key]
  const param = parameterList.find(p => p.key === key)
  if (!param) return {}

  const percentage = Math.max(0, Math.min(100, ((value - param.min) / (param.max - param.min)) * 100))
  const color = getParameterStatus(key) === 'danger' ? '#ff4d4f' :
      getParameterStatus(key) === 'warning' ? '#ffaa00' : '#00ff88'

  return {
    background: `conic-gradient(${color} ${percentage}%, rgba(0, 150, 255, 0.2) ${percentage}%)`
  }
}

const getLineStyle = (key) => {
  const value = parameters[key]
  const param = parameterList.find(p => p.key === key)
  if (!param) return { width: '50%' }

  const percentage = Math.max(0, Math.min(100, ((value - param.min) / (param.max - param.min)) * 100))
  return { width: `${percentage}%` }
}

const getValueClass = (key, value) => {
  const param = parameterList.find(p => p.key === key)
  if (!param) return 'normal'

  if (key === 'temperature') {
    if (value > 28) return 'danger'
    if (value > 26) return 'warning'
  } else if (key === 'oxygen') {
    if (value < 5.0) return 'danger'
    if (value < 5.5) return 'warning'
  } else if (key === 'ph') {
    if (value < 7.5 || value > 8.5) return 'warning'
  } else if (key === 'salinity') {
    if (value < 25 || value > 32) return 'warning'
  }

  return 'normal'
}

const getRecordStatus = (record) => {
  const hasWarning = parameterList.some(param => {
    const value = record[param.key]
    const status = getValueClass(param.key, value)
    return status !== 'normal'
  })
  return hasWarning ? 'warning' : 'success'
}

const getRecordStatusText = (record) => {
  return getRecordStatus(record) === 'success' ? '正常' : '异常'
}

// 事件处理
const refreshData = () => {
  // 模拟数据更新
  parameters.temperature = 24.5 + Math.random() * 0.5 - 0.25
  parameters.oxygen = 6.8 + Math.random() * 0.3 - 0.15
  parameters.ph = 7.8 + Math.random() * 0.1 - 0.05
  parameters.salinity = 28 + Math.random() * 1 - 0.5

  updateTime()
  ElMessage.success('环境数据已刷新')
}

const toggleCharts = () => {
  ElMessage.info('图表视图切换功能开发中...')
}

const showAlerts = () => {
  ElMessage.info('预警中心页面开发中...')
}

const exportData = () => {
  ElMessage.success('环境监测数据导出成功')
}

const selectMonitorPoint = (point) => {
  activePoint.value = point.id
  ElMessage.info(`切换到监测点: ${point.name}`)
}

const handleAlert = (alert) => {
  ElMessage.success(`已处理预警: ${alert.title}`)
}

const saveSettings = () => {
  ElMessage.success('环境监测设置已保存')
}

const updateTime = () => {
  const now = new Date()
  lastUpdateTime.value = now.toLocaleString('zh-CN', {
    hour: '2-digit',
    minute: '2-digit',
    second: '2-digit'
  })
}

// 自动刷新
let refreshTimer
onMounted(() => {
  updateTime()

  if (autoRefresh.value) {
    refreshTimer = setInterval(() => {
      refreshData()
    }, 30000) // 30秒刷新一次
  }
})

onUnmounted(() => {
  if (refreshTimer) clearInterval(refreshTimer)
})
</script>

<style scoped>
@import '@/styles/page-styles.scss';

<<<<<<< HEAD
/* 示范点信息 */
.demo-site-info {
  display: flex;
  gap: 8px;
  margin-top: 8px;
}

=======
>>>>>>> 14f98122adc0e36a1614231645ab1e38410aaff0
/* 环境统计卡片 */
.env-stat {
  background: linear-gradient(135deg, rgba(0, 100, 200, 0.25), rgba(0, 50, 150, 0.35));
  position: relative;
  overflow: hidden;
}

.env-stat.normal {
  border-left: 4px solid #00ff88;
}

.env-stat.warning {
  border-left: 4px solid #ffaa00;
}

.env-stat.danger {
  border-left: 4px solid #ff4d4f;
}

.stat-range {
  color: rgba(160, 208, 255, 0.6);
  font-size: 12px;
  margin-top: 4px;
}

.stat-trend {
  position: absolute;
  top: 15px;
  right: 15px;
  font-size: 12px;
  font-weight: 600;
  padding: 2px 6px;
  border-radius: 3px;
}

.stat-trend.normal {
  background: rgba(0, 255, 136, 0.2);
  color: #00ff88;
}

.stat-trend.warning {
  background: rgba(255, 170, 0, 0.2);
  color: #ffaa00;
}

.stat-trend.danger {
  background: rgba(255, 77, 79, 0.2);
  color: #ff4d4f;
}

/* 监测点选择器 */
.monitor-selector {
  background: rgba(0, 40, 80, 0.4);
  border: 1px solid rgba(0, 150, 255, 0.2);
  border-radius: 12px;
  padding: 20px;
  margin-bottom: 20px;
}

.selector-title {
  color: #00ffff;
  font-size: 16px;
  font-weight: 600;
  margin-bottom: 15px;
}

.selector-buttons {
  display: flex;
  flex-wrap: wrap;
  gap: 10px;
}

/* 布局调整 */
.env-grid {
  display: grid;
  grid-template-columns: 2fr 1fr;
  gap: 20px;
  margin-bottom: 20px;
}

/* 仪表盘样式 */
.dashboard-container {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 20px;
}

.gauge-card {
  background: rgba(0, 30, 60, 0.4);
  border: 1px solid rgba(0, 150, 255, 0.2);
  border-radius: 12px;
  padding: 20px;
  transition: all 0.3s;
}

.gauge-card:hover {
  transform: translateY(-2px);
  border-color: rgba(0, 200, 255, 0.4);
  box-shadow: 0 8px 25px rgba(0, 0, 0, 0.15);
}

.gauge-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
}

.gauge-title {
  color: #e0f7ff;
  font-size: 16px;
  font-weight: 600;
}

.gauge-status {
  font-size: 12px;
  padding: 4px 8px;
  border-radius: 4px;
  font-weight: 600;
}

.gauge-status.normal {
  background: rgba(0, 255, 136, 0.2);
  color: #00ff88;
}

.gauge-status.warning {
  background: rgba(255, 170, 0, 0.2);
  color: #ffaa00;
}

.gauge-status.danger {
  background: rgba(255, 77, 79, 0.2);
  color: #ff4d4f;
}

.gauge-wrapper {
  display: flex;
  align-items: center;
  gap: 20px;
}

.gauge-circle {
  width: 120px;
  height: 120px;
  border-radius: 50%;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  position: relative;
}

.gauge-circle::before {
  content: '';
  position: absolute;
  top: 8px;
  left: 8px;
  right: 8px;
  bottom: 8px;
  background: #0a1e3a;
  border-radius: 50%;
  z-index: 1;
}

.gauge-value {
  color: #00ffff;
  font-size: 24px;
  font-weight: 700;
  z-index: 2;
}

.gauge-label {
  color: rgba(160, 208, 255, 0.8);
  font-size: 12px;
  margin-top: 5px;
  z-index: 2;
}

.gauge-info {
  flex: 1;
}

.info-item {
  display: flex;
  justify-content: space-between;
  margin-bottom: 8px;
}

.info-label {
  color: rgba(160, 208, 255, 0.6);
  font-size: 12px;
}

.info-value {
  color: #a0d0ff;
  font-size: 12px;
  font-weight: 600;
}

.info-value.normal {
  color: #00ff88;
}

.info-value.warning {
  color: #ffaa00;
}

.info-value.danger {
  color: #ff4d4f;
}

/* 趋势图表容器 */
.trend-chart-container {
  background: linear-gradient(135deg, rgba(0, 50, 100, 0.3), rgba(0, 30, 60, 0.5));
  border-radius: 8px;
  padding: 20px;
}

.chart-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
}

.chart-title {
  color: #e0f7ff;
  font-size: 16px;
  font-weight: 600;
}

.chart-time {
  color: rgba(160, 208, 255, 0.7);
  font-size: 12px;
  background: rgba(0, 40, 80, 0.5);
  padding: 4px 8px;
  border-radius: 4px;
}

/* 趋势图 */
.trend-graph {
  height: 200px;
}

.graph-lines {
  height: 140px;
  display: flex;
  flex-direction: column;
  gap: 15px;
}

.line-container {
  display: flex;
  align-items: center;
  gap: 15px;
}

.line-label {
  color: #a0d0ff;
  font-size: 12px;
  width: 80px;
}

.line-track {
  flex: 1;
  height: 6px;
  background: rgba(0, 150, 255, 0.2);
  border-radius: 3px;
  position: relative;
  overflow: hidden;
}

.line-value {
  height: 100%;
  border-radius: 3px;
  transition: width 0.5s ease;
}

.line-value.normal {
  background: linear-gradient(90deg, #00ff88, #00ffff);
  box-shadow: 0 0 8px rgba(0, 255, 136, 0.5);
}

.line-value.warning {
  background: linear-gradient(90deg, #ffaa00, #ffcc00);
  box-shadow: 0 0 8px rgba(255, 170, 0, 0.5);
}

.line-value.danger {
  background: linear-gradient(90deg, #ff4d4f, #ff8080);
  box-shadow: 0 0 8px rgba(255, 77, 79, 0.5);
}

.graph-legend {
  display: flex;
  justify-content: center;
  gap: 20px;
  margin-top: 20px;
}

.legend-item {
  display: flex;
  align-items: center;
  gap: 8px;
}

.legend-dot {
  width: 10px;
  height: 10px;
  border-radius: 50%;
}

.legend-dot.normal {
  background: #00ff88;
  box-shadow: 0 0 6px #00ff88;
}

.legend-dot.warning {
  background: #ffaa00;
  box-shadow: 0 0 6px #ffaa00;
}

.legend-dot.danger {
  background: #ff4d4f;
  box-shadow: 0 0 6px #ff4d4f;
}

.legend-text {
  color: rgba(160, 208, 255, 0.8);
  font-size: 12px;
}

/* 预警列表 */
.alert-list {
  max-height: 300px;
  overflow-y: auto;
}

.alert-item {
  display: flex;
  align-items: center;
  gap: 15px;
  padding: 15px;
  border-bottom: 1px solid rgba(0, 150, 255, 0.1);
  transition: all 0.3s;
}

.alert-item:hover {
  background: rgba(0, 168, 232, 0.1);
}

.alert-item.warning {
  border-left: 3px solid #ffaa00;
}

.alert-item.danger {
  border-left: 3px solid #ff4d4f;
}

.alert-icon {
  font-size: 24px;
  width: 40px;
  height: 40px;
  display: flex;
  align-items: center;
  justify-content: center;
  background: rgba(0, 100, 200, 0.2);
  border-radius: 8px;
}

.alert-content {
  flex: 1;
}

.alert-title {
  color: #e0f7ff;
  font-size: 14px;
  font-weight: 600;
  margin-bottom: 4px;
}

.alert-desc {
  color: rgba(160, 208, 255, 0.8);
  font-size: 12px;
  margin-bottom: 4px;
}

.alert-time {
  color: rgba(160, 208, 255, 0.6);
  font-size: 11px;
}

.no-alerts {
  text-align: center;
  padding: 40px 20px;
}

.no-alert-icon {
  font-size: 48px;
  margin-bottom: 15px;
}

.no-alert-text {
  color: #00ff88;
  font-size: 16px;
  font-weight: 600;
  margin-bottom: 8px;
}

.no-alert-subtext {
  color: rgba(160, 208, 255, 0.7);
  font-size: 14px;
}

/* 参数值样式 */
.param-value {
  font-weight: 600;
  padding: 2px 6px;
  border-radius: 3px;
  text-align: center;
}

.param-value.normal {
  color: #00ff88;
}

.param-value.warning {
  color: #ffaa00;
  background: rgba(255, 170, 0, 0.1);
}

.param-value.danger {
  color: #ff4d4f;
  background: rgba(255, 77, 79, 0.1);
}

/* 环境控制面板 */
.env-controls .panel-controls {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(250px, 1fr));
  gap: 20px;
}

.threshold-controls {
  display: flex;
  flex-direction: column;
  gap: 15px;
}

.threshold-item {
  display: flex;
  align-items: center;
  gap: 10px;
}

.threshold-label {
  color: #a0d0ff;
  font-size: 14px;
  width: 80px;
}

:deep(.el-slider) {
  flex: 1;
}

/* 响应式调整 */
@media (max-width: 1200px) {
  .env-grid {
    grid-template-columns: 1fr;
  }

  .dashboard-container {
    grid-template-columns: 1fr;
  }
}

@media (max-width: 768px) {
  .dashboard-container {
    grid-template-columns: 1fr;
  }

  .gauge-wrapper {
    flex-direction: column;
    text-align: center;
  }

  .gauge-info {
    width: 100%;
  }

  .env-controls .panel-controls {
    grid-template-columns: 1fr;
  }
}
</style>