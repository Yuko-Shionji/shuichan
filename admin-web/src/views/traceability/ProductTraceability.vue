<template>
  <div class="product-traceability-container">
    <div class="el-card">
      <div class="el-card__header">
        <h3>产品溯源管理</h3>
      </div>
      <div class="el-card__body">
        <!-- 溯源码查询区 -->
        <div class="trace-code-section">
          <el-input
            v-model="traceCode"
            placeholder="输入溯源码查询"
            style="width: 400px; margin-right: 20px"
          >
            <template #prepend>
              <el-icon><Search /></el-icon>
            </template>
          </el-input>
          <el-button type="primary" @click="handleTraceCodeQuery">
            <el-icon><Search /></el-icon> 查询溯源
          </el-button>
          <el-button type="success" @click="handleGenerateTraceCode">
            <el-icon><Document /></el-icon> 生成溯源码
          </el-button>
        </div>

        <!-- 溯源查询结果区 -->
        <div v-if="traceResult" class="trace-result-section">
          <h4>溯源查询结果</h4>
          <el-card class="trace-result-card">
            <template #header>
              <div class="card-header">
                <span>{{ traceResult.productName }}</span>
                <el-tag size="small" :type="traceResult.status === 1 ? 'success' : 'danger'">
                  {{ traceResult.status === 1 ? '正常' : '异常' }}
                </el-tag>
              </div>
            </template>
            <div class="trace-result-info">
              <p>溯源码: {{ traceResult.traceCode }}</p>
              <p>批次号: {{ traceResult.batchNumber }}</p>
              <p>生产日期: {{ formatDate(traceResult.productionDate) }}</p>
              <p>有效期至: {{ formatDate(traceResult.expiryDate) }}</p>
            </div>
          </el-card>
        </div>

        <!-- 溯源信息时间线 -->
        <div v-if="traceResult" class="trace-timeline-section">
          <h4>溯源信息时间线</h4>
          <el-timeline>
            <el-timeline-item
              v-for="record in traceResult.traceRecords"
              :key="record.id"
              :timestamp="formatDate(record.recordTime)"
            >
              <el-card shadow="hover">
                <template #header>
                  <div class="card-header">
                    <span>{{ record.operationType }}</span>
                    <el-tag size="small" type="primary">{{ record.operator }}</el-tag>
                  </div>
                </template>
                <div class="record-content">
                  <p>{{ record.operationContent }}</p>
                  <p v-if="record.remark" class="remark">备注: {{ record.remark }}</p>
                </div>
              </el-card>
            </el-timeline-item>
          </el-timeline>
        </div>

        <!-- 产品溯源列表 -->
        <div class="traceability-list-section">
          <h4>产品溯源列表</h4>
          <el-table :data="traceabilityList" stripe style="width: 100%">
            <el-table-column prop="traceCode" label="溯源码" width="200" />
            <el-table-column prop="productName" label="产品名称" min-width="200" />
            <el-table-column prop="batchNumber" label="批次号" width="150" />
            <el-table-column prop="productionDate" label="生产日期" width="150" :formatter="formatDate" />
            <el-table-column prop="expiryDate" label="有效期至" width="150" :formatter="formatDate" />
            <el-table-column prop="status" label="状态" width="100">
              <template #default="scope">
                <el-tag :type="scope.row.status === 1 ? 'success' : 'danger'">
                  {{ scope.row.status === 1 ? '正常' : '异常' }}
                </el-tag>
              </template>
            </el-table-column>
            <el-table-column label="操作" width="180" fixed="right">
              <template #default="scope">
                <el-button size="small" type="primary" @click="handleViewDetails(scope.row)">
                  <el-icon><View /></el-icon> 查看详情
                </el-button>
                <el-button size="small" @click="handleUpdateTrace(scope.row)">
                  <el-icon><Edit /></el-icon> 更新溯源
                </el-button>
              </template>
            </el-table-column>
          </el-table>

          <!-- 分页 -->
          <div class="pagination">
            <el-pagination
              @size-change="handleSizeChange"
              @current-change="handleCurrentChange"
              :current-page="currentPage"
              :page-sizes="[10, 20, 50, 100]"
              :page-size="pageSize"
              layout="total, sizes, prev, pager, next, jumper"
              :total="totalCount"
            />
          </div>
        </div>
      </div>
    </div>

    <!-- 溯源码生成对话框 -->
    <el-dialog
      v-model="generateDialogVisible"
      title="生成溯源码"
      width="600px"
      :close-on-click-modal="false"
    >
      <el-form :model="generateForm" label-width="100px" :rules="generateRules" ref="generateFormRef">
        <el-form-item label="产品名称" prop="productName">
          <el-input v-model="generateForm.productName" placeholder="请输入产品名称" />
        </el-form-item>
        <el-form-item label="批次号" prop="batchNumber">
          <el-input v-model="generateForm.batchNumber" placeholder="请输入批次号" />
        </el-form-item>
        <el-form-item label="生产日期" prop="productionDate">
          <el-date-picker
            v-model="generateForm.productionDate"
            type="date"
            placeholder="选择生产日期"
            style="width: 100%"
          />
        </el-form-item>
        <el-form-item label="有效期至" prop="expiryDate">
          <el-date-picker
            v-model="generateForm.expiryDate"
            type="date"
            placeholder="选择有效期至"
            style="width: 100%"
          />
        </el-form-item>
        <el-form-item label="数量" prop="quantity">
          <el-input-number
            v-model="generateForm.quantity"
            :min="1"
            :max="10000"
            style="width: 100%"
          />
        </el-form-item>
      </el-form>
      <template #footer>
        <div class="dialog-footer">
          <el-button @click="generateDialogVisible = false">取消</el-button>
          <el-button type="primary" @click="handleGenerateSubmit">生成溯源码</el-button>
        </div>
      </template>
    </el-dialog>

    <!-- 更新溯源信息对话框 -->
    <el-dialog
      v-model="updateDialogVisible"
      title="更新溯源信息"
      width="600px"
      :close-on-click-modal="false"
    >
      <el-form :model="updateForm" label-width="100px" :rules="updateRules" ref="updateFormRef">
        <el-form-item label="溯源码" prop="traceCode">
          <el-input v-model="updateForm.traceCode" readonly />
        </el-form-item>
        <el-form-item label="操作类型" prop="operationType">
          <el-select v-model="updateForm.operationType" placeholder="选择操作类型">
            <el-option label="养殖记录" value="养殖" />
            <el-option label="加工记录" value="加工" />
            <el-option label="包装记录" value="包装" />
            <el-option label="运输记录" value="运输" />
            <el-option label="销售记录" value="销售" />
          </el-select>
        </el-form-item>
        <el-form-item label="操作内容" prop="operationContent">
          <el-input
            v-model="updateForm.operationContent"
            type="textarea"
            :rows="4"
            placeholder="请输入操作内容"
          />
        </el-form-item>
        <el-form-item label="操作员" prop="operator">
          <el-input v-model="updateForm.operator" placeholder="请输入操作员" />
        </el-form-item>
        <el-form-item label="备注">
          <el-input
            v-model="updateForm.remark"
            type="textarea"
            :rows="2"
            placeholder="请输入备注"
          />
        </el-form-item>
      </el-form>
      <template #footer>
        <div class="dialog-footer">
          <el-button @click="updateDialogVisible = false">取消</el-button>
          <el-button type="primary" @click="handleUpdateSubmit">更新溯源</el-button>
        </div>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted, reactive } from 'vue'
import { Search, Document, View, Edit } from '@element-plus/icons-vue'
import { ElMessage } from 'element-plus'

// 溯源码查询
const traceCode = ref('')
const traceResult = ref(null)

// 分页数据
const currentPage = ref(1)
const pageSize = ref(10)
const totalCount = ref(0)

// 溯源列表
const traceabilityList = ref([])

// 生成溯源码对话框
const generateDialogVisible = ref(false)
const generateFormRef = ref(null)
const generateForm = reactive({
  productName: '',
  batchNumber: '',
  productionDate: '',
  expiryDate: '',
  quantity: 1
})

const generateRules = reactive({
  productName: [{ required: true, message: '请输入产品名称', trigger: 'blur' }],
  batchNumber: [{ required: true, message: '请输入批次号', trigger: 'blur' }],
  productionDate: [{ required: true, message: '请选择生产日期', trigger: 'change' }],
  expiryDate: [{ required: true, message: '请选择有效期至', trigger: 'change' }],
  quantity: [{ required: true, message: '请输入数量', trigger: 'change' }]
})

// 更新溯源信息对话框
const updateDialogVisible = ref(false)
const updateFormRef = ref(null)
const updateForm = reactive({
  traceCode: '',
  operationType: '',
  operationContent: '',
  operator: '',
  remark: ''
})

const updateRules = reactive({
  operationType: [{ required: true, message: '请选择操作类型', trigger: 'change' }],
  operationContent: [{ required: true, message: '请输入操作内容', trigger: 'blur' }],
  operator: [{ required: true, message: '请输入操作员', trigger: 'blur' }]
})

// 初始化加载数据
onMounted(() => {
  fetchTraceabilityList()
})

// 获取溯源列表
const fetchTraceabilityList = () => {
  // 模拟API请求
  traceabilityList.value = [
    {
      id: 1,
      traceCode: 'FJND202601100001',
      productName: '宁德大黄鱼',
      batchNumber: '2026011001',
      productionDate: new Date('2026-01-10'),
      expiryDate: new Date('2026-01-20'),
      status: 1
    },
    {
      id: 2,
      traceCode: 'FJND202601100002',
      productName: '宁德对虾',
      batchNumber: '2026011002',
      productionDate: new Date('2026-01-10'),
      expiryDate: new Date('2026-01-15'),
      status: 1
    },
    {
      id: 3,
      traceCode: 'FJND202601090001',
      productName: '宁德海带',
      batchNumber: '2026010901',
      productionDate: new Date('2026-01-09'),
      expiryDate: new Date('2026-01-19'),
      status: 1
    },
    {
      id: 4,
      traceCode: 'FJND202601090002',
      productName: '宁德紫菜',
      batchNumber: '2026010902',
      productionDate: new Date('2026-01-09'),
      expiryDate: new Date('2026-01-19'),
      status: 1
    },
    {
      id: 5,
      traceCode: 'FJND202601080001',
      productName: '宁德鲍鱼',
      batchNumber: '2026010801',
      productionDate: new Date('2026-01-08'),
      expiryDate: new Date('2026-01-18'),
      status: 1
    }
  ]
  totalCount.value = traceabilityList.value.length
}

// 溯源码查询
const handleTraceCodeQuery = () => {
  if (!traceCode.value) {
    ElMessage.warning('请输入溯源码')
    return
  }
  
  // 模拟API请求
  traceResult.value = {
    id: 1,
    traceCode: traceCode.value,
    productName: '宁德大黄鱼',
    batchNumber: '2026011001',
    productionDate: new Date('2026-01-10'),
    expiryDate: new Date('2026-01-20'),
    status: 1,
    traceRecords: [
      {
        id: 1,
        operationType: '养殖记录',
        operationContent: '大黄鱼养殖完成，符合质量标准',
        operator: '张三',
        recordTime: new Date('2026-01-10 08:30:00'),
        remark: '养殖环境优良，无疾病记录'
      },
      {
        id: 2,
        operationType: '加工记录',
        operationContent: '大黄鱼加工完成，符合食品安全标准',
        operator: '李四',
        recordTime: new Date('2026-01-10 10:00:00'),
        remark: '加工车间温度符合要求'
      },
      {
        id: 3,
        operationType: '包装记录',
        operationContent: '大黄鱼包装完成，使用环保包装材料',
        operator: '王五',
        recordTime: new Date('2026-01-10 12:00:00'),
        remark: '包装完好，无破损'
      },
      {
        id: 4,
        operationType: '运输记录',
        operationContent: '大黄鱼运输至销售点，冷链运输',
        operator: '赵六',
        recordTime: new Date('2026-01-10 14:00:00'),
        remark: '运输温度保持在0-4℃'
      }
    ]
  }
  
  ElMessage.success('溯源查询成功')
}

// 生成溯源码
const handleGenerateTraceCode = () => {
  generateDialogVisible.value = true
}

// 提交生成溯源码
const handleGenerateSubmit = () => {
  if (!generateFormRef.value) return
  
  generateFormRef.value.validate((valid) => {
    if (valid) {
      // 模拟API请求生成溯源码
      const newTraceCode = `FJND${formatDateForCode(new Date(generateForm.productionDate))}${Math.floor(Math.random() * 10000).toString().padStart(4, '0')}`
      
      ElMessage.success(`溯源码生成成功: ${newTraceCode}`)
      generateDialogVisible.value = false
      
      // 清空表单
      generateForm.productName = ''
      generateForm.batchNumber = ''
      generateForm.productionDate = ''
      generateForm.expiryDate = ''
      generateForm.quantity = 1
    }
  })
}

// 更新溯源信息
const handleUpdateTrace = (item) => {
  // 初始化更新表单
  updateForm.traceCode = item.traceCode
  updateForm.operationType = ''
  updateForm.operationContent = ''
  updateForm.operator = ''
  updateForm.remark = ''
  
  updateDialogVisible.value = true
}

// 提交更新溯源信息
const handleUpdateSubmit = () => {
  if (!updateFormRef.value) return
  
  updateFormRef.value.validate((valid) => {
    if (valid) {
      ElMessage.success('溯源信息更新成功')
      updateDialogVisible.value = false
      // 实际应用中应调用更新接口
    }
  })
}

// 查看溯源详情
const handleViewDetails = (item) => {
  traceCode.value = item.traceCode
  handleTraceCodeQuery()
}

// 分页
const handleSizeChange = (size) => {
  pageSize.value = size
  fetchTraceabilityList()
}

const handleCurrentChange = (current) => {
  currentPage.value = current
  fetchTraceabilityList()
}

// 格式化日期
const formatDate = (date) => {
  if (!date) return ''
  return new Date(date).toLocaleString()
}

// 格式化日期用于生成溯源码
const formatDateForCode = (date) => {
  if (!date) return ''
  const year = date.getFullYear()
  const month = (date.getMonth() + 1).toString().padStart(2, '0')
  const day = date.getDate().toString().padStart(2, '0')
  return `${year}${month}${day}`
}
</script>

<style scoped>
.product-traceability-container {
  padding: 20px;
}

.trace-code-section {
  margin-bottom: 30px;
}

.trace-result-section {
  margin-bottom: 30px;
}

.trace-result-section h4 {
  margin-bottom: 20px;
  font-size: 18px;
  color: #333;
}

.trace-result-info {
  margin-top: 20px;
}

.trace-timeline-section {
  margin-bottom: 30px;
}

.trace-timeline-section h4 {
  margin-bottom: 20px;
  font-size: 18px;
  color: #333;
}

.traceability-list-section h4 {
  margin-bottom: 20px;
  font-size: 18px;
  color: #333;
}

.pagination {
  margin-top: 20px;
  display: flex;
  justify-content: flex-end;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.record-content {
  margin-top: 10px;
}

.remark {
  font-size: 14px;
  color: #666;
  margin-top: 10px;
}
</style>
