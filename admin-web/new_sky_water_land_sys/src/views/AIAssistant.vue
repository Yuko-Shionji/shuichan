<template>
  <div class="ai-assistant">
    <div class="chat-container">
      <div class="chat-header">
        <div class="header-info">
          <div class="ai-avatar">
            <el-icon><Cpu /></el-icon>
          </div>
          <div class="ai-info">
            <h3>AI水产养殖智能助手</h3>
            <span class="ai-status">
              <span class="status-dot"></span>
              在线 · 基于大语言模型
            </span>
          </div>
        </div>
        <div class="header-actions">
          <el-button text @click="clearChat">
            <el-icon><Delete /></el-icon>
            清空对话
          </el-button>
          <el-button text @click="showHistory">
            <el-icon><Clock /></el-icon>
            历史记录
          </el-button>
        </div>
      </div>
      
      <div class="chat-messages" ref="messagesContainer">
        <div class="welcome-message" v-if="messages.length === 0">
          <div class="welcome-icon">
            <el-icon><ChatDotRound /></el-icon>
          </div>
          <h2>欢迎使用AI水产养殖智能助手</h2>
          <p>我可以帮助您解答养殖技术、病害防治、水质管理、投喂策略等问题</p>
          <div class="quick-questions">
            <span class="quick-label">快捷提问：</span>
            <el-button 
              v-for="q in quickQuestions" 
              :key="q" 
              size="small" 
              round
              @click="askQuestion(q)"
            >
              {{ q }}
            </el-button>
          </div>
        </div>
        
        <div 
          v-for="(msg, index) in messages" 
          :key="index" 
          class="message-item"
          :class="msg.role"
        >
          <div class="message-avatar">
            <el-icon v-if="msg.role === 'user'"><User /></el-icon>
            <el-icon v-else><Cpu /></el-icon>
          </div>
          <div class="message-content">
            <div class="message-header">
              <span class="message-role">{{ msg.role === 'user' ? '我' : 'AI助手' }}</span>
              <span class="message-time">{{ msg.time }}</span>
            </div>
            <div class="message-text" v-html="formatMessage(msg.content)"></div>
            <div class="message-actions" v-if="msg.role === 'assistant'">
              <el-button text size="small" @click="copyMessage(msg.content)">
                <el-icon><DocumentCopy /></el-icon>
                复制
              </el-button>
              <el-button text size="small" @click="regenerate(index)">
                <el-icon><Refresh /></el-icon>
                重新生成
              </el-button>
            </div>
          </div>
        </div>
        
        <div class="message-item assistant" v-if="isGenerating">
          <div class="message-avatar">
            <el-icon><Cpu /></el-icon>
          </div>
          <div class="message-content">
            <div class="message-header">
              <span class="message-role">AI助手</span>
            </div>
            <div class="message-text typing">
              <span class="typing-indicator">
                <span></span>
                <span></span>
                <span></span>
              </span>
              正在思考中...
            </div>
          </div>
        </div>
      </div>
      
      <div class="chat-input">
        <div class="input-tools">
          <el-button text @click="uploadImage">
            <el-icon><Picture /></el-icon>
            图片识别
          </el-button>
          <el-button text @click="voiceInput">
            <el-icon><Microphone /></el-icon>
            语音输入
          </el-button>
        </div>
        <div class="input-wrapper">
          <el-input
            v-model="inputMessage"
            type="textarea"
            :rows="2"
            placeholder="请输入您的问题，例如：如何预防生鱼细菌性疾病？"
            @keydown.enter.ctrl="sendMessage"
          />
          <el-button type="success" :loading="isGenerating" @click="sendMessage">
            <el-icon><Position /></el-icon>
            发送
          </el-button>
        </div>
        <div class="input-tips">
          <span>按 Ctrl + Enter 发送消息</span>
          <span>AI回答仅供参考，具体操作请咨询专业人士</span>
        </div>
      </div>
    </div>
    
    <div class="sidebar">
      <div class="sidebar-section">
        <h4>功能导航</h4>
        <div class="nav-list">
          <div class="nav-item" @click="askQuestion('当前水质参数如何解读？')">
            <el-icon><Odometer /></el-icon>
            <span>水质分析</span>
          </div>
          <div class="nav-item" @click="askQuestion('如何识别和预防常见鱼病？')">
            <el-icon><FirstAidKit /></el-icon>
            <span>病害诊断</span>
          </div>
          <div class="nav-item" @click="askQuestion('今日投喂量建议是多少？')">
            <el-icon><Food /></el-icon>
            <span>投喂建议</span>
          </div>
          <div class="nav-item" @click="askQuestion('如何优化养殖成本？')">
            <el-icon><TrendCharts /></el-icon>
            <span>成本优化</span>
          </div>
        </div>
      </div>
      
      <div class="sidebar-section">
        <h4>知识库</h4>
        <div class="knowledge-list">
          <div class="knowledge-item" v-for="item in knowledgeList" :key="item.id">
            <span class="knowledge-title">{{ item.title }}</span>
            <span class="knowledge-category">{{ item.category }}</span>
          </div>
        </div>
      </div>
      
      <div class="sidebar-section">
        <h4>使用统计</h4>
        <div class="usage-stats">
          <div class="usage-item">
            <span class="usage-label">今日对话</span>
            <span class="usage-value">{{ usageStats.todayChats }}</span>
          </div>
          <div class="usage-item">
            <span class="usage-label">累计提问</span>
            <span class="usage-value">{{ usageStats.totalQuestions }}</span>
          </div>
          <div class="usage-item">
            <span class="usage-label">采纳建议</span>
            <span class="usage-value">{{ usageStats.adoptedSuggestions }}</span>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, nextTick, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { 
  Cpu, Delete, Clock, ChatDotRound, User, DocumentCopy, 
  Refresh, Picture, Microphone, Position, Odometer, 
  FirstAidKit, TrendCharts 
} from '@element-plus/icons-vue'

const inputMessage = ref('')
const isGenerating = ref(false)
const messagesContainer = ref(null)

const quickQuestions = ref([
  '如何提高饲料转化率？',
  '生鱼常见病害有哪些？',
  '水质参数标准是多少？'
])

const messages = ref([])

const knowledgeList = ref([
  { id: 1, title: '生鱼养殖技术手册', category: '养殖技术' },
  { id: 2, title: '常见鱼病诊断图谱', category: '病害防治' },
  { id: 3, title: '水质管理指南', category: '水质管理' },
  { id: 4, title: '饲料营养配方', category: '投喂管理' }
])

const usageStats = ref({
  todayChats: 12,
  totalQuestions: 156,
  adoptedSuggestions: 89
})

const formatMessage = (content) => {
  return content.replace(/\n/g, '<br>')
}

const scrollToBottom = () => {
  nextTick(() => {
    if (messagesContainer.value) {
      messagesContainer.value.scrollTop = messagesContainer.value.scrollHeight
    }
  })
}

const askQuestion = (question) => {
  inputMessage.value = question
  sendMessage()
}

const sendMessage = async () => {
  if (!inputMessage.value.trim()) return
  
  const userMessage = inputMessage.value.trim()
  messages.value.push({
    role: 'user',
    content: userMessage,
    time: new Date().toLocaleTimeString('zh-CN', { hour: '2-digit', minute: '2-digit' })
  })
  
  inputMessage.value = ''
  isGenerating.value = true
  scrollToBottom()
  
  setTimeout(() => {
    const responses = {
      '如何提高饲料转化率？': `提高饲料转化率可以从以下几个方面入手：

1. **优化投喂策略**
   - 根据水温、天气调整投喂量
   - 采用"少量多餐"的投喂方式
   - 选择适宜的投喂时间（通常上午9-10点，下午4-5点）

2. **选择优质饲料**
   - 选用营养均衡、消化吸收率高的配合饲料
   - 根据鱼的生长阶段选择合适的饲料粒径

3. **改善水质环境**
   - 保持良好的水质，溶解氧≥5mg/L
   - 定期换水，减少氨氮和亚硝酸盐积累

4. **健康养殖管理**
   - 定期检查鱼群健康状况
   - 预防病害发生，减少应激反应

当前您的塘口饲料转化率为1.35:1，处于良好水平。如需进一步优化，建议关注3号塘的投喂策略。`,
      'default': `感谢您的提问！根据您的问题，我为您提供以下建议：

**分析结果：**
基于当前养殖数据和环境参数，AI系统分析如下：

1. **当前状态评估**
   - 水质整体良好，部分指标需关注
   - 鱼群生长状态正常
   - 投喂策略可进一步优化

2. **建议措施**
   - 建议适当调整投喂量
   - 关注天气变化对水质的影响
   - 定期进行健康检查

3. **预期效果**
   - 预计可提升养殖效益5-10%
   - 降低病害发生风险

如需更详细的分析，请提供具体的塘口信息或水质数据。`
    }
    
    const response = responses[userMessage] || responses['default']
    
    messages.value.push({
      role: 'assistant',
      content: response,
      time: new Date().toLocaleTimeString('zh-CN', { hour: '2-digit', minute: '2-digit' })
    })
    
    isGenerating.value = false
    scrollToBottom()
  }, 2000)
}

const clearChat = () => {
  messages.value = []
  ElMessage.success('对话已清空')
}

const showHistory = () => {
  ElMessage.info('打开历史记录')
}

const copyMessage = (content) => {
  navigator.clipboard.writeText(content)
  ElMessage.success('已复制到剪贴板')
}

const regenerate = (index) => {
  ElMessage.info('重新生成回答')
}

const uploadImage = () => {
  ElMessage.info('图片识别功能')
}

const voiceInput = () => {
  ElMessage.info('语音输入功能')
}

onMounted(() => {
  scrollToBottom()
})
</script>

<style lang="scss" scoped>
.ai-assistant {
  width: 100%;
  height: 100%;
  display: flex;
  gap: 16px;
  background: linear-gradient(135deg, #0d1b2a 0%, #1b2838 50%, #0d1b2a 100%);
  overflow: hidden;
}

.chat-container {
  flex: 1;
  display: flex;
  flex-direction: column;
  background: rgba(13, 35, 57, 0.85);
  border: 1px solid rgba(102, 126, 234, 0.3);
  border-radius: 12px;
  overflow: hidden;
}

.chat-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 16px 20px;
  border-bottom: 1px solid rgba(102, 126, 234, 0.15);
  
  .header-info {
    display: flex;
    align-items: center;
    
    .ai-avatar {
      width: 48px;
      height: 48px;
      border-radius: 12px;
      background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
      display: flex;
      align-items: center;
      justify-content: center;
      margin-right: 12px;
      
      .el-icon {
        font-size: 24px;
        color: #fff;
      }
    }
    
    .ai-info {
      h3 {
        font-size: 16px;
        font-weight: 600;
        color: #fff;
        margin: 0 0 4px 0;
      }
      
      .ai-status {
        display: flex;
        align-items: center;
        gap: 6px;
        font-size: 12px;
        color: #909399;
        
        .status-dot {
          width: 6px;
          height: 6px;
          border-radius: 50%;
          background: #67C23A;
          animation: pulse 2s infinite;
        }
      }
    }
  }
}

.chat-messages {
  flex: 1;
  padding: 20px;
  overflow-y: auto;
  
  .welcome-message {
    display: flex;
    flex-direction: column;
    align-items: center;
    justify-content: center;
    height: 100%;
    text-align: center;
    
    .welcome-icon {
      width: 80px;
      height: 80px;
      border-radius: 20px;
      background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
      display: flex;
      align-items: center;
      justify-content: center;
      margin-bottom: 20px;
      
      .el-icon {
        font-size: 40px;
        color: #fff;
      }
    }
    
    h2 {
      font-size: 20px;
      font-weight: 600;
      color: #fff;
      margin: 0 0 10px 0;
    }
    
    p {
      font-size: 14px;
      color: #909399;
      margin: 0 0 24px 0;
    }
    
    .quick-questions {
      display: flex;
      align-items: center;
      gap: 10px;
      flex-wrap: wrap;
      justify-content: center;
      
      .quick-label {
        font-size: 12px;
        color: #909399;
      }
    }
  }
  
  .message-item {
    display: flex;
    margin-bottom: 20px;
    
    &.user {
      flex-direction: row-reverse;
      
      .message-content {
        align-items: flex-end;
        
        .message-text {
          background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
          color: #fff;
        }
      }
    }
    
    .message-avatar {
      width: 36px;
      height: 36px;
      border-radius: 10px;
      background: rgba(102, 126, 234, 0.2);
      display: flex;
      align-items: center;
      justify-content: center;
      flex-shrink: 0;
      
      .el-icon {
        font-size: 18px;
        color: #667eea;
      }
    }
    
    .message-content {
      display: flex;
      flex-direction: column;
      margin: 0 12px;
      max-width: 70%;
      
      .message-header {
        display: flex;
        align-items: center;
        gap: 10px;
        margin-bottom: 6px;
        
        .message-role {
          font-size: 12px;
          font-weight: 500;
          color: #fff;
        }
        
        .message-time {
          font-size: 11px;
          color: #909399;
        }
      }
      
      .message-text {
        padding: 12px 16px;
        background: rgba(102, 126, 234, 0.1);
        border-radius: 12px;
        font-size: 14px;
        color: #c0c4cc;
        line-height: 1.6;
        
        &.typing {
          display: flex;
          align-items: center;
          gap: 10px;
          
          .typing-indicator {
            display: flex;
            gap: 4px;
            
            span {
              width: 6px;
              height: 6px;
              border-radius: 50%;
              background: #667eea;
              animation: typing 1.4s infinite;
              
              &:nth-child(2) { animation-delay: 0.2s; }
              &:nth-child(3) { animation-delay: 0.4s; }
            }
          }
        }
      }
      
      .message-actions {
        display: flex;
        gap: 8px;
        margin-top: 8px;
      }
    }
  }
}

.chat-input {
  padding: 16px 20px;
  border-top: 1px solid rgba(102, 126, 234, 0.15);
  
  .input-tools {
    display: flex;
    gap: 12px;
    margin-bottom: 12px;
  }
  
  .input-wrapper {
    display: flex;
    gap: 12px;
    
    .el-textarea {
      flex: 1;
    }
  }
  
  .input-tips {
    display: flex;
    justify-content: space-between;
    margin-top: 8px;
    font-size: 11px;
    color: #909399;
  }
}

.sidebar {
  width: 280px;
  display: flex;
  flex-direction: column;
  gap: 16px;
  flex-shrink: 0;
  
  .sidebar-section {
    background: rgba(13, 35, 57, 0.85);
    border: 1px solid rgba(102, 126, 234, 0.3);
    border-radius: 12px;
    padding: 16px;
    
    h4 {
      font-size: 14px;
      font-weight: 600;
      color: #fff;
      margin: 0 0 12px 0;
      padding-bottom: 8px;
      border-bottom: 1px solid rgba(102, 126, 234, 0.15);
    }
  }
  
  .nav-list {
    display: flex;
    flex-direction: column;
    gap: 8px;
    
    .nav-item {
      display: flex;
      align-items: center;
      gap: 10px;
      padding: 10px 12px;
      background: rgba(102, 126, 234, 0.05);
      border-radius: 8px;
      cursor: pointer;
      transition: all 0.3s ease;
      
      &:hover {
        background: rgba(102, 126, 234, 0.15);
      }
      
      .el-icon {
        font-size: 18px;
        color: #667eea;
      }
      
      span {
        font-size: 13px;
        color: #c0c4cc;
      }
    }
  }
  
  .knowledge-list {
    display: flex;
    flex-direction: column;
    gap: 8px;
    
    .knowledge-item {
      display: flex;
      flex-direction: column;
      padding: 10px;
      background: rgba(102, 126, 234, 0.05);
      border-radius: 6px;
      cursor: pointer;
      
      &:hover {
        background: rgba(102, 126, 234, 0.1);
      }
      
      .knowledge-title {
        font-size: 12px;
        color: #fff;
      }
      
      .knowledge-category {
        font-size: 11px;
        color: #909399;
        margin-top: 4px;
      }
    }
  }
  
  .usage-stats {
    display: flex;
    flex-direction: column;
    gap: 10px;
    
    .usage-item {
      display: flex;
      justify-content: space-between;
      align-items: center;
      padding: 8px 10px;
      background: rgba(102, 126, 234, 0.05);
      border-radius: 6px;
      
      .usage-label {
        font-size: 12px;
        color: #909399;
      }
      
      .usage-value {
        font-size: 14px;
        font-weight: 600;
        color: #667eea;
      }
    }
  }
}

@keyframes pulse {
  0%, 100% { opacity: 1; }
  50% { opacity: 0.5; }
}

@keyframes typing {
  0%, 100% { transform: translateY(0); }
  50% { transform: translateY(-4px); }
}
</style>
