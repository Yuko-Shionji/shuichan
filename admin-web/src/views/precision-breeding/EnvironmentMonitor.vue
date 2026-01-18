<template>
  <div class="environment-monitor-container">
    <el-card shadow="hover" class="main-card">
      <template #header>
        <div class="card-header">
          <span>{{ $route.meta.title }}</span>
          <div class="header-actions">
            <el-select v-model="selectedPond" placeholder="选择养殖池" size="small" style="width: 120px; margin-right: 10px;">
              <el-option label="养殖池1" value="pond1" />
              <el-option label="养殖池2" value="pond2" />
              <el-option label="养殖池3" value="pond3" />
            </el-select>
            <el-button type="primary" size="small" @click="refreshData">
              <el-icon><Refresh /></el-icon>
              刷新数据
            </el-button>
            <el-dropdown trigger="click">
              <el-button type="success" size="small">
                导出数据 <el-icon class="el-icon--right"><arrow-down /></el-icon>
              </el-button>
              <template #dropdown>
                <el-dropdown-menu>
                  <el-dropdown-item @click="exportAsText">文本格式</el-dropdown-item>
                  <el-dropdown-item @click="exportAsExcel">Excel格式</el-dropdown-item>
                </el-dropdown-menu>
              </template>
            </el-dropdown>
          </div>
        </div>
      </template>

      <!-- 实时监测数据概览 -->
      <div class="real-time-overview">
        <el-card shadow="hover" class="overview-card" v-for="(item, index) in environmentData" :key="index">
          <div class="overview-item">
            <div class="item-value">
              {{ item.value }}
              <span class="item-unit">{{ item.unit }}</span>
            </div>
            <div class="item-label">{{ item.name }}</div>
            <div class="item-status" :class="item.status === '正常' ? 'status-normal' : 'status-alarm'">
                <el-icon v-if="item.status === '正常'">
                  <Check />
                </el-icon>
                <el-icon v-else>
                  <Warning />
                </el-icon>
                {{ item.status }}
              </div>
          </div>
        </el-card>
      </div>

      <!-- 数据趋势图表 -->
      <div class="trend-charts">
        <el-card shadow="hover" class="chart-card">
          <template #header>
            <div class="card-title">
              <el-icon><Warning /></el-icon>
              <span>环境参数趋势</span>
              <el-select v-model="timeRange" placeholder="时间范围" size="small" style="margin-left: 10px; width: 120px;">
                <el-option label="近1小时" value="1h" />
                <el-option label="近6小时" value="6h" />
                <el-option label="近24小时" value="24h" />
                <el-option label="近7天" value="7d" />
              </el-select>
            </div>
          </template>
          <div class="chart-container">
            <div ref="temperatureChart" class="chart-item"></div>
            <div ref="phChart" class="chart-item"></div>
            <div ref="dissolvedOxygenChart" class="chart-item"></div>
            <div ref="salinityChart" class="chart-item"></div>
          </div>
        </el-card>
      </div>

      <!-- 异常记录 -->
      <div class="alarm-records">
        <el-card shadow="hover" class="alarm-card">
          <template #header>
            <div class="card-title">
              <el-icon><warning /></el-icon>
              <span>异常报警记录</span>
            </div>
          </template>
          <el-table
            :data="alarmRecords"
            stripe
            border
            size="small"
            style="width: 100%"
            :header-cell-style="{ backgroundColor: '#f5f7fa' }"
          >
            <el-table-column prop="time" label="时间" width="180" />
            <el-table-column prop="parameter" label="参数" width="100" />
            <el-table-column prop="value" label="数值" width="100" />
            <el-table-column prop="unit" label="单位" width="80" />
            <el-table-column prop="threshold" label="阈值" width="120" />
            <el-table-column prop="status" label="状态" width="100">
              <template #default="scope">
                <el-tag type="danger" size="small">
                  {{ scope.row.status }}
                </el-tag>
              </template>
            </el-table-column>
            <el-table-column prop="handleStatus" label="处理状态" width="100">
              <template #default="scope">
                <el-tag :type="scope.row.handleStatus === '已处理' ? 'success' : 'warning'" size="small">
                  {{ scope.row.handleStatus }}
                </el-tag>
              </template>
            </el-table-column>
            <el-table-column prop="handler" label="处理人" width="100" />
          </el-table>
        </el-card>
      </div>
    </el-card>
  </div>
</template>

<script setup>
import { ref, onMounted, watch } from 'vue'
import { Refresh, ArrowDown, Check, Warning } from '@element-plus/icons-vue'
import { ElMessage } from 'element-plus'
import * as echarts from 'echarts'

// 选择的养殖池
const selectedPond = ref('pond1')

// 时间范围
const timeRange = ref('24h')

// 实时环境数据
const environmentData = ref([
  { name: '温度', value: 28.5, unit: '°C', status: '正常', min: 25, max: 32 },
  { name: 'pH值', value: 8.2, unit: '', status: '正常', min: 7.5, max: 8.5 },
  { name: '溶解氧', value: 6.8, unit: 'mg/L', status: '正常', min: 5, max: 8 },
  { name: '盐度', value: 28.5, unit: '‰', status: '正常', min: 25, max: 32 },
  { name: '氨氮', value: 0.2, unit: 'mg/L', status: '正常', min: 0, max: 0.5 },
  { name: '亚硝酸盐', value: 0.05, unit: 'mg/L', status: '正常', min: 0, max: 0.1 },
  { name: '透明度', value: 35, unit: 'cm', status: '正常', min: 20, max: 50 },
  { name: '浊度', value: 15, unit: 'NTU', status: '正常', min: 0, max: 30 }
])

// 异常报警记录
const alarmRecords = ref([
  { time: '2024-01-14 08:30:00', parameter: '温度', value: 33.2, unit: '°C', threshold: '25-32°C', status: '超标', handleStatus: '已处理', handler: '张三' },
  { time: '2024-01-14 09:15:00', parameter: '溶解氧', value: 4.8, unit: 'mg/L', threshold: '5-8mg/L', status: '偏低', handleStatus: '已处理', handler: '李四' },
  { time: '2024-01-14 10:45:00', parameter: 'pH值', value: 7.3, unit: '', threshold: '7.5-8.5', status: '偏低', handleStatus: '处理中', handler: '王五' }
])

// 图表引用
const temperatureChart = ref(null)
const phChart = ref(null)
const dissolvedOxygenChart = ref(null)
const salinityChart = ref(null)

// 图表实例
let temperatureChartInstance = null
let phChartInstance = null
let dissolvedOxygenChartInstance = null
let salinityChartInstance = null

// 模拟历史数据
const generateHistoryData = () => {
  const hours = timeRange.value === '1h' ? 1 : timeRange.value === '6h' ? 6 : timeRange.value === '24h' ? 24 : 168
  const data = []
  const now = new Date()
  
  for (let i = hours * 60; i >= 0; i -= 5) {
    const time = new Date(now.getTime() - i * 60 * 1000)
    const timeStr = time.toLocaleTimeString('zh-CN', { hour: '2-digit', minute: '2-digit' })
    
    data.push({
      time: timeStr,
      temperature: 28 + Math.random() * 4 - 1,
      ph: 8.2 + Math.random() * 0.8 - 0.4,
      dissolvedOxygen: 6.5 + Math.random() * 1.5,
      salinity: 28 + Math.random() * 4 - 1
    })
  }
  
  return data
}

// 初始化图表
const initCharts = () => {
  const historyData = generateHistoryData()
  const times = historyData.map(item => item.time)
  
  // 温度图表
  if (temperatureChart.value) {
    temperatureChartInstance = echarts.init(temperatureChart.value)
    temperatureChartInstance.setOption({
      title: { text: '温度变化趋势', textStyle: { fontSize: 14 } },
      tooltip: { trigger: 'axis' },
      xAxis: { type: 'category', data: times, axisLabel: { rotate: 45, fontSize: 10 } },
      yAxis: { type: 'value', name: '温度 (°C)' },
      series: [{
        data: historyData.map(item => item.temperature),
        type: 'line',
        smooth: true,
        lineStyle: { color: '#f56c6c' },
        areaStyle: { color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [{ offset: 0, color: 'rgba(245, 108, 108, 0.5)' }, { offset: 1, color: 'rgba(245, 108, 108, 0.1)' }]) }
      }]
    })
  }
  
  // pH值图表
  if (phChart.value) {
    phChartInstance = echarts.init(phChart.value)
    phChartInstance.setOption({
      title: { text: 'pH值变化趋势', textStyle: { fontSize: 14 } },
      tooltip: { trigger: 'axis' },
      xAxis: { type: 'category', data: times, axisLabel: { rotate: 45, fontSize: 10 } },
      yAxis: { type: 'value', name: 'pH值' },
      series: [{
        data: historyData.map(item => item.ph),
        type: 'line',
        smooth: true,
        lineStyle: { color: '#67c23a' },
        areaStyle: { color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [{ offset: 0, color: 'rgba(103, 194, 58, 0.5)' }, { offset: 1, color: 'rgba(103, 194, 58, 0.1)' }]) }
      }]
    })
  }
  
  // 溶解氧图表
  if (dissolvedOxygenChart.value) {
    dissolvedOxygenChartInstance = echarts.init(dissolvedOxygenChart.value)
    dissolvedOxygenChartInstance.setOption({
      title: { text: '溶解氧变化趋势', textStyle: { fontSize: 14 } },
      tooltip: { trigger: 'axis' },
      xAxis: { type: 'category', data: times, axisLabel: { rotate: 45, fontSize: 10 } },
      yAxis: { type: 'value', name: '溶解氧 (mg/L)' },
      series: [{
        data: historyData.map(item => item.dissolvedOxygen),
        type: 'line',
        smooth: true,
        lineStyle: { color: '#409eff' },
        areaStyle: { color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [{ offset: 0, color: 'rgba(64, 158, 255, 0.5)' }, { offset: 1, color: 'rgba(64, 158, 255, 0.1)' }]) }
      }]
    })
  }
  
  // 盐度图表
  if (salinityChart.value) {
    salinityChartInstance = echarts.init(salinityChart.value)
    salinityChartInstance.setOption({
      title: { text: '盐度变化趋势', textStyle: { fontSize: 14 } },
      tooltip: { trigger: 'axis' },
      xAxis: { type: 'category', data: times, axisLabel: { rotate: 45, fontSize: 10 } },
      yAxis: { type: 'value', name: '盐度 (‰)' },
      series: [{
        data: historyData.map(item => item.salinity),
        type: 'line',
        smooth: true,
        lineStyle: { color: '#e6a23c' },
        areaStyle: { color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [{ offset: 0, color: 'rgba(230, 162, 60, 0.5)' }, { offset: 1, color: 'rgba(230, 162, 60, 0.1)' }]) }
      }]
    })
  }
}

// 更新图表
const updateCharts = () => {
  const historyData = generateHistoryData()
  const times = historyData.map(item => item.time)
  
  if (temperatureChartInstance) {
    temperatureChartInstance.setOption({
      xAxis: { data: times },
      series: [{ data: historyData.map(item => item.temperature) }]
    })
  }
  
  if (phChartInstance) {
    phChartInstance.setOption({
      xAxis: { data: times },
      series: [{ data: historyData.map(item => item.ph) }]
    })
  }
  
  if (dissolvedOxygenChartInstance) {
    dissolvedOxygenChartInstance.setOption({
      xAxis: { data: times },
      series: [{ data: historyData.map(item => item.dissolvedOxygen) }]
    })
  }
  
  if (salinityChartInstance) {
    salinityChartInstance.setOption({
      xAxis: { data: times },
      series: [{ data: historyData.map(item => item.salinity) }]
    })
  }
}

// 刷新数据
const refreshData = () => {
  ElMessage.info('正在刷新数据...')
  
  // 模拟实时数据更新
  environmentData.value = environmentData.value.map(item => {
    const change = Math.random() * 0.5 - 0.25
    let newValue = item.value + change
    newValue = Math.max(item.min, Math.min(item.max, newValue))
    return {
      ...item,
      value: parseFloat(newValue.toFixed(2)),
      status: newValue >= item.min && newValue <= item.max ? '正常' : '异常'
    }
  })
  
  // 更新图表
  updateCharts()
  
  ElMessage.success('数据刷新成功')
}

// 导出为文本格式
const exportAsText = () => {
  let text = '养殖环境监测数据\n\n'
  text += `养殖池：${selectedPond.value}\n`
  text += `时间范围：${timeRange.value}\n`
  text += `导出时间：${new Date().toLocaleString('zh-CN')}\n\n`
  
  text += '实时环境数据：\n'
  environmentData.value.forEach(item => {
    text += `${item.name}：${item.value} ${item.unit}（${item.status}）\n`
  })
  
  text += '\n异常报警记录：\n'
  alarmRecords.value.forEach(record => {
    text += `${record.time} - ${record.parameter}：${record.value} ${record.unit} - ${record.status} - 处理状态：${record.handleStatus} - 处理人：${record.handler}\n`
  })
  
  const blob = new Blob([text], { type: 'text/plain;charset=utf-8' })
  const url = URL.createObjectURL(blob)
  const a = document.createElement('a')
  a.href = url
  a.download = `环境监测数据_${selectedPond.value}_${timeRange.value}_${new Date().toISOString().slice(0, 19).replace(/[:-]/g, '')}.txt`
  document.body.appendChild(a)
  a.click()
  document.body.removeChild(a)
  URL.revokeObjectURL(url)
  ElMessage.success('导出成功')
}

// 导出为Excel格式
const exportAsExcel = () => {
  ElMessage.info('Excel导出功能开发中...')
}

// 监听时间范围变化
watch(timeRange, () => {
  updateCharts()
})

// 监听窗口大小变化
const handleResize = () => {
  temperatureChartInstance?.resize()
  phChartInstance?.resize()
  dissolvedOxygenChartInstance?.resize()
  salinityChartInstance?.resize()
}

// 页面加载时初始化
onMounted(() => {
  initCharts()
  window.addEventListener('resize', handleResize)
  
  // 自动刷新数据（每30秒）
  setInterval(() => {
    refreshData()
  }, 30000)
})
</script>

<style scoped>
.environment-monitor-container {
  padding: 20px;
  min-height: 100vh;
  background-color: #f5f7fa;
}

.main-card {
  margin-bottom: 20px;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.header-actions {
  display: flex;
  align-items: center;
}

.real-time-overview {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(180px, 1fr));
  gap: 20px;
  margin-bottom: 20px;
}

.overview-card {
  height: 120px;
  display: flex;
  align-items: center;
  justify-content: center;
}

.overview-item {
  text-align: center;
  width: 100%;
}

.item-value {
  font-size: 24px;
  font-weight: bold;
  color: #333;
  margin-bottom: 5px;
}

.item-unit {
  font-size: 16px;
  font-weight: normal;
  color: #666;
}

.item-label {
  font-size: 14px;
  color: #666;
  margin-bottom: 5px;
}

.item-status {
  font-size: 12px;
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 4px;
}

.status-normal {
  color: #67c23a;
}

.status-alarm {
  color: #f56c6c;
}

.trend-charts {
  margin-bottom: 20px;
}

.chart-card {
  height: 500px;
}

.chart-container {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 20px;
  height: calc(100% - 50px);
}

.chart-item {
  width: 100%;
  height: 100%;
}

.alarm-card {
  height: 400px;
}

/* 响应式设计 */
@media (max-width: 768px) {
  .card-header {
    flex-direction: column;
    align-items: flex-start;
    gap: 10px;
  }

  .header-actions {
    width: 100%;
    flex-wrap: wrap;
    gap: 10px;
  }

  .real-time-overview {
    grid-template-columns: repeat(2, 1fr);
  }

  .chart-container {
    grid-template-columns: 1fr;
  }
}
</style>