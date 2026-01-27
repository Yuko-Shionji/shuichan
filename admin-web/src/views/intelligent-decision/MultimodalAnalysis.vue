<!-- src/views/intelligent-decision/MultimodalAnalysis.vue -->
<template>
  <div class="page-container">
    <!-- 页面标题 -->
    <div class="page-header">
      <div class="header-content">
        <h1 class="page-title">多模态数据融合分析</h1>
        <p class="page-subtitle">整合无人机遥感、水质传感器、视频监控等多源数据，提供更全面的养殖环境评估</p>
      </div>
      <div class="header-actions">
        <el-button type="primary" :icon="Plus" @click="addDataSource">添加数据源</el-button>
        <el-button type="success" :icon="Download" @click="exportAnalysis">导出分析</el-button>
        <el-button type="warning" :icon="Setting" @click="showSettings">设置</el-button>
        <el-button type="info" :icon="Refresh" @click="refreshData">刷新</el-button>
      </div>
    </div>


    <!-- 数据概览 -->
    <div class="stats-grid">
      <div class="stat-item analysis-stat">
        <div class="stat-icon">📊</div>
        <div class="stat-value">{{ totalDataSources }}</div>
        <div class="stat-label">数据源数量</div>
        <div class="stat-trend positive">+12</div>
      </div>
      <div class="stat-item analysis-stat">
        <div class="stat-icon">🔄</div>
        <div class="stat-value">{{ analysisCount }}</div>
        <div class="stat-label">分析次数</div>
        <div class="stat-trend positive">+8</div>
      </div>
      <div class="stat-item analysis-stat">
        <div class="stat-icon">📈</div>
        <div class="stat-value">{{ accuracyRate }}%</div>
        <div class="stat-label">分析准确率</div>
        <div class="stat-trend positive">+2.5%</div>
      </div>
      <div class="stat-item analysis-stat">
        <div class="stat-icon">⚡</div>
        <div class="stat-value">{{ responseTime }}ms</div>
        <div class="stat-label">响应时间</div>
        <div class="stat-trend negative">-15</div>
      </div>
    </div>

    <!-- 主要内容区域 -->
    <div class="content-grid analysis-grid">
      <!-- 左侧：数据源管理 -->
      <div class="left-column">
        <div class="tech-card">
          <div class="card-header">
            <h3>数据源管理</h3>
            <div class="card-actions">
              <el-input v-model="dataSourceSearch" placeholder="搜索数据源..." size="small" style="width: 180px;" clearable>
                <template #prefix>
                  <el-icon><Search /></el-icon>
                </template>
              </el-input>
              <el-select v-model="dataSourceType" size="small" style="width: 120px;">
                <el-option label="全部类型" value="all" />
                <el-option label="无人机" value="drone" />
                <el-option label="水质传感器" value="water" />
                <el-option label="视频监控" value="video" />
                <el-option label="气象数据" value="weather" />
              </el-select>
            </div>
          </div>
          <div class="card-body">
            <div class="data-source-table">
              <el-table :data="filteredDataSources" class="data-table" style="width: 100%" stripe>
                <el-table-column type="selection" width="55" />
                <el-table-column prop="id" label="数据源ID" width="120" />
                <el-table-column prop="name" label="数据源名称" width="200">
                  <template #default="scope">
                    <div class="source-name">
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
                <el-table-column prop="updateTime" label="最后更新" width="150" />
                <el-table-column prop="location" label="位置" width="150" />
                <el-table-column label="操作" width="150" fixed="right">
                  <template #default="scope">
                    <el-button size="small" @click="viewDataSource(scope.row)">详情</el-button>
                    <el-button size="small" type="primary" @click="analyzeDataSource(scope.row)">分析</el-button>
                  </template>
                </el-table-column>
              </el-table>
            </div>

            <div class="table-actions">
              <el-button type="primary" :icon="Plus" @click="batchAnalyze">批量分析</el-button>
              <el-button type="success" :icon="Download" @click="exportDataSources">导出数据源</el-button>
              <el-button type="warning" :icon="Share" @click="shareDataSource">分享</el-button>
            </div>
          </div>
        </div>

        <!-- 分析历史 -->
        <div class="tech-card">
          <div class="card-header">
            <h3>分析历史</h3>
            <div class="card-actions">
              <el-button type="text" :icon="Refresh" @click="refreshAnalysisHistory">刷新</el-button>
            </div>
          </div>
          <div class="card-body">
            <div class="analysis-history">
              <div v-for="history in analysisHistory" :key="history.id" class="history-item">
                <div class="history-header">
                  <div class="history-title">{{ history.title }}</div>
                  <div class="history-status" :class="history.status">{{ history.status }}</div>
                </div>
                <div class="history-details">
                  <div class="detail-item">
                    <span class="detail-label">分析时间:</span>
                    <span class="detail-value">{{ history.analysisTime }}</span>
                  </div>
                  <div class="detail-item">
                    <span class="detail-label">数据源:</span>
                    <span class="detail-value">{{ history.dataSources }}</span>
                  </div>
                  <div class="detail-item">
                    <span class="detail-label">分析结果:</span>
                    <span class="detail-value">{{ history.result }}</span>
                  </div>
                </div>
                <div class="history-actions">
                  <el-button size="small" @click="viewAnalysisResult(history)">查看结果</el-button>
                  <el-button size="small" type="primary" @click="reanalyze(history)">重新分析</el-button>
                </div>
              </div>
            </div>
          </div>
        </div>
      </div>

      <!-- 右侧：分析结果与可视化 -->
      <div class="right-column">
        <!-- 分析结果 -->
        <div class="tech-card">
          <div class="card-header">
            <h3>分析结果</h3>
            <div class="card-actions">
              <el-select v-model="analysisType" size="small" style="width: 140px;">
                <el-option label="环境评估" value="environment" />
                <el-option label="生长状态" value="growth" />
                <el-option label="病害风险" value="disease" />
                <el-option label="水质分析" value="water" />
              </el-select>
            </div>
          </div>
          <div class="card-body">
            <div class="analysis-result">
              <div class="result-header">
                <div class="result-title">{{ currentAnalysis.title }}</div>
                <div class="result-score" :class="getScoreClass(currentAnalysis.score)">{{ currentAnalysis.score }}%</div>
              </div>
              <div class="result-content">
                <div class="result-summary">{{ currentAnalysis.summary }}</div>
                <div class="result-details">
                  <div class="detail-item">
                    <span class="detail-label">评估时间:</span>
                    <span class="detail-value">{{ currentAnalysis.analysisTime }}</span>
                  </div>
                  <div class="detail-item">
                    <span class="detail-label">数据源数量:</span>
                    <span class="detail-value">{{ currentAnalysis.dataSourceCount }}</span>
                  </div>
                  <div class="detail-item">
                    <span class="detail-label">分析耗时:</span>
                    <span class="detail-value">{{ currentAnalysis.duration }}ms</span>
                  </div>
                </div>
              </div>
              <div class="result-actions">
                <el-button size="small" @click="saveAnalysisResult">保存结果</el-button>
                <el-button size="small" type="success" @click="generateReport">生成报告</el-button>
              </div>
            </div>
          </div>
        </div>

        <!-- 数据可视化 -->
        <div class="tech-card">
          <div class="card-header">
            <h3>数据可视化</h3>
            <div class="card-actions">
              <el-button type="text" :icon="Refresh" @click="refreshVisualization">刷新</el-button>
            </div>
          </div>
          <div class="card-body">
            <div class="visualization-content">
              <div class="chart-container">
                <div class="chart-title">多源数据相关性分析</div>
                <div class="correlation-chart">
                  <div v-for="item in correlationData" :key="item.name" class="correlation-item">
                    <div class="correlation-label">{{ item.name }}</div>
                    <div class="correlation-bar">
                      <div class="correlation-fill" :style="{ width: item.value + '%', backgroundColor: item.color }"></div>
                    </div>
                    <div class="correlation-value">{{ item.value }}%</div>
                  </div>
                </div>
              </div>

              <div class="data-overview">
                <div class="overview-item">
                  <div class="overview-title">无人机遥感数据</div>
                  <div class="overview-value">{{ droneDataCount }}</div>
                </div>
                <div class="overview-item">
                  <div class="overview-title">水质传感器数据</div>
                  <div class="overview-value">{{ waterDataCount }}</div>
                </div>
                <div class="overview-item">
                  <div class="overview-title">视频监控数据</div>
                  <div class="overview-value">{{ videoDataCount }}</div>
                </div>
                <div class="overview-item">
                  <div class="overview-title">气象数据</div>
                  <div class="overview-value">{{ weatherDataCount }}</div>
                </div>
              </div>
            </div>
          </div>
        </div>

        <!-- 系统建议 -->
        <div class="tech-card">
          <div class="card-header">
            <h3>系统建议</h3>
            <div class="card-actions">
              <el-button type="danger" size="small" :icon="Warning" @click="viewAllSuggestions">查看全部</el-button>
            </div>
          </div>
          <div class="card-body">
            <div class="suggestion-list">
              <div v-for="suggestion in suggestions" :key="suggestion.id" class="suggestion-item" :class="suggestion.priority">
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
      <div class="panel-title">分析设置</div>
      <div class="panel-controls">
        <div class="control-group">
          <div class="control-label">分析精度</div>
          <el-slider v-model="analysisAccuracy" :min="50" :max="100" :step="5" show-input />
        </div>
        <div class="control-group">
          <div class="control-label">数据源权重</div>
          <el-select v-model="dataSourceWeight" size="small" style="width: 140px;">
            <el-option label="均衡" value="balanced" />
            <el-option label="偏向无人机" value="drone" />
            <el-option label="偏向传感器" value="sensor" />
            <el-option label="偏向视频" value="video" />
          </el-select>
        </div>
        <div class="control-group">
          <div class="control-label">自动分析</div>
          <el-switch v-model="autoAnalysis" active-text="开启" inactive-text="关闭" />
        </div>
        <div class="control-group">
          <div class="control-label">分析频率</div>
          <el-select v-model="analysisFrequency" size="small" style="width: 140px;">
            <el-option label="实时" value="realtime" />
            <el-option label="每小时" value="hourly" />
            <el-option label="每天" value="daily" />
            <el-option label="每周" value="weekly" />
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
const dataSourceSearch = ref('')
const dataSourceType = ref('all')
const analysisType = ref('environment')
const analysisAccuracy = ref(80)
const dataSourceWeight = ref('balanced')
const autoAnalysis = ref(true)
const analysisFrequency = ref('hourly')
const totalDataSources = ref(42)
const analysisCount = ref(156)
const accuracyRate = ref(92.5)
const responseTime = ref(250)
const droneDataCount = ref(128)
const waterDataCount = ref(256)
const videoDataCount = ref(89)
const weatherDataCount = ref(67)

// 数据源数据
const dataSources = reactive([
  { id: 'DS-001', name: '恒兴惠州无人机遥感', type: '无人机', status: '在线', updateTime: '2024-01-15 14:30', location: '恒兴惠州海域' },
  { id: 'DS-002', name: '太二河源水质传感器', type: '水质传感器', status: '在线', updateTime: '2024-01-15 14:25', location: '太二河源海域' },
  { id: 'DS-003', name: '恒兴南沙视频监控', type: '视频监控', status: '在线', updateTime: '2024-01-15 14:20', location: '恒兴南沙海域' },
  { id: 'DS-004', name: '太二河源气象站', type: '气象数据', status: '离线', updateTime: '2024-01-15 13:50', location: '太二河源海域' },
  { id: 'DS-005', name: '恒兴惠州水质传感器', type: '水质传感器', status: '在线', updateTime: '2024-01-15 14:15', location: '恒兴惠州海域' },
  { id: 'DS-006', name: '太二河源无人机遥感', type: '无人机', status: '在线', updateTime: '2024-01-15 14:10', location: '太二河源海域' }
])

// 分析历史
const analysisHistory = reactive([
  { id: 1, title: '恒兴惠州海域环境评估', status: '完成', analysisTime: '2024-01-15 14:30', dataSources: '无人机遥感,水质传感器', result: '环境良好' },
  { id: 2, title: '太二河源海域水质分析', status: '完成', analysisTime: '2024-01-15 14:20', dataSources: '水质传感器,气象数据', result: '水质正常' },
  { id: 3, title: '恒兴南沙海域生长状态评估', status: '进行中', analysisTime: '2024-01-15 14:10', dataSources: '视频监控,无人机遥感', result: '分析中' }
])

// 当前分析结果
const currentAnalysis = reactive({
  title: '恒兴惠州海域多模态综合分析',
  score: 92,
  summary: '恒兴惠州海域环境整体良好，水质指标正常，生长状态稳定，无明显病害风险。建议保持当前养殖密度，定期监测水质变化。',
  analysisTime: '2024-01-15 14:30',
  dataSourceCount: 4,
  duration: 250
})

// 相关性数据
const correlationData = reactive([
  { name: '无人机与水质', value: 85, color: '#00a8e8' },
  { name: '无人机与视频', value: 72, color: '#00ff88' },
  { name: '水质与气象', value: 68, color: '#ffaa00' },
  { name: '视频与气象', value: 54, color: '#ff4d4f' }
])

// 系统建议
const suggestions = reactive([
  { id: 1, title: '数据源优化', description: '建议增加太二河源海域的视频监控覆盖，提高数据采集密度', time: '2小时前', priority: 'high' },
  { id: 2, title: '分析频率调整', description: '恒兴惠州海域水质变化频繁，建议提高分析频率至每30分钟一次', time: '1天前', priority: 'medium' },
  { id: 3, title: '数据存储优化', description: '历史数据存储空间不足，建议清理3个月前的低价值数据', time: '3天前', priority: 'low' }
])

// 计算属性
const filteredDataSources = computed(() => {
  let result = dataSources
  if (dataSourceSearch.value) {
    result = result.filter(item =>
        item.name.toLowerCase().includes(dataSourceSearch.value.toLowerCase()) ||
        item.type.toLowerCase().includes(dataSourceSearch.value.toLowerCase())
    )
  }
  if (dataSourceType.value !== 'all') {
    const typeMap = {
      'drone': '无人机',
      'water': '水质传感器',
      'video': '视频监控',
      'weather': '气象数据'
    }
    result = result.filter(item => item.type === typeMap[dataSourceType.value])
  }
  return result
})

// 方法
const getStatusType = (status) => {
  const statusMap = {
    '在线': 'success',
    '离线': 'danger',
    '故障': 'warning'
  }
  return statusMap[status] || 'info'
}

const getScoreClass = (score) => {
  if (score >= 90) return 'high'
  if (score >= 70) return 'medium'
  return 'low'
}

const addDataSource = () => {
  ElMessageBox.prompt('请输入数据源名称', '添加数据源', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
  }).then(({ value }) => {
    if (value) {
      ElMessage.success(`已添加数据源: ${value}`)
    }
  })
}

const exportAnalysis = () => {
  ElMessage.success('分析结果导出成功')
}

const showSettings = () => {
  ElMessage.info('系统设置功能开发中...')
}

const refreshData = () => {
  ElMessage.success('数据已刷新')
}

const viewDataSource = (dataSource) => {
  ElMessage.info(`查看数据源详情: ${dataSource.name}`)
}

const analyzeDataSource = (dataSource) => {
  ElMessage.success(`开始分析数据源: ${dataSource.name}`)
}

const batchAnalyze = () => {
  ElMessage.success('批量分析已启动')
}

const exportDataSources = () => {
  ElMessage.success('数据源导出成功')
}

const shareDataSource = () => {
  ElMessage.success('数据源分享成功')
}

const refreshAnalysisHistory = () => {
  ElMessage.success('分析历史已刷新')
}

const viewAnalysisResult = (history) => {
  ElMessage.info(`查看分析结果: ${history.title}`)
}

const reanalyze = (history) => {
  ElMessage.success(`重新分析: ${history.title}`)
}

const saveAnalysisResult = () => {
  ElMessage.success('分析结果已保存')
}

const generateReport = () => {
  ElMessage.success('分析报告生成成功')
}

const refreshVisualization = () => {
  ElMessage.success('数据可视化已刷新')
}

const viewAllSuggestions = () => {
  ElMessage.info('查看全部系统建议')
}

const applySuggestion = (suggestion) => {
  ElMessage.success(`应用系统建议: ${suggestion.title}`)
}

const saveSettings = () => {
  ElMessage.success('分析设置已保存')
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

/* 分析统计卡片 */
.analysis-stat {
  background: linear-gradient(135deg, rgba(0, 168, 232, 0.25), rgba(0, 100, 200, 0.35));
}

/* 布局调整 */
.analysis-grid {
  display: grid;
  grid-template-columns: 2fr 1fr;
  gap: 20px;
  margin-bottom: 20px;
}

/* 数据源表格样式 */
.source-name {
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

.table-actions {
  display: flex;
  gap: 10px;
  margin-top: 20px;
  flex-wrap: wrap;
}

/* 分析历史样式 */
.analysis-history {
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
  font-size: 11px;
  padding: 2px 8px;
  border-radius: 3px;
  font-weight: 600;
}

.history-status.完成 {
  background: rgba(0, 255, 136, 0.2);
  color: #00ff88;
}

.history-status.进行中 {
  background: rgba(255, 170, 0, 0.2);
  color: #ffaa00;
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

/* 分析结果样式 */
.analysis-result {
  background: rgba(0, 30, 60, 0.4);
  border: 1px solid rgba(0, 150, 255, 0.2);
  border-radius: 8px;
  padding: 15px;
  transition: all 0.3s;
}

.analysis-result:hover {
  transform: translateY(-2px);
  border-color: rgba(0, 200, 255, 0.4);
}

.result-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 15px;
}

.result-title {
  color: #e0f7ff;
  font-size: 16px;
  font-weight: 600;
}

.result-score {
  font-size: 14px;
  padding: 4px 12px;
  border-radius: 12px;
  font-weight: 600;
}

.result-score.high {
  background: rgba(0, 255, 136, 0.2);
  color: #00ff88;
}

.result-score.medium {
  background: rgba(255, 170, 0, 0.2);
  color: #ffaa00;
}

.result-score.low {
  background: rgba(255, 77, 79, 0.2);
  color: #ff4d4f;
}

.result-summary {
  color: #a0d0ff;
  font-size: 13px;
  line-height: 1.4;
  margin-bottom: 15px;
}

.result-details {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(120px, 1fr));
  gap: 10px;
  margin-bottom: 15px;
}

.result-details .detail-item {
  display: flex;
  flex-direction: column;
}

.result-details .detail-label {
  color: rgba(160, 208, 255, 0.6);
  font-size: 11px;
  margin-bottom: 2px;
}

.result-details .detail-value {
  color: #a0d0ff;
  font-size: 12px;
  font-weight: 600;
}

.result-actions {
  display: flex;
  gap: 10px;
  justify-content: flex-end;
}

/* 数据可视化样式 */
.visualization-content {
  display: flex;
  flex-direction: column;
  gap: 20px;
}

.chart-container {
  text-align: center;
}

.chart-title {
  color: #e0f7ff;
  font-size: 14px;
  font-weight: 600;
  margin-bottom: 15px;
}

.correlation-chart {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.correlation-item {
  display: flex;
  align-items: center;
  gap: 10px;
}

.correlation-label {
  color: #a0d0ff;
  font-size: 12px;
  width: 100px;
  text-align: left;
}

.correlation-bar {
  flex: 1;
  height: 8px;
  background: rgba(0, 40, 80, 0.4);
  border-radius: 4px;
  overflow: hidden;
}

.correlation-fill {
  height: 100%;
  border-radius: 4px;
  transition: width 1s ease;
}

.correlation-value {
  color: #00ffff;
  font-size: 12px;
  font-weight: 600;
  width: 50px;
  text-align: right;
}

.data-overview {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 12px;
}

.overview-item {
  background: rgba(0, 40, 80, 0.4);
  border: 1px solid rgba(0, 150, 255, 0.2);
  border-radius: 8px;
  padding: 12px;
  text-align: center;
}

.overview-title {
  color: rgba(160, 208, 255, 0.8);
  font-size: 11px;
  margin-bottom: 6px;
}

.overview-value {
  color: #00ffff;
  font-size: 16px;
  font-weight: 700;
}

/* 系统建议样式 */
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
  color: rgba(160, 208, 255, 0.5);
  font-size: 10px;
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
  .analysis-grid {
    grid-template-columns: 1fr;
  }

  .data-overview {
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

  .data-overview {
    grid-template-columns: repeat(2, 1fr);
  }

  .panel-controls {
    grid-template-columns: 1fr;
  }
}
</style>