<!-- src/views/marine-supervision/LawEnforcement.vue -->
<template>
  <div class="page-container">
    <!-- 页面标题 -->
    <div class="page-header">
      <div class="header-content">
        <h1 class="page-title">执法调度任务</h1>
        <p class="page-subtitle">智能化执法任务调度，高效处置违法违规行为，保障海洋秩序</p>
      </div>
      <div class="header-actions">
        <el-button type="primary" :icon="Plus" @click="createTask">新建任务</el-button>
        <el-button type="success" :icon="Download" @click="exportReport">导出报告</el-button>
        <el-button type="warning" :icon="Setting" @click="showSettings">调度设置</el-button>
        <el-button type="info" :icon="Refresh" @click="refreshData">刷新</el-button>
      </div>
    </div>

    <!-- 执法统计概览 -->
    <div class="stats-grid">
      <div class="stat-item law-stat">
        <div class="stat-icon">⚖️</div>
        <div class="stat-value">24</div>
        <div class="stat-label">进行中任务</div>
        <div class="stat-trend neutral">+3</div>
      </div>
      <div class="stat-item law-stat">
        <div class="stat-icon">✅</div>
        <div class="stat-value">156</div>
        <div class="stat-label">本月完成数</div>
        <div class="stat-trend positive">+18</div>
      </div>
      <div class="stat-item law-stat">
        <div class="stat-icon">📊</div>
        <div class="stat-value">88%</div>
        <div class="stat-label">任务完成率</div>
        <div class="stat-trend positive">+3.2%</div>
      </div>
      <div class="stat-item law-stat">
        <div class="stat-icon">⏱️</div>
        <div class="stat-value">3.2小时</div>
        <div class="stat-label">平均处置时间</div>
        <div class="stat-trend positive">-0.5小时</div>
      </div>
    </div>

    <!-- 主要内容区域 -->
    <div class="content-grid law-grid">
      <!-- 左侧：执法任务管理 -->
      <div class="left-column">
        <!-- 执法任务列表 -->
        <div class="tech-card">
          <div class="card-header">
            <h3>执法任务列表</h3>
            <div class="card-actions">
              <el-input v-model="taskSearch" placeholder="搜索任务..." size="small" style="width: 160px;" clearable>
                <template #prefix>
                  <el-icon><Search /></el-icon>
                </template>
              </el-input>
              <el-select v-model="taskStatus" size="small" style="width: 120px;">
                <el-option label="全部状态" value="all" />
                <el-option label="待派发" value="pending" />
                <el-option label="进行中" value="processing" />
                <el-option label="已完成" value="completed" />
                <el-option label="已超时" value="timeout" />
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
                <el-table-column prop="name" label="任务名称" width="180" />
                <el-table-column prop="target" label="执法对象" width="150">
                  <template #default="scope">
                    <div class="target-info">
                      <div class="target-name">{{ scope.row.target }}</div>
                      <div class="target-location">{{ scope.row.location }}</div>
                    </div>
                  </template>
                </el-table-column>
                <el-table-column prop="type" label="执法类型" width="120">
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
                <el-table-column prop="assignee" label="执法人员" width="120" />
                <el-table-column prop="deadline" label="截止时间" width="140" />
                <el-table-column prop="status" label="状态" width="100">
                  <template #default="scope">
                    <el-tag :type="getStatusTag(scope.row.status)" size="small">
                      {{ scope.row.status }}
                    </el-tag>
                  </template>
                </el-table-column>
                <el-table-column label="操作" width="180" fixed="right">
                  <template #default="scope">
                    <el-button size="small" @click="viewTask(scope.row)">详情</el-button>
                    <el-button size="small" type="primary" @click="dispatchTask(scope.row)"
                               :disabled="scope.row.status !== '待派发'">派发</el-button>
                    <el-button size="small" type="success" @click="completeTask(scope.row)"
                               :disabled="scope.row.status !== '进行中'">完成</el-button>
                  </template>
                </el-table-column>
              </el-table>
            </div>

            <!-- 任务统计 -->
            <div class="task-stats">
              <div class="stat-item">
                <div class="stat-label">待派发任务</div>
                <div class="stat-value">8个</div>
              </div>
              <div class="stat-item">
                <div class="stat-label">进行中任务</div>
                <div class="stat-value">15个</div>
              </div>
              <div class="stat-item">
                <div class="stat-label">今日完成</div>
                <div class="stat-value success">12个</div>
              </div>
              <div class="stat-item">
                <div class="stat-label">超时任务</div>
                <div class="stat-value danger">3个</div>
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

        <!-- 执法资源调度 -->
        <div class="tech-card">
          <div class="card-header">
            <h3>执法资源调度</h3>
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
                    <span class="detail-label">执法人员:</span>
                    <span class="detail-value">{{ resource.personnel }}人</span>
                  </div>
                  <div class="detail-item">
                    <span class="detail-label">当前任务:</span>
                    <span class="detail-value">{{ resource.task || '空闲' }}</span>
                  </div>
                  <div class="detail-item">
                    <span class="detail-label">预计空闲:</span>
                    <span class="detail-value">{{ resource.freeTime || '立即' }}</span>
                  </div>
                </div>
                <div class="resource-actions">
                  <el-button size="small" @click="viewResource(resource)">详情</el-button>
                  <el-button size="small" type="primary" @click="assignResource(resource)"
                             :disabled="resource.status !== '空闲'">调度</el-button>
                </div>
              </div>
            </div>
          </div>
        </div>
      </div>

      <!-- 右侧：执法地图与详情 -->
      <div class="right-column">
        <!-- 执法分布地图 -->
        <div class="tech-card">
          <div class="card-header">
            <h3>执法任务分布</h3>
            <div class="card-actions">
              <el-select v-model="mapType" size="small" style="width: 140px;">
                <el-option label="任务分布" value="tasks" />
                <el-option label="违规热点" value="hotspots" />
                <el-option label="执法力量" value="forces" />
                <el-option label="实时监控" value="monitor" />
              </el-select>
            </div>
          </div>
          <div class="card-body">
            <div class="enforcement-map-container">
              <div class="map-header">
<<<<<<< HEAD
                <div class="map-title">恒兴和太二示范点执法任务分布</div>
=======
                <div class="map-title">宁德市执法任务分布</div>
>>>>>>> 14f98122adc0e36a1614231645ab1e38410aaff0
                <div class="map-time">更新时间: {{ currentTime }}</div>
              </div>

              <!-- 模拟执法地图 -->
              <div class="enforcement-map">
                <div v-for="task in mapTasks" :key="task.id"
                     class="map-task"
                     :style="{
                       left: task.x + '%',
                       top: task.y + '%'
                     }"
                     :class="getTaskStatusClass(task.status)"
                     @click="handleTaskClick(task)">
                  <div class="task-marker"></div>
                  <div class="task-tooltip">
                    <div class="tooltip-title">{{ task.name }}</div>
                    <div class="tooltip-status">{{ task.status }}</div>
                    <div class="tooltip-target">{{ task.target }}</div>
                    <div class="tooltip-deadline">截止: {{ task.deadline }}</div>
                  </div>
                </div>
              </div>

              <div class="map-legend">
                <div class="legend-title">任务状态</div>
                <div class="legend-items">
                  <div class="legend-item">
                    <span class="legend-color pending"></span>
                    <span class="legend-text">待派发</span>
                  </div>
                  <div class="legend-item">
                    <span class="legend-color processing"></span>
                    <span class="legend-text">进行中</span>
                  </div>
                  <div class="legend-item">
                    <span class="legend-color completed"></span>
                    <span class="legend-text">已完成</span>
                  </div>
                  <div class="legend-item">
                    <span class="legend-color timeout"></span>
                    <span class="legend-text">已超时</span>
                  </div>
                </div>
              </div>
            </div>
          </div>
        </div>

        <!-- 重点任务详情 -->
        <div class="tech-card">
          <div class="card-header">
            <h3>重点任务详情</h3>
            <div class="card-actions">
              <el-button type="text" :icon="Refresh" @click="refreshFocusTask">刷新</el-button>
            </div>
          </div>
          <div class="card-body">
            <div class="focus-task">
              <div class="task-header">
                <div class="task-title">【紧急】违规超密度养殖处置</div>
                <div class="task-priority urgent">紧急</div>
              </div>
              <div class="task-content">
                <el-descriptions :column="1" border size="small">
                  <el-descriptions-item label="任务编号">LE-20240115-001</el-descriptions-item>
<<<<<<< HEAD
                  <el-descriptions-item label="执法对象">恒兴惠州养殖场</el-descriptions-item>
=======
                  <el-descriptions-item label="执法对象">霞浦三号养殖场</el-descriptions-item>
>>>>>>> 14f98122adc0e36a1614231645ab1e38410aaff0
                  <el-descriptions-item label="违规类型">超密度养殖</el-descriptions-item>
                  <el-descriptions-item label="违规程度">严重</el-descriptions-item>
                  <el-descriptions-item label="执法人员">王执法员、李助理</el-descriptions-item>
                  <el-descriptions-item label="开始时间">2024-01-15 09:30</el-descriptions-item>
                  <el-descriptions-item label="截止时间">2024-01-15 18:00</el-descriptions-item>
<<<<<<< HEAD
                  <el-descriptions-item label="当前位置">惠州海域</el-descriptions-item>
=======
                  <el-descriptions-item label="当前位置">霞浦县东区海域</el-descriptions-item>
>>>>>>> 14f98122adc0e36a1614231645ab1e38410aaff0
                </el-descriptions>

                <div class="task-progress">
                  <div class="progress-title">任务进度</div>
                  <div class="progress-bar">
                    <el-progress :percentage="75" :status="'primary'" :stroke-width="10" />
                  </div>
                  <div class="progress-info">
                    <div class="info-item">
                      <span class="info-label">已用时间:</span>
                      <span class="info-value">3.5小时</span>
                    </div>
                    <div class="info-item">
                      <span class="info-label">剩余时间:</span>
                      <span class="info-value">5小时</span>
                    </div>
                  </div>
                </div>

                <div class="task-actions">
                  <el-button type="primary" size="small" :icon="Phone">联系执法人员</el-button>
                  <el-button type="warning" size="small" :icon="Camera">查看现场</el-button>
                  <el-button type="info" size="small" :icon="Document">查看案卷</el-button>
                </div>
              </div>
            </div>
          </div>
        </div>

        <!-- 违规类型统计 -->
        <div class="tech-card">
          <div class="card-header">
            <h3>违规类型统计</h3>
            <div class="card-actions">
              <el-select v-model="statPeriod" size="small" style="width: 100px;">
                <el-option label="本月" value="month" />
                <el-option label="本季" value="quarter" />
                <el-option label="本年" value="year" />
              </el-select>
            </div>
          </div>
          <div class="card-body">
            <div class="violation-stats">
              <div class="stats-chart">
                <div class="chart-item" v-for="item in violationTypes" :key="item.type">
                  <div class="chart-bar" :style="{ height: item.count * 2 + 'px' }">
                    <div class="bar-value">{{ item.count }}</div>
                  </div>
                  <div class="chart-label">{{ item.type }}</div>
                </div>
              </div>
              <div class="stats-summary">
                <div class="summary-item">
                  <div class="summary-title">最高频违规</div>
                  <div class="summary-value">超密度养殖</div>
                </div>
                <div class="summary-item">
                  <div class="summary-title">累计处罚</div>
                  <div class="summary-value success">¥285,000</div>
                </div>
                <div class="summary-item">
                  <div class="summary-title">整改完成率</div>
                  <div class="summary-value warning">78%</div>
                </div>
                <div class="summary-item">
                  <div class="summary-title">重复违规率</div>
                  <div class="summary-value danger">15%</div>
                </div>
              </div>
            </div>
          </div>
        </div>
      </div>
    </div>

    <!-- 控制面板 -->
    <div class="control-panel law-controls">
      <div class="panel-title">执法调度设置</div>
      <div class="panel-controls">
        <div class="control-group">
          <div class="control-label">任务优先级规则</div>
          <el-select v-model="priorityRule" size="small" style="width: 160px;">
            <el-option label="紧急程度优先" value="urgency" />
            <el-option label="距离优先" value="distance" />
            <el-option label="时间优先" value="time" />
            <el-option label="综合评分" value="composite" />
          </el-select>
        </div>
        <div class="control-group">
          <div class="control-label">超时预警阈值</div>
          <el-input-number v-model="timeoutThreshold" :min="1" :max="24" :step="1" size="small" />
          <span style="color: #a0d0ff; margin-left: 8px;">小时</span>
        </div>
        <div class="control-group">
          <div class="control-label">自动任务分配</div>
          <el-switch v-model="autoAssignment" active-text="开启" inactive-text="关闭" />
        </div>
        <div class="control-group">
          <div class="control-label">实时位置跟踪</div>
          <el-switch v-model="realTimeTracking" active-text="开启" inactive-text="关闭" />
        </div>
        <div class="control-group">
          <div class="control-label">任务完成标准</div>
          <el-select v-model="completionStandard" size="small" style="width: 140px;">
            <el-option label="现场确认" value="onsite" />
            <el-option label="照片确认" value="photo" />
            <el-option label="视频确认" value="video" />
            <el-option label="综合确认" value="composite" />
          </el-select>
        </div>
        <el-button type="primary" :icon="Setting" @click="saveSettings">保存设置</el-button>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted, onUnmounted } from 'vue'
import {
  Plus, Download, Setting, Refresh, Search,
  VideoPlay, Check, Clock, Delete, Phone,
  Camera, Document
} from '@element-plus/icons-vue'
import { ElMessage, ElMessageBox } from 'element-plus'

// 数据
const taskSearch = ref('')
const taskStatus = ref('all')
const mapType = ref('tasks')
const statPeriod = ref('month')
const priorityRule = ref('urgency')
const timeoutThreshold = ref(6)
const autoAssignment = ref(true)
const realTimeTracking = ref(true)
const completionStandard = ref('composite')
const currentTime = ref('')

// 执法任务
const tasks = reactive([
<<<<<<< HEAD
  { id: 'LE-001', name: '违规超密度养殖处置', target: '恒兴惠州养殖场', location: '惠州海域', type: '超密度养殖', priority: '紧急', assignee: '王执法员', deadline: '2024-01-15 18:00', status: '进行中' },
  { id: 'LE-002', name: '非法捕捞巡查', target: '太二河源渔船', location: '河源水域', type: '非法捕捞', priority: '高', assignee: '李执法员', deadline: '2024-01-15 17:00', status: '进行中' },
  { id: 'LE-003', name: '水域污染调查', target: '恒兴南沙养殖场', location: '南沙海域', type: '水域污染', priority: '紧急', assignee: '', deadline: '2024-01-16 12:00', status: '待派发' },
  { id: 'LE-004', name: '养殖证核查', target: '太二佛山养殖场', location: '佛山海域', type: '证件核查', priority: '中', assignee: '张执法员', deadline: '2024-01-14 16:00', status: '已完成' },
  { id: 'LE-005', name: '违禁药品检查', target: '恒兴番禺渔药店', location: '番禺市区', type: '药品违规', priority: '高', assignee: '赵执法员', deadline: '2024-01-15 15:00', status: '已超时' },
  { id: 'LE-006', name: '养殖废弃物处置', target: '太二肇庆养殖场', location: '肇庆北区', type: '环保违规', priority: '中', assignee: '刘执法员', deadline: '2024-01-16 14:00', status: '进行中' },
  { id: 'LE-007', name: '海域占用核查', target: '恒兴珠海养殖户', location: '珠海东区', type: '海域违规', priority: '低', assignee: '', deadline: '2024-01-17 10:00', status: '待派发' },
  { id: 'LE-008', name: '养殖密度复查', target: '太二河源养殖场', location: '河源南区', type: '超密度养殖', priority: '高', assignee: '陈执法员', deadline: '2024-01-13 18:00', status: '已完成' }
=======
  { id: 'LE-001', name: '违规超密度养殖处置', target: '霞浦三号养殖场', location: '霞浦县东区', type: '超密度养殖', priority: '紧急', assignee: '王执法员', deadline: '2024-01-15 18:00', status: '进行中' },
  { id: 'LE-002', name: '非法捕捞巡查', target: '福鼎一号渔船', location: '福鼎海域', type: '非法捕捞', priority: '高', assignee: '李执法员', deadline: '2024-01-15 17:00', status: '进行中' },
  { id: 'LE-003', name: '水域污染调查', target: '蕉城化工厂', location: '蕉城区', type: '水域污染', priority: '紧急', assignee: '', deadline: '2024-01-16 12:00', status: '待派发' },
  { id: 'LE-004', name: '养殖证核查', target: '霞浦九号养殖场', location: '霞浦西区', type: '证件核查', priority: '中', assignee: '张执法员', deadline: '2024-01-14 16:00', status: '已完成' },
  { id: 'LE-005', name: '违禁药品检查', target: '福安渔药店', location: '福安市', type: '药品违规', priority: '高', assignee: '赵执法员', deadline: '2024-01-15 15:00', status: '已超时' },
  { id: 'LE-006', name: '养殖废弃物处置', target: '蕉城五号池塘', location: '蕉城区', type: '环保违规', priority: '中', assignee: '刘执法员', deadline: '2024-01-16 14:00', status: '进行中' },
  { id: 'LE-007', name: '海域占用核查', target: '霞浦东区养殖户', location: '霞浦东区', type: '海域违规', priority: '低', assignee: '', deadline: '2024-01-17 10:00', status: '待派发' },
  { id: 'LE-008', name: '养殖密度复查', target: '福鼎二号养殖场', location: '福鼎市', type: '超密度养殖', priority: '高', assignee: '陈执法员', deadline: '2024-01-13 18:00', status: '已完成' }
>>>>>>> 14f98122adc0e36a1614231645ab1e38410aaff0
])

// 地图任务
const mapTasks = reactive([
<<<<<<< HEAD
  { id: 1, name: '违规超密度养殖处置', target: '恒兴惠州养殖场', status: 'processing', deadline: '今日18:00', x: 25, y: 30 },
  { id: 2, name: '非法捕捞巡查', target: '太二河源渔船', status: 'processing', deadline: '今日17:00', x: 70, y: 35 },
  { id: 3, name: '水域污染调查', target: '恒兴南沙养殖场', status: 'pending', deadline: '明日12:00', x: 50, y: 45 },
  { id: 4, name: '养殖证核查', target: '太二佛山养殖场', status: 'completed', deadline: '昨日16:00', x: 40, y: 60 },
  { id: 5, name: '违禁药品检查', target: '恒兴番禺渔药店', status: 'timeout', deadline: '今日15:00', x: 80, y: 40 },
  { id: 6, name: '养殖废弃物处置', target: '太二肇庆养殖场', status: 'processing', deadline: '明日14:00', x: 35, y: 70 },
  { id: 7, name: '海域占用核查', target: '恒兴珠海养殖户', status: 'pending', deadline: '后日10:00', x: 60, y: 65 },
  { id: 8, name: '养殖密度复查', target: '太二河源养殖场', status: 'completed', deadline: '前日18:00', x: 20, y: 50 }
=======
  { id: 1, name: '违规超密度养殖处置', target: '霞浦三号养殖场', status: 'processing', deadline: '今日18:00', x: 25, y: 30 },
  { id: 2, name: '非法捕捞巡查', target: '福鼎一号渔船', status: 'processing', deadline: '今日17:00', x: 70, y: 35 },
  { id: 3, name: '水域污染调查', target: '蕉城化工厂', status: 'pending', deadline: '明日12:00', x: 50, y: 45 },
  { id: 4, name: '养殖证核查', target: '霞浦九号养殖场', status: 'completed', deadline: '昨日16:00', x: 40, y: 60 },
  { id: 5, name: '违禁药品检查', target: '福安渔药店', status: 'timeout', deadline: '今日15:00', x: 80, y: 40 },
  { id: 6, name: '养殖废弃物处置', target: '蕉城五号池塘', status: 'processing', deadline: '明日14:00', x: 35, y: 70 },
  { id: 7, name: '海域占用核查', target: '霞浦东区养殖户', status: 'pending', deadline: '后日10:00', x: 60, y: 65 },
  { id: 8, name: '养殖密度复查', target: '福鼎二号养殖场', status: 'completed', deadline: '前日18:00', x: 20, y: 50 }
>>>>>>> 14f98122adc0e36a1614231645ab1e38410aaff0
])

// 执法资源
const resources = reactive([
  { id: 1, name: '执法船01号', type: '船舶', personnel: 4, location: '霞浦港口', status: '作业中', task: 'LE-001', freeTime: '18:30' },
  { id: 2, name: '执法车01号', type: '车辆', personnel: 3, location: '蕉城区', status: '空闲', task: null, freeTime: '立即' },
  { id: 3, name: '无人机01号', type: '设备', personnel: 1, location: '福鼎海域', status: '作业中', task: 'LE-002', freeTime: '17:00' },
  { id: 4, name: '执法船02号', type: '船舶', personnel: 5, location: '福安港口', status: '维护中', task: null, freeTime: '明日' },
  { id: 5, name: '执法车02号', type: '车辆', personnel: 2, location: '霞浦县', status: '作业中', task: 'LE-006', freeTime: '16:00' },
  { id: 6, name: '无人机02号', type: '设备', personnel: 1, location: '蕉城北区', status: '空闲', task: null, freeTime: '立即' }
])

// 违规类型统计
const violationTypes = reactive([
  { type: '超密度养殖', count: 45 },
  { type: '非法捕捞', count: 32 },
  { type: '水域污染', count: 28 },
  { type: '证件违规', count: 24 },
  { type: '药品违规', count: 18 },
  { type: '环保违规', count: 15 },
  { type: '海域占用', count: 12 }
])

// 计算属性
const filteredTasks = computed(() => {
  let result = tasks
  if (taskSearch.value) {
    result = result.filter(item =>
        item.id.toLowerCase().includes(taskSearch.value.toLowerCase()) ||
        item.name.toLowerCase().includes(taskSearch.value.toLowerCase()) ||
        item.target.toLowerCase().includes(taskSearch.value.toLowerCase())
    )
  }
  if (taskStatus.value !== 'all') {
    result = result.filter(item => {
      const statusMap = {
        'pending': '待派发',
        'processing': '进行中',
        'completed': '已完成',
        'timeout': '已超时'
      }
      return item.status === statusMap[taskStatus.value]
    })
  }
  return result
})

// 方法
const getTypeTag = (type) => {
  const typeMap = {
    '超密度养殖': 'danger',
    '非法捕捞': 'warning',
    '水域污染': 'primary',
    '证件核查': 'info',
    '药品违规': 'success',
    '环保违规': 'warning',
    '海域违规': 'info'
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
    '待派发': 'info',
    '进行中': 'warning',
    '已完成': 'success',
    '已超时': 'danger'
  }
  return statusMap[status] || 'default'
}

const getTaskStatusClass = (status) => {
  return status
}

const createTask = () => {
  ElMessageBox.prompt('请输入任务名称', '新建执法任务', {
    confirmButtonText: '创建',
    cancelButtonText: '取消',
  }).then(({ value }) => {
    if (value) {
      ElMessage.success(`执法任务"${value}"已创建`)
    }
  })
}

const exportReport = () => {
  ElMessage.success('执法报告导出成功')
}

const showSettings = () => {
  ElMessage.info('调度设置功能开发中...')
}

const refreshData = () => {
  ElMessage.success('执法数据已刷新')
  updateTime()
}

const viewTask = (task) => {
  ElMessage.info(`查看任务详情: ${task.name}`)
}

const dispatchTask = (task) => {
  ElMessage.success(`派发任务: ${task.name}`)
}

const completeTask = (task) => {
  ElMessage.success(`完成任务: ${task.name}`)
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

const assignResource = (resource) => {
  ElMessage.success(`调度资源: ${resource.name}`)
}

const handleTaskClick = (task) => {
  ElMessage.info(`点击了 ${task.name}，状态: ${task.status}`)
}

const refreshFocusTask = () => {
  ElMessage.success('重点任务已刷新')
}

const saveSettings = () => {
  ElMessage.success('执法调度设置已保存')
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
/* 示范点信息样式 */
.demo-site-info {
  display: flex;
  gap: 8px;
  margin-bottom: 16px;
}

.demo-site-info .el-tag {
  font-size: 12px;
  padding: 4px 12px;
}

=======
>>>>>>> 14f98122adc0e36a1614231645ab1e38410aaff0
/* 执法统计卡片 */
.law-stat {
  background: linear-gradient(135deg, rgba(150, 100, 200, 0.25), rgba(100, 50, 150, 0.35));
}

/* 布局调整 */
.law-grid {
  display: grid;
  grid-template-columns: 2fr 1fr;
  gap: 20px;
  margin-bottom: 20px;
}

/* 执法任务表格 */
.task-code {
  color: #00ffff;
  font-weight: 600;
}

.target-info {
  line-height: 1.4;
}

.target-name {
  color: #e0f7ff;
  font-weight: 500;
}

.target-location {
  color: rgba(160, 208, 255, 0.6);
  font-size: 11px;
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

.task-stats .stat-value.danger {
  color: #ff4d4f;
}

.task-actions {
  display: flex;
  gap: 10px;
  flex-wrap: wrap;
}

/* 执法资源调度 */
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
  grid-template-columns: repeat(2, 1fr);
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

/* 执法分布地图 */
.enforcement-map-container {
  background: linear-gradient(135deg, #0a1e3a, #0c2444);
  border-radius: 12px;
  padding: 20px;
  position: relative;
  overflow: hidden;
  min-height: 300px;
}

.map-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
}

.map-title {
  color: #00ffff;
  font-size: 16px;
  font-weight: 600;
}

.map-time {
  color: rgba(160, 208, 255, 0.7);
  font-size: 12px;
  background: rgba(0, 40, 80, 0.5);
  padding: 4px 8px;
  border-radius: 4px;
}

.enforcement-map {
  position: relative;
  width: 100%;
  height: 200px;
  background: rgba(0, 30, 60, 0.5);
  border-radius: 8px;
  overflow: hidden;
  margin-bottom: 20px;
}

.map-task {
  position: absolute;
  width: 24px;
  height: 24px;
  transform: translate(-50%, -50%);
  cursor: pointer;
  transition: all 0.3s;
}

.map-task:hover {
  transform: translate(-50%, -50%) scale(1.5);
  z-index: 10;
}

.task-marker {
  position: absolute;
  top: 50%;
  left: 50%;
  transform: translate(-50%, -50%);
  width: 12px;
  height: 12px;
  border-radius: 50%;
  background: currentColor;
  box-shadow: 0 0 10px currentColor;
}

.map-task.pending .task-marker {
  background: #1890ff;
  box-shadow: 0 0 10px #1890ff;
}

.map-task.processing .task-marker {
  background: #ffaa00;
  box-shadow: 0 0 10px #ffaa00;
}

.map-task.completed .task-marker {
  background: #00ff88;
  box-shadow: 0 0 10px #00ff88;
}

.map-task.timeout .task-marker {
  background: #ff4d4f;
  box-shadow: 0 0 10px #ff4d4f;
}

.task-tooltip {
  position: absolute;
  bottom: 100%;
  left: 50%;
  transform: translateX(-50%);
  background: rgba(0, 30, 60, 0.95);
  color: #e0f7ff;
  padding: 8px 12px;
  border-radius: 6px;
  font-size: 12px;
  width: 180px;
  opacity: 0;
  transition: opacity 0.3s;
  pointer-events: none;
  border: 1px solid rgba(0, 150, 255, 0.3);
  z-index: 100;
  text-align: center;
}

.map-task:hover .task-tooltip {
  opacity: 1;
}

.tooltip-title {
  font-weight: 600;
  color: #00ffff;
  margin-bottom: 4px;
}

.tooltip-status {
  font-size: 11px;
  padding: 2px 6px;
  border-radius: 3px;
  display: inline-block;
  margin-bottom: 4px;
}

.map-task.pending .tooltip-status {
  background: rgba(24, 144, 255, 0.2);
  color: #1890ff;
}

.map-task.processing .tooltip-status {
  background: rgba(255, 170, 0, 0.2);
  color: #ffaa00;
}

.map-task.completed .tooltip-status {
  background: rgba(0, 255, 136, 0.2);
  color: #00ff88;
}

.map-task.timeout .tooltip-status {
  background: rgba(255, 77, 79, 0.2);
  color: #ff4d4f;
}

.tooltip-target,
.tooltip-deadline {
  color: rgba(160, 208, 255, 0.8);
  font-size: 11px;
  margin-bottom: 2px;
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
  width: 12px;
  height: 12px;
  border-radius: 50%;
}

.legend-color.pending {
  background: #1890ff;
  box-shadow: 0 0 8px rgba(24, 144, 255, 0.4);
}

.legend-color.processing {
  background: #ffaa00;
  box-shadow: 0 0 8px rgba(255, 170, 0, 0.4);
}

.legend-color.completed {
  background: #00ff88;
  box-shadow: 0 0 8px rgba(0, 255, 136, 0.4);
}

.legend-color.timeout {
  background: #ff4d4f;
  box-shadow: 0 0 8px rgba(255, 77, 79, 0.4);
}

.legend-text {
  color: rgba(160, 208, 255, 0.8);
  font-size: 12px;
}

/* 重点任务详情 */
.focus-task {
  background: rgba(0, 30, 60, 0.4);
  border: 1px solid rgba(0, 150, 255, 0.2);
  border-radius: 8px;
  padding: 20px;
}

.task-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 15px;
  padding-bottom: 10px;
  border-bottom: 1px solid rgba(0, 150, 255, 0.2);
}

.task-title {
  color: #e0f7ff;
  font-size: 16px;
  font-weight: 600;
}

.task-priority {
  font-size: 12px;
  padding: 4px 8px;
  border-radius: 4px;
  font-weight: 700;
}

.task-priority.urgent {
  background: rgba(255, 77, 79, 0.2);
  color: #ff4d4f;
}

.task-content {
  display: flex;
  flex-direction: column;
  gap: 20px;
}

:deep(.el-descriptions) {
  background: rgba(0, 30, 60, 0.3);
}

:deep(.el-descriptions__label) {
  color: #a0d0ff;
}

:deep(.el-descriptions__content) {
  color: #e0f7ff;
}

.task-progress {
  display: flex;
  flex-direction: column;
  gap: 10px;
}

.progress-title {
  color: #00ffff;
  font-size: 14px;
  font-weight: 600;
}

.progress-info {
  display: flex;
  gap: 20px;
  justify-content: center;
}

.info-item {
  display: flex;
  flex-direction: column;
  align-items: center;
}

.info-label {
  color: rgba(160, 208, 255, 0.6);
  font-size: 12px;
  margin-bottom: 4px;
}

.info-value {
  color: #e0f7ff;
  font-size: 14px;
  font-weight: 600;
}

.task-actions {
  display: flex;
  gap: 10px;
  justify-content: center;
  padding-top: 15px;
  border-top: 1px solid rgba(0, 150, 255, 0.2);
}

/* 违规类型统计 */
.violation-stats {
  display: flex;
  flex-direction: column;
  gap: 20px;
}

.stats-chart {
  display: flex;
  justify-content: space-between;
  align-items: flex-end;
  height: 150px;
  padding: 0 10px;
  border-bottom: 1px solid rgba(0, 150, 255, 0.2);
  padding-bottom: 20px;
}

.chart-item {
  display: flex;
  flex-direction: column;
  align-items: center;
  flex: 1;
}

.chart-bar {
  width: 30px;
  background: linear-gradient(to top, #00a8e8, #00ffff);
  border-radius: 6px 6px 0 0;
  position: relative;
  min-height: 10px;
}

.bar-value {
  position: absolute;
  top: -25px;
  left: 50%;
  transform: translateX(-50%);
  color: #00ffff;
  font-size: 12px;
  font-weight: 600;
}

.chart-label {
  color: #a0d0ff;
  font-size: 10px;
  margin-top: 8px;
  text-align: center;
  white-space: nowrap;
}

.stats-summary {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 15px;
}

.summary-item {
  background: rgba(0, 30, 60, 0.4);
  border: 1px solid rgba(0, 150, 255, 0.2);
  border-radius: 8px;
  padding: 12px;
  text-align: center;
}

.summary-title {
  color: rgba(160, 208, 255, 0.8);
  font-size: 12px;
  margin-bottom: 6px;
}

.summary-value {
  color: #00ffff;
  font-size: 16px;
  font-weight: 700;
}

.summary-value.success {
  color: #00ff88;
}

.summary-value.warning {
  color: #ffaa00;
}

.summary-value.danger {
  color: #ff4d4f;
}

/* 控制面板 */
.law-controls .panel-controls {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(200px, 1fr));
  gap: 20px;
  align-items: center;
}

/* 响应式调整 */
@media (max-width: 1200px) {
  .law-grid {
    grid-template-columns: 1fr;
  }

  .task-stats {
    grid-template-columns: repeat(2, 1fr);
  }

  .stats-summary {
    grid-template-columns: repeat(4, 1fr);
  }

  .law-controls .panel-controls {
    grid-template-columns: repeat(2, 1fr);
  }
}

@media (max-width: 768px) {
  .task-actions {
    flex-direction: column;
  }

  .stats-summary {
    grid-template-columns: repeat(2, 1fr);
  }

  .stats-chart {
    flex-wrap: wrap;
    height: auto;
    gap: 15px;
  }

  .chart-item {
    width: 14%;
  }

  .law-controls .panel-controls {
    grid-template-columns: 1fr;
  }

  .legend-items {
    flex-direction: column;
    gap: 10px;
  }
}
</style>