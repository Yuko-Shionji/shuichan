<template>
  <div class="cages-container">
    <div class="page-header">
      <h1>网箱管理</h1>
    </div>
    
    <div class="cages-grid">
      <div v-for="cage in cages" :key="cage.id" class="cage-card">
        <div class="cage-header">
          <h3>{{ cage.name }}</h3>
          <el-tag :type="cage.status === 'normal' ? 'success' : 'warning'">
            {{ cage.status === 'normal' ? '正常' : '维护中' }}
          </el-tag>
        </div>
        
        <div class="cage-info">
          <div class="info-item">
            <span class="label">位置:</span>
            <span class="value">{{ cage.location }}</span>
          </div>
          <div class="info-item">
            <span class="label">容量:</span>
            <span class="value">{{ cage.capacity }}m³</span>
          </div>
          <div class="info-item">
            <span class="label">养殖品种:</span>
            <span class="value">{{ cage.species }}</span>
          </div>
          <div class="info-item">
            <span class="label">负责人:</span>
            <span class="value">{{ cage.manager }}</span>
          </div>
        </div>
        
        <div class="cage-actions">
          <el-button type="primary" size="small">查看详情</el-button>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'

const cages = ref([
  // 模拟数据
  { id: 'cage_001', name: '网箱1号', location: 'A区1号', capacity: 500, species: '大黄鱼', manager: '张三', status: 'normal' },
  { id: 'cage_002', name: '网箱2号', location: 'A区2号', capacity: 500, species: '大黄鱼', manager: '李四', status: 'normal' },
  { id: 'cage_003', name: '网箱3号', location: 'B区1号', capacity: 800, species: '鲈鱼', manager: '王五', status: 'maintenance' },
  { id: 'cage_004', name: '网箱4号', location: 'B区2号', capacity: 800, species: '鲈鱼', manager: '赵六', status: 'normal' },
  { id: 'cage_005', name: '网箱5号', location: 'C区1号', capacity: 600, species: '石斑鱼', manager: '钱七', status: 'normal' },
  { id: 'cage_006', name: '网箱6号', location: 'C区2号', capacity: 600, species: '石斑鱼', manager: '孙八', status: 'normal' }
])

onMounted(() => {
  // 在实际应用中，这里应该从服务器获取最新数据
  // getCages().then(data => {
  //   cages.value = data
  // })
})
</script>

<style scoped>
.cages-container {
  padding: 16px;
  padding-bottom: 80px;
}

.page-header h1 {
  font-size: 20px;
  font-weight: 500;
  margin-bottom: 16px;
  color: #303133;
}

.cages-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(280px, 1fr));
  gap: 16px;
}

.cage-card {
  background-color: white;
  border-radius: 8px;
  padding: 16px;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.05);
  transition: all 0.3s ease;
}

.cage-card:hover {
  box-shadow: 0 4px 16px rgba(0, 0, 0, 0.1);
  transform: translateY(-2px);
}

.cage-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 16px;
}

.cage-header h3 {
  font-size: 16px;
  font-weight: 500;
  margin: 0;
  color: #303133;
}

.cage-info {
  margin-bottom: 16px;
}

.info-item {
  display: flex;
  justify-content: space-between;
  margin-bottom: 8px;
}

.info-item:last-child {
  margin-bottom: 0;
}

.label {
  font-size: 14px;
  color: #909399;
}

.value {
  font-size: 14px;
  color: #303133;
  font-weight: 400;
}

.cage-actions {
  text-align: center;
}
</style>