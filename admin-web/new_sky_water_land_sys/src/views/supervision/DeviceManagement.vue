<template>
  <div class="device-management">
    <div class="page-header">
      <div class="header-stats">
        <div class="stat-item">
          <span class="stat-value">{{ deviceStats.total }}</span>
          <span class="stat-label">设备总数</span>
        </div>
        <div class="stat-item online">
          <span class="stat-value">{{ deviceStats.online }}</span>
          <span class="stat-label">在线设备</span>
        </div>
        <div class="stat-item warning">
          <span class="stat-value">{{ deviceStats.offline }}</span>
          <span class="stat-label">离线设备</span>
        </div>
        <div class="stat-item danger">
          <span class="stat-value">{{ deviceStats.fault }}</span>
          <span class="stat-label">故障设备</span>
        </div>
      </div>
      <div class="header-actions">
        <el-button type="primary" :icon="Plus" @click="addDevice">添加设备</el-button>
        <el-button :icon="Refresh" @click="refreshDevices">刷新状态</el-button>
      </div>
    </div>
    
    <div class="device-body">
      <div class="device-categories">
        <div 
          class="category-item" 
          v-for="cat in categories" 
          :key="cat.id"
          :class="{ active: selectedCategory === cat.id }"
          @click="selectCategory(cat.id)"
        >
          <el-icon class="cat-icon"><component :is="cat.icon" /></el-icon>
          <span class="cat-name">{{ cat.name }}</span>
          <span class="cat-count">{{ cat.count }}</span>
        </div>
      </div>
      
      <div class="device-list">
        <div class="panel-card full-height">
          <div class="card-header">
            <span class="title">设备列表</span>
            <div class="header-controls">
              <el-input v-model="searchKeyword" placeholder="搜索设备" style="width: 200px" clearable>
                <template #prefix><el-icon><Search /></el-icon></template>
              </el-input>
              <el-dropdown @command="handleDropdownCommand" trigger="click">
                <el-button type="primary" size="small">
                  更多操作<el-icon class="el-icon--right"><arrow-down /></el-icon>
                </el-button>
                <template #dropdown>
                  <el-dropdown-menu>
                    <el-dropdown-item command="export">导出设备列表</el-dropdown-item>
                    <el-dropdown-item command="batchMaintain">批量维护</el-dropdown-item>
                    <el-dropdown-item command="viewMap">查看设备地图</el-dropdown-item>
                  </el-dropdown-menu>
                </template>
              </el-dropdown>
            </div>
          </div>
          <div class="card-body">
            <div class="table-container">
              <el-table :data="filteredDevices" style="width: 100%" height="100%">
                <el-table-column prop="id" label="设备编号" width="120" />
                <el-table-column prop="name" label="设备名称" width="150" />
                <el-table-column prop="type" label="设备类型" width="100" />
                <el-table-column prop="location" label="安装位置" width="150" />
                <el-table-column prop="status" label="状态" width="100">
                  <template #default="{ row }">
                    <el-tag :type="getStatusType(row.status)" size="small">
                      {{ row.statusText }}
                    </el-tag>
                  </template>
                </el-table-column>
                <el-table-column prop="lastUpdate" label="最后更新" width="160" />
                <el-table-column label="操作" fixed="right" width="200">
                  <template #default="{ row }">
                    <el-button type="primary" text size="small" @click="viewDevice(row)">详情</el-button>
                    <el-button type="warning" text size="small" @click="maintainDevice(row)">维护</el-button>
                    <el-button type="danger" text size="small" @click="removeDevice(row)">移除</el-button>
                  </template>
                </el-table-column>
              </el-table>
            </div>
            <div class="expand-section" v-show="showExpandSection">
              <div class="expand-header" @click="toggleExpand">
                <span>展开更多内容</span>
                <el-icon :class="{ 'rotate': showExpandContent }"><arrow-down /></el-icon>
              </div>
              <div class="expand-content" v-show="showExpandContent">
                <div class="additional-info">
                  <h4>设备统计详情</h4>
                  <div class="stats-grid">
                    <div class="stat-item">
                      <span class="stat-label">今日新增设备</span>
                      <span class="stat-value">3</span>
                    </div>
                    <div class="stat-item">
                      <span class="stat-label">本周维护设备</span>
                      <span class="stat-value">12</span>
                    </div>
                    <div class="stat-item">
                      <span class="stat-label">本月故障设备</span>
                      <span class="stat-value">8</span>
                    </div>
                    <div class="stat-item">
                      <span class="stat-label">设备完好率</span>
                      <span class="stat-value">95.6%</span>
                    </div>
                  </div>
                  <div class="recent-activities">
                    <h4>最近活动</h4>
                    <ul>
                      <li>2024-03-15 10:30: 无人机1号完成例行巡检</li>
                      <li>2024-03-15 09:45: 水质传感器45恢复正常</li>
                      <li>2024-03-15 08:20: 岸基摄像头23离线告警</li>
                      <li>2024-03-14 16:15: 新增无人船2号</li>
                    </ul>
                  </div>
                </div>
              </div>
            </div>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, computed } from 'vue'
import { ElMessage } from 'element-plus'
import { Plus, Refresh, Search, Position, VideoCamera, Odometer, Cpu, Ship } from '@element-plus/icons-vue'

const selectedCategory = ref('all')
const searchKeyword = ref('')
const showExpandSection = ref(true)
const showExpandContent = ref(false)

const deviceStats = ref({
  total: 143,
  online: 136,
  offline: 5,
  fault: 2
})

const categories = ref([
  { id: 'all', name: '全部设备', icon: 'Cpu', count: 143 },
  { id: 'drone', name: '无人机', icon: 'Position', count: 3 },
  { id: 'boat', name: '无人船', icon: 'Ship', count: 2 },
  { id: 'camera', name: '摄像头', icon: 'VideoCamera', count: 52 },
  { id: 'sensor', name: '传感器', icon: 'Odometer', count: 86 }
])

const deviceList = ref([
  { id: 'DRN-001', name: '无人机1号', type: '无人机', location: '恒兴南沙基地', status: 'online', statusText: '在线', lastUpdate: '2024-03-15 10:30:00' },
  { id: 'BT-001', name: '无人船1号', type: '无人船', location: '恒兴南沙基地', status: 'online', statusText: '在线', lastUpdate: '2024-03-15 10:28:00' },
  { id: 'CAM-001', name: '岸基摄像头1', type: '摄像头', location: '恒兴南沙基地-1号塘', status: 'online', statusText: '在线', lastUpdate: '2024-03-15 10:30:00' },
  { id: 'CAM-023', name: '岸基摄像头23', type: '摄像头', location: '肇庆示范点1', status: 'offline', statusText: '离线', lastUpdate: '2024-03-15 06:00:00' },
  { id: 'SEN-001', name: '水质传感器1', type: '传感器', location: '恒兴南沙基地-1号塘', status: 'online', statusText: '在线', lastUpdate: '2024-03-15 10:30:00' },
  { id: 'SEN-045', name: '水质传感器45', type: '传感器', location: '太二基地1-3号塘', status: 'fault', statusText: '故障', lastUpdate: '2024-03-15 08:15:00' }
])

const filteredDevices = computed(() => {
  let result = deviceList.value
  if (selectedCategory.value !== 'all') {
    const typeMap = { drone: '无人机', boat: '无人船', camera: '摄像头', sensor: '传感器' }
    result = result.filter(d => d.type === typeMap[selectedCategory.value])
  }
  if (searchKeyword.value) {
    result = result.filter(d => d.name.includes(searchKeyword.value) || d.id.includes(searchKeyword.value))
  }
  return result
})

const getStatusType = (status) => {
  const types = { online: 'success', offline: 'warning', fault: 'danger' }
  return types[status] || 'info'
}

const selectCategory = (id) => { selectedCategory.value = id }
const addDevice = () => ElMessage.success('添加设备')
const refreshDevices = () => ElMessage.success('设备状态已刷新')
const viewDevice = (device) => ElMessage.info(`查看设备: ${device.name}`)
const maintainDevice = (device) => ElMessage.info(`维护设备: ${device.name}`)
const removeDevice = (device) => ElMessage.info(`移除设备: ${device.name}`)

const toggleExpand = () => {
  showExpandContent.value = !showExpandContent.value
}

const handleDropdownCommand = (command) => {
  switch(command) {
    case 'export':
      ElMessage.success('设备列表导出中...')
      break
    case 'batchMaintain':
      ElMessage.success('批量维护功能已启动')
      break
    case 'viewMap':
      ElMessage.success('正在跳转到设备地图页面')
      break
  }
}
</script>

<style lang="scss" scoped>
.device-management {
  width: 100%;
  min-height: 20%;
  display: flex;
  flex-direction: column;

  overflow: auto;
  padding-bottom: 10px;
}

.page-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 16px;
  background: rgba(13, 35, 57, 0.85);
  border: 1px solid rgba(64, 158, 255, 0.3);
  border-radius: 8px;
  
  .header-stats {
    display: flex;
    gap: 40px;
    
    .stat-item {
      display: flex;
      flex-direction: column;
      
      .stat-value { font-size: 28px; font-weight: 700; color: #fff; }
      .stat-label { font-size: 12px; color: #909399; }
      
      &.online .stat-value { color: #67C23A; }
      &.warning .stat-value { color: #E6A23C; }
      &.danger .stat-value { color: #F56C6C; }
    }
  }
}

.device-body {
  flex: 1;
  display: flex;
  gap: 16px;
  overflow: visible;
  min-height: 600px;
}

.device-categories {
  width: 200px;
  display: flex;
  flex-direction: column;
  gap: 8px;
  flex-shrink: 0;
  
  .category-item {
    display: flex;
    align-items: center;
    padding: 12px 16px;
    background: rgba(13, 35, 57, 0.85);
    border: 1px solid rgba(64, 158, 255, 0.2);
    border-radius: 8px;
    cursor: pointer;
    transition: all 0.3s ease;
    
    &:hover, &.active {
      background: rgba(64, 158, 255, 0.15);
      border-color: rgba(64, 158, 255, 0.4);
    }
    
    .cat-icon { font-size: 20px; color: #409EFF; margin-right: 12px; }
    .cat-name { flex: 1; font-size: 14px; color: #fff; }
    .cat-count { font-size: 12px; color: #909399; background: rgba(64, 158, 255, 0.1); padding: 2px 8px; border-radius: 10px; }
  }
}

.device-list {
  flex: 1;
  overflow: hidden;
  display: flex;
  flex-direction: column;
}

.panel-card {
  background: rgba(13, 35, 57, 0.85);
  border: 1px solid rgba(64, 158, 255, 0.3);
  border-radius: 8px;
  display: flex;
  flex-direction: column;
  overflow: hidden;
  
  &.full-height { 
    height: 100%; 
    display: flex;
    flex-direction: column;
  }
  
  .card-header {
    display: flex;
    align-items: center;
    justify-content: space-between;
    padding: 12px 16px;
    border-bottom: 1px solid rgba(64, 158, 255, 0.15);
    flex-shrink: 0;
    
    .title { font-size: 14px; font-weight: 600; color: #fff; }
  }
  
  .card-body { 
    flex: 1; 
    padding: 16px; 
    overflow: auto; 
    display: flex;
    flex-direction: column;
  }
}

.header-controls {
  display: flex;
  align-items: center;
  gap: 12px;
}

.table-container {
  flex: 1;
  overflow: hidden;
  display: flex;
  flex-direction: column;
}

.expand-section {
  margin-top: 16px;
  border-top: 1px solid rgba(64, 158, 255, 0.2);
  
  .expand-header {
    display: flex;
    align-items: center;
    justify-content: space-between;
    padding: 12px 0;
    cursor: pointer;
    color: #409eff;
    font-weight: 500;
    
    .el-icon {
      transition: transform 0.3s ease;
      
      &.rotate {
        transform: rotate(180deg);
      }
    }
  }
  
  .expand-content {
    padding: 16px 0;
    
    .additional-info {
      h4 {
        color: #fff;
        margin-bottom: 12px;
        font-size: 16px;
      }
      
      .stats-grid {
        display: grid;
        grid-template-columns: repeat(2, 1fr);
        gap: 16px;
        margin-bottom: 20px;
        
        .stat-item {
          display: flex;
          flex-direction: column;
          padding: 12px;
          background: rgba(64, 158, 255, 0.1);
          border-radius: 6px;
          border: 1px solid rgba(64, 158, 255, 0.2);
          
          .stat-label {
            font-size: 12px;
            color: #909399;
            margin-bottom: 4px;
          }
          
          .stat-value {
            font-size: 18px;
            font-weight: 600;
            color: #409eff;
          }
        }
      }
      
      .recent-activities {
        h4 {
          color: #fff;
          margin-bottom: 12px;
        }
        
        ul {
          list-style: none;
          padding: 0;
          margin: 0;
          
          li {
            padding: 8px 12px;
            background: rgba(0, 0, 0, 0.2);
            border-radius: 4px;
            margin-bottom: 8px;
            color: #c0c4cc;
            font-size: 13px;
            border-left: 3px solid #409eff;
          }
        }
      }
    }
  }
}
</style>
