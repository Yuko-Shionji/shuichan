<template>
  <div class="violation-tracking">
    <div class="tracking-header">
      <div class="header-stats">
        <div class="stat-item" @click="drillDown('total')">
          <span class="stat-value">{{ violationStats.total }}</span>
          <span class="stat-label">违规事件总数</span>
        </div>
        <div class="stat-item pending" @click="drillDown('pending')">
          <span class="stat-value">{{ violationStats.pending }}</span>
          <span class="stat-label">待处理</span>
          <span class="stat-trend danger">需紧急处理</span>
        </div>
        <div class="stat-item processing" @click="drillDown('processing')">
          <span class="stat-value">{{ violationStats.processing }}</span>
          <span class="stat-label">处理中</span>
        </div>
        <div class="stat-item resolved" @click="drillDown('resolved')">
          <span class="stat-value">{{ violationStats.resolved }}</span>
          <span class="stat-label">已结案</span>
          <span class="stat-rate">结案率 {{ violationStats.closeRate }}%</span>
        </div>
        <div class="stat-item repeat" @click="drillDown('repeat')">
          <span class="stat-value">{{ violationStats.repeatRate }}%</span>
          <span class="stat-label">重复违规率</span>
        </div>
      </div>
      <div class="header-actions">
        <el-input v-model="searchKeyword" placeholder="搜索违规事件" :prefix-icon="Search" clearable style="width: 200px" />
        <el-button type="success" :icon="Plus" @click="createFromWarning">从预警生成违规</el-button>
        <el-button type="primary" :icon="Plus" @click="createViolation">新增违规记录</el-button>
      </div>
    </div>
    
    <div class="tracking-body">
      <div class="left-panel">
        <div class="panel-card">
          <div class="card-header">
            <span class="title">违规类型统计（空-水-岸维度）</span>
            <el-radio-group v-model="chartView" size="small">
              <el-radio-button label="pie">占比</el-radio-button>
              <el-radio-button label="trend">趋势</el-radio-button>
            </el-radio-group>
          </div>
          <div class="card-body">
            <div ref="typeChartRef" class="chart-container"></div>
            <div class="type-legend">
              <div class="legend-group">
                <span class="legend-title"><span class="dot air"></span>空基监测</span>
                <div class="legend-items">
                  <span class="item" @click="filterBySource('uav')">无人机识别 ({{ sourceStats.uav }})</span>
                  <span class="item" @click="filterBySource('satellite')">卫星遥感 ({{ sourceStats.satellite }})</span>
                </div>
              </div>
              <div class="legend-group">
                <span class="legend-title"><span class="dot water"></span>水基监测</span>
                <div class="legend-items">
                  <span class="item" @click="filterBySource('usv')">无人船采样 ({{ sourceStats.usv }})</span>
                </div>
              </div>
              <div class="legend-group">
                <span class="legend-title"><span class="dot shore"></span>岸基监测</span>
                <div class="legend-items">
                  <span class="item" @click="filterBySource('sensor')">传感器监测 ({{ sourceStats.sensor }})</span>
                  <span class="item" @click="filterBySource('camera')">视频监控 ({{ sourceStats.camera }})</span>
                </div>
              </div>
            </div>
          </div>
        </div>
        
        <div class="panel-card">
          <div class="card-header">
            <span class="title">违规高发区域热力图</span>
            <el-switch v-model="showGISMap" active-text="GIS" inactive-text="列表" />
          </div>
          <div class="card-body">
            <div v-if="showGISMap" ref="heatmapChartRef" class="gis-heatmap-container"></div>
            <div v-else class="area-list">
              <div v-for="(area, index) in highRiskAreas" :key="area.id" class="area-item" @click="filterByArea(area.id)">
                <div class="area-rank" :class="getRankClass(index)">{{ index + 1 }}</div>
                <div class="area-info">
                  <span class="area-name">{{ area.name }}</span>
                  <span class="area-location">{{ area.location }}</span>
                </div>
                <div class="area-count">
                  <span class="count">{{ area.count }}</span>
                  <span class="label">次违规</span>
                </div>
                <el-progress :percentage="area.percentage" :stroke-width="6" :show-text="false" :color="getProgressColor(index)" />
              </div>
            </div>
            <div class="chart-hint">点击区域筛选对应违规事件</div>
          </div>
        </div>
        
        <div class="panel-card">
          <div class="card-header">
            <span class="title">执法效能分析</span>
          </div>
          <div class="card-body">
            <div class="efficiency-stats">
              <div class="eff-item">
                <span class="eff-label">平均响应时间</span>
                <span class="eff-value">2.5<span class="unit">小时</span></span>
                <span class="eff-trend down">↓ 较上月提升15%</span>
              </div>
              <div class="eff-item">
                <span class="eff-label">平均处置时间</span>
                <span class="eff-value">4.8<span class="unit">小时</span></span>
                <span class="eff-trend down">↓ 较上月提升10%</span>
              </div>
              <div class="eff-item">
                <span class="eff-label">结案率</span>
                <span class="eff-value">92.5<span class="unit">%</span></span>
              </div>
              <div class="eff-item">
                <span class="eff-label">满意度</span>
                <span class="eff-value">88.3<span class="unit">%</span></span>
              </div>
            </div>
            <div class="efficiency-chart-section">
              <h4>执法效率趋势</h4>
              <div ref="efficiencyChartRef" class="efficiency-chart"></div>
            </div>
            <div class="officer-ranking">
              <h4>执法人员效能排行</h4>
              <div class="ranking-list">
                <div v-for="(officer, index) in officerRanking" :key="officer.id" class="ranking-item">
                  <span class="rank" :class="getRankClass(index)">{{ index + 1 }}</span>
                  <span class="officer-name">{{ officer.name }}</span>
                  <span class="officer-dept">{{ officer.department }}</span>
                  <div class="officer-stats">
                    <span class="handled">处理 {{ officer.handled }}件</span>
                    <span class="rate">结案率 {{ officer.rate }}%</span>
                  </div>
                  <el-progress :percentage="officer.score" :stroke-width="4" :show-text="false" color="#409EFF" />
                </div>
              </div>
            </div>
          </div>
        </div>
      </div>
      
      <div class="right-panel">
        <div class="panel-card full-height">
          <div class="card-header">
            <span class="title">违规事件列表</span>
            <div class="header-filters">
              <el-select v-model="filterType" placeholder="违规类型" style="width: 110px" clearable>
                <el-option label="全部类型" value="all" />
                <el-option label="违规用药" value="drug" />
                <el-option label="偷排尾水" value="discharge" />
                <el-option label="超范围养殖" value="scope" />
                <el-option label="其他违规" value="other" />
              </el-select>
              <el-select v-model="filterStatus" placeholder="处理状态" style="width: 110px" clearable>
                <el-option label="全部状态" value="all" />
                <el-option label="待处理" value="pending" />
                <el-option label="处理中" value="processing" />
                <el-option label="已结案" value="resolved" />
              </el-select>
              <el-select v-model="filterSource" placeholder="数据来源" style="width: 120px" clearable>
                <el-option label="全部来源" value="all" />
                <el-option label="无人机识别" value="uav" />
                <el-option label="卫星遥感" value="satellite" />
                <el-option label="无人船采样" value="usv" />
                <el-option label="传感器监测" value="sensor" />
                <el-option label="视频监控" value="camera" />
              </el-select>
            </div>
            <div class="batch-actions" v-if="selectedViolations.length > 0">
              <el-button type="primary" size="small" @click="batchDispatch">批量派单 ({{ selectedViolations.length }})</el-button>
              <el-button type="warning" size="small" @click="batchExport">批量导出证据</el-button>
              <el-button type="success" size="small" @click="batchClose">批量结案</el-button>
            </div>
          </div>
          <div class="card-body">
            <div class="violation-table">
              <el-table :data="filteredViolations" style="width: 100%" height="100%" @selection-change="handleSelectionChange" :row-class-name="getRowClassName">
                <el-table-column type="selection" width="45" />
                <el-table-column label="违规级别" width="100">
                  <template #default="{ row }">
                    <div class="level-badge" :class="row.level">
                      <span class="level-dot"></span>
                      {{ row.levelText }}
                    </div>
                  </template>
                </el-table-column>
                <el-table-column label="类型/来源" width="140">
                  <template #default="{ row }">
                    <div class="type-source-cell">
                      <el-tag :type="getTypeTagType(row.type)" size="small">{{ row.typeText }}</el-tag>
                      <div class="source-tag" :class="'source-' + row.sourceType">
                        <el-icon v-if="row.sourceType === 'uav'"><Promotion /></el-icon>
                        <el-icon v-else-if="row.sourceType === 'satellite'"><Location /></el-icon>
                        <el-icon v-else-if="row.sourceType === 'usv'"><Ship /></el-icon>
                        <el-icon v-else-if="row.sourceType === 'sensor'"><Cpu /></el-icon>
                        <el-icon v-else><VideoCamera /></el-icon>
                        {{ row.sourceText }}
                      </div>
                    </div>
                  </template>
                </el-table-column>
                <el-table-column prop="title" label="违规内容" min-width="180">
                  <template #default="{ row }">
                    <div class="violation-detail">
                      <span class="violation-title">{{ row.title }}</span>
                      <span class="violation-desc">{{ row.description }}</span>
                    </div>
                  </template>
                </el-table-column>
                <el-table-column prop="location" label="位置" width="150">
                  <template #default="{ row }">
                    <div class="location-info">
                      <el-icon><Location /></el-icon>
                      <span>{{ row.location }}</span>
                      <el-icon class="locate-icon" @click.stop="locateOnMap(row)"><Aim /></el-icon>
                    </div>
                  </template>
                </el-table-column>
                <el-table-column prop="time" label="时间" width="150">
                  <template #default="{ row }">
                    <div class="time-cell">
                      <span>{{ row.time }}</span>
                      <span v-if="row.isOverdue" class="overdue-tag">逾期{{ row.overdueHours }}小时</span>
                    </div>
                  </template>
                </el-table-column>
                <el-table-column label="执法流程" width="200">
                  <template #default="{ row }">
                    <div class="workflow-cell">
                      <div class="workflow-steps">
                        <div class="step" :class="{ completed: row.workflowStep >= 1, active: row.workflowStep === 1 }">
                          <div class="step-icon">1</div>
                          <span class="step-label">立案</span>
                        </div>
                        <div class="step-line" :class="{ active: row.workflowStep >= 2 }"></div>
                        <div class="step" :class="{ completed: row.workflowStep >= 2, active: row.workflowStep === 2 }">
                          <div class="step-icon">2</div>
                          <span class="step-label">调查</span>
                        </div>
                        <div class="step-line" :class="{ active: row.workflowStep >= 3 }"></div>
                        <div class="step" :class="{ completed: row.workflowStep >= 3, active: row.workflowStep === 3 }">
                          <div class="step-icon">3</div>
                          <span class="step-label">取证</span>
                        </div>
                        <div class="step-line" :class="{ active: row.workflowStep >= 4 }"></div>
                        <div class="step" :class="{ completed: row.workflowStep >= 4 }">
                          <div class="step-icon">4</div>
                          <span class="step-label">结案</span>
                        </div>
                      </div>
                      <div class="workflow-actions">
                        <el-button v-if="row.status === 'pending'" type="primary" size="small" text @click.stop="startEnforce(row)">立案</el-button>
                        <el-button v-if="row.status === 'processing' && row.workflowStep === 1" type="warning" size="small" text @click.stop="investigate(row)">调查</el-button>
                        <el-button v-if="row.status === 'processing' && row.workflowStep === 2" type="info" size="small" text @click.stop="collectEvidence(row)">取证</el-button>
                        <el-button v-if="row.status === 'processing' && row.workflowStep === 3" type="success" size="small" text @click.stop="closeCase(row)">结案</el-button>
                        <el-button v-if="row.status === 'resolved'" type="default" size="small" text @click.stop="viewHistory(row)">查看详情</el-button>
                      </div>
                    </div>
                  </template>
                </el-table-column>
                <el-table-column label="证据" width="100">
                  <template #default="{ row }">
                    <div class="evidence-cell">
                      <el-tag v-for="(evidence, idx) in row.evidenceTypes" :key="idx" size="small" type="info" class="evidence-tag" @click="viewEvidence(row)">
                        {{ evidence }}
                      </el-tag>
                    </div>
                  </template>
                </el-table-column>
                <el-table-column label="操作" width="140" fixed="right">
                  <template #default="{ row }">
                    <div class="action-buttons">
                      <el-button type="primary" size="small" text @click="viewEvidencePackage(row)">证据链</el-button>
                      <el-button type="warning" size="small" text @click="goTrace(row)">溯源</el-button>
                    </div>
                  </template>
                </el-table-column>
              </el-table>
            </div>
            <div class="table-pagination">
              <el-pagination v-model:current-page="currentPage" v-model:page-size="pageSize" :page-sizes="[10, 20, 50, 100]" :total="totalViolations" layout="total, sizes, prev, pager, next, jumper" background />
            </div>
          </div>
        </div>
      </div>
    </div>
    
    <el-drawer v-model="enforceDrawerVisible" title="执法处置" size="600px" :close-on-click-modal="false">
      <div class="enforce-drawer" v-if="currentViolation">
        <div class="enforce-header">
          <el-tag :type="getTypeTagType(currentViolation.type)" size="large">{{ currentViolation.typeText }}</el-tag>
          <span class="enforce-id">#{{ currentViolation.id }}</span>
          <div class="enforce-status" :class="currentViolation.status">{{ currentViolation.statusText }}</div>
        </div>
        
        <div class="ai-suggestion-panel" v-if="currentViolation">
          <div class="panel-title"><el-icon class="ai-icon"><Cpu /></el-icon>AI执法建议</div>
          <div class="main-suggestion">{{ currentViolation.aiSuggestion }}</div>
          <div class="similar-cases" v-if="currentViolation.similarCases && currentViolation.similarCases.length">
            <div class="cases-title">相似案例参考</div>
            <div class="case-list">
              <div v-for="caseItem in currentViolation.similarCases" :key="caseItem.id" class="case-item" @click="viewSimilarCase(caseItem)">
                <span class="case-title">{{ caseItem.title }}</span>
                <span class="case-result">{{ caseItem.result }}</span>
              </div>
            </div>
          </div>
        </div>
        
        <div class="eco-assessment-panel" v-if="currentViolation && currentViolation.ecoAssessment">
          <div class="panel-title"><el-icon class="eco-icon"><Leaf /></el-icon>生态环境评估依据</div>
          <div class="eco-content">
            <div class="eco-score-section">
              <div class="eco-score" :class="currentViolation.ecoAssessment.level">
                <span class="score-value">{{ currentViolation.ecoAssessment.score }}</span>
                <span class="score-label">区域生态评分</span>
              </div>
              <div class="eco-details">
                <div class="eco-detail-item" v-for="dim in currentViolation.ecoAssessment.dimensions" :key="dim.name">
                  <span class="dim-name">{{ dim.name }}</span>
                  <el-progress :percentage="dim.score" :color="getEcoColor(dim.score)" :show-text="false" :stroke-width="4" />
                  <span class="dim-score" :class="dim.status">{{ dim.score }}分</span>
                </div>
              </div>
            </div>
            <div class="eco-impact">
              <div class="impact-title">违规行为对生态环境的影响</div>
              <div class="impact-content">{{ currentViolation.ecoAssessment.impact }}</div>
            </div>
            <div class="eco-suggestion">
              <div class="suggestion-title">生态修复建议</div>
              <div class="suggestion-list">
                <div class="suggestion-item" v-for="(item, idx) in currentViolation.ecoAssessment.suggestions" :key="idx">
                  <span class="suggestion-icon">{{ item.icon }}</span>
                  <span class="suggestion-text">{{ item.text }}</span>
                </div>
              </div>
            </div>
          </div>
        </div>
        
        <el-form :model="enforceForm" label-width="100px" class="enforce-form" v-if="currentViolation">
          <el-form-item label="违规主体">
            <el-input v-model="currentViolation.subject" disabled />
          </el-form-item>
          <el-form-item label="发生地点">
            <el-input v-model="currentViolation.location" disabled />
          </el-form-item>
          <el-form-item label="违规描述">
            <el-input type="textarea" v-model="currentViolation.description" :rows="2" disabled />
          </el-form-item>
          <el-form-item label="执法措施" required>
            <el-select v-model="enforceForm.measure" placeholder="选择执法措施" style="width: 100%">
              <el-option label="责令整改" value="rectify" />
              <el-option label="罚款" value="fine" />
              <el-option label="停产整顿" value="suspend" />
              <el-option label="吊销许可证" value="revoke" />
              <el-option label="移送司法机关" value="judicial" />
            </el-select>
          </el-form-item>
          <el-form-item label="罚款金额" v-if="enforceForm.measure === 'fine'">
            <el-input-number v-model="enforceForm.fineAmount" :min="0" :step="1000" />
            <span class="unit">元</span>
          </el-form-item>
          <el-form-item label="整改期限" v-if="enforceForm.measure === 'rectify'">
            <el-date-picker v-model="enforceForm.deadline" type="date" placeholder="选择整改期限" style="width: 100%" />
          </el-form-item>
          <el-form-item label="现场照片">
            <el-upload action="#" list-type="picture-card" :auto-upload="false" :on-change="handlePhotoChange">
              <el-icon><Plus /></el-icon>
            </el-upload>
          </el-form-item>
          <el-form-item label="执法视频">
            <el-upload action="#" :auto-upload="false" :on-change="handleVideoChange">
              <el-button type="primary">上传视频</el-button>
            </el-upload>
          </el-form-item>
          <el-form-item label="执法笔录">
            <el-input type="textarea" v-model="enforceForm.record" :rows="4" placeholder="请输入执法笔录内容..." />
          </el-form-item>
        </el-form>
        
        <div class="drawer-footer">
          <el-button @click="enforceDrawerVisible = false">取消</el-button>
          <el-button type="primary" @click="submitEnforce">提交</el-button>
        </div>
      </div>
    </el-drawer>
    
    <el-drawer v-model="evidenceDrawerVisible" title="电子证据包" size="700px">
      <div class="evidence-drawer" v-if="currentViolation">
        <div class="evidence-header">
          <span class="evidence-title">{{ currentViolation.title }} - 证据链</span>
          <el-button type="primary" :icon="Download" @click="exportEvidenceReport">一键导出执法报告</el-button>
        </div>
        
        <div class="evidence-sections">
          <div class="evidence-section" v-if="evidenceData.air.length">
            <h4><span class="dot air"></span>空基证据</h4>
            <div class="evidence-grid">
              <div v-for="(item, idx) in evidenceData.air" :key="idx" class="evidence-item" @click="previewEvidence(item)">
                <div class="evidence-preview">
                  <el-icon v-if="item.type === 'image'"><Picture /></el-icon>
                  <el-icon v-else-if="item.type === 'video'"><VideoCamera /></el-icon>
                  <el-icon v-else><Document /></el-icon>
                </div>
                <div class="evidence-info">
                  <span class="evidence-name">{{ item.name }}</span>
                  <span class="evidence-meta">{{ item.source }} | {{ item.time }}</span>
                </div>
                <el-button type="primary" text size="small">查看</el-button>
              </div>
            </div>
          </div>
          
          <div class="evidence-section" v-if="evidenceData.water.length">
            <h4><span class="dot water"></span>水基证据</h4>
            <div class="evidence-grid">
              <div v-for="(item, idx) in evidenceData.water" :key="idx" class="evidence-item" @click="previewEvidence(item)">
                <div class="evidence-preview">
                  <el-icon v-if="item.type === 'data'"><DataAnalysis /></el-icon>
                  <el-icon v-else><Document /></el-icon>
                </div>
                <div class="evidence-info">
                  <span class="evidence-name">{{ item.name }}</span>
                  <span class="evidence-meta">{{ item.source }} | {{ item.time }}</span>
                </div>
                <el-button type="primary" text size="small">查看</el-button>
              </div>
            </div>
          </div>
          
          <div class="evidence-section" v-if="evidenceData.shore.length">
            <h4><span class="dot shore"></span>岸基证据</h4>
            <div class="evidence-grid">
              <div v-for="(item, idx) in evidenceData.shore" :key="idx" class="evidence-item" @click="previewEvidence(item)">
                <div class="evidence-preview">
                  <el-icon v-if="item.type === 'image'"><Picture /></el-icon>
                  <el-icon v-else-if="item.type === 'video'"><VideoCamera /></el-icon>
                  <el-icon v-else><Document /></el-icon>
                </div>
                <div class="evidence-info">
                  <span class="evidence-name">{{ item.name }}</span>
                  <span class="evidence-meta">{{ item.source }} | {{ item.time }}</span>
                </div>
                <el-button type="primary" text size="small">查看</el-button>
              </div>
            </div>
          </div>
        </div>
      </div>
    </el-drawer>
    
    <el-dialog v-model="batchResultVisible" title="批量操作结果" width="500px">
      <div class="batch-result">
        <div class="result-summary">
          <el-icon class="success-icon"><CircleCheckFilled /></el-icon>
          <span class="success-text">成功 {{ batchResult.success }} 条</span>
          <el-icon v-if="batchResult.failed > 0" class="failed-icon"><CircleCloseFilled /></el-icon>
          <span v-if="batchResult.failed > 0" class="failed-text">失败 {{ batchResult.failed }} 条</span>
        </div>
        <div class="failed-list" v-if="batchResult.failedItems?.length">
          <h4>失败原因</h4>
          <div v-for="item in batchResult.failedItems" :key="item.id" class="failed-item">
            <span class="item-name">{{ item.name }}</span>
            <span class="item-reason">{{ item.reason }}</span>
          </div>
        </div>
      </div>
      <template #footer>
        <el-button type="primary" @click="batchResultVisible = false">确定</el-button>
      </template>
    </el-dialog>
    
    <el-dialog v-model="drillDialogVisible" :title="drillTitle" width="800px">
      <div class="drill-content">
        <div ref="drillChartRef" class="drill-chart"></div>
        <el-table :data="drillData" style="width: 100%; margin-top: 16px" max-height="300">
          <el-table-column prop="id" label="编号" width="120" />
          <el-table-column prop="title" label="违规内容" min-width="180" />
          <el-table-column prop="location" label="位置" width="150" />
          <el-table-column prop="time" label="时间" width="150" />
          <el-table-column prop="status" label="状态" width="100" />
        </el-table>
      </div>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, computed, onMounted, onUnmounted, watch } from 'vue'
import { ElMessage } from 'element-plus'
import { useRouter } from 'vue-router'
import * as echarts from 'echarts'
import { 
  Search, Plus, Location, Clock, User, Picture, VideoCamera, Document, 
  Download, Cpu, Aim, Promotion, Ship, CircleCheckFilled, CircleCloseFilled, DataAnalysis, Leaf
} from '@element-plus/icons-vue'

const router = useRouter()

const searchKeyword = ref('')
const filterType = ref('all')
const filterStatus = ref('all')
const filterSource = ref('all')
const chartView = ref('pie')
const showGISMap = ref(true)
const currentPage = ref(1)
const pageSize = ref(10)
const selectedViolations = ref([])
const enforceDrawerVisible = ref(false)
const evidenceDrawerVisible = ref(false)
const batchResultVisible = ref(false)
const drillDialogVisible = ref(false)
const drillTitle = ref('')
const drillData = ref([])
const currentViolation = ref(null)

const enforceForm = ref({
  measure: '',
  fineAmount: 0,
  deadline: null,
  record: ''
})

const batchResult = ref({
  success: 0,
  failed: 0,
  failedItems: []
})

const violationStats = ref({
  total: 156,
  pending: 23,
  processing: 18,
  resolved: 115,
  closeRate: 73.7,
  repeatRate: 12.5
})

const sourceStats = ref({
  uav: 45,
  satellite: 22,
  usv: 18,
  sensor: 38,
  camera: 33
})

const officerRanking = ref([
  { id: 1, name: '张明', department: '执法一大队', handled: 28, rate: 96, score: 95 },
  { id: 2, name: '李华', department: '执法二大队', handled: 25, rate: 94, score: 90 },
  { id: 3, name: '王强', department: '执法一大队', handled: 22, rate: 92, score: 85 },
  { id: 4, name: '陈伟', department: '执法三大队', handled: 20, rate: 90, score: 80 },
  { id: 5, name: '刘洋', department: '执法二大队', handled: 18, rate: 88, score: 75 }
])

const highRiskAreas = ref([
  { id: 1, name: '恒兴南沙基地', location: '广州市南沙区', count: 28, percentage: 100, coord: [113.5, 22.8] },
  { id: 2, name: '太二酸菜鱼基地1', location: '佛山市顺德区', count: 22, percentage: 78, coord: [113.2, 22.8] },
  { id: 3, name: '广州示范点2', location: '广州市番禺区', count: 18, percentage: 64, coord: [113.4, 22.9] },
  { id: 4, name: '肇庆示范点1', location: '肇庆市高要区', count: 15, percentage: 54, coord: [112.5, 23.0] },
  { id: 5, name: '太二酸菜鱼基地2', location: '佛山市南海区', count: 12, percentage: 43, coord: [113.1, 23.0] }
])

const violationList = ref([
  {
    id: 'V20250715001', type: 'drug', typeText: '违规用药', title: '使用禁用药物', description: '监测到养殖户使用禁用药物孔雀石绿进行鱼病防治',
    location: '太二酸菜鱼基地1-3号塘', time: '2025-07-15 08:30', reporter: 'AI监测系统', status: 'pending', statusText: '待处理',
    level: 'high', levelText: '高危', sourceType: 'uav', sourceText: '无人机', evidenceCount: 5, subject: '张某某养殖户',
    workflowStep: 0, isOverdue: false, overdueHours: 0, evidenceTypes: ['图片', '视频'],
    aiSuggestion: '建议立即立案调查，现场取样检测，固定证据后依法处理。',
    similarCases: [{ id: 1, title: 'V20250701003 违规使用孔雀石绿', result: '罚款5000元' }],
    ecoAssessment: {
      score: 68, level: 'warning',
      dimensions: [
        { name: '水质环境', score: 55, status: 'danger' },
        { name: '尾水排放', score: 72, status: 'warning' },
        { name: '碳足迹', score: 78, status: 'warning' },
        { name: '生态平衡', score: 65, status: 'danger' }
      ],
      impact: '违规使用禁用药物严重污染水体环境，对周边生态造成长期影响，可能导致区域生态评估等级下降。',
      suggestions: [
        { icon: '🧪', text: '立即停止使用禁用药物，进行水体净化处理' },
        { icon: '🌿', text: '投放生物制剂修复受损水体生态' },
        { icon: '📊', text: '加强后续监测，确保水质恢复达标' }
      ]
    }
  },
  {
    id: 'V20250715002', type: 'discharge', typeText: '偷排尾水', title: '尾水偷排行为', description: '夜间违规排放未经处理的养殖尾水至周边河道',
    location: '恒兴南沙基地-尾水排放口', time: '2025-07-14 23:45', reporter: '水质传感器', status: 'processing', statusText: '处理中',
    level: 'high', levelText: '高危', sourceType: 'sensor', sourceText: '传感器', evidenceCount: 8, subject: '恒兴养殖基地',
    workflowStep: 2, isOverdue: false, overdueHours: 0, evidenceTypes: ['视频', '数据'],
    aiSuggestion: '建议现场核查排放口，采集水样检测，固定视频证据后责令整改。',
    similarCases: [{ id: 2, title: 'V20250701005 偷排尾水', result: '责令整改+罚款3000元' }],
    ecoAssessment: {
      score: 62, level: 'danger',
      dimensions: [
        { name: '水质环境', score: 48, status: 'danger' },
        { name: '尾水排放', score: 35, status: 'danger' },
        { name: '碳足迹', score: 72, status: 'warning' },
        { name: '生态平衡', score: 58, status: 'danger' }
      ],
      impact: '偷排尾水导致周边河道水质严重恶化，COD、氨氮等指标超标，影响下游生态平衡，区域生态评估等级已下降至"较差"。',
      suggestions: [
        { icon: '🚫', text: '立即停止偷排行为，封堵违规排放口' },
        { icon: '💧', text: '启动尾水处理设施，确保达标排放' },
        { icon: '🌱', text: '建设生态湿地，增强水体自净能力' }
      ]
    }
  },
  {
    id: 'V20250715003', type: 'scope', typeText: '超范围养殖', title: '超范围养殖行为', description: '超出批准养殖区域进行养殖活动，占用生态保护区',
    location: '肇庆示范点1-外围区域', time: '2025-07-14 14:20', reporter: '卫星遥感', status: 'resolved', statusText: '已结案',
    level: 'medium', levelText: '中危', sourceType: 'satellite', sourceText: '卫星', evidenceCount: 3, subject: '王某某养殖户',
    workflowStep: 4, isOverdue: false, overdueHours: 0, evidenceTypes: ['影像'],
    aiSuggestion: '已结案。拆除违规养殖设施，恢复生态保护区原状。',
    ecoAssessment: {
      score: 72, level: 'warning',
      dimensions: [
        { name: '水质环境', score: 78, status: 'warning' },
        { name: '尾水排放', score: 75, status: 'warning' },
        { name: '碳足迹', score: 68, status: 'warning' },
        { name: '生态平衡', score: 65, status: 'danger' }
      ],
      impact: '超范围养殖占用生态保护区，破坏原有生态平衡，导致区域生态评估等级下降。',
      suggestions: [
        { icon: '🏠', text: '拆除违规养殖设施，恢复保护区原状' },
        { icon: '🌳', text: '补种水生植物，修复受损生态' }
      ]
    }
  },
  {
    id: 'V20250715004', type: 'drug', typeText: '违规用药', title: '超标使用抗生素', description: '检测发现养殖水体中抗生素含量超标3倍',
    location: '广州示范点2-5号塘', time: '2025-07-13 16:45', reporter: '水质检测', status: 'processing', statusText: '处理中',
    level: 'medium', levelText: '中危', sourceType: 'usv', sourceText: '无人船', evidenceCount: 4, subject: '李某某养殖户',
    workflowStep: 1, isOverdue: true, overdueHours: 5, evidenceTypes: ['数据', '图片'],
    aiSuggestion: '建议现场核查用药记录，采样复检，依法处理。',
    ecoAssessment: {
      score: 70, level: 'warning',
      dimensions: [
        { name: '水质环境', score: 58, status: 'danger' },
        { name: '尾水排放', score: 72, status: 'warning' },
        { name: '碳足迹', score: 80, status: 'good' },
        { name: '生态平衡', score: 68, status: 'warning' }
      ],
      impact: '抗生素超标影响水体生态平衡，可能造成抗药性细菌滋生，对养殖环境造成长期隐患。',
      suggestions: [
        { icon: '💊', text: '停止使用抗生素，改用生态防治方法' },
        { icon: '🔄', text: '增加换水频率，稀释抗生素残留' }
      ]
    }
  },
  {
    id: 'V20240315005', type: 'discharge', typeText: '偷排尾水', title: '雨天偷排尾水', description: '利用雨天掩护违规排放养殖尾水',
    location: '佛山南海基地-排水口', time: '2024-03-12 14:30', reporter: 'AI视频分析', status: 'resolved', statusText: '已结案',
    level: 'high', levelText: '高危', sourceType: 'camera', sourceText: '摄像头', evidenceCount: 6, subject: '陈某某养殖户',
    workflowStep: 4, isOverdue: false, overdueHours: 0, evidenceTypes: ['视频', '图片', '数据'],
    aiSuggestion: '已结案。罚款5000元，责令整改。',
    ecoAssessment: {
      score: 75, level: 'warning',
      dimensions: [
        { name: '水质环境', score: 70, status: 'warning' },
        { name: '尾水排放', score: 65, status: 'warning' },
        { name: '碳足迹', score: 82, status: 'good' },
        { name: '生态平衡', score: 78, status: 'warning' }
      ],
      impact: '雨天偷排利用雨水稀释掩盖违规行为，但实际污染物总量并未减少，对下游水体造成累积污染。',
      suggestions: [
        { icon: '✅', text: '已整改完成，尾水处理设施正常运行' }
      ]
    }
  },
  {
    id: 'V20240315006', type: 'other', typeText: '其他违规', title: '未按规定记录养殖日志', description: '养殖户未按规定填写养殖生产日志',
    location: '肇庆示范点2-1号塘', time: '2024-03-11 10:00', reporter: '现场检查', status: 'resolved', statusText: '已结案',
    level: 'low', levelText: '低危', sourceType: 'sensor', sourceText: '传感器', evidenceCount: 2, subject: '周某某养殖户',
    workflowStep: 4, isOverdue: false, overdueHours: 0, evidenceTypes: ['文档'],
    aiSuggestion: '已结案。责令补齐日志记录，加强日常监管。',
    ecoAssessment: {
      score: 85, level: 'good',
      dimensions: [
        { name: '水质环境', score: 88, status: 'good' },
        { name: '尾水排放', score: 82, status: 'good' },
        { name: '碳足迹', score: 80, status: 'good' },
        { name: '生态平衡', score: 88, status: 'good' }
      ],
      impact: '未记录养殖日志不影响生态环境，但影响监管追溯能力。',
      suggestions: [
        { icon: '📝', text: '补齐养殖日志记录，规范生产管理' }
      ]
    }
  },
  {
    id: 'V20240315007', type: 'drug', typeText: '违规用药', title: '使用过期饲料添加剂', description: '发现养殖户使用已过期的饲料添加剂',
    location: '恒兴南沙基地-2号塘', time: '2024-03-10 09:15', reporter: '现场检查', status: 'pending', statusText: '待处理',
    level: 'low', levelText: '低危', sourceType: 'camera', sourceText: '摄像头', evidenceCount: 3, subject: '吴某某养殖户',
    workflowStep: 0, isOverdue: true, overdueHours: 12, evidenceTypes: ['图片', '文档'],
    ecoAssessment: {
      score: 82, level: 'good',
      dimensions: [
        { name: '水质环境', score: 85, status: 'good' },
        { name: '尾水排放', score: 80, status: 'good' },
        { name: '碳足迹', score: 78, status: 'warning' },
        { name: '生态平衡', score: 85, status: 'good' }
      ],
      impact: '使用过期添加剂可能影响养殖效果，但对生态环境影响较小。',
      suggestions: [
        { icon: '📦', text: '销毁过期添加剂，采购合规产品' }
      ]
    },
    aiSuggestion: '建议现场核查，没收过期添加剂，责令整改。'
  },
  {
    id: 'V20240315008', type: 'discharge', typeText: '偷排尾水', title: '超标排放尾水', description: '尾水排放口水质指标超标',
    location: '太二酸菜鱼基地2-排水口', time: '2024-03-09 16:30', reporter: '水质传感器', status: 'processing', statusText: '处理中',
    level: 'medium', levelText: '中危', sourceType: 'sensor', sourceText: '传感器', evidenceCount: 5, subject: '郑某某养殖户',
    workflowStep: 3, isOverdue: false, overdueHours: 0, evidenceTypes: ['数据', '图片'],
    aiSuggestion: '建议现场核查尾水处理设施运行情况，采样复检。',
    ecoAssessment: {
      score: 72, level: 'warning',
      dimensions: [
        { name: '水质环境', score: 68, status: 'warning' },
        { name: '尾水排放', score: 55, status: 'danger' },
        { name: '碳足迹', score: 78, status: 'warning' },
        { name: '生态平衡', score: 75, status: 'warning' }
      ],
      impact: '尾水超标排放对周边水体造成污染，影响区域生态环境评估等级。',
      suggestions: [
        { icon: '🔧', text: '检修尾水处理设施，确保正常运行' },
        { icon: '💧', text: '加强水质监测，确保达标排放' }
      ]
    }
  }
])

const evidenceData = ref({
  air: [
    { type: 'image', name: '无人机航拍截图', source: 'UAV-01', time: '08:32:15' },
    { type: 'video', name: '投放过程录像', source: 'UAV-01', time: '08:30-08:35' }
  ],
  water: [
    { type: 'data', name: '水质采样数据', source: 'USV-01', time: '09:15:00' },
    { type: 'document', name: '水质检测报告', source: '实验室', time: '10:30:00' }
  ],
  shore: [
    { type: 'image', name: '现场照片1', source: 'CAM-01', time: '08:40:00' },
    { type: 'image', name: '现场照片2', source: 'CAM-01', time: '08:41:00' },
    { type: 'video', name: '监控录像', source: 'CAM-02', time: '08:30-09:00' }
  ]
})

const filteredViolations = computed(() => {
  let result = violationList.value
  if (filterType.value && filterType.value !== 'all') {
    result = result.filter(v => v.type === filterType.value)
  }
  if (filterStatus.value && filterStatus.value !== 'all') {
    result = result.filter(v => v.status === filterStatus.value)
  }
  if (filterSource.value && filterSource.value !== 'all') {
    result = result.filter(v => v.sourceType === filterSource.value)
  }
  if (searchKeyword.value) {
    const keyword = searchKeyword.value.toLowerCase()
    result = result.filter(v => v.title.toLowerCase().includes(keyword) || v.description.toLowerCase().includes(keyword))
  }
  return result
})

const totalViolations = computed(() => filteredViolations.value.length)

const typeChartRef = ref(null)
const heatmapChartRef = ref(null)
const efficiencyChartRef = ref(null)
const drillChartRef = ref(null)
let typeChart = null
let heatmapChart = null
let efficiencyChart = null
let drillChart = null

const getTypeTagType = (type) => {
  const types = { drug: 'danger', discharge: 'warning', scope: 'info', other: '' }
  return types[type] || ''
}

const getProgressColor = (index) => {
  const colors = ['#F56C6C', '#E6A23C', '#409EFF', '#67C23A', '#909399']
  return colors[index] || '#409EFF'
}

const getEcoColor = (score) => {
  if (score >= 80) return '#67C23A'
  if (score >= 70) return '#409EFF'
  if (score >= 60) return '#E6A23C'
  return '#F56C6C'
}

const getRankClass = (index) => {
  if (index === 0) return 'gold'
  if (index === 1) return 'silver'
  if (index === 2) return 'bronze'
  return ''
}

const getRowClassName = ({ row }) => {
  if (row.isOverdue) return 'overdue-row'
  return ''
}

const handleSelectionChange = (selection) => {
  selectedViolations.value = selection
}

const drillDown = (type) => {
  drillTitle.value = type === 'total' ? '全部违规事件' : type === 'pending' ? '待处理违规' : type === 'processing' ? '处理中违规' : type === 'resolved' ? '已结案违规' : '重复违规'
  drillData.value = violationList.value.filter(v => {
    if (type === 'total') return true
    if (type === 'pending') return v.status === 'pending'
    if (type === 'processing') return v.status === 'processing'
    if (type === 'resolved') return v.status === 'resolved'
    return false
  })
  drillDialogVisible.value = true
  setTimeout(() => initDrillChart(), 100)
}

const filterByArea = (areaId) => {
  ElMessage.info(`筛选区域: ${areaId}`)
}

const filterBySource = (source) => {
  filterSource.value = source
}

const createFromWarning = () => {
  ElMessage.success('已从智能预警中心导入违规预警')
}

const createViolation = () => {
  ElMessage.success('新增违规记录')
}

const locateOnMap = (row) => {
  router.push({ path: '/supervision/dashboard', query: { locate: row.location } })
}

const startEnforce = (row) => {
  currentViolation.value = row
  enforceDrawerVisible.value = true
}

const investigate = (row) => {
  row.workflowStep = 2
  ElMessage.success('已进入调查阶段')
}

const collectEvidence = (row) => {
  currentViolation.value = row
  evidenceDrawerVisible.value = true
}

const closeCase = (row) => {
  row.status = 'resolved'
  row.statusText = '已结案'
  row.workflowStep = 4
  ElMessage.success('案件已结案')
}

const viewHistory = (row) => {
  currentViolation.value = row
  enforceDrawerVisible.value = true
}

const viewEvidencePackage = (row) => {
  currentViolation.value = row
  evidenceDrawerVisible.value = true
}

const goTrace = (row) => {
  router.push({ path: '/supervision/traceability', query: { violationId: row.id } })
}

const viewEvidence = (row) => {
  currentViolation.value = row
  evidenceDrawerVisible.value = true
}

const previewEvidence = (item) => {
  ElMessage.info(`预览证据: ${item.name}`)
}

const exportEvidenceReport = () => {
  ElMessage.success('执法报告导出成功')
}

const handlePhotoChange = (file) => {
  ElMessage.success(`已选择照片: ${file.name}`)
}

const handleVideoChange = (file) => {
  ElMessage.success(`已选择视频: ${file.name}`)
}

const submitEnforce = () => {
  if (!enforceForm.value.measure) {
    ElMessage.warning('请选择执法措施')
    return
  }
  if (currentViolation.value) {
    currentViolation.value.workflowStep = Math.min(currentViolation.value.workflowStep + 1, 4)
    if (currentViolation.value.workflowStep === 4) {
      currentViolation.value.status = 'resolved'
      currentViolation.value.statusText = '已结案'
    } else {
      currentViolation.value.status = 'processing'
      currentViolation.value.statusText = '处理中'
    }
  }
  enforceDrawerVisible.value = false
  ElMessage.success('执法信息已提交')
}

const batchDispatch = () => {
  batchResult.value = { success: selectedViolations.value.length, failed: 0, failedItems: [] }
  batchResultVisible.value = true
}

const batchExport = () => {
  batchResult.value = { success: selectedViolations.value.length, failed: 0, failedItems: [] }
  batchResultVisible.value = true
}

const batchClose = () => {
  selectedViolations.value.forEach(v => {
    v.status = 'resolved'
    v.statusText = '已结案'
    v.workflowStep = 4
  })
  batchResult.value = { success: selectedViolations.value.length, failed: 0, failedItems: [] }
  batchResultVisible.value = true
}

const viewSimilarCase = (caseItem) => {
  ElMessage.info(`查看案例: ${caseItem.title}`)
}

const initTypeChart = () => {
  if (!typeChartRef.value) return
  if (typeChart) typeChart.dispose()
  typeChart = echarts.init(typeChartRef.value)
  
  if (chartView.value === 'pie') {
    typeChart.setOption({
      tooltip: { trigger: 'item', backgroundColor: 'rgba(13, 35, 57, 0.9)', borderColor: 'rgba(64, 158, 255, 0.3)', textStyle: { color: '#fff' } },
      legend: { orient: 'vertical', right: 10, top: 'center', textStyle: { color: '#c0c4cc', fontSize: 11 } },
      series: [{
        type: 'pie', radius: ['35%', '60%'], center: ['35%', '50%'], avoidLabelOverlap: false,
        itemStyle: { borderRadius: 4, borderColor: 'rgba(13, 35, 57, 0.8)', borderWidth: 2 },
        label: { show: false },
        emphasis: { label: { show: true, fontSize: 12, fontWeight: 'bold', color: '#fff' } },
        data: [
          { value: 45, name: '违规用药', itemStyle: { color: '#F56C6C' } },
          { value: 38, name: '偷排尾水', itemStyle: { color: '#E6A23C' } },
          { value: 25, name: '超范围养殖', itemStyle: { color: '#409EFF' } },
          { value: 18, name: '其他违规', itemStyle: { color: '#909399' } }
        ]
      }]
    })
  } else {
    typeChart.setOption({
      tooltip: { trigger: 'axis', backgroundColor: 'rgba(13, 35, 57, 0.9)', borderColor: 'rgba(64, 158, 255, 0.3)', textStyle: { color: '#fff' } },
      legend: { data: ['违规用药', '偷排尾水', '超范围养殖', '其他违规'], textStyle: { color: '#c0c4cc', fontSize: 10 }, top: 5 },
      grid: { left: '3%', right: '4%', bottom: '3%', top: '15%', containLabel: true },
      xAxis: { type: 'category', data: ['1月', '2月', '3月', '4月', '5月', '6月'], axisLine: { lineStyle: { color: 'rgba(64, 158, 255, 0.3)' } }, axisLabel: { color: '#909399' } },
      yAxis: { type: 'value', axisLine: { lineStyle: { color: 'rgba(64, 158, 255, 0.3)' } }, axisLabel: { color: '#909399' }, splitLine: { lineStyle: { color: 'rgba(64, 158, 255, 0.1)' } } },
      series: [
        { name: '违规用药', type: 'line', smooth: true, data: [12, 15, 18, 14, 16, 20], itemStyle: { color: '#F56C6C' } },
        { name: '偷排尾水', type: 'line', smooth: true, data: [8, 10, 12, 9, 11, 14], itemStyle: { color: '#E6A23C' } },
        { name: '超范围养殖', type: 'line', smooth: true, data: [5, 6, 8, 7, 9, 10], itemStyle: { color: '#409EFF' } },
        { name: '其他违规', type: 'line', smooth: true, data: [3, 4, 5, 4, 6, 7], itemStyle: { color: '#909399' } }
      ]
    })
  }
}

const initHeatmapChart = () => {
  if (!heatmapChartRef.value) return
  if (heatmapChart) heatmapChart.dispose()
  heatmapChart = echarts.init(heatmapChartRef.value)
  
  const areas = highRiskAreas.value.map((area, idx) => ({
    name: area.name, value: [...area.coord, area.count], itemStyle: { color: getProgressColor(idx) }
  }))
  
  fetch('https://geo.datav.aliyun.com/areas_v3/bound/440000_full.json')
    .then(response => response.json())
    .then(data => {
      echarts.registerMap('guangdong', data)
      heatmapChart.setOption({
        tooltip: { trigger: 'item', backgroundColor: 'rgba(13, 35, 57, 0.9)', borderColor: 'rgba(64, 158, 255, 0.3)', textStyle: { color: '#fff' }, formatter: (p) => `${p.name}<br/>违规次数: ${p.value[2]}` },
        geo: { map: 'guangdong', roam: false, zoom: 8, center: [113.2, 22.9], itemStyle: { areaColor: 'rgba(13, 35, 57, 0.6)', borderColor: 'rgba(64, 158, 255, 0.3)' }, emphasis: { itemStyle: { areaColor: 'rgba(64, 158, 255, 0.3)' } } },
        series: [{
          type: 'scatter', coordinateSystem: 'geo', data: areas, symbolSize: (val) => Math.max(val[2] / 2, 15),
          label: { show: true, formatter: '{b}', position: 'right', color: '#fff', fontSize: 10 },
          itemStyle: { shadowBlur: 10, shadowColor: 'rgba(64, 158, 255, 0.5)' }
        }]
      })
    })
    .catch(() => {
      heatmapChart.setOption({
        title: { text: '地图数据加载中...', left: 'center', top: 'center', textStyle: { color: '#909399', fontSize: 14 } }
      })
    })
}

const initEfficiencyChart = () => {
  if (!efficiencyChartRef.value) return
  if (efficiencyChart) efficiencyChart.dispose()
  efficiencyChart = echarts.init(efficiencyChartRef.value)
  
  efficiencyChart.setOption({
    tooltip: { trigger: 'axis', backgroundColor: 'rgba(13, 35, 57, 0.9)', borderColor: 'rgba(64, 158, 255, 0.3)', textStyle: { color: '#fff' } },
    legend: { data: ['结案率', '满意度'], textStyle: { color: '#c0c4cc', fontSize: 10 }, top: 0 },
    grid: { left: '3%', right: '4%', bottom: '3%', top: '20%', containLabel: true },
    xAxis: { type: 'category', data: ['广州', '佛山', '肇庆', '中山', '珠海'], axisLine: { lineStyle: { color: 'rgba(64, 158, 255, 0.3)' } }, axisLabel: { color: '#909399', fontSize: 10 } },
    yAxis: { type: 'value', max: 100, axisLine: { lineStyle: { color: 'rgba(64, 158, 255, 0.3)' } }, axisLabel: { color: '#909399' }, splitLine: { lineStyle: { color: 'rgba(64, 158, 255, 0.1)' } } },
    series: [
      { name: '结案率', type: 'bar', data: [95, 92, 88, 90, 85], itemStyle: { color: '#409EFF', borderRadius: [4, 4, 0, 0] } },
      { name: '满意度', type: 'bar', data: [90, 88, 85, 87, 82], itemStyle: { color: '#67C23A', borderRadius: [4, 4, 0, 0] } }
    ]
  })
}

const initDrillChart = () => {
  if (!drillChartRef.value) return
  if (drillChart) drillChart.dispose()
  drillChart = echarts.init(drillChartRef.value)
  
  drillChart.setOption({
    tooltip: { trigger: 'item', backgroundColor: 'rgba(13, 35, 57, 0.9)', borderColor: 'rgba(64, 158, 255, 0.3)', textStyle: { color: '#fff' } },
    legend: { orient: 'vertical', right: 10, top: 'center', textStyle: { color: '#c0c4cc' } },
    series: [{
      type: 'pie', radius: ['40%', '65%'], center: ['40%', '50%'],
      data: [
        { value: 45, name: '违规用药', itemStyle: { color: '#F56C6C' } },
        { value: 38, name: '偷排尾水', itemStyle: { color: '#E6A23C' } },
        { value: 25, name: '超范围养殖', itemStyle: { color: '#409EFF' } },
        { value: 18, name: '其他违规', itemStyle: { color: '#909399' } }
      ]
    }]
  })
}

const handleResize = () => {
  typeChart?.resize()
  heatmapChart?.resize()
  efficiencyChart?.resize()
  drillChart?.resize()
}

watch(chartView, () => {
  initTypeChart()
})

onMounted(() => {
  initTypeChart()
  initHeatmapChart()
  initEfficiencyChart()
  window.addEventListener('resize', handleResize)
})

onUnmounted(() => {
  window.removeEventListener('resize', handleResize)
  typeChart?.dispose()
  heatmapChart?.dispose()
  efficiencyChart?.dispose()
  drillChart?.dispose()
})
</script>

<style lang="scss" scoped>
.violation-tracking {
  width: 100%; height: 100%; display: flex; flex-direction: column; gap: 12px; overflow: hidden; padding: 12px;
  background: linear-gradient(180deg, rgba(13, 35, 57, 0.95) 0%, rgba(26, 58, 92, 0.95) 100%);
  
  .tracking-header {
    display: flex; justify-content: space-between; align-items: center; padding: 12px 16px;
    background: rgba(13, 35, 57, 0.6); border-radius: 8px; border: 1px solid rgba(64, 158, 255, 0.2);
    
    .header-stats { display: flex; gap: 24px;
      .stat-item { display: flex; flex-direction: column; align-items: center; padding: 8px 16px; cursor: pointer; transition: all 0.3s;
        &:hover { background: rgba(64, 158, 255, 0.1); border-radius: 6px; }
        .stat-value { font-size: 26px; font-weight: bold; color: #fff; }
        .stat-label { font-size: 12px; color: #909399; margin-top: 2px; }
        .stat-trend { font-size: 10px; margin-top: 4px; &.danger { color: #F56C6C; } }
        .stat-rate { font-size: 10px; color: #67C23A; margin-top: 4px; }
        &.pending .stat-value { color: #F56C6C; }
        &.processing .stat-value { color: #E6A23C; }
        &.resolved .stat-value { color: #67C23A; }
        &.repeat .stat-value { color: #909399; }
      }
    }
    .header-actions { display: flex; gap: 8px; }
  }
  
  .tracking-body { flex: 1; display: flex; gap: 12px; min-height: 0;
    .left-panel { width: 380px; display: flex; flex-direction: column; gap: 12px; flex-shrink: 0; }
    .right-panel { flex: 1; display: flex; flex-direction: column; min-width: 0; }
  }
  
  .panel-card {
    background: rgba(13, 35, 57, 0.6); border-radius: 8px; border: 1px solid rgba(64, 158, 255, 0.2);
    display: flex; flex-direction: column;
    &.full-height { flex: 1; }
    .card-header { display: flex; justify-content: space-between; align-items: center; padding: 10px 14px; border-bottom: 1px solid rgba(64, 158, 255, 0.1);
      .title { font-size: 13px; font-weight: 500; color: #fff; }
    }
    .card-body { flex: 1; padding: 10px; overflow: auto; display: flex; flex-direction: column; }
  }
  
  .chart-container { width: 100%; height: 160px; }
  .gis-heatmap-container { width: 100%; height: 180px; }
  .chart-hint { font-size: 10px; color: #909399; text-align: center; margin-top: 6px; }
  
  .type-legend { margin-top: 8px; padding-top: 8px; border-top: 1px solid rgba(64, 158, 255, 0.1);
    .legend-group { margin-bottom: 6px;
      .legend-title { font-size: 11px; color: #c0c4cc; display: flex; align-items: center; gap: 4px; }
      .legend-items { display: flex; flex-wrap: wrap; gap: 8px; margin-left: 12px; margin-top: 4px; }
      .item { font-size: 10px; color: #909399; cursor: pointer; &:hover { color: #409EFF; } }
    }
    .dot { width: 8px; height: 8px; border-radius: 50%; display: inline-block;
      &.air { background: #409EFF; } &.water { background: #67C23A; } &.shore { background: #E6A23C; }
    }
  }
  
  .area-list { display: flex; flex-direction: column; gap: 8px;
    .area-item { display: flex; align-items: center; gap: 10px; padding: 8px; background: rgba(13, 35, 57, 0.4); border-radius: 6px; cursor: pointer; transition: all 0.3s;
      &:hover { background: rgba(64, 158, 255, 0.1); }
      .area-rank { width: 22px; height: 22px; border-radius: 50%; display: flex; align-items: center; justify-content: center; font-size: 11px; font-weight: bold; color: #fff; background: #409EFF;
        &.gold { background: linear-gradient(135deg, #FFD700, #FFA500); } &.silver { background: linear-gradient(135deg, #C0C0C0, #A0A0A0); } &.bronze { background: linear-gradient(135deg, #CD7F32, #8B4513); }
      }
      .area-info { flex: 1; display: flex; flex-direction: column; gap: 2px;
        .area-name { font-size: 12px; color: #fff; } .area-location { font-size: 10px; color: #909399; }
      }
      .area-count { text-align: right; .count { font-size: 16px; font-weight: bold; color: #F56C6C; } .label { font-size: 10px; color: #909399; margin-left: 2px; } }
      .el-progress { width: 100%; margin-top: 6px; }
    }
  }
  
  .efficiency-stats { display: grid; grid-template-columns: repeat(2, 1fr); gap: 8px;
    .eff-item { display: flex; flex-direction: column; align-items: center; padding: 10px; background: rgba(13, 35, 57, 0.4); border-radius: 6px;
      .eff-label { font-size: 10px; color: #909399; } .eff-value { font-size: 18px; font-weight: bold; color: #409EFF; .unit { font-size: 10px; color: #909399; } }
      .eff-trend { font-size: 9px; margin-top: 2px; &.down { color: #67C23A; } }
    }
  }
  
  .efficiency-chart-section { margin-top: 10px;
    h4 { font-size: 11px; color: #c0c4cc; margin: 0 0 6px 0; }
    .efficiency-chart { width: 100%; height: 100px; }
  }
  
  .officer-ranking { margin-top: 10px;
    h4 { font-size: 11px; color: #c0c4cc; margin: 0 0 6px 0; }
    .ranking-list { display: flex; flex-direction: column; gap: 6px; }
    .ranking-item { display: flex; align-items: center; gap: 8px; padding: 6px 8px; background: rgba(13, 35, 57, 0.4); border-radius: 4px;
      .rank { width: 18px; height: 18px; border-radius: 50%; display: flex; align-items: center; justify-content: center; font-size: 10px; font-weight: bold; color: #fff; background: #409EFF;
        &.gold { background: linear-gradient(135deg, #FFD700, #FFA500); } &.silver { background: linear-gradient(135deg, #C0C0C0, #A0A0A0); } &.bronze { background: linear-gradient(135deg, #CD7F32, #8B4513); }
      }
      .officer-name { font-size: 11px; color: #fff; width: 50px; }
      .officer-dept { font-size: 9px; color: #909399; flex: 1; }
      .officer-stats { display: flex; flex-direction: column; align-items: flex-end; .handled, .rate { font-size: 9px; color: #909399; } }
      .el-progress { width: 60px; }
    }
  }
  
  .header-filters { display: flex; gap: 6px; }
  .batch-actions { display: flex; gap: 6px; margin-left: 12px; }
  
  .violation-table { flex: 1; min-height: 0; }
  .table-pagination { padding: 10px 0; display: flex; justify-content: flex-end; }
  
  .level-badge { display: inline-flex; align-items: center; gap: 4px; padding: 2px 8px; border-radius: 4px; font-size: 11px;
    .level-dot { width: 6px; height: 6px; border-radius: 50%; }
    &.high { background: rgba(245, 108, 108, 0.2); color: #F56C6C; .level-dot { background: #F56C6C; } }
    &.medium { background: rgba(230, 162, 60, 0.2); color: #E6A23C; .level-dot { background: #E6A23C; } }
    &.low { background: rgba(103, 194, 58, 0.2); color: #67C23A; .level-dot { background: #67C23A; } }
  }
  
  .type-source-cell { display: flex; flex-direction: column; gap: 4px; }
  .source-tag { display: inline-flex; align-items: center; gap: 3px; padding: 1px 6px; border-radius: 3px; font-size: 10px;
    &.source-uav { background: rgba(64, 158, 255, 0.2); color: #409EFF; border: 1px solid rgba(64, 158, 255, 0.3); }
    &.source-satellite { background: rgba(144, 147, 153, 0.2); color: #909399; border: 1px solid rgba(144, 147, 153, 0.3); }
    &.source-usv { background: rgba(103, 194, 58, 0.2); color: #67C23A; border: 1px solid rgba(103, 194, 58, 0.3); }
    &.source-sensor { background: rgba(230, 162, 60, 0.2); color: #E6A23C; border: 1px solid rgba(230, 162, 60, 0.3); }
    &.source-camera { background: rgba(245, 108, 108, 0.2); color: #F56C6C; border: 1px solid rgba(245, 108, 108, 0.3); }
  }
  
  .violation-detail { display: flex; flex-direction: column; gap: 2px;
    .violation-title { font-size: 12px; color: #fff; }
    .violation-desc { font-size: 10px; color: #909399; white-space: nowrap; overflow: hidden; text-overflow: ellipsis; }
  }
  
  .location-info { display: flex; align-items: center; gap: 4px; font-size: 11px;
    .locate-icon { cursor: pointer; color: #409EFF; &:hover { color: #66b1ff; } }
  }
  
  .time-cell { display: flex; flex-direction: column; gap: 2px; font-size: 11px;
    .overdue-tag { font-size: 9px; color: #F56C6C; }
  }
  
  .workflow-cell { display: flex; flex-direction: column; gap: 6px;
    .workflow-steps { display: flex; align-items: center; }
    .step { display: flex; flex-direction: column; align-items: center; gap: 2px;
      .step-icon { width: 18px; height: 18px; border-radius: 50%; display: flex; align-items: center; justify-content: center; font-size: 9px; background: rgba(144, 147, 153, 0.3); color: #909399; }
      .step-label { font-size: 9px; color: #909399; }
      &.active { .step-icon { background: rgba(64, 158, 255, 0.3); color: #409EFF; } .step-label { color: #409EFF; } }
      &.completed { .step-icon { background: rgba(103, 194, 58, 0.3); color: #67C23A; } .step-label { color: #67C23A; } }
    }
    .step-line { width: 16px; height: 2px; background: rgba(144, 147, 153, 0.3); &.active { background: rgba(64, 158, 255, 0.5); } }
    .workflow-actions { display: flex; gap: 4px; }
  }
  
  .evidence-cell { display: flex; flex-wrap: wrap; gap: 4px; }
  .evidence-tag { cursor: pointer; &:hover { opacity: 0.8; } }
  .action-buttons { display: flex; gap: 4px; }
  
  .enforce-drawer {
    .enforce-header { display: flex; align-items: center; gap: 12px; margin-bottom: 16px;
      .enforce-id { font-size: 13px; color: #909399; }
      .enforce-status { padding: 2px 10px; border-radius: 4px; font-size: 11px;
        &.pending { background: rgba(245, 108, 108, 0.2); color: #F56C6C; }
        &.processing { background: rgba(230, 162, 60, 0.2); color: #E6A23C; }
        &.resolved { background: rgba(103, 194, 58, 0.2); color: #67C23A; }
      }
    }
  }
  
  .ai-suggestion-panel { background: rgba(64, 158, 255, 0.1); border-radius: 8px; padding: 12px; margin-bottom: 16px; border: 1px solid rgba(64, 158, 255, 0.2);
    .panel-title { font-size: 13px; font-weight: 500; color: #409EFF; margin-bottom: 8px; display: flex; align-items: center; gap: 6px; }
    .ai-icon { color: #409EFF; }
    .main-suggestion { font-size: 12px; color: #c0c4cc; line-height: 1.6; }
    .similar-cases { margin-top: 10px; padding-top: 10px; border-top: 1px solid rgba(64, 158, 255, 0.1);
      .cases-title { font-size: 11px; color: #909399; margin-bottom: 6px; }
      .case-list { display: flex; flex-direction: column; gap: 4px; }
      .case-item { display: flex; justify-content: space-between; align-items: center; padding: 6px 8px; background: rgba(13, 35, 57, 0.4); border-radius: 4px; cursor: pointer;
        &:hover { background: rgba(13, 35, 57, 0.6); }
        .case-title { font-size: 11px; color: #c0c4cc; } .case-result { font-size: 10px; color: #67C23A; }
      }
    }
  }
  
  .eco-assessment-panel { background: rgba(0, 255, 136, 0.05); border-radius: 8px; padding: 12px; margin-bottom: 16px; border: 1px solid rgba(0, 255, 136, 0.2);
    .panel-title { font-size: 13px; font-weight: 500; color: #00ff88; margin-bottom: 12px; display: flex; align-items: center; gap: 6px; }
    .eco-icon { color: #00ff88; }
    .eco-content { display: flex; flex-direction: column; gap: 12px; }
    .eco-score-section { display: flex; gap: 16px; align-items: flex-start; }
    .eco-score { min-width: 80px; padding: 12px; border-radius: 8px; text-align: center;
      &.good { background: rgba(103, 194, 58, 0.15); border: 1px solid rgba(103, 194, 58, 0.3); }
      &.warning { background: rgba(230, 162, 60, 0.15); border: 1px solid rgba(230, 162, 60, 0.3); }
      &.danger { background: rgba(245, 108, 108, 0.15); border: 1px solid rgba(245, 108, 108, 0.3); }
      .score-value { font-size: 24px; font-weight: 700; color: #fff; display: block; }
      .score-label { font-size: 10px; color: #909399; }
    }
    .eco-details { flex: 1; display: flex; flex-direction: column; gap: 8px; }
    .eco-detail-item { display: flex; align-items: center; gap: 8px;
      .dim-name { font-size: 11px; color: #909399; width: 60px; flex-shrink: 0; }
      .el-progress { flex: 1; }
      .dim-score { font-size: 11px; font-weight: 600; width: 35px; text-align: right;
        &.good { color: #67C23A; } &.warning { color: #E6A23C; } &.danger { color: #F56C6C; }
      }
    }
    .eco-impact { padding: 10px; background: rgba(245, 108, 108, 0.08); border-radius: 6px;
      .impact-title { font-size: 11px; color: #F56C6C; margin-bottom: 6px; font-weight: 500; }
      .impact-content { font-size: 11px; color: #c0c4cc; line-height: 1.5; }
    }
    .eco-suggestion { padding: 10px; background: rgba(64, 158, 255, 0.08); border-radius: 6px;
      .suggestion-title { font-size: 11px; color: #409EFF; margin-bottom: 8px; font-weight: 500; }
      .suggestion-list { display: flex; flex-direction: column; gap: 6px; }
      .suggestion-item { display: flex; align-items: flex-start; gap: 6px; font-size: 11px; color: #c0c4cc;
        .suggestion-icon { font-size: 14px; }
      }
    }
  }
  
  .enforce-form { .unit { margin-left: 8px; color: #909399; font-size: 12px; } }
  .drawer-footer { display: flex; justify-content: flex-end; gap: 8px; margin-top: 16px; }
  
  .evidence-drawer {
    .evidence-header { display: flex; justify-content: space-between; align-items: center; margin-bottom: 16px;
      .evidence-title { font-size: 15px; color: #fff; }
    }
    .evidence-sections { display: flex; flex-direction: column; gap: 12px;
      .section-title { font-size: 12px; color: #c0c4cc; display: flex; align-items: center; gap: 6px; margin-bottom: 6px; }
      .section-items { display: flex; flex-wrap: wrap; gap: 8px; }
      .evidence-item { display: flex; align-items: center; gap: 6px; padding: 6px 10px; background: rgba(13, 35, 57, 0.6); border-radius: 6px; cursor: pointer; transition: all 0.3s;
        &:hover { background: rgba(64, 158, 255, 0.2); }
        .el-icon { font-size: 16px; }
        .item-name { font-size: 11px; color: #c0c4cc; }
        .item-meta { font-size: 9px; color: #909399; }
      }
    }
  }
  
  .drill-dialog { .drill-chart { width: 100%; height: 200px; } }
  
  .batch-result-dialog { .result-stats { display: flex; gap: 24px; margin-bottom: 16px;
    .stat { text-align: center; .stat-value { font-size: 28px; font-weight: bold; }
      &.success .stat-value { color: #67C23A; } &.failed .stat-value { color: #F56C6C; }
    }
  }}
  
  :deep(.el-table) { background: transparent; --el-table-bg-color: transparent; --el-table-tr-bg-color: transparent; --el-table-header-bg-color: rgba(13, 35, 57, 0.6); --el-table-row-hover-bg-color: rgba(64, 158, 255, 0.1); --el-table-border-color: rgba(64, 158, 255, 0.1);
    th.el-table__cell { background: rgba(13, 35, 57, 0.6); color: #c0c4cc; font-weight: 500; }
    td.el-table__cell { color: #c0c4cc; }
    .el-table__body tr { &.overdue-row { background: rgba(245, 108, 108, 0.1) !important; animation: pulse 2s infinite; } }
  }
  
  :deep(.el-select), :deep(.el-input), :deep(.el-date-picker) { --el-input-bg-color: rgba(13, 35, 57, 0.6); --el-input-border-color: rgba(64, 158, 255, 0.3); --el-input-text-color: #c0c4cc; --el-input-placeholder-color: #909399; }
  :deep(.el-button) { --el-button-bg-color: rgba(13, 35, 57, 0.6); --el-button-border-color: rgba(64, 158, 255, 0.3); --el-button-text-color: #c0c4cc; }
  :deep(.el-radio-button__inner) { background: rgba(13, 35, 57, 0.6); border-color: rgba(64, 158, 255, 0.3); color: #c0c4cc; }
  :deep(.el-radio-button__original-radio:checked + .el-radio-button__inner) { background: #409EFF; border-color: #409EFF; }
  :deep(.el-pagination) { --el-pagination-bg-color: rgba(13, 35, 57, 0.6); --el-pagination-button-bg-color: rgba(13, 35, 57, 0.6); --el-pagination-hover-color: #409EFF; }
  :deep(.el-drawer) { background: linear-gradient(180deg, rgba(13, 35, 57, 0.98) 0%, rgba(26, 58, 92, 0.98) 100%); }
  :deep(.el-drawer__header) { color: #fff; border-bottom: 1px solid rgba(64, 158, 255, 0.2); }
  :deep(.el-upload--picture-card) { background: rgba(13, 35, 57, 0.6); border-color: rgba(64, 158, 255, 0.3); }
  
  @keyframes pulse { 0%, 100% { opacity: 1; } 50% { opacity: 0.7; } }
}
</style>