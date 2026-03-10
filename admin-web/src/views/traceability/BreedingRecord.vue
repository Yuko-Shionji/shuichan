<template>
  <div class="page-container breeding-record-page">
    <!-- 稍微放大的头部 -->
    <div class="page-header">
      <div class="header-content">
        <h1 class="page-title">养殖过程全流程记录</h1>
        <p class="page-subtitle">操作规范 · 数据准确 · 过程可追溯 · 闭环管理</p>
      </div>
      <div class="header-actions">
        <el-button size="default" type="primary" :icon="Plus" @click="addRecord">新增</el-button>
        <el-button size="default" type="success" :icon="Download" @click="batchExport">导出</el-button>
        <el-button size="default" type="warning" :icon="Link" @click="syncFromSmart">同步</el-button>
        <el-button size="default" type="info" :icon="Setting" @click="showSettingsDialog = true">设置</el-button>
        <el-button size="default" :icon="Refresh" @click="refreshData" :loading="loading">刷新</el-button>
      </div>
    </div>

    <!-- 放大的指标卡片 - 2行3列 -->
    <div class="stats-grid">
      <div class="stat-item record-stat" @click="drillDown('record')">
        <div class="stat-icon">📝</div>
        <div class="stat-content">
          <div class="stat-value">{{ recordCount }}</div>
          <div class="stat-label">操作记录</div>
        </div>
        <div class="stat-trend positive">+{{ recordTrend }}</div>
      </div>
      <div class="stat-item compliance-stat" @click="drillDown('compliance')">
        <div class="stat-icon">✅</div>
        <div class="stat-content">
          <div class="stat-value">{{ complianceRate }}%</div>
          <div class="stat-label">规范率</div>
        </div>
        <div class="stat-trend positive">+{{ complianceTrend }}%</div>
      </div>
      <div class="stat-item proof-stat" @click="drillDown('proof')">
        <div class="stat-icon">📸</div>
        <div class="stat-content">
          <div class="stat-value">{{ proofRate }}%</div>
          <div class="stat-label">凭证完备率</div>
        </div>
      </div>
      <div class="stat-item alert-stat" :class="{ warning: alertCount > 0 }" @click="drillDown('alert')">
        <div class="stat-icon">⚠️</div>
        <div class="stat-content">
          <div class="stat-value">{{ alertCount }}</div>
          <div class="stat-label">异常预警</div>
        </div>
        <div class="stat-trend negative" v-if="alertCount > 0">需处理</div>
      </div>
      <div class="stat-item closed-stat">
        <div class="stat-icon">🔄</div>
        <div class="stat-content">
          <div class="stat-value">{{ closedRate }}%</div>
          <div class="stat-label">闭环率</div>
        </div>
        <div class="stat-trend positive">+{{ closedTrend }}%</div>
      </div>
      <div class="stat-item sync-stat">
        <div class="stat-icon">🔗</div>
        <div class="stat-content">
          <div class="stat-value">{{ syncCount }}</div>
          <div class="stat-label">智能同步</div>
        </div>
      </div>
    </div>

    <!-- 三列布局：左:中:右 = 2:5:2，主要内容区域放大 -->
    <div class="three-col-layout">
      <!-- 左侧列 (2份) - 操作热力图 + 预警联动 -->
      <div class="col-left">
        <!-- 养殖操作热力图 -->
        <div class="tech-card heatmap-card">
          <div class="card-header">
            <h3>🗺️ 操作热力图</h3>
            <div class="card-actions">
              <el-select v-model="heatmapType" size="small" style="width: 90px;" @change="updateHeatmap">
                <el-option label="频率" value="frequency" />
                <el-option label="异常" value="anomaly" />
              </el-select>
            </div>
          </div>
          <div class="card-body">
            <div class="heatmap-grid">
              <div v-for="(zone, index) in heatmapZones" :key="index"
                class="heatmap-zone"
                :class="zone.level"
                :style="{ backgroundColor: getHeatmapColor(zone.level) }"
                @click="filterByZone(zone)">
                <div class="zone-name">{{ zone.name }}</div>
                <div class="zone-count">{{ zone.count }}</div>
                <div class="zone-source">
                  <span v-if="zone.source.air" class="source-tag">🛸</span>
                  <span v-if="zone.source.water" class="source-tag">🚢</span>
                  <span v-if="zone.source.shore" class="source-tag">📹</span>
                </div>
              </div>
            </div>
          </div>
        </div>

        <!-- 预警联动中心 -->
        <div class="tech-card alert-link-card">
          <div class="card-header">
            <h3>⚠️ 预警联动</h3>
            <el-badge :value="linkAlertCount" type="danger" v-if="linkAlertCount > 0">
              <el-button size="small" type="warning" @click="goToAlertCenter">查看</el-button>
            </el-badge>
          </div>
          <div class="card-body">
            <div class="alert-link-list">
              <div v-for="alert in linkedAlerts" :key="alert.id" class="alert-link-item" :class="alert.level">
                <div class="alert-icon">{{ getAlertIcon(alert.level) }}</div>
                <div class="alert-content">
                  <div class="alert-title">{{ alert.title }}</div>
                  <div class="alert-source">{{ alert.sourceRecord }}</div>
                </div>
                <el-tag :type="alert.status === 'pending' ? 'danger' : 'success'" size="small" effect="dark">
                  {{ alert.status === 'pending' ? '待处理' : '已处理' }}
                </el-tag>
              </div>
            </div>
          </div>
        </div>
      </div>

      <!-- 中间列 (5份) - 操作记录列表 (主要区域) -->
      <div class="col-center">
        <div class="tech-card record-list-card full-height">
          <div class="card-header">
            <h3>📋 操作记录列表</h3>
            <div class="card-actions">
              <el-checkbox v-model="showAnomalyOnly" size="small">仅异常</el-checkbox>
              <el-input v-model="searchQuery" placeholder="搜索..." size="small" style="width: 140px;" clearable>
                <template #prefix><el-icon><Search /></el-icon></template>
              </el-input>
              <el-select v-model="recordType" size="small" style="width: 90px;" @change="filterRecords">
                <el-option label="全部" value="all" />
                <el-option label="投喂" value="feeding" />
                <el-option label="换水" value="water" />
                <el-option label="用药" value="medication" />
              </el-select>
            </div>
          </div>
          <div class="card-body">
            <div class="batch-actions" v-if="selectedRecords && selectedRecords.length > 0">
              <span class="selected-count">已选 {{ selectedRecords.length }} 条</span>
              <el-button size="small" type="primary" @click="batchApprove">审核</el-button>
              <el-button size="small" type="success" @click="batchExportProof">导出凭证</el-button>
            </div>
            
            <el-table :data="filteredRecords" style="width: 100%" @selection-change="handleSelectionChange" v-loading="loading" :max-height="450">
              <el-table-column type="selection" width="40" />
              <el-table-column prop="date" label="日期" width="110">
                <template #default="scope">
                  <div class="date-cell">
                    <span class="date-day">{{ scope.row.date }}</span>
                    <span class="date-time">{{ scope.row.time }}</span>
                  </div>
                </template>
              </el-table-column>
              <el-table-column prop="type" label="类型" width="70">
                <template #default="scope">
                  <el-tag :type="getTypeTag(scope.row.type)" size="small" effect="dark">
                    {{ scope.row.typeLabel }}
                  </el-tag>
                </template>
              </el-table-column>
              <el-table-column prop="title" label="操作内容" min-width="200">
                <template #default="scope">
                  <div class="detail-cell">
                    <div class="detail-title">{{ scope.row.title }}</div>
                    <div class="detail-desc">{{ scope.row.description.substring(0, 35) }}...</div>
                    <div class="detail-source">
                      <span class="source-badge" :class="scope.row.source">
                        {{ getSourceIcon(scope.row.source) }} {{ getSourceLabel(scope.row.source) }}
                      </span>
                    </div>
                  </div>
                </template>
              </el-table-column>
              <el-table-column prop="operator" label="操作人" width="85">
                <template #default="scope">
                  <div class="operator-cell">
                    <div class="operator-name">{{ scope.row.operator }}</div>
                    <div class="operator-role">{{ scope.row.role }}</div>
                  </div>
                </template>
              </el-table-column>
              <el-table-column prop="status" label="状态" width="80">
                <template #default="scope">
                  <div class="status-badge" :class="scope.row.status">
                    {{ getStatusText(scope.row.status) }}
                  </div>
                </template>
              </el-table-column>
              <el-table-column prop="blockchain" label="存证" width="70">
                <template #default="scope">
                  <div v-if="scope.row.blockchain && scope.row.blockchain.status === 'verified'" class="blockchain-verified" title="已上链">🔗</div>
                  <div v-else class="blockchain-pending" title="待上链">⏳</div>
                </template>
              </el-table-column>
              <el-table-column label="操作" width="110" fixed="right">
                <template #default="scope">
                  <div class="action-buttons">
                    <el-button size="small" type="primary" link @click="viewRecord(scope.row)">查看</el-button>
                    <el-button size="small" type="warning" link @click="reviewRecord(scope.row)" v-if="scope.row.status === 'pending'">审核</el-button>
                    <el-button size="small" type="danger" link @click="reportAnomaly(scope.row)" v-if="scope.row.status === 'reviewing'">异常</el-button>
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
                layout="sizes, prev, pager, next"
                small
              />
            </div>
          </div>
        </div>
      </div>

      <!-- 右侧列 (2份) - 图表分析 + 数据来源 + 智能同步 -->
      <div class="col-right">
        <!-- 操作类型占比 -->
        <div class="tech-card chart-card">
          <div class="card-header">
            <h3>📊 操作占比</h3>
            <el-radio-group v-model="chartView" size="small">
              <el-radio-button label="pie">占比</el-radio-button>
              <el-radio-button label="trend">趋势</el-radio-button>
            </el-radio-group>
          </div>
          <div class="card-body">
            <div ref="operationChartRef" class="medium-chart"></div>
          </div>
        </div>

        <!-- 数据来源分析 -->
        <div class="tech-card source-chart-card">
          <div class="card-header">
            <h3>📡 数据来源</h3>
            <el-select v-model="sourcePeriod" size="small" style="width: 70px;">
              <el-option label="周" value="week" />
              <el-option label="月" value="month" />
            </el-select>
          </div>
          <div class="card-body">
            <div ref="sourceChartRef" class="medium-chart"></div>
            <div class="source-summary">
              <div class="source-item">
                <span class="source-icon air">🛸</span>
                <span class="source-count">{{ airSourceCount }}</span>
              </div>
              <div class="source-item">
                <span class="source-icon water">🚢</span>
                <span class="source-count">{{ waterSourceCount }}</span>
              </div>
              <div class="source-item">
                <span class="source-icon shore">📹</span>
                <span class="source-count">{{ shoreSourceCount }}</span>
              </div>
              <div class="source-item">
                <span class="source-icon manual">👤</span>
                <span class="source-count">{{ manualSourceCount }}</span>
              </div>
            </div>
          </div>
        </div>

        <!-- 智能同步状态 -->
        <div class="tech-card sync-card">
          <div class="card-header">
            <h3>🔄 同步状态</h3>
            <el-button size="small" type="primary" link @click="syncNow">同步</el-button>
          </div>
          <div class="card-body">
            <div class="sync-sources">
              <div class="sync-item" :class="{ active: syncStatus.feeding }">
                <span class="sync-label">🐟 投喂</span>
                <span class="sync-count">{{ syncData.feeding }}</span>
              </div>
              <div class="sync-item" :class="{ active: syncStatus.environment }">
                <span class="sync-label">🌡️ 环境</span>
                <span class="sync-count">{{ syncData.environment }}</span>
              </div>
              <div class="sync-item" :class="{ active: syncStatus.disease }">
                <span class="sync-label">🏥 病害</span>
                <span class="sync-count">{{ syncData.disease }}</span>
              </div>
            </div>
            <div class="last-sync">上次: {{ lastSyncTime }}</div>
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
  height: 100vh;
  display: flex;
  flex-direction: column;
  background: linear-gradient(135deg, #0a1628 0%, #1a2a4a 50%, #0d1f3c 100%);
  padding: 12px;
  color: #e0e6ed;
  overflow: hidden;
}

/* ===== 放大的头部 ===== */
.page-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 12px 16px;
  background: linear-gradient(135deg, rgba(26, 42, 74, 0.9) 0%, rgba(13, 31, 60, 0.95) 100%);
  border-radius: 10px;
  border: 1px solid rgba(64, 158, 255, 0.2);
  flex-shrink: 0;
  margin-bottom: 14px;
}

.header-content {
  display: flex;
  flex-direction: column;
  gap: 4px;
}

.page-title {
  font-size: 22px;
  font-weight: 700;
  color: #fff;
  margin: 0;
}

.page-subtitle {
  font-size: 12px;
  color: #8a9bb5;
  margin: 0;
}

.header-actions {
  display: flex;
  gap: 8px;
}

.header-actions :deep(.el-button) {
  padding: 8px 14px;
  height: 34px;
  font-size: 13px;
}

/* ===== 放大的指标卡片 ===== */
 /* ===== 放大的指标卡片 ===== */
.stats-grid {
  display: grid;
  grid-template-columns: repeat(6, 1fr);
  gap: 14px;
  flex-shrink: 0;
  margin-bottom: 14px;
}

.stat-item {
  position: relative;
  padding: 16px 14px;
  background: linear-gradient(135deg, rgba(26, 42, 74, 0.8) 0%, rgba(13, 31, 60, 0.9) 100%);
  border-radius: 10px;
  border: 1px solid rgba(64, 158, 255, 0.15);
  display: flex;
  align-items: center;
  gap: 14px;
  min-height: 80px;
  cursor: pointer;
  transition: all 0.2s;
}

.stat-item:hover {
  transform: translateY(-3px);
  border-color: rgba(0, 200, 255, 0.4);
  box-shadow: 0 6px 16px rgba(0, 100, 200, 0.2);
}

.stat-icon {
  font-size: 32px;
  width: 52px;
  height: 52px;
  display: flex;
  align-items: center;
  justify-content: center;
  background: rgba(64, 158, 255, 0.15);
  border-radius: 10px;
}

.stat-content {
  flex: 1;
}

.stat-value {
  font-size: 28px;
  font-weight: 700;
  color: #00ffff;
  line-height: 1.2;
  margin-bottom: 6px;
}

.stat-label {
  font-size: 13px;
  color: #8a9bb5;
}

.stat-trend {
  font-size: 13px;
  padding: 5px 10px;
  border-radius: 14px;
  white-space: nowrap;
}

.stat-trend.positive {
  background: rgba(103, 194, 58, 0.2);
  color: #67c23a;
}

.stat-trend.negative {
  background: rgba(245, 108, 108, 0.2);
  color: #f56c6c;
}

.record-stat { border-left: 5px solid #00ff88; }
.compliance-stat { border-left: 5px solid #409eff; }
.proof-stat { border-left: 5px solid #e6a23c; }
.alert-stat { border-left: 5px solid #606266; }
.alert-stat.warning { border-left: 5px solid #f56c6c; }
.closed-stat { border-left: 5px solid #67c23a; }
.sync-stat { border-left: 5px solid #00ffff; }

/* ===== 三列布局：左:中:右 = 2:5:2 ===== */
.three-col-layout {
  flex: 1;
  display: grid;
  grid-template-columns: 2fr 5fr 2fr;
  gap: 14px;
  min-height: 0;
  overflow: hidden;
}

/* 列通用样式 */
.col-left,
.col-center,
.col-right {
  min-width: 0;
  min-height: 0;
  overflow: hidden;
  display: flex;
  flex-direction: column;
  gap: 14px;
}

/* ===== 卡片通用样式 ===== */
.tech-card {
  background: linear-gradient(135deg, rgba(26, 42, 74, 0.8) 0%, rgba(13, 31, 60, 0.9) 100%);
  border-radius: 10px;
  border: 1px solid rgba(64, 158, 255, 0.15);
  overflow: hidden;
  display: flex;
  flex-direction: column;
}

.full-height {
  height: 100%;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 10px 14px;
  border-bottom: 1px solid rgba(64, 158, 255, 0.1);
  background: rgba(0, 0, 0, 0.2);
  flex-shrink: 0;
}

.card-header h3 {
  margin: 0;
  font-size: 14px;
  font-weight: 600;
  color: #fff;
  display: flex;
  align-items: center;
  gap: 6px;
}

.card-actions {
  display: flex;
  gap: 6px;
  align-items: center;
}

.card-body {
  padding: 12px;
  flex: 1;
  min-height: 0;
  overflow-y: auto;
}

/* ===== 左侧：操作热力图 ===== */
.heatmap-grid {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 8px;
}

.heatmap-zone {
  padding: 12px 8px;
  border-radius: 6px;
  text-align: center;
  cursor: pointer;
  transition: all 0.2s;
}

.heatmap-zone:hover {
  transform: scale(1.02);
  box-shadow: 0 4px 12px rgba(0, 100, 200, 0.3);
}

.zone-name {
  font-size: 13px;
  font-weight: 600;
  color: #e0f7ff;
  margin-bottom: 4px;
}

.zone-count {
  font-size: 18px;
  font-weight: 700;
  color: #fff;
  margin-bottom: 4px;
}

.zone-source {
  display: flex;
  justify-content: center;
  gap: 4px;
  margin-top: 4px;
}

.source-tag {
  font-size: 12px;
}

/* ===== 左侧：预警联动 ===== */
.alert-link-list {
  display: flex;
  flex-direction: column;
  gap: 8px;
  max-height: 220px;
  overflow-y: auto;
}

.alert-link-item {
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 10px;
  background: rgba(0, 30, 60, 0.4);
  border-radius: 6px;
  border-left: 3px solid;
}

.alert-link-item.high { border-left-color: #f56c6c; }
.alert-link-item.medium { border-left-color: #e6a23c; }
.alert-link-item.low { border-left-color: #67c23a; }

.alert-icon {
  font-size: 16px;
}

.alert-content {
  flex: 1;
  min-width: 0;
}

.alert-title {
  font-size: 12px;
  color: #e0f7ff;
  font-weight: 600;
  margin-bottom: 2px;
}

.alert-source {
  font-size: 10px;
  color: #8a9bb5;
}

/* ===== 中间：记录列表 ===== */
.date-cell {
  display: flex;
  flex-direction: column;
  line-height: 1.4;
}

.date-day {
  font-size: 12px;
  color: #e0f7ff;
  font-weight: 500;
}

.date-time {
  font-size: 10px;
  color: #8a9bb5;
}

.detail-cell {
  line-height: 1.4;
}

.detail-title {
  font-size: 13px;
  color: #e0f7ff;
  font-weight: 600;
  margin-bottom: 2px;
}

.detail-desc {
  font-size: 11px;
  color: #8a9bb5;
  margin-bottom: 4px;
}

.detail-source {
  margin-top: 4px;
}

.source-badge {
  display: inline-flex;
  align-items: center;
  gap: 4px;
  padding: 3px 8px;
  border-radius: 4px;
  font-size: 10px;
}

.source-badge.air { background: rgba(0, 255, 255, 0.15); color: #00ffff; }
.source-badge.water { background: rgba(64, 158, 255, 0.15); color: #409eff; }
.source-badge.shore { background: rgba(103, 194, 58, 0.15); color: #67c23a; }
.source-badge.manual { background: rgba(230, 162, 60, 0.15); color: #e6a23c; }

.operator-cell {
  display: flex;
  flex-direction: column;
}

.operator-name {
  font-size: 12px;
  color: #e0f7ff;
  font-weight: 500;
}

.operator-role {
  font-size: 10px;
  color: #8a9bb5;
}

.status-badge {
  font-size: 11px;
  padding: 4px 8px;
  border-radius: 4px;
  text-align: center;
  display: inline-block;
}

.status-badge.pending { background: rgba(230, 162, 60, 0.15); color: #e6a23c; }
.status-badge.reviewing { background: rgba(64, 158, 255, 0.15); color: #409eff; }
.status-badge.anomaly { background: rgba(245, 108, 108, 0.15); color: #f56c6c; }
.status-badge.completed { background: rgba(103, 194, 58, 0.15); color: #67c23a; }

.blockchain-verified {
  font-size: 20px;
  color: #00ff88;
  cursor: help;
  text-align: center;
}

.blockchain-pending {
  font-size: 20px;
  color: #909399;
  cursor: help;
  text-align: center;
}

.batch-actions {
  display: flex;
  align-items: center;
  gap: 10px;
  padding: 8px 12px;
  background: rgba(0, 100, 200, 0.15);
  border-radius: 6px;
  margin-bottom: 10px;
  font-size: 12px;
}

.selected-count {
  color: #00ffff;
  flex: 1;
  font-weight: 600;
}

.table-footer {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-top: 12px;
  padding-top: 12px;
  border-top: 1px solid rgba(64, 158, 255, 0.1);
  font-size: 12px;
}

.footer-stats {
  color: #8a9bb5;
}

.value.success { color: #00ff88; font-weight: 600; }
.value.danger { color: #f56c6c; font-weight: 600; }

.stat-divider {
  margin: 0 10px;
  color: rgba(64, 158, 255, 0.2);
}

/* ===== 右侧：图表 ===== */
.medium-chart {
  height: 140px;
  width: 100%;
}

.source-summary {
  display: flex;
  justify-content: space-around;
  margin-top: 12px;
  padding-top: 12px;
  border-top: 1px solid rgba(64, 158, 255, 0.1);
}

.source-item {
  display: flex;
  align-items: center;
  gap: 6px;
  font-size: 12px;
  color: #a0d0ff;
}

.source-icon {
  font-size: 14px;
}

.source-count {
  font-weight: 600;
  color: #00ffff;
}

/* ===== 右侧：同步状态 ===== */
.sync-sources {
  display: flex;
  flex-direction: column;
  gap: 10px;
}

.sync-item {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 8px 12px;
  background: rgba(0, 30, 60, 0.4);
  border-radius: 6px;
  font-size: 12px;
  color: #8a9bb5;
  transition: all 0.2s;
}

.sync-item.active {
  color: #e0f7ff;
  border-left: 3px solid #00ff88;
  background: rgba(0, 255, 136, 0.05);
}

.sync-label {
  display: flex;
  align-items: center;
  gap: 4px;
}

.sync-count {
  font-weight: 600;
  color: #00ffff;
}

.last-sync {
  text-align: center;
  font-size: 10px;
  color: #6b7a94;
  margin-top: 12px;
  padding-top: 8px;
  border-top: 1px solid rgba(64, 158, 255, 0.1);
}

/* ===== Element UI 覆盖样式 ===== */
:deep(.el-input__wrapper) {
  background: rgba(0, 0, 0, 0.3);
  border: 1px solid rgba(64, 158, 255, 0.2);
  box-shadow: none;
  padding: 0 6px;
}

:deep(.el-input__inner) {
  color: #fff;
  font-size: 12px;
  height: 28px;
}

:deep(.el-button--small) {
  font-size: 12px;
  padding: 6px 12px;
  height: 30px;
}

:deep(.el-tag) {
  font-size: 11px;
  padding: 0 6px;
  height: 22px;
  line-height: 22px;
}

:deep(.el-checkbox__label) {
  color: #8a9bb5;
  font-size: 12px;
}

:deep(.el-table) {
  --el-table-bg-color: transparent;
  --el-table-tr-bg-color: transparent;
  --el-table-header-bg-color: rgba(0, 20, 40, 0.6);
  --el-table-row-hover-bg-color: rgba(64, 158, 255, 0.1);
  --el-table-border-color: rgba(64, 158, 255, 0.1);
  --el-table-text-color: #e0f7ff;
  --el-table-header-text-color: #a0d0ff;
  font-size: 12px;
}

:deep(.el-table th),
:deep(.el-table tr) {
  background-color: transparent !important;
}

:deep(.el-pagination) {
  --el-pagination-text-color: #8a9bb5;
  --el-pagination-button-bg-color: transparent;
}

:deep(.el-pagination .btn-prev),
:deep(.el-pagination .btn-next),
:deep(.el-pagination .el-pager li) {
  background-color: transparent !important;
  color: #8a9bb5;
}

:deep(.el-pagination .el-pager li.is-active) {
  color: #00ffff;
  font-weight: 600;
}

/* ===== 滚动条样式 ===== */
::-webkit-scrollbar {
  width: 4px;
  height: 4px;
}

::-webkit-scrollbar-track {
  background: rgba(0, 0, 0, 0.2);
}

::-webkit-scrollbar-thumb {
  background: rgba(64, 158, 255, 0.4);
  border-radius: 4px;
}

::-webkit-scrollbar-thumb:hover {
  background: rgba(64, 158, 255, 0.6);
}

/* ===== 响应式 ===== */
@media (max-width: 1400px) {
  .stats-grid {
    grid-template-columns: repeat(3, 1fr);
  }
  
  .three-col-layout {
    grid-template-columns: 2fr 4.5fr 2fr;
  }
}

@media (max-width: 1200px) {
  .three-col-layout {
    grid-template-columns: 1fr;
    overflow-y: auto;
  }
  
  .col-left,
  .col-center,
  .col-right {
    height: auto;
    min-height: 350px;
  }
  
  .heatmap-grid {
    grid-template-columns: repeat(3, 1fr);
  }
}
</style>
