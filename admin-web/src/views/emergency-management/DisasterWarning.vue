<template>
  <div class="disaster-warning-container">
    <!-- 页面标题 -->
    <div class="page-header">
      <h2>{{ $route.meta.title }}</h2>
      <div class="header-actions">
        <el-button type="primary" @click="refreshData">
          <el-icon><Refresh /></el-icon>刷新数据
        </el-button>
        <el-button type="success" @click="openAddWarningModal">
          <el-icon><Plus /></el-icon>新增预警
        </el-button>
      </div>
    </div>

    <!-- 实时预警监控面板 -->
    <div class="dashboard-section">
      <el-card class="dashboard-card">
        <template #header>
          <div class="card-header">
            <span>实时预警监控</span>
            <el-select v-model="currentLevel" placeholder="预警级别" size="small">
              <el-option label="全部" value="" />
              <el-option label="特别重大(I级)" value="1" />
              <el-option label="重大(II级)" value="2" />
              <el-option label="较大(III级)" value="3" />
              <el-option label="一般(IV级)" value="4" />
            </el-select>
          </div>
        </template>
        <div class="warning-list">
          <el-timeline>
            <el-timeline-item
              v-for="warning in filteredWarnings"
              :key="warning.id"
              :timestamp="warning.createTime"
              :type="getWarningType(warning.level)"
              :color="getWarningColor(warning.level)"
            >
              <el-card shadow="hover" class="warning-card">
                <div class="warning-header">
                  <div class="warning-title">{{ warning.title }}</div>
                  <el-tag :type="getWarningType(warning.level)">{{ getWarningLevelText(warning.level) }}</el-tag>
                </div>
                <div class="warning-content">
                  <p><strong>灾害类型:</strong> {{ getDisasterTypeText(warning.disasterType) }}</p>
                  <p><strong>影响区域:</strong> {{ warning.affectedArea }}</p>
                  <p><strong>预警内容:</strong> {{ warning.content }}</p>
                  <p><strong>发布部门:</strong> {{ warning.publishDept }}</p>
                </div>
                <div class="warning-actions">
                  <el-button size="small" type="primary" @click="viewWarningDetail(warning)">
                    <el-icon><View /></el-icon>查看详情
                  </el-button>
                  <el-button size="small" type="success" @click="handleWarningResponse(warning)">
                    <el-icon><Check /></el-icon>响应处理
                  </el-button>
                  <el-button size="small" type="warning" @click="openPublishModal(warning)" :disabled="warning.published">
                    <el-icon><Upload /></el-icon>发布预警
                  </el-button>
                  <el-button size="small" type="danger" @click="cancelWarning(warning)">
                    <el-icon><Delete /></el-icon>取消预警
                  </el-button>
                </div>
              </el-card>
            </el-timeline-item>
          </el-timeline>
          <div v-if="filteredWarnings.length === 0" class="empty-warnings">
            <el-empty description="暂无预警信息" />
          </div>
        </div>
      </el-card>
    </div>

    <!-- 预警信息采集与整合 -->
    <div class="data-collection-section">
      <el-card class="collection-card">
        <template #header>
          <div class="card-header">
            <span>预警信息采集与整合</span>
          </div>
        </template>
        <div class="collection-content">
          <el-tabs v-model:active-name="activeCollectionTab" type="card">
            <el-tab-pane label="手动录入" name="manual">
              <el-form :model="manualWarningForm" :rules="manualWarningRules" ref="manualWarningFormRef" label-width="100px">
                <el-row :gutter="20">
                  <el-col :span="12">
                    <el-form-item label="灾害类型" prop="disasterType">
                      <el-select v-model="manualWarningForm.disasterType" placeholder="请选择灾害类型">
                        <el-option label="自然灾害" value="natural">
                          <el-select v-model="manualWarningForm.naturalType" placeholder="请选择具体类型">
                            <el-option label="台风" value="typhoon" />
                            <el-option label="暴雨" value="rainstorm" />
                            <el-option label="洪水" value="flood" />
                            <el-option label="地震" value="earthquake" />
                            <el-option label="海啸" value="tsunami" />
                            <el-option label="风暴潮" value="stormSurge" />
                          </el-select>
                        </el-option>
                        <el-option label="事故灾难" value="accident">
                          <el-select v-model="manualWarningForm.accidentType" placeholder="请选择具体类型">
                            <el-option label="船舶事故" value="shipAccident" />
                            <el-option label="污染事故" value="pollution" />
                            <el-option label="火灾爆炸" value="fireExplosion" />
                            <el-option label="设施故障" value="facilityFailure" />
                          </el-select>
                        </el-option>
                        <el-option label="公共卫生事件" value="publicHealth">
                          <el-select v-model="manualWarningForm.healthType" placeholder="请选择具体类型">
                            <el-option label="疫情" value="epidemic" />
                            <el-option label="食物中毒" value="foodPoisoning" />
                            <el-option label="职业病" value="occupationalDisease" />
                          </el-select>
                        </el-option>
                        <el-option label="社会安全事件" value="socialSecurity">
                          <el-select v-model="manualWarningForm.securityType" placeholder="请选择具体类型">
                            <el-option label="群体性事件" value="massEvent" />
                            <el-option label="恐怖袭击" value="terrorAttack" />
                            <el-option label="刑事案件" value="criminalCase" />
                          </el-select>
                        </el-option>
                      </el-select>
                    </el-form-item>
                    <el-form-item label="预警标题" prop="title">
                      <el-input v-model="manualWarningForm.title" placeholder="请输入预警标题" />
                    </el-form-item>
                    <el-form-item label="影响区域" prop="affectedArea">
                      <el-input v-model="manualWarningForm.affectedArea" placeholder="请输入影响区域" />
                    </el-form-item>
                    <el-form-item label="发布部门" prop="publishDept">
                      <el-input v-model="manualWarningForm.publishDept" placeholder="请输入发布部门" />
                    </el-form-item>
                  </el-col>
                  <el-col :span="12">
                    <el-form-item label="预警级别" prop="level">
                      <el-select v-model="manualWarningForm.level" placeholder="请选择预警级别">
                        <el-option label="特别重大(I级)" value="1" />
                        <el-option label="重大(II级)" value="2" />
                        <el-option label="较大(III级)" value="3" />
                        <el-option label="一般(IV级)" value="4" />
                      </el-select>
                    </el-form-item>
                    <el-form-item label="预警内容" prop="content">
                      <el-input v-model="manualWarningForm.content" type="textarea" :rows="4" placeholder="请输入预警内容" />
                    </el-form-item>
                    <el-form-item label="预警期限" prop="validity">
                      <el-date-picker
                        v-model="manualWarningForm.validity"
                        type="datetime"
                        placeholder="请选择预警期限"
                        format="YYYY-MM-DD HH:mm"
                        value-format="YYYY-MM-DD HH:mm"
                      />
                    </el-form-item>
                  </el-col>
                </el-row>
                <el-form-item>
                  <el-button type="primary" @click="submitManualWarning">提交预警</el-button>
                  <el-button @click="resetManualWarning">重置</el-button>
                </el-form-item>
              </el-form>
            </el-tab-pane>
            <el-tab-pane label="自动接入" name="auto">
              <div class="auto-collection">
                <div class="data-source-list">
                  <el-card v-for="source in dataSources" :key="source.id" shadow="hover" class="source-card">
                    <div class="source-header">
                      <div class="source-name">{{ source.name }}</div>
                      <el-switch v-model="source.connected" @change="toggleDataSource(source)" />
                    </div>
                    <div class="source-content">
                      <p><strong>类型:</strong> {{ source.type }}</p>
                      <p><strong>状态:</strong> <el-tag :type="source.status === 'online' ? 'success' : 'danger'">{{ source.status === 'online' ? '在线' : '离线' }}</el-tag></p>
                      <p><strong>最后同步:</strong> {{ source.lastSync || '从未同步' }}</p>
                    </div>
                    <div class="source-actions">
                      <el-button size="small" type="primary" @click="syncDataSource(source)">
                        <el-icon><Refresh /></el-icon>立即同步
                      </el-button>
                    </div>
                  </el-card>
                </div>
              </div>
            </el-tab-pane>
          </el-tabs>
        </div>
      </el-card>
    </div>

    <!-- 风险评估与预警级别判定 -->
    <div class="risk-assessment-section">
      <el-card class="assessment-card">
        <template #header>
          <div class="card-header">
            <span>风险评估与预警级别判定</span>
          </div>
        </template>
        <div class="assessment-content">
          <el-form :model="riskAssessmentForm" label-width="120px">
            <el-row :gutter="20">
              <el-col :span="12">
                <el-form-item label="灾害类型">
                  <el-select v-model="riskAssessmentForm.disasterType" placeholder="请选择灾害类型">
                    <el-option label="台风" value="typhoon" />
                    <el-option label="暴雨" value="rainstorm" />
                    <el-option label="洪水" value="flood" />
                    <el-option label="船舶事故" value="shipAccident" />
                    <el-option label="污染事故" value="pollution" />
                  </el-select>
                </el-form-item>
                <el-form-item label="强度指数">
                  <el-slider v-model="riskAssessmentForm.intensity" :min="0" :max="10" :marks="{0: '0', 5: '5', 10: '10'}" />
                  <span class="slider-value">{{ riskAssessmentForm.intensity }}</span>
                </el-form-item>
                <el-form-item label="影响范围">
                  <el-slider v-model="riskAssessmentForm.affectedRange" :min="0" :max="10" :marks="{0: '0', 5: '5', 10: '10'}" />
                  <span class="slider-value">{{ riskAssessmentForm.affectedRange }}</span>
                </el-form-item>
              </el-col>
              <el-col :span="12">
                <el-form-item label="人群密度">
                  <el-slider v-model="riskAssessmentForm.populationDensity" :min="0" :max="10" :marks="{0: '0', 5: '5', 10: '10'}" />
                  <span class="slider-value">{{ riskAssessmentForm.populationDensity }}</span>
                </el-form-item>
                <el-form-item label="基础设施脆弱性">
                  <el-slider v-model="riskAssessmentForm.infraVulnerability" :min="0" :max="10" :marks="{0: '0', 5: '5', 10: '10'}" />
                  <span class="slider-value">{{ riskAssessmentForm.infraVulnerability }}</span>
                </el-form-item>
                <el-form-item label="应急能力">
                  <el-slider v-model="riskAssessmentForm.emergencyCapability" :min="0" :max="10" :marks="{0: '0', 5: '5', 10: '10'}" />
                  <span class="slider-value">{{ riskAssessmentForm.emergencyCapability }}</span>
                </el-form-item>
              </el-col>
            </el-row>
            <el-form-item>
              <el-button type="primary" @click="calculateRiskLevel">计算风险等级</el-button>
            </el-form-item>
            <div v-if="calculatedLevel" class="assessment-result">
              <h3>评估结果</h3>
              <div class="risk-level">
                <strong>风险等级:</strong> 
                <el-tag :type="getWarningType(calculatedLevel)">
                  {{ getWarningLevelText(calculatedLevel) }}
                </el-tag>
              </div>
              <div class="risk-score">
                <strong>风险得分:</strong> {{ calculatedScore.toFixed(2) }}
              </div>
              <div class="risk-suggestion">
                <strong>建议措施:</strong> {{ getRiskSuggestion(calculatedLevel) }}
              </div>
            </div>
          </el-form>
        </div>
      </el-card>
    </div>

    <!-- 历史预警数据查询与统计 -->
    <div class="history-statistics-section">
      <el-card class="statistics-card">
        <template #header>
          <div class="card-header">
            <span>历史预警数据查询与统计</span>
          </div>
        </template>
        <div class="statistics-content">
          <div class="filter-section">
            <el-form :model="historyFilter" :inline="true" class="filter-form">
              <el-form-item label="灾害类型">
                <el-select v-model="historyFilter.disasterType" placeholder="请选择灾害类型">
                  <el-option label="全部" value="" />
                  <el-option label="自然灾害" value="natural" />
                  <el-option label="事故灾难" value="accident" />
                  <el-option label="公共卫生事件" value="publicHealth" />
                  <el-option label="社会安全事件" value="socialSecurity" />
                </el-select>
              </el-form-item>
              <el-form-item label="预警级别">
                <el-select v-model="historyFilter.level" placeholder="请选择预警级别">
                  <el-option label="全部" value="" />
                  <el-option label="特别重大(I级)" value="1" />
                  <el-option label="重大(II级)" value="2" />
                  <el-option label="较大(III级)" value="3" />
                  <el-option label="一般(IV级)" value="4" />
                </el-select>
              </el-form-item>
              <el-form-item label="时间范围">
                <el-date-picker
                  v-model="historyFilter.dateRange"
                  type="daterange"
                  range-separator="至"
                  start-placeholder="开始日期"
                  end-placeholder="结束日期"
                  format="YYYY-MM-DD"
                  value-format="YYYY-MM-DD"
                />
              </el-form-item>
              <el-form-item>
                <el-button type="primary" @click="queryHistoryWarnings">查询</el-button>
                <el-button @click="resetHistoryFilter">重置</el-button>
              </el-form-item>
            </el-form>
          </div>
          <div class="chart-section">
            <el-row :gutter="20">
              <el-col :span="12">
                <el-card class="chart-card">
                  <template #header>
                    <div class="card-header">
                      <span>预警级别统计</span>
                    </div>
                  </template>
                  <div class="chart-container">
                    <div id="levelChart" ref="levelChartRef"></div>
                  </div>
                </el-card>
              </el-col>
              <el-col :span="12">
                <el-card class="chart-card">
                  <template #header>
                    <div class="card-header">
                      <span>灾害类型统计</span>
                    </div>
                  </template>
                  <div class="chart-container">
                    <div id="typeChart" ref="typeChartRef"></div>
                  </div>
                </el-card>
              </el-col>
            </el-row>
          </div>
          <div class="history-list">
            <el-table :data="historyWarnings" stripe style="width: 100%">
              <el-table-column prop="title" label="预警标题" width="200" />
              <el-table-column prop="disasterType" label="灾害类型" width="120" :formatter="(row) => getDisasterTypeText(row.disasterType)" />
              <el-table-column prop="level" label="预警级别" width="120" :formatter="(row) => getWarningLevelText(row.level)" />
              <el-table-column prop="affectedArea" label="影响区域" width="150" />
              <el-table-column prop="publishDept" label="发布部门" width="150" />
              <el-table-column prop="createTime" label="发布时间" width="180" />
              <el-table-column prop="status" label="状态" width="100" :formatter="(row) => getWarningStatusText(row.status)" />
              <el-table-column label="操作" width="200" fixed="right">
                <template #default="scope">
                  <el-button size="small" type="primary" @click="viewWarningDetail(scope.row)">
                    <el-icon><Eye /></el-icon>查看详情
                  </el-button>
                  <el-button size="small" type="warning" @click="exportWarningData(scope.row)">
                    <el-icon><Download /></el-icon>导出
                  </el-button>
                </template>
              </el-table-column>
            </el-table>
            <div class="pagination-container">
              <el-pagination
                v-model:current-page="historyPageInfo.currentPage"
                v-model:page-size="historyPageInfo.pageSize"
                :page-sizes="[10, 20, 30, 50]"
                layout="total, sizes, prev, pager, next, jumper"
                :total="historyPageInfo.total"
                @size-change="handleSizeChange"
                @current-change="handleCurrentChange"
              />
            </div>
          </div>
        </div>
      </el-card>
    </div>

    <!-- 预警详情对话框 -->
    <el-dialog v-model="warningDetailVisible" title="预警详情" width="70%">
      <div v-if="currentWarning" class="warning-detail">
        <el-descriptions :column="1" border>
          <el-descriptions-item label="预警标题">{{ currentWarning.title }}</el-descriptions-item>
          <el-descriptions-item label="灾害类型">{{ getDisasterTypeText(currentWarning.disasterType) }}</el-descriptions-item>
          <el-descriptions-item label="预警级别">{{ getWarningLevelText(currentWarning.level) }}</el-descriptions-item>
          <el-descriptions-item label="影响区域">{{ currentWarning.affectedArea }}</el-descriptions-item>
          <el-descriptions-item label="预警内容">{{ currentWarning.content }}</el-descriptions-item>
          <el-descriptions-item label="发布部门">{{ currentWarning.publishDept }}</el-descriptions-item>
          <el-descriptions-item label="发布时间">{{ currentWarning.createTime }}</el-descriptions-item>
          <el-descriptions-item label="预警期限">{{ currentWarning.validity }}</el-descriptions-item>
          <el-descriptions-item label="状态">{{ getWarningStatusText(currentWarning.status) }}</el-descriptions-item>
          <el-descriptions-item label="响应部门">{{ currentWarning.responseDept || '未响应' }}</el-descriptions-item>
          <el-descriptions-item label="响应时间">{{ currentWarning.responseTime || '未响应' }}</el-descriptions-item>
          <el-descriptions-item label="响应内容">{{ currentWarning.responseContent || '未响应' }}</el-descriptions-item>
        </el-descriptions>
      </div>
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="warningDetailVisible = false">关闭</el-button>
        </span>
      </template>
    </el-dialog>

    <!-- 预警响应对话框 -->
    <el-dialog v-model="warningResponseVisible" title="预警响应处理" width="60%">
      <el-form :model="responseForm" :rules="responseRules" ref="responseFormRef" label-width="100px">
        <el-form-item label="响应部门" prop="responseDept">
          <el-input v-model="responseForm.responseDept" placeholder="请输入响应部门" />
        </el-form-item>
        <el-form-item label="响应内容" prop="responseContent">
          <el-input v-model="responseForm.responseContent" type="textarea" :rows="4" placeholder="请输入响应处理内容" />
        </el-form-item>
        <el-form-item label="处理状态" prop="status">
          <el-select v-model="responseForm.status" placeholder="请选择处理状态">
            <el-option label="处理中" value="processing" />
            <el-option label="已解决" value="resolved" />
            <el-option label="已关闭" value="closed" />
          </el-select>
        </el-form-item>
      </el-form>
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="warningResponseVisible = false">取消</el-button>
          <el-button type="primary" @click="submitWarningResponse">提交响应</el-button>
        </span>
      </template>
    </el-dialog>

    <!-- 预警发布对话框 -->
    <el-dialog v-model="publishModalVisible" title="预警发布与推送" width="70%">
      <div v-if="currentPublishWarning" class="publish-content">
        <div class="warning-preview">
          <h3>预警信息预览</h3>
          <div class="preview-card">
            <div class="preview-header">
              <div class="preview-title">{{ currentPublishWarning.title }}</div>
              <el-tag :type="getWarningType(currentPublishWarning.level)">{{ getWarningLevelText(currentPublishWarning.level) }}</el-tag>
            </div>
            <div class="preview-content">
              <p><strong>灾害类型:</strong> {{ getDisasterTypeText(currentPublishWarning.disasterType) }}</p>
              <p><strong>影响区域:</strong> {{ currentPublishWarning.affectedArea }}</p>
              <p><strong>预警内容:</strong> {{ currentPublishWarning.content }}</p>
            </div>
          </div>
        </div>

        <div class="publish-settings">
          <h3>发布设置</h3>
          
          <!-- 发布渠道选择 -->
          <el-form-item label="发布渠道">
            <div class="select-all">
              <el-checkbox v-model="isAllChannelsSelected" @change="toggleSelectAllChannels">全选</el-checkbox>
            </div>
            <el-checkbox-group v-model="selectedChannels">
              <el-checkbox v-for="channel in publishChannels" :key="channel.id" :label="channel" :disabled="!channel.checked && selectedChannels.length === 0">
                {{ channel.name }}
              </el-checkbox>
            </el-checkbox-group>
          </el-form-item>

          <!-- 推送目标选择 -->
          <el-form-item label="推送目标">
            <div class="select-all">
              <el-checkbox v-model="isAllTargetsSelected" @change="toggleSelectAllTargets">全选</el-checkbox>
            </div>
            <el-checkbox-group v-model="selectedTargets">
              <el-checkbox v-for="target in publishTargets" :key="target.id" :label="target" :disabled="!target.checked && selectedTargets.length === 0">
                {{ target.name }} ({{ target.type === 'department' ? '部门' : target.type === 'public' ? '公众' : '媒体' }})
              </el-checkbox>
            </el-checkbox-group>
          </el-form-item>
        </div>
      </div>

      <template #footer>
        <span class="dialog-footer">
          <el-button @click="publishModalVisible = false">取消</el-button>
          <el-button type="primary" @click="submitPublish">确认发布</el-button>
        </span>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, onBeforeUnmount, computed } from 'vue'
import * as echarts from 'echarts'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Refresh, Plus, View, Check, Delete, Download } from '@element-plus/icons-vue'

// 实时预警列表
const warnings = ref([])
const currentLevel = ref('')

// 手动录入表单
const manualWarningForm = reactive({
  title: '',
  disasterType: '',
  naturalType: '',
  accidentType: '',
  healthType: '',
  securityType: '',
  level: '',
  affectedArea: '',
  content: '',
  publishDept: '',
  validity: ''
})

const manualWarningRules = reactive({
  title: [{ required: true, message: '请输入预警标题', trigger: 'blur' }],
  disasterType: [{ required: true, message: '请选择灾害类型', trigger: 'change' }],
  level: [{ required: true, message: '请选择预警级别', trigger: 'change' }],
  affectedArea: [{ required: true, message: '请输入影响区域', trigger: 'blur' }],
  content: [{ required: true, message: '请输入预警内容', trigger: 'blur' }],
  publishDept: [{ required: true, message: '请输入发布部门', trigger: 'blur' }],
  validity: [{ required: true, message: '请选择预警期限', trigger: 'change' }]
})

const manualWarningFormRef = ref(null)

// 自动接入数据源
const dataSources = ref([
  { id: 1, name: '气象部门API', type: '官方数据源', connected: true, status: 'online', lastSync: '2026-01-14 10:30:00' },
  { id: 2, name: '水利部门API', type: '官方数据源', connected: true, status: 'online', lastSync: '2026-01-14 10:25:00' },
  { id: 3, name: '地震监测站', type: '传感器数据', connected: false, status: 'offline', lastSync: '2026-01-14 09:45:00' },
  { id: 4, name: '海洋监测浮标', type: '传感器数据', connected: true, status: 'online', lastSync: '2026-01-14 10:35:00' },
  { id: 5, name: '社交媒体监控', type: '舆情数据', connected: true, status: 'online', lastSync: '2026-01-14 10:40:00' }
])

// 风险评估表单
const riskAssessmentForm = reactive({
  disasterType: '',
  intensity: 5,
  affectedRange: 5,
  populationDensity: 5,
  infraVulnerability: 5,
  emergencyCapability: 5
})

const calculatedLevel = ref('')
const calculatedScore = ref(0)

// 历史预警查询
const historyFilter = reactive({
  disasterType: '',
  level: '',
  dateRange: []
})

const historyWarnings = ref([])
const historyPageInfo = reactive({
  currentPage: 1,
  pageSize: 10,
  total: 0
})

// 图表引用
const levelChartRef = ref(null)
const typeChartRef = ref(null)
let levelChart = null
let typeChart = null

// 对话框状态
const warningDetailVisible = ref(false)
const warningResponseVisible = ref(false)
const currentWarning = ref(null)

// 响应表单
const responseForm = reactive({
  responseDept: '',
  responseContent: '',
  status: 'processing'
})

const responseRules = reactive({
  responseDept: [{ required: true, message: '请输入响应部门', trigger: 'blur' }],
  responseContent: [{ required: true, message: '请输入响应处理内容', trigger: 'blur' }],
  status: [{ required: true, message: '请选择处理状态', trigger: 'change' }]
})

const responseFormRef = ref(null)

// 标签页状态
const activeCollectionTab = ref('manual')

// 用户信息和权限控制
const userInfo = ref(JSON.parse(localStorage.getItem('userInfo')) || { username: 'admin', role: 'admin' })
const userPermissions = ref(['view', 'add', 'edit', 'delete', 'publish', 'export', 'backup']) // 实际项目中应从后端获取

// 预警发布与推送
const publishModalVisible = ref(false)
const currentPublishWarning = ref(null)

// 发布渠道
const publishChannels = ref([
  { id: 1, name: '短信推送', checked: true },
  { id: 2, name: '邮件通知', checked: true },
  { id: 3, name: '系统消息', checked: true },
  { id: 4, name: '微信公众号', checked: false },
  { id: 5, name: '官方网站', checked: false }
])

// 推送目标
const publishTargets = ref([
  { id: 1, name: '应急管理部门', type: 'department', checked: true },
  { id: 2, name: '消防救援部门', type: 'department', checked: true },
  { id: 3, name: '医疗救援部门', type: 'department', checked: true },
  { id: 4, name: '公安部门', type: 'department', checked: true },
  { id: 5, name: '受灾地区公众', type: 'public', checked: true },
  { id: 6, name: '媒体机构', type: 'media', checked: false }
])

// 选中的发布渠道
const selectedChannels = ref(publishChannels.value.filter(channel => channel.checked))
// 选中的推送目标
const selectedTargets = ref(publishTargets.value.filter(target => target.checked))

// 全选状态计算属性
const isAllChannelsSelected = computed(() => {
  return selectedChannels.value.length === publishChannels.value.length
})

const isAllTargetsSelected = computed(() => {
  return selectedTargets.value.length === publishTargets.value.length
})

// 初始化
onMounted(() => {
  // 初始化数据
  initData()
  // 初始化图表
  initCharts()
  // 启动实时数据更新
  startRealtimeUpdate()
})

// 组件销毁前清理
onBeforeUnmount(() => {
  // 销毁图表实例
  levelChart?.dispose()
  typeChart?.dispose()
  // 清除定时器
  clearInterval(realtimeUpdateTimer)
})

// 初始化数据
const initData = () => {
  // 模拟实时预警数据
  warnings.value = [
    {
      id: 1,
      title: '台风"梅花"即将登陆',
      disasterType: 'natural',
      naturalType: 'typhoon',
      level: '1',
      affectedArea: '福建省沿海地区',
      content: '今年第12号台风"梅花"预计将于12小时后在福建省宁德市沿海登陆，最大风力可达14级，请相关地区做好防台风应急准备。',
      publishDept: '福建省气象局',
      createTime: '2026-01-14 11:00:00',
      validity: '2026-01-15 11:00:00',
      status: 'active',
      source: '气象部门API'
    },
    {
      id: 2,
      title: '宁德海域发生船舶碰撞事故',
      disasterType: 'accident',
      accidentType: 'shipAccident',
      level: '2',
      affectedArea: '宁德三都澳海域',
      content: '今日上午10时，宁德三都澳海域发生两船碰撞事故，造成燃油泄漏约10吨，目前相关部门已赶赴现场进行处置。',
      publishDept: '宁德海事局',
      createTime: '2026-01-14 10:30:00',
      validity: '2026-01-14 16:30:00',
      status: 'active',
      source: '海事部门报告'
    },
    {
      id: 3,
      title: '养殖区域暴雨预警',
      disasterType: 'natural',
      naturalType: 'rainstorm',
      level: '3',
      affectedArea: '福州福清养殖区',
      content: '预计未来24小时内，福州福清养殖区将出现大暴雨天气，累计降水量可达100-150毫米，请做好防涝准备。',
      publishDept: '福清市气象局',
      createTime: '2026-01-14 09:15:00',
      validity: '2026-01-15 09:15:00',
      status: 'active',
      source: '水利部门API'
    }
  ]

  // 模拟历史预警数据
  const mockHistoryWarnings = []
  const now = new Date()
  for (let i = 1; i <= 50; i++) {
    const date = new Date(now.getTime() - i * 24 * 60 * 60 * 1000)
    mockHistoryWarnings.push({
      id: i + 100,
      title: `测试预警 ${i}`,
      disasterType: i % 4 === 0 ? 'natural' : i % 4 === 1 ? 'accident' : i % 4 === 2 ? 'publicHealth' : 'socialSecurity',
      level: ((i % 4) + 1).toString(),
      affectedArea: `测试区域 ${i}`,
      content: `这是测试预警内容 ${i}`,
      publishDept: `测试部门 ${i}`,
      createTime: date.toISOString().slice(0, 19).replace('T', ' '),
      validity: new Date(date.getTime() + 24 * 60 * 60 * 1000).toISOString().slice(0, 19).replace('T', ' '),
      status: i % 3 === 0 ? 'active' : i % 3 === 1 ? 'processing' : 'resolved',
      responseDept: i % 3 !== 0 ? `响应部门 ${i}` : '',
      responseTime: i % 3 !== 0 ? new Date(date.getTime() + 1 * 60 * 60 * 1000).toISOString().slice(0, 19).replace('T', ' ') : '',
      responseContent: i % 3 !== 0 ? `这是响应内容 ${i}` : ''
    })
  }
  historyWarnings.value = mockHistoryWarnings
  historyPageInfo.total = mockHistoryWarnings.length

  // 更新图表数据
  updateCharts()
}

// 初始化图表
const initCharts = () => {
  // 预警级别统计图表
  if (levelChartRef.value) {
    levelChart = echarts.init(levelChartRef.value)
    levelChart.setOption({
      title: { text: '预警级别分布', left: 'center' },
      tooltip: { trigger: 'item' },
      legend: { orient: 'vertical', left: 'left' },
      series: [
        {
          name: '预警级别',
          type: 'pie',
          radius: '70%',
          data: [],
          emphasis: {
            itemStyle: {
              shadowBlur: 10,
              shadowOffsetX: 0,
              shadowColor: 'rgba(0, 0, 0, 0.5)'
            }
          }
        }
      ]
    })
  }

  // 灾害类型统计图表
  if (typeChartRef.value) {
    typeChart = echarts.init(typeChartRef.value)
    typeChart.setOption({
      title: { text: '灾害类型分布', left: 'center' },
      tooltip: { trigger: 'axis', axisPointer: { type: 'shadow' } },
      xAxis: { type: 'category', data: [] },
      yAxis: { type: 'value' },
      series: [
        {
          name: '预警数量',
          type: 'bar',
          data: []
        }
      ]
    })
  }

  // 监听窗口大小变化
  window.addEventListener('resize', () => {
    levelChart?.resize()
    typeChart?.resize()
  })
}

// 更新图表数据
const updateCharts = () => {
  // 统计预警级别数据
  const levelData = [
    { name: '特别重大(I级)', value: 0 },
    { name: '重大(II级)', value: 0 },
    { name: '较大(III级)', value: 0 },
    { name: '一般(IV级)', value: 0 }
  ]

  // 统计灾害类型数据
  const typeData = [
    { name: '自然灾害', value: 0 },
    { name: '事故灾难', value: 0 },
    { name: '公共卫生事件', value: 0 },
    { name: '社会安全事件', value: 0 }
  ]

  // 统计数据
  historyWarnings.value.forEach(warning => {
    // 统计预警级别
    if (warning.level === '1') levelData[0].value++
    else if (warning.level === '2') levelData[1].value++
    else if (warning.level === '3') levelData[2].value++
    else if (warning.level === '4') levelData[3].value++

    // 统计灾害类型
    if (warning.disasterType === 'natural') typeData[0].value++
    else if (warning.disasterType === 'accident') typeData[1].value++
    else if (warning.disasterType === 'publicHealth') typeData[2].value++
    else if (warning.disasterType === 'socialSecurity') typeData[3].value++
  })

  // 更新预警级别图表
  if (levelChart) {
    levelChart.setOption({
      series: [{ data: levelData }]
    })
  }

  // 更新灾害类型图表
  if (typeChart) {
    typeChart.setOption({
      xAxis: { data: typeData.map(item => item.name) },
      series: [{ data: typeData.map(item => item.value) }]
    })
  }
}

// 实时数据更新定时器
let realtimeUpdateTimer = null

// 启动实时数据更新
const startRealtimeUpdate = () => {
  // 每5分钟更新一次数据
  realtimeUpdateTimer = setInterval(() => {
    refreshData()
  }, 5 * 60 * 1000)
}

// 刷新数据
const refreshData = () => {
  // 模拟从服务器获取最新数据
  ElMessage.info('正在更新预警数据...')
  // 这里可以添加实际的API调用
}

// 提交手动预警
const submitManualWarning = () => {
  if (!checkPermission('add')) {
    ElMessage.error('没有添加预警权限')
    return
  }
  
  manualWarningFormRef.value.validate((valid) => {
    if (valid) {
      // 模拟提交
      const newWarning = {
        id: Date.now(),
        title: manualWarningForm.title,
        disasterType: manualWarningForm.disasterType,
        level: manualWarningForm.level,
        affectedArea: manualWarningForm.affectedArea,
        content: manualWarningForm.content,
        publishDept: manualWarningForm.publishDept,
        createTime: new Date().toISOString().slice(0, 19).replace('T', ' '),
        validity: manualWarningForm.validity,
        status: 'active',
        source: '手动录入'
      }

      // 添加到预警列表
      warnings.value.unshift(newWarning)
      historyWarnings.value.unshift(newWarning)
      historyPageInfo.total++

      // 重置表单
      resetManualWarning()

      // 更新图表
      updateCharts()

      ElMessage.success('预警信息提交成功')
      recordOperationLog('add', 'disaster_warning', `新增预警：${newWarning.title}`)
    } else {
      return false
    }
  })
}

// 重置手动预警表单
const resetManualWarning = () => {
  manualWarningForm.title = ''
  manualWarningForm.disasterType = ''
  manualWarningForm.naturalType = ''
  manualWarningForm.accidentType = ''
  manualWarningForm.healthType = ''
  manualWarningForm.securityType = ''
  manualWarningForm.level = ''
  manualWarningForm.affectedArea = ''
  manualWarningForm.content = ''
  manualWarningForm.publishDept = ''
  manualWarningForm.validity = ''
  if (manualWarningFormRef.value) {
    manualWarningFormRef.value.resetFields()
  }
}

// 切换数据源连接状态
const toggleDataSource = (source) => {
  if (!checkPermission('edit')) {
    ElMessage.error('没有修改数据源权限')
    return
  }
  
  ElMessage.info(`数据源${source.connected ? '已连接' : '已断开'}: ${source.name}`)
  // 这里可以添加实际的API调用
  recordOperationLog('edit', 'data_source', `${source.connected ? '断开' : '连接'}数据源：${source.name}`)
}

// 同步数据源
const syncDataSource = (source) => {
  if (!checkPermission('edit')) {
    ElMessage.error('没有同步数据源权限')
    return
  }
  
  ElMessage.info(`正在同步数据源: ${source.name}`)
  // 模拟同步
  setTimeout(() => {
    source.lastSync = new Date().toISOString().slice(0, 19).replace('T', ' ')
    source.status = 'online'
    ElMessage.success(`数据源同步成功: ${source.name}`)
    recordOperationLog('edit', 'data_source', `同步数据源：${source.name}`)
  }, 1000)
}

// 计算风险等级
const calculateRiskLevel = () => {
  // 风险评估模型：综合考虑各项指标计算风险得分
  const { intensity, affectedRange, populationDensity, infraVulnerability, emergencyCapability } = riskAssessmentForm

  // 计算综合得分（0-10分）
  // 强度权重30%，影响范围权重25%，人群密度权重20%，基础设施脆弱性权重15%，应急能力权重10%（应急能力越高，风险越低）
  const score = (intensity * 0.3 + affectedRange * 0.25 + populationDensity * 0.2 + infraVulnerability * 0.15 + (10 - emergencyCapability) * 0.1)

  calculatedScore.value = score

  // 根据得分确定预警级别
  if (score >= 8) {
    calculatedLevel.value = '1' // 特别重大(I级)
  } else if (score >= 6) {
    calculatedLevel.value = '2' // 重大(II级)
  } else if (score >= 4) {
    calculatedLevel.value = '3' // 较大(III级)
  } else {
    calculatedLevel.value = '4' // 一般(IV级)
  }
}

// 获取风险建议
const getRiskSuggestion = (level) => {
  const suggestions = {
    '1': '立即启动I级应急响应预案，全面动员相关部门和社会力量，做好各项应急准备工作',
    '2': '启动II级应急响应预案，相关部门进入紧急状态，加强监测和预警',
    '3': '启动III级应急响应预案，相关部门加强值班值守，做好应对准备',
    '4': '启动IV级应急响应预案，加强监测和信息报送'
  }
  return suggestions[level] || ''
}

// 查询历史预警
const queryHistoryWarnings = () => {
  ElMessage.info('正在查询历史预警数据...')
  // 这里可以添加实际的API调用
  // 模拟查询结果
  handleCurrentChange(1)
}

// 重置历史预警查询
const resetHistoryFilter = () => {
  historyFilter.disasterType = ''
  historyFilter.level = ''
  historyFilter.dateRange = []
}

// 查看预警详情
const viewWarningDetail = (warning) => {
  currentWarning.value = warning
  warningDetailVisible.value = true
}

// 处理预警响应
const handleWarningResponse = (warning) => {
  currentWarning.value = warning
  responseForm.responseDept = ''
  responseForm.responseContent = ''
  responseForm.status = 'processing'
  warningResponseVisible.value = true
}

// 提交预警响应
const submitWarningResponse = () => {
  if (!checkPermission('edit')) {
    ElMessage.error('没有处理预警响应权限')
    return
  }
  
  responseFormRef.value.validate((valid) => {
    if (valid) {
      // 模拟提交响应
      if (currentWarning.value) {
        currentWarning.value.responseDept = responseForm.responseDept
        currentWarning.value.responseContent = responseForm.responseContent
        currentWarning.value.status = responseForm.status
        currentWarning.value.responseTime = new Date().toISOString().slice(0, 19).replace('T', ' ')

        // 更新历史预警数据
        const index = historyWarnings.value.findIndex(item => item.id === currentWarning.value.id)
        if (index !== -1) {
          historyWarnings.value[index] = { ...currentWarning.value }
        }

        warningResponseVisible.value = false
        ElMessage.success('预警响应提交成功')
        recordOperationLog('edit', 'disaster_warning', `处理预警响应：${currentWarning.value.title}，状态：${getWarningStatusText(responseForm.status)}`)
      }
    } else {
      return false
    }
  })
}

// 取消预警
const cancelWarning = (warning) => {
  if (!checkPermission('delete')) {
    ElMessage.error('没有取消预警权限')
    return
  }
  
  ElMessageBox.confirm('确定要取消此预警吗？', '取消预警', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(() => {
    // 模拟取消操作
    warning.status = 'cancelled'
    ElMessage.success('预警已取消')
    recordOperationLog('delete', 'disaster_warning', `取消预警：${warning.title}`)
  }).catch(() => {
    ElMessage.info('已取消操作')
  })
}

// 导出预警数据
const exportWarningData = (warning) => {
  if (!checkPermission('export')) {
    ElMessage.error('没有导出权限')
    return
  }
  ElMessage.info('正在导出预警数据...')
  // 这里可以添加实际的导出逻辑
  recordOperationLog('export', 'disaster_warning', `导出预警数据：${warning.title}`)
}

// 权限检查函数
const checkPermission = (permission) => {
  return userPermissions.value.includes(permission)
}

// 操作日志记录函数
const recordOperationLog = async (operation, target, details) => {
  try {
    const logData = {
      userId: userInfo.value.username,
      operation,
      target,
      details,
      operationTime: new Date().toISOString()
    }
    // 实际项目中应调用后端API记录日志
    console.log('操作日志:', logData)
    // await request.post('/api/system/logs', logData)
  } catch (error) {
    console.error('记录操作日志失败:', error)
  }
}

// 打开发布预警对话框
const openPublishModal = (warning) => {
  currentPublishWarning.value = warning
  publishModalVisible.value = true
}

// 提交预警发布
const submitPublish = () => {
  if (!checkPermission('publish')) {
    ElMessage.error('没有发布预警权限')
    return
  }
  
  if (!currentPublishWarning.value) return
  
  const channels = selectedChannels.value.map(channel => channel.name)
  const targets = selectedTargets.value.map(target => target.name)
  
  ElMessage.info(`正在发布预警：${currentPublishWarning.value.title}\n渠道：${channels.join(', ')}\n目标：${targets.join(', ')}`)
  
  // 模拟发布过程
  setTimeout(() => {
    currentPublishWarning.value.published = true
    currentPublishWarning.value.publishTime = new Date().toISOString().slice(0, 19).replace('T', ' ')
    currentPublishWarning.value.publishChannels = channels
    currentPublishWarning.value.publishTargets = targets
    publishModalVisible.value = false
    ElMessage.success('预警发布成功')
    recordOperationLog('publish', 'disaster_warning', `发布预警：${currentPublishWarning.value.title}，渠道：${channels.join(', ')}`)
  }, 1500)
}

// 切换全选渠道
const toggleSelectAllChannels = (checked) => {
  if (checked) {
    selectedChannels.value = [...publishChannels.value]
  } else {
    // 至少保留一个选中项
    if (selectedChannels.value.length > 1) {
      selectedChannels.value = [selectedChannels.value[0]]
    }
  }
}

// 切换全选目标
const toggleSelectAllTargets = (checked) => {
  if (checked) {
    selectedTargets.value = [...publishTargets.value]
  } else {
    // 至少保留一个选中项
    if (selectedTargets.value.length > 1) {
      selectedTargets.value = [selectedTargets.value[0]]
    }
  }
}

// 分页处理
const handleSizeChange = (size) => {
  historyPageInfo.pageSize = size
  handleCurrentChange(1)
}

const handleCurrentChange = (current) => {
  historyPageInfo.currentPage = current
  // 这里可以添加实际的分页查询逻辑
}

// 辅助函数

// 获取预警类型
const getWarningType = (level) => {
  const typeMap = {
    '1': 'danger',
    '2': 'warning',
    '3': 'info',
    '4': 'success'
  }
  return typeMap[level] || 'info'
}

// 获取预警颜色
const getWarningColor = (level) => {
  const colorMap = {
    '1': '#ff4d4f',
    '2': '#faad14',
    '3': '#1890ff',
    '4': '#52c41a'
  }
  return colorMap[level] || '#1890ff'
}

// 获取预警级别文本
const getWarningLevelText = (level) => {
  const levelMap = {
    '1': '特别重大(I级)',
    '2': '重大(II级)',
    '3': '较大(III级)',
    '4': '一般(IV级)'
  }
  return levelMap[level] || '未知级别'
}

// 获取灾害类型文本
const getDisasterTypeText = (type) => {
  const typeMap = {
    'natural': '自然灾害',
    'accident': '事故灾难',
    'publicHealth': '公共卫生事件',
    'socialSecurity': '社会安全事件'
  }
  return typeMap[type] || '未知类型'
}

// 获取预警状态文本
const getWarningStatusText = (status) => {
  const statusMap = {
    'active': '活跃',
    'processing': '处理中',
    'resolved': '已解决',
    'cancelled': '已取消'
  }
  return statusMap[status] || '未知状态'
}

// 过滤预警列表
const filteredWarnings = computed(() => {
  if (!currentLevel.value) {
    return warnings.value
  }
  return warnings.value.filter(warning => warning.level === currentLevel.value)
})
</script>

<style scoped>
.disaster-warning-container {
  padding: 20px;
  background-color: #f5f7fa;
  min-height: 100vh;
}

.page-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
}

.page-header h2 {
  margin: 0;
  font-size: 24px;
  color: #333;
}

.header-actions {
  display: flex;
  gap: 10px;
}

.content-section {
  display: flex;
  flex-direction: column;
  gap: 20px;
}

/* 实时预警监控 */
.warning-list {
  max-height: 500px;
  overflow-y: auto;
}

.warning-card {
  margin-bottom: 15px;
}

.warning-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 10px;
}

.warning-title {
  font-size: 16px;
  font-weight: bold;
}

.warning-content {
  margin-bottom: 15px;
  color: #666;
}

.warning-actions {
  display: flex;
  gap: 10px;
  justify-content: flex-end;
}

.empty-warnings {
  text-align: center;
  padding: 50px 0;
}

/* 预警信息采集与整合 */
.collection-content {
  padding: 10px 0;
}

.auto-collection {
  padding: 20px 0;
}

.data-source-list {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(300px, 1fr));
  gap: 20px;
}

.source-card {
  height: 100%;
}

.source-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 10px;
}

.source-name {
  font-size: 16px;
  font-weight: bold;
}

.source-content {
  margin-bottom: 15px;
  color: #666;
}

.source-actions {
  display: flex;
  justify-content: flex-end;
}

/* 风险评估 */
.assessment-content {
  padding: 10px 0;
}

.slider-value {
  margin-left: 10px;
  font-weight: bold;
}

.assessment-result {
  margin-top: 30px;
  padding: 20px;
  background-color: #f0f9eb;
  border-radius: 5px;
}

/* 预警发布对话框样式 */
.publish-content {
  display: flex;
  flex-direction: column;
  gap: 20px;
}

.warning-preview {
  margin-bottom: 20px;
}

.warning-preview h3 {
  margin: 0 0 15px 0;
  font-size: 16px;
  color: #333;
}

.preview-card {
  border: 1px solid #e8e8e8;
  border-radius: 5px;
  padding: 15px;
  background-color: #fafafa;
}

.preview-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 10px;
}

.preview-title {
  font-size: 16px;
  font-weight: bold;
  color: #333;
}

.preview-content {
  color: #666;
  margin-bottom: 0;
}

.publish-settings h3 {
  margin: 0 0 15px 0;
  font-size: 16px;
  color: #333;
}

.select-all {
  margin-bottom: 10px;
}

.el-checkbox-group {
  display: flex;
  flex-wrap: wrap;
  gap: 20px;
}

.risk-level {
  margin-bottom: 10px;
}

.risk-score {
  margin-bottom: 10px;
}

.risk-suggestion {
  margin-bottom: 10px;
}

/* 历史预警数据查询与统计 */
.statistics-content {
  padding: 10px 0;
}

.filter-section {
  margin-bottom: 20px;
}

.filter-form {
  display: flex;
  align-items: center;
  gap: 10px;
}

.chart-section {
  margin-bottom: 30px;
}

.chart-card {
  height: 400px;
  display: flex;
  flex-direction: column;
}

.chart-container {
  flex: 1;
  width: 100%;
  height: calc(100% - 40px);
}

.history-list {
  margin-top: 20px;
}

.pagination-container {
  margin-top: 20px;
  text-align: right;
}

/* 预警详情 */
.warning-detail {
  max-height: 600px;
  overflow-y: auto;
}

/* 响应式设计 */
@media (max-width: 768px) {
  .page-header {
    flex-direction: column;
    align-items: flex-start;
    gap: 10px;
  }

  .header-actions {
    width: 100%;
    justify-content: flex-start;
  }

  .data-source-list {
    grid-template-columns: 1fr;
  }

  .chart-section .el-col {
    width: 100%;
    margin-bottom: 20px;
  }

  .filter-form {
    flex-direction: column;
    align-items: stretch;
  }

  .warning-header {
    flex-direction: column;
    align-items: flex-start;
    gap: 10px;
  }

  .warning-actions {
    flex-direction: column;
    gap: 5px;
  }
}
</style>
