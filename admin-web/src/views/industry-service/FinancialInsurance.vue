<template>
  <div class="page-container financial-insurance-page">
    <!-- 压缩的头部 -->
    <div class="page-header">
      <div class="header-content">
        <h1 class="page-title">金融保险服务</h1>
        <p class="page-subtitle">构建养殖金融服务闭环 - 风险智能预警，服务精准触达</p>
      </div>
      <div class="header-actions">
        <el-button size="small" type="danger" :icon="Warning" @click="createFromRisk">从风险创建</el-button>
        <el-button size="small" type="primary" :icon="Plus" @click="applyProduct">申请</el-button>
        <el-button size="small" type="success" :icon="Download" @click="exportReport">导出</el-button>
        <el-button size="small" type="warning" :icon="Setting" @click="showSettingsDialog = true">设置</el-button>
        <el-button size="small" :icon="Refresh" @click="refreshData" :loading="loading">刷新</el-button>
      </div>
    </div>

    <!-- 压缩的指标卡片 - 2行3列 -->
    <div class="stats-grid">
      <div class="stat-item credit-stat" @click="drillDown('credit')">
        <div class="stat-icon">💰</div>
        <div class="stat-content">
          <div class="stat-value">{{ totalCredit }}</div>
          <div class="stat-label">累计授信</div>
        </div>
        <div class="stat-trend positive">+{{ creditTrend }}%</div>
      </div>
      <div class="stat-item coverage-stat" @click="drillDown('coverage')">
        <div class="stat-icon">🛡️</div>
        <div class="stat-content">
          <div class="stat-value">{{ insuranceCoverage }}%</div>
          <div class="stat-label">保险覆盖率</div>
        </div>
        <div class="stat-trend positive">+{{ coverageTrend }}%</div>
      </div>
      <div class="stat-item enterprise-stat" @click="drillDown('enterprise')">
        <div class="stat-icon">🏢</div>
        <div class="stat-content">
          <div class="stat-value">{{ enterpriseCount }}</div>
          <div class="stat-label">服务企业</div>
        </div>
        <div class="stat-trend positive">+{{ enterpriseTrend }}</div>
      </div>
      <div class="stat-item approval-stat" @click="drillDown('approval')">
        <div class="stat-icon">✅</div>
        <div class="stat-content">
          <div class="stat-value">{{ approvalRate }}%</div>
          <div class="stat-label">审批通过率</div>
        </div>
        <div class="stat-trend neutral">{{ approvalTrend }}%</div>
      </div>
      <div class="stat-item claim-stat" @click="drillDown('claim')">
        <div class="stat-icon">📋</div>
        <div class="stat-content">
          <div class="stat-value">{{ claimRate }}%</div>
          <div class="stat-label">理赔成功率</div>
        </div>
        <div class="stat-trend positive">+{{ claimTrend }}%</div>
      </div>
    </div>

    <!-- 三列布局：左:中:右 = 3:4:3 -->
    <div class="three-col-layout">
      <!-- 左侧列 (3份) - 产品类型占比 + 风险预警 + 智能推荐 -->
      <div class="col-left">
        <!-- 金融产品类型占比卡片 (修复图表) -->
        <div class="finance-card chart-card" style="height: 35%">
          <div class="card-header">
            <h3>📊 产品类型占比</h3>
            <el-select v-model="chartPeriod" size="small" style="width: 70px;" @change="initProductChart">
              <el-option label="本月" value="month" />
              <el-option label="季度" value="quarter" />
            </el-select>
          </div>
          <div class="card-body">
            <div ref="productChartRef" class="product-chart"></div>
            <div class="chart-legend-mini">
              <div class="legend-item" v-for="item in productTypeData" :key="item.name" @click="filterByProductType(item.name)">
                <span class="legend-color" :style="{ background: item.color }"></span>
                <span class="legend-name">{{ item.name }}</span>
                <span class="legend-value">{{ item.count }}</span>
              </div>
            </div>
          </div>
        </div>

        <!-- 风险预警列表卡片 -->
        <div class="finance-card risk-card" style="height: 35%">
          <div class="card-header">
            <h3>⚠️ 风险预警</h3>
            <el-button size="small" type="danger" link @click="showAllRisks">全部</el-button>
          </div>
          <div class="card-body">
            <div class="risk-list-mini">
              <div class="risk-item" v-for="risk in riskWarnings" :key="risk.id" :class="risk.level">
                <div class="risk-header">
                  <span class="risk-type">{{ getRiskIcon(risk.type) }} {{ risk.type }}</span>
                  <el-tag :type="getRiskLevelTag(risk.level)" size="small">{{ getRiskLevelText(risk.level) }}</el-tag>
                </div>
                <div class="risk-title">{{ risk.title }}</div>
                <div class="risk-meta">{{ risk.location }} · {{ risk.time }}</div>
              </div>
            </div>
          </div>
        </div>

        <!-- 智能保险推荐卡片 -->
        <div class="finance-card insurance-card" style="height: 30%">
          <div class="card-header">
            <h3>🛡️ 智能推荐</h3>
            <el-button size="small" :icon="Refresh" circle @click="refreshInsuranceRecommendations"></el-button>
          </div>
          <div class="card-body">
            <div class="insurance-list-mini">
              <div class="insurance-item" v-for="plan in insuranceRecommendations" :key="plan.id" @click="viewInsuranceDetail(plan)">
                <div class="insurance-header">
                  <span class="insurance-name">{{ plan.name }}</span>
                  <el-tag :type="getRiskTag(plan.riskLevel)" size="small">{{ plan.riskLevel }}</el-tag>
                </div>
                <div class="insurance-reason">{{ plan.reason }}</div>
                <div class="insurance-price">{{ plan.premium }}</div>
              </div>
            </div>
          </div>
        </div>
      </div>

      <!-- 中间列 (4份) - 金融产品列表 + 理赔记录 -->
      <div class="col-center">
        <!-- 金融产品列表 (占65%) -->
        <div class="finance-card product-list-card" style="height: 65%">
          <div class="card-header">
            <h3>💳 金融产品列表</h3>
            <div class="card-actions">
              <el-checkbox v-model="showRecommendedOnly" size="small">仅推荐</el-checkbox>
              <el-input v-model="searchQuery" placeholder="搜索..." size="small" style="width: 120px;" clearable>
                <template #prefix><el-icon><Search /></el-icon></template>
              </el-input>
              <el-select v-model="productTypeFilter" placeholder="类型" size="small" style="width: 80px;" @change="filterProducts">
                <el-option label="全部" value="" />
                <el-option label="贷款" value="loan" />
                <el-option label="保险" value="insurance" />
                <el-option label="租赁" value="lease" />
              </el-select>
            </div>
          </div>
          <div class="card-body">
            <div class="batch-actions" v-if="selectedProducts.length > 0">
              <span class="selected-count">已选 {{ selectedProducts.length }} 个</span>
              <el-button size="small" type="primary" @click="batchApprove">审批</el-button>
              <el-button size="small" type="success" @click="batchExport">导出</el-button>
            </div>

            <el-table :data="filteredProducts.slice(0, 6)" class="product-table" @selection-change="handleSelectionChange" :max-height="300">
              <el-table-column type="selection" width="35" />
              <el-table-column prop="id" label="编号" width="70">
                <template #default="scope">
                  <span class="product-code">{{ scope.row.id }}</span>
                </template>
              </el-table-column>
              <el-table-column prop="name" label="产品名称" min-width="150">
                <template #default="scope">
                  <div class="product-name">
                    <span class="name-text">{{ scope.row.name }}</span>
                    <el-tag v-if="scope.row.recommended" type="danger" size="small" effect="dark">荐</el-tag>
                  </div>
                </template>
              </el-table-column>
              <el-table-column prop="type" label="类型" width="60">
                <template #default="scope">
                  <el-tag :type="getProductTypeTag(scope.row.type)" size="small" effect="dark">
                    {{ getProductTypeText(scope.row.type).slice(0,2) }}
                  </el-tag>
                </template>
              </el-table-column>
              <el-table-column prop="rate" label="利率" width="60">
                <template #default="scope">
                  <span class="rate-value" :class="getRateClass(scope.row.rate)">{{ scope.row.rate }}</span>
                </template>
              </el-table-column>
              <el-table-column prop="maxAmount" label="额度" width="70" />
              <el-table-column prop="applyCount" label="申请" width="50">
                <template #default="scope">
                  <span>{{ scope.row.applyCount }}人</span>
                </template>
              </el-table-column>
              <el-table-column prop="status" label="状态" width="60">
                <template #default="scope">
                  <span class="status-badge" :class="scope.row.status">{{ getStatusText(scope.row.status) }}</span>
                </template>
              </el-table-column>
              <el-table-column label="操作" width="90" fixed="right">
                <template #default="scope">
                  <el-button size="small" link @click="handleViewDetail(scope.row)">详情</el-button>
                </template>
              </el-table-column>
            </el-table>

            <div class="table-footer">
              <div class="footer-stats">共 {{ filteredProducts.length }} 个产品</div>
              <el-pagination
                v-model:current-page="currentPage"
                v-model:page-size="pageSize"
                :page-sizes="[10, 20]"
                :total="filteredProducts.length"
                layout="sizes, prev, pager, next"
                small
              />
            </div>
          </div>
        </div>

        <!-- 理赔记录卡片 (占35%) - 移到中间列下方 -->
        <div class="finance-card claim-card" style="height: 35%">
          <div class="card-header">
            <h3>📋 理赔记录</h3>
            <el-button size="small" type="primary" link @click="showClaimDialog = true">申请理赔</el-button>
          </div>
          <div class="card-body">
            <div class="claim-list">
              <div class="claim-item" v-for="claim in claimRecords" :key="claim.id" @click="viewClaimDetail(claim)">
                <div class="claim-header">
                  <span class="claim-id">{{ claim.id }}</span>
                  <el-tag :type="getClaimStatusTag(claim.status)" size="small">{{ claim.status }}</el-tag>
                </div>
                <div class="claim-info">
                  <span class="claim-policy">{{ claim.policyName }}</span>
                  <span class="claim-amount">{{ claim.amount }}</span>
                </div>
                <el-progress :percentage="claim.progress" :stroke-width="4" :show-text="false" />
              </div>
            </div>
          </div>
        </div>
      </div>

      <!-- 右侧列 (3份) - 申请进度 + 快速操作 -->
      <div class="col-right">
        <!-- 申请进度跟踪卡片 -->
        <div class="finance-card progress-card" style="height: 60%">
          <div class="card-header">
            <h3>📈 申请进度</h3>
            <el-select v-model="progressFilter" size="small" style="width: 70px;">
              <el-option label="全部" value="all" />
              <el-option label="审批" value="approving" />
            </el-select>
          </div>
          <div class="card-body">
            <div class="progress-list">
              <div class="progress-item" v-for="app in applicationProgress" :key="app.id" @click="trackApplication(app)">
                <div class="progress-header">
                  <span class="progress-product">{{ app.productName }}</span>
                  <span class="progress-stage" :class="app.currentStage">{{ getStageText(app.currentStage) }}</span>
                </div>
                <div class="progress-time">{{ app.stages.apply.time }}</div>
                <div class="progress-flow">
                  <span class="flow-dot" :class="{ active: app.stages.apply.completed }"></span>
                  <span class="flow-line"></span>
                  <span class="flow-dot" :class="{ active: app.stages.approve.completed }"></span>
                  <span class="flow-line"></span>
                  <span class="flow-dot" :class="{ active: app.stages.disburse.completed }"></span>
                </div>
              </div>
            </div>
          </div>
        </div>

        <!-- 快速操作卡片 -->
        <div class="finance-card quick-card" style="height: 40%">
          <div class="card-header">
            <h3>⚡ 快速操作</h3>
          </div>
          <div class="card-body">
            <div class="quick-actions">
              <div class="quick-action" @click="createFromRisk">
                <span class="quick-icon">⚠️</span>
                <span class="quick-text">从风险创建</span>
              </div>
              <div class="quick-action" @click="applyProduct">
                <span class="quick-icon">➕</span>
                <span class="quick-text">申请产品</span>
              </div>
              <div class="quick-action" @click="exportReport">
                <span class="quick-icon">📥</span>
                <span class="quick-text">导出报告</span>
              </div>
              <div class="quick-action" @click="showSettingsDialog = true">
                <span class="quick-icon">⚙️</span>
                <span class="quick-text">服务设置</span>
              </div>
            </div>
          </div>
        </div>
      </div>
    </div>

     <!-- 产品详情弹窗 -->
    <el-dialog v-model="showProductDetailDialog" :title="'产品详情 - ' + (selectedProduct?.name || '')" width="800px" class="finance-dialog">
      <div class="product-detail" v-if="selectedProduct">
        <div class="detail-header">
          <div class="header-left">
            <span class="product-code">{{ selectedProduct.id }}</span>
            <el-tag :type="getProductTypeTag(selectedProduct.type)" size="small">{{ getProductTypeText(selectedProduct.type) }}</el-tag>
            <el-tag :type="getStatusTag(selectedProduct.status)" size="small">{{ getStatusText(selectedProduct.status) }}</el-tag>
            <el-tag v-if="selectedProduct.recommended" type="danger" size="small">推荐</el-tag>
          </div>
          <div class="header-right">
            <el-button type="primary" @click="handleApply(selectedProduct)" v-if="selectedProduct.status === 'active'">立即申请</el-button>
          </div>
        </div>
        
        <div class="detail-content">
          <div class="info-grid">
            <div class="info-item">
              <span class="info-label">产品名称</span>
              <span class="info-value">{{ selectedProduct.name }}</span>
            </div>
            <div class="info-item">
              <span class="info-label">利率/费率</span>
              <span class="info-value" :class="getRateClass(selectedProduct.rate)">{{ selectedProduct.rate }}</span>
            </div>
            <div class="info-item">
              <span class="info-label">最高额度</span>
              <span class="info-value">{{ selectedProduct.maxAmount }}</span>
            </div>
            <div class="info-item">
              <span class="info-label">期限</span>
              <span class="info-value">{{ selectedProduct.term }}</span>
            </div>
            <div class="info-item">
              <span class="info-label">发行机构</span>
              <span class="info-value">{{ selectedProduct.issuer }}</span>
            </div>
            <div class="info-item">
              <span class="info-label">申请人数</span>
              <span class="info-value">{{ selectedProduct.applyCount }}人</span>
            </div>
          </div>
          
          <div class="description-section">
            <h4>产品简介</h4>
            <div class="product-description">{{ selectedProduct.description }}</div>
          </div>
          
          <div class="requirements-section">
            <h4>申请条件</h4>
            <div class="requirements-list">
              <ul>
                <li v-for="(item, index) in selectedProduct.requirements" :key="index">{{ item }}</li>
              </ul>
            </div>
          </div>
          
          <div class="materials-section">
            <h4>所需材料</h4>
            <div class="materials-list">
              <div class="material-item" v-for="(material, index) in selectedProduct.materials" :key="index">
                <span class="material-icon">📄</span>
                <span class="material-name">{{ material }}</span>
              </div>
            </div>
          </div>
        </div>
      </div>
    </el-dialog>

    <!-- 批量操作结果弹窗 -->
    <el-dialog v-model="showBatchResultDialog" title="操作结果" width="500px" class="finance-dialog">
      <div class="batch-result">
        <div class="result-icon" :class="batchResult.success ? 'success' : 'error'">
          {{ batchResult.success ? '✅' : '❌' }}
        </div>
        <div class="result-title">{{ batchResult.title }}</div>
        <div class="result-content">{{ batchResult.content }}</div>
        <div class="result-details" v-if="batchResult.details && batchResult.details.length > 0">
          <h4>详细信息</h4>
          <ul>
            <li v-for="(detail, index) in batchResult.details" :key="index">{{ detail }}</li>
          </ul>
        </div>
      </div>
      <template #footer>
        <el-button @click="showBatchResultDialog = false">确定</el-button>
      </template>
    </el-dialog>

    <!-- 服务设置弹窗 -->
    <el-dialog v-model="showSettingsDialog" title="金融服务设置" width="600px" class="finance-dialog">
      <div class="settings-content">
        <div class="setting-group">
          <h4>风险预警设置</h4>
          <div class="setting-item">
            <span class="setting-label">风险预警阈值</span>
            <el-slider v-model="settings.riskThreshold" :min="0" :max="100" :step="5" show-input style="width: 200px;" />
          </div>
          <div class="setting-item">
            <span class="setting-label">自动触发预警</span>
            <el-switch v-model="settings.autoAlert" active-text="启用" inactive-text="禁用" />
          </div>
        </div>
        <div class="setting-group">
          <h4>审批设置</h4>
          <div class="setting-item">
            <span class="setting-label">自动审批</span>
            <el-switch v-model="settings.autoApproval" active-text="启用" inactive-text="禁用" />
          </div>
          <div class="setting-item">
            <span class="setting-label">审批提醒</span>
            <el-switch v-model="settings.approvalReminder" active-text="启用" inactive-text="禁用" />
          </div>
        </div>
        <div class="setting-group">
          <h4>智能联动</h4>
          <div class="setting-item">
            <span class="setting-label">与精准养殖联动</span>
            <el-switch v-model="settings.farmingLinkage" active-text="启用" inactive-text="禁用" />
          </div>
          <div class="setting-item">
            <span class="setting-label">与灾害预警联动</span>
            <el-switch v-model="settings.disasterLinkage" active-text="启用" inactive-text="禁用" />
          </div>
          <div class="setting-item">
            <span class="setting-label">数据实时同步</span>
            <el-switch v-model="settings.dataSync" active-text="启用" inactive-text="禁用" />
          </div>
        </div>
      </div>
      <template #footer>
        <el-button @click="showSettingsDialog = false">取消</el-button>
        <el-button type="primary" @click="saveSettings">保存设置</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted, nextTick } from 'vue'
import { Plus, Refresh, Download, Search, Close, Check, Bell, Setting, Warning } from '@element-plus/icons-vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import * as echarts from 'echarts'

const loading = ref(false)
const searchQuery = ref('')
const productTypeFilter = ref('')
const showRecommendedOnly = ref(false)
const currentPage = ref(1)
const pageSize = ref(10)
const selectedProduct = ref(null)
const selectedProducts = ref([])
const chartPeriod = ref('month')
const progressFilter = ref('all')

const showProductDetailDialog = ref(false)
const showBatchResultDialog = ref(false)
const showSettingsDialog = ref(false)
const showClaimDialog = ref(false)

const batchResult = reactive({
  success: false,
  title: '',
  content: '',
  details: []
})

const settings = reactive({
  riskThreshold: 80,
  autoAlert: true,
  autoApproval: true,
  approvalReminder: true,
  farmingLinkage: true,
  disasterLinkage: true,
  dataSync: true
})

const totalCredit = ref('2.8亿')
const creditTrend = ref(12.5)
const insuranceCoverage = ref(86)
const coverageTrend = ref(3.2)
const enterpriseCount = ref(245)
const enterpriseTrend = ref(15)
const approvalRate = ref(92.5)
const approvalTrend = ref(-0.8)
const claimRate = ref(96.8)
const claimTrend = ref(2.1)

const products = reactive([
  {
    id: 'FP001',
    name: '水产养殖专项贷款',
    type: 'loan',
    rate: '4.35%',
    maxAmount: '500万',
    term: '3年',
    issuer: '农业银行',
    applyCount: 128,
    status: 'active',
    recommended: true,
    description: '专为水产养殖企业设计的低息贷款产品，支持养殖设施建设、苗种采购等资金需求。',
    requirements: ['具有合法养殖资质', '经营满2年以上', '信用记录良好', '提供有效担保'],
    materials: ['营业执照', '养殖许可证', '财务报表', '担保材料']
  },
  {
    id: 'FP002',
    name: '水产养殖综合保险',
    type: 'insurance',
    rate: '1.2%',
    maxAmount: '1000万',
    term: '1年',
    issuer: '太平洋保险',
    applyCount: 342,
    status: 'active',
    recommended: true,
    description: '覆盖台风、病害、水质污染等多种风险的综合性养殖保险，保障全面。',
    requirements: ['具有养殖资质', '养殖设施符合标准', '无重大理赔记录'],
    materials: ['养殖许可证', '设施清单', '历史产量证明']
  },
  {
    id: 'FP003',
    name: '养殖设施融资租赁',
    type: 'lease',
    rate: '5.8%',
    maxAmount: '300万',
    term: '5年',
    issuer: '融资租赁公司',
    applyCount: 56,
    status: 'active',
    recommended: false,
    description: '支持养殖设备、智能设施等固定资产的融资租赁服务，缓解资金压力。',
    requirements: ['企业信用良好', '有稳定经营收入', '设备用途明确'],
    materials: ['企业征信报告', '收入证明', '设备采购合同']
  },
  {
    id: 'FP004',
    name: '渔业发展基金',
    type: 'fund',
    rate: '3.9%',
    maxAmount: '800万',
    term: '2年',
    issuer: '农业发展银行',
    applyCount: 89,
    status: 'active',
    recommended: false,
    description: '政策性渔业发展专项资金，支持渔业产业升级和技术改造。',
    requirements: ['符合产业政策', '项目可行性报告', '自有资金比例达标'],
    materials: ['项目申请书', '可行性报告', '资金使用计划']
  },
  {
    id: 'FP005',
    name: '灾害应急贷款',
    type: 'loan',
    rate: '3.5%',
    maxAmount: '200万',
    term: '1年',
    issuer: '建设银行',
    applyCount: 67,
    status: 'active',
    recommended: true,
    description: '针对自然灾害等突发情况提供的应急资金支持，审批快速。',
    requirements: ['遭受灾害损失', '提供灾害证明', '有还款能力'],
    materials: ['灾害证明', '损失评估报告', '还款计划']
  },
  {
    id: 'FP006',
    name: '产品质量责任险',
    type: 'insurance',
    rate: '0.8%',
    maxAmount: '500万',
    term: '1年',
    issuer: '人保财险',
    applyCount: 234,
    status: 'active',
    recommended: false,
    description: '保障因产品质量问题导致的第三方损失，降低经营风险。',
    requirements: ['产品质量合格', '有质量管理体系', '销售渠道正规'],
    materials: ['产品检测报告', '质量管理体系证书', '销售合同']
  },
  {
    id: 'FP007',
    name: '智能设备租赁',
    type: 'lease',
    rate: '6.2%',
    maxAmount: '150万',
    term: '3年',
    issuer: '科技租赁公司',
    applyCount: 45,
    status: 'active',
    recommended: false,
    description: '支持智能养殖设备、物联网系统等科技设备的融资租赁。',
    requirements: ['有技术使用能力', '设备用于养殖生产', '信用良好'],
    materials: ['技术能力证明', '设备使用计划', '信用报告']
  },
  {
    id: 'FP008',
    name: '养殖收入保险',
    type: 'insurance',
    rate: '1.5%',
    maxAmount: '600万',
    term: '1年',
    issuer: '平安保险',
    applyCount: 178,
    status: 'active',
    recommended: true,
    description: '保障因市场价格波动、产量下降等原因导致的收入损失。',
    requirements: ['有历史产量数据', '销售渠道稳定', '参加价格监测'],
    materials: ['历史产量记录', '销售合同', '价格监测协议']
  }
])

const productTypeData = computed(() => {
  const types = {
    '贷款产品': 0,
    '保险产品': 0,
    '融资租赁': 0,
    '基金产品': 0
  }
  
  products.forEach(product => {
    const type = getProductTypeText(product.type)
    if (types.hasOwnProperty(type)) {
      types[type]++
    }
  })
  
  const total = Object.values(types).reduce((sum, val) => sum + val, 0)
  
  return Object.entries(types).map(([name, count]) => ({
    name,
    count,
    percent: ((count / total) * 100).toFixed(1),
    color: getProductTypeColor(name)
  }))
})

const filteredProducts = computed(() => {
  let result = products
  
  if (searchQuery.value) {
    const search = searchQuery.value.toLowerCase()
    result = result.filter(product =>
      product.id.includes(searchQuery.value) ||
      product.name.toLowerCase().includes(search) ||
      product.issuer.toLowerCase().includes(search)
    )
  }
  
  if (productTypeFilter.value) {
    result = result.filter(product => product.type === productTypeFilter.value)
  }
  
  if (showRecommendedOnly.value) {
    result = result.filter(product => product.recommended)
  }
  
  return result
})

const canBatchApprove = computed(() => {
  return selectedProducts.value.some(product => product.status === 'active')
})

const insuranceRecommendations = reactive([
  {
    id: 'IR001',
    name: '台风灾害综合险',
    riskLevel: '高',
    reason: '基于当前台风季节和您的养殖区域位置',
    coverage: ['台风损失', '暴雨灾害', '设施损坏', '苗种损失'],
    maxCoverage: '500万元',
    claimRatio: '90%',
    premium: '15,800元'
  },
  {
    id: 'IR002',
    name: '病害防控专项险',
    riskLevel: '中',
    reason: '基于当前病害高发期和您的养殖品种',
    coverage: ['病害损失', '治疗费用', '防控投入', '产量损失'],
    maxCoverage: '300万元',
    claimRatio: '85%',
    premium: '9,200元'
  },
  {
    id: 'IR003',
    name: '水质污染责任险',
    riskLevel: '低',
    reason: '基于您的水源环境监测数据',
    coverage: ['水质污染', '第三方责任', '清理费用', '停产损失'],
    maxCoverage: '200万元',
    claimRatio: '80%',
    premium: '6,500元'
  }
])

const riskWarnings = reactive([
  {
    id: 'RW001',
    type: '贷款逾期',
    level: 'high',
    title: '2笔贷款即将到期，存在逾期风险',
    location: '恒兴示范点A区',
    time: '2024-03-15 10:30',
    impactScope: '涉及2家企业',
    estimatedLoss: '约50万元'
  },
  {
    id: 'RW002',
    type: '理赔异常',
    level: 'medium',
    title: '理赔申请异常增加，需关注',
    location: '太二示范点B区',
    time: '2024-03-14 16:20',
    impactScope: '涉及5家企业',
    estimatedLoss: '约20万元'
  },
  {
    id: 'RW003',
    type: '利率变动',
    level: 'low',
    title: '基准利率即将调整，请注意',
    location: '全部区域',
    time: '2024-03-13 09:00',
    impactScope: '涉及15家企业',
    estimatedLoss: '影响较小'
  }
])

const applicationProgress = reactive([
  {
    id: 'AP001',
    productName: '水产养殖专项贷款',
    currentStage: 'disbursed',
    stages: {
      apply: { completed: true, time: '2024-03-01 09:30', person: '张三' },
      approve: { completed: true, time: '2024-03-03 14:20', person: '李经理' },
      disburse: { completed: true, time: '2024-03-05 10:00', amount: '200万元' },
      repay: { completed: false, time: '', progress: '15%' }
    }
  },
  {
    id: 'AP002',
    productName: '水产养殖综合保险',
    currentStage: 'approving',
    stages: {
      apply: { completed: true, time: '2024-03-10 11:00', person: '李四' },
      approve: { completed: false, time: '', person: '' },
      disburse: { completed: false, time: '', amount: '' },
      repay: { completed: false, time: '', progress: '' }
    }
  },
  {
    id: 'AP003',
    productName: '养殖设施融资租赁',
    currentStage: 'apply',
    stages: {
      apply: { completed: true, time: '2024-03-12 15:30', person: '王五' },
      approve: { completed: false, time: '', person: '' },
      disburse: { completed: false, time: '', amount: '' },
      repay: { completed: false, time: '', progress: '' }
    }
  }
])

const claimRecords = reactive([
  {
    id: 'CL001',
    policyName: '水产养殖综合保险',
    amount: '15万元',
    status: '已赔付',
    applyTime: '2024-03-01',
    progress: 100
  },
  {
    id: 'CL002',
    policyName: '台风灾害综合险',
    amount: '28万元',
    status: '审核中',
    applyTime: '2024-03-10',
    progress: 60
  },
  {
    id: 'CL003',
    policyName: '产品质量责任险',
    amount: '8万元',
    status: '待补充',
    applyTime: '2024-03-12',
    progress: 30
  }
])

const getProductTypeTag = (type) => {
  const typeMap = {
    'loan': 'primary',
    'insurance': 'success',
    'lease': 'warning',
    'fund': 'info'
  }
  return typeMap[type] || 'default'
}

const getProductTypeText = (type) => {
  const typeMap = {
    'loan': '贷款产品',
    'insurance': '保险产品',
    'lease': '融资租赁',
    'fund': '基金产品'
  }
  return typeMap[type] || '未知'
}

const getProductTypeColor = (type) => {
  const colorMap = {
    '贷款产品': '#409EFF',
    '保险产品': '#67C23A',
    '融资租赁': '#E6A23C',
    '基金产品': '#909399'
  }
  return colorMap[type] || '#909399'
}

const getStatusTag = (status) => {
  const statusMap = {
    'active': 'success',
    'paused': 'warning',
    'closed': 'info'
  }
  return statusMap[status] || 'default'
}

const getStatusText = (status) => {
  const statusMap = {
    'active': '在售',
    'paused': '暂停',
    'closed': '已结束'
  }
  return statusMap[status] || '未知'
}

const getRateClass = (rate) => {
  const rateNum = parseFloat(rate.replace('%', ''))
  if (rateNum < 4) return 'low'
  if (rateNum < 6) return 'medium'
  return 'high'
}

const getStageTag = (stage) => {
  const stageMap = {
    'apply': 'info',
    'approving': 'primary',
    'disbursed': 'success',
    'repaying': 'warning'
  }
  return stageMap[stage] || 'info'
}

const getStageText = (stage) => {
  const stageMap = {
    'apply': '已申请',
    'approving': '审批中',
    'disbursed': '已放款',
    'repaying': '还款中'
  }
  return stageMap[stage] || '未知'
}

const getRiskTag = (level) => {
  const levelMap = {
    '高': 'danger',
    '中': 'warning',
    '低': 'success'
  }
  return levelMap[level] || 'info'
}

const getRiskLevelTag = (level) => {
  const levelMap = {
    'high': 'danger',
    'medium': 'warning',
    'low': 'success'
  }
  return levelMap[level] || 'info'
}

const getRiskLevelText = (level) => {
  const levelMap = {
    'high': '高风险',
    'medium': '中风险',
    'low': '低风险'
  }
  return levelMap[level] || '未知'
}

const getRiskIcon = (type) => {
  const iconMap = {
    '贷款逾期': '💰',
    '理赔异常': '📋',
    '利率变动': '📊'
  }
  return iconMap[type] || '⚠️'
}

const getClaimStatusTag = (status) => {
  const statusMap = {
    '已赔付': 'success',
    '审核中': 'primary',
    '待补充': 'warning'
  }
  return statusMap[status] || 'info'
}

const handleSelectionChange = (selection) => {
  selectedProducts.value = selection
}

const filterProducts = () => {
  currentPage.value = 1
}

const filterByProductType = (type) => {
  const typeMap = {
    '贷款产品': 'loan',
    '保险产品': 'insurance',
    '融资租赁': 'lease',
    '基金产品': 'fund'
  }
  productTypeFilter.value = typeMap[type] || ''
  filterProducts()
}

const handleViewDetail = (product) => {
  selectedProduct.value = product
  showProductDetailDialog.value = true
}

const handleApply = (product) => {
  ElMessageBox.confirm(`确定要申请 "${product.name}" 吗？`, '申请产品', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'primary'
  }).then(() => {
    ElMessage.success(`成功申请产品：${product.name}`)
  }).catch(() => {
  })
}

const batchApprove = () => {
  const activeProducts = selectedProducts.value.filter(product => product.status === 'active')
  if (activeProducts.length === 0) {
    ElMessage.warning('请选择在售的产品')
    return
  }
  
  batchResult.success = true
  batchResult.title = '批量审批成功'
  batchResult.content = `成功提交 ${activeProducts.length} 个产品的审批申请`
  batchResult.details = activeProducts.map(product => `✅ ${product.name}`)
  showBatchResultDialog.value = true
}

const batchExport = () => {
  if (selectedProducts.value.length === 0) {
    ElMessage.warning('请选择要导出的产品')
    return
  }
  
  batchResult.success = true
  batchResult.title = '批量导出成功'
  batchResult.content = `成功导出 ${selectedProducts.value.length} 个产品的数据`
  batchResult.details = selectedProducts.value.map(product => `📥 ${product.name}`)
  showBatchResultDialog.value = true
}

const batchAlert = () => {
  if (selectedProducts.value.length === 0) {
    ElMessage.warning('请选择要预警的产品')
    return
  }
  
  batchResult.success = true
  batchResult.title = '批量预警成功'
  batchResult.content = `成功触发 ${selectedProducts.value.length} 个产品的风险预警`
  batchResult.details = selectedProducts.value.map(product => `⚠️ ${product.name}`)
  showBatchResultDialog.value = true
}

const createFromRisk = () => {
  ElMessage.info('从风险创建金融服务申请功能开发中...')
}

const applyProduct = () => {
  ElMessage.info('申请金融产品功能开发中...')
}

const refreshData = () => {
  loading.value = true
  setTimeout(() => {
    loading.value = false
    ElMessage.success('金融保险数据已刷新')
  }, 1000)
}

const exportReport = () => {
  ElMessage.success('金融保险报告导出成功')
}

const drillDown = (type) => {
  switch (type) {
    case 'credit':
      ElMessage.info('查看授信额度详情')
      break
    case 'coverage':
      ElMessage.info('分析未投保企业')
      break
    case 'enterprise':
      ElMessage.info('查看服务企业详情')
      break
    case 'approval':
      ElMessage.info('分析审批详情')
      break
    case 'claim':
      ElMessage.info('查看理赔详情')
      break
  }
}

const viewApplicationDetail = (app) => {
  ElMessage.info(`查看申请详情: ${app.productName}`)
}

const trackApplication = (app) => {
  ElMessage.success(`跟踪申请进度: ${app.productName}`)
}

const refreshInsuranceRecommendations = () => {
  ElMessage.success('保险推荐已刷新')
}

const viewInsuranceDetail = (plan) => {
  ElMessage.info(`查看保险详情: ${plan.name}`)
}

const buyInsurance = (plan) => {
  ElMessageBox.confirm(`确定要投保 "${plan.name}" 吗？`, '投保确认', {
    confirmButtonText: '确定投保',
    cancelButtonText: '取消',
    type: 'primary'
  }).then(() => {
    ElMessage.success(`成功投保：${plan.name}`)
  }).catch(() => {
  })
}

const handleRisk = (risk) => {
  ElMessage.info(`处置风险: ${risk.title}`)
}

const viewRiskDetail = (risk) => {
  ElMessage.info(`查看风险详情: ${risk.title}`)
}

const showAllRisks = () => {
  ElMessage.info('查看全部风险预警')
}

const viewClaimDetail = (claim) => {
  ElMessage.info(`查看理赔详情: ${claim.id}`)
}

const saveSettings = () => {
  showSettingsDialog.value = false
  ElMessage.success('金融服务设置已保存')
}

const handleSizeChange = (size) => {
  pageSize.value = size
  currentPage.value = 1
}

const handleCurrentChange = (current) => {
  currentPage.value = current
}

const productChartRef = ref(null)
let productChart = null

// 修复产品类型占比图表
const initProductChart = () => {
  if (!productChartRef.value) return
  
  // 如果已有图表实例，先销毁
  if (productChart) {
    productChart.dispose()
    productChart = null
  }
  
  // 确保DOM元素存在且有宽高
  nextTick(() => {
    productChart = echarts.init(productChartRef.value)
    
    // 根据productTypeData生成图表数据
    const chartData = productTypeData.value.map(item => ({
      value: item.count,
      name: item.name,
      itemStyle: { color: item.color }
    }))
    
    const option = {
      backgroundColor: 'transparent',
      tooltip: {
        trigger: 'item',
        formatter: '{b}: {c}个 ({d}%)',
        backgroundColor: 'rgba(0, 20, 40, 0.9)',
        borderColor: 'rgba(64, 158, 255, 0.3)',
        borderWidth: 1,
        textStyle: { color: '#fff' }
      },
      series: [
        {
          name: '产品类型',
          type: 'pie',
          radius: ['45%', '70%'],
          center: ['50%', '50%'],
          avoidLabelOverlap: false,
          itemStyle: {
            borderRadius: 6,
            borderColor: 'rgba(0, 30, 60, 0.8)',
            borderWidth: 1
          },
          label: {
            show: false
          },
          emphasis: {
            label: {
              show: true,
              fontSize: 12,
              fontWeight: 'bold',
              color: '#fff'
            }
          },
          labelLine: {
            show: false
          },
          data: chartData
        }
      ]
    }
    
    productChart.setOption(option)
    
    // 监听窗口大小变化
    productChartRef.value.__chartInstance = productChart
  })
}

onMounted(() => {
  nextTick(() => {
    initProductChart()
  })
  
  window.addEventListener('resize', () => {
    if (productChart) {
      productChart.resize()
    }
  })
})
</script>

<style scoped>
@import '@/styles/page-styles.scss';

.financial-insurance-page {
  background: transparent;
}

.stats-grid {
  display: grid;
  grid-template-columns: repeat(5, 1fr);
  gap: 10px;
  flex-shrink: 0;
  margin-bottom: 12px;
}

.stat-item {
  position: relative;
  padding: 12px 10px;
  background: linear-gradient(135deg, rgba(26, 42, 74, 0.8) 0%, rgba(13, 31, 60, 0.9) 100%);
  border-radius: 8px;
  border: 1px solid rgba(64, 158, 255, 0.15);
  display: flex;
  align-items: center;
  gap: 8px;
  min-height: 70px;
  cursor: pointer;
  transition: all 0.2s;
}

.stat-item:hover {
  transform: translateY(-2px);
  border-color: rgba(0, 200, 255, 0.4);
  box-shadow: 0 4px 12px rgba(0, 100, 200, 0.2);
}

.stat-icon {
  font-size: 24px;
  width: 40px;
  height: 40px;
  display: flex;
  align-items: center;
  justify-content: center;
  background: rgba(64, 158, 255, 0.15);
  border-radius: 6px;
}

.stat-content {
  flex: 1;
}

.stat-value {
  font-size: 20px;
  font-weight: 700;
  color: #00ffff;
  line-height: 1.2;
  margin-bottom: 2px;
}

.stat-label {
  font-size: 11px;
  color: #8a9bb5;
}

.stat-trend {
  font-size: 11px;
  padding: 3px 8px;
  border-radius: 12px;
  white-space: nowrap;
}

.stat-trend.positive {
  background: rgba(103, 194, 58, 0.2);
  color: #67c23a;
}

.stat-trend.negative {
  color: #ff6666;
}


.stat-trend.neutral {
  background: rgba(144, 147, 153, 0.2);
  color: #909399;
}

.stat-drill {
  display: none;
}

.main-content-grid {
  display: grid;
  grid-template-columns: 2fr 1fr;
  gap: 20px;
  margin-bottom: 20px;
}

.left-section {
  display: flex;
  flex-direction: column;
  gap: 20px;
}

.right-section {
  display: flex;
  flex-direction: column;
  gap: 20px;
}

.finance-card {
  background: rgba(0, 30, 30, 0.8);
  border: 1px solid rgba(0, 200, 150, 0.1);
  border-radius: 12px;
  overflow: hidden;
  transition: all 0.3s;
}

.finance-card:hover {
  border-color: rgba(0, 200, 150, 0.3);
  box-shadow: 0 4px 15px rgba(0, 200, 150, 0.15);
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 16px 20px;
  background: linear-gradient(90deg, rgba(0, 100, 80, 0.3), transparent);
  border-bottom: 1px solid rgba(0, 200, 150, 0.1);
}

.card-header h3 {
  color: #e0fff0;
  margin: 0;
  font-size: 16px;
  font-weight: 600;
}

.card-actions {
  display: flex;
  gap: 8px;
  align-items: center;
}

.card-body {
  padding: 20px;
}

.chart-card {
  height: 35%;
  min-height: 180px;
}

.product-chart {
  height: 200px;
  margin-bottom: 20px;
}

.chart-legend {
  display: flex;
  flex-wrap: wrap;
  gap: 10px;
  margin-top: 16px;
  padding: 12px;
  background: rgba(0, 40, 40, 0.3);
  border-radius: 8px;
  border: 1px solid rgba(0, 200, 150, 0.1);
}

.chart-legend-mini {
  display: flex;
  flex-wrap: wrap;
  gap: 6px;
  margin-top: 8px;
  padding-top: 8px;
  border-top: 1px solid rgba(64, 158, 255, 0.1);
}

.chart-legend-mini .legend-item {
  display: flex;
  align-items: center;
  gap: 4px;
  font-size: 10px;
  padding: 2px 6px;
  background: rgba(0, 30, 60, 0.4);
  border-radius: 4px;
  cursor: pointer;
  transition: all 0.2s;
}

.chart-legend-mini .legend-item:hover {
  background: rgba(64, 158, 255, 0.15);
}

.legend-item {
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 6px 12px;
  background: rgba(0, 60, 60, 0.4);
  border-radius: 8px;
  cursor: pointer;
  transition: all 0.3s ease;
  border: 1px solid rgba(0, 200, 150, 0.1);
}

.legend-item:hover {
  background: rgba(0, 100, 80, 0.5);
  border-color: rgba(0, 255, 200, 0.3);
  transform: translateY(-2px);
  box-shadow: 0 4px 12px rgba(0, 200, 150, 0.2);
}

.legend-color {
  width: 8px;
  height: 8px;
  border-radius: 2px;
}

.legend-name {
  color: #a0d0ff;
}

.legend-value {
  color: #00ffff;
  font-weight: 600;
  margin-left: 4px;
}

.legend-percent {
  color: #80b0a0;
  font-size: 12px;
  background: rgba(0, 40, 40, 0.5);
  padding: 2px 6px;
  border-radius: 4px;
}

.product-list-card {
  flex: 1;
}

.batch-actions {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 12px;
  background: rgba(0, 40, 40, 0.3);
  border-radius: 8px;
  margin-bottom: 16px;
}

.selected-count {
  color: #a0e0d0;
  font-size: 14px;
  font-weight: 500;
}

.product-table {
  background: transparent;
}

.product-code {
  font-size: 12px;
  color: #60b0a0;
  font-weight: 500;
}

.product-name {
  display: flex;
  align-items: center;
  gap: 8px;
  font-weight: 500;
  color: #e0fff0;
}

.rate-display {
  font-weight: 500;
}

.rate-display.low {
  color: #00dd88;
}

.rate-display.medium {
  color: #ffaa00;
}

.rate-display.high {
  color: #ff6666;
}

.amount-display {
  color: #a0e0d0;
  font-size: 13px;
}

.term-display {
  color: #a0e0d0;
  font-size: 12px;
}

.issuer-display {
  color: #a0e0d0;
  font-size: 12px;
}

.apply-count {
  color: #a0e0d0;
  font-size: 12px;
}

.action-buttons {
  display: flex;
  gap: 6px;
}

.pagination {
  margin-top: 20px;
  display: flex;
  justify-content: flex-end;
}

.progress-card {
  flex: 1;
}

.progress-timeline {
  display: flex;
  flex-direction: column;
  gap: 20px;
}

.timeline-item {
  display: flex;
  gap: 16px;
}

.timeline-line {
  display: flex;
  flex-direction: column;
  align-items: center;
}

.timeline-node {
  width: 16px;
  height: 16px;
  border-radius: 50%;
  background: #60b0a0;
  border: 3px solid #00dd88;
}

.timeline-node.approving {
  background: #409EFF;
  border-color: #409EFF;
  animation: pulse 2s infinite;
}

.timeline-node.disbursed {
  background: #67C23A;
  border-color: #67C23A;
}

.timeline-node.repaying {
  background: #E6A23C;
  border-color: #E6A23C;
}

.timeline-content {
  flex: 1;
  background: rgba(0, 40, 40, 0.3);
  border-radius: 8px;
  padding: 16px;
}

.app-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 12px;
}

.app-title {
  font-weight: 600;
  color: #e0fff0;
  font-size: 15px;
}

.app-flow {
  display: flex;
  align-items: center;
  gap: 8px;
  margin-bottom: 12px;
  flex-wrap: wrap;
}

.flow-step {
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 8px 12px;
  background: rgba(0, 30, 30, 0.5);
  border-radius: 6px;
  opacity: 0.5;
}

.flow-step.active {
  opacity: 1;
  background: rgba(0, 80, 60, 0.5);
  border: 1px solid rgba(0, 200, 150, 0.3);
}

.step-icon {
  font-size: 18px;
}

.step-info {
  display: flex;
  flex-direction: column;
  gap: 2px;
}

.step-name {
  color: #e0fff0;
  font-size: 12px;
  font-weight: 500;
}

.step-time {
  color: #60b0a0;
  font-size: 10px;
}

.step-person {
  color: #a0e0d0;
  font-size: 10px;
}

.flow-arrow {
  color: #60b0a0;
  font-size: 14px;
}

.app-actions {
  display: flex;
  gap: 8px;
}

.insurance-list {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.insurance-item {
  padding: 16px;
  background: rgba(0, 40, 40, 0.3);
  border-radius: 8px;
  cursor: pointer;
  transition: all 0.3s;
  border-left: 4px solid #67C23A;
}

.insurance-item:hover {
  background: rgba(0, 60, 60, 0.5);
  transform: translateX(4px);
}

.insurance-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 8px;
}

.insurance-name {
  font-weight: 600;
  color: #e0fff0;
  font-size: 14px;
}

.insurance-reason {
  font-size: 12px;
  color: #60b0a0;
  margin-bottom: 8px;
}

.insurance-coverage {
  display: flex;
  flex-wrap: wrap;
  gap: 6px;
  margin-bottom: 12px;
}

.coverage-item {
  display: flex;
  align-items: center;
  gap: 4px;
  padding: 2px 8px;
  background: rgba(0, 80, 60, 0.3);
  border-radius: 4px;
  font-size: 11px;
  color: #a0e0d0;
}

.coverage-icon {
  color: #00dd88;
}

.insurance-info {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 8px;
  margin-bottom: 12px;
}

.insurance-info .info-item {
  display: flex;
  flex-direction: column;
  gap: 2px;
}

.insurance-info .info-label {
  font-size: 11px;
  color: #60b0a0;
}

.insurance-info .info-value {
  font-size: 13px;
  color: #e0fff0;
  font-weight: 500;
}

.insurance-info .info-value.premium {
  color: #ffaa00;
}

.insurance-actions {
  display: flex;
  justify-content: flex-end;
}

.risk-list {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.risk-item {
  padding: 12px;
  background: rgba(0, 40, 40, 0.3);
  border-radius: 8px;
  border-left: 4px solid #60b0a0;
  transition: all 0.3s;
}

.risk-item.high {
  border-left-color: #F56C6C;
  background: rgba(50, 20, 20, 0.3);
}

.risk-item.medium {
  border-left-color: #E6A23C;
  background: rgba(50, 40, 20, 0.3);
}

.risk-item.low {
  border-left-color: #67C23A;
}

.risk-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 8px;
}

.risk-type {
  display: flex;
  align-items: center;
  gap: 6px;
}

.type-icon {
  font-size: 16px;
}

.type-name {
  color: #e0fff0;
  font-size: 13px;
  font-weight: 500;
}

.risk-content {
  margin-bottom: 8px;
}

.risk-title {
  color: #e0fff0;
  font-size: 13px;
  margin-bottom: 4px;
}

.risk-location {
  font-size: 11px;
  color: #a0e0d0;
  margin-bottom: 2px;
}

.risk-time {
  font-size: 10px;
  color: #60b0a0;
}

.risk-impact {
  display: flex;
  gap: 16px;
  margin-bottom: 8px;
  padding: 8px;
  background: rgba(0, 30, 30, 0.3);
  border-radius: 4px;
}

.impact-item {
  display: flex;
  flex-direction: column;
  gap: 2px;
}

.impact-label {
  font-size: 10px;
  color: #60b0a0;
}

.impact-value {
  font-size: 12px;
  color: #e0fff0;
  font-weight: 500;
}

.impact-value.loss {
  color: #F56C6C;
}

.risk-actions {
  display: flex;
  gap: 8px;
}

.claim-list {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.claim-item {
  padding: 12px;
  background: rgba(0, 40, 40, 0.3);
  border-radius: 8px;
  cursor: pointer;
  transition: all 0.3s;
}

.claim-item:hover {
  background: rgba(0, 60, 60, 0.5);
}

.claim-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 8px;
}

.claim-id {
  font-size: 12px;
  color: #60b0a0;
  font-weight: 500;
}

.claim-info {
  margin-bottom: 8px;
}

.claim-policy {
  color: #e0fff0;
  font-size: 13px;
  font-weight: 500;
  margin-bottom: 4px;
}

.claim-amount {
  font-size: 12px;
  color: #a0e0d0;
  margin-bottom: 2px;
}

.claim-amount .amount {
  color: #ffaa00;
  font-weight: 500;
}

.claim-time {
  font-size: 11px;
  color: #60b0a0;
}

.claim-progress {
  margin-top: 8px;
}

.product-detail {
  display: flex;
  flex-direction: column;
  gap: 20px;
}

.detail-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 16px;
  background: rgba(0, 60, 60, 0.3);
  border-radius: 8px;
}

.header-left {
  display: flex;
  align-items: center;
  gap: 12px;
}

.header-right {
  display: flex;
  gap: 8px;
}

.info-grid {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 16px;
}

.info-item {
  display: flex;
  flex-direction: column;
  gap: 4px;
}

.info-label {
  font-size: 12px;
  color: #80c0b0;
  font-weight: 500;
}

.info-value {
  color: #e0fff0;
  font-size: 14px;
}

.description-section,
.requirements-section,
.materials-section {
  margin-top: 20px;
}

.description-section h4,
.requirements-section h4,
.materials-section h4 {
  color: #a0e0d0;
  margin: 0 0 12px 0;
  font-size: 14px;
  font-weight: 600;
}

.product-description {
  background: rgba(0, 40, 40, 0.3);
  padding: 16px;
  border-radius: 8px;
  color: #e0fff0;
  line-height: 1.5;
}

.requirements-list {
  background: rgba(0, 40, 40, 0.3);
  padding: 16px;
  border-radius: 8px;
}

.requirements-list ul {
  margin: 0;
  padding-left: 20px;
}

.requirements-list li {
  color: #e0fff0;
  margin-bottom: 6px;
  line-height: 1.4;
}

.materials-list {
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.material-item {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 12px;
  background: rgba(0, 40, 40, 0.3);
  border-radius: 6px;
}

.material-icon {
  font-size: 18px;
}

.material-name {
  color: #e0fff0;
  font-size: 13px;
}

.batch-result {
  display: flex;
  flex-direction: column;
  align-items: center;
  text-align: center;
  padding: 20px;
}

.result-icon {
  font-size: 48px;
  margin-bottom: 16px;
}

.result-icon.success {
  color: #67C23A;
}

.result-icon.error {
  color: #F56C6C;
}

.result-title {
  font-size: 18px;
  font-weight: 600;
  color: #e0fff0;
  margin-bottom: 8px;
}

.result-content {
  font-size: 14px;
  color: #a0e0d0;
  margin-bottom: 16px;
}

.result-details {
  width: 100%;
  text-align: left;
  margin-top: 16px;
  padding-top: 16px;
  border-top: 1px solid rgba(0, 200, 150, 0.2);
}

.result-details h4 {
  color: #a0e0d0;
  margin: 0 0 12px 0;
  font-size: 14px;
}

.result-details ul {
  margin: 0;
  padding-left: 20px;
}

.result-details li {
  color: #e0fff0;
  margin-bottom: 4px;
  font-size: 13px;
}

.settings-content {
  display: flex;
  flex-direction: column;
  gap: 20px;
}

.setting-group {
  background: rgba(0, 40, 40, 0.3);
  padding: 16px;
  border-radius: 8px;
}

.setting-group h4 {
  color: #a0e0d0;
  margin: 0 0 12px 0;
  font-size: 14px;
  font-weight: 600;
}

.setting-item {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 12px;
}

.setting-item:last-child {
  margin-bottom: 0;
}

.setting-label {
  color: #e0fff0;
  font-size: 14px;
}

@keyframes pulse {
  0% {
    transform: scale(1);
    opacity: 1;
  }
  50% {
    transform: scale(1.1);
    opacity: 0.8;
  }
  100% {
    transform: scale(1);
    opacity: 1;
  }
}

@media (max-width: 1600px) {
  .main-content-grid {
    grid-template-columns: 1fr;
  }
  
  .right-section {
    display: grid;
    grid-template-columns: repeat(2, 1fr);
    gap: 16px;
  }
}

@media (max-width: 1200px) {
  .stats-grid {
    grid-template-columns: repeat(3, 1fr);
  }
  
  .right-section {
    grid-template-columns: 1fr;
  }
}

@media (max-width: 768px) {
  .stats-grid {
    grid-template-columns: repeat(2, 1fr);
  }
  
  .main-content-grid {
    gap: 16px;
  }
  
  .card-header {
    flex-direction: column;
    align-items: flex-start;
    gap: 12px;
  }
  
  .card-actions {
    width: 100%;
    justify-content: space-between;
  }
  
  .info-grid {
    grid-template-columns: 1fr;
  }
  
  .batch-actions {
    flex-direction: column;
    align-items: stretch;
  }
  
  .selected-count {
    text-align: center;
  }
  
  .action-buttons {
    justify-content: center;
  }
  
  .header-content {
    text-align: center;
  }
  
  .header-actions {
    flex-wrap: wrap;
    justify-content: center;
  }
  
  .app-flow {
    flex-direction: column;
    align-items: flex-start;
  }
  
  .flow-arrow {
    transform: rotate(90deg);
    align-self: center;
  }
}

@media (max-width: 480px) {
  .stats-grid {
    grid-template-columns: 1fr;
  }
  
  .stat-item {
    padding: 16px;
  }
  
  .card-body {
    padding: 16px;
  }
  
  .header-actions {
    flex-direction: column;
    gap: 8px;
  }
  
  .header-actions button {
    width: 100%;
  }
  
  .insurance-info {
    grid-template-columns: 1fr;
  }
}

.finance-dialog {
  background: rgba(0, 30, 30, 0.95) !important;
  border: 1px solid rgba(0, 200, 150, 0.3) !important;
  border-radius: 12px !important;
}

.finance-dialog .el-dialog__header {
  background: linear-gradient(90deg, rgba(0, 100, 80, 0.3), transparent);
  border-bottom: 1px solid rgba(0, 200, 150, 0.1);
  padding: 16px 20px;
}

.finance-dialog .el-dialog__title {
  color: #e0fff0;
  font-size: 16px;
  font-weight: 600;
}

.finance-dialog .el-dialog__body {
  background: rgba(0, 20, 20, 0.8);
  color: #e0fff0;
  padding: 20px;
}

.finance-dialog .el-dialog__footer {
  background: rgba(0, 30, 30, 0.8);
  border-top: 1px solid rgba(0, 200, 150, 0.1);
  padding: 16px 20px;
}

/* 金融产品列表表格 - 深色主题适配 */
.product-table {
  background: transparent;
  border-radius: 8px;
  overflow: hidden;
}

/* 表格头部样式 */
.product-table :deep(.el-table__header-wrapper) {
  background: rgba(0, 50, 50, 0.5);
}

.product-table :deep(.el-table__header) {
  background: transparent;
}

.product-table :deep(.el-table__header-wrapper th) {
  background: rgba(0, 80, 70, 0.4) !important;
  color: #00ffcc !important;
  font-weight: 600;
  border-bottom: 1px solid rgba(0, 200, 150, 0.2) !important;
  padding: 12px 8px;
  font-size: 13px;
}

/* 表格行样式 */
.product-table :deep(.el-table__body-wrapper) {
  background: rgba(0, 30, 30, 0.3);
}

.product-table :deep(.el-table__row) {
  background: transparent !important;
  transition: all 0.3s ease;
}

.product-table :deep(.el-table__row:nth-child(even)) {
  background: rgba(0, 50, 50, 0.15) !important;
}

.product-table :deep(.el-table__row:hover) {
  background: rgba(0, 120, 100, 0.25) !important;
}

.product-table :deep(.el-table__row:hover > td) {
  background: transparent !important;
}

/* 单元格样式 */
.product-table :deep(td) {
  background: transparent !important;
  border-bottom: 1px solid rgba(0, 200, 150, 0.08) !important;
  color: #e0fff0 !important;
  padding: 12px 8px;
}

/* 选择框样式 */
.product-table :deep(.el-checkbox__inner) {
  background: rgba(0, 60, 60, 0.5);
  border-color: rgba(0, 200, 150, 0.4);
}

.product-table :deep(.el-checkbox__input.is-checked .el-checkbox__inner) {
  background: #00cc88;
  border-color: #00cc88;
}

/* 标签样式适配 */
.product-table :deep(.el-tag) {
  border: none;
  font-weight: 500;
}

.product-table :deep(.el-tag--success) {
  background: rgba(0, 200, 100, 0.2);
  color: #00ff88;
}

.product-table :deep(.el-tag--warning) {
  background: rgba(255, 170, 0, 0.2);
  color: #ffcc00;
}

.product-table :deep(.el-tag--danger) {
  background: rgba(255, 80, 80, 0.2);
  color: #ff6666;
}

.product-table :deep(.el-tag--info) {
  background: rgba(100, 150, 150, 0.2);
  color: #80cccc;
}

/* 按钮样式适配 */
.product-table :deep(.el-button) {
  background: rgba(0, 100, 80, 0.3);
  border: 1px solid rgba(0, 200, 150, 0.3);
  color: #a0e0d0;
  transition: all 0.3s ease;
}

.product-table :deep(.el-button:hover) {
  background: rgba(0, 150, 120, 0.4);
  border-color: rgba(0, 255, 200, 0.5);
  color: #e0fff0;
}

.product-table :deep(.el-button--primary) {
  background: rgba(0, 150, 100, 0.3);
  border-color: rgba(0, 200, 150, 0.4);
  color: #00ffaa;
}

.product-table :deep(.el-button--primary:hover) {
  background: rgba(0, 200, 150, 0.4);
  border-color: #00ffaa;
}

/* 空状态样式 */
.product-table :deep(.el-table__empty-block) {
  background: rgba(0, 30, 30, 0.3);
}

.product-table :deep(.el-table__empty-text) {
  color: #60b0a0;
}

/* 固定列样式 */
.product-table :deep(.el-table__fixed-right) {
  background: transparent;
}

.product-table :deep(.el-table__fixed-right::before) {
  background: transparent;
}

/* 滚动条样式 */
.product-table :deep(.el-table__body-wrapper::-webkit-scrollbar) {
  width: 8px;
  height: 8px;
}

.product-table :deep(.el-table__body-wrapper::-webkit-scrollbar-track) {
  background: rgba(0, 40, 40, 0.3);
  border-radius: 4px;
}

.product-table :deep(.el-table__body-wrapper::-webkit-scrollbar-thumb) {
  background: rgba(0, 150, 120, 0.4);
  border-radius: 4px;
}

.product-table :deep(.el-table__body-wrapper::-webkit-scrollbar-thumb:hover) {
  background: rgba(0, 200, 150, 0.5);
}

/* 分页器样式适配 */
.pagination :deep(.el-pagination) {
  color: #a0e0d0;
}

.pagination :deep(.el-pagination__total) {
  color: #80b0a0;
}

.pagination :deep(.el-pagination__sizes .el-input__inner) {
  background: rgba(0, 50, 50, 0.5);
  border-color: rgba(0, 200, 150, 0.2);
  color: #e0fff0;
}

.pagination :deep(.el-pagination__jump) {
  color: #80b0a0;
}

.pagination :deep(.el-pagination__jump .el-input__inner) {
  background: rgba(0, 50, 50, 0.5);
  border-color: rgba(0, 200, 150, 0.2);
  color: #e0fff0;
}

.pagination :deep(.el-pager li) {
  background: rgba(0, 50, 50, 0.3);
  border: 1px solid rgba(0, 200, 150, 0.1);
  color: #a0e0d0;
}

.pagination :deep(.el-pager li.active) {
  background: rgba(0, 150, 120, 0.4);
  border-color: rgba(0, 255, 200, 0.3);
  color: #00ffcc;
}

.pagination :deep(.el-pager li:hover) {
  color: #00ffcc;
}

.pagination :deep(.btn-prev),
.pagination :deep(.btn-next) {
  background: rgba(0, 50, 50, 0.3);
  border: 1px solid rgba(0, 200, 150, 0.1);
  color: #a0e0d0;
}

.pagination :deep(.btn-prev:hover),
.pagination :deep(.btn-next:hover) {
  color: #00ffcc;
}

/* ===== 三列布局：左:中:右 = 3:4:3 ===== */
.three-col-layout {
  flex: 1;
  display: grid;
  grid-template-columns: 3fr 5fr 2fr;
  gap: 12px;
  min-height: 0;
  overflow: hidden;
  margin-top: 12px;
}

/* 列通用样式 */
.col-left,
.col-center,
.col-right {
  min-width: 0;
  min-height: 0;
  overflow: hidden;
  display: flex;
  flex-direction: column;
  gap: 12px;
}

/* ===== 卡片通用样式调整 ===== */
.finance-card {
  background: rgba(0, 30, 30, 0.8);
  border: 1px solid rgba(0, 200, 150, 0.1);
  border-radius: 8px;
  overflow: hidden;
  display: flex;
  flex-direction: column;
}

.full-height {
  height: 100%;
}

.card-header {
  padding: 10px 12px;
}

.card-header h3 {
  font-size: 13px;
}

.card-body {
  padding: 10px;
  flex: 1;
  min-height: 0;
  overflow-y: auto;
}

/* ===== 迷你图表 ===== */
.mini-chart {
  height: 90px;
  width: 100%;
}

.chart-legend-mini {
  display: flex;
  flex-wrap: wrap;
  gap: 6px;
  margin-top: 8px;
  padding-top: 6px;
  border-top: 1px solid rgba(0, 200, 150, 0.1);
}

.chart-legend-mini .legend-item {
  display: flex;
  align-items: center;
  gap: 4px;
  font-size: 9px;
  padding: 2px 4px;
  background: rgba(0, 40, 40, 0.4);
  border-radius: 3px;
  cursor: pointer;
}

.legend-color {
  width: 6px;
  height: 6px;
  border-radius: 2px;
}

.legend-name {
  color: #a0e0d0;
}

.legend-value {
  color: #00ffcc;
  font-weight: 600;
}

/* ===== 风险预警迷你 ===== */
.risk-list-mini {
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.risk-list-mini .risk-item {
  padding: 8px;
  background: rgba(0, 40, 40, 0.3);
  border-radius: 4px;
  border-left: 3px solid;
}

.risk-list-mini .risk-item.high {
  border-left-color: #f56c6c;
  background: rgba(245, 108, 108, 0.05);
}

.risk-list-mini .risk-item.medium {
  border-left-color: #e6a23c;
  background: rgba(230, 162, 60, 0.05);
}

.risk-list-mini .risk-item.low {
  border-left-color: #67c23a;
}

.risk-list-mini .risk-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 4px;
}

.risk-list-mini .risk-type {
  font-size: 10px;
  color: #e0fff0;
}

.risk-list-mini .risk-title {
  font-size: 11px;
  color: #fff;
  margin-bottom: 4px;
}

.risk-list-mini .risk-meta {
  font-size: 8px;
  color: #60b0a0;
}

/* ===== 理赔记录迷你 ===== */
.claim-list-mini {
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.claim-list-mini .claim-item {
  padding: 8px;
  background: rgba(0, 40, 40, 0.3);
  border-radius: 4px;
  cursor: pointer;
  transition: all 0.2s;
}

.claim-list-mini .claim-item:hover {
  background: rgba(0, 80, 60, 0.4);
}

.claim-list-mini .claim-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 4px;
}

.claim-list-mini .claim-id {
  font-size: 9px;
  color: #60b0a0;
  font-family: monospace;
}

.claim-list-mini .claim-info {
  font-size: 10px;
  color: #a0e0d0;
  margin-bottom: 4px;
}

/* ===== 产品列表表格优化 ===== */
.product-list-card .card-body {
  padding: 8px;
  height: calc(100% - 45px);
  overflow-y: auto;
}

.product-code {
  font-size: 10px;
  color: #60b0a0;
  font-family: monospace;
}

.product-name {
  display: flex;
  align-items: center;
  gap: 4px;
}

.name-text {
  font-size: 11px;
  color: #e0fff0;
}

.rate-value {
  font-size: 10px;
  font-weight: 600;
}

.rate-value.low {
  color: #00dd88;
}

.rate-value.medium {
  color: #ffaa00;
}

.rate-value.high {
  color: #ff6666;
}

.status-badge {
  font-size: 9px;
  padding: 2px 6px;
  border-radius: 10px;
  display: inline-block;
}

.status-badge.active {
  background: rgba(103, 194, 58, 0.2);
  color: #67c23a;
}

.status-badge.paused {
  background: rgba(230, 162, 60, 0.2);
  color: #e6a23c;
}

.status-badge.closed {
  background: rgba(144, 147, 153, 0.2);
  color: #909399;
}

.table-footer {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-top: 8px;
  padding-top: 8px;
  border-top: 1px solid rgba(0, 200, 150, 0.1);
  font-size: 11px;
}

.footer-stats {
  color: #60b0a0;
}

/* ===== 智能推荐迷你 ===== */
.insurance-list-mini {
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.insurance-list-mini .insurance-item {
  padding: 8px;
  background: rgba(0, 40, 40, 0.3);
  border-radius: 4px;
  border-left: 3px solid #67c23a;
  cursor: pointer;
  transition: all 0.2s;
}

.insurance-list-mini .insurance-item:hover {
  background: rgba(0, 80, 60, 0.4);
}

.insurance-list-mini .insurance-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 4px;
}

.insurance-list-mini .insurance-name {
  font-size: 11px;
  color: #e0fff0;
  font-weight: 600;
}

.insurance-list-mini .insurance-reason {
  font-size: 9px;
  color: #60b0a0;
  margin-bottom: 4px;
}

.insurance-list-mini .insurance-price {
  font-size: 11px;
  color: #00ffcc;
  font-weight: 600;
  text-align: right;
}

/* ===== 申请进度迷你 ===== */
.progress-list-mini {
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.progress-item {
  padding: 8px;
  background: rgba(0, 40, 40, 0.3);
  border-radius: 4px;
  cursor: pointer;
  transition: all 0.2s;
}

.progress-item:hover {
  background: rgba(0, 80, 60, 0.4);
}

.progress-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 4px;
}

.progress-product {
  font-size: 10px;
  color: #e0fff0;
}

.progress-stage {
  font-size: 8px;
  padding: 2px 6px;
  border-radius: 8px;
}

.progress-stage.approving {
  background: rgba(64, 158, 255, 0.2);
  color: #409eff;
}

.progress-stage.disbursed {
  background: rgba(103, 194, 58, 0.2);
  color: #67c23a;
}

.progress-stage.repaying {
  background: rgba(230, 162, 60, 0.2);
  color: #e6a23c;
}

.progress-time {
  font-size: 8px;
  color: #60b0a0;
}

/* ===== 快速操作卡片 ===== */
.quick-actions {
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.quick-action {
  display: flex;
  align-items: center;
  gap: 10px;
  padding: 8px 10px;
  background: rgba(0, 40, 40, 0.3);
  border-radius: 4px;
  cursor: pointer;
  transition: all 0.2s;
}

.quick-action:hover {
  background: rgba(0, 100, 80, 0.4);
}

.quick-icon {
  font-size: 16px;
}

.quick-text {
  font-size: 11px;
  color: #e0fff0;
}

/* ===== 指标卡片加大 ===== */
.stats-grid {
  display: grid;
  grid-template-columns: repeat(5, 1fr);
  gap: 12px;
  margin-bottom: 12px;
}

.stat-item {
  padding: 16px 14px;
  min-height: 85px;
  display: flex;
  align-items: center;
  gap: 12px;
}

.stat-icon {
  font-size: 32px;
  width: 52px;
  height: 52px;
  display: flex;
  align-items: center;
  justify-content: center;
  background: rgba(0, 200, 150, 0.15);
  border-radius: 8px;
}

.stat-content {
  flex: 1;
}

.stat-value {
  font-size: 26px;
  font-weight: 700;
  color: #00ffcc;
  line-height: 1.2;
  margin-bottom: 4px;
}

.stat-label {
  font-size: 12px;
  color: #a0e0d0;
}

.stat-trend {
  font-size: 12px;
  padding: 4px 8px;
  border-radius: 12px;
  white-space: nowrap;
}

.stat-drill {
  display: none;
}

/* ===== 响应式 ===== */
@media (max-width: 1400px) {
  .stats-grid {
    grid-template-columns: repeat(3, 1fr);
  }

  .three-col-layout {
    grid-template-columns: 3fr 3.5fr 3fr;
  }
}

@media (max-width: 1200px) {
  .three-col-layout {
    grid-template-columns: 1fr;
    overflow-y: auto;
  }

  .col-left,
  .col-center,
  .col-right {
    height: auto;
    min-height: 400px;
  }
}

/* ===== 确保组件内的指标卡片样式优先级更高 ===== */
.financial-insurance-page .stats-grid {
  display: grid;
  grid-template-columns: repeat(5, 1fr);
  gap: 10px;
  flex-shrink: 0;
  margin-bottom: 12px;
}

.financial-insurance-page .stat-item {
  position: relative;
  padding: 10px 8px;
  background: linear-gradient(135deg, rgba(26, 42, 74, 0.8) 0%, rgba(13, 31, 60, 0.9) 100%);
  border-radius: 6px;
  border: 1px solid rgba(64, 158, 255, 0.15);
  display: flex;
  align-items: center;
  gap: 6px;
  min-height: 60px;
  cursor: pointer;
  transition: all 0.2s;
}

.financial-insurance-page .stat-item:hover {
  transform: translateY(-2px);
  border-color: rgba(0, 200, 255, 0.4);
  box-shadow: 0 4px 12px rgba(0, 100, 200, 0.2);
}

.financial-insurance-page .stat-icon {
  font-size: 22px;
  width: 36px;
  height: 36px;
  display: flex;
  align-items: center;
  justify-content: center;
  background: rgba(64, 158, 255, 0.15);
  border-radius: 6px;
}

.financial-insurance-page .stat-content {
  flex: 1;
}

.financial-insurance-page .stat-value {
  font-size: 18px;
  font-weight: 700;
  color: #00ffff;
  line-height: 1.2;
  margin-bottom: 2px;
}

.financial-insurance-page .stat-label {
  font-size: 10px;
  color: #8a9bb5;
}

.financial-insurance-page .stat-trend {
  font-size: 10px;
  padding: 2px 6px;
  border-radius: 10px;
  white-space: nowrap;
}

.financial-insurance-page .stat-trend.positive {
  background: rgba(103, 194, 58, 0.2);
  color: #67c23a;
}

.financial-insurance-page .stat-trend.neutral {
  background: rgba(144, 147, 153, 0.2);
  color: #909399;
}
</style>