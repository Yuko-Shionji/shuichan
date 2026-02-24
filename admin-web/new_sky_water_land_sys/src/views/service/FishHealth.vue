<template>
  <div class="fish-health-page">
    <div class="page-header">
      <div class="header-stats">
        <div class="stat-item">
          <span class="stat-value good">96.5%</span>
          <span class="stat-label">整体健康率</span>
        </div>
        <div class="stat-item">
          <span class="stat-value">2</span>
          <span class="stat-label">异常塘口</span>
        </div>
        <div class="stat-item">
          <span class="stat-value warning">3</span>
          <span class="stat-label">待处理预警</span>
        </div>
      </div>
      <div class="header-actions">
        <el-button type="success" :icon="Plus" @click="addRecord">添加检测记录</el-button>
        <el-button :icon="Download" @click="exportReport">导出报告</el-button>
      </div>
    </div>
    
    <div class="page-body">
      <div class="left-section">
        <div class="panel-card">
          <div class="card-header">
            <span class="title">塘口健康状态</span>
          </div>
          <div class="card-body">
            <div class="pond-list">
              <div 
                v-for="pond in pondHealthList" 
                :key="pond.id" 
                class="pond-item"
                :class="pond.status"
                @click="selectPond(pond)"
              >
                <div class="pond-info">
                  <span class="pond-name">{{ pond.name }}</span>
                  <span class="pond-species">{{ pond.species }}</span>
                </div>
                <div class="pond-health">
                  <el-progress 
                    type="circle" 
                    :percentage="pond.healthRate"
                    :width="50"
                    :stroke-width="4"
                    :color="pond.healthRate >= 95 ? '#67C23A' : '#E6A23C'"
                  >
                    <template #default="{ percentage }">
                      <span class="progress-text">{{ percentage }}%</span>
                    </template>
                  </el-progress>
                </div>
                <div class="pond-status">
                  <span class="status-dot" :class="pond.status"></span>
                  <span>{{ pond.statusText }}</span>
                </div>
              </div>
            </div>
          </div>
        </div>
      </div>
      
      <div class="center-section">
        <div class="panel-card full-height">
          <div class="card-header">
            <span class="title">多模态健康评估</span>
          </div>
          <div class="card-body" v-if="selectedPondData">
            <div class="health-overview">
              <div class="health-score">
                <el-progress 
                  type="dashboard" 
                  :percentage="selectedPondData.healthRate"
                  :width="120"
                  :stroke-width="10"
                  :color="selectedPondData.healthRate >= 95 ? '#67C23A' : '#E6A23C'"
                >
                  <template #default="{ percentage }">
                    <div class="score-content">
                      <span class="score-value">{{ percentage }}</span>
                      <span class="score-label">健康评分</span>
                    </div>
                  </template>
                </el-progress>
              </div>
              <div class="health-details">
                <div class="detail-item" v-for="item in healthDetails" :key="item.name">
                  <span class="detail-name">{{ item.name }}</span>
                  <el-progress 
                    :percentage="item.score" 
                    :stroke-width="8"
                    :color="item.score >= 80 ? '#67C23A' : item.score >= 60 ? '#E6A23C' : '#F56C6C'"
                  />
                  <span class="detail-score">{{ item.score }}分</span>
                </div>
              </div>
            </div>
            
            <div class="ai-analysis">
              <h4>AI行为分析</h4>
              <div class="analysis-grid">
                <div class="analysis-item" v-for="item in behaviorAnalysis" :key="item.name">
                  <span class="analysis-name">{{ item.name }}</span>
                  <span class="analysis-value" :class="item.status">{{ item.value }}</span>
                </div>
              </div>
            </div>
            
            <div class="disease-warning">
              <h4>病害风险预警</h4>
              <div class="warning-list">
                <div class="warning-item" v-for="item in diseaseWarnings" :key="item.name" :class="item.level">
                  <span class="warning-name">{{ item.name }}</span>
                  <span class="warning-risk">风险: {{ item.risk }}</span>
                  <el-button type="primary" text size="small" @click="viewDetail(item)">详情</el-button>
                </div>
              </div>
            </div>
            
            <div class="action-suggestions">
              <h4>AI建议措施</h4>
              <div class="suggestion-list">
                <div class="suggestion-item" v-for="(suggestion, index) in suggestions" :key="index">
                  <span class="suggestion-index">{{ index + 1 }}</span>
                  <span class="suggestion-text">{{ suggestion }}</span>
                </div>
              </div>
            </div>
          </div>
        </div>
      </div>
      
      <div class="right-section">
        <div class="panel-card">
          <div class="card-header">
            <span class="title">生物量统计</span>
          </div>
          <div class="card-body">
            <div ref="biomassChartRef" class="chart-container"></div>
          </div>
        </div>
        
        <div class="panel-card">
          <div class="card-header">
            <span class="title">近期检测记录</span>
          </div>
          <div class="card-body">
            <div class="record-list">
              <div class="record-item" v-for="record in recentRecords" :key="record.id">
                <div class="record-date">
                  <span class="date-day">{{ record.day }}</span>
                  <span class="date-month">{{ record.month }}</span>
                </div>
                <div class="record-content">
                  <span class="record-type">{{ record.type }}</span>
                  <span class="record-result" :class="record.result">{{ record.resultText }}</span>
                </div>
              </div>
            </div>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted, onUnmounted } from 'vue'
import { ElMessage } from 'element-plus'
import * as echarts from 'echarts'
import { Plus, Download } from '@element-plus/icons-vue'

const selectedPondData = ref(null)

const pondHealthList = ref([
  { id: 1, name: '1号塘', species: '生鱼', healthRate: 98, status: 'normal', statusText: '健康' },
  { id: 2, name: '2号塘', species: '生鱼', healthRate: 96, status: 'normal', statusText: '健康' },
  { id: 3, name: '3号塘', species: '罗虾', healthRate: 85, status: 'warning', statusText: '需关注' },
  { id: 4, name: '4号塘', species: '罗虾', healthRate: 97, status: 'normal', statusText: '健康' },
  { id: 5, name: '5号塘', species: '罗虾', healthRate: 94, status: 'normal', statusText: '健康' }
])

const healthDetails = ref([
  { name: '活动状态', score: 95 },
  { name: '摄食情况', score: 88 },
  { name: '体表状态', score: 92 },
  { name: '生长指标', score: 90 }
])

const behaviorAnalysis = ref([
  { name: '游泳活跃度', value: '正常', status: 'good' },
  { name: '摄食积极性', value: '良好', status: 'good' },
  { name: '集群行为', value: '正常', status: 'good' },
  { name: '呼吸频率', value: '正常', status: 'good' }
])

const diseaseWarnings = ref([
  { name: '细菌性感染', risk: '低', level: 'low' },
  { name: '寄生虫风险', risk: '中', level: 'medium' },
  { name: '缺氧应激', risk: '低', level: 'low' }
])

const suggestions = ref([
  '继续保持当前投喂策略，观察摄食情况',
  '定期检测水质，保持溶解氧稳定',
  '建议7天后进行一次抽样检查'
])

const recentRecords = ref([
  { id: 1, day: '15', month: '3月', type: '常规检测', result: 'normal', resultText: '正常' },
  { id: 2, day: '12', month: '3月', type: '抽样检查', result: 'normal', resultText: '正常' },
  { id: 3, day: '08', month: '3月', type: '病害筛查', result: 'normal', resultText: '正常' },
  { id: 4, day: '01', month: '3月', type: '常规检测', result: 'warning', resultText: '关注' }
])

const biomassChartRef = ref(null)
let biomassChart = null

const selectPond = (pond) => {
  selectedPondData.value = pond
}

const addRecord = () => {
  ElMessage.success('添加检测记录')
}

const exportReport = () => {
  ElMessage.success('报告导出中...')
}

const viewDetail = (item) => {
  ElMessage.info(`查看${item.name}详情`)
}

const initCharts = () => {
  if (biomassChartRef.value) {
    biomassChart = echarts.init(biomassChartRef.value)
    biomassChart.setOption({
      tooltip: {
        trigger: 'item',
        backgroundColor: 'rgba(13, 35, 57, 0.9)',
        borderColor: 'rgba(103, 194, 58, 0.3)',
        textStyle: { color: '#fff' }
      },
      series: [{
        type: 'pie',
        radius: ['40%', '65%'],
        center: ['50%', '50%'],
        data: [
          { value: 8500, name: '当前生物量', itemStyle: { color: '#67C23A' } },
          { value: 6500, name: '预估增长', itemStyle: { color: 'rgba(103, 194, 58, 0.3)' } }
        ],
        label: {
          show: true,
          formatter: '{b}\n{c}斤',
          color: '#c0c4cc'
        }
      }]
    })
  }
}

const handleResize = () => {
  biomassChart?.resize()
}

onMounted(() => {
  selectedPondData.value = pondHealthList.value[0]
  initCharts()
  window.addEventListener('resize', handleResize)
})

onUnmounted(() => {
  window.removeEventListener('resize', handleResize)
  biomassChart?.dispose()
})
</script>

<style lang="scss" scoped>
.fish-health-page {
  width: 100%;
  height: 100%;
  display: flex;
  flex-direction: column;
  gap: 16px;
  overflow: hidden;
}

.page-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 16px;
  background: rgba(13, 35, 57, 0.85);
  border: 1px solid rgba(103, 194, 58, 0.3);
  border-radius: 8px;
  
  .header-stats {
    display: flex;
    gap: 40px;
    
    .stat-item {
      display: flex;
      flex-direction: column;
      
      .stat-value {
        font-size: 24px;
        font-weight: 700;
        color: #fff;
        
        &.good { color: #67C23A; }
        &.warning { color: #E6A23C; }
      }
      
      .stat-label {
        font-size: 12px;
        color: #909399;
      }
    }
  }
}

.page-body {
  flex: 1;
  display: flex;
  gap: 16px;
  overflow: hidden;
  
  .left-section { width: 280px; flex-shrink: 0; }
  .center-section { flex: 1; }
  .right-section { width: 280px; display: flex; flex-direction: column; gap: 16px; flex-shrink: 0; }
}

.panel-card {
  background: rgba(13, 35, 57, 0.85);
  border: 1px solid rgba(103, 194, 58, 0.3);
  border-radius: 8px;
  display: flex;
  flex-direction: column;
  overflow: hidden;
  
  &.full-height { height: 100%; }
  
  .card-header {
    display: flex;
    align-items: center;
    justify-content: space-between;
    padding: 12px 16px;
    border-bottom: 1px solid rgba(103, 194, 58, 0.15);
    
    .title {
      font-size: 14px;
      font-weight: 600;
      color: #fff;
    }
  }
  
  .card-body {
    flex: 1;
    padding: 16px;
    overflow: auto;
  }
}

.pond-list {
  display: flex;
  flex-direction: column;
  gap: 10px;
  
  .pond-item {
    display: flex;
    align-items: center;
    padding: 12px;
    background: rgba(103, 194, 58, 0.05);
    border-radius: 8px;
    cursor: pointer;
    transition: all 0.3s ease;
    
    &:hover, &.active {
      background: rgba(103, 194, 58, 0.15);
    }
    
    .pond-info {
      flex: 1;
      
      .pond-name {
        display: block;
        font-size: 14px;
        font-weight: 500;
        color: #fff;
      }
      
      .pond-species {
        font-size: 11px;
        color: #909399;
      }
    }
    
    .pond-status {
      display: flex;
      align-items: center;
      gap: 6px;
      font-size: 11px;
      
      .status-dot {
        width: 6px;
        height: 6px;
        border-radius: 50%;
        
        &.normal { background: #67C23A; }
        &.warning { background: #E6A23C; }
      }
    }
  }
}

.health-overview {
  display: flex;
  gap: 24px;
  margin-bottom: 24px;
  
  .health-score {
    .score-content {
      display: flex;
      flex-direction: column;
      align-items: center;
      
      .score-value {
        font-size: 28px;
        font-weight: 700;
        color: #fff;
      }
      
      .score-label {
        font-size: 12px;
        color: #909399;
      }
    }
  }
  
  .health-details {
    flex: 1;
    
    .detail-item {
      display: flex;
      align-items: center;
      margin-bottom: 12px;
      
      .detail-name {
        width: 80px;
        font-size: 12px;
        color: #909399;
      }
      
      .el-progress {
        flex: 1;
        margin: 0 12px;
      }
      
      .detail-score {
        width: 40px;
        font-size: 12px;
        font-weight: 500;
        color: #67C23A;
        text-align: right;
      }
    }
  }
}

.ai-analysis, .disease-warning, .action-suggestions {
  margin-bottom: 20px;
  
  h4 {
    font-size: 13px;
    color: #fff;
    margin: 0 0 12px 0;
    padding-left: 10px;
    border-left: 3px solid #67C23A;
  }
}

.analysis-grid {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 10px;
  
  .analysis-item {
    display: flex;
    justify-content: space-between;
    padding: 10px;
    background: rgba(103, 194, 58, 0.05);
    border-radius: 6px;
    
    .analysis-name {
      font-size: 12px;
      color: #909399;
    }
    
    .analysis-value {
      font-size: 12px;
      font-weight: 500;
      
      &.good { color: #67C23A; }
      &.warning { color: #E6A23C; }
    }
  }
}

.warning-list {
  .warning-item {
    display: flex;
    align-items: center;
    padding: 10px;
    background: rgba(103, 194, 58, 0.05);
    border-radius: 6px;
    margin-bottom: 8px;
    
    .warning-name {
      flex: 1;
      font-size: 12px;
      color: #fff;
    }
    
    .warning-risk {
      font-size: 11px;
      color: #909399;
      margin-right: 10px;
    }
    
    &.medium {
      background: rgba(230, 162, 60, 0.1);
    }
  }
}

.suggestion-list {
  .suggestion-item {
    display: flex;
    align-items: flex-start;
    margin-bottom: 10px;
    
    .suggestion-index {
      width: 20px;
      height: 20px;
      border-radius: 50%;
      background: rgba(103, 194, 58, 0.2);
      color: #67C23A;
      font-size: 11px;
      display: flex;
      align-items: center;
      justify-content: center;
      margin-right: 10px;
      flex-shrink: 0;
    }
    
    .suggestion-text {
      font-size: 12px;
      color: #c0c4cc;
      line-height: 1.5;
    }
  }
}

.chart-container {
  width: 100%;
  height: 180px;
}

.record-list {
  .record-item {
    display: flex;
    align-items: center;
    padding: 10px;
    background: rgba(103, 194, 58, 0.05);
    border-radius: 6px;
    margin-bottom: 8px;
    
    .record-date {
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
    
    .record-content {
      flex: 1;
      
      .record-type {
        display: block;
        font-size: 12px;
        color: #fff;
      }
      
      .record-result {
        font-size: 11px;
        
        &.normal { color: #67C23A; }
        &.warning { color: #E6A23C; }
      }
    }
  }
}
</style>
