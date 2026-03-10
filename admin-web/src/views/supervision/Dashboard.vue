<template>
  <div class="dashboard-container" :class="{ 'fullscreen-mode': isFullscreen }">
    <div class="dashboard-header">
      <div class="header-left">
        <h1 class="main-title">全域渔业态势一张图</h1>
        <span class="sub-title">空-水-岸协同感知 · 智慧水产养殖监管平台</span>
      </div>
      <div class="header-center">
        <div class="view-switcher">
          <el-radio-group v-model="currentView" size="small" @change="handleViewSwitch">
            <el-radio-button label="supervision">
              <el-icon><Monitor /></el-icon> 监管视角
            </el-radio-button>
            <el-radio-button label="farmer">
              <el-icon><User /></el-icon> 养殖户视角
            </el-radio-button>
            <el-radio-button label="expert">
              <el-icon><Collection /></el-icon> 专家视角
            </el-radio-button>
          </el-radio-group>
        </div>
        <div class="navigation-dropdown">
          <el-dropdown @command="handleNavigation">
            <el-button type="primary" size="small">
              <el-icon><Menu /></el-icon>
              快速导航
              <el-icon class="el-icon--right"><arrow-down /></el-icon>
            </el-button>
            <template #dropdown>
              <el-dropdown-menu>
                <el-dropdown-item command="/supervision/device-management">
                  <el-icon><Cpu /></el-icon>
                  设备管理
                </el-dropdown-item>
                <el-dropdown-item command="/supervision/enforcement">
                  <el-icon><Document /></el-icon>
                  执法管理
                </el-dropdown-item>
                <el-dropdown-item command="/supervision/traceability">
                  <el-icon><Link /></el-icon>
                  溯源管理
                </el-dropdown-item>
                <el-dropdown-item command="/supervision/warning-center">
                  <el-icon><Warning /></el-icon>
                  预警中心
                </el-dropdown-item>
                <el-dropdown-item divided command="/marine-supervision/density-control">
                  <el-icon><DataAnalysis /></el-icon>
                  养殖密度管控
                </el-dropdown-item>
                <el-dropdown-item command="/marine-supervision/trash-management">
                  <el-icon><Delete /></el-icon>
                  海漂垃圾治理
                </el-dropdown-item>
                <el-dropdown-item command="/marine-supervision/tailwater-monitor">
                  <el-icon><Water /></el-icon>
                  尾水排放监测
                </el-dropdown-item>
              </el-dropdown-menu>
            </template>
          </el-dropdown>
        </div>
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
            <el-icon><component :is="isFullscreen ? 'CloseBold' : 'FullScreen'" /></el-icon>
          </el-button>
        </div>
      </div>
    </div>

    <div class="dashboard-content">
      <div class="sidebar-panel">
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
              <el-icon><Cpu /></el-icon>
              感知设备状态
            </span>
            <el-button type="primary" size="small" text @click="refreshDevices">
              <el-icon><Refresh /></el-icon>
            </el-button>
          </div>
          <div class="device-status-grid">
            <div class="device-item" v-for="device in deviceList" :key="device.type" @click="handleDeviceDrilldown(device)">
              <div class="device-icon" :class="device.status">
                <el-icon><component :is="device.icon" /></el-icon>
              </div>
              <div class="device-info">
                <span class="device-name">{{ device.name }}</span>
                <div class="device-progress">
                  <el-progress
                    :percentage="Math.round(device.online / device.total * 100)"
                    :color="device.status === 'online' ? '#67C23A' : '#E6A23C'"
                    :show-text="false"
                    :stroke-width="6"
                  />
                  <span class="device-count">{{ device.online }}/{{ device.total }}</span>
                </div>
              </div>
              <div class="device-status" :class="device.status">
                {{ device.statusText }}
              </div>
            </div>
          </div>
        </div>
      </div>

      <div class="main-content-area">
        <div class="map-section">
          <div class="map-toolbar">
            <div class="toolbar-left">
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
            </div>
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
              <el-checkbox v-model="showDeviceLayer">设备点位</el-checkbox>
              <el-checkbox v-model="showWarningLayer">预警点位</el-checkbox>
              <el-checkbox v-model="showBoundaryLayer">养殖边界</el-checkbox>
              <el-checkbox v-model="showHeatLayer">热力图层</el-checkbox>
              <el-checkbox v-model="showTrajectoryLayer">轨迹回放</el-checkbox>
            </div>
          </div>
          <div class="map-wrapper">
            <div ref="mapChartRef" class="map-container" @click="handleMapClick"></div>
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
              <div class="legend-title">空-水-岸设备图例</div>
              <div class="legend-items">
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
                <el-select v-model="waterQualityPond" size="small" style="width: 100px">
                  <el-option label="全部塘口" value="all" />
                  <el-option label="1号塘" value="pond1" />
                  <el-option label="2号塘" value="pond2" />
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
            <div ref="tailwaterChartRef" class="tailwater-chart-container"></div>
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
          <div ref="speciesChartRef" class="species-chart-container"></div>
        </div>

          <div class="panel-section">
    <div class="section-header">
      <span class="section-title">
        <el-icon><Timer /></el-icon>
        今日农事活动轴
      </span>
    </div>
    <div class="activity-timeline">
      <div class="timeline-container">
        <div class="timeline-track">
          <div class="time-labels">
            <span>00:00</span>
            <span>06:00</span>
            <span>12:00</span>
            <span>18:00</span>
            <span>24:00</span>
          </div>
          <div class="activity-bars">
            <div 
              v-for="(activity, index) in todayActivities" 
              :key="index"
              class="activity-bar"
              :style="{ 
                left: activity.start + '%', 
                width: activity.duration + '%',
                backgroundColor: activity.color 
              }"
              :title="activity.name"
            ></div>
          </div>
        </div>
      </div>
      <div class="activity-legend">
        <div v-for="type in activityTypes" :key="type.name" class="legend-item">
          <span class="legend-color" :style="{ backgroundColor: type.color }"></span>
          <span class="legend-text">{{ type.name }}</span>
        </div>
      </div>
    </div>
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
          <div class="device-status-grid">
            <div class="device-item" v-for="device in deviceList" :key="device.type" @click="handleDeviceDrilldown(device)">
              <div class="device-icon" :class="device.status">
                <el-icon><component :is="device.icon" /></el-icon>
              </div>
              <div class="device-info">
                <span class="device-name">{{ device.name }}</span>
                <div class="device-progress">
                  <el-progress
                    :percentage="Math.round(device.online / device.total * 100)"
                    :color="device.status === 'online' ? '#67C23A' : '#E6A23C'"
                    :show-text="false"
                    :stroke-width="4"
                  />
                  <span class="device-count">{{ device.online }}/{{ device.total }}</span>
                </div>
              </div>
              <div class="device-status" :class="device.status">
                {{ device.statusText }}
              </div>
            </div>
          </div>
        </div>



        <div class="panel-section eco-assessment-section">
          <div class="section-header">
            <span class="section-title">
              <el-icon><Leaf /></el-icon>
              区域生态环境评估
            </span>
            <el-tag :type="ecoAssessment.level === '优' ? 'success' : ecoAssessment.level === '良' ? '' : ecoAssessment.level === '中' ? 'warning' : 'danger'" size="small">
              {{ ecoAssessment.level }}
            </el-tag>
          </div>
          <div class="eco-assessment-content">
            <div class="eco-score-display">
              <div class="score-ring">
                <el-progress
                  type="dashboard"
                  :percentage="ecoAssessment.score"
                  :color="getEcoScoreColor(ecoAssessment.score)"
                  :width="80"
                  :stroke-width="8"
                >
                  <template #default>
                    <span class="score-value">{{ ecoAssessment.score }}</span>
                    <span class="score-label">生态评分</span>
                  </template>
                </el-progress>
              </div>
              <div class="score-details">
                <div class="detail-item" v-for="item in ecoAssessment.dimensions" :key="item.name">
                  <div class="detail-header">
                    <span class="detail-name">{{ item.name }}</span>
                    <span class="detail-score" :class="item.status">{{ item.score }}分</span>
                  </div>
                  <el-progress
                    :percentage="item.score"
                    :color="getEcoScoreColor(item.score)"
                    :show-text="false"
                    :stroke-width="4"
                  />
                </div>
              </div>
            </div>
            <div class="eco-indicators">
              <div class="indicator-row" v-for="ind in ecoIndicators" :key="ind.name">
                <span class="ind-name">{{ ind.name }}</span>
                <div class="ind-bar">
                  <div class="ind-fill" :style="{ width: ind.percent + '%' }" :class="ind.status"></div>
                </div>
                <span class="ind-value" :class="ind.status">{{ ind.value }}{{ ind.unit }}</span>
              </div>
            </div>
            <div class="eco-suggestions" v-if="ecoSuggestions.length">
              <div class="suggestion-header">
                <el-icon><Warning /></el-icon>
                <span>优化建议</span>
              </div>
              <div class="suggestion-list">
                <div class="suggestion-item" v-for="(sug, idx) in ecoSuggestions" :key="idx">
                  <span class="sug-priority" :class="sug.priority">{{ sug.priority === 'high' ? '紧急' : sug.priority === 'medium' ? '一般' : '建议' }}</span>
                  <span class="sug-text">{{ sug.text }}</span>
                </div>
              </div>
            </div>
          </div>
        </div>

        <div class="panel-section">
          <div class="section-header">
            <span class="section-title">
              <el-icon><Calendar /></el-icon>
              区域分布热力图
            </span>
            <el-select v-model="heatmapType" size="small" style="width: 80px">
              <el-option label="养殖密度" value="density" />
              <el-option label="预警分布" value="warning" />
              <el-option label="设备分布" value="device" />
            </el-select>
          </div>
          <div ref="heatmapChartRef" class="heatmap-chart-container"></div>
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
  </div>
</template>

<script setup>
import { ref, computed, onMounted, onUnmounted, watch, shallowRef, nextTick } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElNotification } from 'element-plus'
import * as echarts from 'echarts'
import {
  Location, Cpu, Position, Ship, VideoCamera, Odometer,
  TrendCharts, Bell, Calendar, Warning, CircleCheck,
  DataAnalysis, Timer, PieChart, Grid, Picture, MapLocation,
  Search, Plus, Minus, RefreshRight, Close, Refresh,
  Download, ArrowRight, Monitor, User, Collection,
  OfficeBuilding, FullScreen, CloseBold, Leaf, Link,
  Menu, Document, Delete, Water, arrowDown
} from '@element-plus/icons-vue'


const router = useRouter()

const currentDate = ref('')
const currentTime = ref('')
const mapType = ref('satellite')
const heatmapType = ref('density')
const deviceViewType = ref('all')
const operationViewMode = ref('pie')
const waterQualityView = ref('radar')
const waterQualityPond = ref('all')
const searchLocation = ref('')
const showDeviceLayer = ref(true)
const showWarningLayer = ref(true)
const showBoundaryLayer = ref(true)
const showHeatLayer = ref(false)
const showTrajectoryLayer = ref(true)
const selectedBaseInfo = ref(null)
const selectedPointInfo = ref(null)
const pointDetailTab = ref('realtime')
const tailwaterStatus = ref('normal')
const currentView = ref('supervision')
const isFullscreen = ref(false)
const showDispatchDialog = ref(false)
const showDrilldownDialog = ref(false)
const drilldownTitle = ref('')
const drilldownData = ref([])
const currentWarning = ref(null)

const showAirLayer = ref(true)
const showWaterLayer = ref(true)
const showShoreLayer = ref(true)

const dispatchForm = ref({
  handler: '',
  deadline: '',
  description: '',
  evidence: []
})

const overviewStats = computed(() => {
  const totalDevices = deviceList.value.reduce((sum, device) => sum + device.total, 0)
  const warningCount = warningList.value.length
  return {
    totalArea: 1280,
    totalPonds: 86,
    totalDevices,
    warningCount
  }
})

const deviceQuickStats = computed(() => {
  const drone = deviceList.value.find(d => d.type === 'drone')
  const boat = deviceList.value.find(d => d.type === 'boat')
  const camera = deviceList.value.find(d => d.type === 'camera')
  const sensor = deviceList.value.find(d => d.type === 'sensor')
  
  return [
    { label: '无人机', value: drone?.online || 0, type: 'air', icon: Position, offline: drone ? drone.total - drone.online : 0 },
    { label: '无人船', value: boat?.online || 0, type: 'water', icon: Ship, offline: boat ? boat.total - boat.online : 0 },
    { label: '摄像头', value: camera?.online || 0, type: 'shore', icon: VideoCamera, offline: camera ? camera.total - camera.online : 0 },
    { label: '传感器', value: sensor?.online || 0, type: 'sensor', icon: Odometer, offline: sensor ? sensor.total - sensor.online : 0 }
  ]
})

const filteredDeviceStats = computed(() => {
  if (deviceViewType.value === 'all') return deviceQuickStats.value
  return deviceQuickStats.value.filter(s => s.type === deviceViewType.value || (deviceViewType.value === 'shore' && s.type === 'sensor'))
})

const airDeviceCount = computed(() => {
  const device = deviceList.value.find(d => d.type === 'drone')
  return device?.online || 0
})
const waterDeviceCount = computed(() => {
  const device = deviceList.value.find(d => d.type === 'boat')
  return device?.online || 0
})
const shoreDeviceCount = computed(() => {
  const camera = deviceQuickStats.value.find(s => s.type === 'shore')
  const sensor = deviceQuickStats.value.find(s => s.type === 'sensor')
  return (camera?.value || 0) + (sensor?.value || 0)
})

const airDeviceOnline = computed(() => {
  const device = deviceList.value.find(d => d.type === 'drone')
  return device?.online || 0
})
const airDeviceTotal = computed(() => {
  const device = deviceList.value.find(d => d.type === 'drone')
  return device?.total || 0
})
const waterDeviceOnline = computed(() => {
  const device = deviceList.value.find(d => d.type === 'boat')
  return device?.online || 0
})
const waterDeviceTotal = computed(() => {
  const device = deviceList.value.find(d => d.type === 'boat')
  return device?.total || 0
})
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

const ecoAssessment = reactive({
  score: 82,
  level: '良',
  dimensions: [
    { name: '水质环境', score: 85, status: 'good' },
    { name: '尾水排放', score: 78, status: 'warning' },
    { name: '碳足迹', score: 72, status: 'warning' },
    { name: '生态平衡', score: 88, status: 'good' }
  ]
})

const ecoIndicators = reactive([
  { name: 'COD浓度', value: 18.5, unit: 'mg/L', percent: 37, status: 'good' },
  { name: '氨氮浓度', value: 1.8, unit: 'mg/L', percent: 36, status: 'good' },
  { name: '总磷浓度', value: 0.42, unit: 'mg/L', percent: 42, status: 'good' },
  { name: '碳排放量', value: 45.8, unit: 't/月', percent: 65, status: 'warning' }
])

const ecoSuggestions = reactive([
  { priority: 'high', text: '恒兴番禺基地尾水排放超标，建议启动智能处理系统' },
  { priority: 'medium', text: '区域碳排放量偏高，建议优化增氧设备运行策略' },
  { priority: 'low', text: '建议增加生态湿地面积，提升生态自净能力' }
])

const traceData = reactive({
  coverage: 96.8,
  blockchainRate: 94.5,
  scanCount: 1256,
  seedlingCount: 385,
  seedlingRate: 98.2,
  breedingCount: 2156,
  breedingRate: 96.5,
  productCount: 289,
  productRate: 95.8
})

const traceAlerts = reactive([
  { type: 'warning', typeText: '存证延迟', message: '3条养殖记录待上链存证', time: '10分钟前' },
  { type: 'error', typeText: '溯源中断', message: '批次T2025022202溯源链不完整', time: '2小时前' },
  { type: 'info', typeText: '扫码异常', message: '溯源码TR2025022101001扫码量突增', time: '今天' }
])

const traceTrendChartRef = ref(null)

const getEcoScoreColor = (score) => {
  if (score >= 90) return '#67C23A'
  if (score >= 80) return '#409EFF'
  if (score >= 70) return '#E6A23C'
  return '#F56C6C'
}

const activeWarningCount = computed(() => warningList.value.filter(w => w.level === 'danger' || w.level === 'warning').length)
const normalPondCount = computed(() => {
  const total = overviewStats.value.totalPonds || 86
  const warning = baseInfoList.value.filter(b => b.status === 'warning').length
  const danger = baseInfoList.value.filter(b => b.status === 'danger').length
  return total - warning - danger
})
const baseCount = computed(() => baseInfoList.value.length)

const deviceDistributionRef = ref(null)
const operationChartRef = ref(null)
const waterQualityChartRef = ref(null)
const mapChartRef = ref(null)
const tailwaterChartRef = ref(null)
const speciesChartRef = ref(null)
const heatmapChartRef = ref(null)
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

const selectedIndicator = ref(null)

const updateTime = () => {
  const now = new Date()
  currentDate.value = now.toLocaleDateString('zh-CN', { year: 'numeric', month: '2-digit', day: '2-digit', weekday: 'long' })
  currentTime.value = now.toLocaleTimeString('zh-CN', { hour: '2-digit', minute: '2-digit', second: '2-digit' })
}

const handleViewSwitch = (view) => {
  if (view === 'farmer') {
    router.push('/service/dashboard')
  } else if (view === 'expert') {
    ElMessage.info('专家视角功能开发中')
  }
}

const handleNavigation = (path) => {
  router.push(path)
}
const handleStatDrilldown = (type) => {
  drilldownTitle.value = {
    area: '养殖面积详情',
    ponds: '塘口数量详情',
    devices: '感知设备详情',
    warnings: '预警事件详情'
  }[type]

  drilldownData.value = {
    area: [
      { name: '恒兴南沙基地', value: '500亩', status: '正常', statusType: 'success', updateTime: '2025-07-15 10:30' },
      { name: '太二顺德基地', value: '300亩', status: '正常', statusType: 'success', updateTime: '2025-07-15 10:30' },
      { name: '佛山南海基地', value: '200亩', status: '预警', statusType: 'warning', updateTime: '2025-07-15 10:30' },
      { name: '肇庆高要基地', value: '180亩', status: '正常', statusType: 'success', updateTime: '2025-07-15 10:30' },
      { name: '广州番禺基地', value: '100亩', status: '异常', statusType: 'danger', updateTime: '2025-07-15 10:30' }
    ],
    ponds: [
      { name: '恒兴南沙基地', value: '20口', status: '正常', statusType: 'success', updateTime: '2025-07-15 10:30' },
      { name: '太二顺德基地', value: '15口', status: '正常', statusType: 'success', updateTime: '2025-07-15 10:30' },
      { name: '佛山南海基地', value: '12口', status: '预警', statusType: 'warning', updateTime: '2025-07-15 10:30' },
      { name: '肇庆高要基地', value: '24口', status: '正常', statusType: 'success', updateTime: '2025-07-15 10:30' },
      { name: '广州番禺基地', value: '15口', status: '异常', statusType: 'danger', updateTime: '2025-07-15 10:30' }
    ],
    devices: [
      { name: '无人机', value: '3台', status: '在线', statusType: 'success', updateTime: '2025-07-15 10:30' },
      { name: '无人船', value: '2台', status: '在线', statusType: 'success', updateTime: '2025-07-15 10:30' },
      { name: '岸基摄像头', value: '52台', status: '部分离线', statusType: 'warning', updateTime: '2025-07-15 10:30' },
      { name: '水质传感器', value: '86台', status: '在线', statusType: 'success', updateTime: '2025-07-15 10:30' },
      { name: '水下声呐', value: '6台', status: '部分离线', statusType: 'warning', updateTime: '2025-07-15 10:30' }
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

const handleSearch = () => {
  if (searchLocation.value) {
    ElMessage.info(`搜索: ${searchLocation.value}`)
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

const zoomIn = () => {
  if (mapChart.value) {
    const option = mapChart.value.getOption()
    mapChart.value.setOption({ geo: { zoom: (option.geo[0].zoom || 7) * 1.2 } })
  }
}

const zoomOut = () => {
  if (mapChart.value) {
    const option = mapChart.value.getOption()
    mapChart.value.setOption({ geo: { zoom: (option.geo[0].zoom || 7) / 1.2 } })
  }
}

const resetMap = () => {
  if (mapChart.value) {
    mapChart.value.setOption({ geo: { zoom: 7, center: [113.2, 22.9] } })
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
        let baseValue
        switch(type) {
          case '无人机':
            baseValue = deviceList.value.find(d => d.type === 'drone')?.online || 0
            break
          case '无人船':
            baseValue = deviceList.value.find(d => d.type === 'boat')?.online || 0
            break
          case '摄像头':
            baseValue = deviceList.value.find(d => d.type === 'camera')?.online || 0
            break
          case '传感器':
            baseValue = deviceList.value.find(d => d.type === 'sensor')?.online || 0
            break
          case '声呐':
            baseValue = deviceList.value.find(d => d.type === 'sonar')?.online || 0
            break
          default:
            baseValue = 0
        }
        const variation = Math.floor(Math.random() * 3) - 1
        data.push([j, i, Math.max(0, baseValue + variation)])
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
      tooltip: { trigger: 'item', backgroundColor: 'rgba(13, 35, 57, 0.95)', borderColor: '#409EFF', textStyle: { color: '#fff' }, formatter: '{b}: {c}次 ({d}%)' },
      series: [{
        type: 'pie', radius: ['35%', '60%'], center: ['50%', '50%'], roseType: 'area',
        itemStyle: { borderRadius: 6, borderColor: '#0d1b2a', borderWidth: 2 },
        label: { show: false },
        emphasis: { label: { show: true, fontSize: 12, fontWeight: 'bold', color: '#fff' }, itemStyle: { shadowBlur: 20, shadowColor: 'rgba(0, 0, 0, 0.5)' } },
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
    waterQualityChart.value.setOption({
      tooltip: { trigger: 'item', backgroundColor: 'rgba(13, 35, 57, 0.95)', borderColor: '#409EFF', textStyle: { color: '#fff' } },
      legend: { data: ['当前值', '标准值'], textStyle: { color: '#909399' }, top: '5%', right: '5%' },
      radar: {
        indicator: [
          { name: '溶解氧', max: 15 }, { name: 'pH值', max: 10 }, { name: '氨氮', max: 2 },
          { name: '亚硝酸盐', max: 1 }, { name: '浊度', max: 50 }, { name: '水温', max: 35 }
        ],
        center: ['50%', '55%'], radius: '60%',
        axisName: { color: '#909399', fontSize: 10 },
        splitArea: { areaStyle: { color: ['rgba(64, 158, 255, 0.05)', 'rgba(64, 158, 255, 0.1)'] } },
        axisLine: { lineStyle: { color: 'rgba(64, 158, 255, 0.3)' } },
        splitLine: { lineStyle: { color: 'rgba(64, 158, 255, 0.3)' } }
      },
      series: [{
        type: 'radar',
        data: [
          { value: [7.2, 7.8, 0.35, 0.15, 18, 26], name: '当前值', symbol: 'circle', symbolSize: 5, lineStyle: { color: '#409EFF', width: 2 }, areaStyle: { color: 'rgba(64, 158, 255, 0.3)' }, itemStyle: { color: '#409EFF' } },
          { value: [8, 7.5, 0.3, 0.1, 15, 25], name: '标准值', symbol: 'circle', symbolSize: 3, lineStyle: { color: '#67C23A', width: 1, type: 'dashed' }, areaStyle: { color: 'rgba(103, 194, 58, 0.1)' }, itemStyle: { color: '#67C23A' } }
        ]
      }]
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

const initMapChart = () => {
  if (!mapChartRef.value) return
  if (mapChart.value) {
    mapChart.value.dispose()
  }
  mapChart.value = echarts.init(mapChartRef.value)

  const geoCoordMap = {
    '广州南沙': [113.5, 22.8], '广州番禺': [113.4, 22.9], '佛山顺德': [113.2, 22.8],
    '佛山南海': [113.1, 23.0], '肇庆高要': [112.5, 23.0]
  }

  const baseData = [
    { name: '广州南沙', value: 500, status: 'normal', ponds: 20, species: '生鱼/罗虾', area: 500, statusText: '正常', airDevice: 1, waterDevice: 1, shoreDevice: 25 },
    { name: '广州番禺', value: 100, status: 'warning', ponds: 15, species: '草鱼', area: 100, statusText: '预警', airDevice: 0, waterDevice: 1, shoreDevice: 10 },
    { name: '佛山顺德', value: 300, status: 'normal', ponds: 15, species: '生鱼', area: 300, statusText: '正常', airDevice: 1, waterDevice: 0, shoreDevice: 18 },
    { name: '佛山南海', value: 200, status: 'danger', ponds: 12, species: '鲈鱼', area: 200, statusText: '异常', airDevice: 0, waterDevice: 0, shoreDevice: 12 },
    { name: '肇庆高要', value: 180, status: 'normal', ponds: 24, species: '鳜鱼', area: 180, statusText: '正常', airDevice: 1, waterDevice: 0, shoreDevice: 15 }
  ]

  const baseInfoList = computed(() => baseData)

  const airDevices = [
    { name: 'UAV-01', coord: [113.5, 22.8], status: 'online' },
    { name: 'UAV-02', coord: [113.2, 22.8], status: 'online' },
    { name: 'UAV-03', coord: [112.5, 23.0], status: 'online' }
  ]

  const waterDevices = [
    { name: 'USV-01', coord: [113.5, 22.8], status: 'online' },
    { name: 'USV-02', coord: [113.2, 22.8], status: 'online' }
  ]

  const shoreDevices = [
    { name: 'CAM-01', coord: [113.5, 22.8], status: 'online' },
    { name: 'CAM-02', coord: [113.4, 22.9], status: 'offline' },
    { name: 'SENSOR-01', coord: [113.2, 22.8], status: 'online' }
  ]

  const convertData = (data) => {
    return data.map(item => {
      const coord = geoCoordMap[item.name]
      return coord ? {
        name: item.name, value: [...coord, item.value],
        itemStyle: { color: item.status === 'normal' ? '#67C23A' : item.status === 'warning' ? '#E6A23C' : '#F56C6C' },
        ...item
      } : null
    }).filter(Boolean)
  }

  const trajectoryData = [
    { coords: [[113.5, 22.8], [113.45, 22.85], [113.4, 22.9], [113.35, 22.95], [113.3, 22.85]], lineStyle: { color: '#409EFF' } },
    { coords: [[113.2, 22.8], [113.15, 22.85], [113.1, 22.9], [113.05, 22.95], [113.0, 23.0]], lineStyle: { color: '#67C23A' } }
  ]

  mapChart.value.setOption({
    backgroundColor: 'transparent',
    tooltip: {
      trigger: 'item', backgroundColor: 'rgba(13, 35, 57, 0.95)', borderColor: '#409EFF', textStyle: { color: '#fff' },
      formatter: (params) => {
        if (params.seriesType === 'effectScatter' && params.data) {
          return `<div style="padding: 8px;">
            <div style="font-size: 14px; font-weight: bold; margin-bottom: 8px;">${params.name}</div>
            <div>养殖面积: ${params.data.area}亩</div>
            <div>塘口数量: ${params.data.ponds}口</div>
            <div>养殖品种: ${params.data.species}</div>
            <div>空基设备: ${params.data.airDevice || 0}台</div>
            <div>水基设备: ${params.data.waterDevice || 0}台</div>
            <div>岸基设备: ${params.data.shoreDevice || 0}台</div>
            <div>状态: <span style="color: ${params.data.itemStyle.color}">${params.data.statusText}</span></div>
          </div>`
        }
        return params.name || ''
      }
    },
    geo: {
      map: 'guangdong', roam: true, zoom: 7, center: [113.2, 22.9], label: { show: false },
      itemStyle: { areaColor: '#0d1b2a', borderColor: '#409EFF', borderWidth: 1 },
      emphasis: { itemStyle: { areaColor: '#1a3a5c' } },
      regions: [
        { name: '广州市', itemStyle: { areaColor: 'rgba(64, 158, 255, 0.15)' } },
        { name: '佛山市', itemStyle: { areaColor: 'rgba(103, 194, 58, 0.15)' } },
        { name: '肇庆市', itemStyle: { areaColor: 'rgba(230, 162, 60, 0.15)' } }
      ]
    },
    series: [
      {
        type: 'effectScatter', coordinateSystem: 'geo', data: convertData(baseData),
        symbolSize: (val) => Math.sqrt(val[2]) / 2 + 15, showEffectOn: 'render',
        rippleEffect: { brushType: 'stroke', scale: 3, period: 4 },
        label: { show: true, position: 'right', formatter: '{b}', color: '#fff', fontSize: 11 },
        itemStyle: { shadowBlur: 10, shadowColor: 'rgba(64, 158, 255, 0.5)' }, zlevel: 1
      },
      {
        type: 'scatter', coordinateSystem: 'geo', name: '空基设备',
        symbol: 'path://M1705.06,1318.313v-89.254l-319.9-221.799l0.073-208.063c0.521-84.662-26.629-121.796-63.961-121.491c-37.332-0.305-64.482,36.829-63.961,121.491l0.073,208.063l-319.9,221.799v89.254l330.343-157.288l12.238,241.308l-134.449,92.931l0.531,42.034l175.125-42.917l175.125,42.917l0.531-42.034l-134.449-92.931l12.238-241.308L1705.06,1318.313z',
        symbolSize: 20, data: showAirLayer.value ? airDevices.map(d => ({
          name: d.name, value: [...d.coord, 1],
          itemStyle: { color: d.status === 'online' ? '#409EFF' : '#909399' },
          symbol: 'path://M1705.06,1318.313v-89.254l-319.9-221.799l0.073-208.063c0.521-84.662-26.629-121.796-63.961-121.491c-37.332-0.305-64.482,36.829-63.961,121.491l0.073,208.063l-319.9,221.799v89.254l330.343-157.288l12.238,241.308l-134.449,92.931l0.531,42.034l175.125-42.917l175.125,42.917l0.531-42.034l-134.449-92.931l12.238-241.308L1705.06,1318.313z'
        })) : [], zlevel: 2
      },
      {
        type: 'scatter', coordinateSystem: 'geo', name: '水基设备',
        symbol: 'circle', symbolSize: 15,
        data: showWaterLayer.value ? waterDevices.map(d => ({
          name: d.name, value: [...d.coord, 1],
          itemStyle: { color: d.status === 'online' ? '#67C23A' : '#909399' }
        })) : [], zlevel: 2
      },
      {
        type: 'scatter', coordinateSystem: 'geo', name: '岸基设备',
        symbol: 'rect', symbolSize: 10,
        data: showShoreLayer.value ? shoreDevices.map(d => ({
          name: d.name, value: [...d.coord, 1],
          itemStyle: { color: d.status === 'online' ? '#E6A23C' : '#909399' }
        })) : [], zlevel: 2
      },
      {
        type: 'lines', coordinateSystem: 'geo', zlevel: 2,
        effect: { show: showTrajectoryLayer.value, period: 6, trailLength: 0.2, symbol: 'arrow', symbolSize: 6, color: '#409EFF' },
        lineStyle: { width: 1, curveness: 0.2, opacity: 0.6 },
        data: showTrajectoryLayer.value ? trajectoryData : []
      }
    ]
  })

  fetch('https://geo.datav.aliyun.com/areas_v3/bound/440000_full.json')
    .then(response => response.json())
    .then(data => {
      echarts.registerMap('guangdong', data)
      mapChart.value.setOption({ geo: { map: 'guangdong' } })
    })
    .catch(() => {
      mapChart.value.setOption({ title: { text: '地图数据加载中...', left: 'center', top: 'center', textStyle: { color: '#909399', fontSize: 14 } } })
    })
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
    legend: { orient: 'vertical', right: '5%', top: 'center', textStyle: { color: '#909399', fontSize: 10 }, itemWidth: 10, itemHeight: 10 },
    series: [{
      type: 'pie', radius: ['30%', '55%'], center: ['35%', '50%'], avoidLabelOverlap: false,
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

const initHeatmapChart = () => {
  if (!heatmapChartRef.value) return
  if (heatmapChart.value) {
    heatmapChart.value.dispose()
  }
  heatmapChart.value = echarts.init(heatmapChartRef.value)

  const hours = ['00', '04', '08', '12', '16', '20']
  const days = ['周一', '周二', '周三', '周四', '周五', '周六', '周日']

  const data = []
  for (let i = 0; i < 7; i++) {
    for (let j = 0; j < 6; j++) {
      data.push([j, i, Math.round(Math.random() * 100)])
    }
  }

  heatmapChart.value.setOption({
    tooltip: { position: 'top', backgroundColor: 'rgba(13, 35, 57, 0.95)', borderColor: '#409EFF', textStyle: { color: '#fff' }, formatter: (params) => `${days[params.value[1]]} ${hours[params.value[0]]}:00<br/>活跃度: ${params.value[2]}` },
    grid: { left: '15%', right: '5%', top: '5%', bottom: '18%' },
    xAxis: { type: 'category', data: hours, splitArea: { show: true }, axisLine: { lineStyle: { color: '#409EFF' } }, axisLabel: { color: '#909399', fontSize: 9 } },
    yAxis: { type: 'category', data: days, splitArea: { show: true }, axisLine: { lineStyle: { color: '#409EFF' } }, axisLabel: { color: '#909399', fontSize: 9 } },
    visualMap: { min: 0, max: 100, calculable: true, orient: 'horizontal', left: 'center', bottom: '2%', itemWidth: 8, itemHeight: 60, inRange: { color: ['#0d1b2a', '#1a4a7a', '#2d7fcf', '#409EFF', '#67C23A'] }, textStyle: { color: '#909399', fontSize: 9 } },
    series: [{ name: '活跃度', type: 'heatmap', data: data, label: { show: false }, emphasis: { itemStyle: { shadowBlur: 10, shadowColor: 'rgba(0, 0, 0, 0.5)' } } }]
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

const traceTrendChart = ref(null)

const initTraceTrendChart = () => {
  if (!traceTrendChartRef.value) return
  if (traceTrendChart.value) {
    traceTrendChart.value.dispose()
  }
  traceTrendChart.value = echarts.init(traceTrendChartRef.value)

  const months = ['1月', '2月', '3月', '4月', '5月', '6月']

  traceTrendChart.value.setOption({
    tooltip: {
      trigger: 'axis',
      backgroundColor: 'rgba(0, 20, 40, 0.9)',
      borderColor: 'rgba(0, 150, 255, 0.3)',
      textStyle: { color: '#fff' }
    },
    legend: {
      data: ['溯源覆盖率', '区块链存证率', '扫码量'],
      textStyle: { color: 'rgba(160, 208, 255, 0.8)', fontSize: 10 },
      top: 0,
      right: 0
    },
    grid: {
      left: '3%',
      right: '4%',
      bottom: '3%',
      top: '30px',
      containLabel: true
    },
    xAxis: {
      type: 'category',
      data: months,
      axisLine: { lineStyle: { color: 'rgba(0, 150, 255, 0.3)' } },
      axisLabel: { color: 'rgba(160, 208, 255, 0.8)', fontSize: 10 }
    },
    yAxis: [
      {
        type: 'value',
        max: 100,
        axisLine: { lineStyle: { color: 'rgba(0, 150, 255, 0.3)' } },
        axisLabel: { color: 'rgba(160, 208, 255, 0.8)', fontSize: 10, formatter: '{value}%' },
        splitLine: { lineStyle: { color: 'rgba(0, 150, 255, 0.1)' } }
      },
      {
        type: 'value',
        axisLine: { lineStyle: { color: 'rgba(0, 150, 255, 0.3)' } },
        axisLabel: { color: 'rgba(160, 208, 255, 0.8)', fontSize: 10 },
        splitLine: { show: false }
      }
    ],
    series: [
      {
        name: '溯源覆盖率',
        type: 'line',
        smooth: true,
        data: [92.5, 93.8, 94.2, 95.1, 96.0, 96.8],
        itemStyle: { color: '#00ff88' },
        areaStyle: {
          color: {
            type: 'linear',
            x: 0, y: 0, x2: 0, y2: 1,
            colorStops: [
              { offset: 0, color: 'rgba(0, 255, 136, 0.3)' },
              { offset: 1, color: 'rgba(0, 255, 136, 0)' }
            ]
          }
        }
      },
      {
        name: '区块链存证率',
        type: 'line',
        smooth: true,
        data: [88.2, 89.5, 91.0, 92.5, 93.8, 94.5],
        itemStyle: { color: '#00ffff' },
        areaStyle: {
          color: {
            type: 'linear',
            x: 0, y: 0, x2: 0, y2: 1,
            colorStops: [
              { offset: 0, color: 'rgba(0, 255, 255, 0.3)' },
              { offset: 1, color: 'rgba(0, 255, 255, 0)' }
            ]
          }
        }
      },
      {
        name: '扫码量',
        type: 'bar',
        yAxisIndex: 1,
        data: [856, 923, 1056, 1120, 1189, 1256],
        itemStyle: {
          color: {
            type: 'linear',
            x: 0, y: 0, x2: 0, y2: 1,
            colorStops: [
              { offset: 0, color: 'rgba(64, 158, 255, 0.8)' },
              { offset: 1, color: 'rgba(64, 158, 255, 0.3)' }
            ]
          }
        },
        barWidth: 15
      }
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
  initHeatmapChart()
  initActivitySpaceChart()
  initTraceTrendChart()
}

let timeInterval = null

onMounted(() => {
  updateTime()
  timeInterval = setInterval(updateTime, 1000)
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
    traceTrendChart.value?.resize()
  })
})

onUnmounted(() => {
  if (timeInterval) clearInterval(timeInterval)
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
  traceTrendChart.value?.dispose()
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

watch([showAirLayer, showWaterLayer, showShoreLayer, showTrajectoryLayer], () => {
  initMapChart()
})

watch(deviceList, () => {
  nextTick(() => {
    initDeviceDistributionChart()
  })
}, { deep: true })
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
      padding: 10px; 
      gap: 10px;
      height: calc(100vh - 60px);
    }
    
    .sidebar-panel {
      height: 100%;
      display: flex;
      flex-direction: column;
      
      .panel-section {
        flex: 1;
        min-height: 0;
        display: flex;
        flex-direction: column;
        
        &:first-child { flex: 2; }
        &:last-child { flex: 1; }
        
        .section-header {
          flex-shrink: 0;
        }
        
        .warning-list-container,
        .device-status-grid {
          flex: 1;
          min-height: 0;
          height: 100%;
          overflow-y: auto;
        }
      }
    }
    
    .right-panel {
      height: 100%;
      display: flex;
      flex-direction: column;
      
      .panel-section {
        flex: 1;
        min-height: 0;
        display: flex;
        flex-direction: column;
        
        // 6个模块的比例分配
        &:nth-child(1) { flex: 2.2; }  // AI预警中心
        &:nth-child(2) { flex: 1; }     // 养殖品种结构
        &:nth-child(3) { flex: 1.2; }   // 今日农事活动轴
        &:nth-child(4) { flex: 1.3; }   // 感知设备状态
        &:nth-child(5) { flex: 1.8; }   // 区域生态环境评估
        &:nth-child(6) { flex: 1; }     // 区域分布热力图
        
        .section-header {
          flex-shrink: 0;
        }
        
        .warning-list-container,
        .species-chart-container,
        .activity-timeline,
        .device-status-grid,
        .eco-assessment-content,
        .heatmap-chart-container {
          flex: 1;
          min-height: 0;
          height: 100%;
          width: 100%;
        }
        
        .activity-timeline {
          display: flex;
          flex-direction: column;
          padding: 8px;
          
          .timeline-container {
            flex: 1;
            min-height: 0;
            
            .timeline-track {
              height: 24px;
              position: relative;
              background: rgba(64, 158, 255, 0.1);
              border-radius: 4px;
              overflow: hidden;
              
              .time-labels {
                display: flex;
                justify-content: space-between;
                padding: 0 2px;
                span { font-size: 8px; color: #909399; }
              }
              
              .activity-bars {
                position: absolute;
                top: 12px;
                left: 0;
                right: 0;
                height: 10px;
                
                .activity-bar {
                  position: absolute;
                  height: 100%;
                  border-radius: 2px;
                  opacity: 0.8;
                  cursor: pointer;
                  &:hover { opacity: 1; }
                }
              }
            }
          }
          
          .activity-legend {
            flex-shrink: 0;
            display: flex;
            flex-wrap: wrap;
            gap: 8px;
            margin-top: 8px;
            
            .legend-item {
              display: flex;
              align-items: center;
              gap: 4px;
              
              .legend-color {
                width: 10px;
                height: 10px;
                border-radius: 2px;
              }
              
              .legend-text {
                font-size: 10px;
                color: #909399;
              }
            }
          }
        }
        
        .device-status-grid {
          padding: 8px;
          gap: 8px;
          display: flex;
          flex-direction: column;
          
          .device-item {
            flex: 1;
            display: flex;
            align-items: center;
            gap: 10px;
            padding: 8px;
            background: rgba(64, 158, 255, 0.05);
            border-radius: 6px;
            cursor: pointer;
            min-height: 48px;
            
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
              
              .device-name { 
                font-size: 12px; 
                color: #fff; 
                display: block; 
                margin-bottom: 4px; 
              }
              
              .device-progress {
                display: flex;
                align-items: center;
                gap: 8px;
                
                .el-progress { 
                  flex: 1; 
                  
                  :deep(.el-progress-bar__outer) {
                    background-color: rgba(255, 255, 255, 0.1);
                  }
                }
                
                .device-count { 
                  font-size: 11px; 
                  color: #909399; 
                  white-space: nowrap; 
                }
              }
            }
            
            .device-status {
              font-size: 11px;
              padding: 2px 6px;
              border-radius: 4px;
              
              &.online { background: rgba(103, 194, 58, 0.2); color: #67C23A; }
              &.warning { background: rgba(230, 162, 60, 0.2); color: #E6A23C; }
            }
          }
        }
      }
    }
    
    .bottom-section {
      flex: 0 0 260px;
      min-height: 240px;
      
      .bottom-card {
        .card-header {
          padding: 6px 12px;
        }
      }
    }
    
    .operation-summary {
      padding: 4px 6px;
      gap: 1px;
      height: 100%;
      
      .summary-item {
        padding: 2px 0;
        
        &:hover {
          padding: 2px 4px;
          margin: 0 -4px;
        }
        
        .summary-name { font-size: 9px; }
        .summary-value { font-size: 9px; }
        .summary-trend { font-size: 8px; }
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
  height: 60px;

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
        &:hover { background: rgba(64, 158, 255, 0.2); }
      }
    }
  }
}

.dashboard-content {
  flex: 1;
  display: flex;
  padding: 25px;
  gap: 25px;
  overflow: hidden;
  min-height: 0;
  height: calc(100vh - 60px);
}

.sidebar-panel {
  width: 380px;
  display: flex;
  flex-direction: column;
  gap: 25px;
  flex-shrink: 0;
  min-height: 0;
  height: 100%;
  overflow: hidden;

  .panel-section {
    &:first-child { flex: 2; }
    &:last-child { flex: 1; }
  }
}

.main-content-area {
  flex: 1;
  display: flex;
  flex-direction: column;
  gap: 25px;
  min-width: 0;
  min-height: 0;
  height: 100%;
  overflow: hidden;
}

.right-panel {
  width: 380px;
  display: flex;
  flex-direction: column;
  gap: 25px;
  flex-shrink: 0;
  min-height: 0;
  height: 100%;
  overflow: hidden;

  .panel-section {
    &:nth-child(1) { flex: 2; }
    &:nth-child(2) { flex: 1; }
    &:nth-child(3) { flex: 1; }
    &:nth-child(4) { flex: 2; }
    &:nth-child(5) { flex: 1; }
  }
}

.panel-section {
  background: rgba(13, 35, 57, 0.6);
  border-radius: 12px;
  border: 1px solid rgba(64, 158, 255, 0.2);
  overflow: hidden;
  display: flex;
  flex-direction: column;
  min-height: 0;

  .section-header {
    display: flex;
    align-items: center;
    justify-content: space-between;
    padding: 15px 20px;
    background: rgba(64, 158, 255, 0.1);
    border-bottom: 1px solid rgba(64, 158, 255, 0.2);
    flex-shrink: 0;

    .section-title {
      display: flex;
      align-items: center;
      gap: 10px;
      font-size: 16px;
      font-weight: 600;
      color: #fff;

      .el-icon { color: #409EFF; font-size: 18px; }
    }
  }
}

// 图表容器通用样式
.chart-container,
.species-chart-container,
.heatmap-chart-container,
.water-quality-chart-container,
.tailwater-chart-container,
.activity-space-chart-container,
.point-history-chart,
.drilldown-chart,
.trace-trend .trend-chart-container {
  flex: 1;
  min-height: 0;
  width: 100%;
  height: 100%;
  
  :deep(.echarts) {
    width: 100%;
    height: 100%;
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
  padding: 10px;
  background: rgba(64, 158, 255, 0.05);
  border-top: 1px solid rgba(64, 158, 255, 0.1);
  flex-shrink: 0;

  .quick-stat-item {
    display: flex;
    align-items: center;
    gap: 8px;

    &.offline { .quick-stat-icon { animation: pulse 2s infinite; } }

    .quick-stat-icon {
      width: 28px; height: 28px;
      display: flex; align-items: center; justify-content: center;
      border-radius: 6px;
      font-size: 14px;

      &.air { background: rgba(64, 158, 255, 0.2); color: #409EFF; }
      &.water { background: rgba(103, 194, 58, 0.2); color: #67C23A; }
      &.shore { background: rgba(230, 162, 60, 0.2); color: #E6A23C; }
      &.sensor { background: rgba(155, 89, 182, 0.2); color: #9b59b6; }
    }

    .quick-stat-info {
      display: flex;
      flex-direction: column;

      .quick-stat-value { font-size: 14px; font-weight: 600; color: #fff; }
      .quick-stat-label { font-size: 9px; color: #909399; }
      .quick-stat-offline { font-size: 8px; color: #F56C6C; }
    }
  }
}

.operation-summary {
  padding: 8px 12px;
  overflow-y: auto;
  flex: 1;
  display: flex;
  flex-direction: column;
  gap: 4px;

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
  flex-shrink: 0;
  display: flex;
  flex-direction: column;
  height: 100%;

  .timeline-container {
    flex: 1;
    display: flex;
    flex-direction: column;
    min-height: 0;

    .timeline-track {
      position: relative;
      height: 24px;
      background: rgba(64, 158, 255, 0.1);
      border-radius: 4px;
      overflow: hidden;

      .time-labels {
        display: flex;
        justify-content: space-between;
        padding: 0 2px;
        span { font-size: 8px; color: #909399; }
      }

      .activity-bars {
        position: absolute;
        top: 12px;
        left: 0;
        right: 0;
        height: 10px;

        .activity-bar {
          position: absolute;
          height: 100%;
          border-radius: 2px;
          opacity: 0.8;
          cursor: pointer;
          &:hover { opacity: 1; }
        }
      }
    }
  }

  .activity-legend {
    display: flex;
    flex-wrap: wrap;
    gap: 8px;
    margin-top: 8px;

    .legend-item {
      display: flex;
      align-items: center;
      gap: 4px;

      .legend-color { width: 10px; height: 10px; border-radius: 2px; }
      .legend-text { font-size: 10px; color: #909399; }
    }
  }
}

.map-section {
  flex: 1;
  min-height: 0;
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
    flex-shrink: 0;

    .toolbar-right {
      display: flex;
      gap: 10px;

      :deep(.el-checkbox) {
        color: #909399;
        .el-checkbox__label { font-size: 11px; color: #909399; }
      }
    }
  }

  .map-wrapper {
    flex: 1;
    position: relative;
    min-height: 0;
  }

  .map-container { width: 100%; height: 100%; }

  .map-overlay-controls {
    position: absolute;
    left: 10px;
    top: 10px;

    .zoom-controls {
      display: flex;
      flex-direction: column;
      gap: 4px;

      .el-button {
        background: rgba(13, 35, 57, 0.9);
        border-color: rgba(64, 158, 255, 0.3);
        color: #409EFF;
        &:hover { background: rgba(64, 158, 255, 0.2); }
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

    .legend-title { font-size: 11px; color: #fff; margin-bottom: 8px; font-weight: 600; }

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

    .point-history-chart { 
      height: 150px; 
      width: 100%;
    }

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
    flex-shrink: 0;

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
}

.bottom-section {
  display: flex;
  gap: 25px;
  flex: 0 0 300px;
  min-height: 260px;

  .bottom-card {
    flex: 1;
    background: rgba(13, 35, 57, 0.6);
    border-radius: 8px;
    border: 1px solid rgba(64, 158, 255, 0.2);
    overflow: hidden;
    display: flex;
    flex-direction: column;
    min-height: 0;

    &.wide { 
      flex: 1.5; 
    }

    .card-header {
      display: flex;
      align-items: center;
      justify-content: space-between;
      padding: 8px 12px;
      background: rgba(64, 158, 255, 0.1);
      border-bottom: 1px solid rgba(64, 158, 255, 0.2);
      flex-shrink: 0;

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

    & > :not(.card-header) {
      flex: 1;
      min-height: 0;
    }
  }
}

.water-quality-content {
  flex: 1;
  min-height: 0;
  display: flex;
  padding: 8px;
  gap: 8px;
  overflow: hidden;

  .water-quality-chart-container { 
    flex: 1; 
    min-width: 200px;
    height: 100%;
  }

  .water-quality-indicators {
    flex: 1;
    display: grid;
    grid-template-columns: repeat(2, 1fr);
    gap: 6px;
    overflow-y: auto;
    min-height: 0;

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

.tailwater-stats {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 6px;
  padding: 8px;
  flex-shrink: 0;

  .tw-stat {
    background: rgba(64, 158, 255, 0.05);
    border-radius: 4px;
    padding: 6px 8px;
    display: flex;
    flex-direction: column;

    .tw-stat-name { font-size: 9px; color: #909399; }
    .tw-stat-value { font-size: 14px; font-weight: 600; color: #67C23A; &.warning { color: #E6A23C; } }
    .tw-stat-standard { font-size: 8px; color: #909399; }
  }
}

.warning-list-container {
  flex: 1;
  overflow-y: auto;
  min-height: 0;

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

.device-status-grid {
  flex: 1;
  overflow-y: auto;
  padding: 8px;
  display: flex;
  flex-direction: column;
  gap: 8px;
  min-height: 0;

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

      .device-name { 
        font-size: 11px; 
        color: #fff; 
        display: block; 
        margin-bottom: 4px; 
      }

      .device-progress {
        display: flex;
        align-items: center;
        gap: 8px;

        .el-progress { 
          flex: 1; 
          
          :deep(.el-progress-bar__outer) {
            background-color: rgba(255, 255, 255, 0.1);
          }
        }
        
        .device-count { 
          font-size: 10px; 
          color: #909399; 
          white-space: nowrap; 
        }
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

.eco-assessment-section {
  display: flex;
  flex-direction: column;
  min-height: 0;

  .eco-assessment-content {
    padding: 12px;
    flex: 1;
    overflow-y: auto;
  }

  .eco-score-display {
    display: flex;
    gap: 16px;
    margin-bottom: 16px;

    .score-ring {
      display: flex;
      flex-direction: column;
      align-items: center;
      justify-content: center;

      .score-value {
        font-size: 20px;
        font-weight: 700;
        color: #fff;
      }

      .score-label {
        font-size: 10px;
        color: #909399;
      }
    }

    .score-details {
      flex: 1;
      display: flex;
      flex-direction: column;
      gap: 8px;

      .detail-item {
        .detail-header {
          display: flex;
          justify-content: space-between;
          margin-bottom: 4px;

          .detail-name { font-size: 11px; color: #909399; }
          .detail-score {
            font-size: 11px;
            font-weight: 600;
            &.good { color: #67C23A; }
            &.warning { color: #E6A23C; }
            &.danger { color: #F56C6C; }
          }
        }
      }
    }
  }

  .eco-indicators {
    background: rgba(0, 0, 0, 0.2);
    border-radius: 6px;
    padding: 10px;
    margin-bottom: 12px;

    .indicator-row {
      display: flex;
      align-items: center;
      gap: 8px;
      margin-bottom: 8px;

      &:last-child { margin-bottom: 0; }

      .ind-name {
        font-size: 11px;
        color: #909399;
        width: 60px;
        flex-shrink: 0;
      }

      .ind-bar {
        flex: 1;
        height: 4px;
        background: rgba(255, 255, 255, 0.1);
        border-radius: 2px;
        overflow: hidden;

        .ind-fill {
          height: 100%;
          border-radius: 2px;
          transition: width 0.3s;

          &.good { background: #67C23A; }
          &.warning { background: #E6A23C; }
          &.danger { background: #F56C6C; }
        }
      }

      .ind-value {
        font-size: 11px;
        font-weight: 600;
        width: 60px;
        text-align: right;

        &.good { color: #67C23A; }
        &.warning { color: #E6A23C; }
        &.danger { color: #F56C6C; }
      }
    }
  }

  .eco-suggestions {
    background: rgba(245, 108, 108, 0.05);
    border: 1px solid rgba(245, 108, 108, 0.2);
    border-radius: 6px;
    padding: 10px;

    .suggestion-header {
      display: flex;
      align-items: center;
      gap: 6px;
      font-size: 12px;
      color: #F56C6C;
      margin-bottom: 8px;
    }

    .suggestion-list {
      .suggestion-item {
        display: flex;
        align-items: flex-start;
        gap: 8px;
        margin-bottom: 6px;

        &:last-child { margin-bottom: 0; }

        .sug-priority {
          font-size: 10px;
          padding: 1px 4px;
          border-radius: 2px;
          flex-shrink: 0;

          &.high { background: rgba(245, 108, 108, 0.2); color: #F56C6C; }
          &.medium { background: rgba(230, 162, 60, 0.2); color: #E6A23C; }
          &.low { background: rgba(64, 158, 255, 0.2); color: #409EFF; }
        }

        .sug-text {
          font-size: 11px;
          color: #909399;
          line-height: 1.4;
        }
      }
    }
  }
}

.trace-analysis-section {
  display: flex;
  flex-direction: column;
  min-height: 0;

  .trace-analysis-content {
    padding: 12px;
    flex: 1;
    overflow-y: auto;
  }

  .trace-overview {
    display: flex;
    justify-content: space-around;
    margin-bottom: 12px;

    .trace-stat {
      text-align: center;

      .stat-value {
        font-size: 22px;
        font-weight: 700;
        color: #00ff88;
        display: block;
      }

      .stat-label {
        font-size: 11px;
        color: rgba(160, 208, 255, 0.7);
      }
    }
  }

  .trace-chain-stats {
    display: flex;
    flex-direction: column;
    gap: 8px;
    margin-bottom: 12px;

    .chain-item {
      display: flex;
      align-items: center;
      gap: 8px;
      padding: 8px 10px;
      background: rgba(0, 150, 255, 0.05);
      border-radius: 6px;
      border: 1px solid rgba(0, 150, 255, 0.1);

      .chain-icon { font-size: 16px; }
      .chain-name { flex: 1; font-size: 12px; color: rgba(160, 208, 255, 0.9); }
      .chain-value { font-size: 11px; color: rgba(160, 208, 255, 0.7); }

      .chain-rate {
        font-size: 12px;
        font-weight: 600;
        padding: 2px 8px;
        border-radius: 4px;

        &.good { background: rgba(0, 255, 136, 0.15); color: #00ff88; }
        &.warning { background: rgba(230, 162, 60, 0.15); color: #e6a23c; }
      }
    }
  }

  .trace-trend {
    margin-bottom: 12px;

    .trend-title {
      font-size: 12px;
      color: rgba(160, 208, 255, 0.8);
      margin-bottom: 8px;
    }

    .trend-chart-container { 
      height: 150px; 
      width: 100%;
    }
  }

  .trace-alerts {
    background: rgba(245, 108, 108, 0.05);
    border: 1px solid rgba(245, 108, 108, 0.2);
    border-radius: 6px;
    padding: 10px;

    .alert-header {
      display: flex;
      align-items: center;
      gap: 6px;
      font-size: 12px;
      color: #F56C6C;
      margin-bottom: 8px;
    }

    .alert-list {
      .alert-item {
        display: flex;
        align-items: center;
        gap: 8px;
        margin-bottom: 6px;

        &:last-child { margin-bottom: 0; }

        .alert-type {
          font-size: 10px;
          padding: 1px 4px;
          border-radius: 2px;
          flex-shrink: 0;

          &.error { background: rgba(245, 108, 108, 0.2); color: #F56C6C; }
          &.warning { background: rgba(230, 162, 60, 0.2); color: #E6A23C; }
          &.info { background: rgba(64, 158, 255, 0.2); color: #409EFF; }
        }

        .alert-msg {
          flex: 1;
          font-size: 11px;
          color: #909399;
        }

        .alert-time {
          font-size: 10px;
          color: #909399;
        }
      }
    }
  }
}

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