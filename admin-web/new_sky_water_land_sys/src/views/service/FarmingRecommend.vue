<template>
  <div class="farming-recommend">
    <div class="recommend-header">
      <div class="header-title">
        <h2>农事活动智能推荐</h2>
        <span>基于AI的精准养殖决策支持</span>
      </div>
      <div class="header-actions">
        <el-button type="success" :icon="Refresh" @click="refreshRecommend">刷新推荐</el-button>
        <el-button :icon="Calendar" @click="viewCalendar">日程日历</el-button>
      </div>
    </div>
    
    <div class="recommend-body">
      <div class="left-section">
        <div class="panel-card">
          <div class="card-header">
            <span class="title"><el-icon><Cpu /></el-icon> AI智能分析</span>
          </div>
          <div class="card-body">
            <div class="ai-summary">
              <div class="summary-item">
                <div class="summary-icon good">
                  <el-icon><CircleCheck /></el-icon>
                </div>
                <div class="summary-content">
                  <span class="summary-label">整体养殖状态</span>
                  <span class="summary-value good">良好</span>
                </div>
              </div>
              <div class="summary-item">
                <div class="summary-icon warning">
                  <el-icon><Warning /></el-icon>
                </div>
                <div class="summary-content">
                  <span class="summary-label">需关注事项</span>
                  <span class="summary-value">3项</span>
                </div>
              </div>
              <div class="summary-item">
                <div class="summary-icon info">
                  <el-icon><Bell /></el-icon>
                </div>
                <div class="summary-content">
                  <span class="summary-label">今日待办</span>
                  <span class="summary-value">8项</span>
                </div>
              </div>
            </div>
            
            <div class="ai-insights">
              <h4>AI洞察</h4>
              <div class="insight-item" v-for="(insight, index) in aiInsights" :key="index">
                <el-icon :class="insight.type"><component :is="insight.icon" /></el-icon>
                <span>{{ insight.content }}</span>
              </div>
            </div>
          </div>
        </div>
        
        <div class="panel-card">
          <div class="card-header">
            <span class="title"><el-icon><TrendCharts /></el-icon> 养殖周期分析</span>
          </div>
          <div class="card-body">
            <div ref="cycleChartRef" class="chart-container"></div>
          </div>
        </div>
      </div>
      
      <div class="center-section">
        <div class="panel-card full-height">
          <div class="card-header">
            <span class="title">今日推荐任务</span>
            <el-radio-group v-model="taskFilter" size="small">
              <el-radio-button label="all">全部</el-radio-button>
              <el-radio-button label="feeding">投喂</el-radio-button>
              <el-radio-button label="water">水质</el-radio-button>
              <el-radio-button label="health">健康</el-radio-button>
            </el-radio-group>
          </div>
          <div class="card-body">
            <div class="task-list">
              <div 
                v-for="task in filteredTasks" 
                :key="task.id" 
                class="task-card"
                :class="task.priority"
              >
                <div class="task-header">
                  <div class="task-type">
                    <el-tag :type="getTaskTagType(task.category)" size="small">
                      {{ task.categoryText }}
                    </el-tag>
                    <span class="task-priority" :class="task.priority">
                      {{ task.priorityText }}
                    </span>
                  </div>
                  <span class="task-time">{{ task.scheduledTime }}</span>
                </div>
                
                <div class="task-content">
                  <h4 class="task-title">{{ task.title }}</h4>
                  <p class="task-desc">{{ task.description }}</p>
                  
                  <div class="task-detail" v-if="task.details">
                    <div class="detail-item" v-for="(value, key) in task.details" :key="key">
                      <span class="detail-label">{{ key }}:</span>
                      <span class="detail-value">{{ value }}</span>
                    </div>
                  </div>
                </div>
                
                <div class="task-ai-reason">
                  <el-icon class="ai-icon"><Cpu /></el-icon>
                  <span>{{ task.aiReason }}</span>
                </div>
                
                <div class="task-actions">
                  <el-button type="success" size="small" @click="executeTask(task)">
                    <el-icon><CircleCheck /></el-icon>
                    执行
                  </el-button>
                  <el-button size="small" @click="modifyTask(task)">
                    <el-icon><Edit /></el-icon>
                    调整
                  </el-button>
                  <el-button size="small" @click="skipTask(task)">
                    <el-icon><Close /></el-icon>
                    跳过
                  </el-button>
                </div>
              </div>
            </div>
          </div>
        </div>
      </div>
      
      <div class="right-section">
        <div class="panel-card">
          <div class="card-header">
            <span class="title"><el-icon><Sunny /></el-icon> 天气影响</span>
          </div>
          <div class="card-body">
            <div class="weather-info">
              <div class="weather-current">
                <span class="weather-icon">☀️</span>
                <div class="weather-detail">
                  <span class="temperature">28℃</span>
                  <span class="weather-desc">晴朗</span>
                </div>
              </div>
              <div class="weather-params">
                <div class="param-item">
                  <span class="param-label">湿度</span>
                  <span class="param-value">65%</span>
                </div>
                <div class="param-item">
                  <span class="param-label">气压</span>
                  <span class="param-value">1013hPa</span>
                </div>
                <div class="param-item">
                  <span class="param-label">风速</span>
                  <span class="param-value">3.2m/s</span>
                </div>
              </div>
            </div>
            <div class="weather-impact">
              <h5>对养殖的影响</h5>
              <div class="impact-item good">
                <el-icon><CircleCheck /></el-icon>
                <span>适宜投喂，鱼类活跃度高</span>
              </div>
              <div class="impact-item warning">
                <el-icon><Warning /></el-icon>
                <span>午后水温可能升高，注意增氧</span>
              </div>
            </div>
          </div>
        </div>
        
        <div class="panel-card">
          <div class="card-header">
            <span class="title"><el-icon><Clock /></el-icon> 近期任务</span>
          </div>
          <div class="card-body">
            <div class="upcoming-list">
              <div class="upcoming-item" v-for="item in upcomingTasks" :key="item.id">
                <div class="upcoming-date">
                  <span class="date-day">{{ item.day }}</span>
                  <span class="date-month">{{ item.month }}</span>
                </div>
                <div class="upcoming-content">
                  <span class="upcoming-title">{{ item.title }}</span>
                  <span class="upcoming-pond">{{ item.pond }}</span>
                </div>
              </div>
            </div>
          </div>
        </div>
        
        <div class="panel-card">
          <div class="card-header">
            <span class="title"><el-icon><DataLine /></el-icon> 执行统计</span>
          </div>
          <div class="card-body">
            <div ref="statsChartRef" class="chart-container"></div>
            <div class="stats-summary">
              <div class="stat-item">
                <span class="stat-label">本周执行率</span>
                <span class="stat-value">92.5%</span>
              </div>
              <div class="stat-item">
                <span class="stat-label">AI采纳率</span>
                <span class="stat-value">88.3%</span>
              </div>
            </div>
          </div>
        </div>
      </div>
    </div>
    
    <el-dialog
      v-model="executeDialogVisible"
      title="任务执行确认"
      width="500px"
      :close-on-click-modal="false"
    >
      <div class="execute-form" v-if="currentTask">
        <el-descriptions :column="1" border>
          <el-descriptions-item label="任务类型">{{ currentTask.categoryText }}</el-descriptions-item>
          <el-descriptions-item label="任务内容">{{ currentTask.title }}</el-descriptions-item>
          <el-descriptions-item label="执行时间">{{ currentTask.scheduledTime }}</el-descriptions-item>
        </el-descriptions>
        
        <el-form :model="executeForm" label-width="100px" style="margin-top: 20px">
          <el-form-item label="执行情况">
            <el-radio-group v-model="executeForm.result">
              <el-radio label="completed">已完成</el-radio>
              <el-radio label="partial">部分完成</el-radio>
              <el-radio label="skipped">已跳过</el-radio>
            </el-radio-group>
          </el-form-item>
          <el-form-item label="执行备注">
            <el-input
              v-model="executeForm.remark"
              type="textarea"
              :rows="3"
              placeholder="请输入执行备注..."
            />
          </el-form-item>
        </el-form>
      </div>
      
      <template #footer>
        <el-button @click="executeDialogVisible = false">取消</el-button>
        <el-button type="success" @click="confirmExecute">确认执行</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, computed, onMounted, onUnmounted } from 'vue'
import { ElMessage } from 'element-plus'
import * as echarts from 'echarts'
import { 
  Refresh, Calendar, Cpu, CircleCheck, Warning, Bell, 
  TrendCharts, Sunny, Clock, DataLine, Edit, Close 
} from '@element-plus/icons-vue'

const taskFilter = ref('all')
const executeDialogVisible = ref(false)
const currentTask = ref(null)

const executeForm = ref({
  result: 'completed',
  remark: ''
})

const aiInsights = ref([
  { type: 'warning', icon: 'Warning', content: '3号塘氨氮持续偏高，建议今日换水20%' },
  { type: 'info', icon: 'Bell', content: '生鱼已养殖60天，预计15天后可上市' },
  { type: 'good', icon: 'CircleCheck', content: '罗虾生长速度良好，超出预期8%' }
])

const taskList = ref([
  {
    id: 1,
    category: 'feeding',
    categoryText: '投喂',
    priority: 'high',
    priorityText: '高优先',
    title: '上午投喂',
    description: '根据鱼群活跃度和水温，建议投喂饲料',
    scheduledTime: '06:30',
    details: { '投喂量': '15kg', '饲料类型': '膨化料', '投喂方式': '自动投饵机' },
    aiReason: '基于昨日摄食量、当前水温和天气预测，AI推荐此投喂量可满足鱼群需求且避免浪费'
  },
  {
    id: 2,
    category: 'water',
    categoryText: '水质管理',
    priority: 'high',
    priorityText: '高优先',
    title: '3号塘换水',
    description: '氨氮浓度偏高，需要进行部分换水',
    scheduledTime: '08:00',
    details: { '换水量': '20%', '换水方式': '底部排水+注水', '预计耗时': '2小时' },
    aiReason: '3号塘氨氮连续3日检测值偏高，结合水质预测模型，建议换水20%可有效降低氨氮浓度'
  },
  {
    id: 3,
    category: 'health',
    categoryText: '健康检查',
    priority: 'medium',
    priorityText: '中优先',
    title: '鱼群健康巡检',
    description: '日常巡塘，观察鱼群活动和摄食情况',
    scheduledTime: '09:00',
    details: { '检查项目': '活动状态、体表观察、摄食情况', '巡塘路线': '1-5号塘' },
    aiReason: '根据养殖周期和季节特点，建议每日上午进行健康巡检，及时发现异常'
  },
  {
    id: 4,
    category: 'feeding',
    categoryText: '投喂',
    priority: 'medium',
    priorityText: '中优先',
    title: '下午投喂',
    description: '根据上午摄食情况调整下午投喂量',
    scheduledTime: '17:30',
    details: { '投喂量': '待定', '饲料类型': '膨化料' },
    aiReason: '下午投喂量将根据上午摄食情况和下午水温动态调整，AI会在16:00给出具体建议'
  },
  {
    id: 5,
    category: 'water',
    categoryText: '水质管理',
    priority: 'low',
    priorityText: '低优先',
    title: '水质检测',
    description: '常规水质参数检测',
    scheduledTime: '14:00',
    details: { '检测项目': '溶解氧、氨氮、pH、亚硝酸盐', '检测方式': '便携式检测仪' },
    aiReason: '每日定时检测可建立水质变化趋势，为AI模型提供更准确的数据支撑'
  }
])

const upcomingTasks = ref([
  { id: 1, day: '16', month: '3月', title: '病害预防用药', pond: '全部塘口' },
  { id: 2, day: '18', month: '3月', title: '3号塘清淤', pond: '3号塘' },
  { id: 3, day: '20', month: '3月', title: '生鱼分塘', pond: '1-2号塘' },
  { id: 4, day: '25', month: '3月', title: '设备检修', pond: '全部设备' }
])

const filteredTasks = computed(() => {
  if (taskFilter.value === 'all') return taskList.value
  return taskList.value.filter(t => t.category === taskFilter.value)
})

const cycleChartRef = ref(null)
const statsChartRef = ref(null)
let cycleChart = null
let statsChart = null

const getTaskTagType = (category) => {
  const types = {
    feeding: 'success',
    water: 'primary',
    health: 'warning'
  }
  return types[category] || ''
}

const refreshRecommend = () => {
  ElMessage.success('AI推荐已刷新')
}

const viewCalendar = () => {
  ElMessage.success('打开日程日历')
}

const executeTask = (task) => {
  currentTask.value = task
  executeDialogVisible.value = true
}

const confirmExecute = () => {
  ElMessage.success('任务执行已记录')
  executeDialogVisible.value = false
}

const modifyTask = (task) => {
  ElMessage.info(`调整任务: ${task.title}`)
}

const skipTask = (task) => {
  ElMessage.info(`跳过任务: ${task.title}`)
}

const initCharts = () => {
  if (cycleChartRef.value) {
    cycleChart = echarts.init(cycleChartRef.value)
    cycleChart.setOption({
      tooltip: {
        trigger: 'item',
        backgroundColor: 'rgba(13, 35, 57, 0.9)',
        borderColor: 'rgba(103, 194, 58, 0.3)',
        textStyle: { color: '#fff' }
      },
      series: [{
        type: 'pie',
        radius: ['50%', '70%'],
        center: ['50%', '50%'],
        avoidLabelOverlap: false,
        itemStyle: {
          borderRadius: 6,
          borderColor: 'rgba(13, 35, 57, 0.8)',
          borderWidth: 2
        },
        label: {
          show: true,
          position: 'center',
          formatter: '养殖周期\n60天',
          fontSize: 14,
          fontWeight: 'bold',
          color: '#fff'
        },
        data: [
          { value: 60, name: '已养殖', itemStyle: { color: '#67C23A' } },
          { value: 15, name: '剩余', itemStyle: { color: 'rgba(103, 194, 58, 0.3)' } }
        ]
      }]
    })
  }
  
  if (statsChartRef.value) {
    statsChart = echarts.init(statsChartRef.value)
    statsChart.setOption({
      tooltip: {
        trigger: 'axis',
        backgroundColor: 'rgba(13, 35, 57, 0.9)',
        borderColor: 'rgba(103, 194, 58, 0.3)',
        textStyle: { color: '#fff' }
      },
      grid: {
        left: '3%',
        right: '4%',
        bottom: '3%',
        top: '10%',
        containLabel: true
      },
      xAxis: {
        type: 'category',
        data: ['周一', '周二', '周三', '周四', '周五', '周六', '周日'],
        axisLine: { lineStyle: { color: 'rgba(103, 194, 58, 0.3)' } },
        axisLabel: { color: '#c0c4cc', fontSize: 10 }
      },
      yAxis: {
        type: 'value',
        axisLine: { show: false },
        splitLine: { lineStyle: { color: 'rgba(103, 194, 58, 0.1)' } },
        axisLabel: { color: '#909399' }
      },
      series: [{
        type: 'bar',
        data: [12, 10, 14, 8, 15, 6, 4],
        itemStyle: {
          color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
            { offset: 0, color: '#67C23A' },
            { offset: 1, color: 'rgba(103, 194, 58, 0.3)' }
          ]),
          borderRadius: [4, 4, 0, 0]
        },
        barWidth: '50%'
      }]
    })
  }
}

const handleResize = () => {
  cycleChart?.resize()
  statsChart?.resize()
}

onMounted(() => {
  initCharts()
  window.addEventListener('resize', handleResize)
})

onUnmounted(() => {
  window.removeEventListener('resize', handleResize)
  cycleChart?.dispose()
  statsChart?.dispose()
})
</script>

<style lang="scss" scoped>
.farming-recommend {
  width: 100%;
  height: 100%;
  display: flex;
  flex-direction: column;
  gap: 16px;
  overflow: hidden;
}

.recommend-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 16px;
  background: rgba(13, 35, 57, 0.85);
  border: 1px solid rgba(103, 194, 58, 0.3);
  border-radius: 8px;
  
  .header-title {
    h2 {
      font-size: 18px;
      font-weight: 600;
      color: #fff;
      margin: 0 0 4px 0;
    }
    
    span {
      font-size: 12px;
      color: #909399;
    }
  }
  
  .header-actions {
    display: flex;
    gap: 12px;
  }
}

.recommend-body {
  flex: 1;
  display: flex;
  gap: 16px;
  overflow: hidden;
  
  .left-section {
    width: 320px;
    display: flex;
    flex-direction: column;
    gap: 16px;
    flex-shrink: 0;
  }
  
  .center-section {
    flex: 1;
    min-width: 0;
  }
  
  .right-section {
    width: 280px;
    display: flex;
    flex-direction: column;
    gap: 16px;
    flex-shrink: 0;
  }
}

.panel-card {
  background: rgba(13, 35, 57, 0.85);
  border: 1px solid rgba(103, 194, 58, 0.3);
  border-radius: 8px;
  display: flex;
  flex-direction: column;
  overflow: hidden;
  
  &.full-height {
    height: 100%;
  }
  
  .card-header {
    display: flex;
    align-items: center;
    justify-content: space-between;
    padding: 12px 16px;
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
  
  .card-body {
    flex: 1;
    padding: 16px;
    overflow: auto;
  }
}

.ai-summary {
  display: flex;
  flex-direction: column;
  gap: 10px;
  margin-bottom: 16px;
  
  .summary-item {
    display: flex;
    align-items: center;
    padding: 10px;
    background: rgba(103, 194, 58, 0.05);
    border-radius: 6px;
    
    .summary-icon {
      width: 36px;
      height: 36px;
      border-radius: 8px;
      display: flex;
      align-items: center;
      justify-content: center;
      margin-right: 12px;
      
      .el-icon {
        font-size: 18px;
        color: #fff;
      }
      
      &.good { background: rgba(103, 194, 58, 0.3); }
      &.warning { background: rgba(230, 162, 60, 0.3); }
      &.info { background: rgba(64, 158, 255, 0.3); }
    }
    
    .summary-content {
      flex: 1;
      
      .summary-label {
        display: block;
        font-size: 11px;
        color: #909399;
      }
      
      .summary-value {
        font-size: 16px;
        font-weight: 600;
        color: #fff;
        
        &.good { color: #67C23A; }
      }
    }
  }
}

.ai-insights {
  h4 {
    font-size: 13px;
    color: #fff;
    margin: 0 0 10px 0;
    padding-left: 10px;
    border-left: 3px solid #67C23A;
  }
  
  .insight-item {
    display: flex;
    align-items: flex-start;
    gap: 8px;
    padding: 8px;
    background: rgba(103, 194, 58, 0.05);
    border-radius: 6px;
    margin-bottom: 8px;
    font-size: 12px;
    color: #c0c4cc;
    line-height: 1.5;
    
    .el-icon {
      margin-top: 2px;
      
      &.good { color: #67C23A; }
      &.warning { color: #E6A23C; }
      &.info { color: #409EFF; }
    }
  }
}

.chart-container {
  width: 100%;
  height: 150px;
}

.task-list {
  display: flex;
  flex-direction: column;
  gap: 12px;
  
  .task-card {
    padding: 16px;
    background: rgba(13, 35, 57, 0.6);
    border: 1px solid rgba(103, 194, 58, 0.2);
    border-radius: 8px;
    border-left: 3px solid;
    
    &.high { border-left-color: #F56C6C; }
    &.medium { border-left-color: #E6A23C; }
    &.low { border-left-color: #67C23A; }
    
    .task-header {
      display: flex;
      align-items: center;
      justify-content: space-between;
      margin-bottom: 10px;
      
      .task-type {
        display: flex;
        align-items: center;
        gap: 8px;
        
        .task-priority {
          font-size: 10px;
          padding: 1px 6px;
          border-radius: 4px;
          
          &.high {
            background: rgba(245, 108, 108, 0.2);
            color: #F56C6C;
          }
          
          &.medium {
            background: rgba(230, 162, 60, 0.2);
            color: #E6A23C;
          }
          
          &.low {
            background: rgba(103, 194, 58, 0.2);
            color: #67C23A;
          }
        }
      }
      
      .task-time {
        font-size: 12px;
        color: #67C23A;
        font-weight: 500;
      }
    }
    
    .task-content {
      margin-bottom: 10px;
      
      .task-title {
        font-size: 14px;
        font-weight: 600;
        color: #fff;
        margin: 0 0 6px 0;
      }
      
      .task-desc {
        font-size: 12px;
        color: #909399;
        margin: 0 0 10px 0;
      }
      
      .task-detail {
        display: flex;
        flex-wrap: wrap;
        gap: 12px;
        padding: 10px;
        background: rgba(103, 194, 58, 0.05);
        border-radius: 6px;
        
        .detail-item {
          .detail-label {
            font-size: 11px;
            color: #909399;
          }
          
          .detail-value {
            font-size: 12px;
            font-weight: 500;
            color: #67C23A;
            margin-left: 4px;
          }
        }
      }
    }
    
    .task-ai-reason {
      display: flex;
      align-items: flex-start;
      gap: 8px;
      padding: 10px;
      background: rgba(64, 158, 255, 0.1);
      border-radius: 6px;
      margin-bottom: 12px;
      font-size: 11px;
      color: #c0c4cc;
      line-height: 1.5;
      
      .ai-icon {
        color: #409EFF;
        margin-top: 2px;
      }
    }
    
    .task-actions {
      display: flex;
      gap: 8px;
    }
  }
}

.weather-info {
  .weather-current {
    display: flex;
    align-items: center;
    margin-bottom: 12px;
    
    .weather-icon {
      font-size: 36px;
      margin-right: 12px;
    }
    
    .weather-detail {
      .temperature {
        display: block;
        font-size: 24px;
        font-weight: 700;
        color: #fff;
      }
      
      .weather-desc {
        font-size: 12px;
        color: #909399;
      }
    }
  }
  
  .weather-params {
    display: flex;
    gap: 16px;
    margin-bottom: 16px;
    
    .param-item {
      .param-label {
        display: block;
        font-size: 11px;
        color: #909399;
      }
      
      .param-value {
        font-size: 14px;
        font-weight: 500;
        color: #fff;
      }
    }
  }
}

.weather-impact {
  h5 {
    font-size: 12px;
    color: #fff;
    margin: 0 0 10px 0;
  }
  
  .impact-item {
    display: flex;
    align-items: center;
    gap: 8px;
    padding: 8px;
    background: rgba(103, 194, 58, 0.05);
    border-radius: 6px;
    margin-bottom: 8px;
    font-size: 12px;
    
    &.good {
      color: #67C23A;
    }
    
    &.warning {
      color: #E6A23C;
    }
  }
}

.upcoming-list {
  .upcoming-item {
    display: flex;
    align-items: center;
    padding: 10px;
    background: rgba(103, 194, 58, 0.05);
    border-radius: 6px;
    margin-bottom: 8px;
    
    .upcoming-date {
      width: 40px;
      height: 40px;
      background: linear-gradient(135deg, #67C23A 0%, #529b2e 100%);
      border-radius: 6px;
      display: flex;
      flex-direction: column;
      align-items: center;
      justify-content: center;
      margin-right: 12px;
      
      .date-day {
        font-size: 14px;
        font-weight: 700;
        color: #fff;
        line-height: 1;
      }
      
      .date-month {
        font-size: 10px;
        color: rgba(255, 255, 255, 0.8);
      }
    }
    
    .upcoming-content {
      flex: 1;
      
      .upcoming-title {
        display: block;
        font-size: 12px;
        color: #fff;
      }
      
      .upcoming-pond {
        font-size: 11px;
        color: #909399;
      }
    }
  }
}

.stats-summary {
  display: flex;
  gap: 16px;
  margin-top: 12px;
  
  .stat-item {
    flex: 1;
    text-align: center;
    
    .stat-label {
      display: block;
      font-size: 11px;
      color: #909399;
    }
    
    .stat-value {
      font-size: 18px;
      font-weight: 700;
      color: #67C23A;
    }
  }
}

.execute-form {
  :deep(.el-descriptions) {
    .el-descriptions__label {
      color: #909399;
    }
    .el-descriptions__content {
      color: #fff;
    }
  }
}
</style>
