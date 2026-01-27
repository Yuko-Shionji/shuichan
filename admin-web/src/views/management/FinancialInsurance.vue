<!-- src/views/management/FinancialInsurance.vue -->
<template>
  <div class="page-container">
    <!-- 页面标题 -->
    <div class="page-header">
      <div class="header-content">
        <h1 class="page-title">金融保险</h1>
        <p class="page-subtitle">对接金融保险服务，提供养殖风险保障支持</p>
      </div>
      <div class="header-actions">
        <el-button type="primary" :icon="Plus" @click="addService">新增服务</el-button>
        <el-button type="warning" :icon="Refresh" @click="refreshData">刷新数据</el-button>
        <el-button type="success" :icon="Download" @click="exportReport">导出报告</el-button>
      </div>
    </div>

    <!-- 金融保险统计概览 -->
    <div class="stats-grid">
      <div class="stat-item">
        <div class="stat-icon">💰</div>
        <div class="stat-value">12</div>
        <div class="stat-label">合作金融机构</div>
        <div class="stat-trend positive">+2</div>
      </div>
      <div class="stat-item">
        <div class="stat-icon">📋</div>
        <div class="stat-value">25</div>
        <div class="stat-label">金融产品数</div>
        <div class="stat-trend positive">+3</div>
      </div>
      <div class="stat-item">
        <div class="stat-icon">📈</div>
        <div class="stat-value">86</div>
        <div class="stat-label">贷款申请数</div>
        <div class="stat-trend positive">+12</div>
      </div>
      <div class="stat-item">
        <div class="stat-icon">🛡️</div>
        <div class="stat-value">156</div>
        <div class="stat-label">保险保单数</div>
        <div class="stat-trend positive">+18</div>
      </div>
    </div>

    <!-- 主要内容区域 -->
    <div class="content-grid">
      <!-- 金融产品列表 -->
      <div class="tech-card">
        <div class="card-header">
          <h3>金融产品列表</h3>
          <div class="card-actions">
            <el-input v-model="searchQuery" placeholder="搜索产品..." size="small" style="width: 200px;" clearable>
              <template #prefix>
                <el-icon><Search /></el-icon>
              </template>
            </el-input>
            <el-select v-model="productTypeFilter" placeholder="筛选类型" size="small" style="margin-left: 10px;">
              <el-option label="全部" value="" />
              <el-option label="贷款产品" value="loan" />
              <el-option label="保险产品" value="insurance" />
              <el-option label="理财服务" value="finance" />
            </el-select>
          </div>
        </div>
        <div class="card-body">
          <div class="product-table">
            <el-table :data="filteredProducts" class="data-table" style="width: 100%" stripe>
              <el-table-column prop="id" label="产品编号" width="100" />
              <el-table-column prop="name" label="产品名称" min-width="150">
                <template #default="scope">
                  <div class="product-name">{{ scope.row.name }}</div>
                </template>
              </el-table-column>
              <el-table-column prop="type" label="产品类型" width="100">
                <template #default="scope">
                  <el-tag :type="getTypeTag(scope.row.type)" size="small">
                    {{ getTypeText(scope.row.type) }}
                  </el-tag>
                </template>
              </el-table-column>
              <el-table-column prop="institution" label="提供机构" width="120" />
              <el-table-column prop="interestRate" label="利率/费率" width="100">
                <template #default="scope">
                  <div class="product-rate">{{ scope.row.interestRate }}%</div>
                </template>
              </el-table-column>
              <el-table-column prop="maxAmount" label="最高额度" width="100">
                <template #default="scope">
                  <div class="product-amount">{{ scope.row.maxAmount }}万</div>
                </template>
              </el-table-column>
              <el-table-column prop="term" label="期限" width="100">
                <template #default="scope">
                  <div class="product-term">{{ scope.row.term }}</div>
                </template>
              </el-table-column>
              <el-table-column prop="status" label="状态" width="100">
                <template #default="scope">
                  <el-tag :type="getStatusTag(scope.row.status)" size="small">
                    {{ getStatusText(scope.row.status) }}
                  </el-tag>
                </template>
              </el-table-column>
              <el-table-column prop="createTime" label="创建时间" width="150" />
              <el-table-column label="操作" width="150" fixed="right">
                <template #default="scope">
                  <el-button size="small" type="primary" @click="handleViewDetail(scope.row)">详情</el-button>
                  <el-button size="small" type="warning" @click="handleApply(scope.row)">申请</el-button>
                  <el-button size="small" type="info" @click="handleShare(scope.row)">分享</el-button>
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
              :total="filteredProducts.length"
              @size-change="handleSizeChange"
              @current-change="handleCurrentChange"
            />
          </div>
        </div>
      </div>

      <!-- 产品详情 -->
      <div class="tech-card" v-if="selectedProduct">
        <div class="card-header">
          <h3>产品详情</h3>
          <el-button type="text" :icon="Close" @click="selectedProduct = null">关闭</el-button>
        </div>
        <div class="card-body">
          <div class="product-detail">
            <div class="detail-item">
              <label>产品编号：</label>
              <span>{{ selectedProduct.id }}</span>
            </div>
            <div class="detail-item">
              <label>产品名称：</label>
              <span>{{ selectedProduct.name }}</span>
            </div>
            <div class="detail-item">
              <label>产品类型：</label>
              <el-tag :type="getTypeTag(selectedProduct.type)" size="small">{{ getTypeText(selectedProduct.type) }}</el-tag>
            </div>
            <div class="detail-item">
              <label>提供机构：</label>
              <span>{{ selectedProduct.institution }}</span>
            </div>
            <div class="detail-item">
              <label>利率/费率：</label>
              <span>{{ selectedProduct.interestRate }}%</span>
            </div>
            <div class="detail-item">
              <label>最高额度：</label>
              <span>{{ selectedProduct.maxAmount }}万</span>
            </div>
            <div class="detail-item">
              <label>期限：</label>
              <span>{{ selectedProduct.term }}</span>
            </div>
            <div class="detail-item">
              <label>状态：</label>
              <el-tag :type="getStatusTag(selectedProduct.status)" size="small">{{ getStatusText(selectedProduct.status) }}</el-tag>
            </div>
            <div class="detail-item">
              <label>创建时间：</label>
              <span>{{ selectedProduct.createTime }}</span>
            </div>
            <div class="detail-item full-width">
              <label>产品简介：</label>
              <div class="product-description">{{ selectedProduct.description }}</div>
            </div>
            <div class="detail-item full-width">
              <label>申请条件：</label>
              <div class="product-conditions">
                <ul>
                  <li v-for="(item, index) in selectedProduct.conditions" :key="index">
                    {{ item }}
                  </li>
                </ul>
              </div>
            </div>
          </div>
        </div>
      </div>
    </div>

    <!-- 申请记录 -->
    <div class="tech-card">
      <div class="card-header">
        <h3>申请记录</h3>
        <div class="card-actions">
          <el-date-picker
            v-model="dateRange"
            type="daterange"
            range-separator="至"
            start-placeholder="开始日期"
            end-placeholder="结束日期"
            size="small"
          />
        </div>
      </div>
      <div class="card-body">
        <div class="application-table">
          <el-table :data="applications" class="data-table" style="width: 100%" stripe>
            <el-table-column prop="id" label="申请编号" width="100" />
            <el-table-column prop="productName" label="产品名称" width="150" />
            <el-table-column prop="farmerName" label="申请人" width="100" />
            <el-table-column prop="amount" label="申请金额" width="100">
              <template #default="scope">
                <div class="application-amount">{{ scope.row.amount }}万</div>
              </template>
            </el-table-column>
            <el-table-column prop="applyTime" label="申请时间" width="150" />
            <el-table-column prop="status" label="状态" width="100">
              <template #default="scope">
                <el-tag :type="getApplicationStatusTag(scope.row.status)" size="small">
                  {{ getApplicationStatusText(scope.row.status) }}
                </el-tag>
              </template>
            </el-table-column>
            <el-table-column label="操作" width="120" fixed="right">
              <template #default="scope">
                <el-button size="small" type="primary" @click="handleViewApplication(scope.row)">详情</el-button>
                <el-button size="small" type="warning" @click="handleProcessApplication(scope.row)">处理</el-button>
              </template>
            </el-table-column>
          </el-table>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { Plus, Refresh, Download, Search, Close } from '@element-plus/icons-vue'
import { ElMessage, ElMessageBox } from 'element-plus'

// 数据
const searchQuery = ref('')
const productTypeFilter = ref('')
const currentPage = ref(1)
const pageSize = ref(10)
const selectedProduct = ref(null)
const dateRange = ref([])

// 金融产品数据
const products = reactive([
  {
    id: 'FP001',
    name: '养殖贷',
    type: 'loan',
    institution: '中国农业银行',
    interestRate: '4.5',
    maxAmount: '500',
    term: '1-3年',
    status: 'active',
    createTime: '2024-01-10 09:00',
    description: '专为水产养殖户设计的贷款产品，用于养殖设备购置、饲料采购等生产经营活动。',
    conditions: [
      '具有合法的养殖资质',
      '养殖场地经营满1年以上',
      '无不良信用记录',
      '提供养殖经营证明材料'
    ]
  },
  {
    id: 'FP002',
    name: '水产养殖保险',
    type: 'insurance',
    institution: '中国人民财产保险',
    interestRate: '2.5',
    maxAmount: '1000',
    term: '1年',
    status: 'active',
    createTime: '2024-01-08 14:00',
    description: '保障水产养殖过程中的自然灾害、病害等风险，为养殖户提供稳定的风险保障。',
    conditions: [
      '具有合法的养殖资质',
      '养殖场地符合安全要求',
      '按照规定进行养殖管理',
      '提供养殖场地证明材料'
    ]
  },
  {
    id: 'FP003',
    name: '养殖周转贷',
    type: 'loan',
    institution: '中国建设银行',
    interestRate: '4.8',
    maxAmount: '300',
    term: '6个月-2年',
    status: 'active',
    createTime: '2024-01-05 10:00',
    description: '用于解决水产养殖户短期资金周转需求的贷款产品，手续简便，放款速度快。',
    conditions: [
      '具有合法的养殖资质',
      '养殖场地经营满6个月以上',
      '无不良信用记录',
      '提供近期经营状况证明'
    ]
  },
  {
    id: 'FP004',
    name: '养殖收益保险',
    type: 'insurance',
    institution: '太平洋保险',
    interestRate: '3.2',
    maxAmount: '800',
    term: '1年',
    status: 'active',
    createTime: '2024-01-03 15:00',
    description: '保障水产养殖收益的保险产品，当市场价格波动或产量下降时提供保障。',
    conditions: [
      '具有合法的养殖资质',
      '养殖规模达到一定标准',
      '按照规定进行养殖管理',
      '提供养殖计划和历史数据'
    ]
  },
  {
    id: 'FP005',
    name: '养殖设备租赁',
    type: 'finance',
    institution: '融资租赁公司',
    interestRate: '5.2',
    maxAmount: '200',
    term: '2-5年',
    status: 'active',
    createTime: '2024-01-01 11:00',
    description: '为水产养殖户提供养殖设备融资租赁服务，减轻初始投资压力。',
    conditions: [
      '具有合法的养殖资质',
      '养殖场地经营满1年以上',
      '无不良信用记录',
      '提供养殖经营证明材料'
    ]
  }
])

// 申请记录数据
const applications = reactive([
  { id: 'AP001', productName: '养殖贷', farmerName: '张三', amount: '100', applyTime: '2024-01-15 08:30', status: 'pending' },
  { id: 'AP002', productName: '水产养殖保险', farmerName: '李四', amount: '50', applyTime: '2024-01-14 14:20', status: 'approved' },
  { id: 'AP003', productName: '养殖周转贷', farmerName: '王五', amount: '80', applyTime: '2024-01-13 11:45', status: 'rejected' },
  { id: 'AP004', productName: '养殖收益保险', farmerName: '赵六', amount: '60', applyTime: '2024-01-12 09:15', status: 'pending' },
  { id: 'AP005', productName: '养殖设备租赁', farmerName: '孙七', amount: '120', applyTime: '2024-01-11 16:40', status: 'approved' }
])

// 计算属性
const filteredProducts = computed(() => {
  let result = products
  
  // 搜索过滤
  if (searchQuery.value) {
    result = result.filter(product =>
      product.id.includes(searchQuery.value) ||
      product.name.toLowerCase().includes(searchQuery.value.toLowerCase()) ||
      product.institution.toLowerCase().includes(searchQuery.value.toLowerCase())
    )
  }
  
  // 类型过滤
  if (productTypeFilter.value) {
    result = result.filter(product => product.type === productTypeFilter.value)
  }
  
  return result
})

// 方法
const getTypeTag = (type) => {
  const typeMap = {
    'loan': 'primary',
    'insurance': 'success',
    'finance': 'info'
  }
  return typeMap[type] || 'default'
}

const getTypeText = (type) => {
  const typeMap = {
    'loan': '贷款产品',
    'insurance': '保险产品',
    'finance': '理财服务'
  }
  return typeMap[type] || '未知'
}

const getStatusTag = (status) => {
  const statusMap = {
    'active': 'success',
    'inactive': 'danger'
  }
  return statusMap[status] || 'default'
}

const getStatusText = (status) => {
  const statusMap = {
    'active': '可用',
    'inactive': '不可用'
  }
  return statusMap[status] || '未知'
}

const getApplicationStatusTag = (status) => {
  const statusMap = {
    'pending': 'warning',
    'approved': 'success',
    'rejected': 'danger'
  }
  return statusMap[status] || 'default'
}

const getApplicationStatusText = (status) => {
  const statusMap = {
    'pending': '待审核',
    'approved': '已通过',
    'rejected': '已拒绝'
  }
  return statusMap[status] || '未知'
}

const addService = () => {
  ElMessage.info('新增金融服务功能开发中...')
}

const refreshData = () => {
  ElMessage.success('金融保险数据已刷新')
}

const exportReport = () => {
  ElMessage.success('金融保险报告导出成功')
}

const handleViewDetail = (product) => {
  selectedProduct.value = product
}

const handleApply = (product) => {
  ElMessage.info('申请金融产品功能开发中...')
}

const handleShare = (product) => {
  ElMessage.info('分享金融产品功能开发中...')
}

const handleViewApplication = (application) => {
  ElMessage.info('查看申请详情功能开发中...')
}

const handleProcessApplication = (application) => {
  ElMessage.info('处理申请功能开发中...')
}

const handleSizeChange = (size) => {
  pageSize.value = size
  currentPage.value = 1
}

const handleCurrentChange = (current) => {
  currentPage.value = current
}

onMounted(() => {
  // 在实际应用中，这里应该从服务器获取最新数据
  // getProducts().then(data => {
  //   products.value = data
  // })
  // getApplications().then(data => {
  //   applications.value = data
  // })
})
</script>

<style scoped>
@import '@/styles/page-styles.scss';

/* 金融保险统计卡片特殊样式 */
.stat-item {
  background: linear-gradient(135deg, rgba(100, 100, 0, 0.25), rgba(150, 100, 0, 0.35));
}

/* 布局调整 */
.content-grid {
  display: grid;
  grid-template-columns: 1fr 400px;
  gap: 20px;
  margin-bottom: 20px;
}

/* 产品名称 */
.product-name {
  font-weight: 500;
  color: #303133;
}

/* 产品利率/费率 */
.product-rate {
  color: #303133;
}

/* 产品额度 */
.product-amount {
  color: #303133;
}

/* 产品期限 */
.product-term {
  color: #303133;
}

/* 申请金额 */
.application-amount {
  color: #303133;
}

/* 产品详情 */
.product-detail {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 15px;
}

.detail-item {
  display: flex;
  align-items: flex-start;
  gap: 10px;
}

.detail-item.full-width {
  grid-column: 1 / -1;
}

.detail-item label {
  font-weight: 500;
  color: #606266;
  min-width: 80px;
}

.detail-item span {
  color: #303133;
  flex: 1;
}

.product-description {
  background: #f5f7fa;
  padding: 10px;
  border-radius: 4px;
  color: #303133;
  line-height: 1.4;
  min-height: 80px;
}

.product-conditions {
  background: #f5f7fa;
  padding: 10px;
  border-radius: 4px;
  color: #303133;
  line-height: 1.4;
  min-height: 100px;
}

.product-conditions ul {
  margin: 0;
  padding-left: 20px;
}

.product-conditions li {
  margin-bottom: 5px;
}

/* 分页 */
.pagination {
  margin-top: 20px;
  display: flex;
  justify-content: flex-end;
}

@media (max-width: 1200px) {
  .content-grid {
    grid-template-columns: 1fr;
  }
  
  .product-detail {
    grid-template-columns: 1fr;
  }
}
</style>
