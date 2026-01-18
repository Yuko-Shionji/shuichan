<template>
  <div class="policy-docking-container">
    <div class="el-card">
      <div class="el-card__header">
        <h3>政策对接服务</h3>
      </div>
      <div class="el-card__body">
        <!-- 搜索和筛选区 -->
        <div class="search-filter">
          <el-input
            v-model="searchKeyword"
            placeholder="搜索政策信息"
            clearable
            style="width: 300px; margin-right: 20px"
          >
            <template #prepend>
              <el-icon><Search /></el-icon>
            </template>
          </el-input>
          <el-select
            v-model="policyType"
            placeholder="选择政策类型"
            style="width: 200px; margin-right: 20px"
            clearable
          >
            <el-option label="养殖补贴" value="subsidy" />
            <el-option label="环保政策" value="environmental" />
            <el-option label="金融支持" value="financial" />
            <el-option label="技术推广" value="technology" />
            <el-option label="市场监管" value="regulatory" />
          </el-select>
          <el-button type="primary" @click="handleSearch">
            <el-icon><Search /></el-icon> 搜索
          </el-button>
          <el-button type="success" @click="showLatestPolicies">
            <el-icon><Calendar /></el-icon> 最新政策
          </el-button>
        </div>

        <!-- 最新政策区 -->
        <div class="latest-policies-section">
          <h4>最新政策</h4>
          <el-timeline>
            <el-timeline-item
              v-for="policy in latestPolicies"
              :key="policy.id"
              :timestamp="formatDate(policy.publishDate)"
              placement="top"
            >
              <el-card shadow="hover" @click="handleViewDetails(policy)">
                <template #header>
                  <div class="card-header">
                    <span>{{ policy.policyTitle }}</span>
                    <el-tag size="small" type="primary">{{ policy.policyType }}</el-tag>
                  </div>
                </template>
                <div class="policy-info">
                  <p class="publish-unit">发布单位: {{ policy.publishUnit }}</p>
                  <p class="policy-number">政策文号: {{ policy.policyNumber }}</p>
                  <p class="view-count">浏览量: {{ policy.viewCount }}</p>
                </div>
              </el-card>
            </el-timeline-item>
          </el-timeline>
        </div>

        <!-- 政策列表 -->
        <div class="policies-list-section">
          <h4>政策列表</h4>
          <el-table :data="policiesList" stripe style="width: 100%">
            <el-table-column prop="policyTitle" label="政策标题" min-width="300" />
            <el-table-column prop="policyType" label="政策类型" width="120" />
            <el-table-column prop="publishUnit" label="发布单位" width="150" />
            <el-table-column prop="publishDate" label="发布日期" width="120" :formatter="formatDate" />
            <el-table-column prop="validStartDate" label="生效日期" width="120" :formatter="formatDate" />
            <el-table-column prop="validEndDate" label="失效日期" width="120" :formatter="formatDate" />
            <el-table-column prop="viewCount" label="浏览量" width="100" />
            <el-table-column prop="status" label="状态" width="100">
              <template #default="scope">
                <el-tag
                  :type="scope.row.status === 1 ? 'success' : scope.row.status === 2 ? 'danger' : 'info'"
                >
                  {{ scope.row.status === 1 ? '已发布' : scope.row.status === 2 ? '已过期' : '未发布' }}
                </el-tag>
              </template>
            </el-table-column>
            <el-table-column label="操作" width="200" fixed="right">
              <template #default="scope">
                <el-button size="small" type="primary" @click="handleViewDetails(scope.row)">
                  <el-icon><View /></el-icon> 查看详情
                </el-button>
                <el-button size="small" @click="handleCollect(scope.row)">
                  <el-icon><Star /></el-icon> {{ scope.row.isCollected ? '取消收藏' : '收藏' }}
                </el-button>
                <el-button size="small" @click="handleDownload(scope.row)">
                  <el-icon><Download /></el-icon> 下载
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

    <!-- 政策详情对话框 -->
    <el-dialog
      v-model="dialogVisible"
      :title="dialogTitle"
      width="800px"
      :close-on-click-modal="false"
      :before-close="handleDialogClose"
    >
      <div v-if="selectedPolicy" class="policy-details">
        <div class="policy-header">
          <h3>{{ selectedPolicy.policyTitle }}</h3>
          <div class="policy-meta">
            <el-tag size="large" :type="selectedPolicy.status === 1 ? 'success' : 'danger'">
              {{ selectedPolicy.status === 1 ? '已发布' : '已过期' }}
            </el-tag>
            <span class="view-count">浏览量: {{ selectedPolicy.viewCount }}</span>
          </div>
        </div>
        <div class="policy-content">
          <div class="info-section">
            <h4>基本信息</h4>
            <el-descriptions :column="2" border>
              <el-descriptions-item label="政策类型">{{ selectedPolicy.policyType }}</el-descriptions-item>
              <el-descriptions-item label="发布单位">{{ selectedPolicy.publishUnit }}</el-descriptions-item>
              <el-descriptions-item label="政策文号">{{ selectedPolicy.policyNumber }}</el-descriptions-item>
              <el-descriptions-item label="发布日期">{{ formatDate(selectedPolicy.publishDate) }}</el-descriptions-item>
              <el-descriptions-item label="生效日期">{{ formatDate(selectedPolicy.validStartDate) }}</el-descriptions-item>
              <el-descriptions-item label="失效日期">{{ formatDate(selectedPolicy.validEndDate) }}</el-descriptions-item>
              <el-descriptions-item label="适用对象" :span="2">{{ selectedPolicy.applicableObject }}</el-descriptions-item>
            </el-descriptions>
          </div>
          <div class="content-section">
            <h4>政策内容</h4>
            <div class="content-html" v-html="selectedPolicy.policyContent"></div>
          </div>
          <div class="attachment-section" v-if="selectedPolicy.attachmentUrl">
            <h4>政策附件</h4>
            <div class="attachment-item">
              <el-icon class="attachment-icon"><Document /></el-icon>
              <a :href="selectedPolicy.attachmentUrl" target="_blank">下载政策附件</a>
            </div>
          </div>
        </div>
      </div>
      <template #footer>
        <div class="dialog-footer">
          <el-button @click="dialogVisible = false">关闭</el-button>
          <el-button type="success" @click="handleCollect(selectedPolicy)">
            <el-icon><Star /></el-icon> {{ selectedPolicy && selectedPolicy.isCollected ? '取消收藏' : '收藏' }}
          </el-button>
          <el-button type="primary" v-if="selectedPolicy && selectedPolicy.attachmentUrl" @click="handleDownload(selectedPolicy)">
            <el-icon><Download /></el-icon> 下载附件
          </el-button>
        </div>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { Search, Calendar, View, Star, Download, Document } from '@element-plus/icons-vue'
import { ElMessage } from 'element-plus'

// 搜索和筛选条件
const searchKeyword = ref('')
const policyType = ref('')

// 分页数据
const currentPage = ref(1)
const pageSize = ref(10)
const totalCount = ref(0)

// 政策列表
const policiesList = ref([])
const latestPolicies = ref([])

// 对话框
const dialogVisible = ref(false)
const dialogTitle = ref('')
const selectedPolicy = ref(null)

// 初始化加载数据
onMounted(() => {
  fetchLatestPolicies()
  fetchPoliciesList()
})

// 获取最新政策
const fetchLatestPolicies = () => {
  // 模拟API请求
  latestPolicies.value = [
    {
      id: 1,
      policyTitle: '关于2026年水产养殖补贴政策的通知',
      policyType: '养殖补贴',
      publishUnit: '农业农村局',
      policyNumber: '农渔〔2026〕1号',
      publishDate: new Date('2026-01-10'),
      validStartDate: new Date('2026-02-01'),
      validEndDate: new Date('2026-12-31'),
      viewCount: 850,
      status: 1,
      isCollected: false
    },
    {
      id: 2,
      policyTitle: '水产养殖环保要求实施方案',
      policyType: '环保政策',
      publishUnit: '生态环境局',
      policyNumber: '环水〔2026〕5号',
      publishDate: new Date('2026-01-08'),
      validStartDate: new Date('2026-03-01'),
      validEndDate: new Date('2028-12-31'),
      viewCount: 720,
      status: 1,
      isCollected: true
    },
    {
      id: 3,
      policyTitle: '水产养殖金融支持政策',
      policyType: '金融支持',
      publishUnit: '财政局',
      policyNumber: '财农〔2026〕3号',
      publishDate: new Date('2026-01-05'),
      validStartDate: new Date('2026-01-01'),
      validEndDate: new Date('2026-12-31'),
      viewCount: 680,
      status: 1,
      isCollected: false
    }
  ]
}

// 获取政策列表
const fetchPoliciesList = () => {
  // 模拟API请求
  policiesList.value = [
    {
      id: 1,
      policyTitle: '关于2026年水产养殖补贴政策的通知',
      policyType: '养殖补贴',
      publishUnit: '农业农村局',
      policyNumber: '农渔〔2026〕1号',
      publishDate: new Date('2026-01-10'),
      validStartDate: new Date('2026-02-01'),
      validEndDate: new Date('2026-12-31'),
      policyContent: '<p>为促进水产养殖业发展，提高养殖户收益，现发布2026年水产养殖补贴政策...</p>',
      applicableObject: '宁德市辖区内所有合法水产养殖户',
      viewCount: 850,
      status: 1,
      isCollected: false,
      attachmentUrl: '#'
    },
    {
      id: 2,
      policyTitle: '水产养殖环保要求实施方案',
      policyType: '环保政策',
      publishUnit: '生态环境局',
      policyNumber: '环水〔2026〕5号',
      publishDate: new Date('2026-01-08'),
      validStartDate: new Date('2026-03-01'),
      validEndDate: new Date('2028-12-31'),
      policyContent: '<p>为加强水产养殖环境管理，保障水域生态安全，制定本实施方案...</p>',
      applicableObject: '宁德市辖区内所有水产养殖企业和个人',
      viewCount: 720,
      status: 1,
      isCollected: true,
      attachmentUrl: '#'
    },
    {
      id: 3,
      policyTitle: '水产养殖金融支持政策',
      policyType: '金融支持',
      publishUnit: '财政局',
      policyNumber: '财农〔2026〕3号',
      publishDate: new Date('2026-01-05'),
      validStartDate: new Date('2026-01-01'),
      validEndDate: new Date('2026-12-31'),
      policyContent: '<p>为解决水产养殖户融资难问题，提供以下金融支持政策...</p>',
      applicableObject: '宁德市辖区内符合条件的水产养殖户',
      viewCount: 680,
      status: 1,
      isCollected: false,
      attachmentUrl: '#'
    },
    {
      id: 4,
      policyTitle: '水产养殖技术推广计划',
      policyType: '技术推广',
      publishUnit: '科技局',
      policyNumber: '科农〔2026〕2号',
      publishDate: new Date('2026-01-03'),
      validStartDate: new Date('2026-02-01'),
      validEndDate: new Date('2027-12-31'),
      policyContent: '<p>为推广先进水产养殖技术，提高养殖效益，制定本技术推广计划...</p>',
      applicableObject: '宁德市辖区内所有水产养殖从业者',
      viewCount: 590,
      status: 1,
      isCollected: false,
      attachmentUrl: '#'
    },
    {
      id: 5,
      policyTitle: '水产养殖市场监管办法',
      policyType: '市场监管',
      publishUnit: '市场监督管理局',
      policyNumber: '市监〔2026〕4号',
      publishDate: new Date('2025-12-28'),
      validStartDate: new Date('2026-01-15'),
      validEndDate: new Date('2029-12-31'),
      policyContent: '<p>为加强水产养殖产品质量安全监管，保障消费者权益，制定本监管办法...</p>',
      applicableObject: '宁德市辖区内所有水产养殖和销售企业',
      viewCount: 450,
      status: 1,
      isCollected: false,
      attachmentUrl: '#'
    }
  ]
  totalCount.value = policiesList.value.length
}

// 搜索
const handleSearch = () => {
  currentPage.value = 1
  fetchPoliciesList() // 实际应用中应根据搜索条件过滤数据
}

// 最新政策
const showLatestPolicies = () => {
  currentPage.value = 1
  fetchLatestPolicies()
  // 实际应用中应根据最新政策条件过滤数据
}

// 分页
const handleSizeChange = (size) => {
  pageSize.value = size
  fetchPoliciesList()
}

const handleCurrentChange = (current) => {
  currentPage.value = current
  fetchPoliciesList()
}

// 查看政策详情
const handleViewDetails = (policy) => {
  dialogTitle.value = '政策详情'
  selectedPolicy.value = policy
  dialogVisible.value = true
  
  // 增加浏览量
  if (policy) {
    policy.viewCount++
    // 实际应用中应调用增加浏览量接口
  }
}

// 关闭对话框
const handleDialogClose = () => {
  dialogVisible.value = false
  selectedPolicy.value = null
}

// 收藏/取消收藏
const handleCollect = (policy) => {
  policy.isCollected = !policy.isCollected
  ElMessage.success(policy.isCollected ? '收藏成功' : '取消收藏成功')
  // 实际应用中应调用收藏/取消收藏接口
}

// 下载政策附件
const handleDownload = (policy) => {
  ElMessage.success('开始下载政策附件')
  // 实际应用中应调用下载接口
}

// 格式化日期
const formatDate = (date) => {
  if (!date) return ''
  return new Date(date).toLocaleDateString()
}
</script>

<style scoped>
.policy-docking-container {
  padding: 20px;
}

.search-filter {
  display: flex;
  align-items: center;
  margin-bottom: 30px;
  flex-wrap: wrap;
  gap: 10px;
}

.latest-policies-section {
  margin-bottom: 30px;
}

.latest-policies-section h4 {
  margin-bottom: 20px;
  font-size: 18px;
  color: #333;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.policy-info {
  display: flex;
  gap: 20px;
  margin-top: 10px;
  font-size: 14px;
  color: #666;
}

.publish-unit, .policy-number, .view-count {
  margin: 0;
}

.policies-list-section h4 {
  margin-bottom: 20px;
  font-size: 18px;
  color: #333;
}

.pagination {
  margin-top: 20px;
  display: flex;
  justify-content: flex-end;
}

.policy-details {
  padding: 20px;
}

.policy-header {
  margin-bottom: 20px;
}

.policy-header h3 {
  margin-bottom: 10px;
  color: #333;
}

.policy-meta {
  display: flex;
  align-items: center;
  gap: 20px;
}

.view-count {
  font-size: 14px;
  color: #666;
}

.policy-content {
  margin-top: 30px;
}

.info-section, .content-section, .attachment-section {
  margin-bottom: 30px;
}

.content-html {
  border: 1px solid #eee;
  padding: 20px;
  min-height: 200px;
  border-radius: 4px;
  background-color: #f9f9f9;
}

.attachment-item {
  display: flex;
  align-items: center;
  gap: 10px;
  padding: 10px;
  border: 1px solid #eee;
  border-radius: 4px;
}

.attachment-icon {
  font-size: 24px;
  color: #409eff;
}

.attachment-item a {
  color: #409eff;
  text-decoration: none;
}

.attachment-item a:hover {
  text-decoration: underline;
}
</style>
