<template>
  <div class="page-container disease-disposal-page">
    <!-- 压缩的头部 -->
    <div class="page-header">
      <div class="header-content">
        <h1 class="page-title">病害应急处置</h1>
        <p class="page-subtitle">快速响应 · 精准处置 · 全程可控 · 闭环管理</p>
      </div>
      <div class="header-actions">
        <el-button size="small" type="danger" :icon="Warning" @click="createFromWarning">从预警创建</el-button>
        <el-button size="small" type="primary" :icon="Plus" @click="createDisposal">新建</el-button>
        <el-button size="small" type="success" :icon="Download" @click="batchExport">导出</el-button>
        <el-button size="small" type="warning" :icon="Setting" @click="showSettingsDialog = true">设置</el-button>
        <el-button size="small" :icon="Refresh" @click="refreshData" :loading="loading">刷新</el-button>
      </div>
    </div>

    <!-- 压缩的指标卡片 - 2行3列 -->
    <div class="stats-grid">
      <div class="stat-item pending-stat" @click="drillDown('pending')">
        <div class="stat-icon">🚨</div>
        <div class="stat-content">
          <div class="stat-value">{{ pendingCount }}</div>
          <div class="stat-label">待处理</div>
        </div>
        <div class="stat-trend danger">+{{ pendingTrend }}</div>
      </div>
      <div class="stat-item processing-stat" @click="drillDown('processing')">
        <div class="stat-icon">⚡</div>
        <div class="stat-content">
          <div class="stat-value">{{ processingCount }}</div>
          <div class="stat-label">处置中</div>
        </div>
        <div class="stat-trend neutral">{{ processingTrend }}</div>
      </div>
      <div class="stat-item completed-stat" @click="drillDown('completed')">
        <div class="stat-icon">✅</div>
        <div class="stat-content">
          <div class="stat-value">{{ completedCount }}</div>
          <div class="stat-label">已完成</div>
        </div>
        <div class="stat-trend positive">+{{ completedTrend }}</div>
      </div>
      <div class="stat-item rate-stat" @click="drillDown('rate')">
        <div class="stat-icon">📈</div>
        <div class="stat-content">
          <div class="stat-value">{{ successRate }}%</div>
          <div class="stat-label">成功率</div>
        </div>
        <div class="stat-trend positive">+{{ rateTrend }}%</div>
      </div>
      <div class="stat-item time-stat" @click="drillDown('time')">
        <div class="stat-icon">⏱️</div>
        <div class="stat-content">
          <div class="stat-value">{{ avgResponseTime }}h</div>
          <div class="stat-label">响应时间</div>
        </div>
        <div class="stat-trend positive">-{{ responseTrend }}h</div>
      </div>
      <div class="stat-item expert-stat" @click="drillDown('expert')">
        <div class="stat-icon">👨‍⚕️</div>
        <div class="stat-content">
          <div class="stat-value">{{ expertOnlineCount }}</div>
          <div class="stat-label">在线专家</div>
        </div>
        <div class="stat-trend positive">可会诊</div>
      </div>
    </div>

    <!-- 三列布局：左:中:右 = 2:4:2 (第一行) -->
    <div class="first-row-layout">
      <!-- 左侧列 (2份) - 病害类型占比 + 专家诊断记录 -->
      <div class="col-left">
        <!-- 病害类型占比卡片 -->
        <div class="tech-card chart-card">
          <div class="card-header">
            <h3>📊 病害类型占比</h3>
            <div class="card-actions">
              <el-radio-group v-model="chartPeriod" size="small">
                <el-radio-button label="month">本月</el-radio-button>
                <el-radio-button label="quarter">季度</el-radio-button>
              </el-radio-group>
            </div>
          </div>
          <div class="card-body">
            <div ref="diseaseChartRef" class="small-chart"></div>
            <div class="chart-legend-mini">
              <div class="legend-item" v-for="item in diseaseTypes.slice(0, 3)" :key="item.name">
                <span class="legend-color" :style="{ background: item.color }"></span>
                <span class="legend-name">{{ item.name }}</span>
                <span class="legend-value">{{ item.count }}</span>
              </div>
            </div>
          </div>
        </div>

        <!-- 专家诊断记录卡片 -->
        <div class="tech-card expert-card">
          <div class="card-header">
            <h3>👨‍⚕️ 专家诊断</h3>
            <el-button size="small" type="primary" link @click="requestExpert">会诊</el-button>
          </div>
          <div class="card-body">
            <div class="expert-records-mini">
              <div class="record-item" v-for="record in expertRecords.slice(0, 2)" :key="record.id">
                <div class="record-header">
                  <el-avatar :size="24">{{ record.expert.charAt(0) }}</el-avatar>
                  <div class="record-info">
                    <span class="expert-name">{{ record.expert }}</span>
                    <span class="record-time">{{ record.time }}</span>
                  </div>
                </div>
                <div class="record-diagnosis" :class="record.severity">
                  {{ record.diagnosis }}
                </div>
              </div>
            </div>
          </div>
        </div>
      </div>

      <!-- 中间列 (4份) - 全流程处置跟踪 (完整展示) -->
      <div class="col-center">
        <div class="tech-card process-card full-height">
          <div class="card-header">
            <h3>📋 全流程处置跟踪</h3>
            <div class="card-actions">
              <el-select v-model="processFilter" size="small" style="width: 80px;" @change="filterProcess">
                <el-option label="全部" value="all" />
                <el-option label="进行中" value="processing" />
                <el-option label="已完成" value="completed" />
              </el-select>
              <el-button size="small" type="primary" :icon="View" @click="viewFullProcess">全屏</el-button>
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
      </div>

      <!-- 右侧列 (2份) - 处置方案 + 系统联动 -->
      <div class="col-right">
        <!-- 处置方案详情卡片 -->
        <div class="tech-card plan-card">
          <div class="card-header">
            <h3>📝 处置方案</h3>
            <div class="card-actions">
              <el-button size="small" type="primary" link @click="editPlan">编辑</el-button>
              <el-button size="small" type="success" link @click="approvePlan">批准</el-button>
            </div>
          </div>
          <div class="card-body">
            <div class="plan-code">{{ currentPlan.code }}</div>
            <div class="plan-measures">
              <div class="measure-item" v-for="(measure, idx) in currentPlan.measures.slice(0, 2)" :key="idx"
                   :class="{ completed: measure.completed, current: measure.current }">
                <span class="measure-index">{{ idx + 1 }}</span>
                <span class="measure-name">{{ measure.name }}</span>
                <span class="measure-status" :class="measure.completed ? 'done' : measure.current ? 'doing' : 'todo'"></span>
              </div>
            </div>
            <div class="plan-resources">
              <div class="resource-item" v-for="res in currentPlan.resources.slice(0, 2)" :key="res.name">
                <span class="resource-icon">{{ res.icon }}</span>
                <span class="resource-name">{{ res.name }}</span>
                <span class="resource-quantity">{{ res.quantity }}</span>
              </div>
            </div>
          </div>
        </div>

        <!-- 系统联动卡片 -->
        <div class="tech-card linkage-card">
          <div class="card-header">
            <h3>🔗 系统联动</h3>
            <el-button size="small" type="primary" link @click="syncAll">同步</el-button>
          </div>
          <div class="card-body">
            <div class="linkage-mini">
              <div class="linkage-item" v-for="link in linkageSystems.slice(0, 3)" :key="link.id">
                <span class="linkage-icon">{{ link.icon }}</span>
                <span class="linkage-name">{{ link.name }}</span>
                <span class="linkage-status" :class="link.synced ? 'synced' : 'pending'"></span>
              </div>
            </div>
          </div>
        </div>
      </div>
    </div>

    <!-- 第二行布局：病害处置热力图 + 处置任务列表 (全宽) -->
    <div class="second-row-layout">
      <!-- 病害处置热力图卡片 -->
      <div class="tech-card heatmap-card heatmap-left">
        <div class="card-header">
          <h3>🗺️ 病害处置热力图</h3>
          <div class="card-actions">
            <el-select v-model="heatmapPeriod" size="small" style="width: 70px;" @change="updateHeatmap">
              <el-option label="本月" value="month" />
              <el-option label="季度" value="quarter" />
            </el-select>
            <el-select v-model="heatmapType" size="small" style="width: 80px;" @change="updateHeatmap">
              <el-option label="全部" value="all" />
              <el-option label="细菌" value="bacterial" />
              <el-option label="病毒" value="viral" />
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

      <!-- 处置任务列表卡片 (右侧全宽) -->
      <div class="tech-card disposal-list-card disposal-right">
        <div class="card-header">
          <h3>📝 处置任务列表</h3>
          <div class="card-actions">
            <el-checkbox v-model="showUrgentOnly" size="small">仅紧急</el-checkbox>
            <el-input v-model="disposalSearch" placeholder="搜索任务..." size="small" style="width: 140px;" clearable>
              <template #prefix><el-icon><Search /></el-icon></template>
            </el-input>
            <el-select v-model="disposalStatus" size="small" style="width: 80px;" @change="filterDisposals">
              <el-option label="全部" value="all" />
              <el-option label="待处理" value="pending" />
              <el-option label="处置中" value="processing" />
              <el-option label="已完成" value="completed" />
            </el-select>
          </div>
        </div>
        <div class="card-body">
          <div class="batch-actions" v-if="selectedDisposals.length > 0">
            <span class="selected-count">已选 {{ selectedDisposals.length }} 条</span>
            <el-button size="small" type="primary" @click="batchDispatch">派单</el-button>
            <el-button size="small" type="success" @click="batchComplete">结案</el-button>
          </div>

          <el-table :data="filteredDisposals" style="width: 100%" @selection-change="handleSelectionChange" v-loading="loading" :max-height="280">
            <el-table-column type="selection" width="35" />
            <el-table-column prop="code" label="任务编号" width="120">
              <template #default="scope">
                <div class="task-code">
                  <span>{{ scope.row.code }}</span>
                  <el-tag v-if="scope.row.urgent" type="danger" size="small" effect="dark">紧急</el-tag>
                </div>
              </template>
            </el-table-column>
            <el-table-column prop="disease" label="病害类型" width="100" />
            <el-table-column prop="farm" label="养殖场" width="100" />
            <el-table-column prop="status" label="状态" width="70">
              <template #default="scope">
                <span class="status-badge" :class="scope.row.status">{{ scope.row.status }}</span>
              </template>
            </el-table-column>
            <el-table-column prop="processPercent" label="进度" width="80">
              <template #default="scope">
                <div class="process-progress">
                  <span>{{ scope.row.processPercent }}%</span>
                </div>
              </template>
            </el-table-column>
            <el-table-column prop="responsible" label="负责人" width="70" />
            <el-table-column label="操作" width="100" fixed="right">
              <template #default="scope">
                <el-button size="small" link @click="viewDetail(scope.row)">详情</el-button>
                <el-button size="small" type="primary" link @click="doExecute(scope.row)" v-if="scope.row.canExecute">执行</el-button>
              </template>
            </el-table-column>
          </el-table>

          <div class="pagination-wrapper">
            <el-pagination
              v-model:current-page="currentPage"
              v-model:page-size="pageSize"
              :page-sizes="[10, 20, 50]"
              :total="totalDisposals"
              layout="sizes, prev, pager, next"
              small
            />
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
                </div>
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
  height: 100vh;
  display: flex;
  flex-direction: column;
  background: linear-gradient(135deg, #0a1628 0%, #1a2a4a 50%, #0d1f3c 100%);
  padding: 12px;
  color: #e0e6ed;
  overflow: hidden;
}

/* ===== 压缩的头部 ===== */
.page-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 12px 16px;
  background: linear-gradient(135deg, rgba(26, 42, 74, 0.9) 0%, rgba(13, 31, 60, 0.95) 100%);
  border-radius: 10px;
  border: 1px solid rgba(64, 158, 255, 0.2);
  flex-shrink: 0;
  margin-bottom: 12px;
}

.header-content {
  display: flex;
  flex-direction: column;
  gap: 2px;
}

.page-title {
  font-size: 20px;
  font-weight: 700;
  color: #fff;
  margin: 0;
}

.page-subtitle {
  font-size: 11px;
  color: #8a9bb5;
  margin: 0;
}

.header-actions {
  display: flex;
  gap: 8px;
}

.header-actions :deep(.el-button) {
  padding: 7px 12px;
  height: 32px;
  font-size: 12px;
}

/* ===== 压缩的指标卡片 ===== */
.stats-grid {
  display: grid;
  grid-template-columns: repeat(6, 1fr);
  gap: 10px;
  flex-shrink: 0;
  margin-bottom: 12px;
}

.stat-item {
  position: relative;
  padding: 12px;
  background: linear-gradient(135deg, rgba(26, 42, 74, 0.8) 0%, rgba(13, 31, 60, 0.9) 100%);
  border-radius: 8px;
  border: 1px solid rgba(64, 158, 255, 0.15);
  display: flex;
  align-items: center;
  gap: 8px;
  min-height: 65px;
  cursor: pointer;
  transition: all 0.2s;
}

.stat-item:hover {
  transform: translateY(-2px);
  border-color: rgba(0, 200, 255, 0.4);
  box-shadow: 0 4px 12px rgba(0, 100, 200, 0.2);
}

.stat-icon {
  font-size: 24px;
  width: 40px;
  height: 40px;
  display: flex;
  align-items: center;
  justify-content: center;
  background: rgba(64, 158, 255, 0.15);
  border-radius: 8px;
}

.stat-content {
  flex: 1;
}

.stat-value {
  font-size: 22px;
  font-weight: 700;
  color: #00ffff;
  line-height: 1.2;
  margin-bottom: 2px;
}

.stat-label {
  font-size: 11px;
  color: #8a9bb5;
}

.stat-trend {
  font-size: 11px;
  padding: 3px 8px;
  border-radius: 12px;
  white-space: nowrap;
}

.stat-trend.danger {
  background: rgba(245, 108, 108, 0.2);
  color: #f56c6c;
}

.stat-trend.positive {
  background: rgba(103, 194, 58, 0.2);
  color: #67c23a;
}

.stat-trend.neutral {
  background: rgba(144, 147, 153, 0.2);
  color: #909399;
}

/* ===== 第一行布局：三列 ===== */
.first-row-layout {
  flex: 1;
  display: grid;
  grid-template-columns: 2fr 4fr 2fr;
  gap: 12px;
  min-height: 0;
  overflow: hidden;
  margin-bottom: 12px;
  height: 45%;
}

/* ===== 第二行布局：两列 (热力图 + 任务列表) ===== */
.second-row-layout {
  flex: 1;
  display: grid;
  grid-template-columns: 1.5fr 3.5fr;
  gap: 12px;
  min-height: 0;
  overflow: hidden;
  height: 45%;
}

/* 列通用样式 */
.col-left,
.col-center,
.col-right {
  min-width: 0;
  min-height: 0;
  overflow: hidden;
  display: flex;
  flex-direction: column;
  gap: 12px;
}

/* 热力图和任务列表卡片 */
.heatmap-left,
.disposal-right {
  height: 100%;
  overflow: hidden;
}

/* ===== 卡片通用样式 ===== */
.tech-card {
  background: linear-gradient(135deg, rgba(26, 42, 74, 0.8) 0%, rgba(13, 31, 60, 0.9) 100%);
  border-radius: 8px;
  border: 1px solid rgba(64, 158, 255, 0.15);
  overflow: hidden;
  display: flex;
  flex-direction: column;
}

.full-height {
  height: 100%;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 8px 12px;
  border-bottom: 1px solid rgba(64, 158, 255, 0.1);
  background: rgba(0, 0, 0, 0.2);
  flex-shrink: 0;
}

.card-header h3 {
  margin: 0;
  font-size: 13px;
  font-weight: 600;
  color: #fff;
  display: flex;
  align-items: center;
  gap: 4px;
}

.card-actions {
  display: flex;
  gap: 6px;
  align-items: center;
}

.card-body {
  padding: 10px;
  flex: 1;
  min-height: 0;
  overflow-y: auto;
}

/* ===== 左侧：小图表 ===== */
.small-chart {
  height: 100px;
  width: 100%;
}

.chart-legend-mini {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
  margin-top: 8px;
  padding-top: 8px;
  border-top: 1px solid rgba(64, 158, 255, 0.1);
}

.chart-legend-mini .legend-item {
  display: flex;
  align-items: center;
  gap: 4px;
  font-size: 9px;
}

.legend-color {
  width: 8px;
  height: 8px;
  border-radius: 2px;
}

.legend-name {
  color: #a0d0ff;
}

.legend-value {
  color: #00ffff;
  font-weight: 600;
}

/* ===== 左侧：专家诊断迷你 ===== */
.expert-records-mini {
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.expert-records-mini .record-item {
  padding: 6px;
  background: rgba(0, 40, 80, 0.4);
  border-radius: 4px;
}

.expert-records-mini .record-header {
  display: flex;
  align-items: center;
  gap: 6px;
  margin-bottom: 4px;
}

.record-info {
  flex: 1;
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.expert-name {
  font-size: 11px;
  color: #e0f7ff;
  font-weight: 600;
}

.record-time {
  font-size: 8px;
  color: #8a9bb5;
}

.record-diagnosis {
  font-size: 9px;
  padding: 4px;
  border-radius: 4px;
  line-height: 1.3;
}

.record-diagnosis.high {
  background: rgba(245, 108, 108, 0.15);
  color: #f56c6c;
}

.record-diagnosis.medium {
  background: rgba(230, 162, 60, 0.15);
  color: #e6a23c;
}

/* ===== 中间：全流程处置跟踪 ===== */
.process-timeline-container {
  position: relative;
  height: 100%;
  display: flex;
  flex-direction: column;
}

.timeline-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 12px;
  flex-shrink: 0;
}

.timeline-title {
  font-size: 12px;
  color: #00ffff;
  font-weight: 600;
}

.process-flow-visual {
  display: flex;
  justify-content: space-between;
  align-items: flex-start;
  padding: 10px 0;
  overflow-x: auto;
  gap: 5px;
  flex-shrink: 0;
}

.flow-node {
  display: flex;
  flex-direction: column;
  align-items: center;
  min-width: 90px;
  cursor: pointer;
  transition: all 0.3s;
  position: relative;
}

.flow-node:hover {
  transform: scale(1.05);
}

.node-connector {
  position: absolute;
  left: -45px;
  top: 25px;
  width: 40px;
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
  gap: 4px;
  padding: 8px;
  border-radius: 8px;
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
  box-shadow: 0 0 15px rgba(255, 217, 61, 0.3);
}

.node-icon {
  font-size: 20px;
}

.node-title {
  font-size: 11px;
  color: #fff;
  font-weight: 500;
}

.node-time {
  font-size: 9px;
  color: #a0d0ff;
}

.node-person {
  display: flex;
  align-items: center;
  gap: 2px;
  font-size: 9px;
  color: #a0d0ff;
}

.node-status {
  margin-top: 2px;
}

.process-detail-panel {
  margin-top: 10px;
  padding: 10px;
  background: rgba(0, 40, 80, 0.4);
  border-radius: 6px;
  border: 1px solid rgba(0, 150, 255, 0.2);
  flex: 1;
  overflow-y: auto;
}

.panel-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 8px;
}

.panel-title {
  font-size: 12px;
  color: #fff;
  font-weight: 600;
}

.panel-body {
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.detail-section {
  display: flex;
  flex-direction: column;
  gap: 4px;
}

.section-label {
  font-size: 10px;
  color: #a0d0ff;
}

.section-value {
  font-size: 11px;
  color: #fff;
}

.record-list {
  display: flex;
  flex-direction: column;
  gap: 4px;
}

.record-list .record-item {
  display: flex;
  gap: 6px;
  font-size: 10px;
}

.record-list .record-time {
  color: #a0d0ff;
  min-width: 45px;
}

.record-list .record-content {
  color: #fff;
}

.detail-actions {
  display: flex;
  gap: 8px;
  margin-top: 6px;
}

/* ===== 右侧：处置方案迷你 ===== */
.plan-code {
  font-size: 11px;
  color: #00ffff;
  font-family: monospace;
  margin-bottom: 8px;
  padding-bottom: 4px;
  border-bottom: 1px solid rgba(64, 158, 255, 0.1);
}

.plan-measures {
  display: flex;
  flex-direction: column;
  gap: 6px;
  margin-bottom: 8px;
}

.measure-item {
  display: flex;
  align-items: center;
  gap: 6px;
  padding: 4px 0;
  font-size: 10px;
}

.measure-index {
  width: 16px;
  height: 16px;
  display: flex;
  align-items: center;
  justify-content: center;
  background: rgba(64, 158, 255, 0.2);
  border-radius: 50%;
  font-size: 8px;
  color: #a0d0ff;
}

.measure-name {
  flex: 1;
  color: #e0f7ff;
}

.measure-status {
  width: 8px;
  height: 8px;
  border-radius: 50%;
}

.measure-status.done {
  background: #67c23a;
}

.measure-status.doing {
  background: #e6a23c;
  animation: pulse 1.5s infinite;
}

.measure-status.todo {
  background: #909399;
}

.plan-resources {
  display: flex;
  gap: 8px;
  padding-top: 6px;
  border-top: 1px solid rgba(64, 158, 255, 0.1);
}

.resource-item {
  flex: 1;
  display: flex;
  align-items: center;
  gap: 2px;
  font-size: 9px;
}

.resource-icon {
  font-size: 10px;
}

.resource-name {
  color: #a0d0ff;
}

.resource-quantity {
  color: #00ffff;
  font-weight: 600;
}

/* ===== 右侧：系统联动迷你 ===== */
.linkage-mini {
  display: flex;
  flex-direction: column;
  gap: 6px;
}

.linkage-mini .linkage-item {
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 4px 0;
  font-size: 10px;
}

.linkage-icon {
  font-size: 12px;
}

.linkage-name {
  flex: 1;
  color: #e0f7ff;
}

.linkage-status {
  width: 8px;
  height: 8px;
  border-radius: 50%;
}

.linkage-status.synced {
  background: #67c23a;
}

.linkage-status.pending {
  background: #e6a23c;
}

/* ===== 热力图样式 ===== */
.heatmap-container {
  position: relative;
  height: 100%;
}

.heatmap-grid {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  grid-template-rows: repeat(2, 1fr);
  gap: 8px;
  height: 80%;
}

.heatmap-cell {
  padding: 8px;
  border-radius: 6px;
  cursor: pointer;
  transition: all 0.3s;
  position: relative;
  display: flex;
  flex-direction: column;
  justify-content: center;
}

.heatmap-cell:hover {
  transform: scale(1.02);
}

.heatmap-cell.level-green {
  background: linear-gradient(135deg, rgba(103, 194, 58, 0.15) 0%, rgba(103, 194, 58, 0.05) 100%);
  border: 1px solid rgba(103, 194, 58, 0.3);
}

.heatmap-cell.level-blue {
  background: linear-gradient(135deg, rgba(64, 158, 255, 0.15) 0%, rgba(64, 158, 255, 0.05) 100%);
  border: 1px solid rgba(64, 158, 255, 0.3);
}

.heatmap-cell.level-yellow {
  background: linear-gradient(135deg, rgba(230, 162, 60, 0.15) 0%, rgba(230, 162, 60, 0.05) 100%);
  border: 1px solid rgba(230, 162, 60, 0.3);
}

.heatmap-cell.level-red {
  background: linear-gradient(135deg, rgba(245, 108, 108, 0.15) 0%, rgba(245, 108, 108, 0.05) 100%);
  border: 1px solid rgba(245, 108, 108, 0.3);
}

.cell-content {
  display: flex;
  flex-direction: column;
  gap: 2px;
}

.cell-name {
  font-size: 11px;
  color: #fff;
  font-weight: 500;
}

.cell-count {
  font-size: 14px;
  color: #00ffff;
  font-weight: 600;
}

.cell-tooltip {
  position: absolute;
  bottom: 100%;
  left: 50%;
  transform: translateX(-50%);
  background: rgba(0, 20, 40, 0.95);
  border: 1px solid rgba(0, 150, 255, 0.3);
  border-radius: 6px;
  padding: 8px;
  min-width: 140px;
  opacity: 0;
  visibility: hidden;
  transition: all 0.3s;
  z-index: 100;
  pointer-events: none;
}

.heatmap-cell:hover .cell-tooltip {
  opacity: 1;
  visibility: visible;
}

.tooltip-title {
  font-size: 11px;
  color: #fff;
  font-weight: 600;
  margin-bottom: 4px;
}

.tooltip-row {
  font-size: 10px;
  color: #a0d0ff;
  margin-bottom: 2px;
}

.heatmap-legend {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 10px;
  margin-top: 8px;
  height: 15%;
}

.legend-title {
  font-size: 11px;
  color: #a0d0ff;
}

.legend-scale {
  display: flex;
  align-items: center;
  gap: 6px;
}

.scale-item {
  font-size: 10px;
  color: #a0d0ff;
}

.scale-bar {
  display: flex;
  width: 80px;
  height: 6px;
  border-radius: 3px;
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

/* ===== 底部：处置任务列表 ===== */
.disposal-list-card {
  height: 100%;
  overflow: hidden;
}

.disposal-list-card .card-body {
  padding: 8px;
  height: calc(100% - 45px);
  overflow-y: auto;
}

.task-code {
  display: flex;
  align-items: center;
  gap: 4px;
  font-size: 11px;
}

.status-badge {
  font-size: 10px;
  padding: 2px 6px;
  border-radius: 10px;
  display: inline-block;
}

.status-badge.待处理 {
  background: rgba(230, 162, 60, 0.2);
  color: #e6a23c;
}

.status-badge.处置中 {
  background: rgba(64, 158, 255, 0.2);
  color: #409eff;
}

.status-badge.已完成 {
  background: rgba(103, 194, 58, 0.2);
  color: #67c23a;
}

.process-progress {
  font-size: 11px;
  color: #00ffff;
  font-weight: 600;
}

.batch-actions {
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 6px 8px;
  background: rgba(64, 158, 255, 0.1);
  border-radius: 4px;
  margin-bottom: 8px;
  font-size: 11px;
}

.selected-count {
  color: #00ffff;
  flex: 1;
}

.pagination-wrapper {
  display: flex;
  justify-content: flex-end;
  margin-top: 8px;
  padding-top: 8px;
  border-top: 1px solid rgba(64, 158, 255, 0.1);
}

/* ===== Element UI 覆盖样式 ===== */
:deep(.el-input__wrapper) {
  background: rgba(0, 0, 0, 0.3);
  border: 1px solid rgba(64, 158, 255, 0.2);
  box-shadow: none;
  padding: 0 6px;
  height: 28px;
}

:deep(.el-input__inner) {
  color: #fff;
  font-size: 11px;
  height: 28px;
}

:deep(.el-select .el-input__inner) {
  color: #fff;
}

:deep(.el-button--small) {
  font-size: 11px;
  padding: 5px 10px;
  height: 28px;
}

:deep(.el-tag) {
  font-size: 10px;
  padding: 0 6px;
  height: 20px;
  line-height: 20px;
}

:deep(.el-tag--small) {
  font-size: 9px;
  padding: 0 4px;
  height: 18px;
  line-height: 18px;
}

:deep(.el-checkbox__label) {
  color: #8a9bb5;
  font-size: 11px;
}

:deep(.el-table) {
  --el-table-bg-color: transparent;
  --el-table-tr-bg-color: transparent;
  --el-table-header-bg-color: rgba(0, 20, 40, 0.6);
  --el-table-row-hover-bg-color: rgba(64, 158, 255, 0.1);
  --el-table-border-color: rgba(64, 158, 255, 0.1);
  --el-table-text-color: #e0f7ff;
  --el-table-header-text-color: #a0d0ff;
  font-size: 11px;
}

:deep(.el-table th),
:deep(.el-table tr) {
  background-color: transparent !important;
}

:deep(.el-pagination) {
  --el-pagination-text-color: #8a9bb5;
  --el-pagination-button-bg-color: transparent;
}

:deep(.el-pagination .btn-prev),
:deep(.el-pagination .btn-next),
:deep(.el-pagination .el-pager li) {
  background-color: transparent !important;
  color: #8a9bb5;
}

:deep(.el-pagination .el-pager li.is-active) {
  color: #00ffff;
  font-weight: 600;
}

/* ===== 滚动条样式 ===== */
::-webkit-scrollbar {
  width: 4px;
  height: 4px;
}

::-webkit-scrollbar-track {
  background: rgba(0, 0, 0, 0.2);
}

::-webkit-scrollbar-thumb {
  background: rgba(64, 158, 255, 0.4);
  border-radius: 4px;
}

@keyframes pulse {
  0%, 100% { opacity: 1; }
  50% { opacity: 0.5; }
}

/* ===== 响应式 ===== */
@media (max-width: 1400px) {
  .stats-grid {
    grid-template-columns: repeat(3, 1fr);
  }

  .first-row-layout {
    grid-template-columns: 2fr 3.5fr 2fr;
  }
  
  .second-row-layout {
    grid-template-columns: 1.5fr 3fr;
  }
}

@media (max-width: 1200px) {
  .first-row-layout,
  .second-row-layout {
    grid-template-columns: 1fr;
    overflow-y: auto;
    height: auto;
  }

  .col-left,
  .col-center,
  .col-right,
  .heatmap-left,
  .disposal-right {
    height: auto;
    min-height: 300px;
  }
}
</style>