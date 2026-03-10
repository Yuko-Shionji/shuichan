<template>
  <div class="trash-page">
    <div class="page-header">
      <div class="header-left">
        <div class="title-group">
          <h1 class="page-title">
            <span class="title-icon">🗑️</span>
            海漂垃圾智能治理系统
          </h1>
          <p class="page-subtitle">智能调度 · 轨迹追踪 · 效能评估 · 闭环管理</p>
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
        <el-button class="action-btn warning" @click="showDispatchPanel">
          <el-icon><Aim /></el-icon>
          智能调度
        </el-button>
        <el-button class="action-btn primary" @click="exportReport">
          <el-icon><Download /></el-icon>
          导出报告
        </el-button>
      </div>
    </div>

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
            <div class="kpi-value">{{ kpiData.todayCleaned }}吨</div>
            <div class="kpi-label">今日清理量</div>
          </div>
          <div class="kpi-trend positive">
            <span class="trend-icon">↑</span>
            <span>+{{ kpiData.todayTrend }}%</span>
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
            <div class="kpi-value">{{ kpiData.hotspotCount }}</div>
            <div class="kpi-label">高密度垃圾区</div>
          </div>
          <div class="kpi-trend negative">
            <span class="trend-icon">↑</span>
            <span>+{{ kpiData.hotspotTrend }}</span>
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
            <div class="kpi-value">{{ kpiData.pendingTasks }}</div>
            <div class="kpi-label">待处理任务</div>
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
              <path d="M22 12h-4l-3 9L9 3l-3 9H2"/>
            </svg>
          </div>
          <div class="kpi-content">
            <div class="kpi-value">{{ kpiData.efficiency }}%</div>
            <div class="kpi-label">清理效率</div>
          </div>
          <div class="kpi-trend positive">
            <span class="trend-icon">↑</span>
            <span>+{{ kpiData.efficiencyTrend }}%</span>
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
            <div class="kpi-label">平均响应时间</div>
          </div>
          <div class="kpi-trend positive">
            <span class="trend-icon">↓</span>
            <span>缩短</span>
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
            <div class="kpi-value">{{ kpiData.resourceUtilization }}%</div>
            <div class="kpi-label">资源利用率</div>
          </div>
          <div class="kpi-trend positive">
            <span class="trend-icon">↑</span>
            <span>+{{ kpiData.utilizationTrend }}%</span>
          </div>
        </div>
      </div>
    </div>

    <!-- 主要区域：左侧地图+效能分析，右侧智能调度+任务管理 -->
    <div class="main-content">
      <!-- 左侧双列布局 -->
      <div class="left-column">
        <div class="map-card">
          <div class="card-header">
            <div class="header-title">
              <span class="title-icon">🗺️</span>
              <h3>海漂垃圾分布图</h3>
            </div>
            <div class="map-controls">
              <el-select v-model="mapDisplayMode" size="small" @change="switchMapMode">
                <el-option label="总图" value="overview" />
                <el-option label="垃圾密度" value="density" />
                <el-option label="清理优先级" value="priority" />
                <el-option label="清理船状态" value="ship" />
              </el-select>
            </div>
          </div>
          <div class="card-body">
            <div class="map-wrapper">
              <!-- 天地图容器 -->
              <div id="trash-tianditu-map" class="tianditu-map-container">
                <div style="text-align: center; padding: 20px; color: #666;">
                  天地图加载中...
                </div>
              </div>
              
              <!-- 原有地图容器 -->
              <div class="trash-map">
                <div class="map-grid">
                  <div 
                    v-for="area in trashAreas" 
                    :key="area.id"
                    class="trash-area"
                    :class="getDensityClass(area.density)"
                    :style="{ left: area.x + '%', top: area.y + '%', width: area.size + 'px', height: area.size + 'px' }"
                    @click="handleAreaClick(area)">
                    <div class="area-inner">
                      <span class="area-value">{{ area.density }}</span>
                    </div>
                    <div class="area-pulse" v-if="area.density >= 3"></div>
                  </div>
                </div>
                
                <div class="map-overlay">
                  <div class="overlay-item" v-for="ship in cleanupShips" :key="ship.id" 
                       :style="{ left: ship.x + '%', top: ship.y + '%' }">
                    <div class="ship-marker" :class="ship.status" @click="handleShipClick(ship)">
                      <span class="ship-icon">🚢</span>
                    </div>
                    <div class="ship-label">{{ ship.name }}</div>
                  </div>
                </div>

                <div class="trajectory-overlay" v-if="showTrajectory">
                  <svg class="trajectory-svg" width="100%" height="100%">
                    <path 
                      v-for="path in trajectoryPaths" 
                      :key="path.id"
                      :d="path.d"
                      class="trajectory-path"
                      :class="path.status"/>
                    <circle 
                      v-for="point in trajectoryPoints" 
                      :key="point.id"
                      :cx="point.cx + '%'" 
                      :cy="point.cy + '%'"
                      r="4"
                      class="trajectory-point"
                      :class="point.status"/>
                  </svg>
                </div>
              </div>
              
              <div class="map-legend">
                <div class="legend-section">
                  <div class="legend-title">垃圾密度等级</div>
                  <div class="legend-bar">
                    <div class="bar-segment low"></div>
                    <div class="bar-segment medium"></div>
                    <div class="bar-segment high"></div>
                    <div class="bar-segment critical"></div>
                  </div>
                  <div class="legend-labels">
                    <span>低(蓝)</span>
                    <span>中(黄)</span>
                    <span>高(红)</span>
                    <span>严重(深红)</span>
                  </div>
                </div>
                <div class="legend-section">
                  <div class="legend-title">清理船状态</div>
                  <div class="legend-items">
                    <div class="legend-item">
                      <span class="ship-status-dot idle"></span>
                      <span>空闲</span>
                    </div>
                    <div class="legend-item">
                      <span class="ship-status-dot working"></span>
                      <span>作业中</span>
                    </div>
                    <div class="legend-item">
                      <span class="ship-status-dot offline"></span>
                      <span>离线</span>
                    </div>
                  </div>
                </div>
              </div>
            </div>
          </div>
        </div>

        <div class="efficiency-card">
          <div class="card-header">
            <div class="header-title">
              <span class="title-icon">📊</span>
              <h3>清理效能分析</h3>
            </div>
            <el-select v-model="efficiencyPeriod" size="small" style="width: 100px;">
              <el-option label="今日" value="today" />
              <el-option label="本周" value="week" />
              <el-option label="本月" value="month" />
            </el-select>
          </div>
          <div class="card-body">
            <div ref="efficiencyChartRef" class="efficiency-chart"></div>
            <div class="efficiency-stats">
              <div class="eff-stat" v-for="stat in efficiencyStats" :key="stat.label">
                <div class="eff-label">{{ stat.label }}</div>
                <div class="eff-value" :class="stat.trend">{{ stat.value }}</div>
                <div class="eff-trend" :class="stat.trend">
                  <span class="trend-icon">{{ stat.trend === 'up' ? '↑' : stat.trend === 'down' ? '↓' : '→' }}</span>
                  <span>{{ stat.change }}</span>
                </div>
              </div>
            </div>
          </div>
        </div>
      </div>

      <!-- 右侧双列布局 -->
      <div class="right-column">
        <div class="dispatch-card">
          <div class="card-header">
            <div class="header-title">
              <span class="title-icon">🎯</span>
              <h3>智能调度推荐</h3>
            </div>
            <el-tag type="success" size="small" effect="dark">AI驱动</el-tag>
          </div>
          <div class="card-body">
            <div class="dispatch-info" v-if="selectedArea">
              <div class="info-header">
                <span class="info-title">已选择区域</span>
                <el-tag :type="getDensityTagType(selectedArea.density)" size="small">
                  {{ getDensityText(selectedArea.density) }}
                </el-tag>
              </div>
              <div class="info-details">
                <div class="detail-row">
                  <span class="detail-label">位置:</span>
                  <span class="detail-value">{{ selectedArea.location }}</span>
                </div>
                <div class="detail-row">
                  <span class="detail-label">面积:</span>
                  <span class="detail-value">{{ selectedArea.area }}km²</span>
                </div>
                <div class="detail-row">
                  <span class="detail-label">主要类型:</span>
                  <span class="detail-value">{{ selectedArea.type }}</span>
                </div>
              </div>
            </div>
            <div class="recommend-ships" v-if="recommendedShips.length > 0">
              <div class="recommend-title">推荐清理船</div>
              <div class="ship-list">
                <div 
                  class="ship-item" 
                  v-for="ship in recommendedShips" 
                  :key="ship.id"
                  :class="{ selected: ship.id === selectedShipId }"
                  @click="selectShip(ship)">
                  <div class="ship-rank">{{ ship.rank }}</div>
                  <div class="ship-info">
                    <div class="ship-name">{{ ship.name }}</div>
                    <div class="ship-meta">
                      <span class="meta-item">
                        <span class="meta-label">距离:</span>
                        <span class="meta-value">{{ ship.distance }}km</span>
                      </span>
                      <span class="meta-item">
                        <span class="meta-label">能力:</span>
                        <span class="meta-value">{{ ship.capacity }}吨/天</span>
                      </span>
                    </div>
                    <div class="ship-status-bar">
                      <span class="status-dot" :class="ship.statusClass"></span>
                      <span class="status-text">{{ ship.statusText }}</span>
                    </div>
                  </div>
                  <div class="ship-score">
                    <div class="score-value">{{ ship.score }}</div>
                    <div class="score-label">匹配度</div>
                  </div>
                </div>
              </div>
            </div>
            <div class="dispatch-actions">
              <el-button type="primary" size="small" @click="oneClickDispatch" :disabled="!selectedShipId">
                <el-icon><Position /></el-icon>
                一键指派
              </el-button>
              <el-button size="small" @click="cancelDispatch">取消</el-button>
            </div>
          </div>
        </div>

        <!-- 清理任务管理 - 下拉式内容 -->
        <div class="task-list-card">
          <div class="card-header" @click="toggleTaskList">
            <div class="header-title">
              <span class="title-icon">📋</span>
              <h3>清理任务管理</h3>
              <span class="record-count">共{{ taskList.length }}条</span>
            </div>
            <div class="header-actions">
              <el-icon class="expand-icon" :class="{ expanded: taskListExpanded }">
                <ArrowDown />
              </el-icon>
            </div>
          </div>
          <el-collapse-transition>
            <div class="card-body" v-show="taskListExpanded">
              <div class="task-filters">
                <el-select v-model="taskFilter" size="small" style="width: 100px;" @change="filterTasks">
                  <el-option label="全部" value="all" />
                  <el-option label="紧急" value="urgent" />
                  <el-option label="逾期" value="overdue" />
                </el-select>
                <el-input
                  v-model="taskSearch"
                  size="small"
                  placeholder="搜索任务..."
                  prefix-icon="Search"
                  style="width: 140px;"
                  clearable
                  @input="filterTasks"
                />
              </div>
              <div class="task-list">
                <div 
                  class="task-item" 
                  v-for="task in filteredTaskList" 
                  :key="task.id"
                  :class="[task.priority, { overdue: task.isOverdue }]"
                  @click="viewTaskDetail(task)">
                  <div class="task-priority-bar" :class="task.priority"></div>
                  <div class="task-content">
                    <div class="task-header">
                      <div class="task-title">{{ task.location }}</div>
                      <el-tag :type="getTaskStatusTag(task.status)" size="small" effect="dark">
                        {{ task.status }}
                      </el-tag>
                    </div>
                    <div class="task-meta">
                      <span class="meta-item">
                        <el-icon><Location /></el-icon>
                        {{ task.area }}km²
                      </span>
                      <span class="meta-item">
                        <el-icon><Clock /></el-icon>
                        {{ task.deadline }}
                      </span>
                      <span class="meta-item" v-if="task.ship">
                        <el-icon><Ship /></el-icon>
                        {{ task.ship }}
                      </span>
                    </div>
                    <div class="task-progress" v-if="task.status === '进行中'">
                      <div class="progress-bar">
                        <div class="progress-fill" :style="{ width: task.progress + '%' }"></div>
                      </div>
                      <span class="progress-text">{{ task.progress }}%</span>
                    </div>
                  </div>
                </div>
              </div>
              <div class="task-footer" v-if="taskList.length > 0">
                <span class="footer-info">显示 {{ filteredTaskList.length }} / {{ taskList.length }} 条任务</span>
                <el-button type="text" size="small" @click="viewAllTasks">查看全部</el-button>
              </div>
            </div>
          </el-collapse-transition>
        </div>
      </div>
    </div>

    <!-- 底部可下拉区域：清理轨迹回放 -->
    <div class="bottom-section">
      <div class="trajectory-card">
        <div class="card-header" @click="toggleTrajectorySection">
          <div class="header-title">
            <span class="title-icon">📍</span>
            <h3>清理轨迹回放</h3>
          </div>
          <div class="header-actions">
            <el-icon class="expand-icon" :class="{ expanded: trajectorySectionExpanded }">
              <ArrowDown />
            </el-icon>
          </div>
        </div>
        <el-collapse-transition>
          <div class="card-body" v-show="trajectorySectionExpanded">
            <div class="trajectory-controls">
              <el-select v-model="selectedShip" size="small" style="width: 120px;" @change="loadTrajectory">
                <el-option v-for="ship in cleanupShips" :key="ship.id" :label="ship.name" :value="ship.id" />
              </el-select>
              <el-date-picker
                v-model="trajectoryDate"
                type="date"
                size="small"
                placeholder="选择日期"
                style="width: 140px;"
                @change="loadTrajectory"/>
            </div>
            <div class="trajectory-timeline">
              <div class="timeline-bar">
                <div class="timeline-progress" :style="{ width: trajectoryProgress + '%' }"></div>
                <div class="timeline-marker" :style="{ left: trajectoryProgress + '%' }"></div>
              </div>
              <div class="timeline-labels">
                <span>{{ trajectoryStartTime }}</span>
                <span>{{ trajectoryEndTime }}</span>
              </div>
            </div>
            <div class="trajectory-actions">
              <el-button-group>
                <el-button size="small" @click="rewindTrajectory">
                  <el-icon><DArrowLeft /></el-icon>
                </el-button>
                <el-button size="small" @click="toggleTrajectoryPlay">
                  <el-icon v-if="trajectoryPlaying"><VideoPause /></el-icon>
                  <el-icon v-else><VideoPlay /></el-icon>
                </el-button>
                <el-button size="small" @click="forwardTrajectory">
                  <el-icon><DArrowRight /></el-icon>
                </el-button>
              </el-button-group>
              <el-select v-model="playSpeed" size="small" style="width: 80px;">
                <el-option label="1x" :value="1" />
                <el-option label="2x" :value="2" />
                <el-option label="4x" :value="4" />
              </el-select>
              <el-button size="small" @click="toggleTrajectoryVisibility">
                {{ showTrajectory ? '隐藏轨迹' : '显示轨迹' }}
              </el-button>
            </div>
            <div class="trajectory-stats">
              <div class="stat-item">
                <span class="stat-label">作业距离</span>
                <span class="stat-value">{{ trajectoryData.distance }}km</span>
              </div>
              <div class="stat-item">
                <span class="stat-label">清理面积</span>
                <span class="stat-value">{{ trajectoryData.area }}km²</span>
              </div>
              <div class="stat-item">
                <span class="stat-label">作业时长</span>
                <span class="stat-value">{{ trajectoryData.duration }}h</span>
              </div>
            </div>
          </div>
        </el-collapse-transition>
      </div>
    </div>


    <el-dialog 
      v-model="showTaskDetailDialog" 
      :title="taskDetailData.location" 
      width="600px"
      class="task-detail-dialog"
      destroy-on-close>
      <div class="task-detail-content" v-if="taskDetailData">
        <div class="detail-section">
          <div class="section-title">任务信息</div>
          <div class="info-grid">
            <div class="info-item">
              <span class="info-label">任务编号</span>
              <span class="info-value">{{ taskDetailData.id }}</span>
            </div>
            <div class="info-item">
              <span class="info-label">优先级</span>
              <span class="info-value" :class="taskDetailData.priority">{{ taskDetailData.priority }}</span>
            </div>
            <div class="info-item">
              <span class="info-label">状态</span>
              <span class="info-value">{{ taskDetailData.status }}</span>
            </div>
            <div class="info-item">
              <span class="info-label">截止时间</span>
              <span class="info-value" :class="{ overdue: taskDetailData.isOverdue }">{{ taskDetailData.deadline }}</span>
            </div>
          </div>
        </div>
        <div class="detail-section">
          <div class="section-title">执行情况</div>
          <div class="execution-info">
            <div class="executor" v-if="taskDetailData.ship">
              <span class="executor-label">执行船只:</span>
              <span class="executor-value">{{ taskDetailData.ship }}</span>
            </div>
            <div class="progress-section" v-if="taskDetailData.status === '进行中'">
              <span class="progress-label">完成进度:</span>
              <div class="progress-bar-large">
                <div class="progress-fill" :style="{ width: taskDetailData.progress + '%' }"></div>
              </div>
              <span class="progress-value">{{ taskDetailData.progress }}%</span>
            </div>
          </div>
        </div>
      </div>
      <template #footer>
        <el-button @click="showTaskDetailDialog = false">关闭</el-button>
        <el-button type="primary" @click="dispatchTask(taskDetailData)" v-if="taskDetailData.status === '待执行'">
          派发任务
        </el-button>
        <el-button type="success" @click="completeTask(taskDetailData)" v-if="taskDetailData.status === '进行中'">
          完成任务
        </el-button>
      </template>
    </el-dialog>

    <el-dialog 
      v-model="showShipDetailDialog" 
      :title="shipDetailData.name" 
      width="500px"
      class="ship-detail-dialog"
      destroy-on-close>
      <div class="ship-detail-content" v-if="shipDetailData">
        <div class="ship-status-section">
          <div class="status-icon" :class="shipDetailData.statusClass">🚢</div>
          <div class="status-info">
            <div class="status-text">{{ shipDetailData.statusText }}</div>
            <div class="status-desc">{{ shipDetailData.statusDesc }}</div>
          </div>
        </div>
        <div class="ship-stats">
          <div class="stat-item">
            <div class="stat-value">{{ shipDetailData.capacity }}吨/天</div>
            <div class="stat-label">清理能力</div>
          </div>
          <div class="stat-item">
            <div class="stat-value">{{ shipDetailData.efficiency }}%</div>
            <div class="stat-label">作业效率</div>
          </div>
          <div class="stat-item">
            <div class="stat-value">{{ shipDetailData.completedTasks }}</div>
            <div class="stat-label">完成任务</div>
          </div>
        </div>
        <div class="current-task" v-if="shipDetailData.currentTask">
          <div class="task-label">当前任务</div>
          <div class="task-info">{{ shipDetailData.currentTask }}</div>
        </div>
      </div>
      <template #footer>
        <el-button @click="showShipDetailDialog = false">关闭</el-button>
        <el-button type="primary" @click="assignTaskToShip(shipDetailData)" v-if="shipDetailData.status === 'idle'">
          指派任务
        </el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted, onUnmounted, nextTick, watch } from 'vue'
import { 
  Refresh, Aim, Download, Location, Clock, Ship, Position,
  VideoPlay, VideoPause, DArrowLeft, DArrowRight, ArrowDown, Search
} from '@element-plus/icons-vue'
import { ElMessage } from 'element-plus'
import * as echarts from 'echarts'
import { FenbuMap } from '@/router/fenbutu'

// 状态变量
const loading = ref(false)
const currentTime = ref('')
const mapDisplayMode = ref('overview')
const showTrajectory = ref(true)
const trajectoryPlaying = ref(false)
const trajectoryProgress = ref(0)
const playSpeed = ref(1)
const selectedShip = ref(1)
const trajectoryDate = ref(new Date())
const selectedArea = ref(null)
const selectedShipId = ref(null)
const taskFilter = ref('all')
const taskSearch = ref('')
const efficiencyPeriod = ref('today')
const showTaskDetailDialog = ref(false)
const showShipDetailDialog = ref(false)
const taskDetailData = ref({})
const shipDetailData = ref({})
const taskListExpanded = ref(true) // 默认展开
const trajectorySectionExpanded = ref(false) // 默认收起

// 天地图相关
let fenbuMap = null
let fenbuMapConfig = {
  containerId: 'trash-tianditu-map',
  center: { lon: 113.7, lat: 21.9 },
  zoom: 10,
  minZoom: 10,
  maxZoom: 10,
  draggable: false,
  scrollWheelZoom: false,
  doubleClickZoom: false,
  keyboard: false
}

const kpiData = reactive({
  todayCleaned: 23.9,
  todayTrend: 12.5,
  hotspotCount: 8,
  hotspotTrend: 2,
  pendingTasks: 12,
  efficiency: 91.2,
  efficiencyTrend: 3.8,
  avgResponseTime: 2.3,
  resourceUtilization: 87.5,
  utilizationTrend: 5.2
})

const trashAreas = reactive([])
const cleanupShips = reactive([])

const trajectoryData = reactive({
  distance: 15.8,
  area: 4.2,
  duration: 6.5
})

const trajectoryStartTime = ref('06:00')
const trajectoryEndTime = ref('18:00')

const trajectoryPaths = reactive([
  { id: 1, d: 'M 15 35 L 25 40 L 35 38 L 45 42 L 50 45', status: 'completed' },
  { id: 2, d: 'M 50 45 L 55 48 L 60 46', status: 'current' }
])

const trajectoryPoints = reactive([
  { id: 1, cx: 15, cy: 35, status: 'completed' },
  { id: 2, cx: 25, cy: 40, status: 'completed' },
  { id: 3, cx: 35, cy: 38, status: 'completed' },
  { id: 4, cx: 45, cy: 42, status: 'completed' },
  { id: 5, cx: 50, cy: 45, status: 'current' }
])

const recommendedShips = computed(() => {
  if (!selectedArea.value) return []
  return [
    { id: 1, name: '清理船01号', rank: 1, distance: 2.5, capacity: 8.5, statusClass: 'idle', statusText: '空闲', score: 95 },
    { id: 5, name: '清理船05号', rank: 2, distance: 4.2, capacity: 7.5, statusClass: 'idle', statusText: '空闲', score: 82 },
    { id: 2, name: '清理船02号', rank: 3, distance: 1.8, capacity: 7.2, statusClass: 'working', statusText: '作业中(预计2h后空闲)', score: 65 }
  ]
})

const taskList = reactive([
  { id: 'TASK-001', location: '恒兴番禺-中心', area: 8.5, priority: 'urgent', status: '待执行', deadline: '2025-07-15 18:00', ship: null, progress: 0, isOverdue: false },
  { id: 'TASK-002', location: '恒兴南沙-东区', area: 6.8, priority: 'urgent', status: '进行中', deadline: '2025-07-15 16:00', ship: '清理船02号', progress: 65, isOverdue: false },
  { id: 'TASK-003', location: '太二佛山-北区', area: 5.2, priority: 'high', status: '待执行', deadline: '2025-07-15 20:00', ship: null, progress: 0, isOverdue: false },
  { id: 'TASK-004', location: '恒兴阳江-沿海', area: 4.6, priority: 'high', status: '进行中', deadline: '2025-07-15 17:00', ship: '清理船03号', progress: 42, isOverdue: false },
  { id: 'TASK-005', location: '恒兴南沙-西区', area: 3.5, priority: 'medium', status: '待执行', deadline: '2025-07-16 10:00', ship: null, progress: 0, isOverdue: false },
  { id: 'TASK-006', location: '太二河源-东区', area: 3.8, priority: 'medium', status: '已完成', deadline: '2025-07-14 18:00', ship: '清理船01号', progress: 100, isOverdue: false },
  { id: 'TASK-007', location: '太二佛山-南区', area: 2.1, priority: 'low', status: '待执行', deadline: '2025-07-16 14:00', ship: null, progress: 0, isOverdue: false },
  { id: 'TASK-008', location: '恒兴湛江-港口', area: 1.8, priority: 'low', status: '已完成', deadline: '2025-07-14 12:00', ship: '清理船05号', progress: 100, isOverdue: false }
])

const filteredTaskList = computed(() => {
  let result = [...taskList]
  
  // 按优先级筛选
  if (taskFilter.value === 'urgent') {
    result = result.filter(t => t.priority === 'urgent')
  } else if (taskFilter.value === 'overdue') {
    result = result.filter(t => t.isOverdue)
  }
  
  // 按搜索词筛选
  if (taskSearch.value) {
    const searchLower = taskSearch.value.toLowerCase()
    result = result.filter(t => 
      t.location.toLowerCase().includes(searchLower) || 
      t.id.toLowerCase().includes(searchLower)
    )
  }
  
  // 按优先级排序
  return result.sort((a, b) => {
    const priorityOrder = { urgent: 0, high: 1, medium: 2, low: 3 }
    return priorityOrder[a.priority] - priorityOrder[b.priority]
  })
})

const efficiencyStats = reactive([
  { label: '平均效率', value: '89.5%', trend: 'up', change: '+2.3%' },
  { label: '单位成本', value: '¥128/吨', trend: 'down', change: '-8.5%' },
  { label: '资源利用', value: '87.5%', trend: 'up', change: '+5.2%' },
  { label: '完成率', value: '94.2%', trend: 'up', change: '+3.8%' }
])

// 方法
const getDensityClass = (density) => {
  if (density === 1) return 'low'
  if (density === 2) return 'medium'
  if (density === 3) return 'high'
  return 'critical'
}

const getDensityText = (density) => {
  const texts = { 1: '低密度', 2: '中密度', 3: '高密度', 4: '严重' }
  return texts[density] || '未知'
}

const getDensityTagType = (density) => {
  const types = { 1: 'success', 2: 'warning', 3: 'danger', 4: 'danger' }
  return types[density] || 'info'
}

const getTaskStatusTag = (status) => {
  const types = { '待执行': 'info', '进行中': 'warning', '已完成': 'success' }
  return types[status] || 'info'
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

const showDispatchPanel = () => ElMessage.info('请先在地图上选择需要清理的区域')
const exportReport = () => ElMessage.success('海漂垃圾治理报告导出成功')
const switchMapMode = () => {
  const modes = { overview: '总图', density: '垃圾密度', priority: '清理优先级', ship: '清理船状态' }
  ElMessage.success(`已切换至${modes[mapDisplayMode.value]}视图`)
}

const handleAreaClick = (area) => {
  selectedArea.value = area
  selectedShipId.value = null
  if (area.density >= 3) {
    ElMessage.success(`已选择高密度区域: ${area.location}，正在推荐最优清理船...`)
  }
}

const handleShipClick = (ship) => {
  shipDetailData.value = {
    ...ship,
    statusClass: ship.status,
    statusText: ship.status === 'idle' ? '空闲' : ship.status === 'working' ? '作业中' : '离线',
    statusDesc: ship.status === 'idle' ? '可立即执行任务' : ship.status === 'working' ? '正在执行清理任务' : '设备维护中',
    currentTask: ship.status === 'working' ? 'TASK-002 恒兴南沙-东区' : null
  }
  showShipDetailDialog.value = true
}

const selectShip = (ship) => {
  selectedShipId.value = ship.id
}

const oneClickDispatch = () => {
  if (!selectedShipId.value || !selectedArea.value) return
  const ship = recommendedShips.value.find(s => s.id === selectedShipId.value)
  ElMessage.success(`已指派 ${ship.name} 前往 ${selectedArea.value.location} 执行清理任务`)
  selectedArea.value = null
  selectedShipId.value = null
}

const cancelDispatch = () => {
  selectedArea.value = null
  selectedShipId.value = null
}

const loadTrajectory = () => {
  ElMessage.success('轨迹数据已加载')
}

const rewindTrajectory = () => {
  trajectoryProgress.value = Math.max(0, trajectoryProgress.value - 10)
}

const forwardTrajectory = () => {
  trajectoryProgress.value = Math.min(100, trajectoryProgress.value + 10)
}

const toggleTrajectoryPlay = () => {
  trajectoryPlaying.value = !trajectoryPlaying.value
  if (trajectoryPlaying.value) {
    trajectoryTimer = setInterval(() => {
      trajectoryProgress.value = Math.min(100, trajectoryProgress.value + 1)
      if (trajectoryProgress.value >= 100) {
        trajectoryPlaying.value = false
        clearInterval(trajectoryTimer)
      }
    }, 100 / playSpeed.value)
  } else {
    clearInterval(trajectoryTimer)
  }
}

const toggleTrajectoryVisibility = () => {
  showTrajectory.value = !showTrajectory.value
}

const toggleTaskList = () => {
  taskListExpanded.value = !taskListExpanded.value
}

const toggleTrajectorySection = () => {
  trajectorySectionExpanded.value = !trajectorySectionExpanded.value
}

const filterTasks = () => {
  // computed 会自动处理
}

const viewAllTasks = () => {
  taskFilter.value = 'all'
  taskSearch.value = ''
}

const viewTaskDetail = (task) => {
  taskDetailData.value = task
  showTaskDetailDialog.value = true
}

const dispatchTask = (task) => {
  ElMessage.success(`任务 ${task.id} 已派发`)
  showTaskDetailDialog.value = false
}

const completeTask = (task) => {
  ElMessage.success(`任务 ${task.id} 已完成`)
  showTaskDetailDialog.value = false
}

const assignTaskToShip = (ship) => {
  ElMessage.success(`已为 ${ship.name} 指派新任务`)
  showShipDetailDialog.value = false
}

const efficiencyChartRef = ref(null)
let efficiencyChart = null
let trajectoryTimer = null

const initEfficiencyChart = () => {
  if (!efficiencyChartRef.value) return
  
  if (efficiencyChart) efficiencyChart.dispose()
  efficiencyChart = echarts.init(efficiencyChartRef.value)
  
  const option = {
    tooltip: { trigger: 'axis' },
    grid: { left: '3%', right: '4%', bottom: '3%', top: '10%', containLabel: true },
    xAxis: {
      type: 'category',
      data: ['清理船01', '清理船02', '清理船03', '清理船04', '清理船05'],
      axisLine: { lineStyle: { color: '#3a3a4a' } },
      axisLabel: { color: '#8a8a9a', fontSize: 10 }
    },
    yAxis: [
      { type: 'value', name: '效率%', nameTextStyle: { color: '#8a8a9a' }, axisLine: { lineStyle: { color: '#3a3a4a' } }, axisLabel: { color: '#8a8a9a' }, splitLine: { lineStyle: { color: '#2a2a3a' } } },
      { type: 'value', name: '成本', nameTextStyle: { color: '#8a8a9a' }, axisLine: { lineStyle: { color: '#3a3a4a' } }, axisLabel: { color: '#8a8a9a' }, splitLine: { show: false } }
    ],
    series: [
      { name: '效率', type: 'bar', data: [92, 88, 85, 95, 90], itemStyle: { color: '#409eff', borderRadius: [4, 4, 0, 0] } },
      { name: '成本', type: 'line', yAxisIndex: 1, data: [120, 135, 142, 115, 128], lineStyle: { color: '#67c23a' }, itemStyle: { color: '#67c23a' } }
    ]
  }
  
  efficiencyChart.setOption(option)
}

const loadTiandituConfig = async () => {
  try {
    const response = await fetch('/data/config.json')
    if (!response.ok) {
      throw new Error('配置文件加载失败')
    }
    
    const config = await response.json()
    if (config.tianditu && config.tianditu.tk) {
      fenbuMapConfig.tk = config.tianditu.tk
      console.log('海漂垃圾分布图天地图API密钥加载成功')
    } else {
      throw new Error('配置文件中未找到天地图API密钥')
    }
  } catch (error) {
    console.error('加载海漂垃圾分布图天地图配置失败:', error)
  }
}

const initFenbuMap = async () => {
  try {
    console.log('开始初始化天地图...')
    
    await loadTiandituConfig()
    
    const mapContainer = document.getElementById('trash-tianditu-map')
    if (!mapContainer) {
      throw new Error('地图容器不存在')
    }
    
    fenbuMap = new FenbuMap(fenbuMapConfig)
    await fenbuMap.init()
    
    console.log('天地图初始化成功')
    
    const loadingText = mapContainer.querySelector('div')
    if (loadingText) {
      loadingText.style.display = 'none'
    }
    
    ElMessage.success('地图初始化成功')
  } catch (error) {
    console.error('天地图初始化失败:', error)
    ElMessage.error('天地图初始化失败，显示原有地图')
    
    const originalMap = document.querySelector('.trash-map')
    if (originalMap) {
      originalMap.style.display = 'block'
    }
    
    const tiandituMap = document.getElementById('trash-tianditu-map')
    if (tiandituMap) {
      tiandituMap.style.display = 'none'
    }
  }
}

const loadTrashAreasFromGeoJSON = async () => {
  try {
    const response = await fetch('/data/marine-supervision-geojson/trash_density_areas.geojson')
    if (!response.ok) {
      throw new Error('垃圾密度GeoJSON文件加载失败')
    }
    
    const geojsonData = await response.json()
    
    if (!geojsonData.features || !Array.isArray(geojsonData.features)) {
      throw new Error('垃圾密度GeoJSON数据格式错误: 缺少features数组')
    }
    
    trashAreas.splice(0, trashAreas.length)
    
    geojsonData.features.forEach(feature => {
      const properties = feature.properties
      const coordinates = feature.geometry.coordinates
      
      const lon = coordinates[0]
      const lat = coordinates[1]
      
      const lonRange = 0.5
      const latRange = 0.5
      const x = ((lon - (fenbuMapConfig.center.lon - lonRange)) / (lonRange * 2)) * 80 + 10
      const y = ((lat - (fenbuMapConfig.center.lat - latRange)) / (latRange * 2)) * 80 + 10
      
      const size = properties.density * 15 + 30
      
      trashAreas.push({
        id: properties.id,
        location: properties.location,
        density: properties.density,
        type: properties.type,
        area: properties.area,
        x: Math.max(5, Math.min(95, x)),
        y: Math.max(5, Math.min(95, y)),
        size: size,
        lon: lon,
        lat: lat
      })
    })
    
    console.log('垃圾密度GeoJSON数据加载成功，共加载', trashAreas.length, '个垃圾区域')
    kpiData.hotspotCount = trashAreas.length
    
  } catch (error) {
    console.error('加载垃圾密度GeoJSON数据失败:', error)
  }
}

const loadCleanupShipsFromGeoJSON = async () => {
  try {
    const response = await fetch('/data/marine-supervision-geojson/cleanup_ships_status.geojson')
    if (!response.ok) {
      throw new Error('清理船状态GeoJSON文件加载失败')
    }
    
    const geojsonData = await response.json()
    
    if (!geojsonData.features || !Array.isArray(geojsonData.features)) {
      throw new Error('清理船状态GeoJSON数据格式错误: 缺少features数组')
    }
    
    cleanupShips.splice(0, cleanupShips.length)
    
    geojsonData.features.forEach(feature => {
      const properties = feature.properties
      const coordinates = feature.geometry.coordinates
      
      const lon = coordinates[0]
      const lat = coordinates[1]
      
      const lonRange = 0.5
      const latRange = 0.5
      const x = ((lon - (fenbuMapConfig.center.lon - lonRange)) / (lonRange * 2)) * 80 + 10
      const y = ((lat - (fenbuMapConfig.center.lat - latRange)) / (latRange * 2)) * 80 + 10
      
      cleanupShips.push({
        id: properties.id,
        name: properties.name,
        status: properties.status,
        capacity: properties.capacity,
        efficiency: properties.efficiency,
        completedTasks: properties.completedTasks,
        currentLocation: properties.currentLocation || '未知位置',
        x: Math.max(5, Math.min(95, x)),
        y: Math.max(5, Math.min(95, y)),
        lon: lon,
        lat: lat
      })
    })
    
    console.log('清理船状态GeoJSON数据加载成功，共加载', cleanupShips.length, '艘清理船')
    kpiData.cleanupShips = cleanupShips.length
    
  } catch (error) {
    console.error('加载清理船状态GeoJSON数据失败:', error)
  }
}

let timer
onMounted(() => {
  updateTime()
  timer = setInterval(updateTime, 5000)
  initFenbuMap()
  nextTick(async () => {
    await loadTrashAreasFromGeoJSON()
    await loadCleanupShipsFromGeoJSON()
    initEfficiencyChart()
  })
})

onUnmounted(() => {
  if (timer) clearInterval(timer)
  if (trajectoryTimer) clearInterval(trajectoryTimer)
  if (efficiencyChart) efficiencyChart.dispose()
  if (fenbuMap) {
    fenbuMap.destroy()
    fenbuMap = null
  }
})
</script>

<style scoped>
.trash-page {
  min-height: 100vh;
  background: linear-gradient(135deg, #0a1628 0%, #1a2a4a 50%, #0d1f3c 100%);
  padding: 16px;
  color: #e0e6ed;
  display: flex;
  flex-direction: column;
  gap: 12px;
  overflow: hidden;
  height: 100vh;
}

/* ===== 头部样式 ===== */
.page-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 12px 20px;
  background: linear-gradient(135deg, rgba(26, 42, 74, 0.9) 0%, rgba(13, 31, 60, 0.95) 100%);
  border-radius: 12px;
  border: 1px solid rgba(64, 158, 255, 0.2);
  box-shadow: 0 4px 20px rgba(0, 0, 0, 0.3);
  flex-shrink: 0;
}

.header-left {
  display: flex;
  align-items: center;
  gap: 20px;
}

.title-group {
  display: flex;
  flex-direction: column;
  gap: 4px;
}

.page-title {
  font-size: 22px;
  font-weight: 700;
  color: #fff;
  display: flex;
  align-items: center;
  gap: 10px;
  margin: 0;
}

.title-icon {
  font-size: 24px;
}

.page-subtitle {
  font-size: 12px;
  color: #8a9bb5;
  margin: 0;
}

.header-stats {
  display: flex;
  align-items: center;
  gap: 16px;
}

.stat-item {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 2px;
}

.stat-value {
  font-size: 14px;
  font-weight: 600;
  color: #fff;
}

.stat-value.online {
  color: #67c23a;
}

.stat-label {
  font-size: 11px;
  color: #8a9bb5;
}

.stat-divider {
  width: 1px;
  height: 30px;
  background: linear-gradient(180deg, transparent, rgba(64, 158, 255, 0.3), transparent);
}

.header-right {
  display: flex;
  gap: 8px;
}

.action-btn {
  background: linear-gradient(135deg, rgba(64, 158, 255, 0.15) 0%, rgba(64, 158, 255, 0.05) 100%);
  border: 1px solid rgba(64, 158, 255, 0.3);
  color: #409eff;
  padding: 6px 16px;
  border-radius: 8px;
  font-weight: 500;
  font-size: 13px;
  transition: all 0.3s ease;
}

.action-btn:hover {
  background: linear-gradient(135deg, rgba(64, 158, 255, 0.25) 0%, rgba(64, 158, 255, 0.15) 100%);
  border-color: rgba(64, 158, 255, 0.5);
  transform: translateY(-2px);
}

.action-btn.warning {
  background: linear-gradient(135deg, rgba(230, 162, 60, 0.15) 0%, rgba(230, 162, 60, 0.05) 100%);
  border-color: rgba(230, 162, 60, 0.3);
  color: #e6a23c;
}

.action-btn.warning:hover {
  background: linear-gradient(135deg, rgba(230, 162, 60, 0.25) 0%, rgba(230, 162, 60, 0.15) 100%);
  border-color: rgba(230, 162, 60, 0.5);
}

.action-btn.primary {
  background: linear-gradient(135deg, #409eff 0%, #337ecc 100%);
  border-color: #409eff;
  color: #fff;
}

.action-btn.primary:hover {
  background: linear-gradient(135deg, #66b1ff 0%, #409eff 100%);
}

/* ===== KPI卡片样式 ===== */
.kpi-section {
  flex-shrink: 0;
  margin-bottom: 0;
}

.kpi-grid {
  display: grid;
  grid-template-columns: repeat(6, 1fr);
  gap: 12px;
}

.kpi-card {
  position: relative;
  padding: 12px;
  background: linear-gradient(135deg, rgba(26, 42, 74, 0.8) 0%, rgba(13, 31, 60, 0.9) 100%);
  border-radius: 10px;
  border: 1px solid rgba(64, 158, 255, 0.15);
  overflow: hidden;
  transition: all 0.3s ease;
  display: flex;
  align-items: center;
  justify-content: space-between;
}

.kpi-card:hover {
  transform: translateY(-2px);
  border-color: rgba(64, 158, 255, 0.3);
  box-shadow: 0 6px 16px rgba(0, 0, 0, 0.3);
}

.kpi-glow {
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  height: 2px;
  background: linear-gradient(90deg, transparent, rgba(64, 158, 255, 0.5), transparent);
}

.kpi-card.success .kpi-glow {
  background: linear-gradient(90deg, transparent, rgba(103, 194, 58, 0.5), transparent);
}

.kpi-card.danger .kpi-glow {
  background: linear-gradient(90deg, transparent, rgba(245, 108, 108, 0.5), transparent);
}

.kpi-card.warning .kpi-glow {
  background: linear-gradient(90deg, transparent, rgba(230, 162, 60, 0.5), transparent);
}

.kpi-card.highlight .kpi-glow {
  background: linear-gradient(90deg, transparent, rgba(144, 147, 153, 0.5), transparent);
}

.kpi-icon {
  width: 32px;
  height: 32px;
  border-radius: 8px;
  background: rgba(64, 158, 255, 0.15);
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
}

.kpi-icon svg {
  width: 18px;
  height: 18px;
  color: #409eff;
}

.kpi-card.success .kpi-icon {
  background: rgba(103, 194, 58, 0.15);
}

.kpi-card.success .kpi-icon svg {
  color: #67c23a;
}

.kpi-card.danger .kpi-icon {
  background: rgba(245, 108, 108, 0.15);
}

.kpi-card.danger .kpi-icon svg {
  color: #f56c6c;
}

.kpi-card.warning .kpi-icon {
  background: rgba(230, 162, 60, 0.15);
}

.kpi-card.warning .kpi-icon svg {
  color: #e6a23c;
}

.kpi-content {
  flex: 1;
  margin: 0 8px;
}

.kpi-value {
  font-size: 22px;
  font-weight: 700;
  color: #fff;
  line-height: 1.2;
}

.kpi-label {
  font-size: 11px;
  color: #8a9bb5;
  margin-top: 2px;
}

.kpi-trend {
  display: flex;
  align-items: center;
  gap: 2px;
  font-size: 11px;
  padding: 3px 6px;
  border-radius: 4px;
  width: fit-content;
  flex-shrink: 0;
}

.kpi-trend.positive {
  background: rgba(103, 194, 58, 0.15);
  color: #67c23a;
}

.kpi-trend.negative {
  background: rgba(245, 108, 108, 0.15);
  color: #f56c6c;
}

.kpi-trend.neutral {
  background: rgba(144, 147, 153, 0.15);
  color: #909399;
}

/* ===== 主内容区域 ===== */
.main-content {
  display: grid;
  grid-template-columns: 1fr 380px;
  gap: 12px;
  flex: 1;
  min-height: 0;
  overflow: hidden;
}

/* 左侧双列布局 */
.left-column {
  display: flex;
  flex-direction: column;
  gap: 12px;
  height: 100%;
  overflow: hidden;
}

.map-card {
  flex: 1;
  min-height: 0;
  background: linear-gradient(135deg, rgba(26, 42, 74, 0.8) 0%, rgba(13, 31, 60, 0.9) 100%);
  border-radius: 12px;
  border: 1px solid rgba(64, 158, 255, 0.15);
  overflow: hidden;
  display: flex;
  flex-direction: column;
}

.efficiency-card {
  flex: 0 0 240px;
  background: linear-gradient(135deg, rgba(26, 42, 74, 0.8) 0%, rgba(13, 31, 60, 0.9) 100%);
  border-radius: 12px;
  border: 1px solid rgba(64, 158, 255, 0.15);
  overflow: hidden;
  display: flex;
  flex-direction: column;
}

/* 右侧双列布局 */
.right-column {
  display: flex;
  flex-direction: column;
  gap: 12px;
  height: 100%;
  overflow: hidden;
}

.dispatch-card {
  flex: 0 0 auto;
  min-height: 0;
  background: linear-gradient(135deg, rgba(26, 42, 74, 0.8) 0%, rgba(13, 31, 60, 0.9) 100%);
  border-radius: 12px;
  border: 1px solid rgba(64, 158, 255, 0.15);
  overflow: hidden;
  display: flex;
  flex-direction: column;
  max-height: 320px;
}

.task-list-card {
  flex: 1 1 auto;
  min-height: 0;
  background: linear-gradient(135deg, rgba(26, 42, 74, 0.8) 0%, rgba(13, 31, 60, 0.9) 100%);
  border-radius: 12px;
  border: 1px solid rgba(64, 158, 255, 0.15);
  overflow: hidden;
  display: flex;
  flex-direction: column;
}

/* ===== 卡片通用样式 ===== */
.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 12px 16px;
  border-bottom: 1px solid rgba(64, 158, 255, 0.1);
  background: rgba(0, 0, 0, 0.2);
  cursor: pointer;
  flex-shrink: 0;
}

.header-title {
  display: flex;
  align-items: center;
  gap: 8px;
}

.header-title .title-icon {
  font-size: 16px;
}

.header-title h3 {
  margin: 0;
  font-size: 15px;
  font-weight: 600;
  color: #fff;
}

.header-actions {
  display: flex;
  align-items: center;
  gap: 8px;
}

.expand-icon {
  font-size: 18px;
  color: #8a9bb5;
  transition: transform 0.3s ease;
}

.expand-icon.expanded {
  transform: rotate(180deg);
}

.card-body {
  flex: 1 1 auto;
  padding: 16px;
  overflow-y: auto;
  min-height: 0;
  display: flex;
  flex-direction: column;
}

/* ===== 地图容器样式 ===== */
.map-wrapper {
  position: relative;
  height: 280px;
  min-height: 280px;
  width: 100%;
}

.tianditu-map-container {
  width: 100%;
  height: 280px;
  border: 1px solid rgba(64, 158, 255, 0.2);
  position: absolute;
  top: 0;
  left: 0;
  z-index: 1;
  background: rgba(0, 0, 0, 0.3);
}

.trash-map {
  height: 280px;
  background: transparent;
  border-radius: 8px;
  position: absolute;
  top: 0;
  left: 0;
  width: 100%;
  z-index: 2;
  overflow: hidden;
}

.map-grid {
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background-image: 
    linear-gradient(rgba(64, 158, 255, 0.05) 1px, transparent 1px),
    linear-gradient(90deg, rgba(64, 158, 255, 0.05) 1px, transparent 1px);
  background-size: 40px 40px;
}

.trash-area {
  position: absolute;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  cursor: pointer;
  transition: all 0.3s ease;
  transform: translate(-50%, -50%);
  z-index: 10;
}

.trash-area:hover {
  transform: translate(-50%, -50%) scale(1.15);
  z-index: 20;
}

.trash-area.low {
  background: radial-gradient(circle, rgba(64, 158, 255, 0.6) 0%, rgba(64, 158, 255, 0.2) 70%, transparent 100%);
  border: 2px solid #409eff;
}

.trash-area.medium {
  background: radial-gradient(circle, rgba(230, 162, 60, 0.6) 0%, rgba(230, 162, 60, 0.2) 70%, transparent 100%);
  border: 2px solid #e6a23c;
}

.trash-area.high {
  background: radial-gradient(circle, rgba(245, 108, 108, 0.6) 0%, rgba(245, 108, 108, 0.2) 70%, transparent 100%);
  border: 2px solid #f56c6c;
}

.trash-area.critical {
  background: radial-gradient(circle, rgba(153, 0, 0, 0.8) 0%, rgba(153, 0, 0, 0.3) 70%, transparent 100%);
  border: 2px solid #990000;
  animation: pulse-critical 2s infinite;
}

@keyframes pulse-critical {
  0%, 100% { transform: translate(-50%, -50%) scale(1); opacity: 1; }
  50% { transform: translate(-50%, -50%) scale(1.1); opacity: 0.8; }
}

.area-inner {
  background: rgba(0, 0, 0, 0.6);
  border-radius: 50%;
  width: 24px;
  height: 24px;
  display: flex;
  align-items: center;
  justify-content: center;
}

.area-value {
  font-size: 10px;
  font-weight: 600;
  color: #fff;
}

.area-pulse {
  position: absolute;
  top: 50%;
  left: 50%;
  transform: translate(-50%, -50%);
  width: 100%;
  height: 100%;
  border-radius: 50%;
  background: rgba(245, 108, 108, 0.3);
  animation: area-pulse 2s infinite;
}

@keyframes area-pulse {
  0% { transform: translate(-50%, -50%) scale(1); opacity: 0.6; }
  100% { transform: translate(-50%, -50%) scale(2); opacity: 0; }
}

.map-overlay {
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  pointer-events: none;
}

.overlay-item {
  position: absolute;
  pointer-events: auto;
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 2px;
}

.ship-marker {
  width: 30px;
  height: 30px;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  cursor: pointer;
  transition: all 0.3s ease;
}

.ship-marker.idle {
  background: rgba(103, 194, 58, 0.3);
  border: 2px solid #67c23a;
}

.ship-marker.working {
  background: rgba(230, 162, 60, 0.3);
  border: 2px solid #e6a23c;
}

.ship-marker.offline {
  background: rgba(144, 147, 153, 0.3);
  border: 2px solid #909399;
}

.ship-marker:hover {
  transform: scale(1.2);
}

.ship-icon {
  font-size: 16px;
}

.ship-label {
  font-size: 9px;
  color: #8a9bb5;
  white-space: nowrap;
  background: rgba(0, 0, 0, 0.6);
  padding: 2px 4px;
  border-radius: 4px;
}

.trajectory-overlay {
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  pointer-events: none;
}

.trajectory-svg {
  width: 100%;
  height: 100%;
}

.trajectory-path {
  fill: none;
  stroke-width: 3;
  stroke-linecap: round;
}

.trajectory-path.completed {
  stroke: #67c23a;
  stroke-dasharray: 8, 4;
}

.trajectory-path.current {
  stroke: #409eff;
  stroke-dasharray: 8, 4;
  animation: dash 1s linear infinite;
}

@keyframes dash {
  to { stroke-dashoffset: -12; }
}

.trajectory-point {
  stroke-width: 2;
}

.trajectory-point.completed {
  fill: #67c23a;
  stroke: #67c23a;
}

.trajectory-point.current {
  fill: #409eff;
  stroke: #409eff;
  animation: point-blink 1s infinite;
}

@keyframes point-blink {
  0%, 100% { opacity: 1; }
  50% { opacity: 0.5; }
}

.map-legend {
  position: absolute;
  bottom: 10px;
  left: 10px;
  background: rgba(0, 0, 0, 0.85);
  padding: 8px 12px;
  border-radius: 6px;
  border: 1px solid rgba(64, 158, 255, 0.2);
  display: flex;
  gap: 15px;
  font-size: 10px;
  z-index: 20;
}

.legend-section {
  display: flex;
  flex-direction: column;
  gap: 4px;
}

.legend-title {
  font-size: 10px;
  color: #8a9bb5;
}

.legend-bar {
  display: flex;
  height: 6px;
  border-radius: 3px;
  overflow: hidden;
  width: 100px;
}

.bar-segment {
  flex: 1;
}

.bar-segment.low { background: #409eff; }
.bar-segment.medium { background: #e6a23c; }
.bar-segment.high { background: #f56c6c; }
.bar-segment.critical { background: #990000; }

.legend-labels {
  display: flex;
  justify-content: space-between;
  font-size: 9px;
  color: #8a9bb5;
}

.legend-items {
  display: flex;
  flex-direction: column;
  gap: 2px;
}

.legend-item {
  display: flex;
  align-items: center;
  gap: 4px;
  font-size: 9px;
  color: #8a9bb5;
}

.ship-status-dot {
  width: 8px;
  height: 8px;
  border-radius: 50%;
}

.ship-status-dot.idle { background: #67c23a; }
.ship-status-dot.working { background: #e6a23c; }
.ship-status-dot.offline { background: #909399; }

.map-controls {
  display: flex;
  gap: 8px;
  align-items: center;
}

/* ===== 效率图表样式 ===== */
.efficiency-chart {
  height: 120px;
  margin-bottom: 10px;
  flex-shrink: 0;
}

.efficiency-stats {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 8px;
  flex-shrink: 0;
}

.eff-stat {
  background: rgba(0, 0, 0, 0.2);
  border-radius: 6px;
  padding: 6px;
  text-align: center;
}

.eff-label {
  font-size: 10px;
  color: #8a9bb5;
  margin-bottom: 2px;
}

.eff-value {
  font-size: 14px;
  font-weight: 600;
  color: #fff;
  margin-bottom: 2px;
}

.eff-value.up { color: #67c23a; }
.eff-value.down { color: #f56c6c; }

.eff-trend {
  font-size: 9px;
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 2px;
}

.eff-trend.up { color: #67c23a; }
.eff-trend.down { color: #f56c6c; }

/* ===== 智能调度样式 ===== */
.dispatch-info {
  background: rgba(0, 0, 0, 0.2);
  border-radius: 8px;
  padding: 10px;
  margin-bottom: 12px;
  flex-shrink: 0;
}

.info-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 8px;
}

.info-title {
  font-size: 13px;
  font-weight: 600;
  color: #fff;
}

.info-details {
  display: flex;
  flex-direction: column;
  gap: 4px;
}

.detail-row {
  display: flex;
  gap: 6px;
  font-size: 11px;
}

.detail-label {
  color: #8a9bb5;
  width: 60px;
}

.detail-value {
  color: #fff;
  font-weight: 500;
}

.recommend-ships {
  flex: 1 1 auto;
  margin-bottom: 12px;
  overflow-y: auto;
  min-height: 0;
  padding-right: 4px;
}

.recommend-title {
  font-size: 12px;
  font-weight: 600;
  color: #fff;
  margin-bottom: 8px;
}

.ship-list {
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.ship-item {
  display: flex;
  align-items: center;
  gap: 10px;
  padding: 10px;
  background: rgba(0, 0, 0, 0.2);
  border-radius: 8px;
  border: 1px solid rgba(64, 158, 255, 0.1);
  cursor: pointer;
  transition: all 0.3s ease;
  flex-shrink: 0;
}

.ship-item:hover {
  border-color: rgba(64, 158, 255, 0.3);
  background: rgba(64, 158, 255, 0.1);
}

.ship-item.selected {
  border-color: #409eff;
  background: rgba(64, 158, 255, 0.15);
}

.ship-rank {
  width: 24px;
  height: 24px;
  border-radius: 50%;
  background: linear-gradient(135deg, #409eff, #337ecc);
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 12px;
  font-weight: 700;
  color: #fff;
  flex-shrink: 0;
}

.ship-info {
  flex: 1;
}

.ship-name {
  font-size: 12px;
  font-weight: 600;
  color: #fff;
  margin-bottom: 2px;
}

.ship-meta {
  display: flex;
  gap: 8px;
  font-size: 10px;
  margin-bottom: 2px;
}

.meta-item {
  display: flex;
  gap: 2px;
}

.meta-label {
  color: #8a9bb5;
}

.meta-value {
  color: #fff;
}

.ship-status-bar {
  display: flex;
  align-items: center;
  gap: 4px;
  font-size: 10px;
}

.status-dot {
  width: 6px;
  height: 6px;
  border-radius: 50%;
}

.status-dot.idle { background: #67c23a; }
.status-dot.working { background: #e6a23c; }

.status-text {
  color: #8a9bb5;
}

.ship-score {
  text-align: center;
}

.score-value {
  font-size: 18px;
  font-weight: 700;
  color: #67c23a;
}

.score-label {
  font-size: 9px;
  color: #8a9bb5;
}

.dispatch-actions {
  display: flex;
  gap: 8px;
  flex-shrink: 0;
}

/* ===== 任务管理样式 ===== */
.task-filters {
  display: flex;
  gap: 8px;
  margin-bottom: 12px;
  flex-shrink: 0;
}

.task-list {
  flex: 1 1 auto;
  display: flex;
  flex-direction: column;
  gap: 8px;
  overflow-y: auto;
  min-height: 0;
  padding-right: 4px;
}

.task-list::-webkit-scrollbar {
  width: 4px;
}

.task-list::-webkit-scrollbar-track {
  background: rgba(0, 0, 0, 0.2);
  border-radius: 2px;
}

.task-list::-webkit-scrollbar-thumb {
  background: rgba(64, 158, 255, 0.3);
  border-radius: 2px;
}

.task-list::-webkit-scrollbar-thumb:hover {
  background: rgba(64, 158, 255, 0.5);
}

.task-item {
  background: rgba(0, 0, 0, 0.2);
  border-radius: 6px;
  overflow: hidden;
  cursor: pointer;
  transition: all 0.3s ease;
  border: 1px solid rgba(64, 158, 255, 0.1);
  flex-shrink: 0;
}

.task-item:hover {
  border-color: rgba(64, 158, 255, 0.3);
  transform: translateX(2px);
}

.task-item.urgent {
  border-left: 3px solid #f56c6c;
}

.task-item.high {
  border-left: 3px solid #e6a23c;
}

.task-item.medium {
  border-left: 3px solid #409eff;
}

.task-item.low {
  border-left: 3px solid #909399;
}

.task-item.overdue {
  background: rgba(245, 108, 108, 0.1);
}

.task-priority-bar {
  height: 2px;
}

.task-priority-bar.urgent { background: #f56c6c; }
.task-priority-bar.high { background: #e6a23c; }
.task-priority-bar.medium { background: #409eff; }
.task-priority-bar.low { background: #909399; }

.task-content {
  padding: 10px;
}

.task-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 4px;
}

.task-title {
  font-size: 13px;
  font-weight: 600;
  color: #fff;
}

.task-meta {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
  font-size: 10px;
  color: #8a9bb5;
  margin-bottom: 4px;
}

.task-meta .meta-item {
  display: flex;
  align-items: center;
  gap: 2px;
}

.task-progress {
  display: flex;
  align-items: center;
  gap: 6px;
}

.progress-bar {
  flex: 1;
  height: 4px;
  background: rgba(64, 158, 255, 0.1);
  border-radius: 2px;
  overflow: hidden;
}

.progress-fill {
  height: 100%;
  background: linear-gradient(90deg, #409eff, #67c23a);
  border-radius: 2px;
  transition: width 0.3s ease;
}

.progress-text {
  font-size: 10px;
  color: #67c23a;
  font-weight: 600;
}

.task-footer {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-top: 10px;
  padding-top: 8px;
  border-top: 1px solid rgba(64, 158, 255, 0.1);
  flex-shrink: 0;
}

.footer-info {
  font-size: 11px;
  color: #8a9bb5;
}

/* ===== 底部轨迹回放区域 ===== */
.bottom-section {
  flex-shrink: 0;
  margin-top: auto;
}

.trajectory-card {
  background: linear-gradient(135deg, rgba(26, 42, 74, 0.8) 0%, rgba(13, 31, 60, 0.9) 100%);
  border-radius: 12px;
  border: 1px solid rgba(64, 158, 255, 0.15);
  overflow: hidden;
  display: flex;
  flex-direction: column;
}

.trajectory-controls {
  display: flex;
  gap: 10px;
  margin-bottom: 12px;
  flex-shrink: 0;
}

.trajectory-timeline {
  margin-bottom: 12px;
  flex-shrink: 0;
}

.timeline-bar {
  height: 6px;
  background: rgba(64, 158, 255, 0.1);
  border-radius: 3px;
  position: relative;
  overflow: hidden;
}

.timeline-progress {
  height: 100%;
  background: linear-gradient(90deg, #409eff, #67c23a);
  border-radius: 3px;
  transition: width 0.3s ease;
}

.timeline-marker {
  position: absolute;
  top: 50%;
  transform: translate(-50%, -50%);
  width: 14px;
  height: 14px;
  background: #fff;
  border-radius: 50%;
  border: 2px solid #409eff;
  box-shadow: 0 2px 6px rgba(0, 0, 0, 0.3);
}

.timeline-labels {
  display: flex;
  justify-content: space-between;
  margin-top: 4px;
  font-size: 10px;
  color: #8a9bb5;
}

.trajectory-actions {
  display: flex;
  gap: 8px;
  align-items: center;
  margin-bottom: 12px;
  flex-shrink: 0;
}

.trajectory-stats {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 8px;
  flex-shrink: 0;
}

.trajectory-stats .stat-item {
  background: rgba(0, 0, 0, 0.2);
  border-radius: 6px;
  padding: 8px;
  text-align: center;
}

.trajectory-stats .stat-label {
  font-size: 10px;
  color: #8a9bb5;
  margin-bottom: 2px;
}

.trajectory-stats .stat-value {
  font-size: 14px;
  font-weight: 600;
  color: #fff;
}

.record-count {
  font-size: 11px;
  color: #8a9bb5;
  margin-left: 6px;
}

/* ===== 弹窗样式 ===== */
.task-detail-dialog :deep(.el-dialog__body),
.ship-detail-dialog :deep(.el-dialog__body) {
  padding: 20px;
}

.task-detail-content,
.ship-detail-content {
  display: flex;
  flex-direction: column;
  gap: 20px;
}

.detail-section {
  background: rgba(0, 0, 0, 0.2);
  border-radius: 8px;
  padding: 15px;
}

.section-title {
  font-size: 14px;
  font-weight: 600;
  color: #fff;
  margin-bottom: 12px;
  padding-bottom: 8px;
  border-bottom: 1px solid rgba(64, 158, 255, 0.1);
}

.info-grid {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 12px;
}

.info-item {
  display: flex;
  flex-direction: column;
  gap: 4px;
}

.info-label {
  font-size: 12px;
  color: #8a9bb5;
}

.info-value {
  font-size: 14px;
  font-weight: 600;
  color: #fff;
}

.info-value.urgent { color: #f56c6c; }
.info-value.high { color: #e6a23c; }
.info-value.overdue { color: #f56c6c; }

.execution-info {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.executor {
  display: flex;
  gap: 8px;
  font-size: 13px;
}

.executor-label {
  color: #8a9bb5;
}

.executor-value {
  color: #fff;
  font-weight: 500;
}

.progress-section {
  display: flex;
  align-items: center;
  gap: 12px;
}

.progress-label {
  font-size: 13px;
  color: #8a9bb5;
}

.progress-bar-large {
  flex: 1;
  height: 10px;
  background: rgba(64, 158, 255, 0.1);
  border-radius: 5px;
  overflow: hidden;
}

.progress-value {
  font-size: 13px;
  color: #67c23a;
  font-weight: 600;
}

.ship-status-section {
  display: flex;
  align-items: center;
  gap: 15px;
  padding: 15px;
  background: rgba(0, 0, 0, 0.2);
  border-radius: 8px;
}

.status-icon {
  font-size: 40px;
  padding: 10px;
  border-radius: 50%;
}

.status-icon.idle {
  background: rgba(103, 194, 58, 0.2);
}

.status-icon.working {
  background: rgba(230, 162, 60, 0.2);
}

.status-icon.offline {
  background: rgba(144, 147, 153, 0.2);
}

.status-info {
  flex: 1;
}

.status-text {
  font-size: 18px;
  font-weight: 600;
  color: #fff;
  margin-bottom: 4px;
}

.status-desc {
  font-size: 13px;
  color: #8a9bb5;
}

.ship-stats {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 15px;
}

.ship-stats .stat-item {
  background: rgba(0, 0, 0, 0.2);
  border-radius: 8px;
  padding: 15px;
  text-align: center;
}

.ship-stats .stat-value {
  font-size: 20px;
  font-weight: 700;
  color: #fff;
  margin-bottom: 4px;
}

.ship-stats .stat-label {
  font-size: 12px;
  color: #8a9bb5;
}

.current-task {
  background: rgba(230, 162, 60, 0.1);
  border-radius: 8px;
  padding: 12px;
}

.task-label {
  font-size: 12px;
  color: #8a9bb5;
  margin-bottom: 4px;
}

.task-info {
  font-size: 14px;
  color: #fff;
  font-weight: 500;
}

/* ===== 滚动条样式 ===== */
::-webkit-scrollbar {
  width: 4px;
  height: 4px;
}

::-webkit-scrollbar-track {
  background: rgba(0, 0, 0, 0.2);
  border-radius: 2px;
}

::-webkit-scrollbar-thumb {
  background: rgba(64, 158, 255, 0.3);
  border-radius: 2px;
}

::-webkit-scrollbar-thumb:hover {
  background: rgba(64, 158, 255, 0.5);
}

/* ===== Element UI 覆盖样式 ===== */
:deep(.el-select) {
  --el-select-border-color-hover: rgba(64, 158, 255, 0.5);
}

:deep(.el-input__wrapper) {
  background: rgba(0, 0, 0, 0.3);
  border: 1px solid rgba(64, 158, 255, 0.2);
  box-shadow: none;
}

:deep(.el-input__inner) {
  color: #fff;
  font-size: 12px;
}

:deep(.el-button--primary) {
  background: linear-gradient(135deg, #409eff, #337ecc);
  border-color: #409eff;
}

:deep(.el-button--success) {
  background: linear-gradient(135deg, #67c23a, #529b2e);
  border-color: #67c23a;
}

:deep(.el-tag) {
  font-size: 10px;
  padding: 0 4px;
  height: 18px;
  line-height: 18px;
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

:deep(.el-dialog) {
  background: linear-gradient(135deg, rgba(26, 42, 74, 0.98) 0%, rgba(13, 31, 60, 0.99) 100%);
  border: 1px solid rgba(64, 158, 255, 0.2);
}

:deep(.el-dialog__title) {
  color: #fff;
}

:deep(.el-dialog__headerbtn .el-dialog__close) {
  color: #8a9bb5;
}

:deep(.el-dialog__headerbtn:hover .el-dialog__close) {
  color: #409eff;
}

/* ===== 响应式样式 ===== */
@media (max-width: 1600px) {
  .kpi-grid {
    grid-template-columns: repeat(3, 1fr);
  }
  
  .main-content {
    grid-template-columns: 1fr 350px;
  }
}

@media (max-width: 1200px) {
  .main-content {
    grid-template-columns: 1fr;
    overflow-y: auto;
  }
  
  .left-column {
    min-height: 500px;
  }
  
  .right-column {
    min-height: 400px;
  }
}

@media (max-width: 768px) {
  .page-header {
    flex-direction: column;
    gap: 10px;
  }
  
  .header-left {
    flex-direction: column;
    align-items: flex-start;
    gap: 10px;
  }
  
  .kpi-grid {
    grid-template-columns: repeat(2, 1fr);
  }
  
  .map-legend {
    flex-direction: column;
    gap: 8px;
  }
  
  .trajectory-actions {
    flex-wrap: wrap;
  }
}
</style>




