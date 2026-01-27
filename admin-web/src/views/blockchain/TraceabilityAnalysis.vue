<!-- src/views/blockchain/TraceabilityAnalysis.vue -->
<template>
  <div class="page-container">
    <!-- 页面标题 -->
    <div class="page-header">
      <div class="header-content">
        <h1 class="page-title">溯源数据分析</h1>
        <p class="page-subtitle">基于区块链的溯源数据分析与可视化</p>
      </div>
      <div class="header-actions">
        <el-button type="primary" :icon="Plus" @click="addAnalysis">添加分析</el-button>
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

    <!-- 数据分析概览 -->
    <div class="stats-grid">
      <div class="stat-item analysis-stat">
        <div class="stat-icon">📊</div>
        <div class="stat-value">{{ totalAnalyses }}</div>
        <div class="stat-label">分析次数</div>
        <div class="stat-trend positive">+15</div>
      </div>
      <div class="stat-item analysis-stat">
        <div class="stat-icon">📈</div>
        <div class="stat-value">{{ totalProducts }}</div>
        <div class="stat-label">分析产品数</div>
        <div class="stat-trend positive">+25</div>
      </div>
      <div class="stat-item analysis-stat">
        <div class="stat-icon">📋</div>
        <div class="stat-value">{{ totalInsights }}</div>
        <div class="stat-label">发现洞察</div>
        <div class="stat-trend positive">+8</div>
      </div>
      <div class="stat-item analysis-stat">
        <div class="stat-value">{{ totalReports }}</div>
        <div class="stat-label">生成报告</div>
        <div class="stat-trend positive">+12</div>
      </div>
    </div>

    <!-- 主要内容区域 -->
    <div class="content-grid analysis-grid">
      <!-- 左侧：数据分析 -->
      <div class="left-column">
        <div class="tech-card">
          <div class="card-header">
            <h3>数据分析</h3>
            <div class="card-actions">
              <el-input v-model="analysisSearch" placeholder="搜索分析..." size="small" style="width: 180px;" clearable>
                <template #prefix>
                  <el-icon><Search /></el-icon>
                </template>
              </el-input>
              <el-select v-model="analysisType" size="small" style="width: 120px;">
                <el-option label="全部类型" value="all" />
                <el-option label="产品分析" value="product" />
                <el-option label="供应链分析" value="supply" />
                <el-option label="质量分析" value="quality" />
              </el-select>
            </div>
          </div>
          <div class="card-body">
            <div class="analysis-table">
              <el-table :data="filteredAnalyses" class="data-table" style="width: 100%" stripe>
                <el-table-column type="selection" width="55" />
                <el-table-column prop="id" label="分析ID" width="150" />
                <el-table-column prop="name" label="分析名称" width="200">
                  <template #default="scope">
                    <div class="analysis-info">
                      <div class="analysis-name">{{ scope.row.name }}</div>
                      <div class="analysis-type">{{ scope.row.type }}</div>
                    </div>
                  </template>
                </el-table-column>
                <el-table-column prop="productCount" label="产品数" width="100" />
                <el-table-column prop="dataCount" label="数据量" width="120" />
                <el-table-column prop="status" label="状态" width="100">
                  <template #default="scope">
                    <el-tag :type="getStatusType(scope.row.status)">{{ scope.row.status }}</el-tag>
                  </template>
                </el-table-column>
                <el-table-column prop="analysisDate" label="分析日期" width="150" />
                <el-table-column label="操作" width="150" fixed="right">
                  <template #default="scope">
                    <el-button size="small" @click="viewAnalysis(scope.row)">详情</el-button>
                    <el-button size="small" type="primary" @click="runAnalysis(scope.row)">运行</el-button>
                  </template>
                </el-table-column>
              </el-table>
            </div>

            <div class="table-actions">
              <el-button type="primary" :icon="Plus" @click="batchAnalyze">批量分析</el-button>
              <el-button type="success" :icon="Download" @click="exportAnalyses">导出分析</el-button>
              <el-button type="warning" :icon="Share" @click="shareAnalysis">分享</el-button>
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
                  <div class="history-title">{{ history.analysisName }}</div>
                  <div class="history-status">{{ history.status }}</div>
                </div>
                <div class="history-content">
                  <div class="history-desc">{{ history.description }}</div>
                  <div class="history-meta">
                    <span class="history-analysisId">{{ history.analysisId }}</span>
                    <span class="history-date">{{ history.analysisDate }}</span>
                    <span class="history-duration">耗时: {{ history.duration }}</span>
                  </div>
                </div>
                <div class="history-actions">
                  <el-button size="small" @click="viewAnalysisHistory(history)">查看</el-button>
                  <el-button size="small" type="primary" @click="repeatAnalysis(history)">重复</el-button>
                </div>
              </div>
            </div>
          </div>
        </div>
      </div>

      <!-- 右侧：分析详情与可视化 -->
      <div class="right-column">
        <!-- 分析详情 -->
        <div class="tech-card">
          <div class="card-header">
            <h3>分析详情</h3>
            <div class="card-actions">
              <el-input v-model="analysisIdInput" placeholder="输入分析ID..." size="small" style="width: 200px;" clearable>
                <template #append>
                  <el-button @click="searchAnalysis">查询</el-button>
                </template>
              </el-input>
            </div>
          </div>
          <div class="card-body">
            <div class="analysis-detail" v-if="selectedAnalysis">
              <div class="detail-header">
                <div class="detail-title">{{ selectedAnalysis.name }}</div>
                <div class="detail-id">{{ selectedAnalysis.id }}</div>
              </div>
              <div class="detail-content">
                <div class="detail-item">
                  <div class="detail-label">分析类型</div>
                  <div class="detail-value">{{ selectedAnalysis.type }}</div>
                </div>
                <div class="detail-item">
                  <div class="detail-label">产品数</div>
                  <div class="detail-value">{{ selectedAnalysis.productCount }}</div>
                </div>
                <div class="detail-item">
                  <div class="detail-label">数据量</div>
                  <div class="detail-value">{{ selectedAnalysis.dataCount }}</div>
                </div>
                <div class="detail-item">
                  <div class="detail-label">状态</div>
                  <div class="detail-value">{{ selectedAnalysis.status }}</div>
                </div>
                <div class="detail-item">
                  <div class="detail-label">分析日期</div>
                  <div class="detail-value">{{ selectedAnalysis.analysisDate }}</div>
                </div>
              </div>
              <div class="detail-actions">
                <el-button type="primary" @click="generateReport(selectedAnalysis)">生成报告</el-button>
              </div>
            </div>
            <div class="no-data" v-else>
              请选择一个分析或输入分析ID进行查询
            </div>
          </div>
        </div>

        <!-- 数据可视化 -->
        <div class="tech-card">
          <div class="card-header">
            <h3>数据可视化</h3>
            <div class="card-actions">
              <el-select v-model="visualType" size="small" style="width: 120px;">
                <el-option label="趋势图" value="trend" />
                <el-option label="分布图" value="distribution" />
                <el-option label="关联图" value="correlation" />
              </el-select>
              <el-button type="text" :icon="Refresh" @click="refreshVisualization">刷新</el-button>
            </div>
          </div>
          <div class="card-body">
            <div class="visualization">
              <div class="chart-container">
                <div class="chart-title">产品溯源趋势</div>
                <div class="chart-placeholder">
                  <div class="chart-bar">
                    <div class="bar-item" style="height: 70%;">
                      <div class="bar-label">1月</div>
                      <div class="bar-value">70</div>
                    </div>
                    <div class="bar-item" style="height: 85%;">
                      <div class="bar-label">2月</div>
                      <div class="bar-value">85</div>
                    </div>
                    <div class="bar-item" style="height: 60%;">
                      <div class="bar-label">3月</div>
                      <div class="bar-value">60</div>
                    </div>
                    <div class="bar-item" style="height: 90%;">
                      <div class="bar-label">4月</div>
                      <div class="bar-value">90</div>
                    </div>
                    <div class="bar-item" style="height: 75%;">
                      <div class="bar-label">5月</div>
                      <div class="bar-value">75</div>
                    </div>
                  </div>
                </div>
              </div>

              <div class="chart-container">
                <div class="chart-title">产品类型分布</div>
                <div class="chart-placeholder">
                  <div class="pie-chart">
                    <div class="pie-sector" style="--percentage: 40%; --color: #00a8e6;"></div>
                    <div class="pie-sector" style="--percentage: 25%; --color: #00ffff;"></div>
                    <div class="pie-sector" style="--percentage: 20%; --color: #00ff88;"></div>
                    <div class="pie-sector" style="--percentage: 15%; --color: #ff8800;"></div>
                    <div class="pie-center">
                      <div class="pie-label">总计</div>
                      <div class="pie-value">245</div>
                    </div>
                  </div>
                </div>
              </div>
            </div>
          </div>
        </div>

        <!-- 分析模板 -->
        <div class="tech-card">
          <div class="card-header">
            <h3>分析模板</h3>
            <div class="card-actions">
              <el-button type="text" :icon="Plus" @click="addTemplate">添加</el-button>
            </div>
          </div>
          <div class="card-body">
            <div class="template-list">
              <div v-for="template in templates" :key="template.id" class="template-item">
                <div class="template-info">
                  <div class="template-name">{{ template.name }}</div>
                  <div class="template-type">{{ template.type }}</div>
                  <div class="template-description">{{ template.description }}</div>
                </div>
                <div class="template-actions">
                  <el-button size="small" @click="viewTemplate(template)">查看</el-button>
                  <el-button size="small" type="primary" @click="useTemplate(template)">使用</el-button>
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
          <el-select v-model="analysisPrecision" size="small" style="width: 140px;">
            <el-option label="高" value="high" />
            <el-option label="中" value="medium" />
            <el-option label="低" value="low" />
          </el-select>
        </div>
        <div class="control-group">
          <div class="control-label">分析类型</div>
          <el-select v-model="analysisTypeControl" size="small" style="width: 140px;">
            <el-option label="实时分析" value="realtime" />
            <el-option label="批量分析" value="batch" />
            <el-option label="预测分析" value="predictive" />
          </el-select>
        </div>
        <div class="control-group">
          <div class="control-label">自动分析</div>
          <el-switch v-model="autoAnalysis" active-text="开启" inactive-text="关闭" />
        </div>
        <div class="control-group">
          <div class="control-label">数据可视化</div>
          <el-switch v-model="dataVisualization" active-text="开启" inactive-text="关闭" />
        </div>
        <el-button type="primary" :icon="Setting" @click="saveSettings">保存设置</el-button>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted, onUnmounted } from 'vue'
import {
  Plus, Download, Setting, Refresh, Search, Share
} from '@element-plus/icons-vue'
import { ElMessage, ElMessageBox } from 'element-plus'

// 数据
const analysisSearch = ref('')
const analysisType = ref('all')
const analysisIdInput = ref('')
const visualType = ref('trend')
const analysisPrecision = ref('high')
const analysisTypeControl = ref('realtime')
const autoAnalysis = ref(false)
const dataVisualization = ref(true)
const totalAnalyses = ref(45)
const totalProducts = ref(245)
const totalInsights = ref(32)
const totalReports = ref(28)
const selectedAnalysis = ref(null)

// 分析数据
const analyses = reactive([
  { id: 'A-001', name: '草鱼溯源分析', type: '产品分析', productCount: 50, dataCount: '10,000', status: '已完成', analysisDate: '2024-01-01' },
  { id: 'A-002', name: '罗非鱼溯源分析', type: '产品分析', productCount: 45, dataCount: '9,000', status: '已完成', analysisDate: '2024-01-02' },
  { id: 'A-003', name: '供应链溯源分析', type: '供应链分析', productCount: 120, dataCount: '25,000', status: '已完成', analysisDate: '2024-01-03' },
  { id: 'A-004', name: '质量溯源分析', type: '质量分析', productCount: 80, dataCount: '15,000', status: '进行中', analysisDate: '2024-01-04' },
  { id: 'A-005', name: '南美白对虾溯源分析', type: '产品分析', productCount: 30, dataCount: '6,000', status: '待处理', analysisDate: '' },
  { id: 'A-006', name: '综合溯源分析', type: '产品分析', productCount: 245, dataCount: '50,000', status: '待处理', analysisDate: '' }
])

// 分析历史
const analysisHistory = reactive([
  { id: 1, analysisName: '草鱼溯源分析', analysisId: 'A-001', description: '完成草鱼全链路溯源分析，发现3个改进点', analysisDate: '2024-01-01', duration: '2分钟', status: '已完成' },
  { id: 2, analysisName: '罗非鱼溯源分析', analysisId: 'A-002', description: '完成罗非鱼全链路溯源分析，发现2个改进点', analysisDate: '2024-01-02', duration: '1.5分钟', status: '已完成' },
  { id: 3, analysisName: '供应链溯源分析', analysisId: 'A-003', description: '完成供应链全链路溯源分析，发现5个改进点', analysisDate: '2024-01-03', duration: '3分钟', status: '已完成' }
])

// 分析模板
const templates = reactive([
  { id: 1, name: '产品基础分析', type: '产品分析', description: '分析产品基础溯源数据的模板' },
  { id: 2, name: '供应链深度分析', type: '供应链分析', description: '分析供应链全链路溯源数据的模板' },
  { id: 3, name: '质量风险分析', type: '质量分析', description: '分析产品质量溯源数据的模板' }
])

// 计算属性
const filteredAnalyses = computed(() => {
  let result = analyses
  if (analysisSearch.value) {
    result = result.filter(item =>
        item.name.toLowerCase().includes(analysisSearch.value.toLowerCase()) ||
        item.id.toLowerCase().includes(analysisSearch.value.toLowerCase())
    )
  }
  if (analysisType.value !== 'all') {
    const typeMap = {
      'product': '产品分析',
      'supply': '供应链分析',
      'quality': '质量分析'
    }
    result = result.filter(item => item.type === typeMap[analysisType.value])
  }
  return result
})

// 方法
const getStatusType = (status) => {
  const statusMap = {
    '已完成': 'success',
    '进行中': 'warning',
    '待处理': 'info'
  }
  return statusMap[status] || 'info'
}

const addAnalysis = () => {
  ElMessageBox.prompt('请输入分析名称', '添加分析', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
  }).then(({ value }) => {
    if (value) {
      ElMessage.success(`已添加分析: ${value}`)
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

const viewAnalysis = (analysis) => {
  selectedAnalysis.value = analysis
  ElMessage.info(`查看分析详情: ${analysis.name}`)
}

const runAnalysis = (analysis) => {
  ElMessage.success(`开始分析: ${analysis.name}`)
}

const batchAnalyze = () => {
  ElMessage.success('批量分析已启动')
}

const exportAnalyses = () => {
  ElMessage.success('分析数据导出成功')
}

const shareAnalysis = () => {
  ElMessage.success('分析数据分享成功')
}

const refreshAnalysisHistory = () => {
  ElMessage.success('分析历史已刷新')
}

const viewAnalysisHistory = (history) => {
  ElMessage.info(`查看分析历史: ${history.analysisName}`)
}

const repeatAnalysis = (history) => {
  ElMessage.success(`重复分析: ${history.analysisName}`)
}

const searchAnalysis = () => {
  if (analysisIdInput.value) {
    const analysis = analyses.find(a => a.id === analysisIdInput.value)
    if (analysis) {
      selectedAnalysis.value = analysis
      ElMessage.success(`找到分析: ${analysis.name}`)
    } else {
      ElMessage.warning('未找到分析')
    }
  }
}

const generateReport = (analysis) => {
  ElMessage.success(`生成报告: ${analysis.name}`)
}

const refreshVisualization = () => {
  ElMessage.success('可视化已刷新')
}

const addTemplate = () => {
  ElMessageBox.prompt('请输入模板名称', '添加模板', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
  }).then(({ value }) => {
    if (value) {
      ElMessage.success(`已添加模板: ${value}`)
    }
  })
}

const viewTemplate = (template) => {
  ElMessage.info(`查看模板: ${template.name}`)
}

const useTemplate = (template) => {
  ElMessage.success(`使用模板: ${template.name}`)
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

/* 数据分析概览卡片 */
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

/* 分析表格样式 */
.analysis-info {
  line-height: 1.4;
}

.analysis-name {
  color: #e0f7ff;
  font-weight: 500;
}

.analysis-type {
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

/* 分析详情样式 */
.analysis-detail {
  background: rgba(0, 30, 60, 0.4);
  border: 1px solid rgba(0, 150, 255, 0.2);
  border-radius: 8px;
  padding: 15px;
}

.detail-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 15px;
}

.detail-title {
  color: #e0f7ff;
  font-size: 16px;
  font-weight: 600;
}

.detail-id {
  color: rgba(160, 208, 255, 0.6);
  font-size: 12px;
}

.detail-content {
  display: flex;
  flex-direction: column;
  gap: 10px;
  margin-bottom: 15px;
}

.detail-item {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.detail-label {
  color: rgba(160, 208, 255, 0.7);
  font-size: 12px;
}

.detail-value {
  color: #00ffff;
  font-size: 12px;
  font-weight: 600;
}

.detail-actions {
  display: flex;
  justify-content: center;
}

.no-data {
  text-align: center;
  color: rgba(160, 208, 255, 0.5);
  padding: 40px 0;
}

/* 数据可视化样式 */
.visualization {
  display: flex;
  flex-direction: column;
  gap: 20px;
}

.chart-container {
  background: rgba(0, 30, 60, 0.4);
  border: 1px solid rgba(0, 150, 255, 0.2);
  border-radius: 8px;
  padding: 15px;
}

.chart-title {
  color: #e0f7ff;
  font-size: 14px;
  font-weight: 600;
  margin-bottom: 15px;
  text-align: center;
}

.chart-placeholder {
  height: 200px;
  display: flex;
  align-items: center;
  justify-content: center;
}

/* 柱状图样式 */
.chart-bar {
  display: flex;
  gap: 10px;
  align-items: flex-end;
  height: 180px;
  width: 100%;
  padding: 0 20px;
}

.bar-item {
  flex: 1;
  display: flex;
  flex-direction: column;
  align-items: center;
  height: 100%;
}

.bar-item::before {
  content: '';
  width: 100%;
  background: linear-gradient(to top, rgba(0, 168, 232, 0.8), rgba(0, 168, 232, 0.3));
  border-radius: 4px 4px 0 0;
  transition: all 0.3s;
}

.bar-item:hover::before {
  background: linear-gradient(to top, rgba(0, 200, 255, 0.8), rgba(0, 200, 255, 0.3));
}

.bar-label {
  color: rgba(160, 208, 255, 0.7);
  font-size: 11px;
  margin-top: 5px;
}

.bar-value {
  color: #00ffff;
  font-size: 11px;
  font-weight: 600;
  margin-top: 2px;
}

/* 饼图样式 */
.pie-chart {
  position: relative;
  width: 180px;
  height: 180px;
  border-radius: 50%;
  background: conic-gradient(
    var(--color) calc(var(--percentage) * 3.6deg),
    transparent calc(var(--percentage) * 3.6deg)
  );
}

.pie-center {
  position: absolute;
  top: 50%;
  left: 50%;
  transform: translate(-50%, -50%);
  width: 80px;
  height: 80px;
  border-radius: 50%;
  background: rgba(0, 30, 60, 0.8);
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
}

.pie-label {
  color: rgba(160, 208, 255, 0.7);
  font-size: 11px;
}

.pie-value {
  color: #00ffff;
  font-size: 14px;
  font-weight: 600;
}

/* 分析模板样式 */
.template-list {
  display: flex;
  flex-direction: column;
  gap: 10px;
}

.template-item {
  background: rgba(0, 30, 60, 0.4);
  border: 1px solid rgba(0, 150, 255, 0.2);
  border-radius: 8px;
  padding: 12px;
  display: flex;
  justify-content: space-between;
  align-items: flex-start;
  transition: all 0.3s;
}

.template-item:hover {
  background: rgba(0, 168, 232, 0.1);
}

.template-info {
  flex: 1;
}

.template-name {
  color: #e0f7ff;
  font-size: 13px;
  font-weight: 600;
  margin-bottom: 3px;
}

.template-type {
  color: rgba(160, 208, 255, 0.6);
  font-size: 11px;
  margin-bottom: 3px;
}

.template-description {
  color: rgba(160, 208, 255, 0.7);
  font-size: 11px;
  line-height: 1.4;
}

.template-actions {
  flex-shrink: 0;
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