<template>
  <div class="financial-insurance-container">
    <div class="el-card">
      <div class="el-card__header">
        <h3>金融保险服务</h3>
      </div>
      <div class="el-card__body">
        <!-- 搜索和筛选区 -->
        <div class="search-filter">
          <el-input
            v-model="searchKeyword"
            placeholder="搜索金融保险服务"
            clearable
            style="width: 300px; margin-right: 20px"
          >
            <template #prepend>
              <el-icon><Search /></el-icon>
            </template>
          </el-input>
          <el-select
            v-model="serviceType"
            placeholder="选择服务类型"
            style="width: 200px; margin-right: 20px"
            clearable
          >
            <el-option label="养殖贷款" value="loan" />
            <el-option label="水产保险" value="insurance" />
            <el-option label="政府补贴" value="subsidy" />
            <el-option label="担保服务" value="guarantee" />
          </el-select>
          <el-button type="primary" @click="handleSearch">
            <el-icon><Search /></el-icon> 搜索
          </el-button>
        </div>

        <!-- 热门服务区 -->
        <div class="hot-services-section">
          <h4>热门金融保险服务</h4>
          <el-row :gutter="20">
            <el-col :xs="24" :sm="12" :md="8" :lg="6" v-for="service in hotServices" :key="service.id">
              <el-card class="service-card" shadow="hover">
                <template #header>
                  <div class="card-header">
                    <span>{{ service.serviceName }}</span>
                    <el-tag size="small" type="primary">{{ service.serviceType }}</el-tag>
                  </div>
                </template>
                <div class="service-info">
                  <p>机构: {{ service.serviceInstitution }}</p>
                  <p v-if="service.rate">利率/费率: {{ service.rate }}%</p>
                  <p v-if="service.maxAmount">最高额度: {{ service.maxAmount }}元</p>
                </div>
                <div class="service-actions">
                  <el-button size="small" type="primary" @click="handleApply(service)">
                    <el-icon><DocumentAdd /></el-icon> 一键申请
                  </el-button>
                  <el-button size="small" @click="handleViewDetails(service)">
                    <el-icon><View /></el-icon> 查看详情
                  </el-button>
                </div>
              </el-card>
            </el-col>
          </el-row>
        </div>

        <!-- 服务列表 -->
        <div class="services-list-section">
          <h4>所有金融保险服务</h4>
          <el-table :data="servicesList" stripe style="width: 100%">
            <el-table-column prop="serviceName" label="服务名称" min-width="200" />
            <el-table-column prop="serviceType" label="服务类型" width="120" />
            <el-table-column prop="serviceInstitution" label="服务机构" width="150" />
            <el-table-column prop="rate" label="利率/费率(%)" width="120">
              <template #default="scope">
                {{ scope.row.rate || '-' }}
              </template>
            </el-table-column>
            <el-table-column prop="maxAmount" label="最高额度(元)" width="120">
              <template #default="scope">
                {{ scope.row.maxAmount ? scope.row.maxAmount.toLocaleString() : '-' }}
              </template>
            </el-table-column>
            <el-table-column prop="period" label="期限" width="100">
              <template #default="scope">
                {{ scope.row.period ? `${scope.row.period}${scope.row.periodUnit}` : '-' }}
              </template>
            </el-table-column>
            <el-table-column prop="status" label="状态" width="100">
              <template #default="scope">
                <el-tag :type="scope.row.status === 1 ? 'success' : 'danger'">
                  {{ scope.row.status === 1 ? '启用' : '停用' }}
                </el-tag>
              </template>
            </el-table-column>
            <el-table-column label="操作" width="180" fixed="right">
              <template #default="scope">
                <el-button size="small" type="primary" @click="handleApply(scope.row)">
                  <el-icon><DocumentAdd /></el-icon> 申请
                </el-button>
                <el-button size="small" @click="handleViewDetails(scope.row)">
                  <el-icon><View /></el-icon> 详情
                </el-button>
                <el-button size="small" @click="handleViewApplication(scope.row)">
                  <el-icon><List /></el-icon> 记录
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

    <!-- 服务详情对话框 -->
    <el-dialog
      v-model="dialogVisible"
      :title="dialogTitle"
      width="800px"
      :close-on-click-modal="false"
    >
      <div v-if="selectedService" class="service-details">
        <div class="service-header">
          <h3>{{ selectedService.serviceName }}</h3>
          <div class="service-meta">
            <el-tag size="large" :type="selectedService.status === 1 ? 'success' : 'danger'">
              {{ selectedService.status === 1 ? '启用' : '停用' }}
            </el-tag>
          </div>
        </div>
        <div class="service-content">
          <div class="info-section">
            <h4>基本信息</h4>
            <el-descriptions :column="2" border>
              <el-descriptions-item label="服务类型">{{ selectedService.serviceType }}</el-descriptions-item>
              <el-descriptions-item label="服务机构">{{ selectedService.serviceInstitution }}</el-descriptions-item>
              <el-descriptions-item label="利率/费率">{{ selectedService.rate || '-' }}%</el-descriptions-item>
              <el-descriptions-item label="最高额度">{{ selectedService.maxAmount ? selectedService.maxAmount.toLocaleString() : '-' }}元</el-descriptions-item>
              <el-descriptions-item label="期限">{{ selectedService.period ? `${selectedService.period}${selectedService.periodUnit}` : '-' }}</el-descriptions-item>
              <el-descriptions-item label="联系方式">{{ selectedService.contactInfo }}</el-descriptions-item>
            </el-descriptions>
          </div>
          <div class="content-section">
            <h4>服务描述</h4>
            <div class="content-html">{{ selectedService.serviceDescription }}</div>
          </div>
          <div class="conditions-section">
            <h4>申请条件</h4>
            <div class="content-html">{{ selectedService.applicationConditions }}</div>
          </div>
          <div class="materials-section">
            <h4>申请材料</h4>
            <div class="content-html">{{ selectedService.applicationMaterials }}</div>
          </div>
          <div class="process-section">
            <h4>申请流程</h4>
            <div class="content-html">{{ selectedService.applicationProcess }}</div>
          </div>
        </div>
      </div>
      <template #footer>
        <div class="dialog-footer">
          <el-button @click="dialogVisible = false">关闭</el-button>
          <el-button type="primary" v-if="selectedService && selectedService.status === 1" @click="handleApply(selectedService)">
            <el-icon><DocumentAdd /></el-icon> 一键申请
          </el-button>
        </div>
      </template>
    </el-dialog>

    <!-- 申请对话框 -->
    <el-dialog
      v-model="applyDialogVisible"
      title="申请金融保险服务"
      width="600px"
      :close-on-click-modal="false"
    >
      <el-form :model="applyForm" label-width="100px" :rules="applyRules" ref="applyFormRef">
        <el-form-item label="服务名称" prop="serviceName">
          <el-input v-model="applyForm.serviceName" readonly />
        </el-form-item>
        <el-form-item label="申请人姓名" prop="applicantName">
          <el-input v-model="applyForm.applicantName" placeholder="请输入申请人姓名" />
        </el-form-item>
        <el-form-item label="联系电话" prop="contactPhone">
          <el-input v-model="applyForm.contactPhone" placeholder="请输入联系电话" />
        </el-form-item>
        <el-form-item label="申请金额" prop="applyAmount">
          <el-input v-model.number="applyForm.applyAmount" placeholder="请输入申请金额" />
        </el-form-item>
        <el-form-item label="申请期限" prop="applyPeriod">
          <el-input v-model.number="applyForm.applyPeriod" placeholder="请输入申请期限" />
        </el-form-item>
        <el-form-item label="申请说明" prop="description">
          <el-input
            v-model="applyForm.description"
            type="textarea"
            :rows="4"
            placeholder="请输入申请说明"
          />
        </el-form-item>
      </el-form>
      <template #footer>
        <div class="dialog-footer">
          <el-button @click="applyDialogVisible = false">取消</el-button>
          <el-button type="primary" @click="handleSubmitApply">提交申请</el-button>
        </div>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted, reactive } from 'vue'
import { Search, DocumentAdd, View, List } from '@element-plus/icons-vue'
import { ElMessage } from 'element-plus'

// 搜索和筛选条件
const searchKeyword = ref('')
const serviceType = ref('')

// 分页数据
const currentPage = ref(1)
const pageSize = ref(10)
const totalCount = ref(0)

// 服务列表
const servicesList = ref([])
const hotServices = ref([])

// 对话框
const dialogVisible = ref(false)
const dialogTitle = ref('')
const selectedService = ref(null)

// 申请对话框
const applyDialogVisible = ref(false)
const applyFormRef = ref(null)
const applyForm = reactive({
  serviceName: '',
  applicantName: '',
  contactPhone: '',
  applyAmount: '',
  applyPeriod: '',
  description: ''
})

const applyRules = reactive({
  applicantName: [{ required: true, message: '请输入申请人姓名', trigger: 'blur' }],
  contactPhone: [
    { required: true, message: '请输入联系电话', trigger: 'blur' },
    { pattern: /^1[3-9]\d{9}$/, message: '请输入正确的手机号码', trigger: 'blur' }
  ],
  applyAmount: [{ required: true, message: '请输入申请金额', trigger: 'blur' }],
  applyPeriod: [{ required: true, message: '请输入申请期限', trigger: 'blur' }]
})

// 初始化加载数据
onMounted(() => {
  fetchHotServices()
  fetchServicesList()
})

// 获取热门服务
const fetchHotServices = () => {
  // 模拟API请求
  hotServices.value = [
    {
      id: 1,
      serviceName: '惠农养殖贷款',
      serviceType: '养殖贷款',
      serviceInstitution: '农业银行',
      rate: 4.5,
      maxAmount: 500000,
      period: 12,
      periodUnit: '月',
      status: 1
    },
    {
      id: 2,
      serviceName: '水产养殖保险',
      serviceType: '水产保险',
      serviceInstitution: '中国人民保险',
      rate: 1.2,
      maxAmount: 1000000,
      period: 1,
      periodUnit: '年',
      status: 1
    },
    {
      id: 3,
      serviceName: '渔业政府补贴',
      serviceType: '政府补贴',
      serviceInstitution: '农业农村局',
      maxAmount: 100000,
      status: 1
    },
    {
      id: 4,
      serviceName: '养殖担保服务',
      serviceType: '担保服务',
      serviceInstitution: '农业担保公司',
      rate: 2.0,
      maxAmount: 2000000,
      status: 1
    }
  ]
}

// 获取服务列表
const fetchServicesList = () => {
  // 模拟API请求
  servicesList.value = [
    {
      id: 1,
      serviceName: '惠农养殖贷款',
      serviceType: '养殖贷款',
      serviceInstitution: '农业银行',
      serviceDescription: '专为水产养殖户提供的低息贷款服务',
      applicationConditions: '1. 具有合法的养殖资质；2. 有固定的养殖场所；3. 信用记录良好；4. 提供相关养殖证明材料',
      applicationMaterials: '1. 身份证；2. 养殖许可证；3. 场地租赁合同；4. 信用报告；5. 养殖计划',
      applicationProcess: '1. 在线申请；2. 材料审核；3. 实地考察；4. 贷款审批；5. 发放贷款',
      rate: 4.5,
      maxAmount: 500000,
      period: 12,
      periodUnit: '月',
      contactInfo: '0593-1234567',
      status: 1
    },
    {
      id: 2,
      serviceName: '水产养殖保险',
      serviceType: '水产保险',
      serviceInstitution: '中国人民保险',
      serviceDescription: '保障水产养殖过程中的自然灾害和疾病风险',
      applicationConditions: '1. 具有合法的养殖资质；2. 养殖场所符合安全要求；3. 购买相应的养殖设备',
      applicationMaterials: '1. 身份证；2. 养殖许可证；3. 场地证明；4. 养殖设备清单；5. 养殖记录',
      applicationProcess: '1. 在线申请；2. 材料审核；3. 实地查勘；4. 保险承保；5. 出具保单',
      rate: 1.2,
      maxAmount: 1000000,
      period: 1,
      periodUnit: '年',
      contactInfo: '0593-7654321',
      status: 1
    },
    {
      id: 3,
      serviceName: '渔业政府补贴',
      serviceType: '政府补贴',
      serviceInstitution: '农业农村局',
      serviceDescription: '政府为促进渔业发展提供的专项补贴',
      applicationConditions: '1. 具有合法的养殖资质；2. 符合政府补贴政策要求；3. 完成相关养殖指标',
      applicationMaterials: '1. 身份证；2. 养殖许可证；3. 养殖记录；4. 补贴申请表；5. 相关证明材料',
      applicationProcess: '1. 政策通知；2. 材料准备；3. 提交申请；4. 审核公示；5. 发放补贴',
      maxAmount: 100000,
      contactInfo: '0593-8765432',
      status: 1
    },
    {
      id: 4,
      serviceName: '养殖担保服务',
      serviceType: '担保服务',
      serviceInstitution: '农业担保公司',
      serviceDescription: '为水产养殖户提供贷款担保服务',
      applicationConditions: '1. 具有合法的养殖资质；2. 有稳定的收入来源；3. 提供反担保措施',
      applicationMaterials: '1. 身份证；2. 养殖许可证；3. 反担保材料；4. 贷款用途证明；5. 财务报表',
      applicationProcess: '1. 申请担保；2. 材料审核；3. 反担保评估；4. 担保审批；5. 出具担保函',
      rate: 2.0,
      maxAmount: 2000000,
      contactInfo: '0593-2345678',
      status: 1
    }
  ]
  totalCount.value = servicesList.value.length
}

// 搜索
const handleSearch = () => {
  currentPage.value = 1
  fetchServicesList() // 实际应用中应根据搜索条件过滤数据
}

// 分页
const handleSizeChange = (size) => {
  pageSize.value = size
  fetchServicesList()
}

const handleCurrentChange = (current) => {
  currentPage.value = current
  fetchServicesList()
}

// 查看服务详情
const handleViewDetails = (service) => {
  dialogTitle.value = '金融保险服务详情'
  selectedService.value = service
  dialogVisible.value = true
}

// 一键申请
const handleApply = (service) => {
  if (service.status !== 1) {
    ElMessage.warning('该服务已停用，无法申请')
    return
  }
  
  // 初始化申请表单
  applyForm.serviceName = service.serviceName
  applyForm.applicantName = ''
  applyForm.contactPhone = ''
  applyForm.applyAmount = ''
  applyForm.applyPeriod = ''
  applyForm.description = ''
  
  applyDialogVisible.value = true
}

// 提交申请
const handleSubmitApply = () => {
  if (!applyFormRef.value) return
  
  applyFormRef.value.validate((valid) => {
    if (valid) {
      ElMessage.success('申请提交成功')
      applyDialogVisible.value = false
      // 实际应用中应调用申请接口
    }
  })
}

// 查看申请记录
const handleViewApplication = (service) => {
  ElMessage.success(`查看${service.serviceName}的申请记录`)
  // 实际应用中应打开申请记录页面
}
</script>

<style scoped>
.financial-insurance-container {
  padding: 20px;
}

.search-filter {
  display: flex;
  align-items: center;
  margin-bottom: 30px;
  flex-wrap: wrap;
  gap: 10px;
}

.hot-services-section {
  margin-bottom: 30px;
}

.hot-services-section h4 {
  margin-bottom: 20px;
  font-size: 18px;
  color: #333;
}

.service-card {
  height: 100%;
  display: flex;
  flex-direction: column;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.service-info {
  margin: 10px 0;
  flex: 1;
}

.service-actions {
  display: flex;
  justify-content: space-between;
  margin-top: 10px;
}

.services-list-section h4 {
  margin-bottom: 20px;
  font-size: 18px;
  color: #333;
}

.pagination {
  margin-top: 20px;
  display: flex;
  justify-content: flex-end;
}

.service-details {
  padding: 20px;
}

.service-header {
  margin-bottom: 20px;
}

.service-header h3 {
  margin-bottom: 10px;
  color: #333;
}

.service-meta {
  display: flex;
  align-items: center;
  gap: 20px;
}

.service-content {
  margin-top: 30px;
}

.info-section, .content-section, .conditions-section, .materials-section, .process-section {
  margin-bottom: 30px;
}

.content-html {
  border: 1px solid #eee;
  padding: 20px;
  min-height: 100px;
  border-radius: 4px;
  background-color: #f9f9f9;
}
</style>
