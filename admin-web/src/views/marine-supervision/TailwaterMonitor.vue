<template>
  <div class="tailwater-monitor-container">
    <!-- 页面标题 -->
    <div class="page-header">
      <h2>{{ $route.meta.title }}</h2>
      <div class="header-actions">
        <el-button 
          type="primary" 
          @click="refreshData"
        >
          <el-icon><Refresh /></el-icon>
          刷新数据
        </el-button>
        <el-dropdown>
          <span class="el-dropdown-link">
            {{ userInfo.username }}
            <el-icon class="el-icon--right"><ArrowDown /></el-icon>
          </span>
          <template #dropdown>
            <el-dropdown-menu>
              <el-dropdown-item>
                <el-icon><InfoFilled /></el-icon>
                个人信息
              </el-dropdown-item>
              <el-dropdown-item>
                <el-icon><Lock /></el-icon>
                权限管理
              </el-dropdown-item>
              <el-dropdown-item divided>
                <el-icon><SwitchButton /></el-icon>
                退出登录
              </el-dropdown-item>
            </el-dropdown-menu>
          </template>
        </el-dropdown>
      </div>
    </div>
    
    <!-- 导航标签页 -->
    <div class="nav-tabs">
      <el-tabs v-model:active-name="activeTab" type="card">
        <el-tab-pane label="实时监测" name="realtime" />
        <el-tab-pane label="历史数据" name="history" />
        <el-tab-pane label="超标预警" name="warning" />
      </el-tabs>
    </div>
    
    <!-- 主要内容区域 -->
    <div class="main-content">
      <!-- 实时监测模块 -->
      <div v-if="activeTab === 'realtime'" class="realtime-section">
        <!-- 筛选条件 -->
        <el-card class="filter-card">
          <el-form :inline="true" class="filter-form">
            <el-form-item label="监测点">
              <el-select v-model="filterForm.monitorPoint" placeholder="请选择监测点">
                <el-option label="监测点A" value="pointA" />
                <el-option label="监测点B" value="pointB" />
                <el-option label="监测点C" value="pointC" />
                <el-option label="监测点D" value="pointD" />
              </el-select>
            </el-form-item>
            
            <el-form-item>
              <el-button type="primary" @click="handleQuery">查询</el-button>
              <el-button @click="handleReset">重置</el-button>
            </el-form-item>
          </el-form>
        </el-card>
        
        <!-- 实时指标卡片 -->
        <div class="metrics-section">
          <el-card class="metrics-card">
            <div class="metrics-content">
              <div class="metric-item" v-for="(metric, index) in realtimeMetrics" :key="index">
                <div class="metric-value" :class="metric.status">
                  {{ metric.value }}
                </div>
                <div class="metric-label">{{ metric.name }}</div>
                <div class="metric-unit">{{ metric.unit }}</div>
                <div class="metric-threshold">标准范围: {{ metric.min }}-{{ metric.max }}</div>
              </div>
            </div>
          </el-card>
        </div>
        
        <!-- 实时趋势图表 -->
        <div class="visualization-section">
          <div class="row">
            <div class="col-6">
              <el-card class="chart-card">
                <template #header>
                  <div class="card-header">
                    <span>pH值变化趋势</span>
                  </div>
                </template>
                <div class="chart-container">
                  <div id="phTrendChart" ref="phTrendChartRef"></div>
                </div>
              </el-card>
            </div>
            <div class="col-6">
              <el-card class="chart-card">
                <template #header>
                  <div class="card-header">
                    <span>溶解氧变化趋势</span>
                  </div>
                </template>
                <div class="chart-container">
                  <div id="doTrendChart" ref="doTrendChartRef"></div>
                </div>
              </el-card>
            </div>
          </div>
          <div class="row">
            <div class="col-6">
              <el-card class="chart-card">
                <template #header>
                  <div class="card-header">
                    <span>浊度变化趋势</span>
                  </div>
                </template>
                <div class="chart-container">
                  <div id="turbidityTrendChart" ref="turbidityTrendChartRef"></div>
                </div>
              </el-card>
            </div>
            <div class="col-6">
            <el-card class="chart-card">
              <template #header>
                <div class="card-header">
                  <span>COD变化趋势</span>
                </div>
              </template>
              <div class="chart-container">
                <div id="codTrendChart" ref="codTrendChartRef"></div>
              </div>
            </el-card>
          </div>
        </div>
        <div class="row">
          <div class="col-6">
            <el-card class="chart-card">
              <template #header>
                <div class="card-header">
                  <span>氨氮变化趋势</span>
                </div>
              </template>
              <div class="chart-container">
                <div id="ammoniaTrendChart" ref="ammoniaTrendChartRef"></div>
              </div>
            </el-card>
          </div>
          <div class="col-6">
            <el-card class="chart-card">
              <template #header>
                <div class="card-header">
                  <span>总磷变化趋势</span>
                </div>
              </template>
              <div class="chart-container">
                <div id="totalPhosphorusTrendChart" ref="totalPhosphorusTrendChartRef"></div>
              </div>
            </el-card>
          </div>
        </div>
      </div>
      </div>
      
      <!-- 历史数据模块 -->
      <div v-if="activeTab === 'history'" class="history-section">
        <!-- 筛选条件 -->
        <el-card class="filter-card">
          <el-form :inline="true" class="filter-form">
            <el-form-item label="监测点">
              <el-select v-model="historyFilter.monitorPoint" placeholder="请选择监测点">
                <el-option label="监测点A" value="pointA" />
                <el-option label="监测点B" value="pointB" />
                <el-option label="监测点C" value="pointC" />
                <el-option label="监测点D" value="pointD" />
              </el-select>
            </el-form-item>
            
            <el-form-item label="指标类型">
              <el-select v-model="historyFilter.metricType" placeholder="请选择指标类型">
                <el-option label="pH值" value="ph" />
                <el-option label="溶解氧" value="do" />
                <el-option label="浊度" value="turbidity" />
                <el-option label="COD" value="cod" />
                <el-option label="氨氮" value="ammonia" />
                <el-option label="总磷" value="totalPhosphorus" />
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
              <el-button type="primary" @click="queryHistoryData">查询</el-button>
              <el-button @click="resetHistoryFilter">重置</el-button>
              <el-button type="success" @click="handleExport">导出数据</el-button>
            </el-form-item>
          </el-form>
        </el-card>
        
        <!-- 历史趋势图表 -->
        <div class="history-chart-section">
          <el-card class="chart-card">
            <template #header>
              <div class="card-header">
                <span>历史数据趋势</span>
              </div>
            </template>
            <div class="chart-container">
              <div id="historyTrendChart" ref="historyTrendChartRef"></div>
            </div>
          </el-card>
        </div>
        
        <!-- 历史数据表格 -->
        <div class="history-table-section">
          <el-card class="table-card">
            <el-table :data="historyData" stripe style="width: 100%">
              <el-table-column prop="time" label="时间" width="180" />
              <el-table-column prop="ph" label="pH值" width="100" />
              <el-table-column prop="do" label="溶解氧(mg/L)" width="120" />
              <el-table-column prop="turbidity" label="浊度(NTU)" width="100" />
              <el-table-column prop="cod" label="COD(mg/L)" width="100" />
              <el-table-column prop="ammonia" label="氨氮(mg/L)" width="120" />
              <el-table-column prop="totalPhosphorus" label="总磷(mg/L)" width="120" />
              <el-table-column prop="status" label="状态" width="100">
                <template #default="scope">
                  <el-tag :type="scope.row.status === '正常' ? 'success' : 'danger'">{{ scope.row.status }}</el-tag>
                </template>
              </el-table-column>
            </el-table>
            
            <!-- 分页 -->
            <div class="pagination-container">
              <el-pagination
                v-model:current-page="historyPageInfo.currentPage"
                v-model:page-size="historyPageInfo.pageSize"
                :page-sizes="[10, 20, 30]"
                layout="total, sizes, prev, pager, next, jumper"
                :total="historyPageInfo.total"
                @size-change="handleHistorySizeChange"
                @current-change="handleHistoryCurrentChange"
              />
            </div>
          </el-card>
        </div>
      </div>
      
      <!-- 超标预警模块 -->
      <div v-if="activeTab === 'warning'" class="warning-section">
        <el-card class="warning-card">
          <template #header>
            <div class="card-header">
              <span>超标预警记录</span>
              <el-select v-model="warningFilter.status" placeholder="选择状态" size="small">
                <el-option label="全部" value="all" />
                <el-option label="未处理" value="pending" />
                <el-option label="已处理" value="processed" />
              </el-select>
            </div>
          </template>
          <div class="warning-content">
            <el-timeline>
              <el-timeline-item
                v-for="(warning, index) in warningList"
                :key="index"
                :type="warning.severity === '严重' ? 'danger' : 'warning'"
                :timestamp="warning.time"
              >
                <div class="warning-item">
                  <div class="warning-title">{{ warning.title }}</div>
                  <div class="warning-content">{{ warning.content }}</div>
                  <div class="warning-actions" v-if="warning.status === 'pending'">
                    <el-button type="primary" size="small" @click="handleWarningProcess(warning)">处理</el-button>
                  </div>
                  <div class="warning-processed" v-else>
                    <el-tag type="success">已处理</el-tag>
                  </div>
                </div>
              </el-timeline-item>
            </el-timeline>
          </div>
        </el-card>
      </div>
    </div>
    
    <!-- 页脚 -->
    <div class="page-footer">
      <div class="footer-content">
        <p>数据更新时间: {{ lastUpdateTime }}</p>
        <p>福建宁德智慧水产养殖综合管理系统 © 2026</p>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import * as echarts from 'echarts'
import request from '@/utils/request'

import { ElMessage } from 'element-plus'
import { Refresh, ArrowDown, InfoFilled, Lock, SwitchButton } from '@element-plus/icons-vue'

// 当前激活的标签页
const activeTab = ref('realtime')

// 用户信息
const userInfo = ref(JSON.parse(localStorage.getItem('userInfo')) || { username: 'admin' })

// 筛选条件
const filterForm = reactive({
  monitorPoint: ''
})

// 历史数据筛选条件
const historyFilter = reactive({
  monitorPoint: '',
  metricType: '',
  dateRange: []
})

// 实时指标数据
const realtimeMetrics = ref([
  { name: 'pH值', value: 7.8, unit: '', min: 6.5, max: 8.5, status: 'normal' },
  { name: '溶解氧', value: 4.2, unit: 'mg/L', min: 5.0, max: 10.0, status: 'warning' },
  { name: '浊度', value: 15.3, unit: 'NTU', min: 0, max: 20, status: 'normal' },
  { name: 'COD', value: 85.6, unit: 'mg/L', min: 0, max: 100, status: 'normal' },
  { name: '氨氮', value: 0.8, unit: 'mg/L', min: 0, max: 1.0, status: 'normal' },
  { name: '总磷', value: 0.35, unit: 'mg/L', min: 0, max: 0.3, status: 'danger' }
])

// 历史数据
const historyData = ref([])
const historyPageInfo = reactive({
  currentPage: 1,
  pageSize: 10,
  total: 0
})

// 预警列表
const warningList = ref([
  { id: 1, title: '溶解氧超标警告', content: '监测点A溶解氧值为3.8mg/L，低于标准值5.0mg/L', time: '2026-01-14 10:30:00', severity: '警告', status: 'pending' },
  { id: 2, title: '总磷严重超标', content: '监测点B总磷值为0.45mg/L，高于标准值0.3mg/L', time: '2026-01-14 09:15:00', severity: '严重', status: 'processed' },
  { id: 3, title: 'pH值异常', content: '监测点CpH值为6.2，低于标准值6.5', time: '2026-01-14 08:45:00', severity: '警告', status: 'processed' }
])

// 预警筛选条件
const warningFilter = ref('all')

// 图表引用
const phTrendChartRef = ref(null)
const doTrendChartRef = ref(null)
const turbidityTrendChartRef = ref(null)
const codTrendChartRef = ref(null)
const ammoniaTrendChartRef = ref(null)
const totalPhosphorusTrendChartRef = ref(null)
const historyTrendChartRef = ref(null)

let phTrendChart = null
let doTrendChart = null
let turbidityTrendChart = null
let codTrendChart = null
let ammoniaTrendChart = null
let totalPhosphorusTrendChart = null
let historyTrendChart = null

// 最后更新时间
const lastUpdateTime = ref(new Date().toLocaleString())

// 初始化
onMounted(() => {
  // 初始化数据
  initData()
  // 初始化图表
  initCharts()
  // 启动实时数据更新
  startRealtimeUpdate()
})

// 初始化数据
const initData = async () => {
  try {
    // 获取实时数据
    await getRealtimeData()
    // 获取历史数据
    await getHistoryData()
    // 获取预警信息
    await getWarningInfo()
  } catch (error) {
    console.error('初始化数据失败:', error)
  }
}

// 获取实时数据
const getRealtimeData = async () => {
  try {
    // 保留7位小数的函数
    const toFixed7 = (num) => {
      return parseFloat(num.toFixed(7))
    }
    
    // 模拟数据更新，统一保留7位小数
    realtimeMetrics.value = [
      { name: 'pH值', value: toFixed7(7.8 + Math.random() * 0.5 - 0.25), unit: '', min: 6.5, max: 8.5, status: 'normal' },
      { name: '溶解氧', value: toFixed7(4.2 + Math.random() * 0.8 - 0.4), unit: 'mg/L', min: 5.0, max: 10.0, status: 'warning' },
      { name: '浊度', value: toFixed7(15.3 + Math.random() * 3 - 1.5), unit: 'NTU', min: 0, max: 20, status: 'normal' },
      { name: 'COD', value: toFixed7(85.6 + Math.random() * 10 - 5), unit: 'mg/L', min: 0, max: 100, status: 'normal' },
      { name: '氨氮', value: toFixed7(0.8 + Math.random() * 0.2 - 0.1), unit: 'mg/L', min: 0, max: 1.0, status: 'normal' },
      { name: '总磷', value: toFixed7(0.35 + Math.random() * 0.1 - 0.05), unit: 'mg/L', min: 0, max: 0.5, status: 'danger' }
    ]
    
    // 更新指标状态
    realtimeMetrics.value.forEach(metric => {
      if (metric.value < metric.min || metric.value > metric.max) {
        metric.status = 'danger'
      } else if (metric.value < metric.min + (metric.max - metric.min) * 0.1 || metric.value > metric.max - (metric.max - metric.min) * 0.1) {
        metric.status = 'warning'
      } else {
        metric.status = 'normal'
      }
    })
    
    // 更新图表数据
    updateRealtimeCharts()
    lastUpdateTime.value = new Date().toLocaleString()
  } catch (error) {
    console.error('获取实时数据失败:', error)
  }
}

// 获取历史数据
const getHistoryData = async () => {
  try {
    // 保留7位小数的函数
    const toFixed7 = (num) => {
      return parseFloat(num.toFixed(7))
    }
    
    // 模拟历史数据，统一保留7位小数
    const mockData = []
    const now = new Date()
    for (let i = 0; i < 30; i++) {
      const time = new Date(now.getTime() - i * 60 * 60 * 1000)
      mockData.push({
        time: time.toLocaleString(),
        ph: toFixed7(7.8 + Math.random() * 0.5 - 0.25),
        do: toFixed7(5.2 + Math.random() * 2 - 1),
        turbidity: toFixed7(10 + Math.random() * 10),
        cod: toFixed7(70 + Math.random() * 30),
        ammonia: toFixed7(0.5 + Math.random() * 0.6),
        totalPhosphorus: toFixed7(0.2 + Math.random() * 0.3),
        status: Math.random() > 0.8 ? '异常' : '正常'
      })
    }
    historyData.value = mockData.reverse()
    historyPageInfo.total = mockData.length
  } catch (error) {
    console.error('获取历史数据失败:', error)
  }
}

// 获取预警信息
const getWarningInfo = async () => {
  try {
    // 模拟预警数据
    warningList.value = [
      { id: 1, title: '溶解氧超标警告', content: '监测点A溶解氧值为3.8mg/L，低于标准值5.0mg/L', time: '2026-01-14 10:30:00', severity: '警告', status: 'pending' },
      { id: 2, title: '总磷严重超标', content: '监测点B总磷值为0.45mg/L，高于标准值0.3mg/L', time: '2026-01-14 09:15:00', severity: '严重', status: 'processed' },
      { id: 3, title: 'pH值异常', content: '监测点CpH值为6.2，低于标准值6.5', time: '2026-01-14 08:45:00', severity: '警告', status: 'processed' }
    ]
  } catch (error) {
    console.error('获取预警信息失败:', error)
  }
}

// 初始化图表
const initCharts = () => {
  // pH值趋势图
  if (phTrendChartRef.value) {
    phTrendChart = echarts.init(phTrendChartRef.value)
    phTrendChart.setOption({
      title: { text: 'pH值变化', left: 'center' },
      tooltip: { 
        trigger: 'axis',
        formatter: function(params) {
          let result = params[0].name + '<br/>';
          params.forEach(item => {
            result += item.seriesName + ': ' + item.value.toFixed(7) + '<br/>';
          });
          return result;
        }
      },
      grid: { left: '3%', right: '4%', bottom: '10%', containLabel: true },
      xAxis: { type: 'category', data: [] },
      yAxis: { type: 'value', min: 6, max: 9 },
      dataZoom: [
        {
          type: 'inside',
          start: 0,
          end: 100
        },
        {
          show: true,
          type: 'slider',
          bottom: '1%',
          start: 0,
          end: 100
        }
      ],
      series: [{ 
        name: 'pH值', 
        type: 'line', 
        data: [], 
        smooth: true, 
        areaStyle: {},
        markLine: {
          silent: true,
          lineStyle: {
            color: '#FF0000',
            type: 'solid'
          },
          data: [
            { yAxis: 6.5, name: '标准下限' },
            { yAxis: 8.5, name: '标准上限' }
          ]
        }
      }]
    })
  }
  
  // 溶解氧趋势图
  if (doTrendChartRef.value) {
    doTrendChart = echarts.init(doTrendChartRef.value)
    doTrendChart.setOption({
      title: { text: '溶解氧变化', left: 'center' },
      tooltip: { 
        trigger: 'axis',
        formatter: function(params) {
          let result = params[0].name + '<br/>';
          params.forEach(item => {
            result += item.seriesName + ': ' + item.value.toFixed(7) + ' mg/L<br/>';
          });
          return result;
        }
      },
      grid: { left: '3%', right: '4%', bottom: '10%', containLabel: true },
      xAxis: { type: 'category', data: [] },
      yAxis: { type: 'value', name: 'mg/L' },
      dataZoom: [
        {
          type: 'inside',
          start: 0,
          end: 100
        },
        {
          show: true,
          type: 'slider',
          bottom: '1%',
          start: 0,
          end: 100
        }
      ],
      series: [{ 
        name: '溶解氧', 
        type: 'line', 
        data: [], 
        smooth: true, 
        areaStyle: {},
        markLine: {
          silent: true,
          lineStyle: {
            color: '#FF0000',
            type: 'solid'
          },
          data: [
            { yAxis: 5.0, name: '标准下限' },
            { yAxis: 10.0, name: '标准上限' }
          ]
        }
      }]
    })
  }
  
  // 浊度趋势图
  if (turbidityTrendChartRef.value) {
    turbidityTrendChart = echarts.init(turbidityTrendChartRef.value)
    turbidityTrendChart.setOption({
      title: { text: '浊度变化', left: 'center' },
      tooltip: { 
        trigger: 'axis',
        formatter: function(params) {
          let result = params[0].name + '<br/>';
          params.forEach(item => {
            result += item.seriesName + ': ' + item.value.toFixed(7) + ' NTU<br/>';
          });
          return result;
        }
      },
      grid: { left: '3%', right: '4%', bottom: '10%', containLabel: true },
      xAxis: { type: 'category', data: [] },
      yAxis: { type: 'value', name: 'NTU' },
      dataZoom: [
        {
          type: 'inside',
          start: 0,
          end: 100
        },
        {
          show: true,
          type: 'slider',
          bottom: '1%',
          start: 0,
          end: 100
        }
      ],
      series: [{ 
        name: '浊度', 
        type: 'line', 
        data: [], 
        smooth: true, 
        areaStyle: {},
        markLine: {
          silent: true,
          lineStyle: {
            color: '#FF0000',
            type: 'solid'
          },
          data: [
            { yAxis: 0, name: '标准下限' },
            { yAxis: 20, name: '标准上限' }
          ]
        }
      }]
    })
  }
  
  // COD趋势图
  if (codTrendChartRef.value) {
    codTrendChart = echarts.init(codTrendChartRef.value)
    codTrendChart.setOption({
      title: { text: 'COD变化', left: 'center' },
      tooltip: { 
        trigger: 'axis',
        formatter: function(params) {
          let result = params[0].name + '<br/>';
          params.forEach(item => {
            result += item.seriesName + ': ' + item.value.toFixed(7) + ' mg/L<br/>';
          });
          return result;
        }
      },
      grid: { left: '3%', right: '4%', bottom: '10%', containLabel: true },
      xAxis: { type: 'category', data: [] },
      yAxis: { type: 'value', name: 'mg/L' },
      dataZoom: [
        {
          type: 'inside',
          start: 0,
          end: 100
        },
        {
          show: true,
          type: 'slider',
          bottom: '1%',
          start: 0,
          end: 100
        }
      ],
      series: [{ 
        name: 'COD', 
        type: 'line', 
        data: [], 
        smooth: true, 
        areaStyle: {},
        markLine: {
          silent: true,
          lineStyle: {
            color: '#FF0000',
            type: 'solid'
          },
          data: [
            { yAxis: 0, name: '标准下限' },
            { yAxis: 100, name: '标准上限' }
          ]
        }
      }]
    })
  }
  
  // 历史趋势图
  if (historyTrendChartRef.value) {
    historyTrendChart = echarts.init(historyTrendChartRef.value)
    historyTrendChart.setOption({
      title: { text: '历史数据趋势', left: 'center' },
      tooltip: { 
        trigger: 'axis',
        formatter: function(params) {
          let result = params[0].name + '<br/>';
          params.forEach(item => {
            result += item.seriesName + ': ' + item.value.toFixed(7) + '<br/>';
          });
          return result;
        }
      },
      legend: { data: ['pH值', '溶解氧', '浊度', 'COD', '氨氮', '总磷'], top: 30 },
      grid: { left: '3%', right: '4%', bottom: '3%', containLabel: true },
      xAxis: { type: 'category', data: [] },
      yAxis: { type: 'value' },
      series: [
        { name: 'pH值', type: 'line', data: [], smooth: true },
        { name: '溶解氧', type: 'line', data: [], smooth: true },
        { name: '浊度', type: 'line', data: [], smooth: true },
        { name: 'COD', type: 'line', data: [], smooth: true },
        { name: '氨氮', type: 'line', data: [], smooth: true },
        { name: '总磷', type: 'line', data: [], smooth: true }
      ]
    })
  }
  
  // 氨氮趋势图
  if (ammoniaTrendChartRef.value) {
    ammoniaTrendChart = echarts.init(ammoniaTrendChartRef.value)
    ammoniaTrendChart.setOption({
      title: { text: '氨氮变化', left: 'center' },
      tooltip: { 
        trigger: 'axis',
        formatter: function(params) {
          let result = params[0].name + '<br/>';
          params.forEach(item => {
            result += item.seriesName + ': ' + item.value.toFixed(7) + ' mg/L<br/>';
          });
          return result;
        }
      },
      grid: { left: '3%', right: '4%', bottom: '10%', containLabel: true },
      xAxis: { type: 'category', data: [] },
      yAxis: { type: 'value', name: 'mg/L' },
      dataZoom: [
        {
          type: 'inside',
          start: 0,
          end: 100
        },
        {
          show: true,
          type: 'slider',
          bottom: '1%',
          start: 0,
          end: 100
        }
      ],
      series: [{ 
        name: '氨氮', 
        type: 'line', 
        data: [], 
        smooth: true, 
        areaStyle: {},
        markLine: {
          silent: true,
          lineStyle: {
            color: '#FF0000',
            type: 'solid'
          },
          data: [
            { yAxis: 0, name: '标准下限' },
            { yAxis: 1.0, name: '标准上限' }
          ]
        }
      }]
    })
  }
  
  // 总磷趋势图
  if (totalPhosphorusTrendChartRef.value) {
    totalPhosphorusTrendChart = echarts.init(totalPhosphorusTrendChartRef.value)
    totalPhosphorusTrendChart.setOption({
      title: { text: '总磷变化', left: 'center' },
      tooltip: { 
        trigger: 'axis',
        formatter: function(params) {
          let result = params[0].name + '<br/>';
          params.forEach(item => {
            result += item.seriesName + ': ' + item.value.toFixed(7) + ' mg/L<br/>';
          });
          return result;
        }
      },
      grid: { left: '3%', right: '4%', bottom: '10%', containLabel: true },
      xAxis: { type: 'category', data: [] },
      yAxis: { type: 'value', name: 'mg/L' },
      dataZoom: [
        {
          type: 'inside',
          start: 0,
          end: 100
        },
        {
          show: true,
          type: 'slider',
          bottom: '1%',
          start: 0,
          end: 100
        }
      ],
      series: [{ 
        name: '总磷', 
        type: 'line', 
        data: [], 
        smooth: true, 
        areaStyle: {},
        markLine: {
          silent: true,
          lineStyle: {
            color: '#FF0000',
            type: 'solid'
          },
          data: [
            { yAxis: 0, name: '标准下限' },
            { yAxis: 0.5, name: '标准上限' }
          ]
        }
      }]
    })
  }
  
  // 监听窗口大小变化
  window.addEventListener('resize', () => {
    phTrendChart?.resize()
    doTrendChart?.resize()
    turbidityTrendChart?.resize()
    codTrendChart?.resize()
    ammoniaTrendChart?.resize()
    totalPhosphorusTrendChart?.resize()
    historyTrendChart?.resize()
  })
}

// 更新实时图表
const updateRealtimeCharts = () => {
  // 保留7位小数的函数
  const toFixed7 = (num) => {
    return parseFloat(num.toFixed(7))
  }
  
  // 模拟最近12小时的数据
  const hours = []
  const phData = []
  const doData = []
  const turbidityData = []
  const codData = []
  const ammoniaData = []
  const totalPhosphorusData = []
  
  const now = new Date()
  for (let i = 11; i >= 0; i--) {
    const hour = new Date(now.getTime() - i * 60 * 60 * 1000)
    hours.push(hour.getHours() + ':00')
    phData.push(toFixed7(7.5 + Math.random() * 1))
    doData.push(toFixed7(4 + Math.random() * 2))
    turbidityData.push(toFixed7(10 + Math.random() * 15))
    codData.push(toFixed7(70 + Math.random() * 30))
    ammoniaData.push(toFixed7(0.5 + Math.random() * 0.6))
    totalPhosphorusData.push(toFixed7(0.2 + Math.random() * 0.3))
  }
  
  // 更新pH值图表
  if (phTrendChart) {
    phTrendChart.setOption({
      xAxis: { data: hours },
      series: [{
        data: phData,
        itemStyle: {
          color: function(params) {
            return (params.value < 6.5 || params.value > 8.5) ? '#f56c6c' : '#409EFF';
          }
        }
      }]
    })
  }
  
  // 更新溶解氧图表
  if (doTrendChart) {
    doTrendChart.setOption({
      xAxis: { data: hours },
      series: [{
        data: doData,
        itemStyle: {
          color: function(params) {
            return (params.value < 5.0 || params.value > 10.0) ? '#f56c6c' : '#409EFF';
          }
        }
      }]
    })
  }
  
  // 更新浊度图表
  if (turbidityTrendChart) {
    turbidityTrendChart.setOption({
      xAxis: { data: hours },
      series: [{
        data: turbidityData,
        itemStyle: {
          color: function(params) {
            return (params.value < 0 || params.value > 20) ? '#f56c6c' : '#409EFF';
          }
        }
      }]
    })
  }
  
  // 更新COD图表
  if (codTrendChart) {
    codTrendChart.setOption({
      xAxis: { data: hours },
      series: [{
        data: codData,
        itemStyle: {
          color: function(params) {
            return (params.value < 0 || params.value > 100) ? '#f56c6c' : '#409EFF';
          }
        }
      }]
    })
  }
  
  // 更新氨氮图表
  if (ammoniaTrendChart) {
    ammoniaTrendChart.setOption({
      xAxis: { data: hours },
      series: [{
        data: ammoniaData,
        itemStyle: {
          color: function(params) {
            return (params.value < 0 || params.value > 1.0) ? '#f56c6c' : '#409EFF';
          }
        }
      }]
    })
  }
  
  // 更新总磷图表
  if (totalPhosphorusTrendChart) {
    totalPhosphorusTrendChart.setOption({
      xAxis: { data: hours },
      series: [{
        data: totalPhosphorusData,
        itemStyle: {
          color: function(params) {
            return (params.value < 0 || params.value > 0.5) ? '#f56c6c' : '#409EFF';
          }
        }
      }]
    })
  }
}

// 查询历史数据
const queryHistoryData = () => {
  // 模拟查询历史数据
  getHistoryData()
  
  // 更新历史趋势图表
  if (historyTrendChart) {
    const times = historyData.value.map(item => item.time)
    const phData = historyData.value.map(item => item.ph)
    const doData = historyData.value.map(item => item.do)
    const turbidityData = historyData.value.map(item => item.turbidity)
    const codData = historyData.value.map(item => item.cod)
    const ammoniaData = historyData.value.map(item => item.ammonia)
    const totalPhosphorusData = historyData.value.map(item => item.totalPhosphorus)
    
    historyTrendChart.setOption({
      xAxis: { data: times },
      series: [
        { data: phData },
        { data: doData },
        { data: turbidityData },
        { data: codData },
        { data: ammoniaData },
        { data: totalPhosphorusData }
      ]
    })
  }
}

// 查询数据
const handleQuery = () => {
  console.log('查询数据:', filterForm)
  // 模拟查询
  getRealtimeData()
}

// 重置筛选条件
const handleReset = () => {
  filterForm.monitorPoint = ''
  handleQuery()
}

// 重置历史数据筛选条件
const resetHistoryFilter = () => {
  historyFilter.monitorPoint = ''
  historyFilter.metricType = ''
  historyFilter.dateRange = []
  queryHistoryData()
}

// 导出数据
const handleExport = () => {
  try {
    console.log('导出数据:', historyData.value)
    ElMessage.success('数据导出成功')
  } catch (error) {
    console.error('导出数据失败:', error)
    ElMessage.error('数据导出失败，请重试')
  }
}

// 处理预警
const handleWarningProcess = (warning) => {
  try {
    console.log('处理预警:', warning)
    warning.status = 'processed'
    ElMessage.success('预警处理成功')
  } catch (error) {
    console.error('处理预警失败:', error)
    ElMessage.error('预警处理失败，请重试')
  }
}

// 刷新数据
const refreshData = () => {
  initData()
}

// 分页处理
const handleHistorySizeChange = (size) => {
  historyPageInfo.pageSize = size
  queryHistoryData()
}

const handleHistoryCurrentChange = (current) => {
  historyPageInfo.currentPage = current
  queryHistoryData()
}

// 实时数据更新
const startRealtimeUpdate = () => {
  // 每5分钟更新一次数据
  setInterval(() => {
    getRealtimeData()
  }, 5 * 60 * 1000)
}

// 权限检查
const checkPermission = (permission) => {
  // 模拟权限检查
  return true
}
</script>

<style scoped>
.tailwater-monitor-container {
  padding: 20px;
  background-color: #f5f7fa;
  min-height: 100vh;
}

.page-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
  padding-bottom: 10px;
  border-bottom: 2px solid #409EFF;
}

.header-actions {
  display: flex;
  gap: 15px;
  align-items: center;
}

.nav-tabs {
  margin-bottom: 20px;
}

.main-content {
  background-color: #fff;
  border-radius: 8px;
  padding: 20px;
  box-shadow: 0 2px 12px 0 rgba(0, 0, 0, 0.1);
}

/* 筛选卡片 */
.filter-card {
  margin-bottom: 20px;
}

.filter-form {
  display: flex;
  align-items: center;
}

/* 指标卡片 */
.metrics-section {
  margin-bottom: 20px;
}

.metrics-card {
  height: 100%;
}

.metrics-content {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(200px, 1fr));
  gap: 20px;
}

.metric-item {
  text-align: center;
  padding: 20px;
  background-color: #f0f9eb;
  border-radius: 8px;
  border: 1px solid #e4e7ed;
}

.metric-value {
  font-size: 32px;
  font-weight: bold;
  margin-bottom: 10px;
}

.metric-value.normal {
  color: #67c23a;
}

.metric-value.warning {
  color: #e6a23c;
  animation: pulse 1.5s infinite;
}

.metric-value.danger {
  color: #f56c6c;
  animation: pulse 1s infinite;
  font-weight: bold;
}

@keyframes pulse {
  0% {
    opacity: 1;
  }
  50% {
    opacity: 0.5;
  }
  100% {
    opacity: 1;
  }
}

.metric-label {
  font-size: 16px;
  font-weight: 500;
  margin-bottom: 5px;
}

.metric-unit {
  font-size: 14px;
  color: #909399;
  margin-bottom: 5px;
}

.metric-threshold {
  font-size: 12px;
  color: #909399;
}

/* 可视化图表 */
.visualization-section {
  display: flex;
  flex-direction: column;
  gap: 20px;
}

.row {
  display: flex;
  gap: 20px;
  flex-wrap: wrap;
}

.col-6 {
  flex: 1;
  min-width: 450px;
}

.chart-card {
  height: 100%;
}

.chart-container {
  height: 300px;
}

/* 历史数据表格 */
.history-table-section {
  margin-top: 20px;
}

.pagination-container {
  margin-top: 20px;
  text-align: right;
}

/* 预警列表 */
.warning-item {
  padding: 10px;
  background-color: #fafafa;
  border-radius: 4px;
}

.warning-title {
  font-weight: bold;
  margin-bottom: 5px;
}

.warning-content {
  color: #606266;
  margin-bottom: 10px;
}

/* 页脚 */
.page-footer {
  margin-top: 30px;
  text-align: center;
  padding: 20px;
  background-color: #f0f9eb;
  border-radius: 8px;
}

.footer-content {
  font-size: 14px;
  color: #606266;
}

/* 响应式设计 */
@media (max-width: 768px) {
  .tailwater-monitor-container {
    padding: 10px;
  }
  
  .page-header {
    flex-direction: column;
    gap: 10px;
    align-items: flex-start;
  }
  
  .header-actions {
    width: 100%;
    justify-content: space-between;
  }
  
  .col-6 {
    min-width: 100%;
  }
  
  .metrics-content {
    grid-template-columns: 1fr;
  }
}
</style>
