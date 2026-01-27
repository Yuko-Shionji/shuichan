<!-- src/views/blockchain/SmartContract.vue -->
<template>
  <div class="page-container">
    <!-- 页面标题 -->
    <div class="page-header">
      <div class="header-content">
        <h1 class="page-title">智能合约</h1>
        <p class="page-subtitle">基于区块链的智能合约管理与执行</p>
      </div>
      <div class="header-actions">
        <el-button type="primary" :icon="Plus" @click="addContract">添加合约</el-button>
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

    <!-- 合约概览 -->
    <div class="stats-grid">
      <div class="stat-item contract-stat">
        <div class="stat-icon">📜</div>
        <div class="stat-value">{{ totalContracts }}</div>
        <div class="stat-label">总合约数</div>
        <div class="stat-trend positive">+12</div>
      </div>
      <div class="stat-item contract-stat">
        <div class="stat-icon">📊</div>
        <div class="stat-value">{{ activeContracts }}</div>
        <div class="stat-label">活跃合约</div>
        <div class="stat-trend positive">+8</div>
      </div>
      <div class="stat-item contract-stat">
        <div class="stat-icon">🔗</div>
        <div class="stat-value">{{ totalTransactions }}</div>
        <div class="stat-label">合约交易数</div>
        <div class="stat-trend positive">+25</div>
      </div>
      <div class="stat-item contract-stat">
        <div class="stat-value">{{ gasUsed }} ETH</div>
        <div class="stat-label">Gas消耗</div>
        <div class="stat-trend negative">-5.2%</div>
      </div>
    </div>

    <!-- 主要内容区域 -->
    <div class="content-grid contract-grid">
      <!-- 左侧：合约管理 -->
      <div class="left-column">
        <div class="tech-card">
          <div class="card-header">
            <h3>合约管理</h3>
            <div class="card-actions">
              <el-input v-model="contractSearch" placeholder="搜索合约..." size="small" style="width: 180px;" clearable>
                <template #prefix>
                  <el-icon><Search /></el-icon>
                </template>
              </el-input>
              <el-select v-model="contractType" size="small" style="width: 120px;">
                <el-option label="全部类型" value="all" />
                <el-option label="溯源合约" value="traceability" />
                <el-option label="交易合约" value="transaction" />
                <el-option label="权限合约" value="permission" />
              </el-select>
            </div>
          </div>
          <div class="card-body">
            <div class="contract-table">
              <el-table :data="filteredContracts" class="data-table" style="width: 100%" stripe>
                <el-table-column type="selection" width="55" />
                <el-table-column prop="id" label="合约ID" width="150" />
                <el-table-column prop="name" label="合约名称" width="200">
                  <template #default="scope">
                    <div class="contract-info">
                      <div class="contract-name">{{ scope.row.name }}</div>
                      <div class="contract-type">{{ scope.row.type }}</div>
                    </div>
                  </template>
                </el-table-column>
                <el-table-column prop="address" label="合约地址" width="300" />
                <el-table-column prop="status" label="状态" width="100">
                  <template #default="scope">
                    <el-tag :type="getStatusType(scope.row.status)">{{ scope.row.status }}</el-tag>
                  </template>
                </el-table-column>
                <el-table-column prop="deployDate" label="部署日期" width="150" />
                <el-table-column label="操作" width="150" fixed="right">
                  <template #default="scope">
                    <el-button size="small" @click="viewContract(scope.row)">详情</el-button>
                    <el-button size="small" type="primary" @click="executeContract(scope.row)">执行</el-button>
                  </template>
                </el-table-column>
              </el-table>
            </div>

            <div class="table-actions">
              <el-button type="primary" :icon="Plus" @click="batchExecute">批量执行</el-button>
              <el-button type="success" :icon="Download" @click="exportContracts">导出合约</el-button>
              <el-button type="warning" :icon="Share" @click="shareContract">分享</el-button>
            </div>
          </div>
        </div>

        <!-- 合约执行历史 -->
        <div class="tech-card">
          <div class="card-header">
            <h3>合约执行历史</h3>
            <div class="card-actions">
              <el-button type="text" :icon="Refresh" @click="refreshExecutionHistory">刷新</el-button>
            </div>
          </div>
          <div class="card-body">
            <div class="execution-history">
              <div v-for="history in executionHistory" :key="history.id" class="history-item">
                <div class="history-header">
                  <div class="history-title">{{ history.contractName }}</div>
                  <div class="history-status">{{ history.status }}</div>
                </div>
                <div class="history-content">
                  <div class="history-desc">{{ history.description }}</div>
                  <div class="history-meta">
                    <span class="history-contractId">{{ history.contractId }}</span>
                    <span class="history-date">{{ history.executionDate }}</span>
                    <span class="history-txHash">交易哈希: {{ history.transactionHash }}</span>
                  </div>
                </div>
                <div class="history-actions">
                  <el-button size="small" @click="viewExecution(history)">查看</el-button>
                  <el-button size="small" type="primary" @click="repeatExecution(history)">重复</el-button>
                </div>
              </div>
            </div>
          </div>
        </div>
      </div>

      <!-- 右侧：合约详情与交易记录 -->
      <div class="right-column">
        <!-- 合约详情 -->
        <div class="tech-card">
          <div class="card-header">
            <h3>合约详情</h3>
            <div class="card-actions">
              <el-input v-model="contractAddressInput" placeholder="输入合约地址..." size="small" style="width: 200px;" clearable>
                <template #append>
                  <el-button @click="searchContract">查询</el-button>
                </template>
              </el-input>
            </div>
          </div>
          <div class="card-body">
            <div class="contract-detail" v-if="selectedContract">
              <div class="detail-header">
                <div class="detail-title">{{ selectedContract.name }}</div>
                <div class="detail-address">{{ selectedContract.address }}</div>
              </div>
              <div class="detail-content">
                <div class="detail-item">
                  <div class="detail-label">合约类型</div>
                  <div class="detail-value">{{ selectedContract.type }}</div>
                </div>
                <div class="detail-item">
                  <div class="detail-label">状态</div>
                  <div class="detail-value">{{ selectedContract.status }}</div>
                </div>
                <div class="detail-item">
                  <div class="detail-label">部署日期</div>
                  <div class="detail-value">{{ selectedContract.deployDate }}</div>
                </div>
                <div class="detail-item">
                  <div class="detail-label">版本</div>
                  <div class="detail-value">{{ selectedContract.version }}</div>
                </div>
                <div class="detail-item">
                  <div class="detail-label">创作者</div>
                  <div class="detail-value">{{ selectedContract.creator }}</div>
                </div>
              </div>
              <div class="detail-actions">
                <el-button type="primary" @click="deployContract(selectedContract)">部署</el-button>
                <el-button type="success" @click="testContract(selectedContract)">测试</el-button>
              </div>
            </div>
            <div class="no-data" v-else>
              请选择一个合约或输入合约地址进行查询
            </div>
          </div>
        </div>

        <!-- 交易记录 -->
        <div class="tech-card">
          <div class="card-header">
            <h3>交易记录</h3>
            <div class="card-actions">
              <el-button type="text" :icon="Refresh" @click="refreshTransactions">刷新</el-button>
            </div>
          </div>
          <div class="card-body">
            <div class="transaction-list">
              <div v-for="transaction in transactions" :key="transaction.id" class="transaction-item">
                <div class="transaction-info">
                  <div class="transaction-hash">{{ transaction.hash }}</div>
                  <div class="transaction-contract">{{ transaction.contractName }}</div>
                  <div class="transaction-status" :class="transaction.status">{{ transaction.status }}</div>
                </div>
                <div class="transaction-actions">
                  <el-button size="small" @click="viewTransaction(transaction)">查看</el-button>
                </div>
              </div>
            </div>
          </div>
        </div>

        <!-- 合约模板 -->
        <div class="tech-card">
          <div class="card-header">
            <h3>合约模板</h3>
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
      <div class="panel-title">合约设置</div>
      <div class="panel-controls">
        <div class="control-group">
          <div class="control-label">Gas价格</div>
          <el-select v-model="gasPrice" size="small" style="width: 140px;">
            <el-option label="低" value="low" />
            <el-option label="中" value="medium" />
            <el-option label="高" value="high" />
          </el-select>
        </div>
        <div class="control-group">
          <div class="control-label">部署网络</div>
          <el-select v-model="deployNetwork" size="small" style="width: 140px;">
            <el-option label="主网" value="mainnet" />
            <el-option label="测试网" value="testnet" />
            <el-option label="本地" value="local" />
          </el-select>
        </div>
        <div class="control-group">
          <div class="control-label">自动部署</div>
          <el-switch v-model="autoDeploy" active-text="开启" inactive-text="关闭" />
        </div>
        <div class="control-group">
          <div class="control-label">智能执行</div>
          <el-switch v-model="autoExecute" active-text="开启" inactive-text="关闭" />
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
const contractSearch = ref('')
const contractType = ref('all')
const contractAddressInput = ref('')
const gasPrice = ref('medium')
const deployNetwork = ref('testnet')
const autoDeploy = ref(false)
const autoExecute = ref(false)
const totalContracts = ref(25)
const activeContracts = ref(18)
const totalTransactions = ref(125)
const gasUsed = ref('0.5')
const selectedContract = ref(null)

// 合约数据
const contracts = reactive([
  { id: 'C-001', name: '溯源合约V1.0', type: '溯源合约', address: '0x1a2b3c4d5e6f7g8h9i0j', status: '已部署', deployDate: '2024-01-01', version: '1.0', creator: 'admin' },
  { id: 'C-002', name: '交易合约V1.0', type: '交易合约', address: '0x2a3b4c5d6e7f8g9h0i1j', status: '已部署', deployDate: '2024-01-02', version: '1.0', creator: 'admin' },
  { id: 'C-003', name: '权限合约V1.0', type: '权限合约', address: '0x3a4b5c6d7e8f9g0h1i2j', status: '已部署', deployDate: '2024-01-03', version: '1.0', creator: 'admin' },
  { id: 'C-004', name: '溯源合约V2.0', type: '溯源合约', address: '0x4a5b6c7d8e9f0g1h2i3j', status: '未部署', deployDate: '', version: '2.0', creator: 'admin' },
  { id: 'C-005', name: '交易合约V2.0', type: '交易合约', address: '0x5a6b7c8d9e0f1g2h3i4j', status: '未部署', deployDate: '', version: '2.0', creator: 'admin' },
  { id: 'C-006', name: '权限合约V2.0', type: '权限合约', address: '0x6a7b8c9d0e1f2g3h4i5j', status: '未部署', deployDate: '', version: '2.0', creator: 'admin' }
])

// 执行历史
const executionHistory = reactive([
  { id: 1, contractName: '溯源合约V1.0', contractId: 'C-001', description: '执行溯源合约，记录产品信息', executionDate: '2024-01-01', transactionHash: '0x11223344556677889900', status: '成功' },
  { id: 2, contractName: '交易合约V1.0', contractId: 'C-002', description: '执行交易合约，完成产品交易', executionDate: '2024-01-02', transactionHash: '0x22334455667788990011', status: '成功' },
  { id: 3, contractName: '权限合约V1.0', contractId: 'C-003', description: '执行权限合约，验证用户权限', executionDate: '2024-01-03', transactionHash: '0x33445566778899001122', status: '成功' }
])

// 交易记录
const transactions = reactive([
  { id: 1, hash: '0x11223344556677889900', contractName: '溯源合约V1.0', status: '成功' },
  { id: 2, hash: '0x22334455667788990011', contractName: '交易合约V1.0', status: '成功' },
  { id: 3, hash: '0x33445566778899001122', contractName: '权限合约V1.0', status: '成功' }
])

// 合约模板
const templates = reactive([
  { id: 1, name: '基础溯源合约', type: '溯源合约', description: '用于记录产品基础信息的溯源合约' },
  { id: 2, name: '标准交易合约', type: '交易合约', description: '用于完成产品交易的标准合约' },
  { id: 3, name: '权限管理合约', type: '权限合约', description: '用于管理用户权限的合约' }
])

// 计算属性
const filteredContracts = computed(() => {
  let result = contracts
  if (contractSearch.value) {
    result = result.filter(item =>
        item.name.toLowerCase().includes(contractSearch.value.toLowerCase()) ||
        item.id.toLowerCase().includes(contractSearch.value.toLowerCase())
    )
  }
  if (contractType.value !== 'all') {
    const typeMap = {
      'traceability': '溯源合约',
      'transaction': '交易合约',
      'permission': '权限合约'
    }
    result = result.filter(item => item.type === typeMap[contractType.value])
  }
  return result
})

// 方法
const getStatusType = (status) => {
  const statusMap = {
    '已部署': 'success',
    '未部署': 'info'
  }
  return statusMap[status] || 'info'
}

const addContract = () => {
  ElMessageBox.prompt('请输入合约名称', '添加合约', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
  }).then(({ value }) => {
    if (value) {
      ElMessage.success(`已添加合约: ${value}`)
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

const viewContract = (contract) => {
  selectedContract.value = contract
  ElMessage.info(`查看合约详情: ${contract.name}`)
}

const executeContract = (contract) => {
  ElMessage.success(`执行合约: ${contract.name}`)
}

const batchExecute = () => {
  ElMessage.success('批量执行已启动')
}

const exportContracts = () => {
  ElMessage.success('合约数据导出成功')
}

const shareContract = () => {
  ElMessage.success('合约数据分享成功')
}

const refreshExecutionHistory = () => {
  ElMessage.success('执行历史已刷新')
}

const viewExecution = (history) => {
  ElMessage.info(`查看执行历史: ${history.contractName}`)
}

const repeatExecution = (history) => {
  ElMessage.success(`重复执行: ${history.contractName}`)
}

const searchContract = () => {
  if (contractAddressInput.value) {
    const contract = contracts.find(c => c.address === contractAddressInput.value)
    if (contract) {
      selectedContract.value = contract
      ElMessage.success(`找到合约: ${contract.name}`)
    } else {
      ElMessage.warning('未找到合约')
    }
  }
}

const deployContract = (contract) => {
  ElMessage.success(`部署合约: ${contract.name}`)
}

const testContract = (contract) => {
  ElMessage.info(`测试合约: ${contract.name}`)
}

const refreshTransactions = () => {
  ElMessage.success('交易记录已刷新')
}

const viewTransaction = (transaction) => {
  ElMessage.info(`查看交易记录: ${transaction.hash}`)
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
  ElMessage.success('合约设置已保存')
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

/* 合约概览卡片 */
.contract-stat {
  background: linear-gradient(135deg, rgba(0, 168, 232, 0.25), rgba(0, 100, 200, 0.35));
}

/* 布局调整 */
.contract-grid {
  display: grid;
  grid-template-columns: 2fr 1fr;
  gap: 20px;
  margin-bottom: 20px;
}

/* 合约表格样式 */
.contract-info {
  line-height: 1.4;
}

.contract-name {
  color: #e0f7ff;
  font-weight: 500;
}

.contract-type {
  color: rgba(160, 208, 255, 0.6);
  font-size: 11px;
}

.table-actions {
  display: flex;
  gap: 10px;
  margin-top: 20px;
  flex-wrap: wrap;
}

/* 执行历史样式 */
.execution-history {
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

/* 合约详情样式 */
.contract-detail {
  background: rgba(0, 30, 60, 0.4);
  border: 1px solid rgba(0, 150, 255, 0.2);
  border-radius: 8px;
  padding: 15px;
}

.detail-header {
  display: flex;
  flex-direction: column;
  gap: 5px;
  margin-bottom: 15px;
}

.detail-title {
  color: #e0f7ff;
  font-size: 16px;
  font-weight: 600;
}

.detail-address {
  color: rgba(160, 208, 255, 0.6);
  font-size: 12px;
  word-break: break-all;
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
  gap: 10px;
}

.no-data {
  text-align: center;
  color: rgba(160, 208, 255, 0.5);
  padding: 40px 0;
}

/* 交易记录样式 */
.transaction-list {
  display: flex;
  flex-direction: column;
  gap: 10px;
}

.transaction-item {
  background: rgba(0, 30, 60, 0.4);
  border: 1px solid rgba(0, 150, 255, 0.2);
  border-radius: 8px;
  padding: 12px;
  display: flex;
  justify-content: space-between;
  align-items: center;
  transition: all 0.3s;
}

.transaction-item:hover {
  background: rgba(0, 168, 232, 0.1);
}

.transaction-info {
  flex: 1;
}

.transaction-hash {
  color: rgba(160, 208, 255, 0.6);
  font-size: 12px;
  word-break: break-all;
  margin-bottom: 5px;
}

.transaction-contract {
  color: #e0f7ff;
  font-size: 13px;
  font-weight: 600;
  margin-bottom: 5px;
}

.transaction-status {
  color: #00ffff;
  font-size: 12px;
  font-weight: 600;
}

.transaction-actions {
  flex-shrink: 0;
}

/* 合约模板样式 */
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
  .contract-grid {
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