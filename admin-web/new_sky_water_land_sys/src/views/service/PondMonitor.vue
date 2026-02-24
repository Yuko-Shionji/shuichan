<template>
  <div class="pond-monitor">
    <div class="monitor-header">
      <div class="pond-tabs">
        <div 
          v-for="pond in pondList" 
          :key="pond.id" 
          class="pond-tab"
          :class="{ active: selectedPond === pond.id }"
          @click="selectPond(pond.id)"
        >
          <span class="pond-name">{{ pond.name }}</span>
          <span class="pond-species">{{ pond.species }}</span>
          <span class="pond-status" :class="pond.status">{{ pond.statusText }}</span>
        </div>
      </div>
      <div class="header-actions">
        <el-button type="success" :icon="Plus" @click="addPond">添加塘口</el-button>
        <el-button :icon="Setting" @click="openSettings">塘口设置</el-button>
      </div>
    </div>
    
    <div class="monitor-body" v-if="currentPond">
      <div class="top-section">
        <div class="pond-overview">
          <div class="overview-header">
            <h3>{{ currentPond.name }}</h3>
            <el-tag :type="currentPond.status === 'normal' ? 'success' : 'warning'">
              {{ currentPond.statusText }}
            </el-tag>
          </div>
          <div class="overview-info">
            <div class="info-item">
              <span class="label">养殖品种</span>
              <span class="value">{{ currentPond.species }}</span>
            </div>
            <div class="info-item">
              <span class="label">养殖面积</span>
              <span class="value">{{ currentPond.area }}亩</span>
            </div>
            <div class="info-item">
              <span class="label">投放日期</span>
              <span class="value">{{ currentPond.stockDate }}</span>
            </div>
            <div class="info-item">
              <span class="label">养殖天数</span>
              <span class="value">{{ currentPond.days }}天</span>
            </div>
            <div class="info-item">
              <span class="label">预估产量</span>
              <span class="value">{{ currentPond.estimatedYield }}斤</span>
            </div>
            <div class="info-item">
              <span class="label">当前生物量</span>
              <span class="value">{{ currentPond.currentBiomass }}斤</span>
            </div>
          </div>
        </div>
        
        <div class="realtime-video">
          <div class="video-header">
            <span class="title"><el-icon><VideoCamera /></el-icon> 实时监控</span>
            <div class="video-controls">
              <el-button-group size="small">
                <el-button :icon="VideoCamera">摄像头1</el-button>
                <el-button :icon="VideoCamera">摄像头2</el-button>
                <el-button :icon="VideoCamera">水下</el-button>
              </el-button-group>
            </div>
          </div>
          <div class="video-container">
            <div class="video-placeholder">
              <el-icon class="video-icon"><VideoCamera /></el-icon>
              <span>实时视频画面</span>
              <div class="video-overlay">
                <div class="overlay-item">
                  <el-icon><Location /></el-icon>
                  <span>{{ currentPond.name }}</span>
                </div>
                <div class="overlay-item">
                  <el-icon><Clock /></el-icon>
                  <span>{{ currentTime }}</span>
                </div>
              </div>
            </div>
          </div>
        </div>
      </div>
      
      <div class="middle-section">
        <div class="water-quality-panel">
          <div class="panel-header">
            <span class="title"><el-icon><Odometer /></el-icon> 水质实时监测</span>
            <el-button type="primary" text size="small" @click="viewWaterHistory">
              历史数据
            </el-button>
          </div>
          <div class="quality-grid">
            <div 
              v-for="param in waterParams" 
              :key="param.key" 
              class="quality-card"
              :class="{ warning: param.isWarning, danger: param.isDanger }"
            >
              <div class="quality-header">
                <span class="quality-name">{{ param.name }}</span>
                <span class="quality-status" :class="param.status">
                  {{ param.statusText }}
                </span>
              </div>
              <div class="quality-body">
                <span class="quality-value">{{ param.value }}</span>
                <span class="quality-unit">{{ param.unit }}</span>
              </div>
              <div class="quality-footer">
                <span class="quality-range">标准: {{ param.range }}</span>
                <el-progress 
                  :percentage="param.percentage" 
                  :stroke-width="4"
                  :show-text="false"
                  :color="param.isWarning ? '#E6A23C' : '#67C23A'"
                />
              </div>
            </div>
          </div>
        </div>
        
        <div class="trend-panel">
          <div class="panel-header">
            <span class="title"><el-icon><TrendCharts /></el-icon> 水质趋势</span>
            <el-radio-group v-model="trendRange" size="small">
              <el-radio-button label="24h">24小时</el-radio-button>
              <el-radio-button label="7d">7天</el-radio-button>
              <el-radio-button label="30d">30天</el-radio-button>
            </el-radio-group>
          </div>
          <div ref="trendChartRef" class="chart-container"></div>
        </div>
      </div>
      
      <div class="bottom-section">
        <div class="device-panel">
          <div class="panel-header">
            <span class="title"><el-icon><Cpu /></el-icon> 设备控制</span>
          </div>
          <div class="device-grid">
            <div class="device-card" v-for="device in devices" :key="device.id">
              <div class="device-icon" :class="{ active: device.status === 'on' }">
                <el-icon><component :is="device.icon" /></el-icon>
              </div>
              <div class="device-info">
                <span class="device-name">{{ device.name }}</span>
                <span class="device-status" :class="device.status">
                  {{ device.status === 'on' ? '运行中' : '已关闭' }}
                </span>
              </div>
              <el-switch 
                v-model="device.status" 
                active-value="on"
                inactive-value="off"
                @change="toggleDevice(device)"
              />
            </div>
          </div>
        </div>
        
        <div class="ai-panel">
          <div class="panel-header">
            <span class="title"><el-icon><Cpu /></el-icon> AI智能分析</span>
          </div>
          <div class="ai-content">
            <div class="ai-item">
              <span class="ai-label">水质评估</span>
              <div class="ai-result good">
                <el-icon><CircleCheck /></el-icon>
                <span>水质良好，适合养殖</span>
              </div>
            </div>
            <div class="ai-item">
              <span class="ai-label">投喂建议</span>
              <div class="ai-result">
                <span>建议今日投喂 <strong>45kg</strong>，分3次进行</span>
              </div>
            </div>
            <div class="ai-item">
              <span class="ai-label">风险预警</span>
              <div class="ai-result warning">
                <el-icon><Warning /></el-icon>
                <span>氨氮偏高，建议换水20%</span>
              </div>
            </div>
            <div class="ai-item">
              <span class="ai-label">生长预测</span>
              <div class="ai-result">
                <span>预计 <strong>15天</strong> 后可达到上市规格</span>
              </div>
            </div>
          </div>
        </div>
        
        <div class="activity-panel">
          <div class="panel-header">
            <span class="title"><el-icon><Calendar /></el-icon> 今日农事</span>
            <el-button type="success" text size="small" @click="addActivity">
              添加记录
            </el-button>
          </div>
          <div class="activity-list">
            <div class="activity-item" v-for="activity in todayActivities" :key="activity.id">
              <div class="activity-time">{{ activity.time }}</div>
              <div class="activity-content">
                <span class="activity-type">{{ activity.type }}</span>
                <span class="activity-desc">{{ activity.description }}</span>
              </div>
              <span class="activity-status" :class="activity.status">
                {{ activity.statusText }}
              </span>
            </div>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted, onUnmounted } from 'vue'
import { ElMessage } from 'element-plus'
import * as echarts from 'echarts'
import { 
  Plus, Setting, VideoCamera, Location, Clock, Odometer, 
  TrendCharts, Cpu, CircleCheck, Warning, Calendar,
  Sunny, Drizzling, WindPower
} from '@element-plus/icons-vue'

const selectedPond = ref('pond1')
const trendRange = ref('24h')
const currentTime = ref('')

const pondList = ref([
  { id: 'pond1', name: '1号塘', species: '生鱼', status: 'normal', statusText: '正常' },
  { id: 'pond2', name: '2号塘', species: '生鱼', status: 'normal', statusText: '正常' },
  { id: 'pond3', name: '3号塘', species: '罗虾', status: 'warning', statusText: '预警' },
  { id: 'pond4', name: '4号塘', species: '罗虾', status: 'normal', statusText: '正常' },
  { id: 'pond5', name: '5号塘', species: '罗虾', status: 'normal', statusText: '正常' }
])

const pondDetails = {
  pond1: {
    name: '1号塘 - 生鱼养殖',
    species: '生鱼',
    area: 25,
    stockDate: '2024-01-15',
    days: 60,
    estimatedYield: 15000,
    currentBiomass: 8500,
    status: 'normal',
    statusText: '正常'
  },
  pond2: {
    name: '2号塘 - 生鱼养殖',
    species: '生鱼',
    area: 25,
    stockDate: '2024-01-20',
    days: 55,
    estimatedYield: 14500,
    currentBiomass: 7800,
    status: 'normal',
    statusText: '正常'
  },
  pond3: {
    name: '3号塘 - 罗氏沼虾',
    species: '罗氏沼虾',
    area: 20,
    stockDate: '2024-02-01',
    days: 43,
    estimatedYield: 6000,
    currentBiomass: 3200,
    status: 'warning',
    statusText: '氨氮偏高'
  }
}

const currentPond = computed(() => pondDetails[selectedPond.value])

const waterParams = ref([
  { key: 'do', name: '溶解氧', value: '7.2', unit: 'mg/L', range: '5-12', status: 'normal', statusText: '正常', percentage: 60, isWarning: false, isDanger: false },
  { key: 'nh3', name: '氨氮', value: '0.85', unit: 'mg/L', range: '≤0.5', status: 'warning', statusText: '偏高', percentage: 85, isWarning: true, isDanger: false },
  { key: 'ph', name: 'pH值', value: '7.8', unit: '', range: '6.5-8.5', status: 'normal', statusText: '正常', percentage: 65, isWarning: false, isDanger: false },
  { key: 'turbidity', name: '浊度', value: '15', unit: 'NTU', range: '≤30', status: 'normal', statusText: '正常', percentage: 50, isWarning: false, isDanger: false },
  { key: 'chl', name: '叶绿素a', value: '28', unit: 'μg/L', range: '≤50', status: 'normal', statusText: '正常', percentage: 56, isWarning: false, isDanger: false },
  { key: 'temp', name: '水温', value: '26.5', unit: '℃', range: '20-32', status: 'normal', statusText: '适宜', percentage: 54, isWarning: false, isDanger: false }
])

const devices = ref([
  { id: 1, name: '增氧机1', icon: 'WindPower', status: 'on' },
  { id: 2, name: '增氧机2', icon: 'WindPower', status: 'off' },
  { id: 3, name: '投饵机', icon: 'Sunny', status: 'off' },
  { id: 4, name: '水泵', icon: 'Drizzling', status: 'on' }
])

const todayActivities = ref([
  { id: 1, time: '06:30', type: '投喂', description: '投喂饲料15kg', status: 'done', statusText: '已完成' },
  { id: 2, time: '08:00', type: '检测', description: '水质检测', status: 'done', statusText: '已完成' },
  { id: 3, time: '11:30', type: '投喂', description: '投喂饲料15kg', status: 'pending', statusText: '待执行' },
  { id: 4, time: '14:00', type: '巡塘', description: '日常巡塘检查', status: 'pending', statusText: '待执行' },
  { id: 5, time: '17:30', type: '投喂', description: '投喂饲料15kg', status: 'pending', statusText: '待执行' }
])

const trendChartRef = ref(null)
let trendChart = null

const selectPond = (id) => {
  selectedPond.value = id
}

const addPond = () => {
  ElMessage.success('添加新塘口')
}

const openSettings = () => {
  ElMessage.success('打开塘口设置')
}

const viewWaterHistory = () => {
  ElMessage.success('查看历史数据')
}

const toggleDevice = (device) => {
  ElMessage.success(`${device.name}已${device.status === 'on' ? '开启' : '关闭'}`)
}

const addActivity = () => {
  ElMessage.success('添加农事记录')
}

const updateTime = () => {
  const now = new Date()
  currentTime.value = now.toLocaleTimeString('zh-CN')
}

const initCharts = () => {
  if (trendChartRef.value) {
    trendChart = echarts.init(trendChartRef.value)
    trendChart.setOption({
      tooltip: {
        trigger: 'axis',
        backgroundColor: 'rgba(13, 35, 57, 0.9)',
        borderColor: 'rgba(103, 194, 58, 0.3)',
        textStyle: { color: '#fff' }
      },
      legend: {
        data: ['溶解氧', '氨氮', 'pH值'],
        textStyle: { color: '#c0c4cc' },
        top: 0
      },
      grid: {
        left: '3%',
        right: '4%',
        bottom: '3%',
        top: '15%',
        containLabel: true
      },
      xAxis: {
        type: 'category',
        boundaryGap: false,
        data: ['00:00', '04:00', '08:00', '12:00', '16:00', '20:00', '24:00'],
        axisLine: { lineStyle: { color: 'rgba(103, 194, 58, 0.3)' } },
        axisLabel: { color: '#c0c4cc' }
      },
      yAxis: [
        {
          type: 'value',
          name: 'mg/L',
          axisLine: { show: false },
          splitLine: { lineStyle: { color: 'rgba(103, 194, 58, 0.1)' } },
          axisLabel: { color: '#909399' }
        },
        {
          type: 'value',
          name: 'pH',
          min: 6,
          max: 9,
          axisLine: { show: false },
          splitLine: { show: false },
          axisLabel: { color: '#909399' }
        }
      ],
      series: [
        {
          name: '溶解氧',
          type: 'line',
          smooth: true,
          data: [6.8, 6.5, 7.0, 7.5, 7.2, 7.0, 7.2],
          lineStyle: { color: '#409EFF', width: 2 },
          itemStyle: { color: '#409EFF' },
          areaStyle: {
            color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
              { offset: 0, color: 'rgba(64, 158, 255, 0.3)' },
              { offset: 1, color: 'rgba(64, 158, 255, 0)' }
            ])
          }
        },
        {
          name: '氨氮',
          type: 'line',
          smooth: true,
          data: [0.75, 0.78, 0.82, 0.85, 0.83, 0.80, 0.85],
          lineStyle: { color: '#E6A23C', width: 2 },
          itemStyle: { color: '#E6A23C' }
        },
        {
          name: 'pH值',
          type: 'line',
          smooth: true,
          yAxisIndex: 1,
          data: [7.6, 7.7, 7.8, 7.9, 7.8, 7.7, 7.8],
          lineStyle: { color: '#67C23A', width: 2 },
          itemStyle: { color: '#67C23A' }
        }
      ]
    })
  }
}

const handleResize = () => {
  trendChart?.resize()
}

let timer = null

onMounted(() => {
  updateTime()
  timer = setInterval(updateTime, 1000)
  initCharts()
  window.addEventListener('resize', handleResize)
})

onUnmounted(() => {
  if (timer) clearInterval(timer)
  window.removeEventListener('resize', handleResize)
  trendChart?.dispose()
})
</script>

<style lang="scss" scoped>
.pond-monitor {
  width: 100%;
  height: 100%;
  display: flex;
  flex-direction: column;
  gap: 16px;
  overflow: hidden;
}

.monitor-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 12px 16px;
  background: rgba(13, 35, 57, 0.85);
  border: 1px solid rgba(103, 194, 58, 0.3);
  border-radius: 8px;
  
  .pond-tabs {
    display: flex;
    gap: 8px;
    
    .pond-tab {
      display: flex;
      flex-direction: column;
      align-items: center;
      padding: 8px 16px;
      background: rgba(103, 194, 58, 0.05);
      border: 1px solid rgba(103, 194, 58, 0.2);
      border-radius: 8px;
      cursor: pointer;
      transition: all 0.3s ease;
      
      &:hover, &.active {
        background: rgba(103, 194, 58, 0.15);
        border-color: rgba(103, 194, 58, 0.5);
      }
      
      &.active {
        .pond-name {
          color: #67C23A;
        }
      }
      
      .pond-name {
        font-size: 14px;
        font-weight: 600;
        color: #fff;
      }
      
      .pond-species {
        font-size: 11px;
        color: #909399;
      }
      
      .pond-status {
        font-size: 10px;
        padding: 1px 6px;
        border-radius: 4px;
        margin-top: 4px;
        
        &.normal {
          background: rgba(103, 194, 58, 0.2);
          color: #67C23A;
        }
        
        &.warning {
          background: rgba(230, 162, 60, 0.2);
          color: #E6A23C;
        }
      }
    }
  }
  
  .header-actions {
    display: flex;
    gap: 12px;
  }
}

.monitor-body {
  flex: 1;
  display: flex;
  flex-direction: column;
  gap: 16px;
  overflow: hidden;
}

.top-section {
  display: flex;
  gap: 16px;
  height: 200px;
  
  .pond-overview {
    width: 320px;
    padding: 16px;
    background: rgba(13, 35, 57, 0.85);
    border: 1px solid rgba(103, 194, 58, 0.3);
    border-radius: 8px;
    
    .overview-header {
      display: flex;
      align-items: center;
      justify-content: space-between;
      margin-bottom: 16px;
      
      h3 {
        font-size: 16px;
        font-weight: 600;
        color: #fff;
        margin: 0;
      }
    }
    
    .overview-info {
      display: grid;
      grid-template-columns: repeat(3, 1fr);
      gap: 12px;
      
      .info-item {
        display: flex;
        flex-direction: column;
        
        .label {
          font-size: 11px;
          color: #909399;
        }
        
        .value {
          font-size: 14px;
          font-weight: 600;
          color: #67C23A;
          margin-top: 4px;
        }
      }
    }
  }
  
  .realtime-video {
    flex: 1;
    display: flex;
    flex-direction: column;
    background: rgba(13, 35, 57, 0.85);
    border: 1px solid rgba(103, 194, 58, 0.3);
    border-radius: 8px;
    overflow: hidden;
    
    .video-header {
      display: flex;
      align-items: center;
      justify-content: space-between;
      padding: 10px 16px;
      border-bottom: 1px solid rgba(103, 194, 58, 0.15);
      
      .title {
        display: flex;
        align-items: center;
        gap: 8px;
        font-size: 14px;
        font-weight: 600;
        color: #fff;
        
        .el-icon {
          color: #67C23A;
        }
      }
    }
    
    .video-container {
      flex: 1;
      position: relative;
      
      .video-placeholder {
        width: 100%;
        height: 100%;
        background: linear-gradient(135deg, rgba(13, 35, 57, 0.9) 0%, rgba(19, 50, 79, 0.9) 100%);
        display: flex;
        flex-direction: column;
        align-items: center;
        justify-content: center;
        position: relative;
        
        .video-icon {
          font-size: 48px;
          color: rgba(103, 194, 58, 0.3);
          margin-bottom: 12px;
        }
        
        span {
          color: #909399;
          font-size: 14px;
        }
        
        .video-overlay {
          position: absolute;
          top: 12px;
          left: 12px;
          display: flex;
          flex-direction: column;
          gap: 8px;
          
          .overlay-item {
            display: flex;
            align-items: center;
            gap: 6px;
            padding: 4px 10px;
            background: rgba(0, 0, 0, 0.5);
            border-radius: 4px;
            font-size: 12px;
            color: #fff;
            
            .el-icon {
              color: #67C23A;
            }
          }
        }
      }
    }
  }
}

.middle-section {
  display: flex;
  gap: 16px;
  height: 220px;
  
  .water-quality-panel {
    flex: 1;
    background: rgba(13, 35, 57, 0.85);
    border: 1px solid rgba(103, 194, 58, 0.3);
    border-radius: 8px;
    display: flex;
    flex-direction: column;
    
    .panel-header {
      display: flex;
      align-items: center;
      justify-content: space-between;
      padding: 10px 16px;
      border-bottom: 1px solid rgba(103, 194, 58, 0.15);
      
      .title {
        display: flex;
        align-items: center;
        gap: 8px;
        font-size: 14px;
        font-weight: 600;
        color: #fff;
        
        .el-icon {
          color: #67C23A;
        }
      }
    }
    
    .quality-grid {
      flex: 1;
      display: grid;
      grid-template-columns: repeat(3, 1fr);
      gap: 10px;
      padding: 12px;
      
      .quality-card {
        padding: 10px;
        background: rgba(103, 194, 58, 0.05);
        border: 1px solid rgba(103, 194, 58, 0.15);
        border-radius: 6px;
        
        &.warning {
          background: rgba(230, 162, 60, 0.1);
          border-color: rgba(230, 162, 60, 0.3);
        }
        
        .quality-header {
          display: flex;
          align-items: center;
          justify-content: space-between;
          margin-bottom: 6px;
          
          .quality-name {
            font-size: 12px;
            color: #c0c4cc;
          }
          
          .quality-status {
            font-size: 10px;
            padding: 1px 6px;
            border-radius: 4px;
            
            &.normal {
              background: rgba(103, 194, 58, 0.2);
              color: #67C23A;
            }
            
            &.warning {
              background: rgba(230, 162, 60, 0.2);
              color: #E6A23C;
            }
          }
        }
        
        .quality-body {
          margin-bottom: 6px;
          
          .quality-value {
            font-size: 22px;
            font-weight: 700;
            color: #fff;
          }
          
          .quality-unit {
            font-size: 12px;
            color: #909399;
            margin-left: 4px;
          }
        }
        
        .quality-footer {
          .quality-range {
            font-size: 10px;
            color: #606266;
            display: block;
            margin-bottom: 4px;
          }
        }
      }
    }
  }
  
  .trend-panel {
    width: 400px;
    background: rgba(13, 35, 57, 0.85);
    border: 1px solid rgba(103, 194, 58, 0.3);
    border-radius: 8px;
    display: flex;
    flex-direction: column;
    
    .panel-header {
      display: flex;
      align-items: center;
      justify-content: space-between;
      padding: 10px 16px;
      border-bottom: 1px solid rgba(103, 194, 58, 0.15);
      
      .title {
        display: flex;
        align-items: center;
        gap: 8px;
        font-size: 14px;
        font-weight: 600;
        color: #fff;
        
        .el-icon {
          color: #67C23A;
        }
      }
    }
    
    .chart-container {
      flex: 1;
      padding: 12px;
    }
  }
}

.bottom-section {
  flex: 1;
  display: flex;
  gap: 16px;
  min-height: 0;
  
  .device-panel, .ai-panel, .activity-panel {
    flex: 1;
    background: rgba(13, 35, 57, 0.85);
    border: 1px solid rgba(103, 194, 58, 0.3);
    border-radius: 8px;
    display: flex;
    flex-direction: column;
    
    .panel-header {
      display: flex;
      align-items: center;
      justify-content: space-between;
      padding: 10px 16px;
      border-bottom: 1px solid rgba(103, 194, 58, 0.15);
      
      .title {
        display: flex;
        align-items: center;
        gap: 8px;
        font-size: 14px;
        font-weight: 600;
        color: #fff;
        
        .el-icon {
          color: #67C23A;
        }
      }
    }
  }
  
  .device-grid {
    flex: 1;
    display: grid;
    grid-template-columns: repeat(2, 1fr);
    gap: 10px;
    padding: 12px;
    
    .device-card {
      display: flex;
      align-items: center;
      padding: 12px;
      background: rgba(103, 194, 58, 0.05);
      border-radius: 6px;
      
      .device-icon {
        width: 40px;
        height: 40px;
        border-radius: 8px;
        background: rgba(103, 194, 58, 0.1);
        display: flex;
        align-items: center;
        justify-content: center;
        margin-right: 12px;
        
        .el-icon {
          font-size: 20px;
          color: #909399;
        }
        
        &.active {
          background: rgba(103, 194, 58, 0.2);
          
          .el-icon {
            color: #67C23A;
          }
        }
      }
      
      .device-info {
        flex: 1;
        
        .device-name {
          display: block;
          font-size: 13px;
          color: #fff;
        }
        
        .device-status {
          font-size: 11px;
          
          &.on { color: #67C23A; }
          &.off { color: #909399; }
        }
      }
    }
  }
  
  .ai-content {
    flex: 1;
    padding: 12px;
    display: flex;
    flex-direction: column;
    gap: 10px;
    
    .ai-item {
      display: flex;
      flex-direction: column;
      padding: 10px;
      background: rgba(103, 194, 58, 0.05);
      border-radius: 6px;
      
      .ai-label {
        font-size: 11px;
        color: #909399;
        margin-bottom: 6px;
      }
      
      .ai-result {
        font-size: 13px;
        color: #c0c4cc;
        
        strong {
          color: #67C23A;
        }
        
        &.good {
          color: #67C23A;
          
          .el-icon {
            margin-right: 6px;
          }
        }
        
        &.warning {
          color: #E6A23C;
          
          .el-icon {
            margin-right: 6px;
          }
        }
      }
    }
  }
  
  .activity-list {
    flex: 1;
    padding: 12px;
    overflow: auto;
    
    .activity-item {
      display: flex;
      align-items: center;
      padding: 10px;
      background: rgba(103, 194, 58, 0.05);
      border-radius: 6px;
      margin-bottom: 8px;
      
      .activity-time {
        width: 50px;
        font-size: 12px;
        color: #67C23A;
        font-weight: 500;
      }
      
      .activity-content {
        flex: 1;
        
        .activity-type {
          display: block;
          font-size: 13px;
          color: #fff;
        }
        
        .activity-desc {
          font-size: 11px;
          color: #909399;
        }
      }
      
      .activity-status {
        font-size: 11px;
        padding: 2px 8px;
        border-radius: 4px;
        
        &.done {
          background: rgba(103, 194, 58, 0.2);
          color: #67C23A;
        }
        
        &.pending {
          background: rgba(230, 162, 60, 0.2);
          color: #E6A23C;
        }
      }
    }
  }
}
</style>
