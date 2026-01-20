<!-- 优化后的 Index.vue - 保持简洁的仪表板 -->
<template>
  <div class="dashboard-container">
    <el-card class="dashboard-header">
      <div class="header-content">
        <div class="header-left">
          <h2>智慧水产综合看板</h2>
          <p class="subtitle">实时数据监测与智能分析</p>
        </div>
        <div class="header-right">
          <el-button type="primary" :icon="Refresh" @click="refreshData">刷新数据</el-button>
          <el-date-picker
              v-model="dateRange"
              type="daterange"
              range-separator="至"
              start-placeholder="开始日期"
              end-placeholder="结束日期"
              size="small"
          />
        </div>
      </div>
    </el-card>

    <div class="statistics-grid">
      <el-card v-for="stat in stats" :key="stat.label" class="stat-card">
        <div class="stat-content">
          <div class="stat-icon" :style="{ background: stat.color }">
            {{ stat.icon }}
          </div>
          <div class="stat-details">
            <div class="stat-value">{{ stat.value }}</div>
            <div class="stat-label">{{ stat.label }}</div>
            <div class="stat-trend" :class="stat.trendClass">
              {{ stat.trend }}%
            </div>
          </div>
        </div>
      </el-card>
    </div>

    <div class="chart-grid">
      <el-card class="chart-card">
        <template #header>
          <div class="chart-header">
            <span>养殖区域分布</span>
            <el-select v-model="areaType" size="small" style="width: 120px;">
              <el-option label="按类型" value="type" />
              <el-option label="按状态" value="status" />
            </el-select>
          </div>
        </template>
        <div class="chart-container">
          <!-- 这里可以放ECharts图表 -->
          <div class="chart-placeholder">📊 区域分布图</div>
        </div>
      </el-card>

      <el-card class="chart-card">
        <template #header>
          <div class="chart-header">
            <span>水质变化趋势</span>
            <el-select v-model="trendPeriod" size="small" style="width: 120px;">
              <el-option label="7天" value="7" />
              <el-option label="30天" value="30" />
              <el-option label="90天" value="90" />
            </el-select>
          </div>
        </template>
        <div class="chart-container">
          <div class="chart-placeholder">📈 趋势折线图</div>
        </div>
      </el-card>
    </div>

    <div class="data-grid">
      <el-card class="data-card">
        <template #header>
          <div class="data-header">
            <span>近期预警事件</span>
            <el-button type="primary" size="small" link>查看更多</el-button>
          </div>
        </template>
        <el-table :data="alerts" style="width: 100%">
          <el-table-column prop="time" label="时间" width="180" />
          <el-table-column prop="location" label="位置" />
          <el-table-column prop="type" label="类型">
            <template #default="scope">
              <el-tag :type="getAlertType(scope.row.type)" size="small">
                {{ scope.row.type }}
              </el-tag>
            </template>
          </el-table-column>
          <el-table-column prop="status" label="状态">
            <template #default="scope">
              <el-tag :type="scope.row.status === '已处理' ? 'success' : 'warning'" size="small">
                {{ scope.row.status }}
              </el-tag>
            </template>
          </el-table-column>
        </el-table>
      </el-card>

      <el-card class="data-card">
        <template #header>
          <div class="data-header">
            <span>系统运行状态</span>
            <el-tag type="success" size="small">运行正常</el-tag>
          </div>
        </template>
        <div class="system-status">
          <div class="status-item" v-for="item in systemStatus" :key="item.label">
            <div class="status-label">{{ item.label }}</div>
            <div class="status-value">{{ item.value }}</div>
            <div class="status-progress">
              <el-progress
                  :percentage="item.percentage"
                  :status="item.status"
                  :stroke-width="8"
                  :show-text="false"
              />
            </div>
          </div>
        </div>
      </el-card>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive } from 'vue'
import { Refresh } from '@element-plus/icons-vue'

const dateRange = ref([])
const areaType = ref('type')
const trendPeriod = ref('7')

const stats = reactive([
  { label: '养殖海域面积', value: '1,240 km²', icon: '🌊', color: '#1890ff', trend: '+2.5', trendClass: 'positive' },
  { label: '合规养殖场', value: '328 家', icon: '🏭', color: '#52c41a', trend: '+1.2', trendClass: 'positive' },
  { label: '今日预警数', value: '7 条', icon: '🚨', color: '#fa8c16', trend: '-3.1', trendClass: 'negative' },
  { label: '执法任务', value: '2 项', icon: '👮', color: '#ff4d4f', trend: '0', trendClass: 'neutral' },
  { label: '水质达标率', value: '92.5%', icon: '💧', color: '#722ed1', trend: '+0.8', trendClass: 'positive' },
  { label: '可溯源产品', value: '12,450 件', icon: '🔍', color: '#13c2c2', trend: '+5.2', trendClass: 'positive' }
])

const alerts = reactive([
  { time: '2025-01-14 14:30', location: '霞浦三号网箱', type: '水质预警', status: '已处理' },
  { time: '2025-01-14 10:15', location: '宁德五号养殖区', type: '密度超标', status: '处理中' },
  { time: '2025-01-14 08:45', location: '福鼎一号池塘', type: '设备故障', status: '已处理' },
  { time: '2025-01-13 16:20', location: '蕉城养殖基地', type: '尾水超标', status: '处理中' }
])

const systemStatus = reactive([
  { label: 'CPU使用率', value: '32%', percentage: 32, status: 'success' },
  { label: '内存使用率', value: '65%', percentage: 65, status: 'warning' },
  { label: '存储空间', value: '78%', percentage: 78, status: 'normal' },
  { label: '网络延迟', value: '45ms', percentage: 25, status: 'success' }
])

const getAlertType = (type) => {
  const typeMap = {
    '水质预警': 'primary',
    '密度超标': 'warning',
    '设备故障': 'danger',
    '尾水超标': 'info'
  }
  return typeMap[type] || 'default'
}

const refreshData = () => {
  // 刷新数据逻辑
  console.log('刷新数据')
}
</script>

<style scoped>
.dashboard-container {
  padding: 20px;
  background: linear-gradient(135deg, #f5f7fa 0%, #e4e8f0 100%);
  min-height: 100vh;
}

.dashboard-header {
  margin-bottom: 24px;
  background: linear-gradient(90deg, #ffffff, #f8fbfd);
  border: none;
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.08);

  .header-content {
    display: flex;
    justify-content: space-between;
    align-items: center;
  }

  .header-left {
    h2 {
      margin: 0;
      font-size: 24px;
      font-weight: 600;
      color: #1f2d3d;
    }

    .subtitle {
      margin: 8px 0 0;
      color: #8492a6;
      font-size: 14px;
    }
  }
}

.statistics-grid {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(300px, 1fr));
  gap: 20px;
  margin-bottom: 24px;
}

.stat-card {
  border: none;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.08);
  border-radius: 12px;
  transition: all 0.3s ease;

  &:hover {
    transform: translateY(-4px);
    box-shadow: 0 8px 20px rgba(0, 0, 0, 0.12);
  }

  .stat-content {
    display: flex;
    align-items: center;
    gap: 20px;
  }

  .stat-icon {
    width: 60px;
    height: 60px;
    border-radius: 12px;
    display: flex;
    align-items: center;
    justify-content: center;
    font-size: 28px;
    color: white;
  }

  .stat-details {
    flex: 1;

    .stat-value {
      font-size: 28px;
      font-weight: 700;
      color: #1f2d3d;
      margin-bottom: 4px;
    }

    .stat-label {
      font-size: 14px;
      color: #8492a6;
      margin-bottom: 8px;
    }

    .stat-trend {
      font-size: 12px;
      font-weight: 500;

      &.positive {
        color: #52c41a;
      }

      &.negative {
        color: #ff4d4f;
      }

      &.neutral {
        color: #8492a6;
      }
    }
  }
}

.chart-grid {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(500px, 1fr));
  gap: 20px;
  margin-bottom: 24px;
}

.chart-card {
  border: none;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.08);
  border-radius: 12px;

  .chart-header {
    display: flex;
    justify-content: space-between;
    align-items: center;

    span {
      font-size: 16px;
      font-weight: 600;
      color: #1f2d3d;
    }
  }

  .chart-container {
    height: 320px;
    display: flex;
    align-items: center;
    justify-content: center;

    .chart-placeholder {
      color: #8492a6;
      font-size: 16px;
      padding: 40px;
      background: #f8f9fa;
      border-radius: 8px;
      border: 2px dashed #dee2e6;
      width: 100%;
      text-align: center;
    }
  }
}

.data-grid {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(500px, 1fr));
  gap: 20px;
}

.data-card {
  border: none;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.08);
  border-radius: 12px;

  .data-header {
    display: flex;
    justify-content: space-between;
    align-items: center;

    span {
      font-size: 16px;
      font-weight: 600;
      color: #1f2d3d;
    }
  }
}

.system-status {
  .status-item {
    margin-bottom: 20px;

    &:last-child {
      margin-bottom: 0;
    }

    .status-label {
      display: flex;
      justify-content: space-between;
      margin-bottom: 8px;
      font-size: 14px;
      color: #5e6c84;
    }

    .status-value {
      font-weight: 600;
      color: #1f2d3d;
    }

    .status-progress {
      margin-top: 8px;
    }
  }
}

/* 响应式设计 */
@media (max-width: 768px) {
  .statistics-grid,
  .chart-grid,
  .data-grid {
    grid-template-columns: 1fr;
  }

  .chart-card .chart-container {
    height: 250px;
  }

  .dashboard-header .header-content {
    flex-direction: column;
    gap: 16px;
    align-items: flex-start;
  }
}
</style>