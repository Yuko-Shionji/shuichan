<!-- src/views/marine-supervision/FacilityManagement.vue -->
<template>
  <div class="page-container">
    <!-- 页面标题 -->
    <div class="page-header">
      <div class="header-content">
        <h1 class="page-title">养殖设施管理</h1>
        <p class="page-subtitle">智能化监控养殖设施状态，预防故障发生，优化设施使用效率</p>
      </div>
      <div class="header-actions">
        <el-button type="primary" :icon="Plus" @click="addFacility">新增设施</el-button>
        <el-button type="success" :icon="Download" @click="exportData">导出数据</el-button>
        <el-button type="warning" :icon="Setting" @click="showSettings">系统设置</el-button>
        <el-button type="info" :icon="Refresh" @click="refreshData">刷新</el-button>
      </div>
    </div>

    <!-- 设施统计概览 -->
    <div class="stats-grid">
      <div class="stat-item facility-stat">
        <div class="stat-icon">🏭</div>
        <div class="stat-value">186</div>
        <div class="stat-label">设施总数</div>
        <div class="stat-trend positive">+12</div>
      </div>
      <div class="stat-item facility-stat">
        <div class="stat-icon">✅</div>
        <div class="stat-value">92%</div>
        <div class="stat-label">正常运行率</div>
        <div class="stat-trend positive">+1.5%</div>
      </div>
      <div class="stat-item facility-stat">
        <div class="stat-icon">⚠️</div>
        <div class="stat-value">8</div>
        <div class="stat-label">故障设施</div>
        <div class="stat-trend negative">+2</div>
      </div>
      <div class="stat-item facility-stat">
        <div class="stat-icon">🔧</div>
        <div class="stat-value">15</div>
        <div class="stat-label">待检修设施</div>
        <div class="stat-trend neutral">+3</div>
      </div>
    </div>

    <!-- 主要内容区域 -->
    <div class="content-grid facility-grid">
      <!-- 左侧：设施列表 -->
      <div class="left-column">
        <div class="tech-card">
          <div class="card-header">
            <h3>养殖设施列表</h3>
            <div class="card-actions">
              <el-input v-model="searchQuery" placeholder="搜索设施..." size="small" style="width: 180px;" clearable>
                <template #prefix>
                  <el-icon><Search /></el-icon>
                </template>
              </el-input>
              <el-select v-model="filterStatus" size="small" style="width: 120px;">
                <el-option label="全部状态" value="all" />
                <el-option label="正常运行" value="normal" />
                <el-option label="故障中" value="fault" />
                <el-option label="检修中" value="maintenance" />
              </el-select>
            </div>
          </div>
          <div class="card-body">
            <div class="facility-table">
              <el-table :data="filteredFacilities" class="data-table" style="width: 100%" stripe>
                <el-table-column type="selection" width="55" />
                <el-table-column prop="code" label="设施编号" width="120">
                  <template #default="scope">
                    <div class="facility-code">
                      <div class="code-text">{{ scope.row.code }}</div>
                      <div class="code-type">{{ scope.row.type }}</div>
                    </div>
                  </template>
                </el-table-column>
                <el-table-column prop="name" label="设施名称" width="150" />
                <el-table-column prop="location" label="所在位置" width="150">
                  <template #default="scope">
                    <div class="location-display">
                      <el-icon><Location /></el-icon>
                      <span>{{ scope.row.location }}</span>
                    </div>
                  </template>
                </el-table-column>
                <el-table-column prop="status" label="运行状态" width="120">
                  <template #default="scope">
                    <el-tag :type="getStatusTag(scope.row.status)" size="small">
                      {{ scope.row.status }}
                    </el-tag>
                  </template>
                </el-table-column>
                <el-table-column prop="lastCheck" label="上次巡检" width="140" />
                <el-table-column prop="nextCheck" label="下次巡检" width="140" />
                <el-table-column label="操作" width="180" fixed="right">
                  <template #default="scope">
                    <el-button size="small" @click="viewDetail(scope.row)">详情</el-button>
                    <el-button size="small" type="warning" @click="startMaintenance(scope.row)">检修</el-button>
                    <el-button size="small" type="danger" @click="reportFault(scope.row)">报修</el-button>
                  </template>
                </el-table-column>
              </el-table>
            </div>

            <div class="table-actions">
              <el-button type="primary" :icon="VideoPlay" @click="batchCheck">批量巡检</el-button>
              <el-button type="success" :icon="Check" @click="batchRepair">批量修复</el-button>
              <el-button type="warning" :icon="Clock" @click="batchMaintenance">批量保养</el-button>
              <el-button type="danger" :icon="Delete" @click="batchDelete">批量删除</el-button>
            </div>
          </div>
        </div>

        <!-- 巡检计划 -->
        <div class="tech-card">
          <div class="card-header">
            <h3>巡检计划</h3>
            <div class="card-actions">
              <el-button type="primary" size="small" :icon="Plus" @click="addInspectionPlan">新增计划</el-button>
            </div>
          </div>
          <div class="card-body">
            <div class="inspection-plan">
              <div v-for="plan in inspectionPlans" :key="plan.id" class="plan-item">
                <div class="plan-header">
                  <div class="plan-title">{{ plan.title }}</div>
                  <div class="plan-status" :class="plan.status">{{ plan.status }}</div>
                </div>
                <div class="plan-content">
                  <div class="plan-details">
                    <div class="detail-item">
                      <span class="detail-label">执行时间:</span>
                      <span class="detail-value">{{ plan.time }}</span>
                    </div>
                    <div class="detail-item">
                      <span class="detail-label">负责人:</span>
                      <span class="detail-value">{{ plan.leader }}</span>
                    </div>
                    <div class="detail-item">
                      <span class="detail-label">设施数量:</span>
                      <span class="detail-value">{{ plan.facilityCount }} 个</span>
                    </div>
                  </div>
                  <div class="plan-progress">
                    <el-progress :percentage="plan.progress" :status="plan.status === '已完成' ? 'success' : 'primary'" />
                  </div>
                </div>
                <div class="plan-actions">
                  <el-button size="small" @click="viewPlan(plan)">查看</el-button>
                  <el-button size="small" type="primary" @click="executePlan(plan)">执行</el-button>
                </div>
              </div>
            </div>
          </div>
        </div>
      </div>

      <!-- 右侧：设施分布和详情 -->
      <div class="right-column">
        <!-- 设施分布图 -->
        <div class="tech-card">
          <div class="card-header">
            <h3>设施分布图</h3>
            <div class="card-actions">
              <el-select v-model="mapLayer" size="small" style="width: 140px;">
                <el-option label="设施状态" value="status" />
                <el-option label="设施类型" value="type" />
                <el-option label="投喂设施" value="feeding" />
                <el-option label="监控设施" value="monitor" />
              </el-select>
            </div>
          </div>
          <div class="card-body">
            <div class="facility-map-container">
              <div class="map-header">
                <div class="map-title">宁德市养殖设施分布</div>
                <div class="map-time">实时更新: {{ currentTime }}</div>
              </div>

              <!-- 模拟地图 -->
              <div class="mock-map">
                <div v-for="facility in mapFacilities" :key="facility.id"
                     class="map-facility"
                     :style="{ left: facility.x + '%', top: facility.y + '%' }"
                     :class="facility.status"
                     @click="handleFacilityClick(facility)">
                  <div class="facility-marker"></div>
                  <div class="facility-tooltip">
                    <div class="tooltip-name">{{ facility.name }}</div>
                    <div class="tooltip-status">{{ facility.status }}</div>
                    <div class="tooltip-type">{{ facility.type }}</div>
                  </div>
                </div>
              </div>

              <div class="map-legend">
                <div class="legend-title">图例说明</div>
                <div class="legend-items">
                  <div class="legend-item">
                    <span class="legend-dot normal"></span>
                    <span class="legend-text">正常运行</span>
                  </div>
                  <div class="legend-item">
                    <span class="legend-dot fault"></span>
                    <span class="legend-text">故障中</span>
                  </div>
                  <div class="legend-item">
                    <span class="legend-dot maintenance"></span>
                    <span class="legend-text">检修中</span>
                  </div>
                  <div class="legend-item">
                    <span class="legend-dot offline"></span>
                    <span class="legend-text">离线</span>
                  </div>
                </div>
              </div>
            </div>
          </div>
        </div>

        <!-- 设施状态概览 -->
        <div class="tech-card">
          <div class="card-header">
            <h3>设施状态概览</h3>
            <div class="card-actions">
              <el-button type="text" :icon="Refresh" @click="refreshStatus">刷新</el-button>
            </div>
          </div>
          <div class="card-body">
            <div class="status-overview">
              <div class="status-chart">
                <div class="chart-title">设施状态分布</div>
                <div class="chart-pie">
                  <div class="pie-segment normal" :style="{ transform: 'rotate(' + (0) + 'deg)' }">
                    <div class="segment-label">正常 92%</div>
                  </div>
                  <div class="pie-segment fault" :style="{ transform: 'rotate(' + (92 * 3.6) + 'deg)' }">
                    <div class="segment-label">故障 4%</div>
                  </div>
                  <div class="pie-segment maintenance" :style="{ transform: 'rotate(' + (96 * 3.6) + 'deg)' }">
                    <div class="segment-label">检修 3%</div>
                  </div>
                  <div class="pie-segment offline" :style="{ transform: 'rotate(' + (99 * 3.6) + 'deg)' }">
                    <div class="segment-label">离线 1%</div>
                  </div>
                  <div class="pie-center">
                    <div class="center-text">总计</div>
                    <div class="center-value">186</div>
                  </div>
                </div>
              </div>

              <div class="status-stats">
                <div class="stat-item">
                  <div class="stat-title">平均故障间隔</div>
                  <div class="stat-value success">285天</div>
                </div>
                <div class="stat-item">
                  <div class="stat-title">平均维修时间</div>
                  <div class="stat-value">2.5天</div>
                </div>
                <div class="stat-item">
                  <div class="stat-title">备件库存充足率</div>
                  <div class="stat-value warning">87%</div>
                </div>
                <div class="stat-item">
                  <div class="stat-title">设施使用率</div>
                  <div class="stat-value success">94.2%</div>
                </div>
              </div>
            </div>
          </div>
        </div>

        <!-- 故障预警 -->
        <div class="tech-card">
          <div class="card-header">
            <h3>故障预警</h3>
            <div class="card-actions">
              <el-button type="danger" size="small" :icon="Warning" @click="showAllAlerts">查看全部</el-button>
            </div>
          </div>
          <div class="card-body">
            <div class="alert-list">
              <div v-for="alert in recentAlerts" :key="alert.id" class="alert-item" :class="alert.level">
                <div class="alert-icon">
                  <el-icon v-if="alert.level === 'high'"><WarningFilled /></el-icon>
                  <el-icon v-else-if="alert.level === 'medium'"><Warning /></el-icon>
                  <el-icon v-else><InfoFilled /></el-icon>
                </div>
                <div class="alert-content">
                  <div class="alert-title">{{ alert.title }}</div>
                  <div class="alert-desc">{{ alert.description }}</div>
                  <div class="alert-time">{{ alert.time }}</div>
                </div>
                <div class="alert-actions">
                  <el-button size="small" @click="handleAlert(alert)">处理</el-button>
                </div>
              </div>
            </div>
          </div>
        </div>
      </div>
    </div>

    <!-- 控制面板 -->
    <div class="control-panel">
      <div class="panel-title">设施管理设置</div>
      <div class="panel-controls">
        <div class="control-group">
          <div class="control-label">故障预警阈值</div>
          <el-slider v-model="faultThreshold" :min="0" :max="100" :step="5" show-input />
        </div>
        <div class="control-group">
          <div class="control-label">巡检频率</div>
          <el-select v-model="inspectionFrequency" size="small" style="width: 140px;">
            <el-option label="每天" value="daily" />
            <el-option label="每周" value="weekly" />
            <el-option label="每半月" value="biweekly" />
            <el-option label="每月" value="monthly" />
          </el-select>
        </div>
        <div class="control-group">
          <div class="control-label">自动故障诊断</div>
          <el-switch v-model="autoDiagnosis" active-text="开启" inactive-text="关闭" />
        </div>
        <div class="control-group">
          <div class="control-label">数据同步频率</div>
          <el-select v-model="syncFrequency" size="small" style="width: 140px;">
            <el-option label="实时" value="realtime" />
            <el-option label="每小时" value="hourly" />
            <el-option label="每半天" value="halfday" />
            <el-option label="每天" value="daily" />
          </el-select>
        </div>
        <el-button type="primary" :icon="Setting" @click="saveSettings">保存设置</el-button>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted, onUnmounted } from 'vue'
import {
  Plus, Download, Setting, Refresh, Search, Location,
  VideoPlay, Check, Clock, Delete, Warning, WarningFilled, InfoFilled
} from '@element-plus/icons-vue'
import { ElMessage, ElMessageBox } from 'element-plus'

// 数据
const searchQuery = ref('')
const filterStatus = ref('all')
const mapLayer = ref('status')
const faultThreshold = ref(80)
const inspectionFrequency = ref('weekly')
const autoDiagnosis = ref(true)
const syncFrequency = ref('hourly')
const currentTime = ref('')

// 设施数据
const facilities = reactive([
  { id: 1, code: 'FAC-001', name: '自动投喂机A', type: '投喂设备', location: '霞浦三号网箱', status: '正常运行', lastCheck: '2024-01-15', nextCheck: '2024-02-15' },
  { id: 2, code: 'FAC-002', name: '水质监测站B', type: '监测设备', location: '蕉城五号池塘', status: '故障中', lastCheck: '2024-01-10', nextCheck: '2024-01-25' },
  { id: 3, code: 'FAC-003', name: '增氧机C', type: '供氧设备', location: '福鼎一号海域', status: '检修中', lastCheck: '2024-01-12', nextCheck: '2024-01-20' },
  { id: 4, code: 'FAC-004', name: '视频监控D', type: '监控设备', location: '霞浦九号池塘', status: '正常运行', lastCheck: '2024-01-14', nextCheck: '2024-02-14' },
  { id: 5, code: 'FAC-005', name: '自动投喂机E', type: '投喂设备', location: '蕉城七号网箱', status: '离线', lastCheck: '2024-01-08', nextCheck: '2024-01-28' },
  { id: 6, code: 'FAC-006', name: '水质监测站F', type: '监测设备', location: '福安三号海域', status: '正常运行', lastCheck: '2024-01-13', nextCheck: '2024-02-13' },
  { id: 7, code: 'FAC-007', name: '增氧机G', type: '供氧设备', location: '霞浦东区', status: '正常运行', lastCheck: '2024-01-11', nextCheck: '2024-02-11' },
  { id: 8, code: 'FAC-008', name: '自动投喂机H', type: '投喂设备', location: '蕉城北区', status: '故障中', lastCheck: '2024-01-09', nextCheck: '2024-01-24' }
])

// 巡检计划
const inspectionPlans = reactive([
  { id: 1, title: '季度全面巡检', time: '2024-01-20 09:00', leader: '张三', facilityCount: 45, progress: 85, status: '进行中' },
  { id: 2, title: '月度专项检查', time: '2024-01-25 14:00', leader: '李四', facilityCount: 28, progress: 30, status: '待开始' },
  { id: 3, title: '周度常规巡检', time: '2024-01-17 08:30', leader: '王五', facilityCount: 15, progress: 100, status: '已完成' },
  { id: 4, title: '设备保养计划', time: '2024-01-22 10:00', leader: '赵六', facilityCount: 32, progress: 60, status: '进行中' }
])

// 地图设施
const mapFacilities = reactive([
  { id: 1, name: '自动投喂机A', type: '投喂设备', status: 'normal', x: 25, y: 30 },
  { id: 2, name: '水质监测站B', type: '监测设备', status: 'fault', x: 50, y: 45 },
  { id: 3, name: '增氧机C', type: '供氧设备', status: 'maintenance', x: 70, y: 35 },
  { id: 4, name: '视频监控D', type: '监控设备', status: 'normal', x: 40, y: 60 },
  { id: 5, name: '自动投喂机E', type: '投喂设备', status: 'offline', x: 20, y: 50 },
  { id: 6, name: '水质监测站F', type: '监测设备', status: 'normal', x: 60, y: 65 },
  { id: 7, name: '增氧机G', type: '供氧设备', status: 'normal', x: 80, y: 40 },
  { id: 8, name: '自动投喂机H', type: '投喂设备', status: 'fault', x: 35, y: 70 }
])

// 故障预警
const recentAlerts = reactive([
  { id: 1, title: '水质监测站B传感器异常', description: 'PH传感器读数异常，超出正常范围', time: '10分钟前', level: 'high' },
  { id: 2, title: '自动投喂机H供料故障', description: '供料系统堵塞，需人工检查', time: '1小时前', level: 'medium' },
  { id: 3, title: '增氧机C运行效率下降', description: '运行效率低于正常值80%', time: '3小时前', level: 'low' },
  { id: 4, title: '视频监控D连接不稳定', description: '网络连接频繁中断', time: '5小时前', level: 'medium' }
])

// 计算属性
const filteredFacilities = computed(() => {
  let result = facilities
  if (searchQuery.value) {
    result = result.filter(item =>
        item.name.toLowerCase().includes(searchQuery.value.toLowerCase()) ||
        item.code.toLowerCase().includes(searchQuery.value.toLowerCase()) ||
        item.location.toLowerCase().includes(searchQuery.value.toLowerCase())
    )
  }
  if (filterStatus.value !== 'all') {
    result = result.filter(item => {
      const statusMap = {
        'normal': '正常运行',
        'fault': '故障中',
        'maintenance': '检修中'
      }
      return item.status === statusMap[filterStatus.value]
    })
  }
  return result
})

// 方法
const getStatusTag = (status) => {
  const statusMap = {
    '正常运行': 'success',
    '故障中': 'danger',
    '检修中': 'warning',
    '离线': 'info'
  }
  return statusMap[status] || 'default'
}

const addFacility = () => {
  ElMessageBox.prompt('请输入新设施名称', '新增养殖设施', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
  }).then(({ value }) => {
    if (value) {
      ElMessage.success(`设施"${value}"已添加`)
    }
  })
}

const exportData = () => {
  ElMessage.success('设施数据导出成功')
}

const showSettings = () => {
  ElMessage.info('系统设置功能开发中...')
}

const refreshData = () => {
  ElMessage.success('设施数据已刷新')
  updateTime()
}

const viewDetail = (facility) => {
  ElMessage.info(`查看设施详情: ${facility.name}`)
}

const startMaintenance = (facility) => {
  ElMessage.success(`开始检修设施: ${facility.name}`)
}

const reportFault = (facility) => {
  ElMessageBox.confirm(`确定报修设施"${facility.name}"吗？`, '确认报修', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning',
  }).then(() => {
    ElMessage.success(`已提交${facility.name}的报修申请`)
  })
}

const batchCheck = () => {
  ElMessage.success('批量巡检开始')
}

const batchRepair = () => {
  ElMessage.success('批量修复开始')
}

const batchMaintenance = () => {
  ElMessage.info('批量保养功能开发中...')
}

const batchDelete = () => {
  ElMessageBox.confirm('确定删除选中的设施吗？', '批量删除', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning',
  }).then(() => {
    ElMessage.success('选中设施已删除')
  })
}

const addInspectionPlan = () => {
  ElMessage.info('新增巡检计划功能开发中...')
}

const viewPlan = (plan) => {
  ElMessage.info(`查看巡检计划: ${plan.title}`)
}

const executePlan = (plan) => {
  ElMessage.success(`开始执行计划: ${plan.title}`)
}

const handleFacilityClick = (facility) => {
  ElMessage.info(`点击了 ${facility.name}，状态: ${facility.status}`)
}

const refreshStatus = () => {
  ElMessage.success('状态数据已刷新')
}

const showAllAlerts = () => {
  ElMessage.info('查看全部预警')
}

const handleAlert = (alert) => {
  ElMessage.success(`处理预警: ${alert.title}`)
}

const saveSettings = () => {
  ElMessage.success('设施管理设置已保存')
}

const updateTime = () => {
  const now = new Date()
  currentTime.value = now.toLocaleString('zh-CN', {
    month: '2-digit',
    day: '2-digit',
    hour: '2-digit',
    minute: '2-digit'
  })
}

// 定时更新
let timer
onMounted(() => {
  updateTime()
  timer = setInterval(updateTime, 60000) // 每分钟更新一次
})

onUnmounted(() => {
  if (timer) clearInterval(timer)
})
</script>

<style scoped>
@import '@/styles/page-styles.scss';

/* 设施统计卡片 */
.facility-stat {
  background: linear-gradient(135deg, rgba(100, 150, 200, 0.25), rgba(50, 100, 150, 0.35));
}

/* 布局调整 */
.facility-grid {
  display: grid;
  grid-template-columns: 2fr 1fr;
  gap: 20px;
  margin-bottom: 20px;
}

/* 设施表格样式 */
.facility-code {
  line-height: 1.4;
}

.code-text {
  color: #e0f7ff;
  font-weight: 500;
}

.code-type {
  color: rgba(160, 208, 255, 0.6);
  font-size: 11px;
}

.location-display {
  display: flex;
  align-items: center;
  gap: 8px;
  color: #a0d0ff;
}

.table-actions {
  display: flex;
  gap: 10px;
  margin-top: 20px;
  flex-wrap: wrap;
}

/* 巡检计划样式 */
.inspection-plan {
  display: flex;
  flex-direction: column;
  gap: 15px;
}

.plan-item {
  background: rgba(0, 30, 60, 0.4);
  border: 1px solid rgba(0, 150, 255, 0.2);
  border-radius: 8px;
  padding: 15px;
  transition: all 0.3s;
}

.plan-item:hover {
  transform: translateY(-2px);
  border-color: rgba(0, 200, 255, 0.4);
}

.plan-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 10px;
}

.plan-title {
  color: #e0f7ff;
  font-size: 14px;
  font-weight: 600;
}

.plan-status {
  font-size: 11px;
  padding: 2px 8px;
  border-radius: 3px;
  font-weight: 600;
}

.plan-status.进行中 {
  background: rgba(255, 170, 0, 0.2);
  color: #ffaa00;
}

.plan-status.待开始 {
  background: rgba(160, 208, 255, 0.2);
  color: #a0d0ff;
}

.plan-status.已完成 {
  background: rgba(0, 255, 136, 0.2);
  color: #00ff88;
}

.plan-content {
  margin-bottom: 10px;
}

.plan-details {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(120px, 1fr));
  gap: 10px;
  margin-bottom: 10px;
}

.detail-item {
  display: flex;
  flex-direction: column;
}

.detail-label {
  color: rgba(160, 208, 255, 0.6);
  font-size: 11px;
  margin-bottom: 2px;
}

.detail-value {
  color: #a0d0ff;
  font-size: 12px;
  font-weight: 600;
}

.plan-progress {
  margin-top: 10px;
}

.plan-actions {
  display: flex;
  gap: 10px;
  justify-content: flex-end;
}

/* 设施分布地图 */
.facility-map-container {
  background: linear-gradient(135deg, #0a1e3a, #0c2444);
  border-radius: 12px;
  padding: 20px;
  position: relative;
  overflow: hidden;
  min-height: 300px;
}

.map-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
}

.map-title {
  color: #00ffff;
  font-size: 16px;
  font-weight: 600;
}

.map-time {
  color: rgba(160, 208, 255, 0.7);
  font-size: 12px;
  background: rgba(0, 40, 80, 0.5);
  padding: 4px 8px;
  border-radius: 4px;
}

.mock-map {
  position: relative;
  width: 100%;
  height: 200px;
  background: rgba(0, 30, 60, 0.5);
  border-radius: 8px;
  overflow: hidden;
  margin-bottom: 20px;
}

.map-facility {
  position: absolute;
  width: 24px;
  height: 24px;
  transform: translate(-50%, -50%);
  cursor: pointer;
  transition: all 0.3s;
}

.map-facility:hover {
  transform: translate(-50%, -50%) scale(1.5);
  z-index: 10;
}

.map-facility.normal .facility-marker {
  background: #00ff88;
  box-shadow: 0 0 10px #00ff88;
}

.map-facility.fault .facility-marker {
  background: #ff4d4f;
  box-shadow: 0 0 10px #ff4d4f;
}

.map-facility.maintenance .facility-marker {
  background: #ffaa00;
  box-shadow: 0 0 10px #ffaa00;
}

.map-facility.offline .facility-marker {
  background: #999;
  box-shadow: 0 0 10px #999;
}

.facility-marker {
  width: 12px;
  height: 12px;
  border-radius: 50%;
  position: absolute;
  top: 50%;
  left: 50%;
  transform: translate(-50%, -50%);
}

.facility-tooltip {
  position: absolute;
  bottom: 100%;
  left: 50%;
  transform: translateX(-50%);
  background: rgba(0, 30, 60, 0.95);
  color: #e0f7ff;
  padding: 8px 12px;
  border-radius: 6px;
  font-size: 12px;
  white-space: nowrap;
  opacity: 0;
  transition: opacity 0.3s;
  pointer-events: none;
  border: 1px solid rgba(0, 150, 255, 0.3);
  z-index: 100;
  text-align: center;
}

.map-facility:hover .facility-tooltip {
  opacity: 1;
}

.tooltip-name {
  font-weight: 600;
  color: #00ffff;
  margin-bottom: 2px;
}

.tooltip-status {
  font-size: 11px;
  padding: 2px 6px;
  border-radius: 3px;
  display: inline-block;
  margin-bottom: 2px;
}

.map-facility.normal .tooltip-status {
  background: rgba(0, 255, 136, 0.2);
  color: #00ff88;
}

.map-facility.fault .tooltip-status {
  background: rgba(255, 77, 79, 0.2);
  color: #ff4d4f;
}

.map-facility.maintenance .tooltip-status {
  background: rgba(255, 170, 0, 0.2);
  color: #ffaa00;
}

.map-facility.offline .tooltip-status {
  background: rgba(153, 153, 153, 0.2);
  color: #999;
}

.tooltip-type {
  color: rgba(160, 208, 255, 0.8);
  font-size: 10px;
}

/* 图例样式 */
.map-legend {
  padding: 15px;
  background: rgba(0, 40, 80, 0.4);
  border-radius: 8px;
}

.legend-title {
  color: #a0d0ff;
  font-size: 14px;
  font-weight: 600;
  margin-bottom: 10px;
}

.legend-items {
  display: flex;
  flex-wrap: wrap;
  gap: 15px;
}

.legend-item {
  display: flex;
  align-items: center;
  gap: 8px;
}

.legend-dot {
  width: 12px;
  height: 12px;
  border-radius: 50%;
}

.legend-dot.normal {
  background: #00ff88;
  box-shadow: 0 0 8px rgba(0, 255, 136, 0.4);
}

.legend-dot.fault {
  background: #ff4d4f;
  box-shadow: 0 0 8px rgba(255, 77, 79, 0.4);
}

.legend-dot.maintenance {
  background: #ffaa00;
  box-shadow: 0 0 8px rgba(255, 170, 0, 0.4);
}

.legend-dot.offline {
  background: #999;
  box-shadow: 0 0 8px rgba(153, 153, 153, 0.4);
}

.legend-text {
  color: rgba(160, 208, 255, 0.8);
  font-size: 12px;
}

/* 设施状态概览 */
.status-overview {
  display: flex;
  flex-direction: column;
  gap: 20px;
}

.status-chart {
  text-align: center;
}

.chart-title {
  color: #e0f7ff;
  font-size: 14px;
  font-weight: 600;
  margin-bottom: 20px;
}

.chart-pie {
  position: relative;
  width: 160px;
  height: 160px;
  margin: 0 auto;
  border-radius: 50%;
  background: conic-gradient(
      #00ff88 0% 92%,
      #ff4d4f 92% 96%,
      #ffaa00 96% 99%,
      #999 99% 100%
  );
}

.pie-center {
  position: absolute;
  top: 50%;
  left: 50%;
  transform: translate(-50%, -50%);
  width: 80px;
  height: 80px;
  background: rgba(0, 30, 60, 0.8);
  border-radius: 50%;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
}

.center-text {
  color: rgba(160, 208, 255, 0.8);
  font-size: 12px;
  margin-bottom: 4px;
}

.center-value {
  color: #00ffff;
  font-size: 20px;
  font-weight: 700;
}

.status-stats {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 15px;
}

.status-stats .stat-item {
  background: rgba(0, 40, 80, 0.4);
  border: 1px solid rgba(0, 150, 255, 0.2);
  border-radius: 8px;
  padding: 12px;
  text-align: center;
}

.stat-title {
  color: rgba(160, 208, 255, 0.8);
  font-size: 11px;
  margin-bottom: 6px;
}

.status-stats .stat-value {
  color: #00ffff;
  font-size: 16px;
  font-weight: 700;
}

.status-stats .stat-value.success {
  color: #00ff88;
}

.status-stats .stat-value.warning {
  color: #ffaa00;
}

/* 故障预警 */
.alert-list {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.alert-item {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 12px;
  background: rgba(0, 30, 60, 0.4);
  border-radius: 8px;
  border-left: 3px solid transparent;
  transition: all 0.3s;
}

.alert-item:hover {
  background: rgba(0, 168, 232, 0.1);
}

.alert-item.high {
  border-left-color: #ff4d4f;
}

.alert-item.medium {
  border-left-color: #ffaa00;
}

.alert-item.low {
  border-left-color: #1890ff;
}

.alert-icon {
  font-size: 18px;
  color: #ff4d4f;
}

.alert-item.medium .alert-icon {
  color: #ffaa00;
}

.alert-item.low .alert-icon {
  color: #1890ff;
}

.alert-content {
  flex: 1;
}

.alert-title {
  color: #e0f7ff;
  font-size: 13px;
  font-weight: 600;
  margin-bottom: 4px;
}

.alert-desc {
  color: rgba(160, 208, 255, 0.7);
  font-size: 11px;
  margin-bottom: 4px;
  line-height: 1.4;
}

.alert-time {
  color: rgba(160, 208, 255, 0.5);
  font-size: 10px;
}

.alert-actions {
  flex-shrink: 0;
}

/* 控制面板 */
.control-panel {
  background: rgba(0, 40, 80, 0.4);
  border: 1px solid rgba(0, 150, 255, 0.2);
  border-radius: 12px;
  padding: 20px;
  margin-top: 20px;
}

.panel-title {
  color: #00ffff;
  font-size: 16px;
  font-weight: 600;
  margin-bottom: 20px;
}

.panel-controls {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(200px, 1fr));
  gap: 20px;
  align-items: center;
}

.control-group {
  display: flex;
  flex-direction: column;
  gap: 10px;
}

.control-label {
  color: #a0d0ff;
  font-size: 14px;
  font-weight: 500;
}

/* 响应式调整 */
@media (max-width: 1200px) {
  .facility-grid {
    grid-template-columns: 1fr;
  }

  .status-stats {
    grid-template-columns: repeat(4, 1fr);
  }

  .panel-controls {
    grid-template-columns: repeat(2, 1fr);
  }
}

@media (max-width: 768px) {
  .table-actions {
    flex-direction: column;
  }

  .status-stats {
    grid-template-columns: repeat(2, 1fr);
  }

  .panel-controls {
    grid-template-columns: 1fr;
  }

  .legend-items {
    flex-direction: column;
    gap: 10px;
  }
}
</style>