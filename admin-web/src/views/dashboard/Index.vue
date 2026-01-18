<template>
  <div class="dashboard-container">
    <h1>政府监管端数据看板</h1>
    
    <!-- 第一行：核心统计卡片 -->
    <el-row :gutter="20">
      <el-col :span="6">
        <el-card class="stat-card">
          <div class="stat-content">
            <div class="stat-number">{{ totalBreedingCount }}</div>
            <div class="stat-label">区域养殖总量</div>
          </div>
          <div class="stat-icon">
            <el-icon class="icon-large"><monitor /></el-icon>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card class="stat-card">
          <div class="stat-content">
            <div class="stat-number">{{ rectificationRate }}%</div>
            <div class="stat-label">违规整改率</div>
          </div>
          <div class="stat-icon">
            <el-icon class="icon-large"><warning /></el-icon>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card class="stat-card">
          <div class="stat-content">
            <div class="stat-number">{{ tailwaterStandardRate }}%</div>
            <div class="stat-label">尾水达标率</div>
          </div>
          <div class="stat-icon">
            <el-icon class="icon-large"><location /></el-icon>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card class="stat-card">
          <div class="stat-content">
            <div class="stat-number">{{ emergencyCompletionRate }}%</div>
            <div class="stat-label">应急处置完成率</div>
          </div>
          <div class="stat-icon">
            <el-icon class="icon-large"><collection /></el-icon>
          </div>
        </el-card>
      </el-col>
    </el-row>
    
    <!-- 第二行：养殖总量统计 -->
    <el-row :gutter="20" style="margin-top: 20px;">
      <el-col :span="12">
        <el-card class="chart-card">
          <template #header>
            <div class="card-header">
              <span>养殖总量统计 (按品种)</span>
            </div>
          </template>
          <div class="chart-container">
            <div ref="breedingBySpeciesChart" style="width: 100%; height: 300px;"></div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="12">
        <el-card class="chart-card">
          <template #header>
            <div class="card-header">
              <span>养殖总量统计 (按区县)</span>
            </div>
          </template>
          <div class="chart-container">
            <div ref="breedingByDistrictChart" style="width: 100%; height: 300px;"></div>
          </div>
        </el-card>
      </el-col>
    </el-row>
    
    <!-- 第三行：海域生态环境核心指标 -->
    <el-row :gutter="20" style="margin-top: 20px;">
      <el-col :span="12">
        <el-card class="chart-card">
          <template #header>
            <div class="card-header">
              <span>海域生态环境核心指标</span>
              <el-select v-model="environmentPeriod" placeholder="选择时间范围" size="small">
                <el-option label="今日" value="today" />
                <el-option label="本周" value="week" />
                <el-option label="本月" value="month" />
              </el-select>
            </div>
          </template>
          <div class="chart-container">
            <div ref="environmentChart" style="width: 100%; height: 300px;"></div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="12">
        <el-card class="chart-card">
          <template #header>
            <div class="card-header">
              <span>重点污染源监控</span>
            </div>
          </template>
          <div class="chart-container">
            <div ref="pollutionChart" style="width: 100%; height: 300px;"></div>
          </div>
        </el-card>
      </el-col>
    </el-row>
    
    <!-- 第四行：整改率趋势和应急处置统计 -->
    <el-row :gutter="20" style="margin-top: 20px;">
      <el-col :span="12">
        <el-card class="chart-card">
          <template #header>
            <div class="card-header">
              <span>违规养殖整改率趋势</span>
            </div>
          </template>
          <div class="chart-container">
            <div ref="rectificationTrendChart" style="width: 100%; height: 300px;"></div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="12">
        <el-card class="chart-card">
          <template #header>
            <div class="card-header">
              <span>灾害预警响应时效</span>
            </div>
          </template>
          <div class="chart-container">
            <div ref="emergencyResponseChart" style="width: 100%; height: 300px;"></div>
          </div>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup>
import { ref, onMounted, onUnmounted, watch } from 'vue'
import { Monitor, Location, Warning, Collection } from '@element-plus/icons-vue'
import * as echarts from 'echarts'

// 图表引用
const breedingBySpeciesChart = ref(null)
const breedingByDistrictChart = ref(null)
const environmentChart = ref(null)
const pollutionChart = ref(null)
const rectificationTrendChart = ref(null)
const emergencyResponseChart = ref(null)

// 统计数据
const totalBreedingCount = ref(125000)
const rectificationRate = ref(89)
const tailwaterStandardRate = ref(92)
const emergencyCompletionRate = ref(78)
const environmentPeriod = ref('today')

// 按品种养殖数据
const breedingBySpeciesData = [
  { name: '大黄鱼', value: 65000 },
  { name: '对虾', value: 25000 },
  { name: '鲈鱼', value: 15000 },
  { name: '海参', value: 12000 },
  { name: '其他', value: 8000 }
]

// 按区县养殖数据
const breedingByDistrictData = [
  { name: '霞浦县', value: 35000 },
  { name: '福鼎市', value: 30000 },
  { name: '蕉城区', value: 25000 },
  { name: '福安市', value: 18000 },
  { name: '东山县', value: 12000 },
  { name: '其他区县', value: 5000 }
]

// 海域生态环境数据
const environmentData = {
  time: ['00:00', '02:00', '04:00', '06:00', '08:00', '10:00', '12:00', '14:00', '16:00', '18:00', '20:00', '22:00'],
  waterTemperature: [18.5, 18.2, 18.0, 17.8, 19.3, 21.8, 24.2, 25.5, 24.3, 22.9, 20.6, 19.5],
  salinity: [32.5, 32.6, 32.7, 32.8, 32.6, 32.4, 32.2, 32.0, 32.3, 32.5, 32.6, 32.7],
  dissolvedOxygen: [6.5, 6.2, 6.0, 5.8, 6.3, 6.8, 7.2, 7.5, 7.3, 6.9, 6.6, 6.5]
}

// 重点污染源监控数据
const pollutionData = [
  { name: '养殖尾水排放口A', cod: 45, ammoniaNitrogen: 0.35, suspendedSolids: 25 },
  { name: '养殖尾水排放口B', cod: 52, ammoniaNitrogen: 0.42, suspendedSolids: 30 },
  { name: '工业排放口C', cod: 38, ammoniaNitrogen: 0.28, suspendedSolids: 20 },
  { name: '生活污水排放口D', cod: 65, ammoniaNitrogen: 0.55, suspendedSolids: 40 },
  { name: '养殖尾水排放口E', cod: 42, ammoniaNitrogen: 0.32, suspendedSolids: 22 }
]

// 整改率趋势数据
const rectificationTrendData = [
  { date: '1月', rate: 75 },
  { date: '2月', rate: 78 },
  { date: '3月', rate: 82 },
  { date: '4月', rate: 85 },
  { date: '5月', rate: 87 },
  { date: '6月', rate: 89 }
]

// 灾害预警响应时效数据
const emergencyResponseData = [
  { name: '台风预警', averageResponseTime: 15 },
  { name: '赤潮预警', averageResponseTime: 22 },
  { name: '寒潮预警', averageResponseTime: 18 },
  { name: '暴雨预警', averageResponseTime: 20 },
  { name: '病害预警', averageResponseTime: 12 }
]

// 初始化图表
const initCharts = () => {
  const charts = []

  // 按品种养殖图表
  if (breedingBySpeciesChart.value) {
    const breedingBySpeciesEchart = echarts.init(breedingBySpeciesChart.value)
    breedingBySpeciesEchart.setOption({
    tooltip: {
      trigger: 'item',
      formatter: '{a} <br/>{b}: {c} ({d}%)'
    },
    legend: {
      orient: 'vertical',
      left: 'left',
      data: breedingBySpeciesData.map(item => item.name)
    },
    series: [
      {
        name: '养殖品种分布',
        type: 'pie',
        radius: '50%',
        data: breedingBySpeciesData,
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
  charts.push(breedingBySpeciesEchart)
  }

  // 按区县养殖图表
  if (breedingByDistrictChart.value) {
    const breedingByDistrictEchart = echarts.init(breedingByDistrictChart.value)
    breedingByDistrictEchart.setOption({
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
      type: 'category',
      data: breedingByDistrictData.map(item => item.name)
    },
    yAxis: {
      type: 'value',
      name: '养殖面积 (亩)'
    },
    series: [
      {
        name: '养殖面积',
        type: 'bar',
        data: breedingByDistrictData.map(item => item.value),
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
  charts.push(breedingByDistrictEchart)
  }

  // 海域生态环境图表
  if (environmentChart.value) {
    const environmentEchart = echarts.init(environmentChart.value)
    environmentEchart.setOption({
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
      data: ['水温 (°C)', '盐度 (‰)', '溶解氧 (mg/L)']
    },
    xAxis: [
      {
        type: 'category',
        data: environmentData.time,
        axisPointer: {
          type: 'shadow'
        }
      }
    ],
    yAxis: [
      {
        type: 'value',
        name: '水温 (°C)',
        min: 15,
        max: 30,
        interval: 5
      },
      {
        type: 'value',
        name: '盐度 (‰)',
        min: 30,
        max: 35,
        interval: 1
      },
      {
        type: 'value',
        name: '溶解氧 (mg/L)',
        min: 5,
        max: 8,
        interval: 1
      }
    ],
    series: [
      {
        name: '水温 (°C)',
        type: 'line',
        data: environmentData.waterTemperature,
        smooth: true,
        lineStyle: {
          width: 3,
          color: '#5470c6'
        }
      },
      {
        name: '盐度 (‰)',
        type: 'line',
        yAxisIndex: 1,
        data: environmentData.salinity,
        smooth: true,
        lineStyle: {
          width: 3,
          color: '#91cc75'
        }
      },
      {
        name: '溶解氧 (mg/L)',
        type: 'line',
        yAxisIndex: 2,
        data: environmentData.dissolvedOxygen,
        smooth: true,
        lineStyle: {
          width: 3,
          color: '#fac858'
        }
      }
    ]
  })
  charts.push(environmentEchart)
  }

  // 重点污染源监控图表
  if (pollutionChart.value) {
    const pollutionEchart = echarts.init(pollutionChart.value)
    pollutionEchart.setOption({
    tooltip: {
      trigger: 'axis',
      axisPointer: {
        type: 'shadow'
      }
    },
    legend: {
      data: ['COD (mg/L)', '氨氮 (mg/L)', '悬浮物 (mg/L)']
    },
    grid: {
      left: '3%',
      right: '4%',
      bottom: '3%',
      containLabel: true
    },
    xAxis: {
      type: 'category',
      data: pollutionData.map(item => item.name)
    },
    yAxis: {
      type: 'value',
      name: '浓度 (mg/L)'
    },
    series: [
      {
        name: 'COD (mg/L)',
        type: 'bar',
        data: pollutionData.map(item => item.cod),
        itemStyle: {
          color: '#5470c6'
        }
      },
      {
        name: '氨氮 (mg/L)',
        type: 'bar',
        data: pollutionData.map(item => item.ammoniaNitrogen),
        itemStyle: {
          color: '#91cc75'
        }
      },
      {
        name: '悬浮物 (mg/L)',
        type: 'bar',
        data: pollutionData.map(item => item.suspendedSolids),
        itemStyle: {
          color: '#fac858'
        }
      }
    ]
  })
  charts.push(pollutionEchart)
  }

  // 整改率趋势图表
  if (rectificationTrendChart.value) {
    const rectificationTrendEchart = echarts.init(rectificationTrendChart.value)
    rectificationTrendEchart.setOption({
    tooltip: {
      trigger: 'axis',
      axisPointer: {
        type: 'cross',
        crossStyle: {
          color: '#999'
        }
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
      data: rectificationTrendData.map(item => item.date)
    },
    yAxis: {
      type: 'value',
      name: '整改率 (%)',
      max: 100
    },
    series: [
      {
        name: '违规养殖整改率',
        type: 'line',
        data: rectificationTrendData.map(item => item.rate),
        smooth: true,
        lineStyle: {
          width: 3,
          color: '#5470c6'
        },
        areaStyle: {
          color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
            { offset: 0, color: 'rgba(84, 112, 198, 0.3)' },
            { offset: 1, color: 'rgba(84, 112, 198, 0.1)' }
          ])
        }
      }
    ]
  })
  charts.push(rectificationTrendEchart)
  }

  // 灾害预警响应时效图表
  if (emergencyResponseChart.value) {
    const emergencyResponseEchart = echarts.init(emergencyResponseChart.value)
    emergencyResponseEchart.setOption({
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
      type: 'category',
      data: emergencyResponseData.map(item => item.name)
    },
    yAxis: {
      type: 'value',
      name: '平均响应时间 (分钟)'
    },
    series: [
      {
        name: '平均响应时间',
        type: 'bar',
        data: emergencyResponseData.map(item => item.averageResponseTime),
        itemStyle: {
          color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
            { offset: 0, color: '#ff6b6b' },
            { offset: 0.5, color: '#ee5a52' },
            { offset: 1, color: '#ee5a52' }
          ])
        },
        markLine: {
          data: [
            {
              type: 'average',
              name: '平均值',
              label: {
                formatter: '平均值: {c}分钟'
              }
            }
          ]
        }
      }
    ]
  })
  charts.push(emergencyResponseEchart)
  }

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

  return charts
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

.warning-list {
  height: calc(100% - 60px);
  overflow-y: auto;
}
</style>