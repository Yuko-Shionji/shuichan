<template>
  <div class="page-container">
    <!-- 页面标题 -->
    <div class="page-header">
      <div class="header-content">
        <h1 class="page-title">产品分级结果</h1>
        <p class="page-subtitle">基于AI视觉识别技术，自动进行产品分级，确保品质标准统一、分级精准</p>
      </div>
      <div class="header-actions">
        <el-button type="primary" :icon="Plus" @click="batchGrade">批量分级</el-button>
        <el-button type="success" :icon="Download" @click="exportReport">导出报告</el-button>
        <el-button type="warning" :icon="Printer" @click="batchPrint">批量打印</el-button>
        <el-button type="info" :icon="Refresh" @click="refreshData">刷新</el-button>
      </div>
    </div>

    <!-- 分级统计概览 -->
    <div class="stats-grid">
      <div class="stat-item grade-stat">
        <div class="stat-icon">⭐</div>
        <div class="stat-value">1,285</div>
        <div class="stat-label">特级产品</div>
        <div class="stat-trend positive">+8.5%</div>
      </div>
      <div class="stat-item grade-stat">
        <div class="stat-icon">📈</div>
        <div class="stat-value">92.3%</div>
        <div class="stat-label">分级准确率</div>
        <div class="stat-trend positive">+1.2%</div>
      </div>
      <div class="stat-item grade-stat">
        <div class="stat-icon">🔖</div>
        <div class="stat-value">88%</div>
        <div class="stat-label">标签生成率</div>
        <div class="stat-trend positive">+3.5%</div>
      </div>
      <div class="stat-item grade-stat">
        <div class="stat-icon">✅</div>
        <div class="stat-value">100%</div>
        <div class="stat-label">认证通过率</div>
        <div class="stat-trend positive">+0.5%</div>
      </div>
    </div>

    <!-- 主要内容区域 -->
    <div class="content-grid grade-grid">
      <!-- 左侧：分级结果表格 -->
      <div class="left-column">
        <div class="tech-card">
          <div class="card-header">
            <h3>产品分级结果</h3>
            <div class="card-actions">
              <el-input v-model="searchQuery" placeholder="搜索产品批次..." size="small" style="width: 160px;" clearable>
                <template #prefix>
                  <el-icon><Search /></el-icon>
                </template>
              </el-input>
              <el-select v-model="gradeFilter" size="small" style="width: 120px;">
                <el-option label="全部分级" value="all" />
                <el-option label="特级" value="premium" />
                <el-option label="一级" value="grade1" />
                <el-option label="二级" value="grade2" />
                <el-option label="三级" value="grade3" />
              </el-select>
              <el-select v-model="certFilter" size="small" style="width: 120px;">
                <el-option label="全部认证" value="all" />
                <el-option label="已认证" value="certified" />
                <el-option label="未认证" value="uncertified" />
              </el-select>
            </div>
          </div>
          <div class="card-body">
            <div class="grade-table">
              <el-table :data="filteredGrades" class="data-table" style="width: 100%" stripe v-loading="loading">
                <el-table-column type="selection" width="55" />
                <el-table-column prop="batch" label="产品批次" width="140">
                  <template #default="scope">
                    <div class="batch-display">
                      <div class="batch-code">{{ scope.row.batch }}</div>
                      <div class="batch-date">{{ scope.row.date }}</div>
                    </div>
                  </template>
                </el-table-column>
                <el-table-column prop="grade" label="等级" width="100">
                  <template #default="scope">
                    <div class="grade-display" :class="getGradeClass(scope.row.grade)">
                      <div class="grade-icon">{{ getGradeIcon(scope.row.grade) }}</div>
                      <div class="grade-text">{{ scope.row.grade }}</div>
                    </div>
                  </template>
                </el-table-column>
                <el-table-column prop="weight" label="平均重量" width="120">
                  <template #default="scope">
                    <div class="weight-display">
                      <div class="weight-value">{{ scope.row.weight }}g</div>
                      <div class="weight-trend" :class="scope.row.weightTrend">
                        {{ scope.row.weightChange }}
                      </div>
                    </div>
                  </template>
                </el-table-column>
                <el-table-column prop="fat" label="脂肪含量" width="120">
                  <template #default="scope">
                    <div class="fat-display">
                      <div class="fat-value">{{ scope.row.fat }}%</div>
                      <div class="fat-range">标准: {{ scope.row.fatMin }}-{{ scope.row.fatMax }}%</div>
                    </div>
                  </template>
                </el-table-column>
                <el-table-column prop="certified" label="认证状态" width="120">
                  <template #default="scope">
                    <div class="cert-display" :class="scope.row.certified">
                      <el-icon v-if="scope.row.certified === 'certified'"><SuccessFilled /></el-icon>
                      <el-icon v-else><WarningFilled /></el-icon>
                      <span>{{ scope.row.certText }}</span>
                    </div>
                  </template>
                </el-table-column>
                <el-table-column prop="quantity" label="数量" width="100">
                  <template #default="scope">
                    <div class="quantity-display">{{ scope.row.quantity }}件</div>
                  </template>
                </el-table-column>
                <el-table-column prop="status" label="标签状态" width="120">
                  <template #default="scope">
                    <el-tag :type="getStatusTag(scope.row.status)" size="small">
                      {{ scope.row.status }}
                    </el-tag>
                  </template>
                </el-table-column>
                <el-table-column label="操作" width="150" fixed="right">
                  <template #default="scope">
                    <el-button size="small" @click="viewDetail(scope.row)">详情</el-button>
                    <el-button size="small" type="primary" @click="generateLabel(scope.row)">
                      生成标签
                    </el-button>
                    <el-button size="small" type="warning" @click="reGrade(scope.row)" v-if="scope.row.reGrade">
                      重新分级
                    </el-button>
                  </template>
                </el-table-column>
              </el-table>

              <div class="table-footer">
                <div class="table-summary">
                  共 {{ filteredGrades.length }} 个批次，平均等级:
                  <span class="summary-value" :class="getGradeClass(avgGrade)">
                    {{ avgGrade }}
                  </span>
                </div>
                <el-pagination
                    v-model:current-page="currentPage"
                    v-model:page-size="pageSize"
                    :page-sizes="[10, 20, 50, 100]"
                    :total="filteredGrades.length"
                    layout="total, sizes, prev, pager, next, jumper"
                />
              </div>
            </div>
          </div>
        </div>
      </div>

      <!-- 右侧：统计分析 -->
      <div class="right-column">
        <!-- 等级分布图表 -->
        <div class="tech-card">
          <div class="card-header">
            <h3>产品等级分布</h3>
            <div class="card-actions">
              <el-select v-model="chartType" size="small" style="width: 120px;">
                <el-option label="饼图" value="pie" />
                <el-option label="柱状图" value="bar" />
                <el-option label="雷达图" value="radar" />
              </el-select>
            </div>
          </div>
          <div class="card-body">
            <div class="grade-distribution">
              <div class="chart-header">
                <div class="chart-title">分级统计分析</div>
                <div class="chart-time">更新于: {{ currentTime }}</div>
              </div>

              <div class="distribution-chart">
                <div class="chart-container">
                  <div class="grade-pie">
                    <div class="pie-slice premium" :style="{ transform: 'rotate(' + gradeAngles.premium.start + 'deg)' }">
                      <div class="slice-label">特级</div>
                      <div class="slice-value">{{ gradeStats.premium }}%</div>
                    </div>
                    <div class="pie-slice grade1" :style="{ transform: 'rotate(' + gradeAngles.grade1.start + 'deg)' }">
                      <div class="slice-label">一级</div>
                      <div class="slice-value">{{ gradeStats.grade1 }}%</div>
                    </div>
                    <div class="pie-slice grade2" :style="{ transform: 'rotate(' + gradeAngles.grade2.start + 'deg)' }">
                      <div class="slice-label">二级</div>
                      <div class="slice-value">{{ gradeStats.grade2 }}%</div>
                    </div>
                    <div class="pie-slice grade3" :style="{ transform: 'rotate(' + gradeAngles.grade3.start + 'deg)' }">
                      <div class="slice-label">三级</div>
                      <div class="slice-value">{{ gradeStats.grade3 }}%</div>
                    </div>
                    <div class="pie-center">
                      <div class="center-value">{{ totalCount }}</div>
                      <div class="center-label">总批次</div>
                    </div>
                  </div>
                </div>

                <div class="distribution-details">
                  <div v-for="(item, key) in gradeStats" :key="key" class="detail-item">
                    <div class="detail-header">
                      <div class="detail-label">{{ getGradeLabel(key) }}</div>
                      <div class="detail-value">{{ item }}%</div>
                    </div>
                    <div class="detail-progress">
                      <div class="progress-bar" :style="{ width: item + '%' }" :class="key"></div>
                    </div>
                    <div class="detail-count">共 {{ getGradeCount(key) }} 批次</div>
                  </div>
                </div>
              </div>
            </div>
          </div>
        </div>

        <!-- 质量指标监控 -->
        <div class="tech-card">
          <div class="card-header">
            <h3>质量指标监控</h3>
            <div class="card-actions">
              <el-button type="text" :icon="TrendCharts" @click="viewMetrics">详情</el-button>
            </div>
          </div>
          <div class="card-body">
            <div class="metrics-monitor">
              <div class="metrics-header">
                <div class="metrics-title">关键质量指标</div>
                <div class="metrics-status">
                  <el-tag type="success" size="small">正常</el-tag>
                </div>
              </div>

              <div class="metrics-grid">
                <div class="metric-item">
                  <div class="metric-header">
                    <div class="metric-name">重量标准</div>
                    <div class="metric-target">目标: 300-400g</div>
                  </div>
                  <div class="metric-gauge">
                    <div class="gauge-bar" :style="{ width: weightCompliance + '%' }">
                      <div class="gauge-value">{{ weightCompliance }}%</div>
                    </div>
                  </div>
                  <div class="metric-footer">
                    <span class="metric-avg">平均: 352g</span>
                    <span class="metric-range">范围: 280-420g</span>
                  </div>
                </div>

                <div class="metric-item">
                  <div class="metric-header">
                    <div class="metric-name">脂肪含量</div>
                    <div class="metric-target">目标: 8-12%</div>
                  </div>
                  <div class="metric-gauge">
                    <div class="gauge-bar" :style="{ width: fatCompliance + '%' }">
                      <div class="gauge-value">{{ fatCompliance }}%</div>
                    </div>
                  </div>
                  <div class="metric-footer">
                    <span class="metric-avg">平均: 10.2%</span>
                    <span class="metric-range">范围: 7.5-13.8%</span>
                  </div>
                </div>

                <div class="metric-item">
                  <div class="metric-header">
                    <div class="metric-name">新鲜度</div>
                    <div class="metric-target">目标: ≥95%</div>
                  </div>
                  <div class="metric-gauge">
                    <div class="gauge-bar" :style="{ width: freshness + '%' }">
                      <div class="gauge-value">{{ freshness }}%</div>
                    </div>
                  </div>
                  <div class="metric-footer">
                    <span class="metric-avg">平均: 96.8%</span>
                    <span class="metric-range">范围: 92-99%</span>
                  </div>
                </div>
              </div>
            </div>
          </div>
        </div>

        <!-- AI分级建议 -->
        <div class="tech-card">
          <div class="card-header">
            <h3>AI分级建议</h3>
            <div class="card-actions">
              <el-button type="text" :icon="MagicStick" @click="refreshAI">刷新</el-button>
            </div>
          </div>
          <div class="card-body">
            <div class="ai-suggestions">
              <div class="suggestion-item">
                <div class="suggestion-icon">🤖</div>
                <div class="suggestion-content">
                  <div class="suggestion-title">分级优化建议</div>
                  <div class="suggestion-desc">检测到12个批次可升级为特级，预计增加效益15%</div>
                </div>
              </div>
              <div class="suggestion-item">
                <div class="suggestion-icon">📊</div>
                <div class="suggestion-content">
                  <div class="suggestion-title">质量提升建议</div>
                  <div class="suggestion-desc">调整饲料配方可提高脂肪达标率至95%</div>
                </div>
              </div>
              <div class="suggestion-item">
                <div class="suggestion-icon">🔍</div>
                <div class="suggestion-content">
                  <div class="suggestion-title">异常检测</div>
                  <div class="suggestion-desc">批次T2024112503存在分级偏差，建议复核</div>
                </div>
              </div>
            </div>

            <div class="suggestion-actions">
              <el-button type="primary" size="small" @click="applySuggestion('upgrade')">应用升级建议</el-button>
              <el-button size="small" @click="applySuggestion('recheck')">重新复核</el-button>
            </div>
          </div>
        </div>
      </div>
    </div>

    <!-- 控制面板 -->
    <div class="control-panel">
      <div class="panel-title">分级设置</div>
      <div class="panel-controls">
        <div class="control-group">
          <div class="control-label">自动分级阈值</div>
          <el-slider v-model="autoGradeThreshold" :min="0" :max="100" :step="5" show-input />
        </div>
        <div class="control-group">
          <div class="control-label">标签模板</div>
          <el-select v-model="labelTemplate" size="small" style="width: 140px;">
            <el-option label="标准版" value="standard" />
            <el-option label="豪华版" value="premium" />
            <el-option label="简约版" value="simple" />
            <el-option label="定制版" value="custom" />
          </el-select>
        </div>
        <div class="control-group">
          <div class="control-label">AI辅助分级</div>
          <el-switch v-model="aiAssistEnabled" active-text="启用" inactive-text="禁用" />
        </div>
        <div class="control-group">
          <div class="control-label">自动认证</div>
          <el-switch v-model="autoCertEnabled" active-text="启用" inactive-text="禁用" />
        </div>
        <div class="control-group">
          <div class="control-label">质量报警</div>
          <el-input-number v-model="qualityAlertThreshold" :min="0" :max="100" :step="5" size="small" />
          <span style="color: #a0d0ff; margin-left: 8px;">%</span>
        </div>
        <el-button type="primary" :icon="Setting" @click="saveSettings">保存设置</el-button>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted, onUnmounted } from 'vue'
import {
  Plus, Download, Printer, Refresh, Search,
  SuccessFilled, WarningFilled, TrendCharts, MagicStick, Setting
} from '@element-plus/icons-vue'
import { ElMessage, ElMessageBox } from 'element-plus'

// 数据
const searchQuery = ref('')
const gradeFilter = ref('all')
const certFilter = ref('all')
const chartType = ref('pie')
const currentPage = ref(1)
const pageSize = ref(20)
const loading = ref(false)

// 设置
const autoGradeThreshold = ref(85)
const labelTemplate = ref('standard')
const aiAssistEnabled = ref(true)
const autoCertEnabled = ref(true)
const qualityAlertThreshold = ref(90)
const currentTime = ref('')

// 分级数据
const grades = reactive([
  {
    id: 1,
    batch: 'T2024112501',
    date: '2025-11-25',
    grade: '特级',
    weight: 385,
    weightTrend: 'positive',
    weightChange: '+5%',
    fat: 10.2,
    fatMin: 9,
    fatMax: 12,
    certified: 'certified',
    certText: '已认证',
    quantity: 1250,
    status: '已生成',
    reGrade: false
  },
  {
    id: 2,
    batch: 'T2024112502',
    date: '2025-11-25',
    grade: '一级',
    weight: 352,
    weightTrend: 'stable',
    weightChange: '0%',
    fat: 8.5,
    fatMin: 8,
    fatMax: 11,
    certified: 'certified',
    certText: '已认证',
    quantity: 1850,
    status: '已生成',
    reGrade: false
  },
  {
    id: 3,
    batch: 'T2024112503',
    date: '2025-11-25',
    grade: '二级',
    weight: 298,
    weightTrend: 'negative',
    weightChange: '-3%',
    fat: 7.8,
    fatMin: 7,
    fatMax: 10,
    certified: 'uncertified',
    certText: '未认证',
    quantity: 950,
    status: '待生成',
    reGrade: true
  },
  {
    id: 4,
    batch: 'T2024112401',
    date: '2025-11-24',
    grade: '特级',
    weight: 398,
    weightTrend: 'positive',
    weightChange: '+8%',
    fat: 11.5,
    fatMin: 9,
    fatMax: 12,
    certified: 'certified',
    certText: '已认证',
    quantity: 1500,
    status: '已生成',
    reGrade: false
  },
  {
    id: 5,
    batch: 'T2024112402',
    date: '2025-11-24',
    grade: '一级',
    weight: 368,
    weightTrend: 'positive',
    weightChange: '+2%',
    fat: 9.2,
    fatMin: 8,
    fatMax: 11,
    certified: 'certified',
    certText: '已认证',
    quantity: 2100,
    status: '已生成',
    reGrade: false
  },
  {
    id: 6,
    batch: 'T2024112301',
    date: '2025-11-23',
    grade: '三级',
    weight: 285,
    weightTrend: 'negative',
    weightChange: '-5%',
    fat: 6.5,
    fatMin: 6,
    fatMax: 9,
    certified: 'uncertified',
    certText: '未认证',
    quantity: 750,
    status: '待生成',
    reGrade: true
  },
  {
    id: 7,
    batch: 'T2024112302',
    date: '2025-11-23',
    grade: '特级',
    weight: 405,
    weightTrend: 'positive',
    weightChange: '+10%',
    fat: 10.8,
    fatMin: 9,
    fatMax: 12,
    certified: 'certified',
    certText: '已认证',
    quantity: 1350,
    status: '已生成',
    reGrade: false
  },
  {
    id: 8,
    batch: 'T2024112201',
    date: '2025-11-22',
    grade: '一级',
    weight: 345,
    weightTrend: 'stable',
    weightChange: '0%',
    fat: 8.9,
    fatMin: 8,
    fatMax: 11,
    certified: 'certified',
    certText: '已认证',
    quantity: 1950,
    status: '已生成',
    reGrade: false
  }
])

// 等级统计
const gradeStats = reactive({
  premium: 38,
  grade1: 32,
  grade2: 20,
  grade3: 10
})

// 计算属性
const filteredGrades = computed(() => {
  let result = grades

  // 搜索过滤
  if (searchQuery.value) {
    const query = searchQuery.value.toLowerCase()
    result = result.filter(item =>
        item.batch.toLowerCase().includes(query)
    )
  }

  // 等级过滤
  if (gradeFilter.value !== 'all') {
    const gradeMap = {
      'premium': '特级',
      'grade1': '一级',
      'grade2': '二级',
      'grade3': '三级'
    }
    result = result.filter(item => item.grade === gradeMap[gradeFilter.value])
  }

  // 认证过滤
  if (certFilter.value !== 'all') {
    result = result.filter(item => item.certified === certFilter.value)
  }

  return result
})

const totalCount = computed(() => grades.length)

const gradeAngles = computed(() => {
  const total = 100
  let startAngle = 0

  const angles = {}
  Object.keys(gradeStats).forEach(key => {
    const percentage = gradeStats[key]
    const angle = (percentage / total) * 360
    angles[key] = {
      start: startAngle,
      end: startAngle + angle
    }
    startAngle += angle
  })

  return angles
})

const getGradeCount = (gradeKey) => {
  const gradeMap = {
    'premium': '特级',
    'grade1': '一级',
    'grade2': '二级',
    'grade3': '三级'
  }
  return grades.filter(g => g.grade === gradeMap[gradeKey]).length
}

const avgGrade = computed(() => {
  const gradeValues = {
    '特级': 4,
    '一级': 3,
    '二级': 2,
    '三级': 1
  }

  const total = grades.reduce((sum, grade) => sum + gradeValues[grade.grade], 0)
  const avg = total / grades.length

  if (avg >= 3.5) return '特级'
  if (avg >= 2.5) return '一级'
  if (avg >= 1.5) return '二级'
  return '三级'
})

const weightCompliance = computed(() => 92)
const fatCompliance = computed(() => 88)
const freshness = computed(() => 96)

// 方法
const getGradeClass = (grade) => {
  const classMap = {
    '特级': 'premium',
    '一级': 'grade1',
    '二级': 'grade2',
    '三级': 'grade3'
  }
  return classMap[grade] || 'normal'
}

const getGradeIcon = (grade) => {
  const iconMap = {
    '特级': '⭐',
    '一级': '🌟',
    '二级': '✨',
    '三级': '💫'
  }
  return iconMap[grade] || '📊'
}

const getGradeLabel = (gradeKey) => {
  const labelMap = {
    'premium': '特级',
    'grade1': '一级',
    'grade2': '二级',
    'grade3': '三级'
  }
  return labelMap[gradeKey] || '未知'
}

const getStatusTag = (status) => {
  const tagMap = {
    '已生成': 'success',
    '生成中': 'warning',
    '待生成': 'info',
    '失败': 'danger'
  }
  return tagMap[status] || 'default'
}

const batchGrade = () => {
  ElMessage.info('批量分级功能开发中...')
}

const exportReport = () => {
  ElMessage.success('分级报告导出成功')
}

const batchPrint = () => {
  ElMessage.info('批量打印功能开发中...')
}

const refreshData = () => {
  loading.value = true
  setTimeout(() => {
    loading.value = false
    ElMessage.success('分级数据已刷新')
    updateTime()
  }, 500)
}

const viewDetail = (grade) => {
  ElMessage.info(`查看批次详情: ${grade.batch}`)
}

const generateLabel = (grade) => {
  ElMessageBox.confirm(`确定要为批次 ${grade.batch} 生成标签吗？`, '生成标签', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'info'
  }).then(() => {
    grade.status = '已生成'
    ElMessage.success(`批次 ${grade.batch} 标签生成成功`)
  })
}

const reGrade = (grade) => {
  ElMessage.info(`重新分级批次: ${grade.batch}`)
}

const viewMetrics = () => {
  ElMessage.info('查看质量指标详情')
}

const refreshAI = () => {
  ElMessage.success('AI建议已刷新')
}

const applySuggestion = (type) => {
  if (type === 'upgrade') {
    ElMessage.success('应用升级建议成功')
  } else if (type === 'recheck') {
    ElMessage.info('重新复核功能开发中...')
  }
}

const saveSettings = () => {
  ElMessage.success('分级设置已保存')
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

/* 分级统计卡片特殊样式 */
.grade-stat {
  background: linear-gradient(135deg, rgba(255, 170, 0, 0.25), rgba(200, 140, 0, 0.35));
}

/* 布局调整 */
.grade-grid {
  display: grid;
  grid-template-columns: 1fr 350px;
  gap: 20px;
  margin-bottom: 20px;
}

/* 分级表格 */
.grade-table {
  margin-top: 10px;
}

.batch-display {
  line-height: 1.4;
}

.batch-code {
  color: #00ffff;
  font-weight: 600;
  font-family: 'Courier New', monospace;
}

.batch-date {
  color: rgba(160, 208, 255, 0.6);
  font-size: 12px;
}

.grade-display {
  display: flex;
  align-items: center;
  gap: 8px;
}

.grade-icon {
  font-size: 18px;
}

.grade-text {
  font-weight: 600;
}

.grade-display.premium {
  color: #ffaa00;
}

.grade-display.grade1 {
  color: #00a8e8;
}

.grade-display.grade2 {
  color: #a0d0ff;
}

.grade-display.grade3 {
  color: #909399;
}

.weight-display {
  line-height: 1.4;
}

.weight-value {
  color: #e0f7ff;
  font-weight: 600;
  margin-bottom: 2px;
}

.weight-trend {
  font-size: 11px;
  font-weight: 600;
}

.weight-trend.positive {
  color: #00ff88;
}

.weight-trend.stable {
  color: #a0d0ff;
}

.weight-trend.negative {
  color: #ff4d4f;
}

.fat-display {
  line-height: 1.4;
}

.fat-value {
  color: #e0f7ff;
  font-weight: 600;
  margin-bottom: 2px;
}

.fat-range {
  color: rgba(160, 208, 255, 0.6);
  font-size: 11px;
}

.cert-display {
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 4px 8px;
  border-radius: 4px;
  font-size: 14px;
  font-weight: 600;
}

.cert-display.certified {
  background: rgba(0, 255, 136, 0.15);
  color: #00ff88;
}

.cert-display.uncertified {
  background: rgba(255, 77, 79, 0.15);
  color: #ff4d4f;
}

.quantity-display {
  color: #e0f7ff;
  font-weight: 600;
  text-align: center;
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

.summary-value.premium {
  color: #ffaa00;
  font-weight: 700;
}

.summary-value.grade1 {
  color: #00a8e8;
  font-weight: 700;
}

.summary-value.grade2 {
  color: #a0d0ff;
  font-weight: 700;
}

.summary-value.grade3 {
  color: #909399;
  font-weight: 700;
}

/* 等级分布图表 */
.grade-distribution {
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

.distribution-chart {
  display: grid;
  grid-template-columns: 200px 1fr;
  gap: 30px;
  align-items: center;
}

.chart-container {
  position: relative;
  width: 200px;
  height: 200px;
}

.grade-pie {
  position: relative;
  width: 200px;
  height: 200px;
  border-radius: 50%;
  overflow: hidden;
}

.pie-slice {
  position: absolute;
  width: 100%;
  height: 100%;
  clip-path: polygon(50% 50%, 50% 0%, 100% 0%, 100% 100%, 50% 50%);
  transform-origin: 50% 50%;
  display: flex;
  align-items: center;
  justify-content: center;
}

.pie-slice.premium {
  background: linear-gradient(135deg, rgba(255, 170, 0, 0.7), rgba(255, 200, 0, 0.9));
}

.pie-slice.grade1 {
  background: linear-gradient(135deg, rgba(0, 168, 232, 0.7), rgba(0, 200, 255, 0.9));
}

.pie-slice.grade2 {
  background: linear-gradient(135deg, rgba(160, 208, 255, 0.7), rgba(180, 228, 255, 0.9));
}

.pie-slice.grade3 {
  background: linear-gradient(135deg, rgba(144, 147, 153, 0.7), rgba(180, 183, 189, 0.9));
}

.slice-label {
  position: absolute;
  top: 60%;
  left: 60%;
  transform: translate(-50%, -50%);
  color: #000;
  font-size: 12px;
  font-weight: 600;
}

.slice-value {
  position: absolute;
  top: 70%;
  left: 60%;
  transform: translate(-50%, -50%);
  color: #000;
  font-size: 14px;
  font-weight: 700;
}

.pie-center {
  position: absolute;
  top: 50%;
  left: 50%;
  transform: translate(-50%, -50%);
  width: 80px;
  height: 80px;
  border-radius: 50%;
  background: rgba(0, 40, 80, 0.8);
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  border: 2px solid rgba(0, 150, 255, 0.3);
}

.center-value {
  color: #00ffff;
  font-size: 24px;
  font-weight: 700;
}

.center-label {
  color: rgba(160, 208, 255, 0.8);
  font-size: 12px;
}

.distribution-details {
  display: flex;
  flex-direction: column;
  gap: 15px;
}

.detail-item {
  padding: 12px 15px;
  background: rgba(0, 40, 80, 0.4);
  border-radius: 8px;
  border: 1px solid rgba(0, 150, 255, 0.2);
}

.detail-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 10px;
}

.detail-label {
  color: #e0f7ff;
  font-size: 14px;
  font-weight: 600;
}

.detail-value {
  font-size: 16px;
  font-weight: 700;
}

.detail-item .detail-value {
  color: #00ffff;
}

.detail-progress {
  height: 8px;
  background: rgba(0, 40, 80, 0.6);
  border-radius: 4px;
  overflow: hidden;
  margin-bottom: 8px;
}

.progress-bar {
  height: 100%;
  border-radius: 4px;
  transition: width 1s ease;
  position: relative;
}

.progress-bar.premium {
  background: linear-gradient(90deg, #ffaa00, #ffcc00);
}

.progress-bar.grade1 {
  background: linear-gradient(90deg, #00a8e8, #00ffff);
}

.progress-bar.grade2 {
  background: linear-gradient(90deg, #a0d0ff, #c0f0ff);
}

.progress-bar.grade3 {
  background: linear-gradient(90deg, #909399, #b3b7bf);
}

.detail-count {
  color: rgba(160, 208, 255, 0.8);
  font-size: 12px;
  text-align: right;
}

/* 质量指标监控 */
.metrics-monitor {
  background: linear-gradient(135deg, rgba(0, 30, 60, 0.5), rgba(0, 20, 40, 0.7));
  border-radius: 12px;
  padding: 20px;
}

.metrics-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
}

.metrics-title {
  color: #00ffff;
  font-size: 16px;
  font-weight: 600;
}

.metrics-grid {
  display: grid;
  grid-template-columns: 1fr;
  gap: 15px;
}

.metric-item {
  padding: 15px;
  background: rgba(0, 40, 80, 0.4);
  border-radius: 8px;
  border: 1px solid rgba(0, 150, 255, 0.2);
}

.metric-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 10px;
}

.metric-name {
  color: #e0f7ff;
  font-size: 14px;
  font-weight: 600;
}

.metric-target {
  color: rgba(160, 208, 255, 0.8);
  font-size: 12px;
}

.metric-gauge {
  height: 20px;
  background: rgba(0, 40, 80, 0.6);
  border-radius: 10px;
  overflow: hidden;
  margin-bottom: 10px;
  position: relative;
}

.gauge-bar {
  height: 100%;
  border-radius: 10px;
  background: linear-gradient(90deg, #00a8e8, #00ffff);
  transition: width 1s ease;
  position: relative;
}

.gauge-value {
  position: absolute;
  right: 10px;
  top: 50%;
  transform: translateY(-50%);
  color: #fff;
  font-size: 12px;
  font-weight: 600;
}

.metric-footer {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.metric-avg,
.metric-range {
  color: rgba(160, 208, 255, 0.8);
  font-size: 12px;
}

/* AI建议 */
.ai-suggestions {
  display: flex;
  flex-direction: column;
  gap: 15px;
  margin-bottom: 20px;
}

.suggestion-item {
  display: flex;
  gap: 12px;
  align-items: flex-start;
}

.suggestion-icon {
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

.suggestion-content {
  flex: 1;
}

.suggestion-title {
  color: #e0f7ff;
  font-size: 14px;
  font-weight: 600;
  margin-bottom: 4px;
}

.suggestion-desc {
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
.panel-controls {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(200px, 1fr));
  gap: 20px;
  align-items: center;
}

/* 响应式调整 */
@media (max-width: 1200px) {
  .grade-grid {
    grid-template-columns: 1fr;
  }

  .distribution-chart {
    grid-template-columns: 150px 1fr;
    gap: 20px;
  }

  .chart-container {
    width: 150px;
    height: 150px;
  }

  .grade-pie {
    width: 150px;
    height: 150px;
  }

  .pie-center {
    width: 60px;
    height: 60px;
  }

  .center-value {
    font-size: 18px;
  }

  .center-label {
    font-size: 10px;
  }

  .panel-controls {
    grid-template-columns: repeat(2, 1fr);
  }
}

@media (max-width: 768px) {
  .distribution-chart {
    grid-template-columns: 1fr;
  }

  .chart-container {
    margin: 0 auto;
  }

  .metrics-grid {
    grid-template-columns: 1fr;
  }

  .suggestion-actions {
    flex-direction: column;
  }

  .panel-controls {
    grid-template-columns: 1fr;
  }
}
</style>