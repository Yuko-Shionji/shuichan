<template>
  <div class="page-container">
    <!-- 页面标题 -->
    <div class="page-header">
<<<<<<< HEAD
        <div class="header-content">
        <h1 class="page-title">基于空-水-岸协同感知的水产养殖质量安全提升管理系统</h1>
        <p class="page-subtitle">空-水-岸协同感知技术，全面提升水产养殖质量安全管理水平</p>
=======
      <div class="header-content">
        <h1 class="page-title">智慧水产综合看板</h1>
        <p class="page-subtitle">实时数据监测与智能分析，全面掌控水产养殖运行状态</p>
>>>>>>> 14f98122adc0e36a1614231645ab1e38410aaff0
      </div>
      <div class="header-actions">
        <el-date-picker
            v-model="dateRange"
            type="daterange"
            range-separator="至"
            start-placeholder="开始日期"
            end-placeholder="结束日期"
            size="small"
            style="width: 260px;"
        />
        <el-button type="primary" :icon="Refresh" @click="refreshData">刷新数据</el-button>
        <el-button type="success" :icon="Download" @click="exportDashboard">导出报表</el-button>
        <el-button type="warning" :icon="Setting" @click="showSettings">看板设置</el-button>
      </div>
    </div>

    <!-- 核心指标概览 -->
    <div class="stats-grid">
      <div v-for="stat in stats" :key="stat.label" class="stat-item dashboard-stat" :style="{ background: stat.bgColor }">
        <div class="stat-icon">{{ stat.icon }}</div>
        <div class="stat-value">{{ stat.value }}</div>
        <div class="stat-label">{{ stat.label }}</div>
        <div class="stat-trend" :class="stat.trendClass">
          {{ stat.trend }}
        </div>
        <div class="stat-sparkline">
          <div class="sparkline-line" :style="{ height: '20px' }"></div>
        </div>
      </div>
    </div>

    <!-- 主要内容区域 -->
    <div class="content-grid dashboard-grid">
      <!-- 左侧：地图和预警 -->
      <div class="left-column">
        <!-- 养殖区域分布地图 -->
        <div class="tech-card">
          <div class="card-header">
            <h3>养殖区域分布</h3>
            <div class="card-actions">
              <el-select v-model="areaType" size="small" style="width: 120px;">
                <el-option label="网箱养殖" value="cage" />
                <el-option label="池塘养殖" value="pond" />
                <el-option label="围网养殖" value="enclosure" />
                <el-option label="全部区域" value="all" />
              </el-select>
            </div>
          </div>
          <div class="card-body">
            <div class="map-visualization">
              <div class="map-header">
<<<<<<< HEAD
                <div class="map-title">恒兴、太二养殖区域热力图</div>
=======
                <div class="map-title">宁德市养殖区域热力图</div>
>>>>>>> 14f98122adc0e36a1614231645ab1e38410aaff0
                <div class="map-time">更新时间: {{ currentTime }}</div>
              </div>

              <div class="map-container">
                <div class="heatmap-preview">
                  <div v-for="zone in mapZones" :key="zone.id"
                       class="map-zone"
                       :style="{
                         left: zone.x + '%',
                         top: zone.y + '%',
                         width: zone.width + 'px',
                         height: zone.height + 'px'
                       }"
                       :class="zone.status"
                       @click="viewZoneDetail(zone)">
                    <div class="zone-info">
                      <div class="zone-name">{{ zone.name }}</div>
                      <div class="zone-stats">
                        <span class="zone-stat">面积: {{ zone.area }}km²</span>
                        <span class="zone-stat">密度: {{ zone.density }}%</span>
                      </div>
                    </div>
                  </div>
                </div>
              </div>

              <div class="map-legend">
                <div class="legend-title">养殖状态</div>
                <div class="legend-items">
                  <div class="legend-item">
                    <span class="legend-color normal"></span>
                    <span class="legend-text">正常运营</span>
                  </div>
                  <div class="legend-item">
                    <span class="legend-color warning"></span>
                    <span class="legend-text">需关注</span>
                  </div>
                  <div class="legend-item">
                    <span class="legend-color danger"></span>
                    <span class="legend-text">预警中</span>
                  </div>
                </div>
              </div>
            </div>
          </div>
        </div>

        <!-- 实时预警事件 -->
        <div class="tech-card">
          <div class="card-header">
            <h3>实时预警事件</h3>
            <div class="card-actions">
              <el-select v-model="alertType" size="small" style="width: 120px;">
                <el-option label="全部类型" value="all" />
                <el-option label="水质预警" value="water" />
                <el-option label="密度预警" value="density" />
                <el-option label="设备预警" value="device" />
              </el-select>
            </div>
          </div>
          <div class="card-body">
            <div class="alert-list">
              <div v-for="alert in filteredAlerts" :key="alert.id" class="alert-item" :class="alert.priority">
                <div class="alert-icon">
                  <el-icon v-if="alert.priority === 'high'"><WarningFilled /></el-icon>
                  <el-icon v-if="alert.priority === 'medium'"><InfoFilled /></el-icon>
                  <el-icon v-if="alert.priority === 'low'"><Bell /></el-icon>
                </div>
                <div class="alert-content">
                  <div class="alert-header">
                    <div class="alert-title">{{ alert.title }}</div>
                    <div class="alert-time">{{ alert.time }}</div>
                  </div>
                  <div class="alert-details">
                    <span class="alert-location">{{ alert.location }}</span>
                    <span class="alert-type">{{ alert.type }}</span>
                  </div>
                  <div class="alert-status">
                    <el-tag :type="getAlertStatusTag(alert.status)" size="small">{{ alert.status }}</el-tag>
                  </div>
                </div>
                <div class="alert-actions">
                  <el-button size="small" @click="handleAlertAction(alert, 'view')">查看</el-button>
                  <el-button size="small" type="primary" @click="handleAlertAction(alert, 'process')">处理</el-button>
                </div>
              </div>
            </div>

            <div class="alert-summary">
              <div class="summary-item">
                <span class="summary-label">今日预警:</span>
                <span class="summary-value warning">{{ todayAlerts }}</span>
              </div>
              <div class="summary-item">
                <span class="summary-label">处理中:</span>
                <span class="summary-value primary">{{ processingAlerts }}</span>
              </div>
              <div class="summary-item">
                <span class="summary-label">已处理:</span>
                <span class="summary-value success">{{ resolvedAlerts }}</span>
              </div>
              <div class="summary-item">
                <span class="summary-label">响应率:</span>
                <span class="summary-value">{{ alertResponseRate }}%</span>
              </div>
            </div>
          </div>
        </div>
      </div>

      <!-- 右侧：统计图表 -->
      <div class="right-column">
        <!-- 水质变化趋势 -->
        <div class="tech-card">
          <div class="card-header">
            <h3>水质变化趋势</h3>
            <div class="card-actions">
              <el-select v-model="trendPeriod" size="small" style="width: 120px;">
                <el-option label="最近7天" value="7" />
                <el-option label="最近30天" value="30" />
                <el-option label="最近90天" value="90" />
                <el-option label="自定义" value="custom" />
              </el-select>
            </div>
          </div>
          <div class="card-body">
            <div class="trend-chart">
              <div class="chart-header">
                <div class="chart-title">关键水质指标趋势</div>
                <div class="chart-stats">
                  <span class="stat-item">监测点: 24个</span>
                  <span class="stat-item">达标率: 92.5%</span>
                </div>
              </div>

              <div class="chart-metrics">
                <div class="metric-item">
                  <div class="metric-header">
                    <div class="metric-name">溶解氧</div>
                    <div class="metric-value">8.5 mg/L</div>
                  </div>
                  <div class="metric-progress">
                    <div class="progress-bar" :style="{ width: '85%' }" :class="getProgressClass(85)"></div>
                  </div>
                </div>
                <div class="metric-item">
                  <div class="metric-header">
                    <div class="metric-name">pH值</div>
                    <div class="metric-value">7.2</div>
                  </div>
                  <div class="metric-progress">
                    <div class="progress-bar" :style="{ width: '72%' }" :class="getProgressClass(72)"></div>
                  </div>
                </div>
                <div class="metric-item">
                  <div class="metric-header">
                    <div class="metric-name">氨氮</div>
                    <div class="metric-value">0.2 mg/L</div>
                  </div>
                  <div class="metric-progress">
                    <div class="progress-bar" :style="{ width: '90%' }" :class="getProgressClass(90)"></div>
                  </div>
                </div>
                <div class="metric-item">
                  <div class="metric-header">
                    <div class="metric-name">水温</div>
                    <div class="metric-value">24.5°C</div>
                  </div>
                  <div class="metric-progress">
                    <div class="progress-bar" :style="{ width: '68%' }" :class="getProgressClass(68)"></div>
                  </div>
                </div>
              </div>

              <div class="chart-visualization">
                <div class="trend-lines">
                  <div class="trend-line oxygen" :style="{ width: '85%' }">
                    <div class="line-label">溶解氧</div>
                  </div>
                  <div class="trend-line ph" :style="{ width: '72%' }">
                    <div class="line-label">pH值</div>
                  </div>
                  <div class="trend-line ammonia" :style="{ width: '90%' }">
                    <div class="line-label">氨氮</div>
                  </div>
                </div>
              </div>
            </div>
          </div>
        </div>

        <!-- 系统运行状态 -->
        <div class="tech-card">
          <div class="card-header">
            <h3>系统运行状态</h3>
            <div class="card-actions">
              <el-tag type="success" size="small">运行正常</el-tag>
            </div>
          </div>
          <div class="card-body">
            <div class="system-status">
              <div class="status-grid">
                <div class="status-item" v-for="item in systemStatus" :key="item.label">
                  <div class="status-header">
                    <div class="status-label">{{ item.label }}</div>
                    <div class="status-value">{{ item.value }}</div>
                  </div>
                  <div class="status-gauge">
                    <div class="gauge-background"></div>
                    <div class="gauge-fill" :style="{ width: item.percentage + '%' }" :class="item.status">
                      <div class="gauge-value">{{ item.percentage }}%</div>
                    </div>
                  </div>
                  <div class="status-trend">
                    <span class="trend-label">负载</span>
                    <span class="trend-value" :class="item.trendClass">{{ item.trend }}</span>
                  </div>
                </div>
              </div>

              <div class="status-summary">
                <div class="summary-card">
                  <div class="summary-icon">📊</div>
                  <div class="summary-content">
                    <div class="summary-title">数据采集</div>
                    <div class="summary-value">98.5%</div>
                    <div class="summary-subtitle">实时率</div>
                  </div>
                </div>
                <div class="summary-card">
                  <div class="summary-icon">⚡</div>
                  <div class="summary-content">
                    <div class="summary-title">接口响应</div>
                    <div class="summary-value">128ms</div>
                    <div class="summary-subtitle">平均延迟</div>
                  </div>
                </div>
                <div class="summary-card">
                  <div class="summary-icon">🔄</div>
                  <div class="summary-content">
                    <div class="summary-title">数据同步</div>
                    <div class="summary-value">99.8%</div>
                    <div class="summary-subtitle">成功率</div>
                  </div>
                </div>
              </div>
            </div>
          </div>
        </div>

        <!-- 数据统计概览 -->
        <div class="tech-card">
          <div class="card-header">
            <h3>数据统计概览</h3>
            <div class="card-actions">
              <el-select v-model="dataScope" size="small" style="width: 120px;">
                <el-option label="今日" value="today" />
                <el-option label="本周" value="week" />
                <el-option label="本月" value="month" />
              </el-select>
            </div>
          </div>
          <div class="card-body">
            <div class="data-overview">
              <div class="overview-header">
                <div class="overview-title">关键数据统计</div>
                <div class="overview-time">统计周期: {{ dataScopeText }}</div>
              </div>

              <div class="overview-grid">
                <div class="overview-item">
                  <div class="overview-icon">📝</div>
                  <div class="overview-content">
                    <div class="overview-value">{{ overviewStats.records }}</div>
                    <div class="overview-label">操作记录</div>
                    <div class="overview-trend positive">+5.2%</div>
                  </div>
                </div>
                <div class="overview-item">
                  <div class="overview-icon">📊</div>
                  <div class="overview-content">
                    <div class="overview-value">{{ overviewStats.inspections }}</div>
                    <div class="overview-label">检测任务</div>
                    <div class="overview-trend positive">+8.1%</div>
                  </div>
                </div>
                <div class="overview-item">
                  <div class="overview-icon">🔖</div>
                  <div class="overview-content">
                    <div class="overview-value">{{ overviewStats.labels }}</div>
                    <div class="overview-label">标签生成</div>
                    <div class="overview-trend positive">+12.5%</div>
                  </div>
                </div>
                <div class="overview-item">
                  <div class="overview-icon">📈</div>
                  <div class="overview-content">
                    <div class="overview-value">{{ overviewStats.grades }}</div>
                    <div class="overview-label">分级批次</div>
                    <div class="overview-trend positive">+3.8%</div>
                  </div>
                </div>
              </div>

              <div class="overview-progress">
                <div class="progress-item">
                  <div class="progress-label">数据完整性</div>
                  <div class="progress-bar">
                    <div class="progress-fill" :style="{ width: '92%' }"></div>
                  </div>
                  <div class="progress-value">92%</div>
                </div>
                <div class="progress-item">
                  <div class="progress-label">数据准确率</div>
                  <div class="progress-bar">
                    <div class="progress-fill" :style="{ width: '96%' }"></div>
                  </div>
                  <div class="progress-value">96%</div>
                </div>
                <div class="progress-item">
                  <div class="progress-label">数据及时性</div>
                  <div class="progress-bar">
                    <div class="progress-fill" :style="{ width: '88%' }"></div>
                  </div>
                  <div class="progress-value">88%</div>
                </div>
              </div>
            </div>
          </div>
        </div>
      </div>
    </div>

    <!-- 控制面板 -->
    <div class="control-panel">
      <div class="panel-title">看板设置</div>
      <div class="panel-controls">
        <div class="control-group">
          <div class="control-label">数据刷新频率</div>
          <el-select v-model="refreshInterval" size="small" style="width: 140px;">
            <el-option label="实时(5秒)" value="5" />
            <el-option label="快速(30秒)" value="30" />
            <el-option label="标准(1分钟)" value="60" />
            <el-option label="节能(5分钟)" value="300" />
          </el-select>
        </div>
        <div class="control-group">
          <div class="control-label">预警通知</div>
          <el-switch v-model="alertNotification" active-text="启用" inactive-text="禁用" />
        </div>
        <div class="control-group">
          <div class="control-label">数据保留期限</div>
          <el-select v-model="dataRetention" size="small" style="width: 140px;">
            <el-option label="3天" value="3" />
            <el-option label="7天" value="7" />
            <el-option label="30天" value="30" />
            <el-option label="90天" value="90" />
          </el-select>
        </div>
        <div class="control-group">
          <div class="control-label">自动导出报表</div>
          <el-switch v-model="autoExport" active-text="启用" inactive-text="禁用" />
        </div>
        <div class="control-group">
          <div class="control-label">性能优化</div>
          <el-switch v-model="performanceOptimize" active-text="启用" inactive-text="禁用" />
        </div>
        <el-button type="primary" :icon="Setting" @click="saveSettings">保存设置</el-button>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted, onUnmounted } from 'vue'
import { Refresh, Download, Setting, WarningFilled, InfoFilled, Bell } from '@element-plus/icons-vue'
import { ElMessage, ElMessageBox } from 'element-plus'

// 数据
const dateRange = ref([])
const areaType = ref('all')
const alertType = ref('all')
const trendPeriod = ref('7')
const dataScope = ref('today')
const refreshInterval = ref('60')
const alertNotification = ref(true)
const dataRetention = ref('7')
const autoExport = ref(false)
const performanceOptimize = ref(true)
const currentTime = ref('')

// 核心指标
const stats = reactive([
  {
    label: '养殖海域面积',
    value: '1,240 km²',
    icon: '🌊',
    bgColor: 'linear-gradient(135deg, rgba(24, 144, 255, 0.25), rgba(24, 144, 255, 0.35))',
    trend: '+2.5%',
    trendClass: 'positive'
  },
  {
    label: '合规养殖场',
    value: '328 家',
    icon: '🏭',
    bgColor: 'linear-gradient(135deg, rgba(82, 196, 26, 0.25), rgba(82, 196, 26, 0.35))',
    trend: '+1.2%',
    trendClass: 'positive'
  },
  {
    label: '今日预警数',
    value: '7 条',
    icon: '🚨',
    bgColor: 'linear-gradient(135deg, rgba(250, 140, 22, 0.25), rgba(250, 140, 22, 0.35))',
    trend: '-3.1%',
    trendClass: 'negative'
  },
  {
    label: '执法任务',
    value: '2 项',
    icon: '👮',
    bgColor: 'linear-gradient(135deg, rgba(255, 77, 79, 0.25), rgba(255, 77, 79, 0.35))',
    trend: '0%',
    trendClass: 'neutral'
  },
  {
    label: '水质达标率',
    value: '92.5%',
    icon: '💧',
    bgColor: 'linear-gradient(135deg, rgba(114, 46, 209, 0.25), rgba(114, 46, 209, 0.35))',
    trend: '+0.8%',
    trendClass: 'positive'
  },
  {
    label: '可溯源产品',
    value: '12,450 件',
    icon: '🔍',
    bgColor: 'linear-gradient(135deg, rgba(19, 194, 194, 0.25), rgba(19, 194, 194, 0.35))',
    trend: '+5.2%',
    trendClass: 'positive'
  }
])

// 地图区域
const mapZones = reactive([
<<<<<<< HEAD
  { id: 1, name: '恒兴惠州养殖基地', status: 'normal', area: 7000, density: 65, x: 20, y: 30, width: 100, height: 80 },
  { id: 2, name: '恒兴南沙养殖基地', status: 'normal', area: 5000, density: 60, x: 50, y: 40, width: 80, height: 70 },
  { id: 3, name: '恒兴番禺养殖基地', status: 'warning', area: 4000, density: 72, x: 70, y: 25, width: 90, height: 85 },
  { id: 4, name: '太二河源东源工厂化基地', status: 'normal', area: 26000, density: 58, x: 40, y: 60, width: 70, height: 65 },
  { id: 5, name: '太二佛山土塘养殖基地', status: 'normal', area: 3000, density: 68, x: 25, y: 50, width: 60, height: 55 }
=======
  { id: 1, name: '霞浦养殖区', status: 'normal', area: 125, density: 65, x: 20, y: 30, width: 100, height: 80 },
  { id: 2, name: '蕉城养殖区', status: 'warning', area: 85, density: 72, x: 50, y: 40, width: 80, height: 70 },
  { id: 3, name: '福鼎养殖区', status: 'danger', area: 95, density: 88, x: 70, y: 25, width: 90, height: 85 },
  { id: 4, name: '福安养殖区', status: 'normal', area: 75, density: 58, x: 40, y: 60, width: 70, height: 65 },
  { id: 5, name: '古田养殖区', status: 'warning', area: 65, density: 68, x: 25, y: 50, width: 60, height: 55 }
>>>>>>> 14f98122adc0e36a1614231645ab1e38410aaff0
])

// 预警事件
const alerts = reactive([
<<<<<<< HEAD
  { id: 1, title: '水质异常预警', location: '恒兴惠州养殖基地', type: '水质预警', time: '14:30', priority: 'high', status: '处理中' },
  { id: 2, title: '养殖密度超标', location: '恒兴番禺养殖基地', type: '密度预警', time: '10:15', priority: 'medium', status: '待处理' },
  { id: 3, title: '设备离线报警', location: '太二河源东源工厂化基地', type: '设备预警', time: '08:45', priority: 'high', status: '已处理' },
  { id: 4, title: '尾水排放超标', location: '恒兴南沙养殖基地', type: '环保预警', time: '16:20', priority: 'medium', status: '处理中' },
  { id: 5, title: '饲料库存不足', location: '太二佛山土塘养殖基地', type: '物料预警', time: '11:30', priority: 'low', status: '待处理' },
  { id: 6, title: '温度异常波动', location: '恒兴惠州养殖基地', type: '环境预警', time: '13:45', priority: 'medium', status: '已处理' }
=======
  { id: 1, title: '水质异常预警', location: '霞浦三号网箱', type: '水质预警', time: '14:30', priority: 'high', status: '处理中' },
  { id: 2, title: '养殖密度超标', location: '宁德五号养殖区', type: '密度预警', time: '10:15', priority: 'medium', status: '待处理' },
  { id: 3, title: '设备离线报警', location: '福鼎一号池塘', type: '设备预警', time: '08:45', priority: 'high', status: '已处理' },
  { id: 4, title: '尾水排放超标', location: '蕉城养殖基地', type: '环保预警', time: '16:20', priority: 'medium', status: '处理中' },
  { id: 5, title: '饲料库存不足', location: '霞浦东区仓库', type: '物料预警', time: '11:30', priority: 'low', status: '待处理' },
  { id: 6, title: '温度异常波动', location: '福安养殖中心', type: '环境预警', time: '13:45', priority: 'medium', status: '已处理' }
>>>>>>> 14f98122adc0e36a1614231645ab1e38410aaff0
])

// 系统状态
const systemStatus = reactive([
  { label: 'CPU使用率', value: '32%', percentage: 32, status: 'success', trend: '-2%', trendClass: 'positive' },
  { label: '内存使用率', value: '65%', percentage: 65, status: 'warning', trend: '+5%', trendClass: 'negative' },
  { label: '存储空间', value: '78%', percentage: 78, status: 'normal', trend: '+3%', trendClass: 'warning' },
  { label: '网络延迟', value: '45ms', percentage: 25, status: 'success', trend: '-8%', trendClass: 'positive' }
])

// 数据概览
const overviewStats = reactive({
  records: '1,842',
  inspections: '328',
  labels: '1,285',
  grades: '856'
})

// 计算属性
const filteredAlerts = computed(() => {
  if (alertType.value === 'all') return alerts
  return alerts.filter(alert => alert.type.includes(alertType.value))
})

const todayAlerts = computed(() => alerts.filter(a => a.time.includes(':')).length)
const processingAlerts = computed(() => alerts.filter(a => a.status === '处理中').length)
const resolvedAlerts = computed(() => alerts.filter(a => a.status === '已处理').length)
const alertResponseRate = computed(() => Math.round((resolvedAlerts.value / todayAlerts.value) * 100))

const dataScopeText = computed(() => {
  const map = { today: '今日', week: '本周', month: '本月' }
  return map[dataScope.value] || '今日'
})

// 方法
const getAlertStatusTag = (status) => {
  const tagMap = {
    '处理中': 'warning',
    '待处理': 'info',
    '已处理': 'success'
  }
  return tagMap[status] || 'default'
}

const getProgressClass = (percentage) => {
  if (percentage >= 80) return 'excellent'
  if (percentage >= 60) return 'good'
  if (percentage >= 40) return 'warning'
  return 'danger'
}

const refreshData = () => {
  ElMessage.success('看板数据已刷新')
  updateTime()
}

const exportDashboard = () => {
  ElMessage.success('看板报表导出成功')
}

const showSettings = () => {
  ElMessage.info('看板设置功能开发中...')
}

const viewZoneDetail = (zone) => {
  ElMessage.info(`查看养殖区域: ${zone.name}`)
}

const handleAlertAction = (alert, action) => {
  if (action === 'view') {
    ElMessage.info(`查看预警: ${alert.title}`)
  } else if (action === 'process') {
    ElMessage.success(`处理预警: ${alert.title}`)
  }
}

const saveSettings = () => {
  ElMessage.success('看板设置已保存')
}

const updateTime = () => {
  const now = new Date()
  currentTime.value = now.toLocaleString('zh-CN', {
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
  timer = setInterval(updateTime, 1000)
})

onUnmounted(() => {
  if (timer) clearInterval(timer)
})
</script>

<style scoped>
/* 页面基础样式 */
.page-container {
  width: 100%;
  min-height: 100vh;
  background: linear-gradient(135deg, #0a1e3a 0%, #0c2444 100%);
  color: #e0f7ff;
  padding: 20px;
  font-family: -apple-system, BlinkMacSystemFont, 'Segoe UI', Roboto, 'Helvetica Neue', Arial, sans-serif;
}

.page-header {
  display: flex;
  justify-content: space-between;
  align-items: flex-start;
  margin-bottom: 24px;
}

.header-content {
  flex: 1;
}

.page-title {
  color: #00ffff;
  font-size: 28px;
  font-weight: 700;
  margin: 0 0 8px 0;
  text-shadow: 0 2px 10px rgba(0, 255, 255, 0.3);
}

.page-subtitle {
  color: rgba(160, 208, 255, 0.8);
  font-size: 14px;
  margin: 0;
  line-height: 1.5;
}

.header-actions {
  display: flex;
  gap: 10px;
  align-items: center;
}

/* 统计卡片 */
.stats-grid {
  display: grid;
  grid-template-columns: repeat(6, 1fr); /* 默认4个卡片一行 */
  gap: 20px;
  margin-bottom: 30px;
  width: 100%; 
}

.dashboard-stat {
  background: linear-gradient(135deg, rgba(0, 100, 200, 0.25), rgba(0, 50, 150, 0.35));
  border-radius: 12px;
  padding: 20px;
  border: 1px solid rgba(0, 150, 255, 0.2);
  position: relative;
  overflow: hidden;
  transition: all 0.3s;
}

.dashboard-stat:hover {
  transform: translateY(-2px);
  border-color: rgba(0, 200, 255, 0.4);
  box-shadow: 0 8px 25px rgba(0, 100, 200, 0.3);
}

.stat-icon {
  font-size: 28px;
  margin-bottom: 12px;
}

.stat-value {
  color: #00ffff;
  font-size: 32px;
  font-weight: 700;
  margin-bottom: 4px;
  line-height: 1;
}

.stat-label {
  color: rgba(160, 208, 255, 0.8);
  font-size: 14px;
  margin-bottom: 8px;
}

.stat-trend {
  font-size: 12px;
  font-weight: 600;
  padding: 2px 8px;
  border-radius: 12px;
  display: inline-block;
}

.stat-trend.positive {
  background: rgba(0, 255, 136, 0.2);
  color: #00ff88;
}

.stat-trend.negative {
  background: rgba(255, 77, 79, 0.2);
  color: #ff4d4f;
}

.stat-trend.neutral {
  background: rgba(160, 208, 255, 0.2);
  color: #a0d0ff;
}

.stat-sparkline {
  position: absolute;
  bottom: 10px;
  right: 15px;
  width: 80px;
  height: 30px;
}

.sparkline-line {
  background: linear-gradient(90deg, transparent, rgba(0, 255, 255, 0.3));
  border-radius: 2px;
}

/* 科技卡片 */
.tech-card {
  background: rgba(0, 30, 60, 0.5);
  border-radius: 12px;
  border: 1px solid rgba(0, 150, 255, 0.2);
  overflow: hidden;
  transition: all 0.3s;
  margin-bottom: 20px;
}

.tech-card:hover {
  border-color: rgba(0, 200, 255, 0.4);
  box-shadow: 0 8px 25px rgba(0, 100, 200, 0.2);
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 16px 20px;
  background: linear-gradient(90deg, rgba(0, 60, 120, 0.3), rgba(0, 30, 60, 0.5));
  border-bottom: 1px solid rgba(0, 150, 255, 0.2);
}

.card-header h3 {
  color: #e0f7ff;
  font-size: 18px;
  font-weight: 600;
  margin: 0;
}

.card-actions {
  display: flex;
  gap: 8px;
  align-items: center;
}

.card-body {
  padding: 20px;
}

/* =========== 主要内容区域 - 左右分栏布局 =========== */
.content-grid {
  display: grid;
  gap: 20px;
  margin-bottom: 20px;
  width: 100%;
}

/* 桌面端：左侧70%，右侧30% */
.dashboard-grid {
  grid-template-columns: 70% 30%;
}

.left-column, .right-column {
  display: flex;
  flex-direction: column;
  gap: 20px;
  min-width: 0;
}

/* 地图可视化 */
.map-visualization {
  background: linear-gradient(135deg, rgba(0, 30, 60, 0.5), rgba(0, 20, 40, 0.7));
  border-radius: 12px;
  padding: 20px;
}

.map-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
}

.map-title {
  color: #00ffff;
  font-size: 16px;
  font-weight: 600;
}

.map-time {
  color: rgba(160, 208, 255, 0.7);
  font-size: 12px;
}

.map-container {
  position: relative;
  width: 100%;
  height: 300px;
  background: rgba(0, 20, 40, 0.8);
  border-radius: 8px;
  border: 1px solid rgba(0, 150, 255, 0.3);
  margin-bottom: 20px;
  overflow: hidden;
}

.heatmap-preview {
  position: relative;
  width: 100%;
  height: 100%;
}

.map-zone {
  position: absolute;
  border-radius: 8px;
  cursor: pointer;
  transition: all 0.3s;
  border: 2px solid transparent;
}

.map-zone:hover {
  transform: scale(1.05);
  border-color: rgba(0, 255, 255, 0.6);
  z-index: 10;
}

.map-zone.normal {
  background: linear-gradient(135deg, rgba(0, 255, 136, 0.4), rgba(0, 255, 136, 0.2));
  border-color: rgba(0, 255, 136, 0.6);
}

.map-zone.warning {
  background: linear-gradient(135deg, rgba(255, 170, 0, 0.4), rgba(255, 170, 0, 0.2));
  border-color: rgba(255, 170, 0, 0.6);
}

.map-zone.danger {
  background: linear-gradient(135deg, rgba(255, 77, 79, 0.4), rgba(255, 77, 79, 0.2));
  border-color: rgba(255, 77, 79, 0.6);
  animation: pulse 2s infinite;
}

.zone-info {
  position: absolute;
  top: 50%;
  left: 50%;
  transform: translate(-50%, -50%);
  text-align: center;
  color: #fff;
  padding: 8px;
  background: rgba(0, 30, 60, 0.8);
  border-radius: 4px;
  border: 1px solid rgba(255, 255, 255, 0.2);
}

.zone-name {
  font-weight: 600;
  margin-bottom: 4px;
  font-size: 12px;
}

.zone-stats {
  display: flex;
  flex-direction: column;
  gap: 2px;
  font-size: 10px;
  color: rgba(255, 255, 255, 0.8);
}

/* 图例 */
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
  background: linear-gradient(135deg, #00ff88, #00cc66);
}

.legend-color.warning {
  background: linear-gradient(135deg, #ffaa00, #ff8800);
}

.legend-color.danger {
  background: linear-gradient(135deg, #ff4d4f, #ff3333);
}

.legend-text {
  color: rgba(160, 208, 255, 0.8);
  font-size: 12px;
}

/* 预警列表 */
.alert-list {
  display: flex;
  flex-direction: column;
  gap: 12px;
  margin-bottom: 20px;
}

.alert-item {
  display: grid;
  grid-template-columns: 40px 1fr 100px;
  gap: 15px;
  align-items: center;
  padding: 15px;
  background: rgba(0, 30, 60, 0.4);
  border-radius: 8px;
  border: 1px solid rgba(0, 150, 255, 0.2);
  transition: all 0.3s;
}

.alert-item:hover {
  transform: translateY(-2px);
  border-color: rgba(0, 200, 255, 0.4);
}

.alert-item.high {
  border-left: 4px solid #ff4d4f;
}

.alert-item.medium {
  border-left: 4px solid #ffaa00;
}

.alert-item.low {
  border-left: 4px solid #1890ff;
}

.alert-icon {
  width: 32px;
  height: 32px;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 16px;
}

.alert-item.high .alert-icon {
  background: rgba(255, 77, 79, 0.2);
  color: #ff4d4f;
}

.alert-item.medium .alert-icon {
  background: rgba(255, 170, 0, 0.2);
  color: #ffaa00;
}

.alert-item.low .alert-icon {
  background: rgba(24, 144, 255, 0.2);
  color: #1890ff;
}

.alert-content {
  flex: 1;
}

.alert-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 8px;
}

.alert-title {
  color: #e0f7ff;
  font-size: 14px;
  font-weight: 600;
}

.alert-time {
  color: rgba(160, 208, 255, 0.6);
  font-size: 11px;
}

.alert-details {
  display: flex;
  gap: 15px;
  margin-bottom: 8px;
}

.alert-location,
.alert-type {
  font-size: 12px;
  color: rgba(160, 208, 255, 0.8);
}

.alert-actions {
  display: flex;
  gap: 8px;
  justify-content: flex-end;
}

.alert-summary {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 15px;
  padding: 15px;
  background: rgba(0, 40, 80, 0.4);
  border-radius: 8px;
}

.summary-item {
  display: flex;
  flex-direction: column;
  align-items: center;
}

.summary-label {
  color: rgba(160, 208, 255, 0.8);
  font-size: 12px;
  margin-bottom: 4px;
}

.summary-value {
  font-size: 16px;
  font-weight: 700;
}

.summary-value.warning {
  color: #ffaa00;
}

.summary-value.primary {
  color: #1890ff;
}

.summary-value.success {
  color: #00ff88;
}

/* 趋势图表 */
.trend-chart {
  background: linear-gradient(135deg, rgba(0, 30, 60, 0.5), rgba(0, 20, 40, 0.7));
  border-radius: 12px;
  padding: 20px;
  min-height: 400px;
  display: flex;
  flex-direction: column;
}

.chart-header {
  display: flex;
  justify-content: space-between;
  align-items: flex-start;
  margin-bottom: 20px;
  flex-wrap: wrap;
  gap: 10px;
}

.chart-title {
  color: #00ffff;
  font-size: 16px;
  font-weight: 600;
  flex-shrink: 0;
}


.chart-stats {
  display: flex;
  gap: 15px;
  flex-wrap: nowrap; 
  align-items: center;
    overflow: hidden; 
}

.chart-stats .stat-item {
   max-width: 100%; 
  color: rgba(160, 208, 255, 0.8);
  font-size: 12px; 
  display: flex;
  align-items: center;
}

.chart-metrics {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 12px;
  margin-bottom: 20px;
}

.metric-item {
  padding: 12px;
  background: rgba(0, 40, 80, 0.4);
  border-radius: 8px;
  min-width: 0;
}

.metric-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 10px;
  flex-wrap: wrap;
  gap: 5px;
}

.metric-name {
  color: #e0f7ff;
  font-size: 14px;
  font-weight: 600;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

.metric-value {
  color: #00ffff;
  font-size: 14px;
  font-weight: 700;
  white-space: nowrap;
  flex-shrink: 0;
}

.metric-progress {
  height: 8px;
  background: rgba(0, 40, 80, 0.6);
  border-radius: 4px;
  overflow: hidden;
  width: 100%;
}

.progress-bar {
  height: 100%;
  border-radius: 4px;
  transition: width 1s ease;
  min-width: 5px;
}

.progress-bar.excellent {
  background: linear-gradient(90deg, #00ff88, #00cc66);
}

.progress-bar.good {
  background: linear-gradient(90deg, #1890ff, #36cfc9);
}

.progress-bar.warning {
  background: linear-gradient(90deg, #ffaa00, #ffcc00);
}

.progress-bar.danger {
  background: linear-gradient(90deg, #ff4d4f, #ff6666);
}

.chart-visualization {
  height: 150px;
  position: relative;
  background: rgba(0, 20, 40, 0.6);
  border-radius: 8px;
  padding: 15px;
  margin-top: auto;
}

.trend-lines {
  position: relative;
  height: 100%;
  width: 100%;
}

.trend-line {
  position: absolute;
  height: 4px;
  border-radius: 2px;
  top: 30px;
  transition: width 1s ease;
  animation: slideIn 1s ease;
  min-width: 20px;
}

.trend-line.oxygen {
  background: linear-gradient(90deg, #1890ff, #36cfc9);
  box-shadow: 0 0 10px rgba(24, 144, 255, 0.5);
}

.trend-line.ph {
  background: linear-gradient(90deg, #00ff88, #00cc66);
  box-shadow: 0 0 10px rgba(0, 255, 136, 0.5);
  top: 60px;
}

.trend-line.ammonia {
  background: linear-gradient(90deg, #ff4d4f, #ff6666);
  box-shadow: 0 0 10px rgba(255, 77, 79, 0.5);
  top: 90px;
}

.line-label {
  position: absolute;
  right: -40px;
  top: -8px;
  color: #fff;
  font-size: 11px;
  white-space: nowrap;
}

/* 系统状态 */
.system-status {
  background: linear-gradient(135deg, rgba(0, 30, 60, 0.5), rgba(0, 20, 40, 0.7));
  border-radius: 12px;
  padding: 20px;
}

.status-grid {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 15px;
  margin-bottom: 20px;
}

.status-item {
  padding: 15px;
  background: rgba(0, 40, 80, 0.4);
  border-radius: 8px;
  border: 1px solid rgba(0, 150, 255, 0.2);
}

.status-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 10px;
}

.status-label {
  color: rgba(160, 208, 255, 0.8);
  font-size: 12px;
}

.status-value {
  color: #e0f7ff;
  font-size: 14px;
  font-weight: 600;
}

.status-gauge {
  height: 8px;
  background: rgba(0, 40, 80, 0.6);
  border-radius: 4px;
  margin-bottom: 10px;
  position: relative;
  overflow: hidden;
}

.gauge-background {
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
}

.gauge-fill {
  position: absolute;
  top: 0;
  left: 0;
  height: 100%;
  border-radius: 4px;
  transition: width 1s ease;
  position: relative;
}

.gauge-fill.success {
  background: linear-gradient(90deg, #00ff88, #00cc66);
}

.gauge-fill.warning {
  background: linear-gradient(90deg, #ffaa00, #ffcc00);
}

.gauge-fill.normal {
  background: linear-gradient(90deg, #1890ff, #36cfc9);
}

.gauge-value {
  position: absolute;
  right: -35px;
  top: -2px;
  color: #fff;
  font-size: 10px;
  font-weight: 600;
}

.status-trend {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.trend-label {
  color: rgba(160, 208, 255, 0.6);
  font-size: 10px;
}

.trend-value {
  font-size: 11px;
  font-weight: 600;
}

.trend-value.positive {
  color: #00ff88;
}

.trend-value.negative {
  color: #ff4d4f;
}

.trend-value.warning {
  color: #ffaa00;
}

.status-summary {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 15px;
}

.summary-card {
  display: flex;
  gap: 12px;
  padding: 12px;
  background: rgba(0, 30, 60, 0.4);
  border-radius: 8px;
  border: 1px solid rgba(0, 150, 255, 0.2);
}

.summary-icon {
  font-size: 24px;
  width: 40px;
  height: 40px;
  display: flex;
  align-items: center;
  justify-content: center;
  background: rgba(0, 100, 200, 0.2);
  border-radius: 8px;
  flex-shrink: 0;
}

.summary-content {
  flex: 1;
}

.summary-title {
  color: rgba(160, 208, 255, 0.8);
  font-size: 11px;
  margin-bottom: 2px;
}

.summary-value {
  color: #00ffff;
  font-size: 16px;
  font-weight: 700;
  margin-bottom: 2px;
}

.summary-subtitle {
  color: rgba(160, 208, 255, 0.6);
  font-size: 10px;
}

/* 数据概览 */
.data-overview {
  background: linear-gradient(135deg, rgba(0, 30, 60, 0.5), rgba(0, 20, 40, 0.7));
  border-radius: 12px;
  padding: 20px;
}

.overview-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
}

.overview-title {
  color: #00ffff;
  font-size: 16px;
  font-weight: 600;
}

.overview-time {
  color: rgba(160, 208, 255, 0.7);
  font-size: 12px;
}

.overview-grid {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 15px;
  margin-bottom: 20px;
}

.overview-item {
  display: flex;
  gap: 12px;
  padding: 15px;
  background: rgba(0, 40, 80, 0.4);
  border-radius: 8px;
  border: 1px solid rgba(0, 150, 255, 0.2);
}

.overview-icon {
  font-size: 24px;
  width: 40px;
  height: 40px;
  display: flex;
  align-items: center;
  justify-content: center;
  background: rgba(0, 100, 200, 0.2);
  border-radius: 8px;
  flex-shrink: 0;
}

.overview-content {
  flex: 1;
}

.overview-value {
  color: #e0f7ff;
  font-size: 20px;
  font-weight: 700;
  margin-bottom: 4px;
}

.overview-label {
  color: rgba(160, 208, 255, 0.8);
  font-size: 12px;
  margin-bottom: 4px;
}

.overview-progress {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.progress-item {
  display: grid;
  grid-template-columns: 100px 1fr 50px;
  gap: 15px;
  align-items: center;
}

.progress-label {
  color: rgba(160, 208, 255, 0.8);
  font-size: 12px;
  text-align: right;
}

.progress-bar {
  height: 8px;
  background: rgba(0, 40, 80, 0.6);
  border-radius: 4px;
  overflow: hidden;
}

.progress-fill {
  height: 100%;
  background: linear-gradient(90deg, #00a8e8, #00ffff);
  border-radius: 4px;
  transition: width 1s ease;
}

.progress-value {
  color: #00ffff;
  font-size: 14px;
  font-weight: 600;
  text-align: right;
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
  align-items: center;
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

/* 确保卡片自适应 */
.stat-item {
  min-width: 0; /* 防止内容溢出 */
  overflow: hidden; /* 防止内容溢出 */
  width: 100%; /* 确保卡片占满网格单元 */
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

@keyframes slideIn {
  from {
    width: 0;
  }
}

/* 响应式调整 */
@media (max-width: 1400px) {
   .stats-grid {
    grid-template-columns: repeat(3, 1fr); /* 2个卡片一行 */
  }
}
@media (max-width: 1200px) {
  .stats-grid {
    grid-template-columns: repeat(3, 1fr); /* 2个卡片一行 */
  }

  .dashboard-grid {
    grid-template-columns: 1fr;
  }

  .overview-grid {
    grid-template-columns: 1fr;
  }

  .status-grid {
    grid-template-columns: 1fr;
  }

  .status-summary {
    grid-template-columns: repeat(2, 1fr);
  }

  .panel-controls {
    grid-template-columns: repeat(2, 1fr);
  }
}

@media (max-width: 768px) {
  .stats-grid {
    grid-template-columns: repeat(3, 1fr); /* 中等大屏：3个卡片一行 */
  }

  .page-header {
    flex-direction: column;
    gap: 15px;
  }

  .header-actions {
    width: 100%;
    flex-direction: column;
    align-items: stretch;
  }

  .alert-summary {
    grid-template-columns: repeat(2, 1fr);
  }

  .map-legend .legend-items {
    flex-direction: column;
    gap: 10px;
  }

  .progress-item {
    grid-template-columns: 1fr;
    gap: 8px;
  }

  .panel-controls {
    grid-template-columns: 1fr;
  }
}

@media (max-width: 480px) {
    .stats-grid {
    grid-template-columns: repeat(3, 1fr); /* 中等大屏：3个卡片一行 */
  }
  .alert-summary {
    grid-template-columns: 1fr;
  }

  .status-summary {
    grid-template-columns: 1fr;
  }

  .alert-item {
    grid-template-columns: 1fr;
    gap: 10px;
  }

  .alert-actions {
    justify-content: flex-start;
  }
}

/* =========== 页面标题区域响应式修复 =========== */
.page-header {
  display: flex;
  justify-content: space-between;
  align-items: flex-start;
  flex-wrap: wrap;
  gap: 20px;
  margin-bottom: 24px;
  transition: all 0.3s ease;
  width: 100%;
}

.header-content {
  flex: 1;
  min-width: 300px; /* 最小宽度防止挤压 */
  max-width: calc(100% - 400px); /* 最大宽度为操作区域留空间 */
}

.page-title {
  color: #00ffff;
  font-size: clamp(20px, 2.5vw, 28px); /* 使用clamp实现动态字体大小 */
  font-weight: 700;
  margin: 0 0 8px 0;
  text-shadow: 0 2px 10px rgba(0, 255, 255, 0.3);
  line-height: 1.2;
  word-break: break-word; /* 允许单词换行 */
  overflow-wrap: break-word; /* 防止长单词溢出 */
}

.page-subtitle {
  color: rgba(160, 208, 255, 0.8);
  font-size: clamp(12px, 1.2vw, 14px); /* 使用clamp实现动态字体大小 */
  margin: 0;
  line-height: 1.5;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
  text-overflow: ellipsis;
  max-width: 100%;
}

.header-actions {
  display: flex;
  gap: 10px;
  align-items: center;
  flex-wrap: wrap;
  min-width: 350px;
  max-width: 100%;
}

/* 响应式适配 */
@media (max-width: 1400px) {
    .chart-header {
    flex-wrap: wrap; /* 小屏幕允许换行 */
    gap: 10px;
  }
  .header-content {
    max-width: calc(100% - 350px);
  }
   .chart-metrics {
    grid-template-columns: 1fr;
  }
  
  .metric-header {
    flex-direction: column;
    align-items: flex-start;
    gap: 5px;
  }
  
  .metric-value {
    font-size: 13px;
  }
}

@media (max-width: 1200px) {
   .trend-chart {
    min-height: 350px;
  }
  
  .chart-visualization {
    height: 120px;
  }
  
  .trend-line {
    top: 25px;
    height: 3px;
  }
  
  .trend-line.ph {
    top: 50px;
  }
  
  .trend-line.ammonia {
    top: 75px;
  }
  .page-header {
    flex-direction: column;
    gap: 15px;
  }
  
  .header-content {
    max-width: 100%;
    min-width: 100%;
  }
  
  .header-actions {
    min-width: 100%;
    justify-content: flex-start;
  }
  
  .page-title {
    font-size: 24px;
  }
  
  .page-subtitle {
    font-size: 13px;
  }
}

@media (max-width: 992px) {
  .page-title {
    font-size: 22px;
  }
   .chart-header {
    flex-direction: column;
    align-items: flex-start;
    gap: 10px;
  }
  
  .chart-stats {
    justify-content: flex-start;
  }
  
  .trend-chart {
    padding: 15px;
  }
  
  .metric-item {
    padding: 10px;
  }
}

@media (max-width: 768px) {
    .chart-header {
    flex-wrap: wrap; /* 小屏幕允许换行 */
    gap: 10px;
  }
  
  .chart-stats {
    width: 100%;
    justify-content: flex-start;
  }
    .chart-metrics {
    grid-template-columns: repeat(2, 1fr);
  }
  
  .chart-visualization {
    height: 100px;
    padding: 10px;
  }
  
  .trend-line {
    top: 20px;
  }
  
  .trend-line.ph {
    top: 40px;
  }
  
  .trend-line.ammonia {
    top: 60px;
  }
  
  .line-label {
    font-size: 10px;
    right: -30px;
  }
  .header-actions {
    flex-direction: column;
    align-items: stretch;
  }
  
  .header-actions .el-date-picker,
  .header-actions .el-button {
    width: 100% !important;
  }
  
  .header-actions .el-date-picker {
    margin-bottom: 8px;
  }
  
  .page-title {
    font-size: 20px;
  }
  
  .page-subtitle {
    font-size: 11px;
  }
}

@media (max-width: 480px) {
    .chart-stats {
    flex-direction: column; /* 超小屏幕垂直排列 */
    align-items: flex-start;
    gap: 5px;
  }
  .page-title {
    font-size: 18px;
  }
  
}
</style>