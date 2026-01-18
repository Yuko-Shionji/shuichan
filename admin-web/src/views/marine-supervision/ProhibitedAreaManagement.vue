<template>
  <div class="prohibited-area-management-container">
    <div class="el-card">
      <div class="el-card__header">
        <h3>禁养区管控</h3>
      </div>
      <div class="el-card__body">
        <!-- 搜索和筛选区 -->
        <div class="search-filter">
          <el-input
            v-model="searchKeyword"
            placeholder="搜索禁养区名称或描述"
            clearable
            style="width: 300px; margin-right: 20px"
          >
            <template #prepend>
              <el-icon><Search /></el-icon>
            </template>
          </el-input>
          <el-select
            v-model="areaType"
            placeholder="选择禁养区类型"
            style="width: 200px; margin-right: 20px"
            clearable
          >
            <el-option label="自然保护区" value="1" />
            <el-option label="水源保护区" value="2" />
            <el-option label="航道" value="3" />
            <el-option label="军事禁区" value="4" />
            <el-option label="其他" value="5" />
          </el-select>
          <el-select
            v-model="areaStatus"
            placeholder="选择禁养区状态"
            style="width: 200px; margin-right: 20px"
            clearable
          >
            <el-option label="有效" value="1" />
            <el-option label="无效" value="0" />
          </el-select>
          <el-button type="primary" @click="handleSearch">
            <el-icon><Search /></el-icon> 搜索
          </el-button>
          <el-button type="success" @click="showAddDialog">
            <el-icon><Plus /></el-icon> 添加禁养区
          </el-button>
          <el-button type="warning" @click="showMapView">
            <el-icon><Map /></el-icon> 地图视图
          </el-button>
        </div>

        <!-- 禁养区统计 -->
        <div class="status-statistics">
          <el-row :gutter="20">
            <el-col :xs="24" :sm="12" :md="6">
              <el-statistic title="总禁养区数" :value="statistics.totalCount" :precision="0">
                <template #prefix>
                  <el-icon><Location /></el-icon>
                </template>
              </el-statistic>
            </el-col>
            <el-col :xs="24" :sm="12" :md="6">
              <el-statistic title="有效禁养区" :value="statistics.validCount" :precision="0">
                <template #prefix>
                  <el-icon><CircleCheck /></el-icon>
                </template>
              </el-statistic>
            </el-col>
            <el-col :xs="24" :sm="12" :md="6">
              <el-statistic title="无效禁养区" :value="statistics.invalidCount" :precision="0">
                <template #prefix>
                  <el-icon><CircleClose /></el-icon>
                </template>
              </el-statistic>
            </el-col>
            <el-col :xs="24" :sm="12" :md="6">
              <el-statistic title="总面积" :value="statistics.totalArea" :precision="2">
                <template #prefix>
                  <el-icon><Box /></el-icon>
                </template>
                <template #suffix>平方米</template>
              </el-statistic>
            </el-col>
          </el-row>
        </div>

        <!-- 禁养区列表 -->
        <div class="prohibited-areas-list-section">
          <h4>禁养区列表</h4>
          <el-table :data="filteredAreas" stripe style="width: 100%">
            <el-table-column prop="areaName" label="禁养区名称" min-width="150" />
            <el-table-column prop="areaType" label="禁养区类型" width="120">
              <template #default="scope">
                {{ getAreaTypeName(scope.row.areaType) }}
              </template>
            </el-table-column>
            <el-table-column prop="area" label="面积" width="120">
              <template #default="scope">
                {{ scope.row.area ? scope.row.area.toFixed(2) : '0.00' }} 平方米
              </template>
            </el-table-column>
            <el-table-column prop="status" label="状态" width="100">
              <template #default="scope">
                <el-tag
                  :type="scope.row.status === 1 ? 'success' : 'danger'"
                >
                  {{ scope.row.status === 1 ? '有效' : '无效' }}
                </el-tag>
              </template>
            </el-table-column>
            <el-table-column prop="administrativeDivision" label="行政区划" width="150" />
            <el-table-column prop="regulatoryUnit" label="监管单位" width="150" />
            <el-table-column prop="startTime" label="禁养开始时间" width="180" />
            <el-table-column prop="endTime" label="禁养结束时间" width="180" />
            <el-table-column prop="contactPerson" label="联系人" width="120" />
            <el-table-column prop="contactPhone" label="联系电话" width="120" />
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

    <!-- 禁养区详情对话框 -->
    <el-dialog
      v-model="detailDialogVisible"
      title="禁养区详情"
      width="700px"
    >
      <el-form :model="currentArea" label-width="120px">
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="禁养区名称">
              {{ currentArea.areaName }}
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="禁养区类型">
              {{ getAreaTypeName(currentArea.areaType) }}
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="面积">
              {{ currentArea.area ? currentArea.area.toFixed(2) : '0.00' }} 平方米
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="状态">
              <el-tag
                :type="currentArea.status === 1 ? 'success' : 'danger'"
              >
                {{ currentArea.status === 1 ? '有效' : '无效' }}
              </el-tag>
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="禁养开始时间">
              {{ currentArea.startTime }}
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="禁养结束时间">
              {{ currentArea.endTime }}
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="行政区划">
              {{ currentArea.administrativeDivision }}
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="监管单位">
              {{ currentArea.regulatoryUnit }}
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="联系人">
              {{ currentArea.contactPerson }}
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="联系电话">
              {{ currentArea.contactPhone }}
            </el-form-item>
          </el-col>
        </el-row>
        <el-form-item label="禁养区描述">
          {{ currentArea.description }}
        </el-form-item>
        <el-form-item label="边界坐标">
          <el-input type="textarea" :rows="3" :value="currentArea.boundaryCoordinates" readonly />
        </el-form-item>
        <el-form-item label="备注信息">
          {{ currentArea.remark }}
        </el-form-item>
      </el-form>
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="detailDialogVisible = false">关闭</el-button>
        </span>
      </template>
    </el-dialog>

    <!-- 添加/编辑禁养区对话框 -->
    <el-dialog
      v-model="addEditDialogVisible"
      :title="isEdit ? '编辑禁养区' : '添加禁养区'"
      width="800px"
    >
      <el-form ref="areaForm" :model="formData" :rules="rules" label-width="120px">
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="禁养区名称" prop="areaName">
              <el-input v-model="formData.areaName" placeholder="请输入禁养区名称" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="禁养区类型" prop="areaType">
              <el-select v-model="formData.areaType" placeholder="请选择禁养区类型">
                <el-option label="自然保护区" value="1" />
                <el-option label="水源保护区" value="2" />
                <el-option label="航道" value="3" />
                <el-option label="军事禁区" value="4" />
                <el-option label="其他" value="5" />
              </el-select>
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="行政区划" prop="administrativeDivision">
              <el-input v-model="formData.administrativeDivision" placeholder="请输入行政区划" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="监管单位" prop="regulatoryUnit">
              <el-input v-model="formData.regulatoryUnit" placeholder="请输入监管单位" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="禁养开始时间" prop="startTime">
              <el-date-picker
                v-model="formData.startTime"
                type="datetime"
                placeholder="请选择禁养开始时间"
                style="width: 100%"
              />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="禁养结束时间" prop="endTime">
              <el-date-picker
                v-model="formData.endTime"
                type="datetime"
                placeholder="请选择禁养结束时间"
                style="width: 100%"
              />
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="联系人" prop="contactPerson">
              <el-input v-model="formData.contactPerson" placeholder="请输入联系人" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="联系电话" prop="contactPhone">
              <el-input v-model="formData.contactPhone" placeholder="请输入联系电话" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-form-item label="禁养区描述" prop="description">
          <el-input v-model="formData.description" type="textarea" :rows="3" placeholder="请输入禁养区描述" />
        </el-form-item>
        <el-form-item label="边界坐标" prop="boundaryCoordinates">
          <el-input v-model="formData.boundaryCoordinates" type="textarea" :rows="4" placeholder="请输入边界坐标JSON，格式：[{\"longitude\":119.812744,\"latitude\":26.696282},...]" />
          <div class="el-form-item__help">
            坐标格式示例：[{"longitude":119.812744,"latitude":26.696282},{"longitude":119.814586,"latitude":26.695988},...]
          </div>
        </el-form-item>
        <el-form-item label="禁养区状态" prop="status">
          <el-select v-model="formData.status" placeholder="请选择禁养区状态">
            <el-option label="有效" value="1" />
            <el-option label="无效" value="0" />
          </el-select>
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

    <!-- 地图视图对话框 -->
    <el-dialog
      v-model="mapDialogVisible"
      title="禁养区地图视图"
      width="1000px"
      fullscreen
    >
      <div class="map-container">
        <!-- 这里可以集成地图组件，如高德地图或百度地图 -->
        <div class="map-placeholder">
          <h3>地图组件占位</h3>
          <p>这里将集成地图组件，用于展示禁养区电子围栏和检查位置是否在禁养区内</p>
          <div class="map-controls">
            <el-button type="primary" @click="checkPosition">
              <el-icon><Location /></el-icon> 检查位置
            </el-button>
            <el-input
              v-model="checkLongitude"
              placeholder="经度"
              style="width: 150px; margin: 0 10px"
            />
            <el-input
              v-model="checkLatitude"
              placeholder="纬度"
              style="width: 150px; margin: 0 10px"
            />
          </div>
        </div>
      </div>
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="mapDialogVisible = false">关闭</el-button>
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
const areaType = ref('')
const areaStatus = ref('')

// 禁养区列表数据
const prohibitedAreas = ref([])
const statistics = ref({
  totalCount: 0,
  validCount: 0,
  invalidCount: 0,
  totalArea: 0
})

// 对话框控制
const detailDialogVisible = ref(false)
const addEditDialogVisible = ref(false)
const mapDialogVisible = ref(false)
const isEdit = ref(false)

// 表单数据
const formData = ref({
  areaName: '',
  areaType: '',
  description: '',
  boundaryCoordinates: '',
  area: 0,
  startTime: '',
  endTime: '',
  status: '1',
  administrativeDivision: '',
  regulatoryUnit: '',
  contactPerson: '',
  contactPhone: '',
  remark: ''
})

// 表单验证规则
const rules = {
  areaName: [
    { required: true, message: '请输入禁养区名称', trigger: 'blur' }
  ],
  areaType: [
    { required: true, message: '请选择禁养区类型', trigger: 'change' }
  ],
  boundaryCoordinates: [
    { required: true, message: '请输入边界坐标', trigger: 'blur' }
  ],
  status: [
    { required: true, message: '请选择禁养区状态', trigger: 'change' }
  ]
}

// 当前查看的禁养区
const currentArea = ref({})

// 位置检查
const checkLongitude = ref('119.812744')
const checkLatitude = ref('26.696282')

// 过滤后的禁养区列表
const filteredAreas = computed(() => {
  return prohibitedAreas.value.filter(area => {
    const matchesKeyword = area.areaName.toLowerCase().includes(searchKeyword.value.toLowerCase()) ||
                         (area.description && area.description.toLowerCase().includes(searchKeyword.value.toLowerCase()))
    const matchesType = areaType.value ? area.areaType === parseInt(areaType.value) : true
    const matchesStatus = areaStatus.value ? area.status === parseInt(areaStatus.value) : true
    return matchesKeyword && matchesType && matchesStatus
  })
})

// 获取禁养区类型名称
const getAreaTypeName = (type) => {
  const typeMap = {
    1: '自然保护区',
    2: '水源保护区',
    3: '航道',
    4: '军事禁区',
    5: '其他'
  }
  return typeMap[type] || '未知类型'
}

// 搜索
const handleSearch = () => {
  console.log('搜索条件：', searchKeyword.value, areaType.value, areaStatus.value)
}

// 显示添加对话框
const showAddDialog = () => {
  isEdit.value = false
  // 重置表单
  formData.value = {
    areaName: '',
    areaType: '',
    description: '',
    boundaryCoordinates: '',
    area: 0,
    startTime: '',
    endTime: '',
    status: '1',
    administrativeDivision: '',
    regulatoryUnit: '',
    contactPerson: '',
    contactPhone: '',
    remark: ''
  }
  addEditDialogVisible.value = true
}

// 查看禁养区详情
const handleViewDetails = (area) => {
  currentArea.value = { ...area }
  detailDialogVisible.value = true
}

// 编辑禁养区
const handleEdit = (area) => {
  isEdit.value = true
  formData.value = { ...area }
  addEditDialogVisible.value = true
}

// 删除禁养区
const handleDelete = (area) => {
  ElMessageBox.confirm('确定要删除该禁养区吗？', '删除确认', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(async () => {
    try {
      const response = await request.delete(`/api/marine-supervision/prohibited-area/delete/${area.id}`)
      if (response.success) {
        ElMessage.success('删除成功')
        loadProhibitedAreas()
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
  const areaForm = ref(null)
  areaForm.value.validate(async (valid) => {
    if (valid) {
      try {
        let response
        if (isEdit.value) {
          // 更新禁养区
          response = await request.put('/marine-supervision/prohibited-area/update', formData.value)
        } else {
          // 添加禁养区
          response = await request.post('/marine-supervision/prohibited-area/add', formData.value)
        }
        if (response.success) {
          ElMessage.success(isEdit.value ? '更新成功' : '添加成功')
          addEditDialogVisible.value = false
          loadProhibitedAreas()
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

// 显示地图视图
const showMapView = () => {
  mapDialogVisible.value = true
}

// 检查位置是否在禁养区内
const checkPosition = async () => {
  if (!checkLongitude.value || !checkLatitude.value) {
    ElMessage.warning('请输入完整的经纬度坐标')
    return
  }

  try {
    const response = await request.get('/marine-supervision/prohibited-area/check-location', {
      params: {
        longitude: checkLongitude.value,
        latitude: checkLatitude.value
      }
    })

    if (response.success) {
      const result = response.data
      if (result.inProhibitedArea) {
        const area = result.prohibitedArea
        ElMessage.warning(`该位置位于禁养区内：${area.areaName}（${getAreaTypeName(area.areaType)}）`)
      } else {
        ElMessage.success('该位置不在禁养区内')
      }
    } else {
      ElMessage.error(response.message || '位置检查失败')
    }
  } catch (error) {
    ElMessage.error('位置检查失败：' + error.message)
  }
}

// 加载禁养区列表
const loadProhibitedAreas = async () => {
  try {
    const response = await request.get('/marine-supervision/prohibited-area/list')
    if (response.success) {
      prohibitedAreas.value = response.data
    } else {
      ElMessage.error(response.message || '获取禁养区列表失败')
    }
  } catch (error) {
    ElMessage.error('获取禁养区列表失败：' + error.message)
  }
}

// 加载统计数据
const loadStatistics = async () => {
  try {
    const response = await request.get('/marine-supervision/prohibited-area/statistics/type')
    if (response.success) {
      const stats = response.data
      statistics.value.totalCount = stats.totalCount
      statistics.value.totalArea = stats.totalArea
      
      // 计算有效和无效禁养区数量
      const validAreas = prohibitedAreas.value.filter(area => area.status === 1)
      const invalidAreas = prohibitedAreas.value.filter(area => area.status === 0)
      statistics.value.validCount = validAreas.length
      statistics.value.invalidCount = invalidAreas.length
    } else {
      ElMessage.error(response.message || '获取统计数据失败')
    }
  } catch (error) {
    ElMessage.error('获取统计数据失败：' + error.message)
  }
}

// 页面加载时获取数据
onMounted(() => {
  loadProhibitedAreas()
})
</script>

<style scoped>
.prohibited-area-management-container {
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

.prohibited-areas-list-section {
  margin-top: 20px;
}

.map-container {
  width: 100%;
  height: 600px;
  position: relative;
}

.map-placeholder {
  width: 100%;
  height: 100%;
  display: flex;
  flex-direction: column;
  justify-content: center;
  align-items: center;
  background-color: #f5f7fa;
  border: 1px dashed #dcdfe6;
}

.map-controls {
  margin-top: 20px;
}
</style>