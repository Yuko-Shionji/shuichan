<template>
  <div class="page-container violation-detection-page">
    <div class="page-header">
      <div class="header-content">
        <h1 class="page-title">违规检测中心</h1>
        <p class="page-subtitle">AI智能识别 · 实时预警 · 自动处置</p>
      </div>
      <div class="header-actions">
        <el-button type="primary" :icon="Refresh" @click="refreshData" :loading="loading">刷新</el-button>
        <el-button type="success" :icon="Download" @click="exportData">导出报告</el-button>
      </div>
    </div>

    <div class="stats-grid">
      <div class="stat-item">
        <div class="stat-icon">🚨</div>
        <div class="stat-value">{{ todayViolations }}</div>
        <div class="stat-label">今日违规</div>
      </div>
      <div class="stat-item">
        <div class="stat-icon">✅</div>
        <div class="stat-value">{{ handledRate }}%</div>
        <div class="stat-label">处理率</div>
      </div>
      <div class="stat-item">
        <div class="stat-icon">🎯</div>
        <div class="stat-value">{{ accuracy }}%</div>
        <div class="stat-label">识别准确率</div>
      </div>
      <div class="stat-item">
        <div class="stat-icon">📹</div>
        <div class="stat-value">{{ cameraCount }}</div>
        <div class="stat-label">监控点位</div>
      </div>
    </div>

    <div class="main-content">
      <div class="tech-card">
        <div class="card-header">
          <h3>违规记录列表</h3>
          <div class="card-actions">
            <el-select v-model="filterType" size="small" placeholder="违规类型" style="width: 120px;">
              <el-option label="全部类型" value="" />
              <el-option label="非法捕捞" value="fishing" />
              <el-option label="水质污染" value="pollution" />
              <el-option label="区域入侵" value="intrusion" />
            </el-select>
          </div>
        </div>
        <div class="card-body">
          <el-table :data="filteredViolations" style="width: 100%">
            <el-table-column prop="id" label="ID" width="80" />
            <el-table-column prop="type" label="违规类型" width="120">
              <template #default="{ row }">
                <el-tag :type="getTypeTag(row.type)">{{ getTypeName(row.type) }}</el-tag>
              </template>
            </el-table-column>
            <el-table-column prop="location" label="位置" width="150" />
            <el-table-column prop="time" label="时间" width="180" />
            <el-table-column prop="confidence" label="置信度" width="100">
              <template #default="{ row }">
                <span :class="{ 'high-confidence': row.confidence > 0.8 }">{{ (row.confidence * 100).toFixed(0) }}%</span>
              </template>
            </el-table-column>
            <el-table-column prop="status" label="状态" width="100">
              <template #default="{ row }">
                <el-tag :type="row.status === 'handled' ? 'success' : 'warning'">
                  {{ row.status === 'handled' ? '已处理' : '待处理' }}
                </el-tag>
              </template>
            </el-table-column>
            <el-table-column label="操作" width="150">
              <template #default="{ row }">
                <el-button size="small" type="primary" @click="viewDetail(row)">详情</el-button>
                <el-button size="small" type="success" @click="handleViolation(row)" v-if="row.status !== 'handled'">处理</el-button>
              </template>
            </el-table-column>
          </el-table>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, computed } from 'vue'
import { Refresh, Download } from '@element-plus/icons-vue'
import { ElMessage } from 'element-plus'

const loading = ref(false)
const filterType = ref('')
const todayViolations = ref(12)
const handledRate = ref(85)
const accuracy = ref(96)
const cameraCount = ref(48)

const violations = ref([
  { id: 1, type: 'fishing', location: 'A区3号塘', time: '2025-02-24 10:30:00', confidence: 0.92, status: 'pending' },
  { id: 2, type: 'pollution', location: 'B区1号塘', time: '2025-02-24 09:15:00', confidence: 0.88, status: 'handled' },
  { id: 3, type: 'intrusion', location: 'C区2号塘', time: '2025-02-24 08:45:00', confidence: 0.95, status: 'pending' },
  { id: 4, type: 'fishing', location: 'A区5号塘', time: '2025-02-23 16:20:00', confidence: 0.78, status: 'handled' }
])

const filteredViolations = computed(() => {
  if (!filterType.value) return violations.value
  return violations.value.filter(v => v.type === filterType.value)
})

const getTypeTag = (type) => {
  const map = { fishing: 'danger', pollution: 'warning', intrusion: 'info' }
  return map[type] || 'info'
}

const getTypeName = (type) => {
  const map = { fishing: '非法捕捞', pollution: '水质污染', intrusion: '区域入侵' }
  return map[type] || type
}

const refreshData = () => {
  loading.value = true
  setTimeout(() => {
    loading.value = false
    ElMessage.success('数据已刷新')
  }, 1000)
}

const exportData = () => ElMessage.success('报告导出成功')
const viewDetail = (row) => ElMessage.info(`查看违规详情: #${row.id}`)
const handleViolation = (row) => {
  row.status = 'handled'
  ElMessage.success(`违规 #${row.id} 已处理`)
}
</script>

<style scoped>
.violation-detection-page {
  padding: 20px;

}

.page-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
}

.page-title {
  font-size: 24px;
  color: #e0f7ff;
  margin: 0;
}

.page-subtitle {
  font-size: 14px;
  color: rgba(160, 208, 255, 0.7);
  margin: 5px 0 0;
}

.stats-grid {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 15px;
  margin-bottom: 20px;
}

.stat-item {
  background: rgba(10, 30, 60, 0.5);
  border-radius: 12px;
  padding: 20px;
  text-align: center;
  border: 1px solid rgba(0, 150, 255, 0.3);
}

.stat-icon {
  font-size: 28px;
  margin-bottom: 10px;
}

.stat-value {
  font-size: 28px;
  font-weight: 600;
  color: #00ffff;
}

.stat-label {
  font-size: 12px;
  color: rgba(160, 208, 255, 0.7);
  margin-top: 5px;
}

.tech-card {
  background: rgba(10, 30, 60, 0.5);
  border-radius: 12px;
  border: 1px solid rgba(0, 150, 255, 0.3);
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 15px 20px;
  border-bottom: 1px solid rgba(0, 150, 255, 0.2);
}

.card-header h3 {
  color: #e0f7ff;
  margin: 0;
  font-size: 16px;
}

.card-body {
  padding: 20px;
}

.high-confidence {
  color: #f56c6c;
  font-weight: 600;
}
</style>
