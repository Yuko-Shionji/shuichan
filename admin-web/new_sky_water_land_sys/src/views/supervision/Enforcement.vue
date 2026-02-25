<template>
  <div class="enforcement-page">
    <div class="page-header">
      <div class="header-title">
        <h2>闭环执法管理</h2>
        <span>数据采集 → 风险预警 → 智能推荐 → 执行处置 → 结果反馈</span>
      </div>
      <div class="header-actions">
        <el-button type="primary" :icon="Plus" @click="createTask">新建执法任务</el-button>
        <el-button :icon="Download" @click="exportReport">导出报告</el-button>
      </div>
    </div>
    
    <div class="process-flow">
      <div class="flow-step" :class="{ active: currentStep >= 1 }">
        <div class="step-icon">
          <el-icon><Search /></el-icon>
        </div>
        <span class="step-label">发现异常</span>
      </div>
      <div class="flow-arrow"><el-icon><ArrowRight /></el-icon></div>
      <div class="flow-step" :class="{ active: currentStep >= 2 }">
        <div class="step-icon">
          <el-icon><Bell /></el-icon>
        </div>
        <span class="step-label">预警推送</span>
      </div>
      <div class="flow-arrow"><el-icon><ArrowRight /></el-icon></div>
      <div class="flow-step" :class="{ active: currentStep >= 3 }">
        <div class="step-icon">
          <el-icon><Cpu /></el-icon>
        </div>
        <span class="step-label">AI分析</span>
      </div>
      <div class="flow-arrow"><el-icon><ArrowRight /></el-icon></div>
      <div class="flow-step" :class="{ active: currentStep >= 4 }">
        <div class="step-icon">
          <el-icon><DocumentChecked /></el-icon>
        </div>
        <span class="step-label">执法处置</span>
      </div>
      <div class="flow-arrow"><el-icon><ArrowRight /></el-icon></div>
      <div class="flow-step" :class="{ active: currentStep >= 5 }">
        <div class="step-icon">
          <el-icon><CircleCheck /></el-icon>
        </div>
        <span class="step-label">结果反馈</span>
      </div>
    </div>
    
    <div class="page-body">
      <div class="left-section">
        <div class="panel-card">
          <div class="card-header">
            <span class="title">待处理任务</span>
            <el-badge :value="pendingTasks.length" type="danger" />
          </div>
          <div class="card-body">
            <div class="task-list">
              <div 
                v-for="task in pendingTasks" 
                :key="task.id" 
                class="task-item"
                :class="{ selected: selectedTask?.id === task.id }"
                @click="selectTask(task)"
              >
                <div class="task-priority" :class="task.priority"></div>
                <div class="task-content">
                  <div class="task-header">
                    <span class="task-type">{{ task.type }}</span>
                    <span class="task-time">{{ task.time }}</span>
                  </div>
                  <h4 class="task-title">{{ task.title }}</h4>
                  <p class="task-desc">{{ task.description }}</p>
                  <div class="task-meta">
                    <span><el-icon><Location /></el-icon> {{ task.location }}</span>
                  </div>
                </div>
                <el-button type="primary" size="small" @click.stop="startHandle(task)">
                  立即处理
                </el-button>
              </div>
            </div>
          </div>
        </div>
      </div>
      
      <div class="center-section">
        <div class="panel-card full-height">
          <div class="card-header">
            <span class="title">执法详情</span>
          </div>
          <div class="card-body" v-if="selectedTask">
            <div class="detail-section">
              <h4>基本信息</h4>
              <el-descriptions :column="2" border size="small">
                <el-descriptions-item label="任务编号">{{ selectedTask.id }}</el-descriptions-item>
                <el-descriptions-item label="任务类型">{{ selectedTask.type }}</el-descriptions-item>
                <el-descriptions-item label="发生地点">{{ selectedTask.location }}</el-descriptions-item>
                <el-descriptions-item label="发现时间">{{ selectedTask.time }}</el-descriptions-item>
                <el-descriptions-item label="违规主体" :span="2">{{ selectedTask.subject }}</el-descriptions-item>
                <el-descriptions-item label="问题描述" :span="2">{{ selectedTask.description }}</el-descriptions-item>
              </el-descriptions>
            </div>
            
            <div class="detail-section">
              <h4>AI智能分析</h4>
              <div class="ai-analysis">
                <div class="analysis-item">
                  <span class="analysis-label">违规概率</span>
                  <el-progress 
                    :percentage="selectedTask.aiAnalysis.probability" 
                    :stroke-width="10"
                    :color="selectedTask.aiAnalysis.probability > 80 ? '#F56C6C' : '#E6A23C'"
                  />
                </div>
                <div class="analysis-item">
                  <span class="analysis-label">风险等级</span>
                  <el-tag :type="selectedTask.aiAnalysis.riskLevel === 'high' ? 'danger' : 'warning'">
                    {{ selectedTask.aiAnalysis.riskLevel === 'high' ? '高风险' : '中风险' }}
                  </el-tag>
                </div>
                <div class="analysis-item full">
                  <span class="analysis-label">处置建议</span>
                  <div class="suggestion-content">
                    <el-icon class="ai-icon"><Cpu /></el-icon>
                    <span>{{ selectedTask.aiAnalysis.suggestion }}</span>
                  </div>
                </div>
              </div>
            </div>
            
            <div class="detail-section">
              <h4>证据材料</h4>
              <div class="evidence-list">
                <div class="evidence-item" v-for="(evidence, index) in selectedTask.evidences" :key="index">
                  <div class="evidence-thumb">
                    <el-icon v-if="evidence.type === 'image'"><Picture /></el-icon>
                    <el-icon v-else-if="evidence.type === 'video'"><VideoCamera /></el-icon>
                    <el-icon v-else><Document /></el-icon>
                  </div>
                  <div class="evidence-info">
                    <span class="evidence-name">{{ evidence.name }}</span>
                    <span class="evidence-time">{{ evidence.time }}</span>
                  </div>
                  <el-button type="primary" text size="small">查看</el-button>
                </div>
              </div>
            </div>
            
            <div class="detail-section">
              <h4>处置流程</h4>
              <el-steps :active="selectedTask.step" align-center>
                <el-step title="任务创建" :description="selectedTask.timeline[0]?.time" />
                <el-step title="现场核查" :description="selectedTask.timeline[1]?.time" />
                <el-step title="执法处置" :description="selectedTask.timeline[2]?.time" />
                <el-step title="结果反馈" :description="selectedTask.timeline[3]?.time" />
              </el-steps>
            </div>
            
            <div class="action-buttons">
              <el-button type="primary" size="large" @click="dispatchTask">
                <el-icon><Position /></el-icon>
                一键派单
              </el-button>
              <el-button type="success" size="large" @click="remoteControl">
                <el-icon><Monitor /></el-icon>
                远程控设备
              </el-button>
              <el-button type="warning" size="large" @click="notifyRectify">
                <el-icon><ChatLineSquare /></el-icon>
                通知整改
              </el-button>
            </div>
          </div>
          <div class="card-body empty" v-else>
            <el-empty description="请选择待处理任务" />
          </div>
        </div>
      </div>
      
      <div class="right-section">
        <div class="panel-card">
          <div class="card-header">
            <span class="title">执法统计</span>
          </div>
          <div class="card-body">
            <div ref="statsChartRef" class="chart-container"></div>
          </div>
        </div>
        
        <div class="panel-card">
          <div class="card-header">
            <span class="title">执法人员</span>
          </div>
          <div class="card-body">
            <div class="staff-list">
              <div class="staff-item" v-for="staff in staffList" :key="staff.id">
                <el-avatar :size="40">{{ staff.name.charAt(0) }}</el-avatar>
                <div class="staff-info">
                  <span class="staff-name">{{ staff.name }}</span>
                  <span class="staff-role">{{ staff.role }}</span>
                </div>
                <span class="staff-status" :class="staff.status">
                  {{ staff.status === 'online' ? '在线' : '忙碌' }}
                </span>
              </div>
            </div>
          </div>
        </div>
        
        <div class="panel-card">
          <div class="card-header">
            <span class="title">近期结案</span>
          </div>
          <div class="card-body">
            <div class="closed-list">
              <div class="closed-item" v-for="item in closedCases" :key="item.id">
                <el-icon class="success-icon"><CircleCheckFilled /></el-icon>
                <div class="closed-info">
                  <span class="closed-title">{{ item.title }}</span>
                  <span class="closed-time">{{ item.closeTime }}</span>
                </div>
              </div>
            </div>
          </div>
        </div>
      </div>
    </div>
    
    <el-dialog
      v-model="dispatchDialogVisible"
      title="任务派发"
      width="500px"
      :close-on-click-modal="false"
    >
      <el-form :model="dispatchForm" label-width="100px">
        <el-form-item label="派发对象">
          <el-select v-model="dispatchForm.assignee" placeholder="选择执法人员" style="width: 100%">
            <el-option 
              v-for="staff in staffList" 
              :key="staff.id" 
              :label="staff.name" 
              :value="staff.id"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="要求时限">
          <el-date-picker
            v-model="dispatchForm.deadline"
            type="datetime"
            placeholder="选择截止时间"
            style="width: 100%"
          />
        </el-form-item>
        <el-form-item label="任务说明">
          <el-input
            v-model="dispatchForm.remark"
            type="textarea"
            :rows="3"
            placeholder="请输入任务说明..."
          />
        </el-form-item>
      </el-form>
      
      <template #footer>
        <el-button @click="dispatchDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="confirmDispatch">确认派发</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted, onUnmounted } from 'vue'
import { ElMessage } from 'element-plus'
import * as echarts from 'echarts'
import { 
  Plus, Download, Search, Bell, Cpu, DocumentChecked, 
  CircleCheck, ArrowRight, Location, Picture, VideoCamera, 
  Document, Position, Monitor, ChatLineSquare, CircleCheckFilled 
} from '@element-plus/icons-vue'

const currentStep = ref(3)
const selectedTask = ref(null)
const dispatchDialogVisible = ref(false)

const dispatchForm = ref({
  assignee: '',
  deadline: '',
  remark: ''
})

const pendingTasks = ref([
  {
    id: 'EF20240315001',
    type: '违规用药',
    priority: 'high',
    title: '疑似使用禁用药物',
    description: '监测到养殖户投放不明液体，疑似禁用药物孔雀石绿',
    location: '太二酸菜鱼基地1-3号塘',
    time: '2024-03-15 08:30',
    subject: '张某某养殖户',
    step: 1,
    aiAnalysis: {
      probability: 92,
      riskLevel: 'high',
      suggestion: '建议立即派员现场核查，采集水样进行药物残留检测。同时调取视频监控核实投放行为，如确认违规需启动立案调查程序。'
    },
    evidences: [
      { type: 'video', name: '投放过程录像', time: '08:30-08:35' },
      { type: 'image', name: '投放行为截图', time: '08:32:15' }
    ],
    timeline: [
      { time: '08:30', action: '任务创建' }
    ]
  },
  {
    id: 'EF20240315002',
    type: '偷排尾水',
    priority: 'high',
    title: '尾水偷排行为',
    description: '夜间违规排放未经处理的养殖尾水至周边河道',
    location: '恒兴南沙基地-尾水排放口',
    time: '2024-03-14 23:45',
    subject: '恒兴养殖基地',
    step: 2,
    aiAnalysis: {
      probability: 88,
      riskLevel: 'high',
      suggestion: '建议立即采集排放口水样进行检测，同时核查尾水处理设施运行记录。如确认偷排，需依法进行处罚并责令整改。'
    },
    evidences: [
      { type: 'video', name: '排放过程录像', time: '23:30-00:15' },
      { type: 'document', name: '水质检测报告', time: '00:30' }
    ],
    timeline: [
      { time: '23:45', action: '任务创建' },
      { time: '00:00', action: '现场核查' }
    ]
  },
  {
    id: 'EF20240315003',
    type: '水质异常',
    priority: 'medium',
    title: '溶解氧严重不足',
    description: '塘口溶解氧降至危险水平，可能导致鱼群大面积死亡',
    location: '广州示范点2-3号塘',
    time: '2024-03-15 10:23',
    subject: '李某某养殖户',
    step: 1,
    aiAnalysis: {
      probability: 78,
      riskLevel: 'medium',
      suggestion: '建议立即通知养殖户开启增氧设备，远程控制增氧机运行。同时派遣技术人员现场指导，避免造成经济损失。'
    },
    evidences: [
      { type: 'document', name: '水质监测数据', time: '10:23' }
    ],
    timeline: [
      { time: '10:23', action: '任务创建' }
    ]
  }
])

const staffList = ref([
  { id: 1, name: '张明', role: '执法队长', status: 'online' },
  { id: 2, name: '李华', role: '执法队员', status: 'online' },
  { id: 3, name: '王强', role: '执法队员', status: 'busy' },
  { id: 4, name: '赵伟', role: '技术支持', status: 'online' }
])

const closedCases = ref([
  { id: 1, title: '超范围养殖案', closeTime: '2024-03-15 11:00' },
  { id: 2, title: '水质污染案', closeTime: '2024-03-14 16:30' },
  { id: 3, title: '违规用药案', closeTime: '2024-03-14 10:00' }
])

const statsChartRef = ref(null)
let statsChart = null

const selectTask = (task) => {
  selectedTask.value = task
  currentStep.value = task.step
}

const startHandle = (task) => {
  selectTask(task)
  ElMessage.success('开始处理任务')
}

const createTask = () => {
  ElMessage.success('新建执法任务')
}

const exportReport = () => {
  ElMessage.success('报告导出中...')
}

const dispatchTask = () => {
  dispatchDialogVisible.value = true
}

const confirmDispatch = () => {
  ElMessage.success('任务已派发')
  dispatchDialogVisible.value = false
}

const remoteControl = () => {
  ElMessage.success('远程设备控制面板已打开')
}

const notifyRectify = () => {
  ElMessage.success('整改通知已发送')
}

const initCharts = () => {
  if (statsChartRef.value) {
    statsChart = echarts.init(statsChartRef.value)
    statsChart.setOption({
      tooltip: {
        trigger: 'axis',
        backgroundColor: 'rgba(13, 35, 57, 0.9)',
        borderColor: 'rgba(64, 158, 255, 0.3)',
        textStyle: { color: '#fff' }
      },
      grid: {
        left: '3%',
        right: '4%',
        bottom: '3%',
        top: '10%',
        containLabel: true
      },
      xAxis: {
        type: 'category',
        data: ['周一', '周二', '周三', '周四', '周五', '周六', '周日'],
        axisLine: { lineStyle: { color: 'rgba(64, 158, 255, 0.3)' } },
        axisLabel: { color: '#c0c4cc', fontSize: 11 }
      },
      yAxis: {
        type: 'value',
        axisLine: { show: false },
        splitLine: { lineStyle: { color: 'rgba(64, 158, 255, 0.1)' } },
        axisLabel: { color: '#909399' }
      },
      series: [
        {
          name: '执法任务',
          type: 'bar',
          data: [12, 8, 15, 10, 18, 6, 4],
          itemStyle: {
            color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
              { offset: 0, color: '#409EFF' },
              { offset: 1, color: 'rgba(64, 158, 255, 0.3)' }
            ]),
            borderRadius: [4, 4, 0, 0]
          }
        }
      ]
    })
  }
}

const handleResize = () => {
  statsChart?.resize()
}

onMounted(() => {
  initCharts()
  window.addEventListener('resize', handleResize)
})

onUnmounted(() => {
  window.removeEventListener('resize', handleResize)
  statsChart?.dispose()
})
</script>

<style lang="scss" scoped>
.enforcement-page {
  width: 100%;
  min-height: 100%;
  display: flex;
  flex-direction: column;
  gap: 24px;
  overflow: auto;
  padding: 24px;
  padding-bottom: 40px;
}

.page-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 24px;
  background: rgba(13, 35, 57, 0.85);
  border: 1px solid rgba(64, 158, 255, 0.3);
  border-radius: 12px;
  
  .header-title {
    h2 {
      font-size: 18px;
      font-weight: 600;
      color: #fff;
      margin: 0 0 4px 0;
    }
    
    span {
      font-size: 12px;
      color: #909399;
    }
  }
  
  .header-actions {
    display: flex;
    gap: 12px;
  }
}

.process-flow {
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 24px;
  background: rgba(13, 35, 57, 0.85);
  border: 1px solid rgba(64, 158, 255, 0.3);
  border-radius: 12px;
  
  .flow-step {
    display: flex;
    flex-direction: column;
    align-items: center;
    padding: 12px 24px;
    border-radius: 8px;
    transition: all 0.3s ease;
    
    &.active {
      background: rgba(64, 158, 255, 0.15);
      
      .step-icon {
        background: linear-gradient(135deg, #409EFF 0%, #337ecc 100%);
        box-shadow: 0 0 20px rgba(64, 158, 255, 0.5);
      }
      
      .step-label {
        color: #409EFF;
      }
    }
    
    .step-icon {
      width: 40px;
      height: 40px;
      border-radius: 50%;
      background: rgba(64, 158, 255, 0.2);
      display: flex;
      align-items: center;
      justify-content: center;
      margin-bottom: 8px;
      
      .el-icon {
        font-size: 20px;
        color: #409EFF;
      }
    }
    
    .step-label {
      font-size: 12px;
      color: #909399;
    }
  }
  
  .flow-arrow {
    color: rgba(64, 158, 255, 0.4);
    font-size: 20px;
  }
}

.page-body {
  flex: 1;
  display: flex;
  gap: 24px;
  overflow: auto;
  
  .left-section {
    width: 380px;
    flex-shrink: 0;
  }
  
  .center-section {
    flex: 1;
    min-width: 0;
  }
  
  .right-section {
    width: 360px;
    display: flex;
    flex-direction: column;
    gap: 24px;
    flex-shrink: 0;
  }
}

.panel-card {
  background: rgba(13, 35, 57, 0.85);
  border: 1px solid rgba(64, 158, 255, 0.3);
  border-radius: 12px;
  display: flex;
  flex-direction: column;
  overflow: hidden;
  
  &.full-height {
    height: 100%;
  }
  
  .card-header {
    display: flex;
    align-items: center;
    justify-content: space-between;
    padding: 16px 24px;
    border-bottom: 1px solid rgba(64, 158, 255, 0.15);
    
    .title {
      font-size: 14px;
      font-weight: 600;
      color: #fff;
    }
  }
  
  .card-body {
    flex: 1;
    padding: 24px;
    overflow: auto;
    
    &.empty {
      display: flex;
      align-items: center;
      justify-content: center;
    }
  }
}

.task-list {
  display: flex;
  flex-direction: column;
  gap: 12px;
  
  .task-item {
    display: flex;
    padding: 12px;
    background: rgba(64, 158, 255, 0.05);
    border: 1px solid rgba(64, 158, 255, 0.15);
    border-radius: 8px;
    cursor: pointer;
    transition: all 0.3s ease;
    
    &:hover, &.selected {
      background: rgba(64, 158, 255, 0.15);
      border-color: rgba(64, 158, 255, 0.4);
    }
    
    .task-priority {
      width: 4px;
      border-radius: 2px;
      margin-right: 12px;
      
      &.high { background: #F56C6C; }
      &.medium { background: #E6A23C; }
      &.low { background: #67C23A; }
    }
    
    .task-content {
      flex: 1;
      
      .task-header {
        display: flex;
        justify-content: space-between;
        margin-bottom: 6px;
        
        .task-type {
          font-size: 11px;
          color: #409EFF;
          background: rgba(64, 158, 255, 0.1);
          padding: 2px 6px;
          border-radius: 4px;
        }
        
        .task-time {
          font-size: 11px;
          color: #909399;
        }
      }
      
      .task-title {
        font-size: 13px;
        font-weight: 500;
        color: #fff;
        margin: 0 0 4px 0;
      }
      
      .task-desc {
        font-size: 11px;
        color: #909399;
        margin: 0 0 6px 0;
        line-height: 1.4;
      }
      
      .task-meta {
        font-size: 11px;
        color: #c0c4cc;
        
        .el-icon {
          color: #409EFF;
          margin-right: 4px;
        }
      }
    }
  }
}

.detail-section {
  margin-bottom: 20px;
  
  h4 {
    font-size: 14px;
    color: #fff;
    margin: 0 0 12px 0;
    padding-left: 10px;
    border-left: 3px solid #409EFF;
  }
}

.ai-analysis {
  display: flex;
  flex-wrap: wrap;
  gap: 16px;
  
  .analysis-item {
    width: calc(50% - 8px);
    
    &.full {
      width: 100%;
    }
    
    .analysis-label {
      display: block;
      font-size: 12px;
      color: #909399;
      margin-bottom: 8px;
    }
    
    .suggestion-content {
      display: flex;
      align-items: flex-start;
      gap: 8px;
      padding: 12px;
      background: rgba(64, 158, 255, 0.1);
      border-radius: 6px;
      font-size: 12px;
      color: #c0c4cc;
      line-height: 1.5;
      
      .ai-icon {
        color: #409EFF;
        font-size: 16px;
        margin-top: 2px;
      }
    }
  }
}

.evidence-list {
  display: flex;
  flex-direction: column;
  gap: 8px;
  
  .evidence-item {
    display: flex;
    align-items: center;
    padding: 10px;
    background: rgba(64, 158, 255, 0.05);
    border-radius: 6px;
    
    .evidence-thumb {
      width: 40px;
      height: 40px;
      border-radius: 6px;
      background: rgba(64, 158, 255, 0.2);
      display: flex;
      align-items: center;
      justify-content: center;
      margin-right: 12px;
      
      .el-icon {
        font-size: 20px;
        color: #409EFF;
      }
    }
    
    .evidence-info {
      flex: 1;
      display: flex;
      flex-direction: column;
      
      .evidence-name {
        font-size: 12px;
        color: #fff;
      }
      
      .evidence-time {
        font-size: 11px;
        color: #909399;
      }
    }
  }
}

.action-buttons {
  display: flex;
  gap: 12px;
  margin-top: 20px;
  padding-top: 20px;
  border-top: 1px solid rgba(64, 158, 255, 0.15);
}

.chart-container {
  width: 100%;
  height: 160px;
}

.staff-list {
  display: flex;
  flex-direction: column;
  gap: 10px;
  
  .staff-item {
    display: flex;
    align-items: center;
    padding: 8px;
    background: rgba(64, 158, 255, 0.05);
    border-radius: 6px;
    
    .staff-info {
      flex: 1;
      margin-left: 10px;
      
      .staff-name {
        display: block;
        font-size: 13px;
        color: #fff;
      }
      
      .staff-role {
        font-size: 11px;
        color: #909399;
      }
    }
    
    .staff-status {
      font-size: 11px;
      padding: 2px 8px;
      border-radius: 4px;
      
      &.online {
        background: rgba(103, 194, 58, 0.2);
        color: #67C23A;
      }
      
      &.busy {
        background: rgba(230, 162, 60, 0.2);
        color: #E6A23C;
      }
    }
  }
}

.closed-list {
  display: flex;
  flex-direction: column;
  gap: 10px;
  
  .closed-item {
    display: flex;
    align-items: center;
    padding: 8px;
    background: rgba(103, 194, 58, 0.05);
    border-radius: 6px;
    
    .success-icon {
      font-size: 20px;
      color: #67C23A;
      margin-right: 10px;
    }
    
    .closed-info {
      flex: 1;
      
      .closed-title {
        display: block;
        font-size: 12px;
        color: #fff;
      }
      
      .closed-time {
        font-size: 11px;
        color: #909399;
      }
    }
  }
}
</style>
