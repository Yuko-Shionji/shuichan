<template>
  <div class="enforcement-page">
    <div class="page-header">
      <div class="header-title">
        <h2>闭环执法管理</h2>
        <span>数据采集 → 风险预警 → 智能推荐 → 执行处置 → 结果反馈</span>
      </div>
      <div class="header-actions">
        <el-button :icon="Download" @click="batchExport">批量导出</el-button>
        <el-button type="primary" :icon="Plus" @click="createTask">新建执法任务</el-button>
        <el-button :icon="Refresh" @click="refreshData">刷新数据</el-button>
      </div>
    </div>
    
    <div class="process-flow">
      <div 
        class="flow-step" 
        :class="{ active: currentStep >= 1, completed: flowStatus.discovery === 'completed' }"
        @click="viewFlowDetail('discovery')"
      >
        <div class="step-icon">
          <el-icon><Search /></el-icon>
        </div>
        <span class="step-label">发现异常</span>
        <span class="step-status" v-if="flowStatus.discovery">{{ getFlowStatusText(flowStatus.discovery) }}</span>
        <div class="step-info" v-if="flowStatus.discoveryInfo">
          {{ flowStatus.discoveryInfo }}
        </div>
      </div>
      <div class="flow-arrow"><el-icon><ArrowRight /></el-icon></div>
      <div 
        class="flow-step" 
        :class="{ active: currentStep >= 2, completed: flowStatus.warning === 'completed' }"
        @click="viewFlowDetail('warning')"
      >
        <div class="step-icon">
          <el-icon><Bell /></el-icon>
        </div>
        <span class="step-label">预警推送</span>
        <span class="step-status" v-if="flowStatus.warning">{{ getFlowStatusText(flowStatus.warning) }}</span>
        <div class="step-info" v-if="flowStatus.warningInfo">
          {{ flowStatus.warningInfo }}
        </div>
      </div>
      <div class="flow-arrow"><el-icon><ArrowRight /></el-icon></div>
      <div 
        class="flow-step" 
        :class="{ active: currentStep >= 3, completed: flowStatus.analysis === 'completed' }"
        @click="viewFlowDetail('analysis')"
      >
        <div class="step-icon">
          <el-icon><Cpu /></el-icon>
        </div>
        <span class="step-label">AI分析</span>
        <span class="step-status" v-if="flowStatus.analysis">{{ getFlowStatusText(flowStatus.analysis) }}</span>
        <div class="step-info" v-if="flowStatus.analysisInfo">
          {{ flowStatus.analysisInfo }}
        </div>
      </div>
      <div class="flow-arrow"><el-icon><ArrowRight /></el-icon></div>
      <div 
        class="flow-step" 
        :class="{ active: currentStep >= 4, completed: flowStatus.enforcement === 'completed' }"
        @click="viewFlowDetail('enforcement')"
      >
        <div class="step-icon">
          <el-icon><DocumentChecked /></el-icon>
        </div>
        <span class="step-label">执法处置</span>
        <span class="step-status" v-if="flowStatus.enforcement">{{ getFlowStatusText(flowStatus.enforcement) }}</span>
        <div class="step-info" v-if="flowStatus.enforcementInfo">
          {{ flowStatus.enforcementInfo }}
        </div>
      </div>
      <div class="flow-arrow"><el-icon><ArrowRight /></el-icon></div>
      <div 
        class="flow-step" 
        :class="{ active: currentStep >= 5, completed: flowStatus.feedback === 'completed' }"
        @click="viewFlowDetail('feedback')"
      >
        <div class="step-icon">
          <el-icon><CircleCheck /></el-icon>
        </div>
        <span class="step-label">结果反馈</span>
        <span class="step-status" v-if="flowStatus.feedback">{{ getFlowStatusText(flowStatus.feedback) }}</span>
        <div class="step-info" v-if="flowStatus.feedbackInfo">
          {{ flowStatus.feedbackInfo }}
        </div>
      </div>
    </div>
    
    <div class="page-body">
      <div class="left-section">
        <div class="panel-card">
          <div class="card-header">
            <span class="title">待处理任务</span>
            <div class="header-controls">
              <el-select v-model="taskTypeFilter" size="small" placeholder="任务类型" style="width: 100px; margin-right: 10px">
                <el-option label="全部类型" value="all" />
                <el-option label="违规用药" value="violation" />
                <el-option label="偷排尾水" value="discharge" />
                <el-option label="水质异常" value="water" />
              </el-select>
              <el-badge :value="pendingTasks.length" type="danger" />
            </div>
          </div>
          <div class="card-body">
            <div class="batch-actions" v-if="selectedTasks.length > 0">
              <span class="selected-count">已选择 {{ selectedTasks.length }} 个任务</span>
              <el-button type="primary" size="small" @click="batchDispatch">批量派单</el-button>
              <el-button type="success" size="small" @click="batchClose">批量结案</el-button>
              <el-button type="info" size="small" @click="batchExport">批量导出</el-button>
              <el-button type="warning" size="small" @click="clearSelection">取消选择</el-button>
            </div>
            <div class="task-list">
              <div 
                v-for="task in filteredTasks" 
                :key="task.id" 
                class="task-item"
                :class="{ selected: selectedTask?.id === task.id }"
                @click="selectTask(task)"
              >
                <el-checkbox v-model="task.selected" @click.stop />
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
                  <div class="task-flow">
                    <el-steps :active="task.step" align-center finish-status="success" simple>
                      <el-step title="派单" />
                      <el-step title="执行" />
                      <el-step title="反馈" />
                      <el-step title="结案" />
                    </el-steps>
                  </div>
                </div>
                <div class="task-actions">
                  <el-button type="primary" size="small" @click.stop="startHandle(task)">
                    <el-icon><Position /></el-icon>
                    派单
                  </el-button>
                  <el-button type="success" size="small" @click.stop="executeTask(task)">
                    <el-icon><DocumentChecked /></el-icon>
                    执行
                  </el-button>
                  <el-button type="warning" size="small" @click.stop="uploadEvidence(task)">
                    <el-icon><Upload /></el-icon>
                    上传
                  </el-button>
                  <el-button type="info" size="small" @click.stop="feedbackResult(task)">
                    <el-icon><ChatLineSquare /></el-icon>
                    反馈
                  </el-button>
                </div>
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
            <div class="detail-tabs">
              <el-tabs v-model="activeDetailTab">
                <el-tab-pane label="任务信息" name="info">
                  <div class="tab-content">
                    <div class="info-section">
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
                    
                    <div class="info-section">
                      <h4>AI智能分析</h4>
                      <div class="ai-analysis">
                        <div class="analysis-header">
                          <div class="ai-badge">
                            <el-icon><Cpu /></el-icon>
                            <span>AI分析结果</span>
                          </div>
                          <span class="analysis-time">分析时间：{{ new Date().toLocaleString('zh-CN') }}</span>
                        </div>
                        <div class="analysis-item">
                          <span class="analysis-label">违规概率</span>
                          <div class="probability-display">
                            <el-progress 
                              :percentage="selectedTask.aiAnalysis.probability" 
                              :stroke-width="12"
                              :color="selectedTask.aiAnalysis.probability > 80 ? '#F56C6C' : selectedTask.aiAnalysis.probability > 60 ? '#E6A23C' : '#67C23A'"
                            />
                            <span class="probability-value">{{ selectedTask.aiAnalysis.probability }}%</span>
                          </div>
                        </div>
                        <div class="analysis-item">
                          <span class="analysis-label">风险等级</span>
                          <el-tag :type="selectedTask.aiAnalysis.riskLevel === 'high' ? 'danger' : selectedTask.aiAnalysis.riskLevel === 'medium' ? 'warning' : 'success'" size="large">
                            {{ selectedTask.aiAnalysis.riskLevel === 'high' ? '高风险' : selectedTask.aiAnalysis.riskLevel === 'medium' ? '中风险' : '低风险' }}
                          </el-tag>
                        </div>
                        <div class="analysis-item">
                          <span class="analysis-label">证据匹配度</span>
                          <el-progress 
                            :percentage="Math.min(100, selectedTask.aiAnalysis.probability + 10)" 
                            :stroke-width="12"
                            :color="['#409EFF', '#67C23A']"
                          />
                        </div>
                        <div class="analysis-item full">
                          <span class="analysis-label">智能处置建议</span>
                          <div class="suggestion-content">
                            <div class="suggestion-icon">
                              <el-icon><Lightning /></el-icon>
                            </div>
                            <div class="suggestion-text">
                              {{ selectedTask.aiAnalysis.suggestion }}
                            </div>
                          </div>
                        </div>
                        <div class="analysis-item full">
                          <span class="analysis-label">技术依据</span>
                          <div class="tech-basis">
                            <div class="basis-item" v-for="(basis, index) in selectedTask.aiAnalysis.techBasis" :key="index">
                              <el-icon :size="16">{{ basis.icon }}</el-icon>
                              <span>{{ basis.text }}</span>
                            </div>
                          </div>
                        </div>
                      </div>
                    </div>
                  </div>
                </el-tab-pane>
                
                <el-tab-pane label="证据链" name="evidence">
                  <div class="tab-content">
                    <div class="evidence-chain">
                      <div class="evidence-item" v-for="(evidence, index) in selectedTask.evidences" :key="index">
                        <div class="evidence-type">
                          <el-icon v-if="evidence.type === 'image'" class="evidence-icon image"><Picture /></el-icon>
                          <el-icon v-else-if="evidence.type === 'video'" class="evidence-icon video"><VideoCamera /></el-icon>
                          <el-icon v-else-if="evidence.type === 'satellite'" class="evidence-icon satellite"><Location /></el-icon>
                          <el-icon v-else-if="evidence.type === 'sensor'" class="evidence-icon sensor"><DataAnalysis /></el-icon>
                          <el-icon v-else-if="evidence.type === 'drone'" class="evidence-icon drone"><Monitor /></el-icon>
                          <el-icon v-else class="evidence-icon document"><Document /></el-icon>
                          <span>{{ getEvidenceTypeText(evidence.type) }}</span>
                        </div>
                        <div class="evidence-content">
                          <div class="evidence-name">{{ evidence.name }}</div>
                          <div class="evidence-time">{{ evidence.time }}</div>
                          <div class="evidence-source" v-if="evidence.source">
                            <span class="source-label">来源:</span>
                            <span class="source-value">{{ evidence.source }}</span>
                          </div>
                          <div class="evidence-description" v-if="evidence.description">
                            {{ evidence.description }}
                          </div>
                        </div>
                        <div class="evidence-actions">
                          <el-button type="primary" size="small" @click="viewEvidence(evidence)">查看</el-button>
                          <el-button type="success" size="small" @click="downloadEvidence(evidence)">下载</el-button>
                          <el-button type="danger" size="small" @click="deleteEvidence(evidence, index)">删除</el-button>
                        </div>
                      </div>
                    </div>
                    <div class="upload-section">
                      <el-button type="primary" :icon="Upload" @click="uploadNewEvidence">上传新证据</el-button>
                    </div>
                  </div>
                </el-tab-pane>
                
                <el-tab-pane label="处置方案" name="plan">
                  <div class="tab-content">
                    <div class="disposal-plan">
                      <div class="plan-section">
                        <h4>执法人员</h4>
                        <el-select v-model="selectedTask.assignee" placeholder="选择执法人员" style="width: 100%">
                          <el-option 
                            v-for="staff in staffList" 
                            :key="staff.id" 
                            :label="staff.name" 
                            :value="staff.id"
                          >
                            <div class="staff-option">
                              <el-avatar :size="24">{{ staff.name.charAt(0) }}</el-avatar>
                              <span>{{ staff.name }}</span>
                              <span class="staff-role">{{ staff.role }}</span>
                              <el-tag :type="staff.status === 'online' ? 'success' : 'warning'" size="small">
                                {{ staff.status === 'online' ? '在线' : '忙碌' }}
                              </el-tag>
                            </div>
                          </el-option>
                        </el-select>
                      </div>
                      
                      <div class="plan-section">
                        <h4>处置措施</h4>
                        <el-checkbox-group v-model="selectedTask.measures">
                          <el-checkbox label="现场核查">现场核查</el-checkbox>
                          <el-checkbox label="采样检测">采样检测</el-checkbox>
                          <el-checkbox label="证据固定">证据固定</el-checkbox>
                          <el-checkbox label="立案调查">立案调查</el-checkbox>
                          <el-checkbox label="行政处罚">行政处罚</el-checkbox>
                        </el-checkbox-group>
                      </div>
                      
                      <div class="plan-section">
                        <h4>要求时限</h4>
                        <el-date-picker
                          v-model="selectedTask.deadline"
                          type="datetime"
                          placeholder="选择截止时间"
                          style="width: 100%"
                        />
                      </div>
                      
                      <div class="plan-section">
                        <h4>处置说明</h4>
                        <el-input
                          v-model="selectedTask.remark"
                          type="textarea"
                          :rows="4"
                          placeholder="请输入处置说明..."
                        />
                      </div>
                    </div>
                  </div>
                </el-tab-pane>
                
                <el-tab-pane label="执行进度" name="progress">
                  <div class="tab-content">
                    <div class="execution-progress">
                      <el-timeline>
                        <el-timeline-item 
                          v-for="(record, index) in selectedTask.timeline" 
                          :key="index"
                          :timestamp="record.time"
                          :type="record.type"
                          placement="top"
                        >
                          <div class="timeline-item">
                            <div class="timeline-title">{{ record.action }}</div>
                            <div class="timeline-desc" v-if="record.description">{{ record.description }}</div>
                            <div class="timeline-operator" v-if="record.operator">操作人：{{ record.operator }}</div>
                          </div>
                        </el-timeline-item>
                      </el-timeline>
                    </div>
                    <div class="progress-actions">
                      <el-button type="primary" @click="addProgressRecord">添加进度记录</el-button>
                    </div>
                  </div>
                </el-tab-pane>
              </el-tabs>
            </div>
            <div class="detail-actions">
              <el-button type="primary" size="large" @click="submitPlan">
                <el-icon><DocumentChecked /></el-icon>
                提交处置方案
              </el-button>
              <el-button type="success" size="large" @click="completeTask">
                <el-icon><CircleCheck /></el-icon>
                完成任务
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
            <div class="stats-filters">
              <el-select v-model="statsPeriod" size="small" style="width: 100px; margin-right: 10px">
                <el-option label="本周" value="week" />
                <el-option label="本月" value="month" />
                <el-option label="本季" value="quarter" />
                <el-option label="本年" value="year" />
              </el-select>
              <el-select v-model="statsRegion" size="small" style="width: 120px">
                <el-option label="全部区域" value="all" />
                <el-option label="广州" value="guangzhou" />
                <el-option label="佛山" value="foshan" />
                <el-option label="肇庆" value="zhaoqing" />
              </el-select>
            </div>
          </div>
          <div class="card-body">
            <div ref="statsChartRef" class="chart-container"></div>
            <div class="stats-summary">
              <div class="summary-item" v-for="item in statsSummary" :key="item.type">
                <div class="summary-label">{{ item.type }}</div>
                <div class="summary-value">{{ item.count }}起</div>
                <div class="summary-time">平均{{ item.avgTime }}小时</div>
              </div>
            </div>
          </div>
        </div>
        
        <div class="panel-card">
          <div class="card-header">
            <span class="title">执法效率趋势</span>
            <el-select v-model="efficiencyPeriod" size="small" style="width: 100px">
              <el-option label="近30天" value="30" />
              <el-option label="近90天" value="90" />
              <el-option label="近180天" value="180" />
            </el-select>
          </div>
          <div class="card-body">
            <div ref="efficiencyChartRef" class="chart-container"></div>
          </div>
        </div>
        
        <div class="panel-card">
          <div class="card-header">
            <span class="title">执法人员</span>
            <el-button type="primary" size="small" @click="smartDispatch">
              <el-icon><MagicStick /></el-icon>
              智能派单
            </el-button>
          </div>
          <div class="card-body">
            <div class="staff-list">
              <div class="staff-item" v-for="staff in staffList" :key="staff.id">
                <el-avatar :size="40">{{ staff.name.charAt(0) }}</el-avatar>
                <div class="staff-info">
                  <span class="staff-name">{{ staff.name }}</span>
                  <span class="staff-role">{{ staff.role }}</span>
                  <span class="staff-tasks">处理中: {{ staff.taskCount }}个</span>
                </div>
                <div class="staff-status" :class="staff.status">
                  {{ staff.status === 'online' ? '在线' : '忙碌' }}
                </div>
              </div>
            </div>
          </div>
        </div>
        
        <div class="panel-card">
          <div class="card-header">
            <span class="title">近期结案</span>
            <el-badge :value="closedCases.length" type="success" />
          </div>
          <div class="card-body">
            <div class="closed-list">
              <div class="closed-item" v-for="item in closedCases" :key="item.id">
                <el-icon class="success-icon"><CircleCheckFilled /></el-icon>
                <div class="closed-info">
                  <span class="closed-title">{{ item.title }}</span>
                  <span class="closed-time">{{ item.closeTime }}</span>
                  <span class="closed-duration">耗时: {{ item.duration }}</span>
                </div>
              </div>
            </div>
          </div>
        </div>
      </div>
    </div>
    
    <el-dialog
      v-model="uploadDialogVisible"
      title="上传证据"
      width="600px"
    >
      <el-upload
        drag
        action="#"
        :auto-upload="false"
        :on-change="handleFileChange"
        multiple
      >
        <el-icon class="upload-icon"><Upload /></el-icon>
        <div class="upload-text">拖拽文件到此处或点击上传</div>
        <template #tip>
          <div class="upload-tip">支持 jpg、png、mp4、pdf 格式文件，单个文件不超过 50MB</div>
        </template>
      </el-upload>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, computed, onMounted, onUnmounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import * as echarts from 'echarts'
import { 
  Plus, Download, Search, Bell, Cpu, DocumentChecked, 
  CircleCheck, ArrowRight, Location, Picture, VideoCamera, 
  Document, Position, Monitor, ChatLineSquare, CircleCheckFilled,
  Upload, MagicStick, DataAnalysis, Lightning
} from '@element-plus/icons-vue'

const currentStep = ref(3)
const selectedTask = ref(null)
const selectedTasks = ref([])
const taskTypeFilter = ref('all')
const activeDetailTab = ref('info')
const statsPeriod = ref('month')
const statsRegion = ref('all')
const efficiencyPeriod = ref('30')
const uploadDialogVisible = ref(false)

const flowStatus = ref({
  discovery: 'completed',
  discoveryInfo: '已发现3起违规行为，其中2起高风险',
  warning: 'completed',
  warningInfo: '已向3名执法人员推送预警信息',
  analysis: 'in_progress',
  analysisInfo: 'AI正在分析违规用药案件证据链',
  enforcement: 'pending',
  enforcementInfo: '2个任务待派单，1个任务执行中',
  feedback: 'pending',
  feedbackInfo: '暂无反馈信息'
})

const pendingTasks = ref([
  {
    id: 'EF20250715001',
    type: '违规用药',
    priority: 'high',
    title: '疑似使用禁用药物',
    description: '监测到养殖户投放不明液体，疑似禁用药物孔雀石绿',
    location: '太二酸菜鱼基地1-3号塘',
    time: '2025-07-15 08:30',
    subject: '张某某养殖户',
    step: 1,
    selected: false,
    assignee: 1,
    deadline: '',
    measures: [],
    remark: '',
    aiAnalysis: {
      probability: 92,
      riskLevel: 'high',
      suggestion: '建议立即派员现场核查，采集水样进行药物残留检测。同时调取视频监控核实投放行为，如确认违规需启动立案调查程序。',
      techBasis: [
        { icon: 'VideoCamera', text: '视频监控画面分析：检测到异常投放行为' },
        { icon: 'DataAnalysis', text: '水质传感器数据：检测到孔雀石绿浓度异常' },
        { icon: 'Location', text: '卫星遥感影像：标记了精确投放位置' }
      ]
    },
    evidences: [
      { type: 'video', name: '投放过程录像', time: '08:30-08:35', source: '岸基摄像头-01', description: '记录了完整的药物投放过程，时长约5分钟' },
      { type: 'image', name: '投放行为截图', time: '08:32:15', source: '岸基摄像头-01', description: '捕捉到关键投放瞬间，显示操作人员正在倾倒液体' },
      { type: 'satellite', name: '卫星影像', time: '08:30:00', source: '卫星遥感', description: '显示养殖区域全貌，标记了投放位置坐标' },
      { type: 'sensor', name: '水质传感器数据', time: '08:45', source: '水质传感器-15', description: '检测到水中孔雀石绿浓度异常，超过标准值10倍' }
    ],
    timeline: [
      { time: '08:30', action: '任务创建', type: 'primary', description: '系统自动生成执法任务' }
    ]
  },
  {
    id: 'EF20250714002',
    type: '偷排尾水',
    priority: 'high',
    title: '尾水偷排行为',
    description: '夜间违规排放未经处理的养殖尾水至周边河道',
    location: '恒兴南沙基地-尾水排放口',
    time: '2025-07-14 23:45',
    subject: '恒兴养殖基地',
    step: 2,
    selected: false,
    assignee: 2,
    deadline: '',
    measures: [],
    remark: '',
    aiAnalysis: {
      probability: 88,
      riskLevel: 'high',
      suggestion: '建议立即采集排放口水样进行检测，同时核查尾水处理设施运行记录。如确认偷排，需依法进行处罚并责令整改。',
      techBasis: [
        { icon: 'VideoCamera', text: '红外摄像头监控：记录了夜间偷排行为' },
        { icon: 'DataAnalysis', text: '水质传感器数据：检测到污染物浓度超标' },
        { icon: 'Monitor', text: '无人机航拍：获取了排放口全景证据' }
      ]
    },
    evidences: [
      { type: 'video', name: '排放过程录像', time: '23:30-00:15', source: '红外摄像头-05', description: '夜间红外拍摄，记录了尾水偷排的完整过程' },
      { type: 'document', name: '水质检测报告', time: '00:30', source: '水质传感器-23', description: '检测显示COD、氨氮等指标严重超标' },
      { type: 'drone', name: '无人机航拍', time: '00:45', source: '巡查无人机-02', description: '从空中拍摄的排放口全景，显示管道连接情况' },
      { type: 'sensor', name: '尾水流量数据', time: '23:00-01:00', source: '流量计-08', description: '记录了异常的尾水排放量，远超正常生产需求' }
    ],
    timeline: [
      { time: '23:45', action: '任务创建', type: 'primary', description: '系统自动生成执法任务' },
      { time: '00:00', action: '现场核查', type: 'warning', description: '执法人员到达现场进行核查', operator: '张明' }
    ]
  },
  {
    id: 'EF20250715003',
    type: '水质异常',
    priority: 'medium',
    title: '溶解氧严重不足',
    description: '塘口溶解氧降至危险水平，可能导致鱼群大面积死亡',
    location: '广州示范点2-3号塘',
    time: '2025-07-15 10:23',
    subject: '李某某养殖户',
    step: 1,
    selected: false,
    assignee: 3,
    deadline: '',
    measures: [],
    remark: '',
    aiAnalysis: {
      probability: 78,
      riskLevel: 'medium',
      suggestion: '建议立即通知养殖户开启增氧设备，远程控制增氧机运行。同时派遣技术人员现场指导，避免造成经济损失。',
      techBasis: [
        { icon: 'DataAnalysis', text: '水质传感器数据：溶解氧浓度持续下降' },
        { icon: 'Monitor', text: '智能预警系统：触发了低氧预警' },
        { icon: 'Location', text: '精准定位：标记了异常塘口位置' }
      ]
    },
    evidences: [
      { type: 'document', name: '水质监测数据', time: '10:23', source: '水质传感器-45' }
    ],
    timeline: [
      { time: '10:23', action: '任务创建', type: 'primary', description: '系统自动生成执法任务' }
    ]
  }
])

const staffList = ref([
  { id: 1, name: '张明', role: '执法队长', status: 'online', taskCount: 3 },
  { id: 2, name: '李华', role: '执法队员', status: 'online', taskCount: 2 },
  { id: 3, name: '王强', role: '执法队员', status: 'busy', taskCount: 1 },
  { id: 4, name: '赵伟', role: '技术支持', status: 'online', taskCount: 0 }
])

const closedCases = ref([
  { id: 1, title: '超范围养殖案', closeTime: '2025-07-15 11:00', duration: '2.5小时' },
  { id: 2, title: '水质污染案', closeTime: '2025-07-14 16:30', duration: '4小时' },
  { id: 3, title: '违规用药案', closeTime: '2025-07-14 10:00', duration: '1.5小时' },
  { id: 4, title: '偷排尾水案', closeTime: '2025-07-13 14:00', duration: '3小时' }
])

const statsSummary = ref([
  { type: '违规用药', count: 12, avgTime: 2.3 },
  { type: '偷排尾水', count: 8, avgTime: 3.5 },
  { type: '水质异常', count: 15, avgTime: 1.8 }
])

const statsChartRef = ref(null)
const efficiencyChartRef = ref(null)
let statsChart = null
let efficiencyChart = null

const filteredTasks = computed(() => {
  let result = pendingTasks.value
  if (taskTypeFilter.value !== 'all') {
    const typeMap = { violation: '违规用药', discharge: '偷排尾水', water: '水质异常' }
    result = result.filter(t => t.type === typeMap[taskTypeFilter.value])
  }
  return result
})

const getFlowStatusText = (status) => {
  const texts = { completed: '已完成', in_progress: '进行中', pending: '待处理' }
  return texts[status] || '未知'
}

const getEvidenceTypeText = (type) => {
  const texts = { 
    image: '图片', 
    video: '视频', 
    satellite: '卫星影像', 
    sensor: '传感器数据', 
    drone: '无人机影像', 
    document: '文档' 
  }
  return texts[type] || '其他'
}

const selectTask = (task) => {
  selectedTask.value = task
  currentStep.value = task.step
}

const startHandle = (task) => {
  selectTask(task)
  ElMessage.success('开始处理任务')
}

const executeTask = (task) => {
  selectTask(task)
  ElMessage.success('执行任务')
}

const uploadEvidence = (task) => {
  selectTask(task)
  uploadDialogVisible.value = true
}

const feedbackResult = (task) => {
  selectTask(task)
  ElMessage.success('反馈结果')
}

const batchDispatch = () => {
  if (selectedTasks.value.length === 0) {
    ElMessage.warning('请先选择要派发的任务')
    return
  }
  
  // 模拟批量派单操作
  ElMessageBox.confirm(`确定要批量派发 ${selectedTasks.value.length} 个任务吗？`, '批量派单', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'primary'
  }).then(() => {
    // 为每个选中的任务分配执法人员
    selectedTasks.value.forEach(task => {
      // 简单逻辑：轮询分配执法人员
      const staffIndex = selectedTasks.value.indexOf(task) % staffList.value.length
      const assignedStaff = staffList.value[staffIndex]
      task.assignee = assignedStaff.id
      task.step = 2 // 更新为执行中状态
      
      // 添加派单记录
      task.timeline.push({
        time: new Date().toLocaleTimeString('zh-CN'),
        action: '批量派单',
        type: 'primary',
        description: `系统批量派单给${assignedStaff.name}`,
        operator: '系统'
      })
    })
    
    ElMessage.success(`成功批量派发 ${selectedTasks.value.length} 个任务`)
    selectedTasks.value = [] // 清空选择
  })
}

const batchClose = () => {
  if (selectedTasks.value.length === 0) {
    ElMessage.warning('请先选择要结案的任务')
    return
  }
  
  // 模拟批量结案操作
  ElMessageBox.confirm(`确定要批量结案 ${selectedTasks.value.length} 个任务吗？`, '批量结案', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'success'
  }).then(() => {
    selectedTasks.value.forEach(task => {
      // 从待处理任务中移除
      const index = pendingTasks.value.findIndex(t => t.id === task.id)
      if (index > -1) {
        pendingTasks.value.splice(index, 1)
        // 添加到近期结案
        closedCases.value.unshift({
          id: task.id,
          title: task.title,
          closeTime: new Date().toLocaleString('zh-CN'),
          duration: '2小时'
        })
      }
    })
    
    ElMessage.success(`成功批量结案 ${selectedTasks.value.length} 个任务`)
    selectedTasks.value = [] // 清空选择
  })
}

const batchExport = () => {
  if (selectedTasks.value.length === 0) {
    ElMessage.warning('请先选择要导出的任务')
    return
  }
  
  // 模拟批量导出操作
  ElMessage.success(`正在导出 ${selectedTasks.value.length} 个任务的标准化报告，请稍候...`)
  
  // 模拟导出过程
  setTimeout(() => {
    ElMessage.success(`成功导出 ${selectedTasks.value.length} 个任务的报告`)
  }, 1500)
}

const clearSelection = () => {
  pendingTasks.value.forEach(task => {
    task.selected = false
  })
  selectedTasks.value = []
  ElMessage.success('已取消所有选择')
}

const createTask = () => {
  ElMessage.success('新建执法任务')
}

const refreshData = () => {
  ElMessage.success('数据已刷新')
}

const viewFlowDetail = (step) => {
  const stepInfo = {
    discovery: {
      title: '发现异常详情',
      content: '已通过空-水-岸协同监测系统发现3起违规行为：\n1. 违规用药（高风险）\n2. 偷排尾水（高风险）\n3. 水质异常（中风险）\n\n发现渠道：岸基摄像头、水质传感器、卫星遥感',
      time: '2025-07-15 08:30'
    },
    warning: {
      title: '预警推送详情',
      content: '已向以下执法人员推送预警信息：\n1. 张明（执法队长）\n2. 李华（执法队员）\n3. 王强（执法队员）\n\n推送方式：系统通知、短信提醒',
      time: '2025-07-15 09:00'
    },
    analysis: {
      title: 'AI分析详情',
      content: 'AI智能分析结果：\n- 违规用药案件：违规概率92%，风险等级高\n- 偷排尾水案件：违规概率88%，风险等级高\n- 水质异常案件：违规概率78%，风险等级中\n\n处置建议已生成并推送至执法人员',
      time: '2025-07-15 09:30'
    },
    enforcement: {
      title: '执法处置详情',
      content: '当前执法处置状态：\n- 待派单：2个任务\n- 执行中：1个任务\n- 已完成：0个任务\n\n执法人员在线状态：3人在线，1人忙碌',
      time: '2025-07-15 10:00'
    },
    feedback: {
      title: '结果反馈详情',
      content: '当前暂无反馈信息，请等待执法人员执行完毕后提交处置结果。\n\n系统将自动同步反馈信息至预警中心和应急管理模块。',
      time: '2025-07-15 10:30'
    }
  }
  
  const info = stepInfo[step]
  if (info) {
    ElMessageBox.alert(`<h4>${info.title}</h4><p style="margin: 16px 0;">${info.content}</p><p style="font-size: 12px; color: #909399;">更新时间：${info.time}</p>`, '流程详情', {
      dangerouslyUseHTMLString: true,
      confirmButtonText: '确定',
      type: 'primary'
    })
  }
}

const viewEvidence = (evidence) => {
  ElMessage.info(`查看证据: ${evidence.name}`)
}

const downloadEvidence = (evidence) => {
  ElMessage.success(`下载证据: ${evidence.name}`)
}

const deleteEvidence = (evidence, index) => {
  ElMessageBox.confirm(`确定要删除证据 "${evidence.name}" 吗？`, '确认删除', {
    type: 'danger',
    confirmButtonText: '确定',
    cancelButtonText: '取消'
  }).then(() => {
    if (selectedTask.value) {
      selectedTask.value.evidences.splice(index, 1)
      ElMessage.success('证据已删除')
    }
  })
}

const uploadNewEvidence = () => {
  uploadDialogVisible.value = true
}

const handleFileChange = (file) => {
  ElMessage.success(`文件已选择: ${file.name}`)
}

const submitPlan = () => {
  ElMessage.success('处置方案已提交，已同步至预警中心和应急管理模块')
}

const completeTask = () => {
  ElMessageBox.confirm('确定要完成此任务吗？', '确认', {
    type: 'success'
  }).then(() => {
    ElMessage.success('任务已完成')
    const index = pendingTasks.value.findIndex(t => t.id === selectedTask.value.id)
    if (index > -1) {
      pendingTasks.value.splice(index, 1)
      closedCases.value.unshift({
        id: selectedTask.value.id,
        title: selectedTask.value.title,
        closeTime: new Date().toLocaleString('zh-CN'),
        duration: '2小时'
      })
    }
    selectedTask.value = null
  })
}

const addProgressRecord = () => {
  ElMessage.success('添加进度记录')
}

const smartDispatch = () => {
  if (!selectedTask.value) {
    ElMessage.warning('请先选择一个执法任务')
    return
  }
  
  // 基于多维度数据计算最优执法人员
  const task = selectedTask.value
  const recommendedStaff = staffList.value
    .filter(staff => staff.status === 'online') // 只考虑在线人员
    .sort((a, b) => {
      // 综合评分：任务量少的优先，同角色优先
      let scoreA = 10 - a.taskCount
      let scoreB = 10 - b.taskCount
      
      // 任务类型匹配加分
      if (task.type === '违规用药' && a.role.includes('队长')) scoreA += 3
      if (task.type === '偷排尾水' && a.role.includes('队员')) scoreA += 2
      if (task.type === '水质异常' && a.role.includes('技术')) scoreA += 3
      
      if (task.type === '违规用药' && b.role.includes('队长')) scoreB += 3
      if (task.type === '偷排尾水' && b.role.includes('队员')) scoreB += 2
      if (task.type === '水质异常' && b.role.includes('技术')) scoreB += 3
      
      return scoreB - scoreA
    })[0]
  
  if (recommendedStaff) {
    // 生成派单理由
    let reason = `基于以下因素推荐：\n`
    reason += `1. 人员状态：${recommendedStaff.status === 'online' ? '在线' : '忙碌'}\n`
    reason += `2. 当前任务量：${recommendedStaff.taskCount}个（较少）\n`
    
    if (task.type === '违规用药' && recommendedStaff.role.includes('队长')) {
      reason += `3. 角色匹配：执法队长更适合处理严重违规案件\n`
    } else if (task.type === '偷排尾水' && recommendedStaff.role.includes('队员')) {
      reason += `3. 角色匹配：执法队员熟悉现场核查流程\n`
    } else if (task.type === '水质异常' && recommendedStaff.role.includes('技术')) {
      reason += `3. 角色匹配：技术支持人员精通水质检测分析\n`
    }
    
    ElMessageBox.confirm(
      `<h4>智能派单推荐</h4>
      <p>推荐执法人员：<strong>${recommendedStaff.name}</strong>（${recommendedStaff.role}）</p>
      <p style="margin: 12px 0;">派单理由：</p>
      <p style="padding-left: 20px; line-height: 1.5;">${reason}</p>
      <p style="color: #909399; font-size: 12px;">确认后将自动同步至预警中心和应急管理模块</p>`,
      '智能派单',
      {
        dangerouslyUseHTMLString: true,
        confirmButtonText: '确认派单',
        cancelButtonText: '取消',
        type: 'primary'
      }
    ).then(() => {
      selectedTask.value.assignee = recommendedStaff.id
      selectedTask.value.step = 2 // 更新任务状态为执行中
      
      // 添加派单记录到时间线
      selectedTask.value.timeline.push({
        time: new Date().toLocaleTimeString('zh-CN'),
        action: '智能派单',
        type: 'primary',
        description: `系统自动推荐并派单给${recommendedStaff.name}`,
        operator: '系统'
      })
      
      ElMessage.success(`已成功派单给 ${recommendedStaff.name}`)
    })
  } else {
    ElMessage.warning('暂无可用的执法人员')
  }
}

const initStatsChart = () => {
  if (!statsChartRef.value) return
  if (statsChart) statsChart.dispose()
  statsChart = echarts.init(statsChartRef.value)
  
  // 模拟不同时间段和区域的数据
  const dataMap = {
    week: {
      xAxis: ['周一', '周二', '周三', '周四', '周五', '周六', '周日'],
      violation: [3, 2, 4, 1, 2, 0, 0],
      discharge: [2, 1, 2, 3, 2, 1, 0],
      water: [4, 3, 2, 4, 5, 2, 1]
    },
    month: {
      xAxis: ['第1周', '第2周', '第3周', '第4周'],
      violation: [12, 10, 15, 8],
      discharge: [8, 12, 10, 14],
      water: [15, 18, 12, 16]
    },
    quarter: {
      xAxis: ['1月', '2月', '3月'],
      violation: [45, 52, 48],
      discharge: [42, 48, 55],
      water: [60, 65, 58]
    },
    year: {
      xAxis: ['Q1', 'Q2', 'Q3', 'Q4'],
      violation: [145, 160, 155, 170],
      discharge: [145, 155, 165, 175],
      water: [185, 195, 188, 200]
    }
  }
  
  // 根据选择的时间段获取数据
  const periodData = dataMap[statsPeriod.value]
  
  statsChart.setOption({
    tooltip: {
      trigger: 'axis',
      backgroundColor: 'rgba(13, 35, 57, 0.9)',
      borderColor: 'rgba(64, 158, 255, 0.3)',
      textStyle: { color: '#fff' },
      axisPointer: { type: 'shadow' }
    },
    legend: { 
      data: ['违规用药', '偷排尾水', '水质异常'],
      textStyle: { color: '#c0c4cc' },
      top: '5%'
    },
    grid: {
      left: '3%',
      right: '4%',
      bottom: '3%',
      top: '15%',
      containLabel: true
    },
    xAxis: {
      type: 'category',
      data: periodData.xAxis,
      axisLine: { lineStyle: { color: 'rgba(64, 158, 255, 0.3)' } },
      axisLabel: { color: '#c0c4cc', fontSize: 11 }
    },
    yAxis: {
      type: 'value',
      name: '数量',
      axisLine: { show: false },
      splitLine: { lineStyle: { color: 'rgba(64, 158, 255, 0.1)' } },
      axisLabel: { color: '#909399' }
    },
    series: [
      {
        name: '违规用药',
        type: 'bar',
        data: periodData.violation,
        itemStyle: {
          color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
            { offset: 0, color: '#F56C6C' },
            { offset: 1, color: 'rgba(245, 108, 108, 0.3)' }
          ]),
          borderRadius: [4, 4, 0, 0]
        }
      },
      {
        name: '偷排尾水',
        type: 'bar',
        data: periodData.discharge,
        itemStyle: {
          color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
            { offset: 0, color: '#E6A23C' },
            { offset: 1, color: 'rgba(230, 162, 60, 0.3)' }
          ]),
          borderRadius: [4, 4, 0, 0]
        }
      },
      {
        name: '水质异常',
        type: 'bar',
        data: periodData.water,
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
  
  // 添加图表点击事件，实现下钻功能
  statsChart.on('click', function(params) {
    const caseDetails = {
      '违规用药': [
        { id: 'EF20250715001', title: '疑似使用禁用药物', location: '太二酸菜鱼基地1-3号塘', time: '2025-07-15 08:30' },
        { id: 'EF20250714004', title: '超量使用抗生素', location: '恒兴南沙基地-5号塘', time: '2025-07-14 14:20' }
      ],
      '偷排尾水': [
        { id: 'EF20250714002', title: '尾水偷排行为', location: '恒兴南沙基地-尾水排放口', time: '2025-07-14 23:45' },
        { id: 'EF20250713005', title: '未按规定处理尾水', location: '佛山示范点-尾水排放口', time: '2025-07-13 18:30' }
      ],
      '水质异常': [
        { id: 'EF20250715003', title: '溶解氧严重不足', location: '广州示范点2-3号塘', time: '2025-07-15 10:23' },
        { id: 'EF20250714006', title: '氨氮含量超标', location: '肇庆示范点-1号塘', time: '2025-07-14 09:15' }
      ]
    }
    
    const details = caseDetails[params.seriesName]
    if (details) {
      let html = `<h4>${params.seriesName} - ${params.name} 详细案件</h4>`
      html += '<div style="max-height: 300px; overflow-y: auto; margin: 16px 0;">'  
      details.forEach(caseItem => {
        html += `<div style="padding: 8px; border-bottom: 1px solid rgba(64, 158, 255, 0.2); margin-bottom: 8px;">
          <div style="font-weight: 600; color: #fff;">${caseItem.title}</div>
          <div style="font-size: 12px; color: #909399; margin-top: 4px;">地点：${caseItem.location}</div>
          <div style="font-size: 12px; color: #909399;">时间：${caseItem.time}</div>
        </div>`
      })
      html += '</div>'
      
      ElMessageBox.alert(html, '案件详情', {
        dangerouslyUseHTMLString: true,
        confirmButtonText: '确定',
        type: 'primary',
        customClass: 'case-detail-dialog'
      })
    }
  })
}

const initEfficiencyChart = () => {
  if (!efficiencyChartRef.value) return
  if (efficiencyChart) efficiencyChart.dispose()
  efficiencyChart = echarts.init(efficiencyChartRef.value)
  
  const days = parseInt(efficiencyPeriod.value)
  const dates = []
  const avgTimeData = []
  const closeRateData = []
  
  const now = new Date()
  for (let i = days - 1; i >= 0; i--) {
    const date = new Date(now)
    date.setDate(date.getDate() - i)
    dates.push(`${date.getMonth() + 1}/${date.getDate()}`)
    avgTimeData.push((2 + Math.random() * 2).toFixed(1))
    closeRateData.push((85 + Math.random() * 10).toFixed(0))
  }
  
  efficiencyChart.setOption({
    tooltip: {
      trigger: 'axis',
      backgroundColor: 'rgba(13, 35, 57, 0.9)',
      borderColor: 'rgba(64, 158, 255, 0.3)',
      textStyle: { color: '#fff' }
    },
    legend: { 
      data: ['平均处置时长', '结案率'],
      textStyle: { color: '#c0c4cc' }
    },
    grid: {
      left: '3%',
      right: '4%',
      bottom: '3%',
      top: '15%',
      containLabel: true
    },
    xAxis: {
      type: 'category',
      data: dates,
      axisLine: { lineStyle: { color: 'rgba(64, 158, 255, 0.3)' } },
      axisLabel: { color: '#c0c4cc', fontSize: 10 }
    },
    yAxis: [
      {
        type: 'value',
        name: '时长(小时)',
        position: 'left',
        axisLine: { show: false },
        splitLine: { lineStyle: { color: 'rgba(64, 158, 255, 0.1)' } },
        axisLabel: { color: '#909399' }
      },
      {
        type: 'value',
        name: '结案率(%)',
        position: 'right',
        max: 100,
        axisLine: { show: false },
        splitLine: { lineStyle: { color: 'rgba(64, 158, 255, 0.1)' } },
        axisLabel: { color: '#909399' }
      }
    ],
    series: [
      {
        name: '平均处置时长',
        type: 'line',
        smooth: true,
        data: avgTimeData,
        itemStyle: { color: '#409EFF' },
        yAxisIndex: 0,
        areaStyle: {
          color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
            { offset: 0, color: 'rgba(64, 158, 255, 0.3)' },
            { offset: 1, color: 'rgba(64, 158, 255, 0.05)' }
          ])
        }
      },
      {
        name: '结案率',
        type: 'line',
        smooth: true,
        data: closeRateData,
        itemStyle: { color: '#67C23A' },
        yAxisIndex: 1
      }
    ]
  })
}

const handleResize = () => {
  statsChart?.resize()
  efficiencyChart?.resize()
}

onMounted(() => {
  initStatsChart()
  initEfficiencyChart()
  window.addEventListener('resize', handleResize)
})

onUnmounted(() => {
  window.removeEventListener('resize', handleResize)
  statsChart?.dispose()
  efficiencyChart?.dispose()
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

/* 响应式设计 */
@media screen and (max-width: 1400px) {
  .page-body {
    .left-section {
      width: 320px;
    }
    
    .right-section {
      width: 280px;
    }
  }
}

@media screen and (max-width: 1200px) {
  .page-body {
    flex-direction: column;
    overflow: auto;
    
    .left-section {
      width: 100%;
      max-height: 400px;
    }
    
    .center-section {
      width: 100%;
      min-height: 600px;
    }
    
    .right-section {
      width: 100%;
      flex-direction: row;
      flex-wrap: wrap;
      
      .panel-card {
        width: calc(50% - 8px);
      }
    }
  }
  
  .process-flow {
    .flow-step {
      padding: 10px 16px;
      
      .step-icon {
        width: 36px;
        height: 36px;
        
        .el-icon {
          font-size: 18px;
        }
      }
      
      .step-label {
        font-size: 11px;
      }
      
      .step-status {
        font-size: 9px;
      }
      
      .step-info {
        font-size: 9px;
        max-width: 120px;
      }
    }
  }
}

@media screen and (max-width: 768px) {
  .page-header {
    flex-direction: column;
    align-items: flex-start;
    gap: 12px;
    
    .header-actions {
      width: 100%;
      justify-content: space-between;
    }
  }
  
  .process-flow {
    flex-wrap: wrap;
    gap: 12px;
    
    .flow-step {
      width: calc(33.333% - 8px);
      margin-bottom: 12px;
    }
    
    .flow-arrow {
      display: none;
    }
  }
  
  .page-body {
    .right-section {
      .panel-card {
        width: 100%;
      }
    }
  }
  
  .task-item {
    flex-direction: column;
    align-items: flex-start;
    
    .task-actions {
      width: 100%;
      flex-direction: row;
      justify-content: flex-end;
      margin-top: 12px;
    }
  }
  
  .detail-tabs {
    .el-tabs__header {
      padding: 0 10px;
    }
    
    .el-tabs__nav {
      flex-wrap: wrap;
    }
  }
  
  .detail-actions {
    flex-direction: column;
    gap: 10px;
  }
}

@media screen and (max-width: 480px) {
  .page-header {
    .header-title {
      h2 {
        font-size: 16px;
      }
    }
  }
  
  .process-flow {
    .flow-step {
      width: 100%;
      flex-direction: row;
      justify-content: flex-start;
      gap: 12px;
      
      .step-icon {
        margin-bottom: 0;
      }
      
      .step-info {
        display: none;
      }
    }
  }
  
  .task-item {
    padding: 10px;
    
    .task-actions {
      flex-wrap: wrap;
      gap: 6px;
      
      .el-button {
        padding: 4px 8px;
        font-size: 12px;
      }
    }
  }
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
    padding: 12px 20px;
    border-radius: 8px;
    transition: all 0.3s ease;
    cursor: pointer;
    position: relative;
    
    &:hover {
      transform: translateY(-2px);
    }
    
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
    
    &.completed {
      .step-icon {
        background: linear-gradient(135deg, #67C23A 0%, #5dafab 100%);
        box-shadow: 0 0 20px rgba(103, 194, 58, 0.5);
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
      font-weight: 500;
    }
    
    .step-status {
      font-size: 10px;
      color: #67C23A;
      margin-top: 4px;
    }
    
    .step-info {
      font-size: 10px;
      color: #909399;
      margin-top: 4px;
      padding: 4px 8px;
      background: rgba(0, 0, 0, 0.2);
      border-radius: 4px;
      max-width: 150px;
      text-align: center;
      line-height: 1.4;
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

.header-controls {
  display: flex;
  align-items: center;
  gap: 12px;
}

.stats-filters {
  display: flex;
  align-items: center;
  gap: 10px;
}

.batch-actions {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 8px 12px;
  background: rgba(64, 158, 255, 0.1);
  border: 1px solid rgba(64, 158, 255, 0.3);
  border-radius: 6px;
  margin-bottom: 12px;
  
  .selected-count {
    font-size: 13px;
    color: #409eff;
    font-weight: 500;
  }
}

.task-list {
  display: flex;
  flex-direction: column;
  gap: 16px;
  
  .task-item {
    display: flex;
    padding: 16px;
    background: rgba(64, 158, 255, 0.05);
    border: 1px solid rgba(64, 158, 255, 0.15);
    border-radius: 10px;
    cursor: pointer;
    transition: all 0.3s ease;
    box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
    
    &:hover, &.selected {
      background: rgba(64, 158, 255, 0.15);
      border-color: rgba(64, 158, 255, 0.4);
      box-shadow: 0 4px 16px rgba(64, 158, 255, 0.2);
      transform: translateY(-2px);
    }
    
    .task-priority {
      width: 4px;
      border-radius: 2px;
      margin-right: 16px;
      flex-shrink: 0;
      
      &.high { 
        background: linear-gradient(180deg, #F56C6C 0%, #e34c4c 100%);
        box-shadow: 0 0 10px rgba(245, 108, 108, 0.4);
      }
      &.medium { 
        background: linear-gradient(180deg, #E6A23C 0%, #d4902c 100%);
        box-shadow: 0 0 10px rgba(230, 162, 60, 0.4);
      }
    }
    
    .task-content {
      flex: 1;
      min-width: 0;
      margin-right: 16px;
    }
    
    .task-header {
      display: flex;
      justify-content: space-between;
      align-items: center;
      margin-bottom: 8px;
      
      .task-type {
        font-size: 13px;
        color: #409EFF;
        font-weight: 600;
        padding: 2px 8px;
        background: rgba(64, 158, 255, 0.1);
        border-radius: 12px;
      }
      
      .task-time {
        font-size: 12px;
        color: #909399;
        background: rgba(0, 0, 0, 0.2);
        padding: 2px 8px;
        border-radius: 12px;
      }
    }
    
    .task-title {
      font-size: 15px;
      font-weight: 600;
      color: #fff;
      margin: 0 0 8px 0;
      line-height: 1.4;
    }
    
    .task-desc {
      font-size: 13px;
      color: #c0c4cc;
      margin: 0 0 10px 0;
      line-height: 1.6;
      display: -webkit-box;
      -webkit-line-clamp: 2;
      -webkit-box-orient: vertical;
      overflow: hidden;
      text-overflow: ellipsis;
    }
    
    .task-meta {
      display: flex;
      align-items: center;
      gap: 6px;
      margin-bottom: 12px;
      font-size: 13px;
      color: #909399;
      padding: 6px 10px;
      background: rgba(0, 0, 0, 0.1);
      border-radius: 6px;
      
      .el-icon {
        color: #409EFF;
      }
    }
    
    .task-flow {
      margin-bottom: 12px;
      
      .el-steps {
        .el-step__title {
          font-size: 11px;
          color: #909399;
        }
        
        .el-step.is-finish .el-step__title {
          color: #67C23A;
        }
        
        .el-step.is-active .el-step__title {
          color: #409EFF;
          font-weight: 600;
        }
      }
    }
    
    .task-actions {
      display: flex;
      flex-direction: column;
      gap: 6px;
      flex-shrink: 0;
      
      .el-button {
        padding: 6px 12px;
        font-size: 12px;
        border-radius: 6px;
        
        &:hover {
          transform: translateY(-1px);
        }
      }
    }
  }
}

.detail-tabs {
  .tab-content {
    padding: 16px 0;
  }
}

.info-section {
  margin-bottom: 20px;
  
  h4 {
    font-size: 14px;
    font-weight: 600;
    color: #fff;
    margin: 0 0 12px 0;
  }
}

.ai-analysis {
  display: flex;
  flex-direction: column;
  gap: 16px;
  padding: 16px;
  background: rgba(64, 158, 255, 0.05);
  border-radius: 8px;
  border: 1px solid rgba(64, 158, 255, 0.2);
  
  .analysis-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
    margin-bottom: 8px;
    
    .ai-badge {
      display: flex;
      align-items: center;
      gap: 6px;
      padding: 6px 12px;
      background: linear-gradient(135deg, #409EFF 0%, #337ecc 100%);
      border-radius: 20px;
      font-size: 12px;
      font-weight: 600;
      color: #fff;
    }
    
    .analysis-time {
      font-size: 11px;
      color: #909399;
    }
  }
  
  .analysis-item {
    display: flex;
    align-items: center;
    gap: 12px;
    
    &.full {
      flex-direction: column;
      align-items: flex-start;
      width: 100%;
    }
    
    .analysis-label {
      font-size: 13px;
      color: #c0c4cc;
      min-width: 90px;
      font-weight: 500;
    }
    
    .probability-display {
      flex: 1;
      position: relative;
      
      .probability-value {
        position: absolute;
        right: 10px;
        top: 50%;
        transform: translateY(-50%);
        font-size: 14px;
        font-weight: 600;
        color: #409EFF;
      }
    }
    
    .suggestion-content {
      flex: 1;
      display: flex;
      align-items: flex-start;
      gap: 12px;
      font-size: 13px;
      color: #fff;
      line-height: 1.6;
      padding: 12px;
      background: rgba(0, 0, 0, 0.2);
      border-radius: 6px;
      border-left: 4px solid #409EFF;
      
      .suggestion-icon {
        width: 32px;
        height: 32px;
        border-radius: 50%;
        background: linear-gradient(135deg, #409EFF 0%, #66b1ff 100%);
        display: flex;
        align-items: center;
        justify-content: center;
        flex-shrink: 0;
        
        .el-icon {
          font-size: 16px;
          color: #fff;
        }
      }
      
      .suggestion-text {
        flex: 1;
      }
    }
    
    .tech-basis {
      flex: 1;
      display: flex;
      flex-direction: column;
      gap: 8px;
      width: 100%;
      
      .basis-item {
        display: flex;
        align-items: center;
        gap: 8px;
        padding: 8px 12px;
        background: rgba(0, 0, 0, 0.2);
        border-radius: 4px;
        font-size: 12px;
        color: #c0c4cc;
        
        .el-icon {
          color: #409EFF;
        }
      }
    }
  }
}

.evidence-chain {
  display: flex;
  flex-direction: column;
  gap: 12px;
  margin-bottom: 16px;
  
  .evidence-item {
    display: flex;
    gap: 12px;
    padding: 12px;
    background: rgba(0, 0, 0, 0.2);
    border-radius: 6px;
    border-left: 3px solid #409EFF;
    
    .evidence-type {
      display: flex;
      align-items: center;
      gap: 6px;
      font-size: 12px;
      color: #409EFF;
      font-weight: 500;
      
      .evidence-icon {
        font-size: 16px;
        
        &.image { color: #409EFF; }
        &.video { color: #67C23A; }
        &.satellite { color: #E6A23C; }
        &.sensor { color: #F56C6C; }
        &.drone { color: #909399; }
        &.document { color: #C0C4CC; }
      }
    }
    
    .evidence-content {
        flex: 1;
        display: flex;
        flex-direction: column;
        gap: 4px;
        
        .evidence-name {
          font-size: 13px;
          font-weight: 600;
          color: #fff;
        }
        
        .evidence-time {
          font-size: 11px;
          color: #909399;
        }
        
        .evidence-source {
          font-size: 11px;
          color: #c0c4cc;
          
          .source-label {
            margin-right: 4px;
          }
          
          .source-value {
            color: #409EFF;
          }
        }
        
        .evidence-description {
          font-size: 12px;
          color: #c0c4cc;
          line-height: 1.4;
          margin-top: 2px;
          padding: 4px 8px;
          background: rgba(0, 0, 0, 0.2);
          border-radius: 4px;
        }
      }
    
    .evidence-actions {
      display: flex;
      flex-direction: column;
      gap: 6px;
    }
  }
}

.upload-section {
  display: flex;
  justify-content: center;
  padding: 16px;
  border-top: 1px solid rgba(64, 158, 255, 0.15);
  margin-top: 16px;
}

.disposal-plan {
  .plan-section {
    margin-bottom: 20px;
    
    h4 {
      font-size: 14px;
      font-weight: 600;
      color: #fff;
      margin: 0 0 12px 0;
    }
  }
}

.execution-progress {
  .timeline-item {
    .timeline-title {
      font-size: 14px;
      font-weight: 600;
      color: #fff;
      margin-bottom: 4px;
    }
    
    .timeline-desc {
      font-size: 13px;
      color: #c0c4cc;
      margin-bottom: 4px;
    }
    
    .timeline-operator {
      font-size: 12px;
      color: #909399;
    }
  }
  
  .progress-actions {
    display: flex;
    justify-content: center;
    padding: 16px;
    border-top: 1px solid rgba(64, 158, 255, 0.15);
    margin-top: 16px;
  }
}

.detail-actions {
  display: flex;
  justify-content: center;
  gap: 16px;
  padding: 16px;
  border-top: 1px solid rgba(64, 158, 255, 0.15);
  margin-top: 16px;
}

.chart-container {
  height: 200px;
  width: 100%;
}

.stats-summary {
  display: flex;
  flex-direction: column;
  gap: 12px;
  margin-top: 16px;
  
  .summary-item {
    display: flex;
    justify-content: space-between;
    align-items: center;
    padding: 10px;
    background: rgba(64, 158, 255, 0.05);
    border-radius: 6px;
    
    .summary-label {
      font-size: 13px;
      color: #c0c4cc;
    }
    
    .summary-value {
      font-size: 18px;
      font-weight: 700;
      color: #409EFF;
    }
    
    .summary-time {
      font-size: 11px;
      color: #909399;
    }
  }
}

.staff-list {
  display: flex;
  flex-direction: column;
  gap: 12px;
  
  .staff-item {
    display: flex;
    align-items: center;
    gap: 12px;
    padding: 10px;
    background: rgba(64, 158, 255, 0.05);
    border-radius: 6px;
    
    .staff-info {
      flex: 1;
      display: flex;
      flex-direction: column;
      gap: 2px;
      
      .staff-name {
        font-size: 14px;
        font-weight: 600;
        color: #fff;
      }
      
      .staff-role {
        font-size: 12px;
        color: #c0c4cc;
      }
      
      .staff-tasks {
        font-size: 11px;
        color: #909399;
      }
    }
    
    .staff-status {
      font-size: 11px;
      padding: 2px 8px;
      border-radius: 10px;
      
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
    gap: 10px;
    padding: 10px;
    background: rgba(103, 194, 58, 0.05);
    border-radius: 6px;
    
    .success-icon {
      font-size: 16px;
      color: #67C23A;
    }
    
    .closed-info {
      flex: 1;
      display: flex;
      flex-direction: column;
      gap: 2px;
      
      .closed-title {
        font-size: 13px;
        font-weight: 600;
        color: #fff;
      }
      
      .closed-time {
        font-size: 11px;
        color: #909399;
      }
      
      .closed-duration {
        font-size: 11px;
        color: #c0c4cc;
      }
    }
  }
}

.upload-icon {
  font-size: 48px;
  color: #409EFF;
  margin-bottom: 16px;
}

.upload-text {
  font-size: 14px;
  color: #c0c4cc;
}

.upload-tip {
  font-size: 12px;
  color: #909399;
  margin-top: 8px;
}

:deep(.el-upload-dragger) {
  background: rgba(64, 158, 255, 0.05);
  border: 2px dashed rgba(64, 158, 255, 0.3);
  border-radius: 8px;
  padding: 40px;
}

:deep(.staff-option) {
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 8px 0;
}

@media (max-width: 1600px) {
  .page-body {
    .left-section {
      width: 340px;
    }
    
    .right-section {
      width: 300px;
    }
  }
}

@media (max-width: 1200px) {
  .page-body {
    flex-direction: column;
    
    .left-section, .center-section, .right-section {
      width: 100%;
    }
  }
}
</style>
