<template>
  <div class="warning-center">
    <div class="page-header">
      <div class="header-left">
        <h2 class="page-title">预警中心</h2>
        <div class="filter-summary">
          <span class="filter-label">当前筛选：</span>
          <span class="filter-value">{{ getFilterSummary() }}</span>
          <el-button type="primary" text @click="showFilterPanel = !showFilterPanel" size="small">
            {{ showFilterPanel ? '收起' : '展开' }}
            <el-icon><ArrowDown v-if="!showFilterPanel" /><ArrowUp v-else /></el-icon>
          </el-button>
        </div>
      </div>
      <div class="header-right">
        <el-badge :value="unreadNotifications" :hidden="unreadNotifications === 0" :max="99">
          <el-button :icon="Bell" @click="showNotificationCenter = true">通知中心</el-button>
        </el-badge>
        <el-button :icon="Setting" @click="openNotificationSettings">通知设置</el-button>
        <el-button :icon="Setting" @click="openUpgradeRules">升级规则</el-button>
        <el-button :icon="Clock" @click="showUpgradeHistoryDialog = true">升级历史</el-button>
        <el-button :icon="Connection" @click="analyzeRootCause">根因分析</el-button>
        <el-button :icon="Document" @click="openReportDialog">生成报表</el-button>
        <el-button :icon="Refresh" @click="refreshData">刷新数据</el-button>
        <el-button type="primary" :icon="Download" @click="batchExport">批量导出</el-button>
      </div>
    </div>

    <el-collapse-transition>
      <div class="filter-panel" v-show="showFilterPanel">
        <div class="filter-row">
          <div class="filter-item">
            <label>预警等级</label>
            <el-select v-model="selectedLevel" placeholder="全部等级" @change="applyFilters">
              <el-option label="全部等级" value="all" />
              <el-option label="红色预警" value="red" />
              <el-option label="黄色预警" value="yellow" />
              <el-option label="蓝色预警" value="blue" />
            </el-select>
          </div>
          <div class="filter-item">
            <label>预警类型</label>
            <el-select v-model="selectedType" placeholder="全部类型" @change="applyFilters">
              <el-option label="全部类型" value="all" />
              <el-option label="水质预警" value="water" />
              <el-option label="病害预警" value="disease" />
              <el-option label="违规预警" value="violation" />
              <el-option label="设备预警" value="device" />
            </el-select>
          </div>
          <div class="filter-item">
            <label>协同来源</label>
            <el-select v-model="selectedSource" placeholder="全部来源" @change="applyFilters">
              <el-option label="全部来源" value="all" />
              <el-option label="空基设备" value="air" />
              <el-option label="水基设备" value="water" />
              <el-option label="岸基设备" value="shore" />
            </el-select>
          </div>
          <div class="filter-item">
            <label>处置状态</label>
            <el-select v-model="selectedStatus" placeholder="全部状态" @change="applyFilters">
              <el-option label="全部状态" value="all" />
              <el-option label="待处置" value="pending" />
              <el-option label="处理中" value="processing" />
              <el-option label="已处置" value="handled" />
              <el-option label="逾期未处置" value="overdue" />
            </el-select>
          </div>
          <div class="filter-item">
            <label>所属区域</label>
            <el-select v-model="selectedRegion" placeholder="全部区域" @change="applyFilters">
              <el-option label="全部区域" value="all" />
              <el-option label="广州市" value="guangzhou" />
              <el-option label="佛山市" value="foshan" />
              <el-option label="肇庆市" value="zhaoqing" />
            </el-select>
          </div>
          <div class="filter-item">
            <label>时间范围</label>
            <el-date-picker v-model="dateRange" type="daterange" range-separator="至" start-placeholder="开始日期" end-placeholder="结束日期" @change="applyFilters" />
          </div>
        </div>
        <div class="filter-actions">
          <el-button @click="resetFilters">重置筛选</el-button>
          <el-button type="primary" @click="applyFilters">应用筛选</el-button>
        </div>
      </div>
    </el-collapse-transition>

    <div class="kpi-section">
      <div class="kpi-card red" @click="drillDownKpi('red')">
        <div class="kpi-header">
          <div class="kpi-icon">
            <el-icon><WarningFilled /></el-icon>
          </div>
          <div class="kpi-trend" :class="kpiTrends.red > 0 ? 'up' : 'down'">
            <el-icon size="12"><ArrowUp v-if="kpiTrends.red > 0" /><ArrowDown v-else /></el-icon>
            <span>{{ Math.abs(kpiTrends.red).toFixed(3) }}%</span>
          </div>
        </div>
        <div class="kpi-content">
          <div class="kpi-value">{{ kpiData.red }}</div>
          <div class="kpi-label">红色预警</div>
          <div class="kpi-sub">较昨日 <span :class="kpiTrends.red > 0 ? 'up' : 'down'">{{ kpiTrends.red > 0 ? '+' : '' }}{{ kpiTrends.red }}</span></div>
          <div class="kpi-sub">同比 <span :class="kpiYoys.red > 0 ? 'up' : 'down'">{{ kpiYoys.red > 0 ? '+' : '' }}{{ kpiYoys.red }}%</span></div>
        </div>
      </div>

      <div class="kpi-card yellow" @click="drillDownKpi('yellow')">
        <div class="kpi-header">
          <div class="kpi-icon">
            <el-icon><Warning /></el-icon>
          </div>
          <div class="kpi-trend" :class="kpiTrends.yellow > 0 ? 'up' : 'down'">
            <el-icon size="12"><ArrowUp v-if="kpiTrends.yellow > 0" /><ArrowDown v-else /></el-icon>
            <span>{{ Math.abs(kpiTrends.yellow).toFixed(3) }}%</span>
          </div>
        </div>
        <div class="kpi-content">
          <div class="kpi-value">{{ kpiData.yellow }}</div>
          <div class="kpi-label">黄色预警</div>
          <div class="kpi-sub">较昨日 <span :class="kpiTrends.yellow > 0 ? 'up' : 'down'">{{ kpiTrends.yellow > 0 ? '+' : '' }}{{ kpiTrends.yellow }}</span></div>
          <div class="kpi-sub">同比 <span :class="kpiYoys.yellow > 0 ? 'up' : 'down'">{{ kpiYoys.yellow > 0 ? '+' : '' }}{{ kpiYoys.yellow }}%</span></div>
        </div>
      </div>

      <div class="kpi-card blue" @click="drillDownKpi('blue')">
        <div class="kpi-header">
          <div class="kpi-icon">
            <el-icon><InfoFilled /></el-icon>
          </div>
          <div class="kpi-trend" :class="kpiTrends.blue > 0 ? 'up' : 'down'">
            <el-icon size="12"><ArrowUp v-if="kpiTrends.blue > 0" /><ArrowDown v-else /></el-icon>
            <span>{{ Math.abs(kpiTrends.blue).toFixed(3) }}%</span>
          </div>
        </div>
        <div class="kpi-content">
          <div class="kpi-value">{{ kpiData.blue }}</div>
          <div class="kpi-label">蓝色预警</div>
          <div class="kpi-sub">较昨日 <span :class="kpiTrends.blue > 0 ? 'up' : 'down'">{{ kpiTrends.blue > 0 ? '+' : '' }}{{ kpiTrends.blue }}</span></div>
          <div class="kpi-sub">同比 <span :class="kpiYoys.blue > 0 ? 'up' : 'down'">{{ kpiYoys.blue > 0 ? '+' : '' }}{{ kpiYoys.blue }}%</span></div>
        </div>
      </div>

      <div class="kpi-card overdue" @click="drillDownKpi('overdue')">
        <div class="kpi-header">
          <div class="kpi-icon">
            <el-icon><Clock /></el-icon>
          </div>
          <div class="kpi-trend danger">
            <el-icon size="12"><WarningFilled /></el-icon>
            <span>需紧急处理</span>
          </div>
        </div>
        <div class="kpi-content">
          <div class="kpi-value">{{ kpiData.overdue }}</div>
          <div class="kpi-label">逾期未处置</div>
          <div class="kpi-sub">较昨日 <span class="up">+{{ kpiTrends.overdue }}</span></div>
          <div class="kpi-sub">同比 <span class="up">+{{ kpiYoys.overdue }}%</span></div>
        </div>
      </div>

      <div class="kpi-card handled" @click="drillDownKpi('handled')">
        <div class="kpi-header">
          <div class="kpi-icon">
            <el-icon><CircleCheckFilled /></el-icon>
          </div>
          <div class="kpi-trend" :class="kpiTrends.handled > 0 ? 'up' : 'down'">
            <el-icon size="12"><ArrowUp v-if="kpiTrends.handled > 0" /><ArrowDown v-else /></el-icon>
            <span>{{ Math.abs(kpiTrends.handled).toFixed(3) }}%</span>
          </div>
        </div>
        <div class="kpi-content">
          <div class="kpi-value">{{ kpiData.handled }}</div>
          <div class="kpi-label">已处置</div>
          <div class="kpi-sub">较昨日 <span :class="kpiTrends.handled > 0 ? 'up' : 'down'">{{ kpiTrends.handled > 0 ? '+' : '' }}{{ kpiTrends.handled }}</span></div>
          <div class="kpi-sub">处置率 <span class="success">{{ handleRate }}%</span></div>
        </div>
      </div>

      <div class="kpi-card repeat" @click="drillDownKpi('repeat')">
        <div class="kpi-header">
          <div class="kpi-icon">
            <el-icon><RefreshRight /></el-icon>
          </div>
          <div class="kpi-trend" :class="kpiTrends.repeat < 0 ? 'up' : 'down'">
            <el-icon size="12"><ArrowUp v-if="kpiTrends.repeat < 0" /><ArrowDown v-else /></el-icon>
            <span>{{ Math.abs(kpiTrends.repeat).toFixed(3) }}%</span>
          </div>
        </div>
        <div class="kpi-content">
          <div class="kpi-value">{{ kpiData.repeatRate }}%</div>
          <div class="kpi-label">重复预警率</div>
          <div class="kpi-sub">较昨日 <span :class="kpiTrends.repeat < 0 ? 'up' : 'down'">{{ kpiTrends.repeat > 0 ? '+' : '' }}{{ kpiTrends.repeat }}</span></div>
          <div class="kpi-sub">同比 <span :class="kpiYoys.repeat < 0 ? 'up' : 'down'">{{ kpiYoys.repeat > 0 ? '+' : '' }}{{ kpiYoys.repeat }}%</span></div>
        </div>
      </div>

      <div class="kpi-card time" @click="drillDownKpi('time')">
        <div class="kpi-header">
          <div class="kpi-icon">
            <el-icon><Timer /></el-icon>
          </div>
          <div class="kpi-trend up">
            <el-icon size="12"><ArrowUp /></el-icon>
            <span>效率提升</span>
          </div>
        </div>
        <div class="kpi-content">
          <div class="kpi-value">{{ kpiData.avgHandleTime }}h</div>
          <div class="kpi-label">平均处置时长</div>
          <div class="kpi-sub">较昨日 <span class="down">-{{ kpiTrends.time }}h</span></div>
          <div class="kpi-sub">效率提升 <span class="up">15%</span></div>
        </div>
      </div>
    </div>

    <div class="page-body">
      <div class="left-section">
        <div class="panel-card glass-card">
          <div class="card-header">
            <span class="title">预警趋势分析</span>
            <div class="header-actions">
              <el-radio-group v-model="trendType" size="small" @change="updateTrendChart">
                <el-radio-button label="day">日</el-radio-button>
                <el-radio-button label="week">周</el-radio-button>
                <el-radio-button label="month">月</el-radio-button>
              </el-radio-group>
              <el-select v-model="trendFilter" size="small" placeholder="全部基地" @change="updateTrendChart" style="width: 120px">
                <el-option label="全部基地" value="all" />
                <el-option label="恒兴南沙" value="hengxing" />
                <el-option label="太二酸菜鱼" value="taier" />
                <el-option label="肇庆示范点" value="zhaoqing" />
              </el-select>
            </div>
          </div>
          <div class="card-body">
            <div ref="trendChartRef" class="chart-container"></div>
            <div class="chart-hint">点击时间点可筛选该时段预警</div>
          </div>
        </div>

        <div class="panel-card glass-card">
          <div class="card-header">
            <span class="title">区域预警热力分析</span>
            <el-radio-group v-model="heatmapMode" size="small">
              <el-radio-button label="chart">热力图</el-radio-button>
              <el-radio-button label="gis">GIS地图</el-radio-button>
            </el-radio-group>
          </div>
          <div class="card-body">
            <div v-if="heatmapMode === 'chart'" ref="heatmapChartRef" class="chart-container"></div>
            <div v-else ref="gisHeatmapRef" class="gis-heatmap-container"></div>
          </div>
        </div>

        <div class="panel-card glass-card">
          <div class="card-header">
            <span class="title">预警类型分布（空-水-岸维度）</span>
            <el-button size="small" text @click="showTypeDetail = !showTypeDetail">
              {{ showTypeDetail ? '收起详情' : '展开详情' }}
            </el-button>
          </div>
          <div class="card-body">
            <div ref="typeChartRef" class="chart-container"></div>
            <div class="type-legend" v-if="showTypeDetail">
              <div class="legend-group">
                <div class="legend-title">
                  <span class="dot air"></span>
                  <el-icon><VideoCamera /></el-icon>
                  <span>空基设备（无人机）</span>
                </div>
                <div class="legend-items">
                  <span class="item" @click="filterBySource('uav')">违规识别 ({{ sourceStats.uav }})</span>
                  <span class="item" @click="filterBySource('patrol')">巡逻监控 ({{ sourceStats.patrol }})</span>
                </div>
              </div>
              <div class="legend-group">
                <div class="legend-title">
                  <span class="dot water"></span>
                  <el-icon><Ship /></el-icon>
                  <span>水基设备（无人船）</span>
                </div>
                <div class="legend-items">
                  <span class="item" @click="filterBySource('usv')">水质采样 ({{ sourceStats.usv }})</span>
                  <span class="item" @click="filterBySource('monitor')">水质监测 ({{ sourceStats.monitor }})</span>
                </div>
              </div>
              <div class="legend-group">
                <div class="legend-title">
                  <span class="dot shore"></span>
                  <el-icon><Monitor /></el-icon>
                  <span>岸基设备（传感器/摄像头）</span>
                </div>
                <div class="legend-items">
                  <span class="item" @click="filterBySource('sensor')">水质监测 ({{ sourceStats.sensor }})</span>
                  <span class="item" @click="filterBySource('camera')">视频监控 ({{ sourceStats.camera }})</span>
                </div>
              </div>
            </div>
          </div>
        </div>

        <div class="panel-card glass-card">
          <div class="card-header">
            <span class="title">空-水-岸预警占比</span>
            <el-tag type="info" size="small">实时统计</el-tag>
          </div>
          <div class="card-body">
            <div ref="awsChartRef" class="chart-container"></div>
            <div class="aws-summary">
              <div class="summary-item air" @click="filterBySource('air')">
                <div class="summary-icon">
                  <el-icon><VideoCamera /></el-icon>
                </div>
                <div class="summary-content">
                  <span class="summary-value">{{ awsStats.air }}</span>
                  <span class="summary-label">空基预警</span>
                </div>
                <div class="summary-percent">{{ awsPercent.air }}%</div>
              </div>
              <div class="summary-item water" @click="filterBySource('water')">
                <div class="summary-icon">
                  <el-icon><Ship /></el-icon>
                </div>
                <div class="summary-content">
                  <span class="summary-value">{{ awsStats.water }}</span>
                  <span class="summary-label">水基预警</span>
                </div>
                <div class="summary-percent">{{ awsPercent.water }}%</div>
              </div>
              <div class="summary-item shore" @click="filterBySource('shore')">
                <div class="summary-icon">
                  <el-icon><Monitor /></el-icon>
                </div>
                <div class="summary-content">
                  <span class="summary-value">{{ awsStats.shore }}</span>
                  <span class="summary-label">岸基预警</span>
                </div>
                <div class="summary-percent">{{ awsPercent.shore }}%</div>
              </div>
            </div>
          </div>
        </div>

        <div class="panel-card glass-card">
          <div class="card-header">
            <span class="title">预警处置效率分析</span>
            <el-radio-group v-model="efficiencyType" size="small" @change="updateEfficiencyChart">
              <el-radio-button label="time">处置时长</el-radio-button>
              <el-radio-button label="repeat">重复率</el-radio-button>
              <el-radio-button label="rate">处置率</el-radio-button>
            </el-radio-group>
          </div>
          <div class="card-body">
            <div ref="efficiencyChartRef" class="chart-container"></div>
            <div class="efficiency-summary" v-if="efficiencyType === 'time'">
              <div class="summary-stat">
                <span class="stat-label">平均处置时长</span>
                <span class="stat-value">{{ efficiencyStats.avgTime }}h</span>
              </div>
              <div class="summary-stat">
                <span class="stat-label">最短时长</span>
                <span class="stat-value">{{ efficiencyStats.minTime }}h</span>
              </div>
              <div class="summary-stat">
                <span class="stat-label">最长时长</span>
                <span class="stat-value">{{ efficiencyStats.maxTime }}h</span>
              </div>
            </div>
            <div class="efficiency-summary" v-else-if="efficiencyType === 'repeat'">
              <div class="summary-stat">
                <span class="stat-label">平均重复率</span>
                <span class="stat-value">{{ efficiencyStats.avgRepeat }}%</span>
              </div>
              <div class="summary-stat">
                <span class="stat-label">最高重复率</span>
                <span class="stat-value">{{ efficiencyStats.maxRepeat }}%</span>
              </div>
              <div class="summary-stat">
                <span class="stat-label">重复预警数</span>
                <span class="stat-value">{{ efficiencyStats.repeatCount }}</span>
              </div>
            </div>
            <div class="efficiency-summary" v-else>
              <div class="summary-stat">
                <span class="stat-label">平均处置率</span>
                <span class="stat-value">{{ efficiencyStats.avgRate }}%</span>
              </div>
              <div class="summary-stat">
                <span class="stat-label">最高处置率</span>
                <span class="stat-value">{{ efficiencyStats.maxRate }}%</span>
              </div>
              <div class="summary-stat">
                <span class="stat-label">最低处置率</span>
                <span class="stat-value">{{ efficiencyStats.minRate }}%</span>
              </div>
            </div>
          </div>
        </div>
      </div>

      <div class="right-section">
        <div class="panel-card glass-card full-height">
          <div class="card-header">
            <span class="title">实时预警列表</span>
            <div class="header-actions">
              <el-input v-model="searchKeyword" placeholder="搜索预警内容" :prefix-icon="Search" clearable style="width: 180px" size="small" />
              <el-dropdown trigger="click" @command="handleBatchAction">
                <el-button type="primary" size="small" :disabled="selectedWarnings.length === 0">
                  批量操作 ({{ selectedWarnings.length }})
                  <el-icon class="el-icon--right"><ArrowDown /></el-icon>
                </el-button>
                <template #dropdown>
                  <el-dropdown-menu>
                    <el-dropdown-item command="dispatch" :icon="User">
                      批量派单
                    </el-dropdown-item>
                    <el-dropdown-item command="read" :icon="View">
                      批量标记已读
                    </el-dropdown-item>
                    <el-dropdown-item command="export" :icon="Download">
                      批量导出证据
                    </el-dropdown-item>
                  </el-dropdown-menu>
                </template>
              </el-dropdown>
            </div>
          </div>
          <div class="card-body">
            <div class="warning-card-list">
              <div class="warning-card" v-for="warning in paginatedWarnings" :key="warning.id" :class="{ selected: selectedWarnings.includes(warning.id) }">
                <div class="card-checkbox">
                  <el-checkbox v-model="warning.selected" @change="handleCardSelection(warning)" />
                </div>
                <div class="card-header-section" :class="warning.level">
                  <div class="level-badge">
                    <span class="level-dot"></span>
                    {{ warning.levelText }}
                  </div>
                  <div class="card-time">
                    <el-icon><Clock /></el-icon>
                    <span>{{ warning.time }}</span>
                    <span v-if="warning.isOverdue" class="overdue-tag">逾期{{ warning.overdueHours }}小时</span>
                  </div>
                </div>

                <div class="card-content">
                  <div class="warning-title-row">
                    <h4 class="warning-title">{{ warning.title }}</h4>
                    <el-tag :type="getStatusType(warning.status)" size="small">{{ warning.statusText }}</el-tag>
                  </div>
                  <p class="warning-desc">{{ warning.description }}</p>

                  <div class="warning-meta">
                    <div class="meta-item">
                      <el-icon><Location /></el-icon>
                      <span>{{ warning.location }}</span>
                    </div>
                    <div class="meta-item">
                      <el-icon><Warning /></el-icon>
                      <span>{{ warning.type }}</span>
                    </div>
                    <div class="meta-item source-tag" :class="getSourceClass(warning.source)">
                      <el-icon v-if="warning.source.includes('无人机')"><VideoCamera /></el-icon>
                      <el-icon v-else-if="warning.source.includes('无人船')"><Ship /></el-icon>
                      <el-icon v-else><Monitor /></el-icon>
                      <span>{{ warning.source }}</span>
                    </div>
                  </div>

                  <div class="evidence-tags" v-if="warning.evidenceTypes && warning.evidenceTypes.length > 0">
                    <el-tag v-for="(evidence, idx) in warning.evidenceTypes" :key="idx" size="small" type="info" class="evidence-tag" @click="viewEvidence(warning, evidence)">
                      {{ evidence }}
                    </el-tag>
                  </div>
                </div>

                <div class="card-workflow">
                  <div class="workflow-progress">
                    <div class="progress-bar">
                      <div class="progress-step" :class="{ active: true, completed: warning.workflow.dispatched }">
                        <span class="step-icon">1</span>
                        <span class="step-label">派单</span>
                      </div>
                      <div class="progress-line" :class="{ active: warning.workflow.dispatched }"></div>
                      <div class="progress-step" :class="{ active: warning.workflow.dispatched, completed: warning.workflow.handled }">
                        <span class="step-icon">2</span>
                        <span class="step-label">处置</span>
                      </div>
                      <div class="progress-line" :class="{ active: warning.workflow.handled }"></div>
                      <div class="progress-step" :class="{ active: warning.workflow.handled, completed: warning.workflow.feedbacked }">
                        <span class="step-icon">3</span>
                        <span class="step-label">反馈</span>
                      </div>
                      <div class="progress-line" :class="{ active: warning.workflow.feedbacked }"></div>
                      <div class="progress-step" :class="{ active: warning.workflow.feedbacked, completed: warning.workflow.archived }">
                        <span class="step-icon">4</span>
                        <span class="step-label">归档</span>
                      </div>
                    </div>
                  </div>

                  <div class="card-actions">
                    <el-dropdown trigger="click" @command="(cmd) => handleAction(cmd, warning)">
                      <el-button type="primary" size="small">
                        <el-icon><User /></el-icon>
                        智能派单
                        <el-icon class="el-icon--right"><ArrowDown /></el-icon>
                      </el-button>
                      <template #dropdown>
                        <el-dropdown-menu>
                          <el-dropdown-item command="dispatch" :icon="User">
                            智能派单
                          </el-dropdown-item>
                          <el-dropdown-item command="handle" :icon="Check">
                            一键处置
                          </el-dropdown-item>
                          <el-dropdown-item command="escalate" :icon="Top">
                            一键升级
                          </el-dropdown-item>
                          <el-dropdown-item command="analyze" :icon="Connection">
                            关联分析
                          </el-dropdown-item>
                        </el-dropdown-menu>
                      </template>
                    </el-dropdown>
                  </div>
                </div>
              </div>
            </div>

            <div class="card-pagination">
              <el-pagination
                v-model:current-page="currentPage"
                v-model:page-size="pageSize"
                :page-sizes="[10, 20, 50, 100]"
                :total="filteredWarnings.length"
                layout="total, sizes, prev, pager, next"
                small
                @size-change="handleSizeChange"
                @current-change="handlePageChange"
              />
            </div>
          </div>
        </div>
      </div>
    </div>

    <el-drawer v-model="showDetailDrawer" title="预警详情" direction="rtl" size="50%" class="detail-drawer">
      <div v-if="currentWarning" class="drawer-content">
        <div class="detail-header">
          <div class="header-left">
            <el-tag :type="getLevelType(currentWarning.level)" size="large">{{ currentWarning.levelText }}</el-tag>
            <el-tag :type="getStatusType(currentWarning.status)" size="large">{{ currentWarning.statusText }}</el-tag>
          </div>
          <div class="header-right">
            <el-button type="primary" size="small" @click="viewOnMap">
              <el-icon><Location /></el-icon>
              地图定位
            </el-button>
          </div>
        </div>

        <el-descriptions :column="2" border>
          <el-descriptions-item label="预警标题">{{ currentWarning.title }}</el-descriptions-item>
          <el-descriptions-item label="预警类型">{{ currentWarning.type }}</el-descriptions-item>
          <el-descriptions-item label="预警等级">{{ currentWarning.levelText }}</el-descriptions-item>
          <el-descriptions-item label="预警时间">{{ currentWarning.time }}</el-descriptions-item>
          <el-descriptions-item label="预警位置">{{ currentWarning.location }}</el-descriptions-item>
          <el-descriptions-item label="预警来源">{{ currentWarning.source }}</el-descriptions-item>
          <el-descriptions-item label="处置状态">{{ currentWarning.statusText }}</el-descriptions-item>
          <el-descriptions-item label="逾期时长" v-if="currentWarning.isOverdue">{{ currentWarning.overdueHours }}小时</el-descriptions-item>
        </el-descriptions>

        <div class="detail-section">
          <h4>预警描述</h4>
          <p>{{ currentWarning.description }}</p>
        </div>

        <div class="detail-section">
          <h4>处置流程</h4>
          <div class="workflow-detail">
            <div class="workflow-step" :class="{ active: currentWarning.workflow.dispatched, completed: true }">
              <div class="step-icon"><el-icon><User /></el-icon></div>
              <div class="step-content">
                <div class="step-title">派单</div>
                <div class="step-time" v-if="currentWarning.dispatchTime">{{ currentWarning.dispatchTime }}</div>
                <div class="step-operator" v-if="currentWarning.dispatcher">{{ currentWarning.dispatcher }}</div>
              </div>
            </div>
            <div class="workflow-step" :class="{ active: currentWarning.workflow.handled, completed: currentWarning.workflow.dispatched }">
              <div class="step-icon"><el-icon><Tools /></el-icon></div>
              <div class="step-content">
                <div class="step-title">处置</div>
                <div class="step-time" v-if="currentWarning.handleTime">{{ currentWarning.handleTime }}</div>
                <div class="step-operator" v-if="currentWarning.handler">{{ currentWarning.handler }}</div>
              </div>
            </div>
            <div class="workflow-step" :class="{ active: currentWarning.workflow.feedbacked, completed: currentWarning.workflow.handled }">
              <div class="step-icon"><el-icon><ChatDotRound /></el-icon></div>
              <div class="step-content">
                <div class="step-title">反馈</div>
                <div class="step-time" v-if="currentWarning.feedbackTime">{{ currentWarning.feedbackTime }}</div>
                <div class="step-operator" v-if="currentWarning.feedbacker">{{ currentWarning.feedbacker }}</div>
              </div>
            </div>
            <div class="workflow-step" :class="{ active: currentWarning.workflow.archived, completed: currentWarning.workflow.feedbacked }">
              <div class="step-icon"><el-icon><FolderChecked /></el-icon></div>
              <div class="step-content">
                <div class="step-title">归档</div>
                <div class="step-time" v-if="currentWarning.archiveTime">{{ currentWarning.archiveTime }}</div>
                <div class="step-operator" v-if="currentWarning.archiver">{{ currentWarning.archiver }}</div>
              </div>
            </div>
          </div>
        </div>

        <div class="detail-section">
          <h4>证据链</h4>
          <div class="evidence-list">
            <div class="evidence-item" v-for="(evidence, idx) in currentWarning.evidenceList" :key="idx" @click="previewEvidence(evidence)">
              <div class="evidence-icon">
                <el-icon v-if="evidence.type === 'image'"><Picture /></el-icon>
                <el-icon v-else-if="evidence.type === 'video'"><VideoPlay /></el-icon>
                <el-icon v-else><Document /></el-icon>
              </div>
              <div class="evidence-info">
                <div class="evidence-name">{{ evidence.name }}</div>
                <div class="evidence-meta">{{ evidence.time }}</div>
              </div>
              <div class="evidence-actions">
                <el-button type="primary" text size="small" @click.stop="previewEvidence(evidence)">
                  <el-icon><View /></el-icon>
                </el-button>
                <el-button type="success" text size="small" @click.stop="downloadEvidence(evidence)">
                  <el-icon><Download /></el-icon>
                </el-button>
              </div>
            </div>
          </div>
        </div>

        <div class="detail-section">
          <h4>相关数据</h4>
          <div class="related-data">
            <div class="data-grid">
              <div class="data-item">
                <span class="data-label">水质指标</span>
                <span class="data-value">{{ currentWarning.waterQuality || '-' }}</span>
              </div>
              <div class="data-item">
                <span class="data-label">温度</span>
                <span class="data-value">{{ currentWarning.temperature || '-' }}</span>
              </div>
              <div class="data-item">
                <span class="data-label">溶解氧</span>
                <span class="data-value">{{ currentWarning.do || '-' }}</span>
              </div>
              <div class="data-item">
                <span class="data-label">pH值</span>
                <span class="data-value">{{ currentWarning.ph || '-' }}</span>
              </div>
            </div>
          </div>
        </div>

        <div class="detail-section">
          <h4>相关设备</h4>
          <div class="device-list">
            <div class="device-item" v-for="(device, idx) in currentWarning.devices" :key="idx">
              <el-icon><Monitor /></el-icon>
              <span class="device-name">{{ device.name }}</span>
              <el-tag :type="device.status === 'online' ? 'success' : 'danger'" size="small">{{ device.status === 'online' ? '在线' : '离线' }}</el-tag>
            </div>
          </div>
        </div>

        <div class="drawer-footer">
          <el-button @click="showDetailDrawer = false">关闭</el-button>
          <el-button type="primary" @click="smartDispatch(currentWarning)">智能派单</el-button>
        </div>
      </div>
    </el-drawer>

    <el-drawer v-model="showDispatchDrawer" title="智能派单" direction="rtl" size="40%" class="dispatch-drawer">
      <div v-if="currentWarning" class="drawer-content">
        <div class="ai-recommendation">
          <div class="recommendation-title">
            <el-icon><Cpu /></el-icon>
            <span>AI智能推荐</span>
          </div>
          <p class="recommendation-text">根据预警类型、位置、人员状态自动推荐最优执法人员</p>
        </div>

        <div class="personnel-list">
          <div class="personnel-item" v-for="(person, idx) in recommendedPersonnel" :key="idx" :class="{ selected: selectedPersonnel === person.id }" @click="selectedPersonnel = person.id">
            <div class="person-info">
              <div class="person-name">{{ person.name }}</div>
              <div class="person-role">{{ person.role }}</div>
              <div class="person-distance">距离 {{ person.distance }}km</div>
            </div>
            <div class="person-score">
              <div class="score-value">{{ person.score }}</div>
              <div class="score-label">匹配度</div>
            </div>
          </div>
        </div>

        <el-form :model="dispatchForm" label-width="80px">
          <el-form-item label="优先级">
            <el-radio-group v-model="dispatchForm.priority">
              <el-radio label="high">高</el-radio>
              <el-radio label="medium">中</el-radio>
              <el-radio label="low">低</el-radio>
            </el-radio-group>
          </el-form-item>
          <el-form-item label="派单备注">
            <el-input v-model="dispatchForm.remark" type="textarea" :rows="3" placeholder="请输入派单备注..." />
          </el-form-item>
        </el-form>

        <div class="drawer-footer">
          <el-button @click="showDispatchDrawer = false">取消</el-button>
          <el-button type="primary" @click="submitDispatch">确认派单</el-button>
        </div>
      </div>
    </el-drawer>

    <el-drawer v-model="showHandleDrawer" title="一键处置" direction="rtl" size="40%" class="handle-drawer">
      <div v-if="currentWarning" class="drawer-content">
        <el-form :model="handleForm" label-width="100px">
          <el-form-item label="处置方式">
            <el-select v-model="handleForm.method">
              <el-option label="现场处置" value="onsite" />
              <el-option label="远程处置" value="remote" />
              <el-option label="协调处置" value="coordinate" />
            </el-select>
          </el-form-item>
          <el-form-item label="处置结果">
            <el-select v-model="handleForm.result">
              <el-option label="已解决" value="resolved" />
              <el-option label="处理中" value="processing" />
              <el-option label="需升级" value="escalate" />
            </el-select>
          </el-form-item>
          <el-form-item label="处置说明">
            <el-input v-model="handleForm.description" type="textarea" :rows="4" placeholder="请输入处置说明..." />
          </el-form-item>
          <el-form-item label="上传证据">
            <el-upload
              v-model:file-list="handleForm.files"
              action="#"
              list-type="picture-card"
              :auto-upload="false"
              multiple
            >
              <el-icon><Plus /></el-icon>
            </el-upload>
          </el-form-item>
        </el-form>

        <div class="drawer-footer">
          <el-button @click="showHandleDrawer = false">取消</el-button>
          <el-button type="success" @click="submitHandle">确认处置</el-button>
        </div>
      </div>
    </el-drawer>

    <el-dialog v-model="showEscalateDialog" title="一键升级" width="500px">
      <div class="escalate-content">
        <p>确认要将此预警升级到上级部门吗？</p>
        <div class="escalate-hint">升级后，该预警将由上级部门负责处置</div>
        <el-form :model="escalateForm" label-width="80px">
          <el-form-item label="升级原因">
            <el-input v-model="escalateForm.reason" type="textarea" :rows="3" placeholder="请输入升级原因..." />
          </el-form-item>
        </el-form>
      </div>
      <template #footer>
        <el-button @click="showEscalateDialog = false">取消</el-button>
        <el-button type="warning" @click="submitEscalate">确认升级</el-button>
      </template>
    </el-dialog>

    <el-dialog v-model="showEvidenceDialog" title="证据预览" width="800px">
      <div v-if="currentEvidence" class="evidence-preview">
        <div class="preview-header">
          <div class="preview-info">
            <span class="preview-name">{{ currentEvidence.name }}</span>
            <span class="preview-time">{{ currentEvidence.time }}</span>
          </div>
          <el-button type="success" @click="downloadEvidence(currentEvidence)">
            <el-icon><Download /></el-icon>
            下载
          </el-button>
        </div>
        <div class="preview-content">
          <el-image v-if="currentEvidence.type === 'image'" :src="currentEvidence.url" fit="contain" style="width: 100%; height: 400px" />
          <video v-else-if="currentEvidence.type === 'video'" :src="currentEvidence.url" controls style="width: 100%; height: 400px" />
          <div v-else class="document-preview">
            <el-icon><Document /></el-icon>
            <p>{{ currentEvidence.name }}</p>
          </div>
        </div>
      </div>
    </el-dialog>

    <el-dialog v-model="showDrillDownDialog" title="指标详情" width="700px">
      <div class="drill-down-content">
        <div class="drill-down-header">
          <div class="header-value" :style="{ color: drillDownData.color }">{{ drillDownData.value }}</div>
          <div class="header-trend" :class="drillDownData.trend > 0 ? 'up' : 'down'">
            <el-icon size="16"><ArrowUp v-if="drillDownData.trend > 0" /><ArrowDown v-else /></el-icon>
            <span>{{ Math.abs(drillDownData.trend).toFixed(3) }}%</span>
            <span class="trend-text">较上月</span>
          </div>
        </div>
        <div ref="drillDownChartRef" class="drill-down-chart"></div>
        <div class="drill-down-stats">
          <div class="stat-item" v-for="(stat, idx) in drillDownData.stats" :key="idx">
            <span class="stat-label">{{ stat.label }}</span>
            <span class="stat-value" :style="{ color: stat.color }">{{ stat.value }}</span>
          </div>
        </div>
      </div>
    </el-dialog>

    <el-dialog v-model="showUpgradeRulesDialog" title="预警自动升级规则配置" width="600px">
      <div class="upgrade-rules-content">
        <el-alert title="配置说明" type="info" :closable="false" style="margin-bottom: 16px">
          <template #default>
            <p>当预警在指定时间内未处置时，系统将自动升级到上级部门</p>
          </template>
        </el-alert>
        
        <el-form :model="upgradeRulesForm" label-width="120px">
          <el-form-item label="红色预警">
            <el-input-number v-model="upgradeRulesForm.red.hours" :min="1" :max="168" />
            <span style="margin-left: 8px">小时后自动升级</span>
            <el-switch v-model="upgradeRulesForm.red.autoUpgrade" style="margin-left: 16px" />
          </el-form-item>
          <el-form-item label="黄色预警">
            <el-input-number v-model="upgradeRulesForm.yellow.hours" :min="1" :max="168" />
            <span style="margin-left: 8px">小时后自动升级</span>
            <el-switch v-model="upgradeRulesForm.yellow.autoUpgrade" style="margin-left: 16px" />
          </el-form-item>
          <el-form-item label="蓝色预警">
            <el-input-number v-model="upgradeRulesForm.blue.hours" :min="1" :max="168" />
            <span style="margin-left: 8px">小时后自动升级</span>
            <el-switch v-model="upgradeRulesForm.blue.autoUpgrade" style="margin-left: 16px" />
          </el-form-item>
        </el-form>
      </div>
      <template #footer>
        <el-button @click="showUpgradeRulesDialog = false">取消</el-button>
        <el-button type="primary" @click="saveUpgradeRules">保存规则</el-button>
      </template>
    </el-dialog>

    <el-dialog v-model="showUpgradeHistoryDialog" title="预警升级历史" width="900px">
      <div class="upgrade-history-content">
        <el-table :data="upgradeHistory" stripe style="width: 100%">
          <el-table-column prop="time" label="升级时间" width="180" />
          <el-table-column prop="warningTitle" label="预警标题" width="200" show-overflow-tooltip />
          <el-table-column label="预警等级" width="100">
            <template #default="{ row }">
              <el-tag :type="row.warningLevel === 'red' ? 'danger' : row.warningLevel === 'yellow' ? 'warning' : 'info'" size="small">
                {{ row.warningLevel === 'red' ? '红色' : row.warningLevel === 'yellow' ? '黄色' : '蓝色' }}
              </el-tag>
            </template>
          </el-table-column>
          <el-table-column label="升级类型" width="100">
            <template #default="{ row }">
              <el-tag :type="row.type === '自动升级' ? 'warning' : 'primary'" size="small">
                {{ row.type }}
              </el-tag>
            </template>
          </el-table-column>
          <el-table-column prop="reason" label="升级原因" show-overflow-tooltip />
          <el-table-column prop="operator" label="操作人" width="100" />
        </el-table>
        <div class="history-pagination">
          <el-pagination
            v-model:current-page="currentPage"
            v-model:page-size="pageSize"
            :page-sizes="[10, 20, 50]"
            :total="upgradeHistory.length"
            layout="total, sizes, prev, pager, next"
            small
          />
        </div>
      </div>
    </el-dialog>

    <el-dialog v-model="showRelationAnalysisDialog" title="预警关联分析" width="900px">
      <div class="relation-analysis-content">
        <div class="current-warning">
          <el-alert title="当前预警" type="info" :closable="false">
            <template #default>
              <div class="warning-info">
                <span class="info-title">{{ currentWarning?.title }}</span>
                <span class="info-meta">{{ currentWarning?.location }} | {{ currentWarning?.type }} | {{ currentWarning?.time }}</span>
              </div>
            </template>
          </el-alert>
        </div>
        
        <div class="related-warnings">
          <h4>关联预警（{{ relatedWarnings.length }}）</h4>
          <el-table :data="relatedWarnings" stripe style="width: 100%">
            <el-table-column prop="title" label="预警标题" width="200" show-overflow-tooltip />
            <el-table-column prop="location" label="位置" width="150" show-overflow-tooltip />
            <el-table-column prop="type" label="类型" width="100" />
            <el-table-column prop="time" label="时间" width="160" />
            <el-table-column label="关联关系" width="200">
              <template #default="{ row }">
                <el-tag v-for="(tag, idx) in row.relationType" :key="idx" size="small" style="margin-right: 4px">
                  {{ tag }}
                </el-tag>
              </template>
            </el-table-column>
            <el-table-column label="操作" width="120">
              <template #default="{ row }">
                <el-button type="primary" text size="small" @click="viewEvidence(row, row.evidenceTypes[0])">
                  查看详情
                </el-button>
              </template>
            </el-table-column>
          </el-table>
        </div>
      </div>
      <template #footer>
        <el-button @click="showRelationAnalysisDialog = false">关闭</el-button>
      </template>
    </el-dialog>

    <el-dialog v-model="showRootCauseDialog" title="预警根因分析" width="1000px">
      <div class="root-cause-content">
        <div class="analysis-summary">
          <div class="summary-card">
            <div class="summary-value">42</div>
            <div class="summary-label">总预警数</div>
          </div>
          <div class="summary-card">
            <div class="summary-value">4</div>
            <div class="summary-label">主要根因</div>
          </div>
          <div class="summary-card">
            <div class="summary-value">85.7%</div>
            <div class="summary-label">可解决率</div>
          </div>
        </div>
        
        <div class="root-cause-list">
          <div class="cause-item" v-for="cause in rootCauseAnalysis" :key="cause.id">
            <div class="cause-header">
              <div class="cause-title">
                <span class="title-text">{{ cause.category }}</span>
                <el-tag :type="cause.trend === 'up' ? 'danger' : cause.trend === 'down' ? 'success' : 'info'" size="small">
                  {{ cause.trend === 'up' ? '上升' : cause.trend === 'down' ? '下降' : '稳定' }}
                </el-tag>
              </div>
              <div class="cause-stats">
                <span class="stat-count">{{ cause.count }}个</span>
                <span class="stat-percent">{{ cause.percentage }}%</span>
              </div>
            </div>
            
            <div class="cause-description">{{ cause.description }}</div>
            
            <div class="cause-suggestions">
              <div class="suggestion-title">建议措施：</div>
              <ul>
                <li v-for="(suggestion, idx) in cause.suggestions" :key="idx">{{ suggestion }}</li>
              </ul>
            </div>
          </div>
        </div>
      </div>
      <template #footer>
        <el-button @click="showRootCauseDialog = false">关闭</el-button>
        <el-button type="primary" @click="showRootCauseDialog = false">导出报告</el-button>
      </template>
    </el-dialog>

    <el-drawer v-model="showNotificationCenter" title="通知中心" direction="rtl" size="400px">
      <div class="notification-center-content">
        <div class="notification-header">
          <div class="notification-actions">
            <el-button size="small" @click="markAllNotificationsAsRead" :disabled="unreadNotifications === 0">
              全部已读
            </el-button>
            <el-button size="small" @click="clearAllNotifications" :disabled="notifications.length === 0">
              清空通知
            </el-button>
          </div>
        </div>
        
        <div class="notification-list">
          <div v-if="notifications.length === 0" class="empty-notifications">
            <el-icon><Bell /></el-icon>
            <p>暂无通知</p>
          </div>
          
          <div
            v-for="notification in notifications"
            :key="notification.id"
            class="notification-item"
            :class="{ unread: !notification.read }"
            @click="markNotificationAsRead(notification)"
          >
            <div class="notification-icon" :class="notification.level">
              <el-icon v-if="notification.level === 'red'"><WarningFilled /></el-icon>
              <el-icon v-else-if="notification.level === 'yellow'"><Warning /></el-icon>
              <el-icon v-else><InfoFilled /></el-icon>
            </div>
            
            <div class="notification-content">
              <div class="notification-title">{{ notification.title }}</div>
              <div class="notification-meta">
                <span class="meta-level">{{ notification.levelText }}</span>
                <span class="meta-location">{{ notification.location }}</span>
                <span class="meta-time">{{ notification.time }}</span>
              </div>
            </div>
            
            <div class="notification-actions">
              <el-button type="danger" text size="small" @click.stop="deleteNotification(notification)">
                <el-icon><Delete /></el-icon>
              </el-button>
            </div>
          </div>
        </div>
      </div>
    </el-drawer>

    <el-dialog v-model="showNotificationSettingsDialog" title="通知设置" width="600px">
      <div class="notification-settings-content">
        <el-form :model="notificationSettings" label-width="120px">
          <el-divider content-position="left">通知方式</el-divider>
          
          <el-form-item label="浏览器通知">
            <el-switch v-model="notificationSettings.browser" />
            <span style="margin-left: 8px; color: #909399; font-size: 12px;">
              需要浏览器权限
            </span>
          </el-form-item>
          
          <el-form-item label="声音提醒">
            <el-switch v-model="notificationSettings.sound" />
          </el-form-item>
          
          <el-form-item label="桌面通知">
            <el-switch v-model="notificationSettings.desktop" />
            <span style="margin-left: 8px; color: #909399; font-size: 12px;">
              需要应用权限
            </span>
          </el-form-item>
          
          <el-divider content-position="left">预警等级</el-divider>
          
          <el-form-item label="红色预警">
            <el-switch v-model="notificationSettings.red" />
            <span style="margin-left: 8px; color: #F56C6C; font-size: 12px;">
              高优先级
            </span>
          </el-form-item>
          
          <el-form-item label="黄色预警">
            <el-switch v-model="notificationSettings.yellow" />
            <span style="margin-left: 8px; color: #E6A23C; font-size: 12px;">
              中优先级
            </span>
          </el-form-item>
          
          <el-form-item label="蓝色预警">
            <el-switch v-model="notificationSettings.blue" />
            <span style="margin-left: 8px; color: #409EFF; font-size: 12px;">
              低优先级
            </span>
          </el-form-item>
          
          <el-divider content-position="left">其他设置</el-divider>
          
          <el-form-item label="自动升级通知">
            <el-switch v-model="notificationSettings.autoUpgrade" />
          </el-form-item>
          
          <el-form-item label="批量通知间隔">
            <el-input-number v-model="notificationSettings.batchInterval" :min="1" :max="60" />
            <span style="margin-left: 8px">秒</span>
          </el-form-item>
        </el-form>
      </div>
      <template #footer>
        <el-button @click="showNotificationSettingsDialog = false">取消</el-button>
        <el-button type="primary" @click="saveNotificationSettings">保存设置</el-button>
      </template>
    </el-dialog>

    <el-dialog v-model="showReportDialog" title="生成预警报表" width="600px">
      <div class="report-form-content">
        <el-form :model="reportForm" label-width="100px">
          <el-form-item label="报表类型">
            <el-select v-model="reportForm.type">
              <el-option label="日报表" value="daily" />
              <el-option label="周报表" value="weekly" />
              <el-option label="月报表" value="monthly" />
              <el-option label="自定义" value="custom" />
            </el-select>
          </el-form-item>
          
          <el-form-item label="时间范围">
            <el-date-picker v-model="reportForm.dateRange" type="daterange" range-separator="至" start-placeholder="开始日期" end-placeholder="结束日期" />
          </el-form-item>
          
          <el-form-item label="包含内容">
            <el-checkbox-group v-model="reportForm.includeCharts">
              <el-checkbox label="true">图表分析</el-checkbox>
            </el-checkbox-group>
            <el-checkbox-group v-model="reportForm.includeDetails">
              <el-checkbox label="true">详细数据</el-checkbox>
            </el-checkbox-group>
          </el-form-item>
          
          <el-form-item label="导出格式">
            <el-radio-group v-model="reportForm.format">
              <el-radio label="pdf">PDF</el-radio>
              <el-radio label="excel">Excel</el-radio>
            </el-radio-group>
          </el-form-item>
        </el-form>
      </div>
      <template #footer>
        <el-button @click="showReportDialog = false">取消</el-button>
        <el-button type="primary" @click="generateReport">生成报表</el-button>
      </template>
    </el-dialog>

    <el-dialog v-model="showReportPreviewDialog" title="报表预览" width="1000px" top="5vh">
      <div class="report-preview-content" v-if="reportPreview">
        <div class="report-header">
          <h2>{{ reportPreview.title }}</h2>
          <p class="report-period">统计周期：{{ reportPreview.period }}</p>
        </div>
        
        <div class="report-summary">
          <div class="summary-grid">
            <div class="summary-item">
              <span class="label">总预警数</span>
              <span class="value">{{ reportPreview.summary.total }}</span>
            </div>
            <div class="summary-item red">
              <span class="label">红色预警</span>
              <span class="value">{{ reportPreview.summary.red }}</span>
            </div>
            <div class="summary-item yellow">
              <span class="label">黄色预警</span>
              <span class="value">{{ reportPreview.summary.yellow }}</span>
            </div>
            <div class="summary-item blue">
              <span class="label">蓝色预警</span>
              <span class="value">{{ reportPreview.summary.blue }}</span>
            </div>
            <div class="summary-item">
              <span class="label">已处置</span>
              <span class="value">{{ reportPreview.summary.handled }}</span>
            </div>
            <div class="summary-item">
              <span class="label">逾期未处置</span>
              <span class="value">{{ reportPreview.summary.overdue }}</span>
            </div>
            <div class="summary-item">
              <span class="label">处置率</span>
              <span class="value">{{ reportPreview.summary.handleRate }}</span>
            </div>
            <div class="summary-item">
              <span class="label">平均处置时长</span>
              <span class="value">{{ reportPreview.summary.avgTime }}</span>
            </div>
          </div>
        </div>
        
        <div class="report-trends" v-if="reportForm.includeCharts">
          <h3>趋势分析</h3>
          <div class="trend-list">
            <div class="trend-item" v-for="trend in reportPreview.trends" :key="trend.name">
              <span class="trend-name">{{ trend.name }}</span>
              <span class="trend-value">{{ trend.value }}</span>
              <span class="trend-indicator" :class="trend.trend > 0 ? 'up' : trend.trend < 0 ? 'down' : 'stable'">
                <el-icon v-if="trend.trend > 0"><ArrowUp /></el-icon>
                <el-icon v-else-if="trend.trend < 0"><ArrowDown /></el-icon>
                <el-icon v-else><Minus /></el-icon>
                <span>{{ Math.abs(trend.trend).toFixed(1) }}%</span>
              </span>
            </div>
          </div>
        </div>
        
        <div class="report-details" v-if="reportForm.includeDetails">
          <h3>详细数据</h3>
          <el-table :data="reportPreview.details" stripe style="width: 100%">
            <el-table-column prop="title" label="预警标题" width="200" show-overflow-tooltip />
            <el-table-column prop="level" label="预警等级" width="100" />
            <el-table-column prop="type" label="预警类型" width="120" />
            <el-table-column prop="location" label="预警位置" width="150" show-overflow-tooltip />
            <el-table-column prop="time" label="预警时间" width="160" />
            <el-table-column prop="status" label="处置状态" width="100" />
            <el-table-column prop="source" label="预警来源" width="120" />
          </el-table>
        </div>
      </div>
      <template #footer>
        <el-button @click="showReportPreviewDialog = false">关闭</el-button>
        <el-button :icon="Printer" @click="printReport">打印</el-button>
        <el-button type="primary" :icon="Download" @click="exportReport">导出</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, computed, onMounted, onUnmounted, nextTick } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import * as echarts from 'echarts'
import {
  Search, Download, Refresh, ArrowDown, ArrowUp, WarningFilled, Warning,
  Clock, InfoFilled, CircleCheckFilled, RefreshRight, Timer,
  Location, VideoCamera, Ship, Monitor, User, Check, Top,
  ChatDotRound, FolderChecked, Picture, VideoPlay, Document,
  Cpu, Plus, Tools, View, Setting, Connection, Bell, Delete, Printer, Minus
} from '@element-plus/icons-vue'

const showFilterPanel = ref(false)
const selectedLevel = ref('all')
const selectedType = ref('all')
const selectedSource = ref('all')
const selectedStatus = ref('all')
const selectedRegion = ref('all')
const dateRange = ref([])
const searchKeyword = ref('')
const trendType = ref('day')
const trendFilter = ref('all')
const heatmapMode = ref('chart')
const efficiencyType = ref('time')
const showTypeDetail = ref(false)
const currentPage = ref(1)
const pageSize = ref(20)
const selectedWarnings = ref([])

const showDetailDrawer = ref(false)
const showDispatchDrawer = ref(false)
const showHandleDrawer = ref(false)
const showEscalateDialog = ref(false)
const showEvidenceDialog = ref(false)
const showDrillDownDialog = ref(false)
const showReportDialog = ref(false)
const showReportPreviewDialog = ref(false)

const currentWarning = ref(null)
const currentEvidence = ref(null)
const selectedPersonnel = ref(null)

const dispatchForm = ref({
  priority: 'high',
  remark: ''
})

const handleForm = ref({
  method: 'onsite',
  result: 'resolved',
  description: '',
  files: []
})

const escalateForm = ref({
  reason: ''
})

const upgradeRules = ref({
  red: { hours: 12, autoUpgrade: true },
  yellow: { hours: 24, autoUpgrade: true },
  blue: { hours: 48, autoUpgrade: false }
})

const upgradeHistory = ref([])

const showUpgradeRulesDialog = ref(false)
const showUpgradeHistoryDialog = ref(false)
const showRelationAnalysisDialog = ref(false)
const showRootCauseDialog = ref(false)
const showNotificationSettingsDialog = ref(false)
const showNotificationCenter = ref(false)

const upgradeRulesForm = ref({
  red: { hours: 12, autoUpgrade: true },
  yellow: { hours: 24, autoUpgrade: true },
  blue: { hours: 48, autoUpgrade: false }
})

const relatedWarnings = ref([])
const rootCauseAnalysis = ref([])
const notifications = ref([])
const unreadNotifications = ref(0)

const notificationSettings = ref({
  browser: true,
  sound: true,
  desktop: false,
  red: true,
  yellow: true,
  blue: false,
  autoUpgrade: true,
  batchInterval: 5
})

const reportForm = ref({
  type: 'daily',
  dateRange: [],
  includeCharts: true,
  includeDetails: true,
  format: 'pdf'
})

const reportPreview = ref({
  title: '',
  period: '',
  summary: {},
  trends: [],
  details: []
})

let notificationSound = null
let notificationTimer = null

const kpiData = ref({
  red: 12,
  yellow: 28,
  blue: 45,
  overdue: 3,
  handled: 156,
  avgHandleTime: 2.5,
  repeatRate: 8.5
})

const kpiTrends = ref({
  red: 2,
  yellow: -3,
  blue: 0,
  overdue: 1,
  handled: 15,
  time: 0.3,
  repeat: -1.2
})

const kpiYoys = ref({
  red: 5.2,
  yellow: -2.1,
  blue: 1.5,
  overdue: 8.3,
  handled: 12.5,
  repeat: -3.2
})

const handleRate = computed(() => {
  const total = kpiData.value.red + kpiData.value.yellow + kpiData.value.blue + kpiData.value.overdue
  return total > 0 ? ((kpiData.value.handled / total) * 100).toFixed(2) : 0
})

const sourceStats = ref({
  uav: 15,
  patrol: 8,
  usv: 12,
  monitor: 18,
  sensor: 25,
  camera: 22
})

const awsStats = ref({
  air: 23,
  water: 30,
  shore: 32
})

const awsPercent = computed(() => {
  const total = awsStats.value.air + awsStats.value.water + awsStats.value.shore
  return {
    air: total > 0 ? ((awsStats.value.air / total) * 100).toFixed(1) : 0,
    water: total > 0 ? ((awsStats.value.water / total) * 100).toFixed(1) : 0,
    shore: total > 0 ? ((awsStats.value.shore / total) * 100).toFixed(1) : 0
  }
})

const efficiencyStats = ref({
  avgTime: 2.5,
  minTime: 1.2,
  maxTime: 4.8,
  avgRepeat: 8.5,
  maxRepeat: 15.2,
  repeatCount: 13,
  avgRate: 92.5,
  maxRate: 98.3,
  minRate: 85.7
})

const drillDownData = ref({
  value: '',
  trend: 0,
  color: '',
  stats: []
})

const recommendedPersonnel = ref([
  { id: 1, name: '张三', role: '执法队长', distance: 2.5, score: 95 },
  { id: 2, name: '李四', role: '执法队员', distance: 3.2, score: 88 },
  { id: 3, name: '王五', role: '执法队员', distance: 4.1, score: 82 }
])

const warnings = ref([
  {
    id: 1,
    title: '水质异常预警',
    description: '南沙基地1号塘水质pH值异常，检测值为8.5，超出正常范围（6.5-8.0）',
    level: 'red',
    levelText: '红色预警',
    type: '水质预警',
    source: '岸基传感器',
    location: '恒兴南沙基地-1号塘',
    time: '2025-07-15 14:30',
    status: 'pending',
    statusText: '待处置',
    isOverdue: false,
    overdueHours: 0,
    workflow: { dispatched: false, handled: false, feedbacked: false, archived: false },
    evidenceTypes: ['水质数据', '监控截图'],
    evidenceList: [
      { type: 'image', name: '监控截图_202507151430.jpg', time: '2025-07-15 14:30', url: '' },
      { type: 'document', name: '水质检测报告.pdf', time: '2025-07-15 14:25', url: '' }
    ],
    waterQuality: 'pH:8.5',
    temperature: '28.5°C',
    do: '6.2mg/L',
    ph: '8.5',
    devices: [
      { name: '水质传感器-001', status: 'online' },
      { name: '监控摄像头-001', status: 'online' }
    ],
    selected: false
  },
  {
    id: 2,
    title: '违规养殖预警',
    description: '无人机巡查发现肇庆示范点存在违规养殖行为，疑似未经批准投放饲料',
    level: 'yellow',
    levelText: '黄色预警',
    type: '违规预警',
    source: '无人机识别',
    location: '肇庆示范点-3号塘',
    time: '2025-07-15 12:15',
    status: 'processing',
    statusText: '处理中',
    isOverdue: false,
    overdueHours: 0,
    workflow: { dispatched: true, handled: false, feedbacked: false, archived: false },
    dispatchTime: '2025-07-15 12:30',
    dispatcher: '张三',
    evidenceTypes: ['无人机影像', '违规记录'],
    evidenceList: [
      { type: 'image', name: '无人机影像_202507151215.jpg', time: '2025-07-15 12:15', url: '' },
      { type: 'document', name: '违规记录.docx', time: '2025-07-15 12:20', url: '' }
    ],
    devices: [{ name: '无人机-001', status: 'online' }],
    selected: false
  },
  {
    id: 3,
    title: '设备故障预警',
    description: '太二酸菜鱼基地无人船设备出现故障，无法正常进行水质采样',
    level: 'blue',
    levelText: '蓝色预警',
    type: '设备预警',
    source: '无人船采样',
    location: '太二酸菜鱼基地-2号塘',
    time: '2025-07-15 10:00',
    status: 'handled',
    statusText: '已处置',
    isOverdue: false,
    overdueHours: 0,
    workflow: { dispatched: true, handled: true, feedbacked: true, archived: true },
    dispatchTime: '2025-07-15 10:10',
    dispatcher: '李四',
    handleTime: '2025-07-15 11:30',
    handler: '李四',
    feedbackTime: '2025-07-15 12:00',
    feedbacker: '李四',
    archiveTime: '2025-07-15 12:30',
    archiver: '系统',
    evidenceTypes: ['故障报告'],
    evidenceList: [
      { type: 'document', name: '设备故障报告.pdf', time: '2025-07-15 10:05', url: '' }
    ],
    devices: [{ name: '无人船-002', status: 'offline' }],
    selected: false
  },
  {
    id: 4,
    title: '病害风险预警',
    description: '佛山顺德基地发现疑似病害症状，建议立即进行病害检测',
    level: 'red',
    levelText: '红色预警',
    type: '病害预警',
    source: '岸基摄像头',
    location: '佛山顺德基地-5号塘',
    time: '2025-07-14 18:00',
    status: 'pending',
    statusText: '待处置',
    isOverdue: true,
    overdueHours: 20,
    workflow: { dispatched: false, handled: false, feedbacked: false, archived: false },
    evidenceTypes: ['监控视频', '病害记录'],
    evidenceList: [
      { type: 'video', name: '监控视频_202507141800.mp4', time: '2025-07-14 18:00', url: '' },
      { type: 'document', name: '病害记录.docx', time: '2025-07-14 18:05', url: '' }
    ],
    devices: [{ name: '监控摄像头-003', status: 'online' }],
    selected: false
  }
])

const filteredWarnings = computed(() => {
  let result = [...warnings.value]
  if (selectedLevel.value !== 'all') {
    result = result.filter(w => w.level === selectedLevel.value)
  }
  if (selectedType.value !== 'all') {
    result = result.filter(w => w.type.includes(selectedType.value))
  }
  if (selectedSource.value !== 'all') {
    if (selectedSource.value === 'air') {
      result = result.filter(w => w.source.includes('无人机'))
    } else if (selectedSource.value === 'water') {
      result = result.filter(w => w.source.includes('无人船'))
    } else if (selectedSource.value === 'shore') {
      result = result.filter(w => w.source.includes('岸基'))
    }
  }
  if (selectedStatus.value !== 'all') {
    if (selectedStatus.value === 'overdue') {
      result = result.filter(w => w.isOverdue)
    } else {
      result = result.filter(w => w.status === selectedStatus.value)
    }
  }
  if (selectedRegion.value !== 'all') {
    const regionMap = { guangzhou: '南沙', foshan: '顺德', zhaoqing: '肇庆' }
    result = result.filter(w => w.location.includes(regionMap[selectedRegion.value]))
  }
  if (searchKeyword.value) {
    const keyword = searchKeyword.value.toLowerCase()
    result = result.filter(w =>
      w.title.toLowerCase().includes(keyword) ||
      w.description.toLowerCase().includes(keyword) ||
      w.location.toLowerCase().includes(keyword)
    )
  }
  return result
})

const paginatedWarnings = computed(() => {
  const start = (currentPage.value - 1) * pageSize.value
  const end = start + pageSize.value
  return filteredWarnings.value.slice(start, end)
})

let trendChart = null
let heatmapChart = null
let gisHeatmap = null
let typeChart = null
let awsChart = null
let efficiencyChart = null
let drillDownChart = null

const trendChartRef = ref(null)
const heatmapChartRef = ref(null)
const gisHeatmapRef = ref(null)
const typeChartRef = ref(null)
const awsChartRef = ref(null)
const efficiencyChartRef = ref(null)
const drillDownChartRef = ref(null)

const getFilterSummary = () => {
  const parts = []
  if (selectedLevel.value !== 'all') parts.push(`等级:${selectedLevel.value === 'red' ? '红色' : selectedLevel.value === 'yellow' ? '黄色' : '蓝色'}`)
  if (selectedType.value !== 'all') parts.push(`类型:${selectedType.value === 'water' ? '水质' : selectedType.value === 'disease' ? '病害' : selectedType.value === 'violation' ? '违规' : '设备'}`)
  if (selectedSource.value !== 'all') parts.push(`来源:${selectedSource.value === 'air' ? '空基' : selectedSource.value === 'water' ? '水基' : '岸基'}`)
  if (selectedStatus.value !== 'all') parts.push(`状态:${selectedStatus.value === 'pending' ? '待处置' : selectedStatus.value === 'processing' ? '处理中' : selectedStatus.value === 'handled' ? '已处置' : '逾期'}`)
  return parts.length > 0 ? parts.join(' | ') : '全部预警'
}

const getLevelType = (level) => {
  return level === 'red' ? 'danger' : level === 'yellow' ? 'warning' : 'info'
}

const getStatusType = (status) => {
  return status === 'pending' ? 'warning' : status === 'processing' ? 'primary' : status === 'handled' ? 'success' : 'danger'
}

const getSourceClass = (source) => {
  if (source.includes('无人机')) return 'source-air'
  if (source.includes('无人船')) return 'source-water'
  return 'source-shore'
}

const handleCardSelection = (warning) => {
  if (warning.selected) {
    selectedWarnings.value.push(warning.id)
  } else {
    const index = selectedWarnings.value.indexOf(warning.id)
    if (index > -1) selectedWarnings.value.splice(index, 1)
  }
}

const handleAction = (command, warning) => {
  currentWarning.value = warning
  if (command === 'dispatch') {
    showDispatchDrawer.value = true
  } else if (command === 'handle') {
    showHandleDrawer.value = true
  } else if (command === 'escalate') {
    showEscalateDialog.value = true
  } else if (command === 'analyze') {
    analyzeRelatedWarnings(warning)
  }
}

const handleBatchAction = (command) => {
  if (command === 'dispatch') {
    ElMessage.success(`已批量派单${selectedWarnings.value.length}个预警`)
  } else if (command === 'read') {
    ElMessage.success(`已批量标记${selectedWarnings.value.length}个预警为已读`)
  } else if (command === 'export') {
    ElMessage.success(`已批量导出${selectedWarnings.value.length}个预警的证据`)
  }
}

const smartDispatch = (warning) => {
  currentWarning.value = warning
  showDispatchDrawer.value = true
}

const submitDispatch = () => {
  ElMessage.success('派单成功')
  showDispatchDrawer.value = false
  const warning = warnings.value.find(w => w.id === currentWarning.value.id)
  if (warning) {
    warning.workflow.dispatched = true
    warning.status = 'processing'
    warning.statusText = '处理中'
    warning.dispatcher = recommendedPersonnel.value.find(p => p.id === selectedPersonnel.value)?.name || '系统'
    warning.dispatchTime = new Date().toLocaleString('zh-CN', { hour12: false })
  }
}

const submitHandle = () => {
  ElMessage.success('处置成功')
  showHandleDrawer.value = false
  const warning = warnings.value.find(w => w.id === currentWarning.value.id)
  if (warning) {
    warning.workflow.handled = true
    warning.workflow.feedbacked = true
    warning.workflow.archived = true
    warning.status = 'handled'
    warning.statusText = '已处置'
    warning.handler = '当前用户'
    warning.handleTime = new Date().toLocaleString('zh-CN', { hour12: false })
    warning.feedbackTime = new Date().toLocaleString('zh-CN', { hour12: false })
    warning.archiveTime = new Date().toLocaleString('zh-CN', { hour12: false })
  }
}

const submitEscalate = () => {
  ElMessage.success('升级成功')
  showEscalateDialog.value = false
  const warning = warnings.value.find(w => w.id === currentWarning.value.id)
  if (warning) {
    warning.workflow.dispatched = true
    warning.status = 'processing'
    warning.statusText = '处理中'
    recordUpgrade(warning, '手动升级', escalateForm.value.reason)
  }
}

const checkAutoUpgrade = () => {
  const now = new Date()
  warnings.value.forEach(warning => {
    if (warning.status === 'pending' && !warning.workflow.dispatched) {
      const warningTime = new Date(warning.time)
      const hoursElapsed = (now - warningTime) / (1000 * 60 * 60)
      
      const rule = upgradeRules.value[warning.level]
      if (rule && rule.autoUpgrade && hoursElapsed >= rule.hours) {
        autoUpgradeWarning(warning, hoursElapsed)
      }
    }
  })
}

const autoUpgradeWarning = (warning, hoursElapsed) => {
  warning.workflow.dispatched = true
  warning.status = 'processing'
  warning.statusText = '处理中（自动升级）'
  warning.dispatcher = '系统自动'
  warning.dispatchTime = new Date().toLocaleString('zh-CN', { hour12: false })
  
  recordUpgrade(warning, '自动升级', `逾期${hoursElapsed.toFixed(1)}小时，自动升级到上级部门`)
  
  ElMessage.warning({
    message: `预警"${warning.title}"已自动升级到上级部门`,
    duration: 5000
  })
}

const recordUpgrade = (warning, type, reason) => {
  upgradeHistory.value.unshift({
    id: Date.now(),
    warningId: warning.id,
    warningTitle: warning.title,
    warningLevel: warning.level,
    type,
    reason,
    time: new Date().toLocaleString('zh-CN', { hour12: false }),
    operator: type === '自动升级' ? '系统' : '当前用户'
  })
}

const saveUpgradeRules = () => {
  upgradeRules.value = { ...upgradeRulesForm.value }
  showUpgradeRulesDialog.value = false
  ElMessage.success('升级规则已保存')
}

const openUpgradeRules = () => {
  upgradeRulesForm.value = { ...upgradeRules.value }
  showUpgradeRulesDialog.value = true
}

const analyzeRelatedWarnings = (warning) => {
  currentWarning.value = warning
  relatedWarnings.value = warnings.value.filter(w => {
    if (w.id === warning.id) return false
    
    const locationMatch = w.location === warning.location
    const typeMatch = w.type === warning.type
    const sourceMatch = w.source === warning.source
    const timeMatch = Math.abs(new Date(w.time) - new Date(warning.time)) < 24 * 60 * 60 * 1000
    
    return locationMatch || typeMatch || sourceMatch || timeMatch
  }).map(w => ({
    ...w,
    relationType: []
  }))
  
  relatedWarnings.value.forEach(w => {
    if (w.location === warning.location) w.relationType.push('同区域')
    if (w.type === warning.type) w.relationType.push('同类型')
    if (w.source === warning.source) w.relationType.push('同来源')
    if (Math.abs(new Date(w.time) - new Date(warning.time)) < 24 * 60 * 60 * 1000) w.relationType.push('相近时间')
  })
  
  showRelationAnalysisDialog.value = true
}

const analyzeRootCause = () => {
  rootCauseAnalysis.value = [
    {
      id: 1,
      category: '水质问题',
      count: 15,
      percentage: 35.7,
      trend: 'up',
      description: '近期水质预警数量增加，可能与季节变化有关',
      suggestions: ['加强水质监测频率', '检查水源质量', '调整养殖密度']
    },
    {
      id: 2,
      category: '设备故障',
      count: 8,
      percentage: 19.0,
      trend: 'down',
      description: '设备预警数量有所下降，维护工作效果显著',
      suggestions: ['继续定期维护', '更新老旧设备', '加强设备巡检']
    },
    {
      id: 3,
      category: '违规行为',
      count: 12,
      percentage: 28.6,
      trend: 'up',
      description: '违规预警数量增加，需要加强监管力度',
      suggestions: ['增加巡查频次', '完善监控覆盖', '加强宣传教育']
    },
    {
      id: 4,
      category: '病害风险',
      count: 7,
      percentage: 16.7,
      trend: 'stable',
      description: '病害预警数量保持稳定，防控措施有效',
      suggestions: ['持续监测', '预防性用药', '隔离病鱼']
    }
  ]
  
  showRootCauseDialog.value = true
}

const viewEvidence = (warning, evidenceType) => {
  currentWarning.value = warning
  const evidence = warning.evidenceList.find(e => e.name.includes(evidenceType))
  if (evidence) {
    currentEvidence.value = evidence
    showEvidenceDialog.value = true
  }
}

const previewEvidence = (evidence) => {
  currentEvidence.value = evidence
  showEvidenceDialog.value = true
}

const downloadEvidence = (evidence) => {
  ElMessage.success(`正在下载: ${evidence.name}`)
}

const viewOnMap = () => {
  ElMessage.info('在地图上定位预警位置')
}

const drillDownKpi = (type) => {
  const data = {
    red: {
      value: kpiData.value.red,
      trend: kpiTrends.value.red,
      color: '#F56C6C',
      stats: [
        { label: '今日新增', value: '2', color: '#F56C6C' },
        { label: '本周累计', value: '15', color: '#F56C6C' },
        { label: '处置中', value: '8', color: '#E6A23C' },
        { label: '已处置', value: '5', color: '#67C23A' }
      ]
    },
    yellow: {
      value: kpiData.value.yellow,
      trend: kpiTrends.value.yellow,
      color: '#E6A23C',
      stats: [
        { label: '今日新增', value: '3', color: '#E6A23C' },
        { label: '本周累计', value: '28', color: '#E6A23C' },
        { label: '处置中', value: '12', color: '#E6A23C' },
        { label: '已处置', value: '13', color: '#67C23A' }
      ]
    },
    blue: {
      value: kpiData.value.blue,
      trend: kpiTrends.value.blue,
      color: '#409EFF',
      stats: [
        { label: '今日新增', value: '5', color: '#409EFF' },
        { label: '本周累计', value: '45', color: '#409EFF' },
        { label: '处置中', value: '18', color: '#E6A23C' },
        { label: '已处置', value: '22', color: '#67C23A' }
      ]
    },
    overdue: {
      value: kpiData.value.overdue,
      trend: kpiTrends.value.overdue,
      color: '#F56C6C',
      stats: [
        { label: '红色预警', value: '2', color: '#F56C6C' },
        { label: '黄色预警', value: '1', color: '#E6A23C' },
        { label: '平均逾期', value: '18h', color: '#F56C6C' }
      ]
    },
    handled: {
      value: kpiData.value.handled,
      trend: kpiTrends.value.handled,
      color: '#67C23A',
      stats: [
        { label: '今日处置', value: '23', color: '#67C23A' },
        { label: '本周处置', value: '156', color: '#67C23A' },
        { label: '处置率', value: '92.5%', color: '#67C23A' }
      ]
    },
    repeat: {
      value: kpiData.value.repeatRate + '%',
      trend: kpiTrends.value.repeat,
      color: '#909399',
      stats: [
        { label: '重复预警数', value: '13', color: '#909399' },
        { label: '最高重复', value: '3次', color: '#F56C6C' },
        { label: '主要类型', value: '水质预警', color: '#409EFF' }
      ]
    },
    time: {
      value: kpiData.value.avgHandleTime + 'h',
      trend: kpiTrends.value.time,
      color: '#409EFF',
      stats: [
        { label: '最短时长', value: '1.2h', color: '#67C23A' },
        { label: '最长时长', value: '4.8h', color: '#F56C6C' },
        { label: '效率提升', value: '15%', color: '#67C23A' }
      ]
    }
  }
  drillDownData.value = data[type]
  showDrillDownDialog.value = true
  setTimeout(() => initDrillDownChart(type), 100)
}

const filterBySource = (source) => {
  if (source === 'uav' || source === 'patrol' || source === 'air') {
    selectedSource.value = 'air'
  } else if (source === 'usv' || source === 'monitor' || source === 'water') {
    selectedSource.value = 'water'
  } else if (source === 'sensor' || source === 'camera' || source === 'shore') {
    selectedSource.value = 'shore'
  }
  applyFilters()
}

const applyFilters = () => {
  currentPage.value = 1
  ElMessage.success('筛选已应用')
}

const resetFilters = () => {
  selectedLevel.value = 'all'
  selectedType.value = 'all'
  selectedSource.value = 'all'
  selectedStatus.value = 'all'
  selectedRegion.value = 'all'
  dateRange.value = []
  searchKeyword.value = ''
  currentPage.value = 1
  ElMessage.info('筛选已重置')
}

const refreshData = () => {
  ElMessage.success('数据已刷新')
}

const batchExport = () => {
  ElMessage.success('正在导出预警数据...')
}

const handleSizeChange = (size) => {
  pageSize.value = size
  currentPage.value = 1
}

const handlePageChange = (page) => {
  currentPage.value = page
}

const updateTrendChart = () => {
  if (trendChart) {
    trendChart.resize()
  }
}

const updateEfficiencyChart = () => {
  if (efficiencyChart) {
    efficiencyChart.resize()
  }
}

const initTrendChart = () => {
  if (!trendChartRef.value) return
  trendChart = echarts.init(trendChartRef.value)
  const option = {
    tooltip: {
      trigger: 'axis',
      backgroundColor: 'rgba(13, 35, 57, 0.95)',
      borderColor: 'rgba(64, 158, 255, 0.3)',
      textStyle: { color: '#fff', fontSize: 11 }
    },
    legend: {
      data: ['红色预警', '黄色预警', '蓝色预警'],
      textStyle: { color: '#c0c4cc', fontSize: 10 },
      itemWidth: 10,
      itemHeight: 10
    },
    grid: { left: '3%', right: '4%', bottom: '3%', top: '15%', containLabel: true },
    xAxis: {
      type: 'category',
      data: ['7/9', '7/10', '7/11', '7/12', '7/13', '7/14', '7/15'],
      axisLine: { lineStyle: { color: 'rgba(64, 158, 255, 0.2)' } },
      axisLabel: { color: '#909399', fontSize: 10 }
    },
    yAxis: {
      type: 'value',
      axisLine: { show: false },
      splitLine: { lineStyle: { color: 'rgba(64, 158, 255, 0.1)' } },
      axisLabel: { color: '#909399', fontSize: 10 }
    },
    series: [
      {
        name: '红色预警',
        type: 'line',
        smooth: true,
        data: [2, 3, 1, 4, 2, 3, 2],
        lineStyle: { color: '#F56C6C', width: 2 },
        itemStyle: { color: '#F56C6C' },
        areaStyle: {
          color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
            { offset: 0, color: 'rgba(245, 108, 108, 0.3)' },
            { offset: 1, color: 'rgba(245, 108, 108, 0.02)' }
          ])
        }
      },
      {
        name: '黄色预警',
        type: 'line',
        smooth: true,
        data: [5, 4, 6, 5, 4, 3, 4],
        lineStyle: { color: '#E6A23C', width: 2 },
        itemStyle: { color: '#E6A23C' },
        areaStyle: {
          color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
            { offset: 0, color: 'rgba(230, 162, 60, 0.3)' },
            { offset: 1, color: 'rgba(230, 162, 60, 0.02)' }
          ])
        }
      },
      {
        name: '蓝色预警',
        type: 'line',
        smooth: true,
        data: [8, 7, 9, 8, 7, 6, 7],
        lineStyle: { color: '#409EFF', width: 2 },
        itemStyle: { color: '#409EFF' },
        areaStyle: {
          color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
            { offset: 0, color: 'rgba(64, 158, 255, 0.3)' },
            { offset: 1, color: 'rgba(64, 158, 255, 0.02)' }
          ])
        }
      }
    ]
  }
  trendChart.setOption(option)
  trendChart.on('click', (params) => {
    ElMessage.info(`已筛选${params.name}的预警数据`)
  })
}

const initHeatmapChart = () => {
  if (!heatmapChartRef.value) return
  heatmapChart = echarts.init(heatmapChartRef.value)
  const data = []
  const regions = ['广州', '佛山', '肇庆', '东莞', '深圳']
  const districts = ['南沙区', '顺德区', '端州区', '塘厦镇', '宝安区']
  for (let i = 0; i < 5; i++) {
    for (let j = 0; j < 5; j++) {
      data.push([i, j, Math.floor(Math.random() * 100)])
    }
  }
  const option = {
    tooltip: {
      position: 'top',
      backgroundColor: 'rgba(13, 35, 57, 0.95)',
      borderColor: 'rgba(64, 158, 255, 0.3)',
      textStyle: { color: '#fff', fontSize: 11 }
    },
    grid: { left: '10%', right: '5%', top: '10%', bottom: '25%', containLabel: true },
    xAxis: {
      type: 'category',
      data: regions,
      axisLine: { lineStyle: { color: 'rgba(64, 158, 255, 0.2)' } },
      axisLabel: { color: '#909399', fontSize: 9 },
      axisTick: { show: false }
    },
    yAxis: {
      type: 'category',
      data: districts,
      axisLine: { lineStyle: { color: 'rgba(64, 158, 255, 0.2)' } },
      axisLabel: { color: '#909399', fontSize: 9 },
      axisTick: { show: false }
    },
    visualMap: {
      min: 0,
      max: 100,
      calculable: false,
      orient: 'horizontal',
      left: 'center',
      bottom: '5%',
      itemWidth: 8,
      itemHeight: 50,
      textStyle: { color: '#909399', fontSize: 9 },
      inRange: { color: ['#0d2339', '#409EFF', '#67C23A'] }
    },
    series: [{
      name: '预警分布',
      type: 'heatmap',
      data: data,
      label: { show: false },
      itemStyle: { borderColor: 'rgba(64, 158, 255, 0.1)', borderWidth: 1 },
      emphasis: { itemStyle: { shadowBlur: 10, shadowColor: 'rgba(64, 158, 255, 0.5)' } }
    }]
  }
  heatmapChart.setOption(option)
  heatmapChart.on('click', (params) => {
    ElMessage.info(`已筛选${params.name}的预警数据`)
  })
}

const initTypeChart = () => {
  if (!typeChartRef.value) return
  typeChart = echarts.init(typeChartRef.value)
  const option = {
    tooltip: {
      trigger: 'item',
      backgroundColor: 'rgba(13, 35, 57, 0.95)',
      borderColor: 'rgba(64, 158, 255, 0.3)',
      textStyle: { color: '#fff', fontSize: 11 }
    },
    legend: {
      orient: 'vertical',
      right: '5%',
      top: 'center',
      textStyle: { color: '#c0c4cc', fontSize: 10 },
      itemWidth: 10,
      itemHeight: 10
    },
    series: [{
      name: '预警类型',
      type: 'pie',
      radius: ['40%', '70%'],
      center: ['35%', '50%'],
      avoidLabelOverlap: false,
      itemStyle: {
        borderRadius: 4,
        borderColor: 'rgba(13, 35, 57, 0.8)',
        borderWidth: 2
      },
      label: { show: false },
      emphasis: {
        label: { show: true, fontSize: 11, fontWeight: 'bold', color: '#fff' }
      },
      labelLine: { show: false },
      data: [
        { value: 35, name: '水质预警', itemStyle: { color: '#409EFF' } },
        { value: 25, name: '病害预警', itemStyle: { color: '#67C23A' } },
        { value: 20, name: '违规预警', itemStyle: { color: '#E6A23C' } },
        { value: 20, name: '设备预警', itemStyle: { color: '#F56C6C' } }
      ]
    }]
  }
  typeChart.setOption(option)
  typeChart.on('click', (params) => {
    ElMessage.info(`已筛选${params.name}数据`)
  })
}

const initAwsChart = () => {
  if (!awsChartRef.value) return
  awsChart = echarts.init(awsChartRef.value)
  const option = {
    tooltip: {
      trigger: 'item',
      backgroundColor: 'rgba(13, 35, 57, 0.95)',
      borderColor: 'rgba(64, 158, 255, 0.3)',
      textStyle: { color: '#fff', fontSize: 11 }
    },
    series: [{
      name: '空-水-岸预警',
      type: 'pie',
      radius: ['50%', '75%'],
      center: ['50%', '50%'],
      avoidLabelOverlap: false,
      itemStyle: {
        borderRadius: 6,
        borderColor: 'rgba(13, 35, 57, 0.8)',
        borderWidth: 2
      },
      label: {
        show: true,
        position: 'center',
        formatter: '{total|85}',
        rich: {
          total: { fontSize: 20, fontWeight: 'bold', color: '#fff' }
        }
      },
      emphasis: {
        label: { show: true, fontSize: 12, fontWeight: 'bold', color: '#fff' }
      },
      labelLine: { show: false },
      data: [
        { value: 23, name: '空基', itemStyle: { color: '#9b59b6' } },
        { value: 30, name: '水基', itemStyle: { color: '#3498db' } },
        { value: 32, name: '岸基', itemStyle: { color: '#2ecc71' } }
      ]
    }]
  }
  awsChart.setOption(option)
  awsChart.on('click', (params) => {
    filterBySource(params.name === '空基' ? 'air' : params.name === '水基' ? 'water' : 'shore')
  })
}

const initEfficiencyChart = () => {
  if (!efficiencyChartRef.value) return
  efficiencyChart = echarts.init(efficiencyChartRef.value)
  const option = {
    tooltip: {
      trigger: 'axis',
      backgroundColor: 'rgba(13, 35, 57, 0.95)',
      borderColor: 'rgba(64, 158, 255, 0.3)',
      textStyle: { color: '#fff', fontSize: 11 }
    },
    grid: { left: '3%', right: '4%', bottom: '3%', top: '10%', containLabel: true },
    xAxis: {
      type: 'category',
      data: ['周一', '周二', '周三', '周四', '周五', '周六', '周日'],
      axisLine: { lineStyle: { color: 'rgba(64, 158, 255, 0.2)' } },
      axisLabel: { color: '#909399', fontSize: 9 }
    },
    yAxis: {
      type: 'value',
      axisLine: { show: false },
      splitLine: { lineStyle: { color: 'rgba(64, 158, 255, 0.1)' } },
      axisLabel: { color: '#909399', fontSize: 9 }
    },
    series: [{
      name: '处置时长',
      type: 'bar',
      barWidth: '40%',
      data: [2.5, 2.8, 2.3, 2.6, 2.4, 2.1, 2.2],
      itemStyle: {
        borderRadius: [4, 4, 0, 0],
        color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
          { offset: 0, color: '#409EFF' },
          { offset: 1, color: 'rgba(64, 158, 255, 0.3)' }
        ])
      }
    }]
  }
  efficiencyChart.setOption(option)
}

const initDrillDownChart = (type) => {
  if (!drillDownChartRef.value) return
  drillDownChart = echarts.init(drillDownChartRef.value)
  const option = {
    tooltip: {
      trigger: 'axis',
      backgroundColor: 'rgba(13, 35, 57, 0.95)',
      borderColor: 'rgba(64, 158, 255, 0.3)',
      textStyle: { color: '#fff', fontSize: 11 }
    },
    grid: { left: '3%', right: '4%', bottom: '3%', top: '10%', containLabel: true },
    xAxis: {
      type: 'category',
      data: ['1月', '2月', '3月', '4月', '5月', '6月'],
      axisLine: { lineStyle: { color: 'rgba(64, 158, 255, 0.2)' } },
      axisLabel: { color: '#909399', fontSize: 10 }
    },
    yAxis: {
      type: 'value',
      axisLine: { show: false },
      splitLine: { lineStyle: { color: 'rgba(64, 158, 255, 0.1)' } },
      axisLabel: { color: '#909399', fontSize: 10 }
    },
    series: [{
      name: '趋势',
      type: 'line',
      smooth: true,
      data: [10, 12, 8, 15, 11, 12],
      lineStyle: { color: drillDownData.value.color, width: 2 },
      itemStyle: { color: drillDownData.value.color },
      areaStyle: {
        color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
          { offset: 0, color: drillDownData.value.color + '40' },
          { offset: 1, color: drillDownData.value.color + '05' }
        ])
      }
    }]
  }
  drillDownChart.setOption(option)
}

const initCharts = () => {
  setTimeout(() => {
    initTrendChart()
    initHeatmapChart()
    initTypeChart()
    initAwsChart()
    initEfficiencyChart()
  }, 300)
}

const handleResize = () => {
  trendChart?.resize()
  heatmapChart?.resize()
  typeChart?.resize()
  awsChart?.resize()
  efficiencyChart?.resize()
  drillDownChart?.resize()
}

let autoUpgradeTimer = null

onMounted(() => {
  initCharts()
  window.addEventListener('resize', handleResize)
  
  autoUpgradeTimer = setInterval(checkAutoUpgrade, 60000)
  checkAutoUpgrade()
  
  initNotifications()
  startNotificationCheck()
})

onUnmounted(() => {
  trendChart?.dispose()
  heatmapChart?.dispose()
  typeChart?.dispose()
  awsChart?.dispose()
  efficiencyChart?.dispose()
  drillDownChart?.dispose()
  window.removeEventListener('resize', handleResize)
  
  if (autoUpgradeTimer) {
    clearInterval(autoUpgradeTimer)
  }
  
  if (notificationTimer) {
    clearInterval(notificationTimer)
  }
})

const initNotifications = () => {
  if ('Notification' in window) {
    Notification.requestPermission().then(permission => {
      if (permission === 'granted') {
        console.log('Notification permission granted')
      }
    })
  }
}

const startNotificationCheck = () => {
  notificationTimer = setInterval(() => {
    checkNewWarnings()
  }, notificationSettings.value.batchInterval * 1000)
}

const checkNewWarnings = () => {
  const newWarnings = warnings.value.filter(w => {
    const warningTime = new Date(warning.time)
    const now = new Date()
    const minutesElapsed = (now - warningTime) / (1000 * 60)
    return minutesElapsed < notificationSettings.value.batchInterval
  })
  
  if (newWarnings.length > 0) {
    newWarnings.forEach(warning => {
      const shouldNotify = (warning.level === 'red' && notificationSettings.value.red) ||
                          (warning.level === 'yellow' && notificationSettings.value.yellow) ||
                          (warning.level === 'blue' && notificationSettings.value.blue)
      
      if (shouldNotify) {
        sendNotification(warning)
        addNotificationRecord(warning)
      }
    })
  }
}

const sendNotification = (warning) => {
  if (notificationSettings.value.browser && 'Notification' in window && Notification.permission === 'granted') {
    const notification = new Notification('新预警提醒', {
      body: `${warning.levelText}: ${warning.title}`,
      icon: '/favicon.ico',
      tag: `warning-${warning.id}`
    })
    
    notification.onclick = () => {
      window.focus()
      currentWarning.value = warning
      showDetailDrawer.value = true
      notification.close()
    }
  }
  
  if (notificationSettings.value.sound) {
    playNotificationSound()
  }
}

const playNotificationSound = () => {
  if (!notificationSound) {
    notificationSound = new Audio('/notification.mp3')
    notificationSound.volume = 0.5
  }
  
  try {
    notificationSound.play()
  } catch (error) {
    console.error('Failed to play notification sound:', error)
  }
}

const addNotificationRecord = (warning) => {
  const existingNotification = notifications.value.find(n => n.warningId === warning.id)
  if (!existingNotification) {
    notifications.value.unshift({
      id: Date.now(),
      warningId: warning.id,
      title: warning.title,
      level: warning.level,
      levelText: warning.levelText,
      location: warning.location,
      time: warning.time,
      read: false
    })
    unreadNotifications.value++
    
    ElMessage.warning({
      message: `收到新预警：${warning.title}`,
      duration: 5000
    })
  }
}

const markNotificationAsRead = (notification) => {
  notification.read = true
  unreadNotifications.value = Math.max(0, unreadNotifications.value - 1)
}

const markAllNotificationsAsRead = () => {
  notifications.value.forEach(n => n.read = true)
  unreadNotifications.value = 0
  ElMessage.success('已标记所有通知为已读')
}

const deleteNotification = (notification) => {
  const index = notifications.value.findIndex(n => n.id === notification.id)
  if (index > -1) {
    notifications.value.splice(index, 1)
    if (!notification.read) {
      unreadNotifications.value = Math.max(0, unreadNotifications.value - 1)
    }
  }
}

const clearAllNotifications = () => {
  ElMessageBox.confirm('确定要清空所有通知吗？', '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(() => {
    notifications.value = []
    unreadNotifications.value = 0
    ElMessage.success('已清空所有通知')
  }).catch(() => {})
}

const saveNotificationSettings = () => {
  localStorage.setItem('warningNotificationSettings', JSON.stringify(notificationSettings.value))
  showNotificationSettingsDialog.value = false
  ElMessage.success('通知设置已保存')
  
  if (notificationTimer) {
    clearInterval(notificationTimer)
    startNotificationCheck()
  }
}

const openNotificationSettings = () => {
  const savedSettings = localStorage.getItem('warningNotificationSettings')
  if (savedSettings) {
    try {
      notificationSettings.value = JSON.parse(savedSettings)
    } catch (error) {
      console.error('Failed to parse notification settings:', error)
    }
  }
  showNotificationSettingsDialog.value = true
}

const openReportDialog = () => {
  const today = new Date()
  const yesterday = new Date(today)
  yesterday.setDate(yesterday.getDate() - 1)
  
  reportForm.value.dateRange = [yesterday, today]
  showReportDialog.value = true
}

const generateReport = () => {
  if (!reportForm.value.dateRange || reportForm.value.dateRange.length !== 2) {
    ElMessage.warning('请选择报表时间范围')
    return
  }
  
  const [startDate, endDate] = reportForm.value.dateRange
  const period = `${startDate.toLocaleDateString('zh-CN')} - ${endDate.toLocaleDateString('zh-CN')}`
  
  reportPreview.value = {
    title: '预警管理报表',
    period,
    summary: {
      total: warnings.value.length,
      red: kpiData.value.red,
      yellow: kpiData.value.yellow,
      blue: kpiData.value.blue,
      handled: kpiData.value.handled,
      overdue: kpiData.value.overdue,
      handleRate: handleRate.value + '%',
      avgTime: kpiData.value.avgHandleTime + 'h'
    },
    trends: [
      { name: '红色预警', value: kpiData.value.red, trend: kpiTrends.value.red },
      { name: '黄色预警', value: kpiData.value.yellow, trend: kpiTrends.value.yellow },
      { name: '蓝色预警', value: kpiData.value.blue, trend: kpiTrends.value.blue }
    ],
    details: warnings.value.map(w => ({
      title: w.title,
      level: w.levelText,
      type: w.type,
      location: w.location,
      time: w.time,
      status: w.statusText,
      source: w.source
    }))
  }
  
  showReportDialog.value = false
  showReportPreviewDialog.value = true
}

const exportReport = () => {
  if (reportForm.value.format === 'pdf') {
    ElMessage.info('正在生成PDF报表...')
    setTimeout(() => {
      ElMessage.success('PDF报表已生成并下载')
    }, 2000)
  } else if (reportForm.value.format === 'excel') {
    ElMessage.info('正在生成Excel报表...')
    setTimeout(() => {
      ElMessage.success('Excel报表已生成并下载')
    }, 2000)
  }
}

const printReport = () => {
  window.print()
}
</script>

<style scoped lang="scss">
.warning-center {
  min-height: 100vh;
  background: linear-gradient(135deg, #0d2339 0%, #1a3a5c 50%, #0d2339 100%);
  padding: 16px;
  color: #fff;
}

.page-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 16px;
  padding: 12px 16px;
  background: rgba(13, 35, 57, 0.6);
  border-radius: 8px;
  border: 1px solid rgba(64, 158, 255, 0.2);
  backdrop-filter: blur(10px);
}

.header-left {
  display: flex;
  align-items: center;
  gap: 16px;
}

.page-title {
  margin: 0;
  font-size: 18px;
  font-weight: 600;
  background: linear-gradient(90deg, #409EFF, #67C23A);
  -webkit-background-clip: text;
  -webkit-text-fill-color: transparent;
  background-clip: text;
}

.filter-summary {
  display: flex;
  align-items: center;
  gap: 8px;
  font-size: 12px;
  color: #909399;
}

.filter-value {
  color: #409EFF;
}

.header-right {
  display: flex;
  gap: 8px;
}

.filter-panel {
  background: rgba(13, 35, 57, 0.6);
  border-radius: 8px;
  border: 1px solid rgba(64, 158, 255, 0.2);
  padding: 16px;
  margin-bottom: 16px;
  backdrop-filter: blur(10px);
}

.filter-row {
  display: flex;
  flex-wrap: wrap;
  gap: 12px;
  margin-bottom: 12px;
}

.filter-item {
  display: flex;
  flex-direction: column;
  gap: 4px;
  
  label {
    font-size: 11px;
    color: #909399;
  }
  
  :deep(.el-select) {
    width: 140px;
  }
  
  :deep(.el-date-editor) {
    width: 220px;
  }
}

.filter-actions {
  display: flex;
  justify-content: flex-end;
  gap: 8px;
}

.kpi-section {
  display: grid;
  grid-template-columns: repeat(7, 1fr);
  gap: 12px;
  margin-bottom: 16px;
}

.kpi-card {
  background: rgba(13, 35, 57, 0.6);
  border-radius: 8px;
  border: 1px solid rgba(64, 158, 255, 0.2);
  padding: 12px;
  cursor: pointer;
  transition: all 0.3s ease;
  backdrop-filter: blur(10px);
  
  &:hover {
    transform: translateY(-2px);
    border-color: rgba(64, 158, 255, 0.5);
    box-shadow: 0 4px 12px rgba(64, 158, 255, 0.2);
  }
  
  &.red { border-left: 3px solid #F56C6C; }
  &.yellow { border-left: 3px solid #E6A23C; }
  &.blue { border-left: 3px solid #409EFF; }
  &.overdue { border-left: 3px solid #F56C6C; }
  &.handled { border-left: 3px solid #67C23A; }
  &.repeat { border-left: 3px solid #909399; }
  &.time { border-left: 3px solid #409EFF; }
}

.kpi-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 8px;
}

.kpi-icon {
  width: 28px;
  height: 28px;
  border-radius: 6px;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 14px;
  
  .red & { background: rgba(245, 108, 108, 0.2); color: #F56C6C; }
  .yellow & { background: rgba(230, 162, 60, 0.2); color: #E6A23C; }
  .blue & { background: rgba(64, 158, 255, 0.2); color: #409EFF; }
  .overdue & { background: rgba(245, 108, 108, 0.2); color: #F56C6C; }
  .handled & { background: rgba(103, 194, 58, 0.2); color: #67C23A; }
  .repeat & { background: rgba(144, 147, 153, 0.2); color: #909399; }
  .time & { background: rgba(64, 158, 255, 0.2); color: #409EFF; }
}

.kpi-trend {
  display: flex;
  align-items: center;
  gap: 2px;
  font-size: 10px;
  padding: 2px 6px;
  border-radius: 4px;
  
  &.up {
    background: rgba(103, 194, 58, 0.2);
    color: #67C23A;
  }
  
  &.down {
    background: rgba(245, 108, 108, 0.2);
    color: #F56C6C;
  }
  
  &.danger {
    background: rgba(245, 108, 108, 0.2);
    color: #F56C6C;
  }
}

.kpi-content {
  .kpi-value {
    font-size: 20px;
    font-weight: 600;
    margin-bottom: 4px;
  }
  
  .kpi-label {
    font-size: 11px;
    color: #909399;
    margin-bottom: 4px;
  }
  
  .kpi-sub {
    font-size: 10px;
    color: #606266;
    margin-top: 2px;
    
    .up { color: #F56C6C; }
    .down { color: #67C23A; }
    .success { color: #67C23A; }
  }
}

.page-body {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 16px;
}

.left-section {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.right-section {
  display: flex;
  flex-direction: column;
}

.panel-card {
  background: rgba(13, 35, 57, 0.6);
  border-radius: 8px;
  border: 1px solid rgba(64, 158, 255, 0.2);
  backdrop-filter: blur(10px);
  overflow: hidden;
  
  &.full-height {
    height: 100%;
    display: flex;
    flex-direction: column;
  }
  
  &.glass-card {
    background: linear-gradient(135deg, rgba(13, 35, 57, 0.8) 0%, rgba(26, 58, 92, 0.6) 100%);
    border: 1px solid rgba(64, 158, 255, 0.3);
    box-shadow: 0 4px 16px rgba(0, 0, 0, 0.1);
  }
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 12px 16px;
  border-bottom: 1px solid rgba(64, 158, 255, 0.1);
  
  .title {
    font-size: 13px;
    font-weight: 600;
    color: #fff;
  }
  
  .header-actions {
    display: flex;
    align-items: center;
    gap: 8px;
  }
}

.card-body {
  padding: 12px;
  flex: 1;
  overflow: auto;
}

.chart-container {
  height: 160px;
  width: 100%;
}

.chart-hint {
  text-align: center;
  font-size: 10px;
  color: #909399;
  margin-top: 8px;
}

.gis-heatmap-container {
  height: 160px;
  width: 100%;
  background: rgba(64, 158, 255, 0.1);
  border-radius: 4px;
  display: flex;
  align-items: center;
  justify-content: center;
  color: #909399;
  font-size: 12px;
}

.type-legend {
  margin-top: 12px;
  padding-top: 12px;
  border-top: 1px solid rgba(64, 158, 255, 0.1);
}

.legend-group {
  margin-bottom: 8px;
  
  &:last-child {
    margin-bottom: 0;
  }
}

.legend-title {
  display: flex;
  align-items: center;
  gap: 6px;
  font-size: 11px;
  color: #c0c4cc;
  margin-bottom: 4px;
  
  .dot {
    width: 8px;
    height: 8px;
    border-radius: 50%;
    
    &.air { background: #9b59b6; }
    &.water { background: #3498db; }
    &.shore { background: #2ecc71; }
  }
}

.legend-items {
  display: flex;
  gap: 12px;
  padding-left: 20px;
  
  .item {
    font-size: 10px;
    color: #909399;
    cursor: pointer;
    transition: color 0.3s;
    
    &:hover {
      color: #409EFF;
    }
  }
}

.aws-summary {
  display: flex;
  gap: 8px;
  margin-top: 12px;
  padding-top: 12px;
  border-top: 1px solid rgba(64, 158, 255, 0.1);
}

.summary-item {
  flex: 1;
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 8px;
  background: rgba(64, 158, 255, 0.05);
  border-radius: 6px;
  cursor: pointer;
  transition: all 0.3s;
  
  &:hover {
    background: rgba(64, 158, 255, 0.1);
  }
  
  &.air .summary-icon { background: rgba(155, 89, 182, 0.2); color: #9b59b6; }
  &.water .summary-icon { background: rgba(52, 152, 219, 0.2); color: #3498db; }
  &.shore .summary-icon { background: rgba(46, 204, 113, 0.2); color: #2ecc71; }
}

.summary-icon {
  width: 28px;
  height: 28px;
  border-radius: 6px;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 14px;
}

.summary-content {
  flex: 1;
  
  .summary-value {
    font-size: 14px;
    font-weight: 600;
    color: #fff;
  }
  
  .summary-label {
    font-size: 10px;
    color: #909399;
  }
}

.summary-percent {
  font-size: 12px;
  font-weight: 600;
  color: #409EFF;
}

.efficiency-summary {
  display: flex;
  gap: 12px;
  margin-top: 12px;
  padding-top: 12px;
  border-top: 1px solid rgba(64, 158, 255, 0.1);
}

.summary-stat {
  flex: 1;
  text-align: center;
  
  .stat-label {
    display: block;
    font-size: 10px;
    color: #909399;
    margin-bottom: 4px;
  }
  
  .stat-value {
    display: block;
    font-size: 14px;
    font-weight: 600;
    color: #409EFF;
  }
}

.warning-card-list {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.warning-card {
  background: rgba(13, 35, 57, 0.4);
  border-radius: 8px;
  border: 1px solid rgba(64, 158, 255, 0.2);
  padding: 12px;
  transition: all 0.3s;
  
  &:hover {
    border-color: rgba(64, 158, 255, 0.4);
    background: rgba(13, 35, 57, 0.6);
  }
  
  &.selected {
    border-color: #409EFF;
    background: rgba(64, 158, 255, 0.1);
  }
}

.card-checkbox {
  margin-bottom: 8px;
}

.card-header-section {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 8px;
  padding-bottom: 8px;
  border-bottom: 1px solid rgba(64, 158, 255, 0.1);
  
  &.red .level-dot { background: #F56C6C; }
  &.yellow .level-dot { background: #E6A23C; }
  &.blue .level-dot { background: #409EFF; }
}

.level-badge {
  display: flex;
  align-items: center;
  gap: 6px;
  font-size: 11px;
  font-weight: 600;
  
  .level-dot {
    width: 8px;
    height: 8px;
    border-radius: 50%;
  }
}

.card-time {
  display: flex;
  align-items: center;
  gap: 4px;
  font-size: 10px;
  color: #909399;
}

.overdue-tag {
  background: rgba(245, 108, 108, 0.2);
  color: #F56C6C;
  padding: 1px 6px;
  border-radius: 4px;
  margin-left: 6px;
}

.card-content {
  margin-bottom: 12px;
}

.warning-title-row {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 6px;
}

.warning-title {
  margin: 0;
  font-size: 13px;
  font-weight: 600;
  color: #fff;
}

.warning-desc {
  margin: 0 0 8px;
  font-size: 11px;
  color: #c0c4cc;
  line-height: 1.5;
}

.warning-meta {
  display: flex;
  flex-wrap: wrap;
  gap: 12px;
  margin-bottom: 8px;
}

.meta-item {
  display: flex;
  align-items: center;
  gap: 4px;
  font-size: 10px;
  color: #909399;
  
  &.source-tag {
    padding: 2px 8px;
    border-radius: 4px;
    
    &.source-air {
      background: rgba(155, 89, 182, 0.2);
      color: #9b59b6;
    }
    
    &.source-water {
      background: rgba(52, 152, 219, 0.2);
      color: #3498db;
    }
    
    &.source-shore {
      background: rgba(46, 204, 113, 0.2);
      color: #2ecc71;
    }
  }
}

.evidence-tags {
  display: flex;
  gap: 6px;
  
  .evidence-tag {
    cursor: pointer;
    transition: all 0.3s;
    
    &:hover {
      background: rgba(64, 158, 255, 0.2);
      color: #409EFF;
    }
  }
}

.card-workflow {
  padding-top: 12px;
  border-top: 1px solid rgba(64, 158, 255, 0.1);
}

.workflow-progress {
  margin-bottom: 12px;
}

.progress-bar {
  display: flex;
  align-items: center;
  justify-content: space-between;
}

.progress-step {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 4px;
  
  .step-icon {
    width: 20px;
    height: 20px;
    border-radius: 50%;
    background: rgba(64, 158, 255, 0.2);
    color: #909399;
    display: flex;
    align-items: center;
    justify-content: center;
    font-size: 10px;
    transition: all 0.3s;
  }
  
  .step-label {
    font-size: 9px;
    color: #909399;
  }
  
  &.active .step-icon {
    background: rgba(64, 158, 255, 0.3);
    color: #409EFF;
  }
  
  &.completed .step-icon {
    background: rgba(103, 194, 58, 0.3);
    color: #67C23A;
  }
}

.progress-line {
  flex: 1;
  height: 2px;
  background: rgba(64, 158, 255, 0.2);
  margin: 0 4px;
  margin-bottom: 16px;
  
  &.active {
    background: linear-gradient(90deg, #67C23A, #409EFF);
  }
}

.card-actions {
  display: flex;
  justify-content: flex-end;
}

.card-pagination {
  margin-top: 12px;
  padding-top: 12px;
  border-top: 1px solid rgba(64, 158, 255, 0.1);
  display: flex;
  justify-content: center;
}

.drawer-content {
  padding: 16px;
}

.detail-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 16px;
}

.detail-section {
  margin-top: 20px;
  
  h4 {
    margin: 0 0 12px;
    font-size: 14px;
    font-weight: 600;
    color: #fff;
    padding-bottom: 8px;
    border-bottom: 1px solid rgba(64, 158, 255, 0.2);
  }
  
  p {
    margin: 0;
    font-size: 12px;
    color: #c0c4cc;
    line-height: 1.6;
  }
}

.workflow-detail {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.workflow-step {
  display: flex;
  gap: 12px;
  padding: 12px;
  background: rgba(64, 158, 255, 0.05);
  border-radius: 8px;
  border: 1px solid rgba(64, 158, 255, 0.1);
  
  .step-icon {
    width: 32px;
    height: 32px;
    border-radius: 50%;
    background: rgba(64, 158, 255, 0.2);
    color: #909399;
    display: flex;
    align-items: center;
    justify-content: center;
    font-size: 16px;
  }
  
  .step-content {
    flex: 1;
    
    .step-title {
      font-size: 12px;
      font-weight: 600;
      color: #fff;
      margin-bottom: 4px;
    }
    
    .step-time {
      font-size: 10px;
      color: #909399;
      margin-bottom: 2px;
    }
    
    .step-operator {
      font-size: 10px;
      color: #409EFF;
    }
  }
  
  &.active {
    border-color: rgba(64, 158, 255, 0.3);
    
    .step-icon {
      background: rgba(64, 158, 255, 0.3);
      color: #409EFF;
    }
  }
  
  &.completed {
    border-color: rgba(103, 194, 58, 0.3);
    
    .step-icon {
      background: rgba(103, 194, 58, 0.3);
      color: #67C23A;
    }
  }
}

.evidence-list {
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.evidence-item {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 10px;
  background: rgba(64, 158, 255, 0.05);
  border-radius: 6px;
  border: 1px solid rgba(64, 158, 255, 0.1);
  cursor: pointer;
  transition: all 0.3s;
  
  &:hover {
    border-color: rgba(64, 158, 255, 0.3);
    background: rgba(64, 158, 255, 0.1);
  }
}

.evidence-icon {
  width: 36px;
  height: 36px;
  border-radius: 6px;
  background: rgba(64, 158, 255, 0.2);
  color: #409EFF;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 18px;
}

.evidence-info {
  flex: 1;
  
  .evidence-name {
    font-size: 12px;
    color: #fff;
    margin-bottom: 2px;
  }
  
  .evidence-meta {
    font-size: 10px;
    color: #909399;
  }
}

.evidence-actions {
  display: flex;
  gap: 4px;
}

.related-data {
  .data-grid {
    display: grid;
    grid-template-columns: repeat(2, 1fr);
    gap: 12px;
  }
  
  .data-item {
    padding: 10px;
    background: rgba(64, 158, 255, 0.05);
    border-radius: 6px;
    text-align: center;
    
    .data-label {
      display: block;
      font-size: 10px;
      color: #909399;
      margin-bottom: 4px;
    }
    
    .data-value {
      display: block;
      font-size: 14px;
      font-weight: 600;
      color: #409EFF;
    }
  }
}

.device-list {
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.device-item {
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 8px 12px;
  background: rgba(64, 158, 255, 0.05);
  border-radius: 6px;
  font-size: 12px;
  color: #c0c4cc;
}

.drawer-footer {
  margin-top: 20px;
  padding-top: 16px;
  border-top: 1px solid rgba(64, 158, 255, 0.2);
  display: flex;
  justify-content: flex-end;
  gap: 8px;
}

.ai-recommendation {
  padding: 16px;
  background: linear-gradient(135deg, rgba(64, 158, 255, 0.1) 0%, rgba(103, 194, 58, 0.1) 100%);
  border-radius: 8px;
  border: 1px solid rgba(64, 158, 255, 0.2);
  margin-bottom: 16px;
}

.recommendation-title {
  display: flex;
  align-items: center;
  gap: 8px;
  font-size: 14px;
  font-weight: 600;
  color: #409EFF;
  margin-bottom: 8px;
}

.recommendation-text {
  margin: 0;
  font-size: 11px;
  color: #909399;
}

.personnel-list {
  display: flex;
  flex-direction: column;
  gap: 8px;
  margin-bottom: 16px;
}

.personnel-item {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 12px;
  background: rgba(64, 158, 255, 0.05);
  border-radius: 8px;
  border: 1px solid rgba(64, 158, 255, 0.1);
  cursor: pointer;
  transition: all 0.3s;
  
  &:hover {
    border-color: rgba(64, 158, 255, 0.3);
    background: rgba(64, 158, 255, 0.1);
  }
  
  &.selected {
    border-color: #409EFF;
    background: rgba(64, 158, 255, 0.15);
  }
}

.person-info {
  .person-name {
    font-size: 13px;
    font-weight: 600;
    color: #fff;
    margin-bottom: 2px;
  }
  
  .person-role {
    font-size: 11px;
    color: #909399;
    margin-bottom: 2px;
  }
  
  .person-distance {
    font-size: 10px;
    color: #409EFF;
  }
}

.person-score {
  text-align: center;
  
  .score-value {
    font-size: 18px;
    font-weight: 600;
    color: #67C23A;
  }
  
  .score-label {
    font-size: 10px;
    color: #909399;
  }
}

.escalate-content {
  p {
    margin: 0 0 12px;
    font-size: 14px;
    color: #fff;
  }
}

.escalate-hint {
  font-size: 12px;
  color: #909399;
  margin-bottom: 16px;
  padding: 8px 12px;
  background: rgba(230, 162, 60, 0.1);
  border-radius: 6px;
  border-left: 3px solid #E6A23C;
}

.evidence-preview {
  .preview-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
    margin-bottom: 16px;
    padding-bottom: 12px;
    border-bottom: 1px solid rgba(64, 158, 255, 0.2);
  }
  
  .preview-info {
    .preview-name {
      display: block;
      font-size: 14px;
      font-weight: 600;
      color: #fff;
      margin-bottom: 4px;
    }
    
    .preview-time {
      font-size: 11px;
      color: #909399;
    }
  }
}

.preview-content {
  .document-preview {
    height: 400px;
    display: flex;
    flex-direction: column;
    align-items: center;
    justify-content: center;
    background: rgba(64, 158, 255, 0.05);
    border-radius: 8px;
    color: #909399;
    
    .el-icon {
      font-size: 48px;
      margin-bottom: 12px;
    }
    
    p {
      margin: 0;
      font-size: 14px;
    }
  }
}

.drill-down-content {
  .drill-down-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
    margin-bottom: 16px;
    padding: 16px;
    background: rgba(64, 158, 255, 0.05);
    border-radius: 8px;
  }
  
  .header-value {
    font-size: 28px;
    font-weight: 600;
  }
  
  .header-trend {
    display: flex;
    align-items: center;
    gap: 4px;
    font-size: 14px;
    
    &.up { color: #F56C6C; }
    &.down { color: #67C23A; }
    
    .trend-text {
      margin-left: 4px;
      color: #909399;
      font-size: 12px;
    }
  }
}

.drill-down-chart {
  height: 200px;
  margin-bottom: 16px;
}

.drill-down-stats {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 12px;
  
  .stat-item {
    padding: 12px;
    background: rgba(64, 158, 255, 0.05);
    border-radius: 6px;
    text-align: center;
    
    .stat-label {
      display: block;
      font-size: 11px;
      color: #909399;
      margin-bottom: 4px;
    }
    
    .stat-value {
      display: block;
      font-size: 16px;
      font-weight: 600;
    }
  }
}

:deep(.el-drawer__header) {
  margin-bottom: 0;
  padding: 16px;
  border-bottom: 1px solid rgba(64, 158, 255, 0.2);
  color: #fff;
}

:deep(.el-drawer__body) {
  background: #0d2339;
  color: #fff;
}

:deep(.el-descriptions) {
  --el-fill-color-blank: rgba(13, 35, 57, 0.6);
  --el-border-color-lighter: rgba(64, 158, 255, 0.2);
  
  .el-descriptions__label {
    color: #909399;
    background: rgba(64, 158, 255, 0.1);
  }
  
  .el-descriptions__content {
    color: #fff;
  }
}

:deep(.el-dialog) {
  background: #0d2339;
  border: 1px solid rgba(64, 158, 255, 0.2);
  
  .el-dialog__header {
    border-bottom: 1px solid rgba(64, 158, 255, 0.2);
  }
  
  .el-dialog__title {
    color: #fff;
  }
  
  .el-dialog__body {
    color: #fff;
  }
}

:deep(.el-select-dropdown) {
  background: #0d2339;
  border-color: rgba(64, 158, 255, 0.2);
  
  .el-select-dropdown__item {
    color: #c0c4cc;
    
    &:hover {
      background: rgba(64, 158, 255, 0.1);
    }
    
    &.selected {
      color: #409EFF;
    }
  }
}

:deep(.el-date-picker) {
  background: #0d2339;
  border-color: rgba(64, 158, 255, 0.2);
}

:deep(.el-pagination) {
  --el-pagination-bg-color: rgba(64, 158, 255, 0.1);
  --el-pagination-button-bg-color: rgba(64, 158, 255, 0.2);
  --el-pagination-hover-color: #409EFF;
}

@media (max-width: 1600px) {
  .kpi-section {
    grid-template-columns: repeat(4, 1fr);
  }
  
  .page-body {
    grid-template-columns: 1fr;
  }
}

@media (max-width: 1200px) {
  .kpi-section {
    grid-template-columns: repeat(3, 1fr);
  }
}

.upgrade-rules-content {
  .el-form-item {
    margin-bottom: 20px;
  }
}

.upgrade-history-content {
  .history-pagination {
    margin-top: 16px;
    display: flex;
    justify-content: center;
  }
}

.relation-analysis-content {
  .current-warning {
    margin-bottom: 16px;
    
    .warning-info {
      .info-title {
        display: block;
        font-size: 14px;
        font-weight: 600;
        color: #fff;
        margin-bottom: 4px;
      }
      
      .info-meta {
        font-size: 12px;
        color: #909399;
      }
    }
  }
  
  .related-warnings {
    h4 {
      margin: 0 0 12px;
      font-size: 14px;
      font-weight: 600;
      color: #fff;
    }
  }
}

.root-cause-content {
  .analysis-summary {
    display: flex;
    gap: 16px;
    margin-bottom: 24px;
    padding: 16px;
    background: rgba(64, 158, 255, 0.05);
    border-radius: 8px;
    
    .summary-card {
      flex: 1;
      text-align: center;
      
      .summary-value {
        font-size: 24px;
        font-weight: 600;
        color: #409EFF;
        margin-bottom: 4px;
      }
      
      .summary-label {
        font-size: 12px;
        color: #909399;
      }
    }
  }
  
  .root-cause-list {
    display: flex;
    flex-direction: column;
    gap: 16px;
  }
  
  .cause-item {
    padding: 16px;
    background: rgba(64, 158, 255, 0.05);
    border-radius: 8px;
    border: 1px solid rgba(64, 158, 255, 0.1);
    
    .cause-header {
      display: flex;
      justify-content: space-between;
      align-items: center;
      margin-bottom: 12px;
      
      .cause-title {
        display: flex;
        align-items: center;
        gap: 8px;
        
        .title-text {
          font-size: 14px;
          font-weight: 600;
          color: #fff;
        }
      }
      
      .cause-stats {
        display: flex;
        align-items: center;
        gap: 8px;
        
        .stat-count {
          font-size: 14px;
          font-weight: 600;
          color: #409EFF;
        }
        
        .stat-percent {
          font-size: 12px;
          color: #909399;
        }
      }
    }
    
    .cause-description {
      font-size: 12px;
      color: #c0c4cc;
      margin-bottom: 12px;
      line-height: 1.6;
    }
    
    .cause-suggestions {
      .suggestion-title {
        font-size: 12px;
        font-weight: 600;
        color: #409EFF;
        margin-bottom: 8px;
      }
      
      ul {
        margin: 0;
        padding-left: 20px;
        
        li {
          font-size: 12px;
          color: #909399;
          margin-bottom: 4px;
          line-height: 1.6;
        }
      }
    }
  }
}

.notification-center-content {
  .notification-header {
    margin-bottom: 16px;
    padding-bottom: 12px;
    border-bottom: 1px solid rgba(64, 158, 255, 0.2);
    
    .notification-actions {
      display: flex;
      gap: 8px;
      justify-content: flex-end;
    }
  }
  
  .notification-list {
    display: flex;
    flex-direction: column;
    gap: 8px;
    max-height: calc(100vh - 200px);
    overflow-y: auto;
  }
  
  .empty-notifications {
    display: flex;
    flex-direction: column;
    align-items: center;
    justify-content: center;
    padding: 40px 20px;
    color: #909399;
    
    .el-icon {
      font-size: 48px;
      margin-bottom: 12px;
      opacity: 0.5;
    }
    
    p {
      margin: 0;
      font-size: 14px;
    }
  }
  
  .notification-item {
    display: flex;
    gap: 12px;
    padding: 12px;
    background: rgba(64, 158, 255, 0.05);
    border-radius: 8px;
    border: 1px solid rgba(64, 158, 255, 0.1);
    cursor: pointer;
    transition: all 0.3s;
    
    &:hover {
      background: rgba(64, 158, 255, 0.1);
      border-color: rgba(64, 158, 255, 0.3);
    }
    
    &.unread {
      background: rgba(64, 158, 255, 0.1);
      border-left: 3px solid #409EFF;
    }
    
    .notification-icon {
      width: 36px;
      height: 36px;
      border-radius: 50%;
      display: flex;
      align-items: center;
      justify-content: center;
      font-size: 18px;
      flex-shrink: 0;
      
      &.red {
        background: rgba(245, 108, 108, 0.2);
        color: #F56C6C;
      }
      
      &.yellow {
        background: rgba(230, 162, 60, 0.2);
        color: #E6A23C;
      }
      
      &.blue {
        background: rgba(64, 158, 255, 0.2);
        color: #409EFF;
      }
    }
    
    .notification-content {
      flex: 1;
      min-width: 0;
      
      .notification-title {
        font-size: 13px;
        font-weight: 600;
        color: #fff;
        margin-bottom: 6px;
        overflow: hidden;
        text-overflow: ellipsis;
        white-space: nowrap;
      }
      
      .notification-meta {
        display: flex;
        flex-wrap: wrap;
        gap: 8px;
        font-size: 11px;
        color: #909399;
        
        .meta-level {
          padding: 1px 6px;
          border-radius: 4px;
          background: rgba(64, 158, 255, 0.1);
        }
      }
    }
    
    .notification-actions {
      display: flex;
      align-items: flex-start;
    }
  }
}

.notification-settings-content {
  .el-form-item {
    margin-bottom: 20px;
  }
}

.report-form-content {
  .el-form-item {
    margin-bottom: 20px;
  }
}

.report-preview-content {
  .report-header {
    text-align: center;
    margin-bottom: 24px;
    padding-bottom: 16px;
    border-bottom: 2px solid rgba(64, 158, 255, 0.3);
    
    h2 {
      margin: 0 0 8px;
      font-size: 24px;
      font-weight: 600;
      color: #409EFF;
    }
    
    .report-period {
      margin: 0;
      font-size: 14px;
      color: #909399;
    }
  }
  
  .report-summary {
    margin-bottom: 24px;
    padding: 16px;
    background: rgba(64, 158, 255, 0.05);
    border-radius: 8px;
    
    .summary-grid {
      display: grid;
      grid-template-columns: repeat(4, 1fr);
      gap: 16px;
    }
    
    .summary-item {
      padding: 12px;
      background: rgba(13, 35, 57, 0.6);
      border-radius: 6px;
      text-align: center;
      
      .label {
        display: block;
        font-size: 11px;
        color: #909399;
        margin-bottom: 4px;
      }
      
      .value {
        display: block;
        font-size: 18px;
        font-weight: 600;
        color: #409EFF;
      }
      
      &.red .value { color: #F56C6C; }
      &.yellow .value { color: #E6A23C; }
      &.blue .value { color: #409EFF; }
    }
  }
  
  .report-trends {
    margin-bottom: 24px;
    padding: 16px;
    background: rgba(64, 158, 255, 0.05);
    border-radius: 8px;
    
    h3 {
      margin: 0 0 16px;
      font-size: 16px;
      font-weight: 600;
      color: #fff;
    }
    
    .trend-list {
      display: flex;
      flex-direction: column;
      gap: 12px;
    }
    
    .trend-item {
      display: flex;
      justify-content: space-between;
      align-items: center;
      padding: 12px;
      background: rgba(13, 35, 57, 0.6);
      border-radius: 6px;
      
      .trend-name {
        font-size: 13px;
        color: #c0c4cc;
      }
      
      .trend-value {
        font-size: 16px;
        font-weight: 600;
        color: #409EFF;
        margin-right: 16px;
      }
      
      .trend-indicator {
        display: flex;
        align-items: center;
        gap: 4px;
        font-size: 12px;
        
        &.up { color: #F56C6C; }
        &.down { color: #67C23A; }
        &.stable { color: #909399; }
      }
    }
  }
  
  .report-details {
    padding: 16px;
    background: rgba(64, 158, 255, 0.05);
    border-radius: 8px;
    
    h3 {
      margin: 0 0 16px;
      font-size: 16px;
      font-weight: 600;
      color: #fff;
    }
  }
}
</style>
