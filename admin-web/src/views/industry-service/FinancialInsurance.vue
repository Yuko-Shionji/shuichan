<!-- src/views/marine-supervision/FinancialInsurance.vue -->
<template>
  <div class="page-container">
    <!-- 页面标题 -->
    <div class="page-header">
      <div class="header-content">
        <h1 class="page-title">金融保险服务</h1>
        <p class="page-subtitle">提供养殖业专项金融产品与保险服务，助力产业发展</p>
      </div>
      <div class="header-actions">
        <el-button type="primary" :icon="Plus" @click="applyProduct">申请产品</el-button>
        <el-button type="success" :icon="Download" @click="exportData">导出数据</el-button>
        <el-button type="warning" :icon="Setting" @click="showSettings">设置</el-button>
        <el-button type="info" :icon="Refresh" @click="refreshData">刷新</el-button>
      </div>
    </div>

    <!-- 金融保险统计概览 -->
    <div class="stats-grid">
      <div class="stat-item finance-stat">
        <div class="stat-icon">💰</div>
        <div class="stat-value">2.8亿</div>
        <div class="stat-label">累计授信额度</div>
        <div class="stat-trend positive">+12.5%</div>
      </div>
      <div class="stat-item finance-stat">
        <div class="stat-icon">📊</div>
        <div class="stat-value">86%</div>
        <div class="stat-label">保险覆盖率</div>
        <div class="stat-trend positive">+3.2%</div>
      </div>
      <div class="stat-item finance-stat">
        <div class="stat-icon">✅</div>
        <div class="stat-value">245</div>
        <div class="stat-label">服务企业数</div>
        <div class="stat-trend positive">+15</div>
      </div>
      <div class="stat-item finance-stat">
        <div class="stat-icon">⚡</div>
        <div class="stat-value">92.5%</div>
        <div class="stat-label">审批通过率</div>
        <div class="stat-trend neutral">-0.8%</div>
      </div>
    </div>

    <!-- 主要内容区域 -->
    <div class="content-grid finance-grid">
      <!-- 左侧：金融产品 -->
      <div class="left-column">
        <div class="tech-card">
          <div class="card-header">
            <h3>金融产品列表</h3>
            <div class="card-actions">
              <el-input v-model="productSearch" placeholder="搜索产品..." size="small" style="width: 180px;" clearable>
                <template #prefix>
                  <el-icon><Search /></el-icon>
                </template>
              </el-input>
              <el-select v-model="productType" size="small" style="width: 120px;">
                <el-option label="全部类型" value="all" />
                <el-option label="贷款产品" value="loan" />
                <el-option label="保险产品" value="insurance" />
                <el-option label="融资租赁" value="lease" />
              </el-select>
            </div>
          </div>
          <div class="card-body">
            <div class="product-table">
              <el-table :data="filteredProducts" class="data-table" style="width: 100%" stripe>
                <el-table-column type="selection" width="55" />
                <el-table-column prop="name" label="产品名称" width="200">
                  <template #default="scope">
                    <div class="product-name">
                      <div class="name-text">{{ scope.row.name }}</div>
                      <div class="name-type">{{ scope.row.type }}</div>
                    </div>
                  </template>
                </el-table-column>
                <el-table-column prop="rate" label="利率/费率" width="120">
                  <template #default="scope">
                    <div class="rate-display" :class="getRateClass(scope.row.rate)">
                      {{ scope.row.rate }}
                    </div>
                  </template>
                </el-table-column>
                <el-table-column prop="maxAmount" label="最高额度" width="150">
                  <template #default="scope">
                    <div class="amount-display">{{ scope.row.maxAmount }}</div>
                  </template>
                </el-table-column>
                <el-table-column prop="term" label="期限" width="100">
                  <template #default="scope">
                    <div class="term-display">{{ scope.row.term }}</div>
                  </template>
                </el-table-column>
                <el-table-column prop="issuer" label="发行机构" width="150" />
                <el-table-column prop="applyCount" label="申请人数" width="120">
                  <template #default="scope">
                    <div class="apply-display">{{ scope.row.applyCount }}</div>
                  </template>
                </el-table-column>
                <el-table-column label="操作" width="150" fixed="right">
                  <template #default="scope">
                    <el-button size="small" @click="viewProduct(scope.row)">详情</el-button>
                    <el-button size="small" type="primary" @click="applyProductNow(scope.row)">申请</el-button>
                  </template>
                </el-table-column>
              </el-table>
            </div>

            <div class="table-actions">
              <el-button type="primary" :icon="Plus" @click="compareProducts">产品对比</el-button>
              <el-button type="success" :icon="Download" @click="downloadBrochure">下载说明书</el-button>
              <el-button type="warning" :icon="Share" @click="shareProducts">分享</el-button>
            </div>
          </div>
        </div>

        <!-- 申请进度 -->
        <div class="tech-card">
          <div class="card-header">
            <h3>我的申请进度</h3>
            <div class="card-actions">
              <el-button type="text" :icon="Refresh" @click="refreshApplications">刷新</el-button>
            </div>
          </div>
          <div class="card-body">
            <div class="application-list">
              <div v-for="app in applications" :key="app.id" class="application-item">
                <div class="app-header">
                  <div class="app-title">{{ app.productName }}</div>
                  <div class="app-status" :class="app.status">{{ app.status }}</div>
                </div>
                <div class="app-details">
                  <div class="detail-item">
                    <span class="detail-label">申请金额:</span>
                    <span class="detail-value">{{ app.amount }}</span>
                  </div>
                  <div class="detail-item">
                    <span class="detail-label">申请时间:</span>
                    <span class="detail-value">{{ app.applyTime }}</span>
                  </div>
                  <div class="detail-item">
                    <span class="detail-label">预计审批:</span>
                    <span class="detail-value">{{ app.estimateTime }}</span>
                  </div>
                </div>
                <div class="app-progress">
                  <el-progress :percentage="app.progress" :status="getProgressStatus(app.status)" />
                </div>
                <div class="app-actions">
                  <el-button size="small" @click="viewApplication(app)">查看</el-button>
                  <el-button size="small" type="primary" @click="trackApplication(app)">跟踪</el-button>
                </div>
              </div>
            </div>
          </div>
        </div>
      </div>

      <!-- 右侧：保险方案与统计 -->
      <div class="right-column">
        <!-- 保险方案 -->
        <div class="tech-card">
          <div class="card-header">
            <h3>保险方案推荐</h3>
            <div class="card-actions">
              <el-select v-model="insuranceType" size="small" style="width: 140px;">
                <el-option label="水产养殖" value="aquaculture" />
                <el-option label="设施保险" value="facility" />
                <el-option label="灾害保险" value="disaster" />
                <el-option label="责任保险" value="liability" />
              </el-select>
            </div>
          </div>
          <div class="card-body">
            <div class="insurance-plans">
              <div v-for="plan in insurancePlans" :key="plan.id" class="plan-card">
                <div class="plan-header">
                  <div class="plan-name">{{ plan.name }}</div>
                  <div class="plan-badge" :class="plan.level">{{ plan.level }}</div>
                </div>
                <div class="plan-content">
                  <div class="plan-coverage">
                    <div class="coverage-title">保障范围:</div>
                    <div class="coverage-items">
                      <span v-for="item in plan.coverage" :key="item" class="coverage-item">{{ item }}</span>
                    </div>
                  </div>
                  <div class="plan-premium">
                    <div class="premium-amount">{{ plan.premium }}</div>
                    <div class="premium-unit">/年</div>
                  </div>
                  <div class="plan-details">
                    <div class="detail-item">
                      <span class="detail-label">保额上限:</span>
                      <span class="detail-value">{{ plan.maxCoverage }}</span>
                    </div>
                    <div class="detail-item">
                      <span class="detail-label">理赔比例:</span>
                      <span class="detail-value">{{ plan.claimRatio }}</span>
                    </div>
                    <div class="detail-item">
                      <span class="detail-label">购买人数:</span>
                      <span class="detail-value">{{ plan.buyers }}人</span>
                    </div>
                  </div>
                </div>
                <div class="plan-actions">
                  <el-button size="small" @click="viewPlan(plan)">详情</el-button>
                  <el-button size="small" type="success" @click="buyInsurance(plan)">投保</el-button>
                </div>
              </div>
            </div>
          </div>
        </div>

        <!-- 统计分析 -->
        <div class="tech-card">
          <div class="card-header">
            <h3>金融保险统计</h3>
            <div class="card-actions">
              <el-button type="text" :icon="Refresh" @click="refreshStats">刷新</el-button>
            </div>
          </div>
          <div class="card-body">
            <div class="finance-stats">
              <div class="stat-chart">
                <div class="chart-title">产品申请分布</div>
                <div class="chart-bars">
                  <div v-for="item in productDistribution" :key="item.name" class="bar-item">
                    <div class="bar-label">{{ item.name }}</div>
                    <div class="bar-container">
                      <div class="bar-fill" :style="{ width: item.percentage + '%' }"></div>
                    </div>
                    <div class="bar-value">{{ item.percentage }}%</div>
                  </div>
                </div>
              </div>

              <div class="quick-stats">
                <div class="stat-item">
                  <div class="stat-title">平均审批时间</div>
                  <div class="stat-value success">3.2天</div>
                </div>
                <div class="stat-item">
                  <div class="stat-title">保险理赔率</div>
                  <div class="stat-value">96.8%</div>
                </div>
                <div class="stat-item">
                  <div class="stat-title">客户满意度</div>
                  <div class="stat-value success">94.5%</div>
                </div>
                <div class="stat-item">
                  <div class="stat-title">风险预警</div>
                  <div class="stat-value warning">2笔</div>
                </div>
              </div>
            </div>
          </div>
        </div>

        <!-- 风险提示 -->
        <div class="tech-card">
          <div class="card-header">
            <h3>风险提示</h3>
            <div class="card-actions">
              <el-button type="danger" size="small" :icon="Warning" @click="viewAllRisks">查看全部</el-button>
            </div>
          </div>
          <div class="card-body">
            <div class="risk-list">
              <div v-for="risk in recentRisks" :key="risk.id" class="risk-item" :class="risk.level">
                <div class="risk-icon">
                  <el-icon v-if="risk.level === 'high'"><WarningFilled /></el-icon>
                  <el-icon v-else-if="risk.level === 'medium'"><Warning /></el-icon>
                  <el-icon v-else><InfoFilled /></el-icon>
                </div>
                <div class="risk-content">
                  <div class="risk-title">{{ risk.title }}</div>
                  <div class="risk-desc">{{ risk.description }}</div>
                  <div class="risk-time">{{ risk.time }}</div>
                </div>
                <div class="risk-actions">
                  <el-button size="small" @click="handleRisk(risk)">处理</el-button>
                </div>
              </div>
            </div>
          </div>
        </div>
      </div>
    </div>

    <!-- 控制面板 -->
    <div class="control-panel">
      <div class="panel-title">金融服务设置</div>
      <div class="panel-controls">
        <div class="control-group">
          <div class="control-label">风险预警阈值</div>
          <el-slider v-model="riskThreshold" :min="0" :max="100" :step="5" show-input />
        </div>
        <div class="control-group">
          <div class="control-label">自动审批</div>
          <el-switch v-model="autoApproval" active-text="开启" inactive-text="关闭" />
        </div>
        <div class="control-group">
          <div class="control-label">提醒频率</div>
          <el-select v-model="reminderFrequency" size="small" style="width: 140px;">
            <el-option label="实时" value="realtime" />
            <el-option label="每天" value="daily" />
            <el-option label="每周" value="weekly" />
            <el-option label="每月" value="monthly" />
          </el-select>
        </div>
        <div class="control-group">
          <div class="control-label">数据同步</div>
          <el-switch v-model="dataSync" active-text="开启" inactive-text="关闭" />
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
const productSearch = ref('')
const productType = ref('all')
const insuranceType = ref('aquaculture')
const riskThreshold = ref(80)
const autoApproval = ref(true)
const reminderFrequency = ref('daily')
const dataSync = ref(true)
const currentTime = ref('')

// 金融产品数据
const products = reactive([
<<<<<<< HEAD
  { id: 1, name: '恒兴养殖专项贷款', type: '贷款产品', rate: '4.35%', maxAmount: '500万元', term: '3年', issuer: '农业银行', applyCount: 128 },
  { id: 2, name: '太二水产养殖保险', type: '保险产品', rate: '1.2%', maxAmount: '1000万元', term: '1年', issuer: '太平洋保险', applyCount: 342 },
  { id: 3, name: '恒兴设施融资租赁', type: '融资租赁', rate: '5.8%', maxAmount: '300万元', term: '5年', issuer: '融资租赁公司', applyCount: 56 },
  { id: 4, name: '太二渔业发展基金', type: '基金产品', rate: '3.9%', maxAmount: '800万元', term: '2年', issuer: '农业发展银行', applyCount: 89 },
  { id: 5, name: '恒兴灾害应急贷款', type: '贷款产品', rate: '3.5%', maxAmount: '200万元', term: '1年', issuer: '建设银行', applyCount: 67 },
  { id: 6, name: '太二产品质量保险', type: '保险产品', rate: '0.8%', maxAmount: '500万元', term: '1年', issuer: '人保财险', applyCount: 234 }
=======
  { id: 1, name: '养殖专项贷款', type: '贷款产品', rate: '4.35%', maxAmount: '500万元', term: '3年', issuer: '宁德农商银行', applyCount: 128 },
  { id: 2, name: '水产养殖保险', type: '保险产品', rate: '1.2%', maxAmount: '1000万元', term: '1年', issuer: '太平洋保险', applyCount: 342 },
  { id: 3, name: '设施融资租赁', type: '融资租赁', rate: '5.8%', maxAmount: '300万元', term: '5年', issuer: '宁德金融租赁', applyCount: 56 },
  { id: 4, name: '渔业发展基金', type: '基金产品', rate: '3.9%', maxAmount: '800万元', term: '2年', issuer: '农业发展银行', applyCount: 89 },
  { id: 5, name: '灾害应急贷款', type: '贷款产品', rate: '3.5%', maxAmount: '200万元', term: '1年', issuer: '宁德农商银行', applyCount: 67 },
  { id: 6, name: '产品质量保险', type: '保险产品', rate: '0.8%', maxAmount: '500万元', term: '1年', issuer: '人保财险', applyCount: 234 }
>>>>>>> 14f98122adc0e36a1614231645ab1e38410aaff0
])

// 保险方案
const insurancePlans = reactive([
<<<<<<< HEAD
  { id: 1, name: '恒兴水产养殖综合险', level: '推荐', coverage: ['台风灾害', '病害损失', '水质污染'], premium: '12,800元', maxCoverage: '500万元', claimRatio: '90%', buyers: 156 },
  { id: 2, name: '太二设施损坏保险', level: '标准', coverage: ['设备故障', '人为损坏', '自然灾害'], premium: '8,500元', maxCoverage: '300万元', claimRatio: '85%', buyers: 98 },
  { id: 3, name: '恒兴渔业责任保险', level: '基础', coverage: ['产品责任', '环境污染', '第三者责任'], premium: '5,200元', maxCoverage: '200万元', claimRatio: '80%', buyers: 234 }
=======
  { id: 1, name: '水产养殖综合险', level: '推荐', coverage: ['台风灾害', '病害损失', '水质污染'], premium: '12,800元', maxCoverage: '500万元', claimRatio: '90%', buyers: 156 },
  { id: 2, name: '设施损坏保险', level: '标准', coverage: ['设备故障', '人为损坏', '自然灾害'], premium: '8,500元', maxCoverage: '300万元', claimRatio: '85%', buyers: 98 },
  { id: 3, name: '渔业责任保险', level: '基础', coverage: ['产品责任', '环境污染', '第三者责任'], premium: '5,200元', maxCoverage: '200万元', claimRatio: '80%', buyers: 234 }
>>>>>>> 14f98122adc0e36a1614231645ab1e38410aaff0
])

// 申请进度
const applications = reactive([
<<<<<<< HEAD
  { id: 1, productName: '恒兴养殖专项贷款', status: '审批中', amount: '200万元', applyTime: '2024-01-15', estimateTime: '2024-01-18', progress: 65 },
  { id: 2, productName: '太二水产养殖保险', status: '已通过', amount: '50万元', applyTime: '2024-01-10', estimateTime: '2024-01-12', progress: 100 },
  { id: 3, productName: '恒兴设施融资租赁', status: '待补充', amount: '150万元', applyTime: '2024-01-12', estimateTime: '2024-01-20', progress: 30 }
=======
  { id: 1, productName: '养殖专项贷款', status: '审批中', amount: '200万元', applyTime: '2024-01-15', estimateTime: '2024-01-18', progress: 65 },
  { id: 2, productName: '水产养殖保险', status: '已通过', amount: '50万元', applyTime: '2024-01-10', estimateTime: '2024-01-12', progress: 100 },
  { id: 3, productName: '设施融资租赁', status: '待补充', amount: '150万元', applyTime: '2024-01-12', estimateTime: '2024-01-20', progress: 30 }
>>>>>>> 14f98122adc0e36a1614231645ab1e38410aaff0
])

// 风险提示
const recentRisks = reactive([
<<<<<<< HEAD
  { id: 1, title: '贷款逾期风险', description: '恒兴示范点2笔贷款即将到期，存在逾期风险', time: '2小时前', level: 'high' },
  { id: 2, title: '保险理赔异常', description: '太二示范点理赔申请异常增加', time: '1天前', level: 'medium' },
  { id: 3, title: '利率变动提醒', description: '基准利率即将调整，恒兴和太二示范点请注意', time: '3天前', level: 'low' }
=======
  { id: 1, title: '贷款逾期风险', description: '3笔贷款即将到期，存在逾期风险', time: '2小时前', level: 'high' },
  { id: 2, title: '保险理赔异常', description: '霞浦区理赔申请异常增加', time: '1天前', level: 'medium' },
  { id: 3, title: '利率变动提醒', description: '基准利率即将调整，请注意', time: '3天前', level: 'low' }
>>>>>>> 14f98122adc0e36a1614231645ab1e38410aaff0
])

// 产品分布
const productDistribution = reactive([
  { name: '贷款产品', percentage: 45 },
  { name: '保险产品', percentage: 35 },
  { name: '融资租赁', percentage: 12 },
  { name: '其他产品', percentage: 8 }
])

// 计算属性
const filteredProducts = computed(() => {
  let result = products
  if (productSearch.value) {
    result = result.filter(item =>
        item.name.toLowerCase().includes(productSearch.value.toLowerCase()) ||
        item.type.toLowerCase().includes(productSearch.value.toLowerCase())
    )
  }
  if (productType.value !== 'all') {
    const typeMap = {
      'loan': '贷款产品',
      'insurance': '保险产品',
      'lease': '融资租赁'
    }
    result = result.filter(item => item.type === typeMap[productType.value])
  }
  return result
})

// 方法
const getRateClass = (rate) => {
  const rateNum = parseFloat(rate.replace('%', ''))
  if (rateNum < 4) return 'low'
  if (rateNum < 6) return 'medium'
  return 'high'
}

const getProgressStatus = (status) => {
  const statusMap = {
    '已通过': 'success',
    '审批中': 'primary',
    '待补充': 'warning',
    '已拒绝': 'exception'
  }
  return statusMap[status] || 'primary'
}

const applyProduct = () => {
  ElMessageBox.prompt('请输入申请产品名称', '申请金融产品', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
  }).then(({ value }) => {
    if (value) {
      ElMessage.success(`已提交"${value}"的申请`)
    }
  })
}

const exportData = () => {
  ElMessage.success('金融保险数据导出成功')
}

const showSettings = () => {
  ElMessage.info('系统设置功能开发中...')
}

const refreshData = () => {
  ElMessage.success('金融保险数据已刷新')
  updateTime()
}

const viewProduct = (product) => {
  ElMessage.info(`查看产品详情: ${product.name}`)
}

const applyProductNow = (product) => {
  ElMessage.success(`开始申请: ${product.name}`)
}

const compareProducts = () => {
  ElMessage.info('产品对比功能开发中...')
}

const downloadBrochure = () => {
  ElMessage.success('产品说明书下载成功')
}

const shareProducts = () => {
  ElMessage.success('产品分享成功')
}

const refreshApplications = () => {
  ElMessage.success('申请进度已刷新')
}

const viewApplication = (app) => {
  ElMessage.info(`查看申请详情: ${app.productName}`)
}

const trackApplication = (app) => {
  ElMessage.success(`跟踪申请进度: ${app.productName}`)
}

const viewPlan = (plan) => {
  ElMessage.info(`查看保险方案: ${plan.name}`)
}

const buyInsurance = (plan) => {
  ElMessage.success(`投保成功: ${plan.name}`)
}

const refreshStats = () => {
  ElMessage.success('统计数据已刷新')
}

const viewAllRisks = () => {
  ElMessage.info('查看全部风险提示')
}

const handleRisk = (risk) => {
  ElMessage.success(`处理风险: ${risk.title}`)
}

const saveSettings = () => {
  ElMessage.success('金融服务设置已保存')
}

const updateTime = () => {
  const now = new Date()
  currentTime.value = now.toLocaleString('zh-CN', {
    month: '2-digit',
    day: '2-digit',
    hour: '2-digit',
    minute: '2-digit'
  })
}

// 定时更新
let timer
onMounted(() => {
  updateTime()
  timer = setInterval(updateTime, 60000)
})

onUnmounted(() => {
  if (timer) clearInterval(timer)
})
</script>

<style scoped>
@import '@/styles/page-styles.scss';

<<<<<<< HEAD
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

=======
>>>>>>> 14f98122adc0e36a1614231645ab1e38410aaff0
/* 金融统计卡片 */
.finance-stat {
  background: linear-gradient(135deg, rgba(100, 200, 150, 0.25), rgba(50, 150, 100, 0.35));
}

/* 布局调整 */
.finance-grid {
  display: grid;
  grid-template-columns: 2fr 1fr;
  gap: 20px;
  margin-bottom: 20px;
}

/* 产品表格样式 */
.product-name {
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

.rate-display {
  font-weight: 600;
  text-align: center;
  padding: 4px 8px;
  border-radius: 4px;
}

.rate-display.low {
  background: rgba(0, 255, 136, 0.15);
  color: #00ff88;
}

.rate-display.medium {
  background: rgba(255, 170, 0, 0.15);
  color: #ffaa00;
}

.rate-display.high {
  background: rgba(255, 77, 79, 0.15);
  color: #ff4d4f;
}

.amount-display {
  color: #00ffff;
  font-weight: 600;
}

.term-display {
  color: #a0d0ff;
  text-align: center;
}

.apply-display {
  color: rgba(160, 208, 255, 0.8);
  text-align: center;
}

.table-actions {
  display: flex;
  gap: 10px;
  margin-top: 20px;
  flex-wrap: wrap;
}

/* 申请进度样式 */
.application-list {
  display: flex;
  flex-direction: column;
  gap: 15px;
}

.application-item {
  background: rgba(0, 30, 60, 0.4);
  border: 1px solid rgba(0, 150, 255, 0.2);
  border-radius: 8px;
  padding: 15px;
  transition: all 0.3s;
}

.application-item:hover {
  transform: translateY(-2px);
  border-color: rgba(0, 200, 255, 0.4);
}

.app-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 10px;
}

.app-title {
  color: #e0f7ff;
  font-size: 14px;
  font-weight: 600;
}

.app-status {
  font-size: 11px;
  padding: 2px 8px;
  border-radius: 3px;
  font-weight: 600;
}

.app-status.审批中 {
  background: rgba(255, 170, 0, 0.2);
  color: #ffaa00;
}

.app-status.已通过 {
  background: rgba(0, 255, 136, 0.2);
  color: #00ff88;
}

.app-status.待补充 {
  background: rgba(160, 208, 255, 0.2);
  color: #a0d0ff;
}

.app-details {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(120px, 1fr));
  gap: 10px;
  margin-bottom: 10px;
}

.app-details .detail-item {
  display: flex;
  flex-direction: column;
}

.app-details .detail-label {
  color: rgba(160, 208, 255, 0.6);
  font-size: 11px;
  margin-bottom: 2px;
}

.app-details .detail-value {
  color: #a0d0ff;
  font-size: 12px;
  font-weight: 600;
}

.app-progress {
  margin: 10px 0;
}

.app-actions {
  display: flex;
  gap: 10px;
  justify-content: flex-end;
}

/* 保险方案样式 */
.insurance-plans {
  display: flex;
  flex-direction: column;
  gap: 15px;
}

.plan-card {
  background: rgba(0, 30, 60, 0.4);
  border: 1px solid rgba(0, 150, 255, 0.2);
  border-radius: 8px;
  padding: 15px;
  transition: all 0.3s;
}

.plan-card:hover {
  transform: translateY(-2px);
  border-color: rgba(0, 200, 255, 0.4);
}

.plan-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 10px;
}

.plan-name {
  color: #e0f7ff;
  font-size: 14px;
  font-weight: 600;
}

.plan-badge {
  font-size: 11px;
  padding: 2px 8px;
  border-radius: 3px;
  font-weight: 600;
}

.plan-badge.推荐 {
  background: rgba(255, 77, 79, 0.2);
  color: #ff4d4f;
}

.plan-badge.标准 {
  background: rgba(255, 170, 0, 0.2);
  color: #ffaa00;
}

.plan-badge.基础 {
  background: rgba(160, 208, 255, 0.2);
  color: #a0d0ff;
}

.plan-coverage {
  margin-bottom: 10px;
}

.coverage-title {
  color: rgba(160, 208, 255, 0.8);
  font-size: 12px;
  margin-bottom: 6px;
}

.coverage-items {
  display: flex;
  flex-wrap: wrap;
  gap: 6px;
}

.coverage-item {
  background: rgba(0, 100, 200, 0.2);
  color: #a0d0ff;
  padding: 2px 8px;
  border-radius: 3px;
  font-size: 11px;
}

.plan-premium {
  display: flex;
  align-items: baseline;
  margin-bottom: 10px;
}

.premium-amount {
  color: #00ffff;
  font-size: 20px;
  font-weight: 700;
}

.premium-unit {
  color: rgba(160, 208, 255, 0.8);
  font-size: 12px;
  margin-left: 4px;
}

.plan-details {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(100px, 1fr));
  gap: 8px;
  margin-bottom: 10px;
}

.plan-actions {
  display: flex;
  gap: 10px;
  justify-content: flex-end;
}

/* 统计分析 */
.finance-stats {
  display: flex;
  flex-direction: column;
  gap: 20px;
}

.stat-chart {
  text-align: center;
}

.chart-title {
  color: #e0f7ff;
  font-size: 14px;
  font-weight: 600;
  margin-bottom: 15px;
}

.chart-bars {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.bar-item {
  display: flex;
  align-items: center;
  gap: 10px;
}

.bar-label {
  color: #a0d0ff;
  font-size: 12px;
  width: 100px;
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
  width: 50px;
  text-align: right;
}

.quick-stats {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 12px;
}

.quick-stats .stat-item {
  background: rgba(0, 40, 80, 0.4);
  border: 1px solid rgba(0, 150, 255, 0.2);
  border-radius: 8px;
  padding: 12px;
  text-align: center;
}

.quick-stats .stat-title {
  color: rgba(160, 208, 255, 0.8);
  font-size: 11px;
  margin-bottom: 6px;
}

.quick-stats .stat-value {
  color: #00ffff;
  font-size: 16px;
  font-weight: 700;
}

.quick-stats .stat-value.success {
  color: #00ff88;
}

.quick-stats .stat-value.warning {
  color: #ffaa00;
}

/* 风险提示 */
.risk-list {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.risk-item {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 12px;
  background: rgba(0, 30, 60, 0.4);
  border-radius: 8px;
  border-left: 3px solid transparent;
  transition: all 0.3s;
}

.risk-item:hover {
  background: rgba(0, 168, 232, 0.1);
}

.risk-item.high {
  border-left-color: #ff4d4f;
}

.risk-item.medium {
  border-left-color: #ffaa00;
}

.risk-item.low {
  border-left-color: #1890ff;
}

.risk-icon {
  font-size: 18px;
  color: #ff4d4f;
}

.risk-item.medium .risk-icon {
  color: #ffaa00;
}

.risk-item.low .risk-icon {
  color: #1890ff;
}

.risk-content {
  flex: 1;
}

.risk-title {
  color: #e0f7ff;
  font-size: 13px;
  font-weight: 600;
  margin-bottom: 4px;
}

.risk-desc {
  color: rgba(160, 208, 255, 0.7);
  font-size: 11px;
  margin-bottom: 4px;
  line-height: 1.4;
}

.risk-time {
  color: rgba(160, 208, 255, 0.5);
  font-size: 10px;
}

.risk-actions {
  flex-shrink: 0;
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

/* 响应式调整 */
@media (max-width: 1200px) {
  .finance-grid {
    grid-template-columns: 1fr;
  }

  .quick-stats {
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

  .quick-stats {
    grid-template-columns: repeat(2, 1fr);
  }

  .panel-controls {
    grid-template-columns: 1fr;
  }
}
</style>