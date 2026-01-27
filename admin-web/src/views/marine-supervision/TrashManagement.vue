<!-- src/views/marine-supervision/TrashManagement.vue -->
<template>
  <div class="page-container">
    <!-- 页面标题 -->
    <div class="page-header">
      <div class="header-content">
        <h1 class="page-title">海漂垃圾监测</h1>
        <p class="page-subtitle">基于卫星遥感和AI识别技术，实时监测海漂垃圾，智能调度清理任务</p>
<<<<<<< HEAD

=======
>>>>>>> 14f98122adc0e36a1614231645ab1e38410aaff0
      </div>
      <div class="header-actions">
        <el-button type="primary" :icon="Plus" @click="addCleanupTask">新增任务</el-button>
        <el-button type="success" :icon="Download" @click="exportReport">导出报告</el-button>
        <el-button type="warning" :icon="Setting" @click="showSettings">系统设置</el-button>
        <el-button type="info" :icon="Refresh" @click="refreshData">刷新</el-button>
      </div>
    </div>

    <!-- 垃圾清理统计 -->
    <div class="stats-grid">
      <div class="stat-item trash-stat">
        <div class="stat-icon">🗑️</div>
<<<<<<< HEAD
        <div class="stat-value">15.2吨</div>
        <div class="stat-label">恒兴示范点今日清理量</div>
        <div class="stat-trend positive">+8.5%</div>
      </div>
      <div class="stat-item trash-stat">
        <div class="stat-icon">🗑️</div>
        <div class="stat-value">8.7吨</div>
        <div class="stat-label">太二示范点今日清理量</div>
        <div class="stat-trend positive">+5.2%</div>
      </div>
      <div class="stat-item trash-stat">
        <div class="stat-icon">📍</div>
        <div class="stat-value">28</div>
        <div class="stat-label">垃圾聚集区</div>
        <div class="stat-trend negative">+5</div>
      </div>
      <div class="stat-item trash-stat">
        <div class="stat-icon">✅</div>
        <div class="stat-value">88%</div>
        <div class="stat-label">任务完成率</div>
        <div class="stat-trend positive">+4.2%</div>
=======
        <div class="stat-value">28.5吨</div>
        <div class="stat-label">今日清理量</div>
        <div class="stat-trend positive">+12.3%</div>
      </div>
      <div class="stat-item trash-stat">
        <div class="stat-icon">📍</div>
        <div class="stat-value">42</div>
        <div class="stat-label">垃圾聚集区</div>
        <div class="stat-trend negative">+8</div>
      </div>
      <div class="stat-item trash-stat">
        <div class="stat-icon">✅</div>
        <div class="stat-value">86%</div>
        <div class="stat-label">任务完成率</div>
        <div class="stat-trend positive">+3.5%</div>
      </div>
      <div class="stat-item trash-stat">
        <div class="stat-icon">⏰</div>
        <div class="stat-value">15</div>
        <div class="stat-label">进行中任务</div>
        <div class="stat-trend neutral">+2</div>
>>>>>>> 14f98122adc0e36a1614231645ab1e38410aaff0
      </div>
    </div>

    <!-- 主要内容区域 -->
    <div class="content-grid trash-grid">
      <!-- 左侧：垃圾分布地图 -->
      <div class="left-column">
        <div class="tech-card">
          <div class="card-header">
            <h3>海漂垃圾分布图</h3>
            <div class="card-actions">
              <el-select v-model="mapType" size="small" style="width: 140px;">
                <el-option label="垃圾密度" value="density" />
                <el-option label="垃圾类型" value="type" />
                <el-option label="清理优先级" value="priority" />
                <el-option label="发现时间" value="time" />
              </el-select>
            </div>
          </div>
          <div class="card-body">
            <div class="trash-map-container">
              <div class="map-header">
<<<<<<< HEAD
                <div class="map-title">海域垃圾分布</div>
=======
                <div class="map-title">宁德市海域垃圾分布</div>
>>>>>>> 14f98122adc0e36a1614231645ab1e38410aaff0
                <div class="map-time">更新时间: {{ currentTime }}</div>
              </div>

              <!-- 模拟垃圾分布图 -->
              <div class="distribution-map">
                <div v-for="area in mapAreas" :key="area.id"
                     class="map-area"
                     :style="{
                       left: area.x + '%',
                       top: area.y + '%',
                       width: area.size + 'px',
                       height: area.size + 'px'
                     }"
                     :class="getDensityClass(area.density)"
                     @click="handleAreaClick(area)">
                  <div class="area-content">
                    <div class="area-dot"></div>
                    <div class="area-tooltip">
                      <div class="tooltip-location">{{ area.location }}</div>
                      <div class="tooltip-density">密度: {{ area.density }}级</div>
                      <div class="tooltip-type">主要类型: {{ area.type }}</div>
                      <div class="tooltip-area">面积: {{ area.area }}km²</div>
                    </div>
                  </div>
                </div>
              </div>

              <div class="map-legend">
                <div class="legend-title">垃圾密度等级</div>
                <div class="legend-items">
                  <div class="legend-item">
                    <span class="legend-color low"></span>
                    <span class="legend-text">低密度(Ⅰ级)</span>
                  </div>
                  <div class="legend-item">
                    <span class="legend-color medium"></span>
                    <span class="legend-text">中密度(Ⅱ级)</span>
                  </div>
                  <div class="legend-item">
                    <span class="legend-color high"></span>
                    <span class="legend-text">高密度(Ⅲ级)</span>
                  </div>
                  <div class="legend-item">
                    <span class="legend-color critical"></span>
                    <span class="legend-text">严重(Ⅳ级)</span>
                  </div>
                </div>
              </div>
            </div>
          </div>
        </div>
      </div>

      <!-- 右侧：清理任务管理 -->
      <div class="right-column">
        <!-- 清理任务列表 -->
        <div class="tech-card">
          <div class="card-header">
            <h3>清理任务管理</h3>
            <div class="card-actions">
              <el-input v-model="taskSearch" placeholder="搜索任务..." size="small" style="width: 160px;" clearable>
                <template #prefix>
                  <el-icon><Search /></el-icon>
                </template>
              </el-input>
              <el-select v-model="taskStatus" size="small" style="width: 120px;">
                <el-option label="全部状态" value="all" />
                <el-option label="待执行" value="pending" />
                <el-option label="进行中" value="processing" />
                <el-option label="已完成" value="completed" />
              </el-select>
            </div>
          </div>
          <div class="card-body">
            <div class="task-table">
              <el-table :data="filteredTasks" class="data-table" style="width: 100%" stripe>
                <el-table-column type="selection" width="55" />
                <el-table-column prop="id" label="任务编号" width="100">
                  <template #default="scope">
                    <div class="task-code">{{ scope.row.id }}</div>
                  </template>
                </el-table-column>
                <el-table-column prop="location" label="清理区域" width="150">
                  <template #default="scope">
                    <div class="location-display">
                      <el-icon><Location /></el-icon>
                      <span>{{ scope.row.location }}</span>
                    </div>
                  </template>
                </el-table-column>
                <el-table-column prop="area" label="垃圾面积" width="100">
                  <template #default="scope">
                    <div class="area-display">{{ scope.row.area }}km²</div>
                  </template>
                </el-table-column>
                <el-table-column prop="type" label="主要类型" width="120">
                  <template #default="scope">
                    <el-tag :type="getTypeTag(scope.row.type)" size="small">
                      {{ scope.row.type }}
                    </el-tag>
                  </template>
                </el-table-column>
                <el-table-column prop="priority" label="优先级" width="100">
                  <template #default="scope">
                    <div class="priority-display" :class="getPriorityClass(scope.row.priority)">
                      {{ scope.row.priority }}
                    </div>
                  </template>
                </el-table-column>
                <el-table-column prop="status" label="状态" width="100">
                  <template #default="scope">
                    <el-tag :type="getStatusTag(scope.row.status)" size="small">
                      {{ scope.row.status }}
                    </el-tag>
                  </template>
                </el-table-column>
                <el-table-column label="操作" width="150" fixed="right">
                  <template #default="scope">
                    <el-button size="small" @click="viewTask(scope.row)">详情</el-button>
                    <el-button size="small" type="primary" @click="dispatchTask(scope.row)">派发</el-button>
                    <el-button size="small" type="success" @click="completeTask(scope.row)">完成</el-button>
                  </template>
                </el-table-column>
              </el-table>
            </div>

            <!-- 任务统计 -->
            <div class="task-stats">
              <div class="stat-item">
                <div class="stat-label">待执行任务</div>
                <div class="stat-value">8个</div>
              </div>
              <div class="stat-item">
                <div class="stat-label">进行中任务</div>
                <div class="stat-value">15个</div>
              </div>
              <div class="stat-item">
                <div class="stat-label">累计清理量</div>
                <div class="stat-value">328.5吨</div>
              </div>
              <div class="stat-item">
                <div class="stat-label">资源利用率</div>
                <div class="stat-value success">92.5%</div>
              </div>
            </div>

            <div class="task-actions">
              <el-button type="primary" :icon="VideoPlay" @click="batchDispatch">批量派发</el-button>
              <el-button type="success" :icon="Check" @click="batchComplete">批量完成</el-button>
              <el-button type="warning" :icon="Clock" @click="batchDelay">批量延迟</el-button>
              <el-button type="danger" :icon="Delete" @click="batchCancel">批量取消</el-button>
            </div>
          </div>
        </div>

        <!-- 清理资源调度 -->
        <div class="tech-card">
          <div class="card-header">
            <h3>清理资源调度</h3>
            <div class="card-actions">
              <el-button type="text" :icon="Refresh" @click="refreshResources">刷新</el-button>
            </div>
          </div>
          <div class="card-body">
            <div class="resource-list">
              <div v-for="resource in resources" :key="resource.id" class="resource-item">
                <div class="resource-header">
                  <div class="resource-name">{{ resource.name }}</div>
                  <div class="resource-status" :class="resource.status">{{ resource.status }}</div>
                </div>
                <div class="resource-details">
                  <div class="detail-item">
                    <span class="detail-label">当前位置:</span>
                    <span class="detail-value">{{ resource.location }}</span>
                  </div>
                  <div class="detail-item">
                    <span class="detail-label">清理能力:</span>
                    <span class="detail-value">{{ resource.capacity }}吨/天</span>
                  </div>
                  <div class="detail-item">
                    <span class="detail-label">当前任务:</span>
                    <span class="detail-value">{{ resource.task || '空闲' }}</span>
                  </div>
                </div>
                <div class="resource-actions">
                  <el-button size="small" @click="viewResource(resource)">详情</el-button>
                  <el-button size="small" type="primary" @click="assignTask(resource)" :disabled="resource.status !== '空闲'">
                    指派任务
                  </el-button>
                </div>
              </div>
            </div>
          </div>
        </div>

        <!-- AI清理建议 -->
        <div class="tech-card">
          <div class="card-header">
            <h3>AI清理建议</h3>
            <div class="card-actions">
              <el-button type="text" :icon="Refresh" @click="refreshSuggestions">刷新</el-button>
            </div>
          </div>
          <div class="card-body">
            <div class="ai-suggestions">
              <div class="suggestion-item">
                <div class="suggestion-icon">🤖</div>
                <div class="suggestion-content">
                  <div class="suggestion-title">基于气象预测建议</div>
                  <div class="suggestion-desc">预计明天西南风增强，建议优先清理霞浦县海域垃圾聚集区</div>
                </div>
              </div>
              <div class="suggestion-item">
                <div class="suggestion-icon">📊</div>
                <div class="suggestion-content">
                  <div class="suggestion-title">资源优化建议</div>
                  <div class="suggestion-desc">建议将3号清理船调至蕉城区，以提高整体清理效率</div>
                </div>
              </div>
              <div class="suggestion-item">
                <div class="suggestion-icon">🔍</div>
                <div class="suggestion-content">
                  <div class="suggestion-title">重点监测建议</div>
                  <div class="suggestion-desc">福鼎市海域发现新型塑料垃圾，建议加强该区域监测频率</div>
                </div>
              </div>
            </div>
            <div class="suggestion-actions">
              <el-button type="primary" size="small" @click="applySuggestion">应用建议</el-button>
              <el-button size="small" @click="viewSuggestionDetails">详情</el-button>
            </div>
          </div>
        </div>
      </div>
    </div>

    <!-- 控制面板 -->
    <div class="control-panel trash-controls">
      <div class="panel-title">垃圾清理设置</div>
      <div class="panel-controls">
        <div class="control-group">
          <div class="control-label">清理优先级阈值</div>
          <el-slider v-model="priorityThreshold" :min="0" :max="100" :step="5" show-input />
        </div>
        <div class="control-group">
          <div class="control-label">监测频率</div>
          <el-select v-model="monitorFrequency" size="small" style="width: 140px;">
            <el-option label="每2小时" value="2" />
            <el-option label="每4小时" value="4" />
            <el-option label="每6小时" value="6" />
            <el-option label="每12小时" value="12" />
          </el-select>
        </div>
        <div class="control-group">
          <div class="control-label">自动派发任务</div>
          <el-switch v-model="autoDispatch" active-text="开启" inactive-text="关闭" />
        </div>
        <div class="control-group">
          <div class="control-label">预警通知</div>
          <el-switch v-model="alertNotification" active-text="开启" inactive-text="关闭" />
        </div>
        <div class="control-group">
          <div class="control-label">清理效率目标</div>
          <el-input-number v-model="efficiencyTarget" :min="0" :max="100" :step="5" size="small" />
          <span style="color: #a0d0ff; margin-left: 8px;">%</span>
        </div>
        <el-button type="primary" :icon="Setting" @click="saveSettings">保存设置</el-button>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted, onUnmounted } from 'vue'
import {
  Plus, Download, Setting, Refresh, Search, Location,
  VideoPlay, Check, Clock, Delete
} from '@element-plus/icons-vue'
import { ElMessage, ElMessageBox } from 'element-plus'

// 数据
const mapType = ref('density')
const taskSearch = ref('')
const taskStatus = ref('all')
const priorityThreshold = ref(70)
const monitorFrequency = ref('4')
const autoDispatch = ref(true)
const alertNotification = ref(true)
const efficiencyTarget = ref(85)
const currentTime = ref('')

// 清理任务
const tasks = reactive([
<<<<<<< HEAD
  { id: 'TASK-001', location: '恒兴番禺海域', area: 2.5, type: '塑料垃圾', priority: '紧急', status: '待执行', createTime: '2024-01-15 08:30' },
  { id: 'TASK-002', location: '太二佛山海域', area: 1.8, type: '泡沫垃圾', priority: '高', status: '进行中', createTime: '2024-01-15 09:15' },
  { id: 'TASK-003', location: '恒兴惠州海域', area: 3.2, type: '渔网垃圾', priority: '紧急', status: '待执行', createTime: '2024-01-15 10:20' },
  { id: 'TASK-004', location: '太二河源海域', area: 1.5, type: '塑料垃圾', priority: '中', status: '进行中', createTime: '2024-01-15 11:45' },
  { id: 'TASK-005', location: '恒兴南沙海域', area: 2.8, type: '泡沫垃圾', priority: '高', status: '已完成', createTime: '2024-01-14 14:30' },
  { id: 'TASK-006', location: '恒兴惠州东区', area: 1.2, type: '生活垃圾', priority: '低', status: '待执行', createTime: '2024-01-14 16:20' },
  { id: 'TASK-007', location: '恒兴南沙西区', area: 4.5, type: '渔网垃圾', priority: '紧急', status: '进行中', createTime: '2024-01-14 17:45' },
  { id: 'TASK-008', location: '太二佛山南区', area: 2.1, type: '塑料垃圾', priority: '中', status: '已完成', createTime: '2024-01-14 20:10' }
=======
  { id: 'TASK-001', location: '霞浦三号海域', area: 2.5, type: '塑料垃圾', priority: '紧急', status: '待执行', createTime: '2024-01-15 08:30' },
  { id: 'TASK-002', location: '蕉城五号海域', area: 1.8, type: '泡沫垃圾', priority: '高', status: '进行中', createTime: '2024-01-15 09:15' },
  { id: 'TASK-003', location: '福鼎一号海域', area: 3.2, type: '渔网垃圾', priority: '紧急', status: '待执行', createTime: '2024-01-15 10:20' },
  { id: 'TASK-004', location: '霞浦东区海域', area: 1.5, type: '塑料垃圾', priority: '中', status: '进行中', createTime: '2024-01-15 11:45' },
  { id: 'TASK-005', location: '蕉城北区海域', area: 2.8, type: '泡沫垃圾', priority: '高', status: '已完成', createTime: '2024-01-14 14:30' },
  { id: 'TASK-006', location: '福安市海域', area: 1.2, type: '生活垃圾', priority: '低', status: '待执行', createTime: '2024-01-14 16:20' },
  { id: 'TASK-007', location: '霞浦西区海域', area: 4.5, type: '渔网垃圾', priority: '紧急', status: '进行中', createTime: '2024-01-14 17:45' },
  { id: 'TASK-008', location: '蕉城南区海域', area: 2.1, type: '塑料垃圾', priority: '中', status: '已完成', createTime: '2024-01-14 20:10' }
>>>>>>> 14f98122adc0e36a1614231645ab1e38410aaff0
])

// 地图区域
const mapAreas = reactive([
<<<<<<< HEAD
  { id: 1, location: '恒兴惠州海域', density: 3, type: '塑料垃圾', area: 6.8, x: 25, y: 30, size: 55 },
  { id: 2, location: '恒兴南沙海域', density: 2, type: '泡沫垃圾', area: 4.5, x: 50, y: 45, size: 45 },
  { id: 3, location: '恒兴番禺海域', density: 4, type: '渔网垃圾', area: 8.2, x: 70, y: 35, size: 65 },
  { id: 4, location: '太二河源海域', density: 2, type: '塑料垃圾', area: 3.8, x: 40, y: 60, size: 40 },
  { id: 5, location: '太二佛山海域', density: 3, type: '泡沫垃圾', area: 5.5, x: 20, y: 50, size: 50 },
  { id: 6, location: '恒兴惠州东区', density: 1, type: '生活垃圾', area: 2.8, x: 60, y: 65, size: 35 },
  { id: 7, location: '恒兴南沙西区', density: 3, type: '渔网垃圾', area: 7.2, x: 80, y: 40, size: 60 }
=======
  { id: 1, location: '霞浦海域', density: 4, type: '塑料垃圾', area: 8.5, x: 25, y: 30, size: 60 },
  { id: 2, location: '蕉城海域', density: 3, type: '泡沫垃圾', area: 6.2, x: 50, y: 45, size: 50 },
  { id: 3, location: '福鼎海域', density: 4, type: '渔网垃圾', area: 9.8, x: 70, y: 35, size: 70 },
  { id: 4, location: '霞浦东区', density: 2, type: '塑料垃圾', area: 4.5, x: 40, y: 60, size: 40 },
  { id: 5, location: '蕉城北区', density: 3, type: '泡沫垃圾', area: 7.2, x: 20, y: 50, size: 50 },
  { id: 6, location: '福安海域', density: 1, type: '生活垃圾', area: 3.2, x: 60, y: 65, size: 35 },
  { id: 7, location: '霞浦西区', density: 4, type: '渔网垃圾', area: 10.5, x: 80, y: 40, size: 75 }
>>>>>>> 14f98122adc0e36a1614231645ab1e38410aaff0
])

// 清理资源
const resources = reactive([
<<<<<<< HEAD
  { id: 1, name: '清理船01号', type: '船舶', capacity: 8.5, location: '恒兴惠州港口', status: '空闲', task: null },
  { id: 2, name: '清理船02号', type: '船舶', capacity: 7.2, location: '太二佛山港口', status: '作业中', task: 'TASK-002' },
  { id: 3, name: '自动清理机A', type: '设备', capacity: 3.5, location: '恒兴南沙海域', status: '作业中', task: 'TASK-007' },
  { id: 4, name: '清理船03号', type: '船舶', capacity: 6.8, location: '恒兴番禺港口', status: '维护中', task: null },
  { id: 5, name: '自动清理机B', type: '设备', capacity: 4.2, location: '太二河源海域', status: '空闲', task: null },
  { id: 6, name: '清理船04号', type: '船舶', capacity: 9.0, location: '恒兴南沙港口', status: '作业中', task: 'TASK-004' }
=======
  { id: 1, name: '清理船01号', type: '船舶', capacity: 8.5, location: '霞浦港口', status: '空闲', task: null },
  { id: 2, name: '清理船02号', type: '船舶', capacity: 7.2, location: '蕉城港口', status: '作业中', task: 'TASK-002' },
  { id: 3, name: '自动清理机A', type: '设备', capacity: 3.5, location: '福鼎海域', status: '作业中', task: 'TASK-007' },
  { id: 4, name: '清理船03号', type: '船舶', capacity: 6.8, location: '霞浦东区', status: '维护中', task: null },
  { id: 5, name: '自动清理机B', type: '设备', capacity: 4.2, location: '蕉城北区', status: '空闲', task: null },
  { id: 6, name: '清理船04号', type: '船舶', capacity: 9.0, location: '福安港口', status: '作业中', task: 'TASK-004' }
>>>>>>> 14f98122adc0e36a1614231645ab1e38410aaff0
])

// 计算属性
const filteredTasks = computed(() => {
  let result = tasks
  if (taskSearch.value) {
    result = result.filter(item =>
        item.id.toLowerCase().includes(taskSearch.value.toLowerCase()) ||
        item.location.toLowerCase().includes(taskSearch.value.toLowerCase())
    )
  }
  if (taskStatus.value !== 'all') {
    result = result.filter(item => {
      const statusMap = {
        'pending': '待执行',
        'processing': '进行中',
        'completed': '已完成'
      }
      return item.status === statusMap[taskStatus.value]
    })
  }
  return result
})

// 方法
const getDensityClass = (density) => {
  if (density === 1) return 'low'
  if (density === 2) return 'medium'
  if (density === 3) return 'high'
  return 'critical'
}

const getTypeTag = (type) => {
  const typeMap = {
    '塑料垃圾': 'primary',
    '泡沫垃圾': 'warning',
    '渔网垃圾': 'danger',
    '生活垃圾': 'success',
    '其他垃圾': 'info'
  }
  return typeMap[type] || 'default'
}

const getPriorityClass = (priority) => {
  const priorityMap = {
    '紧急': 'critical',
    '高': 'high',
    '中': 'medium',
    '低': 'low'
  }
  return priorityMap[priority] || 'normal'
}

const getStatusTag = (status) => {
  const statusMap = {
    '待执行': 'info',
    '进行中': 'warning',
    '已完成': 'success',
    '已取消': 'danger'
  }
  return statusMap[status] || 'default'
}

const addCleanupTask = () => {
  ElMessageBox.prompt('请输入清理任务描述', '新增清理任务', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
  }).then(({ value }) => {
    if (value) {
      ElMessage.success(`清理任务"${value}"已添加`)
    }
  })
}

const exportReport = () => {
  ElMessage.success('垃圾清理报告导出成功')
}

const showSettings = () => {
  ElMessage.info('系统设置功能开发中...')
}

const refreshData = () => {
  ElMessage.success('垃圾监测数据已刷新')
  updateTime()
}

const handleAreaClick = (area) => {
  ElMessage.info(`点击了 ${area.location}，垃圾密度: ${area.density}级`)
}

const viewTask = (task) => {
  ElMessage.info(`查看任务详情: ${task.id}`)
}

const dispatchTask = (task) => {
  ElMessage.success(`派发任务: ${task.id}`)
}

const completeTask = (task) => {
  ElMessage.success(`完成任务: ${task.id}`)
}

const batchDispatch = () => {
  ElMessage.success('批量派发任务')
}

const batchComplete = () => {
  ElMessage.success('批量完成任务')
}

const batchDelay = () => {
  ElMessage.info('批量延迟功能开发中...')
}

const batchCancel = () => {
  ElMessageBox.confirm('确定取消选中的任务吗？', '批量取消', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning',
  }).then(() => {
    ElMessage.success('选中任务已取消')
  })
}

const refreshResources = () => {
  ElMessage.success('资源状态已刷新')
}

const viewResource = (resource) => {
  ElMessage.info(`查看资源详情: ${resource.name}`)
}

const assignTask = (resource) => {
  ElMessage.success(`为${resource.name}指派清理任务`)
}

const refreshSuggestions = () => {
  ElMessage.success('AI建议已刷新')
}

const applySuggestion = () => {
  ElMessage.success('AI清理建议已应用')
}

const viewSuggestionDetails = () => {
  ElMessage.info('查看建议详情')
}

const saveSettings = () => {
  ElMessage.success('垃圾清理设置已保存')
}

const updateTime = () => {
  const now = new Date()
  currentTime.value = now.toLocaleString('zh-CN', {
    month: '2-digit',
    day: '2-digit',
    hour: '2-digit',
    minute: '2-digit'
  })
}

// 定时更新
let timer
onMounted(() => {
  updateTime()
  timer = setInterval(updateTime, 60000)
})

onUnmounted(() => {
  if (timer) clearInterval(timer)
})
</script>

<style scoped>
@import '@/styles/page-styles.scss';

<<<<<<< HEAD
/* 示范点信息 */
.demo-site-info {
  display: flex;
  gap: 8px;
  margin-top: 8px;
}

=======
>>>>>>> 14f98122adc0e36a1614231645ab1e38410aaff0
/* 垃圾清理统计 */
.trash-stat {
  background: linear-gradient(135deg, rgba(150, 200, 100, 0.25), rgba(100, 150, 50, 0.35));
}

/* 布局调整 */
.trash-grid {
  display: grid;
  grid-template-columns: 1fr 400px;
  gap: 20px;
  margin-bottom: 20px;
}

/* 垃圾分布地图 */
.trash-map-container {
  background: linear-gradient(135deg, #0a1e3a, #0c2444);
  border-radius: 12px;
  padding: 20px;
  position: relative;
  overflow: hidden;
  min-height: 400px;
}

.map-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
}

.map-title {
  color: #00ffff;
  font-size: 18px;
  font-weight: 600;
}

.map-time {
  color: rgba(160, 208, 255, 0.7);
  font-size: 12px;
  background: rgba(0, 40, 80, 0.5);
  padding: 4px 8px;
  border-radius: 4px;
}

.distribution-map {
  position: relative;
  width: 100%;
  height: 300px;
  background: rgba(0, 30, 60, 0.5);
  border-radius: 8px;
  overflow: hidden;
  margin-bottom: 20px;
}

.map-area {
  position: absolute;
  border-radius: 50%;
  cursor: pointer;
  transition: all 0.3s;
  transform: translate(-50%, -50%);
}

.map-area:hover {
  transform: translate(-50%, -50%) scale(1.2);
  z-index: 10;
}

.area-content {
  position: relative;
  width: 100%;
  height: 100%;
}

.area-dot {
  position: absolute;
  top: 50%;
  left: 50%;
  transform: translate(-50%, -50%);
  width: 12px;
  height: 12px;
  border-radius: 50%;
  background: currentColor;
  box-shadow: 0 0 15px currentColor;
}

.map-area.low {
  color: #00a8e8;
  border: 2px solid rgba(0, 168, 232, 0.3);
}

.map-area.medium {
  color: #ffaa00;
  border: 2px solid rgba(255, 170, 0, 0.3);
}

.map-area.high {
  color: #ff4d4f;
  border: 2px solid rgba(255, 77, 79, 0.3);
}

.map-area.critical {
  color: #990000;
  border: 2px solid rgba(153, 0, 0, 0.3);
  animation: pulse 2s infinite;
}

.area-tooltip {
  position: absolute;
  bottom: 100%;
  left: 50%;
  transform: translateX(-50%);
  background: rgba(0, 30, 60, 0.95);
  color: #e0f7ff;
  padding: 8px 12px;
  border-radius: 6px;
  font-size: 12px;
  white-space: nowrap;
  opacity: 0;
  transition: opacity 0.3s;
  pointer-events: none;
  border: 1px solid rgba(0, 150, 255, 0.3);
  z-index: 100;
  text-align: center;
}

.map-area:hover .area-tooltip {
  opacity: 1;
}

.tooltip-location {
  font-weight: 600;
  color: #00ffff;
  margin-bottom: 4px;
}

.tooltip-density,
.tooltip-type,
.tooltip-area {
  margin-bottom: 2px;
  color: rgba(160, 208, 255, 0.8);
}

/* 图例样式 */
.map-legend {
  padding: 15px;
  background: rgba(0, 40, 80, 0.4);
  border-radius: 8px;
}

.legend-title {
  color: #a0d0ff;
  font-size: 14px;
  font-weight: 600;
  margin-bottom: 10px;
}

.legend-items {
  display: flex;
  flex-wrap: wrap;
  gap: 15px;
}

.legend-item {
  display: flex;
  align-items: center;
  gap: 8px;
}

.legend-color {
  width: 16px;
  height: 16px;
  border-radius: 50%;
}

.legend-color.low {
  background: #00a8e8;
  box-shadow: 0 0 8px rgba(0, 168, 232, 0.4);
}

.legend-color.medium {
  background: #ffaa00;
  box-shadow: 0 0 8px rgba(255, 170, 0, 0.4);
}

.legend-color.high {
  background: #ff4d4f;
  box-shadow: 0 0 8px rgba(255, 77, 79, 0.4);
}

.legend-color.critical {
  background: #990000;
  box-shadow: 0 0 8px rgba(153, 0, 0, 0.4);
}

.legend-text {
  color: rgba(160, 208, 255, 0.8);
  font-size: 12px;
}

/* 任务表格样式 */
.task-code {
  color: #00ffff;
  font-weight: 600;
}

.location-display {
  display: flex;
  align-items: center;
  gap: 8px;
  color: #a0d0ff;
}

.area-display {
  font-weight: 600;
  text-align: center;
}

.priority-display {
  font-weight: 600;
  text-align: center;
  padding: 4px 8px;
  border-radius: 4px;
}

.priority-display.critical {
  background: rgba(255, 77, 79, 0.15);
  color: #ff4d4f;
}

.priority-display.high {
  background: rgba(255, 170, 0, 0.15);
  color: #ffaa00;
}

.priority-display.medium {
  background: rgba(0, 168, 232, 0.15);
  color: #00a8e8;
}

.priority-display.low {
  background: rgba(160, 208, 255, 0.15);
  color: #a0d0ff;
}

/* 任务统计 */
.task-stats {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 15px;
  margin-top: 20px;
  margin-bottom: 20px;
}

.task-stats .stat-item {
  background: rgba(0, 40, 80, 0.4);
  border: 1px solid rgba(0, 150, 255, 0.2);
  border-radius: 8px;
  padding: 12px;
  text-align: center;
}

.task-stats .stat-label {
  color: rgba(160, 208, 255, 0.8);
  font-size: 12px;
  margin-bottom: 6px;
}

.task-stats .stat-value {
  color: #00ffff;
  font-size: 16px;
  font-weight: 700;
}

.task-stats .stat-value.success {
  color: #00ff88;
}

.task-actions {
  display: flex;
  gap: 10px;
  flex-wrap: wrap;
}

/* 清理资源调度 */
.resource-list {
  display: flex;
  flex-direction: column;
  gap: 15px;
}

.resource-item {
  background: rgba(0, 30, 60, 0.4);
  border: 1px solid rgba(0, 150, 255, 0.2);
  border-radius: 8px;
  padding: 15px;
  transition: all 0.3s;
}

.resource-item:hover {
  transform: translateY(-2px);
  border-color: rgba(0, 200, 255, 0.4);
}

.resource-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 10px;
}

.resource-name {
  color: #e0f7ff;
  font-size: 14px;
  font-weight: 600;
}

.resource-status {
  font-size: 11px;
  padding: 2px 8px;
  border-radius: 3px;
  font-weight: 600;
}

.resource-status.空闲 {
  background: rgba(0, 255, 136, 0.2);
  color: #00ff88;
}

.resource-status.作业中 {
  background: rgba(255, 170, 0, 0.2);
  color: #ffaa00;
}

.resource-status.维护中 {
  background: rgba(160, 208, 255, 0.2);
  color: #a0d0ff;
}

.resource-details {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(120px, 1fr));
  gap: 10px;
  margin-bottom: 10px;
}

.detail-item {
  display: flex;
  flex-direction: column;
}

.detail-label {
  color: rgba(160, 208, 255, 0.6);
  font-size: 11px;
  margin-bottom: 2px;
}

.detail-value {
  color: #a0d0ff;
  font-size: 12px;
  font-weight: 600;
}

.resource-actions {
  display: flex;
  gap: 10px;
  justify-content: flex-end;
}

/* AI清理建议 */
.ai-suggestions {
  display: flex;
  flex-direction: column;
  gap: 15px;
  margin-bottom: 20px;
}

.suggestion-item {
  display: flex;
  gap: 12px;
  align-items: flex-start;
}

.suggestion-icon {
  font-size: 24px;
  width: 40px;
  height: 40px;
  display: flex;
  align-items: center;
  justify-content: center;
  background: rgba(0, 100, 200, 0.2);
  border-radius: 8px;
  flex-shrink: 0;
}

.suggestion-content {
  flex: 1;
}

.suggestion-title {
  color: #e0f7ff;
  font-size: 14px;
  font-weight: 600;
  margin-bottom: 4px;
}

.suggestion-desc {
  color: rgba(160, 208, 255, 0.8);
  font-size: 12px;
  line-height: 1.5;
}

.suggestion-actions {
  display: flex;
  gap: 10px;
  justify-content: center;
}

/* 控制面板 */
.trash-controls .panel-controls {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(200px, 1fr));
  gap: 20px;
  align-items: center;
}

/* 动画 */
@keyframes pulse {
  0%, 100% {
    opacity: 1;
  }
  50% {
    opacity: 0.7;
  }
}

/* 响应式调整 */
@media (max-width: 1200px) {
  .trash-grid {
    grid-template-columns: 1fr;
  }

  .task-stats {
    grid-template-columns: repeat(2, 1fr);
  }

  .trash-controls .panel-controls {
    grid-template-columns: repeat(2, 1fr);
  }
}

@media (max-width: 768px) {
  .task-actions {
    flex-direction: column;
  }

  .task-stats {
    grid-template-columns: 1fr;
  }

  .trash-controls .panel-controls {
    grid-template-columns: 1fr;
  }

  .legend-items {
    flex-direction: column;
    gap: 10px;
  }
}
</style>