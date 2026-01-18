<template>
  <div class="dashboard-container">
    <h1>企业/养殖户端数据看板</h1>
    
    <!-- 第一行：核心统计卡片 -->
    <el-row :gutter="20">
      <el-col :span="6">
        <el-card class="stat-card">
          <div class="stat-content">
            <div class="stat-number">{{ realTimeWaterQuality.dissolvedOxygen }}mg/L</div>
            <div class="stat-label">实时溶解氧</div>
          </div>
          <div class="stat-icon">
            <el-icon class="icon-large"><DocumentChecked /></el-icon>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card class="stat-card">
          <div class="stat-content">
            <div class="stat-number">{{ realTimeWaterQuality.temperature }}°C</div>
            <div class="stat-label">实时水温</div>
          </div>
          <div class="stat-icon">
            <el-icon class="icon-large"><Monitor /></el-icon>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card class="stat-card">
          <div class="stat-content">
            <div class="stat-number">{{ survivalRate }}%</div>
            <div class="stat-label">鱼苗成活率</div>
          </div>
          <div class="stat-icon">
            <el-icon class="icon-large"><check /></el-icon>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card class="stat-card">
          <div class="stat-content">
            <div class="stat-number">{{ feedAmount }}kg</div>
            <div class="stat-label">今日投料量</div>
          </div>
          <div class="stat-icon">
            <el-icon class="icon-large"><Star /></el-icon>
          </div>
        </el-card>
      </el-col>
    </el-row>
    
    <!-- 第二行：实时数据监控 -->
    <el-row :gutter="20" style="margin-top: 20px;">
      <el-col :span="12">
        <el-card class="chart-card">
          <template #header>
            <div class="card-header">
              <span>单场/单网箱实时数据监控</span>
              <el-select v-model="selectedArea" placeholder="选择养殖区域" size="small">
                <el-option label="网箱1" value="cage_001" />
                <el-option label="网箱2" value="cage_002" />
                <el-option label="网箱3" value="cage_003" />
              </el-select>
            </div>
          </template>
          <div class="chart-container">
            <div ref="realTimeMonitoringChart" style="width: 100%; height: 300px;"></div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="12">
        <el-card class="chart-card">
          <template #header>
            <div class="card-header">
              <span>设备运行状态</span>
            </div>
          </template>
          <div class="device-status-list">
            <div v-for="device in deviceStatusList" :key="device.id" class="device-item">
              <div class="device-info">
                <div class="device-name">{{ device.name }}</div>
                <div class="device-type">{{ device.type }}</div>
              </div>
              <div class="device-status">
                <el-switch 
                  v-model="device.status" 
                  :disabled="true"
                  active-color="#67C23A" 
                  inactive-color="#F56C6C"
                />
                <span class="status-text">{{ device.status ? '运行中' : '已停止' }}</span>
              </div>
            </div>
          </div>
        </el-card>
      </el-col>
    </el-row>
    
    <!-- 第三行：生产关键指标和病害发生率 -->
    <el-row :gutter="20" style="margin-top: 20px;">
      <el-col :span="12">
        <el-card class="chart-card">
          <template #header>
            <div class="card-header">
              <span>生产关键指标统计</span>
            </div>
          </template>
          <div class="chart-container">
            <div ref="productionIndicatorsChart" style="width: 100%; height: 300px;"></div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="12">
        <el-card class="chart-card">
          <template #header>
            <div class="card-header">
              <span>病害发生率趋势</span>
            </div>
          </template>
          <div class="chart-container">
            <div ref="diseaseRateChart" style="width: 100%; height: 300px;"></div>
          </div>
        </el-card>
      </el-col>
    </el-row>
    
    <!-- 第四行：生产任务和养殖密度 -->
    <el-row :gutter="20" style="margin-top: 20px;">
      <el-col :span="12">
        <el-card class="chart-card">
          <template #header>
            <div class="card-header">
              <span>生产任务完成进度</span>
            </div>
          </template>
          <div class="task-list">
            <el-timeline>
              <el-timeline-item
                v-for="(task, index) in productionTasks"
                :key="index"
                :type="task.status === 'completed' ? 'success' : (task.status === 'in_progress' ? 'primary' : 'info')"
                :timestamp="task.deadline"
              >
                <div class="task-item">
                  <div class="task-title">{{ task.title }}</div>
                  <el-progress 
                    :percentage="task.progress" 
                    :color="task.progress >= 100 ? '#67C23A' : '#409EFF'"
                    style="margin-top: 10px;" 
                  />
                </div>
              </el-timeline-item>
            </el-timeline>
          </div>
        </el-card>
      </el-col>
      <el-col :span="12">
        <el-card class="chart-card">
          <template #header>
            <div class="card-header">
              <span>养殖密度分布</span>
            </div>
          </template>
          <div class="chart-container">
            <div ref="breedingDensityChart" style="width: 100%; height: 300px;"></div>
          </div>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup>
import { ref, onMounted, onUnmounted } from 'vue'
import { DocumentChecked, Monitor, Check, Star, Calendar, List, Setting } from '@element-plus/icons-vue'
import * as echarts from 'echarts'

// 图表引用
const realTimeMonitoringChart = ref(null)
const productionIndicatorsChart = ref(null)
const diseaseRateChart = ref(null)
const breedingDensityChart = ref(null)

// 实时水质数据
const realTimeWaterQuality = ref({
  dissolvedOxygen: 6.8,
  temperature: 24.5,
  ph: 8.1,
  salinity: 32.5,
  ammoniaNitrogen: 0.3
})

// 统计数据
const survivalRate = ref(92.5)
const feedAmount = ref(25.5)
const selectedArea = ref('cage_001')

// 设备运行状态
const deviceStatusList = ref([
  { id: 'device_001', name: '增氧机1', type: '增氧设备', status: true },
  { id: 'device_002', name: '增氧机2', type: '增氧设备', status: true },
  { id: 'device_003', name: '投料机1', type: '投喂设备', status: false },
  { id: 'device_004', name: '水泵1', type: '水处理设备', status: true },
  { id: 'device_005', name: '水质监测仪', type: '监测设备', status: true },
  { id: 'device_006', name: '监控摄像头', type: '视频监控', status: true }
])

// 生产关键指标数据
const productionIndicatorsData = [
  { name: '鱼苗成活率', value: 92.5, unit: '%', target: 90 },
  { name: '投料量', value: 1500, unit: 'kg/月', target: 1600 },
  { name: '换水频次', value: 12, unit: '次/月', target: 10 },
  { name: '生长速度', value: 1.2, unit: 'g/天', target: 1.0 }
]

// 病害发生率趋势数据
const diseaseRateData = [
  { date: '1月', rate: 0.5 },
  { date: '2月', rate: 0.8 },
  { date: '3月', rate: 1.2 },
  { date: '4月', rate: 0.6 },
  { date: '5月', rate: 0.9 },
  { date: '6月', rate: 0.7 }
]

// 养殖密度数据
const breedingDensityData = [
  { name: '网箱1', currentDensity: 18.5, maxDensity: 20 },
  { name: '网箱2', currentDensity: 17.2, maxDensity: 20 },
  { name: '网箱3', currentDensity: 19.8, maxDensity: 20 },
  { name: '网箱4', currentDensity: 16.5, maxDensity: 20 },
  { name: '网箱5', currentDensity: 18.9, maxDensity: 20 }
]

// 生产任务
const productionTasks = ref([
  { id: 'task_001', title: '鱼苗投放', deadline: '2024-06-15', progress: 100, status: 'completed' },
  { id: 'task_002', title: '定期消毒', deadline: '2024-06-20', progress: 75, status: 'in_progress' },
  { id: 'task_003', title: '设备检修', deadline: '2024-06-25', progress: 30, status: 'in_progress' },
  { id: 'task_004', title: '水质检测', deadline: '2024-06-18', progress: 100, status: 'completed' },
  { id: 'task_005', title: '饲料采购', deadline: '2024-06-30', progress: 0, status: 'pending' }
])

// 实时水质监测数据
const realTimeMonitoringData = {
  time: ['00:00', '02:00', '04:00', '06:00', '08:00', '10:00', '12:00', '14:00', '16:00', '18:00', '20:00', '22:00'],
  dissolvedOxygen: [6.5, 6.2, 6.0, 5.8, 6.3, 6.8, 7.2, 7.5, 7.3, 6.9, 6.6, 6.5],
  temperature: [18.5, 18.2, 18.0, 17.8, 19.3, 21.8, 24.2, 25.5, 24.3, 22.9, 20.6, 19.5],
  ph: [7.8, 7.7, 7.6, 7.5, 7.7, 7.9, 8.1, 8.2, 8.1, 8.0, 7.9, 7.8]
}

// 初始化图表
const initCharts = () => {
  const charts = []

  // 实时水质监测图表
  const realTimeMonitoringEchart = echarts.init(realTimeMonitoringChart.value)
  realTimeMonitoringEchart.setOption({
    tooltip: {
      trigger: 'axis',
      axisPointer: {
        type: 'cross',
        crossStyle: {
          color: '#999'
        }
      }
    },
    legend: {
      data: ['溶解氧 (mg/L)', '水温 (°C)', 'pH值']
    },
    xAxis: [
      {
        type: 'category',
        data: realTimeMonitoringData.time,
        axisPointer: {
          type: 'shadow'
        }
      }
    ],
    yAxis: [
      {
        type: 'value',
        name: '溶解氧 (mg/L)',
        min: 5,
        max: 8
      },
      {
        type: 'value',
        name: '水温 (°C)',
        min: 15,
        max: 30
      },
      {
        type: 'value',
        name: 'pH值',
        min: 7,
        max: 9
      }
    ],
    series: [
      {
        name: '溶解氧 (mg/L)',
        type: 'line',
        data: realTimeMonitoringData.dissolvedOxygen,
        smooth: true,
        lineStyle: {
          width: 3,
          color: '#5470c6'
        }
      },
      {
        name: '水温 (°C)',
        type: 'line',
        yAxisIndex: 1,
        data: realTimeMonitoringData.temperature,
        smooth: true,
        lineStyle: {
          width: 3,
          color: '#91cc75'
        }
      },
      {
        name: 'pH值',
        type: 'line',
        yAxisIndex: 2,
        data: realTimeMonitoringData.ph,
        smooth: true,
        lineStyle: {
          width: 3,
          color: '#fac858'
        }
      }
    ]
  })
  charts.push(realTimeMonitoringEchart)

  // 生产关键指标图表
  const productionIndicatorsEchart = echarts.init(productionIndicatorsChart.value)
  productionIndicatorsEchart.setOption({
    tooltip: {
      trigger: 'axis',
      axisPointer: {
        type: 'shadow'
      },
      formatter: '{b}: {c}{d}'
    },
    grid: {
      left: '3%',
      right: '4%',
      bottom: '3%',
      containLabel: true
    },
    xAxis: {
      type: 'category',
      data: productionIndicatorsData.map(item => item.name)
    },
    yAxis: {
      type: 'value'
    },
    series: [
      {
        name: '实际值',
        type: 'bar',
        data: productionIndicatorsData.map(item => item.value),
        itemStyle: {
          color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
            { offset: 0, color: '#83bff6' },
            { offset: 0.5, color: '#188df0' },
            { offset: 1, color: '#188df0' }
          ])
        }
      },
      {
        name: '目标值',
        type: 'line',
        data: productionIndicatorsData.map(item => item.target),
        lineStyle: {
          width: 2,
          color: '#ff6b6b',
          type: 'dashed'
        },
        symbol: 'circle',
        symbolSize: 8
      }
    ]
  })
  charts.push(productionIndicatorsEchart)

  // 病害发生率趋势图表
  const diseaseRateEchart = echarts.init(diseaseRateChart.value)
  diseaseRateEchart.setOption({
    tooltip: {
      trigger: 'axis',
      axisPointer: {
        type: 'cross',
        crossStyle: {
          color: '#999'
        }
      },
      formatter: '{b} 病害发生率: {c}%'
    },
    grid: {
      left: '3%',
      right: '4%',
      bottom: '3%',
      containLabel: true
    },
    xAxis: {
      type: 'category',
      data: diseaseRateData.map(item => item.date)
    },
    yAxis: {
      type: 'value',
      name: '病害发生率 (%)',
      max: 2
    },
    series: [
      {
        name: '病害发生率',
        type: 'line',
        data: diseaseRateData.map(item => item.rate),
        smooth: true,
        lineStyle: {
          width: 3,
          color: '#ff6b6b'
        },
        areaStyle: {
          color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
            { offset: 0, color: 'rgba(255, 107, 107, 0.3)' },
            { offset: 1, color: 'rgba(255, 107, 107, 0.1)' }
          ])
        },
        markLine: {
          data: [
            {
              yAxis: 1,
              name: '警戒线',
              lineStyle: {
                color: 'red',
                type: 'dashed'
              }
            }
          ]
        }
      }
    ]
  })
  charts.push(diseaseRateEchart)

  // 养殖密度图表
  const breedingDensityEchart = echarts.init(breedingDensityChart.value)
  breedingDensityEchart.setOption({
    tooltip: {
      trigger: 'axis',
      axisPointer: {
        type: 'shadow'
      },
      formatter: '{b}: 实际密度 {c} 尾/立方米\n目标密度: {d} 尾/立方米'
    },
    grid: {
      left: '3%',
      right: '4%',
      bottom: '3%',
      containLabel: true
    },
    xAxis: {
      type: 'category',
      data: breedingDensityData.map(item => item.name)
    },
    yAxis: {
      type: 'value',
      name: '养殖密度 (尾/立方米)',
      max: 25
    },
    series: [
      {
        name: '目标密度',
        type: 'bar',
        data: breedingDensityData.map(item => item.maxDensity),
        itemStyle: {
          color: '#e6f7ff',
          borderColor: '#91d5ff',
          borderWidth: 1
        }
      },
      {
        name: '实际密度',
        type: 'bar',
        data: breedingDensityData.map(item => item.currentDensity),
        itemStyle: {
          color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
            { offset: 0, color: '#83bff6' },
            { offset: 0.5, color: '#188df0' },
            { offset: 1, color: '#188df0' }
          ])
        }
      }
    ]
  })
  charts.push(breedingDensityEchart)

  // 窗口大小变化时，重绘图表
  const handleResize = () => {
    charts.forEach(chart => chart.resize())
  }
  window.addEventListener('resize', handleResize)

  // 组件卸载时，销毁图表和事件监听
  onUnmounted(() => {
    window.removeEventListener('resize', handleResize)
    charts.forEach(chart => chart.dispose())
  })
}

onMounted(() => {
  initCharts()
})
</script>

<style scoped>
.dashboard-container {
  padding: 20px 0;
}

h1 {
  margin-bottom: 20px;
  color: #304156;
}

.stat-card {
  height: 120px;
  position: relative;
  overflow: hidden;
  transition: all 0.3s;
}

.stat-card:hover {
  transform: translateY(-5px);
  box-shadow: 0 10px 20px rgba(0, 0, 0, 0.1);
}

.stat-content {
  display: flex;
  flex-direction: column;
  justify-content: center;
  height: 100%;
  padding-left: 20px;
}

.stat-number {
  font-size: 32px;
  font-weight: bold;
  color: #304156;
  margin-bottom: 5px;
}

.stat-label {
  font-size: 16px;
  color: #909399;
}

.stat-icon {
  position: absolute;
  top: 20px;
  right: 20px;
  opacity: 0.1;
}

.icon-large {
  font-size: 64px;
}

.chart-card {
  height: 350px;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.chart-container {
  height: calc(100% - 60px);
}

.device-status-list {
  height: calc(100% - 60px);
  overflow-y: auto;
  padding: 10px;
}

.device-item {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 12px 15px;
  margin-bottom: 10px;
  background-color: #f5f7fa;
  border-radius: 8px;
}

.device-info {
  flex: 1;
}

.device-name {
  font-size: 16px;
  font-weight: bold;
  color: #304156;
  margin-bottom: 5px;
}

.device-type {
  font-size: 14px;
  color: #909399;
}

.device-status {
  display: flex;
  align-items: center;
}

.status-text {
  margin-left: 10px;
  font-size: 14px;
  color: #606266;
}

.task-list {
  height: calc(100% - 60px);
  overflow-y: auto;
}

.task-item {
  padding: 10px;
}

.task-title {
  font-size: 16px;
  font-weight: bold;
  color: #304156;
}
</style>