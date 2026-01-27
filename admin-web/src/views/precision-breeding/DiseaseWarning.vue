<template>
  <div class="page-container">
    <!-- 页面标题 -->
    <div class="page-header">
      <div class="header-content">
        <h1 class="page-title">病害预警信息</h1>
        <p class="page-subtitle">实时监测养殖病害，预警潜在风险，提供专家诊断建议</p>
      </div>
      <div class="header-actions">
        <el-button type="primary" :icon="Refresh" @click="refreshData">刷新数据</el-button>
        <el-button type="warning" :icon="Warning" @click="addAlert">新增预警</el-button>
        <el-button type="success" :icon="Download" @click="exportReport">导出报告</el-button>
        <el-button type="info" :icon="Setting" @click="showSettings">设置</el-button>
      </div>
    </div>

    <!-- 病害统计概览 -->
    <div class="stats-grid">
      <div class="stat-item disease-stat">
        <div class="stat-icon">🚨</div>
        <div class="stat-value">12</div>
        <div class="stat-label">活跃预警</div>
        <div class="stat-trend negative">+3</div>
      </div>
      <div class="stat-item disease-stat">
        <div class="stat-icon">🏥</div>
        <div class="stat-value">85%</div>
        <div class="stat-label">治愈率</div>
        <div class="stat-trend positive">+5.2%</div>
      </div>
      <div class="stat-item disease-stat">
        <div class="stat-icon">🔍</div>
        <div class="stat-value">8</div>
        <div class="stat-label">待诊断</div>
        <div class="stat-trend negative">+2</div>
      </div>
      <div class="stat-item disease-stat">
        <div class="stat-icon">✅</div>
        <div class="stat-value">92%</div>
        <div class="stat-label">处理及时率</div>
        <div class="stat-trend positive">+3.8%</div>
      </div>
    </div>

    <!-- 主要内容区域 -->
    <div class="content-grid disease-grid">
      <!-- 病害分布热力图 -->
      <div class="left-column">
        <div class="tech-card">
          <div class="card-header">
            <h3>病害分布热力图</h3>
            <div class="card-actions">
              <el-select v-model="diseaseType" size="small" style="width: 140px;">
                <el-option label="细菌性病害" value="bacterial" />
                <el-option label="病毒性病害" value="viral" />
                <el-option label="寄生虫病" value="parasite" />
                <el-option label="其他病害" value="other" />
              </el-select>
              <el-button type="text" :icon="FullScreen" @click="toggleFullscreen">全屏</el-button>
            </div>
          </div>
          <div class="card-body">
            <div class="disease-map-container">
              <div class="map-header">
<<<<<<< HEAD
                <div class="map-title">养殖病害分布</div>
=======
                <div class="map-title">宁德市养殖病害分布</div>
>>>>>>> 14f98122adc0e36a1614231645ab1e38410aaff0
                <div class="map-time">更新时间: {{ currentTime }}</div>
              </div>

              <!-- 模拟病害分布图 -->
              <div class="disease-heatmap">
                <div v-for="area in diseaseAreas" :key="area.id"
                     class="disease-point"
                     :style="{
                       left: area.x + '%',
                       top: area.y + '%',
                       transform: 'translate(-50%, -50%)',
                       opacity: area.risk / 100 * 0.7 + 0.3
                     }"
                     :class="getRiskClass(area.risk)"
                     @click="handleAreaClick(area)">
                  <div class="point-content">
                    <div class="point-dot"></div>
                    <div class="point-tooltip">
                      <div class="tooltip-location">{{ area.location }}</div>
                      <div class="tooltip-risk">风险等级: {{ getRiskLevel(area.risk) }}</div>
                      <div class="tooltip-disease">病害类型: {{ area.type }}</div>
                      <div class="tooltip-farm">养殖场: {{ area.farm }}</div>
                    </div>
                  </div>
                </div>
              </div>

              <div class="map-legend">
                <div class="legend-title">病害风险等级</div>
                <div class="legend-items">
                  <div class="legend-item">
                    <span class="legend-color low"></span>
                    <span class="legend-text">低风险(0-30%)</span>
                  </div>
                  <div class="legend-item">
                    <span class="legend-color medium"></span>
                    <span class="legend-text">中风险(30-60%)</span>
                  </div>
                  <div class="legend-item">
                    <span class="legend-color high"></span>
                    <span class="legend-text">高风险(60-80%)</span>
                  </div>
                  <div class="legend-item">
                    <span class="legend-color critical"></span>
                    <span class="legend-text">严重(80-100%)</span>
                  </div>
                </div>
              </div>
            </div>
          </div>
        </div>
      </div>

      <!-- 病害预警列表 -->
      <div class="right-column">
        <div class="tech-card">
          <div class="card-header">
            <h3>病害预警列表</h3>
            <div class="card-actions">
              <el-input v-model="alertSearch" placeholder="搜索预警..." size="small" style="width: 180px;" clearable>
                <template #prefix>
                  <el-icon><Search /></el-icon>
                </template>
              </el-input>
              <el-select v-model="alertStatus" size="small" style="width: 120px;">
                <el-option label="全部" value="all" />
                <el-option label="待处理" value="pending" />
                <el-option label="处理中" value="processing" />
                <el-option label="已处理" value="completed" />
              </el-select>
            </div>
          </div>
          <div class="card-body">
            <div class="disease-table">
              <el-table :data="filteredAlerts" class="data-table" style="width: 100%" stripe>
                <el-table-column prop="farm" label="养殖场" width="120">
                  <template #default="scope">
                    <div class="farm-info">
                      <div class="farm-name">{{ scope.row.farm }}</div>
                      <div class="farm-location">{{ scope.row.location }}</div>
                    </div>
                  </template>
                </el-table-column>
                <el-table-column prop="species" label="养殖品种" width="100">
                  <template #default="scope">
                    <el-tag size="small" :type="getSpeciesTag(scope.row.species)">
                      {{ scope.row.species }}
                    </el-tag>
                  </template>
                </el-table-column>
                <el-table-column prop="disease" label="病害类型" width="120">
                  <template #default="scope">
                    <div class="disease-display">{{ scope.row.disease }}</div>
                  </template>
                </el-table-column>
                <el-table-column prop="risk" label="风险等级" width="100">
                  <template #default="scope">
                    <div class="risk-display" :class="getRiskClass(scope.row.risk)">
                      {{ getRiskLevel(scope.row.risk) }}
                    </div>
                  </template>
                </el-table-column>
                <el-table-column prop="symptom" label="疑似症状" min-width="150">
                  <template #default="scope">
                    <div class="symptom-display">{{ scope.row.symptom }}</div>
                  </template>
                </el-table-column>
                <el-table-column prop="time" label="预警时间" width="120">
                  <template #default="scope">
                    <div class="time-display">{{ scope.row.time }}</div>
                  </template>
                </el-table-column>
                <el-table-column label="操作" width="200" fixed="right">
                  <template #default="scope">
                    <el-button size="small" @click="viewDetail(scope.row)">详情</el-button>
                    <el-button size="small" type="warning" @click="expertConsultation(scope.row)">专家会诊</el-button>
                    <el-button size="small" type="success" @click="markHandled(scope.row)">已处理</el-button>
                  </template>
                </el-table-column>
              </el-table>
            </div>

            <!-- 预警统计 -->
            <div class="alert-summary">
              <div class="summary-cards">
                <div class="summary-card">
                  <div class="summary-title">高风险预警</div>
                  <div class="summary-value danger">5个</div>
                </div>
                <div class="summary-card">
                  <div class="summary-title">平均响应时间</div>
                  <div class="summary-value">2.5小时</div>
                </div>
                <div class="summary-card">
                  <div class="summary-title">治愈率</div>
                  <div class="summary-value success">85%</div>
                </div>
              </div>
            </div>
          </div>
        </div>

        <!-- 病害趋势图表 -->
        <div class="tech-card">
          <div class="card-header">
            <h3>病害发生趋势</h3>
            <div class="card-actions">
              <el-select v-model="trendPeriod" size="small" style="width: 120px;">
                <el-option label="7天" value="7" />
                <el-option label="30天" value="30" />
                <el-option label="90天" value="90" />
              </el-select>
            </div>
          </div>
          <div class="card-body">
            <div class="trend-chart-placeholder">
              <div class="trend-header">
                <div class="trend-title">月度病害趋势</div>
<<<<<<< HEAD
                <div class="trend-subtitle">恒兴和太二示范点</div>
=======
                <div class="trend-subtitle">宁德市养殖区域</div>
>>>>>>> 14f98122adc0e36a1614231645ab1e38410aaff0
              </div>
              <div class="trend-bars">
                <div class="trend-bar bacteria" :style="{ height: '70%' }">
                  <div class="bar-label">细菌性</div>
                  <div class="bar-value">35例</div>
                </div>
                <div class="trend-bar viral" :style="{ height: '50%' }">
                  <div class="bar-label">病毒性</div>
                  <div class="bar-value">25例</div>
                </div>
                <div class="trend-bar parasite" :style="{ height: '40%' }">
                  <div class="bar-label">寄生虫</div>
                  <div class="bar-value">20例</div>
                </div>
                <div class="trend-bar other" :style="{ height: '30%' }">
                  <div class="bar-label">其他</div>
                  <div class="bar-value">15例</div>
                </div>
              </div>
              <div class="trend-legend">
                <div class="legend-item">
                  <span class="legend-dot bacteria"></span>
                  <span>细菌性病害</span>
                </div>
                <div class="legend-item">
                  <span class="legend-dot viral"></span>
                  <span>病毒性病害</span>
                </div>
                <div class="legend-item">
                  <span class="legend-dot parasite"></span>
                  <span>寄生虫病</span>
                </div>
                <div class="legend-item">
                  <span class="legend-dot other"></span>
                  <span>其他病害</span>
                </div>
              </div>
            </div>
          </div>
        </div>
      </div>
    </div>

    <!-- 控制面板 -->
    <div class="control-panel">
      <div class="panel-title">病害预警设置</div>
      <div class="panel-controls">
        <div class="control-group">
          <div class="control-label">预警阈值</div>
          <el-slider v-model="alertThreshold" :min="0" :max="100" :step="5" show-input />
        </div>
        <div class="control-group">
          <div class="control-label">高风险阈值</div>
          <el-slider v-model="criticalThreshold" :min="0" :max="100" :step="5" show-input />
        </div>
        <div class="control-group">
          <div class="control-label">监测频率</div>
          <el-select v-model="monitorFrequency" size="small" style="width: 120px;">
            <el-option label="实时(1h)" value="1" />
            <el-option label="标准(6h)" value="6" />
            <el-option label="每日" value="24" />
            <el-option label="每周" value="168" />
          </el-select>
        </div>
        <div class="control-group">
          <div class="control-label">自动通知</div>
          <el-switch v-model="autoNotify" active-text="开启" inactive-text="关闭" />
        </div>
        <el-button type="primary" :icon="Setting" @click="saveSettings">保存设置</el-button>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted, onUnmounted } from 'vue'
import { Refresh, Warning, Download, Setting, Search, FullScreen } from '@element-plus/icons-vue'
import { ElMessage, ElMessageBox } from 'element-plus'

// 数据
const diseaseType = ref('bacterial')
const alertSearch = ref('')
const alertStatus = ref('all')
const trendPeriod = ref('30')
const alertThreshold = ref(60)
const criticalThreshold = ref(80)
const monitorFrequency = ref('6')
const autoNotify = ref(true)
const currentTime = ref('')

// 病害区域数据
const diseaseAreas = reactive([
<<<<<<< HEAD
  { id: 1, location: '恒兴惠州海域', farm: '恒兴惠州养殖场', type: '细菌性烂鳃病', risk: 85, x: 20, y: 30 },
  { id: 2, location: '恒兴南沙池塘', farm: '恒兴南沙养殖基地', type: '白点病', risk: 72, x: 45, y: 45 },
  { id: 3, location: '太二河源网箱', farm: '太二河源水产公司', type: '肠炎病', risk: 65, x: 60, y: 25 },
  { id: 4, location: '太二佛山池塘', farm: '太二佛山生态养殖', type: '寄生虫病', risk: 90, x: 30, y: 60 },
  { id: 5, location: '恒兴惠州池塘', farm: '恒兴惠州养殖合作社', type: '水霉病', risk: 58, x: 70, y: 40 },
  { id: 6, location: '太二河源池塘', farm: '太二河源水产养殖', type: '细菌性败血症', risk: 82, x: 55, y: 70 }
=======
  { id: 1, location: '霞浦三号海域', farm: '霞浦水产养殖场', type: '细菌性烂鳃病', risk: 85, x: 20, y: 30 },
  { id: 2, location: '蕉城五号池塘', farm: '蕉城养殖基地', type: '白点病', risk: 72, x: 45, y: 45 },
  { id: 3, location: '福鼎一号网箱', farm: '福鼎水产公司', type: '肠炎病', risk: 65, x: 60, y: 25 },
  { id: 4, location: '霞浦九号池塘', farm: '霞浦生态养殖', type: '寄生虫病', risk: 90, x: 30, y: 60 },
  { id: 5, location: '蕉城七号海域', farm: '蕉城渔业合作社', type: '水霉病', risk: 58, x: 70, y: 40 },
  { id: 6, location: '福安市三号池塘', farm: '福安水产养殖', type: '细菌性败血症', risk: 82, x: 55, y: 70 }
>>>>>>> 14f98122adc0e36a1614231645ab1e38410aaff0
])

// 预警数据
const alerts = reactive([
<<<<<<< HEAD
  { farm: '恒兴惠州养殖场', location: '恒兴惠州海域', species: '大黄鱼', disease: '细菌性烂鳃病', risk: 85, symptom: '鳃丝溃烂，呼吸困难', time: '2024-01-15 08:30', status: '待处理' },
  { farm: '恒兴南沙养殖基地', location: '恒兴南沙池塘', species: '对虾', disease: '白点病', risk: 72, symptom: '体表出现白点', time: '2024-01-15 10:15', status: '处理中' },
  { farm: '太二河源水产公司', location: '太二河源网箱', species: '海参', disease: '肠炎病', risk: 65, symptom: '肠道发炎，食欲减退', time: '2024-01-15 11:45', status: '待处理' },
  { farm: '太二佛山生态养殖', location: '太二佛山池塘', species: '石斑鱼', disease: '寄生虫病', risk: 90, symptom: '体表寄生虫，摩擦池壁', time: '2024-01-15 14:20', status: '处理中' },
  { farm: '恒兴惠州养殖合作社', location: '恒兴惠州池塘', species: '鲍鱼', disease: '水霉病', risk: 58, symptom: '体表棉絮状菌丝', time: '2024-01-15 16:30', status: '已处理' },
  { farm: '太二河源水产养殖', location: '太二河源池塘', species: '鳗鱼', disease: '细菌性败血症', risk: 82, symptom: '全身出血，腹部肿胀', time: '2024-01-15 18:15', status: '待处理' }
=======
  { farm: '霞浦三号养殖场', location: '霞浦海域', species: '大黄鱼', disease: '细菌性烂鳃病', risk: 85, symptom: '鳃丝溃烂，呼吸困难', time: '2024-01-15 08:30', status: '待处理' },
  { farm: '蕉城五号基地', location: '蕉城池塘', species: '对虾', disease: '白点病', risk: 72, symptom: '体表出现白点', time: '2024-01-15 10:15', status: '处理中' },
  { farm: '福鼎水产公司', location: '福鼎网箱', species: '海参', disease: '肠炎病', risk: 65, symptom: '肠道发炎，食欲减退', time: '2024-01-15 11:45', status: '待处理' },
  { farm: '霞浦生态养殖', location: '霞浦池塘', species: '石斑鱼', disease: '寄生虫病', risk: 90, symptom: '体表寄生虫，摩擦池壁', time: '2024-01-15 14:20', status: '处理中' },
  { farm: '蕉城渔业合作社', location: '蕉城海域', species: '鲍鱼', disease: '水霉病', risk: 58, symptom: '体表棉絮状菌丝', time: '2024-01-15 16:30', status: '已处理' },
  { farm: '福安水产养殖', location: '福安池塘', species: '鳗鱼', disease: '细菌性败血症', risk: 82, symptom: '全身出血，腹部肿胀', time: '2024-01-15 18:15', status: '待处理' }
>>>>>>> 14f98122adc0e36a1614231645ab1e38410aaff0
])

// 计算属性
const filteredAlerts = computed(() => {
  let result = alerts
  if (alertSearch.value) {
    const query = alertSearch.value.toLowerCase()
    result = result.filter(item =>
        item.farm.toLowerCase().includes(query) ||
        item.species.toLowerCase().includes(query) ||
        item.disease.toLowerCase().includes(query)
    )
  }
  if (alertStatus.value !== 'all') {
    result = result.filter(item => item.status === alertStatus.value)
  }
  return result
})

// 方法
const getRiskClass = (risk) => {
  if (risk >= 80) return 'critical'
  if (risk >= 60) return 'high'
  if (risk >= 30) return 'medium'
  return 'low'
}

const getRiskLevel = (risk) => {
  if (risk >= 80) return '严重'
  if (risk >= 60) return '高风险'
  if (risk >= 30) return '中风险'
  return '低风险'
}

const getSpeciesTag = (species) => {
  const speciesMap = {
    '大黄鱼': 'primary',
    '对虾': 'success',
    '海参': 'warning',
    '石斑鱼': 'danger',
    '鲍鱼': 'info',
    '鳗鱼': 'default'
  }
  return speciesMap[species] || 'default'
}

const refreshData = () => {
  ElMessage.success('病害数据已刷新')
  updateTime()
}

const addAlert = () => {
  ElMessageBox.prompt('请输入预警描述', '新增病害预警', {
    confirmButtonText: '确定',
    cancelButtonText: '取消'
  }).then(({ value }) => {
    if (value) {
      ElMessage.success(`病害预警"${value}"已添加`)
    }
  })
}

const exportReport = () => {
  ElMessage.success('病害预警报告导出成功')
}

const showSettings = () => {
  ElMessage.info('病害预警设置功能开发中...')
}

const toggleFullscreen = () => {
  ElMessage.info('全屏模式开发中...')
}

const handleAreaClick = (area) => {
  ElMessage.info(`点击了 ${area.location}，${area.disease}，风险等级: ${getRiskLevel(area.risk)}`)
}

const viewDetail = (row) => {
  ElMessage.info(`查看 ${row.farm} 的病害详细信息`)
}

const expertConsultation = (row) => {
  ElMessage.success(`已为 ${row.farm} 发起专家会诊请求`)
}

const markHandled = (row) => {
  ElMessage.success(`${row.farm} 的病害预警已标记为已处理`)
}

const saveSettings = () => {
  ElMessage.success('病害预警设置已保存')
}

const updateTime = () => {
  const now = new Date()
  currentTime.value = now.toLocaleString('zh-CN', {
    year: 'numeric',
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
  updateTime()
  timer = setInterval(updateTime, 5000)
})

onUnmounted(() => {
  if (timer) clearInterval(timer)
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
/* 病害统计卡片特殊样式 */
.disease-stat {
  background: linear-gradient(135deg, rgba(200, 50, 50, 0.25), rgba(150, 30, 30, 0.35));
}

/* 布局调整 */
.disease-grid {
  display: grid;
  grid-template-columns: 1fr 400px;
  gap: 20px;
  margin-bottom: 20px;
}

/* 病害分布地图 */
.disease-map-container {
  background: linear-gradient(135deg, #0a1e3a, #0c2444);
  border-radius: 12px;
  padding: 20px;
  position: relative;
  overflow: hidden;
  min-height: 400px;
}

.map-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
}

.map-title {
  color: #00ffff;
  font-size: 18px;
  font-weight: 600;
}

.map-time {
  color: rgba(160, 208, 255, 0.7);
  font-size: 12px;
  background: rgba(0, 40, 80, 0.5);
  padding: 4px 8px;
  border-radius: 4px;
}

/* 病害热力图 */
.disease-heatmap {
  position: relative;
  width: 100%;
  height: 300px;
  background: rgba(0, 30, 60, 0.5);
  border-radius: 8px;
  margin-bottom: 20px;
}

.disease-point {
  position: absolute;
  cursor: pointer;
  transition: all 0.3s;
}

.disease-point:hover {
  transform: translate(-50%, -50%) scale(1.5);
  z-index: 10;
}

.point-content {
  position: relative;
  width: 100%;
  height: 100%;
}

.point-dot {
  width: 30px;
  height: 30px;
  border-radius: 50%;
  background: currentColor;
  box-shadow: 0 0 20px currentColor;
}

.disease-point.low {
  color: #00a8e8;
}

.disease-point.medium {
  color: #ffaa00;
}

.disease-point.high {
  color: #ff4d4f;
}

.disease-point.critical {
  color: #990000;
  animation: pulse 2s infinite;
}

.point-tooltip {
  position: absolute;
  bottom: 100%;
  left: 50%;
  transform: translateX(-50%);
  background: rgba(0, 30, 60, 0.95);
  color: #e0f7ff;
  padding: 10px;
  border-radius: 6px;
  font-size: 12px;
  white-space: nowrap;
  opacity: 0;
  transition: opacity 0.3s;
  pointer-events: none;
  border: 1px solid rgba(0, 150, 255, 0.3);
  z-index: 100;
  min-width: 180px;
}

.disease-point:hover .point-tooltip {
  opacity: 1;
}

.tooltip-location {
  font-weight: 600;
  color: #00ffff;
  margin-bottom: 4px;
}

.tooltip-risk, .tooltip-disease, .tooltip-farm {
  margin-bottom: 2px;
  color: rgba(160, 208, 255, 0.8);
}

/* 图例样式 */
.map-legend {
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
  border-radius: 50%;
}

.legend-color.low {
  background: #00a8e8;
  box-shadow: 0 0 8px rgba(0, 168, 232, 0.4);
}

.legend-color.medium {
  background: #ffaa00;
  box-shadow: 0 0 8px rgba(255, 170, 0, 0.4);
}

.legend-color.high {
  background: #ff4d4f;
  box-shadow: 0 0 8px rgba(255, 77, 79, 0.4);
}

.legend-color.critical {
  background: #990000;
  box-shadow: 0 0 8px rgba(153, 0, 0, 0.4);
}

.legend-text {
  color: rgba(160, 208, 255, 0.8);
  font-size: 12px;
}

/* 表格相关样式 */
.farm-info {
  line-height: 1.4;
}

.farm-name {
  color: #e0f7ff;
  font-weight: 500;
}

.farm-location {
  color: rgba(160, 208, 255, 0.6);
  font-size: 11px;
}

.disease-display {
  color: #a0d0ff;
}

.risk-display {
  font-weight: 600;
  padding: 4px 8px;
  border-radius: 4px;
  text-align: center;
  font-size: 12px;
}

.risk-display.low {
  background: rgba(0, 168, 232, 0.15);
  color: #00a8e8;
}

.risk-display.medium {
  background: rgba(255, 170, 0, 0.15);
  color: #ffaa00;
}

.risk-display.high {
  background: rgba(255, 77, 79, 0.15);
  color: #ff4d4f;
}

.risk-display.critical {
  background: rgba(153, 0, 0, 0.15);
  color: #ff3333;
}

.symptom-display {
  color: rgba(160, 208, 255, 0.8);
  font-size: 12px;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.time-display {
  color: rgba(160, 208, 255, 0.7);
  font-size: 12px;
  text-align: center;
}

/* 统计摘要 */
.alert-summary {
  margin-top: 20px;
}

.summary-cards {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 15px;
}

.summary-card {
  background: rgba(0, 40, 80, 0.4);
  border: 1px solid rgba(0, 150, 255, 0.2);
  border-radius: 8px;
  padding: 15px;
  text-align: center;
}

.summary-title {
  color: rgba(160, 208, 255, 0.8);
  font-size: 12px;
  margin-bottom: 8px;
}

.summary-value {
  color: #00ffff;
  font-size: 20px;
  font-weight: 700;
}

.summary-value.success {
  color: #00ff88;
}

.summary-value.danger {
  color: #ff4d4f;
}

/* 趋势图表占位 */
.trend-chart-placeholder {
  background: linear-gradient(135deg, rgba(0, 50, 100, 0.3), rgba(0, 30, 60, 0.5));
  border-radius: 8px;
  padding: 20px;
  height: 200px;
}

.trend-header {
  margin-bottom: 20px;
}

.trend-title {
  color: #e0f7ff;
  font-size: 16px;
  font-weight: 600;
}

.trend-subtitle {
  color: rgba(160, 208, 255, 0.7);
  font-size: 12px;
}

.trend-bars {
  display: flex;
  justify-content: space-around;
  align-items: flex-end;
  height: 80px;
  margin-bottom: 20px;
}

.trend-bar {
  width: 40px;
  border-radius: 4px 4px 0 0;
  position: relative;
  transition: height 0.5s ease;
}

.trend-bar.bacteria {
  background: linear-gradient(to top, #ff4d4f, #ff7d7d);
}

.trend-bar.viral {
  background: linear-gradient(to top, #00a8e8, #4dc9ff);
}

.trend-bar.parasite {
  background: linear-gradient(to top, #ffaa00, #ffcc44);
}

.trend-bar.other {
  background: linear-gradient(to top, #52c41a, #85e085);
}

.bar-label {
  position: absolute;
  top: -25px;
  left: 50%;
  transform: translateX(-50%);
  color: rgba(160, 208, 255, 0.8);
  font-size: 11px;
  white-space: nowrap;
}

.bar-value {
  position: absolute;
  bottom: -25px;
  left: 50%;
  transform: translateX(-50%);
  color: #a0d0ff;
  font-size: 12px;
  font-weight: 600;
}

.trend-legend {
  display: flex;
  justify-content: center;
  gap: 20px;
  flex-wrap: wrap;
}

.trend-legend .legend-item {
  display: flex;
  align-items: center;
  gap: 8px;
  color: rgba(160, 208, 255, 0.8);
  font-size: 12px;
}

.legend-dot {
  width: 12px;
  height: 12px;
  border-radius: 50%;
}

.legend-dot.bacteria {
  background: #ff4d4f;
  box-shadow: 0 0 8px #ff4d4f;
}

.legend-dot.viral {
  background: #00a8e8;
  box-shadow: 0 0 8px #00a8e8;
}

.legend-dot.parasite {
  background: #ffaa00;
  box-shadow: 0 0 8px #ffaa00;
}

.legend-dot.other {
  background: #52c41a;
  box-shadow: 0 0 8px #52c41a;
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

/* 动画 */
@keyframes pulse {
  0%, 100% {
    opacity: 1;
  }
  50% {
    opacity: 0.7;
  }
}

/* 响应式调整 */
@media (max-width: 1200px) {
  .disease-grid {
    grid-template-columns: 1fr;
  }

  .summary-cards {
    grid-template-columns: repeat(2, 1fr);
  }
}

@media (max-width: 768px) {
  .summary-cards {
    grid-template-columns: 1fr;
  }

  .legend-items {
    flex-direction: column;
    gap: 10px;
  }

  .trend-legend {
    flex-direction: column;
    align-items: center;
    gap: 10px;
  }
}
</style>