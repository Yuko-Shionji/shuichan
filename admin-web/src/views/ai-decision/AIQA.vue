<template>
  <div class="ai-qa-page">
    <!-- 顶部通栏 -->
    <div class="top-bar">
      <div class="brand-section">
        <div class="brand-icons">
          <div class="brand-icon ai-icon">
            <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
              <path d="M12 2a10 10 0 1 0 10 10A10 10 0 0 0 12 2z"/>
              <path d="M12 16v-4M12 8h.01"/>
            </svg>
          </div>
        </div>
        <div class="brand-text">
          <div class="brand-title">AI水产养殖智能问答系统</div>
          <div class="brand-subtitle">基于DeepSeek大模型 · 多角色智能服务</div>
        </div>
      </div>
      
      <!-- 角色切换按钮组 -->
      <div class="role-switcher">
        <button 
          v-for="role in roles" 
          :key="role.value" 
          class="role-btn"
          :class="{ active: currentRole === role.value }"
          @click="switchRole(role.value)">
          <span class="role-icon">{{ role.icon }}</span>
          <span class="role-name">{{ role.label }}</span>
        </button>
      </div>
      
      <!-- 顶部操作按钮组 -->
      <div class="top-actions">
        <div class="status-indicator">
          <span class="status-dot" :class="{ online: isOnline }"></span>
          <span class="status-text">{{ isOnline ? 'DeepSeek在线' : '离线模式' }}</span>
        </div>
        <button class="btn btn-outline-danger" @click="clearChat" title="清空所有对话记录">
          <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
            <path d="M3 6h18M19 6v14a2 2 0 0 1-2 2H7a2 2 0 0 1-2-2V6m3 0V4a2 2 0 0 1 2-2h4a2 2 0 0 1 2 2v2"/>
          </svg>
          <span>清空对话</span>
        </button>
        <button class="btn btn-outline-info" @click="exportChat" title="导出对话记录">
          <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
            <path d="M21 15v4a2 2 0 0 1-2 2H5a2 2 0 0 1-2-2v-4"/>
            <polyline points="7 10 12 15 17 10"/>
            <line x1="12" y1="15" x2="12" y2="3"/>
          </svg>
          <span>导出</span>
        </button>
        <button class="btn btn-outline-primary" @click="showSettings = true" title="系统设置">
          <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
            <circle cx="12" cy="12" r="3"/>
            <path d="M19.4 15a1.65 1.65 0 0 0 .33 1.82l.06.06a2 2 0 0 1 0 2.83 2 2 0 0 1-2.83 0l-.06-.06a1.65 1.65 0 0 0-1.82-.33 1.65 1.65 0 0 0-1 1.51V21a2 2 0 0 1-2 2 2 2 0 0 1-2-2v-.09A1.65 1.65 0 0 0 9 19.4a1.65 1.65 0 0 0-1.82.33l-.06.06a2 2 0 0 1-2.83 0 2 2 0 0 1 0-2.83l.06-.06a1.65 1.65 0 0 0 .33-1.82 1.65 1.65 0 0 0-1.51-1H3a2 2 0 0 1-2-2 2 2 0 0 1 2-2h.09A1.65 1.65 0 0 0 4.6 9a1.65 1.65 0 0 0-.33-1.82l-.06-.06a2 2 0 0 1 0-2.83 2 2 0 0 1 2.83 0l.06.06a1.65 1.65 0 0 0 1.82.33H9a1.65 1.65 0 0 0 1-1.51V3a2 2 0 0 1 2-2 2 2 0 0 1 2 2v.09a1.65 1.65 0 0 0 1 1.51 1.65 1.65 0 0 0 1.82-.33l.06-.06a2 2 0 0 1 2.83 0 2 2 0 0 1 0 2.83l-.06.06a1.65 1.65 0 0 0-.33 1.82V9a1.65 1.65 0 0 0 1.51 1H21a2 2 0 0 1 2 2 2 2 0 0 1-2 2h-.09a1.65 1.65 0 0 0-1.51 1z"/>
          </svg>
          <span>设置</span>
        </button>
      </div>
    </div>

    <!-- 主布局 -->
    <div class="main-layout">
      <!-- 左侧面板 -->
      <div class="left-panel">
        <!-- 角色服务说明 -->
        <div class="role-info-card">
          <div class="role-header">
            <span class="role-badge" :style="{ background: currentRoleInfo.color }">
              {{ currentRoleInfo.icon }}
            </span>
            <div class="role-title">{{ currentRoleInfo.label }}</div>
          </div>
          <div class="role-description">{{ currentRoleInfo.description }}</div>
          <div class="role-features">
            <div class="feature-item" v-for="(feature, index) in currentRoleInfo.features" :key="index">
              <span class="feature-icon">✓</span>
              <span class="feature-text">{{ feature }}</span>
            </div>
          </div>
        </div>

        <!-- 快捷问题 -->
        <div class="quick-questions-card">
          <div class="card-header">
            <div class="card-title">
              <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                <circle cx="12" cy="12" r="10"/>
                <path d="M9.09 9a3 3 0 0 1 5.83 1c0 2-3 3-3 3"/>
                <line x1="12" y1="17" x2="12.01" y2="17"/>
              </svg>
              常见问题
            </div>
            <button class="btn-refresh" @click="refreshQuestions" title="刷新问题列表">
              <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                <path d="M23 4v6h-6M1 20v-6h6"/>
                <path d="M3.51 9a9 9 0 0 1 14.85-3.36L23 10M1 14l4.64 4.36A9 9 0 0 0 20.49 15"/>
              </svg>
            </button>
          </div>
          <div class="quick-questions-list">
            <button 
              class="quick-question-btn" 
              v-for="(question, index) in quickQuestions" 
              :key="index"
              @click="selectQuestion(question)">
              <span class="question-index">{{ index + 1 }}</span>
              <span class="question-text">{{ question }}</span>
              <svg class="question-arrow" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                <polyline points="9 18 15 12 9 6"/>
              </svg>
            </button>
          </div>
        </div>

        <!-- 知识库 -->
        <div class="knowledge-card">
          <div class="card-header">
            <div class="card-title">
              <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                <path d="M4 19.5A2.5 2.5 0 0 1 6.5 17H20"/>
                <path d="M6.5 2H20v20H6.5A2.5 2.5 0 0 1 4 19.5v-15A2.5 2.5 0 0 1 6.5 2z"/>
              </svg>
              养殖知识库
            </div>
          </div>
          <div class="knowledge-categories">
            <button 
              class="knowledge-btn" 
              v-for="cat in knowledgeCategories" 
              :key="cat.name"
              @click="queryKnowledge(cat)">
              <span class="knowledge-icon">{{ cat.icon }}</span>
              <span class="knowledge-name">{{ cat.name }}</span>
            </button>
          </div>
        </div>
      </div>

      <!-- 中间聊天区域 -->
      <div class="chat-panel">
        <div class="chat-messages" ref="messagesContainer">
          <!-- 欢迎消息 -->
          <div class="welcome-message" v-if="messages.length === 0">
            <div class="welcome-icon">🤖</div>
            <div class="welcome-title">欢迎使用AI水产养殖智能问答系统</div>
            <div class="welcome-subtitle">我是基于DeepSeek大模型开发的智能助手，可以为您提供专业的养殖指导服务</div>
            <div class="welcome-actions">
              <button 
                class="welcome-action-btn" 
                v-for="(action, index) in welcomeActions" 
                :key="index"
                @click="executeWelcomeAction(action)">
                <span class="action-icon">{{ action.icon }}</span>
                <span class="action-text">{{ action.text }}</span>
              </button>
            </div>
            <div class="welcome-tips">
              <div class="tip-item" v-for="(tip, index) in welcomeTips" :key="index">
                <span class="tip-icon">💡</span>
                <span class="tip-text">{{ tip }}</span>
              </div>
            </div>
          </div>

          <!-- 消息列表 -->
          <div 
            v-for="(message, index) in messages" 
            :key="index" 
            class="message-item"
            :class="message.role">
            <div class="message-avatar">
              <span v-if="message.role === 'user'">👤</span>
              <span v-else>🤖</span>
            </div>
            <div class="message-content">
              <div class="message-header">
                <span class="message-role">{{ message.role === 'user' ? '您' : 'AI助手' }}</span>
                <span class="message-time">{{ formatTime(message.timestamp) }}</span>
                <span v-if="message.source" class="message-source" :class="message.source">
                  {{ message.source === 'pre-generated' ? '⚡ 即时' : message.source === 'cache' ? '⚡ 缓存' : '🌐 API' }}
                  <span v-if="message.responseTime" class="response-time">{{ message.responseTime }}s</span>
                </span>
              </div>
              <div class="message-text" v-html="formatMessage(message.content)"></div>
              <div class="message-actions" v-if="message.role === 'assistant'">
                <button class="msg-action-btn copy-btn" @click="copyMessage(message.content)" title="复制内容">
                  <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                    <rect x="9" y="9" width="13" height="13" rx="2" ry="2"/>
                    <path d="M5 15H4a2 2 0 0 1-2-2V4a2 2 0 0 1 2-2h9a2 2 0 0 1 2 2v1"/>
                  </svg>
                  <span>复制</span>
                </button>
                <button class="msg-action-btn regenerate-btn" @click="regenerate(index)" title="重新生成回答">
                  <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                    <path d="M23 4v6h-6M1 20v-6h6"/>
                    <path d="M3.51 9a9 9 0 0 1 14.85-3.36L23 10M1 14l4.64 4.36A9 9 0 0 0 20.49 15"/>
                  </svg>
                  <span>重新生成</span>
                </button>
                <button class="msg-action-btn like-btn" @click="likeMessage(index)" title="有帮助">
                  <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                    <path d="M14 9V5a3 3 0 0 0-3-3l-4 9v11h11.28a2 2 0 0 0 2-1.7l1.38-9a2 2 0 0 0-2-2.3zM7 22H4a2 2 0 0 1-2-2v-7a2 2 0 0 1 2-2h3"/>
                  </svg>
                  <span>有帮助</span>
                </button>
                <button class="msg-action-btn dislike-btn" @click="dislikeMessage(index)" title="需改进">
                  <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                    <path d="M10 15v4a3 3 0 0 0 3 3l4-9V2H5.72a2 2 0 0 0-2 1.7l-1.38 9a2 2 0 0 0 2 2.3zm7-13h2.67A2.31 2.31 0 0 1 22 4v7a2.31 2.31 0 0 1-2.33 2H17"/>
                  </svg>
                  <span>需改进</span>
                </button>
              </div>
            </div>
          </div>

          <!-- 加载状态 -->
          <div class="loading-message" v-if="isLoading">
            <div class="loading-avatar">🤖</div>
            <div class="loading-content">
              <div class="loading-dots">
                <span></span><span></span><span></span>
              </div>
              <div class="loading-text">正在思考中...</div>
            </div>
          </div>
        </div>

        <!-- 输入区域 -->
        <div class="chat-input-area">
          <div class="input-toolbar">
            <button class="toolbar-btn" @click="insertTemplate('water')" title="插入水质检测模板">
              <span>💧</span> 水质检测
            </button>
            <button class="toolbar-btn" @click="insertTemplate('feed')" title="插入投喂建议模板">
              <span>🐟</span> 投喂建议
            </button>
            <button class="toolbar-btn" @click="insertTemplate('disease')" title="插入病害诊断模板">
              <span>🏥</span> 病害诊断
            </button>
            <button class="toolbar-btn" @click="insertTemplate('market')" title="插入市场分析模板">
              <span>📈</span> 市场分析
            </button>
          </div>
          <div class="input-wrapper">
            <textarea 
              ref="inputRef"
              v-model="inputMessage"
              placeholder="请输入您的问题，例如：今天应该投喂多少饲料？"
              @keydown.enter.exact.prevent="sendMessage"
              @keydown.enter.ctrl="sendMessage"
              rows="3"></textarea>
            <div class="input-actions">
              <div class="input-tips">
                <kbd>Ctrl</kbd> + <kbd>Enter</kbd> 发送
              </div>
              <div class="input-buttons">
                <button class="btn btn-ghost" @click="voiceInput" title="语音输入">
                  <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                    <path d="M12 1a3 3 0 0 0-3 3v8a3 3 0 0 0 6 0V4a3 3 0 0 0-3-3z"/>
                    <path d="M19 10v2a7 7 0 0 1-14 0v-2"/>
                    <line x1="12" y1="19" x2="12" y2="23"/>
                    <line x1="8" y1="23" x2="16" y2="23"/>
                  </svg>
                </button>
                <button class="btn btn-ghost" @click="attachFile" title="上传附件">
                  <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                    <path d="M21.44 11.05l-9.19 9.19a6 6 0 0 1-8.49-8.49l9.19-9.19a4 4 0 0 1 5.66 5.66l-9.2 9.19a2 2 0 0 1-2.83-2.83l8.49-8.48"/>
                  </svg>
                </button>
                <button class="btn btn-primary send-btn" @click="sendMessage" :disabled="isLoading || !inputMessage.trim()">
                  <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                    <line x1="22" y1="2" x2="11" y2="13"/>
                    <polygon points="22 2 15 22 11 13 2 9 22 2"/>
                  </svg>
                  <span>发送</span>
                </button>
              </div>
            </div>
          </div>
        </div>
      </div>

      <!-- 右侧面板 -->
      <div class="right-panel">
        <!-- 智能推荐 -->
        <div class="recommendation-card">
          <div class="card-header">
            <div class="card-title">
              <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                <polygon points="12 2 15.09 8.26 22 9.27 17 14.14 18.18 21.02 12 17.77 5.82 21.02 7 14.14 2 9.27 8.91 8.26 12 2"/>
              </svg>
              智能推荐
            </div>
            <button class="btn-refresh" @click="refreshRecommendations" title="刷新推荐">
              <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                <path d="M23 4v6h-6M1 20v-6h6"/>
                <path d="M3.51 9a9 9 0 0 1 14.85-3.36L23 10M1 14l4.64 4.36A9 9 0 0 0 20.49 15"/>
              </svg>
            </button>
          </div>
          <div class="recommendation-list">
            <div 
              class="recommendation-item" 
              v-for="(rec, index) in recommendations" 
              :key="index"
              :class="rec.type">
              <div class="rec-icon">{{ rec.icon }}</div>
              <div class="rec-content">
                <div class="rec-title">{{ rec.title }}</div>
                <div class="rec-desc">{{ rec.description }}</div>
              </div>
              <button class="rec-action-btn" @click="applyRecommendation(rec)">
                {{ rec.action }}
              </button>
            </div>
          </div>
        </div>

        <!-- 今日农事 -->
        <div class="daily-tasks-card">
          <div class="card-header">
            <div class="card-title">
              <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                <rect x="3" y="4" width="18" height="18" rx="2" ry="2"/>
                <line x1="16" y1="2" x2="16" y2="6"/>
                <line x1="8" y1="2" x2="8" y2="6"/>
                <line x1="3" y1="10" x2="21" y2="10"/>
              </svg>
              今日农事建议
            </div>
            <button class="btn-add" @click="addTask" title="添加任务">
              <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                <line x1="12" y1="5" x2="12" y2="19"/>
                <line x1="5" y1="12" x2="19" y2="12"/>
              </svg>
            </button>
          </div>
          <div class="tasks-list">
            <div class="task-item" v-for="(task, index) in dailyTasks" :key="index">
              <button class="task-check" @click="toggleTask(index)" :class="{ done: task.done }">
                <svg v-if="task.done" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="3">
                  <polyline points="20 6 9 17 4 12"/>
                </svg>
              </button>
              <div class="task-content" :class="{ done: task.done }">
                <div class="task-title">{{ task.title }}</div>
                <div class="task-time">{{ task.time }}</div>
              </div>
              <div class="task-priority" :class="task.priority">{{ task.priority }}</div>
            </div>
          </div>
        </div>

        <!-- 数据概览 -->
        <div class="data-overview-card">
          <div class="card-header">
            <div class="card-title">
              <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                <line x1="18" y1="20" x2="18" y2="10"/>
                <line x1="12" y1="20" x2="12" y2="4"/>
                <line x1="6" y1="20" x2="6" y2="14"/>
              </svg>
              服务统计
            </div>
            <button class="btn-detail" @click="showStatsDetail" title="查看详情">
              <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                <circle cx="12" cy="12" r="10"/>
                <line x1="12" y1="16" x2="12" y2="12"/>
                <line x1="12" y1="8" x2="12.01" y2="8"/>
              </svg>
            </button>
          </div>
          <div class="stats-grid">
            <div class="stat-item">
              <div class="stat-value">{{ stats.totalQueries }}</div>
              <div class="stat-label">今日问答</div>
            </div>
            <div class="stat-item">
              <div class="stat-value">{{ stats.satisfaction }}%</div>
              <div class="stat-label">满意度</div>
            </div>
            <div class="stat-item">
              <div class="stat-value">{{ stats.responseTime }}s</div>
              <div class="stat-label">响应时间</div>
            </div>
            <div class="stat-item">
              <div class="stat-value">{{ stats.accuracy }}%</div>
              <div class="stat-label">准确率</div>
            </div>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted, nextTick } from 'vue'
import { ElMessage } from 'element-plus'
import deepseekService from '@/services/deepseek'

const currentRole = ref('farmer')
const inputMessage = ref('')
const messages = ref([])
const isLoading = ref(false)
const messagesContainer = ref(null)
const inputRef = ref(null)
const isOnline = ref(true)
const showSettings = ref(false)

const roles = [
  { 
    value: 'farmer', 
    label: '养殖户', 
    icon: '👨‍🌾',
    color: '#10B981',
    description: '从"靠天吃饭"到"AI护航"，提供精准养殖指导',
    features: ['投喂管理建议', '水质调控指导', '病害防治方案', '市场行情分析']
  },
  { 
    value: 'expert', 
    label: '专家', 
    icon: '👨‍🔬',
    color: '#6366F1',
    description: '从"经验依赖"到"数据驱动"，辅助科学决策',
    features: ['深度数据分析', '专业诊断支持', '研究成果整合', '远程指导服务']
  },
  { 
    value: 'service', 
    label: '服务商', 
    icon: '🏢',
    color: '#F59E0B',
    description: '从"广撒网"到"精准服务"，优化服务配置',
    features: ['客户画像分析', '精准营销策略', '资源配置优化', '客户管理建议']
  },
  { 
    value: 'government', 
    label: '政府', 
    icon: '🏛️',
    color: '#EF4444',
    description: '从"被动响应"到"智慧调控"，支持产业监管',
    features: ['产业数据统计', '政策效果评估', '风险预警监测', '监管决策支持']
  }
]

const currentRoleInfo = computed(() => {
  return roles.find(r => r.value === currentRole.value) || roles[0]
})

const quickQuestions = computed(() => {
  return deepseekService.generateQuickQuestions(currentRole.value)
})

const knowledgeCategories = [
  { name: '水质管理', icon: '💧', query: '水质管理的关键要点和标准是什么？' },
  { name: '投喂技术', icon: '🐟', query: '科学投喂的原则和方法有哪些？' },
  { name: '病害防治', icon: '🏥', query: '常见鱼病的预防和治疗方法？' },
  { name: '环境调控', icon: '🌡️', query: '养殖环境调控的技术要点？' },
  { name: '市场分析', icon: '📈', query: '当前水产市场行情分析？' },
  { name: '政策法规', icon: '📋', query: '水产养殖相关政策法规解读？' }
]

const welcomeActions = [
  { icon: '💧', text: '水质检测', action: 'water' },
  { icon: '🐟', text: '投喂建议', action: 'feed' },
  { icon: '🏥', text: '病害诊断', action: 'disease' },
  { icon: '📈', text: '市场分析', action: 'market' }
]

const welcomeTips = computed(() => {
  const tips = {
    farmer: ['询问投喂量和频率', '了解水质管理方法', '获取病害防治建议'],
    expert: ['分析水质监测数据', '诊断鱼病症状', '制定养殖方案'],
    service: ['分析客户需求', '优化服务策略', '拓展市场渠道'],
    government: ['查看产业数据', '评估政策效果', '监测风险预警']
  }
  return tips[currentRole.value] || tips.farmer
})

const recommendations = ref([
  { type: 'feed', icon: '🐟', title: '投喂建议', description: '今日水温适宜，建议增加投喂量5%', action: '查看详情' },
  { type: 'water', icon: '💧', title: '水质预警', description: 'A区pH值偏高，建议换水处理', action: '立即处理' },
  { type: 'disease', icon: '🏥', title: '防疫提醒', description: '春季病害高发期，建议预防性消毒', action: '执行方案' }
])

const dailyTasks = ref([
  { title: '早间投喂', time: '06:00-07:00', priority: '高', done: false },
  { title: '水质检测', time: '08:00-09:00', priority: '高', done: false },
  { title: '设备巡检', time: '10:00-11:00', priority: '中', done: false },
  { title: '午间投喂', time: '12:00-13:00', priority: '高', done: false },
  { title: '数据记录', time: '15:00-16:00', priority: '低', done: false }
])

const stats = reactive({
  totalQueries: 156,
  satisfaction: 94,
  responseTime: 1.2,
  accuracy: 92
})

const switchRole = (role) => {
  currentRole.value = role
  messages.value = []
  ElMessage.success(`已切换到${roles.find(r => r.value === role)?.label}模式`)
}

const sendMessage = async () => {
  if (!inputMessage.value.trim() || isLoading.value) return

  const userMessage = {
    role: 'user',
    content: inputMessage.value.trim(),
    timestamp: Date.now()
  }
  messages.value.push(userMessage)
  inputMessage.value = ''

  await nextTick()
  scrollToBottom()

  isLoading.value = true
  const startTime = Date.now()

  try {
    const result = await deepseekService.chat(
      messages.value.map(m => ({ role: m.role, content: m.content })),
      currentRole.value
    )

    const responseTime = ((Date.now() - startTime) / 1000).toFixed(2)

    if (result.success) {
      const assistantMessage = {
        role: 'assistant',
        content: result.content,
        timestamp: Date.now(),
        cached: result.cached,
        source: result.source,
        responseTime: responseTime
      }
      messages.value.push(assistantMessage)
      stats.totalQueries++

      // 更新平均响应时间
      stats.responseTime = ((parseFloat(stats.responseTime) * (stats.totalQueries - 1) + parseFloat(responseTime)) / stats.totalQueries).toFixed(1)

      // 显示缓存提示
      if (result.source === 'pre-generated') {
        ElMessage.success('⚡ 即时响应（预生成回答）')
      } else if (result.source === 'cache') {
        ElMessage.success('⚡ 快速响应（缓存）')
      }
    } else {
      ElMessage.error(`AI服务暂时不可用: ${result.error || '请稍后重试'}`)
      const assistantMessage = {
        role: 'assistant',
        content: result.content,
        timestamp: Date.now()
      }
      messages.value.push(assistantMessage)
    }
  } catch (error) {
    console.error('Chat error:', error)
    ElMessage.error(`获取回答失败: ${error.message || '请稍后重试'}`)
  } finally {
    isLoading.value = false
    await nextTick()
    scrollToBottom()
  }
}

const selectQuestion = (question) => {
  inputMessage.value = question
  inputRef.value?.focus()
}

const queryKnowledge = (cat) => {
  inputMessage.value = cat.query
  sendMessage()
}

const executeWelcomeAction = (action) => {
  const templates = {
    water: '请帮我分析当前水质状况，pH值为7.8，溶解氧为6.5mg/L，水温26°C，氨氮0.01mg/L。',
    feed: '请根据当前水温26°C和鱼群生长阶段，给出今日投喂建议。',
    disease: '鱼群出现食欲下降、游动缓慢的症状，请帮我诊断可能的原因和治疗方案。',
    market: '请分析当前广东省水产市场价格走势，并给出销售建议。'
  }
  inputMessage.value = templates[action.action] || ''
  sendMessage()
}

const insertTemplate = (type) => {
  const templates = {
    water: '请帮我分析水质数据：',
    feed: '请给出投喂建议：',
    disease: '请诊断病害症状：',
    market: '请分析市场行情：'
  }
  inputMessage.value = templates[type] || ''
  inputRef.value?.focus()
}

const copyMessage = (content) => {
  navigator.clipboard.writeText(content)
  ElMessage.success('已复制到剪贴板')
}

const regenerate = async (index) => {
  if (index < 1) return
  const userMessage = messages.value[index - 1]
  if (userMessage.role !== 'user') return

  messages.value = messages.value.slice(0, index)
  inputMessage.value = userMessage.content
  await sendMessage()
}

const likeMessage = (index) => {
  ElMessage.success('感谢您的反馈！')
}

const dislikeMessage = (index) => {
  ElMessage.info('我们会持续改进')
}

const clearChat = () => {
  messages.value = []
  ElMessage.success('对话已清空')
}

const exportChat = () => {
  const content = messages.value.map(m => 
    `[${formatTime(m.timestamp)}] ${m.role === 'user' ? '用户' : 'AI'}: ${m.content}`
  ).join('\n\n')
  
  const blob = new Blob([content], { type: 'text/plain;charset=utf-8' })
  const url = URL.createObjectURL(blob)
  const a = document.createElement('a')
  a.href = url
  a.download = `AI对话记录_${new Date().toLocaleDateString()}.txt`
  a.click()
  URL.revokeObjectURL(url)
  ElMessage.success('对话记录已导出')
}

const voiceInput = () => {
  ElMessage.info('语音输入功能开发中...')
}

const attachFile = () => {
  ElMessage.info('附件上传功能开发中...')
}

const refreshQuestions = () => {
  ElMessage.success('问题列表已刷新')
}

const refreshRecommendations = () => {
  ElMessage.success('推荐已刷新')
}

const addTask = () => {
  ElMessage.info('添加任务功能开发中...')
}

const showStatsDetail = () => {
  ElMessage.info('统计详情功能开发中...')
}

const toggleTask = (index) => {
  dailyTasks.value[index].done = !dailyTasks.value[index].done
}

const applyRecommendation = (rec) => {
  inputMessage.value = `请详细说明${rec.title}的具体操作方法`
  sendMessage()
}

const formatTime = (timestamp) => {
  return new Date(timestamp).toLocaleTimeString('zh-CN', {
    hour: '2-digit',
    minute: '2-digit'
  })
}

// XSS 过滤函数 - 防止恶意脚本注入
const escapeHtml = (unsafe) => {
  return unsafe
    .replace(/&/g, '&amp;')
    .replace(/</g, '&lt;')
    .replace(/>/g, '&gt;')
    .replace(/"/g, '&quot;')
    .replace(/'/g, '&#039;')
}

const formatMessage = (content) => {
  // 先进行XSS过滤，然后格式化
  const escaped = escapeHtml(content)
  return escaped
    .replace(/\n/g, '<br>')
    .replace(/\*\*(.*?)\*\*/g, '<strong>$1</strong>')
    .replace(/\*(.*?)\*/g, '<em>$1</em>')
}

const scrollToBottom = () => {
  if (messagesContainer.value) {
    messagesContainer.value.scrollTop = messagesContainer.value.scrollHeight
  }
}

onMounted(() => {
  inputRef.value?.focus()
})
</script>

<style scoped>
.ai-qa-page {
  width: 100%;
  height: 100vh;
  background: linear-gradient(135deg, #0F172A 0%, #1E293B 100%);
  display: flex;
  flex-direction: column;
  overflow: hidden;
  font-family: 'PingFang SC', 'Microsoft YaHei', sans-serif;
}

/* 顶部通栏 */
.top-bar {
  height: 64px;
  background: rgba(30, 41, 59, 0.95);
  border-bottom: 1px solid rgba(99, 102, 241, 0.2);
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 0 24px;
  flex-shrink: 0;
  backdrop-filter: blur(10px);
}

.brand-section {
  display: flex;
  align-items: center;
  gap: 16px;
}

.brand-icon {
  width: 40px;
  height: 40px;
  border-radius: 10px;
  background: linear-gradient(135deg, #6366F1, #8B5CF6);
  display: flex;
  align-items: center;
  justify-content: center;
}

.brand-icon svg {
  width: 24px;
  height: 24px;
  color: #fff;
}

.brand-title {
  font-size: 18px;
  font-weight: 600;
  color: #fff;
}

.brand-subtitle {
  font-size: 12px;
  color: #94A3B8;
  margin-top: 2px;
}

/* 角色切换按钮组 */
.role-switcher {
  display: flex;
  gap: 4px;
  background: rgba(15, 23, 42, 0.5);
  border-radius: 12px;
  padding: 4px;
}

.role-btn {
  display: flex;
  align-items: center;
  gap: 6px;
  padding: 10px 18px;
  border-radius: 8px;
  border: none;
  background: transparent;
  cursor: pointer;
  transition: all 0.3s cubic-bezier(0.4, 0, 0.2, 1);
  position: relative;
  overflow: hidden;
}

.role-btn::before {
  content: '';
  position: absolute;
  inset: 0;
  background: linear-gradient(135deg, #6366F1, #8B5CF6);
  opacity: 0;
  transition: opacity 0.3s ease;
}

.role-btn:hover {
  background: rgba(99, 102, 241, 0.1);
}

.role-btn:hover .role-name {
  color: #A5B4FC;
}

.role-btn.active::before {
  opacity: 1;
}

.role-btn.active .role-icon,
.role-btn.active .role-name {
  color: #fff;
  position: relative;
  z-index: 1;
}

.role-icon {
  font-size: 18px;
  transition: transform 0.3s ease;
}

.role-btn:hover .role-icon {
  transform: scale(1.1);
}

.role-name {
  font-size: 13px;
  color: #94A3B8;
  font-weight: 500;
  transition: color 0.3s ease;
}

/* 顶部操作按钮 */
.top-actions {
  display: flex;
  align-items: center;
  gap: 12px;
}

.status-indicator {
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 6px 12px;
  background: rgba(16, 185, 129, 0.1);
  border-radius: 20px;
}

.status-dot {
  width: 8px;
  height: 8px;
  border-radius: 50%;
  background: #64748B;
  transition: background 0.3s ease;
}

.status-dot.online {
  background: #10B981;
  animation: pulse 2s ease-in-out infinite;
}

@keyframes pulse {
  0%, 100% { opacity: 1; box-shadow: 0 0 0 0 rgba(16, 185, 129, 0.4); }
  50% { opacity: 0.8; box-shadow: 0 0 0 8px rgba(16, 185, 129, 0); }
}

.status-text {
  font-size: 12px;
  color: #10B981;
}

/* 通用按钮样式 */
.btn {
  display: inline-flex;
  align-items: center;
  gap: 6px;
  padding: 8px 16px;
  border-radius: 8px;
  font-size: 13px;
  font-weight: 500;
  cursor: pointer;
  transition: all 0.3s cubic-bezier(0.4, 0, 0.2, 1);
  border: 1px solid transparent;
  position: relative;
  overflow: hidden;
}

.btn svg {
  width: 16px;
  height: 16px;
  flex-shrink: 0;
}

.btn::after {
  content: '';
  position: absolute;
  inset: 0;
  background: linear-gradient(135deg, rgba(255,255,255,0.1), transparent);
  opacity: 0;
  transition: opacity 0.3s ease;
}

.btn:hover::after {
  opacity: 1;
}

.btn:active {
  transform: scale(0.98);
}

.btn-outline-danger {
  background: rgba(239, 68, 68, 0.1);
  border-color: rgba(239, 68, 68, 0.3);
  color: #EF4444;
}

.btn-outline-danger:hover {
  background: rgba(239, 68, 68, 0.2);
  border-color: #EF4444;
  box-shadow: 0 4px 12px rgba(239, 68, 68, 0.3);
}

.btn-outline-info {
  background: rgba(59, 130, 246, 0.1);
  border-color: rgba(59, 130, 246, 0.3);
  color: #3B82F6;
}

.btn-outline-info:hover {
  background: rgba(59, 130, 246, 0.2);
  border-color: #3B82F6;
  box-shadow: 0 4px 12px rgba(59, 130, 246, 0.3);
}

.btn-outline-primary {
  background: rgba(99, 102, 241, 0.1);
  border-color: rgba(99, 102, 241, 0.3);
  color: #A5B4FC;
}

.btn-outline-primary:hover {
  background: rgba(99, 102, 241, 0.2);
  border-color: #6366F1;
  box-shadow: 0 4px 12px rgba(99, 102, 241, 0.3);
}

.btn-ghost {
  background: transparent;
  border: none;
  color: #94A3B8;
  padding: 8px;
}

.btn-ghost:hover {
  background: rgba(99, 102, 241, 0.1);
  color: #A5B4FC;
}

.btn-primary {
  background: linear-gradient(135deg, #6366F1, #8B5CF6);
  border: none;
  color: #fff;
}

.btn-primary:hover:not(:disabled) {
  box-shadow: 0 4px 16px rgba(99, 102, 241, 0.4);
  transform: translateY(-1px);
}

.btn-primary:disabled {
  opacity: 0.5;
  cursor: not-allowed;
}

/* 主布局 */
.main-layout {
  flex: 1;
  display: flex;
  gap: 16px;
  padding: 16px;
  overflow: hidden;
}

/* 左侧面板 */
.left-panel {
  width: 280px;
  display: flex;
  flex-direction: column;
  gap: 12px;
  flex-shrink: 0;
}

.role-info-card {
  background: rgba(30, 41, 59, 0.8);
  border: 1px solid rgba(99, 102, 241, 0.2);
  border-radius: 12px;
  padding: 16px;
}

.role-header {
  display: flex;
  align-items: center;
  gap: 12px;
  margin-bottom: 12px;
}

.role-badge {
  width: 40px;
  height: 40px;
  border-radius: 10px;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 20px;
}

.role-title {
  font-size: 16px;
  font-weight: 600;
  color: #fff;
}

.role-description {
  font-size: 12px;
  color: #94A3B8;
  line-height: 1.5;
  margin-bottom: 12px;
}

.role-features {
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.feature-item {
  display: flex;
  align-items: center;
  gap: 8px;
}

.feature-icon {
  color: #10B981;
  font-size: 12px;
}

.feature-text {
  font-size: 12px;
  color: #CBD5E1;
}

/* 卡片通用样式 */
.quick-questions-card,
.knowledge-card,
.recommendation-card,
.daily-tasks-card,
.data-overview-card {
  background: rgba(30, 41, 59, 0.8);
  border: 1px solid rgba(99, 102, 241, 0.2);
  border-radius: 12px;
  padding: 16px;
  flex: 1;
  overflow: hidden;
  display: flex;
  flex-direction: column;
}

.card-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 12px;
}

.card-title {
  display: flex;
  align-items: center;
  gap: 8px;
  font-size: 14px;
  font-weight: 600;
  color: #fff;
}

.card-title svg {
  width: 18px;
  height: 18px;
  color: #6366F1;
}

/* 刷新按钮 */
.btn-refresh,
.btn-add,
.btn-detail {
  width: 28px;
  height: 28px;
  border-radius: 6px;
  border: none;
  background: rgba(99, 102, 241, 0.1);
  color: #A5B4FC;
  cursor: pointer;
  display: flex;
  align-items: center;
  justify-content: center;
  transition: all 0.3s ease;
}

.btn-refresh:hover,
.btn-add:hover,
.btn-detail:hover {
  background: rgba(99, 102, 241, 0.2);
  color: #fff;
  transform: rotate(180deg);
}

.btn-add:hover {
  transform: rotate(90deg);
}

.btn-detail:hover {
  transform: scale(1.1);
}

.btn-refresh svg,
.btn-add svg,
.btn-detail svg {
  width: 14px;
  height: 14px;
}

/* 快捷问题按钮 */
.quick-questions-list {
  display: flex;
  flex-direction: column;
  gap: 8px;
  overflow-y: auto;
  flex: 1;
}

.quick-question-btn {
  display: flex;
  align-items: center;
  gap: 10px;
  padding: 12px 14px;
  background: rgba(15, 23, 42, 0.5);
  border: 1px solid transparent;
  border-radius: 8px;
  cursor: pointer;
  transition: all 0.3s cubic-bezier(0.4, 0, 0.2, 1);
  text-align: left;
  width: 100%;
}

.quick-question-btn:hover {
  background: rgba(99, 102, 241, 0.1);
  border-color: rgba(99, 102, 241, 0.3);
  transform: translateX(4px);
}

.question-index {
  width: 20px;
  height: 20px;
  border-radius: 4px;
  background: rgba(99, 102, 241, 0.2);
  color: #A5B4FC;
  font-size: 11px;
  font-weight: 600;
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
}

.quick-question-btn:hover .question-index {
  background: #6366F1;
  color: #fff;
}

.question-text {
  flex: 1;
  font-size: 12px;
  color: #CBD5E1;
  line-height: 1.4;
}

.question-arrow {
  width: 14px;
  height: 14px;
  color: #64748B;
  opacity: 0;
  transform: translateX(-4px);
  transition: all 0.3s ease;
}

.quick-question-btn:hover .question-arrow {
  opacity: 1;
  transform: translateX(0);
  color: #A5B4FC;
}

/* 知识库按钮 */
.knowledge-categories {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 8px;
}

.knowledge-btn {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 6px;
  padding: 14px 10px;
  background: rgba(15, 23, 42, 0.5);
  border: 1px solid transparent;
  border-radius: 8px;
  cursor: pointer;
  transition: all 0.3s cubic-bezier(0.4, 0, 0.2, 1);
}

.knowledge-btn:hover {
  background: rgba(99, 102, 241, 0.1);
  border-color: rgba(99, 102, 241, 0.3);
  transform: translateY(-2px);
}

.knowledge-icon {
  font-size: 22px;
  transition: transform 0.3s ease;
}

.knowledge-btn:hover .knowledge-icon {
  transform: scale(1.2);
}

.knowledge-name {
  font-size: 11px;
  color: #94A3B8;
  transition: color 0.3s ease;
}

.knowledge-btn:hover .knowledge-name {
  color: #CBD5E1;
}

/* 中间聊天区域 */
.chat-panel {
  flex: 1;
  display: flex;
  flex-direction: column;
  background: rgba(30, 41, 59, 0.8);
  border: 1px solid rgba(99, 102, 241, 0.2);
  border-radius: 12px;
  overflow: hidden;
}

.chat-messages {
  flex: 1;
  overflow-y: auto;
  padding: 20px;
}

/* 欢迎消息 */
.welcome-message {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  height: 100%;
  text-align: center;
  padding: 40px;
}

.welcome-icon {
  font-size: 64px;
  margin-bottom: 20px;
  animation: float 3s ease-in-out infinite;
}

@keyframes float {
  0%, 100% { transform: translateY(0); }
  50% { transform: translateY(-10px); }
}

.welcome-title {
  font-size: 24px;
  font-weight: 600;
  color: #fff;
  margin-bottom: 12px;
}

.welcome-subtitle {
  font-size: 14px;
  color: #94A3B8;
  margin-bottom: 32px;
  max-width: 400px;
}

.welcome-actions {
  display: flex;
  flex-wrap: wrap;
  gap: 12px;
  justify-content: center;
  margin-bottom: 32px;
}

.welcome-action-btn {
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 12px 20px;
  background: rgba(99, 102, 241, 0.1);
  border: 1px solid rgba(99, 102, 241, 0.3);
  border-radius: 10px;
  color: #A5B4FC;
  font-size: 13px;
  cursor: pointer;
  transition: all 0.3s cubic-bezier(0.4, 0, 0.2, 1);
}

.welcome-action-btn:hover {
  background: rgba(99, 102, 241, 0.2);
  border-color: #6366F1;
  transform: translateY(-2px);
  box-shadow: 0 4px 12px rgba(99, 102, 241, 0.3);
}

.action-icon {
  font-size: 18px;
}

.welcome-tips {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.tip-item {
  display: flex;
  align-items: center;
  gap: 10px;
  padding: 12px 20px;
  background: rgba(99, 102, 241, 0.1);
  border-radius: 8px;
  border: 1px solid rgba(99, 102, 241, 0.2);
}

.tip-icon {
  font-size: 18px;
}

.tip-text {
  font-size: 13px;
  color: #CBD5E1;
}

/* 消息样式 */
.message-item {
  display: flex;
  gap: 12px;
  margin-bottom: 20px;
}

.message-item.user {
  flex-direction: row-reverse;
}

.message-avatar {
  width: 36px;
  height: 36px;
  border-radius: 50%;
  background: rgba(99, 102, 241, 0.2);
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 18px;
  flex-shrink: 0;
}

.message-item.user .message-avatar {
  background: rgba(16, 185, 129, 0.2);
}

.message-content {
  max-width: 70%;
  background: rgba(15, 23, 42, 0.5);
  border-radius: 12px;
  padding: 12px 16px;
  border: 1px solid rgba(99, 102, 241, 0.1);
}

.message-item.user .message-content {
  background: rgba(99, 102, 241, 0.2);
  border-color: rgba(99, 102, 241, 0.3);
}

.message-header {
  display: flex;
  align-items: center;
  gap: 12px;
  margin-bottom: 8px;
}

.message-role {
  font-size: 12px;
  font-weight: 600;
  color: #6366F1;
}

.message-item.user .message-role {
  color: #10B981;
}

.message-time {
  font-size: 11px;
  color: #64748B;
}

/* 响应来源标签 */
.message-source {
  font-size: 10px;
  padding: 2px 8px;
  border-radius: 10px;
  font-weight: 500;
  display: flex;
  align-items: center;
  gap: 4px;
}

.message-source.pre-generated {
  background: rgba(245, 158, 11, 0.2);
  color: #F59E0B;
}

.message-source.cache {
  background: rgba(16, 185, 129, 0.2);
  color: #10B981;
}

.message-source.api {
  background: rgba(99, 102, 241, 0.2);
  color: #6366F1;
}

.response-time {
  font-size: 9px;
  opacity: 0.8;
}

.message-text {
  font-size: 14px;
  color: #E2E8F0;
  line-height: 1.6;
}

/* 消息操作按钮 */
.message-actions {
  display: flex;
  gap: 8px;
  margin-top: 12px;
  padding-top: 12px;
  border-top: 1px solid rgba(99, 102, 241, 0.1);
}

.msg-action-btn {
  display: flex;
  align-items: center;
  gap: 4px;
  padding: 6px 12px;
  background: rgba(99, 102, 241, 0.1);
  border: 1px solid rgba(99, 102, 241, 0.2);
  border-radius: 6px;
  color: #94A3B8;
  font-size: 12px;
  cursor: pointer;
  transition: all 0.3s ease;
}

.msg-action-btn svg {
  width: 14px;
  height: 14px;
}

.msg-action-btn:hover {
  background: rgba(99, 102, 241, 0.2);
  color: #fff;
}

.msg-action-btn.like-btn:hover {
  background: rgba(16, 185, 129, 0.2);
  border-color: rgba(16, 185, 129, 0.3);
  color: #10B981;
}

.msg-action-btn.dislike-btn:hover {
  background: rgba(239, 68, 68, 0.2);
  border-color: rgba(239, 68, 68, 0.3);
  color: #EF4444;
}

/* 加载状态 */
.loading-message {
  display: flex;
  gap: 12px;
  margin-bottom: 20px;
}

.loading-avatar {
  width: 36px;
  height: 36px;
  border-radius: 50%;
  background: rgba(99, 102, 241, 0.2);
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 18px;
}

.loading-content {
  background: rgba(15, 23, 42, 0.5);
  border-radius: 12px;
  padding: 16px 20px;
  border: 1px solid rgba(99, 102, 241, 0.1);
}

.loading-dots {
  display: flex;
  gap: 4px;
  margin-bottom: 8px;
}

.loading-dots span {
  width: 8px;
  height: 8px;
  border-radius: 50%;
  background: #6366F1;
  animation: bounce 1.4s ease-in-out infinite both;
}

.loading-dots span:nth-child(1) { animation-delay: -0.32s; }
.loading-dots span:nth-child(2) { animation-delay: -0.16s; }

@keyframes bounce {
  0%, 80%, 100% { transform: scale(0); }
  40% { transform: scale(1); }
}

.loading-text {
  font-size: 12px;
  color: #94A3B8;
}

/* 输入区域 */
.chat-input-area {
  padding: 16px;
  border-top: 1px solid rgba(99, 102, 241, 0.1);
  background: rgba(15, 23, 42, 0.3);
}

.input-toolbar {
  display: flex;
  gap: 8px;
  margin-bottom: 12px;
  flex-wrap: wrap;
}

.toolbar-btn {
  display: flex;
  align-items: center;
  gap: 6px;
  padding: 6px 12px;
  background: rgba(99, 102, 241, 0.1);
  border: 1px solid rgba(99, 102, 241, 0.2);
  border-radius: 6px;
  color: #94A3B8;
  font-size: 12px;
  cursor: pointer;
  transition: all 0.3s ease;
}

.toolbar-btn:hover {
  background: rgba(99, 102, 241, 0.2);
  border-color: #6366F1;
  color: #fff;
}

.input-wrapper {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.input-wrapper textarea {
  width: 100%;
  background: rgba(15, 23, 42, 0.5);
  border: 1px solid rgba(99, 102, 241, 0.2);
  border-radius: 12px;
  padding: 14px 16px;
  font-size: 14px;
  color: #E2E8F0;
  resize: none;
  outline: none;
  transition: all 0.3s ease;
  font-family: inherit;
}

.input-wrapper textarea:focus {
  border-color: #6366F1;
  box-shadow: 0 0 0 3px rgba(99, 102, 241, 0.1);
}

.input-wrapper textarea::placeholder {
  color: #64748B;
}

.input-actions {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.input-tips {
  font-size: 12px;
  color: #64748B;
}

.input-tips kbd {
  display: inline-block;
  padding: 2px 6px;
  background: rgba(99, 102, 241, 0.1);
  border: 1px solid rgba(99, 102, 241, 0.2);
  border-radius: 4px;
  font-size: 11px;
  color: #A5B4FC;
}

.input-buttons {
  display: flex;
  align-items: center;
  gap: 8px;
}

.send-btn {
  padding: 10px 24px;
}

/* 右侧面板 */
.right-panel {
  width: 300px;
  display: flex;
  flex-direction: column;
  gap: 12px;
  flex-shrink: 0;
}

/* 推荐卡片 */
.recommendation-list {
  display: flex;
  flex-direction: column;
  gap: 10px;
}

.recommendation-item {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 12px;
  background: rgba(15, 23, 42, 0.5);
  border-radius: 8px;
  border-left: 3px solid;
  transition: all 0.3s ease;
}

.recommendation-item:hover {
  background: rgba(15, 23, 42, 0.7);
  transform: translateX(4px);
}

.recommendation-item.feed { border-left-color: #10B981; }
.recommendation-item.water { border-left-color: #3B82F6; }
.recommendation-item.disease { border-left-color: #EF4444; }

.rec-icon {
  font-size: 20px;
}

.rec-content {
  flex: 1;
}

.rec-title {
  font-size: 13px;
  font-weight: 600;
  color: #fff;
  margin-bottom: 4px;
}

.rec-desc {
  font-size: 11px;
  color: #94A3B8;
}

.rec-action-btn {
  padding: 6px 12px;
  background: rgba(99, 102, 241, 0.2);
  border: 1px solid rgba(99, 102, 241, 0.3);
  border-radius: 6px;
  color: #A5B4FC;
  font-size: 11px;
  cursor: pointer;
  transition: all 0.3s ease;
  white-space: nowrap;
}

.rec-action-btn:hover {
  background: #6366F1;
  color: #fff;
}

/* 任务列表 */
.tasks-list {
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.task-item {
  display: flex;
  align-items: center;
  gap: 10px;
  padding: 10px 12px;
  background: rgba(15, 23, 42, 0.5);
  border-radius: 8px;
  transition: all 0.3s ease;
}

.task-item:hover {
  background: rgba(15, 23, 42, 0.7);
}

.task-check {
  width: 20px;
  height: 20px;
  border-radius: 6px;
  border: 2px solid #6366F1;
  background: transparent;
  cursor: pointer;
  display: flex;
  align-items: center;
  justify-content: center;
  transition: all 0.3s ease;
  flex-shrink: 0;
}

.task-check:hover {
  border-color: #8B5CF6;
  background: rgba(99, 102, 241, 0.1);
}

.task-check.done {
  background: #10B981;
  border-color: #10B981;
}

.task-check svg {
  width: 12px;
  height: 12px;
  color: #fff;
}

.task-content {
  flex: 1;
}

.task-content.done .task-title {
  text-decoration: line-through;
  opacity: 0.5;
}

.task-title {
  font-size: 12px;
  color: #E2E8F0;
}

.task-time {
  font-size: 10px;
  color: #64748B;
  margin-top: 2px;
}

.task-priority {
  padding: 2px 8px;
  border-radius: 4px;
  font-size: 10px;
  font-weight: 500;
}

.task-priority.高 {
  background: rgba(239, 68, 68, 0.2);
  color: #EF4444;
}

.task-priority.中 {
  background: rgba(245, 158, 11, 0.2);
  color: #F59E0B;
}

.task-priority.低 {
  background: rgba(99, 102, 241, 0.2);
  color: #A5B4FC;
}

/* 统计网格 */
.stats-grid {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 12px;
}

.stat-item {
  text-align: center;
  padding: 12px;
  background: rgba(15, 23, 42, 0.5);
  border-radius: 8px;
  transition: all 0.3s ease;
}

.stat-item:hover {
  background: rgba(15, 23, 42, 0.7);
  transform: translateY(-2px);
}

.stat-value {
  font-size: 20px;
  font-weight: 700;
  color: #6366F1;
}

.stat-label {
  font-size: 11px;
  color: #94A3B8;
  margin-top: 4px;
}

/* 滚动条样式 */
.chat-messages::-webkit-scrollbar,
.quick-questions-list::-webkit-scrollbar {
  width: 4px;
}

.chat-messages::-webkit-scrollbar-track,
.quick-questions-list::-webkit-scrollbar-track {
  background: rgba(15, 23, 42, 0.3);
  border-radius: 2px;
}

.chat-messages::-webkit-scrollbar-thumb,
.quick-questions-list::-webkit-scrollbar-thumb {
  background: rgba(99, 102, 241, 0.3);
  border-radius: 2px;
}

.chat-messages::-webkit-scrollbar-thumb:hover,
.quick-questions-list::-webkit-scrollbar-thumb:hover {
  background: rgba(99, 102, 241, 0.5);
}
</style>
