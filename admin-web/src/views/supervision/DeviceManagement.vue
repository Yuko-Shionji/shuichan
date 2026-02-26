<template>
  <div class="device-management">
    <div class="page-header">
      <div class="header-stats">
        <div class="stat-item clickable" @click="drillDownStat('total')">
          <span class="stat-value">{{ deviceStats.total }}</span>
          <span class="stat-label">设备总数</span>
          <el-icon class="drill-icon"><ArrowRight /></el-icon>
        </div>
        <div class="stat-item online clickable" @click="drillDownStat('online')">
          <span class="stat-value">{{ deviceStats.online }}</span>
          <span class="stat-label">在线设备</span>
          <el-icon class="drill-icon"><ArrowRight /></el-icon>
        </div>
        <div class="stat-item warning clickable" @click="drillDownStat('offline')">
          <span class="stat-value">{{ deviceStats.offline }}</span>
          <span class="stat-label">离线设备</span>
          <el-icon class="drill-icon"><ArrowRight /></el-icon>
        </div>
        <div class="stat-item danger clickable" @click="drillDownStat('fault')">
          <span class="stat-value">{{ deviceStats.fault }}</span>
          <span class="stat-label">故障设备</span>
          <el-icon class="drill-icon"><ArrowRight /></el-icon>
        </div>
      </div>
      <div class="header-actions">
        <el-button :icon="Download" @click="exportData">批量导出</el-button>
        <el-button type="primary" :icon="Plus" @click="addDevice">添加设备</el-button>
        <el-button :icon="Refresh" @click="refreshDevices">刷新状态</el-button>
      </div>
    </div>
    
    <div class="device-body">
      <div class="left-panel">
        <div class="panel-card">
          <div class="card-header">
            <span class="title">设备分布热力图</span>
            <div class="layer-controls">
              <el-checkbox v-model="showAirLayer" @change="toggleLayer('air')">空域</el-checkbox>
              <el-checkbox v-model="showWaterLayer" @change="toggleLayer('water')">水域</el-checkbox>
              <el-checkbox v-model="showShoreLayer" @change="toggleLayer('shore')">岸线</el-checkbox>
            </div>
          </div>
          <div class="card-body">
            <div ref="heatmapRef" class="heatmap-container"></div>
            <div class="heatmap-legend">
              <div class="legend-item air">
                <span class="legend-marker"></span>
                <span class="legend-label">空域设备 ({{ deviceStats.air }})</span>
              </div>
              <div class="legend-item water">
                <span class="legend-marker"></span>
                <span class="legend-label">水域设备 ({{ deviceStats.water }})</span>
              </div>
              <div class="legend-item shore">
                <span class="legend-marker"></span>
                <span class="legend-label">岸线设备 ({{ deviceStats.shore }})</span>
              </div>
            </div>
          </div>
        </div>
        
        <div class="panel-card">
          <div class="card-header">
            <span class="title">设备类型占比</span>
          </div>
          <div class="card-body">
            <div ref="pieChartRef" class="pie-chart"></div>
          </div>
        </div>
      </div>
      
      <div class="center-panel">
        <div class="panel-card full-height">
          <div class="card-header">
            <span class="title">设备列表</span>
            <div class="header-controls">
              <el-select v-model="dimensionFilter" size="small" placeholder="空-水-岸筛选" style="width: 120px; margin-right: 10px" @change="handleDimensionChange">
                <el-option label="全部维度" value="all" />
                <el-option label="空域" value="air" />
                <el-option label="水域" value="water" />
                <el-option label="岸线" value="shore" />
              </el-select>
              <el-select v-model="statusFilter" size="small" placeholder="状态筛选" style="width: 100px; margin-right: 10px" @change="handleStatusChange">
                <el-option label="全部状态" value="all" />
                <el-option label="在线" value="online" />
                <el-option label="离线" value="offline" />
                <el-option label="故障" value="fault" />
              </el-select>
              <el-input v-model="searchKeyword" placeholder="搜索设备" style="width: 200px" clearable>
                <template #prefix><el-icon><Search /></el-icon></template>
              </el-input>
              <el-dropdown @command="handleMoreActions" trigger="click">
                <el-button type="primary" size="small">
                  更多操作<el-icon class="el-icon--right"><arrow-down /></el-icon>
                </el-button>
                <template #dropdown>
                  <el-dropdown-menu>
                    <el-dropdown-item command="export">导出设备列表</el-dropdown-item>
                    <el-dropdown-item command="batchMaintain">批量维护</el-dropdown-item>
                    <el-dropdown-item command="viewMap">查看设备地图</el-dropdown-item>
                    <el-dropdown-item command="generateReport">生成报告</el-dropdown-item>
                  </el-dropdown-menu>
                </template>
              </el-dropdown>
            </div>
          </div>
          <div class="card-body">
            <div class="batch-actions" v-if="selectedDevices.length > 0">
              <span class="selected-count">已选择 {{ selectedDevices.length }} 台设备</span>
              <el-button type="primary" size="small" @click="batchMaintain">批量维护</el-button>
              <el-button type="warning" size="small" @click="batchExport">批量导出</el-button>
              <el-button type="danger" size="small" @click="batchRemove">批量移除</el-button>
            </div>
            <div class="table-container">
              <el-table 
                :data="filteredDevices" 
                style="width: 100%" 
                height="100%"
                @selection-change="handleSelectionChange"
              >
              <el-table-column type="selection" width="55" />
              <el-table-column prop="id" label="设备编号" width="120" />
              <el-table-column prop="name" label="设备名称" width="150">
                <template #default="{ row }">
                  <div class="device-name-cell">
                    <el-icon class="device-icon" :class="getDeviceDimension(row.type)">
                      <component :is="getDeviceIcon(row.type)" />
                    </el-icon>
                    <span>{{ row.name }}</span>
                  </div>
                </template>
              </el-table-column>
              <el-table-column prop="type" label="设备类型" width="100">
                <template #default="{ row }">
                  <el-tag :type="getDeviceTypeTag(row.type)" size="small">
                    {{ row.type }}
                  </el-tag>
                </template>
              </el-table-column>
              <el-table-column prop="dimension" label="协同层级" width="100">
                <template #default="{ row }">
                  <el-tag :type="getDimensionTag(row.dimension)" size="small">
                    {{ getDimensionText(row.dimension) }}
                  </el-tag>
                </template>
              </el-table-column>
              <el-table-column prop="location" label="安装位置" width="180" />
              <el-table-column prop="status" label="状态" width="100">
                <template #default="{ row }">
                  <el-tag :type="getStatusType(row.status)" size="small">
                    {{ row.statusText }}
                  </el-tag>
                </template>
              </el-table-column>
              <el-table-column prop="lastUpdate" label="最后更新" width="160" />
              <el-table-column label="操作" fixed="right" width="280">
                <template #default="{ row }">
                  <el-button type="primary" text size="small" @click="viewDevice(row)">详情</el-button>
                  <el-button type="warning" text size="small" @click="maintainDevice(row)">维护</el-button>
                  <el-button type="success" text size="small" @click="viewHistory(row)">历史</el-button>
                  <el-button type="danger" text size="small" @click="removeDevice(row)">移除</el-button>
                </template>
              </el-table-column>
            </el-table>
            </div>
            <div class="expand-section" v-show="showExpandSection">
              <div class="expand-header" @click="toggleExpand">
                <span>展开更多内容</span>
                <el-icon :class="{ 'rotate': showExpandContent }"><arrow-down /></el-icon>
              </div>
              <div class="expand-content" v-show="showExpandContent">
                <div class="additional-info">
                  <h4>设备运维统计</h4>
                  <div class="stats-grid">
                    <div class="stat-item">
                      <span class="stat-label">今日巡检次数</span>
                      <span class="stat-value">24</span>
                    </div>
                    <div class="stat-item">
                      <span class="stat-label">本周故障处理</span>
                      <span class="stat-value">5</span>
                    </div>
                    <div class="stat-item">
                      <span class="stat-label">本月维护计划</span>
                      <span class="stat-value">18</span>
                    </div>
                    <div class="stat-item">
                      <span class="stat-label">设备可用率</span>
                      <span class="stat-value">96.8%</span>
                    </div>
                  </div>
                  <div class="maintenance-plans">
                    <h4>近期维护计划</h4>
                    <ul>
                      <li>2024-03-16: 无人机1号电池更换</li>
                      <li>2024-03-17: 水质传感器校准</li>
                      <li>2024-03-18: 摄像头镜头清洁</li>
                      <li>2024-03-19: 无人船螺旋桨检查</li>
                    </ul>
                  </div>
                </div>
              </div>
            </div>
          </div>
        </div>
      </div>
      
      <div class="right-panel">
        <div class="panel-card">
          <div class="card-header">
            <span class="title">状态趋势</span>
            <el-select v-model="trendPeriod" size="small" style="width: 100px">
              <el-option label="近7天" value="7" />
              <el-option label="近30天" value="30" />
              <el-option label="近90天" value="90" />
            </el-select>
          </div>
          <div class="card-body">
            <div ref="trendChartRef" class="trend-chart"></div>
          </div>
        </div>
        
        <div class="panel-card">
          <div class="card-header">
            <span class="title">实时预警</span>
            <el-badge :value="alertCount" type="danger" />
          </div>
          <div class="card-body">
            <div class="alert-list">
              <div class="alert-item" v-for="alert in alerts" :key="alert.id" :class="alert.level">
                <div class="alert-icon">
                  <el-icon><Warning /></el-icon>
                </div>
                <div class="alert-content">
                  <div class="alert-title">{{ alert.title }}</div>
                  <div class="alert-desc">{{ alert.description }}</div>
                  <div class="alert-time">{{ alert.time }}</div>
                </div>
                <el-button type="primary" size="small" @click="handleAlert(alert)">处理</el-button>
              </div>
            </div>
          </div>
        </div>
      </div>
    </div>
    
    <el-dialog 
      v-model="detailDialogVisible" 
      :title="currentDevice?.name + ' - 设备详情'" 
      width="900px"
      class="detail-dialog"
    >
      <div class="device-detail" v-if="currentDevice">
        <div class="detail-tabs">
          <el-tabs v-model="activeTab">
            <el-tab-pane label="基本信息" name="basic">
              <div class="tab-content">
                <el-descriptions :column="2" border>
                  <el-descriptions-item label="设备编号">{{ currentDevice.id }}</el-descriptions-item>
                  <el-descriptions-item label="设备名称">{{ currentDevice.name }}</el-descriptions-item>
                  <el-descriptions-item label="设备类型">{{ currentDevice.type }}</el-descriptions-item>
                  <el-descriptions-item label="协同层级">{{ getDimensionText(currentDevice.dimension) }}</el-descriptions-item>
                  <el-descriptions-item label="安装位置">{{ currentDevice.location }}</el-descriptions-item>
                  <el-descriptions-item label="当前状态">
                    <el-tag :type="getStatusType(currentDevice.status)">{{ currentDevice.statusText }}</el-tag>
                  </el-descriptions-item>
                  <el-descriptions-item label="最后更新">{{ currentDevice.lastUpdate }}</el-descriptions-item>
                  <el-descriptions-item label="安装时间">{{ currentDevice.installTime }}</el-descriptions-item>
                </el-descriptions>
              </div>
            </el-tab-pane>
            <el-tab-pane label="维护记录" name="maintenance">
              <div class="tab-content">
                <el-timeline>
                  <el-timeline-item 
                    v-for="(record, index) in maintenanceRecords" 
                    :key="index"
                    :timestamp="record.time"
                    :type="record.type"
                  >
                    <div class="maintenance-item">
                      <div class="maintenance-title">{{ record.title }}</div>
                      <div class="maintenance-desc">{{ record.description }}</div>
                      <div class="maintenance-operator">操作人：{{ record.operator }}</div>
                    </div>
                  </el-timeline-item>
                </el-timeline>
              </div>
            </el-tab-pane>
            <el-tab-pane label="故障历史" name="fault">
              <div class="tab-content">
                <el-table :data="faultHistory" style="width: 100%">
                  <el-table-column prop="time" label="故障时间" width="160" />
                  <el-table-column prop="type" label="故障类型" width="120" />
                  <el-table-column prop="description" label="故障描述" />
                  <el-table-column prop="duration" label="持续时间" width="100" />
                  <el-table-column prop="status" label="处理状态" width="100">
                    <template #default="{ row }">
                      <el-tag :type="row.status === 'resolved' ? 'success' : 'warning'" size="small">
                        {{ row.status === 'resolved' ? '已解决' : '处理中' }}
                      </el-tag>
                    </template>
                  </el-table-column>
                </el-table>
              </div>
            </el-tab-pane>
            <el-tab-pane label="状态趋势" name="trend">
              <div class="tab-content">
                <div ref="deviceTrendChartRef" class="device-trend-chart"></div>
              </div>
            </el-tab-pane>
          </el-tabs>
        </div>
      </div>
      <template #footer>
        <el-button @click="detailDialogVisible = false">关闭</el-button>
        <el-button type="primary" @click="createMaintenanceOrder">创建维护工单</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, computed, onMounted, onUnmounted, nextTick } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Plus, Refresh, Search, Position, VideoCamera, Odometer, Cpu, Ship, ArrowRight, Download, Warning } from '@element-plus/icons-vue'
import * as echarts from 'echarts'

const selectedCategory = ref('all')
const searchKeyword = ref('')
const dimensionFilter = ref('all')
const statusFilter = ref('all')
const trendPeriod = ref('30')
const selectedDevices = ref([])
const detailDialogVisible = ref(false)
const currentDevice = ref(null)
const activeTab = ref('basic')
const showExpandSection = ref(true)
const showExpandContent = ref(false)

const showAirLayer = ref(true)
const showWaterLayer = ref(true)
const showShoreLayer = ref(true)

const heatmapRef = ref(null)
const pieChartRef = ref(null)
const trendChartRef = ref(null)
const deviceTrendChartRef = ref(null)

let heatmapChart = null
let pieChart = null
let trendChart = null
let deviceTrendChart = null

const deviceStats = ref({
  total: 143,
  online: 136,
  offline: 5,
  fault: 2,
  air: 5,
  water: 88,
  shore: 50
})

const deviceList = ref([
  { id: 'DRN-001', name: '无人机1号', type: '无人机', dimension: 'air', location: '恒兴南沙基地', status: 'online', statusText: '在线', lastUpdate: '2025-07-15 10:30:00', installTime: '2025-05-10 09:00:00', x: 20, y: 30 },
  { id: 'DRN-002', name: '无人机2号', type: '无人机', dimension: 'air', location: '太二基地', status: 'online', statusText: '在线', lastUpdate: '2025-07-15 10:28:00', installTime: '2025-05-12 14:00:00', x: 60, y: 40 },
  { id: 'DRN-003', name: '无人机3号', type: '无人机', dimension: 'air', location: '肇庆示范点', status: 'online', statusText: '在线', lastUpdate: '2025-07-15 10:25:00', installTime: '2025-05-15 10:00:00', x: 80, y: 60 },
  { id: 'BT-001', name: '无人船1号', type: '无人船', dimension: 'water', location: '恒兴南沙基地', status: 'online', statusText: '在线', lastUpdate: '2025-07-15 10:30:00', installTime: '2025-05-08 08:00:00', x: 25, y: 45 },
  { id: 'BT-002', name: '无人船2号', type: '无人船', dimension: 'water', location: '太二基地', status: 'online', statusText: '在线', lastUpdate: '2025-07-15 10:27:00', installTime: '2025-05-10 10:00:00', x: 65, y: 55 },
  { id: 'CAM-001', name: '岸基摄像头1', type: '摄像头', dimension: 'shore', location: '恒兴南沙基地-1号塘', status: 'online', statusText: '在线', lastUpdate: '2025-07-15 10:30:00', installTime: '2025-05-05 15:00:00', x: 15, y: 70 },
  { id: 'CAM-023', name: '岸基摄像头23', type: '摄像头', dimension: 'shore', location: '肇庆示范点1', status: 'offline', statusText: '离线', lastUpdate: '2025-07-15 06:00:00', installTime: '2025-05-20 09:00:00', x: 75, y: 75 },
  { id: 'SEN-001', name: '水质传感器1', type: '传感器', dimension: 'shore', location: '恒兴南沙基地-1号塘', status: 'online', statusText: '在线', lastUpdate: '2025-07-15 10:30:00', installTime: '2025-05-01 10:00:00', x: 18, y: 72 },
  { id: 'SEN-045', name: '水质传感器45', type: '传感器', dimension: 'shore', location: '太二基地1-3号塘', status: 'fault', statusText: '故障', lastUpdate: '2025-07-15 08:15:00', installTime: '2025-05-15 14:00:00', x: 62, y: 58 },
  { id: 'SEN-086', name: '水质传感器86', type: '传感器', dimension: 'shore', location: '肇庆示范点-2号塘', status: 'online', statusText: '在线', lastUpdate: '2025-07-15 10:29:00', installTime: '2025-05-18 11:00:00', x: 78, y: 68 }
])

const maintenanceRecords = ref([
  { time: '2025-07-15 09:00', type: 'primary', title: '定期维护', description: '对设备进行常规检查和清洁', operator: '张工程师' },
  { time: '2025-07-10 14:30', type: 'warning', title: '故障修复', description: '修复传感器数据传输异常问题', operator: '李工程师' },
  { time: '2025-07-05 10:00', type: 'success', title: '固件升级', description: '升级设备固件至最新版本', operator: '王工程师' }
])

const faultHistory = ref([
  { time: '2025-07-15 08:15', type: '通信故障', description: '设备与服务器连接中断', duration: '2小时', status: 'processing' },
  { time: '2025-07-10 14:00', type: '数据异常', description: '传感器读数超出正常范围', duration: '30分钟', status: 'resolved' },
  { time: '2025-07-05 09:30', type: '电源故障', description: '设备供电不稳定', duration: '1小时', status: 'resolved' }
])

const alerts = ref([
  { id: 1, level: 'danger', title: '设备离线预警', description: 'CAM-023 岸基摄像头23 已离线超过4小时', time: '2025-07-15 10:30' },
  { id: 2, level: 'warning', title: '设备故障预警', description: 'SEN-045 水质传感器45 出现通信异常', time: '2025-07-15 08:15' },
  { id: 3, level: 'info', title: '维护提醒', description: 'DRN-001 无人机1号 需要进行定期维护', time: '2025-07-15 07:00' }
])

const alertCount = computed(() => alerts.value.filter(a => a.level === 'danger' || a.level === 'warning').length)

const filteredDevices = computed(() => {
  let result = deviceList.value
  if (dimensionFilter.value !== 'all') {
    result = result.filter(d => d.dimension === dimensionFilter.value)
  }
  if (statusFilter.value !== 'all') {
    result = result.filter(d => d.status === statusFilter.value)
  }
  if (searchKeyword.value) {
    result = result.filter(d => d.name.includes(searchKeyword.value) || d.id.includes(searchKeyword.value))
  }
  return result
})

const getDeviceIcon = (type) => {
  const icons = { '无人机': 'Position', '无人船': 'Ship', '摄像头': 'VideoCamera', '传感器': 'Odometer' }
  return icons[type] || 'Cpu'
}

const getDeviceDimension = (type) => {
  const dimensions = { '无人机': 'air', '无人船': 'water', '摄像头': 'shore', '传感器': 'shore' }
  return dimensions[type] || 'shore'
}

const getDeviceTypeTag = (type) => {
  const tags = { '无人机': 'primary', '无人船': 'success', '摄像头': 'warning', '传感器': 'info' }
  return tags[type] || 'info'
}

const getDimensionTag = (dimension) => {
  const tags = { air: 'primary', water: 'success', shore: 'warning' }
  return tags[dimension] || 'info'
}

const getDimensionText = (dimension) => {
  const texts = { air: '空域', water: '水域', shore: '岸线' }
  return texts[dimension] || '未知'
}

const getStatusType = (status) => {
  const types = { online: 'success', offline: 'warning', fault: 'danger' }
  return types[status] || 'info'
}

const handleSelectionChange = (selection) => {
  selectedDevices.value = selection
}

const drillDownStat = (type) => {
  statusFilter.value = type === 'total' ? 'all' : type
  ElMessage.info(`已筛选${type === 'total' ? '全部' : type === 'online' ? '在线' : type === 'offline' ? '离线' : '故障'}设备`)
}

const handleDimensionChange = () => {}
const handleStatusChange = () => {}

const toggleLayer = (layer) => {
  const layerNames = { air: '空域', water: '水域', shore: '岸线' }
  ElMessage.success(`${layerNames[layer]}图层已${eval(`show${layer.charAt(0).toUpperCase() + layer.slice(1)}Layer`).value ? '显示' : '隐藏'}`)
  initHeatmapChart()
}

const viewDevice = (device) => {
  currentDevice.value = device
  detailDialogVisible.value = true
  nextTick(() => {
    initDeviceTrendChart()
  })
}

const maintainDevice = (device) => ElMessage.info(`维护设备: ${device.name}`)
const viewHistory = (device) => ElMessage.info(`查看历史: ${device.name}`)
const removeDevice = (device) => {
  ElMessageBox.confirm(`确定要移除设备 ${device.name} 吗？`, '确认', {
    type: 'warning'
  }).then(() => {
    ElMessage.success('设备已移除')
  })
}

const batchMaintain = () => ElMessage.success(`批量维护 ${selectedDevices.value.length} 台设备`)
const batchExport = () => ElMessage.success(`批量导出 ${selectedDevices.value.length} 台设备数据`)
const batchRemove = () => {
  ElMessageBox.confirm(`确定要移除选中的 ${selectedDevices.value.length} 台设备吗？`, '确认', {
    type: 'warning'
  }).then(() => {
    ElMessage.success('设备已批量移除')
    selectedDevices.value = []
  })
}

const exportData = () => ElMessage.success('设备数据导出中...')
const addDevice = () => ElMessage.success('添加设备')
const refreshDevices = () => ElMessage.success('设备状态已刷新')

const toggleExpand = () => {
  showExpandContent.value = !showExpandContent.value
}

const handleMoreActions = (command) => {
  switch(command) {
    case 'export':
      ElMessage.success('设备列表导出中...')
      break
    case 'batchMaintain':
      ElMessage.success('批量维护功能已启动')
      break
    case 'viewMap':
      ElMessage.success('正在跳转到设备地图页面')
      break
    case 'generateReport':
      ElMessage.success('设备运维报告生成中...')
      break
  }
}

const handleAlert = (alert) => {
  ElMessage.success(`正在处理: ${alert.title}`)
}

const createMaintenanceOrder = () => {
  ElMessage.success('维护工单已创建，已同步至预警中心和应急管理模块')
  detailDialogVisible.value = false
}

const initHeatmapChart = () => {
  if (!heatmapRef.value) return
  if (heatmapChart) heatmapChart.dispose()
  heatmapChart = echarts.init(heatmapRef.value)
  
  const data = []
  if (showAirLayer.value) {
    deviceList.value.filter(d => d.dimension === 'air').forEach(d => {
      data.push({ name: d.name, value: [d.x, d.y, 1], itemStyle: { color: '#409eff' } })
    })
  }
  if (showWaterLayer.value) {
    deviceList.value.filter(d => d.dimension === 'water').forEach(d => {
      data.push({ name: d.name, value: [d.x, d.y, 1], itemStyle: { color: '#67c23a' } })
    })
  }
  if (showShoreLayer.value) {
    deviceList.value.filter(d => d.dimension === 'shore').forEach(d => {
      data.push({ name: d.name, value: [d.x, d.y, 1], itemStyle: { color: '#e6a23c' } })
    })
  }
  
  heatmapChart.setOption({
    tooltip: { trigger: 'item', backgroundColor: 'rgba(13, 35, 57, 0.9)', borderColor: 'rgba(64, 158, 255, 0.3)', textStyle: { color: '#fff' } },
    grid: { left: '3%', right: '4%', bottom: '3%', top: '3%', containLabel: true },
    xAxis: { type: 'value', min: 0, max: 100, axisLine: { lineStyle: { color: 'rgba(64, 158, 255, 0.3)' } }, axisLabel: { color: '#c0c4cc' }, splitLine: { lineStyle: { color: 'rgba(64, 158, 255, 0.1)' } } },
    yAxis: { type: 'value', min: 0, max: 100, axisLine: { lineStyle: { color: 'rgba(64, 158, 255, 0.3)' } }, axisLabel: { color: '#c0c4cc' }, splitLine: { lineStyle: { color: 'rgba(64, 158, 255, 0.1)' } } },
    series: [{
      type: 'scatter',
      symbolSize: 20,
      data: data,
      itemStyle: { opacity: 0.8 }
    }]
  })
}

const initPieChart = () => {
  if (!pieChartRef.value) return
  if (pieChart) pieChart.dispose()
  pieChart = echarts.init(pieChartRef.value)
  
  pieChart.setOption({
    tooltip: { trigger: 'item', backgroundColor: 'rgba(13, 35, 57, 0.9)', borderColor: 'rgba(64, 158, 255, 0.3)', textStyle: { color: '#fff' } },
    legend: { orient: 'vertical', right: '10%', top: 'center', textStyle: { color: '#c0c4cc' } },
    series: [{
      type: 'pie',
      radius: ['40%', '70%'],
      center: ['40%', '50%'],
      data: [
        { value: 5, name: '无人机', itemStyle: { color: '#409eff' } },
        { value: 2, name: '无人船', itemStyle: { color: '#67c23a' } },
        { value: 52, name: '摄像头', itemStyle: { color: '#e6a23c' } },
        { value: 84, name: '传感器', itemStyle: { color: '#f56c6c' } }
      ],
      label: { color: '#c0c4cc' },
      labelLine: { lineStyle: { color: '#c0c4cc' } }
    }]
  })
}

const initTrendChart = () => {
  if (!trendChartRef.value) return
  if (trendChart) trendChart.dispose()
  trendChart = echarts.init(trendChartRef.value)
  
  const dates = []
  const onlineData = []
  const offlineData = []
  const faultData = []
  
  const days = parseInt(trendPeriod.value)
  const now = new Date()
  
  for (let i = days - 1; i >= 0; i--) {
    const date = new Date(now)
    date.setDate(date.getDate() - i)
    dates.push(`${date.getMonth() + 1}/${date.getDate()}`)
    onlineData.push(Math.round(130 + Math.random() * 10))
    offlineData.push(Math.round(3 + Math.random() * 3))
    faultData.push(Math.round(1 + Math.random() * 2))
  }
  
  trendChart.setOption({
    tooltip: { trigger: 'axis', backgroundColor: 'rgba(13, 35, 57, 0.9)', borderColor: 'rgba(64, 158, 255, 0.3)', textStyle: { color: '#fff' } },
    legend: { data: ['在线', '离线', '故障'], textStyle: { color: '#c0c4cc' } },
    grid: { left: '3%', right: '4%', bottom: '3%', top: '15%', containLabel: true },
    xAxis: { type: 'category', data: dates, axisLine: { lineStyle: { color: 'rgba(64, 158, 255, 0.3)' } }, axisLabel: { color: '#c0c4cc' } },
    yAxis: { type: 'value', axisLine: { lineStyle: { color: 'rgba(64, 158, 255, 0.3)' } }, axisLabel: { color: '#c0c4cc' }, splitLine: { lineStyle: { color: 'rgba(64, 158, 255, 0.1)' } } },
    series: [
      { name: '在线', type: 'line', smooth: true, data: onlineData, itemStyle: { color: '#67c23a' }, areaStyle: { color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [{ offset: 0, color: 'rgba(103, 194, 58, 0.3)' }, { offset: 1, color: 'rgba(103, 194, 58, 0.05)' }]) } },
      { name: '离线', type: 'line', smooth: true, data: offlineData, itemStyle: { color: '#e6a23c' } },
      { name: '故障', type: 'line', smooth: true, data: faultData, itemStyle: { color: '#f56c6c' } }
    ]
  })
}

const initDeviceTrendChart = () => {
  if (!deviceTrendChartRef.value) return
  if (deviceTrendChart) deviceTrendChart.dispose()
  deviceTrendChart = echarts.init(deviceTrendChartRef.value)
  
  const hours = []
  const data = []
  
  for (let i = 23; i >= 0; i--) {
    hours.push(`${i}:00`)
    data.push(Math.round(80 + Math.random() * 20))
  }
  
  deviceTrendChart.setOption({
    tooltip: { trigger: 'axis', backgroundColor: 'rgba(13, 35, 57, 0.9)', borderColor: 'rgba(64, 158, 255, 0.3)', textStyle: { color: '#fff' } },
    grid: { left: '3%', right: '4%', bottom: '3%', top: '10%', containLabel: true },
    xAxis: { type: 'category', data: hours, axisLine: { lineStyle: { color: 'rgba(64, 158, 255, 0.3)' } }, axisLabel: { color: '#c0c4cc' } },
    yAxis: { type: 'value', min: 0, max: 100, axisLine: { lineStyle: { color: 'rgba(64, 158, 255, 0.3)' } }, axisLabel: { color: '#c0c4cc' }, splitLine: { lineStyle: { color: 'rgba(64, 158, 255, 0.1)' } } },
    series: [{
      name: '设备状态',
      type: 'line',
      smooth: true,
      data: data,
      itemStyle: { color: '#409eff' },
      areaStyle: { color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [{ offset: 0, color: 'rgba(64, 158, 255, 0.3)' }, { offset: 1, color: 'rgba(64, 158, 255, 0.05)' }]) }
    }]
  })
}

onMounted(() => {
  nextTick(() => {
    initHeatmapChart()
    initPieChart()
    initTrendChart()
  })
  
  window.addEventListener('resize', () => {
    heatmapChart?.resize()
    pieChart?.resize()
    trendChart?.resize()
    deviceTrendChart?.resize()
  })
})

onUnmounted(() => {
  if (heatmapChart) heatmapChart.dispose()
  if (pieChart) pieChart.dispose()
  if (trendChart) trendChart.dispose()
  if (deviceTrendChart) deviceTrendChart.dispose()
})
</script>

<style lang="scss" scoped>
.device-management {
  width: 100%;
  min-height: 100%;
  display: flex;
  flex-direction: column;
  gap: 16px;
  overflow: auto;
  padding-bottom: 20px;
}

.page-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 16px;
  background: rgba(13, 35, 57, 0.85);
  border: 1px solid rgba(64, 158, 255, 0.3);
  border-radius: 8px;
  
  .header-stats {
    display: flex;
    gap: 40px;
    
    .stat-item {
      display: flex;
      flex-direction: column;
      position: relative;
      cursor: pointer;
      transition: all 0.3s ease;
      
      &:hover {
        transform: translateY(-2px);
      }
      
      .stat-value { font-size: 28px; font-weight: 700; color: #fff; }
      .stat-label { font-size: 12px; color: #909399; }
      
      &.online .stat-value { color: #67C23A; }
      &.warning .stat-value { color: #E6A23C; }
      &.danger .stat-value { color: #F56C6C; }
      
      .drill-icon {
        position: absolute;
        right: -20px;
        top: 50%;
        transform: translateY(-50%);
        font-size: 14px;
        color: #909399;
        opacity: 0;
        transition: opacity 0.3s ease;
      }
      
      &:hover .drill-icon {
        opacity: 1;
      }
    }
  }
}

.device-body {
  flex: 1;
  display: grid;
  grid-template-columns: 350px 1fr 300px;
  gap: 16px;
  overflow: visible;
  min-height: 600px;
}

.left-panel, .right-panel {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.center-panel {
  display: flex;
  flex-direction: column;
  overflow: hidden;
}

.panel-card {
  background: rgba(13, 35, 57, 0.85);
  border: 1px solid rgba(64, 158, 255, 0.3);
  border-radius: 8px;
  display: flex;
  flex-direction: column;
  overflow: hidden;
  
  &.full-height { 
    height: 100%; 
    display: flex;
    flex-direction: column;
  }
  
  .card-header {
    display: flex;
    align-items: center;
    justify-content: space-between;
    padding: 12px 16px;
    border-bottom: 1px solid rgba(64, 158, 255, 0.15);
    flex-shrink: 0;
    
    .title { font-size: 14px; font-weight: 600; color: #fff; }
  }
  
  .card-body { 
    flex: 1; 
    padding: 16px; 
    overflow: auto;
    display: flex;
    flex-direction: column;
  }
}

.layer-controls {
  display: flex;
  gap: 12px;
  
  :deep(.el-checkbox__label) {
    color: #c0c4cc;
    font-size: 12px;
  }
}

.heatmap-container {
  height: 250px;
  width: 100%;
}

.heatmap-legend {
  display: flex;
  flex-direction: column;
  gap: 8px;
  margin-top: 12px;
  
  .legend-item {
    display: flex;
    align-items: center;
    gap: 8px;
    font-size: 12px;
    color: #c0c4cc;
    
    .legend-marker {
      width: 12px;
      height: 12px;
      border-radius: 2px;
    }
    
    &.air .legend-marker { background: #409eff; }
    &.water .legend-marker { background: #67c23a; }
    &.shore .legend-marker { background: #e6a23c; }
  }
}

.pie-chart {
  height: 200px;
  width: 100%;
}

.trend-chart {
  height: 200px;
  width: 100%;
}

.header-controls {
  display: flex;
  align-items: center;
  gap: 12px;
}

.table-container {
  flex: 1;
  overflow: hidden;
  display: flex;
  flex-direction: column;
}

.expand-section {
  margin-top: 16px;
  border-top: 1px solid rgba(64, 158, 255, 0.2);
  
  .expand-header {
    display: flex;
    align-items: center;
    justify-content: space-between;
    padding: 12px 0;
    cursor: pointer;
    color: #409eff;
    font-weight: 500;
    
    .el-icon {
      transition: transform 0.3s ease;
      
      &.rotate {
        transform: rotate(180deg);
      }
    }
  }
  
  .expand-content {
    padding: 16px 0;
    
    .additional-info {
      h4 {
        color: #fff;
        margin-bottom: 12px;
        font-size: 16px;
      }
      
      .stats-grid {
        display: grid;
        grid-template-columns: repeat(2, 1fr);
        gap: 16px;
        margin-bottom: 20px;
        
        .stat-item {
          display: flex;
          flex-direction: column;
          padding: 12px;
          background: rgba(64, 158, 255, 0.1);
          border-radius: 6px;
          border: 1px solid rgba(64, 158, 255, 0.2);
          
          .stat-label {
            font-size: 12px;
            color: #909399;
            margin-bottom: 4px;
          }
          
          .stat-value {
            font-size: 18px;
            font-weight: 600;
            color: #409eff;
          }
        }
      }
      
      .maintenance-plans {
        h4 {
          color: #fff;
          margin-bottom: 12px;
        }
        
        ul {
          list-style: none;
          padding: 0;
          margin: 0;
          
          li {
            padding: 8px 12px;
            background: rgba(0, 0, 0, 0.2);
            border-radius: 4px;
            margin-bottom: 8px;
            color: #c0c4cc;
            font-size: 13px;
            border-left: 3px solid #67c23a;
          }
        }
      }
    }
  }
}

.batch-actions {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 8px 12px;
  background: rgba(64, 158, 255, 0.1);
  border: 1px solid rgba(64, 158, 255, 0.3);
  border-radius: 6px;
  margin-bottom: 12px;
  
  .selected-count {
    font-size: 13px;
    color: #409eff;
    font-weight: 500;
  }
}

.device-name-cell {
  display: flex;
  align-items: center;
  gap: 8px;
  
  .device-icon {
    font-size: 16px;
    
    &.air { color: #409eff; }
    &.water { color: #67c23a; }
    &.shore { color: #e6a23c; }
  }
}

.alert-list {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.alert-item {
  display: flex;
  gap: 12px;
  padding: 12px;
  background: rgba(0, 0, 0, 0.2);
  border-radius: 6px;
  border-left: 3px solid;
  
  &.danger { border-left-color: #f56c6c; }
  &.warning { border-left-color: #e6a23c; }
  &.info { border-left-color: #409eff; }
  
  .alert-icon {
    font-size: 20px;
    color: #e6a23c;
  }
  
  .alert-content {
    flex: 1;
    display: flex;
    flex-direction: column;
    gap: 4px;
    
    .alert-title {
      font-size: 13px;
      font-weight: 600;
      color: #fff;
    }
    
    .alert-desc {
      font-size: 12px;
      color: #909399;
    }
    
    .alert-time {
      font-size: 11px;
      color: #6a6a7a;
    }
  }
}

.device-detail {
  .detail-tabs {
    .tab-content {
      padding: 16px 0;
    }
  }
}

.maintenance-item {
  .maintenance-title {
    font-size: 14px;
    font-weight: 600;
    color: #fff;
    margin-bottom: 4px;
  }
  
  .maintenance-desc {
    font-size: 13px;
    color: #c0c4cc;
    margin-bottom: 4px;
  }
  
  .maintenance-operator {
    font-size: 12px;
    color: #909399;
  }
}

.device-trend-chart {
  height: 300px;
  width: 100%;
}

:deep(.detail-dialog) {
  .el-dialog__body {
    max-height: 600px;
    overflow: auto;
  }
}

@media (max-width: 1600px) {
  .device-body {
    grid-template-columns: 300px 1fr 280px;
  }
}

@media (max-width: 1200px) {
  .device-body {
    grid-template-columns: 1fr;
    grid-template-rows: auto auto auto;
  }
  
  .left-panel, .right-panel {
    grid-row: 1;
  }
  
  .center-panel {
    grid-row: 2;
  }
}
</style>
