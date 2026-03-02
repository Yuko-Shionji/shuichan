<template>
  <div class="page-container environment-monitor-page">
    <div class="page-header">
      <div class="header-content">
        <h1 class="page-title">养殖环境智能监测系统</h1>
        <p class="page-subtitle">空-水-岸协同感知 · 多源数据融合 · 智能预警闭环 · AI决策支持</p>
      </div>
      <div class="header-actions">
        <el-button type="primary" :icon="Refresh" @click="refreshData" :loading="loading">实时刷新</el-button>
        <el-button type="warning" :icon="Bell" @click="showAlertCenter">
          预警中心
          <el-badge :value="alertCount" :max="99" v-if="alertCount > 0" />
        </el-button>
        <el-button type="success" :icon="Operation" @click="showBatchOperation">批量操作</el-button>
        <el-button type="info" :icon="Download" @click="exportData">导出数据</el-button>
      </div>
    </div>

    <div class="stats-grid">
      <div class="stat-item env-stat" :class="getParameterStatus('temperature')" @click="showParameterDetail('temperature')">
        <div class="stat-icon">🌡️</div>
        <div class="stat-value">{{ parameters.temperature }}°C</div>
        <div class="stat-label">水温</div>
        <div class="stat-trend" :class="getTrendClass('temperature')">
          {{ trends.temperature > 0 ? '↑' : '↓' }}{{ Math.abs(trends.temperature) }}°C/h
        </div>
        <div class="fusion-badge" v-if="fusionSources.temperature.length > 1">
          <el-tooltip :content="'数据融合: ' + fusionSources.temperature.join(' + ')">
            <el-tag size="small" type="success" effect="dark">融合</el-tag>
          </el-tooltip>
        </div>
      </div>

      <div class="stat-item env-stat" :class="getParameterStatus('oxygen')" @click="showParameterDetail('oxygen')">
        <div class="stat-icon">💨</div>
        <div class="stat-value">{{ parameters.oxygen }} mg/L</div>
        <div class="stat-label">溶解氧</div>
        <div class="stat-trend" :class="getTrendClass('oxygen')">
          {{ trends.oxygen > 0 ? '↑' : '↓' }}{{ Math.abs(trends.oxygen) }}/h
        </div>
        <div class="fusion-badge" v-if="fusionSources.oxygen.length > 1">
          <el-tooltip :content="'数据融合: ' + fusionSources.oxygen.join(' + ')">
            <el-tag size="small" type="success" effect="dark">融合</el-tag>
          </el-tooltip>
        </div>
      </div>

      <div class="stat-item env-stat" :class="getParameterStatus('ph')" @click="showParameterDetail('ph')">
        <div class="stat-icon">🧪</div>
        <div class="stat-value">{{ parameters.ph }}</div>
        <div class="stat-label">pH值</div>
        <div class="stat-trend" :class="getTrendClass('ph')">
          {{ trends.ph > 0 ? '↑' : '↓' }}{{ Math.abs(trends.ph) }}/h
        </div>
        <div class="fusion-badge" v-if="fusionSources.ph.length > 1">
          <el-tooltip :content="'数据融合: ' + fusionSources.ph.join(' + ')">
            <el-tag size="small" type="success" effect="dark">融合</el-tag>
          </el-tooltip>
        </div>
      </div>

      <div class="stat-item env-stat" :class="getParameterStatus('salinity')" @click="showParameterDetail('salinity')">
        <div class="stat-icon">🧂</div>
        <div class="stat-value">{{ parameters.salinity }}‰</div>
        <div class="stat-label">盐度</div>
        <div class="stat-trend" :class="getTrendClass('salinity')">
          {{ trends.salinity > 0 ? '↑' : '↓' }}{{ Math.abs(trends.salinity) }}‰/h
        </div>
        <div class="fusion-badge" v-if="fusionSources.salinity.length > 1">
          <el-tooltip :content="'数据融合: ' + fusionSources.salinity.join(' + ')">
            <el-tag size="small" type="success" effect="dark">融合</el-tag>
          </el-tooltip>
        </div>
      </div>

      <div class="stat-item env-stat warning-stat" @click="showAlertCenter">
        <div class="stat-icon">⚠️</div>
        <div class="stat-value">{{ alertCount }}</div>
        <div class="stat-label">活跃预警</div>
        <div class="stat-trend negative">待处理</div>
      </div>

      <div class="stat-item env-stat">
        <div class="stat-icon">📡</div>
        <div class="stat-value">{{ onlineDevices }}/{{ totalDevices }}</div>
        <div class="stat-label">设备在线</div>
        <div class="stat-trend positive">正常</div>
      </div>
    </div>

    <div class="content-grid env-grid">
      <div class="left-column">
        <div class="tech-card">
          <div class="card-header">
            <h3>🗺️ 监测点位分布热力图</h3>
            <div class="card-actions">
              <el-select v-model="heatmapFilter" size="small" @change="filterHeatmap">
                <el-option label="全部来源" value="all" />
                <el-option label="无人机监测" value="drone" />
                <el-option label="无人船采样" value="ship" />
                <el-option label="岸基传感器" value="shore" />
              </el-select>
            </div>
          </div>
          <div class="card-body">
            <div class="map-container">
              <!-- 天地图容器 -->
              <div id="environment-monitor-map" class="tianditu-map-container" style="width: 100%; height: 100%; position: absolute; top: 0; left: 0; z-index: 1;">
                <div style="text-align: center; padding: 20px; color: #666;">
                  天地图加载中...
                </div>
              </div>
            </div>
            <div class="map-legend">
              <div class="legend-item"><span class="dot excellent"></span>优良</div>
              <div class="legend-item"><span class="dot good"></span>良好</div>
              <div class="legend-item"><span class="dot moderate"></span>一般</div>
              <div class="legend-item"><span class="dot poor"></span>较差</div>
              <div class="legend-item fusion"><span class="fusion-icon">🔗</span>数据融合点</div>
            </div>
          </div>
        </div>

        <div class="tech-card">
          <div class="card-header">
            <h3>📡 空-水-岸协同感知 · 多模态数据融合</h3>
            <div class="card-actions">
              <el-button size="small" type="primary" @click="showFusionAnalysis">融合分析</el-button>
            </div>
          </div>
          <div class="card-body">
            <div class="source-grid">
              <div class="source-item air">
                <div class="source-header">
                  <span class="source-icon">🛸</span>
                  <span class="source-name">无人机监测</span>
                  <el-tag size="small" type="success">在线</el-tag>
                </div>
                <div class="source-stats">
                  <div class="stat"><span class="stat-value">1256</span><span class="stat-label">数据点</span></div>
                  <div class="stat"><span class="stat-value">95%</span><span class="stat-label">覆盖率</span></div>
                  <div class="stat"><span class="stat-value">5min</span><span class="stat-label">更新</span></div>
                </div>
                <div class="source-capabilities">
                  <el-tag size="small" v-for="cap in ['红外热成像', '多光谱扫描', 'AI识别']" :key="cap">{{ cap }}</el-tag>
                </div>
              </div>
              <div class="source-item water">
                <div class="source-header">
                  <span class="source-icon">🚢</span>
                  <span class="source-name">无人船采样</span>
                  <el-tag size="small" type="success">在线</el-tag>
                </div>
                <div class="source-stats">
                  <div class="stat"><span class="stat-value">89</span><span class="stat-label">采样点</span></div>
                  <div class="stat"><span class="stat-value">98%</span><span class="stat-label">精确度</span></div>
                  <div class="stat"><span class="stat-value">实时</span><span class="stat-label">传输</span></div>
                </div>
                <div class="source-capabilities">
                  <el-tag size="small" v-for="cap in ['多点采样', '水质检测', '病原分析']" :key="cap">{{ cap }}</el-tag>
                </div>
              </div>
              <div class="source-item shore">
                <div class="source-header">
                  <span class="source-icon">📹</span>
                  <span class="source-name">岸基监控</span>
                  <el-tag size="small" type="success">在线</el-tag>
                </div>
                <div class="source-stats">
                  <div class="stat"><span class="stat-value">24</span><span class="stat-label">摄像头</span></div>
                  <div class="stat"><span class="stat-value">360°</span><span class="stat-label">范围</span></div>
                  <div class="stat"><span class="stat-value">24h</span><span class="stat-label">监控</span></div>
                </div>
                <div class="source-capabilities">
                  <el-tag size="small" v-for="cap in ['行为分析', '异常预警', '远程控制']" :key="cap">{{ cap }}</el-tag>
                </div>
              </div>
            </div>
            
            <div class="fusion-status">
              <div class="fusion-header">
                <span class="fusion-icon">🔗</span>
                <span class="fusion-title">多模态数据融合状态</span>
                <el-tag size="small" type="success">实时融合中</el-tag>
              </div>
              <div class="fusion-metrics">
                <div class="metric-item">
                  <span class="metric-label">融合数据源</span>
                  <span class="metric-value">{{ fusionMetrics.totalSources }}个</span>
                </div>
                <div class="metric-item">
                  <span class="metric-label">数据对齐率</span>
                  <span class="metric-value">{{ fusionMetrics.alignmentRate }}%</span>
                </div>
                <div class="metric-item">
                  <span class="metric-label">融合准确度</span>
                  <span class="metric-value">{{ fusionMetrics.accuracy }}%</span>
                </div>
                <div class="metric-item">
                  <span class="metric-label">处理延迟</span>
                  <span class="metric-value">{{ fusionMetrics.latency }}ms</span>
                </div>
              </div>
            </div>
          </div>
        </div>
      </div>

      <div class="right-column">
        <div class="tech-card">
          <div class="card-header">
            <h3>📈 多参数趋势分析</h3>
            <div class="card-actions">
              <el-select v-model="trendPeriod" size="small" style="width: 100px;">
                <el-option label="今日" value="today" />
                <el-option label="本周" value="week" />
                <el-option label="本月" value="month" />
              </el-select>
            </div>
          </div>
          <div class="card-body">
            <div ref="trendChartRef" class="chart-container"></div>
          </div>
        </div>

        <div class="tech-card">
          <div class="card-header">
            <h3>⚠️ 预警中心</h3>
            <div class="card-actions">
              <el-checkbox v-model="showFusionOnly" size="small">仅融合预警</el-checkbox>
            </div>
          </div>
          <div class="card-body">
            <div class="alert-list">
              <div 
                class="alert-item" 
                v-for="alert in filteredAlerts" 
                :key="alert.id"
                :class="alert.level">
                <div class="alert-content">
                  <div class="alert-header">
                    <span class="alert-type">{{ alert.type }}</span>
                    <el-tag v-if="alert.fused" size="small" type="success" effect="dark">
                      融合预警
                    </el-tag>
                  </div>
                  <div class="alert-detail">{{ alert.detail }}</div>
                  <div class="alert-fusion-source" v-if="alert.fused">
                    <el-icon><Link /></el-icon>
                    <span>数据融合: {{ alert.fusionSources.join(' + ') }}</span>
                  </div>
                  <div class="alert-meta">
                    <span>{{ alert.location }}</span>
                    <span>{{ alert.time }}</span>
                  </div>
                </div>
                <div class="alert-action">
                  <el-button size="small" type="primary" @click="handleAlert(alert)">立即处理</el-button>
                </div>
              </div>
            </div>
          </div>
        </div>

        <div class="tech-card eco-assessment-card">
          <div class="card-header">
            <h3>🌿 单塘口生态评估</h3>
            <div class="card-actions">
              <el-select v-model="selectedPond" size="small" style="width: 120px;" @change="updatePondAssessment">
                <el-option v-for="pond in pondList" :key="pond.id" :label="pond.name" :value="pond.id" />
              </el-select>
            </div>
          </div>
          <div class="card-body">
            <div class="eco-assessment-content">
              <div class="assessment-score">
                <div class="score-circle" :class="pondAssessment.level">
                  <span class="score-value">{{ pondAssessment.score }}</span>
                  <span class="score-label">分</span>
                </div>
                <div class="score-info">
                  <div class="level-badge" :class="pondAssessment.level">{{ pondAssessment.levelText }}</div>
                  <div class="update-time">更新: {{ pondAssessment.updateTime }}</div>
                </div>
              </div>
              <div class="assessment-dimensions">
                <div class="dimension-item" v-for="dim in pondAssessment.dimensions" :key="dim.name">
                  <div class="dim-header">
                    <span class="dim-name">{{ dim.name }}</span>
                    <span class="dim-score" :class="dim.status">{{ dim.score }}分</span>
                  </div>
                  <el-progress 
                    :percentage="dim.score" 
                    :color="getEcoColor(dim.score)"
                    :show-text="false"
                    :stroke-width="4"
                  />
                  <div class="dim-suggestion" v-if="dim.suggestion">
                    <el-icon><InfoFilled /></el-icon>
                    <span>{{ dim.suggestion }}</span>
                  </div>
                </div>
              </div>
              <div class="assessment-report">
                <div class="report-header">
                  <span class="report-title">📊 评估报告</span>
                  <el-button size="small" type="primary" text @click="exportAssessmentReport">导出</el-button>
                </div>
                <div class="report-content">
                  <div class="report-item" v-for="(item, idx) in assessmentReport" :key="idx">
                    <span class="report-icon">{{ item.icon }}</span>
                    <span class="report-text">{{ item.text }}</span>
                  </div>
                </div>
              </div>
            </div>
          </div>
        </div>

        <div class="tech-card suggestion-card">
          <div class="card-header">
            <h3>💡 智能调水建议</h3>
            <div class="card-actions">
              <el-tag size="small" type="warning">AI生成</el-tag>
            </div>
          </div>
          <div class="card-body">
            <div class="suggestion-list">
              <div 
                class="suggestion-item" 
                v-for="suggestion in waterSuggestions" 
                :key="suggestion.id"
                :class="suggestion.priority">
                <div class="suggestion-header">
                  <span class="suggestion-icon">{{ suggestion.icon }}</span>
                  <span class="suggestion-title">{{ suggestion.title }}</span>
                  <el-tag :type="getPriorityType(suggestion.priority)" size="small">{{ getPriorityText(suggestion.priority) }}</el-tag>
                </div>
                <div class="suggestion-content">{{ suggestion.content }}</div>
                <div class="suggestion-reason">
                  <el-icon><InfoFilled /></el-icon>
                  <span>依据: {{ suggestion.reason }}</span>
                </div>
                <div class="suggestion-actions">
                  <el-button size="small" type="primary" @click="applySuggestion(suggestion)">应用建议</el-button>
                  <el-button size="small" @click="viewSuggestionDetail(suggestion)">详情</el-button>
                </div>
              </div>
            </div>
          </div>
        </div>

        <div class="tech-card inventory-card">
          <div class="card-header">
            <h3>📦 物资库存联动</h3>
            <div class="card-actions">
              <el-button size="small" type="primary" @click="goToInventory">库存管理</el-button>
            </div>
          </div>
          <div class="card-body">
            <div class="inventory-alerts">
              <div class="inventory-item" v-for="item in inventoryAlerts" :key="item.id" :class="item.status">
                <div class="item-info">
                  <span class="item-icon">{{ item.icon }}</span>
                  <span class="item-name">{{ item.name }}</span>
                  <el-tag :type="item.status === 'low' ? 'danger' : 'warning'" size="small">
                    {{ item.status === 'low' ? '库存不足' : '即将不足' }}
                  </el-tag>
                </div>
                <div class="item-stock">
                  <span class="current">当前: {{ item.current }}{{ item.unit }}</span>
                  <span class="min">安全库存: {{ item.minStock }}{{ item.unit }}</span>
                </div>
                <div class="item-suggestion">
                  <el-icon><ShoppingCart /></el-icon>
                  <span>{{ item.suggestion }}</span>
                </div>
                <el-button size="small" type="primary" @click="quickPurchase(item)">快速采购</el-button>
              </div>
            </div>
          </div>
        </div>
      </div>
    </div>

    <el-dialog v-model="showFusionDialog" title="多模态数据融合分析" width="800px" class="fusion-dialog">
      <div class="fusion-analysis">
        <div class="analysis-header">
          <h4>数据融合分析报告</h4>
          <span class="analysis-time">生成时间: {{ new Date().toLocaleString() }}</span>
        </div>
        <div class="analysis-content">
          <div class="analysis-item">
            <div class="item-label">融合数据源数量</div>
            <div class="item-value">{{ fusionMetrics.totalSources }}个</div>
          </div>
          <div class="analysis-item">
            <div class="item-label">数据时空对齐率</div>
            <div class="item-value">{{ fusionMetrics.alignmentRate }}%</div>
          </div>
          <div class="analysis-item">
            <div class="item-label">特征融合准确度</div>
            <div class="item-value">{{ fusionMetrics.accuracy }}%</div>
          </div>
          <div class="analysis-item">
            <div class="item-label">异常检测数量</div>
            <div class="item-value">{{ fusionMetrics.anomalies }}个</div>
          </div>
        </div>
        <div class="fusion-sources-detail">
          <h5>参与融合的数据源</h5>
          <div class="sources-list">
            <div class="source-detail" v-for="source in fusionSourcesDetail" :key="source.id">
              <span class="source-type">{{ source.type }}</span>
              <span class="source-name">{{ source.name }}</span>
              <span class="source-weight">权重: {{ source.weight }}%</span>
              <el-tag size="small" :type="source.status === 'active' ? 'success' : 'info'">
                {{ source.status === 'active' ? '活跃' : '休眠' }}
              </el-tag>
            </div>
          </div>
        </div>
      </div>
    </el-dialog>

    <el-dialog v-model="showSuggestionDialog" title="建议详情" width="600px">
      <div class="suggestion-detail" v-if="currentSuggestion">
        <el-descriptions :column="1" border>
          <el-descriptions-item label="建议类型">{{ currentSuggestion.title }}</el-descriptions-item>
          <el-descriptions-item label="优先级">{{ getPriorityText(currentSuggestion.priority) }}</el-descriptions-item>
          <el-descriptions-item label="详细说明">{{ currentSuggestion.content }}</el-descriptions-item>
          <el-descriptions-item label="生成依据">{{ currentSuggestion.reason }}</el-descriptions-item>
          <el-descriptions-item label="预期效果">{{ currentSuggestion.expectedEffect }}</el-descriptions-item>
        </el-descriptions>
      </div>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted, onUnmounted, nextTick } from 'vue'
import { Refresh, Bell, Download, Operation, Link, InfoFilled, ShoppingCart } from '@element-plus/icons-vue'
import { ElMessage } from 'element-plus'
import * as echarts from 'echarts'
import { TiandituMap } from '@/router/relitu'

const loading = ref(false)
const alertCount = ref(5)
const onlineDevices = ref(18)
const totalDevices = ref(20)
const heatmapFilter = ref('all')
const trendPeriod = ref('today')
const showFusionOnly = ref(false)
const showFusionDialog = ref(false)
const showSuggestionDialog = ref(false)
const currentSuggestion = ref(null)

// 地图相关
let tiandituMap = null
let mapConfig = {
  containerId: 'environment-monitor-map',
  center: { lon: 113.2644, lat: 23.1291 }, // 广州中心
  zoom: 10,
  tk: '' // 天地图API密钥（将从config.json加载）
}

// 加载天地图配置
const loadTiandituConfig = async () => {
  try {
    const response = await fetch('/data/config.json')
    if (!response.ok) {
      throw new Error('配置文件加载失败')
    }
    const config = await response.json()
    if (config.tianditu && config.tianditu.tk) {
      mapConfig.tk = config.tianditu.tk
      console.log('天地图配置加载成功')
    } else {
      console.warn('配置文件中未找到天地图API密钥')
    }
  } catch (error) {
    console.error('加载天地图配置失败:', error)
  }
}

const parameters = reactive({
  temperature: 25.2,
  oxygen: 6.5,
  ph: 7.9,
  salinity: 28.5
})

const trends = reactive({
  temperature: 0.3,
  oxygen: -0.2,
  ph: 0.1,
  salinity: 0.2
})

const fusionSources = reactive({
  temperature: ['岸基传感器', '无人船采样'],
  oxygen: ['岸基传感器', '无人船采样', '无人机红外'],
  ph: ['岸基传感器', '无人船采样'],
  salinity: ['岸基传感器', '无人船采样']
})

const selectedPond = ref('pond1')

const pondList = reactive([
  { id: 'pond1', name: 'A区1号塘' },
  { id: 'pond2', name: 'A区2号塘' },
  { id: 'pond3', name: 'B区1号塘' },
  { id: 'pond4', name: 'B区2号塘' },
  { id: 'pond5', name: 'C区1号塘' }
])

const pondAssessment = reactive({
  score: 85,
  level: 'good',
  levelText: '良好',
  updateTime: '10:30',
  dimensions: [
    { name: '水质环境', score: 88, status: 'good', suggestion: null },
    { name: '养殖密度', score: 75, status: 'warning', suggestion: '养殖密度偏高，建议适时分塘' },
    { name: '排污状况', score: 82, status: 'good', suggestion: null },
    { name: '生态平衡', score: 90, status: 'good', suggestion: null }
  ]
})

const assessmentReport = reactive([
  { icon: '✅', text: '水质环境整体良好，各项指标正常' },
  { icon: '⚠️', text: '养殖密度偏高(15尾/m³)，建议适时分塘' },
  { icon: '✅', text: '尾水排放达标，符合环保要求' },
  { icon: '💡', text: '建议增加生态浮床面积，提升自净能力' }
])

const getEcoColor = (score) => {
  if (score >= 90) return '#67C23A'
  if (score >= 80) return '#409EFF'
  if (score >= 70) return '#E6A23C'
  return '#F56C6C'
}

const updatePondAssessment = (pondId) => {
  const assessments = {
    pond1: { score: 85, level: 'good', levelText: '良好' },
    pond2: { score: 78, level: 'warning', levelText: '一般' },
    pond3: { score: 92, level: 'excellent', levelText: '优秀' },
    pond4: { score: 72, level: 'warning', levelText: '一般' },
    pond5: { score: 68, level: 'danger', levelText: '较差' }
  }
  const assessment = assessments[pondId] || assessments.pond1
  pondAssessment.score = assessment.score
  pondAssessment.level = assessment.level
  pondAssessment.levelText = assessment.levelText
}

const exportAssessmentReport = () => {
  ElMessage.success('生态评估报告导出成功')
}

const fusionMetrics = reactive({
  totalSources: 12,
  alignmentRate: 96.5,
  accuracy: 94.2,
  latency: 150,
  anomalies: 3
})

const monitorPoints = reactive([])

// 从GeoJSON文件加载监测点数据
const loadMonitorPointsFromGeoJSON = async () => {
  try {
    const response = await fetch('/data/precision-breeding-geojson/monitor_points.geojson')
    if (!response.ok) {
      throw new Error('监测点GeoJSON文件加载失败')
    }
    
    const geojsonData = await response.json()
    
    // 清空现有数据
    monitorPoints.length = 0
    
    // 转换GeoJSON数据
    geojsonData.features.forEach(feature => {
      // 广州中心坐标
      const centerLon = 113.2644
      const centerLat = 23.1291
      
      const point = {
        id: feature.properties.id,
        name: feature.properties.name,
        x: 50 + (feature.geometry.coordinates[0] - centerLon) * 10000, // 转换为屏幕坐标
        y: 50 + (feature.geometry.coordinates[1] - centerLat) * 10000, // 转换为屏幕坐标
        qualityClass: feature.properties.qualityClass,
        source: feature.properties.source,
        fused: feature.properties.fused,
        sources: feature.properties.sources,
        // 保存原始地理坐标
        lon: feature.geometry.coordinates[0],
        lat: feature.geometry.coordinates[1]
      }
      monitorPoints.push(point)
    })
    
    console.log('监测点GeoJSON数据加载成功，共', monitorPoints.length, '个点')
    
    // 更新热力图
    updateHeatmap()
    
  } catch (error) {
    console.error('加载监测点GeoJSON数据失败:', error)
  }
}

const alerts = reactive([
  { id: 1, type: '溶解氧偏低', detail: 'A区溶解氧浓度低于标准值(5mg/L)，当前6.5mg/L', location: 'A区1号点', time: '10:30', level: 'warning', fused: true, fusionSources: ['岸基传感器', '无人船采样'] },
  { id: 2, type: '水温异常', detail: 'B区水温超出正常范围(22-28°C)，当前29.5°C', location: 'B区2号点', time: '09:45', level: 'danger', fused: true, fusionSources: ['岸基传感器', '无人机红外'] },
  { id: 3, type: 'pH值波动', detail: 'C区pH值波动较大，可能影响鱼群健康', location: 'C区1号点', time: '08:20', level: 'info', fused: false, fusionSources: [] },
  { id: 4, type: '氨氮超标预警', detail: 'A区氨氮浓度接近预警阈值', location: 'A区2号点', time: '07:50', level: 'warning', fused: true, fusionSources: ['无人船采样', '岸基传感器'] }
])

const waterSuggestions = reactive([
  { 
    id: 1, 
    icon: '💨', 
    title: '增氧建议', 
    content: '溶解氧偏低，建议开启增氧机并投放增氧剂，预计3小时后恢复正常水平', 
    reason: '融合岸基传感器+无人船采样数据，溶解氧持续下降趋势',
    priority: 'high',
    expectedEffect: '预计3小时内溶解氧提升至7mg/L以上'
  },
  { 
    id: 2, 
    icon: '🌡️', 
    title: '降温措施', 
    content: '水温偏高，建议增加换水量或开启遮阳设施，降低水温2-3°C', 
    reason: '无人机红外热成像+岸基传感器数据融合分析',
    priority: 'medium',
    expectedEffect: '预计2小时内水温降至27°C以下'
  },
  { 
    id: 3, 
    icon: '🧪', 
    title: 'pH调节', 
    content: 'pH值波动较大，建议使用生石灰调节，保持pH在7.5-8.5范围内', 
    reason: '多源数据融合显示pH值存在周期性波动',
    priority: 'low',
    expectedEffect: '预计4小时内pH稳定在8.0左右'
  }
])

const inventoryAlerts = reactive([
  { id: 1, icon: '🧴', name: '增氧剂', current: 15, minStock: 50, unit: 'kg', status: 'low', suggestion: '建议采购50kg增氧剂，预计可用15天' },
  { id: 2, icon: '🧱', name: '生石灰', current: 80, minStock: 100, unit: 'kg', status: 'warning', suggestion: '建议采购100kg生石灰，用于pH调节' },
  { id: 3, icon: '🐟', name: '饲料', current: 500, minStock: 800, unit: 'kg', status: 'low', suggestion: '库存仅够3天投喂，建议紧急采购2000kg' }
])

const fusionSourcesDetail = reactive([
  { id: 1, type: '🛸 无人机', name: '恒兴惠州无人机01', weight: 30, status: 'active' },
  { id: 2, type: '🚢 无人船', name: '太二河源无人船01', weight: 35, status: 'active' },
  { id: 3, type: '📡 岸基传感器', name: 'A区传感器组', weight: 35, status: 'active' }
])

const trendChartRef = ref(null)
let trendChart = null

const filteredMonitorPoints = computed(() => {
  if (heatmapFilter.value === 'all') return monitorPoints
  
  // 映射筛选值到对应的来源名称
  const sourceMap = {
    'drone': '无人机',
    'ship': '无人船',
    'shore': '岸基'
  }
  
  const sourceName = sourceMap[heatmapFilter.value]
  if (!sourceName) return monitorPoints
  
  // 筛选sources数组中包含对应来源的点位
  return monitorPoints.filter(p => {
    return p.sources && p.sources.some(source => 
      source.includes(sourceName)
    )
  })
})

const filteredAlerts = computed(() => {
  if (showFusionOnly.value) return alerts.filter(a => a.fused)
  return alerts
})

const getParameterStatus = (key) => {
  const value = parameters[key]
  const thresholds = {
    temperature: { min: 22, max: 28 },
    oxygen: { min: 5, max: 10 },
    ph: { min: 7.5, max: 8.5 },
    salinity: { min: 25, max: 32 }
  }
  const t = thresholds[key]
  if (!t) return ''
  if (value < t.min || value > t.max) return 'danger'
  return ''
}

const getTrendClass = (key) => {
  return trends[key] > 0 ? 'positive' : 'negative'
}

const getPriorityType = (priority) => {
  const map = { high: 'danger', medium: 'warning', low: 'info' }
  return map[priority] || 'info'
}

const getPriorityText = (priority) => {
  const map = { high: '紧急', medium: '重要', low: '一般' }
  return map[priority] || '一般'
}

// 初始化天地图
const initTiandituMap = async () => {
  try {
    console.log('开始初始化天地图...')
    
    // 先加载天地图配置
    await loadTiandituConfig()
    
    // 确保地图容器存在
    const mapContainer = document.getElementById('environment-monitor-map')
    if (!mapContainer) {
      throw new Error('地图容器不存在')
    }
    
    // 创建TiandituMap实例
    tiandituMap = new TiandituMap(mapConfig)
    await tiandituMap.init()
    
    console.log('天地图初始化成功')
    
    // 添加热力图层
    await updateHeatmap()
    
  } catch (error) {
    console.error('天地图初始化失败:', error)
    ElMessage.error(`天地图加载失败: ${error.message}`)
  }
}

// 更新热力图
const updateHeatmap = async () => {
  if (!tiandituMap) return
  
  try {
    // 准备热力图数据
    const heatmapData = filteredMonitorPoints.value.map(point => {
      // 根据质量等级设置密度值
      let density = 20
      switch (point.qualityClass) {
        case 'excellent': density = 30
        case 'good': density = 50
        case 'moderate': density = 70
        case 'poor': density = 90
      }
      
      // 使用从GeoJSON加载的真实地理坐标
      const lon = point.lon || (mapConfig.center.lon + (point.x - 50) * 0.01)
      const lat = point.lat || (mapConfig.center.lat + (point.y - 50) * 0.01)
      
      return {
        lon: lon,
        lat: lat,
        density: density,
        name: point.name,
        qualityClass: point.qualityClass,
        fused: point.fused,
        sources: point.sources
      }
    })
    
    // 清除现有标记和热力图层
    if (tiandituMap.clearMarkers) {
      tiandituMap.clearMarkers()
    }
    
    // 清除热力图层（如果有此方法）
    if (tiandituMap.clearHeatmapLayer) {
      tiandituMap.clearHeatmapLayer()
    }
    
    // 直接清除所有覆盖物（确保彻底清除）
    if (tiandituMap.map && tiandituMap.map.getOverlays) {
      const overlays = tiandituMap.map.getOverlays()
      overlays.forEach(overlay => {
        tiandituMap.map.removeOverLay(overlay)
      })
    }
    
    // 添加热力图层
    await tiandituMap.addHeatmapLayer(heatmapData)
    console.log('热力图更新成功，共', heatmapData.length, '个点')
    
    // 添加自定义标记（保持原来的融合源图标样式）
    addCustomMarkers(heatmapData)
    
  } catch (error) {
    console.error('更新热力图失败:', error)
  }
}

// 添加自定义标记，保持原来的融合源图标样式
const addCustomMarkers = (heatmapData) => {
  if (!tiandituMap || !tiandituMap.map || !window.T) return
  
  heatmapData.forEach(point => {
    // 根据质量等级设置颜色
    let markerColor = '#409eff'
    if (point.qualityClass === 'excellent') {
      markerColor = '#27ae60' // 绿色
    } else if (point.qualityClass === 'good') {
      markerColor = '#2ecc71' // 青绿色
    } else if (point.qualityClass === 'moderate') {
      markerColor = '#f1c40f' // 黄色
    } else if (point.qualityClass === 'poor') {
      markerColor = '#e74c3c' // 红色
    }
    
    // 根据质量等级设置融合源图标颜色
    let fusionColor = '#00ffff' // 默认蓝色
    if (point.qualityClass === 'excellent') {
      fusionColor = '#4ade80' // 绿色
    } else if (point.qualityClass === 'good') {
      fusionColor = '#60a5fa' // 蓝色
    } else if (point.qualityClass === 'moderate') {
      fusionColor = '#fbbf24' // 黄色
    } else if (point.qualityClass === 'poor') {
      fusionColor = '#f87171' // 红色
    }
    
    // 创建SVG图标
    const svgContent = `
      <svg xmlns="http://www.w3.org/2000/svg" width="40" height="40" viewBox="0 0 40 40">
        <!-- 圆形背景 -->
        <circle cx="20" cy="20" r="15" fill="${markerColor}" stroke="#fff" stroke-width="2"/>
        <!-- 文本 -->
        <text x="20" y="25" text-anchor="middle" fill="#fff" font-size="12" font-weight="bold">${point.name.substring(0, 2)}</text>
        ${point.fused ? `
          <!-- 融合源指示器 -->
          <circle cx="30" cy="10" r="5" fill="${fusionColor}">
            <animate attributeName="opacity" values="0.5;1;0.5" dur="1.5s" repeatCount="indefinite"/>
            <animate attributeName="r" values="5;6;5" dur="1.5s" repeatCount="indefinite"/>
          </circle>
        ` : ''}
      </svg>
    `
    
    // 创建自定义图标
    const icon = new window.T.Icon({
      iconUrl: `data:image/svg+xml;charset=utf-8,${encodeURIComponent(svgContent)}`,
      iconSize: new window.T.Point(40, 40),
      iconAnchor: new window.T.Point(20, 20)
    })
    
    // 创建标记
    const marker = new window.T.Marker(
      new window.T.LngLat(point.lon, point.lat),
      { icon: icon }
    )
    
    // 绑定点击事件
    marker.addEventListener('click', () => {
      if (point.fused && point.sources && point.sources.length > 0) {
        ElMessage.success(`${point.name} - 融合数据源: ${point.sources.join(', ')}`)
      } else {
        ElMessage.success(`已选择: ${point.name}`)
      }
    })
    
    // 添加到地图
    tiandituMap.map.addOverLay(marker)
  })
}

const refreshData = () => {
  loading.value = true
  setTimeout(() => {
    parameters.temperature = 25 + Math.random() * 2
    parameters.oxygen = 6 + Math.random() * 1
    parameters.ph = 7.8 + Math.random() * 0.3
    parameters.salinity = 28 + Math.random() * 2
    loading.value = false
    ElMessage.success('数据已刷新')
    
    // 刷新热力图
    updateHeatmap()
  }, 1000)
}

const showAlertCenter = () => ElMessage.info('预警中心已打开')
const showBatchOperation = () => ElMessage.info('批量操作')
const exportData = () => ElMessage.success('数据导出成功')
const selectPoint = (point) => ElMessage.success(`已选择: ${point.name} (融合数据源: ${point.sources.join(', ')})`)
const filterHeatmap = () => {
  ElMessage.success('热力图已筛选')
  // 更新热力图
  updateHeatmap()
}
const showFusionAnalysis = () => { showFusionDialog.value = true }
const goToInventory = () => ElMessage.info('跳转至库存管理')

const showParameterDetail = (param) => {
  ElMessage.info(`查看${param}详细数据，融合来源: ${fusionSources[param].join(', ')}`)
}

const handleAlert = (alert) => {
  ElMessage.success(`正在处理预警: ${alert.type}`)
}

const applySuggestion = (suggestion) => {
  ElMessage.success(`已应用建议: ${suggestion.title}`)
}

const viewSuggestionDetail = (suggestion) => {
  currentSuggestion.value = suggestion
  showSuggestionDialog.value = true
}

const quickPurchase = (item) => {
  ElMessage.success(`已发起${item.name}采购申请`)
}

const initTrendChart = () => {
  if (!trendChartRef.value) return
  trendChart = echarts.init(trendChartRef.value)
  const option = {
    backgroundColor: 'transparent',
    tooltip: { trigger: 'axis' },
    legend: {
      data: ['水温', '溶解氧', 'pH值', '盐度'],
      textStyle: { color: '#a0d0ff' }
    },
    grid: { left: '3%', right: '4%', bottom: '3%', containLabel: true },
    xAxis: {
      type: 'category',
      boundaryGap: false,
      data: ['00:00', '04:00', '08:00', '12:00', '16:00', '20:00', '24:00'],
      axisLine: { lineStyle: { color: '#304056' } },
      axisLabel: { color: '#a0d0ff' }
    },
    yAxis: {
      type: 'value',
      axisLine: { lineStyle: { color: '#304056' } },
      axisLabel: { color: '#a0d0ff' },
      splitLine: { lineStyle: { color: '#304056' } }
    },
    series: [
      { name: '水温', type: 'line', smooth: true, data: [24, 24.5, 25, 25.5, 26, 25.5, 25], lineStyle: { color: '#f56c6c' }, itemStyle: { color: '#f56c6c' } },
      { name: '溶解氧', type: 'line', smooth: true, data: [6.2, 6.5, 6.8, 6.5, 6.3, 6.6, 6.5], lineStyle: { color: '#67c23a' }, itemStyle: { color: '#67c23a' } },
      { name: 'pH值', type: 'line', smooth: true, data: [7.8, 7.9, 8.0, 7.9, 7.8, 7.9, 7.9], lineStyle: { color: '#409eff' }, itemStyle: { color: '#409eff' } },
      { name: '盐度', type: 'line', smooth: true, data: [28, 28.2, 28.5, 28.8, 28.5, 28.3, 28.5], lineStyle: { color: '#e6a23c' }, itemStyle: { color: '#e6a23c' } }
    ]
  }
  trendChart.setOption(option)
}

onMounted(() => {
  nextTick(async () => {
    initTrendChart()
    // 加载监测点GeoJSON数据
    await loadMonitorPointsFromGeoJSON()
    // 初始化天地图
    await initTiandituMap()
  })
})

onUnmounted(() => {
  if (trendChart) trendChart.dispose()
  // 销毁地图
  if (tiandituMap) {
    tiandituMap.clearMarkers()
    tiandituMap.clearHeatmap()
  }
})
</script>

<style scoped>
@import '@/styles/page-styles.scss';

.stats-grid {
  display: grid;
  grid-template-columns: repeat(6, 1fr);
  gap: 15px;
  margin-bottom: 20px;
}

.env-stat {
  background: linear-gradient(135deg, rgba(26, 42, 74, 0.8) 0%, rgba(13, 31, 60, 0.9) 100%);
  border-radius: 12px;
  padding: 20px;
  border: 1px solid rgba(64, 158, 255, 0.15);
  text-align: center;
  transition: all 0.3s;
  cursor: pointer;
  position: relative;
}

.env-stat:hover {
  transform: translateY(-2px);
  box-shadow: 0 8px 25px rgba(0, 0, 0, 0.3);
}

.env-stat.danger {
  border-color: rgba(245, 108, 108, 0.5);
}

.warning-stat {
  border-color: rgba(245, 108, 108, 0.5);
}

.fusion-badge {
  position: absolute;
  top: 8px;
  right: 8px;
}

.stat-trend.positive {
  color: #67c23a;
}

.stat-trend.negative {
  color: #f56c6c;
}

.content-grid.env-grid {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 20px;
  flex: 1;
  min-height: 0;
  overflow: auto;
}

.left-column,
.right-column {
  display: flex;
  flex-direction: column;
  gap: 20px;
}

.map-container {
  height: 250px;
  background: linear-gradient(135deg, rgba(0, 50, 100, 0.3), rgba(0, 30, 60, 0.5));
  border-radius: 8px;
  position: relative;
  overflow: hidden;
}

.map-placeholder {
  position: relative;
  width: 100%;
  height: 100%;
}

.map-grid-bg {
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background:
    repeating-linear-gradient(0deg, transparent, transparent 20px, rgba(0, 100, 200, 0.1) 20px, rgba(0, 100, 200, 0.1) 21px),
    repeating-linear-gradient(90deg, transparent, transparent 20px, rgba(0, 100, 200, 0.1) 20px, rgba(0, 100, 200, 0.1) 21px);
}

.monitor-point {
  position: absolute;
  cursor: pointer;
  transform: translate(-50%, -50%);
  z-index: 10;
}

.point-marker {
  width: 30px;
  height: 30px;
  border-radius: 50%;
  background: #409eff;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 10px;
  color: #fff;
  font-weight: bold;
  transition: all 0.3s;
}

.monitor-point.excellent .point-marker { background: #27ae60; }
.monitor-point.good .point-marker { background: #2ecc71; }
.monitor-point.moderate .point-marker { background: #f1c40f; }
.monitor-point.poor .point-marker { background: #e74c3c; }

.fusion-indicator {
  position: absolute;
  top: -5px;
  right: -5px;
}

.fusion-dot {
  display: inline-block;
  width: 10px;
  height: 10px;
  background: #00ffff;
  border-radius: 50%;
  animation: pulse 1.5s infinite;
}

@keyframes pulse {
  0%, 100% { opacity: 1; transform: scale(1); }
  50% { opacity: 0.5; transform: scale(1.2); }
}

.map-legend {
  display: flex;
  justify-content: center;
  gap: 20px;
  margin-top: 10px;
  flex-wrap: wrap;
}

.legend-item {
  display: flex;
  align-items: center;
  gap: 5px;
  font-size: 12px;
  color: #a0d0ff;
}

.legend-item .dot {
  width: 12px;
  height: 12px;
  border-radius: 50%;
}

.legend-item .dot.excellent { background: #27ae60; }
.legend-item .dot.good { background: #2ecc71; }
.legend-item .dot.moderate { background: #f1c40f; }
.legend-item .dot.poor { background: #e74c3c; }

.source-grid {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 15px;
  margin-bottom: 15px;
}

.source-item {
  background: rgba(10, 30, 60, 0.5);
  border-radius: 8px;
  padding: 15px;
  border: 1px solid rgba(0, 150, 255, 0.15);
}

.source-header {
  display: flex;
  align-items: center;
  gap: 8px;
  margin-bottom: 10px;
}

.source-icon {
  font-size: 20px;
}

.source-name {
  flex: 1;
  color: #e0f7ff;
  font-size: 13px;
}

.source-stats {
  display: flex;
  gap: 15px;
  margin-bottom: 10px;
}

.source-stats .stat {
  text-align: center;
}

.source-stats .stat-value {
  display: block;
  color: #00ffff;
  font-size: 16px;
  font-weight: 600;
}

.source-stats .stat-label {
  font-size: 11px;
  color: #8a9ab0;
}

.source-capabilities {
  display: flex;
  flex-wrap: wrap;
  gap: 5px;
}

.fusion-status {
  background: linear-gradient(135deg, rgba(0, 255, 255, 0.1), rgba(0, 150, 255, 0.1));
  border-radius: 8px;
  padding: 15px;
  border: 1px solid rgba(0, 255, 255, 0.2);
}

.fusion-header {
  display: flex;
  align-items: center;
  gap: 10px;
  margin-bottom: 12px;
}

.fusion-icon {
  font-size: 18px;
}

.fusion-title {
  flex: 1;
  color: #00ffff;
  font-weight: 500;
}

.fusion-metrics {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 10px;
}

.metric-item {
  text-align: center;
}

.metric-label {
  display: block;
  font-size: 11px;
  color: #8a9ab0;
  margin-bottom: 4px;
}

.metric-value {
  color: #00ffff;
  font-size: 16px;
  font-weight: 600;
}

.chart-container {
  height: 220px;
}

.alert-list {
  display: flex;
  flex-direction: column;
  gap: 10px;
}

.alert-item {
  background: rgba(10, 30, 60, 0.5);
  border-radius: 8px;
  padding: 12px;
  border-left: 3px solid #409eff;
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.alert-item.warning {
  border-left-color: #e6a23c;
}

.alert-item.danger {
  border-left-color: #f56c6c;
}

.alert-header {
  display: flex;
  align-items: center;
  gap: 8px;
  margin-bottom: 4px;
}

.alert-type {
  color: #e0f7ff;
  font-weight: 500;
}

.alert-detail {
  color: #a0d0ff;
  font-size: 12px;
  margin-bottom: 6px;
}

.alert-fusion-source {
  display: flex;
  align-items: center;
  gap: 5px;
  font-size: 11px;
  color: #00ffff;
  margin-bottom: 6px;
}

.alert-meta {
  display: flex;
  gap: 15px;
  font-size: 11px;
  color: #8a9ab0;
}

.eco-assessment-card {
  border: 1px solid rgba(0, 255, 136, 0.2);
}

.eco-assessment-content {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.assessment-score {
  display: flex;
  align-items: center;
  gap: 16px;
  padding: 12px;
  background: rgba(0, 40, 80, 0.3);
  border-radius: 8px;
}

.score-circle {
  width: 60px;
  height: 60px;
  border-radius: 50%;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  border: 3px solid;
}

.score-circle.excellent { border-color: #67C23A; background: rgba(103, 194, 58, 0.1); }
.score-circle.good { border-color: #409EFF; background: rgba(64, 158, 255, 0.1); }
.score-circle.warning { border-color: #E6A23C; background: rgba(230, 162, 60, 0.1); }
.score-circle.danger { border-color: #F56C6C; background: rgba(245, 108, 108, 0.1); }

.score-circle .score-value {
  font-size: 20px;
  font-weight: 700;
  color: #fff;
}

.score-circle .score-label {
  font-size: 10px;
  color: #8a9ab0;
}

.score-info {
  flex: 1;
}

.level-badge {
  display: inline-block;
  padding: 2px 8px;
  border-radius: 4px;
  font-size: 12px;
  font-weight: 600;
  margin-bottom: 4px;
}

.level-badge.excellent { background: rgba(103, 194, 58, 0.2); color: #67C23A; }
.level-badge.good { background: rgba(64, 158, 255, 0.2); color: #409EFF; }
.level-badge.warning { background: rgba(230, 162, 60, 0.2); color: #E6A23C; }
.level-badge.danger { background: rgba(245, 108, 108, 0.2); color: #F56C6C; }

.update-time {
  font-size: 11px;
  color: #8a9ab0;
}

.assessment-dimensions {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.dimension-item {
  padding: 10px;
  background: rgba(0, 40, 80, 0.2);
  border-radius: 6px;
}

.dim-header {
  display: flex;
  justify-content: space-between;
  margin-bottom: 6px;
}

.dim-name {
  font-size: 12px;
  color: #8a9ab0;
}

.dim-score {
  font-size: 12px;
  font-weight: 600;
}

.dim-score.good { color: #67C23A; }
.dim-score.warning { color: #E6A23C; }
.dim-score.danger { color: #F56C6C; }

.dim-suggestion {
  display: flex;
  align-items: flex-start;
  gap: 4px;
  margin-top: 6px;
  font-size: 11px;
  color: #E6A23C;
}

.assessment-report {
  background: rgba(0, 40, 80, 0.3);
  border-radius: 8px;
  padding: 12px;
}

.report-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 10px;
}

.report-title {
  font-size: 13px;
  font-weight: 600;
  color: #e0f7ff;
}

.report-content {
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.report-item {
  display: flex;
  align-items: flex-start;
  gap: 8px;
  font-size: 12px;
  color: #8a9ab0;
}

.report-icon {
  font-size: 14px;
}

.suggestion-card {
  border: 1px solid rgba(0, 255, 255, 0.2);
}

.suggestion-list {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.suggestion-item {
  background: rgba(10, 30, 60, 0.5);
  border-radius: 8px;
  padding: 12px;
  border-left: 3px solid #409eff;
}

.suggestion-item.high {
  border-left-color: #f56c6c;
}

.suggestion-item.medium {
  border-left-color: #e6a23c;
}

.suggestion-item.low {
  border-left-color: #67c23a;
}

.suggestion-header {
  display: flex;
  align-items: center;
  gap: 8px;
  margin-bottom: 8px;
}

.suggestion-icon {
  font-size: 18px;
}

.suggestion-title {
  flex: 1;
  color: #e0f7ff;
  font-weight: 500;
}

.suggestion-content {
  color: #a0d0ff;
  font-size: 13px;
  margin-bottom: 8px;
}

.suggestion-reason {
  display: flex;
  align-items: center;
  gap: 5px;
  font-size: 11px;
  color: #00ffff;
  margin-bottom: 10px;
}

.suggestion-actions {
  display: flex;
  gap: 8px;
}

.inventory-card {
  border: 1px solid rgba(245, 108, 108, 0.3);
}

.inventory-alerts {
  display: flex;
  flex-direction: column;
  gap: 10px;
}

.inventory-item {
  background: rgba(10, 30, 60, 0.5);
  border-radius: 8px;
  padding: 12px;
  display: flex;
  flex-wrap: wrap;
  align-items: center;
  gap: 10px;
}

.inventory-item.low {
  border-left: 3px solid #f56c6c;
}

.inventory-item.warning {
  border-left: 3px solid #e6a23c;
}

.item-info {
  display: flex;
  align-items: center;
  gap: 8px;
  min-width: 150px;
}

.item-icon {
  font-size: 18px;
}

.item-name {
  color: #e0f7ff;
  font-weight: 500;
}

.item-stock {
  display: flex;
  gap: 15px;
  font-size: 12px;
  color: #a0d0ff;
}

.item-suggestion {
  display: flex;
  align-items: center;
  gap: 5px;
  font-size: 12px;
  color: #00ffff;
  flex: 1;
}

.fusion-dialog .fusion-analysis {
  padding: 10px;
}

.analysis-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
}

.analysis-header h4 {
  color: #e0f7ff;
  margin: 0;
}

.analysis-time {
  color: #8a9ab0;
  font-size: 12px;
}

.analysis-content {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 15px;
  margin-bottom: 20px;
}

.analysis-item {
  background: rgba(10, 30, 60, 0.5);
  border-radius: 8px;
  padding: 15px;
  text-align: center;
}

.item-label {
  font-size: 12px;
  color: #8a9ab0;
  margin-bottom: 8px;
}

.item-value {
  font-size: 20px;
  color: #00ffff;
  font-weight: 600;
}

.fusion-sources-detail h5 {
  color: #e0f7ff;
  margin-bottom: 15px;
}

.sources-list {
  display: flex;
  flex-direction: column;
  gap: 10px;
}

.source-detail {
  display: flex;
  align-items: center;
  gap: 15px;
  background: rgba(10, 30, 60, 0.5);
  border-radius: 8px;
  padding: 12px;
}

.source-type {
  color: #00ffff;
  font-weight: 500;
}

.source-name {
  flex: 1;
  color: #e0f7ff;
}

.source-weight {
  color: #a0d0ff;
  font-size: 13px;
}

@media (max-width: 1400px) {
  .stats-grid {
    grid-template-columns: repeat(3, 1fr);
  }
  
  .source-grid {
    grid-template-columns: 1fr;
  }
  
  .fusion-metrics {
    grid-template-columns: repeat(2, 1fr);
  }
}

@media (max-width: 1200px) {
  .content-grid.env-grid {
    grid-template-columns: 1fr;
  }
}

/* 自定义标记样式 */
.custom-marker {
  position: relative;
  display: inline-block;
  transform: translate(-50%, -50%);
  z-index: 10;
}

.custom-marker .point-marker {
  width: 30px;
  height: 30px;
  border-radius: 50%;
  background: #409eff;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 10px;
  color: #fff;
  font-weight: bold;
  transition: all 0.3s;
  box-shadow: 0 0 10px rgba(255, 255, 255, 0.5);
}

.custom-marker.excellent .point-marker { background: #27ae60; }
.custom-marker.good .point-marker { background: #2ecc71; }
.custom-marker.moderate .point-marker { background: #f1c40f; }
.custom-marker.poor .point-marker { background: #e74c3c; }

.custom-marker .fusion-indicator {
  position: absolute;
  top: -5px;
  right: -5px;
  z-index: 11;
}

.custom-marker .fusion-dot {
  display: inline-block;
  width: 10px;
  height: 10px;
  background: #00ffff;
  border-radius: 50%;
  animation: pulse 1.5s infinite;
}

@keyframes pulse {
  0%, 100% { opacity: 1; transform: scale(1); }
  50% { opacity: 0.5; transform: scale(1.2); }
}
</style>