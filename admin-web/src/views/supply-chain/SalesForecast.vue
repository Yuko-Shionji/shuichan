<!-- src/views/supply-chain/SalesForecast.vue -->
<template>
  <div class="page-container">
    <!-- 页面标题 -->
    <div class="page-header">
      <div class="header-content">
        <h1 class="page-title">产品销售预测</h1>
        <p class="page-subtitle">基于AI算法的销售趋势分析与预测，优化生产计划</p>
      </div>
      <div class="header-actions">
        <el-button type="primary" :icon="Plus" @click="addForecast">添加预测</el-button>
        <el-button type="success" :icon="Download" @click="exportForecast">导出预测</el-button>
        <el-button type="warning" :icon="Setting" @click="showSettings">设置</el-button>
        <el-button type="info" :icon="Refresh" @click="refreshData">刷新</el-button>
      </div>
    </div>

 
    <!-- 销售概览 -->
    <div class="stats-grid">
      <div class="stat-item sales-stat">
        <div class="stat-icon">📈</div>
        <div class="stat-value">{{ totalSales }}</div>
        <div class="stat-label">总销售额</div>
        <div class="stat-trend positive">+15.2%</div>
      </div>
      <div class="stat-item sales-stat">
        <div class="stat-icon">📊</div>
        <div class="stat-value">{{ totalVolume }}</div>
        <div class="stat-label">总销售数量</div>
        <div class="stat-trend positive">+12.8%</div>
      </div>
      <div class="stat-item sales-stat">
        <div class="stat-icon">🎯</div>
        <div class="stat-value">{{ forecastAccuracy }}%</div>
        <div class="stat-label">预测准确率</div>
        <div class="stat-trend positive">+3.5%</div>
      </div>
      <div class="stat-item sales-stat">
        <div class="stat-icon">💰</div>
        <div class="stat-value">{{ expectedSales }}</div>
        <div class="stat-label">预计本月销售额</div>
        <div class="stat-trend positive">+20.5%</div>
      </div>
    </div>

    <!-- 主要内容区域 -->
    <div class="content-grid forecast-grid">
      <!-- 左侧：销售预测 -->
      <div class="left-column">
        <div class="tech-card">
          <div class="card-header">
            <h3>销售预测</h3>
            <div class="card-actions">
              <el-select v-model="forecastPeriod" size="small" style="width: 120px;">
                <el-option label="7天" value="7d" />
                <el-option label="30天" value="30d" />
                <el-option label="90天" value="90d" />
              </el-select>
              <el-select v-model="productType" size="small" style="width: 120px;">
                <el-option label="全部产品" value="all" />
                <el-option label="草鱼" value="grass" />
                <el-option label="罗非鱼" value="tilapia" />
                <el-option label="南美白对虾" value="shrimp" />
              </el-select>
            </div>
          </div>
          <div class="card-body">
            <div class="forecast-table">
              <el-table :data="filteredForecasts" class="data-table" style="width: 100%" stripe>
                <el-table-column type="selection" width="55" />
                <el-table-column prop="id" label="预测ID" width="120" />
                <el-table-column prop="productName" label="产品名称" width="200">
                  <template #default="scope">
                    <div class="product-name">
                      <div class="name-text">{{ scope.row.productName }}</div>
                      <div class="name-category">{{ scope.row.category }}</div>
                    </div>
                  </template>
                </el-table-column>
                <el-table-column prop="forecastVolume" label="预测销量" width="120" />
                <el-table-column prop="forecastPrice" label="预测价格" width="120" />
                <el-table-column prop="forecastRevenue" label="预测收入" width="120" />
                <el-table-column prop="confidence" label="置信度" width="100">
                  <template #default="scope">
                    <div class="confidence-bar">
                      <div class="bar-container">
                        <div class="bar-fill" :style="{ width: scope.row.confidence + '%' }"></div>
                      </div>
                      <span class="bar-value">{{ scope.row.confidence }}%</span>
                    </div>
                  </template>
                </el-table-column>
                <el-table-column prop="forecastDate" label="预测日期" width="150" />
                <el-table-column label="操作" width="150" fixed="right">
                  <template #default="scope">
                    <el-button size="small" @click="viewForecast(scope.row)">详情</el-button>
                    <el-button size="small" type="primary" @click="adjustForecast(scope.row)">调整</el-button>
                  </template>
                </el-table-column>
              </el-table>
            </div>

            <div class="table-actions">
              <el-button type="primary" :icon="Plus" @click="batchAdjust">批量调整</el-button>
              <el-button type="success" :icon="Download" @click="exportForecasts">导出预测</el-button>
              <el-button type="warning" :icon="Share" @click="shareForecast">分享</el-button>
            </div>
          </div>
        </div>

        <!-- 销售历史 -->
        <div class="tech-card">
          <div class="card-header">
            <h3>销售历史</h3>
            <div class="card-actions">
              <el-button type="text" :icon="Refresh" @click="refreshSalesHistory">刷新</el-button>
            </div>
          </div>
          <div class="card-body">
            <div class="sales-history">
              <div v-for="history in salesHistory" :key="history.id" class="history-item">
                <div class="history-header">
                  <div class="history-title">{{ history.productName }}</div>
                  <div class="history-status" :class="history.status">{{ history.status }}</div>
                </div>
                <div class="history-details">
                  <div class="detail-item">
                    <span class="detail-label">销售数量:</span>
                    <span class="detail-value">{{ history.volume }} {{ history.unit }}</span>
                  </div>
                  <div class="detail-item">
                    <span class="detail-label">销售价格:</span>
                    <span class="detail-value">{{ history.price }}元/{{ history.unit }}</span>
                  </div>
                  <div class="detail-item">
                    <span class="detail-label">销售金额:</span>
                    <span class="detail-value">{{ history.revenue }}元</span>
                  </div>
                  <div class="detail-item">
                    <span class="detail-label">销售日期:</span>
                    <span class="detail-value">{{ history.saleDate }}</span>
                  </div>
                </div>
                <div class="history-actions">
                  <el-button size="small" @click="viewSalesDetail(history)">查看</el-button>
                  <el-button size="small" type="primary" @click="analyzeSales(history)">分析</el-button>
                </div>
              </div>
            </div>
          </div>
        </div>
      </div>

      <!-- 右侧：销售趋势与市场分析 -->
      <div class="right-column">
        <!-- 销售趋势 -->
        <div class="tech-card">
          <div class="card-header">
            <h3>销售趋势</h3>
            <div class="card-actions">
              <el-select v-model="trendPeriod" size="small" style="width: 120px;">
                <el-option label="7天" value="7d" />
                <el-option label="30天" value="30d" />
                <el-option label="90天" value="90d" />
              </el-select>
            </div>
          </div>
          <div class="card-body">
            <div class="sales-trends">
              <div class="trend-item">
                <div class="trend-label">草鱼销售趋势</div>
                <div class="trend-chart">
                  <div class="chart-bars">
                    <div v-for="item in grassCarpSales" :key="item.date" class="bar-item">
                      <div class="bar-label">{{ item.date }}</div>
                      <div class="bar-container">
                        <div class="bar-fill" :style="{ width: item.volume + '%' }"></div>
                      </div>
                      <div class="bar-value">{{ item.volume }}kg</div>
                    </div>
                  </div>
                </div>
              </div>
              <div class="trend-item">
                <div class="trend-label">罗非鱼销售趋势</div>
                <div class="trend-chart">
                  <div class="chart-bars">
                    <div v-for="item in tilapiaSales" :key="item.date" class="bar-item">
                      <div class="bar-label">{{ item.date }}</div>
                      <div class="bar-container">
                        <div class="bar-fill" :style="{ width: item.volume + '%' }"></div>
                      </div>
                      <div class="bar-value">{{ item.volume }}kg</div>
                    </div>
                  </div>
                </div>
              </div>
            </div>
          </div>
        </div>

        <!-- 市场分析 -->
        <div class="tech-card">
          <div class="card-header">
            <h3>市场分析</h3>
            <div class="card-actions">
              <el-button type="text" :icon="Refresh" @click="refreshMarketAnalysis">刷新</el-button>
            </div>
          </div>
          <div class="card-body">
            <div class="market-analysis">
              <div class="market-trends">
                <div class="trend-item">
                  <div class="trend-label">价格趋势</div>
                  <div class="price-trends">
                    <div v-for="item in priceTrends" :key="item.product" class="price-item">
                      <div class="price-label">{{ item.product }}</div>
                      <div class="price-change" :class="item.change > 0 ? 'positive' : 'negative'">
                        {{ item.change > 0 ? '+' : '' }}{{ item.change }}%
                      </div>
                    </div>
                  </div>
                </div>
              </div>
              <div class="market-opportunities">
                <div class="opportunity-item">
                  <div class="opportunity-title">市场机会</div>
                  <div class="opportunity-content">
                    <p>1. 春节期间水产品需求预计增长30%</p>
                    <p>2. 有机水产品市场份额持续扩大</p>
                    <p>3. 电商渠道销售增长迅速，建议加强线上推广</p>
                  </div>
                </div>
              </div>
            </div>
          </div>
        </div>

        <!-- 销售建议 -->
        <div class="tech-card">
          <div class="card-header">
            <h3>销售建议</h3>
            <div class="card-actions">
              <el-button type="primary" size="small" :icon="Plus" @click="addSuggestion">添加</el-button>
            </div>
          </div>
          <div class="card-body">
            <div class="suggestion-list">
              <div v-for="suggestion in salesSuggestions" :key="suggestion.id" class="suggestion-item" :class="suggestion.priority">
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
      <div class="panel-title">预测设置</div>
      <div class="panel-controls">
        <div class="control-group">
          <div class="control-label">预测算法</div>
          <el-select v-model="forecastAlgorithm" size="small" style="width: 140px;">
            <el-option label="ARIMA" value="arima" />
            <el-option label="LSTM" value="lstm" />
            <el-option label="Prophet" value="prophet" />
          </el-select>
        </div>
        <div class="control-group">
          <div class="control-label">历史数据周期</div>
          <el-select v-model="historyPeriod" size="small" style="width: 140px;">
            <el-option label="3个月" value="3m" />
            <el-option label="6个月" value="6m" />
            <el-option label="12个月" value="12m" />
          </el-select>
        </div>
        <div class="control-group">
          <div class="control-label">预测精度</div>
          <el-select v-model="forecastPrecision" size="small" style="width: 140px;">
            <el-option label="高" value="high" />
            <el-option label="中" value="medium" />
            <el-option label="低" value="low" />
          </el-select>
        </div>
        <div class="control-group">
          <div class="control-label">自动更新</div>
          <el-switch v-model="autoUpdate" active-text="开启" inactive-text="关闭" />
        </div>
        <el-button type="primary" :icon="Setting" @click="saveSettings">保存设置</el-button>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted, onUnmounted } from 'vue'
import {
  Plus, Download, Setting, Refresh, Share,
  Warning, WarningFilled, InfoFilled
} from '@element-plus/icons-vue'
import { ElMessage, ElMessageBox } from 'element-plus'

// 数据
const forecastPeriod = ref('30d')
const productType = ref('all')
const trendPeriod = ref('30d')
const forecastAlgorithm = ref('lstm')
const historyPeriod = ref('6m')
const forecastPrecision = ref('high')
const autoUpdate = ref(true)
const totalSales = ref('125.6万元')
const totalVolume = ref('125000kg')
const forecastAccuracy = ref(85.2)
const expectedSales = ref('150.8万元')

// 销售预测数据
const forecasts = reactive([
  { id: 'F-001', productName: '草鱼', category: '淡水鱼', forecastVolume: '5000kg', forecastPrice: '18元/kg', forecastRevenue: '9万元', confidence: 90, forecastDate: '2024-01-01' },
  { id: 'F-002', productName: '罗非鱼', category: '淡水鱼', forecastVolume: '8000kg', forecastPrice: '12元/kg', forecastRevenue: '9.6万元', confidence: 85, forecastDate: '2024-01-01' },
  { id: 'F-003', productName: '南美白对虾', category: '虾类', forecastVolume: '3000kg', forecastPrice: '40元/kg', forecastRevenue: '12万元', confidence: 80, forecastDate: '2024-01-01' },
  { id: 'F-004', productName: '鲈鱼', category: '淡水鱼', forecastVolume: '4000kg', forecastPrice: '30元/kg', forecastRevenue: '12万元', confidence: 75, forecastDate: '2024-01-01' },
  { id: 'F-005', productName: '鲤鱼', category: '淡水鱼', forecastVolume: '6000kg', forecastPrice: '15元/kg', forecastRevenue: '9万元', confidence: 70, forecastDate: '2024-01-01' },
  { id: 'F-006', productName: '泥鳅', category: '特种水产', forecastVolume: '2000kg', forecastPrice: '50元/kg', forecastRevenue: '10万元', confidence: 65, forecastDate: '2024-01-01' }
])

// 销售历史
const salesHistory = reactive([
  { id: 1, productName: '草鱼', volume: 5000, unit: 'kg', price: 18, revenue: 90000, saleDate: '2024-01-01', status: '已完成' },
  { id: 2, productName: '罗非鱼', volume: 8000, unit: 'kg', price: 12, revenue: 96000, saleDate: '2024-01-02', status: '已完成' },
  { id: 3, productName: '南美白对虾', volume: 3000, unit: 'kg', price: 40, revenue: 120000, saleDate: '2024-01-03', status: '已完成' }
])

// 草鱼销售趋势
const grassCarpSales = reactive([
  { date: '1/1', volume: 5000 },
  { date: '1/2', volume: 5200 },
  { date: '1/3', volume: 5500 },
  { date: '1/4', volume: 5300 },
  { date: '1/5', volume: 5400 },
  { date: '1/6', volume: 5600 },
  { date: '1/7', volume: 5800 }
])

// 罗非鱼销售趋势
const tilapiaSales = reactive([
  { date: '1/1', volume: 8000 },
  { date: '1/2', volume: 8200 },
  { date: '1/3', volume: 8500 },
  { date: '1/4', volume: 8300 },
  { date: '1/5', volume: 8400 },
  { date: '1/6', volume: 8600 },
  { date: '1/7', volume: 8800 }
])

// 价格趋势
const priceTrends = reactive([
  { product: '草鱼', change: 5.2 },
  { product: '罗非鱼', change: 3.8 },
  { product: '南美白对虾', change: 8.5 },
  { product: '鲈鱼', change: 6.2 },
  { product: '鲤鱼', change: 2.5 },
  { product: '泥鳅', change: 10.5 }
])

// 销售建议
const salesSuggestions = reactive([
  { id: 1, title: '草鱼价格上涨趋势明显，建议增加养殖规模', description: '根据历史数据和市场分析，草鱼价格预计在未来3个月上涨15%', time: '2小时前', priority: 'high' },
  { id: 2, title: '罗非鱼市场竞争加剧，建议优化销售策略', description: '建议通过电商平台和冷链物流扩大销售渠道，提高市场占有率', time: '4小时前', priority: 'medium' },
  { id: 3, title: '南美白对虾需求增加，建议提前备货', description: '春节期间南美白对虾需求预计增长30%，建议提前增加库存', time: '6小时前', priority: 'medium' }
])

// 计算属性
const filteredForecasts = computed(() => {
  let result = forecasts
  if (productType.value !== 'all') {
    const productMap = {
      'grass': '草鱼',
      'tilapia': '罗非鱼',
      'shrimp': '南美白对虾'
    }
    result = result.filter(item => item.productName === productMap[productType.value])
  }
  return result
})

// 方法
const addForecast = () => {
  ElMessageBox.prompt('请输入预测名称', '添加预测', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
  }).then(({ value }) => {
    if (value) {
      ElMessage.success(`已添加预测: ${value}`)
    }
  })
}

const exportForecast = () => {
  ElMessage.success('预测导出成功')
}

const showSettings = () => {
  ElMessage.info('系统设置功能开发中...')
}

const refreshData = () => {
  ElMessage.success('数据已刷新')
}

const viewForecast = (forecast) => {
  ElMessage.info(`查看预测详情: ${forecast.productName}`)
}

const adjustForecast = (forecast) => {
  ElMessage.success(`调整预测: ${forecast.productName}`)
}

const batchAdjust = () => {
  ElMessage.success('批量调整已启动')
}

const exportForecasts = () => {
  ElMessage.success('预测导出成功')
}

const shareForecast = () => {
  ElMessage.success('预测分享成功')
}

const refreshSalesHistory = () => {
  ElMessage.success('销售历史已刷新')
}

const viewSalesDetail = (history) => {
  ElMessage.info(`查看销售详情: ${history.productName}`)
}

const analyzeSales = (history) => {
  ElMessage.success(`分析销售数据: ${history.productName}`)
}

const refreshMarketAnalysis = () => {
  ElMessage.success('市场分析已刷新')
}

const addSuggestion = () => {
  ElMessageBox.prompt('请输入销售建议', '添加销售建议', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
  }).then(({ value }) => {
    if (value) {
      ElMessage.success(`已添加销售建议: ${value}`)
    }
  })
}

const viewSuggestion = (suggestion) => {
  ElMessage.info(`查看销售建议: ${suggestion.title}`)
}

const applySuggestion = (suggestion) => {
  ElMessage.success(`应用销售建议: ${suggestion.title}`)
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

/* 销售概览卡片 */
.sales-stat {
  background: linear-gradient(135deg, rgba(0, 168, 232, 0.25), rgba(0, 100, 200, 0.35));
}

/* 布局调整 */
.forecast-grid {
  display: grid;
  grid-template-columns: 2fr 1fr;
  gap: 20px;
  margin-bottom: 20px;
}

/* 预测表格样式 */
.product-name {
  line-height: 1.4;
}

.name-text {
  color: #e0f7ff;
  font-weight: 500;
}

.name-category {
  color: rgba(160, 208, 255, 0.6);
  font-size: 11px;
}

.confidence-bar {
  display: flex;
  align-items: center;
  gap: 10px;
}

.confidence-bar .bar-container {
  flex: 1;
  height: 8px;
  background: rgba(0, 40, 80, 0.4);
  border-radius: 4px;
  overflow: hidden;
}

.confidence-bar .bar-fill {
  height: 100%;
  background: linear-gradient(90deg, #00a8e8, #00ffff);
  border-radius: 4px;
  transition: width 1s ease;
}

.confidence-bar .bar-value {
  color: #00ffff;
  font-size: 12px;
  font-weight: 600;
  width: 50px;
  text-align: right;
}

.table-actions {
  display: flex;
  gap: 10px;
  margin-top: 20px;
  flex-wrap: wrap;
}

/* 销售历史样式 */
.sales-history {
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

.history-status.已完成 {
  background: rgba(0, 255, 136, 0.2);
  color: #00ff88;
}

.history-status.进行中 {
  background: rgba(255, 170, 0, 0.2);
  color: #ffaa00;
}

.history-status.待处理 {
  background: rgba(160, 208, 255, 0.2);
  color: #a0d0ff;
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

/* 销售趋势样式 */
.sales-trends {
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
  width: 60px;
  text-align: right;
}

/* 市场分析样式 */
.market-analysis {
  display: flex;
  flex-direction: column;
  gap: 15px;
}

.price-trends {
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.price-item {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.price-label {
  color: #a0d0ff;
  font-size: 12px;
}

.price-change {
  font-size: 12px;
  font-weight: 600;
}

.price-change.positive {
  color: #00ff88;
}

.price-change.negative {
  color: #ff4d4f;
}

.market-opportunities {
  background: rgba(0, 30, 60, 0.4);
  border: 1px solid rgba(0, 150, 255, 0.2);
  border-radius: 8px;
  padding: 12px;
}

.opportunity-item {
  margin-bottom: 10px;
}

.opportunity-title {
  color: #e0f7ff;
  font-size: 14px;
  font-weight: 600;
  margin-bottom: 10px;
}

.opportunity-content {
  color: rgba(160, 208, 255, 0.7);
  font-size: 12px;
  line-height: 1.4;
}

.opportunity-content p {
  margin: 5px 0;
}

/* 销售建议样式 */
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
  .forecast-grid {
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