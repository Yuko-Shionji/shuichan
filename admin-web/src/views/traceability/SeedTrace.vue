<template>
  <div class="page-container">
    <!-- 页面标题 -->
    <div class="page-header">
      <div class="header-content">
        <h1 class="page-title">苗种溯源信息</h1>
        <p class="page-subtitle">基于区块链技术的苗种全生命周期追溯，确保来源可查、去向可追、责任可究</p>
      </div>
      <div class="header-actions">
        <el-button type="primary" :icon="Search" @click="handleQuery">查询</el-button>
        <el-button type="success" :icon="Download" @click="exportReport">导出报告</el-button>
        <el-button type="warning" :icon="Refresh" @click="refreshData">刷新数据</el-button>
        <el-button type="info" :icon="Setting" @click="showSettings">设置</el-button>
      </div>
    </div>

    <!-- 溯源统计概览 -->
    <div class="stats-grid">
      <div class="stat-item seed-stat">
        <div class="stat-icon">🐟</div>
        <div class="stat-value">1,258</div>
        <div class="stat-label">苗种批次</div>
        <div class="stat-trend positive">+5.2%</div>
      </div>
      <div class="stat-item seed-stat">
        <div class="stat-icon">✅</div>
        <div class="stat-value">98.5%</div>
        <div class="stat-label">检疫合格率</div>
        <div class="stat-trend positive">+0.8%</div>
      </div>
      <div class="stat-item seed-stat">
        <div class="stat-icon">📊</div>
        <div class="stat-value">24</div>
        <div class="stat-label">供应商数量</div>
        <div class="stat-trend neutral">+2</div>
      </div>
      <div class="stat-item seed-stat">
        <div class="stat-icon">🔗</div>
        <div class="stat-value">100%</div>
        <div class="stat-label">追溯覆盖率</div>
        <div class="stat-trend positive">+2.1%</div>
      </div>
    </div>

    <!-- 主要内容区域 -->
    <div class="content-grid seed-grid">
      <!-- 左侧：溯源查询 -->
      <div class="left-column">
        <div class="tech-card">
          <div class="card-header">
            <h3>苗种溯源查询</h3>
            <div class="card-actions">
              <el-button type="text" :icon="Scan" @click="scanQRCode">扫码溯源</el-button>
            </div>
          </div>
          <div class="card-body">
            <div class="search-form">
              <div class="form-item">
                <div class="form-label">苗种批次号</div>
                <el-input
                    v-model="batchNo"
                    placeholder="请输入苗种批次号或扫描二维码"
                    clearable
                    @keyup.enter="handleQuery"
                >
                  <template #prefix>
                    <el-icon><Search /></el-icon>
                  </template>
                </el-input>
              </div>

              <div class="form-item">
                <div class="form-label">快速查询</div>
                <div class="quick-search">
                  <el-tag
                      v-for="item in quickOptions"
                      :key="item.value"
                      :type="item.type"
                      class="quick-tag"
                      @click="batchNo = item.value"
                  >
                    {{ item.label }}
                  </el-tag>
                </div>
              </div>

              <div class="form-actions">
                <el-button type="primary" :icon="Search" @click="handleQuery" class="query-btn">
                  查询溯源信息
                </el-button>
                <el-button :icon="Refresh" @click="handleReset">重置</el-button>
              </div>
            </div>

            <!-- 溯源结果展示 -->
            <div v-if="traceData" class="trace-result">
              <div class="result-header">
                <div class="result-title">溯源结果</div>
                <div class="result-subtitle">批次号: {{ traceData.batchNo }}</div>
              </div>

              <div class="trace-info-grid">
                <div class="trace-info-item">
                  <div class="info-icon">📦</div>
                  <div class="info-content">
                    <div class="info-label">苗种名称</div>
                    <div class="info-value">{{ traceData.name }}</div>
                  </div>
                </div>
                <div class="trace-info-item">
                  <div class="info-icon">🏭</div>
                  <div class="info-content">
                    <div class="info-label">供应商</div>
                    <div class="info-value">{{ traceData.supplier }}</div>
                  </div>
                </div>
                <div class="trace-info-item">
                  <div class="info-icon">📅</div>
                  <div class="info-content">
                    <div class="info-label">生产日期</div>
                    <div class="info-value">{{ traceData.productionDate }}</div>
                  </div>
                </div>
                <div class="trace-info-item">
                  <div class="info-icon">🏥</div>
                  <div class="info-content">
                    <div class="info-label">检疫状态</div>
                    <div class="info-value" :class="traceData.quarantineStatus">
                      {{ traceData.quarantineText }}
                    </div>
                  </div>
                </div>
                <div class="trace-info-item">
                  <div class="info-icon">📍</div>
                  <div class="info-content">
                    <div class="info-label">投放养殖场</div>
                    <div class="info-value">{{ traceData.farm }}</div>
                  </div>
                </div>
                <div class="trace-info-item">
                  <div class="info-icon">🔢</div>
                  <div class="info-content">
                    <div class="info-label">投放数量</div>
                    <div class="info-value">{{ traceData.quantity }}</div>
                  </div>
                </div>
              </div>

              <!-- 区块链信息 -->
              <div class="blockchain-info">
                <div class="blockchain-header">
                  <div class="blockchain-title">区块链存证信息</div>
                  <el-tag type="success" size="small">已验证</el-tag>
                </div>
                <div class="blockchain-content">
                  <div class="blockchain-item">
                    <div class="blockchain-label">哈希值:</div>
                    <div class="blockchain-value">{{ traceData.blockchain.hash }}</div>
                  </div>
                  <div class="blockchain-item">
                    <div class="blockchain-label">存证时间:</div>
                    <div class="blockchain-value">{{ traceData.blockchain.timestamp }}</div>
                  </div>
                  <div class="blockchain-item">
                    <div class="blockchain-label">区块高度:</div>
                    <div class="blockchain-value">{{ traceData.blockchain.blockHeight }}</div>
                  </div>
                  <div class="blockchain-item">
                    <div class="blockchain-label">查看详情:</div>
                    <div class="blockchain-value">
                      <el-button type="text" size="small" @click="viewBlockchain">
                        点击查看区块链详情
                      </el-button>
                    </div>
                  </div>
                </div>
              </div>
            </div>
          </div>
        </div>
      </div>

      <!-- 右侧：溯源图谱 -->
      <div class="right-column">
        <!-- 溯源图谱 -->
        <div class="tech-card">
          <div class="card-header">
            <h3>苗种溯源图谱</h3>
            <div class="card-actions">
              <el-select v-model="traceView" size="small" style="width: 120px;">
                <el-option label="时间线" value="timeline" />
                <el-option label="关系图" value="relation" />
                <el-option label="地图" value="map" />
              </el-select>
            </div>
          </div>
          <div class="card-body">
            <div class="trace-graph">
              <div class="graph-header">
                <div class="graph-title">苗种生命周期流转</div>
                <div class="graph-time">更新时间: {{ currentTime }}</div>
              </div>

              <div class="timeline-container">
                <div class="timeline-item" v-for="(step, index) in timelineSteps" :key="index">
                  <div class="timeline-node" :class="step.status">
                    <div class="node-icon">{{ step.icon }}</div>
                  </div>
                  <div class="timeline-content">
                    <div class="timeline-title">{{ step.title }}</div>
                    <div class="timeline-desc">{{ step.description }}</div>
                    <div class="timeline-time">{{ step.time }}</div>
                  </div>
                  <div class="timeline-connector" v-if="index < timelineSteps.length - 1"></div>
                </div>
              </div>
            </div>
          </div>
        </div>

        <!-- 供应商分布 -->
        <div class="tech-card">
          <div class="card-header">
            <h3>供应商分布地图</h3>
            <div class="card-actions">
              <el-button type="text" :icon="FullScreen" @click="toggleFullscreen">全屏</el-button>
            </div>
          </div>
          <div class="card-body">
            <div class="supplier-map">
              <div class="map-header">
                <div class="map-title">苗种供应商分布</div>
                <div class="map-stats">
                  <span class="stat-item">共 {{ supplierCount }} 家供应商</span>
                  <span class="stat-item">覆盖 {{ regionCount }} 个地区</span>
                </div>
              </div>

              <div class="map-container">
                <div class="map-points">
                  <div v-for="supplier in suppliers" :key="supplier.id"
                       class="supplier-point"
                       :style="{ left: supplier.x + '%', top: supplier.y + '%' }"
                       :class="supplier.rating"
                       @click="viewSupplier(supplier)">
                    <div class="point-tooltip">
                      <div class="tooltip-name">{{ supplier.name }}</div>
                      <div class="tooltip-desc">评级: {{ supplier.rating }}</div>
                      <div class="tooltip-location">{{ supplier.location }}</div>
                    </div>
                  </div>
                </div>
              </div>

              <div class="map-legend">
                <div class="legend-title">供应商评级</div>
                <div class="legend-items">
                  <div class="legend-item">
                    <span class="legend-color excellent"></span>
                    <span class="legend-text">优秀(AAA)</span>
                  </div>
                  <div class="legend-item">
                    <span class="legend-color good"></span>
                    <span class="legend-text">良好(AA)</span>
                  </div>
                  <div class="legend-item">
                    <span class="legend-color normal"></span>
                    <span class="legend-text">合格(A)</span>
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
      <div class="panel-title">溯源设置</div>
      <div class="panel-controls">
        <div class="control-group">
          <div class="control-label">自动刷新频率</div>
          <el-select v-model="refreshFrequency" size="small" style="width: 140px;">
            <el-option label="关闭" value="0" />
            <el-option label="30秒" value="30" />
            <el-option label="1分钟" value="60" />
            <el-option label="5分钟" value="300" />
          </el-select>
        </div>
        <div class="control-group">
          <div class="control-label">数据保存期限</div>
          <el-select v-model="dataRetention" size="small" style="width: 140px;">
            <el-option label="3年" value="3" />
            <el-option label="5年" value="5" />
            <el-option label="10年" value="10" />
            <el-option label="永久" value="permanent" />
          </el-select>
        </div>
        <div class="control-group">
          <div class="control-label">区块链验证</div>
          <el-switch v-model="blockchainEnabled" active-text="启用" inactive-text="禁用" />
        </div>
        <div class="control-group">
          <div class="control-label">预警通知</div>
          <el-switch v-model="alertEnabled" active-text="启用" inactive-text="禁用" />
        </div>
        <el-button type="primary" :icon="Setting" @click="saveSettings">保存设置</el-button>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted, onUnmounted } from 'vue'
import { Search, Download, Refresh, Setting, FullScreen } from '@element-plus/icons-vue'
import { ElMessage, ElMessageBox } from 'element-plus'

// 数据
const batchNo = ref('MJ20241125001')
const traceView = ref('timeline')
const refreshFrequency = ref('60')
const dataRetention = ref('5')
const blockchainEnabled = ref(true)
const alertEnabled = ref(true)
const currentTime = ref('')
const traceData = ref(null)

// 快速查询选项
const quickOptions = reactive([
  { label: '最新批次', value: 'MJ20241125001', type: 'primary' },
  { label: '热门苗种', value: 'MJ20241124005', type: 'success' },
  { label: '大黄鱼苗', value: 'MJ20241123012', type: 'warning' },
  { label: '检疫预警', value: 'MJ20241122008', type: 'danger' }
])

// 时间线步骤
const timelineSteps = reactive([
  {
    icon: '🌱',
    title: '苗种繁育',
<<<<<<< HEAD
    description: '恒兴惠州繁育基地',
=======
    description: '宁德水产良种场繁育基地',
>>>>>>> 14f98122adc0e36a1614231645ab1e38410aaff0
    time: '2025-10-01',
    status: 'completed'
  },
  {
    icon: '🏭',
    title: '生产加工',
    description: '苗种筛选、分类、包装',
    time: '2025-10-10',
    status: 'completed'
  },
  {
    icon: '🏥',
    title: '检疫检测',
    description: '检疫合格，发放合格证',
    time: '2025-10-15',
    status: 'completed'
  },
  {
    icon: '🚚',
    title: '物流运输',
    description: '冷链运输至养殖场',
    time: '2025-10-16',
    status: 'completed'
  },
  {
    icon: '🐟',
    title: '投放养殖',
<<<<<<< HEAD
    description: '太二河源池塘投放',
=======
    description: '霞浦三号网箱投放',
>>>>>>> 14f98122adc0e36a1614231645ab1e38410aaff0
    time: '2025-10-17',
    status: 'current'
  },
  {
    icon: '📈',
    title: '生长监测',
    description: '实时监测生长状况',
    time: '进行中',
    status: 'pending'
  }
])

// 供应商数据
const suppliers = reactive([
<<<<<<< HEAD
  { id: 1, name: '恒兴惠州繁育基地', rating: 'excellent', location: '惠州市惠阳区', x: 30, y: 40 },
  { id: 2, name: '恒兴南沙育苗中心', rating: 'good', location: '广州市南沙区', x: 40, y: 60 },
  { id: 3, name: '太二河源育苗基地', rating: 'excellent', location: '河源市东源县', x: 60, y: 35 },
  { id: 4, name: '太二佛山水产良种场', rating: 'good', location: '佛山市南海区', x: 70, y: 50 },
  { id: 5, name: '恒兴番禺种苗中心', rating: 'normal', location: '广州市番禺区', x: 25, y: 70 },
  { id: 6, name: '太二肇庆生态育苗场', rating: 'normal', location: '肇庆市鼎湖区', x: 50, y: 25 }
=======
  { id: 1, name: '宁德水产良种场', rating: 'excellent', location: '宁德市蕉城区', x: 30, y: 40 },
  { id: 2, name: '霞浦育苗基地', rating: 'good', location: '宁德市霞浦县', x: 40, y: 60 },
  { id: 3, name: '福安水产种苗', rating: 'normal', location: '宁德市福安市', x: 60, y: 35 },
  { id: 4, name: '福鼎良种培育中心', rating: 'excellent', location: '宁德市福鼎市', x: 70, y: 50 },
  { id: 5, name: '古田水产研究院', rating: 'good', location: '宁德市古田县', x: 25, y: 70 },
  { id: 6, name: '周宁生态育苗场', rating: 'normal', location: '宁德市周宁县', x: 50, y: 25 }
>>>>>>> 14f98122adc0e36a1614231645ab1e38410aaff0
])

// 计算属性
const supplierCount = computed(() => suppliers.length)
const regionCount = computed(() => {
  const locations = suppliers.map(s => s.location.split('市')[1] || s.location.split('市')[0])
  return new Set(locations).size
})

// 方法
const handleQuery = () => {
  if (!batchNo.value.trim()) {
    ElMessage.warning('请输入苗种批次号')
    return
  }

  // 模拟查询结果
  traceData.value = {
    batchNo: batchNo.value,
    name: '大黄鱼苗',
<<<<<<< HEAD
    supplier: '恒兴惠州繁育基地',
    productionDate: '2025-10-15',
    quarantineStatus: 'passed',
    quarantineText: '检疫合格',
    farm: '太二河源池塘',
=======
    supplier: '宁德水产良种场',
    productionDate: '2025-10-15',
    quarantineStatus: 'passed',
    quarantineText: '检疫合格',
    farm: '霞浦三号网箱',
>>>>>>> 14f98122adc0e36a1614231645ab1e38410aaff0
    quantity: '50,000 尾',
    blockchain: {
      hash: '0x89a4b6e3f7c2d1a0e4f8c9b6a5d3e2f1c7b8a9d6e4f3c2a1b0e9d8c7b6a5f4e3d2',
      timestamp: '2025-10-15 14:30:25',
      blockHeight: 1856324
    }
  }

  ElMessage.success(`已查询到批次号 ${batchNo.value} 的溯源信息`)
}

const handleReset = () => {
  batchNo.value = ''
  traceData.value = null
}

const exportReport = () => {
  if (!traceData.value) {
    ElMessage.warning('请先查询溯源信息')
    return
  }
  ElMessage.success('溯源报告导出成功')
}

const refreshData = () => {
  ElMessage.success('溯源数据已刷新')
  updateTime()
}

const showSettings = () => {
  ElMessage.info('系统设置功能开发中...')
}

const scanQRCode = () => {
  ElMessage.info('二维码扫描功能开发中...')
}

const viewBlockchain = () => {
  if (traceData.value?.blockchain) {
    ElMessageBox.alert(
        `区块哈希: ${traceData.value.blockchain.hash}<br>区块高度: ${traceData.value.blockchain.blockHeight}`,
        '区块链详情',
        {
          dangerouslyUseHTMLString: true,
          confirmButtonText: '确定'
        }
    )
  }
}

const toggleFullscreen = () => {
  ElMessage.info('全屏模式开发中...')
}

const viewSupplier = (supplier) => {
  ElMessage.info(`查看供应商: ${supplier.name} (评级: ${supplier.rating})`)
}

const saveSettings = () => {
  ElMessage.success('溯源设置已保存')
}

const updateTime = () => {
  const now = new Date()
  currentTime.value = now.toLocaleString('zh-CN', {
    month: '2-digit',
    day: '2-digit',
    hour: '2-digit',
    minute: '2-digit',
    second: '2-digit'
  })
}

// 定时更新
let timer
onMounted(() => {
  updateTime()
  timer = setInterval(updateTime, 1000)
  // 默认查询一次
  handleQuery()
})

onUnmounted(() => {
  if (timer) clearInterval(timer)
})
</script>

<style scoped>
<<<<<<< HEAD
/* 示范点信息标签样式 */
.demo-site-info {
  display: flex;
  gap: 10px;
  margin-top: 10px;
}

.demo-site-info .el-tag {
  font-size: 12px;
  padding: 4px 8px;
}

=======
>>>>>>> 14f98122adc0e36a1614231645ab1e38410aaff0
/* 页面基础样式 */
.page-container {
  width: 100%;
  min-height: 100vh;
  background: linear-gradient(135deg, #0a1e3a 0%, #0c2444 100%);
  color: #e0f7ff;
  padding: 20px;
  font-family: -apple-system, BlinkMacSystemFont, 'Segoe UI', Roboto, 'Helvetica Neue', Arial, sans-serif;
}

.page-header {
  display: flex;
  justify-content: space-between;
  align-items: flex-start;
  margin-bottom: 24px;
}

.header-content {
  flex: 1;
}

.page-title {
  color: #00ffff;
  font-size: 28px;
  font-weight: 700;
  margin: 0 0 8px 0;
  text-shadow: 0 2px 10px rgba(0, 255, 255, 0.3);
}

.page-subtitle {
  color: rgba(160, 208, 255, 0.8);
  font-size: 14px;
  margin: 0;
  line-height: 1.5;
}

.header-actions {
  display: flex;
  gap: 10px;
}

/* 统计卡片 */
.stats-grid {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 20px;
  margin-bottom: 24px;
}

.stat-item {
  background: linear-gradient(135deg, rgba(0, 100, 200, 0.25), rgba(0, 50, 150, 0.35));
  border-radius: 12px;
  padding: 20px;
  border: 1px solid rgba(0, 150, 255, 0.2);
  position: relative;
  overflow: hidden;
  transition: all 0.3s;
}

.stat-item:hover {
  transform: translateY(-2px);
  border-color: rgba(0, 200, 255, 0.4);
  box-shadow: 0 8px 25px rgba(0, 100, 200, 0.3);
}

.stat-icon {
  font-size: 28px;
  margin-bottom: 12px;
}

.stat-value {
  color: #00ffff;
  font-size: 32px;
  font-weight: 700;
  margin-bottom: 4px;
  line-height: 1;
}

.stat-label {
  color: rgba(160, 208, 255, 0.8);
  font-size: 14px;
  margin-bottom: 8px;
}

.stat-trend {
  font-size: 12px;
  font-weight: 600;
  padding: 2px 8px;
  border-radius: 12px;
  display: inline-block;
}

.stat-trend.positive {
  background: rgba(0, 255, 136, 0.2);
  color: #00ff88;
}

.stat-trend.negative {
  background: rgba(255, 77, 79, 0.2);
  color: #ff4d4f;
}

.stat-trend.neutral {
  background: rgba(160, 208, 255, 0.2);
  color: #a0d0ff;
}

/* 科技卡片 */
.tech-card {
  background: rgba(0, 30, 60, 0.5);
  border-radius: 12px;
  border: 1px solid rgba(0, 150, 255, 0.2);
  overflow: hidden;
  transition: all 0.3s;
  margin-bottom: 20px;
}

.tech-card:hover {
  border-color: rgba(0, 200, 255, 0.4);
  box-shadow: 0 8px 25px rgba(0, 100, 200, 0.2);
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 16px 20px;
  background: linear-gradient(90deg, rgba(0, 60, 120, 0.3), rgba(0, 30, 60, 0.5));
  border-bottom: 1px solid rgba(0, 150, 255, 0.2);
}

.card-header h3 {
  color: #e0f7ff;
  font-size: 18px;
  font-weight: 600;
  margin: 0;
}

.card-actions {
  display: flex;
  gap: 8px;
  align-items: center;
}

.card-body {
  padding: 20px;
}

/* 内容网格 */
.content-grid {
  display: grid;
  gap: 20px;
  margin-bottom: 20px;
}

.seed-grid {
  grid-template-columns: 1fr 400px;
}

.left-column, .right-column {
  display: flex;
  flex-direction: column;
  gap: 20px;
}

/* 苗种统计卡片特殊样式 */
.seed-stat {
  background: linear-gradient(135deg, rgba(0, 150, 136, 0.25), rgba(0, 100, 90, 0.35));
}

/* 查询表单 */
.search-form {
  padding: 20px;
  background: rgba(0, 40, 80, 0.3);
  border-radius: 12px;
}

.form-item {
  margin-bottom: 20px;
}

.form-label {
  color: #a0d0ff;
  font-size: 14px;
  font-weight: 600;
  margin-bottom: 8px;
}

.quick-search {
  display: flex;
  gap: 10px;
  flex-wrap: wrap;
}

.quick-tag {
  cursor: pointer;
  transition: all 0.3s;
}

.quick-tag:hover {
  transform: translateY(-2px);
  box-shadow: 0 2px 8px rgba(0, 168, 232, 0.3);
}

.form-actions {
  display: flex;
  gap: 10px;
  margin-top: 20px;
}

.query-btn {
  flex: 1;
}

/* 溯源结果 */
.trace-result {
  margin-top: 20px;
  background: linear-gradient(135deg, rgba(0, 60, 120, 0.3), rgba(0, 30, 60, 0.5));
  border-radius: 12px;
  padding: 20px;
}

.result-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
  padding-bottom: 15px;
  border-bottom: 1px solid rgba(0, 150, 255, 0.2);
}

.result-title {
  color: #00ffff;
  font-size: 18px;
  font-weight: 700;
}

.result-subtitle {
  color: rgba(160, 208, 255, 0.8);
  font-size: 14px;
}

.trace-info-grid {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 15px;
  margin-bottom: 20px;
}

.trace-info-item {
  display: flex;
  gap: 12px;
  padding: 15px;
  background: rgba(0, 30, 60, 0.4);
  border-radius: 8px;
  border: 1px solid rgba(0, 150, 255, 0.2);
}

.info-icon {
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

.info-content {
  flex: 1;
}

.info-label {
  color: rgba(160, 208, 255, 0.8);
  font-size: 12px;
  margin-bottom: 4px;
}

.info-value {
  color: #e0f7ff;
  font-size: 14px;
  font-weight: 600;
}

.info-value.passed {
  color: #00ff88;
}

.info-value.failed {
  color: #ff4d4f;
}

/* 区块链信息 */
.blockchain-info {
  background: rgba(0, 30, 60, 0.5);
  border-radius: 8px;
  padding: 15px;
  border: 1px solid rgba(0, 255, 255, 0.2);
}

.blockchain-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 15px;
}

.blockchain-title {
  color: #00ffff;
  font-size: 16px;
  font-weight: 600;
}

.blockchain-content {
  display: grid;
  grid-template-columns: 1fr;
  gap: 10px;
}

.blockchain-item {
  display: grid;
  grid-template-columns: 80px 1fr;
  gap: 10px;
}

.blockchain-label {
  color: rgba(160, 208, 255, 0.8);
  font-size: 12px;
  text-align: right;
}

.blockchain-value {
  color: #e0f7ff;
  font-size: 12px;
  font-family: 'Courier New', monospace;
  word-break: break-all;
}

/* 溯源图谱 */
.trace-graph {
  background: linear-gradient(135deg, #0a1e3a, #0c2444);
  border-radius: 12px;
  padding: 20px;
  min-height: 300px;
}

.graph-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
}

.graph-title {
  color: #00ffff;
  font-size: 16px;
  font-weight: 600;
}

.graph-time {
  color: rgba(160, 208, 255, 0.7);
  font-size: 12px;
}

.timeline-container {
  position: relative;
  padding-left: 30px;
}

.timeline-item {
  position: relative;
  display: flex;
  align-items: flex-start;
  margin-bottom: 30px;
}

.timeline-node {
  position: absolute;
  left: -30px;
  width: 40px;
  height: 40px;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  z-index: 2;
}

.timeline-node.completed {
  background: rgba(0, 255, 136, 0.2);
  border: 2px solid rgba(0, 255, 136, 0.6);
  color: #00ff88;
}

.timeline-node.current {
  background: rgba(0, 168, 232, 0.2);
  border: 2px solid rgba(0, 168, 232, 0.6);
  color: #00a8e8;
  animation: pulse 2s infinite;
}

.timeline-node.pending {
  background: rgba(160, 208, 255, 0.2);
  border: 2px solid rgba(160, 208, 255, 0.6);
  color: #a0d0ff;
}

.node-icon {
  font-size: 18px;
}

.timeline-content {
  flex: 1;
  padding: 8px 15px;
  background: rgba(0, 40, 80, 0.4);
  border-radius: 8px;
  border: 1px solid rgba(0, 150, 255, 0.2);
}

.timeline-title {
  color: #e0f7ff;
  font-size: 14px;
  font-weight: 600;
  margin-bottom: 4px;
}

.timeline-desc {
  color: rgba(160, 208, 255, 0.8);
  font-size: 12px;
  margin-bottom: 4px;
}

.timeline-time {
  color: rgba(160, 208, 255, 0.6);
  font-size: 11px;
}

.timeline-connector {
  position: absolute;
  left: -11px;
  top: 40px;
  width: 2px;
  height: calc(100% + 30px);
  background: rgba(0, 150, 255, 0.3);
}

/* 供应商地图 */
.supplier-map {
  background: linear-gradient(135deg, rgba(0, 30, 60, 0.5), rgba(0, 20, 40, 0.7));
  border-radius: 12px;
  padding: 20px;
}

.map-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
}

.map-title {
  color: #00ffff;
  font-size: 16px;
  font-weight: 600;
}

.map-stats {
  display: flex;
  gap: 15px;
}

.map-stats .stat-item {
  color: rgba(160, 208, 255, 0.8);
  font-size: 12px;
}

.map-container {
  position: relative;
  width: 100%;
  height: 200px;
  background: rgba(0, 20, 40, 0.8);
  border-radius: 8px;
  border: 1px solid rgba(0, 150, 255, 0.3);
  margin-bottom: 20px;
  overflow: hidden;
}

.map-points {
  position: relative;
  width: 100%;
  height: 100%;
}

.supplier-point {
  position: absolute;
  width: 16px;
  height: 16px;
  border-radius: 50%;
  cursor: pointer;
  transform: translate(-50%, -50%);
  transition: all 0.3s;
}

.supplier-point:hover {
  transform: translate(-50%, -50%) scale(1.5);
  z-index: 10;
}

.supplier-point.excellent {
  background: rgba(0, 255, 136, 0.6);
  box-shadow: 0 0 15px rgba(0, 255, 136, 0.4);
}

.supplier-point.good {
  background: rgba(0, 168, 232, 0.6);
  box-shadow: 0 0 15px rgba(0, 168, 232, 0.4);
}

.supplier-point.normal {
  background: rgba(160, 208, 255, 0.6);
  box-shadow: 0 0 15px rgba(160, 208, 255, 0.4);
}

.point-tooltip {
  position: absolute;
  bottom: 100%;
  left: 50%;
  transform: translateX(-50%);
  background: rgba(0, 30, 60, 0.95);
  color: #e0f7ff;
  padding: 8px 12px;
  border-radius: 6px;
  font-size: 12px;
  white-space: nowrap;
  opacity: 0;
  transition: opacity 0.3s;
  pointer-events: none;
  border: 1px solid rgba(0, 150, 255, 0.3);
  z-index: 100;
}

.supplier-point:hover .point-tooltip {
  opacity: 1;
}

.tooltip-name {
  font-weight: 600;
  color: #00ffff;
  margin-bottom: 4px;
}

.tooltip-desc,
.tooltip-location {
  margin-bottom: 2px;
  color: rgba(160, 208, 255, 0.8);
}

/* 图例 */
.map-legend {
  padding: 15px;
  background: rgba(0, 40, 80, 0.4);
  border-radius: 8px;
}

.legend-title {
  color: #a0d0ff;
  font-size: 14px;
  font-weight: 600;
  margin-bottom: 10px;
}

.legend-items {
  display: flex;
  gap: 20px;
}

.legend-item {
  display: flex;
  align-items: center;
  gap: 8px;
}

.legend-color {
  width: 16px;
  height: 16px;
  border-radius: 50%;
}

.legend-color.excellent {
  background: rgba(0, 255, 136, 0.6);
  box-shadow: 0 0 8px rgba(0, 255, 136, 0.4);
}

.legend-color.good {
  background: rgba(0, 168, 232, 0.6);
  box-shadow: 0 0 8px rgba(0, 168, 232, 0.4);
}

.legend-color.normal {
  background: rgba(160, 208, 255, 0.6);
  box-shadow: 0 0 8px rgba(160, 208, 255, 0.4);
}

.legend-text {
  color: rgba(160, 208, 255, 0.8);
  font-size: 12px;
}

/* 控制面板 */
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

/* 动画 */
@keyframes pulse {
  0%, 100% {
    box-shadow: 0 0 0 0 rgba(0, 168, 232, 0.4);
  }
  50% {
    box-shadow: 0 0 0 8px rgba(0, 168, 232, 0);
  }
}

/* 响应式调整 */
@media (max-width: 1200px) {
  .seed-grid {
    grid-template-columns: 1fr;
  }

  .trace-info-grid {
    grid-template-columns: repeat(2, 1fr);
  }

  .legend-items {
    flex-wrap: wrap;
    gap: 15px;
  }

  .panel-controls {
    grid-template-columns: repeat(2, 1fr);
  }
}

@media (max-width: 768px) {
  .stats-grid {
    grid-template-columns: repeat(2, 1fr);
  }

  .page-header {
    flex-direction: column;
    gap: 15px;
  }

  .header-actions {
    width: 100%;
    justify-content: flex-start;
  }

  .trace-info-grid {
    grid-template-columns: 1fr;
  }

  .quick-search {
    flex-direction: column;
  }

  .form-actions {
    flex-direction: column;
  }

  .panel-controls {
    grid-template-columns: 1fr;
  }
}

@media (max-width: 480px) {
  .stats-grid {
    grid-template-columns: 1fr;
  }

  .legend-items {
    flex-direction: column;
    gap: 10px;
  }
}
</style>