<template>
  <div class="drone-container">
    <!-- 页面标题 -->
    <div class="page-header">
      <h1>无人机监测系统</h1>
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
              <h3>活跃无人机</h3>
              <p class="status-value">{{ drones.length }}</p>
            </div>
          </div>
        </el-col>
        <el-col :xs="24" :sm="12" :md="8" :lg="6">
          <div class="status-card">
            <div class="status-icon"><el-icon class="info-icon"><Info /></el-icon></div>
            <div class="status-info">
              <h3>监测鱼塘数量</h3>
              <p class="status-value">{{ totalPonds }}</p>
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
              <h3>违规行为</h3>
              <p class="status-value">{{ violationCount }}</p>
            </div>
          </div>
        </el-col>
      </el-row>
    </div>

    <!-- 无人机列表 -->
    <div class="drone-list-section">
      <div class="section-header">
        <h2>无人机实时状态</h2>
        <el-input
          v-model="searchQuery"
          placeholder="搜索无人机ID或区域"
          prefix-icon="el-icon-search"
          class="search-input"
        />
      </div>
      <el-table :data="filteredDrones" style="width: 100%" border>
        <el-table-column prop="deviceId" label="无人机ID" width="120" />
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
        <el-col :xs="24" :sm="12" :md="8" :lg="6">
          <div class="status-card">
            <div class="status-icon"><el-icon class="error-icon"><Close /></el-icon></div>
            <div class="status-info">
              <h3>违规行为</h3>
              <p class="status-value">{{ violationCount }}</p>
            </div>
          </div>
        </el-col>
      </el-row>
    </div>

    <!-- 无人机列表 -->
    <div class="drone-list-section">
      <div class="section-header">
        <h2>无人机实时状态</h2>
        <el-input
          v-model="searchQuery"
          placeholder="搜索无人机ID或区域"
          prefix-icon="el-icon-search"
          class="search-input"
        />
      </div>
      <el-table :data="filteredDrones" style="width: 100%" border>
        <el-table-column prop="deviceId" label="无人机ID" width="120" />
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
        <el-table-column prop="altitude" label="高度 (m)" width="100" />
        <el-table-column prop="speed" label="速度 (m/s)" width="100" />
        <el-table-column prop="latitude" label="纬度" width="120" />
        <el-table-column prop="longitude" label="经度" width="120" />
        <el-table-column prop="lastUpdated" label="最后更新" width="180" />
        <el-table-column label="操作" width="150" fixed="right">
          <template #default="scope">
            <el-button type="primary" size="small" @click="viewDetails(scope.row)">
              查看详情
            </el-button>
            <el-button type="success" size="small" @click="controlDrone(scope.row)" :disabled="scope.row.status !== '正常'">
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
        <el-select v-model="selectedDroneId" placeholder="选择无人机" @change="updateCharts">
          <el-option v-for="drone in drones" :key="drone.deviceId" :label="drone.deviceId" :value="drone.deviceId" />
        </el-select>
      </div>
      <div class="chart-container">
        <div class="chart-item">
          <h3>水温变化趋势</h3>
          <div ref="temperatureChart" class="chart"></div>
        </div>
        <div class="chart-item">
          <h3>pH值变化趋势</h3>
          <div ref="phChart" class="chart"></div>
        </div>
        <div class="chart-item">
          <h3>浊度变化趋势</h3>
          <div ref="turbidityChart" class="chart"></div>
        </div>
        <div class="chart-item">
          <h3>COD变化趋势</h3>
          <div ref="codChart" class="chart"></div>
        </div>
      </div>
    </div>

    <!-- 违规行为监测 -->
    <div class="violation-section">
      <div class="section-header">
        <h2>违规行为监测</h2>
      </div>
      <div class="violation-grid">
        <div v-for="violation in violations" :key="violation.id" class="violation-card">
          <div class="violation-header">
            <h3>{{ violation.type }}</h3>
            <el-tag :type="violation.confidence > 0.8 ? 'danger' : 'warning'">
              {{ violation.confidence * 100 | toFixed(0) }}%
            </el-tag>
          </div>
          <div class="violation-body">
            <p class="violation-location">位置: {{ violation.location.latitude }}, {{ violation.location.longitude }}</p>
            <p class="violation-time">时间: {{ violation.timestamp }}</p>
            <el-button type="primary" size="small" @click="viewViolationDetails(violation)">
              查看详情
            </el-button>
          </div>
        </div>
        <div v-if="violations.length === 0" class="no-violation">
          <el-empty description="暂无违规行为" />
        </div>
      </div>
    </div>

    <!-- 无人机控制弹窗 -->
    <el-dialog
      v-model="controlDialogVisible"
      title="无人机控制"
      width="500px"
    >
      <div v-if="selectedDrone">
        <h3>{{ selectedDrone.deviceId }} - 控制中心</h3>
        <el-form :model="controlForm" label-width="80px">
          <el-form-item label="目标高度">
            <el-input v-model="controlForm.targetAltitude" placeholder="高度 (m)" />
          </el-form-item>
          <el-form-item label="目标位置">
            <el-input v-model="controlForm.targetLatitude" placeholder="纬度" style="width: 48%" />
            <el-input v-model="controlForm.targetLongitude" placeholder="经度" style="width: 48%; margin-left: 4%" />
          </el-form-item>
          <el-form-item label="飞行速度">
            <el-slider v-model="controlForm.speed" :min="0" :max="10" :step="0.5" />
            <span style="margin-left: 10px">{{ controlForm.speed }} m/s</span>
          </el-form-item>
          <el-form-item label="任务类型">
            <el-radio-group v-model="controlForm.taskType">
              <el-radio label="巡逻">巡逻</el-radio>
              <el-radio label="水质监测">水质监测</el-radio>
              <el-radio label="鱼塘边界识别">鱼塘边界识别</el-radio>
              <el-radio label="违规行为监测">违规行为监测</el-radio>
            </el-radio-group>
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

    <!-- 无人机详情弹窗 -->
    <el-dialog
      v-model="detailsDialogVisible"
      title="无人机详情"
      width="800px"
    >
      <div v-if="selectedDrone" class="drone-details">
        <div class="details-header">
          <h3>{{ selectedDrone.deviceId }}</h3>
          <p>{{ selectedDrone.areaId }} - {{ selectedDrone.status }}</p>
        </div>
        <div class="details-content">
          <div class="details-section">
            <h4>基本信息</h4>
            <el-table :data="[selectedDrone]" style="width: 100%" border>
              <el-table-column prop="deviceId" label="设备ID" />
              <el-table-column prop="areaId" label="区域ID" />
              <el-table-column prop="batteryLevel" label="电池电量" />
              <el-table-column prop="signalStrength" label="信号强度" />
              <el-table-column prop="altitude" label="高度" />
              <el-table-column prop="speed" label="速度" />
              <el-table-column prop="direction" label="方向" />
            </el-table>
          </div>
          <div class="details-section">
            <h4>水质数据</h4>
            <el-table :data="selectedDrone.sensorData" style="width: 100%" border>
              <el-table-column prop="sensorType" label="传感器类型" />
              <el-table-column prop="value" label="值" />
              <el-table-column prop="unit" label="单位" />
            </el-table>
          </div>
          <div class="details-section">
            <h4>鱼塘边界数据</h4>
            <el-table :data="[selectedDrone.pondBoundary]" style="width: 100%" border>
              <el-table-column prop="pondId" label="鱼塘ID" />
              <el-table-column prop="area" label="面积" />
              <el-table-column prop="perimeter" label="周长" />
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

    <!-- 违规行为详情弹窗 -->
    <el-dialog
      v-model="violationDetailsVisible"
      title="违规行为详情"
      width="600px"
    >
      <div v-if="selectedViolation" class="violation-details">
        <div class="violation-details-header">
          <h3>{{ selectedViolation.type }}</h3>
          <el-tag :type="selectedViolation.confidence > 0.8 ? 'danger' : 'warning'">
            {{ selectedViolation.confidence * 100 | toFixed(0) }}%
          </el-tag>
        </div>
        <div class="violation-details-body">
          <p class="violation-details-location">位置: {{ selectedViolation.location.latitude }}, {{ selectedViolation.location.longitude }}</p>
          <p class="violation-details-time">时间: {{ selectedViolation.timestamp }}</p>
          <p class="violation-details-description">描述: {{ selectedViolation.description }}</p>
          <div class="violation-details-image">
            <h4>现场图片</h4>
            <el-image
              :src="selectedViolation.imageUrl"
              fit="cover"
              style="width: 100%; height: 300px"
            />
          </div>
        </div>
      </div>
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="violationDetailsVisible = false">关闭</el-button>
          <el-button type="primary" @click="reportViolation">上报处理</el-button>
        </span>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted, onUnmounted, watch } from 'vue'
import { Refresh, Download, Warning, Info, Check, Close } from '@element-plus/icons-vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import * as echarts from 'echarts'

// 数据
const drones = ref([])
const searchQuery = ref('')
const selectedDroneId = ref('')
const controlDialogVisible = ref(false)
const detailsDialogVisible = ref(false)
const violationDetailsVisible = ref(false)
const selectedDrone = ref(null)
const selectedViolation = ref(null)
const temperatureChart = ref(null)
const phChart = ref(null)
const turbidityChart = ref(null)
const codChart = ref(null)
const temperatureChartInstance = ref(null)
const phChartInstance = ref(null)
const turbidityChartInstance = ref(null)
const codChartInstance = ref(null)
const violations = ref([])

// 计算属性
const filteredDrones = computed(() => {
  if (!searchQuery.value) return drones.value
  return drones.value.filter(drone => 
    drone.deviceId.includes(searchQuery.value) || 
    drone.areaId.includes(searchQuery.value)
  )
})

const totalPonds = computed(() => {
  return drones.reduce((total, drone) => total + 1, 0)
})

const normalOperationCount = computed(() => {
  if (drones.value.length === 0) return 0
  const normalCount = drones.value.filter(drone => drone.status === '正常').length
  return Math.round((normalCount / drones.value.length) * 100)
})

const violationCount = computed(() => {
  return violations.value.length
})

// 控制表单
const controlForm = reactive({
  targetAltitude: '',
  targetLatitude: '',
  targetLongitude: '',
  speed: 5,
  taskType: '巡逻'
})

// 方法
const getBatteryColor = (level) => {
  if (level > 70) return '#67C23A'
  if (level > 30) return '#E6A23C'
  return '#F56C6C'
}

const viewDetails = (drone) => {
  selectedDrone.value = drone
  detailsDialogVisible.value = true
}

const controlDrone = (drone) => {
  selectedDrone.value = drone
  controlForm.targetAltitude = drone.altitude
  controlForm.targetLatitude = drone.latitude
  controlForm.targetLongitude = drone.longitude
  controlForm.speed = drone.speed
  controlDialogVisible.value = true
}

const executeControl = () => {
  // 模拟控制指令执行
  ElMessage.success('控制指令已发送')
  controlDialogVisible.value = false
}

const viewViolationDetails = (violation) => {
  selectedViolation.value = violation
  violationDetailsVisible.value = true
}

const reportViolation = () => {
  // 模拟违规行为上报
  ElMessage.success('违规行为已上报')
  violationDetailsVisible.value = false
}

const refreshData = () => {
  // 模拟数据刷新
  fetchDrones()
  fetchViolations()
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

const fetchDrones = () => {
  // 模拟数据
  drones.value = [
    {
      deviceId: 'DRONE_001',
      areaId: 'AREA001',
      status: '正常',
      batteryLevel: 85,
      signalStrength: 90,
      altitude: 100,
      speed: 15,
      direction: 180,
      latitude: 26.6583,
      longitude: 119.6527,
      lastUpdated: new Date().toLocaleString(),
      sensorData: [
        { sensorType: 'water_temperature', value: 25.5, unit: '°C' },
        { sensorType: 'ph', value: 7.5, unit: 'pH' },
        { sensorType: 'turbidity', value: 15.2, unit: 'NTU' },
        { sensorType: 'cod', value: 35.8, unit: 'mg/L' },
        { sensorType: 'suspended_solids', value: 50.2, unit: 'mg/L' },
        { sensorType: 'chlorophyll_a', value: 2.5, unit: 'μg/L' }
      ],
      pondBoundary: {
        pondId: 'POND_123',
        area: 2.5,
        perimeter: 500,
        coordinates: [
          [119.6527, 26.6583],
          [119.6530, 26.6583],
          [119.6530, 26.6580],
          [119.6527, 26.6580]
        ]
      }
    },
    {
      deviceId: 'DRONE_002',
      areaId: 'AREA002',
      status: '正常',
      batteryLevel: 70,
      signalStrength: 85,
      altitude: 120,
      speed: 18,
      direction: 90,
      latitude: 26.7583,
      longitude: 119.7527,
      lastUpdated: new Date().toLocaleString(),
      sensorData: [
        { sensorType: 'water_temperature', value: 24.8, unit: '°C' },
        { sensorType: 'ph', value: 7.3, unit: 'pH' },
        { sensorType: 'turbidity', value: 10.5, unit: 'NTU' },
        { sensorType: 'cod', value: 28.5, unit: 'mg/L' },
        { sensorType: 'suspended_solids', value: 40.8, unit: 'mg/L' },
        { sensorType: 'chlorophyll_a', value: 1.8, unit: 'μg/L' }
      ],
      pondBoundary: {
        pondId: 'POND_456',
        area: 3.2,
        perimeter: 600,
        coordinates: [
          [119.7527, 26.7583],
          [119.7530, 26.7583],
          [119.7530, 26.7580],
          [119.7527, 26.7580]
        ]
      }
    },
    {
      deviceId: 'DRONE_003',
      areaId: 'AREA003',
      status: '异常',
      batteryLevel: 20,
      signalStrength: 60,
      altitude: 80,
      speed: 5,
      direction: 0,
      latitude: 26.8583,
      longitude: 119.8527,
      lastUpdated: new Date().toLocaleString(),
      sensorData: [
        { sensorType: 'water_temperature', value: 26.2, unit: '°C' },
        { sensorType: 'ph', value: 6.8, unit: 'pH' },
        { sensorType: 'turbidity', value: 30.5, unit: 'NTU' },
        { sensorType: 'cod', value: 65.2, unit: 'mg/L' },
        { sensorType: 'suspended_solids', value: 120.5, unit: 'mg/L' },
        { sensorType: 'chlorophyll_a', value: 5.2, unit: 'μg/L' }
      ],
      pondBoundary: {
        pondId: 'POND_789',
        area: 1.8,
        perimeter: 400,
        coordinates: [
          [119.8527, 26.8583],
          [119.8530, 26.8583],
          [119.8530, 26.8580],
          [119.8527, 26.8580]
        ]
      }
    }
  ]
  
  if (drones.value.length > 0 && !selectedDroneId.value) {
    selectedDroneId.value = drones.value[0].deviceId
  }
}

const fetchViolations = () => {
  // 模拟数据
  violations.value = [
    {
      id: 1,
      type: '违规排放',
      confidence: 0.92,
      location: {
        latitude: 26.6583,
        longitude: 119.6527
      },
      timestamp: new Date().toLocaleString(),
      description: '鱼塘排放口检测到异常水体排放，水质参数超标',
      imageUrl: 'https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=aquaculture%20pond%20illegal%20discharge%20site%20with%20polluted%20water%20flowing%20out&image_size=square_hd'
    },
    {
      id: 2,
      type: '过量投喂',
      confidence: 0.85,
      location: {
        latitude: 26.7583,
        longitude: 119.7527
      },
      timestamp: new Date().toLocaleString(),
      description: '检测到鱼塘投喂量异常，可能导致水质恶化',
      imageUrl: 'https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=aquaculture%20pond%20with%20excessive%20feeding%20and%20food%20waste%20floating%20on%20water&image_size=square_hd'
    },
    {
      id: 3,
      type: '死鱼检测',
      confidence: 0.95,
      location: {
        latitude: 26.8583,
        longitude: 119.8527
      },
      timestamp: new Date().toLocaleString(),
      description: '检测到鱼塘中有大量死鱼，可能存在病害',
      imageUrl: 'https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=aquaculture%20pond%20with%20dead%20fish%20floating%20on%20water%20surface&image_size=square_hd'
    }
  ]
}

const initCharts = () => {
  // 模拟数据
  const hours = Array.from({ length: 24 }, (_, i) => `${i}:00`)
  const temperatureData = Array.from({ length: 24 }, () => Math.random() * 5 + 20)
  const phData = Array.from({ length: 24 }, () => Math.random() * 1 + 7)
  const turbidityData = Array.from({ length: 24 }, () => Math.random() * 20 + 5)
  const codData = Array.from({ length: 24 }, () => Math.random() * 30 + 20)
  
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
  
  // 浊度图表
  if (turbidityChartInstance.value) {
    turbidityChartInstance.value.dispose()
  }
  turbidityChartInstance.value = echarts.init(turbidityChart.value)
  turbidityChartInstance.value.setOption({
    tooltip: {
      trigger: 'axis'
    },
    xAxis: {
      type: 'category',
      data: hours
    },
    yAxis: {
      type: 'value',
      name: 'NTU'
    },
    series: [{
      data: turbidityData,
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
  
  // COD图表
  if (codChartInstance.value) {
    codChartInstance.value.dispose()
  }
  codChartInstance.value = echarts.init(codChart.value)
  codChartInstance.value.setOption({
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
      data: codData,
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
}

const handleResize = () => {
  temperatureChartInstance.value?.resize()
  phChartInstance.value?.resize()
  turbidityChartInstance.value?.resize()
  codChartInstance.value?.resize()
}

// 过滤器
const toFixed = (value, digits) => {
  return parseFloat(value).toFixed(digits)
}

// 生命周期
onMounted(() => {
  fetchDrones()
  fetchViolations()
  setTimeout(() => {
    initCharts()
  }, 100)
  window.addEventListener('resize', handleResize)
})

onUnmounted(() => {
  window.removeEventListener('resize', handleResize)
  temperatureChartInstance.value?.dispose()
  phChartInstance.value?.dispose()
  turbidityChartInstance.value?.dispose()
  codChartInstance.value?.dispose()
})
</script>

<style scoped>
.drone-container {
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

.drone-list-section {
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

.violation-section {
  margin-bottom: 30px;
  background-color: white;
  border-radius: 8px;
  padding: 20px;
  box-shadow: 0 2px 12px 0 rgba(0, 0, 0, 0.1);
}

.violation-grid {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(300px, 1fr));
  gap: 20px;
}

.violation-card {
  background-color: #f9f9f9;
  border-radius: 8px;
  padding: 20px;
  border-left: 4px solid #F56C6C;
}

.violation-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 15px;
}

.violation-header h3 {
  font-size: 16px;
  font-weight: 600;
  color: #303133;
  margin: 0;
}

.violation-body {
  display: flex;
  flex-direction: column;
  gap: 10px;
}

.violation-location,
.violation-time {
  font-size: 14px;
  color: #606266;
  margin: 0;
}

.no-violation {
  grid-column: 1 / -1;
  padding: 40px;
  text-align: center;
}

.drone-details {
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

.violation-details {
  padding: 20px;
}

.violation-details-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
  padding-bottom: 10px;
  border-bottom: 1px solid #e4e7ed;
}

.violation-details-header h3 {
  font-size: 18px;
  font-weight: 600;
  color: #303133;
  margin: 0;
}

.violation-details-body {
  display: flex;
  flex-direction: column;
  gap: 15px;
}

.violation-details-location,
.violation-details-time,
.violation-details-description {
  font-size: 14px;
  color: #606266;
  margin: 0;
}

.violation-details-image {
  margin-top: 10px;
}

.violation-details-image h4 {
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
