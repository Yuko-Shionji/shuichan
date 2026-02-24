<template>
  <div class="page-container fish-health-page">
    <div class="page-header">
      <div class="header-content">
        <h1 class="page-title">鱼群健康评估</h1>
        <p class="page-subtitle">AI智能诊断 · 健康评分 · 预警分析</p>
      </div>
      <div class="header-actions">
        <el-button type="primary" :icon="Refresh" @click="refreshData" :loading="loading">刷新</el-button>
        <el-button type="success" :icon="Download" @click="exportData">导出报告</el-button>
      </div>
    </div>

    <div class="stats-grid">
      <div class="stat-item">
        <div class="stat-icon">🐟</div>
        <div class="stat-value">{{ totalFish }}</div>
        <div class="stat-label">监测鱼群</div>
      </div>
      <div class="stat-item healthy">
        <div class="stat-icon">✅</div>
        <div class="stat-value">{{ healthyRate }}%</div>
        <div class="stat-label">健康率</div>
      </div>
      <div class="stat-item warning">
        <div class="stat-icon">⚠️</div>
        <div class="stat-value">{{ warningCount }}</div>
        <div class="stat-label">异常预警</div>
      </div>
      <div class="stat-item">
        <div class="stat-icon">📊</div>
        <div class="stat-value">{{ avgScore }}</div>
        <div class="stat-label">平均健康分</div>
      </div>
    </div>

    <div class="main-content">
      <div class="tech-card">
        <div class="card-header">
          <h3>健康评估记录</h3>
        </div>
        <div class="card-body">
          <el-table :data="healthRecords" style="width: 100%">
            <el-table-column prop="pondId" label="鱼塘编号" width="120" />
            <el-table-column prop="species" label="鱼种" width="120" />
            <el-table-column prop="healthScore" label="健康评分" width="120">
              <template #default="{ row }">
                <el-progress :percentage="row.healthScore" :color="getHealthColor(row.healthScore)" />
              </template>
            </el-table-column>
            <el-table-column prop="status" label="状态" width="100">
              <template #default="{ row }">
                <el-tag :type="getStatusType(row.status)">{{ row.status }}</el-tag>
              </template>
            </el-table-column>
            <el-table-column prop="lastCheck" label="最近检测" width="180" />
            <el-table-column label="操作" width="150">
              <template #default="{ row }">
                <el-button size="small" type="primary" @click="viewDetail(row)">详情</el-button>
              </template>
            </el-table-column>
          </el-table>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref } from 'vue'
import { Refresh, Download } from '@element-plus/icons-vue'
import { ElMessage } from 'element-plus'

const loading = ref(false)
const totalFish = ref(12580)
const healthyRate = ref(94.5)
const warningCount = ref(8)
const avgScore = ref(87)

const healthRecords = ref([
  { pondId: 'A-001', species: '大黄鱼', healthScore: 95, status: '健康', lastCheck: '2025-02-24 10:30' },
  { pondId: 'A-002', species: '加州鲈', healthScore: 78, status: '异常', lastCheck: '2025-02-24 09:15' },
  { pondId: 'B-001', species: '石斑鱼', healthScore: 92, status: '健康', lastCheck: '2025-02-24 08:45' },
  { pondId: 'B-002', species: '黄鳍鲷', healthScore: 85, status: '良好', lastCheck: '2025-02-23 16:20' }
])

const getHealthColor = (score) => {
  if (score >= 90) return '#67c23a'
  if (score >= 70) return '#e6a23c'
  return '#f56c6c'
}

const getStatusType = (status) => {
  const map = { '健康': 'success', '良好': 'primary', '异常': 'danger' }
  return map[status] || 'info'
}

const refreshData = () => {
  loading.value = true
  setTimeout(() => {
    loading.value = false
    ElMessage.success('数据已刷新')
  }, 1000)
}

const exportData = () => ElMessage.success('报告导出成功')
const viewDetail = (row) => ElMessage.info(`查看详情: ${row.pondId}`)
</script>

<style scoped>
.fish-health-page {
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

.stat-item.healthy {
  border-left: 3px solid #67c23a;
}

.stat-item.warning {
  border-left: 3px solid #e6a23c;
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
</style>
