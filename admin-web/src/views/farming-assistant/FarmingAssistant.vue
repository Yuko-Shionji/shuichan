<template>
  <div class="farming-assistant">
    <el-card class="mb-4">
      <template #header>
        <div class="card-header">
          <span>农事活动智能推荐</span>
          <el-select v-model="userType" placeholder="选择用户类型" size="small" class="ml-4">
            <el-option label="养殖户" value="farmer" />
            <el-option label="专家" value="expert" />
            <el-option label="服务商" value="service" />
            <el-option label="政府" value="government" />
          </el-select>
        </div>
      </template>
      
      <div class="chat-container">
        <div class="chat-messages" ref="messagesContainer">
          <div v-for="(message, index) in messages" :key="index" :class="['message', message.role]">
            <div class="message-header">
              <span class="message-role">{{ getRoleText(message.role) }}</span>
              <span class="message-time">{{ formatTime(message.timestamp) }}</span>
            </div>
            <div class="message-content">
              {{ message.content }}
            </div>
          </div>
          <div v-if="loading" class="loading-message">
            <el-icon class="is-loading"><Loading /></el-icon>
            <span>正在思考...</span>
          </div>
        </div>
        
        <div class="chat-input">
          <el-input
            v-model="inputMessage"
            type="textarea"
            :rows="3"
            placeholder="请输入您的问题，例如：今天应该投喂多少饲料？"
            @keyup.enter.ctrl="sendMessage"
          />
          <div class="input-actions">
            <el-button type="primary" @click="sendMessage" :loading="loading">
              <el-icon><Promotion /></el-icon>
              发送
            </el-button>
            <el-button @click="clearChat">
              <el-icon><DeleteFilled /></el-icon>
              清空
            </el-button>
          </div>
        </div>
      </div>
    </el-card>
    
    <el-card class="mb-4">
      <template #header>
        <span>常见问题</span>
      </template>
      <div class="quick-questions">
        <el-tag
          v-for="(question, index) in quickQuestions"
          :key="index"
          class="quick-question"
          @click="selectQuickQuestion(question)"
        >
          {{ question }}
        </el-tag>
      </div>
    </el-card>
    
    <el-card class="mb-4">
      <template #header>
        <span>智能推荐</span>
      </template>
      <div class="recommendations">
        <el-empty v-if="!recommendations.length" description="暂无推荐内容" />
        <div v-else class="recommendation-list">
          <el-card
            v-for="(recommendation, index) in recommendations"
            :key="index"
            class="recommendation-item"
          >
            <template #header>
              <span>{{ recommendation.title }}</span>
            </template>
            <div class="recommendation-content">
              {{ recommendation.content }}
            </div>
            <div class="recommendation-time">
              {{ formatTime(recommendation.timestamp) }}
            </div>
          </el-card>
        </div>
      </div>
    </el-card>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, nextTick } from 'vue'
import { ElMessage } from 'element-plus'
import { Promotion, DeleteFilled, Loading } from '@element-plus/icons-vue'
import axios from 'axios'

// 用户类型
const userType = ref('farmer')

// 聊天消息
const messages = ref([])

// 输入消息
const inputMessage = ref('')

// 加载状态
const loading = ref(false)

// 消息容器
const messagesContainer = ref(null)

// 常见问题
const quickQuestions = ref([
  '今天应该投喂多少饲料？',
  '水质参数异常怎么办？',
  '鱼群出现病害症状怎么办？',
  '如何提高养殖效益？',
  '最新的养殖政策有哪些？',
  '设备故障如何处理？'
])

// 智能推荐
const recommendations = ref([])

// 发送消息
const sendMessage = async () => {
  if (!inputMessage.value.trim()) {
    ElMessage.warning('请输入问题')
    return
  }
  
  // 添加用户消息
  const userMessage = {
    role: 'user',
    content: inputMessage.value.trim(),
    timestamp: Date.now()
  }
  messages.value.push(userMessage)
  
  // 清空输入框
  inputMessage.value = ''
  
  // 滚动到底部
  await nextTick()
  scrollToBottom()
  
  // 调用API获取回答
  loading.value = true
  try {
    const response = await axios.post('/api/v1/deepseek/chat', {
      messages: messages.value.map(msg => ({
        role: msg.role,
        content: msg.content
      })),
      user_type: userType.value
    })
    
    // 添加助手消息
    const assistantMessage = {
      role: 'assistant',
      content: response.data.response,
      timestamp: Date.now()
    }
    messages.value.push(assistantMessage)
    
    // 更新推荐
    updateRecommendations(assistantMessage.content)
    
    // 滚动到底部
    await nextTick()
    scrollToBottom()
  } catch (error) {
    ElMessage.error('获取回答失败，请稍后重试')
    console.error('获取回答失败:', error)
  } finally {
    loading.value = false
  }
}

// 选择快速问题
const selectQuickQuestion = (question) => {
  inputMessage.value = question
  sendMessage()
}

// 清空聊天
const clearChat = () => {
  messages.value = []
  recommendations.value = []
}

// 更新推荐
const updateRecommendations = (content) => {
  // 简单的推荐逻辑，实际应用中可以根据内容分析生成更准确的推荐
  const newRecommendation = {
    title: '智能推荐',
    content: content,
    timestamp: Date.now()
  }
  
  // 限制推荐数量
  if (recommendations.value.length >= 5) {
    recommendations.value.shift()
  }
  
  recommendations.value.push(newRecommendation)
}

// 滚动到底部
const scrollToBottom = () => {
  if (messagesContainer.value) {
    messagesContainer.value.scrollTop = messagesContainer.value.scrollHeight
  }
}

// 获取角色文本
const getRoleText = (role) => {
  switch (role) {
    case 'user':
      return '您'
    case 'assistant':
      return '智能助手'
    default:
      return role
  }
}

// 格式化时间
const formatTime = (timestamp) => {
  const date = new Date(timestamp)
  return date.toLocaleTimeString('zh-CN', {
    hour: '2-digit',
    minute: '2-digit',
    second: '2-digit'
  })
}

// 初始化
onMounted(() => {
  // 添加欢迎消息
  messages.value.push({
    role: 'assistant',
    content: `您好！我是基于DeepSeek大模型开发的水产养殖智能助手。请问有什么可以帮助您的？\n\n您可以问我以下问题：\n- 水质管理相关：例如"水质参数异常怎么办？"\n- 饲料投喂相关：例如"今天应该投喂多少饲料？"\n- 病害防治相关：例如"鱼群出现病害症状怎么办？"\n- 市场分析相关：例如"当前市场价格如何？"\n- 政策法规相关：例如"最新的养殖政策有哪些？"\n- 设备管理相关：例如"设备故障如何处理？"`,
    timestamp: Date.now()
  })
})
</script>

<style scoped>
.farming-assistant {
  padding: 20px;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.chat-container {
  display: flex;
  flex-direction: column;
  height: 600px;
}

.chat-messages {
  flex: 1;
  overflow-y: auto;
  padding: 20px;
  background-color: #f5f7fa;
  border-radius: 4px;
  margin-bottom: 20px;
}

.message {
  margin-bottom: 20px;
  max-width: 80%;
}

.message.user {
  align-self: flex-end;
  margin-left: auto;
}

.message.assistant {
  align-self: flex-start;
}

.message-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 8px;
}

.message-role {
  font-weight: bold;
  font-size: 14px;
}

.message-time {
  font-size: 12px;
  color: #909399;
}

.message-content {
  padding: 12px;
  border-radius: 8px;
  background-color: #ffffff;
  box-shadow: 0 1px 2px rgba(0, 0, 0, 0.1);
  line-height: 1.5;
}

.message.user .message-content {
  background-color: #e6f7ff;
}

.loading-message {
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 20px;
  color: #909399;
}

.chat-input {
  display: flex;
  flex-direction: column;
}

.input-actions {
  display: flex;
  justify-content: flex-end;
  margin-top: 10px;
  gap: 10px;
}

.quick-questions {
  display: flex;
  flex-wrap: wrap;
  gap: 10px;
}

.quick-question {
  cursor: pointer;
  padding: 8px 16px;
  border-radius: 20px;
  background-color: #f5f7fa;
  transition: all 0.3s;
}

.quick-question:hover {
  background-color: #e6f7ff;
  color: #1890ff;
}

.recommendations {
  min-height: 200px;
}

.recommendation-list {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(300px, 1fr));
  gap: 20px;
}

.recommendation-item {
  height: 100%;
}

.recommendation-content {
  margin: 10px 0;
  line-height: 1.5;
}

.recommendation-time {
  font-size: 12px;
  color: #909399;
  text-align: right;
  margin-top: 10px;
}

.mb-4 {
  margin-bottom: 20px;
}

.ml-4 {
  margin-left: 16px;
}
</style>
