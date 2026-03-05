<template>
  <div class="dashboard-container">
    <!-- 顶部导航区 -->
    <div class="top-header">
      <div class="header-left">
        <div class="system-title">基于空-水-岸协同感知的水产养殖质量安全提升管理系统</div>
        <div class="system-subtitle">全域态势一张图 · 空水岸协同监测</div>
      </div>
      <div class="header-center">
        <div class="time-info">{{ currentTime }}</div>
      </div>
      <div class="header-right">
        <!-- 多视角切换 -->
        <div class="view-switch">
          <el-radio-group v-model="currentView" size="small" @change="handleViewSwitch">
            <el-radio-button label="supervision">
              <span class="view-icon">👮</span>
              <span class="view-text">监管视角</span>
            </el-radio-button>
            <el-radio-button label="farmer">
              <span class="view-icon">👨‍🌾</span>
              <span class="view-text">养殖户视角</span>
            </el-radio-button>
            <el-radio-button label="public">
              <span class="view-icon">👥</span>
              <span class="view-text">公众视角</span>
            </el-radio-button>
          </el-radio-group>
        </div>
      </div>
    </div>

    <!-- 核心指标概览 -->
    <div class="stats-grid">
      <div 
        v-for="stat in currentStats" 
        :key="stat.id" 
        class="stat-card" 
        :class="{ 'stat-warning': stat.isWarning, 'stat-danger': stat.isDanger }"
        @click="handleStatClick(stat)">
        <div class="stat-icon">{{ stat.icon }}</div>
        <div class="stat-content">
          <div class="stat-value">
            {{ stat.value }}
            <span class="stat-unit">{{ stat.unit }}</span>
          </div>
          <div class="stat-label">{{ stat.label }}</div>
          <div class="stat-trend" :class="stat.trendClass">
            {{ stat.trend }}
            <span class="stat-change">{{ stat.change }}</span>
          </div>
        </div>
        <div class="stat-indicator" v-if="stat.isWarning || stat.isDanger">
          <span class="warning-dot" :class="{ 'blink': stat.isDanger }"></span>
        </div>
      </div>
    </div>

    <!-- 主视觉展示区：GIS地图 + 多模块联动 -->
    <div class="main-content">
      <!-- 左侧：地图和预警 -->
      <div class="left-column">
        <!-- GIS地图区域 - 核心区域 -->
        <div class="tech-card map-card">
          <div class="card-header">
            <h3>空-水-岸协同监测地图</h3>
            <div class="card-actions">
              <el-select v-model="mapLayer" size="small" style="width: 130px;" @change="handleLayerChange">
                <el-option label="全部图层" value="all" />
                <el-option label="空域监测" value="air" />
                <el-option label="水域监测" value="water" />
                <el-option label="岸线监测" value="shore" />
                <el-option label="碳足迹" value="carbon" />
                <el-option label="预警热点" value="alerts" />
              </el-select>
              <el-select v-model="currentRegion" size="small" style="width: 120px;" @change="handleRegionChange">
                <el-option label="全省" value="province" />
                <el-option label="广州市" value="guangzhou" />
                <el-option label="肇庆市" value="zhaoqing" />
                <el-option label="东莞市" value="dongguan" />
                <el-option label="惠州市" value="huizhou" />
              </el-select>
            </div>
          </div>
          <div class="card-body">
            <div class="map-container" ref="mapContainer">
              <!-- 天地图容器 -->
              <div class="tianditu-map-container">
                <div id="dashboard-tianditu-map" class="dashboard-tianditu-map"></div>
                <div class="map-overlay">
                  <div class="overlay-title">空-水-岸协同监测</div>
                  <div class="overlay-legend">
                    <div class="legend-item">
                      <span class="legend-color air-color"></span>
                      <span class="legend-text">空域监测</span>
                    </div>
                    <div class="legend-item">
                      <span class="legend-color water-color"></span>
                      <span class="legend-text">水域监测</span>
                    </div>
                    <div class="legend-item">
                      <span class="legend-color shore-color"></span>
                      <span class="legend-text">岸线监测</span>
                    </div>
                  </div>
                </div>
              </div>
              
              <!-- 地图工具栏 - 胶囊式 -->
              <div class="map-toolbar">
                <div class="toolbar-left">
                  <div class="zoom-controls">
                    <button class="zoom-btn" @click="zoomIn">+</button>
                    <div class="zoom-level">{{ dashboardMapInstance && dashboardMapInstance.map ? dashboardMapInstance.map.getZoom() : 10 }}0</div>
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
                  <button class="fullscreen-btn" @click="toggleFullScreen">
                    <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                      <path d="M8 3H5a2 2 0 0 0-2 2v3m18 0V5a2 2 0 0 0-2-2h-3m0 18h3a2 2 0 0 0 2-2v-3M3 16v3a2 2 0 0 0 2 2h3"/>
                    </svg>
                  </button>
                </div>
              </div>
              
              <!-- 地图图例 -->
              <div class="map-legend">
                <div class="legend-title">图例说明</div>
                <div class="legend-section">
                  <div class="legend-subtitle">监测维度</div>
                  <div class="legend-items">
                    <div class="legend-item">
                      <span class="legend-icon drone">🚁</span>
                      <span class="legend-text">空域监测</span>
                      <span class="legend-count">{{ deviceCounts.drones.online }}/{{ deviceCounts.drones.total }}</span>
                    </div>
                    <div class="legend-item">
                      <span class="legend-icon ship">🚤</span>
                      <span class="legend-text">水域监测</span>
                      <span class="legend-count">{{ deviceCounts.ships.online }}/{{ deviceCounts.ships.total }}</span>
                    </div>
                    <div class="legend-item">
                      <span class="legend-icon sensor">📡</span>
                      <span class="legend-text">岸线监测</span>
                      <span class="legend-count">{{ deviceCounts.sensors.online }}/{{ deviceCounts.sensors.total }}</span>
                    </div>
                  </div>
                </div>
                <div class="legend-section">
                  <div class="legend-subtitle">预警等级</div>
                  <div class="legend-items">
                    <div class="legend-item">
                      <span class="legend-icon danger"></span>
                      <span class="legend-text">高风险</span>
                      <span class="legend-count">{{ alertStats.danger }}</span>
                    </div>
                    <div class="legend-item">
                      <span class="legend-icon warning"></span>
                      <span class="legend-text">中风险</span>
                      <span class="legend-count">{{ alertStats.warning }}</span>
                    </div>
                    <div class="legend-item">
                      <span class="legend-icon safe"></span>
                      <span class="legend-text">低风险</span>
                      <span class="legend-count">{{ alertStats.safe }}</span>
                    </div>
                  </div>
                </div>
              </div>
              
              <!-- 区域钻取面包屑 -->
              <div class="map-breadcrumb">
                <el-breadcrumb separator="/">
                  <el-breadcrumb-item v-for="(item, index) in breadcrumb" :key="index">
                    <a @click="navigateToRegion(index)">{{ item.name }}</a>
                  </el-breadcrumb-item>
                </el-breadcrumb>
              </div>
              
              <!-- 示范点信息浮窗 -->
              <div class="demo-site-info" v-if="selectedDemoSite">
                <div class="site-info-header">
                  <span class="site-info-title">{{ selectedDemoSite.name }}</span>
                  <el-tag size="small" :type="selectedDemoSite.isKey ? 'danger' : 'info'">
                    {{ selectedDemoSite.isKey ? '重点示范点' : '示范点' }}
                  </el-tag>
                </div>
                <div class="site-info-body">
                  <div class="info-row">
                    <span class="info-label">所在地区：</span>
                    <span class="info-value">{{ selectedDemoSite.location }}</span>
                  </div>
                  <div class="info-row">
                    <span class="info-label">养殖面积：</span>
                    <span class="info-value">{{ selectedDemoSite.area }}</span>
                  </div>
                  <div class="info-row" v-if="selectedDemoSite.subAreas">
                    <span class="info-label">分区情况：</span>
                    <div class="sub-areas">
                      <div class="sub-area-tag" v-for="sub in selectedDemoSite.subAreas" :key="sub.name">
                        {{ sub.name }}: {{ sub.area }}
                      </div>
                    </div>
                  </div>
                </div>
                <div class="site-info-footer">
                  <el-button size="small" type="primary" @click="viewDemoSiteDetail">查看详情</el-button>
                  <el-button size="small" @click="selectedDemoSite = null">关闭</el-button>
                </div>
              </div>
            </div>
          </div>
        </div>

        <!-- 实时预警列表 -->
        <div class="tech-card alert-card">
          <div class="card-header">
            <h3>
              实时预警事件
              <el-badge :value="alertList.length" class="alert-badge" type="danger"/>
            </h3>
            <div class="card-actions">
              <el-select v-model="alertFilter" size="small" style="width: 100px;">
                <el-option label="全部" value="all" />
                <el-option label="水质预警" value="water" />
                <el-option label="鱼群异常" value="fish" />
                <el-option label="违规行为" value="violation" />
                <el-option label="设备预警" value="device" />
              </el-select>
            </div>
          </div>
          <div class="card-body">
            <div class="alert-list-container">
              <div 
                v-for="alert in filteredAlerts" 
                :key="alert.id" 
                class="alert-item"
                :class="'alert-' + alert.level"
                @click="handleAlertClick(alert)">
                <el-checkbox 
                  v-model="alert.selected" 
                  @click.stop
                  @change="updateAlertSelection(alert)"
                  class="alert-checkbox"
                />
                <div class="alert-icon">
                  <span class="icon-text" :class="alert.level">{{ getAlertIcon(alert.level) }}</span>
                </div>
                <div class="alert-content">
                  <div class="alert-title">{{ alert.title }}</div>
                  <div class="alert-meta">
                    <span class="alert-time">{{ alert.time }}</span>
                    <span class="alert-location">{{ alert.location }}</span>
                  </div>
                  <div class="alert-type-tag">
                    <el-tag size="small" :type="getAlertTagType(alert.type)">{{ alert.typeText }}</el-tag>
                  </div>
                </div>
                <div class="alert-actions">
                  <el-dropdown trigger="click" @command="(cmd) => handleAlertAction(cmd, alert)">
                    <el-button size="small" type="primary">
                      处置 <el-icon class="el-icon--right"><ArrowDown /></el-icon>
                    </el-button>
                    <template #dropdown>
                      <el-dropdown-menu>
                        <el-dropdown-item command="process">处置</el-dropdown-item>
                        <el-dropdown-item command="view">详情</el-dropdown-item>
                        <el-dropdown-item command="dispatch">派单</el-dropdown-item>
                        <el-dropdown-item command="upgrade">升级</el-dropdown-item>
                      </el-dropdown-menu>
                    </template>
                  </el-dropdown>
                </div>
              </div>
            </div>

            <!-- 预警统计 - 支持点击下钻 -->
            <div class="alert-summary">
              <div class="summary-item" @click="filterAlertsByStatus('today')" style="cursor: pointer;">
                <span class="summary-label">今日预警</span>
                <span class="summary-value danger">{{ alertStats.today }}</span>
              </div>
              <div class="summary-item" @click="filterAlertsByStatus('processing')" style="cursor: pointer;">
                <span class="summary-label">处理中</span>
                <span class="summary-value warning">{{ alertStats.processing }}</span>
              </div>
              <div class="summary-item" @click="filterAlertsByStatus('resolved')" style="cursor: pointer;">
                <span class="summary-label">已处理</span>
                <span class="summary-value success">{{ alertStats.resolved }}</span>
              </div>
              <div class="summary-item" @click="filterAlertsByStatus('all')" style="cursor: pointer;">
                <span class="summary-label">响应率</span>
                <span class="summary-value">{{ alertStats.responseRate }}%</span>
              </div>
            </div>
            
            <!-- 批量操作 -->
            <div class="alert-batch-actions" v-if="selectedAlerts.length > 0">
              <el-button size="small" type="primary" @click="batchProcessAlerts">
                批量处置 ({{ selectedAlerts.length }})
              </el-button>
              <el-button size="small" @click="batchMarkRead">
                批量标记已读
              </el-button>
              <el-button size="small" @click="clearSelection">
                取消选择
              </el-button>
            </div>
          </div>
        </div>
      </div>

      <!-- 右侧：数据统计 -->
      <div class="right-column">
        <!-- 碳足迹统计 -->
        <div class="tech-card carbon-stats-card">
          <div class="card-header">
            <h3>🌱 养殖碳足迹统计</h3>
            <el-tag type="success" size="small">实时监测</el-tag>
          </div>
          <div class="card-body">
            <div class="carbon-stats-overview">
              <div class="stats-main">
                <div class="total-emission">
                  <span class="emission-value">{{ carbonStats.totalEmission }}</span>
                  <span class="emission-unit">tCO₂/月</span>
                </div>
                <div class="emission-label">区域总排放量</div>
              </div>
              <div class="stats-grid">
                <div class="stat-box">
                  <span class="stat-value">{{ carbonStats.avgEmission }}</span>
                  <span class="stat-label">平均排放(t)</span>
                </div>
                <div class="stat-box highlight">
                  <span class="stat-value positive">{{ carbonStats.reductionRate }}%</span>
                  <span class="stat-label">减排率</span>
                </div>
              </div>
            </div>
            <div class="carbon-level-distribution">
              <div class="distribution-title">排放等级分布</div>
              <div class="distribution-bars">
                <div class="dist-item">
                  <span class="dist-label low">低排放</span>
                  <div class="dist-bar">
                    <div class="bar-fill low" :style="{ width: (carbonStats.lowCount / 5 * 100) + '%' }"></div>
                  </div>
                  <span class="dist-count">{{ carbonStats.lowCount }}个</span>
                </div>
                <div class="dist-item">
                  <span class="dist-label medium">中排放</span>
                  <div class="dist-bar">
                    <div class="bar-fill medium" :style="{ width: (carbonStats.mediumCount / 5 * 100) + '%' }"></div>
                  </div>
                  <span class="dist-count">{{ carbonStats.mediumCount }}个</span>
                </div>
                <div class="dist-item">
                  <span class="dist-label high">高排放</span>
                  <div class="dist-bar">
                    <div class="bar-fill high" :style="{ width: (carbonStats.highCount / 5 * 100) + '%' }"></div>
                  </div>
                  <span class="dist-count">{{ carbonStats.highCount }}个</span>
                </div>
              </div>
            </div>
            
            <!-- 基地对比分析 -->
            <div class="carbon-comparison">
              <div class="comparison-title">基地排放对比</div>
              <div class="comparison-chart">
                <div class="comparison-bar" v-for="item in carbonComparisonData" :key="item.name">
                  <div class="bar-label">{{ item.name }}</div>
                  <div class="bar-track">
                    <div class="bar-fill" :style="{ width: item.percentage + '%' }" :class="item.level"></div>
                  </div>
                  <div class="bar-value">{{ item.emission }}t</div>
                </div>
              </div>
            </div>
            
            <div class="carbon-tips">
              <div class="tip-icon">💡</div>
              <div class="tip-content">
                <div class="tip-title">减排建议</div>
                <div class="tip-text">推广光伏发电与生态养殖，可实现碳排放降低20%以上</div>
              </div>
            </div>
          </div>
        </div>
        
        <!-- 水质趋势 -->
        <div class="tech-card">
          <div class="card-header">
            <h3>水质变化趋势</h3>
            <div class="card-actions">
              <el-select v-model="trendPeriod" size="small" style="width: 100px;">
                <el-option label="24小时" value="24h" />
                <el-option label="7天" value="7d" />
                <el-option label="30天" value="30d" />
              </el-select>
            </div>
          </div>
          <div class="card-body">
            <div class="water-quality-metrics">
              <div class="metric-item" v-for="metric in waterQualityMetrics" :key="metric.name">
                <div class="metric-header">
                  <span class="metric-name">{{ metric.name }}</span>
                  <span class="metric-value" :class="metric.status">{{ metric.value }} {{ metric.unit }}</span>
                </div>
                <div class="metric-bar">
                  <div class="bar-bg"></div>
                  <div class="bar-fill" :style="{ width: metric.percentage + '%' }" :class="metric.status"></div>
                </div>
                <div class="metric-threshold">
                  <span class="threshold-label">正常范围: {{ metric.min }} - {{ metric.max }}</span>
                </div>
              </div>
            </div>
          </div>
        </div>

        <!-- AI智能分析 -->
        <div class="tech-card">
          <div class="card-header">
            <h3>AI智能分析</h3>
            <el-tag type="success" size="small">模型运行中</el-tag>
          </div>
          <div class="card-body">
            <div class="ai-analysis-list">
              <div 
                class="analysis-item" 
                v-for="item in aiAnalysisResults" 
                :key="item.id"
                @click="showAiAnalysisDetail(item)"
                style="cursor: pointer;">
                <div class="analysis-icon">{{ item.icon }}</div>
                <div class="analysis-content">
                  <div class="analysis-title">{{ item.title }}</div>
                  <div class="analysis-result" :class="item.resultClass">{{ item.result }}</div>
                </div>
                <div class="analysis-confidence">
                  <span class="confidence-label">置信度</span>
                  <span class="confidence-value">{{ item.confidence }}%</span>
                </div>
              </div>
            </div>
          </div>
        </div>

        <!-- 效能指标 -->
        <div class="tech-card">
          <div class="card-header">
            <h3>效能指标</h3>
          </div>
          <div class="card-body">
            <div class="efficiency-grid">
              <div class="efficiency-item" v-for="item in efficiencyMetrics" :key="item.label">
                <div class="efficiency-icon">{{ item.icon }}</div>
                <div class="efficiency-content">
                  <div class="efficiency-label">{{ item.label }}</div>
                  <div class="efficiency-value" :class="item.valueClass">{{ item.value }}</div>
                </div>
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
                <div class="detail-item">
                  <span class="detail-label">监测类型:</span>
                  <span class="detail-value">{{ currentDetail.typeText }}</span>
                </div>
                <div class="detail-item" v-if="currentDetail.area !== '-'">
                  <span class="detail-label">养殖面积:</span>
                  <span class="detail-value">{{ currentDetail.area }} km²</span>
                </div>
                <div class="detail-item" v-if="currentDetail.density !== '-'">
                  <span class="detail-label">养殖密度:</span>
                  <span class="detail-value">{{ currentDetail.density }}%</span>
                </div>
                <div class="detail-item" v-if="currentDetail.lastUpdate">
                  <span class="detail-label">最后更新:</span>
                  <span class="detail-value">{{ currentDetail.lastUpdate }}</span>
                </div>
              </div>
              
              <!-- 预警信息 -->
              <div class="alert-info-section" v-if="currentDetail.alertInfo">
                <div class="section-title">
                  <span class="title-icon">⚠️</span>
                  <span class="title-text">预警详情</span>
                </div>
                <div class="alert-info-grid">
                  <div class="alert-info-item">
                    <span class="alert-info-label">风险等级:</span>
                    <span class="alert-info-value" :class="currentDetail.status">{{ currentDetail.alertInfo.severity }}</span>
                  </div>
                  <div class="alert-info-item">
                    <span class="alert-info-label">触发时间:</span>
                    <span class="alert-info-value">{{ currentDetail.alertInfo.triggerTime }}</span>
                  </div>
                  <div class="alert-info-item">
                    <span class="alert-info-label">处理状态:</span>
                    <span class="alert-info-value">{{ currentDetail.alertInfo.status }}</span>
                  </div>
                  <div class="alert-info-item">
                    <span class="alert-info-label">处理人:</span>
                    <span class="alert-info-value">{{ currentDetail.alertInfo.handler }}</span>
                  </div>
                  <div class="alert-info-item full-width">
                    <span class="alert-info-label">问题描述:</span>
                    <span class="alert-info-value">{{ currentDetail.alertInfo.description }}</span>
                  </div>
                  <div class="alert-info-item full-width">
                    <span class="alert-info-label">可能影响:</span>
                    <span class="alert-info-value">{{ currentDetail.alertInfo.impact }}</span>
                  </div>
                  <div class="alert-info-item full-width" v-if="currentDetail.alertInfo.measures && currentDetail.alertInfo.measures.length > 0">
                    <span class="alert-info-label">处理措施:</span>
                    <div class="measures-list">
                      <el-tag 
                        v-for="(measure, index) in currentDetail.alertInfo.measures" 
                        :key="index"
                        size="small"
                        type="info"
                        class="measure-tag">
                        {{ measure }}
                      </el-tag>
                    </div>
                  </div>
                </div>
              </div>
              <!-- 设备状态信息 -->
              <div class="device-status-grid" v-if="currentDetail.deviceStatus && currentDetail.deviceStatus.length > 0">
                <div class="status-item" v-for="(item, index) in currentDetail.deviceStatus" :key="index">
                  <span class="status-label">{{ item.name }}:</span>
                  <span class="status-value">{{ item.value }} {{ item.unit }}</span>
                </div>
              </div>
            </div>
          </el-tab-pane>
          <el-tab-pane label="监测数据" name="monitor">
            <div class="detail-section">
              <div class="monitor-data-grid" v-if="currentDetail.monitorData && currentDetail.monitorData.length > 0">
                <div class="monitor-data-item" v-for="data in currentDetail.monitorData" :key="data.name">
                  <div class="data-header">
                    <span class="data-name">{{ data.name }}</span>
                    <span class="data-trend" :class="data.trendClass">{{ data.trend }}</span>
                  </div>
                  <div class="data-value" :class="data.status">{{ data.value }}</div>
                  <div class="data-unit">{{ data.unit }}</div>
                  <div class="data-bar">
                    <div class="bar-bg"></div>
                    <div class="bar-fill" :class="data.status" :style="{ width: getDataPercentage(data) + '%' }"></div>
                  </div>
                </div>
              </div>
              <div class="carbon-data-section" v-else-if="currentDetail.carbonData">
                <div class="carbon-overview">
                  <div class="carbon-main">
                    <div class="carbon-value-row">
                      <span class="carbon-value">{{ currentDetail.carbonData.emission }}</span>
                      <span class="carbon-unit">tCO₂/月</span>
                    </div>
                    <div class="carbon-level" :class="currentDetail.carbonData.level">
                      {{ currentDetail.carbonData.levelText }}
                    </div>
                  </div>
                  <div class="carbon-stats-row" v-if="currentDetail.carbonData.reduction !== undefined">
                    <div class="stat-item">
                      <span class="stat-label">减排率</span>
                      <span class="stat-value positive">{{ currentDetail.carbonData.reduction }}%</span>
                    </div>
                    <div class="stat-item" v-if="currentDetail.carbonData.target">
                      <span class="stat-label">目标值</span>
                      <span class="stat-value">{{ currentDetail.carbonData.target }}t</span>
                    </div>
                  </div>
                </div>
                <div class="carbon-measures" v-if="currentDetail.carbonData.measures">
                  <div class="measures-title">减排措施</div>
                  <div class="measures-list">
                    <div class="measure-item" v-for="(measure, index) in currentDetail.carbonData.measures" :key="index">
                      <span class="measure-icon">✓</span>
                      <span class="measure-text">{{ measure }}</span>
                    </div>
                  </div>
                </div>
                <div class="carbon-sites" v-if="currentDetail.carbonData.sites">
                  <div class="sites-title">区域内养殖场</div>
                  <div class="sites-list">
                    <div class="site-item" v-for="site in currentDetail.carbonData.sites" :key="site.name">
                      <span class="site-name">{{ site.name }}</span>
                      <span class="site-emission" :class="site.emission > 100 ? 'high' : site.emission > 50 ? 'medium' : 'low'">
                        {{ site.emission }}t
                      </span>
                    </div>
                  </div>
                </div>
              </div>
              <div class="water-data-grid" v-else-if="currentDetail.waterData && currentDetail.waterData.length > 0">
                <div class="water-data-item" v-for="data in currentDetail.waterData" :key="data.name">
                  <div class="data-name">{{ data.name }}</div>
                  <div class="data-value" :class="data.status">{{ data.value }}</div>
                  <div class="data-unit">{{ data.unit }}</div>
                  <div class="data-trend" :class="data.trendClass">{{ data.trend }}</div>
                </div>
              </div>
              <div class="no-data" v-else>
                <span>暂无监测数据</span>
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
      width="60%"
      class="alert-dialog">
      <div class="alert-process-content" v-if="currentAlert">
        <div class="alert-info">
          <div class="alert-level" :class="currentAlert.level">
            {{ getAlertLevelText(currentAlert.level) }}
          </div>
          <div class="alert-title">{{ currentAlert.title }}</div>
          <div class="alert-desc">{{ currentAlert.description }}</div>
        </div>
        
        <!-- 处置进度条 -->
        <div class="process-progress-section" v-if="currentAlert.processProgress">
          <div class="progress-title">处置进度</div>
          <div class="progress-steps">
            <div 
              v-for="(step, index) in currentAlert.processProgress.steps" 
              :key="index"
              class="progress-step"
              :class="{
                'completed': step.status === 'completed',
                'processing': step.status === 'processing',
                'pending': step.status === 'pending'
              }">
              <div class="step-marker">
                <span class="step-number">{{ index + 1 }}</span>
                <span class="step-icon" v-if="step.status === 'completed'">✓</span>
                <span class="step-icon processing" v-else-if="step.status === 'processing'">●</span>
              </div>
              <div class="step-content">
                <div class="step-name">{{ step.name }}</div>
                <div class="step-time" v-if="step.time">{{ step.time }}</div>
              </div>
            </div>
          </div>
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
    
    <!-- AI分析详情弹窗 -->
    <el-dialog 
      v-model="showAiDetailDialog" 
      title="AI智能分析详情" 
      width="60%"
      class="ai-detail-dialog">
      <div class="ai-detail-content" v-if="currentAiAnalysis">
        <div class="ai-overview">
          <div class="ai-icon">{{ currentAiAnalysis.icon }}</div>
          <div class="ai-title">{{ currentAiAnalysis.title }}</div>
          <div class="ai-result" :class="currentAiAnalysis.resultClass">
            {{ currentAiAnalysis.result }}
          </div>
          <div class="ai-confidence">
            <span class="confidence-label">置信度</span>
            <span class="confidence-value">{{ currentAiAnalysis.confidence }}%</span>
          </div>
        </div>
        
        <div class="ai-detail-section">
          <div class="detail-section-title">
            <span class="title-icon">📊</span>
            <span>分析依据</span>
          </div>
          <div class="detail-content">{{ currentAiAnalysis.basis }}</div>
        </div>
        
        <div class="ai-detail-section">
          <div class="detail-section-title">
            <span class="title-icon">🔗</span>
            <span>数据来源</span>
          </div>
          <div class="detail-content">{{ currentAiAnalysis.dataSource }}</div>
        </div>
        
        <div class="ai-detail-section">
          <div class="detail-section-title">
            <span class="title-icon">🤖</span>
            <span>AI模型</span>
          </div>
          <div class="detail-content">{{ currentAiAnalysis.model }}</div>
        </div>
        
        <div class="ai-detail-section">
          <div class="detail-section-title">
            <span class="title-icon">💡</span>
            <span>养殖建议</span>
          </div>
          <div class="detail-content suggestion">{{ currentAiAnalysis.suggestion }}</div>
        </div>
      </div>
      <template #footer>
        <el-button @click="showAiDetailDialog = false">关闭</el-button>
        <el-button type="primary" @click="applyAiSuggestion">应用建议</el-button>
      </template>
    </el-dialog>
    
    <!-- KPI指标详情弹窗 -->
    <el-dialog 
      v-model="showKpiDetailDialog" 
      :title="`${currentKpiStat?.label} - 深度分析`" 
      width="70%"
      class="kpi-detail-dialog">
      <div class="kpi-detail-content" v-if="currentKpiStat">
        <el-tabs v-model="kpiDetailTab">
          <el-tab-pane label="概览" name="overview">
            <div class="kpi-overview-section">
              <div class="kpi-main-value">
                <span class="value-number">{{ currentKpiStat.value }}</span>
                <span class="value-unit">{{ currentKpiStat.unit }}</span>
              </div>
              <div class="kpi-trend-info">
                <span class="trend-icon" :class="currentKpiStat.trendClass">
                  {{ currentKpiStat.trend === '↑' ? '↑' : currentKpiStat.trend === '↓' ? '↓' : '→' }}
                </span>
                <span class="trend-change">{{ currentKpiStat.change }}</span>
                <span class="trend-label">环比</span>
              </div>
            </div>
            
            <div class="kpi-comparison-grid">
              <div class="comparison-item">
                <span class="comparison-label">同比</span>
                <span class="comparison-value positive">+8.5%</span>
              </div>
              <div class="comparison-item">
                <span class="comparison-label">区域排名</span>
                <span class="comparison-value">第3名</span>
              </div>
              <div class="comparison-item">
                <span class="comparison-label">历史最高</span>
                <span class="comparison-value">1,280 km²</span>
              </div>
              <div class="comparison-item">
                <span class="comparison-label">历史最低</span>
                <span class="comparison-value">980 km²</span>
              </div>
            </div>
          </el-tab-pane>
          
          <el-tab-pane label="趋势" name="trend">
            <div class="trend-chart-section">
              <div class="chart-placeholder">
                <div class="placeholder-icon">📈</div>
                <div class="placeholder-text">趋势图表</div>
                <div class="placeholder-desc">展示近30天数据变化趋势</div>
              </div>
            </div>
          </el-tab-pane>
          
          <el-tab-pane label="对比" name="comparison">
            <div class="comparison-chart-section">
              <div class="region-comparison">
                <div class="comparison-title">区域对比</div>
                <div class="comparison-bars">
                  <div class="comp-bar-item">
                    <span class="bar-label">广州市</span>
                    <div class="bar-track">
                      <div class="bar-fill" style="width: 85%;"></div>
                    </div>
                    <span class="bar-value">420 km²</span>
                  </div>
                  <div class="comp-bar-item">
                    <span class="bar-label">佛山市</span>
                    <div class="bar-track">
                      <div class="bar-fill" style="width: 78%;"></div>
                    </div>
                    <span class="bar-value">380 km²</span>
                  </div>
                  <div class="comp-bar-item">
                    <span class="bar-label">肇庆市</span>
                    <div class="bar-track">
                      <div class="bar-fill" style="width: 65%;"></div>
                    </div>
                    <span class="bar-value">320 km²</span>
                  </div>
                  <div class="comp-bar-item">
                    <span class="bar-label">东莞市</span>
                    <div class="bar-track">
                      <div class="bar-fill" style="width: 55%;"></div>
                    </div>
                    <span class="bar-value">280 km²</span>
                  </div>
                </div>
              </div>
            </div>
          </el-tab-pane>
          
          <el-tab-pane label="明细" name="detail">
            <div class="detail-list-section">
              <div class="detail-table">
                <div class="table-header">
                  <span>区域</span>
                  <span>数值</span>
                  <span>环比</span>
                  <span>状态</span>
                </div>
                <div class="table-body">
                  <div class="table-row" v-for="i in 8" :key="i">
                    <span>区域{{ i }}</span>
                    <span>{{ (100 + i * 20) }} km²</span>
                    <span :class="i % 3 === 0 ? 'negative' : 'positive'">{{ i % 3 === 0 ? '-' : '+' }}{{ (Math.random() * 10).toFixed(1) }}%</span>
                    <span :class="i % 4 === 0 ? 'warning' : 'normal'">{{ i % 4 === 0 ? '需关注' : '正常' }}</span>
                  </div>
                </div>
              </div>
            </div>
          </el-tab-pane>
        </el-tabs>
      </div>
      <template #footer>
        <el-button @click="showKpiDetailDialog = false">关闭</el-button>
        <el-button type="primary" @click="exportKpiReport">导出报告</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted, onUnmounted, watch, nextTick } from 'vue'
import { FullScreen, ArrowDown } from '@element-plus/icons-vue'
import { ElMessage, ElNotification } from 'element-plus'
import { TiandituMap } from '@/router/tianditu.js'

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

// 地图相关
const mapContainer = ref(null)
const mapLayer = ref('all')
const currentRegion = ref('province')
const mapType = ref('all')

// 天地图实例
const dashboardMapInstance = ref(null)

// 设备数据
const deviceCounts = reactive({
  drones: { online: 0, total: 0 },
  ships: { online: 0, total: 0 },
  sensors: { online: 0, total: 0 }
})

// 天地图设备标记数据
const tiandituDevices = reactive({
  drones: [],
  ships: [],
  sensors: [],
  demoPoints: [], // 示范点标记（养殖基地）
  ranges: [], // 养殖基地范围
  carbonFootprints: [], // 碳足迹标记
  alertMarkers: [] // 预警热点标记
})

// 面包屑导航
const breadcrumb = ref([
  { name: '广东省', level: 'province' }
])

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

// 示范点数据
const demoPoints = ref([])
// 设备数据
const airMonitoringData = ref([])
const waterMonitoringData = ref([])
const shoreMonitoringData = ref([])
// 碳足迹数据
const carbonFootprintData = ref([])

// 预警热点数据
const alertMarkersData = ref([])

// 加载示范点数据
const loadDemoSitesData = async () => {
  try {
    const response = await fetch('/data/dashboard/demo-sites.geojson')
    if (response.ok) {
      const data = await response.json()
      demoPoints.value = data.features || []
      console.log('示范点数据加载成功:', demoPoints.value.length, '个点')
    } else {
      console.warn('示范点数据加载失败')
    }
  } catch (error) {
    console.error('加载示范点数据出错:', error)
  }
}

// 加载空域监测数据
const loadAirMonitoringData = async () => {
  try {
    const response = await fetch('/data/dashboard/air-monitoring.geojson')
    if (response.ok) {
      const data = await response.json()
      airMonitoringData.value = data.features || []
      console.log('空域监测数据加载成功:', airMonitoringData.value.length, '个无人机')
    } else {
      console.warn('空域监测数据加载失败')
      airMonitoringData.value = []
    }
  } catch (error) {
    console.error('加载空域监测数据出错:', error)
    airMonitoringData.value = []
  }
}

// 加载水域监测数据
const loadWaterMonitoringData = async () => {
  try {
    const response = await fetch('/data/dashboard/water-monitoring.geojson')
    if (response.ok) {
      const data = await response.json()
      waterMonitoringData.value = data.features || []
      console.log('水域监测数据加载成功:', waterMonitoringData.value.length, '个无人船')
    } else {
      console.warn('水域监测数据加载失败')
      waterMonitoringData.value = []
    }
  } catch (error) {
    console.error('加载水域监测数据出错:', error)
    waterMonitoringData.value = []
  }
}

// 加载岸线监测数据
const loadShoreMonitoringData = async () => {
  try {
    const response = await fetch('/data/dashboard/shore-monitoring.geojson')
    if (response.ok) {
      const data = await response.json()
      shoreMonitoringData.value = data.features || []
      console.log('岸线监测数据加载成功:', shoreMonitoringData.value.length, '个传感器')
    } else {
      console.warn('岸线监测数据加载失败')
      shoreMonitoringData.value = []
    }
  } catch (error) {
    console.error('加载岸线监测数据出错:', error)
    shoreMonitoringData.value = []
  }
}

// 加载碳足迹数据
const loadCarbonFootprintData = async () => {
  try {
    const response = await fetch('/data/dashboard/carbon-footprint.geojson')
    if (response.ok) {
      const data = await response.json()
      carbonFootprintData.value = data.features || []
      console.log('碳足迹数据加载成功:', carbonFootprintData.value.length, '个基地')
      
      // 更新碳足迹统计
      updateCarbonStats()
    } else {
      console.warn('碳足迹数据加载失败')
      carbonFootprintData.value = []
    }
  } catch (error) {
    console.error('加载碳足迹数据出错:', error)
    carbonFootprintData.value = []
  }
}

// 加载预警热点数据
const loadAlertMarkersData = async () => {
  try {
    const response = await fetch('/data/dashboard/alert-markers.geojson')
    if (response.ok) {
      const data = await response.json()
      alertMarkersData.value = data.features || []
      console.log('预警热点数据加载成功:', alertMarkersData.value.length, '个预警点')
    } else {
      console.warn('预警热点数据加载失败')
    }
  } catch (error) {
    console.error('加载预警热点数据出错:', error)
  }
}
// 天地图初始化函数
const initDashboardTiandituMap = async () => {
  try {
    console.log('开始初始化空-水-岸协同监测天地图...')
    
    // 延迟执行，确保DOM已完全渲染
    await nextTick()
    
    const mapContainer = document.getElementById('dashboard-tianditu-map')
    if (!mapContainer) {
      console.error('天地图容器未找到: dashboard-tianditu-map')
      // 延迟重试
      setTimeout(initDashboardTiandituMap, 500)
      return
    }
    
    console.log('找到天地图容器，尺寸:', mapContainer.offsetWidth, 'x', mapContainer.offsetHeight)
    
    // 清空容器
    mapContainer.innerHTML = ''
    
    // 加载配置数据
    let tiandituConfig = { tk: '' } 
    try {
      const response = await fetch('/data/config.json')
      if (response.ok) {
        const configData = await response.json()
        tiandituConfig = configData.tianditu || tiandituConfig
        console.log('天地图配置加载成功')
      } else {
        console.warn('配置加载失败，使用默认值')
      }
    } catch (error) {
      console.error('加载配置出错:', error)
    }
    
    // 创建天地图实例，从配置文件获取API密钥
    const tiandituMap = new TiandituMap({
      containerId: 'dashboard-tianditu-map',
      tk: tiandituConfig.tk, // 从配置文件获取API密钥
      center: { lon: 113.2644, lat: 23.1291 }, // 广东省中心坐标
      zoom: 10
    })
    
    // 初始化地图，添加重试机制
    let retryCount = 0
    const maxRetries = 3
    
    const initWithRetry = async () => {
      try {
        await tiandituMap.init()
        console.log('空-水-岸协同监测天地图初始化成功')
        
        // 保存地图实例
        dashboardMapInstance.value = tiandituMap
        
        // 添加设备标记
        addDeviceMarkers(tiandituMap)
        
        // 更新设备计数
        updateDeviceCounts()
        
      } catch (error) {
        retryCount++
        if (retryCount < maxRetries) {
          console.warn(`天地图初始化失败，第${retryCount}次重试...`)
          setTimeout(initWithRetry, 1000)
        } else {
          console.error('空-水-岸协同监测天地图初始化失败:', error)
          ElMessage.error('地图初始化失败，请检查网络连接后刷新页面')
          // 显示备用地图提示
          showFallbackMap()
        }
      }
    }
    
    await initWithRetry()
    
  } catch (error) {
    console.error('空-水-岸协同监测天地图初始化失败:', error)
    ElMessage.error('地图初始化失败，请刷新页面重试')
  }
}

// 显示备用地图
const showFallbackMap = () => {
  const mapContainer = document.getElementById('dashboard-tianditu-map')
  if (mapContainer) {
    mapContainer.innerHTML = `
      <div style="width:100%;height:100%;display:flex;align-items:center;justify-content:center;background:#1a4a3a;color:#a0d0ff;font-size:14px;">
        <div style="text-align:center;">
          <div style="font-size:48px;margin-bottom:10px;">🗺️</div>
          <div>地图加载失败</div>
          <div style="font-size:12px;margin-top:5px;color:#888;">请检查网络连接后刷新页面</div>
        </div>
      </div>
    `
  }
}

// 添加设备标记
const addDeviceMarkers = async (mapInstance) => {
  if (!mapInstance || !mapInstance.map) {
    console.error('天地图实例无效，无法添加设备标记')
    return
  }
  
  // 清空现有标记
  clearDeviceMarkers()
  
  // 加载示范点数据
  await loadDemoSitesData()
  // 加载监测数据
  await loadAirMonitoringData()
  await loadWaterMonitoringData()
  await loadShoreMonitoringData()
  // 加载碳足迹数据
  await loadCarbonFootprintData()
  // 加载预警热点数据
  await loadAlertMarkersData()
  
  // 添加示范点标记和范围
  demoPoints.value.forEach(demoPoint => {
    // 创建并添加标记
    const marker = createDemoPointMarker(demoPoint)
    if (marker) {
      mapInstance.map.addOverLay(marker)
      tiandituDevices.demoPoints.push(marker) // 将示范点标记添加到示范点组
    }
    
    // 创建并添加范围多边形
    const range = createDemoPointRange(demoPoint)
    if (range) {
      mapInstance.map.addOverLay(range)
      tiandituDevices.ranges.push(range) // 将范围多边形添加到范围组
    }
  })
  
  // 添加无人机标记（空域监测）
  airMonitoringData.value.forEach(droneFeature => {
    const drone = {
      id: droneFeature.properties.id,
      lng: droneFeature.geometry.coordinates[0],
      lat: droneFeature.geometry.coordinates[1],
      name: droneFeature.properties.name
    }
    const marker = createDeviceMarker(drone, 'drone')
    if (marker) {
      mapInstance.map.addOverLay(marker)
      tiandituDevices.drones.push(marker)
    }
  })
  
  // 添加无人船标记（水域监测）
  waterMonitoringData.value.forEach(shipFeature => {
    const ship = {
      id: shipFeature.properties.id,
      lng: shipFeature.geometry.coordinates[0],
      lat: shipFeature.geometry.coordinates[1],
      name: shipFeature.properties.name
    }
    const marker = createDeviceMarker(ship, 'ship')
    if (marker) {
      mapInstance.map.addOverLay(marker)
      tiandituDevices.ships.push(marker)
    }
  })
  
  // 添加传感器标记（岸线监测）
  shoreMonitoringData.value.forEach(sensorFeature => {
    const sensor = {
      id: sensorFeature.properties.id,
      lng: sensorFeature.geometry.coordinates[0],
      lat: sensorFeature.geometry.coordinates[1],
      name: sensorFeature.properties.name
    }
    const marker = createDeviceMarker(sensor, 'sensor')
    if (marker) {
      mapInstance.map.addOverLay(marker)
      tiandituDevices.sensors.push(marker)
    }
  })
  
  // 添加碳足迹标记
      carbonFootprintData.value.forEach(carbonFeature => {
        const marker = createCarbonFootprintMarker(carbonFeature)
        if (marker) {
          mapInstance.map.addOverLay(marker)
          tiandituDevices.carbonFootprints.push(marker) // 将碳足迹标记添加到碳足迹组
        }
      })
      
      // 添加预警热点标记
      alertMarkersData.value.forEach(alertMarker => {
        const marker = createAlertMarker(alertMarker)
        if (marker) {
          mapInstance.map.addOverLay(marker)
          tiandituDevices.alertMarkers.push(marker) // 将预警标记添加到预警组
        }
      })
  
  console.log('设备标记添加完成，共添加', demoPoints.value.length, '个示范点')
}

// 创建设备标记
const createDeviceMarker = (device, type) => {
  try {
    // 创建SVG图标
    const iconSvg = createDeviceIcon(device, type)
    
    // 创建标记
    const marker = new T.Marker(new T.LngLat(device.lng, device.lat), {
      icon: new T.Icon({
        iconUrl: iconSvg,
        iconSize: new T.Point(60, 60),
        iconAnchor: new T.Point(30, 60)
      })
    })
    
    // 添加点击事件
    marker.addEventListener('click', () => {
      showDeviceInfo(device, type)
    })
    
    return marker
  } catch (error) {
    console.error('创建设备标记失败:', error)
    return null
  }
}

// 创建示范点标记
const createDemoPointMarker = (demoPoint) => {
  try {
    const [lng, lat] = demoPoint.geometry.coordinates
    const properties = demoPoint.properties
    
    // 创建SVG图标
    const iconSvg = createDemoPointIcon(properties)
    
    // 创建标记
    const marker = new T.Marker(new T.LngLat(lng, lat), {
      icon: new T.Icon({
        iconUrl: iconSvg,
        iconSize: new T.Point(70, 70),
        iconAnchor: new T.Point(35, 70)
      })
    })
    
    // 添加点击事件
    marker.addEventListener('click', () => {
      showDemoPointInfo(demoPoint)
    })
    
    return marker
  } catch (error) {
    console.error('创建示范点标记失败:', error)
    return null
  }
}

// 创建示范点范围多边形
const createDemoPointRange = (demoPoint) => {
  try {
    const properties = demoPoint.properties
    
    // 检查是否有范围数据
    if (!properties.range || !properties.range.coordinates) {
      return null
    }
    
    // 获取范围坐标
    const coordinates = properties.range.coordinates[0]
    
    // 转换为T.LngLat数组
    const points = coordinates.map(coord => {
      return new T.LngLat(coord[0], coord[1])
    })
    
    // 创建多边形
    const polygon = new T.Polygon(points, {
      color: properties.color || '#165DFF',
      weight: 2,
      opacity: 0.8,
      fillColor: properties.color || '#165DFF',
      fillOpacity: 0.2
    })
    
    // 添加点击事件
    polygon.addEventListener('click', () => {
      showDemoPointInfo(demoPoint)
    })
    
    return polygon
  } catch (error) {
    console.error('创建示范点范围失败:', error)
    return null
  }
}

// 创建碳足迹标记
const createCarbonFootprintMarker = (carbonFeature) => {
  try {
    const [lng, lat] = carbonFeature.geometry.coordinates
    const properties = carbonFeature.properties
    
    // 根据排放等级设置颜色
    const colors = {
      low: '#00ff88',    // 绿色 - 低排放
      medium: '#ffcc00', // 黄色 - 中排放
      high: '#ff4d4f'    // 红色 - 高排放
    }
    
    const color = colors[properties.level] || colors.medium
    
    // 创建SVG图标
    const svg = `
      <svg width="50" height="50" xmlns="http://www.w3.org/2000/svg">
        <!-- 背景圆形 -->
        <circle cx="25" cy="25" r="22" fill="${color}" stroke="white" stroke-width="2" opacity="0.8"/>
        <!-- 碳足迹图标 -->
        <text x="25" y="30" text-anchor="middle" fill="white" font-size="16" font-family="Arial, sans-serif" font-weight="bold">🌱</text>
        <!-- 排放量 -->
        <text x="25" y="45" text-anchor="middle" fill="white" font-size="10" font-family="Arial, sans-serif">${properties.emission}t</text>
      </svg>
    `
    
    const iconSvg = 'data:image/svg+xml;base64,' + btoa(unescape(encodeURIComponent(svg)))
    
    // 创建标记
    const marker = new T.Marker(new T.LngLat(lng, lat), {
      icon: new T.Icon({
        iconUrl: iconSvg,
        iconSize: new T.Point(50, 50),
        iconAnchor: new T.Point(25, 50)
      })
    })
    
    // 添加点击事件
    marker.addEventListener('click', () => {
      showCarbonFootprintInfo(carbonFeature)
    })
    
    return marker
  } catch (error) {
    console.error('创建碳足迹标记失败:', error)
    return null
  }
}

// 创建设备SVG图标
const createDeviceIcon = (device, type) => {
  const colors = {
    drone: { bg: '#00c8ff', border: '#0099cc' },
    ship: { bg: '#00ffb4', border: '#00cc8f' },
    sensor: { bg: '#ffcc00', border: '#cc9900' }
  }
  
  const icons = {
    drone: '🚁',
    ship: '🚤',
    sensor: '📡'
  }
  
  const color = colors[type] || colors.sensor
  const icon = icons[type] || icons.sensor
  
  const svg = `
    <svg width="60" height="60" xmlns="http://www.w3.org/2000/svg">
      <!-- 背景圆形（不透明） -->
      <circle cx="30" cy="30" r="18" fill="${color.bg}" stroke="${color.border}" stroke-width="2"/>
      <!-- 波纹效果 - 外圈 -->
      <circle cx="30" cy="30" r="20" fill="none" stroke="${color.bg}" stroke-width="2" opacity="0.6">
        <animate attributeName="r" values="20;40;20" dur="2s" repeatCount="indefinite"/>
        <animate attributeName="opacity" values="0.6;0;0.6" dur="2s" repeatCount="indefinite"/>
      </circle>
      <!-- 波纹效果 - 中圈 -->
      <circle cx="30" cy="30" r="18" fill="none" stroke="${color.bg}" stroke-width="2" opacity="0.8">
        <animate attributeName="r" values="18;38;18" dur="2s" repeatCount="indefinite" begin="0.3s"/>
        <animate attributeName="opacity" values="0.8;0;0.8" dur="2s" repeatCount="indefinite" begin="0.3s"/>
      </circle>
      <!-- 波纹效果 - 内圈 -->
      <circle cx="30" cy="30" r="16" fill="none" stroke="${color.bg}" stroke-width="2" opacity="1">
        <animate attributeName="r" values="16;36;16" dur="2s" repeatCount="indefinite" begin="0.6s"/>
        <animate attributeName="opacity" values="1;0;1" dur="2s" repeatCount="indefinite" begin="0.6s"/>
      </circle>
      <!-- 中心图标 -->
      <text x="30" y="36" text-anchor="middle" fill="white" font-size="16" font-family="Arial, sans-serif">${icon}</text>
    </svg>
  `
  
  return 'data:image/svg+xml;base64,' + btoa(unescape(encodeURIComponent(svg)))
}

// 创建示范点SVG图标
const createDemoPointIcon = (properties) => {
  const isKey = properties.isKey
  const color = isKey ? '#165DFF' : '#00a8e8'
  const borderColor = isKey ? '#165DFF' : '#00a8e8'
  const icon = isKey ? '★' : '●'
  
  const svg = `
    <svg width="70" height="70" xmlns="http://www.w3.org/2000/svg">
      <!-- 背景圆形（不透明） -->
      <circle cx="35" cy="35" r="22" fill="${color}" stroke="${borderColor}" stroke-width="2"/>
      <!-- 波纹效果 - 外圈 -->
      <circle cx="35" cy="35" r="24" fill="none" stroke="${color}" stroke-width="2" opacity="0.6">
        <animate attributeName="r" values="24;48;24" dur="2s" repeatCount="indefinite"/>
        <animate attributeName="opacity" values="0.6;0;0.6" dur="2s" repeatCount="indefinite"/>
      </circle>
      <!-- 波纹效果 - 中圈 -->
      <circle cx="35" cy="35" r="22" fill="none" stroke="${color}" stroke-width="2" opacity="0.8">
        <animate attributeName="r" values="22;46;22" dur="2s" repeatCount="indefinite" begin="0.3s"/>
        <animate attributeName="opacity" values="0.8;0;0.8" dur="2s" repeatCount="indefinite" begin="0.3s"/>
      </circle>
      <!-- 波纹效果 - 内圈 -->
      <circle cx="35" cy="35" r="20" fill="none" stroke="${color}" stroke-width="2" opacity="1">
        <animate attributeName="r" values="20;44;20" dur="2s" repeatCount="indefinite" begin="0.6s"/>
        <animate attributeName="opacity" values="1;0;1" dur="2s" repeatCount="indefinite" begin="0.6s"/>
      </circle>
      <!-- 中心图标 -->
      <text x="35" y="40" text-anchor="middle" fill="white" font-size="18" font-family="Arial, sans-serif">${icon}</text>
    </svg>
  `
  
  return 'data:image/svg+xml;base64,' + btoa(unescape(encodeURIComponent(svg)))
}

// 显示示范点信息
const showDemoPointInfo = (demoPoint) => {
  const properties = demoPoint.properties
  
  // 计算示范点的水质评分
  let waterScore = 0
  if (properties.waterData) {
    const normalCount = properties.waterData.filter(item => item.status === 'normal').length
    waterScore = Math.round((normalCount / properties.waterData.length) * 100)
  }
  
  ElMessage.info({
    message: `
      <div style="text-align: center; padding: 15px; background: linear-gradient(135deg, #0a1628, #0d3a5c); border-radius: 10px; border: 1px solid #165DFF;">
        <h4 style="margin: 0 0 15px 0; color: #00ffff; text-shadow: 0 0 10px rgba(0, 255, 255, 0.5);">${properties.name}</h4>
        <div style="display: flex; justify-content: space-around; margin-bottom: 15px;">
          <div style="text-align: center;">
            <div style="font-size: 24px; font-weight: bold; color: #165DFF; margin-bottom: 5px;">${waterScore || 85}</div>
            <div style="font-size: 12px; color: #a0d0ff;">水质评分</div>
          </div>
          <div style="text-align: center;">
            <div style="font-size: 24px; font-weight: bold; color: #165DFF; margin-bottom: 5px;">${properties.area}</div>
            <div style="font-size: 12px; color: #a0d0ff;">养殖面积</div>
          </div>
          <div style="text-align: center;">
            <div style="font-size: 24px; font-weight: bold; color: #165DFF; margin-bottom: 5px;">${properties.devices ? properties.devices.length : 2}</div>
            <div style="font-size: 12px; color: #a0d0ff;">设备数</div>
          </div>
        </div>
        <div style="font-size: 12px; color: #a0d0ff; margin-bottom: 10px;">
          <strong>位置:</strong> ${properties.location}
        </div>
        <div style="font-size: 12px; color: #a0d0ff; margin-bottom: 10px;">
          <strong>负责人:</strong> ${properties.manager || '未知'}
        </div>
        <div style="font-size: 12px; color: #a0d0ff;">
          <strong>类型:</strong> ${properties.type}
        </div>
      </div>
    `,
    duration: 8000,
    dangerouslyUseHTMLString: true
  })
}

// 显示碳足迹信息
const showCarbonFootprintInfo = (carbonFeature) => {
  const properties = carbonFeature.properties
  
  // 根据排放等级设置颜色
  const levelColors = {
    low: '#00ff88',
    medium: '#ffcc00',
    high: '#ff4d4f'
  }
  
  const levelTexts = {
    low: '低排放',
    medium: '中排放',
    high: '高排放'
  }
  
  const color = levelColors[properties.level] || levelColors.medium
  const levelText = levelTexts[properties.level] || '未知'
  
  // 趋势图标
  const trendIcons = {
    '↑': '📈',
    '↓': '📉',
    '→': '➡️'
  }
  
  const trendIcon = trendIcons[properties.monthlyTrend] || '➡️'
  
  ElMessage.info({
    message: `
      <div style="text-align: center; padding: 15px; background: linear-gradient(135deg, #0a1628, #0d3a5c); border-radius: 10px; border: 1px solid ${color};">
        <h4 style="margin: 0 0 15px 0; color: ${color}; text-shadow: 0 0 10px rgba(255, 255, 255, 0.5);">${properties.name} - 碳足迹</h4>
        
        <div style="display: flex; justify-content: space-around; margin-bottom: 15px;">
          <div style="text-align: center;">
            <div style="font-size: 24px; font-weight: bold; color: ${color}; margin-bottom: 5px;">${properties.emission}</div>
            <div style="font-size: 12px; color: #a0d0ff;">月排放量(t)</div>
          </div>
          <div style="text-align: center;">
            <div style="font-size: 24px; font-weight: bold; color: ${color}; margin-bottom: 5px;">${levelText}</div>
            <div style="font-size: 12px; color: #a0d0ff;">排放等级</div>
          </div>
          <div style="text-align: center;">
            <div style="font-size: 24px; font-weight: bold; color: ${color}; margin-bottom: 5px;">${trendIcon}</div>
            <div style="font-size: 12px; color: #a0d0ff;">月度趋势</div>
          </div>
        </div>
        
        <!-- 能源消耗 -->
        <div style="margin-bottom: 10px;">
          <div style="font-size: 12px; color: #a0d0ff; margin-bottom: 5px;"><strong>能源消耗:</strong></div>
          <div style="display: flex; justify-content: space-between; font-size: 11px; color: #a0d0ff;">
            <span>电力: ${properties.energyConsumption.electricity} kWh</span>
            <span>燃料: ${properties.energyConsumption.fuel} L</span>
            <span>饲料: ${properties.energyConsumption.feed} kg</span>
          </div>
        </div>
        
        <!-- 碳排放来源 -->
        <div style="margin-bottom: 10px;">
          <div style="font-size: 12px; color: #a0d0ff; margin-bottom: 5px;"><strong>碳排放来源:</strong></div>
          <div style="display: flex; justify-content: space-between; font-size: 11px; color: #a0d0ff;">
            <span>能源: ${properties.carbonSources.energy}t</span>
            <span>饲料: ${properties.carbonSources.feedProduction}t</span>
            <span>水处理: ${properties.carbonSources.waterTreatment}t</span>
          </div>
        </div>
        
        <!-- 减排措施 -->
        <div style="margin-bottom: 10px;">
          <div style="font-size: 12px; color: #a0d0ff; margin-bottom: 5px;"><strong>减排措施:</strong></div>
          <div style="font-size: 11px; color: #a0d0ff;">
            ${properties.reductionMeasures.map(measure => `<span style="display: inline-block; background: rgba(255,255,255,0.1); padding: 2px 6px; border-radius: 4px; margin: 2px;">${measure}</span>`).join('')}
          </div>
        </div>
        
        <div style="font-size: 10px; color: #a0d0ff; text-align: right;">
          最后更新: ${new Date(properties.lastUpdate).toLocaleString()}
        </div>
      </div>
    `,
    duration: 10000,
    dangerouslyUseHTMLString: true
  })
}

// 清空设备标记
const clearDeviceMarkers = () => {
  if (dashboardMapInstance.value && dashboardMapInstance.value.map) {
    // 清空无人机标记
    tiandituDevices.drones.forEach(marker => {
      dashboardMapInstance.value.map.removeOverLay(marker)
    })
    // 清空无人船标记
    tiandituDevices.ships.forEach(marker => {
      dashboardMapInstance.value.map.removeOverLay(marker)
    })
    // 清空传感器标记
    tiandituDevices.sensors.forEach(marker => {
      dashboardMapInstance.value.map.removeOverLay(marker)
    })
    // 清空范围多边形
    tiandituDevices.ranges.forEach(range => {
      dashboardMapInstance.value.map.removeOverLay(range)
    })
    // 清空碳足迹标记
    tiandituDevices.carbonFootprints.forEach(marker => {
      dashboardMapInstance.value.map.removeOverLay(marker)
    })
  }
  
  // 清空标记数组
  tiandituDevices.drones = []
  tiandituDevices.ships = []
  tiandituDevices.sensors = []
  tiandituDevices.ranges = []
  tiandituDevices.carbonFootprints = []
}

// 更新设备计数
const updateDeviceCounts = () => {
  // 从geojson数据计算设备数量
  deviceCounts.drones = {
    online: airMonitoringData.value.filter(d => d.properties.online).length,
    total: airMonitoringData.value.length
  }
  deviceCounts.ships = {
    online: waterMonitoringData.value.filter(d => d.properties.online).length,
    total: waterMonitoringData.value.length
  }
  deviceCounts.sensors = {
    online: shoreMonitoringData.value.filter(d => d.properties.online).length,
    total: shoreMonitoringData.value.length
  }
}

// 更新碳足迹统计
const updateCarbonStats = () => {
  if (carbonFootprintData.value.length === 0) return
  
  // 计算总排放量
  const totalEmission = carbonFootprintData.value.reduce((sum, feature) => {
    return sum + (feature.properties.emission || 0)
  }, 0)
  
  // 计算平均排放量
  const avgEmission = totalEmission / carbonFootprintData.value.length
  
  // 计算排放等级分布
  const lowCount = carbonFootprintData.value.filter(f => f.properties.level === 'low').length
  const mediumCount = carbonFootprintData.value.filter(f => f.properties.level === 'medium').length
  const highCount = carbonFootprintData.value.filter(f => f.properties.level === 'high').length
  
  // 更新碳足迹统计
  carbonStats.totalEmission = totalEmission.toFixed(1)
  carbonStats.avgEmission = avgEmission.toFixed(2)
  carbonStats.lowCount = lowCount
  carbonStats.mediumCount = mediumCount
  carbonStats.highCount = highCount
  
  // 更新对比数据
  carbonComparisonData.splice(0, carbonComparisonData.length)
  carbonFootprintData.value.forEach(feature => {
    carbonComparisonData.push({
      name: feature.properties.name,
      emission: feature.properties.emission,
      percentage: feature.properties.percentage,
      level: feature.properties.level
    })
  })
}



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

const carbonComparisonData = reactive([
  { name: '恒兴南沙', emission: 72.5, percentage: 85, level: 'medium' },
  { name: '太二养殖', emission: 68.3, percentage: 80, level: 'medium' },
  { name: '广州番禺', emission: 65.2, percentage: 76, level: 'low' },
  { name: '佛山南海', emission: 78.1, percentage: 92, level: 'high' },
  { name: '肇庆高要', emission: 60.3, percentage: 71, level: 'low' }
])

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
    status: 'pending',
    selected: false,
    processProgress: {
      currentStep: 1,
      steps: [
        { name: '预警触发', status: 'completed', time: '10:25' },
        { name: '派单中', status: 'processing', time: '' },
        { name: '处置中', status: 'pending', time: '' },
        { name: '反馈中', status: 'pending', time: '' },
        { name: '已归档', status: 'pending', time: '' }
      ]
    }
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
    status: 'processing',
    selected: false,
    processProgress: {
      currentStep: 2,
      steps: [
        { name: '预警触发', status: 'completed', time: '09:45' },
        { name: '派单中', status: 'completed', time: '09:50' },
        { name: '处置中', status: 'processing', time: '' },
        { name: '反馈中', status: 'pending', time: '' },
        { name: '已归档', status: 'pending', time: '' }
      ]
    }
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
    status: 'pending',
    selected: false,
    processProgress: {
      currentStep: 1,
      steps: [
        { name: '预警触发', status: 'completed', time: '09:30' },
        { name: '派单中', status: 'pending', time: '' },
        { name: '处置中', status: 'pending', time: '' },
        { name: '反馈中', status: 'pending', time: '' },
        { name: '已归档', status: 'pending', time: '' }
      ]
    }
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
    status: 'processing',
    selected: false,
    processProgress: {
      currentStep: 2,
      steps: [
        { name: '预警触发', status: 'completed', time: '08:50' },
        { name: '派单中', status: 'completed', time: '08:55' },
        { name: '处置中', status: 'processing', time: '' },
        { name: '反馈中', status: 'pending', time: '' },
        { name: '已归档', status: 'pending', time: '' }
      ]
    }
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
    status: 'resolved',
    selected: false,
    processProgress: {
      currentStep: 5,
      steps: [
        { name: '预警触发', status: 'completed', time: '08:30' },
        { name: '派单中', status: 'completed', time: '08:35' },
        { name: '处置中', status: 'completed', time: '09:00' },
        { name: '反馈中', status: 'completed', time: '09:30' },
        { name: '已归档', status: 'completed', time: '09:45' }
      ]
    }
  }
])

const alertFilter = ref('all')
const selectedAlerts = ref([])

const filteredAlerts = computed(() => {
  let result = alertList
  if (alertFilter.value !== 'all') {
    result = result.filter(a => a.type === alertFilter.value)
  }
  return result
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
  { 
    id: 1, 
    icon: '🔮', 
    title: '水质预测', 
    result: '未来24小时水质稳定', 
    resultClass: 'success', 
    confidence: 92,
    basis: '基于过去7天水质数据、气象预报和养殖模式分析',
    dataSource: '水质传感器、气象站、历史数据库',
    model: 'LSTM时序预测模型',
    suggestion: '建议维持当前增氧策略，关注溶解氧变化'
  },
  { 
    id: 2, 
    icon: '🐟', 
    title: '鱼群健康评估', 
    result: '整体健康状态良好', 
    resultClass: 'success', 
    confidence: 88,
    basis: '基于鱼群活动监测、摄食行为分析和水质指标综合评估',
    dataSource: '水下摄像头、投喂记录、水质监测',
    model: '多模态融合分析模型',
    suggestion: '建议继续当前投喂策略，定期检查鱼群活动'
  },
  { 
    id: 3, 
    icon: '⚠️', 
    title: '风险预警', 
    result: '发现2处潜在风险点', 
    resultClass: 'warning', 
    confidence: 85,
    basis: '基于历史风险模式、环境异常和设备状态分析',
    dataSource: '历史预警记录、环境传感器、设备监控',
    model: '风险识别与预警模型',
    suggestion: '建议加强太二养殖基地和佛山南海示范点的监测'
  },
  { 
    id: 4, 
    icon: '📊', 
    title: '产量预测', 
    result: '预计本月产量+12%', 
    resultClass: 'success', 
    confidence: 79,
    basis: '基于当前生长速度、投喂量和历史同期数据对比',
    dataSource: '投喂记录、生长监测、历史产量数据',
    model: '产量预测回归模型',
    suggestion: '建议适当增加投喂量，预计可提升产量至+15%'
  }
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

const showAiDetailDialog = ref(false)
const currentAiAnalysis = ref(null)

const showKpiDetailDialog = ref(false)
const currentKpiStat = ref(null)
const kpiDetailTab = ref('overview')

const showAiAnalysisDetail = (item) => {
  currentAiAnalysis.value = item
  showAiDetailDialog.value = true
}

const applyAiSuggestion = () => {
  ElMessage.success(`已应用AI建议: ${currentAiAnalysis.value.suggestion}`)
  showAiDetailDialog.value = false
}

const handleStatClick = (stat) => {
  currentKpiStat.value = stat
  kpiDetailTab.value = 'overview'
  showKpiDetailDialog.value = true
}

const exportKpiReport = () => {
  ElMessage.success('正在导出KPI分析报告...')
  setTimeout(() => {
    ElMessage.success('报告导出成功！')
    showKpiDetailDialog.value = false
  }, 1500)
}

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
  if (dashboardMapInstance && dashboardMapInstance.value && dashboardMapInstance.value.map) {
    const currentZoom = dashboardMapInstance.value.map.getZoom()
    if (currentZoom < 18) {
      dashboardMapInstance.value.map.zoomIn()
    }
  } else {
    ElMessage.info('放大地图')
  }
}

const zoomOut = () => {
  if (dashboardMapInstance && dashboardMapInstance.value && dashboardMapInstance.value.map) {
    const currentZoom = dashboardMapInstance.value.map.getZoom()
    if (currentZoom > 5) {
      dashboardMapInstance.value.map.zoomOut()
    }
  } else {
    ElMessage.info('缩小地图')
  }
}

const resetView = () => {
  if (dashboardMapInstance && dashboardMapInstance.value && dashboardMapInstance.value.map) {
    // 重置到初始中心点和缩放级别
    const center = new T.LngLat(113.2644, 23.1291)
    dashboardMapInstance.value.map.centerAndZoom(center, 10)
  } else {
    ElMessage.info('重置视图')
  }
}

const toggleFullScreen = () => {
  if (!document.fullscreenElement) {
    mapContainer.value?.requestFullscreen()
  } else {
    document.exitFullscreen()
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

// 预警标记点击 - 显示详细预警信息
const handleAlertMarkerClick = (alertMarker) => {
  // 处理GeoJSON格式的数据
  const properties = alertMarker.properties || {}
  const geometry = alertMarker.geometry || {}
  
  // 获取预警信息
  const name = properties.name || '预警热点'
  const level = properties.level || 'info'
  const type = properties.type || 'water'
  const siteId = properties.siteId || ''
  const description = properties.description || '暂无详细描述'
  const severity = properties.severity || '未知风险'
  const triggerTime = properties.triggerTime || '未知时间'
  const status = properties.status || '待处理'
  const handler = properties.handler || '未指派'
  const measures = properties.measures || []
  const impact = properties.impact || '影响未知'
  
  // 获取养殖基地信息
  const site = demoSites[siteId]
  
  // 设置详情标题和内容
  detailTitle.value = '预警详情'
  currentDetail.value = {
    name: name,
    type: type,
    typeText: getAlertTypeText(type),
    area: site?.area || '-',
    density: '-',
    manager: site?.manager || '-',
    phone: site?.phone || '-',
    status: level,
    waterData: site?.waterData || [],
    devices: site?.devices || [],
    evidences: [
      { id: 1, name: '预警截图', icon: '📷', time: triggerTime },
      { id: 2, name: '数据记录', icon: '📊', time: triggerTime }
    ],
    // 预警特有信息
    alertInfo: {
      description: description,
      severity: severity,
      triggerTime: triggerTime,
      status: status,
      handler: handler,
      measures: measures,
      impact: impact
    }
  }
  
  // 显示详情对话框
  showDetailDialog.value = true
  
  // 同时显示提示信息
  ElMessage.info(`已显示预警详情: ${name}`)
}

// 获取预警类型文本
const getAlertTypeText = (type) => {
  const typeMap = {
    water: '水质预警',
    device: '设备预警',
    fish: '鱼群异常',
    violation: '违规行为'
  }
  return typeMap[type] || '其他预警'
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
    ],
    // 预警特有信息
    alertInfo: {
      description: alert.description || '暂无详细描述',
      severity: getSeverityText(alert.level),
      triggerTime: alert.time,
      status: alert.status || '待处理',
      handler: alert.handler || '未指派',
      measures: alert.measures || [],
      impact: alert.impact || '影响未知'
    }
  }
  showDetailDialog.value = true
}

// 获取风险等级文本
const getSeverityText = (level) => {
  const severityMap = {
    danger: '高风险',
    warning: '中风险',
    info: '低风险'
  }
  return severityMap[level] || '未知风险'
}


const handleAlertAction = (command, alert) => {
  switch (command) {
    case 'process':
      currentAlert.value = alert
      showAlertDialog.value = true
      break
    case 'view':
      showAlertDetail(alert)
      break
    case 'dispatch':
      ElMessage.success(`已派单处理: ${alert.title}`)
      alert.status = 'processing'
      if (alert.processProgress) {
        alert.processProgress.currentStep = 2
        alert.processProgress.steps[1].status = 'completed'
        alert.processProgress.steps[1].time = new Date().toLocaleTimeString('zh-CN', { hour: '2-digit', minute: '2-digit' })
      }
      break
    case 'upgrade':
      ElMessage.success(`已升级预警: ${alert.title}`)
      alert.level = 'danger'
      break
  }
}

const updateAlertSelection = (alert) => {
  if (alert.selected) {
    selectedAlerts.value.push(alert.id)
  } else {
    const index = selectedAlerts.value.indexOf(alert.id)
    if (index > -1) {
      selectedAlerts.value.splice(index, 1)
    }
  }
}

const batchProcessAlerts = () => {
  const selected = alertList.filter(a => a.selected)
  ElMessage.success(`已批量处置 ${selected.length} 条预警`)
  selected.forEach(alert => {
    alert.status = 'processing'
    if (alert.processProgress) {
      alert.processProgress.currentStep = 2
      alert.processProgress.steps[1].status = 'completed'
      alert.processProgress.steps[1].time = new Date().toLocaleTimeString('zh-CN', { hour: '2-digit', minute: '2-digit' })
    }
    alert.selected = false
  })
  selectedAlerts.value = []
}

const batchMarkRead = () => {
  const selected = alertList.filter(a => a.selected)
  ElMessage.success(`已标记 ${selected.length} 条预警为已读`)
  selected.forEach(alert => {
    alert.selected = false
  })
  selectedAlerts.value = []
}

const clearSelection = () => {
  alertList.forEach(alert => {
    alert.selected = false
  })
  selectedAlerts.value = []
}

const filterAlertsByStatus = (status) => {
  switch (status) {
    case 'today':
      ElMessage.info('筛选今日预警')
      break
    case 'processing':
      ElMessage.info('筛选处理中预警')
      break
    case 'resolved':
      ElMessage.info('筛选已处理预警')
      break
    case 'all':
      alertFilter.value = 'all'
      break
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

// 图层切换
const handleLayerChange = (layer) => {
  if (!dashboardMapInstance.value || !dashboardMapInstance.value.map) {
    ElMessage.warning('地图实例未初始化')
    return
  }
  
  const map = dashboardMapInstance.value.map
  
  // 先隐藏所有标记
  tiandituDevices.drones.forEach(marker => map.removeOverLay(marker))
  tiandituDevices.ships.forEach(marker => map.removeOverLay(marker))
  tiandituDevices.sensors.forEach(marker => map.removeOverLay(marker))
  tiandituDevices.ranges.forEach(range => map.removeOverLay(range))
  tiandituDevices.carbonFootprints.forEach(marker => map.removeOverLay(marker))
  tiandituDevices.alertMarkers.forEach(marker => map.removeOverLay(marker))
  tiandituDevices.demoPoints.forEach(marker => map.removeOverLay(marker))
  
  // 根据选择的图层显示相应的标记
  switch (layer) {
    case 'all':
      // 显示所有标记：无人机、无人船、传感器、示范点、示范点范围、碳足迹、预警热点
      tiandituDevices.drones.forEach(marker => map.addOverLay(marker))
      tiandituDevices.ships.forEach(marker => map.addOverLay(marker))
      tiandituDevices.sensors.forEach(marker => map.addOverLay(marker))
      tiandituDevices.demoPoints.forEach(marker => map.addOverLay(marker))
      tiandituDevices.ranges.forEach(range => map.addOverLay(range))
      tiandituDevices.carbonFootprints.forEach(marker => map.addOverLay(marker))
      tiandituDevices.alertMarkers.forEach(marker => map.addOverLay(marker))
      break
    case 'air':
      // 显示空域监测（无人机）
      tiandituDevices.drones.forEach(marker => map.addOverLay(marker))
      break
    case 'water':
      // 显示水域监测（无人船）
      tiandituDevices.ships.forEach(marker => map.addOverLay(marker))
      break
    case 'shore':
      // 显示岸线监测（只显示传感器，不显示养殖基地范围）
      tiandituDevices.sensors.forEach(marker => map.addOverLay(marker))
      break
    case 'carbon':
      // 显示碳足迹（碳足迹标记）
      tiandituDevices.carbonFootprints.forEach(marker => map.addOverLay(marker))
      tiandituDevices.ranges.forEach(range => map.addOverLay(range))
      break
    case 'alerts':
      // 显示预警热点（预警标记）
      tiandituDevices.alertMarkers.forEach(marker => map.addOverLay(marker))
      break
  }
  
}

// 区域切换
const handleRegionChange = (region) => {
  if (!dashboardMapInstance.value || !dashboardMapInstance.value.map) {
    ElMessage.warning('地图实例未初始化')
    return
  }
  
  const map = dashboardMapInstance.value.map
  
  // 定义各区域中心坐标和缩放级别
  const regionConfigs = {
    province: { center: [113.23, 23.16], zoom: 9, name: '广东省' }, // 全省视图
    guangzhou: { center: [113.2644, 23.1291], zoom: 12, name: '广州市' }, // 广州市 - 南沙区
    zhaoqing: { center: [112.4725, 23.0512], zoom: 12, name: '肇庆市' }, // 肇庆市
    dongguan: { center: [113.7518, 23.0207], zoom: 12, name: '东莞市' }, // 东莞市
    huizhou: { center: [114.4162, 23.1118], zoom: 12, name: '惠州市' } // 惠州市
  }
  
  const config = regionConfigs[region] || regionConfigs.province
  
  // 切换到指定区域
  map.panTo(new T.LngLat(config.center[0], config.center[1]))
  map.setZoom(config.zoom)
  
  // 更新面包屑导航
  updateBreadcrumb(region, config.name)
  
  // 如果是全省视图，显示所有标记
  if (region === 'province') {
    // 先移除所有标记
    removeAllMarkers(map)
    // 显示所有标记
    tiandituDevices.drones.forEach(marker => map.addOverLay(marker))
    tiandituDevices.ships.forEach(marker => map.addOverLay(marker))
    tiandituDevices.sensors.forEach(marker => map.addOverLay(marker))
    tiandituDevices.demoPoints.forEach(marker => map.addOverLay(marker))
    tiandituDevices.ranges.forEach(range => map.addOverLay(range))
    tiandituDevices.carbonFootprints.forEach(marker => map.addOverLay(marker))
    tiandituDevices.alertMarkers.forEach(marker => map.addOverLay(marker))
  } else {
    // 城市视图：直接调用图层切换函数，它会处理标记的移除和添加
    handleLayerChange(mapLayer.value)
  }
  
  ElMessage.success(`已切换到${config.name}视图`)
  
}

// 移除所有标记
const removeAllMarkers = (map) => {
  // 移除所有类型的标记
  tiandituDevices.drones.forEach(marker => map.removeOverLay(marker))
  tiandituDevices.ships.forEach(marker => map.removeOverLay(marker))
  tiandituDevices.sensors.forEach(marker => map.removeOverLay(marker))
  tiandituDevices.demoPoints.forEach(marker => map.removeOverLay(marker))
  tiandituDevices.ranges.forEach(range => map.removeOverLay(range))
  tiandituDevices.carbonFootprints.forEach(marker => map.removeOverLay(marker))
  tiandituDevices.alertMarkers.forEach(marker => map.removeOverLay(marker))
}

// 更新面包屑导航
const updateBreadcrumb = (region, regionName) => {
  breadcrumb.value = [
    { name: '广东省', level: 'province' },
    { name: regionName, level: region }
  ]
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

// 创建预警标记
const createAlertMarker = (alertMarker) => {
  try {
    // 处理GeoJSON格式的数据
    const geometry = alertMarker.geometry || {}
    const properties = alertMarker.properties || {}
    
    // 获取坐标
    const coordinates = geometry.coordinates || [113.23, 23.16]
    const lng = coordinates[0]
    const lat = coordinates[1]
    
    // 获取属性
    const level = properties.level || 'info'
    const type = properties.type || 'water'
    const title = properties.name || properties.title || '预警热点'
    
    // 根据预警等级设置颜色
    const colors = {
      danger: '#ff4d4f',    // 红色 - 高风险
      warning: '#ffaa00',    // 黄色 - 中风险
      info: '#00a8e8'       // 蓝色 - 低风险
    }
    
    const color = colors[level] || colors.info
    
    // 根据预警类型设置图标
    const icons = {
      water: '💧',
      device: '📡',
      fish: '🐟',
      violation: '⚠️'
    }
    
    const icon = icons[type] || '⚠️'
    
    // 创建SVG图标
    const svg = `
      <svg width="45" height="45" xmlns="http://www.w3.org/2000/svg">
        <!-- 背景圆形 -->
        <circle cx="22.5" cy="22.5" r="20" fill="${color}" stroke="white" stroke-width="2" opacity="0.8"/>
        <!-- 波纹效果 - 外圈 -->
        <circle cx="22.5" cy="22.5" r="22" fill="none" stroke="${color}" stroke-width="2" opacity="0.6">
          <animate attributeName="r" values="22;35;22" dur="2s" repeatCount="indefinite"/>
          <animate attributeName="opacity" values="0.6;0;0.6" dur="2s" repeatCount="indefinite"/>
        </circle>
        <!-- 波纹效果 - 内圈 -->
        <circle cx="22.5" cy="22.5" r="20" fill="none" stroke="${color}" stroke-width="2" opacity="0.8">
          <animate attributeName="r" values="20;33;20" dur="2s" repeatCount="indefinite" begin="0.3s"/>
          <animate attributeName="opacity" values="0.8;0;0.8" dur="2s" repeatCount="indefinite" begin="0.3s"/>
        </circle>
        <!-- 预警图标 -->
        <text x="22.5" y="28" text-anchor="middle" fill="white" font-size="14" font-family="Arial, sans-serif" font-weight="bold">${icon}</text>
      </svg>
    `
    
    const iconSvg = 'data:image/svg+xml;base64,' + btoa(unescape(encodeURIComponent(svg)))
    
    // 创建标记
    const marker = new T.Marker(new T.LngLat(lng, lat), {
      icon: new T.Icon({
        iconUrl: iconSvg,
        iconSize: new T.Point(40, 40),
        iconAnchor: new T.Point(22.5, 40)
      })
    })
    
    // 添加点击事件
    marker.addEventListener('click', () => {
      handleAlertMarkerClick(alertMarker)
    })
    
    return marker
  } catch (error) {
    console.error('创建预警标记失败:', error)
    return null
  }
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
  
  // 初始化天地图
  initDashboardTiandituMap()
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

/* 顶部导航区 */
.top-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 18px 28px;
  background: rgba(0, 30, 60, 0.6);
  border-radius: 16px;
  border: 1px solid rgba(0, 150, 255, 0.2);
  margin-bottom: 20px;
}

.header-left {
  .system-title {
    font-size: 24px;
    font-weight: 700;
    color: #00ffff;
    text-shadow: 0 0 20px rgba(0, 255, 255, 0.3);
    margin-bottom: 4px;
  }
  
  .system-subtitle {
    font-size: 14px;
    color: rgba(160, 208, 255, 0.8);
  }
}

.header-center {
  .time-info {
    font-size: 18px;
    color: #00ffff;
    font-family: 'Courier New', monospace;
  }
}

.header-right {
  display: flex;
  align-items: center;
  gap: 16px;
}

/* 视角切换 */
.view-switch {
  :deep(.el-radio-group) {
    display: flex;
    gap: 0;
  }
  
  :deep(.el-radio-button__inner) {
    background: rgba(0, 40, 80, 0.6);
    border-color: rgba(0, 150, 255, 0.3);
    color: #a0d0ff;
    padding: 8px 16px;
    display: flex;
    align-items: center;
    gap: 6px;
    
    .view-icon {
      font-size: 14px;
    }
    
    .view-text {
      font-size: 13px;
    }
  }
  
  :deep(.el-radio-button__original-radio:checked + .el-radio-button__inner) {
    background: linear-gradient(135deg, #165DFF, #0d4ed8);
    border-color: #165DFF;
    color: #fff;
    box-shadow: 0 0 15px rgba(22, 93, 255, 0.5);
  }
}

/* 核心指标概览 */
.stats-grid {
  display: grid;
  grid-template-columns: repeat(6, 1fr);
  gap: 20px;
  margin-bottom: 20px;
}

.stat-card {
  background: rgba(13, 35, 57, 0.7);
  backdrop-filter: blur(10px);
  border-radius: 16px;
  padding: 20px;
  border: 1px solid rgba(64, 158, 255, 0.2);
  cursor: pointer;
  transition: all 0.3s;
  position: relative;
  overflow: hidden;
  
  &::before {
    content: '';
    position: absolute;
    top: 0;
    left: 0;
    right: 0;
    bottom: 0;
    background: linear-gradient(135deg, rgba(64, 158, 255, 0.05) 0%, transparent 100%);
    opacity: 0;
    transition: opacity 0.3s;
  }
  
  &:hover {
    transform: translateY(-4px);
    border-color: rgba(64, 158, 255, 0.4);
    box-shadow: 0 8px 30px rgba(64, 158, 255, 0.2);
    
    &::before {
      opacity: 1;
    }
  }
  
  &.stat-warning {
    border-color: rgba(255, 170, 0, 0.5);
    background: rgba(13, 35, 57, 0.7);
    
    &::before {
      background: linear-gradient(135deg, rgba(255, 170, 0, 0.1) 0%, transparent 100%);
    }
  }
  
  &.stat-danger {
    border-color: rgba(255, 77, 79, 0.6);
    background: rgba(13, 35, 57, 0.7);
    animation: dangerPulse 2s infinite;
    
    &::before {
      background: linear-gradient(135deg, rgba(255, 77, 79, 0.1) 0%, transparent 100%);
    }
  }
  
  .stat-icon {
    font-size: 32px;
    margin-bottom: 12px;
    position: relative;
    z-index: 1;
  }
  
  .stat-content {
    position: relative;
    z-index: 1;
    
    .stat-value {
      font-size: 30px;
      font-weight: 700;
      color: #00ffff;
      margin-bottom: 6px;
      
      .stat-unit {
        font-size: 14px;
        color: rgba(160, 208, 255, 0.8);
        margin-left: 4px;
      }
    }
    
    .stat-label {
      font-size: 14px;
      color: rgba(160, 208, 255, 0.8);
      margin-bottom: 10px;
    }
    
    .stat-trend {
      font-size: 12px;
      padding: 2px 8px;
      border-radius: 10px;
      display: inline-block;
      
      &.positive {
        background: rgba(0, 180, 42, 0.2);
        color: #00b42a;
      }
      
      &.negative {
        background: rgba(255, 77, 79, 0.2);
        color: #ff4d4f;
      }
      
      &.neutral {
        background: rgba(160, 208, 255, 0.2);
        color: #a0d0ff;
      }
    }
  }
  
  .stat-indicator {
    position: absolute;
    top: 10px;
    right: 10px;
    z-index: 1;
    
    .warning-dot {
      width: 10px;
      height: 10px;
      border-radius: 50%;
      background: #ff4d4f;
      
      &.blink {
        animation: blink 1s infinite;
      }
    }
  }
}

@keyframes dangerPulse {
  0%, 100% {
    box-shadow: 0 0 0 0 rgba(255, 77, 79, 0.4);
  }
  50% {
    box-shadow: 0 0 20px 5px rgba(255, 77, 79, 0.2);
  }
}

@keyframes blink {
  0%, 100% {
    opacity: 1;
  }
  50% {
    opacity: 0.3;
  }
}

/* 主内容区域 */
.main-content {
  display: grid;
  grid-template-columns: 68% 32%;
  gap: 20px;
}

.left-column,
.right-column {
  display: flex;
  flex-direction: column;
  gap: 20px;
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

/* 天地图容器 */
.tianditu-map-container {
  width: 100%;
  height: 100%;
  position: relative;
}

.dashboard-tianditu-map {
  width: 100%;
  height: 100%;
  position: absolute;
  top: 0;
  left: 0;
  z-index: 1;
}

/* 地图覆盖层 */
.map-overlay {
  position: absolute;
  top: 20px;
  left: 20px;
  z-index: 10;
  background: rgba(0, 20, 40, 0.8);
  backdrop-filter: blur(10px);
  border-radius: 8px;
  padding: 15px;
  border: 1px solid rgba(0, 150, 255, 0.3);
  min-width: 180px;
}

.overlay-title {
  font-size: 16px;
  font-weight: 600;
  color: #00ffff;
  margin-bottom: 12px;
  text-shadow: 0 0 10px rgba(0, 255, 255, 0.3);
}

.overlay-legend {
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.legend-item {
  display: flex;
  align-items: center;
  gap: 8px;
}

.legend-color {
  width: 12px;
  height: 12px;
  border-radius: 50%;
  border: 1px solid rgba(255, 255, 255, 0.3);
}

.legend-color.air-color {
  background: #00c8ff;
  box-shadow: 0 0 8px rgba(0, 200, 255, 0.5);
}

.legend-color.water-color {
  background: #00ffb4;
  box-shadow: 0 0 8px rgba(0, 255, 180, 0.5);
}

.legend-color.shore-color {
  background: #ffcc00;
  box-shadow: 0 0 8px rgba(255, 204, 0, 0.5);
}

.legend-text {
  font-size: 12px;
  color: #a0d0ff;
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
    
    .carbon-comparison {
      margin-bottom: 16px;
      
      .comparison-title {
        font-size: 13px;
        color: rgba(160, 208, 255, 0.8);
        margin-bottom: 12px;
      }
      
      .comparison-chart {
        display: flex;
        flex-direction: column;
        gap: 10px;
        
        .comparison-bar {
          display: flex;
          align-items: center;
          gap: 10px;
          
          .bar-label {
            font-size: 12px;
            color: rgba(160, 208, 255, 0.8);
            width: 70px;
            white-space: nowrap;
          }
          
          .bar-track {
            flex: 1;
            height: 20px;
            background: rgba(0, 40, 80, 0.6);
            border-radius: 10px;
            overflow: hidden;
            position: relative;
            
            .bar-fill {
              height: 100%;
              border-radius: 10px;
              transition: width 0.5s ease;
              
              &.low { background: linear-gradient(90deg, #00a868, #00ff88); }
              &.medium { background: linear-gradient(90deg, #cc8800, #ffaa00); }
              &.high { background: linear-gradient(90deg, #cc3333, #ff4d4f); }
            }
          }
          
          .bar-value {
            font-size: 12px;
            color: rgba(160, 208, 255, 0.8);
            width: 40px;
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
    cursor: pointer;
    transition: all 0.3s ease;
    
    &:hover {
      background: rgba(0, 60, 120, 0.4);
      transform: translateX(4px);
      box-shadow: 0 4px 12px rgba(0, 0, 0, 0.2);
    }
    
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

/* AI分析详情弹窗 */
.ai-detail-dialog {
  :deep(.el-dialog) {
    background: rgba(0, 30, 60, 0.95);
    border: 1px solid rgba(0, 150, 255, 0.3);
  }
}

.ai-detail-content {
  .ai-overview {
    display: flex;
    align-items: center;
    gap: 16px;
    padding: 16px;
    background: rgba(0, 40, 80, 0.3);
    border-radius: 12px;
    margin-bottom: 20px;
    
    .ai-icon {
      font-size: 48px;
    }
    
    .ai-title {
      flex: 1;
      font-size: 18px;
      font-weight: 600;
      color: #e0f7ff;
    }
    
    .ai-result {
      font-size: 16px;
      font-weight: 600;
      padding: 6px 12px;
      border-radius: 6px;
      
      &.success {
        background: rgba(0, 180, 42, 0.2);
        color: #00b42a;
      }
      
      &.warning {
        background: rgba(255, 170, 0, 0.2);
        color: #ffaa00;
      }
      
      &.danger {
        background: rgba(255, 77, 79, 0.2);
        color: #ff4d4f;
      }
    }
    
    .ai-confidence {
      text-align: right;
      
      .confidence-label {
        font-size: 11px;
        color: rgba(160, 208, 255, 0.6);
      }
      
      .confidence-value {
        font-size: 20px;
        font-weight: 700;
        color: #00ffff;
      }
    }
  }
  
  .ai-detail-section {
    margin-bottom: 16px;
    padding: 16px;
    background: rgba(0, 40, 80, 0.3);
    border-radius: 8px;
    
    .detail-section-title {
      display: flex;
      align-items: center;
      gap: 8px;
      font-size: 14px;
      font-weight: 600;
      color: #e0f7ff;
      margin-bottom: 10px;
      
      .title-icon {
        font-size: 16px;
      }
    }
    
    .detail-content {
      font-size: 13px;
      color: rgba(160, 208, 255, 0.8);
      line-height: 1.6;
      
      &.suggestion {
        color: #00ff88;
        font-weight: 500;
      }
    }
  }
}

/* KPI指标详情弹窗 */
.kpi-detail-dialog {
  :deep(.el-dialog) {
    background: rgba(0, 30, 60, 0.95);
    border: 1px solid rgba(0, 150, 255, 0.3);
  }
}

.kpi-detail-content {
  .kpi-overview-section {
    display: flex;
    align-items: center;
    justify-content: space-between;
    padding: 20px;
    background: rgba(0, 40, 80, 0.3);
    border-radius: 12px;
    margin-bottom: 20px;
    
    .kpi-main-value {
      text-align: center;
      
      .value-number {
        font-size: 48px;
        font-weight: 700;
        color: #00ffff;
      }
      
      .value-unit {
        font-size: 18px;
        color: rgba(160, 208, 255, 0.8);
        margin-left: 8px;
      }
    }
    
    .kpi-trend-info {
      display: flex;
      flex-direction: column;
      align-items: center;
      gap: 8px;
      
      .trend-icon {
        font-size: 32px;
        font-weight: 700;
        
        &.positive { color: #00b42a; }
        &.negative { color: #ff4d4f; }
        &.neutral { color: #a0d0ff; }
      }
      
      .trend-change {
        font-size: 24px;
        font-weight: 600;
        color: #e0f7ff;
      }
      
      .trend-label {
        font-size: 12px;
        color: rgba(160, 208, 255, 0.6);
      }
    }
  }
  
  .kpi-comparison-grid {
    display: grid;
    grid-template-columns: repeat(4, 1fr);
    gap: 16px;
    padding: 16px;
    background: rgba(0, 40, 80, 0.3);
    border-radius: 12px;
    
    .comparison-item {
      text-align: center;
      padding: 12px;
      background: rgba(0, 60, 120, 0.3);
      border-radius: 8px;
      
      .comparison-label {
        font-size: 12px;
        color: rgba(160, 208, 255, 0.7);
        margin-bottom: 8px;
      }
      
      .comparison-value {
        font-size: 20px;
        font-weight: 700;
        color: #00ffff;
        
        &.positive { color: #00b42a; }
        &.negative { color: #ff4d4f; }
      }
    }
  }
  
  .trend-chart-section,
  .comparison-chart-section,
  .detail-list-section {
    padding: 20px;
    background: rgba(0, 40, 80, 0.3);
    border-radius: 12px;
  }
  
  .chart-placeholder {
    display: flex;
    flex-direction: column;
    align-items: center;
    justify-content: center;
    height: 300px;
    background: rgba(0, 60, 120, 0.2);
    border-radius: 8px;
    border: 2px dashed rgba(0, 150, 255, 0.3);
    
    .placeholder-icon {
      font-size: 64px;
      margin-bottom: 16px;
      opacity: 0.5;
    }
    
    .placeholder-text {
      font-size: 18px;
      font-weight: 600;
      color: rgba(160, 208, 255, 0.8);
      margin-bottom: 8px;
    }
    
    .placeholder-desc {
      font-size: 14px;
      color: rgba(160, 208, 255, 0.6);
    }
  }
  
  .region-comparison {
    .comparison-title {
      font-size: 16px;
      font-weight: 600;
      color: #e0f7ff;
      margin-bottom: 20px;
    }
    
    .comparison-bars {
      display: flex;
      flex-direction: column;
      gap: 16px;
      
      .comp-bar-item {
        display: flex;
        align-items: center;
        gap: 12px;
        
        .bar-label {
          font-size: 13px;
          color: rgba(160, 208, 255, 0.8);
          width: 80px;
        }
        
        .bar-track {
          flex: 1;
          height: 24px;
          background: rgba(0, 60, 120, 0.5);
          border-radius: 12px;
          overflow: hidden;
          
          .bar-fill {
            height: 100%;
            background: linear-gradient(90deg, #165dff, #409eff);
            border-radius: 12px;
            transition: width 0.5s ease;
          }
        }
        
        .bar-value {
          font-size: 14px;
          font-weight: 600;
          color: #00ffff;
          width: 80px;
          text-align: right;
        }
      }
    }
  }
  
  .detail-table {
    .table-header {
      display: grid;
      grid-template-columns: 1fr 1fr 1fr 1fr;
      gap: 12px;
      padding: 12px;
      background: rgba(0, 60, 120, 0.5);
      border-radius: 8px;
      margin-bottom: 12px;
      font-weight: 600;
      font-size: 14px;
      color: #e0f7ff;
    }
    
    .table-body {
      display: flex;
      flex-direction: column;
      gap: 8px;
      
      .table-row {
        display: grid;
        grid-template-columns: 1fr 1fr 1fr 1fr;
        gap: 12px;
        padding: 12px;
        background: rgba(0, 40, 80, 0.3);
        border-radius: 8px;
        font-size: 13px;
        color: rgba(160, 208, 255, 0.8);
        transition: all 0.3s ease;
        
        &:hover {
          background: rgba(0, 60, 120, 0.4);
          transform: translateX(4px);
        }
        
        .positive {
          color: #00b42a;
        }
        
        .negative {
          color: #ff4d4f;
        }
        
        .warning {
          color: #ffaa00;
        }
        
        .normal {
          color: #00b42a;
        }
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
  
  .process-progress-section {
    margin-bottom: 20px;
    padding: 16px;
    background: rgba(0, 40, 80, 0.3);
    border-radius: 8px;
    
    .progress-title {
      font-size: 14px;
      color: #e0f7ff;
      margin-bottom: 12px;
      font-weight: 600;
    }
    
    .progress-steps {
      display: flex;
      flex-direction: column;
      gap: 12px;
      
      .progress-step {
        display: flex;
        align-items: flex-start;
        gap: 12px;
        
        .step-marker {
          position: relative;
          width: 32px;
          height: 32px;
          border-radius: 50%;
          display: flex;
          align-items: center;
          justify-content: center;
          font-size: 12px;
          font-weight: 600;
          flex-shrink: 0;
          
          .step-number {
            position: absolute;
            opacity: 0;
          }
          
          .step-icon {
            z-index: 1;
          }
        }
        
        &.completed .step-marker {
          background: rgba(0, 180, 42, 0.2);
          border: 2px solid #00b42a;
          color: #00b42a;
        }
        
        &.processing .step-marker {
          background: rgba(22, 93, 255, 0.2);
          border: 2px solid #165dff;
          color: #165dff;
          animation: pulse 2s infinite;
        }
        
        &.pending .step-marker {
          background: rgba(255, 255, 255, 0.1);
          border: 2px solid rgba(255, 255, 255, 0.2);
          color: rgba(255, 255, 255, 0.4);
        }
        
        .step-content {
          flex: 1;
          padding-top: 4px;
          
          .step-name {
            font-size: 14px;
            color: #e0f7ff;
            margin-bottom: 4px;
          }
          
          .step-time {
            font-size: 12px;
            color: rgba(160, 208, 255, 0.6);
          }
        }
      }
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

/* 地图图例优化 */
.map-legend {
  position: absolute;
  bottom: 10px;
  left: 10px;
  background: rgba(0, 30, 60, 0.95);
  border-radius: 10px;
  padding: 14px;
  border: 1px solid rgba(0, 150, 255, 0.3);
  z-index: 10;
  max-width: 200px;
  
  .legend-title {
    font-size: 13px;
    color: #00ffff;
    margin-bottom: 10px;
    font-weight: 600;
    padding-bottom: 8px;
    border-bottom: 1px solid rgba(0, 150, 255, 0.2);
  }
  
  .legend-section {
    margin-bottom: 10px;
    
    &:last-child {
      margin-bottom: 0;
    }
    
    .legend-subtitle {
      font-size: 11px;
      color: rgba(160, 208, 255, 0.6);
      margin-bottom: 6px;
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
    
    .legend-icon {
      font-size: 12px;
      width: 16px;
      text-align: center;
      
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
      }
      
      &.warning {
        width: 12px;
        height: 12px;
        background: #ffaa00;
        border-radius: 50%;
      }
      
      &.safe {
        width: 12px;
        height: 12px;
        background: #00ff88;
        border-radius: 50%;
      }
    }
    
    .legend-text {
      font-size: 11px;
      color: #a0d0ff;
      flex: 1;
    }
    
    .legend-count {
      font-size: 11px;
      color: #00ffff;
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
  
  .alert-checkbox {
    flex-shrink: 0;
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

.alert-batch-actions {
  display: flex;
  gap: 8px;
  padding: 12px;
  background: rgba(22, 93, 255, 0.1);
  border: 1px solid rgba(22, 93, 255, 0.3);
  border-radius: 8px;
  margin-top: 12px;
  
  :deep(.el-button) {
    padding: 6px 12px;
    font-size: 12px;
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

/* 城市名称标注 */
.city-labels {
  .city-name {
    font-size: 10px;
    pointer-events: none;
  }
}
/* 地图工具栏 - 胶囊式 */
.map-toolbar {
  position: absolute;
  top: 16px;
  right: 16px; 
  display: flex;
  align-items: center;
  gap: 8px;
  pointer-events: none;
  z-index: 1000;
}

.toolbar-left,
.toolbar-right {
  pointer-events: auto;
  display: flex;
  align-items: center;
  gap: 8px;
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
}

.reset-btn:hover, .fullscreen-btn:hover {
  background: rgba(22, 93, 255, 0.1);
  color: #165DFF;
}

.reset-btn svg, .fullscreen-btn svg {
  width: 16px;
  height: 16px;
}

/* 响应式调整 */
@media (max-width: 768px) {
  .map-toolbar {
    top: 10px;
    right: 10px;
    gap: 6px;
  }
  
  .zoom-controls {
    flex-direction: column;
  }
  
  .zoom-level {
    border-left: none;
    border-right: none;
    border-top: 1px solid rgba(148, 163, 184, 0.1);
    border-bottom: 1px solid rgba(148, 163, 184, 0.1);
    padding: 4px 0;
  }
  
  .zoom-btn {
    width: 28px;
    height: 28px;
    font-size: 16px;
  }
  
  .reset-btn, .fullscreen-btn {
    width: 28px;
    height: 28px;
  }
}
</style>