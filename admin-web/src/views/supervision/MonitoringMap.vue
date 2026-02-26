<template>
  <div class="monitoring-map">
    <el-card class="mb-4">
      <template #header>
        <div class="card-header">
          <span>监控一张图</span>
          <div class="header-actions">
            <el-select v-model="timeRange" placeholder="时间范围" size="small" class="mr-2">
              <el-option label="实时" value="realtime" />
              <el-option label="今日" value="today" />
              <el-option label="本周" value="week" />
              <el-option label="本月" value="month" />
            </el-select>
            <el-button type="primary" @click="refreshData" size="small">
              <el-icon><Refresh /></el-icon>
              刷新
            </el-button>
          </div>
        </div>
      </template>
      
      <div class="dashboard">
        <!-- 统计卡片 -->
        <el-row :gutter="20" class="mb-4">
          <el-col :span="6">
            <el-card class="stat-card">
              <div class="stat-icon warning">
                <el-icon><Warning /></el-icon>
              </div>
              <div class="stat-content">
                <div class="stat-label">高风险预警</div>
                <div class="stat-value">{{ highRiskCount }}</div>
                <div class="stat-change negative">+3</div>
              </div>
            </el-card>
          </el-col>
          <el-col :span="6">
            <el-card class="stat-card">
              <div class="stat-icon info">
                <el-icon><InfoFilled /></el-icon>
              </div>
              <div class="stat-content">
                <div class="stat-label">中风险预警</div>
                <div class="stat-value">{{ mediumRiskCount }}</div>
                <div class="stat-change negative">+5</div>
              </div>
            </el-card>
          </el-col>
          <el-col :span="6">
            <el-card class="stat-card">
              <div class="stat-icon success">
                <el-icon><Check /></el-icon>
              </div>
              <div class="stat-content">
                <div class="stat-label">低风险预警</div>
                <div class="stat-value">{{ lowRiskCount }}</div>
                <div class="stat-change positive">+2</div>
              </div>
            </el-card>
          </el-col>
          <el-col :span="6">
            <el-card class="stat-card">
              <div class="stat-icon danger">
                <el-icon><Close /></el-icon>
              </div>
              <div class="stat-content">
                <div class="stat-label">违规事件</div>
                <div class="stat-value">{{ violationCount }}</div>
                <div class="stat-change negative">+1</div>
              </div>
            </el-card>
          </el-col>
        </el-row>
        
        <!-- 主要内容 -->
        <el-row :gutter="20">
          <!-- 左侧地图 -->
          <el-col :span="16">
            <el-card class="mb-4">
              <template #header>
                <span>全域渔业态势一张图</span>
              </template>
              <div ref="mapRef" class="map" style="height: 500px;"></div>
            </el-card>
            
            <el-card class="mb-4">
              <template #header>
                <span>水质监测热力图</span>
              </template>
              <div ref="heatmapRef" class="heatmap" style="height: 300px;"></div>
            </el-card>
          </el-col>
          
          <!-- 右侧详情 -->
          <el-col :span="8">
            <el-card class="mb-4">
              <template #header>
                <span>预警信息</span>
              </template>
              <div class="warning-list">
                <el-alert
                  v-for="(warning, index) in warnings"
                  :key="index"
                  :title="warning.title"
                  :type="warning.type"
                  :description="warning.description"
                  show-icon
                  :closable="false"
                  class="mb-2"
                />
              </div>
            </el-card>
            
            <el-card class="mb-4">
              <template #header>
                <span>违规事件</span>
              </template>
              <el-table :data="violations" style="width: 100%">
                <el-table-column prop="type" label="类型" width="80">
                  <template #default="scope">
                    <el-tag :type="getViolationType(scope.row.type)">{{ scope.row.type }}</el-tag>
                  </template>
                </el-table-column>
                <el-table-column prop="location" label="位置" />
                <el-table-column prop="time" label="时间" width="120">
                  <template #default="scope">
                    {{ formatTime(scope.row.time) }}
                  </template>
                </el-table-column>
              </el-table>
            </el-card>
            
            <el-card class="mb-4">
              <template #header>
                <span>养殖密度分布</span>
              </template>
              <div ref="densityChartRef" class="density-chart" style="height: 200px;"></div>
            </el-card>
          </el-col>
        </el-row>
      </div>
    </el-card>
  </div>
</template>

<script setup>
import { ref, onMounted, onUnmounted, nextTick } from 'vue'
import { ElMessage } from 'element-plus'
import * as echarts from 'echarts'
import { Refresh, Warning, InfoFilled, Check, Close } from '@element-plus/icons-vue'
import axios from 'axios'

// 图表引用
const mapRef = ref(null)
const heatmapRef = ref(null)
const densityChartRef = ref(null)

// 图表实例
let mapChart = null
let heatmapChart = null
let densityChart = null

// 时间范围
const timeRange = ref('realtime')

// 统计数据
const highRiskCount = ref(12)
const mediumRiskCount = ref(28)
const lowRiskCount = ref(45)
const violationCount = ref(5)

// 预警信息
const warnings = ref([
  {
    title: '水质恶化预警',
    type: 'danger',
    description: '福鼎市太姥山镇养殖区溶解氧低于3mg/L，属于高风险'
  },
  {
    title: '水温异常预警',
    type: 'warning',
    description: '霞浦县长春镇养殖区水温高于30℃，属于中风险'
  },
  {
    title: '氨氮超标预警',
    type: 'warning',
    description: '蕉城区三都镇养殖区氨氮高于0.5mg/L，属于中风险'
  },
  {
    title: 'pH值异常预警',
    type: 'info',
    description: '福安市赛岐镇养殖区pH值低于6.5，属于低风险'
  }
])

// 违规事件
const violations = ref([
  {
    type: '违规排放',
    location: '福鼎市太姥山镇',
    time: Date.now() - 3600000
  },
  {
    type: '违规用药',
    location: '蕉城区三都镇',
    time: Date.now() - 7200000
  },
  {
    type: '超密度养殖',
    location: '霞浦县长春镇',
    time: Date.now() - 10800000
  }
])

// 模拟数据
const mockBreedingData = [
  { name: '蕉城区', value: 3200, risk: 'medium', density: 15 },
  { name: '福安市', value: 2800, risk: 'low', density: 12 },
  { name: '福鼎市', value: 2500, risk: 'high', density: 18 },
  { name: '霞浦县', value: 1800, risk: 'medium', density: 14 },
  { name: '古田县', value: 800, risk: 'low', density: 10 },
  { name: '屏南县', value: 400, risk: 'low', density: 8 },
  { name: '周宁县', value: 300, risk: 'low', density: 9 },
  { name: '寿宁县', value: 300, risk: 'low', density: 7 },
  { name: '柘荣县', value: 200, risk: 'low', density: 6 }
]

// 刷新数据
const refreshData = async () => {
  try {
    // 模拟数据加载
    await new Promise(resolve => setTimeout(resolve, 1000))
    
    // 更新图表
    renderMap()
    renderHeatmap()
    renderDensityChart()
    
    ElMessage.success('数据刷新成功')
  } catch (error) {
    ElMessage.error('数据刷新失败，请稍后重试')
    console.error('数据刷新失败:', error)
  }
}

// 渲染地图
const renderMap = () => {
  if (!mapRef.value) return
  
  if (mapChart) {
    mapChart.dispose()
  }
  
  mapChart = echarts.init(mapRef.value)
  
  // 模拟广东省珠三角养殖区域地图数据
  const option = {
    tooltip: {
      trigger: 'item',
      formatter: function(params) {
        return `${params.name}<br/>养殖面积: ${params.value} 公顷<br/>风险等级: ${getRiskText(params.data.risk)}<br/>养殖密度: ${params.data.density} 尾/立方米`
      }
    },
    visualMap: {
      type: 'piecewise',
      pieces: [
        { min: 2500, max: 5000, label: '高风险', color: '#f56c6c' },
        { min: 1000, max: 2499, label: '中风险', color: '#e6a23c' },
        { min: 0, max: 999, label: '低风险', color: '#67c23a' }
      ],
      orient: 'horizontal',
      left: 'center',
      bottom: '5%'
    },
    series: [
      {
        name: '养殖区域',
        type: 'map',
        map: 'china',
        roam: true,
        emphasis: {
          label: {
            show: true
          },
          itemStyle: {
            areaColor: '#409eff'
          }
        },
        data: mockBreedingData
      }
    ]
  }
  
  mapChart.setOption(option)
}

// 渲染热力图
const renderHeatmap = () => {
  if (!heatmapRef.value) return
  
  if (heatmapChart) {
    heatmapChart.dispose()
  }
  
  heatmapChart = echarts.init(heatmapRef.value)
  
  // 模拟水质监测热力图数据
  const heatmapData = mockBreedingData.map(item => {
    return [
      item.name,
      item.value / 100,
      item.risk === 'high' ? 3 : item.risk === 'medium' ? 2 : 1
    ]
  })
  
  const option = {
    tooltip: {
      position: 'top'
    },
    grid: {
      height: '60%',
      top: '10%'
    },
    xAxis: {
      type: 'category',
      data: mockBreedingData.map(item => item.name),
      splitArea: {
        show: true
      }
    },
    yAxis: {
      type: 'category',
      data: ['溶解氧', 'pH值', '氨氮'],
      splitArea: {
        show: true
      }
    },
    visualMap: {
      min: 0,
      max: 3,
      calculable: true,
      orient: 'horizontal',
      left: 'center',
      bottom: '5%',
      inRange: {
        color: ['#e0f7fa', '#4fc3f7', '#1976d2', '#0d47a1']
      }
    },
    series: [
      {
        name: '水质监测',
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
  }
  
  heatmapChart.setOption(option)
}

// 渲染密度图表
const renderDensityChart = () => {
  if (!densityChartRef.value) return
  
  if (densityChart) {
    densityChart.dispose()
  }
  
  densityChart = echarts.init(densityChartRef.value)
  
  const option = {
    tooltip: {
      trigger: 'axis',
      axisPointer: {
        type: 'shadow'
      }
    },
    grid: {
      left: '3%',
      right: '4%',
      bottom: '3%',
      containLabel: true
    },
    xAxis: {
      type: 'value',
      boundaryGap: [0, 0.01]
    },
    yAxis: {
      type: 'category',
      data: mockBreedingData.map(item => item.name)
    },
    series: [
      {
        name: '养殖密度',
        type: 'bar',
        data: mockBreedingData.map(item => item.density),
        itemStyle: {
          color: function(params) {
            const density = params.value
            if (density > 15) {
              return '#f56c6c'
            } else if (density > 10) {
              return '#e6a23c'
            } else {
              return '#67c23a'
            }
          }
        }
      }
    ]
  }
  
  densityChart.setOption(option)
}

// 获取风险文本
const getRiskText = (risk) => {
  switch (risk) {
    case 'high':
      return '高风险'
    case 'medium':
      return '中风险'
    case 'low':
      return '低风险'
    default:
      return '未知'
  }
}

// 获取违规类型标签类型
const getViolationType = (type) => {
  switch (type) {
    case '违规排放':
      return 'danger'
    case '违规用药':
      return 'warning'
    case '超密度养殖':
      return 'info'
    default:
      return 'info'
  }
}

// 格式化时间
const formatTime = (timestamp) => {
  const date = new Date(timestamp)
  return date.toLocaleTimeString('zh-CN')
}

// 监听窗口大小变化
const handleResize = () => {
  if (mapChart) {
    mapChart.resize()
  }
  if (heatmapChart) {
    heatmapChart.resize()
  }
  if (densityChart) {
    densityChart.resize()
  }
}

// 初始化
onMounted(async () => {
  await nextTick()
  renderMap()
  renderHeatmap()
  renderDensityChart()
  window.addEventListener('resize', handleResize)
})

// 清理
onUnmounted(() => {
  window.removeEventListener('resize', handleResize)
  if (mapChart) {
    mapChart.dispose()
  }
  if (heatmapChart) {
    heatmapChart.dispose()
  }
  if (densityChart) {
    densityChart.dispose()
  }
})
</script>

<style scoped>
.monitoring-map {
  padding: 20px;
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

.mr-2 {
  margin-right: 10px;
}

.stat-card {
  display: flex;
  align-items: center;
  padding: 16px;
}

.stat-icon {
  width: 50px;
  height: 50px;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 24px;
  margin-right: 16px;
}

.stat-icon.warning {
  background-color: #fff3e0;
  color: #ff9800;
}

.stat-icon.info {
  background-color: #e3f2fd;
  color: #2196f3;
}

.stat-icon.success {
  background-color: #e8f5e8;
  color: #4caf50;
}

.stat-icon.danger {
  background-color: #ffebee;
  color: #f44336;
}

.stat-content {
  flex: 1;
}

.stat-label {
  font-size: 14px;
  color: #909399;
  margin-bottom: 4px;
}

.stat-value {
  font-size: 24px;
  font-weight: bold;
  margin-bottom: 4px;
}

.stat-change {
  font-size: 12px;
}

.stat-change.positive {
  color: #67c23a;
}

.stat-change.negative {
  color: #f56c6c;
}

.map {
  width: 100%;
  height: 500px;
  border-radius: 4px;
}

.heatmap {
  width: 100%;
  height: 300px;
  border-radius: 4px;
}

.density-chart {
  width: 100%;
  height: 200px;
  border-radius: 4px;
}

.warning-list {
  max-height: 300px;
  overflow-y: auto;
}

.mb-2 {
  margin-bottom: 10px;
}

.mb-4 {
  margin-bottom: 20px;
}
</style>
