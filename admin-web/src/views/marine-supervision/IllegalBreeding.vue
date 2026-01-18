<template>
  <div class="illegal-breeding-container">
    <!-- 页面标题和操作按钮 -->
    <div class="page-header">
      <h2>{{ $route.meta.title }}</h2>
      <div class="header-actions">
        <el-button type="primary" @click="handleSatelliteRecognition">
          <el-icon><Camera /></el-icon> 卫星影像识别
        </el-button>
        <el-button type="primary" @click="handleDroneRecognition">
          <el-icon><VideoCamera /></el-icon> 无人机航拍识别
        </el-button>
        <el-button type="warning" @click="handleDensityWarn">
          <el-icon><Warning /></el-icon> 密度超限预警
        </el-button>
      </div>
    </div>

    <!-- 搜索和筛选条件 -->
    <el-form :model="searchForm" label-width="80px" class="search-form">
      <el-row :gutter="20">
        <el-col :span="6">
          <el-form-item label="违规编号">
            <el-input v-model="searchForm.illegalNo" placeholder="请输入违规编号" />
          </el-form-item>
        </el-col>
        <el-col :span="6">
          <el-form-item label="违规类型">
            <el-select v-model="searchForm.illegalType" placeholder="请选择违规类型">
              <el-option label="禁养区养殖" :value="1" />
              <el-option label="密度超限" :value="2" />
              <el-option label="未批先养" :value="3" />
              <el-option label="其他" :value="4" />
            </el-select>
          </el-form-item>
        </el-col>
        <el-col :span="6">
          <el-form-item label="处理状态">
            <el-select v-model="searchForm.handleStatus" placeholder="请选择处理状态">
              <el-option label="未处理" :value="0" />
              <el-option label="处理中" :value="1" />
              <el-option label="已处理" :value="2" />
              <el-option label="已结案" :value="3" />
            </el-select>
          </el-form-item>
        </el-col>
        <el-col :span="6">
          <el-form-item label="违规程度">
            <el-select v-model="searchForm.severityLevel" placeholder="请选择违规程度">
              <el-option label="轻微" :value="1" />
              <el-option label="一般" :value="2" />
              <el-option label="严重" :value="3" />
            </el-select>
          </el-form-item>
        </el-col>
      </el-row>
      <el-row :gutter="20">
        <el-col :span="6">
          <el-form-item label="发现时间">
            <el-date-picker
              v-model="dateRange"
              type="daterange"
              range-separator="至"
              start-placeholder="开始日期"
              end-placeholder="结束日期"
              format="YYYY-MM-DD"
              value-format="YYYY-MM-DD"
            />
          </el-form-item>
        </el-col>
        <el-col :span="6">
          <el-form-item label="发现方式">
            <el-select v-model="searchForm.discoveryMethod" placeholder="请选择发现方式">
              <el-option label="卫星影像" :value="1" />
              <el-option label="无人机航拍" :value="2" />
              <el-option label="人工巡查" :value="3" />
              <el-option label="群众举报" :value="4" />
            </el-select>
          </el-form-item>
        </el-col>
        <el-col :span="12" class="search-buttons">
          <el-button type="primary" @click="handleSearch">查询</el-button>
          <el-button @click="resetForm">重置</el-button>
        </el-col>
      </el-row>
    </el-form>

    <!-- 违规养殖记录表格 -->
    <el-card>
      <el-table :data="illegalBreedingList" stripe style="width: 100%">
        <el-table-column prop="id" label="ID" width="80" />
        <el-table-column prop="illegalNo" label="违规编号" width="180" />
        <el-table-column prop="illegalType" label="违规类型" width="120">
          <template #default="scope">
            <el-tag :type="getIllegalTypeTagType(scope.row.illegalType)">
              {{ getIllegalTypeText(scope.row.illegalType) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="geometry" label="地理坐标" />
        <el-table-column prop="illegalArea" label="违规面积(m²)" width="120" />
        <el-table-column prop="severityLevel" label="违规程度" width="120">
          <template #default="scope">
            <el-tag :type="getSeverityLevelTagType(scope.row.severityLevel)">
              {{ getSeverityLevelText(scope.row.severityLevel) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="discoveryTime" label="发现时间" width="180" />
        <el-table-column prop="discoveryMethod" label="发现方式" width="120">
          <template #default="scope">
            {{ getDiscoveryMethodText(scope.row.discoveryMethod) }}
          </template>
        </el-table-column>
        <el-table-column prop="handleStatus" label="处理状态" width="120">
          <template #default="scope">
            <el-tag :type="getHandleStatusTagType(scope.row.handleStatus)">
              {{ getHandleStatusText(scope.row.handleStatus) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="handler" label="处理人" width="100" />
        <el-table-column label="操作" width="200" fixed="right">
          <template #default="scope">
            <el-button type="primary" size="small" @click="handleViewDetail(scope.row)">
              详情
            </el-button>
            <el-button type="success" size="small" @click="handleUpdateStatus(scope.row)">
              更新状态
            </el-button>
          </template>
        </el-table-column>
      </el-table>

      <!-- 分页 -->
      <div class="pagination-container">
        <el-pagination
          v-model:current-page="pagination.currentPage"
          v-model:page-size="pagination.pageSize"
          :page-sizes="[10, 20, 50, 100]"
          layout="total, sizes, prev, pager, next, jumper"
          :total="pagination.total"
          @size-change="handleSizeChange"
          @current-change="handleCurrentChange"
        />
      </div>
    </el-card>

    <!-- 卫星影像识别弹窗 -->
    <el-dialog
      v-model="satelliteDialogVisible"
      title="卫星影像识别"
      width="500px"
    >
      <el-form :model="satelliteForm" label-width="80px">
        <el-form-item label="影像URL">
          <el-input
            v-model="satelliteForm.imageUrl"
            type="textarea"
            :rows="3"
            placeholder="请输入卫星影像URL"
          />
        </el-form-item>
      </el-form>
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="satelliteDialogVisible = false">取消</el-button>
          <el-button type="primary" @click="confirmSatelliteRecognition">确定</el-button>
        </span>
      </template>
    </el-dialog>

    <!-- 无人机航拍识别弹窗 -->
    <el-dialog
      v-model="droneDialogVisible"
      title="无人机航拍识别"
      width="500px"
    >
      <el-form :model="droneForm" label-width="80px">
        <el-form-item label="影像URL">
          <el-input
            v-model="droneForm.imageUrl"
            type="textarea"
            :rows="3"
            placeholder="请输入无人机航拍影像URL"
          />
        </el-form-item>
      </el-form>
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="droneDialogVisible = false">取消</el-button>
          <el-button type="primary" @click="confirmDroneRecognition">确定</el-button>
        </span>
      </template>
    </el-dialog>

    <!-- 处理状态更新弹窗 -->
    <el-dialog
      v-model="statusDialogVisible"
      title="更新处理状态"
      width="500px"
    >
      <el-form :model="statusForm" label-width="80px">
        <el-form-item label="违规编号">
          <el-input v-model="statusForm.illegalNo" disabled />
        </el-form-item>
        <el-form-item label="当前状态">
          <el-tag :type="getHandleStatusTagType(statusForm.handleStatus)">
            {{ getHandleStatusText(statusForm.handleStatus) }}
          </el-tag>
        </el-form-item>
        <el-form-item label="新状态" required>
          <el-select v-model="statusForm.newHandleStatus" placeholder="请选择新状态">
            <el-option label="未处理" :value="0" />
            <el-option label="处理中" :value="1" />
            <el-option label="已处理" :value="2" />
            <el-option label="已结案" :value="3" />
          </el-select>
        </el-form-item>
        <el-form-item label="处理结果">
          <el-input
            v-model="statusForm.handleResult"
            type="textarea"
            :rows="3"
            placeholder="请输入处理结果"
          />
        </el-form-item>
      </el-form>
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="statusDialogVisible = false">取消</el-button>
          <el-button type="primary" @click="confirmUpdateStatus">确定</el-button>
        </span>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { Camera, VideoCamera, Warning } from '@element-plus/icons-vue'
import request from '@/utils/request'

// 搜索表单
const searchForm = reactive({
  illegalNo: '',
  illegalType: '',
  handleStatus: '',
  severityLevel: '',
  discoveryMethod: ''
})

const dateRange = ref([])

// 分页信息
const pagination = reactive({
  currentPage: 1,
  pageSize: 10,
  total: 0
})

// 违规养殖记录列表
const illegalBreedingList = ref([])

// 弹窗控制
const satelliteDialogVisible = ref(false)
const droneDialogVisible = ref(false)
const statusDialogVisible = ref(false)

// 弹窗表单数据
const satelliteForm = reactive({
  imageUrl: ''
})

const droneForm = reactive({
  imageUrl: ''
})

const statusForm = reactive({
  id: '',
  illegalNo: '',
  handleStatus: '',
  newHandleStatus: '',
  handleResult: ''
})

// 获取违规类型文本
const getIllegalTypeText = (type) => {
  const typeMap = {
    1: '禁养区养殖',
    2: '密度超限',
    3: '未批先养',
    4: '其他'
  }
  return typeMap[type] || '未知'
}

// 获取违规类型标签类型
const getIllegalTypeTagType = (type) => {
  const typeMap = {
    1: 'danger',
    2: 'warning',
    3: 'warning',
    4: 'info'
  }
  return typeMap[type] || 'info'
}

// 获取违规程度文本
const getSeverityLevelText = (level) => {
  const levelMap = {
    1: '轻微',
    2: '一般',
    3: '严重'
  }
  return levelMap[level] || '未知'
}

// 获取违规程度标签类型
const getSeverityLevelTagType = (level) => {
  const levelMap = {
    1: 'success',
    2: 'warning',
    3: 'danger'
  }
  return levelMap[level] || 'info'
}

// 获取发现方式文本
const getDiscoveryMethodText = (method) => {
  const methodMap = {
    1: '卫星影像',
    2: '无人机航拍',
    3: '人工巡查',
    4: '群众举报'
  }
  return methodMap[method] || '未知'
}

// 获取处理状态文本
const getHandleStatusText = (status) => {
  const statusMap = {
    0: '未处理',
    1: '处理中',
    2: '已处理',
    3: '已结案'
  }
  return statusMap[status] || '未知'
}

// 获取处理状态标签类型
const getHandleStatusTagType = (status) => {
  const statusMap = {
    0: 'info',
    1: 'warning',
    2: 'success',
    3: 'success'
  }
  return statusMap[status] || 'info'
}

// 查询违规养殖记录
const queryIllegalBreedingList = async () => {
  try {
    const params = {
      pageNum: pagination.currentPage,
      pageSize: pagination.pageSize
    }
    
    // 只传递非空字段
    if (searchForm.illegalNo) {
      params.illegalNo = searchForm.illegalNo
    }
    if (searchForm.illegalType) {
      params.illegalType = parseInt(searchForm.illegalType)
    }
    if (searchForm.handleStatus) {
      params.handleStatus = parseInt(searchForm.handleStatus)
    }
    if (searchForm.severityLevel) {
      params.severityLevel = parseInt(searchForm.severityLevel)
    }
    if (searchForm.discoveryMethod) {
      params.discoveryMethod = parseInt(searchForm.discoveryMethod)
    }
    
    // 处理日期范围
    if (dateRange.value && dateRange.value.length === 2) {
      params.startTime = dateRange.value[0]
      params.endTime = dateRange.value[1]
    }
    
    const response = await request.get('/marine-supervision/illegal-breeding/list', { params })
    if (response.code === 200) {
      illegalBreedingList.value = response.data.records
      pagination.total = response.data.total
    }
  } catch (error) {
    ElMessage.error('查询失败：' + error.message)
  }
}

// 搜索
const handleSearch = () => {
  pagination.currentPage = 1
  queryIllegalBreedingList()
}

// 重置表单
const resetForm = () => {
  Object.keys(searchForm).forEach(key => {
    searchForm[key] = ''
  })
  dateRange.value = []
  pagination.currentPage = 1
}

// 分页大小变化
const handleSizeChange = (size) => {
  pagination.pageSize = size
  queryIllegalBreedingList()
}

// 当前页码变化
const handleCurrentChange = (current) => {
  pagination.currentPage = current
  queryIllegalBreedingList()
}

// 卫星影像识别
const handleSatelliteRecognition = () => {
  satelliteDialogVisible.value = true
}

// 确认卫星影像识别
const confirmSatelliteRecognition = async () => {
  if (!satelliteForm.imageUrl) {
    ElMessage.warning('请输入影像URL')
    return
  }
  
  try {
    await request.post('/marine-supervision/illegal-breeding/recognize/satellite', {
      imageUrl: satelliteForm.imageUrl
    })
    ElMessage.success('卫星影像识别请求已发送')
    satelliteDialogVisible.value = false
    satelliteForm.imageUrl = ''
    // 重新查询数据
    queryIllegalBreedingList()
  } catch (error) {
    ElMessage.error('识别失败：' + error.message)
  }
}

// 无人机航拍识别
const handleDroneRecognition = () => {
  droneDialogVisible.value = true
}

// 确认无人机航拍识别
const confirmDroneRecognition = async () => {
  if (!droneForm.imageUrl) {
    ElMessage.warning('请输入影像URL')
    return
  }
  
  try {
    await request.post('/marine-supervision/illegal-breeding/recognize/drone', {
      imageUrl: droneForm.imageUrl
    })
    ElMessage.success('无人机航拍识别请求已发送')
    droneDialogVisible.value = false
    droneForm.imageUrl = ''
    // 重新查询数据
    queryIllegalBreedingList()
  } catch (error) {
    ElMessage.error('识别失败：' + error.message)
  }
}

// 密度超限预警
const handleDensityWarn = async () => {
  try {
    const response = await request.get('/marine-supervision/illegal-breeding/warn/density')
    if (response.code === 200) {
      const data = response.data
      if (data.length > 0) {
        ElMessage.warning(`发现 ${data.length} 个密度超限区域`)
        // 可以在这里展示详细的预警信息
      } else {
        ElMessage.success('未发现密度超限区域')
      }
    }
  } catch (error) {
    ElMessage.error('密度预警失败：' + error.message)
  }
}

// 查看详情
const handleViewDetail = (row) => {
  // 这里可以跳转到详情页面或者弹出详情对话框
  ElMessage.info('查看详情功能待实现')
}

// 更新处理状态
const handleUpdateStatus = (row) => {
  statusForm.id = row.id
  statusForm.illegalNo = row.illegalNo
  statusForm.handleStatus = row.handleStatus
  statusForm.newHandleStatus = ''
  statusForm.handleResult = ''
  statusDialogVisible.value = true
}

// 确认更新处理状态
const confirmUpdateStatus = async () => {
  if (!statusForm.newHandleStatus) {
    ElMessage.warning('请选择新状态')
    return
  }
  
  try {
    await request.put(`/marine-supervision/illegal-breeding/${statusForm.id}/handle-status`, {
      handleStatus: statusForm.newHandleStatus
    })
    ElMessage.success('处理状态更新成功')
    statusDialogVisible.value = false
    // 重新查询数据
    queryIllegalBreedingList()
  } catch (error) {
    ElMessage.error('更新失败：' + error.message)
  }
}

// 页面加载时查询数据
onMounted(() => {
  queryIllegalBreedingList()
})
</script>

<style scoped>
.illegal-breeding-container {
  padding: 20px;
  background-color: #f5f7fa;
  min-height: 100vh;
}

.page-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
}

.header-actions {
  display: flex;
  gap: 10px;
}

.search-form {
  background-color: #fff;
  padding: 20px;
  border-radius: 4px;
  margin-bottom: 20px;
  box-shadow: 0 2px 12px 0 rgba(0, 0, 0, 0.1);
}

.search-buttons {
  display: flex;
  gap: 10px;
  margin-top: 25px;
}

.pagination-container {
  margin-top: 20px;
  text-align: right;
}
</style>
