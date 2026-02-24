<template>
  <div class="page-container farming-recommendation-page">
    <div class="page-header">
      <div class="header-content">
        <h1 class="page-title">养殖建议</h1>
        <p class="page-subtitle">AI智能分析 · 精准建议 · 科学养殖</p>
      </div>
      <div class="header-actions">
        <el-button type="primary" :icon="Refresh" @click="refreshData" :loading="loading">刷新</el-button>
        <el-button type="success" :icon="Download" @click="exportData">导出报告</el-button>
      </div>
    </div>

    <div class="stats-grid">
      <div class="stat-item">
        <div class="stat-icon">💡</div>
        <div class="stat-value">{{ totalRecommendations }}</div>
        <div class="stat-label">今日建议</div>
      </div>
      <div class="stat-item">
        <div class="stat-icon">✅</div>
        <div class="stat-value">{{ adoptedRate }}%</div>
        <div class="stat-label">采纳率</div>
      </div>
      <div class="stat-item">
        <div class="stat-icon">📈</div>
        <div class="stat-value">{{ yieldIncrease }}%</div>
        <div class="stat-label">预期增产</div>
      </div>
      <div class="stat-item">
        <div class="stat-icon">🎯</div>
        <div class="stat-value">{{ accuracy }}%</div>
        <div class="stat-label">预测准确率</div>
      </div>
    </div>

    <div class="main-content">
      <div class="tech-card">
        <div class="card-header">
          <h3>养殖建议列表</h3>
        </div>
        <div class="card-body">
          <el-table :data="recommendations" style="width: 100%">
            <el-table-column prop="id" label="编号" width="80" />
            <el-table-column prop="type" label="类型" width="120">
              <template #default="{ row }">
                <el-tag :type="getTypeTag(row.type)">{{ row.type }}</el-tag>
              </template>
            </el-table-column>
            <el-table-column prop="content" label="建议内容" />
            <el-table-column prop="priority" label="优先级" width="100">
              <template #default="{ row }">
                <el-tag :type="getPriorityTag(row.priority)">{{ row.priority }}</el-tag>
              </template>
            </el-table-column>
            <el-table-column prop="status" label="状态" width="100">
              <template #default="{ row }">
                <el-tag :type="row.status === 'adopted' ? 'success' : 'info'">
                  {{ row.status === 'adopted' ? '已采纳' : '待处理' }}
                </el-tag>
              </template>
            </el-table-column>
            <el-table-column label="操作" width="150">
              <template #default="{ row }">
                <el-button size="small" type="primary" @click="adoptRecommendation(row)" v-if="row.status !== 'adopted'">采纳</el-button>
                <el-button size="small" type="info" @click="viewDetail(row)">详情</el-button>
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
const totalRecommendations = ref(15)
const adoptedRate = ref(78)
const yieldIncrease = ref(12.5)
const accuracy = ref(92)

const recommendations = ref([
  { id: 1, type: '投喂', content: '建议增加投喂量5%，当前水温适宜鱼类生长', priority: '高', status: 'pending' },
  { id: 2, type: '水质', content: 'A区3号塘pH值偏高，建议换水20%', priority: '中', status: 'adopted' },
  { id: 3, type: '防疫', content: '春季病害高发期，建议进行预防性消毒', priority: '高', status: 'pending' },
  { id: 4, type: '密度', content: 'B区鱼群密度偏高，建议分塘养殖', priority: '低', status: 'adopted' }
])

const getTypeTag = (type) => {
  const map = { '投喂': 'primary', '水质': 'success', '防疫': 'danger', '密度': 'warning' }
  return map[type] || 'info'
}

const getPriorityTag = (priority) => {
  const map = { '高': 'danger', '中': 'warning', '低': 'info' }
  return map[priority] || 'info'
}

const refreshData = () => {
  loading.value = true
  setTimeout(() => {
    loading.value = false
    ElMessage.success('数据已刷新')
  }, 1000)
}

const exportData = () => ElMessage.success('报告导出成功')
const viewDetail = (row) => ElMessage.info(`查看详情: #${row.id}`)
const adoptRecommendation = (row) => {
  row.status = 'adopted'
  ElMessage.success(`建议 #${row.id} 已采纳`)
}
</script>

<style scoped>
.farming-recommendation-page {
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
</style>
