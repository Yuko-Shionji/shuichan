<template>
  <div class="water-quality-page">
    <div class="page-header">
      <div class="header-left">
        <el-select v-model="selectedPond" placeholder="选择塘口" style="width: 160px">
          <el-option label="全部塘口" value="all" />
          <el-option label="1号塘 - 生鱼" value="pond1" />
          <el-option label="2号塘 - 生鱼" value="pond2" />
          <el-option label="3号塘 - 罗虾" value="pond3" />
        </el-select>
        <el-date-picker
          v-model="dateRange"
          type="daterange"
          range-separator="至"
          start-placeholder="开始日期"
          end-placeholder="结束日期"
          style="width: 260px"
        />
      </div>
      <div class="header-right">
        <el-button type="success" :icon="Download" @click="exportData">导出数据</el-button>
        <el-button :icon="Setting" @click="openSettings">预警设置</el-button>
      </div>
    </div>
    
    <div class="quality-overview">
      <div class="quality-card" v-for="param in qualityParams" :key="param.key" :class="param.status">
        <div class="card-header">
          <span class="param-name">{{ param.name }}</span>
          <span class="param-status" :class="param.status">{{ param.statusText }}</span>
        </div>
        <div class="card-body">
          <span class="param-value">{{ param.value }}</span>
          <span class="param-unit">{{ param.unit }}</span>
        </div>
        <div class="card-footer">
          <span class="param-range">标准: {{ param.range }}</span>
          <el-progress 
            :percentage="param.percentage" 
            :stroke-width="6"
            :show-text="false"
            :color="param.status === 'normal' ? '#67C23A' : '#E6A23C'"
          />
        </div>
      </div>
    </div>
    
    <div class="page-body">
      <div class="chart-section">
        <div class="panel-card">
          <div class="card-header">
            <span class="title">水质参数趋势</span>
            <el-radio-group v-model="chartRange" size="small">
              <el-radio-button label="24h">24小时</el-radio-button>
              <el-radio-button label="7d">7天</el-radio-button>
              <el-radio-button label="30d">30天</el-radio-button>
            </el-radio-group>
          </div>
          <div class="card-body">
            <div ref="mainChartRef" class="main-chart"></div>
          </div>
        </div>
      </div>
      
      <div class="data-section">
        <div class="panel-card">
          <div class="card-header">
            <span class="title">历史检测记录</span>
          </div>
          <div class="card-body">
            <el-table :data="historyData" style="width: 100%" size="small" max-height="300">
              <el-table-column prop="time" label="检测时间" width="160" />
              <el-table-column prop="pond" label="塘口" width="100" />
              <el-table-column prop="do" label="溶解氧" width="80">
                <template #default="{ row }">
                  <span :class="{ warning: row.do < 5 }">{{ row.do }}</span>
                </template>
              </el-table-column>
              <el-table-column prop="nh3" label="氨氮" width="80">
                <template #default="{ row }">
                  <span :class="{ warning: row.nh3 > 0.5 }">{{ row.nh3 }}</span>
                </template>
              </el-table-column>
              <el-table-column prop="ph" label="pH" width="70" />
              <el-table-column prop="temp" label="水温" width="70" />
              <el-table-column prop="operator" label="检测人" />
            </el-table>
          </div>
        </div>
        
        <div class="panel-card">
          <div class="card-header">
            <span class="title">AI水质评估</span>
          </div>
          <div class="card-body">
            <div class="ai-evaluation">
              <div class="eval-item">
                <span class="eval-label">综合评分</span>
                <div class="eval-score good">85</div>
              </div>
              <div class="eval-item">
                <span class="eval-label">水质等级</span>
                <el-tag type="success" size="large">良好</el-tag>
              </div>
              <div class="eval-suggestion">
                <h5>AI建议</h5>
                <p>当前水质整体良好，建议关注氨氮指标，可通过换水或使用微生物制剂进行调节。</p>
              </div>
            </div>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted, onUnmounted } from 'vue'
import { ElMessage } from 'element-plus'
import * as echarts from 'echarts'
import { Download, Setting } from '@element-plus/icons-vue'

const selectedPond = ref('all')
const dateRange = ref([])
const chartRange = ref('24h')

const qualityParams = ref([
  { key: 'do', name: '溶解氧', value: '7.2', unit: 'mg/L', range: '5-12', status: 'normal', statusText: '正常', percentage: 60 },
  { key: 'nh3', name: '氨氮', value: '0.85', unit: 'mg/L', range: '≤0.5', status: 'warning', statusText: '偏高', percentage: 85 },
  { key: 'ph', name: 'pH值', value: '7.8', unit: '', range: '6.5-8.5', status: 'normal', statusText: '正常', percentage: 65 },
  { key: 'turbidity', name: '浊度', value: '15', unit: 'NTU', range: '≤30', status: 'normal', statusText: '正常', percentage: 50 },
  { key: 'chl', name: '叶绿素a', value: '28', unit: 'μg/L', range: '≤50', status: 'normal', statusText: '正常', percentage: 56 },
  { key: 'temp', name: '水温', value: '26.5', unit: '℃', range: '20-32', status: 'normal', statusText: '适宜', percentage: 54 }
])

const historyData = ref([
  { time: '2024-03-15 10:00', pond: '1号塘', do: 7.2, nh3: 0.85, ph: 7.8, temp: 26.5, operator: '自动检测' },
  { time: '2024-03-15 08:00', pond: '1号塘', do: 6.8, nh3: 0.82, ph: 7.7, temp: 25.8, operator: '自动检测' },
  { time: '2024-03-15 06:00', pond: '1号塘', do: 6.5, nh3: 0.78, ph: 7.6, temp: 25.2, operator: '自动检测' },
  { time: '2024-03-14 22:00', pond: '1号塘', do: 5.8, nh3: 0.75, ph: 7.5, temp: 24.8, operator: '自动检测' },
  { time: '2024-03-14 18:00', pond: '1号塘', do: 7.5, nh3: 0.72, ph: 7.8, temp: 26.2, operator: '自动检测' }
])

const mainChartRef = ref(null)
let mainChart = null

const exportData = () => {
  ElMessage.success('数据导出中...')
}

const openSettings = () => {
  ElMessage.success('打开预警设置')
}

const initCharts = () => {
  if (mainChartRef.value) {
    mainChart = echarts.init(mainChartRef.value)
    mainChart.setOption({
      tooltip: {
        trigger: 'axis',
        backgroundColor: 'rgba(13, 35, 57, 0.9)',
        borderColor: 'rgba(103, 194, 58, 0.3)',
        textStyle: { color: '#fff' }
      },
      legend: {
        data: ['溶解氧', '氨氮', 'pH值', '水温'],
        textStyle: { color: '#c0c4cc' },
        top: 0
      },
      grid: {
        left: '3%',
        right: '4%',
        bottom: '3%',
        top: '12%',
        containLabel: true
      },
      xAxis: {
        type: 'category',
        boundaryGap: false,
        data: ['00:00', '04:00', '08:00', '12:00', '16:00', '20:00', '24:00'],
        axisLine: { lineStyle: { color: 'rgba(103, 194, 58, 0.3)' } },
        axisLabel: { color: '#c0c4cc' }
      },
      yAxis: [
        {
          type: 'value',
          name: 'mg/L',
          axisLine: { show: false },
          splitLine: { lineStyle: { color: 'rgba(103, 194, 58, 0.1)' } },
          axisLabel: { color: '#909399' }
        },
        {
          type: 'value',
          name: '℃',
          axisLine: { show: false },
          splitLine: { show: false },
          axisLabel: { color: '#909399' }
        }
      ],
      series: [
        {
          name: '溶解氧',
          type: 'line',
          smooth: true,
          data: [6.5, 6.2, 6.8, 7.5, 7.2, 7.0, 7.2],
          lineStyle: { color: '#409EFF', width: 2 },
          itemStyle: { color: '#409EFF' },
          areaStyle: { color: 'rgba(64, 158, 255, 0.1)' }
        },
        {
          name: '氨氮',
          type: 'line',
          smooth: true,
          data: [0.75, 0.78, 0.82, 0.85, 0.83, 0.80, 0.85],
          lineStyle: { color: '#E6A23C', width: 2 },
          itemStyle: { color: '#E6A23C' }
        },
        {
          name: 'pH值',
          type: 'line',
          smooth: true,
          data: [7.6, 7.7, 7.8, 7.9, 7.8, 7.7, 7.8],
          lineStyle: { color: '#67C23A', width: 2 },
          itemStyle: { color: '#67C23A' }
        },
        {
          name: '水温',
          type: 'line',
          smooth: true,
          yAxisIndex: 1,
          data: [24.5, 24.8, 26.0, 27.5, 27.0, 26.0, 25.5],
          lineStyle: { color: '#F56C6C', width: 2 },
          itemStyle: { color: '#F56C6C' }
        }
      ]
    })
  }
}

const handleResize = () => {
  mainChart?.resize()
}

onMounted(() => {
  initCharts()
  window.addEventListener('resize', handleResize)
})

onUnmounted(() => {
  window.removeEventListener('resize', handleResize)
  mainChart?.dispose()
})
</script>

<style lang="scss" scoped>
.water-quality-page {
  width: 100%;
  height: 100%;
  display: flex;
  flex-direction: column;
  gap: 16px;
  overflow: hidden;
}

.page-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 12px 16px;
  background: rgba(13, 35, 57, 0.85);
  border: 1px solid rgba(103, 194, 58, 0.3);
  border-radius: 8px;
  
  .header-left {
    display: flex;
    gap: 12px;
  }
}

.quality-overview {
  display: grid;
  grid-template-columns: repeat(6, 1fr);
  gap: 12px;
  
  .quality-card {
    padding: 16px;
    background: rgba(13, 35, 57, 0.85);
    border: 1px solid rgba(103, 194, 58, 0.3);
    border-radius: 8px;
    
    &.warning {
      border-color: rgba(230, 162, 60, 0.5);
      background: rgba(230, 162, 60, 0.1);
    }
    
    .card-header {
      display: flex;
      align-items: center;
      justify-content: space-between;
      margin-bottom: 10px;
      
      .param-name {
        font-size: 13px;
        color: #c0c4cc;
      }
      
      .param-status {
        font-size: 11px;
        padding: 2px 6px;
        border-radius: 4px;
        
        &.normal {
          background: rgba(103, 194, 58, 0.2);
          color: #67C23A;
        }
        
        &.warning {
          background: rgba(230, 162, 60, 0.2);
          color: #E6A23C;
        }
      }
    }
    
    .card-body {
      margin-bottom: 10px;
      
      .param-value {
        font-size: 28px;
        font-weight: 700;
        color: #fff;
      }
      
      .param-unit {
        font-size: 12px;
        color: #909399;
        margin-left: 4px;
      }
    }
    
    .card-footer {
      .param-range {
        display: block;
        font-size: 11px;
        color: #606266;
        margin-bottom: 6px;
      }
    }
  }
}

.page-body {
  flex: 1;
  display: flex;
  gap: 16px;
  overflow: hidden;
  
  .chart-section {
    flex: 1;
  }
  
  .data-section {
    width: 380px;
    display: flex;
    flex-direction: column;
    gap: 16px;
  }
}

.panel-card {
  background: rgba(13, 35, 57, 0.85);
  border: 1px solid rgba(103, 194, 58, 0.3);
  border-radius: 8px;
  display: flex;
  flex-direction: column;
  overflow: hidden;
  
  .card-header {
    display: flex;
    align-items: center;
    justify-content: space-between;
    padding: 12px 16px;
    border-bottom: 1px solid rgba(103, 194, 58, 0.15);
    
    .title {
      font-size: 14px;
      font-weight: 600;
      color: #fff;
    }
  }
  
  .card-body {
    flex: 1;
    padding: 16px;
    overflow: auto;
  }
}

.main-chart {
  width: 100%;
  height: 300px;
}

.warning {
  color: #E6A23C;
  font-weight: 500;
}

.ai-evaluation {
  .eval-item {
    display: flex;
    align-items: center;
    justify-content: space-between;
    padding: 12px;
    background: rgba(103, 194, 58, 0.05);
    border-radius: 6px;
    margin-bottom: 12px;
    
    .eval-label {
      font-size: 13px;
      color: #909399;
    }
    
    .eval-score {
      font-size: 32px;
      font-weight: 700;
      
      &.good { color: #67C23A; }
    }
  }
  
  .eval-suggestion {
    h5 {
      font-size: 13px;
      color: #fff;
      margin: 0 0 8px 0;
    }
    
    p {
      font-size: 12px;
      color: #c0c4cc;
      line-height: 1.6;
      margin: 0;
    }
  }
}
</style>
