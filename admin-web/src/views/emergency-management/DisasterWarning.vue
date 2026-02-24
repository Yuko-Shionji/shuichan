<template>
  <div class="page-container disaster-warning-page">
    <div class="page-header">
      <div class="header-content">
        <h1 class="page-title">海洋灾害预警</h1>
        <p class="page-subtitle">空-水-岸协同感知 · 立体监测 · 闭环预警 · 智能响应</p>
      </div>
      <div class="header-actions">
        <el-button type="danger" :icon="Warning" @click="issueWarning">发布预警</el-button>
        <el-button type="primary" :icon="Download" @click="batchExport">批量导出</el-button>
        <el-button type="success" :icon="Connection" @click="linkToBreeding">联动养殖</el-button>
        <el-button type="warning" :icon="Setting" @click="showSettingsDialog = true">预警设置</el-button>
        <el-button :icon="Refresh" @click="refreshData" :loading="loading">刷新</el-button>
      </div>
    </div>

    <div class="stats-grid">
      <div class="stat-item warning-stat" @click="drillDown('warning')">
        <div class="stat-icon">🌪️</div>
        <div class="stat-value">{{ currentWarnings }}</div>
        <div class="stat-label">当前预警数</div>
        <div class="stat-trend" :class="warningTrend > 0 ? 'danger' : 'positive'">
          {{ warningTrend > 0 ? '+' : '' }}{{ warningTrend }}
        </div>
        <div class="stat-drill">点击下钻分析</div>
      </div>
      <div class="stat-item level-stat" @click="drillDown('level')">
        <div class="stat-icon">🔴</div>
        <div class="stat-value">{{ highestLevel }}</div>
        <div class="stat-label">最高预警等级</div>
        <div class="stat-trend neutral">↑一级</div>
        <div class="stat-drill">查看详情</div>
      </div>
      <div class="stat-item facility-stat" @click="drillDown('facility')">
        <div class="stat-icon">🏭</div>
        <div class="stat-value">{{ affectedFacilities }}</div>
        <div class="stat-label">受影响设施</div>
        <div class="stat-trend warning">+{{ facilityTrend }}</div>
        <div class="stat-drill">点击查看设施</div>
      </div>
      <div class="stat-item response-stat" @click="drillDown('response')">
        <div class="stat-icon">✅</div>
        <div class="stat-value">{{ responseRate }}%</div>
        <div class="stat-label">响应完成率</div>
        <div class="stat-trend positive">+{{ responseTrend }}%</div>
        <div class="stat-drill">点击查看未响应</div>
      </div>
      <div class="stat-item source-stat" @click="drillDown('source')">
        <div class="stat-icon">🛰️</div>
        <div class="stat-value">{{ dataSourceCount }}</div>
        <div class="stat-label">数据源接入</div>
        <div class="stat-trend positive">全部在线</div>
        <div class="stat-drill">空-水-岸感知</div>
      </div>
      <div class="stat-item time-stat" @click="drillDown('time')">
        <div class="stat-icon">⏱️</div>
        <div class="stat-value">{{ avgResponseTime }}分钟</div>
        <div class="stat-label">平均响应时间</div>
        <div class="stat-trend positive">-{{ timeTrend }}分钟</div>
        <div class="stat-drill">效率分析</div>
      </div>
    </div>

    <div class="main-content-grid">
      <div class="left-section">
        <div class="tech-card map-card">
          <div class="card-header">
            <h3>🗺️ 空水岸协同感知图</h3>
            <div class="card-actions">
              <el-select v-model="mapLayer" size="small" style="width: 120px;" @change="updateMap">
                <el-option label="综合风险" value="composite" />
                <el-option label="台风风险" value="typhoon" />
                <el-option label="赤潮风险" value="redtide" />
                <el-option label="风暴潮" value="storm" />
              </el-select>
              <el-select v-model="mapSource" size="small" style="width: 120px;" @change="updateMap">
                <el-option label="全部来源" value="all" />
                <el-option label="空基感知" value="air" />
                <el-option label="水体感知" value="water" />
                <el-option label="岸基感知" value="shore" />
              </el-select>
              <el-button size="small" type="primary" :icon="View" @click="viewFullMap">全屏查看</el-button>
            </div>
          </div>
          <div class="card-body">
            <div class="disaster-map-container">
              <div class="map-header">
                <div class="map-title">海域灾害风险实时分布</div>
                <div class="map-time">更新: {{ currentTime }}</div>
              </div>
              <div class="source-indicators">
                <div class="source-item air" :class="{ active: mapSource === 'air' || mapSource === 'all' }">
                  <span class="source-icon">🛰️</span>
                  <span class="source-name">空基(卫星/无人机)</span>
                  <span class="source-count">{{ airSourceCount }}个监测点</span>
                </div>
                <div class="source-item water" :class="{ active: mapSource === 'water' || mapSource === 'all' }">
                  <span class="source-icon">🚢</span>
                  <span class="source-name">水体(浮标/无人船)</span>
                  <span class="source-count">{{ waterSourceCount }}个监测点</span>
                </div>
                <div class="source-item shore" :class="{ active: mapSource === 'shore' || mapSource === 'all' }">
                  <span class="source-icon">📡</span>
                  <span class="source-name">岸基(监测站)</span>
                  <span class="source-count">{{ shoreSourceCount }}个监测点</span>
                </div>
              </div>
              <div class="risk-map">
                <div v-for="risk in filteredRiskAreas" :key="risk.id"
                     class="risk-area"
                     :style="{
                       left: risk.x + '%',
                       top: risk.y + '%',
                       width: risk.size + 'px',
                       height: risk.size + 'px'
                     }"
                     :class="[getRiskClass(risk.level), 'source-' + risk.source]"
                     @click="filterByRisk(risk)">
                  <div class="area-marker">
                    <span class="marker-icon">{{ getTypeIcon(risk.type) }}</span>
                  </div>
                  <div class="area-tooltip">
                    <div class="tooltip-header">
                      <span class="tooltip-type">{{ risk.type }}预警</span>
                      <span class="tooltip-level" :class="risk.level">{{ getLevelText(risk.level) }}</span>
                    </div>
                    <div class="tooltip-body">
                      <div class="tooltip-row">
                        <span class="tooltip-label">影响区域:</span>
                        <span class="tooltip-value">{{ risk.area }}</span>
                      </div>
                      <div class="tooltip-row">
                        <span class="tooltip-label">数据来源:</span>
                        <span class="tooltip-value source-tag" :class="risk.source">{{ getSourceText(risk.source) }}</span>
                      </div>
                      <div class="tooltip-row">
                        <span class="tooltip-label">预计时间:</span>
                        <span class="tooltip-value">{{ risk.time }}</span>
                      </div>
                      <div class="tooltip-row">
                        <span class="tooltip-label">受影响设施:</span>
                        <span class="tooltip-value">{{ risk.facilityCount }}个</span>
                      </div>
                    </div>
                  </div>
                </div>
                <div class="map-grid-overlay"></div>
              </div>
              <div class="map-legend">
                <div class="legend-section">
                  <div class="legend-title">风险等级</div>
                  <div class="legend-items">
                    <div class="legend-item"><span class="legend-color level-red"></span><span>红色(特别严重)</span></div>
                    <div class="legend-item"><span class="legend-color level-orange"></span><span>橙色(严重)</span></div>
                    <div class="legend-item"><span class="legend-color level-yellow"></span><span>黄色(较重)</span></div>
                    <div class="legend-item"><span class="legend-color level-blue"></span><span>蓝色(一般)</span></div>
                  </div>
                </div>
                <div class="legend-section">
                  <div class="legend-title">数据来源</div>
                  <div class="legend-items">
                    <div class="legend-item"><span class="legend-source air"></span><span>空基感知</span></div>
                    <div class="legend-item"><span class="legend-source water"></span><span>水体感知</span></div>
                    <div class="legend-item"><span class="legend-source shore"></span><span>岸基感知</span></div>
                  </div>
                </div>
              </div>
            </div>
          </div>
        </div>

        <div class="tech-card warning-list-card">
          <div class="card-header">
            <h3>📋 预警闭环管理列表</h3>
            <div class="card-actions">
              <el-checkbox v-model="showUnprocessedOnly" @change="filterWarnings">仅显示未处置</el-checkbox>
              <el-input v-model="warningSearch" placeholder="搜索预警..." size="small" style="width: 140px;" clearable>
                <template #prefix><el-icon><Search /></el-icon></template>
              </el-input>
              <el-select v-model="warningLevel" size="small" style="width: 100px;" @change="filterWarnings">
                <el-option label="全部等级" value="all" />
                <el-option label="红色" value="red" />
                <el-option label="橙色" value="orange" />
                <el-option label="黄色" value="yellow" />
                <el-option label="蓝色" value="blue" />
              </el-select>
              <el-select v-model="warningSource" size="small" style="width: 100px;" @change="filterWarnings">
                <el-option label="全部来源" value="all" />
                <el-option label="空基" value="air" />
                <el-option label="水体" value="water" />
                <el-option label="岸基" value="shore" />
              </el-select>
            </div>
          </div>
          <div class="card-body">
            <div class="batch-actions" v-if="selectedWarnings.length > 0">
              <span class="selected-count">已选择 {{ selectedWarnings.length }} 条预警</span>
              <el-button size="small" type="primary" @click="batchDispatch">批量派单</el-button>
              <el-button size="small" type="success" @click="batchSchedule">批量调度</el-button>
              <el-button size="small" type="warning" @click="batchExport">批量导出</el-button>
              <el-button size="small" type="info" @click="batchArchive">批量归档</el-button>
            </div>
            
            <div class="process-flow">
              <div class="flow-step" :class="{ active: processStep === 'publish' }">
                <span class="step-icon">📢</span>
                <span class="step-name">发布</span>
              </div>
              <div class="flow-arrow">→</div>
              <div class="flow-step" :class="{ active: processStep === 'dispatch' }">
                <span class="step-icon">📋</span>
                <span class="step-name">派单</span>
              </div>
              <div class="flow-arrow">→</div>
              <div class="flow-step" :class="{ active: processStep === 'schedule' }">
                <span class="step-icon">🚁</span>
                <span class="step-name">调度</span>
              </div>
              <div class="flow-arrow">→</div>
              <div class="flow-step" :class="{ active: processStep === 'handle' }">
                <span class="step-icon">🔧</span>
                <span class="step-name">处置</span>
              </div>
              <div class="flow-arrow">→</div>
              <div class="flow-step" :class="{ active: processStep === 'archive' }">
                <span class="step-icon">📁</span>
                <span class="step-name">归档</span>
              </div>
            </div>

            <el-table :data="filteredWarnings" style="width: 100%" @selection-change="handleSelectionChange" v-loading="loading">
              <el-table-column type="selection" width="50" />
              <el-table-column prop="title" label="预警信息" width="200">
                <template #default="scope">
                  <div class="warning-info">
                    <div class="warning-title">{{ scope.row.title }}</div>
                    <div class="warning-type">
                      <el-tag :type="getTypeTag(scope.row.type)" size="small">{{ scope.row.type }}</el-tag>
                      <span class="level-badge" :class="scope.row.level">{{ getLevelText(scope.row.level) }}</span>
                    </div>
                  </div>
                </template>
              </el-table-column>
              <el-table-column prop="source" label="数据来源" width="120">
                <template #default="scope">
                  <div class="source-display" :class="scope.row.source">
                    <span class="source-icon">{{ getSourceIcon(scope.row.source) }}</span>
                    <span class="source-text">{{ getSourceText(scope.row.source) }}</span>
                  </div>
                </template>
              </el-table-column>
              <el-table-column prop="area" label="影响区域" width="130">
                <template #default="scope">
                  <div class="area-info">
                    <div class="area-name">{{ scope.row.area }}</div>
                    <div class="facility-count">{{ scope.row.facilityCount }}个设施</div>
                  </div>
                </template>
              </el-table-column>
              <el-table-column prop="time" label="时间" width="140">
                <template #default="scope">
                  <div class="time-info">
                    <div class="time-start">开始: {{ scope.row.startTime }}</div>
                    <div class="time-end">结束: {{ scope.row.endTime }}</div>
                  </div>
                </template>
              </el-table-column>
              <el-table-column prop="process" label="处置进度" width="150">
                <template #default="scope">
                  <div class="process-display">
                    <div class="process-steps">
                      <span class="step" :class="{ done: scope.row.process.publish }">发布</span>
                      <span class="step-arrow">→</span>
                      <span class="step" :class="{ done: scope.row.process.dispatch, current: scope.row.currentStep === 'dispatch' }">派单</span>
                      <span class="step-arrow">→</span>
                      <span class="step" :class="{ done: scope.row.process.schedule, current: scope.row.currentStep === 'schedule' }">调度</span>
                      <span class="step-arrow">→</span>
                      <span class="step" :class="{ done: scope.row.process.handle, current: scope.row.currentStep === 'handle' }">处置</span>
                      <span class="step-arrow">→</span>
                      <span class="step" :class="{ done: scope.row.process.archive }">归档</span>
                    </div>
                    <div class="process-percent">{{ scope.row.processPercent }}%</div>
                  </div>
                </template>
              </el-table-column>
              <el-table-column prop="status" label="状态" width="90">
                <template #default="scope">
                  <el-tag :type="getStatusType(scope.row.status)" size="small" effect="dark">
                    {{ scope.row.status }}
                  </el-tag>
                </template>
              </el-table-column>
              <el-table-column label="操作" width="200" fixed="right">
                <template #default="scope">
                  <div class="action-buttons">
                    <el-button size="small" @click="viewDetail(scope.row)">详情</el-button>
                    <el-button size="small" type="primary" @click="doDispatch(scope.row)" v-if="scope.row.canDispatch">派单</el-button>
                    <el-button size="small" type="warning" @click="doSchedule(scope.row)" v-if="scope.row.canSchedule">调度</el-button>
                    <el-button size="small" type="success" @click="doHandle(scope.row)" v-if="scope.row.canHandle">处置</el-button>
                    <el-button size="small" type="info" @click="doArchive(scope.row)" v-if="scope.row.canArchive">归档</el-button>
                  </div>
                </template>
              </el-table-column>
            </el-table>

            <div class="pagination-wrapper">
              <el-pagination
                v-model:current-page="currentPage"
                v-model:page-size="pageSize"
                :page-sizes="[10, 20, 50, 100]"
                :total="totalWarnings"
                layout="total, sizes, prev, pager, next, jumper"
              />
            </div>
          </div>
        </div>
      </div>

      <div class="right-section">
        <div class="tech-card chart-card">
          <div class="card-header">
            <h3>📊 灾害影响分析</h3>
            <div class="card-actions">
              <el-radio-group v-model="chartType" size="small">
                <el-radio-button label="impact">影响分析</el-radio-button>
                <el-radio-button label="trend">趋势对比</el-radio-button>
              </el-radio-group>
            </div>
          </div>
          <div class="card-body">
            <div ref="impactChartRef" class="impact-chart"></div>
            <div class="chart-summary">
              <div class="summary-item">
                <span class="summary-label">本月受影响设施</span>
                <span class="summary-value">{{ monthlyAffectedFacilities }}个</span>
                <span class="summary-trend positive">↓{{ facilityDecrease }}%</span>
              </div>
              <div class="summary-item">
                <span class="summary-label">预估养殖损失</span>
                <span class="summary-value">{{ estimatedLoss }}万元</span>
                <span class="summary-trend negative">↑{{ lossIncrease }}%</span>
              </div>
              <div class="summary-item">
                <span class="summary-label">响应完成率</span>
                <span class="summary-value">{{ monthlyResponseRate }}%</span>
                <span class="summary-trend positive">↑{{ responseIncrease }}%</span>
              </div>
            </div>
          </div>
        </div>

        <div class="tech-card source-analysis-card">
          <div class="card-header">
            <h3>🛰️ 空水岸数据融合</h3>
            <div class="card-actions">
              <el-select v-model="sourcePeriod" size="small" style="width: 100px;">
                <el-option label="今日" value="today" />
                <el-option label="本周" value="week" />
                <el-option label="本月" value="month" />
              </el-select>
            </div>
          </div>
          <div class="card-body">
            <div class="source-fusion">
              <div class="fusion-item air">
                <div class="fusion-header">
                  <span class="fusion-icon">🛰️</span>
                  <span class="fusion-name">空基感知</span>
                  <span class="fusion-status online">在线</span>
                </div>
                <div class="fusion-data">
                  <div class="data-row">
                    <span class="data-label">卫星遥感</span>
                    <span class="data-value">{{ satelliteCount }}颗</span>
                  </div>
                  <div class="data-row">
                    <span class="data-label">无人机巡检</span>
                    <span class="data-value">{{ droneCount }}架次</span>
                  </div>
                  <div class="data-row">
                    <span class="data-label">覆盖面积</span>
                    <span class="data-value">{{ airCoverage }}km²</span>
                  </div>
                </div>
                <div class="fusion-bar">
                  <div class="bar-fill" :style="{ width: airDataRate + '%' }"></div>
                </div>
                <div class="fusion-rate">数据完整率: {{ airDataRate }}%</div>
              </div>
              <div class="fusion-item water">
                <div class="fusion-header">
                  <span class="fusion-icon">🚢</span>
                  <span class="fusion-name">水体感知</span>
                  <span class="fusion-status online">在线</span>
                </div>
                <div class="fusion-data">
                  <div class="data-row">
                    <span class="data-label">浮标监测</span>
                    <span class="data-value">{{ buoyCount }}个</span>
                  </div>
                  <div class="data-row">
                    <span class="data-label">无人船采样</span>
                    <span class="data-value">{{ usvCount }}艘</span>
                  </div>
                  <div class="data-row">
                    <span class="data-label">水质监测点</span>
                    <span class="data-value">{{ waterPointCount }}个</span>
                  </div>
                </div>
                <div class="fusion-bar">
                  <div class="bar-fill" :style="{ width: waterDataRate + '%' }"></div>
                </div>
                <div class="fusion-rate">数据完整率: {{ waterDataRate }}%</div>
              </div>
              <div class="fusion-item shore">
                <div class="fusion-header">
                  <span class="fusion-icon">📡</span>
                  <span class="fusion-name">岸基感知</span>
                  <span class="fusion-status online">在线</span>
                </div>
                <div class="fusion-data">
                  <div class="data-row">
                    <span class="data-label">监测站点</span>
                    <span class="data-value">{{ stationCount }}个</span>
                  </div>
                  <div class="data-row">
                    <span class="data-label">雷达监测</span>
                    <span class="data-value">{{ radarCount }}台</span>
                  </div>
                  <div class="data-row">
                    <span class="data-label">视频监控</span>
                    <span class="data-value">{{ cameraCount }}路</span>
                  </div>
                </div>
                <div class="fusion-bar">
                  <div class="bar-fill" :style="{ width: shoreDataRate + '%' }"></div>
                </div>
                <div class="fusion-rate">数据完整率: {{ shoreDataRate }}%</div>
              </div>
            </div>
          </div>
        </div>

        <div class="tech-card emergency-card">
          <div class="card-header">
            <h3>🚨 应急响应状态</h3>
            <div class="card-actions">
              <el-button size="small" type="danger" @click="triggerEmergency">触发应急</el-button>
            </div>
          </div>
          <div class="card-body">
            <div class="emergency-status">
              <div class="status-item" v-for="item in emergencyStatus" :key="item.level">
                <div class="status-header">
                  <span class="status-level" :class="item.level">{{ item.levelText }}</span>
                  <span class="status-count">{{ item.count }}个</span>
                </div>
                <div class="status-progress">
                  <el-progress :percentage="item.progress" :color="item.color" :stroke-width="6" />
                </div>
                <div class="status-detail">
                  <span>已响应: {{ item.responded }}/{{ item.total }}</span>
                  <span>平均时间: {{ item.avgTime }}分钟</span>
                </div>
              </div>
            </div>
            <div class="emergency-resources">
              <div class="resource-title">应急资源状态</div>
              <div class="resource-grid">
                <div class="resource-item">
                  <span class="resource-icon">👥</span>
                  <span class="resource-name">人员到位</span>
                  <span class="resource-value">{{ personnelRate }}%</span>
                </div>
                <div class="resource-item">
                  <span class="resource-icon">📦</span>
                  <span class="resource-name">物资准备</span>
                  <span class="resource-value">{{ materialRate }}%</span>
                </div>
                <div class="resource-item">
                  <span class="resource-icon">🚗</span>
                  <span class="resource-name">车辆调度</span>
                  <span class="resource-value">{{ vehicleRate }}%</span>
                </div>
                <div class="resource-item">
                  <span class="resource-icon">📞</span>
                  <span class="resource-name">通讯保障</span>
                  <span class="resource-value">{{ commRate }}%</span>
                </div>
              </div>
            </div>
          </div>
        </div>

        <div class="tech-card linkage-card">
          <div class="card-header">
            <h3>🔗 精准养殖联动</h3>
            <div class="card-actions">
              <el-button size="small" type="primary" @click="syncToBreeding">同步数据</el-button>
            </div>
          </div>
          <div class="card-body">
            <div class="linkage-info">
              <div class="linkage-item">
                <div class="linkage-header">
                  <span class="linkage-icon">🐟</span>
                  <span class="linkage-name">养殖设施关联</span>
                </div>
                <div class="linkage-value">{{ linkedFacilities }}/{{ affectedFacilities }}个已关联</div>
                <div class="linkage-bar">
                  <div class="bar-fill" :style="{ width: (linkedFacilities/affectedFacilities*100) + '%' }"></div>
                </div>
              </div>
              <div class="linkage-item">
                <div class="linkage-header">
                  <span class="linkage-icon">📋</span>
                  <span class="linkage-name">养殖记录同步</span>
                </div>
                <div class="linkage-value">{{ syncedRecords }}条记录已同步</div>
                <div class="linkage-bar">
                  <div class="bar-fill" :style="{ width: syncRate + '%' }"></div>
                </div>
              </div>
            </div>
            <div class="linkage-suggestions">
              <div class="suggestion-title">智能建议</div>
              <div class="suggestion-list">
                <div class="suggestion-item" v-for="(item, index) in linkageSuggestions" :key="index">
                  <span class="suggestion-icon">{{ item.icon }}</span>
                  <span class="suggestion-text">{{ item.text }}</span>
                  <el-button size="small" text type="primary" @click="applySuggestion(item)">执行</el-button>
                </div>
              </div>
            </div>
          </div>
        </div>
      </div>
    </div>

    <el-dialog v-model="showDetailDialog" :title="'预警详情 - ' + (currentWarning?.title || '')" width="800px" class="tech-dialog">
      <div class="detail-content" v-if="currentWarning">
        <div class="detail-section">
          <h4>基本信息</h4>
          <div class="info-grid">
            <div class="info-item"><span class="label">预警标题:</span><span class="value">{{ currentWarning.title }}</span></div>
            <div class="info-item"><span class="label">灾害类型:</span><span class="value">{{ currentWarning.type }}</span></div>
            <div class="info-item"><span class="label">预警等级:</span><span class="value" :class="currentWarning.level">{{ getLevelText(currentWarning.level) }}</span></div>
            <div class="info-item"><span class="label">数据来源:</span><span class="value">{{ getSourceText(currentWarning.source) }}</span></div>
          </div>
        </div>
        <div class="detail-section">
          <h4>影响范围</h4>
          <div class="info-grid">
            <div class="info-item"><span class="label">影响区域:</span><span class="value">{{ currentWarning.area }}</span></div>
            <div class="info-item"><span class="label">受影响设施:</span><span class="value">{{ currentWarning.facilityCount }}个</span></div>
            <div class="info-item"><span class="label">开始时间:</span><span class="value">{{ currentWarning.startTime }}</span></div>
            <div class="info-item"><span class="label">预计结束:</span><span class="value">{{ currentWarning.endTime }}</span></div>
          </div>
        </div>
        <div class="detail-section">
          <h4>处置进度</h4>
          <div class="process-timeline">
            <div class="timeline-item" :class="{ done: currentWarning.process.publish }">
              <div class="timeline-marker">📢</div>
              <div class="timeline-content">
                <div class="timeline-title">发布</div>
                <div class="timeline-time">{{ currentWarning.publishTime }}</div>
              </div>
            </div>
            <div class="timeline-item" :class="{ done: currentWarning.process.dispatch, current: currentWarning.currentStep === 'dispatch' }">
              <div class="timeline-marker">📋</div>
              <div class="timeline-content">
                <div class="timeline-title">派单</div>
                <div class="timeline-time">{{ currentWarning.dispatchTime || '待派单' }}</div>
              </div>
            </div>
            <div class="timeline-item" :class="{ done: currentWarning.process.schedule, current: currentWarning.currentStep === 'schedule' }">
              <div class="timeline-marker">🚁</div>
              <div class="timeline-content">
                <div class="timeline-title">调度</div>
                <div class="timeline-time">{{ currentWarning.scheduleTime || '待调度' }}</div>
              </div>
            </div>
            <div class="timeline-item" :class="{ done: currentWarning.process.handle, current: currentWarning.currentStep === 'handle' }">
              <div class="timeline-marker">🔧</div>
              <div class="timeline-content">
                <div class="timeline-title">处置</div>
                <div class="timeline-time">{{ currentWarning.handleTime || '待处置' }}</div>
              </div>
            </div>
            <div class="timeline-item" :class="{ done: currentWarning.process.archive }">
              <div class="timeline-marker">📁</div>
              <div class="timeline-content">
                <div class="timeline-title">归档</div>
                <div class="timeline-time">{{ currentWarning.archiveTime || '待归档' }}</div>
              </div>
            </div>
          </div>
        </div>
        <div class="detail-section">
          <h4>关联设施</h4>
          <div class="facility-list">
            <div class="facility-item" v-for="facility in currentWarning.facilities" :key="facility.id">
              <span class="facility-name">{{ facility.name }}</span>
              <span class="facility-status" :class="facility.status">{{ facility.statusText }}</span>
              <el-button size="small" text @click="viewFacility(facility)">查看</el-button>
            </div>
          </div>
        </div>
      </div>
    </el-dialog>

    <el-dialog v-model="showSettingsDialog" title="预警设置" width="650px" class="tech-dialog">
      <div class="settings-content">
        <div class="setting-group">
          <h4>预警阈值配置</h4>
          <div class="threshold-settings">
            <div class="threshold-item">
              <span class="threshold-label">台风预警阈值</span>
              <el-slider v-model="settings.typhoonThreshold" :min="0" :max="100" show-input />
              <span class="threshold-effect">预计影响预警数: {{ settings.typhoonEffect }}条</span>
            </div>
            <div class="threshold-item">
              <span class="threshold-label">赤潮预警阈值</span>
              <el-slider v-model="settings.redtideThreshold" :min="0" :max="100" show-input />
              <span class="threshold-effect">预计影响预警数: {{ settings.redtideEffect }}条</span>
            </div>
            <div class="threshold-item">
              <span class="threshold-label">风暴潮阈值</span>
              <el-slider v-model="settings.stormThreshold" :min="0" :max="100" show-input />
              <span class="threshold-effect">预计影响预警数: {{ settings.stormEffect }}条</span>
            </div>
          </div>
        </div>
        <div class="setting-group">
          <h4>功能开关</h4>
          <div class="switch-settings">
            <div class="switch-item">
              <span class="switch-label">自动预警发布</span>
              <el-switch v-model="settings.autoPublish" active-text="启用" inactive-text="禁用" />
            </div>
            <div class="switch-item">
              <span class="switch-label">自动派单</span>
              <el-switch v-model="settings.autoDispatch" active-text="启用" inactive-text="禁用" />
            </div>
            <div class="switch-item">
              <span class="switch-label">联动精准养殖</span>
              <el-switch v-model="settings.linkBreeding" active-text="启用" inactive-text="禁用" />
            </div>
            <div class="switch-item">
              <span class="switch-label">实时预览影响</span>
              <el-switch v-model="settings.realtimePreview" active-text="启用" inactive-text="禁用" />
            </div>
          </div>
        </div>
        <div class="setting-group">
          <h4>通知配置</h4>
          <div class="notification-settings">
            <el-checkbox-group v-model="settings.notifications">
              <el-checkbox label="短信通知" />
              <el-checkbox label="APP推送" />
              <el-checkbox label="电话通知" />
              <el-checkbox label="邮件通知" />
              <el-checkbox label="微信通知" />
            </el-checkbox-group>
          </div>
        </div>
        <div class="setting-group">
          <h4>联动模块</h4>
          <div class="linkage-settings">
            <el-checkbox-group v-model="settings.linkageModules">
              <el-checkbox label="病害预警中心" />
              <el-checkbox label="智能投喂系统" />
              <el-checkbox label="水质监测系统" />
              <el-checkbox label="养殖户APP" />
            </el-checkbox-group>
          </div>
        </div>
      </div>
      <template #footer>
        <el-button @click="showSettingsDialog = false">取消</el-button>
        <el-button type="primary" @click="saveSettings">保存设置</el-button>
      </template>
    </el-dialog>

    <el-dialog v-model="showDrillDialog" :title="drillTitle" width="700px" class="tech-dialog">
      <div class="drill-content">
        <div ref="drillChartRef" class="drill-chart"></div>
        <div class="drill-stats">
          <div class="drill-stat-item" v-for="stat in drillStats" :key="stat.label">
            <span class="drill-stat-label">{{ stat.label }}</span>
            <span class="drill-stat-value">{{ stat.value }}</span>
          </div>
        </div>
      </div>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted, onUnmounted, nextTick, watch } from 'vue'
import {
  Warning, Download, Setting, Refresh, Search, View, Connection
} from '@element-plus/icons-vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import * as echarts from 'echarts'

const loading = ref(false)
const showDetailDialog = ref(false)
const showSettingsDialog = ref(false)
const showDrillDialog = ref(false)
const currentWarning = ref(null)
const warningSearch = ref('')
const warningLevel = ref('all')
const warningSource = ref('all')
const showUnprocessedOnly = ref(false)
const selectedWarnings = ref([])
const currentPage = ref(1)
const pageSize = ref(10)
const mapLayer = ref('composite')
const mapSource = ref('all')
const chartType = ref('impact')
const sourcePeriod = ref('today')
const processStep = ref('dispatch')
const drillTitle = ref('')

const impactChartRef = ref(null)
const drillChartRef = ref(null)
let impactChart = null
let drillChart = null

const currentWarnings = ref(5)
const warningTrend = ref(2)
const highestLevel = ref('红色')
const affectedFacilities = ref(186)
const facilityTrend = ref(32)
const responseRate = ref(92)
const responseTrend = ref(5.3)
const dataSourceCount = ref(12)
const avgResponseTime = ref(28)
const timeTrend = ref(8)
const totalWarnings = ref(156)

const airSourceCount = ref(4)
const waterSourceCount = ref(5)
const shoreSourceCount = ref(3)
const currentTime = ref('2025-02-24 14:30:00')

const monthlyAffectedFacilities = ref(458)
const facilityDecrease = ref(12)
const estimatedLoss = ref(328)
const lossIncrease = ref(8)
const monthlyResponseRate = ref(94)
const responseIncrease = ref(6)

const satelliteCount = ref(3)
const droneCount = ref(28)
const airCoverage = ref(2580)
const airDataRate = ref(96)
const buoyCount = ref(15)
const usvCount = ref(6)
const waterPointCount = ref(42)
const waterDataRate = ref(94)
const stationCount = ref(8)
const radarCount = ref(4)
const cameraCount = ref(56)
const shoreDataRate = ref(98)

const personnelRate = ref(94)
const materialRate = ref(87)
const vehicleRate = ref(82)
const commRate = ref(99)

const linkedFacilities = ref(168)
const syncedRecords = ref(1256)
const syncRate = ref(90)

const settings = reactive({
  typhoonThreshold: 75,
  typhoonEffect: 3,
  redtideThreshold: 60,
  redtideEffect: 2,
  stormThreshold: 70,
  stormEffect: 1,
  autoPublish: true,
  autoDispatch: false,
  linkBreeding: true,
  realtimePreview: true,
  notifications: ['短信通知', 'APP推送', '微信通知'],
  linkageModules: ['病害预警中心', '养殖户APP']
})

const riskAreas = reactive([
  { id: 1, type: '台风', level: 'red', area: '霞浦海域', time: '16日08:00', x: 25, y: 30, size: 80, source: 'air', facilityCount: 45 },
  { id: 2, type: '赤潮', level: 'orange', area: '三沙海域', time: '16日12:00', x: 50, y: 45, size: 60, source: 'water', facilityCount: 28 },
  { id: 3, type: '风暴潮', level: 'yellow', area: '福鼎海域', time: '16日14:00', x: 70, y: 35, size: 50, source: 'shore', facilityCount: 32 },
  { id: 4, type: '大风', level: 'blue', area: '蕉城海域', time: '16日10:00', x: 40, y: 60, size: 40, source: 'air', facilityCount: 18 },
  { id: 5, type: '大浪', level: 'yellow', area: '连江海域', time: '16日16:00', x: 20, y: 50, size: 45, source: 'water', facilityCount: 22 },
  { id: 6, type: '暴雨', level: 'orange', area: '罗源海域', time: '16日18:00', x: 60, y: 65, size: 55, source: 'shore', facilityCount: 25 },
  { id: 7, type: '雷电', level: 'blue', area: '平潭海域', time: '16日20:00', x: 80, y: 40, size: 35, source: 'air', facilityCount: 16 }
])

const warnings = reactive([
  { id: 1, title: '台风"海神"红色预警', type: '台风', level: 'red', source: 'air', area: '霞浦海域', facilityCount: 45, startTime: '02-15 14:30', endTime: '02-18 20:00', status: '生效中', process: { publish: true, dispatch: true, schedule: true, handle: false, archive: false }, currentStep: 'handle', processPercent: 60, publishTime: '02-15 14:30', dispatchTime: '02-15 14:45', scheduleTime: '02-15 15:00', canDispatch: false, canSchedule: false, canHandle: true, canArchive: false, facilities: [{ id: 1, name: '恒兴霞浦1号网箱', status: 'responded', statusText: '已响应' }, { id: 2, name: '恒兴霞浦2号网箱', status: 'pending', statusText: '待响应' }] },
  { id: 2, title: '赤潮橙色预警', type: '赤潮', level: 'orange', source: 'water', area: '三沙海域', facilityCount: 28, startTime: '02-15 10:15', endTime: '02-17 12:00', status: '处置中', process: { publish: true, dispatch: true, schedule: false, handle: false, archive: false }, currentStep: 'schedule', processPercent: 40, publishTime: '02-15 10:15', dispatchTime: '02-15 10:30', canDispatch: false, canSchedule: true, canHandle: false, canArchive: false, facilities: [] },
  { id: 3, title: '风暴潮黄色预警', type: '风暴潮', level: 'yellow', source: 'shore', area: '福鼎海域', facilityCount: 32, startTime: '02-15 08:00', endTime: '02-16 18:00', status: '已响应', process: { publish: true, dispatch: true, schedule: true, handle: true, archive: false }, currentStep: 'archive', processPercent: 80, publishTime: '02-15 08:00', dispatchTime: '02-15 08:15', scheduleTime: '02-15 08:30', handleTime: '02-15 12:00', canDispatch: false, canSchedule: false, canHandle: false, canArchive: true, facilities: [] },
  { id: 4, title: '大风蓝色预警', type: '大风', level: 'blue', source: 'air', area: '蕉城海域', facilityCount: 18, startTime: '02-14 16:00', endTime: '02-15 20:00', status: '已归档', process: { publish: true, dispatch: true, schedule: true, handle: true, archive: true }, currentStep: '', processPercent: 100, publishTime: '02-14 16:00', dispatchTime: '02-14 16:15', scheduleTime: '02-14 16:30', handleTime: '02-14 18:00', archiveTime: '02-15 08:00', canDispatch: false, canSchedule: false, canHandle: false, canArchive: false, facilities: [] },
  { id: 5, title: '暴雨橙色预警', type: '暴雨', level: 'orange', source: 'shore', area: '罗源海域', facilityCount: 25, startTime: '02-15 18:00', endTime: '02-16 12:00', status: '待派单', process: { publish: true, dispatch: false, schedule: false, handle: false, archive: false }, currentStep: 'dispatch', processPercent: 20, publishTime: '02-15 18:00', canDispatch: true, canSchedule: false, canHandle: false, canArchive: false, facilities: [] }
])

const emergencyStatus = reactive([
  { level: 'red', levelText: '红色预警', count: 1, progress: 85, color: '#f56c6c', responded: 38, total: 45, avgTime: 25 },
  { level: 'orange', levelText: '橙色预警', count: 2, progress: 60, color: '#e6a23c', responded: 32, total: 53, avgTime: 35 },
  { level: 'yellow', levelText: '黄色预警', count: 1, progress: 100, color: '#f0d020', responded: 32, total: 32, avgTime: 42 },
  { level: 'blue', levelText: '蓝色预警', count: 1, progress: 100, color: '#409eff', responded: 18, total: 18, avgTime: 55 }
])

const linkageSuggestions = reactive([
  { icon: '📢', text: '向养殖户APP推送台风预警通知' },
  { icon: '🐟', text: '建议暂停霞浦海域投喂作业' },
  { icon: '📊', text: '生成灾害影响评估报告' }
])

const drillStats = ref([])

const filteredRiskAreas = computed(() => {
  if (mapSource.value === 'all') return riskAreas
  return riskAreas.filter(r => r.source === mapSource.value)
})

const filteredWarnings = computed(() => {
  let result = [...warnings]
  if (warningSearch.value) {
    result = result.filter(w => w.title.includes(warningSearch.value) || w.area.includes(warningSearch.value))
  }
  if (warningLevel.value !== 'all') {
    result = result.filter(w => w.level === warningLevel.value)
  }
  if (warningSource.value !== 'all') {
    result = result.filter(w => w.source === warningSource.value)
  }
  if (showUnprocessedOnly.value) {
    result = result.filter(w => !w.process.archive)
  }
  return result
})

const getRiskClass = (level) => `level-${level}`
const getLevelClass = (level) => `level-${level}`
const getLevelText = (level) => {
  const map = { red: '红色', orange: '橙色', yellow: '黄色', blue: '蓝色' }
  return map[level] || level
}
const getTypeIcon = (type) => {
  const map = { '台风': '🌀', '赤潮': '🔴', '风暴潮': '🌊', '大风': '💨', '大浪': '🌊', '暴雨': '🌧️', '雷电': '⚡' }
  return map[type] || '⚠️'
}
const getSourceIcon = (source) => {
  const map = { air: '🛰️', water: '🚢', shore: '📡' }
  return map[source] || '📡'
}
const getSourceText = (source) => {
  const map = { air: '空基感知', water: '水体感知', shore: '岸基感知' }
  return map[source] || source
}
const getTypeTag = (type) => {
  const map = { '台风': 'danger', '赤潮': 'warning', '风暴潮': 'warning', '大风': 'info', '大浪': 'info', '暴雨': 'primary', '雷电': 'warning' }
  return map[type] || 'info'
}
const getStatusType = (status) => {
  const map = { '生效中': 'danger', '处置中': 'warning', '已响应': 'success', '已归档': 'info', '待派单': 'warning' }
  return map[status] || 'info'
}

const initImpactChart = () => {
  if (!impactChartRef.value) return
  if (impactChart) impactChart.dispose()
  impactChart = echarts.init(impactChartRef.value)
  
  if (chartType.value === 'impact') {
    const option = {
      backgroundColor: 'transparent',
      tooltip: { trigger: 'axis', axisPointer: { type: 'shadow' } },
      legend: { data: ['受影响设施', '养殖损失(万元)', '响应完成率'], textStyle: { color: '#a0d0ff' }, top: 0 },
      grid: { left: '3%', right: '4%', bottom: '3%', containLabel: true },
      xAxis: { type: 'category', data: ['1月', '2月', '3月', '4月', '5月', '6月'], axisLine: { lineStyle: { color: 'rgba(0,150,255,0.3)' } }, axisLabel: { color: '#a0d0ff' } },
      yAxis: [
        { type: 'value', name: '数量', axisLine: { lineStyle: { color: 'rgba(0,150,255,0.3)' } }, axisLabel: { color: '#a0d0ff' }, splitLine: { lineStyle: { color: 'rgba(0,150,255,0.1)' } } },
        { type: 'value', name: '百分比', max: 100, axisLine: { lineStyle: { color: 'rgba(0,150,255,0.3)' } }, axisLabel: { color: '#a0d0ff', formatter: '{value}%' }, splitLine: { show: false } }
      ],
      series: [
        { name: '受影响设施', type: 'bar', barWidth: '20%', itemStyle: { color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [{ offset: 0, color: '#ff6b6b' }, { offset: 1, color: '#ff6b6b33' }]), borderRadius: [4, 4, 0, 0] }, data: [320, 458, 280, 350, 420, 380] },
        { name: '养殖损失(万元)', type: 'bar', barWidth: '20%', itemStyle: { color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [{ offset: 0, color: '#ffd93d' }, { offset: 1, color: '#ffd93d33' }]), borderRadius: [4, 4, 0, 0] }, data: [280, 328, 195, 265, 310, 290] },
        { name: '响应完成率', type: 'line', yAxisIndex: 1, smooth: true, symbol: 'circle', symbolSize: 8, lineStyle: { color: '#00ff88', width: 3 }, itemStyle: { color: '#00ff88' }, areaStyle: { color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [{ offset: 0, color: 'rgba(0,255,136,0.3)' }, { offset: 1, color: 'rgba(0,255,136,0)' }]) }, data: [88, 94, 92, 95, 91, 93] }
      ]
    }
    impactChart.setOption(option)
  } else {
    const option = {
      backgroundColor: 'transparent',
      tooltip: { trigger: 'axis' },
      legend: { data: ['空基感知', '水体感知', '岸基感知'], textStyle: { color: '#a0d0ff' }, top: 0 },
      grid: { left: '3%', right: '4%', bottom: '3%', containLabel: true },
      xAxis: { type: 'category', boundaryGap: false, data: ['周一', '周二', '周三', '周四', '周五', '周六', '周日'], axisLine: { lineStyle: { color: 'rgba(0,150,255,0.3)' } }, axisLabel: { color: '#a0d0ff' } },
      yAxis: { type: 'value', axisLine: { lineStyle: { color: 'rgba(0,150,255,0.3)' } }, axisLabel: { color: '#a0d0ff' }, splitLine: { lineStyle: { color: 'rgba(0,150,255,0.1)' } } },
      series: [
        { name: '空基感知', type: 'line', smooth: true, data: [12, 15, 18, 14, 16, 20, 22], lineStyle: { color: '#ff6b6b' }, itemStyle: { color: '#ff6b6b' }, areaStyle: { color: 'rgba(255,107,107,0.2)' } },
        { name: '水体感知', type: 'line', smooth: true, data: [8, 10, 12, 9, 11, 14, 16], lineStyle: { color: '#4ecdc4' }, itemStyle: { color: '#4ecdc4' }, areaStyle: { color: 'rgba(78,205,196,0.2)' } },
        { name: '岸基感知', type: 'line', smooth: true, data: [5, 6, 8, 7, 9, 10, 12], lineStyle: { color: '#ffd93d' }, itemStyle: { color: '#ffd93d' }, areaStyle: { color: 'rgba(255,217,61,0.2)' } }
      ]
    }
    impactChart.setOption(option)
  }
}

const handleResize = () => {
  impactChart?.resize()
  drillChart?.resize()
}

const handleSelectionChange = (selection) => {
  selectedWarnings.value = selection
}

const filterWarnings = () => {}

const filterByRisk = (risk) => {
  warningSearch.value = risk.area
  ElMessage.success(`已筛选${risk.area}相关预警`)
}

const drillDown = (type) => {
  drillTitle.value = type === 'warning' ? '预警数量分析' : type === 'facility' ? '受影响设施分析' : type === 'response' ? '响应完成率分析' : '数据分析'
  showDrillDialog.value = true
  drillStats.value = [
    { label: '总数', value: type === 'warning' ? 156 : type === 'facility' ? 186 : 92 + '%' },
    { label: '本月新增', value: type === 'warning' ? 23 : type === 'facility' ? 32 : '+5.3%' },
    { label: '同比变化', value: type === 'warning' ? '-12%' : type === 'facility' ? '+8%' : '+2.1%' }
  ]
  nextTick(() => {
    if (!drillChartRef.value) return
    if (drillChart) drillChart.dispose()
    drillChart = echarts.init(drillChartRef.value)
    const option = {
      backgroundColor: 'transparent',
      tooltip: { trigger: 'item' },
      series: [{
        type: 'pie',
        radius: ['40%', '70%'],
        itemStyle: { borderRadius: 6, borderColor: 'rgba(0,30,60,0.8)', borderWidth: 2 },
        label: { color: '#a0d0ff' },
        data: [
          { value: 45, name: '霞浦海域', itemStyle: { color: '#ff6b6b' } },
          { value: 32, name: '三沙海域', itemStyle: { color: '#ffd93d' } },
          { value: 28, name: '福鼎海域', itemStyle: { color: '#4ecdc4' } },
          { value: 18, name: '蕉城海域', itemStyle: { color: '#409eff' } }
        ]
      }]
    }
    drillChart.setOption(option)
  })
}

const viewDetail = (row) => {
  currentWarning.value = row
  showDetailDialog.value = true
}

const doDispatch = (row) => {
  ElMessageBox.confirm(`确认派单: ${row.title}?`, '派单确认', { type: 'warning' }).then(() => {
    row.process.dispatch = true
    row.currentStep = 'schedule'
    row.processPercent = 40
    row.canDispatch = false
    row.canSchedule = true
    row.status = '处置中'
    row.dispatchTime = new Date().toLocaleString('zh-CN', { month: '2-digit', day: '2-digit', hour: '2-digit', minute: '2-digit' }).replace(/\//g, '-')
    ElMessage.success('派单成功')
  }).catch(() => {})
}

const doSchedule = (row) => {
  ElMessageBox.confirm(`确认调度资源: ${row.title}?`, '调度确认', { type: 'warning' }).then(() => {
    row.process.schedule = true
    row.currentStep = 'handle'
    row.processPercent = 60
    row.canSchedule = false
    row.canHandle = true
    row.scheduleTime = new Date().toLocaleString('zh-CN', { month: '2-digit', day: '2-digit', hour: '2-digit', minute: '2-digit' }).replace(/\//g, '-')
    ElMessage.success('调度成功')
  }).catch(() => {})
}

const doHandle = (row) => {
  ElMessageBox.confirm(`确认处置完成: ${row.title}?`, '处置确认', { type: 'warning' }).then(() => {
    row.process.handle = true
    row.currentStep = 'archive'
    row.processPercent = 80
    row.canHandle = false
    row.canArchive = true
    row.status = '已响应'
    row.handleTime = new Date().toLocaleString('zh-CN', { month: '2-digit', day: '2-digit', hour: '2-digit', minute: '2-digit' }).replace(/\//g, '-')
    ElMessage.success('处置完成')
  }).catch(() => {})
}

const doArchive = (row) => {
  ElMessageBox.confirm(`确认归档: ${row.title}?`, '归档确认', { type: 'warning' }).then(() => {
    row.process.archive = true
    row.currentStep = ''
    row.processPercent = 100
    row.canArchive = false
    row.status = '已归档'
    row.archiveTime = new Date().toLocaleString('zh-CN', { month: '2-digit', day: '2-digit', hour: '2-digit', minute: '2-digit' }).replace(/\//g, '-')
    ElMessage.success('归档成功')
  }).catch(() => {})
}

const batchDispatch = () => {
  if (selectedWarnings.value.length === 0) {
    ElMessage.warning('请选择要派单的预警')
    return
  }
  ElMessageBox.confirm(`确认批量派单 ${selectedWarnings.value.length} 条预警?`, '批量派单', { type: 'warning' }).then(() => {
    selectedWarnings.value.forEach(w => {
      if (w.canDispatch) doDispatch(w)
    })
    ElMessage.success('批量派单成功')
  }).catch(() => {})
}

const batchSchedule = () => {
  if (selectedWarnings.value.length === 0) {
    ElMessage.warning('请选择要调度的预警')
    return
  }
  ElMessage.success('批量调度成功')
}

const batchExport = () => {
  ElMessage.success('报告导出中...')
}

const batchArchive = () => {
  if (selectedWarnings.value.length === 0) {
    ElMessage.warning('请选择要归档的预警')
    return
  }
  ElMessage.success('批量归档成功')
}

const issueWarning = () => {
  ElMessage.info('打开发布预警界面')
}

const linkToBreeding = () => {
  ElMessage.success('已同步至精准养殖系统')
}

const refreshData = () => {
  loading.value = true
  setTimeout(() => {
    loading.value = false
    currentTime.value = new Date().toLocaleString('zh-CN')
    ElMessage.success('数据已刷新')
  }, 1000)
}

const updateMap = () => {
  ElMessage.info(`切换至${mapLayer.value === 'composite' ? '综合' : mapLayer.value === 'typhoon' ? '台风' : mapLayer.value === 'redtide' ? '赤潮' : '风暴潮'}风险视图`)
}

const viewFullMap = () => {
  ElMessage.info('打开全屏地图')
}

const triggerEmergency = () => {
  ElMessageBox.confirm('确认触发应急响应?', '应急响应', { type: 'warning' }).then(() => {
    ElMessage.success('应急响应已触发')
  }).catch(() => {})
}

const syncToBreeding = () => {
  ElMessage.success('数据已同步至精准养殖系统')
}

const applySuggestion = (item) => {
  ElMessage.success(`已执行: ${item.text}`)
}

const viewFacility = (facility) => {
  ElMessage.info(`查看设施: ${facility.name}`)
}

const saveSettings = () => {
  showSettingsDialog.value = false
  ElMessage.success('设置已保存')
}

watch(chartType, () => {
  nextTick(() => {
    initImpactChart()
  })
})

onMounted(() => {
  nextTick(() => {
    initImpactChart()
  })
  window.addEventListener('resize', handleResize)
})

onUnmounted(() => {
  if (impactChart) impactChart.dispose()
  if (drillChart) drillChart.dispose()
  window.removeEventListener('resize', handleResize)
})
</script>

<style scoped>
.disaster-warning-page {
  background: transparent;
}

.stats-grid {
  display: grid;
  grid-template-columns: repeat(6, 1fr);
  gap: 15px;
  margin-bottom: 20px;
}

.stat-item {
  background: rgba(10, 30, 60, 0.6);
  border: 1px solid rgba(0, 150, 255, 0.2);
  border-radius: 12px;
  padding: 20px;
  cursor: pointer;
  transition: all 0.3s;
  position: relative;
  overflow: hidden;
}

.stat-item:hover {
  border-color: rgba(0, 255, 255, 0.5);
  transform: translateY(-3px);
  box-shadow: 0 8px 25px rgba(0, 150, 255, 0.2);
}

.stat-item .stat-icon {
  font-size: 28px;
  margin-bottom: 8px;
}

.stat-item .stat-value {
  font-size: 28px;
  font-weight: 700;
  color: #fff;
  margin-bottom: 4px;
}

.stat-item .stat-label {
  font-size: 13px;
  color: #a0d0ff;
  margin-bottom: 6px;
}

.stat-item .stat-trend {
  font-size: 12px;
  padding: 2px 8px;
  border-radius: 10px;
  display: inline-block;
}

.stat-item .stat-trend.danger {
  background: rgba(255, 107, 107, 0.2);
  color: #ff6b6b;
}

.stat-item .stat-trend.positive {
  background: rgba(0, 255, 136, 0.2);
  color: #00ff88;
}

.stat-item .stat-trend.warning {
  background: rgba(255, 217, 61, 0.2);
  color: #ffd93d;
}

.stat-item .stat-trend.neutral {
  background: rgba(160, 208, 255, 0.2);
  color: #a0d0ff;
}

.stat-drill {
  position: absolute;
  bottom: 8px;
  right: 10px;
  font-size: 10px;
  color: rgba(0, 255, 255, 0.6);
}

.main-content-grid {
  display: grid;
  grid-template-columns: 1fr 420px;
  gap: 20px;
}

.left-section, .right-section {
  display: flex;
  flex-direction: column;
  gap: 20px;
}

.tech-card {
  background: rgba(10, 30, 60, 0.6);
  border: 1px solid rgba(0, 150, 255, 0.2);
  border-radius: 12px;
  overflow: hidden;
}

.tech-card .card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 15px 20px;
  border-bottom: 1px solid rgba(0, 150, 255, 0.15);
  background: rgba(0, 40, 80, 0.3);
}

.tech-card .card-header h3 {
  margin: 0;
  font-size: 16px;
  color: #fff;
  font-weight: 600;
}

.tech-card .card-actions {
  display: flex;
  gap: 10px;
  align-items: center;
}

.tech-card .card-body {
  padding: 20px;
}

.disaster-map-container {
  position: relative;
}

.map-header {
  display: flex;
  justify-content: space-between;
  margin-bottom: 15px;
}

.map-title {
  font-size: 14px;
  color: #fff;
  font-weight: 600;
}

.map-time {
  font-size: 12px;
  color: #a0d0ff;
}

.source-indicators {
  display: flex;
  gap: 15px;
  margin-bottom: 15px;
}

.source-indicators .source-item {
  flex: 1;
  padding: 10px;
  background: rgba(0, 40, 80, 0.4);
  border-radius: 8px;
  border: 1px solid rgba(0, 150, 255, 0.2);
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 4px;
  opacity: 0.6;
  transition: all 0.3s;
}

.source-indicators .source-item.active {
  opacity: 1;
  border-color: rgba(0, 255, 255, 0.5);
}

.source-indicators .source-item.air.active {
  background: rgba(255, 107, 107, 0.1);
  border-color: rgba(255, 107, 107, 0.5);
}

.source-indicators .source-item.water.active {
  background: rgba(78, 205, 196, 0.1);
  border-color: rgba(78, 205, 196, 0.5);
}

.source-indicators .source-item.shore.active {
  background: rgba(255, 217, 61, 0.1);
  border-color: rgba(255, 217, 61, 0.5);
}

.source-indicators .source-icon {
  font-size: 20px;
}

.source-indicators .source-name {
  font-size: 11px;
  color: #a0d0ff;
}

.source-indicators .source-count {
  font-size: 10px;
  color: #00ff88;
}

.risk-map {
  position: relative;
  height: 320px;
  background: linear-gradient(135deg, rgba(0, 40, 80, 0.4) 0%, rgba(0, 60, 100, 0.3) 100%);
  border-radius: 8px;
  overflow: hidden;
}

.map-grid-overlay {
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background-image: 
    linear-gradient(rgba(0, 150, 255, 0.1) 1px, transparent 1px),
    linear-gradient(90deg, rgba(0, 150, 255, 0.1) 1px, transparent 1px);
  background-size: 40px 40px;
  pointer-events: none;
}

.risk-area {
  position: absolute;
  cursor: pointer;
  transition: all 0.3s;
  z-index: 10;
}

.risk-area:hover {
  transform: scale(1.1);
  z-index: 20;
}

.risk-area .area-marker {
  width: 100%;
  height: 100%;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  animation: pulse 2s infinite;
}

.risk-area.level-red .area-marker {
  background: radial-gradient(circle, rgba(255, 107, 107, 0.8) 0%, rgba(255, 107, 107, 0.3) 50%, transparent 70%);
  box-shadow: 0 0 20px rgba(255, 107, 107, 0.6);
}

.risk-area.level-orange .area-marker {
  background: radial-gradient(circle, rgba(255, 165, 0, 0.8) 0%, rgba(255, 165, 0, 0.3) 50%, transparent 70%);
  box-shadow: 0 0 20px rgba(255, 165, 0, 0.6);
}

.risk-area.level-yellow .area-marker {
  background: radial-gradient(circle, rgba(255, 217, 61, 0.8) 0%, rgba(255, 217, 61, 0.3) 50%, transparent 70%);
  box-shadow: 0 0 20px rgba(255, 217, 61, 0.6);
}

.risk-area.level-blue .area-marker {
  background: radial-gradient(circle, rgba(64, 158, 255, 0.8) 0%, rgba(64, 158, 255, 0.3) 50%, transparent 70%);
  box-shadow: 0 0 20px rgba(64, 158, 255, 0.6);
}

.marker-icon {
  font-size: 20px;
}

.area-tooltip {
  position: absolute;
  bottom: 100%;
  left: 50%;
  transform: translateX(-50%);
  background: rgba(0, 20, 40, 0.95);
  border: 1px solid rgba(0, 150, 255, 0.3);
  border-radius: 8px;
  padding: 12px;
  min-width: 200px;
  opacity: 0;
  visibility: hidden;
  transition: all 0.3s;
  z-index: 100;
}

.risk-area:hover .area-tooltip {
  opacity: 1;
  visibility: visible;
}

.tooltip-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 8px;
  padding-bottom: 8px;
  border-bottom: 1px solid rgba(0, 150, 255, 0.2);
}

.tooltip-type {
  font-size: 13px;
  font-weight: 600;
  color: #fff;
}

.tooltip-level {
  font-size: 11px;
  padding: 2px 8px;
  border-radius: 4px;
}

.tooltip-level.red { background: rgba(255, 107, 107, 0.3); color: #ff6b6b; }
.tooltip-level.orange { background: rgba(255, 165, 0, 0.3); color: #ffa500; }
.tooltip-level.yellow { background: rgba(255, 217, 61, 0.3); color: #ffd93d; }
.tooltip-level.blue { background: rgba(64, 158, 255, 0.3); color: #409eff; }

.tooltip-row {
  display: flex;
  justify-content: space-between;
  font-size: 11px;
  margin-bottom: 4px;
}

.tooltip-label { color: #a0d0ff; }
.tooltip-value { color: #fff; }

.source-tag.air { color: #ff6b6b; }
.source-tag.water { color: #4ecdc4; }
.source-tag.shore { color: #ffd93d; }

.map-legend {
  display: flex;
  justify-content: space-between;
  margin-top: 15px;
  padding: 12px;
  background: rgba(0, 40, 80, 0.4);
  border-radius: 8px;
}

.legend-section { display: flex; flex-direction: column; gap: 8px; }
.legend-title { font-size: 12px; color: #a0d0ff; font-weight: 600; }
.legend-items { display: flex; gap: 15px; flex-wrap: wrap; }
.legend-item { display: flex; align-items: center; gap: 6px; font-size: 11px; color: #fff; }

.legend-color {
  width: 12px;
  height: 12px;
  border-radius: 3px;
}

.legend-color.level-red { background: #ff6b6b; }
.legend-color.level-orange { background: #ffa500; }
.legend-color.level-yellow { background: #ffd93d; }
.legend-color.level-blue { background: #409eff; }

.legend-source {
  width: 12px;
  height: 12px;
  border-radius: 50%;
}

.legend-source.air { background: #ff6b6b; }
.legend-source.water { background: #4ecdc4; }
.legend-source.shore { background: #ffd93d; }

.batch-actions {
  display: flex;
  align-items: center;
  gap: 10px;
  padding: 10px 15px;
  background: rgba(0, 100, 200, 0.15);
  border-radius: 8px;
  margin-bottom: 15px;
}

.selected-count {
  font-size: 13px;
  color: #a0d0ff;
}

.process-flow {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 8px;
  padding: 12px;
  background: rgba(0, 40, 80, 0.4);
  border-radius: 8px;
  margin-bottom: 15px;
}

.flow-step {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 4px;
  padding: 8px 12px;
  border-radius: 6px;
  background: rgba(0, 60, 100, 0.3);
  opacity: 0.6;
}

.flow-step.active {
  opacity: 1;
  background: rgba(0, 150, 255, 0.2);
  border: 1px solid rgba(0, 150, 255, 0.4);
}

.step-icon { font-size: 18px; }
.step-name { font-size: 11px; color: #a0d0ff; }
.flow-arrow { color: rgba(0, 150, 255, 0.5); font-size: 14px; }

.warning-info { display: flex; flex-direction: column; gap: 4px; }
.warning-title { font-size: 13px; color: #fff; font-weight: 500; }
.warning-type { display: flex; align-items: center; gap: 6px; }

.level-badge {
  font-size: 10px;
  padding: 2px 6px;
  border-radius: 4px;
}

.level-badge.red { background: rgba(255, 107, 107, 0.3); color: #ff6b6b; }
.level-badge.orange { background: rgba(255, 165, 0, 0.3); color: #ffa500; }
.level-badge.yellow { background: rgba(255, 217, 61, 0.3); color: #ffd93d; }
.level-badge.blue { background: rgba(64, 158, 255, 0.3); color: #409eff; }

.source-display {
  display: flex;
  align-items: center;
  gap: 6px;
  padding: 4px 8px;
  border-radius: 4px;
  font-size: 11px;
}

.source-display.air { background: rgba(255, 107, 107, 0.15); }
.source-display.water { background: rgba(78, 205, 196, 0.15); }
.source-display.shore { background: rgba(255, 217, 61, 0.15); }

.source-display .source-icon { font-size: 14px; }
.source-display .source-text { color: #fff; }

.area-info { display: flex; flex-direction: column; gap: 2px; }
.area-name { font-size: 12px; color: #fff; }
.facility-count { font-size: 10px; color: #a0d0ff; }

.time-info { display: flex; flex-direction: column; gap: 2px; }
.time-start, .time-end { font-size: 11px; color: #a0d0ff; }

.process-display { display: flex; flex-direction: column; gap: 4px; }
.process-steps { display: flex; align-items: center; gap: 2px; font-size: 10px; }
.process-steps .step { color: rgba(160, 208, 255, 0.5); }
.process-steps .step.done { color: #00ff88; }
.process-steps .step.current { color: #ffd93d; font-weight: 600; }
.process-steps .step-arrow { color: rgba(160, 208, 255, 0.3); }
.process-percent { font-size: 12px; color: #00ff88; font-weight: 600; text-align: right; }

.action-buttons { display: flex; gap: 4px; flex-wrap: wrap; }

.pagination-wrapper {
  display: flex;
  justify-content: flex-end;
  margin-top: 15px;
}

.impact-chart {
  height: 220px;
}

.chart-summary {
  display: flex;
  gap: 15px;
  margin-top: 15px;
  padding-top: 15px;
  border-top: 1px solid rgba(0, 150, 255, 0.15);
}

.summary-item {
  flex: 1;
  display: flex;
  flex-direction: column;
  gap: 4px;
}

.summary-label { font-size: 11px; color: #a0d0ff; }
.summary-value { font-size: 16px; font-weight: 600; color: #fff; }
.summary-trend { font-size: 11px; }
.summary-trend.positive { color: #00ff88; }
.summary-trend.negative { color: #ff6b6b; }

.source-fusion {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.fusion-item {
  padding: 12px;
  border-radius: 8px;
  background: rgba(0, 40, 80, 0.4);
}

.fusion-item.air { border-left: 3px solid #ff6b6b; }
.fusion-item.water { border-left: 3px solid #4ecdc4; }
.fusion-item.shore { border-left: 3px solid #ffd93d; }

.fusion-header {
  display: flex;
  align-items: center;
  gap: 8px;
  margin-bottom: 10px;
}

.fusion-icon { font-size: 18px; }
.fusion-name { font-size: 13px; font-weight: 600; color: #fff; flex: 1; }
.fusion-status { font-size: 10px; padding: 2px 6px; border-radius: 4px; }
.fusion-status.online { background: rgba(0, 255, 136, 0.2); color: #00ff88; }

.fusion-data { display: flex; flex-direction: column; gap: 6px; margin-bottom: 10px; }
.data-row { display: flex; justify-content: space-between; font-size: 11px; }
.data-label { color: #a0d0ff; }
.data-value { color: #fff; }

.fusion-bar {
  height: 4px;
  background: rgba(0, 40, 80, 0.6);
  border-radius: 2px;
  overflow: hidden;
  margin-bottom: 6px;
}

.fusion-bar .bar-fill {
  height: 100%;
  background: linear-gradient(90deg, #00ff88, #00d4aa);
  border-radius: 2px;
}

.fusion-rate { font-size: 10px; color: #00ff88; }

.emergency-status {
  display: flex;
  flex-direction: column;
  gap: 12px;
  margin-bottom: 15px;
}

.status-item {
  padding: 10px;
  background: rgba(0, 40, 80, 0.4);
  border-radius: 8px;
}

.status-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 8px;
}

.status-level {
  font-size: 12px;
  font-weight: 600;
  padding: 2px 8px;
  border-radius: 4px;
}

.status-level.red { background: rgba(255, 107, 107, 0.3); color: #ff6b6b; }
.status-level.orange { background: rgba(255, 165, 0, 0.3); color: #ffa500; }
.status-level.yellow { background: rgba(255, 217, 61, 0.3); color: #ffd93d; }
.status-level.blue { background: rgba(64, 158, 255, 0.3); color: #409eff; }

.status-count { font-size: 12px; color: #fff; }
.status-progress { margin-bottom: 6px; }
.status-detail { display: flex; justify-content: space-between; font-size: 10px; color: #a0d0ff; }

.emergency-resources { padding-top: 12px; border-top: 1px solid rgba(0, 150, 255, 0.15); }
.resource-title { font-size: 12px; color: #a0d0ff; margin-bottom: 10px; }
.resource-grid { display: grid; grid-template-columns: repeat(2, 1fr); gap: 10px; }

.resource-item {
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 8px;
  background: rgba(0, 40, 80, 0.4);
  border-radius: 6px;
}

.resource-icon { font-size: 16px; }
.resource-name { font-size: 11px; color: #a0d0ff; flex: 1; }
.resource-value { font-size: 13px; font-weight: 600; color: #00ff88; }

.linkage-info { display: flex; flex-direction: column; gap: 12px; margin-bottom: 15px; }

.linkage-item {
  padding: 10px;
  background: rgba(0, 40, 80, 0.4);
  border-radius: 8px;
}

.linkage-header {
  display: flex;
  align-items: center;
  gap: 8px;
  margin-bottom: 6px;
}

.linkage-icon { font-size: 16px; }
.linkage-name { font-size: 12px; color: #fff; }
.linkage-value { font-size: 11px; color: #a0d0ff; margin-bottom: 6px; }

.linkage-bar {
  height: 4px;
  background: rgba(0, 40, 80, 0.6);
  border-radius: 2px;
  overflow: hidden;
}

.linkage-bar .bar-fill {
  height: 100%;
  background: linear-gradient(90deg, #00ff88, #00d4aa);
  border-radius: 2px;
}

.linkage-suggestions { padding-top: 12px; border-top: 1px solid rgba(0, 150, 255, 0.15); }
.suggestion-title { font-size: 12px; color: #a0d0ff; margin-bottom: 10px; }
.suggestion-list { display: flex; flex-direction: column; gap: 8px; }

.suggestion-item {
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 8px;
  background: rgba(0, 40, 80, 0.4);
  border-radius: 6px;
}

.suggestion-icon { font-size: 14px; }
.suggestion-text { font-size: 11px; color: #fff; flex: 1; }

.detail-content { display: flex; flex-direction: column; gap: 20px; }
.detail-section h4 { margin: 0 0 12px 0; font-size: 14px; color: #fff; padding-bottom: 8px; border-bottom: 1px solid rgba(0, 150, 255, 0.2); }

.info-grid { display: grid; grid-template-columns: repeat(2, 1fr); gap: 10px; }
.info-item { display: flex; gap: 8px; font-size: 12px; }
.info-item .label { color: #a0d0ff; }
.info-item .value { color: #fff; }
.info-item .value.red { color: #ff6b6b; }
.info-item .value.orange { color: #ffa500; }
.info-item .value.yellow { color: #ffd93d; }
.info-item .value.blue { color: #409eff; }

.process-timeline { display: flex; justify-content: space-between; padding: 15px 0; }
.timeline-item { display: flex; flex-direction: column; align-items: center; gap: 8px; opacity: 0.5; }
.timeline-item.done { opacity: 1; }
.timeline-item.current { opacity: 1; }
.timeline-item.current .timeline-marker { box-shadow: 0 0 15px rgba(0, 255, 255, 0.5); }

.timeline-marker {
  width: 36px;
  height: 36px;
  border-radius: 50%;
  background: rgba(0, 40, 80, 0.6);
  border: 2px solid rgba(0, 150, 255, 0.3);
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 16px;
}

.timeline-item.done .timeline-marker { border-color: #00ff88; background: rgba(0, 255, 136, 0.1); }
.timeline-item.current .timeline-marker { border-color: #00ffff; background: rgba(0, 255, 255, 0.1); }

.timeline-content { text-align: center; }
.timeline-title { font-size: 12px; color: #fff; }
.timeline-time { font-size: 10px; color: #a0d0ff; }

.facility-list { display: flex; flex-direction: column; gap: 8px; }

.facility-item {
  display: flex;
  align-items: center;
  gap: 10px;
  padding: 10px;
  background: rgba(0, 40, 80, 0.4);
  border-radius: 6px;
}

.facility-name { font-size: 12px; color: #fff; flex: 1; }
.facility-status { font-size: 11px; padding: 2px 8px; border-radius: 4px; }
.facility-status.responded { background: rgba(0, 255, 136, 0.2); color: #00ff88; }
.facility-status.pending { background: rgba(255, 217, 61, 0.2); color: #ffd93d; }

.settings-content { display: flex; flex-direction: column; gap: 20px; }
.setting-group h4 { margin: 0 0 12px 0; font-size: 14px; color: #fff; }

.threshold-settings { display: flex; flex-direction: column; gap: 15px; }
.threshold-item { display: flex; flex-direction: column; gap: 8px; }
.threshold-label { font-size: 12px; color: #a0d0ff; }
.threshold-effect { font-size: 11px; color: #00ff88; }

.switch-settings { display: flex; flex-direction: column; gap: 12px; }
.switch-item { display: flex; justify-content: space-between; align-items: center; }
.switch-label { font-size: 12px; color: #fff; }

.notification-settings, .linkage-settings { padding: 10px 0; }

.drill-content { display: flex; flex-direction: column; gap: 15px; }
.drill-chart { height: 250px; }
.drill-stats { display: flex; gap: 20px; justify-content: center; }

.drill-stat-item {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 4px;
  padding: 15px 25px;
  background: rgba(0, 40, 80, 0.4);
  border-radius: 8px;
}

.drill-stat-label { font-size: 12px; color: #a0d0ff; }
.drill-stat-value { font-size: 20px; font-weight: 700; color: #fff; }

@keyframes pulse {
  0% { transform: scale(1); opacity: 1; }
  50% { transform: scale(1.1); opacity: 0.8; }
  100% { transform: scale(1); opacity: 1; }
}

@media (max-width: 1400px) {
  .stats-grid { grid-template-columns: repeat(3, 1fr); }
  .main-content-grid { grid-template-columns: 1fr; }
}

@media (max-width: 768px) {
  .stats-grid { grid-template-columns: repeat(2, 1fr); }
  .source-indicators { flex-direction: column; }
  .process-flow { flex-wrap: wrap; }
  .chart-summary { flex-direction: column; }
}
</style>