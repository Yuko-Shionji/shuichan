<template>
  <div class="illegal-breeding-container">
    <div class="page-header">
      <h2 class="page-title">违规养殖识别</h2>
      <div class="header-actions">
        <el-button type="primary" icon="Search">快速搜索</el-button>
        <el-button type="success" icon="Plus">新增记录</el-button>
        <el-button type="warning" icon="Download">导出报表</el-button>
      </div>
    </div>

    <div class="filter-section">
      <el-form :inline="true" class="filter-form">
        <el-form-item label="区域筛选">
          <el-select v-model="filters.area" placeholder="选择区域">
            <el-option label="全部区域" value="all" />
            <el-option label="霞浦县" value="xiapu" />
            <el-option label="蕉城区" value="jiaocheng" />
            <el-option label="福鼎市" value="fuding" />
          </el-select>
        </el-form-item>

        <el-form-item label="时间范围">
          <el-date-picker
              v-model="filters.dateRange"
              type="daterange"
              range-separator="至"
              start-placeholder="开始日期"
              end-placeholder="结束日期"
          />
        </el-form-item>

        <el-form-item label="状态">
          <el-select v-model="filters.status" placeholder="选择状态">
            <el-option label="全部状态" value="all" />
            <el-option label="未处理" value="pending" />
            <el-option label="处理中" value="processing" />
            <el-option label="已处理" value="resolved" />
          </el-select>
        </el-form-item>

        <el-form-item>
          <el-button type="primary" @click="handleSearch">查询</el-button>
          <el-button @click="handleReset">重置</el-button>
        </el-form-item>
      </el-form>
    </div>

    <div class="stats-overview">
      <div class="stat-item" v-for="stat in overviewStats" :key="stat.label">
        <div class="stat-number">{{ stat.value }}</div>
        <div class="stat-label">{{ stat.label }}</div>
        <div class="stat-change" :class="stat.trend">
          {{ stat.change }}
        </div>
      </div>
    </div>

    <div class="content-grid">
      <div class="table-section">
        <el-table :data="tableData" style="width: 100%" class="data-table">
          <el-table-column prop="id" label="编号" width="80" />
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
          <el-table-column label="操作" width="120">
            <template #default="scope">
              <el-button size="small" @click="handleView(scope.row)">
                查看
              </el-button>
              <el-button size="small" type="primary" @click="handleProcess(scope.row)">
                处理
              </el-button>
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

      <div class="map-section">
        <div class="map-container">
          <div class="map-header">
            <h3>违规养殖分布图</h3>
            <div class="map-legend">
              <div class="legend-item">
                <span class="legend-dot" style="background: #ff4d4f;"></span>
                <span>未处理</span>
              </div>
              <div class="legend-item">
                <span class="legend-dot" style="background: #ffaa00;"></span>
                <span>处理中</span>
              </div>
              <div class="legend-item">
                <span class="legend-dot" style="background: #00ff88;"></span>
                <span>已处理</span>
              </div>
            </div>
          </div>

          <div class="map-content">
            <div class="mock-map">
              <div class="map-point"
                   v-for="point in mapPoints"
                   :key="point.id"
                   :style="point.style"
                   :class="point.status"
                   @click="handleMapPointClick(point)">
                <div class="point-tooltip">{{ point.location }}</div>
              </div>
            </div>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive } from 'vue'
import { ElMessage } from 'element-plus'

// 筛选条件
const filters = reactive({
  area: 'all',
  dateRange: [],
  status: 'all'
})

// 概览统计
const overviewStats = ref([
  { label: '今日新增', value: '12', change: '+3', trend: 'up' },
  { label: '未处理', value: '28', change: '-5', trend: 'down' },
  { label: '处理中', value: '15', change: '+2', trend: 'up' },
  { label: '已处理', value: '342', change: '+18', trend: 'up' },
  { label: '处理率', value: '92%', change: '+1.2%', trend: 'up' }
])

// 表格数据
const tableData = ref([
  { id: '001', location: '东经119°32′', area: '霞浦县', type: '超范围养殖', size: 12.5, detectedTime: '2024-01-15 08:30', status: '未处理' },
  { id: '002', location: '东经119°45′', area: '蕉城区', type: '非法网箱', size: 8.2, detectedTime: '2024-01-14 14:20', status: '处理中' },
  { id: '003', location: '东经120°03′', area: '福鼎市', type: '无证养殖', size: 15.8, detectedTime: '2024-01-13 11:45', status: '已处理' },
  { id: '004', location: '东经119°28′', area: '霞浦县', type: '禁养区养殖', size: 6.3, detectedTime: '2024-01-12 09:15', status: '未处理' },
  { id: '005', location: '东经119°51′', area: '蕉城区', type: '超密度养殖', size: 10.7, detectedTime: '2024-01-11 16:40', status: '处理中' },
  { id: '006', location: '东经120°10′', area: '福安市', type: '违规排污', size: 5.4, detectedTime: '2024-01-10 13:25', status: '已处理' },
  { id: '007', location: '东经119°35′', area: '霞浦县', type: '非法围垦', size: 18.2, detectedTime: '2024-01-09 10:50', status: '未处理' },
  { id: '008', location: '东经119°58′', area: '蕉城区', type: '超范围养殖', size: 7.9, detectedTime: '2024-01-08 15:30', status: '已处理' }
])

// 地图点数据
const mapPoints = ref([
  { id: 1, location: '霞浦县', status: 'pending', style: { top: '30%', left: '25%' } },
  { id: 2, location: '蕉城区', status: 'processing', style: { top: '45%', left: '50%' } },
  { id: 3, location: '福鼎市', status: 'resolved', style: { top: '35%', left: '70%' } },
  { id: 4, location: '福安市', status: 'resolved', style: { top: '60%', left: '40%' } },
  { id: 5, location: '霞浦县', status: 'pending', style: { top: '50%', left: '20%' } },
  { id: 6, location: '蕉城区', status: 'processing', style: { top: '65%', left: '60%' } }
])

// 分页
const currentPage = ref(1)
const pageSize = ref(10)
const total = ref(8)

// 方法
const getAreaType = (area) => {
  const areaMap = {
    '霞浦县': 'primary',
    '蕉城区': 'success',
    '福鼎市': 'warning',
    '福安市': 'info'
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

const handleSearch = () => {
  ElMessage.success('查询成功')
  // 实际应用中这里应该调用API
}

const handleReset = () => {
  filters.area = 'all'
  filters.dateRange = []
  filters.status = 'all'
  ElMessage.info('已重置筛选条件')
}

const handleView = (row) => {
  ElMessage.info(`查看记录: ${row.id}`)
}

const handleProcess = (row) => {
  ElMessage.success(`开始处理: ${row.id}`)
  // 实际应用中这里应该更新状态
}

const handleSizeChange = (size) => {
  pageSize.value = size
  // 实际应用中这里应该重新获取数据
}

const handleCurrentChange = (page) => {
  currentPage.value = page
  // 实际应用中这里应该重新获取数据
}

const handleMapPointClick = (point) => {
  ElMessage.info(`点击了 ${point.location} 的违规点`)
}
</script>

<style scoped>
.illegal-breeding-container {
  height: 100%;
  display: flex;
  flex-direction: column;
  gap: 20px;
}

.page-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding-bottom: 16px;
  border-bottom: 1px solid rgba(0, 150, 255, 0.1);
}

.page-title {
  color: #00ffff;
  font-size: 20px;
  font-weight: 600;
  margin: 0;
}

.header-actions {
  display: flex;
  gap: 10px;
}

.filter-section {
  background: rgba(0, 40, 80, 0.4);
  border: 1px solid rgba(0, 150, 255, 0.2);
  border-radius: 8px;
  padding: 20px;
}

.filter-form {
  margin: 0;
}

:deep(.el-form-item) {
  margin-bottom: 0;
}

:deep(.el-select),
:deep(.el-date-editor) {
  width: 180px;
}

.stats-overview {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(180px, 1fr));
  gap: 16px;
}

.stat-item {
  background: rgba(0, 40, 80, 0.4);
  border: 1px solid rgba(0, 150, 255, 0.2);
  border-radius: 8px;
  padding: 16px;
  text-align: center;
  transition: all 0.3s;
}

.stat-item:hover {
  transform: translateY(-2px);
  border-color: rgba(0, 200, 255, 0.4);
}

.stat-number {
  color: #00ffff;
  font-size: 28px;
  font-weight: 600;
  margin-bottom: 4px;
}

.stat-label {
  color: rgba(160, 208, 255, 0.8);
  font-size: 14px;
  margin-bottom: 4px;
}

.stat-change {
  font-size: 12px;
}

.stat-change.up {
  color: #00ff88;
}

.stat-change.down {
  color: #ff4d4f;
}

.content-grid {
  flex: 1;
  display: grid;
  grid-template-columns: 1fr 400px;
  gap: 20px;
  min-height: 0;
}

.table-section {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.data-table {
  flex: 1;
  background: transparent;
}

:deep(.data-table .el-table__header) {
  background: rgba(0, 30, 60, 0.6);
}

:deep(.data-table .el-table__row) {
  background: rgba(0, 40, 80, 0.3);
  transition: all 0.3s;
}

:deep(.data-table .el-table__row:hover) {
  background: rgba(0, 168, 232, 0.1);
}

.table-pagination {
  display: flex;
  justify-content: flex-end;
}

.map-section {
  display: flex;
  flex-direction: column;
}

.map-container {
  flex: 1;
  background: rgba(0, 40, 80, 0.4);
  border: 1px solid rgba(0, 150, 255, 0.2);
  border-radius: 8px;
  display: flex;
  flex-direction: column;
}

.map-header {
  padding: 16px;
  border-bottom: 1px solid rgba(0, 150, 255, 0.1);
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.map-header h3 {
  color: #e0f7ff;
  font-size: 16px;
  margin: 0;
}

.map-legend {
  display: flex;
  gap: 12px;
}

.legend-item {
  display: flex;
  align-items: center;
  gap: 6px;
  color: rgba(160, 208, 255, 0.8);
  font-size: 12px;
}

.legend-dot {
  width: 8px;
  height: 8px;
  border-radius: 50%;
}

.map-content {
  flex: 1;
  padding: 20px;
}

.mock-map {
  position: relative;
  width: 100%;
  height: 100%;
  background:
      linear-gradient(45deg,
      rgba(0, 50, 100, 0.3) 25%,
      transparent 25%,
      transparent 75%,
      rgba(0, 50, 100, 0.3) 75%),
      linear-gradient(45deg,
      rgba(0, 50, 100, 0.3) 25%,
      transparent 25%,
      transparent 75%,
      rgba(0, 50, 100, 0.3) 75%);
  background-size: 40px 40px;
  background-position: 0 0, 20px 20px;
  border-radius: 4px;
}

.map-point {
  position: absolute;
  width: 20px;
  height: 20px;
  border-radius: 50%;
  cursor: pointer;
  transition: all 0.3s;
}

.map-point:hover {
  transform: scale(1.5);
}

.map-point.pending {
  background: #ff4d4f;
  box-shadow: 0 0 10px #ff4d4f;
}

.map-point.processing {
  background: #ffaa00;
  box-shadow: 0 0 10px #ffaa00;
}

.map-point.resolved {
  background: #00ff88;
  box-shadow: 0 0 10px #00ff88;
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

.map-point:hover .point-tooltip {
  opacity: 1;
}
</style>