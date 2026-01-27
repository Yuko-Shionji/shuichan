<!-- src/views/marine-supervision/TailwaterMonitor.vue -->
<template>
  <div class="page-container">
    <!-- 页面标题 -->
    <div class="page-header">
      <div class="header-content">
        <h1 class="page-title">尾水排放监测</h1>
        <p class="page-subtitle">实时监控养殖尾水排放，预警超标排放，保护海洋生态环境</p>
      </div>
      <div class="header-actions">
        <el-button type="primary" :icon="Plus" @click="addMonitor">新增监测点</el-button>
        <el-button type="success" :icon="Download" @click="exportReport">导出报告</el-button>
        <el-button type="warning" :icon="Setting" @click="showSettings">监测设置</el-button>
        <el-button type="info" :icon="Refresh" @click="refreshData">刷新</el-button>
      </div>
    </div>

    <!-- 水质统计概览 -->
    <div class="stats-grid">
      <div class="stat-item water-stat">
        <div class="stat-icon">🌊</div>
<<<<<<< HEAD
        <div class="stat-value">98%</div>
        <div class="stat-label">恒兴示范点水质合格率</div>
        <div class="stat-trend positive">+1.5%</div>
      </div>
      <div class="stat-item water-stat">
        <div class="stat-icon">🌊</div>
        <div class="stat-value">95%</div>
        <div class="stat-label">太二示范点水质合格率</div>
        <div class="stat-trend positive">+0.8%</div>
      </div>
      <div class="stat-item water-stat">
        <div class="stat-icon">⚠️</div>
        <div class="stat-value">2</div>
=======
        <div class="stat-value">96%</div>
        <div class="stat-label">水质合格率</div>
        <div class="stat-trend positive">+2.3%</div>
      </div>
      <div class="stat-item water-stat">
        <div class="stat-icon">⚠️</div>
        <div class="stat-value">3</div>
>>>>>>> 14f98122adc0e36a1614231645ab1e38410aaff0
        <div class="stat-label">超标排放点</div>
        <div class="stat-trend negative">+1</div>
      </div>
      <div class="stat-item water-stat">
        <div class="stat-icon">📍</div>
<<<<<<< HEAD
        <div class="stat-value">16</div>
        <div class="stat-label">监测点位</div>
        <div class="stat-trend positive">+3</div>
=======
        <div class="stat-value">28</div>
        <div class="stat-label">监测点位</div>
        <div class="stat-trend positive">+4</div>
      </div>
      <div class="stat-item water-stat">
        <div class="stat-icon">📊</div>
        <div class="stat-value">24/7</div>
        <div class="stat-label">实时监控</div>
        <div class="stat-trend neutral">稳定</div>
>>>>>>> 14f98122adc0e36a1614231645ab1e38410aaff0
      </div>
    </div>

    <!-- 主要内容区域 -->
    <div class="content-grid water-grid">
      <!-- 左侧：监测点地图 -->
      <div class="left-column">
        <div class="tech-card">
          <div class="card-header">
            <h3>监测点分布图</h3>
            <div class="card-actions">
              <el-select v-model="mapType" size="small" style="width: 140px;">
                <el-option label="水质等级" value="quality" />
                <el-option label="COD浓度" value="cod" />
                <el-option label="氨氮浓度" value="nh3n" />
                <el-option label="总磷浓度" value="tp" />
              </el-select>
            </div>
          </div>
          <div class="card-body">
            <div class="water-map-container">
              <div class="map-header">
<<<<<<< HEAD
                <div class="map-title">尾水监测点分布</div>
=======
                <div class="map-title">宁德市尾水监测点分布</div>
>>>>>>> 14f98122adc0e36a1614231645ab1e38410aaff0
                <div class="map-time">更新时间: {{ currentTime }}</div>
              </div>

              <!-- 模拟监测点地图 -->
              <div class="monitor-map">
                <div v-for="point in mapPoints" :key="point.id"
                     class="map-point"
                     :style="{ left: point.x + '%', top: point.y + '%' }"
                     :class="getWaterQualityClass(point.quality)"
                     @click="handlePointClick(point)">
                  <div class="point-marker">
                    <div class="marker-inner"></div>
                  </div>
                  <div class="point-tooltip">
                    <div class="tooltip-name">{{ point.name }}</div>
                    <div class="tooltip-cod">COD: {{ point.cod }}mg/L</div>
                    <div class="tooltip-nh3n">氨氮: {{ point.nh3n }}mg/L</div>
                    <div class="tooltip-quality" :class="getWaterQualityClass(point.quality)">
                      {{ getWaterQualityText(point.quality) }}
                    </div>
                  </div>
                </div>
              </div>

              <div class="map-legend">
                <div class="legend-title">水质等级</div>
                <div class="legend-items">
                  <div class="legend-item">
                    <span class="legend-dot excellent"></span>
                    <span class="legend-text">优(Ⅰ类)</span>
                  </div>
                  <div class="legend-item">
                    <span class="legend-dot good"></span>
                    <span class="legend-text">良(Ⅱ类)</span>
                  </div>
                  <div class="legend-item">
                    <span class="legend-dot moderate"></span>
                    <span class="legend-text">中(Ⅲ类)</span>
                  </div>
                  <div class="legend-item">
                    <span class="legend-dot poor"></span>
                    <span class="legend-text">差(Ⅳ类)</span>
                  </div>
                  <div class="legend-item">
                    <span class="legend-dot bad"></span>
                    <span class="legend-text">劣(Ⅴ类)</span>
                  </div>
                </div>
              </div>
            </div>
          </div>
        </div>
      </div>

      <!-- 右侧：水质监测数据 -->
      <div class="right-column">
        <!-- 实时监测数据 -->
        <div class="tech-card">
          <div class="card-header">
            <h3>实时监测数据</h3>
            <div class="card-actions">
              <el-input v-model="searchQuery" placeholder="搜索监测点..." size="small" style="width: 160px;" clearable>
                <template #prefix>
                  <el-icon><Search /></el-icon>
                </template>
              </el-input>
            </div>
          </div>
          <div class="card-body">
            <div class="monitor-table">
              <el-table :data="filteredMonitors" class="data-table" style="width: 100%" stripe>
                <el-table-column prop="name" label="监测点" width="120">
                  <template #default="scope">
                    <div class="monitor-info">
                      <div class="monitor-name">{{ scope.row.name }}</div>
                      <div class="monitor-location">{{ scope.row.location }}</div>
                    </div>
                  </template>
                </el-table-column>
                <el-table-column prop="cod" label="COD(mg/L)" width="100">
                  <template #default="scope">
                    <div class="value-display" :class="getValueClass('cod', scope.row.cod)">
                      {{ scope.row.cod }}
                    </div>
                  </template>
                </el-table-column>
                <el-table-column prop="nh3n" label="氨氮(mg/L)" width="100">
                  <template #default="scope">
                    <div class="value-display" :class="getValueClass('nh3n', scope.row.nh3n)">
                      {{ scope.row.nh3n }}
                    </div>
                  </template>
                </el-table-column>
                <el-table-column prop="tp" label="总磷(mg/L)" width="100">
                  <template #default="scope">
                    <div class="value-display" :class="getValueClass('tp', scope.row.tp)">
                      {{ scope.row.tp }}
                    </div>
                  </template>
                </el-table-column>
                <el-table-column prop="quality" label="水质等级" width="100">
                  <template #default="scope">
                    <el-tag :type="getQualityTag(scope.row.quality)" size="small">
                      {{ scope.row.quality }}
                    </el-tag>
                  </template>
                </el-table-column>
                <el-table-column prop="time" label="更新时间" width="120" />
                <el-table-column label="操作" width="120" fixed="right">
                  <template #default="scope">
                    <el-button size="small" @click="viewHistory(scope.row)">历史</el-button>
                    <el-button size="small" type="warning" @click="setAlert(scope.row)">预警</el-button>
                  </template>
                </el-table-column>
              </el-table>
            </div>

            <!-- 数据摘要 -->
            <div class="data-summary">
              <div class="summary-item">
                <div class="summary-label">平均COD</div>
<<<<<<< HEAD
                <div class="summary-value">16.8mg/L</div>
              </div>
              <div class="summary-item">
                <div class="summary-label">平均氨氮</div>
                <div class="summary-value">0.69mg/L</div>
              </div>
              <div class="summary-item">
                <div class="summary-label">超标点数</div>
                <div class="summary-value danger">1个</div>
              </div>
              <div class="summary-item">
                <div class="summary-label">达标率</div>
                <div class="summary-value success">98.3%</div>
=======
                <div class="summary-value">18.5mg/L</div>
              </div>
              <div class="summary-item">
                <div class="summary-label">平均氨氮</div>
                <div class="summary-value">0.68mg/L</div>
              </div>
              <div class="summary-item">
                <div class="summary-label">超标点数</div>
                <div class="summary-value danger">3个</div>
              </div>
              <div class="summary-item">
                <div class="summary-label">达标率</div>
                <div class="summary-value success">96.2%</div>
>>>>>>> 14f98122adc0e36a1614231645ab1e38410aaff0
              </div>
            </div>
          </div>
        </div>

        <!-- 水质趋势图表 -->
        <div class="tech-card">
          <div class="card-header">
            <h3>水质变化趋势</h3>
            <div class="card-actions">
              <el-select v-model="trendPeriod" size="small" style="width: 120px;">
                <el-option label="7天" value="7" />
                <el-option label="30天" value="30" />
                <el-option label="90天" value="90" />
              </el-select>
            </div>
          </div>
          <div class="card-body">
            <div class="trend-chart">
              <div class="chart-header">
                <div class="chart-title">COD浓度变化趋势</div>
<<<<<<< HEAD
                <div class="chart-subtitle">恒兴和太二示范点</div>
=======
                <div class="chart-subtitle">霞浦县重点监测区</div>
>>>>>>> 14f98122adc0e36a1614231645ab1e38410aaff0
              </div>
              <div class="chart-content">
                <div class="trend-lines">
                  <div class="trend-line actual" :style="{ width: '85%' }">
                    <div class="line-label">当前值: 24.5mg/L</div>
                  </div>
                  <div class="trend-line standard" :style="{ width: '60%' }">
                    <div class="line-label">标准值: 20mg/L</div>
                  </div>
                </div>
                <div class="chart-axis">
                  <div class="axis-label">1月</div>
                  <div class="axis-label">2月</div>
                  <div class="axis-label">3月</div>
                  <div class="axis-label">4月</div>
                  <div class="axis-label">5月</div>
                  <div class="axis-label">6月</div>
                </div>
              </div>
              <div class="chart-legend">
                <div class="legend-item">
                  <span class="legend-dot actual"></span>
                  <span>实测浓度</span>
                </div>
                <div class="legend-item">
                  <span class="legend-dot standard"></span>
                  <span>排放标准</span>
                </div>
              </div>
            </div>
          </div>
        </div>

        <!-- 预警信息 -->
        <div class="tech-card">
          <div class="card-header">
            <h3>超标预警</h3>
            <div class="card-actions">
              <el-button type="text" :icon="Bell" @click="showAllAlerts">查看全部</el-button>
            </div>
          </div>
          <div class="card-body">
            <div class="alert-list">
              <div v-for="alert in recentAlerts" :key="alert.id" class="alert-item" :class="alert.level">
                <div class="alert-icon">
                  <el-icon><Warning /></el-icon>
                </div>
                <div class="alert-content">
                  <div class="alert-title">{{ alert.title }}</div>
                  <div class="alert-desc">监测点: {{ alert.location }} | {{ alert.parameter }}: {{ alert.value }}</div>
                  <div class="alert-time">{{ alert.time }}</div>
                </div>
                <div class="alert-status">
                  <el-tag :type="alert.status === '未处理' ? 'danger' : 'warning'" size="small">
                    {{ alert.status }}
                  </el-tag>
                </div>
              </div>
            </div>
          </div>
        </div>
      </div>
    </div>

    <!-- 控制面板 -->
    <div class="control-panel water-controls">
      <div class="panel-title">监测参数设置</div>
      <div class="panel-controls">
        <div class="control-group">
          <div class="control-label">COD标准值(mg/L)</div>
          <el-input-number v-model="codStandard" :min="0" :max="100" :step="1" size="small" />
        </div>
        <div class="control-group">
          <div class="control-label">氨氮标准值(mg/L)</div>
          <el-input-number v-model="nh3nStandard" :min="0" :max="10" :step="0.1" size="small" />
        </div>
        <div class="control-group">
          <div class="control-label">总磷标准值(mg/L)</div>
          <el-input-number v-model="tpStandard" :min="0" :max="5" :step="0.05" size="small" />
        </div>
        <div class="control-group">
          <div class="control-label">监测频率</div>
          <el-select v-model="monitorFrequency" size="small" style="width: 120px;">
            <el-option label="每30分钟" value="30" />
            <el-option label="每1小时" value="60" />
            <el-option label="每2小时" value="120" />
            <el-option label="每4小时" value="240" />
          </el-select>
        </div>
        <div class="control-group">
          <div class="control-label">预警阈值</div>
          <el-slider v-model="alertThreshold" :min="0" :max="200" :step="5" show-input />
        </div>
        <el-button type="primary" :icon="Setting" @click="saveSettings">保存设置</el-button>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted, onUnmounted } from 'vue'
import {
  Plus, Download, Setting, Refresh, Search, Warning, Bell
} from '@element-plus/icons-vue'
import { ElMessage, ElMessageBox } from 'element-plus'

// 数据
const mapType = ref('quality')
const searchQuery = ref('')
const trendPeriod = ref('30')
const codStandard = ref(20)
const nh3nStandard = ref(1.0)
const tpStandard = ref(0.5)
const monitorFrequency = ref('60')
const alertThreshold = ref(120)
const currentTime = ref('')

// 监测点数据
const monitors = reactive([
<<<<<<< HEAD
  { id: 1, name: '恒兴惠州监测点A', location: '东经114°32′', cod: 15.2, nh3n: 0.58, tp: 0.42, quality: 'Ⅰ类', time: '14:30' },
  { id: 2, name: '恒兴南沙监测点B', location: '东经113°45′', cod: 18.5, nh3n: 0.72, tp: 0.48, quality: 'Ⅱ类', time: '14:28' },
  { id: 3, name: '恒兴番禺监测点C', location: '东经113°03′', cod: 12.8, nh3n: 0.45, tp: 0.35, quality: 'Ⅰ类', time: '14:25' },
  { id: 4, name: '太二河源监测点D', location: '东经114°28′', cod: 22.5, nh3n: 1.15, tp: 0.55, quality: 'Ⅲ类', time: '14:20' },
  { id: 5, name: '太二佛山监测点E', location: '东经113°51′', cod: 17.2, nh3n: 0.68, tp: 0.45, quality: 'Ⅱ类', time: '14:18' },
  { id: 6, name: '恒兴惠州监测点F', location: '东经114°38′', cod: 14.5, nh3n: 0.52, tp: 0.38, quality: 'Ⅰ类', time: '14:15' }
=======
  { id: 1, name: '霞浦监测点A', location: '东经119°32′', cod: 18.5, nh3n: 0.65, tp: 0.42, quality: 'Ⅰ类', time: '14:30' },
  { id: 2, name: '蕉城监测点B', location: '东经119°45′', cod: 24.8, nh3n: 1.25, tp: 0.58, quality: 'Ⅲ类', time: '14:28' },
  { id: 3, name: '福鼎监测点C', location: '东经120°03′', cod: 12.3, nh3n: 0.42, tp: 0.31, quality: 'Ⅰ类', time: '14:25' },
  { id: 4, name: '霞浦监测点D', location: '东经119°28′', cod: 28.6, nh3n: 1.85, tp: 0.72, quality: 'Ⅳ类', time: '14:20' },
  { id: 5, name: '蕉城监测点E', location: '东经119°51′', cod: 16.8, nh3n: 0.78, tp: 0.45, quality: 'Ⅱ类', time: '14:18' },
  { id: 6, name: '福安监测点F', location: '东经119°38′', cod: 22.4, nh3n: 1.12, tp: 0.52, quality: 'Ⅲ类', time: '14:15' }
>>>>>>> 14f98122adc0e36a1614231645ab1e38410aaff0
])

// 地图点数据
const mapPoints = reactive([
<<<<<<< HEAD
  { id: 1, name: '恒兴惠州监测点A', cod: 15.2, nh3n: 0.58, quality: 1, x: 25, y: 30 },
  { id: 2, name: '恒兴南沙监测点B', cod: 18.5, nh3n: 0.72, quality: 2, x: 50, y: 45 },
  { id: 3, name: '恒兴番禺监测点C', cod: 12.8, nh3n: 0.45, quality: 1, x: 70, y: 35 },
  { id: 4, name: '太二河源监测点D', cod: 22.5, nh3n: 1.15, quality: 3, x: 40, y: 60 },
  { id: 5, name: '太二佛山监测点E', cod: 17.2, nh3n: 0.68, quality: 2, x: 20, y: 50 },
  { id: 6, name: '恒兴惠州监测点F', cod: 14.5, nh3n: 0.52, quality: 1, x: 60, y: 65 }
=======
  { id: 1, name: '霞浦监测点A', cod: 18.5, nh3n: 0.65, quality: 1, x: 25, y: 30 },
  { id: 2, name: '蕉城监测点B', cod: 24.8, nh3n: 1.25, quality: 3, x: 50, y: 45 },
  { id: 3, name: '福鼎监测点C', cod: 12.3, nh3n: 0.42, quality: 1, x: 70, y: 35 },
  { id: 4, name: '霞浦监测点D', cod: 28.6, nh3n: 1.85, quality: 4, x: 40, y: 60 },
  { id: 5, name: '蕉城监测点E', cod: 16.8, nh3n: 0.78, quality: 2, x: 20, y: 50 },
  { id: 6, name: '福安监测点F', cod: 22.4, nh3n: 1.12, quality: 3, x: 60, y: 65 }
>>>>>>> 14f98122adc0e36a1614231645ab1e38410aaff0
])

// 预警数据
const recentAlerts = reactive([
<<<<<<< HEAD
  { id: 1, title: 'COD超标预警', location: '太二河源监测点D', parameter: 'COD', value: '22.5mg/L', time: '今天 14:20', status: '未处理', level: 'high' },
  { id: 2, title: '氨氮超标预警', location: '太二河源监测点D', parameter: '氨氮', value: '1.15mg/L', time: '今天 14:20', status: '处理中', level: 'medium' },
  { id: 3, title: '水质预警', location: '恒兴南沙监测点B', parameter: '综合指数', value: '接近标准值', time: '昨天 18:30', status: '已处理', level: 'low' }
=======
  { id: 1, title: 'COD超标预警', location: '霞浦监测点D', parameter: 'COD', value: '28.6mg/L', time: '今天 14:20', status: '未处理', level: 'high' },
  { id: 2, title: '氨氮超标预警', location: '蕉城监测点B', parameter: '氨氮', value: '1.25mg/L', time: '今天 14:28', status: '处理中', level: 'medium' },
  { id: 3, title: '总磷超标预警', location: '霞浦监测点D', parameter: '总磷', value: '0.72mg/L', time: '今天 14:20', status: '未处理', level: 'high' },
  { id: 4, title: '水质恶化预警', location: '蕉城监测点B', parameter: '综合指数', value: '超标2.3倍', time: '昨天 18:30', status: '已处理', level: 'low' }
>>>>>>> 14f98122adc0e36a1614231645ab1e38410aaff0
])

// 计算属性
const filteredMonitors = computed(() => {
  if (!searchQuery.value) return monitors
  return monitors.filter(item =>
      item.name.toLowerCase().includes(searchQuery.value.toLowerCase()) ||
      item.location.includes(searchQuery.value)
  )
})

// 方法
const getWaterQualityClass = (quality) => {
  if (quality === 1) return 'excellent'
  if (quality === 2) return 'good'
  if (quality === 3) return 'moderate'
  if (quality === 4) return 'poor'
  return 'bad'
}

const getWaterQualityText = (quality) => {
  const qualityMap = {
    1: 'Ⅰ类(优)',
    2: 'Ⅱ类(良)',
    3: 'Ⅲ类(中)',
    4: 'Ⅳ类(差)',
    5: 'Ⅴ类(劣)'
  }
  return qualityMap[quality] || '未知'
}

const getValueClass = (type, value) => {
  const standards = {
    'cod': { good: 15, warning: 25, danger: 30 },
    'nh3n': { good: 0.5, warning: 1.0, danger: 1.5 },
    'tp': { good: 0.3, warning: 0.5, danger: 0.7 }
  }

  const standard = standards[type]
  if (!standard) return 'normal'

  if (value <= standard.good) return 'good'
  if (value <= standard.warning) return 'warning'
  return 'danger'
}

const getQualityTag = (quality) => {
  const qualityMap = {
    'Ⅰ类': 'success',
    'Ⅱ类': 'primary',
    'Ⅲ类': 'warning',
    'Ⅳ类': 'danger',
    'Ⅴ类': 'info'
  }
  return qualityMap[quality] || 'default'
}

const addMonitor = () => {
  ElMessageBox.prompt('请输入新监测点名称', '新增监测点', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
  }).then(({ value }) => {
    if (value) {
      ElMessage.success(`监测点"${value}"已添加`)
    }
  })
}

const exportReport = () => {
  ElMessage.success('水质监测报告导出成功')
}

const showSettings = () => {
  ElMessage.info('监测设置功能开发中...')
}

const refreshData = () => {
  ElMessage.success('监测数据已刷新')
  updateTime()
}

const handlePointClick = (point) => {
  ElMessage.info(`点击了 ${point.name}，COD: ${point.cod}mg/L`)
}

const viewHistory = (row) => {
  ElMessage.info(`查看 ${row.name} 的历史数据`)
}

const setAlert = (row) => {
  ElMessage.success(`已为 ${row.name} 设置水质预警`)
}

const showAllAlerts = () => {
  ElMessage.info('查看全部预警信息')
}

const saveSettings = () => {
  ElMessage.success('监测参数设置已保存')
}

const updateTime = () => {
  const now = new Date()
  currentTime.value = now.toLocaleString('zh-CN', {
    month: '2-digit',
    day: '2-digit',
    hour: '2-digit',
    minute: '2-digit'
  })
}

// 定时更新
let timer
onMounted(() => {
  updateTime()
  timer = setInterval(updateTime, 60000)
})

onUnmounted(() => {
  if (timer) clearInterval(timer)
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
/* 水质统计卡片 */
.water-stat {
  background: linear-gradient(135deg, rgba(0, 150, 200, 0.25), rgba(0, 100, 150, 0.35));
}

/* 布局调整 */
.water-grid {
  display: grid;
  grid-template-columns: 1fr 400px;
  gap: 20px;
  margin-bottom: 20px;
}

/* 监测点地图 */
.water-map-container {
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

.monitor-map {
  position: relative;
  width: 100%;
  height: 300px;
  background: rgba(0, 30, 60, 0.5);
  border-radius: 8px;
  overflow: hidden;
  margin-bottom: 20px;
}

.map-point {
  position: absolute;
  width: 40px;
  height: 40px;
  transform: translate(-50%, -50%);
  cursor: pointer;
  transition: all 0.3s;
}

.map-point:hover {
  transform: translate(-50%, -50%) scale(1.3);
  z-index: 10;
}

.point-marker {
  width: 100%;
  height: 100%;
  position: relative;
  animation: pulse 2s infinite;
}

.marker-inner {
  position: absolute;
  top: 50%;
  left: 50%;
  transform: translate(-50%, -50%);
  width: 16px;
  height: 16px;
  border-radius: 50%;
  background: currentColor;
  box-shadow: 0 0 10px currentColor;
}

.map-point.excellent .point-marker {
  color: #00ff88;
}

.map-point.good .point-marker {
  color: #00a8e8;
}

.map-point.moderate .point-marker {
  color: #ffaa00;
}

.map-point.poor .point-marker {
  color: #ff4d4f;
}

.map-point.bad .point-marker {
  color: #990000;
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
  text-align: center;
}

.map-point:hover .point-tooltip {
  opacity: 1;
}

.tooltip-name {
  font-weight: 600;
  color: #00ffff;
  margin-bottom: 4px;
}

.tooltip-cod,
.tooltip-nh3n {
  margin-bottom: 2px;
}

.tooltip-quality {
  font-size: 11px;
  padding: 2px 6px;
  border-radius: 3px;
  display: inline-block;
  margin-top: 4px;
}

.map-point.excellent .tooltip-quality {
  background: rgba(0, 255, 136, 0.2);
  color: #00ff88;
}

.map-point.good .tooltip-quality {
  background: rgba(0, 168, 232, 0.2);
  color: #00a8e8;
}

.map-point.moderate .tooltip-quality {
  background: rgba(255, 170, 0, 0.2);
  color: #ffaa00;
}

.map-point.poor .tooltip-quality {
  background: rgba(255, 77, 79, 0.2);
  color: #ff4d4f;
}

.map-point.bad .tooltip-quality {
  background: rgba(153, 0, 0, 0.2);
  color: #ff6666;
}

/* 图例样式 */
.map-legend {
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
  flex-wrap: wrap;
  gap: 15px;
}

.legend-item {
  display: flex;
  align-items: center;
  gap: 8px;
}

.legend-dot {
  width: 12px;
  height: 12px;
  border-radius: 50%;
}

.legend-dot.excellent {
  background: #00ff88;
  box-shadow: 0 0 8px rgba(0, 255, 136, 0.4);
}

.legend-dot.good {
  background: #00a8e8;
  box-shadow: 0 0 8px rgba(0, 168, 232, 0.4);
}

.legend-dot.moderate {
  background: #ffaa00;
  box-shadow: 0 0 8px rgba(255, 170, 0, 0.4);
}

.legend-dot.poor {
  background: #ff4d4f;
  box-shadow: 0 0 8px rgba(255, 77, 79, 0.4);
}

.legend-dot.bad {
  background: #990000;
  box-shadow: 0 0 8px rgba(153, 0, 0, 0.4);
}

.legend-text {
  color: rgba(160, 208, 255, 0.8);
  font-size: 12px;
}

/* 监测数据表格 */
.monitor-info {
  line-height: 1.4;
}

.monitor-name {
  color: #e0f7ff;
  font-weight: 500;
}

.monitor-location {
  color: rgba(160, 208, 255, 0.6);
  font-size: 11px;
}

.value-display {
  font-weight: 600;
  text-align: center;
}

.value-display.good {
  color: #00ff88;
}

.value-display.warning {
  color: #ffaa00;
}

.value-display.danger {
  color: #ff4d4f;
}

.value-display.normal {
  color: #a0d0ff;
}

/* 数据摘要 */
.data-summary {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 15px;
  margin-top: 20px;
}

.summary-item {
  background: rgba(0, 40, 80, 0.4);
  border: 1px solid rgba(0, 150, 255, 0.2);
  border-radius: 8px;
  padding: 12px;
  text-align: center;
}

.summary-label {
  color: rgba(160, 208, 255, 0.8);
  font-size: 12px;
  margin-bottom: 6px;
}

.summary-value {
  color: #00ffff;
  font-size: 16px;
  font-weight: 700;
}

.summary-value.success {
  color: #00ff88;
}

.summary-value.danger {
  color: #ff4d4f;
}

/* 趋势图表 */
.trend-chart {
  background: linear-gradient(135deg, rgba(0, 50, 100, 0.3), rgba(0, 30, 60, 0.5));
  border-radius: 8px;
  padding: 20px;
}

.chart-header {
  margin-bottom: 20px;
}

.chart-title {
  color: #e0f7ff;
  font-size: 16px;
  font-weight: 600;
}

.chart-subtitle {
  color: rgba(160, 208, 255, 0.7);
  font-size: 12px;
}

.chart-content {
  margin-bottom: 20px;
}

.trend-lines {
  height: 80px;
  position: relative;
  margin-bottom: 30px;
}

.trend-line {
  height: 6px;
  border-radius: 3px;
  position: absolute;
  transition: width 0.5s ease;
}

.trend-line.actual {
  background: linear-gradient(90deg, #ff4d4f, #ff8080);
  box-shadow: 0 0 10px rgba(255, 77, 79, 0.5);
}

.trend-line.standard {
  background: linear-gradient(90deg, #00a8e8, #00ffff);
  box-shadow: 0 0 10px rgba(0, 168, 232, 0.5);
  top: 30px;
}

.line-label {
  position: absolute;
  top: -25px;
  right: 0;
  font-size: 11px;
  color: rgba(160, 208, 255, 0.8);
}

.chart-axis {
  display: flex;
  justify-content: space-between;
  padding: 0 10px;
}

.axis-label {
  color: rgba(160, 208, 255, 0.6);
  font-size: 11px;
}

.chart-legend {
  display: flex;
  gap: 20px;
  justify-content: center;
}

.chart-legend .legend-item {
  display: flex;
  align-items: center;
  gap: 8px;
  color: rgba(160, 208, 255, 0.8);
  font-size: 12px;
}

.chart-legend .legend-dot {
  width: 10px;
  height: 10px;
  border-radius: 2px;
}

.chart-legend .legend-dot.actual {
  background: #ff4d4f;
  box-shadow: 0 0 8px rgba(255, 77, 79, 0.4);
}

.chart-legend .legend-dot.standard {
  background: #00a8e8;
  box-shadow: 0 0 8px rgba(0, 168, 232, 0.4);
}

/* 预警信息 */
.alert-list {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.alert-item {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 12px;
  background: rgba(0, 30, 60, 0.4);
  border-radius: 8px;
  transition: all 0.3s;
}

.alert-item:hover {
  background: rgba(0, 168, 232, 0.1);
}

.alert-item.high {
  border-left: 3px solid #ff4d4f;
}

.alert-item.medium {
  border-left: 3px solid #ffaa00;
}

.alert-item.low {
  border-left: 3px solid #00a8e8;
}

.alert-icon {
  color: #ff4d4f;
  font-size: 20px;
}

.alert-item.medium .alert-icon {
  color: #ffaa00;
}

.alert-item.low .alert-icon {
  color: #00a8e8;
}

.alert-content {
  flex: 1;
}

.alert-title {
  color: #e0f7ff;
  font-size: 13px;
  font-weight: 600;
  margin-bottom: 4px;
}

.alert-desc {
  color: rgba(160, 208, 255, 0.7);
  font-size: 11px;
  margin-bottom: 4px;
  line-height: 1.4;
}

.alert-time {
  color: rgba(160, 208, 255, 0.5);
  font-size: 10px;
}

.alert-status {
  flex-shrink: 0;
}

/* 控制面板 */
.water-controls .panel-controls {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(200px, 1fr));
  gap: 20px;
  align-items: center;
}

/* 动画 */
@keyframes pulse {
  0%, 100% {
    opacity: 1;
  }
  50% {
    opacity: 0.7;
  }
}

/* 响应式调整 */
@media (max-width: 1200px) {
  .water-grid {
    grid-template-columns: 1fr;
  }

  .data-summary {
    grid-template-columns: repeat(2, 1fr);
  }

  .water-controls .panel-controls {
    grid-template-columns: repeat(2, 1fr);
  }
}

@media (max-width: 768px) {
  .data-summary {
    grid-template-columns: 1fr;
  }

  .water-controls .panel-controls {
    grid-template-columns: 1fr;
  }

  .legend-items {
    flex-direction: column;
    gap: 10px;
  }
}
</style>