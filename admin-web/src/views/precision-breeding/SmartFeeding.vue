<template>
  <div class="page-container smart-feeding-page">
    <div class="page-header">
      <div class="header-content">
        <h1 class="page-title">智能投喂管理中心</h1>
        <p class="page-subtitle">AI精准投喂 · 全流程闭环 · 数据驱动决策</p>
      </div>
      <div class="header-actions">
        <el-button type="primary" :icon="Plus" @click="addFeedingPlan">新增计划</el-button>
        <el-button type="success" :icon="Download" @click="exportRecords">导出记录</el-button>
        <el-button type="warning" :icon="Setting" @click="showSettings = true">投喂设置</el-button>
        <el-button type="info" :icon="Refresh" @click="refreshData" :loading="loading">刷新</el-button>
      </div>
    </div>

    <div class="stats-grid">
      <div class="stat-item ai-stat">
        <div class="stat-icon">🤖</div>
        <div class="stat-value">{{ aiAccuracy }}%</div>
        <div class="stat-label">AI预测准确率</div>
        <div class="stat-trend positive">+{{ aiAccuracyChange }}%</div>
      </div>
      <div class="stat-item feed-stat">
        <div class="stat-icon">🍽️</div>
        <div class="stat-value">{{ todayAmount }} kg</div>
        <div class="stat-label">今日投喂量</div>
        <div class="stat-trend positive">+{{ amountChange }}%</div>
      </div>
      <div class="stat-item cost-stat">
        <div class="stat-icon">💰</div>
        <div class="stat-value">¥{{ todayCost }}</div>
        <div class="stat-label">今日成本</div>
        <div class="stat-trend negative">-{{ costChange }}%</div>
      </div>
      <div class="stat-item efficiency-stat">
        <div class="stat-icon">📈</div>
        <div class="stat-value">{{ conversionRate }}</div>
        <div class="stat-label">饲料转化率</div>
        <div class="stat-trend positive">+{{ rateChange }}</div>
      </div>
      <div class="stat-item plan-stat">
        <div class="stat-icon">📋</div>
        <div class="stat-value">{{ activePlans }}</div>
        <div class="stat-label">执行中计划</div>
        <div class="stat-trend">{{ completedPlans }}已完成</div>
      </div>
      <div class="stat-item alert-stat" :class="{ warning: stockAlerts > 0 }">
        <div class="stat-icon">⚠️</div>
        <div class="stat-value">{{ stockAlerts }}</div>
        <div class="stat-label">库存预警</div>
        <div class="stat-trend negative" v-if="stockAlerts > 0">需补货</div>
      </div>
    </div>

    <div class="main-content-grid">
      <div class="left-section">
        <div class="tech-card ai-suggestion-card">
          <div class="card-header">
            <h3>🤖 AI精准投喂建议</h3>
            <div class="card-actions">
              <el-tag type="success" size="small">AI已启用</el-tag>
              <el-button size="small" :icon="Refresh" @click="refreshAISuggestion">刷新建议</el-button>
            </div>
          </div>
          <div class="card-body">
            <div class="ai-input-data">
              <div class="input-title">📊 实时环境数据输入</div>
              <div class="input-grid">
                <div class="input-item">
                  <span class="input-label">水温</span>
                  <span class="input-value">{{ envData.temperature }}°C</span>
                  <span class="input-status" :class="envData.tempStatus">{{ envData.tempStatus === 'optimal' ? '适宜' : '偏高' }}</span>
                </div>
                <div class="input-item">
                  <span class="input-label">溶解氧</span>
                  <span class="input-value">{{ envData.oxygen }} mg/L</span>
                  <span class="input-status optimal">良好</span>
                </div>
                <div class="input-item">
                  <span class="input-label">pH值</span>
                  <span class="input-value">{{ envData.ph }}</span>
                  <span class="input-status optimal">正常</span>
                </div>
                <div class="input-item">
                  <span class="input-label">鱼群密度</span>
                  <span class="input-value">{{ envData.density }} 尾/m³</span>
                  <span class="input-status" :class="envData.densityStatus">{{ envData.densityStatus === 'optimal' ? '适中' : '偏高' }}</span>
                </div>
              </div>
            </div>

            <div class="ai-recommendations">
              <div class="rec-title">💡 智能投喂建议</div>
              <div class="rec-list">
                <div v-for="(rec, index) in aiRecommendations" :key="index" class="rec-item">
                  <div class="rec-header">
                    <span class="rec-time">{{ rec.timeSlot }}</span>
                    <span class="rec-confidence">置信度 {{ rec.confidence }}%</span>
                  </div>
                  <div class="rec-details">
                    <div class="rec-detail">
                      <span class="detail-label">建议投喂量:</span>
                      <span class="detail-value highlight">{{ rec.amount }} kg</span>
                      <span class="detail-change" :class="rec.amountChange > 0 ? 'up' : 'down'">
                        {{ rec.amountChange > 0 ? '↑' : '↓' }}{{ Math.abs(rec.amountChange) }}%
                      </span>
                    </div>
                    <div class="rec-detail">
                      <span class="detail-label">推荐饲料:</span>
                      <span class="detail-value">{{ rec.feedType }}</span>
                    </div>
                    <div class="rec-detail">
                      <span class="detail-label">投喂区域:</span>
                      <span class="detail-value">{{ rec.area }}</span>
                    </div>
                  </div>
                  <div class="rec-reason">
                    <el-icon><InfoFilled /></el-icon>
                    <span>{{ rec.reason }}</span>
                  </div>
                  <div class="rec-actions">
                    <el-button type="primary" size="small" @click="applyRecommendation(rec)">一键应用</el-button>
                    <el-button size="small" @click="modifyRecommendation(rec)">调整参数</el-button>
                  </div>
                </div>
              </div>
            </div>

            <div class="ai-effect-card">
              <div class="effect-title">📈 AI优化效果评估</div>
              <div class="effect-grid">
                <div class="effect-item">
                  <div class="effect-label">饲料成本降低</div>
                  <div class="effect-value success">-{{ aiEffect.costReduction }}%</div>
                  <div class="effect-compare">较上月</div>
                </div>
                <div class="effect-item">
                  <div class="effect-label">转化率提升</div>
                  <div class="effect-value success">+{{ aiEffect.rateImprovement }}%</div>
                  <div class="effect-compare">较上月</div>
                </div>
                <div class="effect-item">
                  <div class="effect-label">浪费率降低</div>
                  <div class="effect-value success">-{{ aiEffect.wasteReduction }}%</div>
                  <div class="effect-compare">较上月</div>
                </div>
                <div class="effect-item">
                  <div class="effect-label">累计节省</div>
                  <div class="effect-value highlight">¥{{ aiEffect.totalSaving }}</div>
                  <div class="effect-compare">本月累计</div>
                </div>
              </div>
            </div>
          </div>
        </div>

        <div class="tech-card effect-chart-card">
          <div class="card-header">
            <h3>📊 投喂效果分析</h3>
            <div class="card-actions">
              <el-select v-model="effectBase" size="small" style="width: 120px;">
                <el-option label="全部基地" value="all" />
                <el-option label="河源基地" value="heyuan" />
                <el-option label="佛山基地" value="foshan" />
              </el-select>
              <el-date-picker v-model="effectDateRange" type="daterange" size="small" range-separator="-" start-placeholder="开始" end-placeholder="结束" style="width: 200px;" />
            </div>
          </div>
          <div class="card-body">
            <div class="chart-tabs">
              <el-radio-group v-model="chartType" size="small">
                <el-radio-button label="conversion">转化率趋势</el-radio-button>
                <el-radio-button label="cost">成本占比</el-radio-button>
                <el-radio-button label="compare">AI对比</el-radio-button>
              </el-radio-group>
            </div>
            <div ref="effectChartRef" class="effect-chart"></div>
          </div>
        </div>
      </div>

      <div class="right-section">
        <div class="tech-card plan-list-card">
          <div class="card-header">
            <h3>📋 投喂计划列表</h3>
            <div class="card-actions">
              <el-checkbox v-model="showPendingOnly" size="small">仅待执行</el-checkbox>
              <el-input v-model="planSearch" placeholder="搜索..." size="small" style="width: 120px;" clearable>
                <template #prefix><el-icon><Search /></el-icon></template>
              </el-input>
            </div>
          </div>
          <div class="card-body">
            <div class="batch-actions" v-if="selectedPlans.length > 0">
              <span class="selected-count">已选 {{ selectedPlans.length }} 条</span>
              <el-button size="small" type="primary" @click="batchExecute">批量执行</el-button>
              <el-button size="small" type="success" @click="batchExport">批量导出</el-button>
              <el-button size="small" type="danger" @click="batchDelete">批量删除</el-button>
            </div>
            <div class="plan-list">
              <div v-for="plan in filteredPlans" :key="plan.id"
                class="plan-item"
                :class="[plan.status, { selected: selectedPlans.includes(plan.id), anomaly: plan.isAnomaly }]"
                @click="toggleSelectPlan(plan.id)">
                <div class="plan-checkbox">
                  <el-checkbox :model-value="selectedPlans.includes(plan.id)" @click.stop />
                </div>
                <div class="plan-flow">
                  <div class="flow-step" :class="{ active: plan.flowStatus >= 1 }">
                    <span class="step-icon">📝</span>
                    <span class="step-label">计划</span>
                  </div>
                  <div class="flow-line" :class="{ active: plan.flowStatus >= 2 }"></div>
                  <div class="flow-step" :class="{ active: plan.flowStatus >= 2 }">
                    <span class="step-icon">▶️</span>
                    <span class="step-label">执行</span>
                  </div>
                  <div class="flow-line" :class="{ active: plan.flowStatus >= 3 }"></div>
                  <div class="flow-step" :class="{ active: plan.flowStatus >= 3 }">
                    <span class="step-icon">📡</span>
                    <span class="step-label">监控</span>
                  </div>
                  <div class="flow-line" :class="{ active: plan.flowStatus >= 4 }"></div>
                  <div class="flow-step" :class="{ active: plan.flowStatus >= 4 }">
                    <span class="step-icon">✅</span>
                    <span class="step-label">完成</span>
                  </div>
                </div>
                <div class="plan-content">
                  <div class="plan-header">
                    <span class="plan-name">{{ plan.name }}</span>
                    <span class="plan-status" :class="plan.status">{{ getStatusText(plan.status) }}</span>
                    <span class="plan-anomaly" v-if="plan.isAnomaly" @click.stop="showAnomalyDetail(plan)">
                      <el-icon><WarningFilled /></el-icon>异常
                    </span>
                  </div>
                  <div class="plan-details">
                    <div class="detail-row">
                      <span class="detail"><el-icon><Clock /></el-icon>{{ plan.time }}</span>
                      <span class="detail"><el-icon><Grid /></el-icon>{{ plan.feedType }}</span>
                      <span class="detail amount" :class="{ warning: plan.isAnomaly }">
                        <el-icon><Histogram /></el-icon>{{ plan.amount }}kg
                      </span>
                    </div>
                    <div class="detail-row">
                      <span class="detail"><el-icon><Location /></el-icon>{{ plan.area }}</span>
                    </div>
                  </div>
                  <div class="plan-monitor" v-if="plan.status === 'executing'">
                    <div class="monitor-item">
                      <span class="monitor-label">投喂进度</span>
                      <el-progress :percentage="plan.progress" :stroke-width="6" />
                    </div>
                    <div class="monitor-alerts" v-if="plan.alerts && plan.alerts.length > 0">
                      <div v-for="alert in plan.alerts" :key="alert.id" class="monitor-alert" :class="alert.type">
                        {{ alert.message }}
                      </div>
                    </div>
                  </div>
                </div>
                <div class="plan-actions">
                  <el-button size="small" type="primary" v-if="plan.status === 'pending'" @click.stop="executePlan(plan)">执行</el-button>
                  <el-button size="small" type="warning" v-if="plan.status === 'executing'" @click.stop="monitorPlan(plan)">监控</el-button>
                  <el-button size="small" type="success" v-if="plan.status === 'executing'" @click.stop="completePlan(plan)">完成</el-button>
                  <el-button size="small" v-if="plan.status === 'completed'" @click.stop="feedbackPlan(plan)">反馈</el-button>
                  <el-button size="small" type="info" @click.stop="editPlan(plan)">编辑</el-button>
                </div>
              </div>
            </div>
          </div>
        </div>

        <div class="tech-card inventory-card">
          <div class="card-header">
            <h3>📦 饲料库存管理</h3>
            <div class="card-actions">
              <el-button size="small" type="success" :icon="Plus" @click="addInventory">补充库存</el-button>
            </div>
          </div>
          <div class="card-body">
            <div class="inventory-alerts" v-if="lowStockItems.length > 0">
              <div class="alert-title">⚠️ 库存预警</div>
              <div class="alert-list">
                <div v-for="item in lowStockItems" :key="item.id" class="alert-item">
                  <span class="alert-name">{{ item.name }}</span>
                  <span class="alert-info">仅剩 {{ item.stock }}kg，可用 {{ item.remainingDays }}天</span>
                  <el-button size="small" type="warning" @click="quickReorder(item)">快速补货</el-button>
                </div>
              </div>
            </div>
            <div class="inventory-list">
              <div v-for="item in inventory" :key="item.id" class="inventory-item" :class="{ warning: item.rate < 0.3 }">
                <div class="item-header">
                  <span class="item-name">{{ item.name }}</span>
                  <span class="item-rate" :class="getRateClass(item.rate)">{{ Math.round(item.rate * 100) }}%</span>
                </div>
                <el-progress :percentage="item.rate * 100" :stroke-width="8" :color="getProgressColor(item.rate)" />
                <div class="item-info">
                  <span>库存: {{ item.stock }}kg</span>
                  <span>日均: {{ item.dailyUse }}kg</span>
                  <span>可用: {{ item.remainingDays }}天</span>
                </div>
              </div>
            </div>
            <div class="inventory-summary">
              <div class="summary-item">
                <span class="summary-label">总库存</span>
                <span class="summary-value">{{ totalStock }} kg</span>
              </div>
              <div class="summary-item">
                <span class="summary-label">总价值</span>
                <span class="summary-value">¥{{ totalValue }}</span>
              </div>
              <div class="summary-item">
                <span class="summary-label">采购建议</span>
                <span class="summary-value link" @click="showPurchasePlan">查看方案</span>
              </div>
            </div>
          </div>
        </div>

        <div class="tech-card record-card">
          <div class="card-header">
            <h3>📝 投喂记录</h3>
            <div class="card-actions">
              <el-date-picker v-model="recordDate" type="date" size="small" placeholder="选择日期" style="width: 140px;" />
            </div>
          </div>
          <div class="card-body">
            <div class="record-list">
              <div v-for="record in recentRecords" :key="record.id" class="record-item" :class="{ anomaly: record.isAnomaly }">
                <div class="record-time">{{ record.time }}</div>
                <div class="record-content">
                  <div class="record-header">
                    <span class="record-area">{{ record.area }}</span>
                    <span class="record-anomaly" v-if="record.isAnomaly" @click="showRecordAnomaly(record)">
                      <el-icon><WarningFilled /></el-icon>
                    </span>
                  </div>
                  <div class="record-details">
                    <span>{{ record.feedType }}</span>
                    <span class="record-amount" :class="{ warning: record.isAnomaly }">{{ record.amount }}kg</span>
                  </div>
                </div>
                <div class="record-status" :class="record.status">{{ record.status === 'completed' ? '已完成' : '异常' }}</div>
              </div>
            </div>
          </div>
        </div>
      </div>
    </div>

    <el-dialog v-model="showSettings" title="投喂设置" width="500px">
      <el-form label-width="100px">
        <el-form-item label="自动投喂">
          <el-switch v-model="settings.autoFeeding" active-text="开启" inactive-text="关闭" />
        </el-form-item>
        <el-form-item label="AI优化">
          <el-switch v-model="settings.aiOptimization" active-text="开启" inactive-text="关闭" />
        </el-form-item>
        <el-form-item label="投喂策略">
          <el-select v-model="settings.strategy" style="width: 200px;">
            <el-option label="标准策略" value="standard" />
            <el-option label="节能策略" value="economy" />
            <el-option label="快速生长" value="fast" />
          </el-select>
        </el-form-item>
        <el-form-item label="库存预警">
          <el-slider v-model="settings.stockWarning" :min="10" :max="50" show-input />
          <div class="form-tip">库存低于此百分比时自动预警</div>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="showSettings = false">取消</el-button>
        <el-button type="primary" @click="saveSettings">保存</el-button>
      </template>
    </el-dialog>

    <el-dialog v-model="showAnomalyDialog" title="异常详情" width="600px">
      <div class="anomaly-detail" v-if="currentAnomaly">
        <div class="anomaly-header">
          <el-icon class="anomaly-icon"><WarningFilled /></el-icon>
          <span class="anomaly-title">{{ currentAnomaly.name }} - 投喂异常</span>
        </div>
        <div class="anomaly-info">
          <div class="info-item">
            <span class="info-label">异常类型:</span>
            <span class="info-value">{{ currentAnomaly.anomalyType }}</span>
          </div>
          <div class="info-item">
            <span class="info-label">异常描述:</span>
            <span class="info-value">{{ currentAnomaly.anomalyDesc }}</span>
          </div>
          <div class="info-item">
            <span class="info-label">建议措施:</span>
            <span class="info-value">{{ currentAnomaly.suggestion }}</span>
          </div>
        </div>
        <div class="anomaly-chart">
          <div class="chart-title">历史投喂趋势</div>
          <div ref="anomalyChartRef" class="chart-area"></div>
        </div>
      </div>
      <template #footer>
        <el-button @click="showAnomalyDialog = false">关闭</el-button>
        <el-button type="primary" @click="handleAnomaly">处理异常</el-button>
      </template>
    </el-dialog>

    <el-dialog v-model="showPurchaseDialog" title="最优采购方案" width="700px">
      <div class="purchase-plan">
        <div class="plan-header">
          <span>基于当前库存和投喂计划，AI推荐以下采购方案：</span>
        </div>
        <div class="plan-list">
          <div v-for="item in purchaseRecommendations" :key="item.id" class="plan-item">
            <div class="item-info">
              <span class="item-name">{{ item.name }}</span>
              <span class="item-current">当前库存: {{ item.currentStock }}kg</span>
            </div>
            <div class="item-recommend">
              <span class="recommend-amount">建议采购: {{ item.recommendAmount }}kg</span>
              <span class="recommend-cost">预估成本: ¥{{ item.cost }}</span>
            </div>
            <div class="item-reason">{{ item.reason }}</div>
          </div>
        </div>
        <div class="plan-summary">
          <span>总采购量: {{ totalPurchaseAmount }}kg</span>
          <span>总成本: ¥{{ totalPurchaseCost }}</span>
        </div>
      </div>
      <template #footer>
        <el-button @click="showPurchaseDialog = false">取消</el-button>
        <el-button type="primary" @click="confirmPurchase">确认采购</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted, onUnmounted, nextTick, watch } from 'vue'
import { 
  Plus, Download, Setting, Refresh, Search, Clock, Location, Grid, Histogram,
  WarningFilled, InfoFilled
} from '@element-plus/icons-vue'
import { ElMessage } from 'element-plus'
import * as echarts from 'echarts'

const loading = ref(false)
const showSettings = ref(false)
const showAnomalyDialog = ref(false)
const showPurchaseDialog = ref(false)
const planSearch = ref('')
const showPendingOnly = ref(false)
const selectedPlans = ref([])
const chartType = ref('conversion')
const effectBase = ref('all')
const effectDateRange = ref([])
const recordDate = ref(new Date())
const currentAnomaly = ref(null)

const effectChartRef = ref(null)
const anomalyChartRef = ref(null)
let effectChart = null
let anomalyChart = null

const aiAccuracy = ref(94.5)
const aiAccuracyChange = ref(3.2)
const todayAmount = ref(328)
const amountChange = ref(12)
const todayCost = ref(8250)
const costChange = ref(5.2)
const conversionRate = ref(1.85)
const rateChange = ref(0.12)
const activePlans = ref(8)
const completedPlans = ref(12)
const stockAlerts = ref(2)
const totalStock = ref(2420)
const totalValue = ref(42800)

const settings = reactive({
  autoFeeding: true,
  aiOptimization: true,
  strategy: 'standard',
  stockWarning: 30
})

const envData = reactive({
  temperature: 24.5,
  tempStatus: 'optimal',
  oxygen: 6.8,
  ph: 7.9,
  density: 45,
  densityStatus: 'optimal'
})

const aiEffect = reactive({
  costReduction: 12.5,
  rateImprovement: 8.3,
  wasteReduction: 15.2,
  totalSaving: 15680
})

const aiRecommendations = reactive([
  { timeSlot: '早间 08:00', amount: 115, amountChange: -5, feedType: '加州鲈专用饲料', area: '河源基地A区', confidence: 96, reason: '当前水温24.5°C适宜，溶解氧充足，建议正常投喂' },
  { timeSlot: '午间 12:30', amount: 78, amountChange: -8, feedType: '加州鲈幼鱼饲料', area: '佛山基地B区', confidence: 94, reason: '午后水温略高，适当减少投喂量避免浪费' },
  { timeSlot: '傍晚 17:00', amount: 105, amountChange: +3, feedType: '加州鲈成鱼饲料', area: '河源基地A区', confidence: 92, reason: '傍晚溶解氧回升，可适当增加投喂量' }
])

const feedingPlans = reactive([
  { id: 1, name: '早间投喂计划', time: '08:00', feedType: '加州鲈专用饲料', amount: 120, area: '河源基地A区', status: 'completed', flowStatus: 4, progress: 100, isAnomaly: false },
  { id: 2, name: '午间投喂计划', time: '12:30', feedType: '加州鲈幼鱼饲料', amount: 85, area: '佛山基地B区', status: 'executing', flowStatus: 3, progress: 65, isAnomaly: false, alerts: [{ id: 1, type: 'info', message: '投喂进度正常，预计10分钟后完成' }] },
  { id: 3, name: '傍晚投喂计划', time: '17:00', feedType: '加州鲈成鱼饲料', amount: 110, area: '河源基地A区', status: 'pending', flowStatus: 1, isAnomaly: false },
  { id: 4, name: '营养补充计划', time: '14:00', feedType: '加州鲈营养剂', amount: 35, area: '河源基地B区', status: 'pending', flowStatus: 1, isAnomaly: true, anomalyType: '投喂量偏高', anomalyDesc: '投喂量超出标准值20%', suggestion: '建议减少投喂量至28kg' },
  { id: 5, name: '夜间投喂计划', time: '21:00', feedType: '加州鲈混合饲料', amount: 65, area: '佛山基地A区', status: 'pending', flowStatus: 1, isAnomaly: false },
  { id: 6, name: 'AI智能投喂', time: '自动', feedType: '加州鲈专用饲料', amount: 95, area: '河源基地C区', status: 'executing', flowStatus: 2, progress: 30, isAnomaly: false }
])

const inventory = reactive([
  { id: 1, name: '加州鲈专用饲料', stock: 420, dailyUse: 85, remainingDays: 5, rate: 0.21 },
  { id: 2, name: '加州鲈幼鱼饲料', stock: 860, dailyUse: 45, remainingDays: 19, rate: 0.65 },
  { id: 3, name: '加州鲈成鱼饲料', stock: 320, dailyUse: 25, remainingDays: 13, rate: 0.32 },
  { id: 4, name: '加州鲈营养剂', stock: 280, dailyUse: 15, remainingDays: 19, rate: 0.56 },
  { id: 5, name: '加州鲈混合饲料', stock: 540, dailyUse: 35, remainingDays: 15, rate: 0.54 }
])

const recentRecords = reactive([
  { id: 1, time: '08:00', area: '河源基地A区', feedType: '加州鲈专用饲料', amount: 120, status: 'completed', isAnomaly: false },
  { id: 2, time: '07:30', area: '佛山基地B区', feedType: '加州鲈幼鱼饲料', amount: 95, status: 'completed', isAnomaly: true },
  { id: 3, time: '昨天 17:00', area: '河源基地A区', feedType: '加州鲈成鱼饲料', amount: 110, status: 'completed', isAnomaly: false },
  { id: 4, time: '昨天 12:30', area: '河源基地B区', feedType: '加州鲈营养剂', amount: 28, status: 'completed', isAnomaly: false },
  { id: 5, time: '昨天 08:00', area: '佛山基地A区', feedType: '加州鲈混合饲料', amount: 65, status: 'completed', isAnomaly: false }
])

const purchaseRecommendations = reactive([
  { id: 1, name: '加州鲈专用饲料', currentStock: 420, recommendAmount: 1000, cost: 18000, reason: '库存仅剩5天用量，建议紧急补货' },
  { id: 2, name: '加州鲈成鱼饲料', currentStock: 320, recommendAmount: 500, cost: 9500, reason: '库存偏低，建议补充' }
])

const totalPurchaseAmount = computed(() => purchaseRecommendations.reduce((sum, item) => sum + item.recommendAmount, 0))
const totalPurchaseCost = computed(() => purchaseRecommendations.reduce((sum, item) => sum + item.cost, 0))

const lowStockItems = computed(() => inventory.filter(item => item.rate < 0.3))

const filteredPlans = computed(() => {
  let result = feedingPlans
  if (planSearch.value) {
    const kw = planSearch.value.toLowerCase()
    result = result.filter(p => p.name.toLowerCase().includes(kw) || p.area.toLowerCase().includes(kw))
  }
  if (showPendingOnly.value) {
    result = result.filter(p => p.status === 'pending')
  }
  return result
})

const getStatusText = (status) => {
  const map = { pending: '待执行', executing: '执行中', completed: '已完成' }
  return map[status] || status
}

const getRateClass = (rate) => {
  if (rate < 0.2) return 'danger'
  if (rate < 0.4) return 'warning'
  return 'normal'
}

const getProgressColor = (rate) => {
  if (rate < 0.2) return '#f56c6c'
  if (rate < 0.4) return '#e6a23c'
  return '#67c23a'
}

const toggleSelectPlan = (id) => {
  const idx = selectedPlans.value.indexOf(id)
  if (idx > -1) {
    selectedPlans.value.splice(idx, 1)
  } else {
    selectedPlans.value.push(id)
  }
}

const refreshData = () => {
  loading.value = true
  setTimeout(() => {
    loading.value = false
    ElMessage.success('数据已刷新')
  }, 1000)
}

const addFeedingPlan = () => ElMessage.info('新增计划功能开发中...')
const exportRecords = () => ElMessage.success('记录导出成功')
const refreshAISuggestion = () => ElMessage.success('AI建议已更新')
const applyRecommendation = (rec) => ElMessage.success(`已应用${rec.timeSlot}投喂建议`)
const modifyRecommendation = (rec) => ElMessage.info('调整参数功能开发中...')

const executePlan = (plan) => {
  plan.status = 'executing'
  plan.flowStatus = 2
  ElMessage.success(`${plan.name}开始执行`)
}

const monitorPlan = (plan) => ElMessage.info(`查看${plan.name}监控详情`)
const completePlan = (plan) => {
  plan.status = 'completed'
  plan.flowStatus = 4
  plan.progress = 100
  ElMessage.success(`${plan.name}已完成`)
}
const feedbackPlan = (plan) => ElMessage.info(`查看${plan.name}反馈`)
const editPlan = (plan) => ElMessage.info(`编辑${plan.name}`)

const batchExecute = () => {
  ElMessage.success(`已执行 ${selectedPlans.value.length} 条计划`)
  selectedPlans.value = []
}
const batchExport = () => ElMessage.success(`已导出 ${selectedPlans.value.length} 条记录`)
const batchDelete = () => {
  ElMessage.success(`已删除 ${selectedPlans.value.length} 条计划`)
  selectedPlans.value = []
}

const showAnomalyDetail = (plan) => {
  currentAnomaly.value = plan
  showAnomalyDialog.value = true
  nextTick(() => initAnomalyChart())
}

const showRecordAnomaly = (record) => {
  currentAnomaly.value = { name: record.area, anomalyType: '投喂量异常', anomalyDesc: '投喂量超出历史平均值15%', suggestion: '建议检查投喂设备或调整计划' }
  showAnomalyDialog.value = true
}

const handleAnomaly = () => {
  showAnomalyDialog.value = false
  ElMessage.success('异常已处理')
}

const addInventory = () => ElMessage.info('补充库存功能开发中...')
const quickReorder = (item) => ElMessage.success(`已发起${item.name}补货申请`)
const showPurchasePlan = () => showPurchaseDialog.value = true
const confirmPurchase = () => {
  showPurchaseDialog.value = false
  ElMessage.success('采购订单已提交')
}

const saveSettings = () => {
  showSettings.value = false
  ElMessage.success('设置已保存')
}

const initEffectChart = () => {
  if (!effectChartRef.value) return
  if (effectChart) effectChart.dispose()
  effectChart = echarts.init(effectChartRef.value)
  
  let option = {}
  
  if (chartType.value === 'conversion') {
    option = {
      backgroundColor: 'transparent',
      tooltip: { trigger: 'axis' },
      legend: { data: ['饲料转化率'], textStyle: { color: '#a0d0ff' }, top: 0 },
      grid: { left: '3%', right: '4%', bottom: '3%', top: '15%', containLabel: true },
      xAxis: { type: 'category', data: ['1月', '2月', '3月', '4月', '5月', '6月'], axisLine: { lineStyle: { color: '#304056' } }, axisLabel: { color: '#a0d0ff' } },
      yAxis: { type: 'value', name: '转化率', axisLine: { lineStyle: { color: '#304056' } }, axisLabel: { color: '#a0d0ff' }, splitLine: { lineStyle: { color: '#304056' } } },
      series: [{ name: '饲料转化率', type: 'line', data: [1.92, 1.88, 1.85, 1.82, 1.86, 1.85], smooth: true, lineStyle: { color: '#67c23a', width: 3 }, itemStyle: { color: '#67c23a' }, areaStyle: { color: { type: 'linear', x: 0, y: 0, x2: 0, y2: 1, colorStops: [{ offset: 0, color: 'rgba(103,194,58,0.3)' }, { offset: 1, color: 'rgba(103,194,58,0)' }] } } }]
    }
  } else if (chartType.value === 'cost') {
    option = {
      backgroundColor: 'transparent',
      tooltip: { trigger: 'axis' },
      legend: { data: ['成本占比'], textStyle: { color: '#a0d0ff' }, top: 0 },
      grid: { left: '3%', right: '4%', bottom: '3%', top: '15%', containLabel: true },
      xAxis: { type: 'category', data: ['1月', '2月', '3月', '4月', '5月', '6月'], axisLine: { lineStyle: { color: '#304056' } }, axisLabel: { color: '#a0d0ff' } },
      yAxis: { type: 'value', name: '占比(%)', axisLine: { lineStyle: { color: '#304056' } }, axisLabel: { color: '#a0d0ff' }, splitLine: { lineStyle: { color: '#304056' } } },
      series: [{ name: '成本占比', type: 'bar', data: [68, 65, 62, 58, 55, 52], itemStyle: { color: '#409eff', borderRadius: [4, 4, 0, 0] } }]
    }
  } else {
    option = {
      backgroundColor: 'transparent',
      tooltip: { trigger: 'axis' },
      legend: { data: ['AI优化前', 'AI优化后'], textStyle: { color: '#a0d0ff' }, top: 0 },
      grid: { left: '3%', right: '4%', bottom: '3%', top: '15%', containLabel: true },
      xAxis: { type: 'category', data: ['饲料成本', '转化率', '浪费率', '人工成本'], axisLine: { lineStyle: { color: '#304056' } }, axisLabel: { color: '#a0d0ff' } },
      yAxis: { type: 'value', axisLine: { lineStyle: { color: '#304056' } }, axisLabel: { color: '#a0d0ff' }, splitLine: { lineStyle: { color: '#304056' } } },
      series: [
        { name: 'AI优化前', type: 'bar', data: [100, 100, 100, 100], itemStyle: { color: '#909399', borderRadius: [4, 4, 0, 0] } },
        { name: 'AI优化后', type: 'bar', data: [87, 108, 85, 75], itemStyle: { color: '#67c23a', borderRadius: [4, 4, 0, 0] } }
      ]
    }
  }
  
  effectChart.setOption(option)
}

const initAnomalyChart = () => {
  if (!anomalyChartRef.value) return
  if (anomalyChart) anomalyChart.dispose()
  anomalyChart = echarts.init(anomalyChartRef.value)
  
  const option = {
    backgroundColor: 'transparent',
    tooltip: { trigger: 'axis' },
    grid: { left: '3%', right: '4%', bottom: '3%', top: '10%', containLabel: true },
    xAxis: { type: 'category', data: ['周一', '周二', '周三', '周四', '周五', '周六', '周日'], axisLine: { lineStyle: { color: '#304056' } }, axisLabel: { color: '#a0d0ff' } },
    yAxis: { type: 'value', name: '投喂量(kg)', axisLine: { lineStyle: { color: '#304056' } }, axisLabel: { color: '#a0d0ff' }, splitLine: { lineStyle: { color: '#304056' } } },
    series: [
      { name: '正常值', type: 'line', data: [100, 100, 100, 100, 100, 100, 100], lineStyle: { color: '#67c23a', type: 'dashed' }, itemStyle: { color: '#67c23a' } },
      { name: '实际值', type: 'bar', data: [95, 105, 98, 120, 102, 88, 115], itemStyle: { 
        color: (params) => params.dataIndex === 3 ? '#f56c6c' : '#409eff',
        borderRadius: [4, 4, 0, 0]
      }}
    ]
  }
  
  anomalyChart.setOption(option)
}

watch(chartType, () => {
  nextTick(() => initEffectChart())
})

onMounted(() => {
  nextTick(() => initEffectChart())
})

onUnmounted(() => {
  if (effectChart) effectChart.dispose()
  if (anomalyChart) anomalyChart.dispose()
})
</script>

<style scoped>
.smart-feeding-page {
  background: transparent;
}

.stats-grid {
  display: grid;
  grid-template-columns: repeat(6, 1fr);
  gap: 15px;
  margin-bottom: 20px;
}

.ai-stat { background: linear-gradient(135deg, rgba(103, 194, 58, 0.3), rgba(67, 160, 71, 0.2)); border-left: 3px solid #67c23a; }
.feed-stat { background: linear-gradient(135deg, rgba(64, 158, 255, 0.3), rgba(37, 97, 239, 0.2)); border-left: 3px solid #409eff; }
.cost-stat { background: linear-gradient(135deg, rgba(230, 162, 60, 0.3), rgba(211, 137, 26, 0.2)); border-left: 3px solid #e6a23c; }
.efficiency-stat { background: linear-gradient(135deg, rgba(155, 89, 182, 0.3), rgba(142, 68, 173, 0.2)); border-left: 3px solid #9b59b6; }
.plan-stat { background: linear-gradient(135deg, rgba(52, 152, 219, 0.3), rgba(41, 128, 185, 0.2)); border-left: 3px solid #3498db; }
.alert-stat { background: linear-gradient(135deg, rgba(96, 98, 102, 0.3), rgba(96, 98, 102, 0.2)); border-left: 3px solid #606266; }
.alert-stat.warning { background: linear-gradient(135deg, rgba(245, 108, 108, 0.3), rgba(245, 108, 108, 0.2)); border-left: 3px solid #f56c6c; }

.main-content-grid {
  display: grid;
  grid-template-columns: 1fr 450px;
  gap: 20px;
  flex: 1;
  min-height: 0;
  overflow: auto;
}

.left-section, .right-section {
  display: flex;
  flex-direction: column;
  gap: 20px;
}

.ai-suggestion-card .card-body {
  padding: 15px;
}

.ai-input-data {
  margin-bottom: 20px;
}

.input-title {
  font-size: 13px;
  color: #a0d0ff;
  margin-bottom: 10px;
}

.input-grid {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 10px;
}

.input-item {
  background: rgba(10, 30, 60, 0.5);
  border-radius: 8px;
  padding: 10px;
  text-align: center;
}

.input-label {
  display: block;
  font-size: 11px;
  color: #8a9ab0;
  margin-bottom: 4px;
}

.input-value {
  display: block;
  font-size: 16px;
  font-weight: 600;
  color: #00ffff;
}

.input-status {
  display: inline-block;
  font-size: 10px;
  padding: 2px 6px;
  border-radius: 10px;
  margin-top: 4px;
}

.input-status.optimal { background: rgba(103, 194, 58, 0.2); color: #67c23a; }
.input-status.warning { background: rgba(230, 162, 60, 0.2); color: #e6a23c; }

.ai-recommendations {
  margin-bottom: 20px;
}

.rec-title {
  font-size: 13px;
  color: #a0d0ff;
  margin-bottom: 10px;
}

.rec-list {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.rec-item {
  background: rgba(10, 30, 60, 0.5);
  border-radius: 8px;
  padding: 12px;
  border-left: 3px solid #67c23a;
}

.rec-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 8px;
}

.rec-time {
  font-size: 14px;
  font-weight: 600;
  color: #e0f7ff;
}

.rec-confidence {
  font-size: 11px;
  color: #67c23a;
  background: rgba(103, 194, 58, 0.15);
  padding: 2px 8px;
  border-radius: 10px;
}

.rec-details {
  display: flex;
  flex-direction: column;
  gap: 4px;
  margin-bottom: 8px;
}

.rec-detail {
  display: flex;
  align-items: center;
  gap: 8px;
  font-size: 12px;
}

.detail-label {
  color: #8a9ab0;
}

.detail-value {
  color: #e0f7ff;
}

.detail-value.highlight {
  color: #00ffff;
  font-weight: 600;
}

.detail-change { font-size: 11px; }
.detail-change.up { color: #67c23a; }
.detail-change.down { color: #f56c6c; }

.rec-reason {
  display: flex;
  align-items: center;
  gap: 6px;
  font-size: 11px;
  color: #8a9ab0;
  margin-bottom: 10px;
}

.rec-actions {
  display: flex;
  gap: 8px;
}

.ai-effect-card {
  background: rgba(103, 194, 58, 0.1);
  border-radius: 8px;
  padding: 15px;
}

.effect-title {
  font-size: 13px;
  color: #a0d0ff;
  margin-bottom: 12px;
}

.effect-grid {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 10px;
}

.effect-item {
  text-align: center;
}

.effect-label {
  font-size: 11px;
  color: #8a9ab0;
  margin-bottom: 4px;
}

.effect-value {
  font-size: 18px;
  font-weight: 700;
}

.effect-value.success { color: #67c23a; }
.effect-value.highlight { color: #00ffff; }

.effect-compare {
  font-size: 10px;
  color: #8a9ab0;
}

.effect-chart-card .card-body {
  padding: 15px;
}

.chart-tabs {
  margin-bottom: 15px;
}

.effect-chart {
  height: 250px;
}

.plan-list-card {
  flex: 1;
  display: flex;
  flex-direction: column;
}

.plan-list-card .card-body {
  flex: 1;
  overflow: hidden;
  display: flex;
  flex-direction: column;
}

.batch-actions {
  display: flex;
  align-items: center;
  gap: 10px;
  padding: 10px;
  background: rgba(64, 158, 255, 0.1);
  border-radius: 6px;
  margin-bottom: 10px;
}

.selected-count {
  color: #409eff;
  font-size: 13px;
}

.plan-list {
  flex: 1;
  overflow-y: auto;
  display: flex;
  flex-direction: column;
  gap: 10px;
}

.plan-item {
  display: flex;
  align-items: flex-start;
  gap: 10px;
  padding: 12px;
  background: rgba(10, 30, 60, 0.5);
  border-radius: 8px;
  border-left: 3px solid #409eff;
  transition: all 0.3s;
  cursor: pointer;
}

.plan-item:hover { background: rgba(10, 30, 60, 0.8); }
.plan-item.selected { background: rgba(64, 158, 255, 0.15); }
.plan-item.anomaly { border-left-color: #f56c6c; }
.plan-item.executing { border-left-color: #e6a23c; }
.plan-item.completed { border-left-color: #67c23a; }

.plan-checkbox { padding-top: 5px; }

.plan-flow {
  display: flex;
  align-items: center;
  gap: 0;
  margin-right: 10px;
}

.flow-step {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 2px;
  opacity: 0.4;
}

.flow-step.active { opacity: 1; }

.step-icon { font-size: 14px; }
.step-label { font-size: 9px; color: #8a9ab0; }

.flow-line {
  width: 15px;
  height: 2px;
  background: #304056;
}

.flow-line.active { background: #67c23a; }

.plan-content { flex: 1; min-width: 0; }

.plan-header {
  display: flex;
  align-items: center;
  gap: 8px;
  margin-bottom: 6px;
}

.plan-name {
  font-size: 14px;
  font-weight: 600;
  color: #e0f7ff;
}

.plan-status {
  font-size: 10px;
  padding: 2px 6px;
  border-radius: 10px;
}

.plan-status.pending { background: rgba(144, 147, 153, 0.3); color: #909399; }
.plan-status.executing { background: rgba(230, 162, 60, 0.3); color: #e6a23c; }
.plan-status.completed { background: rgba(103, 194, 58, 0.3); color: #67c23a; }

.plan-anomaly {
  display: flex;
  align-items: center;
  gap: 2px;
  font-size: 10px;
  color: #f56c6c;
  background: rgba(245, 108, 108, 0.15);
  padding: 2px 6px;
  border-radius: 10px;
  cursor: pointer;
}

.plan-details {
  display: flex;
  flex-direction: column;
  gap: 4px;
}

.detail-row {
  display: flex;
  gap: 15px;
}

.detail {
  display: flex;
  align-items: center;
  gap: 4px;
  font-size: 11px;
  color: #a0d0ff;
}

.detail.amount.warning { color: #f56c6c; }

.plan-monitor {
  margin-top: 10px;
  padding-top: 10px;
  border-top: 1px solid rgba(0, 150, 255, 0.2);
}

.monitor-item {
  margin-bottom: 8px;
}

.monitor-label {
  font-size: 11px;
  color: #8a9ab0;
  margin-bottom: 4px;
}

.monitor-alerts {
  display: flex;
  flex-direction: column;
  gap: 4px;
}

.monitor-alert {
  font-size: 11px;
  padding: 4px 8px;
  border-radius: 4px;
}

.monitor-alert.info { background: rgba(64, 158, 255, 0.2); color: #409eff; }
.monitor-alert.warning { background: rgba(230, 162, 60, 0.2); color: #e6a23c; }

.plan-actions {
  display: flex;
  flex-direction: column;
  gap: 5px;
}

.inventory-card .card-body {
  padding: 15px;
}

.inventory-alerts {
  margin-bottom: 15px;
  padding: 12px;
  background: rgba(245, 108, 108, 0.1);
  border-radius: 8px;
}

.alert-title {
  font-size: 12px;
  color: #f56c6c;
  margin-bottom: 10px;
}

.alert-list {
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.alert-item {
  display: flex;
  align-items: center;
  gap: 10px;
  font-size: 12px;
}

.alert-name { color: #e0f7ff; flex: 1; }
.alert-info { color: #f56c6c; flex: 2; }

.inventory-list {
  display: flex;
  flex-direction: column;
  gap: 10px;
  margin-bottom: 15px;
}

.inventory-item {
  padding: 10px;
  background: rgba(10, 30, 60, 0.5);
  border-radius: 6px;
}

.inventory-item.warning { border-left: 3px solid #e6a23c; }

.item-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 6px;
}

.item-name { font-size: 13px; color: #e0f7ff; }
.item-rate { font-size: 12px; font-weight: 600; }
.item-rate.danger { color: #f56c6c; }
.item-rate.warning { color: #e6a23c; }
.item-rate.normal { color: #67c23a; }

.item-info {
  display: flex;
  gap: 15px;
  margin-top: 6px;
  font-size: 11px;
  color: #8a9ab0;
}

.inventory-summary {
  display: flex;
  justify-content: space-between;
  padding: 10px;
  background: rgba(10, 30, 60, 0.5);
  border-radius: 6px;
}

.summary-item {
  text-align: center;
}

.summary-label {
  display: block;
  font-size: 11px;
  color: #8a9ab0;
}

.summary-value {
  font-size: 14px;
  font-weight: 600;
  color: #00ffff;
}

.summary-value.link {
  color: #409eff;
  cursor: pointer;
}

.record-card .card-body {
  padding: 15px;
  max-height: 250px;
  overflow-y: auto;
}

.record-list {
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.record-item {
  display: flex;
  align-items: center;
  gap: 10px;
  padding: 10px;
  background: rgba(10, 30, 60, 0.5);
  border-radius: 6px;
}

.record-item.anomaly { border-left: 3px solid #f56c6c; }

.record-time {
  font-size: 12px;
  color: #8a9ab0;
  min-width: 50px;
}

.record-content { flex: 1; }

.record-header {
  display: flex;
  align-items: center;
  gap: 8px;
}

.record-area {
  font-size: 12px;
  color: #e0f7ff;
}

.record-anomaly {
  color: #f56c6c;
  cursor: pointer;
}

.record-details {
  display: flex;
  gap: 10px;
  font-size: 11px;
  color: #a0d0ff;
  margin-top: 4px;
}

.record-amount.warning { color: #f56c6c; }

.record-status {
  font-size: 10px;
  padding: 2px 6px;
  border-radius: 10px;
}

.record-status.completed { background: rgba(103, 194, 58, 0.2); color: #67c23a; }
.record-status.anomaly { background: rgba(245, 108, 108, 0.2); color: #f56c6c; }

.anomaly-detail {
  padding: 10px;
}

.anomaly-header {
  display: flex;
  align-items: center;
  gap: 10px;
  margin-bottom: 15px;
}

.anomaly-icon {
  font-size: 24px;
  color: #f56c6c;
}

.anomaly-title {
  font-size: 16px;
  font-weight: 600;
  color: #e0f7ff;
}

.anomaly-info {
  margin-bottom: 20px;
}

.info-item {
  display: flex;
  gap: 10px;
  margin-bottom: 10px;
}

.info-label {
  color: #8a9ab0;
  min-width: 80px;
}

.info-value {
  color: #e0f7ff;
}

.anomaly-chart .chart-title {
  font-size: 13px;
  color: #a0d0ff;
  margin-bottom: 10px;
}

.chart-area {
  height: 200px;
}

.purchase-plan {
  padding: 10px;
}

.plan-header {
  font-size: 13px;
  color: #a0d0ff;
  margin-bottom: 15px;
}

.purchase-plan .plan-list {
  display: flex;
  flex-direction: column;
  gap: 12px;
  margin-bottom: 15px;
}

.purchase-plan .plan-item {
  display: block;
  padding: 12px;
  background: rgba(10, 30, 60, 0.5);
  border-radius: 8px;
  border-left: 3px solid #409eff;
}

.item-info {
  display: flex;
  justify-content: space-between;
  margin-bottom: 8px;
}

.item-name { font-size: 14px; font-weight: 600; color: #e0f7ff; }
.item-current { font-size: 12px; color: #8a9ab0; }

.item-recommend {
  display: flex;
  gap: 20px;
  margin-bottom: 8px;
}

.recommend-amount { font-size: 13px; color: #00ffff; }
.recommend-cost { font-size: 13px; color: #e6a23c; }

.item-reason {
  font-size: 11px;
  color: #8a9ab0;
}

.plan-summary {
  display: flex;
  justify-content: space-between;
  padding: 12px;
  background: rgba(64, 158, 255, 0.1);
  border-radius: 8px;
  font-size: 14px;
  color: #e0f7ff;
}

.form-tip {
  font-size: 11px;
  color: #8a9ab0;
  margin-top: 5px;
}

@media (max-width: 1400px) {
  .stats-grid { grid-template-columns: repeat(3, 1fr); }
  .main-content-grid { grid-template-columns: 1fr; }
  .input-grid { grid-template-columns: repeat(2, 1fr); }
  .effect-grid { grid-template-columns: repeat(2, 1fr); }
}
</style>
