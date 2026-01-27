<!-- src/views/VoiceAssistant.vue -->
<template>
  <div class="voice-assistant-container">
    <!-- 页面标题 -->
    <div class="page-header">
      <div class="header-content">
        <h1 class="page-title">语音助手</h1>
        <p class="page-subtitle">通过语音指令辅助养殖管理</p>
      </div>
      <div class="header-actions">
        <el-button type="primary" :icon="Mic" @click="startVoice">语音输入</el-button>
        <el-button type="success" :icon="Headphones" @click="playVoice">语音播放</el-button>
        <el-button type="warning" :icon="Setting" @click="showSettings">设置</el-button>
      </div>
    </div>

    <!-- 示范点信息 -->
    <div class="demo-site-info">
      <el-tag type="primary" effect="dark">恒兴示范点</el-tag>
      <el-tag type="success" effect="dark">太二示范点</el-tag>
    </div>

    <!-- 语音助手主界面 -->
    <div class="voice-main">
      <!-- 语音交互区域 -->
      <div class="voice-interaction">
        <div class="voice-assistant" :class="{ active: isListening }">
          <div class="assistant-avatar">
            <div class="avatar-circle" :class="{ pulse: isListening }"></div>
            <div class="avatar-icon">🤖</div>
          </div>
          <div class="assistant-status">
            <div class="status-text" v-if="!isListening">点击语音输入按钮开始</div>
            <div class="status-text listening" v-else>
              <span class="listening-dots">
                <span class="dot"></span>
                <span class="dot"></span>
                <span class="dot"></span>
              </span>
              正在聆听...
            </div>
            <div class="status-text speaking" v-if="isSpeaking">正在说话...</div>
          </div>
          <div class="assistant-response" v-if="lastResponse">
            <div class="response-text">{{ lastResponse }}</div>
          </div>
        </div>

        <!-- 语音控制按钮 -->
        <div class="voice-controls">
          <el-button type="primary" circle size="large" :icon="Mic" @click="startVoice" :disabled="isListening || isSpeaking"></el-button>
          <el-button type="danger" circle size="large" :icon="Close" @click="stopVoice" :disabled="!isListening"></el-button>
          <el-button type="success" circle size="large" :icon="Play" @click="playVoice" :disabled="isListening || isSpeaking"></el-button>
        </div>
      </div>

      <!-- 语音指令列表 -->
      <div class="voice-commands">
        <h3>常用语音指令</h3>
        <div class="command-grid">
          <div class="command-item" v-for="command in commonCommands" :key="command.id" @click="executeCommand(command)">
            <div class="command-icon">{{ command.icon }}</div>
            <div class="command-text">{{ command.text }}</div>
            <div class="command-desc">{{ command.description }}</div>
          </div>
        </div>
      </div>

      <!-- 语音历史记录 -->
      <div class="voice-history">
        <h3>语音历史</h3>
        <div class="history-list">
          <div v-for="history in voiceHistory" :key="history.id" class="history-item">
            <div class="history-header">
              <div class="history-type" :class="history.type">
                <span class="type-icon">{{ history.type === 'user' ? '👤' : '🤖' }}</span>
                <span class="type-text">{{ history.type === 'user' ? '用户' : '助手' }}</span>
              </div>
              <div class="history-time">{{ history.time }}</div>
            </div>
            <div class="history-content">
              <div class="history-text">{{ history.text }}</div>
              <div class="history-status" v-if="history.status">{{ history.status }}</div>
            </div>
            <div class="history-actions">
              <el-button size="small" @click="replayHistory(history)">重播</el-button>
              <el-button size="small" type="primary" @click="copyHistory(history)">复制</el-button>
            </div>
          </div>
        </div>
      </div>

      <!-- 语音设置 -->
      <div class="voice-settings">
        <h3>语音设置</h3>
        <div class="settings-grid">
          <div class="setting-item">
            <div class="setting-label">语音识别</div>
            <div class="setting-control">
              <el-switch v-model="speechRecognition" active-text="开启" inactive-text="关闭" />
            </div>
          </div>
          <div class="setting-item">
            <div class="setting-label">语音合成</div>
            <div class="setting-control">
              <el-switch v-model="speechSynthesis" active-text="开启" inactive-text="关闭" />
            </div>
          </div>
          <div class="setting-item">
            <div class="setting-label">语音音量</div>
            <div class="setting-control">
              <el-slider v-model="volume" :min="0" :max="100" :step="1" show-input />
            </div>
          </div>
          <div class="setting-item">
            <div class="setting-label">语音速度</div>
            <div class="setting-control">
              <el-slider v-model="speechRate" :min="0.5" :max="2" :step="0.1" show-input />
            </div>
          </div>
          <div class="setting-item">
            <div class="setting-label">语音类型</div>
            <div class="setting-control">
              <el-select v-model="voiceType" size="small" style="width: 140px;">
                <el-option label="女声" value="female" />
                <el-option label="男声" value="male" />
                <el-option label="中性" value="neutral" />
              </el-select>
            </div>
          </div>
          <div class="setting-item">
            <div class="setting-label">唤醒词</div>
            <div class="setting-control">
              <el-input v-model="wakeWord" placeholder="输入唤醒词" size="small" />
            </div>
          </div>
        </div>
        <div class="settings-actions">
          <el-button type="primary" :icon="Save" @click="saveSettings">保存设置</el-button>
          <el-button type="info" :icon="Volume" @click="testVoice">测试语音</el-button>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted, onUnmounted } from 'vue'
import {
  Mic, Headphones, Setting, Play, Close, Save, Volume
} from '@element-plus/icons-vue'
import { ElMessage, ElMessageBox } from 'element-plus'

// 数据
const isListening = ref(false)
const isSpeaking = ref(false)
const lastResponse = ref('')
const speechRecognition = ref(true)
const speechSynthesis = ref(true)
const volume = ref(80)
const speechRate = ref(1)
const voiceType = ref('female')
const wakeWord = ref('小鱼助手')

// 常用语音指令
const commonCommands = reactive([
  {
    id: 1,
    icon: '🌡️',
    text: '查询水温',
    description: '查询当前水温数据'
  },
  {
    id: 2,
    icon: '💧',
    text: '查询水质',
    description: '查询当前水质参数'
  },
  {
    id: 3,
    icon: '🍽️',
    text: '添加投喂记录',
    description: '快速添加投喂记录'
  },
  {
    id: 4,
    icon: '💊',
    text: '添加用药记录',
    description: '快速添加用药记录'
  },
  {
    id: 5,
    icon: '📋',
    text: '查看今日记录',
    description: '查看今日所有记录'
  },
  {
    id: 6,
    icon: '📈',
    text: '查看养殖数据',
    description: '查看养殖统计数据'
  }
])

// 语音历史记录
const voiceHistory = reactive([
  {
    id: 1,
    type: 'user',
    text: '查询水温',
    time: '2024-01-01 10:00',
    status: '已处理'
  },
  {
    id: 2,
    type: 'assistant',
    text: '当前水温为25.5℃，处于正常范围',
    time: '2024-01-01 10:00',
    status: ''
  },
  {
    id: 3,
    type: 'user',
    text: '添加投喂记录',
    time: '2024-01-01 11:30',
    status: '已处理'
  },
  {
    id: 4,
    type: 'assistant',
    text: '请输入投喂量',
    time: '2024-01-01 11:30',
    status: ''
  }
])

// 方法
const startVoice = () => {
  if (!speechRecognition.value) {
    ElMessage.warning('请先开启语音识别功能')
    return
  }

  ElMessageBox.confirm('是否开始语音输入？', '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'info'
  }).then(() => {
    isListening.value = true
    ElMessage.success('开始语音输入')
    
    // 模拟语音识别过程
    setTimeout(() => {
      isListening.value = false
      const response = '当前水温为25.5℃，处于正常范围'
      lastResponse.value = response
      
      // 添加到历史记录
      voiceHistory.unshift({
        id: Date.now(),
        type: 'user',
        text: '查询水温',
        time: new Date().toLocaleString(),
        status: '已处理'
      })
      
      voiceHistory.unshift({
        id: Date.now() + 1,
        type: 'assistant',
        text: response,
        time: new Date().toLocaleString(),
        status: ''
      })
      
      // 模拟语音播放
      playVoiceResponse(response)
    }, 3000)
  }).catch(() => {
    // 取消操作
  })
}

const stopVoice = () => {
  isListening.value = false
  ElMessage.success('已停止语音输入')
}

const playVoice = () => {
  if (!speechSynthesis.value) {
    ElMessage.warning('请先开启语音合成功能')
    return
  }

  if (!lastResponse.value) {
    ElMessage.warning('没有可播放的内容')
    return
  }

  playVoiceResponse(lastResponse.value)
}

const playVoiceResponse = (text) => {
  isSpeaking.value = true
  ElMessage.success('开始语音播放')
  
  // 模拟语音播放过程
  setTimeout(() => {
    isSpeaking.value = false
    ElMessage.success('语音播放完成')
  }, 2000)
}

const showSettings = () => {
  ElMessage.info('语音设置功能开发中...')
}

const executeCommand = (command) => {
  ElMessage.success(`执行指令: ${command.text}`)
  
  // 模拟执行指令
  setTimeout(() => {
    const responses = {
      '查询水温': '当前水温为25.5℃，处于正常范围',
      '查询水质': '当前水质参数正常，溶解氧6.8mg/L，pH值7.2',
      '添加投喂记录': '请输入投喂量',
      '添加用药记录': '请输入药物名称和用量',
      '查看今日记录': '今日共有5条投喂记录和2条用药记录',
      '查看养殖数据': '本月总产量为1200kg，成活率95%'
    }
    
    const response = responses[command.text] || '指令执行成功'
    lastResponse.value = response
    
    // 添加到历史记录
    voiceHistory.unshift({
      id: Date.now(),
      type: 'user',
      text: command.text,
      time: new Date().toLocaleString(),
      status: '已处理'
    })
    
    voiceHistory.unshift({
      id: Date.now() + 1,
      type: 'assistant',
      text: response,
      time: new Date().toLocaleString(),
      status: ''
    })
    
    // 模拟语音播放
    playVoiceResponse(response)
  }, 1000)
}

const replayHistory = (history) => {
  ElMessage.success(`重播历史: ${history.text}`)
  lastResponse.value = history.text
  playVoiceResponse(history.text)
}

const copyHistory = (history) => {
  navigator.clipboard.writeText(history.text).then(() => {
    ElMessage.success('已复制到剪贴板')
  }).catch(() => {
    ElMessage.error('复制失败')
  })
}

const saveSettings = () => {
  ElMessage.success('语音设置已保存')
}

const testVoice = () => {
  ElMessage.success('测试语音功能')
  playVoiceResponse('语音测试成功，当前音量为' + volume.value + '%')
}

// 生命周期
onMounted(() => {
  // 检查语音权限
  if ('SpeechRecognition' in window || 'webkitSpeechRecognition' in window) {
    // 语音识别API可用
  } else {
    ElMessage.warning('当前浏览器不支持语音识别功能')
    speechRecognition.value = false
  }
  
  if ('speechSynthesis' in window) {
    // 语音合成API可用
  } else {
    ElMessage.warning('当前浏览器不支持语音合成功能')
    speechSynthesis.value = false
  }
})

onUnmounted(() => {
  // 清理语音资源
  isListening.value = false
  isSpeaking.value = false
})
</script>

<style scoped>
/* 基础样式 */
.voice-assistant-container {
  padding: 16px;
  padding-bottom: 80px;
}

.page-header {
  margin-bottom: 24px;
}

.page-title {
  font-size: 20px;
  font-weight: 600;
  color: #303133;
  margin-bottom: 8px;
}

.page-subtitle {
  font-size: 14px;
  color: #909399;
  margin-bottom: 16px;
}

.header-actions {
  display: flex;
  gap: 10px;
  flex-wrap: wrap;
}

.demo-site-info {
  display: flex;
  gap: 8px;
  margin-bottom: 24px;
}

.demo-site-info .el-tag {
  font-size: 12px;
  padding: 4px 12px;
}

/* 语音助手主界面 */
.voice-main {
  margin-bottom: 32px;
}

/* 语音交互区域 */
.voice-interaction {
  margin-bottom: 32px;
}

.voice-assistant {
  background-color: white;
  border-radius: 16px;
  padding: 32px;
  box-shadow: 0 4px 16px rgba(0, 0, 0, 0.08);
  text-align: center;
  transition: all 0.3s ease;
}

.voice-assistant.active {
  box-shadow: 0 4px 20px rgba(64, 158, 255, 0.2);
}

.assistant-avatar {
  position: relative;
  width: 120px;
  height: 120px;
  margin: 0 auto 24px;
}

.avatar-circle {
  width: 100%;
  height: 100%;
  border-radius: 50%;
  background: linear-gradient(135deg, #409eff, #667eea);
  display: flex;
  align-items: center;
  justify-content: center;
  position: relative;
  overflow: hidden;
}

.avatar-circle.pulse {
  animation: pulse 2s infinite;
}

.avatar-icon {
  font-size: 48px;
  position: relative;
  z-index: 1;
}

@keyframes pulse {
  0% {
    box-shadow: 0 0 0 0 rgba(64, 158, 255, 0.7);
  }
  70% {
    box-shadow: 0 0 0 15px rgba(64, 158, 255, 0);
  }
  100% {
    box-shadow: 0 0 0 0 rgba(64, 158, 255, 0);
  }
}

.assistant-status {
  margin-bottom: 24px;
}

.status-text {
  font-size: 16px;
  color: #606266;
  margin-bottom: 8px;
}

.status-text.listening {
  color: #409eff;
  font-weight: 500;
}

.listening-dots {
  display: inline-flex;
  gap: 4px;
  margin-right: 8px;
}

.dot {
  width: 8px;
  height: 8px;
  border-radius: 50%;
  background-color: #409eff;
  animation: dot-pulse 1.5s infinite ease-in-out;
}

.dot:nth-child(2) {
  animation-delay: 0.2s;
}

.dot:nth-child(3) {
  animation-delay: 0.4s;
}

@keyframes dot-pulse {
  0%, 60%, 100% {
    transform: scale(0.8);
    opacity: 0.5;
  }
  30% {
    transform: scale(1.2);
    opacity: 1;
  }
}

.status-text.speaking {
  color: #67c23a;
  font-weight: 500;
}

.assistant-response {
  background-color: #f5f7fa;
  border-radius: 12px;
  padding: 16px;
  margin-top: 16px;
  text-align: left;
}

.response-text {
  font-size: 14px;
  color: #303133;
  line-height: 1.5;
}

/* 语音控制按钮 */
.voice-controls {
  display: flex;
  justify-content: center;
  gap: 24px;
  margin-top: 32px;
}

/* 语音指令列表 */
.voice-commands {
  background-color: white;
  border-radius: 12px;
  padding: 20px;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.05);
  margin-bottom: 24px;
}

.voice-commands h3 {
  font-size: 16px;
  font-weight: 600;
  color: #303133;
  margin-bottom: 16px;
}

.command-grid {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 12px;
}

.command-item {
  background-color: #f5f7fa;
  border-radius: 12px;
  padding: 16px;
  cursor: pointer;
  transition: all 0.3s ease;
  text-align: center;
}

.command-item:hover {
  background-color: #ecf5ff;
  transform: translateY(-2px);
  box-shadow: 0 4px 12px rgba(64, 158, 255, 0.15);
}

.command-icon {
  font-size: 24px;
  margin-bottom: 8px;
}

.command-text {
  font-size: 14px;
  font-weight: 600;
  color: #303133;
  margin-bottom: 4px;
}

.command-desc {
  font-size: 12px;
  color: #909399;
}

/* 语音历史记录 */
.voice-history {
  background-color: white;
  border-radius: 12px;
  padding: 20px;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.05);
  margin-bottom: 24px;
}

.voice-history h3 {
  font-size: 16px;
  font-weight: 600;
  color: #303133;
  margin-bottom: 16px;
}

.history-list {
  display: flex;
  flex-direction: column;
  gap: 12px;
  max-height: 300px;
  overflow-y: auto;
}

.history-item {
  background-color: #f5f7fa;
  border-radius: 12px;
  padding: 16px;
  transition: all 0.3s ease;
}

.history-item:hover {
  background-color: #ecf5ff;
  transform: translateY(-2px);
  box-shadow: 0 4px 12px rgba(64, 158, 255, 0.15);
}

.history-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 8px;
}

.history-type {
  display: flex;
  align-items: center;
  gap: 6px;
  padding: 4px 12px;
  border-radius: 12px;
  font-size: 12px;
  font-weight: 500;
}

.history-type.user {
  background-color: #ecf5ff;
  color: #409eff;
}

.history-type.assistant {
  background-color: #f0f9eb;
  color: #67c23a;
}

.type-icon {
  font-size: 14px;
}

.history-time {
  font-size: 12px;
  color: #909399;
}

.history-content {
  margin-bottom: 12px;
}

.history-text {
  font-size: 14px;
  color: #303133;
  line-height: 1.5;
  margin-bottom: 4px;
}

.history-status {
  font-size: 12px;
  color: #909399;
}

.history-actions {
  display: flex;
  justify-content: flex-end;
  gap: 8px;
}

/* 语音设置 */
.voice-settings {
  background-color: white;
  border-radius: 12px;
  padding: 20px;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.05);
}

.voice-settings h3 {
  font-size: 16px;
  font-weight: 600;
  color: #303133;
  margin-bottom: 16px;
}

.settings-grid {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(250px, 1fr));
  gap: 16px;
  margin-bottom: 20px;
}

.setting-item {
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.setting-label {
  font-size: 14px;
  font-weight: 500;
  color: #606266;
}

.setting-control {
  display: flex;
  align-items: center;
}

.settings-actions {
  display: flex;
  gap: 12px;
  justify-content: flex-end;
}

/* 响应式调整 */
@media (max-width: 768px) {
  .voice-controls {
    gap: 16px;
  }

  .command-grid {
    grid-template-columns: repeat(2, 1fr);
  }

  .settings-grid {
    grid-template-columns: 1fr;
  }
}

@media (max-width: 480px) {
  .voice-assistant {
    padding: 20px;
  }

  .assistant-avatar {
    width: 80px;
    height: 80px;
  }

  .avatar-icon {
    font-size: 32px;
  }

  .voice-controls {
    gap: 12px;
  }

  .command-grid {
    grid-template-columns: 1fr;
  }

  .header-actions {
    flex-wrap: wrap;
  }
}
</style>