<!-- src/views/marine-supervision/IllegalBreeding.vue -->
<template>
  <div class="page-container">
    <!-- 页面标题 -->
    <div class="page-header">
      <div class="header-content">
        <h1 class="page-title">违规养殖识别</h1>
        <p class="page-subtitle">基于卫星遥感与AI识别技术，实时监测违规养殖行为</p>
      </div>
      <div class="header-actions">
        <el-button type="primary" :icon="Refresh" @click="refreshData">刷新数据</el-button>
        <el-button type="success" :icon="Download" @click="exportData">导出报告</el-button>
        <el-button type="warning" :icon="Setting" @click="showSettings">分析设置</el-button>
      </div>
    </div>

    <!-- 统计卡片 -->
    <div class="stats-grid">
      <div class="stat-item">
        <div class="stat-icon">🔍</div>
        <div class="stat-value">28</div>
        <div class="stat-label">今日识别违规</div>
        <div class="stat-trend positive">+12%</div>
      </div>
      <div class="stat-item">
        <div class="stat-icon">✅</div>
        <div class="stat-value">342</div>
        <div class="stat-label">累计处理完成</div>
        <div class="stat-trend positive">+8%</div>
      </div>
      <div class="stat-item">
        <div class="stat-icon">⏰</div>
        <div class="stat-value">15</div>
        <div class="stat-label">处理中任务</div>
        <div class="stat-trend negative">-3%</div>
      </div>
      <div class="stat-item">
        <div class="stat-icon">📈</div>
        <div class="stat-value">92%</div>
        <div class="stat-label">处理效率</div>
        <div class="stat-trend positive">+2.5%</div>
      </div>
    </div>

    <!-- 主要内容区域 -->
    <div class="content-grid">
      <div class="left-column">
        <!-- 违规分布地图 -->
        <div class="tech-card">
          <div class="card-header">
            <h3>违规养殖分布图</h3>
            <div class="card-actions">
              <el-select v-model="mapType" size="small" style="width: 120px;">
                <el-option label="热力图" value="heat" />
                <el-option label="点位图" value="point" />
                <el-option label="区域图" value="area" />
              </el-select>
            </div>
          </div>
          <div class="card-body">
            <div class="map-container">
<<<<<<< HEAD
              <div class="map-title">恒兴、太二养殖区域违规分布</div>
=======
              <div class="map-title">宁德市海域违规养殖分布</div>
>>>>>>> 14f98122adc0e36a1614231645ab1e38410aaff0
              <!-- 这里可以放地图组件 -->
              <div class="mock-map">
                <div class="map-point"
                     v-for="point in mapPoints"
                     :key="point.id"
                     :style="{ left: point.x + '%', top: point.y + '%' }"
                     :class="point.status"
                     @click="handlePointClick(point)">
                  <div class="point-tooltip">{{ point.name }}</div>
                </div>
              </div>
              <div class="map-legend">
                <div class="legend-item"><span class="legend-dot danger"></span>未处理</div>
                <div class="legend-item"><span class="legend-dot warning"></span>处理中</div>
                <div class="legend-item"><span class="legend-dot success"></span>已处理</div>
              </div>
            </div>
          </div>
        </div>
      </div>

      <div class="right-column">
        <!-- 数据表格 -->
        <div class="tech-card">
          <div class="card-header">
            <h3>违规识别记录</h3>
            <div class="card-actions">
              <el-input v-model="searchQuery" placeholder="搜索..." size="small" style="width: 200px;" clearable>
                <template #prefix>
                  <el-icon><Search /></el-icon>
                </template>
              </el-input>
            </div>
          </div>
          <div class="card-body">
            <el-table :data="filteredData" class="data-table" style="width: 100%" stripe>
              <el-table-column prop="id" label="ID" width="80" />
              <el-table-column prop="location" label="位置" width="120" />
              <el-table-column prop="area" label="区域" width="100">
                <template #default="scope">
                  <el-tag :type="getAreaType(scope.row.area)" size="small">
                    {{ scope.row.area }}
                  </el-tag>
                </template>
              </el-table-column>
              <el-table-column prop="type" label="违规类型" width="120" />
              <el-table-column prop="size" label="面积(亩)" width="100" />
              <el-table-column prop="detectedTime" label="发现时间" width="140" />
              <el-table-column prop="status" label="状态" width="100">
                <template #default="scope">
                  <el-tag :type="getStatusType(scope.row.status)" size="small">
                    {{ scope.row.status }}
                  </el-tag>
                </template>
              </el-table-column>
              <el-table-column label="操作" width="120" fixed="right">
                <template #default="scope">
                  <el-button size="small" @click="handleView(scope.row)">查看</el-button>
                  <el-button size="small" type="primary" @click="handleProcess(scope.row)">处理</el-button>
                </template>
              </el-table-column>
            </el-table>

            <div class="table-pagination">
              <el-pagination
                  v-model:current-page="currentPage"
                  v-model:page-size="pageSize"
                  :page-sizes="[10, 20, 50, 100]"
                  :small="true"
                  layout="total, sizes, prev, pager, next, jumper"
                  :total="total"
                  @size-change="handleSizeChange"
                  @current-change="handleCurrentChange"
              />
            </div>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, computed } from 'vue'
import { Refresh, Download, Setting, Search } from '@element-plus/icons-vue'
import { ElMessage } from 'element-plus'

// 数据
const mapType = ref('heat')
const searchQuery = ref('')
const currentPage = ref(1)
const pageSize = ref(10)
const total = ref(100)

const mapPoints = reactive([
<<<<<<< HEAD
  { id: 1, name: '恒兴惠州养殖基地', x: 25, y: 30, status: 'danger' },
  { id: 2, name: '恒兴南沙养殖基地', x: 50, y: 45, status: 'warning' },
  { id: 3, name: '恒兴番禺养殖基地', x: 70, y: 35, status: 'success' },
  { id: 4, name: '太二河源东源工厂化基地', x: 40, y: 60, status: 'success' },
  { id: 5, name: '太二佛山土塘养殖基地', x: 20, y: 50, status: 'danger' },
  { id: 6, name: '恒兴惠州养殖基地', x: 60, y: 65, status: 'warning' }
])

const tableData = reactive([
  { id: '001', location: '恒兴惠州养殖基地', area: '恒兴集团', type: '超范围养殖', size: 12.5, detectedTime: '2024-01-15 08:30', status: '未处理' },
  { id: '002', location: '恒兴南沙养殖基地', area: '恒兴集团', type: '非法网箱', size: 8.2, detectedTime: '2024-01-14 14:20', status: '处理中' },
  { id: '003', location: '恒兴番禺养殖基地', area: '恒兴集团', type: '无证养殖', size: 15.8, detectedTime: '2024-01-13 11:45', status: '已处理' },
  { id: '004', location: '太二河源东源工厂化基地', area: '太二集团', type: '禁养区养殖', size: 6.3, detectedTime: '2024-01-12 09:15', status: '未处理' },
  { id: '005', location: '太二佛山土塘养殖基地', area: '太二集团', type: '超密度养殖', size: 10.7, detectedTime: '2024-01-11 16:40', status: '处理中' }
=======
  { id: 1, name: '霞浦县', x: 25, y: 30, status: 'danger' },
  { id: 2, name: '蕉城区', x: 50, y: 45, status: 'warning' },
  { id: 3, name: '福鼎市', x: 70, y: 35, status: 'success' },
  { id: 4, name: '福安市', x: 40, y: 60, status: 'success' },
  { id: 5, name: '霞浦县', x: 20, y: 50, status: 'danger' },
  { id: 6, name: '蕉城区', x: 60, y: 65, status: 'warning' }
])

const tableData = reactive([
  { id: '001', location: '东经119°32′', area: '霞浦县', type: '超范围养殖', size: 12.5, detectedTime: '2024-01-15 08:30', status: '未处理' },
  { id: '002', location: '东经119°45′', area: '蕉城区', type: '非法网箱', size: 8.2, detectedTime: '2024-01-14 14:20', status: '处理中' },
  { id: '003', location: '东经120°03′', area: '福鼎市', type: '无证养殖', size: 15.8, detectedTime: '2024-01-13 11:45', status: '已处理' },
  { id: '004', location: '东经119°28′', area: '霞浦县', type: '禁养区养殖', size: 6.3, detectedTime: '2024-01-12 09:15', status: '未处理' },
  { id: '005', location: '东经119°51′', area: '蕉城区', type: '超密度养殖', size: 10.7, detectedTime: '2024-01-11 16:40', status: '处理中' }
>>>>>>> 14f98122adc0e36a1614231645ab1e38410aaff0
])

// 计算属性
const filteredData = computed(() => {
  if (!searchQuery.value) return tableData
  return tableData.filter(item =>
      item.location.includes(searchQuery.value) ||
      item.area.includes(searchQuery.value) ||
      item.type.includes(searchQuery.value)
  )
})

// 方法
const getAreaType = (area) => {
  const areaMap = {
<<<<<<< HEAD
    '恒兴集团': 'primary',
    '太二集团': 'success'
=======
    '霞浦县': 'primary',
    '蕉城区': 'success',
    '福鼎市': 'warning',
    '福安市': 'info'
>>>>>>> 14f98122adc0e36a1614231645ab1e38410aaff0
  }
  return areaMap[area] || 'default'
}

const getStatusType = (status) => {
  const statusMap = {
    '未处理': 'danger',
    '处理中': 'warning',
    '已处理': 'success'
  }
  return statusMap[status] || 'info'
}

const refreshData = () => {
  ElMessage.success('数据已刷新')
}

const exportData = () => {
  ElMessage.info('导出功能开发中...')
}

const showSettings = () => {
  ElMessage.info('设置功能开发中...')
}

const handlePointClick = (point) => {
  ElMessage.info(`点击了 ${point.name} 的违规点`)
}

const handleView = (row) => {
  ElMessage.info(`查看记录: ${row.id}`)
}

const handleProcess = (row) => {
  ElMessage.success(`开始处理: ${row.id}`)
}

const handleSizeChange = (size) => {
  pageSize.value = size
}

const handleCurrentChange = (page) => {
  currentPage.value = page
}
</script>

<style scoped>
@import '@/styles/page-styles.scss';

.content-grid {
  display: grid;
  grid-template-columns: 1fr 400px;
  gap: 20px;
  margin-bottom: 20px;
}

.header-content {
  flex: 1;
}

.header-actions {
  display: flex;
  gap: 10px;
}

.stat-trend {
  font-size: 12px;
  margin-top: 5px;

  &.positive {
    color: #00ff88;
  }

  &.negative {
    color: #ff4d4f;
  }
}

.mock-map {
  position: relative;
  width: 100%;
  height: 300px;
  background: linear-gradient(135deg, #0a1e3a, #0c2444);
  border-radius: 8px;
  margin-bottom: 20px;
}

.map-point {
  position: absolute;
  width: 12px;
  height: 12px;
  border-radius: 50%;
  cursor: pointer;
  transform: translate(-50%, -50%);
  transition: all 0.3s;

  &.danger {
    background: #ff4d4f;
    box-shadow: 0 0 10px #ff4d4f;
  }

  &.warning {
    background: #ffaa00;
    box-shadow: 0 0 10px #ffaa00;
  }

  &.success {
    background: #00ff88;
    box-shadow: 0 0 10px #00ff88;
  }

  &:hover {
    transform: translate(-50%, -50%) scale(1.5);

    .point-tooltip {
      opacity: 1;
    }
  }
}

.point-tooltip {
  position: absolute;
  bottom: 100%;
  left: 50%;
  transform: translateX(-50%);
  background: rgba(0, 30, 60, 0.9);
  color: #e0f7ff;
  padding: 4px 8px;
  border-radius: 4px;
  font-size: 12px;
  white-space: nowrap;
  opacity: 0;
  transition: opacity 0.3s;
  pointer-events: none;
}

.map-legend {
  display: flex;
  gap: 20px;
  justify-content: center;
  margin-top: 20px;
}

.legend-item {
  display: flex;
  align-items: center;
  gap: 8px;
  color: rgba(160, 208, 255, 0.8);
  font-size: 12px;
}

.legend-dot {
  width: 10px;
  height: 10px;
  border-radius: 50%;

  &.danger {
    background: #ff4d4f;
  }

  &.warning {
    background: #ffaa00;
  }

  &.success {
    background: #00ff88;
  }
}

.table-pagination {
  display: flex;
  justify-content: flex-end;
  margin-top: 20px;
}

@media (max-width: 1200px) {
  .content-grid {
    grid-template-columns: 1fr;
  }

  .header-actions {
    flex-wrap: wrap;
  }
}
</style>