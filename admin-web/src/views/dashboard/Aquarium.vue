<template>
  <div class="dashboard-container" :class="{ 'fullscreen-mode': isFullscreen }">
    <div class="dashboard-header">
      <div class="header-left">
        <h1 class="main-title">全域渔业态势一张图</h1>
        <span class="sub-title">空-水-岸协同感知 · 智慧水产养殖监管平台</span>
      </div>
      <div class="header-center">
        <div class="time-display">
          <span class="date">{{ currentDate }}</span>
          <span class="time">{{ currentTime }}</span>
        </div>
      </div>
      <div class="header-right">
        <div class="stat-card clickable" @click="handleStatDrilldown('area')">
          <div class="stat-icon"><el-icon><Location /></el-icon></div>
          <div class="stat-content">
            <span class="stat-value">{{ overviewStats.totalArea }}</span>
            <span class="stat-label">养殖面积(亩)</span>
          </div>
          <el-icon class="drilldown-icon"><ArrowRight /></el-icon>
        </div>
        <div class="stat-card clickable" @click="handleStatDrilldown('ponds')">
          <div class="stat-icon"><el-icon><Grid /></el-icon></div>
          <div class="stat-content">
            <span class="stat-value">{{ overviewStats.totalPonds }}</span>
            <span class="stat-label">塘口数量(口)</span>
          </div>
          <el-icon class="drilldown-icon"><ArrowRight /></el-icon>
        </div>
        <div class="stat-card clickable" @click="handleStatDrilldown('devices')">
          <div class="stat-icon"><el-icon><Cpu /></el-icon></div>
          <div class="stat-content">
            <span class="stat-value">{{ overviewStats.totalDevices }}</span>
            <span class="stat-label">感知设备(台)</span>
          </div>
          <el-icon class="drilldown-icon"><ArrowRight /></el-icon>
        </div>
        <div class="stat-card warning clickable" @click="handleStatDrilldown('warnings')">
          <div class="stat-icon"><el-icon><Warning /></el-icon></div>
          <div class="stat-content">
            <span class="stat-value">{{ overviewStats.warningCount }}</span>
            <span class="stat-label">预警事件</span>
          </div>
          <el-icon class="drilldown-icon"><ArrowRight /></el-icon>
        </div>
        <div class="header-actions">
          <el-button circle size="small" @click="refreshAllData" title="刷新数据">
            <el-icon><Refresh /></el-icon>
          </el-button>
          <el-button circle size="small" @click="exportReport" title="导出报表">
            <el-icon><Download /></el-icon>
          </el-button>
          <el-button circle size="small" @click="toggleFullscreen" :title="isFullscreen ? '退出全屏' : '全屏显示'">
            <el-icon>
              <component :is="isFullscreen ? CloseBold : FullScreen" />
            </el-icon>
          </el-button>
        </div>
      </div>
    </div>
    
    <div class="dashboard-content">
      <div class="left-panel">
        <div class="panel-section device-distribution-section">
          <div class="section-header">
            <span class="section-title">
              <el-icon><Position /></el-icon>
              空-水-岸设备协同分布
            </span>
            <div class="device-filter-tabs">
              <button 
                class="filter-tab" 
                :class="{ active: deviceViewType === 'all' }" 
                @click="deviceViewType = 'all'"
              >全部</button>
              <button 
                class="filter-tab" 
                :class="{ active: deviceViewType === 'air' }" 
                @click="deviceViewType = 'air'"
              >空基</button>
              <button 
                class="filter-tab" 
                :class="{ active: deviceViewType === 'water' }" 
                @click="deviceViewType = 'water'"
              >水基</button>
              <button 
                class="filter-tab" 
                :class="{ active: deviceViewType === 'shore' }" 
                @click="deviceViewType = 'shore'"
              >岸基</button>
            </div>
          </div>
          <div class="device-cards">
            <div class="device-card air" :class="{ active: showAirLayer }" @click="showAirLayer = !showAirLayer">
              <div class="card-icon">
                <el-icon><Position /></el-icon>
              </div>
              <div class="card-info">
                <span class="card-label">无人机</span>
                <span class="card-value">{{ airDeviceCount }}</span>
              </div>
              <div class="card-status" :class="{ online: airDeviceCount > 0 }"></div>
            </div>
            <div class="device-card water" :class="{ active: showWaterLayer }" @click="showWaterLayer = !showWaterLayer">
              <div class="card-icon">
                <el-icon><Ship /></el-icon>
              </div>
              <div class="card-info">
                <span class="card-label">无人船</span>
                <span class="card-value">{{ waterDeviceCount }}</span>
              </div>
              <div class="card-status" :class="{ online: waterDeviceCount > 0 }"></div>
            </div>
            <div class="device-card shore" :class="{ active: showShoreLayer }" @click="showShoreLayer = !showShoreLayer">
              <div class="card-icon">
                <el-icon><VideoCamera /></el-icon>
              </div>
              <div class="card-info">
                <span class="card-label">岸基设备</span>
                <span class="card-value">{{ shoreDeviceCount }}</span>
              </div>
              <div class="card-status" :class="{ online: shoreDeviceCount > 0 }"></div>
            </div>
          </div>
          <div ref="deviceDistributionRef" class="chart-box device-distribution-chart"></div>
          <div class="device-stats-bar">
            <div class="stat-bar-item" v-for="stat in filteredDeviceStats" :key="stat.label">
              <div class="bar-icon" :class="stat.type">
                <el-icon><component :is="stat.icon" /></el-icon>
              </div>
              <div class="bar-content">
                <span class="bar-value">{{ stat.value }}</span>
                <span class="bar-label">{{ stat.label }}</span>
              </div>
              <div v-if="stat.offline > 0" class="bar-badge">{{ stat.offline }}</div>
            </div>
          </div>
        </div>
        
        <div class="panel-section">
          <div class="section-header">
            <span class="section-title">
              <el-icon><PieChart /></el-icon>
              作业类型占比分析
            </span>
            <el-radio-group v-model="operationViewMode" size="small">
              <el-radio-button label="pie">饼图</el-radio-button>
              <el-radio-button label="bar">柱图</el-radio-button>
            </el-radio-group>
          </div>
          <div ref="operationChartRef" class="chart-box operation-chart"></div>
          <div class="operation-summary">
            <div class="summary-item" v-for="item in operationSummary" :key="item.name" @click="handleOperationFilter(item.name)">
              <span class="summary-dot" :style="{ background: item.color }"></span>
              <span class="summary-name">{{ item.name }}</span>
              <span class="summary-value">{{ item.value }}次</span>
              <span class="summary-trend" :class="item.trend > 0 ? 'up' : 'down'">
                {{ item.trend > 0 ? '+' : '' }}{{ item.trend }}%
              </span>
            </div>
          </div>
        </div>
        
        <div class="panel-section">
          <div class="section-header">
            <span class="section-title">
              <el-icon><Timer /></el-icon>
              今日农事活动时间轴
            </span>
          </div>
          <div class="activity-timeline">
            <div class="timeline-container">
              <div class="timeline-track">
                <div class="time-labels">
                  <span v-for="hour in 13" :key="hour">{{ (hour - 1) * 2 }}:00</span>
                </div>
                <div class="activity-bars">
                  <div 
                    v-for="(activity, index) in todayActivities" 
                    :key="index"
                    class="activity-bar"
                    :style="{ 
                      left: activity.start + '%', 
                      width: activity.duration + '%',
                      background: activity.color 
                    }"
                    :title="activity.name"
                  ></div>
                </div>
              </div>
            </div>
            <div class="activity-legend">
              <div class="legend-item" v-for="item in activityTypes" :key="item.name">
                <span class="legend-color" :style="{ background: item.color }"></span>
                <span class="legend-text">{{ item.name }}</span>
              </div>
            </div>
          </div>
          <div ref="activitySpaceRef" class="chart-box activity-space-chart"></div>
        </div>
      </div>
      
      <div class="center-panel">
        <div class="map-section">
          <div class="map-toolbar">
            <!-- <div class="toolbar-left">
              <el-radio-group v-model="mapType" size="small">
                <el-radio-button label="satellite">
                  <el-icon><Picture /></el-icon> 卫星影像
                </el-radio-button>
                <el-radio-button label="terrain">
                  <el-icon><MapLocation /></el-icon> 地形图
                </el-radio-button>
                <el-radio-button label="vector">
                  <el-icon><Grid /></el-icon> 矢量图
                </el-radio-button>
              </el-radio-group>
            </div> -->
            <div class="toolbar-center">
              <el-input
                v-model="searchLocation"
                placeholder="搜索地点..."
                :prefix-icon="Search"
                size="small"
                style="width: 160px"
                clearable
                @keyup.enter="handleSearch"
              />
            </div>
            <div class="toolbar-right">
              <el-checkbox v-model="showSatelliteLayer" @change="toggleSatelliteLayer">卫星影像</el-checkbox>
              <el-checkbox v-model="showLabelLayer" @change="toggleLabelLayer">地图标注</el-checkbox>
              <el-checkbox v-model="showWarningLayer" @change="toggleWarningLayer">预警点位</el-checkbox>
              <el-checkbox v-model="showBoundaryLayer" @change="toggleBoundaryLayer">养殖边界</el-checkbox>
              <el-checkbox v-model="showHeatLayer" @change="toggleHeatLayer">热力图层</el-checkbox>
          <el-checkbox v-model="showTrajectoryLayer" @change="toggleTrajectoryLayer">轨迹回放</el-checkbox>
                            <el-dropdown trigger="click" @command="handleDeviceLayerCommand">
                <span class="el-dropdown-link device-layer-toggle">
                设备点位<el-icon class="el-icon--right"><arrow-down /></el-icon>
                </span>
                <template #dropdown>
                  <el-dropdown-menu>
                    <el-dropdown-item command="all">
                      <el-checkbox :model-value="showDeviceLayer" @change="toggleAllDeviceLayer">全部设备</el-checkbox>
                    </el-dropdown-item>
                    <el-dropdown-item command="air">
                      <el-checkbox :model-value="showAirDeviceLayer" @change="toggleSingleDeviceLayer('air')">无人机</el-checkbox>
                    </el-dropdown-item>
                    <el-dropdown-item command="water">
                      <el-checkbox :model-value="showWaterDeviceLayer" @change="toggleSingleDeviceLayer('water')">无人船</el-checkbox>
                    </el-dropdown-item>
                    <el-dropdown-item command="shore">
                      <el-checkbox :model-value="showShoreDeviceLayer" @change="toggleSingleDeviceLayer('shore')">传感器</el-checkbox>
                    </el-dropdown-item>
                  </el-dropdown-menu>
                </template>
              </el-dropdown>
            </div>
          </div>
          <div class="map-wrapper">
            <!-- 天地图容器 -->
            <div id="tianditu-map" class="tianditu-map-container" style="width: 100%; height: 100%;"></div>
            <!-- 原有ECharts地图容器 -->
            <div ref="mapChartRef" class="map-container" @click="handleMapClick" style="display: none;"></div>
            <div class="map-overlay-controls">
              <div class="zoom-controls">
                <el-button circle size="small" @click="zoomIn">
                  <el-icon><Plus /></el-icon>
                </el-button>
                <el-button circle size="small" @click="zoomOut">
                  <el-icon><Minus /></el-icon>
                </el-button>
                <el-button circle size="small" @click="resetMap">
                  <el-icon><RefreshRight /></el-icon>
                </el-button>
              </div>
            </div>
            <div class="map-legend">
              <div class="legend-header">
                <span class="legend-title">空-水-岸设备图例</span>
                <el-button 
                  class="legend-toggle-btn"
                  :icon="showLegend ? 'ArrowUp' : 'ArrowDown'"
                  size="small"
                  text
                  @click="showLegend = !showLegend"
                >
                  <el-icon>
                    <component :is="showLegend ? ArrowUp : ArrowDown" />
                  </el-icon>
                </el-button>
              </div>
              <div class="legend-items" v-show="showLegend">
                <div class="legend-item">
                  <span class="legend-marker air"></span>
                  <span class="legend-text">无人机(空基)</span>
                </div>
                <div class="legend-item">
                  <span class="legend-marker water"></span>
                  <span class="legend-text">无人船(水基)</span>
                </div>
                <div class="legend-item">
                  <span class="legend-marker shore"></span>
                  <span class="legend-text">岸基传感器</span>
                </div>
                <div class="legend-item">
                  <span class="legend-marker offline"></span>
                  <span class="legend-text">离线设备</span>
                </div>
                <div class="legend-item">
                  <span class="legend-marker normal"></span>
                  <span class="legend-text">正常塘口</span>
                </div>
                <div class="legend-item">
                  <span class="legend-marker warning"></span>
                  <span class="legend-text">预警塘口</span>
                </div>
                <div class="legend-item">
                  <span class="legend-marker danger"></span>
                  <span class="legend-text">异常塘口</span>
                </div>
                <div class="legend-item">
                  <span class="legend-marker trajectory"></span>
                  <span class="legend-text">巡航轨迹</span>
                </div>
              </div>
            </div>
            <div class="map-info-panel" v-if="selectedBaseInfo">
              <div class="info-header">
                <span class="info-title">{{ selectedBaseInfo.name }}</span>
                <el-button type="primary" size="small" text @click="selectedBaseInfo = null">
                  <el-icon><Close /></el-icon>
                </el-button>
              </div>
              <div class="info-content">
                <div class="info-row">
                  <span class="info-label">养殖面积:</span>
                  <span class="info-value">{{ selectedBaseInfo.area }}亩</span>
                </div>
                <div class="info-row">
                  <span class="info-label">塘口数量:</span>
                  <span class="info-value">{{ selectedBaseInfo.ponds }}口</span>
                </div>
                <div class="info-row">
                  <span class="info-label">养殖品种:</span>
                  <span class="info-value">{{ selectedBaseInfo.species }}</span>
                </div>
                <div class="info-row">
                  <span class="info-label">运行状态:</span>
                  <span class="info-value" :class="selectedBaseInfo.status">{{ selectedBaseInfo.statusText }}</span>
                </div>
                <div class="info-row" v-if="selectedBaseInfo.airDevice">
                  <span class="info-label">空基设备:</span>
                  <span class="info-value">{{ selectedBaseInfo.airDevice }}</span>
                </div>
                <div class="info-row" v-if="selectedBaseInfo.waterDevice">
                  <span class="info-label">水基设备:</span>
                  <span class="info-value">{{ selectedBaseInfo.waterDevice }}</span>
                </div>
                <div class="info-row" v-if="selectedBaseInfo.shoreDevice">
                  <span class="info-label">岸基设备:</span>
                  <span class="info-value">{{ selectedBaseInfo.shoreDevice }}</span>
                </div>
              </div>
              <div class="info-actions">
                <el-button type="primary" size="small" @click="viewBaseDetail">查看详情</el-button>
                <el-button size="small" @click="viewBaseHistory">历史数据</el-button>
              </div>
            </div>
            <div class="point-detail-panel" v-if="selectedPointInfo">
              <div class="detail-header">
                <span class="detail-title">{{ selectedPointInfo.name }}</span>
                <el-button type="primary" size="small" text @click="selectedPointInfo = null">
                  <el-icon><Close /></el-icon>
                </el-button>
              </div>
              <div class="detail-content">
                <div class="detail-tabs">
                  <el-radio-group v-model="pointDetailTab" size="small">
                    <el-radio-button label="realtime">实时数据</el-radio-button>
                    <el-radio-button label="history">历史趋势</el-radio-button>
                    <el-radio-button label="device">关联设备</el-radio-button>
                  </el-radio-group>
                </div>
                <div class="detail-body" v-if="pointDetailTab === 'realtime'">
                  <div class="realtime-grid">
                    <div class="realtime-item" v-for="item in selectedPointInfo.realtimeData" :key="item.name" :class="item.status">
                      <span class="realtime-name">{{ item.name }}</span>
                      <span class="realtime-value">{{ item.value }}<small>{{ item.unit }}</small></span>
                      <span class="realtime-status">{{ item.statusText }}</span>
                    </div>
                  </div>
                </div>
                <div class="detail-body" v-else-if="pointDetailTab === 'history'">
                  <div ref="pointHistoryChartRef" class="point-history-chart"></div>
                </div>
                <div class="detail-body" v-else>
                  <div class="device-list">
                    <div class="device-list-item" v-for="device in selectedPointInfo.devices" :key="device.id">
                      <div class="device-icon" :class="device.layer">
                        <el-icon><component :is="device.icon" /></el-icon>
                      </div>
                      <div class="device-info">
                        <span class="device-name">{{ device.name }}</span>
                        <span class="device-status" :class="device.status">{{ device.statusText }}</span>
                      </div>
                    </div>
                  </div>
                </div>
              </div>
            </div>
          </div>
          <div class="map-stats-bar">
            <div class="map-stat-item">
              <span class="map-stat-icon air"><el-icon><Position /></el-icon></span>
              <div class="map-stat-info">
                <span class="map-stat-value">{{ airDeviceOnline }}/{{ airDeviceTotal }}</span>
                <span class="map-stat-label">空基设备</span>
              </div>
            </div>
            <div class="map-stat-item">
              <span class="map-stat-icon water"><el-icon><Ship /></el-icon></span>
              <div class="map-stat-info">
                <span class="map-stat-value">{{ waterDeviceOnline }}/{{ waterDeviceTotal }}</span>
                <span class="map-stat-label">水基设备</span>
              </div>
            </div>
            <div class="map-stat-item">
              <span class="map-stat-icon shore"><el-icon><VideoCamera /></el-icon></span>
              <div class="map-stat-info">
                <span class="map-stat-value">{{ shoreDeviceOnline }}/{{ shoreDeviceTotal }}</span>
                <span class="map-stat-label">岸基设备</span>
              </div>
            </div>
            <div class="map-stat-item">
              <span class="map-stat-icon warning"><el-icon><Warning /></el-icon></span>
              <div class="map-stat-info">
                <span class="map-stat-value">{{ activeWarningCount }}</span>
                <span class="map-stat-label">活跃预警</span>
              </div>
            </div>
            <div class="map-stat-item">
              <span class="map-stat-icon success"><el-icon><CircleCheck /></el-icon></span>
              <div class="map-stat-info">
                <span class="map-stat-value">{{ normalPondCount }}</span>
                <span class="map-stat-label">正常塘口</span>
              </div>
            </div>
            <div class="map-stat-item">
              <span class="map-stat-icon info"><el-icon><OfficeBuilding /></el-icon></span>
              <div class="map-stat-info">
                <span class="map-stat-value">{{ baseCount }}</span>
                <span class="map-stat-label">示范基地</span>
              </div>
            </div>
          </div>
        </div>
        
        <div class="bottom-section">
          <div class="bottom-card wide">
            <div class="card-header">
              <span class="card-title">
                <el-icon><Odometer /></el-icon>
                水质参数实时监测
              </span>
              <div class="card-actions">
                <el-select v-model="waterQualityPond" size="small" style="width: 120px">
                  <el-option label="全部示范点" value="all" />
                  <el-option label="恒兴南沙" value="hengxing-nansha" />
                  <el-option label="太二顺德" value="taier-shunde" />
                  <el-option label="佛山南海" value="foshan-nanhai" />
                  <el-option label="肇庆高要" value="zhaoqing-gaoyao" />
                  <el-option label="广州番禺" value="guangzhou-panyu" />
                </el-select>
                <el-radio-group v-model="waterQualityView" size="small">
                  <el-radio-button label="radar">雷达图</el-radio-button>
                  <el-radio-button label="trend">趋势图</el-radio-button>
                </el-radio-group>
              </div>
            </div>
            <div class="water-quality-content">
              <div ref="waterQualityChartRef" class="chart-box water-quality-chart"></div>
              <div class="water-quality-indicators">
                <div 
                  class="indicator-item" 
                  v-for="ind in waterQualityIndicators" 
                  :key="ind.name" 
                  :class="ind.status"
                  @click="handleIndicatorClick(ind)"
                  :title="'点击查看' + ind.name + '异常塘口'"
                >
                  <div class="indicator-header">
                    <span class="indicator-name">{{ ind.name }}</span>
                    <span class="indicator-status">{{ ind.statusText }}</span>
                  </div>
                  <div class="indicator-value">
                    <span class="value">{{ ind.value }}</span>
                    <span class="unit">{{ ind.unit }}</span>
                  </div>
                  <div class="indicator-range">
                    <div class="range-bar">
                      <div class="range-fill" :style="{ width: ind.percent + '%' }"></div>
                      <div class="range-marker" :style="{ left: ind.percent + '%' }"></div>
                    </div>
                    <span class="range-text">标准: {{ ind.standard }}</span>
                  </div>
                </div>
              </div>
            </div>
          </div>
          <div class="bottom-card">
            <div class="card-header">
              <span class="card-title">
                <el-icon><DataAnalysis /></el-icon>
                尾水排放监测
              </span>
              <el-tag size="small" :type="tailwaterStatus === 'normal' ? 'success' : 'warning'">
                {{ tailwaterStatus === 'normal' ? '达标排放' : '待处理' }}
              </el-tag>
            </div>
            <div ref="tailwaterChartRef" class="chart-box tailwater-chart"></div>
            <div class="tailwater-stats">
              <div class="tw-stat" v-for="stat in tailwaterStats" :key="stat.name">
                <span class="tw-stat-name">{{ stat.name }}</span>
                <span class="tw-stat-value" :class="stat.status">{{ stat.value }}</span>
                <span class="tw-stat-standard">标准: {{ stat.standard }}</span>
              </div>
            </div>
          </div>
        </div>
      </div>
      
      <div class="right-panel">
        <div class="panel-section">
          <div class="section-header">
            <span class="section-title">
              <el-icon><Bell /></el-icon>
              AI智能预警中心
            </span>
            <el-badge :value="warningList.length" type="danger" />
          </div>
          <div class="warning-list-container">
            <div 
              v-for="warning in warningList" 
              :key="warning.id" 
              class="warning-item"
              :class="warning.level"
              @click="handleWarningClick(warning)"
            >
              <div class="warning-indicator"></div>
              <div class="warning-content">
                <div class="warning-header">
                  <span class="warning-type">{{ warning.type }}</span>
                  <span class="warning-time">{{ warning.time }}</span>
                </div>
                <div class="warning-title">{{ warning.title }}</div>
                <div class="warning-location">
                  <el-icon><Location /></el-icon>
                  {{ warning.location }}
                </div>
                <div class="ai-suggestion" v-if="warning.aiSuggestion">
                  <el-icon><Cpu /></el-icon>
                  <span>{{ warning.aiSuggestion }}</span>
                </div>
                <div class="related-devices" v-if="warning.relatedDevices && warning.relatedDevices.length">
                  <span class="related-label">关联设备:</span>
                  <el-tag v-for="device in warning.relatedDevices" :key="device" size="small" type="info">{{ device }}</el-tag>
                </div>
              </div>
              <div class="warning-actions">
                <el-button type="primary" size="small" @click.stop="handleWarningDispatch(warning)">
                  派单处置
                </el-button>
              </div>
            </div>
          </div>
        </div>
        
        <div class="panel-section">
          <div class="section-header">
            <span class="section-title">
              <el-icon><TrendCharts /></el-icon>
              养殖品种结构
            </span>
          </div>
          <div ref="speciesChartRef" class="chart-box species-chart"></div>
        </div>
        
        <div class="panel-section">
          <div class="section-header">
            <span class="section-title">
              <el-icon><Cpu /></el-icon>
              感知设备状态
            </span>
            <el-button type="primary" size="small" text @click="refreshDevices">
              <el-icon><Refresh /></el-icon>
            </el-button>
          </div>
          <div class="device-status-grid" style="display: grid; grid-template-columns: repeat(auto-fill, minmax(200px, 1fr)); gap: 12px; margin: 12px 0; max-height: 250px; overflow-y: auto;">
            <div class="device-item" v-for="device in deviceList" :key="device.type" @click="handleDeviceDrilldown(device)" style="display: flex; align-items: center; padding: 12px; background: rgba(15, 23, 42, 0.7); border-radius: 8px; backdrop-filter: blur(8px); border: 1px solid rgba(64, 158, 255, 0.2); transition: all 0.3s ease; cursor: pointer;">
              <div class="device-icon" :class="device.status" style="width: 40px; height: 40px; border-radius: 8px; display: flex; align-items: center; justify-content: center; margin-right: 12px; color: #e2e8f0;">
                <el-icon><component :is="device.icon" /></el-icon>
              </div>
              <div class="device-info" style="flex: 1; min-width: 0;">
                <span class="device-name" style="font-size: 12px; color: #e2e8f0; display: block; margin-bottom: 4px; white-space: nowrap; overflow: hidden; text-overflow: ellipsis;">{{ device.name }}</span>
                <div class="device-progress" style="display: flex; align-items: center; gap: 8px;">
                  <el-progress 
                    :percentage="Math.round(device.online / device.total * 100)" 
                    :color="device.status === 'online' ? '#67C23A' : '#E6A23C'"
                    :show-text="false"
                    :stroke-width="4"
                    style="flex: 1; height: 4px;"
                  />
                  <span class="device-count" style="font-size: 10px; color: #909399; min-width: 40px; text-align: right;">{{ device.online }}/{{ device.total }}</span>
                </div>
              </div>
              <div class="device-status" :class="device.status" style="font-size: 10px; padding: 2px 6px; border-radius: 4px; margin-left: 8px;">
                {{ device.statusText }}
              </div>
            </div>
          </div>
        </div>
      </div>
    </div>
    
    <el-dialog 
      v-model="showDispatchDialog" 
      title="预警派单处置" 
      width="600px"
      :close-on-click-modal="false"
    >
      <div class="dispatch-form" v-if="currentWarning">
        <div class="dispatch-warning-info">
          <div class="dispatch-row">
            <span class="dispatch-label">预警类型:</span>
            <span class="dispatch-value">{{ currentWarning.type }}</span>
          </div>
          <div class="dispatch-row">
            <span class="dispatch-label">预警内容:</span>
            <span class="dispatch-value">{{ currentWarning.title }}</span>
          </div>
          <div class="dispatch-row">
            <span class="dispatch-label">发生位置:</span>
            <span class="dispatch-value">{{ currentWarning.location }}</span>
          </div>
          <div class="dispatch-row">
            <span class="dispatch-label">AI建议:</span>
            <span class="dispatch-value ai">{{ currentWarning.aiSuggestion }}</span>
          </div>
        </div>
        <el-divider />
        <el-form :model="dispatchForm" label-width="80px">
          <el-form-item label="处置人员">
            <el-select v-model="dispatchForm.handler" placeholder="选择处置人员" style="width: 100%">
              <el-option label="张三 (技术员)" value="zhangsan" />
              <el-option label="李四 (监管员)" value="lisi" />
              <el-option label="王五 (专家)" value="wangwu" />
            </el-select>
          </el-form-item>
          <el-form-item label="处置时限">
            <el-date-picker
              v-model="dispatchForm.deadline"
              type="datetime"
              placeholder="选择处置时限"
              style="width: 100%"
            />
          </el-form-item>
          <el-form-item label="处置说明">
            <el-input v-model="dispatchForm.description" type="textarea" :rows="3" placeholder="请输入处置说明" />
          </el-form-item>
          <el-form-item label="上传证据">
            <el-upload
              action="#"
              list-type="picture-card"
              :auto-upload="false"
              :on-change="handleEvidenceChange"
            >
              <el-icon><Plus /></el-icon>
            </el-upload>
          </el-form-item>
        </el-form>
      </div>
      <template #footer>
        <el-button @click="showDispatchDialog = false">取消</el-button>
        <el-button type="primary" @click="submitDispatch">确认派单</el-button>
      </template>
    </el-dialog>
    
    <el-dialog 
      v-model="showDrilldownDialog" 
      :title="drilldownTitle" 
      width="800px"
    >
      <div class="drilldown-content">
        <div ref="drilldownChartRef" class="drilldown-chart"></div>
        <div class="drilldown-table">
          <el-table :data="drilldownData" style="width: 100%" max-height="300">
            <el-table-column prop="name" label="名称" />
            <el-table-column prop="value" label="数值" />
            <el-table-column prop="status" label="状态">
              <template #default="{ row }">
                <el-tag :type="row.statusType" size="small">{{ row.status }}</el-tag>
              </template>
            </el-table-column>
            <el-table-column prop="updateTime" label="更新时间" width="150" />
          </el-table>
        </div>
      </div>
    </el-dialog>

    <!-- 养殖区域信息弹窗 -->
    <el-dialog 
      v-model="showFarmInfoDialog" 
      :title="farmInfoTitle" 
      width="700px"
      :before-close="handleFarmInfoClose"
      center
    >
      <div v-if="currentFarmInfo" class="farm-info-content">
        <el-row :gutter="20">
          <!-- 基本信息 -->
          <el-col :span="12">
            <el-card shadow="never" class="info-card">
              <template #header>
                <div class="card-header">
                  <span>基本信息</span>
                </div>
              </template>
              <el-descriptions :column="1" border>
                <el-descriptions-item label="基地名称">
                  <span class="farm-name">{{ currentFarmInfo.name || '未知基地' }}</span>
                </el-descriptions-item>
                <el-descriptions-item label="运行状态">
                  <el-tag 
                    :type="getFarmStatusTagType(currentFarmInfo.status)"
                    size="small"
                  >
                    {{ getFarmStatusText(currentFarmInfo.status) }}
                  </el-tag>
                </el-descriptions-item>
                <el-descriptions-item label="养殖面积">
                  {{ currentFarmInfo.area || 0 }} 亩
                </el-descriptions-item>
                <el-descriptions-item label="养殖密度">
                  {{ currentFarmInfo.density || 0 }}%
                </el-descriptions-item>
                <el-descriptions-item label="养殖品种">
                  {{ currentFarmInfo.species || '未知' }}
                </el-descriptions-item>
              </el-descriptions>
            </el-card>
          </el-col>

          <!-- 管理信息 -->
          <el-col :span="12">
            <el-card shadow="never" class="info-card">
              <template #header>
                <div class="card-header">
                  <span>管理信息</span>
                </div>
              </template>
              <el-descriptions :column="1" border>
                <el-descriptions-item label="负责人">
                  {{ currentFarmInfo.manager || '未知' }}
                </el-descriptions-item>
                <el-descriptions-item label="联系电话">
                  {{ currentFarmInfo.phone || '未知' }}
                </el-descriptions-item>
                <el-descriptions-item label="地址">
                  {{ currentFarmInfo.address || '未知' }}
                </el-descriptions-item>
                <el-descriptions-item label="水质状况">
                  {{ currentFarmInfo.waterQuality || '未知' }}
                </el-descriptions-item>
                <el-descriptions-item label="最后更新">
                  {{ formatDateTime(currentFarmInfo.lastUpdate) }}
                </el-descriptions-item>
              </el-descriptions>
            </el-card>
          </el-col>
        </el-row>

        <!-- 备注信息 -->
        <el-card shadow="never" class="notes-card" style="margin-top: 20px;">
          <template #header>
            <div class="card-header">
              <span>备注信息</span>
            </div>
          </template>
          <div class="notes-content">
            {{ currentFarmInfo.notes || '无备注信息' }}
          </div>
        </el-card>
      </div>
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="showFarmInfoDialog = false">关闭</el-button>
          <el-button type="primary" @click="handleFarmInfoAction">查看详情</el-button>
        </span>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, computed, onMounted, onUnmounted, watch, shallowRef, nextTick } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElNotification } from 'element-plus'
import * as echarts from 'echarts'
import { TiandituMap } from '@/router/tianditu.js'
import { 
  Location, Cpu, Position, Ship, VideoCamera, Odometer, 
  TrendCharts, Bell, Calendar, Warning, CircleCheck,
  DataAnalysis, Timer, PieChart, Grid, Picture, MapLocation,
  Search, Plus, Minus, RefreshRight, Close, Refresh,
  Download, ArrowRight, Monitor, User, Collection,
  OfficeBuilding, FullScreen, CloseBold, ArrowUp, ArrowDown
} from '@element-plus/icons-vue'

const router = useRouter()

const currentDate = ref('')
const currentTime = ref('')
const mapType = ref('satellite')
const deviceViewType = ref('all')
const operationViewMode = ref('pie')
const waterQualityView = ref('radar')
const waterQualityPond = ref('all')
const searchLocation = ref('')
const showDeviceLayer = ref(true)
const showAirDeviceLayer = ref(true)
const showWaterDeviceLayer = ref(true)
const showShoreDeviceLayer = ref(true)
const showWarningLayer = ref(false)
const showBoundaryLayer = ref(true)
const showHeatLayer = ref(false)
const showTrajectoryLayer = ref(false)
const selectedBaseInfo = ref(null)
const selectedPointInfo = ref(null)
const pointDetailTab = ref('realtime')
const tailwaterStatus = ref('normal')
const currentView = ref('supervision')
const isFullscreen = ref(false)
const showLegend = ref(true)
const showDispatchDialog = ref(false)
const showDrilldownDialog = ref(false)
const drilldownTitle = ref('')
const drilldownData = ref([])
const currentWarning = ref(null)

const showAirLayer = ref(true)
const showWaterLayer = ref(true)
const showShoreLayer = ref(true)

// 养殖区域信息弹窗相关数据
const showFarmInfoDialog = ref(false)
const currentFarmInfo = ref(null)
const farmInfoTitle = ref('养殖区域信息')

// 养殖区域信息弹窗处理方法
const handleFarmInfoShow = (event) => {
  const { properties, coordinates } = event.detail
  
  // 处理养殖区域信息
  currentFarmInfo.value = {
    name: properties.name || '未知养殖区域',
    status: properties.status || 'normal',
    area: properties.area || 0,
    density: properties.density || 0,
    species: properties.species || '未知',
    manager: properties.manager || '未知',
    phone: properties.phone || '未知',
    address: properties.address || '未知',
    waterQuality: properties.waterQuality || '未知',
    lastUpdate: properties.lastUpdate || new Date().toISOString(),
    notes: properties.notes || '无备注信息',
    coordinates: coordinates
  }
  
  // 显示弹窗
  showFarmInfoDialog.value = true
}

// 获取养殖状态标签类型
const getFarmStatusTagType = (status) => {
  switch (status) {
    case 'normal': return 'success'
    case 'warning': return 'warning'
    case 'danger': return 'danger'
    default: return 'info'
  }
}

// 获取养殖状态文本
const getFarmStatusText = (status) => {
  switch (status) {
    case 'normal': return '正常运营'
    case 'warning': return '需关注'
    case 'danger': return '预警中'
    default: return '未知'
  }
}

// 格式化日期时间
const formatDateTime = (dateString) => {
  if (!dateString) return '未知'
  try {
    const date = new Date(dateString)
    return date.toLocaleString('zh-CN')
  } catch (error) {
    return '未知'
  }
}

// 弹窗关闭处理
const handleFarmInfoClose = () => {
  showFarmInfoDialog.value = false
  currentFarmInfo.value = null
}

// 弹窗操作处理
const handleFarmInfoAction = () => {
  ElMessage.info('查看详情功能开发中...')
}

const dispatchForm = ref({
  handler: '',
  deadline: '',
  description: '',
  evidence: []
})

const overviewStats = ref({
  totalArea: 1280,
  totalPonds: 86,
  totalDevices: 143,
  warningCount: 12
})

const deviceQuickStats = ref([
  { label: '无人机', value: 3, type: 'air', icon: Position, offline: 0 },
  { label: '无人船', value: 2, type: 'water', icon: Ship, offline: 0 },
  { label: '摄像头', value: 45, type: 'shore', icon: VideoCamera, offline: 7 },
  { label: '传感器', value: 86, type: 'sensor', icon: Odometer, offline: 0 }
])

const filteredDeviceStats = computed(() => {
  if (deviceViewType.value === 'all') return deviceQuickStats.value
  return deviceQuickStats.value.filter(s => s.type === deviceViewType.value || (deviceViewType.value === 'shore' && s.type === 'sensor'))
})

const airDeviceCount = computed(() => deviceQuickStats.value.find(s => s.type === 'air')?.value || 0)
const waterDeviceCount = computed(() => deviceQuickStats.value.find(s => s.type === 'water')?.value || 0)
const shoreDeviceCount = computed(() => {
  const camera = deviceQuickStats.value.find(s => s.type === 'shore')
  const sensor = deviceQuickStats.value.find(s => s.type === 'sensor')
  return (camera?.value || 0) + (sensor?.value || 0)
})

const airDeviceOnline = computed(() => deviceQuickStats.value.find(s => s.type === 'air')?.value || 0)
const airDeviceTotal = computed(() => deviceQuickStats.value.find(s => s.type === 'air')?.value || 0)
const waterDeviceOnline = computed(() => deviceQuickStats.value.find(s => s.type === 'water')?.value || 0)
const waterDeviceTotal = computed(() => deviceQuickStats.value.find(s => s.type === 'water')?.value || 0)
const shoreDeviceOnline = computed(() => {
  const camera = deviceQuickStats.value.find(s => s.type === 'shore')
  const sensor = deviceQuickStats.value.find(s => s.type === 'sensor')
  return ((camera?.value || 0) - (camera?.offline || 0)) + ((sensor?.value || 0) - (sensor?.offline || 0))
})
const shoreDeviceTotal = computed(() => {
  const camera = deviceQuickStats.value.find(s => s.type === 'shore')
  const sensor = deviceQuickStats.value.find(s => s.type === 'sensor')
  return (camera?.value || 0) + (sensor?.value || 0)
})

const operationSummary = ref([
  { name: '投喂', value: 45, color: '#409EFF', trend: 5 },
  { name: '增氧', value: 38, color: '#67C23A', trend: -2 },
  { name: '检测', value: 22, color: '#E6A23C', trend: 8 },
  { name: '换水', value: 12, color: '#F56C6C', trend: 0 },
  { name: '用药', value: 8, color: '#9b59b6', trend: -5 },
  { name: '捕捞', value: 5, color: '#1abc9c', trend: 10 }
])

const todayActivities = ref([
  { name: '投喂', start: 5, duration: 10, color: '#409EFF' },
  { name: '增氧', start: 15, duration: 15, color: '#67C23A' },
  { name: '检测', start: 30, duration: 8, color: '#E6A23C' },
  { name: '换水', start: 40, duration: 12, color: '#F56C6C' },
  { name: '用药', start: 68, duration: 3, color: '#9b59b6' },
  { name: '投喂', start: 75, duration: 8, color: '#409EFF' },
  { name: '增氧', start: 85, duration: 8, color: '#67C23A' }
])

const activityTypes = ref([
  { name: '投喂', color: '#409EFF' },
  { name: '增氧', color: '#67C23A' },
  { name: '检测', color: '#E6A23C' },
  { name: '换水', color: '#F56C6C' },
  { name: '用药', color: '#9b59b6' },
  { name: '捕捞', color: '#1abc9c' }
])

const waterQualityIndicators = ref([
  { name: '溶解氧', value: 7.2, unit: 'mg/L', standard: '5-12', percent: 60, status: 'normal', statusText: '正常' },
  { name: '氨氮', value: 0.35, unit: 'mg/L', standard: '≤0.5', percent: 70, status: 'normal', statusText: '正常' },
  { name: 'pH值', value: 7.8, unit: '', standard: '6.5-8.5', percent: 65, status: 'normal', statusText: '正常' },
  { name: '亚硝酸盐', value: 0.15, unit: 'mg/L', standard: '≤0.2', percent: 75, status: 'normal', statusText: '正常' },
  { name: '浊度', value: 18, unit: 'NTU', standard: '≤30', percent: 60, status: 'normal', statusText: '正常' },
  { name: '水温', value: 26.5, unit: '℃', standard: '20-32', percent: 54, status: 'normal', statusText: '适宜' }
])

const waterQualityDataMap = {
  'all': {
    indicators: [
      { name: '溶解氧', value: 7.2, unit: 'mg/L', standard: '5-12', percent: 60, status: 'normal', statusText: '正常' },
      { name: '氨氮', value: 0.35, unit: 'mg/L', standard: '≤0.5', percent: 70, status: 'normal', statusText: '正常' },
      { name: 'pH值', value: 7.8, unit: '', standard: '6.5-8.5', percent: 65, status: 'normal', statusText: '正常' },
      { name: '亚硝酸盐', value: 0.15, unit: 'mg/L', standard: '≤0.2', percent: 75, status: 'normal', statusText: '正常' },
      { name: '浊度', value: 18, unit: 'NTU', standard: '≤30', percent: 60, status: 'normal', statusText: '正常' },
      { name: '水温', value: 26.5, unit: '℃', standard: '20-32', percent: 54, status: 'normal', statusText: '适宜' }
    ],
    radar: {
      current: [7.2, 7.8, 0.35, 0.15, 18, 26.5],
      standard: [8, 7.5, 0.3, 0.1, 15, 25]
    }
  },
  'hengxing-nansha': {
    indicators: [
      { name: '溶解氧', value: 6.8, unit: 'mg/L', standard: '5-12', percent: 56, status: 'normal', statusText: '正常' },
      { name: '氨氮', value: 0.42, unit: 'mg/L', standard: '≤0.5', percent: 84, status: 'warning', statusText: '偏高' },
      { name: 'pH值', value: 7.6, unit: '', standard: '6.5-8.5', percent: 61, status: 'normal', statusText: '正常' },
      { name: '亚硝酸盐', value: 0.18, unit: 'mg/L', standard: '≤0.2', percent: 90, status: 'warning', statusText: '偏高' },
      { name: '浊度', value: 22, unit: 'NTU', standard: '≤30', percent: 73, status: 'normal', statusText: '正常' },
      { name: '水温', value: 27.2, unit: '℃', standard: '20-32', percent: 57, status: 'normal', statusText: '适宜' }
    ],
    radar: {
      current: [6.8, 7.6, 0.42, 0.18, 22, 27.2],
      standard: [8, 7.5, 0.3, 0.1, 15, 25]
    }
  },
  'taier-shunde': {
    indicators: [
      { name: '溶解氧', value: 7.5, unit: 'mg/L', standard: '5-12', percent: 63, status: 'normal', statusText: '正常' },
      { name: '氨氮', value: 0.28, unit: 'mg/L', standard: '≤0.5', percent: 56, status: 'normal', statusText: '正常' },
      { name: 'pH值', value: 8.0, unit: '', standard: '6.5-8.5', percent: 75, status: 'normal', statusText: '正常' },
      { name: '亚硝酸盐', value: 0.12, unit: 'mg/L', standard: '≤0.2', percent: 60, status: 'normal', statusText: '正常' },
      { name: '浊度', value: 15, unit: 'NTU', standard: '≤30', percent: 50, status: 'normal', statusText: '正常' },
      { name: '水温', value: 25.8, unit: '℃', standard: '20-32', percent: 51, status: 'normal', statusText: '适宜' }
    ],
    radar: {
      current: [7.5, 8.0, 0.28, 0.12, 15, 25.8],
      standard: [8, 7.5, 0.3, 0.1, 15, 25]
    }
  },
  'foshan-nanhai': {
    indicators: [
      { name: '溶解氧', value: 8.2, unit: 'mg/L', standard: '5-12', percent: 68, status: 'normal', statusText: '良好' },
      { name: '氨氮', value: 0.25, unit: 'mg/L', standard: '≤0.5', percent: 50, status: 'normal', statusText: '正常' },
      { name: 'pH值', value: 7.4, unit: '', standard: '6.5-8.5', percent: 59, status: 'normal', statusText: '正常' },
      { name: '亚硝酸盐', value: 0.10, unit: 'mg/L', standard: '≤0.2', percent: 50, status: 'normal', statusText: '正常' },
      { name: '浊度', value: 12, unit: 'NTU', standard: '≤30', percent: 40, status: 'normal', statusText: '良好' },
      { name: '水温', value: 24.5, unit: '℃', standard: '20-32', percent: 47, status: 'normal', statusText: '适宜' }
    ],
    radar: {
      current: [8.2, 7.4, 0.25, 0.10, 12, 24.5],
      standard: [8, 7.5, 0.3, 0.1, 15, 25]
    }
  },
  'zhaoqing-gaoyao': {
    indicators: [
      { name: '溶解氧', value: 5.2, unit: 'mg/L', standard: '5-12', percent: 43, status: 'error', statusText: '偏低' },
      { name: '氨氮', value: 0.45, unit: 'mg/L', standard: '≤0.5', percent: 90, status: 'warning', statusText: '偏高' },
      { name: 'pH值', value: 7.2, unit: '', standard: '6.5-8.5', percent: 58, status: 'normal', statusText: '正常' },
      { name: '亚硝酸盐', value: 0.22, unit: 'mg/L', standard: '≤0.2', percent: 100, status: 'error', statusText: '超标' },
      { name: '浊度', value: 28, unit: 'NTU', standard: '≤30', percent: 93, status: 'warning', statusText: '偏高' },
      { name: '水温', value: 28.5, unit: '℃', standard: '20-32', percent: 61, status: 'normal', statusText: '适宜' }
    ],
    radar: {
      current: [5.2, 7.2, 0.45, 0.22, 28, 28.5],
      standard: [8, 7.5, 0.3, 0.1, 15, 25]
    }
  },
  'guangzhou-panyu': {
    indicators: [
      { name: '溶解氧', value: 7.8, unit: 'mg/L', standard: '5-12', percent: 65, status: 'normal', statusText: '正常' },
      { name: '氨氮', value: 0.32, unit: 'mg/L', standard: '≤0.5', percent: 64, status: 'normal', statusText: '正常' },
      { name: 'pH值', value: 7.9, unit: '', standard: '6.5-8.5', percent: 70, status: 'normal', statusText: '正常' },
      { name: '亚硝酸盐', value: 0.14, unit: 'mg/L', standard: '≤0.2', percent: 70, status: 'normal', statusText: '正常' },
      { name: '浊度', value: 16, unit: 'NTU', standard: '≤30', percent: 53, status: 'normal', statusText: '正常' },
      { name: '水温', value: 26.8, unit: '℃', standard: '20-32', percent: 55, status: 'normal', statusText: '适宜' }
    ],
    radar: {
      current: [7.8, 7.9, 0.32, 0.14, 16, 26.8],
      standard: [8, 7.5, 0.3, 0.1, 15, 25]
    }
  }
}

const tailwaterStats = ref([
  { name: 'COD', value: '38.5', standard: '≤50', status: 'normal' },
  { name: '氨氮', value: '1.2', standard: '≤5', status: 'normal' },
  { name: '总磷', value: '0.45', standard: '≤1', status: 'normal' },
  { name: 'SS', value: '25', standard: '≤70', status: 'normal' }
])

const warningList = ref([
  { 
    id: 1, 
    level: 'danger', 
    type: '水质预警', 
    title: '溶解氧过低警报', 
    location: '恒兴南沙基地-3号塘', 
    time: '5分钟前',
    aiSuggestion: '溶解氧过低，建议立即开启增氧机，持续监测至恢复正常水平',
    relatedDevices: ['增氧机-03', '溶解氧传感器-03'],
    pondId: 'pond3'
  },
  { 
    id: 2, 
    level: 'warning', 
    type: '设备预警', 
    title: '氨氮传感器异常', 
    location: '太二顺德基地-1号塘', 
    time: '15分钟前',
    aiSuggestion: '传感器读数异常波动，建议检查设备连接并校准',
    relatedDevices: ['氨氮传感器-01'],
    pondId: 'pond1'
  },
  { 
    id: 3, 
    level: 'warning', 
    type: '行为预警', 
    title: '疑似违规投饵', 
    location: '肇庆高要基地-5号塘', 
    time: '30分钟前',
    aiSuggestion: '检测到非标准时段投饵行为，建议核实养殖计划',
    relatedDevices: ['摄像头-CAM05'],
    pondId: 'pond5'
  },
  { 
    id: 4, 
    level: 'info', 
    type: '设备预警', 
    title: '岸基摄像头离线', 
    location: '恒兴南沙基地-CAM023', 
    time: '1小时前',
    aiSuggestion: '设备离线超过1小时，建议检查网络连接或设备电源',
    relatedDevices: ['摄像头-CAM023'],
    pondId: null
  },
  { 
    id: 5, 
    level: 'info', 
    type: '水质预警', 
    title: 'pH值波动提醒', 
    location: '太二南海基地-2号塘', 
    time: '2小时前',
    aiSuggestion: 'pH值波动较大，建议检查水源并适当调节',
    relatedDevices: ['pH传感器-02'],
    pondId: 'pond2'
  }
])

const deviceList = ref([
  { type: 'drone', name: '无人机', icon: Position, online: 3, total: 3, status: 'online', statusText: '在线', layer: 'air' },
  { type: 'boat', name: '无人船', icon: Ship, online: 2, total: 2, status: 'online', statusText: '在线', layer: 'water' },
  { type: 'camera', name: '岸基摄像头', icon: VideoCamera, online: 45, total: 52, status: 'warning', statusText: '部分离线', layer: 'shore' },
  { type: 'sensor', name: '水质传感器', icon: Odometer, online: 86, total: 86, status: 'online', statusText: '在线', layer: 'shore' },
  { type: 'sonar', name: '水下声呐', icon: DataAnalysis, online: 5, total: 6, status: 'warning', statusText: '部分离线', layer: 'water' }
])

const activeWarningCount = computed(() => warningList.value.filter(w => w.level === 'danger' || w.level === 'warning').length)
const normalPondCount = computed(() => 72)
const baseCount = computed(() => 5)

const deviceDistributionRef = ref(null)
const operationChartRef = ref(null)
const waterQualityChartRef = ref(null)
const mapChartRef = ref(null)
const tailwaterChartRef = ref(null)
const speciesChartRef = ref(null)
const activitySpaceRef = ref(null)
const pointHistoryChartRef = ref(null)
const drilldownChartRef = ref(null)

const deviceDistributionChart = shallowRef(null)
const operationChart = shallowRef(null)
const waterQualityChart = shallowRef(null)
const mapChart = shallowRef(null)
const tailwaterChart = shallowRef(null)
const speciesChart = shallowRef(null)
const heatmapChart = shallowRef(null)
const activitySpaceChart = shallowRef(null)
const pointHistoryChart = shallowRef(null)
const drilldownChart = shallowRef(null)

// 天地图实例
let tiandituMap = null

// 天地图配置
let tiandituConfig = {
  containerId: 'tianditu-map',
  center: { lon: 113.2644, lat: 23.1291 }, // 广州中心
  zoom: 10,
  zones: []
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
      tiandituConfig.tk = config.tianditu.tk
      console.log('水族馆天地图API密钥加载成功')
    } else {
      throw new Error('配置文件中未找到天地图API密钥')
    }
  } catch (error) {
    console.error('加载水族馆天地图配置失败:', error)
    // 使用默认密钥作为备选方案
    console.warn('水族馆使用默认API密钥')
  }
}

// 卫星影像控制
const showSatelliteLayer = ref(true) // 默认显示卫星影像
const showLabelLayer = ref(true)    // 默认显示标注

const selectedIndicator = ref(null)

const updateTime = () => {
  const now = new Date()
  currentDate.value = now.toLocaleDateString('zh-CN', { year: 'numeric', month: '2-digit', day: '2-digit', weekday: 'long' })
  currentTime.value = now.toLocaleTimeString('zh-CN', { hour: '2-digit', minute: '2-digit', second: '2-digit' })
}

const handleViewSwitch = (view) => {
  if (view === 'farmer') {
    router.push('/farmer-dashboard')
  } else if (view === 'expert') {
    router.push('/expert-dashboard')
  }
}

const handleStatDrilldown = (type) => {
  drilldownTitle.value = {
    area: '养殖面积详情',
    ponds: '塘口数量详情',
    devices: '感知设备详情',
    warnings: '预警事件详情'
  }[type]
  
  // 生成实时时间
  const now = new Date()
  const beijingTime = new Date(now.getTime() + (8 * 60 * 60 * 1000))
  const formattedTime = beijingTime.toLocaleString('zh-CN', { 
    year: 'numeric', 
    month: '2-digit', 
    day: '2-digit',
    hour: '2-digit', 
    minute: '2-digit', 
    second: '2-digit'
  })
  
  drilldownData.value = {
    area: [
      { name: '恒兴南沙基地', value: '500亩', status: '正常', statusType: 'success', updateTime: formattedTime },
      { name: '太二顺德基地', value: '300亩', status: '正常', statusType: 'success', updateTime: formattedTime },
      { name: '佛山南海基地', value: '200亩', status: '预警', statusType: 'warning', updateTime: formattedTime },
      { name: '肇庆高要基地', value: '180亩', status: '正常', statusType: 'success', updateTime: formattedTime },
      { name: '广州番禺基地', value: '100亩', status: '异常', statusType: 'danger', updateTime: formattedTime }
    ],
    ponds: [
      { name: '恒兴南沙基地', value: '20口', status: '正常', statusType: 'success', updateTime: formattedTime },
      { name: '太二顺德基地', value: '15口', status: '正常', statusType: 'success', updateTime: formattedTime },
      { name: '佛山南海基地', value: '12口', status: '预警', statusType: 'warning', updateTime: formattedTime },
      { name: '肇庆高要基地', value: '24口', status: '正常', statusType: 'success', updateTime: formattedTime },
      { name: '广州番禺基地', value: '15口', status: '异常', statusType: 'danger', updateTime: formattedTime }
    ],
    devices: [
      { name: '无人机', value: '3台', status: '在线', statusType: 'success', updateTime: formattedTime },
      { name: '无人船', value: '2台', status: '在线', statusType: 'success', updateTime: formattedTime },
      { name: '岸基摄像头', value: '52台', status: '部分离线', statusType: 'warning', updateTime: formattedTime },
      { name: '水质传感器', value: '86台', status: '在线', statusType: 'success', updateTime: formattedTime },
      { name: '水下声呐', value: '6台', status: '部分离线', statusType: 'warning', updateTime: formattedTime }
    ],
    warnings: [
      { name: '溶解氧过低警报', value: '危险', status: '待处理', statusType: 'danger', updateTime: '5分钟前' },
      { name: '氨氮传感器异常', value: '警告', status: '待处理', statusType: 'warning', updateTime: '15分钟前' },
      { name: '疑似违规投饵', value: '警告', status: '待处理', statusType: 'warning', updateTime: '30分钟前' },
      { name: '岸基摄像头离线', value: '提示', status: '待处理', statusType: 'info', updateTime: '1小时前' },
      { name: 'pH值波动提醒', value: '提示', status: '待处理', statusType: 'info', updateTime: '2小时前' }
    ]
  }[type]
  
  showDrilldownDialog.value = true
  nextTick(() => {
    initDrilldownChart(type)
  })
}

const initDrilldownChart = (type) => {
  if (!drilldownChartRef.value) return
  if (drilldownChart.value) {
    drilldownChart.value.dispose()
  }
  drilldownChart.value = echarts.init(drilldownChartRef.value)
  
  const chartData = {
    area: {
      labels: ['恒兴南沙', '太二顺德', '佛山南海', '肇庆高要', '广州番禺'],
      values: [500, 300, 200, 180, 100]
    },
    ponds: {
      labels: ['恒兴南沙', '太二顺德', '佛山南海', '肇庆高要', '广州番禺'],
      values: [20, 15, 12, 24, 15]
    },
    devices: {
      labels: ['无人机', '无人船', '摄像头', '传感器', '声呐'],
      values: [3, 2, 52, 86, 6]
    },
    warnings: {
      labels: ['水质预警', '设备预警', '行为预警', '设备预警', '水质预警'],
      values: [3, 5, 2, 1, 1]
    }
  }
  
  const data = chartData[type]
  
  drilldownChart.value.setOption({
    tooltip: { trigger: 'axis', backgroundColor: 'rgba(13, 35, 57, 0.95)', borderColor: '#409EFF', textStyle: { color: '#fff' } },
    grid: { left: '15%', right: '5%', bottom: '15%', top: '10%' },
    xAxis: { type: 'category', data: data.labels, axisLine: { lineStyle: { color: '#409EFF' } }, axisLabel: { color: '#909399', fontSize: 11 } },
    yAxis: { type: 'value', axisLine: { show: false }, splitLine: { lineStyle: { color: 'rgba(64, 158, 255, 0.1)' } }, axisLabel: { color: '#909399' } },
    series: [{
      type: 'bar',
      data: data.values,
      itemStyle: { 
        color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
          { offset: 0, color: '#409EFF' },
          { offset: 1, color: '#1a4a7a' }
        ]),
        borderRadius: [4, 4, 0, 0]
      },
      label: { show: true, position: 'top', color: '#fff', fontSize: 11 }
    }]
  })
}

const handleIndicatorClick = (indicator) => {
  selectedIndicator.value = indicator.name
  
  if (mapChart.value) {
    const highlightPonds = []
    if (indicator.status !== 'normal') {
      highlightPonds.push('广州番禺')
    }
    
    mapChart.value.setOption({
      series: [{
        type: 'effectScatter',
        data: mapChart.value.getOption().series[0].data.map(item => ({
          ...item,
          itemStyle: {
            ...item.itemStyle,
            borderWidth: highlightPonds.includes(item.name) ? 3 : 0,
            borderColor: '#F56C6C'
          }
        }))
      }]
    })
    
    if (highlightPonds.length > 0) {
      ElMessage.warning(`${indicator.name}异常塘口: ${highlightPonds.join('、')}`)
    }
  }
}

const handleOperationFilter = (operationName) => {
  ElMessage.info(`筛选${operationName}相关数据`)
}

const handleDeviceDrilldown = (device) => {
  handleStatDrilldown('devices')
}

const handleWarningClick = (warning) => {
  if (warning.pondId) {
    selectedBaseInfo.value = {
      name: warning.location.split('-')[0],
      area: 500,
      ponds: 20,
      species: '生鱼/罗虾',
      status: warning.level === 'danger' ? 'danger' : 'warning',
      statusText: warning.level === 'danger' ? '异常' : '预警',
      airDevice: 1,
      waterDevice: 1,
      shoreDevice: 15
    }
  }
}

const handleWarningDispatch = (warning) => {
  currentWarning.value = warning
  showDispatchDialog.value = true
}

const handleEvidenceChange = (file) => {
  dispatchForm.value.evidence.push(file)
}

const submitDispatch = () => {
  if (!dispatchForm.value.handler) {
    ElMessage.warning('请选择处置人员')
    return
  }
  
  ElMessage.success('派单成功，已通知相关人员')
  showDispatchDialog.value = false
  
  dispatchForm.value = {
    handler: '',
    deadline: '',
    description: '',
    evidence: []
  }
}

const handleMapClick = (params) => {
  if (params.componentType === 'series' && params.seriesType === 'effectScatter') {
    selectedPointInfo.value = {
      name: params.name,
      realtimeData: [
        { name: '溶解氧', value: '7.2', unit: 'mg/L', status: 'normal', statusText: '正常' },
        { name: '氨氮', value: '0.35', unit: 'mg/L', status: 'normal', statusText: '正常' },
        { name: 'pH值', value: '7.8', unit: '', status: 'normal', statusText: '正常' },
        { name: '水温', value: '26.5', unit: '℃', status: 'normal', statusText: '适宜' },
        { name: '浊度', value: '18', unit: 'NTU', status: 'normal', statusText: '正常' },
        { name: '亚硝酸盐', value: '0.15', unit: 'mg/L', status: 'normal', statusText: '正常' }
      ],
      devices: [
        { id: 1, name: '溶解氧传感器-01', icon: Odometer, layer: 'shore', status: 'online', statusText: '在线' },
        { id: 2, name: '摄像头-CAM01', icon: VideoCamera, layer: 'shore', status: 'online', statusText: '在线' },
        { id: 3, name: '无人机-UAV01', icon: Position, layer: 'air', status: 'online', statusText: '巡航中' },
        { id: 4, name: '无人船-USV01', icon: Ship, layer: 'water', status: 'online', statusText: '采样中' }
      ]
    }
    
    nextTick(() => {
      initPointHistoryChart()
    })
  }
}

const initPointHistoryChart = () => {
  if (!pointHistoryChartRef.value) return
  if (pointHistoryChart.value) {
    pointHistoryChart.value.dispose()
  }
  pointHistoryChart.value = echarts.init(pointHistoryChartRef.value)
  
  const hours = Array.from({ length: 24 }, (_, i) => `${i}:00`)
  
  pointHistoryChart.value.setOption({
    tooltip: { trigger: 'axis', backgroundColor: 'rgba(13, 35, 57, 0.95)', borderColor: '#409EFF', textStyle: { color: '#fff' } },
    legend: { data: ['溶解氧', 'pH值', '氨氮'], textStyle: { color: '#909399' }, top: '2%' },
    grid: { left: '10%', right: '5%', bottom: '15%', top: '20%' },
    xAxis: { type: 'category', data: hours, axisLine: { lineStyle: { color: '#409EFF' } }, axisLabel: { color: '#909399', fontSize: 9, interval: 3 } },
    yAxis: { type: 'value', axisLine: { show: false }, splitLine: { lineStyle: { color: 'rgba(64, 158, 255, 0.1)' } }, axisLabel: { color: '#909399' } },
    series: [
      { name: '溶解氧', type: 'line', smooth: true, symbol: 'none', lineStyle: { color: '#409EFF', width: 2 }, data: Array.from({ length: 24 }, () => 6 + Math.random() * 3) },
      { name: '氨氮', type: 'line', smooth: true, symbol: 'none', lineStyle: { color: '#67C23A', width: 2 }, data: Array.from({ length: 24 }, () => 0.2 + Math.random() * 0.4) },
      { name: 'pH值', type: 'line', smooth: true, symbol: 'none', lineStyle: { color: '#E6A23C', width: 2 }, data: Array.from({ length: 24 }, () => 7 + Math.random() * 1.5) }
    ]
  })
}

// 处理搜索建议选择
const handleSearchSelect = (item) => {
  if (tiandituMap && tiandituMap.map) {
    // 调用天地图定位方法
    tiandituMap.searchAndLocate(item.value, item.lon, item.lat, item.zoom, item.type, item.farmData)
    ElMessage.success(`已定位到: ${item.value}`)
  } else {
    ElMessage.warning('地图未初始化')
  }
}

const handleSearch = () => {
  if (searchLocation.value) {
    // 在搜索数据中查找匹配项
    const matchedItem = searchData.value.find(item => 
      item.value.toLowerCase() === searchLocation.value.toLowerCase()
    )
    
    if (matchedItem) {
      // 如果找到匹配项，进行定位
      handleSearchSelect(matchedItem)
    } else {
      // 如果没有精确匹配，使用默认搜索逻辑
      if (tiandituMap && tiandituMap.map) {
        tiandituMap.searchAndLocate(searchLocation.value)
      } else {
        ElMessage.warning('地图未初始化')
      }
    }
  }
}

// 搜索建议查询
const querySearch = async (queryString, cb) => {
  if (!queryString) {
    cb([])
    return
  }
  
  // 获取养殖基地搜索结果
  const farmResults = searchData.value.filter(item => 
    item.value.toLowerCase().includes(queryString.toLowerCase())
  )
  
  // 返回前10条结果
  cb(farmResults.slice(0, 10))
}
// 搜索数据（动态从fish-farms.geojson获取养殖基地名称）
const searchData = ref([])

// 加载养殖基地搜索数据
const loadFarmSearchData = async () => {
  try {
    const response = await fetch('/data/fish-farms.geojson')
    const geojsonData = await response.json()
    
    // 将养殖基地数据转换为搜索数据格式
    searchData.value = geojsonData.features.map(farm => ({
      value: farm.properties.name,
      lon: farm.geometry.coordinates[0],
      lat: farm.geometry.coordinates[1],
      zoom: 14,
      type: 'farm',
      farmData: farm.properties
    }))
    
    console.log('养殖基地搜索数据加载成功，共', searchData.value.length, '个基地')
  } catch (error) {
    console.error('加载养殖基地搜索数据失败:', error)
    searchData.value = []
  }
}
// 获取养殖基地搜索结果
const getFarmSearchResults = async (keyword) => {
  try {
    // 加载养殖基地数据
    const response = await fetch('/data/fish-farms.geojson')
    const geojsonData = await response.json()
    
    // 过滤养殖基地
    return geojsonData.features
      .filter(farm => 
        farm.properties.name.toLowerCase().includes(keyword.toLowerCase())
      )
      .map(farm => ({
        value: farm.properties.name,
        lon: farm.geometry.coordinates[0],
        lat: farm.geometry.coordinates[1],
        zoom: 14,
        type: 'farm',
        farmData: farm.properties
      }))
  } catch (error) {
    console.error('加载养殖基地数据失败:', error)
    return []
  }
}

// 切换设备图层显示
const toggleDeviceLayer = (type) => {
  if (!tiandituMap) return
  
  switch (type) {
    case 'all':
      // 控制全部设备图层
      tiandituMap.setDeviceLayerVisible('air', showDeviceLayer.value)
      tiandituMap.setDeviceLayerVisible('water', showDeviceLayer.value)
      tiandituMap.setDeviceLayerVisible('shore', showDeviceLayer.value)
      // 同步子选项状态
      showAirDeviceLayer.value = showDeviceLayer.value
      showWaterDeviceLayer.value = showDeviceLayer.value
      showShoreDeviceLayer.value = showDeviceLayer.value
      break
    case 'air':
      tiandituMap.setDeviceLayerVisible('air', showAirDeviceLayer.value)
      // 更新全部设备状态
      updateAllDeviceLayerStatus()
      break
    case 'water':
      tiandituMap.setDeviceLayerVisible('water', showWaterDeviceLayer.value)
      updateAllDeviceLayerStatus()
      break
    case 'shore':
      tiandituMap.setDeviceLayerVisible('shore', showShoreDeviceLayer.value)
      updateAllDeviceLayerStatus()
      break
  }
}

// 更新全部设备图层状态
const updateAllDeviceLayerStatus = () => {
  showDeviceLayer.value = showAirDeviceLayer.value && showWaterDeviceLayer.value && showShoreDeviceLayer.value
}

// 处理设备图层下拉菜单命令
const handleDeviceLayerCommand = (command) => {
  switch (command) {
    case 'all':
      // 切换全部设备状态
      showDeviceLayer.value = !showDeviceLayer.value
      // 同步子选项状态
      showAirDeviceLayer.value = showDeviceLayer.value
      showWaterDeviceLayer.value = showDeviceLayer.value
      showShoreDeviceLayer.value = showDeviceLayer.value
      toggleDeviceLayer('all')
      break
    case 'air':
      showAirDeviceLayer.value = !showAirDeviceLayer.value
      // 如果开启单个设备，确保全部设备状态正确
      if (showAirDeviceLayer.value) {
        showDeviceLayer.value = showAirDeviceLayer.value && showWaterDeviceLayer.value && showShoreDeviceLayer.value
      }
      toggleDeviceLayer('air')
      break
    case 'water':
      showWaterDeviceLayer.value = !showWaterDeviceLayer.value
      if (showWaterDeviceLayer.value) {
        showDeviceLayer.value = showAirDeviceLayer.value && showWaterDeviceLayer.value && showShoreDeviceLayer.value
      }
      toggleDeviceLayer('water')
      break
    case 'shore':
      showShoreDeviceLayer.value = !showShoreDeviceLayer.value
      if (showShoreDeviceLayer.value) {
        showDeviceLayer.value = showAirDeviceLayer.value && showWaterDeviceLayer.value && showShoreDeviceLayer.value
      }
      toggleDeviceLayer('shore')
      break
  }
}

const refreshAllData = () => {
  ElMessage.success('数据刷新成功')
  initAllCharts()
}

const exportReport = () => {
  ElMessage.success('报表导出中...')
}

const toggleFullscreen = () => {
  isFullscreen.value = !isFullscreen.value
  if (isFullscreen.value) {
    document.documentElement.requestFullscreen?.()
  } else {
    document.exitFullscreen?.()
  }
  nextTick(() => {
    initAllCharts()
    setTimeout(() => {
      initAllCharts()
    }, 300)
  })
}

const refreshDevices = () => {
  ElMessage.success('设备状态已刷新')
}

const viewBaseDetail = () => {
  if (selectedBaseInfo.value) {
    ElMessage.info(`查看${selectedBaseInfo.value.name}详情`)
  }
}

const viewBaseHistory = () => {
  if (selectedBaseInfo.value) {
    ElMessage.info(`查看${selectedBaseInfo.value.name}历史数据`)
  }
}

// 缩放地图（+）
const zoomIn = () => {
  if (tiandituMap && tiandituMap.map) {
    // 使用天地图的缩放功能 - 修复方法名
    const currentZoom = tiandituMap.map.getZoom()
    const maxZoom = tiandituMap.map.getMaxZoom ? tiandituMap.map.getMaxZoom() : 18
    if (currentZoom < maxZoom) {
      tiandituMap.map.setZoom(currentZoom + 1)  // 修复：zoomTo → setZoom
    } else {
      ElMessage.warning('已放大到最大级别')
    }
  } else if (mapChart) {
    // 回退到ECharts缩放
    const option = mapChart.getOption()
    const currentZoom = option.geo[0].zoom || 1
    mapChart.setOption({
      geo: [{ zoom: currentZoom + 0.5 }]
    })
  }
}

// 缩小地图（-）
const zoomOut = () => {
  if (tiandituMap && tiandituMap.map) {
    // 使用天地图的缩放功能 - 修复方法名
    const currentZoom = tiandituMap.map.getZoom()
    const minZoom = tiandituMap.map.getMinZoom ? tiandituMap.map.getMinZoom() : 1
    if (currentZoom > minZoom) {
      tiandituMap.map.setZoom(currentZoom - 1)  // 修复：zoomTo → setZoom
    } else {
      ElMessage.warning('已缩小到最小级别')
    }
  } else if (mapChart) {
    // 回退到ECharts缩放
    const option = mapChart.getOption()
    const currentZoom = option.geo[0].zoom || 1
    mapChart.setOption({
      geo: [{ zoom: Math.max(0.5, currentZoom - 0.5) }]
    })
  }
}

// 重置地图（刷新）
const resetMap = () => {
  if (tiandituMap && tiandituMap.map) {
    // 使用天地图的重置功能
    const center = new window.T.LngLat(tiandituConfig.center.lon, tiandituConfig.center.lat)
    tiandituMap.map.centerAndZoom(center, tiandituConfig.zoom)
  } else if (mapChart) {
    // 回退到ECharts重置
    mapChart.setOption({
      geo: [{
        center: [113.2, 22.9],
        zoom: 7
      }]
    })
  }
}

const initDeviceDistributionChart = () => {
  if (!deviceDistributionRef.value) return
  if (deviceDistributionChart.value) {
    deviceDistributionChart.value.dispose()
  }
  deviceDistributionChart.value = echarts.init(deviceDistributionRef.value)
  
  const hours = Array.from({ length: 24 }, (_, i) => `${i}:00`)
  const deviceTypes = ['无人机', '无人船', '摄像头', '传感器', '声呐']
  
  const generateData = () => {
    const data = []
    deviceTypes.forEach((type, i) => {
      for (let j = 0; j < 24; j++) {
        const baseValue = type === '传感器' ? 80 : type === '摄像头' ? 45 : 3
        data.push([j, i, baseValue + Math.floor(Math.random() * 10)])
      }
    })
    return data
  }
  
  deviceDistributionChart.value.setOption({
    tooltip: {
      position: 'top',
      backgroundColor: 'rgba(13, 35, 57, 0.95)',
      borderColor: '#409EFF',
      textStyle: { color: '#fff' },
      formatter: (params) => `${deviceTypes[params.value[1]]}<br/>${hours[params.value[0]]}<br/>在线数: ${params.value[2]}`
    },
    grid: { left: '15%', right: '5%', top: '5%', bottom: '20%' },
    xAxis: {
      type: 'category',
      data: hours.filter((_, i) => i % 4 === 0),
      axisLine: { lineStyle: { color: '#409EFF' } },
      axisLabel: { color: '#909399', fontSize: 9, interval: 0 },
      splitArea: { show: true, areaStyle: { color: ['rgba(64, 158, 255, 0.02)', 'rgba(64, 158, 255, 0.05)'] } }
    },
    yAxis: {
      type: 'category',
      data: deviceTypes,
      axisLine: { lineStyle: { color: '#409EFF' } },
      axisLabel: { color: '#909399', fontSize: 10 }
    },
    visualMap: {
      min: 0, max: 100, calculable: true, orient: 'horizontal', left: 'center', bottom: '2%',
      itemWidth: 10, itemHeight: 60,
      inRange: { color: ['#0d1b2a', '#1a4a7a', '#2d7fcf', '#409EFF', '#67C23A'] },
      textStyle: { color: '#909399', fontSize: 10 }
    },
    series: [{
      name: '设备分布', type: 'heatmap', data: generateData(), label: { show: false },
      emphasis: { itemStyle: { shadowBlur: 10, shadowColor: 'rgba(0, 0, 0, 0.5)' } }
    }]
  })
}

const initOperationChart = () => {
  if (!operationChartRef.value) return
  if (operationChart.value) {
    operationChart.value.dispose()
  }
  operationChart.value = echarts.init(operationChartRef.value)
  
  const data = [
    { value: 45, name: '投喂', itemStyle: { color: '#409EFF' } },
    { value: 38, name: '增氧', itemStyle: { color: '#67C23A' } },
    { value: 22, name: '检测', itemStyle: { color: '#E6A23C' } },
    { value: 12, name: '换水', itemStyle: { color: '#F56C6C' } },
    { value: 8, name: '用药', itemStyle: { color: '#9b59b6' } },
    { value: 5, name: '捕捞', itemStyle: { color: '#1abc9c' } }
  ]
  
  if (operationViewMode.value === 'pie') {
    operationChart.value.setOption({
      tooltip: { 
        trigger: 'item', 
        backgroundColor: 'rgba(13, 35, 57, 0.95)', 
        borderColor: '#409EFF', 
        textStyle: { color: '#fff' }, 
        formatter: '{b}: {c}次 ({d}%)',
        padding: 10,
        borderWidth: 1,
        borderRadius: 4
      },
      legend: {
        orient: 'horizontal',
        bottom: '5%',
        left: 'center',
        textStyle: {
          color: '#909399',
          fontSize: 9
        },
        itemWidth: 10,
        itemHeight: 10,
        itemGap: 12
      },
      series: [{
        type: 'pie', 
        radius: ['40%', '70%'], 
        center: ['50%', '45%'], 
        roseType: 'radius',
        itemStyle: {
          borderRadius: 8,
          borderColor: '#0d1b2a',
          borderWidth: 2,
          shadowBlur: 10,
          shadowColor: 'rgba(0, 0, 0, 0.3)'
        },
        label: {
          show: false
        },
        labelLine: {
          show: false
        },
        emphasis: {
          label: {
            show: true,
            fontSize: 12,
            fontWeight: 'bold',
            color: '#fff'
          },
          itemStyle: {
            shadowBlur: 20,
            shadowColor: 'rgba(0, 0, 0, 0.5)',
            scale: 1.1
          }
        },
        animationType: 'scale',
        animationEasing: 'elasticOut',
        animationDelay: function(idx) {
          return idx * 100;
        },
        data: data
      }]
    })
  } else {
    operationChart.value.setOption({
      tooltip: { trigger: 'axis', backgroundColor: 'rgba(13, 35, 57, 0.95)', borderColor: '#409EFF', textStyle: { color: '#fff' }, axisPointer: { type: 'shadow' } },
      grid: { left: '8%', right: '5%', bottom: '10%', top: '10%' },
      xAxis: { type: 'value', axisLine: { show: false }, splitLine: { lineStyle: { color: 'rgba(64, 158, 255, 0.1)' } }, axisLabel: { color: '#909399' } },
      yAxis: { type: 'category', data: data.map(d => d.name).reverse(), axisLine: { lineStyle: { color: '#409EFF' } }, axisLabel: { color: '#909399', fontSize: 10 } },
      series: [{ type: 'bar', data: data.map(d => ({ value: d.value, itemStyle: d.itemStyle })).reverse(), barWidth: '50%', itemStyle: { borderRadius: [0, 4, 4, 0] }, label: { show: true, position: 'right', color: '#fff', fontSize: 10 } }]
    })
  }
}

const initWaterQualityChart = () => {
  if (!waterQualityChartRef.value) return
  if (waterQualityChart.value) {
    waterQualityChart.value.dispose()
  }
  waterQualityChart.value = echarts.init(waterQualityChartRef.value)
  
  if (waterQualityView.value === 'radar') {
    const currentData = waterQualityDataMap[waterQualityPond.value] || waterQualityDataMap['all']
    waterQualityChart.value.setOption({
      tooltip: { trigger: 'item', backgroundColor: 'rgba(13, 35, 57, 0.95)', borderColor: '#409EFF', textStyle: { color: '#fff' } },
      legend: { 
        data: ['当前值', '标准值'], 
        textStyle: { 
          color: '#909399',
          fontSize: 12,
          fontWeight: '500'
        }, 
        top: '33%', 
        right: '1%',
        orient: 'vertical',
        itemWidth: 12,
        itemHeight: 12,
        padding: [0, 20],
        backgroundColor: 'rgba(15, 23, 42, 0.7)',
        borderRadius: 8,
        borderColor: 'rgba(64, 158, 255, 0.2)',
        borderWidth: 1
      },
      radar: {
        indicator: [
          { name: '溶解氧', max: 15 }, { name: 'pH值', max: 10 }, { name: '氨氮', max: 2 },
          { name: '亚硝酸盐', max: 1 }, { name: '浊度', max: 50 }, { name: '水温', max: 35 }
        ],
        center: ['40%', '45%'], 
        radius: '55%',
        axisName: { color: '#909399', fontSize: 12, distance: 1 },
        splitArea: { areaStyle: { color: ['rgba(64, 158, 255, 0.05)', 'rgba(64, 158, 255, 0.1)'] } },
        axisLine: { lineStyle: { color: 'rgba(64, 158, 255, 0.3)' } },
        splitLine: { lineStyle: { color: 'rgba(64, 158, 255, 0.3)' } }
      },
      series: [{
        type: 'radar',
        data: [
          { value: currentData.radar.current, name: '当前值', symbol: 'circle', symbolSize: 6, lineStyle: { color: '#409EFF', width: 2 }, areaStyle: { color: 'rgba(64, 158, 255, 0.3)' }, itemStyle: { color: '#409EFF' } },
          { value: currentData.radar.standard, name: '标准值', symbol: 'circle', symbolSize: 4, lineStyle: { color: '#67C23A', width: 1, type: 'dashed' }, areaStyle: { color: 'rgba(103, 194, 58, 0.1)' }, itemStyle: { color: '#67C23A' } }
        ]
      }],
      animationDuration: 1500,
      animationEasing: 'cubicOut'
    })
  } else {
    const hours = Array.from({ length: 24 }, (_, i) => `${i}:00`)
    waterQualityChart.value.setOption({
      tooltip: { trigger: 'axis', backgroundColor: 'rgba(13, 35, 57, 0.95)', borderColor: '#409EFF', textStyle: { color: '#fff' } },
      legend: { data: ['溶解氧', 'pH值', '氨氮'], textStyle: { color: '#909399' }, top: '2%' },
      grid: { left: '8%', right: '5%', bottom: '15%', top: '18%' },
      xAxis: { type: 'category', data: hours, axisLine: { lineStyle: { color: '#409EFF' } }, axisLabel: { color: '#909399', fontSize: 9, interval: 3 } },
      yAxis: [
        { type: 'value', name: 'mg/L', nameTextStyle: { color: '#909399' }, axisLine: { show: false }, splitLine: { lineStyle: { color: 'rgba(64, 158, 255, 0.1)' } }, axisLabel: { color: '#909399' } },
        { type: 'value', name: 'pH', nameTextStyle: { color: '#909399' }, axisLine: { show: false }, splitLine: { show: false }, axisLabel: { color: '#909399' } }
      ],
      dataZoom: [{ type: 'inside', start: 50, end: 100 }],
      series: [
        { name: '溶解氧', type: 'line', smooth: true, symbol: 'none', lineStyle: { color: '#409EFF', width: 2 }, data: Array.from({ length: 24 }, () => 6 + Math.random() * 3) },
        { name: '氨氮', type: 'line', smooth: true, symbol: 'none', lineStyle: { color: '#67C23A', width: 2 }, data: Array.from({ length: 24 }, () => 0.2 + Math.random() * 0.4) },
        { name: 'pH值', type: 'line', smooth: true, symbol: 'none', yAxisIndex: 1, lineStyle: { color: '#E6A23C', width: 2 }, data: Array.from({ length: 24 }, () => 7 + Math.random() * 1.5) }
      ]
    })
  }
}

// 确保地图容器准备就绪
const ensureMapContainerReady = () => {
  return new Promise((resolve) => {
    const checkContainer = () => {
      const container = document.getElementById('tianditu-map')
      if (container && container.offsetWidth > 0 && container.offsetHeight > 0) {
        console.log('地图容器准备就绪:', container.offsetWidth, 'x', container.offsetHeight)
        resolve()
      } else {
        console.log('等待地图容器准备...')
        setTimeout(checkContainer, 100)
      }
    }
    checkContainer()
  })
}

// 初始化天地图
const initTiandituMap = async () => {
  try {
    // 确保地图容器存在且有正确的尺寸
    await ensureMapContainerReady()
    
    // 先加载天地图配置
    await loadTiandituConfig()
    
    // 创建天地图实例
    tiandituMap = new TiandituMap(tiandituConfig)
    
    // 初始化地图
    await tiandituMap.init()
    
    // 加载养殖区域数据
    await loadFarmData()
    
    // 添加设备标记
    await addDeviceMarkers()
    
    console.log('天地图初始化完成')
  } catch (error) {
    console.error('天地图初始化失败:', error)
  }
}


// 加载养殖区域数据
const loadFarmData = async () => {
  try {
    // 加载养殖区域数据
    const response = await fetch('/data/fish-farms.geojson')
    const geojsonData = await response.json()
    
    // 加载养殖区域边界数据
    const boundaryResponse = await fetch('/data/fish-farm-boundaries.geojson')
    const boundaryData = await boundaryResponse.json()
    
    // 将数据传递给天地图实例
    if (tiandituMap && geojsonData.features) {
      tiandituMap.zones = geojsonData.features
      
      // 添加养殖区域边界（使用边界数据）
      await tiandituMap.addFarmBoundaries(boundaryData.features)
      
      // 添加热力图层
      await tiandituMap.addHeatLayer(geojsonData.features)
      
      // 添加养殖区域标记
      await tiandituMap.addFarmMarkers(geojsonData.features)
      
      console.log('养殖区域数据和边界数据加载完成')
    }
  } catch (error) {
    console.error('加载养殖数据失败:', error)
  }
}

// 加载设备数据
const loadDeviceData = async () => {
  try {
    const response = await fetch('/data/devices.geojson')
    if (!response.ok) {
      throw new Error(`HTTP error! status: ${response.status}`)
    }
    const geojsonData = await response.json()
    
    // 转换GeoJSON格式为设备标记数据
    const devices = geojsonData.features.map(feature => ({
      id: feature.id || feature.properties.id,
      name: feature.properties.name,
      type: feature.properties.type,
      status: feature.properties.status,
      lon: feature.geometry.coordinates[0],
      lat: feature.geometry.coordinates[1],
      description: feature.properties.description,
      model: feature.properties.model,
      battery: feature.properties.battery,
      last_update: feature.properties.last_update,
      operator: feature.properties.operator,
      maintenance_note: feature.properties.maintenance_note
    }))
    
    console.log('加载设备数据成功:', devices.length, '个设备')
    return devices
    
  } catch (error) {
    console.error('加载设备数据失败:', error)
  }
}


// 添加设备标记
const addDeviceMarkers = async () => {
  try {
    // 从GeoJSON文件加载设备数据
    const devices = await loadDeviceData()
    
    if (tiandituMap) {
      await tiandituMap.addDeviceMarkers(devices)
      // 更新设备统计信息
      updateDeviceStats(devices)
    }
  } catch (error) {
    console.error('添加设备标记失败:', error)
  }
}

// 更新设备统计信息
const updateDeviceStats = (devices) => {
  if (!devices || !devices.length) return
  
  // 统计各类型设备数量和在线状态
  const stats = {
    air: { total: 0, online: 0 },
    water: { total: 0, online: 0 },
    shore: { total: 0, online: 0 }
  }
  
  devices.forEach(device => {
    if (stats[device.type]) {
      stats[device.type].total++
      if (device.status === 'online') {
        stats[device.type].online++
      }
    }
  })
  
  // 更新响应式数据
  deviceQuickStats.value = [
    { label: '无人机', value: stats.air.total, type: 'air', icon: Position, offline: stats.air.total - stats.air.online },
    { label: '无人船', value: stats.water.total, type: 'water', icon: Ship, offline: stats.water.total - stats.water.online },
    { label: '摄像头', value: stats.shore.total, type: 'shore', icon: VideoCamera, offline: stats.shore.total - stats.shore.online },
    { label: '传感器', value: 86, type: 'sensor', icon: Odometer, offline: 0 }
  ]
  
  console.log('设备统计更新:', stats)
}


// 切换卫星影像图层
const toggleSatelliteLayer = (show) => {
  if (tiandituMap) {
    tiandituMap.toggleSatelliteLayer(show)
    // 切换标注图层时，先关闭再开启，避免切换时卫星影像图层与标注图层冲突导致显示异常（卫星影像图层会覆盖标注图层）
    toggleLabelLayer(false)
    toggleLabelLayer(showLabelLayer.value)
  }
}

// 切换标注图层
const toggleLabelLayer = (show) => {
  if (tiandituMap) {
    tiandituMap.toggleLabelLayer(show)
  }
}

// 切换养殖边界显示/隐藏
const toggleBoundaryLayer = (show) => {
  if (tiandituMap) {
    tiandituMap.toggleFarmBoundaries(show)
  }
}

// 切换预警点位显示/隐藏
const toggleWarningLayer = (show) => {
  if (tiandituMap) {
    tiandituMap.toggleWarningOnlyMode(show)
  }
}

// 切换热力图层显示/隐藏
const toggleHeatLayer = async (show) => {
  if (tiandituMap && tiandituMap.map) {
    if (show) {
      // 显示热力图层，传递养殖区域数据
      try {
        console.log('开始显示热力图层...')
        
        // 优先使用热力图专用数据
        const heatmapData = await loadHeatmapData()
        if (heatmapData.length > 0) {
          console.log('加载热力图数据成功，数据量:', heatmapData.length)
          tiandituMap.addHeatLayer(heatmapData)
          return
        }
        
        // 如果没有专用数据，检查是否有养殖区域数据
        if (tiandituMap.zones && tiandituMap.zones.length > 0) {
          console.log('使用养殖区域数据，数据量:', tiandituMap.zones.length)
          tiandituMap.addHeatLayer(tiandituMap.zones)
        } else {
          console.warn('没有可用的热力图数据')
          showHeatLayer.value = false
          ElMessage.warning('暂无热力图数据，无法显示热力图')
        }
      } catch (error) {
        console.error('显示热力图层失败:', error)
        showHeatLayer.value = false
        ElMessage.error('显示热力图层失败: ' + error.message)
      }
    } else {
      // 隐藏热力图层
      console.log('隐藏热力图层...')
      tiandituMap.clearHeatmap()
    }
  } else {
    console.warn('地图实例不可用，无法显示热力图层')
    showHeatLayer.value = false
    ElMessage.warning('地图未初始化，请稍后重试')
  }
}

// 切换轨迹图层
const toggleTrajectoryLayer = async (show) => {
  if (tiandituMap && tiandituMap.map) {
    if (show) {
      try {
        // 开启轨迹时自动开启所有设备点位
        showAirDeviceLayer.value = true
        showWaterDeviceLayer.value = true
        showShoreDeviceLayer.value = true
        showDeviceLayer.value = true
        
        
        const trajectoryData = await loadTrajectoryData()
        if (trajectoryData.length > 0) {
          tiandituMap.addTrajectoryLayer(trajectoryData)
        } else {
          showTrajectoryLayer.value = false
          ElMessage.warning('暂无轨迹数据')
        }
      } catch (error) {
        showTrajectoryLayer.value = false
        ElMessage.error('显示轨迹图层失败: ' + error.message)
      }
    } else {
      tiandituMap.clearTrajectoryLayer()
    }
  } else {
    showTrajectoryLayer.value = false
    ElMessage.warning('地图未初始化')
  }
}

// 加载热力图专用数据
const loadHeatmapData = async () => {
  try {
    console.log('开始加载热力图数据...')
    
    // 尝试加载热力图专用GeoJSON数据
    const response = await fetch('/data/heatmap-points.geojson')
    if (response.ok) {
      const geojsonData = await response.json()
      console.log('热力图数据加载成功，特征数量:', geojsonData.features?.length || 0)
      
      if (geojsonData.features && geojsonData.features.length > 0) {
        return geojsonData.features.map(feature => {
          const coords = feature.geometry?.coordinates
          if (!coords || coords.length < 2) {
            console.warn('无效的坐标数据:', feature)
            return null
          }
          
          return {
            lon: coords[0],
            lat: coords[1],
            density: feature.properties?.density || 50,
            name: feature.properties?.name || '未知区域'
          }
        }).filter(Boolean) // 过滤掉无效数据
      }
    } else {
      console.warn('热力图数据加载失败，HTTP状态:', response.status)
    }
    
    // 如果专用数据不可用，返回空数组
    return []
  } catch (error) {
    console.error('加载热力图数据失败:', error)
    return []
  }
}

// 加载轨迹数据
const loadTrajectoryData = async () => {
  try {
    const response = await fetch('/data/devices-route.geojson')
    const data = await response.json()
    return data.features
  } catch (error) {
    console.error('加载轨迹数据失败:', error)
    return []
  }
}

// 初始化地图
const initMapChart = async () => {
  await nextTick()
  
  // 优先使用天地图
  await initTiandituMap()
  
  // 如果天地图初始化失败，回退到ECharts
  if (!tiandituMap || !tiandituMap.map) {
    console.log('天地图初始化失败，回退到ECharts')
    
    // 确保ECharts容器可见且有正确尺寸
    if (!mapChartRef.value) return
    
    // 显示ECharts容器
    mapChartRef.value.style.display = 'block'
    
    // 等待容器尺寸稳定
    await new Promise(resolve => setTimeout(resolve, 100))
    
    // 检查容器尺寸
    if (mapChartRef.value.offsetWidth === 0 || mapChartRef.value.offsetHeight === 0) {
      console.warn('ECharts容器尺寸为0，强制设置尺寸')
      mapChartRef.value.style.width = '800px'
      mapChartRef.value.style.height = '600px'
    }
    
    // 初始化ECharts
    mapChart.value = echarts.init(mapChartRef.value)
    
    // 设置地图选项
    const option = {
      // ... 原有的ECharts配置
    }
    
    mapChart.value.setOption(option)
  }
}

const initTailwaterChart = () => {
  if (!tailwaterChartRef.value) return
  if (tailwaterChart.value) {
    tailwaterChart.value.dispose()
  }
  tailwaterChart.value = echarts.init(tailwaterChartRef.value)
  
  const hours = Array.from({ length: 12 }, (_, i) => `${i * 2}:00`)
  
  tailwaterChart.value.setOption({
    tooltip: { trigger: 'axis', backgroundColor: 'rgba(13, 35, 57, 0.95)', borderColor: '#409EFF', textStyle: { color: '#fff' } },
    legend: { data: ['COD', '氨氮', '总磷'], textStyle: { color: '#909399', fontSize: 9 }, top: '2%' },
    grid: { left: '12%', right: '5%', bottom: '15%', top: '18%' },
    xAxis: { type: 'category', data: hours, axisLine: { lineStyle: { color: '#409EFF' } }, axisLabel: { color: '#909399', fontSize: 9 } },
    yAxis: { type: 'value', name: 'mg/L', nameTextStyle: { color: '#909399', fontSize: 9 }, axisLine: { show: false }, splitLine: { lineStyle: { color: 'rgba(64, 158, 255, 0.1)' } }, axisLabel: { color: '#909399', fontSize: 9 } },
    series: [
      { name: 'COD', type: 'line', smooth: true, symbol: 'none', lineStyle: { color: '#409EFF', width: 2 }, areaStyle: { color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [{ offset: 0, color: 'rgba(64, 158, 255, 0.3)' }, { offset: 1, color: 'rgba(64, 158, 255, 0.05)' }]) }, data: [28, 30, 32, 35, 38, 42, 45, 43, 40, 38, 35, 32] },
      { name: '氨氮', type: 'line', smooth: true, symbol: 'none', lineStyle: { color: '#67C23A', width: 2 }, data: [0.8, 0.9, 1.0, 1.2, 1.5, 1.8, 2.0, 1.9, 1.7, 1.5, 1.3, 1.1] },
      { name: '总磷', type: 'line', smooth: true, symbol: 'none', lineStyle: { color: '#E6A23C', width: 2 }, data: [0.3, 0.35, 0.4, 0.45, 0.5, 0.55, 0.6, 0.58, 0.52, 0.48, 0.42, 0.38] }
    ]
  })
}

const initSpeciesChart = () => {
  if (!speciesChartRef.value) return
  if (speciesChart.value) {
    speciesChart.value.dispose()
  }
  speciesChart.value = echarts.init(speciesChartRef.value)
  
 speciesChart.value.setOption({
  tooltip: { trigger: 'item', backgroundColor: 'rgba(13, 35, 57, 0.95)', borderColor: '#409EFF', textStyle: { color: '#fff' }, formatter: '{b}: {c}亩 ({d}%)' },
  legend: { 
    orient: 'horizontal', 
    layout: 'horizontal', 
    right: '10%', 
    top: 'center', 
    textStyle: { color: '#909399', fontSize: 12 }, 
    itemWidth: 10, 
    itemHeight: 10,
    width: 150, 
    itemGap: 15, 
    pageButtonItemGap: 5, 
    pageButtonGap: 10
  },
  series: [{
    type: 'pie', radius: ['20%', '45%'], center: ['25%', '45%'], avoidLabelOverlap: false,
    itemStyle: { borderRadius: 6, borderColor: '#0d1b2a', borderWidth: 2 },
    label: { show: false },
    emphasis: { label: { show: true, fontSize: 12, fontWeight: 'bold', color: '#fff' }, itemStyle: { shadowBlur: 20, shadowOffsetX: 0, shadowColor: 'rgba(0, 0, 0, 0.5)' } },
    data: [
      { value: 350, name: '生鱼', itemStyle: { color: '#409EFF' } },
      { value: 280, name: '罗氏沼虾', itemStyle: { color: '#67C23A' } },
      { value: 200, name: '草鱼', itemStyle: { color: '#E6A23C' } },
      { value: 150, name: '鲈鱼', itemStyle: { color: '#F56C6C' } },
      { value: 180, name: '鳜鱼', itemStyle: { color: '#9b59b6' } },
      { value: 120, name: '其他', itemStyle: { color: '#909399' } }
    ]
  }]
})
}

const initActivitySpaceChart = () => {
  if (!activitySpaceRef.value) return
  if (activitySpaceChart.value) {
    activitySpaceChart.value.dispose()
  }
  activitySpaceChart.value = echarts.init(activitySpaceRef.value)
  
  activitySpaceChart.value.setOption({
    tooltip: { trigger: 'axis', backgroundColor: 'rgba(13, 35, 57, 0.95)', borderColor: '#409EFF', textStyle: { color: '#fff' }, axisPointer: { type: 'shadow' } },
    legend: { data: ['恒兴南沙', '太二顺德', '佛山南海', '肇庆高要'], textStyle: { color: '#909399', fontSize: 9 }, top: '2%' },
    grid: { left: '10%', right: '5%', bottom: '15%', top: '18%' },
    xAxis: { type: 'category', data: ['投喂', '增氧', '检测', '换水', '用药', '捕捞'], axisLine: { lineStyle: { color: '#409EFF' } }, axisLabel: { color: '#909399', fontSize: 9 } },
    yAxis: { type: 'value', axisLine: { show: false }, splitLine: { lineStyle: { color: 'rgba(64, 158, 255, 0.1)' } }, axisLabel: { color: '#909399', fontSize: 9 } },
    series: [
      { name: '恒兴南沙', type: 'bar', stack: 'total', data: [12, 10, 6, 3, 2, 1], itemStyle: { color: '#409EFF' } },
      { name: '太二顺德', type: 'bar', stack: 'total', data: [10, 8, 5, 2, 2, 1], itemStyle: { color: '#67C23A' } },
      { name: '佛山南海', type: 'bar', stack: 'total', data: [8, 6, 4, 2, 1, 1], itemStyle: { color: '#E6A23C' } },
      { name: '肇庆高要', type: 'bar', stack: 'total', data: [15, 14, 7, 5, 3, 2], itemStyle: { color: '#F56C6C' } }
    ]
  })
}

const initAllCharts = () => {
  initDeviceDistributionChart()
  initOperationChart()
  initWaterQualityChart()
  initMapChart()
  initTailwaterChart()
  initSpeciesChart()
  initActivitySpaceChart()
}

let timeInterval = null
let statsInterval = null

const updateOverviewStats = () => {
  const now = new Date()
  const beijingTime = new Date(now.getTime() + (8 * 60 * 60 * 1000))
  
  const timeBasedIncrement = Math.floor(beijingTime.getTime() / 1000) % 10
  
  overviewStats.value.totalArea = 1280 + timeBasedIncrement
  overviewStats.value.totalPonds = 86 + (timeBasedIncrement % 5)
  // 设备总数保持不变，确保与实际设备数量同步
  const totalDevices = 3 + 2 + 45 + 86 + 6
  overviewStats.value.totalDevices = totalDevices
  overviewStats.value.warningCount = 12 + (timeBasedIncrement % 4)
  
  // 设备总数保持不变
  const airCount = 3 // 空基设备总数不变
  const waterCount = 2 // 水基设备总数不变
  const cameraCount = 45 // 岸基设备总数不变
  const sensorCount = 86 // 岸基设备总数不变
  const sonarCount = 6 // 水基设备总数不变
  
  // 只改变离线数量
  const airOffline = Math.floor(Math.random() * 2) // 空基设备离线数量随机变化
  const waterOffline = Math.floor(Math.random() * 2) // 水基设备离线数量随机变化
  const cameraOffline = 5 + Math.floor(Math.random() * 5) // 岸基摄像头离线数量随机变化
  const sensorOffline = Math.floor(Math.random() * 3) // 岸基传感器离线数量随机变化
  const sonarOffline = 1 + Math.floor(Math.random() * 2) // 水基声呐离线数量随机变化
  
  deviceQuickStats.value = [
    { label: '无人机', value: airCount, type: 'air', icon: Position, offline: airOffline },
    { label: '无人船', value: waterCount, type: 'water', icon: Ship, offline: waterOffline },
    { label: '摄像头', value: cameraCount, type: 'shore', icon: VideoCamera, offline: cameraOffline },
    { label: '传感器', value: sensorCount, type: 'sensor', icon: Odometer, offline: sensorOffline }
  ]
  
  // 更新deviceList，确保与deviceQuickStats同步
  deviceList.value = [
    { type: 'drone', name: '无人机', icon: Position, online: airCount - airOffline, total: airCount, status: airOffline > 0 ? 'warning' : 'online', statusText: airOffline > 0 ? '部分离线' : '在线', layer: 'air' },
    { type: 'boat', name: '无人船', icon: Ship, online: waterCount - waterOffline, total: waterCount, status: waterOffline > 0 ? 'warning' : 'online', statusText: waterOffline > 0 ? '部分离线' : '在线', layer: 'water' },
    { type: 'camera', name: '岸基摄像头', icon: VideoCamera, online: cameraCount - cameraOffline, total: cameraCount, status: cameraOffline > 0 ? 'warning' : 'online', statusText: cameraOffline > 0 ? '部分离线' : '在线', layer: 'shore' },
    { type: 'sensor', name: '水质传感器', icon: Odometer, online: sensorCount - sensorOffline, total: sensorCount, status: sensorOffline > 0 ? 'warning' : 'online', statusText: sensorOffline > 0 ? '部分离线' : '在线', layer: 'shore' },
    { type: 'sonar', name: '水下声呐', icon: DataAnalysis, online: sonarCount - sonarOffline, total: sonarCount, status: sonarOffline > 0 ? 'warning' : 'online', statusText: sonarOffline > 0 ? '部分离线' : '在线', layer: 'water' }
  ]
  
  updateDrilldownDataTime()
}

const updateDrilldownDataTime = () => {
  const now = new Date()
  const beijingTime = new Date(now.getTime() + (8 * 60 * 60 * 1000))
  const formattedTime = beijingTime.toLocaleString('zh-CN', { 
    year: 'numeric', 
    month: '2-digit', 
    day: '2-digit',
    hour: '2-digit', 
    minute: '2-digit', 
    second: '2-digit'
  })
  
  // 检查drilldownData是否是对象并且包含相应的属性
  if (typeof drilldownData.value === 'object' && drilldownData.value !== null) {
    // 更新养殖面积详情时间
    if (Array.isArray(drilldownData.value.area)) {
      drilldownData.value.area.forEach(item => {
        item.updateTime = formattedTime
      })
    }
    
    // 更新塘口数量详情时间
    if (Array.isArray(drilldownData.value.ponds)) {
      drilldownData.value.ponds.forEach(item => {
        item.updateTime = formattedTime
      })
    }
    
    // 更新感知设备详情时间
    if (Array.isArray(drilldownData.value.devices)) {
      drilldownData.value.devices.forEach(item => {
        item.updateTime = formattedTime
      })
    }
    
    // 更新预警事件详情时间（使用相对时间）
    if (Array.isArray(drilldownData.value.warnings)) {
      drilldownData.value.warnings.forEach((item, index) => {
        const minutes = [5, 15, 30, 60, 120][index]
        item.updateTime = `${minutes}分钟前`
      })
    }
  }
}

onMounted(() => {
  updateTime()
  timeInterval = setInterval(updateTime, 1000)
  statsInterval = setInterval(updateOverviewStats, 5000)
  updateOverviewStats()
  
  // 添加养殖区域信息弹窗事件监听
  window.addEventListener('farmInfoShow', handleFarmInfoShow)
  
  // 加载养殖基地搜索数据
  loadFarmSearchData()
  
  nextTick(() => {
    initAllCharts()
  })
  
  window.addEventListener('resize', () => {
    deviceDistributionChart.value?.resize()
    operationChart.value?.resize()
    waterQualityChart.value?.resize()
    mapChart.value?.resize()
    tailwaterChart.value?.resize()
    speciesChart.value?.resize()
    heatmapChart.value?.resize()
    activitySpaceChart.value?.resize()
    drilldownChart.value?.resize()
    pointHistoryChart.value?.resize()
  })
})

onUnmounted(() => {
  if (timeInterval) clearInterval(timeInterval)
  if (statsInterval) clearInterval(statsInterval)
  deviceDistributionChart.value?.dispose()
  operationChart.value?.dispose()
  waterQualityChart.value?.dispose()
  mapChart.value?.dispose()
  tailwaterChart.value?.dispose()
  speciesChart.value?.dispose()
  heatmapChart.value?.dispose()
  activitySpaceChart.value?.dispose()
  drilldownChart.value?.dispose()
  pointHistoryChart.value?.dispose()
  
  // 清理天地图实例
  if (tiandituMap) {
    tiandituMap.destroy()
    tiandituMap = null
  }
})

watch(operationViewMode, () => {
  nextTick(() => {
    initOperationChart()
  })
})

watch(waterQualityView, () => {
  nextTick(() => {
    initWaterQualityChart()
  })
})

watch(waterQualityPond, (newVal) => {
  nextTick(() => {
    const data = waterQualityDataMap[newVal] || waterQualityDataMap['all']
    waterQualityIndicators.value = data.indicators
    initWaterQualityChart()
  })
})

// 移除轨迹图层相关的watch监听器，避免地图重置
</script>

<style scoped lang="scss">
.dashboard-container {
  width: 100%;
  height: 100vh;
  background: linear-gradient(135deg, #0d1b2a 0%, #1a3a5c 50%, #0d1b2a 100%);
  display: flex;
  flex-direction: column;
  overflow: hidden;
  
  &.fullscreen-mode {
    .dashboard-header { 
      padding: 8px 20px; 
    }
    
    .dashboard-content { 
      padding: 12px; 
    }
    
    // 左侧图表调整
    .device-distribution-chart {
      height: 160px !important;
    }
    
    .activity-space-chart {
      height: 140px !important;
      min-height: 140px !important;
    }
    
    .operation-chart {
      height: 150px !important;
    }
    
    // 右侧面板优化 - 直接操作DOM元素
    .right-panel {
      .panel-section:first-child {
        .warning-list-container {
          max-height: 350px !important;
        }
      }
      
      .panel-section:last-child {
        .device-status-grid {
          max-height: 400px !important; // 从320px增加到400px
          overflow-y: hidden !important;
          display: flex !important; // 改成flex列布局，确保全部显示
          flex-direction: column !important;
          gap: 8px !important;
          padding: 8px !important;
          
          .device-item {
            padding: 12px !important;
            margin: 0 !important;
          }
        }
      }
    }
  }
}


.dashboard-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 12px 20px;
  background: rgba(13, 35, 57, 0.8);
  border-bottom: 1px solid rgba(64, 158, 255, 0.3);
  flex-shrink: 0;
  
  .header-left {
    .main-title {
      font-size: 20px;
      font-weight: 700;
      color: #fff;
      margin: 0;
      letter-spacing: 2px;
    }
    
    .sub-title { font-size: 11px; color: #909399; margin-top: 2px; }
  }
  
  .header-center {
    display: flex;
    flex-direction: column;
    align-items: center;
    gap: 8px;
    
    .view-switcher {
      :deep(.el-radio-button__inner) {
        background: rgba(64, 158, 255, 0.1);
        border-color: rgba(64, 158, 255, 0.3);
        color: #909399;
        padding: 5px 12px;
        
        &:hover { color: #409EFF; }
      }
      
      :deep(.el-radio-button__original-radio:checked + .el-radio-button__inner) {
        background: #409EFF;
        border-color: #409EFF;
        color: #fff;
      }
    }
    
    .time-display {
      display: flex;
      flex-direction: column;
      align-items: center;
      
      .date { font-size: 12px; color: #909399; }
      .time { font-size: 18px; font-weight: 600; color: #409EFF; font-family: 'Consolas', monospace; }
    }
  }
  
  .header-right {
    display: flex;
    align-items: center;
    gap: 12px;
    
    .stat-card {
      display: flex;
      align-items: center;
      gap: 10px;
      padding: 8px 14px;
      background: rgba(64, 158, 255, 0.1);
      border-radius: 8px;
      border: 1px solid rgba(64, 158, 255, 0.2);
      transition: all 0.3s;
      
      &.clickable {
        cursor: pointer;
        &:hover { background: rgba(64, 158, 255, 0.2); transform: translateY(-2px); }
      }
      
      &.warning {
        background: rgba(245, 108, 108, 0.1);
        border-color: rgba(245, 108, 108, 0.3);
        .stat-icon { background: rgba(245, 108, 108, 0.2); color: #F56C6C; }
        .stat-value { color: #F56C6C; }
      }
      
      .stat-icon {
        width: 36px; height: 36px;
        display: flex; align-items: center; justify-content: center;
        background: rgba(64, 158, 255, 0.2);
        border-radius: 8px;
        color: #409EFF;
        font-size: 18px;
      }
      
      .stat-content {
        display: flex;
        flex-direction: column;
        
        .stat-value { font-size: 18px; font-weight: 700; color: #409EFF; }
        .stat-label { font-size: 10px; color: #909399; }
      }
      
      .drilldown-icon { color: #909399; font-size: 14px; margin-left: 4px; }
    }
    
    .header-actions {
      display: flex;
      gap: 8px;
      margin-left: 12px;
      padding-left: 12px;
      border-left: 1px solid rgba(64, 158, 255, 0.2);
      
      .el-button {
        background: rgba(64, 158, 255, 0.1);
        border-color: rgba(64, 158, 255, 0.3);
        color: #409EFF;
        transition: all 0.3s ease;
        
        &:hover { 
          background: rgba(64, 158, 255, 0.2);
          transform: scale(1.1);
          box-shadow: 0 2px 8px rgba(64, 158, 255, 0.3);
        }
        
        &:active {
          transform: scale(0.95);
        }
        
        .el-icon {
          font-size: 14px;
        }
      }
    }
  }
}

.dashboard-content {
  flex: 1;
  display: flex;
  padding: 12px;
  gap: 12px;
  overflow: hidden;
}

.left-panel, .right-panel {
  width: 340px;
  display: flex;
  flex-direction: column;
  gap: 12px;
  flex-shrink: 0;
}

.center-panel {
  flex: 1;
  display: flex;
  flex-direction: column;
  gap: 12px;
  min-width: 0;
}

.panel-section {
  background: rgba(13, 35, 57, 0.6);
  border-radius: 8px;
  border: 1px solid rgba(64, 158, 255, 0.2);
  overflow: hidden;
  
  .section-header {
    display: flex;
    align-items: center;
    justify-content: space-between;
    padding: 10px 12px;
    background: rgba(64, 158, 255, 0.1);
    border-bottom: 1px solid rgba(64, 158, 255, 0.2);
    
    .section-title {
      display: flex;
      align-items: center;
      gap: 6px;
      font-size: 11px;
      font-weight: 600;
      color: #fff;
      
      .el-icon { color: #409EFF; }
    }
  }
}

.chart-box { width: 100%; height: 160px; }
.device-distribution-chart { height: 120px; }
.operation-chart { height: 140px; }
.activity-space-chart { height: 100px; min-height: 80px; }

// 空-水-岸设备协同分布区域
.device-distribution-section {
  display: flex;
  flex-direction: column;
  gap: 0;
  
  .device-filter-tabs {
    display: flex;
    gap: 4px;
    
    .filter-tab {
      padding: 4px 10px;
      font-size: 11px;
      color: #909399;
      background: rgba(64, 158, 255, 0.1);
      border: 1px solid rgba(64, 158, 255, 0.2);
      border-radius: 4px;
      cursor: pointer;
      transition: all 0.3s ease;
      
      &:hover {
        background: rgba(64, 158, 255, 0.2);
        color: #409EFF;
      }
      
      &.active {
        background: #409EFF;
        border-color: #409EFF;
        color: #fff;
      }
    }
  }
  
  .device-cards {
    display: grid;
    grid-template-columns: repeat(3, 1fr);
    gap: 8px;
    padding: 12px;
    
    .device-card {
      display: flex;
      flex-direction: column;
      align-items: center;
      padding: 12px 8px;
      background: rgba(15, 23, 42, 0.6);
      border: 1px solid rgba(64, 158, 255, 0.15);
      border-radius: 10px;
      cursor: pointer;
      transition: all 0.3s ease;
      position: relative;
      overflow: hidden;
      
      &:hover {
        transform: translateY(-2px);
        box-shadow: 0 4px 12px rgba(0, 0, 0, 0.3);
      }
      
      &.active {
        border-color: currentColor;
        box-shadow: 0 0 15px currentColor;
      }
      
      &.air {
        color: #409EFF;
        .card-icon { background: rgba(64, 158, 255, 0.2); }
        &.active { background: rgba(64, 158, 255, 0.1); }
      }
      
      &.water {
        color: #67C23A;
        .card-icon { background: rgba(103, 194, 58, 0.2); }
        &.active { background: rgba(103, 194, 58, 0.1); }
      }
      
      &.shore {
        color: #E6A23C;
        .card-icon { background: rgba(230, 162, 60, 0.2); }
        &.active { background: rgba(230, 162, 60, 0.1); }
      }
      
      .card-icon {
        width: 36px;
        height: 36px;
        display: flex;
        align-items: center;
        justify-content: center;
        border-radius: 50%;
        font-size: 18px;
        margin-bottom: 8px;
        transition: all 0.3s ease;
      }
      
      .card-info {
        display: flex;
        flex-direction: column;
        align-items: center;
        gap: 2px;
        
        .card-label {
          font-size: 11px;
          color: #c0c4cc;
        }
        
        .card-value {
          font-size: 18px;
          font-weight: 700;
          color: #fff;
        }
      }
      
      .card-status {
        position: absolute;
        top: 8px;
        right: 8px;
        width: 8px;
        height: 8px;
        border-radius: 50%;
        background: #909399;
        
        &.online {
          background: #67C23A;
          box-shadow: 0 0 8px #67C23A;
          animation: pulse 2s infinite;
        }
      }
    }
  }
  
  .device-stats-bar {
    display: flex;
    justify-content: space-around;
    padding: 10px 12px;
    background: rgba(64, 158, 255, 0.05);
    border-top: 1px solid rgba(64, 158, 255, 0.1);
    
    .stat-bar-item {
      display: flex;
      align-items: center;
      gap: 8px;
      padding: 6px 10px;
      background: rgba(15, 23, 42, 0.5);
      border-radius: 6px;
      border: 1px solid rgba(64, 158, 255, 0.1);
      position: relative;
      
      .bar-icon {
        width: 24px;
        height: 24px;
        display: flex;
        align-items: center;
        justify-content: center;
        border-radius: 4px;
        font-size: 12px;
        
        &.air { background: rgba(64, 158, 255, 0.2); color: #409EFF; }
        &.water { background: rgba(103, 194, 58, 0.2); color: #67C23A; }
        &.shore { background: rgba(230, 162, 60, 0.2); color: #E6A23C; }
        &.sensor { background: rgba(155, 89, 182, 0.2); color: #9b59b6; }
      }
      
      .bar-content {
        display: flex;
        flex-direction: column;
        
        .bar-value {
          font-size: 14px;
          font-weight: 600;
          color: #fff;
        }
        
        .bar-label {
          font-size: 10px;
          color: #909399;
        }
      }
      
      .bar-badge {
        position: absolute;
        top: -4px;
        right: -4px;
        min-width: 16px;
        height: 16px;
        padding: 0 4px;
        background: #F56C6C;
        border-radius: 8px;
        font-size: 10px;
        color: #fff;
        display: flex;
        align-items: center;
        justify-content: center;
        font-weight: 600;
      }
    }
  }
}

.device-layer-legend {
  display: flex;
  justify-content: space-around;
  padding: 8px 12px;
  background: rgba(64, 158, 255, 0.05);
  border-bottom: 1px solid rgba(64, 158, 255, 0.1);
  
  .layer-item {
    display: flex;
    align-items: center;
    gap: 6px;
    padding: 4px 8px;
    border-radius: 4px;
    cursor: pointer;
    transition: all 0.2s;
    opacity: 0.6;
    
    &.active { opacity: 1; background: rgba(64, 158, 255, 0.1); }
    &:hover { opacity: 1; }
    
    .layer-marker {
      width: 10px; height: 10px; border-radius: 50%;
      &.air { background: #409EFF; }
      &.water { background: #67C23A; }
      &.shore { background: #E6A23C; }
    }
    
    .layer-name { font-size: 11px; color: #c0c4cc; }
    .layer-count { font-size: 11px; font-weight: 600; color: #fff; }
  }
}

.device-quick-stats {
  display: flex;
  justify-content: space-around;
  padding: 12px;
  background: rgba(64, 158, 255, 0.05);
  border-top: 1px solid rgba(64, 158, 255, 0.1);
  border-radius: 0 0 8px 8px;
  margin-top: auto;
  
  .quick-stat-item {
    display: flex;
    align-items: center;
    gap: 10px;
    padding: 8px 12px;
    background: rgba(13, 35, 57, 0.4);
    border-radius: 6px;
    border: 1px solid rgba(64, 158, 255, 0.15);
    transition: all 0.3s ease;
    flex: 1;
    
    &:hover {
      background: rgba(64, 158, 255, 0.1);
      border-color: rgba(64, 158, 255, 0.3);
      transform: translateY(-2px);
      box-shadow: 0 4px 8px rgba(0, 0, 0, 0.2);
    }
    
    &.offline { .quick-stat-icon { animation: pulse 2s infinite; } }
    
    .quick-stat-icon {
      width: 32px; height: 32px;
      display: flex; align-items: center; justify-content: center;
      border-radius: 8px;
      font-size: 16px;
      
      &.air { background: rgba(64, 158, 255, 0.2); color: #409EFF; }
      &.water { background: rgba(103, 194, 58, 0.2); color: #67C23A; }
      &.shore { background: rgba(230, 162, 60, 0.2); color: #E6A23C; }
      &.sensor { background: rgba(155, 89, 182, 0.2); color: #9b59b6; }
    }
    
    .quick-stat-info {
      display: flex;
      flex-direction: column;
      flex: 1;
      min-width: 0;
      
      .quick-stat-value { 
        font-size: 16px; 
        font-weight: 700; 
        color: #fff;
        margin-bottom: 2px;
      }
      .quick-stat-label { 
        font-size: 11px; 
        color: #e2e8f0;
        font-weight: 500;
      }
      .quick-stat-offline { 
        font-size: 10px; 
        color: #F56C6C;
        font-weight: 600;
        background: rgba(245, 108, 108, 0.15);
        padding: 2px 6px;
        border-radius: 4px;
        margin-top: 2px;
      }
    }
  }
}

.operation-summary {
  padding: 8px 12px;
  max-height: 120px;
  overflow-y: auto;
  
  .summary-item {
    display: flex;
    align-items: center;
    gap: 8px;
    padding: 4px 0;
    cursor: pointer;
    transition: background 0.2s;
    
    &:hover { background: rgba(64, 158, 255, 0.1); border-radius: 4px; padding: 4px 8px; margin: 0 -8px; }
    
    .summary-dot { width: 8px; height: 8px; border-radius: 50%; }
    .summary-name { flex: 1; font-size: 11px; color: #c0c4cc; }
    .summary-value { font-size: 11px; color: #fff; }
    .summary-trend { font-size: 10px; &.up { color: #67C23A; } &.down { color: #F56C6C; } }
  }
}

.activity-timeline {
  padding: 10px;
  width: 100%;
  box-sizing: border-box;
  
  .timeline-container {
    width: 100%;
    
    .timeline-track {
      position: relative;
      height: 24px;
      background: rgba(64, 158, 255, 0.1);
      border-radius: 4px;
      overflow: hidden;
      width: 100%;
      
      .time-labels {
        display: flex;
        justify-content: space-between;
        padding: 0 2px;
        width: 100%;
        span { font-size: 8px; color: #909399; white-space: nowrap; }
      }
      
      .activity-bars {
        position: absolute;
        top: 12px;
        left: 0;
        right: 0;
        height: 10px;
        width: 100%;
        
        .activity-bar {
          position: absolute;
          height: 100%;
          border-radius: 2px;
          opacity: 0.8;
          cursor: pointer;
          transition: all 0.3s ease;
          &:hover { opacity: 1; transform: scaleY(1.1); }
        }
      }
    }
  }
  
  .activity-legend {
    display: flex;
    flex-wrap: wrap;
    gap: 8px;
    margin-top: 8px;
    width: 100%;
    
    .legend-item {
      display: flex;
      align-items: center;
      gap: 4px;
      
      .legend-color { width: 10px; height: 10px; border-radius: 2px; flex-shrink: 0; }
      .legend-text { font-size: 10px; color: #909399; }
    }
  }
}

.map-section {
  flex: 1;
  display: flex;
  flex-direction: column;
  background: rgba(13, 35, 57, 0.6);
  border-radius: 8px;
  border: 1px solid rgba(64, 158, 255, 0.2);
  overflow: hidden;
  
  .map-toolbar {
    display: flex;
    align-items: center;
    justify-content: space-between;
    padding: 8px 12px;
    background: rgba(64, 158, 255, 0.1);
    border-bottom: 1px solid rgba(64, 158, 255, 0.2);
    
    .toolbar-right {
      display: flex;
      align-items: center;
      gap: 10px;
      
      :deep(.el-checkbox) {
        color: #909399;
        .el-checkbox__label { 
          font-size: 11px; 
          color: #909399; 
          line-height: 1;
        }
      }
      
      :deep(.device-layer-toggle) {
        display: flex;
        align-items: center;
        font-size: 9px;
        color: #909399;
        cursor: pointer;
        padding: 6px 12px;
        border-radius: 4px;
        transition: all 0.3s;
        line-height: 1;
        height: 24px;
        
        &:hover {
          background: rgba(64, 158, 255, 0.1);
          color: #409EFF;
        }
        
        .el-icon {
          font-size: 10px;
          margin-left: 4px;
          margin-top: -1px;
        }
      }
    }
  }
  
  .map-wrapper {
    flex: 1;
    position: relative;
    min-height: 280px;
  }
  
  .map-container { width: 100%; height: 100%; }
  
  .map-overlay-controls {
    position: absolute;
    left: 10px;
    top: 10px;
    
    .zoom-controls {
      display: flex;
      flex-direction: column;
      gap: 6px;
      padding: 8px;
      background: rgba(13, 35, 57, 0.8);
      border-radius: 8px;
      border: 1px solid rgba(64, 158, 255, 0.2);
      backdrop-filter: blur(8px);
      
      .el-button {
        width: 32px;
        height: 32px;
        min-width: 32px;
        min-height: 32px;
        max-width: 32px;
        max-height: 32px;
        padding: 0;
        margin: 0;
        display: flex;
        align-items: center;
        justify-content: center;
        background: rgba(15, 23, 42, 0.9);
        border-color: rgba(64, 158, 255, 0.3);
        color: #409EFF;
        border-radius: 6px;
        transition: all 0.3s ease;
        box-sizing: border-box;
        line-height: 1;
        
        &:hover { 
          background: rgba(64, 158, 255, 0.2);
          transform: scale(1.05);
        }
        
        .el-icon {
          font-size: 14px;
          width: 14px;
          height: 14px;
          display: flex;
          align-items: center;
          justify-content: center;
        }
      }
      }
    }
  }
  
  .map-legend {
    position: absolute;
    top: 10px;
    right: 10px;
    background: rgba(13, 35, 57, 0.9);
    border: 1px solid rgba(64, 158, 255, 0.3);
    border-radius: 6px;
    padding: 10px;
    
    .legend-header {
      display: flex;
      align-items: center;
      justify-content: space-between;
      margin-bottom: 8px;
      
      .legend-title { 
        font-size: 11px; 
        color: #fff; 
        font-weight: 600; 
      }
      
      .legend-toggle-btn {
        padding: 2px;
        min-height: 20px;
        width: 20px;
        color: #409EFF;
        
        &:hover {
          color: #66b1ff;
        }
      }
    }
    
    .legend-items { display: flex; flex-direction: column; gap: 5px; }
    
    .legend-item {
      display: flex;
      align-items: center;
      gap: 6px;
      
      .legend-marker {
        width: 10px; height: 10px; border-radius: 50%;
        &.air { background: #409EFF; }
        &.water { background: #67C23A; }
        &.shore { background: #E6A23C; }
        &.offline { background: #909399; }
        &.normal { background: #67C23A; }
        &.warning { background: #E6A23C; }
        &.danger { background: #F56C6C; }
        &.trajectory { background: linear-gradient(90deg, #409EFF, transparent); }
      }
      
      .legend-text { font-size: 10px; color: #909399; }
    }
  }
  
  .map-info-panel {
    position: absolute;
    bottom: 10px;
    left: 10px;
    width: 220px;
    background: rgba(13, 35, 57, 0.95);
    border: 1px solid rgba(64, 158, 255, 0.3);
    border-radius: 6px;
    overflow: hidden;
    
    .info-header {
      display: flex;
      align-items: center;
      justify-content: space-between;
      padding: 8px 10px;
      background: rgba(64, 158, 255, 0.2);
      
      .info-title { font-size: 12px; font-weight: 600; color: #fff; }
    }
    
    .info-content {
      padding: 10px;
      
      .info-row {
        display: flex;
        justify-content: space-between;
        margin-bottom: 4px;
        
        .info-label { font-size: 10px; color: #909399; }
        .info-value { font-size: 10px; color: #fff; &.normal { color: #67C23A; } &.warning { color: #E6A23C; } &.danger { color: #F56C6C; } }
      }
    }
    
    .info-actions {
      display: flex;
      gap: 8px;
      padding: 8px 10px;
      border-top: 1px solid rgba(64, 158, 255, 0.1);
    }
  }
  
  .point-detail-panel {
    position: absolute;
    bottom: 10px;
    right: 10px;
    width: 320px;
    max-height: 300px;
    background: rgba(13, 35, 57, 0.95);
    border: 1px solid rgba(64, 158, 255, 0.3);
    border-radius: 6px;
    overflow: hidden;
    
    .detail-header {
      display: flex;
      align-items: center;
      justify-content: space-between;
      padding: 8px 10px;
      background: rgba(64, 158, 255, 0.2);
      
      .detail-title { font-size: 12px; font-weight: 600; color: #fff; }
    }
    
    .detail-content {
      padding: 10px;
      
      .detail-tabs { margin-bottom: 10px; }
      
      .detail-body {
        max-height: 200px;
        overflow-y: auto;
      }
    }
    
    .realtime-grid {
      display: grid;
      grid-template-columns: repeat(2, 1fr);
      gap: 8px;
      
      .realtime-item {
        background: rgba(64, 158, 255, 0.05);
        border-radius: 6px;
        padding: 8px;
        border-left: 2px solid #67C23A;
        
        &.warning { border-left-color: #E6A23C; }
        &.danger { border-left-color: #F56C6C; }
        
        .realtime-name { font-size: 10px; color: #909399; display: block; }
        .realtime-value { font-size: 16px; font-weight: 600; color: #fff; small { font-size: 10px; color: #909399; font-weight: normal; } }
        .realtime-status { font-size: 9px; color: #67C23A; }
      }
    }
    
    .point-history-chart { height: 150px; }
    
    .device-list {
      display: flex;
      flex-direction: column;
      gap: 8px;
      
      .device-list-item {
        display: flex;
        align-items: center;
        gap: 10px;
        padding: 8px;
        background: rgba(64, 158, 255, 0.05);
        border-radius: 6px;
        
        .device-icon {
          width: 28px; height: 28px;
          display: flex; align-items: center; justify-content: center;
          border-radius: 6px;
          font-size: 14px;
          
          &.air { background: rgba(64, 158, 255, 0.2); color: #409EFF; }
          &.water { background: rgba(103, 194, 58, 0.2); color: #67C23A; }
          &.shore { background: rgba(230, 162, 60, 0.2); color: #E6A23C; }
        }
        
        .device-info {
          flex: 1;
          display: flex;
          justify-content: space-between;
          align-items: center;
          
          .device-name { font-size: 11px; color: #fff; }
          .device-status { font-size: 10px; &.online { color: #67C23A; } &.offline { color: #F56C6C; } }
        }
      }
    }
  }
  
  .map-stats-bar {
    display: flex;
    justify-content: space-around;
    padding: 10px;
    background: rgba(64, 158, 255, 0.1);
    border-top: 1px solid rgba(64, 158, 255, 0.2);
    
    .map-stat-item {
      display: flex;
      align-items: center;
      gap: 8px;
      
      .map-stat-icon {
        width: 32px; height: 32px;
        display: flex; align-items: center; justify-content: center;
        background: rgba(64, 158, 255, 0.2);
        border-radius: 6px;
        color: #409EFF;
        font-size: 16px;
        
        &.air { background: rgba(64, 158, 255, 0.2); color: #409EFF; }
        &.water { background: rgba(103, 194, 58, 0.2); color: #67C23A; }
        &.shore { background: rgba(230, 162, 60, 0.2); color: #E6A23C; }
        &.warning { background: rgba(245, 108, 108, 0.2); color: #F56C6C; }
        &.success { background: rgba(103, 194, 58, 0.2); color: #67C23A; }
        &.info { background: rgba(64, 158, 255, 0.2); color: #409EFF; }
      }
      
      .map-stat-info {
        display: flex;
        flex-direction: column;
        
        .map-stat-value { font-size: 14px; font-weight: 600; color: #fff; }
        .map-stat-label { font-size: 9px; color: #909399; }
      }
    }
  }

.bottom-section {
  display: flex;
  gap: 12px;
  height: 200px;
  flex-shrink: 0;
  
  .bottom-card {
    flex: 1;
    background: rgba(13, 35, 57, 0.6);
    border-radius: 8px;
    border: 1px solid rgba(64, 158, 255, 0.2);
    overflow: hidden;
    display: flex;
    flex-direction: column;
    
    &.wide { flex: 1.5; }
    
    .card-header {
      display: flex;
      align-items: center;
      justify-content: space-between;
      padding: 8px 12px;
      background: rgba(64, 158, 255, 0.1);
      border-bottom: 1px solid rgba(64, 158, 255, 0.2);
      
      .card-title {
        display: flex;
        align-items: center;
        gap: 6px;
        font-size: 12px;
        font-weight: 600;
        color: #fff;
        
        .el-icon { color: #409EFF; }
      }
      
      .card-actions { display: flex; gap: 8px; }
    }
  }
}

.water-quality-content {
  flex: 1;
  display: flex;
  padding: 8px;
  gap: 8px;
  
  .water-quality-chart { flex: 1; min-width: 200px; }
  
  .water-quality-indicators {
    flex: 1;
    display: grid;
    grid-template-columns: repeat(2, 1fr);
    gap: 6px;
    
    .indicator-item {
      background: rgba(64, 158, 255, 0.05);
      border-radius: 6px;
      padding: 6px 8px;
      cursor: pointer;
      transition: all 0.2s;
      
      &:hover { background: rgba(64, 158, 255, 0.1); }
      
      &.normal { border-left: 2px solid #67C23A; }
      &.warning { border-left: 2px solid #E6A23C; }
      &.danger { border-left: 2px solid #F56C6C; }
      
      .indicator-header {
        display: flex;
        justify-content: space-between;
        margin-bottom: 4px;
        
        .indicator-name { font-size: 10px; color: #909399; }
        .indicator-status { font-size: 9px; color: #67C23A; }
      }
      
      .indicator-value {
        .value { font-size: 14px; font-weight: 600; color: #fff; }
        .unit { font-size: 9px; color: #909399; margin-left: 2px; }
      }
      
      .indicator-range {
        margin-top: 4px;
        
        .range-bar {
          position: relative;
          height: 4px;
          background: rgba(64, 158, 255, 0.2);
          border-radius: 2px;
          
          .range-fill {
            height: 100%;
            background: linear-gradient(90deg, #67C23A, #409EFF);
            border-radius: 2px;
          }
          
          .range-marker {
            position: absolute;
            top: -2px;
            width: 8px;
            height: 8px;
            background: #fff;
            border-radius: 50%;
            transform: translateX(-50%);
          }
        }
        
        .range-text { font-size: 8px; color: #909399; margin-top: 2px; display: block; }
      }
    }
  }
}

.tailwater-chart { flex: 1; min-height: 100px; }

.tailwater-stats {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 6px;
  padding: 6px;
  
  .tw-stat {
    background: rgba(15, 23, 42, 0.7);
    border-radius: 1px;
    padding: 1.5px;
    display: flex;
    flex-direction: column;
    align-items: center;
    justify-content: center;
    border: 1px solid rgba(64, 158, 255, 0.2);
    backdrop-filter: blur(8px);
    transition: all 0.3s ease;
    
    .tw-stat-name { font-size: 10px; color: #e2e8f0; font-weight: 500; margin-bottom: 4px; text-align: center; }
    .tw-stat-value { font-size: 14px; font-weight: 600; color: #67C23A; &.warning { color: #E6A23C; } margin-bottom: 2px; text-align: center; }
    .tw-stat-standard { font-size: 9px; color: #909399; text-align: center; }
  }
}

.warning-list-container {
  max-height: 280px;
  overflow-y: auto;
  
  .warning-item {
    display: flex;
    align-items: flex-start;
    gap: 10px;
    padding: 10px 12px;
    border-bottom: 1px solid rgba(64, 158, 255, 0.1);
    cursor: pointer;
    transition: background 0.2s;
    
    &:hover { background: rgba(64, 158, 255, 0.1); }
    
    .warning-indicator {
      width: 8px;
      height: 8px;
      border-radius: 50%;
      margin-top: 4px;
      flex-shrink: 0;
    }
    
    &.danger .warning-indicator { background: #F56C6C; animation: pulse 1.5s infinite; }
    &.warning .warning-indicator { background: #E6A23C; }
    &.info .warning-indicator { background: #409EFF; }
    
    .warning-content {
      flex: 1;
      min-width: 0;
      
      .warning-header {
        display: flex;
        justify-content: space-between;
        margin-bottom: 4px;
        
        .warning-type { font-size: 10px; color: #409EFF; }
        .warning-time { font-size: 9px; color: #909399; }
      }
      
      .warning-title { font-size: 12px; color: #fff; margin-bottom: 4px; }
      
      .warning-location {
        display: flex;
        align-items: center;
        gap: 4px;
        font-size: 10px;
        color: #909399;
        margin-bottom: 6px;
      }
      
      .ai-suggestion {
        display: flex;
        align-items: flex-start;
        gap: 6px;
        padding: 6px 8px;
        background: rgba(64, 158, 255, 0.1);
        border-radius: 4px;
        margin-bottom: 6px;
        
        .el-icon { color: #409EFF; font-size: 14px; flex-shrink: 0; margin-top: 2px; }
        span { font-size: 10px; color: #c0c4cc; line-height: 1.4; }
      }
      
      .related-devices {
        display: flex;
        align-items: center;
        gap: 6px;
        flex-wrap: wrap;
        
        .related-label { font-size: 9px; color: #909399; }
        
        .el-tag { 
          font-size: 9px; 
          padding: 0 6px;
          height: 18px;
          line-height: 16px;
        }
      }
    }
    
    .warning-actions {
      flex-shrink: 0;
    }
  }
}

@keyframes pulse {
  0%, 100% { opacity: 1; transform: scale(1); }
  50% { opacity: 0.5; transform: scale(1.2); }
}

.species-chart { height: 140px; }

.device-status-grid {
  padding: 8px;
  display: flex;
  flex-direction: column;
  gap: 8px;
  
  .device-item {
    display: flex;
    align-items: center;
    gap: 10px;
    padding: 8px;
    background: rgba(64, 158, 255, 0.05);
    border-radius: 6px;
    cursor: pointer;
    transition: background 0.2s;
    
    &:hover { background: rgba(64, 158, 255, 0.1); }
    
    .device-icon {
      width: 32px;
      height: 32px;
      display: flex;
      align-items: center;
      justify-content: center;
      border-radius: 6px;
      font-size: 16px;
      
      &.online { background: rgba(103, 194, 58, 0.2); color: #67C23A; }
      &.warning { background: rgba(230, 162, 60, 0.2); color: #E6A23C; }
    }
    
    .device-info {
      flex: 1;
      min-width: 0;
      
      .device-name { font-size: 11px; color: #fff; display: block; margin-bottom: 4px; }
      
      .device-progress {
        display: flex;
        align-items: center;
        gap: 8px;
        
        .el-progress { flex: 1; }
        .device-count { font-size: 10px; color: #909399; white-space: nowrap; }
      }
    }
    
    .device-status {
      font-size: 10px;
      padding: 2px 6px;
      border-radius: 4px;
      
      &.online { background: rgba(103, 194, 58, 0.2); color: #67C23A; }
      &.warning { background: rgba(230, 162, 60, 0.2); color: #E6A23C; }
    }
  }
}

.heatmap-chart { height: 130px; }

.dispatch-form {
  .dispatch-warning-info {
    .dispatch-row {
      display: flex;
      margin-bottom: 8px;
      
      .dispatch-label { width: 80px; color: #909399; font-size: 13px; flex-shrink: 0; }
      .dispatch-value { color: #303133; font-size: 13px; &.ai { color: #409EFF; } }
    }
  }
}

.drilldown-content {
  .drilldown-chart { height: 250px; }
  
  .drilldown-table {
    margin-top: 16px;
    
    :deep(.el-table) {
      background: transparent;
      
      th.el-table__cell { background: rgba(64, 158, 255, 0.1); color: #909399; }
      td.el-table__cell { border-bottom: 1px solid rgba(64, 158, 255, 0.1); }
      tr { background: transparent; &:hover > td { background: rgba(64, 158, 255, 0.05); } }
    }
  }
}

:deep(.el-radio-button__inner) {
  background: rgba(64, 158, 255, 0.1);
  border-color: rgba(64, 158, 255, 0.3);
  color: #909399;
  padding: 5px 10px;
  
  &:hover { color: #409EFF; }
}

:deep(.el-radio-button__original-radio:checked + .el-radio-button__inner) {
  background: #409EFF;
  border-color: #409EFF;
  color: #fff;
}

:deep(.el-select) {
  .el-input__wrapper {
    background: rgba(64, 158, 255, 0.1);
    border-color: rgba(64, 158, 255, 0.3);
    box-shadow: none;
  }
  
  .el-input__inner { color: #fff; }
}

:deep(.el-input) {
  .el-input__wrapper {
    background: rgba(64, 158, 255, 0.1);
    border-color: rgba(64, 158, 255, 0.3);
    box-shadow: none;
  }
  
  .el-input__inner { color: #fff; &::placeholder { color: #909399; } }
}

:deep(.el-dialog) {
  background: #1a3a5c;
  border: 1px solid rgba(64, 158, 255, 0.3);
  
  .el-dialog__title { color: #fff; }
  .el-dialog__headerbtn .el-dialog__close { color: #909399; &:hover { color: #409EFF; } }
}

:deep(.el-form-item__label) { color: #909399; }

:deep(.el-divider) { border-color: rgba(64, 158, 255, 0.2); }
</style>