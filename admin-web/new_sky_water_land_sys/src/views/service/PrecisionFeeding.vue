<template>
  <div class="precision-feeding">
    <div class="page-header">
      <div class="header-info">
        <h2>精准投喂</h2>
        <span>AI驱动的智能投喂决策系统</span>
      </div>
      <div class="header-actions">
        <el-button type="success" :icon="Setting" @click="openSettings">投喂设置</el-button>
        <el-button :icon="Calendar /> @click="viewPlan">投喂计划</el-button>
      </div>
    </div>
    
    <div class="feeding-stats">
      <div class="stat-card">
        <div class="stat-icon"><el-icon><Food /></el-icon></div>
        <div class="stat-content">
          <span class="stat-label">今日投喂量</span>
          <span class="stat-value">135<span class="unit">kg</span></span>
        </div>
      </div>
      <div class="stat-card">
        <div class="stat-icon"><el-icon><Clock /></el-icon></div>
        <div class="stat-content">
          <span class="stat-label">下次投喂</span>
          <span class="stat-value">17:30</span>
        </div>
      </div>
      <div class="stat-card">
        <div class="stat-icon"><el-icon><TrendCharts /></el-icon></div>
        <div class="stat-content">
          <span class="stat-label">饲料转化率</span>
          <span class="stat-value">1.35:1</span>
        </div>
      </div>
      <div class="stat-card">
        <div class="stat-icon"><el-icon><Coin /></el-icon></div>
        <div class="stat-content">
          <span class="stat-label">本月饲料成本</span>
          <span class="stat-value">¥26,800</span>
        </div>
      </div>
    </div>
    
    <div class="page-body">
      <div class="left-section">
        <div class="panel-card">
          <div class="card-header">
            <span class="title">AI投喂建议</span>
          </div>
          <div class="card-body">
            <div class="ai-suggestion">
              <div class="suggestion-header">
                <el-icon class="ai-icon"><Cpu /></el-icon>
                <span>基于当前数据智能分析</span>
              </div>
              <div class="suggestion-content">
                <div class="suggestion-item">
                  <span class="label">建议投喂量</span>
                  <span class="value highlight">45 kg</span>
                </div>
                <div class="suggestion-item">
                  <span class="label">投喂次数</span>
                  <span class="value">3次</span>
                </div>
                <div class="suggestion-item">
                  <span class="label">投喂时间</span>
                  <span class="value">06:30 / 11:30 / 17:30</span>
                </div>
              </div>
              <div class="suggestion-reason">
                <h5>推荐依据</h5>
                <p>根据当前水温26.5℃、鱼群活跃度良好、昨日摄食率92%等因素综合分析，建议维持当前投喂量。预计饲料转化率可达1.32:1。</p>
              </div>
            </div>
            <div class="quick-actions">
              <el-button type="success" size="large" @click="executeFeeding">
                <el-icon><CircleCheck /></el-icon>
                一键执行投喂
              </el-button>
              <el-button size="large" @click="modifyPlan">
                <el-icon><Edit /></el-icon>
                调整计划
              </el-button>
            </div>
          </div>
        </div>
        
        <div class="panel-card">
          <div class="card-header">
            <span class="title">投喂设备状态</span>
          </div>
          <div class="card-body">
            <div class="device-list">
              <div class="device-item" v-for="device in devices" :key="device.id">
                <div class="device-icon" :class="{ active: device.status === 'on' }">
                  <el-icon><component :is="device.icon" /></el-icon>
                </div>
                <div class="device-info">
                  <span class="device-name">{{ device.name }}</span>
                  <span class="device-status" :class="device.status">
                    {{ device.status === 'on' ? '在线' : '离线' }}
                  </span>
                </div>
                <el-switch v-model="device.status" active-value="on" inactive-value="off" />
              </div>
            </div>
          </div>
        </div>
      </div>
      
      <div class="center-section">
        <div class="panel-card full-height">
          <div class="card-header">
            <span class="title">今日投喂计划</span>
          </div>
          <div class="card-body">
            <div class="feeding-schedule">
              <div class="schedule-item" v-for="schedule in feedingSchedules" :key="schedule.id" :class="schedule.status">
                <div class="schedule-time">
                  <span class="time">{{ schedule.time }}</span>
                  <span class="status-tag" :class="schedule.status">{{ schedule.statusText }}</span>
                </div>
                <div class="schedule-content">
                  <div class="schedule-info">
                    <span class="pond-name">{{ schedule.pond }}</span>
                    <span class="feed-amount">{{ schedule.amount }}kg</span>
                  </div>
                  <div class="schedule-detail">
                    <span>{{ schedule.feedType }}</span>
                    <span>|</span>
                    <span>{{ schedule.method }}</span>
                  </div>
                </div>
                <div class="schedule-actions">
                  <el-button 
                    type="success" 
                    size="small" 
                    :disabled="schedule.status === 'completed'"
                    @click="executeSchedule(schedule)"
                  >
                    {{ schedule.status === 'completed' ? '已完成' : '执行' }}
                  </el-button>
                </div>
              </div>
            </div>
          </div>
        </div>
      </div>
      
      <div class="right-section">
        <div class="panel-card">
          <div class="card-header">
            <span class="title">投喂趋势</span>
          </div>
          <div class="card-body">
            <div ref="trendChartRef" class="chart-container"></div>
          </div>
        </div>
        
        <div class="panel-card">
          <div class="card-header">
            <span class="title">饲料库存</span>
          </div>
          <div class="card-body">
            <div class="inventory-list">
              <div class="inventory-item" v-for="item in inventory" :key="item.id">
                <div class="inventory-info">
                  <span class="inventory-name">{{ item.name }}</span>
                  <span class="inventory-spec">{{ item.spec }}</span>
                </div>
                <div class="inventory-stock">
                  <span class="stock-value" :class="{ warning: item.stock < item.warning }">
                    {{ item.stock }}kg
                  </span>
                  <el-progress 
                    :percentage="(item.stock / item.max) * 100" 
                    :stroke-width="4"
                    :show-text="false"
                    :color="item.stock < item.warning ? '#E6A23C' : '#67C23A'"
                  />
                </div>
              </div>
            </div>
            <el-button type="primary" text class="restock-btn" @click="restock">
              <el-icon><ShoppingCart /></el-icon>
              申请补货
            </el-button>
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
import { 
  Setting, Calendar, Food, Clock, TrendCharts, Coin, 
  Cpu, CircleCheck, Edit, ShoppingCart 
} from '@element-plus/icons-vue'

const devices = ref([
  { id: 1, name: '自动投饵机1', icon: 'Food', status: 'on' },
  { id: 2, name: '自动投饵机2', icon: 'Food', status: 'on' },
  { id: 3, name: '备用投饵机', icon: 'Food', status: 'off' }
])

const feedingSchedules = ref([
  { id: 1, time: '06:30', pond: '1-5号塘', amount: 45, feedType: '膨化料', method: '自动投饵', status: 'completed', statusText: '已完成' },
  { id: 2, time: '11:30', pond: '1-5号塘', amount: 45, feedType: '膨化料', method: '自动投饵', status: 'pending', statusText: '待执行' },
  { id: 3, time: '17:30', pond: '1-5号塘', amount: 45, feedType: '膨化料', method: '自动投饵', status: 'pending', statusText: '待执行' }
])

const inventory = ref([
  { id: 1, name: '生鱼膨化料', spec: '2.0mm', stock: 850, max: 2000, warning: 500 },
  { id: 2, name: '罗虾配合料', spec: '1.5mm', stock: 420, max: 1500, warning: 400 },
  { id: 3, name: '冰鲜饵料', spec: '冷冻', stock: 180, max: 500, warning: 100 }
])

const trendChartRef = ref(null)
let trendChart = null

const openSettings = () => ElMessage.success('打开投喂设置')
const viewPlan = () => ElMessage.success('查看投喂计划')
const executeFeeding = () => ElMessage.success('投喂指令已发送')
const modifyPlan = () => ElMessage.info('调整投喂计划')
const executeSchedule = (schedule) => ElMessage.success(`执行${schedule.time}投喂计划`)
const restock = () => ElMessage.success('补货申请已提交')

const initCharts = () => {
  if (trendChartRef.value) {
    trendChart = echarts.init(trendChartRef.value)
    trendChart.setOption({
      tooltip: {
        trigger: 'axis',
        backgroundColor: 'rgba(13, 35, 57, 0.9)',
        borderColor: 'rgba(103, 194, 58, 0.3)',
        textStyle: { color: '#fff' }
      },
      grid: {
        left: '3%',
        right: '4%',
        bottom: '3%',
        top: '10%',
        containLabel: true
      },
      xAxis: {
        type: 'category',
        data: ['周一', '周二', '周三', '周四', '周五', '周六', '周日'],
        axisLine: { lineStyle: { color: 'rgba(103, 194, 58, 0.3)' } },
        axisLabel: { color: '#c0c4cc', fontSize: 11 }
      },
      yAxis: {
        type: 'value',
        axisLine: { show: false },
        splitLine: { lineStyle: { color: 'rgba(103, 194, 58, 0.1)' } },
        axisLabel: { color: '#909399' }
      },
      series: [{
        type: 'bar',
        data: [120, 135, 128, 142, 135, 98, 75],
        itemStyle: {
          color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
            { offset: 0, color: '#67C23A' },
            { offset: 1, color: 'rgba(103, 194, 58, 0.3)' }
          ]),
          borderRadius: [4, 4, 0, 0]
        },
        barWidth: '50%'
      }]
    })
  }
}

const handleResize = () => trendChart?.resize()

onMounted(() => {
  initCharts()
  window.addEventListener('resize', handleResize)
})

onUnmounted(() => {
  window.removeEventListener('resize', handleResize)
  trendChart?.dispose()
})
</script>

<style lang="scss" scoped>
.precision-feeding {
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
  
  .header-info {
    h2 {
      font-size: 18px;
      font-weight: 600;
      color: #fff;
      margin: 0 0 4px 0;
    }
    span { font-size: 12px; color: #909399; }
  }
}

.feeding-stats {
  display: flex;
  gap: 16px;
  
  .stat-card {
    flex: 1;
    display: flex;
    align-items: center;
    padding: 16px;
    background: rgba(13, 35, 57, 0.85);
    border: 1px solid rgba(103, 194, 58, 0.3);
    border-radius: 8px;
    
    .stat-icon {
      width: 48px;
      height: 48px;
      border-radius: 12px;
      background: linear-gradient(135deg, #67C23A 0%, #529b2e 100%);
      display: flex;
      align-items: center;
      justify-content: center;
      margin-right: 16px;
      
      .el-icon { font-size: 24px; color: #fff; }
    }
    
    .stat-content {
      .stat-label { display: block; font-size: 12px; color: #909399; }
      .stat-value { font-size: 24px; font-weight: 700; color: #fff;
        .unit { font-size: 14px; color: #909399; }
      }
    }
  }
}

.page-body {
  flex: 1;
  display: flex;
  gap: 16px;
  overflow: hidden;
  
  .left-section { width: 340px; display: flex; flex-direction: column; gap: 16px; flex-shrink: 0; }
  .center-section { flex: 1; }
  .right-section { width: 280px; display: flex; flex-direction: column; gap: 16px; flex-shrink: 0; }
}

.panel-card {
  background: rgba(13, 35, 57, 0.85);
  border: 1px solid rgba(103, 194, 58, 0.3);
  border-radius: 8px;
  display: flex;
  flex-direction: column;
  overflow: hidden;
  
  &.full-height { height: 100%; }
  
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

.ai-suggestion {
  .suggestion-header {
    display: flex;
    align-items: center;
    gap: 8px;
    margin-bottom: 16px;
    font-size: 13px;
    color: #67C23A;
    
    .ai-icon { font-size: 18px; }
  }
  
  .suggestion-content {
    padding: 16px;
    background: rgba(103, 194, 58, 0.1);
    border-radius: 8px;
    margin-bottom: 16px;
    
    .suggestion-item {
      display: flex;
      justify-content: space-between;
      padding: 8px 0;
      border-bottom: 1px solid rgba(103, 194, 58, 0.1);
      
      &:last-child { border-bottom: none; }
      
      .label { font-size: 13px; color: #909399; }
      .value { font-size: 13px; color: #fff;
        &.highlight { font-size: 18px; font-weight: 700; color: #67C23A; }
      }
    }
  }
  
  .suggestion-reason {
    h5 { font-size: 12px; color: #fff; margin: 0 0 8px 0; }
    p { font-size: 12px; color: #c0c4cc; line-height: 1.6; margin: 0; }
  }
}

.quick-actions {
  display: flex;
  gap: 12px;
  margin-top: 16px;
  
  .el-button { flex: 1; }
}

.device-list {
  display: flex;
  flex-direction: column;
  gap: 10px;
  
  .device-item {
    display: flex;
    align-items: center;
    padding: 12px;
    background: rgba(103, 194, 58, 0.05);
    border-radius: 6px;
    
    .device-icon {
      width: 36px;
      height: 36px;
      border-radius: 8px;
      background: rgba(103, 194, 58, 0.1);
      display: flex;
      align-items: center;
      justify-content: center;
      margin-right: 12px;
      
      .el-icon { font-size: 18px; color: #909399; }
      
      &.active {
        background: rgba(103, 194, 58, 0.2);
        .el-icon { color: #67C23A; }
      }
    }
    
    .device-info {
      flex: 1;
      .device-name { display: block; font-size: 13px; color: #fff; }
      .device-status { font-size: 11px;
        &.on { color: #67C23A; }
        &.off { color: #909399; }
      }
    }
  }
}

.feeding-schedule {
  display: flex;
  flex-direction: column;
  gap: 12px;
  
  .schedule-item {
    display: flex;
    align-items: center;
    padding: 16px;
    background: rgba(13, 35, 57, 0.6);
    border: 1px solid rgba(103, 194, 58, 0.2);
    border-radius: 8px;
    
    &.completed { opacity: 0.7; }
    
    .schedule-time {
      width: 80px;
      text-align: center;
      
      .time { display: block; font-size: 18px; font-weight: 700; color: #fff; }
      .status-tag {
        font-size: 10px;
        padding: 2px 8px;
        border-radius: 4px;
        margin-top: 4px;
        display: inline-block;
        
        &.completed { background: rgba(103, 194, 58, 0.2); color: #67C23A; }
        &.pending { background: rgba(230, 162, 60, 0.2); color: #E6A23C; }
      }
    }
    
    .schedule-content {
      flex: 1;
      margin-left: 16px;
      
      .schedule-info {
        display: flex;
        align-items: center;
        gap: 12px;
        margin-bottom: 6px;
        
        .pond-name { font-size: 14px; font-weight: 500; color: #fff; }
        .feed-amount { font-size: 16px; font-weight: 700; color: #67C23A; }
      }
      
      .schedule-detail {
        font-size: 12px;
        color: #909399;
        display: flex;
        gap: 8px;
      }
    }
  }
}

.chart-container { width: 100%; height: 160px; }

.inventory-list {
  display: flex;
  flex-direction: column;
  gap: 12px;
  
  .inventory-item {
    display: flex;
    align-items: center;
    
    .inventory-info {
      flex: 1;
      .inventory-name { display: block; font-size: 13px; color: #fff; }
      .inventory-spec { font-size: 11px; color: #909399; }
    }
    
    .inventory-stock {
      width: 80px;
      text-align: right;
      
      .stock-value { display: block; font-size: 14px; font-weight: 600; color: #67C23A;
        &.warning { color: #E6A23C; }
      }
    }
  }
}

.restock-btn { width: 100%; margin-top: 16px; }
</style>
