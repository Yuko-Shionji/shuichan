<template>
  <div class="page-container">
    <!-- 页面标题 -->
    <div class="page-header">
      <div class="header-content">
        <h1 class="page-title">库存管理</h1>
        <p class="page-subtitle">实时监控库存状态，优化库存流转，降低库存成本</p>
      </div>
      <div class="header-actions">
        <el-button type="primary" :icon="Plus" @click="addInventory">添加库存</el-button>
        <el-button type="success" :icon="Refresh" @click="refreshData">刷新数据</el-button>
        <el-button type="warning" :icon="Download" @click="exportInventory">导出库存</el-button>
        <el-button type="info" :icon="Help" @click="showHelp">帮助中心</el-button>
      </div>
    </div>

    <!-- 库存概览 -->
    <div class="stats-grid">
      <div class="stat-item inventory-stat">
        <div class="stat-icon">📦</div>
        <div class="stat-value">1,250吨</div>
        <div class="stat-label">总库存量</div>
        <div class="stat-trend positive">+5.2%</div>
      </div>
      <div class="stat-item inventory-stat">
        <div class="stat-icon">⚠️</div>
        <div class="stat-value">15项</div>
        <div class="stat-label">库存不足</div>
        <div class="stat-trend negative">+3项</div>
      </div>
      <div class="stat-item inventory-stat">
        <div class="stat-icon">📈</div>
        <div class="stat-value">98%</div>
        <div class="stat-label">库存周转率</div>
        <div class="stat-trend positive">+2.5%</div>
      </div>
      <div class="stat-item inventory-stat">
        <div class="stat-icon">💰</div>
        <div class="stat-value">¥280万</div>
        <div class="stat-label">库存价值</div>
        <div class="stat-trend neutral">+0.5%</div>
      </div>
    </div>

    <!-- 搜索筛选 -->
    <div class="search-filters">
      <div class="filters-grid">
        <div class="filter-item">
          <el-input
            v-model="searchQuery"
            placeholder="搜索产品名称/编码"
            prefix-icon="Search"
            clearable
            style="width: 250px"
          />
        </div>
        <div class="filter-item">
          <el-select
            v-model="categoryFilter"
            placeholder="产品类别"
            clearable
            style="width: 180px"
          >
            <el-option label="全部" value="all" />
            <el-option label="海水鱼" value="seawater fish" />
            <el-option label="淡水鱼" value="freshwater fish" />
            <el-option label="甲壳类" value="crustaceans" />
            <el-option label="贝类" value="shellfish" />
            <el-option label="棘皮动物" value="echinoderms" />
          </el-select>
        </div>
        <div class="filter-item">
          <el-select
            v-model="statusFilter"
            placeholder="库存状态"
            clearable
            style="width: 180px"
          >
            <el-option label="全部" value="all" />
            <el-option label="充足" value="sufficient" />
            <el-option label="正常" value="normal" />
            <el-option label="不足" value="insufficient" />
            <el-option label="缺货" value="out_of_stock" />
          </el-select>
        </div>
        <div class="filter-item">
          <el-date-picker
            v-model="dateRange"
            type="daterange"
            range-separator="至"
            start-placeholder="开始日期"
            end-placeholder="结束日期"
            style="width: 250px"
          />
        </div>
        <div class="filter-item">
          <el-button type="primary" @click="applyFilters">应用筛选</el-button>
          <el-button @click="resetFilters">重置</el-button>
        </div>
      </div>
    </div>

    <!-- 主要内容区域 -->
    <div class="content-grid">
      <!-- 左侧：库存列表 -->
      <div class="left-column">
        <div class="tech-card">
          <div class="card-header">
            <h3>库存列表</h3>
            <div class="card-actions">
              <el-select v-model="pageSize" size="small" @change="handleSizeChange">
                <el-option label="10条/页" value="10" />
                <el-option label="20条/页" value="20" />
                <el-option label="50条/页" value="50" />
                <el-option label="100条/页" value="100" />
              </el-select>
              <el-button type="text" :icon="Filter" @click="toggleAdvancedFilter">高级筛选</el-button>
            </div>
          </div>
          <div class="card-body">
            <div class="inventory-table">
              <el-table :data="filteredInventory" class="data-table" style="width: 100%" stripe>
                <el-table-column type="index" label="序号" width="80" />
                <el-table-column prop="product" label="产品名称" min-width="150">
                  <template #default="scope">
                    <div class="product-info">
                      <div class="product-name">{{ scope.row.product }}</div>
                      <div class="product-code">{{ scope.row.code }}</div>
                    </div>
                  </template>
                </el-table-column>
                <el-table-column prop="category" label="产品类别" width="120" />
                <el-table-column prop="currentStock" label="当前库存" width="120">
                  <template #default="scope">
                    <div class="stock-value">{{ scope.row.currentStock }} {{ scope.row.unit }}</div>
                  </template>
                </el-table-column>
                <el-table-column prop="minStock" label="安全库存" width="120">
                  <template #default="scope">
                    <div class="min-stock">{{ scope.row.minStock }} {{ scope.row.unit }}</div>
                  </template>
                </el-table-column>
                <el-table-column prop="stockStatus" label="库存状态" width="100">
                  <template #default="scope">
                    <el-tag :type="getStatusTagType(scope.row.stockStatus)">
                      {{ scope.row.stockStatus }}
                    </el-tag>
                  </template>
                </el-table-column>
                <el-table-column prop="lastUpdate" label="最后更新" width="150">
                  <template #default="scope">
                    <div class="last-update">{{ formatDate(scope.row.lastUpdate) }}</div>
                  </template>
                </el-table-column>
                <el-table-column prop="warehouse" label="仓库位置" width="120" />
                <el-table-column prop="value" label="库存价值" width="120">
                  <template #default="scope">
                    <div class="stock-value">¥{{ scope.row.value }}</div>
                  </template>
                </el-table-column>
                <el-table-column label="操作" width="180" fixed="right">
                  <template #default="scope">
                    <el-button size="small" @click="viewInventory(scope.row)">详情</el-button>
                    <el-button size="small" type="primary" @click="editInventory(scope.row)">编辑</el-button>
                    <el-button size="small" type="danger" @click="deleteInventory(scope.row)">删除</el-button>
                  </template>
                </el-table-column>
              </el-table>
            </div>
            
            <!-- 分页 -->
            <div class="pagination">
              <el-pagination
                v-model:current-page="currentPage"
                v-model:page-size="pageSize"
                :page-sizes="[10, 20, 50, 100]"
                layout="total, sizes, prev, pager, next, jumper"
                :total="filteredInventory.length"
                @size-change="handleSizeChange"
                @current-change="handleCurrentChange"
              />
            </div>
          </div>
        </div>

        <!-- 库存预警 -->
        <div class="tech-card">
          <div class="card-header">
            <h3>库存预警</h3>
            <div class="card-actions">
              <el-button type="text" :icon="Bell" @click="viewAllAlerts">查看全部</el-button>
            </div>
          </div>
          <div class="card-body">
            <div class="alerts-list">
              <div class="alert-item danger" v-for="alert in inventoryAlerts" :key="alert.id">
                <div class="alert-icon">⚠️</div>
                <div class="alert-content">
                  <div class="alert-title">{{ alert.product }}库存不足</div>
                  <div class="alert-desc">当前库存{{ alert.currentStock }}，安全库存{{ alert.minStock }}</div>
                  <div class="alert-time">{{ formatDate(alert.time) }}</div>
                </div>
                <div class="alert-actions">
                  <el-button size="small" @click="handleAlert(alert)">处理</el-button>
                </div>
              </div>
              <div v-if="inventoryAlerts.length === 0" class="empty-alerts">
                <div class="empty-icon">✅</div>
                <div class="empty-text">暂无库存预警</div>
              </div>
            </div>
          </div>
        </div>
      </div>

      <!-- 右侧：库存分析 -->
      <div class="right-column">
        <!-- 库存分布 -->
        <div class="tech-card">
          <div class="card-header">
            <h3>库存分布</h3>
            <div class="card-actions">
              <el-button type="text" :icon="Refresh" @click="refreshDistribution">刷新</el-button>
            </div>
          </div>
          <div class="card-body">
            <div class="inventory-distribution">
              <!-- 模拟库存分布图表 -->
              <div class="distribution-chart">
                <div class="chart-header">
                  <div class="chart-title">库存分布图表</div>
                  <div class="chart-subtitle">按产品类别分布</div>
                </div>
                <div class="chart-content">
                  <div class="distribution-bars">
                    <div class="bar-item">
                      <div class="bar-label">海水鱼</div>
                      <div class="bar-container">
                        <div class="bar-fill" style="width: 45%;" data-value="45%"></div>
                      </div>
                      <div class="bar-value">45%</div>
                    </div>
                    <div class="bar-item">
                      <div class="bar-label">甲壳类</div>
                      <div class="bar-container">
                        <div class="bar-fill" style="width: 25%;" data-value="25%"></div>
                      </div>
                      <div class="bar-value">25%</div>
                    </div>
                    <div class="bar-item">
                      <div class="bar-label">贝类</div>
                      <div class="bar-container">
                        <div class="bar-fill" style="width: 15%;" data-value="15%"></div>
                      </div>
                      <div class="bar-value">15%</div>
                    </div>
                    <div class="bar-item">
                      <div class="bar-label">棘皮动物</div>
                      <div class="bar-container">
                        <div class="bar-fill" style="width: 10%;" data-value="10%"></div>
                      </div>
                      <div class="bar-value">10%</div>
                    </div>
                    <div class="bar-item">
                      <div class="bar-label">其他</div>
                      <div class="bar-container">
                        <div class="bar-fill" style="width: 5%;" data-value="5%"></div>
                      </div>
                      <div class="bar-value">5%</div>
                    </div>
                  </div>
                </div>
              </div>
            </div>
          </div>
        </div>

        <!-- 库存周转率 -->
        <div class="tech-card">
          <div class="card-header">
            <h3>库存周转率</h3>
            <div class="card-actions">
              <el-select v-model="turnoverPeriod" size="small" style="width: 120px;">
                <el-option label="近7天" value="7" />
                <el-option label="近30天" value="30" />
                <el-option label="近90天" value="90" />
              </el-select>
            </div>
          </div>
          <div class="card-body">
            <div class="turnover-chart">
              <!-- 模拟库存周转率图表 -->
              <div class="chart-header">
                <div class="chart-title">库存周转率趋势</div>
                <div class="chart-subtitle">越高越好</div>
              </div>
              <div class="chart-content">
                <div class="turnover-line">
                  <div class="line-point" style="left: 0%; bottom: 60%;" data-date="1月" data-value="60%"></div>
                  <div class="line-point" style="left: 20%; bottom: 65%;" data-date="2月" data-value="65%"></div>
                  <div class="line-point" style="left: 40%; bottom: 75%;" data-date="3月" data-value="75%"></div>
                  <div class="line-point" style="left: 60%; bottom: 85%;" data-date="4月" data-value="85%"></div>
                  <div class="line-point" style="left: 80%; bottom: 92%;" data-date="5月" data-value="92%"></div>
                  <div class="line-point" style="left: 100%; bottom: 98%;" data-date="6月" data-value="98%"></div>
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
          </div>
        </div>

        <!-- 仓库状态 -->
        <div class="tech-card">
          <div class="card-header">
            <h3>仓库状态</h3>
            <div class="card-actions">
              <el-button type="text" :icon="View" @click="viewAllWarehouses">查看全部</el-button>
            </div>
          </div>
          <div class="card-body">
            <div class="warehouses-list">
              <div class="warehouse-item" v-for="warehouse in warehouses" :key="warehouse.id">
                <div class="warehouse-header">
                  <div class="warehouse-name">{{ warehouse.name }}</div>
                  <el-tag :type="getWarehouseStatusType(warehouse.status)">{{ warehouse.status }}</el-tag>
                </div>
                <div class="warehouse-info">
                  <div class="info-item">
                    <div class="info-label">容量</div>
                    <div class="info-value">{{ warehouse.capacity }}</div>
                  </div>
                  <div class="info-item">
                    <div class="info-label">已用</div>
                    <div class="info-value">{{ warehouse.used }}</div>
                  </div>
                  <div class="info-item">
                    <div class="info-label">使用率</div>
                    <div class="info-value">{{ warehouse.usageRate }}</div>
                  </div>
                </div>
                <div class="warehouse-progress">
                  <el-progress :percentage="parseInt(warehouse.usageRate)" :color="getProgressColor(warehouse.usageRate)" />
                </div>
              </div>
            </div>
          </div>
        </div>

        <!-- 快捷操作 -->
        <div class="tech-card">
          <div class="card-header">
            <h3>快捷操作</h3>
          </div>
          <div class="card-body">
            <div class="quick-actions-grid">
              <div class="action-item" @click="quickAction('inventoryCheck')">
                <div class="action-icon">📋</div>
                <div class="action-text">库存盘点</div>
              </div>
              <div class="action-item" @click="quickAction('stockIn')">
                <div class="action-icon">📥</div>
                <div class="action-text">入库管理</div>
              </div>
              <div class="action-item" @click="quickAction('stockOut')">
                <div class="action-icon">📤</div>
                <div class="action-text">出库管理</div>
              </div>
              <div class="action-item" @click="quickAction('inventoryTransfer')">
                <div class="action-icon">🔄</div>
                <div class="action-text">库存调拨</div>
              </div>
              <div class="action-item" @click="quickAction('inventoryAnalysis')">
                <div class="action-icon">📊</div>
                <div class="action-text">库存分析</div>
              </div>
              <div class="action-item" @click="quickAction('supplierManagement')">
                <div class="action-icon">🤝</div>
                <div class="action-text">供应商管理</div>
              </div>
            </div>
          </div>
        </div>
      </div>
    </div>

    <!-- 库存管理模态框 -->
    <el-dialog v-model="dialogVisible" :title="dialogTitle" width="600px">
      <div class="inventory-form">
        <el-form :model="formData" label-width="120px">
          <el-form-item label="产品名称">
            <el-input v-model="formData.product" placeholder="请输入产品名称" />
          </el-form-item>
          <el-form-item label="产品编码">
            <el-input v-model="formData.code" placeholder="请输入产品编码" />
          </el-form-item>
          <el-form-item label="产品类别">
            <el-select v-model="formData.category" placeholder="请选择产品类别">
              <el-option label="海水鱼" value="seawater fish" />
              <el-option label="淡水鱼" value="freshwater fish" />
              <el-option label="甲壳类" value="crustaceans" />
              <el-option label="贝类" value="shellfish" />
              <el-option label="棘皮动物" value="echinoderms" />
            </el-select>
          </el-form-item>
          <el-form-item label="当前库存">
            <el-input-number v-model="formData.currentStock" :min="0" :step="1" placeholder="请输入当前库存" />
          </el-form-item>
          <el-form-item label="安全库存">
            <el-input-number v-model="formData.minStock" :min="0" :step="1" placeholder="请输入安全库存" />
          </el-form-item>
          <el-form-item label="单位">
            <el-select v-model="formData.unit" placeholder="请选择单位">
              <el-option label="吨" value="吨" />
              <el-option label="千克" value="千克" />
              <el-option label="条" value="条" />
              <el-option label="箱" value="箱" />
              <el-option label="件" value="件" />
            </el-select>
          </el-form-item>
          <el-form-item label="仓库位置">
            <el-select v-model="formData.warehouse" placeholder="请选择仓库位置">
              <el-option label="一号仓库" value="一号仓库" />
              <el-option label="二号仓库" value="二号仓库" />
              <el-option label="三号仓库" value="三号仓库" />
            </el-select>
          </el-form-item>
          <el-form-item label="库存价值">
            <el-input v-model="formData.value" placeholder="请输入库存价值" />
          </el-form-item>
        </el-form>
      </div>
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="dialogVisible = false">取消</el-button>
          <el-button type="primary" @click="saveInventory">保存</el-button>
        </span>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted, onUnmounted } from 'vue'
import { Plus, Refresh, Download, Help, Search, Bell, View, Filter, Bell as BellIcon } from '@element-plus/icons-vue'
import { ElMessage, ElMessageBox } from 'element-plus'

// 数据
const searchQuery = ref('')
const categoryFilter = ref('all')
const statusFilter = ref('all')
const dateRange = ref([])
const currentPage = ref(1)
const pageSize = ref(10)
const turnoverPeriod = ref('30')
const dialogVisible = ref(false)
const dialogTitle = ref('添加库存')

// 库存数据
const inventoryData = reactive([
  {
    id: 1,
    product: '大黄鱼',
    code: 'Y-001',
    category: '海水鱼',
    currentStock: 250,
    minStock: 50,
    unit: '吨',
    stockStatus: '充足',
    lastUpdate: new Date('2024-01-20 14:30:00'),
    warehouse: '一号仓库',
    value: 1250000
  },
  {
    id: 2,
    product: '对虾',
    code: 'S-001',
    category: '甲壳类',
    currentStock: 150,
    minStock: 30,
    unit: '吨',
    stockStatus: '正常',
    lastUpdate: new Date('2024-01-20 13:45:00'),
    warehouse: '二号仓库',
    value: 850000
  },
  {
    id: 3,
    product: '海参',
    code: 'H-001',
    category: '棘皮动物',
    currentStock: 50,
    minStock: 20,
    unit: '吨',
    stockStatus: '正常',
    lastUpdate: new Date('2024-01-20 12:30:00'),
    warehouse: '三号仓库',
    value: 450000
  },
  {
    id: 4,
    product: '石斑鱼',
    code: 'G-001',
    category: '海水鱼',
    currentStock: 15,
    minStock: 20,
    unit: '吨',
    stockStatus: '不足',
    lastUpdate: new Date('2024-01-20 11:15:00'),
    warehouse: '一号仓库',
    value: 180000
  },
  {
    id: 5,
    product: '鲍鱼',
    code: 'A-001',
    category: '贝类',
    currentStock: 8,
    minStock: 10,
    unit: '吨',
    stockStatus: '不足',
    lastUpdate: new Date('2024-01-20 10:00:00'),
    warehouse: '二号仓库',
    value: 90000
  }
])

// 库存预警
const inventoryAlerts = reactive([
  {
    id: 1,
    product: '石斑鱼',
    currentStock: 15,
    minStock: 20,
    time: new Date('2024-01-20 11:15:00')
  },
  {
    id: 2,
    product: '鲍鱼',
    currentStock: 8,
    minStock: 10,
    time: new Date('2024-01-20 10:00:00')
  }
])

// 仓库数据
const warehouses = reactive([
  {
    id: 1,
    name: '一号仓库',
    capacity: '500吨',
    used: '350吨',
    usageRate: '70%',
    status: '正常'
  },
  {
    id: 2,
    name: '二号仓库',
    capacity: '300吨',
    used: '280吨',
    usageRate: '93%',
    status: '紧张'
  },
  {
    id: 3,
    name: '三号仓库',
    capacity: '200吨',
    used: '120吨',
    usageRate: '60%',
    status: '正常'
  }
])

// 表单数据
const formData = reactive({
  product: '',
  code: '',
  category: '',
  currentStock: 0,
  minStock: 0,
  unit: '吨',
  warehouse: '',
  value: ''
})

// 计算属性
const filteredInventory = computed(() => {
  let result = inventoryData
  if (searchQuery.value) {
    const query = searchQuery.value.toLowerCase()
    result = result.filter(item =>
      item.product.toLowerCase().includes(query) ||
      item.code.toLowerCase().includes(query)
    )
  }
  if (categoryFilter.value !== 'all') {
    result = result.filter(item => item.category === categoryFilter.value)
  }
  if (statusFilter.value !== 'all') {
    result = result.filter(item => item.stockStatus === statusFilter.value)
  }
  return result
})

// 方法
const getStatusTagType = (status) => {
  switch (status) {
    case '充足': return 'success'
    case '正常': return 'primary'
    case '不足': return 'warning'
    case '缺货': return 'danger'
    default: return 'info'
  }
}

const getWarehouseStatusType = (status) => {
  switch (status) {
    case '正常': return 'success'
    case '紧张': return 'warning'
    case '满仓': return 'danger'
    default: return 'info'
  }
}

const getProgressColor = (usageRate) => {
  const rate = parseInt(usageRate)
  if (rate > 90) return '#ff4d4f'
  if (rate > 70) return '#faad14'
  return '#52c41a'
}

const formatDate = (date) => {
  if (!date) return ''
  return new Date(date).toLocaleString('zh-CN')
}

const refreshData = () => {
  ElMessage.success('库存数据已刷新')
}

const exportInventory = () => {
  ElMessage.success('库存数据导出成功')
}

const showHelp = () => {
  ElMessage.info('库存管理帮助中心功能开发中...')
}

const addInventory = () => {
  dialogTitle.value = '添加库存'
  Object.assign(formData, {
    product: '',
    code: '',
    category: '',
    currentStock: 0,
    minStock: 0,
    unit: '吨',
    warehouse: '',
    value: ''
  })
  dialogVisible.value = true
}

const editInventory = (item) => {
  dialogTitle.value = '编辑库存'
  Object.assign(formData, {
    product: item.product,
    code: item.code,
    category: item.category,
    currentStock: item.currentStock,
    minStock: item.minStock,
    unit: item.unit,
    warehouse: item.warehouse,
    value: item.value
  })
  dialogVisible.value = true
}

const saveInventory = () => {
  ElMessage.success('库存信息保存成功')
  dialogVisible.value = false
}

const deleteInventory = (item) => {
  ElMessageBox.confirm(`确定要删除${item.product}的库存信息吗？`, '删除确认', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'danger'
  }).then(() => {
    ElMessage.success('库存信息删除成功')
  }).catch(() => {
    ElMessage.info('已取消删除操作')
  })
}

const viewInventory = (item) => {
  ElMessage.info(`查看${item.product}的库存详情`)
}

const handleSizeChange = (size) => {
  pageSize.value = size
}

const handleCurrentChange = (current) => {
  currentPage.value = current
}

const toggleAdvancedFilter = () => {
  ElMessage.info('高级筛选功能开发中...')
}

const applyFilters = () => {
  ElMessage.success('筛选条件已应用')
}

const resetFilters = () => {
  searchQuery.value = ''
  categoryFilter.value = 'all'
  statusFilter.value = 'all'
  dateRange.value = []
  ElMessage.success('筛选条件已重置')
}

const viewAllAlerts = () => {
  ElMessage.info('查看全部库存预警功能开发中...')
}

const handleAlert = (alert) => {
  ElMessage.success('库存预警已处理')
}

const refreshDistribution = () => {
  ElMessage.success('库存分布数据已刷新')
}

const viewAllWarehouses = () => {
  ElMessage.info('查看全部仓库功能开发中...')
}

const quickAction = (action) => {
  const actionMap = {
    'inventoryCheck': '库存盘点',
    'stockIn': '入库管理',
    'stockOut': '出库管理',
    'inventoryTransfer': '库存调拨',
    'inventoryAnalysis': '库存分析',
    'supplierManagement': '供应商管理'
  }
  ElMessage.info(`执行快捷操作: ${actionMap[action]}`)
}

// 生命周期
onMounted(() => {
  console.log('库存管理组件已挂载')
})

onUnmounted(() => {
  console.log('库存管理组件已卸载')
})
</script>

<style scoped>
@import '@/styles/page-styles.scss';

/* 库存统计卡片特殊样式 */
.inventory-stat {
  background: linear-gradient(135deg, rgba(100, 150, 200, 25), rgba(50, 100, 150, 35));
}

/* 布局调整 */
.content-grid {
  display: grid;
  grid-template-columns: 1fr 400px;
  gap: 20px;
  margin-bottom: 20px;
}

/* 搜索筛选样式 */
.search-filters {
  background: rgba(0, 30, 60, 0.4);
  border: 1px solid rgba(0, 150, 255, 0.2);
  border-radius: 12px;
  padding: 20px;
  margin-bottom: 20px;
}

.filters-grid {
  display: flex;
  gap: 20px;
  align-items: center;
}

.filter-item {
  display: flex;
  align-items: center;
}

/* 产品信息样式 */
.product-info {
  line-height: 1.4;
}

.product-name {
  color: #e0f7ff;
  font-weight: 500;
}

.product-code {
  color: rgba(160, 208, 255, 0.6);
  font-size: 11px;
}

/* 库存价值样式 */
.stock-value {
  color: #a0d0ff;
  font-weight: 500;
}

/* 最后更新样式 */
.last-update {
  color: rgba(160, 208, 255, 0.8);
  font-size: 12px;
}

/* 分页样式 */
.pagination {
  margin-top: 20px;
  display: flex;
  justify-content: flex-end;
}

/* 预警样式 */
.alerts-list {
  display: flex;
  flex-direction: column;
  gap: 15px;
}

.alert-item {
  display: flex;
  gap: 15px;
  background: rgba(0, 30, 60, 0.4);
  border: 1px solid rgba(0, 150, 255, 0.2);
  border-radius: 8px;
  padding: 15px;
  align-items: flex-start;
}

.alert-item.danger {
  border-left: 4px solid #ff4d4f;
  background: rgba(255, 77, 79, 0.1);
}

.alert-item.warning {
  border-left: 4px solid #faad14;
  background: rgba(250, 173, 20, 0.1);
}

.alert-icon {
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

.alert-content {
  flex: 1;
}

.alert-title {
  color: #e0f7ff;
  font-size: 14px;
  font-weight: 600;
  margin-bottom: 4px;
}

.alert-desc {
  color: rgba(160, 208, 255, 0.8);
  font-size: 13px;
  line-height: 1.4;
  margin-bottom: 4px;
}

.alert-time {
  color: rgba(160, 208, 255, 0.6);
  font-size: 11px;
}

.alert-actions {
  display: flex;
  align-items: flex-start;
}

.empty-alerts {
  text-align: center;
  padding: 40px 20px;
}

.empty-icon {
  font-size: 48px;
  margin-bottom: 15px;
}

.empty-text {
  color: rgba(160, 208, 255, 0.6);
  font-size: 14px;
}

/* 库存分布样式 */
.inventory-distribution {
  background: rgba(0, 30, 60, 0.4);
  border-radius: 8px;
  padding: 20px;
}

.distribution-chart {
  width: 100%;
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

.distribution-bars {
  display: flex;
  flex-direction: column;
  gap: 15px;
}

.bar-item {
  display: flex;
  align-items: center;
  gap: 15px;
}

.bar-label {
  width: 80px;
  color: rgba(160, 208, 255, 0.8);
  font-size: 13px;
  flex-shrink: 0;
}

.bar-container {
  flex: 1;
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

.bar-value {
  width: 60px;
  color: rgba(160, 208, 255, 0.8);
  font-size: 13px;
  text-align: right;
  flex-shrink: 0;
}

/* 周转率图表样式 */
.turnover-chart {
  background: rgba(0, 30, 60, 0.4);
  border-radius: 8px;
  padding: 20px;
}

.turnover-line {
  position: relative;
  height: 200px;
  border-left: 1px solid rgba(160, 208, 255, 0.2);
  border-bottom: 1px solid rgba(160, 208, 255, 0.2);
  padding-left: 20px;
  padding-bottom: 20px;
}

.line-point {
  position: absolute;
  width: 8px;
  height: 8px;
  border-radius: 50%;
  background: #00ffff;
  box-shadow: 0 0 10px #00ffff;
  cursor: pointer;
  transition: transform 0.3s;
}

.line-point:hover {
  transform: scale(1.5);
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

.axis-label {
  color: rgba(160, 208, 255, 0.6);
  font-size: 11px;
}

/* 仓库样式 */
.warehouses-list {
  display: flex;
  flex-direction: column;
  gap: 15px;
}

.warehouse-item {
  background: rgba(0, 30, 60, 0.4);
  border: 1px solid rgba(0, 150, 255, 0.2);
  border-radius: 8px;
  padding: 15px;
}

.warehouse-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 15px;
}

.warehouse-name {
  color: #e0f7ff;
  font-size: 14px;
  font-weight: 600;
}

.warehouse-info {
  display: flex;
  gap: 20px;
  margin-bottom: 15px;
}

.info-item {
  flex: 1;
  text-align: center;
}

.info-label {
  color: rgba(160, 208, 255, 0.8);
  font-size: 12px;
  margin-bottom: 4px;
}

.info-value {
  color: #a0d0ff;
  font-size: 14px;
  font-weight: 600;
}

.warehouse-progress {
  margin-top: 10px;
}

/* 快捷操作样式 */
.quick-actions-grid {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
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

/* 表单样式 */
.inventory-form {
  max-height: 500px;
  overflow-y: auto;
}

/* 响应式调整 */
@media (max-width: 1200px) {
  .content-grid {
    grid-template-columns: 1fr;
  }

  .filters-grid {
    flex-wrap: wrap;
  }
}

@media (max-width: 768px) {
  .filters-grid {
    flex-direction: column;
    align-items: stretch;
  }

  .filter-item {
    width: 100%;
  }

  .quick-actions-grid {
    grid-template-columns: 1fr;
  }
}
</style>
