<template>
  <div class="violation-detection-page">
    <!-- 顶部通栏 - 重构版 -->
    <div class="top-bar">
      <!-- 左侧：品牌区 -->
      <div class="brand-section">
        <div class="brand-icons">
          <div class="brand-icon satellite" title="卫星遥感">
            <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
              <circle cx="12" cy="12" r="3"/>
              <path d="M12 1v2M12 21v2M4.22 4.22l1.42 1.42M18.36 18.36l1.42 1.42M1 12h2M21 12h2M4.22 19.78l1.42-1.42M18.36 5.64l1.42-1.42"/>
            </svg>
          </div>
          <div class="brand-icon drone" title="无人机巡查">
            <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
              <path d="M12 8V4H8M12 4h4M12 8v8M8 12H4M16 12h4M8 16l-2 2M16 16l2 2M8 8L6 6M16 8l2-2"/>
            </svg>
          </div>
          <div class="brand-icon boat" title="无人船巡航">
            <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
              <path d="M2 16s2-2 4-2 4 2 6 2 4-2 6-2 4 2 4 2"/>
              <path d="M4 12l2-4h12l2 4"/>
              <path d="M12 8V6"/>
            </svg>
          </div>
        </div>
        <div class="brand-text">
          <div class="brand-title">空-水-岸协同 水产养殖管理系统</div>
        </div>
      </div>
      
      <!-- 中间：核心标题区 -->
      <div class="core-title-section">
        <div class="core-title">违规养殖智能识别系统</div>
        <div class="core-subtitle">卫星遥感 · AI深度学习 · 全域监管闭环处置</div>
      </div>
      
      <!-- 右侧：信息条 -->
      <div class="info-bar">
        <div class="status-group">
          <div class="status-item">
            <span class="status-dot online"></span>
            <span class="status-label">系统在线</span>
          </div>
          <div class="time-display">
            <span class="time-value">{{ currentTime }}</span>
          </div>
        </div>
        <div class="data-sources">
          <div class="source-tag">
            <span class="source-icon satellite-icon"></span>
            <span class="source-num">12</span>
          </div>
          <div class="source-tag">
            <span class="source-icon drone-icon"></span>
            <span class="source-num">8</span>
          </div>
          <div class="source-tag">
            <span class="source-icon camera-icon"></span>
            <span class="source-num">24</span>
          </div>
        </div>
        <div class="action-btns">
          <button class="action-btn refresh-btn" @click="refreshData" :disabled="loading">
            <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" :class="{ 'spinning': loading }">
              <path d="M23 4v6h-6M1 20v-6h6"/>
              <path d="M3.51 9a9 9 0 0 1 14.85-3.36L23 10M1 14l4.64 4.36A9 9 0 0 0 20.49 15"/>
            </svg>
            刷新
          </button>
          <button class="action-btn export-btn" @click="exportReport">
            <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
              <path d="M21 15v4a2 2 0 0 1-2 2H5a2 2 0 0 1-2-2v-4"/>
              <polyline points="7,10 12,15 17,10"/>
              <line x1="12" y1="15" x2="12" y2="3"/>
            </svg>
            导出
          </button>
        </div>
      </div>
    </div>

    <!-- 主布局：左侧地图主区 + 右侧数据研判区 -->
    <div class="main-layout">
      <!-- 左侧地图主区 -->
      <div class="left-map-area">
        <div class="map-container" ref="mapContainer">
          <!-- 地图底图 - 卫星影像风格 -->
          <div class="map-bg">
            <svg viewBox="0 0 1000 600" class="map-svg" preserveAspectRatio="xMidYMid meet">
              <defs>
                <linearGradient id="satelliteOcean" x1="0%" y1="0%" x2="100%" y2="100%">
                  <stop offset="0%" style="stop-color:#0d1f3c;stop-opacity:1" />
                  <stop offset="50%" style="stop-color:#0a2540;stop-opacity:1" />
                  <stop offset="100%" style="stop-color:#082030;stop-opacity:1" />
                </linearGradient>
                <linearGradient id="satelliteLand" x1="0%" y1="0%" x2="100%" y2="100%">
                  <stop offset="0%" style="stop-color:#1a3d2e;stop-opacity:1" />
                  <stop offset="50%" style="stop-color:#153025;stop-opacity:1" />
                  <stop offset="100%" style="stop-color:#0f2519;stop-opacity:1" />
                </linearGradient>
                <linearGradient id="waterArea" x1="0%" y1="0%" x2="100%" y2="100%">
                  <stop offset="0%" style="stop-color:#0a3a5c;stop-opacity:0.6" />
                  <stop offset="100%" style="stop-color:#064a6e;stop-opacity:0.4" />
                </linearGradient>
                <filter id="glowEffect">
                  <feGaussianBlur stdDeviation="4" result="coloredBlur"/>
                  <feMerge>
                    <feMergeNode in="coloredBlur"/>
                    <feMergeNode in="SourceGraphic"/>
                  </feMerge>
                </filter>
                <filter id="innerGlow">
                  <feGaussianBlur stdDeviation="2" result="blur"/>
                  <feComposite in="SourceGraphic" in2="blur" operator="over"/>
                </filter>
                <pattern id="gridPattern" width="50" height="50" patternUnits="userSpaceOnUse">
                  <path d="M 50 0 L 0 0 0 50" fill="none" stroke="rgba(22, 93, 255, 0.1)" stroke-width="0.5"/>
                </pattern>
              </defs>
              
              <!-- 海域背景 -->
              <rect x="0" y="0" width="1000" height="600" fill="url(#satelliteOcean)"/>
              
              <!-- 网格线 - 半透明蓝色 -->
              <rect x="0" y="0" width="1000" height="600" fill="url(#gridPattern)"/>
              
              <!-- 广东省轮廓 -->
              <path class="guangdong-outline" 
                    d="M60,220 Q100,180 150,200 L200,180 Q250,160 300,180 L350,170 Q400,150 450,170 
                       L500,160 Q550,140 600,160 L650,150 Q700,130 750,150 
                       L780,170 Q800,200 820,240 L800,300 Q780,360 750,400 L720,450 Q700,500 660,540 
                       L600,560 Q540,580 480,570 L420,580 Q360,560 300,540 L240,520 Q180,490 130,460 
                       L80,420 Q50,370 40,310 L45,260 Q50,230 60,220 Z"
                    fill="url(#satelliteLand)" 
                    stroke="rgba(22, 93, 255, 0.5)" 
                    stroke-width="2"
                    opacity="0.9"/>
              
              <!-- 养殖水域区域 -->
              <g class="aquaculture-areas">
                <ellipse cx="350" cy="350" rx="40" ry="25" fill="url(#waterArea)" stroke="rgba(0, 200, 255, 0.3)" stroke-width="1"/>
                <ellipse cx="550" cy="280" rx="50" ry="30" fill="url(#waterArea)" stroke="rgba(0, 200, 255, 0.3)" stroke-width="1"/>
                <ellipse cx="680" cy="380" rx="35" ry="20" fill="url(#waterArea)" stroke="rgba(0, 200, 255, 0.3)" stroke-width="1"/>
                <ellipse cx="450" cy="450" rx="45" ry="28" fill="url(#waterArea)" stroke="rgba(0, 200, 255, 0.3)" stroke-width="1"/>
              </g>
              
              <!-- 城市边界线 -->
              <g class="city-boundaries" stroke="rgba(22, 93, 255, 0.25)" stroke-width="1" fill="none" stroke-dasharray="5,5">
                <path d="M250,240 Q300,300 350,360"/>
                <path d="M450,220 Q480,260 500,320"/>
                <path d="M600,240 Q620,300 630,360"/>
                <path d="M700,260 Q720,320 710,380"/>
                <path d="M180,360 Q220,420 280,450"/>
              </g>
              
              <!-- 城市名称标注 -->
              <g class="city-labels">
                <text x="450" y="240" class="city-name" fill="rgba(148, 163, 184, 0.7)">广州市</text>
                <text x="320" y="380" class="city-name" fill="rgba(148, 163, 184, 0.7)">佛山市</text>
                <text x="220" y="450" class="city-name" fill="rgba(148, 163, 184, 0.7)">肇庆市</text>
                <text x="600" y="320" class="city-name" fill="rgba(148, 163, 184, 0.7)">东莞市</text>
                <text x="700" y="400" class="city-name" fill="rgba(148, 163, 184, 0.7)">惠州市</text>
                <text x="780" y="480" class="city-name" fill="rgba(148, 163, 184, 0.7)">深圳市</text>
                <text x="650" y="500" class="city-name" fill="rgba(148, 163, 184, 0.7)">中山市</text>
                <text x="520" y="530" class="city-name" fill="rgba(148, 163, 184, 0.7)">珠海市</text>
              </g>
              
              <!-- 点位聚合组 -->
              <g class="cluster-markers" v-if="mapZoom < 1.5">
                <g v-for="cluster in computedClusters" :key="cluster.id"
                   :transform="`translate(${cluster.x}, ${cluster.y})`"
                   class="cluster-marker"
                   @click="handleClusterClick(cluster)">
                  <circle r="25" fill="rgba(245, 63, 63, 0.8)" filter="url(#glowEffect)"/>
                  <circle r="22" fill="rgba(245, 63, 63, 0.9)"/>
                  <text x="0" y="5" text-anchor="middle" fill="white" font-size="14" font-weight="bold">{{ cluster.count }}</text>
                </g>
              </g>
              
              <!-- 违规点位 - 详细模式 -->
              <g class="violation-markers" v-if="mapZoom >= 1.5">
                <g v-for="violation in violationData" :key="violation.id"
                   :transform="`translate(${violation.x}, ${violation.y})`"
                   class="violation-marker"
                   :class="[violation.type, violation.status]"
                   @click="handleViolationClick(violation)"
                   @mouseenter="showHoverInfo(violation, $event)"
                   @mouseleave="hideHoverInfo">
                  <circle :r="violation.radius" :fill="getViolationColor(violation.type)" filter="url(#glowEffect)" opacity="0.6"/>
                  <circle :r="violation.radius - 3" :fill="getViolationColor(violation.type)"/>
                  <text x="0" y="4" text-anchor="middle" fill="white" font-size="10">{{ getViolationIcon(violation.type) }}</text>
                  <circle v-if="violation.status === 'pending'" class="pulse-ring" :r="violation.radius" :stroke="getViolationColor(violation.type)"/>
                </g>
              </g>
            </svg>
          </div>
          
          <!-- 地图工具栏 - 胶囊式 -->
          <div class="map-toolbar">
            <div class="toolbar-left">
              <div class="zoom-controls">
                <button class="zoom-btn" @click="zoomIn">+</button>
                <div class="zoom-level">{{ Math.round(mapZoom * 100) }}%</div>
                <button class="zoom-btn" @click="zoomOut">-</button>
              </div>
              <button class="reset-btn" @click="resetView">
                <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                  <path d="M3 12a9 9 0 1 0 9-9 9.75 9.75 0 0 0-6.74 2.74L3 8"/>
                  <path d="M3 3v5h5"/>
                </svg>
              </button>
            </div>
            <div class="toolbar-right">
              <div class="layer-capsule">
                <button 
                  class="capsule-btn" 
                  :class="{ active: mapLayer === 'heatmap' }" 
                  @click="mapLayer = 'heatmap'">
                  热力图
                </button>
                <button 
                  class="capsule-btn" 
                  :class="{ active: mapLayer === 'legal' }" 
                  @click="mapLayer = 'legal'">
                  合法点
                </button>
                <button 
                  class="capsule-btn" 
                  :class="{ active: mapLayer === 'violation' }" 
                  @click="mapLayer = 'violation'">
                  违规点
                </button>
              </div>
              <button class="fullscreen-btn" @click="toggleFullScreen">
                <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                  <path d="M8 3H5a2 2 0 0 0-2 2v3m18 0V5a2 2 0 0 0-2-2h-3m0 18h3a2 2 0 0 0 2-2v-3M3 16v3a2 2 0 0 0 2 2h3"/>
                </svg>
              </button>
            </div>
          </div>
          
          <!-- 地图图例 - 折叠式面板 -->
          <div class="map-legend" :class="{ collapsed: !legendExpanded }">
            <div class="legend-header" @click="toggleLegend">
              <span class="legend-title">图例</span>
              <svg class="legend-toggle" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                <polyline :points="legendExpanded ? '18 15 12 9 6 15' : '6 9 12 15 18 9'"/>
              </svg>
            </div>
            <div class="legend-content" v-show="legendExpanded">
              <div class="legend-section">
                <div class="legend-subtitle">违规类型</div>
                <div class="legend-items">
                  <div class="legend-item" @click="filterByType('overrange')" :class="{ active: activeFilter.type === 'overrange' }">
                    <span class="legend-icon" style="background: #F53F3F;"></span>
                    <span class="legend-text">超范围养殖</span>
                  </div>
                  <div class="legend-item" @click="filterByType('illegalcage')" :class="{ active: activeFilter.type === 'illegalcage' }">
                    <span class="legend-icon" style="background: #FF7D00;"></span>
                    <span class="legend-text">非法网箱</span>
                  </div>
                  <div class="legend-item" @click="filterByType('prohibited')" :class="{ active: activeFilter.type === 'prohibited' }">
                    <span class="legend-icon" style="background: #722ED1;"></span>
                    <span class="legend-text">禁养区养殖</span>
                  </div>
                  <div class="legend-item" @click="filterByType('unlicensed')" :class="{ active: activeFilter.type === 'unlicensed' }">
                    <span class="legend-icon" style="background: #165DFF;"></span>
                    <span class="legend-text">无证养殖</span>
                  </div>
                </div>
              </div>
              <div class="legend-section">
                <div class="legend-subtitle">处理状态</div>
                <div class="legend-items">
                  <div class="legend-item" @click="filterByStatus('pending')" :class="{ active: activeFilter.status === 'pending' }">
                    <span class="legend-icon status" style="background: #F53F3F;"></span>
                    <span class="legend-text">未处理</span>
                  </div>
                  <div class="legend-item" @click="filterByStatus('processing')" :class="{ active: activeFilter.status === 'processing' }">
                    <span class="legend-icon status" style="background: #FF7D00;"></span>
                    <span class="legend-text">处理中</span>
                  </div>
                  <div class="legend-item" @click="filterByStatus('completed')" :class="{ active: activeFilter.status === 'completed' }">
                    <span class="legend-icon status" style="background: #00B42A;"></span>
                    <span class="legend-text">已处理</span>
                  </div>
                </div>
              </div>
            </div>
          </div>
          
          <!-- 悬浮信息卡 -->
          <transition name="fade">
            <div class="hover-info-card" v-if="hoverViolation" :style="{ left: hoverPosition.x + 'px', top: hoverPosition.y + 'px' }">
              <div class="hover-header">
                <span class="hover-type-tag" :style="{ background: getViolationColor(hoverViolation.type) }">
                  {{ getViolationTypeText(hoverViolation.type) }}
                </span>
                <span class="hover-status-tag" :class="hoverViolation.status">
                  {{ getStatusText(hoverViolation.status) }}
                </span>
              </div>
              <div class="hover-location">{{ hoverViolation.location }}</div>
              <div class="hover-meta">
                <span class="hover-time">{{ hoverViolation.time }}</span>
                <span class="hover-confidence">置信度: {{ hoverViolation.confidence || 95 }}%</span>
              </div>
            </div>
          </transition>
        </div>
      </div>

      <!-- 右侧数据研判区 -->
      <div class="right-data-area">
        <!-- 模块1：核心KPI指标卡 -->
        <div class="kpi-section">
          <div class="kpi-card pending" @click="filterByStatus('pending')">
            <div class="kpi-inner">
              <div class="kpi-value-wrapper">
                <span class="kpi-value" ref="pendingValue">{{ animatedKpi.unprocessed }}</span>
                <span class="kpi-trend up">
                  <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                    <polyline points="18 15 12 9 6 15"/>
                  </svg>
                  12%
                </span>
              </div>
              <div class="kpi-label">未处理</div>
            </div>
            <div class="kpi-glow"></div>
          </div>
          <div class="kpi-card processing" @click="filterByStatus('processing')">
            <div class="kpi-inner">
              <div class="kpi-value-wrapper">
                <span class="kpi-value" ref="processingValue">{{ animatedKpi.processing }}</span>
                <span class="kpi-trend down">
                  <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                    <polyline points="6 9 12 15 18 9"/>
                  </svg>
                  5%
                </span>
              </div>
              <div class="kpi-label">处理中</div>
            </div>
            <div class="kpi-glow"></div>
          </div>
          <div class="kpi-card completed" @click="filterByStatus('completed')">
            <div class="kpi-inner">
              <div class="kpi-value-wrapper">
                <span class="kpi-value" ref="completedValue">{{ animatedKpi.resolved }}</span>
                <span class="kpi-trend up">
                  <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                    <polyline points="18 15 12 9 6 15"/>
                  </svg>
                  28%
                </span>
              </div>
              <div class="kpi-label">已处理</div>
            </div>
            <div class="kpi-glow"></div>
          </div>
        </div>

        <!-- 模块2：违规识别处置清单 -->
        <div class="data-card violation-list-card">
          <div class="card-header">
            <h3 class="card-title">
              <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                <path d="M14 2H6a2 2 0 0 0-2 2v16a2 2 0 0 0 2 2h12a2 2 0 0 0 2-2V8z"/>
                <polyline points="14 2 14 8 20 8"/>
                <line x1="16" y1="13" x2="8" y2="13"/>
                <line x1="16" y1="17" x2="8" y2="17"/>
                <polyline points="10 9 9 9 8 9"/>
              </svg>
              违规识别处置清单
            </h3>
            <div class="card-filters">
              <el-select v-model="violationFilter.type" size="small" style="width: 110px;">
                <el-option label="全部类型" value="all" />
                <el-option label="超范围养殖" value="overrange" />
                <el-option label="非法网箱" value="illegalcage" />
                <el-option label="禁养区养殖" value="prohibited" />
                <el-option label="无证养殖" value="unlicensed" />
              </el-select>
              <el-select v-model="violationFilter.status" size="small" style="width: 90px;">
                <el-option label="全部状态" value="all" />
                <el-option label="未处理" value="pending" />
                <el-option label="处理中" value="processing" />
                <el-option label="已处理" value="completed" />
              </el-select>
            </div>
          </div>
          <div class="card-body">
            <div class="violation-list">
              <div 
                v-for="violation in filteredViolations" 
                :key="violation.id" 
                class="violation-item"
                :class="{ highlighted: highlightedViolation === violation.id }"
                @click="handleViolationClick(violation)"
                @mouseenter="highlightMapPoint(violation)"
                @mouseleave="unhighlightMapPoint">
                <div class="violation-left">
                  <span class="violation-type-tag" :style="{ background: getViolationColor(violation.type) }">
                    {{ getViolationTypeText(violation.type) }}
                  </span>
                </div>
                <div class="violation-center">
                  <div class="violation-location">{{ violation.location }}</div>
                  <div class="violation-meta">
                    <span class="violation-time">{{ violation.time }}</span>
                  </div>
                </div>
                <div class="violation-right">
                  <span class="violation-status-tag" :class="violation.status">
                    {{ getStatusText(violation.status) }}
                  </span>
                  <el-button 
                    size="small" 
                    :type="violation.status === 'pending' ? 'primary' : 'default'" 
                    @click.stop="violation.status === 'pending' ? handleDispose(violation) : viewDetails(violation)">
                    {{ violation.status === 'pending' ? '处置' : '详情' }}
                  </el-button>
                </div>
              </div>
            </div>
          </div>
        </div>

        <!-- 模块3：趋势与类型分析 -->
        <div class="analysis-section">
          <!-- 违规类型分布 -->
          <div class="data-card type-analysis-card">
            <div class="card-header">
              <h3 class="card-title">
                <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                  <path d="M21.21 15.89A10 10 0 1 1 8 2.83"/>
                  <path d="M22 12A10 10 0 0 0 12 2v10z"/>
                </svg>
                违规类型分布
              </h3>
            </div>
            <div class="card-body">
              <div class="chart-container" ref="roseChart"></div>
            </div>
          </div>

          <!-- 月度趋势分析 -->
          <div class="data-card trend-analysis-card">
            <div class="card-header">
              <h3 class="card-title">
                <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                  <polyline points="22 12 18 12 15 21 9 3 6 12 2 12"/>
                </svg>
                月度趋势分析
              </h3>
              <span class="trend-badge">8月同比 +15%</span>
            </div>
            <div class="card-body">
              <div class="chart-container" ref="lineChart"></div>
            </div>
          </div>
        </div>

        <!-- 模块4：区域统计排名 -->
        <div class="data-card region-ranking-card">
          <div class="card-header">
            <h3 class="card-title">
              <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                <line x1="18" y1="20" x2="18" y2="10"/>
                <line x1="12" y1="20" x2="12" y2="4"/>
                <line x1="6" y1="20" x2="6" y2="14"/>
              </svg>
              区域统计排名
            </h3>
            <el-select v-model="rankingPeriod" size="small" style="width: 100px;">
              <el-option label="本月" value="month" />
              <el-option label="近3月" value="quarter" />
              <el-option label="近半年" value="halfyear" />
            </el-select>
          </div>
          <div class="card-body">
            <div class="ranking-list">
              <div 
                v-for="(region, index) in regionRanking" 
                :key="region.name" 
                class="ranking-item"
                @click="focusRegion(region.name)">
                <div class="ranking-index" :class="{ top: index < 3 }">{{ index + 1 }}</div>
                <div class="ranking-name">{{ region.name }}</div>
                <div class="ranking-bar-wrapper">
                  <div class="ranking-bar">
                    <div class="bar-segment pending" :style="{ width: (region.pending / region.total * 100) + '%' }"></div>
                    <div class="bar-segment processing" :style="{ width: (region.processing / region.total * 100) + '%' }"></div>
                    <div class="bar-segment completed" :style="{ width: (region.completed / region.total * 100) + '%' }"></div>
                  </div>
                </div>
                <div class="ranking-count">{{ region.total }}</div>
              </div>
            </div>
          </div>
        </div>
      </div>
    </div>

    <!-- 详情弹窗 -->
    <el-dialog 
      v-model="showDetailDialog" 
      :title="detailTitle" 
      width="70%" 
      destroy-on-close
      class="detail-dialog"
      :close-on-click-modal="false">
      <div class="detail-content" v-if="currentDetail">
        <el-tabs v-model="detailTab">
          <el-tab-pane label="基本信息" name="basic">
            <div class="detail-section">
              <div class="detail-grid">
                <div class="detail-item">
                  <span class="detail-label">违规类型</span>
                  <span class="detail-value">
                    <span class="type-tag" :style="{ background: getViolationColor(currentDetail.type) }">
                      {{ getViolationTypeText(currentDetail.type) }}
                    </span>
                  </span>
                </div>
                <div class="detail-item">
                  <span class="detail-label">所在位置</span>
                  <span class="detail-value">{{ currentDetail.location }}</span>
                </div>
                <div class="detail-item">
                  <span class="detail-label">发现时间</span>
                  <span class="detail-value">{{ currentDetail.time }}</span>
                </div>
                <div class="detail-item">
                  <span class="detail-label">养殖面积</span>
                  <span class="detail-value">{{ currentDetail.area || '-' }} 亩</span>
                </div>
                <div class="detail-item">
                  <span class="detail-label">置信度</span>
                  <span class="detail-value">{{ currentDetail.confidence || 95 }}%</span>
                </div>
                <div class="detail-item">
                  <span class="detail-label">处理状态</span>
                  <span class="detail-value">
                    <span class="status-tag" :class="currentDetail.status">
                      {{ getStatusText(currentDetail.status) }}
                    </span>
                  </span>
                </div>
              </div>
            </div>
          </el-tab-pane>
          <el-tab-pane label="卫星影像" name="satellite">
            <div class="detail-section satellite-section">
              <div class="satellite-placeholder">
                <div class="placeholder-icon">
                  <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                    <circle cx="12" cy="12" r="3"/>
                    <path d="M12 1v2M12 21v2M4.22 4.22l1.42 1.42M18.36 18.36l1.42 1.42M1 12h2M21 12h2M4.22 19.78l1.42-1.42M18.36 5.64l1.42-1.42"/>
                  </svg>
                </div>
                <div class="placeholder-text">卫星影像加载中...</div>
              </div>
            </div>
          </el-tab-pane>
          <el-tab-pane label="处置记录" name="process">
            <div class="detail-section">
              <div class="process-timeline">
                <div class="timeline-item">
                  <div class="timeline-dot"></div>
                  <div class="timeline-content">
                    <div class="timeline-title">AI识别发现</div>
                    <div class="timeline-time">{{ currentDetail.time }}</div>
                  </div>
                </div>
                <div class="timeline-item" v-if="currentDetail.status !== 'pending'">
                  <div class="timeline-dot active"></div>
                  <div class="timeline-content">
                    <div class="timeline-title">派单处置</div>
                    <div class="timeline-time">2025-08-15 16:00</div>
                  </div>
                </div>
                <div class="timeline-item" v-if="currentDetail.status === 'completed'">
                  <div class="timeline-dot success"></div>
                  <div class="timeline-content">
                    <div class="timeline-title">处置完成</div>
                    <div class="timeline-time">2025-08-16 10:30</div>
                  </div>
                </div>
              </div>
            </div>
          </el-tab-pane>
        </el-tabs>
      </div>
    </el-dialog>

    <!-- 处置弹窗 -->
    <el-dialog 
      v-model="showDisposeDialog" 
      title="违规处置" 
      width="500px"
      class="dispose-dialog"
      :close-on-click-modal="false">
      <div class="dispose-form" v-if="currentDispose">
        <div class="form-item">
          <label>违规类型</label>
          <span class="form-value">{{ getViolationTypeText(currentDispose.type) }}</span>
        </div>
        <div class="form-item">
          <label>所在位置</label>
          <span class="form-value">{{ currentDispose.location }}</span>
        </div>
        <div class="form-item">
          <label>处置方式</label>
          <el-select v-model="disposeForm.method" style="width: 100%;">
            <el-option label="责令整改" value="rectify" />
            <el-option label="强制拆除" value="demolish" />
            <el-option label="行政处罚" value="penalty" />
            <el-option label="移送司法" value="judicial" />
          </el-select>
        </div>
        <div class="form-item">
          <label>执法人员</label>
          <el-input v-model="disposeForm.officer" placeholder="请输入执法人员姓名" />
        </div>
        <div class="form-item">
          <label>限期时间</label>
          <el-date-picker 
            v-model="disposeForm.deadline" 
            type="date" 
            placeholder="选择限期时间"
            style="width: 100%;" />
        </div>
        <div class="form-item">
          <label>备注说明</label>
          <el-input 
            v-model="disposeForm.remark" 
            type="textarea" 
            :rows="3"
            placeholder="请输入备注说明" />
        </div>
      </div>
      <template #footer>
        <el-button @click="showDisposeDialog = false">取消</el-button>
        <el-button type="primary" @click="submitDispose">确认处置</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted, onUnmounted, watch, nextTick } from 'vue'
import * as echarts from 'echarts'

const loading = ref(false)
const currentTime = ref('')
const mapZoom = ref(1)
const mapLayer = ref('violation')
const legendExpanded = ref(true)
const highlightedViolation = ref(null)
const activeFilter = reactive({
  type: null,
  status: null
})

const violationFilter = reactive({
  type: 'all',
  status: 'all'
})

const rankingPeriod = ref('month')

const kpiData = reactive({
  unprocessed: 23,
  processing: 8,
  resolved: 156
})

const animatedKpi = reactive({
  unprocessed: 0,
  processing: 0,
  resolved: 0
})

const violationData = ref([
  { id: 1, type: 'overrange', location: '广州市南沙区万顷沙镇', time: '2025-08-15 09:23', status: 'pending', x: 450, y: 450, radius: 18, confidence: 97, area: 45 },
  { id: 2, type: 'illegalcage', location: '佛山市顺德区容桂街道', time: '2025-08-14 14:56', status: 'processing', x: 320, y: 380, radius: 15, confidence: 94, area: 32 },
  { id: 3, type: 'prohibited', location: '肇庆市鼎湖区沙浦镇', time: '2025-08-14 11:32', status: 'pending', x: 220, y: 450, radius: 16, confidence: 96, area: 28 },
  { id: 4, type: 'unlicensed', location: '东莞市虎门镇路东社区', time: '2025-08-13 16:45', status: 'completed', x: 600, y: 320, radius: 14, confidence: 92, area: 55 },
  { id: 5, type: 'overrange', location: '惠州市惠东县平海镇', time: '2025-08-13 10:18', status: 'processing', x: 700, y: 400, radius: 17, confidence: 95, area: 38 },
  { id: 6, type: 'illegalcage', location: '深圳市宝安区沙井街道', time: '2025-08-12 15:30', status: 'pending', x: 780, y: 480, radius: 15, confidence: 93, area: 25 },
  { id: 7, type: 'prohibited', location: '中山市南朗镇横门渔港', time: '2025-08-12 09:45', status: 'completed', x: 650, y: 500, radius: 16, confidence: 98, area: 42 },
  { id: 8, type: 'unlicensed', location: '珠海市金湾区南水镇', time: '2025-08-11 14:20', status: 'pending', x: 520, y: 530, radius: 14, confidence: 91, area: 35 },
  { id: 9, type: 'overrange', location: '广州市番禺区石楼镇', time: '2025-08-11 11:05', status: 'completed', x: 480, y: 420, radius: 18, confidence: 96, area: 48 },
  { id: 10, type: 'illegalcage', location: '佛山市高明区更合镇', time: '2025-08-10 16:55', status: 'processing', x: 280, y: 420, radius: 15, confidence: 94, area: 30 }
])

const regionRanking = ref([
  { name: '广州市', total: 45, pending: 12, processing: 8, completed: 25 },
  { name: '佛山市', total: 38, pending: 10, processing: 6, completed: 22 },
  { name: '肇庆市', total: 32, pending: 8, processing: 5, completed: 19 },
  { name: '东莞市', total: 28, pending: 6, processing: 4, completed: 18 },
  { name: '惠州市', total: 25, pending: 5, processing: 3, completed: 17 }
])

const computedClusters = computed(() => {
  if (mapZoom.value >= 1.5) return []
  
  const clusters = []
  const gridSize = 100
  
  violationData.value.forEach(v => {
    const gridX = Math.floor(v.x / gridSize) * gridSize + gridSize / 2
    const gridY = Math.floor(v.y / gridSize) * gridSize + gridSize / 2
    const existingCluster = clusters.find(c => c.x === gridX && c.y === gridY)
    
    if (existingCluster) {
      existingCluster.count++
      existingCluster.violations.push(v)
    } else {
      clusters.push({
        id: `cluster-${gridX}-${gridY}`,
        x: gridX,
        y: gridY,
        count: 1,
        violations: [v]
      })
    }
  })
  
  return clusters.filter(c => c.count > 1)
})

const filteredViolations = computed(() => {
  return violationData.value.filter(v => {
    if (violationFilter.type !== 'all' && v.type !== violationFilter.type) return false
    if (violationFilter.status !== 'all' && v.status !== violationFilter.status) return false
    return true
  })
})

const hoverViolation = ref(null)
const hoverPosition = reactive({ x: 0, y: 0 })

const showDetailDialog = ref(false)
const showDisposeDialog = ref(false)
const detailTitle = ref('')
const detailTab = ref('basic')
const currentDetail = ref(null)
const currentDispose = ref(null)

const disposeForm = reactive({
  method: 'rectify',
  officer: '',
  deadline: null,
  remark: ''
})

const roseChart = ref(null)
const lineChart = ref(null)
let roseChartInstance = null
let lineChartInstance = null

const getViolationColor = (type) => {
  const colors = {
    overrange: '#F53F3F',
    illegalcage: '#FF7D00',
    prohibited: '#722ED1',
    unlicensed: '#165DFF'
  }
  return colors[type] || '#165DFF'
}

const getViolationIcon = (type) => {
  const icons = {
    overrange: '⚠',
    illegalcage: '⬡',
    prohibited: '🚫',
    unlicensed: '📋'
  }
  return icons[type] || '●'
}

const getViolationTypeText = (type) => {
  const texts = {
    overrange: '超范围养殖',
    illegalcage: '非法网箱',
    prohibited: '禁养区养殖',
    unlicensed: '无证养殖'
  }
  return texts[type] || type
}

const getStatusText = (status) => {
  const texts = {
    pending: '未处理',
    processing: '处理中',
    completed: '已处理'
  }
  return texts[status] || status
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

const animateKpiValues = () => {
  const duration = 1500
  const steps = 60
  const interval = duration / steps
  
  const targets = { ...kpiData }
  const startValues = { ...animatedKpi }
  
  let step = 0
  const timer = setInterval(() => {
    step++
    const progress = step / steps
    
    animatedKpi.unprocessed = Math.round(startValues.unprocessed + (targets.unprocessed - startValues.unprocessed) * progress)
    animatedKpi.processing = Math.round(startValues.processing + (targets.processing - startValues.processing) * progress)
    animatedKpi.resolved = Math.round(startValues.resolved + (targets.resolved - startValues.resolved) * progress)
    
    if (step >= steps) {
      clearInterval(timer)
      animatedKpi.unprocessed = targets.unprocessed
      animatedKpi.processing = targets.processing
      animatedKpi.resolved = targets.resolved
    }
  }, interval)
}

const initCharts = () => {
  nextTick(() => {
    if (roseChart.value) {
      roseChartInstance = echarts.init(roseChart.value)
      const roseOption = {
        backgroundColor: 'transparent',
        tooltip: {
          trigger: 'item',
          backgroundColor: 'rgba(30, 41, 59, 0.95)',
          borderColor: 'rgba(22, 93, 255, 0.3)',
          textStyle: { color: '#fff' }
        },
        series: [{
          type: 'pie',
          radius: ['30%', '70%'],
          center: ['50%', '50%'],
          roseType: 'area',
          itemStyle: {
            borderRadius: 4,
            borderColor: 'rgba(30, 41, 59, 0.8)',
            borderWidth: 2
          },
          label: {
            show: true,
            color: '#94A3B8',
            fontSize: 11
          },
          labelLine: {
            lineStyle: { color: 'rgba(148, 163, 184, 0.3)' }
          },
          data: [
            { value: 35, name: '超范围养殖', itemStyle: { color: '#F53F3F' } },
            { value: 28, name: '非法网箱', itemStyle: { color: '#FF7D00' } },
            { value: 22, name: '禁养区养殖', itemStyle: { color: '#722ED1' } },
            { value: 15, name: '无证养殖', itemStyle: { color: '#165DFF' } }
          ]
        }]
      }
      roseChartInstance.setOption(roseOption)
    }
    
    if (lineChart.value) {
      lineChartInstance = echarts.init(lineChart.value)
      const lineOption = {
        backgroundColor: 'transparent',
        tooltip: {
          trigger: 'axis',
          backgroundColor: 'rgba(30, 41, 59, 0.95)',
          borderColor: 'rgba(22, 93, 255, 0.3)',
          textStyle: { color: '#fff' }
        },
        legend: {
          data: ['新增违规', '已处置'],
          textStyle: { color: '#94A3B8' },
          top: 0,
          right: 0
        },
        grid: {
          left: '3%',
          right: '4%',
          bottom: '3%',
          top: '15%',
          containLabel: true
        },
        xAxis: {
          type: 'category',
          boundaryGap: false,
          data: ['3月', '4月', '5月', '6月', '7月', '8月'],
          axisLine: { lineStyle: { color: 'rgba(148, 163, 184, 0.2)' } },
          axisLabel: { color: '#94A3B8' }
        },
        yAxis: {
          type: 'value',
          axisLine: { show: false },
          splitLine: { lineStyle: { color: 'rgba(148, 163, 184, 0.1)' } },
          axisLabel: { color: '#94A3B8' }
        },
        series: [
          {
            name: '新增违规',
            type: 'line',
            smooth: true,
            symbol: 'circle',
            symbolSize: 6,
            lineStyle: { color: '#F53F3F', width: 2 },
            itemStyle: { color: '#F53F3F' },
            areaStyle: {
              color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
                { offset: 0, color: 'rgba(245, 63, 63, 0.3)' },
                { offset: 1, color: 'rgba(245, 63, 63, 0.05)' }
              ])
            },
            data: [28, 35, 42, 38, 45, 52]
          },
          {
            name: '已处置',
            type: 'line',
            smooth: true,
            symbol: 'circle',
            symbolSize: 6,
            lineStyle: { color: '#00B42A', width: 2 },
            itemStyle: { color: '#00B42A' },
            areaStyle: {
              color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
                { offset: 0, color: 'rgba(0, 180, 42, 0.3)' },
                { offset: 1, color: 'rgba(0, 180, 42, 0.05)' }
              ])
            },
            data: [22, 30, 38, 35, 42, 48]
          }
        ]
      }
      lineChartInstance.setOption(lineOption)
    }
  })
}

const refreshData = () => {
  loading.value = true
  setTimeout(() => {
    loading.value = false
    animateKpiValues()
  }, 1000)
}

const exportReport = () => {
  console.log('导出报告')
}

const zoomIn = () => {
  if (mapZoom.value < 3) {
    mapZoom.value = Math.min(3, mapZoom.value + 0.25)
  }
}

const zoomOut = () => {
  if (mapZoom.value > 0.5) {
    mapZoom.value = Math.max(0.5, mapZoom.value - 0.25)
  }
}

const resetView = () => {
  mapZoom.value = 1
}

const toggleFullScreen = () => {
  const container = document.querySelector('.map-container')
  if (document.fullscreenElement) {
    document.exitFullscreen()
  } else {
    container?.requestFullscreen()
  }
}

const toggleLegend = () => {
  legendExpanded.value = !legendExpanded.value
}

const filterByType = (type) => {
  activeFilter.type = activeFilter.type === type ? null : type
  violationFilter.type = activeFilter.type || 'all'
}

const filterByStatus = (status) => {
  activeFilter.status = activeFilter.status === status ? null : status
  violationFilter.status = activeFilter.status || 'all'
}

const handleClusterClick = (cluster) => {
  mapZoom.value = 1.5
}

const handleViolationClick = (violation) => {
  highlightedViolation.value = violation.id
  detailTitle.value = violation.location
  currentDetail.value = violation
  detailTab.value = 'basic'
  showDetailDialog.value = true
}

const showHoverInfo = (violation, event) => {
  hoverViolation.value = violation
  const mapRect = event.target.closest('.map-container').getBoundingClientRect()
  hoverPosition.x = event.clientX - mapRect.left + 15
  hoverPosition.y = event.clientY - mapRect.top - 60
}

const hideHoverInfo = () => {
  hoverViolation.value = null
}

const highlightMapPoint = (violation) => {
  highlightedViolation.value = violation.id
}

const unhighlightMapPoint = () => {
  highlightedViolation.value = null
}

const handleDispose = (violation) => {
  currentDispose.value = violation
  disposeForm.method = 'rectify'
  disposeForm.officer = ''
  disposeForm.deadline = null
  disposeForm.remark = ''
  showDisposeDialog.value = true
}

const viewDetails = (violation) => {
  handleViolationClick(violation)
}

const submitDispose = () => {
  const index = violationData.value.findIndex(v => v.id === currentDispose.value.id)
  if (index !== -1) {
    violationData.value[index].status = 'processing'
    kpiData.unprocessed--
    kpiData.processing++
  }
  showDisposeDialog.value = false
}

const focusRegion = (regionName) => {
  console.log('聚焦区域:', regionName)
}

let timeInterval = null

onMounted(() => {
  updateTime()
  timeInterval = setInterval(updateTime, 1000)
  animateKpiValues()
  initCharts()
  
  window.addEventListener('resize', () => {
    roseChartInstance?.resize()
    lineChartInstance?.resize()
  })
})

onUnmounted(() => {
  if (timeInterval) clearInterval(timeInterval)
  roseChartInstance?.dispose()
  lineChartInstance?.dispose()
})
</script>

<style scoped>
.violation-detection-page {
  width: 100%;
  height: 100vh;
  background: #0F172A;
  display: flex;
  flex-direction: column;
  overflow: hidden;
  font-family: 'PingFang SC', 'Microsoft YaHei', sans-serif;
}

/* 顶部通栏 - 重构版 */
.top-bar {
  height: 64px;
  background: linear-gradient(180deg, rgba(30, 41, 59, 0.95) 0%, rgba(15, 23, 42, 0.95) 100%);
  border-bottom: 1px solid rgba(22, 93, 255, 0.2);
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 0 24px;
  flex-shrink: 0;
  backdrop-filter: blur(10px);
}

.brand-section {
  display: flex;
  align-items: center;
  gap: 16px;
}

.brand-icons {
  display: flex;
  gap: 8px;
}

.brand-icon {
  width: 36px;
  height: 36px;
  border-radius: 8px;
  display: flex;
  align-items: center;
  justify-content: center;
  background: rgba(22, 93, 255, 0.1);
  border: 1px solid rgba(22, 93, 255, 0.2);
  transition: all 0.3s ease;
}

.brand-icon svg {
  width: 20px;
  height: 20px;
  color: #165DFF;
}

.brand-icon.satellite {
  animation: pulse 2s ease-in-out infinite;
}

.brand-icon.drone {
  animation: pulse 2s ease-in-out infinite 0.3s;
}

.brand-icon.boat {
  animation: pulse 2s ease-in-out infinite 0.6s;
}

@keyframes pulse {
  0%, 100% { transform: scale(1); opacity: 1; }
  50% { transform: scale(1.05); opacity: 0.8; }
}

.brand-text {
  display: flex;
  flex-direction: column;
}

.brand-title {
  font-size: 16px;
  font-weight: 600;
  color: #94A3B8;
  letter-spacing: 1px;
}

.core-title-section {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 4px;
}

.core-title {
  font-size: 22px;
  font-weight: 700;
  color: #165DFF;
  letter-spacing: 2px;
  text-shadow: 0 0 20px rgba(22, 93, 255, 0.3);
}

.core-subtitle {
  font-size: 12px;
  color: #64748B;
  letter-spacing: 1px;
}

.info-bar {
  display: flex;
  align-items: center;
  gap: 20px;
}

.status-group {
  display: flex;
  align-items: center;
  gap: 12px;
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
  background: #00B42A;
  box-shadow: 0 0 8px rgba(0, 180, 42, 0.5);
  animation: blink 2s ease-in-out infinite;
}

@keyframes blink {
  0%, 100% { opacity: 1; }
  50% { opacity: 0.5; }
}

.status-label {
  font-size: 12px;
  color: #94A3B8;
}

.time-display {
  background: rgba(22, 93, 255, 0.1);
  border: 1px solid rgba(22, 93, 255, 0.2);
  border-radius: 4px;
  padding: 4px 10px;
}

.time-value {
  font-size: 12px;
  color: #165DFF;
  font-family: 'Courier New', monospace;
  font-weight: 500;
}

.data-sources {
  display: flex;
  gap: 8px;
}

.source-tag {
  display: flex;
  align-items: center;
  gap: 4px;
  background: rgba(30, 41, 59, 0.8);
  border: 1px solid rgba(148, 163, 184, 0.1);
  border-radius: 4px;
  padding: 4px 8px;
  cursor: pointer;
  transition: all 0.3s ease;
}

.source-tag:hover {
  border-color: rgba(22, 93, 255, 0.3);
  background: rgba(22, 93, 255, 0.1);
}

.source-icon {
  width: 16px;
  height: 16px;
  border-radius: 50%;
}

.source-icon.satellite-icon {
  background: linear-gradient(135deg, #165DFF, #0EA5E9);
}

.source-icon.drone-icon {
  background: linear-gradient(135deg, #F59E0B, #EAB308);
}

.source-icon.camera-icon {
  background: linear-gradient(135deg, #10B981, #34D399);
}

.source-num {
  font-size: 12px;
  font-weight: 600;
  color: #fff;
}

.action-btns {
  display: flex;
  gap: 8px;
}

.action-btn {
  display: flex;
  align-items: center;
  gap: 6px;
  padding: 8px 16px;
  border-radius: 6px;
  font-size: 13px;
  font-weight: 500;
  cursor: pointer;
  transition: all 0.3s ease;
  border: none;
}

.action-btn svg {
  width: 16px;
  height: 16px;
}

.action-btn svg.spinning {
  animation: spin 1s linear infinite;
}

@keyframes spin {
  from { transform: rotate(0deg); }
  to { transform: rotate(360deg); }
}

.refresh-btn {
  background: rgba(148, 163, 184, 0.1);
  border: 1px solid rgba(148, 163, 184, 0.2);
  color: #94A3B8;
}

.refresh-btn:hover {
  background: rgba(148, 163, 184, 0.2);
  border-color: rgba(148, 163, 184, 0.3);
  color: #fff;
}

.export-btn {
  background: linear-gradient(135deg, #165DFF, #0EA5E9);
  color: #fff;
}

.export-btn:hover {
  transform: translateY(-1px);
  box-shadow: 0 4px 12px rgba(22, 93, 255, 0.3);
}

/* 主布局 */
.main-layout {
  flex: 1;
  display: flex;
  gap: 16px;
  padding: 16px;
  overflow: hidden;
}

/* 左侧地图区 */
.left-map-area {
  flex: 1.5;
  min-width: 0;
  display: flex;
  flex-direction: column;
}

.map-container {
  flex: 1;
  background: linear-gradient(135deg, #0d1f3c 0%, #0a2540 50%, #082030 100%);
  border-radius: 12px;
  border: 1px solid rgba(22, 93, 255, 0.2);
  position: relative;
  overflow: hidden;
  box-shadow: 0 4px 24px rgba(0, 0, 0, 0.3), inset 0 0 60px rgba(22, 93, 255, 0.05);
}

.map-bg {
  width: 100%;
  height: 100%;
}

.map-svg {
  width: 100%;
  height: 100%;
}

.guangdong-outline {
  transition: all 0.3s ease;
}

.city-name {
  font-size: 11px;
  font-weight: 500;
  pointer-events: none;
}

.violation-marker {
  cursor: pointer;
  transition: transform 0.3s ease;
}

.violation-marker:hover {
  transform: scale(1.2);
}

.pulse-ring {
  animation: pulse-ring 2s ease-out infinite;
}

@keyframes pulse-ring {
  0% { r: 15; opacity: 0.8; }
  100% { r: 30; opacity: 0; }
}

.cluster-marker {
  cursor: pointer;
  transition: transform 0.3s ease;
}

.cluster-marker:hover {
  transform: scale(1.1);
}

/* 地图工具栏 - 胶囊式 */
.map-toolbar {
  position: absolute;
  top: 16px;
  left: 16px;
  right: 16px;
  display: flex;
  justify-content: space-between;
  align-items: center;
  pointer-events: none;
}

.toolbar-left, .toolbar-right {
  display: flex;
  align-items: center;
  gap: 8px;
  pointer-events: auto;
}

.zoom-controls {
  display: flex;
  align-items: center;
  background: rgba(30, 41, 59, 0.9);
  border: 1px solid rgba(22, 93, 255, 0.2);
  border-radius: 8px;
  overflow: hidden;
  backdrop-filter: blur(10px);
}

.zoom-btn {
  width: 32px;
  height: 32px;
  display: flex;
  align-items: center;
  justify-content: center;
  background: transparent;
  border: none;
  color: #94A3B8;
  font-size: 18px;
  cursor: pointer;
  transition: all 0.2s ease;
}

.zoom-btn:hover {
  background: rgba(22, 93, 255, 0.1);
  color: #165DFF;
}

.zoom-level {
  padding: 0 12px;
  font-size: 12px;
  color: #94A3B8;
  border-left: 1px solid rgba(148, 163, 184, 0.1);
  border-right: 1px solid rgba(148, 163, 184, 0.1);
}

.reset-btn, .fullscreen-btn {
  width: 32px;
  height: 32px;
  display: flex;
  align-items: center;
  justify-content: center;
  background: rgba(30, 41, 59, 0.9);
  border: 1px solid rgba(22, 93, 255, 0.2);
  border-radius: 8px;
  color: #94A3B8;
  cursor: pointer;
  transition: all 0.2s ease;
  backdrop-filter: blur(10px);
}

.reset-btn:hover, .fullscreen-btn:hover {
  background: rgba(22, 93, 255, 0.1);
  color: #165DFF;
}

.reset-btn svg, .fullscreen-btn svg {
  width: 16px;
  height: 16px;
}

.layer-capsule {
  display: flex;
  background: rgba(30, 41, 59, 0.9);
  border: 1px solid rgba(22, 93, 255, 0.2);
  border-radius: 8px;
  overflow: hidden;
  backdrop-filter: blur(10px);
}

.capsule-btn {
  padding: 8px 16px;
  background: transparent;
  border: none;
  color: #94A3B8;
  font-size: 12px;
  cursor: pointer;
  transition: all 0.2s ease;
}

.capsule-btn:hover {
  background: rgba(22, 93, 255, 0.1);
  color: #165DFF;
}

.capsule-btn.active {
  background: #165DFF;
  color: #fff;
}

/* 地图图例 - 折叠式面板 */
.map-legend {
  position: absolute;
  left: 16px;
  bottom: 16px;
  background: rgba(30, 41, 59, 0.95);
  border: 1px solid rgba(22, 93, 255, 0.2);
  border-radius: 8px;
  overflow: hidden;
  backdrop-filter: blur(10px);
  min-width: 160px;
  transition: all 0.3s ease;
}

.map-legend.collapsed {
  min-width: auto;
}

.legend-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 10px 14px;
  cursor: pointer;
  border-bottom: 1px solid rgba(148, 163, 184, 0.1);
}

.legend-header:hover {
  background: rgba(22, 93, 255, 0.05);
}

.legend-title {
  font-size: 13px;
  font-weight: 500;
  color: #fff;
}

.legend-toggle {
  width: 16px;
  height: 16px;
  color: #94A3B8;
  transition: transform 0.3s ease;
}

.legend-content {
  padding: 12px 14px;
}

.legend-section {
  margin-bottom: 12px;
}

.legend-section:last-child {
  margin-bottom: 0;
}

.legend-subtitle {
  font-size: 11px;
  color: #64748B;
  margin-bottom: 8px;
  text-transform: uppercase;
  letter-spacing: 0.5px;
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
  cursor: pointer;
  transition: all 0.2s ease;
}

.legend-item:hover {
  background: rgba(22, 93, 255, 0.1);
}

.legend-item.active {
  background: rgba(22, 93, 255, 0.15);
}

.legend-icon {
  width: 12px;
  height: 12px;
  border-radius: 50%;
}

.legend-icon.status {
  border-radius: 3px;
}

.legend-text {
  font-size: 12px;
  color: #94A3B8;
}

/* 悬浮信息卡 */
.hover-info-card {
  position: absolute;
  background: rgba(30, 41, 59, 0.98);
  border: 1px solid rgba(22, 93, 255, 0.3);
  border-radius: 8px;
  padding: 12px 16px;
  min-width: 200px;
  z-index: 100;
  box-shadow: 0 8px 32px rgba(0, 0, 0, 0.4);
  backdrop-filter: blur(10px);
  pointer-events: none;
}

.hover-header {
  display: flex;
  align-items: center;
  gap: 8px;
  margin-bottom: 8px;
}

.hover-type-tag {
  padding: 2px 8px;
  border-radius: 4px;
  font-size: 11px;
  font-weight: 500;
  color: #fff;
}

.hover-status-tag {
  padding: 2px 8px;
  border-radius: 4px;
  font-size: 11px;
  font-weight: 500;
}

.hover-status-tag.pending {
  background: rgba(245, 63, 63, 0.2);
  color: #F53F3F;
}

.hover-status-tag.processing {
  background: rgba(255, 125, 0, 0.2);
  color: #FF7D00;
}

.hover-status-tag.completed {
  background: rgba(0, 180, 42, 0.2);
  color: #00B42A;
}

.hover-location {
  font-size: 14px;
  font-weight: 500;
  color: #fff;
  margin-bottom: 6px;
}

.hover-meta {
  display: flex;
  justify-content: space-between;
  font-size: 11px;
  color: #64748B;
}

.fade-enter-active, .fade-leave-active {
  transition: opacity 0.2s ease;
}
.fade-enter-from, .fade-leave-to {
  opacity: 0;
}

/* 右侧数据区 */
.right-data-area {
  flex: 1;
  min-width: 0;
  display: flex;
  flex-direction: column;
  gap: 14px;
  overflow-y: auto;
}

/* KPI指标卡 */
.kpi-section {
  display: flex;
  gap: 12px;
  flex-shrink: 0;
}

.kpi-card {
  flex: 1;
  background: linear-gradient(135deg, rgba(30, 41, 59, 0.8) 0%, rgba(30, 41, 59, 0.6) 100%);
  border: 1px solid rgba(148, 163, 184, 0.1);
  border-radius: 10px;
  padding: 16px;
  position: relative;
  overflow: hidden;
  cursor: pointer;
  transition: all 0.3s ease;
}

.kpi-card:hover {
  transform: translateY(-2px);
  border-color: rgba(22, 93, 255, 0.3);
  box-shadow: 0 8px 24px rgba(0, 0, 0, 0.2);
}

.kpi-card.pending {
  border-left: 3px solid #F53F3F;
}

.kpi-card.processing {
  border-left: 3px solid #FF7D00;
}

.kpi-card.completed {
  border-left: 3px solid #00B42A;
}

.kpi-inner {
  position: relative;
  z-index: 1;
}

.kpi-value-wrapper {
  display: flex;
  align-items: baseline;
  gap: 8px;
  margin-bottom: 4px;
}

.kpi-value {
  font-size: 32px;
  font-weight: 700;
  color: #fff;
  line-height: 1;
}

.kpi-trend {
  display: flex;
  align-items: center;
  gap: 2px;
  font-size: 12px;
  font-weight: 500;
}

.kpi-trend svg {
  width: 14px;
  height: 14px;
}

.kpi-trend.up {
  color: #00B42A;
}

.kpi-trend.down {
  color: #F53F3F;
}

.kpi-label {
  font-size: 13px;
  color: #94A3B8;
}

.kpi-glow {
  position: absolute;
  top: -50%;
  right: -50%;
  width: 100%;
  height: 100%;
  background: radial-gradient(circle, rgba(22, 93, 255, 0.1) 0%, transparent 70%);
  pointer-events: none;
}

/* 数据卡片 */
.data-card {
  background: linear-gradient(135deg, rgba(30, 41, 59, 0.9) 0%, rgba(30, 41, 59, 0.7) 100%);
  border: 1px solid rgba(148, 163, 184, 0.1);
  border-radius: 10px;
  overflow: hidden;
  box-shadow: 0 4px 16px rgba(0, 0, 0, 0.2);
}

.card-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 12px 16px;
  border-bottom: 1px solid rgba(148, 163, 184, 0.1);
}

.card-title {
  display: flex;
  align-items: center;
  gap: 8px;
  font-size: 14px;
  font-weight: 600;
  color: #fff;
  margin: 0;
}

.card-title svg {
  width: 18px;
  height: 18px;
  color: #165DFF;
}

.card-filters {
  display: flex;
  gap: 8px;
}

.card-body {
  padding: 12px 16px;
}

/* 违规列表 */
.violation-list {
  display: flex;
  flex-direction: column;
  gap: 8px;
  max-height: 200px;
  overflow-y: auto;
}

.violation-item {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 10px 12px;
  background: rgba(15, 23, 42, 0.5);
  border-radius: 6px;
  cursor: pointer;
  transition: all 0.2s ease;
  border: 1px solid transparent;
}

.violation-item:hover {
  background: rgba(22, 93, 255, 0.1);
  border-color: rgba(22, 93, 255, 0.2);
}

.violation-item.highlighted {
  background: rgba(22, 93, 255, 0.15);
  border-color: rgba(22, 93, 255, 0.3);
}

.violation-left {
  flex-shrink: 0;
}

.violation-type-tag {
  padding: 3px 8px;
  border-radius: 4px;
  font-size: 11px;
  font-weight: 500;
  color: #fff;
}

.violation-center {
  flex: 1;
  min-width: 0;
}

.violation-location {
  font-size: 13px;
  color: #fff;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
  margin-bottom: 2px;
}

.violation-meta {
  display: flex;
  align-items: center;
  gap: 8px;
}

.violation-time {
  font-size: 11px;
  color: #64748B;
}

.violation-right {
  display: flex;
  align-items: center;
  gap: 8px;
  flex-shrink: 0;
}

.violation-status-tag {
  padding: 2px 6px;
  border-radius: 3px;
  font-size: 10px;
  font-weight: 500;
}

.violation-status-tag.pending {
  background: rgba(245, 63, 63, 0.2);
  color: #F53F3F;
}

.violation-status-tag.processing {
  background: rgba(255, 125, 0, 0.2);
  color: #FF7D00;
}

.violation-status-tag.completed {
  background: rgba(0, 180, 42, 0.2);
  color: #00B42A;
}

/* 分析区域 */
.analysis-section {
  display: flex;
  gap: 12px;
  flex-shrink: 0;
}

.type-analysis-card, .trend-analysis-card {
  flex: 1;
}

.trend-badge {
  padding: 3px 8px;
  background: rgba(0, 180, 42, 0.2);
  color: #00B42A;
  border-radius: 4px;
  font-size: 11px;
  font-weight: 500;
}

.chart-container {
  height: 140px;
}

/* 区域排名 */
.ranking-list {
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.ranking-item {
  display: flex;
  align-items: center;
  gap: 10px;
  padding: 8px 0;
  cursor: pointer;
  transition: all 0.2s ease;
}

.ranking-item:hover {
  background: rgba(22, 93, 255, 0.05);
  margin: 0 -16px;
  padding: 8px 16px;
}

.ranking-index {
  width: 22px;
  height: 22px;
  display: flex;
  align-items: center;
  justify-content: center;
  background: rgba(148, 163, 184, 0.1);
  border-radius: 4px;
  font-size: 12px;
  font-weight: 600;
  color: #94A3B8;
  flex-shrink: 0;
}

.ranking-index.top {
  background: linear-gradient(135deg, #165DFF, #0EA5E9);
  color: #fff;
}

.ranking-name {
  width: 60px;
  font-size: 13px;
  color: #fff;
  flex-shrink: 0;
}

.ranking-bar-wrapper {
  flex: 1;
}

.ranking-bar {
  height: 8px;
  background: rgba(148, 163, 184, 0.1);
  border-radius: 4px;
  overflow: hidden;
  display: flex;
}

.bar-segment {
  height: 100%;
  transition: width 0.3s ease;
}

.bar-segment.pending {
  background: #F53F3F;
}

.bar-segment.processing {
  background: #FF7D00;
}

.bar-segment.completed {
  background: #00B42A;
}

.ranking-count {
  width: 30px;
  text-align: right;
  font-size: 13px;
  font-weight: 600;
  color: #fff;
  flex-shrink: 0;
}

/* 详情弹窗 */
.detail-dialog :deep(.el-dialog) {
  background: #1E293B;
  border: 1px solid rgba(22, 93, 255, 0.2);
  border-radius: 12px;
}

.detail-dialog :deep(.el-dialog__header) {
  border-bottom: 1px solid rgba(148, 163, 184, 0.1);
  padding: 16px 20px;
}

.detail-dialog :deep(.el-dialog__title) {
  color: #fff;
  font-weight: 600;
}

.detail-dialog :deep(.el-dialog__body) {
  padding: 20px;
}

.detail-section {
  padding: 16px 0;
}

.detail-grid {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 16px;
}

.detail-item {
  display: flex;
  flex-direction: column;
  gap: 6px;
}

.detail-label {
  font-size: 12px;
  color: #64748B;
}

.detail-value {
  font-size: 14px;
  color: #fff;
}

.type-tag {
  padding: 4px 10px;
  border-radius: 4px;
  font-size: 12px;
  color: #fff;
}

.status-tag {
  padding: 4px 10px;
  border-radius: 4px;
  font-size: 12px;
}

.status-tag.pending {
  background: rgba(245, 63, 63, 0.2);
  color: #F53F3F;
}

.status-tag.processing {
  background: rgba(255, 125, 0, 0.2);
  color: #FF7D00;
}

.status-tag.completed {
  background: rgba(0, 180, 42, 0.2);
  color: #00B42A;
}

.satellite-section {
  min-height: 300px;
}

.satellite-placeholder {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  height: 300px;
  background: rgba(15, 23, 42, 0.5);
  border-radius: 8px;
  border: 1px dashed rgba(148, 163, 184, 0.2);
}

.placeholder-icon {
  width: 48px;
  height: 48px;
  color: #165DFF;
  margin-bottom: 12px;
}

.placeholder-icon svg {
  width: 100%;
  height: 100%;
}

.placeholder-text {
  font-size: 14px;
  color: #64748B;
}

/* 处置时间线 */
.process-timeline {
  padding: 16px 0;
}

.timeline-item {
  display: flex;
  gap: 16px;
  padding-bottom: 24px;
  position: relative;
}

.timeline-item:not(:last-child)::before {
  content: '';
  position: absolute;
  left: 7px;
  top: 20px;
  bottom: 0;
  width: 2px;
  background: rgba(148, 163, 184, 0.2);
}

.timeline-dot {
  width: 16px;
  height: 16px;
  border-radius: 50%;
  background: rgba(148, 163, 184, 0.3);
  flex-shrink: 0;
  position: relative;
  z-index: 1;
}

.timeline-dot.active {
  background: #FF7D00;
  box-shadow: 0 0 8px rgba(255, 125, 0, 0.5);
}

.timeline-dot.success {
  background: #00B42A;
  box-shadow: 0 0 8px rgba(0, 180, 42, 0.5);
}

.timeline-content {
  flex: 1;
}

.timeline-title {
  font-size: 14px;
  font-weight: 500;
  color: #fff;
  margin-bottom: 4px;
}

.timeline-time {
  font-size: 12px;
  color: #64748B;
}

/* 处置弹窗 */
.dispose-dialog :deep(.el-dialog) {
  background: #1E293B;
  border: 1px solid rgba(22, 93, 255, 0.2);
  border-radius: 12px;
}

.dispose-dialog :deep(.el-dialog__header) {
  border-bottom: 1px solid rgba(148, 163, 184, 0.1);
}

.dispose-dialog :deep(.el-dialog__title) {
  color: #fff;
}

.dispose-form {
  padding: 16px 0;
}

.form-item {
  margin-bottom: 16px;
}

.form-item label {
  display: block;
  font-size: 13px;
  color: #94A3B8;
  margin-bottom: 8px;
}

.form-value {
  font-size: 14px;
  color: #fff;
}

/* 滚动条样式 */
.violation-list::-webkit-scrollbar,
.right-data-area::-webkit-scrollbar {
  width: 4px;
}

.violation-list::-webkit-scrollbar-track,
.right-data-area::-webkit-scrollbar-track {
  background: rgba(148, 163, 184, 0.05);
  border-radius: 2px;
}

.violation-list::-webkit-scrollbar-thumb,
.right-data-area::-webkit-scrollbar-thumb {
  background: rgba(148, 163, 184, 0.2);
  border-radius: 2px;
}

.violation-list::-webkit-scrollbar-thumb:hover,
.right-data-area::-webkit-scrollbar-thumb:hover {
  background: rgba(148, 163, 184, 0.3);
}
</style>
