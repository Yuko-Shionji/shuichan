<template>
  <div class="medication-records-container">
    <div class="page-header">
      <h1>用药记录</h1>
    </div>
    
    <div class="filter-bar">
      <el-select v-model="filter.cageId" placeholder="选择网箱" style="width: 120px; margin-right: 8px;">
        <el-option label="全部" value="" />
        <el-option
          v-for="cage in cages"
          :key="cage.id"
          :label="cage.name"
          :value="cage.id"
        />
      </el-select>
      
      <el-date-picker
        v-model="filter.dateRange"
        type="daterange"
        range-separator="至"
        start-placeholder="开始日期"
        end-placeholder="结束日期"
        style="width: 240px; margin-right: 8px;"
        value-format="YYYY-MM-DD"
      />
      
      <el-button type="primary" @click="loadRecords">查询</el-button>
    </div>
    
    <el-table :data="medicationRecords" style="width: 100%; margin-top: 16px;">
      <el-table-column prop="id" label="记录ID" width="100" />
      <el-table-column prop="cageId" label="网箱" width="100" />
      <el-table-column prop="medicationTime" label="用药时间" width="180" />
      <el-table-column prop="medicationName" label="药品名称" width="120" />
      <el-table-column prop="dosage" label="用药剂量(kg)" width="120" />
      <el-table-column prop="purpose" label="用药目的" width="100" />
      <el-table-column prop="executor" label="执行人" width="100" />
      <el-table-column prop="status" label="状态" width="80">
        <template #default="scope">
          <el-tag :type="scope.row.status === 'synced' ? 'success' : 'warning'">
            {{ scope.row.status === 'synced' ? '已同步' : '未同步' }}
          </el-tag>
        </template>
      </el-table-column>
    </el-table>
    
    <div class="pagination" style="margin-top: 16px;">
      <el-pagination
        v-model:current-page="currentPage"
        v-model:page-size="pageSize"
        :page-sizes="[10, 20, 50]"
        layout="total, sizes, prev, pager, next, jumper"
        :total="total"
        @size-change="handleSizeChange"
        @current-change="handleCurrentChange"
      />
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { getMedicationRecords } from '@/services/apiService'
import { getAllMedicationRecords } from '@/services/cacheService'

const currentPage = ref(1)
const pageSize = ref(10)
const total = ref(0)
const isOnline = ref(navigator.onLine)

const filter = reactive({
  cageId: '',
  dateRange: []
})

const cages = ref([
  { id: 'cage_001', name: '网箱1号' },
  { id: 'cage_002', name: '网箱2号' },
  { id: 'cage_003', name: '网箱3号' }
])

const medicationRecords = ref([
  // 模拟数据
  { id: 'MR_001', cageId: '网箱1号', medicationTime: '2026-01-15 14:30:00', medicationName: '聚维酮碘', dosage: 2.5, purpose: '消毒', executor: '张三', status: 'synced' },
  { id: 'MR_002', cageId: '网箱2号', medicationTime: '2026-01-15 10:00:00', medicationName: '二氧化氯', dosage: 1.0, purpose: '消毒', executor: '李四', status: 'synced' },
  { id: 'MR_003', cageId: '网箱1号', medicationTime: '2026-01-13 09:30:00', medicationName: '氟苯尼考', dosage: 0.5, purpose: '治疗', executor: '张三', status: 'synced' },
  { id: 'MR_004', cageId: '网箱3号', medicationTime: '2026-01-12 16:00:00', medicationName: '恩诺沙星', dosage: 0.3, purpose: '预防', executor: '王五', status: 'warning' },
  { id: 'MR_005', cageId: '网箱2号', medicationTime: '2026-01-11 08:30:00', medicationName: '聚维酮碘', dosage: 2.0, purpose: '消毒', executor: '李四', status: 'synced' }
])

const loadRecords = async () => {
  try {
    if (isOnline.value) {
      // 在线状态下从服务器获取
      // const response = await getMedicationRecords({
      //   page: currentPage.value,
      //   size: pageSize.value,
      //   cageId: filter.cageId,
      //   startDate: filter.dateRange[0],
      //   endDate: filter.dateRange[1]
      // })
      // medicationRecords.value = response.records
      // total.value = response.total
    } else {
      // 离线状态下从本地获取
      const localRecords = await getAllMedicationRecords()
      medicationRecords.value = localRecords
      total.value = localRecords.length
    }
  } catch (error) {
    console.error('加载记录失败:', error)
  }
}

const handleSizeChange = (size) => {
  pageSize.value = size
  currentPage.value = 1
  loadRecords()
}

const handleCurrentChange = (page) => {
  currentPage.value = page
  loadRecords()
}

onMounted(() => {
  loadRecords()
  
  // 监听网络状态变化
  window.addEventListener('online', () => {
    isOnline.value = true
    loadRecords()
  })
  window.addEventListener('offline', () => {
    isOnline.value = false
    loadRecords()
  })
})
</script>

<style scoped>
.medication-records-container {
  padding: 16px;
  padding-bottom: 80px;
}

.page-header h1 {
  font-size: 20px;
  font-weight: 500;
  margin-bottom: 16px;
  color: #303133;
}

.filter-bar {
  display: flex;
  align-items: center;
  flex-wrap: wrap;
  gap: 8px;
  padding: 16px;
  background-color: white;
  border-radius: 8px;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.05);
}

.pagination {
  display: flex;
  justify-content: center;
}
</style>