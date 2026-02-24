<template>
  <div class="market-info">
    <div class="page-header">
      <h2>市场行情</h2>
      <el-radio-group v-model="marketType" size="default">
        <el-radio-button label="product">水产品价格</el-radio-button>
        <el-radio-button label="feed">饲料价格</el-radio-button>
        <el-radio-button label="drug">渔药价格</el-radio-button>
      </el-radio-group>
    </div>
    
    <div class="market-body">
      <div class="left-section">
        <div class="panel-card">
          <div class="card-header">
            <span class="title">价格走势</span>
            <el-radio-group v-model="priceRange" size="small">
              <el-radio-button label="week">近7天</el-radio-button>
              <el-radio-button label="month">近30天</el-radio-button>
            </el-radio-group>
          </div>
          <div class="card-body">
            <div ref="priceChartRef" class="price-chart"></div>
          </div>
        </div>
      </div>
      
      <div class="right-section">
        <div class="panel-card">
          <div class="card-header">
            <span class="title">今日价格</span>
          </div>
          <div class="card-body">
            <div class="price-list">
              <div class="price-item" v-for="item in priceList" :key="item.name">
                <div class="price-info">
                  <span class="price-name">{{ item.name }}</span>
                  <span class="price-spec">{{ item.spec }}</span>
                </div>
                <div class="price-value">
                  <span class="current">¥{{ item.price }}</span>
                  <span class="change" :class="item.change > 0 ? 'up' : 'down'">
                    {{ item.change > 0 ? '+' : '' }}{{ item.change }}%
                  </span>
                </div>
              </div>
            </div>
          </div>
        </div>
        
        <div class="panel-card">
          <div class="card-header">
            <span class="title">市场分析</span>
          </div>
          <div class="card-body">
            <div class="analysis-content">
              <div class="analysis-item">
                <span class="label">市场趋势</span>
                <el-tag type="success">稳中有升</el-tag>
              </div>
              <div class="analysis-item">
                <span class="label">供需关系</span>
                <el-tag type="info">供需平衡</el-tag>
              </div>
              <div class="analysis-item">
                <span class="label">AI预测</span>
                <span class="value">未来一周价格预计上涨2-3%</span>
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
import * as echarts from 'echarts'

const marketType = ref('product')
const priceRange = ref('week')

const priceList = ref([
  { name: '生鱼', spec: '统货', price: '12.5', change: 2.3 },
  { name: '罗氏沼虾', spec: '统货', price: '35.0', change: -1.2 },
  { name: '草鱼', spec: '统货', price: '8.5', change: 0.8 },
  { name: '鲈鱼', spec: '统货', price: '18.0', change: 1.5 }
])

const priceChartRef = ref(null)
let priceChart = null

const initCharts = () => {
  if (priceChartRef.value) {
    priceChart = echarts.init(priceChartRef.value)
    priceChart.setOption({
      tooltip: {
        trigger: 'axis',
        backgroundColor: 'rgba(13, 35, 57, 0.9)',
        borderColor: 'rgba(103, 194, 58, 0.3)',
        textStyle: { color: '#fff' }
      },
      legend: {
        data: ['生鱼', '罗氏沼虾', '草鱼', '鲈鱼'],
        textStyle: { color: '#c0c4cc' },
        top: 0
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
        data: ['周一', '周二', '周三', '周四', '周五', '周六', '周日'],
        axisLine: { lineStyle: { color: 'rgba(103, 194, 58, 0.3)' } },
        axisLabel: { color: '#c0c4cc' }
      },
      yAxis: {
        type: 'value',
        name: '元/斤',
        axisLine: { show: false },
        splitLine: { lineStyle: { color: 'rgba(103, 194, 58, 0.1)' } },
        axisLabel: { color: '#909399' }
      },
      series: [
        { name: '生鱼', type: 'line', smooth: true, data: [12.0, 12.2, 12.3, 12.1, 12.4, 12.5, 12.5], lineStyle: { color: '#409EFF' }, itemStyle: { color: '#409EFF' } },
        { name: '罗氏沼虾', type: 'line', smooth: true, data: [36, 35.5, 35.8, 35.2, 35.0, 35.0, 35.0], lineStyle: { color: '#67C23A' }, itemStyle: { color: '#67C23A' } },
        { name: '草鱼', type: 'line', smooth: true, data: [8.2, 8.3, 8.4, 8.3, 8.5, 8.5, 8.5], lineStyle: { color: '#E6A23C' }, itemStyle: { color: '#E6A23C' } },
        { name: '鲈鱼', type: 'line', smooth: true, data: [17.5, 17.8, 17.6, 17.9, 18.0, 18.0, 18.0], lineStyle: { color: '#F56C6C' }, itemStyle: { color: '#F56C6C' } }
      ]
    })
  }
}

const handleResize = () => priceChart?.resize()

onMounted(() => {
  initCharts()
  window.addEventListener('resize', handleResize)
})

onUnmounted(() => {
  window.removeEventListener('resize', handleResize)
  priceChart?.dispose()
})
</script>

<style lang="scss" scoped>
.market-info {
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
  padding: 16px;
  background: rgba(13, 35, 57, 0.85);
  border: 1px solid rgba(103, 194, 58, 0.3);
  border-radius: 8px;
  
  h2 { font-size: 18px; font-weight: 600; color: #fff; margin: 0; }
}

.market-body {
  flex: 1;
  display: flex;
  gap: 16px;
  overflow: hidden;
  
  .left-section { flex: 1; }
  .right-section { width: 320px; display: flex; flex-direction: column; gap: 16px; }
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
    
    .title { font-size: 14px; font-weight: 600; color: #fff; }
  }
  
  .card-body { flex: 1; padding: 16px; overflow: auto; }
}

.price-chart { width: 100%; height: 100%; min-height: 300px; }

.price-list {
  display: flex;
  flex-direction: column;
  gap: 12px;
  
  .price-item {
    display: flex;
    align-items: center;
    justify-content: space-between;
    padding: 12px;
    background: rgba(103, 194, 58, 0.05);
    border-radius: 6px;
    
    .price-info {
      .price-name { display: block; font-size: 14px; color: #fff; }
      .price-spec { font-size: 11px; color: #909399; }
    }
    
    .price-value {
      text-align: right;
      
      .current { display: block; font-size: 18px; font-weight: 700; color: #67C23A; }
      .change { font-size: 12px;
        &.up { color: #F56C6C; }
        &.down { color: #67C23A; }
      }
    }
  }
}

.analysis-content {
  .analysis-item {
    display: flex;
    align-items: center;
    justify-content: space-between;
    padding: 10px;
    background: rgba(103, 194, 58, 0.05);
    border-radius: 6px;
    margin-bottom: 10px;
    
    .label { font-size: 13px; color: #909399; }
    .value { font-size: 13px; color: #c0c4cc; }
  }
}
</style>
