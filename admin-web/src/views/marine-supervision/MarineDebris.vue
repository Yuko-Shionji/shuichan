<!-- src/views/marine-supervision/MarineDebris.vue -->
<template>
  <div class="page-container">
    <!-- 页面标题 -->
    <div class="page-header">
      <div class="header-content">
        <h1 class="page-title">海漂垃圾治理</h1>
        <p class="page-subtitle">监测海漂垃圾分布，预警污染风险，提供处置管理功能</p>
      </div>
      <div class="header-actions">
        <el-button type="primary" :icon="Refresh" @click="refreshData">刷新数据</el-button>
        <el-button type="warning" :icon="Warning" @click="showAlertConfig">预警设置</el-button>
        <el-button type="success" :icon="Download" @click="exportReport">导出报告</el-button>
      </div>
    </div>

    <!-- 垃圾统计概览 -->
    <div class="stats-grid">
      <div class="stat-item debris-stat">
        <div class="stat-icon">🗑️</div>
        <div class="stat-value">24.5</div>
        <div class="stat-label">平均垃圾密度 (kg/km²)</div>
        <div class="stat-trend negative">+1.8</div>
      </div>
      <div class="stat-item debris-stat">
        <div class="stat-icon">⚠️</div>
        <div class="stat-value">5</div>
        <div class="stat-label">高风险区域</div>
        <div class="stat-trend negative">+1</div>
      </div>
      <div class="stat-item debris-stat">
        <div class="stat-icon">📍</div>
        <div class="stat-value">18</div>
        <div class="stat-label">监控点位</div>
        <div class="stat-trend positive">+2</div>
      </div>
      <div class="stat-item debris-stat">
        <div class="stat-icon">⚡</div>
        <div class="stat-value">89.2%</div>
        <div class="stat-label">数据实时率</div>
        <div class="stat-trend positive">+0.5%</div>
      </div>
    </div>

    <!-- 主要内容区域 -->
    <div class="content-grid debris-grid">
      <!-- 垃圾分布地图 -->
      <div class="left-column">
        <div class="tech-card">
          <div class="card-header">
            <h3>海漂垃圾分布地图</h3>
            <div class="card-actions">
              <el-select v-model="debrisType" size="small" style="width: 140px;">
                <el-option label="全部垃圾" value="all" />
                <el-option label="塑料垃圾" value="plastic" />
                <el-option label="木质垃圾" value="wood" />
                <el-option label="其他垃圾" value="other" />
              </el-select>
              <el-button type="text" :icon="FullScreen" @click="toggleFullscreen">全屏</el-button>
            </div>
          </div>
          <div class="card-body">
            <div class="debris-map-container">
              <div class="map-header">
                <div class="map-title">恒兴、太二养殖区域海漂垃圾分布</div>
                <div class="map-time">更新时间: {{ currentTime }}</div>
              </div>

              <!-- 模拟地图 -->
              <div class="mock-map">
                <div class="debris-point"
                     v-for="point in debrisPoints"
                     :key="point.id"
                     :style="{ left: point.x + '%', top: point.y + '%' }"
                     :class="point.risk"
                     @click="handlePointClick(point)">
                  <div class="point-tooltip">
                    <div class="tooltip-location">{{ point.location }}</div>
                    <div class="tooltip-density">密度: {{ point.density }} kg/km²</div>
                    <div class="tooltip-type">{{ point.type }}</div>
                    <div class="tooltip-risk" :class="point.risk">
                      {{ getRiskLevel(point.risk) }}
                    </div>
                  </div>
                </div>
              </div>

              <div class="map-legend">
                <div class="legend-title">风险等级</div>
                <div class="legend-items">
                  <div class="legend-item">
                    <span class="legend-dot low"></span>
                    <span class="legend-text">低风险 (0-10 kg/km²)</span>
                  </div>
                  <div class="legend-item">
                    <span class="legend-dot medium"></span>
                    <span class="legend-text">中风险 (10-20 kg/km²)</span>
                  </div>
                  <div class="legend-item">
                    <span class="legend-dot high"></span>
                    <span class="legend-text">高风险 (20-30 kg/km²)</span>
                  </div>
                  <div class="legend-item">
                    <span class="legend-dot critical"></span>
                    <span class="legend-text">极高风险 (>30 kg/km²)</span>
                  </div>
                </div>
              </div>
            </div>
          </div>
        </div>
      </div>

      <!-- 垃圾数据表格 -->
      <div class="right-column">
        <div class="tech-card">
          <div class="card-header">
            <h3>高风险垃圾区域</h3>
            <div class="card-actions">
              <el-input v-model="searchQuery" placeholder="搜索区域..." size="small" style="width: 180px;" clearable>
                <template #prefix>
                  <el-icon><Search /></el-icon>
                </template>
              </el-input>
            </div>
          </div>
          <div class="card-body">
            <div class="debris-table">
              <el-table :data="filteredDebrisData" class="data-table" style="width: 100%" stripe>
                <el-table-column prop="location" label="区域" width="120">
                  <template #default="scope">
                    <div class="zone-info">
                      <div class="zone-name">{{ scope.row.location }}</div>
                      <div class="zone-owner">{{ scope.row.owner }}</div>
                    </div>
                  </template>
                </el-table-column>
                <el-table-column prop="density" label="垃圾密度" width="100">
                  <template #default="scope">
                    <div class="density-display" :class="getDensityClass(scope.row.density)">
                      {{ scope.row.density }} kg/km²
                    </div>
                  </template>
                </el-table-column>
                <el-table-column prop="type" label="垃圾类型" width="100">
                  <template #default="scope">
                    <el-tag :type="getTypeTag(scope.row.type)" size="small">
                      {{ scope.row.type }}
                    </el-tag>
                  </template>
                </el-table-column>
                <el-table-column prop="risk" label="风险等级" width="100">
                  <template #default="scope">
                    <div class="risk-display" :class="scope.row.risk">
                      {{ getRiskLevel(scope.row.risk) }}
                    </div>
                  </template>
                </el-table-column>
                <el-table-column prop="lastUpdate" label="最后更新" width="120">
                  <template #default="scope">
                    <div class="update-time">{{ scope.row.lastUpdate }}</div>
                  </template>
                </el-table-column>
                <el-table-column label="操作" width="120" fixed="right">
                  <template #default="scope">
                    <el-button size="small" type="primary" @click="handleViewDetail(scope.row)">详情</el-button>
                    <el-button size="small" type="warning" @click="handleDisposePlan(scope.row)">处置计划</el-button>
                  </template>
                </el-table-column>
              </el-table>
            </div>

            <!-- 统计摘要 -->
            <div class="summary-cards">
              <div class="summary-card">
                <div class="summary-title">平均垃圾密度</div>
                <div class="summary-value medium">18.2 kg/km²</div>
              </div>
              <div class="summary-card">
                <div class="summary-title">最高风险区域</div>
                <div class="summary-value critical">恒兴南沙养殖基地</div>
              </div>
              <div class="summary-card">
                <div class="summary-title">处置完成率</div>
                <div class="summary-value success">68.5%</div>
              </div>
            </div>
          </div>
        </div>

        <!-- 趋势图表 -->
        <div class="tech-card">
          <div class="card-header">
            <h3>垃圾密度变化趋势</h3>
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
                <div class="trend-title">月度垃圾密度变化</div>
                <div class="trend-subtitle">恒兴南沙养殖基地</div>
              </div>
              <div class="trend-lines">
                <div class="trend-line current" :style="{ width: '75%' }"></div>
                <div class="trend-line average" :style="{ width: '40%' }"></div>
              </div>
              <div class="trend-legend">
                <div class="legend-item">
                  <span class="legend-dot current"></span>
                  <span>当前密度</span>
                </div>
                <div class="legend-item">
                  <span class="legend-dot average"></span>
                  <span>平均值</span>
                </div>
              </div>
            </div>
          </div>
        </div>
      </div>
    </div>

    <!-- 处置管理 -->
    <div class="tech-card">
      <div class="card-header">
        <h3>垃圾处置管理</h3>
        <div class="card-actions">
          <el-button type="primary" @click="addDisposePlan">添加处置计划</el-button>
        </div>
      </div>
      <div class="card-body">
        <div class="dispose-table">
          <el-table :data="disposePlans" class="data-table" style="width: 100%" stripe>
            <el-table-column prop="id" label="计划编号" width="100" />
            <el-table-column prop="location" label="处置区域" width="150" />
            <el-table-column prop="type" label="垃圾类型" width="100">
              <template #default="scope">
                <el-tag :type="getTypeTag(scope.row.type)" size="small">
                  {{ scope.row.type }}
                </el-tag>
              </template>
            </el-table-column>
            <el-table-column prop="quantity" label="预估数量" width="100">
              <template #default="scope">
                <div>{{ scope.row.quantity }} kg</div>
              </template>
            </el-table-column>
            <el-table-column prop="scheduledDate" label="计划日期" width="120" />
            <el-table-column prop="status" label="状态" width="100">
              <template #default="scope">
                <div class="status-display" :class="scope.row.status">
                  {{ scope.row.status }}
                </div>
              </template>
            </el-table-column>
            <el-table-column label="操作" width="150" fixed="right">
              <template #default="scope">
                <el-button size="small" type="primary" @click="handleExecutePlan(scope.row)">执行</el-button>
                <el-button size="small" type="warning" @click="handleEditPlan(scope.row)">编辑</el-button>
                <el-button size="small" type="danger" @click="handleCancelPlan(scope.row)">取消</el-button>
              </template>
            </el-table-column>
          </el-table>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted, onUnmounted } from 'vue'
import { Refresh, Warning, Download, Search, Setting, FullScreen } from '@element-plus/icons-vue'
import { ElMessage } from 'element-plus'

// 数据
const debrisType = ref('all')
const searchQuery = ref('')
const trendPeriod = ref('30')
const currentTime = ref('')

// 垃圾分布数据
const debrisPoints = reactive([
  { id: 1, location: '恒兴惠州养殖基地', owner: '恒兴集团', density: 8.5, type: '塑料垃圾', risk: 'low', x: 25, y: 30 },
  { id: 2, location: '恒兴南沙养殖基地', owner: '恒兴集团', density: 28.2, type: '混合垃圾', risk: 'high', x: 50, y: 45 },
  { id: 3, location: '恒兴番禺养殖基地', owner: '恒兴集团', density: 15.7, type: '塑料垃圾', risk: 'medium', x: 70, y: 35 },
  { id: 4, location: '太二河源东源工厂化基地', owner: '太二集团', density: 5.3, type: '木质垃圾', risk: 'low', x: 40, y: 60 },
  { id: 5, location: '太二佛山土塘养殖基地', owner: '太二集团', density: 32.1, type: '混合垃圾', risk: 'critical', x: 20, y: 50 },
  { id: 6, location: '恒兴阳江养殖基地', owner: '恒兴集团', density: 12.8, type: '塑料垃圾', risk: 'medium', x: 60, y: 65 },
  { id: 7, location: '恒兴湛江养殖基地', owner: '恒兴集团', density: 9.4, type: '木质垃圾', risk: 'low', x: 80, y: 70 },
  { id: 8, location: '太二河源西源工厂化基地', owner: '太二集团', density: 18.6, type: '混合垃圾', risk: 'medium', x: 30, y: 75 }
])

// 垃圾数据
const debrisData = reactive([
  { location: '恒兴南沙养殖基地', owner: '恒兴集团', density: 28.2, type: '混合垃圾', risk: 'high', lastUpdate: '2024-01-15 08:30' },
  { location: '太二佛山土塘养殖基地', owner: '太二集团', density: 32.1, type: '混合垃圾', risk: 'critical', lastUpdate: '2024-01-14 14:20' },
  { location: '恒兴番禺养殖基地', owner: '恒兴集团', density: 15.7, type: '塑料垃圾', risk: 'medium', lastUpdate: '2024-01-13 11:45' },
  { location: '恒兴阳江养殖基地', owner: '恒兴集团', density: 12.8, type: '塑料垃圾', risk: 'medium', lastUpdate: '2024-01-12 09:15' },
  { location: '太二河源西源工厂化基地', owner: '太二集团', density: 18.6, type: '混合垃圾', risk: 'medium', lastUpdate: '2024-01-11 16:40' },
  { location: '恒兴惠州养殖基地', owner: '恒兴集团', density: 8.5, type: '塑料垃圾', risk: 'low', lastUpdate: '2024-01-10 10:25' }
])

// 处置计划数据
const disposePlans = reactive([
  { id: 'DP001', location: '恒兴南沙养殖基地', type: '混合垃圾', quantity: 500, scheduledDate: '2024-01-20', status: 'pending' },
  { id: 'DP002', location: '太二佛山土塘养殖基地', type: '混合垃圾', quantity: 800, scheduledDate: '2024-01-18', status: 'in_progress' },
  { id: 'DP003', location: '恒兴番禺养殖基地', type: '塑料垃圾', quantity: 300, scheduledDate: '2024-01-22', status: 'pending' },
  { id: 'DP004', location: '恒兴阳江养殖基地', type: '塑料垃圾', quantity: 250, scheduledDate: '2024-01-25', status: 'pending' }
])

// 计算属性
const filteredDebrisData = computed(() => {
  if (!searchQuery.value) return debrisData
  return debrisData.filter(item =>
      item.location.toLowerCase().includes(searchQuery.value.toLowerCase()) ||
      item.type.includes(searchQuery.value)
  )
})

// 方法
const getRiskLevel = (risk) => {
  const riskMap = {
    'low': '低风险',
    'medium': '中风险',
    'high': '高风险',
    'critical': '极高风险'
  }
  return riskMap[risk] || '未知'
}

const getDensityClass = (density) => {
  if (density > 30) return 'critical'
  if (density > 20) return 'high'
  if (density > 10) return 'medium'
  return 'low'
}

const getTypeTag = (type) => {
  const typeMap = {
    '塑料垃圾': 'primary',
    '木质垃圾': 'success',
    '混合垃圾': 'warning',
    '其他垃圾': 'info'
  }
  return typeMap[type] || 'default'
}

const refreshData = () => {
  ElMessage.success('海漂垃圾数据已刷新')
  updateTime()
}

const showAlertConfig = () => {
  ElMessage.info('预警设置功能开发中...')
}

const exportReport = () => {
  ElMessage.success('海漂垃圾治理报告导出成功')
}

const toggleFullscreen = () => {
  ElMessage.info('全屏模式开发中...')
}

const handlePointClick = (point) => {
  ElMessage.info(`点击了 ${point.location}，垃圾密度 ${point.density} kg/km²`)
}

const handleViewDetail = (row) => {
  ElMessage.info(`查看 ${row.location} 的详细垃圾信息`)
}

const handleDisposePlan = (row) => {
  ElMessage.success(`已为 ${row.location} 创建处置计划`)
}

const addDisposePlan = () => {
  ElMessage.info('添加处置计划功能开发中...')
}

const handleExecutePlan = (plan) => {
  ElMessage.success(`开始执行 ${plan.location} 的处置计划`)
}

const handleEditPlan = (plan) => {
  ElMessage.info('编辑处置计划功能开发中...')
}

const handleCancelPlan = (plan) => {
  ElMessage.success(`已取消 ${plan.location} 的处置计划`)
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

/* 垃圾统计卡片特殊样式 */
.debris-stat {
  background: linear-gradient(135deg, rgba(200, 100, 0, 0.25), rgba(150, 50, 0, 0.35));
}

/* 布局调整 */
.debris-grid {
  display: grid;
  grid-template-columns: 1fr 400px;
  gap: 20px;
  margin-bottom: 20px;
}

/* 地图容器 */
.debris-map-container {
  background: linear-gradient(135deg, #1a1e3a, #1c2444);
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
  color: #ffaa00;
  font-size: 18px;
  font-weight: 600;
}

.map-time {
  color: rgba(200, 150, 100, 0.7);
  font-size: 12px;
  background: rgba(50, 30, 0, 0.5);
  padding: 4px 8px;
  border-radius: 4px;
}

/* 模拟地图 */
.mock-map {
  position: relative;
  height: 300px;
  background: linear-gradient(135deg, rgba(50, 30, 0, 0.3), rgba(30, 20, 0, 0.5));
  border-radius: 8px;
  overflow: hidden;
}

.debris-point {
  position: absolute;
  width: 40px;
  height: 40px;
  border-radius: 50%;
  transform: translate(-50%, -50%);
  cursor: pointer;
  transition: all 0.3s;
  border: 2px solid transparent;
}

.debris-point:hover {
  transform: translate(-50%, -50%) scale(1.3);
  border-color: rgba(255, 255, 255, 0.5);
  z-index: 10;
}

.debris-point.low {
  background: radial-gradient(circle, rgba(0, 255, 136, 0.6), rgba(0, 255, 136, 0.3));
  box-shadow: 0 0 15px rgba(0, 255, 136, 0.4);
}

.debris-point.medium {
  background: radial-gradient(circle, rgba(255, 170, 0, 0.6), rgba(255, 170, 0, 0.3));
  box-shadow: 0 0 15px rgba(255, 170, 0, 0.4);
}

.debris-point.high {
  background: radial-gradient(circle, rgba(255, 100, 100, 0.6), rgba(255, 100, 100, 0.3));
  box-shadow: 0 0 15px rgba(255, 100, 100, 0.4);
}

.debris-point.critical {
  background: radial-gradient(circle, rgba(255, 0, 0, 0.6), rgba(255, 0, 0, 0.3));
  box-shadow: 0 0 15px rgba(255, 0, 0, 0.4);
}

.point-tooltip {
  position: absolute;
  bottom: 100%;
  left: 50%;
  transform: translateX(-50%);
  background: rgba(50, 30, 0, 0.95);
  color: #fff3e0;
  padding: 8px 12px;
  border-radius: 6px;
  font-size: 12px;
  white-space: nowrap;
  opacity: 0;
  transition: opacity 0.3s;
  pointer-events: none;
  border: 1px solid rgba(255, 170, 0, 0.3);
  z-index: 100;
}

.debris-point:hover .point-tooltip {
  opacity: 1;
}

.tooltip-location {
  font-weight: 600;
  color: #ffaa00;
  margin-bottom: 2px;
}

.tooltip-density {
  margin-bottom: 2px;
}

.tooltip-type {
  margin-bottom: 2px;
}

.tooltip-risk {
  font-size: 11px;
  padding: 2px 6px;
  border-radius: 3px;
  display: inline-block;
}

.tooltip-risk.low {
  background: rgba(0, 255, 136, 0.2);
  color: #00ff88;
}

.tooltip-risk.medium {
  background: rgba(255, 170, 0, 0.2);
  color: #ffaa00;
}

.tooltip-risk.high {
  background: rgba(255, 100, 100, 0.2);
  color: #ff6464;
}

.tooltip-risk.critical {
  background: rgba(255, 0, 0, 0.2);
  color: #ff0000;
}

/* 图例样式 */
.map-legend {
  margin-top: 20px;
  padding: 15px;
  background: rgba(50, 30, 0, 0.4);
  border-radius: 8px;
}

.legend-title {
  color: #ffaa00;
  font-size: 14px;
  font-weight: 600;
  margin-bottom: 10px;
}

.legend-items {
  display: flex;
  gap: 20px;
}

.legend-item {
  display: flex;
  align-items: center;
  gap: 8px;
}

.legend-dot {
  width: 16px;
  height: 16px;
  border-radius: 50%;
}

.legend-dot.low {
  background: rgba(0, 255, 136, 0.6);
  box-shadow: 0 0 8px rgba(0, 255, 136, 0.4);
}

.legend-dot.medium {
  background: rgba(255, 170, 0, 0.6);
  box-shadow: 0 0 8px rgba(255, 170, 0, 0.4);
}

.legend-dot.high {
  background: rgba(255, 100, 100, 0.6);
  box-shadow: 0 0 8px rgba(255, 100, 100, 0.4);
}

.legend-dot.critical {
  background: rgba(255, 0, 0, 0.6);
  box-shadow: 0 0 8px rgba(255, 0, 0, 0.4);
}

.legend-text {
  color: rgba(200, 150, 100, 0.8);
  font-size: 12px;
}

/* 表格相关样式 */
.zone-info {
  line-height: 1.4;
}

.zone-name {
  color: #fff3e0;
  font-weight: 500;
}

.zone-owner {
  color: rgba(200, 150, 100, 0.6);
  font-size: 11px;
}

.density-display {
  font-weight: 600;
  padding: 4px 8px;
  border-radius: 4px;
  text-align: center;
}

.density-display.low {
  background: rgba(0, 255, 136, 0.15);
  color: #00ff88;
}

.density-display.medium {
  background: rgba(255, 170, 0, 0.15);
  color: #ffaa00;
}

.density-display.high {
  background: rgba(255, 100, 100, 0.15);
  color: #ff6464;
}

.density-display.critical {
  background: rgba(255, 0, 0, 0.15);
  color: #ff0000;
}

.risk-display {
  font-weight: 600;
  padding: 4px 8px;
  border-radius: 4px;
  text-align: center;
}

.risk-display.low {
  background: rgba(0, 255, 136, 0.15);
  color: #00ff88;
}

.risk-display.medium {
  background: rgba(255, 170, 0, 0.15);
  color: #ffaa00;
}

.risk-display.high {
  background: rgba(255, 100, 100, 0.15);
  color: #ff6464;
}

.risk-display.critical {
  background: rgba(255, 0, 0, 0.15);
  color: #ff0000;
}

.update-time {
  color: rgba(200, 150, 100, 0.8);
  text-align: center;
}

/* 统计摘要 */
.summary-cards {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 15px;
  margin-top: 20px;
}

.summary-card {
  background: rgba(50, 30, 0, 0.4);
  border: 1px solid rgba(255, 170, 0, 0.2);
  border-radius: 8px;
  padding: 15px;
  text-align: center;
}

.summary-title {
  color: rgba(200, 150, 100, 0.8);
  font-size: 12px;
  margin-bottom: 8px;
}

.summary-value {
  color: #ffaa00;
  font-size: 20px;
  font-weight: 700;
}

.summary-value.success {
  color: #00ff88;
}

.summary-value.danger {
  color: #ff0000;
}

.summary-value.medium {
  color: #ffaa00;
}

.summary-value.critical {
  color: #ff0000;
}

/* 趋势图表占位 */
.trend-chart-placeholder {
  background: linear-gradient(135deg, rgba(50, 30, 0, 0.3), rgba(30, 20, 0, 0.5));
  border-radius: 8px;
  padding: 20px;
  height: 150px;
}

.trend-header {
  margin-bottom: 20px;
}

.trend-title {
  color: #fff3e0;
  font-size: 16px;
  font-weight: 600;
}

.trend-subtitle {
  color: rgba(200, 150, 100, 0.7);
  font-size: 12px;
}

.trend-lines {
  height: 60px;
  position: relative;
  margin-bottom: 20px;
}

.trend-line {
  height: 4px;
  border-radius: 2px;
  position: absolute;
  top: 20px;
  transition: width 0.5s ease;
}

.trend-line.current {
  background: linear-gradient(90deg, #ffaa00, #ffcc00);
  box-shadow: 0 0 10px rgba(255, 170, 0, 0.5);
}

.trend-line.average {
  background: linear-gradient(90deg, #00a8e8, #00ffff);
  box-shadow: 0 0 10px rgba(0, 168, 232, 0.5);
  top: 40px;
}

.trend-legend {
  display: flex;
  gap: 20px;
  justify-content: center;
}

.trend-legend .legend-item {
  display: flex;
  align-items: center;
  gap: 8px;
  color: rgba(200, 150, 100, 0.8);
  font-size: 12px;
}

.legend-dot.current {
  background: #ffaa00;
  box-shadow: 0 0 8px #ffaa00;
}

.legend-dot.average {
  background: #00a8e8;
  box-shadow: 0 0 8px #00a8e8;
}

/* 处置计划表格 */
.dispose-table {
  margin-top: 10px;
}

.status-display {
  font-weight: 600;
  padding: 4px 8px;
  border-radius: 4px;
  text-align: center;
}

.status-display.pending {
  background: rgba(0, 168, 232, 0.15);
  color: #00a8e8;
}

.status-display.in_progress {
  background: rgba(255, 170, 0, 0.15);
  color: #ffaa00;
}

.status-display.completed {
  background: rgba(0, 255, 136, 0.15);
  color: #00ff88;
}

.status-display.cancelled {
  background: rgba(255, 77, 79, 0.15);
  color: #ff4d4f;
}

@media (max-width: 1200px) {
  .debris-grid {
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
}
</style>
