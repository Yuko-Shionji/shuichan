<template>
  <div class="page-container">
    <!-- 页面标题 -->
    <div class="page-header">
      <div class="header-content">
        <h1 class="page-title">环境评估</h1>
        <p class="page-subtitle">实时监测和评估养殖环境，确保生态平衡和产品质量</p>
      </div>
      <div class="header-actions">
        <el-button type="primary" :icon="Plus" @click="addAssessment">添加评估</el-button>
        <el-button type="success" :icon="Refresh" @click="refreshData">刷新数据</el-button>
        <el-button type="warning" :icon="Download" @click="exportAssessment">导出评估</el-button>
        <el-button type="info" :icon="Help" @click="showHelp">帮助中心</el-button>
      </div>
    </div>

    <!-- 环境概览 -->
    <div class="stats-grid">
      <div class="stat-item environment-stat">
        <div class="stat-icon">🌊</div>
        <div class="stat-value">8.5</div>
        <div class="stat-label">水质评分</div>
        <div class="stat-trend positive">+0.2</div>
      </div>
      <div class="stat-item environment-stat">
        <div class="stat-icon">🌡️</div>
        <div class="stat-value">22.5°C</div>
        <div class="stat-label">平均水温</div>
        <div class="stat-trend neutral">±0.1°C</div>
      </div>
      <div class="stat-item environment-stat">
        <div class="stat-icon">💧</div>
        <div class="stat-value">7.8 pH</div>
        <div class="stat-label">平均pH值</div>
        <div class="stat-trend positive">+0.1</div>
      </div>
      <div class="stat-item environment-stat">
        <div class="stat-icon">⚠️</div>
        <div class="stat-value">3项</div>
        <div class="stat-label">环境预警</div>
        <div class="stat-trend negative">+1项</div>
      </div>
    </div>

    <!-- 搜索筛选 -->
    <div class="search-filters">
      <div class="filters-grid">
        <div class="filter-item">
          <el-input
            v-model="searchQuery"
            placeholder="搜索评估点/区域"
            prefix-icon="Search"
            clearable
            style="width: 250px"
          />
        </div>
        <div class="filter-item">
          <el-select
            v-model="areaFilter"
            placeholder="评估区域"
            clearable
            style="width: 180px"
          >
            <el-option label="全部区域" value="all" />
            <el-option label="养殖区A" value="areaA" />
            <el-option label="养殖区B" value="areaB" />
            <el-option label="养殖区C" value="areaC" />
            <el-option label="水源区" value="waterSource" />
          </el-select>
        </div>
        <div class="filter-item">
          <el-select
            v-model="typeFilter"
            placeholder="评估类型"
            clearable
            style="width: 180px"
          >
            <el-option label="全部类型" value="all" />
            <el-option label="水质评估" value="waterQuality" />
            <el-option label="底质评估" value="sediment" />
            <el-option label="生态评估" value="ecology" />
            <el-option label="综合评估" value="comprehensive" />
          </el-select>
        </div>
        <div class="filter-item">
          <el-date-picker
            v-model="dateRange"
            type="daterange"
            range-separator="至"
            start-placeholder="开始日期"
            end-placeholder="结束日期"
            style="width: 250px"
          />
        </div>
        <div class="filter-item">
          <el-button type="primary" @click="applyFilters">应用筛选</el-button>
          <el-button @click="resetFilters">重置</el-button>
        </div>
      </div>
    </div>

    <!-- 主要内容区域 -->
    <div class="content-grid">
      <!-- 左侧：环境评估列表 -->
      <div class="left-column">
        <div class="tech-card">
          <div class="card-header">
            <h3>环境评估列表</h3>
            <div class="card-actions">
              <el-select v-model="pageSize" size="small" @change="handleSizeChange">
                <el-option label="10条/页" value="10" />
                <el-option label="20条/页" value="20" />
                <el-option label="50条/页" value="50" />
                <el-option label="100条/页" value="100" />
              </el-select>
              <el-button type="text" :icon="Filter" @click="toggleAdvancedFilter">高级筛选</el-button>
            </div>
          </div>
          <div class="card-body">
            <div class="assessment-table">
              <el-table :data="filteredAssessments" class="data-table" style="width: 100%" stripe>
                <el-table-column type="index" label="序号" width="80" />
                <el-table-column prop="assessmentPoint" label="评估点" min-width="150">
                  <template #default="scope">
                    <div class="assessment-info">
                      <div class="assessment-name">{{ scope.row.assessmentPoint }}</div>
                      <div class="assessment-area">{{ scope.row.area }}</div>
                    </div>
                  </template>
                </el-table-column>
                <el-table-column prop="type" label="评估类型" width="120" />
                <el-table-column prop="score" label="评估得分" width="100">
                  <template #default="scope">
                    <div class="score-value" :class="getScoreClass(scope.row.score)">
                      {{ scope.row.score }}
                    </div>
                  </template>
                </el-table-column>
                <el-table-column prop="level" label="评估等级" width="100">
                  <template #default="scope">
                    <el-tag :type="getLevelTagType(scope.row.level)">
                      {{ scope.row.level }}
                    </el-tag>
                  </template>
                </el-table-column>
                <el-table-column prop="assessmentDate" label="评估日期" width="150">
                  <template #default="scope">
                    <div class="assessment-date">{{ formatDate(scope.row.assessmentDate) }}</div>
                  </template>
                </el-table-column>
                <el-table-column prop="assessor" label="评估人" width="120" />
                <el-table-column label="操作" width="180" fixed="right">
                  <template #default="scope">
                    <el-button size="small" @click="viewAssessment(scope.row)">详情</el-button>
                    <el-button size="small" type="primary" @click="editAssessment(scope.row)">编辑</el-button>
                    <el-button size="small" type="danger" @click="deleteAssessment(scope.row)">删除</el-button>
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
                :total="filteredAssessments.length"
                @size-change="handleSizeChange"
                @current-change="handleCurrentChange"
              />
            </div>
          </div>
        </div>

        <!-- 环境预警 -->
        <div class="tech-card">
          <div class="card-header">
            <h3>环境预警</h3>
            <div class="card-actions">
              <el-button type="text" :icon="Bell" @click="viewAllAlerts">查看全部</el-button>
            </div>
          </div>
          <div class="card-body">
            <div class="alerts-list">
              <div class="alert-item danger" v-for="alert in environmentAlerts" :key="alert.id">
                <div class="alert-icon">⚠️</div>
                <div class="alert-content">
                  <div class="alert-title">{{ alert.assessmentPoint }}水质异常</div>
                  <div class="alert-desc">{{ alert.message }}</div>
                  <div class="alert-time">{{ formatDate(alert.time) }}</div>
                </div>
                <div class="alert-actions">
                  <el-button size="small" @click="handleAlert(alert)">处理</el-button>
                </div>
              </div>
              <div v-if="environmentAlerts.length === 0" class="empty-alerts">
                <div class="empty-icon">✅</div>
                <div class="empty-text">暂无环境预警</div>
              </div>
            </div>
          </div>
        </div>
      </div>

      <!-- 右侧：环境分析 -->
      <div class="right-column">
        <!-- 水质趋势 -->
        <div class="tech-card">
          <div class="card-header">
            <h3>水质趋势</h3>
            <div class="card-actions">
              <el-select v-model="trendPeriod" size="small" style="width: 120px;">
                <el-option label="近7天" value="7" />
                <el-option label="近30天" value="30" />
                <el-option label="近90天" value="90" />
              </el-select>
            </div>
          </div>
          <div class="card-body">
            <div class="water-quality-trend">
              <!-- 模拟水质趋势图表 -->
              <div class="trend-chart">
                <div class="chart-header">
                  <div class="chart-title">水质评分趋势</div>
                  <div class="chart-subtitle">数值越高越好</div>
                </div>
                <div class="chart-content">
                  <div class="chart-line">
                    <div class="line-point" style="left: 0%; bottom: 60%;" data-date="1月" data-value="7.2"></div>
                    <div class="line-point" style="left: 20%; bottom: 65%;" data-date="2月" data-value="7.5"></div>
                    <div class="line-point" style="left: 40%; bottom: 70%;" data-date="3月" data-value="7.8"></div>
                    <div class="line-point" style="left: 60%; bottom: 75%;" data-date="4月" data-value="8.0"></div>
                    <div class="line-point" style="left: 80%; bottom: 80%;" data-date="5月" data-value="8.3"></div>
                    <div class="line-point" style="left: 100%; bottom: 85%;" data-date="6月" data-value="8.5"></div>
                  </div>
                  <div class="chart-x-axis">
                    <div class="axis-label">1月</div>
                    <div class="axis-label">2月</div>
                    <div class="axis-label">3月</div>
                    <div class="axis-label">4月</div>
                    <div class="axis-label">5月</div>
                    <div class="axis-label">6月</div>
                  </div>
                </div>
              </div>
            </div>
          </div>
        </div>

        <!-- 环境指标 -->
        <div class="tech-card">
          <div class="card-header">
            <h3>环境指标</h3>
            <div class="card-actions">
              <el-button type="text" :icon="Refresh" @click="refreshIndicators">刷新</el-button>
            </div>
          </div>
          <div class="card-body">
            <div class="indicators-list">
              <div class="indicator-item" v-for="indicator in environmentIndicators" :key="indicator.id">
                <div class="indicator-header">
                  <div class="indicator-name">{{ indicator.name }}</div>
                  <div class="indicator-value">{{ indicator.value }} {{ indicator.unit }}</div>
                </div>
                <div class="indicator-status">
                  <el-progress :percentage="indicator.status" :color="getIndicatorColor(indicator.status)" />
                  <div class="status-text">{{ indicator.statusText }}</div>
                </div>
              </div>
            </div>
          </div>
        </div>

        <!-- 评估标准 -->
        <div class="tech-card">
          <div class="card-header">
            <h3>评估标准</h3>
            <div class="card-actions">
              <el-button type="text" :icon="Setting" @click="editStandards">编辑</el-button>
            </div>
          </div>
          <div class="card-body">
            <div class="standards-list">
              <div class="standard-item">
                <div class="standard-range excellent">
                  <div class="range-label">优秀</div>
                  <div class="range-value">9.0-10.0</div>
                </div>
              </div>
              <div class="standard-item">
                <div class="standard-range good">
                  <div class="range-label">良好</div>
                  <div class="range-value">8.0-8.9</div>
                </div>
              </div>
              <div class="standard-item">
                <div class="standard-range normal">
                  <div class="range-label">正常</div>
                  <div class="range-value">7.0-7.9</div>
                </div>
              </div>
              <div class="standard-item">
                <div class="standard-range warning">
                  <div class="range-label">警告</div>
                  <div class="range-value">6.0-6.9</div>
                </div>
              </div>
              <div class="standard-item">
                <div class="standard-range danger">
                  <div class="range-label">危险</div>
                  <div class="range-value">0.0-5.9</div>
                </div>
              </div>
            </div>
          </div>
        </div>

        <!-- 快捷操作 -->
        <div class="tech-card">
          <div class="card-header">
            <h3>快捷操作</h3>
          </div>
          <div class="card-body">
            <div class="quick-actions-grid">
              <div class="action-item" @click="quickAction('addAssessment')">
                <div class="action-icon">📋</div>
                <div class="action-text">添加评估</div>
              </div>
              <div class="action-item" @click="quickAction('generateReport')">
                <div class="action-icon">📊</div>
                <div class="action-text">生成报告</div>
              </div>
              <div class="action-item" @click="quickAction('exportData')">
                <div class="action-icon">💾</div>
                <div class="action-text">导出数据</div>
              </div>
              <div class="action-item" @click="quickAction('systemSettings')">
                <div class="action-icon">⚙️</div>
                <div class="action-text">系统设置</div>
              </div>
              <div class="action-item" @click="quickAction('viewHistory')">
                <div class="action-icon">📅</div>
                <div class="action-text">历史记录</div>
              </div>
              <div class="action-item" @click="quickAction('helpCenter')">
                <div class="action-icon">❓</div>
                <div class="action-text">帮助中心</div>
              </div>
            </div>
          </div>
        </div>
      </div>
    </div>

    <!-- 环境评估模态框 -->
    <el-dialog v-model="dialogVisible" :title="dialogTitle" width="600px">
      <div class="assessment-form">
        <el-form :model="formData" label-width="120px">
          <el-form-item label="评估点">
            <el-input v-model="formData.assessmentPoint" placeholder="请输入评估点" />
          </el-form-item>
          <el-form-item label="评估区域">
            <el-select v-model="formData.area" placeholder="请选择评估区域">
              <el-option label="养殖区A" value="养殖区A" />
              <el-option label="养殖区B" value="养殖区B" />
              <el-option label="养殖区C" value="养殖区C" />
              <el-option label="水源区" value="水源区" />
            </el-select>
          </el-form-item>
          <el-form-item label="评估类型">
            <el-select v-model="formData.type" placeholder="请选择评估类型">
              <el-option label="水质评估" value="水质评估" />
              <el-option label="底质评估" value="底质评估" />
              <el-option label="生态评估" value="生态评估" />
              <el-option label="综合评估" value="综合评估" />
            </el-select>
          </el-form-item>
          <el-form-item label="评估得分">
            <el-input-number v-model="formData.score" :min="0" :max="10" :step="0.1" placeholder="请输入评估得分" />
          </el-form-item>
          <el-form-item label="评估等级">
            <el-select v-model="formData.level" placeholder="请选择评估等级">
              <el-option label="优秀" value="优秀" />
              <el-option label="良好" value="良好" />
              <el-option label="正常" value="正常" />
              <el-option label="警告" value="警告" />
              <el-option label="危险" value="危险" />
            </el-select>
          </el-form-item>
          <el-form-item label="评估日期">
            <el-date-picker v-model="formData.assessmentDate" type="datetime" placeholder="请选择评估日期" />
          </el-form-item>
          <el-form-item label="评估人">
            <el-input v-model="formData.assessor" placeholder="请输入评估人" />
          </el-form-item>
          <el-form-item label="评估备注">
            <el-input v-model="formData.remark" type="textarea" placeholder="请输入评估备注" :rows="3" />
          </el-form-item>
        </el-form>
      </div>
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="dialogVisible = false">取消</el-button>
          <el-button type="primary" @click="saveAssessment">保存</el-button>
        </span>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted, onUnmounted } from 'vue'
import { Plus, Refresh, Download, Help, Search, Bell, Setting, Filter } from '@element-plus/icons-vue'
import { ElMessage, ElMessageBox } from 'element-plus'

// 数据
const searchQuery = ref('')
const areaFilter = ref('all')
const typeFilter = ref('all')
const dateRange = ref([])
const currentPage = ref(1)
const pageSize = ref(10)
const trendPeriod = ref('30')
const dialogVisible = ref(false)
const dialogTitle = ref('添加评估')

// 评估数据
const assessmentData = reactive([
  {
    id: 1,
    assessmentPoint: '养殖区A-1号池',
    area: '养殖区A',
    type: '水质评估',
    score: 9.2,
    level: '优秀',
    assessmentDate: new Date('2024-01-20 14:30:00'),
    assessor: '张三'
  },
  {
    id: 2,
    assessmentPoint: '养殖区A-2号池',
    area: '养殖区A',
    type: '水质评估',
    score: 8.8,
    level: '良好',
    assessmentDate: new Date('2024-01-20 13:45:00'),
    assessor: '张三'
  },
  {
    id: 3,
    assessmentPoint: '养殖区B-1号池',
    area: '养殖区B',
    type: '综合评估',
    score: 8.5,
    level: '良好',
    assessmentDate: new Date('2024-01-20 12:30:00'),
    assessor: '李四'
  },
  {
    id: 4,
    assessmentPoint: '养殖区B-2号池',
    area: '养殖区B',
    type: '底质评估',
    score: 7.9,
    level: '正常',
    assessmentDate: new Date('2024-01-20 11:15:00'),
    assessor: '李四'
  },
  {
    id: 5,
    assessmentPoint: '水源区',
    area: '水源区',
    type: '生态评估',
    score: 9.5,
    level: '优秀',
    assessmentDate: new Date('2024-01-20 10:00:00'),
    assessor: '王五'
  }
])

// 环境预警
const environmentAlerts = reactive([
  {
    id: 1,
    assessmentPoint: '养殖区C-1号池',
    message: 'pH值偏低，当前值6.5',
    time: new Date('2024-01-20 15:30:00')
  },
  {
    id: 2,
    assessmentPoint: '养殖区B-3号池',
    message: '溶解氧不足，当前值4.5mg/L',
    time: new Date('2024-01-20 14:15:00')
  }
])

// 环境指标
const environmentIndicators = reactive([
  {
    id: 1,
    name: '水温',
    value: 22.5,
    unit: '°C',
    status: 85,
    statusText: '正常'
  },
  {
    id: 2,
    name: 'pH值',
    value: 7.8,
    unit: '',
    status: 90,
    statusText: '正常'
  },
  {
    id: 3,
    name: '溶解氧',
    value: 6.5,
    unit: 'mg/L',
    status: 80,
    statusText: '正常'
  },
  {
    id: 4,
    name: '氨氮',
    value: 0.2,
    unit: 'mg/L',
    status: 95,
    statusText: '优秀'
  },
  {
    id: 5,
    name: '亚硝酸盐',
    value: 0.1,
    unit: 'mg/L',
    status: 90,
    statusText: '正常'
  }
])

// 表单数据
const formData = reactive({
  assessmentPoint: '',
  area: '',
  type: '',
  score: 0,
  level: '',
  assessmentDate: new Date(),
  assessor: '',
  remark: ''
})

// 计算属性
const filteredAssessments = computed(() => {
  let result = assessmentData
  if (searchQuery.value) {
    const query = searchQuery.value.toLowerCase()
    result = result.filter(item =>
      item.assessmentPoint.toLowerCase().includes(query) ||
      item.area.toLowerCase().includes(query)
    )
  }
  if (areaFilter.value !== 'all') {
    result = result.filter(item => item.area === areaFilter.value)
  }
  if (typeFilter.value !== 'all') {
    result = result.filter(item => item.type === typeFilter.value)
  }
  return result
})

// 方法
const getScoreClass = (score) => {
  if (score >= 9) return 'excellent'
  if (score >= 8) return 'good'
  if (score >= 7) return 'normal'
  if (score >= 6) return 'warning'
  return 'danger'
}

const getLevelTagType = (level) => {
  switch (level) {
    case '优秀': return 'success'
    case '良好': return 'primary'
    case '正常': return 'info'
    case '警告': return 'warning'
    case '危险': return 'danger'
    default: return 'info'
  }
}

const getIndicatorColor = (status) => {
  if (status >= 90) return '#52c41a'
  if (status >= 80) return '#1890ff'
  if (status >= 70) return '#faad14'
  if (status >= 60) return '#fa8c16'
  return '#ff4d4f'
}

const formatDate = (date) => {
  if (!date) return ''
  return new Date(date).toLocaleString('zh-CN')
}

const refreshData = () => {
  ElMessage.success('环境评估数据已刷新')
}

const exportAssessment = () => {
  ElMessage.success('环境评估报告导出成功')
}

const showHelp = () => {
  ElMessage.info('环境评估帮助中心功能开发中...')
}

const addAssessment = () => {
  dialogTitle.value = '添加评估'
  Object.assign(formData, {
    assessmentPoint: '',
    area: '',
    type: '',
    score: 0,
    level: '',
    assessmentDate: new Date(),
    assessor: '',
    remark: ''
  })
  dialogVisible.value = true
}

const editAssessment = (item) => {
  dialogTitle.value = '编辑评估'
  Object.assign(formData, {
    assessmentPoint: item.assessmentPoint,
    area: item.area,
    type: item.type,
    score: item.score,
    level: item.level,
    assessmentDate: item.assessmentDate,
    assessor: item.assessor,
    remark: ''
  })
  dialogVisible.value = true
}

const saveAssessment = () => {
  ElMessage.success('环境评估信息保存成功')
  dialogVisible.value = false
}

const deleteAssessment = (item) => {
  ElMessageBox.confirm(`确定要删除${item.assessmentPoint}的评估信息吗？`, '删除确认', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'danger'
  }).then(() => {
    ElMessage.success('环境评估信息删除成功')
  }).catch(() => {
    ElMessage.info('已取消删除操作')
  })
}

const viewAssessment = (item) => {
  ElMessage.info(`查看${item.assessmentPoint}的评估详情`)
}

const handleSizeChange = (size) => {
  pageSize.value = size
}

const handleCurrentChange = (current) => {
  currentPage.value = current
}

const toggleAdvancedFilter = () => {
  ElMessage.info('高级筛选功能开发中...')
}

const applyFilters = () => {
  ElMessage.success('筛选条件已应用')
}

const resetFilters = () => {
  searchQuery.value = ''
  areaFilter.value = 'all'
  typeFilter.value = 'all'
  dateRange.value = []
  ElMessage.success('筛选条件已重置')
}

const viewAllAlerts = () => {
  ElMessage.info('查看全部环境预警功能开发中...')
}

const handleAlert = (alert) => {
  ElMessage.success('环境预警已处理')
}

const refreshIndicators = () => {
  ElMessage.success('环境指标数据已刷新')
}

const editStandards = () => {
  ElMessage.info('编辑评估标准功能开发中...')
}

const quickAction = (action) => {
  const actionMap = {
    'addAssessment': '添加评估',
    'generateReport': '生成报告',
    'exportData': '导出数据',
    'systemSettings': '系统设置',
    'viewHistory': '历史记录',
    'helpCenter': '帮助中心'
  }
  ElMessage.info(`执行快捷操作: ${actionMap[action]}`)
}

// 生命周期
onMounted(() => {
  console.log('环境评估组件已挂载')
})

onUnmounted(() => {
  console.log('环境评估组件已卸载')
})
</script>

<style scoped>
@import '@/styles/page-styles.scss';

/* 环境统计卡片特殊样式 */
.environment-stat {
  background: linear-gradient(135deg, rgba(100, 150, 200, 25), rgba(50, 100, 150, 35));
}

/* 布局调整 */
.content-grid {
  display: grid;
  grid-template-columns: 1fr 400px;
  gap: 20px;
  margin-bottom: 20px;
}

/* 搜索筛选样式 */
.search-filters {
  background: rgba(0, 30, 60, 0.4);
  border: 1px solid rgba(0, 150, 255, 0.2);
  border-radius: 12px;
  padding: 20px;
  margin-bottom: 20px;
}

.filters-grid {
  display: flex;
  gap: 20px;
  align-items: center;
}

.filter-item {
  display: flex;
  align-items: center;
}

/* 评估信息样式 */
.assessment-info {
  line-height: 1.4;
}

.assessment-name {
  color: #e0f7ff;
  font-weight: 500;
}

.assessment-area {
  color: rgba(160, 208, 255, 0.6);
  font-size: 11px;
}

/* 评分样式 */
.score-value {
  font-weight: 600;
  text-align: center;
  padding: 4px 8px;
  border-radius: 4px;
}

.score-value.excellent {
  background: rgba(82, 196, 26, 0.2);
  color: #52c41a;
}

.score-value.good {
  background: rgba(24, 144, 255, 0.2);
  color: #1890ff;
}

.score-value.normal {
  background: rgba(160, 208, 255, 0.2);
  color: #a0d0ff;
}

.score-value.warning {
  background: rgba(250, 173, 20, 0.2);
  color: #faad14;
}

.score-value.danger {
  background: rgba(255, 77, 79, 0.2);
  color: #ff4d4f;
}

/* 评估日期样式 */
.assessment-date {
  color: rgba(160, 208, 255, 0.8);
  font-size: 12px;
}

/* 分页样式 */
.pagination {
  margin-top: 20px;
  display: flex;
  justify-content: flex-end;
}

/* 预警样式 */
.alerts-list {
  display: flex;
  flex-direction: column;
  gap: 15px;
}

.alert-item {
  display: flex;
  gap: 15px;
  background: rgba(0, 30, 60, 0.4);
  border: 1px solid rgba(0, 150, 255, 0.2);
  border-radius: 8px;
  padding: 15px;
  align-items: flex-start;
}

.alert-item.danger {
  border-left: 4px solid #ff4d4f;
  background: rgba(255, 77, 79, 0.1);
}

.alert-item.warning {
  border-left: 4px solid #faad14;
  background: rgba(250, 173, 20, 0.1);
}

.alert-icon {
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

.alert-content {
  flex: 1;
}

.alert-title {
  color: #e0f7ff;
  font-size: 14px;
  font-weight: 600;
  margin-bottom: 4px;
}

.alert-desc {
  color: rgba(160, 208, 255, 0.8);
  font-size: 13px;
  line-height: 1.4;
  margin-bottom: 4px;
}

.alert-time {
  color: rgba(160, 208, 255, 0.6);
  font-size: 11px;
}

.alert-actions {
  display: flex;
  align-items: flex-start;
}

.empty-alerts {
  text-align: center;
  padding: 40px 20px;
}

.empty-icon {
  font-size: 48px;
  margin-bottom: 15px;
}

.empty-text {
  color: rgba(160, 208, 255, 0.6);
  font-size: 14px;
}

/* 趋势图表样式 */
.trend-chart {
  background: rgba(0, 30, 60, 0.4);
  border-radius: 8px;
  padding: 20px;
}

.chart-header {
  margin-bottom: 20px;
}

.chart-title {
  color: #00ffff;
  font-size: 16px;
  font-weight: 600;
  margin-bottom: 4px;
}

.chart-subtitle {
  color: rgba(160, 208, 255, 0.7);
  font-size: 12px;
}

.chart-line {
  position: relative;
  height: 200px;
  border-left: 1px solid rgba(160, 208, 255, 0.2);
  border-bottom: 1px solid rgba(160, 208, 255, 0.2);
  padding-left: 20px;
  padding-bottom: 20px;
}

.line-point {
  position: absolute;
  width: 8px;
  height: 8px;
  border-radius: 50%;
  background: #00ffff;
  box-shadow: 0 0 10px #00ffff;
  cursor: pointer;
  transition: transform 0.3s;
}

.line-point:hover {
  transform: scale(1.5);
}

.chart-x-axis {
  position: absolute;
  bottom: 0;
  left: 20px;
  right: 0;
  display: flex;
  justify-content: space-between;
  padding-top: 10px;
}

.axis-label {
  color: rgba(160, 208, 255, 0.6);
  font-size: 11px;
}

/* 指标样式 */
.indicators-list {
  display: flex;
  flex-direction: column;
  gap: 15px;
}

.indicator-item {
  background: rgba(0, 30, 60, 0.4);
  border: 1px solid rgba(0, 150, 255, 0.2);
  border-radius: 8px;
  padding: 15px;
}

.indicator-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 10px;
}

.indicator-name {
  color: #e0f7ff;
  font-size: 14px;
  font-weight: 600;
}

.indicator-value {
  color: #00ffff;
  font-size: 16px;
  font-weight: 700;
}

.indicator-status {
  margin-top: 10px;
}

.status-text {
  color: rgba(160, 208, 255, 0.8);
  font-size: 12px;
  margin-top: 5px;
  text-align: right;
}

/* 标准样式 */
.standards-list {
  display: flex;
  flex-direction: column;
  gap: 10px;
}

.standard-item {
  display: flex;
  align-items: center;
}

.standard-range {
  flex: 1;
  padding: 10px 15px;
  border-radius: 8px;
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.standard-range.excellent {
  background: rgba(82, 196, 26, 0.2);
  border: 1px solid rgba(82, 196, 26, 0.3);
}

.standard-range.good {
  background: rgba(24, 144, 255, 0.2);
  border: 1px solid rgba(24, 144, 255, 0.3);
}

.standard-range.normal {
  background: rgba(160, 208, 255, 0.2);
  border: 1px solid rgba(160, 208, 255, 0.3);
}

.standard-range.warning {
  background: rgba(250, 173, 20, 0.2);
  border: 1px solid rgba(250, 173, 20, 0.3);
}

.standard-range.danger {
  background: rgba(255, 77, 79, 0.2);
  border: 1px solid rgba(255, 77, 79, 0.3);
}

.range-label {
  color: #e0f7ff;
  font-size: 13px;
  font-weight: 600;
}

.range-value {
  color: rgba(160, 208, 255, 0.8);
  font-size: 12px;
}

/* 快捷操作样式 */
.quick-actions-grid {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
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

/* 表单样式 */
.assessment-form {
  max-height: 500px;
  overflow-y: auto;
}

/* 响应式调整 */
@media (max-width: 1200px) {
  .content-grid {
    grid-template-columns: 1fr;
  }

  .filters-grid {
    flex-wrap: wrap;
  }
}

@media (max-width: 768px) {
  .filters-grid {
    flex-direction: column;
    align-items: stretch;
  }

  .filter-item {
    width: 100%;
  }

  .quick-actions-grid {
    grid-template-columns: 1fr;
  }
}
</style>
