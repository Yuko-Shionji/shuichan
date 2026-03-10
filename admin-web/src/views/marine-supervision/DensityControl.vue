<template>
  <div class="density-control-page">
    <!-- 标题和指标卡片 - 压缩高度 -->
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

    <!-- KPI指标卡片 - 压缩高度 -->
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

    <!-- 一屏展示区域 - 左右两列布局 (85vh高度) -->
    <div class="main-content">
      <!-- 左侧列 - 宽度 50% -->
      <div class="left-column">
        <!-- 热力图 - 高度 57% (留出43%给多源数据融合 + gap) -->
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
            </div>
          </div>
          <div class="card-body map-card-body">
            <div class="map-wrapper">
              <!-- 天地图容器 -->
              <div id="density-tianditu-map" class="tianditu-map-container" style="width: 100%; height: 100%;"></div>
              
              <!-- 原有地图容器 -->
              <div class="density-map">
                <div class="map-overlay">
                  <div class="overlay-item" v-for="point in monitorPoints" :key="point.id" :style="{ left: point.x + '%', top: point.y + '%' }">
                    <div class="point-marker" :class="point.type" @click="showPointDetail(point)">
                      <span class="marker-icon">{{ getPointIcon(point.type) }}</span>
                    </div>
                  </div>
                </div>
              </div>
              
              <!-- 天地图控制工具栏 -->
              <div class="map-toolbar">
                <!-- 缩放控制组 -->
                <div class="toolbar-group zoom-group">
                  <div class="group-label">缩放</div>
                  <div class="btn-cluster">
                    <button class="toolbar-btn zoom-in" @click="zoomIn" title="放大地图">
                      <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                        <line x1="12" y1="5" x2="12" y2="19"></line>
                        <line x1="5" y1="12" x2="19" y2="12"></line>
                      </svg>
                    </button>
                    <div class="divider"></div>
                    <button class="toolbar-btn zoom-out" @click="zoomOut" title="缩小地图">
                      <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                        <line x1="5" y1="12" x2="19" y2="12"></line>
                      </svg>
                    </button>
                  </div>
                </div>

                <!-- 重置按钮 -->
                <div class="toolbar-group reset-group">
                  <div class="group-label">视图</div>
                  <button class="toolbar-btn reset-btn" @click="resetMapView" title="重置视图">
                    <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                      <polyline points="23 4 23 10 17 10"></polyline>
                      <path d="M20.49 15a9 9 0 1 1-2.12-9.36L23 10"></path>
                    </svg>
                    <span class="btn-text">重置</span>
                  </button>
                </div>

                <!-- 图层控制组 -->
                <div class="toolbar-group layer-group">
                  <div class="group-label">图层</div>
                  <div class="btn-cluster">
                    <button 
                      class="toolbar-btn layer-btn" 
                      :class="{ active: showSatelliteLayer }"
                      @click="toggleSatelliteLayer(!showSatelliteLayer)" 
                      :title="showSatelliteLayer ? '隐藏卫星影像' : '显示卫星影像'">
                      <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                        <rect x="3" y="3" width="18" height="18" rx="2" ry="2"></rect>
                        <circle cx="8.5" cy="8.5" r="1.5"></circle>
                        <polyline points="21 15 16 10 5 21"></polyline>
                      </svg>
                    </button>
                    <div class="divider"></div>
                    <button 
                      class="toolbar-btn layer-btn" 
                      :class="{ active: showLabelLayer }"
                      @click="toggleLabelLayer(!showLabelLayer)" 
                      :title="showLabelLayer ? '隐藏地图标注' : '显示地图标注'">
                      <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                        <path d="M21 10c0 7-9 13-9 13s-9-6-9-13a9 9 0 0 1 18 0z"></path>
                        <circle cx="12" cy="10" r="3"></circle>
                      </svg>
                    </button>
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
            </div>
          </div>
        </div>

        <!-- 多源数据融合 - 高度 40% (减去gap后填满) -->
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
          <div class="card-body multi-source-body">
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

      <!-- 右侧列 - 宽度 50% -->
      <div class="right-column">
        <!-- AI密度优化建议 - 高度 30% -->
        <div class="ai-suggestion-card">
          <div class="card-header">
            <div class="header-title">
              <span class="title-icon">🤖</span>
              <h3>AI密度优化建议</h3>
            </div>
            <el-tag type="success" effect="dark" size="small">智能推荐</el-tag>
          </div>
          <div class="card-body ai-suggestion-body">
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

        <!-- 密度超标区域列表 - 高度 30% -->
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
          <div class="card-body overflow-list-body">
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

        <!-- 密度变化趋势图 - 高度 37% (减去两个gap后填满) -->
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
          <div class="card-body trend-chart-body">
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

    <!-- 下拉区域 - 按品种差异化阈值配置 (需要滚动才能看到) -->
    <div class="scrollable-section">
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
    </div>

    <!-- 弹窗部分保持不变 -->
    <el-dialog 
      v-model="showDetailDialog" 
      :title="detailData.title" 
      width="700px"
      class="detail-dialog"
      destroy-on-close>
      <!-- 弹窗内容保持不变 -->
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

    <!-- 设备详情弹窗 -->
    <el-dialog
      v-model="deviceDetailVisible"
      :title="deviceDetailData.title"
      width="500px"
      :before-close="closeDeviceDetail"
    >
      <div class="device-detail-content">
        <div class="device-info-section">
          <h4>设备基本信息</h4>
          <div class="info-grid">
            <div class="info-item">
              <span class="info-label">设备名称：</span>
              <span class="info-value">{{ deviceDetailData.name }}</span>
            </div>
            <div class="info-item">
              <span class="info-label">设备类型：</span>
              <span class="info-value">{{ deviceDetailData.typeText }}</span>
            </div>
            <div class="info-item">
              <span class="info-label">设备状态：</span>
              <el-tag :type="deviceDetailData.status === 'online' ? 'success' : 'danger'">
                {{ deviceDetailData.status === 'online' ? '在线' : '离线' }}
              </el-tag>
            </div>
            <div class="info-item">
              <span class="info-label">位置坐标：</span>
              <span class="info-value">{{ deviceDetailData.position }}</span>
            </div>
          </div>
        </div>

        <div class="monitoring-data-section" v-if="deviceDetailData.monitoringData">
          <h4>监测数据</h4>
          <div class="data-grid">
            <div 
              v-for="item in deviceDetailData.monitoringData" 
              :key="item.label"
              class="data-item"
            >
              <span class="data-label">{{ item.label }}：</span>
              <span class="data-value" :class="item.status">{{ item.value }}</span>
            </div>
          </div>
        </div>

        <div class="operation-section" v-if="deviceDetailData.operations">
          <h4>操作建议</h4>
          <ul class="operation-list">
            <li v-for="(op, index) in deviceDetailData.operations" :key="index">
              {{ op }}
            </li>
          </ul>
        </div>
      </div>

      <template #footer>
        <span class="dialog-footer">
          <el-button @click="closeDeviceDetail">关闭</el-button>
          <el-button type="primary" @click="handleDeviceOperation">
            {{ deviceDetailData.operationText || '执行操作' }}
          </el-button>
        </span>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted, onUnmounted, nextTick } from 'vue'
import { 
  Refresh, Bell, Download, FullScreen, View, MagicStick, Check,
  Plus, Minus, RefreshRight, Picture, MapLocation
} from '@element-plus/icons-vue'
import { ElMessage } from 'element-plus'
import * as echarts from 'echarts'
import { TiandituMap } from '@/router/relitu'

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

// 设备详情弹窗相关
const deviceDetailVisible = ref(false)
const deviceDetailData = ref({
  title: '',
  name: '',
  type: '',
  typeText: '',
  status: 'online',
  position: '',
  monitoringData: [],
  operations: [],
  operationText: ''
})
const trendChartRef = ref(null)
let trendChart = null

const showAirData = ref(true)
const showWaterData = ref(true)
const showShoreData = ref(true)

const tooltipVisible = ref(false)
const tooltipStyle = ref({})
const tooltipData = ref({})

// 天地图实例
let tiandituMap = null

// 天地图配置
let tiandituConfig = {
  containerId: 'density-tianditu-map',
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
      // 生产环境移除调试日志
      // console.log('密度控制天地图API密钥加载成功')
    } else {
      throw new Error('配置文件中未找到天地图API密钥')
    }
  } catch (error) {
    // 生产环境移除调试日志
    // console.error('加载密度控制天地图配置失败:', error)
  }
}

// 卫星影像控制
const showSatelliteLayer = ref(true) // 默认显示卫星影像
const showLabelLayer = ref(true)    // 默认显示标注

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



// 传感器数据（从GeoJSON文件加载）
const monitorPoints = ref([])

// 加载传感器数据
const loadMonitorPoints = async () => {
  try {
    // 生产环境移除调试日志
    // console.log('开始加载传感器数据...')

    // 尝试从GeoJSON文件加载
    const response = await fetch('/data/marine-supervision-geojson/monitor-points.geojson')
    
    if (!response.ok) {
      throw new Error('传感器数据文件不存在')
    }
    
    const geojsonData = await response.json()
    // 生产环境移除调试日志
    // console.log('传感器GeoJSON数据加载成功:', geojsonData)

    // 转换GeoJSON数据为监控点格式
    const points = geojsonData.features.map((feature, index) => {
      const properties = feature.properties
      const coordinates = feature.geometry.coordinates

      // 将经纬度转换为百分比坐标（相对于地图显示区域）
      // 使用广东省的大致范围进行计算
      const minLng = 109.0  // 广东省最西端
      const maxLng = 117.0  // 广东省最东端
      const minLat = 20.0   // 广东省最南端
      const maxLat = 25.5   // 广东省最北端

      // 正确的坐标转换公式
      const x = ((coordinates[0] - minLng) / (maxLng - minLng) * 100)
      const y = ((maxLat - coordinates[1]) / (maxLat - minLat) * 100)

      // 生产环境移除调试日志
      // console.log(`传感器${index + 1}坐标转换:`, {
      //   lng: coordinates[0],
      //   lat: coordinates[1],
      //   x: x,
      //   y: y,
      //   minLng: minLng,
      //   maxLng: maxLng,
      //   minLat: minLat,
      //   maxLat: maxLat
      // })

      return {
        id: index + 1,
        type: properties.type || 'sensor',
        x: Math.max(0, Math.min(100, x)), // 限制在0-100范围内
        y: Math.max(0, Math.min(100, y)), // 限制在0-100范围内
        name: properties.name || `${properties.type || '传感器'}-${index + 1}`,
        lng: coordinates[0],
        lat: coordinates[1],
        properties: properties
      }
    })

    monitorPoints.value = points
    // 生产环境移除调试日志
    // console.log('传感器数据转换完成:', monitorPoints.value)
    
  } catch (error) {
    // 生产环境移除调试日志
    // console.error('加载传感器数据失败:', error)
  }
}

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


// 显示设备详情
const showPointDetail = (point) => {
  // 显示设备详情弹窗
  const detail = getDeviceDetailData(point)
  deviceDetailData.value = detail
  deviceDetailVisible.value = true
}

// 获取设备详情数据
const getDeviceDetailData = (point) => {
  const deviceDetails = {
    drone: {
      title: '无人机监测详情',
      typeText: '无人机',
      monitoringData: [
        { label: '飞行高度', value: '150米', status: 'normal' },
        { label: '飞行速度', value: '25km/h', status: 'normal' },
        { label: '电池电量', value: '78%', status: 'warning' },
        { label: '巡航范围', value: '5km', status: 'normal' },
        { label: '影像质量', value: '高清', status: 'success' },
        { label: '数据更新', value: '实时', status: 'success' }
      ],
      operations: [
        '调整飞行高度至200米进行全景拍摄',
        '检查电池状态，准备返航充电',
        '优化飞行路径，提高监测效率'
      ],
      operationText: '控制无人机'
    },
    ship: {
      title: '无人船监测详情',
      typeText: '无人船',
      monitoringData: [
        { label: '航行速度', value: '8节', status: 'normal' },
        { label: '电池电量', value: '85%', status: 'normal' },
        { label: '水质监测', value: '正常', status: 'success' },
        { label: '水深测量', value: '12.5米', status: 'normal' },
        { label: '水温监测', value: '26.8℃', status: 'normal' },
        { label: '溶解氧', value: '7.2mg/L', status: 'success' }
      ],
      operations: [
        '继续执行水质监测任务',
        '调整航线至重点养殖区域',
        '准备返航进行数据下载'
      ],
      operationText: '控制无人船'
    },
    sensor: {
      title: '监测详情',
      typeText: '环境传感器',
      monitoringData: [
        { label: '水温', value: '27.5℃', status: 'normal' },
        { label: '溶解氧', value: '6.8mg/L', status: 'normal' },
        { label: 'pH值', value: '7.4', status: 'normal' },
        { label: '氨氮含量', value: '0.18mg/L', status: 'normal' },
        { label: '浊度', value: '15NTU', status: 'success' },
        { label: '盐度', value: '28‰', status: 'normal' }
      ],
      operations: [
        '校准传感器精度',
        '检查设备供电状态',
        '下载历史监测数据'
      ],
      operationText: '管理传感器'
    }
  }

  const baseDetail = deviceDetails[point.type] || deviceDetails.sensor
  
  return {
    ...baseDetail,
    name: point.name,
    type: point.type,
    status: 'online',
    position: `经度: ${(113.3 + (point.x - 50) / 100 * 0.5).toFixed(4)}, 纬度: ${(23.1 + (point.y - 50) / 100 * 0.4).toFixed(4)}`
  }
}

// 关闭设备详情弹窗
const closeDeviceDetail = () => {
  deviceDetailVisible.value = false
}

// 处理设备操作
const handleDeviceOperation = () => {
  const operationTexts = {
    drone: '无人机控制指令已发送',
    ship: '无人船控制指令已发送',
    sensor: '传感器管理操作已执行'
  }
  
  ElMessage.success(operationTexts[deviceDetailData.value.type] || '操作执行成功')
  closeDeviceDetail()
}

const switchDensityLayer = async () => {
  try {
    // 清空现有热力图层
    if (tiandituMap) {
      tiandituMap.clearHeatmap()
      tiandituMap.clearFarmMarkers()
    }
    
    // 加载对应的密度图层数据
    await loadDensityHeatmap()

    ElMessage.success(`已切换至${densityLayer.value === 'cage' ? '网箱' : densityLayer.value === 'pond' ? '池塘' : '总养殖'}密度视图`)
  } catch (error) {
    // 生产环境移除调试日志
    // console.error('切换密度图层失败:', error)
    ElMessage.error('切换密度图层失败，请重试')
  }
}

const toggleLayer = (layer) => {
  const layerNames = { air: '空域', water: '水域', shore: '岸线' }
  // 使用对象映射替代 eval，避免安全风险
  const layerStateMap = {
    air: showAirData,
    water: showWaterData,
    shore: showShoreData
  }
  const isVisible = layerStateMap[layer]?.value ?? false
  ElMessage.success(`${layerNames[layer]}数据图层已${isVisible ? '显示' : '隐藏'}`)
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
  nextTick(async () => {
    // 初始化天地图
    await initTiandituMap()
    initTrendChart()
  })
})

// 确保地图容器准备就绪
const ensureMapContainerReady = () => {
  return new Promise((resolve) => {
    const checkContainer = () => {
      const container = document.getElementById('density-tianditu-map')
      if (container && container.offsetWidth > 0 && container.offsetHeight > 0) {
        // 生产环境移除调试日志
        // console.log('密度控制地图容器准备就绪:', container.offsetWidth, 'x', container.offsetHeight)
        resolve()
      } else {
        // 生产环境移除调试日志
        // console.log('等待密度控制地图容器准备...')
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

    // 加载传感器数据
    await loadMonitorPoints()

    // 加载养殖密度热力图数据
    await loadDensityHeatmap()

    // 添加设备标记到地图（确保传感器图标默认显示）
    await addDeviceMarkersToMap()

    // 生产环境移除调试日志
    // console.log('密度控制天地图初始化完成')
  } catch (error) {
    // 生产环境移除调试日志
    // console.error('密度控制天地图初始化失败:', error)
  }
}

// 加载养殖密度热力图
const loadDensityHeatmap = async () => {
  try {
    // 根据当前选择的密度图层加载对应的数据文件
    let dataFile = ''
    let layerName = ''
    
    switch (densityLayer.value) {
      case 'cage':
        dataFile = '/data/marine-supervision-geojson/density-control-heatmap.geojson'
        layerName = '网箱'
        break
      case 'pond':
        dataFile = '/data/marine-supervision-geojson/pond-heatmap.geojson'
        layerName = '池塘'
        break
      case 'total':
        dataFile = '/data/marine-supervision-geojson/all-heatmap.geojson'
        layerName = '总养殖'
        break
      default:
        dataFile = '/data/marine-supervision-geojson/density-control-heatmap.geojson'
        layerName = '网箱'
    }
    
    // 检查数据文件是否存在
    const response = await fetch(dataFile)
    if (!response.ok) {
      throw new Error(`数据文件不存在: ${dataFile}`)
    }
    
    const geojsonData = await response.json()
    
    // 验证JSON数据格式
    if (!geojsonData || !geojsonData.features || !Array.isArray(geojsonData.features)) {
      throw new Error('数据格式错误: 缺少features数组')
    }

    // 将数据传递给天地图实例
    if (tiandituMap && geojsonData.features) {
      tiandituMap.zones = geojsonData.features

      // 添加养殖密度热力图层
      await tiandituMap.addHeatmapLayer(geojsonData.features)

      // 添加养殖区域标记
      await tiandituMap.addFarmMarkers(geojsonData.features)

      // 添加设备标记（无人机、无人船、传感器）
      await addDeviceMarkersToMap()

      // 生产环境移除调试日志
      // console.log(`${layerName}密度热力图数据加载完成`)
    }
  } catch (error) {
    // 生产环境移除调试日志
    // console.error('加载养殖密度热力图数据失败:', error)

    if (error.message.includes('数据文件不存在')) {
      ElMessage.warning(`${densityLayer.value === 'cage' ? '网箱' : densityLayer.value === 'pond' ? '池塘' : '总养殖'}密度数据文件尚未创建，暂时使用网箱密度数据`)
      // 回退到网箱密度数据
      densityLayer.value = 'cage'
      await loadDensityHeatmap()
    } else {
      ElMessage.error(`加载密度数据失败: ${error.message}`)
    }
  }
}

// 添加设备标记到地图
const addDeviceMarkersToMap = async () => {
  if (!tiandituMap) return

  // 将百分比坐标转换为经纬度坐标
  // 使用与loadMonitorPoints相同的范围定义
  const minLng = 109.0  // 广东省最西端
  const maxLng = 117.0  // 广东省最东端
  const minLat = 20.0   // 广东省最南端
  const maxLat = 25.5   // 广东省最北端

  const deviceData = monitorPoints.value.map(point => {
    // 将百分比坐标转换为经纬度（反向转换）
    const lng = minLng + (point.x / 100) * (maxLng - minLng)
    const lat = maxLat - (point.y / 100) * (maxLat - minLat)

    // 将type转换为tianditu.js支持的格式
    let deviceType = 'sensor' // 默认传感器
    if (point.type === 'drone') deviceType = 'air'
    if (point.type === 'ship') deviceType = 'water'
    if (point.type === 'sensor') deviceType = 'shore'

    // 生产环境移除调试日志
    // console.log(`设备标记坐标转换:`, {
    //   name: point.name,
    //   x: point.x,
    //   y: point.y,
    //   lng: lng,
    //   lat: lat
    // })

    return {
      id: point.id,
      lon: lng,
      lat: lat,
      type: deviceType,
      name: point.name,
      status: 'online' // 默认在线状态
    }
  })

  // 调用tianditu.js添加设备标记，并传递点击回调函数
  await tiandituMap.addDeviceMarkers(deviceData, (device) => {
    // 生产环境移除调试日志
    // console.log('天地图设备点击:', device)

    // 显示设备详情弹窗
    const detail = getDeviceDetailData(device.originalData || device)
    deviceDetailData.value = detail
    deviceDetailVisible.value = true

    // 生产环境移除调试日志
    // console.log('天地图设备弹窗状态:', deviceDetailVisible.value)
  })
}

// 切换卫星影像图层
const toggleSatelliteLayer = (show) => {
  if (tiandituMap) {
    tiandituMap.toggleSatelliteLayer(show)
  }
}

// 切换标注图层
const toggleLabelLayer = (show) => {
  if (tiandituMap) {
    tiandituMap.toggleLabelLayer(show)
  }
}

// 放大地图（+）
const zoomIn = () => {
  if (tiandituMap && tiandituMap.map) {
    const currentZoom = tiandituMap.map.getZoom()
    const maxZoom = tiandituMap.map.getMaxZoom ? tiandituMap.map.getMaxZoom() : 18
    if (currentZoom < maxZoom) {
      tiandituMap.map.setZoom(currentZoom + 1)
    } else {
      ElMessage.warning('已放大到最大级别')
    }
  }
}

// 缩小地图（-）
const zoomOut = () => {
  if (tiandituMap && tiandituMap.map) {
    const currentZoom = tiandituMap.map.getZoom()
    const minZoom = tiandituMap.map.getMinZoom ? tiandituMap.map.getMinZoom() : 1
    if (currentZoom > minZoom) {
      tiandituMap.map.setZoom(currentZoom - 1)
    } else {
      ElMessage.warning('已缩小到最小级别')
    }
  }
}

// 重置地图（刷新）
const resetMapView = () => {
  if (tiandituMap && tiandituMap.map) {
    const center = new window.T.LngLat(tiandituConfig.center.lon, tiandituConfig.center.lat)
    tiandituMap.map.centerAndZoom(center, tiandituConfig.zoom)
  }
}

onUnmounted(() => {
  if (timer) clearInterval(timer)
  if (trendChart) trendChart.dispose()
})
</script>

<style scoped>
.density-control-page {
  width: 100%;
  height: 100vh;
  background: rgba(13, 35, 57, 0.85);
  padding: 16px 20px;
  position: relative;
  display: flex;
  flex-direction: column;
  gap: 12px;
  overflow-y: auto;
  box-sizing: border-box;
}

/* 页面头部 - 压缩高度 */
.page-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 12px 16px;
  background: rgba(13, 35, 57, 0.85);
  border: 1px solid rgba(64, 158, 255, 0.3);
  border-radius: 8px;
  flex-shrink: 0;
}

.header-left {
  display: flex;
  align-items: center;
  gap: 24px;
}

.title-group {
  display: flex;
  flex-direction: column;
  gap: 4px;
}

.page-title {
  font-size: 18px;
  font-weight: 600;
  color: #fff;
  margin: 0;
  display: flex;
  align-items: center;
  gap: 8px;
}

.title-icon {
  font-size: 20px;
}

.page-subtitle {
  font-size: 12px;
  color: #8a8a9a;
  margin: 0;
}

.header-stats {
  display: flex;
  align-items: center;
  gap: 16px;
  padding: 8px 16px;
  background: rgba(0, 0, 0, 0.3);
  border-radius: 8px;
  border: 1px solid rgba(255, 255, 255, 0.05);
}

.stat-item {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 2px;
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
  font-size: 10px;
  color: #6a6a7a;
}

.stat-divider {
  width: 1px;
  height: 24px;
  background: rgba(255, 255, 255, 0.1);
}

.header-right {
  display: flex;
  gap: 8px;
}

.action-btn {
  background: rgba(64, 158, 255, 0.1);
  border: 1px solid rgba(64, 158, 255, 0.3);
  color: #409eff;
  border-radius: 6px;
  padding: 8px 14px;
  font-weight: 500;
  font-size: 13px;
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

/* KPI指标卡片 - 压缩高度 */
.kpi-section {
  flex-shrink: 0;
}

.kpi-grid {
  display: grid;
  grid-template-columns: repeat(6, 1fr);
  gap: 12px;
}

.kpi-card {
  position: relative;
  padding: 16px;
  background: linear-gradient(135deg, rgba(26, 31, 46, 0.8) 0%, rgba(13, 17, 23, 0.9) 100%);
  border-radius: 10px;
  border: 1px solid rgba(255, 255, 255, 0.05);
  overflow: hidden;
  transition: all 0.3s ease;
  display: flex;
  flex-direction: column;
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
  width: 32px;
  height: 32px;
  margin-bottom: 8px;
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
  margin-bottom: 6px;
}

.kpi-value {
  font-size: 24px;
  font-weight: 700;
  color: #fff;
  line-height: 1.2;
}

.kpi-label {
  font-size: 11px;
  color: #8a8a9a;
  margin-top: 2px;
}

.kpi-trend {
  display: flex;
  align-items: center;
  gap: 4px;
  font-size: 11px;
  padding: 3px 6px;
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

/* 主体内容 - 左右两列布局 (85vh高度) */
.main-content {
  display: flex;
  gap: 12px;
  height: 85vh;
  min-height: 0;
  overflow: hidden;
  flex-shrink: 0;
}

/* 左侧列 - 宽度 50% */
.left-column {
  width: 50%;
  display: flex;
  flex-direction: column;
  gap: 12px;
  height: 100%;
  min-height: 0;
  overflow: hidden;
}

/* 右侧列 - 宽度 50% */
.right-column {
  width: 50%;
  display: flex;
  flex-direction: column;
  gap: 12px;
  height: 100%;
  min-height: 0;
  overflow: hidden;
}

/* 热力图卡片 - 高度 40% */
.map-card {
  height: 40%;
  background: rgba(13, 35, 57, 0.85);
  border-radius: 8px;
  border: 1px solid rgba(64, 158, 255, 0.3);
  overflow: hidden;
  display: flex;
  flex-direction: column;
}

.map-card-body {
  flex: 1;
  padding: 12px;
  min-height: 0;
}

.map-wrapper {
  position: relative;
  width: 100%;
  height: 100%;
  min-height: 150px;
  background: linear-gradient(135deg, #0d1117 0%, #161b22 100%);
  border-radius: 8px;
  overflow: hidden;
}

/* 多源数据融合卡片 - 高度 30% */
.multi-source-card {
  height: 30%;
  background: rgba(13, 35, 57, 0.85);
  border-radius: 8px;
  border: 1px solid rgba(64, 158, 255, 0.3);
  overflow: hidden;
  display: flex;
  flex-direction: column;
}

.multi-source-body {
  flex: 1;
  overflow-y: auto;
  padding: 12px;
}

.multi-source-body::-webkit-scrollbar {
  width: 4px;
}

.multi-source-body::-webkit-scrollbar-track {
  background: rgba(0, 0, 0, 0.2);
  border-radius: 2px;
}

.multi-source-body::-webkit-scrollbar-thumb {
  background: rgba(64, 158, 255, 0.3);
  border-radius: 2px;
}

/* AI优化建议卡片 - 高度 30% */
.ai-suggestion-card {
  height: 30%;
  background: rgba(13, 35, 57, 0.85);
  border-radius: 8px;
  border: 1px solid rgba(103, 194, 58, 0.3);
  overflow: hidden;
  display: flex;
  flex-direction: column;
}

.ai-suggestion-body {
  flex: 1;
  padding: 12px;
  min-height: 0;
  overflow-y: auto;
}

.ai-suggestion-body::-webkit-scrollbar {
  width: 4px;
}

.ai-suggestion-body::-webkit-scrollbar-track {
  background: rgba(0, 0, 0, 0.2);
  border-radius: 2px;
}

.ai-suggestion-body::-webkit-scrollbar-thumb {
  background: rgba(103, 194, 58, 0.3);
  border-radius: 2px;
}

/* 密度超标区域列表卡片 - 高度 30% */
.overflow-list-card {
  height: 30%;
  background: rgba(13, 35, 57, 0.85);
  border-radius: 8px;
  border: 1px solid rgba(64, 158, 255, 0.3);
  overflow: hidden;
  display: flex;
  flex-direction: column;
}

.overflow-list-body {
  flex: 1;
  padding: 12px;
  min-height: 0;
  overflow-y: auto;
}

.overflow-list-body::-webkit-scrollbar {
  width: 6px;
}

.overflow-list-body::-webkit-scrollbar-track {
  background: rgba(0, 0, 0, 0.2);
  border-radius: 3px;
}

.overflow-list-body::-webkit-scrollbar-thumb {
  background: rgba(64, 158, 255, 0.3);
  border-radius: 3px;
}

/* 密度变化趋势图卡片 - 高度 40% */
.trend-chart-card {
  height: 40%;
  background: rgba(13, 35, 57, 0.85);
  border-radius: 8px;
  border: 1px solid rgba(64, 158, 255, 0.3);
  overflow: hidden;
  display: flex;
  flex-direction: column;
}

.trend-chart-body {
  flex: 1;
  padding: 12px;
  min-height: 0;
  display: flex;
  flex-direction: column;
}

.trend-chart {
  flex: 1;
  min-height: 100px;
  width: 100%;
}

/* 下拉区域 - 需要滚动才能看到 (放在一屏下面) */
.scrollable-section {
  margin-top: 12px;
  display: flex;
  flex-direction: column;
  gap: 12px;
  flex-shrink: 0;
}

/* 阈值配置卡片 */
.threshold-config-section {
  background: linear-gradient(135deg, rgba(26, 31, 46, 0.9) 0%, rgba(13, 17, 23, 0.95) 100%);
  border-radius: 12px;
  border: 1px solid rgba(64, 158, 255, 0.15);
  padding: 16px;
}

.config-grid {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 12px;
}

/* 通用卡片头部样式 */
.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 10px 14px;
  background: rgba(0, 0, 0, 0.2);
  border-bottom: 1px solid rgba(255, 255, 255, 0.05);
  flex-shrink: 0;
}

.header-title {
  display: flex;
  align-items: center;
  gap: 8px;
}

.header-title h3 {
  font-size: 14px;
  font-weight: 600;
  color: #fff;
  margin: 0;
}

/* 以下为原有样式，全部保留 */
.map-controls {
  display: flex;
  gap: 10px;
  align-items: center;
}

.tianditu-map-container {
  width: 100%;
  height: 100%;
  position: absolute;
  top: 0;
  left: 0;
  z-index: 1;
}

.density-map {
  position: absolute;
  top: 0;
  left: 0;
  width: 100%;
  height: 100%;
  z-index: 2;
  pointer-events: none;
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
  transform: translate(-50%, -50%);
  z-index: 3;
}

.point-marker {
  width: 40px;
  height: 40px;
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
  font-size: 24px;
}

.map-toolbar {
  position: absolute;
  top: 12px;
  right: 12px;
  display: flex;
  flex-direction: column;
  gap: 10px;
  z-index: 10;
}

.toolbar-group {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 4px;
}

.group-label {
  font-size: 9px;
  color: rgba(255, 255, 255, 0.5);
  text-transform: uppercase;
  letter-spacing: 0.5px;
  font-weight: 500;
}

.btn-cluster {
  display: flex;
  flex-direction: column;
  background: rgba(13, 35, 57, 0.95);
  border-radius: 10px;
  border: 1px solid rgba(64, 158, 255, 0.3);
  overflow: hidden;
  box-shadow: 0 4px 15px rgba(0, 0, 0, 0.4);
  backdrop-filter: blur(8px);
}

.divider {
  height: 1px;
  background: linear-gradient(90deg, transparent, rgba(64, 158, 255, 0.3), transparent);
  margin: 0 6px;
}

.toolbar-btn {
  width: 36px;
  height: 36px;
  display: flex;
  align-items: center;
  justify-content: center;
  background: transparent;
  border: none;
  color: rgba(255, 255, 255, 0.8);
  cursor: pointer;
  transition: all 0.25s ease;
}

.toolbar-btn svg {
  width: 16px;
  height: 16px;
}

.toolbar-btn:hover {
  background: rgba(64, 158, 255, 0.15);
  color: #409eff;
}

.reset-group .toolbar-btn {
  width: auto;
  min-width: 36px;
  padding: 0 10px;
  gap: 4px;
  border-radius: 8px;
  background: rgba(64, 158, 255, 0.1);
}

.btn-text {
  font-size: 10px;
  font-weight: 500;
}

.layer-btn.active {
  background: rgba(64, 158, 255, 0.25);
  color: #409eff;
}

.map-legend {
  position: absolute;
  bottom: 12px;
  left: 12px;
  background: rgba(0, 0, 0, 0.8);
  padding: 10px 12px;
  border-radius: 6px;
  border: 1px solid rgba(255, 255, 255, 0.1);
  z-index: 10;
}

.legend-title {
  font-size: 11px;
  color: #8a8a9a;
  margin-bottom: 6px;
}

.legend-bar {
  display: flex;
  height: 6px;
  border-radius: 3px;
  overflow: hidden;
  margin-bottom: 4px;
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
  font-size: 9px;
  color: #6a6a7a;
}

.suggestion-list {
  display: flex;
  flex-direction: column;
  gap: 10px;
}

.suggestion-item {
  padding: 14px;
  background: rgba(0, 0, 0, 0.2);
  border-radius: 8px;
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
  gap: 8px;
  margin-bottom: 8px;
}

.priority-badge {
  padding: 2px 6px;
  border-radius: 4px;
  font-size: 10px;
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
  font-size: 11px;
  color: #8a8a9a;
}

.suggestion-title {
  font-size: 13px;
  font-weight: 600;
  color: #fff;
  margin-bottom: 4px;
}

.suggestion-desc {
  font-size: 11px;
  color: #8a8a9a;
  line-height: 1.5;
  margin-bottom: 6px;
}

.suggestion-target {
  display: flex;
  align-items: center;
  gap: 4px;
  font-size: 11px;
}

.target-label {
  color: #6a6a7a;
}

.target-value {
  color: #409eff;
}

.suggestion-actions {
  display: flex;
  gap: 6px;
  margin-top: 10px;
}

.overflow-list {
  display: flex;
  flex-direction: column;
  gap: 10px;
}

.overflow-item {
  position: relative;
  background: rgba(0, 0, 0, 0.2);
  border-radius: 8px;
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
  padding: 12px 12px 12px 15px;
}

.item-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 8px;
}

.area-name {
  font-size: 13px;
  font-weight: 600;
  color: #fff;
}

.density-progress {
  margin-bottom: 8px;
}

.progress-header {
  display: flex;
  justify-content: space-between;
  margin-bottom: 4px;
  font-size: 10px;
}

.current-density {
  color: #fff;
}

.limit-density {
  color: #8a8a9a;
}

.progress-bar {
  position: relative;
  height: 6px;
  background: rgba(255, 255, 255, 0.1);
  border-radius: 3px;
  overflow: visible;
}

.progress-fill {
  height: 100%;
  border-radius: 3px;
  transition: width 0.5s ease;
}

.progress-fill.danger { background: linear-gradient(90deg, #f56c6c, #c45656); }
.progress-fill.warning { background: linear-gradient(90deg, #e6a23c, #cf9236); }
.progress-fill.normal { background: linear-gradient(90deg, #67c23a, #529b2e); }

.progress-limit {
  position: absolute;
  top: -2px;
  bottom: -2px;
  width: 2px;
  background: #fff;
  transform: translateX(-50%);
}

.progress-info {
  display: flex;
  justify-content: space-between;
  margin-top: 4px;
  font-size: 10px;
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
  gap: 12px;
  margin-bottom: 8px;
}

.meta-item {
  font-size: 11px;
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
  gap: 6px;
}

.chart-controls {
  display: flex;
  gap: 6px;
}

.chart-legend {
  display: flex;
  justify-content: center;
  gap: 20px;
  margin-top: 8px;
  flex-shrink: 0;
}

.legend-item {
  display: flex;
  align-items: center;
  gap: 4px;
  font-size: 11px;
  color: #8a8a9a;
}

.legend-line {
  width: 16px;
  height: 2px;
}

.legend-line.current { background: #409eff; }
.legend-line.optimal { background: #67c23a; }
.legend-line.limit { background: #f56c6c; }

.multi-source-grid {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.source-section {
  padding: 10px;
  background: rgba(0, 0, 0, 0.2);
  border-radius: 6px;
  border-left: 3px solid;
}

.source-section.air { border-left-color: #409eff; }
.source-section.water { border-left-color: #67c23a; }
.source-section.shore { border-left-color: #e6a23c; }

.section-header {
  display: flex;
  align-items: center;
  gap: 6px;
  margin-bottom: 8px;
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
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 6px;
}

.source-item {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 5px 8px;
  background: rgba(255, 255, 255, 0.03);
  border-radius: 4px;
}

.item-label {
  font-size: 11px;
  color: #8a8a9a;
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
  gap: 12px;
}

.layer-switches :deep(.el-checkbox__label) {
  color: #8a8a9a;
  font-size: 12px;
}

.config-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 16px;
}

.species-config {
  padding: 14px;
  background: rgba(0, 0, 0, 0.2);
  border-radius: 8px;
  border: 1px solid rgba(255, 255, 255, 0.05);
}

.species-header {
  display: flex;
  align-items: center;
  gap: 6px;
  margin-bottom: 12px;
}

.species-icon {
  font-size: 22px;
}

.species-name {
  font-size: 14px;
  font-weight: 600;
  color: #fff;
}

.threshold-inputs {
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.input-group {
  display: flex;
  flex-direction: column;
  gap: 2px;
}

.input-group label {
  font-size: 10px;
  color: #8a8a9a;
}

.record-count {
  font-size: 11px;
  color: #8a8a9a;
  padding: 2px 6px;
  background: rgba(0, 0, 0, 0.2);
  border-radius: 4px;
  margin-left: 6px;
}

.filter-controls {
  display: flex;
  gap: 6px;
}

.cell-tooltip {
  position: fixed;
  background: rgba(0, 0, 0, 0.9);
  padding: 10px 12px;
  border-radius: 6px;
  border: 1px solid rgba(64, 158, 255, 0.3);
  z-index: 9999;
  pointer-events: none;
  max-width: 200px;
}

.tooltip-title {
  font-size: 13px;
  font-weight: 600;
  color: #fff;
  margin-bottom: 6px;
}

.tooltip-row {
  display: flex;
  justify-content: space-between;
  gap: 15px;
  margin-bottom: 2px;
  font-size: 11px;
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
  font-size: 9px;
  color: #6a6a7a;
  margin-top: 4px;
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
  margin-bottom: 16px;
}

.section-title {
  font-size: 14px;
  font-weight: 600;
  color: #409eff;
  margin-bottom: 10px;
  padding-bottom: 6px;
  border-bottom: 1px solid rgba(64, 158, 255, 0.2);
}

.info-grid {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 10px;
}

.info-item {
  display: flex;
  justify-content: space-between;
  padding: 8px 10px;
  background: rgba(0, 0, 0, 0.2);
  border-radius: 4px;
}

.info-label {
  color: #8a8a9a;
  font-size: 12px;
}

.info-value {
  font-weight: 600;
  color: #fff;
  font-size: 12px;
}

.info-value.danger { color: #f56c6c; }
.info-value.warning { color: #e6a23c; }
.info-value.success { color: #67c23a; }

.env-data {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 8px;
}

.env-item {
  display: flex;
  flex-direction: column;
  align-items: center;
  padding: 10px;
  background: rgba(0, 0, 0, 0.2);
  border-radius: 6px;
}

.env-label {
  font-size: 11px;
  color: #8a8a9a;
  margin-bottom: 4px;
}

.env-value {
  font-size: 14px;
  font-weight: 600;
  color: #fff;
}

.env-value.success { color: #67c23a; }
.env-value.warning { color: #e6a23c; }
.env-value.danger { color: #f56c6c; }

.ai-advice {
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.advice-item {
  display: flex;
  align-items: flex-start;
  gap: 8px;
  padding: 10px;
  background: rgba(64, 158, 255, 0.1);
  border-radius: 6px;
  border-left: 3px solid #409eff;
}

.advice-number {
  width: 20px;
  height: 20px;
  display: flex;
  align-items: center;
  justify-content: center;
  background: #409eff;
  color: #fff;
  border-radius: 50%;
  font-size: 11px;
  font-weight: 600;
  flex-shrink: 0;
}

.advice-text {
  font-size: 12px;
  color: #fff;
  line-height: 1.5;
}

.device-detail-content {
  color: #fff;
}

.device-info-section,
.monitoring-data-section,
.operation-section {
  margin-bottom: 16px;
}

.device-info-section h4,
.monitoring-data-section h4,
.operation-section h4 {
  font-size: 14px;
  font-weight: 600;
  color: #409eff;
  margin: 0 0 10px 0;
  padding-bottom: 6px;
  border-bottom: 1px solid rgba(64, 158, 255, 0.2);
}

.data-grid {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 8px;
}

.data-item {
  display: flex;
  justify-content: space-between;
  padding: 8px 10px;
  background: rgba(0, 0, 0, 0.2);
  border-radius: 4px;
}

.data-label {
  color: #8a8a9a;
  font-size: 12px;
}

.data-value {
  font-weight: 600;
  font-size: 12px;
}

.data-value.success { color: #67c23a; }
.data-value.warning { color: #e6a23c; }
.data-value.danger { color: #f56c6c; }

.operation-list {
  margin: 0;
  padding-left: 20px;
  color: #fff;
}

.operation-list li {
  margin-bottom: 4px;
  font-size: 12px;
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
    flex-direction: column;
    overflow-y: auto;
  }
  
  .left-column,
  .right-column {
    width: 100%;
  }
  
  .map-card,
  .multi-source-card,
  .ai-suggestion-card,
  .overflow-list-card,
  .trend-chart-card {
    height: auto;
    min-height: 250px;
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