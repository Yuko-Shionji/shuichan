<!-- src/views/eco-protection/WastewaterTreatment.vue -->
<template>
  <div class="page-container">
    <!-- 页面标题 -->
    <div class="page-header">
      <div class="header-content">
        <h1 class="page-title">尾水智能处理</h1>
        <p class="page-subtitle">实时监测尾水水质，智能控制处理设备，确保达标排放</p>
      </div>
      <div class="header-actions">
        <el-button type="primary" :icon="Plus" @click="addTreatment">添加处理</el-button>
        <el-button type="success" :icon="Download" @click="exportData">导出数据</el-button>
        <el-button type="warning" :icon="Setting" @click="showSettings">设置</el-button>
        <el-button type="info" :icon="Refresh" @click="refreshData">刷新</el-button>
      </div>
    </div>

    <!-- 示范点信息 -->
    <div class="demo-site-info">
      <el-tag type="primary" effect="dark">恒兴示范点</el-tag>
      <el-tag type="success" effect="dark">太二示范点</el-tag>
    </div>

    <!-- 尾水处理概览 -->
    <div class="stats-grid">
      <div class="stat-item wastewater-stat">
        <div class="stat-icon">💧</div>
        <div class="stat-value">{{ totalTreatedWater }}</div>
        <div class="stat-label">总处理水量</div>
        <div class="stat-trend positive">+12.5%</div>
      </div>
      <div class="stat-item wastewater-stat">
        <div class="stat-icon">📊</div>
        <div class="stat-value">{{ treatmentEfficiency }}</div>
        <div class="stat-label">处理效率</div>
        <div class="stat-trend positive">+5.2%</div>
      </div>
      <div class="stat-item wastewater-stat">
        <div class="stat-icon">✅</div>
        <div class="stat-value">{{ complianceRate }}%</div>
        <div class="stat-label">达标率</div>
        <div class="stat-trend positive">+3.5%</div>
      </div>
      <div class="stat-item wastewater-stat">
        <div class="stat-value">{{ energyConsumption }}</div>
        <div class="stat-label">能耗</div>
        <div class="stat-trend negative">-8.2%</div>
      </div>
    </div>

    <!-- 主要内容区域 -->
    <div class="content-grid wastewater-grid">
      <!-- 左侧：尾水处理管理 -->
      <div class="left-column">
        <div class="tech-card">
          <div class="card-header">
            <h3>尾水处理管理</h3>
            <div class="card-actions">
              <el-input v-model="treatmentSearch" placeholder="搜索处理..." size="small" style="width: 180px;" clearable>
                <template #prefix>
                  <el-icon><Search /></el-icon>
                </template>
              </el-input>
              <el-select v-model="treatmentType" size="small" style="width: 120px;">
                <el-option label="全部类型" value="all" />
                <el-option label="物理处理" value="physical" />
                <el-option label="化学处理" value="chemical" />
                <el-option label="生物处理" value="biological" />
              </el-select>
            </div>
          </div>
          <div class="card-body">
            <div class="treatment-table">
              <el-table :data="filteredTreatments" class="data-table" style="width: 100%" stripe>
                <el-table-column type="selection" width="55" />
                <el-table-column prop="id" label="处理ID" width="120" />
                <el-table-column prop="location" label="处理位置" width="150">
                  <template #default="scope">
                    <div class="location-info">
                      <div class="location-name">{{ scope.row.location }}</div>
                      <div class="location-type">{{ scope.row.type }}</div>
                    </div>
                  </template>
                </el-table-column>
                <el-table-column prop="treatmentType" label="处理类型" width="120" />
                <el-table-column prop="flowRate" label="处理流量" width="120" />
                <el-table-column prop="efficiency" label="处理效率" width="100">
                  <template #default="scope">
                    <el-progress :percentage="scope.row.efficiency" :color="getEfficiencyColor(scope.row.efficiency)" />
                  </template>
                </el-table-column>
                <el-table-column prop="status" label="状态" width="100">
                  <template #default="scope">
                    <el-tag :type="getStatusType(scope.row.status)">{{ scope.row.status }}</el-tag>
                  </template>
                </el-table-column>
                <el-table-column prop="lastMaintenance" label="上次维护" width="150" />
                <el-table-column label="操作" width="150" fixed="right">
                  <template #default="scope">
                    <el-button size="small" @click="viewTreatment(scope.row)">详情</el-button>
                    <el-button size="small" type="primary" @click="controlTreatment(scope.row)">控制</el-button>
                  </template>
                </el-table-column>
              </el-table>
            </div>

            <div class="table-actions">
              <el-button type="primary" :icon="Plus" @click="batchControl">批量控制</el-button>
              <el-button type="success" :icon="Download" @click="exportTreatments">导出处理</el-button>
              <el-button type="warning" :icon="Share" @click="shareTreatment">分享</el-button>
            </div>
          </div>
        </div>

        <!-- 处理历史 -->
        <div class="tech-card">
          <div class="card-header">
            <h3>处理历史</h3>
            <div class="card-actions">
              <el-button type="text" :icon="Refresh" @click="refreshTreatmentHistory">刷新</el-button>
            </div>
          </div>
          <div class="card-body">
            <div class="treatment-history">
              <div v-for="history in treatmentHistory" :key="history.id" class="history-item">
                <div class="history-header">
                  <div class="history-title">{{ history.title }}</div>
                  <div class="history-status">{{ history.status }}</div>
                </div>
                <div class="history-content">
                  <div class="history-desc">{{ history.description }}</div>
                  <div class="history-meta">
                    <span class="history-location">{{ history.location }}</span>
                    <span class="history-date">{{ history.treatmentDate }}</span>
                    <span class="history-efficiency">处理效率: {{ history.efficiency }}</span>
                  </div>
                </div>
                <div class="history-actions">
                  <el-button size="small" @click="viewHistory(history)">查看</el-button>
                  <el-button size="small" type="primary" @click="repeatTreatment(history)">重复</el-button>
                </div>
              </div>
            </div>
          </div>
        </div>
      </div>

      <!-- 右侧：水质监测与设备状态 -->
      <div class="right-column">
        <!-- 水质监测 -->
        <div class="tech-card">
          <div class="card-header">
            <h3>水质监测</h3>
            <div class="card-actions">
              <el-select v-model="monitoringPeriod" size="small" style="width: 120px;">
                <el-option label="实时" value="real-time" />
                <el-option label="24小时" value="24h" />
                <el-option label="7天" value="7d" />
              </el-select>
            </div>
          </div>
          <div class="card-body">
            <div class="water-quality-monitoring">
              <div class="monitoring-item">
                <div class="monitoring-label">进水水质</div>
                <div class="water-quality-indicators">
                  <div v-for="indicator in inflowWaterQuality" :key="indicator.name" class="indicator-item">
                    <div class="indicator-name">{{ indicator.name }}</div>
                    <div class="indicator-value">{{ indicator.value }} {{ indicator.unit }}</div>
                    <div class="indicator-status" :class="indicator.status">{{ indicator.status }}</div>
                  </div>
                </div>
              </div>
              <div class="monitoring-item">
                <div class="monitoring-label">出水水质</div>
                <div class="water-quality-indicators">
                  <div v-for="indicator in outflowWaterQuality" :key="indicator.name" class="indicator-item">
                    <div class="indicator-name">{{ indicator.name }}</div>
                    <div class="indicator-value">{{ indicator.value }} {{ indicator.unit }}</div>
                    <div class="indicator-status" :class="indicator.status">{{ indicator.status }}</div>
                  </div>
                </div>
              </div>
            </div>
          </div>
        </div>

        <!-- 设备状态 -->
        <div class="tech-card">
          <div class="card-header">
            <h3>设备状态</h3>
            <div class="card-actions">
              <el-button type="text" :icon="Refresh" @click="refreshEquipmentStatus">刷新</el-button>
            </div>
          </div>
          <div class="card-body">
            <div class="equipment-status">
              <div v-for="equipment in equipmentList" :key="equipment.id" class="equipment-item" :class="equipment.status">
                <div class="equipment-info">
                  <div class="equipment-name">{{ equipment.name }}</div>
                  <div class="equipment-type">{{ equipment.type }}</div>
                  <div class="equipment-status">{{ equipment.status }}</div>
                </div>
                <div class="equipment-actions">
                  <el-button size="small" @click="viewEquipment(equipment)">查看</el-button>
                  <el-button size="small" type="primary" @click="controlEquipment(equipment)">控制</el-button>
                </div>
              </div>
            </div>
          </div>
        </div>

        <!-- 处理建议 -->
        <div class="tech-card">
          <div class="card-header">
            <h3>处理建议</h3>
            <div class="card-actions">
              <el-button type="text" :icon="Refresh" @click="refreshSuggestions">刷新</el-button>
            </div>
          </div>
          <div class="card-body">
            <div class="suggestion-list">
              <div v-for="suggestion in treatmentSuggestions" :key="suggestion.id" class="suggestion-item" :class="suggestion.priority">
                <div class="suggestion-icon">
                  <el-icon v-if="suggestion.priority === 'high'">
                    <WarningFilled />
                  </el-icon>
                  <el-icon v-else-if="suggestion.priority === 'medium'">
                    <Warning />
                  </el-icon>
                  <el-icon v-else>
                    <InfoFilled />
                  </el-icon>
                </div>
                <div class="suggestion-content">
                  <div class="suggestion-title">{{ suggestion.title }}</div>
                  <div class="suggestion-desc">{{ suggestion.description }}</div>
                  <div class="suggestion-time">{{ suggestion.time }}</div>
                </div>
                <div class="suggestion-actions">
                  <el-button size="small" @click="viewSuggestion(suggestion)">查看</el-button>
                  <el-button size="small" type="primary" @click="applySuggestion(suggestion)">应用</el-button>
                </div>
              </div>
            </div>
          </div>
        </div>
      </div>
    </div>

    <!-- 控制面板 -->
    <div class="control-panel">
      <div class="panel-title">处理设置</div>
      <div class="panel-controls">
        <div class="control-group">
          <div class="control-label">处理模式</div>
          <el-select v-model="treatmentMode" size="small" style="width: 140px;">
            <el-option label="自动" value="auto" />
            <el-option label="手动" value="manual" />
            <el-option label="定时" value="timed" />
          </el-select>
        </div>
        <div class="control-group">
          <div class="control-label">处理流量</div>
          <el-select v-model="flowRate" size="small" style="width: 140px;">
            <el-option label="低" value="low" />
            <el-option label="中" value="medium" />
            <el-option label="高" value="high" />
          </el-select>
        </div>
        <div class="control-group">
          <div class="control-label">处理强度</div>
          <el-select v-model="treatmentIntensity" size="small" style="width: 140px;">
            <el-option label="低" value="low" />
            <el-option label="中" value="medium" />
            <el-option label="高" value="high" />
          </el-select>
        </div>
        <div class="control-group">
          <div class="control-label">自动控制</div>
          <el-switch v-model="autoControl" active-text="开启" inactive-text="关闭" />
        </div>
        <el-button type="primary" :icon="Setting" @click="saveSettings">保存设置</el-button>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted, onUnmounted } from 'vue'
import {
  Plus, Download, Setting, Refresh, Search, Share,
  Warning, WarningFilled, InfoFilled
} from '@element-plus/icons-vue'
import { ElMessage, ElMessageBox } from 'element-plus'

// 数据
const treatmentSearch = ref('')
const treatmentType = ref('all')
const monitoringPeriod = ref('real-time')
const treatmentMode = ref('auto')
const flowRate = ref('medium')
const treatmentIntensity = ref('medium')
const autoControl = ref(true)
const totalTreatedWater = ref('12500吨')
const treatmentEfficiency = ref('92.5%')
const complianceRate = ref(98.5)
const energyConsumption = ref('85.6kWh')

// 尾水处理数据
const treatments = reactive([
  { id: 'T-001', location: '恒兴惠州海域', type: '池塘养殖', treatmentType: '物理处理', flowRate: '500吨/天', efficiency: 95, status: '运行中', lastMaintenance: '2024-01-01' },
  { id: 'T-002', location: '太二河源海域', type: '网箱养殖', treatmentType: '生物处理', flowRate: '300吨/天', efficiency: 92, status: '运行中', lastMaintenance: '2024-01-02' },
  { id: 'T-003', location: '恒兴南沙海域', type: '工厂化养殖', treatmentType: '化学处理', flowRate: '800吨/天', efficiency: 98, status: '运行中', lastMaintenance: '2024-01-03' },
  { id: 'T-004', location: '恒兴惠州海域', type: '池塘养殖', treatmentType: '生物处理', flowRate: '400吨/天', efficiency: 90, status: '运行中', lastMaintenance: '2024-01-04' },
  { id: 'T-005', location: '太二河源海域', type: '网箱养殖', treatmentType: '物理处理', flowRate: '200吨/天', efficiency: 88, status: '运行中', lastMaintenance: '2024-01-05' },
  { id: 'T-006', location: '恒兴南沙海域', type: '工厂化养殖', treatmentType: '生物处理', flowRate: '600吨/天', efficiency: 96, status: '运行中', lastMaintenance: '2024-01-06' }
])

// 处理历史
const treatmentHistory = reactive([
  { id: 1, title: '恒兴惠州池塘养殖尾水处理', description: '使用物理处理方法，处理流量500吨/天，处理效率95%', location: '恒兴惠州海域', treatmentDate: '2024-01-01', efficiency: '95%', status: '已完成' },
  { id: 2, title: '太二河源网箱养殖尾水处理', description: '使用生物处理方法，处理流量300吨/天，处理效率92%', location: '太二河源海域', treatmentDate: '2024-01-02', efficiency: '92%', status: '已完成' },
  { id: 3, title: '恒兴南沙工厂化养殖尾水处理', description: '使用化学处理方法，处理流量800吨/天，处理效率98%', location: '恒兴南沙海域', treatmentDate: '2024-01-03', efficiency: '98%', status: '已完成' }
])

// 进水水质
const inflowWaterQuality = reactive([
  { name: '溶解氧', value: '2.5', unit: 'mg/L', status: '异常' },
  { name: 'pH值', value: '8.0', unit: '', status: '正常' },
  { name: '氨氮', value: '2.5', unit: 'mg/L', status: '异常' },
  { name: '亚硝酸盐', value: '0.8', unit: 'mg/L', status: '异常' }
])

// 出水水质
const outflowWaterQuality = reactive([
  { name: '溶解氧', value: '6.5', unit: 'mg/L', status: '正常' },
  { name: 'pH值', value: '7.5', unit: '', status: '正常' },
  { name: '氨氮', value: '0.5', unit: 'mg/L', status: '正常' },
  { name: '亚硝酸盐', value: '0.2', unit: 'mg/L', status: '正常' }
])

// 设备列表
const equipmentList = reactive([
  { id: 1, name: '增氧机', type: '曝气设备', status: '运行中' },
  { id: 2, name: '过滤器', type: '过滤设备', status: '运行中' },
  { id: 3, name: '消毒器', type: '消毒设备', status: '运行中' },
  { id: 4, name: '水泵', type: '输送设备', status: '运行中' }
])

// 处理建议
const treatmentSuggestions = reactive([
  { id: 1, title: '恒兴惠州池塘养殖尾水处理优化建议', description: '建议增加曝气设备，提高溶解氧含量', time: '2小时前', priority: 'medium' },
  { id: 2, title: '太二河源网箱养殖尾水处理建议', description: '建议定期清理过滤设备，提高处理效率', time: '4小时前', priority: 'medium' },
  { id: 3, title: '恒兴南沙工厂化养殖尾水处理建议', description: '建议优化消毒设备运行参数，减少能耗', time: '6小时前', priority: 'low' }
])

// 计算属性
const filteredTreatments = computed(() => {
  let result = treatments
  if (treatmentSearch.value) {
    result = result.filter(item =>
        item.location.toLowerCase().includes(treatmentSearch.value.toLowerCase()) ||
        item.treatmentType.toLowerCase().includes(treatmentSearch.value.toLowerCase())
    )
  }
  if (treatmentType.value !== 'all') {
    const typeMap = {
      'physical': '物理处理',
      'chemical': '化学处理',
      'biological': '生物处理'
    }
    result = result.filter(item => item.treatmentType === typeMap[treatmentType.value])
  }
  return result
})

// 方法
const getStatusType = (status) => {
  const statusMap = {
    '运行中': 'success',
    '待机': 'warning',
    '故障': 'danger'
  }
  return statusMap[status] || 'info'
}

const getEfficiencyColor = (efficiency) => {
  if (efficiency >= 90) return '#00ff88'
  if (efficiency >= 80) return '#ffaa00'
  return '#ff4d4f'
}

const addTreatment = () => {
  ElMessageBox.prompt('请输入处理名称', '添加处理', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
  }).then(({ value }) => {
    if (value) {
      ElMessage.success(`已添加处理: ${value}`)
    }
  })
}

const exportData = () => {
  ElMessage.success('数据导出成功')
}

const showSettings = () => {
  ElMessage.info('系统设置功能开发中...')
}

const refreshData = () => {
  ElMessage.success('数据已刷新')
}

const viewTreatment = (treatment) => {
  ElMessage.info(`查看处理详情: ${treatment.location}`)
}

const controlTreatment = (treatment) => {
  ElMessage.success(`控制处理设备: ${treatment.location}`)
}

const batchControl = () => {
  ElMessage.success('批量控制已启动')
}

const exportTreatments = () => {
  ElMessage.success('处理数据导出成功')
}

const shareTreatment = () => {
  ElMessage.success('处理数据分享成功')
}

const refreshTreatmentHistory = () => {
  ElMessage.success('处理历史已刷新')
}

const viewHistory = (history) => {
  ElMessage.info(`查看处理历史: ${history.title}`)
}

const repeatTreatment = (history) => {
  ElMessage.success(`重复处理: ${history.title}`)
}

const refreshEquipmentStatus = () => {
  ElMessage.success('设备状态已刷新')
}

const viewEquipment = (equipment) => {
  ElMessage.info(`查看设备详情: ${equipment.name}`)
}

const controlEquipment = (equipment) => {
  ElMessage.success(`控制设备: ${equipment.name}`)
}

const refreshSuggestions = () => {
  ElMessage.success('处理建议已刷新')
}

const viewSuggestion = (suggestion) => {
  ElMessage.info(`查看处理建议: ${suggestion.title}`)
}

const applySuggestion = (suggestion) => {
  ElMessage.success(`应用处理建议: ${suggestion.title}`)
}

const saveSettings = () => {
  ElMessage.success('处理设置已保存')
}
</script>

<style scoped>
@import '@/styles/page-styles.scss';

/* 示范点信息样式 */
.demo-site-info {
  display: flex;
  gap: 8px;
  margin-bottom: 16px;
}

.demo-site-info .el-tag {
  font-size: 12px;
  padding: 4px 12px;
}

/* 尾水处理概览卡片 */
.wastewater-stat {
  background: linear-gradient(135deg, rgba(0, 168, 232, 0.25), rgba(0, 100, 200, 0.35));
}

/* 布局调整 */
.wastewater-grid {
  display: grid;
  grid-template-columns: 2fr 1fr;
  gap: 20px;
  margin-bottom: 20px;
}

/* 处理表格样式 */
.location-info {
  line-height: 1.4;
}

.location-name {
  color: #e0f7ff;
  font-weight: 500;
}

.location-type {
  color: rgba(160, 208, 255, 0.6);
  font-size: 11px;
}

.table-actions {
  display: flex;
  gap: 10px;
  margin-top: 20px;
  flex-wrap: wrap;
}

/* 处理历史样式 */
.treatment-history {
  display: flex;
  flex-direction: column;
  gap: 15px;
}

.history-item {
  background: rgba(0, 30, 60, 0.4);
  border: 1px solid rgba(0, 150, 255, 0.2);
  border-radius: 8px;
  padding: 15px;
  transition: all 0.3s;
}

.history-item:hover {
  transform: translateY(-2px);
  border-color: rgba(0, 200, 255, 0.4);
}

.history-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 10px;
}

.history-title {
  color: #e0f7ff;
  font-size: 14px;
  font-weight: 600;
}

.history-status {
  color: #00ffff;
  font-size: 12px;
  font-weight: 600;
}

.history-content {
  margin-bottom: 10px;
}

.history-desc {
  color: rgba(160, 208, 255, 0.7);
  font-size: 12px;
  line-height: 1.4;
  margin-bottom: 10px;
}

.history-meta {
  display: flex;
  flex-wrap: wrap;
  gap: 10px;
  font-size: 11px;
  color: rgba(160, 208, 255, 0.5);
}

.history-actions {
  display: flex;
  gap: 10px;
  justify-content: flex-end;
}

/* 水质监测样式 */
.water-quality-monitoring {
  display: flex;
  flex-direction: column;
  gap: 20px;
}

.monitoring-item {
  margin-bottom: 15px;
}

.monitoring-label {
  color: #e0f7ff;
  font-size: 14px;
  font-weight: 600;
  margin-bottom: 10px;
}

.water-quality-indicators {
  display: flex;
  flex-direction: column;
  gap: 10px;
}

.indicator-item {
  background: rgba(0, 30, 60, 0.4);
  border: 1px solid rgba(0, 150, 255, 0.2);
  border-radius: 8px;
  padding: 12px;
  display: flex;
  justify-content: space-between;
  align-items: center;
  transition: all 0.3s;
}

.indicator-item:hover {
  background: rgba(0, 168, 232, 0.1);
}

.indicator-name {
  color: #a0d0ff;
  font-size: 12px;
}

.indicator-value {
  color: #00ffff;
  font-size: 14px;
  font-weight: 600;
}

.indicator-status {
  font-size: 11px;
  padding: 2px 8px;
  border-radius: 3px;
  font-weight: 600;
}

.indicator-status.正常 {
  background: rgba(0, 255, 136, 0.2);
  color: #00ff88;
}

.indicator-status.异常 {
  background: rgba(255, 77, 79, 0.2);
  color: #ff4d4f;
}

/* 设备状态样式 */
.equipment-status {
  display: flex;
  flex-direction: column;
  gap: 10px;
}

.equipment-item {
  background: rgba(0, 30, 60, 0.4);
  border: 1px solid rgba(0, 150, 255, 0.2);
  border-radius: 8px;
  padding: 12px;
  display: flex;
  justify-content: space-between;
  align-items: center;
  transition: all 0.3s;
}

.equipment-item:hover {
  background: rgba(0, 168, 232, 0.1);
}

.equipment-item.运行中 {
  border-left: 3px solid #00ff88;
}

.equipment-item.待机 {
  border-left: 3px solid #ffaa00;
}

.equipment-item.故障 {
  border-left: 3px solid #ff4d4f;
}

.equipment-info {
  flex: 1;
}

.equipment-name {
  color: #e0f7ff;
  font-size: 13px;
  font-weight: 600;
  margin-bottom: 3px;
}

.equipment-type {
  color: rgba(160, 208, 255, 0.6);
  font-size: 11px;
  margin-bottom: 3px;
}

.equipment-status {
  color: #00ffff;
  font-size: 12px;
  font-weight: 600;
}

.equipment-actions {
  flex-shrink: 0;
}

/* 处理建议样式 */
.suggestion-list {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.suggestion-item {
  display: flex;
  align-items: flex-start;
  gap: 12px;
  padding: 12px;
  background: rgba(0, 30, 60, 0.4);
  border-radius: 8px;
  border-left: 3px solid transparent;
  transition: all 0.3s;
}

.suggestion-item:hover {
  background: rgba(0, 168, 232, 0.1);
}

.suggestion-item.high {
  border-left-color: #ff4d4f;
}

.suggestion-item.medium {
  border-left-color: #ffaa00;
}

.suggestion-item.low {
  border-left-color: #1890ff;
}

.suggestion-icon {
  font-size: 18px;
  color: #ff4d4f;
  margin-top: 2px;
}

.suggestion-item.medium .suggestion-icon {
  color: #ffaa00;
}

.suggestion-item.low .suggestion-icon {
  color: #1890ff;
}

.suggestion-content {
  flex: 1;
}

.suggestion-title {
  color: #e0f7ff;
  font-size: 13px;
  font-weight: 600;
  margin-bottom: 4px;
}

.suggestion-desc {
  color: rgba(160, 208, 255, 0.7);
  font-size: 11px;
  margin-bottom: 4px;
  line-height: 1.4;
}

.suggestion-time {
  font-size: 10px;
  color: rgba(160, 208, 255, 0.5);
}

.suggestion-actions {
  flex-shrink: 0;
  margin-top: 2px;
}

/* 控制面板样式 */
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
  .wastewater-grid {
    grid-template-columns: 1fr;
  }

  .panel-controls {
    grid-template-columns: repeat(2, 1fr);
  }
}

@media (max-width: 768px) {
  .table-actions {
    flex-direction: column;
  }

  .panel-controls {
    grid-template-columns: 1fr;
  }
}
</style>