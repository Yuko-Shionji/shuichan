<!-- src/views/precision-breeding/SmartFeeding.vue -->
<template>
  <div class="page-container">
    <!-- 页面标题 -->
    <div class="page-header">
      <div class="header-content">
        <h1 class="page-title">智能投喂管理</h1>
        <p class="page-subtitle">基于AI算法的精准投喂，优化饲料利用率，降低养殖成本</p>
      </div>
      <div class="header-actions">
        <el-button type="primary" :icon="Plus" @click="addFeedingPlan">新增计划</el-button>
        <el-button type="success" :icon="Download" @click="exportRecords">导出记录</el-button>
        <el-button type="warning" :icon="Setting" @click="showSettings">投喂设置</el-button>
        <el-button type="info" :icon="Refresh" @click="refreshData">刷新</el-button>
      </div>
    </div>

    <!-- 投喂统计 -->
    <div class="stats-grid">
      <div class="stat-item feeding-stat">
        <div class="stat-icon">🍽️</div>
        <div class="stat-value">328 kg</div>
        <div class="stat-label">今日投喂量</div>
        <div class="stat-trend positive">+12%</div>
      </div>
      <div class="stat-item feeding-stat">
        <div class="stat-icon">📅</div>
        <div class="stat-value">15</div>
        <div class="stat-label">执行中计划</div>
        <div class="stat-trend positive">+3</div>
      </div>
      <div class="stat-item feeding-stat">
        <div class="stat-icon">💰</div>
        <div class="stat-value">¥8,250</div>
        <div class="stat-label">饲料成本</div>
        <div class="stat-trend negative">-5.2%</div>
      </div>
      <div class="stat-item feeding-stat">
        <div class="stat-icon">📈</div>
        <div class="stat-value">92.3%</div>
        <div class="stat-label">投喂效率</div>
        <div class="stat-trend positive">+2.1%</div>
      </div>
    </div>

    <!-- 主要内容区域 -->
    <div class="content-grid feeding-grid">
      <!-- 投喂计划管理 -->
      <div class="left-column">
        <div class="tech-card">
          <div class="card-header">
            <h3>智能投喂计划</h3>
            <div class="card-actions">
              <el-input v-model="planSearch" placeholder="搜索计划..." size="small" style="width: 180px;" clearable>
                <template #prefix>
                  <el-icon><Search /></el-icon>
                </template>
              </el-input>
              <el-button type="text" :icon="Filter" @click="showFilters">筛选</el-button>
            </div>
          </div>
          <div class="card-body">
            <div class="plan-table">
              <el-table :data="filteredPlans" class="data-table" style="width: 100%" stripe>
                <el-table-column type="selection" width="55" />
                <el-table-column prop="name" label="计划名称" width="150">
                  <template #default="scope">
                    <div class="plan-name">
                      <div class="name-text">{{ scope.row.name }}</div>
                      <div class="name-type">{{ scope.row.type }}</div>
                    </div>
                  </template>
                </el-table-column>
                <el-table-column prop="time" label="投喂时间" width="120" />
                <el-table-column prop="feedType" label="饲料类型" width="120">
                  <template #default="scope">
                    <el-tag :type="getFeedTypeTag(scope.row.feedType)" size="small">
                      {{ scope.row.feedType }}
                    </el-tag>
                  </template>
                </el-table-column>
                <el-table-column prop="amount" label="投喂量(kg)" width="100">
                  <template #default="scope">
                    <div class="amount-display" :class="getAmountClass(scope.row.amount)">
                      {{ scope.row.amount }}
                    </div>
                  </template>
                </el-table-column>
                <el-table-column prop="pond" label="养殖区域" width="120" />
                <el-table-column prop="status" label="执行状态" width="100">
                  <template #default="scope">
                    <el-tag :type="getStatusTag(scope.row.status)" size="small">
                      {{ scope.row.status }}
                    </el-tag>
                  </template>
                </el-table-column>
                <el-table-column label="操作" width="150" fixed="right">
                  <template #default="scope">
                    <el-button size="small" @click="editPlan(scope.row)">编辑</el-button>
                    <el-button size="small" type="primary" @click="executePlan(scope.row)">执行</el-button>
                    <el-button size="small" type="danger" @click="deletePlan(scope.row)">删除</el-button>
                  </template>
                </el-table-column>
              </el-table>
            </div>

            <div class="plan-actions">
              <el-button type="primary" :icon="VideoPlay" @click="batchExecute">批量执行</el-button>
              <el-button type="success" :icon="Check" @click="batchComplete">批量完成</el-button>
              <el-button type="warning" :icon="Clock" @click="batchDelay">批量延迟</el-button>
              <el-button type="danger" :icon="Delete" @click="batchDelete">批量删除</el-button>
            </div>
          </div>
        </div>

        <!-- 投喂记录 -->
        <div class="tech-card">
          <div class="card-header">
            <h3>近期投喂记录</h3>
            <div class="card-actions">
              <el-date-picker
                  v-model="recordDate"
                  type="daterange"
                  range-separator="至"
                  start-placeholder="开始日期"
                  end-placeholder="结束日期"
                  size="small"
                  style="width: 240px;"
              />
            </div>
          </div>
          <div class="card-body">
            <div class="record-timeline">
              <div v-for="record in recentRecords" :key="record.id" class="timeline-item">
                <div class="timeline-time">{{ record.time }}</div>
                <div class="timeline-content">
                  <div class="content-header">
                    <div class="record-location">{{ record.location }}</div>
                    <div class="record-status" :class="record.status">{{ record.status }}</div>
                  </div>
                  <div class="content-details">
                    <div class="detail-item">
                      <span class="detail-label">饲料类型:</span>
                      <span class="detail-value">{{ record.feedType }}</span>
                    </div>
                    <div class="detail-item">
                      <span class="detail-label">投喂量:</span>
                      <span class="detail-value">{{ record.amount }}kg</span>
                    </div>
                    <div class="detail-item">
                      <span class="detail-label">操作员:</span>
                      <span class="detail-value">{{ record.operator }}</span>
                    </div>
                  </div>
                </div>
              </div>
            </div>
          </div>
        </div>
      </div>

      <!-- 右侧信息面板 -->
      <div class="right-column">
        <!-- 饲料库存管理 -->
        <div class="tech-card">
          <div class="card-header">
            <h3>饲料库存管理</h3>
            <div class="card-actions">
              <el-button type="success" size="small" :icon="Plus" @click="addInventory">补充库存</el-button>
            </div>
          </div>
          <div class="card-body">
            <div class="inventory-list">
              <div v-for="item in inventory" :key="item.id" class="inventory-item" :class="getInventoryClass(item.rate)">
                <div class="item-header">
                  <div class="item-name">{{ item.name }}</div>
                  <div class="item-rate">{{ Math.round(item.rate * 100) }}%</div>
                </div>
                <div class="item-progress">
                  <el-progress :percentage="item.rate * 100" :status="getProgressStatus(item.rate)" />
                </div>
                <div class="item-details">
                  <div class="detail">
                    <span class="label">库存:</span>
                    <span class="value">{{ item.stock }} kg</span>
                  </div>
                  <div class="detail">
                    <span class="label">日均消耗:</span>
                    <span class="value">{{ item.dailyUse }} kg</span>
                  </div>
                  <div class="detail">
                    <span class="label">预计可用:</span>
                    <span class="value">{{ item.remainingDays }} 天</span>
                  </div>
                </div>
                <div class="item-actions">
                  <el-button size="small" @click="viewInventory(item)">详情</el-button>
                  <el-button size="small" type="primary" @click="reorderInventory(item)">补货</el-button>
                </div>
              </div>
            </div>

            <div class="inventory-summary">
              <div class="summary-item">
                <div class="summary-label">总库存量</div>
                <div class="summary-value">2,420 kg</div>
              </div>
              <div class="summary-item">
                <div class="summary-label">总价值</div>
                <div class="summary-value">¥42,800</div>
              </div>
              <div class="summary-item">
                <div class="summary-label">短缺预警</div>
                <div class="summary-value danger">2 种</div>
              </div>
            </div>
          </div>
        </div>

        <!-- 投喂分析 -->
        <div class="tech-card">
          <div class="card-header">
            <h3>投喂效果分析</h3>
            <div class="card-actions">
              <el-select v-model="analysisPeriod" size="small" style="width: 120px;">
                <el-option label="本周" value="week" />
                <el-option label="本月" value="month" />
                <el-option label="本季" value="season" />
              </el-select>
            </div>
          </div>
          <div class="card-body">
            <div class="analysis-container">
              <div class="analysis-item">
                <div class="analysis-title">饲料转化率</div>
                <div class="analysis-value success">1.85</div>
                <div class="analysis-trend positive">+0.12</div>
              </div>
              <div class="analysis-item">
                <div class="analysis-title">生长速度</div>
                <div class="analysis-value">2.3 cm/周</div>
                <div class="analysis-trend positive">+0.4</div>
              </div>
              <div class="analysis-item">
                <div class="analysis-title">饲料成本占比</div>
                <div class="analysis-value">62.5%</div>
                <div class="analysis-trend negative">-3.2%</div>
              </div>
              <div class="analysis-item">
                <div class="analysis-title">浪费率</div>
                <div class="analysis-value warning">8.7%</div>
                <div class="analysis-trend negative">-1.5%</div>
              </div>
            </div>

            <div class="analysis-chart">
              <div class="chart-title">投喂趋势分析</div>
              <div class="chart-bars">
                <div v-for="day in weeklyData" :key="day.day" class="bar-container">
                  <div class="bar-label">{{ day.day }}</div>
                  <div class="bar-track">
                    <div class="bar-value" :style="{ height: `${day.value * 2}px` }"></div>
                  </div>
                  <div class="bar-amount">{{ day.amount }}kg</div>
                </div>
              </div>
            </div>
          </div>
        </div>

        <!-- AI建议 -->
        <div class="tech-card">
          <div class="card-header">
            <h3>AI投喂建议</h3>
            <div class="card-actions">
              <el-button type="text" :icon="Refresh" @click="refreshAI">刷新建议</el-button>
            </div>
          </div>
          <div class="card-body">
            <div class="ai-suggestion">
              <div class="suggestion-header">
                <div class="suggestion-title">📊 基于数据分析建议</div>
                <div class="suggestion-time">生成于 {{ aiTime }}</div>
              </div>

              <div class="suggestion-content">
                <div class="suggestion-item">
                  <div class="item-icon">🌡️</div>
                  <div class="item-content">
                    <div class="item-title">水温调整建议</div>
                    <div class="item-desc">当前水温24.5°C，建议减少早间投喂量5%，增加午后投喂</div>
                  </div>
                </div>

                <div class="suggestion-item">
                  <div class="item-icon">💨</div>
                  <div class="item-content">
                    <div class="item-title">溶解氧优化</div>
                    <div class="item-desc">溶解氧6.8mg/L，建议使用高氧饲料，减少投喂间隔</div>
                  </div>
                </div>

                <div class="suggestion-item">
                  <div class="item-icon">🔄</div>
                  <div class="item-content">
                    <div class="item-title">饲料配比调整</div>
                    <div class="item-desc">建议将A型饲料比例从60%调整到55%，增加B型饲料比例</div>
                  </div>
                </div>
              </div>

              <div class="suggestion-actions">
                <el-button type="primary" size="small" @click="applySuggestion">应用建议</el-button>
                <el-button size="small" @click="viewDetails">查看详情</el-button>
              </div>
            </div>
          </div>
        </div>
      </div>
    </div>

    <!-- 投喂设置面板 -->
    <div class="control-panel feeding-controls">
      <div class="panel-title">智能投喂设置</div>
      <div class="panel-controls">
        <div class="control-group">
          <div class="control-label">自动投喂</div>
          <el-switch v-model="autoFeeding" active-text="开启" inactive-text="关闭" />
        </div>

        <div class="control-group">
          <div class="control-label">AI优化</div>
          <el-switch v-model="aiOptimization" active-text="开启" inactive-text="关闭" />
        </div>

        <div class="control-group">
          <div class="control-label">投喂策略</div>
          <el-select v-model="feedingStrategy" size="small" style="width: 160px;">
            <el-option label="标准策略" value="standard" />
            <el-option label="节能策略" value="economy" />
            <el-option label="快速生长策略" value="fast" />
            <el-option label="自定义策略" value="custom" />
          </el-select>
        </div>

        <div class="control-group">
          <div class="control-label">预警阈值</div>
          <el-slider v-model="warningThreshold" :min="0" :max="100" :step="5" show-input />
        </div>

        <el-button type="primary" :icon="Setting" @click="saveSettings">保存设置</el-button>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import {
  Plus, Download, Setting, Refresh, Search, Filter,
  VideoPlay, Check, Clock, Delete
} from '@element-plus/icons-vue'
import { ElMessage, ElMessageBox } from 'element-plus'

// 数据
const planSearch = ref('')
const recordDate = ref([])
const analysisPeriod = ref('week')
const autoFeeding = ref(true)
const aiOptimization = ref(true)
const feedingStrategy = ref('standard')
const warningThreshold = ref(70)
const aiTime = ref('')

// 投喂计划
const feedingPlans = reactive([
<<<<<<< HEAD
  { id: 1, name: '早间投喂', type: '日常', time: '08:00', feedType: '加州鲈专用饲料', amount: 120, pond: '太二河源东源工厂化基地', status: '已执行' },
  { id: 2, name: '午间投喂', type: '日常', time: '12:30', feedType: '加州鲈幼鱼饲料', amount: 85, pond: '太二佛山土塘养殖基地', status: '执行中' },
  { id: 3, name: '傍晚投喂', type: '日常', time: '17:00', feedType: '加州鲈成鱼饲料', amount: 110, pond: '太二河源东源工厂化基地', status: '待执行' },
  { id: 4, name: '营养补充', type: '特殊', time: '14:00', feedType: '加州鲈营养剂', amount: 25, pond: '太二河源东源工厂化基地', status: '已执行' },
  { id: 5, name: '夜间投喂', type: '实验', time: '21:00', feedType: '加州鲈专用饲料', amount: 65, pond: '太二佛山土塘养殖基地', status: '待执行' },
  { id: 6, name: '自动投喂', type: '智能', time: '自动', feedType: '加州鲈混合饲料', amount: 95, pond: '太二河源东源工厂化基地', status: '执行中' }
=======
  { id: 1, name: '早间投喂', type: '日常', time: '08:00', feedType: 'A型饲料', amount: 120, pond: '霞浦三号网箱', status: '已执行' },
  { id: 2, name: '午间投喂', type: '日常', time: '12:30', feedType: 'B型饲料', amount: 85, pond: '蕉城五号池塘', status: '执行中' },
  { id: 3, name: '傍晚投喂', type: '日常', time: '17:00', feedType: 'C型饲料', amount: 110, pond: '福鼎一号海域', status: '待执行' },
  { id: 4, name: '营养补充', type: '特殊', time: '14:00', feedType: '营养剂', amount: 25, pond: '霞浦三号网箱', status: '已执行' },
  { id: 5, name: '夜间投喂', type: '实验', time: '21:00', feedType: 'A型饲料', amount: 65, pond: '蕉城五号池塘', status: '待执行' },
  { id: 6, name: '自动投喂', type: '智能', time: '自动', feedType: '混合饲料', amount: 95, pond: '福安三号网箱', status: '执行中' }
>>>>>>> 14f98122adc0e36a1614231645ab1e38410aaff0
])

// 投喂记录
const recentRecords = reactive([
<<<<<<< HEAD
  { id: 1, time: '今天 08:00', location: '太二河源东源工厂化基地', feedType: '加州鲈专用饲料', amount: 120, operator: '太二技术员', status: '已完成' },
  { id: 2, time: '今天 07:30', location: '太二佛山土塘养殖基地', feedType: '加州鲈幼鱼饲料', amount: 85, operator: '太二技术员', status: '进行中' },
  { id: 3, time: '昨天 17:00', location: '太二河源东源工厂化基地', feedType: '加州鲈成鱼饲料', amount: 110, operator: '太二技术员', status: '已完成' },
  { id: 4, time: '昨天 12:30', location: '太二河源东源工厂化基地', feedType: '加州鲈混合饲料', amount: 95, operator: '太二技术员', status: '已完成' },
  { id: 5, time: '昨天 08:00', location: '太二佛山土塘养殖基地', feedType: '加州鲈专用饲料', amount: 120, operator: '太二技术员', status: '已完成' }
=======
  { id: 1, time: '今天 08:00', location: '霞浦三号网箱', feedType: 'A型饲料', amount: 120, operator: '张三', status: '已完成' },
  { id: 2, time: '今天 07:30', location: '蕉城五号池塘', feedType: 'B型饲料', amount: 85, operator: '李四', status: '进行中' },
  { id: 3, time: '昨天 17:00', location: '福鼎一号海域', feedType: 'C型饲料', amount: 110, operator: '王五', status: '已完成' },
  { id: 4, time: '昨天 12:30', location: '霞浦三号网箱', feedType: '混合饲料', amount: 95, operator: '张三', status: '已完成' },
  { id: 5, time: '昨天 08:00', location: '蕉城五号池塘', feedType: 'A型饲料', amount: 120, operator: '李四', status: '已完成' }
>>>>>>> 14f98122adc0e36a1614231645ab1e38410aaff0
])

// 库存数据
const inventory = reactive([
<<<<<<< HEAD
  { id: 1, name: '加州鲈专用饲料', stock: 1240, dailyUse: 85, remainingDays: 14, rate: 0.35 },
  { id: 2, name: '加州鲈幼鱼饲料', stock: 860, dailyUse: 45, remainingDays: 19, rate: 0.65 },
  { id: 3, name: '加州鲈成鱼饲料', stock: 320, dailyUse: 25, remainingDays: 12, rate: 0.15 },
  { id: 4, name: '加州鲈营养剂', stock: 120, dailyUse: 8, remainingDays: 15, rate: 0.45 },
  { id: 5, name: '加州鲈混合饲料', stock: 550, dailyUse: 35, remainingDays: 15, rate: 0.55 }
=======
  { id: 1, name: 'A型饲料', stock: 1240, dailyUse: 85, remainingDays: 14, rate: 0.35 },
  { id: 2, name: 'B型饲料', stock: 860, dailyUse: 45, remainingDays: 19, rate: 0.65 },
  { id: 3, name: 'C型饲料', stock: 320, dailyUse: 25, remainingDays: 12, rate: 0.15 },
  { id: 4, name: '营养剂', stock: 120, dailyUse: 8, remainingDays: 15, rate: 0.45 },
  { id: 5, name: '混合饲料', stock: 550, dailyUse: 35, remainingDays: 15, rate: 0.55 }
>>>>>>> 14f98122adc0e36a1614231645ab1e38410aaff0
])

// 周数据
const weeklyData = reactive([
  { day: '周一', amount: 320, value: 80 },
  { day: '周二', amount: 280, value: 70 },
  { day: '周三', amount: 350, value: 88 },
  { day: '周四', amount: 310, value: 78 },
  { day: '周五', amount: 330, value: 83 },
  { day: '周六', amount: 290, value: 73 },
  { day: '周日', amount: 250, value: 63 }
])

// 计算属性
const filteredPlans = computed(() => {
  if (!planSearch.value) return feedingPlans
  return feedingPlans.filter(plan =>
      plan.name.toLowerCase().includes(planSearch.value.toLowerCase()) ||
      plan.pond.toLowerCase().includes(planSearch.value.toLowerCase()) ||
      plan.feedType.toLowerCase().includes(planSearch.value.toLowerCase())
  )
})

// 方法
const getFeedTypeTag = (type) => {
  const typeMap = {
    'A型饲料': 'primary',
    'B型饲料': 'success',
    'C型饲料': 'warning',
    '营养剂': 'info',
    '混合饲料': 'default'
  }
  return typeMap[type] || 'default'
}

const getAmountClass = (amount) => {
  if (amount >= 100) return 'large'
  if (amount >= 50) return 'medium'
  return 'small'
}

const getStatusTag = (status) => {
  const statusMap = {
    '待执行': 'info',
    '执行中': 'warning',
    '已执行': 'success',
    '已取消': 'danger'
  }
  return statusMap[status] || 'default'
}

const getInventoryClass = (rate) => {
  if (rate < 0.2) return 'danger'
  if (rate < 0.4) return 'warning'
  return 'normal'
}

const getProgressStatus = (rate) => {
  if (rate < 0.2) return 'exception'
  if (rate < 0.4) return 'warning'
  return 'success'
}

// 事件处理
const addFeedingPlan = () => {
  ElMessageBox.prompt('请输入新计划名称', '新增投喂计划', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
  }).then(({ value }) => {
    if (value) {
      ElMessage.success(`计划"${value}"已创建`)
    }
  })
}

const exportRecords = () => {
  ElMessage.success('投喂记录导出成功')
}

const showSettings = () => {
  ElMessage.info('投喂设置页面开发中...')
}

const refreshData = () => {
  ElMessage.success('投喂数据已刷新')
  updateAITime()
}

const showFilters = () => {
  ElMessage.info('筛选功能开发中...')
}

const editPlan = (plan) => {
  ElMessage.info(`编辑计划: ${plan.name}`)
}

const executePlan = (plan) => {
  ElMessage.success(`开始执行计划: ${plan.name}`)
}

const deletePlan = (plan) => {
  ElMessageBox.confirm(`确定删除计划"${plan.name}"吗？`, '确认删除', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning',
  }).then(() => {
    ElMessage.success(`计划"${plan.name}"已删除`)
  })
}

const batchExecute = () => {
  ElMessage.success('批量执行计划')
}

const batchComplete = () => {
  ElMessage.success('批量完成计划')
}

const batchDelay = () => {
  ElMessage.info('批量延迟功能开发中...')
}

const batchDelete = () => {
  ElMessageBox.confirm('确定删除选中的计划吗？', '批量删除', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning',
  }).then(() => {
    ElMessage.success('选中计划已删除')
  })
}

const addInventory = () => {
  ElMessage.info('补充库存功能开发中...')
}

const viewInventory = (item) => {
  ElMessage.info(`查看${item.name}库存详情`)
}

const reorderInventory = (item) => {
  ElMessage.success(`已为${item.name}提交补货申请`)
}

const refreshAI = () => {
  ElMessage.success('AI建议已刷新')
  updateAITime()
}

const applySuggestion = () => {
  ElMessage.success('AI投喂建议已应用')
}

const viewDetails = () => {
  ElMessage.info('查看AI建议详情')
}

const saveSettings = () => {
  ElMessage.success('投喂设置已保存')
}

const updateAITime = () => {
  const now = new Date()
  aiTime.value = now.toLocaleString('zh-CN', {
    month: '2-digit',
    day: '2-digit',
    hour: '2-digit',
    minute: '2-digit'
  })
}

onMounted(() => {
  updateAITime()
})
</script>

<style scoped>
@import '@/styles/page-styles.scss';

/* 投喂统计卡片 */
.feeding-stat {
  background: linear-gradient(135deg, rgba(100, 200, 100, 0.25), rgba(50, 150, 50, 0.35));
}

/* 布局调整 */
.feeding-grid {
  display: grid;
  grid-template-columns: 2fr 1fr;
  gap: 20px;
  margin-bottom: 20px;
}

/* 计划表格样式 */
.plan-name {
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

.amount-display {
  font-weight: 600;
  text-align: center;
}

.amount-display.large {
  color: #ff4d4f;
}

.amount-display.medium {
  color: #ffaa00;
}

.amount-display.small {
  color: #00ff88;
}

.plan-actions {
  display: flex;
  gap: 10px;
  margin-top: 20px;
  flex-wrap: wrap;
}

/* 时间线样式 */
.record-timeline {
  max-height: 300px;
  overflow-y: auto;
}

.timeline-item {
  display: flex;
  gap: 15px;
  padding: 15px;
  border-bottom: 1px solid rgba(0, 150, 255, 0.1);
  transition: all 0.3s;
}

.timeline-item:hover {
  background: rgba(0, 168, 232, 0.1);
}

.timeline-time {
  color: #00ffff;
  font-size: 12px;
  font-weight: 600;
  min-width: 80px;
}

.timeline-content {
  flex: 1;
}

.content-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 8px;
}

.record-location {
  color: #e0f7ff;
  font-size: 14px;
  font-weight: 600;
}

.record-status {
  font-size: 11px;
  padding: 2px 8px;
  border-radius: 3px;
  font-weight: 600;
}

.record-status.已完成 {
  background: rgba(0, 255, 136, 0.2);
  color: #00ff88;
}

.record-status.进行中 {
  background: rgba(255, 170, 0, 0.2);
  color: #ffaa00;
}

.content-details {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(120px, 1fr));
  gap: 10px;
}

.detail-item {
  display: flex;
  justify-content: space-between;
}

.detail-label {
  color: rgba(160, 208, 255, 0.6);
  font-size: 12px;
}

.detail-value {
  color: #a0d0ff;
  font-size: 12px;
  font-weight: 600;
}

/* 库存管理 */
.inventory-list {
  display: flex;
  flex-direction: column;
  gap: 15px;
  margin-bottom: 20px;
}

.inventory-item {
  background: rgba(0, 30, 60, 0.4);
  border: 1px solid rgba(0, 150, 255, 0.2);
  border-radius: 8px;
  padding: 15px;
  transition: all 0.3s;
}

.inventory-item:hover {
  transform: translateY(-2px);
  border-color: rgba(0, 200, 255, 0.4);
}

.inventory-item.normal {
  border-left: 3px solid #00ff88;
}

.inventory-item.warning {
  border-left: 3px solid #ffaa00;
}

.inventory-item.danger {
  border-left: 3px solid #ff4d4f;
}

.item-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 10px;
}

.item-name {
  color: #e0f7ff;
  font-size: 14px;
  font-weight: 600;
}

.item-rate {
  color: #00ffff;
  font-size: 16px;
  font-weight: 700;
}

.item-progress {
  margin-bottom: 10px;
}

.item-details {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 10px;
  margin-bottom: 10px;
}

.item-details .detail {
  display: flex;
  flex-direction: column;
  align-items: center;
}

.item-details .label {
  color: rgba(160, 208, 255, 0.6);
  font-size: 11px;
  margin-bottom: 2px;
}

.item-details .value {
  color: #a0d0ff;
  font-size: 12px;
  font-weight: 600;
}

.item-actions {
  display: flex;
  gap: 10px;
  justify-content: center;
}

.inventory-summary {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 15px;
  background: rgba(0, 40, 80, 0.4);
  border-radius: 8px;
  padding: 15px;
}

.summary-item {
  text-align: center;
}

.summary-label {
  color: rgba(160, 208, 255, 0.8);
  font-size: 12px;
  margin-bottom: 5px;
}

.summary-value {
  color: #00ffff;
  font-size: 18px;
  font-weight: 700;
}

.summary-value.danger {
  color: #ff4d4f;
}

/* 分析容器 */
.analysis-container {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 15px;
  margin-bottom: 20px;
}

.analysis-item {
  background: rgba(0, 40, 80, 0.4);
  border: 1px solid rgba(0, 150, 255, 0.2);
  border-radius: 8px;
  padding: 15px;
  text-align: center;
  position: relative;
}

.analysis-title {
  color: rgba(160, 208, 255, 0.8);
  font-size: 12px;
  margin-bottom: 8px;
}

.analysis-value {
  color: #00ffff;
  font-size: 20px;
  font-weight: 700;
  margin-bottom: 5px;
}

.analysis-value.success {
  color: #00ff88;
}

.analysis-value.warning {
  color: #ffaa00;
}

.analysis-trend {
  position: absolute;
  top: 10px;
  right: 10px;
  font-size: 11px;
  font-weight: 600;
  padding: 2px 6px;
  border-radius: 3px;
}

.analysis-trend.positive {
  background: rgba(0, 255, 136, 0.2);
  color: #00ff88;
}

.analysis-trend.negative {
  background: rgba(255, 77, 79, 0.2);
  color: #ff4d4f;
}

/* 分析图表 */
.analysis-chart {
  background: linear-gradient(135deg, rgba(0, 50, 100, 0.3), rgba(0, 30, 60, 0.5));
  border-radius: 8px;
  padding: 20px;
}

.chart-title {
  color: #e0f7ff;
  font-size: 14px;
  font-weight: 600;
  margin-bottom: 20px;
  text-align: center;
}

.chart-bars {
  display: flex;
  justify-content: space-around;
  align-items: flex-end;
  height: 100px;
}

.bar-container {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 8px;
}

.bar-label {
  color: rgba(160, 208, 255, 0.8);
  font-size: 11px;
}

.bar-track {
  width: 20px;
  height: 80px;
  background: rgba(0, 150, 255, 0.2);
  border-radius: 10px;
  position: relative;
  overflow: hidden;
}

.bar-value {
  width: 100%;
  background: linear-gradient(to top, #00a8e8, #00ffff);
  position: absolute;
  bottom: 0;
  border-radius: 10px;
  transition: height 0.5s ease;
}

.bar-amount {
  color: #00ffff;
  font-size: 10px;
  font-weight: 600;
}

/* AI建议 */
.ai-suggestion {
  background: linear-gradient(135deg, rgba(0, 100, 200, 0.25), rgba(0, 50, 150, 0.35));
  border-radius: 12px;
  padding: 20px;
  border: 1px solid rgba(0, 200, 255, 0.3);
}

.suggestion-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
  padding-bottom: 15px;
  border-bottom: 1px solid rgba(0, 150, 255, 0.2);
}

.suggestion-title {
  color: #00ffff;
  font-size: 16px;
  font-weight: 600;
}

.suggestion-time {
  color: rgba(160, 208, 255, 0.7);
  font-size: 11px;
  background: rgba(0, 40, 80, 0.5);
  padding: 4px 8px;
  border-radius: 4px;
}

.suggestion-content {
  display: flex;
  flex-direction: column;
  gap: 15px;
  margin-bottom: 20px;
}

.suggestion-item {
  display: flex;
  gap: 15px;
  align-items: flex-start;
}

.item-icon {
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

.item-content {
  flex: 1;
}

.item-title {
  color: #e0f7ff;
  font-size: 14px;
  font-weight: 600;
  margin-bottom: 4px;
}

.item-desc {
  color: rgba(160, 208, 255, 0.8);
  font-size: 12px;
  line-height: 1.5;
}

.suggestion-actions {
  display: flex;
  gap: 10px;
  justify-content: center;
}

/* 控制面板 */
.feeding-controls .panel-controls {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(200px, 1fr));
  gap: 20px;
  align-items: center;
}

/* 响应式调整 */
@media (max-width: 1200px) {
  .feeding-grid {
    grid-template-columns: 1fr;
  }

  .analysis-container {
    grid-template-columns: repeat(4, 1fr);
  }
}

@media (max-width: 768px) {
  .plan-actions {
    flex-direction: column;
  }

  .analysis-container {
    grid-template-columns: repeat(2, 1fr);
  }

  .inventory-summary {
    grid-template-columns: 1fr;
  }

  .feeding-controls .panel-controls {
    grid-template-columns: 1fr;
  }
}
</style>