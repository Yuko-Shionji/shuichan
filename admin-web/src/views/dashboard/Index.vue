<template>
  <div class="dashboard-container">
    <!-- 顶部通栏 -->
    <div class="top-header">
      <div class="header-left">
        <div class="brand-info">
          <div class="brand-icon">🚀 🚁 🚤</div>
          <div class="brand-title">空-水-岸协同 全域渔业态势一张图</div>
        </div>
      </div>
      <div class="header-center">
        <div class="time-view-info">
          <span class="current-time">{{ currentTime }}</span>
          <div class="view-selector" @click="showViewMenu = !showViewMenu">
            <span>{{ getCurrentViewText() }}</span>
            <span class="view-arrow">{{ showViewMenu ? '▲' : '▼' }}</span>
            <div class="view-dropdown" v-if="showViewMenu">
              <div 
                v-for="option in viewOptions" 
                :key="option.value"
                class="view-option"
                @click="handleViewChange(option.value); showViewMenu = false"
                :class="{ active: currentView === option.value }"
              >
                {{ option.label }}
              </div>
            </div>
          </div>
        </div>
      </div>
      <div class="header-right">
        <div class="kpi-mini-cards">
          <div class="kpi-card" v-for="kpi in topKPI" :key="kpi.id">
            <div class="kpi-value">{{ kpi.value }}</div>
            <div class="kpi-label">{{ kpi.label }}</div>
          </div>
        </div>
      </div>
    </div>

    <!-- 主视觉展示区：GIS地图 + 多模块联动 -->
    <div class="main-content">
      <!-- 左侧：主视觉区 -->
      <div class="left-column">
        <!-- 空-水-岸设备协同分布 -->
        <div class="tech-card equipment-distribution">
          <div class="card-header">
            <h3>空-水-岸设备协同分布</h3>
          </div>
          <div class="card-body">
            <div class="equipment-distribution-container">
              <!-- 设备数量概览 -->
              <div class="equipment-overview">
                <div class="overview-card drone-card">
                  <div class="overview-icon">🚁</div>
                  <div class="overview-content">
                    <div class="overview-label">无人机</div>
                    <div class="overview-value">3</div>
                  </div>
                </div>
                <div class="overview-card boat-card">
                  <div class="overview-icon">🚤</div>
                  <div class="overview-content">
                    <div class="overview-label">无人船</div>
                    <div class="overview-value">2</div>
                  </div>
                </div>
                <div class="overview-card shore-card">
                  <div class="overview-icon">📹</div>
                  <div class="overview-content">
                    <div class="overview-label">岸基设备</div>
                    <div class="overview-value">131</div>
                  </div>
                </div>
              </div>
              
              <!-- 设备类型分布 -->
              <div class="equipment-type-distribution">
                <div class="distribution-item">
                  <div class="distribution-label">传感器</div>
                  <div class="distribution-bar-container">
                    <div class="distribution-bar">
                      <div class="distribution-fill sensor" style="width: 75%;"></div>
                    </div>
                    <div class="distribution-value">45</div>
                  </div>
                </div>
                <div class="distribution-item">
                  <div class="distribution-label">摄像头</div>
                  <div class="distribution-bar-container">
                    <div class="distribution-bar">
                      <div class="distribution-fill camera" style="width: 86%;"></div>
                    </div>
                    <div class="distribution-value">86</div>
                  </div>
                </div>
                <div class="distribution-item">
                  <div class="distribution-label">声呐</div>
                  <div class="distribution-bar-container">
                    <div class="distribution-bar">
                      <div class="distribution-fill sonar" style="width: 40%;"></div>
                    </div>
                    <div class="distribution-value">12</div>
                  </div>
                </div>
              </div>
              
              <!-- 作业状态环形图 -->
              <div class="operation-status">
                <div class="status-circle-container">
                  <svg viewBox="0 0 150 150" class="status-svg">
                    <defs>
                      <linearGradient id="statusGradient" x1="0%" y1="0%" x2="100%" y2="100%">
                        <stop offset="0%" style="stop-color:#165DFF;stop-opacity:1" />
                        <stop offset="100%" style="stop-color:#00D9C0;stop-opacity:1" />
                      </linearGradient>
                      <filter id="statusGlow">
                        <feGaussianBlur stdDeviation="3" result="coloredBlur"/>
                        <feMerge>
                          <feMergeNode in="coloredBlur"/>
                          <feMergeNode in="SourceGraphic"/>
                        </feMerge>
                      </filter>
                    </defs>
                    <circle cx="75" cy="75" r="60" fill="none" stroke="rgba(255, 255, 255, 0.1)" stroke-width="12"/>
                    <circle cx="75" cy="75" r="60" fill="none" stroke="url(#statusGradient)" stroke-width="12" stroke-dasharray="250 130" stroke-dashoffset="0" transform="rotate(-90 75 75)" filter="url(#statusGlow)"/>
                    <text x="75" y="70" text-anchor="middle" fill="#FFFFFF" font-size="24" font-weight="bold">65%</text>
                    <text x="75" y="90" text-anchor="middle" fill="#94A3B8" font-size="12">作业率</text>
                  </svg>
                  <div class="status-indicators">
                    <div class="status-item">
                      <span class="status-dot active"></span>
                      <span class="status-text">在线</span>
                    </div>
                    <div class="status-item">
                      <span class="status-dot idle"></span>
                      <span class="status-text">空闲</span>
                    </div>
                    <div class="status-item">
                      <span class="status-dot offline"></span>
                      <span class="status-text">离线</span>
                    </div>
                  </div>
                </div>
              </div>
            </div>
          </div>
        </div>

        <!-- 空-水-岸协同监测地图 -->
        <div class="tech-card map-card">
          <div class="card-header">
            <h3>空-水-岸协同监测地图</h3>
            <div class="card-actions">
              <el-button size="small" @click="handleMapReset">重置</el-button>
              <el-button size="small" @click="handleMapFullscreen">全屏</el-button>
            </div>
          </div>
          <div class="card-body">
            <div class="map-container" ref="mapContainer">
              <!-- GIS地图背景 -->
              <div class="map-bg">
                <svg viewBox="0 0 800 500" class="map-svg" preserveAspectRatio="xMidYMid meet">
                  <defs>
                    <linearGradient id="oceanGradient" x1="0%" y1="0%" x2="100%" y2="100%">
                      <stop offset="0%" style="stop-color:#0a2540;stop-opacity:0.8" />
                      <stop offset="100%" style="stop-color:#0d3a5c;stop-opacity:0.8" />
                    </linearGradient>
                    <linearGradient id="landGradient" x1="0%" y1="0%" x2="100%" y2="100%">
                      <stop offset="0%" style="stop-color:#1a4a3a;stop-opacity:0.8" />
                      <stop offset="100%" style="stop-color:#0d2a20;stop-opacity:0.8" />
                    </linearGradient>
                    <filter id="glow">
                      <feGaussianBlur stdDeviation="3" result="coloredBlur"/>
                      <feMerge>
                        <feMergeNode in="coloredBlur"/>
                        <feMergeNode in="SourceGraphic"/>
                      </feMerge>
                    </filter>
                  </defs>
                  
                  <!-- 深蓝网格蒙版 -->
                  <g class="grid-overlay">
                    <rect x="0" y="0" width="800" height="500" fill="rgba(15, 23, 42, 0.3)"/>
                    <g stroke="rgba(22, 93, 255, 0.1)" stroke-width="0.5" fill="none">
                      <line v-for="i in 10" :key="'h'+i" x1="0" :y1="i*50" x2="800" :y2="i*50"/>
                      <line v-for="i in 16" :key="'v'+i" :x1="i*50" y1="0" :x2="i*50" y2="500"/>
                    </g>
                  </g>
                  
                  <!-- 海域背景 -->
                  <rect x="0" y="0" width="800" height="500" fill="url(#oceanGradient)"/>
                  
                  <!-- 广东省轮廓（简化版） -->
                  <path class="guangdong-outline" 
                        d="M50,180 Q80,150 120,160 L160,140 Q200,130 240,145 L280,135 Q320,125 360,140 
                           L400,130 Q440,120 480,135 L520,125 Q560,115 600,130 L640,120 Q680,110 720,125 
                           L750,140 Q770,160 780,200 L770,250 Q760,300 740,340 L720,380 Q700,420 660,450 
                           L600,470 Q540,480 480,475 L420,480 Q360,470 300,455 L240,440 Q180,420 130,390 
                           L80,350 Q50,310 40,260 L45,220 Q50,190 50,180 Z"
                        fill="url(#landGradient)" 
                        stroke="rgba(0, 200, 255, 0.4)" 
                        stroke-width="2"
                        opacity="0.8"/>
                  
                  <!-- 核心城市名称 -->
                  <g class="city-labels">
                    <text x="380" y="200" class="city-name" fill="rgba(160, 208, 255, 0.6)">广州市</text>
                    <text x="280" y="320" class="city-name" fill="rgba(160, 208, 255, 0.6)">佛山市</text>
                    <text x="200" y="380" class="city-name" fill="rgba(160, 208, 255, 0.6)">肇庆市</text>
                  </g>
                  
                  <!-- 示范点区域 -->
                  <g class="demo-sites">
                    <!-- 恒兴南沙基地 - 重点示范点 -->
                    <g class="demo-site hengxing" @click="showDemoSiteDetail('hengxing')">
                      <rect x="340" y="210" width="100" height="70" 
                            fill="rgba(22, 93, 255, 0.25)" 
                            stroke="#165DFF" 
                            stroke-width="3"
                            filter="url(#glow)"
                            class="site-area highlight-site"/>
                    </g>
                    
                    <!-- 太二养殖基地 - 重点示范点 -->
                    <g class="demo-site taier" @click="showDemoSiteDetail('taier')">
                      <rect x="240" y="280" width="80" height="55" 
                            fill="rgba(22, 93, 255, 0.25)" 
                            stroke="#165DFF" 
                            stroke-width="3"
                            filter="url(#glow)"
                            class="site-area highlight-site"/>
                    </g>
                  </g>
                  
                  <!-- 设备轨迹 -->
                  <g class="device-trails">
                    <!-- 无人机轨迹 -->
                    <path d="M350,200 Q400,180 450,200" fill="none" stroke="rgba(0, 200, 255, 0.6)" stroke-width="2" stroke-dasharray="5,5"/>
                    <!-- 无人船轨迹 -->
                    <path d="M380,250 Q420,270 450,250" fill="none" stroke="rgba(0, 255, 180, 0.6)" stroke-width="2" stroke-dasharray="8,4"/>
                  </g>
                  
                  <!-- 设备标记 -->
                  <g class="device-markers">
                    <!-- 无人机 -->
                    <circle cx="450" cy="200" r="6" fill="#165DFF" stroke="#FFFFFF" stroke-width="2"/>
                    <!-- 无人船 -->
                    <circle cx="450" cy="250" r="6" fill="#00D9C0" stroke="#FFFFFF" stroke-width="2"/>
                    <!-- 岸基设备 -->
                    <circle cx="350" cy="220" r="6" fill="#FF7D00" stroke="#FFFFFF" stroke-width="2"/>
                  </g>
                </svg>
              </div>
            </div>
          </div>
        </div>

        <!-- 今日农事活动时间轴 -->
        <div class="tech-card farming-timeline">
          <div class="card-header">
            <h3>今日农事活动时间轴</h3>
          </div>
          <div class="card-body">
            <div class="timeline-container">
              <div class="timeline-header">
                <div class="timeline-time" v-for="hour in 13" :key="hour">
                  {{ 8 + hour - 1 }}:00
                </div>
              </div>
              <div class="timeline-content">
                <div class="timeline-track">
                  <!-- 投喂活动 -->
                  <div class="activity-item feeding">
                    <div class="activity-bar" style="left: 10%; width: 15%; height: 24px;"></div>
                    <div class="activity-label">投喂</div>
                  </div>
                  <!-- 增氧活动 -->
                  <div class="activity-item aeration">
                    <div class="activity-bar" style="left: 30%; width: 20%; height: 24px;"></div>
                    <div class="activity-label">增氧</div>
                  </div>
                  <!-- 检测活动 -->
                  <div class="activity-item testing">
                    <div class="activity-bar" style="left: 60%; width: 15%; height: 24px;"></div>
                    <div class="activity-label">检测</div>
                  </div>
                  <!-- 投喂活动 -->
                  <div class="activity-item feeding">
                    <div class="activity-bar" style="left: 80%; width: 15%; height: 24px;"></div>
                    <div class="activity-label">投喂</div>
                  </div>
                </div>
              </div>
            </div>
          </div>
        </div>
      </div>

      <!-- 右侧：数据区 -->
      <div class="right-column">
        <!-- AI智能预警中心 -->
        <div class="tech-card ai-alert-center">
          <div class="card-header">
            <h3>AI智能预警中心</h3>
          </div>
          <div class="card-body">
            <div class="alert-list">
              <!-- 高优先级预警 -->
              <div class="alert-card high-priority">
                <div class="alert-header">
                  <div class="alert-type-indicator water-quality"></div>
                  <div class="alert-title">水质异常预警</div>
                  <div class="alert-location">恒兴南沙基地</div>
                </div>
                <div class="alert-content">
                  <div class="alert-time">14:30:25</div>
                  <div class="alert-desc">溶解氧含量低于阈值，可能影响养殖生物</div>
                </div>
                <div class="alert-actions">
                  <el-button size="small" type="primary">派单处置</el-button>
                </div>
              </div>
              <!-- 中优先级预警 -->
              <div class="alert-card medium-priority">
                <div class="alert-header">
                  <div class="alert-type-indicator device"></div>
                  <div class="alert-title">设备离线预警</div>
                  <div class="alert-location">太二养殖基地</div>
                </div>
                <div class="alert-content">
                  <div class="alert-time">13:45:18</div>
                  <div class="alert-desc">岸基摄像头离线，无法实时监测</div>
                </div>
                <div class="alert-actions">
                  <el-button size="small" type="primary">派单处置</el-button>
                </div>
              </div>
            </div>
            <div class="more-alerts">
              <el-button size="small" plain>更多(3)</el-button>
            </div>
          </div>
        </div>

        <!-- 水质参数实时监测 -->
        <div class="tech-card water-quality-monitor">
          <div class="card-header">
            <h3>水质参数实时监测</h3>
          </div>
          <div class="card-body">
            <div class="water-quality-radar">
              <!-- 雷达图占位 -->
              <div class="radar-placeholder">
                <svg viewBox="0 0 200 200" class="radar-svg">
                  <defs>
                    <filter id="radarGlow">
                      <feGaussianBlur stdDeviation="2" result="coloredBlur"/>
                      <feMerge>
                        <feMergeNode in="coloredBlur"/>
                        <feMergeNode in="SourceGraphic"/>
                      </feMerge>
                    </filter>
                  </defs>
                  <!-- 雷达网格 -->
                  <g class="radar-grid">
                    <circle cx="100" cy="100" r="80" fill="none" stroke="rgba(22, 93, 255, 0.2)" stroke-width="1"/>
                    <circle cx="100" cy="100" r="60" fill="none" stroke="rgba(22, 93, 255, 0.3)" stroke-width="1"/>
                    <circle cx="100" cy="100" r="40" fill="none" stroke="rgba(22, 93, 255, 0.4)" stroke-width="1"/>
                    <!-- 轴线 -->
                    <line x1="100" y1="20" x2="100" y2="180" stroke="rgba(22, 93, 255, 0.3)" stroke-width="1"/>
                    <line x1="20" y1="100" x2="180" y2="100" stroke="rgba(22, 93, 255, 0.3)" stroke-width="1"/>
                    <line x1="46.5" y1="46.5" x2="153.5" y2="153.5" stroke="rgba(22, 93, 255, 0.3)" stroke-width="1"/>
                    <line x1="153.5" y1="46.5" x2="46.5" y2="153.5" stroke="rgba(22, 93, 255, 0.3)" stroke-width="1"/>
                  </g>
                  <!-- 数据区域 -->
                  <polygon points="100,35 155,70 155,130 100,165 45,130 45,70" fill="rgba(22, 93, 255, 0.3)" stroke="#165DFF" stroke-width="2" filter="url(#radarGlow)"/>
                  <!-- 标签 -->
                  <text x="100" y="15" text-anchor="middle" fill="#94A3B8" font-size="10">溶解氧</text>
                  <text x="190" y="105" text-anchor="end" fill="#94A3B8" font-size="10">pH值</text>
                  <text x="100" y="195" text-anchor="middle" fill="#94A3B8" font-size="10">水温</text>
                  <text x="10" y="105" text-anchor="start" fill="#94A3B8" font-size="10">浊度</text>
                </svg>
              </div>
              <!-- 水质指标进度条 -->
              <div class="water-quality-metrics">
                <div class="metric-item">
                  <div class="metric-label">溶解氧</div>
                  <div class="metric-bar-container">
                    <div class="metric-bar" style="width: 75%; background: #165DFF;"></div>
                  </div>
                  <div class="metric-value">7.5 mg/L</div>
                </div>
                <div class="metric-item">
                  <div class="metric-label">pH值</div>
                  <div class="metric-bar-container">
                    <div class="metric-bar" style="width: 65%; background: #00D9C0;"></div>
                  </div>
                  <div class="metric-value">7.2</div>
                </div>
                <div class="metric-item">
                  <div class="metric-label">水温</div>
                  <div class="metric-bar-container">
                    <div class="metric-bar" style="width: 80%; background: #FF7D00;"></div>
                  </div>
                  <div class="metric-value">25.5°C</div>
                </div>
              </div>
            </div>
          </div>
        </div>

        <!-- 感知设备状态 -->
        <div class="tech-card device-status">
          <div class="card-header">
            <h3>感知设备状态</h3>
          </div>
          <div class="card-body">
            <div class="device-status-cards">
              <!-- 无人机状态 -->
              <div class="device-status-card">
                <div class="device-icon">🚁</div>
                <div class="device-name">无人机</div>
                <div class="device-status-text">在线</div>
                <div class="device-progress-container">
                  <div class="device-progress" style="width: 100%; background: #00B42A;"></div>
                </div>
              </div>
              <!-- 无人船状态 -->
              <div class="device-status-card">
                <div class="device-icon">🚤</div>
                <div class="device-name">无人船</div>
                <div class="device-status-text">在线</div>
                <div class="device-progress-container">
                  <div class="device-progress" style="width: 100%; background: #00B42A;"></div>
                </div>
              </div>
              <!-- 岸基摄像头状态 -->
              <div class="device-status-card">
                <div class="device-icon">📹</div>
                <div class="device-name">岸基设备</div>
                <div class="device-status-text">在线</div>
                <div class="device-progress-container">
                  <div class="device-progress" style="width: 95%; background: #00B42A;"></div>
                </div>
              </div>
            </div>
          </div>
        </div>

        <!-- 尾水排放监测 -->
        <div class="tech-card tailwater-monitor">
          <div class="card-header">
            <h3>尾水排放监测</h3>
          </div>
          <div class="card-body">
            <div class="tailwater-metrics">
              <!-- COD指标 -->
              <div class="tailwater-metric-card">
                <div class="metric-value">35</div>
                <div class="metric-unit">mg/L</div>
                <div class="metric-label">COD</div>
                <div class="metric-standard">标准值: ≤40 mg/L</div>
              </div>
              <!-- 氨氮指标 -->
              <div class="tailwater-metric-card">
                <div class="metric-value">0.8</div>
                <div class="metric-unit">mg/L</div>
                <div class="metric-label">氨氮</div>
                <div class="metric-standard">标准值: ≤1.0 mg/L</div>
              </div>
            </div>
          </div>
        </div>
      </div>
    </div>

    <!-- 钻取详情弹窗 -->
    <el-dialog 
      v-model="showDetailDialog" 
      :title="detailTitle" 
      width="70%" 
      destroy-on-close
      class="detail-dialog">
      <div class="detail-content" v-if="currentDetail">
        <el-tabs v-model="detailTab">
          <el-tab-pane label="基本信息" name="basic">
            <div class="detail-section">
              <div class="detail-grid">
                <div class="detail-item">
                  <span class="detail-label">名称:</span>
                  <span class="detail-value">{{ currentDetail.name }}</span>
                </div>
              </div>
            </div>
          </el-tab-pane>
        </el-tabs>
      </div>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted, computed } from 'vue'
import type { Ref } from 'vue'

// 响应式数据
const currentTime = ref('')
const currentView = ref('supervision')
const showViewMenu = ref(false)
const showDetailDialog = ref(false)
const detailTitle = ref('')
const currentDetail = ref<any>(null)
const detailTab = ref('basic')

// 顶部KPI迷你卡片数据
const topKPI = ref([
  { id: 'area', value: '2.5万', label: '养殖面积(亩)' },
  { id: 'ponds', value: '131', label: '塘口数量' },
  { id: 'devices', value: '256', label: '感知设备' },
  { id: 'alerts', value: '12', label: '预警事件' }
])

// 视角选项
const viewOptions = [
  { value: 'supervision', label: '监管视角' },
  { value: 'farmer', label: '养殖户视角' },
  { value: 'expert', label: '专家视角' },
  { value: 'public', label: '公众视角' }
]

// 获取当前视角文本
const getCurrentViewText = () => {
  const viewMap = {
    supervision: '监管视角',
    farmer: '养殖户视角',
    expert: '专家视角',
    public: '公众视角'
  }
  return viewMap[currentView.value] || '监管视角'
}

// 处理视角切换
const handleViewChange = (view: string) => {
  currentView.value = view
} 

// 更新时间函数
const updateTime = () => {
  const now = new Date()
  const year = now.getFullYear()
  const month = String(now.getMonth() + 1).padStart(2, '0')
  const day = String(now.getDate()).padStart(2, '0')
  const hours = String(now.getHours()).padStart(2, '0')
  const minutes = String(now.getMinutes()).padStart(2, '0')
  const seconds = String(now.getSeconds()).padStart(2, '0')
  const weekdays = ['星期日', '星期一', '星期二', '星期三', '星期四', '星期五', '星期六']
  const weekday = weekdays[now.getDay()]
  
  currentTime.value = `${year}年${month}月${day}日 ${weekday} ${hours}:${minutes}:${seconds}`
}

// 地图相关方法
const handleMapReset = () => {
  console.log('重置地图')
  // 实现地图重置逻辑
}

const handleMapFullscreen = () => {
  console.log('全屏地图')
  // 实现地图全屏逻辑
}

// 显示示范点详情
const showDemoSiteDetail = (siteId: string) => {
  console.log('显示示范点详情:', siteId)
  // 实现显示示范点详情逻辑
}

// 生命周期钩子
onMounted(() => {
  // 初始化时间
  updateTime()
  // 每秒更新时间
  setInterval(updateTime, 1000)
})
</script>

<style lang="scss" scoped>
/* 全局样式重置 */
* {
  margin: 0;
  padding: 0;
  box-sizing: border-box;
}

body {
  font-family: 'Microsoft YaHei', Arial, sans-serif;
  background: #0F172A;
  color: #FFFFFF;
  overflow: hidden;
}

/* 主容器 */
.dashboard-container {
  width: 100vw;
  height: 100vh;
  overflow: hidden;
  background: linear-gradient(135deg, #0F172A 0%, #1E293B 100%);
}

/* 顶部通栏样式 */
.top-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  height: 100px;
  width: 100%;
  background: rgba(15, 23, 42, 0.8);
  backdrop-filter: blur(20px);
  border-bottom: 1px solid rgba(22, 93, 255, 0.3);
  padding: 0 30px;
  box-shadow: 0 4px 32px rgba(22, 93, 255, 0.15);
  z-index: 100;
  margin-bottom: 0;
  border-radius: 0;
  position: relative;
  overflow: hidden;
  
  &::before {
    content: '';
    position: absolute;
    top: 0;
    left: 0;
    right: 0;
    height: 1px;
    background: linear-gradient(90deg, transparent, rgba(22, 93, 255, 0.5), transparent);
  }
}

.brand-info {
  display: flex;
  align-items: center;
  gap: 16px;
  
  .brand-icon {
    font-size: 20px;
    letter-spacing: 4px;
  }
  
  .brand-title {
    font-size: 16px;
    font-weight: bold;
    color: #165DFF;
    font-family: 'Microsoft YaHei', sans-serif;
  }
}

.time-view-info {
  display: flex;
  align-items: center;
  gap: 20px;
  color: #94A3B8;
  font-size: 12px;
  
  .current-time {
    font-family: 'Courier New', monospace;
  }
  
  .view-selector {
    display: flex;
    align-items: center;
    gap: 4px;
    cursor: pointer;
    padding: 4px 8px;
    border-radius: 4px;
    transition: all 0.3s ease;
    position: relative;
    z-index: 1000;
    
    &:hover {
      background: rgba(22, 93, 255, 0.1);
      color: #165DFF;
    }
    
    .view-arrow {
      font-size: 10px;
      transition: transform 0.3s ease;
    }
    
    .view-dropdown {
      position: absolute;
      top: 100%;
      right: 0;
      margin-top: 4px;
      background: rgba(15, 23, 42, 0.95);
      backdrop-filter: blur(10px);
      border: 1px solid rgba(22, 93, 255, 0.2);
      border-radius: 8px;
      padding: 8px 0;
      min-width: 120px;
      box-shadow: 0 8px 32px rgba(22, 93, 255, 0.2);
      z-index: 1001;
      
      .view-option {
        padding: 8px 16px;
        cursor: pointer;
        transition: all 0.3s ease;
        font-size: 12px;
        color: #94A3B8;
        
        &:hover {
          background: rgba(22, 93, 255, 0.1);
          color: #165DFF;
        }
        
        &.active {
          background: rgba(22, 93, 255, 0.2);
          color: #165DFF;
          font-weight: bold;
        }
      }
    }
  }
}

.kpi-mini-cards {
  display: flex;
  gap: 16px;
  
  .kpi-card {
    width: 120px;
    height: 60px;
    background: rgba(255, 255, 255, 0.05);
    backdrop-filter: blur(10px);
    border-radius: 8px;
    border: 1px solid rgba(22, 93, 255, 0.1);
    display: flex;
    flex-direction: column;
    align-items: center;
    justify-content: center;
    transition: all 0.3s ease;
    
    &:hover {
      transform: translateY(-2px);
      box-shadow: 0 4px 16px rgba(22, 93, 255, 0.2);
      border-color: rgba(22, 93, 255, 0.3);
    }
    
    .kpi-value {
      font-size: 18px;
      font-weight: bold;
      color: #FFFFFF;
      margin-bottom: 4px;
    }
    
    .kpi-label {
      font-size: 10px;
      color: #94A3B8;
      text-align: center;
    }
  }
}

/* 主内容区域 */
.main-content {
  display: grid;
  grid-template-columns: 60% 40%;
  gap: 20px;
  height: calc(100vh - 100px);
  padding: 20px;
  overflow: hidden;
}

.left-column {
  display: flex;
  flex-direction: column;
  gap: 20px;
  height: 100%;
  overflow: hidden;
  
  .tech-card {
    border-radius: 12px;
    border: 1px solid rgba(22, 93, 255, 0.2);
    background: rgba(15, 23, 42, 0.8);
    backdrop-filter: blur(10px);
    overflow: hidden;
    
    &.equipment-distribution {
      height: 300px;
    }
    
    &.map-card {
      height: 400px;
    }
    
    &.farming-timeline {
      height: 280px;
    }
    
    .card-header {
      padding: 12px 16px;
      border-bottom: 1px solid rgba(22, 93, 255, 0.2);
      display: flex;
      justify-content: space-between;
      align-items: center;
      
      h3 {
        font-size: 14px;
        font-weight: bold;
        color: #165DFF;
        margin: 0;
      }
    }
    
    .card-body {
      padding: 16px;
      height: calc(100% - 48px);
      overflow: hidden;
    }
  }
}

.right-column {
  display: flex;
  flex-direction: column;
  gap: 0;
  height: 100%;
  overflow: hidden;
  
  .tech-card {
    border-radius: 12px;
    border: 1px solid rgba(22, 93, 255, 0.2);
    background: rgba(15, 23, 42, 0.8);
    backdrop-filter: blur(10px);
    overflow: hidden;
    margin-bottom: 0;
    
    &.ai-alert-center {
      height: 250px;
    }
    
    &.water-quality-monitor {
      height: 250px;
    }
    
    &.device-status {
      height: 240px;
    }
    
    &.tailwater-monitor {
      height: 240px;
    }
    
    .card-header {
      padding: 12px 16px;
      border-bottom: 1px solid rgba(22, 93, 255, 0.2);
      display: flex;
      justify-content: space-between;
      align-items: center;
      
      h3 {
        font-size: 14px;
        font-weight: bold;
        color: #165DFF;
        margin: 0;
      }
    }
    
    .card-body {
      padding: 16px;
      height: calc(100% - 48px);
      overflow: hidden;
    }
  }
}

/* 左侧主视觉区样式 */
.equipment-stats {
  display: flex;
  align-items: center;
  justify-content: space-between;
  height: 100%;
  
  .equipment-cards {
    display: flex;
    gap: 20px;
    flex: 1;
    
    .equipment-card {
      flex: 1;
      background: rgba(255, 255, 255, 0.05);
      border-radius: 8px;
      display: flex;
      flex-direction: column;
      align-items: center;
      justify-content: center;
      padding: 20px;
      transition: all 0.3s ease;
      
      &:hover {
        transform: translateY(-2px);
        box-shadow: 0 4px 16px rgba(22, 93, 255, 0.2);
      }
      
      .equipment-icon {
        font-size: 24px;
        margin-bottom: 8px;
      }
      
      .equipment-value {
        font-size: 24px;
        font-weight: bold;
        color: #FFFFFF;
        margin-bottom: 4px;
      }
      
      .equipment-label {
        font-size: 12px;
        color: #94A3B8;
      }
    }
  }
  
  .operation-chart {
    width: 120px;
    height: 120px;
  }
}

/* 设备协同分布模块样式 */
.equipment-distribution-container {
  display: grid;
  grid-template-columns: 1fr 1fr;
  grid-template-rows: auto auto;
  gap: 20px;
  height: 100%;
  padding: 10px;
}

.equipment-overview {
  display: flex;
  gap: 16px;
  grid-column: 1 / -1;
}

.overview-card {
  flex: 1;
  background: rgba(255, 255, 255, 0.05);
  border-radius: 10px;
  padding: 16px;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  transition: all 0.3s ease;
  border: 1px solid rgba(22, 93, 255, 0.1);
  position: relative;
  overflow: hidden;
  
  &::before {
    content: '';
    position: absolute;
    top: 0;
    left: 0;
    right: 0;
    height: 2px;
    opacity: 0;
    transition: opacity 0.3s ease;
  }
  
  &:hover {
    transform: translateY(-3px);
    box-shadow: 0 8px 32px rgba(22, 93, 255, 0.2);
    border-color: rgba(22, 93, 255, 0.3);
    
    &::before {
      opacity: 1;
    }
  }
  
  .overview-icon {
    font-size: 28px;
    margin-bottom: 12px;
    transition: transform 0.3s ease;
  }
  
  &:hover .overview-icon {
    transform: scale(1.1);
  }
  
  .overview-content {
    text-align: center;
  }
  
  .overview-label {
    font-size: 12px;
    color: #94A3B8;
    margin-bottom: 4px;
  }
  
  .overview-value {
    font-size: 24px;
    font-weight: bold;
    color: #FFFFFF;
    animation: numberCount 0.3s ease-out;
  }
}

.overview-card.drone-card {
  &::before {
    background: linear-gradient(90deg, #165DFF, #00D9C0);
  }
}

.overview-card.boat-card {
  &::before {
    background: linear-gradient(90deg, #00D9C0, #00B42A);
  }
}

.overview-card.shore-card {
  &::before {
    background: linear-gradient(90deg, #FF7D00, #FF4757);
  }
}

.equipment-type-distribution {
  display: flex;
  flex-direction: column;
  gap: 12px;
  padding: 10px;
  background: rgba(255, 255, 255, 0.03);
  border-radius: 8px;
}

.distribution-item {
  display: flex;
  flex-direction: column;
  gap: 6px;
}

.distribution-label {
  font-size: 12px;
  color: #94A3B8;
}

.distribution-bar-container {
  display: flex;
  align-items: center;
  gap: 12px;
}

.distribution-bar {
  flex: 1;
  height: 8px;
  background: rgba(255, 255, 255, 0.1);
  border-radius: 4px;
  overflow: hidden;
}

.distribution-fill {
  height: 100%;
  border-radius: 4px;
  transition: width 0.5s ease;
  position: relative;
  
  &::after {
    content: '';
    position: absolute;
    top: 0;
    left: 0;
    right: 0;
    bottom: 0;
    background: linear-gradient(90deg, transparent, rgba(255, 255, 255, 0.3), transparent);
    animation: shimmer 2s infinite;
  }
}

.distribution-fill.sensor {
  background: linear-gradient(90deg, #165DFF, #00D9C0);
}

.distribution-fill.camera {
  background: linear-gradient(90deg, #00D9C0, #00B42A);
}

.distribution-fill.sonar {
  background: linear-gradient(90deg, #FF7D00, #FF4757);
}

.distribution-value {
  font-size: 12px;
  font-weight: bold;
  color: #FFFFFF;
  min-width: 30px;
  text-align: right;
}

.operation-status {
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 10px;
}

.status-circle-container {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 16px;
}

.status-svg {
  width: 120px;
  height: 120px;
  transition: transform 0.3s ease;
}

.status-circle-container:hover .status-svg {
  transform: scale(1.05);
}

.status-indicators {
  display: flex;
  gap: 16px;
  justify-content: center;
}

.status-item {
  display: flex;
  align-items: center;
  gap: 6px;
}

.status-dot {
  width: 8px;
  height: 8px;
  border-radius: 50%;
  transition: all 0.3s ease;
}

.status-dot.active {
  background: #00B42A;
  box-shadow: 0 0 12px rgba(0, 180, 42, 0.6);
}

.status-dot.idle {
  background: #FF7D00;
  box-shadow: 0 0 12px rgba(255, 125, 0, 0.6);
}

.status-dot.offline {
  background: #F53F3F;
  box-shadow: 0 0 12px rgba(245, 63, 63, 0.6);
}

.status-text {
  font-size: 10px;
  color: #94A3B8;
}

/* 新增动画效果 */
@keyframes shimmer {
  0% {
    transform: translateX(-100%);
  }
  100% {
    transform: translateX(100%);
  }
}

.map-container {
  width: 100%;
  height: 100%;
  position: relative;
  
  .map-bg {
    width: 100%;
    height: 100%;
    border-radius: 8px;
    overflow: hidden;
    
    .map-svg {
      width: 100%;
      height: 100%;
    }
  }
}

.timeline-container {
  width: 100%;
  height: 100%;
  
  .timeline-header {
    display: flex;
    justify-content: space-between;
    margin-bottom: 12px;
    
    .timeline-time {
      font-size: 10px;
      color: #94A3B8;
      flex: 1;
      text-align: center;
    }
  }
  
  .timeline-content {
    height: calc(100% - 20px);
    
    .timeline-track {
      position: relative;
      height: 100%;
      background: rgba(255, 255, 255, 0.05);
      border-radius: 4px;
      padding: 20px 0;
      
      .activity-item {
        position: absolute;
        width: 100%;
        
        .activity-bar {
          position: absolute;
          border-radius: 4px;
          transition: all 0.3s ease;
          
          &:hover {
            transform: scaleY(1.2);
          }
        }
        
        &.feeding .activity-bar {
          background: #165DFF;
        }
        
        &.aeration .activity-bar {
          background: #00B42A;
        }
        
        &.testing .activity-bar {
          background: #FF7D00;
        }
        
        .activity-label {
          position: absolute;
          top: -20px;
          font-size: 10px;
          color: #94A3B8;
        }
      }
    }
  }
}

/* 右侧数据区样式 */
.alert-list {
  display: flex;
  flex-direction: column;
  gap: 12px;
  height: 100%;
  
  .alert-card {
    background: rgba(255, 255, 255, 0.05);
    border-radius: 8px;
    padding: 12px;
    border-left: 5px solid;
    transition: all 0.3s ease;
    
    &:hover {
      transform: translateX(4px);
      box-shadow: 0 4px 16px rgba(22, 93, 255, 0.2);
    }
    
    &.high-priority {
      border-left-color: #F53F3F;
    }
    
    &.medium-priority {
      border-left-color: #FF7D00;
    }
    
    .alert-header {
      display: flex;
      align-items: center;
      gap: 8px;
      margin-bottom: 8px;
      
      .alert-type-indicator {
        width: 5px;
        height: 20px;
        border-radius: 2px;
        
        &.water-quality {
          background: #F53F3F;
        }
        
        &.device {
          background: #FF7D00;
        }
      }
      
      .alert-title {
        font-size: 12px;
        font-weight: bold;
        color: #FFFFFF;
        flex: 1;
      }
      
      .alert-location {
        font-size: 10px;
        color: #94A3B8;
      }
    }
    
    .alert-content {
      margin-bottom: 8px;
      
      .alert-time {
        font-size: 10px;
        color: #94A3B8;
        margin-bottom: 4px;
      }
      
      .alert-desc {
        font-size: 11px;
        color: #CBD5E1;
      }
    }
    
    .alert-actions {
      display: flex;
      justify-content: flex-end;
    }
  }
}

.more-alerts {
  margin-top: auto;
  display: flex;
  justify-content: center;
}

.water-quality-radar {
  display: flex;
  flex-direction: column;
  height: 100%;
  
  .radar-placeholder {
    width: 120px;
    height: 120px;
    align-self: center;
    margin-bottom: 16px;
  }
  
  .water-quality-metrics {
    display: flex;
    flex-direction: column;
    gap: 12px;
    
    .metric-item {
      display: flex;
      align-items: center;
      gap: 12px;
      
      .metric-label {
        width: 60px;
        font-size: 12px;
        color: #94A3B8;
      }
      
      .metric-bar-container {
        flex: 1;
        height: 8px;
        background: rgba(255, 255, 255, 0.1);
        border-radius: 4px;
        overflow: hidden;
        
        .metric-bar {
          height: 100%;
          border-radius: 4px;
          transition: all 0.3s ease;
        }
      }
      
      .metric-value {
        width: 80px;
        font-size: 12px;
        color: #FFFFFF;
        text-align: right;
      }
    }
  }
}

.device-status-cards {
  display: flex;
  gap: 16px;
  height: 100%;
  
  .device-status-card {
    flex: 1;
    background: rgba(255, 255, 255, 0.05);
    border-radius: 8px;
    display: flex;
    flex-direction: column;
    align-items: center;
    justify-content: center;
    padding: 20px;
    transition: all 0.3s ease;
    
    &:hover {
      transform: translateY(-2px);
      box-shadow: 0 4px 16px rgba(22, 93, 255, 0.2);
    }
    
    .device-icon {
      font-size: 24px;
      margin-bottom: 8px;
    }
    
    .device-name {
      font-size: 12px;
      color: #94A3B8;
      margin-bottom: 8px;
    }
    
    .device-status-indicator {
      width: 8px;
      height: 8px;
      border-radius: 50%;
      margin-bottom: 8px;
      
      &.online {
        background: #00B42A;
        box-shadow: 0 0 8px rgba(0, 180, 42, 0.6);
      }
      
      &.offline {
        background: #F53F3F;
      }
    }
    
    .device-status-text {
      font-size: 10px;
      color: #94A3B8;
      margin-bottom: 8px;
    }
    
    .device-progress-container {
      width: 100%;
      height: 6px;
      background: rgba(255, 255, 255, 0.1);
      border-radius: 3px;
      overflow: hidden;
      
      .device-progress {
        height: 100%;
        border-radius: 3px;
        transition: all 0.3s ease;
      }
    }
  }
}

.tailwater-metrics {
  display: flex;
  gap: 20px;
  height: 100%;
  
  .tailwater-metric-card {
    flex: 1;
    background: rgba(255, 255, 255, 0.05);
    border-radius: 8px;
    display: flex;
    flex-direction: column;
    align-items: center;
    justify-content: center;
    padding: 20px;
    transition: all 0.3s ease;
    
    &:hover {
      transform: translateY(-2px);
      box-shadow: 0 4px 16px rgba(22, 93, 255, 0.2);
    }
    
    .metric-value {
      font-size: 24px;
      font-weight: bold;
      color: #FFFFFF;
      margin-bottom: 4px;
    }
    
    .metric-unit {
      font-size: 10px;
      color: #94A3B8;
      margin-bottom: 8px;
    }
    
    .metric-label {
      font-size: 12px;
      color: #94A3B8;
      margin-bottom: 4px;
    }
    
    .metric-standard {
      font-size: 10px;
      color: #94A3B8;
    }
  }
}

/* 弹窗样式 */
.detail-dialog {
  .el-dialog__header {
    background: rgba(15, 23, 42, 0.95);
    border-bottom: 1px solid rgba(22, 93, 255, 0.2);
    
    .el-dialog__title {
      color: #165DFF;
    }
  }
  
  .el-dialog__body {
    background: rgba(15, 23, 42, 0.8);
    color: #FFFFFF;
  }
}

/* 按钮样式 */
:deep(.el-button) {
  border-radius: 4px;
  font-size: 12px;
  
  &--primary {
    background: #165DFF;
    border-color: #165DFF;
    
    &:hover {
      background: #0d4ed8;
      border-color: #0d4ed8;
    }
  }
  
  &--small {
    padding: 4px 12px;
  }
}

/* 动效 */
@keyframes pulse {
  0% {
    transform: scale(1);
    opacity: 1;
  }
  50% {
    transform: scale(1.05);
    opacity: 0.8;
  }
  100% {
    transform: scale(1);
    opacity: 1;
  }
}

@keyframes blink {
  0%, 100% {
    opacity: 1;
  }
  50% {
    opacity: 0.6;
  }
}

@keyframes numberCount {
  from {
    opacity: 0;
    transform: translateY(10px);
  }
  to {
    opacity: 1;
    transform: translateY(0);
  }
}

/* 预警卡片闪烁效果 */
.alert-card.high-priority {
  animation: blink 1.5s ease-in-out infinite;
}

/* 鼠标hover效果 */
.tech-card {
  transition: all 0.2s ease;
  
  &:hover {
    transform: scale(1.02);
    box-shadow: 0 8px 32px rgba(22, 93, 255, 0.2);
  }
}

.kpi-card,
.equipment-card,
.device-status-card,
.tailwater-metric-card {
  transition: all 0.2s ease;
  
  &:hover {
    transform: scale(1.02);
  }
}

/* 数值动画 */
.kpi-value,
.equipment-value,
.metric-value {
  animation: numberCount 0.3s ease-out;
}

/* 响应式设计 */
@media screen and (max-width: 1920px) {
  .main-content {
    gap: 16px;
    padding: 16px;
  }
  
  .left-column {
    gap: 16px;
    
    .tech-card {
      &.equipment-distribution {
        height: 280px;
      }
      
      &.map-card {
        height: 380px;
      }
      
      &.farming-timeline {
        height: 260px;
      }
    }
  }
  
  .right-column {
    gap: 16px;
    
    .tech-card {
      &.ai-alert-center {
        height: 240px;
      }
      
      &.water-quality-monitor {
        height: 240px;
      }
      
      &.device-status {
        height: 230px;
      }
      
      &.tailwater-monitor {
        height: 230px;
      }
    }
  }
}
</style>
                    <div class="alert-list-table" v-if="currentDetail.alertList">
                      <div class="list-title">预警列表</div>
                      <div class="alert-table-item" v-for="alert in currentDetail.alertList" :key="alert.id" :class="'alert-' + alert.level">
                        <div class="alert-table-info">
                          <div class="alert-table-level" :class="alert.level">{{ getAlertLevelText(alert.level) }}</div>
                          <div class="alert-table-type">{{ alert.type }}</div>
                          <div class="alert-table-location">{{ alert.location }}</div>
                        </div>
                        <div class="alert-table-details">
                          <div class="alert-table-time">{{ alert.time }}</div>
                          <div class="alert-table-status" :class="alert.status">{{ alert.status }}</div>
                          <div class="alert-table-handler">处理人: {{ alert.handler }}</div>
                        </div>
                      </div>
                    </div>
                  </div>
                </div>
                
                <div class="viz-section" v-if="currentDetail.gradeDistribution">
                  <div class="section-title">合规分析</div>
                  <div class="compliance-charts">
                    <div class="grade-distribution-chart">
                      <div class="chart-title">等级分布</div>
                      <div class="distribution-bars">
                        <div class="dist-bar-item" v-for="item in currentDetail.gradeDistribution" :key="item.name">
                          <div class="dist-bar-label">{{ item.name }}</div>
                          <div class="dist-bar-container">
                            <div class="dist-bar-fill" :style="{ width: item.percentage + '%', backgroundColor: item.color }"></div>
                            <div class="dist-bar-value">{{ item.percentage }}%</div>
                          </div>
                        </div>
                      </div>
                    </div>
                    <div class="city-distribution-chart" v-if="currentDetail.cityDistribution">
                      <div class="chart-title">城市分布</div>
                      <div class="distribution-bars">
                        <div class="dist-bar-item" v-for="item in currentDetail.cityDistribution" :key="item.name">
                          <div class="dist-bar-label">{{ item.name }}</div>
                          <div class="dist-bar-container">
                            <div class="dist-bar-fill" :style="{ width: item.rate + '%', backgroundColor: item.color }"></div>
                            <div class="dist-bar-value">{{ item.rate }}%</div>
                          </div>
                        </div>
                      </div>
                    </div>
                    <div class="monthly-trend-chart" v-if="currentDetail.monthlyTrend">
                      <div class="chart-title">月度趋势</div>
                      <div class="trend-line-chart">
                        <div class="trend-point" v-for="(point, index) in currentDetail.monthlyTrend" :key="index" :style="{ left: (index * 16.6) + '%', bottom: ((point.rate - 94) * 20 + 50) + '%' }">
                          <div class="point-label">{{ point.rate }}%</div>
                        </div>
                      </div>
                    </div>
                    <div class="compliance-sites-list" v-if="currentDetail.complianceSites">
                      <div class="list-title">合规养殖场列表</div>
                      <div class="compliance-site-item" v-for="site in currentDetail.complianceSites" :key="site.name">
                        <div class="compliance-site-info">
                          <div class="compliance-site-name">{{ site.name }}</div>
                          <div class="compliance-site-grade" :class="site.grade">{{ site.grade }}</div>
                        </div>
                        <div class="compliance-site-details">
                          <div class="compliance-detail-item">
                            <span class="detail-label">评分:</span>
                            <span class="detail-value">{{ site.score }}</span>
                          </div>
                          <div class="compliance-detail-item">
                            <span class="detail-label">面积:</span>
                            <span class="detail-value">{{ site.area }}亩</span>
                          </div>
                          <div class="compliance-detail-item">
                            <span class="detail-label">城市:</span>
                            <span class="detail-value">{{ site.city }}</span>
                          </div>
                          <div class="compliance-detail-item">
                            <span class="detail-label">最后检查:</span>
                            <span class="detail-value">{{ site.lastCheck }}</span>
                          </div>
                        </div>
                      </div>
                    </div>
                  </div>
                </div>
                
                <div class="viz-section" v-if="currentDetail.taskStatusDistribution">
                  <div class="section-title">执法分析</div>
                  <div class="enforcement-charts">
                    <div class="task-status-chart">
                      <div class="chart-title">任务状态分布</div>
                      <div class="distribution-bars">
                        <div class="dist-bar-item" v-for="item in currentDetail.taskStatusDistribution" :key="item.name">
                          <div class="dist-bar-label">{{ item.name }}</div>
                          <div class="dist-bar-container">
                            <div class="dist-bar-fill" :style="{ width: item.percentage + '%', backgroundColor: item.color }"></div>
                            <div class="dist-bar-value">{{ item.percentage }}%</div>
                          </div>
                        </div>
                      </div>
                    </div>
                    <div class="task-type-chart" v-if="currentDetail.taskTypeDistribution">
                      <div class="chart-title">任务类型分布</div>
                      <div class="distribution-bars">
                        <div class="dist-bar-item" v-for="item in currentDetail.taskTypeDistribution" :key="item.name">
                          <div class="dist-bar-label">{{ item.name }}</div>
                          <div class="dist-bar-container">
                            <div class="dist-bar-fill" :style="{ width: item.percentage + '%', backgroundColor: item.color }"></div>
                            <div class="dist-bar-value">{{ item.percentage }}%</div>
                          </div>
                        </div>
                      </div>
                    </div>
                    <div class="efficiency-metrics-chart" v-if="currentDetail.efficiencyMetrics">
                      <div class="chart-title">效率指标</div>
                      <div class="efficiency-grid">
                        <div class="efficiency-item" v-for="metric in currentDetail.efficiencyMetrics" :key="metric.name">
                          <div class="efficiency-label">{{ metric.name }}</div>
                          <div class="efficiency-value">{{ metric.value }} {{ metric.unit }}</div>
                          <div class="efficiency-trend" :class="metric.trendClass">{{ metric.trend }}</div>
                        </div>
                      </div>
                    </div>
                    <div class="task-list-table" v-if="currentDetail.taskList">
                      <div class="list-title">任务列表</div>
                      <div class="task-table-item" v-for="task in currentDetail.taskList" :key="task.id" :class="'task-' + task.status">
                        <div class="task-table-info">
                          <div class="task-table-name">{{ task.name }}</div>
                          <div class="task-table-type">{{ task.type }}</div>
                        </div>
                        <div class="task-table-details">
                          <div class="task-table-progress">
                            <div class="progress-bar">
                              <div class="progress-fill" :style="{ width: task.progress + '%' }"></div>
                            </div>
                            <div class="progress-text">{{ task.progress }}%</div>
                          </div>
                          <div class="task-table-handler">处理人: {{ task.handler }}</div>
                          <div class="task-table-time">{{ task.startTime }}</div>
                        </div>
                      </div>
                    </div>
                    <div class="monthly-stats-chart" v-if="currentDetail.monthlyStatistics">
                      <div class="chart-title">月度统计</div>
                      <div class="stats-table">
                        <div class="stats-table-header">
                          <div class="stats-header-cell">月份</div>
                          <div class="stats-header-cell">总数</div>
                          <div class="stats-header-cell">完成</div>
                          <div class="stats-header-cell">完成率</div>
                          <div class="stats-header-cell">平均时间</div>
                        </div>
                        <div class="stats-table-row" v-for="stat in currentDetail.monthlyStatistics" :key="stat.month">
                          <div class="stats-table-cell">{{ stat.month }}</div>
                          <div class="stats-table-cell">{{ stat.total }}</div>
                          <div class="stats-table-cell">{{ stat.completed }}</div>
                          <div class="stats-table-cell">{{ stat.rate }}%</div>
                          <div class="stats-table-cell">{{ stat.avgTime }}h</div>
                        </div>
                      </div>
                    </div>
                  </div>
                </div>
              </div>
            </div>
          </el-tab-pane>
          <el-tab-pane label="设备状态" name="devices">
            <div class="detail-section">
              <div class="device-list">
                <div class="device-item" v-for="device in currentDetail.devices" :key="device.id">
                  <div class="device-icon">{{ device.icon }}</div>
                  <div class="device-info">
                    <div class="device-name">{{ device.name }}</div>
                    <div class="device-type">{{ device.type }}</div>
                  </div>
                  <div class="device-status" :class="device.statusClass">{{ device.statusText }}</div>
                </div>
              </div>
            </div>
          </el-tab-pane>
          <el-tab-pane label="历史趋势" name="history">
            <div class="detail-section">
              <div class="history-chart-placeholder">
                <div class="placeholder-text">历史趋势图表</div>
              </div>
            </div>
          </el-tab-pane>
          <el-tab-pane label="证据包" name="evidence" v-if="currentDetail.evidences && currentDetail.evidences.length > 0">
            <div class="detail-section">
              <div class="evidence-list">
                <div class="evidence-item" v-for="evidence in currentDetail.evidences" :key="evidence.id">
                  <div class="evidence-icon">{{ evidence.icon }}</div>
                  <div class="evidence-info">
                    <div class="evidence-name">{{ evidence.name }}</div>
                    <div class="evidence-time">{{ evidence.time }}</div>
                  </div>
                  <el-button size="small" @click="viewEvidence(evidence)">查看</el-button>
                </div>
              </div>
            </div>
          </el-tab-pane>
        </el-tabs>
      </div>
      <template #footer>
        <el-button @click="showDetailDialog = false">关闭</el-button>
        <el-button type="primary" @click="exportDetail">导出报告</el-button>
      </template>
    </el-dialog>

    <!-- 预警处置弹窗 -->
    <el-dialog 
      v-model="showAlertDialog" 
      title="预警处置" 
      width="50%"
      class="alert-dialog">
      <div class="alert-process-content" v-if="currentAlert">
        <div class="alert-info">
          <div class="alert-level" :class="currentAlert.level">
            {{ getAlertLevelText(currentAlert.level) }}
          </div>
          <div class="alert-title">{{ currentAlert.title }}</div>
          <div class="alert-desc">{{ currentAlert.description }}</div>
        </div>
        <el-form :model="alertForm" label-width="100px">
          <el-form-item label="处置方式">
            <el-select v-model="alertForm.method" style="width: 100%;">
              <el-option label="现场处置" value="onsite" />
              <el-option label="远程指导" value="remote" />
              <el-option label="派单处理" value="dispatch" />
            </el-select>
          </el-form-item>
          <el-form-item label="处置说明">
            <el-input v-model="alertForm.remark" type="textarea" :rows="3"/>
          </el-form-item>
          <el-form-item label="处理人员">
            <el-select v-model="alertForm.handler" style="width: 100%;">
              <el-option label="张三" value="zhangsan" />
              <el-option label="李四" value="lisi" />
              <el-option label="王五" value="wangwu" />
            </el-select>
          </el-form-item>
        </el-form>
      </div>
      <template #footer>
        <el-button @click="showAlertDialog = false">取消</el-button>
        <el-button type="primary" @click="submitAlertProcess">提交处置</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted, onUnmounted, watch } from 'vue'
import { FullScreen } from '@element-plus/icons-vue'
import { ElMessage, ElNotification } from 'element-plus'

// 当前视角
const currentView = ref('supervision')

// 当前时间
const currentTime = ref('')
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

// 顶部KPI迷你卡片数据
const topKPI = ref([
  { id: 'area', value: '2.5万', label: '养殖面积(亩)' },
  { id: 'ponds', value: '131', label: '塘口数量' },
  { id: 'devices', value: '256', label: '感知设备' },
  { id: 'alerts', value: '12', label: '预警事件' }
])

// 获取当前视角文本
const getCurrentViewText = () => {
  const viewMap = {
    supervision: '监管视角',
    farmer: '养殖户视角',
    public: '公众视角'
  }
  return viewMap[currentView.value] || '监管视角'
}

// 地图相关
const mapContainer = ref(null)
const mapLayer = ref('all')
const currentRegion = ref('province')
const mapType = ref('all')
const legendCollapsed = ref(false)
const zoomLevel = ref(1)
const minZoom = 0.5
const maxZoom = 2


// 示范点数据 - 广州、佛山、肇庆等市选取5个示范点（恒兴、太二）
const demoSites = {
  hengxing: {
    id: 'hengxing',
    name: '恒兴南沙基地',
    isKey: true,
    location: '广州市南沙区万顷沙镇',
    area: '500亩',
    subAreas: [
      { name: '生鱼养殖区', area: '300亩', species: '生鱼（乌鳢）' },
      { name: '罗虾养殖区', area: '200亩', species: '罗氏沼虾' }
    ],
    manager: '陈志强',
    phone: '138****6666',
    establishDate: '2025-07',
    waterData: [
      { name: '溶解氧', value: '7.5', unit: 'mg/L', status: 'normal', trend: '→', trendClass: 'neutral' },
      { name: 'pH值', value: '7.8', unit: '', status: 'normal', trend: '↑', trendClass: 'positive' },
      { name: '氨氮', value: '0.25', unit: 'mg/L', status: 'normal', trend: '↓', trendClass: 'positive' },
      { name: '水温', value: '29.5', unit: '°C', status: 'normal', trend: '→', trendClass: 'neutral' }
    ],
    devices: [
      { id: 1, name: '水质传感器H01', type: '水质监测', icon: '📡', statusClass: 'online', statusText: '在线' },
      { id: 2, name: '增氧机H01', type: '增氧设备', icon: '⚡', statusClass: 'online', statusText: '运行中' },
      { id: 3, name: '摄像头H01', type: '视频监控', icon: '📹', statusClass: 'online', statusText: '在线' },
      { id: 4, name: '自动投饵机H01', type: '投喂设备', icon: '🍽️', statusClass: 'online', statusText: '待机' }
    ]
  },
  taier: {
    id: 'taier',
    name: '太二养殖基地',
    isKey: true,
    location: '佛山市顺德区勒流街道',
    area: '320亩',
    species: '鲈鱼、鳜鱼',
    manager: '李明华',
    phone: '139****8888',
    establishDate: '2025-08',
    waterData: [
      { name: '溶解氧', value: '6.8', unit: 'mg/L', status: 'warning', trend: '↓', trendClass: 'negative' },
      { name: 'pH值', value: '7.2', unit: '', status: 'normal', trend: '→', trendClass: 'neutral' },
      { name: '氨氮', value: '0.45', unit: 'mg/L', status: 'warning', trend: '↑', trendClass: 'negative' },
      { name: '水温', value: '28.8', unit: '°C', status: 'normal', trend: '→', trendClass: 'neutral' }
    ],
    devices: [
      { id: 1, name: '水质传感器T01', type: '水质监测', icon: '📡', statusClass: 'online', statusText: '在线' },
      { id: 2, name: '增氧机T01', type: '增氧设备', icon: '⚡', statusClass: 'online', statusText: '运行中' }
    ]
  },
  guangzhou1: {
    id: 'guangzhou1',
    name: '广州番禺示范点',
    isKey: false,
    location: '广州市番禺区石楼镇',
    area: '180亩',
    species: '草鱼、鲢鱼',
    manager: '王建国',
    phone: '137****5555',
    establishDate: '2025-09'
  },
  foshan: {
    id: 'foshan',
    name: '佛山南海示范点',
    isKey: false,
    location: '佛山市南海区九江镇',
    area: '150亩',
    species: '加州鲈',
    manager: '张伟东',
    phone: '136****4444',
    establishDate: '2025-09'
  },
  zhaoqing: {
    id: 'zhaoqing',
    name: '肇庆高要示范点',
    isKey: false,
    location: '肇庆市高要区金利镇',
    area: '200亩',
    species: '罗非鱼',
    manager: '刘志远',
    phone: '135****3333',
    establishDate: '2025-10'
  }
}

// 当前选中的示范点
const selectedDemoSite = ref(null)

// 核心指标 - 监管视角
const supervisionStats = reactive([
  {
    id: 1,
    label: '养殖总面积',
    value: '1,240',
    unit: 'km²',
    icon: '🌊',
    trend: '↑',
    change: '+2.5%',
    trendClass: 'positive',
    isWarning: false,
    isDanger: false
  },
  {
    id: 2,
    label: '风险塘口',
    value: '23',
    unit: '个',
    icon: '⚠️',
    trend: '↑',
    change: '+5',
    trendClass: 'negative',
    isWarning: true,
    isDanger: false
  },
  {
    id: 3,
    label: '设备在线率',
    value: '96.85',
    unit: '%',
    icon: '📡',
    trend: '→',
    change: '0%',
    trendClass: 'neutral',
    isWarning: false,
    isDanger: false
  },
  {
    id: 4,
    label: '今日预警',
    value: '12',
    unit: '条',
    icon: '🚨',
    trend: '↑',
    change: '+3',
    trendClass: 'negative',
    isWarning: false,
    isDanger: true
  },
  {
    id: 5,
    label: '合规养殖场',
    value: '328',
    unit: '家',
    icon: '🏭',
    trend: '↑',
    change: '+8',
    trendClass: 'positive',
    isWarning: false,
    isDanger: false
  },
  {
    id: 6,
    label: '执法任务',
    value: '5',
    unit: '项',
    icon: '👮',
    trend: '→',
    change: '0',
    trendClass: 'neutral',
    isWarning: false,
    isDanger: false
  }
])

// 核心指标 - 养殖户视角
const farmerStats = reactive([
  {
    id: 1,
    label: '自有塘口',
    value: '8',
    unit: '个',
    icon: '🏠',
    trend: '→',
    change: '0',
    trendClass: 'neutral',
    isWarning: false,
    isDanger: false
  },
  {
    id: 2,
    label: '养殖面积',
    value: '156',
    unit: '亩',
    icon: '🌊',
    trend: '↑',
    change: '+12亩',
    trendClass: 'positive',
    isWarning: false,
    isDanger: false
  },
  {
    id: 3,
    label: '水质达标率',
    value: '98.5',
    unit: '%',
    icon: '💧',
    trend: '↑',
    change: '+2.3%',
    trendClass: 'positive',
    isWarning: false,
    isDanger: false
  },
  {
    id: 4,
    label: '待办事项',
    value: '3',
    unit: '项',
    icon: '📋',
    trend: '↓',
    change: '-2',
    trendClass: 'positive',
    isWarning: false,
    isDanger: false
  },
  {
    id: 5,
    label: '本月收益',
    value: '12.8',
    unit: '万元',
    icon: '💰',
    trend: '↑',
    change: '+15%',
    trendClass: 'positive',
    isWarning: false,
    isDanger: false
  },
  {
    id: 6,
    label: '鱼群健康',
    value: '良好',
    unit: '',
    icon: '🐟',
    trend: '→',
    change: '',
    trendClass: 'positive',
    isWarning: false,
    isDanger: false
  }
])

// 核心指标 - 公众视角
const publicStats = reactive([
  {
    id: 1,
    label: '监测点总数',
    value: '156',
    unit: '个',
    icon: '📍',
    trend: '↑',
    change: '+12',
    trendClass: 'positive',
    isWarning: false,
    isDanger: false
  },
  {
    id: 2,
    label: '环境达标率',
    value: '97.2',
    unit: '%',
    icon: '🌿',
    trend: '↑',
    change: '+1.5%',
    trendClass: 'positive',
    isWarning: false,
    isDanger: false
  },
  {
    id: 3,
    label: '水质优良率',
    value: '94.8',
    unit: '%',
    icon: '💧',
    trend: '↑',
    change: '+3.2%',
    trendClass: 'positive',
    isWarning: false,
    isDanger: false
  },
  {
    id: 4,
    label: '生态指数',
    value: 'A',
    unit: '级',
    icon: '🌳',
    trend: '→',
    change: '',
    trendClass: 'positive',
    isWarning: false,
    isDanger: false
  }
])

// 当前显示的指标
const currentStats = computed(() => {
  switch (currentView.value) {
    case 'supervision':
      return supervisionStats
    case 'farmer':
      return farmerStats
    case 'public':
      return publicStats
    default:
      return supervisionStats
  }
})

// 养殖区域数据 - 广州、佛山、肇庆示范点
const farmingAreas = reactive([
  { id: 1, name: '恒兴南沙基地', x: 100, y: 150, width: 120, height: 80, type: 'pond', status: 'normal', species: '生鱼、罗虾' },
  { id: 2, name: '太二养殖基地', x: 280, y: 180, width: 100, height: 60, type: 'pond', status: 'warning', species: '鲈鱼、鳜鱼' },
  { id: 3, name: '广州番禺示范点', x: 450, y: 200, width: 100, height: 70, type: 'pond', status: 'normal', species: '草鱼、鲢鱼' },
  { id: 4, name: '佛山南海示范点', x: 600, y: 150, width: 80, height: 50, type: 'pond', status: 'normal', species: '加州鲈' },
  { id: 5, name: '肇庆高要示范点', x: 150, y: 280, width: 100, height: 70, type: 'pond', status: 'normal', species: '罗非鱼' }
])

// 无人机数据 - 空域监测
const drones = reactive([
  { 
    id: 1, 
    name: '无人机A01', 
    x: 380, 
    y: 240, 
    online: true, 
    battery: 85, 
    status: 'patrol', 
    siteId: 'hengxing',
    altitude: 120,
    speed: 15,
    airQuality: {
      pm25: 35,
      pm10: 52,
      temperature: 26.5,
      humidity: 78
    },
    lastUpdate: new Date()
  },
  { 
    id: 2, 
    name: '无人机A02', 
    x: 270, 
    y: 300, 
    online: true, 
    battery: 62, 
    status: 'patrol', 
    siteId: 'taier',
    altitude: 100,
    speed: 12,
    airQuality: {
      pm25: 42,
      pm10: 68,
      temperature: 27.2,
      humidity: 82
    },
    lastUpdate: new Date()
  },
  { 
    id: 3, 
    name: '无人机A03', 
    x: 550, 
    y: 280, 
    online: false, 
    battery: 0, 
    status: 'offline', 
    siteId: 'guangzhou1',
    altitude: 0,
    speed: 0,
    airQuality: null,
    lastUpdate: null
  }
])

// 无人船数据 - 水域监测
const ships = reactive([
  { 
    id: 1, 
    name: '无人船B01', 
    x: 360, 
    y: 260, 
    online: true, 
    battery: 78, 
    status: 'monitor', 
    siteId: 'hengxing',
    depth: 3.5,
    speed: 5,
    waterQuality: {
      dissolvedOxygen: 7.8,
      ph: 7.5,
      ammoniaNitrogen: 0.25,
      waterTemp: 24.5,
      turbidity: 12
    },
    lastUpdate: new Date()
  },
  { 
    id: 2, 
    name: '无人船B02', 
    x: 260, 
    y: 310, 
    online: true, 
    battery: 91, 
    status: 'monitor', 
    siteId: 'taier',
    depth: 2.8,
    speed: 4,
    waterQuality: {
      dissolvedOxygen: 6.8,
      ph: 7.2,
      ammoniaNitrogen: 0.35,
      waterTemp: 25.1,
      turbidity: 18
    },
    lastUpdate: new Date()
  },
  { 
    id: 3, 
    name: '无人船B03', 
    x: 450, 
    y: 200, 
    online: true, 
    battery: 55, 
    status: 'returning', 
    siteId: 'guangzhou1',
    depth: 4.2,
    speed: 8,
    waterQuality: {
      dissolvedOxygen: 8.2,
      ph: 7.6,
      ammoniaNitrogen: 0.18,
      waterTemp: 23.8,
      turbidity: 8
    },
    lastUpdate: new Date()
  }
])

// 岸基传感器数据 - 岸线监测
const sensors = reactive([
  { 
    id: 1, 
    name: '传感器S01', 
    x: 365, 
    y: 250, 
    online: true, 
    status: 'normal', 
    siteId: 'hengxing',
    type: 'shore',
    ecology: {
      vegetationCover: 85,
      soilMoisture: 42,
      biodiversity: 78
    },
    environment: {
      noise: 45,
      light: 3200,
      windSpeed: 2.5
    },
    lastUpdate: new Date()
  },
  { 
    id: 2, 
    name: '传感器S02', 
    x: 265, 
    y: 305, 
    online: true, 
    status: 'warning', 
    siteId: 'taier',
    type: 'shore',
    ecology: {
      vegetationCover: 72,
      soilMoisture: 38,
      biodiversity: 65
    },
    environment: {
      noise: 58,
      light: 2800,
      windSpeed: 3.2
    },
    lastUpdate: new Date()
  },
  { 
    id: 3, 
    name: '传感器S03', 
    x: 455, 
    y: 195, 
    online: true, 
    status: 'normal', 
    siteId: 'guangzhou1',
    type: 'shore',
    ecology: {
      vegetationCover: 90,
      soilMoisture: 48,
      biodiversity: 82
    },
    environment: {
      noise: 42,
      light: 3500,
      windSpeed: 2.1
    },
    lastUpdate: new Date()
  },
  { 
    id: 4, 
    name: '传感器S04', 
    x: 200, 
    y: 350, 
    online: true, 
    status: 'normal', 
    siteId: 'foshan',
    type: 'shore',
    ecology: {
      vegetationCover: 88,
      soilMoisture: 45,
      biodiversity: 80
    },
    environment: {
      noise: 48,
      light: 3100,
      windSpeed: 2.8
    },
    lastUpdate: new Date()
  },
  { 
    id: 5, 
    name: '传感器S05', 
    x: 155, 
    y: 380, 
    online: true, 
    status: 'normal', 
    siteId: 'zhaoqing',
    type: 'shore',
    ecology: {
      vegetationCover: 92,
      soilMoisture: 52,
      biodiversity: 88
    },
    environment: {
      noise: 38,
      light: 3800,
      windSpeed: 1.8
    },
    lastUpdate: new Date()
  },
  { 
    id: 6, 
    name: '传感器S06', 
    x: 390, 
    y: 230, 
    online: false, 
    status: 'offline', 
    siteId: 'hengxing',
    type: 'shore',
    ecology: null,
    environment: null,
    lastUpdate: null
  }
])

// 无人机轨迹
const droneTrails = reactive([
  { id: 1, path: 'M380,240 Q400,220 420,230 T450,220' },
  { id: 2, path: 'M270,300 Q290,280 310,290 T340,280' }
])

// 无人船轨迹
const shipTrails = reactive([
  { id: 1, path: 'M360,260 Q380,270 400,265 T420,270' },
  { id: 2, path: 'M260,310 Q280,320 300,315 T320,320' }
])

// 预警热点标记
const alertMarkers = reactive([
  { id: 1, x: 265, y: 305, level: 'warning', siteId: 'taier', type: 'water' },
  { id: 2, x: 390, y: 230, level: 'info', siteId: 'hengxing', type: 'device' }
])

// 碳足迹监测数据
const carbonFootprintData = reactive([
  {
    id: 1,
    name: '恒兴南沙基地',
    x: 390,
    y: 245,
    emission: 85.6,
    level: 'medium',
    siteId: 'hengxing',
    monthlyData: [78.2, 82.1, 85.6, 79.3, 88.5, 85.6],
    reduction: 12.5,
    measures: ['光伏发电系统', '尾水生态处理', '节能增氧设备'],
    target: 70
  },
  {
    id: 2,
    name: '太二养殖基地',
    x: 280,
    y: 310,
    emission: 112.3,
    level: 'high',
    siteId: 'taier',
    monthlyData: [105.8, 108.2, 112.3, 115.6, 110.2, 112.3],
    reduction: 5.2,
    measures: ['计划安装光伏', '优化投喂策略'],
    target: 90
  },
  {
    id: 3,
    name: '广州番禺示范点',
    x: 450,
    y: 200,
    emission: 42.8,
    level: 'low',
    siteId: 'guangzhou1',
    monthlyData: [48.5, 45.2, 42.8, 40.1, 43.5, 42.8],
    reduction: 18.6,
    measures: ['生态养殖模式', '循环水系统', '太阳能供电'],
    target: 35
  },
  {
    id: 4,
    name: '佛山南海示范点',
    x: 210,
    y: 350,
    emission: 68.5,
    level: 'medium',
    siteId: 'foshan',
    monthlyData: [72.3, 70.1, 68.5, 65.8, 69.2, 68.5],
    reduction: 8.5,
    measures: ['尾水处理升级', '节能设备改造'],
    target: 55
  },
  {
    id: 5,
    name: '肇庆高要示范点',
    x: 158,
    y: 380,
    emission: 35.2,
    level: 'low',
    siteId: 'zhaoqing',
    monthlyData: [42.1, 38.5, 35.2, 33.8, 36.1, 35.2],
    reduction: 22.3,
    measures: ['生态养殖', '人工湿地', '碳中和试点'],
    target: 30
  }
])

// 碳足迹热力区域
const carbonZones = reactive([
  { id: 1, cx: 390, cy: 245, rx: 80, ry: 50, level: 'medium', name: '南沙养殖区' },
  { id: 2, cx: 280, cy: 310, rx: 60, ry: 40, level: 'high', name: '顺德养殖区' },
  { id: 3, cx: 450, cy: 200, rx: 50, ry: 35, level: 'low', name: '番禺养殖区' },
  { id: 4, cx: 210, cy: 350, rx: 55, ry: 38, level: 'medium', name: '南海养殖区' },
  { id: 5, cx: 158, cy: 380, rx: 45, ry: 30, level: 'low', name: '高要养殖区' }
])

// 碳足迹统计
const carbonStats = reactive({
  totalEmission: 344.4,
  avgEmission: 68.88,
  reductionRate: 13.4,
  lowCount: 2,
  mediumCount: 2,
  highCount: 1
})

// 预警统计
const alertStats = reactive({
  today: 12,
  processing: 5,
  resolved: 7,
  responseRate: 95,
  danger: 3,
  warning: 4,
  safe: 15
})

// 预警列表 - 2025年7月后数据
const alertList = reactive([
  {
    id: 1,
    title: '太二养殖基地溶解氧偏低',
    level: 'warning',
    type: 'water',
    typeText: '水质预警',
    time: '2025-08-15 10:25',
    location: '太二养殖基地A区',
    siteId: 'taier',
    description: '溶解氧浓度降至6.8mg/L，建议开启增氧设备',
    status: 'pending'
  },
  {
    id: 2,
    title: '恒兴南沙基地传感器离线',
    level: 'info',
    type: 'device',
    typeText: '设备预警',
    time: '2025-08-15 09:45',
    location: '恒兴南沙基地',
    siteId: 'hengxing',
    description: '传感器S06已离线超过1小时',
    status: 'processing'
  },
  {
    id: 3,
    title: '广州番禺示范点水质异常',
    level: 'warning',
    type: 'water',
    typeText: '水质预警',
    time: '2025-08-15 09:30',
    location: '广州番禺示范点',
    siteId: 'guangzhou1',
    description: 'pH值波动较大，建议关注',
    status: 'pending'
  },
  {
    id: 4,
    title: '佛山南海示范点鱼群活动异常',
    level: 'info',
    type: 'fish',
    typeText: '鱼群异常',
    time: '2025-08-15 08:50',
    location: '佛山南海示范点',
    siteId: 'foshan',
    description: '鱼群活跃度下降15%，建议检查水质',
    status: 'processing'
  },
  {
    id: 5,
    title: '肇庆高要示范点设备维护提醒',
    level: 'info',
    type: 'device',
    typeText: '设备预警',
    time: '2025-08-15 08:30',
    location: '肇庆高要示范点',
    siteId: 'zhaoqing',
    description: '增氧机运行时长已达维护周期',
    status: 'resolved'
  }
])

const alertFilter = ref('all')
const filteredAlerts = computed(() => {
  if (alertFilter.value === 'all') return alertList
  return alertList.filter(a => a.type === alertFilter.value)
})

// 水质指标
const waterQualityMetrics = reactive([
  { name: '溶解氧', value: 7.8, unit: 'mg/L', min: 5.0, max: 12.0, percentage: 65, status: 'normal' },
  { name: 'pH值', value: 7.5, unit: '', min: 6.5, max: 8.5, percentage: 50, status: 'normal' },
  { name: '氨氮', value: 0.3, unit: 'mg/L', min: 0, max: 1.0, percentage: 30, status: 'normal' },
  { name: '水温', value: 24.5, unit: '°C', min: 15, max: 32, percentage: 55, status: 'normal' },
  { name: '浊度', value: 15, unit: 'NTU', min: 0, max: 50, percentage: 30, status: 'normal' }
])

// AI分析结果
const aiAnalysisResults = reactive([
  { id: 1, icon: '🔮', title: '水质预测', result: '未来24小时水质稳定', resultClass: 'success', confidence: 92 },
  { id: 2, icon: '🐟', title: '鱼群健康评估', result: '整体健康状态良好', resultClass: 'success', confidence: 88 },
  { id: 3, icon: '⚠️', title: '风险预警', result: '发现2处潜在风险点', resultClass: 'warning', confidence: 85 },
  { id: 4, icon: '📊', title: '产量预测', result: '预计本月产量+12%', resultClass: 'success', confidence: 79 }
])

// 效能指标
const efficiencyMetrics = reactive([
  { icon: '📉', label: '人工成本降幅', value: '-35%', valueClass: 'positive' },
  { icon: '🌊', label: '尾水达标率', value: '98%', valueClass: 'positive' },
  { icon: '🐟', label: '病害发生率', value: '-15%', valueClass: 'positive' },
  { icon: '⚡', label: '响应时间', value: '-40%', valueClass: 'positive' }
])

// 详情弹窗
const showDetailDialog = ref(false)
const detailTitle = ref('')
const detailTab = ref('basic')
const currentDetail = ref(null)

// 预警处置弹窗
const showAlertDialog = ref(false)
const currentAlert = ref(null)
const alertForm = reactive({
  method: 'onsite',
  remark: '',
  handler: ''
})

// 趋势周期
const trendPeriod = ref('24h')

// 方法
const getAreaColor = (type) => {
  const colors = {
    cage: 'rgba(0, 150, 255, 0.3)',
    pond: 'rgba(0, 200, 100, 0.3)',
    enclosure: 'rgba(150, 100, 255, 0.3)'
  }
  return colors[type] || 'rgba(100, 100, 100, 0.3)'
}

const getAreaStroke = (status) => {
  const strokes = {
    normal: 'rgba(0, 255, 136, 0.8)',
    warning: 'rgba(255, 170, 0, 0.8)',
    danger: 'rgba(255, 77, 79, 0.8)'
  }
  return strokes[status] || 'rgba(100, 100, 100, 0.8)'
}

const getAlertIcon = (level) => {
  const icons = {
    danger: '🔴',
    warning: '🟡',
    info: '🔵'
  }
  return icons[level] || '⚪'
}

const getAlertLevelText = (level) => {
  const texts = {
    danger: '高风险',
    warning: '中风险',
    info: '低风险'
  }
  return texts[level] || '未知'
}

const getAlertTagType = (type) => {
  const types = {
    water: 'primary',
    fish: 'warning',
    violation: 'danger',
    device: 'info'
  }
  return types[type] || ''
}

// 碳足迹相关方法
const getCarbonColor = (level) => {
  const colors = {
    low: '#00ff88',
    medium: '#ffaa00',
    high: '#ff4d4f'
  }
  return colors[level] || '#a0d0ff'
}

const getCarbonLevelText = (level) => {
  const texts = {
    low: '低排放',
    medium: '中排放',
    high: '高排放'
  }
  return texts[level] || '未知'
}

const showCarbonDetail = (carbon) => {
  detailTitle.value = `${carbon.name} - 碳足迹详情`
  currentDetail.value = {
    name: carbon.name,
    type: 'carbon',
    typeText: '碳足迹监测',
    area: '-',
    density: '-',
    manager: '-',
    phone: '-',
    status: carbon.level,
    carbonData: {
      emission: carbon.emission,
      level: carbon.level,
      levelText: getCarbonLevelText(carbon.level),
      reduction: carbon.reduction,
      target: carbon.target,
      measures: carbon.measures,
      monthlyData: carbon.monthlyData
    },
    waterData: [],
    devices: [],
    evidences: [
      { id: 1, name: '碳排放报告', icon: '📊', time: '2025-08-15' },
      { id: 2, name: '减排措施清单', icon: '📋', time: '2025-08-15' }
    ]
  }
  showDetailDialog.value = true
}

const showCarbonZoneDetail = (zone) => {
  const zoneCarbons = carbonFootprintData.filter(c => {
    const dx = Math.abs(c.x - zone.cx)
    const dy = Math.abs(c.y - zone.cy)
    return dx < zone.rx && dy < zone.ry
  })
  const totalEmission = zoneCarbons.reduce((sum, c) => sum + c.emission, 0)
  
  detailTitle.value = `${zone.name} - 区域碳足迹`
  currentDetail.value = {
    name: zone.name,
    type: 'carbonZone',
    typeText: '区域碳足迹',
    area: '-',
    density: '-',
    manager: '-',
    phone: '-',
    status: zone.level,
    carbonData: {
      emission: totalEmission.toFixed(1),
      level: zone.level,
      levelText: getCarbonLevelText(zone.level),
      siteCount: zoneCarbons.length,
      sites: zoneCarbons.map(c => ({ name: c.name, emission: c.emission }))
    },
    waterData: [],
    devices: [],
    evidences: []
  }
  showDetailDialog.value = true
}

// 视角切换
const handleViewSwitch = (view) => {
  currentView.value = view
  ElMessage.success(`已切换到${view === 'supervision' ? '监管' : view === 'farmer' ? '养殖户' : '公众'}视角`)
}

// 地图操作
const zoomIn = () => {
  if (zoomLevel.value < maxZoom) {
    zoomLevel.value += 0.2
    updateMapZoom()
    ElMessage.success('放大地图')
  } else {
    ElMessage.warning('已达到最大缩放级别')
  }
}

const zoomOut = () => {
  if (zoomLevel.value > minZoom) {
    zoomLevel.value -= 0.2
    updateMapZoom()
    ElMessage.success('缩小地图')
  } else {
    ElMessage.warning('已达到最小缩放级别')
  }
}

const resetView = () => {
  zoomLevel.value = 1
  updateMapZoom()
  ElMessage.success('重置视图')
}

const updateMapZoom = () => {
  const mapElement = mapContainer.value
  if (mapElement) {
    const svgElement = mapElement.querySelector('svg')
    if (svgElement) {
      svgElement.style.transform = `scale(${zoomLevel.value})`
      svgElement.style.transformOrigin = 'center center'
      svgElement.style.transition = 'transform 0.3s ease'
    }
  }
}

const toggleFullScreen = () => {
  if (!document.fullscreenElement) {
    mapContainer.value?.requestFullscreen()
  } else {
    document.exitFullscreen()
  }
}

// 切换图例折叠状态
const toggleLegend = () => {
  legendCollapsed.value = !legendCollapsed.value
}

// 显示示范点详情
const showDemoSiteDetail = (siteId) => {
  const site = demoSites[siteId]
  if (site) {
    selectedDemoSite.value = site
  }
}

// 查看示范点详情
const viewDemoSiteDetail = () => {
  if (selectedDemoSite.value) {
    const site = selectedDemoSite.value
    detailTitle.value = site.name + ' - 详情'
    currentDetail.value = {
      name: site.name,
      type: 'demo',
      typeText: site.isKey ? '重点示范点' : '示范点',
      area: site.area,
      density: '-',
      manager: site.manager || '-',
      phone: site.phone || '-',
      status: 'normal',
      waterData: site.waterData || [],
      devices: site.devices || [],
      evidences: [
        { id: 1, name: '养殖档案', icon: '📄', time: '2024-01-15' },
        { id: 2, name: '巡检记录', icon: '📷', time: '2024-01-15' }
      ]
    }
    showDetailDialog.value = true
    selectedDemoSite.value = null
  }
}

// 预警标记点击 - 联动到预警列表
const handleAlertMarkerClick = (alertMarker) => {
  const alert = alertList.find(a => a.siteId === alertMarker.siteId && a.type === alertMarker.type)
  if (alert) {
    handleAlertClick(alert)
  } else {
    const site = demoSites[alertMarker.siteId]
    if (site) {
      ElMessage.info(`${site.name} - ${alertMarker.type === 'water' ? '水质预警' : '设备预警'}`)
    }
  }
}

// 预警列表点击 - 高亮地图标记
const handleAlertClick = (alert) => {
  currentAlert.value = alert
  const site = demoSites[alert.siteId]
  if (site) {
    selectedDemoSite.value = site
  }
  detailTitle.value = '预警详情'
  currentDetail.value = {
    name: alert.title,
    type: alert.type,
    typeText: alert.typeText,
    area: '-',
    density: '-',
    manager: site?.manager || '-',
    phone: site?.phone || '-',
    status: alert.level,
    waterData: site?.waterData || [],
    devices: site?.devices || [],
    evidences: [
      { id: 1, name: '预警截图', icon: '📷', time: alert.time },
      { id: 2, name: '数据记录', icon: '📊', time: alert.time }
    ]
  }
  showDetailDialog.value = true
}

// 显示区域详情
const showAreaDetail = (area) => {
  detailTitle.value = area.name + ' - 详情'
  currentDetail.value = {
    name: area.name,
    type: area.type,
    typeText: area.type === 'cage' ? '网箱养殖' : area.type === 'pond' ? '池塘养殖' : '围网养殖',
    area: (area.width * area.height / 10000).toFixed(2),
    density: Math.floor(Math.random() * 30 + 60),
    manager: '张经理',
    phone: '138****8888',
    status: area.status,
    waterData: [
      { name: '溶解氧', value: '7.8', unit: 'mg/L', status: 'normal', trend: '↑', trendClass: 'positive' },
      { name: 'pH值', value: '7.5', unit: '', status: 'normal', trend: '→', trendClass: 'neutral' },
      { name: '氨氮', value: '0.3', unit: 'mg/L', status: 'normal', trend: '↓', trendClass: 'positive' },
      { name: '水温', value: '24.5', unit: '°C', status: 'normal', trend: '→', trendClass: 'neutral' }
    ],
    devices: [
      { id: 1, name: '传感器S01', type: '水质监测', icon: '📡', statusClass: 'online', statusText: '在线' },
      { id: 2, name: '增氧机01', type: '增氧设备', icon: '⚡', statusClass: 'online', statusText: '运行中' },
      { id: 3, name: '摄像头01', type: '视频监控', icon: '📹', statusClass: 'online', statusText: '在线' }
    ],
    evidences: [
      { id: 1, name: '水质检测报告', icon: '📄', time: '2024-01-15 10:30' },
      { id: 2, name: '巡检照片', icon: '📷', time: '2024-01-15 09:00' },
      { id: 3, name: '操作日志', icon: '📝', time: '2024-01-15 08:00' }
    ]
  }
  showDetailDialog.value = true
}

// 显示设备信息
const showDeviceInfo = (device, type) => {
  const typeText = type === 'drone' ? '无人机' : type === 'ship' ? '无人船' : '岸基传感器'
  const monitorType = type === 'drone' ? '空域监测' : type === 'ship' ? '水域监测' : '岸线监测'
  detailTitle.value = `${device.name} - ${monitorType}详情`
  
  let monitorData = []
  let deviceStatus = []
  
  if (type === 'drone' && device.airQuality) {
    monitorData = [
      { name: 'PM2.5', value: device.airQuality.pm25, unit: 'μg/m³', status: device.airQuality.pm25 > 75 ? 'danger' : device.airQuality.pm25 > 35 ? 'warning' : 'normal', trend: '→', trendClass: 'neutral' },
      { name: 'PM10', value: device.airQuality.pm10, unit: 'μg/m³', status: device.airQuality.pm10 > 150 ? 'danger' : device.airQuality.pm10 > 70 ? 'warning' : 'normal', trend: '→', trendClass: 'neutral' },
      { name: '温度', value: device.airQuality.temperature, unit: '°C', status: 'normal', trend: '↑', trendClass: 'positive' },
      { name: '湿度', value: device.airQuality.humidity, unit: '%', status: 'normal', trend: '→', trendClass: 'neutral' }
    ]
    deviceStatus = [
      { name: '飞行高度', value: device.altitude, unit: 'm' },
      { name: '飞行速度', value: device.speed, unit: 'km/h' },
      { name: '电池电量', value: device.battery, unit: '%' },
      { name: '工作状态', value: device.status === 'patrol' ? '巡检中' : device.status === 'offline' ? '离线' : '返航', unit: '' }
    ]
  } else if (type === 'ship' && device.waterQuality) {
    monitorData = [
      { name: '溶解氧', value: device.waterQuality.dissolvedOxygen, unit: 'mg/L', status: device.waterQuality.dissolvedOxygen < 5 ? 'danger' : device.waterQuality.dissolvedOxygen < 6 ? 'warning' : 'normal', trend: '→', trendClass: 'neutral' },
      { name: 'pH值', value: device.waterQuality.ph, unit: '', status: device.waterQuality.ph < 6.5 || device.waterQuality.ph > 8.5 ? 'danger' : device.waterQuality.ph < 7 || device.waterQuality.ph > 8 ? 'warning' : 'normal', trend: '→', trendClass: 'neutral' },
      { name: '氨氮', value: device.waterQuality.ammoniaNitrogen, unit: 'mg/L', status: device.waterQuality.ammoniaNitrogen > 0.5 ? 'danger' : device.waterQuality.ammoniaNitrogen > 0.3 ? 'warning' : 'normal', trend: '↓', trendClass: 'positive' },
      { name: '水温', value: device.waterQuality.waterTemp, unit: '°C', status: 'normal', trend: '→', trendClass: 'neutral' },
      { name: '浊度', value: device.waterQuality.turbidity, unit: 'NTU', status: device.waterQuality.turbidity > 20 ? 'warning' : 'normal', trend: '→', trendClass: 'neutral' }
    ]
    deviceStatus = [
      { name: '水深', value: device.depth, unit: 'm' },
      { name: '航速', value: device.speed, unit: 'km/h' },
      { name: '电池电量', value: device.battery, unit: '%' },
      { name: '工作状态', value: device.status === 'monitor' ? '监测中' : device.status === 'returning' ? '返航中' : '离线', unit: '' }
    ]
  } else if (type === 'sensor' && device.ecology) {
    monitorData = [
      { name: '植被覆盖', value: device.ecology.vegetationCover, unit: '%', status: device.ecology.vegetationCover < 70 ? 'warning' : 'normal', trend: '→', trendClass: 'neutral' },
      { name: '土壤湿度', value: device.ecology.soilMoisture, unit: '%', status: 'normal', trend: '→', trendClass: 'neutral' },
      { name: '生物多样性', value: device.ecology.biodiversity, unit: '指数', status: device.ecology.biodiversity < 60 ? 'warning' : 'normal', trend: '↑', trendClass: 'positive' },
      { name: '噪音水平', value: device.environment?.noise || '-', unit: 'dB', status: (device.environment?.noise || 0) > 55 ? 'warning' : 'normal', trend: '→', trendClass: 'neutral' },
      { name: '风速', value: device.environment?.windSpeed || '-', unit: 'm/s', status: 'normal', trend: '→', trendClass: 'neutral' }
    ]
    deviceStatus = [
      { name: '传感器类型', value: '岸基监测', unit: '' },
      { name: '在线状态', value: device.online ? '在线' : '离线', unit: '' },
      { name: '设备状态', value: device.status === 'normal' ? '正常' : device.status === 'warning' ? '预警' : '离线', unit: '' }
    ]
  }
  
  currentDetail.value = {
    name: device.name,
    type: typeText,
    typeText: monitorType,
    area: '-',
    density: '-',
    manager: '-',
    phone: '-',
    status: device.online ? 'online' : 'offline',
    monitorType: monitorType,
    monitorData: monitorData,
    deviceStatus: deviceStatus,
    lastUpdate: device.lastUpdate ? formatTime(device.lastUpdate) : '-',
    waterData: [],
    devices: [
      { 
        id: 1, 
        name: device.name, 
        type: typeText, 
        icon: type === 'drone' ? '🚁' : type === 'ship' ? '🚤' : '📡', 
        statusClass: device.online ? 'online' : 'offline', 
        statusText: device.online ? '在线' : '离线' 
      }
    ],
    evidences: []
  }
  showDetailDialog.value = true
}

const formatTime = (date) => {
  if (!date) return '-'
  const d = new Date(date)
  return `${d.getFullYear()}-${String(d.getMonth() + 1).padStart(2, '0')}-${String(d.getDate()).padStart(2, '0')} ${String(d.getHours()).padStart(2, '0')}:${String(d.getMinutes()).padStart(2, '0')}:${String(d.getSeconds()).padStart(2, '0')}`
}

// 显示预警详情
const showAlertDetail = (alert) => {
  detailTitle.value = '预警详情'
  currentDetail.value = {
    name: alert.title,
    type: alert.type,
    typeText: alert.typeText,
    area: '-',
    density: '-',
    manager: '-',
    phone: '-',
    status: alert.level,
    waterData: [],
    devices: [],
    evidences: [
      { id: 1, name: '预警截图', icon: '📷', time: alert.time },
      { id: 2, name: '数据记录', icon: '📊', time: alert.time }
    ]
  }
  showDetailDialog.value = true
}

// 处理预警
const handleAlert = (alert, action) => {
  if (action === 'process') {
    currentAlert.value = alert
    showAlertDialog.value = true
  } else {
    showAlertDetail(alert)
  }
}

// 提交预警处置
const submitAlertProcess = () => {
  ElMessage.success('处置已提交')
  showAlertDialog.value = false
  alertForm.method = 'onsite'
  alertForm.remark = ''
  alertForm.handler = ''
}

// 指标点击
const handleStatClick = (stat) => {
  switch (stat.id) {
    case 1:
      showFarmingAreaDetail()
      break
    case 2:
      showRiskPondDetail()
      break
    case 3:
      showDeviceOnlineRateDetail()
      break
    case 4:
      showTodayAlertDetail()
      break
    case 5:
      showComplianceFarmDetail()
      break
    case 6:
      showEnforcementTaskDetail()
      break
    default:
      ElMessage.info(`查看${stat.label}详情`)
  }
}

const showFarmingAreaDetail = () => {
  detailTitle.value = '养殖总面积详情'
  detailTab.value = 'basic'
  currentDetail.value = {
    name: '全省养殖总面积',
    typeText: '面积统计',
    area: '1,240',
    density: '85',
    lastUpdate: formatDate(new Date()),
    deviceStatus: [
      { name: '示范点数量', value: '5', unit: '个' },
      { name: '覆盖城市', value: '3', unit: '个' },
      { name: '总面积', value: '1,240', unit: 'km²' },
      { name: '利用率', value: '92', unit: '%' }
    ],
    monitorData: [
      { name: '总养殖面积', value: '1,240', unit: 'km²', trend: '↑', trendClass: 'positive', status: 'normal' },
      { name: '网箱养殖', value: '420', unit: 'km²', trend: '↑', trendClass: 'positive', status: 'normal' },
      { name: '池塘养殖', value: '580', unit: 'km²', trend: '→', trendClass: 'neutral', status: 'normal' },
      { name: '围栏养殖', value: '240', unit: 'km²', trend: '↑', trendClass: 'positive', status: 'normal' },
      { name: '平均密度', value: '85', unit: '%', trend: '↑', trendClass: 'positive', status: 'normal' },
      { name: '利用率', value: '92', unit: '%', trend: '↑', trendClass: 'positive', status: 'normal' }
    ],
    demoSites: [
      { name: '恒兴南沙基地', city: '广州市', area: '500', species: '生鱼300亩、罗虾200亩', status: 'normal', density: '95', utilization: '98' },
      { name: '太二养殖基地', city: '佛山市', area: '450', species: '鲈鱼、鳜鱼', status: 'warning', density: '88', utilization: '92' },
      { name: '广州番禺示范点', city: '广州市', area: '380', species: '草鱼、鲢鱼', status: 'normal', density: '82', utilization: '89' },
      { name: '佛山南海示范点', city: '佛山市', area: '320', species: '加州鲈', status: 'normal', density: '86', utilization: '91' },
      { name: '肇庆高要示范点', city: '肇庆市', area: '280', species: '罗非鱼', status: 'normal', density: '80', utilization: '87' }
    ],
    areaDistribution: [
      { name: '广州', value: '880', percentage: 71, color: '#165DFF' },
      { name: '佛山', value: '770', percentage: 62, color: '#00B42A' },
      { name: '肇庆', value: '280', percentage: 23, color: '#FF7D00' }
    ]
  }
  showDetailDialog.value = true
}

const showRiskPondDetail = () => {
  detailTitle.value = '风险塘口详情'
  detailTab.value = 'basic'
  currentDetail.value = {
    name: '全省风险塘口统计',
    typeText: '风险监测',
    area: '-',
    density: '-',
    lastUpdate: formatDate(new Date()),
    deviceStatus: [
      { name: '风险塘口总数', value: '23', unit: '个' },
      { name: '高风险', value: '8', unit: '个' },
      { name: '中风险', value: '15', unit: '个' },
      { name: '已处理', value: '12', unit: '个' }
    ],
    monitorData: [
      { name: '风险塘口总数', value: '23', unit: '个', trend: '↑', trendClass: 'negative', status: 'danger' },
      { name: '高风险', value: '8', unit: '个', trend: '↑', trendClass: 'negative', status: 'danger' },
      { name: '中风险', value: '15', unit: '个', trend: '→', trendClass: 'neutral', status: 'warning' },
      { name: '已处理', value: '12', unit: '个', trend: '↑', trendClass: 'positive', status: 'normal' },
      { name: '处理中', value: '6', unit: '个', trend: '→', trendClass: 'neutral', status: 'warning' },
      { name: '待处理', value: '5', unit: '个', trend: '↓', trendClass: 'positive', status: 'danger' }
    ],
    riskDistribution: [
      { name: '高风险', value: 8, percentage: 34.8, color: '#F53F3F' },
      { name: '中风险', value: 15, percentage: 65.2, color: '#FF7D00' }
    ],
    riskTypes: [
      { name: '水质异常', count: 10, percentage: 43.5, color: '#165DFF' },
      { name: '密度超标', count: 6, percentage: 26.1, color: '#00B42A' },
      { name: '设备故障', count: 4, percentage: 17.4, color: '#FF7D00' },
      { name: '其他', count: 3, percentage: 13.0, color: '#86909C' }
    ],
    riskSites: [
      { name: '恒兴南沙基地', riskLevel: '高风险', riskType: '水质异常', area: '500', status: '处理中', updateTime: '2024-02-26 10:30' },
      { name: '太二养殖基地', riskLevel: '中风险', riskType: '密度超标', area: '450', status: '待处理', updateTime: '2024-02-26 09:15' },
      { name: '广州番禺示范点', riskLevel: '中风险', riskType: '水质异常', area: '380', status: '已处理', updateTime: '2024-02-26 08:45' },
      { name: '佛山南海示范点', riskLevel: '高风险', riskType: '设备故障', area: '320', status: '处理中', updateTime: '2024-02-26 11:20' },
      { name: '肇庆高要示范点', riskLevel: '中风险', riskType: '水质异常', area: '280', status: '待处理', updateTime: '2024-02-26 07:50' }
    ]
  }
  showDetailDialog.value = true
}

const showDeviceOnlineRateDetail = () => {
  detailTitle.value = '设备在线率详情'
  detailTab.value = 'basic'
  currentDetail.value = {
    name: '全省设备在线率统计',
    typeText: '设备监测',
    area: '-',
    density: '-',
    lastUpdate: formatDate(new Date()),
    deviceStatus: [
      { name: '设备总数', value: '156', unit: '台' },
      { name: '在线设备', value: '151', unit: '台' },
      { name: '离线设备', value: '5', unit: '台' },
      { name: '在线率', value: '96.85', unit: '%' }
    ],
    monitorData: [
      { name: '无人机在线率', value: '95.5', unit: '%', trend: '→', trendClass: 'neutral', status: 'normal' },
      { name: '无人船在线率', value: '97.2', unit: '%', trend: '↑', trendClass: 'positive', status: 'normal' },
      { name: '岸基传感器在线率', value: '97.8', unit: '%', trend: '→', trendClass: 'neutral', status: 'normal' },
      { name: '水质监测仪在线率', value: '96.9', unit: '%', trend: '↑', trendClass: 'positive', status: 'normal' },
      { name: '视频监控在线率', value: '96.5', unit: '%', trend: '→', trendClass: 'neutral', status: 'normal' }
    ],
    deviceDistribution: [
      { name: '无人机', total: 45, online: 43, percentage: 95.5, color: '#165DFF' },
      { name: '无人船', total: 36, online: 35, percentage: 97.2, color: '#00B42A' },
      { name: '岸基传感器', total: 28, online: 27, percentage: 96.4, color: '#FF7D00' },
      { name: '水质监测仪', total: 32, online: 31, percentage: 96.9, color: '#F53F3F' },
      { name: '视频监控', total: 15, online: 15, percentage: 100, color: '#722ED1' }
    ],
    offlineDevices: [
      { name: '无人机A03', type: '无人机', location: '广州番禺示范点', offlineTime: '2024-02-26 08:00', reason: '电池故障' },
      { name: '岸基传感器S05', type: '岸基传感器', location: '佛山南海示范点', offlineTime: '2024-02-26 09:30', reason: '网络异常' },
      { name: '岸基传感器S08', type: '岸基传感器', location: '肇庆高要示范点', offlineTime: '2024-02-26 10:15', reason: '维护中' },
      { name: '水质监测仪W02', type: '水质监测仪', location: '太二养殖基地', offlineTime: '2024-02-26 11:00', reason: '校准中' },
      { name: '无人机A06', type: '无人机', location: '恒兴南沙基地', offlineTime: '2024-02-26 11:45', reason: '充电中' }
    ],
    deviceTrend: [
      { time: '00:00', rate: 96.2 },
      { time: '04:00', rate: 96.5 },
      { time: '08:00', rate: 96.8 },
      { time: '12:00', rate: 96.85 },
      { time: '16:00', rate: 96.7 },
      { time: '20:00', rate: 96.9 }
    ]
  }
  showDetailDialog.value = true
}

const showTodayAlertDetail = () => {
  detailTitle.value = '今日预警详情'
  detailTab.value = 'basic'
  currentDetail.value = {
    name: '今日预警统计',
    typeText: '预警监测',
    area: '-',
    density: '-',
    lastUpdate: formatDate(new Date()),
    deviceStatus: [
      { name: '今日预警总数', value: '12', unit: '条' },
      { name: '高危预警', value: '3', unit: '条' },
      { name: '已处理', value: '7', unit: '条' },
      { name: '响应率', value: '91.7', unit: '%' }
    ],
    monitorData: [
      { name: '今日预警总数', value: '12', unit: '条', trend: '↑', trendClass: 'negative', status: 'danger' },
      { name: '高危预警', value: '3', unit: '条', trend: '↑', trendClass: 'negative', status: 'danger' },
      { name: '中危预警', value: '5', unit: '条', trend: '→', trendClass: 'neutral', status: 'warning' },
      { name: '低危预警', value: '4', unit: '条', trend: '→', trendClass: 'neutral', status: 'normal' },
      { name: '已处理', value: '7', unit: '条', trend: '↑', trendClass: 'positive', status: 'normal' },
      { name: '处理中', value: '3', unit: '条', trend: '→', trendClass: 'neutral', status: 'warning' },
      { name: '待处理', value: '2', unit: '条', trend: '↓', trendClass: 'positive', status: 'danger' },
      { name: '响应率', value: '91.7', unit: '%', trend: '↑', trendClass: 'positive', status: 'normal' }
    ],
    alertLevelDistribution: [
      { name: '高危', count: 3, percentage: 25, color: '#F53F3F' },
      { name: '中危', count: 5, percentage: 41.7, color: '#FF7D00' },
      { name: '低危', count: 4, percentage: 33.3, color: '#165DFF' }
    ],
    alertTypeDistribution: [
      { name: '水质异常', count: 5, percentage: 41.7, color: '#165DFF' },
      { name: '设备故障', count: 3, percentage: 25, color: '#F53F3F' },
      { name: '密度超标', count: 2, percentage: 16.7, color: '#FF7D00' },
      { name: '环境异常', count: 2, percentage: 16.7, color: '#00B42A' }
    ],
    alertTimeDistribution: [
      { time: '00:00-06:00', count: 2, percentage: 16.7 },
      { time: '06:00-12:00', count: 4, percentage: 33.3 },
      { time: '12:00-18:00', count: 4, percentage: 33.3 },
      { time: '18:00-24:00', count: 2, percentage: 16.7 }
    ],
    alertList: [
      { id: 1, level: 'danger', type: '水质异常', location: '恒兴南沙基地', time: '11:30', status: '处理中', handler: '张工' },
      { id: 2, level: 'danger', type: '设备故障', location: '太二养殖基地', time: '10:45', status: '已处理', handler: '李工' },
      { id: 3, level: 'danger', type: '水质异常', location: '广州番禺示范点', time: '09:20', status: '处理中', handler: '王工' },
      { id: 4, level: 'warning', type: '密度超标', location: '佛山南海示范点', time: '08:15', status: '已处理', handler: '赵工' },
      { id: 5, level: 'warning', type: '水质异常', location: '肇庆高要示范点', time: '07:50', status: '待处理', handler: '-' },
      { id: 6, level: 'warning', type: '环境异常', location: '恒兴南沙基地', time: '06:30', status: '已处理', handler: '刘工' },
      { id: 7, level: 'warning', type: '设备故障', location: '太二养殖基地', time: '05:45', status: '已处理', handler: '陈工' },
      { id: 8, level: 'warning', type: '水质异常', location: '广州番禺示范点', time: '04:20', status: '已处理', handler: '杨工' },
      { id: 9, level: 'normal', type: '密度超标', location: '佛山南海示范点', time: '03:10', status: '已处理', handler: '黄工' },
      { id: 10, level: 'normal', type: '环境异常', location: '肇庆高要示范点', time: '02:30', status: '待处理', handler: '-' },
      { id: 11, level: 'normal', type: '水质异常', location: '恒兴南沙基地', time: '01:15', status: '已处理', handler: '周工' },
      { id: 12, level: 'normal', type: '设备故障', location: '太二养殖基地', time: '00:45', status: '已处理', handler: '吴工' }
    ]
  }
  showDetailDialog.value = true
}

const showComplianceFarmDetail = () => {
  detailTitle.value = '合规养殖场详情'
  detailTab.value = 'basic'
  currentDetail.value = {
    name: '全省合规养殖场统计',
    typeText: '合规监测',
    area: '-',
    density: '-',
    lastUpdate: formatDate(new Date()),
    deviceStatus: [
      { name: '合规养殖场总数', value: '328', unit: '家' },
      { name: 'A级养殖场', value: '156', unit: '家' },
      { name: '合规率', value: '94.3', unit: '%' },
      { name: '本月新增', value: '8', unit: '家' }
    ],
    monitorData: [
      { name: '合规养殖场总数', value: '328', unit: '家', trend: '↑', trendClass: 'positive', status: 'normal' },
      { name: 'A级养殖场', value: '156', unit: '家', trend: '↑', trendClass: 'positive', status: 'normal' },
      { name: 'B级养殖场', value: '128', unit: '家', trend: '→', trendClass: 'neutral', status: 'normal' },
      { name: 'C级养殖场', value: '44', unit: '家', trend: '↓', trendClass: 'positive', status: 'warning' },
      { name: '合规率', value: '94.3', unit: '%', trend: '↑', trendClass: 'positive', status: 'normal' },
      { name: '本月新增', value: '8', unit: '家', trend: '↑', trendClass: 'positive', status: 'normal' },
      { name: '本月整改', value: '12', unit: '家', trend: '↓', trendClass: 'positive', status: 'normal' }
    ],
    gradeDistribution: [
      { name: 'A级', count: 156, percentage: 47.6, color: '#00B42A' },
      { name: 'B级', count: 128, percentage: 39.0, color: '#165DFF' },
      { name: 'C级', count: 44, percentage: 13.4, color: '#FF7D00' }
    ],
    cityDistribution: [
      { name: '广州', total: 135, compliance: 128, rate: 94.8, color: '#165DFF' },
      { name: '佛山', total: 118, compliance: 111, rate: 94.1, color: '#00B42A' },
      { name: '肇庆', total: 75, compliance: 89, rate: 93.3, color: '#FF7D00' }
    ],
    monthlyTrend: [
      { month: '8月', total: 310, compliance: 292, rate: 94.2 },
      { month: '9月', total: 315, compliance: 297, rate: 94.3 },
      { month: '10月', total: 320, compliance: 302, rate: 94.4 },
      { month: '11月', total: 325, compliance: 306, rate: 94.2 },
      { month: '12月', total: 330, compliance: 311, rate: 94.2 },
      { month: '1月', total: 328, compliance: 309, rate: 94.2 }
    ],
    complianceSites: [
      { name: '恒兴南沙基地', grade: 'A级', score: 96.5, area: '500', city: '广州', lastCheck: '2024-02-25' },
      { name: '太二养殖基地', grade: 'A级', score: 95.8, area: '450', city: '佛山', lastCheck: '2024-02-25' },
      { name: '广州番禺示范点', grade: 'A级', score: 95.2, area: '380', city: '广州', lastCheck: '2024-02-24' },
      { name: '佛山南海示范点', grade: 'B级', score: 92.5, area: '320', city: '佛山', lastCheck: '2024-02-24' },
      { name: '肇庆高要示范点', grade: 'B级', score: 91.8, area: '280', city: '肇庆', lastCheck: '2024-02-23' }
    ]
  }
  showDetailDialog.value = true
}

const showEnforcementTaskDetail = () => {
  detailTitle.value = '执法任务详情'
  detailTab.value = 'basic'
  currentDetail.value = {
    name: '全省执法任务统计',
    typeText: '执法监测',
    area: '-',
    density: '-',
    lastUpdate: formatDate(new Date()),
    deviceStatus: [
      { name: '执法任务总数', value: '5', unit: '项' },
      { name: '进行中', value: '3', unit: '项' },
      { name: '已完成', value: '2', unit: '项' },
      { name: '完成率', value: '100', unit: '%' }
    ],
    monitorData: [
      { name: '执法任务总数', value: '5', unit: '项', trend: '→', trendClass: 'neutral', status: 'normal' },
      { name: '进行中', value: '3', unit: '项', trend: '→', trendClass: 'neutral', status: 'warning' },
      { name: '已完成', value: '2', unit: '项', trend: '↑', trendClass: 'positive', status: 'normal' },
      { name: '待执行', value: '0', unit: '项', trend: '↓', trendClass: 'positive', status: 'normal' },
      { name: '本月执法次数', value: '28', unit: '次', trend: '↑', trendClass: 'positive', status: 'normal' },
      { name: '执法完成率', value: '100', unit: '%', trend: '→', trendClass: 'neutral', status: 'normal' },
      { name: '平均处理时间', value: '4.5', unit: '小时', trend: '↓', trendClass: 'positive', status: 'normal' }
    ],
    taskStatusDistribution: [
      { name: '进行中', count: 3, percentage: 60, color: '#FF7D00' },
      { name: '已完成', count: 2, percentage: 40, color: '#00B42A' }
    ],
    taskTypeDistribution: [
      { name: '水质检查', count: 12, percentage: 42.9, color: '#165DFF' },
      { name: '设备巡检', count: 8, percentage: 28.6, color: '#00B42A' },
      { name: '密度核查', count: 5, percentage: 17.9, color: '#FF7D00' },
      { name: '其他', count: 3, percentage: 10.7, color: '#86909C' }
    ],
    efficiencyMetrics: [
      { name: '平均响应时间', value: '15', unit: '分钟', trend: '↓', trendClass: 'positive' },
      { name: '平均处理时间', value: '4.5', unit: '小时', trend: '↓', trendClass: 'positive' },
      { name: '执法满意度', value: '98.5', unit: '%', trend: '↑', trendClass: 'positive' },
      { name: '整改完成率', value: '96.2', unit: '%', trend: '↑', trendClass: 'positive' }
    ],
    taskList: [
      { id: 1, name: '恒兴南沙基地水质检查', type: '水质检查', status: '进行中', progress: 75, handler: '张执法员', startTime: '2024-02-26 08:00', estimatedEnd: '2024-02-26 12:00' },
      { id: 2, name: '太二养殖基地设备巡检', type: '设备巡检', status: '进行中', progress: 60, handler: '李执法员', startTime: '2024-02-26 09:00', estimatedEnd: '2024-02-26 13:00' },
      { id: 3, name: '广州番禺示范点密度核查', type: '密度核查', status: '进行中', progress: 45, handler: '王执法员', startTime: '2024-02-26 10:00', estimatedEnd: '2024-02-26 14:00' },
      { id: 4, name: '佛山南海示范点水质检查', type: '水质检查', status: '已完成', progress: 100, handler: '赵执法员', startTime: '2024-02-26 06:00', endTime: '2024-02-26 10:30', duration: '4.5小时' },
      { id: 5, name: '肇庆高要示范点设备巡检', type: '设备巡检', status: '已完成', progress: 100, handler: '刘执法员', startTime: '2024-02-26 07:00', endTime: '2024-02-26 11:00', duration: '4小时' }
    ],
    monthlyStatistics: [
      { month: '8月', total: 24, completed: 23, rate: 95.8, avgTime: 5.2 },
      { month: '9月', total: 26, completed: 25, rate: 96.2, avgTime: 4.8 },
      { month: '10月', total: 25, completed: 24, rate: 96.0, avgTime: 4.7 },
      { month: '11月', total: 27, completed: 26, rate: 96.3, avgTime: 4.6 },
      { month: '12月', total: 28, completed: 27, rate: 96.4, avgTime: 4.5 },
      { month: '1月', total: 28, completed: 28, rate: 100, avgTime: 4.5 }
    ]
  }
  showDetailDialog.value = true
}

const formatDate = (date) => {
  return date.toLocaleString('zh-CN', {
    year: 'numeric',
    month: '2-digit',
    day: '2-digit',
    hour: '2-digit',
    minute: '2-digit',
    second: '2-digit',
    hour12: false
  })
}

// 图层切换
const handleLayerChange = (layer) => {
  ElMessage.info(`切换到${layer}图层`)
}

// 区域切换
const handleRegionChange = (region) => {
  ElMessage.info(`切换到${region}区域`)
}

// 导航到区域
const navigateToRegion = (index) => {
  breadcrumb.value = breadcrumb.value.slice(0, index + 1)
}

// 计算监测数据百分比
const getDataPercentage = (data) => {
  if (!data || data.value === undefined || data.value === null) return 0
  const value = parseFloat(data.value)
  if (isNaN(value)) return 0
  
  const maxValues = {
    'PM2.5': 150,
    'PM10': 250,
    '温度': 40,
    '湿度': 100,
    '溶解氧': 12,
    'pH值': 14,
    '氨氮': 1,
    '水温': 35,
    '浊度': 50,
    '植被覆盖': 100,
    '土壤湿度': 100,
    '生物多样性': 100,
    '噪音水平': 100,
    '风速': 20
  }
  
  const max = maxValues[data.name] || 100
  return Math.min(Math.max((value / max) * 100, 0), 100)
}

// 导出详情
const exportDetail = () => {
  ElMessage.success('正在导出报告...')
}

// 查看证据
const viewEvidence = (evidence) => {
  ElMessage.info(`查看证据: ${evidence.name}`)
}

// 数据实时更新
const updateDeviceData = () => {
  // 更新无人机数据
  drones.forEach(drone => {
    if (drone.online && drone.airQuality) {
      drone.airQuality.pm25 = Math.max(10, Math.min(100, drone.airQuality.pm25 + (Math.random() - 0.5) * 5))
      drone.airQuality.pm10 = Math.max(20, Math.min(150, drone.airQuality.pm10 + (Math.random() - 0.5) * 8))
      drone.airQuality.temperature = Math.max(20, Math.min(35, drone.airQuality.temperature + (Math.random() - 0.5) * 0.5))
      drone.airQuality.humidity = Math.max(50, Math.min(95, drone.airQuality.humidity + (Math.random() - 0.5) * 2))
      drone.altitude = Math.max(50, Math.min(200, drone.altitude + (Math.random() - 0.5) * 10))
      drone.speed = Math.max(5, Math.min(25, drone.speed + (Math.random() - 0.5) * 2))
      drone.battery = Math.max(0, drone.battery - Math.random() * 0.5)
      drone.lastUpdate = new Date()
    }
  })
  
  // 更新无人船数据
  ships.forEach(ship => {
    if (ship.online && ship.waterQuality) {
      ship.waterQuality.dissolvedOxygen = Math.max(4, Math.min(10, ship.waterQuality.dissolvedOxygen + (Math.random() - 0.5) * 0.3))
      ship.waterQuality.ph = Math.max(6.5, Math.min(8.5, ship.waterQuality.ph + (Math.random() - 0.5) * 0.1))
      ship.waterQuality.ammoniaNitrogen = Math.max(0.1, Math.min(0.8, ship.waterQuality.ammoniaNitrogen + (Math.random() - 0.5) * 0.05))
      ship.waterQuality.waterTemp = Math.max(20, Math.min(30, ship.waterQuality.waterTemp + (Math.random() - 0.5) * 0.3))
      ship.waterQuality.turbidity = Math.max(5, Math.min(30, ship.waterQuality.turbidity + (Math.random() - 0.5) * 2))
      ship.depth = Math.max(1, Math.min(6, ship.depth + (Math.random() - 0.5) * 0.2))
      ship.battery = Math.max(0, ship.battery - Math.random() * 0.3)
      ship.lastUpdate = new Date()
    }
  })
  
  // 更新岸基传感器数据
  sensors.forEach(sensor => {
    if (sensor.online && sensor.ecology) {
      sensor.ecology.vegetationCover = Math.max(60, Math.min(100, sensor.ecology.vegetationCover + (Math.random() - 0.5) * 1))
      sensor.ecology.soilMoisture = Math.max(30, Math.min(70, sensor.ecology.soilMoisture + (Math.random() - 0.5) * 2))
      sensor.ecology.biodiversity = Math.max(50, Math.min(100, sensor.ecology.biodiversity + (Math.random() - 0.5) * 1))
      if (sensor.environment) {
        sensor.environment.noise = Math.max(30, Math.min(70, sensor.environment.noise + (Math.random() - 0.5) * 3))
        sensor.environment.windSpeed = Math.max(0.5, Math.min(8, sensor.environment.windSpeed + (Math.random() - 0.5) * 0.5))
      }
      sensor.lastUpdate = new Date()
    }
  })
}

// 定时器
let timeTimer = null
let dataTimer = null
let deviceDataTimer = null

onMounted(() => {
  updateTime()
  timeTimer = setInterval(updateTime, 1000)
  
  // 水质数据更新 - 5分钟
  dataTimer = setInterval(() => {
    waterQualityMetrics.forEach(m => {
      m.value = +(m.value + (Math.random() - 0.5) * 0.1).toFixed(2)
      if (m.value < m.min) m.value = m.min
      if (m.value > m.max) m.value = m.max
      m.percentage = Math.floor(((m.value - m.min) / (m.max - m.min)) * 100)
    })
  }, 300000)
  
  // 设备数据更新 - 10秒
  deviceDataTimer = setInterval(updateDeviceData, 10000)
})

onUnmounted(() => {
  if (timeTimer) clearInterval(timeTimer)
  if (dataTimer) clearInterval(dataTimer)
  if (deviceDataTimer) clearInterval(deviceDataTimer)
})
</script>

<style lang="scss" scoped>
@import "@/styles/variables.scss";

.dashboard-container {
  min-height: 80vh;
  background: linear-gradient(135deg, #0a1628 0%, #0d2137 50%, #0a1628 100%);
  padding: 20px;
  color: #e0f7ff;
  overflow: auto;
}

/* 顶部通栏样式 */
.top-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  height: 100px;
  width: 100%;
  background: rgba(15, 23, 42, 0.8);
  backdrop-filter: blur(20px);
  border-bottom: 1px solid rgba(22, 93, 255, 0.3);
  padding: 0 30px;
  box-shadow: 0 4px 32px rgba(22, 93, 255, 0.15);
  z-index: 100;
  margin-bottom: 0;
  border-radius: 0;
  position: relative;
  overflow: hidden;
  
  &::before {
    content: '';
    position: absolute;
    top: 0;
    left: 0;
    right: 0;
    height: 1px;
    background: linear-gradient(90deg, transparent, rgba(22, 93, 255, 0.5), transparent);
  }
}

.brand-info {
  display: flex;
  align-items: center;
  gap: 16px;
  
  .brand-icon {
    font-size: 20px;
    letter-spacing: 4px;
  }
  
  .brand-title {
    font-size: 16px;
    font-weight: bold;
    color: #165DFF;
    font-family: 'Microsoft YaHei', sans-serif;
  }
}

.time-view-info {
  display: flex;
  align-items: center;
  gap: 20px;
  color: #94A3B8;
  font-size: 12px;
  
  .current-time {
    font-family: 'Courier New', monospace;
  }
  
  .view-selector {
    display: flex;
    align-items: center;
    gap: 4px;
    cursor: pointer;
    padding: 4px 8px;
    border-radius: 4px;
    transition: all 0.3s ease;
    position: relative;
    z-index: 1000;
    
    &:hover {
      background: rgba(22, 93, 255, 0.1);
      color: #165DFF;
    }
    
    .view-arrow {
      font-size: 10px;
      transition: transform 0.3s ease;
    }
    
    .view-dropdown {
      position: absolute;
      top: 100%;
      right: 0;
      margin-top: 4px;
      background: rgba(15, 23, 42, 0.95);
      backdrop-filter: blur(10px);
      border: 1px solid rgba(22, 93, 255, 0.2);
      border-radius: 8px;
      padding: 8px 0;
      min-width: 120px;
      box-shadow: 0 8px 32px rgba(22, 93, 255, 0.2);
      z-index: 1001;
      
      .view-option {
        padding: 8px 16px;
        cursor: pointer;
        transition: all 0.3s ease;
        font-size: 12px;
        color: #94A3B8;
        
        &:hover {
          background: rgba(22, 93, 255, 0.1);
          color: #165DFF;
        }
        
        &.active {
          background: rgba(22, 93, 255, 0.2);
          color: #165DFF;
          font-weight: bold;
        }
      }
    }
  }
}

.kpi-mini-cards {
  display: flex;
  gap: 16px;
  
  .kpi-card {
    width: 120px;
    height: 60px;
    background: rgba(255, 255, 255, 0.05);
    backdrop-filter: blur(10px);
    border-radius: 8px;
    border: 1px solid rgba(22, 93, 255, 0.1);
    display: flex;
    flex-direction: column;
    align-items: center;
    justify-content: center;
    transition: all 0.3s ease;
    
    &:hover {
      transform: translateY(-2px);
      box-shadow: 0 4px 16px rgba(22, 93, 255, 0.2);
      border-color: rgba(22, 93, 255, 0.3);
    }
    
    .kpi-value {
      font-size: 18px;
      font-weight: bold;
      color: #FFFFFF;
      margin-bottom: 4px;
    }
    
    .kpi-label {
      font-size: 10px;
      color: #94A3B8;
      text-align: center;
    }
  }
}

/* 主内容区域 */
.main-content {
  display: grid;
  grid-template-columns: 60% 40%;
  gap: 20px;
  height: calc(100vh - 100px);
  padding: 20px;
  overflow: hidden;
}

.left-column {
  display: flex;
  flex-direction: column;
  gap: 20px;
  height: 100%;
  overflow: hidden;
  
  .tech-card {
    border-radius: 12px;
    border: 1px solid rgba(22, 93, 255, 0.2);
    background: rgba(15, 23, 42, 0.8);
    backdrop-filter: blur(10px);
    overflow: hidden;
    
    &.equipment-distribution {
      height: 300px;
    }
    
    &.map-card {
      height: 400px;
    }
    
    &.farming-timeline {
      height: 280px;
    }
    
    .card-header {
      padding: 12px 16px;
      border-bottom: 1px solid rgba(22, 93, 255, 0.2);
      display: flex;
      justify-content: space-between;
      align-items: center;
      
      h3 {
        font-size: 14px;
        font-weight: bold;
        color: #165DFF;
        margin: 0;
      }
    }
    
    .card-body {
      padding: 16px;
      height: calc(100% - 48px);
      overflow: hidden;
    }
  }
}

.right-column {
  display: flex;
  flex-direction: column;
  gap: 0;
  height: 100%;
  overflow: hidden;
  
  .tech-card {
    border-radius: 12px;
    border: 1px solid rgba(22, 93, 255, 0.2);
    background: rgba(15, 23, 42, 0.8);
    backdrop-filter: blur(10px);
    overflow: hidden;
    margin-bottom: 0;
    
    &.ai-alert-center {
      height: 250px;
    }
    
    &.water-quality-monitor {
      height: 250px;
    }
    
    &.device-status {
      height: 240px;
    }
    
    &.tailwater-monitor {
      height: 240px;
    }
    
    .card-header {
      padding: 12px 16px;
      border-bottom: 1px solid rgba(22, 93, 255, 0.2);
      display: flex;
      justify-content: space-between;
      align-items: center;
      
      h3 {
        font-size: 14px;
        font-weight: bold;
        color: #165DFF;
        margin: 0;
      }
    }
    
    .card-body {
      padding: 16px;
      height: calc(100% - 48px);
      overflow: hidden;
    }
  }
}

/* 科技卡片 */
.tech-card {
  background: rgba(0, 30, 60, 0.5);
  border-radius: 16px;
  border: 1px solid rgba(0, 150, 255, 0.2);
  overflow: hidden;
  transition: all 0.3s;
  
  &:hover {
    border-color: rgba(0, 200, 255, 0.4);
    box-shadow: 0 8px 25px rgba(0, 100, 200, 0.2);
  }
  
  .card-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
    padding: 18px 24px;
    background: linear-gradient(90deg, rgba(0, 60, 120, 0.3), rgba(0, 30, 60, 0.5));
    border-bottom: 1px solid rgba(0, 150, 255, 0.2);
    
    h3 {
      color: #e0f7ff;
      font-size: 16px;
      font-weight: 600;
      margin: 0;
      display: flex;
      align-items: center;
      gap: 8px;
    }
    
    .card-actions {
      display: flex;
      gap: 10px;
      align-items: center;
    }
  }
  
  .card-body {
    padding: 20px;
  }
}

/* 地图卡片 */
.map-card {
  .card-body {
    padding: 0;
  }
}

.map-container {
  position: relative;
  width: 100%;
  height: 450px;
  background: #0a1628;
}

.map-bg {
  width: 100%;
  height: 100%;
}

.map-svg {
  width: 100%;
  height: 100%;
}

/* 设备标记 */
.device-marker {
  cursor: pointer;
  transition: transform 0.3s;
  
  &:hover {
    transform: scale(1.2);
  }
  
  &.offline {
    opacity: 0.5;
    filter: grayscale(1);
  }
  
  .pulse-ring {
    animation: pulse 2s infinite;
  }
  
  .device-label {
    pointer-events: none;
  }
}

@keyframes pulse {
  0% {
    r: 12;
    opacity: 0.3;
  }
  100% {
    r: 20;
    opacity: 0;
  }
}

/* 预警标记 */
.alert-marker {
  cursor: pointer;
  
  .alert-actions {
    display: flex;
    flex-direction: column;
    gap: 6px;
  }
}

/* 碳足迹标记 */
.carbon-marker {
  cursor: pointer;
  transition: transform 0.3s;
  
  &:hover {
    transform: scale(1.15);
  }
  
  .carbon-pulse {
    animation: carbonPulse 3s infinite;
  }
  
  .carbon-label {
    pointer-events: none;
    font-weight: 600;
  }
  
  &.low .carbon-pulse {
    fill: #00ff88;
  }
  
  &.medium .carbon-pulse {
    fill: #ffaa00;
  }
  
  &.high .carbon-pulse {
    fill: #ff4d4f;
  }
}

@keyframes carbonPulse {
  0% {
    r: 25;
    opacity: 0.3;
  }
  50% {
    r: 30;
    opacity: 0.15;
  }
  100% {
    r: 25;
    opacity: 0.3;
  }
}

.carbon-zone {
  cursor: pointer;
  transition: opacity 0.3s;
  
  &:hover {
    opacity: 0.25;
  }
}

/* 碳足迹图例样式 */
.legend-icon {
  &.carbon-low {
    display: inline-block;
    width: 16px;
    height: 16px;
    border-radius: 50%;
    background: #00ff88;
    box-shadow: 0 0 8px rgba(0, 255, 136, 0.5);
  }
  
  &.carbon-medium {
    display: inline-block;
    width: 16px;
    height: 16px;
    border-radius: 50%;
    background: #ffaa00;
    box-shadow: 0 0 8px rgba(255, 170, 0, 0.5);
  }
  
  &.carbon-high {
    display: inline-block;
    width: 16px;
    height: 16px;
    border-radius: 50%;
    background: #ff4d4f;
    box-shadow: 0 0 8px rgba(255, 77, 79, 0.5);
  }
}

/* 碳足迹数据展示 */
.carbon-data-section {
  .carbon-overview {
    background: rgba(0, 40, 80, 0.3);
    border-radius: 12px;
    padding: 20px;
    margin-bottom: 16px;
    
    .carbon-main {
      text-align: center;
      margin-bottom: 16px;
      
      .carbon-value-row {
        display: flex;
        align-items: baseline;
        justify-content: center;
        gap: 8px;
        
        .carbon-value {
          font-size: 36px;
          font-weight: 700;
          color: #00ffff;
        }
        
        .carbon-unit {
          font-size: 14px;
          color: rgba(160, 208, 255, 0.8);
        }
      }
      
      .carbon-level {
        display: inline-block;
        padding: 4px 16px;
        border-radius: 20px;
        font-size: 14px;
        font-weight: 600;
        margin-top: 8px;
        
        &.low {
          background: rgba(0, 255, 136, 0.2);
          color: #00ff88;
          border: 1px solid rgba(0, 255, 136, 0.4);
        }
        
        &.medium {
          background: rgba(255, 170, 0, 0.2);
          color: #ffaa00;
          border: 1px solid rgba(255, 170, 0, 0.4);
        }
        
        &.high {
          background: rgba(255, 77, 79, 0.2);
          color: #ff4d4f;
          border: 1px solid rgba(255, 77, 79, 0.4);
        }
      }
    }
    
    .carbon-stats-row {
      display: flex;
      justify-content: center;
      gap: 40px;
      
      .stat-item {
        text-align: center;
        
        .stat-label {
          font-size: 12px;
          color: rgba(160, 208, 255, 0.7);
          margin-bottom: 4px;
        }
        
        .stat-value {
          font-size: 18px;
          font-weight: 600;
          color: #00ffff;
          
          &.positive {
            color: #00ff88;
          }
        }
      }
    }
  }
  
  .carbon-measures {
    background: rgba(0, 40, 80, 0.3);
    border-radius: 12px;
    padding: 16px;
    margin-bottom: 16px;
    
    .measures-title {
      font-size: 14px;
      font-weight: 600;
      color: #e0f7ff;
      margin-bottom: 12px;
    }
    
    .measures-list {
      display: flex;
      flex-direction: column;
      gap: 8px;
      
      .measure-item {
        display: flex;
        align-items: center;
        gap: 8px;
        padding: 8px 12px;
        background: rgba(0, 255, 136, 0.1);
        border-radius: 6px;
        
        .measure-icon {
          color: #00ff88;
          font-weight: bold;
        }
        
        .measure-text {
          color: #e0f7ff;
          font-size: 13px;
        }
      }
    }
  }
  
  .carbon-sites {
    background: rgba(0, 40, 80, 0.3);
    border-radius: 12px;
    padding: 16px;
    
    .sites-title {
      font-size: 14px;
      font-weight: 600;
      color: #e0f7ff;
      margin-bottom: 12px;
    }
    
    .sites-list {
      display: flex;
      flex-direction: column;
      gap: 8px;
      
      .site-item {
        display: flex;
        justify-content: space-between;
        align-items: center;
        padding: 10px 12px;
        background: rgba(0, 60, 120, 0.2);
        border-radius: 6px;
        
        .site-name {
          color: #e0f7ff;
          font-size: 13px;
        }
        
        .site-emission {
          font-weight: 600;
          font-size: 14px;
          
          &.low { color: #00ff88; }
          &.medium { color: #ffaa00; }
          &.high { color: #ff4d4f; }
        }
      }
    }
  }
}

/* 碳足迹统计卡片 */
.carbon-stats-card {
  .card-body {
    .carbon-stats-overview {
      .stats-main {
        text-align: center;
        padding: 16px;
        background: linear-gradient(135deg, rgba(0, 100, 80, 0.2), rgba(0, 60, 120, 0.2));
        border-radius: 12px;
        margin-bottom: 16px;
        
        .total-emission {
          .emission-value {
            font-size: 32px;
            font-weight: 700;
            color: #00ffff;
          }
          
          .emission-unit {
            font-size: 12px;
            color: rgba(160, 208, 255, 0.8);
            margin-left: 4px;
          }
        }
        
        .emission-label {
          font-size: 12px;
          color: rgba(160, 208, 255, 0.7);
          margin-top: 4px;
        }
      }
      
      .stats-grid {
        display: grid;
        grid-template-columns: 1fr 1fr;
        gap: 12px;
        margin-bottom: 16px;
        
        .stat-box {
          background: rgba(0, 40, 80, 0.3);
          border-radius: 8px;
          padding: 12px;
          text-align: center;
          
          &.highlight {
            background: rgba(0, 255, 136, 0.1);
            border: 1px solid rgba(0, 255, 136, 0.3);
          }
          
          .stat-value {
            font-size: 20px;
            font-weight: 700;
            color: #00ffff;
            
            &.positive {
              color: #00ff88;
            }
          }
          
          .stat-label {
            font-size: 11px;
            color: rgba(160, 208, 255, 0.7);
            margin-top: 4px;
          }
        }
      }
    }
    
    .carbon-level-distribution {
      margin-bottom: 16px;
      
      .distribution-title {
        font-size: 13px;
        color: rgba(160, 208, 255, 0.8);
        margin-bottom: 12px;
      }
      
      .distribution-bars {
        display: flex;
        flex-direction: column;
        gap: 10px;
        
        .dist-item {
          display: flex;
          align-items: center;
          gap: 10px;
          
          .dist-label {
            font-size: 12px;
            width: 50px;
            
            &.low { color: #00ff88; }
            &.medium { color: #ffaa00; }
            &.high { color: #ff4d4f; }
          }
          
          .dist-bar {
            flex: 1;
            height: 8px;
            background: rgba(0, 40, 80, 0.6);
            border-radius: 4px;
            overflow: hidden;
            
            .bar-fill {
              height: 100%;
              border-radius: 4px;
              transition: width 0.5s ease;
              
              &.low { background: linear-gradient(90deg, #00a868, #00ff88); }
              &.medium { background: linear-gradient(90deg, #cc8800, #ffaa00); }
              &.high { background: linear-gradient(90deg, #cc3333, #ff4d4f); }
            }
          }
          
          .dist-count {
            font-size: 12px;
            color: rgba(160, 208, 255, 0.8);
            width: 30px;
            text-align: right;
          }
        }
      }
    }
    
    .carbon-tips {
      display: flex;
      gap: 12px;
      padding: 12px;
      background: rgba(0, 255, 136, 0.08);
      border-radius: 8px;
      border: 1px solid rgba(0, 255, 136, 0.2);
      
      .tip-icon {
        font-size: 20px;
      }
      
      .tip-content {
        .tip-title {
          font-size: 12px;
          font-weight: 600;
          color: #00ff88;
          margin-bottom: 4px;
        }
        
        .tip-text {
          font-size: 11px;
          color: rgba(160, 208, 255, 0.8);
          line-height: 1.4;
        }
      }
    }
  }
}

.alert-summary {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 12px;
  padding: 12px;
  background: rgba(0, 40, 80, 0.3);
  border-radius: 8px;
  margin-top: 12px;
  
  .summary-item {
    text-align: center;
    
    .summary-label {
      font-size: 12px;
      color: rgba(160, 208, 255, 0.7);
      margin-bottom: 4px;
    }
    
    .summary-value {
      font-size: 20px;
      font-weight: 700;
      color: #00ffff;
      
      &.danger { color: #ff4d4f; }
      &.warning { color: #ffaa00; }
      &.success { color: #00ff88; }
    }
  }
}

/* 水质指标 */
.water-quality-metrics {
  display: flex;
  flex-direction: column;
  gap: 16px;
  
  .metric-item {
    .metric-header {
      display: flex;
      justify-content: space-between;
      margin-bottom: 8px;
      
      .metric-name {
        font-size: 14px;
        color: #e0f7ff;
      }
      
      .metric-value {
        font-size: 14px;
        font-weight: 600;
        color: #00ffff;
        
        &.warning { color: #ffaa00; }
        &.danger { color: #ff4d4f; }
      }
    }
    
    .metric-bar {
      height: 8px;
      background: rgba(0, 40, 80, 0.6);
      border-radius: 4px;
      overflow: hidden;
      
      .bar-fill {
        height: 100%;
        border-radius: 4px;
        transition: width 0.5s ease;
        background: linear-gradient(90deg, #00a8e8, #00ffff);
        
        &.warning { background: linear-gradient(90deg, #ff8800, #ffaa00); }
        &.danger { background: linear-gradient(90deg, #ff3333, #ff4d4f); }
      }
    }
    
    .metric-threshold {
      margin-top: 4px;
      
      .threshold-label {
        font-size: 11px;
        color: rgba(160, 208, 255, 0.6);
      }
    }
  }
}

/* AI分析 */
.ai-analysis-list {
  display: flex;
  flex-direction: column;
  gap: 12px;
  
  .analysis-item {
    display: flex;
    align-items: center;
    gap: 12px;
    padding: 12px;
    background: rgba(0, 40, 80, 0.3);
    border-radius: 8px;
    
    .analysis-icon {
      font-size: 24px;
    }
    
    .analysis-content {
      flex: 1;
      
      .analysis-title {
        font-size: 13px;
        color: rgba(160, 208, 255, 0.8);
        margin-bottom: 4px;
      }
      
      .analysis-result {
        font-size: 14px;
        font-weight: 600;
        
        &.success { color: #00ff88; }
        &.warning { color: #ffaa00; }
        &.danger { color: #ff4d4f; }
      }
    }
    
    .analysis-confidence {
      text-align: right;
      
      .confidence-label {
        font-size: 11px;
        color: rgba(160, 208, 255, 0.6);
      }
      
      .confidence-value {
        font-size: 16px;
        font-weight: 700;
        color: #00ffff;
      }
    }
  }
}

/* 效能指标 */
.efficiency-grid {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 12px;
  
  .efficiency-item {
    display: flex;
    align-items: center;
    gap: 12px;
    padding: 12px;
    background: rgba(0, 40, 80, 0.3);
    border-radius: 8px;
    
    .efficiency-icon {
      font-size: 24px;
    }
    
    .efficiency-content {
      .efficiency-label {
        font-size: 12px;
        color: rgba(160, 208, 255, 0.7);
        margin-bottom: 4px;
      }
      
      .efficiency-value {
        font-size: 18px;
        font-weight: 700;
        color: #00ffff;
        
        &.positive { color: #00ff88; }
        &.negative { color: #ff4d4f; }
      }
    }
  }
}

/* 详情弹窗 */
.detail-dialog {
  :deep(.el-dialog) {
    background: rgba(0, 30, 60, 0.95);
    border: 1px solid rgba(0, 150, 255, 0.3);
    
    .el-dialog__header {
      background: linear-gradient(90deg, rgba(0, 60, 120, 0.5), rgba(0, 30, 60, 0.7));
      border-bottom: 1px solid rgba(0, 150, 255, 0.2);
    }
    
    .el-dialog__title {
      color: #00ffff;
    }
  }
}

.detail-content {
  .detail-section {
    padding: 16px 0;
  }
  
  .detail-grid {
    display: grid;
    grid-template-columns: repeat(3, 1fr);
    gap: 16px;
    
    .detail-item {
      .detail-label {
        font-size: 12px;
        color: rgba(160, 208, 255, 0.7);
        margin-bottom: 4px;
      }
      
      .detail-value {
        font-size: 16px;
        color: #e0f7ff;
        font-weight: 500;
      }
    }
  }
  
  .device-status-grid {
    display: grid;
    grid-template-columns: repeat(2, 1fr);
    gap: 12px;
    margin-top: 16px;
    padding: 16px;
    background: rgba(0, 40, 80, 0.3);
    border-radius: 8px;
    
    .status-item {
      display: flex;
      justify-content: space-between;
      padding: 8px 12px;
      background: rgba(0, 60, 120, 0.2);
      border-radius: 6px;
      
      .status-label {
        font-size: 13px;
        color: rgba(160, 208, 255, 0.7);
      }
      
      .status-value {
        font-size: 13px;
        color: #e0f7ff;
        font-weight: 500;
      }
    }
  }
  
  .monitor-data-grid {
    display: grid;
    grid-template-columns: repeat(3, 1fr);
    gap: 16px;
    
    .monitor-data-item {
      padding: 16px;
      background: rgba(0, 40, 80, 0.3);
      border-radius: 10px;
      border-left: 3px solid rgba(0, 150, 255, 0.5);
      
      .data-header {
        display: flex;
        justify-content: space-between;
        align-items: center;
        margin-bottom: 8px;
        
        .data-name {
          font-size: 13px;
          color: rgba(160, 208, 255, 0.8);
        }
        
        .data-trend {
          font-size: 12px;
          
          &.positive { color: #00ff88; }
          &.negative { color: #ff4d4f; }
          &.neutral { color: #a0d0ff; }
        }
      }
      
      .data-value {
        font-size: 28px;
        font-weight: 700;
        color: #00ffff;
        margin-bottom: 4px;
        
        &.warning { color: #ffaa00; }
        &.danger { color: #ff4d4f; }
      }
      
      .data-unit {
        font-size: 12px;
        color: rgba(160, 208, 255, 0.6);
        margin-bottom: 8px;
      }
      
      .data-bar {
        height: 4px;
        background: rgba(0, 40, 80, 0.6);
        border-radius: 2px;
        overflow: hidden;
        
        .bar-fill {
          height: 100%;
          border-radius: 2px;
          transition: width 0.5s ease;
          background: linear-gradient(90deg, #00a8e8, #00ffff);
          
          &.warning { background: linear-gradient(90deg, #ff8800, #ffaa00); }
          &.danger { background: linear-gradient(90deg, #ff3333, #ff4d4f); }
        }
      }
    }
  }
  
  .no-data {
    text-align: center;
    padding: 40px;
    color: rgba(160, 208, 255, 0.5);
    font-size: 14px;
  }
  
  .water-data-grid {
    display: grid;
    grid-template-columns: repeat(4, 1fr);
    gap: 16px;
    
    .water-data-item {
      text-align: center;
      padding: 16px;
      background: rgba(0, 40, 80, 0.3);
      border-radius: 8px;
      
      .data-name {
        font-size: 12px;
        color: rgba(160, 208, 255, 0.7);
        margin-bottom: 8px;
      }
      
      .data-value {
        font-size: 24px;
        font-weight: 700;
        color: #00ffff;
        
        &.warning { color: #ffaa00; }
        &.danger { color: #ff4d4f; }
      }
      
      .data-unit {
        font-size: 12px;
        color: rgba(160, 208, 255, 0.6);
        margin-top: 4px;
      }
      
      .data-trend {
        font-size: 14px;
        margin-top: 8px;
        
        &.positive { color: #00ff88; }
        &.negative { color: #ff4d4f; }
        &.neutral { color: #a0d0ff; }
      }
    }
  }
  
  .device-list {
    display: flex;
    flex-direction: column;
    gap: 12px;
    
    .device-item {
      display: flex;
      align-items: center;
      gap: 12px;
      padding: 12px;
      background: rgba(0, 40, 80, 0.3);
      border-radius: 8px;
      
      .device-icon {
        font-size: 24px;
      }
      
      .device-info {
        flex: 1;
        
        .device-name {
          font-size: 14px;
          color: #e0f7ff;
        }
        
        .device-type {
          font-size: 12px;
          color: rgba(160, 208, 255, 0.7);
        }
      }
      
      .device-status {
        padding: 4px 12px;
        border-radius: 12px;
        font-size: 12px;
        
        &.online {
          background: rgba(0, 255, 136, 0.2);
          color: #00ff88;
        }
        
        &.offline {
          background: rgba(255, 77, 79, 0.2);
          color: #ff4d4f;
        }
      }
    }
  }
  
  .history-chart-placeholder {
    height: 200px;
    display: flex;
    align-items: center;
    justify-content: center;
    background: rgba(0, 40, 80, 0.3);
    border-radius: 8px;
    
    .placeholder-text {
      color: rgba(160, 208, 255, 0.5);
    }
  }
  
  .evidence-list {
    display: flex;
    flex-direction: column;
    gap: 12px;
    
    .evidence-item {
      display: flex;
      align-items: center;
      gap: 12px;
      padding: 12px;
      background: rgba(0, 40, 80, 0.3);
      border-radius: 8px;
      
      .evidence-icon {
        font-size: 24px;
      }
      
      .evidence-info {
        flex: 1;
        
        .evidence-name {
          font-size: 14px;
          color: #e0f7ff;
        }
        
        .evidence-time {
          font-size: 12px;
          color: rgba(160, 208, 255, 0.7);
        }
      }
    }
  }
}

/* 预警处置弹窗 */
.alert-dialog {
  :deep(.el-dialog) {
    background: rgba(0, 30, 60, 0.95);
    border: 1px solid rgba(0, 150, 255, 0.3);
  }
}

.alert-process-content {
  .alert-info {
    margin-bottom: 20px;
    padding: 16px;
    background: rgba(0, 40, 80, 0.3);
    border-radius: 8px;
    
    .alert-level {
      display: inline-block;
      padding: 4px 12px;
      border-radius: 4px;
      font-size: 12px;
      font-weight: 600;
      margin-bottom: 8px;
      
      &.danger {
        background: rgba(255, 77, 79, 0.2);
        color: #ff4d4f;
      }
      
      &.warning {
        background: rgba(255, 170, 0, 0.2);
        color: #ffaa00;
      }
      
      &.info {
        background: rgba(24, 144, 255, 0.2);
        color: #1890ff;
      }
    }
    
    .alert-title {
      font-size: 16px;
      color: #e0f7ff;
      margin-bottom: 8px;
    }
    
    .alert-desc {
      font-size: 14px;
      color: rgba(160, 208, 255, 0.8);
    }
  }
}

/* 响应式设计 */
@media (max-width: 1600px) {
  .stats-grid {
    grid-template-columns: repeat(3, 1fr);
  }
  
  .main-content {
    grid-template-columns: 62% 38%;
  }
}

@media (max-width: 1200px) {
  .top-header {
    flex-wrap: wrap;
    gap: 16px;
  }
  
  .header-right {
    width: 100%;
    justify-content: center;
  }
  
  .stats-grid {
    grid-template-columns: repeat(3, 1fr);
  }
  
  .main-content {
    grid-template-columns: 1fr;
  }
}

@media (max-width: 768px) {
  .dashboard-container {
    padding: 12px;
  }
  
  .top-header {
    padding: 14px;
  }
  
  .header-left .system-title {
    font-size: 18px;
  }
  
  .view-switch {
    :deep(.el-radio-button__inner) {
      padding: 6px 10px;
      
      .view-text {
        display: none;
      }
    }
  }
  
  .stats-grid {
    grid-template-columns: repeat(2, 1fr);
    gap: 12px;
  }
  
  .map-container {
    height: 300px;
  }
  
  .detail-grid {
    grid-template-columns: 1fr;
  }
  
  .water-data-grid {
    grid-template-columns: repeat(2, 1fr);
  }
  
  .tech-card {
    .card-header {
      padding: 14px 18px;
    }
    
    .card-body {
      padding: 14px;
    }
  }
}

/* 示范点信息浮窗 */
.demo-site-info {
  position: absolute;
  top: 50%;
  right: 20px;
  width: 280px;
  background: rgba(0, 30, 60, 0.95);
  border: 1px solid rgba(0, 150, 255, 0.4);
  border-radius: 12px;
  padding: 16px;
  z-index: 100;
  box-shadow: 0 8px 32px rgba(0, 0, 0, 0.4);
  animation: slideIn 0.3s ease;
  
  .site-info-header {
    display: flex;
    align-items: center;
    justify-content: space-between;
    margin-bottom: 12px;
    padding-bottom: 12px;
    border-bottom: 1px solid rgba(0, 150, 255, 0.2);
    
    .site-info-title {
      font-size: 15px;
      font-weight: 600;
      color: #00ffff;
    }
  }
  
  .site-info-body {
    .info-row {
      display: flex;
      margin-bottom: 10px;
      
      .info-label {
        font-size: 13px;
        color: rgba(160, 208, 255, 0.7);
        min-width: 70px;
      }
      
      .info-value {
        font-size: 13px;
        color: #e0f7ff;
        flex: 1;
      }
      
      .sub-areas {
        display: flex;
        flex-wrap: wrap;
        gap: 6px;
        
        .sub-area-tag {
          padding: 4px 8px;
          background: rgba(0, 100, 200, 0.3);
          border-radius: 4px;
          font-size: 12px;
          color: #a0d0ff;
        }
      }
    }
  }
  
  .site-info-footer {
    display: flex;
    gap: 8px;
    margin-top: 12px;
    padding-top: 12px;
    border-top: 1px solid rgba(0, 150, 255, 0.2);
  }
}

@keyframes slideIn {
  from {
    opacity: 0;
    transform: translateX(20px);
  }
  to {
    opacity: 1;
    transform: translateX(0);
  }
}

/* 地图工具栏 */
.map-toolbar {
  position: absolute;
  top: 10px;
  left: 10px;
  z-index: 15;
  
  .el-button-group {
    display: flex;
    gap: 0;
  }
  
  .toolbar-button {
    background: rgba(0, 30, 60, 0.9);
    border: 1px solid rgba(0, 150, 255, 0.3);
    color: #a0d0ff;
    border-radius: 6px;
    margin-right: 4px;
    padding: 6px 10px;
    transition: all 0.3s ease;
    
    &:hover {
      background: rgba(22, 93, 255, 0.6);
      border-color: #165DFF;
      color: #fff;
      box-shadow: 0 0 12px rgba(22, 93, 255, 0.5);
    }
    
    &:last-child {
      margin-right: 0;
    }
    
    .button-icon {
      font-size: 12px;
      margin-right: 4px;
    }
    
    .button-text {
      font-size: 11px;
      font-weight: 500;
    }
  }
}

/* 地图图例优化 */
.map-legend {
  position: absolute;
  bottom: 10px;
  right: 10px;
  background: rgba(0, 30, 60, 0.95);
  border-radius: 10px;
  padding: 14px;
  border: 1px solid rgba(0, 150, 255, 0.3);
  z-index: 10;
  max-width: 220px;
  transition: all 0.3s ease;
  box-shadow: 0 4px 16px rgba(0, 0, 255, 0.2);
  
  &.collapsed {
    max-height: 50px;
    overflow: hidden;
    padding-bottom: 8px;
  }
  
  .legend-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
    margin-bottom: 12px;
  }
  
  .legend-title {
    font-size: 13px;
    color: #00ffff;
    font-weight: 600;
  }
  
  .legend-toggle {
    font-size: 11px;
    color: rgba(160, 208, 255, 0.8);
    cursor: pointer;
    transition: all 0.3s ease;
    
    &:hover {
      color: #00ffff;
      text-shadow: 0 0 8px rgba(0, 255, 255, 0.5);
    }
  }
  
  .legend-content {
    max-height: 300px;
    overflow-y: auto;
    
    &::-webkit-scrollbar {
      width: 4px;
    }
    
    &::-webkit-scrollbar-track {
      background: rgba(0, 40, 80, 0.3);
      border-radius: 2px;
    }
    
    &::-webkit-scrollbar-thumb {
      background: rgba(0, 150, 255, 0.5);
      border-radius: 2px;
    }
    
    &::-webkit-scrollbar-thumb:hover {
      background: rgba(0, 200, 255, 0.7);
    }
  }
  
  .legend-section {
    margin-bottom: 12px;
    padding-bottom: 8px;
    border-bottom: 1px solid rgba(0, 100, 200, 0.2);
    
    &:last-child {
      margin-bottom: 0;
      border-bottom: none;
      padding-bottom: 0;
    }
    
    .legend-subtitle {
      font-size: 11px;
      color: rgba(160, 208, 255, 0.6);
      margin-bottom: 6px;
      font-weight: 500;
    }
  }
  
  .legend-items {
    display: flex;
    flex-direction: column;
    gap: 6px;
  }
  
  .legend-item {
    display: flex;
    align-items: center;
    gap: 8px;
    padding: 4px 6px;
    border-radius: 4px;
    transition: all 0.2s ease;
    
    &:hover {
      background: rgba(22, 93, 255, 0.2);
    }
    
    .legend-icon {
      font-size: 12px;
      width: 16px;
      text-align: center;
      flex-shrink: 0;
      
      &.star {
        color: #ffcc00;
      }
      
      &.demo {
        width: 12px;
        height: 12px;
        background: rgba(0, 150, 255, 0.5);
        border: 1px solid rgba(0, 200, 255, 0.8);
        border-radius: 2px;
      }
      
      &.fish {
        width: 12px;
        height: 12px;
        background: rgba(0, 200, 100, 0.5);
        border: 1px solid rgba(0, 255, 136, 0.8);
        border-radius: 2px;
      }
      
      &.shrimp {
        width: 12px;
        height: 12px;
        background: rgba(255, 170, 0, 0.5);
        border: 1px solid rgba(255, 200, 0, 0.8);
        border-radius: 2px;
      }
      
      &.danger {
        width: 12px;
        height: 12px;
        background: #ff4d4f;
        border-radius: 50%;
        box-shadow: 0 0 6px rgba(255, 77, 79, 0.6);
      }
      
      &.warning {
        width: 12px;
        height: 12px;
        background: #ffaa00;
        border-radius: 50%;
        box-shadow: 0 0 6px rgba(255, 170, 0, 0.6);
      }
      
      &.safe {
        width: 12px;
        height: 12px;
        background: #00ff88;
        border-radius: 50%;
        box-shadow: 0 0 6px rgba(0, 255, 136, 0.6);
      }
      
      &.drone {
        font-size: 14px;
      }
      
      &.ship {
        font-size: 14px;
      }
      
      &.sensor {
        font-size: 14px;
      }
      
      &.carbon-low {
        width: 12px;
        height: 12px;
        background: linear-gradient(135deg, #00ff88, #00b42a);
        border-radius: 2px;
      }
      
      &.carbon-medium {
        width: 12px;
        height: 12px;
        background: linear-gradient(135deg, #ffaa00, #ff7d00);
        border-radius: 2px;
      }
      
      &.carbon-high {
        width: 12px;
        height: 12px;
        background: linear-gradient(135deg, #ff4d4f, #f53f3f);
        border-radius: 2px;
      }
    }
    
    .legend-text {
      font-size: 11px;
      color: rgba(255, 255, 255, 0.8);
      flex: 1;
    }
    
    .legend-count {
      font-size: 10px;
      color: #00ffff;
      background: rgba(22, 93, 255, 0.2);
      padding: 2px 6px;
      border-radius: 10px;
      font-weight: 600;
    }
  }
}

/* 示范点区域样式 */
.demo-sites {
  .demo-site {
    cursor: pointer;
    
    .site-area {
      transition: all 0.3s ease;
      
      &:hover {
        filter: brightness(1.3);
      }
    }
    
    .highlight-site {
      animation: siteHighlight 2s infinite;
    }
    
    .sub-area {
      transition: all 0.3s ease;
      
      &:hover {
        filter: brightness(1.2);
      }
    }
    
    .site-label, .sub-label {
      pointer-events: none;
      text-shadow: 0 0 4px rgba(0, 0, 0, 0.8);
    }
  }
}

@keyframes siteHighlight {
  0%, 100% {
    stroke-opacity: 1;
  }
  50% {
    stroke-opacity: 0.6;
  }
}

/* 预警列表优化 */
.alert-list-container {
  max-height: 320px;
  overflow-y: auto;
  
  &::-webkit-scrollbar {
    width: 4px;
  }
  
  &::-webkit-scrollbar-track {
    background: rgba(0, 30, 60, 0.5);
    border-radius: 2px;
  }
  
  &::-webkit-scrollbar-thumb {
    background: rgba(0, 150, 255, 0.3);
    border-radius: 2px;
    
    &:hover {
      background: rgba(0, 150, 255, 0.5);
    }
  }
}

.alert-item {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 14px;
  background: rgba(0, 40, 80, 0.4);
  border-radius: 10px;
  margin-bottom: 10px;
  cursor: pointer;
  transition: all 0.3s ease;
  border-left: 4px solid transparent;
  
  &:hover {
    background: rgba(0, 60, 120, 0.5);
    transform: translateX(4px);
    box-shadow: 0 4px 12px rgba(0, 0, 0, 0.2);
  }
  
  &.alert-danger {
    border-left-color: #ff4d4f;
    background: rgba(255, 77, 79, 0.1);
    
    .alert-icon .icon-text {
      color: #ff4d4f;
    }
  }
  
  &.alert-warning {
    border-left-color: #ffaa00;
    background: rgba(255, 170, 0, 0.1);
    
    .alert-icon .icon-text {
      color: #ffaa00;
    }
  }
  
  &.alert-info {
    border-left-color: #1890ff;
    background: rgba(24, 144, 255, 0.1);
    
    .alert-icon .icon-text {
      color: #1890ff;
    }
  }
  
  .alert-icon {
    .icon-text {
      font-size: 20px;
    }
  }
  
  .alert-content {
    flex: 1;
    min-width: 0;
    
    .alert-title {
      font-size: 14px;
      color: #e0f7ff;
      margin-bottom: 6px;
      white-space: nowrap;
      overflow: hidden;
      text-overflow: ellipsis;
      font-weight: 500;
    }
    
    .alert-meta {
      display: flex;
      gap: 12px;
      font-size: 12px;
      color: rgba(160, 208, 255, 0.7);
      margin-bottom: 6px;
    }
    
    .alert-type-tag {
      :deep(.el-tag) {
        background: rgba(0, 60, 120, 0.5);
        border-color: rgba(0, 150, 255, 0.3);
        color: #a0d0ff;
      }
    }
  }
  
  .alert-actions {
    display: flex;
    flex-direction: column;
    gap: 6px;
    
    :deep(.el-button) {
      padding: 6px 12px;
      font-size: 12px;
    }
  }
}

.alert-summary {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 16px;
  padding: 16px;
  background: rgba(0, 40, 80, 0.4);
  border-radius: 10px;
  margin-top: 16px;
  
  .summary-item {
    text-align: center;
    
    .summary-label {
      font-size: 12px;
      color: rgba(160, 208, 255, 0.7);
      margin-bottom: 6px;
    }
    
    .summary-value {
      font-size: 22px;
      font-weight: 700;
      color: #00ffff;
      
      &.danger { color: #ff4d4f; }
      &.warning { color: #ffaa00; }
      &.success { color: #00ff88; }
    }
  }
}

/* 可视化分析样式 */
.visualization-container {
  display: flex;
  flex-direction: column;
  gap: 24px;
}

.viz-section {
  .section-title {
    font-size: 18px;
    font-weight: 700;
    color: #00ffff;
    margin-bottom: 16px;
    padding-bottom: 8px;
    border-bottom: 2px solid rgba(22, 93, 255, 0.3);
  }
}

/* 示范点分布 */
.demo-sites-grid {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(280px, 1fr));
  gap: 16px;
  margin-bottom: 24px;
}

.demo-site-card {
  background: rgba(0, 40, 80, 0.6);
  border-radius: 12px;
  padding: 16px;
  border: 1px solid rgba(0, 150, 255, 0.2);
  transition: all 0.3s ease;
  
  &:hover {
    transform: translateY(-4px);
    box-shadow: 0 8px 20px rgba(22, 93, 255, 0.3);
  }
  
  &.warning {
    border-color: rgba(255, 125, 0, 0.5);
  }
}

.site-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 12px;
  padding-bottom: 8px;
  border-bottom: 1px solid rgba(255, 255, 255, 0.1);
}

.site-name {
  font-size: 16px;
  font-weight: 600;
  color: #fff;
}

.site-city {
  font-size: 12px;
  color: rgba(160, 208, 255, 0.7);
  background: rgba(22, 93, 255, 0.2);
  padding: 4px 8px;
  border-radius: 4px;
}

.site-body {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 12px;
}

.site-metric {
  display: flex;
  flex-direction: column;
  gap: 4px;
}

.metric-label {
  font-size: 12px;
  color: rgba(160, 208, 255, 0.6);
}

.metric-value {
  font-size: 18px;
  font-weight: 600;
  color: #00ffff;
}

/* 分布图表 */
.area-distribution-chart,
.risk-charts,
.device-charts,
.alert-charts,
.compliance-charts,
.enforcement-charts {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(300px, 1fr));
  gap: 20px;
  margin-bottom: 24px;
}

.chart-title {
  font-size: 14px;
  font-weight: 600;
  color: rgba(160, 208, 255, 0.8);
  margin-bottom: 12px;
}

.distribution-bars {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.dist-bar-item {
  display: flex;
  align-items: center;
  gap: 12px;
}

.dist-bar-label {
  min-width: 80px;
  font-size: 13px;
  color: rgba(160, 208, 255, 0.7);
}

.dist-bar-container {
  flex: 1;
  height: 24px;
  background: rgba(0, 40, 80, 0.4);
  border-radius: 4px;
  overflow: hidden;
  position: relative;
}

.dist-bar-fill {
  height: 100%;
  border-radius: 4px;
  transition: width 0.5s ease;
  position: relative;
  
  &::after {
    content: '';
    position: absolute;
    top: 0;
    left: 0;
    right: 0;
    bottom: 0;
    background: linear-gradient(180deg, rgba(255, 255, 255, 0.1), rgba(255, 255, 255, 0));
  }
}

.dist-bar-value {
  position: absolute;
  right: 8px;
  top: 50%;
  transform: translateY(-50%);
  font-size: 12px;
  font-weight: 600;
  color: #fff;
  text-shadow: 0 1px 3px rgba(0, 0, 0, 0.5);
}

/* 风险分析 */
.risk-level-chart {
  .pie-chart-placeholder {
    display: flex;
    justify-content: center;
    align-items: center;
    height: 200px;
    background: rgba(0, 40, 80, 0.4);
    border-radius: 8px;
  }
}

.pie-legend {
  display: flex;
  flex-direction: column;
  gap: 16px;
  width: 100%;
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
  margin-right: 4px;
}

.legend-text {
  font-size: 13px;
  color: rgba(160, 208, 255, 0.8);
}

.risk-sites-list,
.alert-list-table,
.compliance-sites-list,
.task-list-table {
  margin-top: 24px;
}

.list-title {
  font-size: 16px;
  font-weight: 600;
  color: #00ffff;
  margin-bottom: 12px;
}

.risk-site-item,
.alert-table-item,
.compliance-site-item,
.task-table-item {
  background: rgba(0, 40, 80, 0.4);
  border-radius: 8px;
  padding: 12px;
  margin-bottom: 12px;
  border-left: 3px solid rgba(22, 93, 255, 0.3);
  transition: all 0.3s ease;
  
  &:hover {
    background: rgba(0, 40, 80, 0.6);
    transform: translateX(4px);
  }
  
  &.alert-danger {
    border-left-color: #F53F3F;
  }
  
  &.alert-warning {
    border-left-color: #FF7D00;
  }
  
  &.task-进行中 {
    border-left-color: #FF7D00;
  }
  
  &.task-已完成 {
    border-left-color: #00B42A;
  }
}

.risk-site-info,
.alert-table-info,
.compliance-site-info,
.task-table-info {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 8px;
}

.risk-site-name,
.alert-table-level,
.compliance-site-name,
.task-table-name {
  font-size: 14px;
  font-weight: 600;
  color: #fff;
}

.risk-site-level,
.compliance-site-grade {
  padding: 4px 8px;
  border-radius: 4px;
  font-size: 12px;
  font-weight: 600;
  
  &.高风险 {
    background: #F53F3F;
    color: #fff;
  }
  
  &.中风险 {
    background: #FF7D00;
    color: #fff;
  }
  
  &.A级 {
    background: #00B42A;
    color: #fff;
  }
  
  &.B级 {
    background: #165DFF;
    color: #fff;
  }
  
  &.C级 {
    background: #FF7D00;
    color: #fff;
  }
}

.risk-site-details,
.alert-table-details,
.compliance-site-details,
.task-table-details {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 8px;
}

.risk-detail-item,
.compliance-detail-item {
  display: flex;
  gap: 8px;
}

.detail-label {
  font-size: 12px;
  color: rgba(160, 208, 255, 0.6);
}

.detail-value {
  font-size: 13px;
  color: rgba(255, 255, 255, 0.9);
  
  &.处理中 {
    color: #FF7D00;
  }
  
  &.已处理 {
    color: #00B42A;
  }
  
  &.待处理 {
    color: #F53F3F;
  }
}

/* 设备分析 */
.device-type-grid {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(200px, 1fr));
  gap: 16px;
}

.device-type-card {
  background: rgba(0, 40, 80, 0.5);
  border-radius: 8px;
  padding: 16px;
  border: 1px solid rgba(0, 150, 255, 0.2);
  transition: all 0.3s ease;
  
  &:hover {
    transform: scale(1.02);
    box-shadow: 0 4px 12px rgba(22, 93, 255, 0.2);
  }
}

.device-type-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 12px;
}

.device-type-name {
  font-size: 14px;
  font-weight: 600;
  color: #fff;
}

.device-type-color {
  width: 12px;
  height: 12px;
  border-radius: 3px;
}

.device-type-body {
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.device-type-metric {
  display: flex;
  justify-content: space-between;
  align-items: center;
  font-size: 13px;
  
  .metric-value {
    font-size: 16px;
    font-weight: 600;
  }
  
  &.online {
    color: #00B42A;
  }
}

.offline-devices-list {
  margin-top: 24px;
}

.offline-device-item {
  background: rgba(255, 77, 79, 0.1);
  border-radius: 8px;
  padding: 12px;
  margin-bottom: 12px;
  border-left: 3px solid #F53F3F;
}

.offline-device-info {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 8px;
}

.offline-device-name {
  font-size: 14px;
  font-weight: 600;
  color: #fff;
}

.offline-device-type {
  font-size: 12px;
  color: rgba(160, 208, 255, 0.7);
}

.offline-device-details {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 8px;
}

/* 趋势图表 */
.trend-line-chart {
  height: 150px;
  background: rgba(0, 40, 80, 0.3);
  border-radius: 8px;
  padding: 20px;
  position: relative;
  display: flex;
  align-items: flex-end;
}

.trend-point {
  position: absolute;
  width: 12px;
  height: 12px;
  background: #165DFF;
  border-radius: 50%;
  box-shadow: 0 0 8px rgba(22, 93, 255, 0.5);
  transition: all 0.3s ease;
  
  &:hover {
    transform: scale(1.5);
    box-shadow: 0 0 12px rgba(22, 93, 255, 0.8);
  }
}

.point-label {
  position: absolute;
  top: -20px;
  left: 50%;
  transform: translateX(-50%);
  font-size: 10px;
  color: rgba(160, 208, 255, 0.7);
  white-space: nowrap;
}

/* 预警分析 */
.alert-table-time {
  font-size: 12px;
  color: rgba(160, 208, 255, 0.7);
}

.alert-table-status {
  font-size: 12px;
  font-weight: 600;
  padding: 2px 6px;
  border-radius: 4px;
  
  &.处理中 {
    background: rgba(255, 125, 0, 0.3);
    color: #FF7D00;
  }
  
  &.已处理 {
    background: rgba(0, 180, 42, 0.3);
    color: #00B42A;
  }
  
  &.待处理 {
    background: rgba(255, 77, 79, 0.3);
    color: #F53F3F;
  }
}

.alert-table-handler {
  font-size: 12px;
  color: rgba(160, 208, 255, 0.6);
}

/* 合规分析 */
.city-distribution-chart,
.monthly-trend-chart {
  margin-top: 20px;
}

.compliance-site-details {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 8px;
}

.compliance-detail-item {
  display: flex;
  gap: 8px;
  font-size: 12px;
}

.compliance-site-grade {
  padding: 4px 8px;
  border-radius: 4px;
  font-size: 12px;
  font-weight: 600;
  
  &.A级 {
    background: #00B42A;
    color: #fff;
  }
  
  &.B级 {
    background: #165DFF;
    color: #fff;
  }
  
  &.C级 {
    background: #FF7D00;
    color: #fff;
  }
}

/* 执法分析 */
.efficiency-metrics-chart {
  margin-top: 20px;
}

.efficiency-grid {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 16px;
}

.efficiency-item {
  background: rgba(0, 40, 80, 0.4);
  border-radius: 8px;
  padding: 16px;
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.efficiency-label {
  font-size: 12px;
  color: rgba(160, 208, 255, 0.7);
}

.efficiency-value {
  font-size: 20px;
  font-weight: 600;
  color: #00ffff;
}

.efficiency-trend {
  font-size: 14px;
  padding: 2px 6px;
  border-radius: 4px;
  
  &.positive {
    background: rgba(0, 180, 42, 0.3);
    color: #00B42A;
  }
}

.task-table-details {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 8px;
}

.task-table-progress {
  display: flex;
  align-items: center;
  gap: 8px;
}

.progress-bar {
  flex: 1;
  height: 8px;
  background: rgba(0, 40, 80, 0.4);
  border-radius: 4px;
  overflow: hidden;
}

.progress-fill {
  height: 100%;
  background: linear-gradient(90deg, #165DFF, #00ffff);
  border-radius: 4px;
  transition: width 0.5s ease;
}

.progress-text {
  font-size: 12px;
  color: rgba(160, 208, 255, 0.7);
}

.task-table-handler {
  font-size: 12px;
  color: rgba(160, 208, 255, 0.6);
}

.task-table-time {
  font-size: 12px;
  color: rgba(160, 208, 255, 0.7);
}

/* 月度统计表 */
.stats-table {
  width: 100%;
  border-collapse: collapse;
  background: rgba(0, 40, 80, 0.3);
  border-radius: 8px;
  overflow: hidden;
}

.stats-table-header {
  display: grid;
  grid-template-columns: 80px repeat(4, 1fr);
  background: rgba(22, 93, 255, 0.2);
  padding: 12px 8px;
  font-weight: 600;
}

.stats-header-cell {
  font-size: 13px;
  color: #00ffff;
  text-align: center;
}

.stats-table-row {
  display: grid;
  grid-template-columns: 80px repeat(4, 1fr);
  padding: 12px 8px;
  border-top: 1px solid rgba(255, 255, 255, 0.05);
  transition: all 0.3s ease;
  
  &:hover {
    background: rgba(22, 93, 255, 0.1);
  }
}

.stats-table-cell {
  font-size: 13px;
  color: rgba(255, 255, 255, 0.9);
  text-align: center;
}

/* 城市名称标注 */
.city-labels {
  .city-name {
    font-size: 10px;
    pointer-events: none;
  }
}
</style>
