<template>
  <div class="tailwater-page">
    <!-- 头部 - 压缩高度 -->
    <div class="page-header">
      <div class="header-left">
        <div class="title-group">
          <h1 class="page-title">
            <span class="title-icon">💧</span>
            尾水排放智能监测系统
          </h1>
          <p class="page-subtitle">多参数融合监测 · 预警闭环处置 · 空-水-岸协同溯源</p>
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
          刷新
        </el-button>
        <el-button class="action-btn warning" @click="showAlertConfig">
          <el-icon><Bell /></el-icon>
          预警设置
        </el-button>
        <el-button class="action-btn primary" @click="exportReport">
          <el-icon><Download /></el-icon>
          导出
        </el-button>
      </div>
    </div>

    <!-- KPI卡片 - 压缩高度 -->
    <div class="kpi-section">
      <div class="kpi-grid">
        <div class="kpi-card success">
          <div class="kpi-glow"></div>
          <div class="kpi-icon">📊</div>
          <div class="kpi-content">
            <div class="kpi-value">{{ kpiData.complianceRate }}%</div>
            <div class="kpi-label">水质达标率</div>
          </div>
          <div class="kpi-trend positive">↑+{{ kpiData.complianceTrend }}%</div>
        </div>
        <div class="kpi-card danger">
          <div class="kpi-glow"></div>
          <div class="kpi-icon">⚠️</div>
          <div class="kpi-content">
            <div class="kpi-value">{{ kpiData.overflowCount }}</div>
            <div class="kpi-label">超标排放点</div>
          </div>
          <div class="kpi-trend negative">↑+{{ kpiData.overflowTrend }}</div>
        </div>
        <div class="kpi-card warning">
          <div class="kpi-glow"></div>
          <div class="kpi-icon">🔔</div>
          <div class="kpi-content">
            <div class="kpi-value">{{ kpiData.warningCount }}</div>
            <div class="kpi-label">预警监测点</div>
          </div>
          <div class="kpi-trend neutral">→持平</div>
        </div>
        <div class="kpi-card">
          <div class="kpi-glow"></div>
          <div class="kpi-icon">📍</div>
          <div class="kpi-content">
            <div class="kpi-value">{{ kpiData.monitorPoints }}</div>
            <div class="kpi-label">监测点位</div>
          </div>
          <div class="kpi-trend positive">↑+{{ kpiData.newPoints }}新增</div>
        </div>
        <div class="kpi-card highlight">
          <div class="kpi-glow"></div>
          <div class="kpi-icon">🧪</div>
          <div class="kpi-content">
            <div class="kpi-value">{{ kpiData.avgCOD }}mg/L</div>
            <div class="kpi-label">平均COD</div>
          </div>
          <div class="kpi-trend positive">↓下降</div>
        </div>
        <div class="kpi-card">
          <div class="kpi-glow"></div>
          <div class="kpi-icon">📡</div>
          <div class="kpi-content">
            <div class="kpi-value">{{ kpiData.dataRealtime }}%</div>
            <div class="kpi-label">数据实时率</div>
          </div>
          <div class="kpi-trend positive">↑+{{ kpiData.realtimeTrend }}%</div>
        </div>
      </div>
    </div>

    <!-- 主内容区域 - 两列布局 -->
    <div class="main-content">
      <!-- 左侧：地图 + 多源监测 + 溯源分析 -->
      <div class="left-column">
        <!-- 地图卡片 -->
        <div class="map-card">
          <div class="card-header">
            <div class="header-title">
              <span class="title-icon">🗺️</span>
              <h3>监测点分布图</h3>
            </div>
            <div class="map-controls">
              <el-select v-model="mapDisplayMode" size="small">
                <el-option label="水质等级" value="quality" />
                <el-option label="COD浓度" value="cod" />
                <el-option label="氨氮浓度" value="ammonia" />
                <el-option label="总磷浓度" value="phosphorus" />
              </el-select>
            </div>
          </div>
          <div class="card-body p-0">
            <div class="map-wrapper">
              <div id="tailwater-tianditu-map" class="tianditu-map-container"></div>
              <div class="monitor-map">
                <!-- 监测点标记 -->
                <div v-for="point in monitorPoints" :key="point.id"
                     class="monitor-point" :class="getQualityClass(point.quality)"
                     :style="{ left: point.x + '%', top: point.y + '%' }"
                     @click="handlePointClick(point)">
                  <div class="point-inner">
                    <span class="point-value">{{ getPointValue(point) }}</span>
                  </div>
                </div>
                <!-- 监测设备 -->
                <div v-for="device in monitoringDevices" :key="device.id" 
                     class="device-marker"
                     :style="{ left: device.x + '%', top: device.y + '%' }"
                     @click="showDeviceDetail(device)">
                  <span class="device-icon">{{ getDeviceIcon(device.type) }}</span>
                </div>
                <!-- 清理船 -->
                <div v-for="ship in cleanupShips" :key="ship.id" 
                     class="ship-marker" :class="getShipStatusClass(ship.status)"
                     :style="{ left: ship.x + '%', top: ship.y + '%' }"
                     @click="handleShipClick(ship)">
                  <span class="ship-icon">🚢</span>
                </div>
              </div>
              <!-- 图例 -->
              <div class="map-legend">
                <div class="legend-section">
                  <div class="legend-title">水质等级</div>
                  <div class="legend-bar">
                    <div class="bar-segment excellent"></div>
                    <div class="bar-segment good"></div>
                    <div class="bar-segment moderate"></div>
                    <div class="bar-segment poor"></div>
                    <div class="bar-segment bad"></div>
                  </div>
                  <div class="legend-labels">
                    <span>优</span><span>良</span><span>中</span><span>差</span><span>劣</span>
                  </div>
                </div>
              </div>
            </div>
          </div>
        </div>

        <!-- 空-水-岸协同监测 -->
        <div class="multi-source-card">
          <div class="card-header">
            <div class="header-title">
              <span class="title-icon">📡</span>
              <h3>空-水-岸协同监测</h3>
            </div>
            <div class="layer-switches">
              <el-checkbox v-model="showAirLayer" size="small">空域</el-checkbox>
              <el-checkbox v-model="showWaterLayer" size="small">水域</el-checkbox>
              <el-checkbox v-model="showShoreLayer" size="small">岸线</el-checkbox>
            </div>
          </div>
          <div class="card-body">
            <div class="source-grid-compact">
              <!-- 空域监测 -->
              <div class="source-section" v-show="showAirLayer">
                <div class="section-header">
                  <span class="section-icon">🚁</span>
                  <span class="section-title">无人机</span>
                </div>
                <div class="source-items-compact">
                  <div class="source-item" v-for="item in airMonitoringData" :key="item.id">
                    <span class="item-label">{{ item.label }}</span>
                    <span class="item-value" :class="item.status">{{ item.value }}</span>
                  </div>
                </div>
              </div>
              <!-- 水域监测 -->
              <div class="source-section" v-show="showWaterLayer">
                <div class="section-header">
                  <span class="section-icon">🚢</span>
                  <span class="section-title">无人船</span>
                </div>
                <div class="source-items-compact">
                  <div class="source-item" v-for="item in waterMonitoringData" :key="item.id">
                    <span class="item-label">{{ item.label }}</span>
                    <span class="item-value" :class="item.status">{{ item.value }}</span>
                  </div>
                </div>
              </div>
              <!-- 岸线监测 -->
              <div class="source-section" v-show="showShoreLayer">
                <div class="section-header">
                  <span class="section-icon">📡</span>
                  <span class="section-title">岸基</span>
                </div>
                <div class="source-items-compact">
                  <div class="source-item" v-for="item in shoreMonitoringData" :key="item.id">
                    <span class="item-label">{{ item.label }}</span>
                    <span class="item-value" :class="item.status">{{ item.value }}</span>
                  </div>
                </div>
              </div>
            </div>
          </div>
        </div>

        <!-- 溯源分析 -->
        <div class="source-analysis-card">
          <div class="card-header">
            <div class="header-title">
              <span class="title-icon">🔍</span>
              <h3>溯源分析</h3>
            </div>
            <el-button type="primary" size="small" @click="startSourceAnalysis">开始溯源</el-button>
          </div>
          <div class="card-body">
            <div class="analysis-map-compact">
              <div class="source-points">
                <div v-for="source in sourcePoints" :key="source.id"
                     class="source-point" :class="source.type"
                     :style="{ left: source.x + '%', top: source.y + '%' }">
                  <span class="source-icon">{{ getSourceIcon(source.type) }}</span>
                </div>
                <div v-for="flow in flowLines" :key="flow.id"
                     class="flow-line"
                     :style="getFlowLineStyle(flow)"></div>
              </div>
            </div>
            <div class="analysis-results-compact">
              <div class="result-item" v-for="result in sourceResults" :key="result.title">
                <div class="result-title">{{ result.title }}</div>
                <div class="result-desc">{{ result.description }}</div>
                <div class="result-evidence">{{ result.evidence }}</div>
              </div>
            </div>
          </div>
        </div>
      </div>

      <!-- 右侧：仪表盘 + 趋势 + 预警 + 处理建议 + 碳足迹 -->
      <div class="right-column">
        <!-- 多参数仪表盘 + 趋势图 -->
        <div class="dashboard-row">
          <div class="radar-card">
            <div class="card-header">
              <div class="header-title">
                <span class="title-icon">📊</span>
                <h3>多参数仪表盘</h3>
              </div>
              <el-select v-model="selectedPoint" size="small" style="width: 100px;">
                <el-option v-for="point in monitorPoints" :key="point.id" :label="point.name" :value="point.id" />
              </el-select>
            </div>
            <div class="card-body">
              <div class="radar-container">
                <div ref="radarChartRef" class="radar-chart"></div>
              </div>
            </div>
          </div>
          <div class="trend-card">
            <div class="card-header">
              <div class="header-title">
                <span class="title-icon">📈</span>
                <h3>COD趋势</h3>
              </div>
              <div class="trend-controls">
                <el-select v-model="trendPeriod" size="small" style="width: 60px;">
                  <el-option label="7天" value="7" />
                  <el-option label="30天" value="30" />
                </el-select>
              </div>
            </div>
            <div class="card-body">
              <div ref="trendChartRef" class="trend-chart"></div>
            </div>
          </div>
        </div>

        <!-- 参数状态条 -->
        <div class="params-status-row">
          <div class="param-status-item" v-for="param in currentParameters" :key="param.name">
            <span class="param-name">{{ param.name }}</span>
            <span class="param-value" :class="param.status">{{ param.actual }}</span>
            <div class="param-progress">
              <div class="progress-fill" :style="{ width: param.percent + '%' }" :class="param.status"></div>
            </div>
          </div>
        </div>

        <!-- 预警列表 + 处理建议 + 碳足迹 三列布局 -->
        <div class="info-cards-row">
          <!-- 超标预警列表 -->
          <div class="warning-card">
            <div class="card-header">
              <div class="header-title">
                <span class="title-icon">⚠️</span>
                <h3>超标预警</h3>
                <span class="badge">{{ warningList.length }}</span>
              </div>
              <el-button type="primary" size="small" @click="goToWarningCenter">查看</el-button>
            </div>
            <div class="card-body">
              <div class="warning-list">
                <div v-for="item in warningList" :key="item.id" 
                     class="warning-item" :class="item.level">
                  <div class="warning-header">
                    <span class="warning-loc">{{ item.location }}</span>
                    <el-tag :type="item.level === 'danger' ? 'danger' : 'warning'" size="small">
                      {{ item.exceedRate }}%
                    </el-tag>
                  </div>
                  <div class="warning-detail">
                    <span class="warning-param">{{ item.parameter }}</span>
                    <span class="warning-value">{{ item.actualValue }}</span>
                  </div>
                  <div class="warning-actions">
                    <el-button size="small" @click.stop="goToDispose(item)">处置</el-button>
                    <el-button size="small" @click.stop="traceSource(item)">溯源</el-button>
                  </div>
                </div>
              </div>
            </div>
          </div>

          <!-- 智能处理建议 -->
          <div class="treatment-card">
            <div class="card-header">
              <div class="header-title">
                <span class="title-icon">🤖</span>
                <h3>处理建议</h3>
              </div>
              <el-tag v-if="activeWarnings.length > 0" type="danger" size="small">
                {{ activeWarnings.length }}项
              </el-tag>
            </div>
            <div class="card-body">
              <div v-for="plan in treatmentPlans" :key="plan.id" class="plan-item">
                <div class="plan-header">
                  <span class="plan-title">{{ plan.title }}</span>
                  <el-tag :type="plan.priority === 'high' ? 'danger' : 'warning'" size="small">
                    {{ plan.priority === 'high' ? '紧急' : '一般' }}
                  </el-tag>
                </div>
                <div class="plan-target">{{ plan.target }}</div>
                <div class="plan-params">
                  <span class="param-label">{{ plan.parameter }}:</span>
                  <span class="param-value danger">{{ plan.actualValue }}</span>
                </div>
                <div class="plan-steps">
                  <div class="step-item" v-for="(step, index) in plan.steps.slice(0, 2)" :key="index">
                    {{ index + 1 }}. {{ step }}
                  </div>
                </div>
                <div class="plan-actions">
                  <el-button size="small" @click="executePlan(plan)">执行</el-button>
                </div>
              </div>
            </div>
          </div>

          <!-- 碳足迹+处理效果 -->
          <div class="carbon-effect-card">
            <div class="card-header">
              <div class="header-title">
                <span class="title-icon">🌱</span>
                <h3>碳足迹&效果</h3>
              </div>
            </div>
            <div class="card-body">
              <div class="carbon-stats">
                <div class="carbon-main">
                  <span class="carbon-value">{{ carbonFootprintData.totalEmission }}</span>
                  <span class="carbon-unit">tCO₂</span>
                  <span class="carbon-label">月排放</span>
                </div>
                <div class="carbon-reduction positive">-{{ carbonFootprintData.reductionRate }}%</div>
              </div>
              <div class="effect-stats">
                <div class="effect-item">
                  <span class="effect-label">达标率</span>
                  <span class="effect-value success">{{ treatmentEffectData.successRate }}%</span>
                </div>
                <div class="effect-item">
                  <span class="effect-label">处理时长</span>
                  <span class="effect-value">{{ treatmentEffectData.avgTime }}h</span>
                </div>
                <div class="effect-item">
                  <span class="effect-label">今日处理</span>
                  <span class="effect-value">{{ treatmentEffectData.todayCount }}次</span>
                </div>
              </div>
              <!-- 暂时移除碳足迹图表，避免引用错误 -->
            </div>
          </div>
        </div>
      </div>
    </div>

    <!-- 底部参数设置 - 可折叠 -->
    <div class="bottom-section">
      <div class="param-config-header" @click="paramConfigExpanded = !paramConfigExpanded">
        <div class="header-title">
          <span class="title-icon">⚙️</span>
          <span>监测参数设置</span>
        </div>
        <el-icon class="expand-icon" :class="{ expanded: paramConfigExpanded }">
          <ArrowDown />
        </el-icon>
      </div>
      <el-collapse-transition>
        <div class="param-config-content" v-show="paramConfigExpanded">
          <div class="param-config-grid">
            <div class="param-config-item" v-for="config in paramConfigs" :key="config.id">
              <div class="config-header-inner">
                <span class="config-icon">{{ config.icon }}</span>
                <span class="config-name">{{ config.name }}</span>
              </div>
              <div class="config-inputs">
                <div class="input-row">
                  <label>标准值</label>
                  <div class="input-with-unit">
                    <el-slider v-model="config.standard" :min="0" :max="config.maxValue" :step="config.step" size="small" />
                    <span class="value">{{ config.standard }}{{ config.unit }}</span>
                  </div>
                </div>
                <div class="input-row">
                  <label>预警阈值</label>
                  <div class="input-with-unit">
                    <el-slider v-model="config.warningThreshold" :min="0" :max="config.maxValue" :step="config.step" size="small" />
                    <span class="value">{{ config.warningThreshold }}{{ config.unit }}</span>
                  </div>
                </div>
              </div>
            </div>
          </div>
          <div class="config-actions">
            <el-button type="primary" size="small" @click="saveParamConfig">保存配置</el-button>
          </div>
        </div>
      </el-collapse-transition>
    </div>

    <!-- 弹窗 -->
    <el-dialog 
      v-model="showPointDetailDialog" 
      :title="pointDetailData.name" 
      width="800px"
      class="point-detail-dialog"
      destroy-on-close>
      <div class="point-detail-content" v-if="pointDetailData">
        <div class="detail-section">
          <div class="section-title">基本信息</div>
          <div class="info-grid">
            <div class="info-item">
              <span class="info-label">监测点名称</span>
              <span class="info-value">{{ pointDetailData.name }}</span>
            </div>
            <div class="info-item">
              <span class="info-label">所属基地</span>
              <span class="info-value">{{ pointDetailData.base }}</span>
            </div>
            <div class="info-item">
              <span class="info-label">水质等级</span>
              <span class="info-value" :class="getQualityClass(pointDetailData.quality)">
                {{ getQualityText(pointDetailData.quality) }}
              </span>
            </div>
            <div class="info-item">
              <span class="info-label">更新时间</span>
              <span class="info-value">{{ pointDetailData.updateTime }}</span>
            </div>
          </div>
        </div>
        
        <div class="detail-section">
          <div class="section-title">全参数监测数据</div>
          <div class="params-grid">
            <div class="param-card" v-for="param in pointDetailData.parameters" :key="param.name">
              <div class="param-name">{{ param.name }}</div>
              <div class="param-value" :class="param.status">{{ param.value }}</div>
              <div class="param-standard">标准: {{ param.standard }}</div>
              <div class="param-status" :class="param.status">{{ param.statusText }}</div>
            </div>
          </div>
        </div>
        
        <div class="detail-section">
          <div class="section-title">历史趋势</div>
          <div ref="historyChartRef" class="history-chart"></div>
        </div>
      </div>
      <template #footer>
        <el-button @click="showPointDetailDialog = false">关闭</el-button>
        <el-button type="primary" @click="setPointAlert(pointDetailData)">设置预警</el-button>
      </template>
    </el-dialog>

    <el-dialog 
      v-model="showSourceDialog" 
      title="溯源分析详情" 
      width="700px"
      class="source-dialog"
      destroy-on-close>
      <div class="source-detail-content" v-if="sourceDetailData">
        <div class="source-info">
          <div class="info-row">
            <span class="info-label">超标点位:</span>
            <span class="info-value">{{ sourceDetailData.location }}</span>
          </div>
          <div class="info-row">
            <span class="info-label">超标参数:</span>
            <span class="info-value danger">{{ sourceDetailData.parameter }}</span>
          </div>
          <div class="info-row">
            <span class="info-label">溯源结果:</span>
            <span class="info-value">{{ sourceDetailData.sourceResult }}</span>
          </div>
        </div>
        <div class="evidence-section">
          <div class="evidence-title">证据链</div>
          <div class="evidence-list">
            <div class="evidence-item" v-for="(evidence, index) in sourceDetailData.evidences" :key="index">
              <div class="evidence-type">
                <span class="type-icon">{{ evidence.icon }}</span>
                <span class="type-name">{{ evidence.type }}</span>
              </div>
              <div class="evidence-desc">{{ evidence.description }}</div>
              <div class="evidence-time">{{ evidence.time }}</div>
            </div>
          </div>
        </div>
      </div>
      <template #footer>
        <el-button @click="showSourceDialog = false">关闭</el-button>
        <el-button type="primary" @click="generateSourceReport">生成报告</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted, onUnmounted, nextTick, watch } from 'vue'
import { 
  Refresh, Bell, Download, FullScreen, Link, Position, Upload, Search, Aim, Check, VideoPlay, Edit, ArrowDown 
} from '@element-plus/icons-vue'
import { ElMessage } from 'element-plus'
import * as echarts from 'echarts'
import { FenbuMap } from '@/router/fenbutu'

const loading = ref(false)
const currentTime = ref('')
const mapDisplayMode = ref('quality')
const paramConfigExpanded = ref(false)

// 天地图相关
let fenbuMap = null
let fenbuMapConfig = {
  containerId: 'tailwater-tianditu-map',
  center: { lon: 113.2644, lat: 23.1291 },
  zoom: 10,
  minZoom: 10,
  maxZoom: 10,
  draggable: false,
  scrollWheelZoom: false,
  doubleClickZoom: false,
  keyboard: false
}

const selectedPoint = ref(1)
const trendBase = ref('hengxing_nansha')
const trendPeriod = ref('30')
const showPointDetailDialog = ref(false)
const showSourceDialog = ref(false)
const pointDetailData = ref({})
const sourceDetailData = ref({})
const analysisTime = ref('')

const showAirLayer = ref(true)
const showWaterLayer = ref(true)
const showShoreLayer = ref(true)

const tooltipVisible = ref(false)
const tooltipStyle = ref({})
const tooltipData = ref({})

const radarChartRef = ref(null)
const trendChartRef = ref(null)
const historyChartRef = ref(null)
let radarChart = null
let trendChart = null
let historyChart = null

const kpiData = reactive({
  complianceRate: 96.8,
  complianceTrend: 1.5,
  overflowCount: 3,
  overflowTrend: 1,
  warningCount: 5,
  monitorPoints: 18,
  newPoints: 2,
  avgCOD: 16.5,
  dataRealtime: 98.7,
  realtimeTrend: 0.8
})

const monitorPoints = reactive([])

// 加载天地图配置
const loadTiandituConfig = async () => {
  try {
    const response = await fetch('/data/config.json')
    if (!response.ok) {
      throw new Error('配置文件加载失败')
    }
    
    const config = await response.json()
    if (config.tianditu && config.tianditu.tk) {
      fenbuMapConfig.tk = config.tianditu.tk
      console.log('尾水监测天地图API密钥加载成功')
    } else {
      throw new Error('配置文件中未找到天地图API密钥')
    }
  } catch (error) {
    console.error('加载尾水监测天地图配置失败:', error)
  }
}

// 初始化天地图
const initFenbuMap = async () => {
  try {
    console.log('开始初始化尾水监测天地图...')
    
    await loadTiandituConfig()
    
    const mapContainer = document.getElementById('tailwater-tianditu-map')
    if (!mapContainer) {
      throw new Error('地图容器不存在')
    }
    
    fenbuMap = new FenbuMap(fenbuMapConfig)
    await fenbuMap.init()
    
    console.log('尾水监测天地图初始化成功')
    
    const loadingText = mapContainer.querySelector('div')
    if (loadingText) {
      loadingText.style.display = 'none'
    }
    
    const originalMap = document.querySelector('.monitor-map')
    if (originalMap) {
      originalMap.style.display = 'block'
      originalMap.style.pointerEvents = 'auto'
    }
    
    ElMessage.success('地图初始化成功')
  } catch (error) {
    console.error('尾水监测天地图初始化失败:', error)
    ElMessage.error('天地图初始化失败，仅显示原有地图')
    
    const originalMap = document.querySelector('.monitor-map')
    if (originalMap) {
      originalMap.style.display = 'block'
      originalMap.style.pointerEvents = 'auto'
    }
    
    const tiandituMap = document.getElementById('tailwater-tianditu-map')
    if (tiandituMap) {
      tiandituMap.style.display = 'none'
    }
  }
}

// 加载监测点GeoJSON数据
const loadMonitorPointsFromGeoJSON = async () => {
  try {
    const response = await fetch('/data/marine-supervision-geojson/tailwater_monitor_points.geojson')
    if (!response.ok) {
      throw new Error('监测点GeoJSON文件加载失败')
    }
    
    const geojsonData = await response.json()
    
    if (!geojsonData.features || !Array.isArray(geojsonData.features)) {
      throw new Error('GeoJSON数据格式错误: 缺少features数组')
    }
    
    monitorPoints.splice(0, monitorPoints.length)
    
    geojsonData.features.forEach(feature => {
      const properties = feature.properties
      const coordinates = feature.geometry.coordinates
      
      const lon = coordinates[0]
      const lat = coordinates[1]
      
      const x = ((lon - 112) / (115 - 112)) * 80 + 10
      const y = ((lat - 22) / (24 - 22)) * 80 + 10
      
      monitorPoints.push({
        id: properties.id,
        name: properties.name,
        base: properties.base,
        quality: properties.quality,
        cod: properties.cod,
        ammonia: properties.ammonia,
        phosphorus: properties.phosphorus,
        ph: properties.ph,
        x: Math.max(5, Math.min(95, x)),
        y: Math.max(5, Math.min(95, y)),
        lon: lon,
        lat: lat
      })
    })
    
    console.log('监测点GeoJSON数据加载成功，共加载', monitorPoints.length, '个监测点')
    kpiData.monitorPoints = monitorPoints.length
    
  } catch (error) {
    console.error('加载监测点GeoJSON数据失败:', error)
  }
}

const monitoringDevices = reactive([
  { id: 1, type: 'drone', x: 20, y: 30, name: '无人机-01' },
  { id: 2, type: 'ship', x: 50, y: 45, name: '无人船-01' },
  { id: 3, type: 'sensor', x: 70, y: 60, name: '岸基传感器-01' },
  { id: 4, type: 'drone', x: 80, y: 25, name: '无人机-02' },
  { id: 5, type: 'ship', x: 35, y: 65, name: '无人船-02' }
])

const cleanupShips = reactive([])

// 加载清理船状态GeoJSON数据
const loadCleanupShipsFromGeoJSON = async () => {
  try {
    const response = await fetch('/data/marine-supervision-geojson/tailwater_cleanup_ships.geojson')
    if (!response.ok) {
      throw new Error('尾水清理船状态GeoJSON文件加载失败')
    }
    
    const geojsonData = await response.json()
    
    if (!geojsonData.features || !Array.isArray(geojsonData.features)) {
      throw new Error('尾水清理船状态GeoJSON数据格式错误: 缺少features数组')
    }
    
    cleanupShips.splice(0, cleanupShips.length)
    
    geojsonData.features.forEach(feature => {
      const properties = feature.properties
      const coordinates = feature.geometry.coordinates
      
      const lon = coordinates[0]
      const lat = coordinates[1]
      
      const x = ((lon - 112) / (115 - 112)) * 80 + 10
      const y = ((lat - 22) / (24 - 22)) * 80 + 10
      
      cleanupShips.push({
        id: properties.id,
        name: properties.name,
        status: properties.status,
        capacity: properties.capacity,
        efficiency: properties.efficiency,
        completedTasks: properties.completedTasks,
        currentLocation: properties.currentLocation,
        x: Math.max(5, Math.min(95, x)),
        y: Math.max(5, Math.min(95, y)),
        lon: lon,
        lat: lat
      })
    })
    
    console.log('尾水清理船状态GeoJSON数据加载成功，共加载', cleanupShips.length, '艘清理船')
    
  } catch (error) {
    console.error('加载尾水清理船状态GeoJSON数据失败:', error)
  }
}

// 加载污染密度GeoJSON数据
const loadPollutionDensityFromGeoJSON = async () => {
  try {
    const response = await fetch('/data/marine-supervision-geojson/tailwater_pollution_density.geojson')
    if (!response.ok) {
      throw new Error('尾水污染密度GeoJSON文件加载失败')
    }
    
    const geojsonData = await response.json()
    
    if (!geojsonData.features || !Array.isArray(geojsonData.features)) {
      throw new Error('尾水污染密度GeoJSON数据格式错误: 缺少features数组')
    }
    
    pollutionDensity.splice(0, pollutionDensity.length)
    
    geojsonData.features.forEach(feature => {
      const properties = feature.properties
      const coordinates = feature.geometry.coordinates
      
      const lon = coordinates[0]
      const lat = coordinates[1]
      
      const x = ((lon - 112) / (115 - 112)) * 80 + 10
      const y = ((lat - 22) / (24 - 22)) * 80 + 10
      const size = properties.density * 12 + 25
      
      pollutionDensity.push({
        id: properties.id,
        location: properties.location,
        density: properties.density,
        type: properties.type,
        area: properties.area,
        pollutionLevel: properties.pollutionLevel,
        x: Math.max(5, Math.min(95, x)),
        y: Math.max(5, Math.min(95, y)),
        size: size,
        lon: lon,
        lat: lat
      })
    })
    
    console.log('尾水污染密度GeoJSON数据加载成功，共加载', pollutionDensity.length, '个污染区域')
    
  } catch (error) {
    console.error('加载尾水污染密度GeoJSON数据失败:', error)
  }
}

const airMonitoringData = reactive([
  { id: 1, label: '无人机数量', value: '3架', status: 'normal' },
  { id: 2, label: '航拍覆盖', value: '98%', status: 'success' },
  { id: 3, label: '影像更新', value: '实时', status: 'success' },
  { id: 4, label: '异常识别', value: '2处', status: 'warning' }
])

const waterMonitoringData = reactive([
  { id: 1, label: '无人船数量', value: '2艘', status: 'normal' },
  { id: 2, label: '采样点位', value: '12个', status: 'normal' },
  { id: 3, label: '采样深度', value: '0.5-3m', status: 'normal' },
  { id: 4, label: '数据同步', value: '实时', status: 'success' }
])

const shoreMonitoringData = reactive([
  { id: 1, label: '岸基传感器', value: '8个', status: 'normal' },
  { id: 2, label: '在线率', value: '99.5%', status: 'success' },
  { id: 3, label: '监测频率', value: '5分钟', status: 'normal' },
  { id: 4, label: '预警响应', value: '即时', status: 'success' }
])

const currentParameters = computed(() => {
  const point = monitorPoints.find(p => p.id === selectedPoint.value)
  if (!point) return []
  return [
    { name: 'COD', actual: `${point.cod} mg/L`, standard: '20 mg/L', percent: (point.cod / 20) * 100, status: point.cod > 20 ? 'danger' : point.cod > 16 ? 'warning' : 'success', statusText: point.cod > 20 ? '超标' : point.cod > 16 ? '预警' : '达标' },
    { name: '氨氮', actual: `${point.ammonia} mg/L`, standard: '2 mg/L', percent: (point.ammonia / 2) * 100, status: point.ammonia > 2 ? 'danger' : point.ammonia > 1.6 ? 'warning' : 'success', statusText: point.ammonia > 2 ? '超标' : point.ammonia > 1.6 ? '预警' : '达标' },
    { name: '总磷', actual: `${point.phosphorus} mg/L`, standard: '0.5 mg/L', percent: (point.phosphorus / 0.5) * 100, status: point.phosphorus > 0.5 ? 'danger' : point.phosphorus > 0.4 ? 'warning' : 'success', statusText: point.phosphorus > 0.5 ? '超标' : point.phosphorus > 0.4 ? '预警' : '达标' },
    { name: 'pH值', actual: point.ph, standard: '6.5-8.5', percent: 50, status: (point.ph < 6.5 || point.ph > 8.5) ? 'danger' : (point.ph < 6.8 || point.ph > 8.2) ? 'warning' : 'success', statusText: (point.ph < 6.5 || point.ph > 8.5) ? '超标' : (point.ph < 6.8 || point.ph > 8.2) ? '预警' : '达标' }
  ]
})

const warningList = reactive([
  { id: 1, location: '恒兴番禺-主排放口', parameter: 'COD', actualValue: '28.5 mg/L', standardValue: '20 mg/L', exceedRate: 42.5, level: 'danger', time: '2025-07-15 14:30' },
  { id: 2, location: '太二佛山-东排放口', parameter: '氨氮', actualValue: '2.2 mg/L', standardValue: '2 mg/L', exceedRate: 10, level: 'warning', time: '2025-07-15 13:45' },
  { id: 3, location: '恒兴番禺-主排放口', parameter: '总磷', actualValue: '0.65 mg/L', standardValue: '0.5 mg/L', exceedRate: 30, level: 'danger', time: '2025-07-15 14:30' },
  { id: 4, location: '太二佛山-东排放口', parameter: 'COD', actualValue: '24.6 mg/L', standardValue: '20 mg/L', exceedRate: 23, level: 'warning', time: '2025-07-15 12:20' }
])

const sourcePoints = reactive([
  { id: 1, name: '恒兴番禺-主排放口', type: 'exceed', x: 60, y: 40 },
  { id: 2, name: '养殖区A', type: 'source', x: 55, y: 35 },
  { id: 3, name: '养殖区B', type: 'source', x: 65, y: 45 },
  { id: 4, name: '无人机监测点', type: 'drone', x: 58, y: 38 },
  { id: 5, name: '无人船采样点', type: 'ship', x: 62, y: 42 }
])

const flowLines = reactive([
  { id: 1, x1: 55, y1: 35, x2: 60, y2: 40 },
  { id: 2, x1: 65, y1: 45, x2: 60, y2: 40 }
])

const sourceResults = reactive([
  { title: '主要污染源定位', description: '通过无人机航拍影像分析，锁定养殖区A为主要污染源头', evidence: '无人机航拍影像' },
  { title: '污染扩散路径', description: '水流方向由西北向东南，污染范围约500米', evidence: '无人船采样数据' },
  { title: '排放时段分析', description: '超标排放主要集中在每日14:00-18:00时段', evidence: '岸基传感器监测记录' }
])

const paramConfigs = reactive([
  { id: 1, name: 'COD', icon: '🔬', standard: 20, warningThreshold: 16, maxValue: 50, step: 1, unit: 'mg/L' },
  { id: 2, name: '氨氮', icon: '🧪', standard: 2, warningThreshold: 1.6, maxValue: 5, step: 0.1, unit: 'mg/L' },
  { id: 3, name: '总磷', icon: '⚗️', standard: 0.5, warningThreshold: 0.4, maxValue: 2, step: 0.05, unit: 'mg/L' },
  { id: 4, name: 'pH值', icon: '📊', standard: 7, warningThreshold: 7, maxValue: 14, step: 0.1, unit: '' }
])

const carbonFootprintData = reactive({
  totalEmission: 45.8,
  treatmentEmission: 28.5,
  energyEmission: 19.3,
  reductionRate: 15.2,
  monthlyData: [42.1, 44.5, 45.8, 43.2, 41.5, 40.2]
})

const activeWarnings = computed(() => warningList.filter(w => w.level === 'danger'))

const treatmentPlans = reactive([
  {
    id: 1,
    title: 'COD超标处理方案',
    priority: 'high',
    target: '恒兴番禺-主排放口',
    parameter: 'COD',
    actualValue: '28.5 mg/L',
    steps: [
      '立即开启活性炭过滤装置',
      '投放COD去除剂(按1.5mg/L比例)',
      '2小时后复检水质',
      '若仍超标，启动生物处理系统',
      '处理完成后生成报告'
    ],
    expectedEffect: '预计2小时内COD降至15mg/L以下，达标排放'
  },
  {
    id: 2,
    title: '氨氮超标处理方案',
    priority: 'warning',
    target: '太二佛山-东排放口',
    parameter: '氨氮',
    actualValue: '2.2 mg/L',
    steps: [
      '启动硝化细菌处理系统',
      '调整曝气量至适宜水平',
      '投放硝化菌剂(按0.5kg/亩)',
      '4小时后检测氨氮浓度',
      '达标后恢复正常运行'
    ],
    expectedEffect: '预计4小时内氨氮降至1.5mg/L以下，达标排放'
  }
])

const treatmentEffectData = reactive({
  successRate: 95.5,
  avgTime: 2.5,
  todayCount: 3
})

const pollutionDensity = reactive([])

// 方法
const getQualityClass = (quality) => {
  const classMap = {
    'excellent': 'excellent',
    'good': 'good',
    'moderate': 'moderate',
    'poor': 'poor',
    'bad': 'bad'
  }
  return classMap[quality] || 'moderate'
}

const getQualityText = (quality) => {
  const textMap = {
    'excellent': '优(Ⅰ类)',
    'good': '良(Ⅱ类)',
    'moderate': '中(Ⅲ类)',
    'poor': '差(Ⅳ类)',
    'bad': '劣(Ⅴ类)'
  }
  return textMap[quality] || '未知'
}

const getPointValue = (point) => {
  if (mapDisplayMode.value === 'quality') return getQualityText(point.quality).charAt(0)
  if (mapDisplayMode.value === 'cod') return point.cod
  if (mapDisplayMode.value === 'ammonia') return point.ammonia
  if (mapDisplayMode.value === 'phosphorus') return point.phosphorus
  return point.cod
}

const getDeviceIcon = (type) => {
  const icons = { drone: '🚁', ship: '🚢', sensor: '📡' }
  return icons[type] || '📍'
}

const getSourceIcon = (type) => {
  const icons = { exceed: '⚠️', source: '🏭', drone: '🚁', ship: '🚢' }
  return icons[type] || '📍'
}

const getShipStatusClass = (status) => {
  const classes = {
    working: 'ship-working',
    idle: 'ship-idle', 
    offline: 'ship-offline'
  }
  return classes[status] || 'ship-idle'
}

const getFlowLineStyle = (flow) => ({
  left: `${flow.x1}%`,
  top: `${flow.y1}%`,
  width: `${Math.sqrt(Math.pow(flow.x2 - flow.x1, 2) + Math.pow(flow.y2 - flow.y1, 2)) * 3}px`,
  transform: `rotate(${Math.atan2(flow.y2 - flow.y1, flow.x2 - flow.x1) * 180 / Math.PI}deg)`
})

const executePlan = (plan) => {
  ElMessage.success(`正在执行处理方案: ${plan.title}`)
}

const updateTime = () => {
  const now = new Date()
  currentTime.value = now.toLocaleString('zh-CN', {
    year: 'numeric', month: '2-digit', day: '2-digit',
    hour: '2-digit', minute: '2-digit', second: '2-digit'
  })
  analysisTime.value = now.toLocaleString('zh-CN', {
    year: 'numeric', month: '2-digit', day: '2-digit',
    hour: '2-digit', minute: '2-digit'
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

const showAlertConfig = () => ElMessage.info('预警设置功能开发中...')
const exportReport = () => ElMessage.success('尾水排放监测报告导出成功')

const handlePointClick = (point) => {
  pointDetailData.value = {
    ...point,
    updateTime: currentTime.value,
    parameters: [
      { name: 'COD', value: `${point.cod} mg/L`, standard: '20 mg/L', status: point.cod > 20 ? 'danger' : 'success', statusText: point.cod > 20 ? '超标' : '达标' },
      { name: '氨氮', value: `${point.ammonia} mg/L`, standard: '2 mg/L', status: point.ammonia > 2 ? 'danger' : 'success', statusText: point.ammonia > 2 ? '超标' : '达标' },
      { name: '总磷', value: `${point.phosphorus} mg/L`, standard: '0.5 mg/L', status: point.phosphorus > 0.5 ? 'danger' : 'success', statusText: point.phosphorus > 0.5 ? '超标' : '达标' },
      { name: 'pH值', value: point.ph, standard: '6.5-8.5', status: (point.ph < 6.5 || point.ph > 8.5) ? 'danger' : 'success', statusText: (point.ph < 6.5 || point.ph > 8.5) ? '超标' : '达标' },
      { name: '溶解氧', value: '7.2 mg/L', standard: '≥5 mg/L', status: 'success', statusText: '达标' },
      { name: '悬浮物', value: '25 mg/L', standard: '≤30 mg/L', status: 'success', statusText: '达标' }
    ]
  }
  showPointDetailDialog.value = true
  nextTick(() => {
    initHistoryChart()
  })
}

const showDeviceDetail = (device) => {
  ElMessage.info(`查看设备: ${device.name}`)
}

const handleShipClick = (ship) => {
  ElMessage.info(`查看清理船: ${ship.name}`)
}

const goToWarningCenter = () => {
  ElMessage.success('正在跳转至智能预警中心...')
}

const goToDispose = (item) => {
  ElMessage.success(`正在跳转至处置页面: ${item.location}`)
}

const traceSource = (item) => {
  sourceDetailData.value = {
    location: item.location,
    parameter: item.parameter,
    sourceResult: '养殖区A排放口',
    evidences: [
      { icon: '🚁', type: '无人机航拍', description: '发现养殖区A存在异常排放迹象', time: '2025-07-15 14:35' },
      { icon: '🚢', type: '无人船采样', description: '上游水质正常，下游超标明显', time: '2025-07-15 14:40' },
      { icon: '📡', type: '岸基传感器', description: '连续监测数据显示排放时段浓度异常', time: '2025-07-15 14:45' }
    ]
  }
  showSourceDialog.value = true
}

const startSourceAnalysis = () => {
  ElMessage.success('溯源分析已启动...')
}

const saveParamConfig = () => {
  ElMessage.success('监测参数配置已保存')
}

const setPointAlert = (point) => {
  ElMessage.success(`已为 ${point.name} 设置预警`)
  showPointDetailDialog.value = false
}

const generateSourceReport = () => {
  ElMessage.success('溯源分析报告已生成')
  showSourceDialog.value = false
}

const initRadarChart = () => {
  if (!radarChartRef.value) return
  
  if (radarChart) radarChart.dispose()
  radarChart = echarts.init(radarChartRef.value)
  
  const point = monitorPoints.find(p => p.id === selectedPoint.value)
  if (!point) return
  
  const option = {
    tooltip: { trigger: 'item' },
    radar: {
      indicator: [
        { name: 'COD', max: 40 },
        { name: '氨氮', max: 4 },
        { name: '总磷', max: 1 },
        { name: 'pH偏离', max: 2 },
        { name: '溶解氧', max: 15 },
        { name: '悬浮物', max: 50 }
      ],
      axisLine: { lineStyle: { color: 'rgba(64, 158, 255, 0.3)' } },
      splitLine: { lineStyle: { color: 'rgba(64, 158, 255, 0.2)' } },
      splitArea: { show: false }
    },
    series: [{
      type: 'radar',
      data: [
        {
          value: [point.cod, point.ammonia, point.phosphorus, Math.abs(point.ph - 7), 7.2, 25],
          name: '实测值',
          areaStyle: { color: 'rgba(64, 158, 255, 0.3)' },
          lineStyle: { color: '#409eff', width: 2 },
          itemStyle: { color: '#409eff' }
        },
        {
          value: [20, 2, 0.5, 1.5, 5, 30],
          name: '标准值',
          areaStyle: { color: 'rgba(103, 194, 58, 0.2)' },
          lineStyle: { color: '#67c23a', width: 2, type: 'dashed' },
          itemStyle: { color: '#67c23a' }
        }
      ]
    }]
  }
  
  radarChart.setOption(option)
}

const initTrendChart = () => {
  if (!trendChartRef.value) return
  
  if (trendChart) trendChart.dispose()
  trendChart = echarts.init(trendChartRef.value)
  
  const dates = []
  const actualValues = []
  const standardValues = []
  
  const now = new Date()
  const days = parseInt(trendPeriod.value)
  
  for (let i = days - 1; i >= 0; i--) {
    const date = new Date(now)
    date.setDate(date.getDate() - i)
    dates.push(`${date.getMonth() + 1}/${date.getDate()}`)
    
    const base = 18 + Math.random() * 8
    actualValues.push(Math.round(base * 10) / 10)
    standardValues.push(20)
  }
  
  const option = {
    tooltip: { trigger: 'axis' },
    grid: { left: '3%', right: '4%', bottom: '3%', top: '10%', containLabel: true },
    xAxis: {
      type: 'category',
      data: dates,
      axisLine: { lineStyle: { color: '#3a3a4a' } },
      axisLabel: { color: '#8a8a9a', fontSize: 9 }
    },
    yAxis: {
      type: 'value',
      name: 'mg/L',
      nameTextStyle: { color: '#8a8a9a', fontSize: 9 },
      axisLabel: { color: '#8a8a9a', fontSize: 9 },
      splitLine: { lineStyle: { color: '#2a2a3a' } }
    },
    series: [
      {
        name: '实测值',
        type: 'line',
        data: actualValues,
        lineStyle: { color: '#f56c6c', width: 2 },
        symbol: 'circle',
        symbolSize: 4
      },
      {
        name: '标准值',
        type: 'line',
        data: standardValues,
        lineStyle: { color: '#409eff', width: 2, type: 'dashed' },
        symbol: 'none'
      }
    ]
  }
  
  trendChart.setOption(option)
}

const initHistoryChart = () => {
  if (!historyChartRef.value) return
  
  if (historyChart) historyChart.dispose()
  historyChart = echarts.init(historyChartRef.value)
  
  const dates = []
  const codData = []
  const ammoniaData = []
  
  const now = new Date()
  for (let i = 29; i >= 0; i--) {
    const date = new Date(now)
    date.setDate(date.getDate() - i)
    dates.push(`${date.getMonth() + 1}/${date.getDate()}`)
    codData.push(15 + Math.random() * 10)
    ammoniaData.push(0.8 + Math.random() * 1.2)
  }
  
  const option = {
    tooltip: { trigger: 'axis' },
    legend: { data: ['COD', '氨氮'], textStyle: { color: '#8a8a9a' } },
    grid: { left: '3%', right: '4%', bottom: '3%', top: '15%', containLabel: true },
    xAxis: {
      type: 'category',
      data: dates,
      axisLine: { lineStyle: { color: '#3a3a4a' } },
      axisLabel: { color: '#8a8a9a', fontSize: 9 }
    },
    yAxis: [
      { type: 'value', name: 'COD(mg/L)', nameTextStyle: { color: '#8a8a9a', fontSize: 9 }, axisLabel: { color: '#8a8a9a', fontSize: 9 }, splitLine: { lineStyle: { color: '#2a2a3a' } } },
      { type: 'value', name: '氨氮(mg/L)', nameTextStyle: { color: '#8a8a9a', fontSize: 9 }, axisLabel: { color: '#8a8a9a', fontSize: 9 }, splitLine: { show: false } }
    ],
    series: [
      { name: 'COD', type: 'line', data: codData, lineStyle: { color: '#f56c6c' }, symbolSize: 4 },
      { name: '氨氮', type: 'line', yAxisIndex: 1, data: ammoniaData, lineStyle: { color: '#409eff' }, symbolSize: 4 }
    ]
  }
  
  historyChart.setOption(option)
}

watch(trendPeriod, () => {
  initTrendChart()
})

watch(selectedPoint, () => {
  initRadarChart()
})

let timer
onMounted(() => {
  updateTime()
  timer = setInterval(updateTime, 5000)
  nextTick(async () => {
    await loadMonitorPointsFromGeoJSON()
    await loadCleanupShipsFromGeoJSON()
    await loadPollutionDensityFromGeoJSON()
    
    initRadarChart()
    initTrendChart()
    await initFenbuMap()
  })
})

onUnmounted(() => {
  if (timer) clearInterval(timer)
  if (radarChart) radarChart.dispose()
  if (trendChart) trendChart.dispose()
  if (historyChart) historyChart.dispose()
  if (fenbuMap) {
    fenbuMap.destroy()
    fenbuMap = null
  }
})
</script>


<style scoped>
.tailwater-page {
  min-height: 100vh;
  background: linear-gradient(135deg, #0a1628 0%, #1a2a4a 50%, #0d1f3c 100%);
  padding: 10px;
  color: #e0e6ed;
  display: flex;
  flex-direction: column;
  gap: 8px;
  height: 100vh;
  overflow: hidden;
}

/* ===== 头部 ===== */
.page-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 8px 16px;
  background: linear-gradient(135deg, rgba(26, 42, 74, 0.9) 0%, rgba(13, 31, 60, 0.95) 100%);
  border-radius: 10px;
  border: 1px solid rgba(64, 158, 255, 0.2);
  flex-shrink: 0;
}

.header-left {
  display: flex;
  align-items: center;
  gap: 16px;
}

.title-group {
  display: flex;
  flex-direction: column;
  gap: 2px;
}

.page-title {
  font-size: 18px;
  font-weight: 700;
  color: #fff;
  display: flex;
  align-items: center;
  gap: 6px;
  margin: 0;
}

.page-subtitle {
  font-size: 10px;
  color: #8a9bb5;
  margin: 0;
}

.header-stats {
  display: flex;
  align-items: center;
  gap: 12px;
}

.stat-item {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 2px;
}

.stat-value {
  font-size: 12px;
  font-weight: 600;
  color: #fff;
}

.stat-value.online {
  color: #67c23a;
}

.stat-label {
  font-size: 9px;
  color: #8a9bb5;
}

.stat-divider {
  width: 1px;
  height: 24px;
  background: linear-gradient(180deg, transparent, rgba(64, 158, 255, 0.3), transparent);
}

.header-right {
  display: flex;
  gap: 6px;
}

.action-btn {
  background: linear-gradient(135deg, rgba(64, 158, 255, 0.15) 0%, rgba(64, 158, 255, 0.05) 100%);
  border: 1px solid rgba(64, 158, 255, 0.3);
  color: #409eff;
  padding: 4px 12px;
  border-radius: 6px;
  font-weight: 500;
  font-size: 12px;
  height: 28px;
}

/* ===== KPI卡片 ===== */
.kpi-section {
  flex-shrink: 0;
}

.kpi-grid {
  display: grid;
  grid-template-columns: repeat(6, 1fr);
  gap: 6px;
}

.kpi-card {
  position: relative;
  padding: 8px;
  background: linear-gradient(135deg, rgba(26, 42, 74, 0.8) 0%, rgba(13, 31, 60, 0.9) 100%);
  border-radius: 8px;
  border: 1px solid rgba(64, 158, 255, 0.15);
  display: flex;
  align-items: center;
  gap: 8px;
}

.kpi-icon {
  width: 28px;
  height: 28px;
  border-radius: 6px;
  background: rgba(64, 158, 255, 0.15);
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 16px;
}

.kpi-content {
  flex: 1;
}

.kpi-value {
  font-size: 16px;
  font-weight: 700;
  color: #fff;
  line-height: 1.2;
}

.kpi-label {
  font-size: 9px;
  color: #8a9bb5;
}

.kpi-trend {
  font-size: 9px;
  padding: 2px 4px;
  border-radius: 4px;
  white-space: nowrap;
}

/* ===== 主内容区域 - 两列布局 ===== */
.main-content {
  display: grid;
  grid-template-columns: 1.5fr 1fr;
  gap: 8px;
  flex: 1;
  min-height: 0;
  overflow: hidden;
}

/* 左侧列 */
.left-column {
  display: flex;
  flex-direction: column;
  gap: 8px;
  height: 100%;
  overflow: hidden;
}

/* 右侧列 */
.right-column {
  display: flex;
  flex-direction: column;
  gap: 8px;
  height: 100%;
  overflow: hidden;
}

/* ===== 通用卡片样式 ===== */
.map-card, .multi-source-card, .source-analysis-card,
.radar-card, .trend-card, .warning-card, .treatment-card, .carbon-effect-card {
  background: linear-gradient(135deg, rgba(26, 42, 74, 0.8) 0%, rgba(13, 31, 60, 0.9) 100%);
  border-radius: 8px;
  border: 1px solid rgba(64, 158, 255, 0.15);
  overflow: hidden;
  display: flex;
  flex-direction: column;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 6px 10px;
  border-bottom: 1px solid rgba(64, 158, 255, 0.1);
  background: rgba(0, 0, 0, 0.2);
  flex-shrink: 0;
}

.header-title {
  display: flex;
  align-items: center;
  gap: 6px;
}

.header-title .title-icon {
  font-size: 14px;
}

.header-title h3 {
  margin: 0;
  font-size: 13px;
  font-weight: 600;
  color: #fff;
}

.card-body {
  padding: 8px;
  flex: 1;
  min-height: 0;
  overflow-y: auto;
}

.p-0 {
  padding: 0;
}

/* ===== 地图卡片 ===== */
.map-card {
  flex: 2.5;
  min-height: 0;
}

.map-wrapper {
  position: relative;
  height: 100%;
  min-height: 220px;
}

.tianditu-map-container {
  width: 100%;
  height: 100%;
  position: absolute;
  top: 0;
  left: 0;
  z-index: 1;
  background: rgba(0, 0, 0, 0.3);
}

.monitor-map {
  height: 100%;
  position: absolute;
  top: 0;
  left: 0;
  width: 100%;
  z-index: 2;
}

.monitor-point {
  position: absolute;
  width: 24px;
  height: 24px;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  cursor: pointer;
  transform: translate(-50%, -50%);
  z-index: 10;
}

.point-inner {
  background: rgba(0, 0, 0, 0.6);
  border-radius: 50%;
  width: 18px;
  height: 18px;
  display: flex;
  align-items: center;
  justify-content: center;
}

.point-value {
  font-size: 8px;
  font-weight: 600;
  color: #fff;
}

.device-marker, .ship-marker {
  position: absolute;
  width: 20px;
  height: 20px;
  border-radius: 4px;
  background: rgba(0, 0, 0, 0.7);
  display: flex;
  align-items: center;
  justify-content: center;
  cursor: pointer;
  transform: translate(-50%, -50%);
  z-index: 15;
  font-size: 12px;
}

.ship-marker.ship-working { background: rgba(230, 162, 60, 0.8); }
.ship-marker.ship-idle { background: rgba(103, 194, 58, 0.8); }

.map-legend {
  position: absolute;
  bottom: 6px;
  left: 6px;
  background: rgba(0, 0, 0, 0.7);
  padding: 4px 6px;
  border-radius: 4px;
  z-index: 20;
  font-size: 8px;
}

.legend-bar {
  display: flex;
  height: 4px;
  border-radius: 2px;
  overflow: hidden;
  width: 120px;
  margin: 2px 0;
}

.bar-segment {
  flex: 1;
}

.legend-labels {
  display: flex;
  justify-content: space-between;
  font-size: 7px;
  color: #8a9bb5;
}

/* ===== 多源监测 ===== */
.multi-source-card {
  flex: 0 0 130px;
}

.source-grid-compact {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 6px;
  height: 100%;
}

.source-section {
  background: rgba(0, 0, 0, 0.2);
  border-radius: 6px;
  padding: 6px;
}

.section-header {
  display: flex;
  align-items: center;
  gap: 4px;
  margin-bottom: 4px;
  padding-bottom: 2px;
  border-bottom: 1px solid rgba(64, 158, 255, 0.1);
}

.section-icon {
  font-size: 12px;
}

.section-title {
  font-size: 11px;
  font-weight: 600;
  color: #fff;
}

.source-items-compact {
  display: flex;
  flex-direction: column;
  gap: 2px;
}

.source-items-compact .source-item {
  display: flex;
  justify-content: space-between;
  font-size: 9px;
  padding: 2px 0;
}

/* ===== 溯源分析 ===== */
.source-analysis-card {
  flex: 1.2;
  min-height: 0;
}

.analysis-map-compact {
  height: 60px;
  background: rgba(0, 0, 0, 0.2);
  border-radius: 4px;
  position: relative;
  margin-bottom: 6px;
}

.source-points {
  position: relative;
  height: 100%;
}

.source-point {
  position: absolute;
  width: 16px;
  height: 16px;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  transform: translate(-50%, -50%);
  font-size: 10px;
}

.flow-line {
  position: absolute;
  height: 1px;
  background: rgba(245, 108, 108, 0.5);
  transform-origin: left center;
}

.analysis-results-compact {
  display: flex;
  flex-direction: column;
  gap: 4px;
}

.analysis-results-compact .result-item {
  padding: 4px;
  background: rgba(0, 0, 0, 0.2);
  border-radius: 4px;
}

.analysis-results-compact .result-title {
  font-size: 10px;
  font-weight: 600;
  color: #fff;
}

.analysis-results-compact .result-desc {
  font-size: 9px;
  color: #8a9bb5;
}

/* ===== 右侧仪表盘行 ===== */
.dashboard-row {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 8px;
  flex: 0 0 110px;
}

.radar-card, .trend-card {
  height: 100%;
}

.radar-container {
  display: flex;
  justify-content: center;
  height: 90px;
}

.radar-chart {
  width: 90px;
  height: 90px;
}

.trend-chart {
  height: 90px;
}

/* ===== 参数状态行 ===== */
.params-status-row {
  display: flex;
  gap: 6px;
  flex: 0 0 40px;
}

.param-status-item {
  flex: 1;
  background: rgba(0, 0, 0, 0.2);
  border-radius: 4px;
  padding: 4px;
}

.param-name {
  font-size: 8px;
  color: #8a9bb5;
  display: block;
}

.param-value {
  font-size: 10px;
  font-weight: 600;
  display: block;
  margin: 2px 0;
}

.param-progress {
  height: 2px;
  background: rgba(64, 158, 255, 0.1);
  border-radius: 1px;
  overflow: hidden;
}

.progress-fill {
  height: 100%;
  transition: width 0.3s;
}

.progress-fill.success { background: #67c23a; }
.progress-fill.warning { background: #e6a23c; }
.progress-fill.danger { background: #f56c6c; }

/* ===== 信息卡片行 ===== */
.info-cards-row {
  display: grid;
  grid-template-columns: 1.1fr 1.1fr 0.8fr;
  gap: 8px;
  flex: 1;
  min-height: 0;
  overflow: hidden;
}

.warning-card, .treatment-card, .carbon-effect-card {
  height: 100%;
}

/* 预警列表 */
.warning-list {
  display: flex;
  flex-direction: column;
  gap: 4px;
}

.warning-item {
  padding: 6px;
  background: rgba(0, 0, 0, 0.2);
  border-radius: 4px;
  border-left: 2px solid;
}

.warning-item.danger { border-left-color: #f56c6c; }
.warning-item.warning { border-left-color: #e6a23c; }

.warning-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 2px;
}

.warning-loc {
  font-size: 10px;
  font-weight: 600;
  color: #fff;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
  max-width: 100px;
}

.warning-detail {
  display: flex;
  gap: 4px;
  margin-bottom: 4px;
  font-size: 9px;
}

.warning-param {
  color: #8a9bb5;
}

.warning-value {
  color: #f56c6c;
  font-weight: 600;
}

.warning-actions {
  display: flex;
  gap: 4px;
}

/* 处理建议 */
.plan-item {
  padding: 6px;
  background: rgba(0, 0, 0, 0.2);
  border-radius: 4px;
  margin-bottom: 4px;
}

.plan-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 2px;
}

.plan-title {
  font-size: 10px;
  font-weight: 600;
  color: #fff;
}

.plan-target {
  font-size: 9px;
  color: #8a9bb5;
  margin-bottom: 2px;
}

.plan-params {
  font-size: 9px;
  margin-bottom: 2px;
}

.step-item {
  font-size: 8px;
  color: #8a9bb5;
  margin-bottom: 1px;
}

.plan-actions {
  display: flex;
  justify-content: flex-end;
  margin-top: 4px;
}

/* 碳足迹卡片 */
.carbon-stats {
  display: flex;
  align-items: baseline;
  gap: 6px;
  margin-bottom: 6px;
}

.carbon-main {
  display: flex;
  align-items: baseline;
  gap: 2px;
}

.carbon-value {
  font-size: 16px;
  font-weight: 700;
  color: #00ffff;
}

.carbon-unit {
  font-size: 8px;
  color: #8a9bb5;
}

.carbon-label {
  font-size: 8px;
  color: #8a9bb5;
  margin-left: 2px;
}

.carbon-reduction {
  font-size: 9px;
  padding: 2px 4px;
  border-radius: 4px;
  background: rgba(103, 194, 58, 0.1);
  color: #67c23a;
}

.effect-stats {
  display: flex;
  gap: 8px;
  margin-bottom: 6px;
}

.effect-item {
  display: flex;
  flex-direction: column;
}

.effect-label {
  font-size: 7px;
  color: #8a9bb5;
}

.effect-value {
  font-size: 10px;
  font-weight: 600;
  color: #fff;
}

.effect-value.success { color: #67c23a; }

.carbon-chart-mini {
  height: 40px;
}

/* ===== 底部参数设置 ===== */
.bottom-section {
  flex-shrink: 0;
}

.param-config-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 6px 12px;
  background: linear-gradient(135deg, rgba(26, 42, 74, 0.8) 0%, rgba(13, 31, 60, 0.9) 100%);
  border-radius: 8px;
  border: 1px solid rgba(64, 158, 255, 0.15);
  cursor: pointer;
}

.expand-icon {
  font-size: 16px;
  color: #8a9bb5;
  transition: transform 0.3s;
}

.expand-icon.expanded {
  transform: rotate(180deg);
}

.param-config-content {
  margin-top: 8px;
  padding: 12px;
  background: linear-gradient(135deg, rgba(26, 42, 74, 0.8) 0%, rgba(13, 31, 60, 0.9) 100%);
  border-radius: 8px;
  border: 1px solid rgba(64, 158, 255, 0.15);
}

.param-config-grid {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 12px;
  margin-bottom: 12px;
}

.param-config-item {
  background: rgba(0, 0, 0, 0.2);
  border-radius: 6px;
  padding: 8px;
}

.config-header-inner {
  display: flex;
  align-items: center;
  gap: 6px;
  margin-bottom: 8px;
  padding-bottom: 4px;
  border-bottom: 1px solid rgba(64, 158, 255, 0.1);
}

.config-icon {
  font-size: 14px;
}

.config-name {
  font-size: 12px;
  font-weight: 600;
  color: #fff;
}

.config-inputs {
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.input-row {
  display: flex;
  flex-direction: column;
  gap: 2px;
}

.input-row label {
  font-size: 9px;
  color: #8a9bb5;
}

.input-with-unit {
  display: flex;
  align-items: center;
  gap: 6px;
}

.input-with-unit :deep(.el-slider) {
  flex: 1;
}

.input-with-unit .value {
  font-size: 10px;
  color: #fff;
  min-width: 40px;
}

.config-actions {
  display: flex;
  justify-content: flex-end;
}

/* ===== 响应式 ===== */
@media (max-width: 1400px) {
  .info-cards-row {
    grid-template-columns: 1fr;
  }
}

@media (max-width: 1200px) {
  .main-content {
    grid-template-columns: 1fr;
    overflow-y: auto;
  }
}
</style>