<template>
  <div class="page-container disease-warning-page">
    <div class="page-header">
      <div class="header-content">
        <h1 class="page-title">病害预警智能分析中心</h1>
        <p class="page-subtitle">空-水-岸协同感知 · 多源数据融合 · 智能预警闭环</p>
      </div>
      <div class="header-actions">
        <el-button type="primary" :icon="Refresh" @click="refreshData" :loading="loading">刷新数据</el-button>
        <el-button type="warning" :icon="Plus" @click="addAlert">新增预警</el-button>
        <el-button type="success" :icon="Download" @click="exportReport">导出报告</el-button>
        <el-button type="info" :icon="Setting" @click="showSettings = true">设置</el-button>
      </div>
    </div>

    <div class="stats-grid">
      <div class="stat-item source-stat air">
        <div class="stat-icon">🛸</div>
        <div class="stat-value">{{ airAlerts }}</div>
        <div class="stat-label">无人机识别</div>
        <div class="stat-source">空基感知</div>
      </div>
      <div class="stat-item source-stat water">
        <div class="stat-icon">🚢</div>
        <div class="stat-value">{{ waterAlerts }}</div>
        <div class="stat-label">无人船采样</div>
        <div class="stat-source">水基感知</div>
      </div>
      <div class="stat-item source-stat shore">
        <div class="stat-icon">📹</div>
        <div class="stat-value">{{ shoreAlerts }}</div>
        <div class="stat-label">摄像头监测</div>
        <div class="stat-source">岸基感知</div>
      </div>
      <div class="stat-item danger-stat">
        <div class="stat-icon">🚨</div>
        <div class="stat-value">{{ activeAlerts }}</div>
        <div class="stat-label">活跃预警</div>
        <div class="stat-trend negative">+{{ newAlertsToday }}</div>
      </div>
      <div class="stat-item success-stat">
        <div class="stat-icon">🏥</div>
        <div class="stat-value">{{ cureRate }}%</div>
        <div class="stat-label">治愈率</div>
        <div class="stat-trend positive">+{{ cureRateChange }}%</div>
      </div>
      <div class="stat-item">
        <div class="stat-icon">⚡</div>
        <div class="stat-value">{{ avgResponseTime }}h</div>
        <div class="stat-label">平均响应</div>
        <div class="stat-trend positive">优化{{ responseImprove }}%</div>
      </div>
    </div>

    <div class="main-content-grid">
      <div class="left-section">
        <div class="tech-card heatmap-card">
          <div class="card-header">
            <h3>🗺️ 病害分布热力图</h3>
            <div class="card-actions">
              <el-select v-model="heatmapFilter" size="small" @change="filterHeatmap">
                <el-option label="全部来源" value="all" />
                <el-option label="无人机识别" value="air" />
                <el-option label="无人船采样" value="water" />
                <el-option label="岸基监测" value="shore" />
              </el-select>
              <el-select v-model="riskFilter" size="small" @change="filterByRisk">
                <el-option label="全部风险" value="all" />
                <el-option label="严重风险" value="critical" />
                <el-option label="高风险" value="high" />
                <el-option label="中风险" value="medium" />
                <el-option label="低风险" value="low" />
              </el-select>
            </div>
          </div>
          <div class="card-body">
            <div class="heatmap-container" ref="heatmapRef">
              <div id="disease-heatmap-map" style="width: 100%; height: 100%;"></div>
            </div>
            <div class="heatmap-legend">
              <div class="legend-section">
                <div class="legend-title">风险等级</div>
                <div class="legend-bar">
                  <div class="bar-segment low"></div>
                  <div class="bar-segment medium"></div>
                  <div class="bar-segment high"></div>
                  <div class="bar-segment critical"></div>
                </div>
                <div class="legend-labels">
                  <span>低</span>
                  <span>中</span>
                  <span>高</span>
                  <span>严重</span>
                </div>
              </div>
              <div class="legend-section">
                <div class="legend-title">数据来源</div>
                <div class="legend-sources">
                  <div class="source-item"><span class="source-icon air">🛸</span>无人机</div>
                  <div class="source-item"><span class="source-icon water">🚢</span>无人船</div>
                  <div class="source-item"><span class="source-icon shore">📹</span>岸基</div>
                </div>
              </div>
            </div>
          </div>
        </div>

        <div class="tech-card charts-card">
          <div class="card-header">
            <h3>📊 数据分析</h3>
            <el-radio-group v-model="chartView" size="small">
              <el-radio-button label="trend">趋势分析</el-radio-button>
              <el-radio-button label="pie">类型占比</el-radio-button>
            </el-radio-group>
          </div>
          <div class="card-body">
            <div v-show="chartView === 'trend'" ref="trendChartRef" class="chart-container"></div>
            <div v-show="chartView === 'pie'" class="pie-container">
              <div ref="pieChartRef" class="pie-chart"></div>
              <div class="pie-legend">
                <div v-for="item in diseaseTypes" :key="item.name" class="pie-legend-item" @click="drillDownType(item)">
                  <span class="legend-color" :style="{ background: item.color }"></span>
                  <span class="legend-name">{{ item.name }}</span>
                  <span class="legend-value">{{ item.count }}例</span>
                  <span class="legend-percent">{{ item.percent }}%</span>
                </div>
              </div>
            </div>
          </div>
        </div>
      </div>

      <div class="right-section">
        <div class="tech-card alert-list-card">
          <div class="card-header">
            <h3>⚠️ 病害预警列表</h3>
            <div class="card-actions">
              <el-checkbox v-model="showAbnormalOnly" size="small">仅异常</el-checkbox>
              <el-input v-model="searchKeyword" placeholder="搜索..." size="small" style="width: 120px;" clearable>
                <template #prefix><el-icon><Search /></el-icon></template>
              </el-input>
            </div>
          </div>
          <div class="card-body">
            <div class="batch-actions" v-if="selectedAlerts.length > 0">
              <span class="selected-count">已选 {{ selectedAlerts.length }} 条</span>
              <el-button size="small" type="primary" @click="batchDispatch">批量派单</el-button>
              <el-button size="small" type="success" @click="batchExport">批量导出</el-button>
              <el-button size="small" type="warning" @click="batchClose">批量结案</el-button>
            </div>
            <div class="alert-list">
              <div v-for="alert in filteredAlertList" :key="alert.id"
                class="alert-item"
                :class="[alert.riskLevel, { selected: selectedAlerts.includes(alert.id) }]"
                @click="toggleSelectAlert(alert.id)">
                <div class="alert-checkbox">
                  <el-checkbox :model-value="selectedAlerts.includes(alert.id)" @click.stop />
                </div>
                <div class="alert-source-badge" :class="alert.source">
                  <span class="source-icon">{{ getSourceIcon(alert.source) }}</span>
                  <span class="source-text">{{ getSourceText(alert.source) }}</span>
                </div>
                <div class="alert-content">
                  <div class="alert-header">
                    <span class="alert-type">{{ alert.diseaseType }}</span>
                    <span class="alert-risk" :class="alert.riskLevel">{{ getRiskText(alert.riskLevel) }}</span>
                  </div>
                  <div class="alert-detail">{{ alert.description }}</div>
                  <div class="alert-meta">
                    <span class="meta-item"><el-icon><Location /></el-icon>{{ alert.location }}</span>
                    <span class="meta-item"><el-icon><Clock /></el-icon>{{ alert.time }}</span>
                    <span class="meta-item"><el-icon><User /></el-icon>{{ alert.species }}</span>
                  </div>
                  <div class="alert-env-link" v-if="alert.envAnomaly">
                    <el-icon><Link /></el-icon>
                    <span>关联水质异常: {{ alert.envAnomaly }}</span>
                  </div>
                </div>
                <div class="alert-actions">
                  <el-button size="small" type="primary" @click.stop="openExpertConsult(alert)">
                    <el-icon><VideoCamera /></el-icon>会诊
                  </el-button>
                  <el-button size="small" type="warning" @click.stop="openTraceAnalysis(alert)">
                    <el-icon><DataAnalysis /></el-icon>溯源
                  </el-button>
                  <el-button size="small" @click.stop="viewAlertDetail(alert)">
                    <el-icon><View /></el-icon>
                  </el-button>
                </div>
              </div>
            </div>
          </div>
        </div>

        <div class="tech-card source-stats-card">
          <div class="card-header">
            <h3>📡 空-水-岸协同感知统计</h3>
          </div>
          <div class="card-body">
            <div class="source-stats-grid">
              <div class="source-stat-item air">
                <div class="stat-header">
                  <span class="stat-icon">🛸</span>
                  <span class="stat-name">无人机巡检</span>
                  <el-tag size="small" type="success">在线</el-tag>
                </div>
                <div class="stat-metrics">
                  <div class="metric"><span class="value">156</span><span class="label">识别次数</span></div>
                  <div class="metric"><span class="value">98%</span><span class="label">准确率</span></div>
                  <div class="metric"><span class="value">5min</span><span class="label">更新频率</span></div>
                </div>
                <div class="stat-capabilities">
                  <el-tag size="small" v-for="cap in ['红外热成像', '多光谱扫描', 'AI识别']" :key="cap">{{ cap }}</el-tag>
                </div>
              </div>
              <div class="source-stat-item water">
                <div class="stat-header">
                  <span class="stat-icon">🚢</span>
                  <span class="stat-name">无人船采样</span>
                  <el-tag size="small" type="success">在线</el-tag>
                </div>
                <div class="stat-metrics">
                  <div class="metric"><span class="value">89</span><span class="label">采样点</span></div>
                  <div class="metric"><span class="value">95%</span><span class="label">覆盖率</span></div>
                  <div class="metric"><span class="value">实时</span><span class="label">数据传输</span></div>
                </div>
                <div class="stat-capabilities">
                  <el-tag size="small" v-for="cap in ['多点采样', '水质检测', '病原分析']" :key="cap">{{ cap }}</el-tag>
                </div>
              </div>
              <div class="source-stat-item shore">
                <div class="stat-header">
                  <span class="stat-icon">📹</span>
                  <span class="stat-name">岸基监控</span>
                  <el-tag size="small" type="success">在线</el-tag>
                </div>
                <div class="stat-metrics">
                  <div class="metric"><span class="value">24</span><span class="label">摄像头</span></div>
                  <div class="metric"><span class="value">360°</span><span class="label">监控范围</span></div>
                  <div class="metric"><span class="value">24h</span><span class="label">全天候</span></div>
                </div>
                <div class="stat-capabilities">
                  <el-tag size="small" v-for="cap in ['行为分析', '异常预警', '远程控制']" :key="cap">{{ cap }}</el-tag>
                </div>
              </div>
            </div>
          </div>
        </div>
      </div>
    </div>

    <el-dialog v-model="showExpertDialog" title="专家会诊" width="800px" class="expert-dialog">
      <div class="expert-form">
        <div class="form-section">
          <h4>病害信息</h4>
          <el-descriptions :column="2" border>
            <el-descriptions-item label="病害类型">{{ currentConsult.diseaseType }}</el-descriptions-item>
            <el-descriptions-item label="风险等级">{{ getRiskText(currentConsult.riskLevel) }}</el-descriptions-item>
            <el-descriptions-item label="发生位置">{{ currentConsult.location }}</el-descriptions-item>
            <el-descriptions-item label="养殖品种">{{ currentConsult.species }}</el-descriptions-item>
            <el-descriptions-item label="发现时间">{{ currentConsult.time }}</el-descriptions-item>
            <el-descriptions-item label="数据来源">{{ getSourceText(currentConsult.source) }}</el-descriptions-item>
          </el-descriptions>
        </div>
        <div class="form-section">
          <h4>关联水质数据</h4>
          <div class="env-data-grid">
            <div class="env-item"><span class="label">水温</span><span class="value">{{ currentConsult.envData?.temperature || '25.2' }}°C</span></div>
            <div class="env-item"><span class="label">溶解氧</span><span class="value">{{ currentConsult.envData?.oxygen || '6.5' }} mg/L</span></div>
            <div class="env-item"><span class="label">pH值</span><span class="value">{{ currentConsult.envData?.ph || '7.9' }}</span></div>
            <div class="env-item"><span class="label">盐度</span><span class="value">{{ currentConsult.envData?.salinity || '28.5' }}‰</span></div>
          </div>
        </div>
        <div class="form-section">
          <h4>会诊方式</h4>
          <el-radio-group v-model="consultType">
            <el-radio label="video"><el-icon><VideoCamera /></el-icon> 视频会诊</el-radio>
            <el-radio label="ai"><el-icon><Cpu /></el-icon> AI辅助诊断</el-radio>
            <el-radio label="report"><el-icon><Document /></el-icon> 生成报告</el-radio>
          </el-radio-group>
        </div>
        <div class="form-section" v-if="consultType === 'video'">
          <h4>选择专家</h4>
          <div class="expert-list">
            <div v-for="expert in experts" :key="expert.id" 
              class="expert-item" 
              :class="{ selected: selectedExpert === expert.id }"
              @click="selectedExpert = expert.id">
              <el-avatar :size="48">{{ expert.name.charAt(0) }}</el-avatar>
              <div class="expert-info">
                <div class="expert-name">{{ expert.name }}</div>
                <div class="expert-title">{{ expert.title }}</div>
                <div class="expert-specialty">{{ expert.specialty }}</div>
              </div>
              <el-tag :type="expert.online ? 'success' : 'info'" size="small">
                {{ expert.online ? '在线' : '离线' }}
              </el-tag>
            </div>
          </div>
        </div>
        <div class="form-section" v-if="consultType === 'ai'">
          <h4>AI诊断建议</h4>
          <div class="ai-diagnosis">
            <div class="ai-result">
              <el-icon class="ai-icon"><Cpu /></el-icon>
              <div class="ai-text">
                <p><strong>诊断结果:</strong> {{ currentConsult.diseaseType }}</p>
                <p><strong>置信度:</strong> 92.5%</p>
                <p><strong>建议措施:</strong></p>
                <ol>
                  <li>立即隔离患病个体，防止交叉感染</li>
                  <li>调整水质参数，保持溶解氧≥5mg/L</li>
                  <li>使用指定药物治疗，剂量见详细方案</li>
                  <li>加强日常监测，每日记录病情变化</li>
                </ol>
              </div>
            </div>
          </div>
        </div>
        <div class="form-section">
          <h4>备注说明</h4>
          <el-input v-model="consultNote" type="textarea" :rows="3" placeholder="请输入会诊备注..." />
        </div>
      </div>
      <template #footer>
        <el-button @click="showExpertDialog = false">取消</el-button>
        <el-button type="primary" @click="submitConsult" :loading="consultLoading">
          {{ consultType === 'video' ? '发起视频会诊' : consultType === 'ai' ? '确认诊断方案' : '生成报告' }}
        </el-button>
      </template>
    </el-dialog>

    <el-dialog v-model="showTraceDialog" title="病害溯源分析" width="900px" class="trace-dialog">
      <div class="trace-analysis">
        <div class="trace-header">
          <h4>{{ currentTrace.diseaseType }} - 溯源分析报告</h4>
          <el-tag :type="getRiskTagType(currentTrace.riskLevel)">{{ getRiskText(currentTrace.riskLevel) }}</el-tag>
        </div>
        <div class="trace-content">
          <div class="trace-section">
            <h5><el-icon><DataAnalysis /></el-icon> 诱因分析</h5>
            <div class="cause-list">
              <div v-for="(cause, index) in traceCauses" :key="index" class="cause-item">
                <div class="cause-header">
                  <span class="cause-factor">{{ cause.factor }}</span>
                  <el-progress :percentage="cause.probability" :color="cause.color" :stroke-width="8" style="width: 150px;" />
                </div>
                <div class="cause-detail">{{ cause.detail }}</div>
              </div>
            </div>
          </div>
          <div class="trace-section">
            <h5><el-icon><Connection /></el-icon> 关联数据</h5>
            <div class="relation-grid">
              <div class="relation-item water">
                <span class="relation-icon">💧</span>
                <span class="relation-label">水质异常</span>
                <span class="relation-value">{{ currentTrace.waterAnomaly || '溶解氧偏低' }}</span>
              </div>
              <div class="relation-item feed">
                <span class="relation-icon">🍽️</span>
                <span class="relation-label">投喂记录</span>
                <span class="relation-value">{{ currentTrace.feedRecord || '过量投喂' }}</span>
              </div>
              <div class="relation-item history">
                <span class="relation-icon">📜</span>
                <span class="relation-label">历史病害</span>
                <span class="relation-value">{{ currentTrace.historyDisease || '同类病害3次' }}</span>
              </div>
            </div>
          </div>
          <div class="trace-section">
            <h5><el-icon><DocumentChecked /></el-icon> 防控方案</h5>
            <div class="prevention-plan">
              <div v-for="(step, index) in preventionSteps" :key="index" class="plan-step">
                <span class="step-number">{{ index + 1 }}</span>
                <span class="step-content">{{ step }}</span>
              </div>
            </div>
          </div>
        </div>
      </div>
      <template #footer>
        <el-button @click="showTraceDialog = false">关闭</el-button>
        <el-button type="primary" @click="applyPreventionPlan">应用防控方案</el-button>
      </template>
    </el-dialog>

    <el-dialog v-model="showSettings" title="预警设置" width="500px">
      <el-form label-width="100px">
        <el-form-item label="预警阈值">
          <el-slider v-model="settings.alertThreshold" :min="0" :max="100" show-input />
        </el-form-item>
        <el-form-item label="高风险阈值">
          <el-slider v-model="settings.criticalThreshold" :min="0" :max="100" show-input />
        </el-form-item>
        <el-form-item label="自动通知">
          <el-switch v-model="settings.autoNotify" active-text="开启" inactive-text="关闭" />
        </el-form-item>
        <el-form-item label="环境联动">
          <el-switch v-model="settings.envLinkage" active-text="开启" inactive-text="关闭" />
          <div class="form-tip">开启后，水质异常将自动生成病害预警</div>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="showSettings = false">取消</el-button>
        <el-button type="primary" @click="saveSettings">保存设置</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted, onUnmounted, nextTick, watch } from 'vue'
import { 
  Refresh, Plus, Download, Setting, Search, Location, Clock, User, Link,
  VideoCamera, DataAnalysis, View, Cpu, Document, Connection, DocumentChecked
} from '@element-plus/icons-vue'
import { ElMessage } from 'element-plus'
import * as echarts from 'echarts'
import { TiandituMap } from '@/router/relitu'

const loading = ref(false)
const showSettings = ref(false)
const showExpertDialog = ref(false)
const showTraceDialog = ref(false)
const consultLoading = ref(false)
const searchKeyword = ref('')
const showAbnormalOnly = ref(false)
const selectedAlerts = ref([])
const selectedArea = ref(null)
const heatmapFilter = ref('all')
const riskFilter = ref('all')
const chartView = ref('trend')
const consultType = ref('ai')
const selectedExpert = ref(null)
const consultNote = ref('')

const trendChartRef = ref(null)
const pieChartRef = ref(null)
const heatmapRef = ref(null)
let trendChart = null
let pieChart = null
let tiandituMap = null

// 天地图配置
const mapConfig = {
  containerId: 'disease-heatmap-map',
  center: { lon: 113.2644, lat: 23.1291 }, // 广州中心
  zoom: 12,
  minZoom: 10,
  maxZoom: 15,
  draggable: false,
  scrollWheelZoom: false,
  doubleClickZoom: false,
  keyboard: false
}

// 天地图配置加载
const loadTiandituConfig = async () => {
  try {
    const response = await fetch('/data/config.json')
    if (response.ok) {
      const config = await response.json()
      if (config.tianditu && config.tianditu.tk) {
        window.tiandituTk = config.tianditu.tk
      }
    }
  } catch (error) {
    console.warn('加载天地图配置失败')
  }
}

const airAlerts = ref(8)
const waterAlerts = ref(5)
const shoreAlerts = ref(12)
const activeAlerts = ref(25)
const newAlertsToday = ref(3)
const cureRate = ref(85)
const cureRateChange = ref(5.2)
const avgResponseTime = ref(2.5)
const responseImprove = ref(15)

const settings = reactive({
  alertThreshold: 60,
  criticalThreshold: 80,
  autoNotify: true,
  envLinkage: true
})

const diseaseAreas = reactive([
  { id: 1, name: 'A区1号池', x: 15, y: 25, risk: 92, riskLevel: 'critical', source: 'air', diseaseType: '细菌性败血症' },
  { id: 2, name: 'A区2号池', x: 35, y: 20, risk: 75, riskLevel: 'high', source: 'water', diseaseType: '白点病' },
  { id: 3, name: 'B区1号池', x: 55, y: 35, risk: 45, riskLevel: 'medium', source: 'shore', diseaseType: '肠炎病' },
  { id: 4, name: 'B区2号池', x: 75, y: 25, risk: 88, riskLevel: 'critical', source: 'air', diseaseType: '寄生虫病' },
  { id: 5, name: 'C区1号池', x: 25, y: 55, risk: 35, riskLevel: 'medium', source: 'water', diseaseType: '水霉病' },
  { id: 6, name: 'C区2号池', x: 50, y: 60, risk: 65, riskLevel: 'high', source: 'shore', diseaseType: '烂鳃病' },
  { id: 7, name: 'D区1号池', x: 70, y: 55, risk: 20, riskLevel: 'low', source: 'air', diseaseType: '轻微感染' },
  { id: 8, name: 'D区2号池', x: 40, y: 75, risk: 78, riskLevel: 'high', source: 'water', diseaseType: '病毒性疾病' }
])

const alerts = reactive([
  { id: 1, diseaseType: '细菌性败血症', riskLevel: 'critical', source: 'air', location: 'A区1号池', species: '大黄鱼', time: '10:30', description: '体表出血，腹部肿胀，死亡率上升', envAnomaly: '溶解氧偏低', status: 'pending' },
  { id: 2, diseaseType: '白点病', riskLevel: 'high', source: 'water', location: 'A区2号池', species: '对虾', time: '09:45', description: '体表出现白色斑点，活动减少', envAnomaly: null, status: 'processing' },
  { id: 3, diseaseType: '肠炎病', riskLevel: 'medium', source: 'shore', location: 'B区1号池', species: '海参', time: '08:20', description: '肠道发炎，食欲明显减退', envAnomaly: 'pH值波动', status: 'pending' },
  { id: 4, diseaseType: '寄生虫病', riskLevel: 'critical', source: 'air', location: 'B区2号池', species: '石斑鱼', time: '11:15', description: '体表寄生虫，频繁摩擦池壁', envAnomaly: null, status: 'processing' },
  { id: 5, diseaseType: '水霉病', riskLevel: 'medium', source: 'water', location: 'C区1号池', species: '鲍鱼', time: '07:30', description: '体表出现棉絮状菌丝', envAnomaly: '水温偏低', status: 'completed' },
  { id: 6, diseaseType: '烂鳃病', riskLevel: 'high', source: 'shore', location: 'C区2号池', species: '鳗鱼', time: '12:00', description: '鳃丝溃烂，呼吸困难', envAnomaly: '氨氮超标', status: 'pending' },
  { id: 7, diseaseType: '轻微感染', riskLevel: 'low', source: 'air', location: 'D区1号池', species: '鲈鱼', time: '13:20', description: '轻微体表损伤，需观察', envAnomaly: null, status: 'pending' },
  { id: 8, diseaseType: '病毒性疾病', riskLevel: 'high', source: 'water', location: 'D区2号池', species: '鲷鱼', time: '14:00', description: '疑似病毒感染，需进一步检测', envAnomaly: '盐度异常', status: 'pending' }
])

const diseaseTypes = reactive([
  { name: '细菌性病害', count: 35, percent: 35, color: '#f56c6c' },
  { name: '病毒性病害', count: 25, percent: 25, color: '#e6a23c' },
  { name: '寄生虫病', count: 20, percent: 20, color: '#409eff' },
  { name: '真菌性病害', count: 12, percent: 12, color: '#67c23a' },
  { name: '其他病害', count: 8, percent: 8, color: '#909399' }
])

const experts = reactive([
  { id: 1, name: '张明教授', title: '水产病害专家', specialty: '细菌性疾病', online: true },
  { id: 2, name: '李华研究员', title: '鱼类病理学', specialty: '病毒性疾病', online: true },
  { id: 3, name: '王强博士', title: '寄生虫学', specialty: '寄生虫病', online: false }
])

const currentConsult = ref({})
const currentTrace = ref({})

const traceCauses = reactive([
  { factor: '水质恶化', probability: 85, color: '#f56c6c', detail: '溶解氧持续偏低，氨氮超标，导致鱼类免疫力下降' },
  { factor: '投喂不当', probability: 65, color: '#e6a23c', detail: '近期投喂量增加30%，残饵积累导致水质恶化' },
  { factor: '温度变化', probability: 45, color: '#409eff', detail: '近期气温波动较大，水温变化超过3°C' },
  { factor: '密度过高', probability: 35, color: '#67c23a', detail: '养殖密度接近上限，个体间竞争加剧' }
])

const preventionSteps = reactive([
  '立即隔离患病个体，转移至治疗池',
  '启动增氧设备，保持溶解氧≥5mg/L',
  '更换20%水体，降低氨氮浓度',
  '使用指定药物治疗，按剂量投放',
  '调整投喂量，减少至正常70%',
  '加强日常监测，每日记录病情变化',
  '7天后复查，评估治疗效果'
])

const filteredAreas = computed(() => {
  console.log('filteredAreas计算属性被调用')
  console.log('heatmapFilter:', heatmapFilter.value)
  console.log('riskFilter:', riskFilter.value)
  
  let result = diseaseAreas
  console.log('原始数据长度:', result.length)
  
  if (heatmapFilter.value !== 'all') {
    console.log('按来源过滤:', heatmapFilter.value)
    result = result.filter(a => a.source === heatmapFilter.value)
    console.log('过滤后长度:', result.length)
  }
  if (riskFilter.value !== 'all') {
    console.log('按风险过滤:', riskFilter.value)
    result = result.filter(a => a.riskLevel === riskFilter.value)
    console.log('过滤后长度:', result.length)
  }
  
  console.log('最终结果长度:', result.length)
  return result
})

const filteredAlertList = computed(() => {
  let result = alerts
  if (searchKeyword.value) {
    const kw = searchKeyword.value.toLowerCase()
    result = result.filter(a => 
      a.diseaseType.toLowerCase().includes(kw) ||
      a.location.toLowerCase().includes(kw) ||
      a.species.toLowerCase().includes(kw)
    )
  }
  if (showAbnormalOnly.value) {
    result = result.filter(a => a.envAnomaly)
  }
  if (selectedArea.value) {
    console.log('过滤区域:', selectedArea.value.name)
    result = result.filter(a => {
      const match = a.location === selectedArea.value.name
      return match
    })
  }
  return result
})

const getRiskColor = (risk) => {
  if (risk >= 80) return '#990000'
  if (risk >= 60) return '#ff4d4f'
  if (risk >= 30) return '#ffaa00'
  return '#00a8e8'
}

const getRiskText = (level) => {
  const map = { critical: '严重', high: '高风险', medium: '中风险', low: '低风险' }
  return map[level] || level
}

const getRiskTagType = (level) => {
  const map = { critical: 'danger', high: 'warning', medium: '', low: 'success' }
  return map[level] || 'info'
}

const getSourceIcon = (source) => {
  const map = { air: '🛸', water: '🚢', shore: '📹' }
  return map[source] || '📍'
}

const getSourceText = (source) => {
  const map = { air: '无人机识别', water: '无人船采样', shore: '岸基监测' }
  return map[source] || source
}

const selectArea = (area) => {
  selectedArea.value = selectedArea.value?.id === area.id ? null : area
}

const toggleSelectAlert = (id) => {
  const idx = selectedAlerts.value.indexOf(id)
  if (idx > -1) {
    selectedAlerts.value.splice(idx, 1)
  } else {
    selectedAlerts.value.push(id)
  }
}

// 初始化天地图
const initTiandituMap = async () => {
  try {
    console.log('开始初始化天地图...')
    
    // 先加载天地图配置
    await loadTiandituConfig()
    
    // 确保地图容器存在
    const mapContainer = document.getElementById('disease-heatmap-map')
    if (!mapContainer) {
      throw new Error('地图容器不存在')
    }
    
    // 创建TiandituMap实例
    const mapOptions = {
      ...mapConfig,
      tk: window.tiandituTk // 使用加载的tk
    }
    tiandituMap = new TiandituMap(mapOptions)
    await tiandituMap.init()
    
    console.log('天地图初始化成功')
    
    // 更新热力图
    updateHeatmap()
    
  } catch (error) {
    console.error('天地图初始化失败:', error)
    ElMessage.error(`天地图加载失败: ${error.message}`)
  }
}

// 更新热力图
const updateHeatmap = async () => {
  if (!tiandituMap) return
  
  try {
    // 如果没有匹配的数据，清除所有图层并返回
    if (filteredAreas.value.length === 0) {
      console.log('没有匹配的数据，清除所有图层')
      
      // 清除现有标记和热力图层
      if (tiandituMap.clearMarkers) {
        tiandituMap.clearMarkers()
      }
      
      // 清除热力图层
      if (tiandituMap.clearHeatmapLayer) {
        tiandituMap.clearHeatmapLayer()
      }
      
      // 强制清除所有覆盖物
      if (tiandituMap.map && tiandituMap.map.getOverlays) {
        const overlays = tiandituMap.map.getOverlays()
        overlays.forEach(overlay => {
          try {
            tiandituMap.map.removeOverLay(overlay)
          } catch (e) {
            console.warn('移除覆盖物失败:', e)
          }
        })
      }
      
      console.log('所有图层已清除')
      return
    }
    
    // 准备热力图数据 - 确保数据格式符合relitu.js要求
    const heatmapData = filteredAreas.value.map(area => {
      // 转换屏幕坐标为地理坐标
      const lon = mapConfig.center.lon + (area.x - 50) * 0.001
      const lat = mapConfig.center.lat + (area.y - 50) * 0.001
      
      // 根据风险等级设置密度值和热力范围
      let density = 0
      let radius = 30 // 默认热力半径
      
      switch (area.riskLevel) {
        case 'critical': 
          density = 95
          radius = 100 // 严重风险：更大的热力范围
          break
        case 'high': 
          density = 80
          radius = 80 // 高风险：较大的热力范围
          break
        case 'medium': 
          density = 60
          radius = 40 // 中等风险：中等热力范围
          break
        case 'low': 
          density = 40
          radius = 30 // 低风险：较小的热力范围
          break
      }
      
      // 确保密度值在有效范围内
      if (density > 100) density = 100
      if (density < 0) density = 0
      
      // 返回relitu.js期望的数据格式，包含热力半径信息
      return {
        lon: lon,  
        lat: lat,
        density: density,  
        radius: radius,    
        // 额外属性用于标记显示
        id: area.id,
        name: area.name,
        risk: area.risk,
        riskLevel: area.riskLevel,
        source: area.source,
        diseaseType: area.diseaseType
      }
    })
    
    // 清除现有标记和热力图层
    console.log('清除现有图层')
    if (tiandituMap.clearMarkers) {
      tiandituMap.clearMarkers()
    }
    
    // 清除热力图层（如果有此方法）
    if (tiandituMap.clearHeatmapLayer) {
      tiandituMap.clearHeatmapLayer()
    }
    
    // 强制清除所有覆盖物
    if (tiandituMap.map && tiandituMap.map.getOverlays) {
      const overlays = tiandituMap.map.getOverlays()
      overlays.forEach(overlay => {
        try {
          tiandituMap.map.removeOverLay(overlay)
        } catch (e) {
          console.warn('移除覆盖物失败:', e)
        }
      })
    }
    
    // 先添加标记，确保标记在最上层
    console.log('添加标记，筛选后数据点数:', heatmapData.length)
    addCustomMarkers(heatmapData)
    console.log('标记添加完成')
    
    // 等待标记渲染完成后再添加热力图
    setTimeout(() => {
      console.log('开始添加热力图数据，点数:', heatmapData.length)
      console.log('热力图数据示例:', heatmapData.slice(0, 2))
      
      // 确保数据点足够密集以形成热力效果
      if (heatmapData.length < 3) {
        console.warn('热力图数据点太少，可能无法形成热力效果')
        // 添加一些虚拟数据点以增强热力效果
        const centerLon = mapConfig.center.lon
        const centerLat = mapConfig.center.lat
        for (let i = 0; i < 5; i++) {
          heatmapData.push({
            lon: centerLon + (Math.random() - 0.5) * 0.01,
            lat: centerLat + (Math.random() - 0.5) * 0.01,
            density: Math.floor(Math.random() * 30) + 10
          })
        }
      }
      
      // 添加热力图层
      tiandituMap.addHeatmapLayer(heatmapData)
      console.log('热力图添加成功')
    }, 300)
    
  } catch (error) {
    console.error('更新热力图失败:', error)
  }
}

// 添加自定义标记
const addCustomMarkers = (heatmapData) => {
  console.log('addCustomMarkers被调用，数据长度:', heatmapData.length)
  console.log('tiandituMap存在:', !!tiandituMap)
  console.log('tiandituMap.map存在:', !!tiandituMap?.map)
  console.log('window.T存在:', !!window.T)
  
  if (!tiandituMap || !tiandituMap.map || !window.T) {
    console.log('条件不满足，退出addCustomMarkers')
    return
  }
  
  console.log('开始添加标记，共', heatmapData.length, '个点')
  heatmapData.forEach(area => {
    // 根据风险等级设置颜色
    let markerColor = '#409eff'
    switch (area.riskLevel) {
      case 'critical': 
        markerColor = '#990000'
        break
      case 'high': 
        markerColor = '#ff4d4f'
        break
      case 'medium': 
        markerColor = '#ffaa00'
        break
      case 'low': 
        markerColor = '#00a8e8'
        break
    }
    
    // 创建SVG图标，使用emoji图案并保留脉冲动画效果
    const svgContent = `
      <svg xmlns="http://www.w3.org/2000/svg" width="42" height="42" viewBox="0 0 42 42">
        <!-- 脉冲动画效果 -->
        <circle cx="21" cy="21" r="21" fill="none" stroke="${markerColor}" stroke-width="2">
          <animate attributeName="r" values="16;26;16" dur="2s" repeatCount="indefinite"/>
          <animate attributeName="opacity" values="0.7;0;0.7" dur="2s" repeatCount="indefinite"/>
        </circle>
        <!-- 圆形背景 -->
        <circle cx="21" cy="21" r="16" fill="${markerColor}" stroke="#fff" stroke-width="2"/>
        <!-- emoji图标 -->
        <text x="21" y="28" text-anchor="middle" fill="#fff" font-size="18" font-family="Arial, sans-serif">${getSourceIcon(area.source)}</text>
        <!-- 风险等级指示器 -->
        ${area.riskLevel === 'critical' ? `
          <circle cx="33" cy="9" r="6" fill="#ff0000">
            <animate attributeName="opacity" values="0.5;1;0.5" dur="1.5s" repeatCount="indefinite"/>
          </circle>
        ` : ''}
      </svg>
    `
    
    // 创建自定义图标
    const icon = new window.T.Icon({
      iconUrl: `data:image/svg+xml;charset=utf-8,${encodeURIComponent(svgContent)}`,
      iconSize: new window.T.Point(40, 40),
      iconAnchor: new window.T.Point(20, 20)
    })
    
    // 创建标记
    const marker = new window.T.Marker(
      new window.T.LngLat(area.lon, area.lat),
      { icon: icon }
    )
    
    // 绑定点击事件
    marker.addEventListener('click', () => {
      console.log('图标被点击，区域:', area.name, '当前选择:', selectedArea.value?.name)
      
      // 切换选择状态
      if (selectedArea.value?.id === area.id) {
        console.log('取消选择区域:', area.name)
        selectedArea.value = null
      } else {
        console.log('选择区域:', area.name)
        // 确保包含完整的区域信息，包括id和name
        selectedArea.value = { 
          id: area.id,
          name: area.name,
          risk: area.risk,
          riskLevel: area.riskLevel,
          source: area.source,
          diseaseType: area.diseaseType
        }
      }
      
      ElMessage.success(`已选择: ${area.name} - ${area.diseaseType} (${getRiskText(area.riskLevel)})`)
    })
    
    // 添加到地图
    tiandituMap.map.addOverLay(marker)
  })
}

const filterHeatmap = () => {
  updateHeatmap()
}
const filterByRisk = () => {
  updateHeatmap()
}

const refreshData = () => {
  loading.value = true
  setTimeout(() => {
    loading.value = false
    ElMessage.success('数据已刷新')
  }, 1000)
}

const addAlert = () => {
  ElMessage.info('新增预警功能开发中...')
}

const exportReport = () => {
  ElMessage.success('报告导出成功')
}

const saveSettings = () => {
  showSettings.value = false
  ElMessage.success('设置已保存')
}

const batchDispatch = () => {
  ElMessage.success(`已派单 ${selectedAlerts.value.length} 条预警`)
  selectedAlerts.value = []
}

const batchExport = () => {
  ElMessage.success(`已导出 ${selectedAlerts.value.length} 条预警报告`)
}

const batchClose = () => {
  ElMessage.success(`已结案 ${selectedAlerts.value.length} 条预警`)
  selectedAlerts.value = []
}

const openExpertConsult = (alert) => {
  currentConsult.value = { ...alert, envData: { temperature: 25.2, oxygen: 5.8, ph: 7.6, salinity: 28.5 } }
  showExpertDialog.value = true
}

const submitConsult = () => {
  consultLoading.value = true
  setTimeout(() => {
    consultLoading.value = false
    showExpertDialog.value = false
    ElMessage.success('会诊请求已提交')
  }, 1500)
}

const openTraceAnalysis = (alert) => {
  currentTrace.value = { ...alert, waterAnomaly: '溶解氧偏低', feedRecord: '过量投喂', historyDisease: '同类病害3次' }
  showTraceDialog.value = true
}

const applyPreventionPlan = () => {
  showTraceDialog.value = false
  ElMessage.success('防控方案已应用')
}

const viewAlertDetail = (alert) => {
  ElMessage.info(`查看 ${alert.diseaseType} 详情`)
}

const drillDownType = (item) => {
  ElMessage.info(`下钻查看 ${item.name} 详情`)
}

const initTrendChart = () => {
  if (!trendChartRef.value) return
  trendChart = echarts.init(trendChartRef.value)
  const option = {
    backgroundColor: 'transparent',
    tooltip: { trigger: 'axis', axisPointer: { type: 'cross' } },
    legend: { data: ['病害数量', '治愈率'], textStyle: { color: '#a0d0ff' }, top: 0 },
    grid: { left: '3%', right: '4%', bottom: '3%', top: '15%', containLabel: true },
    xAxis: {
      type: 'category',
      data: ['1月', '2月', '3月', '4月', '5月', '6月'],
      axisLine: { lineStyle: { color: '#304056' } },
      axisLabel: { color: '#a0d0ff' }
    },
    yAxis: [
      { type: 'value', name: '病害数量', axisLine: { lineStyle: { color: '#304056' } }, axisLabel: { color: '#a0d0ff' }, splitLine: { lineStyle: { color: '#304056' } } },
      { type: 'value', name: '治愈率(%)', axisLine: { lineStyle: { color: '#304056' } }, axisLabel: { color: '#a0d0ff' }, splitLine: { show: false } }
    ],
    series: [
      { name: '病害数量', type: 'bar', data: [45, 52, 38, 65, 48, 55], itemStyle: { color: '#409eff', borderRadius: [4, 4, 0, 0] } },
      { name: '治愈率', type: 'line', yAxisIndex: 1, data: [78, 82, 85, 80, 88, 85], smooth: true, lineStyle: { color: '#67c23a', width: 3 }, itemStyle: { color: '#67c23a' }, areaStyle: { color: { type: 'linear', x: 0, y: 0, x2: 0, y2: 1, colorStops: [{ offset: 0, color: 'rgba(103,194,58,0.3)' }, { offset: 1, color: 'rgba(103,194,58,0)' }] } } }
    ]
  }
  trendChart.setOption(option)
}

const initPieChart = () => {
  if (!pieChartRef.value) return
  pieChart = echarts.init(pieChartRef.value)
  const option = {
    backgroundColor: 'transparent',
    tooltip: { trigger: 'item', formatter: '{b}: {c}例 ({d}%)' },
    series: [{
      type: 'pie',
      radius: ['45%', '75%'],
      center: ['50%', '50%'],
      avoidLabelOverlap: false,
      itemStyle: { borderRadius: 6, borderColor: '#0a1929', borderWidth: 2 },
      label: { show: false },
      emphasis: { label: { show: true, fontSize: 14, fontWeight: 'bold', color: '#e0f7ff' } },
      labelLine: { show: false },
      data: diseaseTypes.map(d => ({ value: d.count, name: d.name, itemStyle: { color: d.color } }))
    }]
  }
  pieChart.setOption(option)
}

// 监控selectedArea变化
watch(selectedArea, (newVal, oldVal) => {
  
  // 强制触发列表重新渲染
  nextTick(() => {
    console.log('nextTick后列表长度:', filteredAlertList.value.length)
  })
}, { deep: true })

watch(chartView, (val) => {
  nextTick(() => {
    if (val === 'trend') {
      initTrendChart()
    } else {
      initPieChart()
    }
  })
})

onMounted(() => {
  nextTick(async () => {
    initTrendChart()
    // 初始化天地图
    await initTiandituMap()
  })
})

onUnmounted(() => {
  if (trendChart) trendChart.dispose()
  if (pieChart) pieChart.dispose()
  // 清理天地图实例
  if (tiandituMap && tiandituMap.destroy) {
    tiandituMap.destroy()
  }
})
</script>

<style scoped>
.disease-warning-page {
  background: transparent;
}

.stats-grid {
  display: grid;
  grid-template-columns: repeat(6, 1fr);
  gap: 15px;
  margin-bottom: 20px;
}

.source-stat {
  position: relative;
  overflow: hidden;
}

.source-stat.air {
  background: linear-gradient(135deg, rgba(155, 89, 182, 0.3), rgba(142, 68, 173, 0.2));
  border-left: 3px solid #9b59b6;
}

.source-stat.water {
  background: linear-gradient(135deg, rgba(52, 152, 219, 0.3), rgba(41, 128, 185, 0.2));
  border-left: 3px solid #3498db;
}

.source-stat.shore {
  background: linear-gradient(135deg, rgba(39, 174, 96, 0.3), rgba(46, 204, 113, 0.2));
  border-left: 3px solid #27ae60;
}

.stat-source {
  position: absolute;
  bottom: 5px;
  right: 10px;
  font-size: 10px;
  color: rgba(160, 208, 255, 0.5);
}

.danger-stat {
  background: linear-gradient(135deg, rgba(231, 76, 60, 0.3), rgba(192, 57, 43, 0.2));
  border-left: 3px solid #e74c3c;
}

.success-stat {
  background: linear-gradient(135deg, rgba(46, 204, 113, 0.3), rgba(39, 174, 96, 0.2));
  border-left: 3px solid #2ecc71;
}

.main-content-grid {
  display: grid;
  grid-template-columns: 1fr 420px;
  gap: 20px;
  flex: 1;
  min-height: 0;
  overflow: auto;
}

.left-section {
  display: flex;
  flex-direction: column;
  gap: 20px;
}

.right-section {
  display: flex;
  flex-direction: column;
  gap: 20px;
}

.heatmap-card .card-body {
  padding: 15px;
}

.heatmap-container {
  position: relative;
  height: 280px;
  background: linear-gradient(135deg, rgba(0, 50, 100, 0.3), rgba(0, 30, 60, 0.5));
  border-radius: 8px;
  overflow: hidden;
}

.map-grid-overlay {
  position: absolute;
  inset: 0;
  background:
    repeating-linear-gradient(0deg, transparent, transparent 20px, rgba(0, 100, 200, 0.08) 20px, rgba(0, 100, 200, 0.08) 21px),
    repeating-linear-gradient(90deg, transparent, transparent 20px, rgba(0, 100, 200, 0.08) 20px, rgba(0, 100, 200, 0.08) 21px);
}

.heatmap-svg {
  position: absolute;
  inset: 0;
  width: 100%;
  height: 100%;
}

.heatmap-circle {
  cursor: pointer;
  transition: all 0.3s;
}

.heatmap-circle:hover {
  filter: brightness(1.3);
}

.area-marker {
  position: absolute;
  cursor: pointer;
  transform: translate(-50%, -50%);
  z-index: 10;
}

.marker-dot {
  width: 28px;
  height: 28px;
  border-radius: 50%;
  background: #409eff;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 12px;
  transition: all 0.3s;
  box-shadow: 0 0 15px currentColor;
}

.area-marker.low .marker-dot { background: #00a8e8; color: #00a8e8; }
.area-marker.medium .marker-dot { background: #ffaa00; color: #ffaa00; }
.area-marker.high .marker-dot { background: #ff4d4f; color: #ff4d4f; }
.area-marker.critical .marker-dot { background: #990000; color: #990000; }

.area-marker.selected .marker-dot {
  transform: scale(1.3);
  box-shadow: 0 0 25px currentColor;
}

.marker-pulse {
  position: absolute;
  inset: -5px;
  border-radius: 50%;
  border: 2px solid currentColor;
  animation: pulse-ring 2s infinite;
}

@keyframes pulse-ring {
  0% { transform: scale(1); opacity: 1; }
  100% { transform: scale(2); opacity: 0; }
}

.marker-label {
  position: absolute;
  top: 100%;
  left: 50%;
  transform: translateX(-50%);
  white-space: nowrap;
  font-size: 10px;
  color: #a0d0ff;
  margin-top: 4px;
  text-shadow: 0 0 5px rgba(0,0,0,0.5);
}

.heatmap-legend {
  display: flex;
  justify-content: space-between;
  margin-top: 15px;
  padding: 10px;
  background: rgba(0, 30, 60, 0.5);
  border-radius: 8px;
}

.legend-section {
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.legend-title {
  font-size: 12px;
  color: #8a9ab0;
}

.legend-bar {
  display: flex;
  height: 8px;
  border-radius: 4px;
  overflow: hidden;
  width: 150px;
}

.bar-segment { flex: 1; }
.bar-segment.low { background: #00a8e8; }
.bar-segment.medium { background: #ffaa00; }
.bar-segment.high { background: #ff4d4f; }
.bar-segment.critical { background: #990000; }

.legend-labels {
  display: flex;
  justify-content: space-between;
  font-size: 10px;
  color: #a0d0ff;
}

.legend-sources {
  display: flex;
  gap: 15px;
}

.legend-sources .source-item {
  display: flex;
  align-items: center;
  gap: 4px;
  font-size: 11px;
  color: #a0d0ff;
}

.charts-card .chart-container,
.charts-card .pie-container {
  height: 220px;
}

.pie-container {
  display: flex;
  align-items: center;
  gap: 20px;
}

.pie-chart {
  flex: 1;
  height: 100%;
}

.pie-legend {
  width: 150px;
}

.pie-legend-item {
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 6px 0;
  cursor: pointer;
  transition: all 0.3s;
}

.pie-legend-item:hover {
  background: rgba(0, 100, 200, 0.2);
  padding-left: 5px;
}

.legend-color {
  width: 12px;
  height: 12px;
  border-radius: 3px;
}

.legend-name {
  flex: 1;
  font-size: 12px;
  color: #e0f7ff;
}

.legend-value {
  font-size: 12px;
  color: #00ffff;
}

.legend-percent {
  font-size: 11px;
  color: #8a9ab0;
}

.alert-list-card {
  flex: 1;
  display: flex;
  flex-direction: column;
}

.alert-list-card .card-body {
  flex: 1;
  overflow: hidden;
  display: flex;
  flex-direction: column;
}

.batch-actions {
  display: flex;
  align-items: center;
  gap: 10px;
  padding: 10px;
  background: rgba(64, 158, 255, 0.1);
  border-radius: 6px;
  margin-bottom: 10px;
}

.selected-count {
  color: #409eff;
  font-size: 13px;
}

.alert-list {
  flex: 1;
  overflow-y: auto;
  display: flex;
  flex-direction: column;
  gap: 10px;
}

.alert-item {
  display: flex;
  align-items: flex-start;
  gap: 10px;
  padding: 12px;
  background: rgba(10, 30, 60, 0.5);
  border-radius: 8px;
  border-left: 3px solid #409eff;
  transition: all 0.3s;
  cursor: pointer;
}

.alert-item:hover {
  background: rgba(10, 30, 60, 0.8);
}

.alert-item.low { border-left-color: #00a8e8; }
.alert-item.medium { border-left-color: #ffaa00; }
.alert-item.high { border-left-color: #ff4d4f; }
.alert-item.critical { border-left-color: #990000; }

.alert-item.selected {
  background: rgba(64, 158, 255, 0.15);
}

.alert-checkbox {
  padding-top: 5px;
}

.alert-source-badge {
  display: flex;
  flex-direction: column;
  align-items: center;
  padding: 5px 8px;
  border-radius: 6px;
  font-size: 10px;
  min-width: 50px;
}

.alert-source-badge.air {
  background: rgba(155, 89, 182, 0.3);
  color: #bb8fce;
}

.alert-source-badge.water {
  background: rgba(52, 152, 219, 0.3);
  color: #5dade2;
}

.alert-source-badge.shore {
  background: rgba(39, 174, 96, 0.3);
  color: #58d68d;
}

.source-icon {
  font-size: 16px;
}

.source-text {
  margin-top: 2px;
}

.alert-content {
  flex: 1;
  min-width: 0;
}

.alert-header {
  display: flex;
  align-items: center;
  gap: 8px;
  margin-bottom: 4px;
}

.alert-type {
  font-size: 14px;
  font-weight: 600;
  color: #e0f7ff;
}

.alert-risk {
  font-size: 10px;
  padding: 2px 6px;
  border-radius: 10px;
}

.alert-risk.low { background: rgba(0, 168, 232, 0.3); color: #5dade2; }
.alert-risk.medium { background: rgba(255, 170, 0, 0.3); color: #f7dc6f; }
.alert-risk.high { background: rgba(255, 77, 79, 0.3); color: #f1948a; }
.alert-risk.critical { background: rgba(153, 0, 0, 0.3); color: #f5b7b1; }

.alert-detail {
  font-size: 12px;
  color: #a0d0ff;
  margin-bottom: 6px;
  line-height: 1.4;
}

.alert-meta {
  display: flex;
  gap: 12px;
  font-size: 11px;
  color: #8a9ab0;
}

.alert-meta .meta-item {
  display: flex;
  align-items: center;
  gap: 4px;
}

.alert-env-link {
  display: flex;
  align-items: center;
  gap: 5px;
  margin-top: 6px;
  font-size: 11px;
  color: #e6a23c;
  background: rgba(230, 162, 60, 0.1);
  padding: 3px 8px;
  border-radius: 4px;
}

.alert-actions {
  display: flex;
  flex-direction: column;
  gap: 5px;
}

.source-stats-card .source-stats-grid {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.source-stat-item {
  padding: 12px;
  background: rgba(10, 30, 60, 0.5);
  border-radius: 8px;
  border-left: 3px solid #409eff;
}

.source-stat-item.air { border-left-color: #9b59b6; }
.source-stat-item.water { border-left-color: #3498db; }
.source-stat-item.shore { border-left-color: #27ae60; }

.stat-header {
  display: flex;
  align-items: center;
  gap: 8px;
  margin-bottom: 8px;
}

.stat-header .stat-icon {
  font-size: 18px;
}

.stat-header .stat-name {
  flex: 1;
  font-size: 13px;
  color: #e0f7ff;
}

.stat-metrics {
  display: flex;
  gap: 15px;
  margin-bottom: 8px;
}

.stat-metrics .metric {
  text-align: center;
}

.stat-metrics .value {
  display: block;
  font-size: 14px;
  font-weight: 600;
  color: #00ffff;
}

.stat-metrics .label {
  font-size: 10px;
  color: #8a9ab0;
}

.stat-capabilities {
  display: flex;
  flex-wrap: wrap;
  gap: 5px;
}

.expert-dialog .expert-form,
.trace-dialog .trace-analysis {
  padding: 10px;
}

.form-section {
  margin-bottom: 20px;
}

.form-section h4 {
  color: #e0f7ff;
  font-size: 14px;
  margin-bottom: 12px;
  padding-bottom: 8px;
  border-bottom: 1px solid rgba(0, 150, 255, 0.2);
}

.env-data-grid {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 10px;
}

.env-item {
  text-align: center;
  padding: 10px;
  background: rgba(10, 30, 60, 0.5);
  border-radius: 6px;
}

.env-item .label {
  display: block;
  font-size: 11px;
  color: #8a9ab0;
  margin-bottom: 4px;
}

.env-item .value {
  font-size: 16px;
  font-weight: 600;
  color: #00ffff;
}

.expert-list {
  display: flex;
  flex-direction: column;
  gap: 10px;
}

.expert-item {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 12px;
  background: rgba(10, 30, 60, 0.5);
  border-radius: 8px;
  cursor: pointer;
  transition: all 0.3s;
  border: 2px solid transparent;
}

.expert-item:hover {
  background: rgba(10, 30, 60, 0.8);
}

.expert-item.selected {
  border-color: #409eff;
  background: rgba(64, 158, 255, 0.15);
}

.expert-info {
  flex: 1;
}

.expert-name {
  font-size: 14px;
  font-weight: 600;
  color: #e0f7ff;
}

.expert-title {
  font-size: 12px;
  color: #a0d0ff;
}

.expert-specialty {
  font-size: 11px;
  color: #8a9ab0;
}

.ai-diagnosis {
  background: rgba(10, 30, 60, 0.5);
  border-radius: 8px;
  padding: 15px;
}

.ai-result {
  display: flex;
  gap: 15px;
}

.ai-icon {
  font-size: 32px;
  color: #409eff;
}

.ai-text {
  flex: 1;
  color: #a0d0ff;
  font-size: 13px;
  line-height: 1.6;
}

.ai-text strong {
  color: #e0f7ff;
}

.ai-text ol {
  margin: 10px 0 0 20px;
}

.ai-text li {
  margin-bottom: 5px;
}

.trace-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
  padding-bottom: 15px;
  border-bottom: 1px solid rgba(0, 150, 255, 0.2);
}

.trace-header h4 {
  color: #e0f7ff;
  font-size: 16px;
  margin: 0;
}

.trace-section {
  margin-bottom: 20px;
}

.trace-section h5 {
  color: #a0d0ff;
  font-size: 13px;
  margin-bottom: 12px;
  display: flex;
  align-items: center;
  gap: 6px;
}

.cause-list {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.cause-item {
  padding: 12px;
  background: rgba(10, 30, 60, 0.5);
  border-radius: 8px;
}

.cause-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 8px;
}

.cause-factor {
  font-size: 14px;
  font-weight: 600;
  color: #e0f7ff;
}

.cause-detail {
  font-size: 12px;
  color: #8a9ab0;
}

.relation-grid {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 10px;
}

.relation-item {
  padding: 12px;
  background: rgba(10, 30, 60, 0.5);
  border-radius: 8px;
  text-align: center;
}

.relation-icon {
  display: block;
  font-size: 24px;
  margin-bottom: 6px;
}

.relation-label {
  display: block;
  font-size: 11px;
  color: #8a9ab0;
  margin-bottom: 4px;
}

.relation-value {
  font-size: 13px;
  color: #e0f7ff;
}

.prevention-plan {
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.plan-step {
  display: flex;
  align-items: flex-start;
  gap: 10px;
  padding: 10px;
  background: rgba(10, 30, 60, 0.5);
  border-radius: 6px;
}

.step-number {
  width: 24px;
  height: 24px;
  border-radius: 50%;
  background: #409eff;
  color: #fff;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 12px;
  font-weight: 600;
  flex-shrink: 0;
}

.step-content {
  font-size: 13px;
  color: #a0d0ff;
  line-height: 1.5;
}

.form-tip {
  font-size: 11px;
  color: #8a9ab0;
  margin-top: 5px;
}

@media (max-width: 1400px) {
  .stats-grid {
    grid-template-columns: repeat(3, 1fr);
  }
  
  .main-content-grid {
    grid-template-columns: 1fr;
  }
}
</style>