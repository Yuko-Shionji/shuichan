<template>
  <div class="expert-dashboard">
    <div class="dashboard-header">
      <div class="header-left">
        <div class="user-greeting">
          <span class="greeting-text">您好，渔业专家</span>
          <span class="greeting-sub">全域渔业态势分析 · 实时监控</span>
        </div>
      </div>
      <div class="header-right">
        <div class="date-range-picker">
          <el-date-picker
            v-model="dateRange"
            type="daterange"
            range-separator="至"
            start-placeholder="开始日期"
            end-placeholder="结束日期"
            format="YYYY-MM-DD"
            @change="onDateRangeChange"
          />
        </div>
        <div class="notification-btn" @click="showNotifications">
          <span class="bell-icon">🔔</span>
          <span class="badge" v-if="unreadCount > 0">{{ unreadCount }}</span>
        </div>
      </div>
    </div>

    <!-- 全局概览 -->
    <div class="overview-section">
      <div class="overview-card">
        <div class="overview-icon">🐟</div>
        <div class="overview-info">
          <div class="overview-value">{{ totalFarms }}</div>
          <div class="overview-label">养殖基地总数</div>
        </div>
      </div>
      <div class="overview-card">
        <div class="overview-icon">📊</div>
        <div class="overview-info">
          <div class="overview-value">{{ totalArea }}亩</div>
          <div class="overview-label">养殖总面积</div>
        </div>
      </div>
      <div class="overview-card">
        <div class="overview-icon">⚠️</div>
        <div class="overview-info">
          <div class="overview-value">{{ alertCount }}</div>
          <div class="overview-label">异常预警数</div>
        </div>
      </div>
      <div class="overview-card">
        <div class="overview-icon">📈</div>
        <div class="overview-info">
          <div class="overview-value">{{ productionTrend }}%</div>
          <div class="overview-label">产量趋势</div>
        </div>
      </div>
    </div>

    <!-- 地图区域 -->
    <div class="map-section">
      <div class="panel-header">
        <h3>🌏 全域渔业资源分布</h3>
        <div class="map-controls">
          <div class="control-item">
            <span class="control-label">热力图类型:</span>
            <el-select v-model="heatmapType" @change="updateHeatmap">
              <el-option label="养殖密度" value="density" />
              <el-option label="水质指数" value="waterQuality" />
              <el-option label="产量分布" value="production" />
            </el-select>
          </div>
          <div class="control-item">
            <span class="control-label">时间范围:</span>
            <el-select v-model="timeRange" @change="updateMapData">
              <el-option label="今日" value="today" />
              <el-option label="本周" value="week" />
              <el-option label="本月" value="month" />
            </el-select>
          </div>
        </div>
      </div>
      <div class="map-container" ref="mapContainerRef">
        <div class="map-loading" v-if="mapLoading">
          <div class="loading-spinner"></div>
          <span>地图加载中...</span>
        </div>
        <div class="map-content" v-else>
          <!-- 地图将通过ECharts渲染 -->
        </div>
      </div>
      <div class="map-legend">
        <div class="legend-title">热力图图例</div>
        <div class="legend-items">
          <div class="legend-item" v-for="(item, index) in heatmapLegend" :key="index">
            <div class="legend-color" :style="{ backgroundColor: item.color }"></div>
            <span class="legend-text">{{ item.label }}</span>
          </div>
        </div>
      </div>
    </div>

    <!-- 数据分析区域 -->
    <div class="analysis-section">
      <div class="analysis-card">
        <div class="panel-header">
          <h3>📈 产量趋势分析</h3>
          <div class="chart-controls">
            <el-select v-model="chartTimeRange" @change="updateCharts">
              <el-option label="近7天" value="7d" />
              <el-option label="近30天" value="30d" />
              <el-option label="近90天" value="90d" />
            </el-select>
          </div>
        </div>
        <div class="chart-container" ref="productionChartRef"></div>
      </div>
      <div class="analysis-card">
        <div class="panel-header">
          <h3>💧 水质指标分析</h3>
        </div>
        <div class="chart-container" ref="waterQualityChartRef"></div>
      </div>
      <div class="analysis-card">
        <div class="panel-header">
          <h3>🦠 病害监测</h3>
        </div>
        <div class="chart-container" ref="diseaseChartRef"></div>
      </div>
      <div class="analysis-card">
        <div class="panel-header">
          <h3>🌡️ 环境因子分析</h3>
        </div>
        <div class="chart-container" ref="environmentChartRef"></div>
      </div>
    </div>

    <!-- 预测模型与决策建议 -->
    <div class="prediction-section">
      <div class="panel-header">
        <h3>🤖 预测模型与决策建议</h3>
        <div class="refresh-btn" @click="refreshPrediction">🔄</div>
      </div>
      <div class="prediction-content">
        <div class="prediction-card">
          <div class="prediction-header">
            <span class="prediction-icon">📊</span>
            <span class="prediction-title">产量预测</span>
          </div>
          <div class="prediction-body">
            <div class="prediction-value">{{ predictedProduction }}吨</div>
            <div class="prediction-desc">未来30天预测产量</div>
            <div class="prediction-trend" :class="productionTrendClass">
              <span class="trend-icon">{{ productionTrend > 0 ? '📈' : '📉' }}</span>
              <span class="trend-text">{{ Math.abs(productionTrend) }}% {{ productionTrend > 0 ? '增长' : '下降' }}</span>
            </div>
          </div>
        </div>
        <div class="prediction-card">
          <div class="prediction-header">
            <span class="prediction-icon">💧</span>
            <span class="prediction-title">水质预测</span>
          </div>
          <div class="prediction-body">
            <div class="prediction-value">{{ predictedWaterQuality }}</div>
            <div class="prediction-desc">未来7天水质指数</div>
            <div class="prediction-trend" :class="waterQualityTrendClass">
              <span class="trend-icon">{{ waterQualityTrend > 0 ? '📈' : '📉' }}</span>
              <span class="trend-text">{{ Math.abs(waterQualityTrend) }}% {{ waterQualityTrend > 0 ? '改善' : '恶化' }}</span>
            </div>
          </div>
        </div>
        <div class="prediction-card">
          <div class="prediction-header">
            <span class="prediction-icon">🦠</span>
            <span class="prediction-title">病害风险</span>
          </div>
          <div class="prediction-body">
            <div class="prediction-value" :class="diseaseRiskClass">{{ diseaseRisk }}</div>
            <div class="prediction-desc">未来14天病害风险等级</div>
            <div class="prediction-trend" :class="diseaseRiskTrendClass">
              <span class="trend-icon">{{ diseaseRiskTrend > 0 ? '⚠️' : '✅' }}</span>
              <span class="trend-text">{{ diseaseRiskTrend > 0 ? '风险增加' : '风险降低' }}</span>
            </div>
          </div>
        </div>
      </div>
      <div class="decision-suggestions">
        <h4>🎯 决策建议</h4>
        <div class="suggestion-list">
          <div class="suggestion-item" v-for="(suggestion, index) in decisionSuggestions" :key="index">
            <div class="suggestion-icon">{{ suggestion.icon }}</div>
            <div class="suggestion-content">
              <div class="suggestion-title">{{ suggestion.title }}</div>
              <div class="suggestion-desc">{{ suggestion.description }}</div>
            </div>
            <div class="suggestion-priority" :class="suggestion.priority">{{ suggestion.priorityText }}</div>
          </div>
        </div>
      </div>
    </div>

    <!-- 区域对比与异常监测 -->
    <div class="comparison-section">
      <div class="analysis-card full-width">
        <div class="panel-header">
          <h3>📊 区域对比分析</h3>
          <div class="comparison-controls">
            <el-select v-model="comparisonMetric" @change="updateComparison">
              <el-option label="产量" value="production" />
              <el-option label="水质" value="waterQuality" />
              <el-option label="病害发生率" value="diseaseRate" />
            </el-select>
          </div>
        </div>
        <div class="chart-container" ref="comparisonChartRef"></div>
      </div>
      <div class="analysis-card full-width">
        <div class="panel-header">
          <h3>⚠️ 异常监测</h3>
          <div class="alert-filter">
            <el-select v-model="alertFilter" @change="filterAlerts">
              <el-option label="全部" value="all" />
              <el-option label="水质异常" value="waterQuality" />
              <el-option label="病害预警" value="disease" />
              <el-option label="设备异常" value="device" />
            </el-select>
          </div>
        </div>
        <div class="alert-list">
          <div class="alert-item" v-for="alert in filteredAlerts" :key="alert.id" :class="alert.severity">
            <div class="alert-header">
              <span class="alert-icon">{{ alert.icon }}</span>
              <div class="alert-info">
                <span class="alert-title">{{ alert.title }}</span>
                <span class="alert-time">{{ alert.time }}</span>
              </div>
              <span class="alert-severity" :class="alert.severity">{{ alert.severityText }}</span>
            </div>
            <div class="alert-description">{{ alert.description }}</div>
            <div class="alert-location">{{ alert.location }}</div>
            <div class="alert-actions">
              <div class="action-btn primary" @click="handleAlert(alert)">处理</div>
              <div class="action-btn" @click="viewAlertDetail(alert)">详情</div>
            </div>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted, onUnmounted, watch } from 'vue'
import * as echarts from 'echarts'
import { ElMessage, ElMessageBox } from 'element-plus'

// 响应式数据
const unreadCount = ref(5)
const alertCount = ref(8)
const totalFarms = ref(128)
const totalArea = ref(15600)
const productionTrend = ref(12.5)
const mapLoading = ref(true)
const dateRange = ref([])
const heatmapType = ref('density')
const timeRange = ref('today')
const chartTimeRange = ref('30d')
const comparisonMetric = ref('production')
const alertFilter = ref('all')

// 预测数据
const predictedProduction = ref(2850)
const waterQualityTrend = ref(5.2)
const predictedWaterQuality = ref('良好')
const diseaseRisk = ref('中等')
const diseaseRiskTrend = ref(-3.1)

// 计算属性
const productionTrendClass = computed(() => productionTrend.value > 0 ? 'positive' : 'negative')
const waterQualityTrendClass = computed(() => waterQualityTrend.value > 0 ? 'positive' : 'negative')
const diseaseRiskClass = computed(() => {
  if (diseaseRisk.value === '高') return 'high'
  if (diseaseRisk.value === '中等') return 'medium'
  return 'low'
})
const diseaseRiskTrendClass = computed(() => diseaseRiskTrend.value > 0 ? 'negative' : 'positive')

// 引用
const mapContainerRef = ref(null)
const productionChartRef = ref(null)
const waterQualityChartRef = ref(null)
const diseaseChartRef = ref(null)
const environmentChartRef = ref(null)
const comparisonChartRef = ref(null)

// 图表实例
let mapChart = null
let productionChart = null
let waterQualityChart = null
let diseaseChart = null
let environmentChart = null
let comparisonChart = null

// 热力图图例
const heatmapLegend = [
  { color: '#313695', label: '高' },
  { color: '#4575b4', label: '较高' },
  { color: '#74add1', label: '中等' },
  { color: '#abd9e9', label: '较低' },
  { color: '#e0f3f8', label: '低' }
]

// 决策建议
const decisionSuggestions = [
  {
    icon: '💧',
    title: '水质改善方案',
    description: '建议对东部区域实施水质净化措施，预计可提升水质指数15%',
    priority: 'high',
    priorityText: '高优先级'
  },
  {
    icon: '🦠',
    title: '病害预防',
    description: '近期高温天气，建议加强细菌性病害监测，特别是虾类养殖区域',
    priority: 'medium',
    priorityText: '中优先级'
  },
  {
    icon: '📊',
    title: '产量优化',
    description: '建议调整西部区域养殖密度，预计可提高产量8-10%',
    priority: 'medium',
    priorityText: '中优先级'
  }
]

// 异常预警数据
const alerts = [
  {
    id: 1,
    icon: '💧',
    title: '水质异常',
    description: '检测到pH值异常波动，当前值为8.9，超出正常范围',
    location: '东部养殖区-3号塘',
    time: '2小时前',
    severity: 'high',
    severityText: '严重'
  },
  {
    id: 2,
    icon: '🦠',
    title: '病害预警',
    description: '检测到疑似病毒性病害信号，建议立即采样检测',
    location: '南部养殖区-7号塘',
    time: '4小时前',
    severity: 'medium',
    severityText: '中等'
  },
  {
    id: 3,
    icon: '⚡',
    title: '设备异常',
    description: '增氧机运行异常，电流值超出正常范围',
    location: '西部养殖区-2号塘',
    time: '6小时前',
    severity: 'low',
    severityText: '轻微'
  }
]

const filteredAlerts = computed(() => {
  if (alertFilter.value === 'all') return alerts
  return alerts.filter(alert => {
    if (alertFilter.value === 'waterQuality') return alert.title.includes('水质')
    if (alertFilter.value === 'disease') return alert.title.includes('病害')
    if (alertFilter.value === 'device') return alert.title.includes('设备')
    return true
  })
})

// 方法
const initMap = () => {
  if (!mapContainerRef.value) return
  
  mapChart = echarts.init(mapContainerRef.value)
  
  // 模拟地图数据
  const data = Array.from({ length: 50 }, () => ({
    value: [
      113.5 + Math.random() * 2,
      22.0 + Math.random() * 2,
      Math.random() * 100
    ]
  }))
  
  const option = {
    tooltip: {
      position: 'top',
      formatter: function(params) {
        return `位置: ${params.value[0].toFixed(2)}, ${params.value[1].toFixed(2)}<br/>${heatmapType.value === 'density' ? '养殖密度' : heatmapType.value === 'waterQuality' ? '水质指数' : '产量'}: ${params.value[2].toFixed(2)}`
      }
    },
    visualMap: {
      min: 0,
      max: 100,
      calculable: true,
      orient: 'horizontal',
      left: 'center',
      bottom: '10%',
      inRange: {
        color: ['#e0f3f8', '#abd9e9', '#74add1', '#4575b4', '#313695']
      }
    },
    geo: {
      map: 'china',
      roam: true,
      zoom: 10,
      center: [114.5, 23.0],
      itemStyle: {
        areaColor: '#0a1628',
        borderColor: '#00c3ff',
        borderWidth: 0.5
      },
      emphasis: {
        itemStyle: {
          areaColor: '#1a2a4a'
        }
      }
    },
    series: [{
      name: '热力图',
      type: 'heatmap',
      coordinateSystem: 'geo',
      data: data,
      pointSize: 20,
      blurSize: 15
    }]
  }
  
  mapChart.setOption(option)
  mapLoading.value = false
}

const initProductionChart = () => {
  if (!productionChartRef.value) return
  
  productionChart = echarts.init(productionChartRef.value)
  
  const option = {
    tooltip: {
      trigger: 'axis',
      axisPointer: {
        type: 'cross',
        label: {
          backgroundColor: '#6a7985'
        }
      }
    },
    legend: {
      data: ['实际产量', '预测产量'],
      textStyle: {
        color: '#fff'
      }
    },
    grid: {
      left: '3%',
      right: '4%',
      bottom: '3%',
      containLabel: true
    },
    xAxis: {
      type: 'category',
      boundaryGap: false,
      data: Array.from({ length: 30 }, (_, i) => `${i + 1}日`),
      axisLine: {
        lineStyle: {
          color: '#6b8cae'
        }
      },
      axisLabel: {
        color: '#a0dfff'
      }
    },
    yAxis: {
      type: 'value',
      axisLine: {
        lineStyle: {
          color: '#6b8cae'
        }
      },
      axisLabel: {
        color: '#a0dfff'
      },
      splitLine: {
        lineStyle: {
          color: 'rgba(107, 140, 174, 0.1)'
        }
      }
    },
    series: [
      {
        name: '实际产量',
        type: 'line',
        stack: 'Total',
        areaStyle: {
          color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
            { offset: 0, color: 'rgba(0, 195, 255, 0.5)' },
            { offset: 1, color: 'rgba(0, 195, 255, 0.1)' }
          ])
        },
        emphasis: {
          focus: 'series'
        },
        data: Array.from({ length: 30 }, () => Math.floor(Math.random() * 100) + 50)
      },
      {
        name: '预测产量',
        type: 'line',
        stack: 'Total',
        emphasis: {
          focus: 'series'
        },
        data: Array.from({ length: 30 }, () => Math.floor(Math.random() * 100) + 60),
        lineStyle: {
          type: 'dashed',
          color: '#ffaa00'
        }
      }
    ]
  }
  
  productionChart.setOption(option)
}

const initWaterQualityChart = () => {
  if (!waterQualityChartRef.value) return
  
  waterQualityChart = echarts.init(waterQualityChartRef.value)
  
  const option = {
    tooltip: {
      trigger: 'item'
    },
    radar: {
      indicator: [
        { name: 'pH值', max: 14 },
        { name: '溶解氧', max: 10 },
        { name: '氨氮', max: 2 },
        { name: '亚硝酸盐', max: 0.5 },
        { name: '浊度', max: 100 },
        { name: '水温', max: 40 }
      ],
      shape: 'circle',
      splitNumber: 5,
      axisName: {
        color: '#a0dfff'
      },
      splitLine: {
        lineStyle: {
          color: 'rgba(107, 140, 174, 0.3)'
        }
      },
      splitArea: {
        show: false
      },
      axisLine: {
        lineStyle: {
          color: 'rgba(107, 140, 174, 0.5)'
        }
      }
    },
    series: [
      {
        name: '水质指标',
        type: 'radar',
        data: [
          {
            value: [7.8, 6.5, 0.2, 0.05, 15, 25],
            name: '当前值',
            areaStyle: {
              color: 'rgba(0, 195, 255, 0.3)'
            },
            lineStyle: {
              color: '#00c3ff'
            }
          },
          {
            value: [7.5, 7.0, 0.1, 0.03, 10, 24],
            name: '理想值',
            areaStyle: {
              color: 'rgba(0, 200, 83, 0.3)'
            },
            lineStyle: {
              color: '#00c853'
            }
          }
        ]
      }
    ]
  }
  
  waterQualityChart.setOption(option)
}

const initDiseaseChart = () => {
  if (!diseaseChartRef.value) return
  
  diseaseChart = echarts.init(diseaseChartRef.value)
  
  const option = {
    tooltip: {
      trigger: 'axis',
      axisPointer: {
        type: 'shadow'
      }
    },
    legend: {
      data: ['发病率', '死亡率'],
      textStyle: {
        color: '#fff'
      }
    },
    grid: {
      left: '3%',
      right: '4%',
      bottom: '3%',
      containLabel: true
    },
    xAxis: {
      type: 'category',
      data: ['细菌性', '病毒性', '寄生虫', '真菌性', '其他'],
      axisLine: {
        lineStyle: {
          color: '#6b8cae'
        }
      },
      axisLabel: {
        color: '#a0dfff'
      }
    },
    yAxis: {
      type: 'value',
      axisLine: {
        lineStyle: {
          color: '#6b8cae'
        }
      },
      axisLabel: {
        color: '#a0dfff'
      },
      splitLine: {
        lineStyle: {
          color: 'rgba(107, 140, 174, 0.1)'
        }
      }
    },
    series: [
      {
        name: '发病率',
        type: 'bar',
        data: [15, 8, 12, 5, 3],
        itemStyle: {
          color: '#00c3ff'
        }
      },
      {
        name: '死亡率',
        type: 'bar',
        data: [5, 12, 8, 3, 2],
        itemStyle: {
          color: '#ff4d4f'
        }
      }
    ]
  }
  
  diseaseChart.setOption(option)
}

const initEnvironmentChart = () => {
  if (!environmentChartRef.value) return
  
  environmentChart = echarts.init(environmentChartRef.value)
  
  const option = {
    tooltip: {
      trigger: 'axis',
      axisPointer: {
        type: 'cross',
        label: {
          backgroundColor: '#6a7985'
        }
      }
    },
    legend: {
      data: ['水温', 'pH值', '溶解氧'],
      textStyle: {
        color: '#fff'
      }
    },
    grid: {
      left: '3%',
      right: '4%',
      bottom: '3%',
      containLabel: true
    },
    xAxis: {
      type: 'category',
      boundaryGap: false,
      data: Array.from({ length: 24 }, (_, i) => `${i}:00`),
      axisLine: {
        lineStyle: {
          color: '#6b8cae'
        }
      },
      axisLabel: {
        color: '#a0dfff',
        rotate: 45
      }
    },
    yAxis: {
      type: 'value',
      axisLine: {
        lineStyle: {
          color: '#6b8cae'
        }
      },
      axisLabel: {
        color: '#a0dfff'
      },
      splitLine: {
        lineStyle: {
          color: 'rgba(107, 140, 174, 0.1)'
        }
      }
    },
    series: [
      {
        name: '水温',
        type: 'line',
        data: Array.from({ length: 24 }, (_, i) => 20 + Math.sin(i / 4) * 5),
        lineStyle: {
          color: '#ffaa00'
        }
      },
      {
        name: 'pH值',
        type: 'line',
        data: Array.from({ length: 24 }, (_, i) => 7.5 + Math.sin(i / 6) * 0.5),
        lineStyle: {
          color: '#00c853'
        }
      },
      {
        name: '溶解氧',
        type: 'line',
        data: Array.from({ length: 24 }, (_, i) => 6 + Math.sin(i / 3) * 2),
        lineStyle: {
          color: '#00c3ff'
        }
      }
    ]
  }
  
  environmentChart.setOption(option)
}

const initComparisonChart = () => {
  if (!comparisonChartRef.value) return
  
  comparisonChart = echarts.init(comparisonChartRef.value)
  
  const option = {
    tooltip: {
      trigger: 'axis',
      axisPointer: {
        type: 'shadow'
      }
    },
    legend: {
      data: ['东部', '南部', '西部', '北部'],
      textStyle: {
        color: '#fff'
      }
    },
    grid: {
      left: '3%',
      right: '4%',
      bottom: '3%',
      containLabel: true
    },
    xAxis: {
      type: 'category',
      data: ['1月', '2月', '3月', '4月', '5月', '6月'],
      axisLine: {
        lineStyle: {
          color: '#6b8cae'
        }
      },
      axisLabel: {
        color: '#a0dfff'
      }
    },
    yAxis: {
      type: 'value',
      axisLine: {
        lineStyle: {
          color: '#6b8cae'
        }
      },
      axisLabel: {
        color: '#a0dfff'
      },
      splitLine: {
        lineStyle: {
          color: 'rgba(107, 140, 174, 0.1)'
        }
      }
    },
    series: [
      {
        name: '东部',
        type: 'bar',
        data: [120, 132, 101, 134, 90, 230]
      },
      {
        name: '南部',
        type: 'bar',
        data: [220, 182, 191, 234, 290, 330]
      },
      {
        name: '西部',
        type: 'bar',
        data: [150, 232, 201, 154, 190, 330]
      },
      {
        name: '北部',
        type: 'bar',
        data: [820, 932, 901, 934, 1290, 1330]
      }
    ]
  }
  
  comparisonChart.setOption(option)
}

const updateHeatmap = () => {
  // 模拟更新热力图数据
  if (mapChart) {
    const data = Array.from({ length: 50 }, () => ({
      value: [
        113.5 + Math.random() * 2,
        22.0 + Math.random() * 2,
        Math.random() * 100
      ]
    }))
    
    mapChart.setOption({
      series: [{
        data: data
      }]
    })
  }
}

const updateMapData = () => {
  // 模拟更新地图数据
  updateHeatmap()
}

const updateCharts = () => {
  // 模拟更新图表数据
  initProductionChart()
  initWaterQualityChart()
  initDiseaseChart()
  initEnvironmentChart()
}

const updateComparison = () => {
  // 模拟更新对比图表
  initComparisonChart()
}

const refreshPrediction = () => {
  ElMessage.success('预测数据已更新')
  // 模拟刷新预测数据
  predictedProduction.value = Math.floor(Math.random() * 500) + 2500
  waterQualityTrend.value = (Math.random() * 10 - 5).toFixed(1)
  diseaseRiskTrend.value = (Math.random() * 10 - 5).toFixed(1)
}

const filterAlerts = () => {
  // 过滤预警信息
}

const handleAlert = (alert) => {
  ElMessageBox.confirm(
    `确定要处理预警: ${alert.title}？`,
    '预警处理',
    {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    }
  ).then(() => {
    ElMessage.success('预警已处理')
  })
}

const viewAlertDetail = (alert) => {
  ElMessage.info('查看预警详情')
}

const showNotifications = () => {
  ElMessage.info('查看通知消息')
}

const onDateRangeChange = () => {
  // 日期范围变化处理
  ElMessage.success('日期范围已更新')
}

// 生命周期
onMounted(() => {
  setTimeout(() => {
    initMap()
    initProductionChart()
    initWaterQualityChart()
    initDiseaseChart()
    initEnvironmentChart()
    initComparisonChart()
  }, 500)
  
  // 响应式调整
  window.addEventListener('resize', () => {
    mapChart?.resize()
    productionChart?.resize()
    waterQualityChart?.resize()
    diseaseChart?.resize()
    environmentChart?.resize()
    comparisonChart?.resize()
  })
})

onUnmounted(() => {
  mapChart?.dispose()
  productionChart?.dispose()
  waterQualityChart?.dispose()
  diseaseChart?.dispose()
  environmentChart?.dispose()
  comparisonChart?.dispose()
  window.removeEventListener('resize', () => {})
})
</script>

<style scoped>
.expert-dashboard {
  min-height: 100vh;
  background: linear-gradient(180deg, #0a1628 0%, #0d2137 100%);
  padding: 20px;
  box-sizing: border-box;
  overflow: auto;
}

.dashboard-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 20px;
  margin-bottom: 20px;
}

.user-greeting {
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.greeting-text {
  font-size: 28px;
  font-weight: 700;
  color: #fff;
}

.greeting-sub {
  font-size: 16px;
  color: #6b8cae;
}

.header-right {
  display: flex;
  gap: 16px;
  align-items: center;
}

.date-range-picker {
  background: rgba(10, 22, 40, 0.8);
  border: 1px solid rgba(0, 195, 255, 0.3);
  border-radius: 8px;
  padding: 4px;
}

.notification-btn {
  position: relative;
  width: 50px;
  height: 50px;
  display: flex;
  align-items: center;
  justify-content: center;
  background: rgba(0, 195, 255, 0.1);
  border: 1px solid rgba(0, 195, 255, 0.3);
  border-radius: 50%;
  cursor: pointer;
}

.bell-icon {
  font-size: 24px;
}

.badge {
  position: absolute;
  top: -5px;
  right: -5px;
  min-width: 20px;
  height: 20px;
  padding: 0 6px;
  background: #ff4d4f;
  border-radius: 10px;
  font-size: 12px;
  color: #fff;
  display: flex;
  align-items: center;
  justify-content: center;
}

/* 概览区域 */
.overview-section {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 16px;
  margin-bottom: 20px;
}

.overview-card {
  display: flex;
  align-items: center;
  gap: 16px;
  padding: 20px;
  background: rgba(13, 33, 55, 0.8);
  border: 1px solid rgba(0, 195, 255, 0.2);
  border-radius: 16px;
  transition: all 0.3s;
}

.overview-card:hover {
  transform: translateY(-2px);
  border-color: rgba(0, 195, 255, 0.5);
}

.overview-icon {
  font-size: 40px;
}

.overview-info {
  flex: 1;
}

.overview-value {
  font-size: 28px;
  font-weight: 700;
  color: #fff;
}

.overview-label {
  font-size: 14px;
  color: #6b8cae;
  margin-top: 4px;
}

/* 地图区域 */
.map-section {
  background: rgba(13, 33, 55, 0.8);
  border: 1px solid rgba(0, 195, 255, 0.2);
  border-radius: 16px;
  margin-bottom: 20px;
  overflow: hidden;
}

.map-container {
  height: 500px;
  position: relative;
}

.map-loading {
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  background: rgba(13, 33, 55, 0.8);
  color: #00c3ff;
  font-size: 16px;
}

.loading-spinner {
  width: 40px;
  height: 40px;
  border: 4px solid rgba(0, 195, 255, 0.3);
  border-top: 4px solid #00c3ff;
  border-radius: 50%;
  animation: spin 1s linear infinite;
  margin-bottom: 16px;
}

@keyframes spin {
  0% { transform: rotate(0deg); }
  100% { transform: rotate(360deg); }
}

.map-legend {
  padding: 16px 20px;
  border-top: 1px solid rgba(0, 195, 255, 0.1);
  display: flex;
  align-items: center;
  gap: 20px;
}

.legend-title {
  font-size: 14px;
  color: #a0dfff;
  font-weight: 600;
}

.legend-items {
  display: flex;
  gap: 16px;
}

.legend-item {
  display: flex;
  align-items: center;
  gap: 8px;
  font-size: 13px;
  color: #a0dfff;
}

.legend-color {
  width: 20px;
  height: 20px;
  border-radius: 4px;
}

/* 分析区域 */
.analysis-section {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 20px;
  margin-bottom: 20px;
}

.analysis-card {
  background: rgba(13, 33, 55, 0.8);
  border: 1px solid rgba(0, 195, 255, 0.2);
  border-radius: 16px;
  overflow: hidden;
}

.analysis-card.full-width {
  grid-column: 1 / -1;
}

.panel-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 16px 20px;
  border-bottom: 1px solid rgba(0, 195, 255, 0.1);
}

.panel-header h3 {
  font-size: 18px;
  font-weight: 600;
  color: #fff;
  margin: 0;
}

.chart-container {
  height: 300px;
  padding: 16px;
}

.map-controls {
  display: flex;
  gap: 16px;
  align-items: center;
}

.control-item {
  display: flex;
  align-items: center;
  gap: 8px;
  font-size: 14px;
  color: #a0dfff;
}

.chart-controls {
  display: flex;
  gap: 8px;
}

/* 预测区域 */
.prediction-section {
  background: rgba(13, 33, 55, 0.8);
  border: 1px solid rgba(0, 195, 255, 0.2);
  border-radius: 16px;
  margin-bottom: 20px;
  overflow: hidden;
}

.prediction-content {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 16px;
  padding: 20px;
}

.prediction-card {
  background: rgba(10, 22, 40, 0.6);
  border: 1px solid rgba(0, 195, 255, 0.15);
  border-radius: 12px;
  padding: 20px;
  transition: all 0.3s;
}

.prediction-card:hover {
  border-color: rgba(0, 195, 255, 0.4);
}

.prediction-header {
  display: flex;
  align-items: center;
  gap: 10px;
  margin-bottom: 16px;
}

.prediction-icon {
  font-size: 24px;
}

.prediction-title {
  font-size: 16px;
  font-weight: 600;
  color: #fff;
}

.prediction-value {
  font-size: 32px;
  font-weight: 700;
  color: #00c3ff;
  margin-bottom: 8px;
}

.prediction-value.high {
  color: #ff4d4f;
}

.prediction-value.medium {
  color: #ffaa00;
}

.prediction-value.low {
  color: #00c853;
}

.prediction-desc {
  font-size: 14px;
  color: #6b8cae;
  margin-bottom: 12px;
}

.prediction-trend {
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 8px 12px;
  border-radius: 20px;
  font-size: 14px;
  font-weight: 600;
}

.prediction-trend.positive {
  background: rgba(0, 200, 83, 0.2);
  color: #00c853;
}

.prediction-trend.negative {
  background: rgba(255, 77, 79, 0.2);
  color: #ff4d4f;
}

.trend-icon {
  font-size: 16px;
}

.decision-suggestions {
  padding: 0 20px 20px;
}

.decision-suggestions h4 {
  font-size: 16px;
  font-weight: 600;
  color: #fff;
  margin: 0 0 16px;
}

.suggestion-list {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.suggestion-item {
  display: flex;
  align-items: flex-start;
  gap: 12px;
  padding: 16px;
  background: rgba(10, 22, 40, 0.6);
  border-radius: 10px;
}

.suggestion-icon {
  font-size: 24px;
  margin-top: 2px;
}

.suggestion-content {
  flex: 1;
}

.suggestion-title {
  font-size: 15px;
  font-weight: 600;
  color: #fff;
  margin-bottom: 4px;
}

.suggestion-desc {
  font-size: 13px;
  color: #a0dfff;
  line-height: 1.5;
}

.suggestion-priority {
  padding: 4px 12px;
  border-radius: 12px;
  font-size: 12px;
  font-weight: 600;
}

.suggestion-priority.high {
  background: rgba(255, 77, 79, 0.2);
  color: #ff4d4f;
}

.suggestion-priority.medium {
  background: rgba(255, 170, 0, 0.2);
  color: #ffaa00;
}

/* 对比区域 */
.comparison-section {
  display: flex;
  flex-direction: column;
  gap: 20px;
}

.comparison-controls {
  display: flex;
  gap: 8px;
}

.alert-filter {
  display: flex;
  gap: 8px;
}

.alert-list {
  padding: 16px;
  max-height: 400px;
  overflow-y: auto;
}

.alert-item {
  background: rgba(10, 22, 40, 0.6);
  border: 1px solid rgba(0, 195, 255, 0.15);
  border-radius: 10px;
  padding: 16px;
  margin-bottom: 12px;
  transition: all 0.3s;
}

.alert-item:hover {
  border-color: rgba(0, 195, 255, 0.4);
}

.alert-item.high {
  border-left: 4px solid #ff4d4f;
}

.alert-item.medium {
  border-left: 4px solid #ffaa00;
}

.alert-item.low {
  border-left: 4px solid #00c853;
}

.alert-header {
  display: flex;
  align-items: center;
  gap: 12px;
  margin-bottom: 8px;
}

.alert-icon {
  font-size: 24px;
}

.alert-info {
  flex: 1;
}

.alert-title {
  font-size: 16px;
  font-weight: 600;
  color: #fff;
  margin-right: 12px;
}

.alert-time {
  font-size: 12px;
  color: #6b8cae;
}

.alert-severity {
  padding: 4px 10px;
  border-radius: 12px;
  font-size: 12px;
  font-weight: 600;
}

.alert-severity.high {
  background: rgba(255, 77, 79, 0.2);
  color: #ff4d4f;
}

.alert-severity.medium {
  background: rgba(255, 170, 0, 0.2);
  color: #ffaa00;
}

.alert-severity.low {
  background: rgba(0, 200, 83, 0.2);
  color: #00c853;
}

.alert-description {
  font-size: 14px;
  color: #a0dfff;
  margin-bottom: 8px;
  line-height: 1.4;
}

.alert-location {
  font-size: 13px;
  color: #6b8cae;
  margin-bottom: 12px;
}

.alert-actions {
  display: flex;
  gap: 10px;
}

.action-btn {
  padding: 8px 16px;
  border-radius: 20px;
  font-size: 13px;
  font-weight: 600;
  cursor: pointer;
  transition: all 0.3s;
  background: rgba(0, 195, 255, 0.1);
  color: #00c3ff;
  border: 1px solid rgba(0, 195, 255, 0.3);
}

.action-btn:hover {
  background: rgba(0, 195, 255, 0.2);
}

.action-btn.primary {
  background: linear-gradient(135deg, #00c3ff 0%, #0080ff 100%);
  color: #fff;
  border: none;
}

.action-btn.primary:hover {
  transform: scale(1.05);
}

/* 响应式设计 */
@media (max-width: 1200px) {
  .analysis-section {
    grid-template-columns: 1fr;
  }
  
  .prediction-content {
    grid-template-columns: 1fr;
  }
  
  .overview-section {
    grid-template-columns: repeat(2, 1fr);
  }
}

@media (max-width: 768px) {
  .dashboard-header {
    flex-direction: column;
    align-items: flex-start;
    gap: 16px;
  }
  
  .header-right {
    width: 100%;
    justify-content: space-between;
  }
  
  .overview-section {
    grid-template-columns: 1fr;
  }
  
  .map-controls {
    flex-direction: column;
    align-items: flex-start;
    gap: 8px;
  }
  
  .control-item {
    width: 100%;
  }
  
  .control-item select {
    flex: 1;
  }
}
</style>