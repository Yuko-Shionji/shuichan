<!-- src/views/eco-protection/EcoAssessment.vue -->
<template>
  <div class="page-container">
    <!-- 页面标题 -->
    <div class="page-header">
      <div class="header-content">
        <h1 class="page-title">生态环境评估</h1>
        <p class="page-subtitle">全面评估养殖区域的生态环境质量，提供环境改善建议</p>
      </div>
      <div class="header-actions">
        <el-button type="primary" :icon="Plus" @click="addAssessment">添加评估</el-button>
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

    <!-- 环境评估概览 -->
    <div class="stats-grid">
      <div class="stat-item eco-stat">
        <div class="stat-icon">🌊</div>
        <div class="stat-value">{{ waterQuality }}</div>
        <div class="stat-label">水质指数</div>
        <div class="stat-trend positive">+3.2%</div>
      </div>
      <div class="stat-item eco-stat">
        <div class="stat-icon">🌿</div>
        <div class="stat-value">{{ biodiversity }}</div>
        <div class="stat-label">生物多样性</div>
        <div class="stat-trend positive">+2.5%</div>
      </div>
      <div class="stat-item eco-stat">
        <div class="stat-icon">📊</div>
        <div class="stat-value">{{ ecoHealth }}</div>
        <div class="stat-label">生态健康度</div>
        <div class="stat-trend positive">+1.8%</div>
      </div>
      <div class="stat-item eco-stat">
        <div class="stat-value">{{ complianceRate }}%</div>
        <div class="stat-label">合规率</div>
        <div class="stat-trend positive">+5.2%</div>
      </div>
    </div>

    <!-- 主要内容区域 -->
    <div class="content-grid eco-grid">
      <!-- 左侧：环境评估管理 -->
      <div class="left-column">
        <div class="tech-card">
          <div class="card-header">
            <h3>环境评估管理</h3>
            <div class="card-actions">
              <el-input v-model="assessmentSearch" placeholder="搜索评估..." size="small" style="width: 180px;" clearable>
                <template #prefix>
                  <el-icon><Search /></el-icon>
                </template>
              </el-input>
              <el-select v-model="assessmentType" size="small" style="width: 120px;">
                <el-option label="全部类型" value="all" />
                <el-option label="水质" value="water" />
                <el-option label="土壤" value="soil" />
                <el-option label="空气" value="air" />
              </el-select>
            </div>
          </div>
          <div class="card-body">
            <div class="assessment-table">
              <el-table :data="filteredAssessments" class="data-table" style="width: 100%" stripe>
                <el-table-column type="selection" width="55" />
                <el-table-column prop="id" label="评估ID" width="120" />
                <el-table-column prop="location" label="评估位置" width="150">
                  <template #default="scope">
                    <div class="location-info">
                      <div class="location-name">{{ scope.row.location }}</div>
                      <div class="location-type">{{ scope.row.type }}</div>
                    </div>
                  </template>
                </el-table-column>
                <el-table-column prop="assessmentType" label="评估类型" width="120" />
                <el-table-column prop="score" label="评分" width="100">
                  <template #default="scope">
                    <el-rate v-model="scope.row.score" disabled show-score score-template="{{ value }}" />
                  </template>
                </el-table-column>
                <el-table-column prop="status" label="状态" width="100">
                  <template #default="scope">
                    <el-tag :type="getStatusType(scope.row.status)">{{ scope.row.status }}</el-tag>
                  </template>
                </el-table-column>
                <el-table-column prop="assessmentDate" label="评估日期" width="150" />
                <el-table-column label="操作" width="150" fixed="right">
                  <template #default="scope">
                    <el-button size="small" @click="viewAssessment(scope.row)">详情</el-button>
                    <el-button size="small" type="primary" @click="analyzeAssessment(scope.row)">分析</el-button>
                  </template>
                </el-table-column>
              </el-table>
            </div>

            <div class="table-actions">
              <el-button type="primary" :icon="Plus" @click="batchAnalyze">批量分析</el-button>
              <el-button type="success" :icon="Download" @click="exportAssessments">导出评估</el-button>
              <el-button type="warning" :icon="Share" @click="shareAssessment">分享</el-button>
            </div>
          </div>
        </div>

        <!-- 评估历史 -->
        <div class="tech-card">
          <div class="card-header">
            <h3>评估历史</h3>
            <div class="card-actions">
              <el-button type="text" :icon="Refresh" @click="refreshAssessmentHistory">刷新</el-button>
            </div>
          </div>
          <div class="card-body">
            <div class="assessment-history">
              <div v-for="history in assessmentHistory" :key="history.id" class="history-item">
                <div class="history-header">
                  <div class="history-title">{{ history.title }}</div>
                  <div class="history-score">{{ history.score }}</div>
                </div>
                <div class="history-content">
                  <div class="history-desc">{{ history.description }}</div>
                  <div class="history-meta">
                    <span class="history-location">{{ history.location }}</span>
                    <span class="history-date">{{ history.assessmentDate }}</span>
                  </div>
                </div>
                <div class="history-actions">
                  <el-button size="small" @click="viewHistory(history)">查看</el-button>
                  <el-button size="small" type="primary" @click="compareHistory(history)">对比</el-button>
                </div>
              </div>
            </div>
          </div>
        </div>
      </div>

      <!-- 右侧：环境指标与改善建议 -->
      <div class="right-column">
        <!-- 环境指标 -->
        <div class="tech-card">
          <div class="card-header">
            <h3>环境指标</h3>
            <div class="card-actions">
              <el-select v-model="indicatorType" size="small" style="width: 120px;">
                <el-option label="全部指标" value="all" />
                <el-option label="水质" value="water" />
                <el-option label="土壤" value="soil" />
                <el-option label="空气" value="air" />
              </el-select>
            </div>
          </div>
          <div class="card-body">
            <div class="indicator-list">
              <div v-for="indicator in environmentalIndicators" :key="indicator.id" class="indicator-item" :class="indicator.status">
                <div class="indicator-info">
                  <div class="indicator-name">{{ indicator.name }}</div>
                  <div class="indicator-value">{{ indicator.value }} {{ indicator.unit }}</div>
                  <div class="indicator-range">标准范围: {{ indicator.standardRange }}</div>
                </div>
                <div class="indicator-status">
                  <span :class="indicator.status">{{ indicator.status }}</span>
                </div>
              </div>
            </div>
          </div>
        </div>

        <!-- 改善建议 -->
        <div class="tech-card">
          <div class="card-header">
            <h3>改善建议</h3>
            <div class="card-actions">
              <el-button type="text" :icon="Refresh" @click="refreshSuggestions">刷新</el-button>
            </div>
          </div>
          <div class="card-body">
            <div class="suggestion-list">
              <div v-for="suggestion in improvementSuggestions" :key="suggestion.id" class="suggestion-item" :class="suggestion.priority">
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

        <!-- 环境趋势 -->
        <div class="tech-card">
          <div class="card-header">
            <h3>环境趋势</h3>
            <div class="card-actions">
              <el-select v-model="trendPeriod" size="small" style="width: 120px;">
                <el-option label="7天" value="7d" />
                <el-option label="30天" value="30d" />
                <el-option label="90天" value="90d" />
              </el-select>
            </div>
          </div>
          <div class="card-body">
            <div class="environment-trends">
              <div class="trend-item">
                <div class="trend-label">水质指数趋势</div>
                <div class="trend-chart">
                  <div class="chart-bars">
                    <div v-for="item in waterQualityTrends" :key="item.date" class="bar-item">
                      <div class="bar-label">{{ item.date }}</div>
                      <div class="bar-container">
                        <div class="bar-fill" :style="{ width: item.value + '%' }"></div>
                      </div>
                      <div class="bar-value">{{ item.value }}</div>
                    </div>
                  </div>
                </div>
              </div>
              <div class="trend-item">
                <div class="trend-label">生态健康度趋势</div>
                <div class="trend-chart">
                  <div class="chart-bars">
                    <div v-for="item in ecoHealthTrends" :key="item.date" class="bar-item">
                      <div class="bar-label">{{ item.date }}</div>
                      <div class="bar-container">
                        <div class="bar-fill" :style="{ width: item.value + '%' }"></div>
                      </div>
                      <div class="bar-value">{{ item.value }}</div>
                    </div>
                  </div>
                </div>
              </div>
            </div>
          </div>
        </div>
      </div>
    </div>

    <!-- 控制面板 -->
    <div class="control-panel">
      <div class="panel-title">评估设置</div>
      <div class="panel-controls">
        <div class="control-group">
          <div class="control-label">评估频率</div>
          <el-select v-model="assessmentFrequency" size="small" style="width: 140px;">
            <el-option label="每周" value="weekly" />
            <el-option label="每月" value="monthly" />
            <el-option label="每季度" value="quarterly" />
          </el-select>
        </div>
        <div class="control-group">
          <div class="control-label">评估类型</div>
          <el-select v-model="assessmentTypeControl" size="small" style="width: 140px;">
            <el-option label="全部类型" value="all" />
            <el-option label="水质" value="water" />
            <el-option label="土壤" value="soil" />
            <el-option label="空气" value="air" />
          </el-select>
        </div>
        <div class="control-group">
          <div class="control-label">预警阈值</div>
          <el-select v-model="alertThreshold" size="small" style="width: 140px;">
            <el-option label="5%" value="5" />
            <el-option label="10%" value="10" />
            <el-option label="15%" value="15" />
          </el-select>
        </div>
        <div class="control-group">
          <div class="control-label">自动评估</div>
          <el-switch v-model="autoAssessment" active-text="开启" inactive-text="关闭" />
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
const assessmentSearch = ref('')
const assessmentType = ref('all')
const indicatorType = ref('all')
const trendPeriod = ref('30d')
const assessmentFrequency = ref('monthly')
const assessmentTypeControl = ref('all')
const alertThreshold = ref('10')
const autoAssessment = ref(true)
const waterQuality = ref('85.2')
const biodiversity = ref('78.5')
const ecoHealth = ref('82.8')
const complianceRate = ref(95.2)

// 环境评估数据
const assessments = reactive([
  { id: 'A-001', location: '恒兴惠州海域', type: '池塘养殖', assessmentType: '水质', score: 4.5, status: '良好', assessmentDate: '2024-01-01' },
  { id: 'A-002', location: '太二河源海域', type: '网箱养殖', assessmentType: '水质', score: 4.2, status: '良好', assessmentDate: '2024-01-02' },
  { id: 'A-003', location: '恒兴南沙海域', type: '工厂化养殖', assessmentType: '水质', score: 4.0, status: '良好', assessmentDate: '2024-01-03' },
  { id: 'A-004', location: '恒兴惠州海域', type: '池塘养殖', assessmentType: '土壤', score: 3.8, status: '一般', assessmentDate: '2024-01-04' },
  { id: 'A-005', location: '太二河源海域', type: '网箱养殖', assessmentType: '空气', score: 4.0, status: '良好', assessmentDate: '2024-01-05' },
  { id: 'A-006', location: '恒兴南沙海域', type: '工厂化养殖', assessmentType: '土壤', score: 3.5, status: '一般', assessmentDate: '2024-01-06' }
])

// 评估历史
const assessmentHistory = reactive([
  { id: 1, title: '恒兴惠州池塘养殖水质评估', description: '评估结果显示水质良好，符合养殖标准', score: 4.5, location: '恒兴惠州海域', assessmentDate: '2024-01-01' },
  { id: 2, title: '太二河源网箱养殖水质评估', description: '评估结果显示水质良好，符合养殖标准', score: 4.2, location: '太二河源海域', assessmentDate: '2024-01-02' },
  { id: 3, title: '恒兴南沙工厂化养殖水质评估', description: '评估结果显示水质良好，符合养殖标准', score: 4.0, location: '恒兴南沙海域', assessmentDate: '2024-01-03' }
])

// 环境指标
const environmentalIndicators = reactive([
  { id: 1, name: '溶解氧', value: '5.2', unit: 'mg/L', standardRange: '4-8 mg/L', status: '正常' },
  { id: 2, name: 'pH值', value: '7.5', unit: '', standardRange: '6.5-8.5', status: '正常' },
  { id: 3, name: '氨氮', value: '0.5', unit: 'mg/L', standardRange: '0-1.0 mg/L', status: '正常' },
  { id: 4, name: '亚硝酸盐', value: '0.2', unit: 'mg/L', standardRange: '0-0.5 mg/L', status: '正常' },
  { id: 5, name: '总磷', value: '0.3', unit: 'mg/L', standardRange: '0-0.5 mg/L', status: '正常' },
  { id: 6, name: '总氮', value: '2.5', unit: 'mg/L', standardRange: '0-3.0 mg/L', status: '正常' }
])

// 改善建议
const improvementSuggestions = reactive([
  { id: 1, title: '恒兴惠州池塘养殖水质优化建议', description: '建议定期检测水质，保持溶解氧在5-7 mg/L之间', time: '2小时前', priority: 'medium' },
  { id: 2, title: '太二河源网箱养殖生物多样性建议', description: '建议在网箱周围种植水生植物，提高生物多样性', time: '4小时前', priority: 'medium' },
  { id: 3, title: '恒兴南沙工厂化养殖尾水排放建议', description: '建议加强尾水处理，确保达标排放', time: '6小时前', priority: 'high' }
])

// 水质趋势
const waterQualityTrends = reactive([
  { date: '1/1', value: 82 },
  { date: '1/2', value: 83 },
  { date: '1/3', value: 84 },
  { date: '1/4', value: 83 },
  { date: '1/5', value: 85 },
  { date: '1/6', value: 86 },
  { date: '1/7', value: 85 }
])

// 生态健康度趋势
const ecoHealthTrends = reactive([
  { date: '1/1', value: 78 },
  { date: '1/2', value: 79 },
  { date: '1/3', value: 80 },
  { date: '1/4', value: 81 },
  { date: '1/5', value: 82 },
  { date: '1/6', value: 83 },
  { date: '1/7', value: 82 }
])

// 计算属性
const filteredAssessments = computed(() => {
  let result = assessments
  if (assessmentSearch.value) {
    result = result.filter(item =>
        item.location.toLowerCase().includes(assessmentSearch.value.toLowerCase()) ||
        item.assessmentType.toLowerCase().includes(assessmentSearch.value.toLowerCase())
    )
  }
  if (assessmentType.value !== 'all') {
    const typeMap = {
      'water': '水质',
      'soil': '土壤',
      'air': '空气'
    }
    result = result.filter(item => item.assessmentType === typeMap[assessmentType.value])
  }
  return result
})

// 方法
const getStatusType = (status) => {
  const statusMap = {
    '良好': 'success',
    '一般': 'warning',
    '较差': 'danger'
  }
  return statusMap[status] || 'info'
}

const addAssessment = () => {
  ElMessageBox.prompt('请输入评估名称', '添加评估', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
  }).then(({ value }) => {
    if (value) {
      ElMessage.success(`已添加评估: ${value}`)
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

const viewAssessment = (assessment) => {
  ElMessage.info(`查看评估详情: ${assessment.location}`)
}

const analyzeAssessment = (assessment) => {
  ElMessage.success(`分析评估数据: ${assessment.location}`)
}

const batchAnalyze = () => {
  ElMessage.success('批量分析已启动')
}

const exportAssessments = () => {
  ElMessage.success('评估数据导出成功')
}

const shareAssessment = () => {
  ElMessage.success('评估数据分享成功')
}

const refreshAssessmentHistory = () => {
  ElMessage.success('评估历史已刷新')
}

const viewHistory = (history) => {
  ElMessage.info(`查看评估历史: ${history.title}`)
}

const compareHistory = (history) => {
  ElMessage.success(`对比评估历史: ${history.title}`)
}

const refreshSuggestions = () => {
  ElMessage.success('改善建议已刷新')
}

const viewSuggestion = (suggestion) => {
  ElMessage.info(`查看改善建议: ${suggestion.title}`)
}

const applySuggestion = (suggestion) => {
  ElMessage.success(`应用改善建议: ${suggestion.title}`)
}

const saveSettings = () => {
  ElMessage.success('评估设置已保存')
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

/* 环境评估概览卡片 */
.eco-stat {
  background: linear-gradient(135deg, rgba(0, 168, 232, 0.25), rgba(0, 100, 200, 0.35));
}

/* 布局调整 */
.eco-grid {
  display: grid;
  grid-template-columns: 2fr 1fr;
  gap: 20px;
  margin-bottom: 20px;
}

/* 评估表格样式 */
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

/* 评估历史样式 */
.assessment-history {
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

.history-score {
  color: #00ffff;
  font-size: 16px;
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
  gap: 10px;
  font-size: 11px;
  color: rgba(160, 208, 255, 0.5);
}

.history-actions {
  display: flex;
  gap: 10px;
  justify-content: flex-end;
}

/* 环境指标样式 */
.indicator-list {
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

.indicator-item.正常 {
  border-left: 3px solid #00ff88;
}

.indicator-item.警告 {
  border-left: 3px solid #ffaa00;
}

.indicator-item.异常 {
  border-left: 3px solid #ff4d4f;
}

.indicator-info {
  flex: 1;
}

.indicator-name {
  color: #e0f7ff;
  font-size: 13px;
  font-weight: 600;
  margin-bottom: 3px;
}

.indicator-value {
  color: #00ffff;
  font-size: 16px;
  font-weight: 600;
  margin-bottom: 3px;
}

.indicator-range {
  color: rgba(160, 208, 255, 0.6);
  font-size: 11px;
}

.indicator-status {
  flex-shrink: 0;
}

.indicator-status span {
  font-size: 12px;
  font-weight: 600;
  padding: 2px 8px;
  border-radius: 3px;
}

.indicator-status .正常 {
  background: rgba(0, 255, 136, 0.2);
  color: #00ff88;
}

.indicator-status .警告 {
  background: rgba(255, 170, 0, 0.2);
  color: #ffaa00;
}

.indicator-status .异常 {
  background: rgba(255, 77, 79, 0.2);
  color: #ff4d4f;
}

/* 改善建议样式 */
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

/* 环境趋势样式 */
.environment-trends {
  display: flex;
  flex-direction: column;
  gap: 20px;
}

.trend-item {
  margin-bottom: 15px;
}

.trend-label {
  color: #e0f7ff;
  font-size: 14px;
  font-weight: 600;
  margin-bottom: 10px;
}

.chart-bars {
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.bar-item {
  display: flex;
  align-items: center;
  gap: 10px;
}

.bar-label {
  color: #a0d0ff;
  font-size: 12px;
  width: 40px;
  text-align: left;
}

.bar-container {
  flex: 1;
  height: 8px;
  background: rgba(0, 40, 80, 0.4);
  border-radius: 4px;
  overflow: hidden;
}

.bar-fill {
  height: 100%;
  background: linear-gradient(90deg, #00a8e8, #00ffff);
  border-radius: 4px;
  transition: width 1s ease;
}

.bar-value {
  color: #00ffff;
  font-size: 12px;
  font-weight: 600;
  width: 50px;
  text-align: right;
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
  .eco-grid {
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