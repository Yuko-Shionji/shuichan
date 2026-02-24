<template>
  <div class="density-control-page">
    <div class="page-header">
      <div class="header-left">
        <div class="title-group">
          <h1 class="page-title">
            <span class="title-icon">📊</span>
            养殖密度智能管控系统
          </h1>
          <p class="page-subtitle">空-水-岸多源数据融合 · AI智能决策 · 实时预警管控</p>
        </div>
        <div class="header-stats">
          <div class="stat-item">
            <span class="stat-value">{{ currentTime }}</span>
            <span class="stat-label">系统时间</span>
          </div>
          <div class="stat-divider"></div>
          <div class="stat-item">
            <span class="stat-value online">● 在线</span>
            <span class="stat-label">系统状态</span>
          </div>
        </div>
      </div>
      <div class="header-right">
        <el-button class="action-btn" @click="refreshData" :loading="loading">
          <el-icon><Refresh /></el-icon>
          刷新数据
        </el-button>
        <el-button class="action-btn warning" @click="showAlertConfig">
          <el-icon><Bell /></el-icon>
          报警设置
        </el-button>
        <el-button class="action-btn primary" @click="exportReport">
          <el-icon><Download /></el-icon>
          导出报告
        </el-button>
      </div>
    </div>

    <div class="kpi-section">
      <div class="kpi-grid">
        <div class="kpi-card success">
          <div class="kpi-glow"></div>
          <div class="kpi-icon">
            <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
              <path d="M22 11.08V12a10 10 0 1 1-5.93-9.14"/>
              <polyline points="22,4 12,14.01 9,11.01"/>
            </svg>
          </div>
          <div class="kpi-content">
            <div class="kpi-value">{{ kpiData.complianceRate }}%</div>
            <div class="kpi-label">总体合规率</div>
          </div>
          <div class="kpi-trend positive">
            <span class="trend-icon">↑</span>
            <span>+{{ kpiData.complianceTrend }}%</span>
          </div>
        </div>

        <div class="kpi-card danger">
          <div class="kpi-glow"></div>
          <div class="kpi-icon">
            <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
              <path d="M10.29 3.86L1.82 18a2 2 0 0 0 1.71 3h16.94a2 2 0 0 0 1.71-3L13.71 3.86a2 2 0 0 0-3.42 0z"/>
              <line x1="12" y1="9" x2="12" y2="13"/><line x1="12" y1="17" x2="12.01" y2="17"/>
            </svg>
          </div>
          <div class="kpi-content">
            <div class="kpi-value">{{ kpiData.overflowCount }}</div>
            <div class="kpi-label">密度超标区域</div>
          </div>
          <div class="kpi-trend negative">
            <span class="trend-icon">↑</span>
            <span>+{{ kpiData.overflowTrend }}</span>
          </div>
        </div>

        <div class="kpi-card warning">
          <div class="kpi-glow"></div>
          <div class="kpi-icon">
            <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
              <circle cx="12" cy="12" r="10"/><line x1="12" y1="8" x2="12" y2="12"/><line x1="12" y1="16" x2="12.01" y2="16"/>
            </svg>
          </div>
          <div class="kpi-content">
            <div class="kpi-value">{{ kpiData.warningCount }}</div>
            <div class="kpi-label">预警区域</div>
          </div>
          <div class="kpi-trend neutral">
            <span class="trend-icon">→</span>
            <span>持平</span>
          </div>
        </div>

        <div class="kpi-card">
          <div class="kpi-glow"></div>
          <div class="kpi-icon">
            <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
              <path d="M21 10c0 7-9 13-9 13s-9-6-9-13a9 9 0 0 1 18 0z"/><circle cx="12" cy="10" r="3"/>
            </svg>
          </div>
          <div class="kpi-content">
            <div class="kpi-value">{{ kpiData.monitorPoints }}</div>
            <div class="kpi-label">监控点位</div>
          </div>
          <div class="kpi-trend positive">
            <span class="trend-icon">↑</span>
            <span>+{{ kpiData.newPoints }}新增</span>
          </div>
        </div>

        <div class="kpi-card highlight">
          <div class="kpi-glow"></div>
          <div class="kpi-icon">
            <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
              <circle cx="12" cy="12" r="10"/><polyline points="12,6 12,12 16,14"/>
            </svg>
          </div>
          <div class="kpi-content">
            <div class="kpi-value">{{ kpiData.avgResponseTime }}h</div>
            <div class="kpi-label">平均响应时长</div>
          </div>
          <div class="kpi-trend positive">
            <span class="trend-icon">↓</span>
            <span>效率提升</span>
          </div>
        </div>

        <div class="kpi-card">
          <div class="kpi-glow"></div>
          <div class="kpi-icon">
            <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
              <path d="M12 22s8-4 8-10V5l-8-3-8 3v7c0 6 8 10 8 10z"/>
            </svg>
          </div>
          <div class="kpi-content">
            <div class="kpi-value">{{ kpiData.dataRealtime }}%</div>
            <div class="kpi-label">数据实时率</div>
          </div>
          <div class="kpi-trend positive">
            <span class="trend-icon">↑</span>
            <span>+{{ kpiData.realtimeTrend }}%</span>
          </div>
        </div>
      </div>
    </div>

    <div class="main-content">
      <div class="left-section">
        <div class="map-card">
          <div class="card-header">
            <div class="header-title">
              <span class="title-icon">🗺️</span>
              <h3>养殖密度热力图</h3>
            </div>
            <div class="map-controls">
              <el-select v-model="densityLayer" size="small" @change="switchDensityLayer">
                <el-option label="网箱密度" value="cage" />
                <el-option label="池塘密度" value="pond" />
                <el-option label="总养殖密度" value="total" />
              </el-select>
              <el-button-group size="small">
                <el-button @click="zoomIn">+</el-button>
                <el-button @click="zoomOut">-</el-button>
                <el-button @click="resetMapView">重置</el-button>
              </el-button-group>
            </div>
          </div>
          <div class="card-body">
            <div class="map-wrapper">
              <div class="density-map">
                <div class="map-grid">
                  <div 
                    v-for="cell in heatmapCells" 
                    :key="cell.id"
                    class="density-cell"
                    :class="getDensityClass(cell.density)"
                    :style="getHeatmapStyle(cell)"
                    @click="handleCellClick(cell)"
                    @mouseenter="showCellTooltip(cell, $event)"
                    @mouseleave="hideCellTooltip">
                    <div class="cell-density">{{ cell.density }}%</div>
                  </div>
                </div>
                
                <div class="map-overlay">
                  <div class="overlay-item" v-for="point in monitorPoints" :key="point.id" :style="{ left: point.x + '%', top: point.y + '%' }">
                    <div class="point-marker" :class="point.type" @click="showPointDetail(point)">
                      <span class="marker-icon">{{ getPointIcon(point.type) }}</span>
                    </div>
                  </div>
                </div>
              </div>
              
              <div class="map-legend">
                <div class="legend-title">密度等级</div>
                <div class="legend-bar">
                  <div class="bar-segment normal"></div>
                  <div class="bar-segment warning"></div>
                  <div class="bar-segment danger"></div>
                </div>
                <div class="legend-labels">
                  <span>正常 (0-60%)</span>
                  <span>预警 (60-80%)</span>
                  <span>超标 (80-100%)</span>
                </div>
              </div>
              
              <div class="map-toolbar">
                <el-button size="small" @click="toggleFullscreen">
                  <el-icon><FullScreen /></el-icon>
                </el-button>
              </div>
            </div>
          </div>
        </div>

        <div class="multi-source-card">
          <div class="card-header">
            <div class="header-title">
              <span class="title-icon">📡</span>
              <h3>空-水-岸多源数据融合</h3>
            </div>
            <div class="layer-switches">
              <el-checkbox v-model="showAirData" @change="toggleLayer('air')">空域</el-checkbox>
              <el-checkbox v-model="showWaterData" @change="toggleLayer('water')">水域</el-checkbox>
              <el-checkbox v-model="showShoreData" @change="toggleLayer('shore')">岸线</el-checkbox>
            </div>
          </div>
          <div class="card-body">
            <div class="multi-source-grid">
              <div class="source-section air" v-show="showAirData">
                <div class="section-header">
                  <span class="section-icon">🚁</span>
                  <span class="section-title">空域监测</span>
                </div>
                <div class="source-items">
                  <div class="source-item" v-for="item in airData" :key="item.id">
                    <div class="item-label">{{ item.label }}</div>
                    <div class="item-value" :class="item.status">{{ item.value }}</div>
                  </div>
                </div>
              </div>
              
              <div class="source-section water" v-show="showWaterData">
                <div class="section-header">
                  <span class="section-icon">🚢</span>
                  <span class="section-title">水域监测</span>
                </div>
                <div class="source-items">
                  <div class="source-item" v-for="item in waterData" :key="item.id">
                    <div class="item-label">{{ item.label }}</div>
                    <div class="item-value" :class="item.status">{{ item.value }}</div>
                  </div>
                </div>
              </div>
              
              <div class="source-section shore" v-show="showShoreData">
                <div class="section-header">
                  <span class="section-icon">🏢</span>
                  <span class="section-title">岸线监测</span>
                </div>
                <div class="source-items">
                  <div class="source-item" v-for="item in shoreData" :key="item.id">
                    <div class="item-label">{{ item.label }}</div>
                    <div class="item-value" :class="item.status">{{ item.value }}</div>
                  </div>
                </div>
              </div>
            </div>
          </div>
        </div>
      </div>

      <div class="right-section">
        <div class="ai-suggestion-card">
          <div class="card-header">
            <div class="header-title">
              <span class="title-icon">🤖</span>
              <h3>AI密度优化建议</h3>
            </div>
            <el-tag type="success" effect="dark" size="small">智能推荐</el-tag>
          </div>
          <div class="card-body">
            <div class="suggestion-list">
              <div 
                class="suggestion-item" 
                v-for="(suggestion, index) in aiSuggestions" 
                :key="index"
                :class="suggestion.priority">
                <div class="suggestion-header">
                  <div class="priority-badge">{{ getPriorityText(suggestion.priority) }}</div>
                  <div class="suggestion-type">{{ suggestion.type }}</div>
                </div>
                <div class="suggestion-content">
                  <div class="suggestion-title">{{ suggestion.title }}</div>
                  <div class="suggestion-desc">{{ suggestion.description }}</div>
                  <div class="suggestion-target" v-if="suggestion.target">
                    <span class="target-label">目标区域:</span>
                    <span class="target-value">{{ suggestion.target }}</span>
                  </div>
                </div>
                <div class="suggestion-actions">
                  <el-button type="primary" size="small" @click="applySuggestion(suggestion)">
                    立即执行
                  </el-button>
                  <el-button size="small" @click="viewSuggestionDetail(suggestion)">
                    查看详情
                  </el-button>
                </div>
              </div>
            </div>
          </div>
        </div>

        <div class="overflow-list-card">
          <div class="card-header">
            <div class="header-title">
              <span class="title-icon">⚠️</span>
              <h3>密度超标区域列表</h3>
              <span class="record-count">共{{ overflowData.length }}条</span>
            </div>
            <div class="filter-controls">
              <el-select v-model="statusFilter" size="small" placeholder="状态筛选" style="width: 100px;">
                <el-option label="全部" value="all" />
                <el-option label="超标" value="danger" />
                <el-option label="预警" value="warning" />
              </el-select>
              <el-select v-model="speciesFilter" size="small" placeholder="品种筛选" style="width: 100px;">
                <el-option label="全部品种" value="all" />
                <el-option label="生鱼" value="snakehead" />
                <el-option label="罗虾" value="shrimp" />
                <el-option label="大黄鱼" value="yellowtail" />
                <el-option label="石斑鱼" value="grouper" />
              </el-select>
            </div>
          </div>
          <div class="card-body">
            <div class="overflow-list">
              <div 
                class="overflow-item" 
                v-for="item in filteredOverflowData" 
                :key="item.id"
                :class="{ 'selected': selectedArea === item.id, [item.status]: true }"
                @click="selectOverflowArea(item)">
                <div class="item-status-bar" :class="item.status"></div>
                <div class="item-content">
                  <div class="item-header">
                    <div class="area-name">{{ item.zone }}</div>
                    <el-tag :type="getStatusTagType(item.status)" size="small" effect="dark">
                      {{ getStatusText(item.status) }}
                    </el-tag>
                  </div>
                  
                  <div class="density-progress">
                    <div class="progress-header">
                      <span class="current-density">当前密度: {{ item.density }}%</span>
                      <span class="limit-density">标准限值: {{ item.limit }}%</span>
                    </div>
                    <div class="progress-bar">
                      <div class="progress-fill" :style="{ width: item.density + '%' }" :class="item.status"></div>
                      <div class="progress-limit" :style="{ left: item.limit + '%' }"></div>
                    </div>
                    <div class="progress-info">
                      <span class="exceed-amount" :class="item.status">
                        超标 +{{ item.exceed }}%
                      </span>
                      <span class="duration">持续{{ item.duration }}</span>
                    </div>
                  </div>
                  
                  <div class="item-meta">
                    <div class="meta-item">
                      <span class="meta-label">养殖品种:</span>
                      <span class="meta-value">{{ item.species }}</span>
                    </div>
                    <div class="meta-item">
                      <span class="meta-label">养殖类型:</span>
                      <span class="meta-value">{{ item.type }}</span>
                    </div>
                  </div>
                  
                  <div class="item-actions">
                    <el-button type="primary" size="small" @click.stop="viewAreaDetail(item)">
                      <el-icon><View /></el-icon>
                      详情
                    </el-button>
                    <el-button type="warning" size="small" @click.stop="sendNotice(item)">
                      <el-icon><Bell /></el-icon>
                      通知
                    </el-button>
                    <el-button type="success" size="small" @click.stop="optimizeDensity(item)">
                      <el-icon><MagicStick /></el-icon>
                      优化
                    </el-button>
                  </div>
                </div>
              </div>
            </div>
          </div>
        </div>

        <div class="trend-chart-card">
          <div class="card-header">
            <div class="header-title">
              <span class="title-icon">📈</span>
              <h3>密度变化趋势图</h3>
            </div>
            <div class="chart-controls">
              <el-select v-model="trendBase" size="small" style="width: 120px;">
                <el-option label="恒兴南沙基地" value="hengxing_nansha" />
                <el-option label="太二佛山基地" value="taier_foshan" />
                <el-option label="恒兴番禺基地" value="hengxing_panyu" />
              </el-select>
              <el-select v-model="trendPeriod" size="small" style="width: 100px;">
                <el-option label="近7天" value="7" />
                <el-option label="近30天" value="30" />
                <el-option label="近90天" value="90" />
              </el-select>
            </div>
          </div>
          <div class="card-body">
            <div ref="trendChartRef" class="trend-chart"></div>
            <div class="chart-legend">
              <div class="legend-item">
                <span class="legend-line current"></span>
                <span>当前密度</span>
              </div>
              <div class="legend-item">
                <span class="legend-line optimal"></span>
                <span>最优密度</span>
              </div>
              <div class="legend-item">
                <span class="legend-line limit"></span>
                <span>标准限值</span>
              </div>
            </div>
          </div>
        </div>
      </div>
    </div>

    <div class="threshold-config-section">
      <div class="config-header">
        <div class="header-title">
          <span class="title-icon">⚙️</span>
          <h3>按品种差异化阈值配置</h3>
        </div>
        <el-button type="primary" size="small" @click="saveThresholdConfig">
          <el-icon><Check /></el-icon>
          保存配置
        </el-button>
      </div>
      <div class="config-grid">
        <div class="species-config" v-for="config in speciesThresholds" :key="config.id">
          <div class="species-header">
            <span class="species-icon">{{ config.icon }}</span>
            <span class="species-name">{{ config.name }}</span>
          </div>
          <div class="threshold-inputs">
            <div class="input-group">
              <label>预警阈值 (%)</label>
              <el-input-number v-model="config.warningThreshold" :min="0" :max="100" size="small" />
            </div>
            <div class="input-group">
              <label>超标阈值 (%)</label>
              <el-input-number v-model="config.overflowThreshold" :min="0" :max="100" size="small" />
            </div>
            <div class="input-group">
              <label>最优密度 (%)</label>
              <el-input-number v-model="config.optimalDensity" :min="0" :max="100" size="small" />
            </div>
          </div>
        </div>
      </div>
    </div>

    <el-dialog 
      v-model="showDetailDialog" 
      :title="detailData.title" 
      width="700px"
      class="detail-dialog"
      destroy-on-close>
      <div class="detail-content" v-if="detailData">
        <div class="detail-section">
          <div class="section-title">基本信息</div>
          <div class="info-grid">
            <div class="info-item">
              <span class="info-label">区域名称</span>
              <span class="info-value">{{ detailData.zone }}</span>
            </div>
            <div class="info-item">
              <span class="info-label">当前密度</span>
              <span class="info-value" :class="detailData.status">{{ detailData.density }}%</span>
            </div>
            <div class="info-item">
              <span class="info-label">标准限值</span>
              <span class="info-value">{{ detailData.limit }}%</span>
            </div>
            <div class="info-item">
              <span class="info-label">超标幅度</span>
              <span class="info-value danger">+{{ detailData.exceed }}%</span>
            </div>
          </div>
        </div>
        
        <div class="detail-section">
          <div class="section-title">养殖信息</div>
          <div class="info-grid">
            <div class="info-item">
              <span class="info-label">养殖品种</span>
              <span class="info-value">{{ detailData.species }}</span>
            </div>
            <div class="info-item">
              <span class="info-label">养殖类型</span>
              <span class="info-value">{{ detailData.type }}</span>
            </div>
            <div class="info-item">
              <span class="info-label">养殖面积</span>
              <span class="info-value">{{ detailData.area }}亩</span>
            </div>
            <div class="info-item">
              <span class="info-label">持续时长</span>
              <span class="info-value">{{ detailData.duration }}</span>
            </div>
          </div>
        </div>
        
        <div class="detail-section">
          <div class="section-title">环境数据</div>
          <div class="env-data">
            <div class="env-item" v-for="env in detailData.environment" :key="env.label">
              <span class="env-label">{{ env.label }}</span>
              <span class="env-value" :class="env.status">{{ env.value }}</span>
            </div>
          </div>
        </div>
        
        <div class="detail-section">
          <div class="section-title">AI优化建议</div>
          <div class="ai-advice">
            <div class="advice-item" v-for="(advice, index) in detailData.advices" :key="index">
              <span class="advice-number">{{ index + 1 }}</span>
              <span class="advice-text">{{ advice }}</span>
            </div>
          </div>
        </div>
      </div>
      <template #footer>
        <el-button @click="showDetailDialog = false">关闭</el-button>
        <el-button type="primary" @click="applyOptimization">应用优化方案</el-button>
      </template>
    </el-dialog>

    <div class="cell-tooltip" v-show="tooltipVisible" :style="tooltipStyle">
      <div class="tooltip-title">{{ tooltipData.location }}</div>
      <div class="tooltip-row">
        <span class="tooltip-label">当前密度:</span>
        <span class="tooltip-value" :class="getDensityClass(tooltipData.density)">{{ tooltipData.density }}%</span>
      </div>
      <div class="tooltip-row">
        <span class="tooltip-label">状态:</span>
        <span class="tooltip-status" :class="getDensityClass(tooltipData.density)">{{ getDensityStatus(tooltipData.density) }}</span>
      </div>
      <div class="tooltip-hint">点击查看详情</div>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted, onUnmounted, nextTick } from 'vue'
import { 
  Refresh, Bell, Download, FullScreen, View, MagicStick, Check 
} from '@element-plus/icons-vue'
import { ElMessage } from 'element-plus'
import * as echarts from 'echarts'

const loading = ref(false)
const currentTime = ref('')
const densityLayer = ref('cage')
const selectedArea = ref(null)
const statusFilter = ref('all')
const speciesFilter = ref('all')
const trendBase = ref('hengxing_nansha')
const trendPeriod = ref('30')
const showDetailDialog = ref(false)
const detailData = ref({})
const trendChartRef = ref(null)
let trendChart = null

const showAirData = ref(true)
const showWaterData = ref(true)
const showShoreData = ref(true)

const tooltipVisible = ref(false)
const tooltipStyle = ref({})
const tooltipData = ref({})

const kpiData = reactive({
  complianceRate: 85.6,
  complianceTrend: 3.2,
  overflowCount: 6,
  overflowTrend: 2,
  warningCount: 4,
  monitorPoints: 128,
  newPoints: 5,
  avgResponseTime: 2.5,
  dataRealtime: 98.5,
  realtimeTrend: 1.2
})

const heatmapCells = reactive([
  { id: 1, location: '恒兴南沙养殖基地-生鱼区', density: 45, x: 15, y: 20 },
  { id: 2, location: '恒兴南沙养殖基地-罗虾区', density: 72, x: 35, y: 25 },
  { id: 3, location: '恒兴番禺养殖基地', density: 88, x: 60, y: 40 },
  { id: 4, location: '太二河源东源工厂化基地', density: 65, x: 45, y: 60 },
  { id: 5, location: '太二佛山土塘养殖基地', density: 92, x: 75, y: 30 },
  { id: 6, location: '太二河源西源工厂化基地', density: 38, x: 85, y: 50 },
  { id: 7, location: '恒兴阳江养殖基地', density: 55, x: 25, y: 70 },
  { id: 8, location: '恒兴湛江养殖基地', density: 78, x: 55, y: 75 },
  { id: 9, location: '恒兴南沙养殖基地-生鱼区B', density: 52, x: 20, y: 35 },
  { id: 10, location: '恒兴南沙养殖基地-罗虾区B', density: 68, x: 40, y: 45 },
  { id: 11, location: '太二佛山养殖基地-扩建区', density: 85, x: 70, y: 55 },
  { id: 12, location: '恒兴珠海养殖基地', density: 48, x: 30, y: 80 }
])

const monitorPoints = reactive([
  { id: 1, type: 'drone', x: 20, y: 30, name: '无人机-01' },
  { id: 2, type: 'ship', x: 50, y: 45, name: '无人船-01' },
  { id: 3, type: 'sensor', x: 70, y: 60, name: '传感器-01' },
  { id: 4, type: 'drone', x: 80, y: 25, name: '无人机-02' },
  { id: 5, type: 'sensor', x: 35, y: 70, name: '传感器-02' }
])

const airData = reactive([
  { id: 1, label: '无人机数量', value: '3架', status: 'normal' },
  { id: 2, label: '巡航覆盖', value: '95%', status: 'success' },
  { id: 3, label: '影像更新', value: '实时', status: 'success' },
  { id: 4, label: '识别准确率', value: '96.5%', status: 'success' }
])

const waterData = reactive([
  { id: 1, label: '无人船数量', value: '2艘', status: 'normal' },
  { id: 2, label: '水质监测点', value: '15个', status: 'normal' },
  { id: 3, label: '溶解氧', value: '7.2mg/L', status: 'success' },
  { id: 4, label: '水温', value: '26.5℃', status: 'normal' }
])

const shoreData = reactive([
  { id: 1, label: '岸基传感器', value: '8个', status: 'normal' },
  { id: 2, label: '摄像头', value: '12个', status: 'normal' },
  { id: 3, label: '气象站', value: '2个', status: 'success' },
  { id: 4, label: '数据传输率', value: '99.2%', status: 'success' }
])

const aiSuggestions = reactive([
  {
    priority: 'high',
    type: '分苗建议',
    title: '太二佛山土塘养殖基地急需分苗',
    description: '当前密度92%，超过标准限值22%，建议立即进行分苗操作，将部分鱼苗转移至恒兴南沙基地空闲区域。',
    target: '太二佛山土塘养殖基地'
  },
  {
    priority: 'high',
    type: '转场建议',
    title: '恒兴番禺养殖基地建议转场',
    description: '该区域连续7天密度超标，结合水质监测数据，建议将部分养殖品种转场至恒兴阳江基地。',
    target: '恒兴番禺养殖基地'
  },
  {
    priority: 'medium',
    type: '布局优化',
    title: '恒兴南沙基地布局优化建议',
    description: '罗虾区密度72%接近预警线，建议调整养殖布局，将部分罗虾转移至生鱼区B区空闲塘口。',
    target: '恒兴南沙养殖基地'
  },
  {
    priority: 'low',
    type: '预防措施',
    title: '恒兴湛江基地预防性调整',
    description: '当前密度78%处于预警区间，建议提前规划分苗方案，避免后续超标风险。',
    target: '恒兴湛江养殖基地'
  }
])

const overflowData = reactive([
  { 
    id: 1, zone: '太二佛山土塘养殖基地', density: 92, limit: 70, exceed: 22, 
    species: '生鱼', type: '池塘养殖', duration: '5天', status: 'danger',
    area: 200, environment: [
      { label: '水温', value: '28.5℃', status: 'warning' },
      { label: '溶解氧', value: '5.8mg/L', status: 'danger' },
      { label: 'pH值', value: '7.2', status: 'normal' },
      { label: '氨氮', value: '0.3mg/L', status: 'warning' }
    ],
    advices: ['立即启动增氧设备，提高溶解氧含量', '安排分苗作业，将密度降至70%以下', '加强水质监测频率，每日至少3次']
  },
  { 
    id: 2, zone: '恒兴番禺养殖基地', density: 88, limit: 60, exceed: 28, 
    species: '罗虾', type: '网箱养殖', duration: '3天', status: 'danger',
    area: 150, environment: [
      { label: '水温', value: '27.2℃', status: 'normal' },
      { label: '溶解氧', value: '6.5mg/L', status: 'normal' },
      { label: 'pH值', value: '7.5', status: 'normal' },
      { label: '氨氮', value: '0.2mg/L', status: 'normal' }
    ],
    advices: ['联系恒兴阳江基地准备接收转场虾苗', '安排运输车辆，预计转移30%存塘量', '转场前做好虾苗健康检查']
  },
  { 
    id: 3, zone: '恒兴南沙养殖基地-罗虾区', density: 85, limit: 65, exceed: 20, 
    species: '罗虾', type: '池塘养殖', duration: '2天', status: 'danger',
    area: 200, environment: [
      { label: '水温', value: '26.8℃', status: 'success' },
      { label: '溶解氧', value: '7.0mg/L', status: 'success' },
      { label: 'pH值', value: '7.3', status: 'normal' },
      { label: '氨氮', value: '0.15mg/L', status: 'success' }
    ],
    advices: ['将部分罗虾转移至生鱼区B区空闲塘口', '优化投喂策略，减少饵料浪费', '加强日常巡塘，观察虾苗生长状态']
  },
  { 
    id: 4, zone: '恒兴湛江养殖基地', density: 78, limit: 60, exceed: 18, 
    species: '生鱼', type: '网箱养殖', duration: '1天', status: 'warning',
    area: 180, environment: [
      { label: '水温', value: '27.5℃', status: 'normal' },
      { label: '溶解氧', value: '6.8mg/L', status: 'normal' },
      { label: 'pH值', value: '7.4', status: 'normal' },
      { label: '氨氮', value: '0.18mg/L', status: 'normal' }
    ],
    advices: ['提前规划分苗方案', '联系周边基地协调空闲塘口', '准备分苗所需设备和人员']
  },
  { 
    id: 5, zone: '太二河源东源工厂化基地', density: 95, limit: 70, exceed: 25, 
    species: '生鱼', type: '工厂化养殖', duration: '7天', status: 'danger',
    area: 100, environment: [
      { label: '水温', value: '26.0℃', status: 'success' },
      { label: '溶解氧', value: '7.5mg/L', status: 'success' },
      { label: 'pH值', value: '7.1', status: 'normal' },
      { label: '氨氮', value: '0.1mg/L', status: 'success' }
    ],
    advices: ['紧急启动分苗预案', '优先转移至太二河源西源基地', '加强循环水系统维护']
  },
  { 
    id: 6, zone: '恒兴阳江养殖基地', density: 82, limit: 65, exceed: 17, 
    species: '大黄鱼', type: '网箱养殖', duration: '4天', status: 'warning',
    area: 160, environment: [
      { label: '水温', value: '25.5℃', status: 'success' },
      { label: '溶解氧', value: '7.2mg/L', status: 'success' },
      { label: 'pH值', value: '7.6', status: 'normal' },
      { label: '氨氮', value: '0.12mg/L', status: 'success' }
    ],
    advices: ['规划分苗时间表', '评估周边海域养殖容量', '准备分苗所需网箱']
  }
])

const speciesThresholds = reactive([
  { id: 1, name: '生鱼', icon: '🐟', warningThreshold: 60, overflowThreshold: 70, optimalDensity: 50 },
  { id: 2, name: '罗虾', icon: '🦐', warningThreshold: 65, overflowThreshold: 75, optimalDensity: 55 },
  { id: 3, name: '大黄鱼', icon: '🐠', warningThreshold: 55, overflowThreshold: 65, optimalDensity: 45 },
  { id: 4, name: '石斑鱼', icon: '🐡', warningThreshold: 50, overflowThreshold: 60, optimalDensity: 40 }
])

const filteredOverflowData = computed(() => {
  let data = overflowData
  if (statusFilter.value !== 'all') {
    data = data.filter(item => item.status === statusFilter.value)
  }
  if (speciesFilter.value !== 'all') {
    const speciesMap = {
      'snakehead': '生鱼',
      'shrimp': '罗虾',
      'yellowtail': '大黄鱼',
      'grouper': '石斑鱼'
    }
    data = data.filter(item => item.species === speciesMap[speciesFilter.value])
  }
  return data
})

const getHeatmapStyle = (cell) => ({
  left: `${cell.x}%`,
  top: `${cell.y}%`
})

const getDensityClass = (density) => {
  if (density >= 80) return 'danger'
  if (density >= 60) return 'warning'
  return 'normal'
}

const getDensityStatus = (density) => {
  if (density >= 80) return '超标'
  if (density >= 60) return '预警'
  return '正常'
}

const getPointIcon = (type) => {
  const icons = { drone: '🚁', ship: '🚢', sensor: '📡' }
  return icons[type] || '📍'
}

const getPriorityText = (priority) => {
  const texts = { high: '紧急', medium: '重要', low: '建议' }
  return texts[priority] || '建议'
}

const getStatusTagType = (status) => {
  const types = { danger: 'danger', warning: 'warning', normal: 'success' }
  return types[status] || 'info'
}

const getStatusText = (status) => {
  const texts = { danger: '超标', warning: '预警', normal: '正常' }
  return texts[status] || '未知'
}

const updateTime = () => {
  const now = new Date()
  currentTime.value = now.toLocaleString('zh-CN', {
    year: 'numeric', month: '2-digit', day: '2-digit',
    hour: '2-digit', minute: '2-digit', second: '2-digit'
  })
}

const refreshData = () => {
  loading.value = true
  setTimeout(() => {
    loading.value = false
    ElMessage.success('数据刷新成功')
    updateTime()
  }, 1000)
}

const showAlertConfig = () => {
  ElMessage.info('报警设置功能开发中...')
}

const exportReport = () => {
  ElMessage.success('密度管控报告导出成功')
}

const switchDensityLayer = () => {
  ElMessage.success(`已切换至${densityLayer.value === 'cage' ? '网箱' : densityLayer.value === 'pond' ? '池塘' : '总养殖'}密度视图`)
}

const zoomIn = () => ElMessage.info('地图放大')
const zoomOut = () => ElMessage.info('地图缩小')
const resetMapView = () => ElMessage.info('地图视图已重置')
const toggleFullscreen = () => ElMessage.info('全屏模式')

const toggleLayer = (layer) => {
  const layerNames = { air: '空域', water: '水域', shore: '岸线' }
  ElMessage.success(`${layerNames[layer]}数据图层已${eval(`show${layer.charAt(0).toUpperCase() + layer.slice(1)}Data`).value ? '显示' : '隐藏'}`)
}

const handleCellClick = (cell) => {
  const overflowItem = overflowData.find(item => item.zone.includes(cell.location.split('-')[0]))
  if (overflowItem) {
    selectOverflowArea(overflowItem)
  }
  ElMessage.info(`已选中 ${cell.location}，密度 ${cell.density}%`)
}

const showCellTooltip = (cell, event) => {
  tooltipData.value = cell
  tooltipVisible.value = true
  tooltipStyle.value = {
    left: event.pageX + 10 + 'px',
    top: event.pageY + 10 + 'px'
  }
}

const hideCellTooltip = () => {
  tooltipVisible.value = false
}

const selectOverflowArea = (item) => {
  selectedArea.value = item.id
  const cell = heatmapCells.find(c => item.zone.includes(c.location.split('-')[0]))
  if (cell) {
    ElMessage.success(`已定位到热力图区域: ${cell.location}`)
  }
}

const viewAreaDetail = (item) => {
  detailData.value = {
    title: `${item.zone} - 密度详情`,
    ...item
  }
  showDetailDialog.value = true
}

const sendNotice = (item) => {
  ElMessage.success(`已向 ${item.zone} 发送密度超标通知`)
}

const optimizeDensity = (item) => {
  viewAreaDetail(item)
}

const applySuggestion = (suggestion) => {
  ElMessage.success(`正在执行: ${suggestion.title}`)
}

const viewSuggestionDetail = (suggestion) => {
  ElMessage.info(`查看建议详情: ${suggestion.title}`)
}

const saveThresholdConfig = () => {
  ElMessage.success('品种阈值配置已保存')
}

const applyOptimization = () => {
  ElMessage.success('优化方案已应用')
  showDetailDialog.value = false
}

const initTrendChart = () => {
  if (!trendChartRef.value) return
  
  if (trendChart) {
    trendChart.dispose()
  }
  
  trendChart = echarts.init(trendChartRef.value)
  
  const dates = []
  const currentDensity = []
  const optimalDensity = []
  const limitDensity = []
  
  const now = new Date()
  const days = parseInt(trendPeriod.value)
  
  for (let i = days - 1; i >= 0; i--) {
    const date = new Date(now)
    date.setDate(date.getDate() - i)
    dates.push(`${date.getMonth() + 1}/${date.getDate()}`)
    
    const base = 70 + Math.random() * 20
    currentDensity.push(Math.round(base + Math.sin(i * 0.5) * 10))
    optimalDensity.push(55)
    limitDensity.push(70)
  }
  
  const option = {
    tooltip: {
      trigger: 'axis',
      backgroundColor: 'rgba(0, 0, 0, 0.8)',
      borderColor: '#333',
      textStyle: { color: '#fff' }
    },
    grid: {
      left: '3%', right: '4%', bottom: '3%', top: '10%',
      containLabel: true
    },
    xAxis: {
      type: 'category',
      boundaryGap: false,
      data: dates,
      axisLine: { lineStyle: { color: '#3a3a4a' } },
      axisLabel: { color: '#8a8a9a' }
    },
    yAxis: {
      type: 'value',
      min: 0, max: 100,
      axisLine: { lineStyle: { color: '#3a3a4a' } },
      axisLabel: { color: '#8a8a9a', formatter: '{value}%' },
      splitLine: { lineStyle: { color: '#2a2a3a' } }
    },
    series: [
      {
        name: '当前密度',
        type: 'line',
        smooth: true,
        data: currentDensity,
        lineStyle: { color: '#409eff', width: 3 },
        areaStyle: {
          color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
            { offset: 0, color: 'rgba(64, 158, 255, 0.3)' },
            { offset: 1, color: 'rgba(64, 158, 255, 0.05)' }
          ])
        },
        itemStyle: { color: '#409eff' }
      },
      {
        name: '最优密度',
        type: 'line',
        smooth: true,
        data: optimalDensity,
        lineStyle: { color: '#67c23a', width: 2, type: 'dashed' },
        itemStyle: { color: '#67c23a' }
      },
      {
        name: '标准限值',
        type: 'line',
        smooth: true,
        data: limitDensity,
        lineStyle: { color: '#f56c6c', width: 2, type: 'dotted' },
        itemStyle: { color: '#f56c6c' }
      }
    ]
  }
  
  trendChart.setOption(option)
}

let timer
onMounted(() => {
  updateTime()
  timer = setInterval(updateTime, 5000)
  nextTick(() => {
    initTrendChart()
  })
})

onUnmounted(() => {
  if (timer) clearInterval(timer)
  if (trendChart) trendChart.dispose()
})
</script>

<style scoped>
.density-control-page {
  min-height: 100vh;
  background: linear-gradient(135deg, #0a0e17 0%, #1a1f2e 50%, #0d1117 100%);
  padding: 20px;
  position: relative;
}

.page-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 20px 24px;
  background: linear-gradient(135deg, rgba(26, 31, 46, 0.9) 0%, rgba(13, 17, 23, 0.95) 100%);
  border-radius: 16px;
  border: 1px solid rgba(64, 158, 255, 0.2);
  margin-bottom: 20px;
  backdrop-filter: blur(10px);
}

.header-left {
  display: flex;
  align-items: center;
  gap: 30px;
}

.title-group {
  display: flex;
  flex-direction: column;
  gap: 6px;
}

.page-title {
  font-size: 24px;
  font-weight: 600;
  color: #fff;
  margin: 0;
  display: flex;
  align-items: center;
  gap: 10px;
}

.title-icon {
  font-size: 28px;
}

.page-subtitle {
  font-size: 13px;
  color: #8a8a9a;
  margin: 0;
}

.header-stats {
  display: flex;
  align-items: center;
  gap: 20px;
  padding: 12px 20px;
  background: rgba(0, 0, 0, 0.3);
  border-radius: 10px;
  border: 1px solid rgba(255, 255, 255, 0.05);
}

.stat-item {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 4px;
}

.stat-value {
  font-size: 16px;
  font-weight: 600;
  color: #fff;
}

.stat-value.online {
  color: #67c23a;
}

.stat-label {
  font-size: 11px;
  color: #6a6a7a;
}

.stat-divider {
  width: 1px;
  height: 30px;
  background: rgba(255, 255, 255, 0.1);
}

.header-right {
  display: flex;
  gap: 12px;
}

.action-btn {
  background: rgba(64, 158, 255, 0.1);
  border: 1px solid rgba(64, 158, 255, 0.3);
  color: #409eff;
  border-radius: 8px;
  padding: 10px 18px;
  font-weight: 500;
  transition: all 0.3s ease;
}

.action-btn:hover {
  background: rgba(64, 158, 255, 0.2);
  border-color: #409eff;
  transform: translateY(-2px);
}

.action-btn.primary {
  background: linear-gradient(135deg, #409eff 0%, #3375b9 100%);
  border: none;
  color: #fff;
}

.action-btn.warning {
  background: rgba(230, 162, 60, 0.1);
  border-color: rgba(230, 162, 60, 0.3);
  color: #e6a23c;
}

.kpi-section {
  margin-bottom: 20px;
}

.kpi-grid {
  display: grid;
  grid-template-columns: repeat(6, 1fr);
  gap: 16px;
}

.kpi-card {
  position: relative;
  padding: 20px;
  background: linear-gradient(135deg, rgba(26, 31, 46, 0.8) 0%, rgba(13, 17, 23, 0.9) 100%);
  border-radius: 12px;
  border: 1px solid rgba(255, 255, 255, 0.05);
  overflow: hidden;
  transition: all 0.3s ease;
}

.kpi-card:hover {
  transform: translateY(-4px);
  border-color: rgba(64, 158, 255, 0.3);
}

.kpi-card.success { border-left: 3px solid #67c23a; }
.kpi-card.danger { border-left: 3px solid #f56c6c; }
.kpi-card.warning { border-left: 3px solid #e6a23c; }
.kpi-card.highlight { border-left: 3px solid #409eff; }

.kpi-glow {
  position: absolute;
  top: -50%;
  right: -50%;
  width: 100%;
  height: 100%;
  background: radial-gradient(circle, rgba(64, 158, 255, 0.1) 0%, transparent 70%);
  pointer-events: none;
}

.kpi-icon {
  width: 40px;
  height: 40px;
  margin-bottom: 12px;
}

.kpi-icon svg {
  width: 100%;
  height: 100%;
  stroke: #409eff;
}

.kpi-card.success .kpi-icon svg { stroke: #67c23a; }
.kpi-card.danger .kpi-icon svg { stroke: #f56c6c; }
.kpi-card.warning .kpi-icon svg { stroke: #e6a23c; }

.kpi-content {
  margin-bottom: 8px;
}

.kpi-value {
  font-size: 28px;
  font-weight: 700;
  color: #fff;
  line-height: 1.2;
}

.kpi-label {
  font-size: 12px;
  color: #8a8a9a;
  margin-top: 4px;
}

.kpi-trend {
  display: flex;
  align-items: center;
  gap: 4px;
  font-size: 12px;
  padding: 4px 8px;
  border-radius: 4px;
  width: fit-content;
}

.kpi-trend.positive {
  background: rgba(103, 194, 58, 0.1);
  color: #67c23a;
}

.kpi-trend.negative {
  background: rgba(245, 108, 108, 0.1);
  color: #f56c6c;
}

.kpi-trend.neutral {
  background: rgba(144, 147, 153, 0.1);
  color: #909399;
}

.main-content {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 20px;
  margin-bottom: 20px;
}

.left-section, .right-section {
  display: flex;
  flex-direction: column;
  gap: 20px;
}

.map-card, .multi-source-card, .ai-suggestion-card, .overflow-list-card, .trend-chart-card {
  background: linear-gradient(135deg, rgba(26, 31, 46, 0.9) 0%, rgba(13, 17, 23, 0.95) 100%);
  border-radius: 16px;
  border: 1px solid rgba(64, 158, 255, 0.15);
  overflow: hidden;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 16px 20px;
  background: rgba(0, 0, 0, 0.2);
  border-bottom: 1px solid rgba(255, 255, 255, 0.05);
}

.header-title {
  display: flex;
  align-items: center;
  gap: 10px;
}

.header-title h3 {
  font-size: 16px;
  font-weight: 600;
  color: #fff;
  margin: 0;
}

.title-icon {
  font-size: 20px;
}

.map-controls {
  display: flex;
  gap: 12px;
  align-items: center;
}

.card-body {
  padding: 20px;
}

.map-wrapper {
  position: relative;
  height: 350px;
  background: linear-gradient(135deg, #0d1117 0%, #161b22 100%);
  border-radius: 12px;
  overflow: hidden;
}

.density-map {
  position: relative;
  width: 100%;
  height: 100%;
}

.map-grid {
  position: absolute;
  top: 0;
  left: 0;
  width: 100%;
  height: 100%;
}

.density-cell {
  position: absolute;
  width: 60px;
  height: 60px;
  border-radius: 8px;
  display: flex;
  align-items: center;
  justify-content: center;
  cursor: pointer;
  transition: all 0.3s ease;
  transform: translate(-50%, -50%);
}

.density-cell.normal {
  background: rgba(103, 194, 58, 0.3);
  border: 2px solid rgba(103, 194, 58, 0.5);
}

.density-cell.warning {
  background: rgba(230, 162, 60, 0.3);
  border: 2px solid rgba(230, 162, 60, 0.5);
}

.density-cell.danger {
  background: rgba(245, 108, 108, 0.3);
  border: 2px solid rgba(245, 108, 108, 0.5);
  animation: pulse 2s infinite;
}

@keyframes pulse {
  0%, 100% { box-shadow: 0 0 0 0 rgba(245, 108, 108, 0.4); }
  50% { box-shadow: 0 0 0 10px rgba(245, 108, 108, 0); }
}

.density-cell:hover {
  transform: translate(-50%, -50%) scale(1.1);
  z-index: 10;
}

.cell-density {
  font-size: 14px;
  font-weight: 600;
  color: #fff;
}

.map-overlay {
  position: absolute;
  top: 0;
  left: 0;
  width: 100%;
  height: 100%;
  pointer-events: none;
}

.overlay-item {
  position: absolute;
  pointer-events: auto;
}

.point-marker {
  width: 32px;
  height: 32px;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  cursor: pointer;
  transition: all 0.3s ease;
}

.point-marker.drone {
  background: rgba(64, 158, 255, 0.8);
  box-shadow: 0 0 15px rgba(64, 158, 255, 0.5);
}

.point-marker.ship {
  background: rgba(103, 194, 58, 0.8);
  box-shadow: 0 0 15px rgba(103, 194, 58, 0.5);
}

.point-marker.sensor {
  background: rgba(230, 162, 60, 0.8);
  box-shadow: 0 0 15px rgba(230, 162, 60, 0.5);
}

.marker-icon {
  font-size: 16px;
}

.map-legend {
  position: absolute;
  bottom: 20px;
  left: 20px;
  background: rgba(0, 0, 0, 0.8);
  padding: 12px 16px;
  border-radius: 8px;
  border: 1px solid rgba(255, 255, 255, 0.1);
}

.legend-title {
  font-size: 12px;
  color: #8a8a9a;
  margin-bottom: 8px;
}

.legend-bar {
  display: flex;
  height: 8px;
  border-radius: 4px;
  overflow: hidden;
  margin-bottom: 6px;
}

.bar-segment {
  flex: 1;
}

.bar-segment.normal { background: #67c23a; }
.bar-segment.warning { background: #e6a23c; }
.bar-segment.danger { background: #f56c6c; }

.legend-labels {
  display: flex;
  justify-content: space-between;
  font-size: 10px;
  color: #6a6a7a;
}

.map-toolbar {
  position: absolute;
  top: 20px;
  right: 20px;
}

.multi-source-card .card-body {
  padding: 16px;
}

.multi-source-grid {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.source-section {
  padding: 12px;
  background: rgba(0, 0, 0, 0.2);
  border-radius: 8px;
  border-left: 3px solid;
}

.source-section.air { border-left-color: #409eff; }
.source-section.water { border-left-color: #67c23a; }
.source-section.shore { border-left-color: #e6a23c; }

.section-header {
  display: flex;
  align-items: center;
  gap: 8px;
  margin-bottom: 10px;
}

.section-icon {
  font-size: 18px;
}

.section-title {
  font-size: 14px;
  font-weight: 600;
  color: #fff;
}

.source-items {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 8px;
}

.source-item {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 6px 10px;
  background: rgba(255, 255, 255, 0.03);
  border-radius: 6px;
}

.item-label {
  font-size: 12px;
  color: #8a8a9a;
}

.item-value {
  font-size: 13px;
  font-weight: 600;
  color: #fff;
}

.item-value.success { color: #67c23a; }
.item-value.warning { color: #e6a23c; }
.item-value.danger { color: #f56c6c; }

.layer-switches {
  display: flex;
  gap: 16px;
}

.layer-switches :deep(.el-checkbox__label) {
  color: #8a8a9a;
  font-size: 13px;
}

.ai-suggestion-card {
  border-color: rgba(103, 194, 58, 0.3);
}

.suggestion-list {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.suggestion-item {
  padding: 16px;
  background: rgba(0, 0, 0, 0.2);
  border-radius: 10px;
  border-left: 3px solid;
  transition: all 0.3s ease;
}

.suggestion-item:hover {
  background: rgba(0, 0, 0, 0.3);
  transform: translateX(4px);
}

.suggestion-item.high { border-left-color: #f56c6c; }
.suggestion-item.medium { border-left-color: #e6a23c; }
.suggestion-item.low { border-left-color: #409eff; }

.suggestion-header {
  display: flex;
  align-items: center;
  gap: 10px;
  margin-bottom: 10px;
}

.priority-badge {
  padding: 2px 8px;
  border-radius: 4px;
  font-size: 11px;
  font-weight: 600;
}

.suggestion-item.high .priority-badge {
  background: rgba(245, 108, 108, 0.2);
  color: #f56c6c;
}

.suggestion-item.medium .priority-badge {
  background: rgba(230, 162, 60, 0.2);
  color: #e6a23c;
}

.suggestion-item.low .priority-badge {
  background: rgba(64, 158, 255, 0.2);
  color: #409eff;
}

.suggestion-type {
  font-size: 12px;
  color: #8a8a9a;
}

.suggestion-title {
  font-size: 14px;
  font-weight: 600;
  color: #fff;
  margin-bottom: 6px;
}

.suggestion-desc {
  font-size: 12px;
  color: #8a8a9a;
  line-height: 1.6;
  margin-bottom: 8px;
}

.suggestion-target {
  display: flex;
  align-items: center;
  gap: 6px;
  font-size: 12px;
}

.target-label {
  color: #6a6a7a;
}

.target-value {
  color: #409eff;
}

.suggestion-actions {
  display: flex;
  gap: 8px;
  margin-top: 12px;
}

.record-count {
  font-size: 12px;
  color: #8a8a9a;
  padding: 2px 8px;
  background: rgba(0, 0, 0, 0.2);
  border-radius: 4px;
}

.filter-controls {
  display: flex;
  gap: 8px;
}

.overflow-list {
  display: flex;
  flex-direction: column;
  gap: 12px;
  max-height: 400px;
  overflow-y: auto;
}

.overflow-list::-webkit-scrollbar {
  width: 6px;
}

.overflow-list::-webkit-scrollbar-track {
  background: rgba(0, 0, 0, 0.2);
  border-radius: 3px;
}

.overflow-list::-webkit-scrollbar-thumb {
  background: rgba(64, 158, 255, 0.3);
  border-radius: 3px;
}

.overflow-item {
  position: relative;
  background: rgba(0, 0, 0, 0.2);
  border-radius: 10px;
  overflow: hidden;
  cursor: pointer;
  transition: all 0.3s ease;
}

.overflow-item:hover {
  background: rgba(0, 0, 0, 0.3);
}

.overflow-item.selected {
  border: 1px solid #409eff;
  box-shadow: 0 0 15px rgba(64, 158, 255, 0.3);
}

.item-status-bar {
  position: absolute;
  left: 0;
  top: 0;
  bottom: 0;
  width: 3px;
}

.item-status-bar.danger { background: #f56c6c; }
.item-status-bar.warning { background: #e6a23c; }
.item-status-bar.normal { background: #67c23a; }

.item-content {
  padding: 14px 14px 14px 17px;
}

.item-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 10px;
}

.area-name {
  font-size: 14px;
  font-weight: 600;
  color: #fff;
}

.density-progress {
  margin-bottom: 10px;
}

.progress-header {
  display: flex;
  justify-content: space-between;
  margin-bottom: 6px;
  font-size: 11px;
}

.current-density {
  color: #fff;
}

.limit-density {
  color: #8a8a9a;
}

.progress-bar {
  position: relative;
  height: 8px;
  background: rgba(255, 255, 255, 0.1);
  border-radius: 4px;
  overflow: visible;
}

.progress-fill {
  height: 100%;
  border-radius: 4px;
  transition: width 0.5s ease;
}

.progress-fill.danger { background: linear-gradient(90deg, #f56c6c, #c45656); }
.progress-fill.warning { background: linear-gradient(90deg, #e6a23c, #cf9236); }
.progress-fill.normal { background: linear-gradient(90deg, #67c23a, #529b2e); }

.progress-limit {
  position: absolute;
  top: -3px;
  bottom: -3px;
  width: 2px;
  background: #fff;
  transform: translateX(-50%);
}

.progress-info {
  display: flex;
  justify-content: space-between;
  margin-top: 6px;
  font-size: 11px;
}

.exceed-amount {
  font-weight: 600;
}

.exceed-amount.danger { color: #f56c6c; }
.exceed-amount.warning { color: #e6a23c; }

.duration {
  color: #8a8a9a;
}

.item-meta {
  display: flex;
  gap: 16px;
  margin-bottom: 10px;
}

.meta-item {
  font-size: 12px;
}

.meta-label {
  color: #6a6a7a;
}

.meta-value {
  color: #fff;
  margin-left: 4px;
}

.item-actions {
  display: flex;
  gap: 8px;
}

.trend-chart {
  height: 250px;
}

.chart-controls {
  display: flex;
  gap: 8px;
}

.chart-legend {
  display: flex;
  justify-content: center;
  gap: 24px;
  margin-top: 12px;
}

.legend-item {
  display: flex;
  align-items: center;
  gap: 6px;
  font-size: 12px;
  color: #8a8a9a;
}

.legend-line {
  width: 20px;
  height: 2px;
}

.legend-line.current { background: #409eff; }
.legend-line.optimal { background: #67c23a; }
.legend-line.limit { background: #f56c6c; }

.threshold-config-section {
  background: linear-gradient(135deg, rgba(26, 31, 46, 0.9) 0%, rgba(13, 17, 23, 0.95) 100%);
  border-radius: 16px;
  border: 1px solid rgba(64, 158, 255, 0.15);
  padding: 20px;
}

.config-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
}

.config-grid {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 16px;
}

.species-config {
  padding: 16px;
  background: rgba(0, 0, 0, 0.2);
  border-radius: 10px;
  border: 1px solid rgba(255, 255, 255, 0.05);
}

.species-header {
  display: flex;
  align-items: center;
  gap: 8px;
  margin-bottom: 14px;
}

.species-icon {
  font-size: 24px;
}

.species-name {
  font-size: 15px;
  font-weight: 600;
  color: #fff;
}

.threshold-inputs {
  display: flex;
  flex-direction: column;
  gap: 10px;
}

.input-group {
  display: flex;
  flex-direction: column;
  gap: 4px;
}

.input-group label {
  font-size: 11px;
  color: #8a8a9a;
}

.cell-tooltip {
  position: fixed;
  background: rgba(0, 0, 0, 0.9);
  padding: 12px 16px;
  border-radius: 8px;
  border: 1px solid rgba(64, 158, 255, 0.3);
  z-index: 9999;
  pointer-events: none;
}

.tooltip-title {
  font-size: 14px;
  font-weight: 600;
  color: #fff;
  margin-bottom: 8px;
}

.tooltip-row {
  display: flex;
  justify-content: space-between;
  gap: 20px;
  margin-bottom: 4px;
  font-size: 12px;
}

.tooltip-label {
  color: #8a8a9a;
}

.tooltip-value {
  font-weight: 600;
  color: #fff;
}

.tooltip-value.normal { color: #67c23a; }
.tooltip-value.warning { color: #e6a23c; }
.tooltip-value.danger { color: #f56c6c; }

.tooltip-status {
  font-weight: 600;
}

.tooltip-status.normal { color: #67c23a; }
.tooltip-status.warning { color: #e6a23c; }
.tooltip-status.danger { color: #f56c6c; }

.tooltip-hint {
  font-size: 10px;
  color: #6a6a7a;
  margin-top: 6px;
  text-align: center;
}

.detail-dialog :deep(.el-dialog__body) {
  padding: 20px;
  background: #1a1f2e;
}

.detail-content {
  color: #fff;
}

.detail-section {
  margin-bottom: 20px;
}

.detail-section:last-child {
  margin-bottom: 0;
}

.section-title {
  font-size: 14px;
  font-weight: 600;
  color: #409eff;
  margin-bottom: 12px;
  padding-bottom: 8px;
  border-bottom: 1px solid rgba(64, 158, 255, 0.2);
}

.info-grid {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 12px;
}

.info-item {
  display: flex;
  justify-content: space-between;
  padding: 10px 12px;
  background: rgba(0, 0, 0, 0.2);
  border-radius: 6px;
}

.info-label {
  color: #8a8a9a;
  font-size: 13px;
}

.info-value {
  font-weight: 600;
  color: #fff;
  font-size: 13px;
}

.info-value.danger { color: #f56c6c; }
.info-value.warning { color: #e6a23c; }
.info-value.success { color: #67c23a; }

.env-data {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 10px;
}

.env-item {
  display: flex;
  flex-direction: column;
  align-items: center;
  padding: 12px;
  background: rgba(0, 0, 0, 0.2);
  border-radius: 8px;
}

.env-label {
  font-size: 12px;
  color: #8a8a9a;
  margin-bottom: 6px;
}

.env-value {
  font-size: 16px;
  font-weight: 600;
  color: #fff;
}

.env-value.success { color: #67c23a; }
.env-value.warning { color: #e6a23c; }
.env-value.danger { color: #f56c6c; }

.ai-advice {
  display: flex;
  flex-direction: column;
  gap: 10px;
}

.advice-item {
  display: flex;
  align-items: flex-start;
  gap: 10px;
  padding: 12px;
  background: rgba(64, 158, 255, 0.1);
  border-radius: 8px;
  border-left: 3px solid #409eff;
}

.advice-number {
  width: 24px;
  height: 24px;
  display: flex;
  align-items: center;
  justify-content: center;
  background: #409eff;
  color: #fff;
  border-radius: 50%;
  font-size: 12px;
  font-weight: 600;
  flex-shrink: 0;
}

.advice-text {
  font-size: 13px;
  color: #fff;
  line-height: 1.6;
}

:deep(.el-select .el-input__wrapper) {
  background: rgba(0, 0, 0, 0.3);
  border: 1px solid rgba(255, 255, 255, 0.1);
  box-shadow: none;
}

:deep(.el-select .el-input__inner) {
  color: #fff;
}

:deep(.el-input-number) {
  width: 100%;
}

:deep(.el-input-number .el-input__wrapper) {
  background: rgba(0, 0, 0, 0.3);
  border: 1px solid rgba(255, 255, 255, 0.1);
  box-shadow: none;
}

:deep(.el-input-number .el-input__inner) {
  color: #fff;
}

:deep(.el-button--primary) {
  background: linear-gradient(135deg, #409eff 0%, #3375b9 100%);
  border: none;
}

:deep(.el-button--success) {
  background: linear-gradient(135deg, #67c23a 0%, #529b2e 100%);
  border: none;
}

:deep(.el-button--warning) {
  background: linear-gradient(135deg, #e6a23c 0%, #cf9236 100%);
  border: none;
}

:deep(.el-button--danger) {
  background: linear-gradient(135deg, #f56c6c 0%, #c45656 100%);
  border: none;
}

:deep(.el-tag--danger) {
  background: rgba(245, 108, 108, 0.2);
  border-color: rgba(245, 108, 108, 0.3);
  color: #f56c6c;
}

:deep(.el-tag--warning) {
  background: rgba(230, 162, 60, 0.2);
  border-color: rgba(230, 162, 60, 0.3);
  color: #e6a23c;
}

:deep(.el-tag--success) {
  background: rgba(103, 194, 58, 0.2);
  border-color: rgba(103, 194, 58, 0.3);
  color: #67c23a;
}

@media (max-width: 1400px) {
  .kpi-grid {
    grid-template-columns: repeat(3, 1fr);
  }
  
  .config-grid {
    grid-template-columns: repeat(2, 1fr);
  }
}

@media (max-width: 1200px) {
  .main-content {
    grid-template-columns: 1fr;
  }
  
  .env-data {
    grid-template-columns: repeat(2, 1fr);
  }
}

@media (max-width: 768px) {
  .kpi-grid {
    grid-template-columns: repeat(2, 1fr);
  }
  
  .config-grid {
    grid-template-columns: 1fr;
  }
  
  .info-grid {
    grid-template-columns: 1fr;
  }
}
</style>
