<!-- src/views/blockchain/FullTraceability.vue -->
<template>
  <div class="page-container">
    <!-- 页面标题 -->
    <div class="page-header">
      <div class="header-content">
        <h1 class="page-title">全链条溯源</h1>
        <p class="page-subtitle">基于区块链技术的水产品全生命周期溯源管理</p>
      </div>
      <div class="header-actions">
        <el-button type="primary" :icon="Plus" @click="addTraceability">添加溯源</el-button>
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

    <!-- 溯源概览 -->
    <div class="stats-grid">
      <div class="stat-item trace-stat">
        <div class="stat-icon">📦</div>
        <div class="stat-value">{{ totalProducts }}</div>
        <div class="stat-label">溯源产品数</div>
        <div class="stat-trend positive">+15.2%</div>
      </div>
      <div class="stat-item trace-stat">
        <div class="stat-icon">📋</div>
        <div class="stat-value">{{ totalTransactions }}</div>
        <div class="stat-label">溯源交易数</div>
        <div class="stat-trend positive">+25.8%</div>
      </div>
      <div class="stat-item trace-stat">
        <div class="stat-icon">🔗</div>
        <div class="stat-value">{{ totalBlocks }}</div>
        <div class="stat-label">区块数</div>
        <div class="stat-trend positive">+12.5%</div>
      </div>
      <div class="stat-item trace-stat">
        <div class="stat-value">{{ queryCount }}次</div>
        <div class="stat-label">今日查询</div>
        <div class="stat-trend positive">+8.5%</div>
      </div>
    </div>

    <!-- 主要内容区域 -->
    <div class="content-grid trace-grid">
      <!-- 左侧：溯源管理 -->
      <div class="left-column">
        <div class="tech-card">
          <div class="card-header">
            <h3>溯源管理</h3>
            <div class="card-actions">
              <el-input v-model="traceSearch" placeholder="搜索溯源..." size="small" style="width: 180px;" clearable>
                <template #prefix>
                  <el-icon><Search /></el-icon>
                </template>
              </el-input>
              <el-select v-model="traceType" size="small" style="width: 120px;">
                <el-option label="全部类型" value="all" />
                <el-option label="草鱼" value="grass" />
                <el-option label="罗非鱼" value="tilapia" />
                <el-option label="南美白对虾" value="shrimp" />
              </el-select>
            </div>
          </div>
          <div class="card-body">
            <div class="trace-table">
              <el-table :data="filteredTraces" class="data-table" style="width: 100%" stripe>
                <el-table-column type="selection" width="55" />
                <el-table-column prop="id" label="溯源ID" width="150" />
                <el-table-column prop="productName" label="产品名称" width="200">
                  <template #default="scope">
                    <div class="product-info">
                      <div class="product-name">{{ scope.row.productName }}</div>
                      <div class="product-type">{{ scope.row.productType }}</div>
                    </div>
                  </template>
                </el-table-column>
                <el-table-column prop="batchNumber" label="批次号" width="120" />
                <el-table-column prop="productionDate" label="生产日期" width="150" />
                <el-table-column prop="status" label="状态" width="100">
                  <template #default="scope">
                    <el-tag :type="getStatusType(scope.row.status)">{{ scope.row.status }}</el-tag>
                  </template>
                </el-table-column>
                <el-table-column prop="blockHeight" label="区块高度" width="120" />
                <el-table-column label="操作" width="150" fixed="right">
                  <template #default="scope">
                    <el-button size="small" @click="viewTrace(scope.row)">详情</el-button>
                    <el-button size="small" type="primary" @click="traceProduct(scope.row)">溯源</el-button>
                  </template>
                </el-table-column>
              </el-table>
            </div>

            <div class="table-actions">
              <el-button type="primary" :icon="Plus" @click="batchTrace">批量溯源</el-button>
              <el-button type="success" :icon="Download" @click="exportTraces">导出溯源</el-button>
              <el-button type="warning" :icon="Share" @click="shareTrace">分享</el-button>
            </div>
          </div>
        </div>

        <!-- 溯源历史 -->
        <div class="tech-card">
          <div class="card-header">
            <h3>溯源历史</h3>
            <div class="card-actions">
              <el-button type="text" :icon="Refresh" @click="refreshTraceHistory">刷新</el-button>
            </div>
          </div>
          <div class="card-body">
            <div class="trace-history">
              <div v-for="history in traceHistory" :key="history.id" class="history-item">
                <div class="history-header">
                  <div class="history-title">{{ history.productName }}</div>
                  <div class="history-status">{{ history.status }}</div>
                </div>
                <div class="history-content">
                  <div class="history-desc">{{ history.description }}</div>
                  <div class="history-meta">
                    <span class="history-traceId">{{ history.traceId }}</span>
                    <span class="history-date">{{ history.traceDate }}</span>
                    <span class="history-block">区块: {{ history.blockHeight }}</span>
                  </div>
                </div>
                <div class="history-actions">
                  <el-button size="small" @click="viewHistory(history)">查看</el-button>
                  <el-button size="small" type="primary" @click="repeatTrace(history)">重复</el-button>
                </div>
              </div>
            </div>
          </div>
        </div>
      </div>

      <!-- 右侧：溯源详情与区块链状态 -->
      <div class="right-column">
        <!-- 溯源详情 -->
        <div class="tech-card">
          <div class="card-header">
            <h3>溯源详情</h3>
            <div class="card-actions">
              <el-input v-model="traceIdInput" placeholder="输入溯源ID..." size="small" style="width: 200px;" clearable>
                <template #append>
                  <el-button @click="searchTrace">查询</el-button>
                </template>
              </el-input>
            </div>
          </div>
          <div class="card-body">
            <div class="trace-detail" v-if="selectedTrace">
              <div class="detail-header">
                <div class="detail-title">{{ selectedTrace.productName }}</div>
                <div class="detail-id">{{ selectedTrace.id }}</div>
              </div>
              <div class="detail-content">
                <div class="detail-item">
                  <div class="detail-label">产品类型</div>
                  <div class="detail-value">{{ selectedTrace.productType }}</div>
                </div>
                <div class="detail-item">
                  <div class="detail-label">批次号</div>
                  <div class="detail-value">{{ selectedTrace.batchNumber }}</div>
                </div>
                <div class="detail-item">
                  <div class="detail-label">生产日期</div>
                  <div class="detail-value">{{ selectedTrace.productionDate }}</div>
                </div>
                <div class="detail-item">
                  <div class="detail-label">生产地点</div>
                  <div class="detail-value">{{ selectedTrace.productionLocation }}</div>
                </div>
                <div class="detail-item">
                  <div class="detail-label">状态</div>
                  <div class="detail-value">{{ selectedTrace.status }}</div>
                </div>
                <div class="detail-item">
                  <div class="detail-label">区块高度</div>
                  <div class="detail-value">{{ selectedTrace.blockHeight }}</div>
                </div>
              </div>
              <div class="detail-actions">
                <el-button type="primary" @click="viewFullTrace(selectedTrace)">查看全链路</el-button>
              </div>
            </div>
            <div class="no-data" v-else>
              请选择一个产品或输入溯源ID进行查询
            </div>
          </div>
        </div>

        <!-- 区块链状态 -->
        <div class="tech-card">
          <div class="card-header">
            <h3>区块链状态</h3>
            <div class="card-actions">
              <el-button type="text" :icon="Refresh" @click="refreshBlockchainStatus">刷新</el-button>
            </div>
          </div>
          <div class="card-body">
            <div class="blockchain-status">
              <div class="status-item">
                <div class="status-label">区块高度</div>
                <div class="status-value">{{ blockchainStatus.blockHeight }}</div>
              </div>
              <div class="status-item">
                <div class="status-label">最新区块哈希</div>
                <div class="status-value">{{ blockchainStatus.latestBlockHash }}</div>
              </div>
              <div class="status-item">
                <div class="status-label">交易数量</div>
                <div class="status-value">{{ blockchainStatus.transactionCount }}</div>
              </div>
              <div class="status-item">
                <div class="status-label">网络状态</div>
                <div class="status-value">{{ blockchainStatus.networkStatus }}</div>
              </div>
              <div class="status-item">
                <div class="status-label">节点数</div>
                <div class="status-value">{{ blockchainStatus.nodeCount }}</div>
              </div>
            </div>
          </div>
        </div>

        <!-- 溯源节点 -->
        <div class="tech-card">
          <div class="card-header">
            <h3>溯源节点</h3>
            <div class="card-actions">
              <el-button type="text" :icon="Plus" @click="addNode">添加</el-button>
            </div>
          </div>
          <div class="card-body">
            <div class="node-list">
              <div v-for="node in nodes" :key="node.id" class="node-item" :class="node.status">
                <div class="node-info">
                  <div class="node-name">{{ node.name }}</div>
                  <div class="node-address">{{ node.address }}</div>
                  <div class="node-status">{{ node.status }}</div>
                </div>
                <div class="node-actions">
                  <el-button size="small" @click="viewNode(node)">查看</el-button>
                  <el-button size="small" type="primary" @click="connectNode(node)">连接</el-button>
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
          <div class="control-label">溯源精度</div>
          <el-select v-model="tracePrecision" size="small" style="width: 140px;">
            <el-option label="高" value="high" />
            <el-option label="中" value="medium" />
            <el-option label="低" value="low" />
          </el-select>
        </div>
        <div class="control-group">
          <div class="control-label">溯源类型</div>
          <el-select v-model="traceTypeControl" size="small" style="width: 140px;">
            <el-option label="全链路" value="full" />
            <el-option label="生产环节" value="production" />
            <el-option label="流通环节" value="circulation" />
          </el-select>
        </div>
        <div class="control-group">
          <div class="control-label">自动溯源</div>
          <el-switch v-model="autoTrace" active-text="开启" inactive-text="关闭" />
        </div>
        <div class="control-group">
          <div class="control-label">数据加密</div>
          <el-switch v-model="dataEncryption" active-text="开启" inactive-text="关闭" />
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
const traceSearch = ref('')
const traceType = ref('all')
const traceIdInput = ref('')
const tracePrecision = ref('high')
const traceTypeControl = ref('full')
const autoTrace = ref(true)
const dataEncryption = ref(true)
const totalProducts = ref(245)
const totalTransactions = ref(1250)
const totalBlocks = ref(85)
const queryCount = ref(125)
const selectedTrace = ref(null)

// 溯源数据
const traces = reactive([
  { id: 'TR-001', productName: '草鱼', productType: '淡水鱼', batchNumber: 'GC20240101', productionDate: '2024-01-01', status: '已完成', blockHeight: 85, productionLocation: '恒兴惠州海域' },
  { id: 'TR-002', productName: '罗非鱼', productType: '淡水鱼', batchNumber: 'LF20240102', productionDate: '2024-01-02', status: '已完成', blockHeight: 84, productionLocation: '太二河源海域' },
  { id: 'TR-003', productName: '南美白对虾', productType: '虾类', batchNumber: 'XM20240103', productionDate: '2024-01-03', status: '已完成', blockHeight: 83, productionLocation: '恒兴南沙海域' },
  { id: 'TR-004', productName: '鲈鱼', productType: '淡水鱼', batchNumber: 'LY20240104', productionDate: '2024-01-04', status: '进行中', blockHeight: 82, productionLocation: '太二河源海域' },
  { id: 'TR-005', productName: '鲤鱼', productType: '淡水鱼', batchNumber: 'LY20240105', productionDate: '2024-01-05', status: '待处理', blockHeight: 0, productionLocation: '恒兴惠州海域' },
  { id: 'TR-006', productName: '泥鳅', productType: '特种水产', batchNumber: 'NQ20240106', productionDate: '2024-01-06', status: '待处理', blockHeight: 0, productionLocation: '太二河源海域' }
])

// 溯源历史
const traceHistory = reactive([
  { id: 1, productName: '草鱼', traceId: 'TR-001', description: '完成全链路溯源，数据已上链', traceDate: '2024-01-01', blockHeight: 85, status: '已完成' },
  { id: 2, productName: '罗非鱼', traceId: 'TR-002', description: '完成全链路溯源，数据已上链', traceDate: '2024-01-02', blockHeight: 84, status: '已完成' },
  { id: 3, productName: '南美白对虾', traceId: 'TR-003', description: '完成全链路溯源，数据已上链', traceDate: '2024-01-03', blockHeight: 83, status: '已完成' }
])

// 区块链状态
const blockchainStatus = reactive({
  blockHeight: 85,
  latestBlockHash: '0x1a2b3c4d5e6f7g8h9i0j',
  transactionCount: 1250,
  networkStatus: '正常',
  nodeCount: 5
})

// 节点列表
const nodes = reactive([
  { id: 1, name: '恒兴节点', address: '192.168.1.100:8545', status: '在线' },
  { id: 2, name: '太二节点', address: '192.168.1.101:8545', status: '在线' },
  { id: 3, name: '南沙节点', address: '192.168.1.102:8545', status: '在线' }
])

// 计算属性
const filteredTraces = computed(() => {
  let result = traces
  if (traceSearch.value) {
    result = result.filter(item =>
        item.productName.toLowerCase().includes(traceSearch.value.toLowerCase()) ||
        item.id.toLowerCase().includes(traceSearch.value.toLowerCase())
    )
  }
  if (traceType.value !== 'all') {
    const typeMap = {
      'grass': '草鱼',
      'tilapia': '罗非鱼',
      'shrimp': '南美白对虾'
    }
    result = result.filter(item => item.productName === typeMap[traceType.value])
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

const addTraceability = () => {
  ElMessageBox.prompt('请输入产品名称', '添加溯源', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
  }).then(({ value }) => {
    if (value) {
      ElMessage.success(`已添加溯源: ${value}`)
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

const viewTrace = (trace) => {
  selectedTrace.value = trace
  ElMessage.info(`查看溯源详情: ${trace.productName}`)
}

const traceProduct = (trace) => {
  ElMessage.success(`开始溯源: ${trace.productName}`)
}

const batchTrace = () => {
  ElMessage.success('批量溯源已启动')
}

const exportTraces = () => {
  ElMessage.success('溯源数据导出成功')
}

const shareTrace = () => {
  ElMessage.success('溯源数据分享成功')
}

const refreshTraceHistory = () => {
  ElMessage.success('溯源历史已刷新')
}

const viewHistory = (history) => {
  ElMessage.info(`查看溯源历史: ${history.productName}`)
}

const repeatTrace = (history) => {
  ElMessage.success(`重复溯源: ${history.productName}`)
}

const searchTrace = () => {
  if (traceIdInput.value) {
    const trace = traces.find(t => t.id === traceIdInput.value)
    if (trace) {
      selectedTrace.value = trace
      ElMessage.success(`找到溯源记录: ${trace.productName}`)
    } else {
      ElMessage.warning('未找到溯源记录')
    }
  }
}

const viewFullTrace = (trace) => {
  ElMessage.info(`查看全链路溯源: ${trace.productName}`)
}

const refreshBlockchainStatus = () => {
  ElMessage.success('区块链状态已刷新')
}

const addNode = () => {
  ElMessageBox.prompt('请输入节点名称', '添加节点', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
  }).then(({ value }) => {
    if (value) {
      ElMessage.success(`已添加节点: ${value}`)
    }
  })
}

const viewNode = (node) => {
  ElMessage.info(`查看节点详情: ${node.name}`)
}

const connectNode = (node) => {
  ElMessage.success(`连接节点: ${node.name}`)
}

const saveSettings = () => {
  ElMessage.success('溯源设置已保存')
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

/* 溯源概览卡片 */
.trace-stat {
  background: linear-gradient(135deg, rgba(0, 168, 232, 0.25), rgba(0, 100, 200, 0.35));
}

/* 布局调整 */
.trace-grid {
  display: grid;
  grid-template-columns: 2fr 1fr;
  gap: 20px;
  margin-bottom: 20px;
}

/* 溯源表格样式 */
.product-info {
  line-height: 1.4;
}

.product-name {
  color: #e0f7ff;
  font-weight: 500;
}

.product-type {
  color: rgba(160, 208, 255, 0.6);
  font-size: 11px;
}

.table-actions {
  display: flex;
  gap: 10px;
  margin-top: 20px;
  flex-wrap: wrap;
}

/* 溯源历史样式 */
.trace-history {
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

/* 溯源详情样式 */
.trace-detail {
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

/* 区块链状态样式 */
.blockchain-status {
  display: flex;
  flex-direction: column;
  gap: 10px;
}

.status-item {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 10px;
  background: rgba(0, 30, 60, 0.4);
  border: 1px solid rgba(0, 150, 255, 0.2);
  border-radius: 8px;
}

.status-label {
  color: rgba(160, 208, 255, 0.7);
  font-size: 12px;
}

.status-value {
  color: #00ffff;
  font-size: 12px;
  font-weight: 600;
}

/* 节点列表样式 */
.node-list {
  display: flex;
  flex-direction: column;
  gap: 10px;
}

.node-item {
  background: rgba(0, 30, 60, 0.4);
  border: 1px solid rgba(0, 150, 255, 0.2);
  border-radius: 8px;
  padding: 12px;
  display: flex;
  justify-content: space-between;
  align-items: center;
  transition: all 0.3s;
}

.node-item:hover {
  background: rgba(0, 168, 232, 0.1);
}

.node-item.在线 {
  border-left: 3px solid #00ff88;
}

.node-item.离线 {
  border-left: 3px solid #ff4d4f;
}

.node-info {
  flex: 1;
}

.node-name {
  color: #e0f7ff;
  font-size: 13px;
  font-weight: 600;
  margin-bottom: 3px;
}

.node-address {
  color: rgba(160, 208, 255, 0.6);
  font-size: 11px;
  margin-bottom: 3px;
}

.node-status {
  color: #00ffff;
  font-size: 12px;
  font-weight: 600;
}

.node-actions {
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
  .trace-grid {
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