<!-- src/views/marine-supervision/IllegalBreeding.vue -->
<template>
  <div class="violation-detection-page">
    <div class="page-header">
      <div class="header-left">
        <div class="title-group">
          <h1 class="page-title">
            <span class="title-icon">🛰️</span>
            违规养殖智能识别系统
          </h1>
          <p class="page-subtitle">卫星遥感 + AI深度学习 · 全域监管闭环处置</p>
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
        <el-button class="action-btn" @click="refreshAllData" :loading="loading">
          <el-icon><Refresh /></el-icon>
          刷新数据
        </el-button>
        <el-button class="action-btn primary" @click="exportReport">
          <el-icon><Download /></el-icon>
          导出报告
        </el-button>
      </div>
    </div>

    <div class="kpi-section">
      <div class="kpi-grid">
        <div class="kpi-card danger">
          <div class="kpi-glow"></div>
          <div class="kpi-icon">
            <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
              <path d="M10.29 3.86L1.82 18a2 2 0 0 0 1.71 3h16.94a2 2 0 0 0 1.71-3L13.71 3.86a2 2 0 0 0-3.42 0z"/>
              <line x1="12" y1="9" x2="12" y2="13"/><line x1="12" y1="17" x2="12.01" y2="17"/>
            </svg>
          </div>
          <div class="kpi-content">
            <div class="kpi-value">{{ kpiData.unprocessed }}</div>
            <div class="kpi-label">未处理违规</div>
          </div>
          <div class="kpi-trend negative">
            <span class="trend-icon">↑</span>
            <span>{{ kpiData.unprocessedTrend }}%</span>
          </div>
        </div>

        <div class="kpi-card warning">
          <div class="kpi-glow"></div>
          <div class="kpi-icon">
            <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
              <circle cx="12" cy="12" r="10"/><polyline points="12,6 12,12 16,14"/>
            </svg>
          </div>
          <div class="kpi-content">
            <div class="kpi-value">{{ kpiData.processing }}</div>
            <div class="kpi-label">处理中</div>
          </div>
          <div class="kpi-trend neutral">
            <span class="trend-icon">→</span>
            <span>{{ kpiData.processingTrend }}%</span>
          </div>
        </div>

        <div class="kpi-card success">
          <div class="kpi-glow"></div>
          <div class="kpi-icon">
            <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
              <path d="M22 11.08V12a10 10 0 1 1-5.93-9.14"/>
              <polyline points="22,4 12,14.01 9,11.01"/>
            </svg>
          </div>
          <div class="kpi-content">
            <div class="kpi-value">{{ kpiData.resolved }}</div>
            <div class="kpi-label">已处理</div>
          </div>
          <div class="kpi-trend positive">
            <span class="trend-icon">↑</span>
            <span>{{ kpiData.resolvedTrend }}%</span>
          </div>
        </div>

        <div class="kpi-card highlight">
          <div class="kpi-glow"></div>
          <div class="kpi-icon">
            <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
              <path d="M12 22s8-4 8-10V5l-8-3-8 3v7c0 6 8 10 8 10z"/>
            </svg>
          </div>
          <div class="kpi-content">
            <div class="kpi-value">{{ kpiData.recurrenceRate }}%</div>
            <div class="kpi-label">违规复发率</div>
          </div>
          <div class="kpi-trend positive">
            <span class="trend-icon">↓</span>
            <span>较上月下降</span>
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
            <div class="kpi-value">{{ kpiData.avgProcessTime }}h</div>
            <div class="kpi-label">平均处置时长</div>
          </div>
          <div class="kpi-trend positive">
            <span class="trend-icon">↓</span>
            <span>效率提升{{ kpiData.efficiencyImprove }}%</span>
          </div>
        </div>

        <div class="kpi-card">
          <div class="kpi-glow"></div>
          <div class="kpi-icon">
            <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
              <circle cx="12" cy="12" r="3"/><path d="M19.4 15a1.65 1.65 0 0 0 .33 1.82l.06.06a2 2 0 0 1 0 2.83 2 2 0 0 1-2.83 0l-.06-.06a1.65 1.65 0 0 0-1.82-.33 1.65 1.65 0 0 0-1 1.51V21a2 2 0 0 1-2 2 2 2 0 0 1-2-2v-.09A1.65 1.65 0 0 0 9 19.4a1.65 1.65 0 0 0-1.82.33l-.06.06a2 2 0 0 1-2.83 0 2 2 0 0 1 0-2.83l.06-.06a1.65 1.65 0 0 0 .33-1.82 1.65 1.65 0 0 0-1.51-1H3a2 2 0 0 1-2-2 2 2 0 0 1 2-2h.09A1.65 1.65 0 0 0 4.6 9a1.65 1.65 0 0 0-.33-1.82l-.06-.06a2 2 0 0 1 0-2.83 2 2 0 0 1 2.83 0l.06.06a1.65 1.65 0 0 0 1.82.33H9a1.65 1.65 0 0 0 1-1.51V3a2 2 0 0 1 2-2 2 2 0 0 1 2 2v.09a1.65 1.65 0 0 0 1 1.51 1.65 1.65 0 0 0 1.82-.33l.06-.06a2 2 0 0 1 2.83 0 2 2 0 0 1 0 2.83l-.06.06a1.65 1.65 0 0 0-.33 1.82V9a1.65 1.65 0 0 0 1.51 1H21a2 2 0 0 1 2 2 2 2 0 0 1-2 2h-.09a1.65 1.65 0 0 0-1.51 1z"/>
            </svg>
          </div>
          <div class="kpi-content">
            <div class="kpi-value">{{ kpiData.detectionRate }}%</div>
            <div class="kpi-label">AI识别准确率</div>
          </div>
          <div class="kpi-trend positive">
            <span class="trend-icon">↑</span>
            <span>+{{ kpiData.detectionImprove }}%</span>
          </div>
        </div>
      </div>
    </div>

    <div class="main-content">
      <div class="left-section">
        <div class="map-card">
          <div class="card-header">
            <div class="header-title">
              <span class="title-icon">📍</span>
              <h3>违规养殖分布地图</h3>
            </div>
            <div class="map-controls">
              <el-select v-model="mapBaseLayer" size="small" @change="switchBaseLayer">
                <el-option label="矢量地图" value="vec" />
                <el-option label="卫星影像" value="img" />
                <el-option label="地形图" value="ter" />
              </el-select>
              <el-checkbox v-model="showHeatmap" @change="toggleHeatmap">热力图</el-checkbox>
              <el-checkbox v-model="showLegalPoints" @change="toggleLegalPoints">合法点</el-checkbox>
            </div>
          </div>
          <div class="card-body">
            <div class="map-wrapper">
              <div id="violation-map" class="map-container"></div>
              
              <div class="map-toolbar">
                <el-button-group>
                  <el-button size="small" @click="zoomIn">+</el-button>
                  <el-button size="small" @click="zoomOut">-</el-button>
                  <el-button size="small" @click="resetMapView">重置</el-button>
                </el-button-group>
                <el-button size="small" @click="toggleFullscreen">
                  <el-icon><FullScreen /></el-icon>
                </el-button>
              </div>
              
              <div class="map-legend">
                <div class="legend-title">状态图例</div>
                <div class="legend-items">
                  <div class="legend-item">
                    <span class="legend-marker danger"></span>
                    <span>未处理</span>
                  </div>
                  <div class="legend-item">
                    <span class="legend-marker warning"></span>
                    <span>处理中</span>
                  </div>
                  <div class="legend-item">
                    <span class="legend-marker success"></span>
                    <span>已处理</span>
                  </div>
                  <div class="legend-item">
                    <span class="legend-marker legal"></span>
                    <span>合法</span>
                  </div>
                </div>
                <div class="legend-divider"></div>
                <div class="legend-title">类型图例</div>
                <div class="legend-items">
                  <div class="legend-item">
                    <span class="legend-type overrange"></span>
                    <span>超范围养殖</span>
                  </div>
                  <div class="legend-item">
                    <span class="legend-type cage"></span>
                    <span>非法网箱</span>
                  </div>
                  <div class="legend-item">
                    <span class="legend-type prohibited"></span>
                    <span>禁养区养殖</span>
                  </div>
                </div>
              </div>
              
              <div class="heatmap-legend" v-if="showHeatmap">
                <div class="heatmap-title">违规密度</div>
                <div class="heatmap-bar"></div>
                <div class="heatmap-labels">
                  <span>低</span>
                  <span>中</span>
                  <span>高</span>
                </div>
              </div>
            </div>
          </div>
        </div>

        <div class="charts-section">
          <div class="chart-card">
            <div class="card-header">
              <div class="header-title">
                <span class="title-icon">📊</span>
                <h3>违规类型分布</h3>
              </div>
            </div>
            <div class="card-body">
              <div ref="pieChartRef" class="chart-container"></div>
            </div>
          </div>
          
          <div class="chart-card">
            <div class="card-header">
              <div class="header-title">
                <span class="title-icon">📈</span>
                <h3>月度趋势分析</h3>
              </div>
              <el-select v-model="trendPeriod" size="small" style="width: 100px;">
                <el-option label="近6月" value="6" />
                <el-option label="近12月" value="12" />
              </el-select>
            </div>
            <div class="card-body">
              <div ref="lineChartRef" class="chart-container"></div>
            </div>
          </div>
        </div>
      </div>

      <div class="right-section">
        <div class="list-card">
          <div class="card-header">
            <div class="header-title">
              <span class="title-icon">📋</span>
              <h3>违规识别记录</h3>
              <span class="record-count">共{{ totalViolations }}条</span>
            </div>
            <div class="filter-controls">
              <el-select v-model="statusFilter" size="small" placeholder="状态">
                <el-option label="全部状态" value="all" />
                <el-option label="未处理" value="unprocessed" />
                <el-option label="处理中" value="processing" />
                <el-option label="已处理" value="resolved" />
              </el-select>
              <el-select v-model="typeFilter" size="small" placeholder="类型">
                <el-option label="全部类型" value="all" />
                <el-option label="超范围养殖" value="overrange" />
                <el-option label="非法网箱" value="cage" />
                <el-option label="禁养区养殖" value="prohibited" />
              </el-select>
            </div>
          </div>
          <div class="card-body">
            <div class="violation-list">
              <div 
                class="violation-card" 
                v-for="item in filteredViolations" 
                :key="item.id"
                :class="'status-' + item.statusClass"
                @click="showViolationDetail(item)">
                <div class="card-status-bar" :class="item.statusClass"></div>
                <div class="card-content">
                  <div class="card-top">
                    <div class="type-badge" :class="item.typeClass">
                      <span class="type-icon">{{ getTypeIcon(item.type) }}</span>
                      <span class="type-text">{{ item.type }}</span>
                    </div>
                    <el-tag :type="getStatusTagType(item.statusClass)" size="small" effect="dark">
                      {{ item.status }}
                    </el-tag>
                  </div>
                  
                  <div class="card-title">{{ item.location }}</div>
                  
                  <div class="card-meta">
                    <div class="meta-item">
                      <el-icon><Location /></el-icon>
                      <span>{{ item.region }}</span>
                    </div>
                    <div class="meta-item">
                      <el-icon><Calendar /></el-icon>
                      <span>{{ item.detectedTime }}</span>
                    </div>
                  </div>
                  
                  <div class="card-info">
                    <div class="info-item">
                      <span class="info-label">面积</span>
                      <span class="info-value">{{ item.area }}亩</span>
                    </div>
                    <div class="info-item">
                      <span class="info-label">置信度</span>
                      <span class="info-value" :class="getConfidenceClass(item.confidence)">{{ item.confidence }}%</span>
                    </div>
                  </div>
                  
                  <div class="card-actions">
                    <el-button 
                      type="danger" 
                      size="small" 
                      v-if="item.statusClass === 'danger'"
                      @click.stop="dispatchTask(item)">
                      <el-icon><Position /></el-icon>
                      一键派单
                    </el-button>
                    <el-button 
                      type="warning" 
                      size="small" 
                      v-if="item.statusClass === 'warning'"
                      @click.stop="uploadEvidence(item)">
                      <el-icon><Upload /></el-icon>
                      上传证据
                    </el-button>
                    <el-button 
                      type="success" 
                      size="small" 
                      v-if="item.statusClass === 'success'"
                      @click.stop="viewResult(item)">
                      <el-icon><View /></el-icon>
                      查看结果
                    </el-button>
                  </div>
                </div>
              </div>
            </div>
            <div class="list-pagination">
              <el-pagination
                v-model:current-page="currentPage"
                :page-size="pageSize"
                :total="totalViolations"
                layout="prev, pager, next"
                small
                @current-change="handlePageChange"
              />
            </div>
          </div>
        </div>

        <div class="stats-card">
          <div class="card-header">
            <div class="header-title">
              <span class="title-icon">📈</span>
              <h3>区域统计</h3>
            </div>
            <el-select v-model="statsPeriod" size="small" style="width: 90px;">
              <el-option label="本周" value="week" />
              <el-option label="本月" value="month" />
              <el-option label="本季" value="quarter" />
            </el-select>
          </div>
          <div class="card-body">
            <div class="region-stats">
              <div class="region-item" v-for="region in regionStats" :key="region.name">
                <div class="region-header">
                  <span class="region-name">{{ region.name }}</span>
                  <span class="region-total">{{ region.total }}处</span>
                </div>
                <div class="region-bar">
                  <div class="bar-segment danger" :style="{ width: region.unprocessedPercent + '%' }"></div>
                  <div class="bar-segment warning" :style="{ width: region.processingPercent + '%' }"></div>
                  <div class="bar-segment success" :style="{ width: region.resolvedPercent + '%' }"></div>
                </div>
                <div class="region-legend">
                  <span class="legend-text danger">{{ region.unprocessed }}未处理</span>
                  <span class="legend-text warning">{{ region.processing }}处理中</span>
                  <span class="legend-text success">{{ region.resolved }}已处理</span>
                </div>
              </div>
            </div>
          </div>
        </div>
      </div>
    </div>

    <el-dialog 
      v-model="showEvidenceDialog" 
      title="" 
      width="900px"
      class="evidence-dialog"
      destroy-on-close>
      <template #header>
        <div class="dialog-header" v-if="selectedViolation">
          <div class="dialog-title">
            <span class="type-badge large" :class="selectedViolation.typeClass">
              <span class="type-icon">{{ getTypeIcon(selectedViolation.type) }}</span>
              <span class="type-text">{{ selectedViolation.type }}</span>
            </span>
            <span class="location-text">{{ selectedViolation.location }}</span>
            <el-tag :type="getStatusTagType(selectedViolation.statusClass)" effect="dark">
              {{ selectedViolation.status }}
            </el-tag>
          </div>
          <div class="dialog-id">违规编号: {{ selectedViolation.id }}</div>
        </div>
      </template>
      
      <div class="evidence-content" v-if="selectedViolation">
        <el-tabs v-model="evidenceTab" class="evidence-tabs">
          <el-tab-pane label="卫星影像" name="satellite">
            <div class="satellite-section">
              <div class="image-main">
                <img :src="selectedViolation.satelliteImage" alt="卫星影像" />
                <div class="image-overlay">
                  <div class="violation-boundary"></div>
                </div>
                <div class="image-info">
                  <span class="info-tag">测量面积: {{ selectedViolation.area }}亩</span>
                </div>
              </div>
              <div class="image-history">
                <div class="history-title">历史影像对比</div>
                <div class="history-images">
                  <div class="history-item" v-for="(img, index) in selectedViolation.historyImages" :key="index">
                    <img :src="img.url" :alt="'历史影像' + (index + 1)" />
                    <span class="history-date">{{ img.date }}</span>
                  </div>
                </div>
              </div>
            </div>
          </el-tab-pane>
          
          <el-tab-pane label="AI识别详情" name="ai">
            <div class="ai-section">
              <div class="ai-grid">
                <div class="ai-item">
                  <div class="ai-label">违规类型</div>
                  <div class="ai-value">{{ selectedViolation.type }}</div>
                </div>
                <div class="ai-item">
                  <div class="ai-label">AI置信度</div>
                  <div class="ai-value">
                    <el-progress 
                      :percentage="selectedViolation.confidence" 
                      :color="getConfidenceColor(selectedViolation.confidence)"
                      :stroke-width="8"
                    />
                  </div>
                </div>
                <div class="ai-item">
                  <div class="ai-label">识别模型</div>
                  <div class="ai-value">{{ selectedViolation.aiModel }}</div>
                </div>
                <div class="ai-item">
                  <div class="ai-label">识别时间</div>
                  <div class="ai-value">{{ selectedViolation.detectedTime }}</div>
                </div>
              </div>
              <div class="ai-description">
                <div class="desc-label">违规特征描述</div>
                <div class="desc-content">{{ selectedViolation.description }}</div>
              </div>
              <div class="ai-evidence">
                <div class="evidence-label">AI判定依据</div>
                <ul class="evidence-list">
                  <li v-for="(evidence, index) in selectedViolation.evidenceList" :key="index">
                    <span class="evidence-icon">✓</span>
                    {{ evidence }}
                  </li>
                </ul>
              </div>
            </div>
          </el-tab-pane>
          
          <el-tab-pane label="处置记录" name="process">
            <div class="process-section">
              <div class="timeline">
                <div class="timeline-item" v-for="(record, index) in selectedViolation.processRecords" :key="index">
                  <div class="timeline-marker" :class="record.status"></div>
                  <div class="timeline-content">
                    <div class="timeline-header">
                      <span class="timeline-title">{{ record.action }}</span>
                      <span class="timeline-time">{{ record.time }}</span>
                    </div>
                    <div class="timeline-detail">{{ record.detail }}</div>
                    <div class="timeline-operator">操作人: {{ record.operator }}</div>
                  </div>
                </div>
              </div>
            </div>
          </el-tab-pane>
        </el-tabs>
      </div>
      <template #footer>
        <div class="dialog-footer">
          <el-button @click="showEvidenceDialog = false">关闭</el-button>
          <el-button type="danger" v-if="selectedViolation?.statusClass === 'danger'" @click="dispatchFromDialog">
            <el-icon><Position /></el-icon>
            一键派单
          </el-button>
        </div>
      </template>
    </el-dialog>

    <el-dialog 
      v-model="showDispatchDialog" 
      title="执法任务派单" 
      width="600px"
      class="dispatch-dialog">
      <div class="dispatch-form" v-if="dispatchForm">
        <div class="form-section">
          <div class="section-title">违规信息</div>
          <div class="info-grid">
            <div class="info-item">
              <span class="info-label">违规点位</span>
              <span class="info-value">{{ dispatchForm.location }}</span>
            </div>
            <div class="info-item">
              <span class="info-label">违规类型</span>
              <span class="info-value">{{ dispatchForm.type }}</span>
            </div>
            <div class="info-item">
              <span class="info-label">违规面积</span>
              <span class="info-value">{{ dispatchForm.area }}亩</span>
            </div>
            <div class="info-item">
              <span class="info-label">所属区域</span>
              <span class="info-value">{{ dispatchForm.region }}</span>
            </div>
          </div>
        </div>
        
        <div class="form-section">
          <div class="section-title">派单信息</div>
          <el-form :model="dispatchForm" label-width="100px" class="dispatch-form-inner">
            <el-form-item label="执法部门" required>
              <el-select v-model="dispatchForm.department" style="width: 100%;" placeholder="请选择执法部门">
                <el-option label="广州市渔政支队" value="guangzhou" />
                <el-option label="佛山市渔政支队" value="foshan" />
                <el-option label="肇庆市渔政支队" value="zhaoqing" />
              </el-select>
            </el-form-item>
            <el-form-item label="负责人" required>
              <el-select v-model="dispatchForm.handler" style="width: 100%;" placeholder="请选择负责人">
                <el-option label="张队长" value="zhang" />
                <el-option label="李队长" value="li" />
                <el-option label="王队长" value="wang" />
              </el-select>
            </el-form-item>
            <el-form-item label="优先级">
              <el-radio-group v-model="dispatchForm.priority">
                <el-radio label="urgent">紧急</el-radio>
                <el-radio label="high">高</el-radio>
                <el-radio label="normal">普通</el-radio>
              </el-radio-group>
            </el-form-item>
            <el-form-item label="完成时限">
              <el-date-picker 
                v-model="dispatchForm.deadline" 
                type="datetime" 
                placeholder="选择日期时间"
                style="width: 100%;"
              />
            </el-form-item>
            <el-form-item label="任务说明">
              <el-input 
                v-model="dispatchForm.remark" 
                type="textarea" 
                :rows="3"
                placeholder="请输入任务说明..."
              />
            </el-form-item>
          </el-form>
        </div>
      </div>
      <template #footer>
        <el-button @click="showDispatchDialog = false">取消</el-button>
        <el-button type="primary" @click="submitDispatch">确认派单</el-button>
      </template>
    </el-dialog>

    <el-dialog 
      v-model="showUploadDialog" 
      title="处置证据上传" 
      width="600px"
      class="upload-dialog">
      <div class="upload-form" v-if="uploadForm">
        <div class="form-section">
          <div class="section-title">现场照片</div>
          <el-upload
            v-model:file-list="uploadForm.photos"
            action="#"
            list-type="picture-card"
            :auto-upload="false"
            :on-preview="handlePreview"
            :on-remove="handleRemove"
          >
            <el-icon><Plus /></el-icon>
          </el-upload>
        </div>
        
        <div class="form-section">
          <div class="section-title">处置信息</div>
          <el-form :model="uploadForm" label-width="100px">
            <el-form-item label="处置方式">
              <el-select v-model="uploadForm.method" style="width: 100%;">
                <el-option label="整改拆除" value="rectify" />
                <el-option label="行政处罚" value="penalty" />
                <el-option label="限期整改" value="deadline" />
              </el-select>
            </el-form-item>
            <el-form-item label="处置结果">
              <el-select v-model="uploadForm.result" style="width: 100%;">
                <el-option label="已完成" value="completed" />
                <el-option label="整改中" value="processing" />
                <el-option label="待验收" value="pending" />
              </el-select>
            </el-form-item>
            <el-form-item label="处置说明">
              <el-input 
                v-model="uploadForm.description" 
                type="textarea" 
                :rows="3"
                placeholder="请输入处置说明..."
              />
            </el-form-item>
          </el-form>
        </div>
      </div>
      <template #footer>
        <el-button @click="showUploadDialog = false">取消</el-button>
        <el-button type="primary" @click="submitEvidence">提交证据</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted, onUnmounted, nextTick } from 'vue'
import { ElMessage } from 'element-plus'
import { 
  Refresh, Download, Location, Calendar, FullScreen, 
  Position, Upload, View, Plus 
} from '@element-plus/icons-vue'
import * as echarts from 'echarts'

const loading = ref(false)
const mapInited = ref(false)
const mapInstance = ref(null)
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

const kpiData = reactive({
  unprocessed: 23,
  unprocessedTrend: 12,
  processing: 8,
  processingTrend: 5,
  resolved: 156,
  resolvedTrend: 28,
  recurrenceRate: 8.5,
  avgProcessTime: 36,
  efficiencyImprove: 15,
  detectionRate: 94.5,
  detectionImprove: 3.2
})

const mapBaseLayer = ref('vec')
const showHeatmap = ref(false)
const showLegalPoints = ref(false)
const trendPeriod = ref('6')
const statsPeriod = ref('month')

const statusFilter = ref('all')
const typeFilter = ref('all')
const currentPage = ref(1)
const pageSize = 5

const violations = reactive([
  {
    id: 'V2025081501',
    location: '恒兴南沙基地东侧水域',
    region: '广州市南沙区',
    type: '超范围养殖',
    typeClass: 'overrange',
    status: '未处理',
    statusClass: 'danger',
    area: 12.5,
    confidence: 96.8,
    detectedTime: '2025-08-15 09:23',
    longitude: 113.5234,
    latitude: 22.7891,
    satelliteImage: 'https://via.placeholder.com/800x400?text=卫星影像',
    historyImages: [
      { url: 'https://via.placeholder.com/150x100?text=2025-07', date: '2025-07-15' },
      { url: 'https://via.placeholder.com/150x100?text=2025-06', date: '2025-06-15' }
    ],
    aiModel: 'YOLOv8-Aqua v2.3',
    description: '检测到养殖区域超出许可证范围约12.5亩，疑似违规扩建养殖塘口',
    evidenceList: [
      '卫星影像显示养殖区域边界超出许可证范围',
      'AI模型识别置信度达96.8%，判定为高可信违规',
      '历史影像对比显示该区域为近期新建养殖设施'
    ],
    processRecords: [
      { action: 'AI识别发现', time: '2025-08-15 09:23', detail: '系统自动识别违规点位', operator: 'AI系统', status: 'pending' }
    ]
  },
  {
    id: 'V2025081502',
    location: '太二顺德基地北岸',
    region: '佛山市顺德区',
    type: '非法网箱',
    typeClass: 'cage',
    status: '处理中',
    statusClass: 'warning',
    area: 8.3,
    confidence: 94.2,
    detectedTime: '2025-08-14 14:56',
    longitude: 113.2456,
    latitude: 22.8234,
    satelliteImage: 'https://via.placeholder.com/800x400?text=卫星影像',
    historyImages: [
      { url: 'https://via.placeholder.com/150x100?text=2025-07', date: '2025-07-14' }
    ],
    aiModel: 'YOLOv8-Aqua v2.3',
    description: '检测到非法网箱养殖设施，面积约8.3亩',
    evidenceList: [
      '卫星影像显示密集网箱排列',
      '该区域未取得网箱养殖许可',
      'AI模型识别为非法网箱养殖'
    ],
    processRecords: [
      { action: 'AI识别发现', time: '2025-08-14 14:56', detail: '系统自动识别违规点位', operator: 'AI系统', status: 'pending' },
      { action: '派单处置', time: '2025-08-14 16:30', detail: '已派单至佛山市渔政支队', operator: '系统', status: 'processing' }
    ]
  },
  {
    id: 'V2025081503',
    location: '番禺石楼养殖区南端',
    region: '广州市番禺区',
    type: '禁养区养殖',
    typeClass: 'prohibited',
    status: '已处理',
    statusClass: 'success',
    area: 5.6,
    confidence: 98.1,
    detectedTime: '2025-08-10 11:42',
    longitude: 113.4567,
    latitude: 22.9123,
    satelliteImage: 'https://via.placeholder.com/800x400?text=卫星影像',
    historyImages: [
      { url: 'https://via.placeholder.com/150x100?text=2025-07', date: '2025-07-10' }
    ],
    aiModel: 'YOLOv8-Aqua v2.3',
    description: '在生态保护红线范围内检测到养殖活动',
    evidenceList: [
      '养殖区域位于生态保护红线内',
      '该区域明确禁止任何养殖活动',
      '已依法拆除违规养殖设施'
    ],
    processRecords: [
      { action: 'AI识别发现', time: '2025-08-10 11:42', detail: '系统自动识别违规点位', operator: 'AI系统', status: 'pending' },
      { action: '派单处置', time: '2025-08-10 14:20', detail: '已派单至广州市渔政支队', operator: '系统', status: 'processing' },
      { action: '现场核查', time: '2025-08-11 09:00', detail: '执法人员现场确认违规事实', operator: '张队长', status: 'processing' },
      { action: '处置完成', time: '2025-08-12 16:30', detail: '已完成违规设施拆除', operator: '李队长', status: 'completed' }
    ]
  },
  {
    id: 'V2025081504',
    location: '高要金利养殖区西区',
    region: '肇庆市高要区',
    type: '超范围养殖',
    typeClass: 'overrange',
    status: '未处理',
    statusClass: 'danger',
    area: 18.2,
    confidence: 92.5,
    detectedTime: '2025-08-15 08:15',
    longitude: 112.4567,
    latitude: 23.0234,
    satelliteImage: 'https://via.placeholder.com/800x400?text=卫星影像',
    historyImages: [],
    aiModel: 'YOLOv8-Aqua v2.3',
    description: '检测到养殖区域超出许可证范围约18.2亩',
    evidenceList: [
      '卫星影像显示养殖区域明显超出许可范围',
      'AI模型识别置信度92.5%'
    ],
    processRecords: [
      { action: 'AI识别发现', time: '2025-08-15 08:15', detail: '系统自动识别违规点位', operator: 'AI系统', status: 'pending' }
    ]
  },
  {
    id: 'V2025081505',
    location: '南海九江养殖区东岸',
    region: '佛山市南海区',
    type: '非法网箱',
    typeClass: 'cage',
    status: '处理中',
    statusClass: 'warning',
    area: 6.8,
    confidence: 95.3,
    detectedTime: '2025-08-13 16:42',
    longitude: 113.0123,
    latitude: 22.8567,
    satelliteImage: 'https://via.placeholder.com/800x400?text=卫星影像',
    historyImages: [],
    aiModel: 'YOLOv8-Aqua v2.3',
    description: '检测到非法网箱养殖设施',
    evidenceList: [
      '卫星影像显示网箱设施',
      '该区域未取得网箱养殖许可'
    ],
    processRecords: [
      { action: 'AI识别发现', time: '2025-08-13 16:42', detail: '系统自动识别违规点位', operator: 'AI系统', status: 'pending' },
      { action: '派单处置', time: '2025-08-13 18:00', detail: '已派单至佛山市渔政支队', operator: '系统', status: 'processing' }
    ]
  },
  {
    id: 'V2025081506',
    location: '恒兴南沙基地生鱼区',
    region: '广州市南沙区',
    type: '超范围养殖',
    typeClass: 'overrange',
    status: '已处理',
    statusClass: 'success',
    area: 3.2,
    confidence: 89.6,
    detectedTime: '2025-08-08 10:30',
    longitude: 113.5345,
    latitude: 22.7923,
    satelliteImage: 'https://via.placeholder.com/800x400?text=卫星影像',
    historyImages: [],
    aiModel: 'YOLOv8-Aqua v2.3',
    description: '检测到轻微超范围养殖',
    evidenceList: [
      '养殖区域略微超出许可范围',
      '已责令限期整改'
    ],
    processRecords: [
      { action: 'AI识别发现', time: '2025-08-08 10:30', detail: '系统自动识别违规点位', operator: 'AI系统', status: 'pending' },
      { action: '派单处置', time: '2025-08-08 14:00', detail: '已派单至广州市渔政支队', operator: '系统', status: 'processing' },
      { action: '处置完成', time: '2025-08-09 17:00', detail: '已完成整改', operator: '王队长', status: 'completed' }
    ]
  }
])

const legalPoints = reactive([
  { id: 'L001', name: '恒兴南沙基地-生鱼养殖区', longitude: 113.5345, latitude: 22.7856, area: 300 },
  { id: 'L002', name: '恒兴南沙基地-罗虾养殖区', longitude: 113.5289, latitude: 22.7823, area: 200 },
  { id: 'L003', name: '太二顺德基地', longitude: 113.2456, latitude: 22.8123, area: 150 },
  { id: 'L004', name: '番禺石楼养殖区', longitude: 113.4567, latitude: 22.9012, area: 180 },
  { id: 'L005', name: '高要金利养殖区', longitude: 112.4567, latitude: 23.0123, area: 220 }
])

const regionStats = reactive([
  { name: '广州市南沙区', total: 45, unprocessed: 12, processing: 8, resolved: 25, unprocessedPercent: 26.7, processingPercent: 17.8, resolvedPercent: 55.5 },
  { name: '佛山市顺德区', total: 38, unprocessed: 8, processing: 12, resolved: 18, unprocessedPercent: 21.1, processingPercent: 31.6, resolvedPercent: 47.3 },
  { name: '广州市番禺区', total: 32, unprocessed: 5, processing: 6, resolved: 21, unprocessedPercent: 15.6, processingPercent: 18.8, resolvedPercent: 65.6 },
  { name: '肇庆市高要区', total: 28, unprocessed: 6, processing: 4, resolved: 18, unprocessedPercent: 21.4, processingPercent: 14.3, resolvedPercent: 64.3 },
  { name: '佛山市南海区', total: 25, unprocessed: 4, processing: 5, resolved: 16, unprocessedPercent: 16, processingPercent: 20, resolvedPercent: 64 }
])

const filteredViolations = computed(() => {
  let result = [...violations]
  
  if (statusFilter.value !== 'all') {
    const statusMap = { unprocessed: 'danger', processing: 'warning', resolved: 'success' }
    result = result.filter(v => v.statusClass === statusMap[statusFilter.value])
  }
  
  if (typeFilter.value !== 'all') {
    result = result.filter(v => v.typeClass === typeFilter.value)
  }
  
  return result
})

const totalViolations = computed(() => filteredViolations.value.length)

const showEvidenceDialog = ref(false)
const showDispatchDialog = ref(false)
const showUploadDialog = ref(false)
const selectedViolation = ref(null)
const evidenceTab = ref('satellite')

const dispatchForm = reactive({
  id: '',
  location: '',
  type: '',
  area: 0,
  region: '',
  department: '',
  handler: '',
  priority: 'high',
  deadline: null,
  remark: ''
})

const uploadForm = reactive({
  id: '',
  photos: [],
  method: 'rectify',
  result: 'completed',
  description: ''
})

const pieChartRef = ref(null)
const lineChartRef = ref(null)
let pieChart = null
let lineChart = null

const getTypeIcon = (type) => {
  const icons = {
    '超范围养殖': '⬛',
    '非法网箱': '🔷',
    '禁养区养殖': '🔶',
    '无证养殖': '🔶'
  }
  return icons[type] || '📍'
}

const getStatusTagType = (statusClass) => {
  const types = { danger: 'danger', warning: 'warning', success: 'success' }
  return types[statusClass] || 'info'
}

const getConfidenceColor = (confidence) => {
  if (confidence >= 95) return '#00ff88'
  if (confidence >= 85) return '#ffaa00'
  return '#ff4d4f'
}

const getConfidenceClass = (confidence) => {
  if (confidence >= 95) return 'high'
  if (confidence >= 85) return 'medium'
  return 'low'
}

const TIANDITU_KEY = '428d3c52c83695507a674f14d1667c47'

const initMap = async () => {
  if (mapInited.value) return
  
  loading.value = true
  
  try {
    await nextTick()
    const container = document.getElementById('violation-map')
    if (!container) throw new Error('地图容器不存在')
    
    container.style.width = '100%'
    container.style.height = '100%'
    
    await loadMapApi()
    
    if (!window.T) throw new Error('天地图API加载失败')
    
    mapInstance.value = new window.T.Map('violation-map', {
      key: TIANDITU_KEY
    })
    
    const center = new window.T.LngLat(113.5, 23.0)
    mapInstance.value.centerAndZoom(center, 9)
    mapInstance.value.enableDrag()
    mapInstance.value.enableScrollWheelZoom()
    
    loadMapLayers()
    renderViolationPoints()
    
    mapInited.value = true
    ElMessage.success('地图加载成功')
  } catch (error) {
    console.error('地图初始化失败:', error)
    ElMessage.error('地图加载失败: ' + error.message)
  } finally {
    loading.value = false
  }
}

const loadMapApi = () => {
  return new Promise((resolve, reject) => {
    if (window.T) {
      resolve()
      return
    }
    
    const script = document.createElement('script')
    script.src = `https://api.tianditu.gov.cn/api?v=4.0&tk=${TIANDITU_KEY}`
    script.async = true
    
    const timeout = setTimeout(() => reject(new Error('API加载超时')), 10000)
    script.onload = () => { clearTimeout(timeout); resolve() }
    script.onerror = () => { clearTimeout(timeout); reject(new Error('API加载失败')) }
    
    document.head.appendChild(script)
  })
}

const loadMapLayers = () => {
  if (!mapInstance.value) return
  
  const layerType = mapBaseLayer.value
  let vecUrl, cvaUrl
  
  if (layerType === 'img') {
    vecUrl = `https://t0.tianditu.gov.cn/img_w/wmts?SERVICE=WMTS&REQUEST=GetTile&VERSION=1.0.0&LAYER=img&STYLE=default&TILEMATRIXSET=w&FORMAT=tiles&TILEMATRIX={z}&TILEROW={y}&TILECOL={x}&tk=${TIANDITU_KEY}`
    cvaUrl = `https://t0.tianditu.gov.cn/cia_w/wmts?SERVICE=WMTS&REQUEST=GetTile&VERSION=1.0.0&LAYER=cia&STYLE=default&TILEMATRIXSET=w&FORMAT=tiles&TILEMATRIX={z}&TILEROW={y}&TILECOL={x}&tk=${TIANDITU_KEY}`
  } else {
    vecUrl = `https://t0.tianditu.gov.cn/vec_w/wmts?SERVICE=WMTS&REQUEST=GetTile&VERSION=1.0.0&LAYER=vec&STYLE=default&TILEMATRIXSET=w&FORMAT=tiles&TILEMATRIX={z}&TILEROW={y}&TILECOL={x}&tk=${TIANDITU_KEY}`
    cvaUrl = `https://t0.tianditu.gov.cn/cva_w/wmts?SERVICE=WMTS&REQUEST=GetTile&VERSION=1.0.0&LAYER=cva&STYLE=default&TILEMATRIXSET=w&FORMAT=tiles&TILEMATRIX={z}&TILEROW={y}&TILECOL={x}&tk=${TIANDITU_KEY}`
  }
  
  const vecLayer = new window.T.TileLayer(vecUrl, { minZoom: 1, maxZoom: 18 })
  const cvaLayer = new window.T.TileLayer(cvaUrl, { minZoom: 1, maxZoom: 18 })
  
  mapInstance.value.addLayer(vecLayer)
  mapInstance.value.addLayer(cvaLayer)
}

const heatmapLayer = ref(null)

const renderViolationPoints = () => {
  if (!mapInstance.value) return
  
  mapInstance.value.clearOverLays()
  
  violations.forEach(point => {
    const lngLat = new window.T.LngLat(point.longitude, point.latitude)
    const iconUrl = getMarkerIcon(point.statusClass)
    const icon = new window.T.Icon({
      iconUrl: iconUrl,
      iconSize: new window.T.Point(28, 36),
      iconAnchor: new window.T.Point(14, 36)
    })
    
    const marker = new window.T.Marker(lngLat, { icon: icon })
    marker.on('click', () => showViolationDetail(point))
    mapInstance.value.addOverLay(marker)
  })
  
  if (showLegalPoints.value) {
    legalPoints.forEach(point => {
      const lngLat = new window.T.LngLat(point.longitude, point.latitude)
      const icon = new window.T.Icon({
        iconUrl: getMarkerIcon('legal'),
        iconSize: new window.T.Point(22, 30),
        iconAnchor: new window.T.Point(11, 30)
      })
      
      const marker = new window.T.Marker(lngLat, { icon: icon })
      mapInstance.value.addOverLay(marker)
    })
  }
  
  if (showHeatmap.value) {
    renderHeatmap()
  }
}

const getMarkerIcon = (statusClass) => {
  const iconColors = {
    danger: 'red',
    warning: 'orange',
    success: 'green',
    legal: 'gray'
  }
  const color = iconColors[statusClass] || 'blue'
  return `https://api.tianditu.gov.cn/v4.0/image/markers/${color}.png`
}

const switchBaseLayer = () => {
  loadMapLayers()
  renderViolationPoints()
}

const toggleHeatmap = () => {
  if (showHeatmap.value) {
    renderHeatmap()
    ElMessage.success('热力图已开启，显示违规密度分布')
  } else {
    removeHeatmap()
    ElMessage.info('热力图已关闭')
  }
}

const renderHeatmap = () => {
  if (!mapInstance.value) return
  
  removeHeatmap()
  
  const heatmapData = violations.map(v => ({
    lng: v.longitude,
    lat: v.latitude,
    count: v.statusClass === 'danger' ? 100 : v.statusClass === 'warning' ? 60 : 20
  }))
  
  if (window.T.HeatmapOverlay) {
    heatmapLayer.value = new window.T.HeatmapOverlay({
      radius: 30,
      opacity: 0.7,
      gradient: {
        0.2: '#00ff88',
        0.5: '#ffaa00',
        0.8: '#ff4d4f'
      }
    })
    
    heatmapLayer.value.setData(heatmapData)
    mapInstance.value.addLayer(heatmapLayer.value)
  } else {
    violations.forEach(v => {
      const lngLat = new window.T.LngLat(v.longitude, v.latitude)
      const circle = new window.T.Circle(lngLat, 500, {
        color: v.statusClass === 'danger' ? 'rgba(255, 77, 79, 0.3)' : 
               v.statusClass === 'warning' ? 'rgba(255, 170, 0, 0.25)' : 
               'rgba(0, 255, 136, 0.2)',
        weight: 2,
        opacity: 0.6,
        fillColor: v.statusClass === 'danger' ? '#ff4d4f' : 
                   v.statusClass === 'warning' ? '#ffaa00' : '#00ff88',
        fillOpacity: 0.3
      })
      mapInstance.value.addOverLay(circle)
    })
  }
}

const removeHeatmap = () => {
  if (heatmapLayer.value && mapInstance.value) {
    mapInstance.value.removeLayer(heatmapLayer.value)
    heatmapLayer.value = null
  }
}

const toggleLegalPoints = () => {
  renderViolationPoints()
}

const zoomIn = () => {
  if (mapInstance.value) mapInstance.value.zoomIn()
}

const zoomOut = () => {
  if (mapInstance.value) mapInstance.value.zoomOut()
}

const resetMapView = () => {
  if (mapInstance.value) {
    const center = new window.T.LngLat(113.5, 23.0)
    mapInstance.value.centerAndZoom(center, 9)
  }
}

const toggleFullscreen = () => {
  const container = document.getElementById('violation-map')
  if (container) {
    if (document.fullscreenElement) {
      document.exitFullscreen()
    } else {
      container.requestFullscreen()
    }
  }
}

const initCharts = () => {
  initPieChart()
  initLineChart()
}

const initPieChart = () => {
  if (!pieChartRef.value) return
  
  pieChart = echarts.init(pieChartRef.value)
  
  const option = {
    tooltip: {
      trigger: 'item',
      backgroundColor: 'rgba(10, 22, 40, 0.9)',
      borderColor: 'rgba(0, 195, 255, 0.3)',
      textStyle: { color: '#fff' }
    },
    legend: {
      orient: 'vertical',
      right: 10,
      top: 'center',
      textStyle: { color: '#a0d0ff', fontSize: 11 }
    },
    series: [{
      type: 'pie',
      radius: ['45%', '70%'],
      center: ['35%', '50%'],
      avoidLabelOverlap: false,
      itemStyle: {
        borderRadius: 6,
        borderColor: '#0a1628',
        borderWidth: 2
      },
      label: { show: false },
      emphasis: {
        label: {
          show: true,
          fontSize: 14,
          fontWeight: 'bold',
          color: '#fff'
        }
      },
      data: [
        { value: 45, name: '超范围养殖', itemStyle: { color: '#ff4d4f' } },
        { value: 28, name: '非法网箱', itemStyle: { color: '#00c3ff' } },
        { value: 18, name: '禁养区养殖', itemStyle: { color: '#ffaa00' } },
        { value: 12, name: '无证养殖', itemStyle: { color: '#a855f7' } }
      ]
    }]
  }
  
  pieChart.setOption(option)
}

const initLineChart = () => {
  if (!lineChartRef.value) return
  
  lineChart = echarts.init(lineChartRef.value)
  
  const option = {
    tooltip: {
      trigger: 'axis',
      backgroundColor: 'rgba(10, 22, 40, 0.9)',
      borderColor: 'rgba(0, 195, 255, 0.3)',
      textStyle: { color: '#fff' }
    },
    legend: {
      data: ['新增违规', '已处理'],
      textStyle: { color: '#a0d0ff', fontSize: 11 },
      top: 0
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
      axisLine: { lineStyle: { color: 'rgba(0, 195, 255, 0.3)' } },
      axisLabel: { color: '#a0d0ff', fontSize: 11 }
    },
    yAxis: {
      type: 'value',
      axisLine: { lineStyle: { color: 'rgba(0, 195, 255, 0.3)' } },
      axisLabel: { color: '#a0d0ff', fontSize: 11 },
      splitLine: { lineStyle: { color: 'rgba(0, 195, 255, 0.1)' } }
    },
    series: [
      {
        name: '新增违规',
        type: 'line',
        smooth: true,
        symbol: 'circle',
        symbolSize: 8,
        lineStyle: { color: '#ff4d4f', width: 3 },
        itemStyle: { color: '#ff4d4f' },
        areaStyle: {
          color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
            { offset: 0, color: 'rgba(255, 77, 79, 0.3)' },
            { offset: 1, color: 'rgba(255, 77, 79, 0)' }
          ])
        },
        data: [32, 28, 35, 42, 38, 45]
      },
      {
        name: '已处理',
        type: 'line',
        smooth: true,
        symbol: 'circle',
        symbolSize: 8,
        lineStyle: { color: '#00ff88', width: 3 },
        itemStyle: { color: '#00ff88' },
        areaStyle: {
          color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
            { offset: 0, color: 'rgba(0, 255, 136, 0.3)' },
            { offset: 1, color: 'rgba(0, 255, 136, 0)' }
          ])
        },
        data: [28, 32, 38, 40, 45, 52]
      }
    ]
  }
  
  lineChart.setOption(option)
}

const showViolationDetail = (item) => {
  selectedViolation.value = item
  showEvidenceDialog.value = true
  evidenceTab.value = 'satellite'
}

const dispatchTask = (item) => {
  dispatchForm.id = item.id
  dispatchForm.location = item.location
  dispatchForm.type = item.type
  dispatchForm.area = item.area
  dispatchForm.region = item.region
  dispatchForm.department = ''
  dispatchForm.handler = ''
  dispatchForm.priority = 'high'
  dispatchForm.deadline = null
  dispatchForm.remark = ''
  showDispatchDialog.value = true
}

const dispatchFromDialog = () => {
  if (selectedViolation.value) {
    dispatchTask(selectedViolation.value)
    showEvidenceDialog.value = false
  }
}

const submitDispatch = () => {
  if (!dispatchForm.department || !dispatchForm.handler) {
    ElMessage.warning('请选择执法部门和负责人')
    return
  }
  
  const violation = violations.find(v => v.id === dispatchForm.id)
  if (violation) {
    violation.status = '处理中'
    violation.statusClass = 'warning'
    violation.processRecords.push({
      action: '派单处置',
      time: new Date().toLocaleString('zh-CN'),
      detail: `已派单至${dispatchForm.department === 'guangzhou' ? '广州市' : dispatchForm.department === 'foshan' ? '佛山市' : '肇庆市'}渔政支队`,
      operator: '系统',
      status: 'processing'
    })
  }
  
  showDispatchDialog.value = false
  renderViolationPoints()
  ElMessage.success('派单成功，任务已下发至执法部门')
}

const uploadEvidence = (item) => {
  uploadForm.id = item.id
  uploadForm.photos = []
  uploadForm.method = 'rectify'
  uploadForm.result = 'completed'
  uploadForm.description = ''
  showUploadDialog.value = true
}

const handlePreview = (file) => {
  console.log('预览文件:', file)
}

const handleRemove = (file) => {
  console.log('移除文件:', file)
}

const submitEvidence = () => {
  if (uploadForm.photos.length === 0) {
    ElMessage.warning('请上传至少一张现场照片')
    return
  }
  
  const violation = violations.find(v => v.id === uploadForm.id)
  if (violation) {
    violation.status = '已处理'
    violation.statusClass = 'success'
    violation.processRecords.push({
      action: '处置完成',
      time: new Date().toLocaleString('zh-CN'),
      detail: uploadForm.description || '已完成处置',
      operator: '执法人员',
      status: 'completed'
    })
  }
  
  showUploadDialog.value = false
  renderViolationPoints()
  ElMessage.success('证据上传成功，处置记录已保存')
}

const viewResult = (item) => {
  selectedViolation.value = item
  showEvidenceDialog.value = true
  evidenceTab.value = 'process'
}

const refreshAllData = () => {
  loading.value = true
  setTimeout(() => {
    loading.value = false
    ElMessage.success('数据刷新成功')
  }, 1000)
}

const exportReport = () => {
  ElMessage.info('正在生成报告...')
}

const handlePageChange = (page) => {
  currentPage.value = page
}

const handleResize = () => {
  if (pieChart) pieChart.resize()
  if (lineChart) lineChart.resize()
}

let timeInterval = null

onMounted(() => {
  updateTime()
  timeInterval = setInterval(updateTime, 1000)
  
  setTimeout(() => {
    initMap()
    initCharts()
  }, 500)
  
  window.addEventListener('resize', handleResize)
})

onUnmounted(() => {
  if (timeInterval) clearInterval(timeInterval)
  if (mapInstance.value) {
    mapInstance.value.destroy()
    mapInstance.value = null
  }
  if (pieChart) {
    pieChart.dispose()
    pieChart = null
  }
  if (lineChart) {
    lineChart.dispose()
    lineChart = null
  }
  window.removeEventListener('resize', handleResize)
})
</script>

<style scoped>
* {
  box-sizing: border-box;
}

.violation-detection-page {
  min-height: 100vh;
  background: linear-gradient(135deg, #0a1628 0%, #0d2137 50%, #0a1628 100%);
  padding: 20px;
  font-family: 'Inter', 'PingFang SC', -apple-system, BlinkMacSystemFont, sans-serif;
}

.page-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 20px 24px;
  background: linear-gradient(135deg, rgba(13, 33, 55, 0.9) 0%, rgba(10, 22, 40, 0.95) 100%);
  border: 1px solid rgba(0, 195, 255, 0.15);
  border-radius: 16px;
  margin-bottom: 20px;
  backdrop-filter: blur(10px);
}

.header-left {
  display: flex;
  align-items: center;
  gap: 32px;
}

.title-group {
  display: flex;
  flex-direction: column;
  gap: 4px;
}

.page-title {
  font-size: 26px;
  font-weight: 700;
  color: #fff;
  margin: 0;
  display: flex;
  align-items: center;
  gap: 10px;
  letter-spacing: 0.5px;
}

.title-icon {
  font-size: 28px;
}

.page-subtitle {
  font-size: 13px;
  color: #6b8cae;
  margin: 0;
  letter-spacing: 0.3px;
}

.header-stats {
  display: flex;
  align-items: center;
  gap: 20px;
}

.stat-item {
  display: flex;
  flex-direction: column;
  gap: 2px;
}

.stat-value {
  font-size: 14px;
  font-weight: 600;
  color: #fff;
}

.stat-value.online {
  color: #00ff88;
}

.stat-label {
  font-size: 11px;
  color: #6b8cae;
}

.stat-divider {
  width: 1px;
  height: 30px;
  background: rgba(0, 195, 255, 0.2);
}

.header-right {
  display: flex;
  gap: 12px;
}

.action-btn {
  background: rgba(0, 195, 255, 0.1);
  border: 1px solid rgba(0, 195, 255, 0.3);
  color: #00c3ff;
  border-radius: 8px;
  padding: 10px 20px;
  font-weight: 500;
  transition: all 0.3s;
}

.action-btn:hover {
  background: rgba(0, 195, 255, 0.2);
  border-color: rgba(0, 195, 255, 0.5);
  transform: translateY(-1px);
}

.action-btn.primary {
  background: linear-gradient(135deg, #00c3ff 0%, #0080ff 100%);
  border: none;
  color: #fff;
}

.action-btn.primary:hover {
  background: linear-gradient(135deg, #00d4ff 0%, #0090ff 100%);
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
  background: linear-gradient(135deg, rgba(13, 33, 55, 0.9) 0%, rgba(10, 22, 40, 0.95) 100%);
  border: 1px solid rgba(0, 195, 255, 0.15);
  border-radius: 16px;
  padding: 20px;
  display: flex;
  align-items: center;
  gap: 14px;
  overflow: hidden;
  transition: all 0.3s ease;
}

.kpi-card:hover {
  transform: translateY(-3px);
  border-color: rgba(0, 195, 255, 0.4);
  box-shadow: 0 8px 32px rgba(0, 195, 255, 0.15);
}

.kpi-card.danger { border-left: 3px solid #ff4d4f; }
.kpi-card.warning { border-left: 3px solid #ffaa00; }
.kpi-card.success { border-left: 3px solid #00ff88; }

.kpi-card.highlight {
  background: linear-gradient(135deg, rgba(22, 93, 255, 0.15) 0%, rgba(13, 33, 55, 0.95) 100%);
  border-color: rgba(22, 93, 255, 0.3);
}

.kpi-glow {
  position: absolute;
  top: -50%;
  right: -50%;
  width: 100px;
  height: 100px;
  background: radial-gradient(circle, rgba(0, 195, 255, 0.1) 0%, transparent 70%);
  pointer-events: none;
}

.kpi-icon {
  width: 48px;
  height: 48px;
  display: flex;
  align-items: center;
  justify-content: center;
  background: rgba(0, 195, 255, 0.1);
  border-radius: 12px;
  flex-shrink: 0;
}

.kpi-icon svg {
  width: 24px;
  height: 24px;
  color: #00c3ff;
}

.kpi-card.danger .kpi-icon { background: rgba(255, 77, 79, 0.15); }
.kpi-card.danger .kpi-icon svg { color: #ff4d4f; }
.kpi-card.warning .kpi-icon { background: rgba(255, 170, 0, 0.15); }
.kpi-card.warning .kpi-icon svg { color: #ffaa00; }
.kpi-card.success .kpi-icon { background: rgba(0, 255, 136, 0.15); }
.kpi-card.success .kpi-icon svg { color: #00ff88; }

.kpi-content {
  flex: 1;
  min-width: 0;
}

.kpi-value {
  font-size: 28px;
  font-weight: 700;
  color: #fff;
  line-height: 1.2;
}

.kpi-label {
  font-size: 12px;
  color: #6b8cae;
  margin-top: 4px;
}

.kpi-trend {
  font-size: 11px;
  padding: 4px 8px;
  border-radius: 6px;
  display: flex;
  align-items: center;
  gap: 4px;
  flex-shrink: 0;
}

.kpi-trend.positive { background: rgba(0, 255, 136, 0.15); color: #00ff88; }
.kpi-trend.negative { background: rgba(255, 77, 79, 0.15); color: #ff4d4f; }
.kpi-trend.neutral { background: rgba(0, 195, 255, 0.15); color: #00c3ff; }

.main-content {
  display: grid;
  grid-template-columns: 1fr 460px;
  gap: 20px;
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

.map-card, .chart-card, .list-card, .stats-card {
  background: linear-gradient(135deg, rgba(13, 33, 55, 0.9) 0%, rgba(10, 22, 40, 0.95) 100%);
  border: 1px solid rgba(0, 195, 255, 0.15);
  border-radius: 16px;
  overflow: hidden;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 16px 20px;
  border-bottom: 1px solid rgba(0, 195, 255, 0.1);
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
  font-size: 15px;
  font-weight: 600;
  color: #fff;
  margin: 0;
}

.record-count {
  font-size: 12px;
  color: #6b8cae;
  background: rgba(0, 195, 255, 0.1);
  padding: 3px 10px;
  border-radius: 12px;
}

.card-body {
  padding: 16px 20px;
}

.map-wrapper {
  position: relative;
  height: 420px;
}

.map-container {
  width: 100%;
  height: 100%;
  border-radius: 8px;
  overflow: hidden;
  background: #1a3a5c;
}

.map-toolbar {
  position: absolute;
  top: 12px;
  right: 12px;
  display: flex;
  gap: 8px;
  z-index: 10;
}

.map-controls {
  display: flex;
  align-items: center;
  gap: 12px;
}

.map-controls :deep(.el-checkbox__label) {
  color: #a0d0ff;
  font-size: 12px;
}

.map-legend {
  position: absolute;
  bottom: 12px;
  left: 12px;
  background: rgba(10, 22, 40, 0.95);
  border: 1px solid rgba(0, 195, 255, 0.25);
  border-radius: 10px;
  padding: 14px;
  z-index: 10;
  backdrop-filter: blur(8px);
}

.legend-title {
  font-size: 11px;
  font-weight: 600;
  color: #fff;
  margin-bottom: 10px;
}

.legend-items {
  display: flex;
  flex-wrap: wrap;
  gap: 10px;
}

.legend-item {
  display: flex;
  align-items: center;
  gap: 6px;
  font-size: 11px;
  color: #a0d0ff;
}

.legend-marker {
  width: 10px;
  height: 10px;
  border-radius: 50%;
}

.legend-marker.danger { background: #ff4d4f; }
.legend-marker.warning { background: #ffaa00; }
.legend-marker.success { background: #00ff88; }
.legend-marker.legal { background: #6b8cae; }

.legend-divider {
  width: 100%;
  height: 1px;
  background: rgba(0, 195, 255, 0.15);
  margin: 12px 0;
}

.legend-type {
  width: 12px;
  height: 12px;
  border-radius: 3px;
}

.legend-type.overrange { background: #ff4d4f; }
.legend-type.cage { background: #00c3ff; }
.legend-type.prohibited { background: #ffaa00; }

.heatmap-legend {
  position: absolute;
  bottom: 12px;
  right: 12px;
  background: rgba(10, 22, 40, 0.95);
  border: 1px solid rgba(0, 195, 255, 0.25);
  border-radius: 10px;
  padding: 12px;
  z-index: 10;
}

.heatmap-title {
  font-size: 11px;
  font-weight: 600;
  color: #fff;
  margin-bottom: 8px;
}

.heatmap-bar {
  width: 120px;
  height: 12px;
  background: linear-gradient(90deg, #00ff88 0%, #ffaa00 50%, #ff4d4f 100%);
  border-radius: 6px;
}

.heatmap-labels {
  display: flex;
  justify-content: space-between;
  margin-top: 4px;
  font-size: 10px;
  color: #6b8cae;
}

.charts-section {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 20px;
}

.chart-container {
  height: 220px;
}

.violation-list {
  display: flex;
  flex-direction: column;
  gap: 12px;
  max-height: 480px;
  overflow-y: auto;
  padding-right: 8px;
}

.violation-list::-webkit-scrollbar {
  width: 4px;
}

.violation-list::-webkit-scrollbar-track {
  background: rgba(0, 195, 255, 0.1);
  border-radius: 2px;
}

.violation-list::-webkit-scrollbar-thumb {
  background: rgba(0, 195, 255, 0.3);
  border-radius: 2px;
}

.violation-card {
  background: rgba(0, 0, 0, 0.2);
  border: 1px solid rgba(0, 195, 255, 0.1);
  border-radius: 12px;
  overflow: hidden;
  cursor: pointer;
  transition: all 0.3s ease;
  position: relative;
}

.violation-card:hover {
  border-color: rgba(0, 195, 255, 0.3);
  transform: translateX(4px);
  box-shadow: 0 4px 20px rgba(0, 195, 255, 0.1);
}

.card-status-bar {
  position: absolute;
  left: 0;
  top: 0;
  bottom: 0;
  width: 4px;
}

.card-status-bar.danger { background: linear-gradient(180deg, #ff4d4f 0%, #ff7875 100%); }
.card-status-bar.warning { background: linear-gradient(180deg, #ffaa00 0%, #ffc53d 100%); }
.card-status-bar.success { background: linear-gradient(180deg, #00ff88 0%, #52c41a 100%); }

.card-content {
  padding: 14px 16px 14px 20px;
}

.card-top {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 10px;
}

.type-badge {
  display: flex;
  align-items: center;
  gap: 6px;
  padding: 4px 10px;
  border-radius: 6px;
  font-size: 12px;
  font-weight: 500;
}

.type-badge.overrange {
  background: rgba(255, 77, 79, 0.15);
  color: #ff7875;
}

.type-badge.cage {
  background: rgba(0, 195, 255, 0.15);
  color: #00c3ff;
}

.type-badge.prohibited {
  background: rgba(255, 170, 0, 0.15);
  color: #ffc53d;
}

.type-badge.large {
  padding: 6px 14px;
  font-size: 14px;
}

.type-icon {
  font-size: 14px;
}

.card-title {
  font-size: 14px;
  font-weight: 600;
  color: #fff;
  margin-bottom: 8px;
  line-height: 1.4;
}

.card-meta {
  display: flex;
  gap: 16px;
  margin-bottom: 10px;
}

.meta-item {
  display: flex;
  align-items: center;
  gap: 4px;
  font-size: 12px;
  color: #6b8cae;
}

.meta-item .el-icon {
  font-size: 14px;
}

.card-info {
  display: flex;
  gap: 20px;
  margin-bottom: 12px;
  padding: 10px 12px;
  background: rgba(0, 0, 0, 0.2);
  border-radius: 8px;
}

.info-item {
  display: flex;
  flex-direction: column;
  gap: 2px;
}

.info-label {
  font-size: 11px;
  color: #6b8cae;
}

.info-value {
  font-size: 13px;
  font-weight: 600;
  color: #fff;
}

.info-value.high { color: #00ff88; }
.info-value.medium { color: #ffaa00; }
.info-value.low { color: #ff4d4f; }

.card-actions {
  display: flex;
  gap: 8px;
}

.list-pagination {
  display: flex;
  justify-content: center;
  margin-top: 16px;
  padding-top: 16px;
  border-top: 1px solid rgba(0, 195, 255, 0.1);
}

.filter-controls {
  display: flex;
  gap: 10px;
}

.region-stats {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.region-item {
  padding: 14px;
  background: rgba(0, 0, 0, 0.2);
  border-radius: 10px;
}

.region-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 10px;
}

.region-name {
  font-size: 13px;
  font-weight: 600;
  color: #fff;
}

.region-total {
  font-size: 12px;
  color: #00c3ff;
  background: rgba(0, 195, 255, 0.1);
  padding: 2px 8px;
  border-radius: 10px;
}

.region-bar {
  height: 8px;
  display: flex;
  border-radius: 4px;
  overflow: hidden;
  margin-bottom: 8px;
}

.bar-segment {
  height: 100%;
  transition: width 0.3s ease;
}

.bar-segment.danger { background: #ff4d4f; }
.bar-segment.warning { background: #ffaa00; }
.bar-segment.success { background: #00ff88; }

.region-legend {
  display: flex;
  justify-content: space-between;
}

.legend-text {
  font-size: 11px;
  color: #6b8cae;
}

.legend-text.danger { color: #ff7875; }
.legend-text.warning { color: #ffc53d; }
.legend-text.success { color: #52c41a; }

.evidence-dialog :deep(.el-dialog__header) {
  padding: 0;
  margin: 0;
}

.evidence-dialog :deep(.el-dialog__body) {
  padding: 20px;
}

.dialog-header {
  display: flex;
  flex-direction: column;
  gap: 8px;
  padding: 20px;
  background: linear-gradient(135deg, rgba(13, 33, 55, 0.9) 0%, rgba(10, 22, 40, 0.95) 100%);
  border-bottom: 1px solid rgba(0, 195, 255, 0.15);
}

.dialog-title {
  display: flex;
  align-items: center;
  gap: 12px;
}

.location-text {
  font-size: 16px;
  font-weight: 600;
  color: #fff;
}

.dialog-id {
  font-size: 12px;
  color: #6b8cae;
}

.evidence-content {
  background: rgba(10, 22, 40, 0.5);
  border-radius: 12px;
  padding: 16px;
}

.evidence-tabs :deep(.el-tabs__item) {
  color: #6b8cae;
}

.evidence-tabs :deep(.el-tabs__item.is-active) {
  color: #00c3ff;
}

.evidence-tabs :deep(.el-tabs__active-bar) {
  background: #00c3ff;
}

.satellite-section {
  display: flex;
  flex-direction: column;
  gap: 20px;
}

.image-main {
  position: relative;
  border-radius: 12px;
  overflow: hidden;
  background: #1a3a5c;
}

.image-main img {
  width: 100%;
  height: 300px;
  object-fit: cover;
}

.image-overlay {
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  pointer-events: none;
}

.violation-boundary {
  position: absolute;
  top: 20%;
  left: 15%;
  right: 25%;
  bottom: 30%;
  border: 3px solid #ff4d4f;
  border-radius: 8px;
  animation: pulse 2s infinite;
}

@keyframes pulse {
  0%, 100% { opacity: 1; }
  50% { opacity: 0.5; }
}

.image-info {
  position: absolute;
  bottom: 12px;
  left: 12px;
}

.info-tag {
  background: rgba(255, 77, 79, 0.9);
  color: #fff;
  padding: 6px 12px;
  border-radius: 6px;
  font-size: 12px;
  font-weight: 500;
}

.image-history {
  background: rgba(0, 0, 0, 0.2);
  border-radius: 10px;
  padding: 16px;
}

.history-title {
  font-size: 13px;
  font-weight: 600;
  color: #fff;
  margin-bottom: 12px;
}

.history-images {
  display: flex;
  gap: 12px;
}

.history-item {
  position: relative;
  border-radius: 8px;
  overflow: hidden;
}

.history-item img {
  width: 120px;
  height: 80px;
  object-fit: cover;
}

.history-date {
  position: absolute;
  bottom: 0;
  left: 0;
  right: 0;
  background: rgba(0, 0, 0, 0.7);
  color: #fff;
  font-size: 10px;
  padding: 4px 8px;
  text-align: center;
}

.ai-section {
  display: flex;
  flex-direction: column;
  gap: 20px;
}

.ai-grid {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 16px;
}

.ai-item {
  background: rgba(0, 0, 0, 0.2);
  border-radius: 10px;
  padding: 16px;
}

.ai-label {
  font-size: 12px;
  color: #6b8cae;
  margin-bottom: 8px;
}

.ai-value {
  font-size: 14px;
  font-weight: 600;
  color: #fff;
}

.evidence-list {
  display: flex;
  flex-direction: column;
  gap: 10px;
}

.evidence-item {
  display: flex;
  align-items: flex-start;
  gap: 10px;
  padding: 12px;
  background: rgba(0, 0, 0, 0.2);
  border-radius: 8px;
}

.evidence-icon {
  width: 24px;
  height: 24px;
  background: rgba(0, 195, 255, 0.15);
  border-radius: 6px;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 12px;
  color: #00c3ff;
  flex-shrink: 0;
}

.evidence-text {
  font-size: 13px;
  color: #a0d0ff;
  line-height: 1.5;
}

.process-section {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.process-timeline {
  position: relative;
  padding-left: 24px;
}

.process-timeline::before {
  content: '';
  position: absolute;
  left: 8px;
  top: 0;
  bottom: 0;
  width: 2px;
  background: linear-gradient(180deg, #00c3ff 0%, rgba(0, 195, 255, 0.2) 100%);
}

.timeline-item {
  position: relative;
  padding: 16px;
  background: rgba(0, 0, 0, 0.2);
  border-radius: 10px;
  margin-bottom: 12px;
}

.timeline-item::before {
  content: '';
  position: absolute;
  left: -20px;
  top: 20px;
  width: 10px;
  height: 10px;
  background: #00c3ff;
  border-radius: 50%;
  border: 2px solid #0a1628;
}

.timeline-item.pending::before { background: #ff4d4f; }
.timeline-item.processing::before { background: #ffaa00; }
.timeline-item.completed::before { background: #00ff88; }

.timeline-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 8px;
}

.timeline-title {
  font-size: 14px;
  font-weight: 600;
  color: #fff;
}

.timeline-time {
  font-size: 11px;
  color: #6b8cae;
}

.timeline-detail {
  font-size: 13px;
  color: #a0d0ff;
  margin-bottom: 6px;
}

.timeline-operator {
  font-size: 11px;
  color: #6b8cae;
}

.dialog-footer {
  display: flex;
  justify-content: flex-end;
  gap: 12px;
}

.dispatch-dialog :deep(.el-dialog__body),
.upload-dialog :deep(.el-dialog__body) {
  padding: 20px;
}

.dispatch-form, .upload-form {
  display: flex;
  flex-direction: column;
  gap: 20px;
}

.form-section {
  background: rgba(0, 0, 0, 0.2);
  border-radius: 10px;
  padding: 16px;
}

.section-title {
  font-size: 14px;
  font-weight: 600;
  color: #fff;
  margin-bottom: 14px;
  padding-bottom: 10px;
  border-bottom: 1px solid rgba(0, 195, 255, 0.1);
}

.info-grid {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 12px;
}

.dispatch-form-inner :deep(.el-form-item__label) {
  color: #a0d0ff;
}

.dispatch-form-inner :deep(.el-input__wrapper),
.dispatch-form-inner :deep(.el-textarea__inner) {
  background: rgba(0, 0, 0, 0.3);
  border: 1px solid rgba(0, 195, 255, 0.2);
  box-shadow: none;
}

.dispatch-form-inner :deep(.el-input__inner),
.dispatch-form-inner :deep(.el-textarea__inner) {
  color: #fff;
}

.dispatch-form-inner :deep(.el-radio__label) {
  color: #a0d0ff;
}

.upload-form :deep(.el-upload--picture-card) {
  background: rgba(0, 0, 0, 0.3);
  border: 1px dashed rgba(0, 195, 255, 0.3);
}

.upload-form :deep(.el-upload-list--picture-card .el-upload-list__item) {
  background: rgba(0, 0, 0, 0.3);
  border: 1px solid rgba(0, 195, 255, 0.2);
}

@media (max-width: 1600px) {
  .kpi-grid {
    grid-template-columns: repeat(3, 1fr);
  }
  
  .main-content {
    grid-template-columns: 1fr 400px;
  }
}

@media (max-width: 1400px) {
  .kpi-grid {
    grid-template-columns: repeat(2, 1fr);
  }
  
  .main-content {
    grid-template-columns: 1fr;
  }
  
  .right-section {
    display: grid;
    grid-template-columns: repeat(2, 1fr);
    gap: 20px;
  }
}

@media (max-width: 1200px) {
  .page-header {
    flex-direction: column;
    align-items: flex-start;
    gap: 16px;
  }
  
  .header-left {
    flex-direction: column;
    align-items: flex-start;
    gap: 12px;
  }
  
  .charts-section {
    grid-template-columns: 1fr;
  }
  
  .right-section {
    grid-template-columns: 1fr;
  }
}

@media (max-width: 768px) {
  .violation-detection-page {
    padding: 12px;
  }
  
  .kpi-grid {
    grid-template-columns: 1fr;
  }
  
  .map-wrapper {
    height: 300px;
  }
  
  .card-info {
    flex-direction: column;
    gap: 8px;
  }
}
</style>