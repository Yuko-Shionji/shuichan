<template>
  <div class="page-container law-enforcement-page">
    <div class="page-header">
      <div class="header-content">
        <h1 class="page-title">执法调度任务</h1>
        <p class="page-subtitle">智能调度 · 高效处置 · 全程可控 · 闭环管理</p>
      </div>
      <div class="header-actions">
        <el-button type="danger" :icon="Warning" @click="createFromViolation">从违规事件创建</el-button>
        <el-button type="primary" :icon="Plus" @click="createTask">新建任务</el-button>
        <el-button type="success" :icon="Download" @click="batchExport">批量导出</el-button>
        <el-button type="warning" :icon="Setting" @click="showSettingsDialog = true">调度设置</el-button>
        <el-button :icon="Refresh" @click="refreshData" :loading="loading">刷新</el-button>
      </div>
    </div>

    <div class="stats-grid">
      <div class="stat-item pending-stat" @click="drillDown('pending')">
        <div class="stat-icon">📋</div>
        <div class="stat-value">{{ pendingCount }}</div>
        <div class="stat-label">待派发任务</div>
        <div class="stat-trend warning">+{{ pendingTrend }}</div>
        <div class="stat-drill">点击查看详情</div>
      </div>
      <div class="stat-item processing-stat" @click="drillDown('processing')">
        <div class="stat-icon">🚔</div>
        <div class="stat-value">{{ processingCount }}</div>
        <div class="stat-label">进行中任务</div>
        <div class="stat-trend neutral">+{{ processingTrend }}</div>
        <div class="stat-drill">点击查看详情</div>
      </div>
      <div class="stat-item completed-stat" @click="drillDown('completed')">
        <div class="stat-icon">✅</div>
        <div class="stat-value">{{ completedCount }}</div>
        <div class="stat-label">本月完成数</div>
        <div class="stat-trend positive">+{{ completedTrend }}</div>
        <div class="stat-drill">点击查看详情</div>
      </div>
      <div class="stat-item rate-stat" @click="drillDown('rate')">
        <div class="stat-icon">📊</div>
        <div class="stat-value">{{ completionRate }}%</div>
        <div class="stat-label">任务完成率</div>
        <div class="stat-trend positive">+{{ rateTrend }}%</div>
        <div class="stat-drill">点击查看详情</div>
      </div>
      <div class="stat-item time-stat" @click="drillDown('time')">
        <div class="stat-icon">⏱️</div>
        <div class="stat-value">{{ avgTime }}h</div>
        <div class="stat-label">平均处置时间</div>
        <div class="stat-trend positive">-{{ timeTrend }}h</div>
        <div class="stat-drill">点击查看详情</div>
      </div>
    </div>

    <div class="main-content-grid">
      <div class="left-section">
        <div class="tech-card process-card">
          <div class="card-header">
            <h3>📋 全流程闭环调度</h3>
            <div class="card-actions">
              <el-select v-model="processFilter" size="small" style="width: 120px;" @change="filterProcess">
                <el-option label="全部流程" value="all" />
                <el-option label="待派发" value="pending" />
                <el-option label="进行中" value="processing" />
                <el-option label="已完成" value="completed" />
              </el-select>
              <el-button size="small" type="primary" :icon="View" @click="viewFullProcess">全屏查看</el-button>
            </div>
          </div>
          <div class="card-body">
            <div class="process-timeline-container">
              <div class="timeline-header">
                <div class="timeline-title">当前任务: {{ currentTask.code }}</div>
                <div class="timeline-status">
                  <el-tag :type="getStatusType(currentTask.status)" effect="dark">{{ currentTask.status }}</el-tag>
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

              <div class="process-detail-panel">
                <div class="detail-header">
                  <span class="detail-title">执行详情</span>
                  <el-button size="small" type="primary" text @click="showAllRecords">查看全部记录</el-button>
                </div>
                <div class="detail-timeline">
                  <div class="timeline-item" v-for="record in currentTaskRecords" :key="record.id">
                    <div class="timeline-dot" :class="record.type"></div>
                    <div class="timeline-content">
                      <div class="record-header">
                        <span class="record-title">{{ record.title }}</span>
                        <span class="record-time">{{ record.time }}</span>
                      </div>
                      <div class="record-desc">{{ record.description }}</div>
                      <div class="record-person" v-if="record.person">执行人: {{ record.person }}</div>
                    </div>
                  </div>
                </div>
              </div>
            </div>
          </div>
        </div>

        <div class="tech-card task-list-card">
          <div class="card-header">
            <h3>📝 执法任务列表</h3>
            <div class="card-actions">
              <el-input v-model="taskSearch" placeholder="搜索任务..." size="small" style="width: 160px;" clearable>
                <template #prefix>
                  <el-icon><Search /></el-icon>
                </template>
              </el-input>
              <el-select v-model="taskStatusFilter" size="small" style="width: 100px;">
                <el-option label="全部" value="all" />
                <el-option label="待派发" value="pending" />
                <el-option label="进行中" value="processing" />
                <el-option label="已完成" value="completed" />
                <el-option label="已超时" value="timeout" />
              </el-select>
            </div>
          </div>
          <div class="card-body">
            <el-table :data="filteredTasks" class="task-table" @selection-change="handleSelectionChange" stripe>
              <el-table-column type="selection" width="45" />
              <el-table-column prop="code" label="编号" width="90">
                <template #default="scope">
                  <span class="task-code">{{ scope.row.code }}</span>
                </template>
              </el-table-column>
              <el-table-column prop="name" label="任务名称" min-width="150">
                <template #default="scope">
                  <div class="task-name-cell">
                    <span class="task-name">{{ scope.row.name }}</span>
                    <span class="task-source" v-if="scope.row.source">来源: {{ scope.row.source }}</span>
                  </div>
                </template>
              </el-table-column>
              <el-table-column prop="target" label="执法对象" width="120">
                <template #default="scope">
                  <div class="target-cell">
                    <div class="target-name">{{ scope.row.target }}</div>
                    <div class="target-location">{{ scope.row.location }}</div>
                  </div>
                </template>
              </el-table-column>
              <el-table-column prop="type" label="类型" width="90">
                <template #default="scope">
                  <el-tag :type="getTypeTag(scope.row.type)" size="small">{{ scope.row.type }}</el-tag>
                </template>
              </el-table-column>
              <el-table-column prop="priority" label="优先级" width="70">
                <template #default="scope">
                  <div class="priority-badge" :class="getPriorityClass(scope.row.priority)">
                    {{ scope.row.priority }}
                  </div>
                </template>
              </el-table-column>
              <el-table-column prop="status" label="状态" width="80">
                <template #default="scope">
                  <el-tag :type="getStatusTag(scope.row.status)" size="small" effect="dark">
                    {{ scope.row.status }}
                  </el-tag>
                </template>
              </el-table-column>
              <el-table-column label="操作" width="200" fixed="right">
                <template #default="scope">
                  <div class="action-buttons">
                    <el-button size="small" type="primary" text @click="viewTask(scope.row)">详情</el-button>
                    <el-button size="small" type="success" text @click="dispatchTask(scope.row)"
                               v-if="scope.row.status === '待派发'">派发</el-button>
                    <el-button size="small" type="warning" text @click="monitorTask(scope.row)"
                               v-if="scope.row.status === '进行中'">监控</el-button>
                    <el-button size="small" type="success" text @click="completeTask(scope.row)"
                               v-if="scope.row.status === '进行中'">完成</el-button>
                    <el-button size="small" type="info" text @click="archiveTask(scope.row)"
                               v-if="scope.row.status === '已完成'">归档</el-button>
                  </div>
                </template>
              </el-table-column>
            </el-table>

            <div class="batch-actions">
              <span class="selected-count" v-if="selectedTasks.length > 0">
                已选择 {{ selectedTasks.length }} 项
              </span>
              <el-button type="primary" :icon="VideoPlay" @click="batchDispatch" :disabled="!canBatchDispatch">
                批量派发
              </el-button>
              <el-button type="success" :icon="Check" @click="batchComplete" :disabled="!canBatchComplete">
                批量完成
              </el-button>
              <el-button type="warning" :icon="Clock" @click="batchDelay" :disabled="selectedTasks.length === 0">
                批量延迟
              </el-button>
              <el-button type="danger" :icon="Delete" @click="batchCancel" :disabled="selectedTasks.length === 0">
                批量取消
              </el-button>
            </div>
          </div>
        </div>
      </div>

      <div class="right-section">
        <div class="tech-card resource-card">
          <div class="card-header">
            <h3>🚢 执法资源实时调度</h3>
            <div class="card-actions">
              <el-select v-model="resourceFilter" size="small" style="width: 100px;">
                <el-option label="全部" value="all" />
                <el-option label="执法船" value="ship" />
                <el-option label="执法车" value="car" />
                <el-option label="无人机" value="drone" />
              </el-select>
              <el-button size="small" :icon="Refresh" @click="refreshResources">刷新</el-button>
            </div>
          </div>
          <div class="card-body">
            <div class="resource-map-container">
              <div class="resource-map">
                <div class="map-grid"></div>
                <div v-for="resource in filteredResources" :key="resource.id"
                     class="resource-marker"
                     :class="[resource.type, resource.status]"
                     :style="{ left: resource.x + '%', top: resource.y + '%' }"
                     @click="showResourceDetail(resource)">
                  <div class="marker-icon">{{ getResourceIcon(resource.type) }}</div>
                  <div class="marker-pulse" v-if="resource.status === '作业中'"></div>
                  <div class="marker-label">{{ resource.name }}</div>
                </div>
              </div>
              <div class="map-legend">
                <div class="legend-item"><span class="legend-dot idle"></span>空闲</div>
                <div class="legend-item"><span class="legend-dot working"></span>作业中</div>
                <div class="legend-item"><span class="legend-dot maintenance"></span>维护中</div>
              </div>
            </div>

            <div class="resource-list">
              <div class="resource-item" v-for="resource in filteredResources.slice(0, 4)" :key="resource.id"
                   :class="{ selected: selectedResource === resource.id }"
                   @click="selectResource(resource)">
                <div class="resource-icon">{{ getResourceIcon(resource.type) }}</div>
                <div class="resource-info">
                  <div class="resource-name">{{ resource.name }}</div>
                  <div class="resource-meta">
                    <span class="meta-item">{{ resource.location }}</span>
                    <span class="meta-item">{{ resource.personnel }}人</span>
                  </div>
                </div>
                <div class="resource-status-badge" :class="resource.status">
                  {{ resource.status }}
                </div>
              </div>
            </div>
          </div>
        </div>

        <div class="tech-card heatmap-card">
          <div class="card-header">
            <h3>🔥 执法任务热力图</h3>
            <div class="card-actions">
              <el-select v-model="heatmapType" size="small" style="width: 100px;">
                <el-option label="任务频率" value="frequency" />
                <el-option label="违规热点" value="violation" />
                <el-option label="响应时间" value="response" />
              </el-select>
            </div>
          </div>
          <div class="card-body">
            <div class="heatmap-container">
              <div class="heatmap-grid">
                <div v-for="(cell, index) in heatmapCells" :key="index"
                     class="heatmap-cell"
                     :class="getHeatLevel(cell.value)"
                     :style="{ backgroundColor: getHeatColor(cell.value) }"
                     @click="filterByHeatArea(cell)">
                  <div class="cell-value" v-if="cell.value > 0">{{ cell.value }}</div>
                </div>
              </div>
              <div class="heatmap-legend">
                <span class="legend-label">低</span>
                <div class="legend-gradient"></div>
                <span class="legend-label">高</span>
              </div>
            </div>
            <div class="heatmap-stats">
              <div class="heat-stat-item">
                <span class="heat-label">高频区域</span>
                <span class="heat-value">{{ highFreqAreas }}个</span>
              </div>
              <div class="heat-stat-item">
                <span class="heat-label">重点关注</span>
                <span class="heat-value warning">{{ focusAreas }}个</span>
              </div>
            </div>
          </div>
        </div>

        <div class="tech-card chart-card">
          <div class="card-header">
            <h3>📈 执法类型占比</h3>
            <div class="card-actions">
              <el-select v-model="chartPeriod" size="small" style="width: 80px;">
                <el-option label="本月" value="month" />
                <el-option label="本季" value="quarter" />
                <el-option label="本年" value="year" />
              </el-select>
            </div>
          </div>
          <div class="card-body">
            <div ref="typeChartRef" class="type-chart"></div>
            <div class="type-legend">
              <div class="legend-item" v-for="item in violationTypes" :key="item.type"
                   @click="filterByType(item.type)">
                <span class="legend-color" :style="{ backgroundColor: item.color }"></span>
                <span class="legend-text">{{ item.type }}</span>
                <span class="legend-count">{{ item.count }}</span>
              </div>
            </div>
          </div>
        </div>

        <div class="tech-card trend-card">
          <div class="card-header">
            <h3>📊 任务完成趋势</h3>
          </div>
          <div class="card-body">
            <div ref="trendChartRef" class="trend-chart"></div>
          </div>
        </div>
      </div>
    </div>

    <el-dialog v-model="showTaskDetailDialog" title="任务详情" width="800px" class="tech-dialog">
      <div class="task-detail-content" v-if="currentDetailTask">
        <div class="detail-section">
          <div class="section-title">基本信息</div>
          <el-descriptions :column="2" border>
            <el-descriptions-item label="任务编号">{{ currentDetailTask.code }}</el-descriptions-item>
            <el-descriptions-item label="任务名称">{{ currentDetailTask.name }}</el-descriptions-item>
            <el-descriptions-item label="执法对象">{{ currentDetailTask.target }}</el-descriptions-item>
            <el-descriptions-item label="所在位置">{{ currentDetailTask.location }}</el-descriptions-item>
            <el-descriptions-item label="执法类型">{{ currentDetailTask.type }}</el-descriptions-item>
            <el-descriptions-item label="优先级">
              <el-tag :type="getPriorityTag(currentDetailTask.priority)">{{ currentDetailTask.priority }}</el-tag>
            </el-descriptions-item>
            <el-descriptions-item label="执法人员">{{ currentDetailTask.assignee || '待分配' }}</el-descriptions-item>
            <el-descriptions-item label="截止时间">{{ currentDetailTask.deadline }}</el-descriptions-item>
          </el-descriptions>
        </div>
        <div class="detail-section">
          <div class="section-title">处置流程</div>
          <div class="process-steps">
            <el-steps :active="getTaskProgress(currentDetailTask.status)" align-center>
              <el-step title="创建" :description="currentDetailTask.createTime" />
              <el-step title="派发" :description="currentDetailTask.dispatchTime || '待派发'" />
              <el-step title="执行" :description="currentDetailTask.executeTime || '待执行'" />
              <el-step title="完成" :description="currentDetailTask.completeTime || '待完成'" />
              <el-step title="归档" :description="currentDetailTask.archiveTime || '待归档'" />
            </el-steps>
          </div>
        </div>
      </div>
      <template #footer>
        <el-button @click="showTaskDetailDialog = false">关闭</el-button>
        <el-button type="primary" @click="editTask(currentDetailTask)">编辑</el-button>
      </template>
    </el-dialog>

    <el-dialog v-model="showDispatchDialog" title="任务派发" width="600px" class="tech-dialog">
      <div class="dispatch-content">
        <div class="dispatch-task-info">
          <span class="label">任务:</span>
          <span class="value">{{ dispatchTaskData?.name }}</span>
        </div>
        <el-form :model="dispatchForm" label-width="100px">
          <el-form-item label="执法人员">
            <el-select v-model="dispatchForm.assignee" placeholder="选择执法人员" style="width: 100%;">
              <el-option v-for="person in availablePersons" :key="person.id" :label="person.name" :value="person.id">
                <span>{{ person.name }}</span>
                <span style="color: #999; margin-left: 10px;">{{ person.status }}</span>
              </el-option>
            </el-select>
          </el-form-item>
          <el-form-item label="执法资源">
            <el-select v-model="dispatchForm.resource" placeholder="选择执法资源" style="width: 100%;">
              <el-option v-for="res in availableResources" :key="res.id" :label="res.name" :value="res.id">
                <span>{{ res.name }}</span>
                <span style="color: #999; margin-left: 10px;">{{ res.status }}</span>
              </el-option>
            </el-select>
          </el-form-item>
          <el-form-item label="截止时间">
            <el-date-picker v-model="dispatchForm.deadline" type="datetime" placeholder="选择截止时间" style="width: 100%;" />
          </el-form-item>
          <el-form-item label="备注">
            <el-input v-model="dispatchForm.remark" type="textarea" :rows="3" placeholder="输入备注信息" />
          </el-form-item>
        </el-form>
      </div>
      <template #footer>
        <el-button @click="showDispatchDialog = false">取消</el-button>
        <el-button type="primary" @click="confirmDispatch">确认派发</el-button>
      </template>
    </el-dialog>

    <el-dialog v-model="showSettingsDialog" title="执法调度设置" width="700px" class="tech-dialog">
      <div class="settings-content">
        <div class="settings-section">
          <div class="section-title">任务分配规则</div>
          <el-form :model="settingsForm" label-width="120px">
            <el-form-item label="优先级规则">
              <el-select v-model="settingsForm.priorityRule" style="width: 200px;">
                <el-option label="紧急程度优先" value="urgency" />
                <el-option label="距离优先" value="distance" />
                <el-option label="时间优先" value="time" />
                <el-option label="综合评分" value="composite" />
              </el-select>
            </el-form-item>
            <el-form-item label="自动任务分配">
              <el-switch v-model="settingsForm.autoAssignment" />
              <span class="form-hint">开启后系统将自动分配最优执法资源</span>
            </el-form-item>
            <el-form-item label="实时位置跟踪">
              <el-switch v-model="settingsForm.realTimeTracking" />
            </el-form-item>
          </el-form>
        </div>
        <div class="settings-section">
          <div class="section-title">预警设置</div>
          <el-form :model="settingsForm" label-width="120px">
            <el-form-item label="超时预警阈值">
              <el-input-number v-model="settingsForm.timeoutThreshold" :min="1" :max="24" />
              <span class="form-unit">小时</span>
            </el-form-item>
            <el-form-item label="任务完成标准">
              <el-select v-model="settingsForm.completionStandard" style="width: 200px;">
                <el-option label="现场确认" value="onsite" />
                <el-option label="照片确认" value="photo" />
                <el-option label="视频确认" value="video" />
                <el-option label="综合确认" value="composite" />
              </el-select>
            </el-form-item>
          </el-form>
        </div>
        <div class="settings-preview">
          <div class="preview-title">设置影响预览</div>
          <div class="preview-content">
            <div class="preview-item">
              <span class="preview-label">预计可优化派发时间:</span>
              <span class="preview-value positive">-15%</span>
            </div>
            <div class="preview-item">
              <span class="preview-label">预计任务完成率提升:</span>
              <span class="preview-value positive">+8%</span>
            </div>
          </div>
        </div>
      </div>
      <template #footer>
        <el-button @click="showSettingsDialog = false">取消</el-button>
        <el-button type="primary" @click="saveSettings">保存设置</el-button>
      </template>
    </el-dialog>

    <el-dialog v-model="showViolationLinkDialog" title="从违规事件创建" width="700px" class="tech-dialog">
      <div class="violation-link-content">
        <div class="violation-list">
          <div class="violation-item" v-for="violation in availableViolations" :key="violation.id"
               :class="{ selected: selectedViolation === violation.id }"
               @click="selectedViolation = violation.id">
            <div class="violation-header">
              <span class="violation-code">{{ violation.code }}</span>
              <el-tag :type="getViolationLevelType(violation.level)" size="small">{{ violation.level }}</el-tag>
            </div>
            <div class="violation-body">
              <div class="violation-type">{{ violation.type }}</div>
              <div class="violation-target">{{ violation.target }}</div>
              <div class="violation-time">{{ violation.time }}</div>
            </div>
          </div>
        </div>
      </div>
      <template #footer>
        <el-button @click="showViolationLinkDialog = false">取消</el-button>
        <el-button type="primary" @click="createFromSelectedViolation" :disabled="!selectedViolation">创建执法任务</el-button>
      </template>
    </el-dialog>

    <el-dialog v-model="showBatchResultDialog" title="批量操作结果" width="500px" class="tech-dialog">
      <div class="batch-result-content">
        <div class="result-icon" :class="batchResult.success ? 'success' : 'warning'">
          {{ batchResult.success ? '✅' : '⚠️' }}
        </div>
        <div class="result-message">{{ batchResult.message }}</div>
        <div class="result-details" v-if="batchResult.details.length > 0">
          <div class="detail-item" v-for="(detail, index) in batchResult.details" :key="index" :class="detail.type">
            <span class="detail-icon">{{ detail.type === 'success' ? '✓' : '✗' }}</span>
            <span class="detail-text">{{ detail.text }}</span>
          </div>
        </div>
      </div>
      <template #footer>
        <el-button type="primary" @click="showBatchResultDialog = false">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted, onUnmounted, nextTick } from 'vue'
import { Plus, Download, Setting, Refresh, Search, View, Warning, VideoPlay, Check, Clock, Delete } from '@element-plus/icons-vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import * as echarts from 'echarts'

const loading = ref(false)
const taskSearch = ref('')
const taskStatusFilter = ref('all')
const processFilter = ref('all')
const resourceFilter = ref('all')
const heatmapType = ref('frequency')
const chartPeriod = ref('month')
const selectedTasks = ref([])
const selectedResource = ref(null)
const selectedViolation = ref(null)

const showTaskDetailDialog = ref(false)
const showDispatchDialog = ref(false)
const showSettingsDialog = ref(false)
const showViolationLinkDialog = ref(false)
const showBatchResultDialog = ref(false)

const currentDetailTask = ref(null)
const dispatchTaskData = ref(null)

const typeChartRef = ref(null)
const trendChartRef = ref(null)
let typeChart = null
let trendChart = null

const pendingCount = ref(8)
const processingCount = ref(24)
const completedCount = ref(156)
const completionRate = ref(88)
const avgTime = ref(3.2)
const pendingTrend = ref(2)
const processingTrend = ref(3)
const completedTrend = ref(18)
const rateTrend = ref(3.2)
const timeTrend = ref(0.5)
const highFreqAreas = ref(5)
const focusAreas = ref(3)

const currentTask = reactive({
  code: 'LE-20240115-001',
  status: '进行中',
  name: '违规超密度养殖处置'
})

const processNodes = reactive([
  { id: 1, title: '创建', icon: '📝', completed: true, current: false, time: '09:30', person: '系统' },
  { id: 2, title: '派发', icon: '📤', completed: true, current: false, time: '09:35', person: '张调度员' },
  { id: 3, title: '监控', icon: '👁️', completed: false, current: true, time: '进行中', person: '王执法员' },
  { id: 4, title: '处置', icon: '🔧', completed: false, current: false, time: '待执行', person: '' },
  { id: 5, title: '归档', icon: '📁', completed: false, current: false, time: '待执行', person: '' }
])

const currentTaskRecords = reactive([
  { id: 1, title: '任务创建', description: '从违规事件自动生成执法任务', time: '09:30', type: 'create', person: '系统' },
  { id: 2, title: '任务派发', description: '已派发给王执法员，分配执法船01号', time: '09:35', type: 'dispatch', person: '张调度员' },
  { id: 3, title: '到达现场', description: '执法人员已到达恒兴惠州养殖场', time: '10:15', type: 'arrive', person: '王执法员' },
  { id: 4, title: '现场取证', description: '已完成现场拍照和视频记录', time: '10:45', type: 'evidence', person: '王执法员' }
])

const tasks = reactive([
  { id: 1, code: 'LE-001', name: '违规超密度养殖处置', target: '恒兴惠州养殖场', location: '惠州海域', type: '超密度养殖', priority: '紧急', assignee: '王执法员', deadline: '2024-01-15 18:00', status: '进行中', source: '违规事件', createTime: '2024-01-15 09:30', dispatchTime: '2024-01-15 09:35', executeTime: '2024-01-15 10:00' },
  { id: 2, code: 'LE-002', name: '非法捕捞巡查', target: '太二河源渔船', location: '河源水域', type: '非法捕捞', priority: '高', assignee: '李执法员', deadline: '2024-01-15 17:00', status: '进行中', source: '预警联动', createTime: '2024-01-15 08:00', dispatchTime: '2024-01-15 08:15', executeTime: '2024-01-15 09:00' },
  { id: 3, code: 'LE-003', name: '水域污染调查', target: '恒兴南沙养殖场', location: '南沙海域', type: '水域污染', priority: '紧急', assignee: '', deadline: '2024-01-16 12:00', status: '待派发', source: '人工创建', createTime: '2024-01-15 10:00' },
  { id: 4, code: 'LE-004', name: '养殖证核查', target: '太二佛山养殖场', location: '佛山海域', type: '证件核查', priority: '中', assignee: '张执法员', deadline: '2024-01-14 16:00', status: '已完成', source: '预警联动', createTime: '2024-01-14 09:00', dispatchTime: '2024-01-14 09:30', executeTime: '2024-01-14 10:00', completeTime: '2024-01-14 15:30' },
  { id: 5, code: 'LE-005', name: '违禁药品检查', target: '恒兴番禺渔药店', location: '番禺市区', type: '药品违规', priority: '高', assignee: '赵执法员', deadline: '2024-01-15 15:00', status: '已超时', source: '违规事件', createTime: '2024-01-15 07:00', dispatchTime: '2024-01-15 07:30', executeTime: '2024-01-15 08:00' },
  { id: 6, code: 'LE-006', name: '养殖废弃物处置', target: '太二肇庆养殖场', location: '肇庆北区', type: '环保违规', priority: '中', assignee: '刘执法员', deadline: '2024-01-16 14:00', status: '进行中', source: '人工创建', createTime: '2024-01-15 11:00', dispatchTime: '2024-01-15 11:30', executeTime: '2024-01-15 12:00' },
  { id: 7, code: 'LE-007', name: '海域占用核查', target: '恒兴珠海养殖户', location: '珠海东区', type: '海域违规', priority: '低', assignee: '', deadline: '2024-01-17 10:00', status: '待派发', source: '预警联动', createTime: '2024-01-15 14:00' },
  { id: 8, code: 'LE-008', name: '养殖密度复查', target: '太二河源养殖场', location: '河源南区', type: '超密度养殖', priority: '高', assignee: '陈执法员', deadline: '2024-01-13 18:00', status: '已完成', source: '违规事件', createTime: '2024-01-13 09:00', dispatchTime: '2024-01-13 09:30', executeTime: '2024-01-13 10:00', completeTime: '2024-01-13 17:00', archiveTime: '2024-01-13 18:00' }
])

const resources = reactive([
  { id: 1, name: '执法船01号', type: 'ship', personnel: 4, location: '霞浦港口', status: '作业中', task: 'LE-001', freeTime: '18:30', x: 25, y: 30 },
  { id: 2, name: '执法车01号', type: 'car', personnel: 3, location: '蕉城区', status: '空闲', task: null, freeTime: '立即', x: 45, y: 50 },
  { id: 3, name: '无人机01号', type: 'drone', personnel: 1, location: '福鼎海域', status: '作业中', task: 'LE-002', freeTime: '17:00', x: 70, y: 35 },
  { id: 4, name: '执法船02号', type: 'ship', personnel: 5, location: '福安港口', status: '维护中', task: null, freeTime: '明日', x: 60, y: 70 },
  { id: 5, name: '执法车02号', type: 'car', personnel: 2, location: '霞浦县', status: '作业中', task: 'LE-006', freeTime: '16:00', x: 35, y: 45 },
  { id: 6, name: '无人机02号', type: 'drone', personnel: 1, location: '蕉城北区', status: '空闲', task: null, freeTime: '立即', x: 55, y: 25 }
])

const violationTypes = reactive([
  { type: '超密度养殖', count: 45, color: '#ff6b6b' },
  { type: '非法捕捞', count: 32, color: '#ffd93d' },
  { type: '水域污染', count: 28, color: '#6bcb77' },
  { type: '证件违规', count: 24, color: '#4d96ff' },
  { type: '药品违规', count: 18, color: '#9b59b6' },
  { type: '环保违规', count: 15, color: '#e17055' },
  { type: '海域占用', count: 12, color: '#00b894' }
])

const heatmapCells = reactive([])
for (let i = 0; i < 36; i++) {
  heatmapCells.push({ value: Math.floor(Math.random() * 10), area: `区域${i + 1}` })
}

const availablePersons = reactive([
  { id: 1, name: '王执法员', status: '作业中' },
  { id: 2, name: '李执法员', status: '作业中' },
  { id: 3, name: '张执法员', status: '空闲' },
  { id: 4, name: '赵执法员', status: '空闲' },
  { id: 5, name: '刘执法员', status: '作业中' },
  { id: 6, name: '陈执法员', status: '空闲' }
])

const availableResources = reactive([
  { id: 1, name: '执法船01号', status: '作业中' },
  { id: 2, name: '执法车01号', status: '空闲' },
  { id: 3, name: '无人机01号', status: '作业中' },
  { id: 6, name: '无人机02号', status: '空闲' }
])

const availableViolations = reactive([
  { id: 1, code: 'VIO-20240115-001', type: '超密度养殖', level: '严重', target: '恒兴惠州养殖场', time: '2024-01-15 09:00' },
  { id: 2, code: 'VIO-20240115-002', type: '非法捕捞', level: '一般', target: '太二河源渔船', time: '2024-01-15 08:30' },
  { id: 3, code: 'VIO-20240115-003', type: '水域污染', level: '严重', target: '恒兴南沙养殖场', time: '2024-01-15 10:00' }
])

const dispatchForm = reactive({
  assignee: '',
  resource: '',
  deadline: '',
  remark: ''
})

const settingsForm = reactive({
  priorityRule: 'urgency',
  autoAssignment: true,
  realTimeTracking: true,
  timeoutThreshold: 6,
  completionStandard: 'composite'
})

const batchResult = reactive({
  success: true,
  message: '',
  details: []
})

const filteredTasks = computed(() => {
  let result = tasks
  if (taskSearch.value) {
    const search = taskSearch.value.toLowerCase()
    result = result.filter(t => 
      t.code.toLowerCase().includes(search) ||
      t.name.toLowerCase().includes(search) ||
      t.target.toLowerCase().includes(search)
    )
  }
  if (taskStatusFilter.value !== 'all') {
    const statusMap = { pending: '待派发', processing: '进行中', completed: '已完成', timeout: '已超时' }
    result = result.filter(t => t.status === statusMap[taskStatusFilter.value])
  }
  return result
})

const filteredResources = computed(() => {
  if (resourceFilter.value === 'all') return resources
  return resources.filter(r => r.type === resourceFilter.value)
})

const canBatchDispatch = computed(() => {
  return selectedTasks.value.some(t => t.status === '待派发')
})

const canBatchComplete = computed(() => {
  return selectedTasks.value.some(t => t.status === '进行中')
})

const getTypeTag = (type) => {
  const map = { '超密度养殖': 'danger', '非法捕捞': 'warning', '水域污染': 'primary', '证件核查': 'info', '药品违规': 'success', '环保违规': 'warning', '海域违规': 'info' }
  return map[type] || 'default'
}

const getPriorityClass = (priority) => {
  const map = { '紧急': 'critical', '高': 'high', '中': 'medium', '低': 'low' }
  return map[priority] || 'normal'
}

const getPriorityTag = (priority) => {
  const map = { '紧急': 'danger', '高': 'warning', '中': 'primary', '低': 'info' }
  return map[priority] || 'info'
}

const getStatusTag = (status) => {
  const map = { '待派发': 'info', '进行中': 'warning', '已完成': 'success', '已超时': 'danger' }
  return map[status] || 'default'
}

const getStatusType = (status) => {
  const map = { '待派发': 'info', '进行中': 'warning', '已完成': 'success', '已超时': 'danger' }
  return map[status] || 'info'
}

const getResourceIcon = (type) => {
  const map = { ship: '🚢', car: '🚗', drone: '🛸', person: '👤' }
  return map[type] || '📍'
}

const getHeatLevel = (value) => {
  if (value >= 8) return 'level-5'
  if (value >= 6) return 'level-4'
  if (value >= 4) return 'level-3'
  if (value >= 2) return 'level-2'
  return 'level-1'
}

const getHeatColor = (value) => {
  if (value >= 8) return '#ff4757'
  if (value >= 6) return '#ff6b81'
  if (value >= 4) return '#ffa502'
  if (value >= 2) return '#7bed9f'
  return '#2ed573'
}

const getTaskProgress = (status) => {
  const map = { '待派发': 1, '进行中': 3, '已完成': 4, '已超时': 3 }
  return map[status] || 0
}

const getViolationLevelType = (level) => {
  const map = { '严重': 'danger', '一般': 'warning', '轻微': 'info' }
  return map[level] || 'info'
}

const handleSelectionChange = (selection) => {
  selectedTasks.value = selection
}

const drillDown = (type) => {
  if (type === 'pending') taskStatusFilter.value = 'pending'
  else if (type === 'processing') taskStatusFilter.value = 'processing'
  else if (type === 'completed') taskStatusFilter.value = 'completed'
  else if (type === 'rate') {
    taskStatusFilter.value = 'all'
    ElMessage.info('显示任务完成率分析')
  } else if (type === 'time') {
    ElMessage.info('显示处置时间分析')
  }
}

const filterProcess = () => {
  ElMessage.success(`筛选流程: ${processFilter.value}`)
}

const viewFullProcess = () => {
  ElMessage.info('全屏查看流程')
}

const showNodeDetail = (node) => {
  ElMessage.info(`查看节点详情: ${node.title}`)
}

const showAllRecords = () => {
  ElMessage.info('查看全部执行记录')
}

const viewTask = (task) => {
  currentDetailTask.value = task
  showTaskDetailDialog.value = true
}

const dispatchTask = (task) => {
  dispatchTaskData.value = task
  dispatchForm.assignee = ''
  dispatchForm.resource = ''
  dispatchForm.deadline = task.deadline
  dispatchForm.remark = ''
  showDispatchDialog.value = true
}

const confirmDispatch = () => {
  if (!dispatchForm.assignee) {
    ElMessage.warning('请选择执法人员')
    return
  }
  showDispatchDialog.value = false
  ElMessage.success(`任务 ${dispatchTaskData.value.code} 已派发`)
}

const monitorTask = (task) => {
  ElMessage.info(`监控任务: ${task.name}`)
}

const completeTask = (task) => {
  ElMessageBox.confirm(`确认完成任务 ${task.code}?`, '确认完成', {
    confirmButtonText: '确认',
    cancelButtonText: '取消',
    type: 'success'
  }).then(() => {
    task.status = '已完成'
    ElMessage.success(`任务 ${task.code} 已完成`)
  }).catch(() => {})
}

const archiveTask = (task) => {
  ElMessageBox.confirm(`确认归档任务 ${task.code}?`, '确认归档', {
    confirmButtonText: '确认',
    cancelButtonText: '取消',
    type: 'info'
  }).then(() => {
    ElMessage.success(`任务 ${task.code} 已归档`)
  }).catch(() => {})
}

const editTask = (task) => {
  ElMessage.info(`编辑任务: ${task.code}`)
}

const createTask = () => {
  ElMessageBox.prompt('请输入任务名称', '新建执法任务', {
    confirmButtonText: '创建',
    cancelButtonText: '取消'
  }).then(({ value }) => {
    if (value) {
      ElMessage.success(`执法任务"${value}"已创建`)
    }
  }).catch(() => {})
}

const createFromViolation = () => {
  showViolationLinkDialog.value = true
}

const createFromSelectedViolation = () => {
  showViolationLinkDialog.value = false
  ElMessage.success('已从违规事件创建执法任务')
}

const batchExport = () => {
  ElMessage.success('批量导出成功')
}

const batchDispatch = () => {
  const pendingTasks = selectedTasks.value.filter(t => t.status === '待派发')
  if (pendingTasks.length === 0) {
    ElMessage.warning('请选择待派发的任务')
    return
  }
  batchResult.success = true
  batchResult.message = `成功派发 ${pendingTasks.length} 条任务`
  batchResult.details = pendingTasks.map(t => ({ type: 'success', text: `${t.code} 派发成功` }))
  showBatchResultDialog.value = true
}

const batchComplete = () => {
  const processingTasks = selectedTasks.value.filter(t => t.status === '进行中')
  if (processingTasks.length === 0) {
    ElMessage.warning('请选择进行中的任务')
    return
  }
  batchResult.success = true
  batchResult.message = `成功完成 ${processingTasks.length} 条任务`
  batchResult.details = processingTasks.map(t => ({ type: 'success', text: `${t.code} 完成成功` }))
  showBatchResultDialog.value = true
}

const batchDelay = () => {
  if (selectedTasks.value.length === 0) {
    ElMessage.warning('请选择任务')
    return
  }
  batchResult.success = true
  batchResult.message = `成功延迟 ${selectedTasks.value.length} 条任务`
  batchResult.details = selectedTasks.value.map(t => ({ type: 'success', text: `${t.code} 延迟成功` }))
  showBatchResultDialog.value = true
}

const batchCancel = () => {
  if (selectedTasks.value.length === 0) {
    ElMessage.warning('请选择任务')
    return
  }
  ElMessageBox.confirm(`确定取消选中的 ${selectedTasks.value.length} 条任务吗？`, '批量取消', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(() => {
    batchResult.success = true
    batchResult.message = `成功取消 ${selectedTasks.value.length} 条任务`
    batchResult.details = selectedTasks.value.map(t => ({ type: 'success', text: `${t.code} 取消成功` }))
    showBatchResultDialog.value = true
  }).catch(() => {})
}

const refreshResources = () => {
  ElMessage.success('资源状态已刷新')
}

const showResourceDetail = (resource) => {
  ElMessage.info(`查看资源: ${resource.name}`)
}

const selectResource = (resource) => {
  selectedResource.value = resource.id
}

const filterByHeatArea = (cell) => {
  ElMessage.info(`筛选区域: ${cell.area}`)
}

const filterByType = (type) => {
  taskSearch.value = type
  ElMessage.info(`筛选类型: ${type}`)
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
  ElMessage.success('执法调度设置已保存')
}

const initCharts = () => {
  nextTick(() => {
    if (typeChartRef.value) {
      typeChart = echarts.init(typeChartRef.value)
      const option = {
        tooltip: { trigger: 'item', formatter: '{b}: {c} ({d}%)' },
        legend: { show: false },
        series: [{
          type: 'pie',
          radius: ['50%', '70%'],
          center: ['50%', '50%'],
          avoidLabelOverlap: false,
          itemStyle: { borderRadius: 6, borderColor: '#0a1628', borderWidth: 2 },
          label: { show: false },
          emphasis: {
            label: { show: true, fontSize: 14, fontWeight: 'bold', color: '#e0f7ff' }
          },
          data: violationTypes.map(v => ({ value: v.count, name: v.type, itemStyle: { color: v.color } }))
        }]
      }
      typeChart.setOption(option)
    }

    if (trendChartRef.value) {
      trendChart = echarts.init(trendChartRef.value)
      const trendOption = {
        tooltip: { trigger: 'axis' },
        grid: { left: '3%', right: '4%', bottom: '3%', top: '10%', containLabel: true },
        xAxis: {
          type: 'category',
          data: ['1月', '2月', '3月', '4月', '5月', '6月'],
          axisLine: { lineStyle: { color: 'rgba(160, 208, 255, 0.3)' } },
          axisLabel: { color: '#a0d0ff' }
        },
        yAxis: {
          type: 'value',
          axisLine: { lineStyle: { color: 'rgba(160, 208, 255, 0.3)' } },
          axisLabel: { color: '#a0d0ff' },
          splitLine: { lineStyle: { color: 'rgba(160, 208, 255, 0.1)' } }
        },
        series: [{
          name: '完成任务',
          type: 'line',
          smooth: true,
          data: [120, 132, 145, 162, 148, 156],
          lineStyle: { color: '#00ff88', width: 2 },
          areaStyle: { color: { type: 'linear', x: 0, y: 0, x2: 0, y2: 1, colorStops: [{ offset: 0, color: 'rgba(0, 255, 136, 0.3)' }, { offset: 1, color: 'rgba(0, 255, 136, 0)' }] } },
          itemStyle: { color: '#00ff88' }
        }, {
          name: '派发任务',
          type: 'line',
          smooth: true,
          data: [130, 140, 155, 170, 160, 165],
          lineStyle: { color: '#00a8e8', width: 2 },
          areaStyle: { color: { type: 'linear', x: 0, y: 0, x2: 0, y2: 1, colorStops: [{ offset: 0, color: 'rgba(0, 168, 232, 0.3)' }, { offset: 1, color: 'rgba(0, 168, 232, 0)' }] } },
          itemStyle: { color: '#00a8e8' }
        }]
      }
      trendChart.setOption(trendOption)
    }
  })
}

const handleResize = () => {
  typeChart?.resize()
  trendChart?.resize()
}

onMounted(() => {
  initCharts()
  window.addEventListener('resize', handleResize)
})

onUnmounted(() => {
  window.removeEventListener('resize', handleResize)
  typeChart?.dispose()
  trendChart?.dispose()
})
</script>

<style scoped>
@import '@/styles/page-styles.scss';

.law-enforcement-page {
  background: transparent;
  overflow: auto;
  padding: 24px;
  padding-bottom: 40px;
}

.stats-grid {
  display: grid;
  grid-template-columns: repeat(5, 1fr);
  gap: 24px;
  margin-bottom: 24px;
}

.stat-item {
  background: linear-gradient(135deg, rgba(0, 40, 80, 0.6), rgba(0, 60, 100, 0.4));
  border: 1px solid rgba(0, 150, 255, 0.2);
  border-radius: 12px;
  padding: 20px;
  cursor: pointer;
  transition: all 0.3s;
  position: relative;
  overflow: hidden;
}

.stat-item:hover {
  transform: translateY(-3px);
  border-color: rgba(0, 200, 255, 0.5);
  box-shadow: 0 8px 25px rgba(0, 150, 255, 0.2);
}

.stat-item::before {
  content: '';
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  height: 3px;
  background: linear-gradient(90deg, transparent, var(--stat-color, #00a8e8), transparent);
}

.pending-stat { --stat-color: #ffaa00; }
.processing-stat { --stat-color: #00a8e8; }
.completed-stat { --stat-color: #00ff88; }
.rate-stat { --stat-color: #6b5bff; }
.time-stat { --stat-color: #ff6b6b; }

.stat-icon {
  font-size: 28px;
  margin-bottom: 8px;
}

.stat-value {
  font-size: 28px;
  font-weight: 700;
  color: #00ffff;
  margin-bottom: 4px;
}

.stat-label {
  color: rgba(160, 208, 255, 0.8);
  font-size: 13px;
  margin-bottom: 8px;
}

.stat-trend {
  font-size: 12px;
  font-weight: 600;
}

.stat-trend.positive { color: #00ff88; }
.stat-trend.negative { color: #ff4d4f; }
.stat-trend.warning { color: #ffaa00; }
.stat-trend.neutral { color: #a0d0ff; }

.stat-drill {
  font-size: 11px;
  color: rgba(160, 208, 255, 0.5);
  margin-top: 8px;
  opacity: 0;
  transition: opacity 0.3s;
}

.stat-item:hover .stat-drill {
  opacity: 1;
}

.main-content-grid {
  display: grid;
  grid-template-columns: 1.5fr 1fr;
  gap: 24px;
}

.left-section, .right-section {
  display: flex;
  flex-direction: column;
  gap: 24px;
}

.process-card {
  min-height: 400px;
}

.process-timeline-container {
  height: 100%;
}

.timeline-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 24px;
  padding-bottom: 16px;
  border-bottom: 1px solid rgba(0, 150, 255, 0.2);
}

.timeline-title {
  color: #00ffff;
  font-size: 15px;
  font-weight: 600;
}

.process-flow-visual {
  display: flex;
  justify-content: space-between;
  align-items: flex-start;
  margin-bottom: 25px;
  padding: 20px 10px;
  background: rgba(0, 30, 60, 0.3);
  border-radius: 12px;
}

.flow-node {
  display: flex;
  flex-direction: column;
  align-items: center;
  position: relative;
  flex: 1;
  cursor: pointer;
  transition: transform 0.3s;
}

.flow-node:hover {
  transform: scale(1.05);
}

.node-connector {
  position: absolute;
  top: 25px;
  left: -50%;
  width: 100%;
  height: 2px;
}

.connector-line {
  height: 100%;
  background: rgba(160, 208, 255, 0.2);
  transition: background 0.3s;
}

.connector-line.active {
  background: linear-gradient(90deg, #00ff88, #00a8e8);
}

.node-content {
  display: flex;
  flex-direction: column;
  align-items: center;
  text-align: center;
}

.node-icon {
  width: 50px;
  height: 50px;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 22px;
  background: rgba(0, 40, 80, 0.6);
  border: 2px solid rgba(160, 208, 255, 0.3);
  margin-bottom: 8px;
  transition: all 0.3s;
}

.flow-node.completed .node-icon {
  background: rgba(0, 255, 136, 0.2);
  border-color: #00ff88;
}

.flow-node.current .node-icon {
  background: rgba(255, 170, 0, 0.2);
  border-color: #ffaa00;
  animation: pulse 2s infinite;
}

@keyframes pulse {
  0%, 100% { box-shadow: 0 0 0 0 rgba(255, 170, 0, 0.4); }
  50% { box-shadow: 0 0 0 10px rgba(255, 170, 0, 0); }
}

.node-title {
  color: #e0f7ff;
  font-size: 13px;
  font-weight: 600;
  margin-bottom: 4px;
}

.node-time {
  color: rgba(160, 208, 255, 0.7);
  font-size: 11px;
}

.node-person {
  display: flex;
  align-items: center;
  gap: 4px;
  margin-top: 4px;
  font-size: 11px;
  color: #a0d0ff;
}

.node-status {
  margin-top: 6px;
}

.process-detail-panel {
  background: rgba(0, 30, 60, 0.4);
  border-radius: 10px;
  padding: 15px;
}

.detail-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 12px;
}

.detail-title {
  color: #a0d0ff;
  font-size: 14px;
  font-weight: 600;
}

.detail-timeline {
  max-height: 150px;
  overflow-y: auto;
}

.timeline-item {
  display: flex;
  gap: 12px;
  padding: 10px 0;
  border-bottom: 1px solid rgba(0, 150, 255, 0.1);
}

.timeline-item:last-child {
  border-bottom: none;
}

.timeline-dot {
  width: 10px;
  height: 10px;
  border-radius: 50%;
  margin-top: 4px;
  flex-shrink: 0;
}

.timeline-dot.create { background: #00a8e8; }
.timeline-dot.dispatch { background: #ffaa00; }
.timeline-dot.arrive { background: #6b5bff; }
.timeline-dot.evidence { background: #00ff88; }

.timeline-content {
  flex: 1;
}

.record-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 4px;
}

.record-title {
  color: #e0f7ff;
  font-size: 13px;
  font-weight: 500;
}

.record-time {
  color: rgba(160, 208, 255, 0.6);
  font-size: 11px;
}

.record-desc {
  color: rgba(160, 208, 255, 0.8);
  font-size: 12px;
  margin-bottom: 4px;
}

.record-person {
  color: rgba(160, 208, 255, 0.6);
  font-size: 11px;
}

.task-list-card {
  flex: 1;
}

.task-table {
  width: 100%;
}

.task-code {
  color: #00ffff;
  font-weight: 600;
  font-size: 12px;
}

.task-name-cell {
  display: flex;
  flex-direction: column;
}

.task-name {
  color: #e0f7ff;
  font-weight: 500;
}

.task-source {
  color: rgba(160, 208, 255, 0.5);
  font-size: 11px;
}

.target-cell {
  line-height: 1.4;
}

.target-name {
  color: #e0f7ff;
  font-size: 12px;
}

.target-location {
  color: rgba(160, 208, 255, 0.5);
  font-size: 11px;
}

.priority-badge {
  padding: 2px 8px;
  border-radius: 4px;
  font-size: 11px;
  font-weight: 600;
  text-align: center;
}

.priority-badge.critical {
  background: rgba(255, 77, 79, 0.2);
  color: #ff4d4f;
}

.priority-badge.high {
  background: rgba(255, 170, 0, 0.2);
  color: #ffaa00;
}

.priority-badge.medium {
  background: rgba(0, 168, 232, 0.2);
  color: #00a8e8;
}

.priority-badge.low {
  background: rgba(160, 208, 255, 0.2);
  color: #a0d0ff;
}

.action-buttons {
  display: flex;
  gap: 4px;
}

.batch-actions {
  display: flex;
  align-items: center;
  gap: 12px;
  margin-top: 16px;
  padding-top: 16px;
  border-top: 1px solid rgba(0, 150, 255, 0.2);
}

.selected-count {
  color: #00ffff;
  font-size: 13px;
  margin-right: auto;
}

.resource-card {
  min-height: 350px;
}

.resource-map-container {
  margin-bottom: 15px;
}

.resource-map {
  position: relative;
  height: 180px;
  background: linear-gradient(135deg, #0a1e3a, #0c2444);
  border-radius: 10px;
  overflow: hidden;
}

.map-grid {
  position: absolute;
  inset: 0;
  background-image: 
    linear-gradient(rgba(0, 150, 255, 0.1) 1px, transparent 1px),
    linear-gradient(90deg, rgba(0, 150, 255, 0.1) 1px, transparent 1px);
  background-size: 20px 20px;
}

.resource-marker {
  position: absolute;
  transform: translate(-50%, -50%);
  cursor: pointer;
  z-index: 10;
}

.marker-icon {
  font-size: 20px;
  filter: drop-shadow(0 2px 4px rgba(0, 0, 0, 0.3));
}

.marker-pulse {
  position: absolute;
  top: 50%;
  left: 50%;
  transform: translate(-50%, -50%);
  width: 40px;
  height: 40px;
  border-radius: 50%;
  background: rgba(255, 170, 0, 0.3);
  animation: markerPulse 2s infinite;
}

@keyframes markerPulse {
  0%, 100% { transform: translate(-50%, -50%) scale(1); opacity: 0.5; }
  50% { transform: translate(-50%, -50%) scale(1.5); opacity: 0; }
}

.marker-label {
  position: absolute;
  top: 100%;
  left: 50%;
  transform: translateX(-50%);
  white-space: nowrap;
  font-size: 10px;
  color: #a0d0ff;
  background: rgba(0, 30, 60, 0.8);
  padding: 2px 6px;
  border-radius: 3px;
  margin-top: 4px;
}

.resource-marker.idle .marker-icon { filter: hue-rotate(100deg); }
.resource-marker.working .marker-icon { filter: hue-rotate(30deg); }
.resource-marker.maintenance .marker-icon { opacity: 0.5; }

.map-legend {
  display: flex;
  justify-content: center;
  gap: 20px;
  margin-top: 10px;
}

.map-legend .legend-item {
  display: flex;
  align-items: center;
  gap: 6px;
  font-size: 11px;
  color: #a0d0ff;
}

.legend-dot {
  width: 8px;
  height: 8px;
  border-radius: 50%;
}

.legend-dot.idle { background: #00ff88; }
.legend-dot.working { background: #ffaa00; }
.legend-dot.maintenance { background: #a0d0ff; }

.resource-list {
  display: flex;
  flex-direction: column;
  gap: 10px;
}

.resource-item {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 12px;
  background: rgba(0, 30, 60, 0.4);
  border: 1px solid rgba(0, 150, 255, 0.2);
  border-radius: 8px;
  cursor: pointer;
  transition: all 0.3s;
}

.resource-item:hover, .resource-item.selected {
  border-color: rgba(0, 200, 255, 0.5);
  background: rgba(0, 40, 80, 0.4);
}

.resource-icon {
  font-size: 24px;
}

.resource-info {
  flex: 1;
}

.resource-name {
  color: #e0f7ff;
  font-size: 13px;
  font-weight: 500;
}

.resource-meta {
  display: flex;
  gap: 12px;
  margin-top: 4px;
}

.meta-item {
  color: rgba(160, 208, 255, 0.6);
  font-size: 11px;
}

.resource-status-badge {
  padding: 3px 8px;
  border-radius: 4px;
  font-size: 11px;
  font-weight: 600;
}

.resource-status-badge.空闲 {
  background: rgba(0, 255, 136, 0.2);
  color: #00ff88;
}

.resource-status-badge.作业中 {
  background: rgba(255, 170, 0, 0.2);
  color: #ffaa00;
}

.resource-status-badge.维护中 {
  background: rgba(160, 208, 255, 0.2);
  color: #a0d0ff;
}

.heatmap-card {
  min-height: 250px;
}

.heatmap-container {
  margin-bottom: 15px;
}

.heatmap-grid {
  display: grid;
  grid-template-columns: repeat(6, 1fr);
  gap: 4px;
}

.heatmap-cell {
  aspect-ratio: 1;
  border-radius: 4px;
  cursor: pointer;
  display: flex;
  align-items: center;
  justify-content: center;
  transition: transform 0.2s;
}

.heatmap-cell:hover {
  transform: scale(1.1);
  z-index: 10;
}

.cell-value {
  font-size: 10px;
  color: #fff;
  font-weight: 600;
}

.heatmap-legend {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 10px;
  margin-top: 10px;
}

.legend-gradient {
  width: 100px;
  height: 8px;
  border-radius: 4px;
  background: linear-gradient(90deg, #2ed573, #7bed9f, #ffa502, #ff6b81, #ff4757);
}

.heatmap-legend .legend-label {
  font-size: 11px;
  color: #a0d0ff;
}

.heatmap-stats {
  display: flex;
  gap: 20px;
  justify-content: center;
}

.heat-stat-item {
  display: flex;
  flex-direction: column;
  align-items: center;
}

.heat-label {
  color: rgba(160, 208, 255, 0.6);
  font-size: 11px;
}

.heat-value {
  color: #00ffff;
  font-size: 16px;
  font-weight: 600;
}

.heat-value.warning {
  color: #ffaa00;
}

.chart-card {
  min-height: 280px;
}

.type-chart {
  height: 150px;
}

.type-legend {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 8px;
  margin-top: 15px;
}

.type-legend .legend-item {
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 6px 10px;
  background: rgba(0, 30, 60, 0.4);
  border-radius: 6px;
  cursor: pointer;
  transition: all 0.3s;
}

.type-legend .legend-item:hover {
  background: rgba(0, 40, 80, 0.6);
}

.legend-color {
  width: 12px;
  height: 12px;
  border-radius: 3px;
}

.legend-text {
  color: #e0f7ff;
  font-size: 12px;
  flex: 1;
}

.legend-count {
  color: #a0d0ff;
  font-size: 12px;
  font-weight: 500;
}

.chart-footer {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding-top: 12px;
  border-top: 1px solid rgba(0, 150, 255, 0.1);
}

.chart-summary {
  display: flex;
  gap: 16px;
}

.summary-item {
  display: flex;
  align-items: center;
  gap: 6px;
}

.summary-label {
  color: #80b0d0;
  font-size: 12px;
}

.summary-value {
  color: #e0f7ff;
  font-size: 14px;
  font-weight: 600;
}

.chart-actions {
  display: flex;
  gap: 8px;
}

.trend-chart-card {
  min-height: 280px;
}

.trend-stats {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 12px;
  margin-top: 16px;
}

.trend-stat-item {
  text-align: center;
  padding: 12px;
  background: rgba(0, 40, 80, 0.3);
  border-radius: 8px;
  border: 1px solid rgba(0, 150, 255, 0.1);
}

.trend-stat-value {
  font-size: 20px;
  font-weight: 600;
  color: #e0f7ff;
  margin-bottom: 4px;
}

.trend-stat-label {
  font-size: 12px;
  color: #80b0d0;
}

.dialog-footer {
  display: flex;
  justify-content: flex-end;
  gap: 12px;
}

:deep(.el-dialog) {
  background: linear-gradient(180deg, rgba(0, 40, 80, 0.95), rgba(0, 30, 60, 0.98));
  border: 1px solid rgba(0, 150, 255, 0.3);
  border-radius: 16px;
}

:deep(.el-dialog__header) {
  background: linear-gradient(90deg, rgba(0, 80, 150, 0.3), transparent);
  border-bottom: 1px solid rgba(0, 150, 255, 0.2);
  padding: 16px 20px;
}

:deep(.el-dialog__title) {
  color: #e0f7ff;
  font-size: 16px;
  font-weight: 600;
}

:deep(.el-dialog__body) {
  padding: 20px;
  color: #c0e0ff;
}

:deep(.el-table) {
  background: transparent;
}

:deep(.el-table th.el-table__cell) {
  background: rgba(0, 60, 100, 0.4);
  color: #a0d0ff;
  border-bottom: 1px solid rgba(0, 150, 255, 0.2);
}

:deep(.el-table td.el-table__cell) {
  background: transparent;
  color: #e0f7ff;
  border-bottom: 1px solid rgba(0, 150, 255, 0.1);
}

:deep(.el-table--striped .el-table__body tr.el-table__row--striped td.el-table__cell) {
  background: rgba(0, 40, 80, 0.2);
}

:deep(.el-table__row:hover > td.el-table__cell) {
  background: rgba(0, 100, 180, 0.2) !important;
}

:deep(.el-input__wrapper) {
  background: rgba(0, 30, 60, 0.6);
  border: 1px solid rgba(0, 150, 255, 0.2);
  box-shadow: none;
}

:deep(.el-input__inner) {
  color: #e0f7ff;
}

:deep(.el-input__inner::placeholder) {
  color: #6090b0;
}

:deep(.el-select__wrapper) {
  background: rgba(0, 30, 60, 0.6);
  border: 1px solid rgba(0, 150, 255, 0.2);
  box-shadow: none;
}

:deep(.el-select__placeholder) {
  color: #6090b0;
}

:deep(.el-select__selected-item) {
  color: #e0f7ff;
}

:deep(.el-button--primary) {
  background: linear-gradient(135deg, #0066cc, #004499);
  border: none;
}

:deep(.el-button--primary:hover) {
  background: linear-gradient(135deg, #0077dd, #0055aa);
}

:deep(.el-button--success) {
  background: linear-gradient(135deg, #00aa66, #008844);
  border: none;
}

:deep(.el-button--danger) {
  background: linear-gradient(135deg, #cc4444, #aa2222);
  border: none;
}

:deep(.el-button--warning) {
  background: linear-gradient(135deg, #cc8800, #aa6600);
  border: none;
}

:deep(.el-tag) {
  border: none;
}

:deep(.el-tag--success) {
  background: rgba(0, 170, 100, 0.2);
  color: #00dd88;
}

:deep(.el-tag--warning) {
  background: rgba(200, 150, 0, 0.2);
  color: #ffcc00;
}

:deep(.el-tag--danger) {
  background: rgba(200, 60, 60, 0.2);
  color: #ff6666;
}

:deep(.el-tag--info) {
  background: rgba(0, 100, 180, 0.2);
  color: #66bbff;
}

:deep(.el-progress-bar__outer) {
  background: rgba(0, 40, 80, 0.4);
}

:deep(.el-progress-bar__inner) {
  background: linear-gradient(90deg, #0066cc, #00aaff);
}

:deep(.el-textarea__inner) {
  background: rgba(0, 30, 60, 0.6);
  border: 1px solid rgba(0, 150, 255, 0.2);
  color: #e0f7ff;
}

:deep(.el-checkbox__label) {
  color: #c0e0ff;
}

:deep(.el-radio__label) {
  color: #c0e0ff;
}

:deep(.el-descriptions__label) {
  color: #80b0d0;
}

:deep(.el-descriptions__content) {
  color: #e0f7ff;
}

@keyframes pulse {
  0% {
    transform: scale(1);
    opacity: 1;
  }
  50% {
    transform: scale(1.5);
    opacity: 0.5;
  }
  100% {
    transform: scale(1);
    opacity: 1;
  }
}

@keyframes fadeIn {
  from {
    opacity: 0;
    transform: translateY(10px);
  }
  to {
    opacity: 1;
    transform: translateY(0);
  }
}

.fade-enter-active,
.fade-leave-active {
  transition: opacity 0.3s ease;
}

.fade-enter-from,
.fade-leave-to {
  opacity: 0;
}

@media (max-width: 1600px) {
  .main-content-grid {
    grid-template-columns: 1fr;
  }
  
  .right-section {
    display: grid;
    grid-template-columns: repeat(2, 1fr);
    gap: 16px;
  }
}

@media (max-width: 1200px) {
  .stats-grid {
    grid-template-columns: repeat(3, 1fr);
  }
  
  .right-section {
    grid-template-columns: 1fr;
  }
}

@media (max-width: 768px) {
  .stats-grid {
    grid-template-columns: repeat(2, 1fr);
  }
  
  .header-actions {
    flex-wrap: wrap;
  }
  
  .process-flow-visual {
    flex-direction: column;
  }
  
  .node-connector {
    transform: rotate(90deg);
    width: 40px;
    height: 20px;
  }
}
</style>