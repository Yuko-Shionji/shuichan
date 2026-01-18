<template>
  <div class="quality-inspection-container">
    <!-- 页面标题和操作按钮 -->
    <div class="page-header">
      <h2>{{ $route.meta.title || '产品质检管理' }}</h2>
      <div class="header-actions">
        <el-button type="primary" @click="handleCreateInspection">
          <el-icon><Plus /></el-icon> 创建质检记录
        </el-button>
        <el-button type="success" @click="handleBulkInspection">
          <el-icon><DocumentCopy /></el-icon> 批量质检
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
            <el-input v-model="searchForm.traceCode" placeholder="请输入溯源码" />
          </el-form-item>
        </el-col>
        <el-col :span="6">
          <el-form-item label="质检状态">
            <el-select v-model="searchForm.status" placeholder="请选择质检状态">
              <el-option label="待质检" :value="0" />
              <el-option label="质检中" :value="1" />
              <el-option label="合格" :value="2" />
              <el-option label="不合格" :value="3" />
            </el-select>
          </el-form-item>
        </el-col>
        <el-col :span="6">
          <el-form-item label="质检结果">
            <el-select v-model="searchForm.inspectionResult" placeholder="请选择质检结果">
              <el-option label="合格" :value="1" />
              <el-option label="不合格" :value="0" />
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

    <!-- 质检记录表格 -->
    <el-card>
      <el-table :data="inspectionList" stripe style="width: 100%">
        <el-table-column prop="id" label="ID" width="80" />
        <el-table-column prop="productId" label="产品ID" width="120" />
        <el-table-column prop="traceCode" label="溯源码" width="200" />
        <el-table-column prop="productName" label="产品名称" min-width="150" />
        <el-table-column prop="batchNumber" label="批次号" width="150" />
        <el-table-column prop="inspectionType" label="质检类型" width="120" />
        <el-table-column prop="inspectionDate" label="质检日期" width="150" />
        <el-table-column prop="inspector" label="质检员" width="120" />
        <el-table-column prop="status" label="质检状态" width="120">
          <template #default="scope">
            <el-tag :type="getStatusTagType(scope.row.status)">
              {{ getStatusText(scope.row.status) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="inspectionResult" label="质检结果" width="120">
          <template #default="scope">
            <el-tag :type="scope.row.inspectionResult ? 'success' : 'danger'">
              {{ scope.row.inspectionResult ? '合格' : '不合格' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="200" fixed="right">
          <template #default="scope">
            <el-button type="primary" size="small" @click="handleViewDetail(scope.row)">
              详情
            </el-button>
            <el-button type="success" size="small" @click="handleUpdateInspection(scope.row)" :disabled="scope.row.status >= 2">
              编辑
            </el-button>
            <el-button type="warning" size="small" @click="handleConfirmInspection(scope.row)" :disabled="scope.row.status >= 2">
              确认质检
            </el-button>
          </template>
        </el-table-column>
      </el-table>

      <!-- 分页 -->
      <div class="pagination-container">
        <el-pagination
          :current-page="currentPage"
          :page-sizes="[10, 20, 50, 100]"
          :page-size="pageSize"
          layout="total, sizes, prev, pager, next, jumper"
          :total="totalCount"
          @size-change="handleSizeChange"
          @current-change="handleCurrentChange"
        />
      </div>
    </el-card>

    <!-- 质检详情对话框 -->
    <el-dialog
      v-model="detailDialogVisible"
      title="质检详情"
      width="800px"
      :close-on-click-modal="false"
    >
      <div v-if="selectedInspection" class="inspection-detail">
        <el-descriptions :column="2" border>
          <el-descriptions-item label="产品ID">{{ selectedInspection.productId }}</el-descriptions-item>
          <el-descriptions-item label="产品名称">{{ selectedInspection.productName }}</el-descriptions-item>
          <el-descriptions-item label="溯源码">{{ selectedInspection.traceCode }}</el-descriptions-item>
          <el-descriptions-item label="批次号">{{ selectedInspection.batchNumber }}</el-descriptions-item>
          <el-descriptions-item label="质检类型">{{ selectedInspection.inspectionType }}</el-descriptions-item>
          <el-descriptions-item label="质检日期">{{ selectedInspection.inspectionDate }}</el-descriptions-item>
          <el-descriptions-item label="质检员">{{ selectedInspection.inspector }}</el-descriptions-item>
          <el-descriptions-item label="质检状态">
            <el-tag :type="getStatusTagType(selectedInspection.status)">
              {{ getStatusText(selectedInspection.status) }}
            </el-tag>
          </el-descriptions-item>
          <el-descriptions-item label="质检结果">
            <el-tag :type="selectedInspection.inspectionResult ? 'success' : 'danger'">
              {{ selectedInspection.inspectionResult ? '合格' : '不合格' }}
            </el-tag>
          </el-descriptions-item>
          <el-descriptions-item label="不合格原因" :span="2">{{ selectedInspection.unqualifiedReason || '-' }}</el-descriptions-item>
          <el-descriptions-item label="质检说明" :span="2">{{ selectedInspection.inspectionDescription || '-' }}</el-descriptions-item>
        </el-descriptions>

        <!-- 质检项目 -->
        <div class="inspection-items">
          <h3>质检项目</h3>
          <el-table :data="selectedInspection.inspectionItems" stripe style="width: 100%">
            <el-table-column prop="itemName" label="项目名称" width="150" />
            <el-table-column prop="standardValue" label="标准值" width="150" />
            <el-table-column prop="actualValue" label="实际值" width="150" />
            <el-table-column prop="unit" label="单位" width="80" />
            <el-table-column prop="isQualified" label="是否合格" width="120">
              <template #default="scope">
                <el-tag :type="scope.row.isQualified ? 'success' : 'danger'">
                  {{ scope.row.isQualified ? '合格' : '不合格' }}
                </el-tag>
              </template>
            </el-table-column>
          </el-table>
        </div>
      </div>
      <template #footer>
        <div class="dialog-footer">
          <el-button @click="detailDialogVisible = false">关闭</el-button>
        </div>
      </template>
    </el-dialog>

    <!-- 创建/编辑质检记录对话框 -->
    <el-dialog
      v-model="formDialogVisible"
      :title="isEdit ? '编辑质检记录' : '创建质检记录'"
      width="700px"
      :close-on-click-modal="false"
    >
      <el-form :model="formData" :rules="formRules" ref="formRef" label-width="120px">
        <el-form-item label="产品ID" prop="productId">
          <el-input v-model="formData.productId" placeholder="请输入产品ID" />
        </el-form-item>
        <el-form-item label="产品名称" prop="productName">
          <el-input v-model="formData.productName" placeholder="请输入产品名称" />
        </el-form-item>
        <el-form-item label="溯源码" prop="traceCode">
          <el-input v-model="formData.traceCode" placeholder="请输入溯源码" />
        </el-form-item>
        <el-form-item label="批次号" prop="batchNumber">
          <el-input v-model="formData.batchNumber" placeholder="请输入批次号" />
        </el-form-item>
        <el-form-item label="质检类型" prop="inspectionType">
          <el-select v-model="formData.inspectionType" placeholder="请选择质检类型">
            <el-option label="外观检查" value="外观检查" />
            <el-option label="理化指标" value="理化指标" />
            <el-option label="微生物检测" value="微生物检测" />
            <el-option label="重金属检测" value="重金属检测" />
          </el-select>
        </el-form-item>
        <el-form-item label="质检日期" prop="inspectionDate">
          <el-date-picker
            v-model="formData.inspectionDate"
            type="datetime"
            placeholder="选择质检日期"
            style="width: 100%"
          />
        </el-form-item>
        <el-form-item label="质检员" prop="inspector">
          <el-input v-model="formData.inspector" placeholder="请输入质检员姓名" />
        </el-form-item>
        <el-form-item label="质检说明">
          <el-input
            v-model="formData.inspectionDescription"
            type="textarea"
            :rows="3"
            placeholder="请输入质检说明"
          />
        </el-form-item>
      </el-form>
      <template #footer>
        <div class="dialog-footer">
          <el-button @click="formDialogVisible = false">取消</el-button>
          <el-button type="primary" @click="handleFormSubmit">
            {{ isEdit ? '保存' : '创建' }}
          </el-button>
        </div>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { Plus, DocumentCopy, Search } from '@element-plus/icons-vue'
import { ElMessage } from 'element-plus'

// 表格数据
const inspectionList = ref([])
const totalCount = ref(0)
const currentPage = ref(1)
const pageSize = ref(20)

// 搜索条件
const searchForm = reactive({
  productId: '',
  traceCode: '',
  status: '',
  inspectionResult: ''
})

// 表单数据
const formDialogVisible = ref(false)
const isEdit = ref(false)
const formRef = ref(null)
const formData = reactive({
  productId: '',
  productName: '',
  traceCode: '',
  batchNumber: '',
  inspectionType: '',
  inspectionDate: '',
  inspector: '',
  inspectionDescription: ''
})

const formRules = reactive({
  productId: [{ required: true, message: '请输入产品ID', trigger: 'blur' }],
  productName: [{ required: true, message: '请输入产品名称', trigger: 'blur' }],
  traceCode: [{ required: true, message: '请输入溯源码', trigger: 'blur' }],
  batchNumber: [{ required: true, message: '请输入批次号', trigger: 'blur' }],
  inspectionType: [{ required: true, message: '请选择质检类型', trigger: 'change' }],
  inspectionDate: [{ required: true, message: '请选择质检日期', trigger: 'change' }],
  inspector: [{ required: true, message: '请输入质检员姓名', trigger: 'blur' }]
})

// 详情数据
const detailDialogVisible = ref(false)
const selectedInspection = ref(null)

// 页面加载时获取数据
onMounted(() => {
  fetchInspectionList()
})

// 获取质检记录列表
const fetchInspectionList = () => {
  // 模拟API请求
  inspectionList.value = [
    {
      id: 1,
      productId: 'PROD001',
      productName: '宁德大黄鱼',
      traceCode: 'FJND202601100001',
      batchNumber: '2026011001',
      inspectionType: '外观检查',
      inspectionDate: '2026-01-10 09:30:00',
      inspector: '张三',
      status: 2,
      inspectionResult: true,
      inspectionDescription: '产品外观完好，符合质量标准'
    },
    {
      id: 2,
      productId: 'PROD002',
      productName: '宁德对虾',
      traceCode: 'FJND202601100002',
      batchNumber: '2026011002',
      inspectionType: '理化指标',
      inspectionDate: '2026-01-10 10:00:00',
      inspector: '李四',
      status: 2,
      inspectionResult: true,
      inspectionDescription: '各项理化指标均符合国家标准'
    },
    {
      id: 3,
      productId: 'PROD003',
      productName: '宁德海带',
      traceCode: 'FJND202601090001',
      batchNumber: '2026010901',
      inspectionType: '微生物检测',
      inspectionDate: '2026-01-09 14:30:00',
      inspector: '王五',
      status: 3,
      inspectionResult: false,
      unqualifiedReason: '微生物超标',
      inspectionDescription: '微生物检测结果不符合食品安全标准'
    },
    {
      id: 4,
      productId: 'PROD004',
      productName: '宁德紫菜',
      traceCode: 'FJND202601090002',
      batchNumber: '2026010902',
      inspectionType: '重金属检测',
      inspectionDate: '2026-01-09 15:00:00',
      inspector: '赵六',
      status: 2,
      inspectionResult: true,
      inspectionDescription: '重金属含量符合国家安全标准'
    },
    {
      id: 5,
      productId: 'PROD005',
      productName: '宁德鲍鱼',
      traceCode: 'FJND202601080001',
      batchNumber: '2026010801',
      inspectionType: '外观检查',
      inspectionDate: '2026-01-08 11:30:00',
      inspector: '孙七',
      status: 1,
      inspectionResult: null,
      inspectionDescription: '正在进行质检中'
    }
  ]
  totalCount.value = inspectionList.value.length
}

// 搜索
const handleSearch = () => {
  currentPage.value = 1
  fetchInspectionList()
}

// 重置搜索条件
const resetForm = () => {
  Object.assign(searchForm, {
    productId: '',
    traceCode: '',
    status: '',
    inspectionResult: ''
  })
  currentPage.value = 1
  fetchInspectionList()
}

// 分页
const handleSizeChange = (size) => {
  pageSize.value = size
  fetchInspectionList()
}

const handleCurrentChange = (current) => {
  currentPage.value = current
  fetchInspectionList()
}

// 状态标签类型
const getStatusTagType = (status) => {
  switch (status) {
    case 0: return 'info'
    case 1: return 'warning'
    case 2: return 'success'
    case 3: return 'danger'
    default: return 'info'
  }
}

// 状态文本
const getStatusText = (status) => {
  switch (status) {
    case 0: return '待质检'
    case 1: return '质检中'
    case 2: return '合格'
    case 3: return '不合格'
    default: return '未知状态'
  }
}

// 创建质检记录
const handleCreateInspection = () => {
  isEdit.value = false
  Object.assign(formData, {
    productId: '',
    productName: '',
    traceCode: '',
    batchNumber: '',
    inspectionType: '',
    inspectionDate: '',
    inspector: '',
    inspectionDescription: ''
  })
  formDialogVisible.value = true
}

// 编辑质检记录
const handleUpdateInspection = (row) => {
  isEdit.value = true
  Object.assign(formData, {
    ...row
  })
  formDialogVisible.value = true
}

// 提交表单
const handleFormSubmit = () => {
  if (!formRef.value) return
  
  formRef.value.validate((valid) => {
    if (valid) {
      ElMessage.success(`${isEdit.value ? '编辑' : '创建'}成功`)
      formDialogVisible.value = false
      fetchInspectionList()
    }
  })
}

// 查看质检详情
const handleViewDetail = (row) => {
  selectedInspection.value = {
    ...row,
    inspectionItems: [
      {
        itemName: '外观完整性',
        standardValue: '完好',
        actualValue: '完好',
        unit: '',
        isQualified: true
      },
      {
        itemName: '色泽',
        standardValue: '正常',
        actualValue: '正常',
        unit: '',
        isQualified: true
      },
      {
        itemName: '气味',
        standardValue: '无异味',
        actualValue: '无异味',
        unit: '',
        isQualified: true
      },
      {
        itemName: '重量',
        standardValue: '≥500g',
        actualValue: '550g',
        unit: 'g',
        isQualified: true
      }
    ]
  }
  detailDialogVisible.value = true
}

// 批量质检
const handleBulkInspection = () => {
  ElMessage.success('批量质检功能开发中')
}

// 确认质检
const handleConfirmInspection = (row) => {
  ElMessage.success('质检结果已确认')
  // 实际应用中应调用确认质检接口
}
</script>

<style scoped>
.quality-inspection-container {
  padding: 20px;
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
  margin-bottom: 20px;
  padding: 20px;
  background-color: #f5f7fa;
  border-radius: 4px;
}

.search-buttons {
  display: flex;
  gap: 10px;
}

.pagination-container {
  display: flex;
  justify-content: flex-end;
  margin-top: 20px;
}

.inspection-detail {
  padding: 10px 0;
}

.inspection-items {
  margin-top: 20px;
}

.inspection-items h3 {
  margin-bottom: 10px;
  font-size: 16px;
}
</style>
