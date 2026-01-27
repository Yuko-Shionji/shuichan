<template>
  <div class="page-container">
    <!-- 页面标题 -->
    <div class="page-header">
      <div class="header-content">
        <h1 class="page-title">供应链协同平台</h1>
        <p class="page-subtitle">整合供应链资源，实现上下游协同，优化供应链效率</p>
      </div>
      <div class="header-actions">
        <el-button type="primary" :icon="Refresh" @click="refreshData">刷新数据</el-button>
        <el-button type="warning" :icon="Plus" @click="addCollaboration">新增协同</el-button>
        <el-button type="success" :icon="Download" @click="exportReport">导出报告</el-button>
        <el-button type="info" :icon="Setting" @click="showSettings">设置</el-button>
      </div>
    </div>

    <!-- 供应链协同概览 -->
    <div class="stats-grid">
      <div class="stat-item supply-stat">
        <div class="stat-icon">🤝</div>
        <div class="stat-value">23个</div>
        <div class="stat-label">活跃协同</div>
        <div class="stat-trend positive">+5</div>
      </div>
      <div class="stat-item supply-stat">
        <div class="stat-icon">📈</div>
        <div class="stat-value">92%</div>
        <div class="stat-label">协同完成率</div>
        <div class="stat-trend positive">+3.5%</div>
      </div>
      <div class="stat-item supply-stat">
        <div class="stat-icon">⏱️</div>
        <div class="stat-value">48h</div>
        <div class="stat-label">平均响应时间</div>
        <div class="stat-trend negative">-2h</div>
      </div>
      <div class="stat-item supply-stat">
        <div class="stat-icon">💰</div>
        <div class="stat-value">¥128万</div>
        <div class="stat-label">协同交易额</div>
        <div class="stat-trend positive">+15.2%</div>
      </div>
    </div>

    <!-- 主要内容区域 -->
    <div class="content-grid">
      <!-- 左侧：协同项目 -->
      <div class="left-column">
        <div class="tech-card">
          <div class="card-header">
            <h3>协同项目管理</h3>
            <div class="card-actions">
              <el-input v-model="projectSearch" placeholder="搜索协同项目..." size="small" style="width: 200px;" clearable>
                <template #prefix>
                  <el-icon><Search /></el-icon>
                </template>
              </el-input>
              <el-select v-model="projectStatus" size="small" style="width: 120px;">
                <el-option label="全部" value="all" />
                <el-option label="进行中" value="active" />
                <el-option label="已完成" value="completed" />
                <el-option label="待开始" value="pending" />
              </el-select>
            </div>
          </div>
          <div class="card-body">
            <div class="project-table">
              <el-table :data="filteredProjects" class="data-table" style="width: 100%" stripe>
                <el-table-column prop="name" label="项目名称" min-width="180">
                  <template #default="scope">
                    <div class="project-info">
                      <div class="project-name">{{ scope.row.name }}</div>
                      <div class="project-type">{{ scope.row.type }}</div>
                    </div>
                  </template>
                </el-table-column>
                <el-table-column prop="partners" label="参与方" width="200">
                  <template #default="scope">
                    <div class="partners-list">
                      <div v-for="(partner, index) in scope.row.partners" :key="index" class="partner-tag">
                        {{ partner }}
                      </div>
                    </div>
                  </template>
                </el-table-column>
                <el-table-column prop="status" label="状态" width="100">
                  <template #default="scope">
                    <el-tag :type="getStatusType(scope.row.status)">
                      {{ scope.row.status }}
                    </el-tag>
                  </template>
                </el-table-column>
                <el-table-column prop="startDate" label="开始日期" width="120" />
                <el-table-column prop="endDate" label="结束日期" width="120" />
                <el-table-column label="操作" width="150" fixed="right">
                  <template #default="scope">
                    <el-button size="small" @click="viewProject(scope.row)">详情</el-button>
                    <el-button size="small" type="primary" @click="manageProject(scope.row)">管理</el-button>
                  </template>
                </el-table-column>
              </el-table>
            </div>
          </div>
        </div>

        <!-- 协同绩效分析 -->
        <div class="tech-card">
          <div class="card-header">
            <h3>协同绩效分析</h3>
            <div class="card-actions">
              <el-select v-model="analysisPeriod" size="small" style="width: 120px;">
                <el-option label="近7天" value="7" />
                <el-option label="近30天" value="30" />
                <el-option label="近90天" value="90" />
              </el-select>
              <el-button type="text" :icon="Refresh" @click="refreshAnalysis">刷新</el-button>
            </div>
          </div>
          <div class="card-body">
            <div class="performance-dashboard">
              <div class="dashboard-grid">
                <div class="performance-item">
                  <div class="performance-title">协同效率</div>
                  <div class="performance-value">85%</div>
                  <div class="performance-trend positive">+5.2%</div>
                </div>
                <div class="performance-item">
                  <div class="performance-title">成本节约</div>
                  <div class="performance-value">¥15.8万</div>
                  <div class="performance-trend positive">+12.5%</div>
                </div>
                <div class="performance-item">
                  <div class="performance-title">交付准时率</div>
                  <div class="performance-value">92%</div>
                  <div class="performance-trend positive">+3.8%</div>
                </div>
                <div class="performance-item">
                  <div class="performance-title">客户满意度</div>
                  <div class="performance-value">4.8/5.0</div>
                  <div class="performance-trend positive">+0.2</div>
                </div>
              </div>
            </div>
          </div>
        </div>
      </div>

      <!-- 右侧：实时协同 -->
      <div class="right-column">
        <!-- 实时协同动态 -->
        <div class="tech-card">
          <div class="card-header">
            <h3>实时协同动态</h3>
            <div class="card-actions">
              <el-button type="text" :icon="Bell" @click="viewNotifications">通知</el-button>
            </div>
          </div>
          <div class="card-body">
            <div class="activity-feed">
              <div class="activity-item">
                <div class="activity-icon">📦</div>
                <div class="activity-content">
                  <div class="activity-title">恒兴惠州养殖基地</div>
                  <div class="activity-desc">饲料采购协同已完成，预计明天送达</div>
                  <div class="activity-time">10分钟前</div>
                </div>
              </div>
              <div class="activity-item">
                <div class="activity-icon">🚚</div>
                <div class="activity-content">
                  <div class="activity-title">太二河源水产公司</div>
                  <div class="activity-desc">产品运输协同已开始，预计后天到达</div>
                  <div class="activity-time">30分钟前</div>
                </div>
              </div>
              <div class="activity-item">
                <div class="activity-icon">🤝</div>
                <div class="activity-content">
                  <div class="activity-title">恒兴南沙养殖基地</div>
                  <div class="activity-desc">与供应商达成新的协同协议</div>
                  <div class="activity-time">1小时前</div>
                </div>
              </div>
              <div class="activity-item">
                <div class="activity-icon">📈</div>
                <div class="activity-content">
                  <div class="activity-title">系统通知</div>
                  <div class="activity-desc">本周协同完成率达到85%，创历史新高</div>
                  <div class="activity-time">2小时前</div>
                </div>
              </div>
            </div>
          </div>
        </div>

        <!-- 协同伙伴管理 -->
        <div class="tech-card">
          <div class="card-header">
            <h3>协同伙伴管理</h3>
            <div class="card-actions">
              <el-button type="text" :icon="Plus" @click="addPartner">添加伙伴</el-button>
            </div>
          </div>
          <div class="card-body">
            <div class="partner-list">
              <div class="partner-item">
                <div class="partner-info">
                  <div class="partner-name">恒兴集团</div>
                  <div class="partner-type">供应商</div>
                </div>
                <div class="partner-stats">
                  <div class="stat">协同: 15次</div>
                  <div class="stat">满意度: 4.9</div>
                </div>
                <div class="partner-actions">
                  <el-button size="small" type="text" @click="viewPartner('恒兴集团')">详情</el-button>
                </div>
              </div>
              <div class="partner-item">
                <div class="partner-info">
                  <div class="partner-name">太二酸菜鱼</div>
                  <div class="partner-type">采购商</div>
                </div>
                <div class="partner-stats">
                  <div class="stat">协同: 12次</div>
                  <div class="stat">满意度: 4.8</div>
                </div>
                <div class="partner-actions">
                  <el-button size="small" type="text" @click="viewPartner('太二酸菜鱼')">详情</el-button>
                </div>
              </div>
              <div class="partner-item">
                <div class="partner-info">
                  <div class="partner-name">顺丰物流</div>
                  <div class="partner-type">物流商</div>
                </div>
                <div class="partner-stats">
                  <div class="stat">协同: 8次</div>
                  <div class="stat">满意度: 4.7</div>
                </div>
                <div class="partner-actions">
                  <el-button size="small" type="text" @click="viewPartner('顺丰物流')">详情</el-button>
                </div>
              </div>
            </div>
          </div>
        </div>

        <!-- 协同任务 -->
        <div class="tech-card">
          <div class="card-header">
            <h3>协同任务</h3>
            <div class="card-actions">
              <el-button type="text" :icon="Refresh" @click="refreshTasks">刷新</el-button>
            </div>
          </div>
          <div class="card-body">
            <div class="task-list">
              <div class="task-item">
                <div class="task-checkbox">
                  <el-checkbox v-model="task1" />
                </div>
                <div class="task-content">
                  <div class="task-title">确认饲料订单</div>
                  <div class="task-desc">恒兴惠州养殖基地饲料采购</div>
                  <div class="task-time">截止: 今天 18:00</div>
                </div>
              </div>
              <div class="task-item">
                <div class="task-checkbox">
                  <el-checkbox v-model="task2" />
                </div>
                <div class="task-content">
                  <div class="task-title">安排物流配送</div>
                  <div class="task-desc">太二河源产品运输</div>
                  <div class="task-time">截止: 明天 10:00</div>
                </div>
              </div>
              <div class="task-item">
                <div class="task-checkbox">
                  <el-checkbox v-model="task3" />
                </div>
                <div class="task-content">
                  <div class="task-title">更新库存信息</div>
                  <div class="task-desc">恒兴南沙养殖基地</div>
                  <div class="task-time">截止: 明天 12:00</div>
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
        <div class="action-item" @click="quickAction('newProject')">
          <div class="action-icon">📋</div>
          <div class="action-text">新建协同</div>
        </div>
        <div class="action-item" @click="quickAction('invitePartner')">
          <div class="action-icon">🤝</div>
          <div class="action-text">邀请伙伴</div>
        </div>
        <div class="action-item" @click="quickAction('viewReports')">
          <div class="action-icon">📊</div>
          <div class="action-text">查看报表</div>
        </div>
        <div class="action-item" @click="quickAction('systemSettings')">
          <div class="action-icon">⚙️</div>
          <div class="action-text">系统设置</div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted, onUnmounted } from 'vue'
import { Refresh, Plus, Download, Setting, Search, Bell } from '@element-plus/icons-vue'
import { ElMessage, ElMessageBox } from 'element-plus'

// 数据
const projectSearch = ref('')
const projectStatus = ref('all')
const analysisPeriod = ref('30')
const task1 = ref(false)
const task2 = ref(false)
const task3 = ref(false)

// 协同项目数据
const projects = reactive([
  {
    id: 1,
    name: '恒兴惠州饲料采购协同',
    type: '采购协同',
    partners: ['恒兴集团', '顺丰物流'],
    status: '进行中',
    startDate: '2024-01-10',
    endDate: '2024-01-15'
  },
  {
    id: 2,
    name: '太二河源产品运输协同',
    type: '物流协同',
    partners: ['太二酸菜鱼', '顺丰物流'],
    status: '进行中',
    startDate: '2024-01-12',
    endDate: '2024-01-16'
  },
  {
    id: 3,
    name: '恒兴南沙库存管理协同',
    type: '库存协同',
    partners: ['恒兴集团', '太二酸菜鱼'],
    status: '已完成',
    startDate: '2024-01-05',
    endDate: '2024-01-10'
  }
])

// 计算属性
const filteredProjects = computed(() => {
  let result = projects
  if (projectSearch.value) {
    const query = projectSearch.value.toLowerCase()
    result = result.filter(item =>
      item.name.toLowerCase().includes(query) ||
      item.type.toLowerCase().includes(query)
    )
  }
  if (projectStatus.value !== 'all') {
    result = result.filter(item => {
      switch (projectStatus.value) {
        case 'active': return item.status === '进行中'
        case 'completed': return item.status === '已完成'
        case 'pending': return item.status === '待开始'
        default: return true
      }
    })
  }
  return result
})

// 方法
const getStatusType = (status) => {
  const statusMap = {
    '进行中': 'warning',
    '已完成': 'success',
    '待开始': 'info'
  }
  return statusMap[status] || 'default'
}

const refreshData = () => {
  ElMessage.success('供应链协同数据已刷新')
}

const addCollaboration = () => {
  ElMessageBox.prompt('请输入协同项目名称', '新增协同项目', {
    confirmButtonText: '确定',
    cancelButtonText: '取消'
  }).then(({ value }) => {
    if (value) {
      ElMessage.success(`协同项目"${value}"已添加`)
    }
  })
}

const exportReport = () => {
  ElMessage.success('供应链协同报告导出成功')
}

const showSettings = () => {
  ElMessage.info('供应链协同设置功能开发中...')
}

const viewProject = (project) => {
  ElMessage.info(`查看协同项目: ${project.name}`)
}

const manageProject = (project) => {
  ElMessage.info(`管理协同项目: ${project.name}`)
}

const refreshAnalysis = () => {
  ElMessage.success('绩效分析数据已刷新')
}

const viewNotifications = () => {
  ElMessage.info('查看协同通知')
}

const addPartner = () => {
  ElMessageBox.prompt('请输入伙伴名称', '添加协同伙伴', {
    confirmButtonText: '确定',
    cancelButtonText: '取消'
  }).then(({ value }) => {
    if (value) {
      ElMessage.success(`协同伙伴"${value}"已添加`)
    }
  })
}

const viewPartner = (partner) => {
  ElMessage.info(`查看协同伙伴: ${partner}`)
}

const refreshTasks = () => {
  ElMessage.success('协同任务已刷新')
}

const quickAction = (action) => {
  const actionMap = {
    'newProject': '新建协同',
    'invitePartner': '邀请伙伴',
    'viewReports': '查看报表',
    'systemSettings': '系统设置'
  }
  ElMessage.info(`执行快捷操作: ${actionMap[action]}`)
}

// 生命周期
onMounted(() => {
  console.log('供应链协同平台组件已挂载')
})

onUnmounted(() => {
  console.log('供应链协同平台组件已卸载')
})
</script>

<style scoped>
@import '@/styles/page-styles.scss';

/* 供应链统计卡片特殊样式 */
.supply-stat {
  background: linear-gradient(135deg, rgba(100, 150, 255, 0.25), rgba(50, 100, 200, 0.35));
}

/* 布局调整 */
.content-grid {
  display: grid;
  grid-template-columns: 1fr 400px;
  gap: 20px;
  margin-bottom: 20px;
}

/* 项目信息样式 */
.project-info {
  line-height: 1.4;
}

.project-name {
  color: #e0f7ff;
  font-weight: 500;
}

.project-type {
  color: rgba(160, 208, 255, 0.6);
  font-size: 11px;
}

/* 伙伴列表样式 */
.partners-list {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
}

.partner-tag {
  background: rgba(0, 100, 200, 0.3);
  color: #a0d0ff;
  padding: 4px 8px;
  border-radius: 4px;
  font-size: 12px;
}

/* 绩效仪表板 */
.performance-dashboard {
  background: linear-gradient(135deg, #0a1e3a, #0c2444);
  border-radius: 12px;
  padding: 20px;
}

.dashboard-grid {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 15px;
}

.performance-item {
  background: rgba(0, 40, 80, 0.4);
  border: 1px solid rgba(0, 150, 255, 0.2);
  border-radius: 8px;
  padding: 15px;
  text-align: center;
}

.performance-title {
  color: rgba(160, 208, 255, 0.8);
  font-size: 13px;
  margin-bottom: 8px;
}

.performance-value {
  color: #00ffff;
  font-size: 24px;
  font-weight: 700;
  margin-bottom: 4px;
}

.performance-trend {
  font-size: 12px;
}

.performance-trend.positive {
  color: #00ff88;
}

/* 活动动态样式 */
.activity-feed {
  display: flex;
  flex-direction: column;
  gap: 15px;
}

.activity-item {
  display: flex;
  gap: 15px;
  background: rgba(0, 30, 60, 0.4);
  border: 1px solid rgba(0, 150, 255, 0.2);
  border-radius: 8px;
  padding: 15px;
}

.activity-icon {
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

.activity-content {
  flex: 1;
}

.activity-title {
  color: #e0f7ff;
  font-size: 14px;
  font-weight: 600;
  margin-bottom: 4px;
}

.activity-desc {
  color: rgba(160, 208, 255, 0.8);
  font-size: 13px;
  line-height: 1.4;
  margin-bottom: 4px;
}

.activity-time {
  color: rgba(160, 208, 255, 0.6);
  font-size: 11px;
}

/* 伙伴管理样式 */
.partner-list {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.partner-item {
  display: flex;
  gap: 15px;
  background: rgba(0, 30, 60, 0.4);
  border: 1px solid rgba(0, 150, 255, 0.2);
  border-radius: 8px;
  padding: 15px;
  align-items: center;
}

.partner-info {
  flex: 1;
}

.partner-name {
  color: #e0f7ff;
  font-size: 14px;
  font-weight: 600;
  margin-bottom: 4px;
}

.partner-type {
  color: rgba(160, 208, 255, 0.6);
  font-size: 12px;
}

.partner-stats {
  display: flex;
  flex-direction: column;
  gap: 4px;
  align-items: flex-end;
}

.partner-stats .stat {
  color: rgba(160, 208, 255, 0.8);
  font-size: 12px;
}

/* 任务列表样式 */
.task-list {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.task-item {
  display: flex;
  gap: 15px;
  background: rgba(0, 30, 60, 0.4);
  border: 1px solid rgba(0, 150, 255, 0.2);
  border-radius: 8px;
  padding: 15px;
  align-items: flex-start;
}

.task-checkbox {
  display: flex;
  align-items: center;
  margin-top: 2px;
}

.task-content {
  flex: 1;
}

.task-title {
  color: #e0f7ff;
  font-size: 14px;
  font-weight: 600;
  margin-bottom: 4px;
}

.task-desc {
  color: rgba(160, 208, 255, 0.8);
  font-size: 12px;
  line-height: 1.4;
  margin-bottom: 4px;
}

.task-time {
  color: rgba(160, 208, 255, 0.6);
  font-size: 11px;
}

/* 快捷操作样式 */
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
  grid-template-columns: repeat(4, 1fr);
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
  transform: translateY(-2px);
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

/* 响应式调整 */
@media (max-width: 1200px) {
  .content-grid {
    grid-template-columns: 1fr;
  }

  .actions-grid {
    grid-template-columns: repeat(2, 1fr);
  }

  .dashboard-grid {
    grid-template-columns: repeat(2, 1fr);
  }
}

@media (max-width: 768px) {
  .actions-grid {
    grid-template-columns: 1fr;
  }

  .dashboard-grid {
    grid-template-columns: 1fr;
  }

  .partner-item {
    flex-direction: column;
    align-items: flex-start;
    gap: 10px;
  }

  .partner-stats {
    width: 100%;
    flex-direction: row;
    justify-content: space-between;
  }
}
</style>
