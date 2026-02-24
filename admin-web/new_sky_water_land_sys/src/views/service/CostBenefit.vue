<template>
  <div class="cost-benefit">
    <div class="page-header">
      <div class="header-title">
        <h2>成本收益分析</h2>
        <span>精准核算 · 智能分析 · 效益优化</span>
      </div>
      <div class="header-actions">
        <el-select v-model="selectedPeriod" placeholder="选择周期" style="width: 140px">
          <el-option label="本月" value="month" />
          <el-option label="本季度" value="quarter" />
          <el-option label="本年度" value="year" />
          <el-option label="自定义" value="custom" />
        </el-select>
        <el-button type="success" :icon="Download" @click="exportReport">导出报表</el-button>
      </div>
    </div>
    
    <div class="stats-cards">
      <div class="stat-card revenue">
        <div class="stat-icon">
          <el-icon><TrendCharts /></el-icon>
        </div>
        <div class="stat-content">
          <span class="stat-label">总收入</span>
          <span class="stat-value">¥{{ formatNumber(summaryStats.totalRevenue) }}</span>
          <span class="stat-trend up">
            <el-icon><Top /></el-icon>
            +12.5%
          </span>
        </div>
      </div>
      <div class="stat-card cost">
        <div class="stat-icon">
          <el-icon><Wallet /></el-icon>
        </div>
        <div class="stat-content">
          <span class="stat-label">总成本</span>
          <span class="stat-value">¥{{ formatNumber(summaryStats.totalCost) }}</span>
          <span class="stat-trend down">
            <el-icon><Bottom /></el-icon>
            -5.2%
          </span>
        </div>
      </div>
      <div class="stat-card profit">
        <div class="stat-icon">
          <el-icon><Coin /></el-icon>
        </div>
        <div class="stat-content">
          <span class="stat-label">净利润</span>
          <span class="stat-value">¥{{ formatNumber(summaryStats.netProfit) }}</span>
          <span class="stat-trend up">
            <el-icon><Top /></el-icon>
            +18.3%
          </span>
        </div>
      </div>
      <div class="stat-card rate">
        <div class="stat-icon">
          <el-icon><DataAnalysis /></el-icon>
        </div>
        <div class="stat-content">
          <span class="stat-label">利润率</span>
          <span class="stat-value">{{ summaryStats.profitRate }}%</span>
          <span class="stat-trend up">
            <el-icon><Top /></el-icon>
            +3.2%
          </span>
        </div>
      </div>
    </div>
    
    <div class="page-body">
      <div class="left-section">
        <div class="panel-card">
          <div class="card-header">
            <span class="title"><el-icon><PieChart /></el-icon> 成本构成</span>
          </div>
          <div class="card-body">
            <div ref="costPieChartRef" class="chart-container"></div>
            <div class="cost-breakdown">
              <div class="breakdown-item" v-for="item in costBreakdown" :key="item.name">
                <div class="breakdown-color" :style="{ background: item.color }"></div>
                <span class="breakdown-name">{{ item.name }}</span>
                <span class="breakdown-value">¥{{ formatNumber(item.value) }}</span>
                <span class="breakdown-percent">{{ item.percent }}%</span>
              </div>
            </div>
          </div>
        </div>
        
        <div class="panel-card">
          <div class="card-header">
            <span class="title"><el-icon><List /></el-icon> 成本明细</span>
          </div>
          <div class="card-body">
            <el-table :data="costDetails" style="width: 100%" size="small">
              <el-table-column prop="category" label="类别" width="80" />
              <el-table-column prop="item" label="项目" />
              <el-table-column prop="amount" label="金额" width="100">
                <template #default="{ row }">
                  <span class="amount">¥{{ formatNumber(row.amount) }}</span>
                </template>
              </el-table-column>
              <el-table-column prop="percent" label="占比" width="70">
                <template #default="{ row }">
                  <span>{{ row.percent }}%</span>
                </template>
              </el-table-column>
            </el-table>
          </div>
        </div>
      </div>
      
      <div class="center-section">
        <div class="panel-card full-height">
          <div class="card-header">
            <span class="title"><el-icon><DataLine /></el-icon> 收益趋势</span>
            <el-radio-group v-model="chartType" size="small">
              <el-radio-button label="month">月度</el-radio-button>
              <el-radio-button label="quarter">季度</el-radio-button>
              <el-radio-button label="year">年度</el-radio-button>
            </el-radio-group>
          </div>
          <div class="card-body">
            <div ref="trendChartRef" class="trend-chart"></div>
          </div>
        </div>
      </div>
      
      <div class="right-section">
        <div class="panel-card">
          <div class="card-header">
            <span class="title"><el-icon><Cpu /></el-icon> AI效益分析</span>
          </div>
          <div class="card-body">
            <div class="ai-analysis">
              <div class="analysis-item">
                <span class="analysis-label">成本优化建议</span>
                <div class="analysis-content">
                  <el-icon class="icon-success"><CircleCheck /></el-icon>
                  <span>饲料成本可优化约8%，建议调整投喂策略</span>
                </div>
              </div>
              <div class="analysis-item">
                <span class="analysis-label">收益提升空间</span>
                <div class="analysis-content">
                  <el-icon class="icon-warning"><Warning /></el-icon>
                  <span>预计可提升15%，建议优化养殖周期</span>
                </div>
              </div>
              <div class="analysis-item">
                <span class="analysis-label">风险提示</span>
                <div class="analysis-content">
                  <el-icon class="icon-danger"><WarningFilled /></el-icon>
                  <span>饲料价格波动风险，建议提前储备</span>
                </div>
              </div>
            </div>
          </div>
        </div>
        
        <div class="panel-card">
          <div class="card-header">
            <span class="title"><el-icon><TrendCharts /></el-icon> 品种效益对比</span>
          </div>
          <div class="card-body">
            <div ref="compareChartRef" class="chart-container"></div>
          </div>
        </div>
        
        <div class="panel-card">
          <div class="card-header">
            <span class="title"><el-icon><Document /></el-icon> 效能指标</span>
          </div>
          <div class="card-body">
            <div class="kpi-list">
              <div class="kpi-item" v-for="kpi in kpiList" :key="kpi.name">
                <span class="kpi-name">{{ kpi.name }}</span>
                <div class="kpi-bar">
                  <el-progress 
                    :percentage="kpi.percent" 
                    :stroke-width="8"
                    :color="kpi.color"
                    :show-text="false"
                  />
                </div>
                <span class="kpi-value">{{ kpi.value }}</span>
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
import { 
  Download, TrendCharts, Wallet, Coin, DataAnalysis, 
  Top, Bottom, PieChart, List, DataLine, Cpu, 
  CircleCheck, Warning, WarningFilled, Document 
} from '@element-plus/icons-vue'

const selectedPeriod = ref('month')
const chartType = ref('month')

const summaryStats = ref({
  totalRevenue: 856000,
  totalCost: 523000,
  netProfit: 333000,
  profitRate: 38.9
})

const costBreakdown = ref([
  { name: '饲料成本', value: 268000, percent: 51.2, color: '#409EFF' },
  { name: '苗种成本', value: 98000, percent: 18.7, color: '#67C23A' },
  { name: '人工成本', value: 72000, percent: 13.8, color: '#E6A23C' },
  { name: '设备折旧', value: 45000, percent: 8.6, color: '#F56C6C' },
  { name: '水电费用', value: 28000, percent: 5.4, color: '#909399' },
  { name: '其他费用', value: 12000, percent: 2.3, color: '#764ba2' }
])

const costDetails = ref([
  { category: '饲料', item: '膨化配合饲料', amount: 180000, percent: 34.4 },
  { category: '饲料', item: '冰鲜饵料', amount: 88000, percent: 16.8 },
  { category: '苗种', item: '生鱼苗', amount: 65000, percent: 12.4 },
  { category: '苗种', item: '罗虾苗', amount: 33000, percent: 6.3 },
  { category: '人工', item: '养殖工人工资', amount: 54000, percent: 10.3 },
  { category: '人工', item: '技术人员工资', amount: 18000, percent: 3.5 },
  { category: '设备', item: '增氧机折旧', amount: 25000, percent: 4.8 },
  { category: '水电', item: '电费', amount: 22000, percent: 4.2 }
])

const kpiList = ref([
  { name: '饲料转化率', value: '1.35:1', percent: 85, color: '#67C23A' },
  { name: '成活率', value: '96.5%', percent: 96, color: '#67C23A' },
  { name: '单位产量', value: '1250斤/亩', percent: 78, color: '#409EFF' },
  { name: '投资回报率', value: '63.7%', percent: 64, color: '#E6A23C' }
])

const costPieChartRef = ref(null)
const trendChartRef = ref(null)
const compareChartRef = ref(null)
let costPieChart = null
let trendChart = null
let compareChart = null

const formatNumber = (num) => {
  return num.toLocaleString('zh-CN')
}

const exportReport = () => {
  ElMessage.success('报表导出中...')
}

const initCharts = () => {
  if (costPieChartRef.value) {
    costPieChart = echarts.init(costPieChartRef.value)
    costPieChart.setOption({
      tooltip: {
        trigger: 'item',
        backgroundColor: 'rgba(13, 35, 57, 0.9)',
        borderColor: 'rgba(103, 194, 58, 0.3)',
        textStyle: { color: '#fff' },
        formatter: '{b}: ¥{c} ({d}%)'
      },
      series: [{
        type: 'pie',
        radius: ['45%', '70%'],
        center: ['50%', '50%'],
        avoidLabelOverlap: false,
        itemStyle: {
          borderRadius: 6,
          borderColor: 'rgba(13, 35, 57, 0.8)',
          borderWidth: 2
        },
        label: { show: false },
        data: costBreakdown.value.map(item => ({
          value: item.value,
          name: item.name,
          itemStyle: { color: item.color }
        }))
      }]
    })
  }
  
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
        data: ['收入', '成本', '利润'],
        textStyle: { color: '#c0c4cc' },
        top: 0
      },
      grid: {
        left: '3%',
        right: '4%',
        bottom: '3%',
        top: '12%',
        containLabel: true
      },
      xAxis: {
        type: 'category',
        data: ['1月', '2月', '3月', '4月', '5月', '6月', '7月', '8月', '9月', '10月', '11月', '12月'],
        axisLine: { lineStyle: { color: 'rgba(103, 194, 58, 0.3)' } },
        axisLabel: { color: '#c0c4cc' }
      },
      yAxis: {
        type: 'value',
        axisLine: { show: false },
        splitLine: { lineStyle: { color: 'rgba(103, 194, 58, 0.1)' } },
        axisLabel: { 
          color: '#909399',
          formatter: (value) => (value / 10000) + '万'
        }
      },
      series: [
        {
          name: '收入',
          type: 'bar',
          data: [420, 380, 520, 680, 750, 820, 856, 780, 650, 580, 450, 520],
          itemStyle: { color: '#67C23A', borderRadius: [4, 4, 0, 0] }
        },
        {
          name: '成本',
          type: 'bar',
          data: [280, 260, 320, 380, 420, 450, 523, 480, 400, 360, 300, 340],
          itemStyle: { color: '#E6A23C', borderRadius: [4, 4, 0, 0] }
        },
        {
          name: '利润',
          type: 'line',
          data: [140, 120, 200, 300, 330, 370, 333, 300, 250, 220, 150, 180],
          lineStyle: { color: '#409EFF', width: 2 },
          itemStyle: { color: '#409EFF' }
        }
      ]
    })
  }
  
  if (compareChartRef.value) {
    compareChart = echarts.init(compareChartRef.value)
    compareChart.setOption({
      tooltip: {
        trigger: 'axis',
        backgroundColor: 'rgba(13, 35, 57, 0.9)',
        borderColor: 'rgba(103, 194, 58, 0.3)',
        textStyle: { color: '#fff' }
      },
      legend: {
        data: ['利润率', '单位收益'],
        textStyle: { color: '#c0c4cc' },
        top: 0
      },
      radar: {
        indicator: [
          { name: '生鱼', max: 100 },
          { name: '罗虾', max: 100 },
          { name: '草鱼', max: 100 },
          { name: '鲈鱼', max: 100 }
        ],
        axisLine: { lineStyle: { color: 'rgba(103, 194, 58, 0.3)' } },
        splitLine: { lineStyle: { color: 'rgba(103, 194, 58, 0.1)' } },
        splitArea: { show: false },
        axisName: { color: '#c0c4cc' }
      },
      series: [{
        type: 'radar',
        data: [
          {
            value: [45, 42, 35, 48],
            name: '利润率',
            lineStyle: { color: '#67C23A' },
            itemStyle: { color: '#67C23A' },
            areaStyle: { color: 'rgba(103, 194, 58, 0.2)' }
          },
          {
            value: [78, 65, 55, 72],
            name: '单位收益',
            lineStyle: { color: '#409EFF' },
            itemStyle: { color: '#409EFF' },
            areaStyle: { color: 'rgba(64, 158, 255, 0.2)' }
          }
        ]
      }]
    })
  }
}

const handleResize = () => {
  costPieChart?.resize()
  trendChart?.resize()
  compareChart?.resize()
}

onMounted(() => {
  initCharts()
  window.addEventListener('resize', handleResize)
})

onUnmounted(() => {
  window.removeEventListener('resize', handleResize)
  costPieChart?.dispose()
  trendChart?.dispose()
  compareChart?.dispose()
})
</script>

<style lang="scss" scoped>
.cost-benefit {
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

.stats-cards {
  display: flex;
  gap: 16px;
  
  .stat-card {
    flex: 1;
    display: flex;
    align-items: center;
    padding: 16px;
    background: rgba(13, 35, 57, 0.85);
    border: 1px solid rgba(103, 194, 58, 0.3);
    border-radius: 8px;
    
    .stat-icon {
      width: 50px;
      height: 50px;
      border-radius: 12px;
      display: flex;
      align-items: center;
      justify-content: center;
      margin-right: 16px;
      
      .el-icon {
        font-size: 24px;
        color: #fff;
      }
    }
    
    .stat-content {
      flex: 1;
      
      .stat-label {
        display: block;
        font-size: 12px;
        color: #909399;
      }
      
      .stat-value {
        display: block;
        font-size: 24px;
        font-weight: 700;
        color: #fff;
        margin: 4px 0;
      }
      
      .stat-trend {
        display: inline-flex;
        align-items: center;
        gap: 4px;
        font-size: 12px;
        
        &.up { color: #67C23A; }
        &.down { color: #F56C6C; }
      }
    }
    
    &.revenue .stat-icon { background: linear-gradient(135deg, #67C23A 0%, #529b2e 100%); }
    &.cost .stat-icon { background: linear-gradient(135deg, #E6A23C 0%, #cf9236 100%); }
    &.profit .stat-icon { background: linear-gradient(135deg, #409EFF 0%, #337ecc 100%); }
    &.rate .stat-icon { background: linear-gradient(135deg, #764ba2 0%, #667eea 100%); }
  }
}

.page-body {
  flex: 1;
  display: flex;
  gap: 16px;
  overflow: hidden;
  
  .left-section {
    width: 340px;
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
    width: 320px;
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

.chart-container {
  width: 100%;
  height: 160px;
}

.trend-chart {
  width: 100%;
  height: 100%;
  min-height: 300px;
}

.cost-breakdown {
  margin-top: 16px;
  
  .breakdown-item {
    display: flex;
    align-items: center;
    padding: 8px 0;
    border-bottom: 1px solid rgba(103, 194, 58, 0.1);
    
    &:last-child {
      border-bottom: none;
    }
    
    .breakdown-color {
      width: 12px;
      height: 12px;
      border-radius: 3px;
      margin-right: 10px;
    }
    
    .breakdown-name {
      flex: 1;
      font-size: 12px;
      color: #c0c4cc;
    }
    
    .breakdown-value {
      font-size: 12px;
      font-weight: 500;
      color: #fff;
      margin-right: 10px;
    }
    
    .breakdown-percent {
      font-size: 11px;
      color: #909399;
      width: 40px;
      text-align: right;
    }
  }
}

.amount {
  color: #E6A23C;
  font-weight: 500;
}

.ai-analysis {
  .analysis-item {
    margin-bottom: 16px;
    
    .analysis-label {
      display: block;
      font-size: 12px;
      color: #909399;
      margin-bottom: 8px;
    }
    
    .analysis-content {
      display: flex;
      align-items: flex-start;
      gap: 8px;
      padding: 10px;
      background: rgba(103, 194, 58, 0.05);
      border-radius: 6px;
      font-size: 12px;
      color: #c0c4cc;
      line-height: 1.5;
      
      .icon-success { color: #67C23A; }
      .icon-warning { color: #E6A23C; }
      .icon-danger { color: #F56C6C; }
    }
  }
}

.kpi-list {
  .kpi-item {
    display: flex;
    align-items: center;
    margin-bottom: 12px;
    
    .kpi-name {
      width: 80px;
      font-size: 12px;
      color: #c0c4cc;
    }
    
    .kpi-bar {
      flex: 1;
      margin: 0 12px;
    }
    
    .kpi-value {
      width: 80px;
      font-size: 12px;
      font-weight: 600;
      color: #67C23A;
      text-align: right;
    }
  }
}
</style>
