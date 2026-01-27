<!-- src/views/supply-chain/SmartMaterials.vue -->
<template>
  <div class="page-container">
    <!-- 页面标题 -->
    <div class="page-header">
      <div class="header-content">
        <h1 class="page-title">智能物资管理</h1>
        <p class="page-subtitle">基于AI预测的物资采购、库存管理与消耗分析</p>
      </div>
      <div class="header-actions">
        <el-button type="primary" :icon="Plus" @click="addMaterial">添加物资</el-button>
        <el-button type="success" :icon="Download" @click="exportMaterials">导出物资</el-button>
        <el-button type="warning" :icon="Setting" @click="showSettings">设置</el-button>
        <el-button type="info" :icon="Refresh" @click="refreshData">刷新</el-button>
      </div>
    </div>

    <!-- 示范点信息 -->
    <div class="demo-site-info">
      <el-tag type="primary" effect="dark">恒兴示范点</el-tag>
      <el-tag type="success" effect="dark">太二示范点</el-tag>
    </div>

    <!-- 物资概览 -->
    <div class="stats-grid">
      <div class="stat-item material-stat">
        <div class="stat-icon">📦</div>
        <div class="stat-value">{{ totalMaterials }}</div>
        <div class="stat-label">总物资种类</div>
        <div class="stat-trend positive">+5</div>
      </div>
      <div class="stat-item material-stat">
        <div class="stat-icon">📊</div>
        <div class="stat-value">{{ totalInventory }}</div>
        <div class="stat-label">总库存量</div>
        <div class="stat-trend positive">+120</div>
      </div>
      <div class="stat-item material-stat">
        <div class="stat-icon">⚠️</div>
        <div class="stat-value">{{ lowStockCount }}</div>
        <div class="stat-label">低库存预警</div>
        <div class="stat-trend negative">-2</div>
      </div>
      <div class="stat-item material-stat">
        <div class="stat-icon">💰</div>
        <div class="stat-value">{{ inventoryValue }}</div>
        <div class="stat-label">库存价值</div>
        <div class="stat-trend positive">+5.2%</div>
      </div>
    </div>

    <!-- 主要内容区域 -->
    <div class="content-grid supply-grid">
      <!-- 左侧：物资管理 -->
      <div class="left-column">
        <div class="tech-card">
          <div class="card-header">
            <h3>物资管理</h3>
            <div class="card-actions">
              <el-input v-model="materialSearch" placeholder="搜索物资..." size="small" style="width: 180px;" clearable>
                <template #prefix>
                  <el-icon><Search /></el-icon>
                </template>
              </el-input>
              <el-select v-model="materialCategory" size="small" style="width: 120px;">
                <el-option label="全部类别" value="all" />
                <el-option label="饲料" value="feed" />
                <el-option label="药品" value="medicine" />
                <el-option label="设备" value="equipment" />
              </el-select>
            </div>
          </div>
          <div class="card-body">
            <div class="material-table">
              <el-table :data="filteredMaterials" class="data-table" style="width: 100%" stripe>
                <el-table-column type="selection" width="55" />
                <el-table-column prop="id" label="物资ID" width="120" />
                <el-table-column prop="name" label="物资名称" width="200">
                  <template #default="scope">
                    <div class="material-name">
                      <div class="name-text">{{ scope.row.name }}</div>
                      <div class="name-category">{{ scope.row.category }}</div>
                    </div>
                  </template>
                </el-table-column>
                <el-table-column prop="spec" label="规格" width="100" />
                <el-table-column prop="stock" label="库存量" width="100">
                  <template #default="scope">
                    <div class="stock-info">
                      <span :class="getStockClass(scope.row.stock, scope.row.minStock)">{{ scope.row.stock }}</span>
                      <span class="stock-unit">{{ scope.row.unit }}</span>
                    </div>
                  </template>
                </el-table-column>
                <el-table-column prop="minStock" label="最低库存" width="100" />
                <el-table-column prop="supplier" label="供应商" width="120" />
                <el-table-column prop="lastPurchaseDate" label="最后采购日期" width="150" />
                <el-table-column label="操作" width="150" fixed="right">
                  <template #default="scope">
                    <el-button size="small" @click="viewMaterial(scope.row)">详情</el-button>
                    <el-button size="small" type="primary" @click="purchaseMaterial(scope.row)">采购</el-button>
                  </template>
                </el-table-column>
              </el-table>
            </div>

            <div class="table-actions">
              <el-button type="primary" :icon="Plus" @click="batchPurchase">批量采购</el-button>
              <el-button type="success" :icon="Download" @click="exportMaterials">导出物资</el-button>
              <el-button type="warning" :icon="Edit" @click="editMaterials">编辑</el-button>
            </div>
          </div>
        </div>

        <!-- 采购历史 -->
        <div class="tech-card">
          <div class="card-header">
            <h3>采购历史</h3>
            <div class="card-actions">
              <el-button type="text" :icon="Refresh" @click="refreshPurchaseHistory">刷新</el-button>
            </div>
          </div>
          <div class="card-body">
            <div class="purchase-history">
              <div v-for="history in purchaseHistory" :key="history.id" class="history-item">
                <div class="history-header">
                  <div class="history-title">{{ history.materialName }}</div>
                  <div class="history-status" :class="history.status">{{ history.status }}</div>
                </div>
                <div class="history-details">
                  <div class="detail-item">
                    <span class="detail-label">采购数量:</span>
                    <span class="detail-value">{{ history.quantity }} {{ history.unit }}</span>
                  </div>
                  <div class="detail-item">
                    <span class="detail-label">采购日期:</span>
                    <span class="detail-value">{{ history.purchaseDate }}</span>
                  </div>
                  <div class="detail-item">
                    <span class="detail-label">供应商:</span>
                    <span class="detail-value">{{ history.supplier }}</span>
                  </div>
                  <div class="detail-item">
                    <span class="detail-label">采购金额:</span>
                    <span class="detail-value">{{ history.amount }}元</span>
                  </div>
                </div>
                <div class="history-actions">
                  <el-button size="small" @click="viewPurchaseDetail(history)">查看</el-button>
                  <el-button size="small" type="primary" @click="repeatPurchase(history)">重复采购</el-button>
                </div>
              </div>
            </div>
          </div>
        </div>
      </div>

      <!-- 右侧：库存预警与消耗分析 -->
      <div class="right-column">
        <!-- 库存预警 -->
        <div class="tech-card">
          <div class="card-header">
            <h3>库存预警</h3>
            <div class="card-actions">
              <el-button type="danger" size="small" :icon="Warning" @click="viewAllAlerts">查看全部</el-button>
            </div>
          </div>
          <div class="card-body">
            <div class="alert-list">
              <div v-for="alert in stockAlerts" :key="alert.id" class="alert-item" :class="alert.level">
                <div class="alert-icon">
                  <el-icon v-if="alert.level === 'critical'">
                    <WarningFilled />
                  </el-icon>
                  <el-icon v-else-if="alert.level === 'warning'">
                    <Warning />
                  </el-icon>
                  <el-icon v-else>
                    <InfoFilled />
                  </el-icon>
                </div>
                <div class="alert-content">
                  <div class="alert-title">{{ alert.materialName }}</div>
                  <div class="alert-desc">当前库存: {{ alert.currentStock }} {{ alert.unit }}，最低库存: {{ alert.minStock }} {{ alert.unit }}</div>
                  <div class="alert-time">{{ alert.alertTime }}</div>
                </div>
                <div class="alert-actions">
                  <el-button size="small" type="primary" @click="purchaseFromAlert(alert)">立即采购</el-button>
                </div>
              </div>
            </div>
          </div>
        </div>

        <!-- 消耗分析 -->
        <div class="tech-card">
          <div class="card-header">
            <h3>消耗分析</h3>
            <div class="card-actions">
              <el-select v-model="consumptionPeriod" size="small" style="width: 120px;">
                <el-option label="最近7天" value="7d" />
                <el-option label="最近30天" value="30d" />
                <el-option label="最近90天" value="90d" />
              </el-select>
            </div>
          </div>
          <div class="card-body">
            <div class="consumption-analysis">
              <div class="consumption-trends">
                <div class="trend-item">
                  <div class="trend-label">饲料消耗趋势</div>
                  <div class="trend-chart">
                    <div class="chart-bars">
                      <div v-for="item in feedConsumption" :key="item.date" class="bar-item">
                        <div class="bar-label">{{ item.date }}</div>
                        <div class="bar-container">
                          <div class="bar-fill" :style="{ width: item.consumption + '%' }"></div>
                        </div>
                        <div class="bar-value">{{ item.consumption }}kg</div>
                      </div>
                    </div>
                  </div>
                </div>
              </div>
              <div class="consumption-forecast">
                <div class="forecast-item">
                  <div class="forecast-title">AI预测消耗</div>
                  <div class="forecast-content">
                    <p>1. 未来7天饲料预计消耗: 1200kg</p>
                    <p>2. 未来30天药品预计消耗: 50kg</p>
                    <p>3. 建议采购时间: 3天后</p>
                  </div>
                </div>
              </div>
            </div>
          </div>
        </div>

        <!-- 供应商管理 -->
        <div class="tech-card">
          <div class="card-header">
            <h3>供应商管理</h3>
            <div class="card-actions">
              <el-button type="text" :icon="Plus" @click="addSupplier">添加</el-button>
            </div>
          </div>
          <div class="card-body">
            <div class="supplier-list">
              <div v-for="supplier in suppliers" :key="supplier.id" class="supplier-item">
                <div class="supplier-info">
                  <div class="supplier-name">{{ supplier.name }}</div>
                  <div class="supplier-contact">{{ supplier.contact }}</div>
                  <div class="supplier-rating">
                    <el-rate v-model="supplier.rating" disabled show-score score-template="{{ value }}" />
                  </div>
                </div>
                <div class="supplier-actions">
                  <el-button size="small" @click="viewSupplier(supplier)">查看</el-button>
                  <el-button size="small" type="primary" @click="editSupplier(supplier)">编辑</el-button>
                </div>
              </div>
            </div>
          </div>
        </div>
      </div>
    </div>

    <!-- 控制面板 -->
    <div class="control-panel">
      <div class="panel-title">库存设置</div>
      <div class="panel-controls">
        <div class="control-group">
          <div class="control-label">预警阈值</div>
          <el-select v-model="alertThreshold" size="small" style="width: 140px;">
            <el-option label="10%" value="10" />
            <el-option label="20%" value="20" />
            <el-option label="30%" value="30" />
          </el-select>
        </div>
        <div class="control-group">
          <div class="control-label">采购周期</div>
          <el-select v-model="purchaseCycle" size="small" style="width: 140px;">
            <el-option label="7天" value="7" />
            <el-option label="14天" value="14" />
            <el-option label="30天" value="30" />
          </el-select>
        </div>
        <div class="control-group">
          <div class="control-label">自动采购</div>
          <el-switch v-model="autoPurchase" active-text="开启" inactive-text="关闭" />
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
  Plus, Download, Setting, Refresh, Search, Edit, Share,
  Warning, WarningFilled, InfoFilled
} from '@element-plus/icons-vue'
import { ElMessage, ElMessageBox } from 'element-plus'

// 数据
const materialSearch = ref('')
const materialCategory = ref('all')
const consumptionPeriod = ref('7d')
const alertThreshold = ref('20')
const purchaseCycle = ref('14')
const autoPurchase = ref(false)
const notificationMethod = ref('system')
const totalMaterials = ref(45)
const totalInventory = ref(12500)
const lowStockCount = ref(8)
const inventoryValue = ref('85.6万元')

// 物资数据
const materials = reactive([
  { id: 'M-001', name: '草鱼饲料', category: '饲料', spec: '50kg/袋', stock: 500, minStock: 200, unit: '袋', supplier: '恒兴饲料', lastPurchaseDate: '2024-01-01' },
  { id: 'M-002', name: '罗非鱼饲料', category: '饲料', spec: '50kg/袋', stock: 300, minStock: 150, unit: '袋', supplier: '恒兴饲料', lastPurchaseDate: '2024-01-02' },
  { id: 'M-003', name: '南美白对虾饲料', category: '饲料', spec: '20kg/袋', stock: 150, minStock: 100, unit: '袋', supplier: '恒兴饲料', lastPurchaseDate: '2024-01-03' },
  { id: 'M-004', name: '鱼药A', category: '药品', spec: '1kg/瓶', stock: 50, minStock: 30, unit: '瓶', supplier: '渔药公司', lastPurchaseDate: '2024-01-04' },
  { id: 'M-005', name: '鱼药B', category: '药品', spec: '1kg/瓶', stock: 20, minStock: 30, unit: '瓶', supplier: '渔药公司', lastPurchaseDate: '2024-01-05' },
  { id: 'M-006', name: '增氧机', category: '设备', spec: '1.5kW', stock: 5, minStock: 3, unit: '台', supplier: '水产设备', lastPurchaseDate: '2023-12-01' }
])

// 采购历史
const purchaseHistory = reactive([
  { id: 1, materialName: '草鱼饲料', quantity: 500, unit: '袋', purchaseDate: '2024-01-01', supplier: '恒兴饲料', amount: 50000, status: '已完成' },
  { id: 2, materialName: '罗非鱼饲料', quantity: 300, unit: '袋', purchaseDate: '2024-01-02', supplier: '恒兴饲料', amount: 30000, status: '已完成' },
  { id: 3, materialName: '鱼药A', quantity: 50, unit: '瓶', purchaseDate: '2024-01-04', supplier: '渔药公司', amount: 5000, status: '已完成' }
])

// 库存预警
const stockAlerts = reactive([
  { id: 1, materialName: '鱼药B', currentStock: 20, minStock: 30, unit: '瓶', alertTime: '2小时前', level: 'critical' },
  { id: 2, materialName: '南美白对虾饲料', currentStock: 150, minStock: 100, unit: '袋', alertTime: '4小时前', level: 'warning' },
  { id: 3, materialName: '增氧机', currentStock: 5, minStock: 3, unit: '台', alertTime: '6小时前', level: 'info' }
])

// 饲料消耗趋势
const feedConsumption = reactive([
  { date: '1/1', consumption: 120 },
  { date: '1/2', consumption: 110 },
  { date: '1/3', consumption: 130 },
  { date: '1/4', consumption: 125 },
  { date: '1/5', consumption: 135 },
  { date: '1/6', consumption: 140 },
  { date: '1/7', consumption: 125 }
])

// 供应商数据
const suppliers = reactive([
  { id: 1, name: '恒兴饲料', contact: '张经理 13800138001', rating: 5 },
  { id: 2, name: '渔药公司', contact: '李经理 13900139001', rating: 4 },
  { id: 3, name: '水产设备', contact: '王经理 13700137001', rating: 4.5 }
])

// 计算属性
const filteredMaterials = computed(() => {
  let result = materials
  if (materialSearch.value) {
    result = result.filter(item =>
        item.name.toLowerCase().includes(materialSearch.value.toLowerCase()) ||
        item.category.toLowerCase().includes(materialSearch.value.toLowerCase())
    )
  }
  if (materialCategory.value !== 'all') {
    const categoryMap = {
      'feed': '饲料',
      'medicine': '药品',
      'equipment': '设备'
    }
    result = result.filter(item => item.category === categoryMap[materialCategory.value])
  }
  return result
})

// 方法
const getStockClass = (currentStock, minStock) => {
  if (currentStock < minStock) return 'stock-low'
  if (currentStock < minStock * 1.5) return 'stock-warning'
  return 'stock-normal'
}

const addMaterial = () => {
  ElMessageBox.prompt('请输入物资名称', '添加物资', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
  }).then(({ value }) => {
    if (value) {
      ElMessage.success(`已添加物资: ${value}`)
    }
  })
}

const exportMaterials = () => {
  ElMessage.success('物资导出成功')
}

const showSettings = () => {
  ElMessage.info('系统设置功能开发中...')
}

const refreshData = () => {
  ElMessage.success('数据已刷新')
}

const viewMaterial = (material) => {
  ElMessage.info(`查看物资详情: ${material.name}`)
}

const purchaseMaterial = (material) => {
  ElMessage.success(`开始采购物资: ${material.name}`)
}

const batchPurchase = () => {
  ElMessage.success('批量采购已启动')
}

const editMaterials = () => {
  ElMessage.info('编辑物资功能开发中...')
}

const refreshPurchaseHistory = () => {
  ElMessage.success('采购历史已刷新')
}

const viewPurchaseDetail = (history) => {
  ElMessage.info(`查看采购详情: ${history.materialName}`)
}

const repeatPurchase = (history) => {
  ElMessage.success(`重复采购: ${history.materialName}`)
}

const viewAllAlerts = () => {
  ElMessage.info('查看全部库存预警')
}

const purchaseFromAlert = (alert) => {
  ElMessage.success(`从预警中采购: ${alert.materialName}`)
}

const addSupplier = () => {
  ElMessageBox.prompt('请输入供应商名称', '添加供应商', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
  }).then(({ value }) => {
    if (value) {
      ElMessage.success(`已添加供应商: ${value}`)
    }
  })
}

const viewSupplier = (supplier) => {
  ElMessage.info(`查看供应商详情: ${supplier.name}`)
}

const editSupplier = (supplier) => {
  ElMessage.info(`编辑供应商: ${supplier.name}`)
}

const saveSettings = () => {
  ElMessage.success('库存设置已保存')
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

/* 物资概览卡片 */
.material-stat {
  background: linear-gradient(135deg, rgba(0, 168, 232, 0.25), rgba(0, 100, 200, 0.35));
}

/* 布局调整 */
.supply-grid {
  display: grid;
  grid-template-columns: 2fr 1fr;
  gap: 20px;
  margin-bottom: 20px;
}

/* 物资表格样式 */
.material-name {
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

.stock-info {
  display: flex;
  align-items: baseline;
  gap: 5px;
}

.stock-info span {
  font-weight: 600;
}

.stock-low {
  color: #ff4d4f;
}

.stock-warning {
  color: #ffaa00;
}

.stock-normal {
  color: #00ff88;
}

.stock-unit {
  font-size: 11px;
  color: rgba(160, 208, 255, 0.6);
}

.table-actions {
  display: flex;
  gap: 10px;
  margin-top: 20px;
  flex-wrap: wrap;
}

/* 采购历史样式 */
.purchase-history {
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

/* 库存预警样式 */
.alert-list {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.alert-item {
  display: flex;
  align-items: flex-start;
  gap: 12px;
  padding: 12px;
  background: rgba(0, 30, 60, 0.4);
  border-radius: 8px;
  border-left: 3px solid transparent;
  transition: all 0.3s;
}

.alert-item:hover {
  background: rgba(0, 168, 232, 0.1);
}

.alert-item.critical {
  border-left-color: #ff4d4f;
}

.alert-item.warning {
  border-left-color: #ffaa00;
}

.alert-item.info {
  border-left-color: #1890ff;
}

.alert-icon {
  font-size: 18px;
  color: #ff4d4f;
  margin-top: 2px;
}

.alert-item.warning .alert-icon {
  color: #ffaa00;
}

.alert-item.info .alert-icon {
  color: #1890ff;
}

.alert-content {
  flex: 1;
}

.alert-title {
  color: #e0f7ff;
  font-size: 13px;
  font-weight: 600;
  margin-bottom: 4px;
}

.alert-desc {
  color: rgba(160, 208, 255, 0.7);
  font-size: 11px;
  margin-bottom: 4px;
  line-height: 1.4;
}

.alert-time {
  font-size: 10px;
  color: rgba(160, 208, 255, 0.5);
}

.alert-actions {
  flex-shrink: 0;
  margin-top: 2px;
}

/* 消耗分析样式 */
.consumption-analysis {
  display: flex;
  flex-direction: column;
  gap: 15px;
}

.consumption-trends {
  margin-bottom: 10px;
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

.consumption-forecast {
  background: rgba(0, 30, 60, 0.4);
  border: 1px solid rgba(0, 150, 255, 0.2);
  border-radius: 8px;
  padding: 12px;
}

.forecast-item {
  margin-bottom: 10px;
}

.forecast-title {
  color: #e0f7ff;
  font-size: 14px;
  font-weight: 600;
  margin-bottom: 10px;
}

.forecast-content {
  color: rgba(160, 208, 255, 0.7);
  font-size: 12px;
  line-height: 1.4;
}

.forecast-content p {
  margin: 5px 0;
}

/* 供应商管理样式 */
.supplier-list {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.supplier-item {
  display: flex;
  align-items: flex-start;
  gap: 12px;
  padding: 12px;
  background: rgba(0, 30, 60, 0.4);
  border-radius: 8px;
  transition: all 0.3s;
}

.supplier-item:hover {
  background: rgba(0, 168, 232, 0.1);
}

.supplier-info {
  flex: 1;
}

.supplier-name {
  color: #e0f7ff;
  font-size: 13px;
  font-weight: 600;
  margin-bottom: 4px;
}

.supplier-contact {
  color: rgba(160, 208, 255, 0.7);
  font-size: 11px;
  margin-bottom: 4px;
}

.supplier-rating {
  margin-top: 2px;
}

.supplier-actions {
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
  .supply-grid {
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