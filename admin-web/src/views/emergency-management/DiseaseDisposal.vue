<template>
  <div class="page-container disease-disposal-page">
    <div class="page-header">
      <div class="header-content">
        <h1 class="page-title">病害应急处置</h1>
        <p class="page-subtitle">快速响应 · 精准处置 · 全程可控 · 闭环管理</p>
      </div>
      <div class="header-actions">
        <el-button type="danger" :icon="Warning" @click="createFromWarning">从预警创建</el-button>
        <el-button type="primary" :icon="Plus" @click="createDisposal">新建处置</el-button>
        <el-button type="success" :icon="Download" @click="batchExport">批量导出</el-button>
        <el-button type="warning" :icon="Setting" @click="showSettingsDialog = true">处置设置</el-button>
        <el-button :icon="Refresh" @click="refreshData" :loading="loading">刷新</el-button>
      </div>
    </div>

    <div class="stats-grid">
      <div class="stat-item pending-stat" @click="drillDown('pending')">
        <div class="stat-icon">🚨</div>
        <div class="stat-value">{{ pendingCount }}</div>
        <div class="stat-label">待处理</div>
        <div class="stat-trend danger">+{{ pendingTrend }}</div>
        <div class="stat-drill">点击查看详情</div>
      </div>
      <div class="stat-item processing-stat" @click="drillDown('processing')">
        <div class="stat-icon">⚡</div>
        <div class="stat-value">{{ processingCount }}</div>
        <div class="stat-label">处置中</div>
        <div class="stat-trend neutral">{{ processingTrend }}</div>
        <div class="stat-drill">点击查看详情</div>
      </div>
      <div class="stat-item completed-stat" @click="drillDown('completed')">
        <div class="stat-icon">✅</div>
        <div class="stat-value">{{ completedCount }}</div>
        <div class="stat-label">已完成</div>
        <div class="stat-trend positive">+{{ completedTrend }}</div>
        <div class="stat-drill">点击查看详情</div>
      </div>
      <div class="stat-item rate-stat" @click="drillDown('rate')">
        <div class="stat-icon">📈</div>
        <div class="stat-value">{{ successRate }}%</div>
        <div class="stat-label">处置成功率</div>
        <div class="stat-trend positive">+{{ rateTrend }}%</div>
        <div class="stat-drill">点击分析失败案例</div>
      </div>
      <div class="stat-item time-stat" @click="drillDown('time')">
        <div class="stat-icon">⏱️</div>
        <div class="stat-value">{{ avgResponseTime }}h</div>
        <div class="stat-label">平均响应</div>
        <div class="stat-trend positive">-{{ responseTrend }}h</div>
        <div class="stat-drill">效率分析</div>
      </div>
      <div class="stat-item expert-stat" @click="drillDown('expert')">
        <div class="stat-icon">👨‍⚕️</div>
        <div class="stat-value">{{ expertOnlineCount }}</div>
        <div class="stat-label">在线专家</div>
        <div class="stat-trend positive">可会诊</div>
        <div class="stat-drill">请求会诊</div>
      </div>
    </div>

    <div class="main-content-grid">
      <div class="left-section">
        <div class="tech-card process-card">
          <div class="card-header">
            <h3>📋 全流程处置跟踪</h3>
            <div class="card-actions">
              <el-select v-model="processFilter" size="small" style="width: 120px;" @change="filterProcess">
                <el-option label="全部流程" value="all" />
                <el-option label="进行中" value="processing" />
                <el-option label="已完成" value="completed" />
              </el-select>
              <el-button size="small" type="primary" :icon="View" @click="viewFullProcess">全屏查看</el-button>
            </div>
          </div>
          <div class="card-body">
            <div class="process-timeline-container">
              <div class="timeline-header">
                <div class="timeline-title">处置流程: {{ currentDisposal.code }}</div>
                <div class="timeline-status">
                  <el-tag :type="getStatusType(currentDisposal.status)" effect="dark">{{ currentDisposal.status }}</el-tag>
                </div>
              </div>
              
              <div class="process-flow-visual">
                <div class="flow-node" v-for="(node, index) in processNodes" :key="node.id"
                     :class="{ completed: node.completed, current: node.current, pending: !node.completed && !node.current }"
                     @click="showNodeDetail(node)">
                  <div class="node-connector" v-if="index > 0">
                    <div class="connector-line" :class="{ active: node.completed || node.current }"></div>
                  </div>
                  <div class="node-content">
                    <div class="node-icon">{{ node.icon }}</div>
                    <div class="node-title">{{ node.title }}</div>
                    <div class="node-time" v-if="node.time">{{ node.time }}</div>
                    <div class="node-person" v-if="node.person">
                      <el-avatar :size="20">{{ node.person.charAt(0) }}</el-avatar>
                      <span>{{ node.person }}</span>
                    </div>
                    <div class="node-status">
                      <el-tag size="small" :type="node.completed ? 'success' : node.current ? 'warning' : 'info'">
                        {{ node.completed ? '已完成' : node.current ? '进行中' : '待执行' }}
                      </el-tag>
                    </div>
                  </div>
                </div>
              </div>

              <div class="process-detail-panel" v-if="selectedNode">
                <div class="panel-header">
                  <span class="panel-title">{{ selectedNode.title }} - 执行详情</span>
                  <el-button size="small" text @click="selectedNode = null">关闭</el-button>
                </div>
                <div class="panel-body">
                  <div class="detail-section">
                    <div class="section-label">执行时间</div>
                    <div class="section-value">{{ selectedNode.executeTime || '待执行' }}</div>
                  </div>
                  <div class="detail-section">
                    <div class="section-label">责任人</div>
                    <div class="section-value">{{ selectedNode.person || '待指派' }}</div>
                  </div>
                  <div class="detail-section">
                    <div class="section-label">执行记录</div>
                    <div class="record-list">
                      <div class="record-item" v-for="(record, idx) in selectedNode.records" :key="idx">
                        <span class="record-time">{{ record.time }}</span>
                        <span class="record-content">{{ record.content }}</span>
                      </div>
                    </div>
                  </div>
                  <div class="detail-actions" v-if="selectedNode.current">
                    <el-button size="small" type="primary" @click="executeNode(selectedNode)">执行操作</el-button>
                    <el-button size="small" type="warning" @click="skipNode(selectedNode)">跳过</el-button>
                  </div>
                </div>
              </div>
            </div>
          </div>
        </div>

        <div class="tech-card heatmap-card">
          <div class="card-header">
            <h3>🗺️ 病害处置热力图</h3>
            <div class="card-actions">
              <el-select v-model="heatmapPeriod" size="small" style="width: 100px;" @change="updateHeatmap">
                <el-option label="本月" value="month" />
                <el-option label="本季度" value="quarter" />
                <el-option label="本年" value="year" />
              </el-select>
              <el-select v-model="heatmapType" size="small" style="width: 100px;" @change="updateHeatmap">
                <el-option label="全部类型" value="all" />
                <el-option label="细菌性" value="bacterial" />
                <el-option label="病毒性" value="viral" />
                <el-option label="寄生虫" value="parasitic" />
              </el-select>
            </div>
          </div>
          <div class="card-body">
            <div class="heatmap-container">
              <div class="heatmap-grid">
                <div v-for="area in heatmapAreas" :key="area.id"
                     class="heatmap-cell"
                     :class="getHeatLevel(area.count)"
                     :style="{ gridColumn: area.col, gridRow: area.row }"
                     @click="filterByArea(area)">
                  <div class="cell-content">
                    <span class="cell-name">{{ area.name }}</span>
                    <span class="cell-count">{{ area.count }}起</span>
                  </div>
                  <div class="cell-tooltip">
                    <div class="tooltip-title">{{ area.name }}</div>
                    <div class="tooltip-row">处置次数: {{ area.count }}次</div>
                    <div class="tooltip-row">成功率: {{ area.successRate }}%</div>
                    <div class="tooltip-row">平均响应: {{ area.avgTime }}h</div>
                  </div>
                </div>
              </div>
              <div class="heatmap-legend">
                <div class="legend-title">处置频率</div>
                <div class="legend-scale">
                  <span class="scale-item low">低</span>
                  <span class="scale-bar">
                    <span class="bar-segment green"></span>
                    <span class="bar-segment blue"></span>
                    <span class="bar-segment yellow"></span>
                    <span class="bar-segment red"></span>
                  </span>
                  <span class="scale-item high">高</span>
                </div>
              </div>
            </div>
          </div>
        </div>

        <div class="tech-card disposal-list-card">
          <div class="card-header">
            <h3>📝 处置任务列表</h3>
            <div class="card-actions">
              <el-checkbox v-model="showUrgentOnly" @change="filterDisposals">仅显示紧急</el-checkbox>
              <el-input v-model="disposalSearch" placeholder="搜索任务..." size="small" style="width: 140px;" clearable>
                <template #prefix><el-icon><Search /></el-icon></template>
              </el-input>
              <el-select v-model="disposalStatus" size="small" style="width: 100px;" @change="filterDisposals">
                <el-option label="全部状态" value="all" />
                <el-option label="待处理" value="pending" />
                <el-option label="处置中" value="processing" />
                <el-option label="已完成" value="completed" />
              </el-select>
            </div>
          </div>
          <div class="card-body">
            <div class="batch-actions" v-if="selectedDisposals.length > 0">
              <span class="selected-count">已选择 {{ selectedDisposals.length }} 条任务</span>
              <el-button size="small" type="primary" @click="batchDispatch">批量派单</el-button>
              <el-button size="small" type="success" @click="batchComplete">批量结案</el-button>
              <el-button size="small" type="warning" @click="batchExport">批量导出</el-button>
            </div>

            <el-table :data="filteredDisposals" style="width: 100%" @selection-change="handleSelectionChange" v-loading="loading">
              <el-table-column type="selection" width="50" />
              <el-table-column prop="code" label="任务编号" width="140">
                <template #default="scope">
                  <div class="task-code">
                    <span class="code-text">{{ scope.row.code }}</span>
                    <el-tag v-if="scope.row.urgent" type="danger" size="small">紧急</el-tag>
                  </div>
                </template>
              </el-table-column>
              <el-table-column prop="disease" label="病害类型" width="120">
                <template #default="scope">
                  <div class="disease-info">
                    <span class="disease-icon">{{ getDiseaseIcon(scope.row.diseaseType) }}</span>
                    <span class="disease-name">{{ scope.row.disease }}</span>
                  </div>
                </template>
              </el-table-column>
              <el-table-column prop="farm" label="养殖场" width="130">
                <template #default="scope">
                  <div class="farm-info">
                    <div class="farm-name">{{ scope.row.farm }}</div>
                    <div class="farm-area">{{ scope.row.area }}</div>
                  </div>
                </template>
              </el-table-column>
              <el-table-column prop="process" label="处置进度" width="150">
                <template #default="scope">
                  <div class="process-display">
                    <div class="process-steps-mini">
                      <span class="step-dot" :class="{ done: scope.row.processSteps.report }" title="上报">📢</span>
                      <span class="step-line" :class="{ done: scope.row.processSteps.diagnose }"></span>
                      <span class="step-dot" :class="{ done: scope.row.processSteps.diagnose }" title="诊断">👨‍⚕️</span>
                      <span class="step-line" :class="{ done: scope.row.processSteps.plan }"></span>
                      <span class="step-dot" :class="{ done: scope.row.processSteps.plan }" title="方案">📝</span>
                      <span class="step-line" :class="{ done: scope.row.processSteps.execute }"></span>
                      <span class="step-dot" :class="{ done: scope.row.processSteps.execute }" title="执行">⚡</span>
                      <span class="step-line" :class="{ done: scope.row.processSteps.evaluate }"></span>
                      <span class="step-dot" :class="{ done: scope.row.processSteps.evaluate }" title="评估">📊</span>
                      <span class="step-line" :class="{ done: scope.row.processSteps.archive }"></span>
                      <span class="step-dot" :class="{ done: scope.row.processSteps.archive }" title="归档">✅</span>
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
              <el-table-column prop="responsible" label="负责人" width="90">
                <template #default="scope">
                  <div class="responsible-info">
                    <el-avatar :size="24">{{ scope.row.responsible?.charAt(0) }}</el-avatar>
                    <span>{{ scope.row.responsible }}</span>
                  </div>
                </template>
              </el-table-column>
              <el-table-column label="操作" width="180" fixed="right">
                <template #default="scope">
                  <div class="action-buttons">
                    <el-button size="small" @click="viewDetail(scope.row)">详情</el-button>
                    <el-button size="small" type="primary" @click="doDiagnose(scope.row)" v-if="scope.row.canDiagnose">诊断</el-button>
                    <el-button size="small" type="warning" @click="doExecute(scope.row)" v-if="scope.row.canExecute">执行</el-button>
                    <el-button size="small" type="success" @click="doComplete(scope.row)" v-if="scope.row.canComplete">结案</el-button>
                  </div>
                </template>
              </el-table-column>
            </el-table>

            <div class="pagination-wrapper">
              <el-pagination
                v-model:current-page="currentPage"
                v-model:page-size="pageSize"
                :page-sizes="[10, 20, 50]"
                :total="totalDisposals"
                layout="total, sizes, prev, pager, next"
              />
            </div>
          </div>
        </div>
      </div>

      <div class="right-section">
        <div class="tech-card chart-card">
          <div class="card-header">
            <h3>📊 病害类型占比</h3>
            <div class="card-actions">
              <el-radio-group v-model="chartPeriod" size="small">
                <el-radio-button label="month">本月</el-radio-button>
                <el-radio-button label="quarter">本季度</el-radio-button>
              </el-radio-group>
            </div>
          </div>
          <div class="card-body">
            <div ref="diseaseChartRef" class="disease-chart"></div>
            <div class="chart-legend">
              <div class="legend-item" v-for="item in diseaseTypes" :key="item.name" @click="filterByDisease(item)">
                <span class="legend-color" :style="{ background: item.color }"></span>
                <span class="legend-name">{{ item.name }}</span>
                <span class="legend-value">{{ item.count }}起</span>
                <span class="legend-percent">{{ item.percent }}%</span>
              </div>
            </div>
          </div>
        </div>

        <div class="tech-card expert-card">
          <div class="card-header">
            <h3>👨‍⚕️ 专家诊断记录</h3>
            <div class="card-actions">
              <el-button size="small" type="primary" @click="requestExpert">请求会诊</el-button>
            </div>
          </div>
          <div class="card-body">
            <div class="expert-records">
              <div class="record-item" v-for="record in expertRecords" :key="record.id">
                <div class="record-header">
                  <div class="expert-info">
                    <el-avatar :size="32">{{ record.expert.charAt(0) }}</el-avatar>
                    <div class="expert-detail">
                      <span class="expert-name">{{ record.expert }}</span>
                      <span class="expert-title">{{ record.title }}</span>
                    </div>
                  </div>
                  <div class="record-time">{{ record.time }}</div>
                </div>
                <div class="record-content">
                  <div class="diagnosis-result">
                    <span class="result-label">诊断结果:</span>
                    <span class="result-value" :class="record.severity">{{ record.diagnosis }}</span>
                  </div>
                  <div class="suggestion-list">
                    <div class="suggestion-title">处置建议:</div>
                    <div class="suggestion-item" v-for="(sug, idx) in record.suggestions" :key="idx">
                      <span class="sug-index">{{ idx + 1 }}.</span>
                      <span class="sug-text">{{ sug }}</span>
                    </div>
                  </div>
                </div>
                <div class="record-actions">
                  <el-button size="small" type="primary" @click="applySuggestion(record)">应用建议</el-button>
                  <el-button size="small" text @click="viewExpertDetail(record)">详情</el-button>
                </div>
              </div>
            </div>
          </div>
        </div>

        <div class="tech-card plan-card">
          <div class="card-header">
            <h3>📝 处置方案详情</h3>
            <div class="card-actions">
              <el-button size="small" type="primary" @click="editPlan">编辑</el-button>
              <el-button size="small" type="success" @click="approvePlan">批准</el-button>
            </div>
          </div>
          <div class="card-body">
            <div class="plan-info">
              <div class="plan-header">
                <span class="plan-code">{{ currentPlan.code }}</span>
                <el-tag :type="currentPlan.status === 'approved' ? 'success' : 'warning'" size="small">
                  {{ currentPlan.status === 'approved' ? '已批准' : '待批准' }}
                </el-tag>
              </div>
              
              <div class="plan-section">
                <div class="section-title">处置措施</div>
                <div class="measure-list">
                  <div class="measure-item" v-for="(measure, idx) in currentPlan.measures" :key="idx"
                       :class="{ completed: measure.completed, current: measure.current }">
                    <div class="measure-header">
                      <span class="measure-index">{{ idx + 1 }}</span>
                      <span class="measure-name">{{ measure.name }}</span>
                      <el-tag :type="measure.completed ? 'success' : measure.current ? 'warning' : 'info'" size="small">
                        {{ measure.status }}
                      </el-tag>
                    </div>
                    <div class="measure-desc">{{ measure.desc }}</div>
                    <div class="measure-progress" v-if="measure.current">
                      <el-progress :percentage="measure.progress" :stroke-width="6" />
                    </div>
                  </div>
                </div>
              </div>

              <div class="plan-section">
                <div class="section-title">所需资源</div>
                <div class="resource-list">
                  <div class="resource-item" v-for="(res, idx) in currentPlan.resources" :key="idx">
                    <div class="resource-info">
                      <span class="resource-icon">{{ res.icon }}</span>
                      <span class="resource-name">{{ res.name }}</span>
                    </div>
                    <div class="resource-quantity">{{ res.quantity }}</div>
                    <div class="resource-status">
                      <el-tag :type="res.status === 'ready' ? 'success' : res.status === 'ordering' ? 'warning' : 'danger'" size="small">
                        {{ res.statusText }}
                      </el-tag>
                    </div>
                    <div class="resource-alert" v-if="res.stock < res.minStock">
                      <el-icon color="#f56c6c"><WarningFilled /></el-icon>
                      <span>库存不足</span>
                    </div>
                  </div>
                </div>
                <el-button size="small" type="primary" text @click="requestResources">申请物资调度</el-button>
              </div>

              <div class="plan-section">
                <div class="section-title">执行监控</div>
                <div class="monitor-grid">
                  <div class="monitor-item">
                    <span class="monitor-label">水质监测</span>
                    <span class="monitor-value" :class="monitorData.waterQuality">{{ monitorData.waterQualityText }}</span>
                  </div>
                  <div class="monitor-item">
                    <span class="monitor-label">溶解氧</span>
                    <span class="monitor-value">{{ monitorData.dissolvedOxygen }} mg/L</span>
                  </div>
                  <div class="monitor-item">
                    <span class="monitor-label">投喂状态</span>
                    <span class="monitor-value">{{ monitorData.feedingStatus }}</span>
                  </div>
                  <div class="monitor-item">
                    <span class="monitor-label">病鱼数量</span>
                    <span class="monitor-value">{{ monitorData.sickFishCount }} 尾</span>
                  </div>
                </div>
              </div>

              <div class="plan-section">
                <div class="section-title">效果评估</div>
                <div class="evaluation-result" v-if="currentPlan.evaluation">
                  <div class="eval-item">
                    <span class="eval-label">处置效果</span>
                    <el-rate v-model="currentPlan.evaluation.effect" disabled />
                  </div>
                  <div class="eval-item">
                    <span class="eval-label">治愈率</span>
                    <span class="eval-value">{{ currentPlan.evaluation.cureRate }}%</span>
                  </div>
                  <div class="eval-item">
                    <span class="eval-label">复发率</span>
                    <span class="eval-value">{{ currentPlan.evaluation.recurrenceRate }}%</span>
                  </div>
                </div>
                <div class="eval-placeholder" v-else>
                  <span>处置完成后进行效果评估</span>
                </div>
              </div>
            </div>
          </div>
        </div>

        <div class="tech-card linkage-card">
          <div class="card-header">
            <h3>🔗 系统联动</h3>
            <div class="card-actions">
              <el-button size="small" type="primary" @click="syncAll">同步全部</el-button>
            </div>
          </div>
          <div class="card-body">
            <div class="linkage-list">
              <div class="linkage-item" v-for="link in linkageSystems" :key="link.id">
                <div class="linkage-icon">{{ link.icon }}</div>
                <div class="linkage-info">
                  <span class="linkage-name">{{ link.name }}</span>
                  <span class="linkage-status" :class="link.synced ? 'synced' : 'pending'">
                    {{ link.synced ? '已同步' : '待同步' }}
                  </span>
                </div>
                <el-button size="small" text type="primary" @click="syncSystem(link)" :disabled="link.synced">
                  {{ link.synced ? '已同步' : '同步' }}
                </el-button>
              </div>
            </div>
            <div class="linkage-suggestions">
              <div class="suggestion-title">智能建议</div>
              <div class="suggestion-item" v-for="(sug, idx) in linkageSuggestions" :key="idx">
                <span class="sug-icon">{{ sug.icon }}</span>
                <span class="sug-text">{{ sug.text }}</span>
                <el-button size="small" text type="primary" @click="applyLinkageSuggestion(sug)">执行</el-button>
              </div>
            </div>
          </div>
        </div>
      </div>
    </div>

    <el-dialog v-model="showDetailDialog" :title="'处置详情 - ' + (currentDisposalItem?.code || '')" width="900px" class="tech-dialog">
      <div class="detail-content" v-if="currentDisposalItem">
        <div class="detail-header">
          <div class="header-left">
            <span class="detail-code">{{ currentDisposalItem.code }}</span>
            <el-tag :type="getStatusType(currentDisposalItem.status)" effect="dark">{{ currentDisposalItem.status }}</el-tag>
          </div>
          <div class="header-right">
            <el-button type="primary" @click="editDisposal">编辑</el-button>
            <el-button type="success" @click="completeDisposal" v-if="currentDisposalItem.status !== '已完成'">结案</el-button>
          </div>
        </div>
        
        <el-tabs v-model="detailTab">
          <el-tab-pane label="基本信息" name="basic">
            <div class="info-grid">
              <div class="info-item">
                <span class="info-label">病害类型</span>
                <span class="info-value">{{ currentDisposalItem.disease }}</span>
              </div>
              <div class="info-item">
                <span class="info-label">养殖场</span>
                <span class="info-value">{{ currentDisposalItem.farm }}</span>
              </div>
              <div class="info-item">
                <span class="info-label">养殖品种</span>
                <span class="info-value">{{ currentDisposalItem.species }}</span>
              </div>
              <div class="info-item">
                <span class="info-label">发现时间</span>
                <span class="info-value">{{ currentDisposalItem.discoverTime }}</span>
              </div>
              <div class="info-item">
                <span class="info-label">负责人</span>
                <span class="info-value">{{ currentDisposalItem.responsible }}</span>
              </div>
              <div class="info-item">
                <span class="info-label">截止时间</span>
                <span class="info-value">{{ currentDisposalItem.deadline }}</span>
              </div>
            </div>
          </el-tab-pane>
          
          <el-tab-pane label="处置流程" name="process">
            <div class="process-detail">
              <el-steps :active="currentDisposalItem.currentStep" finish-status="success" align-center>
                <el-step v-for="step in currentDisposalItem.steps" :key="step.id" :title="step.title" :description="step.time">
                  <template #icon><span class="step-icon">{{ step.icon }}</span></template>
                </el-step>
              </el-steps>
              <div class="step-records">
                <div class="record-item" v-for="record in currentDisposalItem.stepRecords" :key="record.id">
                  <div class="record-time">{{ record.time }}</div>
                  <div class="record-content">{{ record.content }}</div>
                  <div class="record-person">{{ record.person }}</div>
                </div>
              </div>
            </div>
          </el-tab-pane>
          
          <el-tab-pane label="执行记录" name="records">
            <div class="execution-records">
              <div class="record-item" v-for="record in currentDisposalItem.executionRecords" :key="record.id">
                <div class="record-header">
                  <span class="record-time">{{ record.time }}</span>
                  <span class="record-person">{{ record.person }}</span>
                </div>
                <div class="record-content">{{ record.content }}</div>
                <div class="record-images" v-if="record.images?.length">
                  <el-image v-for="(img, idx) in record.images" :key="idx" :src="img" :preview-src-list="record.images" fit="cover" style="width: 80px; height: 80px; margin-right: 8px;" />
                </div>
              </div>
            </div>
          </el-tab-pane>
          
          <el-tab-pane label="效果评估" name="evaluation">
            <div class="evaluation-content">
              <div class="eval-form">
                <div class="eval-row">
                  <span class="eval-label">处置效果评分</span>
                  <el-rate v-model="currentDisposalItem.evaluation.rating" :colors="['#99A9BF', '#F7BA2A', '#FF9900']" />
                </div>
                <div class="eval-row">
                  <span class="eval-label">治愈数量</span>
                  <el-input-number v-model="currentDisposalItem.evaluation.curedCount" :min="0" />
                </div>
                <div class="eval-row">
                  <span class="eval-label">死亡数量</span>
                  <el-input-number v-model="currentDisposalItem.evaluation.deadCount" :min="0" />
                </div>
                <div class="eval-row">
                  <span class="eval-label">评估说明</span>
                  <el-input v-model="currentDisposalItem.evaluation.note" type="textarea" :rows="3" />
              </el-input>
            </el-input>    </div>
              </div>
            </div>
          </el-tab-pane>
        </el-tabs>
      </div>
      <template #footer>
        <el-button @click="showDetailDialog = false">关闭</el-button>
        <el-button type="primary" @click="saveDetail">保存</el-button>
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
        <div class="drill-list" v-if="drillItems.length > 0">
          <div class="list-title">{{ drillListTitle }}</div>
          <div class="list-items">
            <div class="list-item" v-for="item in drillItems" :key="item.id" @click="viewDrillItem(item)">
              <span class="item-code">{{ item.code }}</span>
              <span class="item-name">{{ item.name }}</span>
              <span class="item-status" :class="item.statusClass">{{ item.status }}</span>
            </div>
          </div>
        </div>
      </div>
    </el-dialog>

    <el-dialog v-model="showSettingsDialog" title="处置设置" width="600px" class="tech-dialog">
      <div class="settings-content">
        <div class="setting-group">
          <h4>响应设置</h4>
          <div class="setting-item">
            <span class="setting-label">响应时限</span>
            <el-select v-model="settings.responseTimeLimit" size="small">
              <el-option label="1小时内" value="1" />
              <el-option label="2小时内" value="2" />
              <el-option label="4小时内" value="4" />
              <el-option label="8小时内" value="8" />
            </el-select>
          </div>
          <div class="setting-item">
            <span class="setting-label">自动派单</span>
            <el-switch v-model="settings.autoDispatch" active-text="启用" inactive-text="禁用" />
          </div>
          <div class="setting-item">
            <span class="setting-label">专家会诊</span>
            <el-switch v-model="settings.autoExpertConsult" active-text="自动发起" inactive-text="手动发起" />
          </div>
        </div>
        <div class="setting-group">
          <h4>联动设置</h4>
          <div class="setting-item">
            <span class="setting-label">病害预警联动</span>
            <el-switch v-model="settings.linkWarning" active-text="启用" inactive-text="禁用" />
          </div>
          <div class="setting-item">
            <span class="setting-label">环境监测联动</span>
            <el-switch v-model="settings.linkEnvironment" active-text="启用" inactive-text="禁用" />
          </div>
          <div class="setting-item">
            <span class="setting-label">智能投喂联动</span>
            <el-switch v-model="settings.linkFeeding" active-text="启用" inactive-text="禁用" />
          </div>
          <div class="setting-item">
            <span class="setting-label">苗种溯源联动</span>
            <el-switch v-model="settings.linkTraceability" active-text="启用" inactive-text="禁用" />
          </div>
        </div>
        <div class="setting-group">
          <h4>通知设置</h4>
          <el-checkbox-group v-model="settings.notifications">
            <el-checkbox label="短信通知" />
            <el-checkbox label="APP推送" />
            <el-checkbox label="微信通知" />
            <el-checkbox label="邮件通知" />
          </el-checkbox-group>
        </div>
      </div>
      <template #footer>
        <el-button @click="showSettingsDialog = false">取消</el-button>
        <el-button type="primary" @click="saveSettings">保存设置</el-button>
      </template>
    </el-dialog>

    <el-dialog v-model="showWarningLinkDialog" title="从病害预警创建" width="600px" class="tech-dialog">
      <div class="warning-link-content">
        <div class="warning-list">
          <div class="warning-item" v-for="warning in availableWarnings" :key="warning.id"
               :class="{ selected: selectedWarning === warning.id }"
               @click="selectedWarning = warning.id">
            <div class="warning-header">
              <span class="warning-code">{{ warning.code }}</span>
              <el-tag :type="getWarningLevelType(warning.level)" size="small">{{ warning.level }}</el-tag>
            </div>
            <div class="warning-body">
              <div class="warning-disease">{{ warning.disease }}</div>
              <div class="warning-farm">{{ warning.farm }}</div>
              <div class="warning-time">{{ warning.time }}</div>
            </div>
          </div>
        </div>
      </div>
      <template #footer>
        <el-button @click="showWarningLinkDialog = false">取消</el-button>
        <el-button type="primary" @click="createFromSelectedWarning" :disabled="!selectedWarning">创建处置任务</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted, onUnmounted, nextTick, watch } from 'vue'
import { Plus, Download, Setting, Refresh, Search, View, Warning, WarningFilled } from '@element-plus/icons-vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import * as echarts from 'echarts'

const loading = ref(false)
const showDetailDialog = ref(false)
const showSettingsDialog = ref(false)
const showDrillDialog = ref(false)
const showWarningLinkDialog = ref(false)
const currentDisposalItem = ref(null)
const detailTab = ref('basic')
const drillTitle = ref('')
const drillStats = ref([])
const drillItems = ref([])
const drillListTitle = ref('')
const selectedWarning = ref(null)

const processFilter = ref('all')
const heatmapPeriod = ref('month')
const heatmapType = ref('all')
const showUrgentOnly = ref(false)
const disposalSearch = ref('')
const disposalStatus = ref('all')
const selectedDisposals = ref([])
const currentPage = ref(1)
const pageSize = ref(10)
const chartPeriod = ref('month')
const selectedNode = ref(null)

const diseaseChartRef = ref(null)
const drillChartRef = ref(null)
let diseaseChart = null
let drillChart = null

const pendingCount = ref(5)
const pendingTrend = ref(2)
const processingCount = ref(8)
const processingTrend = ref(-2)
const completedCount = ref(24)
const completedTrend = ref(5)
const successRate = ref(88)
const rateTrend = ref(4.2)
const avgResponseTime = ref(2.3)
const responseTrend = ref(0.5)
const expertOnlineCount = ref(6)
const totalDisposals = ref(37)

const monitorData = reactive({
  waterQuality: 'normal',
  waterQualityText: '正常',
  dissolvedOxygen: 6.2,
  feedingStatus: '已停食',
  sickFishCount: 45
})

const currentDisposal = reactive({
  code: 'DISPOSAL-20250224001',
  status: '处置中'
})

const processNodes = reactive([
  { id: 1, title: '病害上报', icon: '📢', completed: true, current: false, time: '08:30', person: '李养殖员', executeTime: '2025-02-24 08:30', records: [{ time: '08:30', content: '发现大黄鱼烂鳃症状，上报病害' }] },
  { id: 2, title: '专家诊断', icon: '👨‍⚕️', completed: true, current: false, time: '10:30', person: '张专家', executeTime: '2025-02-24 10:30', records: [{ time: '10:30', content: '远程诊断：细菌性烂鳃病' }, { time: '10:45', content: '补充诊断：并发水霉感染' }] },
  { id: 3, title: '方案制定', icon: '📝', completed: true, current: false, time: '11:45', person: '王技术员', executeTime: '2025-02-24 11:45', records: [{ time: '11:45', content: '制定处置方案：停食+消毒+药饵' }] },
  { id: 4, title: '方案执行', icon: '⚡', completed: false, current: true, time: '进行中', person: '张技术员', executeTime: '', records: [{ time: '14:00', content: '开始执行消毒措施' }] },
  { id: 5, title: '效果评估', icon: '📊', completed: false, current: false, time: '待执行', person: '', executeTime: '', records: [] },
  { id: 6, title: '完成归档', icon: '✅', completed: false, current: false, time: '待执行', person: '', executeTime: '', records: [] }
])

const heatmapAreas = reactive([
  { id: 1, name: '霞浦海域', col: 1, row: 1, count: 28, successRate: 92, avgTime: 2.1 },
  { id: 2, name: '三沙海域', col: 2, row: 1, count: 15, successRate: 88, avgTime: 2.5 },
  { id: 3, name: '福鼎海域', col: 3, row: 1, count: 8, successRate: 95, avgTime: 1.8 },
  { id: 4, name: '蕉城海域', col: 1, row: 2, count: 12, successRate: 85, avgTime: 3.0 },
  { id: 5, name: '连江海域', col: 2, row: 2, count: 22, successRate: 90, avgTime: 2.2 },
  { id: 6, name: '罗源海域', col: 3, row: 2, count: 6, successRate: 100, avgTime: 1.5 }
])

const diseaseTypes = reactive([
  { name: '细菌性烂鳃病', count: 12, percent: 32, color: '#ff6b6b' },
  { name: '水霉病', count: 8, percent: 22, color: '#4ecdc4' },
  { name: '寄生虫病', count: 7, percent: 19, color: '#ffd93d' },
  { name: '病毒性出血病', count: 5, percent: 14, color: '#a855f7' },
  { name: '其他', count: 5, percent: 13, color: '#64748b' }
])

const expertRecords = reactive([
  { id: 1, expert: '张专家', title: '鱼类病理学专家', time: '2025-02-24 10:30', diagnosis: '细菌性烂鳃病（柱状屈挠杆菌感染）', severity: 'high', suggestions: ['停食2天，减少水质污染', '使用10%聚维酮碘全池泼洒，0.3-0.5ppm', '隔离病鱼，加强水体消毒', '投喂恩诺沙星药饵，连续5天'] },
  { id: 2, expert: '王专家', title: '水产养殖专家', time: '2025-02-24 11:15', diagnosis: '并发水霉感染', severity: 'medium', suggestions: ['增加水体盐度至0.5%', '添加维生素C增强免疫力', '加强增氧，保持溶解氧>5mg/L'] }
])

const currentPlan = reactive({
  code: 'PLAN-20250224001',
  status: 'approved',
  measures: [
    { name: '停食管理', desc: '立即停食2天，减少排泄物对水质的污染', status: '已完成', completed: true, current: false, progress: 100 },
    { name: '水体消毒', desc: '使用10%聚维酮碘全池泼洒，浓度0.5ppm，连续3天', status: '进行中', completed: false, current: true, progress: 60 },
    { name: '药饵投喂', desc: '投喂恩诺沙星药饵（每kg饲料添加2g），连续5天', status: '待执行', completed: false, current: false, progress: 0 },
    { name: '隔离处理', desc: '隔离严重病鱼，单独治疗，防止交叉感染', status: '待执行', completed: false, current: false, progress: 0 }
  ],
  resources: [
    { icon: '🧪', name: '聚维酮碘消毒剂', quantity: '50kg', status: 'ready', statusText: '已准备', stock: 80, minStock: 30 },
    { icon: '💊', name: '恩诺沙星原粉', quantity: '5kg', status: 'ready', statusText: '已准备', stock: 12, minStock: 10 },
    { icon: '💉', name: '维生素C', quantity: '10kg', status: 'ordering', statusText: '采购中', stock: 5, minStock: 20 },
    { icon: '📦', name: '隔离网箱', quantity: '3个', status: 'ready', statusText: '已准备', stock: 5, minStock: 2 }
  ],
  evaluation: null
})

const linkageSystems = reactive([
  { id: 1, icon: '🚨', name: '病害预警中心', synced: true },
  { id: 2, icon: '💧', name: '环境监测系统', synced: true },
  { id: 3, icon: '🐟', name: '智能投喂系统', synced: false },
  { id: 4, icon: '📋', name: '苗种溯源系统', synced: false },
  { id: 5, icon: '📱', name: '养殖户APP', synced: false }
])

const linkageSuggestions = reactive([
  { icon: '📢', text: '向养殖户推送处置通知' },
  { icon: '🐟', text: '暂停智能投喂计划' },
  { icon: '📊', text: '生成病害影响评估报告' }
])

const disposals = reactive([
  { id: 1, code: 'DISPOSAL-20250224001', disease: '细菌性烂鳃病', diseaseType: 'bacterial', farm: '恒兴霞浦养殖场', area: '霞浦海域', species: '大黄鱼', status: '处置中', responsible: '张技术员', urgent: true, processPercent: 60, processSteps: { report: true, diagnose: true, plan: true, execute: false, evaluate: false, archive: false }, canDiagnose: false, canExecute: true, canComplete: false, discoverTime: '2025-02-24 08:30', deadline: '2025-02-27 18:00', currentStep: 3, steps: [{ id: 1, title: '上报', icon: '📢', time: '08:30' }, { id: 2, title: '诊断', icon: '👨‍⚕️', time: '10:30' }, { id: 3, title: '方案', icon: '📝', time: '11:45' }, { id: 4, title: '执行', icon: '⚡', time: '进行中' }, { id: 5, title: '评估', icon: '📊', time: '' }, { id: 6, title: '归档', icon: '✅', time: '' }], stepRecords: [{ id: 1, time: '08:30', content: '发现病害并上报', person: '李养殖员' }, { id: 2, time: '10:30', content: '专家远程诊断完成', person: '张专家' }], executionRecords: [{ id: 1, time: '14:00', content: '开始执行消毒措施', person: '张技术员', images: [] }], evaluation: { rating: 0, curedCount: 0, deadCount: 0, note: '' } },
  { id: 2, code: 'DISPOSAL-20250224002', disease: '水霉病', diseaseType: 'fungal', farm: '三沙养殖基地', area: '三沙海域', species: '鲈鱼', status: '待处理', responsible: '李技术员', urgent: false, processPercent: 20, processSteps: { report: true, diagnose: false, plan: false, execute: false, evaluate: false, archive: false }, canDiagnose: true, canExecute: false, canComplete: false, discoverTime: '2025-02-24 09:15', deadline: '2025-02-28 18:00', currentStep: 1, steps: [], stepRecords: [], executionRecords: [], evaluation: { rating: 0, curedCount: 0, deadCount: 0, note: '' } },
  { id: 3, code: 'DISPOSAL-20250223001', disease: '寄生虫病', diseaseType: 'parasitic', farm: '福鼎养殖场', area: '福鼎海域', species: '石斑鱼', status: '已完成', responsible: '王技术员', urgent: false, processPercent: 100, processSteps: { report: true, diagnose: true, plan: true, execute: true, evaluate: true, archive: true }, canDiagnose: false, canExecute: false, canComplete: false, discoverTime: '2025-02-23 10:00', deadline: '2025-02-25 18:00', currentStep: 6, steps: [], stepRecords: [], executionRecords: [], evaluation: { rating: 4, curedCount: 85, deadCount: 5, note: '处置效果良好' } },
  { id: 4, code: 'DISPOSAL-20250222001', disease: '病毒性出血病', diseaseType: 'viral', farm: '连江养殖基地', area: '连江海域', species: '大黄鱼', status: '处置中', responsible: '张技术员', urgent: true, processPercent: 40, processSteps: { report: true, diagnose: true, plan: true, execute: false, evaluate: false, archive: false }, canDiagnose: false, canExecute: true, canComplete: false, discoverTime: '2025-02-22 14:30', deadline: '2025-02-26 18:00', currentStep: 3, steps: [], stepRecords: [], executionRecords: [], evaluation: { rating: 0, curedCount: 0, deadCount: 0, note: '' } },
  { id: 5, code: 'DISPOSAL-20250221001', disease: '细菌性肠炎', diseaseType: 'bacterial', farm: '蕉城养殖场', area: '蕉城海域', species: '鲷鱼', status: '已完成', responsible: '李技术员', urgent: false, processPercent: 100, processSteps: { report: true, diagnose: true, plan: true, execute: true, evaluate: true, archive: true }, canDiagnose: false, canExecute: false, canComplete: false, discoverTime: '2025-02-21 08:00', deadline: '2025-02-24 18:00', currentStep: 6, steps: [], stepRecords: [], executionRecords: [], evaluation: { rating: 5, curedCount: 120, deadCount: 3, note: '处置非常成功' } }
])

const availableWarnings = reactive([
  { id: 1, code: 'WARNING-20250224001', disease: '细菌性烂鳃病预警', farm: '霞浦养殖场', level: '红色', time: '2025-02-24 08:00' },
  { id: 2, code: 'WARNING-20250224002', disease: '水霉病预警', farm: '三沙养殖基地', level: '橙色', time: '2025-02-24 09:00' },
  { id: 3, code: 'WARNING-20250224003', disease: '寄生虫病预警', farm: '福鼎养殖场', level: '黄色', time: '2025-02-24 10:00' }
])

const settings = reactive({
  responseTimeLimit: '2',
  autoDispatch: true,
  autoExpertConsult: true,
  linkWarning: true,
  linkEnvironment: true,
  linkFeeding: true,
  linkTraceability: true,
  notifications: ['短信通知', 'APP推送', '微信通知']
})

const filteredDisposals = computed(() => {
  let result = [...disposals]
  if (disposalSearch.value) {
    result = result.filter(d => d.code.includes(disposalSearch.value) || d.disease.includes(disposalSearch.value) || d.farm.includes(disposalSearch.value))
  }
  if (disposalStatus.value !== 'all') {
    const statusMap = { pending: '待处理', processing: '处置中', completed: '已完成' }
    result = result.filter(d => d.status === statusMap[disposalStatus.value])
  }
  if (showUrgentOnly.value) {
    result = result.filter(d => d.urgent)
  }
  return result
})

const getHeatLevel = (count) => {
  if (count >= 20) return 'level-red'
  if (count >= 15) return 'level-yellow'
  if (count >= 10) return 'level-blue'
  return 'level-green'
}

const getDiseaseIcon = (type) => {
  const map = { bacterial: '🦠', viral: '🧬', parasitic: '🐛', fungal: '🍄' }
  return map[type] || '⚠️'
}

const getStatusType = (status) => {
  const map = { '待处理': 'warning', '处置中': 'primary', '已完成': 'success', '已取消': 'info' }
  return map[status] || 'info'
}

const getWarningLevelType = (level) => {
  const map = { '红色': 'danger', '橙色': 'warning', '黄色': 'warning', '蓝色': 'info' }
  return map[level] || 'info'
}

const initDiseaseChart = () => {
  if (!diseaseChartRef.value) return
  if (diseaseChart) diseaseChart.dispose()
  diseaseChart = echarts.init(diseaseChartRef.value)
  
  const option = {
    backgroundColor: 'transparent',
    tooltip: { trigger: 'item', formatter: '{b}: {c}起 ({d}%)' },
    series: [{
      type: 'pie',
      radius: ['45%', '75%'],
      center: ['50%', '50%'],
      avoidLabelOverlap: false,
      itemStyle: { borderRadius: 8, borderColor: 'rgba(0,30,60,0.8)', borderWidth: 2 },
      label: { show: false },
      emphasis: { label: { show: true, fontSize: 14, fontWeight: 'bold', color: '#fff' } },
      labelLine: { show: false },
      data: diseaseTypes.map(d => ({ value: d.count, name: d.name, itemStyle: { color: d.color } }))
    }]
  }
  diseaseChart.setOption(option)
}

const handleResize = () => {
  diseaseChart?.resize()
  drillChart?.resize()
}

const handleSelectionChange = (selection) => {
  selectedDisposals.value = selection
}

const filterDisposals = () => {}
const filterProcess = () => {}
const updateHeatmap = () => {}

const filterByArea = (area) => {
  disposalSearch.value = area.name
  ElMessage.success(`已筛选${area.name}相关处置任务`)
}

const filterByDisease = (item) => {
  disposalSearch.value = item.name.replace('病', '')
  ElMessage.success(`已筛选${item.name}相关处置任务`)
}

const showNodeDetail = (node) => {
  selectedNode.value = node
}

const executeNode = (node) => {
  ElMessage.success(`执行${node.title}操作`)
}

const skipNode = (node) => {
  ElMessage.warning(`跳过${node.title}`)
}

const viewFullProcess = () => {
  ElMessage.info('打开全屏流程视图')
}

const drillDown = (type) => {
  drillTitle.value = type === 'pending' ? '待处理任务分析' : type === 'processing' ? '处置中任务分析' : type === 'completed' ? '已完成任务分析' : type === 'rate' ? '处置成功率分析' : '数据分析'
  showDrillDialog.value = true
  
  if (type === 'rate') {
    drillItems.value = disposals.filter(d => d.status === '已完成' && d.evaluation?.rating < 3).map(d => ({ id: d.id, code: d.code, name: d.disease, status: '失败', statusClass: 'danger' }))
    drillListTitle.value = '处置失败案例'
  } else {
    drillItems.value = []
  }
  
  drillStats.value = [
    { label: '总数', value: type === 'pending' ? pendingCount.value : type === 'processing' ? processingCount.value : type === 'completed' ? completedCount.value : successRate.value + '%' },
    { label: '本月新增', value: type === 'pending' ? '+2' : type === 'processing' ? '-1' : '+5' },
    { label: '同比变化', value: type === 'rate' ? '+4.2%' : '-8%' }
  ]
  
  nextTick(() => {
    if (!drillChartRef.value) return
    if (drillChart) drillChart.dispose()
    drillChart = echarts.init(drillChartRef.value)
    const option = {
      backgroundColor: 'transparent',
      tooltip: { trigger: 'axis' },
      xAxis: { type: 'category', data: ['1月', '2月', '3月', '4月', '5月', '6月'], axisLine: { lineStyle: { color: 'rgba(0,150,255,0.3)' } }, axisLabel: { color: '#a0d0ff' } },
      yAxis: { type: 'value', axisLine: { lineStyle: { color: 'rgba(0,150,255,0.3)' } }, axisLabel: { color: '#a0d0ff' }, splitLine: { lineStyle: { color: 'rgba(0,150,255,0.1)' } } },
      series: [{ type: 'line', smooth: true, data: [12, 15, 10, 18, 14, 16], lineStyle: { color: '#00ff88', width: 3 }, itemStyle: { color: '#00ff88' }, areaStyle: { color: 'rgba(0,255,136,0.2)' } }]
    }
    drillChart.setOption(option)
  })
}

const viewDrillItem = (item) => {
  const disposal = disposals.find(d => d.id === item.id)
  if (disposal) viewDetail(disposal)
}

const viewDetail = (row) => {
  currentDisposalItem.value = row
  showDetailDialog.value = true
}

const editDisposal = () => {
  ElMessage.info('编辑处置任务')
}

const completeDisposal = () => {
  ElMessageBox.confirm('确认结案该处置任务?', '结案确认', { type: 'warning' }).then(() => {
    currentDisposalItem.value.status = '已完成'
    currentDisposalItem.value.processPercent = 100
    ElMessage.success('处置任务已结案')
  }).catch(() => {})
}

const saveDetail = () => {
  showDetailDialog.value = false
  ElMessage.success('处置详情已保存')
}

const doDiagnose = (row) => {
  ElMessage.info(`开始诊断: ${row.code}`)
}

const doExecute = (row) => {
  ElMessage.info(`开始执行: ${row.code}`)
}

const doComplete = (row) => {
  ElMessageBox.confirm(`确认结案: ${row.code}?`, '结案确认', { type: 'warning' }).then(() => {
    row.status = '已完成'
    row.processPercent = 100
    row.canExecute = false
    row.canComplete = false
    ElMessage.success('处置任务已结案')
  }).catch(() => {})
}

const batchDispatch = () => {
  if (selectedDisposals.value.length === 0) {
    ElMessage.warning('请选择要派单的任务')
    return
  }
  ElMessage.success(`批量派单 ${selectedDisposals.value.length} 条任务成功`)
}

const batchComplete = () => {
  if (selectedDisposals.value.length === 0) {
    ElMessage.warning('请选择要结案的任务')
    return
  }
  ElMessage.success(`批量结案 ${selectedDisposals.value.length} 条任务成功`)
}

const batchExport = () => {
  ElMessage.success('处置记录导出中...')
}

const createDisposal = () => {
  ElMessageBox.prompt('请输入病害描述', '新建病害处置', {
    confirmButtonText: '确定',
    cancelButtonText: '取消'
  }).then(({ value }) => {
    if (value) {
      ElMessage.success(`病害处置任务已创建`)
    }
  })
}

const createFromWarning = () => {
  showWarningLinkDialog.value = true
}

const createFromSelectedWarning = () => {
  if (!selectedWarning.value) {
    ElMessage.warning('请选择预警')
    return
  }
  showWarningLinkDialog.value = false
  ElMessage.success('已从预警创建处置任务')
}

const requestExpert = () => {
  ElMessage.success('已发起专家会诊请求')
}

const applySuggestion = (record) => {
  ElMessage.success('已应用专家建议')
}

const viewExpertDetail = (record) => {
  ElMessage.info('查看专家详情')
}

const editPlan = () => {
  ElMessage.info('编辑处置方案')
}

const approvePlan = () => {
  ElMessage.success('处置方案已批准')
}

const requestResources = () => {
  ElMessage.success('已提交物资调度申请')
}

const syncAll = () => {
  linkageSystems.forEach(s => s.synced = true)
  ElMessage.success('全部系统已同步')
}

const syncSystem = (link) => {
  link.synced = true
  ElMessage.success(`${link.name}已同步`)
}

const applyLinkageSuggestion = (sug) => {
  ElMessage.success(`已执行: ${sug.text}`)
}

const refreshData = () => {
  loading.value = true
  setTimeout(() => {
    loading.value = false
    ElMessage.success('数据已刷新')
  }, 1000)
}

const saveSettings = () => {
  showSettingsDialog.value = false
  ElMessage.success('处置设置已保存')
}

watch(chartPeriod, () => {
  nextTick(() => {
    initDiseaseChart()
  })
})

onMounted(() => {
  nextTick(() => {
    initDiseaseChart()
  })
  window.addEventListener('resize', handleResize)
})

onUnmounted(() => {
  if (diseaseChart) diseaseChart.dispose()
  if (drillChart) drillChart.dispose()
  window.removeEventListener('resize', handleResize)
})
</script>

<style scoped>
.disease-disposal-page {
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

.process-timeline-container {
  position: relative;
}

.timeline-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
}

.timeline-title {
  font-size: 14px;
  color: #fff;
  font-weight: 600;
}

.process-flow-visual {
  display: flex;
  justify-content: space-between;
  align-items: flex-start;
  padding: 20px 0;
  overflow-x: auto;
  gap: 10px;
}

.flow-node {
  display: flex;
  flex-direction: column;
  align-items: center;
  min-width: 100px;
  cursor: pointer;
  transition: all 0.3s;
  position: relative;
}

.flow-node:hover {
  transform: scale(1.05);
}

.node-connector {
  position: absolute;
  left: -60px;
  top: 30px;
  width: 50px;
  height: 2px;
  display: flex;
  align-items: center;
}

.connector-line {
  width: 100%;
  height: 2px;
  background: rgba(0, 150, 255, 0.3);
}

.connector-line.active {
  background: linear-gradient(90deg, #00ff88, #00d4aa);
}

.node-content {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 6px;
  padding: 12px;
  border-radius: 10px;
  background: rgba(0, 40, 80, 0.4);
  border: 1px solid rgba(0, 150, 255, 0.2);
  transition: all 0.3s;
}

.flow-node.completed .node-content {
  background: rgba(0, 255, 136, 0.1);
  border-color: rgba(0, 255, 136, 0.4);
}

.flow-node.current .node-content {
  background: rgba(255, 217, 61, 0.1);
  border-color: rgba(255, 217, 61, 0.5);
  box-shadow: 0 0 20px rgba(255, 217, 61, 0.3);
}

.node-icon {
  font-size: 24px;
}

.node-title {
  font-size: 12px;
  color: #fff;
  font-weight: 500;
}

.node-time {
  font-size: 10px;
  color: #a0d0ff;
}

.node-person {
  display: flex;
  align-items: center;
  gap: 4px;
  font-size: 10px;
  color: #a0d0ff;
}

.node-status {
  margin-top: 4px;
}

.process-detail-panel {
  margin-top: 20px;
  padding: 15px;
  background: rgba(0, 40, 80, 0.4);
  border-radius: 8px;
  border: 1px solid rgba(0, 150, 255, 0.2);
}

.panel-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 15px;
}

.panel-title {
  font-size: 14px;
  color: #fff;
  font-weight: 600;
}

.panel-body {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.detail-section {
  display: flex;
  flex-direction: column;
  gap: 6px;
}

.section-label {
  font-size: 12px;
  color: #a0d0ff;
}

.section-value {
  font-size: 13px;
  color: #fff;
}

.record-list {
  display: flex;
  flex-direction: column;
  gap: 6px;
}

.record-list .record-item {
  display: flex;
  gap: 10px;
  font-size: 12px;
}

.record-list .record-time {
  color: #a0d0ff;
  min-width: 50px;
}

.record-list .record-content {
  color: #fff;
}

.detail-actions {
  display: flex;
  gap: 10px;
  margin-top: 10px;
}

.heatmap-container {
  position: relative;
}

.heatmap-grid {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  grid-template-rows: repeat(2, 1fr);
  gap: 10px;
  margin-bottom: 15px;
}

.heatmap-cell {
  padding: 15px;
  border-radius: 8px;
  cursor: pointer;
  transition: all 0.3s;
  position: relative;
}

.heatmap-cell:hover {
  transform: scale(1.02);
}

.heatmap-cell.level-green {
  background: linear-gradient(135deg, rgba(0, 255, 136, 0.2) 0%, rgba(0, 255, 136, 0.1) 100%);
  border: 1px solid rgba(0, 255, 136, 0.3);
}

.heatmap-cell.level-blue {
  background: linear-gradient(135deg, rgba(0, 150, 255, 0.2) 0%, rgba(0, 150, 255, 0.1) 100%);
  border: 1px solid rgba(0, 150, 255, 0.3);
}

.heatmap-cell.level-yellow {
  background: linear-gradient(135deg, rgba(255, 217, 61, 0.2) 0%, rgba(255, 217, 61, 0.1) 100%);
  border: 1px solid rgba(255, 217, 61, 0.3);
}

.heatmap-cell.level-red {
  background: linear-gradient(135deg, rgba(255, 107, 107, 0.2) 0%, rgba(255, 107, 107, 0.1) 100%);
  border: 1px solid rgba(255, 107, 107, 0.3);
}

.cell-content {
  display: flex;
  flex-direction: column;
  gap: 4px;
}

.cell-name {
  font-size: 12px;
  color: #fff;
  font-weight: 500;
}

.cell-count {
  font-size: 14px;
  color: #00ffcc;
  font-weight: 600;
}

.cell-tooltip {
  position: absolute;
  bottom: 100%;
  left: 50%;
  transform: translateX(-50%);
  background: rgba(0, 20, 40, 0.95);
  border: 1px solid rgba(0, 150, 255, 0.3);
  border-radius: 8px;
  padding: 10px;
  min-width: 150px;
  opacity: 0;
  visibility: hidden;
  transition: all 0.3s;
  z-index: 100;
}

.heatmap-cell:hover .cell-tooltip {
  opacity: 1;
  visibility: visible;
}

.tooltip-title {
  font-size: 12px;
  color: #fff;
  font-weight: 600;
  margin-bottom: 6px;
}

.tooltip-row {
  font-size: 11px;
  color: #a0d0ff;
  margin-bottom: 3px;
}

.heatmap-legend {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 10px;
  padding-top: 10px;
  border-top: 1px solid rgba(0, 150, 255, 0.1);
}

.legend-title {
  font-size: 12px;
  color: #a0d0ff;
}

.legend-scale {
  display: flex;
  align-items: center;
  gap: 8px;
}

.scale-item {
  font-size: 11px;
  color: #a0d0ff;
}

.scale-bar {
  display: flex;
  width: 100px;
  height: 8px;
  border-radius: 4px;
  overflow: hidden;
}

.bar-segment {
  flex: 1;
}

.bar-segment.green {
  background: #00ff88;
}

.bar-segment.blue {
  background: #0096ff;
}

.bar-segment.yellow {
  background: #ffd93d;
}

.bar-segment.red {
  background: #ff6b6b;
}

.disposal-list-card {
  grid-column: 1 / -1;
}

.batch-actions {
  display: flex;
  align-items: center;
  gap: 15px;
  padding: 12px 15px;
  background: rgba(0, 100, 255, 0.1);
  border-radius: 8px;
  margin-bottom: 15px;
}

.selected-count {
  font-size: 13px;
  color: #00ffcc;
  font-weight: 500;
}

.task-code {
  display: flex;
  align-items: center;
  gap: 6px;
}

.code-text {
  font-size: 12px;
  color: #fff;
  font-family: monospace;
}

.disease-info {
  display: flex;
  align-items: center;
  gap: 6px;
}

.disease-icon {
  font-size: 16px;
}

.disease-name {
  font-size: 12px;
  color: #fff;
}

.farm-info {
  display: flex;
  flex-direction: column;
  gap: 2px;
}

.farm-name {
  font-size: 12px;
  color: #fff;
}

.farm-area {
  font-size: 10px;
  color: #a0d0ff;
}

.process-display {
  display: flex;
  align-items: center;
  gap: 8px;
}

.process-steps-mini {
  display: flex;
  align-items: center;
  gap: 2px;
}

.step-dot {
  font-size: 12px;
  opacity: 0.4;
  transition: all 0.3s;
}

.step-dot.done {
  opacity: 1;
}

.step-line {
  width: 8px;
  height: 2px;
  background: rgba(0, 150, 255, 0.3);
}

.step-line.done {
  background: #00ff88;
}

.process-percent {
  font-size: 11px;
  color: #00ffcc;
  font-weight: 600;
  min-width: 35px;
}

.responsible-info {
  display: flex;
  align-items: center;
  gap: 6px;
}

.action-buttons {
  display: flex;
  gap: 6px;
}

.pagination-wrapper {
  display: flex;
  justify-content: flex-end;
  margin-top: 15px;
  padding-top: 15px;
  border-top: 1px solid rgba(0, 150, 255, 0.1);
}

.chart-card {
  height: fit-content;
}

.disease-chart {
  height: 200px;
}

.chart-legend {
  display: flex;
  flex-direction: column;
  gap: 8px;
  margin-top: 15px;
  padding-top: 15px;
  border-top: 1px solid rgba(0, 150, 255, 0.1);
}

.legend-item {
  display: flex;
  align-items: center;
  gap: 10px;
  padding: 8px 10px;
  border-radius: 6px;
  cursor: pointer;
  transition: all 0.3s;
}

.legend-item:hover {
  background: rgba(0, 150, 255, 0.1);
}

.legend-color {
  width: 12px;
  height: 12px;
  border-radius: 3px;
}

.legend-name {
  flex: 1;
  font-size: 12px;
  color: #fff;
}

.legend-value {
  font-size: 12px;
  color: #a0d0ff;
}

.legend-percent {
  font-size: 12px;
  color: #00ffcc;
  font-weight: 600;
  min-width: 40px;
  text-align: right;
}

.expert-card {
  height: fit-content;
}

.expert-records {
  display: flex;
  flex-direction: column;
  gap: 15px;
}

.expert-records .record-item {
  padding: 15px;
  background: rgba(0, 40, 80, 0.4);
  border-radius: 8px;
  border: 1px solid rgba(0, 150, 255, 0.2);
}

.record-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 12px;
}

.expert-info {
  display: flex;
  align-items: center;
  gap: 10px;
}

.expert-detail {
  display: flex;
  flex-direction: column;
  gap: 2px;
}

.expert-name {
  font-size: 13px;
  color: #fff;
  font-weight: 500;
}

.expert-title {
  font-size: 11px;
  color: #a0d0ff;
}

.record-time {
  font-size: 11px;
  color: #a0d0ff;
}

.record-content {
  display: flex;
  flex-direction: column;
  gap: 10px;
}

.diagnosis-result {
  display: flex;
  align-items: center;
  gap: 8px;
}

.result-label {
  font-size: 12px;
  color: #a0d0ff;
}

.result-value {
  font-size: 12px;
  color: #fff;
  font-weight: 500;
}

.result-value.high {
  color: #ff6b6b;
}

.result-value.medium {
  color: #ffd93d;
}

.result-value.low {
  color: #00ff88;
}

.suggestion-list {
  display: flex;
  flex-direction: column;
  gap: 6px;
}

.suggestion-title {
  font-size: 12px;
  color: #a0d0ff;
}

.suggestion-item {
  display: flex;
  gap: 6px;
  font-size: 11px;
  color: #fff;
  padding-left: 10px;
}

.sug-index {
  color: #00ffcc;
}

.record-actions {
  display: flex;
  gap: 10px;
  margin-top: 12px;
  padding-top: 12px;
  border-top: 1px solid rgba(0, 150, 255, 0.1);
}

.plan-card {
  height: fit-content;
}

.plan-info {
  display: flex;
  flex-direction: column;
  gap: 15px;
}

.plan-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.plan-code {
  font-size: 13px;
  color: #00ffcc;
  font-family: monospace;
  font-weight: 600;
}

.plan-section {
  display: flex;
  flex-direction: column;
  gap: 10px;
}

.section-title {
  font-size: 13px;
  color: #fff;
  font-weight: 600;
  padding-bottom: 8px;
  border-bottom: 1px solid rgba(0, 150, 255, 0.2);
}

.measure-list {
  display: flex;
  flex-direction: column;
  gap: 10px;
}

.measure-item {
  padding: 12px;
  background: rgba(0, 40, 80, 0.4);
  border-radius: 8px;
  border: 1px solid rgba(0, 150, 255, 0.2);
  transition: all 0.3s;
}

.measure-item.completed {
  background: rgba(0, 255, 136, 0.1);
  border-color: rgba(0, 255, 136, 0.3);
}

.measure-item.current {
  background: rgba(255, 217, 61, 0.1);
  border-color: rgba(255, 217, 61, 0.4);
}

.measure-header {
  display: flex;
  align-items: center;
  gap: 10px;
  margin-bottom: 6px;
}

.measure-index {
  width: 20px;
  height: 20px;
  display: flex;
  align-items: center;
  justify-content: center;
  background: rgba(0, 150, 255, 0.3);
  border-radius: 50%;
  font-size: 11px;
  color: #fff;
}

.measure-name {
  flex: 1;
  font-size: 12px;
  color: #fff;
  font-weight: 500;
}

.measure-desc {
  font-size: 11px;
  color: #a0d0ff;
  line-height: 1.5;
}

.measure-progress {
  margin-top: 8px;
}

.resource-list {
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.resource-item {
  display: flex;
  align-items: center;
  gap: 10px;
  padding: 10px;
  background: rgba(0, 40, 80, 0.4);
  border-radius: 6px;
}

.resource-info {
  display: flex;
  align-items: center;
  gap: 8px;
  flex: 1;
}

.resource-icon {
  font-size: 16px;
}

.resource-name {
  font-size: 12px;
  color: #fff;
}

.resource-quantity {
  font-size: 12px;
  color: #00ffcc;
  font-weight: 500;
}

.resource-alert {
  display: flex;
  align-items: center;
  gap: 4px;
  font-size: 10px;
  color: #ff6b6b;
}

.monitor-grid {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 10px;
}

.monitor-item {
  display: flex;
  flex-direction: column;
  gap: 4px;
  padding: 10px;
  background: rgba(0, 40, 80, 0.4);
  border-radius: 6px;
}

.monitor-label {
  font-size: 11px;
  color: #a0d0ff;
}

.monitor-value {
  font-size: 13px;
  color: #fff;
  font-weight: 500;
}

.monitor-value.normal {
  color: #00ff88;
}

.monitor-value.warning {
  color: #ffd93d;
}

.monitor-value.danger {
  color: #ff6b6b;
}

.evaluation-result {
  display: flex;
  flex-direction: column;
  gap: 10px;
}

.eval-item {
  display: flex;
  align-items: center;
  gap: 10px;
}

.eval-label {
  font-size: 12px;
  color: #a0d0ff;
  min-width: 70px;
}

.eval-value {
  font-size: 13px;
  color: #00ffcc;
  font-weight: 600;
}

.eval-placeholder {
  padding: 20px;
  text-align: center;
  color: #a0d0ff;
  font-size: 12px;
  background: rgba(0, 40, 80, 0.3);
  border-radius: 8px;
}

.linkage-card {
  height: fit-content;
}

.linkage-list {
  display: flex;
  flex-direction: column;
  gap: 10px;
  margin-bottom: 15px;
}

.linkage-item {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 12px;
  background: rgba(0, 40, 80, 0.4);
  border-radius: 8px;
  border: 1px solid rgba(0, 150, 255, 0.2);
}

.linkage-icon {
  font-size: 20px;
}

.linkage-info {
  flex: 1;
  display: flex;
  flex-direction: column;
  gap: 2px;
}

.linkage-name {
  font-size: 12px;
  color: #fff;
}

.linkage-status {
  font-size: 10px;
}

.linkage-status.synced {
  color: #00ff88;
}

.linkage-status.pending {
  color: #ffd93d;
}

.linkage-suggestions {
  padding-top: 15px;
  border-top: 1px solid rgba(0, 150, 255, 0.1);
}

.suggestion-title {
  font-size: 12px;
  color: #a0d0ff;
  margin-bottom: 10px;
}

.linkage-suggestions .suggestion-item {
  display: flex;
  align-items: center;
  gap: 10px;
  padding: 10px;
  background: rgba(0, 40, 80, 0.3);
  border-radius: 6px;
  margin-bottom: 8px;
}

.sug-icon {
  font-size: 16px;
}

.sug-text {
  flex: 1;
  font-size: 12px;
  color: #fff;
}

.detail-dialog-content {
  padding: 20px 0;
}

.detail-tabs {
  margin-bottom: 20px;
}

.tab-content {
  min-height: 300px;
}

.basic-info-grid {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 15px;
}

.info-item {
  display: flex;
  flex-direction: column;
  gap: 4px;
}

.info-label {
  font-size: 12px;
  color: #a0d0ff;
}

.info-value {
  font-size: 13px;
  color: #fff;
}

.process-timeline {
  display: flex;
  flex-direction: column;
  gap: 15px;
}

.timeline-step {
  display: flex;
  gap: 15px;
  padding: 15px;
  background: rgba(0, 40, 80, 0.4);
  border-radius: 8px;
  border: 1px solid rgba(0, 150, 255, 0.2);
}

.step-info {
  flex: 1;
  display: flex;
  flex-direction: column;
  gap: 6px;
}

.step-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.step-title {
  font-size: 13px;
  color: #fff;
  font-weight: 500;
}

.step-time {
  font-size: 11px;
  color: #a0d0ff;
}

.step-person {
  font-size: 11px;
  color: #a0d0ff;
}

.step-records {
  display: flex;
  flex-direction: column;
  gap: 4px;
  margin-top: 8px;
  padding-top: 8px;
  border-top: 1px solid rgba(0, 150, 255, 0.1);
}

.execution-section {
  display: flex;
  flex-direction: column;
  gap: 15px;
}

.execution-record {
  display: flex;
  gap: 15px;
  padding: 15px;
  background: rgba(0, 40, 80, 0.4);
  border-radius: 8px;
}

.record-time-col {
  min-width: 60px;
  font-size: 12px;
  color: #a0d0ff;
}

.record-content-col {
  flex: 1;
  display: flex;
  flex-direction: column;
  gap: 6px;
}

.record-text {
  font-size: 12px;
  color: #fff;
}

.record-images {
  display: flex;
  gap: 8px;
  margin-top: 8px;
}

.record-image {
  width: 80px;
  height: 60px;
  border-radius: 4px;
  object-fit: cover;
  background: rgba(0, 150, 255, 0.2);
}

.evaluation-section {
  display: flex;
  flex-direction: column;
  gap: 15px;
}

.evaluation-form {
  display: flex;
  flex-direction: column;
  gap: 15px;
}

.form-item {
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.form-label {
  font-size: 12px;
  color: #a0d0ff;
}

.form-row {
  display: flex;
  gap: 15px;
}

.form-row .form-item {
  flex: 1;
}

.drill-dialog-content {
  display: flex;
  flex-direction: column;
  gap: 20px;
}

.drill-stats {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 15px;
}

.drill-stat-item {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 6px;
  padding: 15px;
  background: rgba(0, 40, 80, 0.4);
  border-radius: 8px;
}

.drill-stat-value {
  font-size: 24px;
  color: #00ffcc;
  font-weight: 600;
}

.drill-stat-label {
  font-size: 12px;
  color: #a0d0ff;
}

.drill-chart-container {
  height: 200px;
}

.drill-list {
  display: flex;
  flex-direction: column;
  gap: 10px;
  max-height: 300px;
  overflow-y: auto;
}

.drill-list-item {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 12px;
  background: rgba(0, 40, 80, 0.4);
  border-radius: 8px;
  border: 1px solid rgba(0, 150, 255, 0.2);
}

.drill-item-info {
  display: flex;
  flex-direction: column;
  gap: 4px;
}

.drill-item-name {
  font-size: 12px;
  color: #fff;
}

.drill-item-detail {
  font-size: 10px;
  color: #a0d0ff;
}

.warning-link-content {
  display: flex;
  flex-direction: column;
  gap: 15px;
}

.warning-list {
  display: flex;
  flex-direction: column;
  gap: 10px;
}

.warning-item {
  display: flex;
  align-items: center;
  gap: 15px;
  padding: 15px;
  background: rgba(0, 40, 80, 0.4);
  border-radius: 8px;
  border: 1px solid rgba(0, 150, 255, 0.2);
  cursor: pointer;
  transition: all 0.3s;
}

.warning-item:hover {
  border-color: rgba(0, 255, 255, 0.5);
}

.warning-item.selected {
  border-color: #00ffcc;
  background: rgba(0, 255, 204, 0.1);
}

.warning-radio {
  width: 18px;
  height: 18px;
}

.warning-info {
  flex: 1;
  display: flex;
  flex-direction: column;
  gap: 4px;
}

.warning-code {
  font-size: 12px;
  color: #00ffcc;
  font-family: monospace;
}

.warning-disease {
  font-size: 13px;
  color: #fff;
  font-weight: 500;
}

.warning-meta {
  display: flex;
  gap: 15px;
  font-size: 11px;
  color: #a0d0ff;
}

.settings-content {
  display: flex;
  flex-direction: column;
  gap: 20px;
}

.setting-section {
  display: flex;
  flex-direction: column;
  gap: 10px;
}

.setting-title {
  font-size: 13px;
  color: #fff;
  font-weight: 600;
  padding-bottom: 8px;
  border-bottom: 1px solid rgba(0, 150, 255, 0.2);
}

.setting-item {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 10px 0;
}

.setting-label {
  font-size: 12px;
  color: #a0d0ff;
}

.setting-input {
  width: 100px;
}

.notification-options {
  display: flex;
  flex-wrap: wrap;
  gap: 10px;
}

.notification-option {
  padding: 8px 15px;
  background: rgba(0, 40, 80, 0.4);
  border: 1px solid rgba(0, 150, 255, 0.2);
  border-radius: 6px;
  font-size: 12px;
  color: #fff;
  cursor: pointer;
  transition: all 0.3s;
}

.notification-option.active {
  background: rgba(0, 150, 255, 0.3);
  border-color: #00ffcc;
  color: #00ffcc;
}

@media (max-width: 1600px) {
  .stats-grid {
    grid-template-columns: repeat(3, 1fr);
  }
  
  .main-content-grid {
    grid-template-columns: 1fr;
  }
  
  .right-section {
    display: grid;
    grid-template-columns: repeat(2, 1fr);
    gap: 15px;
  }
}

@media (max-width: 1200px) {
  .stats-grid {
    grid-template-columns: repeat(2, 1fr);
  }
  
  .right-section {
    grid-template-columns: 1fr;
  }
}

@media (max-width: 768px) {
  .page-header {
    flex-direction: column;
    gap: 15px;
  }
  
  .header-actions {
    flex-wrap: wrap;
    justify-content: center;
  }
  
  .stats-grid {
    grid-template-columns: 1fr;
  }
  
  .heatmap-grid {
    grid-template-columns: repeat(2, 1fr);
    grid-template-rows: auto;
  }
  
  .basic-info-grid {
    grid-template-columns: 1fr;
  }
  
  .drill-stats {
    grid-template-columns: repeat(2, 1fr);
  }
}