<template>
  <div class="page-container">
    <!-- 页面标题 -->
    <div class="page-header">
      <div class="header-content">
        <h1 class="page-title">养殖户服务大屏</h1>
        <p class="page-subtitle">为养殖户提供全方位服务，助力科学养殖、增产增收</p>
<<<<<<< HEAD
        <div class="demo-site-info">
        </div>
        </div>
=======
      </div>
>>>>>>> 14f98122adc0e36a1614231645ab1e38410aaff0
      <div class="header-actions">
        <el-button type="primary" :icon="Refresh" @click="refreshData">刷新数据</el-button>
        <el-button type="warning" :icon="Bell" @click="viewNotifications">我的消息</el-button>
        <el-button type="success" :icon="Setting" @click="showSettings">个人设置</el-button>
        <el-button type="info" :icon="Help" @click="showHelp">帮助中心</el-button>
      </div>
    </div>

    <!-- 养殖户核心指标 -->
    <div class="stats-grid">
      <div class="stat-item farmer-stat">
        <div class="stat-icon">🏠</div>
<<<<<<< HEAD
        <div class="stat-value">5个</div>
=======
        <div class="stat-value">3个</div>
>>>>>>> 14f98122adc0e36a1614231645ab1e38410aaff0
        <div class="stat-label">我的养殖场</div>
        <div class="stat-trend neutral">-</div>
      </div>
      <div class="stat-item farmer-stat">
        <div class="stat-icon">💧</div>
        <div class="stat-value">优</div>
        <div class="stat-label">当前水质</div>
        <div class="stat-trend positive">稳定</div>
      </div>
      <div class="stat-item farmer-stat">
        <div class="stat-icon">📋</div>
        <div class="stat-value">2项</div>
        <div class="stat-label">待办任务</div>
        <div class="stat-trend negative">+1</div>
      </div>
      <div class="stat-item farmer-stat">
        <div class="stat-icon">💰</div>
        <div class="stat-value">已提交</div>
        <div class="stat-label">补贴申请</div>
        <div class="stat-trend positive">审核中</div>
      </div>
    </div>

    <!-- 主要内容区域 -->
    <div class="content-grid farmer-grid">
      <!-- 左侧：养殖场监控 -->
      <div class="left-column">
        <!-- 养殖环境实时监测 -->
        <div class="tech-card">
          <div class="card-header">
            <h3>养殖环境实时监测</h3>
            <div class="card-actions">
<<<<<<< HEAD
              <el-select v-model="selectedFarm" size="small" style="width: 180px;">
                <el-option label="恒兴惠州养殖基地" value="1" />
                <el-option label="恒兴南沙养殖基地" value="2" />
                <el-option label="恒兴番禺养殖基地" value="3" />
                <el-option label="太二河源东源工厂化基地" value="4" />
                <el-option label="太二佛山土塘养殖基地" value="5" />
=======
              <el-select v-model="selectedFarm" size="small" style="width: 140px;">
                <el-option label="霞浦三号养殖场" value="1" />
                <el-option label="蕉城五号养殖场" value="2" />
                <el-option label="福安一号养殖场" value="3" />
>>>>>>> 14f98122adc0e36a1614231645ab1e38410aaff0
              </el-select>
              <el-button type="text" :icon="Refresh" @click="refreshEnvData">刷新</el-button>
            </div>
          </div>
          <div class="card-body">
            <div class="env-dashboard">
              <div class="dashboard-header">
                <div class="dashboard-title">多参数仪表盘</div>
                <div class="dashboard-time">更新时间: {{ envUpdateTime }}</div>
              </div>

              <div class="env-gauges">
                <div class="gauge-item large">
                  <div class="gauge-header">
                    <div class="gauge-title">水温</div>
                    <div class="gauge-status">
                      <el-tag size="small" type="success">正常</el-tag>
                    </div>
                  </div>
                  <div class="gauge-display">
                    <div class="gauge-value">22.5°C</div>
                    <div class="gauge-unit">当前温度</div>
                  </div>
                  <div class="gauge-range">适宜范围: 20-28°C</div>
                </div>

                <div class="gauge-grid">
                  <div class="gauge-item small">
                    <div class="gauge-title">溶解氧</div>
                    <div class="gauge-display">
                      <div class="gauge-value">6.8</div>
                      <div class="gauge-unit">mg/L</div>
                    </div>
                    <div class="gauge-range">标准: >5mg/L</div>
                  </div>
                  <div class="gauge-item small">
                    <div class="gauge-title">pH值</div>
                    <div class="gauge-display">
                      <div class="gauge-value">7.6</div>
                      <div class="gauge-unit">pH</div>
                    </div>
                    <div class="gauge-range">标准: 7.0-8.5</div>
                  </div>
                  <div class="gauge-item small">
                    <div class="gauge-title">氨氮</div>
                    <div class="gauge-display">
                      <div class="gauge-value">0.12</div>
                      <div class="gauge-unit">mg/L</div>
                    </div>
                    <div class="gauge-range">标准: <0.3mg/L</div>
                  </div>
                  <div class="gauge-item small">
                    <div class="gauge-title">盐度</div>
                    <div class="gauge-display">
                      <div class="gauge-value">25</div>
                      <div class="gauge-unit">‰</div>
                    </div>
                    <div class="gauge-range">标准: 20-30‰</div>
                  </div>
                </div>
              </div>

              <div class="env-alerts">
                <div class="alert-item">
                  <el-icon style="color: #ffaa00;"><Warning /></el-icon>
                  <span>水温较昨日上升1.2°C，请注意观察</span>
                </div>
                <div class="alert-item">
                  <el-icon style="color: #00a8e8;"><InfoFilled /></el-icon>
                  <span>溶解氧浓度适宜，继续保持</span>
                </div>
              </div>
            </div>
          </div>
        </div>

        <!-- 病害预警 -->
        <div class="tech-card">
          <div class="card-header">
            <h3>病害预警</h3>
            <div class="card-actions">
              <el-button type="text" :icon="Plus" @click="reportDisease">上报病害</el-button>
            </div>
          </div>
          <div class="card-body">
            <div class="disease-alerts">
              <div class="alert-item critical">
                <div class="alert-icon">🚨</div>
                <div class="alert-content">
                  <div class="alert-title">高风险预警</div>
                  <div class="alert-desc">霞浦三号养殖场发现疑似细菌性烂鳃病，请立即处理</div>
                  <div class="alert-time">2024-01-15 08:30</div>
                </div>
                <div class="alert-actions">
                  <el-button size="small" type="primary" @click="handleDiseaseAlert">查看详情</el-button>
                </div>
              </div>
              <div class="alert-item warning">
                <div class="alert-icon">⚠️</div>
                <div class="alert-content">
                  <div class="alert-title">预防提醒</div>
                  <div class="alert-desc">近期水温变化较大，建议加强病害预防措施</div>
                  <div class="alert-time">2024-01-14 14:20</div>
                </div>
                <div class="alert-actions">
                  <el-button size="small" type="warning" @click="viewPreventionTips">查看预防建议</el-button>
                </div>
              </div>
            </div>
          </div>
        </div>
      </div>

      <!-- 右侧：养殖管理 -->
      <div class="right-column">
        <!-- 待办任务 -->
        <div class="tech-card">
          <div class="card-header">
            <h3>待办任务</h3>
            <div class="card-actions">
              <el-button type="text" :icon="Plus" @click="addTask">添加任务</el-button>
              <el-button type="text" :icon="Refresh" @click="refreshTasks">刷新</el-button>
            </div>
          </div>
          <div class="card-body">
            <div class="todo-list">
              <div class="todo-item">
                <div class="todo-checkbox">
                  <el-checkbox v-model="todo1" />
                </div>
                <div class="todo-content">
                  <div class="todo-title">饲料采购</div>
                  <div class="todo-desc">采购大黄鱼专用饲料500kg</div>
                  <div class="todo-meta">
<<<<<<< HEAD
                    <span class="meta-item">🏠 恒兴惠州养殖基地</span>
=======
                    <span class="meta-item">🏠 霞浦三号养殖场</span>
>>>>>>> 14f98122adc0e36a1614231645ab1e38410aaff0
                    <span class="meta-item">📅 截止: 2024-01-18</span>
                    <span class="meta-item">🏷️ 常规</span>
                  </div>
                </div>
                <div class="todo-actions">
                  <el-button size="small" type="text" :icon="Edit" @click="editTask(1)">编辑</el-button>
                  <el-button size="small" type="text" :icon="Delete" @click="deleteTask(1)">删除</el-button>
                </div>
              </div>
              <div class="todo-item">
                <div class="todo-checkbox">
                  <el-checkbox v-model="todo2" />
                </div>
                <div class="todo-content">
                  <div class="todo-title">水质检测</div>
                  <div class="todo-desc">完成本周水质检测并记录</div>
                  <div class="todo-meta">
<<<<<<< HEAD
                    <span class="meta-item">🏠 太二河源东源工厂化基地</span>
=======
                    <span class="meta-item">🏠 蕉城五号养殖场</span>
>>>>>>> 14f98122adc0e36a1614231645ab1e38410aaff0
                    <span class="meta-item">📅 截止: 2024-01-16</span>
                    <span class="meta-item">🏷️ 重要</span>
                  </div>
                </div>
                <div class="todo-actions">
                  <el-button size="small" type="text" :icon="Edit" @click="editTask(2)">编辑</el-button>
                  <el-button size="small" type="text" :icon="Delete" @click="deleteTask(2)">删除</el-button>
                </div>
              </div>
              <div class="todo-item">
                <div class="todo-checkbox">
                  <el-checkbox v-model="todo3" />
                </div>
                <div class="todo-content">
                  <div class="todo-title">设备维护</div>
                  <div class="todo-desc">检查增氧机运行状态</div>
                  <div class="todo-meta">
<<<<<<< HEAD
                    <span class="meta-item">🏠 恒兴南沙养殖基地</span>
=======
                    <span class="meta-item">🏠 福安一号养殖场</span>
>>>>>>> 14f98122adc0e36a1614231645ab1e38410aaff0
                    <span class="meta-item">📅 截止: 2024-01-17</span>
                    <span class="meta-item">🏷️ 常规</span>
                  </div>
                </div>
                <div class="todo-actions">
                  <el-button size="small" type="text" :icon="Edit" @click="editTask(3)">编辑</el-button>
                  <el-button size="small" type="text" :icon="Delete" @click="deleteTask(3)">删除</el-button>
                </div>
              </div>
            </div>

            <div class="task-summary">
              <div class="summary-item">
                <div class="summary-label">今日任务</div>
                <div class="summary-value">1项</div>
              </div>
              <div class="summary-item">
                <div class="summary-label">本周完成</div>
                <div class="summary-value">8项</div>
              </div>
              <div class="summary-item">
                <div class="summary-label">完成率</div>
                <div class="summary-value success">85%</div>
              </div>
            </div>
          </div>
        </div>

        <!-- 投喂计划 -->
        <div class="tech-card">
          <div class="card-header">
            <h3>投喂计划</h3>
            <div class="card-actions">
              <el-button type="text" :icon="Calendar" @click="viewCalendar">日历视图</el-button>
              <el-button type="text" :icon="Setting" @click="editFeedingPlan">设置</el-button>
            </div>
          </div>
          <div class="card-body">
            <div class="feeding-plan">
              <div class="plan-header">
                <div class="plan-title">今日投喂计划</div>
                <div class="plan-date">2024-01-15</div>
              </div>

              <div class="feeding-table">
                <el-table :data="feedingData" class="data-table" style="width: 100%"  stripe  size="small">
                  <el-table-column prop="time" label="时间" width="80">
                    <template #default="scope">
                      <div class="feeding-time">{{ scope.row.time }}</div>
                    </template>
                  </el-table-column>
                  <el-table-column prop="farm" label="养殖场" width="100">
                    <template #default="scope">
                      <div class="feeding-farm">{{ scope.row.farm }}</div>
                    </template>
                  </el-table-column>
                  <el-table-column prop="feed" label="饲料类型" width="120">
                    <template #default="scope">
                      <el-tag size="small" :type="getFeedTag(scope.row.feed)">
                        {{ scope.row.feed }}
                      </el-tag>
                    </template>
                  </el-table-column>
                  <el-table-column prop="amount" label="投喂量" width="100">
                    <template #default="scope">
                      <div class="feeding-amount">{{ scope.row.amount }}kg</div>
                    </template>
                  </el-table-column>
                  <el-table-column prop="status" label="状态" width="80">
                    <template #default="scope">
                      <el-tag size="small" :type="getStatusTag(scope.row.status)">
                        {{ scope.row.status }}
                      </el-tag>
                    </template>
                  </el-table-column>
                  <el-table-column label="操作" width="80" fixed="right">
                    <template #default="scope">
                      <el-button size="small" type="text" @click="markFeeding(scope.row)">完成</el-button>
                    </template>
                  </el-table-column>
                </el-table>
              </div>

              <div class="feeding-summary">
                <div class="summary-item">
                  <div class="summary-label">今日总量</div>
                  <div class="summary-value">58kg</div>
                </div>
                <div class="summary-item">
                  <div class="summary-label">完成比例</div>
                  <div class="summary-value success">66%</div>
                </div>
                <div class="summary-item">
                  <div class="summary-label">剩余次数</div>
                  <div class="summary-value">2次</div>
                </div>
              </div>
            </div>
          </div>
        </div>

        <!-- 补贴与政策 -->
        <div class="tech-card">
          <div class="card-header">
            <h3>补贴与政策</h3>
            <div class="card-actions">
              <el-button type="text" :icon="Document" @click="viewAllPolicies">全部政策</el-button>
            </div>
          </div>
          <div class="card-body">
            <div class="subsidy-info">
              <div class="subsidy-item">
                <div class="subsidy-header">
                  <div class="subsidy-title">生态养殖补贴</div>
                  <div class="subsidy-status">
                    <el-tag size="small" type="warning">审核中</el-tag>
                  </div>
                </div>
                <div class="subsidy-content">
                  <div class="subsidy-amount">预计金额: ¥15,000</div>
                  <div class="subsidy-desc">用于生态养殖设施改造和环保设备采购</div>
                  <div class="subsidy-time">申请时间: 2024-01-10</div>
                </div>
              </div>

              <div class="policy-list">
                <div class="policy-item">
                  <div class="policy-icon">📋</div>
                  <div class="policy-content">
                    <div class="policy-title">新技术推广补贴</div>
                    <div class="policy-desc">推广智能化养殖技术，最高补贴¥20,000</div>
                    <div class="policy-deadline">截止日期: 2024-03-31</div>
                  </div>
                  <div class="policy-actions">
                    <el-button size="small" type="primary" @click="applySubsidy(1)">立即申请</el-button>
                  </div>
                </div>
                <div class="policy-item">
                  <div class="policy-icon">🌿</div>
                  <div class="policy-content">
                    <div class="policy-title">环保设施补贴</div>
                    <div class="policy-desc">养殖废水处理设施建设补贴，最高¥30,000</div>
                    <div class="policy-deadline">截止日期: 2024-06-30</div>
                  </div>
                  <div class="policy-actions">
                    <el-button size="small" type="primary" @click="applySubsidy(2)">立即申请</el-button>
                  </div>
                </div>
              </div>
            </div>
          </div>
        </div>
      </div>
    </div>

    <!-- 快捷操作 -->
    <div class="quick-actions">
      <div class="actions-title">快捷操作</div>
      <div class="actions-grid">
        <div class="action-item" @click="quickAction('dailyReport')">
          <div class="action-icon">📊</div>
          <div class="action-text">日报填写</div>
        </div>
        <div class="action-item" @click="quickAction('inventoryCheck')">
          <div class="action-icon">📦</div>
          <div class="action-text">库存盘点</div>
        </div>
        <div class="action-item" @click="quickAction('expertConsult')">
          <div class="action-icon">👨‍⚕️</div>
          <div class="action-text">专家咨询</div>
        </div>
        <div class="action-item" @click="quickAction('marketInfo')">
          <div class="action-icon">📈</div>
          <div class="action-text">市场行情</div>
        </div>
        <div class="action-item" @click="quickAction('training')">
          <div class="action-icon">🎓</div>
          <div class="action-text">技术培训</div>
        </div>
        <div class="action-item" @click="quickAction('emergency')">
          <div class="action-icon">🚨</div>
          <div class="action-text">应急求助</div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, onUnmounted } from 'vue'
import {
  Refresh, Bell, Setting, Help, Plus, Edit, Delete, Calendar, Document, Warning, InfoFilled
} from '@element-plus/icons-vue'
import { ElMessage, ElMessageBox } from 'element-plus'

// 数据
const selectedFarm = ref('1')
const todo1 = ref(false)
const todo2 = ref(false)
const todo3 = ref(false)
const envUpdateTime = ref('')

// 投喂数据
const feedingData = reactive([
<<<<<<< HEAD
  { time: '08:00', farm: '恒兴惠州', feed: '大黄鱼饲料', amount: 15, status: '已完成' },
  { time: '12:00', farm: '太二河源', feed: '对虾饲料', amount: 8, status: '进行中' },
  { time: '16:00', farm: '恒兴南沙', feed: '混合饲料', amount: 12, status: '待执行' },
  { time: '20:00', farm: '恒兴番禺', feed: '夜食饲料', amount: 10, status: '待执行' }
=======
  { time: '08:00', farm: '霞浦三号', feed: '大黄鱼饲料', amount: 15, status: '已完成' },
  { time: '12:00', farm: '蕉城五号', feed: '对虾饲料', amount: 8, status: '进行中' },
  { time: '16:00', farm: '福安一号', feed: '混合饲料', amount: 12, status: '待执行' },
  { time: '20:00', farm: '霞浦三号', feed: '夜食饲料', amount: 10, status: '待执行' }
>>>>>>> 14f98122adc0e36a1614231645ab1e38410aaff0
])

// 方法
const refreshData = () => {
  ElMessage.success('养殖户数据已刷新')
  updateEnvTime()
}

const viewNotifications = () => {
  ElMessage.info('查看我的消息')
}

const showSettings = () => {
  ElMessage.info('个人设置功能开发中...')
}

const showHelp = () => {
  ElMessage.info('帮助中心功能开发中...')
}

const refreshEnvData = () => {
  ElMessage.success('环境数据已刷新')
  updateEnvTime()
}

const reportDisease = () => {
  ElMessageBox.prompt('请输入病害描述', '上报病害', {
    confirmButtonText: '确定',
    cancelButtonText: '取消'
  }).then(({ value }) => {
    if (value) {
      ElMessage.success(`病害"${value}"已上报，专家将尽快处理`)
    }
  })
}

const handleDiseaseAlert = () => {
  ElMessage.info('查看病害详情')
}

const viewPreventionTips = () => {
  ElMessage.info('查看病害预防建议')
}

const addTask = () => {
  ElMessageBox.prompt('请输入任务内容', '添加待办任务', {
    confirmButtonText: '确定',
    cancelButtonText: '取消'
  }).then(({ value }) => {
    if (value) {
      ElMessage.success(`任务"${value}"已添加`)
    }
  })
}

const refreshTasks = () => {
  ElMessage.success('任务列表已刷新')
}

const editTask = (id) => {
  ElMessage.info(`编辑任务${id}`)
}

const deleteTask = (id) => {
  ElMessageBox.confirm('确定删除这个任务吗？', '删除任务', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(() => {
    ElMessage.success(`任务${id}已删除`)
  })
}

const viewCalendar = () => {
  ElMessage.info('查看投喂日历')
}

const editFeedingPlan = () => {
  ElMessage.info('编辑投喂计划')
}

const getFeedTag = (feed) => {
  const feedMap = {
    '大黄鱼饲料': 'primary',
    '对虾饲料': 'success',
    '混合饲料': 'warning',
    '夜食饲料': 'info'
  }
  return feedMap[feed] || 'default'
}

const getStatusTag = (status) => {
  const statusMap = {
    '已完成': 'success',
    '进行中': 'warning',
    '待执行': 'info'
  }
  return statusMap[status] || 'default'
}

const markFeeding = (row) => {
  ElMessage.success(`${row.time}的投喂任务已完成`)
}

const viewAllPolicies = () => {
  ElMessage.info('查看全部政策')
}

const applySubsidy = (id) => {
  ElMessage.success(`补贴${id}申请已提交`)
}

const quickAction = (action) => {
  const actionMap = {
    'dailyReport': '日报填写',
    'inventoryCheck': '库存盘点',
    'expertConsult': '专家咨询',
    'marketInfo': '市场行情',
    'training': '技术培训',
    'emergency': '应急求助'
  }
  ElMessage.info(`执行快捷操作: ${actionMap[action]}`)
}

const updateEnvTime = () => {
  const now = new Date()
  envUpdateTime.value = now.toLocaleString('zh-CN', {
    month: '2-digit',
    day: '2-digit',
    hour: '2-digit',
    minute: '2-digit',
    second: '2-digit'
  })
}

// 定时更新
let timer
onMounted(() => {
  updateEnvTime()
  timer = setInterval(updateEnvTime, 30000)
})

onUnmounted(() => {
  if (timer) clearInterval(timer)
})
</script>

<style scoped>

@import '@/styles/page-styles.scss';

/* 养殖户统计卡片特殊样式 */
.farmer-stat {
  background: linear-gradient(135deg, rgba(100, 255, 150, 0.25), rgba(50, 200, 100, 0.35));
}

/* 布局调整 */
.farmer-grid {
  display: grid;
  grid-template-columns: 1fr 400px;
  gap: 20px;
  margin-bottom: 20px;
}

/* 环境监控仪表盘 */
.env-dashboard {
  background: linear-gradient(135deg, #0a1e3a, #0c2444);
  border-radius: 12px;
  padding: 20px;
}

.dashboard-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
}

.dashboard-title {
  color: #00ffff;
  font-size: 18px;
  font-weight: 600;
}

.dashboard-time {
  color: rgba(160, 208, 255, 0.7);
  font-size: 12px;
  background: rgba(0, 40, 80, 0.5);
  padding: 4px 8px;
  border-radius: 4px;
}

.env-gauges {
  display: flex;
  flex-direction: column;
  gap: 20px;
}

.gauge-item.large {
  background: rgba(0, 40, 80, 0.4);
  border: 1px solid rgba(0, 150, 255, 0.2);
  border-radius: 12px;
  padding: 20px;
}

.gauge-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 15px;
}

.gauge-title {
  color: #e0f7ff;
  font-size: 16px;
  font-weight: 600;
}

.gauge-display {
  text-align: center;
  margin-bottom: 10px;
}

.gauge-display .gauge-value {
  color: #00ffff;
  font-size: 48px;
  font-weight: 700;
  line-height: 1;
  margin-bottom: 5px;
}

.gauge-display .gauge-unit {
  color: rgba(160, 208, 255, 0.8);
  font-size: 14px;
}

.gauge-range {
  color: rgba(160, 208, 255, 0.6);
  font-size: 12px;
  text-align: center;
}

.gauge-grid {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 15px;
}

.gauge-item.small {
  background: rgba(0, 30, 60, 0.4);
  border: 1px solid rgba(0, 150, 255, 0.2);
  border-radius: 8px;
  padding: 15px;
}

.gauge-item.small .gauge-title {
  font-size: 14px;
  margin-bottom: 10px;
}

.gauge-item.small .gauge-display .gauge-value {
  font-size: 24px;
}

.env-alerts {
  margin-top: 20px;
  padding-top: 15px;
  border-top: 1px solid rgba(0, 150, 255, 0.2);
}

.alert-item {
  display: flex;
  align-items: center;
  gap: 10px;
  padding: 8px 12px;
  background: rgba(0, 40, 80, 0.4);
  border-radius: 6px;
  margin-bottom: 8px;
}

.alert-item span {
  color: #a0d0ff;
  font-size: 13px;
  flex: 1;
}

/* 病害预警 */
.disease-alerts {
  display: flex;
  flex-direction: column;
  gap: 15px;
}

.alert-item.critical {
  background: linear-gradient(135deg, rgba(255, 77, 79, 0.2), rgba(200, 40, 40, 0.3));
  border: 1px solid rgba(255, 77, 79, 0.3);
  border-radius: 8px;
  padding: 15px;
}

.alert-item.warning {
  background: linear-gradient(135deg, rgba(255, 170, 0, 0.2), rgba(200, 130, 0, 0.3));
  border: 1px solid rgba(255, 170, 0, 0.3);
  border-radius: 8px;
  padding: 15px;
}

.alert-item {
  display: flex;
  gap: 15px;
  align-items: center;
}

.alert-icon {
  font-size: 32px;
  width: 60px;
  height: 60px;
  display: flex;
  align-items: center;
  justify-content: center;
  background: rgba(255, 255, 255, 0.1);
  border-radius: 50%;
  flex-shrink: 0;
}

.alert-content {
  flex: 1;
}

.alert-title {
  color: #e0f7ff;
  font-size: 16px;
  font-weight: 600;
  margin-bottom: 5px;
}

.alert-desc {
  color: rgba(160, 208, 255, 0.9);
  font-size: 13px;
  line-height: 1.4;
  margin-bottom: 5px;
}

.alert-time {
  color: rgba(160, 208, 255, 0.6);
  font-size: 12px;
}

.alert-actions {
  flex-shrink: 0;
}

/* 待办任务 */
.todo-list {
  display: flex;
  flex-direction: column;
  gap: 12px;
  margin-bottom: 20px;
}

.todo-item {
  display: flex;
  gap: 15px;
  background: rgba(0, 30, 60, 0.4);
  border: 1px solid rgba(0, 150, 255, 0.2);
  border-radius: 8px;
  padding: 15px;
  transition: all 0.3s;
}

.todo-item:hover {
  transform: translateY(-2px);
  border-color: rgba(0, 200, 255, 0.4);
}

.todo-checkbox {
  display: flex;
  align-items: center;
}

.todo-content {
  flex: 1;
}

.todo-title {
  color: #e0f7ff;
  font-size: 15px;
  font-weight: 600;
  margin-bottom: 5px;
}

.todo-desc {
  color: rgba(160, 208, 255, 0.8);
  font-size: 13px;
  line-height: 1.4;
  margin-bottom: 8px;
}

.todo-meta {
  display: flex;
  gap: 15px;
  color: rgba(160, 208, 255, 0.6);
  font-size: 12px;
}

.meta-item {
  display: flex;
  align-items: center;
  gap: 4px;
}

.todo-actions {
  display: flex;
  gap: 5px;
  align-items: center;
}

.task-summary {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 15px;
  padding-top: 15px;
  border-top: 1px solid rgba(0, 150, 255, 0.2);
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

.summary-value.success {
  color: #00ff88;
}

/* 投喂计划 */
.feeding-plan {
  background: rgba(0, 30, 60, 0.4);
  border-radius: 8px;
  padding: 15px;
}

.plan-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 15px;
  padding-bottom: 10px;
  border-bottom: 1px solid rgba(0, 150, 255, 0.2);
}

.plan-title {
  color: #00ffff;
  font-size: 16px;
  font-weight: 600;
}

.plan-date {
  color: rgba(160, 208, 255, 0.7);
  font-size: 13px;
}

.feeding-table {
  margin-bottom: 15px;
}

.feeding-time,
.feeding-farm,
.feeding-amount {
  color: #a0d0ff;
  font-size: 13px;
  text-align: center;
}

.feeding-summary {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 15px;
  padding-top: 15px;
  border-top: 1px solid rgba(0, 150, 255, 0.2);
}

/* 补贴与政策 */
.subsidy-info {
  display: flex;
  flex-direction: column;
  gap: 20px;
}

.subsidy-item {
  background: rgba(0, 40, 80, 0.4);
  border: 1px solid rgba(0, 150, 255, 0.2);
  border-radius: 8px;
  padding: 15px;
}

.subsidy-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 12px;
  padding-bottom: 8px;
  border-bottom: 1px solid rgba(0, 150, 255, 0.2);
}

.subsidy-title {
  color: #e0f7ff;
  font-size: 16px;
  font-weight: 600;
}

.subsidy-content {
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.subsidy-amount {
  color: #ffaa00;
  font-size: 14px;
  font-weight: 600;
}

.subsidy-desc {
  color: rgba(160, 208, 255, 0.8);
  font-size: 13px;
  line-height: 1.4;
}

.subsidy-time {
  color: rgba(160, 208, 255, 0.6);
  font-size: 12px;
}

.policy-list {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.policy-item {
  display: flex;
  gap: 12px;
  background: rgba(0, 30, 60, 0.4);
  border: 1px solid rgba(0, 150, 255, 0.2);
  border-radius: 8px;
  padding: 12px;
  align-items: center;
}

.policy-icon {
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

.policy-content {
  flex: 1;
}

.policy-title {
  color: #e0f7ff;
  font-size: 14px;
  font-weight: 600;
  margin-bottom: 4px;
}

.policy-desc {
  color: rgba(160, 208, 255, 0.8);
  font-size: 12px;
  line-height: 1.4;
  margin-bottom: 4px;
}

.policy-deadline {
  color: rgba(160, 208, 255, 0.6);
  font-size: 11px;
}

.policy-actions {
  flex-shrink: 0;
}

/* 快捷操作 */
.quick-actions {
  background: rgba(0, 40, 80, 0.4);
  border: 1px solid rgba(0, 150, 255, 0.2);
  border-radius: 12px;
  padding: 20px;
  margin-top: 20px;
}

.actions-title {
  color: #00ffff;
  font-size: 16px;
  font-weight: 600;
  margin-bottom: 20px;
}

.actions-grid {
  display: grid;
  grid-template-columns: repeat(6, 1fr);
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
  transform: translateY(-5px);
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

.stats-grid {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 20px;
  margin-bottom: 30px;
  width: 100%;
} 

/* 响应式调整 */
@media (max-width: 1200px) {
    .stats-grid {
    grid-template-columns: repeat(2, 1fr); /* 2个卡片一行 */
  }
  .farmer-grid {
    grid-template-columns: 1fr;
  }

  .actions-grid {
    grid-template-columns: repeat(3, 1fr);
  }

  .gauge-grid {
    grid-template-columns: repeat(4, 1fr);
  }
}

@media (max-width: 768px) {
    .stats-grid {
    grid-template-columns: 1fr; /* 1个卡片一行 */
  }
  .actions-grid {
    grid-template-columns: repeat(2, 1fr);
  }

  .gauge-grid {
    grid-template-columns: repeat(2, 1fr);
  }

  .task-summary,
  .feeding-summary {
    grid-template-columns: repeat(2, 1fr);
  }

  .alert-item {
    flex-direction: column;
    align-items: flex-start;
    gap: 10px;
  }

  .alert-actions {
    width: 100%;
    display: flex;
    justify-content: flex-end;
  }

  .todo-item {
    flex-direction: column;
    align-items: flex-start;
    gap: 10px;
  }

  .todo-actions {
    width: 100%;
    display: flex;
    justify-content: flex-end;
  }
}

<<<<<<< HEAD
/* 示范点信息样式 */
.demo-site-info {
  display: flex;
  gap: 10px;
  margin-top: 10px;
}

=======
>>>>>>> 14f98122adc0e36a1614231645ab1e38410aaff0
@media (max-width: 768px) {
  .page-header {
    flex-direction: column;
    align-items: stretch;
    gap: 15px;
  }
  
  .header-content {
    text-align: center;
  }
  
<<<<<<< HEAD
  .demo-site-info {
    justify-content: center;
  }
  
=======
>>>>>>> 14f98122adc0e36a1614231645ab1e38410aaff0
  .header-actions {
    display: flex;
    flex-wrap: wrap;
    justify-content: center;
    gap: 8px;
  }
  
  .header-actions .el-button {
    flex: 1;
    min-width: 140px;
    max-width: calc(50% - 4px);
    margin: 0 !important;
  }
}

/* 调整表格在小屏幕下的显示 */
@media (max-width: 768px) {
  .feeding-table {
    overflow-x: auto;
    margin: 0 -8px;
    padding: 0 8px;
  }
  
  .feeding-table .el-table {
    min-width: 600px;
  }
  
  :deep(.el-table) {
    font-size: 12px;
  }
}

/* 优化极窄屏幕下的显示 */
@media (max-width: 480px) {
  .header-actions .el-button {
    min-width: 120px;
    padding: 8px 12px;
    font-size: 13px;
  }
  
  .actions-grid {
    grid-template-columns: 1fr !important;
  }
  
  .action-item {
    padding: 12px 5px;
  }
  
  .action-icon {
    font-size: 24px;
  }
}

/* 确保卡片自适应 */
.stat-item {
  min-width: 0; /* 防止内容溢出 */
  overflow: hidden; /* 防止内容溢出 */
}

/* =========== 调试代码（添加在最后） =========== */

/* 先测试基础样式是否生效 */
.page-container.test-debug {
  background-color: red !important;
}

/* 测试媒体查询是否生效 */
@media (max-width: 768px) {
  .page-header.debug-query {
    background-color: yellow !important;
  }
}

@media (max-width: 1200px) {
  .page-container {
    padding: 15px;
  }
  
  /* 当侧边栏缩小时，调整内容布局 */
  .stats-grid {
    grid-template-columns: repeat(2, 1fr) !important;
    gap: 15px;
  }
  
  .farmer-grid {
    grid-template-columns: 1fr !important;
    gap: 20px;
  }
  
  /* 确保内容不会被截断 */
  .tech-card {
    min-width: 0; /* 重要：允许卡片收缩 */
  }
}

@media (max-width: 992px) {
  .page-container {
    padding: 10px;
  }
  
  /* 优化页头按钮 */
  .page-header {
    flex-direction: column;
    gap: 15px;
  }
  
  .header-actions {
    display: flex;
    flex-wrap: wrap;
    gap: 8px;
  }
  
  .header-actions .el-button {
    flex: 1;
    min-width: 140px;
  }
  
  /* 优化表格显示 */
  .feeding-table {
    overflow-x: auto;
  }
  
  .feeding-table .el-table {
    min-width: 600px;
  }
}

@media (max-width: 768px) {
  .page-container {
    padding: 8px;
  }
  
  /* 单列显示统计卡片 */
  .stats-grid {
    grid-template-columns: 1fr !important;
  }
  
  /* 优化仪表盘 */
  .gauge-grid {
    grid-template-columns: 1fr !important;
  }
  
  .gauge-display .gauge-value {
    font-size: 32px;
  }
  
  /* 优化快捷操作 */
  .actions-grid {
    grid-template-columns: repeat(3, 1fr) !important;
  }
  
  /* 优化表格字体 */
  :deep(.el-table) {
    font-size: 12px;
  }
}

@media (max-width: 480px) {
  /* 进一步优化小屏幕 */
  .actions-grid {
    grid-template-columns: repeat(2, 1fr) !important;
  }
  
  .header-actions .el-button {
    min-width: 120px;
    padding: 8px 10px;
    font-size: 13px;
  }
  
  /* 垂直堆叠警告项 */
  .alert-item,
  .todo-item {
    flex-direction: column;
    align-items: stretch;
  }
  
  .alert-actions,
  .todo-actions {
    width: 100%;
    margin-top: 10px;
    display: flex;
    justify-content: flex-end;
  }
}
</style>

