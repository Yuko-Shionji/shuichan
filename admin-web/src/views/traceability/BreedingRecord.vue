<template>
  <div class="breeding-record-container">
    <el-card shadow="hover" class="main-card">
      <template #header>
        <div class="card-header">
          <span>{{ $route.meta.title }}</span>
          <div class="header-actions">
            <!-- 筛选条件 -->
            <div class="filter-section">
              <el-select v-model="filterForm.batch" placeholder="选择养殖批次" size="small" style="width: 150px; margin-right: 10px;">
                <el-option label="全部" value="" />
                <el-option v-for="batch in batchList" :key="batch" :label="batch" :value="batch" />
              </el-select>
              <el-date-picker
                v-model="filterForm.dateRange"
                type="daterange"
                range-separator="至"
                start-placeholder="开始日期"
                end-placeholder="结束日期"
                size="small"
                style="width: 240px; margin-right: 10px;"
              />
              <el-button type="primary" size="small" @click="searchRecords">
                <el-icon><Search /></el-icon>
                查询
              </el-button>
              <el-button type="default" size="small" @click="resetFilters">
                <el-icon><Refresh /></el-icon>
                重置
              </el-button>
            </div>
            
            <!-- 操作按钮 -->
            <div class="action-section">
              <el-button type="primary" size="small" @click="handleAdd">
                <el-icon><Plus /></el-icon>
                新增记录
              </el-button>
              <el-dropdown>
                <el-button type="success" size="small">
                  <el-icon><Download /></el-icon>
                  导出 <el-icon class="el-icon--right"><ArrowDown /></el-icon>
                </el-button>
                <template #dropdown>
                  <el-dropdown-menu>
                    <el-dropdown-item @click="exportExcel">Excel格式</el-dropdown-item>
                  </el-dropdown-menu>
                </template>
              </el-dropdown>
              <el-button type="warning" size="small" @click="handleImport" :disabled="!hasPermission(['import'])" v-if="hasPermission(['import'])">
                <el-icon><Upload /></el-icon>
                导入
              </el-button>
              <el-button type="info" size="small" @click="handlePrint">
                <el-icon><Printer /></el-icon>
                打印
              </el-button>
            </div>
          </div>
        </div>
      </template>

      <!-- 数据表格 -->
      <div class="table-section">
        <el-table
          v-loading="tableLoading"
          :data="tableData"
          stripe
          border
          size="small"
          style="width: 100%"
          :header-cell-style="{ backgroundColor: '#f5f7fa' }"
          @selection-change="handleSelectionChange"
        >
          <el-table-column type="selection" width="55" />
          <el-table-column prop="id" label="记录ID" width="120" sortable />
          <el-table-column prop="batchNumber" label="养殖批次" width="150" sortable />
          <el-table-column prop="breed" label="养殖品种" width="120" sortable />
          <el-table-column prop="recordDate" label="记录日期" width="120" sortable />
          <el-table-column prop="weather" label="天气情况" width="100" />
          <el-table-column prop="waterTemp" label="水温(°C)" width="80" sortable />
          <el-table-column prop="dissolvedOxygen" label="溶氧量(mg/L)" width="100" sortable />
          <el-table-column prop="ph" label="PH值" width="80" sortable />
          <el-table-column prop="feedingAmount" label="投喂量(kg)" width="100" sortable />
          <el-table-column prop="medicineRecord" label="用药记录" width="150" />
          <el-table-column prop="animalCount" label="动物数量" width="100" sortable />
          <el-table-column prop="avgWeight" label="平均体重(g)" width="100" sortable />
          <el-table-column prop="growthStatus" label="生长状况" width="120" />
          <el-table-column prop="abnormalSituation" label="异常情况" width="150" />
          <el-table-column prop="treatment" label="处理措施" width="150" />
          <el-table-column prop="treatmentResult" label="治疗结果" width="120" />
          <el-table-column prop="responsiblePerson" label="负责人" width="100" />
          <el-table-column prop="operator" label="操作人" width="100" />
          <el-table-column prop="createdTime" label="创建时间" width="150" sortable />
          <el-table-column label="操作" width="180" fixed="right">
            <template #default="scope">
              <el-button size="small" type="primary" @click="handleEdit(scope.row)">
                <el-icon><EditPen /></el-icon>
                编辑
              </el-button>
              <el-button size="small" type="danger" @click="handleDelete(scope.row)">
                <el-icon><Delete /></el-icon>
                删除
              </el-button>
              <el-button size="small" type="info" @click="viewDetails(scope.row)">
                <el-icon><View /></el-icon>
                详情
              </el-button>
            </template>
          </el-table-column>
        </el-table>

        <!-- 分页 -->
        <div class="pagination">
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
      </div>

      <!-- 数据可视化图表 -->
      <div class="chart-section" v-if="tableData.length > 0">
        <el-card shadow="hover" class="chart-card">
          <template #header>
            <div class="section-title">
              <el-icon><DataAnalysis /></el-icon>
              <span>养殖数据趋势分析</span>
              <el-select v-model="chartType" placeholder="选择图表类型" size="small" style="margin-left: 10px;">
                <el-option label="体重增长曲线" value="weight" />
                <el-option label="水质指标变化" value="waterQuality" />
                <el-option label="投喂量变化" value="feeding" />
              </el-select>
            </div>
          </template>
          <div class="chart-container">
            <div ref="chartRef" class="chart"></div>
          </div>
        </el-card>
      </div>
    </el-card>

    <!-- 新增/编辑对话框 -->
    <el-dialog
      v-model="dialogVisible"
      :title="dialogTitle"
      width="800px"
      :before-close="handleClose"
    >
      <el-form
        ref="formRef"
        :model="formData"
        :rules="formRules"
        label-width="120px"
        size="small"
      >
        <!-- 基础信息 -->
        <el-divider>基础信息</el-divider>
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="养殖批次" prop="batchNumber">
              <el-input v-model="formData.batchNumber" placeholder="请输入养殖批次" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="养殖品种" prop="breed">
              <el-input v-model="formData.breed" placeholder="请输入养殖品种" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="养殖周期" prop="breedingCycle">
              <el-input v-model="formData.breedingCycle" placeholder="请输入养殖周期" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="负责人" prop="responsiblePerson">
              <el-input v-model="formData.responsiblePerson" placeholder="请输入负责人" />
            </el-form-item>
          </el-col>
        </el-row>

        <!-- 日常记录 -->
        <el-divider>日常记录</el-divider>
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="记录日期" prop="recordDate">
              <el-date-picker v-model="formData.recordDate" type="date" placeholder="请选择记录日期" style="width: 100%;" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="天气情况" prop="weather">
              <el-select v-model="formData.weather" placeholder="请选择天气情况">
                <el-option label="晴天" value="晴天" />
                <el-option label="多云" value="多云" />
                <el-option label="阴天" value="阴天" />
                <el-option label="雨天" value="雨天" />
                <el-option label="雪天" value="雪天" />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="8">
            <el-form-item label="水温(°C)" prop="waterTemp">
              <el-input-number v-model="formData.waterTemp" :min="0" :max="50" :step="0.1" placeholder="请输入水温" />
            </el-form-item>
          </el-col>
          <el-col :span="8">
            <el-form-item label="溶氧量(mg/L)" prop="dissolvedOxygen">
              <el-input-number v-model="formData.dissolvedOxygen" :min="0" :max="20" :step="0.1" placeholder="请输入溶氧量" />
            </el-form-item>
          </el-col>
          <el-col :span="8">
            <el-form-item label="PH值" prop="ph">
              <el-input-number v-model="formData.ph" :min="0" :max="14" :step="0.1" placeholder="请输入PH值" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="投喂量(kg)" prop="feedingAmount">
              <el-input-number v-model="formData.feedingAmount" :min="0" :step="0.1" placeholder="请输入投喂量" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="用药记录" prop="medicineRecord">
              <el-input v-model="formData.medicineRecord" placeholder="请输入用药记录" type="textarea" :rows="2" />
            </el-form-item>
          </el-col>
        </el-row>

        <!-- 生长数据 -->
        <el-divider>生长数据</el-divider>
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="动物数量" prop="animalCount">
              <el-input-number v-model="formData.animalCount" :min="0" :step="1" placeholder="请输入动物数量" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="平均体重(g)" prop="avgWeight">
              <el-input-number v-model="formData.avgWeight" :min="0" :step="0.1" placeholder="请输入平均体重" />
            </el-form-item>
          </el-col>
          <el-col :span="24">
            <el-form-item label="生长状况描述" prop="growthStatus">
              <el-input v-model="formData.growthStatus" placeholder="请输入生长状况描述" type="textarea" :rows="3" />
            </el-form-item>
          </el-col>
        </el-row>

        <!-- 异常情况 -->
        <el-divider>异常情况</el-divider>
        <el-row :gutter="20">
          <el-col :span="24">
            <el-form-item label="疾病发生" prop="abnormalSituation">
              <el-input v-model="formData.abnormalSituation" placeholder="请输入疾病发生情况" type="textarea" :rows="2" />
            </el-form-item>
          </el-col>
          <el-col :span="24">
            <el-form-item label="处理措施" prop="treatment">
              <el-input v-model="formData.treatment" placeholder="请输入处理措施" type="textarea" :rows="2" />
            </el-form-item>
          </el-col>
          <el-col :span="24">
            <el-form-item label="治疗结果" prop="treatmentResult">
              <el-input v-model="formData.treatmentResult" placeholder="请输入治疗结果" type="textarea" :rows="2" />
            </el-form-item>
          </el-col>
        </el-row>
      </el-form>
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="handleClose">取消</el-button>
          <el-button type="primary" @click="submitForm">确定</el-button>
        </span>
      </template>
    </el-dialog>

    <!-- 详情对话框 -->
    <el-dialog
      v-model="detailDialogVisible"
      title="养殖记录详情"
      width="800px"
    >
      <el-descriptions border :column="1" size="small">
        <el-descriptions-item label="记录ID">{{ detailData.id }}</el-descriptions-item>
        <el-descriptions-item label="养殖批次">{{ detailData.batchNumber }}</el-descriptions-item>
        <el-descriptions-item label="养殖品种">{{ detailData.breed }}</el-descriptions-item>
        <el-descriptions-item label="养殖周期">{{ detailData.breedingCycle }}</el-descriptions-item>
        <el-descriptions-item label="记录日期">{{ detailData.recordDate }}</el-descriptions-item>
        <el-descriptions-item label="天气情况">{{ detailData.weather }}</el-descriptions-item>
        <el-descriptions-item label="水温">{{ detailData.waterTemp }}°C</el-descriptions-item>
        <el-descriptions-item label="溶氧量">{{ detailData.dissolvedOxygen }}mg/L</el-descriptions-item>
        <el-descriptions-item label="PH值">{{ detailData.ph }}</el-descriptions-item>
        <el-descriptions-item label="投喂量">{{ detailData.feedingAmount }}kg</el-descriptions-item>
        <el-descriptions-item label="用药记录">{{ detailData.medicineRecord }}</el-descriptions-item>
        <el-descriptions-item label="动物数量">{{ detailData.animalCount }}</el-descriptions-item>
        <el-descriptions-item label="平均体重">{{ detailData.avgWeight }}g</el-descriptions-item>
        <el-descriptions-item label="生长状况">{{ detailData.growthStatus }}</el-descriptions-item>
        <el-descriptions-item label="异常情况">{{ detailData.abnormalSituation }}</el-descriptions-item>
        <el-descriptions-item label="处理措施">{{ detailData.treatment }}</el-descriptions-item>
        <el-descriptions-item label="治疗结果">{{ detailData.treatmentResult }}</el-descriptions-item>
        <el-descriptions-item label="负责人">{{ detailData.responsiblePerson }}</el-descriptions-item>
        <el-descriptions-item label="操作人">{{ detailData.operator }}</el-descriptions-item>
        <el-descriptions-item label="创建时间">{{ detailData.createdTime }}</el-descriptions-item>
        <el-descriptions-item label="更新时间">{{ detailData.updatedTime }}</el-descriptions-item>
      </el-descriptions>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted, onUnmounted, watch } from 'vue'
import { useRoute } from 'vue-router'
import * as echarts from 'echarts'
import { ElMessage, ElMessageBox } from 'element-plus'
import {
  Search, Refresh, Plus, Download, Upload, Printer, EditPen, Delete, View, DataAnalysis, ArrowDown
} from '@element-plus/icons-vue'

// 路由信息
const route = useRoute()

// 表格加载状态
const tableLoading = ref(false)

// 筛选条件
const filterForm = reactive({
  batch: '',
  dateRange: []
})

// 表格数据
const tableData = ref([])

// 分页信息
const pagination = reactive({
  currentPage: 1,
  pageSize: 10,
  total: 0
})

// 选择的行
const selectedRows = ref([])

// 对话框状态
const dialogVisible = ref(false)
const detailDialogVisible = ref(false)
const dialogTitle = ref('')
const isEditMode = ref(false)

// 表单数据
const formData = reactive({
  id: '',
  batchNumber: '',
  breed: '',
  breedingCycle: '',
  recordDate: '',
  weather: '',
  waterTemp: null,
  dissolvedOxygen: null,
  ph: null,
  feedingAmount: null,
  medicineRecord: '',
  animalCount: null,
  avgWeight: null,
  growthStatus: '',
  abnormalSituation: '',
  treatment: '',
  treatmentResult: '',
  responsiblePerson: '',
  operator: '',
  createdTime: '',
  updatedTime: ''
})

// 详情数据
const detailData = ref({})

// 表单规则
const formRules = reactive({
  batchNumber: [{ required: true, message: '请输入养殖批次', trigger: 'blur' }],
  breed: [{ required: true, message: '请输入养殖品种', trigger: 'blur' }],
  recordDate: [{ required: true, message: '请选择记录日期', trigger: 'change' }],
  waterTemp: [{ required: true, message: '请输入水温', trigger: 'blur' }],
  dissolvedOxygen: [{ required: true, message: '请输入溶氧量', trigger: 'blur' }],
  ph: [{ required: true, message: '请输入PH值', trigger: 'blur' }],
  feedingAmount: [{ required: true, message: '请输入投喂量', trigger: 'blur' }],
  animalCount: [{ required: true, message: '请输入动物数量', trigger: 'blur' }],
  avgWeight: [{ required: true, message: '请输入平均体重', trigger: 'blur' }],
  responsiblePerson: [{ required: true, message: '请输入负责人', trigger: 'blur' }]
})

// 表单引用
const formRef = ref(null)

// 图表引用
const chartRef = ref(null)
let chartInstance = null

// 图表类型
const chartType = ref('weight')

// 批次列表
const batchList = ref(['B20240101', 'B20240102', 'B20240103', 'B20240104', 'B20240105'])

// 模拟数据
const mockData = () => {
  const data = []
  const breeds = ['南美白对虾', '斑节对虾', '罗非鱼', '草鱼', '鲫鱼']
  const weathers = ['晴天', '多云', '阴天', '雨天', '雪天']
  const responsiblePersons = ['张三', '李四', '王五', '赵六', '孙七']
  const operators = ['管理员', '操作员A', '操作员B', '操作员C', '操作员D']
  
  for (let i = 1; i <= 100; i++) {
    const date = new Date()
    date.setDate(date.getDate() - (100 - i))
    
    data.push({
      id: `BR${i.toString().padStart(6, '0')}`,
      batchNumber: `B202401${(i % 5 + 1).toString().padStart(2, '0')}`,
      breed: breeds[Math.floor(Math.random() * breeds.length)],
      breedingCycle: `${Math.floor(Math.random() * 120 + 60)}天`,
      recordDate: date.toISOString().split('T')[0],
      weather: weathers[Math.floor(Math.random() * weathers.length)],
      waterTemp: parseFloat((Math.random() * 15 + 15).toFixed(1)),
      dissolvedOxygen: parseFloat((Math.random() * 4 + 4).toFixed(1)),
      ph: parseFloat((Math.random() * 2 + 7).toFixed(1)),
      feedingAmount: parseFloat((Math.random() * 20 + 10).toFixed(1)),
      medicineRecord: Math.random() > 0.7 ? `使用${['二氧化氯', '聚维酮碘', '戊二醛'][Math.floor(Math.random() * 3)]}消毒` : '',
      animalCount: Math.floor(Math.random() * 1000 + 5000),
      avgWeight: parseFloat((Math.random() * 10 + 20).toFixed(1)),
      growthStatus: Math.random() > 0.1 ? '正常' : '异常',
      abnormalSituation: Math.random() > 0.8 ? `发现${['白斑病', '红体病', '肠炎'][Math.floor(Math.random() * 3)]}` : '',
      treatment: Math.random() > 0.8 ? `使用${['氟苯尼考', '土霉素', '恩诺沙星'][Math.floor(Math.random() * 3)]}治疗` : '',
      treatmentResult: Math.random() > 0.8 ? Math.random() > 0.5 ? '治愈' : '未治愈' : '',
      responsiblePerson: responsiblePersons[Math.floor(Math.random() * responsiblePersons.length)],
      operator: operators[Math.floor(Math.random() * operators.length)],
      createdTime: new Date().toISOString().replace('T', ' ').substring(0, 19),
      updatedTime: new Date().toISOString().replace('T', ' ').substring(0, 19)
    })
  }
  return data
}

// 初始化数据
const initData = () => {
  tableLoading.value = true
  
  // 模拟API请求
  setTimeout(() => {
    const data = mockData()
    tableData.value = data.slice(0, pagination.pageSize)
    pagination.total = data.length
    tableLoading.value = false
    
    // 初始化图表
    initChart()
  }, 1000)
}

// 查询数据
const searchRecords = () => {
  tableLoading.value = true
  
  // 模拟API请求
  setTimeout(() => {
    const data = mockData()
    let filteredData = data
    
    // 按批次筛选
    if (filterForm.batch) {
      filteredData = filteredData.filter(item => item.batchNumber === filterForm.batch)
    }
    
    // 按日期范围筛选
    if (filterForm.dateRange && filterForm.dateRange.length === 2) {
      const startDate = filterForm.dateRange[0]
      const endDate = filterForm.dateRange[1]
      filteredData = filteredData.filter(item => {
        const itemDate = new Date(item.recordDate)
        return itemDate >= startDate && itemDate <= endDate
      })
    }
    
    tableData.value = filteredData.slice(0, pagination.pageSize)
    pagination.total = filteredData.length
    pagination.currentPage = 1
    tableLoading.value = false
    
    // 更新图表
    updateChart()
  }, 1000)
}

// 重置筛选
const resetFilters = () => {
  filterForm.batch = ''
  filterForm.dateRange = []
  initData()
}

// 分页大小变化
const handleSizeChange = (val) => {
  pagination.pageSize = val
  initData()
}

// 当前页变化
const handleCurrentChange = (val) => {
  pagination.currentPage = val
  initData()
}

// 选择行变化
const handleSelectionChange = (val) => {
  selectedRows.value = val
}

// 新增记录
const handleAdd = () => {
  isEditMode.value = false
  dialogTitle.value = '新增养殖记录'
  dialogVisible.value = true
  
  // 重置表单
  resetForm()
}

// 编辑记录
const handleEdit = (row) => {
  isEditMode.value = true
  dialogTitle.value = '编辑养殖记录'
  dialogVisible.value = true
  
  // 填充表单数据
  Object.assign(formData, row)
  formData.recordDate = new Date(row.recordDate)
}

// 删除记录
const handleDelete = (row) => {
  ElMessageBox.confirm('确定要删除这条养殖记录吗？', '删除确认', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(() => {
    // 模拟API请求
    setTimeout(() => {
      // 从表格数据中删除
      const index = tableData.value.findIndex(item => item.id === row.id)
      if (index > -1) {
        tableData.value.splice(index, 1)
        pagination.total--
      }
      
      ElMessage.success('删除成功')
      
      // 更新图表
      updateChart()
    }, 500)
  }).catch(() => {
    // 取消删除
  })
}

// 查看详情
const viewDetails = (row) => {
  detailData.value = row
  detailDialogVisible.value = true
}

// 关闭对话框
const handleClose = () => {
  dialogVisible.value = false
  resetForm()
}

// 重置表单
const resetForm = () => {
  formData.id = ''
  formData.batchNumber = ''
  formData.breed = ''
  formData.breedingCycle = ''
  formData.recordDate = ''
  formData.weather = ''
  formData.waterTemp = null
  formData.dissolvedOxygen = null
  formData.ph = null
  formData.feedingAmount = null
  formData.medicineRecord = ''
  formData.animalCount = null
  formData.avgWeight = null
  formData.growthStatus = ''
  formData.abnormalSituation = ''
  formData.treatment = ''
  formData.treatmentResult = ''
  formData.responsiblePerson = ''
  formData.operator = '管理员'
  formData.createdTime = ''
  formData.updatedTime = ''
  
  if (formRef.value) {
    formRef.value.resetFields()
  }
}

// 提交表单
const submitForm = () => {
  if (!formRef.value) return
  
  formRef.value.validate((valid) => {
    if (valid) {
      // 模拟API请求
      setTimeout(() => {
        const now = new Date().toISOString().replace('T', ' ').substring(0, 19)
        
        if (isEditMode.value) {
          // 编辑模式
          const index = tableData.value.findIndex(item => item.id === formData.id)
          if (index > -1) {
            tableData.value[index] = {
              ...formData,
              recordDate: formData.recordDate ? formData.recordDate.toISOString().split('T')[0] : '',
              updatedTime: now
            }
          }
          ElMessage.success('编辑成功')
        } else {
          // 新增模式
          const newRecord = {
            ...formData,
            id: `BR${(tableData.value.length + 1).toString().padStart(6, '0')}`,
            createdTime: now,
            updatedTime: now,
            recordDate: formData.recordDate ? formData.recordDate.toISOString().split('T')[0] : ''
          }
          tableData.value.unshift(newRecord)
          pagination.total++
          ElMessage.success('新增成功')
        }
        
        dialogVisible.value = false
        
        // 更新图表
        updateChart()
      }, 1000)
    } else {
      return false
    }
  })
}

// 初始化图表
const initChart = () => {
  if (!chartRef.value) return
  
  chartInstance = echarts.init(chartRef.value)
  updateChart()
}

// 更新图表
const updateChart = () => {
  if (!chartInstance) return
  
  let option = {}
  
  // 按日期排序数据
  const sortedData = [...tableData.value].sort((a, b) => new Date(a.recordDate) - new Date(b.recordDate))
  const dates = sortedData.map(item => item.recordDate)
  
  if (chartType.value === 'weight') {
    // 体重增长曲线
    option = {
      tooltip: {
        trigger: 'axis',
        formatter: '{b}<br/>平均体重: {c}g'
      },
      xAxis: {
        type: 'category',
        data: dates,
        axisLabel: {
          rotate: 45
        }
      },
      yAxis: {
        type: 'value',
        name: '平均体重(g)'
      },
      series: [{
        data: sortedData.map(item => item.avgWeight),
        type: 'line',
        smooth: true,
        lineStyle: {
          color: '#1890ff'
        },
        areaStyle: {
          color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
            { offset: 0, color: 'rgba(24, 144, 255, 0.3)' },
            { offset: 1, color: 'rgba(24, 144, 255, 0.1)' }
          ])
        }
      }]
    }
  } else if (chartType.value === 'waterQuality') {
    // 水质指标变化
    option = {
      tooltip: {
        trigger: 'axis'
      },
      legend: {
        data: ['水温(°C)', '溶氧量(mg/L)', 'PH值'],
        bottom: 0
      },
      xAxis: {
        type: 'category',
        data: dates,
        axisLabel: {
          rotate: 45
        }
      },
      yAxis: {
        type: 'value'
      },
      series: [
        {
          name: '水温(°C)',
          data: sortedData.map(item => item.waterTemp),
          type: 'line',
          smooth: true,
          lineStyle: {
            color: '#ff4d4f'
          }
        },
        {
          name: '溶氧量(mg/L)',
          data: sortedData.map(item => item.dissolvedOxygen),
          type: 'line',
          smooth: true,
          lineStyle: {
            color: '#52c41a'
          }
        },
        {
          name: 'PH值',
          data: sortedData.map(item => item.ph),
          type: 'line',
          smooth: true,
          lineStyle: {
            color: '#faad14'
          }
        }
      ]
    }
  } else if (chartType.value === 'feeding') {
    // 投喂量变化
    option = {
      tooltip: {
        trigger: 'axis',
        formatter: '{b}<br/>投喂量: {c}kg'
      },
      xAxis: {
        type: 'category',
        data: dates,
        axisLabel: {
          rotate: 45
        }
      },
      yAxis: {
        type: 'value',
        name: '投喂量(kg)'
      },
      series: [{
        data: sortedData.map(item => item.feedingAmount),
        type: 'bar',
        itemStyle: {
          color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
            { offset: 0, color: '#1890ff' },
            { offset: 1, color: '#52c41a' }
          ])
        }
      }]
    }
  }
  
  chartInstance.setOption(option)
}

// 监听图表类型变化
watch(chartType, () => {
  updateChart()
})

// 导出Excel
const exportExcel = () => {
  if (tableData.value.length === 0) {
    ElMessage.warning('暂无数据可导出')
    return
  }
  
  // 模拟导出
  ElMessage.info('Excel导出功能开发中...')
}

// 导入Excel
const handleImport = () => {
  ElMessage.info('Excel导入功能开发中...')
}

// 打印功能
const handlePrint = () => {
  if (tableData.value.length === 0) {
    ElMessage.warning('暂无数据可打印')
    return
  }
  
  // 模拟打印
  ElMessage.info('打印功能开发中...')
}

// 检查权限
const hasPermission = (permissions) => {
  // 模拟权限检查
  const userPermissions = ['add', 'edit', 'delete', 'import', 'export', 'print']
  return permissions.every(perm => userPermissions.includes(perm))
}

// 监听窗口大小变化
const handleResize = () => {
  chartInstance?.resize()
}

// 初始化
onMounted(() => {
  initData()
  window.addEventListener('resize', handleResize)
})

// 销毁
onUnmounted(() => {
  if (chartInstance) {
    chartInstance.dispose()
    chartInstance = null
  }
  window.removeEventListener('resize', handleResize)
})
</script>

<style scoped>
.breeding-record-container {
  padding: 20px;
  min-height: 100vh;
  background-color: #f5f7fa;
}

.main-card {
  margin-bottom: 20px;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.header-actions {
  display: flex;
  align-items: center;
  gap: 20px;
}

.filter-section {
  display: flex;
  align-items: center;
  gap: 10px;
}

.action-section {
  display: flex;
  align-items: center;
  gap: 10px;
}

.table-section {
  margin-bottom: 20px;
}

.pagination {
  margin-top: 20px;
  text-align: right;
}

.chart-section {
  margin-top: 20px;
}

.chart-card {
  height: 400px;
}

.chart-container {
  height: calc(100% - 50px);
}

.chart {
  width: 100%;
  height: 100%;
}

.section-title {
  display: flex;
  align-items: center;
  gap: 8px;
  font-weight: 600;
}

/* 响应式设计 */
@media (max-width: 1200px) {
  .header-actions {
    flex-direction: column;
    align-items: flex-start;
    gap: 10px;
  }
  
  .filter-section {
    flex-wrap: wrap;
  }
  
  .action-section {
    width: 100%;
    justify-content: space-between;
  }
}

@media (max-width: 768px) {
  .card-header {
    flex-direction: column;
    align-items: flex-start;
    gap: 10px;
  }
  
  .filter-section {
    width: 100%;
  }
  
  .el-select,
  .el-date-picker,
  .el-button {
    width: 100% !important;
  }
}
</style>