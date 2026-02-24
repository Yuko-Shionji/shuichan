<template>
  <div class="precision-farming">
    <el-card class="mb-4">
      <template #header>
        <div class="card-header">
          <span>精准养殖助手</span>
          <div class="header-actions">
            <el-select v-model="pondId" placeholder="选择池塘" size="small" class="mr-2">
              <el-option label="1号池塘" value="1" />
              <el-option label="2号池塘" value="2" />
              <el-option label="3号池塘" value="3" />
              <el-option label="4号池塘" value="4" />
            </el-select>
            <el-button type="primary" @click="refreshData" size="small">
              <el-icon><Refresh /></el-icon>
              刷新
            </el-button>
          </div>
        </div>
      </template>
      
      <div class="dashboard">
        <!-- 池塘状态卡片 -->
        <el-row :gutter="20" class="mb-4">
          <el-col :span="6">
            <el-card class="status-card">
              <div class="status-icon">
                <el-icon><Sunny /></el-icon>
              </div>
              <div class="status-content">
                <div class="status-label">水温</div>
                <div class="status-value">{{ pondStatus.waterTemp }}℃</div>
                <div class="status-desc">{{ getTempStatus(pondStatus.waterTemp) }}</div>
              </div>
            </el-card>
          </el-col>
          <el-col :span="6">
            <el-card class="status-card">
              <div class="status-icon">
                <el-icon><Coffee /></el-icon>
              </div>
              <div class="status-content">
                <div class="status-label">溶解氧</div>
                <div class="status-value">{{ pondStatus.dissolvedOxygen }}mg/L</div>
                <div class="status-desc">{{ getOxygenStatus(pondStatus.dissolvedOxygen) }}</div>
              </div>
            </el-card>
          </el-col>
          <el-col :span="6">
            <el-card class="status-card">
              <div class="status-icon">
                <el-icon><DataAnalysis /></el-icon>
              </div>
              <div class="status-content">
                <div class="status-label">pH值</div>
                <div class="status-value">{{ pondStatus.ph }}</div>
                <div class="status-desc">{{ getPhStatus(pondStatus.ph) }}</div>
              </div>
            </el-card>
          </el-col>
          <el-col :span="6">
            <el-card class="status-card">
              <div class="status-icon">
                <el-icon><WarningFilled /></el-icon>
              </div>
              <div class="status-content">
                <div class="status-label">氨氮</div>
                <div class="status-value">{{ pondStatus.ammoniaNitrogen }}mg/L</div>
                <div class="status-desc">{{ getAmmoniaStatus(pondStatus.ammoniaNitrogen) }}</div>
              </div>
            </el-card>
          </el-col>
        </el-row>
        
        <!-- 智能建议 -->
        <el-card class="mb-4">
          <template #header>
            <span>智能养殖建议</span>
          </template>
          <div class="suggestions">
            <el-row :gutter="20">
              <el-col :span="12">
                <div class="suggestion-card feed">
                  <div class="suggestion-header">
                    <el-icon><ForkSpoon /></el-icon>
                    <h3>智能投喂建议</h3>
                  </div>
                  <div class="suggestion-content">
                    <p>建议投喂量：{{ feedSuggestion.amount }}kg</p>
                    <p>建议投喂时间：{{ feedSuggestion.time }}</p>
                    <p>建议饲料类型：{{ feedSuggestion.type }}</p>
                    <el-button type="primary" size="small" @click="executeFeed">执行投喂</el-button>
                  </div>
                </div>
              </el-col>
              <el-col :span="12">
                <div class="suggestion-card water">
                  <div class="suggestion-header">
                    <el-icon><Coffee /></el-icon>
                    <h3>水质管理建议</h3>
                  </div>
                  <div class="suggestion-content">
                    <p>{{ waterSuggestion }}</p>
                    <el-button type="primary" size="small" @click="executeWater">执行操作</el-button>
                  </div>
                </div>
              </el-col>
            </el-row>
          </div>
        </el-card>
        
        <!-- 投喂热力图 -->
        <el-card class="mb-4">
          <template #header>
            <span>分塘区投喂热力图</span>
          </template>
          <div ref="feedHeatmapRef" class="feed-heatmap" style="height: 400px;"></div>
        </el-card>
        
        <!-- 农事记录 -->
        <el-card class="mb-4">
          <template #header>
            <div class="record-header">
              <span>农事记录</span>
              <el-button type="primary" size="small" @click="addRecord">添加记录</el-button>
            </div>
          </template>
          <el-table :data="farmRecords" style="width: 100%">
            <el-table-column prop="id" label="记录ID" width="100" />
            <el-table-column prop="type" label="记录类型" width="120">
              <template #default="scope">
                <el-tag :type="getRecordType(scope.row.type)">{{ scope.row.type }}</el-tag>
              </template>
            </el-table-column>
            <el-table-column prop="content" label="记录内容" />
            <el-table-column prop="time" label="记录时间" width="180">
              <template #default="scope">
                {{ formatTime(scope.row.time) }}
              </template>
            </el-table-column>
            <el-table-column label="操作" width="120">
              <template #default="scope">
                <el-button size="small" @click="viewRecord(scope.row)">查看</el-button>
                <el-button size="small" type="danger" @click="deleteRecord(scope.row.id)">删除</el-button>
              </template>
            </el-table-column>
          </el-table>
          <div class="pagination" style="margin-top: 20px;">
            <el-pagination
              layout="total, prev, pager, next"
              :total="farmRecords.length"
              :page-size="10"
              @current-change="handleCurrentChange"
            />
          </div>
        </el-card>
        
        <!-- 病害防治 -->
        <el-card class="mb-4">
          <template #header>
            <span>病害防治建议</span>
          </template>
          <div class="disease-prevention">
            <div class="disease-risk">
              <h4>当前病害风险评估</h4>
              <el-progress :percentage="diseaseRisk.percentage" :status="diseaseRisk.status" />
              <p class="risk-desc">{{ diseaseRisk.description }}</p>
            </div>
            <div class="prevention-suggestions">
              <h4>防治建议</h4>
              <ul>
                <li v-for="(suggestion, index) in diseaseSuggestions" :key="index">{{ suggestion }}</li>
              </ul>
            </div>
          </div>
        </el-card>
      </div>
    </el-card>
    
    <!-- 添加记录对话框 -->
    <el-dialog
      v-model="addDialogVisible"
      title="添加农事记录"
      width="50%"
    >
      <el-form :model="newRecord" label-width="80px">
        <el-form-item label="记录类型">
          <el-select v-model="newRecord.type" placeholder="请选择记录类型">
            <el-option label="投喂" value="投喂" />
            <el-option label="换水" value="换水" />
            <el-option label="用药" value="用药" />
            <el-option label="检测" value="检测" />
            <el-option label="其他" value="其他" />
          </el-select>
        </el-form-item>
        <el-form-item label="记录内容">
          <el-input type="textarea" v-model="newRecord.content" rows="4" placeholder="请输入记录内容" />
        </el-form-item>
        <el-form-item label="相关池塘">
          <el-select v-model="newRecord.pond" placeholder="请选择相关池塘">
            <el-option label="1号池塘" value="1" />
            <el-option label="2号池塘" value="2" />
            <el-option label="3号池塘" value="3" />
            <el-option label="4号池塘" value="4" />
          </el-select>
        </el-form-item>
      </el-form>
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="addDialogVisible = false">取消</el-button>
          <el-button type="primary" @click="saveRecord">保存</el-button>
        </span>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted, onUnmounted, nextTick } from 'vue'
import { ElMessage } from 'element-plus'
import * as echarts from 'echarts'
import { Refresh, Sunny, Coffee, DataAnalysis, WarningFilled, ForkSpoon, Clock, Plus } from '@element-plus/icons-vue'
import axios from 'axios'

// 图表引用
const feedHeatmapRef = ref(null)

// 图表实例
let feedHeatmapChart = null

// 池塘选择
const pondId = ref('1')

// 当前页面
const currentPage = ref(1)

// 池塘状态
const pondStatus = ref({
  waterTemp: 25.5,
  dissolvedOxygen: 5.2,
  ph: 7.2,
  ammoniaNitrogen: 0.3
})

// 投喂建议
const feedSuggestion = ref({
  amount: 25,
  time: '08:00, 12:00, 16:00',
  type: '高蛋白饲料'
})

// 水质管理建议
const waterSuggestion = ref('当前水质良好，建议保持现有管理措施，定期监测水质变化。')

// 病害风险
const diseaseRisk = ref({
  percentage: 25,
  status: 'success',
  description: '当前病害风险较低，建议继续保持良好的养殖环境。'
})

// 病害防治建议
const diseaseSuggestions = ref([
  '定期检查鱼群健康状况',
  '保持水质清洁，定期换水',
  '合理控制养殖密度',
  '使用益生菌调节水体生态'
])

// 农事记录
const farmRecords = ref([
  {
    id: 'R20260127001',
    type: '投喂',
    content: '1号池塘投喂高蛋白饲料25kg',
    time: Date.now() - 3600000,
    pond: '1'
  },
  {
    id: 'R20260127002',
    type: '检测',
    content: '2号池塘水质检测，溶解氧5.2mg/L，pH值7.2',
    time: Date.now() - 7200000,
    pond: '2'
  },
  {
    id: 'R20260127003',
    type: '换水',
    content: '3号池塘换水20%',
    time: Date.now() - 10800000,
    pond: '3'
  },
  {
    id: 'R20260127004',
    type: '用药',
    content: '4号池塘使用益生菌调节水质',
    time: Date.now() - 14400000,
    pond: '4'
  }
])

// 对话框状态
const addDialogVisible = ref(false)

// 新记录
const newRecord = ref({
  type: '',
  content: '',
  pond: '1'
})

// 刷新数据
const refreshData = async () => {
  try {
    // 模拟数据加载
    await new Promise(resolve => setTimeout(resolve, 1000))
    
    // 更新图表
    renderFeedHeatmap()
    
    ElMessage.success('数据刷新成功')
  } catch (error) {
    ElMessage.error('数据刷新失败，请稍后重试')
    console.error('数据刷新失败:', error)
  }
}

// 执行投喂
const executeFeed = () => {
  ElMessage.success('投喂操作已执行')
  // 这里可以添加实际的投喂操作逻辑
}

// 执行水质管理操作
const executeWater = () => {
  ElMessage.success('水质管理操作已执行')
  // 这里可以添加实际的水质管理操作逻辑
}

// 添加记录
const addRecord = () => {
  newRecord.value = {
    type: '',
    content: '',
    pond: '1'
  }
  addDialogVisible.value = true
}

// 保存记录
const saveRecord = () => {
  if (!newRecord.value.type || !newRecord.value.content) {
    ElMessage.warning('请填写完整的记录信息')
    return
  }
  
  const record = {
    id: 'R' + Date.now().toString().slice(-10),
    type: newRecord.value.type,
    content: newRecord.value.content,
    time: Date.now(),
    pond: newRecord.value.pond
  }
  
  farmRecords.value.unshift(record)
  addDialogVisible.value = false
  ElMessage.success('记录添加成功')
}

// 查看记录
const viewRecord = (record) => {
  ElMessage.info(`查看记录：${record.content}`)
  // 这里可以添加查看详细记录的逻辑
}

// 删除记录
const deleteRecord = (id) => {
  const index = farmRecords.value.findIndex(record => record.id === id)
  if (index !== -1) {
    farmRecords.value.splice(index, 1)
    ElMessage.success('记录删除成功')
  }
}

// 处理分页
const handleCurrentChange = (page) => {
  currentPage.value = page
}

// 渲染投喂热力图
const renderFeedHeatmap = () => {
  if (!feedHeatmapRef.value) return
  
  if (feedHeatmapChart) {
    feedHeatmapChart.dispose()
  }
  
  feedHeatmapChart = echarts.init(feedHeatmapRef.value)
  
  // 模拟池塘分区数据
  const pondData = [
    [0, 0, 10],
    [0, 1, 15],
    [0, 2, 20],
    [0, 3, 15],
    [0, 4, 10],
    [1, 0, 15],
    [1, 1, 25],
    [1, 2, 30],
    [1, 3, 25],
    [1, 4, 15],
    [2, 0, 20],
    [2, 1, 30],
    [2, 2, 35],
    [2, 3, 30],
    [2, 4, 20],
    [3, 0, 15],
    [3, 1, 25],
    [3, 2, 30],
    [3, 3, 25],
    [3, 4, 15],
    [4, 0, 10],
    [4, 1, 15],
    [4, 2, 20],
    [4, 3, 15],
    [4, 4, 10]
  ]
  
  const option = {
    tooltip: {
      position: 'top'
    },
    grid: {
      height: '60%',
      top: '10%'
    },
    xAxis: {
      type: 'category',
      data: ['区域1', '区域2', '区域3', '区域4', '区域5'],
      splitArea: {
        show: true
      }
    },
    yAxis: {
      type: 'category',
      data: ['区域A', '区域B', '区域C', '区域D', '区域E'],
      splitArea: {
        show: true
      }
    },
    visualMap: {
      min: 0,
      max: 35,
      calculable: true,
      orient: 'horizontal',
      left: 'center',
      bottom: '5%',
      inRange: {
        color: ['#e0f7fa', '#4fc3f7', '#1976d2', '#0d47a1']
      }
    },
    series: [
      {
        name: '投喂量 (kg)',
        type: 'heatmap',
        data: pondData,
        label: {
          show: true
        },
        emphasis: {
          itemStyle: {
            shadowBlur: 10,
            shadowColor: 'rgba(0, 0, 0, 0.5)'
          }
        }
      }
    ]
  }
  
  feedHeatmapChart.setOption(option)
}

// 获取温度状态
const getTempStatus = (temp) => {
  if (temp < 15) return '偏低'
  if (temp > 30) return '偏高'
  return '适宜'
}

// 获取溶解氧状态
const getOxygenStatus = (oxygen) => {
  if (oxygen < 3) return '偏低'
  if (oxygen > 8) return '偏高'
  return '适宜'
}

// 获取pH值状态
const getPhStatus = (ph) => {
  if (ph < 6.5) return '偏低'
  if (ph > 8.5) return '偏高'
  return '适宜'
}

// 获取氨氮状态
const getAmmoniaStatus = (ammonia) => {
  if (ammonia > 0.5) return '偏高'
  return '适宜'
}

// 获取记录类型标签类型
const getRecordType = (type) => {
  switch (type) {
    case '投喂':
      return 'success'
    case '换水':
      return 'primary'
    case '用药':
      return 'warning'
    case '检测':
      return 'info'
    default:
      return 'info'
  }
}

// 格式化时间
const formatTime = (timestamp) => {
  const date = new Date(timestamp)
  return date.toLocaleString('zh-CN')
}

// 监听窗口大小变化
const handleResize = () => {
  if (feedHeatmapChart) {
    feedHeatmapChart.resize()
  }
}

// 初始化
onMounted(async () => {
  await nextTick()
  renderFeedHeatmap()
  window.addEventListener('resize', handleResize)
})

// 清理
onUnmounted(() => {
  window.removeEventListener('resize', handleResize)
  if (feedHeatmapChart) {
    feedHeatmapChart.dispose()
  }
})
</script>

<style scoped>
.precision-farming {
  padding: 20px;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.header-actions {
  display: flex;
  align-items: center;
}

.mr-2 {
  margin-right: 10px;
}

.status-card {
  display: flex;
  align-items: center;
  padding: 16px;
  background-color: #f9f9f9;
  border-radius: 8px;
}

.status-icon {
  width: 50px;
  height: 50px;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 24px;
  margin-right: 16px;
  background-color: #ecf5ff;
  color: #409eff;
}

.status-content {
  flex: 1;
}

.status-label {
  font-size: 14px;
  color: #909399;
  margin-bottom: 4px;
}

.status-value {
  font-size: 24px;
  font-weight: bold;
  margin-bottom: 4px;
}

.status-desc {
  font-size: 12px;
  color: #67c23a;
}

.suggestions {
  padding: 16px;
}

.suggestion-card {
  padding: 16px;
  border-radius: 8px;
  margin-bottom: 16px;
}

.suggestion-card.feed {
  background-color: #f0f9eb;
  border-left: 4px solid #67c23a;
}

.suggestion-card.water {
  background-color: #ecf5ff;
  border-left: 4px solid #409eff;
}

.suggestion-header {
  display: flex;
  align-items: center;
  margin-bottom: 16px;
}

.suggestion-header el-icon {
  font-size: 20px;
  margin-right: 8px;
}

.suggestion-header h3 {
  font-size: 16px;
  margin: 0;
}

.suggestion-content {
  line-height: 1.6;
}

.suggestion-content p {
  margin-bottom: 8px;
}

.record-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.disease-prevention {
  padding: 16px;
}

.disease-risk {
  margin-bottom: 20px;
}

.risk-desc {
  margin-top: 8px;
  font-size: 14px;
  color: #606266;
}

.prevention-suggestions ul {
  list-style-type: disc;
  padding-left: 20px;
  line-height: 1.6;
}

.feed-heatmap {
  width: 100%;
  height: 400px;
  border-radius: 4px;
}

.pagination {
  display: flex;
  justify-content: flex-end;
}

.mb-4 {
  margin-bottom: 20px;
}

.dialog-footer {
  width: 100%;
  display: flex;
  justify-content: flex-end;
}
</style>
