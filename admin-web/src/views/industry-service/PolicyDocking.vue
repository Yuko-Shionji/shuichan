<!-- src/views/industry-service/PolicyDocking.vue -->
<template>
  <div class="page-container policy-docking-page">
    <!-- 压缩的头部 -->
    <div class="page-header">
      <div class="header-content">
        <h1 class="page-title">惠农政策对接</h1>
        <p class="page-subtitle">构建政策服务闭环 - 智能匹配，精准推送，全程跟踪</p>
      </div>
      <div class="header-actions">
        <el-button size="small" type="danger" :icon="Connection" @click="createFromFarming">从养殖创建</el-button>
        <el-button size="small" type="primary" :icon="Plus" @click="addPolicy">新增</el-button>
        <el-button size="small" type="success" :icon="Download" @click="exportReport">导出</el-button>
        <el-button size="small" type="warning" :icon="Setting" @click="showSettingsDialog = true">设置</el-button>
        <el-button size="small" :icon="Refresh" @click="refreshData" :loading="loading">刷新</el-button>
      </div>
    </div>

    <!-- 压缩的指标卡片 - 2行3列 -->
    <div class="stats-grid">
      <div class="stat-item policy-stat" @click="drillDown('policy')">
        <div class="stat-icon">📜</div>
        <div class="stat-content">
          <div class="stat-value">{{ policyCount }}</div>
          <div class="stat-label">政策总数</div>
        </div>
        <div class="stat-trend positive">+{{ policyTrend }}</div>
      </div>
      <div class="stat-item recent-stat" @click="drillDown('recent')">
        <div class="stat-icon">⚡</div>
        <div class="stat-content">
          <div class="stat-value">{{ recentCount }}</div>
          <div class="stat-label">近期发布</div>
        </div>
        <div class="stat-trend positive">+{{ recentTrend }}</div>
      </div>
      <div class="stat-item enterprise-stat" @click="drillDown('enterprise')">
        <div class="stat-icon">🏢</div>
        <div class="stat-content">
          <div class="stat-value">{{ enterpriseCount }}</div>
          <div class="stat-label">申报企业</div>
        </div>
        <div class="stat-trend positive">+{{ enterpriseTrend }}</div>
      </div>
      <div class="stat-item subsidy-stat" @click="drillDown('subsidy')">
        <div class="stat-icon">💰</div>
        <div class="stat-content">
          <div class="stat-value">{{ totalSubsidy }}</div>
          <div class="stat-label">累计补贴</div>
        </div>
        <div class="stat-trend positive">+{{ subsidyTrend }}</div>
      </div>
      <div class="stat-item rate-stat" @click="drillDown('rate')">
        <div class="stat-icon">✅</div>
        <div class="stat-content">
          <div class="stat-value">{{ approvalRate }}%</div>
          <div class="stat-label">通过率</div>
        </div>
        <div class="stat-trend positive">+{{ approvalTrend }}%</div>
      </div>
    </div>

    <!-- 三列布局：左:中:右 = 3:4:3 -->
    <div class="three-col-layout">
      <!-- 左侧列 (3份) - 政策类型分布 + 热点政策 + 智能推荐 -->
      <div class="col-left">
        <!-- 政策类型分布卡片 (35%) -->
        <div class="policy-card chart-card" style="height: 35%">
          <div class="card-header">
            <h3>📊 政策类型分布</h3>
            <el-select v-model="chartPeriod" size="small" style="width: 70px;">
              <el-option label="本月" value="month" />
              <el-option label="季度" value="quarter" />
            </el-select>
          </div>
          <div class="card-body">
            <div ref="policyChartRef" class="policy-chart"></div>
            <div class="chart-legend-mini">
              <div class="legend-item" v-for="item in policyTypeData.slice(0, 4)" :key="item.name" @click="filterByPolicyType(item.name)">
                <span class="legend-color" :style="{ background: item.color }"></span>
                <span class="legend-name">{{ item.name }}</span>
                <span class="legend-value">{{ item.count }}</span>
              </div>
            </div>
          </div>
        </div>

        <!-- 热点政策卡片 (35%) -->
        <div class="policy-card hot-card" style="height: 35%">
          <div class="card-header">
            <h3>🔥 热点政策</h3>
            <el-button size="small" type="primary" link @click="viewAllHot">全部</el-button>
          </div>
          <div class="card-body">
            <div class="hot-list">
              <div class="hot-item" v-for="policy in hotPolicies.slice(0, 3)" :key="policy.id" @click="viewPolicyDetail(policy)">
                <div class="hot-badge">HOT</div>
                <div class="hot-content">
                  <div class="hot-title">{{ policy.title }}</div>
                  <div class="hot-meta">
                    <span class="meta-item">📅 {{ policy.deadline }}</span>
                    <span class="meta-item">💰 {{ policy.fundAmount }}</span>
                  </div>
                </div>
              </div>
            </div>
          </div>
        </div>

        <!-- 智能政策推荐卡片 (30%) -->
        <div class="policy-card recommend-card" style="height: 30%">
          <div class="card-header">
            <h3>🎯 智能推荐</h3>
            <el-button size="small" :icon="Refresh" circle @click="refreshRecommendations"></el-button>
          </div>
          <div class="card-body">
            <div class="recommend-list-mini">
              <div class="recommend-item" v-for="policy in recommendedPolicies.slice(0, 2)" :key="policy.id" @click="viewPolicyDetail(policy)">
                <div class="recommend-header">
                  <span class="recommend-title">{{ policy.title }}</span>
                  <el-tag :type="getMatchTag(policy.matchLevel)" size="small">{{ policy.matchLevel }}%</el-tag>
                </div>
                <div class="recommend-reason">{{ policy.reason }}</div>
              </div>
            </div>
          </div>
        </div>
      </div>

      <!-- 中间列 (4份) - 惠农政策列表 (核心区域，表格填满) -->
      <div class="col-center">
        <div class="policy-card policy-list-card full-height">
          <div class="card-header">
            <h3>📋 惠农政策列表</h3>
            <div class="card-actions">
              <el-checkbox v-model="showRecommendedOnly" size="small">仅推荐</el-checkbox>
              <el-input v-model="searchQuery" placeholder="搜索..." size="small" style="width: 120px;" clearable>
                <template #prefix><el-icon><Search /></el-icon></template>
              </el-input>
              <el-select v-model="policyTypeFilter" placeholder="类型" size="small" style="width: 80px;" @change="filterPolicies">
                <el-option label="全部" value="" />
                <el-option label="补贴" value="subsidy" />
                <el-option label="奖励" value="reward" />
                <el-option label="税收" value="tax" />
              </el-select>
            </div>
          </div>
          <div class="card-body">
            <div class="batch-actions" v-if="selectedPolicies.length > 0">
              <span class="selected-count">已选 {{ selectedPolicies.length }} 项</span>
              <el-button size="small" type="primary" @click="batchFollow">关注</el-button>
              <el-button size="small" type="success" @click="batchExport">导出</el-button>
            </div>

            <el-table 
              :data="filteredPolicies" 
              class="policy-table" 
              @selection-change="handleSelectionChange" 
              :max-height="'calc(100% - 40px)'"
              height="calc(100% - 40px)"
              style="width: 100%; height: calc(100% - 40px);">
              <el-table-column type="selection" width="35" />
              <el-table-column prop="id" label="编号" width="70">
                <template #default="scope">
                  <span class="policy-code">{{ scope.row.id }}</span>
                </template>
              </el-table-column>
              <el-table-column prop="title" label="政策标题" min-width="160">
                <template #default="scope">
                  <div class="policy-title">
                    <span class="title-text">{{ scope.row.title }}</span>
                    <el-tag v-if="scope.row.recommended" type="danger" size="small" effect="dark">荐</el-tag>
                  </div>
                  <div class="policy-dept">{{ scope.row.department }}</div>
                </template>
              </el-table-column>
              <el-table-column prop="type" label="类型" width="60">
                <template #default="scope">
                  <el-tag :type="getPolicyTypeTag(scope.row.type)" size="small" effect="dark">
                    {{ getPolicyTypeText(scope.row.type).slice(0,2) }}
                  </el-tag>
                </template>
              </el-table-column>
              <el-table-column prop="fundAmount" label="资金" width="70">
                <template #default="scope">
                  <span class="fund-display">{{ scope.row.fundAmount }}</span>
                </template>
              </el-table-column>
              <el-table-column prop="deadline" label="截止" width="70">
                <template #default="scope">
                  <span class="deadline-display" :class="getDeadlineClass(scope.row.deadline)">
                    {{ scope.row.deadline.slice(5) }}
                  </span>
                </template>
              </el-table-column>
              <el-table-column prop="applyCount" label="申报" width="50">
                <template #default="scope">
                  <span>{{ scope.row.applyCount }}家</span>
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
                  <el-button size="small" type="primary" link @click="handleApply(scope.row)" v-if="scope.row.status === 'active'">申报</el-button>
                </template>
              </el-table-column>
            </el-table>

            <div class="table-footer">
              <div class="footer-stats">共 {{ filteredPolicies.length }} 项政策</div>
              <el-pagination
                v-model:current-page="currentPage"
                v-model:page-size="pageSize"
                :page-sizes="[10, 20, 50]"
                :total="filteredPolicies.length"
                layout="sizes, prev, pager, next"
                small
              />
            </div>
          </div>
        </div>
      </div>

      <!-- 右侧列 (3份) - 我的申报进度 + 政策申报趋势 + 快速操作 -->
      <div class="col-right">
        <!-- 我的申报进度卡片 (45%) -->
        <div class="policy-card progress-card" style="height: 45%">
          <div class="card-header">
            <h3>📈 我的申报</h3>
            <el-select v-model="progressFilter" size="small" style="width: 70px;">
              <el-option label="全部" value="all" />
              <el-option label="申报中" value="applying" />
            </el-select>
          </div>
          <div class="card-body">
            <div class="progress-list-mini">
              <div class="progress-item" v-for="app in applicationProgress.slice(0, 3)" :key="app.id" @click="trackApplication(app)">
                <div class="progress-header">
                  <span class="progress-title">{{ app.policyTitle }}</span>
                  <span class="progress-stage" :class="app.currentStage">{{ getStageText(app.currentStage) }}</span>
                </div>
                <div class="progress-time">{{ app.stages.apply.time }}</div>
                <div class="progress-flow">
                  <span class="flow-dot" :class="{ active: app.stages.apply.completed }"></span>
                  <span class="flow-line"></span>
                  <span class="flow-dot" :class="{ active: app.stages.review.completed }"></span>
                  <span class="flow-line"></span>
                  <span class="flow-dot" :class="{ active: app.stages.approve.completed }"></span>
                </div>
              </div>
            </div>
          </div>
        </div>

        <!-- 政策申报趋势卡片 (30%) -->
        <div class="policy-card trend-card" style="height: 30%">
          <div class="card-header">
            <h3>📊 申报趋势</h3>
            <el-select v-model="trendPeriod" size="small" style="width: 70px;">
              <el-option label="6月" value="6m" />
              <el-option label="1年" value="1y" />
            </el-select>
          </div>
          <div class="card-body">
            <div ref="trendChartRef" class="trend-chart"></div>
          </div>
        </div>

        <!-- 快速操作卡片 (25%) -->
        <div class="policy-card quick-card" style="height: 25%">
          <div class="card-header">
            <h3>⚡ 快速操作</h3>
          </div>
          <div class="card-body">
            <div class="quick-actions">
              <div class="quick-action" @click="createFromFarming">
                <span class="quick-icon">🌱</span>
                <span class="quick-text">从养殖创建</span>
              </div>
              <div class="quick-action" @click="addPolicy">
                <span class="quick-icon">➕</span>
                <span class="quick-text">新增政策</span>
              </div>
              <div class="quick-action" @click="exportReport">
                <span class="quick-icon">📥</span>
                <span class="quick-text">导出报告</span>
              </div>
            </div>
          </div>
        </div>
      </div>
    </div>

    <!-- 政策详情弹窗 -->
    <el-dialog v-model="showPolicyDetailDialog" :title="'政策详情 - ' + (selectedPolicy?.title || '')" width="800px" class="policy-dialog">
      <div class="policy-detail" v-if="selectedPolicy">
        <div class="detail-header">
          <div class="header-left">
            <span class="policy-code">{{ selectedPolicy.id }}</span>
            <el-tag :type="getPolicyTypeTag(selectedPolicy.type)" size="small">{{ getPolicyTypeText(selectedPolicy.type) }}</el-tag>
            <el-tag :type="getStatusTag(selectedPolicy.status)" size="small">{{ getStatusText(selectedPolicy.status) }}</el-tag>
            <el-tag v-if="selectedPolicy.recommended" type="danger" size="small">推荐</el-tag>
          </div>
          <div class="header-right">
            <el-button type="primary" @click="handleApply(selectedPolicy)" v-if="selectedPolicy.status === 'active'">立即申报</el-button>
          </div>
        </div>
        
        <div class="detail-content">
          <div class="info-grid">
            <div class="info-item">
              <span class="info-label">政策标题</span>
              <span class="info-value">{{ selectedPolicy.title }}</span>
            </div>
            <div class="info-item">
              <span class="info-label">发布部门</span>
              <span class="info-value">{{ selectedPolicy.department }}</span>
            </div>
            <div class="info-item">
              <span class="info-label">资金额度</span>
              <span class="info-value highlight">{{ selectedPolicy.fundAmount }}</span>
            </div>
            <div class="info-item">
              <span class="info-label">截止日期</span>
              <span class="info-value" :class="getDeadlineClass(selectedPolicy.deadline)">{{ selectedPolicy.deadline }}</span>
            </div>
            <div class="info-item">
              <span class="info-label">申报数量</span>
              <span class="info-value">{{ selectedPolicy.applyCount }}家</span>
            </div>
            <div class="info-item">
              <span class="info-label">发布时间</span>
              <span class="info-value">{{ selectedPolicy.publishTime }}</span>
            </div>
          </div>
          
          <div class="description-section">
            <h4>政策简介</h4>
            <div class="policy-description">{{ selectedPolicy.description }}</div>
          </div>
          
          <div class="conditions-section">
            <h4>申报条件</h4>
            <div class="conditions-list">
              <ul>
                <li v-for="(item, index) in selectedPolicy.conditions" :key="index">{{ item }}</li>
              </ul>
            </div>
          </div>
          
          <div class="materials-section">
            <h4>所需材料</h4>
            <div class="materials-list">
              <div class="material-item" v-for="(material, index) in selectedPolicy.materials" :key="index">
                <span class="material-icon">📄</span>
                <span class="material-name">{{ material }}</span>
              </div>
            </div>
          </div>
        </div>
      </div>
    </el-dialog>

    <!-- 批量操作结果弹窗 -->
    <el-dialog v-model="showBatchResultDialog" title="操作结果" width="500px" class="policy-dialog">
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

    <!-- 政策设置弹窗 -->
    <el-dialog v-model="showSettingsDialog" title="政策对接设置" width="600px" class="policy-dialog">
      <div class="settings-content">
        <div class="setting-group">
          <h4>政策匹配设置</h4>
          <div class="setting-item">
            <span class="setting-label">政策匹配阈值</span>
            <el-slider v-model="settings.matchThreshold" :min="0" :max="100" :step="5" show-input style="width: 200px;" />
          </div>
          <div class="setting-item">
            <span class="setting-label">自动推送政策</span>
            <el-switch v-model="settings.autoPush" active-text="启用" inactive-text="禁用" />
          </div>
        </div>
        <div class="setting-group">
          <h4>提醒设置</h4>
          <div class="setting-item">
            <span class="setting-label">截止日期提醒</span>
            <el-switch v-model="settings.deadlineReminder" active-text="启用" inactive-text="禁用" />
          </div>
          <div class="setting-item">
            <span class="setting-label">提前提醒天数</span>
            <el-input-number v-model="settings.remindDays" :min="1" :max="30" size="small" />
          </div>
        </div>
        <div class="setting-group">
          <h4>智能联动</h4>
          <div class="setting-item">
            <span class="setting-label">与精准养殖联动</span>
            <el-switch v-model="settings.farmingLinkage" active-text="启用" inactive-text="禁用" />
          </div>
          <div class="setting-item">
            <span class="setting-label">与溯源管理联动</span>
            <el-switch v-model="settings.traceLinkage" active-text="启用" inactive-text="禁用" />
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
import { ref, reactive, computed, onMounted, nextTick, watch } from 'vue'
import { Plus, Download, Setting, Refresh, Search, Check, Bell, Connection, Warning } from '@element-plus/icons-vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import * as echarts from 'echarts'

// 状态定义
const loading = ref(false)
const searchQuery = ref('')
const policyTypeFilter = ref('')
const showRecommendedOnly = ref(false)
const currentPage = ref(1)
const pageSize = ref(10)
const selectedPolicy = ref(null)
const selectedPolicies = ref([])
const chartPeriod = ref('month')
const progressFilter = ref('all')
const trendPeriod = ref('6m')

const showPolicyDetailDialog = ref(false)
const showBatchResultDialog = ref(false)
const showSettingsDialog = ref(false)

const batchResult = reactive({
  success: false,
  title: '',
  content: '',
  details: []
})

const settings = reactive({
  matchThreshold: 70,
  autoPush: true,
  deadlineReminder: true,
  remindDays: 7,
  farmingLinkage: true,
  traceLinkage: true,
  dataSync: true
})

// 统计数据
const policyCount = ref(156)
const policyTrend = ref(8)
const recentCount = ref(28)
const recentTrend = ref(3)
const enterpriseCount = ref(324)
const enterpriseTrend = ref(42)
const totalSubsidy = ref('8.2亿')
const subsidyTrend = ref('1.2亿')
const approvalRate = ref(86.5)
const approvalTrend = ref(2.1)
const monthlyApply = ref(156)
const monthlySubsidy = ref('1.8亿')

// 政策数据
const policies = reactive([
  {
    id: 'PZ001',
    title: '水产养殖设施建设补贴',
    department: '农业农村局',
    type: 'subsidy',
    fundAmount: '200万',
    deadline: '2024-03-31',
    applyCount: 156,
    status: 'active',
    recommended: true,
    publishTime: '2024-01-15',
    description: '支持水产养殖企业进行养殖设施升级改造，包括池塘标准化改造、循环水养殖系统建设、智能监控设备安装等。',
    conditions: ['具有合法养殖资质', '养殖面积达到50亩以上', '设施改造符合环保要求', '有完善的养殖档案'],
    materials: ['养殖许可证', '设施改造方案', '环评报告', '资金使用计划']
  },
  {
    id: 'PZ002',
    title: '渔业资源保护奖励',
    department: '海洋与渔业局',
    type: 'reward',
    fundAmount: '150万',
    deadline: '2024-04-15',
    applyCount: 98,
    status: 'active',
    recommended: true,
    publishTime: '2024-01-20',
    description: '奖励在渔业资源保护、生态养殖推广、水产品质量安全等方面做出突出贡献的企业和个人。',
    conditions: ['从事渔业生产满3年', '无违法违规记录', '在资源保护方面有突出成绩', '获得相关认证或荣誉'],
    materials: ['企业资质证明', '业绩材料', '认证证书', '推荐信']
  },
  {
    id: 'PZ003',
    title: '绿色养殖税收优惠',
    department: '税务局',
    type: 'tax',
    fundAmount: '300万',
    deadline: '2024-02-28',
    applyCount: 234,
    status: 'active',
    recommended: false,
    publishTime: '2024-01-10',
    description: '对采用绿色养殖技术、获得有机认证或绿色食品认证的企业给予税收减免优惠。',
    conditions: ['获得绿色或有机认证', '养殖过程符合环保标准', '纳税信用良好', '无环境违法记录'],
    materials: ['认证证书', '环保检测报告', '纳税证明', '信用报告']
  },
  {
    id: 'PZ004',
    title: '水产技术推广补助',
    department: '科技局',
    type: 'tech',
    fundAmount: '80万',
    deadline: '2024-03-15',
    applyCount: 67,
    status: 'active',
    recommended: false,
    publishTime: '2024-01-25',
    description: '支持水产养殖新技术、新品种的引进、试验和推广，促进产业技术升级。',
    conditions: ['有技术推广能力', '技术方案科学可行', '有示范带动作用', '配套资金到位'],
    materials: ['技术方案', '专家论证意见', '配套资金证明', '推广计划']
  },
  {
    id: 'PZ005',
    title: '养殖保险保费补贴',
    department: '财政局',
    type: 'finance',
    fundAmount: '500万',
    deadline: '2024-04-30',
    applyCount: 189,
    status: 'active',
    recommended: true,
    publishTime: '2024-02-01',
    description: '对参加水产养殖保险的企业给予保费补贴，降低养殖风险，保障产业稳定发展。',
    conditions: ['已购买养殖保险', '保险品种在补贴目录内', '养殖规模达标', '无骗保记录'],
    materials: ['保险合同', '保费发票', '养殖规模证明', '银行账户']
  },
  {
    id: 'PZ006',
    title: '水产品牌创建奖励',
    department: '市场监督管理局',
    type: 'reward',
    fundAmount: '100万',
    deadline: '2024-03-20',
    applyCount: 45,
    status: 'active',
    recommended: false,
    publishTime: '2024-01-18',
    description: '鼓励企业创建自主品牌，对新获得地理标志、驰名商标、名牌产品等给予奖励。',
    conditions: ['获得相关品牌认定', '品牌使用规范', '产品质量稳定', '市场影响力大'],
    materials: ['品牌认定证书', '产品检测报告', '销售业绩证明', '品牌使用说明']
  },
  {
    id: 'PZ007',
    title: '智慧渔业建设补贴',
    department: '工业和信息化局',
    type: 'tech',
    fundAmount: '300万',
    deadline: '2024-04-10',
    applyCount: 78,
    status: 'active',
    recommended: true,
    publishTime: '2024-02-05',
    description: '支持水产养殖企业建设智慧渔业系统，包括物联网监控、智能投喂、水质监测等。',
    conditions: ['养殖规模达标', '有信息化建设需求', '技术方案成熟', '配套资金到位'],
    materials: ['建设方案', '设备清单', '预算报告', '配套资金证明']
  },
  {
    id: 'PZ008',
    title: '苗种繁育基地建设补助',
    department: '农业农村局',
    type: 'subsidy',
    fundAmount: '250万',
    deadline: '2024-03-25',
    applyCount: 56,
    status: 'active',
    recommended: false,
    publishTime: '2024-01-22',
    description: '支持水产苗种繁育基地建设，提升苗种质量和供应能力，保障产业发展基础。',
    conditions: ['具有苗种生产许可证', '繁育品种有市场前景', '技术力量雄厚', '设施条件良好'],
    materials: ['苗种生产许可证', '品种说明', '技术人员资质', '设施清单']
  }
])

// 政策类型占比计算
const policyTypeData = computed(() => {
  const types = {
    '补贴政策': 0,
    '奖励政策': 0,
    '税收优惠': 0,
    '技术支持': 0,
    '金融支持': 0
  }
  
  policies.forEach(policy => {
    const type = getPolicyTypeText(policy.type)
    if (types.hasOwnProperty(type)) {
      types[type]++
    }
  })
  
  const total = Object.values(types).reduce((sum, val) => sum + val, 0)
  
  return Object.entries(types).map(([name, count]) => ({
    name,
    count,
    percent: ((count / total) * 100).toFixed(1),
    color: getPolicyTypeColor(name)
  }))
})

// 过滤后的政策
const filteredPolicies = computed(() => {
  let result = policies
  
  if (searchQuery.value) {
    const search = searchQuery.value.toLowerCase()
    result = result.filter(policy =>
      policy.id.includes(searchQuery.value) ||
      policy.title.toLowerCase().includes(search) ||
      policy.department.toLowerCase().includes(search)
    )
  }
  
  if (policyTypeFilter.value) {
    result = result.filter(policy => policy.type === policyTypeFilter.value)
  }
  
  if (showRecommendedOnly.value) {
    result = result.filter(policy => policy.recommended)
  }
  
  return result
})

// 其他数据
const recommendedPolicies = reactive([
  {
    id: 'RP001',
    title: '水产养殖设施建设补贴',
    matchLevel: 95,
    reason: '基于您的养殖规模和设施升级需求',
    conditions: ['养殖面积达标', '设施改造需求明确', '符合环保要求'],
    fundAmount: '最高200万',
    deadline: '2024-03-31'
  },
  {
    id: 'RP002',
    title: '智慧渔业建设补贴',
    matchLevel: 88,
    reason: '基于您的智能化改造计划',
    conditions: ['有信息化建设需求', '技术方案成熟', '配套资金到位'],
    fundAmount: '最高300万',
    deadline: '2024-04-10'
  },
  {
    id: 'RP003',
    title: '养殖保险保费补贴',
    matchLevel: 82,
    reason: '基于您的养殖风险保障需求',
    conditions: ['已购买养殖保险', '保险品种在目录内', '养殖规模达标'],
    fundAmount: '保费补贴80%',
    deadline: '2024-04-30'
  }
])

const applicationProgress = reactive([
  {
    id: 'AP001',
    policyTitle: '水产养殖设施建设补贴',
    currentStage: 'reviewing',
    stages: {
      apply: { completed: true, time: '2024-02-15' },
      review: { completed: false, time: '' },
      approve: { completed: false, time: '' },
      disburse: { completed: false, time: '' }
    }
  },
  {
    id: 'AP002',
    policyTitle: '绿色养殖税收优惠',
    currentStage: 'approving',
    stages: {
      apply: { completed: true, time: '2024-02-10' },
      review: { completed: true, time: '2024-02-18' },
      approve: { completed: false, time: '' },
      disburse: { completed: false, time: '' }
    }
  },
  {
    id: 'AP003',
    policyTitle: '渔业资源保护奖励',
    currentStage: 'disbursed',
    stages: {
      apply: { completed: true, time: '2024-01-20' },
      review: { completed: true, time: '2024-01-25' },
      approve: { completed: true, time: '2024-02-01' },
      disburse: { completed: true, time: '2024-02-10' }
    }
  }
])

const hotPolicies = reactive([
  {
    id: 'HP001',
    title: '水产养殖绿色转型补贴',
    deadline: '2024-03-31',
    fundAmount: '最高300万',
    applyCount: 245
  },
  {
    id: 'HP002',
    title: '智慧渔业发展基金',
    deadline: '2024-04-10',
    fundAmount: '500万元',
    applyCount: 178
  },
  {
    id: 'HP003',
    title: '水产品质量安全奖励',
    deadline: '2024-03-20',
    fundAmount: '100万元',
    applyCount: 132
  }
])

// 工具函数
const getPolicyTypeTag = (type) => {
  const typeMap = {
    'subsidy': 'primary',
    'reward': 'success',
    'tax': 'warning',
    'tech': 'info',
    'finance': 'danger'
  }
  return typeMap[type] || 'default'
}

const getPolicyTypeText = (type) => {
  const typeMap = {
    'subsidy': '补贴政策',
    'reward': '奖励政策',
    'tax': '税收优惠',
    'tech': '技术支持',
    'finance': '金融支持'
  }
  return typeMap[type] || '未知'
}

const getPolicyTypeColor = (type) => {
  const colorMap = {
    '补贴政策': '#409EFF',
    '奖励政策': '#67C23A',
    '税收优惠': '#E6A23C',
    '技术支持': '#909399',
    '金融支持': '#F56C6C'
  }
  return colorMap[type] || '#909399'
}

const getStatusTag = (status) => {
  const statusMap = {
    'active': 'success',
    'ending': 'warning',
    'closed': 'info'
  }
  return statusMap[status] || 'default'
}

const getStatusText = (status) => {
  const statusMap = {
    'active': '可申报',
    'ending': '即将截止',
    'closed': '已截止'
  }
  return statusMap[status] || '未知'
}

const getDeadlineClass = (deadline) => {
  const now = new Date()
  const deadlineDate = new Date(deadline)
  const diffDays = Math.ceil((deadlineDate - now) / (1000 * 60 * 60 * 24))
  
  if (diffDays < 7) return 'danger'
  if (diffDays < 30) return 'warning'
  return 'normal'
}

const getStageTag = (stage) => {
  const stageMap = {
    'applying': 'info',
    'reviewing': 'primary',
    'approving': 'warning',
    'disbursed': 'success'
  }
  return stageMap[stage] || 'info'
}

const getStageText = (stage) => {
  const stageMap = {
    'applying': '申报中',
    'reviewing': '审核中',
    'approving': '审批中',
    'disbursed': '已发放'
  }
  return stageMap[stage] || '未知'
}

const getMatchTag = (level) => {
  if (level >= 90) return 'success'
  if (level >= 80) return 'primary'
  return 'warning'
}

// 事件处理
const handleSelectionChange = (selection) => {
  selectedPolicies.value = selection
}

const filterPolicies = () => {
  currentPage.value = 1
}

const filterByPolicyType = (type) => {
  const typeMap = {
    '补贴政策': 'subsidy',
    '奖励政策': 'reward',
    '税收优惠': 'tax',
    '技术支持': 'tech',
    '金融支持': 'finance'
  }
  policyTypeFilter.value = typeMap[type] || ''
  filterPolicies()
}

const handleViewDetail = (policy) => {
  selectedPolicy.value = policy
  showPolicyDetailDialog.value = true
}

const handleApply = (policy) => {
  ElMessageBox.confirm(`确定要申报 "${policy.title}" 吗？`, '政策申报', {
    confirmButtonText: '确定申报',
    cancelButtonText: '取消',
    type: 'primary'
  }).then(() => {
    ElMessage.success(`成功申报政策：${policy.title}`)
  }).catch(() => {})
}

const batchFollow = () => {
  if (selectedPolicies.value.length === 0) {
    ElMessage.warning('请选择要关注的政策')
    return
  }
  
  batchResult.success = true
  batchResult.title = '批量关注成功'
  batchResult.content = `成功关注 ${selectedPolicies.value.length} 项政策`
  batchResult.details = selectedPolicies.value.map(policy => `⭐ ${policy.title}`)
  showBatchResultDialog.value = true
}

const batchExport = () => {
  if (selectedPolicies.value.length === 0) {
    ElMessage.warning('请选择要导出的政策')
    return
  }
  
  batchResult.success = true
  batchResult.title = '批量导出成功'
  batchResult.content = `成功导出 ${selectedPolicies.value.length} 项政策数据`
  batchResult.details = selectedPolicies.value.map(policy => `📥 ${policy.title}`)
  showBatchResultDialog.value = true
}

const createFromFarming = () => {
  ElMessage.info('从养殖数据创建政策申报功能开发中...')
}

const addPolicy = () => {
  ElMessage.info('新增政策功能开发中...')
}

const refreshData = () => {
  loading.value = true
  setTimeout(() => {
    loading.value = false
    ElMessage.success('政策数据已刷新')
  }, 1000)
}

const exportReport = () => {
  ElMessage.success('政策报告导出成功')
}

const drillDown = (type) => {
  const actions = {
    'policy': '查看政策详情',
    'recent': '查看近期发布政策',
    'enterprise': '查看申报企业详情',
    'subsidy': '分析补贴详情',
    'rate': '分析通过率详情'
  }
  ElMessage.info(actions[type])
}

const viewApplicationDetail = (app) => ElMessage.info(`查看申报详情: ${app.policyTitle}`)
const trackApplication = (app) => ElMessage.success(`跟踪申报进度: ${app.policyTitle}`)

const refreshRecommendations = () => ElMessage.success('政策推荐已刷新')

const viewPolicyDetail = (policy) => ElMessage.info(`查看政策详情: ${policy.title}`)

const viewAllHot = () => ElMessage.info('查看全部热点政策')

const saveSettings = () => {
  showSettingsDialog.value = false
  ElMessage.success('政策对接设置已保存')
}

// 图表
const policyChartRef = ref(null)  // 这里已经是 policyChartRef
const trendChartRef = ref(null)
let policyChart = null
let trendChart = null

// 修复政策类型占比图表
const initPolicyChart = () => {
  // 添加延迟确保DOM完全渲染
  setTimeout(() => {
    if (!policyChartRef.value) {
      console.warn('政策图表容器不存在')
      return
    }
    
    // 如果已有图表实例，先销毁
    if (policyChart) {
      policyChart.dispose()
      policyChart = null
    }
    
    // 确保容器有宽高
    const container = policyChartRef.value
    if (container.offsetWidth === 0 || container.offsetHeight === 0) {
      console.warn('图表容器宽度或高度为0')
      return
    }
    
    policyChart = echarts.init(container)
    
    // 根据policyTypeData生成图表数据
    const chartData = policyTypeData.value.map(item => ({
      value: item.count,
      name: item.name,
      itemStyle: { color: item.color }
    }))
    
    const option = {
      backgroundColor: 'transparent',
      tooltip: {
        trigger: 'item',
        formatter: '{b}: {c}项 ({d}%)',
        backgroundColor: 'rgba(0, 30, 60, 0.9)',
        borderColor: 'rgba(64, 158, 255, 0.3)',
        borderWidth: 1,
        textStyle: { color: '#fff' }
      },
      series: [
        {
          name: '政策类型',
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
    
    policyChart.setOption(option)
    
    // 监听容器大小变化
    const resizeObserver = new ResizeObserver(() => {
      if (policyChart) {
        policyChart.resize()
      }
    })
    resizeObserver.observe(container)
    
    console.log('政策图表初始化成功')
  }, 200) // 延迟200ms确保DOM完全渲染
}

const initTrendChart = () => {
  if (!trendChartRef.value) return
  if (trendChart) trendChart.dispose()
  
  trendChart = echarts.init(trendChartRef.value)
  
  const option = {
    backgroundColor: 'transparent',
    tooltip: { trigger: 'axis' },
    grid: { left: '5%', right: '5%', bottom: '5%', top: '10%', containLabel: true },
    xAxis: {
      type: 'category',
      data: ['1月', '2月', '3月', '4月', '5月', '6月'],
      axisLine: { lineStyle: { color: 'rgba(64,158,255,0.3)' } },
      axisLabel: { color: '#a0d0ff', fontSize: 9 }
    },
    yAxis: {
      type: 'value',
      show: false,
      min: 0
    },
    series: [
      {
        name: '申报数',
        type: 'line',
        smooth: true,
        data: [120, 132, 145, 162, 148, 156],
        lineStyle: { color: '#00ff88', width: 2 },
        areaStyle: { color: 'rgba(0,255,136,0.2)' },
        symbol: 'circle',
        symbolSize: 4,
        itemStyle: { color: '#00ff88' }
      }
    ]
  }
  
  trendChart.setOption(option)
}

watch(policyTypeData, () => {
  if (policyChart) {
    policyChart.setOption({
      series: [{ data: policyTypeData.value }]
    })
  }
}, { deep: true })

watch(trendPeriod, () => {
  initTrendChart()
})

// 监听政策类型数据变化，更新图表
watch(policyTypeData, (newVal) => {
  if (policyChart) {
    const chartData = newVal.map(item => ({
      value: item.count,
      name: item.name,
      itemStyle: { color: item.color }
    }))
    policyChart.setOption({
      series: [{ data: chartData }]
    })
  } else {
    // 如果图表不存在，重新初始化
    initPolicyChart()
  }
}, { deep: true, immediate: true })

onMounted(() => {
  // 先初始化趋势图表
  initTrendChart()
  
  // 延迟初始化政策图表
  nextTick(() => {
    initPolicyChart()
  })
  
  window.addEventListener('resize', () => {
    policyChart?.resize()
    trendChart?.resize()
  })
})
</script>

<style scoped>
.policy-docking-page {
  background: transparent;
  height: 100vh;
  display: flex;
  flex-direction: column;
  background: linear-gradient(135deg, #0a1628 0%, #1a2a4a 50%, #0d1f3c 100%);
  padding: 12px;
  color: #e0e6ed;
  overflow: hidden;
}

/* ===== 压缩的头部 ===== */
.page-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 12px 16px;
  background: linear-gradient(135deg, rgba(26, 42, 74, 0.9) 0%, rgba(13, 31, 60, 0.95) 100%);
  border-radius: 10px;
  border: 1px solid rgba(64, 158, 255, 0.2);
  flex-shrink: 0;
  margin-bottom: 12px;
}

.header-content {
  display: flex;
  flex-direction: column;
  gap: 2px;
}

.page-title {
  font-size: 20px;
  font-weight: 700;
  color: #fff;
  margin: 0;
}

.page-subtitle {
  font-size: 11px;
  color: #8a9bb5;
  margin: 0;
}

.header-actions {
  display: flex;
  gap: 8px;
}

.header-actions :deep(.el-button) {
  padding: 7px 12px;
  height: 32px;
  font-size: 12px;
}

/* ===== 压缩的指标卡片 ===== */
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

/* ===== 三列布局：左:中:右 = 3:4:3 ===== */
.three-col-layout {
  flex: 1;
  display: grid;
  grid-template-columns: 3fr 4fr 3fr;
  gap: 12px;
  min-height: 0;
  overflow: hidden;
}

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

/* ===== 卡片通用样式 ===== */
.policy-card {
  background: linear-gradient(135deg, rgba(26, 42, 74, 0.8) 0%, rgba(13, 31, 60, 0.9) 100%);
  border-radius: 8px;
  border: 1px solid rgba(64, 158, 255, 0.15);
  overflow: hidden;
  display: flex;
  flex-direction: column;
}

.full-height {
  height: 100%;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 8px 12px;
  border-bottom: 1px solid rgba(64, 158, 255, 0.1);
  background: rgba(0, 0, 0, 0.2);
  flex-shrink: 0;
}

.card-header h3 {
  margin: 0;
  font-size: 13px;
  font-weight: 600;
  color: #fff;
}

.card-actions {
  display: flex;
  gap: 6px;
  align-items: center;
}

.card-body {
  padding: 10px;
  flex: 1;
  min-height: 0;
  overflow-y: auto;
  display: flex;
  flex-direction: column;
}

/* ===== 左侧：政策类型占比卡片 ===== */
.policy-chart {
  height: 100px;
  width: 100%;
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
  font-size: 9px;
  padding: 2px 6px;
  background: rgba(0, 30, 60, 0.4);
  border-radius: 4px;
  cursor: pointer;
  transition: all 0.2s;
}

.chart-legend-mini .legend-item:hover {
  background: rgba(64, 158, 255, 0.15);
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

/* ===== 左侧：热点政策卡片 ===== */
.hot-list {
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.hot-item {
  padding: 8px;
  background: rgba(0, 30, 60, 0.4);
  border-radius: 4px;
  position: relative;
  cursor: pointer;
  transition: all 0.2s;
}

.hot-item:hover {
  background: rgba(64, 158, 255, 0.1);
}

.hot-badge {
  position: absolute;
  top: 4px;
  right: 4px;
  background: #f56c6c;
  color: #fff;
  font-size: 8px;
  padding: 2px 4px;
  border-radius: 2px;
}

.hot-title {
  font-size: 11px;
  color: #e0f7ff;
  margin-bottom: 4px;
  padding-right: 30px;
  font-weight: 500;
}

.hot-meta {
  display: flex;
  gap: 8px;
  font-size: 8px;
  color: #8a9bb5;
}

/* ===== 左侧：智能推荐迷你 ===== */
.recommend-list-mini {
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.recommend-item {
  padding: 8px;
  background: rgba(0, 30, 60, 0.4);
  border-radius: 4px;
  border-left: 2px solid #67c23a;
  cursor: pointer;
  transition: all 0.2s;
}

.recommend-item:hover {
  background: rgba(64, 158, 255, 0.1);
}

.recommend-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 4px;
}

.recommend-title {
  font-size: 11px;
  color: #e0f7ff;
  font-weight: 600;
}

.recommend-reason {
  font-size: 9px;
  color: #8a9bb5;
}

/* ===== 中间：政策列表卡片 (表格填满) ===== */
.policy-list-card {
  height: 100%;
}

.policy-list-card .card-body {
  padding: 8px;
  height: calc(100% - 45px);
  overflow: hidden;
  display: flex;
  flex-direction: column;
}

.policy-table {
  width: 100%;
  flex: 1;
  min-height: 0;
}

.policy-table :deep(.el-table__header-wrapper) {
  flex-shrink: 0;
}

.policy-table :deep(.el-table__body-wrapper) {
  flex: 1;
  overflow-y: auto !important;
}

.policy-code {
  font-size: 10px;
  color: #00ffff;
  font-family: monospace;
}

.policy-title {
  display: flex;
  align-items: center;
  gap: 4px;
}

.title-text {
  font-size: 11px;
  color: #e0f7ff;
}

.policy-dept {
  font-size: 8px;
  color: #8a9bb5;
  margin-top: 2px;
}

.fund-display {
  color: #ffd700;
  font-size: 11px;
  font-weight: 600;
}

.deadline-display {
  font-size: 10px;
}

.deadline-display.danger {
  color: #f56c6c;
}

.deadline-display.warning {
  color: #e6a23c;
}

.deadline-display.normal {
  color: #a0d0ff;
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

.status-badge.ending {
  background: rgba(230, 162, 60, 0.2);
  color: #e6a23c;
}

.status-badge.closed {
  background: rgba(144, 147, 153, 0.2);
  color: #909399;
}

.batch-actions {
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 6px 8px;
  background: rgba(64, 158, 255, 0.1);
  border-radius: 4px;
  margin-bottom: 8px;
  font-size: 11px;
  flex-shrink: 0;
}

.selected-count {
  color: #00ffff;
  flex: 1;
}

.table-footer {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-top: 8px;
  padding-top: 8px;
  border-top: 1px solid rgba(64, 158, 255, 0.1);
  font-size: 11px;
  flex-shrink: 0;
}

.footer-stats {
  color: #8a9bb5;
}

/* ===== 右侧：申报进度迷你 ===== */
.progress-list-mini {
  display: flex;
  flex-direction: column;
  gap: 10px;
}

.progress-item {
  padding: 8px;
  background: rgba(0, 30, 60, 0.4);
  border-radius: 4px;
  cursor: pointer;
  transition: all 0.2s;
}

.progress-item:hover {
  background: rgba(64, 158, 255, 0.1);
}

.progress-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 4px;
}

.progress-title {
  font-size: 11px;
  color: #e0f7ff;
  font-weight: 600;
}

.progress-stage {
  font-size: 8px;
  padding: 2px 6px;
  border-radius: 8px;
}

.progress-stage.applying {
  background: rgba(144, 147, 153, 0.2);
  color: #909399;
}

.progress-stage.reviewing {
  background: rgba(64, 158, 255, 0.2);
  color: #409eff;
}

.progress-stage.approving {
  background: rgba(230, 162, 60, 0.2);
  color: #e6a23c;
}

.progress-stage.disbursed {
  background: rgba(103, 194, 58, 0.2);
  color: #67c23a;
}

.progress-time {
  font-size: 8px;
  color: #8a9bb5;
  margin-bottom: 6px;
}

.progress-flow {
  display: flex;
  align-items: center;
  gap: 2px;
}

.flow-dot {
  width: 6px;
  height: 6px;
  border-radius: 50%;
  background: #909399;
}

.flow-dot.active {
  background: #00ffff;
  box-shadow: 0 0 8px #00ffff;
}

.flow-line {
  flex: 1;
  height: 1px;
  background: rgba(64, 158, 255, 0.2);
}

/* ===== 右侧：趋势图表 ===== */
.trend-chart {
  height: 80px;
  width: 100%;
}

/* ===== 右侧：快速操作卡片 ===== */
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
  background: rgba(0, 30, 60, 0.4);
  border-radius: 4px;
  cursor: pointer;
  transition: all 0.2s;
}

.quick-action:hover {
  background: rgba(64, 158, 255, 0.15);
  transform: translateX(2px);
}

.quick-icon {
  font-size: 16px;
}

.quick-text {
  font-size: 11px;
  color: #e0f7ff;
}

/* ===== 弹窗样式 ===== */
.policy-dialog :deep(.el-dialog) {
  background: linear-gradient(135deg, rgba(26, 42, 74, 0.98) 0%, rgba(13, 31, 60, 0.99) 100%);
  border: 1px solid rgba(64, 158, 255, 0.2);
  border-radius: 8px;
}

.policy-dialog :deep(.el-dialog__header) {
  border-bottom: 1px solid rgba(64, 158, 255, 0.1);
  padding: 12px 16px;
}

.policy-dialog :deep(.el-dialog__title) {
  color: #fff;
  font-size: 14px;
  font-weight: 600;
}

.policy-dialog :deep(.el-dialog__body) {
  padding: 16px;
  color: #e0f7ff;
}

.policy-dialog :deep(.el-dialog__footer) {
  border-top: 1px solid rgba(64, 158, 255, 0.1);
  padding: 12px 16px;
}

.policy-detail {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.detail-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 12px;
  background: rgba(0, 30, 60, 0.4);
  border-radius: 6px;
}

.header-left {
  display: flex;
  align-items: center;
  gap: 8px;
  flex-wrap: wrap;
}

.header-right {
  display: flex;
  gap: 8px;
}

.info-grid {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 12px;
}

.info-item {
  display: flex;
  flex-direction: column;
  gap: 4px;
}

.info-label {
  font-size: 11px;
  color: #8a9bb5;
}

.info-value {
  font-size: 13px;
  color: #fff;
}

.info-value.highlight {
  color: #ffd700;
  font-weight: 600;
}

.description-section,
.conditions-section,
.materials-section {
  margin-top: 16px;
}

.description-section h4,
.conditions-section h4,
.materials-section h4 {
  color: #00ffff;
  font-size: 13px;
  font-weight: 600;
  margin-bottom: 8px;
}

.policy-description {
  background: rgba(0, 30, 60, 0.4);
  padding: 12px;
  border-radius: 6px;
  font-size: 12px;
  line-height: 1.5;
}

.conditions-list {
  background: rgba(0, 30, 60, 0.4);
  padding: 12px;
  border-radius: 6px;
}

.conditions-list ul {
  margin: 0;
  padding-left: 20px;
}

.conditions-list li {
  font-size: 12px;
  margin-bottom: 4px;
  color: #a0d0ff;
}

.materials-list {
  display: flex;
  flex-direction: column;
  gap: 6px;
}

.material-item {
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 8px;
  background: rgba(0, 30, 60, 0.4);
  border-radius: 4px;
}

.material-icon {
  font-size: 14px;
}

.material-name {
  font-size: 12px;
  color: #e0f7ff;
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
  color: #67c23a;
}

.result-icon.error {
  color: #f56c6c;
}

.result-title {
  font-size: 18px;
  font-weight: 600;
  color: #fff;
  margin-bottom: 8px;
}

.result-content {
  font-size: 14px;
  color: #a0d0ff;
  margin-bottom: 16px;
}

.result-details {
  width: 100%;
  text-align: left;
  margin-top: 16px;
  padding-top: 16px;
  border-top: 1px solid rgba(64, 158, 255, 0.1);
}

.result-details h4 {
  color: #00ffff;
  font-size: 14px;
  margin-bottom: 8px;
}

.result-details ul {
  margin: 0;
  padding-left: 20px;
}

.result-details li {
  font-size: 12px;
  color: #a0d0ff;
  margin-bottom: 4px;
}

.settings-content {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.setting-group {
  background: rgba(0, 30, 60, 0.4);
  padding: 12px;
  border-radius: 6px;
}

.setting-group h4 {
  color: #00ffff;
  font-size: 13px;
  font-weight: 600;
  margin-bottom: 12px;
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
  font-size: 12px;
  color: #e0f7ff;
}

/* ===== Element UI 覆盖样式 ===== */
:deep(.el-select) {
  --el-select-border-color-hover: rgba(64, 158, 255, 0.5);
}

:deep(.el-input__wrapper) {
  background: rgba(0, 0, 0, 0.3);
  border: 1px solid rgba(64, 158, 255, 0.2);
  box-shadow: none;
  padding: 0 6px;
  height: 28px;
}

:deep(.el-input__inner) {
  color: #fff;
  font-size: 11px;
  height: 28px;
}

:deep(.el-select .el-input__inner) {
  color: #fff;
}

:deep(.el-button--small) {
  font-size: 11px;
  padding: 5px 10px;
  height: 28px;
}

:deep(.el-button.is-circle) {
  padding: 5px;
  width: 28px;
}

:deep(.el-tag) {
  font-size: 10px;
  padding: 0 6px;
  height: 20px;
  line-height: 20px;
}

:deep(.el-tag--small) {
  font-size: 9px;
  padding: 0 4px;
  height: 18px;
  line-height: 18px;
}

:deep(.el-checkbox__label) {
  color: #8a9bb5;
  font-size: 11px;
}

:deep(.el-table) {
  --el-table-bg-color: transparent;
  --el-table-tr-bg-color: transparent;
  --el-table-header-bg-color: rgba(0, 20, 40, 0.6);
  --el-table-row-hover-bg-color: rgba(64, 158, 255, 0.1);
  --el-table-border-color: rgba(64, 158, 255, 0.1);
  --el-table-text-color: #e0f7ff;
  --el-table-header-text-color: #a0d0ff;
  font-size: 11px;
}

:deep(.el-table th),
:deep(.el-table tr) {
  background-color: transparent !important;
}

:deep(.el-table th) {
  font-weight: 600;
  color: #a0d0ff !important;
  padding: 8px 0 !important;
}

:deep(.el-table td) {
  padding: 6px 0 !important;
  border-bottom: 1px solid rgba(64, 158, 255, 0.05) !important;
}

:deep(.el-table__row:hover > td) {
  background-color: rgba(64, 158, 255, 0.1) !important;
}

:deep(.el-table__body-wrapper) {
  scrollbar-width: thin;
  scrollbar-color: rgba(64, 158, 255, 0.4) rgba(0, 0, 0, 0.2);
}

:deep(.el-pagination) {
  --el-pagination-text-color: #8a9bb5;
  --el-pagination-button-bg-color: transparent;
}

:deep(.el-pagination .btn-prev),
:deep(.el-pagination .btn-next),
:deep(.el-pagination .el-pager li) {
  background-color: transparent !important;
  color: #8a9bb5;
  border: none;
  min-width: 24px;
}

:deep(.el-pagination .el-pager li.is-active) {
  color: #00ffff;
  font-weight: 600;
}

/* ===== 滚动条样式 ===== */
::-webkit-scrollbar {
  width: 4px;
  height: 4px;
}

::-webkit-scrollbar-track {
  background: rgba(0, 0, 0, 0.2);
}

::-webkit-scrollbar-thumb {
  background: rgba(64, 158, 255, 0.4);
  border-radius: 4px;
}

::-webkit-scrollbar-thumb:hover {
  background: rgba(64, 158, 255, 0.6);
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
    min-height: 500px;
  }

  .policy-chart {
    height: 100px;
  }
}
</style>