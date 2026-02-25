<template>
  <div class="farmer-dashboard">
    <div class="dashboard-header">
      <div class="header-left">
        <div class="user-greeting">
          <span class="greeting-text">早上好，陈志强</span>
          <span class="greeting-sub">恒兴南沙基地 · 今日养殖概况</span>
        </div>
      </div>
      <div class="header-right">
        <div class="voice-btn" @click="startVoiceInput">
          <span class="voice-icon">🎤</span>
          <span class="voice-text">语音助手</span>
        </div>
        <div class="notification-btn" @click="showNotifications">
          <span class="bell-icon">🔔</span>
          <span class="badge" v-if="unreadCount > 0">{{ unreadCount }}</span>
        </div>
      </div>
    </div>

    <div class="core-stats">
      <div class="stat-card water-quality">
        <div class="stat-icon">💧</div>
        <div class="stat-info">
          <div class="stat-value">优</div>
          <div class="stat-label">水质状态</div>
        </div>
        <div class="stat-trend good">稳定</div>
      </div>
      <div class="stat-card temperature">
        <div class="stat-icon">🌡️</div>
        <div class="stat-info">
          <div class="stat-value">22.5°C</div>
          <div class="stat-label">水温</div>
        </div>
        <div class="stat-trend normal">适宜</div>
      </div>
      <div class="stat-card oxygen">
        <div class="stat-icon">💨</div>
        <div class="stat-info">
          <div class="stat-value">6.8</div>
          <div class="stat-label">溶氧(mg/L)</div>
        </div>
        <div class="stat-trend good">正常</div>
      </div>
      <div class="stat-card alerts">
        <div class="stat-icon">⚠️</div>
        <div class="stat-info">
          <div class="stat-value">{{ alertCount }}</div>
          <div class="stat-label">预警消息</div>
        </div>
        <div class="stat-trend warning">待处理</div>
      </div>
    </div>

    <div class="main-content">
      <div class="left-section">
        <div class="device-control-panel">
          <div class="panel-header">
            <h3>设备远程控制</h3>
            <div class="panel-status">
              <span class="online-count">{{ onlineDevices }}/{{ totalDevices }} 在线</span>
            </div>
          </div>
          
          <div class="device-grid">
            <div class="device-card" v-for="device in devices" :key="device.id" :class="{ 'device-offline': !device.online }">
              <div class="device-header">
                <span class="device-icon">{{ device.icon }}</span>
                <span class="device-name">{{ device.name }}</span>
                <span class="device-status" :class="device.status">{{ device.statusText }}</span>
              </div>
              <div class="device-info">
                <div class="info-row">
                  <span class="info-label">位置:</span>
                  <span class="info-value">{{ device.location }}</span>
                </div>
                <div class="info-row" v-if="device.power">
                  <span class="info-label">功率:</span>
                  <span class="info-value">{{ device.power }}W</span>
                </div>
                <div class="info-row" v-if="device.runningTime">
                  <span class="info-label">运行:</span>
                  <span class="info-value">{{ device.runningTime }}</span>
                </div>
              </div>
              <div class="device-control">
                <div class="control-btn large" 
                     :class="{ 'active': device.running }" 
                     @click="toggleDevice(device)">
                  <span class="btn-icon">{{ device.running ? '⏸️' : '▶️' }}</span>
                  <span class="btn-text">{{ device.running ? '停止' : '启动' }}</span>
                </div>
                <div class="control-btn small" @click="showDeviceTimer(device)">
                  <span class="btn-icon">⏰</span>
                  <span class="btn-text">定时</span>
                </div>
                <div class="control-btn small" @click="showDeviceDetail(device)">
                  <span class="btn-icon">📊</span>
                  <span class="btn-text">详情</span>
                </div>
              </div>
            </div>
          </div>
        </div>

        <div class="ai-suggestion-panel">
          <div class="panel-header">
            <h3>🤖 AI智能建议</h3>
            <div class="refresh-btn" @click="refreshAISuggestion">🔄</div>
          </div>
          <div class="suggestion-content">
            <div class="suggestion-item" v-for="(suggestion, index) in aiSuggestions" :key="index">
              <div class="suggestion-icon">{{ suggestion.icon }}</div>
              <div class="suggestion-text">
                <div class="suggestion-title">{{ suggestion.title }}</div>
                <div class="suggestion-desc">{{ suggestion.content }}</div>
              </div>
              <div class="suggestion-action" @click="executeSuggestion(suggestion)">
                <span>{{ suggestion.actionText }}</span>
              </div>
            </div>
          </div>
        </div>

        <div class="disease-detection-panel">
          <div class="panel-header">
            <h3>🔬 病害识别</h3>
          </div>
          <div class="detection-content">
            <div class="upload-area" @click="uploadDiseaseImage">
              <div class="upload-icon">📷</div>
              <div class="upload-text">拍照识别病害</div>
              <div class="upload-hint">支持鱼体、水体照片</div>
            </div>
            <div class="recent-detections" v-if="recentDetections.length > 0">
              <div class="detection-item" v-for="detection in recentDetections" :key="detection.id">
                <div class="detection-image">
                  <img :src="detection.image" alt="病害图片" />
                </div>
                <div class="detection-info">
                  <div class="disease-name">{{ detection.diseaseName }}</div>
                  <div class="detection-time">{{ detection.time }}</div>
                </div>
                <div class="detection-status" :class="detection.severity">
                  {{ detection.severityText }}
                </div>
              </div>
            </div>
          </div>
        </div>
      </div>

      <div class="right-section">
        <div class="quick-tasks-panel">
          <div class="panel-header">
            <h3>📋 今日任务</h3>
            <div class="task-count">{{ completedTasks }}/{{ totalTasks }}</div>
          </div>
          <div class="task-list">
            <div class="task-item" v-for="task in todayTasks" :key="task.id" 
                 :class="{ 'completed': task.completed }">
              <div class="task-checkbox" @click="toggleTask(task)">
                <span class="checkbox-icon">{{ task.completed ? '✅' : '⬜' }}</span>
              </div>
              <div class="task-content">
                <div class="task-title">{{ task.title }}</div>
                <div class="task-meta">
                  <span class="task-time">{{ task.time }}</span>
                  <span class="task-priority" :class="task.priority">{{ task.priorityText }}</span>
                </div>
              </div>
              <div class="task-quick-action" @click="executeTask(task)" v-if="!task.completed">
                <span>{{ task.actionText }}</span>
              </div>
            </div>
          </div>
          <div class="add-task-btn" @click="showAddTask">
            <span class="add-icon">➕</span>
            <span class="add-text">添加新任务</span>
          </div>
        </div>

        <div class="feeding-schedule-panel">
          <div class="panel-header">
            <h3>🍽️ 投喂计划</h3>
            <div class="next-feeding">下次: {{ nextFeedingTime }}</div>
          </div>
          <div class="feeding-timeline">
            <div class="feeding-item" v-for="feeding in feedingSchedule" :key="feeding.id"
                 :class="{ 'current': feeding.current, 'done': feeding.completed }">
              <div class="feeding-time">{{ feeding.time }}</div>
              <div class="feeding-info">
                <div class="feeding-amount">{{ feeding.amount }}kg</div>
                <div class="feeding-type">{{ feeding.feedType }}</div>
              </div>
              <div class="feeding-status">
                <span v-if="feeding.completed">✅ 已完成</span>
                <span v-else-if="feeding.current">🔴 进行中</span>
                <span v-else>⏳ 待执行</span>
              </div>
            </div>
          </div>
          <div class="feeding-summary">
            <div class="summary-item">
              <span class="summary-label">今日总量</span>
              <span class="summary-value">{{ totalFeedToday }}kg</span>
            </div>
            <div class="summary-item">
              <span class="summary-label">完成进度</span>
              <span class="summary-value">{{ feedingProgress }}%</span>
            </div>
          </div>
        </div>

        <div class="subsidy-panel">
          <div class="panel-header">
            <h3>💰 补贴申请</h3>
          </div>
          <div class="subsidy-status">
            <div class="current-subsidy" v-if="currentSubsidy">
              <div class="subsidy-name">{{ currentSubsidy.name }}</div>
              <div class="subsidy-amount">¥{{ currentSubsidy.amount }}</div>
              <div class="subsidy-progress">
                <div class="progress-bar">
                  <div class="progress-fill" :style="{ width: currentSubsidy.progress + '%' }"></div>
                </div>
                <div class="progress-text">{{ currentSubsidy.progressText }}</div>
              </div>
            </div>
          </div>
          <div class="available-subsidies">
            <div class="subsidy-item" v-for="subsidy in availableSubsidies" :key="subsidy.id">
              <div class="subsidy-info">
                <div class="subsidy-title">{{ subsidy.title }}</div>
                <div class="subsidy-desc">{{ subsidy.description }}</div>
                <div class="subsidy-deadline">截止: {{ subsidy.deadline }}</div>
              </div>
              <div class="subsidy-action">
                <div class="apply-btn" @click="applySubsidy(subsidy)">
                  <span>一键申请</span>
                </div>
              </div>
            </div>
          </div>
        </div>
      </div>
    </div>

    <div class="voice-modal" v-if="showVoiceModal" @click.self="closeVoiceModal">
      <div class="voice-content">
        <div class="voice-animation">
          <div class="wave"></div>
          <div class="wave"></div>
          <div class="wave"></div>
        </div>
        <div class="voice-text">{{ voiceText }}</div>
        <div class="voice-hint">请说出您的指令，如"开启1号增氧机"</div>
        <div class="voice-examples">
          <div class="example-item">"开启增氧机"</div>
          <div class="example-item">"查看水质"</div>
          <div class="example-item">"添加投喂任务"</div>
        </div>
      </div>
    </div>

    <div class="timer-modal" v-if="showTimerModal" @click.self="closeTimerModal">
      <div class="timer-content">
        <div class="timer-header">
          <h3>定时设置 - {{ selectedDevice?.name }}</h3>
        </div>
        <div class="timer-form">
          <div class="form-row">
            <label>启动时间</label>
            <input type="time" v-model="timerSettings.startTime" />
          </div>
          <div class="form-row">
            <label>运行时长</label>
            <select v-model="timerSettings.duration">
              <option value="30">30分钟</option>
              <option value="60">1小时</option>
              <option value="120">2小时</option>
              <option value="180">3小时</option>
            </select>
          </div>
          <div class="form-row">
            <label>重复</label>
            <div class="repeat-options">
              <span v-for="day in weekDays" :key="day.value" 
                    class="day-btn" 
                    :class="{ 'active': timerSettings.repeatDays.includes(day.value) }"
                    @click="toggleRepeatDay(day.value)">
                {{ day.label }}
              </span>
            </div>
          </div>
        </div>
        <div class="timer-actions">
          <div class="cancel-btn" @click="closeTimerModal">取消</div>
          <div class="confirm-btn" @click="saveTimer">保存</div>
        </div>
      </div>
    </div>

    <div class="disease-result-modal" v-if="showDiseaseResult" @click.self="closeDiseaseResult">
      <div class="disease-result-content">
        <div class="result-header">
          <h3>病害识别结果</h3>
        </div>
        <div class="result-body">
          <div class="disease-image-preview">
            <img :src="diseaseResult.image" alt="病害图片" />
          </div>
          <div class="disease-info">
            <div class="disease-name">{{ diseaseResult.name }}</div>
            <div class="confidence">置信度: {{ diseaseResult.confidence }}%</div>
            <div class="severity" :class="diseaseResult.severity">
              严重程度: {{ diseaseResult.severityText }}
            </div>
          </div>
          <div class="treatment-plan">
            <h4>防治建议</h4>
            <div class="treatment-steps">
              <div class="step" v-for="(step, index) in diseaseResult.treatmentSteps" :key="index">
                <span class="step-num">{{ index + 1 }}</span>
                <span class="step-text">{{ step }}</span>
              </div>
            </div>
          </div>
          <div class="recommended-medicine" v-if="diseaseResult.medicines.length > 0">
            <h4>推荐用药</h4>
            <div class="medicine-list">
              <div class="medicine-item" v-for="med in diseaseResult.medicines" :key="med.name">
                <span class="med-name">{{ med.name }}</span>
                <span class="med-dosage">{{ med.dosage }}</span>
              </div>
            </div>
          </div>
        </div>
        <div class="result-actions">
          <div class="action-btn" @click="consultExpert">咨询专家</div>
          <div class="action-btn primary" @click="closeDiseaseResult">我知道了</div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted, onUnmounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'

const unreadCount = ref(3)
const alertCount = ref(2)
const onlineDevices = ref(4)
const totalDevices = ref(5)
const showVoiceModal = ref(false)
const showTimerModal = ref(false)
const showDiseaseResult = ref(false)
const voiceText = ref('正在聆听...')
const selectedDevice = ref(null)

const devices = reactive([
  {
    id: 1,
    name: '1号增氧机',
    icon: '💨',
    location: '恒兴南沙基地-生鱼养殖区1号塘',
    power: 750,
    running: true,
    online: true,
    status: 'running',
    statusText: '运行中',
    runningTime: '2小时15分'
  },
  {
    id: 2,
    name: '2号增氧机',
    icon: '💨',
    location: '恒兴南沙基地-生鱼养殖区2号塘',
    power: 750,
    running: false,
    online: true,
    status: 'standby',
    statusText: '待机',
    runningTime: ''
  },
  {
    id: 3,
    name: '自动投饵机',
    icon: '🍽️',
    location: '恒兴南沙基地-罗虾养殖区',
    power: 200,
    running: false,
    online: true,
    status: 'standby',
    statusText: '待机',
    runningTime: ''
  },
  {
    id: 4,
    name: '水泵',
    icon: '💧',
    location: '恒兴南沙基地-进水口',
    power: 1500,
    running: true,
    online: true,
    status: 'running',
    statusText: '运行中',
    runningTime: '5小时30分'
  },
  {
    id: 5,
    name: '备用增氧机',
    icon: '💨',
    location: '恒兴南沙基地-备用',
    power: 500,
    running: false,
    online: false,
    status: 'offline',
    statusText: '离线',
    runningTime: ''
  }
])

const aiSuggestions = reactive([
  {
    icon: '🌡️',
    title: '水温适宜',
    content: '当前水温29.5°C，适宜生鱼和罗虾生长，建议投喂量增加10%',
    actionText: '调整投喂',
    action: 'adjustFeeding'
  },
  {
    icon: '💨',
    title: '溶氧预警',
    content: '预测今晚溶氧可能下降至5.0mg/L，建议20:00开启增氧机',
    actionText: '设置定时',
    action: 'setTimer'
  },
  {
    icon: '🔬',
    title: '病害预防',
    content: '夏季高温期，建议添加免疫增强剂预防细菌性疾病',
    actionText: '查看方案',
    action: 'viewPlan'
  }
])

const recentDetections = reactive([
  {
    id: 1,
    image: '/static/disease1.jpg',
    diseaseName: '细菌性烂鳃病',
    time: '2天前',
    severity: 'medium',
    severityText: '中度'
  }
])

const todayTasks = reactive([
  {
    id: 1,
    title: '上午投喂',
    time: '08:00',
    priority: 'high',
    priorityText: '重要',
    completed: true,
    actionText: '去投喂'
  },
  {
    id: 2,
    title: '水质检测',
    time: '10:00',
    priority: 'medium',
    priorityText: '普通',
    completed: false,
    actionText: '去检测'
  },
  {
    id: 3,
    title: '设备巡检',
    time: '14:00',
    priority: 'medium',
    priorityText: '普通',
    completed: false,
    actionText: '去巡检'
  },
  {
    id: 4,
    title: '下午投喂',
    time: '16:00',
    priority: 'high',
    priorityText: '重要',
    completed: false,
    actionText: '去投喂'
  }
])

const completedTasks = computed(() => todayTasks.filter(t => t.completed).length)
const totalTasks = computed(() => todayTasks.length)

const feedingSchedule = reactive([
  { id: 1, time: '08:00', amount: 15, feedType: '生鱼配合饲料', completed: true, current: false },
  { id: 2, time: '12:00', amount: 10, feedType: '罗虾配合饲料', completed: false, current: true },
  { id: 3, time: '16:00', amount: 15, feedType: '生鱼配合饲料', completed: false, current: false },
  { id: 4, time: '20:00', amount: 8, feedType: '夜食饲料', completed: false, current: false }
])

const nextFeedingTime = computed(() => {
  const next = feedingSchedule.find(f => !f.completed)
  return next ? next.time : '--:--'
})

const totalFeedToday = computed(() => {
  return feedingSchedule.reduce((sum, f) => sum + f.amount, 0)
})

const feedingProgress = computed(() => {
  const completed = feedingSchedule.filter(f => f.completed).length
  return Math.round((completed / feedingSchedule.length) * 100)
})

const currentSubsidy = ref({
  name: '生态养殖补贴',
  amount: 15000,
  progress: 60,
  progressText: '审核中 - 预计3个工作日内完成'
})

const availableSubsidies = reactive([
  {
    id: 1,
    title: '智能化养殖设备补贴',
    description: '智能投饵机、水质监测设备购置补贴',
    amount: 20000,
    deadline: '2025-09-30'
  },
  {
    id: 2,
    title: '环保设施建设补贴',
    description: '养殖尾水处理设施建设补贴',
    amount: 30000,
    deadline: '2025-12-31'
  }
])

const timerSettings = reactive({
  startTime: '08:00',
  duration: '60',
  repeatDays: []
})

const weekDays = [
  { label: '日', value: 0 },
  { label: '一', value: 1 },
  { label: '二', value: 2 },
  { label: '三', value: 3 },
  { label: '四', value: 4 },
  { label: '五', value: 5 },
  { label: '六', value: 6 }
]

const diseaseResult = reactive({
  image: '',
  name: '',
  confidence: 0,
  severity: '',
  severityText: '',
  treatmentSteps: [],
  medicines: []
})

const toggleDevice = (device) => {
  if (!device.online) {
    ElMessage.warning('设备离线，无法操作')
    return
  }
  device.running = !device.running
  device.status = device.running ? 'running' : 'standby'
  device.statusText = device.running ? '运行中' : '待机'
  ElMessage.success(`${device.name}已${device.running ? '启动' : '停止'}`)
}

const showDeviceTimer = (device) => {
  if (!device.online) {
    ElMessage.warning('设备离线，无法设置定时')
    return
  }
  selectedDevice.value = device
  showTimerModal.value = true
}

const showDeviceDetail = (device) => {
  ElMessage.info(`查看${device.name}详情`)
}

const closeTimerModal = () => {
  showTimerModal.value = false
  selectedDevice.value = null
}

const toggleRepeatDay = (day) => {
  const index = timerSettings.repeatDays.indexOf(day)
  if (index > -1) {
    timerSettings.repeatDays.splice(index, 1)
  } else {
    timerSettings.repeatDays.push(day)
  }
}

const saveTimer = () => {
  ElMessage.success('定时任务设置成功')
  closeTimerModal()
}

const refreshAISuggestion = () => {
  ElMessage.success('AI建议已更新')
}

const executeSuggestion = (suggestion) => {
  if (suggestion.action === 'adjustFeeding') {
    ElMessage.success('投喂计划已调整')
  } else if (suggestion.action === 'setTimer') {
    const device = devices.find(d => d.name.includes('增氧机'))
    if (device) {
      showDeviceTimer(device)
    }
  } else if (suggestion.action === 'viewPlan') {
    ElMessage.info('查看病害预防方案')
  }
}

const uploadDiseaseImage = () => {
  const input = document.createElement('input')
  input.type = 'file'
  input.accept = 'image/*'
  input.onchange = (e) => {
    const file = e.target.files[0]
    if (file) {
      simulateDiseaseDetection(file)
    }
  }
  input.click()
}

const simulateDiseaseDetection = (file) => {
  ElMessage.info('正在识别病害...')
  setTimeout(() => {
    diseaseResult.image = URL.createObjectURL(file)
    diseaseResult.name = '细菌性烂鳃病'
    diseaseResult.confidence = 92
    diseaseResult.severity = 'medium'
    diseaseResult.severityText = '中度感染'
    diseaseResult.treatmentSteps = [
      '立即隔离病鱼，防止传染扩散',
      '使用聚维酮碘进行药浴处理',
      '改善水质，增加溶氧量',
      '投喂药饵，连续5-7天'
    ]
    diseaseResult.medicines = [
      { name: '聚维酮碘', dosage: '0.5ppm药浴' },
      { name: '恩诺沙星', dosage: '10mg/kg饲料' }
    ]
    showDiseaseResult.value = true
  }, 2000)
}

const closeDiseaseResult = () => {
  showDiseaseResult.value = false
}

const consultExpert = () => {
  ElMessage.info('正在连接专家...')
  closeDiseaseResult()
}

const toggleTask = (task) => {
  task.completed = !task.completed
  if (task.completed) {
    ElMessage.success(`任务"${task.title}"已完成`)
  }
}

const executeTask = (task) => {
  ElMessage.info(`执行任务: ${task.title}`)
}

const showAddTask = () => {
  ElMessageBox.prompt('请输入任务名称', '添加新任务', {
    confirmButtonText: '确定',
    cancelButtonText: '取消'
  }).then(({ value }) => {
    if (value) {
      todayTasks.push({
        id: Date.now(),
        title: value,
        time: '待安排',
        priority: 'medium',
        priorityText: '普通',
        completed: false,
        actionText: '执行'
      })
      ElMessage.success('任务添加成功')
    }
  })
}

const applySubsidy = (subsidy) => {
  ElMessageBox.confirm(
    `确认申请"${subsidy.title}"？系统将自动提取您的养殖数据完成申请。`,
    '补贴申请确认',
    {
      confirmButtonText: '确认申请',
      cancelButtonText: '取消',
      type: 'info'
    }
  ).then(() => {
    ElMessage.success('申请已提交，请等待审核')
  })
}

const startVoiceInput = () => {
  showVoiceModal.value = true
  voiceText.value = '正在聆听...'
  
  setTimeout(() => {
    voiceText.value = '识别中...'
  }, 1000)
  
  setTimeout(() => {
    voiceText.value = '"开启1号增氧机"'
  }, 2000)
  
  setTimeout(() => {
    const device = devices.find(d => d.id === 1)
    if (device && !device.running) {
      toggleDevice(device)
    }
    showVoiceModal.value = false
    ElMessage.success('语音指令执行成功')
  }, 3000)
}

const closeVoiceModal = () => {
  showVoiceModal.value = false
}

const showNotifications = () => {
  ElMessage.info('查看通知消息')
}

let dataUpdateTimer = null

onMounted(() => {
  dataUpdateTimer = setInterval(() => {
    devices.forEach(device => {
      if (device.running) {
        const currentMinutes = parseInt(device.runningTime?.split('小时')[0] || 0) * 60 + 
                              parseInt(device.runningTime?.split('小时')[1]?.replace('分', '') || 0)
        const newMinutes = currentMinutes + 1
        const hours = Math.floor(newMinutes / 60)
        const minutes = newMinutes % 60
        device.runningTime = `${hours}小时${minutes}分`
      }
    })
  }, 60000)
})

onUnmounted(() => {
  if (dataUpdateTimer) {
    clearInterval(dataUpdateTimer)
  }
})
</script>

<style scoped>
.farmer-dashboard {
  min-height: 100vh;
  background: linear-gradient(180deg, #0a1628 0%, #0d2137 100%);
  padding: 20px;
  box-sizing: border-box;
  overflow: auto;
}

.dashboard-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 20px;
  margin-bottom: 20px;
}

.user-greeting {
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.greeting-text {
  font-size: 28px;
  font-weight: 700;
  color: #fff;
}

.greeting-sub {
  font-size: 16px;
  color: #6b8cae;
}

.header-right {
  display: flex;
  gap: 16px;
}

.voice-btn {
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 12px 24px;
  background: linear-gradient(135deg, #00c3ff 0%, #0080ff 100%);
  border-radius: 30px;
  cursor: pointer;
  transition: all 0.3s;
}

.voice-btn:hover {
  transform: scale(1.05);
  box-shadow: 0 0 20px rgba(0, 195, 255, 0.5);
}

.voice-icon {
  font-size: 24px;
}

.voice-text {
  font-size: 16px;
  font-weight: 600;
  color: #fff;
}

.notification-btn {
  position: relative;
  width: 50px;
  height: 50px;
  display: flex;
  align-items: center;
  justify-content: center;
  background: rgba(0, 195, 255, 0.1);
  border: 1px solid rgba(0, 195, 255, 0.3);
  border-radius: 50%;
  cursor: pointer;
}

.bell-icon {
  font-size: 24px;
}

.badge {
  position: absolute;
  top: -5px;
  right: -5px;
  min-width: 20px;
  height: 20px;
  padding: 0 6px;
  background: #ff4d4f;
  border-radius: 10px;
  font-size: 12px;
  color: #fff;
  display: flex;
  align-items: center;
  justify-content: center;
}

.core-stats {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 16px;
  margin-bottom: 20px;
}

.stat-card {
  display: flex;
  align-items: center;
  gap: 16px;
  padding: 20px;
  background: rgba(13, 33, 55, 0.8);
  border: 1px solid rgba(0, 195, 255, 0.2);
  border-radius: 16px;
  transition: all 0.3s;
}

.stat-card:hover {
  transform: translateY(-2px);
  border-color: rgba(0, 195, 255, 0.5);
}

.stat-icon {
  font-size: 40px;
}

.stat-info {
  flex: 1;
}

.stat-value {
  font-size: 28px;
  font-weight: 700;
  color: #fff;
}

.stat-label {
  font-size: 14px;
  color: #6b8cae;
  margin-top: 4px;
}

.stat-trend {
  padding: 6px 12px;
  border-radius: 20px;
  font-size: 14px;
  font-weight: 600;
}

.stat-trend.good {
  background: rgba(0, 200, 83, 0.2);
  color: #00c853;
}

.stat-trend.normal {
  background: rgba(0, 195, 255, 0.2);
  color: #00c3ff;
}

.stat-trend.warning {
  background: rgba(255, 170, 0, 0.2);
  color: #ffaa00;
}

.main-content {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 20px;
}

.left-section,
.right-section {
  display: flex;
  flex-direction: column;
  gap: 20px;
}

.device-control-panel,
.ai-suggestion-panel,
.disease-detection-panel,
.quick-tasks-panel,
.feeding-schedule-panel,
.subsidy-panel {
  background: rgba(13, 33, 55, 0.8);
  border: 1px solid rgba(0, 195, 255, 0.2);
  border-radius: 16px;
  overflow: hidden;
}

.panel-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 16px 20px;
  border-bottom: 1px solid rgba(0, 195, 255, 0.1);
}

.panel-header h3 {
  font-size: 18px;
  font-weight: 600;
  color: #fff;
  margin: 0;
}

.panel-status {
  font-size: 14px;
  color: #00c3ff;
}

.refresh-btn {
  width: 36px;
  height: 36px;
  display: flex;
  align-items: center;
  justify-content: center;
  background: rgba(0, 195, 255, 0.1);
  border-radius: 50%;
  cursor: pointer;
  font-size: 18px;
  transition: all 0.3s;
}

.refresh-btn:hover {
  background: rgba(0, 195, 255, 0.2);
  transform: rotate(180deg);
}

.device-grid {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 16px;
  padding: 16px;
}

.device-card {
  background: rgba(10, 22, 40, 0.6);
  border: 1px solid rgba(0, 195, 255, 0.15);
  border-radius: 12px;
  padding: 16px;
  transition: all 0.3s;
}

.device-card:hover {
  border-color: rgba(0, 195, 255, 0.4);
}

.device-card.device-offline {
  opacity: 0.6;
}

.device-header {
  display: flex;
  align-items: center;
  gap: 10px;
  margin-bottom: 12px;
}

.device-icon {
  font-size: 28px;
}

.device-name {
  flex: 1;
  font-size: 16px;
  font-weight: 600;
  color: #fff;
}

.device-status {
  padding: 4px 10px;
  border-radius: 12px;
  font-size: 12px;
  font-weight: 600;
}

.device-status.running {
  background: rgba(0, 200, 83, 0.2);
  color: #00c853;
}

.device-status.standby {
  background: rgba(0, 195, 255, 0.2);
  color: #00c3ff;
}

.device-status.offline {
  background: rgba(255, 77, 79, 0.2);
  color: #ff4d4f;
}

.device-info {
  margin-bottom: 12px;
}

.info-row {
  display: flex;
  justify-content: space-between;
  font-size: 13px;
  margin-bottom: 4px;
}

.info-label {
  color: #6b8cae;
}

.info-value {
  color: #a0dfff;
}

.device-control {
  display: flex;
  gap: 8px;
}

.control-btn {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  border-radius: 10px;
  cursor: pointer;
  transition: all 0.3s;
}

.control-btn.large {
  flex: 1;
  padding: 12px;
  background: rgba(0, 195, 255, 0.1);
  border: 1px solid rgba(0, 195, 255, 0.3);
}

.control-btn.large.active {
  background: rgba(0, 200, 83, 0.2);
  border-color: rgba(0, 200, 83, 0.5);
}

.control-btn.large:hover {
  background: rgba(0, 195, 255, 0.2);
}

.control-btn.large.active:hover {
  background: rgba(0, 200, 83, 0.3);
}

.control-btn.small {
  width: 50px;
  padding: 8px;
  background: rgba(0, 195, 255, 0.05);
  border: 1px solid rgba(0, 195, 255, 0.2);
}

.control-btn.small:hover {
  background: rgba(0, 195, 255, 0.15);
}

.btn-icon {
  font-size: 18px;
}

.btn-text {
  font-size: 12px;
  color: #a0dfff;
  margin-top: 4px;
}

.suggestion-content {
  padding: 16px;
}

.suggestion-item {
  display: flex;
  align-items: flex-start;
  gap: 12px;
  padding: 12px;
  background: rgba(10, 22, 40, 0.6);
  border-radius: 10px;
  margin-bottom: 12px;
}

.suggestion-item:last-child {
  margin-bottom: 0;
}

.suggestion-icon {
  font-size: 28px;
}

.suggestion-text {
  flex: 1;
}

.suggestion-title {
  font-size: 15px;
  font-weight: 600;
  color: #fff;
  margin-bottom: 4px;
}

.suggestion-desc {
  font-size: 13px;
  color: #a0dfff;
  line-height: 1.5;
}

.suggestion-action {
  padding: 8px 16px;
  background: linear-gradient(135deg, #00c3ff 0%, #0080ff 100%);
  border-radius: 20px;
  font-size: 13px;
  font-weight: 600;
  color: #fff;
  cursor: pointer;
  transition: all 0.3s;
}

.suggestion-action:hover {
  transform: scale(1.05);
}

.detection-content {
  padding: 16px;
}

.upload-area {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 30px;
  background: rgba(0, 195, 255, 0.05);
  border: 2px dashed rgba(0, 195, 255, 0.3);
  border-radius: 12px;
  cursor: pointer;
  transition: all 0.3s;
}

.upload-area:hover {
  background: rgba(0, 195, 255, 0.1);
  border-color: rgba(0, 195, 255, 0.5);
}

.upload-icon {
  font-size: 48px;
  margin-bottom: 12px;
}

.upload-text {
  font-size: 18px;
  font-weight: 600;
  color: #fff;
  margin-bottom: 8px;
}

.upload-hint {
  font-size: 13px;
  color: #6b8cae;
}

.recent-detections {
  margin-top: 16px;
}

.detection-item {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 12px;
  background: rgba(10, 22, 40, 0.6);
  border-radius: 10px;
}

.detection-image {
  width: 60px;
  height: 60px;
  border-radius: 8px;
  overflow: hidden;
  background: #1a2a4a;
}

.detection-image img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.detection-info {
  flex: 1;
}

.disease-name {
  font-size: 14px;
  font-weight: 600;
  color: #fff;
}

.detection-time {
  font-size: 12px;
  color: #6b8cae;
  margin-top: 4px;
}

.detection-status {
  padding: 4px 10px;
  border-radius: 10px;
  font-size: 12px;
  font-weight: 600;
}

.detection-status.medium {
  background: rgba(255, 170, 0, 0.2);
  color: #ffaa00;
}

.task-count {
  font-size: 16px;
  font-weight: 600;
  color: #00c3ff;
}

.task-list {
  padding: 16px;
}

.task-item {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 14px;
  background: rgba(10, 22, 40, 0.6);
  border-radius: 10px;
  margin-bottom: 10px;
  transition: all 0.3s;
}

.task-item:last-child {
  margin-bottom: 0;
}

.task-item.completed {
  opacity: 0.6;
}

.task-item.completed .task-title {
  text-decoration: line-through;
}

.task-checkbox {
  cursor: pointer;
}

.checkbox-icon {
  font-size: 24px;
}

.task-content {
  flex: 1;
}

.task-title {
  font-size: 16px;
  font-weight: 600;
  color: #fff;
}

.task-meta {
  display: flex;
  gap: 12px;
  margin-top: 6px;
}

.task-time {
  font-size: 13px;
  color: #6b8cae;
}

.task-priority {
  padding: 2px 8px;
  border-radius: 8px;
  font-size: 12px;
}

.task-priority.high {
  background: rgba(255, 77, 79, 0.2);
  color: #ff4d4f;
}

.task-priority.medium {
  background: rgba(0, 195, 255, 0.2);
  color: #00c3ff;
}

.task-quick-action {
  padding: 8px 16px;
  background: linear-gradient(135deg, #00c3ff 0%, #0080ff 100%);
  border-radius: 20px;
  font-size: 13px;
  font-weight: 600;
  color: #fff;
  cursor: pointer;
}

.add-task-btn {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 8px;
  padding: 14px;
  margin: 0 16px 16px;
  background: rgba(0, 195, 255, 0.1);
  border: 1px dashed rgba(0, 195, 255, 0.3);
  border-radius: 10px;
  cursor: pointer;
  transition: all 0.3s;
}

.add-task-btn:hover {
  background: rgba(0, 195, 255, 0.15);
  border-color: rgba(0, 195, 255, 0.5);
}

.add-icon {
  font-size: 20px;
}

.add-text {
  font-size: 14px;
  color: #00c3ff;
}

.next-feeding {
  font-size: 14px;
  color: #00c3ff;
}

.feeding-timeline {
  padding: 16px;
}

.feeding-item {
  display: flex;
  align-items: center;
  gap: 16px;
  padding: 12px;
  background: rgba(10, 22, 40, 0.6);
  border-radius: 10px;
  margin-bottom: 10px;
}

.feeding-item.current {
  background: rgba(0, 195, 255, 0.1);
  border: 1px solid rgba(0, 195, 255, 0.3);
}

.feeding-item.done {
  opacity: 0.6;
}

.feeding-time {
  font-size: 18px;
  font-weight: 700;
  color: #fff;
  min-width: 60px;
}

.feeding-info {
  flex: 1;
}

.feeding-amount {
  font-size: 16px;
  font-weight: 600;
  color: #fff;
}

.feeding-type {
  font-size: 13px;
  color: #6b8cae;
}

.feeding-status {
  font-size: 13px;
  color: #a0dfff;
}

.feeding-summary {
  display: flex;
  justify-content: space-around;
  padding: 16px;
  border-top: 1px solid rgba(0, 195, 255, 0.1);
}

.summary-item {
  text-align: center;
}

.summary-label {
  font-size: 13px;
  color: #6b8cae;
}

.summary-value {
  font-size: 20px;
  font-weight: 700;
  color: #00c3ff;
  margin-top: 4px;
}

.current-subsidy {
  padding: 16px;
  background: rgba(0, 195, 255, 0.05);
  border-radius: 10px;
  margin: 16px;
}

.subsidy-name {
  font-size: 16px;
  font-weight: 600;
  color: #fff;
}

.subsidy-amount {
  font-size: 28px;
  font-weight: 700;
  color: #00c3ff;
  margin: 8px 0;
}

.subsidy-progress {
  margin-top: 12px;
}

.progress-bar {
  height: 8px;
  background: rgba(0, 195, 255, 0.2);
  border-radius: 4px;
  overflow: hidden;
}

.progress-fill {
  height: 100%;
  background: linear-gradient(90deg, #00c3ff 0%, #0080ff 100%);
  border-radius: 4px;
  transition: width 0.3s;
}

.progress-text {
  font-size: 13px;
  color: #a0dfff;
  margin-top: 8px;
}

.available-subsidies {
  padding: 0 16px 16px;
}

.subsidy-item {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 14px;
  background: rgba(10, 22, 40, 0.6);
  border-radius: 10px;
  margin-bottom: 10px;
}

.subsidy-info {
  flex: 1;
}

.subsidy-title {
  font-size: 15px;
  font-weight: 600;
  color: #fff;
}

.subsidy-desc {
  font-size: 13px;
  color: #a0dfff;
  margin-top: 4px;
}

.subsidy-deadline {
  font-size: 12px;
  color: #6b8cae;
  margin-top: 4px;
}

.apply-btn {
  padding: 10px 20px;
  background: linear-gradient(135deg, #00c853 0%, #00a844 100%);
  border-radius: 20px;
  font-size: 14px;
  font-weight: 600;
  color: #fff;
  cursor: pointer;
  transition: all 0.3s;
}

.apply-btn:hover {
  transform: scale(1.05);
}

.voice-modal {
  position: fixed;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background: rgba(0, 0, 0, 0.8);
  display: flex;
  align-items: center;
  justify-content: center;
  z-index: 1000;
}

.voice-content {
  width: 400px;
  padding: 40px;
  background: rgba(13, 33, 55, 0.95);
  border: 1px solid rgba(0, 195, 255, 0.3);
  border-radius: 20px;
  text-align: center;
}

.voice-animation {
  display: flex;
  justify-content: center;
  gap: 8px;
  margin-bottom: 24px;
}

.wave {
  width: 8px;
  height: 40px;
  background: linear-gradient(180deg, #00c3ff 0%, #0080ff 100%);
  border-radius: 4px;
  animation: wave 1s ease-in-out infinite;
}

.wave:nth-child(2) {
  animation-delay: 0.1s;
}

.wave:nth-child(3) {
  animation-delay: 0.2s;
}

@keyframes wave {
  0%, 100% {
    height: 20px;
  }
  50% {
    height: 60px;
  }
}

.voice-text {
  font-size: 24px;
  font-weight: 600;
  color: #fff;
  margin-bottom: 16px;
}

.voice-hint {
  font-size: 14px;
  color: #6b8cae;
  margin-bottom: 20px;
}

.voice-examples {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
  justify-content: center;
}

.example-item {
  padding: 8px 16px;
  background: rgba(0, 195, 255, 0.1);
  border-radius: 20px;
  font-size: 13px;
  color: #a0dfff;
}

.timer-modal {
  position: fixed;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background: rgba(0, 0, 0, 0.8);
  display: flex;
  align-items: center;
  justify-content: center;
  z-index: 1000;
}

.timer-content {
  width: 450px;
  padding: 24px;
  background: rgba(13, 33, 55, 0.95);
  border: 1px solid rgba(0, 195, 255, 0.3);
  border-radius: 16px;
}

.timer-header h3 {
  font-size: 20px;
  font-weight: 600;
  color: #fff;
  margin: 0 0 20px;
  text-align: center;
}

.timer-form {
  margin-bottom: 24px;
}

.form-row {
  margin-bottom: 16px;
}

.form-row label {
  display: block;
  font-size: 14px;
  color: #a0dfff;
  margin-bottom: 8px;
}

.form-row input,
.form-row select {
  width: 100%;
  padding: 12px;
  background: rgba(10, 22, 40, 0.8);
  border: 1px solid rgba(0, 195, 255, 0.3);
  border-radius: 8px;
  font-size: 16px;
  color: #fff;
  box-sizing: border-box;
}

.repeat-options {
  display: flex;
  gap: 8px;
}

.day-btn {
  width: 40px;
  height: 40px;
  display: flex;
  align-items: center;
  justify-content: center;
  background: rgba(0, 195, 255, 0.1);
  border: 1px solid rgba(0, 195, 255, 0.3);
  border-radius: 50%;
  font-size: 14px;
  color: #a0dfff;
  cursor: pointer;
  transition: all 0.3s;
}

.day-btn.active {
  background: rgba(0, 195, 255, 0.3);
  color: #fff;
}

.timer-actions {
  display: flex;
  gap: 12px;
}

.cancel-btn,
.confirm-btn {
  flex: 1;
  padding: 14px;
  border-radius: 10px;
  font-size: 16px;
  font-weight: 600;
  text-align: center;
  cursor: pointer;
  transition: all 0.3s;
}

.cancel-btn {
  background: rgba(255, 77, 79, 0.2);
  color: #ff4d4f;
}

.confirm-btn {
  background: linear-gradient(135deg, #00c3ff 0%, #0080ff 100%);
  color: #fff;
}

.disease-result-modal {
  position: fixed;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background: rgba(0, 0, 0, 0.8);
  display: flex;
  align-items: center;
  justify-content: center;
  z-index: 1000;
}

.disease-result-content {
  width: 500px;
  max-height: 80vh;
  overflow-y: auto;
  background: rgba(13, 33, 55, 0.95);
  border: 1px solid rgba(0, 195, 255, 0.3);
  border-radius: 16px;
}

.result-header {
  padding: 20px;
  border-bottom: 1px solid rgba(0, 195, 255, 0.1);
}

.result-header h3 {
  font-size: 20px;
  font-weight: 600;
  color: #fff;
  margin: 0;
}

.result-body {
  padding: 20px;
}

.disease-image-preview {
  width: 100%;
  height: 200px;
  border-radius: 10px;
  overflow: hidden;
  margin-bottom: 16px;
  background: #1a2a4a;
}

.disease-image-preview img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.disease-info {
  margin-bottom: 20px;
}

.disease-info .disease-name {
  font-size: 24px;
  font-weight: 700;
  color: #fff;
}

.confidence {
  font-size: 14px;
  color: #00c3ff;
  margin-top: 8px;
}

.severity {
  display: inline-block;
  padding: 6px 12px;
  border-radius: 20px;
  font-size: 14px;
  font-weight: 600;
  margin-top: 8px;
}

.severity.medium {
  background: rgba(255, 170, 0, 0.2);
  color: #ffaa00;
}

.treatment-plan,
.recommended-medicine {
  margin-top: 20px;
}

.treatment-plan h4,
.recommended-medicine h4 {
  font-size: 16px;
  font-weight: 600;
  color: #fff;
  margin-bottom: 12px;
}

.treatment-steps {
  display: flex;
  flex-direction: column;
  gap: 10px;
}

.step {
  display: flex;
  align-items: flex-start;
  gap: 10px;
  padding: 12px;
  background: rgba(10, 22, 40, 0.6);
  border-radius: 8px;
}

.step-num {
  width: 24px;
  height: 24px;
  display: flex;
  align-items: center;
  justify-content: center;
  background: linear-gradient(135deg, #00c3ff 0%, #0080ff 100%);
  border-radius: 50%;
  font-size: 12px;
  font-weight: 600;
  color: #fff;
  flex-shrink: 0;
}

.step-text {
  font-size: 14px;
  color: #a0dfff;
  line-height: 1.5;
}

.medicine-list {
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.medicine-item {
  display: flex;
  justify-content: space-between;
  padding: 12px;
  background: rgba(10, 22, 40, 0.6);
  border-radius: 8px;
}

.med-name {
  font-size: 14px;
  font-weight: 600;
  color: #fff;
}

.med-dosage {
  font-size: 14px;
  color: #00c3ff;
}

.result-actions {
  display: flex;
  gap: 12px;
  padding: 20px;
  border-top: 1px solid rgba(0, 195, 255, 0.1);
}

.action-btn {
  flex: 1;
  padding: 14px;
  background: rgba(0, 195, 255, 0.1);
  border: 1px solid rgba(0, 195, 255, 0.3);
  border-radius: 10px;
  font-size: 16px;
  font-weight: 600;
  color: #a0dfff;
  text-align: center;
  cursor: pointer;
  transition: all 0.3s;
}

.action-btn.primary {
  background: linear-gradient(135deg, #00c3ff 0%, #0080ff 100%);
  color: #fff;
  border: none;
}

.action-btn:hover {
  transform: scale(1.02);
}

@media (max-width: 1400px) {
  .main-content {
    grid-template-columns: 1fr;
  }
  
  .core-stats {
    grid-template-columns: repeat(2, 1fr);
  }
}

@media (max-width: 768px) {
  .core-stats {
    grid-template-columns: 1fr;
  }
  
  .device-grid {
    grid-template-columns: 1fr;
  }
  
  .voice-btn .voice-text {
    display: none;
  }
}
</style>
