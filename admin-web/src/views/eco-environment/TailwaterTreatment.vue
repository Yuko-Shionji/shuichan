<template>
  <div class="page-container">
    <!-- 页面标题 -->
    <div class="page-header">
      <div class="header-content">
        <h1 class="page-title">尾水处理</h1>
        <p class="page-subtitle">实时监测和管理尾水处理系统，确保达标排放和生态环境保护</p>
      </div>
      <div class="header-actions">
        <el-button type="primary" :icon="Plus" @click="addTreatment">添加处理记录</el-button>
        <el-button type="success" :icon="Refresh" @click="refreshData">刷新数据</el-button>
        <el-button type="warning" :icon="Download" @click="exportTreatment">导出记录</el-button>
        <el-button type="info" :icon="Help" @click="showHelp">帮助中心</el-button>
      </div>
    </div>

    <!-- 尾水处理概览 -->
    <div class="stats-grid">
      <div class="stat-item tailwater-stat">
        <div class="stat-icon">💧</div>
        <div class="stat-value">85%</div>
        <div class="stat-label">处理达标率</div>
        <div class="stat-trend positive">+5.2%</div>
      </div>
      <div class="stat-item tailwater-stat">
        <div class="stat-icon">📊</div>
        <div class="stat-value">1,250吨/日</div>
        <div class="stat-label">日处理量</div>
        <div class="stat-trend positive">+8.5%</div>
      </div>
      <div class="stat-item tailwater-stat">
        <div class="stat-icon">⚡</div>
        <div class="stat-value">8.5度/吨</div>
        <div class="stat-label">单位能耗</div>
        <div class="stat-trend negative">-2.3%</div>
      </div>
      <div class="stat-item tailwater-stat">
        <div class="stat-icon">💰</div>
        <div class="stat-value">¥12.5万/月</div>
        <div class="stat-label">处理成本</div>
        <div class="stat-trend negative">-3.5%</div>
      </div>
    </div>

    <!-- 搜索筛选 -->
    <div class="search-filters">
      <div class="filters-grid">
        <div class="filter-item">
          <el-input
            v-model="searchQuery"
            placeholder="搜索处理站/区域"
            prefix-icon="Search"
            clearable
            style="width: 250px"
          />
        </div>
        <div class="filter-item">
          <el-select
            v-model="stationFilter"
            placeholder="处理站"
            clearable
            style="width: 180px"
          >
            <el-option label="全部处理站" value="all" />
            <el-option label="一号处理站" value="station1" />
            <el-option label="二号处理站" value="station2" />
            <el-option label="三号处理站" value="station3" />
          </el-select>
        </div>
        <div class="filter-item">
          <el-select
            v-model="statusFilter"
            placeholder="处理状态"
            clearable
            style="width: 180px"
          >
            <el-option label="全部状态" value="all" />
            <el-option label="正常" value="normal" />
            <el-option label="异常" value="abnormal" />
            <el-option label="维护" value="maintenance" />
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
      <!-- 左侧：尾水处理记录 -->
      <div class="left-column">
        <div class="tech-card">
          <div class="card-header">
            <h3>尾水处理记录</h3>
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
            <div class="treatment-table">
              <el-table :data="filteredTreatments" class="data-table" style="width: 100%" stripe>
                <el-table-column type="index" label="序号" width="80" />
                <el-table-column prop="treatmentStation" label="处理站" min-width="150">
                  <template #default="scope">
                    <div class="station-info">
                      <div class="station-name">{{ scope.row.treatmentStation }}</div>
                      <div class="station-area">{{ scope.row.area }}</div>
                    </div>
                  </template>
                </el-table-column>
                <el-table-column prop="treatmentType" label="处理类型" width="120" />
                <el-table-column prop="treatmentVolume" label="处理水量" width="120">
                  <template #default="scope">
                    <div class="volume-value">{{ scope.row.treatmentVolume }} 吨</div>
                  </template>
                </el-table-column>
                <el-table-column prop="inletCOD" label="进水COD" width="120">
                  <template #default="scope">
                    <div class="cod-value">{{ scope.row.inletCOD }} mg/L</div>
                  </template>
                </el-table-column>
                <el-table-column prop="outletCOD" label="出水COD" width="120">
                  <template #default="scope">
                    <div class="cod-value" :class="getCODClass(scope.row.outletCOD)">
                      {{ scope.row.outletCOD }} mg/L
                    </div>
                  </template>
                </el-table-column>
                <el-table-column prop="status" label="处理状态" width="100">
                  <template #default="scope">
                    <el-tag :type="getStatusTagType(scope.row.status)">
                      {{ scope.row.status }}
                    </el-tag>
                  </template>
                </el-table-column>
                <el-table-column prop="treatmentDate" label="处理日期" width="150">
                  <template #default="scope">
                    <div class="treatment-date">{{ formatDate(scope.row.treatmentDate) }}</div>
                  </template>
                </el-table-column>
                <el-table-column label="操作" width="180" fixed="right">
                  <template #default="scope">
                    <el-button size="small" @click="viewTreatment(scope.row)">详情</el-button>
                    <el-button size="small" type="primary" @click="editTreatment(scope.row)">编辑</el-button>
                    <el-button size="small" type="danger" @click="deleteTreatment(scope.row)">删除</el-button>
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
                :total="filteredTreatments.length"
                @size-change="handleSizeChange"
                @current-change="handleCurrentChange"
              />
            </div>
          </div>
        </div>

        <!-- 处理站状态 -->
        <div class="tech-card">
          <div class="card-header">
            <h3>处理站状态</h3>
            <div class="card-actions">
              <el-button type="text" :icon="Monitor" @click="viewAllStations">查看全部</el-button>
            </div>
          </div>
          <div class="card-body">
            <div class="stations-list">
              <div class="station-item" v-for="station in treatmentStations" :key="station.id">
                <div class="station-header">
                  <div class="station-name">{{ station.name }}</div>
                  <el-tag :type="getStatusTagType(station.status)">{{ station.status }}</el-tag>
                </div>
                <div class="station-info">
                  <div class="info-item">
                    <div class="info-label">处理能力</div>
                    <div class="info-value">{{ station.capacity }} 吨/日</div>
                  </div>
                  <div class="info-item">
                    <div class="info-label">当前负荷</div>
                    <div class="info-value">{{ station.load }}%</div>
                  </div>
                  <div class="info-item">
                    <div class="info-label">运行时间</div>
                    <div class="info-value">{{ station.runTime }} 小时</div>
                  </div>
                </div>
                <div class="station-progress">
                  <el-progress :percentage="station.load" :color="getProgressColor(station.load)" />
                </div>
              </div>
            </div>
          </div>
        </div>
      </div>

      <!-- 右侧：尾水处理分析 -->
      <div class="right-column">
        <!-- 处理效果趋势 -->
        <div class="tech-card">
          <div class="card-header">
            <h3>处理效果趋势</h3>
            <div class="card-actions">
              <el-select v-model="trendPeriod" size="small" style="width: 120px;">
                <el-option label="近7天" value="7" />
                <el-option label="近30天" value="30" />
                <el-option label="近90天" value="90" />
              </el-select>
            </div>
          </div>
          <div class="card-body">
            <div class="treatment-trend">
              <!-- 模拟处理效果趋势图表 -->
              <div class="trend-chart">
                <div class="chart-header">
                  <div class="chart-title">COD处理效果趋势</div>
                  <div class="chart-subtitle">数值越低越好</div>
                </div>
                <div class="chart-content">
                  <div class="chart-lines">
                    <div class="chart-line inlet">
                      <div class="line-point" style="left: 0%; bottom: 80%;" data-date="1月" data-value="120 mg/L"></div>
                      <div class="line-point" style="left: 20%; bottom: 75%;" data-date="2月" data-value="110 mg/L"></div>
                      <div class="line-point" style="left: 40%; bottom: 70%;" data-date="3月" data-value="100 mg/L"></div>
                      <div class="line-point" style="left: 60%; bottom: 65%;" data-date="4月" data-value="90 mg/L"></div>
                      <div class="line-point" style="left: 80%; bottom: 60%;" data-date="5月" data-value="80 mg/L"></div>
                      <div class="line-point" style="left: 100%; bottom: 55%;" data-date="6月" data-value="70 mg/L"></div>
                    </div>
                    <div class="chart-line outlet">
                      <div class="line-point" style="left: 0%; bottom: 30%;" data-date="1月" data-value="35 mg/L"></div>
                      <div class="line-point" style="left: 20%; bottom: 25%;" data-date="2月" data-value="30 mg/L"></div>
                      <div class="line-point" style="left: 40%; bottom: 20%;" data-date="3月" data-value="25 mg/L"></div>
                      <div class="line-point" style="left: 60%; bottom: 15%;" data-date="4月" data-value="20 mg/L"></div>
                      <div class="line-point" style="left: 80%; bottom: 10%;" data-date="5月" data-value="15 mg/L"></div>
                      <div class="line-point" style="left: 100%; bottom: 5%;" data-date="6月" data-value="10 mg/L"></div>
                    </div>
                  </div>
                  <div class="chart-x-axis">
                    <div class="axis-label">1月</div>
                    <div class="axis-label">2月</div>
                    <div class="axis-label">3月</div>
                    <div class="axis-label">4月</div>
                    <div class="axis-label">5月</div>
                    <div class="axis-label">6月</div>
                  </div>
                  <div class="chart-legend">
                    <div class="legend-item">
                      <span class="legend-color inlet"></span>
                      <span class="legend-text">进水COD</span>
                    </div>
                    <div class="legend-item">
                      <span class="legend-color outlet"></span>
                      <span class="legend-text">出水COD</span>
                    </div>
                  </div>
                </div>
              </div>
            </div>
          </div>
        </div>

        <!-- 处理成本分析 -->
        <div class="tech-card">
          <div class="card-header">
            <h3>处理成本分析</h3>
            <div class="card-actions">
              <el-button type="text" :icon="Refresh" @click="refreshCost">刷新</el-button>
            </div>
          </div>
          <div class="card-body">
            <div class="cost-analysis">
              <div class="cost-item" v-for="cost in costItems" :key="cost.id">
                <div class="cost-header">
                  <div class="cost-name">{{ cost.name }}</div>
                  <div class="cost-value">¥{{ cost.value }}/吨</div>
                </div>
                <div class="cost-percentage">
                  <el-progress :percentage="cost.percentage" :color="getCostColor(cost.percentage)" />
                </div>
              </div>
            </div>
          </div>
        </div>

        <!-- 排放标准 -->
        <div class="tech-card">
          <div class="card-header">
            <h3>排放标准</h3>
            <div class="card-actions">
              <el-button type="text" :icon="Setting" @click="editStandards">编辑</el-button>
            </div>
          </div>
          <div class="card-body">
            <div class="standards-list">
              <div class="standard-item">
                <div class="standard-header">
                  <div class="standard-name">COD</div>
                  <div class="standard-value">≤ 50 mg/L</div>
                </div>
                <div class="standard-desc">化学需氧量</div>
              </div>
              <div class="standard-item">
                <div class="standard-header">
                  <div class="standard-name">BOD</div>
                  <div class="standard-value">≤ 10 mg/L</div>
                </div>
                <div class="standard-desc">生化需氧量</div>
              </div>
              <div class="standard-item">
                <div class="standard-header">
                  <div class="standard-name">SS</div>
                  <div class="standard-value">≤ 20 mg/L</div>
                </div>
                <div class="standard-desc">悬浮物</div>
              </div>
              <div class="standard-item">
                <div class="standard-header">
                  <div class="standard-name">氨氮</div>
                  <div class="standard-value">≤ 5 mg/L</div>
                </div>
                <div class="standard-desc">氨氮含量</div>
              </div>
              <div class="standard-item">
                <div class="standard-header">
                  <div class="standard-name">pH</div>
                  <div class="standard-value">6-9</div>
                </div>
                <div class="standard-desc">酸碱度</div>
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
              <div class="action-item" @click="quickAction('addRecord')">
                <div class="action-icon">📋</div>
                <div class="action-text">添加记录</div>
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
              <div class="action-item" @click="quickAction('maintenance')">
                <div class="action-icon">🔧</div>
                <div class="action-text">设备维护</div>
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

    <!-- 尾水处理记录模态框 -->
    <el-dialog v-model="dialogVisible" :title="dialogTitle" width="600px">
      <div class="treatment-form">
        <el-form :model="formData" label-width="120px">
          <el-form-item label="处理站">
            <el-select v-model="formData.treatmentStation" placeholder="请选择处理站">
              <el-option label="一号处理站" value="一号处理站" />
              <el-option label="二号处理站" value="二号处理站" />
              <el-option label="三号处理站" value="三号处理站" />
            </el-select>
          </el-form-item>
          <el-form-item label="处理区域">
            <el-select v-model="formData.area" placeholder="请选择处理区域">
              <el-option label="养殖区A" value="养殖区A" />
              <el-option label="养殖区B" value="养殖区B" />
              <el-option label="养殖区C" value="养殖区C" />
            </el-select>
          </el-form-item>
          <el-form-item label="处理类型">
            <el-select v-model="formData.treatmentType" placeholder="请选择处理类型">
              <el-option label="物理处理" value="物理处理" />
              <el-option label="化学处理" value="化学处理" />
              <el-option label="生物处理" value="生物处理" />
              <el-option label="综合处理" value="综合处理" />
            </el-select>
          </el-form-item>
          <el-form-item label="处理水量">
            <el-input-number v-model="formData.treatmentVolume" :min="0" :step="1" placeholder="请输入处理水量" />
          </el-form-item>
          <el-form-item label="进水COD">
            <el-input-number v-model="formData.inletCOD" :min="0" :step="1" placeholder="请输入进水COD" />
          </el-form-item>
          <el-form-item label="出水COD">
            <el-input-number v-model="formData.outletCOD" :min="0" :step="1" placeholder="请输入出水COD" />
          </el-form-item>
          <el-form-item label="处理状态">
            <el-select v-model="formData.status" placeholder="请选择处理状态">
              <el-option label="正常" value="正常" />
              <el-option label="异常" value="异常" />
              <el-option label="维护" value="维护" />
            </el-select>
          </el-form-item>
          <el-form-item label="处理日期">
            <el-date-picker v-model="formData.treatmentDate" type="datetime" placeholder="请选择处理日期" />
          </el-form-item>
          <el-form-item label="处理备注">
            <el-input v-model="formData.remark" type="textarea" placeholder="请输入处理备注" :rows="3" />
          </el-form-item>
        </el-form>
      </div>
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="dialogVisible = false">取消</el-button>
          <el-button type="primary" @click="saveTreatment">保存</el-button>
        </span>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted, onUnmounted } from 'vue'
import { Plus, Refresh, Download, Help, Search, Monitor, Setting, Filter } from '@element-plus/icons-vue'
import { ElMessage, ElMessageBox } from 'element-plus'

// 数据
const searchQuery = ref('')
const stationFilter = ref('all')
const statusFilter = ref('all')
const dateRange = ref([])
const currentPage = ref(1)
const pageSize = ref(10)
const trendPeriod = ref('30')
const dialogVisible = ref(false)
const dialogTitle = ref('添加处理记录')

// 处理记录数据
const treatmentData = reactive([
  {
    id: 1,
    treatmentStation: '一号处理站',
    area: '养殖区A',
    treatmentType: '综合处理',
    treatmentVolume: 450,
    inletCOD: 85,
    outletCOD: 15,
    status: '正常',
    treatmentDate: new Date('2024-01-20 14:30:00')
  },
  {
    id: 2,
    treatmentStation: '二号处理站',
    area: '养殖区B',
    treatmentType: '生物处理',
    treatmentVolume: 350,
    inletCOD: 90,
    outletCOD: 18,
    status: '正常',
    treatmentDate: new Date('2024-01-20 13:45:00')
  },
  {
    id: 3,
    treatmentStation: '三号处理站',
    area: '养殖区C',
    treatmentType: '物理处理',
    treatmentVolume: 450,
    inletCOD: 80,
    outletCOD: 12,
    status: '正常',
    treatmentDate: new Date('2024-01-20 12:30:00')
  }
])

// 处理站数据
const treatmentStations = reactive([
  {
    id: 1,
    name: '一号处理站',
    capacity: 500,
    load: 90,
    runTime: 20,
    status: '正常'
  },
  {
    id: 2,
    name: '二号处理站',
    capacity: 400,
    load: 87.5,
    runTime: 18,
    status: '正常'
  },
  {
    id: 3,
    name: '三号处理站',
    capacity: 500,
    load: 90,
    runTime: 22,
    status: '正常'
  }
])

// 成本数据
const costItems = reactive([
  {
    id: 1,
    name: '电费',
    value: 3.5,
    percentage: 40
  },
  {
    id: 2,
    name: '药剂费',
    value: 2.5,
    percentage: 30
  },
  {
    id: 3,
    name: '人工费',
    value: 1.5,
    percentage: 18
  },
  {
    id: 4,
    name: '维护费',
    value: 1.0,
    percentage: 12
  }
])

// 表单数据
const formData = reactive({
  treatmentStation: '',
  area: '',
  treatmentType: '',
  treatmentVolume: 0,
  inletCOD: 0,
  outletCOD: 0,
  status: '',
  treatmentDate: new Date(),
  remark: ''
})

// 计算属性
const filteredTreatments = computed(() => {
  let result = treatmentData
  if (searchQuery.value) {
    const query = searchQuery.value.toLowerCase()
    result = result.filter(item =>
      item.treatmentStation.toLowerCase().includes(query) ||
      item.area.toLowerCase().includes(query)
    )
  }
  if (stationFilter.value !== 'all') {
    result = result.filter(item => item.treatmentStation === stationFilter.value)
  }
  if (statusFilter.value !== 'all') {
    result = result.filter(item => item.status === statusFilter.value)
  }
  return result
})

// 方法
const getCODClass = (cod) => {
  if (cod <= 50) return 'normal'
  if (cod <= 100) return 'warning'
  return 'danger'
}

const getStatusTagType = (status) => {
  switch (status) {
    case '正常': return 'success'
    case '异常': return 'danger'
    case '维护': return 'warning'
    default: return 'info'
  }
}

const getProgressColor = (load) => {
  if (load > 90) return '#ff4d4f'
  if (load > 70) return '#faad14'
  return '#52c41a'
}

const getCostColor = (percentage) => {
  if (percentage > 30) return '#ff4d4f'
  if (percentage > 20) return '#faad14'
  return '#52c41a'
}

const formatDate = (date) => {
  if (!date) return ''
  return new Date(date).toLocaleString('zh-CN')
}

const refreshData = () => {
  ElMessage.success('尾水处理数据已刷新')
}

const exportTreatment = () => {
  ElMessage.success('尾水处理记录导出成功')
}

const showHelp = () => {
  ElMessage.info('尾水处理帮助中心功能开发中...')
}

const addTreatment = () => {
  dialogTitle.value = '添加处理记录'
  Object.assign(formData, {
    treatmentStation: '',
    area: '',
    treatmentType: '',
    treatmentVolume: 0,
    inletCOD: 0,
    outletCOD: 0,
    status: '',
    treatmentDate: new Date(),
    remark: ''
  })
  dialogVisible.value = true
}

const editTreatment = (item) => {
  dialogTitle.value = '编辑处理记录'
  Object.assign(formData, {
    treatmentStation: item.treatmentStation,
    area: item.area,
    treatmentType: item.treatmentType,
    treatmentVolume: item.treatmentVolume,
    inletCOD: item.inletCOD,
    outletCOD: item.outletCOD,
    status: item.status,
    treatmentDate: item.treatmentDate,
    remark: ''
  })
  dialogVisible.value = true
}

const saveTreatment = () => {
  ElMessage.success('尾水处理记录保存成功')
  dialogVisible.value = false
}

const deleteTreatment = (item) => {
  ElMessageBox.confirm(`确定要删除${item.treatmentStation}的处理记录吗？`, '删除确认', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'danger'
  }).then(() => {
    ElMessage.success('尾水处理记录删除成功')
  }).catch(() => {
    ElMessage.info('已取消删除操作')
  })
}

const viewTreatment = (item) => {
  ElMessage.info(`查看${item.treatmentStation}的处理记录详情`)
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
  stationFilter.value = 'all'
  statusFilter.value = 'all'
  dateRange.value = []
  ElMessage.success('筛选条件已重置')
}

const viewAllStations = () => {
  ElMessage.info('查看全部处理站功能开发中...')
}

const refreshCost = () => {
  ElMessage.success('处理成本数据已刷新')
}

const editStandards = () => {
  ElMessage.info('编辑排放标准功能开发中...')
}

const quickAction = (action) => {
  const actionMap = {
    'addRecord': '添加记录',
    'generateReport': '生成报告',
    'exportData': '导出数据',
    'systemSettings': '系统设置',
    'maintenance': '设备维护',
    'helpCenter': '帮助中心'
  }
  ElMessage.info(`执行快捷操作: ${actionMap[action]}`)
}

// 生命周期
onMounted(() => {
  console.log('尾水处理组件已挂载')
})

onUnmounted(() => {
  console.log('尾水处理组件已卸载')
})
</script>

<style scoped>
@import '@/styles/page-styles.scss';

/* 尾水处理统计卡片特殊样式 */
.tailwater-stat {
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

/* 处理站信息样式 */
.station-info {
  line-height: 1.4;
}

.station-name {
  color: #e0f7ff;
  font-weight: 500;
}

.station-area {
  color: rgba(160, 208, 255, 0.6);
  font-size: 11px;
}

/* 水量和COD样式 */
.volume-value {
  color: #a0d0ff;
  font-weight: 500;
}

.cod-value {
  font-weight: 500;
}

.cod-value.normal {
  color: #52c41a;
}

.cod-value.warning {
  color: #faad14;
}

.cod-value.danger {
  color: #ff4d4f;
}

/* 处理日期样式 */
.treatment-date {
  color: rgba(160, 208, 255, 0.8);
  font-size: 12px;
}

/* 分页样式 */
.pagination {
  margin-top: 20px;
  display: flex;
  justify-content: flex-end;
}

/* 处理站列表样式 */
.stations-list {
  display: flex;
  flex-direction: column;
  gap: 15px;
}

.station-item {
  background: rgba(0, 30, 60, 0.4);
  border: 1px solid rgba(0, 150, 255, 0.2);
  border-radius: 8px;
  padding: 15px;
}

.station-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 15px;
}

.station-name {
  color: #e0f7ff;
  font-size: 14px;
  font-weight: 600;
}

.station-info {
  display: flex;
  gap: 20px;
  margin-bottom: 15px;
}

.info-item {
  flex: 1;
  text-align: center;
}

.info-label {
  color: rgba(160, 208, 255, 0.8);
  font-size: 12px;
  margin-bottom: 4px;
}

.info-value {
  color: #a0d0ff;
  font-size: 14px;
  font-weight: 600;
}

.station-progress {
  margin-top: 10px;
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

.chart-lines {
  position: relative;
  height: 200px;
  border-left: 1px solid rgba(160, 208, 255, 0.2);
  border-bottom: 1px solid rgba(160, 208, 255, 0.2);
  padding-left: 20px;
  padding-bottom: 20px;
}

.chart-line {
  position: absolute;
  top: 0;
  left: 20px;
  right: 0;
  bottom: 20px;
  display: flex;
  align-items: flex-end;
  gap: 20%;
}

.chart-line.inlet {
  background: linear-gradient(to right, rgba(255, 77, 79, 0.1), transparent);
}

.chart-line.outlet {
  background: linear-gradient(to right, rgba(82, 196, 26, 0.1), transparent);
}

.line-point {
  position: absolute;
  width: 8px;
  height: 8px;
  border-radius: 50%;
  cursor: pointer;
  transition: transform 0.3s;
}

.chart-line.inlet .line-point {
  background: #ff4d4f;
  box-shadow: 0 0 10px #ff4d4f;
}

.chart-line.outlet .line-point {
  background: #52c41a;
  box-shadow: 0 0 10px #52c41a;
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

.chart-legend {
  display: flex;
  justify-content: center;
  gap: 20px;
  margin-top: 20px;
}

.legend-item {
  display: flex;
  align-items: center;
  gap: 8px;
}

.legend-color {
  width: 16px;
  height: 2px;
  background: currentColor;
}

.legend-color.inlet {
  color: #ff4d4f;
}

.legend-color.outlet {
  color: #52c41a;
}

.legend-text {
  color: rgba(160, 208, 255, 0.8);
  font-size: 12px;
}

/* 成本分析样式 */
.cost-analysis {
  display: flex;
  flex-direction: column;
  gap: 15px;
}

.cost-item {
  background: rgba(0, 30, 60, 0.4);
  border: 1px solid rgba(0, 150, 255, 0.2);
  border-radius: 8px;
  padding: 15px;
}

.cost-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 10px;
}

.cost-name {
  color: #e0f7ff;
  font-size: 14px;
  font-weight: 600;
}

.cost-value {
  color: #00ffff;
  font-size: 14px;
  font-weight: 700;
}

.cost-percentage {
  margin-top: 10px;
}

/* 标准样式 */
.standards-list {
  display: flex;
  flex-direction: column;
  gap: 10px;
}

.standard-item {
  background: rgba(0, 30, 60, 0.4);
  border: 1px solid rgba(0, 150, 255, 0.2);
  border-radius: 8px;
  padding: 15px;
}

.standard-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 5px;
}

.standard-name {
  color: #e0f7ff;
  font-size: 14px;
  font-weight: 600;
}

.standard-value {
  color: #00ffff;
  font-size: 14px;
  font-weight: 700;
}

.standard-desc {
  color: rgba(160, 208, 255, 0.6);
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
.treatment-form {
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
