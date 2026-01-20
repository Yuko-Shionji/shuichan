<!-- src/views/marine-supervision/PolicyDocking.vue -->
<template>
  <div class="page-container">
    <!-- 页面标题 -->
    <div class="page-header">
      <div class="header-content">
        <h1 class="page-title">惠农政策对接</h1>
        <p class="page-subtitle">汇集最新惠农政策，提供在线申报服务，助力产业发展</p>
      </div>
      <div class="header-actions">
        <el-button type="primary" :icon="Plus" @click="addPolicy">新增政策</el-button>
        <el-button type="success" :icon="Download" @click="exportPolicy">导出政策</el-button>
        <el-button type="warning" :icon="Bell" @click="setReminder">设置提醒</el-button>
        <el-button type="info" :icon="Refresh" @click="refreshPolicy">刷新</el-button>
      </div>
    </div>

    <!-- 政策统计概览 -->
    <div class="stats-grid">
      <div class="stat-item policy-stat">
        <div class="stat-icon">📜</div>
        <div class="stat-value">156</div>
        <div class="stat-label">政策总数</div>
        <div class="stat-trend positive">+8</div>
      </div>
      <div class="stat-item policy-stat">
        <div class="stat-icon">⚡</div>
        <div class="stat-value">28</div>
        <div class="stat-label">近期发布</div>
        <div class="stat-trend positive">+3</div>
      </div>
      <div class="stat-item policy-stat">
        <div class="stat-icon">✅</div>
        <div class="stat-value">324</div>
        <div class="stat-label">申报企业数</div>
        <div class="stat-trend positive">+42</div>
      </div>
      <div class="stat-item policy-stat">
        <div class="stat-icon">💰</div>
        <div class="stat-value">8.2亿</div>
        <div class="stat-label">累计补贴</div>
        <div class="stat-trend positive">+1.2亿</div>
      </div>
    </div>

    <!-- 主要内容区域 -->
    <div class="content-grid policy-grid">
      <!-- 左侧：政策列表 -->
      <div class="left-column">
        <div class="tech-card">
          <div class="card-header">
            <h3>惠农政策列表</h3>
            <div class="card-actions">
              <el-input v-model="policySearch" placeholder="搜索政策..." size="small" style="width: 180px;" clearable>
                <template #prefix>
                  <el-icon><Search /></el-icon>
                </template>
              </el-input>
              <el-select v-model="policyType" size="small" style="width: 120px;">
                <el-option label="全部类型" value="all" />
                <el-option label="补贴政策" value="subsidy" />
                <el-option label="税收优惠" value="tax" />
                <el-option label="技术支持" value="tech" />
                <el-option label="金融支持" value="finance" />
              </el-select>
            </div>
          </div>
          <div class="card-body">
            <div class="policy-table">
              <el-table :data="filteredPolicies" class="data-table" style="width: 100%" stripe>
                <el-table-column type="selection" width="55" />
                <el-table-column prop="title" label="政策标题" width="250">
                  <template #default="scope">
                    <div class="policy-title">
                      <div class="title-text">{{ scope.row.title }}</div>
                      <div class="title-department">{{ scope.row.department }}</div>
                    </div>
                  </template>
                </el-table-column>
                <el-table-column prop="type" label="政策类型" width="120">
                  <template #default="scope">
                    <el-tag :type="getPolicyTag(scope.row.type)" size="small">
                      {{ scope.row.type }}
                    </el-tag>
                  </template>
                </el-table-column>
                <el-table-column prop="deadline" label="截止日期" width="140">
                  <template #default="scope">
                    <div class="deadline-display" :class="getDeadlineClass(scope.row.deadline)">
                      {{ scope.row.deadline }}
                    </div>
                  </template>
                </el-table-column>
                <el-table-column prop="fundAmount" label="资金额度" width="150">
                  <template #default="scope">
                    <div class="fund-display">{{ scope.row.fundAmount }}</div>
                  </template>
                </el-table-column>
                <el-table-column prop="applyCount" label="申报数" width="100">
                  <template #default="scope">
                    <div class="apply-display">{{ scope.row.applyCount }}</div>
                  </template>
                </el-table-column>
                <el-table-column prop="status" label="申报状态" width="120">
                  <template #default="scope">
                    <el-tag :type="getStatusTag(scope.row.status)" size="small">
                      {{ scope.row.status }}
                    </el-tag>
                  </template>
                </el-table-column>
                <el-table-column label="操作" width="180" fixed="right">
                  <template #default="scope">
                    <el-button size="small" @click="viewPolicy(scope.row)">详情</el-button>
                    <el-button size="small" type="primary" @click="applyPolicy(scope.row)">申报</el-button>
                    <el-button size="small" type="warning" @click="sharePolicy(scope.row)">分享</el-button>
                  </template>
                </el-table-column>
              </el-table>
            </div>

            <div class="table-actions">
              <el-button type="primary" :icon="Plus" @click="batchFollow">批量关注</el-button>
              <el-button type="success" :icon="Download" @click="exportSelected">导出选中</el-button>
              <el-button type="warning" :icon="Bell" @click="batchReminder">批量提醒</el-button>
            </div>
          </div>
        </div>

        <!-- 申报进度 -->
        <div class="tech-card">
          <div class="card-header">
            <h3>我的申报进度</h3>
            <div class="card-actions">
              <el-select v-model="applyStatus" size="small" style="width: 120px;">
                <el-option label="全部状态" value="all" />
                <el-option label="申报中" value="applying" />
                <el-option label="审核中" value="reviewing" />
                <el-option label="已通过" value="approved" />
              </el-select>
            </div>
          </div>
          <div class="card-body">
            <div class="application-timeline">
              <div v-for="app in applications" :key="app.id" class="timeline-item">
                <div class="timeline-marker">
                  <div class="marker-dot" :class="app.status"></div>
                </div>
                <div class="timeline-content">
                  <div class="timeline-header">
                    <div class="app-policy">{{ app.policyTitle }}</div>
                    <div class="app-status" :class="app.status">{{ app.status }}</div>
                  </div>
                  <div class="timeline-body">
                    <div class="app-details">
                      <div class="detail-item">
                        <span class="detail-label">申报时间:</span>
                        <span class="detail-value">{{ app.applyTime }}</span>
                      </div>
                      <div class="detail-item">
                        <span class="detail-label">申报金额:</span>
                        <span class="detail-value">{{ app.applyAmount }}</span>
                      </div>
                      <div class="detail-item">
                        <span class="detail-label">当前环节:</span>
                        <span class="detail-value">{{ app.currentStep }}</span>
                      </div>
                    </div>
                    <div class="timeline-progress">
                      <el-progress :percentage="app.progress" :status="getProgressStatus(app.status)" />
                    </div>
                  </div>
                  <div class="timeline-actions">
                    <el-button size="small" @click="viewApplication(app)">查看</el-button>
                    <el-button size="small" type="primary" @click="trackApplication(app)">跟踪</el-button>
                  </div>
                </div>
              </div>
            </div>
          </div>
        </div>
      </div>

      <!-- 右侧：政策解读与统计 -->
      <div class="right-column">
        <!-- 政策解读 -->
        <div class="tech-card">
          <div class="card-header">
            <h3>政策解读</h3>
            <div class="card-actions">
              <el-button type="text" :icon="Refresh" @click="refreshInterpretation">刷新</el-button>
            </div>
          </div>
          <div class="card-body">
            <div class="interpretation-list">
              <div v-for="item in interpretations" :key="item.id" class="interpretation-item">
                <div class="interpretation-header">
                  <div class="interpretation-title">{{ item.title }}</div>
                  <div class="interpretation-time">{{ item.time }}</div>
                </div>
                <div class="interpretation-content">
                  <div class="interpretation-text">{{ item.content }}</div>
                  <div class="interpretation-expert">
                    <div class="expert-avatar">
                      <el-avatar :size="24" :src="item.expert.avatar" />
                    </div>
                    <div class="expert-info">
                      <div class="expert-name">{{ item.expert.name }}</div>
                      <div class="expert-title">{{ item.expert.title }}</div>
                    </div>
                  </div>
                </div>
                <div class="interpretation-actions">
                  <el-button size="small" :icon="ChatDotRound">提问</el-button>
                  <el-button size="small" :icon="Star">收藏</el-button>
                  <el-button size="small" :icon="Share">分享</el-button>
                </div>
              </div>
            </div>
          </div>
        </div>

        <!-- 政策统计 -->
        <div class="tech-card">
          <div class="card-header">
            <h3>政策统计分析</h3>
            <div class="card-actions">
              <el-select v-model="statPeriod" size="small" style="width: 120px;">
                <el-option label="本月" value="month" />
                <el-option label="本季度" value="quarter" />
                <el-option label="本年" value="year" />
              </el-select>
            </div>
          </div>
          <div class="card-body">
            <div class="policy-stats">
              <div class="stat-chart">
                <div class="chart-title">政策类型分布</div>
                <div class="chart-donut">
                  <div class="donut-segment" v-for="(item, index) in typeDistribution" :key="index"
                       :style="getDonutStyle(item, index)">
                    <div class="segment-label">{{ item.name }} {{ item.percentage }}%</div>
                  </div>
                  <div class="donut-center">
                    <div class="center-text">总计</div>
                    <div class="center-value">156</div>
                  </div>
                </div>
              </div>

              <div class="stat-numbers">
                <div class="number-item">
                  <div class="number-label">政策发布数</div>
                  <div class="number-value">28</div>
                  <div class="number-trend positive">+12.5%</div>
                </div>
                <div class="number-item">
                  <div class="number-label">平均申报数</div>
                  <div class="number-value">342</div>
                  <div class="number-trend positive">+8.3%</div>
                </div>
                <div class="number-item">
                  <div class="number-label">申报通过率</div>
                  <div class="number-value success">86.5%</div>
                  <div class="number-trend positive">+2.1%</div>
                </div>
                <div class="number-item">
                  <div class="number-label">资金使用率</div>
                  <div class="number-value">92.8%</div>
                  <div class="number-trend positive">+3.7%</div>
                </div>
              </div>
            </div>
          </div>
        </div>

        <!-- 热点政策 -->
        <div class="tech-card">
          <div class="card-header">
            <h3>热点政策推荐</h3>
            <div class="card-actions">
              <el-button type="text" :icon="More" @click="viewAllHot">更多</el-button>
            </div>
          </div>
          <div class="card-body">
            <div class="hot-policy-list">
              <div v-for="policy in hotPolicies" :key="policy.id" class="hot-policy-item">
                <div class="hot-badge">HOT</div>
                <div class="policy-content">
                  <div class="policy-title">{{ policy.title }}</div>
                  <div class="policy-info">
                    <div class="info-item">
                      <el-icon><Calendar /></el-icon>
                      <span>{{ policy.deadline }}</span>
                    </div>
                    <div class="info-item">
                      <el-icon><Coin /></el-icon>
                      <span>{{ policy.fund }}</span>
                    </div>
                  </div>
                  <div class="policy-apply">
                    <span class="apply-count">{{ policy.applyCount }}人已申报</span>
                    <el-button size="small" type="primary" @click="quickApply(policy)">一键申报</el-button>
                  </div>
                </div>
              </div>
            </div>
          </div>
        </div>
      </div>
    </div>

    <!-- 控制面板 -->
    <div class="control-panel">
      <div class="panel-title">政策对接设置</div>
      <div class="panel-controls">
        <div class="control-group">
          <div class="control-label">政策匹配阈值</div>
          <el-slider v-model="matchThreshold" :min="0" :max="100" :step="5" show-input />
        </div>
        <div class="control-group">
          <div class="control-label">自动推送</div>
          <el-switch v-model="autoPush" active-text="开启" inactive-text="关闭" />
        </div>
        <div class="control-group">
          <div class="control-label">提醒时间</div>
          <el-time-picker v-model="reminderTime" size="small" style="width: 140px;" placeholder="选择时间" />
        </div>
        <div class="control-group">
          <div class="control-label">数据更新频率</div>
          <el-select v-model="updateFrequency" size="small" style="width: 140px;">
            <el-option label="实时" value="realtime" />
            <el-option label="每天" value="daily" />
            <el-option label="每周" value="weekly" />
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
  Plus, Download, Bell, Refresh, Search,
  ChatDotRound, Star, Share, More, Calendar, Coin, Setting
} from '@element-plus/icons-vue'
import { ElMessage, ElMessageBox } from 'element-plus'

// 数据
const policySearch = ref('')
const policyType = ref('all')
const applyStatus = ref('all')
const statPeriod = ref('month')
const matchThreshold = ref(70)
const autoPush = ref(true)
const reminderTime = ref('09:00')
const updateFrequency = ref('daily')
const currentTime = ref('')

// 政策列表
const policies = reactive([
  { id: 1, title: '水产养殖设施补贴', department: '农业农村局', type: '补贴政策', deadline: '2024-02-28', fundAmount: '200万元', applyCount: 156, status: '可申报' },
  { id: 2, title: '渔业资源保护奖励', department: '海洋与渔业局', type: '奖励政策', deadline: '2024-03-15', fundAmount: '150万元', applyCount: 98, status: '可申报' },
  { id: 3, title: '绿色养殖税收优惠', department: '税务局', type: '税收优惠', deadline: '2024-01-31', fundAmount: '300万元', applyCount: 234, status: '即将截止' },
  { id: 4, title: '水产技术推广补助', department: '科技局', type: '技术支持', deadline: '2024-02-15', fundAmount: '80万元', applyCount: 67, status: '可申报' },
  { id: 5, title: '养殖保险补贴', department: '财政局', type: '金融支持', deadline: '2024-03-31', fundAmount: '500万元', applyCount: 189, status: '可申报' },
  { id: 6, title: '水产品牌创建奖励', department: '市场监督局', type: '品牌建设', deadline: '2024-02-10', fundAmount: '100万元', applyCount: 45, status: '即将截止' }
])

// 申报进度
const applications = reactive([
  { id: 1, policyTitle: '水产养殖设施补贴', status: '审核中', applyTime: '2024-01-15', applyAmount: '50万元', currentStep: '材料审核', progress: 60 },
  { id: 2, policyTitle: '渔业资源保护奖励', status: '申报中', applyTime: '2024-01-18', applyAmount: '30万元', currentStep: '材料准备', progress: 30 },
  { id: 3, policyTitle: '绿色养殖税收优惠', status: '已通过', applyTime: '2024-01-10', applyAmount: '100万元', currentStep: '资金发放', progress: 100 }
])

// 政策解读
const interpretations = reactive([
  { id: 1, title: '2024年水产养殖补贴政策解读', time: '1天前',
    content: '详细解读新一年度水产养殖补贴的申请条件、流程和注意事项...',
    expert: { name: '张专家', title: '农业政策研究员', avatar: '' } },
  { id: 2, title: '渔业资源保护奖励申报指南', time: '3天前',
    content: '重点讲解渔业资源保护奖励的申报要点和评审标准...',
    expert: { name: '李博士', title: '渔业发展专家', avatar: '' } }
])

// 热点政策
const hotPolicies = reactive([
  { id: 1, title: '水产养殖绿色转型补贴', deadline: '2024-02-28', fund: '最高300万', applyCount: 245 },
  { id: 2, title: '智慧渔业发展基金', deadline: '2024-03-15', fund: '500万元', applyCount: 178 },
  { id: 3, title: '水产品质量安全奖励', deadline: '2024-02-20', fund: '100万元', applyCount: 132 }
])

// 类型分布
const typeDistribution = reactive([
  { name: '补贴政策', percentage: 35, color: '#00a8e8' },
  { name: '税收优惠', percentage: 25, color: '#00ff88' },
  { name: '技术支持', percentage: 20, color: '#ffaa00' },
  { name: '金融支持', percentage: 15, color: '#ff4d4f' },
  { name: '其他政策', percentage: 5, color: '#a0d0ff' }
])

// 计算属性
const filteredPolicies = computed(() => {
  let result = policies
  if (policySearch.value) {
    result = result.filter(item =>
        item.title.toLowerCase().includes(policySearch.value.toLowerCase()) ||
        item.department.toLowerCase().includes(policySearch.value.toLowerCase())
    )
  }
  if (policyType.value !== 'all') {
    const typeMap = {
      'subsidy': '补贴政策',
      'tax': '税收优惠',
      'tech': '技术支持',
      'finance': '金融支持'
    }
    result = result.filter(item => item.type === typeMap[policyType.value])
  }
  return result
})

// 方法
const getPolicyTag = (type) => {
  const typeMap = {
    '补贴政策': 'primary',
    '税收优惠': 'success',
    '技术支持': 'warning',
    '金融支持': 'danger',
    '品牌建设': 'info',
    '奖励政策': 'success'
  }
  return typeMap[type] || 'default'
}

const getDeadlineClass = (deadline) => {
  const now = new Date()
  const deadlineDate = new Date(deadline)
  const diffDays = Math.ceil((deadlineDate - now) / (1000 * 60 * 60 * 24))

  if (diffDays < 7) return 'danger'
  if (diffDays < 30) return 'warning'
  return 'normal'
}

const getStatusTag = (status) => {
  const statusMap = {
    '可申报': 'success',
    '即将截止': 'warning',
    '已截止': 'danger',
    '暂停申报': 'info'
  }
  return statusMap[status] || 'default'
}

const getProgressStatus = (status) => {
  const statusMap = {
    '审核中': 'primary',
    '申报中': 'warning',
    '已通过': 'success',
    '已拒绝': 'exception'
  }
  return statusMap[status] || 'primary'
}

const getDonutStyle = (item, index) => {
  let startAngle = 0
  for (let i = 0; i < index; i++) {
    startAngle += typeDistribution[i].percentage
  }

  return {
    '--start': startAngle + '%',
    '--end': (startAngle + item.percentage) + '%',
    '--color': item.color
  }
}

const addPolicy = () => {
  ElMessageBox.prompt('请输入政策标题', '新增惠农政策', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
  }).then(({ value }) => {
    if (value) {
      ElMessage.success(`政策"${value}"已添加`)
    }
  })
}

const exportPolicy = () => {
  ElMessage.success('政策数据导出成功')
}

const setReminder = () => {
  ElMessage.info('提醒设置功能开发中...')
}

const refreshPolicy = () => {
  ElMessage.success('政策数据已刷新')
  updateTime()
}

const viewPolicy = (policy) => {
  ElMessage.info(`查看政策详情: ${policy.title}`)
}

const applyPolicy = (policy) => {
  ElMessage.success(`开始申报政策: ${policy.title}`)
}

const sharePolicy = (policy) => {
  ElMessage.success(`政策"${policy.title}"已分享`)
}

const batchFollow = () => {
  ElMessage.success('批量关注成功')
}

const exportSelected = () => {
  ElMessage.success('选中政策导出成功')
}

const batchReminder = () => {
  ElMessage.info('批量提醒功能开发中...')
}

const viewApplication = (app) => {
  ElMessage.info(`查看申报详情: ${app.policyTitle}`)
}

const trackApplication = (app) => {
  ElMessage.success(`跟踪申报进度: ${app.policyTitle}`)
}

const refreshInterpretation = () => {
  ElMessage.success('政策解读已刷新')
}

const viewAllHot = () => {
  ElMessage.info('查看全部热点政策')
}

const quickApply = (policy) => {
  ElMessage.success(`一键申报: ${policy.title}`)
}

const saveSettings = () => {
  ElMessage.success('政策对接设置已保存')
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

/* 政策统计卡片 */
.policy-stat {
  background: linear-gradient(135deg, rgba(150, 100, 200, 0.25), rgba(100, 50, 150, 0.35));
}

/* 布局调整 */
.policy-grid {
  display: grid;
  grid-template-columns: 2fr 1fr;
  gap: 20px;
  margin-bottom: 20px;
}

/* 政策表格样式 */
.policy-title {
  line-height: 1.4;
}

.title-text {
  color: #e0f7ff;
  font-weight: 500;
}

.title-department {
  color: rgba(160, 208, 255, 0.6);
  font-size: 11px;
}

.deadline-display {
  font-weight: 600;
  text-align: center;
  padding: 4px 8px;
  border-radius: 4px;
}

.deadline-display.danger {
  background: rgba(255, 77, 79, 0.15);
  color: #ff4d4f;
}

.deadline-display.warning {
  background: rgba(255, 170, 0, 0.15);
  color: #ffaa00;
}

.deadline-display.normal {
  background: rgba(0, 255, 136, 0.15);
  color: #00ff88;
}

.fund-display {
  color: #00ffff;
  font-weight: 600;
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

/* 申报进度时间线 */
.application-timeline {
  display: flex;
  flex-direction: column;
  gap: 20px;
}

.timeline-item {
  display: flex;
  gap: 15px;
}

.timeline-marker {
  display: flex;
  flex-direction: column;
  align-items: center;
  flex-shrink: 0;
}

.marker-dot {
  width: 12px;
  height: 12px;
  border-radius: 50%;
  border: 2px solid transparent;
}

.marker-dot.审核中 {
  background: #00a8e8;
  border-color: rgba(0, 168, 232, 0.3);
  box-shadow: 0 0 8px rgba(0, 168, 232, 0.4);
}

.marker-dot.申报中 {
  background: #ffaa00;
  border-color: rgba(255, 170, 0, 0.3);
  box-shadow: 0 0 8px rgba(255, 170, 0, 0.4);
}

.marker-dot.已通过 {
  background: #00ff88;
  border-color: rgba(0, 255, 136, 0.3);
  box-shadow: 0 0 8px rgba(0, 255, 136, 0.4);
}

.timeline-content {
  flex: 1;
  background: rgba(0, 30, 60, 0.4);
  border: 1px solid rgba(0, 150, 255, 0.2);
  border-radius: 8px;
  padding: 15px;
  transition: all 0.3s;
}

.timeline-content:hover {
  border-color: rgba(0, 200, 255, 0.4);
}

.timeline-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 10px;
}

.app-policy {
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

.app-status.审核中 {
  background: rgba(0, 168, 232, 0.2);
  color: #00a8e8;
}

.app-status.申报中 {
  background: rgba(255, 170, 0, 0.2);
  color: #ffaa00;
}

.app-status.已通过 {
  background: rgba(0, 255, 136, 0.2);
  color: #00ff88;
}

.timeline-body {
  margin-bottom: 10px;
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

.timeline-progress {
  margin-top: 10px;
}

.timeline-actions {
  display: flex;
  gap: 10px;
  justify-content: flex-end;
}

/* 政策解读 */
.interpretation-list {
  display: flex;
  flex-direction: column;
  gap: 15px;
}

.interpretation-item {
  background: rgba(0, 30, 60, 0.4);
  border: 1px solid rgba(0, 150, 255, 0.2);
  border-radius: 8px;
  padding: 15px;
  transition: all 0.3s;
}

.interpretation-item:hover {
  transform: translateY(-2px);
  border-color: rgba(0, 200, 255, 0.4);
}

.interpretation-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 10px;
}

.interpretation-title {
  color: #e0f7ff;
  font-size: 14px;
  font-weight: 600;
}

.interpretation-time {
  color: rgba(160, 208, 255, 0.6);
  font-size: 11px;
}

.interpretation-content {
  margin-bottom: 10px;
}

.interpretation-text {
  color: rgba(160, 208, 255, 0.8);
  font-size: 12px;
  line-height: 1.5;
  margin-bottom: 10px;
}

.interpretation-expert {
  display: flex;
  align-items: center;
  gap: 10px;
}

.expert-avatar {
  flex-shrink: 0;
}

.expert-info {
  line-height: 1.4;
}

.expert-name {
  color: #e0f7ff;
  font-size: 12px;
  font-weight: 600;
}

.expert-title {
  color: rgba(160, 208, 255, 0.6);
  font-size: 10px;
}

.interpretation-actions {
  display: flex;
  gap: 10px;
  justify-content: flex-end;
}

/* 政策统计 */
.policy-stats {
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

.chart-donut {
  position: relative;
  width: 160px;
  height: 160px;
  margin: 0 auto;
  border-radius: 50%;
  background: conic-gradient(
      var(--color) var(--start) var(--end),
      transparent var(--end) 100%
  );
}

.donut-segment {
  position: absolute;
  width: 100%;
  height: 100%;
  border-radius: 50%;
  clip-path: polygon(50% 50%, 50% 0, 100% 0, 100% 100%, 0 100%, 0 0, 50% 0);
  transform: rotate(calc(var(--start) * 3.6deg));
}

.segment-label {
  position: absolute;
  top: 50%;
  left: 50%;
  transform: rotate(calc(var(--start) * 3.6deg + (var(--end) - var(--start)) * 1.8deg)) translateX(100px);
  font-size: 10px;
  color: var(--color);
  white-space: nowrap;
}

.donut-center {
  position: absolute;
  top: 50%;
  left: 50%;
  transform: translate(-50%, -50%);
  width: 80px;
  height: 80px;
  background: rgba(0, 30, 60, 0.8);
  border-radius: 50%;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
}

.center-text {
  color: rgba(160, 208, 255, 0.8);
  font-size: 11px;
  margin-bottom: 4px;
}

.center-value {
  color: #00ffff;
  font-size: 18px;
  font-weight: 700;
}

.stat-numbers {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 12px;
}

.number-item {
  background: rgba(0, 40, 80, 0.4);
  border: 1px solid rgba(0, 150, 255, 0.2);
  border-radius: 8px;
  padding: 12px;
  text-align: center;
}

.number-label {
  color: rgba(160, 208, 255, 0.8);
  font-size: 11px;
  margin-bottom: 6px;
}

.number-value {
  color: #00ffff;
  font-size: 16px;
  font-weight: 700;
}

.number-value.success {
  color: #00ff88;
}

.number-trend {
  font-size: 10px;
  font-weight: 600;
  margin-top: 4px;
}

.number-trend.positive {
  color: #00ff88;
}

/* 热点政策 */
.hot-policy-list {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.hot-policy-item {
  background: rgba(0, 30, 60, 0.4);
  border: 1px solid rgba(255, 77, 79, 0.3);
  border-radius: 8px;
  padding: 12px;
  position: relative;
  transition: all 0.3s;
}

.hot-policy-item:hover {
  border-color: rgba(255, 77, 79, 0.6);
}

.hot-badge {
  position: absolute;
  top: -6px;
  left: 12px;
  background: linear-gradient(135deg, #ff4d4f, #ff7875);
  color: white;
  font-size: 10px;
  font-weight: 700;
  padding: 2px 8px;
  border-radius: 4px;
}

.policy-content {
  padding-top: 8px;
}

.policy-title {
  color: #e0f7ff;
  font-size: 13px;
  font-weight: 600;
  margin-bottom: 8px;
  line-height: 1.4;
}

.policy-info {
  display: flex;
  gap: 15px;
  margin-bottom: 8px;
}

.info-item {
  display: flex;
  align-items: center;
  gap: 4px;
  color: rgba(160, 208, 255, 0.7);
  font-size: 11px;
}

.policy-apply {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.apply-count {
  color: rgba(160, 208, 255, 0.6);
  font-size: 10px;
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
  .policy-grid {
    grid-template-columns: 1fr;
  }

  .stat-numbers {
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

  .stat-numbers {
    grid-template-columns: repeat(2, 1fr);
  }

  .policy-info {
    flex-direction: column;
    gap: 8px;
  }

  .panel-controls {
    grid-template-columns: 1fr;
  }
}
</style>