<template>
  <div class="product-grade-container">
    <!-- 页面标题和操作按钮 -->
    <div class="page-header">
      <h2>{{ $route.meta.title }}</h2>
      <div class="header-actions">
        <el-button type="primary" @click="handleCreateGrade">
          <el-icon><Plus /></el-icon> 创建产品分级
        </el-button>
        <el-button type="success" @click="handleGenerateTraceCode">
          <el-icon><Ticket /></el-icon> 生成溯源码
        </el-button>
        <el-button type="warning" @click="handleQueryTrace">
          <el-icon><Search /></el-icon> 查询溯源
        </el-button>
      </div>
    </div>

    <!-- 搜索和筛选条件 -->
    <el-form :model="searchForm" label-width="80px" class="search-form">
      <el-row :gutter="20">
        <el-col :span="6">
          <el-form-item label="产品ID">
            <el-input v-model="searchForm.productId" placeholder="请输入产品ID" />
          </el-form-item>
        </el-col>
        <el-col :span="6">
          <el-form-item label="溯源码">
            <el-input v-model="searchForm.traceabilityCode" placeholder="请输入溯源码" />
          </el-form-item>
        </el-col>
        <el-col :span="6">
          <el-form-item label="产品等级">
            <el-select v-model="searchForm.gradeLevel" placeholder="请选择产品等级">
              <el-option label="一级" :value="1" />
              <el-option label="二级" :value="2" />
              <el-option label="三级" :value="3" />
              <el-option label="四级" :value="4" />
            </el-select>
          </el-form-item>
        </el-col>
        <el-col :span="6">
          <el-form-item label="处理状态">
            <el-select v-model="searchForm.status" placeholder="请选择处理状态">
              <el-option label="未处理" :value="0" />
              <el-option label="处理中" :value="1" />
              <el-option label="已完成" :value="2" />
            </el-select>
          </el-form-item>
        </el-col>
      </el-row>
      <el-row :gutter="20">
        <el-col :span="12" class="search-buttons">
          <el-button type="primary" @click="handleSearch">查询</el-button>
          <el-button @click="resetForm">重置</el-button>
        </el-col>
      </el-row>
    </el-form>

    <!-- 产品分级记录表格 -->
    <el-card>
      <el-table :data="productGradeList" stripe style="width: 100%">
        <el-table-column prop="id" label="ID" width="80" />
        <el-table-column prop="productId" label="产品ID" width="120" />
        <el-table-column prop="traceabilityCode" label="溯源码" width="200" />
        <el-table-column prop="gradeLevel" label="产品等级" width="100">
          <template #default="scope">
            <el-tag :type="getGradeLevelTagType(scope.row.gradeLevel)">
              {{ getGradeLevelText(scope.row.gradeLevel) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="productWeight" label="产品重量(kg)" width="120" />
        <el-table-column prop="productSize" label="产品规格" width="120" />
        <el-table-column prop="areaId" label="养殖区域ID" width="120" />
        <el-table-column prop="status" label="处理状态" width="120">
          <template #default="scope">
            <el-tag :type="getStatusTagType(scope.row.status)">
              {{ getStatusText(scope.row.status) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="创建时间" width="180" />
        <el-table-column label="操作" width="200" fixed="right">
          <template #default="scope">
            <el-button type="primary" size="small" @click="handleViewDetail(scope.row)">
              详情
            </el-button>
            <el-button type="success" size="small" @click="handleUpdateGrade(scope.row)">
              编辑
            </el-button>
            <el-button type="info" size="small" @click="handleViewTrace(scope.row)">
              溯源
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

    <!-- 创建产品分级弹窗 -->
    <el-dialog
      v-model="createDialogVisible"
      title="创建产品分级"
      width="600px"
    >
      <el-form :model="productGradeForm" label-width="100px" :rules="productGradeRules" ref="productGradeFormRef">
        <el-form-item label="产品ID" prop="productId">
          <el-input v-model="productGradeForm.productId" placeholder="请输入产品ID" />
        </el-form-item>
        <el-form-item label="养殖区域ID" prop="areaId">
          <el-input v-model="productGradeForm.areaId" placeholder="请输入养殖区域ID" />
        </el-form-item>
        <el-form-item label="产品等级" prop="gradeLevel">
          <el-select v-model="productGradeForm.gradeLevel" placeholder="请选择产品等级">
            <el-option label="一级" :value="1" />
            <el-option label="二级" :value="2" />
            <el-option label="三级" :value="3" />
            <el-option label="四级" :value="4" />
          </el-select>
        </el-form-item>
        <el-form-item label="产品重量(kg)" prop="productWeight">
          <el-input v-model.number="productGradeForm.productWeight" placeholder="请输入产品重量" />
        </el-form-item>
        <el-form-item label="产品规格" prop="productSize">
          <el-input v-model="productGradeForm.productSize" placeholder="请输入产品规格" />
        </el-form-item>
        <el-form-item label="产品描述" prop="productDescription">
          <el-input
            v-model="productGradeForm.productDescription"
            type="textarea"
            :rows="3"
            placeholder="请输入产品描述"
          />
        </el-form-item>
      </el-form>
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="createDialogVisible = false">取消</el-button>
          <el-button type="primary" @click="handleCreateGradeSubmit">确定</el-button>
        </span>
      </template>
    </el-dialog>

    <!-- 生成溯源码弹窗 -->
    <el-dialog
      v-model="generateTraceCodeDialogVisible"
      title="生成溯源码"
      width="500px"
    >
      <el-form :model="generateTraceForm" label-width="100px">
        <el-form-item label="产品ID" prop="productId">
          <el-input v-model="generateTraceForm.productId" placeholder="请输入产品ID" />
        </el-form-item>
        <el-form-item label="养殖区域ID" prop="areaId">
          <el-input v-model="generateTraceForm.areaId" placeholder="请输入养殖区域ID" />
        </el-form-item>
      </el-form>
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="generateTraceCodeDialogVisible = false">取消</el-button>
          <el-button type="primary" @click="handleGenerateTraceCodeSubmit">生成</el-button>
        </span>
      </template>
    </el-dialog>

    <!-- 查询溯源弹窗 -->
    <el-dialog
      v-model="queryTraceDialogVisible"
      title="查询溯源信息"
      width="500px"
    >
      <el-form :model="queryTraceForm" label-width="100px">
        <el-form-item label="溯源码" prop="traceabilityCode">
          <el-input v-model="queryTraceForm.traceabilityCode" placeholder="请输入溯源码" />
        </el-form-item>
      </el-form>
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="queryTraceDialogVisible = false">取消</el-button>
          <el-button type="primary" @click="handleQueryTraceSubmit">查询</el-button>
        </span>
      </template>
    </el-dialog>

    <!-- 编辑产品分级弹窗 -->
    <el-dialog
      v-model="updateDialogVisible"
      title="编辑产品分级"
      width="600px"
    >
      <el-form :model="updateGradeForm" label-width="100px" :rules="productGradeRules" ref="updateGradeFormRef">
        <el-form-item label="产品ID" prop="productId">
          <el-input v-model="updateGradeForm.productId" placeholder="请输入产品ID" disabled />
        </el-form-item>
        <el-form-item label="养殖区域ID" prop="areaId">
          <el-input v-model="updateGradeForm.areaId" placeholder="请输入养殖区域ID" />
        </el-form-item>
        <el-form-item label="产品等级" prop="gradeLevel">
          <el-select v-model="updateGradeForm.gradeLevel" placeholder="请选择产品等级">
            <el-option label="一级" :value="1" />
            <el-option label="二级" :value="2" />
            <el-option label="三级" :value="3" />
            <el-option label="四级" :value="4" />
          </el-select>
        </el-form-item>
        <el-form-item label="产品重量(kg)" prop="productWeight">
          <el-input v-model.number="updateGradeForm.productWeight" placeholder="请输入产品重量" />
        </el-form-item>
        <el-form-item label="产品规格" prop="productSize">
          <el-input v-model="updateGradeForm.productSize" placeholder="请输入产品规格" />
        </el-form-item>
        <el-form-item label="产品描述" prop="productDescription">
          <el-input
            v-model="updateGradeForm.productDescription"
            type="textarea"
            :rows="3"
            placeholder="请输入产品描述"
          />
        </el-form-item>
        <el-form-item label="处理状态" prop="status">
          <el-select v-model="updateGradeForm.status" placeholder="请选择处理状态">
            <el-option label="未处理" :value="0" />
            <el-option label="处理中" :value="1" />
            <el-option label="已完成" :value="2" />
          </el-select>
        </el-form-item>
      </el-form>
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="updateDialogVisible = false">取消</el-button>
          <el-button type="primary" @click="handleUpdateGradeSubmit">确定</el-button>
        </span>
      </template>
    </el-dialog>

    <!-- 产品分级详情弹窗 -->
    <el-dialog
      v-model="detailDialogVisible"
      title="产品分级详情"
      width="800px"
    >
      <div v-if="gradeDetail" class="grade-detail">
        <h3>产品分级基本信息</h3>
        <el-descriptions :column="2" border>
          <el-descriptions-item label="ID">{{ gradeDetail.id }}</el-descriptions-item>
          <el-descriptions-item label="产品ID">{{ gradeDetail.productId }}</el-descriptions-item>
          <el-descriptions-item label="溯源码">{{ gradeDetail.traceabilityCode || '-' }}</el-descriptions-item>
          <el-descriptions-item label="产品等级">{{ getGradeLevelText(gradeDetail.gradeLevel) }}</el-descriptions-item>
          <el-descriptions-item label="产品重量">{{ gradeDetail.productWeight }} kg</el-descriptions-item>
          <el-descriptions-item label="产品规格">{{ gradeDetail.productSize }}</el-descriptions-item>
          <el-descriptions-item label="养殖区域ID">{{ gradeDetail.areaId }}</el-descriptions-item>
          <el-descriptions-item label="处理状态">{{ getStatusText(gradeDetail.status) }}</el-descriptions-item>
          <el-descriptions-item label="创建时间">{{ gradeDetail.createTime }}</el-descriptions-item>
          <el-descriptions-item label="更新时间">{{ gradeDetail.updateTime || '-' }}</el-descriptions-item>
        </el-descriptions>

        <h3 style="margin-top: 20px;">产品描述</h3>
        <div class="product-description">
          {{ gradeDetail.productDescription || '无' }}
        </div>
      </div>
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="detailDialogVisible = false">关闭</el-button>
        </span>
      </template>
    </el-dialog>

    <!-- 溯源详情弹窗 -->
    <el-dialog
      v-model="traceDetailDialogVisible"
      title="溯源详情"
      width="800px"
    >
      <div v-if="traceDetail" class="trace-detail">
        <h3>产品信息</h3>
        <el-descriptions :column="2" border>
          <el-descriptions-item label="产品ID">{{ traceDetail.data.productInfo.productId }}</el-descriptions-item>
          <el-descriptions-item label="溯源码">{{ traceDetail.data.productInfo.traceabilityCode }}</el-descriptions-item>
          <el-descriptions-item label="产品等级">{{ getGradeLevelText(traceDetail.data.productInfo.gradeLevel) }}</el-descriptions-item>
          <el-descriptions-item label="产品重量">{{ traceDetail.data.productInfo.productWeight }} kg</el-descriptions-item>
          <el-descriptions-item label="产品规格">{{ traceDetail.data.productInfo.productSize }}</el-descriptions-item>
          <el-descriptions-item label="养殖区域">{{ traceDetail.data.productInfo.areaId }}</el-descriptions-item>
        </el-descriptions>

        <h3 style="margin-top: 20px;">苗种溯源</h3>
        <el-table :data="traceDetail.data.seedTraceability" stripe style="width: 100%">
          <el-table-column prop="seedId" label="苗种ID" />
          <el-table-column prop="seedSource" label="苗种来源" />
          <el-table-column prop="seedTime" label="投放时间" />
          <el-table-column prop="seedQuantity" label="投放数量" />
        </el-table>

        <h3 style="margin-top: 20px;">养殖记录</h3>
        <el-table :data="traceDetail.data.breedingRecords" stripe style="width: 100%">
          <el-table-column prop="recordDate" label="记录日期" />
          <el-table-column prop="waterTemperature" label="水温(°C)" />
          <el-table-column prop="dissolvedOxygen" label="溶解氧(mg/L)" />
          <el-table-column prop="feedAmount" label="投喂量(kg)" />
          <el-table-column prop="diseasePrevention" label="病害防治" />
        </el-table>
      </div>
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="traceDetailDialogVisible = false">关闭</el-button>
        </span>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Plus, Ticket, Search } from '@element-plus/icons-vue'
import request from '@/utils/request'

// 搜索表单
const searchForm = reactive({
  productId: '',
  traceabilityCode: '',
  gradeLevel: '',
  status: ''
})

// 分页信息
const pagination = reactive({
  currentPage: 1,
  pageSize: 10,
  total: 0
})

// 产品分级记录列表
const productGradeList = ref([])

// 弹窗控制
const createDialogVisible = ref(false)
const updateDialogVisible = ref(false)
const detailDialogVisible = ref(false)
const generateTraceCodeDialogVisible = ref(false)
const queryTraceDialogVisible = ref(false)
const traceDetailDialogVisible = ref(false)

// 弹窗表单数据
const productGradeForm = reactive({
  productId: '',
  areaId: '',
  gradeLevel: '',
  productWeight: '',
  productSize: '',
  productDescription: ''
})

const updateGradeForm = reactive({
  id: '',
  productId: '',
  areaId: '',
  gradeLevel: '',
  productWeight: '',
  productSize: '',
  productDescription: '',
  status: ''
})

const generateTraceForm = reactive({
  productId: '',
  areaId: ''
})

const queryTraceForm = reactive({
  traceabilityCode: ''
})

// 溯源详情
const traceDetail = ref(null)

// 产品分级详情
const gradeDetail = ref(null)

// 表单引用
const productGradeFormRef = ref()
const updateGradeFormRef = ref()

// 表单验证规则
const productGradeRules = {
  productId: [
    { required: true, message: '请输入产品ID', trigger: 'blur' },
    { min: 1, max: 50, message: '产品ID长度应在1-50个字符之间', trigger: 'blur' }
  ],
  areaId: [
    { required: true, message: '请输入养殖区域ID', trigger: 'blur' },
    { min: 1, max: 50, message: '养殖区域ID长度应在1-50个字符之间', trigger: 'blur' }
  ],
  gradeLevel: [{ required: true, message: '请选择产品等级', trigger: 'change' }],
  productWeight: [
    { required: true, message: '请输入产品重量', trigger: 'blur' },
    { type: 'number', min: 0.001, message: '产品重量必须大于0', trigger: 'blur' }
  ],
  productSize: [
    { required: true, message: '请输入产品规格', trigger: 'blur' },
    { min: 1, max: 100, message: '产品规格长度应在1-100个字符之间', trigger: 'blur' }
  ],
  productDescription: [
    { max: 500, message: '产品描述长度不能超过500个字符', trigger: 'blur' }
  ],
  status: [{ required: true, message: '请选择处理状态', trigger: 'change' }]
}

// 获取产品等级文本
const getGradeLevelText = (level) => {
  const levelMap = {
    1: '一级',
    2: '二级',
    3: '三级',
    4: '四级'
  }
  return levelMap[level] || '未知'
}

// 获取产品等级标签类型
const getGradeLevelTagType = (level) => {
  const typeMap = {
    1: 'success',
    2: 'primary',
    3: 'warning',
    4: 'info'
  }
  return typeMap[level] || 'info'
}

// 获取状态文本
const getStatusText = (status) => {
  const statusMap = {
    0: '未处理',
    1: '处理中',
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

// 查询产品分级记录
const queryProductGradeList = async () => {
  try {
    // 模拟数据，避免依赖后端服务
    const mockData = {
      data: {
        records: [
          {
            id: 1,
            productId: 'PROD001',
            traceabilityCode: 'FJND-T-PROD-001-12345678-ABCD',
            gradeLevel: 1,
            productWeight: 5.2,
            productSize: 'L',
            areaId: 'AREA001',
            status: 2,
            productDescription: '这是一个高质量的产品，产自福建宁德地区，经过严格的质量检测',
            createTime: '2024-01-15 00:00:00',
            updateTime: '2024-01-15 00:00:00'
          },
          {
            id: 2,
            productId: 'PROD002',
            traceabilityCode: 'FJND-T-PROD-002-87654321-EFGH',
            gradeLevel: 2,
            productWeight: 4.8,
            productSize: 'M',
            areaId: 'AREA002',
            status: 1,
            productDescription: '这是一个中质量的产品，产自福建宁德地区，符合基本质量标准',
            createTime: '2024-01-14 00:00:00',
            updateTime: '2024-01-14 00:00:00'
          },
          {
            id: 3,
            productId: 'PROD003',
            traceabilityCode: '',
            gradeLevel: 3,
            productWeight: 3.5,
            productSize: 'S',
            areaId: 'AREA003',
            status: 0,
            productDescription: '这是一个普通质量的产品，产自福建宁德地区',
            createTime: '2024-01-13 00:00:00',
            updateTime: '2024-01-13 00:00:00'
          }
        ],
        total: 3
      }
    }
    
    productGradeList.value = mockData.data.records
    pagination.total = mockData.data.total
    
    // 真实API调用（暂时注释掉）
    // const params = {
    //   ...searchForm,
    //   pageNum: pagination.currentPage,
    //   pageSize: pagination.pageSize
    // }
    // 
    // const response = await request.get('/traceability/product-grade/list', { params })
    // productGradeList.value = response.data.records
    // pagination.total = response.data.total
  } catch (error) {
    const errorMsg = error.response?.data?.msg || error.message || '查询失败'
    ElMessage.error('查询失败：' + errorMsg)
    console.error('查询产品分级记录失败:', error)
  }
}

// 搜索
const handleSearch = () => {
  pagination.currentPage = 1
  queryProductGradeList()
}

// 重置表单
const resetForm = () => {
  Object.keys(searchForm).forEach(key => {
    searchForm[key] = ''
  })
  pagination.currentPage = 1
}

// 分页大小变化
const handleSizeChange = (size) => {
  pagination.pageSize = size
  queryProductGradeList()
}

// 当前页码变化
const handleCurrentChange = (current) => {
  pagination.currentPage = current
  queryProductGradeList()
}

// 创建产品分级
const handleCreateGrade = () => {
  // 重置表单
  Object.keys(productGradeForm).forEach(key => {
    productGradeForm[key] = ''
  })
  createDialogVisible.value = true
}

// 创建产品分级提交
const handleCreateGradeSubmit = async () => {
  await productGradeFormRef.value.validate(async (valid) => {
    if (valid) {
      try {
        await request.post('/traceability/product-grade/record', productGradeForm)
        ElMessage.success('创建产品分级成功')
        createDialogVisible.value = false
        // 重新查询数据
        queryProductGradeList()
      } catch (error) {
        ElMessage.error('创建失败：' + error.message)
      }
    }
  })
}

// 生成溯源码
const handleGenerateTraceCode = () => {
  generateTraceForm.productId = ''
  generateTraceForm.areaId = ''
  generateTraceCodeDialogVisible.value = true
}

// 生成溯源码提交
const handleGenerateTraceCodeSubmit = async () => {
  if (!generateTraceForm.productId || !generateTraceForm.areaId) {
    ElMessage.warning('请输入产品ID和养殖区域ID')
    return
  }
  
  try {
    const response = await request.post('/traceability/product-grade/generate-trace-code', generateTraceForm)
    const traceCode = response.data
    ElMessageBox.alert(`生成的溯源码：${traceCode}`, '溯源码生成成功', {
      confirmButtonText: '确定',
      callback: () => {
        generateTraceCodeDialogVisible.value = false
      }
    })
  } catch (error) {
    const errorMsg = error.response?.data?.msg || error.message || '生成失败'
    ElMessage.error('生成溯源码失败：' + errorMsg)
    console.error('生成溯源码失败:', error)
  }
}

// 查询溯源
const handleQueryTrace = () => {
  queryTraceForm.traceabilityCode = ''
  queryTraceDialogVisible.value = true
}

// 查询溯源提交
const handleQueryTraceSubmit = async () => {
  if (!queryTraceForm.traceabilityCode) {
    ElMessage.warning('请输入溯源码')
    return
  }
  
  try {
    const response = await request.get('/traceability/product-grade/query-full-traceability', {
      params: {
        traceabilityCode: queryTraceForm.traceabilityCode
      }
    })
    
    traceDetail.value = response.data
    queryTraceDialogVisible.value = false
    traceDetailDialogVisible.value = true
  } catch (error) {
    const errorMsg = error.response?.data?.msg || error.message || '查询失败'
    ElMessage.error('查询溯源失败：' + errorMsg)
    console.error('查询溯源失败:', error)
  }
}

// 查看详情
const handleViewDetail = async (row) => {
  try {
    const response = await request.get('/traceability/product-grade/detail', {
      params: {
        id: row.id
      }
    })
    
    gradeDetail.value = response.data
    detailDialogVisible.value = true
  } catch (error) {
    const errorMsg = error.response?.data?.msg || error.message || '获取失败'
    ElMessage.error('获取详情失败：' + errorMsg)
    console.error('获取详情失败:', error)
  }
}

// 编辑产品分级
const handleUpdateGrade = (row) => {
  // 将选中行的数据填充到编辑表单中
  Object.assign(updateGradeForm, row)
  updateDialogVisible.value = true
}

// 编辑产品分级提交
const handleUpdateGradeSubmit = async () => {
  await updateGradeFormRef.value.validate(async (valid) => {
    if (valid) {
      try {
        await request.put('/traceability/product-grade/update', updateGradeForm)
        ElMessage.success('编辑产品分级成功')
        updateDialogVisible.value = false
        // 重新查询数据
        queryProductGradeList()
      } catch (error) {
        const errorMsg = error.response?.data?.msg || error.message || '编辑失败'
        ElMessage.error('编辑失败：' + errorMsg)
        console.error('编辑产品分级失败:', error)
      }
    }
  })
}

// 查看溯源
const handleViewTrace = (row) => {
  if (!row.traceabilityCode) {
    ElMessage.warning('该产品尚未生成溯源码')
    return
  }
  
  // 调用查询溯源接口
  handleQueryTraceSubmitWithCode(row.traceabilityCode)
}

// 根据溯源码查询溯源
const handleQueryTraceSubmitWithCode = async (traceabilityCode) => {
  try {
    const response = await request.get('/traceability/product-grade/query-full-traceability', {
      params: {
        traceabilityCode: traceabilityCode
      }
    })
    
    traceDetail.value = response.data
    traceDetailDialogVisible.value = true
  } catch (error) {
    const errorMsg = error.response?.data?.msg || error.message || '查询失败'
    ElMessage.error('查询溯源失败：' + errorMsg)
    console.error('查询溯源失败:', error)
  }
}

// 页面加载时查询数据
onMounted(() => {
  queryProductGradeList()
})
</script>

<style scoped>
.product-grade-container {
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

.trace-detail h3 {
  margin-bottom: 10px;
  color: #333;
}

.grade-detail h3 {
  margin-bottom: 10px;
  color: #333;
  border-left: 4px solid #409eff;
  padding-left: 10px;
}

.product-description {
  padding: 10px;
  border: 1px solid #e4e7ed;
  border-radius: 4px;
  background-color: #fafafa;
  min-height: 80px;
  line-height: 1.5;
  color: #606266;
}

/* 优化按钮样式 */
.el-button {
  border-radius: 4px;
  transition: all 0.3s ease;
}

/* 优化表格样式 */
.el-table {
  border-radius: 4px;
  overflow: hidden;
}

.el-table__header-wrapper {
  background-color: #f5f7fa;
}

/* 优化表单样式 */
.el-form-item__label {
  font-weight: 500;
}

/* 优化弹窗样式 */
.el-dialog {
  border-radius: 4px;
  overflow: hidden;
}

.el-dialog__header {
  background-color: #fafafa;
  border-bottom: 1px solid #e4e7ed;
}

/* 优化标签样式 */
.el-tag {
  border-radius: 4px;
}

/* 优化描述列表样式 */
.el-descriptions__label {
  font-weight: 500;
}

/* 为产品等级标签添加不同的颜色 */
.el-tag.success {
  background-color: #67c23a;
  border-color: #67c23a;
}

.el-tag.primary {
  background-color: #409eff;
  border-color: #409eff;
}

.el-tag.warning {
  background-color: #e6a23c;
  border-color: #e6a23c;
}

.el-tag.info {
  background-color: #909399;
  border-color: #909399;
}
</style>
