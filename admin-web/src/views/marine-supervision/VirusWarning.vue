<template>
  <div class="virus-warning-container">
    <!-- 页面标题 -->
    <div class="page-header">
      <h2>{{ $route.meta.title }}</h2>
      <div class="header-actions">
        <el-button 
          type="primary" 
          @click="refreshData"
        >
          <el-icon><Refresh /></el-icon>
          刷新数据
        </el-button>
        <el-dropdown>
          <span class="el-dropdown-link">
            {{ userInfo.username }}
            <el-icon class="el-icon--right"><ArrowDown /></el-icon>
          </span>
          <template #dropdown>
            <el-dropdown-menu>
              <el-dropdown-item>
                <el-icon><InfoFilled /></el-icon>
                个人信息
              </el-dropdown-item>
              <el-dropdown-item>
                <el-icon><Setting /></el-icon>
                系统设置
              </el-dropdown-item>
              <el-dropdown-item divided>
                <el-icon><SwitchButton /></el-icon>
                退出登录
              </el-dropdown-item>
            </el-dropdown-menu>
          </template>
        </el-dropdown>
      </div>
    </div>
    
    <!-- 导航标签页 -->
    <div class="nav-tabs">
      <el-tabs v-model:active-name="activeTab" type="card">
        <el-tab-pane label="病毒监测" name="virus" />
        <el-tab-pane label="环境监测" name="environment" />
        <el-tab-pane label="预警信息" name="warning" />
      </el-tabs>
    </div>
    
    <!-- 主要内容区域 -->
    <div class="main-content">
      <!-- 病毒监测模块 -->
      <div v-if="activeTab === 'virus'" class="virus-section">
        <!-- 筛选条件 -->
        <el-card class="filter-card">
          <el-form :inline="true" class="filter-form">
            <el-form-item label="监测区域">
              <el-select v-model="filterForm.area" placeholder="请选择监测区域">
                <el-option label="区域A" value="areaA" />
                <el-option label="区域B" value="areaB" />
                <el-option label="区域C" value="areaC" />
                <el-option label="区域D" value="areaD" />
              </el-select>
            </el-form-item>
            
            <el-form-item>
              <el-button type="primary" @click="handleQuery">查询</el-button>
              <el-button @click="handleReset">重置</el-button>
            </el-form-item>
          </el-form>
        </el-card>
        
        <!-- 病毒核心指标 -->
        <div class="metrics-section">
          <el-card class="metrics-card">
            <div class="metrics-content">
              <div class="metric-item" v-for="(metric, index) in virusMetrics" :key="index">
                <div class="metric-value" :class="metric.status">
                  {{ metric.value }}
                </div>
                <div class="metric-label">{{ metric.name }}</div>
                <div class="metric-unit">{{ metric.unit }}</div>
              </div>
            </div>
          </el-card>
        </div>
        
        <!-- 病毒种类分布统计图表 -->
        <div class="visualization-section">
          <div class="row">
            <div class="col-6">
              <el-card class="chart-card">
                <template #header>
                  <div class="card-header">
                    <span>病毒种类分布统计</span>
                  </div>
                </template>
                <div class="chart-container">
                  <div id="virusDistributionChart" ref="virusDistributionChartRef"></div>
                </div>
              </el-card>
            </div>
            
            <!-- 病毒实时传播趋势曲线图 -->
            <div class="col-6">
              <el-card class="chart-card">
                <template #header>
                  <div class="card-header">
                    <span>病毒实时传播趋势</span>
                  </div>
                </template>
                <div class="chart-container">
                  <div id="virusTrendChart" ref="virusTrendChartRef"></div>
                </div>
              </el-card>
            </div>
          </div>
        </div>
        
        <!-- 高风险区域热力图 -->
        <div class="heatmap-section">
          <el-card class="chart-card">
            <template #header>
              <div class="card-header">
                <span>高风险区域热力图</span>
              </div>
            </template>
            <div class="chart-container">
              <div id="riskHeatmapChart" ref="riskHeatmapChartRef"></div>
            </div>
          </el-card>
        </div>
      </div>
      
      <!-- 环境监测模块 -->
      <div v-if="activeTab === 'environment'" class="environment-section">
        <!-- 环境指标实时监测仪表盘 -->
        <div class="metrics-section">
          <el-card class="metrics-card">
            <div class="metrics-content">
              <div class="metric-item" v-for="(metric, index) in environmentMetrics" :key="index">
                <div class="metric-value" :class="metric.status">
                  {{ metric.value }}
                </div>
                <div class="metric-label">{{ metric.name }}</div>
                <div class="metric-unit">{{ metric.unit }}</div>
                <div class="metric-threshold">标准范围: {{ metric.min }}-{{ metric.max }}</div>
              </div>
            </div>
          </el-card>
        </div>
        
        <!-- 环境指标趋势图表 -->
        <div class="visualization-section">
          <div class="row">
            <div class="col-6">
              <el-card class="chart-card">
                <template #header>
                  <div class="card-header">
                    <span>温度变化趋势</span>
                  </div>
                </template>
                <div class="chart-container">
                  <div id="temperatureChart" ref="temperatureChartRef"></div>
                </div>
              </el-card>
            </div>
            
            <div class="col-6">
              <el-card class="chart-card">
                <template #header>
                  <div class="card-header">
                    <span>湿度变化趋势</span>
                  </div>
                </template>
                <div class="chart-container">
                  <div id="humidityChart" ref="humidityChartRef"></div>
                </div>
              </el-card>
            </div>
          </div>
          
          <div class="row">
            <div class="col-6">
              <el-card class="chart-card">
                <template #header>
                  <div class="card-header">
                    <span>空气质量指数</span>
                  </div>
                </template>
                <div class="chart-container">
                  <div id="aqiChart" ref="aqiChartRef"></div>
                </div>
              </el-card>
            </div>
          </div>
        </div>
      </div>
      
      <!-- 预警信息模块 -->
      <div v-if="activeTab === 'warning'" class="warning-section">
        <!-- 预警等级显示 -->
        <div class="warning-level-section">
          <el-card class="warning-level-card">
            <div class="warning-level-content">
              <div class="warning-level-item" v-for="(level, index) in warningLevels" :key="index">
                <div class="warning-icon" :class="level.level">{{ level.icon }}</div>
                <div class="warning-info">
                  <div class="warning-title">{{ level.title }}</div>
                  <div class="warning-description">{{ level.description }}</div>
                </div>
              </div>
            </div>
          </el-card>
        </div>
        
        <!-- 预警信息列表 -->
        <div class="warning-list-section">
          <el-card class="warning-list-card">
            <template #header>
              <div class="card-header">
                <span>最新预警信息</span>
                <el-button type="primary" size="small"><el-icon><Plus /></el-icon>新增预警</el-button>
              </div>
            </template>
            <el-timeline>
              <el-timeline-item 
                v-for="(warning, index) in warningList" 
                :key="index"
                :timestamp="warning.time"
                :type="warning.type"
                :color="getWarningColor(warning.type)"
              >
                <el-card>
                  <h4>{{ warning.title }}</h4>
                  <p>{{ warning.content }}</p>
                  <div class="warning-actions">
                    <el-tag :type="warning.type" size="small">{{ warning.severity }}</el-tag>
                    <el-button size="small" type="primary"><el-icon><Eye /></el-icon>查看详情</el-button>
                  </div>
                </el-card>
              </el-timeline-item>
            </el-timeline>
          </el-card>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, onBeforeUnmount } from 'vue'
import * as echarts from 'echarts'
import request from '@/utils/request'
import { ElMessage } from 'element-plus'
import { Refresh, ArrowDown, InfoFilled, Setting, SwitchButton, Plus, Eye } from '@element-plus/icons-vue'

// 当前激活的标签页
const activeTab = ref('virus')

// 用户信息
const userInfo = ref(JSON.parse(localStorage.getItem('userInfo')) || { username: 'admin' })

// 筛选条件
const filterForm = reactive({
  area: '',
  dateRange: []
})

// 病毒核心指标
const virusMetrics = reactive([
  { name: '总检测样本数', value: 12568, unit: '份', status: 'normal' },
  { name: '阳性样本数', value: 89, unit: '份', status: 'danger' },
  { name: '阳性率', value: '0.71%', unit: '', status: 'warning' },
  { name: '活跃病毒种类', value: 12, unit: '种', status: 'normal' }
])

// 环境指标
const environmentMetrics = reactive([
  { name: '温度', value: 25.6, unit: '℃', min: 15, max: 35, status: 'normal' },
  { name: '湿度', value: 65.2, unit: '%', min: 30, max: 80, status: 'normal' },
  { name: '空气质量指数', value: 78, unit: '', min: 0, max: 100, status: 'normal' },
  { name: 'PM2.5', value: 28, unit: 'μg/m³', min: 0, max: 75, status: 'normal' },
  { name: '风速', value: 3.2, unit: 'm/s', min: 0, max: 10, status: 'normal' },
  { name: '气压', value: 1013.5, unit: 'hPa', min: 980, max: 1030, status: 'normal' }
])

// 预警等级
const warningLevels = reactive([
  { level: 'danger', icon: '⚠️', title: '红色预警', description: '疫情传播风险极高，需采取紧急防控措施' },
  { level: 'warning', icon: '⚠️', title: '橙色预警', description: '疫情传播风险较高，需加强防控措施' },
  { level: 'info', icon: '⚠️', title: '黄色预警', description: '疫情传播风险中等，需保持警惕' },
  { level: 'success', icon: '✅', title: '绿色预警', description: '疫情传播风险较低，可正常活动' }
])

// 预警信息列表
const warningList = reactive([
  { id: 1, title: '新型冠状病毒传播预警', content: '监测到区域A新型冠状病毒阳性样本数量增加，建议加强防护措施', time: '2026-01-14 14:30:00', type: 'danger', severity: '严重' },
  { id: 2, title: '流感病毒活跃预警', content: '区域B流感病毒检测阳性率上升，建议接种流感疫苗', time: '2026-01-14 10:15:00', type: 'warning', severity: '警告' },
  { id: 3, title: '环境监测预警', content: '区域C空气质量指数接近警戒线，敏感人群减少户外活动', time: '2026-01-14 08:45:00', type: 'info', severity: '提示' }
])

// 图表引用
const virusDistributionChartRef = ref(null)
const virusTrendChartRef = ref(null)
const riskHeatmapChartRef = ref(null)
const temperatureChartRef = ref(null)
const humidityChartRef = ref(null)
const aqiChartRef = ref(null)

// 图表实例
let virusDistributionChart = null
let virusTrendChart = null
let riskHeatmapChart = null
let temperatureChart = null
let humidityChart = null
let aqiChart = null

// 数据自动刷新定时器
let refreshTimer = null

// 初始化
onMounted(() => {
  // 初始化数据
  initData()
  // 初始化图表
  initCharts()
  // 启动实时数据更新
  startRealtimeUpdate()
})

// 组件销毁前清理
onBeforeUnmount(() => {
  // 销毁图表实例
  virusDistributionChart?.dispose()
  virusTrendChart?.dispose()
  riskHeatmapChart?.dispose()
  temperatureChart?.dispose()
  humidityChart?.dispose()
  aqiChart?.dispose()
  // 清除定时器
  if (refreshTimer) {
    clearInterval(refreshTimer)
  }
})

// 初始化数据
const initData = async () => {
  try {
    // 模拟从API获取数据
    await getVirusData()
    await getEnvironmentData()
    await getWarningData()
    ElMessage.success('数据加载成功')
  } catch (error) {
    console.error('初始化数据失败:', error)
    ElMessage.error('数据加载失败，请稍后重试')
  }
}

// 获取病毒数据
const getVirusData = async () => {
  try {
    // 模拟API请求
    virusMetrics.value = [
      { name: '新型冠状病毒', value: 35, status: 'normal' },
      { name: '流感病毒', value: 25, status: 'warning' },
      { name: '登革热病毒', value: 15, status: 'normal' },
      { name: '诺如病毒', value: 10, status: 'normal' },
      { name: '其他病毒', value: 15, status: 'normal' }
    ]
    console.log('获取病毒数据成功')
  } catch (error) {
    console.error('获取病毒数据失败:', error)
    throw error
  }
}

// 获取环境数据
const getEnvironmentData = async () => {
  try {
    // 模拟API请求
    environmentMetrics.value = [
      { name: '温度', value: 22.5, unit: '°C', status: 'normal' },
      { name: '湿度', value: 65, unit: '%', status: 'normal' },
      { name: '气压', value: 1013.2, unit: 'hPa', status: 'normal' },
      { name: '风力', value: 3, unit: '级', status: 'normal' }
    ]
    console.log('获取环境数据成功')
  } catch (error) {
    console.error('获取环境数据失败:', error)
    throw error
  }
}

// 获取预警数据
const getWarningData = async () => {
  try {
    // 模拟API请求
    warningList.value = [
      { id: 1, title: '流感病毒监测预警', content: '近期流感病毒活跃度上升，请加强防护措施', level: '中级', status: '未处理', time: new Date().toLocaleString() },
      { id: 2, title: '诺如病毒传播预警', content: '诺如病毒在部分区域有传播迹象，请注意卫生', level: '低级', status: '已处理', time: new Date().toLocaleString() },
      { id: 3, title: '登革热病毒防控提醒', content: '当前为登革热高发季节，请注意防蚊灭蚊', level: '低级', status: '已处理', time: new Date().toLocaleString() }
    ]
    console.log('获取预警数据成功')
  } catch (error) {
    console.error('获取预警数据失败:', error)
    throw error
  }
}

// 初始化图表
const initCharts = () => {
  // 病毒种类分布统计图表
  if (virusDistributionChartRef.value) {
    virusDistributionChart = echarts.init(virusDistributionChartRef.value)
    virusDistributionChart.setOption({
      title: { text: '病毒种类分布', left: 'center' },
      tooltip: { trigger: 'item' },
      legend: { orient: 'vertical', left: 'left' },
      series: [
        {
          name: '病毒种类',
          type: 'pie',
          radius: '70%',
          center: ['50%', '60%'],
          data: [
            { value: 35, name: '新型冠状病毒' },
            { value: 25, name: '流感病毒' },
            { value: 15, name: '登革热病毒' },
            { value: 10, name: '诺如病毒' },
            { value: 15, name: '其他病毒' }
          ],
          emphasis: {
            itemStyle: {
              shadowBlur: 10,
              shadowOffsetX: 0,
              shadowColor: 'rgba(0, 0, 0, 0.5)'
            }
          }
        }
      ]
    })
  }
  
  // 病毒实时传播趋势曲线图
  if (virusTrendChartRef.value) {
    virusTrendChart = echarts.init(virusTrendChartRef.value)
    
    // 模拟最近7天的数据
    const dates = []
    const positiveCases = []
    const activeCases = []
    
    const now = new Date()
    for (let i = 6; i >= 0; i--) {
      const date = new Date(now.getTime() - i * 24 * 60 * 60 * 1000)
      dates.push(date.getMonth() + 1 + '/' + date.getDate())
      positiveCases.push(Math.floor(Math.random() * 50) + 5)
      activeCases.push(Math.floor(Math.random() * 200) + 50)
    }
    
    virusTrendChart.setOption({
      title: { text: '病毒传播趋势', left: 'center' },
      tooltip: { trigger: 'axis' },
      legend: { data: ['阳性病例数', '活跃病例数'], top: 30 },
      grid: { left: '3%', right: '4%', bottom: '3%', containLabel: true },
      xAxis: { type: 'category', data: dates },
      yAxis: { type: 'value', name: '病例数' },
      series: [
        { 
          name: '阳性病例数', 
          type: 'line', 
          data: positiveCases, 
          smooth: true, 
          lineStyle: { color: '#ff4d4f' },
          areaStyle: { color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [{ offset: 0, color: 'rgba(255, 77, 79, 0.3)' }, { offset: 1, color: 'rgba(255, 77, 79, 0.1)' }]) }
        },
        { 
          name: '活跃病例数', 
          type: 'line', 
          data: activeCases, 
          smooth: true, 
          lineStyle: { color: '#1890ff' },
          areaStyle: { color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [{ offset: 0, color: 'rgba(24, 144, 255, 0.3)' }, { offset: 1, color: 'rgba(24, 144, 255, 0.1)' }]) }
        }
      ]
    })
  }
  
  // 高风险区域热力图
  if (riskHeatmapChartRef.value) {
    riskHeatmapChart = echarts.init(riskHeatmapChartRef.value)
    
    // 模拟热力图数据
    const heatmapData = []
    for (let i = 0; i < 20; i++) {
      const region = i + 1
      const riskLevel = Math.floor(Math.random() * 100)
      heatmapData.push([region, 1, riskLevel])
    }
    
    riskHeatmapChart.setOption({
      title: { text: '区域风险热力图', left: 'center' },
      tooltip: {
        position: 'top',
        formatter: function (params) {
          return '区域' + params.data[0] + ': 风险指数 ' + params.data[2]
        }
      },
      grid: { height: '60%', top: '10%' },
      xAxis: {
        type: 'category',
        data: ['区域1', '区域2', '区域3', '区域4', '区域5', '区域6', '区域7', '区域8', '区域9', '区域10', '区域11', '区域12', '区域13', '区域14', '区域15', '区域16', '区域17', '区域18', '区域19', '区域20'],
        splitArea: { show: true }
      },
      yAxis: { type: 'category', data: ['风险指数'], splitArea: { show: true } },
      visualMap: {
        min: 0,
        max: 100,
        calculable: true,
        orient: 'horizontal',
        left: 'center',
        bottom: '15%',
        inRange: {
          color: ['#109618', '#ff9900', '#dc3912']
        }
      },
      series: [
        {
          name: '风险指数',
          type: 'heatmap',
          data: heatmapData,
          label: {
            show: true
          },
          emphasis: {
            itemStyle: {
              shadowBlur: 10,
              shadowColor: 'rgba(0, 0, 0, 0.5)'
            }
          }
        }
      ]
    })
  }
  
  // 温度变化趋势图
  if (temperatureChartRef.value) {
    temperatureChart = echarts.init(temperatureChartRef.value)
    
    // 模拟最近12小时的数据
    const hours = []
    const temperatureData = []
    
    const now = new Date()
    for (let i = 11; i >= 0; i--) {
      const hour = new Date(now.getTime() - i * 60 * 60 * 1000)
      hours.push(hour.getHours() + ':00')
      temperatureData.push(22 + Math.random() * 6)
    }
    
    temperatureChart.setOption({
      title: { text: '温度变化趋势', left: 'center' },
      tooltip: { trigger: 'axis' },
      grid: { left: '3%', right: '4%', bottom: '3%', containLabel: true },
      xAxis: { type: 'category', data: hours },
      yAxis: { type: 'value', name: '℃' },
      series: [
        {
          name: '温度',
          type: 'line',
          data: temperatureData,
          smooth: true,
          lineStyle: { color: '#ff4d4f' },
          areaStyle: { color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [{ offset: 0, color: 'rgba(255, 77, 79, 0.3)' }, { offset: 1, color: 'rgba(255, 77, 79, 0.1)' }]) }
        }
      ]
    })
  }
  
  // 湿度变化趋势图
  if (humidityChartRef.value) {
    humidityChart = echarts.init(humidityChartRef.value)
    
    // 模拟最近12小时的数据
    const hours = []
    const humidityData = []
    
    const now = new Date()
    for (let i = 11; i >= 0; i--) {
      const hour = new Date(now.getTime() - i * 60 * 60 * 1000)
      hours.push(hour.getHours() + ':00')
      humidityData.push(50 + Math.random() * 30)
    }
    
    humidityChart.setOption({
      title: { text: '湿度变化趋势', left: 'center' },
      tooltip: { trigger: 'axis' },
      grid: { left: '3%', right: '4%', bottom: '3%', containLabel: true },
      xAxis: { type: 'category', data: hours },
      yAxis: { type: 'value', name: '%' },
      series: [
        {
          name: '湿度',
          type: 'line',
          data: humidityData,
          smooth: true,
          lineStyle: { color: '#1890ff' },
          areaStyle: { color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [{ offset: 0, color: 'rgba(24, 144, 255, 0.3)' }, { offset: 1, color: 'rgba(24, 144, 255, 0.1)' }]) }
        }
      ]
    })
  }
  
  // 空气质量指数趋势图
  if (aqiChartRef.value) {
    aqiChart = echarts.init(aqiChartRef.value)
    
    // 模拟最近12小时的数据
    const hours = []
    const aqiData = []
    
    const now = new Date()
    for (let i = 11; i >= 0; i--) {
      const hour = new Date(now.getTime() - i * 60 * 60 * 1000)
      hours.push(hour.getHours() + ':00')
      aqiData.push(50 + Math.random() * 60)
    }
    
    aqiChart.setOption({
      title: { text: '空气质量指数变化', left: 'center' },
      tooltip: { trigger: 'axis' },
      grid: { left: '3%', right: '4%', bottom: '3%', containLabel: true },
      xAxis: { type: 'category', data: hours },
      yAxis: {
        type: 'value', 
        name: 'AQI',
        axisLabel: {
          formatter: '{value}'
        },
        splitArea: {
          show: true,
          areaStyle: {
            color: ['rgba(10, 180, 10, 0.1)', 'rgba(255, 200, 0, 0.1)', 'rgba(255, 100, 100, 0.1)']
          }
        },
        axisLine: {
          lineStyle: {
            color: '#999'
          }
        },
        splitLine: {
          show: true,
          lineStyle: {
            type: 'dashed'
          }
        }
      },
      series: [
        {
          name: 'AQI',
          type: 'line',
          data: aqiData,
          smooth: true,
          lineStyle: { color: '#faad14' },
          areaStyle: { color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [{ offset: 0, color: 'rgba(250, 173, 20, 0.3)' }, { offset: 1, color: 'rgba(250, 173, 20, 0.1)' }]) }
        }
      ]
    })
  }
  
  // 监听窗口大小变化
  window.addEventListener('resize', () => {
    virusDistributionChart?.resize()
    virusTrendChart?.resize()
    riskHeatmapChart?.resize()
    temperatureChart?.resize()
    humidityChart?.resize()
    aqiChart?.resize()
  })
}

// 刷新数据
const refreshData = async () => {
  try {
    await initData()
    ElMessage.success('数据刷新成功')
  } catch (error) {
    ElMessage.error('数据刷新失败，请稍后重试')
  }
}

// 启动实时数据更新
const startRealtimeUpdate = () => {
  // 每5分钟刷新一次数据
  refreshTimer = setInterval(async () => {
    try {
      await getVirusData()
      await getEnvironmentData()
      await getWarningData()
      // 更新图表数据
      updateCharts()
    } catch (error) {
      console.error('实时数据更新失败:', error)
    }
  }, 5 * 60 * 1000)
}

// 更新图表数据
const updateCharts = () => {
  // 更新病毒传播趋势图
  if (virusTrendChart) {
    const option = virusTrendChart.getOption()
    const lastDate = option.xAxis[0].data[option.xAxis[0].data.length - 1]
    const now = new Date()
    const currentDate = now.getMonth() + 1 + '/' + now.getDate()
    
    // 如果是新的一天，添加新的数据点
    if (currentDate !== lastDate) {
      option.xAxis[0].data.push(currentDate)
      option.xAxis[0].data.shift()
      
      // 模拟新的数据
      option.series[0].data.push(Math.floor(Math.random() * 50) + 5)
      option.series[0].data.shift()
      
      option.series[1].data.push(Math.floor(Math.random() * 200) + 50)
      option.series[1].data.shift()
      
      virusTrendChart.setOption(option)
    }
  }
  
  // 更新环境指标图表
  updateEnvironmentCharts()
}

// 更新环境指标图表
const updateEnvironmentCharts = () => {
  // 更新温度图表
  if (temperatureChart) {
    const option = temperatureChart.getOption()
    const now = new Date()
    const currentHour = now.getHours() + ':00'
    
    // 如果是新的小时，添加新的数据点
    if (option.xAxis[0].data[option.xAxis[0].data.length - 1] !== currentHour) {
      option.xAxis[0].data.push(currentHour)
      option.xAxis[0].data.shift()
      
      option.series[0].data.push(22 + Math.random() * 6)
      option.series[0].data.shift()
      
      temperatureChart.setOption(option)
    }
  }
  
  // 更新湿度图表
  if (humidityChart) {
    const option = humidityChart.getOption()
    const now = new Date()
    const currentHour = now.getHours() + ':00'
    
    // 如果是新的小时，添加新的数据点
    if (option.xAxis[0].data[option.xAxis[0].data.length - 1] !== currentHour) {
      option.xAxis[0].data.push(currentHour)
      option.xAxis[0].data.shift()
      
      option.series[0].data.push(50 + Math.random() * 30)
      option.series[0].data.shift()
      
      humidityChart.setOption(option)
    }
  }
  
  // 更新AQI图表
  if (aqiChart) {
    const option = aqiChart.getOption()
    const now = new Date()
    const currentHour = now.getHours() + ':00'
    
    // 如果是新的小时，添加新的数据点
    if (option.xAxis[0].data[option.xAxis[0].data.length - 1] !== currentHour) {
      option.xAxis[0].data.push(currentHour)
      option.xAxis[0].data.shift()
      
      option.series[0].data.push(50 + Math.random() * 60)
      option.series[0].data.shift()
      
      aqiChart.setOption(option)
    }
  }
}

// 查询操作
const handleQuery = () => {
  console.log('查询条件:', filterForm)
  ElMessage.info('查询功能已触发')
}

// 重置操作
const handleReset = () => {
  filterForm.area = ''
  filterForm.dateRange = []
  ElMessage.info('筛选条件已重置')
}

// 获取预警颜色
const getWarningColor = (type) => {
  const colorMap = {
    primary: '#1890ff',
    success: '#52c41a',
    warning: '#faad14',
    danger: '#ff4d4f',
    info: '#909399'
  }
  return colorMap[type] || '#909399'
}
</script>

<style scoped>
.virus-warning-container {
  width: 100%;
  min-height: 100vh;
  background-color: #f5f7fa;
  padding: 20px;
}

.page-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
}

.page-header h2 {
  margin: 0;
  font-size: 24px;
  color: #333;
}

.nav-tabs {
  margin-bottom: 20px;
}

.main-content {
  width: 100%;
}

.metrics-section {
  margin-bottom: 20px;
}

.metrics-card {
  margin-bottom: 20px;
}

.metrics-content {
  display: flex;
  justify-content: space-around;
  flex-wrap: wrap;
}

.metric-item {
  text-align: center;
  padding: 15px;
  width: 200px;
  border-radius: 8px;
  background-color: #fff;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
  margin-right: 20px;
  margin-bottom: 20px;
}

.metric-value {
  font-size: 32px;
  font-weight: bold;
  margin-bottom: 5px;
}

.metric-value.normal {
  color: #52c41a;
}

.metric-value.warning {
  color: #faad14;
}

.metric-value.danger {
  color: #ff4d4f;
}

.metric-label {
  font-size: 16px;
  color: #666;
  margin-bottom: 5px;
}

.metric-unit {
  font-size: 14px;
  color: #999;
  margin-bottom: 5px;
}

.metric-threshold {
  font-size: 12px;
  color: #999;
}

.visualization-section {
  margin-bottom: 20px;
}

.row {
  display: flex;
  margin-bottom: 20px;
}

.col-6 {
  width: 50%;
  padding: 0 10px;
}

.chart-card {
  height: 400px;
  display: flex;
  flex-direction: column;
}

.chart-container {
  flex: 1;
  width: 100%;
  height: calc(100% - 40px);
}

.heatmap-section {
  margin-bottom: 20px;
}

.heatmap-section .chart-card {
  height: 500px;
}

.warning-level-section {
  margin-bottom: 20px;
}

.warning-level-content {
  display: flex;
  justify-content: space-around;
  flex-wrap: wrap;
}

.warning-level-item {
  display: flex;
  align-items: center;
  padding: 15px;
  border-radius: 8px;
  background-color: #fff;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
  margin-right: 20px;
  margin-bottom: 20px;
  width: 300px;
}

.warning-icon {
  font-size: 48px;
  margin-right: 15px;
  width: 60px;
  height: 60px;
  display: flex;
  align-items: center;
  justify-content: center;
  border-radius: 50%;
  color: #fff;
}

.warning-icon.danger {
  background-color: #ff4d4f;
}

.warning-icon.warning {
  background-color: #faad14;
}

.warning-icon.info {
  background-color: #1890ff;
}

.warning-icon.success {
  background-color: #52c41a;
}

.warning-info {
  flex: 1;
}

.warning-title {
  font-size: 18px;
  font-weight: bold;
  margin-bottom: 5px;
}

.warning-description {
  font-size: 14px;
  color: #666;
}

.warning-list-section {
  margin-bottom: 20px;
}

.warning-list-card {
  margin-bottom: 20px;
}

.warning-actions {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-top: 10px;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

/* 响应式设计 */
@media (max-width: 768px) {
  .row {
    flex-direction: column;
  }
  
  .col-6 {
    width: 100%;
    padding: 0;
    margin-bottom: 20px;
  }
  
  .metric-item {
    width: calc(50% - 20px);
    margin-right: 10px;
  }
  
  .metric-value {
    font-size: 24px;
  }
  
  .warning-level-item {
    width: calc(100% - 30px);
    margin-right: 0;
  }
}

@media (max-width: 480px) {
  .virus-warning-container {
    padding: 10px;
  }
  
  .page-header {
    flex-direction: column;
    align-items: flex-start;
  }
  
  .header-actions {
    margin-top: 10px;
    width: 100%;
    display: flex;
    justify-content: space-between;
  }
  
  .metric-item {
    width: 100%;
    margin-right: 0;
  }
  
  .chart-card {
    height: 300px;
  }
  
  .heatmap-section .chart-card {
    height: 400px;
  }
}
</style>