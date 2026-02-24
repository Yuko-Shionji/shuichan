<template>
  <div class="cost-benefit">
    <el-card class="mb-4">
      <template #header>
        <div class="card-header">
          <span>成本收益助手</span>
          <div class="header-actions">
            <el-select v-model="timeRange" placeholder="时间范围" size="small" class="mr-2">
              <el-option label="本月" value="month" />
              <el-option label="本季度" value="quarter" />
              <el-option label="本年" value="year" />
              <el-option label="自定义" value="custom" />
            </el-select>
            <el-button type="primary" @click="refreshData" size="small">
              <el-icon><Refresh /></el-icon>
              刷新
            </el-button>
          </div>
        </div>
      </template>
      
      <div class="dashboard">
        <!-- 成本收益概览 -->
        <el-row :gutter="20" class="mb-4">
          <el-col :span="6">
            <el-card class="overview-card income">
              <div class="overview-icon">
                <el-icon><Coin /></el-icon>
              </div>
              <div class="overview-content">
                <div class="overview-label">总收入</div>
                <div class="overview-value">¥{{ overview.income.toLocaleString() }}</div>
                <div class="overview-change positive">+{{ overview.incomeChange }}%</div>
              </div>
            </el-card>
          </el-col>
          <el-col :span="6">
            <el-card class="overview-card cost">
              <div class="overview-icon">
                <el-icon><Box /></el-icon>
              </div>
              <div class="overview-content">
                <div class="overview-label">总成本</div>
                <div class="overview-value">¥{{ overview.cost.toLocaleString() }}</div>
                <div class="overview-change negative">+{{ overview.costChange }}%</div>
              </div>
            </el-card>
          </el-col>
          <el-col :span="6">
            <el-card class="overview-card profit">
              <div class="overview-icon">
                <el-icon><CircleCheck /></el-icon>
              </div>
              <div class="overview-content">
                <div class="overview-label">净利润</div>
                <div class="overview-value">¥{{ overview.profit.toLocaleString() }}</div>
                <div class="overview-change positive">+{{ overview.profitChange }}%</div>
              </div>
            </el-card>
          </el-col>
          <el-col :span="6">
            <el-card class="overview-card roi">
              <div class="overview-icon">
                <el-icon><TrendCharts /></el-icon>
              </div>
              <div class="overview-content">
                <div class="overview-label">投资回报率</div>
                <div class="overview-value">{{ overview.roi }}%</div>
                <div class="overview-change positive">+{{ overview.roiChange }}%</div>
              </div>
            </el-card>
          </el-col>
        </el-row>
        
        <!-- 成本收益分析图表 -->
        <el-row :gutter="20" class="mb-4">
          <el-col :span="12">
            <el-card class="mb-4">
              <template #header>
                <span>成本收益趋势</span>
              </template>
              <div ref="trendChartRef" class="trend-chart" style="height: 300px;"></div>
            </el-card>
          </el-col>
          <el-col :span="12">
            <el-card class="mb-4">
              <template #header>
                <span>成本构成分析</span>
              </template>
              <div ref="costChartRef" class="cost-chart" style="height: 300px;"></div>
            </el-card>
          </el-col>
        </el-row>
        
        <!-- 市场信息 -->
        <el-card class="mb-4">
          <template #header>
            <span>市场信息</span>
          </template>
          <div class="market-info">
            <el-table :data="marketPrices" style="width: 100%">
              <el-table-column prop="product" label="产品" />
              <el-table-column prop="price" label="当前价格" width="120">
                <template #default="scope">
                  ¥{{ scope.row.price.toFixed(2) }}/kg
                </template>
              </el-table-column>
              <el-table-column prop="change" label="价格变动" width="120">
                <template #default="scope">
                  <span :class="scope.row.change > 0 ? 'price-up' : 'price-down'">
                    {{ scope.row.change > 0 ? '+' : '' }}{{ scope.row.change }}%
                  </span>
                </template>
              </el-table-column>
              <el-table-column prop="market" label="市场" width="150" />
              <el-table-column prop="date" label="更新时间" width="180">
                <template #default="scope">
                  {{ formatDate(scope.row.date) }}
                </template>
              </el-table-column>
            </el-table>
          </div>
        </el-card>
        
        <!-- 出鱼时机推荐 -->
        <el-card class="mb-4">
          <template #header>
            <span>出鱼时机推荐</span>
          </template>
          <div class="harvest-recommendation">
            <div class="recommendation-content">
              <div class="recommendation-header">
                <el-icon><Grid /></el-icon>
                <h3>最佳出鱼时机分析</h3>
              </div>
              <div class="recommendation-details">
                <p>当前鱼群平均重量：{{ harvestRecommendation.avgWeight }}g</p>
                <p>当前市场价格：¥{{ harvestRecommendation.currentPrice }}/kg</p>
                <p>预计最佳出鱼时间：{{ harvestRecommendation.bestTime }}</p>
                <p>预计届时价格：¥{{ harvestRecommendation.expectedPrice }}/kg</p>
                <p>预计利润增长：<span class="profit-increase">+{{ harvestRecommendation.profitIncrease }}%</span></p>
                <el-button type="primary" size="small" @click="confirmHarvest">确认出鱼计划</el-button>
              </div>
            </div>
            <div class="price-trend">
              <h4>价格趋势预测</h4>
              <div ref="priceChartRef" class="price-chart" style="height: 200px;"></div>
            </div>
          </div>
        </el-card>
        
        <!-- 投入品分析 -->
        <el-card class="mb-4">
          <template #header>
            <span>投入品分析</span>
          </template>
          <div class="input-analysis">
            <el-table :data="inputData" style="width: 100%">
              <el-table-column prop="type" label="投入品类型" />
              <el-table-column prop="amount" label="使用量" width="120">
                <template #default="scope">
                  {{ scope.row.amount }}{{ scope.row.unit }}
                </template>
              </el-table-column>
              <el-table-column prop="cost" label="成本" width="120">
                <template #default="scope">
                  ¥{{ scope.row.cost.toLocaleString() }}
                </template>
              </el-table-column>
              <el-table-column prop="efficiency" label="使用效率" width="120">
                <template #default="scope">
                  <el-progress :percentage="scope.row.efficiency" :status="getEfficiencyStatus(scope.row.efficiency)" />
                </template>
              </el-table-column>
              <el-table-column prop="recommendation" label="优化建议" />
            </el-table>
          </div>
        </el-card>
      </div>
    </el-card>
    
    <!-- 确认出鱼计划对话框 -->
    <el-dialog
      v-model="harvestDialogVisible"
      title="确认出鱼计划"
      width="50%"
    >
      <el-form :model="harvestPlan" label-width="80px">
        <el-form-item label="出鱼时间">
          <el-date-picker v-model="harvestPlan.date" type="datetime" placeholder="选择出鱼时间" style="width: 100%" />
        </el-form-item>
        <el-form-item label="预计产量">
          <el-input v-model.number="harvestPlan.quantity" placeholder="预计产量(kg)" />
        </el-form-item>
        <el-form-item label="目标市场">
          <el-select v-model="harvestPlan.market" placeholder="选择目标市场">
            <el-option label="本地批发市场" value="local" />
            <el-option label="电商平台" value="online" />
            <el-option label="加工企业" value="processing" />
            <el-option label="其他" value="other" />
          </el-select>
        </el-form-item>
        <el-form-item label="备注">
          <el-input type="textarea" v-model="harvestPlan.remark" rows="3" placeholder="备注信息" />
        </el-form-item>
      </el-form>
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="harvestDialogVisible = false">取消</el-button>
          <el-button type="primary" @click="saveHarvestPlan">保存计划</el-button>
        </span>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted, onUnmounted, nextTick } from 'vue'
import { ElMessage } from 'element-plus'
import * as echarts from 'echarts'
import { Refresh, Coin, Box, CircleCheck, TrendCharts, Grid, Calendar } from '@element-plus/icons-vue'
import axios from 'axios'

// 图表引用
const trendChartRef = ref(null)
const costChartRef = ref(null)
const priceChartRef = ref(null)

// 图表实例
let trendChart = null
let costChart = null
let priceChart = null

// 时间范围
const timeRange = ref('month')

// 概览数据
const overview = ref({
  income: 125000,
  cost: 75000,
  profit: 50000,
  roi: 66.67,
  incomeChange: 12.5,
  costChange: 8.2,
  profitChange: 18.3,
  roiChange: 5.1
})

// 市场价格数据
const marketPrices = ref([
  {
    product: '草鱼',
    price: 12.5,
    change: 2.3,
    market: '宁德市批发市场',
    date: Date.now() - 86400000
  },
  {
    product: '鲢鱼',
    price: 8.2,
    change: -1.5,
    market: '宁德市批发市场',
    date: Date.now() - 86400000
  },
  {
    product: '鳙鱼',
    price: 9.8,
    change: 0.8,
    market: '宁德市批发市场',
    date: Date.now() - 86400000
  },
  {
    product: '鲫鱼',
    price: 15.6,
    change: 3.2,
    market: '宁德市批发市场',
    date: Date.now() - 86400000
  }
])

// 出鱼时机推荐
const harvestRecommendation = ref({
  avgWeight: 850,
  currentPrice: 12.5,
  bestTime: '2周后',
  expectedPrice: 13.8,
  profitIncrease: 23
})

// 投入品数据
const inputData = ref([
  {
    type: '饲料',
    amount: 5000,
    unit: 'kg',
    cost: 35000,
    efficiency: 85,
    recommendation: '当前饲料使用效率良好，建议继续使用现有品牌。'
  },
  {
    type: '药品',
    amount: 150,
    unit: 'kg',
    cost: 8000,
    efficiency: 75,
    recommendation: '药品使用效率一般，建议优化用药方案，减少不必要的用药。'
  },
  {
    type: '水电',
    amount: 20000,
    unit: 'kWh',
    cost: 12000,
    efficiency: 65,
    recommendation: '能源使用效率较低，建议优化增氧机等设备的运行时间，利用峰谷电价。'
  },
  {
    type: '其他',
    amount: 1,
    unit: '项',
    cost: 20000,
    efficiency: 80,
    recommendation: '其他成本控制良好，建议保持现有管理水平。'
  }
])

// 出鱼计划
const harvestDialogVisible = ref(false)
const harvestPlan = ref({
  date: new Date(),
  quantity: 5000,
  market: 'local',
  remark: ''
})

// 刷新数据
const refreshData = async () => {
  try {
    // 模拟数据加载
    await new Promise(resolve => setTimeout(resolve, 1000))
    
    // 更新图表
    renderTrendChart()
    renderCostChart()
    renderPriceChart()
    
    ElMessage.success('数据刷新成功')
  } catch (error) {
    ElMessage.error('数据刷新失败，请稍后重试')
    console.error('数据刷新失败:', error)
  }
}

// 确认出鱼计划
const confirmHarvest = () => {
  harvestDialogVisible.value = true
}

// 保存出鱼计划
const saveHarvestPlan = () => {
  if (!harvestPlan.value.date || !harvestPlan.value.quantity) {
    ElMessage.warning('请填写完整的出鱼计划信息')
    return
  }
  
  harvestDialogVisible.value = false
  ElMessage.success('出鱼计划保存成功')
  // 这里可以添加保存出鱼计划的逻辑
}

// 渲染成本收益趋势图表
const renderTrendChart = () => {
  if (!trendChartRef.value) return
  
  if (trendChart) {
    trendChart.dispose()
  }
  
  trendChart = echarts.init(trendChartRef.value)
  
  const option = {
    tooltip: {
      trigger: 'axis'
    },
    legend: {
      data: ['收入', '成本', '利润']
    },
    grid: {
      left: '3%',
      right: '4%',
      bottom: '3%',
      containLabel: true
    },
    xAxis: {
      type: 'category',
      boundaryGap: false,
      data: ['1月', '2月', '3月', '4月', '5月', '6月']
    },
    yAxis: {
      type: 'value'
    },
    series: [
      {
        name: '收入',
        type: 'line',
        data: [80000, 95000, 100000, 110000, 115000, 125000],
        itemStyle: {
          color: '#67c23a'
        }
      },
      {
        name: '成本',
        type: 'line',
        data: [50000, 55000, 60000, 65000, 70000, 75000],
        itemStyle: {
          color: '#f56c6c'
        }
      },
      {
        name: '利润',
        type: 'line',
        data: [30000, 40000, 40000, 45000, 45000, 50000],
        itemStyle: {
          color: '#409eff'
        }
      }
    ]
  }
  
  trendChart.setOption(option)
}

// 渲染成本构成图表
const renderCostChart = () => {
  if (!costChartRef.value) return
  
  if (costChart) {
    costChart.dispose()
  }
  
  costChart = echarts.init(costChartRef.value)
  
  const option = {
    tooltip: {
      trigger: 'item'
    },
    legend: {
      orient: 'vertical',
      left: 'left'
    },
    series: [
      {
        name: '成本构成',
        type: 'pie',
        radius: '60%',
        data: [
          { value: 35000, name: '饲料' },
          { value: 8000, name: '药品' },
          { value: 12000, name: '水电' },
          { value: 20000, name: '其他' }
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
  }
  
  costChart.setOption(option)
}

// 渲染价格趋势图表
const renderPriceChart = () => {
  if (!priceChartRef.value) return
  
  if (priceChart) {
    priceChart.dispose()
  }
  
  priceChart = echarts.init(priceChartRef.value)
  
  const option = {
    tooltip: {
      trigger: 'axis'
    },
    grid: {
      left: '3%',
      right: '4%',
      bottom: '3%',
      containLabel: true
    },
    xAxis: {
      type: 'category',
      boundaryGap: false,
      data: ['现在', '1周后', '2周后', '3周后', '4周后']
    },
    yAxis: {
      type: 'value'
    },
    series: [
      {
        name: '价格预测',
        type: 'line',
        data: [12.5, 13.0, 13.8, 13.5, 13.2],
        itemStyle: {
          color: '#409eff'
        },
        markPoint: {
          data: [
            { type: 'max', name: '最大值' }
          ]
        }
      }
    ]
  }
  
  priceChart.setOption(option)
}

// 获取效率状态
const getEfficiencyStatus = (efficiency) => {
  if (efficiency >= 80) return 'success'
  if (efficiency >= 60) return 'warning'
  return 'exception'
}

// 格式化日期
const formatDate = (timestamp) => {
  const date = new Date(timestamp)
  return date.toLocaleDateString('zh-CN')
}

// 监听窗口大小变化
const handleResize = () => {
  if (trendChart) {
    trendChart.resize()
  }
  if (costChart) {
    costChart.resize()
  }
  if (priceChart) {
    priceChart.resize()
  }
}

// 初始化
onMounted(async () => {
  await nextTick()
  renderTrendChart()
  renderCostChart()
  renderPriceChart()
  window.addEventListener('resize', handleResize)
})

// 清理
onUnmounted(() => {
  window.removeEventListener('resize', handleResize)
  if (trendChart) {
    trendChart.dispose()
  }
  if (costChart) {
    costChart.dispose()
  }
  if (priceChart) {
    priceChart.dispose()
  }
})
</script>

<style scoped>
.cost-benefit {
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

.overview-card {
  display: flex;
  align-items: center;
  padding: 16px;
  border-radius: 8px;
  background-color: #f9f9f9;
}

.overview-card.income {
  border-left: 4px solid #67c23a;
}

.overview-card.cost {
  border-left: 4px solid #f56c6c;
}

.overview-card.profit {
  border-left: 4px solid #409eff;
}

.overview-card.roi {
  border-left: 4px solid #e6a23c;
}

.overview-icon {
  width: 50px;
  height: 50px;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 24px;
  margin-right: 16px;
  background-color: #ecf5ff;
  color: #409eff;
}

.overview-content {
  flex: 1;
}

.overview-label {
  font-size: 14px;
  color: #909399;
  margin-bottom: 4px;
}

.overview-value {
  font-size: 24px;
  font-weight: bold;
  margin-bottom: 4px;
}

.overview-change {
  font-size: 12px;
}

.overview-change.positive {
  color: #67c23a;
}

.overview-change.negative {
  color: #f56c6c;
}

.trend-chart {
  width: 100%;
  height: 300px;
  border-radius: 4px;
}

.cost-chart {
  width: 100%;
  height: 300px;
  border-radius: 4px;
}

.price-up {
  color: #67c23a;
}

.price-down {
  color: #f56c6c;
}

.harvest-recommendation {
  display: flex;
  flex-wrap: wrap;
  gap: 20px;
}

.recommendation-content {
  flex: 1;
  min-width: 300px;
  padding: 16px;
  background-color: #f0f9eb;
  border-radius: 8px;
  border-left: 4px solid #67c23a;
}

.recommendation-header {
  display: flex;
  align-items: center;
  margin-bottom: 16px;
}

.recommendation-header el-icon {
  font-size: 20px;
  margin-right: 8px;
}

.recommendation-header h3 {
  font-size: 16px;
  margin: 0;
}

.recommendation-details {
  line-height: 1.6;
}

.recommendation-details p {
  margin-bottom: 8px;
}

.profit-increase {
  color: #67c23a;
  font-weight: bold;
}

.price-trend {
  flex: 1;
  min-width: 300px;
}

.price-chart {
  width: 100%;
  height: 200px;
  border-radius: 4px;
}

.input-analysis {
  padding: 16px;
}

.dialog-footer {
  width: 100%;
  display: flex;
  justify-content: flex-end;
}

.mb-4 {
  margin-bottom: 20px;
}
</style>
