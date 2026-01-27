<template>
  <div class="feed-records-container">
    <div class="page-header">
      <h1>投喂记录</h1>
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
    
    <el-table :data="feedRecords" style="width: 100%; margin-top: 16px;">
      <el-table-column prop="id" label="记录ID" width="100" />
      <el-table-column prop="cageId" label="网箱" width="100" />
      <el-table-column prop="feedTime" label="投喂时间" width="180" />
      <el-table-column prop="feedType" label="饲料类型" width="120" />
      <el-table-column prop="amount" label="投喂量(kg)" width="100" />
      <el-table-column prop="feeder" label="投喂人" width="100" />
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
import { getFeedRecords } from '@/services/apiService'
import { getAllFeedRecords } from '@/services/cacheService'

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

const feedRecords = ref([
  // 模拟数据
  { id: 'FR_001', cageId: '网箱1号', feedTime: '2026-01-15 10:30:00', feedType: '配合饲料', amount: 15.5, feeder: '张三', status: 'synced' },
  { id: 'FR_002', cageId: '网箱2号', feedTime: '2026-01-15 09:00:00', feedType: '鲜活饵料', amount: 8.0, feeder: '李四', status: 'synced' },
  { id: 'FR_003', cageId: '网箱1号', feedTime: '2026-01-14 16:30:00', feedType: '配合饲料', amount: 12.0, feeder: '张三', status: 'synced' },
  { id: 'FR_004', cageId: '网箱3号', feedTime: '2026-01-14 14:00:00', feedType: '微生物饲料', amount: 5.0, feeder: '王五', status: 'synced' },
  { id: 'FR_005', cageId: '网箱2号', feedTime: '2026-01-14 08:30:00', feedType: '鲜活饵料', amount: 7.5, feeder: '李四', status: 'warning' }
])

const loadRecords = async () => {
  try {
    if (isOnline.value) {
      // 在线状态下从服务器获取
      // const response = await getFeedRecords({
      //   page: currentPage.value,
      //   size: pageSize.value,
      //   cageId: filter.cageId,
      //   startDate: filter.dateRange[0],
      //   endDate: filter.dateRange[1]
      // })
      // feedRecords.value = response.records
      // total.value = response.total
    } else {
      // 离线状态下从本地获取
      const localRecords = await getAllFeedRecords()
      feedRecords.value = localRecords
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
.feed-records-container {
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