<template>
  <div class="page-container smart-feeding-page">
    <!-- 压缩的头部 -->
    <div class="page-header">
      <div class="header-content">
        <h1 class="page-title">智能投喂管理中心</h1>
        <p class="page-subtitle">AI精准投喂 · 全流程闭环 · 数据驱动决策</p>
      </div>
      <div class="header-actions">
        <el-button size="small" type="primary" :icon="Plus" @click="addFeedingPlan">新增</el-button>
        <el-button size="small" type="success" :icon="Download" @click="exportRecords">导出</el-button>
        <el-button size="small" type="warning" :icon="Setting" @click="showSettings = true">设置</el-button>
        <el-button size="small" type="info" :icon="Refresh" @click="refreshData" :loading="loading">刷新</el-button>
      </div>
    </div>

    <!-- 压缩的指标卡片 - 2行3列 -->
    <div class="stats-grid">
      <div class="stat-item ai-stat">
        <div class="stat-icon">🤖</div>
        <div class="stat-content">
          <div class="stat-value">{{ aiAccuracy }}%</div>
          <div class="stat-label">AI准确率</div>
        </div>
        <div class="stat-trend positive">+{{ aiAccuracyChange }}%</div>
      </div>
      <div class="stat-item feed-stat">
        <div class="stat-icon">🍽️</div>
        <div class="stat-content">
          <div class="stat-value">{{ todayAmount }}kg</div>
          <div class="stat-label">今日投喂</div>
        </div>
        <div class="stat-trend positive">+{{ amountChange }}%</div>
      </div>
      <div class="stat-item cost-stat">
        <div class="stat-icon">💰</div>
        <div class="stat-content">
          <div class="stat-value">¥{{ todayCost }}</div>
          <div class="stat-label">今日成本</div>
        </div>
        <div class="stat-trend negative">-{{ costChange }}%</div>
      </div>
      <div class="stat-item efficiency-stat">
        <div class="stat-icon">📈</div>
        <div class="stat-content">
          <div class="stat-value">{{ conversionRate }}</div>
          <div class="stat-label">转化率</div>
        </div>
        <div class="stat-trend positive">+{{ rateChange }}</div>
      </div>
      <div class="stat-item plan-stat">
        <div class="stat-icon">📋</div>
        <div class="stat-content">
          <div class="stat-value">{{ activePlans }}</div>
          <div class="stat-label">执行中</div>
        </div>
        <div class="stat-trend">{{ completedPlans }}完成</div>
      </div>
      <div class="stat-item alert-stat" :class="{ warning: stockAlerts > 0 }">
        <div class="stat-icon">⚠️</div>
        <div class="stat-content">
          <div class="stat-value">{{ stockAlerts }}</div>
          <div class="stat-label">库存预警</div>
        </div>
        <div class="stat-trend negative" v-if="stockAlerts > 0">需补货</div>
      </div>
    </div>

    <!-- 三列布局：左:中:右 = 2:3:2 -->
    <div class="three-col-layout">
 <!-- 左侧列：投喂计划列表 + 投喂记录 -->
<div class="col-left">
  <!-- 投喂计划列表 (占65%) - 显示更多内容 -->
  <div class="tech-card plan-list-card" style="height: 65%">
    <div class="card-header">
      <h3>📋 投喂计划列表</h3>
      <div class="card-actions">
        <el-checkbox v-model="showPendingOnly" size="small">仅待执行</el-checkbox>
        <el-input v-model="planSearch" placeholder="搜索..." size="small" style="width: 100px;" clearable>
          <template #prefix><el-icon><Search /></el-icon></template>
        </el-input>
      </div>
    </div>
    <div class="card-body">
      <div class="batch-actions" v-if="selectedPlans.length > 0">
        <span class="selected-count">已选 {{ selectedPlans.length }} 条</span>
        <el-button size="small" type="primary" @click="batchExecute">执行</el-button>
        <el-button size="small" type="danger" @click="batchDelete">删除</el-button>
      </div>
      <div class="plan-list">
        <div v-for="plan in filteredPlans.slice(0, 6)" :key="plan.id"
          class="plan-item"
          :class="[plan.status, { selected: selectedPlans.includes(plan.id), anomaly: plan.isAnomaly }]"
          @click="toggleSelectPlan(plan.id)">
          <div class="plan-checkbox">
            <el-checkbox :model-value="selectedPlans.includes(plan.id)" @click.stop size="small" />
          </div>
          <div class="plan-content">
            <div class="plan-header">
              <span class="plan-name">{{ plan.name }}</span>
              <span class="plan-status" :class="plan.status">{{ getStatusText(plan.status) }}</span>
              <span class="plan-anomaly" v-if="plan.isAnomaly" @click.stop="showAnomalyDetail(plan)">
                <el-icon><WarningFilled /></el-icon>
              </span>
            </div>
            <div class="plan-details">
              <span class="detail"><el-icon><Clock /></el-icon>{{ plan.time }}</span>
              <span class="detail"><el-icon><Grid /></el-icon>{{ plan.feedType }}</span>
              <span class="detail amount" :class="{ warning: plan.isAnomaly }">
                <el-icon><Histogram /></el-icon>{{ plan.amount }}kg
              </span>
            </div>
            <div class="plan-progress" v-if="plan.status === 'executing'">
              <el-progress :percentage="plan.progress" :stroke-width="4" :show-text="false" />
              <span class="progress-text">{{ plan.progress }}%</span>
            </div>
            <div class="plan-area" v-if="plan.area">
              <el-icon><Location /></el-icon>{{ plan.area }}
            </div>
          </div>
          <div class="plan-actions">
            <el-button size="small" :type="plan.status === 'pending' ? 'primary' : 'info'" circle 
              @click.stop="plan.status === 'pending' ? executePlan(plan) : monitorPlan(plan)">
              <el-icon>{{ plan.status === 'pending' ? 'VideoPlay' : 'View' }}</el-icon>
            </el-button>
          </div>
        </div>
      </div>
    </div>
  </div>

  <!-- 投喂记录 (占35%) - 显示更多记录 -->
  <div class="tech-card record-card" style="height: 35%">
    <div class="card-header">
      <h3>📝 投喂记录</h3>
      <div class="card-actions">
        <el-select v-model="recordFilter" size="small" style="width: 80px;" placeholder="全部">
          <el-option label="全部" value="all" />
          <el-option label="今日" value="today" />
          <el-option label="异常" value="anomaly" />
        </el-select>
        <el-button size="small" type="primary" link @click="viewAllRecords">更多</el-button>
      </div>
    </div>
    <div class="card-body">
      <div class="record-list">
        <div v-for="record in recentRecords.slice(0, 5)" :key="record.id" class="record-item" :class="{ anomaly: record.isAnomaly }">
          <div class="record-time">{{ record.time }}</div>
          <div class="record-content">
            <div class="record-area">{{ record.area }}</div>
            <div class="record-details">
              <span>{{ record.feedType }}</span>
              <span class="record-amount">{{ record.amount }}kg</span>
            </div>
          </div>
          <div class="record-status" :class="record.status">●</div>
        </div>
      </div>
    </div>
  </div>
</div>

      <!-- 中间列：AI建议 + 效果分析 (上下比例 4:2) -->
      <div class="col-center">
        <!-- 上方：AI精准投喂建议 (4份高度) -->
        <div class="tech-card ai-suggest-card" style="height: 66.6%">
          <div class="card-header">
            <h3>🤖 AI精准投喂建议</h3>
            <div class="card-actions">
              <el-tag size="small" type="success" effect="dark">实时</el-tag>
              <el-button size="small" :icon="Refresh" circle @click="refreshAISuggestion"></el-button>
            </div>
          </div>
          <div class="card-body">
            <div class="ai-input-data">
              <div class="input-grid">
                <div class="input-item">
                  <span class="input-label">水温</span>
                  <span class="input-value">{{ envData.temperature }}°C</span>
                  <span class="input-status" :class="envData.tempStatus">●</span>
                </div>
                <div class="input-item">
                  <span class="input-label">溶解氧</span>
                  <span class="input-value">{{ envData.oxygen }}mg/L</span>
                  <span class="input-status optimal">●</span>
                </div>
                <div class="input-item">
                  <span class="input-label">pH值</span>
                  <span class="input-value">{{ envData.ph }}</span>
                  <span class="input-status optimal">●</span>
                </div>
                <div class="input-item">
                  <span class="input-label">密度</span>
                  <span class="input-value">{{ envData.density }}尾</span>
                  <span class="input-status optimal">●</span>
                </div>
              </div>
            </div>

            <div class="ai-recommendations">
              <div class="rec-list">
                <div v-for="rec in aiRecommendations" :key="rec.timeSlot" class="rec-item" :class="rec.timeSlot.includes('早') ? 'morning' : rec.timeSlot.includes('午') ? 'noon' : 'evening'">
                  <div class="rec-header">
                    <span class="rec-time">{{ rec.timeSlot }}</span>
                    <span class="rec-confidence">{{ rec.confidence }}%</span>
                  </div>
                  <div class="rec-detail">
                    <span class="detail-label">投喂量:</span>
                    <span class="detail-value highlight">{{ rec.amount }}kg</span>
                    <span class="detail-change" :class="rec.amountChange > 0 ? 'up' : 'down'">
                      {{ rec.amountChange > 0 ? '↑' : '↓' }}{{ Math.abs(rec.amountChange) }}%
                    </span>
                  </div>
                  <div class="rec-detail">
                    <span class="detail-label">饲料:</span>
                    <span class="detail-value">{{ rec.feedType }}</span>
                  </div>
                  <div class="rec-reason">
                    <el-icon><InfoFilled /></el-icon>
                    <span>{{ rec.reason.substring(0, 20) }}...</span>
                  </div>
                  <div class="rec-actions">
                    <el-button size="small" type="primary" @click="applyRecommendation(rec)">应用</el-button>
                  </div>
                </div>
              </div>
            </div>

            <div class="ai-effect-card">
              <div class="effect-grid">
                <div class="effect-item">
                  <div class="effect-value success">-{{ aiEffect.costReduction }}%</div>
                  <div class="effect-label">成本↓</div>
                </div>
                <div class="effect-item">
                  <div class="effect-value success">+{{ aiEffect.rateImprovement }}%</div>
                  <div class="effect-label">转化率↑</div>
                </div>
                <div class="effect-item">
                  <div class="effect-value success">-{{ aiEffect.wasteReduction }}%</div>
                  <div class="effect-label">浪费↓</div>
                </div>
                <div class="effect-item">
                  <div class="effect-value highlight">¥{{ aiEffect.totalSaving }}</div>
                  <div class="effect-label">节省</div>
                </div>
              </div>
            </div>
          </div>
        </div>

        <!-- 下方：投喂效果分析 (2份高度) -->
        <div class="tech-card effect-chart-card" style="height: 33.3%">
          <div class="card-header">
            <h3>📊 投喂效果分析</h3>
            <el-radio-group v-model="chartType" size="small">
              <el-radio-button label="conversion">转化率</el-radio-button>
              <el-radio-button label="cost">成本</el-radio-button>
              <el-radio-button label="compare">对比</el-radio-button>
            </el-radio-group>
          </div>
          <div class="card-body">
            <div ref="effectChartRef" class="effect-chart"></div>
          </div>
        </div>
      </div>

      <!-- 右侧列：库存管理 + 投喂记录 (上下比例 6:4) -->
      <div class="col-right">
        <!-- 上方：饲料库存管理 (6份高度) -->
        <div class="tech-card inventory-card" style="height: 60%">
          <div class="card-header">
            <h3>📦 饲料库存管理</h3>
            <el-button size="small" type="success" :icon="Plus" circle @click="addInventory"></el-button>
          </div>
          <div class="card-body">
            <div class="inventory-alerts" v-if="lowStockItems.length > 0">
              <div class="alert-list">
                <div v-for="item in lowStockItems.slice(0, 1)" :key="item.id" class="alert-item">
                  <span class="alert-name">{{ item.name }}</span>
                  <span class="alert-info">{{ item.remainingDays }}天</span>
                  <el-button size="small" type="warning" @click="quickReorder(item)">补货</el-button>
                </div>
              </div>
            </div>
            <div class="inventory-list">
              <div v-for="item in inventory.slice(0, 3)" :key="item.id" class="inventory-item" :class="{ warning: item.rate < 0.3 }">
                <div class="item-header">
                  <span class="item-name">{{ item.name }}</span>
                  <span class="item-rate" :class="getRateClass(item.rate)">{{ Math.round(item.rate * 100) }}%</span>
                </div>
                <el-progress :percentage="item.rate * 100" :stroke-width="6" :color="getProgressColor(item.rate)" :show-text="false" />
                <div class="item-info">
                  <span>{{ item.stock }}kg</span>
                  <span>{{ item.remainingDays }}天</span>
                </div>
              </div>
            </div>
            <div class="inventory-summary">
              <span>总库存 {{ totalStock }}kg</span>
              <span class="link" @click="showPurchasePlan">采购方案</span>
            </div>
          </div>
        </div>

    <!-- 投喂质量反馈 (40%) - 新模块 -->
  <div class="tech-card quality-feedback-card" style="height: 40%">
    <div class="card-header">
      <h3>📊 投喂质量反馈</h3>
      <el-tag size="small" type="warning">实时监控</el-tag>
    </div>
    <div class="card-body">
      <div class="quality-stats">
        <div class="quality-stat-item">
          <div class="stat-value success">98.5%</div>
          <div class="stat-label">摄食率</div>
        </div>
        <div class="quality-stat-item">
          <div class="stat-value warning">3.2%</div>
          <div class="stat-label">残饵率</div>
        </div>
        <div class="quality-stat-item">
          <div class="stat-value">2.5h</div>
          <div class="stat-label">消化时间</div>
        </div>
      </div>
      
      <div class="feedback-list">
        <div class="feedback-item normal">
          <div class="feedback-time">10:30</div>
          <div class="feedback-content">
            <span class="feedback-area">河源A区</span>
            <span class="feedback-desc">摄食活跃，5分钟吃完</span>
          </div>
          <div class="feedback-status success">良好</div>
        </div>
        <div class="feedback-item warning">
          <div class="feedback-time">09:15</div>
          <div class="feedback-content">
            <span class="feedback-area">佛山B区</span>
            <span class="feedback-desc">残饵较多，建议减量</span>
          </div>
          <div class="feedback-status warning">注意</div>
        </div>
        <div class="feedback-item abnormal">
          <div class="feedback-time">08:00</div>
          <div class="feedback-content">
            <span class="feedback-area">河源C区</span>
            <span class="feedback-desc">摄食不积极，检查水质</span>
          </div>
          <div class="feedback-status danger">异常</div>
        </div>
        <div class="feedback-item">
          <div class="feedback-time">昨天</div>
          <div class="feedback-content">
            <span class="feedback-area">肇庆A区</span>
            <span class="feedback-desc">消化良好，粪便成型</span>
          </div>
          <div class="feedback-status success">良好</div>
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
/* ===== 页面整体布局 ===== */
.page-container {
  height: 100vh;
  display: flex;
  flex-direction: column;
  background: linear-gradient(135deg, #0a1628 0%, #1a2a4a 50%, #0d1f3c 100%);
  padding: 12px;
  color: #e0e6ed;
  overflow: hidden;
}

/* ===== 头部样式 ===== */
.page-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 10px 14px;
  background: linear-gradient(135deg, rgba(26, 42, 74, 0.9) 0%, rgba(13, 31, 60, 0.95) 100%);
  border-radius: 10px;
  border: 1px solid rgba(64, 158, 255, 0.2);
  flex-shrink: 0;
  margin-bottom: 12px;
}

.header-content {
  display: flex;
  flex-direction: column;
  gap: 3px;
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

/* ===== 加大高度的指标卡片 ===== */
.stats-grid {
  display: grid;
  grid-template-columns: repeat(6, 1fr);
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
  min-height: 75px;
  transition: all 0.3s;
}

.stat-icon {
  font-size: 26px;
  width: 42px;
  height: 42px;
  display: flex;
  align-items: center;
  justify-content: center;
  background: rgba(64, 158, 255, 0.15);
  border-radius: 8px;
}

.stat-content {
  flex: 1;
}

.stat-value {
  font-size: 22px;
  font-weight: 700;
  color: #fff;
  line-height: 1.2;
  margin-bottom: 3px;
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
  background: rgba(245, 108, 108, 0.2);
  color: #f56c6c;
}

.ai-stat { border-left: 3px solid #67c23a; }
.feed-stat { border-left: 3px solid #409eff; }
.cost-stat { border-left: 3px solid #e6a23c; }
.efficiency-stat { border-left: 3px solid #9b59b6; }
.plan-stat { border-left: 3px solid #3498db; }
.alert-stat { border-left: 3px solid #606266; }
.alert-stat.warning { border-left: 3px solid #f56c6c; }

/* ===== 三列等宽布局 (1:1:1) ===== */
.three-col-layout {
  flex: 1;
  display: grid;
  grid-template-columns: 1fr 1fr 1fr;
  gap: 12px;
  min-height: 0;
  overflow: hidden;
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

/* ===== 卡片通用样式 ===== */
.tech-card {
  background: linear-gradient(135deg, rgba(26, 42, 74, 0.8) 0%, rgba(13, 31, 60, 0.9) 100%);
  border-radius: 8px;
  border: 1px solid rgba(64, 158, 255, 0.15);
  overflow: hidden;
  display: flex;
  flex-direction: column;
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
  display: flex;
  align-items: center;
  gap: 4px;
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
}

/* ===== 左侧：投喂计划列表 ===== */
.plan-list {
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.plan-item {
  display: flex;
  align-items: flex-start;
  gap: 8px;
  padding: 10px;
  background: rgba(10, 30, 60, 0.5);
  border-radius: 6px;
  border-left: 3px solid #409eff;
  transition: all 0.2s;
  cursor: pointer;
}

.plan-item:hover {
  background: rgba(10, 30, 60, 0.8);
}

.plan-item.selected {
  background: rgba(64, 158, 255, 0.15);
}

.plan-item.anomaly { border-left-color: #f56c6c; }
.plan-item.executing { border-left-color: #e6a23c; }
.plan-item.completed { border-left-color: #67c23a; }

.plan-checkbox {
  padding-top: 3px;
}

.plan-content {
  flex: 1;
  min-width: 0;
}

.plan-header {
  display: flex;
  align-items: center;
  gap: 8px;
  margin-bottom: 6px;
  flex-wrap: wrap;
}

.plan-name {
  font-size: 13px;
  font-weight: 600;
  color: #e0f7ff;
}

.plan-status {
  font-size: 9px;
  padding: 2px 8px;
  border-radius: 10px;
}

.plan-status.pending { background: rgba(144, 147, 153, 0.3); color: #909399; }
.plan-status.executing { background: rgba(230, 162, 60, 0.3); color: #e6a23c; }
.plan-status.completed { background: rgba(103, 194, 58, 0.3); color: #67c23a; }

.plan-anomaly {
  color: #f56c6c;
  cursor: pointer;
  font-size: 12px;
}

.plan-details {
  display: flex;
  gap: 10px;
  font-size: 11px;
  color: #a0d0ff;
  flex-wrap: wrap;
  margin-bottom: 6px;
}

.detail {
  display: flex;
  align-items: center;
  gap: 3px;
}

.detail.amount.warning { color: #f56c6c; }

.plan-progress {
  display: flex;
  align-items: center;
  gap: 8px;
}

.plan-progress :deep(.el-progress) {
  flex: 1;
}

.progress-text {
  font-size: 10px;
  color: #a0d0ff;
  min-width: 35px;
}

.plan-actions {
  display: flex;
  gap: 4px;
}

.plan-actions :deep(.el-button) {
  padding: 5px;
  width: 26px;
  height: 26px;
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
}

.selected-count {
  color: #00ffff;
  flex: 1;
}

/* ===== 左侧：投喂记录卡片 ===== */
.record-list {
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.record-item {
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 8px;
  background: rgba(10, 30, 60, 0.5);
  border-radius: 6px;
}

.record-item.anomaly { border-left: 3px solid #f56c6c; }

.record-time {
  font-size: 11px;
  color: #8a9bb5;
  min-width: 50px;
}

.record-content {
  flex: 1;
}

.record-area {
  font-size: 12px;
  color: #e0f7ff;
  margin-bottom: 3px;
  font-weight: 500;
}

.record-details {
  display: flex;
  gap: 8px;
  font-size: 10px;
  color: #a0d0ff;
}

.record-anomaly {
  color: #f56c6c;
}

.record-status {
  font-size: 14px;
}

.record-status.completed { color: #67c23a; }
.record-status.anomaly { color: #f56c6c; }

/* ===== 中间：AI建议卡片 ===== */
.ai-input-data {
  margin-bottom: 12px;
}

.input-grid {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 6px;
}

.input-item {
  background: rgba(10, 30, 60, 0.5);
  border-radius: 6px;
  padding: 8px 4px;
  text-align: center;
  position: relative;
}

.input-label {
  display: block;
  font-size: 10px;
  color: #8a9bb5;
  margin-bottom: 3px;
}

.input-value {
  display: block;
  font-size: 14px;
  font-weight: 600;
  color: #00ffff;
}

.input-status {
  position: absolute;
  top: 4px;
  right: 4px;
  font-size: 9px;
}

.input-status.optimal { color: #67c23a; }
.input-status.warning { color: #e6a23c; }

.ai-recommendations {
  margin-bottom: 12px;
}

.rec-list {
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.rec-item {
  background: rgba(10, 30, 60, 0.5);
  border-radius: 6px;
  padding: 8px;
  border-left: 3px solid #67c23a;
}

.rec-item.morning { border-left-color: #67c23a; }
.rec-item.noon { border-left-color: #e6a23c; }
.rec-item.evening { border-left-color: #409eff; }

.rec-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 6px;
}

.rec-time {
  font-size: 12px;
  font-weight: 600;
  color: #e0f7ff;
}

.rec-confidence {
  font-size: 10px;
  color: #67c23a;
  background: rgba(103, 194, 58, 0.15);
  padding: 2px 6px;
  border-radius: 10px;
}

.rec-detail {
  display: flex;
  align-items: center;
  gap: 6px;
  font-size: 11px;
  margin-bottom: 4px;
}

.detail-label {
  color: #8a9bb5;
  min-width: 45px;
}

.detail-value {
  color: #e0f7ff;
}

.detail-value.highlight {
  color: #00ffff;
  font-weight: 600;
}

.detail-change {
  font-size: 10px;
}

.detail-change.up { color: #67c23a; }
.detail-change.down { color: #f56c6c; }

.rec-reason {
  display: flex;
  align-items: center;
  gap: 5px;
  font-size: 10px;
  color: #8a9bb5;
  margin: 6px 0;
}

.rec-actions {
  display: flex;
  justify-content: flex-end;
}

.rec-actions :deep(.el-button) {
  padding: 3px 10px;
  height: 24px;
  font-size: 11px;
}

.ai-effect-card {
  background: rgba(103, 194, 58, 0.1);
  border-radius: 6px;
  padding: 8px;
}

.effect-grid {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 6px;
}

.effect-item {
  text-align: center;
}

.effect-value {
  font-size: 16px;
  font-weight: 700;
}

.effect-value.success { color: #67c23a; }
.effect-value.highlight { color: #00ffff; }

.effect-label {
  font-size: 9px;
  color: #8a9bb5;
}

/* ===== 中间：效果分析卡片 ===== */
.effect-chart {
  height: 100%;
  width: 100%;
  min-height: 80px;
}

/* ===== 右侧：库存管理卡片 ===== */
.inventory-alerts {
  margin-bottom: 10px;
  padding: 8px;
  background: rgba(245, 108, 108, 0.1);
  border-radius: 6px;
}

.alert-list {
  display: flex;
  flex-direction: column;
  gap: 6px;
}

.alert-item {
  display: flex;
  align-items: center;
  gap: 8px;
  font-size: 11px;
}

.alert-name {
  color: #e0f7ff;
  flex: 1;
}

.alert-info {
  color: #f56c6c;
  font-weight: 600;
}

.inventory-list {
  display: flex;
  flex-direction: column;
  gap: 10px;
  margin-bottom: 10px;
}

.inventory-item {
  padding: 8px;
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

.item-name {
  font-size: 12px;
  color: #e0f7ff;
  font-weight: 600;
}

.item-rate {
  font-size: 11px;
  font-weight: 600;
}

.item-rate.danger { color: #f56c6c; }
.item-rate.warning { color: #e6a23c; }
.item-rate.normal { color: #67c23a; }

.item-info {
  display: flex;
  gap: 12px;
  margin-top: 6px;
  font-size: 10px;
  color: #8a9bb5;
}

.inventory-summary {
  display: flex;
  justify-content: space-between;
  padding: 8px;
  background: rgba(10, 30, 60, 0.5);
  border-radius: 6px;
  font-size: 11px;
}

.inventory-summary .link {
  color: #409eff;
  cursor: pointer;
  font-weight: 600;
}

/* ===== 右侧：预览卡片 ===== */
.preview-list {
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.preview-item {
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 8px;
  background: rgba(10, 30, 60, 0.5);
  border-radius: 6px;
  cursor: pointer;
  transition: all 0.2s;
}

.preview-item:hover {
  background: rgba(64, 158, 255, 0.15);
}

.preview-item.purchase {
  border-left: 3px solid #409eff;
}

.preview-icon {
  font-size: 16px;
}

.preview-name {
  flex: 1;
  font-size: 11px;
  color: #e0f7ff;
}

.preview-value {
  font-size: 11px;
  font-weight: 600;
  color: #f56c6c;
}

.preview-item.purchase .preview-value {
  color: #409eff;
}

/* ===== 弹窗样式 (保留原有) ===== */
/* ... 原有的异常详情、采购方案等弹窗样式保持不变 ... */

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

:deep(.el-button--primary) {
  background: linear-gradient(135deg, #409eff, #337ecc);
  border-color: #409eff;
  font-size: 11px;
  padding: 5px 10px;
  height: 28px;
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

:deep(.el-progress__text) {
  color: #a0d0ff;
  font-size: 11px !important;
}

:deep(.el-radio-group--small .el-radio-button__inner) {
  padding: 5px 10px;
  font-size: 11px;
  height: 28px;
}

:deep(.el-checkbox__label) {
  color: #8a9bb5;
  font-size: 11px;
}

:deep(.el-checkbox__inner) {
  width: 14px;
  height: 14px;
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
  background: rgba(64, 158, 255, 0.3);
  border-radius: 4px;
}

::-webkit-scrollbar-thumb:hover {
  background: rgba(64, 158, 255, 0.5);
}

/* ===== 响应式 ===== */
@media (max-width: 1400px) {
  .stats-grid {
    grid-template-columns: repeat(3, 1fr);
  }
  
  .three-col-layout {
    grid-template-columns: 1fr 1fr 1fr;
  }
  
  .input-grid {
    grid-template-columns: repeat(2, 1fr);
  }
  
  .effect-grid {
    grid-template-columns: repeat(2, 1fr);
  }
}

@media (max-width: 1200px) {
  .three-col-layout {
    grid-template-columns: 1fr;
    overflow-y: auto;
    gap: 12px;
  }
  
  .col-left,
  .col-center,
  .col-right {
    height: auto;
    min-height: 450px;
  }
  
  .col-center {
    order: -1;
  }
}
/* 计划区域显示 */
.plan-area {
  display: flex;
  align-items: center;
  gap: 4px;
  font-size: 10px;
  color: #8a9bb5;
  margin-top: 4px;
}

/* 投喂记录筛选 */
.record-card .card-actions {
  display: flex;
  gap: 6px;
  align-items: center;
}

.record-card .record-list {
  display: flex;
  flex-direction: column;
  gap: 6px;
}

.record-card .record-item {
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 6px 8px;
  background: rgba(10, 30, 60, 0.5);
  border-radius: 6px;
  transition: all 0.2s;
}

.record-card .record-item:hover {
  background: rgba(64, 158, 255, 0.1);
}

.record-card .record-item.anomaly {
  border-left: 3px solid #f56c6c;
}

.record-card .record-time {
  font-size: 11px;
  color: #8a9bb5;
  min-width: 55px;
}

.record-card .record-content {
  flex: 1;
  min-width: 0;
}

.record-card .record-area {
  font-size: 12px;
  color: #e0f7ff;
  font-weight: 500;
  margin-bottom: 2px;
}

.record-card .record-details {
  display: flex;
  gap: 8px;
  font-size: 10px;
  color: #a0d0ff;
}

.record-card .record-amount {
  font-weight: 600;
  color: #00ffff;
}

.record-card .record-status {
  font-size: 14px;
}

.record-card .record-status.completed { color: #67c23a; }
.record-card .record-status.anomaly { color: #f56c6c; }

/* ===== 投喂质量反馈卡片 ===== */
.quality-feedback-card .quality-stats {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 8px;
  margin-bottom: 12px;
  padding-bottom: 8px;
  border-bottom: 1px solid rgba(64, 158, 255, 0.1);
}

.quality-stat-item {
  text-align: center;
}

.quality-stat-item .stat-value {
  font-size: 16px;
  font-weight: 700;
  line-height: 1.2;
  margin-bottom: 2px;
}

.quality-stat-item .stat-value.success {
  color: #67c23a;
}

.quality-stat-item .stat-value.warning {
  color: #e6a23c;
}

.quality-stat-item .stat-label {
  font-size: 9px;
  color: #8a9bb5;
}

.feedback-list {
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.feedback-item {
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 6px 8px;
  background: rgba(10, 30, 60, 0.4);
  border-radius: 6px;
  transition: all 0.2s;
}

.feedback-item:hover {
  background: rgba(64, 158, 255, 0.1);
}

.feedback-item.normal {
  border-left: 2px solid #67c23a;
}

.feedback-item.warning {
  border-left: 2px solid #e6a23c;
}

.feedback-item.abnormal {
  border-left: 2px solid #f56c6c;
}

.feedback-time {
  font-size: 10px;
  color: #8a9bb5;
  min-width: 45px;
}

.feedback-content {
  flex: 1;
  min-width: 0;
}

.feedback-area {
  font-size: 11px;
  font-weight: 600;
  color: #e0f7ff;
  margin-right: 6px;
}

.feedback-desc {
  font-size: 10px;
  color: #a0d0ff;
}

.feedback-status {
  font-size: 9px;
  padding: 2px 6px;
  border-radius: 10px;
  white-space: nowrap;
}

.feedback-status.success {
  background: rgba(103, 194, 58, 0.15);
  color: #67c23a;
}

.feedback-status.warning {
  background: rgba(230, 162, 60, 0.15);
  color: #e6a23c;
}

.feedback-status.danger {
  background: rgba(245, 108, 108, 0.15);
  color: #f56c6c;
}
</style>
