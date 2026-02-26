<template>
  <div class="warning-center">
    <div class="warning-header">
      <div class="header-left">
        <div class="filter-summary">
          <span class="filter-label">筛选条件：</span>
          <span class="filter-value">{{ getFilterSummary() }}</span>
          <el-button type="primary" text @click="showFilterPanel = !showFilterPanel">
            {{ showFilterPanel ? '收起筛选' : '展开筛选' }}
            <el-icon><ArrowDown v-if="!showFilterPanel" /><ArrowUp v-else /></el-icon>
          </el-button>
        </div>
      </div>
      <div class="header-right">
        <el-button :icon="Refresh" @click="refreshData">刷新数据</el-button>
        <el-button type="primary" :icon="Download" @click="exportEvidencePackage">导出执法证据包</el-button>
        <el-button type="warning" :icon="Setting" @click="openRuleConfig">预警规则配置</el-button>
      </div>
    </div>

    <el-collapse-transition>
      <div class="filter-panel" v-show="showFilterPanel">
        <div class="filter-row">
          <div class="filter-item">
            <label>区域</label>
            <el-select v-model="selectedRegion" placeholder="全部区域" @change="filterByRegion">
              <el-option label="全部区域" value="all" />
              <el-option label="广州市" value="guangzhou" />
              <el-option label="佛山市" value="foshan" />
              <el-option label="肇庆市" value="zhaoqing" />
            </el-select>
          </div>
          <div class="filter-item">
            <label>预警类型</label>
            <el-select v-model="selectedType" placeholder="全部类型">
              <el-option label="全部类型" value="all" />
              <el-option label="水质预警" value="water" />
              <el-option label="病害预警" value="disease" />
              <el-option label="违规预警" value="violation" />
              <el-option label="设备预警" value="device" />
            </el-select>
          </div>
          <div class="filter-item">
            <label>处置状态</label>
            <el-select v-model="selectedStatus" placeholder="全部状态">
              <el-option label="全部状态" value="all" />
              <el-option label="待处置" value="pending" />
              <el-option label="处理中" value="processing" />
              <el-option label="已处置" value="handled" />
              <el-option label="逾期未处置" value="overdue" />
            </el-select>
          </div>
          <div class="filter-item">
            <label>关联主体</label>
            <el-select v-model="selectedSubject" placeholder="全部主体">
              <el-option label="全部主体" value="all" />
              <el-option label="恒兴南沙基地" value="hengxing" />
              <el-option label="太二酸菜鱼基地" value="taier" />
              <el-option label="肇庆示范点" value="zhaoqing" />
            </el-select>
          </div>
          <div class="filter-item">
            <label>日期范围</label>
            <el-date-picker v-model="dateRange" type="daterange" range-separator="至" start-placeholder="开始日期" end-placeholder="结束日期" />
          </div>
        </div>
        <div class="filter-actions">
          <el-button @click="resetFilters">重置筛选</el-button>
          <el-button type="primary" @click="applyFilters">应用筛选</el-button>
        </div>
      </div>
    </el-collapse-transition>
    
    <div class="warning-stats">
      <div class="stat-card danger" @click="drillDown('red')">
        <div class="stat-icon"><el-icon><WarningFilled /></el-icon></div>
        <div class="stat-content">
          <span class="stat-value" :data-value="warningStats.red">0</span>
          <span class="stat-label">红色预警</span>
        </div>
        <div class="stat-trend up"><el-icon><Top /></el-icon><span>较昨日+2</span></div>
      </div>
      <div class="stat-card warning" @click="drillDown('yellow')">
        <div class="stat-icon"><el-icon><Warning /></el-icon></div>
        <div class="stat-content">
          <span class="stat-value" :data-value="warningStats.yellow">0</span>
          <span class="stat-label">黄色预警</span>
        </div>
        <div class="stat-trend down"><el-icon><Bottom /></el-icon><span>较昨日-3</span></div>
      </div>
      <div class="stat-card overdue" @click="drillDown('overdue')">
        <div class="stat-icon"><el-icon><Clock /></el-icon></div>
        <div class="stat-content">
          <span class="stat-value" :data-value="warningStats.overdue">0</span>
          <span class="stat-label">逾期未处置</span>
        </div>
        <div class="stat-trend danger-blink"><el-icon><WarningFilled /></el-icon><span>需紧急处理</span></div>
      </div>
      <div class="stat-card info" @click="drillDown('blue')">
        <div class="stat-icon"><el-icon><InfoFilled /></el-icon></div>
        <div class="stat-content">
          <span class="stat-value" :data-value="warningStats.blue">0</span>
          <span class="stat-label">蓝色预警</span>
        </div>
        <div class="stat-trend"><span>较昨日持平</span></div>
      </div>
      <div class="stat-card success" @click="drillDown('handled')">
        <div class="stat-icon"><el-icon><CircleCheckFilled /></el-icon></div>
        <div class="stat-content">
          <span class="stat-value" :data-value="warningStats.handled">0</span>
          <span class="stat-label">已处置</span>
        </div>
        <div class="stat-percent"><span>处置率 {{ handleRate }}%</span></div>
      </div>
      <div class="stat-card repeat" @click="toggleRepeatDetail">
        <div class="stat-icon"><el-icon><RefreshRight /></el-icon></div>
        <div class="stat-content">
          <span class="stat-value" :data-value="warningStats.repeatRate">0</span>
          <span class="stat-label">重复预警率</span>
        </div>
        <div class="stat-desc"><span>点击查看详情</span></div>
      </div>
      <div class="stat-card time" @click="drillDown('time')">
        <div class="stat-icon"><el-icon><Timer /></el-icon></div>
        <div class="stat-content">
          <span class="stat-value" :data-value="warningStats.avgHandleTime">0</span>
          <span class="stat-label">平均处置时长</span>
        </div>
        <div class="stat-trend down"><el-icon><Bottom /></el-icon><span>效率提升15%</span></div>
      </div>
    </div>
    
    <div class="repeat-detail-panel" v-if="showRepeatDetail">
      <div class="panel-content">
        <div class="detail-item" v-for="(item, idx) in repeatDetailData" :key="idx">
          <span class="location">{{ item.location }}</span>
          <span class="count">重复{{ item.count }}次</span>
          <span class="type">{{ item.type }}</span>
        </div>
      </div>
      <el-button size="small" text @click="showRepeatDetail = false">收起</el-button>
    </div>
    
    <div class="warning-body">
      <div class="left-section">
        <div class="panel-card">
          <div class="card-header">
            <span class="title">预警趋势分析</span>
            <div class="header-actions">
              <el-checkbox v-model="showRedOnly" @change="updateTrendChart">仅看红警</el-checkbox>
              <el-radio-group v-model="trendType" size="small" @change="updateTrendChart">
                <el-radio-button label="day">日</el-radio-button>
                <el-radio-button label="week">周</el-radio-button>
                <el-radio-button label="month">月</el-radio-button>
              </el-radio-group>
            </div>
          </div>
          <div class="card-body">
            <div ref="trendChartRef" class="chart-container"></div>
            <div class="chart-hint">点击时间点可筛选该时段预警</div>
          </div>
        </div>
        
        <div class="panel-card">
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
        
        <div class="panel-card">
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
                <div class="legend-title"><span class="dot air"></span>空基设备（无人机）</div>
                <div class="legend-items">
                  <span class="item" @click="filterBySource('无人机识别')">违规识别 ({{ sourceStats.uav }})</span>
                </div>
              </div>
              <div class="legend-group">
                <div class="legend-title"><span class="dot water"></span>水基设备（无人船）</div>
                <div class="legend-items">
                  <span class="item" @click="filterBySource('无人船采样')">水质采样 ({{ sourceStats.usv }})</span>
                </div>
              </div>
              <div class="legend-group">
                <div class="legend-title"><span class="dot shore"></span>岸基设备（传感器/摄像头）</div>
                <div class="legend-items">
                  <span class="item" @click="filterBySource('岸基传感器')">水质监测 ({{ sourceStats.shoreSensor }})</span>
                  <span class="item" @click="filterBySource('岸基摄像头')">视频监控 ({{ sourceStats.shoreCam }})</span>
                </div>
              </div>
            </div>
          </div>
        </div>
        
        <div class="panel-card">
          <div class="card-header">
            <span class="title">空-水-岸预警占比</span>
            <el-tag type="info" size="small">实时统计</el-tag>
          </div>
          <div class="card-body">
            <div ref="awsChartRef" class="chart-container"></div>
            <div class="aws-summary">
              <div class="summary-item air">
                <div class="summary-icon"><el-icon><VideoCamera /></el-icon></div>
                <div class="summary-content">
                  <span class="summary-value">{{ awsStats.air }}</span>
                  <span class="summary-label">空基预警</span>
                </div>
                <div class="summary-percent">{{ awsPercent.air }}%</div>
              </div>
              <div class="summary-item water">
                <div class="summary-icon"><el-icon><Ship /></el-icon></div>
                <div class="summary-content">
                  <span class="summary-value">{{ awsStats.water }}</span>
                  <span class="summary-label">水基预警</span>
                </div>
                <div class="summary-percent">{{ awsPercent.water }}%</div>
              </div>
              <div class="summary-item shore">
                <div class="summary-icon"><el-icon><Monitor /></el-icon></div>
                <div class="summary-content">
                  <span class="summary-value">{{ awsStats.shore }}</span>
                  <span class="summary-label">岸基预警</span>
                </div>
                <div class="summary-percent">{{ awsPercent.shore }}%</div>
              </div>
            </div>
          </div>
        </div>
        
        <div class="panel-card">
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
        <div class="panel-card full-height">
          <div class="card-header">
            <span class="title">实时预警列表</span>
            <div class="header-actions">
              <el-input v-model="searchKeyword" placeholder="搜索预警内容" :prefix-icon="Search" clearable style="width: 180px" />
              <el-button type="primary" size="small" :disabled="selectedWarnings.length === 0" @click="batchDispatch">
                批量派单 ({{ selectedWarnings.length }})
              </el-button>
              <el-button type="success" size="small" :disabled="selectedWarnings.length === 0" @click="batchMarkRead">
                批量标记已读
              </el-button>
              <el-button type="warning" size="small" :disabled="selectedWarnings.length === 0" @click="batchExport">
                批量导出证据
              </el-button>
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
                    <template v-if="warning.status === 'pending'">
                      <el-button type="primary" size="small" @click="smartDispatch(warning)">
                        <el-icon><User /></el-icon>
                        智能派单
                      </el-button>
                      <el-button type="success" size="small" @click="quickHandle(warning)">
                        <el-icon><CircleCheck /></el-icon>
                        一键处置
                      </el-button>
                      <el-button v-if="warning.isOverdue" type="danger" size="small" @click="escalateWarning(warning)">
                        <el-icon><Top /></el-icon>
                        一键升级
                      </el-button>
                    </template>
                    <template v-else-if="warning.status === 'processing'">
                      <el-button type="primary" size="small" @click="uploadEvidence(warning)">
                        <el-icon><Upload /></el-icon>
                        上传证据
                      </el-button>
                      <el-button type="success" size="small" @click="submitFeedback(warning)">
                        <el-icon><ChatDotRound /></el-icon>
                        提交反馈
                      </el-button>
                    </template>
                    <template v-else>
                      <el-button type="primary" size="small" @click="reviewWarning(warning)">
                        <el-icon><View /></el-icon>
                        复核
                      </el-button>
                      <el-button type="info" size="small" @click="archiveWarning(warning)">
                        <el-icon><FolderChecked /></el-icon>
                        归档
                      </el-button>
                    </template>
                  </div>
                </div>
              </div>
            </div>
            
            <div class="card-pagination">
              <el-pagination v-model:current-page="currentPage" v-model:page-size="pageSize" :page-sizes="[10, 20, 50, 100]" :total="totalWarnings" layout="total, sizes, prev, pager, next, jumper" background />
            </div>
          </div>
        </div>
      </div>
    </div>
    
    <el-drawer v-model="detailDrawerVisible" :title="currentWarning ? currentWarning.title : '预警详情'" direction="rtl" size="600px" :close-on-click-modal="false">
      <div class="warning-detail-drawer" v-if="currentWarning">
        <div class="detail-header">
          <div class="level-badge large" :class="currentWarning.level">
            <span class="level-dot"></span>
            {{ currentWarning.levelText }}预警
          </div>
          <div class="detail-status">
            <el-tag :type="getStatusType(currentWarning.status)" size="large">{{ currentWarning.statusText }}</el-tag>
          </div>
        </div>
        
        <div class="ai-suggestion-panel">
          <div class="panel-title"><el-icon class="ai-icon"><Cpu /></el-icon>AI智能处置建议</div>
          <div class="suggestion-content">
            <p class="main-suggestion">{{ currentWarning.aiSuggestion }}</p>
            <div class="action-steps" v-if="currentWarning.actionSteps">
              <div class="step" v-for="(step, idx) in currentWarning.actionSteps" :key="idx">
                <span class="step-num">{{ idx + 1 }}</span>
                <span class="step-text">{{ step }}</span>
              </div>
            </div>
          </div>
          <div class="similar-cases" v-if="currentWarning.similarCases">
            <div class="cases-title">相似案例参考</div>
            <div class="case-list">
              <div class="case-item" v-for="(caseItem, idx) in currentWarning.similarCases" :key="idx" @click="viewSimilarCase(caseItem)">
                <span class="case-title">{{ caseItem.title }}</span>
                <span class="case-result">{{ caseItem.result }}</span>
              </div>
            </div>
          </div>
        </div>
        
        <el-descriptions :column="2" border class="detail-info">
          <el-descriptions-item label="预警类型">{{ currentWarning.type }}</el-descriptions-item>
          <el-descriptions-item label="监测来源">
            <div class="source-display" :class="getSourceClass(currentWarning.source)">
              <el-icon v-if="currentWarning.source.includes('无人机')"><VideoCamera /></el-icon>
              <el-icon v-else-if="currentWarning.source.includes('无人船')"><Ship /></el-icon>
              <el-icon v-else><Monitor /></el-icon>
              {{ currentWarning.source }}
            </div>
          </el-descriptions-item>
          <el-descriptions-item label="预警时间">{{ currentWarning.time }}</el-descriptions-item>
          <el-descriptions-item label="发生位置">{{ currentWarning.location }}</el-descriptions-item>
          <el-descriptions-item label="预警描述" :span="2">{{ currentWarning.description }}</el-descriptions-item>
        </el-descriptions>
        
        <div class="related-data" v-if="currentWarning.relatedData">
          <h4>关联监测数据</h4>
          <div class="data-grid">
            <div class="data-item" v-for="(value, key) in currentWarning.relatedData" :key="key">
              <span class="data-label">{{ key }}</span>
              <span class="data-value">{{ value }}</span>
            </div>
          </div>
        </div>
        
        <div class="related-devices" v-if="currentWarning.relatedDevices">
          <h4>关联感知设备</h4>
          <div class="device-list">
            <div class="device-item" v-for="(device, idx) in currentWarning.relatedDevices" :key="idx">
              <el-icon :class="device.type"><VideoCamera /></el-icon>
              <span class="device-name">{{ device.name }}</span>
              <el-tag :type="device.status === 'online' ? 'success' : 'danger'" size="small">
                {{ device.status === 'online' ? '在线' : '离线' }}
              </el-tag>
            </div>
          </div>
        </div>
      </div>
      
      <template #footer>
        <div class="drawer-footer">
          <el-button @click="detailDrawerVisible = false">关闭</el-button>
          <el-button type="primary" @click="handleWarning(currentWarning)">立即处置</el-button>
          <el-button type="warning" @click="dispatchTask(currentWarning)">派发任务</el-button>
        </div>
      </template>
    </el-drawer>
    
    <el-drawer v-model="handleDrawerVisible" title="预警处置" direction="rtl" size="500px" :close-on-click-modal="false">
      <div class="handle-drawer" v-if="currentWarning">
        <div class="handle-header">
          <div class="level-badge" :class="currentWarning.level">
            <span class="level-dot"></span>
            {{ currentWarning.levelText }}预警
          </div>
          <span class="handle-title">{{ currentWarning.title }}</span>
        </div>
        
        <el-form :model="handleForm" label-width="100px" class="handle-form">
          <el-form-item label="处置方式">
            <el-radio-group v-model="handleForm.method">
              <el-radio label="remote">远程处置</el-radio>
              <el-radio label="onsite">现场处置</el-radio>
              <el-radio label="notify">通知整改</el-radio>
            </el-radio-group>
          </el-form-item>
          <el-form-item label="处置说明">
            <el-input v-model="handleForm.remark" type="textarea" :rows="4" placeholder="请输入处置说明..." />
          </el-form-item>
          <el-form-item label="处置结果">
            <el-radio-group v-model="handleForm.result">
              <el-radio label="resolved">已解决</el-radio>
              <el-radio label="processing">处理中</el-radio>
              <el-radio label="escalated">已上报</el-radio>
            </el-radio-group>
          </el-form-item>
          <el-form-item label="上传证据">
            <el-upload action="#" list-type="picture-card" :auto-upload="false" :on-change="handleEvidenceChange">
              <el-icon><Plus /></el-icon>
            </el-upload>
          </el-form-item>
        </el-form>
      </div>
      
      <template #footer>
        <el-button @click="handleDrawerVisible = false">取消</el-button>
        <el-button type="primary" @click="submitHandle">确认处置</el-button>
      </template>
    </el-drawer>
    
    <el-drawer v-model="dispatchDrawerVisible" title="智能派单" direction="rtl" size="500px" :close-on-click-modal="false">
      <div class="dispatch-drawer" v-if="currentWarning">
        <div class="dispatch-header">
          <div class="level-badge" :class="currentWarning.level">
            <span class="level-dot"></span>
            {{ currentWarning.levelText }}预警
          </div>
          <span class="dispatch-title">{{ currentWarning.title }}</span>
        </div>
        
        <div class="ai-recommendation">
          <div class="recommendation-title"><el-icon><Cpu /></el-icon>AI推荐派单对象</div>
          <div class="recommendation-list">
            <div class="recommendation-item" v-for="(person, idx) in recommendedPersons" :key="idx" :class="{ active: dispatchForm.assignee === person.id }" @click="dispatchForm.assignee = person.id">
              <el-avatar :size="40">{{ person.name.charAt(0) }}</el-avatar>
              <div class="person-info">
                <span class="person-name">{{ person.name }}</span>
                <span class="person-role">{{ person.role }}</span>
                <span class="person-distance">{{ person.distance }}</span>
              </div>
              <div class="person-score">
                <span class="score-value">{{ person.score }}</span>
                <span class="score-label">匹配度</span>
              </div>
            </div>
          </div>
        </div>
        
        <el-form :model="dispatchForm" label-width="100px" class="dispatch-form">
          <el-form-item label="派单对象">
            <el-select v-model="dispatchForm.assignee" placeholder="选择派单对象">
              <el-option v-for="person in recommendedPersons" :key="person.id" :label="person.name" :value="person.id" />
            </el-select>
          </el-form-item>
          <el-form-item label="处置时限">
            <el-date-picker v-model="dispatchForm.deadline" type="datetime" placeholder="选择处置时限" />
          </el-form-item>
          <el-form-item label="派单说明">
            <el-input v-model="dispatchForm.remark" type="textarea" :rows="3" placeholder="请输入派单说明..." />
          </el-form-item>
        </el-form>
      </div>
      
      <template #footer>
        <el-button @click="dispatchDrawerVisible = false">取消</el-button>
        <el-button type="primary" @click="submitDispatch">确认派单</el-button>
      </template>
    </el-drawer>
    
    <el-drawer v-model="ruleConfigVisible" title="预警规则配置" direction="rtl" size="600px" :close-on-click-modal="false">
      <div class="rule-config-drawer">
        <div class="config-section">
          <h4>预警阈值配置</h4>
          <el-form label-width="120px">
            <el-form-item label="溶解氧下限">
              <el-slider v-model="ruleConfig.dissolvedOxygenMin" :min="0" :max="10" :step="0.1" show-input @change="previewRuleChange" />
            </el-form-item>
            <el-form-item label="pH值范围">
              <el-slider v-model="ruleConfig.pHRange" range :min="0" :max="14" :step="0.1" @change="previewRuleChange" />
            </el-form-item>
            <el-form-item label="氨氮上限">
              <el-slider v-model="ruleConfig.ammoniaNitrogenMax" :min="0" :max="2" :step="0.01" show-input @change="previewRuleChange" />
            </el-form-item>
          </el-form>
        </div>
        
        <div class="config-section">
          <h4>处置时限配置</h4>
          <el-form label-width="120px">
            <el-form-item label="红色预警时限">
              <el-input-number v-model="ruleConfig.redDeadline" :min="30" :max="240" :step="30" />
              <span class="unit">分钟</span>
            </el-form-item>
            <el-form-item label="黄色预警时限">
              <el-input-number v-model="ruleConfig.yellowDeadline" :min="60" :max="480" :step="60" />
              <span class="unit">分钟</span>
            </el-form-item>
          </el-form>
        </div>
        
        <div class="preview-section">
          <h4>实时预览</h4>
          <div class="preview-content">
            <div class="preview-item">
              <span class="label">当前配置下预警数量：</span>
              <span class="value" :class="{ changed: previewData.changed }">{{ previewData.warningCount }}</span>
              <span v-if="previewData.changed" class="change-info">（原{{ previewData.originalCount }}，{{ previewData.changeText }}）</span>
            </div>
            <div class="preview-item">
              <span class="label">预计新增预警：</span>
              <span class="value">{{ previewData.newCount }}</span>
            </div>
          </div>
        </div>
      </div>
      
      <template #footer>
        <el-button @click="ruleConfigVisible = false">取消</el-button>
        <el-button type="primary" @click="saveRuleConfig">保存配置</el-button>
      </template>
    </el-drawer>
    
    <el-drawer v-model="drillDrawerVisible" :title="drillTitle" direction="rtl" size="700px" :close-on-click-modal="false">
      <div class="drill-drawer">
        <div ref="drillChartRef" class="drill-chart"></div>
        <el-table :data="drillData" style="width: 100%" max-height="300">
          <el-table-column prop="name" label="名称" />
          <el-table-column prop="value" label="数量" />
          <el-table-column prop="percent" label="占比" />
        </el-table>
      </div>
    </el-drawer>
    
    <el-drawer v-model="evidenceDrawerVisible" title="电子证据包" direction="rtl" size="600px">
      <div class="evidence-drawer" v-if="currentEvidence">
        <div class="evidence-header">
          <span class="evidence-title">{{ currentEvidence.title }}</span>
          <el-button type="primary" size="small" @click="downloadEvidence">下载全部证据</el-button>
        </div>
        <div class="evidence-list">
          <div class="evidence-item" v-for="(item, idx) in currentEvidence.items" :key="idx">
            <div class="evidence-icon"><el-icon :size="32"><Picture /></el-icon></div>
            <div class="evidence-info">
              <span class="evidence-name">{{ item.name }}</span>
              <span class="evidence-meta">{{ item.time }} · {{ item.size }}</span>
            </div>
            <el-button type="primary" text @click="previewEvidence(item)">预览</el-button>
          </div>
        </div>
      </div>
    </el-drawer>
    
    <el-dialog v-model="batchResultVisible" title="批量操作结果" width="500px">
      <div class="batch-result">
        <div class="result-summary">
          <el-icon class="success-icon"><CircleCheckFilled /></el-icon>
          <span class="success-text">成功 {{ batchResult.success }} 条</span>
          <el-icon v-if="batchResult.failed > 0" class="failed-icon"><CircleCloseFilled /></el-icon>
          <span v-if="batchResult.failed > 0" class="failed-text">失败 {{ batchResult.failed }} 条</span>
        </div>
        <div class="failed-list" v-if="batchResult.failedItems.length > 0">
          <h4>失败原因：</h4>
          <div class="failed-item" v-for="(item, idx) in batchResult.failedItems" :key="idx">
            <span class="item-name">{{ item.name }}</span>
            <span class="item-reason">{{ item.reason }}</span>
          </div>
        </div>
      </div>
      <template #footer>
        <el-button type="primary" @click="batchResultVisible = false">确定</el-button>
      </template>
    </el-dialog>
    
    <el-dialog v-model="escalateDialogVisible" title="预警升级确认" width="400px">
      <div class="escalate-dialog">
        <p>确定要将此预警升级为更高优先级吗？</p>
        <p class="escalate-hint">升级后将自动通知上级监管人员</p>
      </div>
      <template #footer>
        <el-button @click="escalateDialogVisible = false">取消</el-button>
        <el-button type="danger" @click="confirmEscalate">确认升级</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, computed, onMounted, onUnmounted, watch, nextTick } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import * as echarts from 'echarts'
import { 
  Refresh, Download, WarningFilled, Warning, InfoFilled, 
  CircleCheckFilled, CircleCloseFilled, Top, Bottom, Search, Location, Cpu,
  Clock, RefreshRight, Timer, Setting, Aim, Plus,
  VideoCamera, Picture, Monitor, ArrowDown, ArrowUp, User,
  CircleCheck, Upload, ChatDotRound, View, FolderChecked
} from '@element-plus/icons-vue'

const Ship = {
  template: `<svg viewBox="0 0 1024 1024"><path fill="currentColor" d="M512 128c-212.1 0-384 171.9-384 384s171.9 384 384 384 384-171.9 384-384-171.9-384-384-384zm0 704c-176.4 0-320-143.6-320-320s143.6-320 320-320 320 143.6 320 320-143.6 320-320 320z"/><path fill="currentColor" d="M512 256c-141.4 0-256 114.6-256 256s114.6 256 256 256 256-114.6 256-256-114.6-256-256-256zm0 448c-106 0-192-86-192-192s86-192 192-192 192 86 192 192-86 192-192 192z"/></svg>`
}

const router = useRouter()

const selectedRegion = ref('all')
const selectedType = ref('all')
const selectedStatus = ref('all')
const selectedSubject = ref('all')
const dateRange = ref([])
const trendType = ref('day')
const showRedOnly = ref(false)
const searchKeyword = ref('')
const currentPage = ref(1)
const pageSize = ref(10)
const heatmapMode = ref('chart')
const showTypeDetail = ref(false)
const showRepeatDetail = ref(false)
const showFilterPanel = ref(false)

const warningStats = ref({
  red: 5, yellow: 12, blue: 8, handled: 18, overdue: 2, repeatRate: 15, avgHandleTime: '1.5h'
})

const sourceStats = ref({ uav: 8, usv: 6, shoreSensor: 20, shoreCam: 12 })

const awsStats = ref({ air: 15, water: 6, shore: 32 })

const awsPercent = computed(() => {
  const total = awsStats.value.air + awsStats.value.water + awsStats.value.shore
  return {
    air: total > 0 ? Math.round((awsStats.value.air / total) * 100) : 0,
    water: total > 0 ? Math.round((awsStats.value.water / total) * 100) : 0,
    shore: total > 0 ? Math.round((awsStats.value.shore / total) * 100) : 0
  }
})

const efficiencyType = ref('time')

const efficiencyStats = ref({
  avgTime: 1.5, minTime: 0.5, maxTime: 3.2,
  avgRepeat: 15, maxRepeat: 25, repeatCount: 12,
  avgRate: 72, maxRate: 85, minRate: 60
})

const repeatDetailData = ref([
  { location: '恒兴南沙基地-3号塘', count: 3, type: '溶解氧不足' },
  { location: '太二酸菜鱼基地1-1号塘', count: 2, type: '疑似鱼病' },
  { location: '肇庆示范点-监控点3', count: 2, type: '设备离线' }
])

const handleRate = computed(() => {
  const total = warningStats.value.red + warningStats.value.yellow + warningStats.value.blue
  return Math.round((warningStats.value.handled / (total + warningStats.value.handled)) * 100)
})

const warningList = ref([
  {
    id: 1, level: 'red', levelText: '红色', type: '水质预警', source: '岸基传感器',
    title: '溶解氧严重不足', description: '恒兴南沙基地3号塘溶解氧降至2.8mg/L，低于安全阈值',
    location: '恒兴南沙基地-3号塘', time: '2025-07-15 10:23:45', status: 'pending', statusText: '待处置',
    isOverdue: true, overdueHours: 2.5, region: 'guangzhou',
    aiSuggestion: '建议立即开启增氧设备，持续监测溶解氧变化。同时检查增氧机运行状态，必要时增加增氧机数量。',
    actionSteps: ['立即开启3号塘增氧机', '减少投喂量50%', '30分钟后复检测溶氧', '若溶氧仍低于4mg/L，增加增氧机'],
    similarCases: [{ title: '2号塘溶解氧不足处置案例', result: '增氧后恢复，耗时45分钟' }],
    relatedData: { '溶解氧': '2.8 mg/L', '水温': '26.5℃', 'pH值': '7.2', '养殖品种': '生鱼' },
    relatedDevices: [{ name: 'DO-SENSOR-03', type: 'shore', status: 'online' }, { name: 'AERATOR-03A', type: 'shore', status: 'offline' }],
    evidenceTypes: ['水质数据', '监控截图'],
    workflow: { dispatched: false, handled: false, feedbacked: false, archived: false }
  },
  {
    id: 2, level: 'red', levelText: '红色', type: '病害预警', source: '无人机识别',
    title: '疑似鱼病暴发', description: '太二基地1号塘检测到异常鱼群行为，疑似细菌性感染',
    location: '太二酸菜鱼基地1-1号塘', time: '2025-07-15 09:45:12', status: 'processing', statusText: '处理中',
    isOverdue: false, region: 'foshan',
    aiSuggestion: '建议立即隔离病鱼，进行药敏试验。可考虑使用恩诺沙星进行治疗，同时加强水质管理。',
    actionSteps: ['隔离疑似病鱼区域', '取样进行药敏试验', '全塘消毒处理', '调整投喂策略'],
    relatedData: { '异常鱼数': '约120尾', '症状': '体表溃疡', '死亡率': '2.3%' },
    relatedDevices: [{ name: 'UAV-02', type: 'air', status: 'online' }],
    evidenceTypes: ['航拍影像', '视频录像'],
    workflow: { dispatched: true, handled: false, feedbacked: false, archived: false }
  },
  {
    id: 3, level: 'yellow', levelText: '黄色', type: '违规预警', source: '岸基摄像头',
    title: '疑似违规用药', description: '监测到太二基地2号塘有不明液体投放行为',
    location: '太二酸菜鱼基地2-3号塘', time: '2025-07-15 08:30:00', status: 'pending', statusText: '待处置',
    isOverdue: false, region: 'foshan',
    aiSuggestion: '建议调取视频监控核实投放物，联系养殖户确认用药情况。如确认为违规用药，需启动执法程序。',
    relatedData: { '投放时间': '08:15', '投放量': '约5L', '监控状态': '已录像' },
    relatedDevices: [{ name: 'CAM-02-3', type: 'shore', status: 'online' }],
    evidenceTypes: ['视频录像', '截图证据'],
    workflow: { dispatched: false, handled: false, feedbacked: false, archived: false }
  },
  {
    id: 4, level: 'yellow', levelText: '黄色', type: '水质预警', source: '无人船采样',
    title: '氨氮浓度偏高', description: '恒兴基地5号塘氨氮浓度达到0.85mg/L，超出标准',
    location: '恒兴南沙基地-5号塘', time: '2025-07-15 07:15:33', status: 'handled', statusText: '已处置',
    isOverdue: false, region: 'guangzhou',
    aiSuggestion: '建议进行换水操作，降低氨氮浓度。同时检查饲料投喂量，避免过量投喂。',
    relatedData: { '氨氮': '0.85 mg/L', '亚硝酸盐': '0.12 mg/L', '换水建议': '20%' },
    relatedDevices: [{ name: 'USV-01', type: 'water', status: 'online' }],
    evidenceTypes: ['水质数据', '采样记录'],
    workflow: { dispatched: true, handled: true, feedbacked: true, archived: false }
  },
  {
    id: 5, level: 'blue', levelText: '蓝色', type: '设备预警', source: '系统监测',
    title: '摄像头离线', description: '岸基监控摄像头CAM-023离线超过2小时',
    location: '肇庆示范点1-监控点3', time: '2025-07-15 06:00:00', status: 'handled', statusText: '已处置',
    isOverdue: false, region: 'zhaoqing',
    aiSuggestion: '已自动派发运维工单，预计4小时内恢复。',
    relatedData: { '设备编号': 'CAM-023', '离线时长': '2小时', '工单号': 'WO20250715001' },
    relatedDevices: [{ name: 'CAM-023', type: 'shore', status: 'offline' }],
    evidenceTypes: ['设备日志'],
    workflow: { dispatched: true, handled: true, feedbacked: true, archived: true }
  },
  {
    id: 6, level: 'yellow', levelText: '黄色', type: '违规预警', source: '无人机识别',
    title: '尾水偷排预警', description: '监测到恒兴基地尾水排放口有异常排水行为',
    location: '恒兴南沙基地-尾水排放口', time: '2025-07-14 23:45:00', status: 'pending', statusText: '待处置',
    isOverdue: true, overdueHours: 1.5, region: 'guangzhou',
    aiSuggestion: '建议立即核查尾水处理设施运行情况，检测排放水质是否达标。如确认偷排，需启动执法程序。',
    relatedData: { '排放时间': '23:30-23:45', '排放量': '约50m³', '尾水COD': '待检测' },
    relatedDevices: [{ name: 'UAV-01', type: 'air', status: 'online' }],
    evidenceTypes: ['航拍影像', '水质数据', '视频录像'],
    workflow: { dispatched: false, handled: false, feedbacked: false, archived: false }
  },
  {
    id: 7, level: 'red', levelText: '红色', type: '水质预警', source: '无人船采样',
    title: 'pH值异常升高', description: '肇庆示范点2号塘pH值升至9.2，超出安全范围',
    location: '肇庆示范点-2号塘', time: '2025-07-15 11:30:00', status: 'pending', statusText: '待处置',
    isOverdue: false, region: 'zhaoqing',
    aiSuggestion: '建议检查藻类繁殖情况，必要时使用pH调节剂。同时减少光照时间，控制藻类过度繁殖。',
    relatedData: { 'pH值': '9.2', '水温': '28.5℃', '藻类密度': '偏高' },
    relatedDevices: [{ name: 'USV-02', type: 'water', status: 'online' }],
    evidenceTypes: ['水质数据', '采样记录'],
    workflow: { dispatched: false, handled: false, feedbacked: false, archived: false }
  }
])

const selectedWarnings = ref([])
const selectedTimePoint = ref(null)

const totalWarnings = computed(() => warningList.value.length)

const paginatedWarnings = computed(() => {
  const start = (currentPage.value - 1) * pageSize.value
  const end = start + pageSize.value
  return filteredWarnings.value.slice(start, end)
})

const getFilterSummary = () => {
  const parts = []
  if (selectedRegion.value !== 'all') {
    const regionMap = { guangzhou: '广州', foshan: '佛山', zhaoqing: '肇庆' }
    parts.push(regionMap[selectedRegion.value] || selectedRegion.value)
  }
  if (selectedType.value !== 'all') {
    const typeMap = { water: '水质', disease: '病害', violation: '违规', device: '设备' }
    parts.push(typeMap[selectedType.value] || selectedType.value)
  }
  if (selectedStatus.value !== 'all') {
    const statusMap = { pending: '待处置', processing: '处理中', handled: '已处置', overdue: '逾期' }
    parts.push(statusMap[selectedStatus.value] || selectedStatus.value)
  }
  return parts.length > 0 ? parts.join(' · ') : '全部'
}

const resetFilters = () => {
  selectedRegion.value = 'all'
  selectedType.value = 'all'
  selectedStatus.value = 'all'
  selectedSubject.value = 'all'
  dateRange.value = []
  searchKeyword.value = ''
}

const applyFilters = () => {
  ElMessage.success('筛选条件已应用')
  showFilterPanel.value = false
}

const handleCardSelection = (warning) => {
  if (warning.selected) {
    if (!selectedWarnings.value.includes(warning.id)) {
      selectedWarnings.value.push(warning.id)
    }
  } else {
    const index = selectedWarnings.value.indexOf(warning.id)
    if (index > -1) {
      selectedWarnings.value.splice(index, 1)
    }
  }
}

const filteredWarnings = computed(() => {
  let result = [...warningList.value]
  
  if (selectedRegion.value !== 'all') {
    result = result.filter(w => w.region === selectedRegion.value)
  }
  
  if (selectedStatus.value !== 'all') {
    if (selectedStatus.value === 'overdue') {
      result = result.filter(w => w.isOverdue)
    } else {
      result = result.filter(w => w.status === selectedStatus.value)
    }
  }
  
  if (selectedType.value !== 'all') {
    const typeMap = { water: '水质预警', disease: '病害预警', violation: '违规预警', device: '设备预警' }
    result = result.filter(w => w.type === typeMap[selectedType.value])
  }
  
  if (searchKeyword.value) {
    const keyword = searchKeyword.value.toLowerCase()
    result = result.filter(w => w.title.toLowerCase().includes(keyword) || w.description.toLowerCase().includes(keyword))
  }
  
  if (selectedTimePoint.value) {
    result = result.filter(w => w.time.startsWith(selectedTimePoint.value))
  }
  
  result.sort((a, b) => {
    const levelOrder = { red: 0, yellow: 1, blue: 2 }
    if (levelOrder[a.level] !== levelOrder[b.level]) return levelOrder[a.level] - levelOrder[b.level]
    if (a.isOverdue && !b.isOverdue) return -1
    if (!a.isOverdue && b.isOverdue) return 1
    return new Date(b.time) - new Date(a.time)
  })
  
  return result
})

const detailDrawerVisible = ref(false)
const handleDrawerVisible = ref(false)
const dispatchDrawerVisible = ref(false)
const drillDrawerVisible = ref(false)
const evidenceDrawerVisible = ref(false)
const ruleConfigVisible = ref(false)
const batchResultVisible = ref(false)
const escalateDialogVisible = ref(false)
const currentWarning = ref(null)
const currentEvidence = ref(null)
const drillTitle = ref('')
const drillData = ref([])

const handleForm = ref({ method: 'remote', remark: '', result: 'resolved' })
const dispatchForm = ref({ assignee: '', deadline: null, remark: '' })

const recommendedPersons = ref([
  { id: 1, name: '张明', role: '水质管理员', distance: '距现场2.3km', score: 95 },
  { id: 2, name: '李华', role: '技术员', distance: '距现场5.1km', score: 88 },
  { id: 3, name: '王强', role: '养殖主管', distance: '距现场1.5km', score: 82 }
])

const ruleConfig = ref({
  dissolvedOxygenMin: 4.0,
  pHRange: [6.5, 8.5],
  ammoniaNitrogenMax: 0.5,
  redDeadline: 60,
  yellowDeadline: 120
})

const previewData = ref({
  warningCount: 25,
  originalCount: 25,
  newCount: 0,
  changed: false,
  changeText: ''
})

const batchResult = ref({
  success: 0,
  failed: 0,
  failedItems: []
})

const trendChartRef = ref(null)
const heatmapChartRef = ref(null)
const gisHeatmapRef = ref(null)
const typeChartRef = ref(null)
const awsChartRef = ref(null)
const efficiencyChartRef = ref(null)
const drillChartRef = ref(null)
let trendChart = null
let heatmapChart = null
let gisHeatmapChart = null
let typeChart = null
let awsChart = null
let efficiencyChart = null
let drillChart = null

const getStatusType = (status) => {
  const types = { pending: 'danger', processing: 'warning', handled: 'success' }
  return types[status] || 'info'
}

const getSourceClass = (source) => {
  if (!source) return 'source-other'
  if (source.includes('无人机')) return 'source-air'
  if (source.includes('无人船')) return 'source-water'
  return 'source-shore'
}

const getRowClassName = ({ row }) => {
  if (row.isOverdue) return 'overdue-row'
  return ''
}

const handleSelectionChange = (selection) => {
  selectedWarnings.value = selection
}

const refreshData = () => {
  ElMessage.success('数据已刷新')
  selectedTimePoint.value = null
}

const exportEvidencePackage = () => ElMessage.success('执法证据包导出中...')

const openRuleConfig = () => {
  ruleConfigVisible.value = true
  previewData.value = { warningCount: 25, originalCount: 25, newCount: 0, changed: false, changeText: '' }
}

const previewRuleChange = () => {
  const newCount = Math.floor(Math.random() * 10) + 20
  previewData.value.warningCount = newCount
  previewData.value.newCount = Math.abs(newCount - previewData.value.originalCount)
  previewData.value.changed = newCount !== previewData.value.originalCount
  previewData.value.changeText = newCount > previewData.value.originalCount ? `增加${previewData.value.newCount}条` : `减少${previewData.value.newCount}条`
}

const saveRuleConfig = () => {
  ElMessage.success('规则配置已保存')
  ruleConfigVisible.value = false
}

const toggleRepeatDetail = () => {
  showRepeatDetail.value = !showRepeatDetail.value
}

const filterByRegion = (region) => {
  selectedRegion.value = region
}

const filterBySource = (source) => {
  ElMessage.info(`筛选来源：${source}`)
}

const drillDown = (type) => {
  drillTitle.value = {
    red: '红色预警详情', yellow: '黄色预警详情', blue: '蓝色预警详情',
    handled: '已处置预警详情', overdue: '逾期未处置预警详情', repeat: '重复预警分析', time: '处置时长分析'
  }[type] || '数据分析'
  
  drillData.value = {
    red: [{ name: '溶解氧不足', value: 2, percent: '40%' }, { name: '鱼病暴发', value: 1, percent: '20%' }, { name: 'pH值异常', value: 1, percent: '20%' }, { name: '氨氮超标', value: 1, percent: '20%' }],
    overdue: [{ name: '恒兴南沙基地-3号塘', value: 1, percent: '50%' }, { name: '恒兴南沙基地-尾水排放口', value: 1, percent: '50%' }],
    time: [{ name: '0-30分钟', value: 8, percent: '44%' }, { name: '30-60分钟', value: 5, percent: '28%' }, { name: '1-2小时', value: 3, percent: '17%' }, { name: '2小时以上', value: 2, percent: '11%' }]
  }[type] || []
  
  drillDrawerVisible.value = true
  setTimeout(() => initDrillChart(type), 100)
}

const initDrillChart = (type) => {
  if (!drillChartRef.value) return
  if (drillChart) drillChart.dispose()
  drillChart = echarts.init(drillChartRef.value)
  
  const data = drillData.value
  drillChart.setOption({
    tooltip: { trigger: 'item', backgroundColor: 'rgba(13, 35, 57, 0.9)', borderColor: 'rgba(64, 158, 255, 0.3)', textStyle: { color: '#fff' } },
    series: [{
      type: 'pie', radius: ['40%', '65%'], center: ['50%', '50%'],
      data: data.map((item, idx) => ({
        name: item.name, value: item.value,
        itemStyle: { color: ['#F56C6C', '#E6A23C', '#409EFF', '#67C23A', '#909399'][idx % 5] }
      })),
      label: { show: true, color: '#fff', formatter: '{b}: {c}' }
    }]
  })
}

const viewDetail = (warning) => { currentWarning.value = warning; detailDrawerVisible.value = true }
const handleWarning = (warning) => { currentWarning.value = warning; detailDrawerVisible.value = false; handleDrawerVisible.value = true }
const quickHandle = (warning) => { currentWarning.value = warning; handleDrawerVisible.value = true }
const smartDispatch = (warning) => { currentWarning.value = warning; dispatchForm.value.assignee = recommendedPersons.value[0]?.id || ''; dispatchDrawerVisible.value = true }
const dispatchTask = (warning) => { currentWarning.value = warning; dispatchForm.value.assignee = recommendedPersons.value[0]?.id || ''; dispatchDrawerVisible.value = true }
const viewProgress = (warning) => ElMessage.info(`查看处置进度：${warning.title}`)
const uploadEvidence = (warning) => ElMessage.info(`上传证据：${warning.title}`)
const submitFeedback = (warning) => ElMessage.info(`提交反馈：${warning.title}`)
const reviewWarning = (warning) => ElMessage.info(`复核预警：${warning.title}`)
const archiveWarning = (warning) => {
  if (warning) {
    warning.workflow.archived = true
    ElMessage.success(`已归档：${warning.title}`)
  }
}
const viewHistory = (warning) => ElMessage.info(`查看历史记录：${warning.title}`)
const viewSimilarCase = (caseItem) => ElMessage.info(`查看案例：${caseItem.title}`)

const escalateWarning = (warning) => {
  currentWarning.value = warning
  escalateDialogVisible.value = true
}

const confirmEscalate = () => {
  ElMessage.success('预警已升级，已通知上级监管人员')
  escalateDialogVisible.value = false
}

const locateOnMap = (warning) => {
  router.push({ path: '/supervision/dashboard', query: { location: warning.location } })
}

const viewEvidence = (warning, evidenceType) => {
  currentEvidence.value = {
    title: `${warning.title} - ${evidenceType}`,
    items: [
      { name: `${evidenceType}_001.jpg`, type: 'image', time: '2025-07-15 10:23:45', size: '2.3MB' },
      { name: `${evidenceType}_002.jpg`, type: 'image', time: '2025-07-15 10:24:12', size: '1.8MB' },
      { name: `${evidenceType}_video.mp4`, type: 'video', time: '2025-07-15 10:20:00', size: '15.6MB' }
    ]
  }
  evidenceDrawerVisible.value = true
}

const downloadEvidence = () => ElMessage.success('证据包下载中...')
const previewEvidence = (item) => ElMessage.info(`预览：${item.name}`)
const handleEvidenceChange = (file) => console.log('Evidence file:', file)

const submitHandle = () => {
  ElMessage.success('处置成功')
  handleDrawerVisible.value = false
  if (currentWarning.value) {
    currentWarning.value.status = 'handled'
    currentWarning.value.statusText = '已处置'
    currentWarning.value.workflow.handled = true
  }
}

const submitDispatch = () => {
  ElMessage.success('派单成功，已推送至移动端')
  dispatchDrawerVisible.value = false
  if (currentWarning.value) {
    currentWarning.value.workflow.dispatched = true
  }
}

const batchDispatch = () => {
  const success = selectedWarnings.value.length - Math.floor(Math.random() * 2)
  const failed = selectedWarnings.value.length - success
  batchResult.value = {
    success,
    failed,
    failedItems: failed > 0 ? [{ name: '尾水偷排预警', reason: '责任人不在服务区' }] : []
  }
  batchResultVisible.value = true
}

const batchMarkRead = () => {
  batchResult.value = { success: selectedWarnings.value.length, failed: 0, failedItems: [] }
  batchResultVisible.value = true
}

const batchExport = () => {
  ElMessage.success(`正在导出 ${selectedWarnings.value.length} 条预警的证据包...`)
}

const initCharts = () => { initTrendChart(); initHeatmapChart(); initTypeChart(); initAwsChart(); initEfficiencyChart() }

const initTrendChart = () => {
  if (!trendChartRef.value) return
  if (trendChart) trendChart.dispose()
  trendChart = echarts.init(trendChartRef.value)
  updateTrendChart()
}

const updateTrendChart = () => {
  if (!trendChart) return
  
  const timeData = ['03-09', '03-10', '03-11', '03-12', '03-13', '03-14', '03-15']
  
  const baseOption = {
    tooltip: { trigger: 'axis', backgroundColor: 'rgba(13, 35, 57, 0.9)', borderColor: 'rgba(64, 158, 255, 0.3)', textStyle: { color: '#fff' } },
    legend: { data: showRedOnly.value ? ['红色预警', '已处置数量', '处置率'] : ['红色预警', '黄色预警', '蓝色预警', '已处置数量', '处置率'], textStyle: { color: '#c0c4cc' }, top: 0 },
    grid: { left: '3%', right: '4%', bottom: '3%', top: '18%', containLabel: true },
    xAxis: { type: 'category', boundaryGap: false, data: timeData, axisLine: { lineStyle: { color: 'rgba(64, 158, 255, 0.3)' } }, axisLabel: { color: '#c0c4cc' } },
    yAxis: [
      { type: 'value', name: '预警数', axisLine: { show: false }, splitLine: { lineStyle: { color: 'rgba(64, 158, 255, 0.1)' } }, axisLabel: { color: '#909399' } },
      { type: 'value', name: '处置率', axisLine: { show: false }, splitLine: { show: false }, axisLabel: { color: '#909399', formatter: '{value}%' } }
    ],
    series: []
  }
  
  if (showRedOnly.value) {
    baseOption.series = [
      { name: '红色预警', type: 'line', smooth: true, data: [2, 3, 1, 4, 3, 5, 5], lineStyle: { color: '#F56C6C', width: 3 }, itemStyle: { color: '#F56C6C' }, areaStyle: { color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [{ offset: 0, color: 'rgba(245, 108, 108, 0.4)' }, { offset: 1, color: 'rgba(245, 108, 108, 0)' }]) } },
      { name: '已处置数量', type: 'line', smooth: true, data: [2, 2, 1, 3, 2, 4, 3], lineStyle: { color: '#67C23A', width: 2, type: 'dashed' }, itemStyle: { color: '#67C23A' } },
      { name: '处置率', type: 'line', yAxisIndex: 1, smooth: true, data: [100, 67, 100, 75, 67, 80, 60], lineStyle: { color: '#409EFF', width: 2 }, itemStyle: { color: '#409EFF' } }
    ]
  } else {
    baseOption.series = [
      { name: '红色预警', type: 'line', smooth: true, data: [2, 3, 1, 4, 3, 5, 5], lineStyle: { color: '#F56C6C', width: 2 }, itemStyle: { color: '#F56C6C' }, areaStyle: { color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [{ offset: 0, color: 'rgba(245, 108, 108, 0.3)' }, { offset: 1, color: 'rgba(245, 108, 108, 0)' }]) } },
      { name: '黄色预警', type: 'line', smooth: true, data: [8, 10, 12, 9, 15, 14, 12], lineStyle: { color: '#E6A23C', width: 2 }, itemStyle: { color: '#E6A23C' }, areaStyle: { color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [{ offset: 0, color: 'rgba(230, 162, 60, 0.3)' }, { offset: 1, color: 'rgba(230, 162, 60, 0)' }]) } },
      { name: '蓝色预警', type: 'line', smooth: true, data: [5, 6, 4, 7, 8, 6, 8], lineStyle: { color: '#409EFF', width: 2 }, itemStyle: { color: '#409EFF' }, areaStyle: { color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [{ offset: 0, color: 'rgba(64, 158, 255, 0.3)' }, { offset: 1, color: 'rgba(64, 158, 255, 0)' }]) } },
      { name: '已处置数量', type: 'line', smooth: true, data: [12, 14, 13, 15, 18, 17, 18], lineStyle: { color: '#67C23A', width: 2, type: 'dashed' }, itemStyle: { color: '#67C23A' } },
      { name: '处置率', type: 'line', yAxisIndex: 1, smooth: true, data: [80, 70, 78, 72, 65, 68, 72], lineStyle: { color: '#9b59b6', width: 2 }, itemStyle: { color: '#9b59b6' } }
    ]
  }
  
  trendChart.setOption(baseOption)
  
  trendChart.on('click', (params) => {
    if (params.componentType === 'series') {
      const timePoint = '2025-07-' + params.name.replace('07-', '')
      selectedTimePoint.value = timePoint
      ElMessage.info(`已筛选 ${params.name} 的预警数据`)
    }
  })
}

const initHeatmapChart = () => {
  if (!heatmapChartRef.value) return
  if (heatmapChart) heatmapChart.dispose()
  heatmapChart = echarts.init(heatmapChartRef.value)
  
  heatmapChart.setOption({
    tooltip: { trigger: 'item', backgroundColor: 'rgba(13, 35, 57, 0.9)', borderColor: 'rgba(64, 158, 255, 0.3)', textStyle: { color: '#fff' }, formatter: (params) => `${params.name}<br/>预警数: ${params.value[2]}` },
    grid: { left: '3%', right: '4%', bottom: '15%', top: '10%', containLabel: true },
    xAxis: { type: 'category', data: ['广州南沙', '广州番禺', '佛山顺德', '佛山南海', '肇庆高要'], axisLine: { lineStyle: { color: 'rgba(64, 158, 255, 0.3)' } }, axisLabel: { color: '#c0c4cc', fontSize: 10 } },
    yAxis: { type: 'category', data: ['水质', '病害', '违规', '设备'], axisLine: { lineStyle: { color: 'rgba(64, 158, 255, 0.3)' } }, axisLabel: { color: '#c0c4cc', fontSize: 10 } },
    visualMap: { min: 0, max: 20, calculable: true, orient: 'horizontal', left: 'center', bottom: '0%', inRange: { color: ['#67C23A', '#E6A23C', '#F56C6C'] }, textStyle: { color: '#c0c4cc' } },
    series: [{
      type: 'heatmap',
      data: [
        ['广州南沙', '水质', 8], ['广州南沙', '病害', 3], ['广州南沙', '违规', 2], ['广州南沙', '设备', 1],
        ['广州番禺', '水质', 5], ['广州番禺', '病害', 2], ['广州番禺', '违规', 4], ['广州番禺', '设备', 2],
        ['佛山顺德', '水质', 6], ['佛山顺德', '病害', 4], ['佛山顺德', '违规', 1], ['佛山顺德', '设备', 3],
        ['佛山南海', '水质', 4], ['佛山南海', '病害', 2], ['佛山南海', '违规', 3], ['佛山南海', '设备', 2],
        ['肇庆高要', '水质', 3], ['肇庆高要', '病害', 1], ['肇庆高要', '违规', 1], ['肇庆高要', '设备', 4]
      ],
      label: { show: true, color: '#fff', fontSize: 10 },
      emphasis: { itemStyle: { shadowBlur: 10, shadowColor: 'rgba(0, 0, 0, 0.5)' } }
    }]
  })
  
  heatmapChart.on('click', (params) => {
    if (params.componentType === 'series') {
      const regionMap = { '广州南沙': 'guangzhou', '广州番禺': 'guangzhou', '佛山顺德': 'foshan', '佛山南海': 'foshan', '肇庆高要': 'zhaoqing' }
      selectedRegion.value = regionMap[params.name] || 'all'
      ElMessage.info(`已筛选 ${params.name} 区域的预警`)
    }
  })
}

const initTypeChart = () => {
  if (!typeChartRef.value) return
  if (typeChart) typeChart.dispose()
  typeChart = echarts.init(typeChartRef.value)
  
  typeChart.setOption({
    tooltip: { trigger: 'item', backgroundColor: 'rgba(13, 35, 57, 0.9)', borderColor: 'rgba(64, 158, 255, 0.3)', textStyle: { color: '#fff' }, formatter: (params) => `${params.name}: ${params.value}件 (${params.percent}%)` },
    legend: { type: 'scroll', orient: 'vertical', right: 5, top: 'middle', textStyle: { color: '#c0c4cc', fontSize: 10 } },
    series: [{
      type: 'pie', radius: ['35%', '55%'], center: ['35%', '50%'], avoidLabelOverlap: false,
      itemStyle: { borderRadius: 4, borderColor: 'rgba(13, 35, 57, 0.8)', borderWidth: 2 },
      label: { show: false },
      emphasis: { label: { show: true, fontSize: 11, fontWeight: 'bold', color: '#fff' } },
      data: [
        { value: 20, name: '水质-岸基传感器', itemStyle: { color: '#409EFF' } },
        { value: 8, name: '水质-无人船采样', itemStyle: { color: '#79bbff' } },
        { value: 7, name: '水质-无人机监测', itemStyle: { color: '#a0cfff' } },
        { value: 10, name: '病害-无人机识别', itemStyle: { color: '#F56C6C' } },
        { value: 5, name: '病害-岸基摄像头', itemStyle: { color: '#fab6b6' } },
        { value: 8, name: '违规-无人机识别', itemStyle: { color: '#E6A23C' } },
        { value: 7, name: '违规-岸基摄像头', itemStyle: { color: '#f3d19e' } },
        { value: 10, name: '设备-系统监测', itemStyle: { color: '#909399' } }
      ]
    }]
  })
}

const initAwsChart = () => {
  if (!awsChartRef.value) return
  if (awsChart) awsChart.dispose()
  awsChart = echarts.init(awsChartRef.value)
  
  awsChart.setOption({
    tooltip: { trigger: 'item', backgroundColor: 'rgba(13, 35, 57, 0.9)', borderColor: 'rgba(64, 158, 255, 0.3)', textStyle: { color: '#fff' }, formatter: (params) => `${params.name}: ${params.value}件 (${params.percent}%)` },
    legend: { show: false },
    series: [{
      type: 'pie', radius: ['50%', '70%'], center: ['50%', '45%'], avoidLabelOverlap: false,
      itemStyle: { borderRadius: 8, borderColor: 'rgba(13, 35, 57, 0.8)', borderWidth: 3 },
      label: { show: true, position: 'outside', formatter: '{b}\n{c}件\n({d}%)', color: '#c0c4cc', fontSize: 11 },
      emphasis: { label: { show: true, fontSize: 12, fontWeight: 'bold', color: '#fff' }, itemStyle: { shadowBlur: 10, shadowColor: 'rgba(0, 0, 0, 0.5)' } },
      data: [
        { value: awsStats.value.air, name: '空基预警', itemStyle: { color: '#409EFF' } },
        { value: awsStats.value.water, name: '水基预警', itemStyle: { color: '#67C23A' } },
        { value: awsStats.value.shore, name: '岸基预警', itemStyle: { color: '#E6A23C' } }
      ]
    }]
  })
  
  awsChart.on('click', (params) => {
    if (params.componentType === 'series') {
      const sourceMap = { '空基预警': '无人机', '水基预警': '无人船', '岸基预警': '岸基' }
      const source = sourceMap[params.name] || ''
      if (source) {
        ElMessage.info(`已筛选${params.name}数据`)
      }
    }
  })
}

const initEfficiencyChart = () => {
  if (!efficiencyChartRef.value) return
  if (efficiencyChart) efficiencyChart.dispose()
  efficiencyChart = echarts.init(efficiencyChartRef.value)
  updateEfficiencyChart()
}

const updateEfficiencyChart = () => {
  if (!efficiencyChart) return
  
  const months = ['1月', '2月', '3月', '4月', '5月', '6月']
  
  const baseOption = {
    tooltip: { trigger: 'axis', backgroundColor: 'rgba(13, 35, 57, 0.9)', borderColor: 'rgba(64, 158, 255, 0.3)', textStyle: { color: '#fff' } },
    grid: { left: '3%', right: '4%', bottom: '3%', top: '10%', containLabel: true },
    xAxis: { type: 'category', boundaryGap: true, data: months, axisLine: { lineStyle: { color: 'rgba(64, 158, 255, 0.3)' } }, axisLabel: { color: '#c0c4cc' } },
    yAxis: { type: 'value', axisLine: { show: false }, splitLine: { lineStyle: { color: 'rgba(64, 158, 255, 0.1)' } }, axisLabel: { color: '#909399' } },
    series: []
  }
  
  if (efficiencyType.value === 'time') {
    baseOption.series = [{
      name: '平均处置时长',
      type: 'bar',
      data: [1.8, 1.6, 1.4, 1.5, 1.3, 1.5],
      itemStyle: {
        color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
          { offset: 0, color: '#409EFF' },
          { offset: 1, color: 'rgba(64, 158, 255, 0.3)' }
        ]),
        borderRadius: [4, 4, 0, 0]
      },
      label: { show: true, position: 'top', color: '#c0c4cc', formatter: '{c}h' }
    }]
  } else if (efficiencyType.value === 'repeat') {
    baseOption.series = [{
      name: '重复预警率',
      type: 'line',
      smooth: true,
      data: [18, 20, 16, 15, 14, 15],
      lineStyle: { color: '#E6A23C', width: 3 },
      itemStyle: { color: '#E6A23C' },
      areaStyle: {
        color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
          { offset: 0, color: 'rgba(230, 162, 60, 0.4)' },
          { offset: 1, color: 'rgba(230, 162, 60, 0)' }
        ])
      },
      label: { show: true, position: 'top', color: '#c0c4cc', formatter: '{c}%' }
    }]
  } else {
    baseOption.series = [{
      name: '处置率',
      type: 'line',
      smooth: true,
      data: [65, 68, 70, 72, 75, 72],
      lineStyle: { color: '#67C23A', width: 3 },
      itemStyle: { color: '#67C23A' },
      areaStyle: {
        color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
          { offset: 0, color: 'rgba(103, 194, 58, 0.4)' },
          { offset: 1, color: 'rgba(103, 194, 58, 0)' }
        ])
      },
      label: { show: true, position: 'top', color: '#c0c4cc', formatter: '{c}%' }
    }]
  }
  
  efficiencyChart.setOption(baseOption)
}

const handleResize = () => {
  trendChart?.resize()
  heatmapChart?.resize()
  gisHeatmapChart?.resize()
  typeChart?.resize()
  awsChart?.resize()
  efficiencyChart?.resize()
  drillChart?.resize()
}

watch(heatmapMode, (newVal) => {
  if (newVal === 'gis') {
    setTimeout(() => {
      if (gisHeatmapRef.value) {
        if (gisHeatmapChart) gisHeatmapChart.dispose()
        gisHeatmapChart = echarts.init(gisHeatmapRef.value)
        
        gisHeatmapChart.setOption({
          tooltip: { trigger: 'item', backgroundColor: 'rgba(13, 35, 57, 0.9)', borderColor: 'rgba(64, 158, 255, 0.3)', textStyle: { color: '#fff' } },
          visualMap: { min: 0, max: 20, calculable: true, orient: 'horizontal', left: 'center', bottom: '5%', inRange: { color: ['#67C23A', '#E6A23C', '#F56C6C'] }, textStyle: { color: '#c0c4cc' } },
          geo: { map: 'guangdong', roam: true, zoom: 6, center: [113.2, 22.9], label: { show: false }, itemStyle: { areaColor: '#0d1b2a', borderColor: 'rgba(64, 158, 255, 0.3)' }, emphasis: { itemStyle: { areaColor: '#1a3a5c' } } },
          series: [{
            type: 'heatmap', coordinateSystem: 'geo',
            data: [
              [113.5, 22.8, 14], [113.4, 22.9, 13], [113.2, 22.8, 14], [113.1, 23.0, 11], [112.5, 23.0, 9]
            ]
          }]
        })
        
        fetch('https://geo.datav.aliyun.com/areas_v3/bound/440000_full.json')
          .then(response => response.json())
          .then(data => {
            echarts.registerMap('guangdong', data)
            gisHeatmapChart.setOption({ geo: { map: 'guangdong' } })
          })
          .catch(() => {})
        
        gisHeatmapChart.on('click', (params) => {
          if (params.componentType === 'geo') {
            ElMessage.info(`已筛选该区域的预警`)
          }
        })
      }
    }, 100)
  }
})

onMounted(() => { 
  initCharts()
  window.addEventListener('resize', handleResize)
  animateNumbers()
})

onUnmounted(() => { 
  window.removeEventListener('resize', handleResize)
  trendChart?.dispose()
  heatmapChart?.dispose()
  gisHeatmapChart?.dispose()
  typeChart?.dispose()
  awsChart?.dispose()
  efficiencyChart?.dispose()
  drillChart?.dispose()
})

const animateNumbers = () => {
  const elements = document.querySelectorAll('.stat-value[data-value]')
  elements.forEach(element => {
    const targetValue = element.getAttribute('data-value')
    const duration = 1000
    const startTime = performance.now()
    
    const animate = (currentTime) => {
      const elapsed = currentTime - startTime
      const progress = Math.min(elapsed / duration, 1)
      const easeProgress = 1 - Math.pow(1 - progress, 3)
      
      let currentValue
      if (targetValue.includes('%')) {
        const num = parseFloat(targetValue)
        currentValue = (num * easeProgress).toFixed(1) + '%'
      } else if (targetValue.includes('h')) {
        const num = parseFloat(targetValue)
        currentValue = (num * easeProgress).toFixed(1) + 'h'
      } else {
        const num = parseInt(targetValue)
        currentValue = Math.floor(num * easeProgress)
      }
      
      element.textContent = currentValue
      
      if (progress < 1) {
        requestAnimationFrame(animate)
      }
    }
    
    requestAnimationFrame(animate)
  })
}
</script>

<style lang="scss" scoped>
.warning-center {
  width: 100%; min-height: 100%; display: flex; flex-direction: column; gap: 12px; overflow: auto; padding: 12px;
  background: linear-gradient(180deg, rgba(13, 35, 57, 0.95) 0%, rgba(26, 58, 92, 0.95) 100%);
  border-radius: 8px;
  
  .warning-header {
    display: flex; justify-content: space-between; align-items: center; padding: 12px 16px;
    background: rgba(13, 35, 57, 0.6); border-radius: 8px; border: 1px solid rgba(64, 158, 255, 0.2);
    
    .header-left { display: flex; gap: 12px; align-items: center; flex-wrap: wrap; }
    .header-right { display: flex; gap: 8px; }
  }
  
  .warning-stats {
    display: flex; gap: 12px; flex-wrap: wrap;
    
    .stat-card {
      flex: 1; min-width: 140px; padding: 16px; border-radius: 8px;
      background: rgba(13, 35, 57, 0.6); border: 1px solid rgba(64, 158, 255, 0.2);
      display: flex; flex-direction: column; gap: 8px; cursor: pointer;
      transition: all 0.3s ease;
      
      &:hover { transform: translateY(-2px); border-color: rgba(64, 158, 255, 0.5); }
      
      .stat-icon { font-size: 28px; }
      .stat-content { display: flex; flex-direction: column; gap: 4px;
        .stat-value { font-size: 28px; font-weight: bold; }
        .stat-label { font-size: 12px; color: #909399; }
      }
      .stat-trend, .stat-percent, .stat-desc { font-size: 11px; display: flex; align-items: center; gap: 4px; }
      
      &.danger { .stat-icon, .stat-value { color: #F56C6C; } }
      &.warning { .stat-icon, .stat-value { color: #E6A23C; } }
      &.info { .stat-icon, .stat-value { color: #409EFF; } }
      &.success { .stat-icon, .stat-value { color: #67C23A; } }
      &.overdue { .stat-icon, .stat-value { color: #F56C6C; }
        .danger-blink { animation: blink 1s infinite; color: #F56C6C; }
      }
      &.repeat { .stat-icon, .stat-value { color: #909399; } }
      &.time { .stat-icon, .stat-value { color: #409EFF; } }
      
      .up { color: #F56C6C; }
      .down { color: #67C23A; }
    }
  }
  
  @keyframes blink { 0%, 100% { opacity: 1; } 50% { opacity: 0.5; } }
  
  .repeat-detail-panel {
    background: rgba(13, 35, 57, 0.6); border-radius: 8px; padding: 12px 16px;
    border: 1px solid rgba(64, 158, 255, 0.2);
    
    .panel-content { display: flex; gap: 16px; flex-wrap: wrap; margin-bottom: 8px; }
    .detail-item { display: flex; gap: 8px; align-items: center; font-size: 12px; color: #c0c4cc; }
  }
  
  .warning-body {
    flex: 1; display: flex; gap: 12px; min-height: 0;
    
    .left-section { width: 380px; display: flex; flex-direction: column; gap: 12px; flex-shrink: 0; }
    .right-section { flex: 1; display: flex; flex-direction: column; min-width: 0; }
  }
  
  .panel-card {
    background: rgba(13, 35, 57, 0.6); border-radius: 8px; border: 1px solid rgba(64, 158, 255, 0.2);
    display: flex; flex-direction: column;
    
    &.full-height { flex: 1; }
    
    .card-header {
      display: flex; justify-content: space-between; align-items: center; padding: 12px 16px;
      border-bottom: 1px solid rgba(64, 158, 255, 0.1);
      
      .title { font-size: 14px; font-weight: 500; color: #fff; }
      .header-actions { display: flex; gap: 8px; align-items: center; }
    }
    
    .card-body { flex: 1; padding: 12px; display: flex; flex-direction: column; min-height: 0; }
  }
  
  .chart-container { width: 100%; height: 180px; }
  .gis-heatmap-container { width: 100%; height: 180px; }
  .chart-hint { font-size: 11px; color: #909399; text-align: center; margin-top: 4px; }
  
  .aws-summary {
    display: flex; gap: 8px; margin-top: 8px; padding-top: 8px; border-top: 1px solid rgba(64, 158, 255, 0.1);
    
    .summary-item {
      flex: 1; display: flex; flex-direction: column; align-items: center; gap: 6px; padding: 10px;
      background: rgba(13, 35, 57, 0.4); border-radius: 6px; border: 1px solid rgba(64, 158, 255, 0.1);
      transition: all 0.3s ease; cursor: pointer;
      
      &:hover { transform: translateY(-2px); border-color: rgba(64, 158, 255, 0.3); }
      
      .summary-icon { font-size: 20px; }
      .summary-content { display: flex; flex-direction: column; align-items: center; gap: 2px;
        .summary-value { font-size: 18px; font-weight: bold; }
        .summary-label { font-size: 11px; color: #909399; }
      }
      .summary-percent { font-size: 12px; font-weight: 500; }
      
      &.air { .summary-icon, .summary-value { color: #409EFF; } .summary-percent { color: #409EFF; } }
      &.water { .summary-icon, .summary-value { color: #67C23A; } .summary-percent { color: #67C23A; } }
      &.shore { .summary-icon, .summary-value { color: #E6A23C; } .summary-percent { color: #E6A23C; } }
    }
  }
  
  .efficiency-summary {
    display: flex; gap: 12px; margin-top: 8px; padding-top: 8px; border-top: 1px solid rgba(64, 158, 255, 0.1);
    
    .summary-stat {
      flex: 1; display: flex; flex-direction: column; align-items: center; gap: 4px; padding: 10px;
      background: rgba(13, 35, 57, 0.4); border-radius: 6px; border: 1px solid rgba(64, 158, 255, 0.1);
      
      .stat-label { font-size: 11px; color: #909399; }
      .stat-value { font-size: 18px; font-weight: bold; color: #409EFF; }
    }
  }
  
  .type-legend {
    margin-top: 8px; padding-top: 8px; border-top: 1px solid rgba(64, 158, 255, 0.1);
    
    .legend-group { margin-bottom: 8px;
      .legend-title { font-size: 12px; color: #c0c4cc; margin-bottom: 4px; display: flex; align-items: center; gap: 6px; }
      .legend-items { display: flex; flex-wrap: wrap; gap: 8px; margin-left: 14px; }
      .item { font-size: 11px; color: #909399; cursor: pointer;
        &:hover { color: #409EFF; }
      }
    }
    
    .dot { width: 8px; height: 8px; border-radius: 50%; display: inline-block;
      &.air { background: #409EFF; }
      &.water { background: #67C23A; }
      &.shore { background: #E6A23C; }
    }
  }
  
  .warning-card-list {
    flex: 1; display: flex; flex-direction: column; gap: 12px; overflow-y: auto; padding-right: 4px;
    
    .warning-card {
      background: rgba(13, 35, 57, 0.6); border-radius: 8px; border: 1px solid rgba(64, 158, 255, 0.2);
      padding: 12px; display: flex; flex-direction: column; gap: 10px;
      transition: all 0.3s ease; cursor: pointer;
      
      &:hover { border-color: rgba(64, 158, 255, 0.4); transform: translateX(2px); }
      &.selected { border-color: #409EFF; background: rgba(64, 158, 255, 0.1); }
      
      .card-checkbox { position: absolute; top: 12px; left: 12px; }
      
      .card-header-section {
        display: flex; justify-content: space-between; align-items: center; padding: 8px 12px;
        border-radius: 6px; background: rgba(13, 35, 57, 0.4);
        
        .level-badge { display: flex; align-items: center; gap: 6px; padding: 4px 10px; border-radius: 4px; font-size: 12px; font-weight: 500;
          .level-dot { width: 8px; height: 8px; border-radius: 50%; }
        }
        
        &.red { background: rgba(245, 108, 108, 0.15); .level-badge { color: #F56C6C; } .level-dot { background: #F56C6C; } }
        &.yellow { background: rgba(230, 162, 60, 0.15); .level-badge { color: #E6A23C; } .level-dot { background: #E6A23C; } }
        &.blue { background: rgba(64, 158, 255, 0.15); .level-badge { color: #409EFF; } .level-dot { background: #409EFF; } }
        
        .card-time { display: flex; align-items: center; gap: 4px; font-size: 11px; color: #909399;
          .overdue-tag { color: #F56C6C; font-weight: 500; margin-left: 4px; }
        }
      }
      
      .card-content { display: flex; flex-direction: column; gap: 8px; padding: 0 12px;
        .warning-title-row { display: flex; justify-content: space-between; align-items: center; gap: 8px;
          .warning-title { font-size: 13px; font-weight: 500; color: #fff; margin: 0; flex: 1; }
        }
        .warning-desc { font-size: 12px; color: #909399; line-height: 1.5; margin: 0; }
        .warning-meta { display: flex; flex-wrap: wrap; gap: 12px; align-items: center;
          .meta-item { display: flex; align-items: center; gap: 4px; font-size: 11px; color: #c0c4cc; }
        }
        .evidence-tags { display: flex; flex-wrap: wrap; gap: 6px;
          .evidence-tag { cursor: pointer; &:hover { opacity: 0.8; } }
        }
      }
      
      .card-workflow { display: flex; flex-direction: column; gap: 10px; padding: 0 12px;
        .workflow-progress {
          .progress-bar { display: flex; align-items: center; gap: 0;
            .progress-step { display: flex; flex-direction: column; align-items: center; gap: 4px; min-width: 50px;
              .step-icon { width: 24px; height: 24px; border-radius: 50%; display: flex; align-items: center; justify-content: center; font-size: 11px; background: rgba(144, 147, 153, 0.3); color: #909399; transition: all 0.3s ease; }
              .step-label { font-size: 10px; color: #909399; }
              
              &.active { .step-icon { background: rgba(64, 158, 255, 0.3); color: #409EFF; } .step-label { color: #409EFF; } }
              &.completed { .step-icon { background: rgba(103, 194, 58, 0.3); color: #67C23A; } .step-label { color: #67C23A; } }
            }
            .progress-line { flex: 1; height: 2px; background: rgba(144, 147, 153, 0.3); min-width: 20px;
              &.active { background: rgba(64, 158, 255, 0.5); }
            }
          }
        }
        .card-actions { display: flex; gap: 8px; flex-wrap: wrap; }
      }
    }
  }
  
  .card-pagination { padding: 12px 0; display: flex; justify-content: flex-end; }
  
  .filter-panel {
    background: rgba(13, 35, 57, 0.6); border-radius: 8px; padding: 16px;
    border: 1px solid rgba(64, 158, 255, 0.2);
    
    .filter-row { display: flex; flex-wrap: wrap; gap: 16px; margin-bottom: 12px;
      .filter-item { display: flex; flex-direction: column; gap: 6px; min-width: 150px;
        label { font-size: 12px; color: #909399; }
      }
    }
    .filter-actions { display: flex; gap: 8px; justify-content: flex-end; }
  }
  
  .level-badge {
    display: inline-flex; align-items: center; gap: 4px; padding: 2px 8px;
    border-radius: 4px; font-size: 12px;
    
    .level-dot { width: 6px; height: 6px; border-radius: 50%; }
    
    &.red { background: rgba(245, 108, 108, 0.2); color: #F56C6C; .level-dot { background: #F56C6C; } }
    &.yellow { background: rgba(230, 162, 60, 0.2); color: #E6A23C; .level-dot { background: #E6A23C; } }
    &.blue { background: rgba(64, 158, 255, 0.2); color: #409EFF; .level-dot { background: #409EFF; } }
    
    &.large { padding: 4px 12px; font-size: 14px; .level-dot { width: 8px; height: 8px; } }
  }
  
  .type-cell {
    display: flex; flex-direction: column; gap: 4px;
    .type-name { font-size: 12px; color: #fff; }
  }
  
  .source-tag {
    display: inline-flex; align-items: center; gap: 4px; padding: 1px 6px;
    border-radius: 3px; font-size: 10px;
    
    &.source-air { background: rgba(64, 158, 255, 0.2); color: #409EFF; border: 1px solid rgba(64, 158, 255, 0.3); }
    &.source-water { background: rgba(103, 194, 58, 0.2); color: #67C23A; border: 1px solid rgba(103, 194, 58, 0.3); }
    &.source-shore { background: rgba(230, 162, 60, 0.2); color: #E6A23C; border: 1px solid rgba(230, 162, 60, 0.3); }
  }
  
  .warning-detail {
    display: flex; flex-direction: column; gap: 2px;
    .warning-title { font-size: 12px; color: #fff; }
    .warning-desc { font-size: 11px; color: #909399; white-space: nowrap; overflow: hidden; text-overflow: ellipsis; }
  }
  
  .location-info {
    display: flex; align-items: center; gap: 4px; font-size: 12px;
    .locate-icon { cursor: pointer; color: #409EFF; &:hover { color: #66b1ff; } }
  }
  
  .time-cell { display: flex; flex-direction: column; gap: 2px; font-size: 12px;
    .overdue-tag { font-size: 10px; color: #F56C6C; }
  }
  
  .evidence-cell { display: flex; flex-wrap: wrap; gap: 4px; }
  .evidence-tag { cursor: pointer; &:hover { opacity: 0.8; } }
  
  .workflow-cell {
    display: flex; flex-direction: column; gap: 8px;
    
    .workflow-steps { display: flex; align-items: center; }
    
    .step {
      display: flex; flex-direction: column; align-items: center; gap: 2px;
      .step-icon { width: 20px; height: 20px; border-radius: 50%; display: flex; align-items: center; justify-content: center; font-size: 10px; background: rgba(144, 147, 153, 0.3); color: #909399; }
      .step-label { font-size: 10px; color: #909399; }
      
      &.active { .step-icon { background: rgba(64, 158, 255, 0.3); color: #409EFF; } .step-label { color: #409EFF; } }
      &.completed { .step-icon { background: rgba(103, 194, 58, 0.3); color: #67C23A; } .step-label { color: #67C23A; } }
    }
    
    .step-line { width: 20px; height: 2px; background: rgba(144, 147, 153, 0.3);
      &.active { background: rgba(64, 158, 255, 0.5); }
    }
    
    .workflow-actions { display: flex; gap: 4px; flex-wrap: wrap; }
  }
  
  .ai-suggestion-panel {
    background: rgba(64, 158, 255, 0.1); border-radius: 8px; padding: 16px; margin-bottom: 16px;
    border: 1px solid rgba(64, 158, 255, 0.2);
    
    .panel-title { font-size: 14px; font-weight: 500; color: #409EFF; margin-bottom: 12px; display: flex; align-items: center; gap: 8px; }
    .ai-icon { color: #409EFF; }
    
    .main-suggestion { font-size: 13px; color: #c0c4cc; line-height: 1.6; margin-bottom: 12px; }
    
    .action-steps { .step { display: flex; align-items: flex-start; gap: 8px; margin-bottom: 8px;
      .step-num { width: 18px; height: 18px; border-radius: 50%; background: #409EFF; color: #fff; display: flex; align-items: center; justify-content: center; font-size: 11px; flex-shrink: 0; }
      .step-text { font-size: 12px; color: #c0c4cc; line-height: 1.5; }
    }}
    
    .similar-cases { margin-top: 12px; padding-top: 12px; border-top: 1px solid rgba(64, 158, 255, 0.1);
      .cases-title { font-size: 12px; color: #909399; margin-bottom: 8px; }
      .case-list { display: flex; flex-direction: column; gap: 6px; }
      .case-item { display: flex; justify-content: space-between; align-items: center; padding: 8px; background: rgba(13, 35, 57, 0.4); border-radius: 4px; cursor: pointer;
        &:hover { background: rgba(13, 35, 57, 0.6); }
        .case-title { font-size: 12px; color: #c0c4cc; }
        .case-result { font-size: 11px; color: #67C23A; }
      }
    }
  }
  
  .source-display { display: inline-flex; align-items: center; gap: 4px; padding: 2px 8px; border-radius: 4px; font-size: 12px; }
  
  .related-data, .related-devices {
    margin-top: 16px;
    h4 { font-size: 13px; color: #c0c4cc; margin-bottom: 8px; }
  }
  
  .data-grid { display: grid; grid-template-columns: repeat(2, 1fr); gap: 8px; }
  .data-item { display: flex; justify-content: space-between; padding: 8px; background: rgba(13, 35, 57, 0.4); border-radius: 4px;
    .data-label { font-size: 12px; color: #909399; }
    .data-value { font-size: 12px; color: #fff; font-weight: 500; }
  }
  
  .device-list { display: flex; flex-direction: column; gap: 6px; }
  .device-item { display: flex; align-items: center; gap: 8px; padding: 8px; background: rgba(13, 35, 57, 0.4); border-radius: 4px;
    .device-name { flex: 1; font-size: 12px; color: #c0c4cc; }
  }
  
  .drawer-footer { display: flex; justify-content: flex-end; gap: 8px; }
  
  .handle-drawer, .dispatch-drawer {
    .handle-header, .dispatch-header { display: flex; align-items: center; gap: 12px; margin-bottom: 16px; }
    .handle-title, .dispatch-title { font-size: 16px; color: #fff; }
  }
  
  .ai-recommendation {
    background: rgba(64, 158, 255, 0.1); border-radius: 8px; padding: 12px; margin-bottom: 16px;
    
    .recommendation-title { font-size: 13px; color: #409EFF; margin-bottom: 8px; display: flex; align-items: center; gap: 6px; }
    .recommendation-list { display: flex; flex-direction: column; gap: 8px; }
    
    .recommendation-item {
      display: flex; align-items: center; gap: 12px; padding: 10px; background: rgba(13, 35, 57, 0.4); border-radius: 6px; cursor: pointer; border: 2px solid transparent;
      
      &.active, &:hover { border-color: #409EFF; }
      
      .person-info { flex: 1; display: flex; flex-direction: column; gap: 2px;
        .person-name { font-size: 13px; color: #fff; }
        .person-role { font-size: 11px; color: #909399; }
        .person-distance { font-size: 10px; color: #67C23A; }
      }
      
      .person-score { text-align: center;
        .score-value { font-size: 18px; font-weight: bold; color: #409EFF; }
        .score-label { font-size: 10px; color: #909399; }
      }
    }
  }
  
  .rule-config-drawer {
    .config-section { margin-bottom: 20px; padding-bottom: 16px; border-bottom: 1px solid rgba(64, 158, 255, 0.1);
      h4 { font-size: 14px; color: #c0c4cc; margin-bottom: 12px; }
    }
    
    .unit { margin-left: 8px; color: #909399; font-size: 12px; }
    
    .preview-section {
      background: rgba(64, 158, 255, 0.1); border-radius: 8px; padding: 12px;
      
      h4 { font-size: 13px; color: #409EFF; margin-bottom: 8px; }
      .preview-item { display: flex; align-items: center; gap: 8px; margin-bottom: 6px;
        .label { font-size: 12px; color: #909399; }
        .value { font-size: 14px; font-weight: bold; color: #fff;
          &.changed { color: #F56C6C; }
        }
        .change-info { font-size: 11px; color: #F56C6C; }
      }
    }
  }
  
  .drill-drawer { .drill-chart { width: 100%; height: 250px; } }
  
  .evidence-drawer {
    .evidence-header { display: flex; justify-content: space-between; align-items: center; margin-bottom: 16px; }
    .evidence-title { font-size: 16px; color: #fff; }
    .evidence-list { display: flex; flex-direction: column; gap: 8px; }
    .evidence-item { display: flex; align-items: center; gap: 12px; padding: 12px; background: rgba(13, 35, 57, 0.4); border-radius: 6px;
      .evidence-icon { color: #409EFF; }
      .evidence-info { flex: 1; display: flex; flex-direction: column; gap: 2px;
        .evidence-name { font-size: 13px; color: #fff; }
        .evidence-meta { font-size: 11px; color: #909399; }
      }
    }
  }
  
  .batch-result {
    .result-summary { display: flex; align-items: center; gap: 8px; margin-bottom: 16px;
      .success-icon { color: #67C23A; font-size: 20px; }
      .success-text { color: #67C23A; font-size: 14px; }
      .failed-icon { color: #F56C6C; font-size: 20px; margin-left: 16px; }
      .failed-text { color: #F56C6C; font-size: 14px; }
    }
    
    .failed-list { background: rgba(245, 108, 108, 0.1); border-radius: 6px; padding: 12px;
      h4 { font-size: 12px; color: #F56C6C; margin-bottom: 8px; }
      .failed-item { display: flex; justify-content: space-between; padding: 6px 0; border-bottom: 1px solid rgba(245, 108, 108, 0.1);
        .item-name { font-size: 12px; color: #c0c4cc; }
        .item-reason { font-size: 11px; color: #F56C6C; }
      }
    }
  }
  
  .escalate-dialog {
    p { font-size: 14px; color: #c0c4cc; margin-bottom: 8px; }
    .escalate-hint { font-size: 12px; color: #F56C6C; }
  }
}

:deep(.overdue-row) {
  background: rgba(245, 108, 108, 0.1) !important;
  animation: rowBlink 2s infinite;
}

@keyframes rowBlink {
  0%, 100% { background: rgba(245, 108, 108, 0.1); }
  50% { background: rgba(245, 108, 108, 0.2); }
}

:deep(.el-table) {
  --el-table-bg-color: transparent;
  --el-table-tr-bg-color: transparent;
  --el-table-header-bg-color: rgba(13, 35, 57, 0.6);
  --el-table-row-hover-bg-color: rgba(64, 158, 255, 0.1);
  --el-table-border-color: rgba(64, 158, 255, 0.1);
  --el-table-text-color: #c0c4cc;
  --el-table-header-text-color: #fff;
}

:deep(.el-drawer) {
  .el-drawer__header { margin-bottom: 0; padding: 16px; border-bottom: 1px solid rgba(64, 158, 255, 0.1); }
  .el-drawer__title { color: #fff; font-size: 16px; }
  .el-drawer__body { background: rgba(13, 35, 57, 0.95); padding: 16px; }
}

:deep(.el-dialog) {
  background: rgba(13, 35, 57, 0.95);
  border: 1px solid rgba(64, 158, 255, 0.2);
  .el-dialog__title { color: #fff; }
  .el-dialog__body { color: #c0c4cc; }
}

:deep(.el-descriptions) {
  --el-descriptions-item-bordered-label-background: rgba(13, 35, 57, 0.6);
  .el-descriptions__label { color: #909399; }
  .el-descriptions__content { color: #c0c4cc; }
}

:deep(.el-form-item__label) { color: #c0c4cc; }
:deep(.el-input__wrapper), :deep(.el-textarea__inner) { background: rgba(13, 35, 57, 0.6) !important; border-color: rgba(64, 158, 255, 0.2) !important; }
:deep(.el-input__inner), :deep(.el-textarea__inner) { color: #c0c4cc !important; }
:deep(.el-slider__runway) { background: rgba(64, 158, 255, 0.2); }
:deep(.el-slider__bar) { background: #409EFF; }
:deep(.el-slider__button) { border-color: #409EFF; }

@media (max-width: 1400px) {
  .warning-center {
    .warning-stats {
      .stat-card { min-width: 120px; padding: 12px;
        .stat-icon { font-size: 24px; }
        .stat-content { .stat-value { font-size: 24px; } }
      }
    }
    
    .warning-body {
      .left-section { width: 340px; }
    }
  }
}

@media (max-width: 1200px) {
  .warning-center {
    .warning-body {
      flex-direction: column;
      .left-section { width: 100%; }
      .right-section { width: 100%; }
    }
    
    .panel-card {
      .chart-container { height: 160px; }
    }
  }
}

@media (max-width: 768px) {
  .warning-center {
    padding: 8px;
    
    .warning-header {
      flex-direction: column; gap: 8px; align-items: stretch;
      .header-left { justify-content: space-between; }
      .header-right { justify-content: space-between; }
    }
    
    .warning-stats {
      .stat-card { min-width: calc(50% - 6px); }
    }
    
    .filter-panel {
      .filter-row { flex-direction: column;
        .filter-item { min-width: 100%; }
      }
    }
    
    .aws-summary, .efficiency-summary {
      flex-direction: column;
      .summary-item, .summary-stat { min-width: 100%; }
    }
  }
}

@media (max-width: 480px) {
  .warning-center {
    .warning-stats {
      .stat-card { min-width: 100%; }
    }
    
    .warning-card-list {
      .warning-card {
        .card-actions { flex-direction: column;
          .el-button { width: 100%; }
        }
      }
    }
  }
}
</style>