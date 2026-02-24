<template>
  <div class="smart-warning">
    <el-card class="mb-4">
      <template #header>
        <div class="card-header">
          <span>智能预警中心</span>
          <div class="header-actions">
            <el-select v-model="warningLevel" placeholder="预警等级" size="small" class="mr-2">
              <el-option label="全部" value="all" />
              <el-option label="红色" value="danger" />
              <el-option label="黄色" value="warning" />
              <el-option label="蓝色" value="info" />
            </el-select>
            <el-button type="primary" @click="refreshData" size="small">
              <el-icon><Refresh /></el-icon>
              刷新
            </el-button>
          </div>
        </div>
      </template>
      
      <div class="dashboard">
        <!-- 预警统计卡片 -->
        <el-row :gutter="20" class="mb-4">
          <el-col :span="8">
            <el-card class="stat-card danger">
              <div class="stat-icon">
                <el-icon><Close /></el-icon>
              </div>
              <div class="stat-content">
                <div class="stat-label">红色预警</div>
                <div class="stat-value">{{ dangerCount }}</div>
                <div class="stat-desc">紧急风险，需立即处理</div>
              </div>
            </el-card>
          </el-col>
          <el-col :span="8">
            <el-card class="stat-card warning">
              <div class="stat-icon">
                <el-icon><Warning /></el-icon>
              </div>
              <div class="stat-content">
                <div class="stat-label">黄色预警</div>
                <div class="stat-value">{{ warningCount }}</div>
                <div class="stat-desc">中等风险，需关注处理</div>
              </div>
            </el-card>
          </el-col>
          <el-col :span="8">
            <el-card class="stat-card info">
              <div class="stat-icon">
                <el-icon><InfoFilled /></el-icon>
              </div>
              <div class="stat-content">
                <div class="stat-label">蓝色预警</div>
                <div class="stat-value">{{ infoCount }}</div>
                <div class="stat-desc">低风险，建议关注</div>
              </div>
            </el-card>
          </el-col>
        </el-row>
        
        <!-- 预警信息表格 -->
        <el-card class="mb-4">
          <template #header>
            <span>预警信息列表</span>
          </template>
          <el-table :data="filteredWarnings" style="width: 100%">
            <el-table-column prop="id" label="预警ID" width="100" />
            <el-table-column prop="title" label="预警标题" />
            <el-table-column prop="type" label="预警类型" width="120">
              <template #default="scope">
                <el-tag :type="getWarningType(scope.row.type)">{{ scope.row.type }}</el-tag>
              </template>
            </el-table-column>
            <el-table-column prop="level" label="预警等级" width="100">
              <template #default="scope">
                <el-tag :type="scope.row.level">{{ getLevelText(scope.row.level) }}</el-tag>
              </template>
            </el-table-column>
            <el-table-column prop="location" label="位置" width="150" />
            <el-table-column prop="time" label="预警时间" width="180">
              <template #default="scope">
                {{ formatTime(scope.row.time) }}
              </template>
            </el-table-column>
            <el-table-column prop="status" label="状态" width="100">
              <template #default="scope">
                <el-tag :type="scope.row.status === '未处理' ? 'info' : 'success'">{{ scope.row.status }}</el-tag>
              </template>
            </el-table-column>
            <el-table-column label="操作" width="120">
              <template #default="scope">
                <el-button size="small" @click="handleWarning(scope.row)">处理</el-button>
                <el-button size="small" type="primary" @click="viewDetails(scope.row)">详情</el-button>
              </template>
            </el-table-column>
          </el-table>
          <div class="pagination" style="margin-top: 20px;">
            <el-pagination
              layout="total, prev, pager, next"
              :total="filteredWarnings.length"
              :page-size="10"
              @current-change="handleCurrentChange"
            />
          </div>
        </el-card>
        
        <!-- 预警趋势图表 -->
        <el-row :gutter="20">
          <el-col :span="12">
            <el-card class="mb-4">
              <template #header>
                <span>预警趋势分析</span>
              </template>
              <div ref="trendChartRef" class="trend-chart" style="height: 300px;"></div>
            </el-card>
          </el-col>
          <el-col :span="12">
            <el-card class="mb-4">
              <template #header>
                <span>预警类型分布</span>
              </template>
              <div ref="typeChartRef" class="type-chart" style="height: 300px;"></div>
            </el-card>
          </el-col>
        </el-row>
      </div>
    </el-card>
    
    <!-- 预警详情对话框 -->
    <el-dialog
      v-model="dialogVisible"
      :title="currentWarning.title"
      width="60%"
    >
      <div class="warning-detail">
        <el-descriptions :column="2" border>
          <el-descriptions-item label="预警ID">{{ currentWarning.id }}</el-descriptions-item>
          <el-descriptions-item label="预警等级">
            <el-tag :type="currentWarning.level">{{ getLevelText(currentWarning.level) }}</el-tag>
          </el-descriptions-item>
          <el-descriptions-item label="预警类型">{{ currentWarning.type }}</el-descriptions-item>
          <el-descriptions-item label="预警时间">{{ formatTime(currentWarning.time) }}</el-descriptions-item>
          <el-descriptions-item label="预警位置" :span="2">{{ currentWarning.location }}</el-descriptions-item>
          <el-descriptions-item label="预警原因" :span="2">{{ currentWarning.reason }}</el-descriptions-item>
          <el-descriptions-item label="建议措施" :span="2">{{ currentWarning.suggestion }}</el-descriptions-item>
          <el-descriptions-item label="当前状态" :span="2">
            <el-tag :type="currentWarning.status === '未处理' ? 'info' : 'success'">{{ currentWarning.status }}</el-tag>
          </el-descriptions-item>
        </el-descriptions>
        
        <!-- 相关数据图表 -->
        <div v-if="currentWarning.type === '水质恶化'" class="related-data" style="margin-top: 20px;">
          <h4>相关水质数据</h4>
          <div ref="waterQualityChartRef" class="water-quality-chart" style="height: 200px;"></div>
        </div>
      </div>
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="dialogVisible = false">关闭</el-button>
          <el-button type="primary" @click="handleWarning(currentWarning)">处理预警</el-button>
        </span>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted, onUnmounted, nextTick, computed } from 'vue'
import { ElMessage } from 'element-plus'
import * as echarts from 'echarts'
import { Refresh, Warning, InfoFilled, Close } from '@element-plus/icons-vue'
import axios from 'axios'

// 图表引用
const trendChartRef = ref(null)
const typeChartRef = ref(null)
const waterQualityChartRef = ref(null)

// 图表实例
let trendChart = null
let typeChart = null
let waterQualityChart = null

// 预警等级过滤
const warningLevel = ref('all')

// 预警统计
const dangerCount = ref(5)
const warningCount = ref(12)
const infoCount = ref(20)

// 当前页面
const currentPage = ref(1)

// 对话框状态
const dialogVisible = ref(false)
const currentWarning = ref({})

// 预警数据
const warnings = ref([
  {
    id: 'W20260127001',
    title: '溶解氧严重不足',
    type: '水质恶化',
    level: 'danger',
    location: '福鼎市太姥山镇养殖区',
    time: Date.now() - 3600000,
    status: '未处理',
    reason: '溶解氧浓度低于3mg/L，属于严重缺氧状态',
    suggestion: '立即开启增氧机，增加换水频率，检查养殖密度'
  },
  {
    id: 'W20260127002',
    title: '氨氮超标',
    type: '水质恶化',
    level: 'warning',
    location: '蕉城区三都镇养殖区',
    time: Date.now() - 7200000,
    status: '未处理',
    reason: '氨氮浓度高于0.5mg/L，可能影响鱼类健康',
    suggestion: '增加换水，使用硝化细菌，减少饲料投喂量'
  },
  {
    id: 'W20260127003',
    title: '水温异常',
    type: '水质恶化',
    level: 'info',
    location: '霞浦县长春镇养殖区',
    time: Date.now() - 10800000,
    status: '已处理',
    reason: '水温高于30℃，可能影响鱼类食欲',
    suggestion: '增加换水，搭建遮阳棚，调整投喂时间'
  },
  {
    id: 'W20260127004',
    title: '病害风险预警',
    type: '病害预警',
    level: 'warning',
    location: '福安市赛岐镇养殖区',
    time: Date.now() - 14400000,
    status: '未处理',
    reason: '根据历史数据和当前环境，预测可能发生弧菌病',
    suggestion: '加强水质监测，使用有益菌，准备相应药物'
  },
  {
    id: 'W20260127005',
    title: '鱼群行为异常',
    type: '鱼群异常',
    level: 'info',
    location: '古田县黄田镇养殖区',
    time: Date.now() - 18000000,
    status: '已处理',
    reason: '鱼群活动异常，可能受到惊吓或环境变化影响',
    suggestion: '检查养殖环境，减少人为干扰，观察鱼群状态'
  }
])

// 过滤后的预警数据
const filteredWarnings = computed(() => {
  if (warningLevel.value === 'all') {
    return warnings.value
  }
  return warnings.value.filter(warning => warning.level === warningLevel.value)
})

// 刷新数据
const refreshData = async () => {
  try {
    // 模拟数据加载
    await new Promise(resolve => setTimeout(resolve, 1000))
    
    // 更新图表
    renderTrendChart()
    renderTypeChart()
    
    ElMessage.success('数据刷新成功')
  } catch (error) {
    ElMessage.error('数据刷新失败，请稍后重试')
    console.error('数据刷新失败:', error)
  }
}

// 处理预警
const handleWarning = (warning) => {
  // 模拟处理预警
  const index = warnings.value.findIndex(w => w.id === warning.id)
  if (index !== -1) {
    warnings.value[index].status = '已处理'
    ElMessage.success('预警处理成功')
  }
}

// 查看详情
const viewDetails = (warning) => {
  currentWarning.value = { ...warning }
  dialogVisible.value = true
  
  // 等待DOM更新后渲染图表
  nextTick(() => {
    if (warning.type === '水质恶化' && waterQualityChartRef.value) {
      renderWaterQualityChart()
    }
  })
}

// 处理分页
const handleCurrentChange = (page) => {
  currentPage.value = page
}

// 渲染预警趋势图表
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
      data: ['红色', '黄色', '蓝色']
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
      data: ['1月21日', '1月22日', '1月23日', '1月24日', '1月25日', '1月26日', '1月27日']
    },
    yAxis: {
      type: 'value'
    },
    series: [
      {
        name: '红色',
        type: 'line',
        stack: 'Total',
        data: [3, 2, 4, 5, 3, 4, 5],
        itemStyle: {
          color: '#f56c6c'
        }
      },
      {
        name: '黄色',
        type: 'line',
        stack: 'Total',
        data: [8, 10, 12, 9, 11, 10, 12],
        itemStyle: {
          color: '#e6a23c'
        }
      },
      {
        name: '蓝色',
        type: 'line',
        stack: 'Total',
        data: [15, 18, 20, 17, 19, 21, 20],
        itemStyle: {
          color: '#409eff'
        }
      }
    ]
  }
  
  trendChart.setOption(option)
}

// 渲染预警类型分布图表
const renderTypeChart = () => {
  if (!typeChartRef.value) return
  
  if (typeChart) {
    typeChart.dispose()
  }
  
  typeChart = echarts.init(typeChartRef.value)
  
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
        name: '预警类型',
        type: 'pie',
        radius: '60%',
        data: [
          { value: 15, name: '水质恶化' },
          { value: 8, name: '病害预警' },
          { value: 5, name: '鱼群异常' },
          { value: 4, name: '设备故障' },
          { value: 3, name: '其他' }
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
  
  typeChart.setOption(option)
}

// 渲染水质数据图表
const renderWaterQualityChart = () => {
  if (!waterQualityChartRef.value) return
  
  if (waterQualityChart) {
    waterQualityChart.dispose()
  }
  
  waterQualityChart = echarts.init(waterQualityChartRef.value)
  
  const option = {
    tooltip: {
      trigger: 'axis'
    },
    legend: {
      data: ['溶解氧', '氨氮', 'pH值']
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
      data: ['0时', '4时', '8时', '12时', '16时', '20时']
    },
    yAxis: {
      type: 'value'
    },
    series: [
      {
        name: '溶解氧',
        type: 'line',
        data: [4.2, 3.8, 3.5, 3.2, 3.0, 2.8],
        itemStyle: {
          color: '#409eff'
        }
      },
      {
        name: '氨氮',
        type: 'line',
        data: [0.2, 0.3, 0.4, 0.5, 0.6, 0.7],
        itemStyle: {
          color: '#f56c6c'
        }
      },
      {
        name: 'pH值',
        type: 'line',
        data: [7.2, 7.1, 7.0, 6.9, 6.8, 6.7],
        itemStyle: {
          color: '#67c23a'
        }
      }
    ]
  }
  
  waterQualityChart.setOption(option)
}

// 获取预警类型标签类型
const getWarningType = (type) => {
  switch (type) {
    case '水质恶化':
      return 'danger'
    case '病害预警':
      return 'warning'
    case '鱼群异常':
      return 'info'
    case '设备故障':
      return 'warning'
    default:
      return 'info'
  }
}

// 获取预警等级文本
const getLevelText = (level) => {
  switch (level) {
    case 'danger':
      return '红色'
    case 'warning':
      return '黄色'
    case 'info':
      return '蓝色'
    default:
      return '未知'
  }
}

// 格式化时间
const formatTime = (timestamp) => {
  const date = new Date(timestamp)
  return date.toLocaleString('zh-CN')
}

// 监听窗口大小变化
const handleResize = () => {
  if (trendChart) {
    trendChart.resize()
  }
  if (typeChart) {
    typeChart.resize()
  }
  if (waterQualityChart) {
    waterQualityChart.resize()
  }
}

// 初始化
onMounted(async () => {
  await nextTick()
  renderTrendChart()
  renderTypeChart()
  window.addEventListener('resize', handleResize)
})

// 清理
onUnmounted(() => {
  window.removeEventListener('resize', handleResize)
  if (trendChart) {
    trendChart.dispose()
  }
  if (typeChart) {
    typeChart.dispose()
  }
  if (waterQualityChart) {
    waterQualityChart.dispose()
  }
})
</script>

<style scoped>
.smart-warning {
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
  border-left: 4px solid transparent;
}

.stat-card.danger {
  border-left-color: #f56c6c;
  background-color: #fef0f0;
}

.stat-card.warning {
  border-left-color: #e6a23c;
  background-color: #fdf6ec;
}

.stat-card.info {
  border-left-color: #409eff;
  background-color: #ecf5ff;
}

.stat-icon {
  width: 60px;
  height: 60px;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 28px;
  margin-right: 20px;
}

.stat-card.danger .stat-icon {
  background-color: #fde2e2;
  color: #f56c6c;
}

.stat-card.warning .stat-icon {
  background-color: #fdebd0;
  color: #e6a23c;
}

.stat-card.info .stat-icon {
  background-color: #d9ecff;
  color: #409eff;
}

.stat-content {
  flex: 1;
}

.stat-label {
  font-size: 16px;
  font-weight: bold;
  margin-bottom: 4px;
}

.stat-value {
  font-size: 32px;
  font-weight: bold;
  margin-bottom: 4px;
}

.stat-desc {
  font-size: 14px;
  color: #909399;
}

.trend-chart {
  width: 100%;
  height: 300px;
  border-radius: 4px;
}

.type-chart {
  width: 100%;
  height: 300px;
  border-radius: 4px;
}

.water-quality-chart {
  width: 100%;
  height: 200px;
  border-radius: 4px;
}

.warning-detail {
  max-height: 500px;
  overflow-y: auto;
}

.pagination {
  display: flex;
  justify-content: flex-end;
}

.mb-4 {
  margin-bottom: 20px;
}
</style>
