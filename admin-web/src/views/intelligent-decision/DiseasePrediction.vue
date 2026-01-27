<!-- src/views/intelligent-decision/DiseasePrediction.vue -->
<template>
  <div class="page-container">
    <!-- 页面标题 -->
    <div class="page-header">
      <div class="header-content">
        <h1 class="page-title">预测性病害预警</h1>
        <p class="page-subtitle">基于历史数据和实时监测，提前预测潜在病害风险</p>
      </div>
      <div class="header-actions">
        <el-button type="primary" :icon="Plus" @click="addPredictionTask">添加预测任务</el-button>
        <el-button type="success" :icon="Download" @click="exportPredictions">导出预测</el-button>
        <el-button type="warning" :icon="Setting" @click="showSettings">设置</el-button>
        <el-button type="info" :icon="Refresh" @click="refreshData">刷新</el-button>
      </div>
    </div>

    <!-- 预警概览 -->
    <div class="stats-grid">
      <div class="stat-item disease-stat">
        <div class="stat-icon">⚠️</div>
        <div class="stat-value">{{ totalWarnings }}</div>
        <div class="stat-label">总预警数</div>
        <div class="stat-trend positive">+5</div>
      </div>
      <div class="stat-item disease-stat">
        <div class="stat-icon">✅</div>
        <div class="stat-value">{{ accuratePredictions }}%</div>
        <div class="stat-label">预测准确率</div>
        <div class="stat-trend positive">+3.2%</div>
      </div>
      <div class="stat-item disease-stat">
        <div class="stat-icon">⏰</div>
        <div class="stat-value">{{ avgWarningTime }}h</div>
        <div class="stat-label">平均预警提前时间</div>
        <div class="stat-trend positive">+2.5</div>
      </div>
      <div class="stat-item disease-stat">
        <div class="stat-icon">💊</div>
        <div class="stat-value">{{ treatedCases }}</div>
        <div class="stat-label">已处理案例</div>
        <div class="stat-trend positive">+12</div>
      </div>
    </div>

    <!-- 主要内容区域 -->
    <div class="content-grid disease-grid">
      <!-- 左侧：预测任务管理 -->
      <div class="left-column">
        <div class="tech-card">
          <div class="card-header">
            <h3>预测任务管理</h3>
            <div class="card-actions">
              <el-input v-model="taskSearch" placeholder="搜索任务..." size="small" style="width: 180px;" clearable>
                <template #prefix>
                  <el-icon><Search /></el-icon>
                </template>
              </el-input>
              <el-select v-model="taskStatus" size="small" style="width: 120px;">
                <el-option label="全部状态" value="all" />
                <el-option label="运行中" value="running" />
                <el-option label="已完成" value="completed" />
                <el-option label="暂停" value="paused" />
              </el-select>
            </div>
          </div>
          <div class="card-body">
            <div class="task-table">
              <el-table :data="filteredTasks" class="data-table" style="width: 100%" stripe>
                <el-table-column type="selection" width="55" />
                <el-table-column prop="id" label="任务ID" width="120" />
                <el-table-column prop="name" label="任务名称" width="200">
                  <template #default="scope">
                    <div class="task-name">
                      <div class="name-text">{{ scope.row.name }}</div>
                      <div class="name-type">{{ scope.row.type }}</div>
                    </div>
                  </template>
                </el-table-column>
                <el-table-column prop="status" label="状态" width="100">
                  <template #default="scope">
                    <el-tag :type="getStatusType(scope.row.status)">{{ scope.row.status }}</el-tag>
                  </template>
                </el-table-column>
                <el-table-column prop="lastRun" label="最后运行" width="150" />
                <el-table-column prop="nextRun" label="下次运行" width="150" />
                <el-table-column prop="accuracy" label="准确率" width="100">
                  <template #default="scope">
                    <div class="accuracy-display">{{ scope.row.accuracy }}%</div>
                  </template>
                </el-table-column>
                <el-table-column label="操作" width="150" fixed="right">
                  <template #default="scope">
                    <el-button size="small" @click="viewTask(scope.row)">详情</el-button>
                    <el-button size="small" type="primary" @click="runTask(scope.row)">运行</el-button>
                  </template>
                </el-table-column>
              </el-table>
            </div>

            <div class="table-actions">
              <el-button type="primary" :icon="Plus" @click="batchRunTasks">批量运行</el-button>
              <el-button type="success" :icon="Download" @click="exportTasks">导出任务</el-button>
              <el-button type="warning" :icon="Share" @click="shareTask">分享</el-button>
            </div>
          </div>
        </div>

        <!-- 预测历史 -->
        <div class="tech-card">
          <div class="card-header">
            <h3>预测历史</h3>
            <div class="card-actions">
              <el-button type="text" :icon="Refresh" @click="refreshPredictionHistory">刷新</el-button>
            </div>
          </div>
          <div class="card-body">
            <div class="prediction-history">
              <div v-for="history in predictionHistory" :key="history.id" class="history-item">
                <div class="history-header">
                  <div class="history-title">{{ history.title }}</div>
                  <div class="history-risk" :class="history.riskLevel">{{ history.riskLevel }}</div>
                </div>
                <div class="history-details">
                  <div class="detail-item">
                    <span class="detail-label">预测时间:</span>
                    <span class="detail-value">{{ history.predictionTime }}</span>
                  </div>
                  <div class="detail-item">
                    <span class="detail-label">预测病害:</span>
                    <span class="detail-value">{{ history.disease }}</span>
                  </div>
                  <div class="detail-item">
                    <span class="detail-label">风险概率:</span>
                    <span class="detail-value">{{ history.riskProbability }}%</span>
                  </div>
                </div>
                <div class="history-actions">
                  <el-button size="small" @click="viewPredictionResult(history)">查看结果</el-button>
                  <el-button size="small" type="primary" @click="treatDisease(history)">处理</el-button>
                </div>
              </div>
            </div>
          </div>
        </div>
      </div>

      <!-- 右侧：预警详情与建议 -->
      <div class="right-column">
        <!-- 预警详情 -->
        <div class="tech-card">
          <div class="card-header">
            <h3>预警详情</h3>
            <div class="card-actions">
              <el-select v-model="warningType" size="small" style="width: 140px;">
                <el-option label="全部预警" value="all" />
                <el-option label="高风险" value="high" />
                <el-option label="中风险" value="medium" />
                <el-option label="低风险" value="low" />
              </el-select>
            </div>
          </div>
          <div class="card-body">
            <div class="warning-list">
              <div v-for="warning in warnings" :key="warning.id" class="warning-item" :class="warning.riskLevel">
                <div class="warning-icon">
                  <el-icon v-if="warning.riskLevel === 'high'">
                    <WarningFilled />
                  </el-icon>
                  <el-icon v-else-if="warning.riskLevel === 'medium'">
                    <Warning />
                  </el-icon>
                  <el-icon v-else>
                    <InfoFilled />
                  </el-icon>
                </div>
                <div class="warning-content">
                  <div class="warning-title">{{ warning.title }}</div>
                  <div class="warning-desc">{{ warning.description }}</div>
                  <div class="warning-meta">
                    <span class="warning-time">{{ warning.time }}</span>
                    <span class="warning-location">{{ warning.location }}</span>
                  </div>
                </div>
                <div class="warning-actions">
                  <el-button size="small" @click="viewWarning(warning)">查看</el-button>
                  <el-button size="small" type="danger" @click="handleWarning(warning)">处理</el-button>
                </div>
              </div>
            </div>
          </div>
        </div>

        <!-- 病害知识库 -->
        <div class="tech-card">
          <div class="card-header">
            <h3>病害知识库</h3>
            <div class="card-actions">
              <el-button type="text" :icon="Refresh" @click="refreshKnowledgeBase">刷新</el-button>
            </div>
          </div>
          <div class="card-body">
            <div class="knowledge-base">
              <div class="knowledge-search">
                <el-input v-model="knowledgeSearch" placeholder="搜索病害..." size="small" clearable>
                  <template #prefix>
                    <el-icon><Search /></el-icon>
                  </template>
                </el-input>
              </div>
              <div class="disease-list">
                <div v-for="disease in diseases" :key="disease.id" class="disease-item">
                  <div class="disease-name">{{ disease.name }}</div>
                  <div class="disease-symptoms">{{ disease.symptoms }}</div>
                  <div class="disease-treatments">
                    <span class="treatment-label">治疗方案:</span>
                    <span class="treatment-value">{{ disease.treatment }}</span>
                  </div>
                </div>
              </div>
            </div>
          </div>
        </div>

        <!-- 系统建议 -->
        <div class="tech-card">
          <div class="card-header">
            <h3>预防建议</h3>
            <div class="card-actions">
              <el-button type="danger" size="small" :icon="Warning" @click="viewAllSuggestions">查看全部</el-button>
            </div>
          </div>
          <div class="card-body">
            <div class="suggestion-list">
              <div v-for="suggestion in preventionSuggestions" :key="suggestion.id" class="suggestion-item">
                <div class="suggestion-icon">💡</div>
                <div class="suggestion-content">
                  <div class="suggestion-title">{{ suggestion.title }}</div>
                  <div class="suggestion-desc">{{ suggestion.description }}</div>
                  <div class="suggestion-priority" :class="suggestion.priority">{{ suggestion.priority }}</div>
                </div>
                <div class="suggestion-actions">
                  <el-button size="small" @click="applySuggestion(suggestion)">应用</el-button>
                </div>
              </div>
            </div>
          </div>
        </div>
      </div>
    </div>

    <!-- 控制面板 -->
    <div class="control-panel">
      <div class="panel-title">预测设置</div>
      <div class="panel-controls">
        <div class="control-group">
          <div class="control-label">预警阈值</div>
          <el-slider v-model="warningThreshold" :min="0" :max="100" :step="5" show-input />
        </div>
        <div class="control-group">
          <div class="control-label">预测频率</div>
          <el-select v-model="predictionFrequency" size="small" style="width: 140px;">
            <el-option label="每小时" value="hourly" />
            <el-option label="每天" value="daily" />
            <el-option label="每周" value="weekly" />
            <el-option label="每月" value="monthly" />
          </el-select>
        </div>
        <div class="control-group">
          <div class="control-label">自动预警</div>
          <el-switch v-model="autoWarning" active-text="开启" inactive-text="关闭" />
        </div>
        <div class="control-group">
          <div class="control-label">通知方式</div>
          <el-select v-model="notificationMethod" size="small" style="width: 140px;">
            <el-option label="邮件" value="email" />
            <el-option label="短信" value="sms" />
            <el-option label="系统消息" value="system" />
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
  Plus, Download, Setting, Refresh, Search, Share,
  Warning, WarningFilled, InfoFilled
} from '@element-plus/icons-vue'
import { ElMessage, ElMessageBox } from 'element-plus'

// 数据
const taskSearch = ref('')
const taskStatus = ref('all')
const warningType = ref('all')
const knowledgeSearch = ref('')
const warningThreshold = ref(70)
const predictionFrequency = ref('daily')
const autoWarning = ref(true)
const notificationMethod = ref('system')
const totalWarnings = ref(24)
const accuratePredictions = ref(94.5)
const avgWarningTime = ref(48)
const treatedCases = ref(156)

// 预测任务数据
const tasks = reactive([
  { id: 'PT-001', name: '恒兴惠州海域病害预测', type: '定期预测', status: '运行中', lastRun: '2024-01-15 14:30', nextRun: '2024-01-16 14:30', accuracy: 95.2 },
  { id: 'PT-002', name: '太二河源海域病害预测', type: '定期预测', status: '运行中', lastRun: '2024-01-15 14:20', nextRun: '2024-01-16 14:20', accuracy: 92.8 },
  { id: 'PT-003', name: '恒兴南沙海域病害预测', type: '定期预测', status: '暂停', lastRun: '2024-01-15 14:10', nextRun: '2024-01-16 14:10', accuracy: 90.5 },
  { id: 'PT-004', name: '太二河源工厂化基地病害预测', type: '实时预测', status: '运行中', lastRun: '2024-01-15 14:05', nextRun: '2024-01-15 15:05', accuracy: 96.7 },
  { id: 'PT-005', name: '恒兴惠州工厂化基地病害预测', type: '实时预测', status: '运行中', lastRun: '2024-01-15 14:00', nextRun: '2024-01-15 15:00', accuracy: 93.4 },
  { id: 'PT-006', name: '太二河源东源工厂化基地病害预测', type: '实时预测', status: '暂停', lastRun: '2024-01-15 13:55', nextRun: '2024-01-15 14:55', accuracy: 91.2 }
])

// 预测历史
const predictionHistory = reactive([
  { id: 1, title: '恒兴惠州海域弧菌病预测', riskLevel: '高风险', predictionTime: '2024-01-15 14:30', disease: '弧菌病', riskProbability: 85 },
  { id: 2, title: '太二河源海域车轮虫病预测', riskLevel: '中风险', predictionTime: '2024-01-15 14:20', disease: '车轮虫病', riskProbability: 65 },
  { id: 3, title: '恒兴南沙海域爱德华氏菌病预测', riskLevel: '低风险', predictionTime: '2024-01-15 14:10', disease: '爱德华氏菌病', riskProbability: 35 }
])

// 预警列表
const warnings = reactive([
  { id: 1, title: '恒兴惠州海域弧菌病高风险预警', description: '根据多源数据融合分析，恒兴惠州海域存在弧菌病高风险', time: '2小时前', location: '恒兴惠州海域', riskLevel: 'high' },
  { id: 2, title: '太二河源海域车轮虫病中风险预警', description: '根据水质传感器数据，太二河源海域存在车轮虫病中风险', time: '4小时前', location: '太二河源海域', riskLevel: 'medium' },
  { id: 3, title: '恒兴南沙海域爱德华氏菌病低风险预警', description: '根据视频监控数据，恒兴南沙海域存在爱德华氏菌病低风险', time: '6小时前', location: '恒兴南沙海域', riskLevel: 'low' }
])

// 病害知识库
const diseases = reactive([
  { id: 1, name: '弧菌病', symptoms: '体表溃疡、鳃丝腐烂、游动异常', treatment: '使用弧菌净，每立方米水体0.5-1克，连续使用3天' },
  { id: 2, name: '车轮虫病', symptoms: '体表粘液增多、鳃丝肿胀、呼吸困难', treatment: '使用硫酸铜和硫酸亚铁合剂，每立方米水体0.7克，连续使用2天' },
  { id: 3, name: '爱德华氏菌病', symptoms: '腹部肿胀、肛门红肿、内脏出血', treatment: '使用氟苯尼考，每公斤饲料添加1-2克，连续投喂5天' }
])

// 预防建议
const preventionSuggestions = reactive([
  { id: 1, title: '水质管理优化', description: '建议定期检测水质，保持溶解氧在5mg/L以上，pH值在7.5-8.5之间', priority: 'high' },
  { id: 2, title: '饲料管理改进', description: '建议使用优质饲料，避免过度投喂，减少残饵对水质的影响', priority: 'medium' },
  { id: 3, title: '定期消毒', description: '建议每15天进行一次全池消毒，使用生石灰或漂白粉', priority: 'medium' }
])

// 计算属性
const filteredTasks = computed(() => {
  let result = tasks
  if (taskSearch.value) {
    result = result.filter(item =>
        item.name.toLowerCase().includes(taskSearch.value.toLowerCase()) ||
        item.type.toLowerCase().includes(taskSearch.value.toLowerCase())
    )
  }
  if (taskStatus.value !== 'all') {
    const statusMap = {
      'running': '运行中',
      'completed': '已完成',
      'paused': '暂停'
    }
    result = result.filter(item => item.status === statusMap[taskStatus.value])
  }
  return result
})

// 方法
const getStatusType = (status) => {
  const statusMap = {
    '运行中': 'success',
    '暂停': 'warning',
    '已完成': 'info'
  }
  return statusMap[status] || 'info'
}

const addPredictionTask = () => {
  ElMessageBox.prompt('请输入预测任务名称', '添加预测任务', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
  }).then(({ value }) => {
    if (value) {
      ElMessage.success(`已添加预测任务: ${value}`)
    }
  })
}

const exportPredictions = () => {
  ElMessage.success('预测结果导出成功')
}

const showSettings = () => {
  ElMessage.info('系统设置功能开发中...')
}

const refreshData = () => {
  ElMessage.success('数据已刷新')
}

const viewTask = (task) => {
  ElMessage.info(`查看任务详情: ${task.name}`)
}

const runTask = (task) => {
  ElMessage.success(`开始运行任务: ${task.name}`)
}

const batchRunTasks = () => {
  ElMessage.success('批量运行任务已启动')
}

const exportTasks = () => {
  ElMessage.success('任务导出成功')
}

const shareTask = () => {
  ElMessage.success('任务分享成功')
}

const refreshPredictionHistory = () => {
  ElMessage.success('预测历史已刷新')
}

const viewPredictionResult = (history) => {
  ElMessage.info(`查看预测结果: ${history.title}`)
}

const treatDisease = (history) => {
  ElMessage.success(`开始处理病害: ${history.disease}`)
}

const viewWarning = (warning) => {
  ElMessage.info(`查看预警详情: ${warning.title}`)
}

const handleWarning = (warning) => {
  ElMessage.success(`处理预警: ${warning.title}`)
}

const refreshKnowledgeBase = () => {
  ElMessage.success('病害知识库已刷新')
}

const viewAllSuggestions = () => {
  ElMessage.info('查看全部预防建议')
}

const applySuggestion = (suggestion) => {
  ElMessage.success(`应用预防建议: ${suggestion.title}`)
}

const saveSettings = () => {
  ElMessage.success('预测设置已保存')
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

/* 预警概览卡片 */
.disease-stat {
  background: linear-gradient(135deg, rgba(255, 170, 0, 0.25), rgba(255, 100, 0, 0.35));
}

/* 布局调整 */
.disease-grid {
  display: grid;
  grid-template-columns: 2fr 1fr;
  gap: 20px;
  margin-bottom: 20px;
}

/* 任务表格样式 */
.task-name {
  line-height: 1.4;
}

.name-text {
  color: #e0f7ff;
  font-weight: 500;
}

.name-type {
  color: rgba(160, 208, 255, 0.6);
  font-size: 11px;
}

.accuracy-display {
  color: #00ffff;
  font-weight: 600;
  text-align: center;
}

.table-actions {
  display: flex;
  gap: 10px;
  margin-top: 20px;
  flex-wrap: wrap;
}

/* 预测历史样式 */
.prediction-history {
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

.history-risk {
  font-size: 11px;
  padding: 2px 8px;
  border-radius: 3px;
  font-weight: 600;
}

.history-risk.高风险 {
  background: rgba(255, 77, 79, 0.2);
  color: #ff4d4f;
}

.history-risk.中风险 {
  background: rgba(255, 170, 0, 0.2);
  color: #ffaa00;
}

.history-risk.低风险 {
  background: rgba(0, 168, 232, 0.2);
  color: #00a8e8;
}

.history-details {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(120px, 1fr));
  gap: 10px;
  margin-bottom: 10px;
}

.history-details .detail-item {
  display: flex;
  flex-direction: column;
}

.history-details .detail-label {
  color: rgba(160, 208, 255, 0.6);
  font-size: 11px;
  margin-bottom: 2px;
}

.history-details .detail-value {
  color: #a0d0ff;
  font-size: 12px;
  font-weight: 600;
}

.history-actions {
  display: flex;
  gap: 10px;
  justify-content: flex-end;
}

/* 预警详情样式 */
.warning-list {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.warning-item {
  display: flex;
  align-items: flex-start;
  gap: 12px;
  padding: 12px;
  background: rgba(0, 30, 60, 0.4);
  border-radius: 8px;
  border-left: 3px solid transparent;
  transition: all 0.3s;
}

.warning-item:hover {
  background: rgba(0, 168, 232, 0.1);
}

.warning-item.high {
  border-left-color: #ff4d4f;
}

.warning-item.medium {
  border-left-color: #ffaa00;
}

.warning-item.low {
  border-left-color: #1890ff;
}

.warning-icon {
  font-size: 18px;
  color: #ff4d4f;
  margin-top: 2px;
}

.warning-item.medium .warning-icon {
  color: #ffaa00;
}

.warning-item.low .warning-icon {
  color: #1890ff;
}

.warning-content {
  flex: 1;
}

.warning-title {
  color: #e0f7ff;
  font-size: 13px;
  font-weight: 600;
  margin-bottom: 4px;
}

.warning-desc {
  color: rgba(160, 208, 255, 0.7);
  font-size: 11px;
  margin-bottom: 4px;
  line-height: 1.4;
}

.warning-meta {
  display: flex;
  gap: 10px;
  font-size: 10px;
  color: rgba(160, 208, 255, 0.5);
}

.warning-actions {
  flex-shrink: 0;
  margin-top: 2px;
}

/* 病害知识库样式 */
.knowledge-base {
  display: flex;
  flex-direction: column;
  gap: 15px;
}

.knowledge-search {
  margin-bottom: 10px;
}

.disease-list {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.disease-item {
  background: rgba(0, 30, 60, 0.4);
  border: 1px solid rgba(0, 150, 255, 0.2);
  border-radius: 8px;
  padding: 12px;
  transition: all 0.3s;
}

.disease-item:hover {
  transform: translateY(-2px);
  border-color: rgba(0, 200, 255, 0.4);
}

.disease-name {
  color: #e0f7ff;
  font-size: 14px;
  font-weight: 600;
  margin-bottom: 6px;
}

.disease-symptoms {
  color: rgba(160, 208, 255, 0.7);
  font-size: 12px;
  margin-bottom: 6px;
  line-height: 1.4;
}

.disease-treatments {
  display: flex;
  flex-direction: column;
  gap: 4px;
}

.treatment-label {
  color: rgba(160, 208, 255, 0.6);
  font-size: 11px;
}

.treatment-value {
  color: #a0d0ff;
  font-size: 12px;
  font-weight: 600;
}

/* 预防建议样式 */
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
  transition: all 0.3s;
}

.suggestion-item:hover {
  background: rgba(0, 168, 232, 0.1);
}

.suggestion-icon {
  font-size: 18px;
  color: #00ff88;
  margin-top: 2px;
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

.suggestion-priority {
  font-size: 10px;
  padding: 2px 6px;
  border-radius: 3px;
  font-weight: 600;
  align-self: flex-start;
}

.suggestion-priority.high {
  background: rgba(255, 77, 79, 0.2);
  color: #ff4d4f;
}

.suggestion-priority.medium {
  background: rgba(255, 170, 0, 0.2);
  color: #ffaa00;
}

.suggestion-priority.low {
  background: rgba(0, 168, 232, 0.2);
  color: #00a8e8;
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
  .disease-grid {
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