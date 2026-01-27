<!-- src/views/marine-supervision/DisasterWarning.vue -->
<template>
  <div class="page-container">
    <!-- 页面标题 -->
    <div class="page-header">
      <div class="header-content">
        <h1 class="page-title">海洋灾害预警</h1>
        <p class="page-subtitle">实时监测海洋灾害风险，智能预警，保障养殖安全</p>
      </div>
      <div class="header-actions">
        <el-button type="primary" :icon="Warning" @click="issueWarning">发布预警</el-button>
        <el-button type="success" :icon="Download" @click="exportReport">导出报告</el-button>
        <el-button type="warning" :icon="Setting" @click="showSettings">预警设置</el-button>
        <el-button type="info" :icon="Refresh" @click="refreshData">刷新</el-button>
      </div>
    </div>

    <!-- 预警统计概览 -->
    <div class="stats-grid">
      <div class="stat-item warning-stat">
        <div class="stat-icon">🌪️</div>
        <div class="stat-value">5</div>
        <div class="stat-label">当前预警数</div>
        <div class="stat-trend danger">+2</div>
      </div>
      <div class="stat-item warning-stat">
        <div class="stat-icon">🔥</div>
        <div class="stat-value">红色</div>
        <div class="stat-label">最高预警等级</div>
        <div class="stat-trend neutral">↑一级</div>
      </div>
      <div class="stat-item warning-stat">
        <div class="stat-icon">🏭</div>
        <div class="stat-value">186</div>
        <div class="stat-label">受影响设施</div>
        <div class="stat-trend warning">+32</div>
      </div>
      <div class="stat-item warning-stat">
        <div class="stat-icon">✅</div>
        <div class="stat-value">92%</div>
        <div class="stat-label">响应完成率</div>
        <div class="stat-trend positive">+5.3%</div>
      </div>
    </div>

    <!-- 主要内容区域 -->
    <div class="content-grid warning-grid">
      <!-- 左侧：灾害地图和预警列表 -->
      <div class="left-column">
        <!-- 灾害分布地图 -->
        <div class="tech-card">
          <div class="card-header">
            <h3>灾害风险分布图</h3>
            <div class="card-actions">
              <el-select v-model="mapLayer" size="small" style="width: 140px;">
                <el-option label="台风风险" value="typhoon" />
                <el-option label="赤潮风险" value="redtide" />
                <el-option label="风暴潮" value="storm" />
                <el-option label="综合风险" value="composite" />
              </el-select>
            </div>
          </div>
          <div class="card-body">
            <div class="disaster-map-container">
              <div class="map-header">
<<<<<<< HEAD
                <div class="map-title">海域灾害风险分布</div>
=======
                <div class="map-title">宁德市海域灾害风险分布</div>
>>>>>>> 14f98122adc0e36a1614231645ab1e38410aaff0
                <div class="map-time">更新时间: {{ currentTime }}</div>
              </div>

              <!-- 模拟灾害风险图 -->
              <div class="risk-map">
                <div v-for="risk in riskAreas" :key="risk.id"
                     class="risk-area"
                     :style="{
                       left: risk.x + '%',
                       top: risk.y + '%',
                       width: risk.size + 'px',
                       height: risk.size + 'px'
                     }"
                     :class="getRiskClass(risk.level)"
                     @click="handleRiskClick(risk)">
                  <div class="area-marker"></div>
                  <div class="area-tooltip">
                    <div class="tooltip-title">{{ risk.type }}预警</div>
                    <div class="tooltip-level">风险等级: {{ risk.level }}</div>
                    <div class="tooltip-area">影响区域: {{ risk.area }}</div>
                    <div class="tooltip-time">预计时间: {{ risk.time }}</div>
                  </div>
                </div>
              </div>

              <div class="map-legend">
                <div class="legend-title">风险等级</div>
                <div class="legend-items">
                  <div class="legend-item">
                    <span class="legend-color level1"></span>
                    <span class="legend-text">蓝色(一般)</span>
                  </div>
                  <div class="legend-item">
                    <span class="legend-color level2"></span>
                    <span class="legend-text">黄色(较重)</span>
                  </div>
                  <div class="legend-item">
                    <span class="legend-color level3"></span>
                    <span class="legend-text">橙色(严重)</span>
                  </div>
                  <div class="legend-item">
                    <span class="legend-color level4"></span>
                    <span class="legend-text">红色(特别严重)</span>
                  </div>
                </div>
              </div>
            </div>
          </div>
        </div>

        <!-- 预警列表 -->
        <div class="tech-card">
          <div class="card-header">
            <h3>实时预警列表</h3>
            <div class="card-actions">
              <el-input v-model="warningSearch" placeholder="搜索预警..." size="small" style="width: 160px;" clearable>
                <template #prefix>
                  <el-icon><Search /></el-icon>
                </template>
              </el-input>
              <el-select v-model="warningLevel" size="small" style="width: 120px;">
                <el-option label="全部等级" value="all" />
                <el-option label="红色预警" value="red" />
                <el-option label="橙色预警" value="orange" />
                <el-option label="黄色预警" value="yellow" />
                <el-option label="蓝色预警" value="blue" />
              </el-select>
            </div>
          </div>
          <div class="card-body">
            <div class="warning-table">
              <el-table :data="filteredWarnings" class="data-table" style="width: 100%" stripe>
                <el-table-column type="selection" width="55" />
                <el-table-column prop="title" label="预警标题" width="200">
                  <template #default="scope">
                    <div class="warning-title" :class="getLevelClass(scope.row.level)">
                      <el-icon v-if="scope.row.level === 'red'"><WarningFilled /></el-icon>
                      <el-icon v-else-if="scope.row.level === 'orange'"><Warning /></el-icon>
                      <el-icon v-else><InfoFilled /></el-icon>
                      <span>{{ scope.row.title }}</span>
                    </div>
                  </template>
                </el-table-column>
                <el-table-column prop="type" label="灾害类型" width="120">
                  <template #default="scope">
                    <el-tag :type="getTypeTag(scope.row.type)" size="small">
                      {{ scope.row.type }}
                    </el-tag>
                  </template>
                </el-table-column>
                <el-table-column prop="level" label="预警等级" width="100">
                  <template #default="scope">
                    <div class="level-display" :class="getLevelClass(scope.row.level)">
                      {{ getLevelText(scope.row.level) }}
                    </div>
                  </template>
                </el-table-column>
                <el-table-column prop="area" label="影响区域" width="150" />
                <el-table-column prop="startTime" label="开始时间" width="140" />
                <el-table-column prop="endTime" label="预计结束" width="140" />
                <el-table-column prop="status" label="状态" width="100">
                  <template #default="scope">
                    <el-tag :type="getStatusTag(scope.row.status)" size="small">
                      {{ scope.row.status }}
                    </el-tag>
                  </template>
                </el-table-column>
                <el-table-column label="操作" width="180" fixed="right">
                  <template #default="scope">
                    <el-button size="small" @click="viewWarning(scope.row)">详情</el-button>
                    <el-button size="small" type="primary" @click="dispatchResponse(scope.row)">处置</el-button>
                    <el-button size="small" type="warning" @click="broadcastWarning(scope.row)">广播</el-button>
                  </template>
                </el-table-column>
              </el-table>
            </div>

            <div class="warning-actions">
              <el-button type="primary" :icon="VideoPlay" @click="batchDispatch">批量处置</el-button>
              <el-button type="success" :icon="Check" @click="batchComplete">批量完成</el-button>
              <el-button type="warning" :icon="Bell" @click="batchNotify">批量通知</el-button>
              <el-button type="danger" :icon="Delete" @click="batchCancel">批量取消</el-button>
            </div>
          </div>
        </div>
      </div>

      <!-- 右侧：预警详情和应急响应 -->
      <div class="right-column">
        <!-- 应急响应状态 -->
        <div class="tech-card">
          <div class="card-header">
            <h3>应急响应状态</h3>
            <div class="card-actions">
              <el-button type="text" :icon="Refresh" @click="refreshResponse">刷新</el-button>
            </div>
          </div>
          <div class="card-body">
            <div class="response-status">
              <div class="status-card">
                <div class="status-title">红色预警响应</div>
                <div class="status-value danger">进行中</div>
                <div class="status-progress">
                  <el-progress :percentage="85" :status="'exception'" :stroke-width="8" />
                </div>
                <div class="status-info">已完成85%，剩余15%</div>
              </div>
              <div class="status-card">
                <div class="status-title">橙色预警响应</div>
                <div class="status-value warning">已启动</div>
                <div class="status-progress">
                  <el-progress :percentage="60" :status="'warning'" :stroke-width="8" />
                </div>
                <div class="status-info">已完成60%，剩余40%</div>
              </div>
              <div class="status-card">
                <div class="status-title">黄色预警响应</div>
                <div class="status-value success">已完成</div>
                <div class="status-progress">
                  <el-progress :percentage="100" :status="'success'" :stroke-width="8" />
                </div>
                <div class="status-info">已完成100%</div>
              </div>
            </div>

            <div class="response-stats">
              <div class="stat-item">
                <div class="stat-label">已响应设施</div>
                <div class="stat-value success">156/186</div>
              </div>
              <div class="stat-item">
                <div class="stat-label">平均响应时间</div>
                <div class="stat-value">28分钟</div>
              </div>
              <div class="stat-item">
                <div class="stat-label">人员到位率</div>
                <div class="stat-value success">94%</div>
              </div>
              <div class="stat-item">
                <div class="stat-label">物资准备率</div>
                <div class="stat-value warning">87%</div>
              </div>
            </div>
          </div>
        </div>

        <!-- 预警详情 -->
        <div class="tech-card">
          <div class="card-header">
            <h3>当前重点预警</h3>
            <div class="card-actions">
              <el-button type="danger" size="small" :icon="WarningFilled" @click="viewAllWarnings">查看全部</el-button>
            </div>
          </div>
          <div class="card-body">
            <div class="focus-warning">
              <div class="warning-header">
                <div class="warning-level red">红色预警</div>
                <div class="warning-time">发布时间: 2024-01-15 14:30</div>
              </div>
              <div class="warning-content">
                <h4>【台风预警】超强台风"海神"即将登陆</h4>
                <div class="warning-details">
                  <div class="detail-item">
                    <span class="detail-label">影响区域:</span>
                    <span class="detail-value">霞浦县、蕉城区、福鼎市</span>
                  </div>
                  <div class="detail-item">
                    <span class="detail-label">预计时间:</span>
                    <span class="detail-value">2024-01-16 08:00至2024-01-18 20:00</span>
                  </div>
                  <div class="detail-item">
                    <span class="detail-label">风力等级:</span>
                    <span class="detail-value danger">12-14级</span>
                  </div>
                  <div class="detail-item">
                    <span class="detail-label">浪高:</span>
                    <span class="detail-value danger">8-12米</span>
                  </div>
                </div>
                <div class="warning-measures">
                  <div class="measures-title">应对措施:</div>
                  <ol class="measures-list">
                    <li>立即加固养殖网箱和设施</li>
                    <li>暂停所有海上作业活动</li>
                    <li>人员撤离至安全区域</li>
                    <li>储备应急物资和设备</li>
                    <li>24小时值班监控</li>
                  </ol>
                </div>
              </div>
              <div class="warning-actions">
                <el-button type="danger" size="small" :icon="Notification">紧急通知</el-button>
                <el-button type="warning" size="small" :icon="Help">请求支援</el-button>
                <el-button type="primary" size="small" :icon="Document">应急预案</el-button>
              </div>
            </div>
          </div>
        </div>

        <!-- 气象数据 -->
        <div class="tech-card">
          <div class="card-header">
            <h3>实时气象数据</h3>
            <div class="card-actions">
              <el-button type="text" :icon="Refresh" @click="refreshWeather">刷新</el-button>
            </div>
          </div>
          <div class="card-body">
            <div class="weather-data">
              <div class="weather-item">
                <div class="weather-icon">🌡️</div>
                <div class="weather-info">
                  <div class="weather-label">温度</div>
                  <div class="weather-value">18℃</div>
                </div>
              </div>
              <div class="weather-item">
                <div class="weather-icon">💨</div>
                <div class="weather-info">
                  <div class="weather-label">风速</div>
                  <div class="weather-value warning">28m/s</div>
                </div>
              </div>
              <div class="weather-item">
                <div class="weather-icon">🌊</div>
                <div class="weather-info">
                  <div class="weather-label">浪高</div>
                  <div class="weather-value danger">6.5米</div>
                </div>
              </div>
              <div class="weather-item">
                <div class="weather-icon">💧</div>
                <div class="weather-info">
                  <div class="weather-label">湿度</div>
                  <div class="weather-value">85%</div>
                </div>
              </div>
            </div>
            <div class="weather-trend">
              <div class="trend-title">未来24小时趋势</div>
              <div class="trend-chart">
                <div class="trend-item" v-for="hour in weatherTrend" :key="hour.time">
                  <div class="trend-time">{{ hour.time }}</div>
                  <div class="trend-bar" :style="{ height: hour.wind + 'px' }"></div>
                  <div class="trend-value">{{ hour.wind }}m/s</div>
                </div>
              </div>
            </div>
          </div>
        </div>
      </div>
    </div>

    <!-- 控制面板 -->
    <div class="control-panel warning-controls">
      <div class="panel-title">灾害预警设置</div>
      <div class="panel-controls">
        <div class="control-group">
          <div class="control-label">预警发布阈值</div>
          <el-slider v-model="warningThreshold" :min="0" :max="100" :step="5" show-input />
        </div>
        <div class="control-group">
          <div class="control-label">监测频率</div>
          <el-select v-model="monitorFrequency" size="small" style="width: 140px;">
            <el-option label="实时监测" value="realtime" />
            <el-option label="每小时" value="hourly" />
            <el-option label="每3小时" value="3hour" />
            <el-option label="每6小时" value="6hour" />
          </el-select>
        </div>
        <div class="control-group">
          <div class="control-label">自动预警发布</div>
          <el-switch v-model="autoWarning" active-text="开启" inactive-text="关闭" />
        </div>
        <div class="control-group">
          <div class="control-label">通知方式</div>
          <el-checkbox-group v-model="notificationMethods" size="small">
            <el-checkbox label="短信" />
            <el-checkbox label="APP推送" />
            <el-checkbox label="电话" />
            <el-checkbox label="邮件" />
          </el-checkbox-group>
        </div>
        <div class="control-group">
          <div class="control-label">应急预案等级</div>
          <el-select v-model="emergencyLevel" size="small" style="width: 140px;">
            <el-option label="I级(特别重大)" value="1" />
            <el-option label="II级(重大)" value="2" />
            <el-option label="III级(较大)" value="3" />
            <el-option label="IV级(一般)" value="4" />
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
  Warning, Download, Setting, Refresh, Search,
  VideoPlay, Check, Bell, Delete, WarningFilled,
  InfoFilled, Notification, Help, Document
} from '@element-plus/icons-vue'
import { ElMessage, ElMessageBox } from 'element-plus'

// 数据
const mapLayer = ref('typhoon')
const warningSearch = ref('')
const warningLevel = ref('all')
const warningThreshold = ref(75)
const monitorFrequency = ref('realtime')
const autoWarning = ref(true)
const notificationMethods = ref(['短信', 'APP推送'])
const emergencyLevel = ref('2')
const currentTime = ref('')

// 风险区域数据
const riskAreas = reactive([
<<<<<<< HEAD
  { id: 1, type: '台风', level: 'red', area: '恒兴惠州海域', time: '16日08:00', x: 25, y: 30, size: 80 },
  { id: 2, type: '赤潮', level: 'orange', area: '恒兴南沙海域', time: '16日12:00', x: 50, y: 45, size: 60 },
  { id: 3, type: '风暴潮', level: 'yellow', area: '太二河源海域', time: '16日14:00', x: 70, y: 35, size: 50 },
  { id: 4, type: '大风', level: 'blue', area: '太二佛山海域', time: '16日10:00', x: 40, y: 60, size: 40 },
  { id: 5, type: '大浪', level: 'yellow', area: '恒兴番禺海域', time: '16日16:00', x: 20, y: 50, size: 45 },
  { id: 6, type: '暴雨', level: 'orange', area: '太二肇庆海域', time: '16日18:00', x: 60, y: 65, size: 55 },
  { id: 7, type: '雷电', level: 'blue', area: '恒兴珠海海域', time: '16日20:00', x: 80, y: 40, size: 35 }
=======
  { id: 1, type: '台风', level: 'red', area: '霞浦县海域', time: '16日08:00', x: 25, y: 30, size: 80 },
  { id: 2, type: '赤潮', level: 'orange', area: '蕉城区海域', time: '16日12:00', x: 50, y: 45, size: 60 },
  { id: 3, type: '风暴潮', level: 'yellow', area: '福鼎市海域', time: '16日14:00', x: 70, y: 35, size: 50 },
  { id: 4, type: '大风', level: 'blue', area: '霞浦东区', time: '16日10:00', x: 40, y: 60, size: 40 },
  { id: 5, type: '大浪', level: 'yellow', area: '蕉城北区', time: '16日16:00', x: 20, y: 50, size: 45 },
  { id: 6, type: '暴雨', level: 'orange', area: '福安海域', time: '16日18:00', x: 60, y: 65, size: 55 },
  { id: 7, type: '雷电', level: 'blue', area: '霞浦西区', time: '16日20:00', x: 80, y: 40, size: 35 }
>>>>>>> 14f98122adc0e36a1614231645ab1e38410aaff0
])

// 预警列表数据
const warnings = reactive([
<<<<<<< HEAD
  { id: 1, title: '台风"海神"红色预警', type: '台风', level: 'red', area: '恒兴惠州海域', startTime: '2024-01-15 14:30', endTime: '2024-01-18 20:00', status: '生效中' },
  { id: 2, title: '赤潮橙色预警', type: '赤潮', level: 'orange', area: '恒兴南沙海域', startTime: '2024-01-15 10:15', endTime: '2024-01-17 12:00', status: '处置中' },
  { id: 3, title: '风暴潮黄色预警', type: '风暴潮', level: 'yellow', area: '太二河源海域', startTime: '2024-01-15 09:45', endTime: '2024-01-16 18:00', status: '已响应' },
  { id: 4, title: '大风蓝色预警', type: '大风', level: 'blue', area: '太二佛山海域', startTime: '2024-01-15 08:20', endTime: '2024-01-16 12:00', status: '已完成' },
  { id: 5, title: '大浪黄色预警', type: '大浪', level: 'yellow', area: '恒兴番禺海域', startTime: '2024-01-15 07:30', endTime: '2024-01-16 15:00', status: '处置中' },
  { id: 6, title: '暴雨橙色预警', type: '暴雨', level: 'orange', area: '太二肇庆海域', startTime: '2024-01-14 22:10', endTime: '2024-01-16 10:00', status: '生效中' },
  { id: 7, title: '雷电蓝色预警', type: '雷电', level: 'blue', area: '恒兴珠海海域', startTime: '2024-01-14 20:45', endTime: '2024-01-16 08:00', status: '已完成' }
=======
  { id: 1, title: '台风"海神"红色预警', type: '台风', level: 'red', area: '宁德市全境', startTime: '2024-01-15 14:30', endTime: '2024-01-18 20:00', status: '生效中' },
  { id: 2, title: '赤潮橙色预警', type: '赤潮', level: 'orange', area: '蕉城区海域', startTime: '2024-01-15 10:15', endTime: '2024-01-17 12:00', status: '处置中' },
  { id: 3, title: '风暴潮黄色预警', type: '风暴潮', level: 'yellow', area: '福鼎市海域', startTime: '2024-01-15 09:45', endTime: '2024-01-16 18:00', status: '已响应' },
  { id: 4, title: '大风蓝色预警', type: '大风', level: 'blue', area: '霞浦东区', startTime: '2024-01-15 08:20', endTime: '2024-01-16 12:00', status: '已完成' },
  { id: 5, title: '大浪黄色预警', type: '大浪', level: 'yellow', area: '蕉城北区', startTime: '2024-01-15 07:30', endTime: '2024-01-16 15:00', status: '处置中' },
  { id: 6, title: '暴雨橙色预警', type: '暴雨', level: 'orange', area: '福安海域', startTime: '2024-01-14 22:10', endTime: '2024-01-16 10:00', status: '生效中' },
  { id: 7, title: '雷电蓝色预警', type: '雷电', level: 'blue', area: '霞浦西区', startTime: '2024-01-14 20:45', endTime: '2024-01-16 08:00', status: '已完成' }
>>>>>>> 14f98122adc0e36a1614231645ab1e38410aaff0
])

// 气象趋势数据
const weatherTrend = reactive([
  { time: '14:00', wind: 28 },
  { time: '16:00', wind: 32 },
  { time: '18:00', wind: 35 },
  { time: '20:00', wind: 38 },
  { time: '22:00', wind: 42 },
  { time: '00:00', wind: 45 },
  { time: '02:00', wind: 48 },
  { time: '04:00', wind: 52 },
  { time: '06:00', wind: 55 },
  { time: '08:00', wind: 58 },
  { time: '10:00', wind: 54 },
  { time: '12:00', wind: 46 }
])

// 计算属性
const filteredWarnings = computed(() => {
  let result = warnings
  if (warningSearch.value) {
    result = result.filter(item =>
        item.title.toLowerCase().includes(warningSearch.value.toLowerCase()) ||
        item.area.toLowerCase().includes(warningSearch.value.toLowerCase())
    )
  }
  if (warningLevel.value !== 'all') {
    result = result.filter(item => item.level === warningLevel.value)
  }
  return result
})

// 方法
const getRiskClass = (level) => {
  const classMap = {
    'blue': 'level1',
    'yellow': 'level2',
    'orange': 'level3',
    'red': 'level4'
  }
  return classMap[level] || 'level1'
}

const getTypeTag = (type) => {
  const typeMap = {
    '台风': 'danger',
    '赤潮': 'warning',
    '风暴潮': 'primary',
    '大风': 'info',
    '大浪': 'success',
    '暴雨': 'warning',
    '雷电': 'info'
  }
  return typeMap[type] || 'default'
}

const getLevelClass = (level) => {
  return level
}

const getLevelText = (level) => {
  const textMap = {
    'red': '红色',
    'orange': '橙色',
    'yellow': '黄色',
    'blue': '蓝色'
  }
  return textMap[level] || level
}

const getStatusTag = (status) => {
  const statusMap = {
    '生效中': 'danger',
    '处置中': 'warning',
    '已响应': 'primary',
    '已完成': 'success'
  }
  return statusMap[status] || 'default'
}

const issueWarning = () => {
  ElMessageBox.prompt('请输入预警内容', '发布预警', {
    confirmButtonText: '发布',
    cancelButtonText: '取消',
  }).then(({ value }) => {
    if (value) {
      ElMessage.success(`预警"${value}"已发布`)
    }
  })
}

const exportReport = () => {
  ElMessage.success('灾害预警报告导出成功')
}

const showSettings = () => {
  ElMessage.info('预警设置功能开发中...')
}

const refreshData = () => {
  ElMessage.success('灾害数据已刷新')
  updateTime()
}

const handleRiskClick = (risk) => {
  ElMessage.info(`点击了 ${risk.area}，${risk.type}预警，等级: ${risk.level}`)
}

const viewWarning = (warning) => {
  ElMessage.info(`查看预警详情: ${warning.title}`)
}

const dispatchResponse = (warning) => {
  ElMessage.success(`启动${warning.title}应急响应`)
}

const broadcastWarning = (warning) => {
  ElMessage.success(`已广播${warning.title}`)
}

const batchDispatch = () => {
  ElMessage.success('批量启动应急响应')
}

const batchComplete = () => {
  ElMessage.success('批量完成预警处置')
}

const batchNotify = () => {
  ElMessage.success('批量通知相关人员')
}

const batchCancel = () => {
  ElMessageBox.confirm('确定取消选中的预警吗？', '批量取消', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning',
  }).then(() => {
    ElMessage.success('选中预警已取消')
  })
}

const refreshResponse = () => {
  ElMessage.success('应急响应状态已刷新')
}

const viewAllWarnings = () => {
  ElMessage.info('查看全部预警')
}

const refreshWeather = () => {
  ElMessage.success('气象数据已刷新')
}

const saveSettings = () => {
  ElMessage.success('灾害预警设置已保存')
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
/* 灾害预警统计 */
.warning-stat {
  background: linear-gradient(135deg, rgba(200, 100, 100, 0.25), rgba(150, 50, 50, 0.35));
}

.warning-stat .stat-trend.danger {
  color: #ff4d4f;
}

/* 布局调整 */
.warning-grid {
  display: grid;
  grid-template-columns: 1fr 400px;
  gap: 20px;
  margin-bottom: 20px;
}

/* 灾害分布地图 */
.disaster-map-container {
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

.risk-map {
  position: relative;
  width: 100%;
  height: 300px;
  background: rgba(0, 30, 60, 0.5);
  border-radius: 8px;
  overflow: hidden;
  margin-bottom: 20px;
}

.risk-area {
  position: absolute;
  border-radius: 50%;
  cursor: pointer;
  transition: all 0.3s;
  transform: translate(-50%, -50%);
}

.risk-area:hover {
  transform: translate(-50%, -50%) scale(1.2);
  z-index: 10;
}

.area-marker {
  position: absolute;
  top: 50%;
  left: 50%;
  transform: translate(-50%, -50%);
  width: 16px;
  height: 16px;
  border-radius: 50%;
  background: currentColor;
  box-shadow: 0 0 20px currentColor;
}

.risk-area.level1 {
  color: #1890ff;
  border: 2px solid rgba(24, 144, 255, 0.3);
}

.risk-area.level2 {
  color: #ffaa00;
  border: 2px solid rgba(255, 170, 0, 0.3);
}

.risk-area.level3 {
  color: #ff7a45;
  border: 2px solid rgba(255, 122, 69, 0.3);
}

.risk-area.level4 {
  color: #ff4d4f;
  border: 2px solid rgba(255, 77, 79, 0.3);
  animation: pulse 1.5s infinite;
}

.area-tooltip {
  position: absolute;
  bottom: 100%;
  left: 50%;
  transform: translateX(-50%);
  background: rgba(0, 30, 60, 0.95);
  color: #e0f7ff;
  padding: 10px 15px;
  border-radius: 8px;
  font-size: 12px;
  width: 200px;
  opacity: 0;
  transition: opacity 0.3s;
  pointer-events: none;
  border: 1px solid rgba(0, 150, 255, 0.3);
  z-index: 100;
  text-align: left;
}

.risk-area:hover .area-tooltip {
  opacity: 1;
}

.tooltip-title {
  font-weight: 600;
  color: #00ffff;
  margin-bottom: 6px;
  font-size: 14px;
}

.tooltip-level,
.tooltip-area,
.tooltip-time {
  margin-bottom: 4px;
  color: rgba(160, 208, 255, 0.8);
  line-height: 1.4;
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

.legend-color.level1 {
  background: #1890ff;
  box-shadow: 0 0 8px rgba(24, 144, 255, 0.4);
}

.legend-color.level2 {
  background: #ffaa00;
  box-shadow: 0 0 8px rgba(255, 170, 0, 0.4);
}

.legend-color.level3 {
  background: #ff7a45;
  box-shadow: 0 0 8px rgba(255, 122, 69, 0.4);
}

.legend-color.level4 {
  background: #ff4d4f;
  box-shadow: 0 0 8px rgba(255, 77, 79, 0.4);
}

.legend-text {
  color: rgba(160, 208, 255, 0.8);
  font-size: 12px;
}

/* 预警表格样式 */
.warning-title {
  display: flex;
  align-items: center;
  gap: 8px;
  font-weight: 600;
}

.warning-title.red {
  color: #ff4d4f;
}

.warning-title.orange {
  color: #ff7a45;
}

.warning-title.yellow {
  color: #ffaa00;
}

.warning-title.blue {
  color: #1890ff;
}

.level-display {
  font-weight: 600;
  text-align: center;
  padding: 4px 8px;
  border-radius: 4px;
}

.level-display.red {
  background: rgba(255, 77, 79, 0.15);
  color: #ff4d4f;
}

.level-display.orange {
  background: rgba(255, 122, 69, 0.15);
  color: #ff7a45;
}

.level-display.yellow {
  background: rgba(255, 170, 0, 0.15);
  color: #ffaa00;
}

.level-display.blue {
  background: rgba(24, 144, 255, 0.15);
  color: #1890ff;
}

.warning-actions {
  display: flex;
  gap: 10px;
  flex-wrap: wrap;
  margin-top: 20px;
}

/* 应急响应状态 */
.response-status {
  display: flex;
  flex-direction: column;
  gap: 15px;
  margin-bottom: 20px;
}

.status-card {
  background: rgba(0, 30, 60, 0.4);
  border: 1px solid rgba(0, 150, 255, 0.2);
  border-radius: 8px;
  padding: 15px;
}

.status-title {
  color: #e0f7ff;
  font-size: 14px;
  font-weight: 600;
  margin-bottom: 8px;
}

.status-value {
  font-size: 18px;
  font-weight: 700;
  margin-bottom: 10px;
}

.status-value.danger {
  color: #ff4d4f;
}

.status-value.warning {
  color: #ffaa00;
}

.status-value.success {
  color: #00ff88;
}

.status-progress {
  margin-bottom: 8px;
}

.status-info {
  color: rgba(160, 208, 255, 0.7);
  font-size: 12px;
  text-align: center;
}

.response-stats {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 15px;
}

.response-stats .stat-item {
  background: rgba(0, 40, 80, 0.4);
  border: 1px solid rgba(0, 150, 255, 0.2);
  border-radius: 8px;
  padding: 12px;
  text-align: center;
}

.response-stats .stat-label {
  color: rgba(160, 208, 255, 0.8);
  font-size: 12px;
  margin-bottom: 6px;
}

.response-stats .stat-value {
  color: #00ffff;
  font-size: 16px;
  font-weight: 700;
}

.response-stats .stat-value.success {
  color: #00ff88;
}

.response-stats .stat-value.warning {
  color: #ffaa00;
}

/* 重点预警详情 */
.focus-warning {
  background: rgba(255, 77, 79, 0.1);
  border: 1px solid rgba(255, 77, 79, 0.3);
  border-radius: 8px;
  padding: 20px;
}

.warning-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 15px;
  padding-bottom: 10px;
  border-bottom: 1px solid rgba(255, 77, 79, 0.2);
}

.warning-level.red {
  background: rgba(255, 77, 79, 0.2);
  color: #ff4d4f;
  padding: 6px 12px;
  border-radius: 4px;
  font-weight: 700;
  font-size: 14px;
}

.warning-time {
  color: rgba(160, 208, 255, 0.7);
  font-size: 12px;
}

.warning-content h4 {
  color: #ff4d4f;
  font-size: 16px;
  margin-bottom: 15px;
}

.warning-details {
  margin-bottom: 20px;
}

.detail-item {
  display: flex;
  margin-bottom: 8px;
}

.detail-label {
  color: #a0d0ff;
  min-width: 80px;
  font-size: 13px;
}

.detail-value {
  color: #e0f7ff;
  flex: 1;
  font-weight: 500;
}

.detail-value.danger {
  color: #ff4d4f;
}

.warning-measures {
  margin-bottom: 20px;
}

.measures-title {
  color: #ffaa00;
  font-weight: 600;
  margin-bottom: 10px;
}

.measures-list {
  color: #e0f7ff;
  padding-left: 20px;
  margin: 0;
}

.measures-list li {
  margin-bottom: 5px;
  line-height: 1.5;
}

.warning-actions {
  display: flex;
  gap: 10px;
  justify-content: center;
}

/* 气象数据 */
.weather-data {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 15px;
  margin-bottom: 20px;
}

.weather-item {
  display: flex;
  align-items: center;
  gap: 12px;
  background: rgba(0, 30, 60, 0.4);
  border: 1px solid rgba(0, 150, 255, 0.2);
  border-radius: 8px;
  padding: 12px;
}

.weather-icon {
  font-size: 24px;
  width: 40px;
  height: 40px;
  display: flex;
  align-items: center;
  justify-content: center;
  background: rgba(0, 100, 200, 0.2);
  border-radius: 50%;
  flex-shrink: 0;
}

.weather-info {
  flex: 1;
}

.weather-label {
  color: rgba(160, 208, 255, 0.8);
  font-size: 12px;
  margin-bottom: 4px;
}

.weather-value {
  color: #00ffff;
  font-size: 18px;
  font-weight: 700;
}

.weather-value.warning {
  color: #ffaa00;
}

.weather-value.danger {
  color: #ff4d4f;
}

.weather-trend {
  margin-top: 20px;
}

.trend-title {
  color: #e0f7ff;
  font-size: 14px;
  font-weight: 600;
  margin-bottom: 15px;
  text-align: center;
}

.trend-chart {
  display: flex;
  justify-content: space-between;
  align-items: flex-end;
  height: 100px;
  padding: 0 10px;
}

.trend-item {
  display: flex;
  flex-direction: column;
  align-items: center;
  flex: 1;
}

.trend-time {
  color: rgba(160, 208, 255, 0.7);
  font-size: 10px;
  margin-bottom: 5px;
}

.trend-bar {
  width: 8px;
  background: linear-gradient(to top, #00a8e8, #00ffff);
  border-radius: 4px 4px 0 0;
  min-height: 10px;
  transition: height 0.5s ease;
}

.trend-value {
  color: #a0d0ff;
  font-size: 10px;
  margin-top: 5px;
}

/* 控制面板 */
.warning-controls .panel-controls {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(200px, 1fr));
  gap: 20px;
  align-items: center;
}

/* 动画 */
@keyframes pulse {
  0%, 100% {
    opacity: 1;
    box-shadow: 0 0 20px currentColor;
  }
  50% {
    opacity: 0.7;
    box-shadow: 0 0 30px currentColor;
  }
}

/* 响应式调整 */
@media (max-width: 1200px) {
  .warning-grid {
    grid-template-columns: 1fr;
  }

  .weather-data {
    grid-template-columns: repeat(4, 1fr);
  }

  .warning-controls .panel-controls {
    grid-template-columns: repeat(2, 1fr);
  }
}

@media (max-width: 768px) {
  .warning-actions {
    flex-direction: column;
  }

  .weather-data {
    grid-template-columns: repeat(2, 1fr);
  }

  .response-stats {
    grid-template-columns: 1fr;
  }

  .warning-controls .panel-controls {
    grid-template-columns: 1fr;
  }

  .legend-items {
    flex-direction: column;
    gap: 10px;
  }

  .trend-chart {
    flex-wrap: wrap;
    height: auto;
  }

  .trend-item {
    width: 25%;
    margin-bottom: 15px;
  }
}
</style>