<!-- src/views/management/LawEnforcement.vue -->
<template>
  <div class="page-container">
    <!-- 页面标题 -->
    <div class="page-header">
      <div class="header-content">
        <h1 class="page-title">执法调度</h1>
        <p class="page-subtitle">开发执法任务分配、跟踪与协同处置功能</p>
      </div>
      <div class="header-actions">
        <el-button type="primary" :icon="Plus" @click="addTask">新增任务</el-button>
        <el-button type="warning" :icon="Refresh" @click="refreshData">刷新数据</el-button>
        <el-button type="success" :icon="Download" @click="exportReport">导出报告</el-button>
      </div>
    </div>

    <!-- 执法统计概览 -->
    <div class="stats-grid">
      <div class="stat-item">
        <div class="stat-icon">🚓</div>
        <div class="stat-value">28</div>
        <div class="stat-label">待处理任务</div>
        <div class="stat-trend negative">+3</div>
      </div>
      <div class="stat-item">
        <div class="stat-icon">🔄</div>
        <div class="stat-value">15</div>
        <div class="stat-label">处理中任务</div>
        <div class="stat-trend positive">-2</div>
      </div>
      <div class="stat-item">
        <div class="stat-icon">✅</div>
        <div class="stat-value">42</div>
        <div class="stat-label">已完成任务</div>
        <div class="stat-trend positive">+5</div>
      </div>
      <div class="stat-item">
        <div class="stat-icon">📊</div>
        <div class="stat-value">76.3%</div>
        <div class="stat-label">任务完成率</div>
        <div class="stat-trend positive">+2.1%</div>
      </div>
    </div>

    <!-- 主要内容区域 -->
    <div class="content-grid">
      <!-- 任务列表 -->
      <div class="tech-card">
        <div class="card-header">
          <h3>执法任务列表</h3>
          <div class="card-actions">
            <el-input v-model="searchQuery" placeholder="搜索任务..." size="small" style="width: 200px;" clearable>
              <template #prefix>
                <el-icon><Search /></el-icon>
              </template>
            </el-input>
            <el-select v-model="statusFilter" placeholder="筛选状态" size="small" style="margin-left: 10px;">
              <el-option label="全部" value="" />
              <el-option label="待处理" value="pending" />
              <el-option label="处理中" value="in_progress" />
              <el-option label="已完成" value="completed" />
              <el-option label="已取消" value="cancelled" />
            </el-select>
          </div>
        </div>
        <div class="card-body">
          <div class="task-table">
            <el-table :data="filteredTasks" class="data-table" style="width: 100%" stripe>
              <el-table-column prop="id" label="任务编号" width="100" />
              <el-table-column prop="title" label="任务标题" min-width="150">
                <template #default="scope">
                  <div class="task-title">{{ scope.row.title }}</div>
                </template>
              </el-table-column>
              <el-table-column prop="location" label="任务地点" width="150">
                <template #default="scope">
                  <div class="location-info">
                    <div class="location-name">{{ scope.row.location }}</div>
                    <div class="location-owner">{{ scope.row.owner }}</div>
                  </div>
                </template>
              </el-table-column>
              <el-table-column prop="type" label="任务类型" width="100">
                <template #default="scope">
                  <el-tag :type="getTypeTag(scope.row.type)" size="small">
                    {{ scope.row.type }}
                  </el-tag>
                </template>
              </el-table-column>
              <el-table-column prop="assignee" label="负责人" width="120" />
              <el-table-column prop="priority" label="优先级" width="100">
                <template #default="scope">
                  <el-tag :type="getPriorityTag(scope.row.priority)" size="small">
                    {{ scope.row.priority }}
                  </el-tag>
                </template>
              </el-table-column>
              <el-table-column prop="status" label="状态" width="100">
                <template #default="scope">
                  <el-tag :type="getStatusTag(scope.row.status)" size="small">
                    {{ getStatusText(scope.row.status) }}
                  </el-tag>
                </template>
              </el-table-column>
              <el-table-column prop="createTime" label="创建时间" width="150" />
              <el-table-column prop="deadline" label="截止时间" width="150" />
              <el-table-column label="操作" width="150" fixed="right">
                <template #default="scope">
                  <el-button size="small" type="primary" @click="handleViewDetail(scope.row)">详情</el-button>
                  <el-button size="small" type="warning" @click="handleAssign(scope.row)">分配</el-button>
                  <el-button size="small" :type="scope.row.status === 'pending' ? 'danger' : 'info'" @click="handleUpdateStatus(scope.row)">
                    {{ scope.row.status === 'pending' ? '取消' : '更新状态' }}
                  </el-button>
                </template>
              </el-table-column>
            </el-table>
          </div>

          <!-- 分页 -->
          <div class="pagination">
            <el-pagination
              v-model:current-page="currentPage"
              v-model:page-size="pageSize"
              :page-sizes="[10, 20, 50, 100]"
              layout="total, sizes, prev, pager, next, jumper"
              :total="filteredTasks.length"
              @size-change="handleSizeChange"
              @current-change="handleCurrentChange"
            />
          </div>
        </div>
      </div>

      <!-- 任务详情 -->
      <div class="tech-card" v-if="selectedTask">
        <div class="card-header">
          <h3>任务详情</h3>
          <el-button type="text" :icon="Close" @click="selectedTask = null">关闭</el-button>
        </div>
        <div class="card-body">
          <div class="task-detail">
            <div class="detail-item">
              <label>任务编号：</label>
              <span>{{ selectedTask.id }}</span>
            </div>
            <div class="detail-item">
              <label>任务标题：</label>
              <span>{{ selectedTask.title }}</span>
            </div>
            <div class="detail-item">
              <label>任务地点：</label>
              <span>{{ selectedTask.location }} ({{ selectedTask.owner }})</span>
            </div>
            <div class="detail-item">
              <label>任务类型：</label>
              <el-tag :type="getTypeTag(selectedTask.type)" size="small">{{ selectedTask.type }}</el-tag>
            </div>
            <div class="detail-item">
              <label>优先级：</label>
              <el-tag :type="getPriorityTag(selectedTask.priority)" size="small">{{ selectedTask.priority }}</el-tag>
            </div>
            <div class="detail-item">
              <label>状态：</label>
              <el-tag :type="getStatusTag(selectedTask.status)" size="small">{{ getStatusText(selectedTask.status) }}</el-tag>
            </div>
            <div class="detail-item">
              <label>负责人：</label>
              <span>{{ selectedTask.assignee || '未分配' }}</span>
            </div>
            <div class="detail-item">
              <label>创建时间：</label>
              <span>{{ selectedTask.createTime }}</span>
            </div>
            <div class="detail-item">
              <label>截止时间：</label>
              <span>{{ selectedTask.deadline }}</span>
            </div>
            <div class="detail-item full-width">
              <label>任务描述：</label>
              <div class="task-description">{{ selectedTask.description }}</div>
            </div>
            <div class="detail-item full-width" v-if="selectedTask.notes">
              <label>处理记录：</label>
              <div class="task-notes">{{ selectedTask.notes }}</div>
            </div>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { Plus, Refresh, Download, Search, Close } from '@element-plus/icons-vue'
import { ElMessage, ElMessageBox } from 'element-plus'

// 数据
const searchQuery = ref('')
const statusFilter = ref('')
const currentPage = ref(1)
const pageSize = ref(10)
const selectedTask = ref(null)

// 执法任务数据
const tasks = reactive([
  {
    id: 'LE001',
    title: '恒兴南沙养殖基地违规养殖调查',
    location: '恒兴南沙养殖基地',
    owner: '恒兴集团',
    type: '违规养殖',
    priority: '高',
    status: 'pending',
    assignee: '',
    createTime: '2024-01-15 08:30',
    deadline: '2024-01-20 17:00',
    description: '接到举报，恒兴南沙养殖基地存在超范围养殖行为，需要现场调查核实。',
    notes: ''
  },
  {
    id: 'LE002',
    title: '太二佛山土塘养殖基地尾水排放超标',
    location: '太二佛山土塘养殖基地',
    owner: '太二集团',
    type: '尾水排放',
    priority: '高',
    status: 'in_progress',
    assignee: '张执法',
    createTime: '2024-01-14 14:20',
    deadline: '2024-01-19 17:00',
    description: '监测数据显示，太二佛山土塘养殖基地尾水排放COD浓度超标，需要现场执法检查。',
    notes: '已到达现场，正在进行水样采集和现场检查。'
  },
  {
    id: 'LE003',
    title: '恒兴番禺养殖基地海漂垃圾清理',
    location: '恒兴番禺养殖基地',
    owner: '恒兴集团',
    type: '海漂垃圾',
    priority: '中',
    status: 'pending',
    assignee: '',
    createTime: '2024-01-13 11:45',
    deadline: '2024-01-22 17:00',
    description: '恒兴番禺养殖基地周边海漂垃圾较多，需要安排清理和执法检查。',
    notes: ''
  },
  {
    id: 'LE004',
    title: '恒兴惠州养殖基地养殖密度检查',
    location: '恒兴惠州养殖基地',
    owner: '恒兴集团',
    type: '养殖密度',
    priority: '中',
    status: 'completed',
    assignee: '李执法',
    createTime: '2024-01-12 09:15',
    deadline: '2024-01-17 17:00',
    description: '恒兴惠州养殖基地养殖密度可能超标，需要现场检查核实。',
    notes: '已完成现场检查，养殖密度在合理范围内，未发现超标情况。'
  },
  {
    id: 'LE005',
    title: '太二河源东源工厂化基地病害防控检查',
    location: '太二河源东源工厂化基地',
    owner: '太二集团',
    type: '病害防控',
    priority: '低',
    status: 'pending',
    assignee: '',
    createTime: '2024-01-11 16:40',
    deadline: '2024-01-25 17:00',
    description: '太二河源东源工厂化基地需要进行病害防控检查，确保养殖安全。',
    notes: ''
  }
])

// 计算属性
const filteredTasks = computed(() => {
  let result = tasks
  
  // 搜索过滤
  if (searchQuery.value) {
    result = result.filter(task =>
      task.id.includes(searchQuery.value) ||
      task.title.toLowerCase().includes(searchQuery.value.toLowerCase()) ||
      task.location.toLowerCase().includes(searchQuery.value.toLowerCase()) ||
      task.owner.includes(searchQuery.value)
    )
  }
  
  // 状态过滤
  if (statusFilter.value) {
    result = result.filter(task => task.status === statusFilter.value)
  }
  
  return result
})

// 方法
const getTypeTag = (type) => {
  const typeMap = {
    '违规养殖': 'danger',
    '尾水排放': 'warning',
    '海漂垃圾': 'info',
    '养殖密度': 'success',
    '病害防控': 'primary'
  }
  return typeMap[type] || 'default'
}

const getPriorityTag = (priority) => {
  const priorityMap = {
    '高': 'danger',
    '中': 'warning',
    '低': 'success'
  }
  return priorityMap[priority] || 'default'
}

const getStatusTag = (status) => {
  const statusMap = {
    'pending': 'warning',
    'in_progress': 'info',
    'completed': 'success',
    'cancelled': 'danger'
  }
  return statusMap[status] || 'default'
}

const getStatusText = (status) => {
  const statusMap = {
    'pending': '待处理',
    'in_progress': '处理中',
    'completed': '已完成',
    'cancelled': '已取消'
  }
  return statusMap[status] || '未知'
}

const addTask = () => {
  ElMessage.info('新增执法任务功能开发中...')
}

const refreshData = () => {
  ElMessage.success('执法任务数据已刷新')
}

const exportReport = () => {
  ElMessage.success('执法任务报告导出成功')
}

const handleViewDetail = (task) => {
  selectedTask.value = task
}

const handleAssign = (task) => {
  ElMessage.info('分配执法任务功能开发中...')
}

const handleUpdateStatus = (task) => {
  if (task.status === 'pending') {
    ElMessageBox.confirm('确定要取消该任务吗？', '取消任务', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    }).then(() => {
      task.status = 'cancelled'
      ElMessage.success('任务已取消')
    }).catch(() => {
      // 取消操作
    })
  } else {
    ElMessage.info('更新任务状态功能开发中...')
  }
}

const handleSizeChange = (size) => {
  pageSize.value = size
  currentPage.value = 1
}

const handleCurrentChange = (current) => {
  currentPage.value = current
}

onMounted(() => {
  // 在实际应用中，这里应该从服务器获取最新数据
  // getTasks().then(data => {
  //   tasks.value = data
  // })
})
</script>

<style scoped>
@import '@/styles/page-styles.scss';

/* 执法统计卡片特殊样式 */
.stat-item {
  background: linear-gradient(135deg, rgba(200, 50, 50, 0.25), rgba(150, 0, 0, 0.35));
}

/* 布局调整 */
.content-grid {
  display: grid;
  grid-template-columns: 1fr 400px;
  gap: 20px;
  margin-bottom: 20px;
}

/* 任务标题 */
.task-title {
  font-weight: 500;
  color: #303133;
}

/* 地点信息 */
.location-info {
  line-height: 1.4;
}

.location-name {
  color: #303133;
  font-weight: 500;
}

.location-owner {
  color: rgba(144, 147, 153, 0.7);
  font-size: 12px;
}

/* 任务详情 */
.task-detail {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 15px;
}

.detail-item {
  display: flex;
  align-items: flex-start;
  gap: 10px;
}

.detail-item.full-width {
  grid-column: 1 / -1;
}

.detail-item label {
  font-weight: 500;
  color: #606266;
  min-width: 80px;
}

.detail-item span {
  color: #303133;
  flex: 1;
}

.task-description {
  background: #f5f7fa;
  padding: 10px;
  border-radius: 4px;
  color: #303133;
  line-height: 1.4;
  min-height: 80px;
}

.task-notes {
  background: #f5f7fa;
  padding: 10px;
  border-radius: 4px;
  color: #303133;
  line-height: 1.4;
  min-height: 80px;
}

/* 分页 */
.pagination {
  margin-top: 20px;
  display: flex;
  justify-content: flex-end;
}

@media (max-width: 1200px) {
  .content-grid {
    grid-template-columns: 1fr;
  }
  
  .task-detail {
    grid-template-columns: 1fr;
  }
}
</style>
