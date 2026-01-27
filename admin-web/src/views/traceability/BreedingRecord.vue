<template>
  <div class="page-container">
    <!-- 页面标题 -->
    <div class="page-header">
      <div class="header-content">
        <h1 class="page-title">养殖过程记录</h1>
        <p class="page-subtitle">实时记录养殖全流程，确保操作规范、数据准确、过程可追溯</p>
      </div>
      <div class="header-actions">
        <el-button type="primary" :icon="Plus" @click="addRecord">新增记录</el-button>
        <el-button type="success" :icon="Download" @click="exportReport">导出报告</el-button>
        <el-button type="warning" :icon="Filter" @click="showFilter">筛选</el-button>
        <el-button type="info" :icon="Refresh" @click="refreshData">刷新</el-button>
      </div>
    </div>

    <!-- 养殖统计概览 -->
    <div class="stats-grid">
      <div class="stat-item breeding-stat">
        <div class="stat-icon">📝</div>
        <div class="stat-value">1,842</div>
        <div class="stat-label">操作记录</div>
        <div class="stat-trend positive">+28</div>
      </div>
      <div class="stat-item breeding-stat">
        <div class="stat-icon">✅</div>
        <div class="stat-value">96.8%</div>
        <div class="stat-label">规范操作率</div>
        <div class="stat-trend positive">+1.5%</div>
      </div>
      <div class="stat-item breeding-stat">
        <div class="stat-icon">👥</div>
        <div class="stat-value">15</div>
        <div class="stat-label">操作人员</div>
        <div class="stat-trend neutral">+2</div>
      </div>
      <div class="stat-item breeding-stat">
        <div class="stat-icon">📸</div>
        <div class="stat-value">85.3%</div>
        <div class="stat-label">凭证完备率</div>
        <div class="stat-trend positive">+2.8%</div>
      </div>
    </div>

    <!-- 主要内容区域 -->
    <div class="content-grid breeding-grid">
      <!-- 左侧：记录表格 -->
      <div class="left-column">
        <div class="tech-card">
          <div class="card-header">
            <h3>养殖操作记录</h3>
            <div class="card-actions">
              <el-input v-model="searchQuery" placeholder="搜索记录..." size="small" style="width: 160px;" clearable>
                <template #prefix>
                  <el-icon><Search /></el-icon>
                </template>
              </el-input>
              <el-select v-model="recordType" size="small" style="width: 120px;">
                <el-option label="全部类型" value="all" />
                <el-option label="投喂" value="feeding" />
                <el-option label="换水" value="waterChange" />
                <el-option label="用药" value="medication" />
                <el-option label="检测" value="inspection" />
                <el-option label="捕捞" value="fishing" />
              </el-select>
              <el-select v-model="dateRange" size="small" style="width: 140px;">
                <el-option label="今天" value="today" />
                <el-option label="最近7天" value="7days" />
                <el-option label="最近30天" value="30days" />
                <el-option label="自定义" value="custom" />
              </el-select>
            </div>
          </div>
          <div class="card-body">
            <div class="record-table">
              <el-table :data="filteredRecords" class="data-table" style="width: 100%" stripe v-loading="loading">
                <el-table-column type="selection" width="55" />
                <el-table-column prop="date" label="日期" width="120" sortable>
                  <template #default="scope">
                    <div class="date-display">
                      <div class="date-day">{{ scope.row.day }}</div>
                      <div class="date-time">{{ scope.row.time }}</div>
                    </div>
                  </template>
                </el-table-column>
                <el-table-column prop="operation" label="操作类型" width="100">
                  <template #default="scope">
                    <el-tag :type="getOperationTag(scope.row.operation)" size="small">
                      {{ scope.row.operation }}
                    </el-tag>
                  </template>
                </el-table-column>
                <el-table-column prop="details" label="操作详情" min-width="200">
                  <template #default="scope">
                    <div class="details-content">
                      <div class="details-title">{{ scope.row.title }}</div>
                      <div class="details-desc">{{ scope.row.description }}</div>
                    </div>
                  </template>
                </el-table-column>
                <el-table-column prop="operator" label="操作人" width="120">
                  <template #default="scope">
                    <div class="operator-info">
                      <div class="operator-name">{{ scope.row.operator }}</div>
                      <div class="operator-role">{{ scope.row.role }}</div>
                    </div>
                  </template>
                </el-table-column>
                <el-table-column prop="proof" label="凭证" width="100">
                  <template #default="scope">
                    <div class="proof-status" :class="scope.row.proofStatus">
                      {{ scope.row.proofText }}
                    </div>
                  </template>
                </el-table-column>
                <el-table-column prop="status" label="状态" width="100">
                  <template #default="scope">
                    <el-tag :type="getStatusTag(scope.row.status)" size="small">
                      {{ scope.row.status }}
                    </el-tag>
                  </template>
                </el-table-column>
                <el-table-column label="操作" width="150" fixed="right">
                  <template #default="scope">
                    <el-button size="small" @click="viewRecord(scope.row)">查看</el-button>
                    <el-button size="small" type="primary" @click="editRecord(scope.row)">编辑</el-button>
                    <el-button size="small" type="danger" @click="deleteRecord(scope.row)" v-if="scope.row.editable">
                      删除
                    </el-button>
                  </template>
                </el-table-column>
              </el-table>

              <div class="table-footer">
                <div class="table-summary">
                  共 {{ filteredRecords.length }} 条记录，规范率:
                  <span class="summary-value success">{{ complianceRate }}%</span>
                </div>
                <el-pagination
                    v-model:current-page="currentPage"
                    v-model:page-size="pageSize"
                    :page-sizes="[10, 20, 50, 100]"
                    :total="filteredRecords.length"
                    layout="total, sizes, prev, pager, next, jumper"
                />
              </div>
            </div>
          </div>
        </div>
      </div>

      <!-- 右侧：统计图表 -->
      <div class="right-column">
        <!-- 操作类型分布 -->
        <div class="tech-card">
          <div class="card-header">
            <h3>操作类型分布</h3>
            <div class="card-actions">
              <el-select v-model="chartPeriod" size="small" style="width: 120px;">
                <el-option label="今日" value="today" />
                <el-option label="本周" value="week" />
                <el-option label="本月" value="month" />
              </el-select>
            </div>
          </div>
          <div class="card-body">
            <div class="operation-chart">
              <div class="chart-header">
                <div class="chart-title">操作频率分析</div>
                <div class="chart-time">统计时间: {{ chartTime }}</div>
              </div>

              <div class="chart-bars">
                <div v-for="item in operationStats" :key="item.type" class="chart-bar-item">
                  <div class="bar-label">{{ item.type }}</div>
                  <div class="bar-container">
                    <div class="bar-value" :style="{ width: item.percentage + '%' }" :class="item.type">
                      <span class="bar-count">{{ item.count }}</span>
                    </div>
                  </div>
                  <div class="bar-percentage">{{ item.percentage }}%</div>
                </div>
              </div>

              <div class="chart-legend">
                <div class="legend-title">操作类型颜色</div>
                <div class="legend-items">
                  <div class="legend-item">
                    <span class="legend-color feeding"></span>
                    <span class="legend-text">投喂</span>
                  </div>
                  <div class="legend-item">
                    <span class="legend-color waterChange"></span>
                    <span class="legend-text">换水</span>
                  </div>
                  <div class="legend-item">
                    <span class="legend-color medication"></span>
                    <span class="legend-text">用药</span>
                  </div>
                  <div class="legend-item">
                    <span class="legend-color inspection"></span>
                    <span class="legend-text">检测</span>
                  </div>
                  <div class="legend-item">
                    <span class="legend-color fishing"></span>
                    <span class="legend-text">捕捞</span>
                  </div>
                </div>
              </div>
            </div>
          </div>
        </div>

        <!-- 操作人员排行 -->
        <div class="tech-card">
          <div class="card-header">
            <h3>操作人员排行</h3>
            <div class="card-actions">
              <el-button type="text" :icon="Trophy" @click="showRanking">查看详情</el-button>
            </div>
          </div>
          <div class="card-body">
            <div class="ranking-list">
              <div v-for="(operator, index) in topOperators" :key="operator.id" class="ranking-item">
                <div class="ranking-rank" :class="getRankClass(index)">
                  {{ index + 1 }}
                </div>
                <div class="ranking-avatar">
                  <div class="avatar-icon">👤</div>
                </div>
                <div class="ranking-info">
                  <div class="ranking-name">{{ operator.name }}</div>
                  <div class="ranking-role">{{ operator.role }}</div>
                </div>
                <div class="ranking-stats">
                  <div class="stat-value">{{ operator.recordCount }}</div>
                  <div class="stat-label">操作次数</div>
                </div>
                <div class="ranking-score" :class="getScoreClass(operator.complianceRate)">
                  {{ operator.complianceRate }}%
                </div>
              </div>
            </div>
          </div>
        </div>

        <!-- 今日提醒 -->
        <div class="tech-card">
          <div class="card-header">
            <h3>今日养殖提醒</h3>
            <div class="card-actions">
              <el-button type="text" :icon="Bell" @click="viewAllReminders">全部</el-button>
            </div>
          </div>
          <div class="card-body">
            <div class="reminder-list">
              <div v-for="reminder in todaysReminders" :key="reminder.id" class="reminder-item">
                <div class="reminder-icon" :class="reminder.priority">
                  <el-icon v-if="reminder.priority === 'high'"><Warning /></el-icon>
                  <el-icon v-else><InfoFilled /></el-icon>
                </div>
                <div class="reminder-content">
                  <div class="reminder-title">{{ reminder.title }}</div>
                  <div class="reminder-desc">{{ reminder.description }}</div>
                </div>
                <div class="reminder-time">{{ reminder.time }}</div>
              </div>
            </div>

            <div class="reminder-summary">
              <div class="summary-item">
                <span class="summary-label">待处理:</span>
                <span class="summary-value warning">{{ pendingCount }}</span>
              </div>
              <div class="summary-item">
                <span class="summary-label">已完成:</span>
                <span class="summary-value success">{{ completedCount }}</span>
              </div>
              <div class="summary-item">
                <span class="summary-label">超时:</span>
                <span class="summary-value danger">{{ overdueCount }}</span>
              </div>
            </div>
          </div>
        </div>
      </div>
    </div>

    <!-- 控制面板 -->
    <div class="control-panel">
      <div class="panel-title">记录设置</div>
      <div class="panel-controls">
        <div class="control-group">
          <div class="control-label">自动保存间隔</div>
          <el-select v-model="autoSaveInterval" size="small" style="width: 140px;">
            <el-option label="5分钟" value="5" />
            <el-option label="10分钟" value="10" />
            <el-option label="15分钟" value="15" />
            <el-option label="30分钟" value="30" />
          </el-select>
        </div>
        <div class="control-group">
          <div class="control-label">必填项验证</div>
          <el-switch v-model="requiredValidation" active-text="启用" inactive-text="禁用" />
        </div>
        <div class="control-group">
          <div class="control-label">照片水印</div>
          <el-switch v-model="photoWatermark" active-text="启用" inactive-text="禁用" />
        </div>
        <div class="control-group">
          <div class="control-label">操作审核</div>
          <el-select v-model="reviewLevel" size="small" style="width: 140px;">
            <el-option label="无需审核" value="none" />
            <el-option label="关键操作" value="critical" />
            <el-option label="全部操作" value="all" />
          </el-select>
        </div>
        <div class="control-group">
          <div class="control-label">提醒阈值</div>
          <el-input-number v-model="reminderThreshold" :min="0" :max="100" :step="5" size="small" />
          <span style="color: #a0d0ff; margin-left: 8px;">%</span>
        </div>
        <el-button type="primary" :icon="Setting" @click="saveSettings">保存设置</el-button>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import {
  Plus, Download, Filter, Refresh, Search,
  Trophy, Bell, Warning, InfoFilled, Setting
} from '@element-plus/icons-vue'
import { ElMessage, ElMessageBox } from 'element-plus'

// 数据
const searchQuery = ref('')
const recordType = ref('all')
const dateRange = ref('7days')
const chartPeriod = ref('week')
const currentPage = ref(1)
const pageSize = ref(20)
const loading = ref(false)

// 设置
const autoSaveInterval = ref('10')
const requiredValidation = ref(true)
const photoWatermark = ref(true)
const reviewLevel = ref('critical')
const reminderThreshold = ref(80)

// 养殖记录数据
const records = reactive([
  {
    id: 1,
    date: '2025-11-25',
    day: '11月25日',
    time: '08:30',
    operation: '投喂',
    title: '常规饲料投喂',
<<<<<<< HEAD
    description: '恒兴惠州示范点：使用大黄鱼专用饲料，投喂量15kg',
=======
    description: '使用大黄鱼专用饲料，投喂量15kg',
>>>>>>> 14f98122adc0e36a1614231645ab1e38410aaff0
    operator: '张三',
    role: '养殖员',
    proof: 'photo1.jpg',
    proofStatus: 'uploaded',
    proofText: '已上传',
    status: '已完成',
    editable: false
  },
  {
    id: 2,
    date: '2025-11-25',
    day: '11月25日',
    time: '09:15',
    operation: '检测',
    title: '水质检测',
<<<<<<< HEAD
    description: '太二河源示范点：pH值7.2，溶氧量8.5mg/L，氨氮0.2mg/L',
=======
    description: 'pH值7.2，溶氧量8.5mg/L，氨氮0.2mg/L',
>>>>>>> 14f98122adc0e36a1614231645ab1e38410aaff0
    operator: '李四',
    role: '技术员',
    proof: 'test_result.pdf',
    proofStatus: 'uploaded',
    proofText: '已上传',
    status: '已完成',
    editable: true
  },
  {
    id: 3,
    date: '2025-11-25',
    day: '11月25日',
    time: '10:30',
    operation: '换水',
    title: '定期换水',
<<<<<<< HEAD
    description: '恒兴南沙示范点：更换30%水体，添加益生菌',
=======
    description: '更换30%水体，添加益生菌',
>>>>>>> 14f98122adc0e36a1614231645ab1e38410aaff0
    operator: '王五',
    role: '养殖员',
    proof: '',
    proofStatus: 'pending',
    proofText: '待上传',
    status: '进行中',
    editable: true
  },
  {
    id: 4,
    date: '2025-11-24',
    day: '11月24日',
    time: '14:20',
    operation: '用药',
    title: '疾病预防',
<<<<<<< HEAD
    description: '太二佛山示范点：添加抗生素预防细菌感染',
=======
    description: '添加抗生素预防细菌感染',
>>>>>>> 14f98122adc0e36a1614231645ab1e38410aaff0
    operator: '赵六',
    role: '技术员',
    proof: 'medicine_record.jpg',
    proofStatus: 'uploaded',
    proofText: '已上传',
    status: '已完成',
    editable: false
  },
  {
    id: 5,
    date: '2025-11-24',
    day: '11月24日',
    time: '16:45',
    operation: '投喂',
    title: '营养补充',
<<<<<<< HEAD
    description: '恒兴番禺示范点：添加维生素补充剂',
=======
    description: '添加维生素补充剂',
>>>>>>> 14f98122adc0e36a1614231645ab1e38410aaff0
    operator: '张三',
    role: '养殖员',
    proof: '',
    proofStatus: 'missing',
    proofText: '缺失',
    status: '待审核',
    editable: true
  },
  {
    id: 6,
    date: '2025-11-23',
    day: '11月23日',
    time: '09:00',
    operation: '捕捞',
    title: '样品捕捞',
<<<<<<< HEAD
    description: '太二河源示范点：抽取样品检测生长情况',
=======
    description: '抽取样品检测生长情况',
>>>>>>> 14f98122adc0e36a1614231645ab1e38410aaff0
    operator: '李四',
    role: '技术员',
    proof: 'sample_photo.jpg',
    proofStatus: 'uploaded',
    proofText: '已上传',
    status: '已完成',
    editable: false
  },
  {
    id: 7,
    date: '2025-11-23',
    day: '11月23日',
    time: '11:30',
    operation: '检测',
    title: '生长监测',
<<<<<<< HEAD
    description: '恒兴惠州示范点：平均体重达到250g，健康状态良好',
=======
    description: '平均体重达到250g，健康状态良好',
>>>>>>> 14f98122adc0e36a1614231645ab1e38410aaff0
    operator: '王五',
    role: '养殖员',
    proof: 'growth_data.xlsx',
    proofStatus: 'uploaded',
    proofText: '已上传',
    status: '已完成',
    editable: true
  },
  {
    id: 8,
    date: '2025-11-22',
    day: '11月22日',
    time: '15:15',
    operation: '换水',
    title: '紧急换水',
<<<<<<< HEAD
    description: '太二佛山示范点：发现水质异常，紧急更换50%水体',
=======
    description: '发现水质异常，紧急更换50%水体',
>>>>>>> 14f98122adc0e36a1614231645ab1e38410aaff0
    operator: '赵六',
    role: '技术员',
    proof: 'water_test.pdf',
    proofStatus: 'uploaded',
    proofText: '已上传',
    status: '已完成',
    editable: false
  }
])

// 操作类型统计
const operationStats = reactive([
  { type: '投喂', count: 256, percentage: 32 },
  { type: '换水', count: 128, percentage: 16 },
  { type: '用药', count: 64, percentage: 8 },
  { type: '检测', count: 192, percentage: 24 },
  { type: '捕捞', count: 160, percentage: 20 }
])

// 操作人员排行
const topOperators = reactive([
  { id: 1, name: '张三', role: '养殖员', recordCount: 356, complianceRate: 98.5 },
  { id: 2, name: '李四', role: '技术员', recordCount: 284, complianceRate: 99.2 },
  { id: 3, name: '王五', role: '养殖员', recordCount: 215, complianceRate: 95.8 },
  { id: 4, name: '赵六', role: '技术员', recordCount: 192, complianceRate: 97.3 },
  { id: 5, name: '孙七', role: '质检员', recordCount: 156, complianceRate: 99.8 }
])

// 今日提醒
const todaysReminders = reactive([
<<<<<<< HEAD
  { id: 1, title: '饲料库存检查', description: '恒兴惠州示范点：大黄鱼饲料库存不足20%，需要补充', time: '09:00', priority: 'high' },
  { id: 2, title: '水质监测', description: '太二河源示范点：每日例行水质检测', time: '10:00', priority: 'normal' },
  { id: 3, title: '设备维护', description: '恒兴南沙示范点：养殖设备月度维护检查', time: '14:00', priority: 'high' },
  { id: 4, title: '生长记录', description: '太二佛山示范点：记录本周生长数据', time: '16:00', priority: 'normal' }
=======
  { id: 1, title: '饲料库存检查', description: '大黄鱼饲料库存不足20%，需要补充', time: '09:00', priority: 'high' },
  { id: 2, title: '水质监测', description: '每日例行水质检测', time: '10:00', priority: 'normal' },
  { id: 3, title: '设备维护', description: '养殖设备月度维护检查', time: '14:00', priority: 'high' },
  { id: 4, title: '生长记录', description: '记录本周生长数据', time: '16:00', priority: 'normal' }
>>>>>>> 14f98122adc0e36a1614231645ab1e38410aaff0
])

// 计算属性
const filteredRecords = computed(() => {
  let result = records

  // 搜索过滤
  if (searchQuery.value) {
    const query = searchQuery.value.toLowerCase()
    result = result.filter(item =>
        item.operator.toLowerCase().includes(query) ||
        item.title.toLowerCase().includes(query) ||
        item.description.toLowerCase().includes(query)
    )
  }

  // 类型过滤
  if (recordType.value !== 'all') {
    const typeMap = {
      'feeding': '投喂',
      'waterChange': '换水',
      'medication': '用药',
      'inspection': '检测',
      'fishing': '捕捞'
    }
    result = result.filter(item => item.operation === typeMap[recordType.value])
  }

  // 时间过滤（简化处理）
  if (dateRange.value === 'today') {
    result = result.filter(item => item.date === '2025-11-25')
  } else if (dateRange.value === '7days') {
    result = result.filter(item => ['2025-11-25', '2025-11-24', '2025-11-23'].includes(item.date))
  }

  return result
})

const complianceRate = computed(() => {
  const completed = records.filter(r => r.status === '已完成' && r.proofStatus === 'uploaded').length
  return ((completed / records.length) * 100).toFixed(1)
})

const chartTime = computed(() => {
  const now = new Date()
  return now.toLocaleDateString('zh-CN')
})

const pendingCount = computed(() => todaysReminders.filter(r => r.priority === 'high').length)
const completedCount = computed(() => 3) // 示例数据
const overdueCount = computed(() => 1) // 示例数据

// 方法
const getOperationTag = (operation) => {
  const tagMap = {
    '投喂': 'primary',
    '换水': 'success',
    '用药': 'warning',
    '检测': 'info',
    '捕捞': 'danger'
  }
  return tagMap[operation] || 'default'
}

const getStatusTag = (status) => {
  const tagMap = {
    '已完成': 'success',
    '进行中': 'warning',
    '待审核': 'info',
    '已取消': 'danger'
  }
  return tagMap[status] || 'default'
}

const getRankClass = (index) => {
  if (index === 0) return 'gold'
  if (index === 1) return 'silver'
  if (index === 2) return 'bronze'
  return 'normal'
}

const getScoreClass = (score) => {
  if (score >= 98) return 'excellent'
  if (score >= 95) return 'good'
  return 'normal'
}

const addRecord = () => {
  ElMessageBox.prompt('请输入记录内容', '新增养殖记录', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    inputPlaceholder: '记录内容...'
  }).then(({ value }) => {
    if (value) {
      ElMessage.success(`已添加养殖记录: ${value}`)
    }
  })
}

const exportReport = () => {
  ElMessage.success('养殖记录报告导出成功')
}

const showFilter = () => {
  ElMessage.info('筛选功能开发中...')
}

const refreshData = () => {
  loading.value = true
  setTimeout(() => {
    loading.value = false
    ElMessage.success('养殖记录数据已刷新')
  }, 500)
}

const viewRecord = (record) => {
  ElMessage.info(`查看记录详情: ${record.title}`)
}

const editRecord = (record) => {
  ElMessage.info(`编辑记录: ${record.title}`)
}

const deleteRecord = (record) => {
  ElMessageBox.confirm(`确定删除记录"${record.title}"吗？`, '删除确认', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(() => {
    const index = records.findIndex(r => r.id === record.id)
    if (index !== -1) {
      records.splice(index, 1)
      ElMessage.success('记录已删除')
    }
  })
}

const showRanking = () => {
  ElMessage.info('查看排行详情')
}

const viewAllReminders = () => {
  ElMessage.info('查看全部提醒')
}

const saveSettings = () => {
  ElMessage.success('记录设置已保存')
}

onMounted(() => {
  // 初始化数据
  refreshData()
})
</script>

<style scoped>
@import '@/styles/page-styles.scss';

<<<<<<< HEAD
.demo-site-info {
  display: flex;
  gap: 10px;
  margin-top: 10px;
}

.demo-site-info .el-tag {
  font-size: 12px;
  padding: 4px 8px;
}


=======
>>>>>>> 14f98122adc0e36a1614231645ab1e38410aaff0
/* 养殖统计卡片特殊样式 */
.breeding-stat {
  background: linear-gradient(135deg, rgba(0, 136, 200, 0.25), rgba(0, 90, 150, 0.35));
}

/* 布局调整 */
.breeding-grid {
  display: grid;
  grid-template-columns: 1fr 350px;
  gap: 20px;
  margin-bottom: 20px;
}

/* 记录表格 */
.record-table {
  margin-top: 10px;
}

.date-display {
  line-height: 1.4;
}

.date-day {
  color: #e0f7ff;
  font-weight: 600;
}

.date-time {
  color: rgba(160, 208, 255, 0.6);
  font-size: 12px;
}

.details-content {
  line-height: 1.4;
}

.details-title {
  color: #e0f7ff;
  font-weight: 600;
  margin-bottom: 4px;
}

.details-desc {
  color: rgba(160, 208, 255, 0.8);
  font-size: 12px;
  line-height: 1.3;
}

.operator-info {
  line-height: 1.4;
}

.operator-name {
  color: #e0f7ff;
  font-weight: 600;
  margin-bottom: 2px;
}

.operator-role {
  color: rgba(160, 208, 255, 0.6);
  font-size: 11px;
}

.proof-status {
  padding: 4px 8px;
  border-radius: 4px;
  font-size: 12px;
  text-align: center;
}

.proof-status.uploaded {
  background: rgba(0, 255, 136, 0.15);
  color: #00ff88;
}

.proof-status.pending {
  background: rgba(255, 170, 0, 0.15);
  color: #ffaa00;
}

.proof-status.missing {
  background: rgba(255, 77, 79, 0.15);
  color: #ff4d4f;
}

.table-footer {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-top: 20px;
  padding-top: 15px;
  border-top: 1px solid rgba(0, 150, 255, 0.2);
}

.table-summary {
  color: rgba(160, 208, 255, 0.8);
  font-size: 14px;
}

.summary-value.success {
  color: #00ff88;
  font-weight: 600;
}

/* 操作类型分布图表 */
.operation-chart {
  background: linear-gradient(135deg, rgba(0, 30, 60, 0.5), rgba(0, 20, 40, 0.7));
  border-radius: 12px;
  padding: 20px;
}

.chart-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
}

.chart-title {
  color: #00ffff;
  font-size: 16px;
  font-weight: 600;
}

.chart-time {
  color: rgba(160, 208, 255, 0.7);
  font-size: 12px;
}

.chart-bars {
  display: flex;
  flex-direction: column;
  gap: 15px;
  margin-bottom: 20px;
}

.chart-bar-item {
  display: grid;
  grid-template-columns: 80px 1fr 60px;
  gap: 15px;
  align-items: center;
}

.bar-label {
  color: rgba(160, 208, 255, 0.9);
  font-size: 14px;
  font-weight: 600;
}

.bar-container {
  height: 20px;
  background: rgba(0, 40, 80, 0.4);
  border-radius: 10px;
  overflow: hidden;
  position: relative;
}

.bar-value {
  height: 100%;
  border-radius: 10px;
  transition: width 1s ease;
  position: relative;
}

.bar-value.feeding {
  background: linear-gradient(90deg, rgba(24, 144, 255, 0.6), rgba(24, 144, 255, 0.9));
}

.bar-value.waterChange {
  background: linear-gradient(90deg, rgba(82, 196, 26, 0.6), rgba(82, 196, 26, 0.9));
}

.bar-value.medication {
  background: linear-gradient(90deg, rgba(250, 173, 20, 0.6), rgba(250, 173, 20, 0.9));
}

.bar-value.inspection {
  background: linear-gradient(90deg, rgba(144, 147, 153, 0.6), rgba(144, 147, 153, 0.9));
}

.bar-value.fishing {
  background: linear-gradient(90deg, rgba(245, 108, 108, 0.6), rgba(245, 108, 108, 0.9));
}

.bar-count {
  position: absolute;
  right: 10px;
  top: 50%;
  transform: translateY(-50%);
  color: #fff;
  font-size: 12px;
  font-weight: 600;
}

.bar-percentage {
  color: #e0f7ff;
  font-size: 14px;
  font-weight: 600;
  text-align: right;
}

/* 图表图例 */
.chart-legend {
  padding: 15px;
  background: rgba(0, 40, 80, 0.4);
  border-radius: 8px;
}

.legend-title {
  color: #a0d0ff;
  font-size: 14px;
  font-weight: 600;
  margin-bottom: 10px;
}

.legend-items {
  display: flex;
  flex-wrap: wrap;
  gap: 15px;
}

.legend-item {
  display: flex;
  align-items: center;
  gap: 8px;
}

.legend-color {
  width: 16px;
  height: 16px;
  border-radius: 4px;
}

.legend-color.feeding {
  background: linear-gradient(135deg, #1890ff, #36cfc9);
}

.legend-color.waterChange {
  background: linear-gradient(135deg, #52c41a, #73d13d);
}

.legend-color.medication {
  background: linear-gradient(135deg, #faad14, #ffc53d);
}

.legend-color.inspection {
  background: linear-gradient(135deg, #909399, #b3b7bf);
}

.legend-color.fishing {
  background: linear-gradient(135deg, #f56c6c, #ff9c6e);
}

.legend-text {
  color: rgba(160, 208, 255, 0.8);
  font-size: 12px;
}

/* 操作人员排行 */
.ranking-list {
  display: flex;
  flex-direction: column;
  gap: 10px;
}

.ranking-item {
  display: grid;
  grid-template-columns: 40px 40px 1fr 80px 60px;
  gap: 15px;
  align-items: center;
  padding: 12px 15px;
  background: rgba(0, 30, 60, 0.4);
  border-radius: 8px;
  border: 1px solid rgba(0, 150, 255, 0.2);
  transition: all 0.3s;
}

.ranking-item:hover {
  transform: translateY(-2px);
  border-color: rgba(0, 200, 255, 0.4);
  box-shadow: 0 4px 12px rgba(0, 100, 200, 0.2);
}

.ranking-rank {
  width: 30px;
  height: 30px;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  font-weight: 700;
  font-size: 14px;
}

.ranking-rank.gold {
  background: linear-gradient(135deg, #ffd700, #ffaa00);
  color: #000;
}

.ranking-rank.silver {
  background: linear-gradient(135deg, #c0c0c0, #a0a0a0);
  color: #000;
}

.ranking-rank.bronze {
  background: linear-gradient(135deg, #cd7f32, #b5651d);
  color: #fff;
}

.ranking-rank.normal {
  background: rgba(160, 208, 255, 0.2);
  color: #a0d0ff;
}

.ranking-avatar {
  width: 40px;
  height: 40px;
  border-radius: 50%;
  background: rgba(0, 100, 200, 0.2);
  display: flex;
  align-items: center;
  justify-content: center;
}

.avatar-icon {
  font-size: 20px;
}

.ranking-info {
  flex: 1;
}

.ranking-name {
  color: #e0f7ff;
  font-size: 14px;
  font-weight: 600;
  margin-bottom: 2px;
}

.ranking-role {
  color: rgba(160, 208, 255, 0.6);
  font-size: 11px;
}

.ranking-stats {
  text-align: center;
}

.ranking-stats .stat-value {
  color: #00ffff;
  font-size: 16px;
  font-weight: 700;
  margin-bottom: 2px;
}

.ranking-stats .stat-label {
  color: rgba(160, 208, 255, 0.6);
  font-size: 11px;
}

.ranking-score {
  text-align: center;
  font-weight: 700;
  padding: 4px 8px;
  border-radius: 4px;
  font-size: 14px;
}

.ranking-score.excellent {
  background: rgba(0, 255, 136, 0.15);
  color: #00ff88;
}

.ranking-score.good {
  background: rgba(0, 168, 232, 0.15);
  color: #00a8e8;
}

.ranking-score.normal {
  background: rgba(160, 208, 255, 0.15);
  color: #a0d0ff;
}

/* 今日提醒 */
.reminder-list {
  display: flex;
  flex-direction: column;
  gap: 10px;
  margin-bottom: 20px;
}

.reminder-item {
  display: grid;
  grid-template-columns: 40px 1fr 60px;
  gap: 15px;
  align-items: center;
  padding: 12px 15px;
  background: rgba(0, 30, 60, 0.4);
  border-radius: 8px;
  border: 1px solid rgba(0, 150, 255, 0.2);
}

.reminder-icon {
  width: 32px;
  height: 32px;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
}

.reminder-icon.high {
  background: rgba(255, 77, 79, 0.2);
  color: #ff4d4f;
}

.reminder-icon.normal {
  background: rgba(0, 168, 232, 0.2);
  color: #00a8e8;
}

.reminder-content {
  flex: 1;
}

.reminder-title {
  color: #e0f7ff;
  font-size: 14px;
  font-weight: 600;
  margin-bottom: 4px;
}

.reminder-desc {
  color: rgba(160, 208, 255, 0.8);
  font-size: 12px;
  line-height: 1.3;
}

.reminder-time {
  color: rgba(160, 208, 255, 0.6);
  font-size: 12px;
  text-align: center;
}

.reminder-summary {
  display: flex;
  justify-content: space-around;
  padding: 15px;
  background: rgba(0, 40, 80, 0.4);
  border-radius: 8px;
}

.summary-item {
  display: flex;
  flex-direction: column;
  align-items: center;
}

.summary-label {
  color: rgba(160, 208, 255, 0.8);
  font-size: 12px;
  margin-bottom: 4px;
}

.summary-value {
  font-size: 16px;
  font-weight: 700;
}

.summary-value.warning {
  color: #ffaa00;
}

.summary-value.success {
  color: #00ff88;
}

.summary-value.danger {
  color: #ff4d4f;
}

/* 控制面板 */
.panel-controls {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(200px, 1fr));
  gap: 20px;
  align-items: center;
}

/* 响应式调整 */
@media (max-width: 1200px) {
  .breeding-grid {
    grid-template-columns: 1fr;
  }

  .chart-bar-item {
    grid-template-columns: 60px 1fr 50px;
    gap: 10px;
  }

  .panel-controls {
    grid-template-columns: repeat(2, 1fr);
  }
}

@media (max-width: 768px) {
  .chart-bars {
    gap: 10px;
  }

  .chart-bar-item {
    grid-template-columns: 1fr;
    gap: 8px;
  }

  .bar-container {
    order: 2;
  }

  .bar-percentage {
    order: 3;
    text-align: left;
  }

  .ranking-item {
    grid-template-columns: 1fr;
    gap: 10px;
  }

  .panel-controls {
    grid-template-columns: 1fr;
  }
}
</style>