<template>
  <div class="tailwater-page">
    <!-- 压缩的头部 -->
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
        <el-button size="small" class="action-btn" @click="refreshData" :loading="loading">
          <el-icon><Refresh /></el-icon>
          刷新
        </el-button>
        <el-button size="small" class="action-btn warning" @click="showAlertConfig">
          <el-icon><Bell /></el-icon>
          预警
        </el-button>
        <el-button size="small" class="action-btn primary" @click="exportReport">
          <el-icon><Download /></el-icon>
          导出
        </el-button>
      </div>
    </div>

    <!-- 压缩的KPI卡片 - 2行3列 -->
    <div class="kpi-section">
      <div class="kpi-grid">
        <div class="kpi-card success">
          <div class="kpi-content">
            <div class="kpi-value">{{ kpiData.complianceRate }}%</div>
            <div class="kpi-label">水质达标率</div>
          </div>
          <div class="kpi-trend positive">
            <span class="trend-icon">↑</span>
            <span>+{{ kpiData.complianceTrend }}%</span>
          </div>
        </div>

        <div class="kpi-card danger">
          <div class="kpi-content">
            <div class="kpi-value">{{ kpiData.overflowCount }}</div>
            <div class="kpi-label">超标排放点</div>
          </div>
          <div class="kpi-trend negative">
            <span class="trend-icon">↑</span>
            <span>+{{ kpiData.overflowTrend }}</span>
          </div>
        </div>

        <div class="kpi-card warning">
          <div class="kpi-content">
            <div class="kpi-value">{{ kpiData.warningCount }}</div>
            <div class="kpi-label">预警监测点</div>
          </div>
          <div class="kpi-trend neutral">
            <span class="trend-icon">→</span>
            <span>持平</span>
          </div>
        </div>

        <div class="kpi-card">
          <div class="kpi-content">
            <div class="kpi-value">{{ kpiData.monitorPoints }}</div>
            <div class="kpi-label">监测点位</div>
          </div>
          <div class="kpi-trend positive">
            <span class="trend-icon">↑</span>
            <span>+{{ kpiData.newPoints }}</span>
          </div>
        </div>

        <div class="kpi-card">
          <div class="kpi-content">
            <div class="kpi-value">{{ kpiData.avgCOD }}mg/L</div>
            <div class="kpi-label">平均COD</div>
          </div>
          <div class="kpi-trend positive">
            <span class="trend-icon">↓</span>
            <span>下降</span>
          </div>
        </div>

        <div class="kpi-card">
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

    <!-- 三列布局：左:中:右 = 2:4:2 -->
    <div class="three-col-layout">
      <!-- 左侧列 (2份) - 多参数仪表盘 + 碳足迹监测 -->
      <div class="col-left">
        <!-- 多参数仪表盘卡片 -->
        <div class="radar-chart-card">
          <div class="card-header">
            <h3>📊 多参数仪表盘</h3>
            <el-select v-model="selectedPoint" size="small" style="width: 120px;" @change="updateRadarChart">
              <el-option v-for="point in monitorPoints.slice(0, 4)" :key="point.id" :label="point.name" :value="point.id" />
            </el-select>
          </div>
          <div class="card-body">
            <div class="radar-container">
              <div ref="radarChartRef" class="radar-chart"></div>
            </div>
            <div class="parameter-bars">
              <div class="param-bar" v-for="param in currentParameters" :key="param.name">
                <div class="param-header">
                  <span class="param-name">{{ param.name }}</span>
                  <span class="param-values">
                    <span class="actual" :class="param.status">{{ param.actual }}</span>
                  </span>
                </div>
                <div class="param-progress">
                  <div class="progress-fill" :style="{ width: param.percent + '%' }" :class="param.status"></div>
                </div>
              </div>
            </div>
          </div>
        </div>

        <!-- 碳足迹监测卡片 -->
        <div class="carbon-footprint-card">
          <div class="card-header">
            <h3>🌱 碳足迹监测</h3>
            <el-tag type="success" size="small">实时</el-tag>
          </div>
          <div class="card-body">
            <div class="carbon-main-stat">
              <span class="stat-value">{{ carbonFootprintData.totalEmission }}</span>
              <span class="stat-unit">tCO₂/月</span>
            </div>
            <div class="carbon-sub-stats">
              <div class="sub-stat">
                <span class="sub-label">处理排放</span>
                <span class="sub-value">{{ carbonFootprintData.treatmentEmission }}</span>
              </div>
              <div class="sub-stat">
                <span class="sub-label">能耗排放</span>
                <span class="sub-value">{{ carbonFootprintData.energyEmission }}</span>
              </div>
              <div class="sub-stat highlight">
                <span class="sub-label">减排率</span>
                <span class="sub-value positive">-{{ carbonFootprintData.reductionRate }}%</span>
              </div>
            </div>
            <div ref="carbonChartRef" class="carbon-chart"></div>
          </div>
        </div>
      </div>

   
  <!-- 中间列 (4份) - 监测点分布图 (核心区域) -->
<div class="col-center">
  <div class="map-card full-height">
    <div class="card-header">
      <h3>🗺️ 监测点分布图</h3>
      <div class="map-controls">
        <el-select v-model="mapDisplayMode" size="small" @change="switchMapMode" style="width: 100px;">
          <el-option label="水质等级" value="quality" />
          <el-option label="COD浓度" value="cod" />
          <el-option label="氨氮浓度" value="ammonia" />
        </el-select>
      </div>
    </div>
    <div class="card-body p-0" style="height: calc(100% - 45px); position: relative; overflow: hidden;">
      <!-- 天地图容器 - 作为底图，强制设置宽高和显示 -->
      <div id="tailwater-tianditu-map" style="position: absolute; top: 0; left: 0; width: 100%; height: 100%; z-index: 1; background-color: #1a2a4a;"></div>
      
      <!-- 监测点地图容器（覆盖在天地图上）- 确保显示 -->
      <div class="monitor-map" style="position: absolute; top: 0; left: 0; width: 100%; height: 100%; z-index: 2; pointer-events: auto;">
        <!-- 网格背景（可选，增加科技感） -->
        <div style="position: absolute; top: 0; left: 0; width: 100%; height: 100%; background-image: linear-gradient(rgba(64, 158, 255, 0.05) 1px, transparent 1px), linear-gradient(90deg, rgba(64, 158, 255, 0.05) 1px, transparent 1px); background-size: 40px 40px; pointer-events: none;"></div>
        
        <!-- 监测点 -->
        <div 
          v-for="point in monitorPoints" 
          :key="point.id"
          class="monitor-point"
          :class="getQualityClass(point.quality)"
          :style="{ left: point.x + '%', top: point.y + '%' }"
          @click="handlePointClick(point)"
          @mouseenter="showPointTooltip(point, $event)"
          @mouseleave="hidePointTooltip">
          <div class="point-inner">
            <span class="point-value">{{ getPointValue(point) }}</span>
          </div>
          <div class="point-pulse" v-if="point.quality === 'bad' || point.quality === 'poor'"></div>
        </div>
        
        <!-- 清理船显示 -->
        <div v-for="ship in cleanupShips" :key="ship.id" 
             class="overlay-item"
             :style="{ left: ship.x + '%', top: ship.y + '%' }">
          <div class="ship-marker" :class="getShipStatusClass(ship.status)" @click="handleShipClick(ship)">
            <span class="ship-icon">🚢</span>
          </div>
          <div class="ship-label" v-if="ship.name">{{ ship.name }}</div>
        </div>
      </div>
      
      <!-- 图例 -->
      <div class="map-legend" style="position: absolute; bottom: 10px; left: 10px; z-index: 20; background: rgba(0,0,0,0.7); padding: 8px 12px; border-radius: 6px; border: 1px solid rgba(64,158,255,0.3);">
        <div style="display: flex; gap: 12px; align-items: center;">
          <div style="display: flex; align-items: center; gap: 4px;">
            <span style="display: inline-block; width: 12px; height: 12px; background: #67c23a; border-radius: 50%;"></span>
            <span style="font-size: 10px; color: #fff;">优</span>
          </div>
          <div style="display: flex; align-items: center; gap: 4px;">
            <span style="display: inline-block; width: 12px; height: 12px; background: #409eff; border-radius: 50%;"></span>
            <span style="font-size: 10px; color: #fff;">良</span>
          </div>
          <div style="display: flex; align-items: center; gap: 4px;">
            <span style="display: inline-block; width: 12px; height: 12px; background: #e6a23c; border-radius: 50%;"></span>
            <span style="font-size: 10px; color: #fff;">中</span>
          </div>
          <div style="display: flex; align-items: center; gap: 4px;">
            <span style="display: inline-block; width: 12px; height: 12px; background: #f56c6c; border-radius: 50%;"></span>
            <span style="font-size: 10px; color: #fff;">差</span>
          </div>
          <div style="display: flex; align-items: center; gap: 4px;">
            <span style="display: inline-block; width: 12px; height: 12px; background: #c45656; border-radius: 50%;"></span>
            <span style="font-size: 10px; color: #fff;">劣</span>
          </div>
        </div>
      </div>
    </div>
  </div>
</div>

      <!-- 右侧列 (2份) - 超标预警列表 + 智能处理建议 + 处理效果监测 -->
      <div class="col-right">
        <!-- 超标预警列表卡片 -->
        <div class="warning-list-card">
          <div class="card-header">
            <h3>⚠️ 超标预警</h3>
            <span class="record-count">{{ warningList.length }}条</span>
          </div>
          <div class="card-body">
            <div class="warning-list">
              <div 
                class="warning-item" 
                v-for="item in warningList.slice(0, 3)" 
                :key="item.id"
                :class="item.level"
                @click="handleWarningClick(item)">
                <div class="warning-content">
                  <div class="warning-header">
                    <span class="warning-title">{{ item.location }}</span>
                    <el-tag :type="getWarningTagType(item.level)" size="small" effect="dark">
                      {{ item.level === 'danger' ? '严重' : '轻度' }}
                    </el-tag>
                  </div>
                  <div class="warning-detail">
                    <span class="param-name">{{ item.parameter }}</span>
                    <span class="param-value danger">{{ item.actualValue }}</span>
                  </div>
                  <div class="warning-time">{{ item.time }}</div>
                  <div class="warning-actions">
                    <el-button size="small" type="primary" @click.stop="goToDispose(item)">处置</el-button>
                    <el-button size="small" type="warning" @click.stop="traceSource(item)">溯源</el-button>
                  </div>
                </div>
              </div>
            </div>
          </div>
        </div>

        <!-- 智能处理建议卡片 -->
        <div class="smart-treatment-card">
          <div class="card-header">
            <h3>🤖 智能处理建议</h3>
            <el-tag type="warning" size="small" v-if="activeWarnings.length > 0">
              {{ activeWarnings.length }}项
            </el-tag>
          </div>
          <div class="card-body">
            <div class="treatment-plans">
              <div class="plan-item" v-for="plan in treatmentPlans.slice(0, 2)" :key="plan.id" :class="plan.priority">
                <div class="plan-header">
                  <span class="plan-title">{{ plan.title }}</span>
                  <el-tag :type="plan.priority === 'high' ? 'danger' : 'warning'" size="small">
                    {{ plan.priority === 'high' ? '紧急' : '一般' }}
                  </el-tag>
                </div>
                <div class="plan-target">{{ plan.target }}</div>
                <div class="plan-params">{{ plan.parameter }}: {{ plan.actualValue }}</div>
                <div class="plan-actions">
                  <el-button size="small" type="primary" @click="executePlan(plan)">执行</el-button>
                </div>
              </div>
            </div>
          </div>
        </div>

        <!-- 处理效果监测卡片 -->
        <div class="treatment-effect-card">
          <div class="card-header">
            <h3>📊 处理效果</h3>
          </div>
          <div class="card-body">
            <div class="effect-summary">
              <div class="summary-item">
                <span class="summary-value">{{ treatmentEffectData.successRate }}%</span>
                <span class="summary-label">达标率</span>
              </div>
              <div class="summary-item">
                <span class="summary-value">{{ treatmentEffectData.avgTime }}h</span>
                <span class="summary-label">平均时长</span>
              </div>
            </div>
            <div ref="effectChartRef" class="effect-chart"></div>
          </div>
        </div>
      </div>
    </div>

    <!-- 第二行：空-水-岸协同监测 + 溯源分析 (全宽) -->
    <div class="second-row">
      <!-- 空-水-岸协同监测卡片 -->
      <div class="multi-source-card">
        <div class="card-header">
          <h3>📡 空-水-岸协同监测</h3>
          <div class="layer-switches">
            <el-checkbox v-model="showAirLayer" size="small">空域</el-checkbox>
            <el-checkbox v-model="showWaterLayer" size="small">水域</el-checkbox>
            <el-checkbox v-model="showShoreLayer" size="small">岸线</el-checkbox>
          </div>
        </div>
        <div class="card-body">
          <div class="source-grid">
            <div class="source-section air" v-show="showAirLayer">
              <div class="section-header">
                <span class="section-icon">🚁</span>
                <span class="section-title">无人机航拍</span>
              </div>
              <div class="source-items">
                <div class="source-item" v-for="item in airMonitoringData" :key="item.id">
                  <span class="item-label">{{ item.label }}</span>
                  <span class="item-value" :class="item.status">{{ item.value }}</span>
                </div>
              </div>
            </div>
            
            <div class="source-section water" v-show="showWaterLayer">
              <div class="section-header">
                <span class="section-icon">🚢</span>
                <span class="section-title">无人船采样</span>
              </div>
              <div class="source-items">
                <div class="source-item" v-for="item in waterMonitoringData" :key="item.id">
                  <span class="item-label">{{ item.label }}</span>
                  <span class="item-value" :class="item.status">{{ item.value }}</span>
                </div>
              </div>
            </div>
            
            <div class="source-section shore" v-show="showShoreLayer">
              <div class="section-header">
                <span class="section-icon">🏢</span>
                <span class="section-title">岸基传感器</span>
              </div>
              <div class="source-items">
                <div class="source-item" v-for="item in shoreMonitoringData" :key="item.id">
                  <span class="item-label">{{ item.label }}</span>
                  <span class="item-value" :class="item.status">{{ item.value }}</span>
                </div>
              </div>
            </div>
          </div>
        </div>
      </div>

      <!-- 溯源分析卡片 -->
      <div class="source-analysis-section">
        <div class="card-header">
          <h3>🔍 溯源分析</h3>
          <el-button type="primary" size="small" @click="startSourceAnalysis">开始溯源</el-button>
        </div>
        <div class="card-body">
          <div class="analysis-content">
            <!-- 溯源地图区域 -->
            <div class="source-map-container">
              <div class="source-point" v-for="source in sourcePoints" :key="source.id"
                   :style="{ left: source.x + '%', top: source.y + '%' }"
                   :class="source.type">
                <div class="source-marker">
                  <span class="marker-icon">{{ getSourceIcon(source.type) }}</span>
                </div>
                <div class="source-label">{{ source.name }}</div>
              </div>
              <!-- 流动线 -->
              <div class="flow-line" v-for="flow in flowLines" :key="flow.id"
                   :style="getFlowLineStyle(flow)"></div>
            </div>
            
            <!-- 溯源结果列表 -->
            <div class="result-list">
              <div class="result-item" v-for="(result, index) in sourceResults" :key="index">
                <div class="result-number">{{ index + 1 }}</div>
                <div class="result-content">
                  <div class="result-title">{{ result.title }}</div>
                  <div class="result-desc">{{ result.description }}</div>
                  <div class="result-evidence">{{ result.evidence }}</div>
                </div>
              </div>
            </div>
          </div>
        </div>
      </div>
    </div>

    <!-- 点详情弹窗 -->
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

    <!-- 溯源分析详情弹窗 -->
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

    <!-- 悬浮提示框 -->
    <div class="point-tooltip" v-show="tooltipVisible" :style="tooltipStyle">
      <div class="tooltip-title">{{ tooltipData.name }}</div>
      <div class="tooltip-row">
        <span class="tooltip-label">水质等级:</span>
        <span class="tooltip-value" :class="getQualityClass(tooltipData.quality)">{{ getQualityText(tooltipData.quality) }}</span>
      </div>
      <div class="tooltip-row">
        <span class="tooltip-label">COD:</span>
        <span class="tooltip-value">{{ tooltipData.cod }} mg/L</span>
      </div>
      <div class="tooltip-row">
        <span class="tooltip-label">氨氮:</span>
        <span class="tooltip-value">{{ tooltipData.ammonia }} mg/L</span>
      </div>
      <div class="tooltip-hint">点击查看详情</div>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted, onUnmounted, nextTick, watch } from 'vue'
import { 
  Refresh, Bell, Download, FullScreen, Link, Position, Upload, Search, Aim, Check, VideoPlay, Edit 
} from '@element-plus/icons-vue'
import { ElMessage } from 'element-plus'
import * as echarts from 'echarts'
import { FenbuMap } from '@/router/fenbutu'

const loading = ref(false)
const currentTime = ref('')
const mapDisplayMode = ref('quality')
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

// 图表引用
const radarChartRef = ref(null)
const trendChartRef = ref(null)
const historyChartRef = ref(null)
const carbonChartRef = ref(null)
const effectChartRef = ref(null)
let radarChart = null
let trendChart = null
let historyChart = null
let carbonChart = null
let effectChart = null

// KPI数据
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

// 监测点数据
const monitorPoints = reactive([])

// 监测设备
const monitoringDevices = reactive([
  { id: 1, type: 'drone', x: 20, y: 30, name: '无人机-01' },
  { id: 2, type: 'ship', x: 50, y: 45, name: '无人船-01' },
  { id: 3, type: 'sensor', x: 70, y: 60, name: '岸基传感器-01' },
  { id: 4, type: 'drone', x: 80, y: 25, name: '无人机-02' },
  { id: 5, type: 'ship', x: 35, y: 65, name: '无人船-02' }
])

// 清理船数据
const cleanupShips = reactive([])

// 污染密度数据
const pollutionDensity = reactive([])

// 空-水-岸监测数据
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

// 当前参数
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

// 预警列表
const warningList = reactive([
  { id: 1, location: '恒兴番禺-主排放口', parameter: 'COD', actualValue: '28.5 mg/L', standardValue: '20 mg/L', exceedRate: 42.5, level: 'danger', time: '2025-07-15 14:30' },
  { id: 2, location: '太二佛山-东排放口', parameter: '氨氮', actualValue: '2.2 mg/L', standardValue: '2 mg/L', exceedRate: 10, level: 'warning', time: '2025-07-15 13:45' },
  { id: 3, location: '恒兴番禺-主排放口', parameter: '总磷', actualValue: '0.65 mg/L', standardValue: '0.5 mg/L', exceedRate: 30, level: 'danger', time: '2025-07-15 14:30' },
  { id: 4, location: '太二佛山-东排放口', parameter: 'COD', actualValue: '24.6 mg/L', standardValue: '20 mg/L', exceedRate: 23, level: 'warning', time: '2025-07-15 12:20' }
])

// 溯源点
const sourcePoints = reactive([
  { id: 1, name: '恒兴番禺-主排放口', type: 'exceed', x: 60, y: 40 },
  { id: 2, name: '养殖区A', type: 'source', x: 55, y: 35 },
  { id: 3, name: '养殖区B', type: 'source', x: 65, y: 45 },
  { id: 4, name: '无人机监测点', type: 'drone', x: 58, y: 38 },
  { id: 5, name: '无人船采样点', type: 'ship', x: 62, y: 42 }
])

// 流动线
const flowLines = reactive([
  { id: 1, x1: 55, y1: 35, x2: 60, y2: 40 },
  { id: 2, id: 2, x1: 65, y1: 45, x2: 60, y2: 40 }
])

// 溯源结果
const sourceResults = reactive([
  { title: '主要污染源定位', description: '通过无人机航拍影像分析，锁定养殖区A为主要污染源头', evidence: '无人机航拍影像' },
  { title: '污染扩散路径', description: '水流方向由西北向东南，污染范围约500米', evidence: '无人船采样数据' },
  { title: '排放时段分析', description: '超标排放主要集中在每日14:00-18:00时段', evidence: '岸基传感器监测记录' }
])

// 碳足迹数据
const carbonFootprintData = reactive({
  totalEmission: 45.8,
  treatmentEmission: 28.5,
  energyEmission: 19.3,
  reductionRate: 15.2,
  monthlyData: [42.1, 44.5, 45.8, 43.2, 41.5, 40.2]
})

// 碳减排建议
const carbonReductionSuggestions = reactive([
  { icon: '☀️', name: '安装光伏发电系统', effect: '8.5tCO₂/月' },
  { icon: '🌿', name: '生态湿地处理', effect: '5.2tCO₂/月' },
  { icon: '⚡', name: '节能增氧设备', effect: '3.8tCO₂/月' },
  { icon: '🔄', name: '循环水系统改造', effect: '4.2tCO₂/月' }
])

// 活跃预警
const activeWarnings = computed(() => warningList.filter(w => w.level === 'danger'))

// 处理方案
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

// 处理效果数据
const treatmentEffectData = reactive({
  successRate: 95.5,
  avgTime: 2.5,
  todayCount: 3
})

// 处理时间线
const treatmentTimeline = reactive([
  { time: '14:30', description: '检测到COD超标', status: 'warning', param: 'COD', value: '28.5 mg/L' },
  { time: '14:35', description: '启动活性炭过滤装置', status: 'processing' },
  { time: '14:50', description: '投放COD去除剂', status: 'processing' },
  { time: '16:30', description: '复检水质', status: 'success', param: 'COD', value: '15.2 mg/L' },
  { time: '16:35', description: '处理完成', status: 'success' }
])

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
// 初始化天地图
const initFenbuMap = async () => {
  try {
    console.log('开始初始化尾水监测天地图...')
    
    // 先加载天地图配置
    await loadTiandituConfig()
    
    // 确保地图容器存在并清除可能的内容
    const mapContainer = document.getElementById('tailwater-tianditu-map')
    if (!mapContainer) {
      console.error('地图容器不存在，ID: tailwater-tianditu-map')
      throw new Error('地图容器不存在')
    }
    
    // 清空容器内容
    mapContainer.innerHTML = ''
    
    // 确保容器有高度
    mapContainer.style.height = '100%'
    mapContainer.style.width = '100%'
    mapContainer.style.backgroundColor = '#1a2a4a'
    
    console.log('地图容器找到，尺寸:', mapContainer.offsetWidth, 'x', mapContainer.offsetHeight)
    console.log('API密钥状态:', fenbuMapConfig.tk ? '已加载' : '为空')
    
    if (!fenbuMapConfig.tk) {
      console.warn('天地图API密钥为空，使用备用地图')
      // 使用纯色背景替代
      mapContainer.style.background = 'linear-gradient(135deg, #0d1f3c 0%, #1a2a4a 100%)'
      mapContainer.style.backgroundImage = 'repeating-linear-gradient(45deg, rgba(64,158,255,0.1) 0px, rgba(64,158,255,0.1) 2px, transparent 2px, transparent 8px)'
      return
    }
    
    // 创建FenbuMap实例
    fenbuMap = new FenbuMap(fenbuMapConfig)
    await fenbuMap.init()
    
    console.log('尾水监测天地图初始化成功')
    
  } catch (error) {
    console.error('尾水监测天地图初始化失败:', error)
    console.log('使用备用地图样式')
    
    // 使用备用地图样式
    const mapContainer = document.getElementById('tailwater-tianditu-map')
    if (mapContainer) {
      mapContainer.style.background = 'linear-gradient(135deg, #0d1f3c 0%, #1a2a4a 100%)'
      mapContainer.style.backgroundImage = 'repeating-linear-gradient(45deg, rgba(64,158,255,0.1) 0px, rgba(64,158,255,0.1) 2px, transparent 2px, transparent 8px)'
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
    
    // 清空原有数据
    monitorPoints.splice(0, monitorPoints.length)
    
    // 转换GeoJSON features为监测点数据
    geojsonData.features.forEach(feature => {
      const properties = feature.properties
      const coordinates = feature.geometry.coordinates
      
      // 将地理坐标转换为屏幕坐标
      const lon = coordinates[0]
      const lat = coordinates[1]
      
      // 广州地区大致范围：经度112-115，纬度22-24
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
    
    // 更新KPI数据中的监测点数量
    kpiData.monitorPoints = monitorPoints.length
    
  } catch (error) {
    console.error('加载监测点GeoJSON数据失败:', error)
  }
}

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
    
    // 清空原有数据
    cleanupShips.splice(0, cleanupShips.length)
    
    // 转换GeoJSON features为清理船数据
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

// 辅助函数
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

const getWarningTagType = (level) => {
  const types = { danger: 'danger', warning: 'warning' }
  return types[level] || 'info'
}

const getWarningLevelText = (level) => {
  const texts = { danger: '严重超标', warning: '轻度超标' }
  return texts[level] || '预警'
}

const getShipStatusClass = (status) => {
  const classes = {
    working: 'ship-working',
    idle: 'ship-idle', 
    offline: 'ship-offline'
  }
  return classes[status] || 'ship-idle'
}

const getFlowLineStyle = (flow) => {
  const dx = flow.x2 - flow.x1
  const dy = flow.y2 - flow.y1
  const length = Math.sqrt(dx * dx + dy * dy) * 3
  const angle = Math.atan2(dy, dx) * 180 / Math.PI
  
  return {
    left: flow.x1 + '%',
    top: flow.y1 + '%',
    width: length + 'px',
    transform: `rotate(${angle}deg)`
  }
}

// 方法
const executePlan = (plan) => {
  ElMessage.success(`正在执行处理方案: ${plan.title}`)
}

const editPlan = (plan) => {
  ElMessage.info(`编辑处理方案: ${plan.title}`)
}

const updateEffectChart = () => {
  initEffectChart()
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
const switchMapMode = () => ElMessage.success(`已切换至${mapDisplayMode.value === 'quality' ? '水质等级' : mapDisplayMode.value === 'cod' ? 'COD浓度' : '氨氮浓度'}视图`)
const toggleFullscreen = () => ElMessage.info('全屏模式')

const toggleLayer = (layer) => {
  const layerNames = { air: '空域', water: '水域', shore: '岸线' }
  ElMessage.success(`${layerNames[layer]}数据图层已更新`)
}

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

const showPointTooltip = (point, event) => {
  tooltipData.value = point
  tooltipVisible.value = true
  tooltipStyle.value = {
    left: event.pageX + 10 + 'px',
    top: event.pageY + 10 + 'px'
  }
}

const hidePointTooltip = () => {
  tooltipVisible.value = false
}

const showDeviceDetail = (device) => {
  ElMessage.info(`查看设备: ${device.name}`)
}

const handleShipClick = (ship) => {
  ElMessage.info(`查看清理船: ${ship.name}`)
}

const updateRadarChart = () => {
  initRadarChart()
}

const goToWarningCenter = () => {
  ElMessage.success('正在跳转至智能预警中心...')
}

const handleWarningClick = (item) => {
  ElMessage.info(`查看预警详情: ${item.location}`)
}

const goToDispose = (item) => {
  ElMessage.success(`正在跳转至处置页面: ${item.location}`)
}

const reportToEnv = (item) => {
  ElMessage.success(`已上报至生态环境部门: ${item.location}`)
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

// 图表初始化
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

const initCarbonChart = () => {
  if (!carbonChartRef.value) return
  
  if (carbonChart) carbonChart.dispose()
  carbonChart = echarts.init(carbonChartRef.value)
  
  const months = ['1月', '2月', '3月', '4月', '5月', '6月']
  const option = {
    tooltip: { trigger: 'axis' },
    grid: { left: '3%', right: '4%', bottom: '3%', top: '10%', containLabel: true },
    xAxis: {
      type: 'category',
      data: months,
      axisLine: { show: false },
      axisTick: { show: false },
      axisLabel: { color: '#a0d0ff', fontSize: 9 }
    },
    yAxis: {
      type: 'value',
      show: false
    },
    series: [
      {
        name: '碳排放',
        type: 'line',
        data: carbonFootprintData.monthlyData,
        lineStyle: { color: '#00ffff', width: 2 },
        areaStyle: { color: 'rgba(0, 255, 255, 0.2)' },
        symbol: 'circle',
        symbolSize: 4,
        itemStyle: { color: '#00ffff' }
      }
    ]
  }
  
  carbonChart.setOption(option)
}

const initEffectChart = () => {
  if (!effectChartRef.value) return
  
  if (effectChart) effectChart.dispose()
  effectChart = echarts.init(effectChartRef.value)
  
  const params = ['COD', '氨氮', '总磷']
  const beforeValues = [28.5, 2.2, 0.65]
  const afterValues = [15.2, 1.5, 0.42]
  
  const option = {
    tooltip: { trigger: 'axis' },
    grid: { left: '3%', right: '4%', bottom: '3%', top: '10%', containLabel: true },
    xAxis: { 
      type: 'category', 
      data: params,
      axisLine: { show: false },
      axisTick: { show: false },
      axisLabel: { color: '#a0d0ff', fontSize: 9 }
    },
    yAxis: {
      type: 'value',
      show: false
    },
    series: [
      {
        name: '处理前',
        type: 'bar',
        data: beforeValues,
        itemStyle: { color: '#f56c6c' },
        barWidth: '40%'
      },
      {
        name: '处理后',
        type: 'bar',
        data: afterValues,
        itemStyle: { color: '#67c23a' },
        barWidth: '40%'
      }
    ]
  }
  
  effectChart.setOption(option)
}

const initHistoryChart = () => {
  if (!historyChartRef.value) return
  
  if (historyChart) historyChart.dispose()
  historyChart = echarts.init(historyChartRef.value)
  
  const dates = []
  const codData = []
  
  for (let i = 29; i >= 0; i--) {
    const date = new Date()
    date.setDate(date.getDate() - i)
    dates.push(`${date.getMonth() + 1}/${date.getDate()}`)
    codData.push(15 + Math.random() * 10)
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
      axisLine: { lineStyle: { color: '#3a3a4a' } },
      axisLabel: { color: '#8a8a9a' },
      splitLine: { lineStyle: { color: '#2a2a3a' } }
    },
    series: [
      { name: 'COD', type: 'line', data: codData, lineStyle: { color: '#f56c6c' }, itemStyle: { color: '#f56c6c' } }
    ]
  }
  
  historyChart.setOption(option)
}

let timer
onMounted(() => {
  updateTime()
  timer = setInterval(updateTime, 5000)
  nextTick(async () => {
    // 加载监测点数据
    await loadMonitorPointsFromGeoJSON()
    // 加载清理船数据
    await loadCleanupShipsFromGeoJSON()
    
    initRadarChart()
    initCarbonChart()
    initEffectChart()
    
    // 稍微延迟一下再初始化天地图，确保DOM完全渲染
    setTimeout(async () => {
      await initFenbuMap()
    }, 200)
  })
})

onUnmounted(() => {
  if (timer) clearInterval(timer)
  if (radarChart) radarChart.dispose()
  if (historyChart) historyChart.dispose()
  if (carbonChart) carbonChart.dispose()
  if (effectChart) effectChart.dispose()
  if (fenbuMap) {
    fenbuMap.destroy()
    fenbuMap = null
  }
})
</script>

<style scoped>
.tailwater-page {
  height: 100vh;
  display: flex;
  flex-direction: column;
  background: linear-gradient(135deg, #0a1628 0%, #1a2a4a 50%, #0d1f3c 100%);
  padding: 12px;
  color: #e0e6ed;
  overflow: hidden;
}

/* ===== 压缩的头部 ===== */
.page-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 12px 16px;
  background: linear-gradient(135deg, rgba(26, 42, 74, 0.9) 0%, rgba(13, 31, 60, 0.95) 100%);
  border-radius: 10px;
  border: 1px solid rgba(64, 158, 255, 0.2);
  flex-shrink: 0;
  margin-bottom: 12px;
}

.header-left {
  display: flex;
  align-items: center;
  gap: 20px;
}

.title-group {
  display: flex;
  flex-direction: column;
  gap: 2px;
}

.page-title {
  font-size: 20px;
  font-weight: 700;
  color: #fff;
  margin: 0;
}

.page-subtitle {
  font-size: 11px;
  color: #8a9bb5;
  margin: 0;
}

.header-stats {
  display: flex;
  align-items: center;
  gap: 15px;
}

.stat-item {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 2px;
}

.stat-value {
  font-size: 14px;
  font-weight: 600;
  color: #fff;
}

.stat-value.online {
  color: #67c23a;
}

.stat-label {
  font-size: 10px;
  color: #8a9bb5;
}

.stat-divider {
  width: 1px;
  height: 30px;
  background: rgba(64, 158, 255, 0.2);
}

.header-right {
  display: flex;
  gap: 8px;
}

.action-btn {
  padding: 6px 12px;
  height: 32px;
  font-size: 12px;
}

/* ===== 压缩的KPI卡片 ===== */
.kpi-section {
  flex-shrink: 0;
  margin-bottom: 12px;
}

.kpi-grid {
  display: grid;
  grid-template-columns: repeat(6, 1fr);
  gap: 10px;
}

.kpi-card {
  position: relative;
  padding: 10px;
  background: linear-gradient(135deg, rgba(26, 42, 74, 0.8) 0%, rgba(13, 31, 60, 0.9) 100%);
  border-radius: 8px;
  border: 1px solid rgba(64, 158, 255, 0.15);
  overflow: hidden;
  min-height: 70px;
  display: flex;
  flex-direction: column;
  justify-content: center;
}

.kpi-content {
  margin-bottom: 4px;
}

.kpi-value {
  font-size: 22px;
  font-weight: 700;
  color: #fff;
  line-height: 1.2;
}

.kpi-label {
  font-size: 11px;
  color: #8a9bb5;
}

.kpi-trend {
  display: flex;
  align-items: center;
  gap: 2px;
  font-size: 10px;
  padding: 2px 6px;
  border-radius: 10px;
  width: fit-content;
}

.kpi-trend.positive {
  background: rgba(103, 194, 58, 0.15);
  color: #67c23a;
}

.kpi-trend.negative {
  background: rgba(245, 108, 108, 0.15);
  color: #f56c6c;
}

.kpi-trend.neutral {
  background: rgba(144, 147, 153, 0.15);
  color: #909399;
}

/* ===== 三列布局：左:中:右 = 2:4:2 ===== */
.three-col-layout {
  flex: 1;
  display: grid;
  grid-template-columns: 2fr 4fr 2fr;
  gap: 12px;
  min-height: 0;
  overflow: hidden;
  margin-bottom: 12px;
}

.col-left,
.col-center,
.col-right {
  min-width: 0;
  min-height: 0;
  overflow: hidden;
  display: flex;
  flex-direction: column;
  gap: 12px;
}

/* ===== 卡片通用样式 ===== */
.map-card,
.radar-chart-card,
.warning-list-card,
.smart-treatment-card,
.treatment-effect-card,
.carbon-footprint-card,
.multi-source-card,
.source-analysis-section {
  background: linear-gradient(135deg, rgba(26, 42, 74, 0.8) 0%, rgba(13, 31, 60, 0.9) 100%);
  border-radius: 8px;
  border: 1px solid rgba(64, 158, 255, 0.15);
  overflow: hidden;
  display: flex;
  flex-direction: column;
}

.full-height {
  height: 100%;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 8px 12px;
  border-bottom: 1px solid rgba(64, 158, 255, 0.1);
  background: rgba(0, 0, 0, 0.2);
  flex-shrink: 0;
}

.card-header h3 {
  margin: 0;
  font-size: 13px;
  font-weight: 600;
  color: #fff;
  display: flex;
  align-items: center;
  gap: 4px;
}

.card-body {
  padding: 10px;
  flex: 1;
  min-height: 0;
  overflow-y: auto;
}

.p-0 {
  padding: 0;
}

/* ===== 中间：地图卡片 ===== */
/* ===== 中间：地图卡片 - 确保地图可见 ===== */
.map-card .card-body {
  height: calc(100% - 45px);
  position: relative;
  overflow: hidden;
  padding: 0;
}

/* 天地图容器 */
#tailwater-tianditu-map {
  position: absolute;
  top: 0;
  left: 0;
  width: 100%;
  height: 100%;
  z-index: 1;
  background-color: #1a2a4a;
}

/* 监测点覆盖层 */
.monitor-map {
  position: absolute;
  top: 0;
  left: 0;
  width: 100%;
  height: 100%;
  z-index: 2;
  pointer-events: auto;
}

/* 监测点样式 */
.monitor-point {
  position: absolute;
  width: 36px;
  height: 36px;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  cursor: pointer;
  transition: all 0.3s ease;
  z-index: 10;
  transform: translate(-50%, -50%);
}

.monitor-point.excellent {
  background: radial-gradient(circle, rgba(103, 194, 58, 0.9) 0%, rgba(103, 194, 58, 0.4) 70%, transparent 100%);
  border: 2px solid #67c23a;
  box-shadow: 0 0 15px rgba(103, 194, 58, 0.5);
}

.monitor-point.good {
  background: radial-gradient(circle, rgba(64, 158, 255, 0.9) 0%, rgba(64, 158, 255, 0.4) 70%, transparent 100%);
  border: 2px solid #409eff;
  box-shadow: 0 0 15px rgba(64, 158, 255, 0.5);
}

.monitor-point.moderate {
  background: radial-gradient(circle, rgba(230, 162, 60, 0.9) 0%, rgba(230, 162, 60, 0.4) 70%, transparent 100%);
  border: 2px solid #e6a23c;
  box-shadow: 0 0 15px rgba(230, 162, 60, 0.5);
}

.monitor-point.poor {
  background: radial-gradient(circle, rgba(245, 108, 108, 0.9) 0%, rgba(245, 108, 108, 0.4) 70%, transparent 100%);
  border: 2px solid #f56c6c;
  box-shadow: 0 0 15px rgba(245, 108, 108, 0.5);
}

.monitor-point.bad {
  background: radial-gradient(circle, rgba(245, 108, 108, 1) 0%, rgba(245, 108, 108, 0.6) 70%, transparent 100%);
  border: 2px solid #f56c6c;
  box-shadow: 0 0 20px rgba(245, 108, 108, 0.8);
}

.point-inner {
  background: rgba(0, 0, 0, 0.7);
  border-radius: 50%;
  width: 26px;
  height: 26px;
  display: flex;
  align-items: center;
  justify-content: center;
}

.point-value {
  font-size: 11px;
  font-weight: 700;
  color: #fff;
}

.point-pulse {
  position: absolute;
  top: 50%;
  left: 50%;
  transform: translate(-50%, -50%);
  width: 100%;
  height: 100%;
  border-radius: 50%;
  background: rgba(245, 108, 108, 0.4);
  animation: point-pulse 2s infinite;
}

@keyframes point-pulse {
  0% { transform: translate(-50%, -50%) scale(1); opacity: 0.6; }
  100% { transform: translate(-50%, -50%) scale(2); opacity: 0; }
}

/* 覆盖层元素 */
.overlay-item {
  position: absolute;
  transform: translate(-50%, -50%);
  z-index: 15;
}

/* 清理船标记 */
.ship-marker {
  width: 30px;
  height: 30px;
  border-radius: 50%;
  background: rgba(0, 0, 0, 0.8);
  border: 2px solid;
  display: flex;
  align-items: center;
  justify-content: center;
  cursor: pointer;
  transition: all 0.3s ease;
}

.ship-marker.ship-working {
  border-color: #67c23a;
  box-shadow: 0 0 15px rgba(103, 194, 58, 0.5);
}

.ship-marker.ship-idle {
  border-color: #409eff;
  box-shadow: 0 0 15px rgba(64, 158, 255, 0.5);
}

.ship-marker.ship-offline {
  border-color: #909399;
  opacity: 0.6;
}

.ship-icon {
  font-size: 14px;
}

.ship-label {
  position: absolute;
  top: 100%;
  left: 50%;
  transform: translateX(-50%);
  white-space: nowrap;
  font-size: 9px;
  color: #a0d0ff;
  margin-top: 4px;
  background: rgba(0, 0, 0, 0.7);
  padding: 2px 6px;
  border-radius: 3px;
}

/* 图例 */
.map-legend {
  position: absolute;
  bottom: 10px;
  left: 10px;
  z-index: 20;
  background: rgba(0, 0, 0, 0.7);
  padding: 8px 12px;
  border-radius: 6px;
  border: 1px solid rgba(64, 158, 255, 0.3);
  pointer-events: none;
}

.legend-bar {
  display: flex;
  height: 6px;
  border-radius: 3px;
  overflow: hidden;
  margin-bottom: 4px;
  width: 150px;
}

.bar-segment {
  flex: 1;
}

.bar-segment.excellent { background: #67c23a; }
.bar-segment.good { background: #409eff; }
.bar-segment.moderate { background: #e6a23c; }
.bar-segment.poor { background: #f56c6c; }
.bar-segment.bad { background: #c45656; }

.legend-labels {
  display: flex;
  justify-content: space-between;
  font-size: 9px;
  color: #a0d0ff;
  gap: 8px;
}

/* ===== 左侧：雷达图卡片 ===== */
.radar-chart {
  height: 150px;
  width: 100%;
}

.radar-container {
  margin-bottom: 10px;
}

.parameter-bars {
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.param-bar {
  background: rgba(0, 0, 0, 0.2);
  border-radius: 4px;
  padding: 6px;
}

.param-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 4px;
}

.param-name {
  font-size: 11px;
  color: #fff;
}

.param-values .actual {
  font-size: 11px;
  font-weight: 600;
}

.param-values .actual.success { color: #67c23a; }
.param-values .actual.warning { color: #e6a23c; }
.param-values .actual.danger { color: #f56c6c; }

.param-progress {
  height: 4px;
  background: rgba(64, 158, 255, 0.1);
  border-radius: 2px;
  overflow: hidden;
}

.progress-fill {
  height: 100%;
  border-radius: 2px;
}

.progress-fill.success { background: #67c23a; }
.progress-fill.warning { background: #e6a23c; }
.progress-fill.danger { background: #f56c6c; }

/* ===== 左侧：碳足迹卡片 ===== */
.carbon-main-stat {
  text-align: center;
  margin-bottom: 8px;
}

.carbon-main-stat .stat-value {
  font-size: 24px;
  font-weight: 700;
  color: #00ffff;
}

.carbon-main-stat .stat-unit {
  font-size: 10px;
  color: #8a9bb5;
  margin-left: 4px;
}

.carbon-sub-stats {
  display: flex;
  flex-direction: column;
  gap: 6px;
  margin-bottom: 8px;
}

.carbon-sub-stats .sub-stat {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 4px 8px;
  background: rgba(0, 40, 80, 0.3);
  border-radius: 4px;
  font-size: 11px;
}

.carbon-sub-stats .sub-stat.highlight {
  background: rgba(0, 255, 136, 0.1);
}

.carbon-sub-stats .sub-value.positive {
  color: #00ff88;
}

.carbon-chart {
  height: 60px;
  width: 100%;
}

/* ===== 右侧：预警列表卡片 ===== */
.warning-list-card .warning-list {
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.warning-item {
  background: rgba(0, 0, 0, 0.2);
  border-radius: 6px;
  overflow: hidden;
  cursor: pointer;
  transition: all 0.3s ease;
  border-left: 2px solid;
}

.warning-item.danger {
  border-left-color: #f56c6c;
}

.warning-item.warning {
  border-left-color: #e6a23c;
}

.warning-content {
  padding: 8px;
}

.warning-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 4px;
}

.warning-title {
  font-size: 12px;
  font-weight: 600;
  color: #fff;
}

.warning-detail {
  display: flex;
  gap: 8px;
  margin-bottom: 4px;
  font-size: 11px;
}

.param-value.danger {
  color: #f56c6c;
  font-weight: 600;
}

.warning-time {
  font-size: 9px;
  color: #8a9bb5;
  margin-bottom: 6px;
}

.warning-actions {
  display: flex;
  gap: 6px;
}

.record-count {
  font-size: 11px;
  color: #8a9bb5;
}

/* ===== 右侧：处理建议卡片 ===== */
.treatment-plans {
  display: flex;
  flex-direction: column;
  gap: 10px;
}

.plan-item {
  background: rgba(0, 40, 80, 0.3);
  border-radius: 6px;
  padding: 8px;
  border-left: 2px solid #e6a23c;
}

.plan-item.high {
  border-left-color: #f56c6c;
}

.plan-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 4px;
}

.plan-title {
  font-size: 12px;
  font-weight: 600;
  color: #fff;
}

.plan-target,
.plan-params {
  font-size: 10px;
  color: #a0d0ff;
  margin-bottom: 2px;
}

.plan-actions {
  display: flex;
  justify-content: flex-end;
  margin-top: 4px;
}

/* ===== 右侧：处理效果卡片 ===== */
.effect-summary {
  display: flex;
  gap: 10px;
  margin-bottom: 8px;
}

.effect-summary .summary-item {
  flex: 1;
  text-align: center;
  padding: 6px;
  background: rgba(0, 40, 80, 0.3);
  border-radius: 4px;
}

.summary-value {
  display: block;
  font-size: 16px;
  font-weight: 700;
  color: #00ffff;
}

.summary-label {
  font-size: 9px;
  color: #8a9bb5;
}

.effect-chart {
  height: 60px;
  width: 100%;
}

/* ===== 第二行布局 ===== */
.second-row {
  flex-shrink: 0;
  display: grid;
  grid-template-columns: 1.5fr 1fr;
  gap: 12px;
  height: 200px;
  overflow: hidden;
}

.multi-source-card,
.source-analysis-section {
  height: 100%;
}

.source-grid {
  display: flex;
  gap: 10px;
  height: 100%;
}

.source-section {
  flex: 1;
  background: rgba(0, 0, 0, 0.2);
  border-radius: 6px;
  padding: 8px;
  min-width: 0;
}

.section-header {
  display: flex;
  align-items: center;
  gap: 6px;
  margin-bottom: 6px;
  padding-bottom: 4px;
  border-bottom: 1px solid rgba(64, 158, 255, 0.1);
}

.section-icon {
  font-size: 14px;
}

.section-title {
  font-size: 11px;
  font-weight: 600;
  color: #fff;
}

.source-items {
  display: flex;
  flex-direction: column;
  gap: 4px;
}

.source-item {
  display: flex;
  justify-content: space-between;
  align-items: center;
  font-size: 10px;
}

.item-label {
  color: #8a9bb5;
}

.item-value {
  font-weight: 600;
  color: #fff;
}

.item-value.success { color: #67c23a; }
.item-value.warning { color: #e6a23c; }

.layer-switches {
  display: flex;
  gap: 8px;
}

/* ===== 溯源分析卡片 ===== */
.source-analysis-section .card-body {
  height: calc(100% - 45px);
  padding: 10px;
}

.analysis-content {
  display: flex;
  gap: 10px;
  height: 100%;
}

.source-map-container {
  flex: 1;
  background: linear-gradient(135deg, #0d1f3c 0%, #1a2a4a 100%);
  border-radius: 6px;
  position: relative;
  min-height: 120px;
  border: 1px solid rgba(64, 158, 255, 0.2);
  overflow: hidden;
}

.source-point {
  position: absolute;
  transform: translate(-50%, -50%);
  z-index: 5;
}

.source-marker {
  width: 26px;
  height: 26px;
  border-radius: 50%;
  background: rgba(0, 0, 0, 0.8);
  border: 2px solid;
  display: flex;
  align-items: center;
  justify-content: center;
  transition: all 0.3s ease;
}

.source-point.exceed .source-marker {
  border-color: #f56c6c;
  box-shadow: 0 0 15px rgba(245, 108, 108, 0.5);
}

.source-point.source .source-marker {
  border-color: #e6a23c;
  box-shadow: 0 0 15px rgba(230, 162, 60, 0.5);
}

.source-point.drone .source-marker {
  border-color: #67c23a;
  box-shadow: 0 0 15px rgba(103, 194, 58, 0.5);
}

.source-point.ship .source-marker {
  border-color: #409eff;
  box-shadow: 0 0 15px rgba(64, 158, 255, 0.5);
}

.marker-icon {
  font-size: 12px;
}

.source-label {
  position: absolute;
  top: 100%;
  left: 50%;
  transform: translateX(-50%);
  white-space: nowrap;
  font-size: 9px;
  color: #a0d0ff;
  margin-top: 4px;
  background: rgba(0, 0, 0, 0.6);
  padding: 2px 6px;
  border-radius: 3px;
}

.flow-line {
  position: absolute;
  height: 2px;
  background: linear-gradient(90deg, rgba(245, 108, 108, 0.8), rgba(245, 108, 108, 0.2));
  transform-origin: left center;
  z-index: 4;
  pointer-events: none;
}

.result-list {
  width: 180px;
  display: flex;
  flex-direction: column;
  gap: 8px;
  overflow-y: auto;
  padding-right: 4px;
}

.result-item {
  display: flex;
  gap: 8px;
  padding: 8px;
  background: rgba(0, 0, 0, 0.25);
  border-radius: 6px;
  border: 1px solid rgba(64, 158, 255, 0.1);
  transition: all 0.2s ease;
}

.result-item:hover {
  background: rgba(0, 40, 80, 0.4);
  border-color: rgba(64, 158, 255, 0.3);
}

.result-number {
  width: 20px;
  height: 20px;
  border-radius: 50%;
  background: linear-gradient(135deg, #409eff, #337ecc);
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 10px;
  font-weight: 600;
  color: #fff;
  flex-shrink: 0;
}

.result-content {
  flex: 1;
  min-width: 0;
}

.result-title {
  font-size: 11px;
  font-weight: 600;
  color: #fff;
  margin-bottom: 2px;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

.result-desc {
  font-size: 9px;
  color: #a0d0ff;
  line-height: 1.3;
  margin-bottom: 2px;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
}

.result-evidence {
  font-size: 8px;
  color: #409eff;
  margin-top: 2px;
}

/* ===== 弹窗样式 ===== */
.point-detail-dialog :deep(.el-dialog__body) {
  padding: 20px;
  max-height: 70vh;
  overflow-y: auto;
}

.point-detail-content {
  display: flex;
  flex-direction: column;
  gap: 20px;
}

.detail-section {
  background: rgba(0, 0, 0, 0.2);
  border-radius: 8px;
  padding: 15px;
}

.section-title {
  font-size: 14px;
  font-weight: 600;
  color: #fff;
  margin-bottom: 12px;
  padding-bottom: 8px;
  border-bottom: 1px solid rgba(64, 158, 255, 0.1);
}

.info-grid {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 12px;
}

.info-item {
  display: flex;
  flex-direction: column;
  gap: 4px;
}

.info-label {
  font-size: 12px;
  color: #8a9bb5;
}

.info-value {
  font-size: 14px;
  font-weight: 600;
  color: #fff;
}

.info-value.excellent { color: #67c23a; }
.info-value.good { color: #409eff; }
.info-value.moderate { color: #e6a23c; }
.info-value.poor { color: #f56c6c; }
.info-value.bad { color: #c45656; }

.params-grid {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 12px;
}

.param-card {
  background: rgba(0, 0, 0, 0.3);
  border-radius: 8px;
  padding: 12px;
  text-align: center;
}

.param-card .param-name {
  font-size: 12px;
  color: #8a9bb5;
  margin-bottom: 6px;
}

.param-card .param-value {
  font-size: 18px;
  font-weight: 700;
  margin-bottom: 4px;
}

.param-card .param-value.success { color: #67c23a; }
.param-card .param-value.danger { color: #f56c6c; }

.param-card .param-standard {
  font-size: 11px;
  color: #8a9bb5;
  margin-bottom: 4px;
}

.param-card .param-status {
  font-size: 11px;
  font-weight: 600;
}

.param-card .param-status.success { color: #67c23a; }
.param-card .param-status.danger { color: #f56c6c; }

.history-chart {
  height: 200px;
}

/* ===== 悬浮提示框 ===== */
.point-tooltip {
  position: fixed;
  background: rgba(0, 0, 0, 0.9);
  border: 1px solid rgba(64, 158, 255, 0.3);
  border-radius: 8px;
  padding: 12px;
  z-index: 9999;
  min-width: 180px;
}

.tooltip-title {
  font-size: 14px;
  font-weight: 600;
  color: #fff;
  margin-bottom: 8px;
  padding-bottom: 6px;
  border-bottom: 1px solid rgba(64, 158, 255, 0.2);
}

.tooltip-row {
  display: flex;
  justify-content: space-between;
  margin-bottom: 4px;
  font-size: 12px;
}

.tooltip-label {
  color: #8a9bb5;
}

.tooltip-value {
  color: #fff;
  font-weight: 500;
}

.tooltip-value.excellent { color: #67c23a; }
.tooltip-value.good { color: #409eff; }
.tooltip-value.moderate { color: #e6a23c; }
.tooltip-value.poor { color: #f56c6c; }
.tooltip-value.bad { color: #c45656; }

.tooltip-hint {
  font-size: 11px;
  color: #409eff;
  margin-top: 8px;
  text-align: center;
}

/* ===== Element UI 覆盖样式 ===== */
:deep(.el-input__wrapper) {
  background: rgba(0, 0, 0, 0.3);
  border: 1px solid rgba(64, 158, 255, 0.2);
  box-shadow: none;
  padding: 0 6px;
  height: 28px;
}

:deep(.el-input__inner) {
  color: #fff;
  font-size: 11px;
  height: 28px;
}

:deep(.el-select .el-input__inner) {
  color: #fff;
}

:deep(.el-button--small) {
  font-size: 11px;
  padding: 5px 10px;
  height: 28px;
}

:deep(.el-tag) {
  font-size: 10px;
  padding: 0 6px;
  height: 20px;
  line-height: 20px;
}

:deep(.el-tag--small) {
  font-size: 9px;
  padding: 0 4px;
  height: 18px;
  line-height: 18px;
}

:deep(.el-checkbox__label) {
  color: #8a9bb5;
  font-size: 11px;
}

/* ===== 滚动条样式 ===== */
::-webkit-scrollbar {
  width: 4px;
  height: 4px;
}

::-webkit-scrollbar-track {
  background: rgba(0, 0, 0, 0.2);
}

::-webkit-scrollbar-thumb {
  background: rgba(64, 158, 255, 0.4);
  border-radius: 4px;
}

::-webkit-scrollbar-thumb:hover {
  background: rgba(64, 158, 255, 0.6);
}

/* ===== 响应式 ===== */
@media (max-width: 1400px) {
  .kpi-grid {
    grid-template-columns: repeat(3, 1fr);
  }

  .three-col-layout {
    grid-template-columns: 2fr 3.5fr 2fr;
  }
}

@media (max-width: 1200px) {
  .three-col-layout {
    grid-template-columns: 1fr;
    overflow-y: auto;
  }

  .col-left,
  .col-center,
  .col-right {
    height: auto;
    min-height: 300px;
  }

  .second-row {
    grid-template-columns: 1fr;
    height: auto;
  }

  .source-grid {
    flex-direction: column;
  }
}
</style>