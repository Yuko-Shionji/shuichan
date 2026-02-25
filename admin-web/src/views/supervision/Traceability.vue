<template>
  <div class="traceability-page">
    <!-- 页面头部 -->
    <div class="page-header">
      <div class="header-title">
        <h2>质量安全溯源管理中心</h2>
        <span>基于区块链技术的全链条溯源管理系统</span>
      </div>
      <div class="header-actions">
        <div class="search-container">
          <el-input v-model="searchCode" placeholder="输入溯源码查询" style="width: 320px">
            <template #prefix>
              <el-icon><Search /></el-icon>
            </template>
          </el-input>
          <el-button type="primary" @click="search">查询</el-button>
          <el-button type="info" @click="scanCode">
            <el-icon><Camera /></el-icon>
            扫码查询
          </el-button>
        </div>
        <el-button type="success" @click="generateCode">
          <el-icon><Plus /></el-icon>
          生成溯源码
        </el-button>
        <el-button type="warning" @click="batchTrace">
          <el-icon><Document /></el-icon>
          批量溯源
        </el-button>
      </div>
    </div>

    <!-- 核心指标概览 -->
    <div class="core-metrics" v-if="!traceData">
      <div class="metric-card" v-for="metric in coreMetrics" :key="metric.id">
        <div class="metric-header">
          <span class="metric-label">{{ metric.label }}</span>
          <span :class="['metric-trend', metric.trend > 0 ? 'up' : 'down']">
            {{ metric.trend > 0 ? '+' : '' }}{{ metric.trend }}%
          </span>
        </div>
        <div class="metric-value">{{ metric.value }}</div>
        <div class="metric-desc">{{ metric.description }}</div>
      </div>
    </div>

    <!-- 主体内容区域 -->
    <div class="page-body" v-if="!traceData">
      <!-- 左侧区域 -->
      <div class="left-section">
        <!-- 溯源概览 -->
        <div class="panel-card">
          <div class="card-header">
            <span class="title">溯源概览</span>
            <el-select v-model="overviewTimeRange" size="small" style="width: 120px">
              <el-option label="近7天" value="7d" />
              <el-option label="近30天" value="30d" />
              <el-option label="近90天" value="90d" />
              <el-option label="全年" value="1y" />
            </el-select>
          </div>
          <div class="card-body">
            <div class="overview-stats">
              <div class="stat-item">
                <span class="stat-value">{{ overviewStats.scanCount }}</span>
                <span class="stat-label">扫码量</span>
              </div>
              <div class="stat-item">
                <span class="stat-value">{{ overviewStats.productCount }}</span>
                <span class="stat-label">溯源产品数</span>
              </div>
              <div class="stat-item">
                <span class="stat-value">{{ overviewStats.batchCount }}</span>
                <span class="stat-label">溯源批次</span>
              </div>
              <div class="stat-item">
                <span class="stat-value">{{ overviewStats.recallCount }}</span>
                <span class="stat-label">问题召回</span>
              </div>
            </div>
            <div class="scan-trend">
              <h4>扫码趋势</h4>
              <div ref="scanTrendChart" class="chart-container"></div>
            </div>
          </div>
        </div>

        <!-- 溯源码管理 -->
        <div class="panel-card">
          <div class="card-header">
            <span class="title">溯源码管理</span>
            <el-button type="primary" size="small" @click="openCodeGenerateDialog">
              <el-icon><Plus /></el-icon>
              批量生成
            </el-button>
          </div>
          <div class="card-body">
            <div class="code-management">
              <div class="code-actions">
                <el-button type="success" size="small">
                  <el-icon><Download /></el-icon>
                  导出溯源码
                </el-button>
                <el-button type="info" size="small">
                  <el-icon><Upload /></el-icon>
                  导入批次
                </el-button>
                <el-button type="warning" size="small">
                  <el-icon><Link /></el-icon>
                  关联养殖记录
                </el-button>
              </div>
              <div class="recent-batches">
                <h5>近期批次</h5>
                <div class="batch-item" v-for="batch in recentBatches" :key="batch.id">
                  <div class="batch-info">
                    <span class="batch-name">{{ batch.name }}</span>
                    <span class="batch-code">{{ batch.code }}</span>
                  </div>
                  <div class="batch-meta">
                    <span>{{ batch.count }}个码</span>
                    <span>{{ batch.date }}</span>
                  </div>
                </div>
              </div>
            </div>
          </div>
        </div>
      </div>

      <!-- 中间区域 -->
      <div class="center-section">
        <!-- 全链条溯源图谱 -->
        <div class="panel-card">
          <div class="card-header">
            <span class="title">全链条溯源图谱</span>
            <el-select v-model="selectedProduct" size="small" style="width: 180px">
              <el-option label="热门产品-生鱼" value="fish" />
              <el-option label="近期批次-罗虾" value="shrimp" />
              <el-option label="问题产品-检测" value="test" />
            </el-select>
          </div>
          <div class="card-body">
            <div class="trace-graph">
              <div class="graph-node" v-for="(node, index) in traceGraph.nodes" :key="node.id" @click="selectGraphNode(node)">
                <div class="node-content">
                  <div class="node-icon" :class="node.type">
                    <el-icon>{{ node.icon }}</el-icon>
                  </div>
                  <div class="node-info">
                    <h5>{{ node.title }}</h5>
                    <span class="node-time">{{ node.time }}</span>
                    <span class="blockchain-badge" v-if="node.blockchain">
                      <el-icon><Cpu /></el-icon>
                      已上链
                    </span>
                  </div>
                </div>
                <div class="node-arrow" v-if="index < traceGraph.nodes.length - 1">
                  <el-icon><ArrowRight /></el-icon>
                </div>
              </div>
            </div>
            <div class="graph-details" v-if="selectedGraphNode">
              <h4>节点详情</h4>
              <el-descriptions :column="2" border size="small">
                <el-descriptions-item label="环节名称">{{ selectedGraphNode.title }}</el-descriptions-item>
                <el-descriptions-item label="时间">{{ selectedGraphNode.time }}</el-descriptions-item>
                <el-descriptions-item label="负责人">{{ selectedGraphNode.operator }}</el-descriptions-item>
                <el-descriptions-item label="状态">{{ selectedGraphNode.status }}</el-descriptions-item>
                <el-descriptions-item label="详细信息" :span="2">{{ selectedGraphNode.description }}</el-descriptions-item>
              </el-descriptions>
              <div class="blockchain-info" v-if="selectedGraphNode.blockchain">
                <h5>区块链存证信息</h5>
                <div class="chain-data">
                  <div class="chain-item">
                    <span class="chain-label">区块高度</span>
                    <span class="chain-value">{{ selectedGraphNode.blockchain.height }}</span>
                  </div>
                  <div class="chain-item">
                    <span class="chain-label">交易哈希</span>
                    <span class="chain-value hash">{{ selectedGraphNode.blockchain.hash }}</span>
                  </div>
                  <div class="chain-item">
                    <span class="chain-label">上链时间</span>
                    <span class="chain-value">{{ selectedGraphNode.blockchain.time }}</span>
                  </div>
                </div>
              </div>
            </div>
          </div>
        </div>

        <!-- 溯源数据分析 -->
        <div class="panel-card">
          <div class="card-header">
            <span class="title">溯源数据分析</span>
            <div class="data-filters">
              <el-select v-model="dataFilter.time" size="small" style="width: 100px; margin-right: 10px">
                <el-option label="本月" value="month" />
                <el-option label="本季度" value="quarter" />
                <el-option label="本年" value="year" />
              </el-select>
              <el-select v-model="dataFilter.region" size="small" style="width: 120px">
                <el-option label="全部区域" value="all" />
                <el-option label="广州" value="guangzhou" />
                <el-option label="佛山" value="foshan" />
                <el-option label="肇庆" value="zhaoqing" />
              </el-select>
              <el-select v-model="dataFilter.product" size="small" style="width: 120px">
                <el-option label="全部产品" value="all" />
                <el-option label="生鱼" value="fish" />
                <el-option label="罗虾" value="shrimp" />
                <el-option label="其他" value="other" />
              </el-select>
            </div>
          </div>
          <div class="card-body">
            <div class="data-charts">
              <div class="chart-item">
                <h4>溯源类型分布</h4>
                <div ref="typeDistributionChart" class="chart-container"></div>
              </div>
              <div class="chart-item">
                <h4>区域溯源热力图</h4>
                <div ref="regionHeatmapChart" class="chart-container"></div>
              </div>
            </div>
          </div>
        </div>
      </div>

      <!-- 右侧区域 -->
      <div class="right-section">
        <!-- 问题产品召回 -->
        <div class="panel-card">
          <div class="card-header">
            <span class="title">问题产品召回</span>
            <el-button type="danger" size="small" @click="openRecallDialog">
              <el-icon><Bell /></el-icon>
              发起召回
            </el-button>
          </div>
          <div class="card-body">
            <div class="recall-list">
              <div class="recall-item" v-for="recall in recallList" :key="recall.id">
                <div class="recall-header">
                  <span class="recall-product">{{ recall.product }}</span>
                  <el-tag type="danger">{{ recall.status }}</el-tag>
                </div>
                <div class="recall-info">
                  <span class="recall-batch">{{ recall.batch }}</span>
                  <span class="recall-time">{{ recall.time }}</span>
                </div>
                <div class="recall-reason">{{ recall.reason }}</div>
                <el-button type="primary" size="small" @click="handleRecall(recall)">
                  处理
                </el-button>
              </div>
            </div>
          </div>
        </div>

        <!-- 公众端溯源入口 -->
        <div class="panel-card">
          <div class="card-header">
            <span class="title">公众端溯源入口</span>
          </div>
          <div class="card-body">
            <div class="public-portal">
              <div class="qr-code">
                <div class="qr-placeholder">
                  <el-icon class="qr-icon"><Grid /></el-icon>
                </div>
                <span class="qr-desc">公众扫码查询</span>
              </div>
              <div class="portal-info">
                <h4>溯源查询网址</h4>
                <span class="portal-url">https://trace.aquatic-products.com</span>
                <el-button type="info" size="small" @click="copyUrl">
                  <el-icon><DocumentCopy /></el-icon>
                  复制链接
                </el-button>
              </div>
            </div>
          </div>
        </div>

        <!-- 角色切换 -->
        <div class="panel-card">
          <div class="card-header">
            <span class="title">角色切换</span>
          </div>
          <div class="card-body">
            <div class="role-switcher">
              <div class="role-item" :class="{ active: currentRole === 'admin' }" @click="switchRole('admin')">
                <div class="role-icon admin">
                  <el-icon><Monitor /></el-icon>
                </div>
                <span class="role-name">监管端</span>
                <span class="role-desc">溯源监管</span>
              </div>
              <div class="role-item" :class="{ active: currentRole === 'farmer' }" @click="switchRole('farmer')">
                <div class="role-icon farmer">
                  <el-icon><Position /></el-icon>
                </div>
                <span class="role-name">养殖户端</span>
                <span class="role-desc">溯源管理</span>
              </div>
              <div class="role-item" :class="{ active: currentRole === 'public' }" @click="switchRole('public')">
                <div class="role-icon public">
                  <el-icon><User /></el-icon>
                </div>
                <span class="role-name">公众端</span>
                <span class="role-desc">扫码查询</span>
              </div>
            </div>
          </div>
        </div>
      </div>
    </div>

    <!-- 溯源查询结果 -->
    <div class="traceability-result" v-if="traceData">
      <div class="result-header">
        <el-button type="info" @click="backToOverview">
          <el-icon><ArrowLeft /></el-icon>
          返回概览
        </el-button>
        <h3>溯源查询结果</h3>
      </div>

      <div class="trace-header">
        <div class="qr-section">
          <div class="qr-code">
            <el-icon class="qr-icon"><Grid /></el-icon>
          </div>
          <div class="qr-info">
            <span class="trace-code">溯源码: {{ traceData.code }}</span>
            <span class="trace-status" :class="traceData.status">{{ traceData.statusText }}</span>
          </div>
        </div>
        <div class="product-info">
          <h4>{{ traceData.productName }}</h4>
          <div class="info-grid">
            <div class="info-item">
              <span class="label">养殖基地</span>
              <span class="value">{{ traceData.base }}</span>
            </div>
            <div class="info-item">
              <span class="label">养殖塘口</span>
              <span class="value">{{ traceData.pond }}</span>
            </div>
            <div class="info-item">
              <span class="label">养殖周期</span>
              <span class="value">{{ traceData.cycle }}</span>
            </div>
            <div class="info-item">
              <span class="label">检验状态</span>
              <span class="value success">{{ traceData.inspectStatus }}</span>
            </div>
          </div>
        </div>
      </div>

      <div class="trace-timeline">
        <h4>全程溯源信息</h4>
        <el-timeline>
          <el-timeline-item
            v-for="(step, index) in traceSteps"
            :key="index"
            :timestamp="step.time"
            placement="top"
            :type="step.type"
          >
            <div class="timeline-card">
              <h5>{{ step.title }}</h5>
              <div class="timeline-content">
                <div class="content-item" v-for="(value, key) in step.details" :key="key">
                  <span class="item-label">{{ key }}:</span>
                  <span class="item-value">{{ value }}</span>
                </div>
              </div>
            </div>
          </el-timeline-item>
        </el-timeline>
      </div>

      <div class="blockchain-info">
        <h4>区块链存证</h4>
        <div class="chain-data">
          <div class="chain-item">
            <span class="chain-label">区块高度</span>
            <span class="chain-value">{{ blockchain.height }}</span>
          </div>
          <div class="chain-item">
            <span class="chain-label">交易哈希</span>
            <span class="chain-value hash">{{ blockchain.hash }}</span>
          </div>
          <div class="chain-item">
            <span class="chain-label">上链时间</span>
            <span class="chain-value">{{ blockchain.time }}</span>
          </div>
        </div>
      </div>

      <div class="result-actions">
        <el-button type="primary">
          <el-icon><Download /></el-icon>
          导出溯源报告
        </el-button>
        <el-button type="success">
          <el-icon><CircleCheck /></el-icon>
          验证通过
        </el-button>
        <el-button type="danger" @click="reportIssue">
          <el-icon><Bell /></el-icon>
          报告问题
        </el-button>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted, onUnmounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import * as echarts from 'echarts'
import { 
  Search, Grid, Plus, Download, Upload, Link, Bell, 
  Cpu, ArrowLeft, Document, User, Monitor, Position,
  DocumentCopy, ArrowRight, Camera
} from '@element-plus/icons-vue'

// 基础变量
const searchCode = ref('')
const traceData = ref(null)
const blockchain = ref({
  height: '18,256,432',
  hash: '0x8f4d2c...3a9b1e',
  time: '2025-07-15 10:30:45'
})

// 核心指标
const coreMetrics = ref([
  {
    id: 1,
    label: '溯源覆盖率',
    value: '95%',
    trend: 2.1,
    description: '覆盖所有养殖基地和产品类型'
  },
  {
    id: 2,
    label: '区块链存证率',
    value: '100%',
    trend: 0,
    description: '所有溯源数据已上链存证'
  },
  {
    id: 3,
    label: '扫码量',
    value: '12,456',
    trend: 12,
    description: '消费者溯源查询次数'
  },
  {
    id: 4,
    label: '问题产品召回率',
    value: '0.3%',
    trend: -0.1,
    description: '问题产品及时召回率'
  }
])

// 概览统计
const overviewTimeRange = ref('30d')
const overviewStats = ref({
  scanCount: '12,456',
  productCount: '86',
  batchCount: '128',
  recallCount: '3'
})

// 溯源码管理
const recentBatches = ref([
  {
    id: 1,
    name: '生鱼批次20250701',
    code: 'AQ20250701001',
    count: 1000,
    date: '2025-07-01'
  },
  {
    id: 2,
    name: '罗虾批次20250630',
    code: 'AQ20250630002',
    count: 2000,
    date: '2025-06-30'
  },
  {
    id: 3,
    name: '生鱼批次20250628',
    code: 'AQ20250628003',
    count: 1500,
    date: '2025-06-28'
  }
])

// 全链条溯源图谱
const selectedProduct = ref('fish')
const selectedGraphNode = ref(null)
const traceGraph = ref({
  nodes: [
    {
      id: 1,
      title: '苗种繁育',
      type: 'seed',
      icon: 'Position',
      time: '2025-05-10',
      operator: '广东水产良种场',
      status: '已完成',
      description: '优质苗种繁育，符合国家良种标准',
      blockchain: {
        height: '18,256,432',
        hash: '0x8f4d2c...3a9b1e',
        time: '2025-05-10 14:30:45'
      }
    },
    {
      id: 2,
      title: '养殖过程',
      type: 'breeding',
      icon: 'Monitor',
      time: '2025-05-15至2025-07-10',
      operator: '恒兴南沙基地',
      status: '已完成',
      description: '标准化养殖管理，定期水质检测，病害防治',
      blockchain: {
        height: '18,256,433',
        hash: '0x9e5f3d...4b0c2f',
        time: '2025-07-10 10:15:30'
      }
    },
    {
      id: 3,
      title: '生产加工',
      type: 'processing',
      icon: 'Document',
      time: '2025-07-12',
      operator: '恒兴加工厂',
      status: '已完成',
      description: '严格按照食品安全标准加工，检验合格',
      blockchain: {
        height: '18,256,434',
        hash: '0xa76g4e...5c1d3g',
        time: '2025-07-12 16:45:15'
      }
    },
    {
      id: 4,
      title: '运输',
      type: 'transport',
      icon: 'Link',
      time: '2025-07-13',
      operator: '恒兴物流',
      status: '已完成',
      description: '冷链运输，温度监控，全程可追溯',
      blockchain: {
        height: '18,256,435',
        hash: '0xb87h5f...6d2e4h',
        time: '2025-07-13 08:20:00'
      }
    },
    {
      id: 5,
      title: '销售',
      type: 'sales',
      icon: 'User',
      time: '2025-07-14',
      operator: '广州某超市',
      status: '进行中',
      description: '正规商超销售，消费者可扫码溯源',
      blockchain: {
        height: '18,256,436',
        hash: '0xc98i6g...7e3f5i',
        time: '2025-07-14 09:30:00'
      }
    }
  ]
})

// 数据分析
const dataFilter = ref({
  time: 'month',
  region: 'all',
  product: 'all'
})

// 问题产品召回
const recallList = ref([
  {
    id: 1,
    product: '生鱼',
    batch: 'AQ20250620001',
    time: '2025-07-15',
    status: '召回中',
    reason: '药残检测轻微超标'
  },
  {
    id: 2,
    product: '罗虾',
    batch: 'AQ20250615002',
    time: '2025-07-10',
    status: '已完成',
    reason: '包装标识错误'
  }
])

// 角色切换
const currentRole = ref('admin')

// 溯源步骤
const traceSteps = ref([
  {
    time: '2025-07-15 08:00',
    title: '出塘检测',
    type: 'success',
    details: { '检测项目': '药残、重金属、微生物', '检测结果': '合格', '检测机构': '第三方检测中心' }
  },
  {
    time: '2025-07-10 14:00',
    title: '停药期管理',
    type: 'primary',
    details: { '停药时间': '2025-06-25', '停药天数': '14天', '合规状态': '符合标准' }
  },
  {
    time: '2025-06-20 09:00',
    title: '病害防治',
    type: 'warning',
    details: { '诊断结果': '细菌性肠炎', '用药名称': '恩诺沙星', '用药量': '50g/亩' }
  },
  {
    time: '2025-05-15 10:00',
    title: '苗种投放',
    type: 'primary',
    details: { '苗种来源': '广东水产良种场', '投放数量': '5000尾', '苗种规格': '5-6cm' }
  },
  {
    time: '2025-05-10 14:00',
    title: '塘口准备',
    type: 'info',
    details: { '清塘消毒': '生石灰100kg/亩', '水质检测': '合格', '设备检查': '正常' }
  }
])

// 图表引用
const scanTrendChart = ref(null)
const typeDistributionChart = ref(null)
const regionHeatmapChart = ref(null)

// 方法
const search = () => {
  if (!searchCode.value) {
    ElMessage.warning('请输入溯源码')
    return
  }
  
  traceData.value = {
    code: searchCode.value,
    productName: '生鱼（黑鱼）',
    base: '恒兴南沙基地',
    pond: '1号塘',
    cycle: '60天',
    inspectStatus: '检验合格',
    status: 'verified',
    statusText: '已验证'
  }
  
  ElMessage.success('查询成功')
}

const scanCode = () => {
  ElMessage.info('扫码查询功能开发中，请使用手动输入')
}

const backToOverview = () => {
  traceData.value = null
  searchCode.value = ''
}

const generateCode = () => {
  ElMessage.info('溯源码生成功能开发中')
}

const batchTrace = () => {
  ElMessage.info('批量溯源功能开发中')
}

const openCodeGenerateDialog = () => {
  ElMessage.info('批量生成溯源码功能开发中')
}

const openRecallDialog = () => {
  ElMessage.info('发起召回功能开发中')
}

const handleRecall = (recall) => {
  ElMessage.info(`处理召回：${recall.product}`)
}

const copyUrl = () => {
  navigator.clipboard.writeText('https://trace.aquatic-products.com')
    .then(() => {
      ElMessage.success('链接已复制')
    })
    .catch(() => {
      ElMessage.error('复制失败')
    })
}

const switchRole = (role) => {
  currentRole.value = role
  ElMessage.success(`已切换到${role === 'admin' ? '监管端' : role === 'farmer' ? '养殖户端' : '公众端'}`)
}

const selectGraphNode = (node) => {
  selectedGraphNode.value = node
}

const reportIssue = () => {
  ElMessage.info('报告问题功能开发中')
}

// 图表初始化
const initCharts = () => {
  // 扫码趋势图
  if (scanTrendChart.value) {
    const chart = echarts.init(scanTrendChart.value)
    const option = {
      tooltip: {
        trigger: 'axis'
      },
      grid: {
        left: '3%',
        right: '4%',
        bottom: '3%',
        containLabel: true
      },
      xAxis: {
        type: 'category',
        boundaryGap: false,
        data: ['7/1', '7/5', '7/10', '7/15', '7/20', '7/25', '7/30'],
        axisLine: {
          lineStyle: {
            color: '#909399'
          }
        },
        axisLabel: {
          color: '#c0c4cc'
        }
      },
      yAxis: {
        type: 'value',
        axisLine: {
          lineStyle: {
            color: '#909399'
          }
        },
        axisLabel: {
          color: '#c0c4cc'
        },
        splitLine: {
          lineStyle: {
            color: 'rgba(64, 158, 255, 0.1)'
          }
        }
      },
      series: [
        {
          name: '扫码量',
          type: 'line',
          stack: 'Total',
          data: [120, 132, 101, 134, 90, 230, 210],
          lineStyle: {
            color: '#409EFF'
          },
          areaStyle: {
            color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
              { offset: 0, color: 'rgba(64, 158, 255, 0.5)' },
              { offset: 1, color: 'rgba(64, 158, 255, 0.1)' }
            ])
          }
        }
      ]
    }
    chart.setOption(option)
  }

  // 溯源类型分布图
  if (typeDistributionChart.value) {
    const chart = echarts.init(typeDistributionChart.value)
    const option = {
      tooltip: {
        trigger: 'item'
      },
      legend: {
        orient: 'vertical',
        left: 'left',
        textStyle: {
          color: '#c0c4cc'
        }
      },
      series: [
        {
          name: '溯源类型',
          type: 'pie',
          radius: '50%',
          data: [
            { value: 35, name: '苗种' },
            { value: 45, name: '养殖' },
            { value: 15, name: '加工' },
            { value: 5, name: '销售' }
          ],
          emphasis: {
            itemStyle: {
              shadowBlur: 10,
              shadowOffsetX: 0,
              shadowColor: 'rgba(0, 0, 0, 0.5)'
            }
          },
          itemStyle: {
            color: function(params) {
              const colors = ['#409EFF', '#67C23A', '#E6A23C', '#F56C6C']
              return colors[params.dataIndex]
            }
          }
        }
      ]
    }
    chart.setOption(option)
  }

  // 区域溯源热力图
  if (regionHeatmapChart.value) {
    const chart = echarts.init(regionHeatmapChart.value)
    const option = {
      tooltip: {
        position: 'top'
      },
      grid: {
        height: '50%',
        top: '10%'
      },
      xAxis: {
        type: 'category',
        data: ['广州', '佛山', '肇庆', '东莞', '深圳'],
        splitArea: {
          show: true
        },
        axisLine: {
          lineStyle: {
            color: '#909399'
          }
        },
        axisLabel: {
          color: '#c0c4cc'
        }
      },
      yAxis: {
        type: 'category',
        data: ['南沙区', '顺德区', '端州区', '塘厦镇', '宝安区'],
        splitArea: {
          show: true
        },
        axisLine: {
          lineStyle: {
            color: '#909399'
          }
        },
        axisLabel: {
          color: '#c0c4cc'
        }
      },
      visualMap: {
        min: 0,
        max: 100,
        calculable: true,
        orient: 'horizontal',
        left: 'center',
        bottom: '5%',
        inRange: {
          color: ['#e0f2ff', '#409EFF', '#0050b3']
        }
      },
      series: [
        {
          name: '溯源覆盖率',
          type: 'heatmap',
          data: [
            [0, 0, 95], [0, 1, 85], [0, 2, 75], [0, 3, 80], [0, 4, 70],
            [1, 0, 90], [1, 1, 95], [1, 2, 85], [1, 3, 80], [1, 4, 75],
            [2, 0, 85], [2, 1, 80], [2, 2, 90], [2, 3, 75], [2, 4, 70],
            [3, 0, 80], [3, 1, 75], [3, 2, 85], [3, 3, 90], [3, 4, 85],
            [4, 0, 75], [4, 1, 80], [4, 2, 85], [4, 3, 80], [4, 4, 90]
          ],
          label: {
            show: true,
            color: '#fff'
          },
          emphasis: {
            itemStyle: {
              shadowBlur: 10,
              shadowColor: 'rgba(0, 0, 0, 0.5)'
            }
          }
        }
      ]
    }
    chart.setOption(option)
  }
}

// 生命周期
onMounted(() => {
  setTimeout(() => {
    initCharts()
  }, 100)
})

onUnmounted(() => {
  // 销毁图表实例
  if (scanTrendChart.value) {
    echarts.dispose(scanTrendChart.value)
  }
  if (typeDistributionChart.value) {
    echarts.dispose(typeDistributionChart.value)
  }
  if (regionHeatmapChart.value) {
    echarts.dispose(regionHeatmapChart.value)
  }
})
</script>

<style lang="scss" scoped>
.traceability-page {
  width: 100%;
  height: 100%;
  display: flex;
  flex-direction: column;
  gap: 16px;
  overflow: hidden;
  background: #0a1929;
}

/* 页面头部 */
.page-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 16px 20px;
  background: rgba(13, 35, 57, 0.95);
  border: 1px solid rgba(64, 158, 255, 0.3);
  border-radius: 10px;
  box-shadow: 0 4px 16px rgba(0, 0, 0, 0.3);
  
  .header-title {
    h2 {
      font-size: 20px;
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
    align-items: center;
    gap: 16px;
    
    .search-container {
      display: flex;
      gap: 12px;
    }
  }
}

/* 核心指标概览 */
.core-metrics {
  display: flex;
  gap: 16px;
  padding: 0 20px;
  
  .metric-card {
    flex: 1;
    padding: 20px;
    background: rgba(13, 35, 57, 0.95);
    border: 1px solid rgba(64, 158, 255, 0.3);
    border-radius: 10px;
    box-shadow: 0 4px 16px rgba(0, 0, 0, 0.2);
    transition: all 0.3s ease;
    
    &:hover {
      transform: translateY(-2px);
      box-shadow: 0 8px 24px rgba(64, 158, 255, 0.2);
    }
    
    .metric-header {
      display: flex;
      justify-content: space-between;
      align-items: center;
      margin-bottom: 12px;
      
      .metric-label {
        font-size: 13px;
        color: #909399;
      }
      
      .metric-trend {
        font-size: 12px;
        font-weight: 600;
        
        &.up {
          color: #67C23A;
        }
        
        &.down {
          color: #F56C6C;
        }
      }
    }
    
    .metric-value {
      font-size: 24px;
      font-weight: 600;
      color: #fff;
      margin-bottom: 8px;
    }
    
    .metric-desc {
      font-size: 12px;
      color: #c0c4cc;
    }
  }
}

/* 主体内容区域 */
.page-body {
  flex: 1;
  display: flex;
  gap: 16px;
  padding: 0 20px 20px;
  overflow: hidden;
  
  .left-section {
    width: 380px;
    flex-shrink: 0;
    display: flex;
    flex-direction: column;
    gap: 16px;
    overflow: auto;
  }
  
  .center-section {
    flex: 1;
    display: flex;
    flex-direction: column;
    gap: 16px;
    overflow: auto;
  }
  
  .right-section {
    width: 320px;
    flex-shrink: 0;
    display: flex;
    flex-direction: column;
    gap: 16px;
    overflow: auto;
  }
}

/* 响应式布局 */
@media screen and (max-width: 1400px) {
  .page-body {
    flex-direction: column;
    
    .left-section,
    .center-section,
    .right-section {
      width: 100%;
      max-height: 500px;
    }
  }
  
  .core-metrics {
    flex-wrap: wrap;
    
    .metric-card {
      flex: 1 1 48%;
      min-width: 250px;
    }
  }
}

@media screen and (max-width: 768px) {
  .page-header {
    flex-direction: column;
    align-items: stretch;
    gap: 16px;
    
    .header-actions {
      flex-direction: column;
      align-items: stretch;
      
      .search-container {
        flex-direction: column;
        
        .el-input {
          width: 100% !important;
        }
      }
    }
  }
  
  .core-metrics {
    .metric-card {
      flex: 1 1 100%;
    }
  }
  
  .trace-graph {
    flex-direction: column;
    align-items: stretch;
    
    .graph-node {
      flex-direction: column;
      align-items: stretch;
      
      .node-arrow {
        transform: rotate(90deg);
        margin: 12px 0;
        align-self: center;
      }
    }
  }
  
  .data-charts {
    flex-direction: column;
    
    .chart-item {
      width: 100%;
    }
  }
  
  .trace-timeline {
    .info-grid {
      grid-template-columns: repeat(2, 1fr);
    }
  }
}

/* 面板卡片 */
.panel-card {
  background: rgba(13, 35, 57, 0.95);
  border: 1px solid rgba(64, 158, 255, 0.3);
  border-radius: 10px;
  box-shadow: 0 4px 16px rgba(0, 0, 0, 0.2);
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
    padding: 16px 20px;
    border-bottom: 1px solid rgba(64, 158, 255, 0.15);
    
    .title {
      font-size: 14px;
      font-weight: 600;
      color: #fff;
    }
  }
  
  .card-body {
    flex: 1;
    padding: 20px;
    overflow: auto;
  }
}

/* 溯源概览 */
.overview-stats {
  display: flex;
  gap: 16px;
  margin-bottom: 20px;
  
  .stat-item {
    flex: 1;
    text-align: center;
    padding: 16px;
    background: rgba(64, 158, 255, 0.05);
    border-radius: 8px;
    
    .stat-value {
      display: block;
      font-size: 18px;
      font-weight: 600;
      color: #409EFF;
      margin-bottom: 4px;
    }
    
    .stat-label {
      font-size: 12px;
      color: #909399;
    }
  }
}

.scan-trend {
  h4 {
    font-size: 14px;
    color: #fff;
    margin: 0 0 16px 0;
    padding-left: 10px;
    border-left: 3px solid #409EFF;
  }
  
  .chart-container {
    width: 100%;
    height: 200px;
    background: rgba(0, 0, 0, 0.2);
    border-radius: 8px;
  }
}

/* 溯源码管理 */
.code-management {
  .code-actions {
    display: flex;
    gap: 12px;
    margin-bottom: 20px;
  }
  
  .recent-batches {
    h5 {
      font-size: 13px;
      color: #909399;
      margin: 0 0 12px 0;
    }
    
    .batch-item {
      padding: 12px;
      background: rgba(64, 158, 255, 0.05);
      border-radius: 6px;
      margin-bottom: 8px;
      
      .batch-info {
        display: flex;
        justify-content: space-between;
        margin-bottom: 4px;
        
        .batch-name {
          font-size: 13px;
          color: #fff;
          font-weight: 500;
        }
        
        .batch-code {
          font-size: 11px;
          color: #909399;
        }
      }
      
      .batch-meta {
        display: flex;
        justify-content: space-between;
        font-size: 11px;
        color: #909399;
      }
    }
  }
}

/* 全链条溯源图谱 */
.trace-graph {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 24px;
  padding: 20px;
  background: rgba(0, 0, 0, 0.2);
  border-radius: 10px;
  
  .graph-node {
    display: flex;
    align-items: center;
    gap: 12px;
    
    .node-content {
      display: flex;
      align-items: center;
      gap: 12px;
      padding: 16px;
      background: rgba(13, 35, 57, 0.8);
      border: 1px solid rgba(64, 158, 255, 0.3);
      border-radius: 8px;
      cursor: pointer;
      transition: all 0.3s ease;
      
      &:hover {
        background: rgba(64, 158, 255, 0.15);
        border-color: rgba(64, 158, 255, 0.5);
      }
      
      .node-icon {
        width: 48px;
        height: 48px;
        border-radius: 50%;
        display: flex;
        align-items: center;
        justify-content: center;
        flex-shrink: 0;
        
        .el-icon {
          font-size: 24px;
          color: #fff;
        }
        
        &.seed {
          background: linear-gradient(135deg, #409EFF 0%, #66b1ff 100%);
        }
        
        &.breeding {
          background: linear-gradient(135deg, #67C23A 0%, #85ce61 100%);
        }
        
        &.processing {
          background: linear-gradient(135deg, #E6A23C 0%, #ebb563 100%);
        }
        
        &.transport {
          background: linear-gradient(135deg, #F56C6C 0%, #f78989 100%);
        }
        
        &.sales {
          background: linear-gradient(135deg, #909399 0%, #a6a9ad 100%);
        }
      }
      
      .node-info {
        flex: 1;
        min-width: 0;
        
        h5 {
          font-size: 14px;
          color: #fff;
          margin: 0 0 4px 0;
        }
        
        .node-time {
          display: block;
          font-size: 12px;
          color: #909399;
          margin-bottom: 4px;
        }
        
        .blockchain-badge {
          display: inline-flex;
          align-items: center;
          gap: 4px;
          font-size: 11px;
          color: #409EFF;
          padding: 2px 8px;
          background: rgba(64, 158, 255, 0.1);
          border-radius: 12px;
        }
      }
    }
    
    .node-arrow {
      color: rgba(64, 158, 255, 0.4);
      font-size: 20px;
    }
  }
}

.graph-details {
  padding: 20px;
  background: rgba(0, 0, 0, 0.2);
  border-radius: 10px;
  
  h4 {
    font-size: 14px;
    color: #fff;
    margin: 0 0 16px 0;
  }
  
  .blockchain-info {
    margin-top: 16px;
    
    h5 {
      font-size: 13px;
      color: #909399;
      margin: 0 0 12px 0;
    }
  }
}

/* 数据分析 */
.data-charts {
  display: flex;
  gap: 20px;
  
  .chart-item {
    flex: 1;
    
    h4 {
      font-size: 14px;
      color: #fff;
      margin: 0 0 16px 0;
      padding-left: 10px;
      border-left: 3px solid #409EFF;
    }
    
    .chart-container {
      width: 100%;
      height: 250px;
      background: rgba(0, 0, 0, 0.2);
      border-radius: 8px;
    }
  }
}

/* 问题产品召回 */
.recall-list {
  .recall-item {
    padding: 16px;
    background: rgba(64, 158, 255, 0.05);
    border: 1px solid rgba(245, 108, 108, 0.2);
    border-radius: 8px;
    margin-bottom: 12px;
    
    .recall-header {
      display: flex;
      justify-content: space-between;
      align-items: center;
      margin-bottom: 8px;
      
      .recall-product {
        font-size: 14px;
        color: #fff;
        font-weight: 500;
      }
    }
    
    .recall-info {
      display: flex;
      justify-content: space-between;
      font-size: 12px;
      color: #909399;
      margin-bottom: 8px;
    }
    
    .recall-reason {
      font-size: 12px;
      color: #c0c4cc;
      margin-bottom: 12px;
      line-height: 1.4;
    }
  }
}

/* 公众端溯源入口 */
.public-portal {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 20px;
  
  .qr-code {
    display: flex;
    flex-direction: column;
    align-items: center;
    gap: 12px;
    
    .qr-placeholder {
      width: 120px;
      height: 120px;
      background: #fff;
      border-radius: 8px;
      display: flex;
      align-items: center;
      justify-content: center;
      
      .qr-icon {
        font-size: 80px;
        color: #409EFF;
      }
    }
    
    .qr-desc {
      font-size: 12px;
      color: #909399;
    }
  }
  
  .portal-info {
    width: 100%;
    text-align: center;
    
    h4 {
      font-size: 13px;
      color: #909399;
      margin: 0 0 12px 0;
    }
    
    .portal-url {
      display: block;
      font-size: 12px;
      color: #409EFF;
      margin-bottom: 12px;
      word-break: break-all;
    }
  }
}

/* 角色切换 */
.role-switcher {
  display: flex;
  flex-direction: column;
  gap: 12px;
  
  .role-item {
    display: flex;
    align-items: center;
    gap: 12px;
    padding: 12px;
    background: rgba(64, 158, 255, 0.05);
    border: 1px solid rgba(64, 158, 255, 0.15);
    border-radius: 8px;
    cursor: pointer;
    transition: all 0.3s ease;
    
    &:hover, &.active {
      background: rgba(64, 158, 255, 0.15);
      border-color: rgba(64, 158, 255, 0.4);
    }
    
    .role-icon {
      width: 36px;
      height: 36px;
      border-radius: 50%;
      display: flex;
      align-items: center;
      justify-content: center;
      
      .el-icon {
        font-size: 18px;
        color: #fff;
      }
      
      &.admin {
        background: linear-gradient(135deg, #409EFF 0%, #66b1ff 100%);
      }
      
      &.farmer {
        background: linear-gradient(135deg, #67C23A 0%, #85ce61 100%);
      }
      
      &.public {
        background: linear-gradient(135deg, #909399 0%, #a6a9ad 100%);
      }
    }
    
    .role-name {
      font-size: 13px;
      color: #fff;
      font-weight: 500;
    }
    
    .role-desc {
      font-size: 11px;
      color: #909399;
    }
  }
}

/* 溯源查询结果 */
.traceability-result {
  flex: 1;
  display: flex;
  flex-direction: column;
  gap: 16px;
  padding: 0 20px 20px;
  overflow: auto;
  
  .result-header {
    display: flex;
    align-items: center;
    gap: 16px;
    margin-bottom: 8px;
    
    h3 {
      font-size: 18px;
      color: #fff;
      margin: 0;
    }
  }
  
  .trace-header {
    display: flex;
    gap: 24px;
    padding: 20px;
    background: rgba(13, 35, 57, 0.95);
    border: 1px solid rgba(64, 158, 255, 0.3);
    border-radius: 10px;
    box-shadow: 0 4px 16px rgba(0, 0, 0, 0.2);
    
    .qr-section {
      display: flex;
      flex-direction: column;
      align-items: center;
      
      .qr-code {
        width: 120px;
        height: 120px;
        background: #fff;
        border-radius: 8px;
        display: flex;
        align-items: center;
        justify-content: center;
        margin-bottom: 12px;
        
        .qr-icon {
          font-size: 80px;
          color: #409EFF;
        }
      }
      
      .qr-info {
        text-align: center;
        
        .trace-code {
          display: block;
          font-size: 12px;
          color: #909399;
        }
        
        .trace-status {
          font-size: 12px;
          padding: 2px 8px;
          border-radius: 4px;
          margin-top: 4px;
          display: inline-block;
          
          &.verified {
            background: rgba(103, 194, 58, 0.2);
            color: #67C23A;
          }
        }
      }
    }
    
    .product-info {
      flex: 1;
      
      h4 {
        font-size: 18px;
        font-weight: 600;
        color: #fff;
        margin: 0 0 16px 0;
      }
      
      .info-grid {
        display: grid;
        grid-template-columns: repeat(4, 1fr);
        gap: 16px;
        
        .info-item {
          .label {
            display: block;
            font-size: 12px;
            color: #909399;
            margin-bottom: 4px;
          }
          
          .value {
            font-size: 14px;
            color: #fff;
            
            &.success {
              color: #67C23A;
            }
          }
        }
      }
    }
  }
  
  .trace-timeline, .blockchain-info {
    padding: 20px;
    background: rgba(13, 35, 57, 0.95);
    border: 1px solid rgba(64, 158, 255, 0.3);
    border-radius: 10px;
    box-shadow: 0 4px 16px rgba(0, 0, 0, 0.2);
    
    h4 {
      font-size: 14px;
      color: #fff;
      margin: 0 0 16px 0;
      padding-left: 10px;
      border-left: 3px solid #409EFF;
    }
  }
  
  .timeline-card {
    h5 {
      font-size: 14px;
      color: #fff;
      margin: 0 0 10px 0;
    }
    
    .timeline-content {
      display: grid;
      grid-template-columns: repeat(3, 1fr);
      gap: 10px;
      
      .content-item {
        padding: 8px 12px;
        background: rgba(64, 158, 255, 0.05);
        border-radius: 4px;
        
        .item-label {
          font-size: 11px;
          color: #909399;
        }
        
        .item-value {
          display: block;
          font-size: 12px;
          color: #c0c4cc;
          margin-top: 2px;
        }
      }
    }
  }
  
  .chain-data {
    display: flex;
    gap: 24px;
    
    .chain-item {
      flex: 1;
      padding: 12px;
      background: rgba(64, 158, 255, 0.05);
      border-radius: 6px;
      
      .chain-label {
        display: block;
        font-size: 12px;
        color: #909399;
      }
      
      .chain-value {
        display: block;
        font-size: 14px;
        color: #409EFF;
        margin-top: 4px;
        
        &.hash {
          font-family: monospace;
          font-size: 12px;
        }
      }
    }
  }
  
  .result-actions {
    display: flex;
    gap: 12px;
    justify-content: flex-end;
    margin-top: 8px;
  }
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
  .core-metrics {
    flex-wrap: wrap;
    
    .metric-card {
      width: calc(50% - 8px);
    }
  }
  
  .page-body {
    flex-direction: column;
    overflow: auto;
    
    .left-section,
    .center-section,
    .right-section {
      width: 100%;
      max-height: none;
    }
  }
  
  .trace-graph {
    flex-wrap: wrap;
    gap: 16px;
    
    .graph-node {
      width: calc(50% - 8px);
      
      .node-content {
        flex-direction: column;
        text-align: center;
      }
      
      .node-arrow {
        display: none;
      }
    }
  }
  
  .data-charts {
    flex-direction: column;
    
    .chart-item {
      .chart-container {
        height: 300px;
      }
    }
  }
}

@media screen and (max-width: 768px) {
  .page-header {
    flex-direction: column;
    align-items: flex-start;
    gap: 16px;
    
    .header-actions {
      width: 100%;
      justify-content: space-between;
      
      .search-container {
        flex: 1;
        
        .el-input {
          flex: 1;
        }
      }
    }
  }
  
  .core-metrics {
    .metric-card {
      width: 100%;
    }
  }
  
  .trace-header {
    flex-direction: column;
    align-items: center;
    text-align: center;
    
    .product-info {
      .info-grid {
        grid-template-columns: repeat(2, 1fr);
      }
    }
  }
  
  .timeline-content {
    grid-template-columns: 1fr !important;
  }
  
  .chain-data {
    flex-direction: column;
  }
}
</style>
