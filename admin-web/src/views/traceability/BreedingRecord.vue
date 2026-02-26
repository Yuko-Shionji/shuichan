<template>
  <div class="page-container breeding-record-page">
    <div class="page-header">
      <div class="header-content">
        <h1 class="page-title">养殖过程全流程记录</h1>
        <p class="page-subtitle">操作规范 · 数据准确 · 过程可追溯 · 闭环管理</p>
      </div>
      <div class="header-actions">
        <el-button type="primary" :icon="Plus" @click="addRecord">新增记录</el-button>
        <el-button type="success" :icon="Download" @click="batchExport">批量导出</el-button>
        <el-button type="warning" :icon="Link" @click="syncFromSmart">智能同步</el-button>
        <el-button type="info" :icon="Setting" @click="showSettingsDialog = true">记录设置</el-button>
        <el-button :icon="Refresh" @click="refreshData" :loading="loading">刷新</el-button>
      </div>
    </div>

    <div class="stats-grid">
      <div class="stat-item record-stat" @click="drillDown('record')">
        <div class="stat-icon">📝</div>
        <div class="stat-value">{{ recordCount }}</div>
        <div class="stat-label">操作记录</div>
        <div class="stat-trend positive">+{{ recordTrend }}条</div>
        <div class="stat-drill">点击下钻分析</div>
      </div>
      <div class="stat-item compliance-stat" @click="drillDown('compliance')">
        <div class="stat-icon">✅</div>
        <div class="stat-value">{{ complianceRate }}%</div>
        <div class="stat-label">规范操作率</div>
        <div class="stat-trend positive">+{{ complianceTrend }}%</div>
        <div class="stat-drill">点击查看异常</div>
      </div>
      <div class="stat-item proof-stat" @click="drillDown('proof')">
        <div class="stat-icon">📸</div>
        <div class="stat-value">{{ proofRate }}%</div>
        <div class="stat-label">凭证完备率</div>
        <div class="stat-proof-detail">
          <span class="proof-type photo">照片 {{ photoProofCount }}</span>
          <span class="proof-type video">视频 {{ videoProofCount }}</span>
          <span class="proof-type sensor">传感器 {{ sensorProofCount }}</span>
        </div>
      </div>
      <div class="stat-item alert-stat" :class="{ warning: alertCount > 0 }" @click="drillDown('alert')">
        <div class="stat-icon">⚠️</div>
        <div class="stat-value">{{ alertCount }}</div>
        <div class="stat-label">异常预警</div>
        <div class="stat-trend negative" v-if="alertCount > 0">需处理</div>
      </div>
      <div class="stat-item closed-stat">
        <div class="stat-icon">🔄</div>
        <div class="stat-value">{{ closedRate }}%</div>
        <div class="stat-label">闭环完成率</div>
        <div class="stat-trend positive">+{{ closedTrend }}%</div>
      </div>
      <div class="stat-item sync-stat">
        <div class="stat-icon">🔗</div>
        <div class="stat-value">{{ syncCount }}</div>
        <div class="stat-label">智能同步</div>
        <div class="stat-sync-detail">今日自动生成</div>
      </div>
    </div>

    <div class="main-content-grid">
      <div class="left-section">
        <div class="tech-card heatmap-card">
          <div class="card-header">
            <h3>🗺️ 养殖操作热力图</h3>
            <div class="card-actions">
              <el-select v-model="heatmapType" size="small" style="width: 120px;" @change="updateHeatmap">
                <el-option label="操作频率" value="frequency" />
                <el-option label="异常分布" value="anomaly" />
                <el-option label="凭证状态" value="proof" />
              </el-select>
              <el-date-picker v-model="heatmapDate" type="date" size="small" placeholder="选择日期" style="width: 140px;" />
            </div>
          </div>
          <div class="card-body">
            <div class="heatmap-container">
              <div class="heatmap-legend">
                <span class="legend-label">操作频率:</span>
                <div class="legend-scale">
                  <span class="scale-item low">低</span>
                  <span class="scale-gradient"></span>
                  <span class="scale-item high">高</span>
                </div>
                <div class="legend-colors">
                  <span class="color-item green"></span>
                  <span class="color-item blue"></span>
                  <span class="color-item yellow"></span>
                  <span class="color-item red"></span>
                </div>
              </div>
              <div class="heatmap-grid">
                <div v-for="(zone, index) in heatmapZones" :key="index"
                  class="heatmap-zone"
                  :class="zone.level"
                  :style="{ backgroundColor: getHeatmapColor(zone.level) }"
                  @click="filterByZone(zone)">
                  <div class="zone-name">{{ zone.name }}</div>
                  <div class="zone-count">{{ zone.count }}次</div>
                  <div class="zone-source" v-if="zone.source">
                    <span class="source-tag air" v-if="zone.source.air">🛸</span>
                    <span class="source-tag water" v-if="zone.source.water">🚢</span>
                    <span class="source-tag shore" v-if="zone.source.shore">📹</span>
                  </div>
                </div>
              </div>
            </div>
          </div>
        </div>

        <div class="tech-card record-list-card">
          <div class="card-header">
            <h3>📋 操作记录列表</h3>
            <div class="card-actions">
              <el-checkbox v-model="showAnomalyOnly" @change="filterRecords">仅显示异常</el-checkbox>
              <el-input v-model="searchQuery" placeholder="搜索记录..." size="small" style="width: 160px;" clearable>
                <template #prefix><el-icon><Search /></el-icon></template>
              </el-input>
              <el-select v-model="recordType" size="small" style="width: 100px;" @change="filterRecords">
                <el-option label="全部类型" value="all" />
                <el-option label="投喂" value="feeding" />
                <el-option label="换水" value="water" />
                <el-option label="用药" value="medication" />
                <el-option label="检测" value="inspection" />
                <el-option label="捕捞" value="fishing" />
              </el-select>
            </div>
          </div>
          <div class="card-body">
            <div class="batch-actions" v-if="selectedRecords.length > 0">
              <span class="selected-count">已选择 {{ selectedRecords.length }} 条记录</span>
              <el-button size="small" type="primary" @click="batchApprove">批量审核</el-button>
              <el-button size="small" type="success" @click="batchExportProof">批量导出凭证</el-button>
              <el-button size="small" type="danger" @click="batchDelete">批量删除</el-button>
            </div>
            
            <el-table :data="filteredRecords" style="width: 100%" @selection-change="handleSelectionChange" v-loading="loading">
              <el-table-column type="selection" width="50" />
              <el-table-column prop="date" label="日期时间" width="140">
                <template #default="scope">
                  <div class="date-cell">
                    <div class="date-day">{{ scope.row.date }}</div>
                    <div class="date-time">{{ scope.row.time }}</div>
                  </div>
                </template>
              </el-table-column>
              <el-table-column prop="type" label="类型" width="90">
                <template #default="scope">
                  <el-tag :type="getTypeTag(scope.row.type)" size="small" effect="dark">
                    {{ scope.row.typeLabel }}
                  </el-tag>
                </template>
              </el-table-column>
              <el-table-column prop="detail" label="操作详情" min-width="200">
                <template #default="scope">
                  <div class="detail-cell">
                    <div class="detail-title">{{ scope.row.title }}</div>
                    <div class="detail-desc">{{ scope.row.description }}</div>
                    <div class="detail-source">
                      <span class="source-badge" :class="scope.row.source" @click="viewSourceDetail(scope.row)">
                        <span class="source-icon">{{ getSourceIcon(scope.row.source) }}</span>
                        {{ getSourceLabel(scope.row.source) }}
                      </span>
                    </div>
                  </div>
                </template>
              </el-table-column>
              <el-table-column prop="operator" label="操作人" width="100">
                <template #default="scope">
                  <div class="operator-cell">
                    <div class="operator-name">{{ scope.row.operator }}</div>
                    <div class="operator-role">{{ scope.row.role }}</div>
                  </div>
                </template>
              </el-table-column>
              <el-table-column prop="proof" label="凭证" width="120">
                <template #default="scope">
                  <div class="proof-cell">
                    <div class="proof-status" :class="scope.row.proofStatus">
                      {{ getProofStatusText(scope.row.proofStatus) }}
                    </div>
                    <div class="proof-types" v-if="scope.row.proofTypes?.length">
                      <span v-for="type in scope.row.proofTypes" :key="type" class="proof-type-icon" :class="type">
                        {{ getProofTypeIcon(type) }}
                      </span>
                    </div>
                  </div>
                </template>
              </el-table-column>
              <el-table-column prop="status" label="状态" width="100">
                <template #default="scope">
                  <div class="status-flow">
                    <div class="status-current" :class="scope.row.status">
                      {{ getStatusText(scope.row.status) }}
                    </div>
                    <div class="status-flow-indicator" v-if="scope.row.status !== 'completed'">
                      <span class="flow-step" :class="{ active: scope.row.status === 'pending' }">记录</span>
                      <span class="flow-arrow">→</span>
                      <span class="flow-step" :class="{ active: scope.row.status === 'reviewing' }">审核</span>
                      <span class="flow-arrow">→</span>
                      <span class="flow-step" :class="{ active: scope.row.status === 'anomaly' }">异常</span>
                      <span class="flow-arrow">→</span>
                      <span class="flow-step" :class="{ active: scope.row.status === 'traced' }">追溯</span>
                    </div>
                  </div>
                </template>
              </el-table-column>
              <el-table-column prop="blockchain" label="区块链存证" width="120">
                <template #default="scope">
                  <div class="blockchain-cell" v-if="scope.row.blockchain">
                    <div class="blockchain-badge" :class="scope.row.blockchain.status" @click="viewBlockchainDetail(scope.row)">
                      <span class="blockchain-icon">🔗</span>
                      <span class="blockchain-text">{{ scope.row.blockchain.status === 'verified' ? '已存证' : '待存证' }}</span>
                    </div>
                    <div class="blockchain-hash" v-if="scope.row.blockchain.hash">
                      {{ scope.row.blockchain.hash.slice(0, 10) }}...
                    </div>
                    <div class="blockchain-time" v-if="scope.row.blockchain.timestamp">
                      {{ scope.row.blockchain.timestamp }}
                    </div>
                  </div>
                  <div class="blockchain-cell pending" v-else>
                    <el-button size="small" type="primary" link @click="uploadToBlockchain(scope.row)">
                      <span class="upload-icon">📤</span> 上链存证
                    </el-button>
                  </div>
                </template>
              </el-table-column>
              <el-table-column label="操作" width="180" fixed="right">
                <template #default="scope">
                  <div class="action-buttons">
                    <el-button size="small" type="primary" link @click="viewRecord(scope.row)">查看</el-button>
                    <el-button size="small" type="warning" link @click="reviewRecord(scope.row)" v-if="scope.row.status === 'pending'">审核</el-button>
                    <el-button size="small" type="danger" link @click="reportAnomaly(scope.row)" v-if="scope.row.status === 'reviewing'">上报异常</el-button>
                    <el-button size="small" type="success" link @click="traceRecord(scope.row)" v-if="scope.row.status === 'anomaly'">追溯</el-button>
                    <el-button size="small" link @click="editRecord(scope.row)" v-if="scope.row.editable">编辑</el-button>
                  </div>
                </template>
              </el-table-column>
            </el-table>

            <div class="table-footer">
              <div class="footer-stats">
                <span>共 {{ totalRecords }} 条</span>
                <span class="stat-divider">|</span>
                <span>规范率: <span class="value success">{{ complianceRate }}%</span></span>
                <span class="stat-divider">|</span>
                <span>异常: <span class="value danger">{{ anomalyCount }}</span></span>
              </div>
              <el-pagination
                v-model:current-page="currentPage"
                v-model:page-size="pageSize"
                :page-sizes="[10, 20, 50, 100]"
                :total="totalRecords"
                layout="total, sizes, prev, pager, next"
              />
            </div>
          </div>
        </div>
      </div>

      <div class="right-section">
        <div class="tech-card chart-card">
          <div class="card-header">
            <h3>📊 操作类型占比</h3>
            <div class="card-actions">
              <el-radio-group v-model="chartView" size="small">
                <el-radio-button label="pie">环形图</el-radio-button>
                <el-radio-button label="trend">趋势图</el-radio-button>
              </el-radio-group>
            </div>
          </div>
          <div class="card-body">
            <div ref="operationChartRef" class="operation-chart"></div>
            <div class="chart-drill-down" v-if="selectedChartType">
              <div class="drill-header">
                <span class="drill-title">{{ selectedChartType }}操作详情</span>
                <el-button size="small" link @click="selectedChartType = ''">返回</el-button>
              </div>
              <div class="drill-content">
                <div class="drill-stat">
                  <span class="label">本月次数:</span>
                  <span class="value">{{ drillData.count }}</span>
                </div>
                <div class="drill-stat">
                  <span class="label">规范率:</span>
                  <span class="value success">{{ drillData.compliance }}%</span>
                </div>
                <div class="drill-stat">
                  <span class="label">异常数:</span>
                  <span class="value danger">{{ drillData.anomaly }}</span>
                </div>
              </div>
            </div>
          </div>
        </div>

        <div class="tech-card source-chart-card">
          <div class="card-header">
            <h3>📡 数据来源分析</h3>
            <div class="card-actions">
              <el-select v-model="sourcePeriod" size="small" style="width: 100px;">
                <el-option label="今日" value="today" />
                <el-option label="本周" value="week" />
                <el-option label="本月" value="month" />
              </el-select>
            </div>
          </div>
          <div class="card-body">
            <div ref="sourceChartRef" class="source-chart"></div>
            <div class="source-legend">
              <div class="legend-item air">
                <span class="legend-icon">🛸</span>
                <span class="legend-label">空基感知</span>
                <span class="legend-value">{{ airSourceCount }}</span>
              </div>
              <div class="legend-item water">
                <span class="legend-icon">🚢</span>
                <span class="legend-label">水基感知</span>
                <span class="legend-value">{{ waterSourceCount }}</span>
              </div>
              <div class="legend-item shore">
                <span class="legend-icon">📹</span>
                <span class="legend-label">岸基感知</span>
                <span class="legend-value">{{ shoreSourceCount }}</span>
              </div>
              <div class="legend-item manual">
                <span class="legend-icon">👤</span>
                <span class="legend-label">人工录入</span>
                <span class="legend-value">{{ manualSourceCount }}</span>
              </div>
            </div>
          </div>
        </div>

        <div class="tech-card alert-link-card">
          <div class="card-header">
            <h3>🔗 预警联动中心</h3>
            <el-badge :value="linkAlertCount" type="danger" v-if="linkAlertCount > 0">
              <el-button size="small" type="warning" @click="goToAlertCenter">查看预警</el-button>
            </el-badge>
          </div>
          <div class="card-body">
            <div class="alert-link-list">
              <div v-for="alert in linkedAlerts" :key="alert.id" class="alert-link-item" :class="alert.level">
                <div class="alert-icon">{{ getAlertIcon(alert.level) }}</div>
                <div class="alert-content">
                  <div class="alert-title">{{ alert.title }}</div>
                  <div class="alert-source">来源: {{ alert.sourceRecord }}</div>
                </div>
                <div class="alert-status">
                  <el-tag :type="alert.status === 'pending' ? 'danger' : 'success'" size="small">
                    {{ alert.status === 'pending' ? '待处理' : '已处理' }}
                  </el-tag>
                </div>
                <el-button size="small" type="primary" link @click="handleAlert(alert)">处理</el-button>
              </div>
            </div>
            <div class="link-summary">
              <span>自动生成预警: {{ autoAlertCount }}条</span>
              <span class="link-divider">|</span>
              <span>已闭环: {{ closedAlertCount }}条</span>
            </div>
          </div>
        </div>

        <div class="tech-card sync-card">
          <div class="card-header">
            <h3>🔄 智能同步状态</h3>
            <el-button size="small" type="primary" @click="syncNow">立即同步</el-button>
          </div>
          <div class="card-body">
            <div class="sync-sources">
              <div class="sync-source-item" :class="{ active: syncStatus.feeding }">
                <div class="sync-icon">🐟</div>
                <div class="sync-info">
                  <div class="sync-name">智能投喂</div>
                  <div class="sync-status">{{ syncStatus.feeding ? '已连接' : '未连接' }}</div>
                </div>
                <div class="sync-count">{{ syncData.feeding }}条</div>
              </div>
              <div class="sync-source-item" :class="{ active: syncStatus.environment }">
                <div class="sync-icon">🌡️</div>
                <div class="sync-info">
                  <div class="sync-name">环境监测</div>
                  <div class="sync-status">{{ syncStatus.environment ? '已连接' : '未连接' }}</div>
                </div>
                <div class="sync-count">{{ syncData.environment }}条</div>
              </div>
              <div class="sync-source-item" :class="{ active: syncStatus.disease }">
                <div class="sync-icon">🏥</div>
                <div class="sync-info">
                  <div class="sync-name">病害预警</div>
                  <div class="sync-status">{{ syncStatus.disease ? '已连接' : '未连接' }}</div>
                </div>
                <div class="sync-count">{{ syncData.disease }}条</div>
              </div>
            </div>
            <div class="last-sync">
              上次同步: {{ lastSyncTime }}
            </div>
          </div>
        </div>
      </div>
    </div>

    <el-dialog v-model="showRecordDialog" :title="dialogType === 'view' ? '记录详情' : dialogType === 'review' ? '审核记录' : '编辑记录'" width="700px">
      <div class="record-detail" v-if="currentRecord">
        <div class="detail-section">
          <div class="section-title">基本信息</div>
          <div class="detail-grid">
            <div class="detail-item">
              <span class="label">日期时间:</span>
              <span class="value">{{ currentRecord.date }} {{ currentRecord.time }}</span>
            </div>
            <div class="detail-item">
              <span class="label">操作类型:</span>
              <el-tag :type="getTypeTag(currentRecord.type)" size="small">{{ currentRecord.typeLabel }}</el-tag>
            </div>
            <div class="detail-item">
              <span class="label">操作人:</span>
              <span class="value">{{ currentRecord.operator }} ({{ currentRecord.role }})</span>
            </div>
            <div class="detail-item">
              <span class="label">数据来源:</span>
              <span class="source-badge" :class="currentRecord.source">
                {{ getSourceIcon(currentRecord.source) }} {{ getSourceLabel(currentRecord.source) }}
              </span>
            </div>
          </div>
        </div>
        <div class="detail-section">
          <div class="section-title">操作详情</div>
          <div class="detail-content">{{ currentRecord.description }}</div>
        </div>
        <div class="detail-section">
          <div class="section-title">凭证信息</div>
          <div class="proof-gallery">
            <div v-for="(proof, index) in currentRecord.proofs" :key="index" class="proof-item">
              <div class="proof-preview" :class="proof.type">
                <span class="proof-icon">{{ getProofTypeIcon(proof.type) }}</span>
              </div>
              <div class="proof-info">
                <span class="proof-name">{{ proof.name }}</span>
                <span class="proof-time">{{ proof.time }}</span>
              </div>
            </div>
          </div>
        </div>
        <div class="detail-section" v-if="dialogType === 'review'">
          <div class="section-title">审核意见</div>
          <el-input v-model="reviewComment" type="textarea" :rows="3" placeholder="请输入审核意见..." />
          <div class="review-actions">
            <el-button type="success" @click="approveRecord">审核通过</el-button>
            <el-button type="danger" @click="rejectRecord">审核不通过</el-button>
          </div>
        </div>
      </div>
    </el-dialog>

    <el-dialog v-model="showSettingsDialog" title="记录设置" width="500px">
      <div class="settings-form">
        <div class="setting-item">
          <div class="setting-label">自动保存间隔</div>
          <el-select v-model="settings.autoSaveInterval" style="width: 200px;">
            <el-option label="5分钟" value="5" />
            <el-option label="10分钟" value="10" />
            <el-option label="15分钟" value="15" />
          </el-select>
        </div>
        <div class="setting-item">
          <div class="setting-label">必填项验证</div>
          <el-switch v-model="settings.requiredValidation" active-text="启用" inactive-text="禁用" />
        </div>
        <div class="setting-item">
          <div class="setting-label">照片水印</div>
          <el-switch v-model="settings.photoWatermark" active-text="启用" inactive-text="禁用" />
        </div>
        <div class="setting-item">
          <div class="setting-label">操作审核级别</div>
          <el-select v-model="settings.reviewLevel" style="width: 200px;">
            <el-option label="无需审核" value="none" />
            <el-option label="关键操作审核" value="critical" />
            <el-option label="全部审核" value="all" />
          </el-select>
        </div>
        <div class="setting-item">
          <div class="setting-label">智能预警联动</div>
          <el-switch v-model="settings.alertLinkage" active-text="启用" inactive-text="禁用" />
        </div>
        <div class="setting-item">
          <div class="setting-label">自动同步精准养殖</div>
          <el-switch v-model="settings.autoSync" active-text="启用" inactive-text="禁用" />
        </div>
      </div>
      <template #footer>
        <el-button @click="showSettingsDialog = false">取消</el-button>
        <el-button type="primary" @click="saveSettings">保存设置</el-button>
      </template>
    </el-dialog>

    <el-dialog v-model="showDrillDialog" :title="drillTitle" width="800px">
      <div class="drill-content">
        <div class="drill-stats" v-if="drillType === 'compliance'">
          <div class="drill-stat-card">
            <div class="stat-value">{{ drillData.total }}</div>
            <div class="stat-label">总记录数</div>
          </div>
          <div class="drill-stat-card success">
            <div class="stat-value">{{ drillData.compliant }}</div>
            <div class="stat-label">规范操作</div>
          </div>
          <div class="drill-stat-card danger">
            <div class="stat-value">{{ drillData.nonCompliant }}</div>
            <div class="stat-label">不规范操作</div>
          </div>
        </div>
        <el-table :data="drillRecords" style="width: 100%" max-height="400">
          <el-table-column prop="date" label="日期" width="120" />
          <el-table-column prop="type" label="类型" width="100" />
          <el-table-column prop="operator" label="操作人" width="100" />
          <el-table-column prop="description" label="描述" />
          <el-table-column prop="status" label="状态" width="100">
            <template #default="scope">
              <el-tag :type="scope.row.isCompliant ? 'success' : 'danger'" size="small">
                {{ scope.row.isCompliant ? '规范' : '不规范' }}
              </el-tag>
            </template>
          </el-table-column>
        </el-table>
      </div>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted, onUnmounted, nextTick, watch } from 'vue'
import { 
  Plus, Download, Link, Setting, Refresh, Search
} from '@element-plus/icons-vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import * as echarts from 'echarts'

const loading = ref(false)
const showRecordDialog = ref(false)
const showSettingsDialog = ref(false)
const showDrillDialog = ref(false)
const dialogType = ref('view')
const currentRecord = ref(null)
const reviewComment = ref('')
const searchQuery = ref('')
const recordType = ref('all')
const showAnomalyOnly = ref(false)
const selectedRecords = ref([])
const currentPage = ref(1)
const pageSize = ref(20)
const heatmapType = ref('frequency')
const heatmapDate = ref(new Date())
const chartView = ref('pie')
const sourcePeriod = ref('week')
const selectedChartType = ref('')
const drillType = ref('')
const drillTitle = ref('')

const operationChartRef = ref(null)
const sourceChartRef = ref(null)
let operationChart = null
let sourceChart = null

const recordCount = ref(1842)
const recordTrend = ref(28)
const complianceRate = ref(96.8)
const complianceTrend = ref(1.5)
const proofRate = ref(85.3)
const photoProofCount = ref(856)
const videoProofCount = ref(234)
const sensorProofCount = ref(189)
const alertCount = ref(3)
const closedRate = ref(92.5)
const closedTrend = ref(3.2)
const syncCount = ref(156)
const totalRecords = ref(1842)
const anomalyCount = ref(12)
const airSourceCount = ref(245)
const waterSourceCount = ref(189)
const shoreSourceCount = ref(312)
const manualSourceCount = ref(1096)
const linkAlertCount = ref(5)
const autoAlertCount = ref(8)
const closedAlertCount = ref(6)
const lastSyncTime = ref('2025-02-24 11:30:00')

const settings = reactive({
  autoSaveInterval: '10',
  requiredValidation: true,
  photoWatermark: true,
  reviewLevel: 'critical',
  alertLinkage: true,
  autoSync: true
})

const syncStatus = reactive({
  feeding: true,
  environment: true,
  disease: true
})

const syncData = reactive({
  feeding: 45,
  environment: 38,
  disease: 12
})

const drillData = reactive({
  count: 0,
  compliance: 0,
  anomaly: 0,
  total: 0,
  compliant: 0,
  nonCompliant: 0
})

const drillRecords = ref([])

const heatmapZones = reactive([
  { name: 'A区', count: 156, level: 'high', source: { air: true, water: true, shore: true } },
  { name: 'B区', count: 89, level: 'medium', source: { air: false, water: true, shore: true } },
  { name: 'C区', count: 45, level: 'low', source: { air: false, water: false, shore: true } },
  { name: 'D区', count: 234, level: 'critical', source: { air: true, water: true, shore: true } },
  { name: 'E区', count: 67, level: 'medium', source: { air: true, water: false, shore: true } },
  { name: 'F区', count: 123, level: 'high', source: { air: true, water: true, shore: false } }
])

const records = reactive([
  { id: 1, date: '2025-02-24', time: '08:30', type: 'feeding', typeLabel: '投喂', title: '智能投喂', description: 'A区大黄鱼投喂，AI推荐量15kg，实际投喂14.8kg', operator: '张三', role: '养殖员', source: 'air', proofStatus: 'complete', proofTypes: ['photo', 'sensor'], status: 'completed', editable: false, proofs: [{ type: 'photo', name: '投喂照片.jpg', time: '08:32' }, { type: 'sensor', name: '投喂数据.json', time: '08:30' }], blockchain: { status: 'verified', hash: '0x89a4b6e3f7c2d1a0e4f8c9b6a5d3e2f1c7b8a9d6', timestamp: '2025-02-24 08:35', height: 1865200, txId: 'tx_feed_001' } },
  { id: 2, date: '2025-02-24', time: '09:15', type: 'inspection', typeLabel: '检测', title: '水质检测', description: 'B区水质检测：pH 7.2，溶氧8.5mg/L，氨氮0.2mg/L', operator: '李四', role: '技术员', source: 'water', proofStatus: 'complete', proofTypes: ['sensor'], status: 'completed', editable: false, proofs: [{ type: 'sensor', name: '水质数据.json', time: '09:15' }], blockchain: { status: 'verified', hash: '0x78b3a5d2e6b1c0f9d3e7a8c5b4f2e1d0c9a6b8e5', timestamp: '2025-02-24 09:18', height: 1865201, txId: 'tx_insp_001' } },
  { id: 3, date: '2025-02-24', time: '10:30', type: 'water', typeLabel: '换水', title: '定期换水', description: 'C区更换30%水体，添加益生菌', operator: '王五', role: '养殖员', source: 'manual', proofStatus: 'pending', proofTypes: [], status: 'reviewing', editable: true, proofs: [], blockchain: { status: 'pending', hash: null, timestamp: null } },
  { id: 4, date: '2025-02-24', time: '11:00', type: 'medication', typeLabel: '用药', title: '病害预防', description: 'D区添加预防性药物，用量严格按照AI建议', operator: '赵六', role: '技术员', source: 'shore', proofStatus: 'complete', proofTypes: ['video', 'photo'], status: 'pending', editable: true, proofs: [{ type: 'video', name: '用药视频.mp4', time: '11:05' }], blockchain: { status: 'verified', hash: '0x56d1a3c0e4b9a8f7d1e5c6b3a2f0e9d8c7b4a6e5', timestamp: '2025-02-24 11:08', height: 1865202, txId: 'tx_medi_001' } },
  { id: 5, date: '2025-02-23', time: '14:20', type: 'fishing', typeLabel: '捕捞', title: '样品捕捞', description: 'E区抽取样品检测生长情况，平均体重250g', operator: '李四', role: '技术员', source: 'manual', proofStatus: 'missing', proofTypes: [], status: 'anomaly', editable: true, proofs: [], blockchain: null },
  { id: 6, date: '2025-02-23', time: '16:45', type: 'feeding', typeLabel: '投喂', title: '营养补充', description: 'F区添加维生素补充剂', operator: '张三', role: '养殖员', source: 'air', proofStatus: 'complete', proofTypes: ['photo'], status: 'traced', editable: false, proofs: [{ type: 'photo', name: '补充剂照片.jpg', time: '16:47' }], blockchain: { status: 'verified', hash: '0x45c0b2d9f3a8b7e6c0d4b5a2f1e0d9c8b7a4f6e5', timestamp: '2025-02-23 16:50', height: 1864800, txId: 'tx_feed_002' } }
])

const linkedAlerts = reactive([
  { id: 1, title: '投喂量异常', sourceRecord: 'A区投喂记录#1245', level: 'high', status: 'pending' },
  { id: 2, title: '水质参数超标', sourceRecord: 'B区检测记录#1246', level: 'medium', status: 'pending' },
  { id: 3, title: '凭证缺失提醒', sourceRecord: 'C区换水记录#1247', level: 'low', status: 'completed' }
])

const filteredRecords = computed(() => {
  let result = records
  if (searchQuery.value) {
    const query = searchQuery.value.toLowerCase()
    result = result.filter(r => r.title.toLowerCase().includes(query) || r.description.toLowerCase().includes(query) || r.operator.toLowerCase().includes(query))
  }
  if (recordType.value !== 'all') {
    result = result.filter(r => r.type === recordType.value)
  }
  if (showAnomalyOnly.value) {
    result = result.filter(r => r.status === 'anomaly' || r.proofStatus === 'missing')
  }
  return result
})

const getHeatmapColor = (level) => {
  const colors = { low: 'rgba(0, 255, 136, 0.4)', medium: 'rgba(0, 168, 232, 0.5)', high: 'rgba(255, 170, 0, 0.6)', critical: 'rgba(255, 77, 79, 0.7)' }
  return colors[level] || colors.low
}

const getTypeTag = (type) => {
  const tags = { feeding: 'success', water: 'primary', medication: 'warning', inspection: 'info', fishing: 'danger' }
  return tags[type] || 'info'
}

const getSourceIcon = (source) => {
  const icons = { air: '🛸', water: '🚢', shore: '📹', manual: '👤' }
  return icons[source] || '👤'
}

const getSourceLabel = (source) => {
  const labels = { air: '空基感知', water: '水基感知', shore: '岸基感知', manual: '人工录入' }
  return labels[source] || '人工录入'
}

const getProofStatusText = (status) => {
  const texts = { complete: '完备', pending: '待上传', missing: '缺失' }
  return texts[status] || '未知'
}

const getProofTypeIcon = (type) => {
  const icons = { photo: '📷', video: '🎬', sensor: '📡' }
  return icons[type] || '📄'
}

const getStatusText = (status) => {
  const texts = { pending: '待审核', reviewing: '审核中', anomaly: '异常', traced: '已追溯', completed: '已完成' }
  return texts[status] || '未知'
}

const getAlertIcon = (level) => {
  const icons = { high: '🔴', medium: '🟡', low: '🟢' }
  return icons[level] || '⚪'
}

const initOperationChart = () => {
  if (!operationChartRef.value) return
  if (operationChart) operationChart.dispose()
  operationChart = echarts.init(operationChartRef.value)
  
  if (chartView.value === 'pie') {
    const option = {
      backgroundColor: 'transparent',
      tooltip: { trigger: 'item', formatter: '{b}: {c}次 ({d}%)' },
      legend: { show: false },
      series: [{
        name: '操作类型',
        type: 'pie',
        radius: ['45%', '75%'],
        center: ['50%', '50%'],
        avoidLabelOverlap: false,
        itemStyle: { borderRadius: 6, borderColor: 'rgba(0,30,60,0.8)', borderWidth: 2 },
        label: { show: true, position: 'outside', color: '#a0d0ff', fontSize: 11, formatter: '{b}\n{d}%' },
        labelLine: { show: true, lineStyle: { color: 'rgba(0,150,255,0.4)' } },
        data: [
          { value: 456, name: '投喂', itemStyle: { color: '#00ff88' } },
          { value: 234, name: '换水', itemStyle: { color: '#409eff' } },
          { value: 123, name: '用药', itemStyle: { color: '#e6a23c' } },
          { value: 345, name: '检测', itemStyle: { color: '#909399' } },
          { value: 189, name: '捕捞', itemStyle: { color: '#f56c6c' } }
        ],
        emphasis: { itemStyle: { shadowBlur: 20, shadowColor: 'rgba(0,255,255,0.3)' } }
      }]
    }
    operationChart.setOption(option)
  } else {
    const option = {
      backgroundColor: 'transparent',
      tooltip: { trigger: 'axis' },
      legend: { data: ['投喂', '换水', '用药', '检测', '捕捞'], textStyle: { color: '#a0d0ff' }, top: 0 },
      grid: { left: '3%', right: '4%', bottom: '3%', top: '15%', containLabel: true },
      xAxis: { type: 'category', data: ['周一', '周二', '周三', '周四', '周五', '周六', '周日'], axisLine: { lineStyle: { color: '#304056' } }, axisLabel: { color: '#a0d0ff' } },
      yAxis: { type: 'value', axisLine: { lineStyle: { color: '#304056' } }, axisLabel: { color: '#a0d0ff' }, splitLine: { lineStyle: { color: '#304056' } } },
      series: [
        { name: '投喂', type: 'line', data: [65, 68, 70, 72, 68, 75, 68], smooth: true, lineStyle: { color: '#00ff88' }, itemStyle: { color: '#00ff88' } },
        { name: '换水', type: 'line', data: [32, 35, 30, 38, 33, 35, 31], smooth: true, lineStyle: { color: '#409eff' }, itemStyle: { color: '#409eff' } },
        { name: '用药', type: 'line', data: [15, 18, 20, 17, 19, 16, 18], smooth: true, lineStyle: { color: '#e6a23c' }, itemStyle: { color: '#e6a23c' } },
        { name: '检测', type: 'line', data: [48, 52, 50, 55, 49, 53, 38], smooth: true, lineStyle: { color: '#909399' }, itemStyle: { color: '#909399' } },
        { name: '捕捞', type: 'line', data: [25, 28, 30, 27, 29, 26, 24], smooth: true, lineStyle: { color: '#f56c6c' }, itemStyle: { color: '#f56c6c' } }
      ]
    }
    operationChart.setOption(option)
  }
  
  operationChart.on('click', (params) => {
    if (params.name) {
      selectedChartType.value = params.name
      drillData.count = params.value
      drillData.compliance = 95 + Math.random() * 5
      drillData.anomaly = Math.floor(Math.random() * 5)
    }
  })
}

const initSourceChart = () => {
  if (!sourceChartRef.value) return
  if (sourceChart) sourceChart.dispose()
  sourceChart = echarts.init(sourceChartRef.value)
  
  const option = {
    backgroundColor: 'transparent',
    tooltip: { trigger: 'axis', axisPointer: { type: 'shadow' } },
    grid: { left: '3%', right: '4%', bottom: '3%', top: '10%', containLabel: true },
    xAxis: { type: 'category', data: ['空基', '水基', '岸基', '人工'], axisLine: { lineStyle: { color: '#304056' } }, axisLabel: { color: '#a0d0ff' } },
    yAxis: { type: 'value', axisLine: { lineStyle: { color: '#304056' } }, axisLabel: { color: '#a0d0ff' }, splitLine: { lineStyle: { color: '#304056' } } },
    series: [{
      type: 'bar',
      data: [
        { value: 245, itemStyle: { color: { type: 'linear', x: 0, y: 0, x2: 0, y2: 1, colorStops: [{ offset: 0, color: '#00ffff' }, { offset: 1, color: 'rgba(0,255,255,0.3)' }] }, borderRadius: [6, 6, 0, 0] } },
        { value: 189, itemStyle: { color: { type: 'linear', x: 0, y: 0, x2: 0, y2: 1, colorStops: [{ offset: 0, color: '#409eff' }, { offset: 1, color: 'rgba(64,158,255,0.3)' }] }, borderRadius: [6, 6, 0, 0] } },
        { value: 312, itemStyle: { color: { type: 'linear', x: 0, y: 0, x2: 0, y2: 1, colorStops: [{ offset: 0, color: '#67c23a' }, { offset: 1, color: 'rgba(103,194,58,0.3)' }] }, borderRadius: [6, 6, 0, 0] } },
        { value: 1096, itemStyle: { color: { type: 'linear', x: 0, y: 0, x2: 0, y2: 1, colorStops: [{ offset: 0, color: '#e6a23c' }, { offset: 1, color: 'rgba(230,162,60,0.3)' }] }, borderRadius: [6, 6, 0, 0] } }
      ],
      barWidth: '50%'
    }]
  }
  sourceChart.setOption(option)
}

const handleSelectionChange = (selection) => {
  selectedRecords.value = selection
}

const filterRecords = () => {}

const filterByZone = (zone) => {
  ElMessage.info(`筛选${zone.name}操作记录`)
}

const drillDown = (type) => {
  drillType.value = type
  showDrillDialog.value = true
  
  if (type === 'compliance') {
    drillTitle.value = '规范操作分析'
    drillData.total = 1842
    drillData.compliant = 1783
    drillData.nonCompliant = 59
    drillRecords.value = records.filter(r => !r.isCompliant || r.status === 'anomaly')
  } else if (type === 'record') {
    drillTitle.value = '记录详情分析'
    drillRecords.value = records
  } else if (type === 'proof') {
    drillTitle.value = '凭证完备性分析'
    drillRecords.value = records.filter(r => r.proofStatus !== 'complete')
  } else if (type === 'alert') {
    drillTitle.value = '异常预警列表'
    drillRecords.value = records.filter(r => r.status === 'anomaly')
  }
}

const addRecord = () => {
  dialogType.value = 'add'
  currentRecord.value = null
  showRecordDialog.value = true
}

const viewRecord = (record) => {
  dialogType.value = 'view'
  currentRecord.value = record
  showRecordDialog.value = true
}

const editRecord = (record) => {
  dialogType.value = 'edit'
  currentRecord.value = record
  showRecordDialog.value = true
}

const reviewRecord = (record) => {
  dialogType.value = 'review'
  currentRecord.value = record
  showRecordDialog.value = true
}

const reportAnomaly = (record) => {
  ElMessageBox.confirm('确认上报该记录为异常？', '异常上报', { type: 'warning' }).then(() => {
    record.status = 'anomaly'
    linkedAlerts.push({ id: Date.now(), title: `${record.typeLabel}异常`, sourceRecord: `${record.title}`, level: 'high', status: 'pending' })
    ElMessage.success('异常已上报并联动预警中心')
  })
}

const traceRecord = (record) => {
  record.status = 'traced'
  ElMessage.success('追溯完成，已关联责任人')
}

const viewBlockchainDetail = (record) => {
  if (record.blockchain && record.blockchain.hash) {
    ElMessageBox.alert(`
      <div style="font-family: monospace; font-size: 12px;">
        <p><strong>区块哈希:</strong> ${record.blockchain.hash}</p>
        <p><strong>上链时间:</strong> ${record.blockchain.timestamp}</p>
        <p><strong>区块高度:</strong> ${record.blockchain.height}</p>
        <p><strong>交易ID:</strong> ${record.blockchain.txId}</p>
      </div>
    `, '区块链存证详情', { dangerouslyUseHTMLString: true, confirmButtonText: '验证存证' }).then(() => {
      ElMessage.success('区块链存证验证通过，数据真实有效')
    })
  }
}

const uploadToBlockchain = (record) => {
  ElMessage.info('正在上传至区块链...')
  setTimeout(() => {
    record.blockchain = {
      status: 'verified',
      hash: '0x' + Math.random().toString(16).slice(2, 18) + Math.random().toString(16).slice(2, 18),
      timestamp: new Date().toLocaleString(),
      height: 1865200 + Math.floor(Math.random() * 100),
      txId: 'tx_' + Date.now()
    }
    ElMessage.success('区块链存证成功，数据已上链')
  }, 1500)
}

const approveRecord = () => {
  if (currentRecord.value) {
    currentRecord.value.status = 'completed'
    ElMessage.success('审核通过')
    showRecordDialog.value = false
  }
}

const rejectRecord = () => {
  if (currentRecord.value) {
    currentRecord.value.status = 'anomaly'
    ElMessage.warning('审核不通过，已标记为异常')
    showRecordDialog.value = false
  }
}

const batchApprove = () => {
  ElMessageBox.confirm(`确认批量审核通过 ${selectedRecords.value.length} 条记录？`, '批量审核', { type: 'info' }).then(() => {
    selectedRecords.value.forEach(r => r.status = 'completed')
    ElMessage.success(`已批量审核通过 ${selectedRecords.value.length} 条记录`)
    selectedRecords.value = []
  })
}

const batchExportProof = () => {
  ElMessage.success(`正在导出 ${selectedRecords.value.length} 条记录的凭证...`)
}

const batchDelete = () => {
  ElMessageBox.confirm(`确认删除 ${selectedRecords.value.length} 条记录？`, '批量删除', { type: 'warning' }).then(() => {
    ElMessage.success(`已删除 ${selectedRecords.value.length} 条记录`)
    selectedRecords.value = []
  })
}

const batchExport = () => {
  ElMessage.success('正在导出报告...')
}

const syncFromSmart = () => {
  ElMessage.success('正在从智能投喂、环境监测同步数据...')
}

const syncNow = () => {
  ElMessage.success('同步完成')
  lastSyncTime.value = new Date().toLocaleString()
}

const updateHeatmap = () => {}

const viewSourceDetail = (record) => {
  ElMessage.info(`查看${getSourceLabel(record.source)}详情`)
}

const goToAlertCenter = () => {
  ElMessage.info('跳转到预警中心')
}

const handleAlert = (alert) => {
  alert.status = 'completed'
  ElMessage.success('预警已处理')
}

const saveSettings = () => {
  ElMessage.success('设置已保存')
  showSettingsDialog.value = false
}

const refreshData = () => {
  loading.value = true
  setTimeout(() => {
    loading.value = false
    ElMessage.success('数据已刷新')
  }, 1000)
}

watch(chartView, () => {
  nextTick(() => initOperationChart())
})

onMounted(() => {
  nextTick(() => {
    initOperationChart()
    initSourceChart()
  })
  window.addEventListener('resize', () => {
    operationChart?.resize()
    sourceChart?.resize()
  })
})

onUnmounted(() => {
  operationChart?.dispose()
  sourceChart?.dispose()
  window.removeEventListener('resize', () => {})
})
</script>

<style scoped>
.breeding-record-page {
  background: transparent;
}

.stats-grid {
  display: grid;
  grid-template-columns: repeat(6, 1fr);
  gap: 15px;
  margin-bottom: 20px;
}

.stat-item {
  background: rgba(10, 30, 60, 0.6);
  border: 1px solid rgba(0, 150, 255, 0.2);
  border-radius: 12px;
  padding: 20px;
  cursor: pointer;
  transition: all 0.3s;
  position: relative;
  overflow: hidden;
}

.stat-item:hover {
  transform: translateY(-3px);
  border-color: rgba(0, 200, 255, 0.4);
  box-shadow: 0 8px 25px rgba(0, 100, 200, 0.2);
}

.stat-item::before {
  content: '';
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  height: 3px;
}

.record-stat::before { background: linear-gradient(90deg, #00ff88, transparent); }
.compliance-stat::before { background: linear-gradient(90deg, #409eff, transparent); }
.proof-stat::before { background: linear-gradient(90deg, #e6a23c, transparent); }
.alert-stat::before { background: linear-gradient(90deg, #f56c6c, transparent); }
.alert-stat.warning { background: rgba(255, 77, 79, 0.1); }
.closed-stat::before { background: linear-gradient(90deg, #67c23a, transparent); }
.sync-stat::before { background: linear-gradient(90deg, #00ffff, transparent); }

.stat-icon {
  font-size: 28px;
  margin-bottom: 10px;
}

.stat-value {
  font-size: 28px;
  font-weight: 700;
  color: #00ffff;
  margin-bottom: 5px;
}

.stat-label {
  font-size: 14px;
  color: rgba(160, 208, 255, 0.8);
  margin-bottom: 8px;
}

.stat-trend {
  font-size: 12px;
  font-weight: 600;
}

.stat-trend.positive { color: #00ff88; }
.stat-trend.negative { color: #f56c6c; }
.stat-trend.neutral { color: #a0d0ff; }

.stat-drill {
  font-size: 11px;
  color: rgba(160, 208, 255, 0.6);
  margin-top: 8px;
  padding-top: 8px;
  border-top: 1px solid rgba(0, 150, 255, 0.1);
}

.stat-proof-detail {
  display: flex;
  flex-wrap: wrap;
  gap: 5px;
  margin-top: 8px;
}

.proof-type {
  font-size: 10px;
  padding: 2px 6px;
  border-radius: 4px;
}

.proof-type.photo { background: rgba(0, 255, 136, 0.2); color: #00ff88; }
.proof-type.video { background: rgba(64, 158, 255, 0.2); color: #409eff; }
.proof-type.sensor { background: rgba(230, 162, 60, 0.2); color: #e6a23c; }

.stat-sync-detail {
  font-size: 11px;
  color: rgba(160, 208, 255, 0.6);
  margin-top: 5px;
}

.main-content-grid {
  display: grid;
  grid-template-columns: 1fr 380px;
  gap: 20px;
  flex: 1;
  min-height: 0;
}

.left-section, .right-section {
  display: flex;
  flex-direction: column;
  gap: 20px;
}

.heatmap-card .card-body {
  padding: 15px;
}

.heatmap-container {
  background: rgba(0, 20, 40, 0.5);
  border-radius: 12px;
  padding: 15px;
}

.heatmap-legend {
  display: flex;
  align-items: center;
  gap: 15px;
  margin-bottom: 15px;
  padding-bottom: 15px;
  border-bottom: 1px solid rgba(0, 150, 255, 0.2);
}

.legend-label {
  font-size: 12px;
  color: #a0d0ff;
}

.legend-scale {
  display: flex;
  align-items: center;
  gap: 8px;
}

.scale-item {
  font-size: 11px;
  color: rgba(160, 208, 255, 0.7);
}

.scale-gradient {
  width: 80px;
  height: 8px;
  background: linear-gradient(90deg, #00ff88, #409eff, #e6a23c, #f56c6c);
  border-radius: 4px;
}

.legend-colors {
  display: flex;
  gap: 5px;
}

.color-item {
  width: 16px;
  height: 16px;
  border-radius: 4px;
}

.color-item.green { background: rgba(0, 255, 136, 0.6); }
.color-item.blue { background: rgba(64, 158, 255, 0.6); }
.color-item.yellow { background: rgba(230, 162, 60, 0.6); }
.color-item.red { background: rgba(245, 108, 108, 0.6); }

.heatmap-grid {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 10px;
}

.heatmap-zone {
  padding: 15px;
  border-radius: 8px;
  cursor: pointer;
  transition: all 0.3s;
  text-align: center;
}

.heatmap-zone:hover {
  transform: scale(1.05);
  box-shadow: 0 4px 15px rgba(0, 100, 200, 0.3);
}

.zone-name {
  font-size: 14px;
  font-weight: 600;
  color: #e0f7ff;
  margin-bottom: 5px;
}

.zone-count {
  font-size: 18px;
  font-weight: 700;
  color: #fff;
}

.zone-source {
  display: flex;
  justify-content: center;
  gap: 5px;
  margin-top: 8px;
}

.source-tag {
  font-size: 12px;
}

.batch-actions {
  display: flex;
  align-items: center;
  gap: 15px;
  padding: 12px 15px;
  background: rgba(0, 100, 200, 0.15);
  border-radius: 8px;
  margin-bottom: 15px;
}

.selected-count {
  font-size: 14px;
  color: #00ffff;
  font-weight: 600;
}

.date-cell {
  text-align: center;
}

.date-day {
  font-size: 13px;
  color: #e0f7ff;
  font-weight: 600;
}

.date-time {
  font-size: 11px;
  color: rgba(160, 208, 255, 0.6);
}

.detail-cell {
  line-height: 1.5;
}

.detail-title {
  font-size: 14px;
  color: #e0f7ff;
  font-weight: 600;
  margin-bottom: 4px;
}

.detail-desc {
  font-size: 12px;
  color: rgba(160, 208, 255, 0.8);
  margin-bottom: 6px;
}

.detail-source {
  margin-top: 6px;
}

.source-badge {
  display: inline-flex;
  align-items: center;
  gap: 4px;
  padding: 2px 8px;
  border-radius: 4px;
  font-size: 11px;
  cursor: pointer;
  transition: all 0.2s;
}

.source-badge.air { background: rgba(0, 255, 255, 0.15); color: #00ffff; }
.source-badge.water { background: rgba(64, 158, 255, 0.15); color: #409eff; }
.source-badge.shore { background: rgba(103, 194, 58, 0.15); color: #67c23a; }
.source-badge.manual { background: rgba(230, 162, 60, 0.15); color: #e6a23c; }

.source-badge:hover {
  transform: scale(1.05);
}

.source-icon {
  font-size: 12px;
}

.operator-cell {
  text-align: center;
}

.operator-name {
  font-size: 13px;
  color: #e0f7ff;
  font-weight: 600;
}

.operator-role {
  font-size: 11px;
  color: rgba(160, 208, 255, 0.6);
}

.proof-cell {
  text-align: center;
}

.proof-status {
  font-size: 12px;
  padding: 3px 8px;
  border-radius: 4px;
  margin-bottom: 5px;
}

.proof-status.complete { background: rgba(0, 255, 136, 0.15); color: #00ff88; }
.proof-status.pending { background: rgba(230, 162, 60, 0.15); color: #e6a23c; }
.proof-status.missing { background: rgba(245, 108, 108, 0.15); color: #f56c6c; }

.proof-types {
  display: flex;
  justify-content: center;
  gap: 3px;
}

.proof-type-icon {
  font-size: 12px;
}

.proof-type-icon.photo { color: #00ff88; }
.proof-type-icon.video { color: #409eff; }
.proof-type-icon.sensor { color: #e6a23c; }

.status-flow {
  text-align: center;
}

.status-current {
  font-size: 12px;
  padding: 3px 8px;
  border-radius: 4px;
  margin-bottom: 5px;
}

.status-current.pending { background: rgba(230, 162, 60, 0.15); color: #e6a23c; }
.status-current.reviewing { background: rgba(64, 158, 255, 0.15); color: #409eff; }
.status-current.anomaly { background: rgba(245, 108, 108, 0.15); color: #f56c6c; }
.status-current.traced { background: rgba(103, 194, 58, 0.15); color: #67c23a; }
.status-current.completed { background: rgba(0, 255, 136, 0.15); color: #00ff88; }

.status-flow-indicator {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 2px;
  font-size: 9px;
  color: rgba(160, 208, 255, 0.5);
}

.flow-step.active {
  color: #00ffff;
  font-weight: 600;
}

.flow-arrow {
  font-size: 8px;
}

.blockchain-cell {
  text-align: center;
}

.blockchain-badge {
  display: inline-flex;
  align-items: center;
  gap: 4px;
  padding: 3px 8px;
  border-radius: 4px;
  cursor: pointer;
  transition: all 0.3s;
}

.blockchain-badge.verified {
  background: rgba(0, 255, 136, 0.15);
  color: #00ff88;
  border: 1px solid rgba(0, 255, 136, 0.3);
}

.blockchain-badge.pending {
  background: rgba(230, 162, 60, 0.15);
  color: #e6a23c;
  border: 1px solid rgba(230, 162, 60, 0.3);
}

.blockchain-badge:hover {
  transform: scale(1.05);
  box-shadow: 0 0 10px rgba(0, 255, 255, 0.3);
}

.blockchain-icon {
  font-size: 12px;
}

.blockchain-text {
  font-size: 11px;
}

.blockchain-hash {
  font-family: monospace;
  font-size: 9px;
  color: rgba(160, 208, 255, 0.6);
  margin-top: 3px;
}

.blockchain-time {
  font-size: 9px;
  color: rgba(160, 208, 255, 0.5);
  margin-top: 2px;
}

.blockchain-cell.pending {
  padding: 5px 0;
}

.upload-icon {
  font-size: 12px;
}

.action-buttons {
  display: flex;
  flex-wrap: wrap;
  gap: 5px;
}

.table-footer {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-top: 15px;
  padding-top: 15px;
  border-top: 1px solid rgba(0, 150, 255, 0.2);
}

.footer-stats {
  font-size: 13px;
  color: rgba(160, 208, 255, 0.8);
}

.stat-divider {
  margin: 0 10px;
  color: rgba(0, 150, 255, 0.3);
}

.value.success { color: #00ff88; font-weight: 600; }
.value.danger { color: #f56c6c; font-weight: 600; }

.operation-chart, .source-chart {
  height: 200px;
}

.chart-drill-down {
  margin-top: 15px;
  padding: 15px;
  background: rgba(0, 40, 80, 0.4);
  border-radius: 8px;
}

.drill-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 10px;
}

.drill-title {
  font-size: 14px;
  color: #00ffff;
  font-weight: 600;
}

.drill-content {
  display: flex;
  gap: 15px;
}

.drill-stat {
  font-size: 12px;
}

.drill-stat .label {
  color: rgba(160, 208, 255, 0.7);
}

.drill-stat .value {
  color: #e0f7ff;
  font-weight: 600;
  margin-left: 5px;
}

.drill-stat .value.success { color: #00ff88; }
.drill-stat .value.danger { color: #f56c6c; }

.source-legend {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 10px;
  margin-top: 15px;
}

.legend-item {
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 8px 12px;
  background: rgba(0, 30, 60, 0.4);
  border-radius: 6px;
}

.legend-icon {
  font-size: 16px;
}

.legend-label {
  font-size: 12px;
  color: rgba(160, 208, 255, 0.8);
  flex: 1;
}

.legend-value {
  font-size: 14px;
  color: #00ffff;
  font-weight: 600;
}

.alert-link-list {
  display: flex;
  flex-direction: column;
  gap: 10px;
  max-height: 200px;
  overflow-y: auto;
}

.alert-link-item {
  display: flex;
  align-items: center;
  gap: 10px;
  padding: 10px 12px;
  background: rgba(0, 30, 60, 0.4);
  border-radius: 8px;
  border-left: 3px solid;
}

.alert-link-item.high { border-left-color: #f56c6c; }
.alert-link-item.medium { border-left-color: #e6a23c; }
.alert-link-item.low { border-left-color: #67c23a; }

.alert-icon {
  font-size: 18px;
}

.alert-content {
  flex: 1;
}

.alert-title {
  font-size: 13px;
  color: #e0f7ff;
  font-weight: 600;
}

.alert-source {
  font-size: 11px;
  color: rgba(160, 208, 255, 0.6);
}

.link-summary {
  display: flex;
  justify-content: center;
  gap: 15px;
  margin-top: 15px;
  padding-top: 15px;
  border-top: 1px solid rgba(0, 150, 255, 0.2);
  font-size: 12px;
  color: rgba(160, 208, 255, 0.7);
}

.link-divider {
  color: rgba(0, 150, 255, 0.3);
}

.sync-sources {
  display: flex;
  flex-direction: column;
  gap: 10px;
}

.sync-source-item {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 12px;
  background: rgba(0, 30, 60, 0.4);
  border-radius: 8px;
  border: 1px solid rgba(0, 150, 255, 0.2);
  transition: all 0.3s;
}

.sync-source-item.active {
  border-color: rgba(0, 255, 136, 0.4);
  background: rgba(0, 255, 136, 0.05);
}

.sync-icon {
  font-size: 24px;
}

.sync-info {
  flex: 1;
}

.sync-name {
  font-size: 13px;
  color: #e0f7ff;
  font-weight: 600;
}

.sync-status {
  font-size: 11px;
  color: rgba(160, 208, 255, 0.6);
}

.sync-source-item.active .sync-status {
  color: #00ff88;
}

.sync-count {
  font-size: 16px;
  color: #00ffff;
  font-weight: 600;
}

.last-sync {
  text-align: center;
  font-size: 11px;
  color: rgba(160, 208, 255, 0.6);
  margin-top: 10px;
  padding-top: 10px;
  border-top: 1px solid rgba(0, 150, 255, 0.2);
}

.record-detail {
  max-height: 60vh;
  overflow-y: auto;
}

.detail-section {
  margin-bottom: 20px;
}

.section-title {
  font-size: 14px;
  color: #00ffff;
  font-weight: 600;
  margin-bottom: 12px;
  padding-bottom: 8px;
  border-bottom: 1px solid rgba(0, 150, 255, 0.2);
}

.detail-grid {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 15px;
}

.detail-item {
  display: flex;
  align-items: center;
  gap: 8px;
}

.detail-item .label {
  color: rgba(160, 208, 255, 0.7);
  font-size: 13px;
}

.detail-item .value {
  color: #e0f7ff;
  font-size: 13px;
}

.detail-content {
  font-size: 13px;
  color: #e0f7ff;
  line-height: 1.6;
  padding: 12px;
  background: rgba(0, 30, 60, 0.4);
  border-radius: 8px;
}

.proof-gallery {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 10px;
}

.proof-item {
  background: rgba(0, 30, 60, 0.4);
  border-radius: 8px;
  overflow: hidden;
}

.proof-preview {
  height: 80px;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 32px;
}

.proof-preview.photo { background: rgba(0, 255, 136, 0.1); }
.proof-preview.video { background: rgba(64, 158, 255, 0.1); }
.proof-preview.sensor { background: rgba(230, 162, 60, 0.1); }

.proof-info {
  padding: 8px;
  text-align: center;
}

.proof-name {
  font-size: 11px;
  color: #e0f7ff;
  display: block;
}

.proof-time {
  font-size: 10px;
  color: rgba(160, 208, 255, 0.6);
}

.review-actions {
  display: flex;
  gap: 10px;
  margin-top: 15px;
}

.settings-form {
  display: flex;
  flex-direction: column;
  gap: 20px;
}

.setting-item {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.setting-label {
  font-size: 14px;
  color: #e0f7ff;
}

.drill-stats {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 15px;
  margin-bottom: 20px;
}

.drill-stat-card {
  text-align: center;
  padding: 20px;
  background: rgba(0, 30, 60, 0.4);
  border-radius: 12px;
}

.drill-stat-card.success {
  background: rgba(0, 255, 136, 0.1);
  border: 1px solid rgba(0, 255, 136, 0.2);
}

.drill-stat-card.danger {
  background: rgba(245, 108, 108, 0.1);
  border: 1px solid rgba(245, 108, 108, 0.2);
}

.drill-stat-card .stat-value {
  font-size: 32px;
  font-weight: 700;
  color: #00ffff;
}

.drill-stat-card.success .stat-value { color: #00ff88; }
.drill-stat-card.danger .stat-value { color: #f56c6c; }

.drill-stat-card .stat-label {
  font-size: 14px;
  color: rgba(160, 208, 255, 0.8);
  margin-top: 8px;
}

@media (max-width: 1400px) {
  .stats-grid {
    grid-template-columns: repeat(3, 1fr);
  }
  
  .main-content-grid {
    grid-template-columns: 1fr;
  }
}

@media (max-width: 768px) {
  .stats-grid {
    grid-template-columns: repeat(2, 1fr);
  }
  
  .heatmap-grid {
    grid-template-columns: repeat(2, 1fr);
  }
}
</style>
