<template>
  <div class="facility-management-container">
    <div class="el-card">
      <div class="el-card__header">
        <h3>养殖设施管理</h3>
      </div>
      <div class="el-card__body">
        <!-- 搜索和筛选区 -->
        <div class="search-filter">
          <el-input
            v-model="searchKeyword"
            placeholder="搜索设施名称或编号"
            clearable
            style="width: 300px; margin-right: 20px"
          >
            <template #prepend>
              <el-icon><Search /></el-icon>
            </template>
          </el-input>
          <el-select
            v-model="facilityType"
            placeholder="选择设施类型"
            style="width: 200px; margin-right: 20px"
            clearable
          >
            <el-option label="网箱" value="1" />
            <el-option label="养殖池" value="2" />
            <el-option label="增氧机" value="3" />
            <el-option label="投喂机" value="4" />
            <el-option label="其他" value="5" />
          </el-select>
          <el-select
            v-model="facilityStatus"
            placeholder="选择设施状态"
            style="width: 200px; margin-right: 20px"
            clearable
          >
            <el-option label="正常使用" value="1" />
            <el-option label="维护中" value="2" />
            <el-option label="故障" value="3" />
            <el-option label="停用" value="0" />
          </el-select>
          <el-button type="primary" @click="handleSearch">
            <el-icon><Search /></el-icon> 搜索
          </el-button>
          <el-button type="success" @click="showAddDialog">
            <el-icon><Plus /></el-icon> 添加设施
          </el-button>
          <el-button type="warning" @click="showMaintenanceList">
            <el-icon><Tools /></el-icon> 待维修设施
          </el-button>
        </div>

        <!-- 设施状态统计 -->
        <div class="status-statistics">
          <el-row :gutter="20">
            <el-col :xs="24" :sm="12" :md="6">
              <el-statistic title="总设施数" :value="statistics.totalCount" :precision="0">
                <template #prefix>
                  <el-icon><Box /></el-icon>
                </template>
              </el-statistic>
            </el-col>
            <el-col :xs="24" :sm="12" :md="6">
              <el-statistic title="正常使用" :value="statistics.normalCount" :precision="0">
                <template #prefix>
                  <el-icon><CircleCheck /></el-icon>
                </template>
              </el-statistic>
            </el-col>
            <el-col :xs="24" :sm="12" :md="6">
              <el-statistic title="维护中" :value="statistics.maintenanceCount" :precision="0">
                <template #prefix>
                  <el-icon><Wrench /></el-icon>
                </template>
              </el-statistic>
            </el-col>
            <el-col :xs="24" :sm="12" :md="6">
              <el-statistic title="故障" :value="statistics.faultCount" :precision="0">
                <template #prefix>
                  <el-icon><CircleClose /></el-icon>
                </template>
              </el-statistic>
            </el-col>
          </el-row>
        </div>

        <!-- 设施列表 -->
        <div class="facilities-list-section">
          <h4>设施列表</h4>
          <el-table :data="filteredFacilities" stripe style="width: 100%">
            <el-table-column prop="facilityName" label="设施名称" min-width="150" />
            <el-table-column prop="facilityCode" label="设施编号" width="150" />
            <el-table-column prop="facilityType" label="设施类型" width="120">
              <template #default="scope">
                {{ getFacilityTypeName(scope.row.facilityType) }}
              </template>
            </el-table-column>
            <el-table-column prop="status" label="设施状态" width="120">
              <template #default="scope">
                <el-tag
                  :type="getStatusType(scope.row.status)"
                >
                  {{ getStatusName(scope.row.status) }}
                </el-tag>
              </template>
            </el-table-column>
            <el-table-column prop="safetyFactor" label="安全系数" width="120">
              <template #default="scope">
                <el-progress
                  type="circle"
                  :percentage="scope.row.safetyFactor"
                  :color="getSafetyColor(scope.row.safetyFactor)"
                  :width="60"
                >
                  <span>{{ scope.row.safetyFactor }}</span>
                </el-progress>
              </template>
            </el-table-column>
            <el-table-column prop="damageDegree" label="破损程度" width="120">
              <template #default="scope">
                <el-progress
                  :percentage="scope.row.damageDegree"
                  :color="getDamageColor(scope.row.damageDegree)"
                  :width="100"
                />
              </template>
            </el-table-column>
            <el-table-column prop="corrosionDegree" label="腐蚀程度" width="120">
              <template #default="scope">
                <el-progress
                  :percentage="scope.row.corrosionDegree"
                  :color="getCorrosionColor(scope.row.corrosionDegree)"
                  :width="100"
                />
              </template>
            </el-table-column>
            <el-table-column prop="nextInspectionTime" label="下次检修时间" width="180" :formatter="formatDate" />
            <el-table-column prop="maintenancePerson" label="维保负责人" width="120" />
            <el-table-column label="操作" width="200" fixed="right">
              <template #default="scope">
                <el-button size="small" type="primary" @click="handleViewDetails(scope.row)">
                  <el-icon><View /></el-icon> 详情
                </el-button>
                <el-button size="small" @click="handleEdit(scope.row)">
                  <el-icon><Edit /></el-icon> 编辑
                </el-button>
                <el-button size="small" type="danger" @click="handleDelete(scope.row)">
                  <el-icon><Delete /></el-icon> 删除
                </el-button>
              </template>
            </el-table-column>
          </el-table>
        </div>
      </div>
    </div>

    <!-- 设施详情对话框 -->
    <el-dialog
      v-model="detailDialogVisible"
      title="设施详情"
      width="700px"
    >
      <el-form :model="currentFacility" label-width="120px">
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="设施名称">
              {{ currentFacility.facilityName }}
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="设施编号">
              {{ currentFacility.facilityCode }}
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="设施类型">
              {{ getFacilityTypeName(currentFacility.facilityType) }}
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="设施状态">
              <el-tag
                :type="getStatusType(currentFacility.status)"
              >
                {{ getStatusName(currentFacility.status) }}
              </el-tag>
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="安全系数">
              <el-progress
                type="circle"
                :percentage="currentFacility.safetyFactor"
                :color="getSafetyColor(currentFacility.safetyFactor)"
                :width="80"
              >
                <span>{{ currentFacility.safetyFactor }}</span>
              </el-progress>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="破损程度">
              <el-progress
                :percentage="currentFacility.damageDegree"
                :color="getDamageColor(currentFacility.damageDegree)"
                :width="120"
              />
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="腐蚀程度">
              <el-progress
                :percentage="currentFacility.corrosionDegree"
                :color="getCorrosionColor(currentFacility.corrosionDegree)"
                :width="120"
              />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="所属区域">
              {{ currentFacility.areaId }}
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="经度">
              {{ currentFacility.longitude }}
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="纬度">
              {{ currentFacility.latitude }}
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="上次检修时间">
              {{ formatDate(currentFacility.lastInspectionTime) }}
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="下次检修时间">
              {{ formatDate(currentFacility.nextInspectionTime) }}
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="维保负责人">
              {{ currentFacility.maintenancePerson }}
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="联系电话">
              {{ currentFacility.contactPhone }}
            </el-form-item>
          </el-col>
        </el-row>
        <el-form-item label="检修计划">
          {{ currentFacility.inspectionPlan }}
        </el-form-item>
        <el-form-item label="备注信息">
          {{ currentFacility.remark }}
        </el-form-item>
      </el-form>
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="detailDialogVisible = false">关闭</el-button>
        </span>
      </template>
    </el-dialog>

    <!-- 添加/编辑设施对话框 -->
    <el-dialog
      v-model="addEditDialogVisible"
      :title="isEdit ? '编辑设施' : '添加设施'"
      width="700px"
    >
      <el-form ref="facilityForm" :model="formData" :rules="rules" label-width="120px">
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="设施名称" prop="facilityName">
              <el-input v-model="formData.facilityName" placeholder="请输入设施名称" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="设施编号" prop="facilityCode">
              <el-input v-model="formData.facilityCode" placeholder="请输入设施编号" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="设施类型" prop="facilityType">
              <el-select v-model="formData.facilityType" placeholder="请选择设施类型">
                <el-option label="网箱" value="1" />
                <el-option label="养殖池" value="2" />
                <el-option label="增氧机" value="3" />
                <el-option label="投喂机" value="4" />
                <el-option label="其他" value="5" />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="设施状态" prop="status">
              <el-select v-model="formData.status" placeholder="请选择设施状态">
                <el-option label="正常使用" value="1" />
                <el-option label="维护中" value="2" />
                <el-option label="故障" value="3" />
                <el-option label="停用" value="0" />
              </el-select>
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="所属区域ID" prop="areaId">
              <el-input-number v-model="formData.areaId" :min="1" placeholder="请输入区域ID" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="安全系数" prop="safetyFactor">
              <el-input-number v-model="formData.safetyFactor" :min="0" :max="100" placeholder="请输入安全系数" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="经度" prop="longitude">
              <el-input-number v-model="formData.longitude" :precision="6" placeholder="请输入经度" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="纬度" prop="latitude">
              <el-input-number v-model="formData.latitude" :precision="6" placeholder="请输入纬度" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="破损程度" prop="damageDegree">
              <el-slider v-model="formData.damageDegree" :min="0" :max="100" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="腐蚀程度" prop="corrosionDegree">
              <el-slider v-model="formData.corrosionDegree" :min="0" :max="100" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="维保负责人" prop="maintenancePerson">
              <el-input v-model="formData.maintenancePerson" placeholder="请输入维保负责人" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="联系电话" prop="contactPhone">
              <el-input v-model="formData.contactPhone" placeholder="请输入联系电话" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-form-item label="检修计划" prop="inspectionPlan">
          <el-input v-model="formData.inspectionPlan" type="textarea" :rows="3" placeholder="请输入检修计划" />
        </el-form-item>
        <el-form-item label="备注信息" prop="remark">
          <el-input v-model="formData.remark" type="textarea" :rows="3" placeholder="请输入备注信息" />
        </el-form-item>
      </el-form>
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="addEditDialogVisible = false">取消</el-button>
          <el-button type="primary" @click="handleSubmit">提交</el-button>
        </span>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { request } from '@/utils/request'
import { ElMessage, ElMessageBox } from 'element-plus'

// 搜索和筛选条件
const searchKeyword = ref('')
const facilityType = ref('')
const facilityStatus = ref('')

// 设施列表数据
const facilitiesList = ref([])
const statistics = ref({
  totalCount: 0,
  normalCount: 0,
  maintenanceCount: 0,
  faultCount: 0,
  disabledCount: 0,
  safetyAlertCount: 0,
  needMaintenanceCount: 0
})

// 对话框控制
const detailDialogVisible = ref(false)
const addEditDialogVisible = ref(false)
const isEdit = ref(false)

// 表单数据
const formData = ref({
  facilityName: '',
  facilityCode: '',
  facilityType: '',
  areaId: '',
  longitude: '',
  latitude: '',
  status: '1',
  safetyFactor: 100,
  damageDegree: 0,
  corrosionDegree: 0,
  maintenancePerson: '',
  contactPhone: '',
  inspectionPlan: '',
  remark: ''
})

// 表单验证规则
const rules = {
  facilityName: [
    { required: true, message: '请输入设施名称', trigger: 'blur' }
  ],
  facilityCode: [
    { required: true, message: '请输入设施编号', trigger: 'blur' }
  ],
  facilityType: [
    { required: true, message: '请选择设施类型', trigger: 'change' }
  ],
  areaId: [
    { required: true, message: '请输入所属区域ID', trigger: 'blur' }
  ],
  status: [
    { required: true, message: '请选择设施状态', trigger: 'change' }
  ]
}

// 当前查看的设施
const currentFacility = ref({})

// 过滤后的设施列表
const filteredFacilities = computed(() => {
  return facilitiesList.value.filter(facility => {
    const matchesKeyword = facility.facilityName.toLowerCase().includes(searchKeyword.value.toLowerCase()) ||
                         facility.facilityCode.toLowerCase().includes(searchKeyword.value.toLowerCase())
    const matchesType = facilityType.value ? facility.facilityType === parseInt(facilityType.value) : true
    const matchesStatus = facilityStatus.value ? facility.status === parseInt(facilityStatus.value) : true
    return matchesKeyword && matchesType && matchesStatus
  })
})

// 获取设施类型名称
const getFacilityTypeName = (type) => {
  const typeMap = {
    1: '网箱',
    2: '养殖池',
    3: '增氧机',
    4: '投喂机',
    5: '其他'
  }
  return typeMap[type] || '未知类型'
}

// 获取设施状态名称
const getStatusName = (status) => {
  const statusMap = {
    0: '停用',
    1: '正常使用',
    2: '维护中',
    3: '故障'
  }
  return statusMap[status] || '未知状态'
}

// 获取状态类型
const getStatusType = (status) => {
  const typeMap = {
    0: 'info',
    1: 'success',
    2: 'warning',
    3: 'danger'
  }
  return typeMap[status] || 'info'
}

// 获取安全系数颜色
const getSafetyColor = (value) => {
  if (value >= 80) return '#67C23A'
  if (value >= 50) return '#E6A23C'
  return '#F56C6C'
}

// 获取破损程度颜色
const getDamageColor = (value) => {
  if (value <= 20) return '#67C23A'
  if (value <= 50) return '#E6A23C'
  return '#F56C6C'
}

// 获取腐蚀程度颜色
const getCorrosionColor = (value) => {
  if (value <= 20) return '#67C23A'
  if (value <= 50) return '#E6A23C'
  return '#F56C6C'
}

// 格式化日期
const formatDate = (date) => {
  if (!date) return ''
  return new Date(date).toLocaleString('zh-CN')
}

// 搜索
const handleSearch = () => {
  console.log('搜索条件：', searchKeyword.value, facilityType.value, facilityStatus.value)
}

// 显示添加对话框
const showAddDialog = () => {
  isEdit.value = false
  // 重置表单
  formData.value = {
    facilityName: '',
    facilityCode: '',
    facilityType: '',
    areaId: '',
    longitude: '',
    latitude: '',
    status: '1',
    safetyFactor: 100,
    damageDegree: 0,
    corrosionDegree: 0,
    maintenancePerson: '',
    contactPhone: '',
    inspectionPlan: '',
    remark: ''
  }
  addEditDialogVisible.value = true
}

// 查看设施详情
const handleViewDetails = (facility) => {
  currentFacility.value = { ...facility }
  detailDialogVisible.value = true
}

// 编辑设施
const handleEdit = (facility) => {
  isEdit.value = true
  formData.value = { ...facility }
  addEditDialogVisible.value = true
}

// 删除设施
const handleDelete = (facility) => {
  ElMessageBox.confirm('确定要删除该设施吗？', '删除确认', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(async () => {
    try {
      const response = await request.delete(`/api/marine-supervision/facility/delete/${facility.id}`)
      if (response.success) {
        ElMessage.success('删除成功')
        loadFacilitiesList()
        loadStatistics()
      } else {
        ElMessage.error(response.message || '删除失败')
      }
    } catch (error) {
      ElMessage.error('删除失败：' + error.message)
    }
  }).catch(() => {
    ElMessage.info('已取消删除')
  })
}

// 提交表单
const handleSubmit = () => {
  const facilityForm = ref(null)
  facilityForm.value.validate(async (valid) => {
    if (valid) {
      try {
        let response
        if (isEdit.value) {
          // 更新设施
          response = await request.put('/marine-supervision/facility/update', formData.value)
        } else {
          // 添加设施
          response = await request.post('/marine-supervision/facility/add', formData.value)
        }
        if (response.success) {
          ElMessage.success(isEdit.value ? '更新成功' : '添加成功')
          addEditDialogVisible.value = false
          loadFacilitiesList()
          loadStatistics()
        } else {
          ElMessage.error(response.message || (isEdit.value ? '更新失败' : '添加失败'))
        }
      } catch (error) {
        ElMessage.error((isEdit.value ? '更新失败' : '添加失败') + '：' + error.message)
      }
    }
  })
}

// 显示待维修设施列表
const showMaintenanceList = async () => {
  try {
    const response = await request.get('/marine-supervision/facility/maintenance/list')
    if (response.success) {
      facilitiesList.value = response.data
      ElMessage.success('已筛选出待维修设施')
    } else {
      ElMessage.error(response.message || '获取待维修设施列表失败')
    }
  } catch (error) {
    ElMessage.error('获取待维修设施列表失败：' + error.message)
  }
}

// 加载设施列表
const loadFacilitiesList = async () => {
  try {
    const response = await request.get('/marine-supervision/facility/list')
    if (response.success) {
      facilitiesList.value = response.data
    } else {
      ElMessage.error(response.message || '获取设施列表失败')
    }
  } catch (error) {
    ElMessage.error('获取设施列表失败：' + error.message)
  }
}

// 加载统计数据
const loadStatistics = async () => {
  try {
    const response = await request.get('/marine-supervision/facility/statistics')
    if (response.success) {
      statistics.value = response.data
    } else {
      ElMessage.error(response.message || '获取统计数据失败')
    }
  } catch (error) {
    ElMessage.error('获取统计数据失败：' + error.message)
  }
}

// 页面加载时获取数据
onMounted(() => {
  loadFacilitiesList()
  loadStatistics()
})
</script>

<style scoped>
.facility-management-container {
  padding: 20px;
}

.search-filter {
  margin-bottom: 20px;
}

.status-statistics {
  margin-bottom: 20px;
  padding: 10px;
  background-color: #f5f7fa;
  border-radius: 4px;
}

.facilities-list-section {
  margin-top: 20px;
}

.course-card {
  height: 200px;
  display: flex;
  flex-direction: column;
  justify-content: space-between;
}

.course-info {
  margin-bottom: 10px;
}

.course-actions {
  text-align: right;
}
</style>