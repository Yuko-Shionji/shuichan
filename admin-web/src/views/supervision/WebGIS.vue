<template>
  <div class="web-gis">
    <el-card class="mb-4">
      <template #header>
        <div class="card-header">
          <span>WebGIS平台</span>
          <el-button type="primary" @click="refreshData">
            <el-icon><Refresh /></el-icon>
            刷新数据
          </el-button>
        </div>
      </template>
      
      <div class="map-container">
        <div ref="mapRef" class="map" style="height: 600px;"></div>
        <div class="map-controls">
          <el-card class="control-card">
            <template #header>
              <span>图层控制</span>
            </template>
            <el-checkbox-group v-model="activeLayers">
              <el-checkbox label="breedingAreas">养殖区域</el-checkbox>
              <el-checkbox label="waterQuality">水质监测</el-checkbox>
              <el-checkbox label="violations">违规事件</el-checkbox>
              <el-checkbox label="riskLevels">风险等级</el-checkbox>
            </el-checkbox-group>
          </el-card>
          
          <el-card class="control-card">
            <template #header>
              <span>区域筛选</span>
            </template>
            <el-select v-model="selectedRegion" placeholder="选择区域" class="w-full">
              <el-option label="全部区域" value="all" />
              <el-option label="蕉城区" value="jiaocheng" />
              <el-option label="福安市" value="fuan" />
              <el-option label="福鼎市" value="fuding" />
              <el-option label="霞浦县" value="xiapu" />
              <el-option label="古田县" value="gutian" />
              <el-option label="屏南县" value="pingnan" />
              <el-option label="周宁县" value="zhouning" />
              <el-option label="寿宁县" value="shouning" />
              <el-option label="柘荣县" value="zherong" />
            </el-select>
          </el-card>
          
          <el-card class="control-card">
            <template #header>
              <span>风险等级</span>
            </template>
            <el-radio-group v-model="selectedRiskLevel">
              <el-radio label="all">全部</el-radio>
              <el-radio label="low">低风险</el-radio>
              <el-radio label="medium">中风险</el-radio>
              <el-radio label="high">高风险</el-radio>
            </el-radio-group>
          </el-card>
        </div>
      </div>
    </el-card>
    
    <el-card class="mb-4">
      <template #header>
        <span>违规事件追踪</span>
      </template>
      <el-table :data="violationEvents" style="width: 100%">
        <el-table-column prop="id" label="事件ID" width="100" />
        <el-table-column prop="type" label="事件类型" width="120">
          <template #default="scope">
            <el-tag :type="getViolationType(scope.row.type)">{{ scope.row.type }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="location" label="位置" />
        <el-table-column prop="timestamp" label="发生时间" width="180">
          <template #default="scope">
            {{ formatTime(scope.row.timestamp) }}
          </template>
        </el-table-column>
        <el-table-column prop="status" label="处理状态" width="100">
          <template #default="scope">
            <el-tag :type="getStatusType(scope.row.status)">{{ scope.row.status }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="120">
          <template #default="scope">
            <el-button type="primary" size="small" @click="viewViolationDetail(scope.row)">
              查看
            </el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>
    
    <el-card class="mb-4">
      <template #header>
        <span>渔业质量安全监管</span>
      </template>
      <div class="quality-safety">
        <el-row :gutter="20">
          <el-col :span="8">
            <el-card class="stat-card">
              <template #header>
                <span>养殖面积</span>
              </template>
              <div class="stat-value">{{ totalArea }} 公顷</div>
              <div class="stat-change positive">+2.5%</div>
            </el-card>
          </el-col>
          <el-col :span="8">
            <el-card class="stat-card">
              <template #header>
                <span>养殖单元数</span>
              </template>
              <div class="stat-value">{{ totalUnits }}</div>
              <div class="stat-change positive">+1.8%</div>
            </el-card>
          </el-col>
          <el-col :span="8">
            <el-card class="stat-card">
              <template #header>
                <span>尾水达标率</span>
              </template>
              <div class="stat-value">{{ tailwaterRate }}%</div>
              <div class="stat-change negative">-0.5%</div>
            </el-card>
          </el-col>
        </el-row>
        
        <div class="chart-container mt-4">
          <div ref="qualityChartRef" class="chart" style="height: 300px;"></div>
        </div>
      </div>
    </el-card>
    
    <!-- 违规事件详情对话框 -->
    <el-dialog
      v-model="violationDialogVisible"
      title="违规事件详情"
      width="800px"
    >
      <div v-if="selectedViolation" class="violation-detail">
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form label-width="100px">
              <el-form-item label="事件ID">
                {{ selectedViolation.id }}
              </el-form-item>
              <el-form-item label="事件类型">
                <el-tag :type="getViolationType(selectedViolation.type)">{{ selectedViolation.type }}</el-tag>
              </el-form-item>
              <el-form-item label="发生位置">
                {{ selectedViolation.location }}
              </el-form-item>
              <el-form-item label="发生时间">
                {{ formatTime(selectedViolation.timestamp) }}
              </el-form-item>
              <el-form-item label="处理状态">
                <el-tag :type="getStatusType(selectedViolation.status)">{{ selectedViolation.status }}</el-tag>
              </el-form-item>
              <el-form-item label="严重程度">
                <el-tag :type="getSeverityType(selectedViolation.severity)">{{ selectedViolation.severity }}</el-tag>
              </el-form-item>
            </el-form>
          </el-col>
          <el-col :span="12">
            <el-card>
              <template #header>
                <span>证据信息</span>
              </template>
              <div class="evidence-list">
                <el-image
                  v-for="(evidence, index) in selectedViolation.evidence"
                  :key="index"
                  :src="evidence"
                  fit="cover"
                  style="width: 100%; height: 150px; margin-bottom: 10px;"
                />
              </div>
            </el-card>
          </el-col>
        </el-row>
        <el-card class="mt-4">
          <template #header>
            <span>处理建议</span>
          </template>
          <div class="recommendations">
            <ul>
              <li v-for="(recommendation, index) in selectedViolation.recommendations" :key="index">
                {{ recommendation }}
              </li>
            </ul>
          </div>
        </el-card>
      </div>
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="violationDialogVisible = false">关闭</el-button>
          <el-button type="primary" @click="handleViolation">处理事件</el-button>
        </span>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted, onUnmounted, nextTick } from 'vue'
import { ElMessage } from 'element-plus'
import * as echarts from 'echarts'
import { Refresh } from '@element-plus/icons-vue'
import axios from 'axios'

// 地图引用
const mapRef = ref(null)
const qualityChartRef = ref(null)

// 地图实例
let mapChart = null
let qualityChart = null

// 图层控制
const activeLayers = ref(['breedingAreas', 'waterQuality', 'riskLevels'])

// 区域筛选
const selectedRegion = ref('all')

// 风险等级筛选
const selectedRiskLevel = ref('all')

// 违规事件
const violationEvents = ref([])

// 统计数据
const totalArea = ref(12500)
const totalUnits = ref(3250)
const tailwaterRate = ref(92.5)

// 违规事件详情对话框
const violationDialogVisible = ref(false)
const selectedViolation = ref(null)

// 模拟数据
const mockBreedingAreas = [
  { name: '蕉城区', value: 3200, risk: 'medium' },
  { name: '福安市', value: 2800, risk: 'low' },
  { name: '福鼎市', value: 2500, risk: 'high' },
  { name: '霞浦县', value: 1800, risk: 'medium' },
  { name: '古田县', value: 800, risk: 'low' },
  { name: '屏南县', value: 400, risk: 'low' },
  { name: '周宁县', value: 300, risk: 'low' },
  { name: '寿宁县', value: 300, risk: 'low' },
  { name: '柘荣县', value: 200, risk: 'low' }
]

const mockViolations = [
  {
    id: 'V001',
    type: '违规排放',
    location: '福鼎市太姥山镇',
    timestamp: Date.now() - 3600000,
    status: '未处理',
    severity: 'high',
    evidence: [
      'https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=aquatic%20farm%20illegal%20discharge%20pollution&image_size=square',
      'https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=water%20quality%20monitoring%20data%20abnormal&image_size=square'
    ],
    recommendations: [
      '立即停止违规排放行为',
      '对排放口进行封堵',
      '对受污染水体进行处理',
      '对责任人进行处罚'
    ]
  },
  {
    id: 'V002',
    type: '违规用药',
    location: '蕉城区三都镇',
    timestamp: Date.now() - 7200000,
    status: '处理中',
    severity: 'medium',
    evidence: [
      'https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=aquatic%20farm%20illegal%20medication&image_size=square'
    ],
    recommendations: [
      '没收违规药品',
      '对养殖水体进行检测',
      '对责任人进行教育和处罚'
    ]
  },
  {
    id: 'V003',
    type: '超密度养殖',
    location: '霞浦县长春镇',
    timestamp: Date.now() - 10800000,
    status: '已处理',
    severity: 'low',
    evidence: [
      'https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=aquatic%20farm%20overcrowding&image_size=square'
    ],
    recommendations: [
      '降低养殖密度',
      '加强水质监测',
      '制定合理的养殖计划'
    ]
  }
]

// 刷新数据
const refreshData = async () => {
  try {
    // 模拟数据加载
    await new Promise(resolve => setTimeout(resolve, 1000))
    
    // 更新违规事件
    violationEvents.value = mockViolations
    
    // 更新地图数据
    renderMap()
    
    // 更新质量安全图表
    renderQualityChart()
    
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
        return `${params.name}<br/>养殖面积: ${params.value} 公顷<br/>风险等级: ${getRiskText(params.data.risk)}`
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
        data: mockBreedingAreas
      }
    ]
  }
  
  mapChart.setOption(option)
}

// 渲染质量安全图表
const renderQualityChart = () => {
  if (!qualityChartRef.value) return
  
  if (qualityChart) {
    qualityChart.dispose()
  }
  
  qualityChart = echarts.init(qualityChartRef.value)
  
  const option = {
    tooltip: {
      trigger: 'axis',
      axisPointer: {
        type: 'shadow'
      }
    },
    legend: {
      data: ['达标数', '未达标数']
    },
    grid: {
      left: '3%',
      right: '4%',
      bottom: '3%',
      containLabel: true
    },
    xAxis: {
      type: 'category',
      data: ['蕉城区', '福安市', '福鼎市', '霞浦县', '古田县', '屏南县', '周宁县', '寿宁县', '柘荣县']
    },
    yAxis: {
      type: 'value'
    },
    series: [
      {
        name: '达标数',
        type: 'bar',
        stack: 'total',
        emphasis: {
          focus: 'series'
        },
        data: [320, 280, 220, 160, 80, 40, 30, 30, 20],
        itemStyle: {
          color: '#67c23a'
        }
      },
      {
        name: '未达标数',
        type: 'bar',
        stack: 'total',
        emphasis: {
          focus: 'series'
        },
        data: [10, 15, 30, 20, 5, 2, 1, 1, 0],
        itemStyle: {
          color: '#f56c6c'
        }
      }
    ]
  }
  
  qualityChart.setOption(option)
}

// 查看违规事件详情
const viewViolationDetail = (violation) => {
  selectedViolation.value = violation
  violationDialogVisible.value = true
}

// 处理违规事件
const handleViolation = () => {
  if (selectedViolation.value) {
    selectedViolation.value.status = '处理中'
    ElMessage.success('事件处理中')
    violationDialogVisible.value = false
  }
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

// 获取状态标签类型
const getStatusType = (status) => {
  switch (status) {
    case '未处理':
      return 'danger'
    case '处理中':
      return 'warning'
    case '已处理':
      return 'success'
    default:
      return 'info'
  }
}

// 获取严重程度标签类型
const getSeverityType = (severity) => {
  switch (severity) {
    case 'high':
      return 'danger'
    case 'medium':
      return 'warning'
    case 'low':
      return 'info'
    default:
      return 'info'
  }
}

// 格式化时间
const formatTime = (timestamp) => {
  const date = new Date(timestamp)
  return date.toLocaleString('zh-CN')
}

// 监听窗口大小变化
const handleResize = () => {
  if (mapChart) {
    mapChart.resize()
  }
  if (qualityChart) {
    qualityChart.resize()
  }
}

// 初始化
onMounted(async () => {
  await nextTick()
  renderMap()
  renderQualityChart()
  violationEvents.value = mockViolations
  window.addEventListener('resize', handleResize)
})

// 清理
onUnmounted(() => {
  window.removeEventListener('resize', handleResize)
  if (mapChart) {
    mapChart.dispose()
  }
  if (qualityChart) {
    qualityChart.dispose()
  }
})
</script>

<style scoped>
.web-gis {
  padding: 20px;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.map-container {
  position: relative;
}

.map {
  width: 100%;
  height: 600px;
  border-radius: 4px;
}

.map-controls {
  position: absolute;
  top: 20px;
  right: 20px;
  z-index: 100;
  display: flex;
  flex-direction: column;
  gap: 10px;
}

.control-card {
  width: 200px;
  background-color: rgba(255, 255, 255, 0.9);
}

.stat-card {
  text-align: center;
}

.stat-value {
  font-size: 24px;
  font-weight: bold;
  margin: 20px 0;
}

.stat-change {
  font-size: 14px;
}

.stat-change.positive {
  color: #67c23a;
}

.stat-change.negative {
  color: #f56c6c;
}

.chart-container {
  width: 100%;
  margin-top: 20px;
}

.chart {
  width: 100%;
  height: 100%;
}

.violation-detail {
  padding: 20px;
}

.evidence-list {
  display: flex;
  flex-wrap: wrap;
  gap: 10px;
}

.evidence-list img {
  width: 200px;
  height: 150px;
  object-fit: cover;
  border-radius: 4px;
}

.mb-4 {
  margin-bottom: 20px;
}

.mt-4 {
  margin-top: 20px;
}
</style>
