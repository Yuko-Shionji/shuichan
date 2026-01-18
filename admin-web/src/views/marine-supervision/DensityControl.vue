<template>
  <div class="density-control-container">
    <!-- 页面标题 -->
    <div class="page-header">
      <h2>{{ $route.meta.title }}</h2>
      <div class="header-actions">
        <el-select v-model="selectedArea" placeholder="选择养殖区域" style="width: 150px; margin-right: 10px;">
          <el-option label="宁德海域" value="ningde" />
          <el-option label="福州海域" value="fuzhou" />
          <el-option label="厦门海域" value="xiamen" />
        </el-select>
        <el-select v-model="selectedBreed" placeholder="选择养殖品种" style="width: 150px; margin-right: 10px;">
          <el-option label="鱼类" value="fish" />
          <el-option label="虾类" value="shrimp" />
          <el-option label="贝类" value="shellfish" />
        </el-select>
        <el-button type="primary" @click="refreshData" :icon="Refresh">
          刷新数据
        </el-button>
        <el-dropdown trigger="click" style="margin-left: 10px;">
          <el-button type="success">
            导出报告 <el-icon class="el-icon--right"><ArrowDown /></el-icon>
          </el-button>
          <template #dropdown>
            <el-dropdown-menu>
              <el-dropdown-item @click="exportReport('pdf')">PDF格式</el-dropdown-item>
              <el-dropdown-item @click="exportReport('excel')">Excel格式</el-dropdown-item>
              <el-dropdown-item @click="exportReport('text')">文本格式</el-dropdown-item>
            </el-dropdown-menu>
          </template>
        </el-dropdown>
        <el-button type="warning" @click="openSettingDialog" :icon="Setting">
          配置
        </el-button>
      </div>
    </div>
    
    <!-- 实时监测数据概览 -->
    <div class="real-time-overview">
      <el-card shadow="hover" class="overview-card" v-for="(item, index) in realtimeStats" :key="index">
        <div class="overview-item">
          <div class="item-value">
            {{ item.value }}
            <span class="item-unit">{{ item.unit }}</span>
          </div>
          <div class="item-label">{{ item.name }}</div>
          <div class="item-status" :class="item.status === '正常' ? 'status-normal' : (item.status === '预警' ? 'status-warning' : 'status-alarm')">
            <el-icon v-if="item.status === '正常'">
              <Check /></el-icon>
            <el-icon v-else-if="item.status === '预警'">
              <Warning /></el-icon>
            <el-icon v-else>
              <Close /></el-icon>
            {{ item.status }}
          </div>
        </div>
      </el-card>
    </div>
    
    <!-- 数据可视化仪表盘 -->
    <div class="dashboard">
      <!-- 密度热力图 -->
      <el-card shadow="hover" class="chart-card">
        <template #header>
          <div class="card-header">
            <span>养殖密度热力图</span>
          </div>
        </template>
        <div ref="heatmapChart" class="chart-container"></div>
      </el-card>
      
      <!-- 密度趋势图 -->
      <el-card shadow="hover" class="chart-card">
        <template #header>
          <div class="card-header">
            <span>密度变化趋势</span>
            <el-select v-model="timeRange" placeholder="时间范围" size="small" style="margin-left: 10px; width: 100px;">
              <el-option label="近24小时" value="24h" />
              <el-option label="近7天" value="7d" />
              <el-option label="近30天" value="30d" />
            </el-select>
          </div>
        </template>
        <div ref="trendChart" class="chart-container"></div>
      </el-card>
    </div>
    
    <!-- 预警信息和历史数据 -->
    <div class="data-section">
      <!-- 预警信息 -->
      <el-card shadow="hover" class="data-card">
        <template #header>
          <div class="card-header">
            <span>密度预警信息</span>
            <el-badge :value="alarmRecords.length" type="danger" :max="99" />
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
          <el-table-column prop="time" label="时间" width="150" />
          <el-table-column prop="location" label="位置" width="120" />
          <el-table-column prop="density" label="当前密度" width="100">
            <template #default="scope">
              <span :class="scope.row.status === '超标' ? 'text-danger' : 'text-warning'">
                {{ scope.row.density }}
              </span>
            </template>
          </el-table-column>
          <el-table-column prop="threshold" label="阈值" width="100" />
          <el-table-column prop="status" label="状态" width="80">
            <template #default="scope">
              <el-tag :type="scope.row.status === '超标' ? 'danger' : 'warning'">
                {{ scope.row.status }}
              </el-tag>
            </template>
          </el-table-column>
          <el-table-column prop="description" label="描述" />
          <el-table-column label="操作" width="120" fixed="right">
            <template #default="scope">
              <el-button type="primary" size="small" @click="handleAlarm(scope.row)">
                处理
              </el-button>
            </template>
          </el-table-column>
        </el-table>
      </el-card>
      
      <!-- 历史数据 -->
      <el-card shadow="hover" class="data-card">
        <template #header>
          <div class="card-header">
            <span>历史密度数据</span>
            <div class="card-actions">
              <el-date-picker
                v-model="dateRange"
                type="daterange"
                range-separator="至"
                start-placeholder="开始日期"
                end-placeholder="结束日期"
                format="YYYY-MM-DD"
                value-format="YYYY-MM-DD"
                size="small"
                @change="loadHistoryData"
              />
            </div>
          </div>
        </template>
        <el-table
          :data="paginatedHistoryData"
          stripe
          border
          size="small"
          style="width: 100%"
          :header-cell-style="{ backgroundColor: '#f5f7fa' }"
        >
          <el-table-column prop="time" label="时间" width="150" />
          <el-table-column prop="location" label="位置" width="120" />
          <el-table-column prop="density" label="密度" width="100" />
          <el-table-column prop="animalCount" label="动物数量" width="100" />
          <el-table-column prop="area" label="养殖面积" width="100" />
          <el-table-column prop="status" label="状态" width="80">
            <template #default="scope">
              <el-tag :type="scope.row.status === '正常' ? 'success' : (scope.row.status === '预警' ? 'warning' : 'danger')">
                {{ scope.row.status }}
              </el-tag>
            </template>
          </el-table-column>
        </el-table>
        <div class="pagination-container" style="margin-top: 10px;">
          <el-pagination
            v-model:current-page="currentPage"
            v-model:page-size="pageSize"
            :page-sizes="[10, 20, 50, 100]"
            layout="total, sizes, prev, pager, next, jumper"
            :total="historyData.length"
            @size-change="handleSizeChange"
            @current-change="handleCurrentChange"
          />
        </div>
      </el-card>
    </div>
    
    <!-- 配置对话框 -->
    <el-dialog v-model="settingDialogVisible" title="密度配置" width="50%" destroy-on-close>
      <el-form :model="densityConfig" label-width="120px">
        <el-form-item label="养殖品种">
          <el-select v-model="densityConfig.breedType" placeholder="请选择养殖品种">
            <el-option label="鱼类" value="fish" />
            <el-option label="虾类" value="shrimp" />
            <el-option label="贝类" value="shellfish" />
            <el-option label="禽类" value="poultry" />
            <el-option label="畜类" value="livestock" />
          </el-select>
        </el-form-item>
        <el-form-item label="密度计算公式">
          <el-input v-model="densityConfig.calculationFormula" placeholder="例如: animalCount / area" />
        </el-form-item>
        <el-form-item label="正常密度范围">
          <el-input-number v-model="densityConfig.normalRange.min" :min="0" :step="0.1" style="width: 100px;" />
          <span style="margin: 0 10px;">至</span>
          <el-input-number v-model="densityConfig.normalRange.max" :min="0" :step="0.1" style="width: 100px;" />
        </el-form-item>
        <el-form-item label="预警阈值">
          <el-input-number v-model="densityConfig.warningThreshold" :min="0" :step="0.1" />
        </el-form-item>
        <el-form-item label="超标阈值">
          <el-input-number v-model="densityConfig.alarmThreshold" :min="0" :step="0.1" />
        </el-form-item>
      </el-form>
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="settingDialogVisible = false">取消</el-button>
          <el-button type="primary" @click="saveConfig">保存</el-button>
        </span>
      </template>
    </el-dialog>
    
    <!-- 处理预警对话框 -->
    <el-dialog v-model="alarmDialogVisible" title="处理预警" width="50%" destroy-on-close>
      <div v-if="currentAlarm" class="alarm-detail">
        <el-descriptions border :column="2">
          <el-descriptions-item label="预警时间">{{ currentAlarm.time }}</el-descriptions-item>
          <el-descriptions-item label="养殖区域">{{ currentAlarm.location }}</el-descriptions-item>
          <el-descriptions-item label="当前密度">{{ currentAlarm.density }}</el-descriptions-item>
          <el-descriptions-item label="阈值">{{ currentAlarm.threshold }}</el-descriptions-item>
          <el-descriptions-item label="预警状态">{{ currentAlarm.status }}</el-descriptions-item>
          <el-descriptions-item label="描述">{{ currentAlarm.description }}</el-descriptions-item>
        </el-descriptions>
        <el-form-item label="处理措施" style="margin-top: 20px;">
          <el-input
            type="textarea"
            v-model="alarmHandleAction"
            placeholder="请输入处理措施"
            :rows="4"
          />
        </el-form-item>
      </div>
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="alarmDialogVisible = false">取消</el-button>
          <el-button type="primary" @click="confirmHandleAlarm">确认处理</el-button>
        </span>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted, onUnmounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { 
  Refresh, Download, Setting, Check, Warning, Close, 
  ArrowDown
} from '@element-plus/icons-vue'
import * as echarts from 'echarts'

// 组件状态
const selectedArea = ref('ningde')
const selectedBreed = ref('fish')
const timeRange = ref('24h')
const dateRange = ref([null, null])
const currentPage = ref(1)
const pageSize = ref(10)
const settingDialogVisible = ref(false)
const alarmDialogVisible = ref(false)

// 计算当前页显示的数据
const paginatedHistoryData = computed(() => {
  const startIndex = (currentPage.value - 1) * pageSize.value
  const endIndex = startIndex + pageSize.value
  return historyData.value.slice(startIndex, endIndex)
})

// 实时监测数据
const realtimeStats = ref([
  { name: '总养殖区域', value: 25, unit: '个', status: '正常' },
  { name: '当前密度', value: 450, unit: '尾/㎡', status: '预警' },
  { name: '动物总数', value: 12500, unit: '尾', status: '正常' },
  { name: '正常区域', value: 18, unit: '个', status: '正常' },
  { name: '预警区域', value: 5, unit: '个', status: '预警' },
  { name: '超标区域', value: 2, unit: '个', status: '超标' }
])

// 图表引用
const heatmapChart = ref(null)
const trendChart = ref(null)

// 图表实例
let heatmapChartInstance = null
let trendChartInstance = null

// 预警记录
const alarmRecords = ref([
  { time: '2024-01-15 14:30:00', location: '宁德海域1号池', density: 650, threshold: 500, status: '超标', description: '密度超过安全阈值30%' },
  { time: '2024-01-15 13:45:00', location: '宁德海域3号池', density: 520, threshold: 500, status: '超标', description: '密度超过安全阈值4%' },
  { time: '2024-01-15 12:20:00', location: '福州海域2号池', density: 480, threshold: 500, status: '预警', description: '密度接近安全阈值' },
  { time: '2024-01-15 11:10:00', location: '厦门海域5号池', density: 470, threshold: 500, status: '预警', description: '密度接近安全阈值' }
])

// 历史数据
const historyData = ref([])

// 密度配置
const densityConfig = reactive({
  breedType: 'fish',
  calculationFormula: 'animalCount / area',
  normalRange: { min: 200, max: 500 },
  warningThreshold: 450,
  alarmThreshold: 500
})

// 当前处理的预警
const currentAlarm = ref(null)
const alarmHandleAction = ref('')

// 模拟生成历史数据
const generateHistoryData = () => {
  const data = []
  const now = new Date()
  
  // 生成最近30天的数据
  for (let i = 29; i >= 0; i--) {
    for (let j = 0; j < 24; j++) {
      const date = new Date(now.getTime() - i * 24 * 60 * 60 * 1000)
      date.setHours(j, 0, 0, 0)
      const density = 300 + Math.random() * 300
      const status = density < 450 ? '正常' : (density < 500 ? '预警' : '超标')
      
      data.push({
        time: date.toLocaleString('zh-CN', { year: 'numeric', month: '2-digit', day: '2-digit', hour: '2-digit' }),
        location: `区域${Math.floor(Math.random() * 5) + 1}`,
        density: parseFloat(density.toFixed(2)),
        animalCount: Math.floor(density * 100),
        area: 100,
        status: status
      })
    }
  }
  
  return data
}

// 生成热力图数据
const generateHeatmapData = () => {
  const data = []
  const areas = ['宁德海域', '福州海域', '厦门海域']
  
  areas.forEach((area, areaIndex) => {
    for (let i = 0; i < 5; i++) {
      for (let j = 0; j < 5; j++) {
        const density = 200 + Math.random() * 400
        const value = Math.round(density)
        const status = density < 450 ? 'normal' : (density < 500 ? 'warning' : 'alarm')
        
        data.push({
          name: `${area}${i + 1}-${j + 1}`,
          value: [areaIndex * 5 + i, j, value],
          status: status
        })
      }
    }
  })
  
  return data
}

// 初始化热力图
const initHeatmapChart = () => {
  if (heatmapChart.value) {
    heatmapChartInstance = echarts.init(heatmapChart.value)
    
    const heatmapData = generateHeatmapData()
    const values = heatmapData.map(item => item.value)
    
    const option = {
      title: { 
        text: '养殖密度热力图', 
        textStyle: { fontSize: 14 }
      },
      tooltip: {
        position: 'top',
        formatter: function(params) {
          return `${params.data[2]} 尾/㎡`
        }
      },
      grid: {
        height: '70%',
        top: '15%'
      },
      xAxis: {
        type: 'category',
        data: ['区域1', '区域2', '区域3', '区域4', '区域5', '区域6', '区域7', '区域8', '区域9', '区域10', '区域11', '区域12', '区域13', '区域14', '区域15'],
        splitArea: {
          show: true
        },
        axisLabel: {
          rotate: 45,
          fontSize: 10
        }
      },
      yAxis: {
        type: 'category',
        data: ['位置1', '位置2', '位置3', '位置4', '位置5'],
        splitArea: {
          show: true
        },
        axisLabel: {
          fontSize: 10
        }
      },
      visualMap: {
        min: 200,
        max: 600,
        calculable: true,
        orient: 'horizontal',
        left: 'center',
        bottom: '5%',
        color: ['#ff3838', '#ff9000', '#4caf50']
      },
      series: [{
        name: '养殖密度',
        type: 'heatmap',
        data: values,
        label: {
          show: true,
          fontSize: 9
        },
        emphasis: {
          itemStyle: {
            shadowBlur: 10,
            shadowColor: 'rgba(0, 0, 0, 0.5)'
          }
        }
      }]
    }
    
    heatmapChartInstance.setOption(option)
  }
}

// 初始化趋势图
const initTrendChart = () => {
  if (trendChart.value) {
    trendChartInstance = echarts.init(trendChart.value)
    
    const hours = timeRange.value === '24h' ? 24 : timeRange.value === '7d' ? 168 : 720
    const data = []
    const now = new Date()
    
    for (let i = hours - 1; i >= 0; i--) {
      const time = new Date(now.getTime() - i * 60 * 60 * 1000)
      const timeStr = timeRange.value === '24h' ? 
        time.toLocaleTimeString('zh-CN', { hour: '2-digit' }) :
        time.toLocaleString('zh-CN', { month: '2-digit', day: '2-digit' })
      
      const density = 300 + Math.random() * 300
      
      data.push({
        time: timeStr,
        density: parseFloat(density.toFixed(2))
      })
    }
    
    const option = {
      title: { 
        text: '密度变化趋势', 
        textStyle: { fontSize: 14 }
      },
      tooltip: {
        trigger: 'axis',
        formatter: function(params) {
          return `${params[0].name}<br/>密度: ${params[0].value} 尾/㎡`
        }
      },
      grid: {
        left: '3%',
        right: '4%',
        bottom: '10%',
        containLabel: true
      },
      xAxis: {
        type: 'category',
        boundaryGap: false,
        data: data.map(item => item.time),
        axisLabel: {
          rotate: timeRange.value !== '24h' ? 45 : 0,
          fontSize: 10
        }
      },
      yAxis: {
        type: 'value',
        name: '密度 (尾/㎡)',
        axisLabel: {
          formatter: '{value}'
        },
        splitLine: {
          lineStyle: {
            type: 'dashed'
          }
        }
      },
      series: [
        {
          name: '养殖密度',
          type: 'line',
          smooth: true,
          symbol: 'none',
          sampling: 'lttb',
          itemStyle: {
            color: '#37a2da'
          },
          areaStyle: {
            color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
              { offset: 0, color: 'rgba(55, 162, 218, 0.5)' },
              { offset: 1, color: 'rgba(55, 162, 218, 0.1)' }
            ])
          },
          data: data.map(item => item.density)
        },
        {
          name: '预警阈值',
          type: 'line',
          smooth: true,
          symbol: 'none',
          lineStyle: {
            type: 'dashed',
            color: '#ff9000'
          },
          data: data.map(() => 450)
        },
        {
          name: '超标阈值',
          type: 'line',
          smooth: true,
          symbol: 'none',
          lineStyle: {
            type: 'dashed',
            color: '#ff3838'
          },
          data: data.map(() => 500)
        }
      ]
    }
    
    trendChartInstance.setOption(option)
  }
}

// 窗口大小变化时重新绘制图表
const resizeHandler = () => {
  heatmapChartInstance?.resize()
  trendChartInstance?.resize()
}

// 刷新数据
const refreshData = () => {
  ElMessage.info('正在刷新数据...')
  
  // 模拟实时数据更新
  realtimeStats.value = realtimeStats.value.map(item => {
    if (item.name === '当前密度') {
      const change = Math.random() * 50 - 25
      let newValue = item.value + change
      newValue = Math.max(200, Math.min(700, newValue))
      return {
        ...item,
        value: Math.round(newValue),
        status: newValue < 450 ? '正常' : (newValue < 500 ? '预警' : '超标')
      }
    } else if (item.name === '预警区域') {
      const change = Math.random() * 3 - 1
      let newValue = item.value + change
      newValue = Math.max(0, Math.min(10, Math.round(newValue)))
      return {
        ...item,
        value: newValue
      }
    } else if (item.name === '超标区域') {
      const change = Math.random() * 2 - 0.5
      let newValue = item.value + change
      newValue = Math.max(0, Math.min(5, Math.round(newValue)))
      return {
        ...item,
        value: newValue
      }
    } else if (item.name === '正常区域') {
      const total = realtimeStats.value.find(i => i.name === '总养殖区域').value
      const warning = realtimeStats.value.find(i => i.name === '预警区域').value
      const alarm = realtimeStats.value.find(i => i.name === '超标区域').value
      return {
        ...item,
        value: total - warning - alarm
      }
    }
    return item
  })
  
  // 更新图表
  initHeatmapChart()
  initTrendChart()
  
  ElMessage.success('数据刷新成功')
}

// 导出报告
const exportReport = (format) => {
  ElMessage.info(`正在导出${format.toUpperCase()}格式报告...`)
  
  // 模拟导出过程
  setTimeout(() => {
    ElMessage.success(`${format.toUpperCase()}格式报告导出成功`)
  }, 1500)
}

// 打开配置对话框
const openSettingDialog = () => {
  settingDialogVisible.value = true
}

// 保存配置
const saveConfig = () => {
  // 模拟保存配置
  ElMessage.success('配置保存成功')
  settingDialogVisible.value = false
}

// 处理预警
const handleAlarm = (alarm) => {
  currentAlarm.value = alarm
  alarmDialogVisible.value = true
}

// 确认处理预警
const confirmHandleAlarm = () => {
  if (!alarmHandleAction.value) {
    ElMessage.warning('请输入处理措施')
    return
  }
  
  // 模拟处理预警
  ElMessage.success('预警处理成功')
  
  // 从预警列表中移除已处理的预警
  const index = alarmRecords.value.findIndex(item => item === currentAlarm.value)
  if (index !== -1) {
    alarmRecords.value.splice(index, 1)
  }
  
  alarmDialogVisible.value = false
  currentAlarm.value = null
  alarmHandleAction.value = ''
}

// 加载历史数据
const loadHistoryData = () => {
  ElMessage.info('正在加载历史数据...')
  
  // 如果没有选择日期范围，使用默认数据
  if (!dateRange.value[0] || !dateRange.value[1]) {
    historyData.value = generateHistoryData()
  } else {
    // 过滤指定日期范围内的数据
    const startDate = new Date(dateRange.value[0])
    const endDate = new Date(dateRange.value[1])
    endDate.setHours(23, 59, 59, 999)
    
    const allData = generateHistoryData()
    historyData.value = allData.filter(item => {
      const itemDate = new Date(item.time)
      return itemDate >= startDate && itemDate <= endDate
    })
  }
  
  ElMessage.success('历史数据加载成功')
}

// 分页处理
const handleSizeChange = (newSize) => {
  pageSize.value = newSize
}

const handleCurrentChange = (newPage) => {
  currentPage.value = newPage
}

// 组件挂载时初始化
onMounted(() => {
  // 初始化历史数据
  historyData.value = generateHistoryData()
  
  // 初始化图表
  initHeatmapChart()
  initTrendChart()
  
  // 添加窗口大小变化监听
  window.addEventListener('resize', resizeHandler)
})

// 组件卸载时清理
onUnmounted(() => {
  // 销毁图表实例
  heatmapChartInstance?.dispose()
  trendChartInstance?.dispose()
  
  // 移除窗口大小变化监听
  window.removeEventListener('resize', resizeHandler)
})
</script>

<style scoped>
.density-control-container {
  padding: 20px;
}

.page-header {
  margin-bottom: 20px;
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.real-time-overview {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(200px, 1fr));
  gap: 20px;
  margin-bottom: 20px;
}

.overview-card {
  height: 100%;
}

.overview-item {
  text-align: center;
}

.item-value {
  font-size: 24px;
  font-weight: bold;
  margin-bottom: 8px;
}

.item-unit {
  font-size: 16px;
  margin-left: 4px;
}

.item-label {
  font-size: 14px;
  color: #606266;
  margin-bottom: 4px;
}

.item-status {
  font-size: 12px;
  padding: 2px 8px;
  border-radius: 4px;
  display: inline-block;
}

.status-normal {
  color: #67c23a;
  background-color: #f0f9eb;
}

.status-warning {
  color: #e6a23c;
  background-color: #fdf6ec;
}

.status-alarm {
  color: #f56c6c;
  background-color: #fef0f0;
}

.dashboard {
  display: grid;
  grid-template-columns: 1fr;
  gap: 20px;
  margin-bottom: 20px;
}

.chart-card {
  height: 100%;
}

.chart-container {
  height: 300px;
  width: 100%;
}

.data-section {
  display: grid;
  grid-template-columns: 1fr;
  gap: 20px;
}

.data-card {
  height: 100%;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.card-actions {
  display: flex;
  gap: 10px;
}

.pagination-container {
  display: flex;
  justify-content: center;
  margin-top: 20px;
}

.alarm-detail {
  padding: 10px 0;
}

.text-danger {
  color: #f56c6c;
}

.text-warning {
  color: #e6a23c;
}

/* 响应式设计 */
@media (min-width: 768px) {
  .dashboard {
    grid-template-columns: repeat(2, 1fr);
  }
  
  .data-section {
    grid-template-columns: repeat(2, 1fr);
  }
}

@media (min-width: 1200px) {
  .real-time-overview {
    grid-template-columns: repeat(6, 1fr);
  }
}
</style>