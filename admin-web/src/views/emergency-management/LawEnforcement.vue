<template>
  <div class="page-container law-enforcement-page">
    <!-- 压缩的头部 -->
    <div class="page-header">
      <div class="header-content">
        <h1 class="page-title">执法调度任务</h1>
        <p class="page-subtitle">智能调度 · 高效处置 · 全程可控 · 闭环管理</p>
      </div>
      <div class="header-actions">
        <el-button size="small" type="danger" :icon="Warning" @click="createFromViolation">从违规创建</el-button>
        <el-button size="small" type="primary" :icon="Plus" @click="createTask">新建</el-button>
        <el-button size="small" type="success" :icon="Download" @click="batchExport">导出</el-button>
        <el-button size="small" type="warning" :icon="Setting" @click="showSettingsDialog = true">设置</el-button>
        <el-button size="small" :icon="Refresh" @click="refreshData" :loading="loading">刷新</el-button>
      </div>
    </div>

    <!-- 压缩的指标卡片 - 2行3列 -->
    <div class="stats-grid">
      <div class="stat-item pending-stat" @click="drillDown('pending')">
        <div class="stat-icon">📋</div>
        <div class="stat-content">
          <div class="stat-value">{{ pendingCount }}</div>
          <div class="stat-label">待派发</div>
        </div>
        <div class="stat-trend warning">+{{ pendingTrend }}</div>
      </div>
      <div class="stat-item processing-stat" @click="drillDown('processing')">
        <div class="stat-icon">🚔</div>
        <div class="stat-content">
          <div class="stat-value">{{ processingCount }}</div>
          <div class="stat-label">进行中</div>
        </div>
        <div class="stat-trend neutral">+{{ processingTrend }}</div>
      </div>
      <div class="stat-item completed-stat" @click="drillDown('completed')">
        <div class="stat-icon">✅</div>
        <div class="stat-content">
          <div class="stat-value">{{ completedCount }}</div>
          <div class="stat-label">本月完成</div>
        </div>
        <div class="stat-trend positive">+{{ completedTrend }}</div>
      </div>
      <div class="stat-item rate-stat" @click="drillDown('rate')">
        <div class="stat-icon">📊</div>
        <div class="stat-content">
          <div class="stat-value">{{ completionRate }}%</div>
          <div class="stat-label">完成率</div>
        </div>
        <div class="stat-trend positive">+{{ rateTrend }}%</div>
      </div>
      <div class="stat-item time-stat" @click="drillDown('time')">
        <div class="stat-icon">⏱️</div>
        <div class="stat-content">
          <div class="stat-value">{{ avgTime }}h</div>
          <div class="stat-label">平均时间</div>
        </div>
        <div class="stat-trend positive">-{{ timeTrend }}h</div>
      </div>
    </div>

    <!-- 三列布局：左:中:右 = 2:4:2 -->
    <div class="three-col-layout">
      <!-- 左侧列 (2份) - 执法类型占比 + 任务完成趋势 -->
      <div class="col-left">
        <!-- 执法类型占比卡片 -->
        <div class="tech-card chart-card">
          <div class="card-header">
            <h3>📈 执法类型占比</h3>
            <div class="card-actions">
              <el-select v-model="chartPeriod" size="small" style="width: 70px;">
                <el-option label="本月" value="month" />
                <el-option label="本季" value="quarter" />
              </el-select>
            </div>
          </div>
          <div class="card-body">
            <div ref="typeChartRef" class="type-chart"></div>
            <div class="type-legend-mini">
              <div class="legend-item" v-for="item in violationTypes.slice(0, 4)" :key="item.type">
                <span class="legend-color" :style="{ backgroundColor: item.color }"></span>
                <span class="legend-text">{{ item.type }}</span>
                <span class="legend-count">{{ item.count }}</span>
              </div>
            </div>
          </div>
        </div>

        <!-- 任务完成趋势卡片 -->
        <div class="tech-card trend-card">
          <div class="card-header">
            <h3>📊 任务完成趋势</h3>
          </div>
          <div class="card-body">
            <div ref="trendChartRef" class="trend-chart-mini"></div>
          </div>
        </div>
      </div>

      <!-- 中间列 (4份) - 全流程闭环调度 + 执法资源实时调度 -->
<div class="col-center">
  <!-- 全流程闭环调度卡片 -->
  <div class="tech-card process-card" style="height: 48%">
    <div class="card-header">
      <h3>📋 全流程闭环调度</h3>
      <div class="card-actions">
        <el-select v-model="processFilter" size="small" style="width: 80px;" @change="filterProcess">
          <el-option label="全部" value="all" />
          <el-option label="待派发" value="pending" />
          <el-option label="进行中" value="processing" />
        </el-select>
        <el-button size="small" type="primary" :icon="View" @click="viewFullProcess">全屏</el-button>
      </div>
    </div>
    <div class="card-body">
      <div class="process-flow-mini">
        <div class="flow-header">
          <span class="flow-code">{{ currentTask.code }}</span>
          <el-tag :type="getStatusType(currentTask.status)" size="small" effect="dark">{{ currentTask.status }}</el-tag>
        </div>
        <div class="flow-steps">
          <div v-for="(node, index) in processNodes" :key="node.id"
               class="flow-step-mini"
               :class="{ completed: node.completed, current: node.current }"
               @click="showNodeDetail(node)">
            <div class="step-icon">{{ node.icon }}</div>
            <div class="step-title">{{ node.title }}</div>
            <div class="step-time" v-if="node.time">{{ node.time }}</div>
          </div>
        </div>
      </div>
      
      <!-- 新增：执行详情迷你面板 -->
      <div class="process-detail-mini">
        <div class="detail-header">
          <span class="detail-title">执行详情</span>
          <el-button size="small" type="primary" text @click="showAllRecords">查看全部</el-button>
        </div>
        <div class="detail-timeline-mini">
          <div class="timeline-item" v-for="record in currentTaskRecords.slice(0, 2)" :key="record.id">
            <div class="timeline-dot" :class="record.type"></div>
            <div class="timeline-content">
              <div class="record-header">
                <span class="record-title">{{ record.title }}</span>
                <span class="record-time">{{ record.time }}</span>
              </div>
              <div class="record-desc">{{ record.description }}</div>
            </div>
          </div>
        </div>
      </div>
    </div>
  </div>

  <!-- 执法资源实时调度卡片 -->
        <div class="tech-card resource-card" style="height: 52%">
          <div class="card-header">
            <h3>🚢 执法资源实时调度</h3>
            <div class="card-actions">
              <el-select v-model="resourceFilter" size="small" style="width: 70px;">
                <el-option label="全部" value="all" />
                <el-option label="船" value="ship" />
                <el-option label="车" value="car" />
                <el-option label="机" value="drone" />
              </el-select>
              <el-button size="small" :icon="Refresh" circle @click="refreshResources"></el-button>
            </div>
          </div>
          <div class="card-body p-0">
            <div class="resource-map-mini">
              <div class="map-grid"></div>
              <div v-for="resource in filteredResources.slice(0, 4)" :key="resource.id"
                   class="resource-marker"
                   :class="[resource.type, resource.status]"
                   :style="{ left: resource.x + '%', top: resource.y + '%' }"
                   @click="showResourceDetail(resource)">
                <div class="marker-icon">{{ getResourceIcon(resource.type) }}</div>
                <div class="marker-pulse" v-if="resource.status === '作业中'"></div>
              </div>
            </div>
            <div class="resource-list-mini">
              <div class="resource-item" v-for="resource in filteredResources.slice(0, 2)" :key="resource.id"
                   :class="{ selected: selectedResource === resource.id }"
                   @click="selectResource(resource)">
                <span class="resource-icon">{{ getResourceIcon(resource.type) }}</span>
                <span class="resource-name">{{ resource.name }}</span>
                <span class="resource-status" :class="resource.status">{{ resource.status }}</span>
              </div>
            </div>
          </div>
        </div>
</div>

      <!-- 右侧列 (2份) - 执法任务热力图 + 执法任务列表 -->
      <div class="col-right">
        <!-- 执法任务热力图卡片 -->
        <div class="tech-card heatmap-card">
          <div class="card-header">
            <h3>🔥 执法任务热力图</h3>
            <el-select v-model="heatmapType" size="small" style="width: 70px;">
              <el-option label="频率" value="frequency" />
              <el-option label="违规" value="violation" />
            </el-select>
          </div>
          <div class="card-body p-0">
            <div class="heatmap-grid-mini">
              <div v-for="(cell, index) in heatmapCells.slice(0, 16)" :key="index"
                   class="heatmap-cell"
                   :style="{ backgroundColor: getHeatColor(cell.value) }"
                   @click="filterByHeatArea(cell)">
                <span class="cell-value" v-if="cell.value > 0">{{ cell.value }}</span>
              </div>
            </div>
            <div class="heatmap-stats-mini">
              <div class="heat-stat-item">
                <span class="heat-label">高频</span>
                <span class="heat-value">{{ highFreqAreas }}</span>
              </div>
              <div class="heat-stat-item">
                <span class="heat-label">关注</span>
                <span class="heat-value warning">{{ focusAreas }}</span>
              </div>
            </div>
          </div>
        </div>

        <!-- 执法任务列表卡片 -->
        <div class="tech-card task-mini-card">
          <div class="card-header">
            <h3>📝 执法任务列表</h3>
            <el-input v-model="taskSearch" placeholder="搜索..." size="small" style="width: 100px;" clearable>
              <template #prefix><el-icon><Search /></el-icon></template>
            </el-input>
          </div>
          <div class="card-body p-0">
            <div class="task-list-mini">
              <div class="task-item" v-for="task in filteredTasks.slice(0, 4)" :key="task.id"
                   @click="viewTask(task)">
                <div class="task-header">
                  <span class="task-code">{{ task.code }}</span>
                  <span class="task-priority" :class="getPriorityClass(task.priority)">{{ task.priority }}</span>
                </div>
                <div class="task-name">{{ task.name }}</div>
                <div class="task-footer">
                  <span class="task-target">{{ task.target }}</span>
                  <span class="task-status" :class="task.status">{{ task.status }}</span>
                </div>
              </div>
            </div>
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
      // 确保容器有高度
      typeChartRef.value.style.height = '120px';
      typeChart = echarts.init(typeChartRef.value);
      const option = {
        tooltip: { trigger: 'item', formatter: '{b}: {c} ({d}%)' },
        legend: { show: false },
        series: [{
          type: 'pie',
          radius: ['45%', '70%'],
          center: ['50%', '50%'],
          avoidLabelOverlap: false,
          itemStyle: { borderRadius: 6, borderColor: '#0a1628', borderWidth: 2 },
          label: { show: false },
          emphasis: {
            label: { show: true, fontSize: 12, fontWeight: 'bold', color: '#e0f7ff' }
          },
          data: violationTypes.map(v => ({ value: v.count, name: v.type, itemStyle: { color: v.color } }))
        }]
      };
      typeChart.setOption(option);
    }

    if (trendChartRef.value) {
      // 确保容器有高度
      trendChartRef.value.style.height = '90px';
      trendChart = echarts.init(trendChartRef.value);
      const trendOption = {
        tooltip: { trigger: 'axis' },
        grid: { left: '3%', right: '3%', bottom: '3%', top: '10%', containLabel: true },
        xAxis: {
          type: 'category',
          data: ['1月', '2月', '3月', '4月', '5月', '6月'],
          axisLine: { show: false },
          axisTick: { show: false },
          axisLabel: { color: '#a0d0ff', fontSize: 8 }
        },
        yAxis: {
          type: 'value',
          show: false,
          min: 0,
        },
        series: [{
          name: '完成任务',
          type: 'line',
          smooth: true,
          data: [120, 132, 145, 162, 148, 156],
          lineStyle: { color: '#00ff88', width: 2 },
          areaStyle: { 
            color: { 
              type: 'linear', 
              x: 0, y: 0, x2: 0, y2: 1, 
              colorStops: [
                { offset: 0, color: 'rgba(0, 255, 136, 0.3)' }, 
                { offset: 1, color: 'rgba(0, 255, 136, 0)' }
              ] 
            } 
          },
          symbol: 'circle',
          symbolSize: 4,
          itemStyle: { color: '#00ff88' }
        }]
      };
      trendChart.setOption(trendOption);
    }
  });
}

const handleResize = () => {
  if (typeChart) {
    typeChart.resize();
  }
  if (trendChart) {
    trendChart.resize();
  }
}

onMounted(() => {
  initCharts();
  window.addEventListener('resize', handleResize);
})

onUnmounted(() => {
  window.removeEventListener('resize', handleResize);
  if (typeChart) typeChart.dispose();
  if (trendChart) trendChart.dispose();
})
</script>

<style scoped>
@import '@/styles/page-styles.scss';

.law-enforcement-page {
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
  grid-template-columns: repeat(5, 1fr);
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

.stat-trend.positive {
  background: rgba(103, 194, 58, 0.2);
  color: #67c23a;
}

.stat-trend.warning {
  background: rgba(230, 162, 60, 0.2);
  color: #e6a23c;
}

.stat-trend.neutral {
  background: rgba(144, 147, 153, 0.2);
  color: #909399;
}

.pending-stat { border-left: 4px solid #e6a23c; }
.processing-stat { border-left: 4px solid #409eff; }
.completed-stat { border-left: 4px solid #67c23a; }
.rate-stat { border-left: 4px solid #00ffff; }
.time-stat { border-left: 4px solid #f56c6c; }

/* ===== 三列布局：左:中:右 = 2:4:2 ===== */
.three-col-layout {
  flex: 1;
  display: grid;
  grid-template-columns: 2fr 4fr 2fr;
  gap: 12px;
  min-height: 0;
  overflow: hidden;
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

/* ===== 卡片通用样式 ===== */
.tech-card {
  background: linear-gradient(135deg, rgba(26, 42, 74, 0.8) 0%, rgba(13, 31, 60, 0.9) 100%);
  border-radius: 8px;
  border: 1px solid rgba(64, 158, 255, 0.15);
  overflow: hidden;
  display: flex;
  flex-direction: column;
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

.p-0 {
  padding: 0;
}

/* ===== 左侧：迷你图表 ===== */
.type-chart {
  height: 120px;
  width: 100%;
}

.type-legend-mini {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 6px;
  margin-top: 8px;
  padding-top: 8px;
  border-top: 1px solid rgba(64, 158, 255, 0.1);
}

.type-legend-mini .legend-item {
  display: flex;
  align-items: center;
  gap: 6px;
  padding: 4px 6px;
  background: rgba(0, 30, 60, 0.4);
  border-radius: 4px;
  font-size: 10px;
}

.legend-color {
  width: 8px;
  height: 8px;
  border-radius: 2px;
}

.legend-text {
  color: #e0f7ff;
  flex: 1;
}

.legend-count {
  color: #00ffff;
  font-weight: 600;
}

.trend-chart-mini {
  height: 90px;
  width: 100%;
}

/* ===== 中间：流程跟踪迷你 ===== */
.process-flow-mini {
  display: flex;
  flex-direction: column;
  gap: 10px;
}

.flow-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.flow-code {
  font-size: 11px;
  color: #00ffff;
  font-family: monospace;
}

.flow-steps {
  display: flex;
  justify-content: space-between;
  align-items: center;
  gap: 2px;
}

.flow-step-mini {
  flex: 1;
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 4px;
  padding: 4px 2px;
  cursor: pointer;
  opacity: 0.5;
  transition: all 0.2s;
}

.flow-step-mini:hover {
  opacity: 0.8;
}

.flow-step-mini.completed {
  opacity: 1;
}

.flow-step-mini.current {
  opacity: 1;
}

.step-icon {
  font-size: 14px;
  width: 28px;
  height: 28px;
  display: flex;
  align-items: center;
  justify-content: center;
  background: rgba(0, 40, 80, 0.6);
  border-radius: 50%;
  border: 1px solid rgba(64, 158, 255, 0.3);
}

.flow-step-mini.completed .step-icon {
  background: rgba(103, 194, 58, 0.2);
  border-color: #67c23a;
}

.flow-step-mini.current .step-icon {
  background: rgba(230, 162, 60, 0.2);
  border-color: #e6a23c;
  animation: stepPulse 2s infinite;
}

.step-title {
  font-size: 8px;
  color: #a0d0ff;
}

@keyframes stepPulse {
  0%, 100% { box-shadow: 0 0 0 0 rgba(230, 162, 60, 0.4); }
  50% { box-shadow: 0 0 0 4px rgba(230, 162, 60, 0); }
}

/* ===== 中间：资源地图迷你 ===== */
.resource-map-mini {
  position: relative;
  height: 100px;
  background: linear-gradient(135deg, #0a1e3a, #0c2444);
  overflow: hidden;
}

.map-grid {
  position: absolute;
  inset: 0;
  background-image: 
    linear-gradient(rgba(64, 158, 255, 0.05) 1px, transparent 1px),
    linear-gradient(90deg, rgba(64, 158, 255, 0.05) 1px, transparent 1px);
  background-size: 15px 15px;
}

.resource-marker {
  position: absolute;
  transform: translate(-50%, -50%);
  cursor: pointer;
  z-index: 10;
}

.marker-icon {
  font-size: 16px;
  filter: drop-shadow(0 2px 4px rgba(0, 0, 0, 0.3));
}

.marker-pulse {
  position: absolute;
  top: 50%;
  left: 50%;
  transform: translate(-50%, -50%);
  width: 24px;
  height: 24px;
  border-radius: 50%;
  background: rgba(255, 170, 0, 0.3);
  animation: markerPulse 2s infinite;
}

@keyframes markerPulse {
  0%, 100% { transform: translate(-50%, -50%) scale(1); opacity: 0.5; }
  50% { transform: translate(-50%, -50%) scale(1.5); opacity: 0; }
}

.resource-list-mini {
  padding: 8px;
  border-top: 1px solid rgba(64, 158, 255, 0.1);
  display: flex;
  flex-direction: column;
  gap: 6px;
}

.resource-list-mini .resource-item {
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 6px 8px;
  font-size: 11px;
  cursor: pointer;
  border-radius: 4px;
  background: rgba(0, 30, 60, 0.4);
}

.resource-list-mini .resource-item:hover {
  background: rgba(64, 158, 255, 0.1);
}

.resource-list-mini .resource-item.selected {
  background: rgba(64, 158, 255, 0.2);
  border-left: 2px solid #00ffff;
}

.resource-icon {
  font-size: 14px;
}

.resource-name {
  flex: 1;
  color: #e0f7ff;
}

.resource-status {
  font-size: 9px;
  padding: 2px 6px;
  border-radius: 10px;
}

.resource-status.空闲 {
  background: rgba(103, 194, 58, 0.2);
  color: #67c23a;
}

.resource-status.作业中 {
  background: rgba(230, 162, 60, 0.2);
  color: #e6a23c;
}

.resource-status.维护中 {
  background: rgba(144, 147, 153, 0.2);
  color: #909399;
}

/* ===== 右侧：热力图迷你 ===== */
.heatmap-grid-mini {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 2px;
  padding: 8px;
}

.heatmap-cell {
  aspect-ratio: 1;
  border-radius: 2px;
  display: flex;
  align-items: center;
  justify-content: center;
  cursor: pointer;
  font-size: 9px;
  color: #fff;
}

.cell-value {
  font-weight: 600;
}

.heatmap-stats-mini {
  display: flex;
  justify-content: space-around;
  padding: 8px;
  border-top: 1px solid rgba(64, 158, 255, 0.1);
}

.heat-stat-item {
  text-align: center;
}

.heat-label {
  display: block;
  font-size: 9px;
  color: #8a9bb5;
}

.heat-value {
  font-size: 14px;
  font-weight: 600;
  color: #00ffff;
}

.heat-value.warning {
  color: #e6a23c;
}

/* ===== 右侧：任务列表迷你 ===== */
.task-mini-card {
  height: 100%;
}

.task-list-mini {
  display: flex;
  flex-direction: column;
}

.task-item {
  padding: 8px 10px;
  border-bottom: 1px solid rgba(64, 158, 255, 0.05);
  cursor: pointer;
  transition: all 0.2s;
}

.task-item:hover {
  background: rgba(64, 158, 255, 0.1);
}

.task-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 4px;
}

.task-code {
  font-size: 10px;
  color: #00ffff;
  font-family: monospace;
}

.task-priority {
  font-size: 8px;
  padding: 2px 6px;
  border-radius: 8px;
}

.task-priority.critical {
  background: rgba(245, 108, 108, 0.2);
  color: #f56c6c;
}

.task-priority.high {
  background: rgba(230, 162, 60, 0.2);
  color: #e6a23c;
}

.task-priority.medium {
  background: rgba(64, 158, 255, 0.2);
  color: #409eff;
}

.task-priority.low {
  background: rgba(144, 147, 153, 0.2);
  color: #909399;
}

.task-name {
  font-size: 11px;
  color: #e0f7ff;
  margin-bottom: 4px;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

.task-footer {
  display: flex;
  justify-content: space-between;
  align-items: center;
  font-size: 9px;
}

.task-target {
  color: #8a9bb5;
}

.task-status {
  padding: 2px 6px;
  border-radius: 10px;
}

.task-status.待派发 {
  background: rgba(230, 162, 60, 0.15);
  color: #e6a23c;
}

.task-status.进行中 {
  background: rgba(64, 158, 255, 0.15);
  color: #409eff;
}

.task-status.已完成 {
  background: rgba(103, 194, 58, 0.15);
  color: #67c23a;
}

.task-status.已超时 {
  background: rgba(245, 108, 108, 0.15);
  color: #f56c6c;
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

:deep(.el-button.is-circle) {
  padding: 5px;
  width: 28px;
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

::-webkit-scrollbar-thumb:hover {
  background: rgba(64, 158, 255, 0.6);
}

/* ===== 响应式 ===== */
@media (max-width: 1400px) {
  .stats-grid {
    grid-template-columns: repeat(3, 1fr);
  }

  .three-col-layout {
    grid-template-columns: 2fr 3.5fr 2fr;
  }
}

@media (max-width: 1200px) {
  .three-col-layout {
    grid-template-columns: 1fr;
    overflow-y: auto;
  }

  .col-left,
  .col-center,
  .col-right {
    height: auto;
    min-height: 300px;
  }

  .heatmap-grid-mini {
    grid-template-columns: repeat(4, 1fr);
  }
}

/* ===== 中间：流程跟踪迷你 ===== */
.process-flow-mini {
  display: flex;
  flex-direction: column;
  gap: 12px;
  margin-bottom: 12px;
}

.flow-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.flow-code {
  font-size: 11px;
  color: #00ffff;
  font-family: monospace;
}

.flow-steps {
  display: flex;
  justify-content: space-between;
  align-items: flex-start;
  gap: 2px;
  padding: 4px 0;
}

.flow-step-mini {
  flex: 1;
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 4px;
  padding: 6px 2px;
  cursor: pointer;
  opacity: 0.5;
  transition: all 0.2s;
  position: relative;
}

.flow-step-mini:hover {
  opacity: 0.8;
}

.flow-step-mini.completed {
  opacity: 1;
}

.flow-step-mini.current {
  opacity: 1;
}

.step-icon {
  font-size: 16px;
  width: 32px;
  height: 32px;
  display: flex;
  align-items: center;
  justify-content: center;
  background: rgba(0, 40, 80, 0.6);
  border-radius: 50%;
  border: 1px solid rgba(64, 158, 255, 0.3);
  margin-bottom: 2px;
}

.flow-step-mini.completed .step-icon {
  background: rgba(103, 194, 58, 0.2);
  border-color: #67c23a;
}

.flow-step-mini.current .step-icon {
  background: rgba(230, 162, 60, 0.2);
  border-color: #e6a23c;
  animation: stepPulse 2s infinite;
}

.step-title {
  font-size: 9px;
  color: #a0d0ff;
  font-weight: 500;
}

.step-time {
  font-size: 7px;
  color: #6b7a94;
}

@keyframes stepPulse {
  0%, 100% { box-shadow: 0 0 0 0 rgba(230, 162, 60, 0.4); }
  50% { box-shadow: 0 0 0 4px rgba(230, 162, 60, 0); }
}

/* ===== 新增：执行详情迷你面板 ===== */
.process-detail-mini {
  background: rgba(0, 30, 60, 0.4);
  border-radius: 6px;
  padding: 8px;
  margin-top: 8px;
}

.detail-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 6px;
}

.detail-title {
  color: #a0d0ff;
  font-size: 11px;
  font-weight: 600;
}

.detail-timeline-mini {
  max-height: 80px;
  overflow-y: auto;
}

.detail-timeline-mini .timeline-item {
  display: flex;
  gap: 8px;
  padding: 4px 0;
  border-bottom: 1px solid rgba(64, 158, 255, 0.05);
}

.detail-timeline-mini .timeline-item:last-child {
  border-bottom: none;
}

.detail-timeline-mini .timeline-dot {
  width: 8px;
  height: 8px;
  border-radius: 50%;
  margin-top: 3px;
  flex-shrink: 0;
}

.detail-timeline-mini .timeline-dot.create { background: #00a8e8; }
.detail-timeline-mini .timeline-dot.dispatch { background: #ffaa00; }
.detail-timeline-mini .timeline-dot.arrive { background: #6b5bff; }
.detail-timeline-mini .timeline-dot.evidence { background: #00ff88; }

.detail-timeline-mini .timeline-content {
  flex: 1;
}

.detail-timeline-mini .record-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 2px;
}

.detail-timeline-mini .record-title {
  color: #e0f7ff;
  font-size: 10px;
  font-weight: 500;
}

.detail-timeline-mini .record-time {
  color: rgba(160, 208, 255, 0.6);
  font-size: 8px;
}

.detail-timeline-mini .record-desc {
  color: rgba(160, 208, 255, 0.8);
  font-size: 9px;
  line-height: 1.3;
}

/* ===== 优化：趋势图表填充容器 ===== */
.trend-chart-mini {
  height: 100%;
  width: 100%;
  min-height: 90px;
}

/* ===== 优化：类型图表响应式 ===== */
.type-chart {
  height: 120px;
  width: 100%;
}

/* ===== 确保图表容器有明确高度 ===== */
[ref="typeChartRef"],
[ref="trendChartRef"] {
  width: 100%;
  height: 100%;
}
</style>