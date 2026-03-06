<!-- src/views/industry-service/PolicyDocking.vue -->
<template>
  <div class="page-container policy-docking-page">
    <!-- 页面标题 -->
    <div class="page-header">
      <div class="header-content">
        <h1 class="page-title">惠农政策对接</h1>
        <p class="page-subtitle">构建政策服务闭环 - 智能匹配，精准推送，全程跟踪</p>
      </div>
      <div class="header-actions">
        <el-button type="danger" :icon="Connection" @click="createFromFarming">从养殖创建</el-button>
        <el-button type="primary" :icon="Plus" @click="addPolicy">新增政策</el-button>
        <el-button type="success" :icon="Download" @click="exportReport">导出报告</el-button>
        <el-button type="warning" :icon="Setting" @click="showSettingsDialog = true">政策设置</el-button>
        <el-button :icon="Refresh" @click="refreshData" :loading="loading">刷新</el-button>
      </div>
    </div>

    <!-- 政策统计概览 -->
    <div class="stats-grid">
      <div class="stat-item policy-stat" @click="drillDown('policy')">
        <div class="stat-icon">📜</div>
        <div class="stat-value">{{ policyCount }}</div>
        <div class="stat-label">政策总数</div>
        <div class="stat-trend positive">+{{ policyTrend }}</div>
        <div class="stat-drill">点击查看详情</div>
      </div>
      <div class="stat-item recent-stat" @click="drillDown('recent')">
        <div class="stat-icon">⚡</div>
        <div class="stat-value">{{ recentCount }}</div>
        <div class="stat-label">近期发布</div>
        <div class="stat-trend positive">+{{ recentTrend }}</div>
        <div class="stat-drill">点击查看新政策</div>
      </div>
      <div class="stat-item enterprise-stat" @click="drillDown('enterprise')">
        <div class="stat-icon">🏢</div>
        <div class="stat-value">{{ enterpriseCount }}</div>
        <div class="stat-label">申报企业数</div>
        <div class="stat-trend positive">+{{ enterpriseTrend }}</div>
        <div class="stat-drill">点击查看企业</div>
      </div>
      <div class="stat-item subsidy-stat" @click="drillDown('subsidy')">
        <div class="stat-icon">💰</div>
        <div class="stat-value">{{ totalSubsidy }}</div>
        <div class="stat-label">累计补贴</div>
        <div class="stat-trend positive">+{{ subsidyTrend }}</div>
        <div class="stat-drill">点击分析补贴</div>
      </div>
      <div class="stat-item rate-stat" @click="drillDown('rate')">
        <div class="stat-icon">✅</div>
        <div class="stat-value">{{ approvalRate }}%</div>
        <div class="stat-label">申报通过率</div>
        <div class="stat-trend positive">+{{ approvalTrend }}%</div>
        <div class="stat-drill">点击分析详情</div>
      </div>
    </div>

    <!-- 主要内容区域 -->
    <div class="main-content-grid">
      <div class="left-section">
        <!-- 政策类型分布 -->
        <div class="policy-card chart-card">
          <div class="card-header">
            <h3>📊 政策类型分布</h3>
            <div class="card-actions">
              <el-select v-model="chartPeriod" size="small" style="width: 100px;">
                <el-option label="本月" value="month" />
                <el-option label="本季度" value="quarter" />
              </el-select>
            </div>
          </div>
          <div class="card-body">
            <div ref="policyChartRef" class="policy-chart"></div>
            <div class="chart-legend">
              <div class="legend-item" v-for="item in policyTypeData" :key="item.name" @click="filterByPolicyType(item.name)">
                <span class="legend-color" :style="{ background: item.color }"></span>
                <span class="legend-name">{{ item.name }}</span>
                <span class="legend-value">{{ item.count }}项</span>
                <span class="legend-percent">{{ item.percent }}%</span>
              </div>
            </div>
          </div>
        </div>

        <!-- 惠农政策列表 -->
        <div class="policy-card policy-list-card">
          <div class="card-header">
            <h3>📋 惠农政策列表</h3>
            <div class="card-actions">
              <el-checkbox v-model="showRecommendedOnly" @change="filterPolicies">仅显示推荐</el-checkbox>
              <el-input v-model="searchQuery" placeholder="搜索政策..." size="small" style="width: 160px; margin-left: 10px;" clearable>
                <template #prefix>
                  <el-icon><Search /></el-icon>
                </template>
              </el-input>
              <el-select v-model="policyTypeFilter" placeholder="筛选类型" size="small" style="margin-left: 10px;" @change="filterPolicies">
                <el-option label="全部" value="" />
                <el-option label="补贴政策" value="subsidy" />
                <el-option label="奖励政策" value="reward" />
                <el-option label="税收优惠" value="tax" />
                <el-option label="技术支持" value="tech" />
                <el-option label="金融支持" value="finance" />
              </el-select>
            </div>
          </div>
          <div class="card-body">
            <div class="batch-actions" v-if="selectedPolicies.length > 0">
              <span class="selected-count">已选择 {{ selectedPolicies.length }} 项政策</span>
              <el-button size="small" type="primary" :icon="Star" @click="batchFollow">
                批量关注
              </el-button>
              <el-button size="small" type="success" :icon="Download" @click="batchExport" :disabled="selectedPolicies.length === 0">
                批量导出
              </el-button>
              <el-button size="small" type="warning" :icon="Bell" @click="batchRemind" :disabled="selectedPolicies.length === 0">
                批量提醒
              </el-button>
            </div>

            <el-table :data="filteredPolicies" class="policy-table" @selection-change="handleSelectionChange" stripe>
              <el-table-column type="selection" width="45" />
              <el-table-column prop="id" label="政策编号" width="90">
                <template #default="scope">
                  <span class="policy-code">{{ scope.row.id }}</span>
                </template>
              </el-table-column>
              <el-table-column prop="title" label="政策标题" min-width="200">
                <template #default="scope">
                  <div class="policy-title">
                    <span class="title-text">{{ scope.row.title }}</span>
                    <el-tag v-if="scope.row.recommended" type="danger" size="small" effect="dark" style="margin-left: 8px;">
                      推荐
                    </el-tag>
                  </div>
                  <div class="policy-dept">{{ scope.row.department }}</div>
                </template>
              </el-table-column>
              <el-table-column prop="type" label="政策类型" width="100">
                <template #default="scope">
                  <el-tag :type="getPolicyTypeTag(scope.row.type)" size="small">
                    {{ getPolicyTypeText(scope.row.type) }}
                  </el-tag>
                </template>
              </el-table-column>
              <el-table-column prop="fundAmount" label="资金额度" width="100">
                <template #default="scope">
                  <div class="fund-display">{{ scope.row.fundAmount }}</div>
                </template>
              </el-table-column>
              <el-table-column prop="deadline" label="截止日期" width="110">
                <template #default="scope">
                  <div class="deadline-display" :class="getDeadlineClass(scope.row.deadline)">
                    {{ scope.row.deadline }}
                  </div>
                </template>
              </el-table-column>
              <el-table-column prop="applyCount" label="申报数" width="80">
                <template #default="scope">
                  <div class="apply-count">{{ scope.row.applyCount }}家</div>
                </template>
              </el-table-column>
              <el-table-column prop="status" label="状态" width="80">
                <template #default="scope">
                  <el-tag :type="getStatusTag(scope.row.status)" size="small">
                    {{ getStatusText(scope.row.status) }}
                  </el-tag>
                </template>
              </el-table-column>
              <el-table-column label="操作" width="160" fixed="right">
                <template #default="scope">
                  <div class="action-buttons">
                    <el-button size="small" @click="handleViewDetail(scope.row)">详情</el-button>
                    <el-button size="small" type="primary" @click="handleApply(scope.row)" v-if="scope.row.status === 'active'">申报</el-button>
                  </div>
                </template>
              </el-table-column>
            </el-table>

            <!-- 分页 -->
            <div class="pagination">
              <el-pagination
                v-model:current-page="currentPage"
                v-model:page-size="pageSize"
                :page-sizes="[10, 20, 50, 100]"
                layout="total, sizes, prev, pager, next, jumper"
                :total="filteredPolicies.length"
                @size-change="handleSizeChange"
                @current-change="handleCurrentChange"
              />
            </div>
          </div>
        </div>

        <!-- 我的申报进度 -->
        <div class="policy-card progress-card">
          <div class="card-header">
            <h3>📈 我的申报进度</h3>
            <div class="card-actions">
              <el-select v-model="progressFilter" size="small" style="width: 100px;">
                <el-option label="全部" value="all" />
                <el-option label="申报中" value="applying" />
                <el-option label="审核中" value="reviewing" />
                <el-option label="已通过" value="approved" />
              </el-select>
            </div>
          </div>
          <div class="card-body">
            <div class="progress-timeline">
              <div class="timeline-item" v-for="app in applicationProgress" :key="app.id">
                <div class="timeline-line">
                  <div class="timeline-node" :class="app.currentStage"></div>
                </div>
                <div class="timeline-content">
                  <div class="app-header">
                    <div class="app-title">{{ app.policyTitle }}</div>
                    <el-tag :type="getStageTag(app.currentStage)" size="small">{{ getStageText(app.currentStage) }}</el-tag>
                  </div>
                  <div class="app-flow">
                    <div class="flow-step" :class="{ active: app.stages.apply.completed }">
                      <div class="step-icon">📝</div>
                      <div class="step-info">
                        <div class="step-name">申报提交</div>
                        <div class="step-time">{{ app.stages.apply.time }}</div>
                        <div class="step-person">申报金额: {{ app.stages.apply.amount }}</div>
                      </div>
                    </div>
                    <div class="flow-arrow">→</div>
                    <div class="flow-step" :class="{ active: app.stages.review.completed }">
                      <div class="step-icon">🔍</div>
                      <div class="step-info">
                        <div class="step-name">审核</div>
                        <div class="step-time">{{ app.stages.review.time || '进行中' }}</div>
                        <div class="step-person" v-if="app.stages.review.person">审核人: {{ app.stages.review.person }}</div>
                      </div>
                    </div>
                    <div class="flow-arrow">→</div>
                    <div class="flow-step" :class="{ active: app.stages.approve.completed }">
                      <div class="step-icon">✅</div>
                      <div class="step-info">
                        <div class="step-name">审批</div>
                        <div class="step-time">{{ app.stages.approve.time || '待审批' }}</div>
                        <div class="step-person" v-if="app.stages.approve.amount">批准金额: {{ app.stages.approve.amount }}</div>
                      </div>
                    </div>
                    <div class="flow-arrow">→</div>
                    <div class="flow-step" :class="{ active: app.stages.disburse.completed }">
                      <div class="step-icon">💰</div>
                      <div class="step-info">
                        <div class="step-name">发放</div>
                        <div class="step-time">{{ app.stages.disburse.time || '待发放' }}</div>
                        <div class="step-person" v-if="app.stages.disburse.progress">进度: {{ app.stages.disburse.progress }}</div>
                      </div>
                    </div>
                  </div>
                  <div class="app-actions">
                    <el-button size="small" @click="viewApplicationDetail(app)">查看详情</el-button>
                    <el-button size="small" type="primary" @click="trackApplication(app)">跟踪进度</el-button>
                    <el-button size="small" type="warning" @click="continueApply(app)" v-if="app.currentStage === 'applying'">续报</el-button>
                  </div>
                </div>
              </div>
            </div>
          </div>
        </div>
      </div>

      <div class="right-section">
        <!-- 智能政策推荐 -->
        <div class="policy-card recommend-card">
          <div class="card-header">
            <h3>🎯 智能政策推荐</h3>
            <div class="card-actions">
              <el-button size="small" @click="refreshRecommendations">刷新</el-button>
            </div>
          </div>
          <div class="card-body">
            <div class="recommend-list">
              <div class="recommend-item" v-for="policy in recommendedPolicies" :key="policy.id" @click="viewPolicyDetail(policy)">
                <div class="recommend-header">
                  <div class="recommend-title">{{ policy.title }}</div>
                  <el-tag :type="getMatchTag(policy.matchLevel)" size="small">匹配度{{ policy.matchLevel }}%</el-tag>
                </div>
                <div class="recommend-reason">{{ policy.reason }}</div>
                <div class="recommend-conditions">
                  <div class="condition-item" v-for="item in policy.conditions" :key="item">
                    <span class="condition-icon">✓</span>
                    <span class="condition-text">{{ item }}</span>
                  </div>
                </div>
                <div class="recommend-info">
                  <div class="info-item">
                    <span class="info-label">资金额度</span>
                    <span class="info-value">{{ policy.fundAmount }}</span>
                  </div>
                  <div class="info-item">
                    <span class="info-label">截止日期</span>
                    <span class="info-value deadline">{{ policy.deadline }}</span>
                  </div>
                </div>
                <div class="recommend-actions">
                  <el-button size="small" type="primary" @click.stop="quickApply(policy)">一键申报</el-button>
                </div>
              </div>
            </div>
          </div>
        </div>

        <!-- 政策申报趋势 -->
        <div class="policy-card trend-card">
          <div class="card-header">
            <h3>📈 政策申报趋势</h3>
            <div class="card-actions">
              <el-select v-model="trendPeriod" size="small" style="width: 100px;">
                <el-option label="近6月" value="6m" />
                <el-option label="近1年" value="1y" />
              </el-select>
            </div>
          </div>
          <div class="card-body">
            <div ref="trendChartRef" class="trend-chart"></div>
            <div class="trend-stats">
              <div class="trend-stat">
                <div class="stat-label">本月申报</div>
                <div class="stat-value">{{ monthlyApply }}</div>
              </div>
              <div class="trend-stat">
                <div class="stat-label">本月补贴</div>
                <div class="stat-value highlight">{{ monthlySubsidy }}</div>
              </div>
            </div>
          </div>
        </div>

        <!-- 热点政策 -->
        <div class="policy-card hot-card">
          <div class="card-header">
            <h3>🔥 热点政策</h3>
            <div class="card-actions">
              <el-button size="small" type="primary" @click="viewAllHot">查看全部</el-button>
            </div>
          </div>
          <div class="card-body">
            <div class="hot-list">
              <div class="hot-item" v-for="policy in hotPolicies" :key="policy.id" @click="viewPolicyDetail(policy)">
                <div class="hot-badge">HOT</div>
                <div class="hot-content">
                  <div class="hot-title">{{ policy.title }}</div>
                  <div class="hot-meta">
                    <span class="meta-item">📅 {{ policy.deadline }}</span>
                    <span class="meta-item">💰 {{ policy.fundAmount }}</span>
                  </div>
                  <div class="hot-footer">
                    <span class="apply-count">{{ policy.applyCount }}家已申报</span>
                    <el-button size="small" type="primary" @click.stop="quickApply(policy)">申报</el-button>
                  </div>
                </div>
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
import { ref, reactive, computed, onMounted, nextTick } from 'vue'
import { Plus, Refresh, Download, Search, Close, Star, Bell, Setting, Connection } from '@element-plus/icons-vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import * as echarts from 'echarts'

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
      apply: { completed: true, time: '2024-02-15 09:30', amount: '150万元' },
      review: { completed: false, time: '', person: '' },
      approve: { completed: false, time: '', amount: '' },
      disburse: { completed: false, time: '', progress: '' }
    }
  },
  {
    id: 'AP002',
    policyTitle: '绿色养殖税收优惠',
    currentStage: 'approving',
    stages: {
      apply: { completed: true, time: '2024-02-10 14:20', amount: '80万元' },
      review: { completed: true, time: '2024-02-18 10:00', person: '王科长' },
      approve: { completed: false, time: '', amount: '' },
      disburse: { completed: false, time: '', progress: '' }
    }
  },
  {
    id: 'AP003',
    policyTitle: '渔业资源保护奖励',
    currentStage: 'disbursed',
    stages: {
      apply: { completed: true, time: '2024-01-20 11:00', amount: '50万元' },
      review: { completed: true, time: '2024-01-25 15:30', person: '李主任' },
      approve: { completed: true, time: '2024-02-01 09:00', amount: '45万元' },
      disburse: { completed: true, time: '2024-02-10 14:00', progress: '已到账' }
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
  }).catch(() => {
  })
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

const batchRemind = () => {
  if (selectedPolicies.value.length === 0) {
    ElMessage.warning('请选择要提醒的政策')
    return
  }
  
  batchResult.success = true
  batchResult.title = '批量提醒成功'
  batchResult.content = `成功设置 ${selectedPolicies.value.length} 项政策的截止提醒`
  batchResult.details = selectedPolicies.value.map(policy => `🔔 ${policy.title}`)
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
  switch (type) {
    case 'policy':
      ElMessage.info('查看政策详情')
      break
    case 'recent':
      ElMessage.info('查看近期发布政策')
      break
    case 'enterprise':
      ElMessage.info('查看申报企业详情')
      break
    case 'subsidy':
      ElMessage.info('分析补贴详情')
      break
    case 'rate':
      ElMessage.info('分析通过率详情')
      break
  }
}

const viewApplicationDetail = (app) => {
  ElMessage.info(`查看申报详情: ${app.policyTitle}`)
}

const trackApplication = (app) => {
  ElMessage.success(`跟踪申报进度: ${app.policyTitle}`)
}

const continueApply = (app) => {
  ElMessage.info(`续报: ${app.policyTitle}`)
}

const refreshRecommendations = () => {
  ElMessage.success('政策推荐已刷新')
}

const viewPolicyDetail = (policy) => {
  ElMessage.info(`查看政策详情: ${policy.title}`)
}

const quickApply = (policy) => {
  ElMessageBox.confirm(`确定要申报 "${policy.title}" 吗？`, '快速申报', {
    confirmButtonText: '确定申报',
    cancelButtonText: '取消',
    type: 'primary'
  }).then(() => {
    ElMessage.success(`成功申报：${policy.title}`)
  }).catch(() => {
  })
}

const viewAllHot = () => {
  ElMessage.info('查看全部热点政策')
}

const saveSettings = () => {
  showSettingsDialog.value = false
  ElMessage.success('政策对接设置已保存')
}

const handleSizeChange = (size) => {
  pageSize.value = size
  currentPage.value = 1
}

const handleCurrentChange = (current) => {
  currentPage.value = current
}

const policyChartRef = ref(null)
const trendChartRef = ref(null)
let policyChart = null
let trendChart = null

const initPolicyChart = () => {
  if (policyChartRef.value) {
    policyChart = echarts.init(policyChartRef.value)
    
    const option = {
      tooltip: {
        trigger: 'item',
        formatter: '{b}: {c}项 ({d}%)'
      },
      legend: {
        orient: 'vertical',
        right: 10,
        top: 'center',
        textStyle: {
          color: '#303133'
        }
      },
      series: [
        {
          name: '政策类型',
          type: 'pie',
          radius: ['40%', '70%'],
          avoidLabelOverlap: false,
          itemStyle: {
            borderRadius: 10,
            borderColor: '#fff',
            borderWidth: 2
          },
          label: {
            show: false,
            position: 'center'
          },
          emphasis: {
            label: {
              show: true,
              fontSize: 20,
              fontWeight: 'bold'
            }
          },
          labelLine: {
            show: false
          },
          data: policyTypeData.value
        }
      ]
    }
    
    policyChart.setOption(option)
  }
}

const initTrendChart = () => {
  if (trendChartRef.value) {
    trendChart = echarts.init(trendChartRef.value)
    
    const option = {
      tooltip: {
        trigger: 'axis'
      },
      legend: {
        data: ['申报企业数', '累计补贴(万元)'],
        textStyle: {
          color: '#a0e0d0'
        }
      },
      grid: {
        left: '3%',
        right: '4%',
        bottom: '3%',
        containLabel: true
      },
      xAxis: {
        type: 'category',
        boundaryGap: false,
        data: ['10月', '11月', '12月', '1月', '2月', '3月'],
        axisLine: {
          lineStyle: {
            color: '#60b0a0'
          }
        },
        axisLabel: {
          color: '#a0e0d0'
        }
      },
      yAxis: [
        {
          type: 'value',
          name: '企业数',
          axisLine: {
            lineStyle: {
              color: '#60b0a0'
            }
          },
          axisLabel: {
            color: '#a0e0d0'
          },
          splitLine: {
            lineStyle: {
              color: 'rgba(0, 200, 150, 0.1)'
            }
          }
        },
        {
          type: 'value',
          name: '补贴额',
          axisLine: {
            lineStyle: {
              color: '#60b0a0'
            }
          },
          axisLabel: {
            color: '#a0e0d0'
          },
          splitLine: {
            show: false
          }
        }
      ],
      series: [
        {
          name: '申报企业数',
          type: 'line',
          smooth: true,
          data: [120, 132, 101, 134, 90, 156],
          itemStyle: {
            color: '#409EFF'
          },
          areaStyle: {
            color: 'rgba(64, 158, 255, 0.2)'
          }
        },
        {
          name: '累计补贴(万元)',
          type: 'line',
          smooth: true,
          yAxisIndex: 1,
          data: [2200, 2800, 2400, 3100, 2600, 3200],
          itemStyle: {
            color: '#67C23A'
          },
          areaStyle: {
            color: 'rgba(103, 194, 58, 0.2)'
          }
        }
      ]
    }
    
    trendChart.setOption(option)
  }
}

onMounted(() => {
  nextTick(() => {
    initPolicyChart()
    initTrendChart()
  })
  
  window.addEventListener('resize', () => {
    if (policyChart) {
      policyChart.resize()
    }
    if (trendChart) {
      trendChart.resize()
    }
  })
})
</script>

<style scoped>
@import '@/styles/page-styles.scss';

.policy-docking-page {
  background: transparent;
}

.stats-grid {
  display: grid;
  grid-template-columns: repeat(5, 1fr);
  gap: 16px;
  margin-bottom: 20px;
}

.stat-item {
  background: linear-gradient(135deg, rgba(0, 60, 40, 0.6), rgba(0, 80, 60, 0.4));
  border: 1px solid rgba(0, 200, 150, 0.2);
  border-radius: 12px;
  padding: 20px;
  cursor: pointer;
  transition: all 0.3s;
  position: relative;
  overflow: hidden;
}

.stat-item:hover {
  border-color: rgba(0, 255, 200, 0.5);
  transform: translateY(-3px);
  box-shadow: 0 8px 25px rgba(0, 200, 150, 0.2);
}

.stat-icon {
  font-size: 32px;
  margin-bottom: 8px;
}

.stat-value {
  font-size: 28px;
  font-weight: 600;
  color: #e0fff0;
  margin-bottom: 4px;
}

.stat-label {
  color: #a0e0d0;
  font-size: 14px;
  margin-bottom: 4px;
}

.stat-trend {
  font-size: 12px;
  font-weight: 500;
}

.stat-trend.positive {
  color: #00dd88;
}

.stat-trend.negative {
  color: #ff6666;
}

.stat-drill {
  color: #60b0a0;
  font-size: 12px;
  margin-top: 8px;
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

.policy-card {
  background: rgba(0, 30, 30, 0.8);
  border: 1px solid rgba(0, 200, 150, 0.1);
  border-radius: 12px;
  overflow: hidden;
  transition: all 0.3s;
}

.policy-card:hover {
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
  min-height: 300px;
}

.policy-chart {
  height: 200px;
  margin-bottom: 20px;
}

.chart-legend {
  display: flex;
  flex-wrap: wrap;
  gap: 12px;
  margin-top: 16px;
}

.legend-item {
  display: flex;
  align-items: center;
  gap: 6px;
  padding: 4px 8px;
  background: rgba(0, 40, 40, 0.4);
  border-radius: 6px;
  cursor: pointer;
  transition: all 0.3s;
}

.legend-item:hover {
  background: rgba(0, 60, 60, 0.6);
}

.legend-color {
  width: 12px;
  height: 12px;
  border-radius: 3px;
}

.legend-name {
  color: #e0fff0;
  font-size: 12px;
}

.legend-value {
  color: #a0e0d0;
  font-size: 12px;
  font-weight: 500;
}

.legend-percent {
  color: #60b0a0;
  font-size: 11px;
}

.policy-list-card {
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

.policy-table {
  background: transparent;
}

.policy-code {
  font-size: 12px;
  color: #60b0a0;
  font-weight: 500;
}

.policy-title {
  display: flex;
  align-items: center;
  gap: 8px;
}

.title-text {
  font-weight: 500;
  color: #e0fff0;
}

.policy-dept {
  font-size: 11px;
  color: #60b0a0;
  margin-top: 2px;
}

.fund-display {
  color: #ffaa00;
  font-size: 13px;
  font-weight: 500;
}

.deadline-display {
  font-size: 12px;
}

.deadline-display.danger {
  color: #F56C6C;
  font-weight: 500;
}

.deadline-display.warning {
  color: #E6A23C;
}

.deadline-display.normal {
  color: #a0e0d0;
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

.timeline-node.applying {
  background: #909399;
  border-color: #909399;
}

.timeline-node.reviewing {
  background: #409EFF;
  border-color: #409EFF;
  animation: pulse 2s infinite;
}

.timeline-node.approving {
  background: #E6A23C;
  border-color: #E6A23C;
}

.timeline-node.disbursed {
  background: #67C23A;
  border-color: #67C23A;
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

.recommend-list {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.recommend-item {
  padding: 16px;
  background: rgba(0, 40, 40, 0.3);
  border-radius: 8px;
  cursor: pointer;
  transition: all 0.3s;
  border-left: 4px solid #67C23A;
}

.recommend-item:hover {
  background: rgba(0, 60, 60, 0.5);
  transform: translateX(4px);
}

.recommend-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 8px;
}

.recommend-title {
  font-weight: 600;
  color: #e0fff0;
  font-size: 14px;
}

.recommend-reason {
  font-size: 12px;
  color: #60b0a0;
  margin-bottom: 8px;
}

.recommend-conditions {
  display: flex;
  flex-wrap: wrap;
  gap: 6px;
  margin-bottom: 12px;
}

.condition-item {
  display: flex;
  align-items: center;
  gap: 4px;
  padding: 2px 8px;
  background: rgba(0, 80, 60, 0.3);
  border-radius: 4px;
  font-size: 11px;
  color: #a0e0d0;
}

.condition-icon {
  color: #00dd88;
}

.recommend-info {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 8px;
  margin-bottom: 12px;
}

.recommend-info .info-item {
  display: flex;
  flex-direction: column;
  gap: 2px;
}

.recommend-info .info-label {
  font-size: 11px;
  color: #60b0a0;
}

.recommend-info .info-value {
  font-size: 13px;
  color: #e0fff0;
  font-weight: 500;
}

.recommend-info .info-value.deadline {
  color: #E6A23C;
}

.recommend-actions {
  display: flex;
  justify-content: flex-end;
}

.trend-card {
  min-height: 280px;
}

.trend-chart {
  height: 180px;
  margin-bottom: 16px;
}

.trend-stats {
  display: flex;
  justify-content: space-around;
  padding: 12px;
  background: rgba(0, 40, 40, 0.3);
  border-radius: 8px;
}

.trend-stat {
  text-align: center;
}

.trend-stat .stat-label {
  font-size: 12px;
  color: #60b0a0;
  margin-bottom: 4px;
}

.trend-stat .stat-value {
  font-size: 20px;
  font-weight: 600;
  color: #e0fff0;
}

.trend-stat .stat-value.highlight {
  color: #ffaa00;
}

.hot-list {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.hot-item {
  padding: 12px;
  background: rgba(0, 40, 40, 0.3);
  border-radius: 8px;
  cursor: pointer;
  transition: all 0.3s;
  position: relative;
}

.hot-item:hover {
  background: rgba(0, 60, 60, 0.5);
}

.hot-badge {
  position: absolute;
  top: 8px;
  right: 8px;
  background: linear-gradient(135deg, #ff4d4f, #ff7875);
  color: white;
  font-size: 10px;
  font-weight: 600;
  padding: 2px 6px;
  border-radius: 4px;
}

.hot-title {
  color: #e0fff0;
  font-size: 13px;
  font-weight: 500;
  margin-bottom: 8px;
  padding-right: 40px;
}

.hot-meta {
  display: flex;
  gap: 12px;
  margin-bottom: 8px;
}

.meta-item {
  font-size: 11px;
  color: #a0e0d0;
}

.hot-footer {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.hot-footer .apply-count {
  font-size: 11px;
  color: #60b0a0;
}

.policy-detail {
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

.info-value.highlight {
  color: #ffaa00;
  font-weight: 500;
}

.info-value.danger {
  color: #F56C6C;
}

.info-value.warning {
  color: #E6A23C;
}

.description-section,
.conditions-section,
.materials-section {
  margin-top: 20px;
}

.description-section h4,
.conditions-section h4,
.materials-section h4 {
  color: #a0e0d0;
  margin: 0 0 12px 0;
  font-size: 14px;
  font-weight: 600;
}

.policy-description {
  background: rgba(0, 40, 40, 0.3);
  padding: 16px;
  border-radius: 8px;
  color: #e0fff0;
  line-height: 1.5;
}

.conditions-list {
  background: rgba(0, 40, 40, 0.3);
  padding: 16px;
  border-radius: 8px;
}

.conditions-list ul {
  margin: 0;
  padding-left: 20px;
}

.conditions-list li {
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
  
  .recommend-info {
    grid-template-columns: 1fr;
  }
}

.policy-dialog {
  background: rgba(0, 30, 30, 0.95) !important;
  border: 1px solid rgba(0, 200, 150, 0.3) !important;
  border-radius: 12px !important;
}

.policy-dialog :deep(.el-dialog__header) {
  background: linear-gradient(90deg, rgba(0, 100, 80, 0.3), transparent);
  border-bottom: 1px solid rgba(0, 200, 150, 0.1);
  padding: 16px 20px;
}

.policy-dialog :deep(.el-dialog__title) {
  color: #e0fff0;
  font-size: 16px;
  font-weight: 600;
}

.policy-dialog :deep(.el-dialog__body) {
  background: rgba(0, 20, 20, 0.8);
  color: #e0fff0;
  padding: 20px;
}

.policy-dialog :deep(.el-dialog__footer) {
  background: rgba(0, 30, 30, 0.8);
  border-top: 1px solid rgba(0, 200, 150, 0.1);
  padding: 16px 20px;
}

/* 惠农政策列表表格 - 深色主题适配 */
.policy-table {
  background: transparent;
  border-radius: 8px;
  overflow: hidden;
}

/* 表格头部样式 */
.policy-table :deep(.el-table__header-wrapper) {
  background: rgba(0, 50, 50, 0.5);
}

.policy-table :deep(.el-table__header) {
  background: transparent;
}

.policy-table :deep(.el-table__header-wrapper th) {
  background: rgba(0, 80, 70, 0.4) !important;
  color: #00ffcc !important;
  font-weight: 600;
  border-bottom: 1px solid rgba(0, 200, 150, 0.2) !important;
  padding: 12px 8px;
  font-size: 13px;
}

/* 表格行样式 */
.policy-table :deep(.el-table__body-wrapper) {
  background: rgba(0, 30, 30, 0.3);
}

.policy-table :deep(.el-table__row) {
  background: transparent !important;
  transition: all 0.3s ease;
}

.policy-table :deep(.el-table__row:nth-child(even)) {
  background: rgba(0, 50, 50, 0.15) !important;
}

.policy-table :deep(.el-table__row:hover) {
  background: rgba(0, 120, 100, 0.25) !important;
}

.policy-table :deep(.el-table__row:hover > td) {
  background: transparent !important;
}

/* 单元格样式 */
.policy-table :deep(td) {
  background: transparent !important;
  border-bottom: 1px solid rgba(0, 200, 150, 0.08) !important;
  color: #e0fff0 !important;
  padding: 12px 8px;
}

/* 选择框样式 */
.policy-table :deep(.el-checkbox__inner) {
  background: rgba(0, 60, 60, 0.5);
  border-color: rgba(0, 200, 150, 0.4);
}

.policy-table :deep(.el-checkbox__input.is-checked .el-checkbox__inner) {
  background: #00cc88;
  border-color: #00cc88;
}

/* 标签样式适配 */
.policy-table :deep(.el-tag) {
  border: none;
  font-weight: 500;
}

.policy-table :deep(.el-tag--success) {
  background: rgba(0, 200, 100, 0.2);
  color: #00ff88;
}

.policy-table :deep(.el-tag--warning) {
  background: rgba(255, 170, 0, 0.2);
  color: #ffcc00;
}

.policy-table :deep(.el-tag--danger) {
  background: rgba(255, 80, 80, 0.2);
  color: #ff6666;
}

.policy-table :deep(.el-tag--info) {
  background: rgba(100, 150, 150, 0.2);
  color: #80cccc;
}

/* 按钮样式适配 */
.policy-table :deep(.el-button) {
  background: rgba(0, 100, 80, 0.3);
  border: 1px solid rgba(0, 200, 150, 0.3);
  color: #a0e0d0;
  transition: all 0.3s ease;
}

.policy-table :deep(.el-button:hover) {
  background: rgba(0, 150, 120, 0.4);
  border-color: rgba(0, 255, 200, 0.5);
  color: #e0fff0;
}

.policy-table :deep(.el-button--primary) {
  background: rgba(0, 150, 100, 0.3);
  border-color: rgba(0, 200, 150, 0.4);
  color: #00ffaa;
}

.policy-table :deep(.el-button--primary:hover) {
  background: rgba(0, 200, 150, 0.4);
  border-color: #00ffaa;
}

/* 空状态样式 */
.policy-table :deep(.el-table__empty-block) {
  background: rgba(0, 30, 30, 0.3);
}

.policy-table :deep(.el-table__empty-text) {
  color: #60b0a0;
}

/* 固定列样式 */
.policy-table :deep(.el-table__fixed-right) {
  background: transparent;
}

.policy-table :deep(.el-table__fixed-right::before) {
  background: transparent;
}

/* 滚动条样式 */
.policy-table :deep(.el-table__body-wrapper::-webkit-scrollbar) {
  width: 8px;
  height: 8px;
}

.policy-table :deep(.el-table__body-wrapper::-webkit-scrollbar-track) {
  background: rgba(0, 40, 40, 0.3);
  border-radius: 4px;
}

.policy-table :deep(.el-table__body-wrapper::-webkit-scrollbar-thumb) {
  background: rgba(0, 150, 120, 0.4);
  border-radius: 4px;
}

.policy-table :deep(.el-table__body-wrapper::-webkit-scrollbar-thumb:hover) {
  background: rgba(0, 200, 150, 0.5);
}

/* 分页器样式适配 */
.pagination :deep(.el-pagination) {
  color: #a0e0d0;
}

.pagination :deep(.el-pagination__total) {
  color: #80b0a0;
}

.pagination :deep(.el-pagination__sizes .el-input__wrapper) {
  background: rgba(0, 50, 50, 0.5);
  border: 1px solid rgba(0, 200, 150, 0.2);
  box-shadow: none;
}

.pagination :deep(.el-pagination__sizes .el-input__inner) {
  color: #e0fff0;
}

.pagination :deep(.el-pagination__jump) {
  color: #80b0a0;
}

.pagination :deep(.el-pagination__jump .el-input__wrapper) {
  background: rgba(0, 50, 50, 0.5);
  border: 1px solid rgba(0, 200, 150, 0.2);
  box-shadow: none;
}

.pagination :deep(.el-pagination__jump .el-input__inner) {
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
</style>