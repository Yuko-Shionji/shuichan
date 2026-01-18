<template>
  <div class="disease-warning-container">
    <div class="page-header">
      <h2>{{ $route.meta.title }}</h2>
      <div class="header-actions">
        <el-button type="primary" @click="refreshData">
          <el-icon><Refresh /></el-icon>刷新数据
        </el-button>
        <el-button type="success" @click="showThresholdDialog = true">
          <el-icon><Setting /></el-icon>预警设置
        </el-button>
        <el-button type="warning" @click="showNotificationSettings = true">
          <el-icon><Bell /></el-icon>通知配置
        </el-button>
      </div>
    </div>

    <!-- 实时预警概览 -->
    <div class="overview-section">
      <el-card class="overview-card">
        <template #header>
          <div class="card-header">
            <span>实时预警概览</span>
            <span class="update-time">最后更新: {{ lastUpdateTime }}</span>
          </div>
        </template>
        <div class="overview-content">
          <div class="risk-level">
            <el-statistic :value="currentRiskLevel.level" title="当前风险等级" />
            <el-tag :type="currentRiskLevel.type" size="large" class="risk-tag">
              {{ currentRiskLevel.name }}
            </el-tag>
          </div>
          <div class="warning-stats">
            <el-statistic :value="warningStats.level1" title="一级预警" :precision="0">
              <template #prefix>
                <el-icon color="#F56C6C"><WarningFilled /></el-icon>
              </template>
            </el-statistic>
            <el-statistic :value="warningStats.level2" title="二级预警" :precision="0">
              <template #prefix>
                <el-icon color="#E6A23C"><WarningFilled /></el-icon>
              </template>
            </el-statistic>
            <el-statistic :value="warningStats.level3" title="三级预警" :precision="0">
              <template #prefix>
                <el-icon color="#67C23A"><WarningFilled /></el-icon>
              </template>
            </el-statistic>
          </div>
        </div>
      </el-card>
    </div>

    <!-- 实时数据监测 -->
    <div class="monitoring-section">
      <el-card class="monitoring-card">
        <template #header>
          <div class="card-header">
            <span>实时数据监测</span>
            <el-select v-model="currentTab" size="small" @change="switchTab">
              <el-option label="环境参数" value="environment" />
              <el-option label="生物特征" value="biological" />
              <el-option label="水质指标" value="water" />
            </el-select>
          </div>
        </template>
        <div class="monitoring-content">
          <el-tabs v-model="currentTab" type="card">
            <!-- 环境参数 -->
            <el-tab-pane label="环境参数" name="environment">
              <div class="sensor-grid">
                <el-card v-for="sensor in monitoringData.environment" :key="sensor.id" class="sensor-card">
                  <div class="sensor-header">
                    <span class="sensor-name">{{ sensor.name }}</span>
                    <el-tag :type="getSensorStatusType(sensor.status)">
                      {{ sensor.status }}
                    </el-tag>
                  </div>
                  <div class="sensor-value">
                    <el-progress 
                      :percentage="getSensorPercentage(sensor)" 
                      :stroke-color="getSensorProgressColor(sensor)"
                      :status="getSensorProgressStatus(sensor)"
                    />
                    <div class="value-info">
                      <span class="current-value">{{ sensor.value }}{{ sensor.unit }}</span>
                      <span class="normal-range">
                        正常范围: {{ sensor.normalRange[0] }}-{{ sensor.normalRange[1] }}{{ sensor.unit }}
                      </span>
                    </div>
                  </div>
                  <div class="sensor-trend">
                    <el-icon :color="sensor.trend > 0 ? '#F56C6C' : '#67C23A'" v-if="sensor.trend > 0">
                      <ArrowUp />
                    </el-icon>
                    <el-icon :color="sensor.trend > 0 ? '#F56C6C' : '#67C23A'" v-else>
                      <ArrowDown />
                    </el-icon>
                    <span>{{ Math.abs(sensor.trend) }}% {{ sensor.trend > 0 ? '上升' : '下降' }}</span>
                  </div>
                </el-card>
              </div>
            </el-tab-pane>

            <!-- 生物特征 -->
            <el-tab-pane label="生物特征" name="biological">
              <div class="sensor-grid">
                <el-card v-for="sensor in monitoringData.biological" :key="sensor.id" class="sensor-card">
                  <div class="sensor-header">
                    <span class="sensor-name">{{ sensor.name }}</span>
                    <el-tag :type="getSensorStatusType(sensor.status)">
                      {{ sensor.status }}
                    </el-tag>
                  </div>
                  <div class="sensor-value">
                    <el-progress 
                      :percentage="getSensorPercentage(sensor)" 
                      :stroke-color="getSensorProgressColor(sensor)"
                      :status="getSensorProgressStatus(sensor)"
                    />
                    <div class="value-info">
                      <span class="current-value">{{ sensor.value }}{{ sensor.unit }}</span>
                      <span class="normal-range">
                        正常范围: {{ sensor.normalRange[0] }}-{{ sensor.normalRange[1] }}{{ sensor.unit }}
                      </span>
                    </div>
                  </div>
                  <div class="sensor-trend">
                    <el-icon :color="sensor.trend > 0 ? '#F56C6C' : '#67C23A'" v-if="sensor.trend > 0">
                      <ArrowUp />
                    </el-icon>
                    <el-icon :color="sensor.trend > 0 ? '#F56C6C' : '#67C23A'" v-else>
                      <ArrowDown />
                    </el-icon>
                    <span>{{ Math.abs(sensor.trend) }}% {{ sensor.trend > 0 ? '上升' : '下降' }}</span>
                  </div>
                </el-card>
              </div>
            </el-tab-pane>

            <!-- 水质指标 -->
            <el-tab-pane label="水质指标" name="water">
              <div class="sensor-grid">
                <el-card v-for="sensor in monitoringData.water" :key="sensor.id" class="sensor-card">
                  <div class="sensor-header">
                    <span class="sensor-name">{{ sensor.name }}</span>
                    <el-tag :type="getSensorStatusType(sensor.status)">
                      {{ sensor.status }}
                    </el-tag>
                  </div>
                  <div class="sensor-value">
                    <el-progress 
                      :percentage="getSensorPercentage(sensor)" 
                      :stroke-color="getSensorProgressColor(sensor)"
                      :status="getSensorProgressStatus(sensor)"
                    />
                    <div class="value-info">
                      <span class="current-value">{{ sensor.value }}{{ sensor.unit }}</span>
                      <span class="normal-range">
                        正常范围: {{ sensor.normalRange[0] }}-{{ sensor.normalRange[1] }}{{ sensor.unit }}
                      </span>
                    </div>
                  </div>
                  <div class="sensor-trend">
                    <el-icon :color="sensor.trend > 0 ? '#F56C6C' : '#67C23A'" v-if="sensor.trend > 0">
                      <ArrowUp />
                    </el-icon>
                    <el-icon :color="sensor.trend > 0 ? '#F56C6C' : '#67C23A'" v-else>
                      <ArrowDown />
                    </el-icon>
                    <span>{{ Math.abs(sensor.trend) }}% {{ sensor.trend > 0 ? '上升' : '下降' }}</span>
                  </div>
                </el-card>
              </div>
            </el-tab-pane>
          </el-tabs>
        </div>
      </el-card>
    </div>

    <!-- 数据可视化 -->
    <div class="chart-section">
      <el-card class="chart-card">
        <template #header>
          <div class="card-header">
            <span>病害风险趋势</span>
            <el-select v-model="chartTimeRange" size="small" @change="updateChart">
              <el-option label="24小时" value="24h" />
              <el-option label="7天" value="7d" />
              <el-option label="30天" value="30d" />
            </el-select>
          </div>
        </template>
        <div class="chart-content">
          <div id="disease-chart" ref="chartRef" class="chart"></div>
        </div>
      </el-card>
    </div>

    <!-- 实时预警信息 -->
    <div class="warning-section">
      <el-card class="warning-card">
        <template #header>
          <div class="card-header">
            <span>实时预警信息</span>
            <el-button type="text" @click="markAllAsRead">全部已读</el-button>
          </div>
        </template>
        <div class="warning-content">
          <el-empty v-if="recentWarnings.length === 0" description="暂无预警信息" />
          <div v-else class="warning-list">
            <el-timeline>
              <el-timeline-item
                v-for="warning in recentWarnings"
                :key="warning.id"
                :timestamp="warning.time"
                :type="getWarningType(warning.level)"
                placement="top"
              >
                <div class="warning-item" :class="{ 'unread': !warning.read }">
                  <div class="warning-header">
                    <span class="warning-title">{{ warning.title }}</span>
                    <el-tag :type="getWarningType(warning.level)" size="small">
                      {{ getWarningLevelName(warning.level) }}
                    </el-tag>
                  </div>
                  <div class="warning-content">
                    {{ warning.content }}
                  </div>
                  <div class="warning-actions">
                    <el-button type="text" size="small" @click="viewWarningDetail(warning)">
                      查看详情
                    </el-button>
                    <el-button type="text" size="small" @click="warning.read = true">
                      标记已读
                    </el-button>
                  </div>
                </div>
              </el-timeline-item>
            </el-timeline>
          </div>
        </div>
      </el-card>
    </div>

    <!-- 历史预警记录 -->
    <div class="history-section">
      <el-card class="history-card">
        <template #header>
          <div class="card-header">
            <span>历史预警记录</span>
            <el-input
              v-model="historySearch"
              placeholder="搜索预警记录"
              clearable
              size="small"
              @input="filterHistoryWarnings"
            >
              <template #prefix>
                <el-icon><Search /></el-icon>
              </template>
            </el-input>
          </div>
        </template>
        <div class="history-content">
          <el-table v-loading="loading" :data="filteredHistoryWarnings" stripe style="width: 100%">
            <el-table-column prop="time" label="预警时间" width="180" />
            <el-table-column prop="title" label="预警标题" />
            <el-table-column prop="level" label="预警级别" width="100">
              <template #default="scope">
                <el-tag :type="getWarningType(scope.row.level)">
                  {{ getWarningLevelName(scope.row.level) }}
                </el-tag>
              </template>
            </el-table-column>
            <el-table-column prop="content" label="预警内容" show-overflow-tooltip />
            <el-table-column prop="status" label="处理状态" width="100">
              <template #default="scope">
                <el-tag :type="scope.row.status === '已处理' ? 'success' : 'info'">
                  {{ scope.row.status }}
                </el-tag>
              </template>
            </el-table-column>
            <el-table-column label="操作" width="150">
              <template #default="scope">
                <el-button type="primary" size="small" @click="viewWarningDetail(scope.row)">
                  详情
                </el-button>
                <el-button type="success" size="small" @click="markAsHandled(scope.row)" :disabled="scope.row.status === '已处理'">
                  处理
                </el-button>
              </template>
            </el-table-column>
          </el-table>
          <div class="pagination">
            <el-pagination
              v-model:current-page="currentPage"
              v-model:page-size="pageSize"
              :page-sizes="[10, 20, 50, 100]"
              layout="total, sizes, prev, pager, next, jumper"
              :total="filteredHistoryWarnings.length"
              @size-change="handleSizeChange"
              @current-change="handleCurrentChange"
            />
          </div>
        </div>
      </el-card>
    </div>

    <!-- 预警阈值设置对话框 -->
    <el-dialog
      v-model="showThresholdDialog"
      title="预警阈值设置"
      width="600px"
    >
      <el-form :model="warningThresholds" label-width="120px">
        <el-form-item label="环境参数阈值">
          <el-slider
            v-model="warningThresholds.environment"
            range
            :min="0"
            :max="100"
            :marks="{ 0: '0', 33: '低', 66: '中', 100: '高' }"
          />
          <div class="threshold-values">
            <span>三级预警: <  {{ warningThresholds.environment[0] }}%</span>
            <span>二级预警: {{ warningThresholds.environment[0] }}% - {{ warningThresholds.environment[1] }}%</span>
            <span>一级预警: > {{ warningThresholds.environment[1] }}%</span>
          </div>
        </el-form-item>
        <el-form-item label="生物特征阈值">
          <el-slider
            v-model="warningThresholds.biological"
            range
            :min="0"
            :max="100"
            :marks="{ 0: '0', 33: '低', 66: '中', 100: '高' }"
          />
          <div class="threshold-values">
            <span>三级预警: <  {{ warningThresholds.biological[0] }}%</span>
            <span>二级预警: {{ warningThresholds.biological[0] }}% - {{ warningThresholds.biological[1] }}%</span>
            <span>一级预警: > {{ warningThresholds.biological[1] }}%</span>
          </div>
        </el-form-item>
        <el-form-item label="水质指标阈值">
          <el-slider
            v-model="warningThresholds.water"
            range
            :min="0"
            :max="100"
            :marks="{ 0: '0', 33: '低', 66: '中', 100: '高' }"
          />
          <div class="threshold-values">
            <span>三级预警: <  {{ warningThresholds.water[0] }}%</span>
            <span>二级预警: {{ warningThresholds.water[0] }}% - {{ warningThresholds.water[1] }}%</span>
            <span>一级预警: > {{ warningThresholds.water[1] }}%</span>
          </div>
        </el-form-item>
      </el-form>
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="showThresholdDialog = false">取消</el-button>
          <el-button type="primary" @click="saveThresholds">保存设置</el-button>
        </span>
      </template>
    </el-dialog>

    <!-- 通知设置对话框 -->
    <el-dialog
      v-model="showNotificationSettings"
      title="通知设置"
      width="500px"
    >
      <el-form :model="notificationSettings" label-width="100px">
        <el-form-item label="系统内消息">
          <el-switch v-model="notificationSettings.system" />
        </el-form-item>
        <el-form-item label="短信通知">
          <el-switch v-model="notificationSettings.sms" />
        </el-form-item>
        <el-form-item label="邮件通知">
          <el-switch v-model="notificationSettings.email" />
        </el-form-item>
        <el-form-item label="通知级别">
          <el-checkbox-group v-model="notificationSettings.levels">
            <el-checkbox label="1">一级预警</el-checkbox>
            <el-checkbox label="2">二级预警</el-checkbox>
            <el-checkbox label="3">三级预警</el-checkbox>
          </el-checkbox-group>
        </el-form-item>
        <el-form-item label="联系人信息">
          <el-input v-model="notificationSettings.contact" placeholder="输入手机号或邮箱" clearable />
        </el-form-item>
      </el-form>
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="showNotificationSettings = false">取消</el-button>
          <el-button type="primary" @click="saveNotificationSettings">保存设置</el-button>
        </span>
      </template>
    </el-dialog>

    <!-- 预警详情对话框 -->
    <el-dialog
      v-model="showWarningDetail"
      title="预警详情"
      width="600px"
    >
      <div v-if="selectedWarning" class="warning-detail">
        <div class="detail-header">
          <h3>{{ selectedWarning.title }}</h3>
          <el-tag :type="getWarningType(selectedWarning.level)">
            {{ getWarningLevelName(selectedWarning.level) }}
          </el-tag>
        </div>
        <div class="detail-info">
          <p><strong>预警时间:</strong> {{ selectedWarning.time }}</p>
          <p><strong>预警类型:</strong> {{ selectedWarning.type }}</p>
          <p><strong>影响范围:</strong> {{ selectedWarning.area }}</p>
        </div>
        <div class="detail-content">
          <h4>预警描述:</h4>
          <p>{{ selectedWarning.content }}</p>
        </div>
        <div class="detail-recommendation">
          <h4>防控建议:</h4>
          <ul>
            <li v-for="(item, index) in selectedWarning.recommendations" :key="index">
              {{ item }}
            </li>
          </ul>
        </div>
      </div>
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="showWarningDetail = false">关闭</el-button>
          <el-button type="primary" @click="exportWarningDetail">导出报告</el-button>
        </span>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, onUnmounted, computed } from 'vue'
import { ElMessage, ElNotification } from 'element-plus'
import * as echarts from 'echarts'
import {
  Refresh,
  Setting,
  Bell,
  WarningFilled,
  ArrowUp,
  ArrowDown,
  Search
} from '@element-plus/icons-vue'

// 响应式数据
const chartRef = ref(null)
const chartInstance = ref(null)
const currentTab = ref('environment')
const chartTimeRange = ref('24h')
const lastUpdateTime = ref('')
const showThresholdDialog = ref(false)
const showNotificationSettings = ref(false)
const showWarningDetail = ref(false)
const selectedWarning = ref(null)
const loading = ref(false)
const currentPage = ref(1)
const pageSize = ref(10)
const historySearch = ref('')

// 预警阈值设置
const warningThresholds = reactive({
  environment: [30, 70],  // [三级阈值, 二级阈值]
  biological: [25, 65],
  water: [35, 75]
})

// 通知设置
const notificationSettings = reactive({
  system: true,
  sms: true,
  email: false,
  levels: ['1', '2'],
  contact: 'admin@example.com'
})

// 当前风险等级
const currentRiskLevel = reactive({
  level: 2,
  name: '中等风险',
  type: 'warning'
})

// 预警统计
const warningStats = reactive({
  level1: 0,
  level2: 0,
  level3: 0
})

// 监测数据
const monitoringData = reactive({
  environment: [
    { id: 'env_temp', name: '温度', value: 28.5, unit: '°C', status: '正常', normalRange: [22, 28], trend: 0.5 },
    { id: 'env_humidity', name: '湿度', value: 82, unit: '%', status: '异常', normalRange: [60, 80], trend: 2.1 },
    { id: 'env_ammonia', name: '氨气浓度', value: 1.2, unit: 'mg/L', status: '正常', normalRange: [0, 2.0], trend: -0.1 },
    { id: 'env_oxygen', name: '溶解氧', value: 5.8, unit: 'mg/L', status: '警告', normalRange: [5, 8], trend: -0.3 }
  ],
  biological: [
    { id: 'bio_activity', name: '活动量', value: 75, unit: '%', status: '正常', normalRange: [60, 90], trend: 1.2 },
    { id: 'bio_feed', name: '摄食量', value: 68, unit: '%', status: '异常', normalRange: [70, 95], trend: -2.5 },
    { id: 'bio_growth', name: '生长速率', value: 0.8, unit: 'g/day', status: '正常', normalRange: [0.5, 1.2], trend: 0.1 },
    { id: 'bio_mortality', name: '死亡率', value: 1.2, unit: '%', status: '警告', normalRange: [0, 1.0], trend: 0.3 }
  ],
  water: [
    { id: 'water_ph', name: 'pH值', value: 7.8, unit: '', status: '正常', normalRange: [7.5, 8.5], trend: 0.1 },
    { id: 'water_turbidity', name: '浊度', value: 25, unit: 'NTU', status: '异常', normalRange: [0, 20], trend: 1.8 },
    { id: 'water_nitrite', name: '亚硝酸盐', value: 0.15, unit: 'mg/L', status: '警告', normalRange: [0, 0.1], trend: 0.02 },
    { id: 'water_phosphate', name: '磷酸盐', value: 0.8, unit: 'mg/L', status: '正常', normalRange: [0.5, 1.0], trend: -0.05 }
  ]
})

// 历史预警记录
const historyWarnings = reactive([
  { id: 1, title: '高氨氮预警', level: 2, time: '2026-01-14 10:30:00', content: '养殖池氨氮浓度超过预警阈值', type: '水质异常', area: '1号养殖池', read: true, status: '已处理', recommendations: ['立即开启增氧设备', '检测水源质量', '减少投喂量'] },
  { id: 2, title: '低溶解氧预警', level: 1, time: '2026-01-14 09:15:00', content: '养殖池溶解氧浓度严重不足', type: '水质异常', area: '2号养殖池', read: false, status: '处理中', recommendations: ['紧急增氧', '检查增氧设备', '降低养殖密度'] },
  { id: 3, title: '异常死亡率预警', level: 2, time: '2026-01-14 08:45:00', content: '检测到异常死亡现象', type: '生物异常', area: '3号养殖池', read: true, status: '已处理', recommendations: ['隔离病鱼', '检测水质', '采样送检'] },
  { id: 4, title: '温度异常预警', level: 3, time: '2026-01-13 18:20:00', content: '水温波动超过正常范围', type: '环境异常', area: '4号养殖池', read: true, status: '已处理', recommendations: ['检查温控设备', '调整换水频率', '监测水温变化'] },
  { id: 5, title: 'pH值异常预警', level: 2, time: '2026-01-13 16:40:00', content: 'pH值偏离正常范围', type: '水质异常', area: '1号养殖池', read: true, status: '已处理', recommendations: ['检测水源pH值', '调整水质', '监测变化趋势'] }
])

// 最近预警信息
const recentWarnings = computed(() => {
  return historyWarnings.slice(0, 5)
})

// 过滤后的历史预警
const filteredHistoryWarnings = computed(() => {
  if (!historySearch.value) {
    return historyWarnings
  }
  return historyWarnings.filter(warning => 
    warning.title.includes(historySearch.value) || 
    warning.content.includes(historySearch.value) ||
    warning.type.includes(historySearch.value)
  )
})

// 图表数据
const chartData = reactive({
  time: [],
  environmentRisk: [],
  biologicalRisk: [],
  waterRisk: [],
  overallRisk: []
})

// 模拟数据采集
const fetchSensorData = async () => {
  return new Promise(resolve => {
    setTimeout(() => {
      // 更新环境参数
      monitoringData.environment.forEach(sensor => {
        const variation = (Math.random() - 0.5) * (sensor.normalRange[1] - sensor.normalRange[0]) * 0.1
        sensor.value = parseFloat((sensor.value + variation).toFixed(2))
        
        // 更新状态
        if (sensor.value < sensor.normalRange[0] || sensor.value > sensor.normalRange[1]) {
          sensor.status = '异常'
        } else if (sensor.value < sensor.normalRange[0] * 1.1 && sensor.value > sensor.normalRange[1] * 0.9) {
          sensor.status = '警告'
        } else {
          sensor.status = '正常'
        }
        
        // 更新趋势
        sensor.trend = parseFloat((Math.random() - 0.5) * 3).toFixed(2)
      })
      
      // 更新生物特征
      monitoringData.biological.forEach(sensor => {
        const variation = (Math.random() - 0.5) * (sensor.normalRange[1] - sensor.normalRange[0]) * 0.08
        sensor.value = parseFloat((sensor.value + variation).toFixed(2))
        
        // 更新状态
        if (sensor.value < sensor.normalRange[0] || sensor.value > sensor.normalRange[1]) {
          sensor.status = '异常'
        } else if (sensor.value < sensor.normalRange[0] * 1.08 && sensor.value > sensor.normalRange[1] * 0.92) {
          sensor.status = '警告'
        } else {
          sensor.status = '正常'
        }
        
        // 更新趋势
        sensor.trend = parseFloat((Math.random() - 0.5) * 2.5).toFixed(2)
      })
      
      // 更新水质指标
      monitoringData.water.forEach(sensor => {
        const variation = (Math.random() - 0.5) * (sensor.normalRange[1] - sensor.normalRange[0]) * 0.05
        sensor.value = parseFloat((sensor.value + variation).toFixed(2))
        
        // 更新状态
        if (sensor.value < sensor.normalRange[0] || sensor.value > sensor.normalRange[1]) {
          sensor.status = '异常'
        } else if (sensor.value < sensor.normalRange[0] * 1.05 && sensor.value > sensor.normalRange[1] * 0.95) {
          sensor.status = '警告'
        } else {
          sensor.status = '正常'
        }
        
        // 更新趋势
        sensor.trend = parseFloat((Math.random() - 0.5) * 2).toFixed(2)
      })
      
      resolve(true)
    }, 500)
  })
}

// 计算风险等级
const calculateRiskLevel = () => {
  let totalScore = 0
  let sensorCount = 0
  
  // 计算环境风险得分
  monitoringData.environment.forEach(sensor => {
    let score = 0
    const ratio = (sensor.value - sensor.normalRange[0]) / (sensor.normalRange[1] - sensor.normalRange[0])
    if (ratio < 0) {
      score = Math.max(0, 100 + ratio * 100)
    } else if (ratio > 1) {
      score = Math.max(0, 100 - (ratio - 1) * 100)
    } else {
      score = 100
    }
    totalScore += score
    sensorCount++
  })
  
  // 计算生物特征风险得分
  monitoringData.biological.forEach(sensor => {
    let score = 0
    const ratio = (sensor.value - sensor.normalRange[0]) / (sensor.normalRange[1] - sensor.normalRange[0])
    if (ratio < 0) {
      score = Math.max(0, 100 + ratio * 100)
    } else if (ratio > 1) {
      score = Math.max(0, 100 - (ratio - 1) * 100)
    } else {
      score = 100
    }
    totalScore += score
    sensorCount++
  })
  
  // 计算水质风险得分
  monitoringData.water.forEach(sensor => {
    let score = 0
    const ratio = (sensor.value - sensor.normalRange[0]) / (sensor.normalRange[1] - sensor.normalRange[0])
    if (ratio < 0) {
      score = Math.max(0, 100 + ratio * 100)
    } else if (ratio > 1) {
      score = Math.max(0, 100 - (ratio - 1) * 100)
    } else {
      score = 100
    }
    totalScore += score
    sensorCount++
  })
  
  const averageScore = totalScore / sensorCount
  
  // 更新风险等级
  if (averageScore < 60) {
    currentRiskLevel.level = 3
    currentRiskLevel.name = '高风险'
    currentRiskLevel.type = 'danger'
  } else if (averageScore < 80) {
    currentRiskLevel.level = 2
    currentRiskLevel.name = '中等风险'
    currentRiskLevel.type = 'warning'
  } else {
    currentRiskLevel.level = 1
    currentRiskLevel.name = '低风险'
    currentRiskLevel.type = 'success'
  }
  
  return averageScore
}

// 检查预警
const checkWarning = () => {
  let newWarnings = 0
  
  // 检查环境参数预警
  monitoringData.environment.forEach(sensor => {
    const riskScore = 100 - Math.abs((sensor.value - (sensor.normalRange[0] + sensor.normalRange[1]) / 2) / ((sensor.normalRange[1] - sensor.normalRange[0]) / 2) * 100)
    
    if (riskScore < warningThresholds.environment[0]) {
      createWarning('环境参数异常', sensor.name + '严重超标', '环境异常', 1, sensor.id)
      newWarnings++
    } else if (riskScore < warningThresholds.environment[1]) {
      createWarning('环境参数预警', sensor.name + '接近阈值', '环境异常', 2, sensor.id)
      newWarnings++
    }
  })
  
  // 检查生物特征预警
  monitoringData.biological.forEach(sensor => {
    const riskScore = 100 - Math.abs((sensor.value - (sensor.normalRange[0] + sensor.normalRange[1]) / 2) / ((sensor.normalRange[1] - sensor.normalRange[0]) / 2) * 100)
    
    if (riskScore < warningThresholds.biological[0]) {
      createWarning('生物特征异常', sensor.name + '严重异常', '生物异常', 1, sensor.id)
      newWarnings++
    } else if (riskScore < warningThresholds.biological[1]) {
      createWarning('生物特征预警', sensor.name + '接近阈值', '生物异常', 2, sensor.id)
      newWarnings++
    }
  })
  
  // 检查水质指标预警
  monitoringData.water.forEach(sensor => {
    const riskScore = 100 - Math.abs((sensor.value - (sensor.normalRange[0] + sensor.normalRange[1]) / 2) / ((sensor.normalRange[1] - sensor.normalRange[0]) / 2) * 100)
    
    if (riskScore < warningThresholds.water[0]) {
      createWarning('水质指标异常', sensor.name + '严重超标', '水质异常', 1, sensor.id)
      newWarnings++
    } else if (riskScore < warningThresholds.water[1]) {
      createWarning('水质指标预警', sensor.name + '接近阈值', '水质异常', 2, sensor.id)
      newWarnings++
    }
  })
  
  // 更新预警统计
  warningStats.level1 = historyWarnings.filter(w => w.level === 1 && !w.read).length
  warningStats.level2 = historyWarnings.filter(w => w.level === 2 && !w.read).length
  warningStats.level3 = historyWarnings.filter(w => w.level === 3 && !w.read).length
  
  return newWarnings
}

// 创建预警
const createWarning = (title, content, type, level, area) => {
  const warning = {
    id: Date.now(),
    title,
    content,
    type,
    level,
    time: new Date().toLocaleString(),
    area,
    read: false,
    status: '未处理',
    recommendations: [
      '立即检查相关设备运行状态',
      '采样送检确认具体问题',
      '采取相应的防控措施',
      '持续监测数据变化趋势'
    ]
  }
  
  historyWarnings.unshift(warning)
  
  // 发送通知
  sendNotification(warning)
}

// 发送通知
const sendNotification = (warning) => {
  // 系统内通知
  if (notificationSettings.system && notificationSettings.levels.includes(warning.level.toString())) {
    ElNotification({
      title: warning.title,
      message: warning.content,
      type: getWarningType(warning.level),
      duration: 5000
    })
  }
  
  // 短信通知模拟
  if (notificationSettings.sms && notificationSettings.levels.includes(warning.level.toString())) {
    console.log(`发送短信通知到 ${notificationSettings.contact}: ${warning.title} - ${warning.content}`)
  }
  
  // 邮件通知模拟
  if (notificationSettings.email && notificationSettings.levels.includes(warning.level.toString())) {
    console.log(`发送邮件通知到 ${notificationSettings.contact}: ${warning.title} - ${warning.content}`)
  }
}

// 初始化图表
const initChart = () => {
  if (chartRef.value) {
    chartInstance.value = echarts.init(chartRef.value)
    updateChart()
  }
}

// 更新图表数据
const updateChartData = () => {
  const now = new Date()
  const dataPoints = chartTimeRange.value === '24h' ? 24 : chartTimeRange.value === '7d' ? 7 : 30
  
  chartData.time = []
  chartData.environmentRisk = []
  chartData.biologicalRisk = []
  chartData.waterRisk = []
  chartData.overallRisk = []
  
  for (let i = dataPoints - 1; i >= 0; i--) {
    const time = new Date(now.getTime() - i * (chartTimeRange.value === '24h' ? 3600000 : chartTimeRange.value === '7d' ? 86400000 : 86400000))
    chartData.time.push(chartTimeRange.value === '24h' ? time.getHours() + ':00' : time.toLocaleDateString())
    
    // 生成模拟数据
    chartData.environmentRisk.push(Math.floor(Math.random() * 40) + 60)
    chartData.biologicalRisk.push(Math.floor(Math.random() * 30) + 70)
    chartData.waterRisk.push(Math.floor(Math.random() * 35) + 65)
    chartData.overallRisk.push(Math.floor((chartData.environmentRisk[i] + chartData.biologicalRisk[i] + chartData.waterRisk[i]) / 3))
  }
}

// 更新图表
const updateChart = () => {
  updateChartData()
  
  const option = {
    tooltip: {
      trigger: 'axis',
      formatter: function(params) {
        let result = params[0].name + '<br/>'
        params.forEach(param => {
          result += param.marker + param.seriesName + ': ' + param.value + '%<br/>'
        })
        return result
      }
    },
    legend: {
      data: ['环境风险', '生物风险', '水质风险', '综合风险'],
      bottom: 0
    },
    grid: {
      left: '3%',
      right: '4%',
      bottom: '10%',
      containLabel: true
    },
    xAxis: {
      type: 'category',
      boundaryGap: false,
      data: chartData.time
    },
    yAxis: {
      type: 'value',
      min: 0,
      max: 100,
      axisLabel: {
        formatter: '{value}%'
      }
    },
    series: [
      {
        name: '环境风险',
        type: 'line',
        data: chartData.environmentRisk,
        smooth: true,
        lineStyle: {
          color: '#3498db'
        }
      },
      {
        name: '生物风险',
        type: 'line',
        data: chartData.biologicalRisk,
        smooth: true,
        lineStyle: {
          color: '#e74c3c'
        }
      },
      {
        name: '水质风险',
        type: 'line',
        data: chartData.waterRisk,
        smooth: true,
        lineStyle: {
          color: '#2ecc71'
        }
      },
      {
        name: '综合风险',
        type: 'line',
        data: chartData.overallRisk,
        smooth: true,
        lineStyle: {
          color: '#f39c12',
          width: 3
        },
        areaStyle: {
          color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
            { offset: 0, color: 'rgba(243, 156, 18, 0.3)' },
            { offset: 1, color: 'rgba(243, 156, 18, 0.05)' }
          ])
        }
      }
    ]
  }
  
  chartInstance.value.setOption(option)
}

// 辅助方法
const getSensorStatusType = (status) => {
  const statusMap = {
    '正常': 'success',
    '警告': 'warning',
    '异常': 'danger'
  }
  return statusMap[status] || 'info'
}

const getSensorPercentage = (sensor) => {
  const range = sensor.normalRange[1] - sensor.normalRange[0]
  const relativeValue = sensor.value - sensor.normalRange[0]
  return Math.min(100, Math.max(0, (relativeValue / range) * 100))
}

const getSensorProgressColor = (sensor) => {
  if (sensor.status === '正常') return '#67C23A'
  if (sensor.status === '警告') return '#E6A23C'
  return '#F56C6C'
}

const getSensorProgressStatus = (sensor) => {
  if (sensor.status === '异常') return 'exception'
  return ''
}

const getWarningType = (level) => {
  const typeMap = {
    1: 'danger',
    2: 'warning',
    3: 'success'
  }
  return typeMap[level] || 'info'
}

const getWarningLevelName = (level) => {
  const nameMap = {
    1: '一级预警',
    2: '二级预警',
    3: '三级预警'
  }
  return nameMap[level] || '未知级别'
}

const updateLastUpdateTime = () => {
  lastUpdateTime.value = new Date().toLocaleString()
}

const refreshData = async () => {
  loading.value = true
  try {
    await fetchSensorData()
    calculateRiskLevel()
    checkWarning()
    updateChart()
    updateLastUpdateTime()
    ElMessage.success('数据刷新成功')
  } catch (error) {
    ElMessage.error('数据刷新失败: ' + error.message)
  } finally {
    loading.value = false
  }
}

const markAllAsRead = () => {
  recentWarnings.forEach(warning => {
    warning.read = true
  })
  ElMessage.success('全部标记为已读')
}

const viewWarningDetail = (warning) => {
  selectedWarning.value = warning
  warning.read = true
  showWarningDetail.value = true
}

const markAsHandled = (warning) => {
  warning.status = '已处理'
  ElMessage.success('预警已标记为处理完成')
}

const saveThresholds = () => {
  showThresholdDialog.value = false
  ElMessage.success('预警阈值设置已保存')
  checkWarning() // 应用新阈值检查预警
}

const saveNotificationSettings = () => {
  showNotificationSettings.value = false
  ElMessage.success('通知设置已保存')
}

const exportWarningDetail = () => {
  ElMessage.success('预警报告导出功能开发中...')
}

const switchTab = () => {
  // 切换标签时的处理
}

const handleSizeChange = (size) => {
  pageSize.value = size
  currentPage.value = 1
}

const handleCurrentChange = (page) => {
  currentPage.value = page
}

// 窗口大小变化时调整图表
const handleResize = () => {
  chartInstance.value?.resize()
}

// 组件挂载时初始化
onMounted(() => {
  initChart()
  refreshData()
  
  // 设置定时刷新
  const timer = setInterval(() => {
    refreshData()
  }, 30000) // 每30秒刷新一次
  
  // 监听窗口大小变化
  window.addEventListener('resize', handleResize)
  
  // 清理函数
  onUnmounted(() => {
    clearInterval(timer)
    window.removeEventListener('resize', handleResize)
    chartInstance.value?.dispose()
  })
})
</script>

<style scoped>
.disease-warning-container {
  padding: 20px;
  min-height: 100vh;
  background-color: #f5f7fa;
}

.page-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
}

.header-actions {
  display: flex;
  gap: 10px;
}

.overview-section {
  margin-bottom: 20px;
}

.overview-content {
  display: flex;
  justify-content: space-between;
  align-items: center;
  flex-wrap: wrap;
  gap: 20px;
}

.risk-level {
  display: flex;
  align-items: center;
  gap: 20px;
}

.risk-tag {
  font-size: 20px;
  padding: 10px 20px;
}

.warning-stats {
  display: flex;
  gap: 40px;
}

.monitoring-section {
  margin-bottom: 20px;
}

.sensor-grid {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(280px, 1fr));
  gap: 20px;
}

.sensor-card {
  height: 100%;
}

.sensor-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 15px;
}

.sensor-name {
  font-weight: bold;
  font-size: 16px;
}

.sensor-value {
  margin-bottom: 15px;
}

.value-info {
  display: flex;
  justify-content: space-between;
  margin-top: 10px;
  font-size: 14px;
}

.current-value {
  font-size: 18px;
  font-weight: bold;
}

.normal-range {
  color: #666;
}

.sensor-trend {
  display: flex;
  align-items: center;
  gap: 5px;
  color: #666;
  font-size: 14px;
}

.chart-section {
  margin-bottom: 20px;
}

.chart {
  height: 400px;
  width: 100%;
}

.warning-section {
  margin-bottom: 20px;
}

.warning-list {
  max-height: 400px;
  overflow-y: auto;
}

.warning-item {
  padding: 15px;
  border-radius: 8px;
  background-color: #f9f9f9;
  margin-bottom: 10px;
}

.warning-item.unread {
  background-color: #ecf5ff;
  border-left: 4px solid #409eff;
}

.warning-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 10px;
}

.warning-title {
  font-weight: bold;
  font-size: 16px;
}

.warning-actions {
  display: flex;
  justify-content: flex-end;
  gap: 10px;
  margin-top: 10px;
}

.history-section {
  margin-bottom: 20px;
}

.pagination {
  display: flex;
  justify-content: flex-end;
  margin-top: 20px;
}

.threshold-values {
  display: flex;
  justify-content: space-between;
  margin-top: 10px;
  font-size: 14px;
  color: #666;
}

.warning-detail {
  line-height: 1.8;
}

.detail-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
}

.detail-info {
  margin-bottom: 20px;
  padding: 15px;
  background-color: #f9f9f9;
  border-radius: 8px;
}

.detail-content,
.detail-recommendation {
  margin-bottom: 20px;
}

.detail-recommendation ul {
  padding-left: 20px;
}

.update-time {
  color: #666;
  font-size: 14px;
}
</style>
