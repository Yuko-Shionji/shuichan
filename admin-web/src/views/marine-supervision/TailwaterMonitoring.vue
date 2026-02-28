<template>
  <div class="tailwater-page">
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
          刷新数据
        </el-button>
        <el-button class="action-btn warning" @click="showAlertConfig">
          <el-icon><Bell /></el-icon>
          预警设置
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
            <div class="kpi-label">水质达标率</div>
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
            <div class="kpi-label">超标排放点</div>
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
            <div class="kpi-label">预警监测点</div>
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
            <div class="kpi-label">监测点位</div>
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
            <div class="kpi-value">{{ kpiData.avgCOD }}mg/L</div>
            <div class="kpi-label">平均COD浓度</div>
          </div>
          <div class="kpi-trend positive">
            <span class="trend-icon">↓</span>
            <span>下降</span>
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
        <div class="map-card" style="width: 700px; height: 500px;">
          <div class="card-header">
            <div class="header-title">
              <span class="title-icon">🗺️</span>
              <h3>监测点分布图</h3>
            </div>
            <div class="map-controls">
              <el-select v-model="mapDisplayMode" size="small" @change="switchMapMode">
                <el-option label="水质等级" value="quality" />
                <el-option label="COD浓度" value="cod" />
                <el-option label="氨氮浓度" value="ammonia" />
                <el-option label="总磷浓度" value="phosphorus" />
              </el-select>
              <el-button-group size="small">
                <el-button @click="zoomIn">+</el-button>
                <el-button @click="zoomOut">-</el-button>
                <el-button @click="resetMapView">重置</el-button>
              </el-button-group>
            </div>
          </div>
          <div class="card-body" >
            <div class="map-wrapper" style="width: 650px; height: 500px;">
              <!-- 天地图容器 -->
              <div id="tailwater-tianditu-map" class="tianditu-map-container" style="width: 100%; height: 100%; border: 1px solid #ccc; position: absolute; top: 0; left: 0; z-index: 1;">
                <div style="text-align: center; padding: 20px; color: #666;">
                  天地图加载中...
                </div>
              </div>
              
              <!-- 原有监测点地图容器（覆盖在天地图上） -->
              <div class="monitor-map" style="position: absolute; top: 0; left: 0; width: 100%; height: 100%; z-index: 2;">
                <div class="map-grid">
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
                </div>
                
                <div class="map-overlay">
                  <div class="overlay-item" v-for="device in monitoringDevices" :key="device.id" 
                       :style="{ left: device.x + '%', top: device.y + '%' }">
                    <div class="device-marker" :class="device.type" @click="showDeviceDetail(device)">
                      <span class="device-icon">{{ getDeviceIcon(device.type) }}</span>
                    </div>
                  </div>
                  
                  <!-- 清理船显示 -->
                  <div class="overlay-item" v-for="ship in cleanupShips" :key="ship.id" 
                       :style="{ left: ship.x + '%', top: ship.y + '%' }">
                    <div class="ship-marker" :class="getShipStatusClass(ship.status)" @click="handleShipClick(ship)">
                      <span class="ship-icon">🚢</span>
                    </div>
                    <div class="ship-label">{{ ship.name }}</div>
                  </div>
                </div>
              </div>
              
              <div class="map-legend">
                <div class="legend-title">水质等级</div>
                <div class="legend-bar">
                  <div class="bar-segment excellent"></div>
                  <div class="bar-segment good"></div>
                  <div class="bar-segment moderate"></div>
                  <div class="bar-segment poor"></div>
                  <div class="bar-segment bad"></div>
                </div>
                <div class="legend-labels">
                  <span>优(Ⅰ类)</span>
                  <span>良(Ⅱ类)</span>
                  <span>中(Ⅲ类)</span>
                  <span>差(Ⅳ类)</span>
                  <span>劣(Ⅴ类)</span>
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
              <h3>空-水-岸协同监测</h3>
            </div>
            <div class="layer-switches">
              <el-checkbox v-model="showAirLayer" @change="toggleLayer('air')">空域</el-checkbox>
              <el-checkbox v-model="showWaterLayer" @change="toggleLayer('water')">水域</el-checkbox>
              <el-checkbox v-model="showShoreLayer" @change="toggleLayer('shore')">岸线</el-checkbox>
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
                    <div class="item-label">{{ item.label }}</div>
                    <div class="item-value" :class="item.status">{{ item.value }}</div>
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
                    <div class="item-label">{{ item.label }}</div>
                    <div class="item-value" :class="item.status">{{ item.value }}</div>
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
        <div class="radar-chart-card">
          <div class="card-header">
            <div class="header-title">
              <span class="title-icon">📊</span>
              <h3>多参数仪表盘</h3>
            </div>
            <el-select v-model="selectedPoint" size="small" style="width: 140px;" @change="updateRadarChart">
              <el-option v-for="point in monitorPoints" :key="point.id" :label="point.name" :value="point.id" />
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
                    <span class="separator">/</span>
                    <span class="standard">{{ param.standard }}</span>
                  </span>
                </div>
                <div class="param-progress">
                  <div class="progress-fill" :style="{ width: param.percent + '%' }" :class="param.status"></div>
                  <div class="progress-limit" :style="{ left: '100%' }"></div>
                </div>
                <div class="param-status" :class="param.status">{{ param.statusText }}</div>
              </div>
            </div>
          </div>
        </div>

        <div class="trend-chart-card">
          <div class="card-header">
            <div class="header-title">
              <span class="title-icon">📈</span>
              <h3>COD浓度变化趋势</h3>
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
                <span class="legend-line actual"></span>
                <span>实测值</span>
              </div>
              <div class="legend-item">
                <span class="legend-line standard"></span>
                <span>标准值</span>
              </div>
              <div class="legend-item">
                <span class="legend-area exceed"></span>
                <span>超标区域</span>
              </div>
            </div>
          </div>
        </div>

        <div class="warning-list-card">
          <div class="card-header">
            <div class="header-title">
              <span class="title-icon">⚠️</span>
              <h3>超标预警列表</h3>
              <span class="record-count">共{{ warningList.length }}条</span>
            </div>
            <div class="header-actions">
              <el-button type="primary" size="small" @click="goToWarningCenter">
                <el-icon><Link /></el-icon>
                智能预警中心
              </el-button>
            </div>
          </div>
          <div class="card-body">
            <div class="warning-list">
              <div 
                class="warning-item" 
                v-for="item in warningList" 
                :key="item.id"
                :class="item.level"
                @click="handleWarningClick(item)">
                <div class="warning-status-bar" :class="item.level"></div>
                <div class="warning-content">
                  <div class="warning-header">
                    <div class="warning-title">{{ item.location }}</div>
                    <el-tag :type="getWarningTagType(item.level)" size="small" effect="dark">
                      {{ getWarningLevelText(item.level) }}
                    </el-tag>
                  </div>
                  <div class="warning-detail">
                    <span class="param-name">{{ item.parameter }}</span>
                    <span class="param-value danger">{{ item.actualValue }}</span>
                    <span class="param-limit">标准: {{ item.standardValue }}</span>
                    <span class="exceed-rate">超标 +{{ item.exceedRate }}%</span>
                  </div>
                  <div class="warning-time">{{ item.time }}</div>
                  <div class="warning-actions">
                    <el-button type="primary" size="small" @click.stop="goToDispose(item)">
                      <el-icon><Position /></el-icon>
                      去处置
                    </el-button>
                    <el-button type="success" size="small" @click.stop="reportToEnv(item)">
                      <el-icon><Upload /></el-icon>
                      一键上报
                    </el-button>
                    <el-button type="warning" size="small" @click.stop="traceSource(item)">
                      <el-icon><Search /></el-icon>
                      溯源分析
                    </el-button>
                  </div>
                </div>
              </div>
            </div>
          </div>
        </div>
        
        <!-- 碳足迹监测模块 -->
        <div class="carbon-footprint-card">
          <div class="card-header">
            <div class="header-title">
              <span class="title-icon">🌱</span>
              <h3>碳足迹监测</h3>
            </div>
            <el-tag type="success" size="small">实时监测</el-tag>
          </div>
          <div class="card-body">
            <div class="carbon-overview">
              <div class="carbon-main-stat">
                <div class="stat-value">{{ carbonFootprintData.totalEmission }}</div>
                <div class="stat-unit">tCO₂/月</div>
                <div class="stat-label">尾水处理碳排放</div>
              </div>
              <div class="carbon-sub-stats">
                <div class="sub-stat">
                  <span class="sub-value">{{ carbonFootprintData.treatmentEmission }}</span>
                  <span class="sub-label">处理过程排放</span>
                </div>
                <div class="sub-stat">
                  <span class="sub-value">{{ carbonFootprintData.energyEmission }}</span>
                  <span class="sub-label">能耗排放</span>
                </div>
                <div class="sub-stat highlight">
                  <span class="sub-value positive">-{{ carbonFootprintData.reductionRate }}%</span>
                  <span class="sub-label">减排率</span>
                </div>
              </div>
            </div>
            <div class="carbon-chart-section">
              <div class="chart-title">月度碳排放趋势</div>
              <div ref="carbonChartRef" class="carbon-chart"></div>
            </div>
            <div class="carbon-suggestions">
              <div class="suggestion-title">💡 碳减排建议</div>
              <div class="suggestion-list">
                <div class="suggestion-item" v-for="(item, index) in carbonReductionSuggestions" :key="index">
                  <span class="suggestion-icon">{{ item.icon }}</span>
                  <div class="suggestion-content">
                    <div class="suggestion-name">{{ item.name }}</div>
                    <div class="suggestion-effect">预计减排: {{ item.effect }}</div>
                  </div>
                </div>
              </div>
            </div>
          </div>
        </div>
        
        <!-- 智能处理建议模块 -->
        <div class="smart-treatment-card">
          <div class="card-header">
            <div class="header-title">
              <span class="title-icon">🤖</span>
              <h3>智能处理建议</h3>
            </div>
            <el-tag type="warning" size="small" v-if="activeWarnings.length > 0">
              {{ activeWarnings.length }}项待处理
            </el-tag>
          </div>
          <div class="card-body">
            <div class="treatment-alert" v-if="activeWarnings.length > 0">
              <div class="alert-header">
                <span class="alert-icon">⚠️</span>
                <span class="alert-text">检测到超标排放，智能处理系统已生成处置方案</span>
              </div>
            </div>
            <div class="treatment-plans">
              <div class="plan-item" v-for="plan in treatmentPlans" :key="plan.id" :class="plan.priority">
                <div class="plan-header">
                  <div class="plan-title">{{ plan.title }}</div>
                  <el-tag :type="plan.priority === 'high' ? 'danger' : 'warning'" size="small">
                    {{ plan.priority === 'high' ? '紧急' : '一般' }}
                  </el-tag>
                </div>
                <div class="plan-target">
                  <span class="target-label">目标点位:</span>
                  <span class="target-value">{{ plan.target }}</span>
                </div>
                <div class="plan-params">
                  <span class="param-label">超标参数:</span>
                  <span class="param-value danger">{{ plan.parameter }}</span>
                  <span class="actual-value">实测: {{ plan.actualValue }}</span>
                </div>
                <div class="plan-steps">
                  <div class="steps-title">处理步骤:</div>
                  <div class="step-list">
                    <div class="step-item" v-for="(step, index) in plan.steps" :key="index">
                      <span class="step-number">{{ index + 1 }}</span>
                      <span class="step-text">{{ step }}</span>
                    </div>
                  </div>
                </div>
                <div class="plan-effect">
                  <span class="effect-label">预期效果:</span>
                  <span class="effect-value">{{ plan.expectedEffect }}</span>
                </div>
                <div class="plan-actions">
                  <el-button type="primary" size="small" @click="executePlan(plan)">
                    <el-icon><VideoPlay /></el-icon>
                    执行方案
                  </el-button>
                  <el-button size="small" @click="editPlan(plan)">
                    <el-icon><Edit /></el-icon>
                    编辑
                  </el-button>
                </div>
              </div>
            </div>
          </div>
        </div>
        
        <!-- 处理效果监测模块 -->
        <div class="treatment-effect-card">
          <div class="card-header">
            <div class="header-title">
              <span class="title-icon">📊</span>
              <h3>处理效果监测</h3>
            </div>
            <el-select v-model="effectMonitorPoint" size="small" style="width: 140px;" @change="updateEffectChart">
              <el-option v-for="point in monitorPoints" :key="point.id" :label="point.name" :value="point.id" />
            </el-select>
          </div>
          <div class="card-body">
            <div class="effect-summary">
              <div class="summary-item success">
                <span class="summary-value">{{ treatmentEffectData.successRate }}%</span>
                <span class="summary-label">处理达标率</span>
              </div>
              <div class="summary-item">
                <span class="summary-value">{{ treatmentEffectData.avgTime }}h</span>
                <span class="summary-label">平均处理时长</span>
              </div>
              <div class="summary-item">
                <span class="summary-value">{{ treatmentEffectData.todayCount }}次</span>
                <span class="summary-label">今日处理次数</span>
              </div>
            </div>
            <div class="effect-chart-section">
              <div class="chart-title">处理前后水质对比</div>
              <div ref="effectChartRef" class="effect-chart"></div>
            </div>
            <div class="effect-timeline">
              <div class="timeline-title">处理过程追踪</div>
              <div class="timeline-list">
                <div class="timeline-item" v-for="(item, index) in treatmentTimeline" :key="index" :class="item.status">
                  <div class="timeline-dot"></div>
                  <div class="timeline-content">
                    <div class="timeline-time">{{ item.time }}</div>
                    <div class="timeline-desc">{{ item.description }}</div>
                    <div class="timeline-value" v-if="item.value">
                      <span class="value-label">{{ item.param }}:</span>
                      <span class="value-num" :class="item.status">{{ item.value }}</span>
                    </div>
                  </div>
                </div>
              </div>
            </div>
          </div>
        </div>
      </div>
    </div>

    <div class="source-analysis-section">
      <div class="section-header">
        <div class="header-title">
          <span class="title-icon">🔍</span>
          <h3>溯源分析</h3>
        </div>
        <el-button type="primary" size="small" @click="startSourceAnalysis">
          <el-icon><Aim /></el-icon>
          开始溯源
        </el-button>
      </div>
      <div class="analysis-content">
        <div class="analysis-map">
          <div class="analysis-header">
            <span class="analysis-title">超标排放源头定位</span>
            <span class="analysis-time">分析时间: {{ analysisTime }}</span>
          </div>
          <div class="source-map">
            <div class="source-point" v-for="source in sourcePoints" :key="source.id"
                 :style="{ left: source.x + '%', top: source.y + '%' }"
                 :class="source.type">
              <div class="source-marker">
                <span class="marker-icon">{{ getSourceIcon(source.type) }}</span>
              </div>
              <div class="source-label">{{ source.name }}</div>
            </div>
            <div class="flow-line" v-for="flow in flowLines" :key="flow.id"
                 :style="getFlowLineStyle(flow)"></div>
          </div>
        </div>
        <div class="analysis-result">
          <div class="result-header">溯源结果</div>
          <div class="result-list">
            <div class="result-item" v-for="(result, index) in sourceResults" :key="index">
              <div class="result-number">{{ index + 1 }}</div>
              <div class="result-content">
                <div class="result-title">{{ result.title }}</div>
                <div class="result-desc">{{ result.description }}</div>
                <div class="result-evidence">
                  <span class="evidence-label">证据来源:</span>
                  <span class="evidence-value">{{ result.evidence }}</span>
                </div>
              </div>
            </div>
          </div>
        </div>
      </div>
    </div>

    <div class="param-config-section">
      <div class="config-header">
        <div class="header-title">
          <span class="title-icon">⚙️</span>
          <h3>监测参数设置</h3>
        </div>
        <el-button type="primary" size="small" @click="saveParamConfig">
          <el-icon><Check /></el-icon>
          保存配置
        </el-button>
      </div>
      <div class="config-grid">
        <div class="param-config" v-for="config in paramConfigs" :key="config.id">
          <div class="config-header-inner">
            <span class="config-icon">{{ config.icon }}</span>
            <span class="config-name">{{ config.name }}</span>
          </div>
          <div class="config-inputs">
            <div class="input-row">
              <label>标准值</label>
              <div class="input-with-unit">
                <el-slider v-model="config.standard" :min="0" :max="config.maxValue" :step="config.step" />
                <el-input-number v-model="config.standard" :min="0" :max="config.maxValue" :step="config.step" size="small" />
                <span class="unit">{{ config.unit }}</span>
              </div>
            </div>
            <div class="input-row">
              <label>预警阈值</label>
              <div class="input-with-unit">
                <el-slider v-model="config.warningThreshold" :min="0" :max="config.maxValue" :step="config.step" />
                <el-input-number v-model="config.warningThreshold" :min="0" :max="config.maxValue" :step="config.step" size="small" />
                <span class="unit">{{ config.unit }}</span>
              </div>
            </div>
          </div>
        </div>
      </div>
    </div>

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

// 天地图相关
let fenbuMap = null
let fenbuMapConfig = {
  containerId: 'tailwater-tianditu-map',
  center: { lon: 113.2644, lat: 23.1291 }, // 广州中心
  zoom: 10,
  minZoom: 10, // 固定缩放级别
  maxZoom: 10, // 固定缩放级别
  draggable: false, // 禁止拖动
  scrollWheelZoom: false, // 禁止滚轮缩放
  doubleClickZoom: false, // 禁止双击缩放
  keyboard: false // 禁止键盘操作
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
      fenbuMapConfig.tk = config.tianditu.tk
      console.log('尾水监测天地图API密钥加载成功')
    } else {
      throw new Error('配置文件中未找到天地图API密钥')
    }
  } catch (error) {
    console.error('加载尾水监测天地图配置失败:', error)
  }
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

// 初始化天地图
const initFenbuMap = async () => {
  try {
    console.log('开始初始化尾水监测天地图...')
    
    // 先加载天地图配置
    await loadTiandituConfig()
    
    // 确保地图容器存在
    const mapContainer = document.getElementById('tailwater-tianditu-map')
    if (!mapContainer) {
      throw new Error('地图容器不存在')
    }
    
    // 创建FenbuMap实例
    fenbuMap = new FenbuMap(fenbuMapConfig)
    await fenbuMap.init()
    
    console.log('尾水监测天地图初始化成功')
    
    // 隐藏加载提示
    const loadingText = mapContainer.querySelector('div')
    if (loadingText) {
      loadingText.style.display = 'none'
    }
    
    // 确保原有地图始终显示（覆盖在天地图上）
    const originalMap = document.querySelector('.monitor-map')
    if (originalMap) {
      originalMap.style.display = 'block'
      originalMap.style.pointerEvents = 'auto' // 确保可以交互
    }
    
    ElMessage.success('地图初始化成功')
  } catch (error) {
    console.error('尾水监测天地图初始化失败:', error)
    ElMessage.error('天地图初始化失败，仅显示原有地图')
    
    // 显示原有地图
    const originalMap = document.querySelector('.monitor-map')
    if (originalMap) {
      originalMap.style.display = 'block'
      originalMap.style.pointerEvents = 'auto'
    }
    
    // 隐藏天地图容器
    const tiandituMap = document.getElementById('tailwater-tianditu-map')
    if (tiandituMap) {
      tiandituMap.style.display = 'none'
    }
  }
}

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
      
      // 将地理坐标转换为屏幕坐标（广州地区大致范围）
      const lon = coordinates[0]
      const lat = coordinates[1]
      
      // 广州地区大致范围：经度112-115，纬度22-24
      const x = ((lon - 112) / (115 - 112)) * 80 + 10 // 10-90%范围
      const y = ((lat - 22) / (24 - 22)) * 80 + 10    // 10-90%范围
      
      monitorPoints.push({
        id: properties.id,
        name: properties.name,
        base: properties.base,
        quality: properties.quality,
        cod: properties.cod,
        ammonia: properties.ammonia,
        phosphorus: properties.phosphorus,
        ph: properties.ph,
        x: Math.max(5, Math.min(95, x)), // 限制在5-95%范围内
        y: Math.max(5, Math.min(95, y)), // 限制在5-95%范围内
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

const monitoringDevices = reactive([
  { id: 1, type: 'drone', x: 20, y: 30, name: '无人机-01' },
  { id: 2, type: 'ship', x: 50, y: 45, name: '无人船-01' },
  { id: 3, type: 'sensor', x: 70, y: 60, name: '岸基传感器-01' },
  { id: 4, type: 'drone', x: 80, y: 25, name: '无人机-02' },
  { id: 5, type: 'ship', x: 35, y: 65, name: '无人船-02' }
])

const cleanupShips = reactive([])
const pollutionDensity = reactive([])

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
      
      // 使用真实的地理坐标
      const lon = coordinates[0]
      const lat = coordinates[1]
      
      // 将地理坐标转换为屏幕坐标（广州地区大致范围）
      // 广州地区大致范围：经度112-115，纬度22-24
      const x = ((lon - 112) / (115 - 112)) * 80 + 10 // 10-90%范围
      const y = ((lat - 22) / (24 - 22)) * 80 + 10    // 10-90%范围
      
      cleanupShips.push({
        id: properties.id,
        name: properties.name,
        status: properties.status,
        capacity: properties.capacity,
        efficiency: properties.efficiency,
        completedTasks: properties.completedTasks,
        currentLocation: properties.currentLocation,
        x: Math.max(5, Math.min(95, x)), // 限制在5-95%范围内
        y: Math.max(5, Math.min(95, y)), // 限制在5-95%范围内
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
    
    // 清空原有数据
    pollutionDensity.splice(0, pollutionDensity.length)
    
    // 转换GeoJSON features为污染密度数据
    geojsonData.features.forEach(feature => {
      const properties = feature.properties
      const coordinates = feature.geometry.coordinates
      
      // 使用真实的地理坐标
      const lon = coordinates[0]
      const lat = coordinates[1]
      
      // 将地理坐标转换为屏幕坐标（广州地区大致范围）
      // 广州地区大致范围：经度112-115，纬度22-24
      const x = ((lon - 112) / (115 - 112)) * 80 + 10 // 10-90%范围
      const y = ((lat - 22) / (24 - 22)) * 80 + 10    // 10-90%范围
      
      // 根据密度设置区域大小
      const size = properties.density * 12 + 25 // 密度越大，区域越大
      
      pollutionDensity.push({
        id: properties.id,
        location: properties.location,
        density: properties.density,
        type: properties.type,
        area: properties.area,
        pollutionLevel: properties.pollutionLevel,
        x: Math.max(5, Math.min(95, x)), // 限制在5-95%范围内
        y: Math.max(5, Math.min(95, y)), // 限制在5-95%范围内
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

const effectMonitorPoint = ref(1)

const carbonFootprintData = reactive({
  totalEmission: 45.8,
  treatmentEmission: 28.5,
  energyEmission: 19.3,
  reductionRate: 15.2,
  monthlyData: [42.1, 44.5, 45.8, 43.2, 41.5, 40.2]
})

const carbonReductionSuggestions = reactive([
  { icon: '☀️', name: '安装光伏发电系统', effect: '8.5tCO₂/月' },
  { icon: '🌿', name: '生态湿地处理', effect: '5.2tCO₂/月' },
  { icon: '⚡', name: '节能增氧设备', effect: '3.8tCO₂/月' },
  { icon: '🔄', name: '循环水系统改造', effect: '4.2tCO₂/月' }
])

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

const treatmentTimeline = reactive([
  { time: '14:30', description: '检测到COD超标', status: 'warning', param: 'COD', value: '28.5 mg/L' },
  { time: '14:35', description: '启动活性炭过滤装置', status: 'processing' },
  { time: '14:50', description: '投放COD去除剂', status: 'processing' },
  { time: '16:30', description: '复检水质', status: 'success', param: 'COD', value: '15.2 mg/L' },
  { time: '16:35', description: '处理完成', status: 'success' }
])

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

const getWarningTagType = (level) => {
  const types = { danger: 'danger', warning: 'warning' }
  return types[level] || 'info'
}

const getWarningLevelText = (level) => {
  const texts = { danger: '严重超标', warning: '轻度超标' }
  return texts[level] || '预警'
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

const editPlan = (plan) => {
  ElMessage.info(`编辑处理方案: ${plan.title}`)
}

const updateEffectChart = () => {
  initEffectChart()
}

const initCarbonChart = () => {
  if (!carbonChartRef.value) return
  
  if (carbonChart) carbonChart.dispose()
  carbonChart = echarts.init(carbonChartRef.value)
  
  const months = ['1月', '2月', '3月', '4月', '5月', '6月']
  const option = {
    tooltip: { trigger: 'axis' },
    grid: { left: '3%', right: '4%', bottom: '3%' },
    xAxis: {
      type: 'category',
      data: months
    },
    yAxis: {
      type: 'value',
      name: '碳排放(tCO₂)'
    },
    series: [
      {
        name: '处理过程排放',
        type: 'bar',
        data: carbonFootprintData.monthlyData,
        itemStyle: { color: '#409eff' },
        areaStyle: { color: 'rgba(64, 158, 255, 0.3)' }
      },
      {
        name: '能耗排放',
        type: 'line',
        data: [12.5, 13.2, 14.2, 13.5, 12.8, 11.5, 10.2],
        itemStyle: { color: '#67c23a' },
        areaStyle: { color: 'rgba(103, 194, 58, 0.2)' }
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
    legend: { data: params },
    xAxis: { type: 'category', data: params },
    yAxis: { type: 'value', name: '浓度(mg/L)' },
    series: [
      {
        name: '处理前',
        type: 'bar',
        data: beforeValues,
        itemStyle: { color: '#f56c6c' }
      },
      {
        name: '处理后',
        type: 'bar',
        data: afterValues,
        itemStyle: { color: '#67c23a' }
      }
    ]
  }
  
  effectChart.setOption(option)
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
const switchMapMode = () => ElMessage.success(`已切换至${mapDisplayMode.value === 'quality' ? '水质等级' : mapDisplayMode.value === 'cod' ? 'COD浓度' : mapDisplayMode.value === 'ammonia' ? '氨氮浓度' : '总磷浓度'}视图`)
const zoomIn = () => ElMessage.info('地图放大')
const zoomOut = () => ElMessage.info('地图缩小')
const resetMapView = () => ElMessage.info('地图视图已重置')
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

// 清理船点击事件
const handleShipClick = (ship) => {
  ElMessage.info(`查看清理船: ${ship.name}`)
  console.log('清理船详情:', ship)
}

// 获取清理船状态对应的CSS类
const getShipStatusClass = (status) => {
  const classes = {
    working: 'ship-working',
    idle: 'ship-idle', 
    offline: 'ship-offline'
  }
  return classes[status] || 'ship-idle'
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
    tooltip: {
      trigger: 'axis',
      backgroundColor: 'rgba(0, 0, 0, 0.8)',
      borderColor: '#333',
      textStyle: { color: '#fff' }
    },
    grid: {
      left: '3%', right: '4%', bottom: '15%', top: '10%',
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
      name: 'COD (mg/L)',
      nameTextStyle: { color: '#8a8a9a' },
      axisLine: { lineStyle: { color: '#3a3a4a' } },
      axisLabel: { color: '#8a8a9a' },
      splitLine: { lineStyle: { color: '#2a2a3a' } }
    },
    series: [
      {
        name: '实测值',
        type: 'line',
        data: actualValues,
        lineStyle: { color: '#f56c6c', width: 3 },
        areaStyle: {
          color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
            { offset: 0, color: 'rgba(245, 108, 108, 0.3)' },
            { offset: 1, color: 'rgba(245, 108, 108, 0.05)' }
          ])
        },
        itemStyle: { color: '#f56c6c' },
        markArea: {
          silent: true,
          data: [[
            { yAxis: 20, name: '超标区' },
            { yAxis: 35 }
          ]],
          itemStyle: { color: 'rgba(245, 108, 108, 0.15)' }
        }
      },
      {
        name: '标准值',
        type: 'line',
        data: standardValues,
        lineStyle: { color: '#409eff', width: 2, type: 'dashed' },
        itemStyle: { color: '#409eff' }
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
      axisLabel: { color: '#8a8a9a' }
    },
    yAxis: [
      { type: 'value', name: 'COD(mg/L)', nameTextStyle: { color: '#8a8a9a' }, axisLine: { lineStyle: { color: '#3a3a4a' } }, axisLabel: { color: '#8a8a9a' }, splitLine: { lineStyle: { color: '#2a2a3a' } } },
      { type: 'value', name: '氨氮(mg/L)', nameTextStyle: { color: '#8a8a9a' }, axisLine: { lineStyle: { color: '#3a3a4a' } }, axisLabel: { color: '#8a8a9a' }, splitLine: { show: false } }
    ],
    series: [
      { name: 'COD', type: 'line', data: codData, lineStyle: { color: '#f56c6c' }, itemStyle: { color: '#f56c6c' } },
      { name: '氨氮', type: 'line', yAxisIndex: 1, data: ammoniaData, lineStyle: { color: '#409eff' }, itemStyle: { color: '#409eff' } }
    ]
  }
  
  historyChart.setOption(option)
}

watch(trendPeriod, () => {
  initTrendChart()
})

let timer
onMounted(() => {
  updateTime()
  timer = setInterval(updateTime, 5000)
  nextTick(async () => {
    // 加载监测点数据
    await loadMonitorPointsFromGeoJSON()
    // 加载清理船数据
    await loadCleanupShipsFromGeoJSON()
    // 加载污染密度数据
    await loadPollutionDensityFromGeoJSON()
    
    initRadarChart()
    initTrendChart()
    initCarbonChart()
    initEffectChart()
    // 初始化天地图
    await initFenbuMap()
  })
})

onUnmounted(() => {
  if (timer) clearInterval(timer)
  if (radarChart) radarChart.dispose()
  if (trendChart) trendChart.dispose()
  if (historyChart) historyChart.dispose()
  if (carbonChart) carbonChart.dispose()
  if (effectChart) effectChart.dispose()
  // 销毁天地图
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
  padding: 20px;
  color: #e0e6ed;
  overflow: auto;
}

.page-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
  padding: 20px 25px;
  background: linear-gradient(135deg, rgba(26, 42, 74, 0.9) 0%, rgba(13, 31, 60, 0.95) 100%);
  border-radius: 16px;
  border: 1px solid rgba(64, 158, 255, 0.2);
  box-shadow: 0 4px 20px rgba(0, 0, 0, 0.3);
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
  font-size: 26px;
  font-weight: 700;
  color: #fff;
  display: flex;
  align-items: center;
  gap: 12px;
  margin: 0;
}

.title-icon {
  font-size: 28px;
}

.page-subtitle {
  font-size: 13px;
  color: #8a9bb5;
  margin: 0;
}

.header-stats {
  display: flex;
  align-items: center;
  gap: 20px;
}

.stat-item {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 4px;
}

.stat-value {
  font-size: 15px;
  font-weight: 600;
  color: #fff;
}

.stat-value.online {
  color: #67c23a;
}

.stat-label {
  font-size: 12px;
  color: #8a9bb5;
}

.stat-divider {
  width: 1px;
  height: 40px;
  background: linear-gradient(180deg, transparent, rgba(64, 158, 255, 0.3), transparent);
}

.header-right {
  display: flex;
  gap: 12px;
}

.action-btn {
  background: linear-gradient(135deg, rgba(64, 158, 255, 0.15) 0%, rgba(64, 158, 255, 0.05) 100%);
  border: 1px solid rgba(64, 158, 255, 0.3);
  color: #409eff;
  padding: 10px 20px;
  border-radius: 8px;
  font-weight: 500;
  transition: all 0.3s ease;
}

.action-btn:hover {
  background: linear-gradient(135deg, rgba(64, 158, 255, 0.25) 0%, rgba(64, 158, 255, 0.15) 100%);
  border-color: rgba(64, 158, 255, 0.5);
  transform: translateY(-2px);
}

.action-btn.warning {
  background: linear-gradient(135deg, rgba(230, 162, 60, 0.15) 0%, rgba(230, 162, 60, 0.05) 100%);
  border-color: rgba(230, 162, 60, 0.3);
  color: #e6a23c;
}

.action-btn.warning:hover {
  background: linear-gradient(135deg, rgba(230, 162, 60, 0.25) 0%, rgba(230, 162, 60, 0.15) 100%);
  border-color: rgba(230, 162, 60, 0.5);
}

.action-btn.primary {
  background: linear-gradient(135deg, #409eff 0%, #337ecc 100%);
  border-color: #409eff;
  color: #fff;
}

.action-btn.primary:hover {
  background: linear-gradient(135deg, #66b1ff 0%, #409eff 100%);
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
  background: linear-gradient(135deg, rgba(26, 42, 74, 0.8) 0%, rgba(13, 31, 60, 0.9) 100%);
  border-radius: 12px;
  border: 1px solid rgba(64, 158, 255, 0.15);
  overflow: hidden;
  transition: all 0.3s ease;
}

.kpi-card:hover {
  transform: translateY(-4px);
  border-color: rgba(64, 158, 255, 0.3);
  box-shadow: 0 8px 25px rgba(0, 0, 0, 0.3);
}

.kpi-glow {
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  height: 3px;
  background: linear-gradient(90deg, transparent, rgba(64, 158, 255, 0.5), transparent);
}

.kpi-card.success .kpi-glow {
  background: linear-gradient(90deg, transparent, rgba(103, 194, 58, 0.5), transparent);
}

.kpi-card.danger .kpi-glow {
  background: linear-gradient(90deg, transparent, rgba(245, 108, 108, 0.5), transparent);
}

.kpi-card.warning .kpi-glow {
  background: linear-gradient(90deg, transparent, rgba(230, 162, 60, 0.5), transparent);
}

.kpi-card.highlight .kpi-glow {
  background: linear-gradient(90deg, transparent, rgba(144, 147, 153, 0.5), transparent);
}

.kpi-icon {
  width: 40px;
  height: 40px;
  border-radius: 10px;
  background: rgba(64, 158, 255, 0.15);
  display: flex;
  align-items: center;
  justify-content: center;
  margin-bottom: 12px;
}

.kpi-icon svg {
  width: 22px;
  height: 22px;
  color: #409eff;
}

.kpi-card.success .kpi-icon {
  background: rgba(103, 194, 58, 0.15);
}

.kpi-card.success .kpi-icon svg {
  color: #67c23a;
}

.kpi-card.danger .kpi-icon {
  background: rgba(245, 108, 108, 0.15);
}

.kpi-card.danger .kpi-icon svg {
  color: #f56c6c;
}

.kpi-card.warning .kpi-icon {
  background: rgba(230, 162, 60, 0.15);
}

.kpi-card.warning .kpi-icon svg {
  color: #e6a23c;
}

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
  font-size: 13px;
  color: #8a9bb5;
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

.main-content {
  display: grid;
  grid-template-columns: 1fr 400px;
  gap: 20px;
  margin-bottom: 20px;
}

.left-section {
  display: flex;
  flex-direction: column;
  gap: 20px;
}

.right-section {
  display: flex;
  flex-direction: column;
  gap: 20px;
}

.map-card,
.multi-source-card,
.radar-chart-card,
.trend-chart-card,
.warning-list-card {
  background: linear-gradient(135deg, rgba(26, 42, 74, 0.8) 0%, rgba(13, 31, 60, 0.9) 100%);
  border-radius: 12px;
  border: 1px solid rgba(64, 158, 255, 0.15);
  overflow: hidden;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 16px 20px;
  border-bottom: 1px solid rgba(64, 158, 255, 0.1);
  background: rgba(0, 0, 0, 0.2);
}

.header-title {
  display: flex;
  align-items: center;
  gap: 10px;
}

.header-title .title-icon {
  font-size: 18px;
}

.header-title h3 {
  margin: 0;
  font-size: 16px;
  font-weight: 600;
  color: #fff;
}

.card-body {
  padding: 20px;
}

.map-wrapper {
  position: relative;
}

.monitor-map {
  height: 100%;
  background: transparent; /* 设置为透明，显示下方的天地图 */
  border-radius: 8px;
  position: absolute;
  top: 0;
  left: 0;
  width: 100%;
  z-index: 2;
  overflow: hidden;
}

.map-grid {
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background-image: 
    linear-gradient(rgba(64, 158, 255, 0.05) 1px, transparent 1px),
    linear-gradient(90deg, rgba(64, 158, 255, 0.05) 1px, transparent 1px);
  background-size: 50px 50px;
}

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
}

.monitor-point.excellent {
  background: radial-gradient(circle, rgba(103, 194, 58, 0.8) 0%, rgba(103, 194, 58, 0.3) 70%, transparent 100%);
  border: 2px solid #67c23a;
}

.monitor-point.good {
  background: radial-gradient(circle, rgba(64, 158, 255, 0.8) 0%, rgba(64, 158, 255, 0.3) 70%, transparent 100%);
  border: 2px solid #409eff;
}

.monitor-point.moderate {
  background: radial-gradient(circle, rgba(230, 162, 60, 0.8) 0%, rgba(230, 162, 60, 0.3) 70%, transparent 100%);
  border: 2px solid #e6a23c;
}

.monitor-point.poor {
  background: radial-gradient(circle, rgba(245, 108, 108, 0.8) 0%, rgba(245, 108, 108, 0.3) 70%, transparent 100%);
  border: 2px solid #f56c6c;
}

.monitor-point.bad {
  background: radial-gradient(circle, rgba(245, 108, 108, 1) 0%, rgba(245, 108, 108, 0.5) 70%, transparent 100%);
  border: 2px solid #f56c6c;
  animation: pulse 2s infinite;
}

@keyframes pulse {
  0%, 100% { transform: scale(1); opacity: 1; }
  50% { transform: scale(1.1); opacity: 0.8; }
}

.point-inner {
  background: rgba(0, 0, 0, 0.6);
  border-radius: 50%;
  width: 28px;
  height: 28px;
  display: flex;
  align-items: center;
  justify-content: center;
}

.point-value {
  font-size: 11px;
  font-weight: 600;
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
  background: rgba(245, 108, 108, 0.3);
  animation: point-pulse 2s infinite;
}

@keyframes point-pulse {
  0% { transform: translate(-50%, -50%) scale(1); opacity: 0.6; }
  100% { transform: translate(-50%, -50%) scale(2); opacity: 0; }
}

.monitor-point:hover {
  transform: scale(1.2);
  z-index: 20;
}

.map-overlay {
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  pointer-events: none;
}

.overlay-item {
  position: absolute;
  pointer-events: auto;
}

.device-marker {
  width: 32px;
  height: 32px;
  border-radius: 8px;
  background: rgba(0, 0, 0, 0.7);
  border: 1px solid rgba(64, 158, 255, 0.3);
  display: flex;
  align-items: center;
  justify-content: center;
  cursor: pointer;
  transition: all 0.3s ease;
}

.device-marker:hover {
  background: rgba(64, 158, 255, 0.3);
  transform: scale(1.1);
}

.device-icon {
  font-size: 16px;
}

.map-legend {
  position: absolute;
  bottom: 15px;
  left: 15px;
  background: rgba(0, 0, 0, 0.8);
  padding: 12px 16px;
  border-radius: 8px;
  border: 1px solid rgba(64, 158, 255, 0.2);
}

.legend-title {
  font-size: 12px;
  color: #8a9bb5;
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

.bar-segment.excellent { background: #67c23a; }
.bar-segment.good { background: #409eff; }
.bar-segment.moderate { background: #e6a23c; }
.bar-segment.poor { background: #f56c6c; }
.bar-segment.bad { background: #c45656; }

.legend-labels {
  display: flex;
  justify-content: space-between;
  font-size: 10px;
  color: #8a9bb5;
}

.map-toolbar {
  position: absolute;
  top: 15px;
  right: 15px;
}

.map-controls {
  display: flex;
  gap: 10px;
  align-items: center;
}

.multi-source-card .card-body {
  padding: 15px;
}

.source-grid {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 15px;
}

.source-section {
  background: rgba(0, 0, 0, 0.2);
  border-radius: 8px;
  padding: 12px;
  border: 1px solid rgba(64, 158, 255, 0.1);
}

.source-section.air {
  border-color: rgba(103, 194, 58, 0.3);
}

.source-section.water {
  border-color: rgba(64, 158, 255, 0.3);
}

.source-section.shore {
  border-color: rgba(230, 162, 60, 0.3);
}

.section-header {
  display: flex;
  align-items: center;
  gap: 8px;
  margin-bottom: 12px;
  padding-bottom: 8px;
  border-bottom: 1px solid rgba(64, 158, 255, 0.1);
}

.section-icon {
  font-size: 16px;
}

.section-title {
  font-size: 13px;
  font-weight: 600;
  color: #fff;
}

.source-items {
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.source-item {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 6px 0;
}

.item-label {
  font-size: 12px;
  color: #8a9bb5;
}

.item-value {
  font-size: 12px;
  font-weight: 600;
  color: #fff;
}

.item-value.success { color: #67c23a; }
.item-value.warning { color: #e6a23c; }
.item-value.danger { color: #f56c6c; }

.layer-switches {
  display: flex;
  gap: 15px;
}

.layer-switches :deep(.el-checkbox__label) {
  color: #8a9bb5;
  font-size: 13px;
}

.radar-container {
  display: flex;
  justify-content: center;
  margin-bottom: 20px;
}

.radar-chart {
  width: 280px;
  height: 280px;
}

.parameter-bars {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.param-bar {
  background: rgba(0, 0, 0, 0.2);
  border-radius: 8px;
  padding: 12px;
}

.param-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 8px;
}

.param-name {
  font-size: 13px;
  font-weight: 600;
  color: #fff;
}

.param-values {
  display: flex;
  align-items: center;
  gap: 4px;
  font-size: 12px;
}

.param-values .actual {
  font-weight: 600;
}

.param-values .actual.success { color: #67c23a; }
.param-values .actual.warning { color: #e6a23c; }
.param-values .actual.danger { color: #f56c6c; }

.param-values .separator {
  color: #8a9bb5;
}

.param-values .standard {
  color: #8a9bb5;
}

.param-progress {
  height: 6px;
  background: rgba(64, 158, 255, 0.1);
  border-radius: 3px;
  position: relative;
  overflow: hidden;
}

.progress-fill {
  height: 100%;
  border-radius: 3px;
  transition: width 0.3s ease;
}

.progress-fill.success { background: linear-gradient(90deg, #67c23a, #85ce61); }
.progress-fill.warning { background: linear-gradient(90deg, #e6a23c, #ebb563); }
.progress-fill.danger { background: linear-gradient(90deg, #f56c6c, #f89898); }

.param-status {
  font-size: 11px;
  margin-top: 6px;
  text-align: right;
}

.param-status.success { color: #67c23a; }
.param-status.warning { color: #e6a23c; }
.param-status.danger { color: #f56c6c; }

.chart-controls {
  display: flex;
  gap: 10px;
}

.trend-chart {
  height: 200px;
}

.chart-legend {
  display: flex;
  justify-content: center;
  gap: 20px;
  margin-top: 10px;
}

.legend-item {
  display: flex;
  align-items: center;
  gap: 6px;
  font-size: 12px;
  color: #8a9bb5;
}

.legend-line {
  width: 20px;
  height: 3px;
  border-radius: 2px;
}

.legend-line.actual { background: #f56c6c; }
.legend-line.standard { 
  background: #409eff; 
  background: repeating-linear-gradient(90deg, #409eff 0, #409eff 4px, transparent 4px, transparent 8px);
}

.legend-area {
  width: 16px;
  height: 16px;
  border-radius: 2px;
}

.legend-area.exceed { background: rgba(245, 108, 108, 0.3); }

.record-count {
  font-size: 12px;
  color: #8a9bb5;
  margin-left: 10px;
}

.header-actions {
  display: flex;
  gap: 10px;
}

.warning-list {
  display: flex;
  flex-direction: column;
  gap: 12px;
  max-height: 350px;
  overflow-y: auto;
}

.warning-item {
  background: rgba(0, 0, 0, 0.2);
  border-radius: 8px;
  overflow: hidden;
  cursor: pointer;
  transition: all 0.3s ease;
  border: 1px solid rgba(64, 158, 255, 0.1);
}

.warning-item:hover {
  border-color: rgba(64, 158, 255, 0.3);
  transform: translateX(4px);
}

.warning-status-bar {
  height: 3px;
}

.warning-status-bar.danger { background: linear-gradient(90deg, #f56c6c, transparent); }
.warning-status-bar.warning { background: linear-gradient(90deg, #e6a23c, transparent); }

.warning-content {
  padding: 12px;
}

.warning-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 8px;
}

.warning-title {
  font-size: 14px;
  font-weight: 600;
  color: #fff;
}

.warning-detail {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
  margin-bottom: 8px;
  font-size: 12px;
}

.warning-detail .param-name {
  color: #8a9bb5;
}

.warning-detail .param-value {
  font-weight: 600;
}

.warning-detail .param-value.danger { color: #f56c6c; }

.warning-detail .param-limit {
  color: #8a9bb5;
}

.warning-detail .exceed-rate {
  color: #f56c6c;
  font-weight: 600;
}

.warning-time {
  font-size: 11px;
  color: #8a9bb5;
  margin-bottom: 10px;
}

.warning-actions {
  display: flex;
  gap: 8px;
}

.source-analysis-section {
  background: linear-gradient(135deg, rgba(26, 42, 74, 0.8) 0%, rgba(13, 31, 60, 0.9) 100%);
  border-radius: 12px;
  border: 1px solid rgba(64, 158, 255, 0.15);
  margin-bottom: 20px;
  overflow: hidden;
}

.source-analysis-section .section-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 16px 20px;
  border-bottom: 1px solid rgba(64, 158, 255, 0.1);
  background: rgba(0, 0, 0, 0.2);
}

.analysis-content {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 20px;
  padding: 20px;
}

.analysis-map {
  background: rgba(0, 0, 0, 0.2);
  border-radius: 8px;
  padding: 15px;
}

.analysis-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 15px;
}

.analysis-title {
  font-size: 14px;
  font-weight: 600;
  color: #fff;
}

.analysis-time {
  font-size: 12px;
  color: #8a9bb5;
}

.source-map {
  height: 200px;
  background: linear-gradient(135deg, #0d1f3c 0%, #1a2a4a 100%);
  border-radius: 8px;
  position: relative;
}

.source-point {
  position: absolute;
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 4px;
}

.source-marker {
  width: 28px;
  height: 28px;
  border-radius: 50%;
  background: rgba(0, 0, 0, 0.7);
  border: 2px solid rgba(64, 158, 255, 0.5);
  display: flex;
  align-items: center;
  justify-content: center;
}

.source-point.exceed .source-marker {
  border-color: #f56c6c;
  background: rgba(245, 108, 108, 0.3);
}

.source-point.source .source-marker {
  border-color: #e6a23c;
  background: rgba(230, 162, 60, 0.3);
}

.marker-icon {
  font-size: 14px;
}

.source-label {
  font-size: 10px;
  color: #8a9bb5;
  white-space: nowrap;
}

.flow-line {
  position: absolute;
  height: 2px;
  background: linear-gradient(90deg, rgba(245, 108, 108, 0.8), rgba(245, 108, 108, 0.2));
  transform-origin: left center;
}

.analysis-result {
  background: rgba(0, 0, 0, 0.2);
  border-radius: 8px;
  padding: 15px;
}

.result-header {
  font-size: 14px;
  font-weight: 600;
  color: #fff;
  margin-bottom: 15px;
  padding-bottom: 10px;
  border-bottom: 1px solid rgba(64, 158, 255, 0.1);
}

.result-list {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.result-item {
  display: flex;
  gap: 12px;
  padding: 12px;
  background: rgba(0, 0, 0, 0.2);
  border-radius: 8px;
}

.result-number {
  width: 24px;
  height: 24px;
  border-radius: 50%;
  background: linear-gradient(135deg, #409eff, #337ecc);
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 12px;
  font-weight: 600;
  color: #fff;
  flex-shrink: 0;
}

.result-content {
  flex: 1;
}

.result-title {
  font-size: 13px;
  font-weight: 600;
  color: #fff;
  margin-bottom: 4px;
}

.result-desc {
  font-size: 12px;
  color: #8a9bb5;
  margin-bottom: 6px;
}

.result-evidence {
  font-size: 11px;
}

.evidence-label {
  color: #8a9bb5;
}

.evidence-value {
  color: #409eff;
}

.param-config-section {
  background: linear-gradient(135deg, rgba(26, 42, 74, 0.8) 0%, rgba(13, 31, 60, 0.9) 100%);
  border-radius: 12px;
  border: 1px solid rgba(64, 158, 255, 0.15);
  overflow: hidden;
}

.param-config-section .config-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 16px 20px;
  border-bottom: 1px solid rgba(64, 158, 255, 0.1);
  background: rgba(0, 0, 0, 0.2);
}

/* 碳足迹监测卡片 */
.carbon-footprint-card {
  background: linear-gradient(135deg, rgba(26, 42, 74, 0.8) 0%, rgba(13, 31, 60, 0.9) 100%);
  border-radius: 12px;
  border: 1px solid rgba(64, 158, 255, 0.15);
  overflow: hidden;
  margin-top: 20px;
}

.carbon-overview {
  display: flex;
  gap: 20px;
  margin-bottom: 16px;
}

.carbon-main-stat {
  flex: 0 0 140px;
  text-align: center;
  padding: 16px;
  background: linear-gradient(135deg, rgba(0, 100, 80, 0.2), rgba(0, 60, 120, 0.2));
  border-radius: 10px;
}

.carbon-main-stat .stat-value {
  font-size: 28px;
  font-weight: 700;
  color: #00ffff;
}

.carbon-main-stat .stat-unit{
  font-size: 11px;
  color: rgba(160, 208, 255, 0.8);
}

.carbon-main-stat .stat-label{
  font-size: 11px;
  color: rgba(160, 208, 255, 0.7);
  margin-top: 4px;
}

.carbon-sub-stats{
  flex: 1;
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.carbon-sub-stats .sub-stat{
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 8px 12px;
  background: rgba(0, 40, 80, 0.3);
  border-radius: 6px;
}

.carbon-sub-stats .sub-stat.highlight{
  background: rgba(0, 255, 136, 0.1);
  border: 1px solid rgba(0, 255, 136, 0.2);
}

.carbon-sub-stats .sub-value{
  font-size: 16px;
  font-weight: 600;
  color: #00ffff;
}

.carbon-sub-stats .sub-value.positive{
  color: #00ff88;
}

.carbon-sub-stats .sub-label{
  font-size: 12px;
  color: rgba(160, 208, 255, 0.7);
}

.carbon-chart-section{
  margin-bottom: 16px;
}

.carbon-chart-section .chart-title{
  font-size: 13px;
  color: rgba(160, 208, 255, 0.8);
  margin-bottom: 10px;
}

.carbon-chart{
  height: 150px;
}

.carbon-suggestions{
  background: rgba(0, 255, 136, 0.05);
  border-radius: 8px;
  padding: 12px;
}

.suggestion-title{
  font-size: 13px;
  font-weight: 600;
  color: #00ff88;
  margin-bottom: 10px;
}

.suggestion-list{
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.suggestion-item{
  display: flex;
  align-items: center;
  gap: 10px;
  padding: 8px;
  background: rgba(0, 40, 80, 0.3);
  border-radius: 6px;
}

.suggestion-icon{
  font-size: 18px;
}

.suggestion-name{
  font-size: 13px;
  color: #fff;
}

.suggestion-effect{
  font-size: 11px;
  color: #00ff88;
}

/* 智能处理建议卡片 */
.smart-treatment-card{
  background: linear-gradient(135deg, rgba(26, 42, 74, 0.8) 0%, rgba(13, 31, 60, 0.9) 100%);
  border-radius: 12px;
  border: 1px solid rgba(64, 158, 255, 0.15);
  overflow: hidden;
  margin-top: 20px;
}

.treatment-alert{
  background: rgba(245, 108, 108, 0.1);
  border: 1px solid rgba(245, 108, 108, 0.3);
  border-radius: 8px;
  padding: 12px;
  margin-bottom: 16px;
}

.treatment-alert .alert-header{
  display: flex;
  align-items: center;
  gap: 8px;
}

.treatment-alert .alert-icon{
  font-size: 16px;
}

.treatment-alert .alert-text{
  font-size: 13px;
  color: #f56c6c;
}

.treatment-plans{
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.plan-item{
  background: rgba(0, 40, 80, 0.3);
  border-radius: 10px;
  padding: 16px;
  border-left: 3px solid #e6a23c;
}

.plan-item.high{
  border-left-color: #f56c6c;
}

.plan-header{
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 12px;
}

.plan-title{
  font-size: 15px;
  font-weight: 600;
  color: #fff;
}

.plan-target, .plan-params, .plan-effect{
  font-size: 12px;
  margin-bottom: 8px;
}

.plan-target .target-label, .plan-params .param-label, .plan-effect .effect-label{
  color: rgba(160, 208, 255, 0.7);
}

.plan-target .target-value{
  color: #fff;
}

.plan-params .param-value.danger{
  color: #f56c6c;
  font-weight: 600;
}

.plan-params .actual-value{
  color: rgba(160, 208, 255, 0.8);
  margin-left: 8px;
}

.plan-effect .effect-value{
  color: #67c23a;
}

.plan-steps{
  margin-bottom: 12px;
}

.plan-steps .steps-title{
  font-size: 12px;
  color: rgba(160, 208, 255, 0.8);
  margin-bottom: 8px;
}

.plan-steps .step-list{
  display: flex;
  flex-direction: column;
  gap: 6px;
}

.plan-steps .step-item{
  display: flex;
  align-items: flex-start;
  gap: 8px;
  font-size: 12px;
}

.plan-steps .step-number{
  width: 18px;
  height: 18px;
  background: rgba(64, 158, 255, 0.3);
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 10px;
  color: #409eff;
  flex-shrink: 0;
}

.plan-steps .step-text{
  color: #fff;
  flex: 1;
}

.plan-actions{
  display: flex;
  gap: 8px;
  margin-top: 12px;
}

/* 处理效果监测卡片 */
.treatment-effect-card{
  background: linear-gradient(135deg, rgba(26, 42, 74, 0.8) 0%, rgba(13, 31, 60, 0.9) 100%);
  border-radius: 12px;
  border: 1px solid rgba(64, 158, 255, 0.15);
  overflow: hidden;
  margin-top: 20px;
}

.effect-summary{
  display: flex;
  gap: 16px;
  margin-bottom: 16px;
}

.effect-summary .summary-item{
  flex: 1;
  text-align: center;
  padding: 12px;
  background: rgba(0, 40, 80, 0.3);
  border-radius: 8px;
}

.effect-summary .summary-item.success{
  background: rgba(103, 194, 58, 0.1);
  border: 1px solid rgba(103, 194, 58, 0.2);
}

.effect-summary .summary-value{
  font-size: 20px;
  font-weight: 700;
  color: #00ffff;
}

.effect-summary .summary-item.success .summary-value{
  color: #67c23a;
}

.effect-summary .summary-label{
  font-size: 11px;
  color: rgba(160, 208, 255, 0.7);
  margin-top: 4px;
}

.effect-chart-section{
  margin-bottom: 16px;
}

.effect-chart-section .chart-title{
  font-size: 13px;
  color: rgba(160, 208, 255, 0.8);
  margin-bottom: 10px;
}

.effect-chart{
  height: 180px;
}

.effect-timeline{
  background: rgba(0, 40, 80, 0.2);
  border-radius: 8px;
  padding: 12px;
}

.effect-timeline .timeline-title{
  font-size: 13px;
  color: rgba(160, 208, 255, 0.8);
  margin-bottom: 12px;
}

.effect-timeline .timeline-list{
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.effect-timeline .timeline-item{
  display: flex;
  gap: 12px;
  position: relative;
  padding-left: 20px;
}

.effect-timeline .timeline-item::before{
  content: '';
  position: absolute;
  left: 5px;
  top: 20px;
  bottom: -12px;
  width: 1px;
  background: rgba(64, 158, 255, 0.2);
}

.effect-timeline .timeline-item:last-child::before{
  display: none;
}

.effect-timeline .timeline-dot{
  position: absolute;
  left: 0;
  top: 4px;
  width: 10px;
  height: 10px;
  border-radius: 50%;
  background: #409eff;
}

.effect-timeline .timeline-item.warning .timeline-dot{
  background: #e6a23c;
}

.effect-timeline .timeline-item.processing .timeline-dot{
  background: #409eff;
  animation: pulse 1.5s infinite;
}

.effect-timeline .timeline-item.success .timeline-dot{
  background: #67c23a;
}

.effect-timeline .timeline-content{
  flex: 1;
}

.effect-timeline .timeline-time{
  font-size: 11px;
  color: rgba(160, 208, 255, 0.6);
  margin-bottom: 4px;
}

.effect-timeline .timeline-desc{
  font-size: 13px;
  color: #fff;
  margin-bottom: 4px;
}

.effect-timeline .timeline-value{
  font-size: 12px;
}

.effect-timeline .value-label{
  color: rgba(160, 208, 255, 0.7);
}

.effect-timeline .value-num{
  font-weight: 600;
}

.effect-timeline .value-num.warning{
  color: #e6a23c;
}

.effect-timeline .value-num.success{
  color: #67c23a;
}

.point-tooltip {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 20px;
  padding: 20px;
}

.param-config {
  background: rgba(0, 0, 0, 0.2);
  border-radius: 8px;
  padding: 15px;
}

.config-header-inner {
  display: flex;
  align-items: center;
  gap: 8px;
  margin-bottom: 15px;
  padding-bottom: 10px;
  border-bottom: 1px solid rgba(64, 158, 255, 0.1);
}

.config-icon {
  font-size: 18px;
}

.config-name {
  font-size: 14px;
  font-weight: 600;
  color: #fff;
}

.config-inputs {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.input-row {
  display: flex;
  flex-direction: column;
  gap: 6px;
}

.input-row label {
  font-size: 12px;
  color: #8a9bb5;
}

.input-with-unit {
  display: flex;
  align-items: center;
  gap: 8px;
}

.input-with-unit .el-slider {
  flex: 1;
}

.input-with-unit .el-input-number {
  width: 80px;
}

.input-with-unit .unit {
  font-size: 12px;
  color: #8a9bb5;
  min-width: 40px;
}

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

.source-dialog :deep(.el-dialog__body) {
  padding: 20px;
}

.source-detail-content {
  display: flex;
  flex-direction: column;
  gap: 20px;
}

.source-info {
  background: rgba(0, 0, 0, 0.2);
  border-radius: 8px;
  padding: 15px;
}

.info-row {
  display: flex;
  gap: 10px;
  margin-bottom: 10px;
}

.info-row:last-child {
  margin-bottom: 0;
}

.info-row .info-label {
  font-size: 13px;
  color: #8a9bb5;
  min-width: 80px;
}

.info-row .info-value {
  font-size: 13px;
  font-weight: 600;
  color: #fff;
}

.info-row .info-value.danger {
  color: #f56c6c;
}

.evidence-section {
  background: rgba(0, 0, 0, 0.2);
  border-radius: 8px;
  padding: 15px;
}

.evidence-title {
  font-size: 14px;
  font-weight: 600;
  color: #fff;
  margin-bottom: 12px;
  padding-bottom: 8px;
  border-bottom: 1px solid rgba(64, 158, 255, 0.1);
}

.evidence-list {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.evidence-item {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 12px;
  background: rgba(0, 0, 0, 0.3);
  border-radius: 8px;
}

.evidence-type {
  display: flex;
  align-items: center;
  gap: 6px;
  min-width: 100px;
}

.type-icon {
  font-size: 16px;
}

.type-name {
  font-size: 12px;
  color: #8a9bb5;
}

.evidence-desc {
  flex: 1;
  font-size: 13px;
  color: #fff;
}

.evidence-time {
  font-size: 11px;
  color: #8a9bb5;
}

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

:deep(.el-select) {
  --el-select-border-color-hover: rgba(64, 158, 255, 0.5);
}

:deep(.el-input__wrapper) {
  background: rgba(0, 0, 0, 0.3);
  border: 1px solid rgba(64, 158, 255, 0.2);
  box-shadow: none;
}

:deep(.el-input__inner) {
  color: #fff;
}

:deep(.el-slider__runway) {
  background: rgba(64, 158, 255, 0.1);
}

:deep(.el-slider__bar) {
  background: linear-gradient(90deg, #409eff, #66b1ff);
}

:deep(.el-slider__button) {
  border-color: #409eff;
}

:deep(.el-button--primary) {
  background: linear-gradient(135deg, #409eff, #337ecc);
  border-color: #409eff;
}

:deep(.el-button--success) {
  background: linear-gradient(135deg, #67c23a, #529b2e);
  border-color: #67c23a;
}

:deep(.el-button--warning) {
  background: linear-gradient(135deg, #e6a23c, #c48a2e);
  border-color: #e6a23c;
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

:deep(.el-dialog) {
  background: linear-gradient(135deg, rgba(26, 42, 74, 0.98) 0%, rgba(13, 31, 60, 0.99) 100%);
  border: 1px solid rgba(64, 158, 255, 0.2);
}

:deep(.el-dialog__title) {
  color: #fff;
}

:deep(.el-dialog__headerbtn .el-dialog__close) {
  color: #8a9bb5;
}

:deep(.el-dialog__headerbtn:hover .el-dialog__close) {
  color: #409eff;
}

::-webkit-scrollbar {
  width: 6px;
  height: 6px;
}

::-webkit-scrollbar-track {
  background: rgba(0, 0, 0, 0.2);
  border-radius: 3px;
}

::-webkit-scrollbar-thumb {
  background: rgba(64, 158, 255, 0.3);
  border-radius: 3px;
}

::-webkit-scrollbar-thumb:hover {
  background: rgba(64, 158, 255, 0.5);
}

@media (max-width: 1600px) {
  .kpi-grid {
    grid-template-columns: repeat(3, 1fr);
  }
  
  .param-config-section .config-grid {
    grid-template-columns: repeat(2, 1fr);
  }
}

@media (max-width: 1200px) {
  .main-content {
    grid-template-columns: 1fr;
  }
  
  .right-section {
    display: grid;
    grid-template-columns: repeat(2, 1fr);
  }
  
  .source-grid {
    grid-template-columns: 1fr;
  }
  
  .analysis-content {
    grid-template-columns: 1fr;
  }
}

@media (max-width: 768px) {
  .page-header {
    flex-direction: column;
    gap: 15px;
  }
  
  .header-left {
    flex-direction: column;
    align-items: flex-start;
    gap: 15px;
  }
  
  .kpi-grid {
    grid-template-columns: repeat(2, 1fr);
  }
  
  .right-section {
    grid-template-columns: 1fr;
  }
  
  .param-config-section .config-grid {
    grid-template-columns: 1fr;
  }
  
  .params-grid {
    grid-template-columns: repeat(2, 1fr);
  }
}
</style>