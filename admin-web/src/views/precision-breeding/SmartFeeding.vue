<template>
  <div class="smart-feeding-container">
    <!-- 页面标题和操作按钮 -->
    <div class="page-header">
      <h2>{{ $route.meta.title }}</h2>
      <div class="header-actions">
        <el-button type="primary" @click="handleCalculateStrategy">
          <el-icon><RefreshRight /></el-icon> 计算投喂策略
        </el-button>
        <el-button type="success" @click="handleExecuteFeeding">
          <el-icon><Check /></el-icon> 执行投喂
        </el-button>
        <el-button type="info" @click="handleViewAnalysis">
          <el-icon><DataAnalysis /></el-icon> 投喂分析
        </el-button>
      </div>
    </div>

    <!-- 养殖区域选择 -->
    <el-card class="area-select-card">
      <div class="area-select">
        <el-form-item label="养殖区域" label-width="80px">
          <el-select v-model="selectedAreaId" placeholder="请选择养殖区域" style="width: 300px">
            <el-option
              v-for="area in areaList"
              :key="area.id"
              :label="area.name"
              :value="area.id"
            />
          </el-select>
        </el-form-item>
        <el-button type="primary" @click="handleSelectArea">选择区域</el-button>
      </div>
    </el-card>

    <!-- 水质数据和鱼类生长数据 -->
    <el-row :gutter="20" class="data-cards">
      <!-- 水质数据卡片 -->
      <el-col :span="12">
        <el-card class="data-card">
          <template #header>
            <div class="card-header">
              <span>水质数据</span>
            </div>
          </template>
          <el-form :model="waterQualityData" label-width="80px" class="water-quality-form">
            <el-form-item label="溶解氧(mg/L)">
              <el-input v-model.number="waterQualityData.dissolvedOxygen" placeholder="请输入溶解氧" />
            </el-form-item>
            <el-form-item label="水温(°C)">
              <el-input v-model.number="waterQualityData.waterTemperature" placeholder="请输入水温" />
            </el-form-item>
            <el-form-item label="pH值">
              <el-input v-model.number="waterQualityData.ph" placeholder="请输入pH值" />
            </el-form-item>
            <el-form-item label="氨氮(mg/L)">
              <el-input v-model.number="waterQualityData.ammoniaNitrogen" placeholder="请输入氨氮" />
            </el-form-item>
            <el-form-item label="盐度(‰)">
              <el-input v-model.number="waterQualityData.salinity" placeholder="请输入盐度" />
            </el-form-item>
          </el-form>
        </el-card>
      </el-col>

      <!-- 鱼类生长数据卡片 -->
      <el-col :span="12">
        <el-card class="data-card">
          <template #header>
            <div class="card-header">
              <span>鱼类生长数据</span>
            </div>
          </template>
          <el-form :model="fishGrowthData" label-width="80px" class="fish-growth-form">
            <el-form-item label="鱼体规格(cm)">
              <el-input v-model.number="fishGrowthData.fishSize" placeholder="请输入鱼体规格" />
            </el-form-item>
            <el-form-item label="摄食率(%)">
              <el-input v-model.number="fishGrowthData.feedingRate" placeholder="请输入摄食率" />
            </el-form-item>
            <el-form-item label="生长阶段">
              <el-select v-model="fishGrowthData.growthStage" placeholder="请选择生长阶段">
                <el-option label="幼苗期" value="seedling" />
                <el-option label="成长期" value="growing" />
                <el-option label="成熟期" value="mature" />
              </el-select>
            </el-form-item>
            <el-form-item label="养殖密度(尾/m³)">
              <el-input v-model.number="fishGrowthData.density" placeholder="请输入养殖密度" />
            </el-form-item>
            <el-form-item label="鱼群总重量(kg)">
              <el-input v-model.number="fishGrowthData.totalWeight" placeholder="请输入鱼群总重量" />
            </el-form-item>
          </el-form>
        </el-card>
      </el-col>
    </el-row>

    <!-- 投喂策略结果 -->
    <el-card v-if="feedingStrategy" class="strategy-result-card">
      <template #header>
        <div class="card-header">
          <span>计算的最优投喂策略</span>
        </div>
      </template>
      <div class="strategy-result">
        <div class="strategy-item">
          <div class="item-label">投喂量:</div>
          <div class="item-value">{{ feedingStrategy.feedingAmount }} kg</div>
        </div>
        <div class="strategy-item">
          <div class="item-label">投喂频率:</div>
          <div class="item-value">{{ feedingStrategy.feedingFrequency }} 次/天</div>
        </div>
        <div class="strategy-decision">
          <div class="decision-label">决策依据:</div>
          <div class="decision-content">{{ feedingStrategy.decisionBasis }}</div>
        </div>
      </div>
    </el-card>

    <!-- 投喂记录 -->
    <el-card class="feeding-records-card">
      <template #header>
        <div class="card-header">
          <span>投喂记录</span>
        </div>
      </template>
      <el-table :data="feedingRecords" stripe style="width: 100%">
        <el-table-column prop="id" label="ID" width="80" />
        <el-table-column prop="areaId" label="养殖区域" width="120" />
        <el-table-column prop="areaName" label="区域名称" width="150" />
        <el-table-column prop="deviceId" label="设备ID" width="120" />
        <el-table-column prop="feedingAmount" label="投喂量(kg)" width="120" />
        <el-table-column prop="feedingFrequency" label="投喂频率(次/天)" width="150" />
        <el-table-column prop="feedingTime" label="投喂时间" width="180" />
        <el-table-column prop="feedingStatus" label="投喂状态" width="120">
          <template #default="scope">
            <el-tag :type="getStatusTagType(scope.row.feedingStatus)">
              {{ getStatusText(scope.row.feedingStatus) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="feedingMode" label="投喂模式" width="120">
          <template #default="scope">
            {{ getModeText(scope.row.feedingMode) }}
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
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { RefreshRight, Check, DataAnalysis, DataAnalysis as DataAnalysisIcon } from '@element-plus/icons-vue'
import request from '@/utils/request'

// 养殖区域列表
const areaList = ref([
  { id: 'area1', name: '深水网箱区1' },
  { id: 'area2', name: '深水网箱区2' },
  { id: 'area3', name: '车间养殖区1' },
  { id: 'area4', name: '车间养殖区2' }
])

// 选中的养殖区域
const selectedAreaId = ref('')

// 水质数据
const waterQualityData = reactive({
  dissolvedOxygen: 7.5,
  waterTemperature: 25.0,
  ph: 7.5,
  ammoniaNitrogen: 0.1,
  salinity: 35.0
})

// 鱼类生长数据
const fishGrowthData = reactive({
  fishSize: 30.0,
  feedingRate: 2.0,
  growthStage: 'growing',
  density: 15.0,
  totalWeight: 1000.0
})

// 投喂策略结果
const feedingStrategy = ref(null)

// 投喂记录
const feedingRecords = ref([])

// 分页信息
const pagination = reactive({
  currentPage: 1,
  pageSize: 10,
  total: 0
})

// 选择养殖区域
const handleSelectArea = () => {
  if (!selectedAreaId.value) {
    ElMessage.warning('请选择养殖区域')
    return
  }
  ElMessage.success(`已选择养殖区域: ${selectedAreaId.value}`)
  // 这里可以加载该区域的水质数据和鱼类生长数据
  loadAreaData(selectedAreaId.value)
}

// 加载区域数据
const loadAreaData = (areaId) => {
  // 模拟加载数据
  console.log('加载区域数据:', areaId)
  // 实际项目中应该从后端获取数据
}

// 计算投喂策略
const handleCalculateStrategy = async () => {
  if (!selectedAreaId.value) {
    ElMessage.warning('请先选择养殖区域')
    return
  }

  try {
    const response = await request.post('/marine-supervision/smart-feeding/calculate-strategy', {
      areaId: selectedAreaId.value,
      waterQualityData: waterQualityData,
      fishGrowthData: fishGrowthData
    })
    
    if (response.code === 200) {
      feedingStrategy.value = response.data
      ElMessage.success('投喂策略计算成功')
    }
  } catch (error) {
    ElMessage.error('计算投喂策略失败：' + error.message)
  }
}

// 执行投喂
const handleExecuteFeeding = async () => {
  if (!selectedAreaId.value) {
    ElMessage.warning('请先选择养殖区域')
    return
  }

  if (!feedingStrategy.value) {
    ElMessage.warning('请先计算投喂策略')
    return
  }

  try {
    await ElMessageBox.confirm('确定要执行投喂吗？', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })

    const response = await request.post('/marine-supervision/smart-feeding/execute', {
        areaId: selectedAreaId.value,
        feedingAmount: feedingStrategy.value.feedingAmount,
        feedingFrequency: feedingStrategy.value.feedingFrequency
      })

    if (response.code === 200) {
      ElMessage.success('投喂执行成功')
      // 重新加载投喂记录
      queryFeedingRecords()
    }
  } catch (error) {
    if (error === 'cancel') {
      return
    }
    ElMessage.error('执行投喂失败：' + error.message)
  }
}

// 查看投喂分析
const handleViewAnalysis = async () => {
  if (!selectedAreaId.value) {
    ElMessage.warning('请先选择养殖区域')
    return
  }

  try {
    const response = await request.get('/marine-supervision/smart-feeding/analysis', {
      params: {
        areaId: selectedAreaId.value,
        days: 30
      }
    })

    if (response.code === 200) {
      const data = response.data
      // 展示分析结果
      ElMessageBox.alert(
        `<div style="text-align: left;">
          <p>总投喂次数: ${data.totalFeedingTimes}</p>
          <p>总投喂量: ${data.totalFeedingAmount.toFixed(2)} kg</p>
          <p>平均投喂量: ${data.avgFeedingAmount.toFixed(2)} kg</p>
          <p>平均饲料利用率: ${data.avgFeedUtilization.toFixed(2)}%</p>
          <p>平均残饵量: ${data.avgResidualFeed.toFixed(2)} kg</p>
          <p>饲料浪费率降低: ${data.feedWasteReduction.toFixed(2)}%</p>
        </div>`,
        '投喂分析',
        {
          dangerouslyUseHTMLString: true
        }
      )
    }
  } catch (error) {
    ElMessage.error('获取投喂分析失败：' + error.message)
  }
}

// 查询投喂记录
const queryFeedingRecords = async () => {
  try {
    const response = await request.get('/marine-supervision/smart-feeding/records', {
      params: {
        areaId: selectedAreaId.value,
        pageNum: pagination.currentPage,
        pageSize: pagination.pageSize
      }
    })

    if (response.code === 200) {
      feedingRecords.value = response.data
      pagination.total = response.data.length
    }
  } catch (error) {
    ElMessage.error('查询投喂记录失败：' + error.message)
  }
}

// 分页大小变化
const handleSizeChange = (size) => {
  pagination.pageSize = size
  queryFeedingRecords()
}

// 当前页码变化
const handleCurrentChange = (current) => {
  pagination.currentPage = current
  queryFeedingRecords()
}

// 获取状态文本
const getStatusText = (status) => {
  const statusMap = {
    0: '未开始',
    1: '进行中',
    2: '已完成'
  }
  return statusMap[status] || '未知'
}

// 获取状态标签类型
const getStatusTagType = (status) => {
  const typeMap = {
    0: 'info',
    1: 'warning',
    2: 'success'
  }
  return typeMap[status] || 'info'
}

// 获取投喂模式文本
const getModeText = (mode) => {
  const modeMap = {
    1: '定时投喂',
    2: '智能投喂'
  }
  return modeMap[mode] || '未知'
}

// 页面加载时初始化数据
onMounted(() => {
  // 加载养殖区域列表
  // 加载投喂记录
  queryFeedingRecords()
})
</script>

<style scoped>
.smart-feeding-container {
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

.area-select-card {
  margin-bottom: 20px;
}

.area-select {
  display: flex;
  align-items: center;
  gap: 20px;
}

.data-cards {
  margin-bottom: 20px;
}

.data-card {
  height: 100%;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.water-quality-form,
.fish-growth-form {
  max-width: 400px;
}

.strategy-result-card {
  margin-bottom: 20px;
}

.strategy-result {
  padding: 20px;
  background-color: #f9fafb;
  border-radius: 4px;
}

.strategy-item {
  display: flex;
  margin-bottom: 15px;
}

.item-label {
  width: 100px;
  font-weight: bold;
}

.item-value {
  font-size: 18px;
  color: #409eff;
  font-weight: bold;
}

.strategy-decision {
  margin-top: 20px;
}

.decision-label {
  font-weight: bold;
  margin-bottom: 5px;
}

.decision-content {
  padding: 10px;
  background-color: #e6f7ff;
  border-radius: 4px;
  border-left: 4px solid #91d5ff;
}

.feeding-records-card {
  margin-bottom: 20px;
}

.pagination-container {
  margin-top: 20px;
  text-align: right;
}
</style>
