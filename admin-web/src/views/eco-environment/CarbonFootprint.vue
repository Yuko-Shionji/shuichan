<template>
  <div class="page-container">
    <!-- 页面标题 -->
    <div class="page-header">
      <div class="header-content">
        <h1 class="page-title">碳足迹</h1>
        <p class="page-subtitle">监测和管理养殖过程中的碳排放，实现低碳养殖和可持续发展</p>
      </div>
      <div class="header-actions">
        <el-button type="primary" :icon="Plus" @click="addFootprint">添加记录</el-button>
        <el-button type="success" :icon="Refresh" @click="refreshData">刷新数据</el-button>
        <el-button type="warning" :icon="Download" @click="exportFootprint">导出记录</el-button>
        <el-button type="info" :icon="Help" @click="showHelp">帮助中心</el-button>
      </div>
    </div>

    <!-- 碳足迹概览 -->
    <div class="stats-grid">
      <div class="stat-item carbon-stat">
        <div class="stat-icon">🌍</div>
        <div class="stat-value">125吨</div>
        <div class="stat-label">年碳排放量</div>
        <div class="stat-trend negative">-8.5%</div>
      </div>
      <div class="stat-item carbon-stat">
        <div class="stat-icon">📊</div>
        <div class="stat-value">0.85kg/kg</div>
        <div class="stat-label">单位产品排放</div>
        <div class="stat-trend negative">-12.3%</div>
      </div>
      <div class="stat-item carbon-stat">
        <div class="stat-icon">💡</div>
        <div class="stat-value">45%</div>
        <div class="stat-label">减排目标完成率</div>
        <div class="stat-trend positive">+15.2%</div>
      </div>
      <div class="stat-item carbon-stat">
        <div class="stat-icon">💰</div>
        <div class="stat-value">¥8.5万</div>
        <div class="stat-label">碳交易收益</div>
        <div class="stat-trend positive">+25.5%</div>
      </div>
    </div>

    <!-- 搜索筛选 -->
    <div class="search-filters">
      <div class="filters-grid">
        <div class="filter-item">
          <el-input
            v-model="searchQuery"
            placeholder="搜索区域/类型"
            prefix-icon="Search"
            clearable
            style="width: 250px"
          />
        </div>
        <div class="filter-item">
          <el-select
            v-model="areaFilter"
            placeholder="排放区域"
            clearable
            style="width: 180px"
          >
            <el-option label="全部区域" value="all" />
            <el-option label="养殖区A" value="areaA" />
            <el-option label="养殖区B" value="areaB" />
            <el-option label="养殖区C" value="areaC" />
            <el-option label="处理区" value="treatment" />
          </el-select>
        </div>
        <div class="filter-item">
          <el-select
            v-model="typeFilter"
            placeholder="排放类型"
            clearable
            style="width: 180px"
          >
            <el-option label="全部类型" value="all" />
            <el-option label="能源消耗" value="energy" />
            <el-option label="饲料生产" value="feed" />
            <el-option label="养殖过程" value="farming" />
            <el-option label="尾水处理" value="tailwater" />
            <el-option label="运输物流" value="transport" />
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
      <!-- 左侧：碳足迹记录 -->
      <div class="left-column">
        <div class="tech-card">
          <div class="card-header">
            <h3>碳足迹记录</h3>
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
            <div class="footprint-table">
              <el-table :data="filteredFootprints" class="data-table" style="width: 100%" stripe>
                <el-table-column type="index" label="序号" width="80" />
                <el-table-column prop="emissionArea" label="排放区域" min-width="150">
                  <template #default="scope">
                    <div class="area-info">
                      <div class="area-name">{{ scope.row.emissionArea }}</div>
                      <div class="area-type">{{ scope.row.emissionType }}</div>
                    </div>
                  </template>
                </el-table-column>
                <el-table-column prop="emissionAmount" label="排放量" width="120">
                  <template #default="scope">
                    <div class="emission-value">{{ scope.row.emissionAmount }} 吨CO₂</div>
                  </template>
                </el-table-column>
                <el-table-column prop="emissionIntensity" label="排放强度" width="120">
                  <template #default="scope">
                    <div class="intensity-value">{{ scope.row.emissionIntensity }} kg/kg</div>
                  </template>
                </el-table-column>
                <el-table-column prop="reductionMeasures" label="减排措施" width="150">
                  <template #default="scope">
                    <div class="measures-list">
                      <el-tag size="small" v-for="(measure, index) in scope.row.reductionMeasures.slice(0, 2)" :key="index">
                        {{ measure }}
                      </el-tag>
                      <el-tag size="small" v-if="scope.row.reductionMeasures.length > 2" type="info">
                        +{{ scope.row.reductionMeasures.length - 2 }}
                      </el-tag>
                    </div>
                  </template>
                </el-table-column>
                <el-table-column prop="status" label="状态" width="100">
                  <template #default="scope">
                    <el-tag :type="getStatusTagType(scope.row.status)">
                      {{ scope.row.status }}
                    </el-tag>
                  </template>
                </el-table-column>
                <el-table-column prop="recordDate" label="记录日期" width="150">
                  <template #default="scope">
                    <div class="record-date">{{ formatDate(scope.row.recordDate) }}</div>
                  </template>
                </el-table-column>
                <el-table-column label="操作" width="180" fixed="right">
                  <template #default="scope">
                    <el-button size="small" @click="viewFootprint(scope.row)">详情</el-button>
                    <el-button size="small" type="primary" @click="editFootprint(scope.row)">编辑</el-button>
                    <el-button size="small" type="danger" @click="deleteFootprint(scope.row)">删除</el-button>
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
                :total="filteredFootprints.length"
                @size-change="handleSizeChange"
                @current-change="handleCurrentChange"
              />
            </div>
          </div>
        </div>

        <!-- 减排措施 -->
        <div class="tech-card">
          <div class="card-header">
            <h3>减排措施</h3>
            <div class="card-actions">
              <el-button type="text" :icon="Plus" @click="addMeasure">添加措施</el-button>
            </div>
          </div>
          <div class="card-body">
            <div class="measures-grid">
              <div class="measure-item" v-for="measure in reductionMeasures" :key="measure.id">
                <div class="measure-icon">{{ measure.icon }}</div>
                <div class="measure-content">
                  <div class="measure-title">{{ measure.title }}</div>
                  <div class="measure-desc">{{ measure.description }}</div>
                  <div class="measure-effect">
                    <div class="effect-label">预计减排</div>
                    <div class="effect-value">{{ measure.emissionReduction }} 吨CO₂/年</div>
                  </div>
                </div>
                <div class="measure-status">
                  <el-tag :type="getStatusTagType(measure.status)">{{ measure.status }}</el-tag>
                </div>
              </div>
            </div>
          </div>
        </div>
      </div>

      <!-- 右侧：碳足迹分析 -->
      <div class="right-column">
        <!-- 碳排放趋势 -->
        <div class="tech-card">
          <div class="card-header">
            <h3>碳排放趋势</h3>
            <div class="card-actions">
              <el-select v-model="trendPeriod" size="small" style="width: 120px;">
                <el-option label="近7天" value="7" />
                <el-option label="近30天" value="30" />
                <el-option label="近90天" value="90" />
                <el-option label="近1年" value="365" />
              </el-select>
            </div>
          </div>
          <div class="card-body">
            <div class="emission-trend">
              <!-- 模拟碳排放趋势图表 -->
              <div class="trend-chart">
                <div class="chart-header">
                  <div class="chart-title">碳排放趋势图</div>
                  <div class="chart-subtitle">数值越低越好</div>
                </div>
                <div class="chart-content">
                  <div class="chart-bars">
                    <div class="bar-item">
                      <div class="bar-label">1月</div>
                      <div class="bar-container">
                        <div class="bar-fill" style="height: 80%;" data-value="12吨"></div>
                      </div>
                      <div class="bar-value">12吨</div>
                    </div>
                    <div class="bar-item">
                      <div class="bar-label">2月</div>
                      <div class="bar-container">
                        <div class="bar-fill" style="height: 75%;" data-value="11吨"></div>
                      </div>
                      <div class="bar-value">11吨</div>
                    </div>
                    <div class="bar-item">
                      <div class="bar-label">3月</div>
                      <div class="bar-container">
                        <div class="bar-fill" style="height: 70%;" data-value="10吨"></div>
                      </div>
                      <div class="bar-value">10吨</div>
                    </div>
                    <div class="bar-item">
                      <div class="bar-label">4月</div>
                      <div class="bar-container">
                        <div class="bar-fill" style="height: 60%;" data-value="9吨"></div>
                      </div>
                      <div class="bar-value">9吨</div>
                    </div>
                    <div class="bar-item">
                      <div class="bar-label">5月</div>
                      <div class="bar-container">
                        <div class="bar-fill" style="height: 50%;" data-value="8吨"></div>
                      </div>
                      <div class="bar-value">8吨</div>
                    </div>
                    <div class="bar-item">
                      <div class="bar-label">6月</div>
                      <div class="bar-container">
                        <div class="bar-fill" style="height: 40%;" data-value="7吨"></div>
                      </div>
                      <div class="bar-value">7吨</div>
                    </div>
                  </div>
                </div>
              </div>
            </div>
          </div>
        </div>

        <!-- 碳排放分布 -->
        <div class="tech-card">
          <div class="card-header">
            <h3>碳排放分布</h3>
            <div class="card-actions">
              <el-button type="text" :icon="Refresh" @click="refreshDistribution">刷新</el-button>
            </div>
          </div>
          <div class="card-body">
            <div class="emission-distribution">
              <!-- 模拟碳排放分布图表 -->
              <div class="distribution-chart">
                <div class="chart-header">
                  <div class="chart-title">碳排放分布图</div>
                  <div class="chart-subtitle">按排放类型分布</div>
                </div>
                <div class="chart-content">
                  <div class="distribution-pie">
                    <!-- 模拟饼图 -->
                    <div class="pie-container">
                      <div class="pie-slices">
                        <div class="pie-slice energy" style="--size: 40%;"></div>
                        <div class="pie-slice feed" style="--size: 25%;"></div>
                        <div class="pie-slice farming" style="--size: 15%;"></div>
                        <div class="pie-slice tailwater" style="--size: 10%;"></div>
                        <div class="pie-slice transport" style="--size: 10%;"></div>
                      </div>
                      <div class="pie-center">
                        <div class="center-value">125吨</div>
                        <div class="center-label">总排放</div>
                      </div>
                    </div>
                    <div class="pie-legend">
                      <div class="legend-item">
                        <span class="legend-color energy"></span>
                        <span class="legend-text">能源消耗 (40%)</span>
                      </div>
                      <div class="legend-item">
                        <span class="legend-color feed"></span>
                        <span class="legend-text">饲料生产 (25%)</span>
                      </div>
                      <div class="legend-item">
                        <span class="legend-color farming"></span>
                        <span class="legend-text">养殖过程 (15%)</span>
                      </div>
                      <div class="legend-item">
                        <span class="legend-color tailwater"></span>
                        <span class="legend-text">尾水处理 (10%)</span>
                      </div>
                      <div class="legend-item">
                        <span class="legend-color transport"></span>
                        <span class="legend-text">运输物流 (10%)</span>
                      </div>
                    </div>
                  </div>
                </div>
              </div>
            </div>
          </div>
        </div>

        <!-- 碳交易 -->
        <div class="tech-card">
          <div class="card-header">
            <h3>碳交易</h3>
            <div class="card-actions">
              <el-button type="text" :icon="Setting" @click="editCarbonTrade">设置</el-button>
            </div>
          </div>
          <div class="card-body">
            <div class="carbon-trade">
              <div class="trade-item">
                <div class="trade-header">
                  <div class="trade-name">碳配额</div>
                  <div class="trade-value">150吨CO₂</div>
                </div>
                <div class="trade-desc">年度碳排放配额</div>
              </div>
              <div class="trade-item">
                <div class="trade-header">
                  <div class="trade-name">实际排放</div>
                  <div class="trade-value">125吨CO₂</div>
                </div>
                <div class="trade-desc">年度实际排放量</div>
              </div>
              <div class="trade-item positive">
                <div class="trade-header">
                  <div class="trade-name">可交易额度</div>
                  <div class="trade-value">+25吨CO₂</div>
                </div>
                <div class="trade-desc">可用于碳交易的额度</div>
              </div>
              <div class="trade-item positive">
                <div class="trade-header">
                  <div class="trade-name">预计收益</div>
                  <div class="trade-value">¥8.5万</div>
                </div>
                <div class="trade-desc">按当前碳价估算</div>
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
              <div class="action-item" @click="quickAction('generateReport')">
                <div class="action-icon">📋</div>
                <div class="action-text">生成报告</div>
              </div>
              <div class="action-item" @click="quickAction('exportData')">
                <div class="action-icon">💾</div>
                <div class="action-text">导出数据</div>
              </div>
              <div class="action-item" @click="quickAction('calculateFootprint')">
                <div class="action-icon">🧮</div>
                <div class="action-text">计算足迹</div>
              </div>
              <div class="action-item" @click="quickAction('carbonTrade')">
                <div class="action-icon">💰</div>
                <div class="action-text">碳交易</div>
              </div>
              <div class="action-item" @click="quickAction('reductionPlan')">
                <div class="action-icon">📈</div>
                <div class="action-text">减排计划</div>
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

    <!-- 碳足迹记录模态框 -->
    <el-dialog v-model="dialogVisible" :title="dialogTitle" width="600px">
      <div class="footprint-form">
        <el-form :model="formData" label-width="120px">
          <el-form-item label="排放区域">
            <el-select v-model="formData.emissionArea" placeholder="请选择排放区域">
              <el-option label="养殖区A" value="养殖区A" />
              <el-option label="养殖区B" value="养殖区B" />
              <el-option label="养殖区C" value="养殖区C" />
              <el-option label="处理区" value="处理区" />
            </el-select>
          </el-form-item>
          <el-form-item label="排放类型">
            <el-select v-model="formData.emissionType" placeholder="请选择排放类型">
              <el-option label="能源消耗" value="能源消耗" />
              <el-option label="饲料生产" value="饲料生产" />
              <el-option label="养殖过程" value="养殖过程" />
              <el-option label="尾水处理" value="尾水处理" />
              <el-option label="运输物流" value="运输物流" />
            </el-select>
          </el-form-item>
          <el-form-item label="排放量">
            <el-input-number v-model="formData.emissionAmount" :min="0" :step="0.1" placeholder="请输入排放量" />
          </el-form-item>
          <el-form-item label="排放强度">
            <el-input-number v-model="formData.emissionIntensity" :min="0" :step="0.01" placeholder="请输入排放强度" />
          </el-form-item>
          <el-form-item label="减排措施">
            <el-select v-model="formData.reductionMeasures" multiple placeholder="请选择减排措施">
              <el-option label="使用清洁能源" value="使用清洁能源" />
              <el-option label="优化饲料配方" value="优化饲料配方" />
              <el-option label="改进养殖技术" value="改进养殖技术" />
              <el-option label="提高尾水处理效率" value="提高尾水处理效率" />
              <el-option label="优化运输路线" value="优化运输路线" />
            </el-select>
          </el-form-item>
          <el-form-item label="状态">
            <el-select v-model="formData.status" placeholder="请选择状态">
              <el-option label="正常" value="正常" />
              <el-option label="超标" value="超标" />
              <el-option label="优化中" value="优化中" />
            </el-select>
          </el-form-item>
          <el-form-item label="记录日期">
            <el-date-picker v-model="formData.recordDate" type="datetime" placeholder="请选择记录日期" />
          </el-form-item>
          <el-form-item label="备注">
            <el-input v-model="formData.remark" type="textarea" placeholder="请输入备注" :rows="3" />
          </el-form-item>
        </el-form>
      </div>
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="dialogVisible = false">取消</el-button>
          <el-button type="primary" @click="saveFootprint">保存</el-button>
        </span>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted, onUnmounted } from 'vue'
import { Plus, Refresh, Download, Help, Search, Setting, Filter } from '@element-plus/icons-vue'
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
const dialogTitle = ref('添加碳足迹记录')

// 碳足迹记录数据
const footprintData = reactive([
  {
    id: 1,
    emissionArea: '养殖区A',
    emissionType: '能源消耗',
    emissionAmount: 45,
    emissionIntensity: 0.85,
    reductionMeasures: ['使用清洁能源', '优化设备效率'],
    status: '正常',
    recordDate: new Date('2024-01-20 14:30:00')
  },
  {
    id: 2,
    emissionArea: '养殖区B',
    emissionType: '饲料生产',
    emissionAmount: 35,
    emissionIntensity: 0.75,
    reductionMeasures: ['优化饲料配方', '减少饲料浪费'],
    status: '正常',
    recordDate: new Date('2024-01-20 13:45:00')
  },
  {
    id: 3,
    emissionArea: '养殖区C',
    emissionType: '养殖过程',
    emissionAmount: 25,
    emissionIntensity: 0.65,
    reductionMeasures: ['改进养殖技术', '提高存活率'],
    status: '正常',
    recordDate: new Date('2024-01-20 12:30:00')
  },
  {
    id: 4,
    emissionArea: '处理区',
    emissionType: '尾水处理',
    emissionAmount: 15,
    emissionIntensity: 0.55,
    reductionMeasures: ['提高尾水处理效率', '回收利用资源'],
    status: '正常',
    recordDate: new Date('2024-01-20 11:15:00')
  },
  {
    id: 5,
    emissionArea: '运输区',
    emissionType: '运输物流',
    emissionAmount: 5,
    emissionIntensity: 0.45,
    reductionMeasures: ['优化运输路线', '使用新能源车辆'],
    status: '正常',
    recordDate: new Date('2024-01-20 10:00:00')
  }
])

// 减排措施数据
const reductionMeasures = reactive([
  {
    id: 1,
    title: '使用清洁能源',
    description: '改用太阳能、风能等清洁能源',
    emissionReduction: 15,
    status: '实施中',
    icon: '💡'
  },
  {
    id: 2,
    title: '优化饲料配方',
    description: '使用低排放饲料配方',
    emissionReduction: 10,
    status: '已实施',
    icon: '🥗'
  },
  {
    id: 3,
    title: '改进养殖技术',
    description: '采用循环水养殖系统',
    emissionReduction: 8,
    status: '规划中',
    icon: '🔬'
  },
  {
    id: 4,
    title: '提高尾水处理效率',
    description: '升级尾水处理设备',
    emissionReduction: 5,
    status: '已实施',
    icon: '💧'
  }
])

// 表单数据
const formData = reactive({
  emissionArea: '',
  emissionType: '',
  emissionAmount: 0,
  emissionIntensity: 0,
  reductionMeasures: [],
  status: '',
  recordDate: new Date(),
  remark: ''
})

// 计算属性
const filteredFootprints = computed(() => {
  let result = footprintData
  if (searchQuery.value) {
    const query = searchQuery.value.toLowerCase()
    result = result.filter(item =>
      item.emissionArea.toLowerCase().includes(query) ||
      item.emissionType.toLowerCase().includes(query)
    )
  }
  if (areaFilter.value !== 'all') {
    result = result.filter(item => item.emissionArea === areaFilter.value)
  }
  if (typeFilter.value !== 'all') {
    result = result.filter(item => item.emissionType === typeFilter.value)
  }
  return result
})

// 方法
const getStatusTagType = (status) => {
  switch (status) {
    case '正常': return 'success'
    case '超标': return 'danger'
    case '优化中': return 'warning'
    case '已实施': return 'success'
    case '实施中': return 'primary'
    case '规划中': return 'info'
    default: return 'info'
  }
}

const formatDate = (date) => {
  if (!date) return ''
  return new Date(date).toLocaleString('zh-CN')
}

const refreshData = () => {
  ElMessage.success('碳足迹数据已刷新')
}

const exportFootprint = () => {
  ElMessage.success('碳足迹记录导出成功')
}

const showHelp = () => {
  ElMessage.info('碳足迹帮助中心功能开发中...')
}

const addFootprint = () => {
  dialogTitle.value = '添加碳足迹记录'
  Object.assign(formData, {
    emissionArea: '',
    emissionType: '',
    emissionAmount: 0,
    emissionIntensity: 0,
    reductionMeasures: [],
    status: '',
    recordDate: new Date(),
    remark: ''
  })
  dialogVisible.value = true
}

const editFootprint = (item) => {
  dialogTitle.value = '编辑碳足迹记录'
  Object.assign(formData, {
    emissionArea: item.emissionArea,
    emissionType: item.emissionType,
    emissionAmount: item.emissionAmount,
    emissionIntensity: item.emissionIntensity,
    reductionMeasures: item.reductionMeasures,
    status: item.status,
    recordDate: item.recordDate,
    remark: ''
  })
  dialogVisible.value = true
}

const saveFootprint = () => {
  ElMessage.success('碳足迹记录保存成功')
  dialogVisible.value = false
}

const deleteFootprint = (item) => {
  ElMessageBox.confirm(`确定要删除${item.emissionArea}的碳足迹记录吗？`, '删除确认', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'danger'
  }).then(() => {
    ElMessage.success('碳足迹记录删除成功')
  }).catch(() => {
    ElMessage.info('已取消删除操作')
  })
}

const viewFootprint = (item) => {
  ElMessage.info(`查看${item.emissionArea}的碳足迹记录详情`)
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

const addMeasure = () => {
  ElMessage.info('添加减排措施功能开发中...')
}

const refreshDistribution = () => {
  ElMessage.success('碳排放分布数据已刷新')
}

const editCarbonTrade = () => {
  ElMessage.info('编辑碳交易设置功能开发中...')
}

const quickAction = (action) => {
  const actionMap = {
    'generateReport': '生成报告',
    'exportData': '导出数据',
    'calculateFootprint': '计算碳足迹',
    'carbonTrade': '碳交易',
    'reductionPlan': '减排计划',
    'helpCenter': '帮助中心'
  }
  ElMessage.info(`执行快捷操作: ${actionMap[action]}`)
}

// 生命周期
onMounted(() => {
  console.log('碳足迹组件已挂载')
})

onUnmounted(() => {
  console.log('碳足迹组件已卸载')
})
</script>

<style scoped>
@import '@/styles/page-styles.scss';

/* 碳足迹统计卡片特殊样式 */
.carbon-stat {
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

/* 区域信息样式 */
.area-info {
  line-height: 1.4;
}

.area-name {
  color: #e0f7ff;
  font-weight: 500;
}

.area-type {
  color: rgba(160, 208, 255, 0.6);
  font-size: 11px;
}

/* 排放量和强度样式 */
.emission-value {
  color: #a0d0ff;
  font-weight: 500;
}

.intensity-value {
  color: #a0d0ff;
  font-weight: 500;
}

/* 措施列表样式 */
.measures-list {
  display: flex;
  flex-wrap: wrap;
  gap: 4px;
}

/* 记录日期样式 */
.record-date {
  color: rgba(160, 208, 255, 0.8);
  font-size: 12px;
}

/* 分页样式 */
.pagination {
  margin-top: 20px;
  display: flex;
  justify-content: flex-end;
}

/* 措施网格样式 */
.measures-grid {
  display: flex;
  flex-direction: column;
  gap: 15px;
}

.measure-item {
  background: rgba(0, 30, 60, 0.4);
  border: 1px solid rgba(0, 150, 255, 0.2);
  border-radius: 8px;
  padding: 15px;
  display: flex;
  gap: 15px;
  align-items: flex-start;
}

.measure-icon {
  font-size: 32px;
  width: 50px;
  height: 50px;
  display: flex;
  align-items: center;
  justify-content: center;
  background: rgba(0, 100, 200, 0.2);
  border-radius: 8px;
  flex-shrink: 0;
}

.measure-content {
  flex: 1;
}

.measure-title {
  color: #e0f7ff;
  font-size: 14px;
  font-weight: 600;
  margin-bottom: 4px;
}

.measure-desc {
  color: rgba(160, 208, 255, 0.8);
  font-size: 13px;
  line-height: 1.4;
  margin-bottom: 8px;
}

.measure-effect {
  display: flex;
  align-items: center;
  gap: 10px;
}

.effect-label {
  color: rgba(160, 208, 255, 0.8);
  font-size: 12px;
}

.effect-value {
  color: #00ffff;
  font-size: 12px;
  font-weight: 600;
}

.measure-status {
  flex-shrink: 0;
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

.chart-bars {
  display: flex;
  gap: 10px;
  height: 200px;
  align-items: flex-end;
}

.bar-item {
  flex: 1;
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 10px;
}

.bar-label {
  color: rgba(160, 208, 255, 0.8);
  font-size: 12px;
}

.bar-container {
  width: 100%;
  height: 150px;
  background: rgba(0, 40, 80, 0.4);
  border-radius: 8px 8px 0 0;
  overflow: hidden;
  display: flex;
  align-items: flex-end;
}

.bar-fill {
  width: 100%;
  background: linear-gradient(to top, #ff4d4f, #ff7875);
  transition: height 0.5s ease;
}

.bar-value {
  color: rgba(160, 208, 255, 0.8);
  font-size: 12px;
  font-weight: 600;
}

/* 分布图表样式 */
.distribution-chart {
  background: rgba(0, 30, 60, 0.4);
  border-radius: 8px;
  padding: 20px;
}

.pie-container {
  position: relative;
  width: 200px;
  height: 200px;
  margin: 0 auto 20px;
}

.pie-slices {
  position: relative;
  width: 100%;
  height: 100%;
  border-radius: 50%;
  overflow: hidden;
  background: conic-gradient(
    #1890ff 0% 40%,
    #52c41a 40% 65%,
    #faad14 65% 80%,
    #fa8c16 80% 90%,
    #ff4d4f 90% 100%
  );
}

.pie-center {
  position: absolute;
  top: 50%;
  left: 50%;
  transform: translate(-50%, -50%);
  width: 100px;
  height: 100px;
  background: rgba(0, 20, 40, 0.8);
  border-radius: 50%;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  border: 2px solid rgba(0, 150, 255, 0.3);
}

.center-value {
  color: #00ffff;
  font-size: 16px;
  font-weight: 700;
  margin-bottom: 4px;
}

.center-label {
  color: rgba(160, 208, 255, 0.8);
  font-size: 12px;
}

.pie-legend {
  display: flex;
  flex-direction: column;
  gap: 10px;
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
  background: currentColor;
}

.legend-color.energy {
  color: #1890ff;
}

.legend-color.feed {
  color: #52c41a;
}

.legend-color.farming {
  color: #faad14;
}

.legend-color.tailwater {
  color: #fa8c16;
}

.legend-color.transport {
  color: #ff4d4f;
}

.legend-text {
  color: rgba(160, 208, 255, 0.8);
  font-size: 12px;
}

/* 碳交易样式 */
.carbon-trade {
  display: flex;
  flex-direction: column;
  gap: 10px;
}

.trade-item {
  background: rgba(0, 30, 60, 0.4);
  border: 1px solid rgba(0, 150, 255, 0.2);
  border-radius: 8px;
  padding: 15px;
}

.trade-item.positive {
  background: rgba(82, 196, 26, 0.1);
  border-color: rgba(82, 196, 26, 0.3);
}

.trade-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 4px;
}

.trade-name {
  color: #e0f7ff;
  font-size: 14px;
  font-weight: 600;
}

.trade-value {
  color: #00ffff;
  font-size: 14px;
  font-weight: 700;
}

.trade-desc {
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
.footprint-form {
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
