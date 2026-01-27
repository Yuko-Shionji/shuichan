<template>
  <div class="page-container">
    <!-- 页面标题 -->
    <div class="page-header">
      <div class="header-content">
        <h1 class="page-title">产品销售预测</h1>
        <p class="page-subtitle">基于数据分析的销售趋势预测，帮助优化生产和库存管理</p>
      </div>
      <div class="header-actions">
        <el-button type="primary" :icon="Refresh" @click="refreshData">刷新数据</el-button>
        <el-button type="warning" :icon="Download" @click="exportPrediction">导出预测</el-button>
        <el-button type="success" :icon="Setting" @click="showSettings">预测设置</el-button>
        <el-button type="info" :icon="Help" @click="showHelp">帮助中心</el-button>
      </div>
    </div>

    <!-- 销售预测概览 -->
    <div class="stats-grid">
      <div class="stat-item sales-stat">
        <div class="stat-icon">📈</div>
        <div class="stat-value">¥128万</div>
        <div class="stat-label">本月预测销售额</div>
        <div class="stat-trend positive">+15.2%</div>
      </div>
      <div class="stat-item sales-stat">
        <div class="stat-icon">🎯</div>
        <div class="stat-value">85%</div>
        <div class="stat-label">预测准确率</div>
        <div class="stat-trend positive">+3.5%</div>
      </div>
      <div class="stat-item sales-stat">
        <div class="stat-icon">📊</div>
        <div class="stat-value">1,250吨</div>
        <div class="stat-label">本月预测销量</div>
        <div class="stat-trend positive">+8.7%</div>
      </div>
      <div class="stat-item sales-stat">
        <div class="stat-icon">💰</div>
        <div class="stat-value">¥28万</div>
        <div class="stat-label">预计利润</div>
        <div class="stat-trend positive">+12.3%</div>
      </div>
    </div>

    <!-- 主要内容区域 -->
    <div class="content-grid">
      <!-- 左侧：销售趋势预测 -->
      <div class="left-column">
        <div class="tech-card">
          <div class="card-header">
            <h3>销售趋势预测</h3>
            <div class="card-actions">
              <el-select v-model="predictionPeriod" size="small" style="width: 120px;">
                <el-option label="近7天" value="7" />
                <el-option label="近30天" value="30" />
                <el-option label="近90天" value="90" />
                <el-option label="近180天" value="180" />
              </el-select>
              <el-select v-model="productCategory" size="small" style="width: 150px;">
                <el-option label="全部产品" value="all" />
                <el-option label="大黄鱼" value="yellowcroaker" />
                <el-option label="对虾" value="shrimp" />
                <el-option label="海参" value="sea cucumber" />
                <el-option label="石斑鱼" value="grouper" />
              </el-select>
              <el-button type="text" :icon="Refresh" @click="refreshTrend">刷新</el-button>
            </div>
          </div>
          <div class="card-body">
            <div class="trend-chart">
              <!-- 模拟销售趋势图表 -->
              <div class="chart-placeholder">
                <div class="chart-header">
                  <div class="chart-title">销售趋势预测图</div>
                  <div class="chart-subtitle">基于历史数据和市场趋势分析</div>
                </div>
                <div class="chart-content">
                  <div class="chart-grid">
                    <div class="chart-y-axis">
                      <div class="axis-label">¥200万</div>
                      <div class="axis-label">¥150万</div>
                      <div class="axis-label">¥100万</div>
                      <div class="axis-label">¥50万</div>
                      <div class="axis-label">¥0</div>
                    </div>
                    <div class="chart-area">
                      <div class="chart-line actual">
                        <div class="line-point" style="left: 0%; bottom: 30%;" data-date="1月" data-value="¥50万"></div>
                        <div class="line-point" style="left: 20%; bottom: 45%;" data-date="2月" data-value="¥75万"></div>
                        <div class="line-point" style="left: 40%; bottom: 60%;" data-date="3月" data-value="¥100万"></div>
                        <div class="line-point" style="left: 60%; bottom: 75%;" data-date="4月" data-value="¥125万"></div>
                      </div>
                      <div class="chart-line predicted">
                        <div class="line-point" style="left: 60%; bottom: 75%;" data-date="4月" data-value="¥125万"></div>
                        <div class="line-point" style="left: 80%; bottom: 85%;" data-date="5月" data-value="¥145万"></div>
                        <div class="line-point" style="left: 100%; bottom: 95%;" data-date="6月" data-value="¥165万"></div>
                      </div>
                      <div class="chart-x-axis">
                        <div class="axis-label">1月</div>
                        <div class="axis-label">2月</div>
                        <div class="axis-label">3月</div>
                        <div class="axis-label">4月</div>
                        <div class="axis-label">5月</div>
                        <div class="axis-label">6月</div>
                      </div>
                    </div>
                  </div>
                  <div class="chart-legend">
                    <div class="legend-item">
                      <span class="legend-color actual"></span>
                      <span class="legend-text">实际销售</span>
                    </div>
                    <div class="legend-item">
                      <span class="legend-color predicted"></span>
                      <span class="legend-text">预测销售</span>
                    </div>
                  </div>
                </div>
              </div>
            </div>
          </div>
        </div>

        <!-- 销售预测详情 -->
        <div class="tech-card">
          <div class="card-header">
            <h3>销售预测详情</h3>
            <div class="card-actions">
              <el-input v-model="productSearch" placeholder="搜索产品..." size="small" style="width: 200px;" clearable>
                <template #prefix>
                  <el-icon><Search /></el-icon>
                </template>
              </el-input>
              <el-select v-model="predictionStatus" size="small" style="width: 120px;">
                <el-option label="全部" value="all" />
                <el-option label="上升" value="up" />
                <el-option label="下降" value="down" />
                <el-option label="稳定" value="stable" />
              </el-select>
            </div>
          </div>
          <div class="card-body">
            <div class="prediction-table">
              <el-table :data="filteredPredictions" class="data-table" style="width: 100%" stripe>
                <el-table-column prop="product" label="产品名称" min-width="120">
                  <template #default="scope">
                    <div class="product-info">
                      <div class="product-name">{{ scope.row.product }}</div>
                      <div class="product-category">{{ scope.row.category }}</div>
                    </div>
                  </template>
                </el-table-column>
                <el-table-column prop="currentSales" label="当前销售额" width="120">
                  <template #default="scope">
                    <div class="sales-value">{{ scope.row.currentSales }}</div>
                  </template>
                </el-table-column>
                <el-table-column prop="predictedSales" label="预测销售额" width="120">
                  <template #default="scope">
                    <div class="sales-value predicted">{{ scope.row.predictedSales }}</div>
                  </template>
                </el-table-column>
                <el-table-column prop="growthRate" label="增长率" width="100">
                  <template #default="scope">
                    <div class="growth-rate" :class="getGrowthClass(scope.row.growthRate)">
                      {{ scope.row.growthRate }}
                    </div>
                  </template>
                </el-table-column>
                <el-table-column prop="accuracy" label="预测准确率" width="120">
                  <template #default="scope">
                    <div class="accuracy-bar">
                      <div class="bar-fill" :style="{ width: scope.row.accuracy }"></div>
                      <div class="bar-text">{{ scope.row.accuracy }}</div>
                    </div>
                  </template>
                </el-table-column>
                <el-table-column label="操作" width="120" fixed="right">
                  <template #default="scope">
                    <el-button size="small" @click="viewProductPrediction(scope.row)">详情</el-button>
                    <el-button size="small" type="primary" @click="adjustPrediction(scope.row)">调整</el-button>
                  </template>
                </el-table-column>
              </el-table>
            </div>
          </div>
        </div>
      </div>

      <!-- 右侧：市场分析 -->
      <div class="right-column">
        <!-- 市场趋势分析 -->
        <div class="tech-card">
          <div class="card-header">
            <h3>市场趋势分析</h3>
            <div class="card-actions">
              <el-button type="text" :icon="Refresh" @click="refreshMarketTrends">刷新</el-button>
            </div>
          </div>
          <div class="card-body">
            <div class="market-trends">
              <div class="trend-item positive">
                <div class="trend-icon">📈</div>
                <div class="trend-content">
                  <div class="trend-title">市场需求上升</div>
                  <div class="trend-desc">大黄鱼市场需求同比增长25%</div>
                  <div class="trend-impact">影响: 正面</div>
                </div>
              </div>
              <div class="trend-item neutral">
                <div class="trend-icon">📊</div>
                <div class="trend-content">
                  <div class="trend-title">价格稳定</div>
                  <div class="trend-desc">主要水产品价格保持稳定</div>
                  <div class="trend-impact">影响: 中性</div>
                </div>
              </div>
              <div class="trend-item negative">
                <div class="trend-icon">⚠️</div>
                <div class="trend-content">
                  <div class="trend-title">供应波动</div>
                  <div class="trend-desc">部分饲料原料供应出现波动</div>
                  <div class="trend-impact">影响: 负面</div>
                </div>
              </div>
              <div class="trend-item positive">
                <div class="trend-icon">🌍</div>
                <div class="trend-content">
                  <div class="trend-title">出口增长</div>
                  <div class="trend-desc">水产品出口量同比增长18%</div>
                  <div class="trend-impact">影响: 正面</div>
                </div>
              </div>
            </div>
          </div>
        </div>

        <!-- 产品销售排行 -->
        <div class="tech-card">
          <div class="card-header">
            <h3>产品销售排行</h3>
            <div class="card-actions">
              <el-select v-model="rankingPeriod" size="small" style="width: 100px;">
                <el-option label="本月" value="month" />
                <el-option label="本季度" value="quarter" />
                <el-option label="本年" value="year" />
              </el-select>
            </div>
          </div>
          <div class="card-body">
            <div class="product-ranking">
              <div class="ranking-item top">
                <div class="ranking-number">1</div>
                <div class="ranking-info">
                  <div class="ranking-product">大黄鱼</div>
                  <div class="ranking-sales">¥45万</div>
                  <div class="ranking-growth positive">+15%</div>
                </div>
              </div>
              <div class="ranking-item">
                <div class="ranking-number">2</div>
                <div class="ranking-info">
                  <div class="ranking-product">对虾</div>
                  <div class="ranking-sales">¥35万</div>
                  <div class="ranking-growth positive">+10%</div>
                </div>
              </div>
              <div class="ranking-item">
                <div class="ranking-number">3</div>
                <div class="ranking-info">
                  <div class="ranking-product">海参</div>
                  <div class="ranking-sales">¥25万</div>
                  <div class="ranking-growth positive">+5%</div>
                </div>
              </div>
              <div class="ranking-item">
                <div class="ranking-number">4</div>
                <div class="ranking-info">
                  <div class="ranking-product">石斑鱼</div>
                  <div class="ranking-sales">¥15万</div>
                  <div class="ranking-growth negative">-2%</div>
                </div>
              </div>
              <div class="ranking-item">
                <div class="ranking-number">5</div>
                <div class="ranking-info">
                  <div class="ranking-product">鲍鱼</div>
                  <div class="ranking-sales">¥8万</div>
                  <div class="ranking-growth positive">+3%</div>
                </div>
              </div>
            </div>
          </div>
        </div>

        <!-- 预测设置 -->
        <div class="tech-card">
          <div class="card-header">
            <h3>预测参数设置</h3>
            <div class="card-actions">
              <el-button type="text" :icon="Upload" @click="saveSettings">保存</el-button>
            </div>
          </div>
          <div class="card-body">
            <div class="settings-form">
              <div class="setting-item">
                <div class="setting-label">预测周期</div>
                <el-select v-model="predictionCycle" size="small" style="width: 120px;">
                  <el-option label="7天" value="7" />
                  <el-option label="30天" value="30" />
                  <el-option label="90天" value="90" />
                </el-select>
              </div>
              <div class="setting-item">
                <div class="setting-label">历史数据周期</div>
                <el-select v-model="historyPeriod" size="small" style="width: 120px;">
                  <el-option label="6个月" value="180" />
                  <el-option label="12个月" value="365" />
                  <el-option label="24个月" value="730" />
                </el-select>
              </div>
              <div class="setting-item">
                <div class="setting-label">预测算法</div>
                <el-select v-model="predictionAlgorithm" size="small" style="width: 150px;">
                  <el-option label="线性回归" value="linear" />
                  <el-option label="时间序列" value="time" />
                  <el-option label="神经网络" value="neural" />
                </el-select>
              </div>
              <div class="setting-item">
                <div class="setting-label">自动调整</div>
                <el-switch v-model="autoAdjust" active-text="开启" inactive-text="关闭" />
              </div>
              <div class="setting-item">
                <div class="setting-label">市场因素权重</div>
                <el-slider v-model="marketWeight" :min="0" :max="100" :step="5" show-input />
              </div>
              <div class="setting-item">
                <div class="setting-label">季节性因素</div>
                <el-switch v-model="seasonalFactor" active-text="开启" inactive-text="关闭" />
              </div>
            </div>
          </div>
        </div>
      </div>
    </div>

    <!-- 快捷操作 -->
    <div class="quick-actions">
      <div class="actions-title">快捷操作</div>
      <div class="actions-grid">
        <div class="action-item" @click="quickAction('generateReport')">
          <div class="action-icon">📋</div>
          <div class="action-text">生成报告</div>
        </div>
        <div class="action-item" @click="quickAction('exportData')">
          <div class="action-icon">💾</div>
          <div class="action-text">导出数据</div>
        </div>
        <div class="action-item" @click="quickAction('comparePredictions')">
          <div class="action-icon">📊</div>
          <div class="action-text">对比预测</div>
        </div>
        <div class="action-item" @click="quickAction('optimizeInventory')">
          <div class="action-icon">📦</div>
          <div class="action-text">优化库存</div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted, onUnmounted } from 'vue'
import { Refresh, Download, Setting, Help, Upload, Search } from '@element-plus/icons-vue'
import { ElMessage, ElMessageBox } from 'element-plus'

// 数据
const predictionPeriod = ref('30')
const productCategory = ref('all')
const productSearch = ref('')
const predictionStatus = ref('all')
const rankingPeriod = ref('month')
const predictionCycle = ref('30')
const historyPeriod = ref('365')
const predictionAlgorithm = ref('time')
const autoAdjust = ref(true)
const marketWeight = ref(70)
const seasonalFactor = ref(true)

// 销售预测数据
const predictions = reactive([
  {
    id: 1,
    product: '大黄鱼',
    category: '海水鱼',
    currentSales: '¥45万',
    predictedSales: '¥55万',
    growthRate: '+22%',
    accuracy: '90%'
  },
  {
    id: 2,
    product: '对虾',
    category: '甲壳类',
    currentSales: '¥35万',
    predictedSales: '¥40万',
    growthRate: '+14%',
    accuracy: '85%'
  },
  {
    id: 3,
    product: '海参',
    category: '棘皮动物',
    currentSales: '¥25万',
    predictedSales: '¥28万',
    growthRate: '+12%',
    accuracy: '80%'
  },
  {
    id: 4,
    product: '石斑鱼',
    category: '海水鱼',
    currentSales: '¥15万',
    predictedSales: '¥14万',
    growthRate: '-7%',
    accuracy: '75%'
  },
  {
    id: 5,
    product: '鲍鱼',
    category: '贝类',
    currentSales: '¥8万',
    predictedSales: '¥9万',
    growthRate: '+12.5%',
    accuracy: '70%'
  }
])

// 计算属性
const filteredPredictions = computed(() => {
  let result = predictions
  if (productSearch.value) {
    const query = productSearch.value.toLowerCase()
    result = result.filter(item =>
      item.product.toLowerCase().includes(query) ||
      item.category.toLowerCase().includes(query)
    )
  }
  if (predictionStatus.value !== 'all') {
    result = result.filter(item => {
      const growth = parseInt(item.growthRate.replace(/[^0-9-]/g, ''))
      switch (predictionStatus.value) {
        case 'up': return growth > 0
        case 'down': return growth < 0
        case 'stable': return growth === 0
        default: return true
      }
    })
  }
  return result
})

// 方法
const getGrowthClass = (growthRate) => {
  const growth = parseInt(growthRate.replace(/[^0-9-]/g, ''))
  if (growth > 0) return 'positive'
  if (growth < 0) return 'negative'
  return 'neutral'
}

const refreshData = () => {
  ElMessage.success('销售预测数据已刷新')
}

const exportPrediction = () => {
  ElMessage.success('销售预测报告导出成功')
}

const showSettings = () => {
  ElMessage.info('销售预测设置功能开发中...')
}

const showHelp = () => {
  ElMessage.info('销售预测帮助中心功能开发中...')
}

const refreshTrend = () => {
  ElMessage.success('销售趋势数据已刷新')
}

const viewProductPrediction = (product) => {
  ElMessage.info(`查看产品预测详情: ${product.product}`)
}

const adjustPrediction = (product) => {
  ElMessageBox.prompt('请输入调整后的预测销售额', `调整${product.product}预测`, {
    confirmButtonText: '确定',
    cancelButtonText: '取消'
  }).then(({ value }) => {
    if (value) {
      ElMessage.success(`${product.product}预测已调整为: ${value}`)
    }
  })
}

const refreshMarketTrends = () => {
  ElMessage.success('市场趋势数据已刷新')
}

const saveSettings = () => {
  ElMessage.success('预测参数设置已保存')
}

const quickAction = (action) => {
  const actionMap = {
    'generateReport': '生成报告',
    'exportData': '导出数据',
    'comparePredictions': '对比预测',
    'optimizeInventory': '优化库存'
  }
  ElMessage.info(`执行快捷操作: ${actionMap[action]}`)
}

// 生命周期
onMounted(() => {
  console.log('产品销售预测组件已挂载')
})

onUnmounted(() => {
  console.log('产品销售预测组件已卸载')
})
</script>

<style scoped>
@import '@/styles/page-styles.scss';

/* 销售统计卡片特殊样式 */
.sales-stat {
  background: linear-gradient(135deg, rgba(100, 200, 150, 25), rgba(50, 150, 100, 35));
}

/* 布局调整 */
.content-grid {
  display: grid;
  grid-template-columns: 1fr 400px;
  gap: 20px;
  margin-bottom: 20px;
}

/* 产品信息样式 */
.product-info {
  line-height: 1.4;
}

.product-name {
  color: #e0f7ff;
  font-weight: 500;
}

.product-category {
  color: rgba(160, 208, 255, 0.6);
  font-size: 11px;
}

/* 销售值样式 */
.sales-value {
  color: #a0d0ff;
  font-weight: 500;
}

.sales-value.predicted {
  color: #00ff88;
}

/* 增长率样式 */
.growth-rate {
  font-weight: 600;
  text-align: center;
  padding: 4px 8px;
  border-radius: 4px;
}

.growth-rate.positive {
  background: rgba(0, 255, 136, 0.2);
  color: #00ff88;
}

.growth-rate.negative {
  background: rgba(255, 77, 79, 0.2);
  color: #ff4d4f;
}

.growth-rate.neutral {
  background: rgba(160, 208, 255, 0.2);
  color: #a0d0ff;
}

/* 准确率条样式 */
.accuracy-bar {
  position: relative;
  height: 20px;
  background: rgba(0, 40, 80, 0.4);
  border-radius: 10px;
  overflow: hidden;
}

.bar-fill {
  height: 100%;
  background: linear-gradient(90deg, #00a8e8, #00ffff);
  transition: width 0.5s ease;
}

.bar-text {
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  display: flex;
  align-items: center;
  justify-content: center;
  color: #e0f7ff;
  font-size: 12px;
  font-weight: 600;
}

/* 图表占位符样式 */
.chart-placeholder {
  background: linear-gradient(135deg, #0a1e3a, #0c2444);
  border-radius: 12px;
  padding: 20px;
  min-height: 300px;
}

.chart-header {
  margin-bottom: 20px;
}

.chart-title {
  color: #00ffff;
  font-size: 16px;
  font-weight: 600;
  margin-bottom: 4px;
}

.chart-subtitle {
  color: rgba(160, 208, 255, 0.7);
  font-size: 12px;
}

.chart-grid {
  display: flex;
  gap: 20px;
}

.chart-y-axis {
  width: 60px;
  display: flex;
  flex-direction: column;
  justify-content: space-between;
}

.axis-label {
  color: rgba(160, 208, 255, 0.6);
  font-size: 11px;
  text-align: right;
}

.chart-area {
  flex: 1;
  position: relative;
  height: 200px;
  border-left: 1px solid rgba(160, 208, 255, 0.2);
  border-bottom: 1px solid rgba(160, 208, 255, 0.2);
  padding-left: 20px;
  padding-bottom: 20px;
}

.chart-line {
  position: absolute;
  top: 0;
  left: 20px;
  right: 0;
  bottom: 20px;
  display: flex;
  align-items: flex-end;
  gap: 20%;
}

.chart-line.actual {
  background: linear-gradient(to right, rgba(0, 168, 232, 0.3), transparent);
}

.chart-line.predicted {
  background: linear-gradient(to right, rgba(0, 255, 136, 0.3), transparent);
}

.line-point {
  position: absolute;
  width: 8px;
  height: 8px;
  border-radius: 50%;
  background: currentColor;
  cursor: pointer;
  transition: transform 0.3s;
}

.line-point:hover {
  transform: scale(1.5);
}

.chart-line.actual .line-point {
  color: #00a8e8;
  box-shadow: 0 0 10px #00a8e8;
}

.chart-line.predicted .line-point {
  color: #00ff88;
  box-shadow: 0 0 10px #00ff88;
}

.chart-x-axis {
  position: absolute;
  bottom: 0;
  left: 20px;
  right: 0;
  display: flex;
  justify-content: space-between;
  padding-top: 10px;
}

.chart-legend {
  display: flex;
  justify-content: center;
  gap: 20px;
  margin-top: 20px;
}

.legend-item {
  display: flex;
  align-items: center;
  gap: 8px;
}

.legend-color {
  width: 16px;
  height: 2px;
  background: currentColor;
}

.legend-color.actual {
  color: #00a8e8;
}

.legend-color.predicted {
  color: #00ff88;
}

.legend-text {
  color: rgba(160, 208, 255, 0.8);
  font-size: 12px;
}

/* 市场趋势样式 */
.market-trends {
  display: flex;
  flex-direction: column;
  gap: 15px;
}

.trend-item {
  display: flex;
  gap: 15px;
  background: rgba(0, 30, 60, 0.4);
  border: 1px solid rgba(0, 150, 255, 0.2);
  border-radius: 8px;
  padding: 15px;
}

.trend-item.positive {
  border-left: 4px solid #00ff88;
}

.trend-item.negative {
  border-left: 4px solid #ff4d4f;
}

.trend-item.neutral {
  border-left: 4px solid #a0d0ff;
}

.trend-icon {
  font-size: 24px;
  width: 40px;
  height: 40px;
  display: flex;
  align-items: center;
  justify-content: center;
  background: rgba(0, 100, 200, 0.2);
  border-radius: 8px;
  flex-shrink: 0;
}

.trend-content {
  flex: 1;
}

.trend-title {
  color: #e0f7ff;
  font-size: 14px;
  font-weight: 600;
  margin-bottom: 4px;
}

.trend-desc {
  color: rgba(160, 208, 255, 0.8);
  font-size: 13px;
  line-height: 1.4;
  margin-bottom: 4px;
}

.trend-impact {
  color: rgba(160, 208, 255, 0.6);
  font-size: 11px;
}

/* 产品排行样式 */
.product-ranking {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.ranking-item {
  display: flex;
  gap: 15px;
  background: rgba(0, 30, 60, 0.4);
  border: 1px solid rgba(0, 150, 255, 0.2);
  border-radius: 8px;
  padding: 15px;
  align-items: center;
}

.ranking-item.top {
  background: linear-gradient(135deg, rgba(255, 215, 0, 0.2), rgba(200, 170, 0, 0.3));
  border-color: rgba(255, 215, 0, 0.4);
}

.ranking-number {
  width: 30px;
  height: 30px;
  border-radius: 50%;
  background: rgba(0, 100, 200, 0.3);
  color: #a0d0ff;
  display: flex;
  align-items: center;
  justify-content: center;
  font-weight: 700;
  font-size: 14px;
  flex-shrink: 0;
}

.ranking-item.top .ranking-number {
  background: rgba(255, 215, 0, 0.3);
  color: #ffd700;
}

.ranking-info {
  flex: 1;
}

.ranking-product {
  color: #e0f7ff;
  font-size: 14px;
  font-weight: 600;
  margin-bottom: 4px;
}

.ranking-sales {
  color: rgba(160, 208, 255, 0.8);
  font-size: 13px;
  margin-bottom: 4px;
}

.ranking-growth {
  font-size: 12px;
  font-weight: 600;
}

.ranking-growth.positive {
  color: #00ff88;
}

.ranking-growth.negative {
  color: #ff4d4f;
}

/* 设置表单样式 */
.settings-form {
  display: flex;
  flex-direction: column;
  gap: 15px;
}

.setting-item {
  display: flex;
  flex-direction: column;
  gap: 10px;
}

.setting-label {
  color: #a0d0ff;
  font-size: 14px;
  font-weight: 500;
}

/* 快捷操作样式 */
.quick-actions {
  background: rgba(0, 40, 80, 0.4);
  border: 1px solid rgba(0, 150, 255, 0.2);
  border-radius: 12px;
  padding: 20px;
  margin-top: 20px;
}

.actions-title {
  color: #00ffff;
  font-size: 16px;
  font-weight: 600;
  margin-bottom: 20px;
}

.actions-grid {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 15px;
}

.action-item {
  background: rgba(0, 30, 60, 0.4);
  border: 1px solid rgba(0, 150, 255, 0.2);
  border-radius: 8px;
  padding: 20px 10px;
  cursor: pointer;
  transition: all 0.3s;
  text-align: center;
}

.action-item:hover {
  transform: translateY(-2px);
  border-color: rgba(0, 200, 255, 0.4);
  background: rgba(0, 50, 100, 0.4);
}

.action-icon {
  font-size: 32px;
  margin-bottom: 10px;
}

.action-text {
  color: #a0d0ff;
  font-size: 13px;
  font-weight: 500;
}

/* 响应式调整 */
@media (max-width: 1200px) {
  .content-grid {
    grid-template-columns: 1fr;
  }

  .actions-grid {
    grid-template-columns: repeat(2, 1fr);
  }
}

@media (max-width: 768px) {
  .actions-grid {
    grid-template-columns: 1fr;
  }

  .chart-grid {
    flex-direction: column;
  }

  .chart-y-axis {
    flex-direction: row;
    width: 100%;
    height: 40px;
  }

  .chart-area {
    height: 200px;
  }
}
</style>
