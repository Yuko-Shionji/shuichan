<template>
  <div class="unmanned-ship-container">
    <!-- 页面标题 -->
    <div class="page-header">
      <h1>无人船监测系统</h1>
      <div class="header-actions">
        <el-button type="primary" :icon="Refresh" @click="refreshData">刷新数据</el-button>
        <el-button type="success" :icon="Download" @click="exportData">导出数据</el-button>
      </div>
    </div>

    <!-- 状态概览 -->
    <div class="status-overview">
      <el-row :gutter="20">
        <el-col :xs="24" :sm="12" :md="8" :lg="6">
          <div class="status-card">
            <div class="status-icon"><el-icon class="warning-icon"><Warning /></el-icon></div>
            <div class="status-info">
              <h3>活跃无人船</h3>
              <p class="status-value">{{ unmannedShips.length }}</p>
            </div>
          </div>
        </el-col>
        <el-col :xs="24" :sm="12" :md="8" :lg="6">
          <div class="status-card">
            <div class="status-icon"><el-icon class="info-icon"><InfoFilled /></el-icon></div>
            <div class="status-info">
              <h3>监测点数量</h3>
              <p class="status-value">{{ totalMonitoringPoints }}</p>
            </div>
          </div>
        </el-col>
        <el-col :xs="24" :sm="12" :md="8" :lg="6">
          <div class="status-card">
            <div class="status-icon"><el-icon class="success-icon"><Check /></el-icon></div>
            <div class="status-info">
              <h3>正常运行</h3>
              <p class="status-value">{{ normalOperationCount }}%</p>
            </div>
          </div>
        </el-col>
        <el-col :xs="24" :sm="12" :md="8" :lg="6">
          <div class="status-card">
            <div class="status-icon"><el-icon class="error-icon"><Close /></el-icon></div>
            <div class="status-info">
              <h3>异常告警</h3>
              <p class="status-value">{{ alertCount }}</p>
            </div>
          </div>
        </el-col>
      </el-row>
    </div>

    <!-- 无人船列表 -->
    <div class="ship-list-section">
      <div class="section-header">
        <h2>无人船实时状态</h2>
        <el-input
          v-model="searchQuery"
          placeholder="搜索无人船ID或区域"
          prefix-icon="el-icon-search"
          class="search-input"
        />
      </div>
      <el-table :data="filteredShips" style="width: 100%" border>
        <el-table-column prop="deviceId" label="无人船ID" width="120" />
        <el-table-column prop="areaId" label="区域ID" width="100" />
        <el-table-column prop="status" label="状态" width="100">
          <template #default="scope">
            <el-tag :type="scope.row.status === '正常' ? 'success' : 'danger'">
              {{ scope.row.status }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="batteryLevel" label="电池电量" width="100">
          <template #default="scope">
            <el-progress
              :percentage="scope.row.batteryLevel"
              :color="getBatteryColor(scope.row.batteryLevel)"
              :stroke-width="8"
              :show-text="false"
            />
            <span style="margin-left: 8px">{{ scope.row.batteryLevel }}%</span>
          </template>
        </el-table-column>
        <el-table-column prop="speed" label="速度 (m/s)" width="100" />
        <el-table-column prop="latitude" label="纬度" width="120" />
        <el-table-column prop="longitude" label="经度" width="120" />
        <el-table-column prop="lastUpdated" label="最后更新" width="180" />
        <el-table-column label="操作" width="150" fixed="right">
          <template #default="scope">
            <el-button type="primary" size="small" @click="viewDetails(scope.row)">
              查看详情
            </el-button>
            <el-button type="success" size="small" @click="controlShip(scope.row)" :disabled="scope.row.status !== '正常'">
              控制
            </el-button>
          </template>
        </el-table-column>
      </el-table>
    </div>

    <!-- 水质数据图表 -->
    <div class="water-quality-section">
      <div class="section-header">
        <h2>水质数据监测</h2>
        <el-select v-model="selectedShipId" placeholder="选择无人船" @change="updateCharts">
          <el-option v-for="ship in unmannedShips" :key="ship.deviceId" :label="ship.deviceId" :value="ship.deviceId" />
        </el-select>
      </div>
      <div class="chart-container">
        <div class="chart-item">
          <h3>水温变化趋势</h3>
          <div ref="temperatureChart" class="chart"></div>
        </div>
        <div class="chart-item">
          <h3>溶解氧变化趋势</h3>
          <div ref="oxygenChart" class="chart"></div>
        </div>
        <div class="chart-item">
          <h3>pH值变化趋势</h3>
          <div ref="phChart" class="chart"></div>
        </div>
        <div class="chart-item">
          <h3>氨氮变化趋势</h3>
          <div ref="ammoniaChart" class="chart"></div>
        </div>
      </div>
    </div>

    <!-- 鱼群数据 -->
    <div class="fish-school-section">
      <div class="section-header">
        <h2>鱼群监测数据</h2>
      </div>
      <div class="fish-school-grid">
        <div class="fish-card">
          <h3>鱼群密度</h3>
          <p class="fish-value">{{ currentFishData.density }}</p>
          <p class="fish-unit">尾/m³</p>
        </div>
        <div class="fish-card">
          <h3>平均大小</h3>
          <p class="fish-value">{{ currentFishData.averageSize }}</p>
          <p class="fish-unit">cm</p>
        </div>
        <div class="fish-card">
          <h3>主要种类</h3>
          <p class="fish-value">{{ currentFishData.species }}</p>
        </div>
        <div class="fish-card">
          <h3>行为状态</h3>
          <p class="fish-value">{{ currentFishData.behavior }}</p>
        </div>
      </div>
    </div>

    <!-- 无人船控制弹窗 -->
    <el-dialog
      v-model="controlDialogVisible"
      title="无人船控制"
      width="500px"
    >
      <div v-if="selectedShip">
        <h3>{{ selectedShip.deviceId }} - 控制中心</h3>
        <el-form :model="controlForm" label-width="80px">
          <el-form-item label="目标位置">
            <el-input v-model="controlForm.targetLatitude" placeholder="纬度" style="width: 48%" />
            <el-input v-model="controlForm.targetLongitude" placeholder="经度" style="width: 48%; margin-left: 4%" />
          </el-form-item>
          <el-form-item label="航行速度">
            <el-slider v-model="controlForm.speed" :min="0" :max="5" :step="0.1" />
            <span style="margin-left: 10px">{{ controlForm.speed }} m/s</span>
          </el-form-item>
          <el-form-item label="任务类型">
            <el-radio-group v-model="controlForm.taskType">
              <el-radio label="巡逻">巡逻</el-radio>
              <el-radio label="水质监测">水质监测</el-radio>
              <el-radio label="鱼群监测">鱼群监测</el-radio>
              <el-radio label="投饵">投饵</el-radio>
            </el-radio-group>
          </el-form-item>
          <el-form-item label="投饵量">
            <el-input v-model="controlForm.feedAmount" placeholder="投饵量 (kg)" />
          </el-form-item>
        </el-form>
      </div>
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="controlDialogVisible = false">取消</el-button>
          <el-button type="primary" @click="executeControl">执行控制</el-button>
        </span>
      </template>
    </el-dialog>

    <!-- 无人船详情弹窗 -->
    <el-dialog
      v-model="detailsDialogVisible"
      title="无人船详情"
      width="800px"
    >
      <div v-if="selectedShip" class="ship-details">
        <div class="details-header">
          <h3>{{ selectedShip.deviceId }}</h3>
          <p>{{ selectedShip.areaId }} - {{ selectedShip.status }}</p>
        </div>
        <div class="details-content">
          <div class="details-section">
            <h4>基本信息</h4>
            <el-table :data="[selectedShip]" style="width: 100%" border>
              <el-table-column prop="deviceId" label="设备ID" />
              <el-table-column prop="areaId" label="区域ID" />
              <el-table-column prop="batteryLevel" label="电池电量" />
              <el-table-column prop="signalStrength" label="信号强度" />
              <el-table-column prop="speed" label="速度" />
              <el-table-column prop="direction" label="方向" />
            </el-table>
          </div>
          <div class="details-section">
            <h4>水质数据</h4>
            <el-table :data="selectedShip.sensorData" style="width: 100%" border>
              <el-table-column prop="sensorType" label="传感器类型" />
              <el-table-column prop="value" label="值" />
              <el-table-column prop="unit" label="单位" />
            </el-table>
          </div>
          <div class="details-section">
            <h4>鱼群数据</h4>
            <el-table :data="[selectedShip.fishSchoolData]" style="width: 100%" border>
              <el-table-column prop="density" label="密度" />
              <el-table-column prop="averageSize" label="平均大小" />
              <el-table-column prop="species" label="种类" />
              <el-table-column prop="behavior" label="行为" />
            </el-table>
          </div>
        </div>
      </div>
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="detailsDialogVisible = false">关闭</el-button>
        </span>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted, onUnmounted, watch } from 'vue'
import { Refresh, Download, Warning, InfoFilled, Check, Close } from '@element-plus/icons-vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import * as echarts from 'echarts'

// 数据
const unmannedShips = ref([])
const searchQuery = ref('')
const selectedShipId = ref('')
const controlDialogVisible = ref(false)
const detailsDialogVisible = ref(false)
const selectedShip = ref(null)
const temperatureChart = ref(null)
const oxygenChart = ref(null)
const phChart = ref(null)
const ammoniaChart = ref(null)
const temperatureChartInstance = ref(null)
const oxygenChartInstance = ref(null)
const phChartInstance = ref(null)
const ammoniaChartInstance = ref(null)

// 计算属性
const filteredShips = computed(() => {
  if (!searchQuery.value) return unmannedShips.value
  return unmannedShips.value.filter(ship => 
    ship.deviceId.includes(searchQuery.value) || 
    ship.areaId.includes(searchQuery.value)
  )
})

const totalMonitoringPoints = computed(() => {
  return unmannedShips.value.reduce((total, ship) => total + ship.sensorData.length, 0)
})

const normalOperationCount = computed(() => {
  if (unmannedShips.value.length === 0) return 0
  const normalCount = unmannedShips.value.filter(ship => ship.status === '正常').length
  return Math.round((normalCount / unmannedShips.value.length) * 100)
})

const alertCount = computed(() => {
  return unmannedShips.value.filter(ship => ship.status === '异常').length
})

const currentFishData = computed(() => {
  const ship = unmannedShips.value.find(s => s.deviceId === selectedShipId.value)
  return ship ? ship.fishSchoolData : {
    density: 0,
    averageSize: 0,
    species: '未知',
    behavior: '未知'
  }
})

// 控制表单
const controlForm = reactive({
  targetLatitude: '',
  targetLongitude: '',
  speed: 1,
  taskType: '巡逻',
  feedAmount: ''
})

// 方法
const getBatteryColor = (level) => {
  if (level > 70) return '#67C23A'
  if (level > 30) return '#E6A23C'
  return '#F56C6C'
}

const viewDetails = (ship) => {
  selectedShip.value = ship
  detailsDialogVisible.value = true
}

const controlShip = (ship) => {
  selectedShip.value = ship
  controlForm.targetLatitude = ship.latitude
  controlForm.targetLongitude = ship.longitude
  controlForm.speed = ship.speed
  controlDialogVisible.value = true
}

const executeControl = () => {
  // 模拟控制指令执行
  ElMessage.success('控制指令已发送')
  controlDialogVisible.value = false
}

const refreshData = () => {
  // 模拟数据刷新
  fetchUnmannedShips()
  ElMessage.success('数据已刷新')
}

const exportData = () => {
  // 模拟数据导出
  ElMessage.success('数据导出成功')
}

const updateCharts = () => {
  // 更新图表数据
  initCharts()
}

const fetchUnmannedShips = () => {
  // 模拟数据
  unmannedShips.value = [
    {
      deviceId: 'SHIP_001',
      areaId: 'AREA001',
      status: '正常',
      batteryLevel: 85,
      signalStrength: 90,
      speed: 2.5,
      direction: 180,
      latitude: 26.6583,
      longitude: 119.6527,
      lastUpdated: new Date().toLocaleString(),
      sensorData: [
        { sensorType: 'water_temperature', value: 25.5, unit: '°C' },
        { sensorType: 'dissolved_oxygen', value: 6.8, unit: 'mg/L' },
        { sensorType: 'ph', value: 7.5, unit: 'pH' },
        { sensorType: 'salinity', value: 30.5, unit: '‰' },
        { sensorType: 'ammonia_nitrogen', value: 0.2, unit: 'mg/L' }
      ],
      fishSchoolData: {
        density: 50,
        averageSize: 25,
        species: '草鱼',
        behavior: '正常'
      }
    },
    {
      deviceId: 'SHIP_002',
      areaId: 'AREA002',
      status: '正常',
      batteryLevel: 70,
      signalStrength: 85,
      speed: 1.8,
      direction: 90,
      latitude: 26.7583,
      longitude: 119.7527,
      lastUpdated: new Date().toLocaleString(),
      sensorData: [
        { sensorType: 'water_temperature', value: 24.8, unit: '°C' },
        { sensorType: 'dissolved_oxygen', value: 7.2, unit: 'mg/L' },
        { sensorType: 'ph', value: 7.3, unit: 'pH' },
        { sensorType: 'salinity', value: 29.8, unit: '‰' },
        { sensorType: 'ammonia_nitrogen', value: 0.15, unit: 'mg/L' }
      ],
      fishSchoolData: {
        density: 35,
        averageSize: 30,
        species: '鲤鱼',
        behavior: '活跃'
      }
    },
    {
      deviceId: 'SHIP_003',
      areaId: 'AREA003',
      status: '异常',
      batteryLevel: 20,
      signalStrength: 60,
      speed: 0,
      direction: 0,
      latitude: 26.8583,
      longitude: 119.8527,
      lastUpdated: new Date().toLocaleString(),
      sensorData: [
        { sensorType: 'water_temperature', value: 26.2, unit: '°C' },
        { sensorType: 'dissolved_oxygen', value: 4.5, unit: 'mg/L' },
        { sensorType: 'ph', value: 6.8, unit: 'pH' },
        { sensorType: 'salinity', value: 31.2, unit: '‰' },
        { sensorType: 'ammonia_nitrogen', value: 0.8, unit: 'mg/L' }
      ],
      fishSchoolData: {
        density: 20,
        averageSize: 20,
        species: '鲫鱼',
        behavior: '不活跃'
      }
    }
  ]
  
  if (unmannedShips.value.length > 0 && !selectedShipId.value) {
    selectedShipId.value = unmannedShips.value[0].deviceId
  }
}

const initCharts = () => {
  // 模拟数据
  const hours = Array.from({ length: 24 }, (_, i) => `${i}:00`)
  const temperatureData = Array.from({ length: 24 }, () => Math.random() * 5 + 20)
  const oxygenData = Array.from({ length: 24 }, () => Math.random() * 3 + 5)
  const phData = Array.from({ length: 24 }, () => Math.random() * 1 + 7)
  const ammoniaData = Array.from({ length: 24 }, () => Math.random() * 0.5 + 0.1)
  
  // 水温图表
  if (temperatureChartInstance.value) {
    temperatureChartInstance.value.dispose()
  }
  temperatureChartInstance.value = echarts.init(temperatureChart.value)
  temperatureChartInstance.value.setOption({
    tooltip: {
      trigger: 'axis'
    },
    xAxis: {
      type: 'category',
      data: hours
    },
    yAxis: {
      type: 'value',
      name: '℃'
    },
    series: [{
      data: temperatureData,
      type: 'line',
      smooth: true,
      lineStyle: {
        color: '#F56C6C'
      },
      areaStyle: {
        color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
          { offset: 0, color: 'rgba(245, 108, 108, 0.3)' },
          { offset: 1, color: 'rgba(245, 108, 108, 0.1)' }
        ])
      }
    }]
  })
  
  // 溶解氧图表
  if (oxygenChartInstance.value) {
    oxygenChartInstance.value.dispose()
  }
  oxygenChartInstance.value = echarts.init(oxygenChart.value)
  oxygenChartInstance.value.setOption({
    tooltip: {
      trigger: 'axis'
    },
    xAxis: {
      type: 'category',
      data: hours
    },
    yAxis: {
      type: 'value',
      name: 'mg/L'
    },
    series: [{
      data: oxygenData,
      type: 'line',
      smooth: true,
      lineStyle: {
        color: '#409EFF'
      },
      areaStyle: {
        color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
          { offset: 0, color: 'rgba(64, 158, 255, 0.3)' },
          { offset: 1, color: 'rgba(64, 158, 255, 0.1)' }
        ])
      }
    }]
  })
  
  // pH值图表
  if (phChartInstance.value) {
    phChartInstance.value.dispose()
  }
  phChartInstance.value = echarts.init(phChart.value)
  phChartInstance.value.setOption({
    tooltip: {
      trigger: 'axis'
    },
    xAxis: {
      type: 'category',
      data: hours
    },
    yAxis: {
      type: 'value',
      name: 'pH'
    },
    series: [{
      data: phData,
      type: 'line',
      smooth: true,
      lineStyle: {
        color: '#67C23A'
      },
      areaStyle: {
        color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
          { offset: 0, color: 'rgba(103, 194, 58, 0.3)' },
          { offset: 1, color: 'rgba(103, 194, 58, 0.1)' }
        ])
      }
    }]
  })
  
  // 氨氮图表
  if (ammoniaChartInstance.value) {
    ammoniaChartInstance.value.dispose()
  }
  ammoniaChartInstance.value = echarts.init(ammoniaChart.value)
  ammoniaChartInstance.value.setOption({
    tooltip: {
      trigger: 'axis'
    },
    xAxis: {
      type: 'category',
      data: hours
    },
    yAxis: {
      type: 'value',
      name: 'mg/L'
    },
    series: [{
      data: ammoniaData,
      type: 'line',
      smooth: true,
      lineStyle: {
        color: '#E6A23C'
      },
      areaStyle: {
        color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
          { offset: 0, color: 'rgba(230, 162, 60, 0.3)' },
          { offset: 1, color: 'rgba(230, 162, 60, 0.1)' }
        ])
      }
    }]
  })
}

const handleResize = () => {
  temperatureChartInstance.value?.resize()
  oxygenChartInstance.value?.resize()
  phChartInstance.value?.resize()
  ammoniaChartInstance.value?.resize()
}

// 生命周期
onMounted(() => {
  fetchUnmannedShips()
  setTimeout(() => {
    initCharts()
  }, 100)
  window.addEventListener('resize', handleResize)
})

onUnmounted(() => {
  window.removeEventListener('resize', handleResize)
  temperatureChartInstance.value?.dispose()
  oxygenChartInstance.value?.dispose()
  phChartInstance.value?.dispose()
  ammoniaChartInstance.value?.dispose()
})
</script>

<style scoped>
.unmanned-ship-container {
  padding: 20px;
  background-color: #f5f7fa;
  min-height: 100vh;
}

.page-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 30px;
  padding-bottom: 15px;
  border-bottom: 1px solid #e4e7ed;
}

.page-header h1 {
  font-size: 24px;
  font-weight: 600;
  color: #303133;
  margin: 0;
}

.header-actions {
  display: flex;
  gap: 10px;
}

.status-overview {
  margin-bottom: 30px;
}

.status-card {
  background-color: white;
  border-radius: 8px;
  padding: 20px;
  box-shadow: 0 2px 12px 0 rgba(0, 0, 0, 0.1);
  display: flex;
  align-items: center;
  gap: 20px;
  transition: all 0.3s ease;
}

.status-card:hover {
  box-shadow: 0 4px 16px 0 rgba(0, 0, 0, 0.15);
  transform: translateY(-2px);
}

.status-icon {
  font-size: 32px;
}

.warning-icon {
  color: #E6A23C;
}

.info-icon {
  color: #409EFF;
}

.success-icon {
  color: #67C23A;
}

.error-icon {
  color: #F56C6C;
}

.status-info h3 {
  font-size: 14px;
  color: #606266;
  margin: 0 0 5px 0;
}

.status-value {
  font-size: 24px;
  font-weight: 600;
  color: #303133;
  margin: 0;
}

.ship-list-section {
  margin-bottom: 30px;
  background-color: white;
  border-radius: 8px;
  padding: 20px;
  box-shadow: 0 2px 12px 0 rgba(0, 0, 0, 0.1);
}

.section-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
}

.section-header h2 {
  font-size: 18px;
  font-weight: 600;
  color: #303133;
  margin: 0;
}

.search-input {
  width: 300px;
}

.water-quality-section {
  margin-bottom: 30px;
  background-color: white;
  border-radius: 8px;
  padding: 20px;
  box-shadow: 0 2px 12px 0 rgba(0, 0, 0, 0.1);
}

.chart-container {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(48%, 1fr));
  gap: 20px;
}

.chart-item {
  background-color: #f9f9f9;
  border-radius: 8px;
  padding: 15px;
}

.chart-item h3 {
  font-size: 14px;
  color: #606266;
  margin: 0 0 15px 0;
}

.chart {
  height: 300px;
}

.fish-school-section {
  margin-bottom: 30px;
  background-color: white;
  border-radius: 8px;
  padding: 20px;
  box-shadow: 0 2px 12px 0 rgba(0, 0, 0, 0.1);
}

.fish-school-grid {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(23%, 1fr));
  gap: 20px;
}

.fish-card {
  background-color: #f9f9f9;
  border-radius: 8px;
  padding: 20px;
  text-align: center;
}

.fish-card h3 {
  font-size: 14px;
  color: #606266;
  margin: 0 0 15px 0;
}

.fish-value {
  font-size: 32px;
  font-weight: 600;
  color: #303133;
  margin: 0 0 5px 0;
}

.fish-unit {
  font-size: 14px;
  color: #909399;
  margin: 0;
}

.ship-details {
  padding: 20px;
}

.details-header {
  margin-bottom: 20px;
  padding-bottom: 10px;
  border-bottom: 1px solid #e4e7ed;
}

.details-header h3 {
  font-size: 18px;
  font-weight: 600;
  color: #303133;
  margin: 0 0 5px 0;
}

.details-header p {
  font-size: 14px;
  color: #606266;
  margin: 0;
}

.details-section {
  margin-bottom: 20px;
}

.details-section h4 {
  font-size: 16px;
  font-weight: 600;
  color: #303133;
  margin: 0 0 15px 0;
}

.dialog-footer {
  display: flex;
  justify-content: flex-end;
  gap: 10px;
}
</style>
