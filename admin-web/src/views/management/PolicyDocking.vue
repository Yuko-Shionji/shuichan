<!-- src/views/management/PolicyDocking.vue -->
<template>
  <div class="page-container">
    <!-- 页面标题 -->
    <div class="page-header">
      <div class="header-content">
        <h1 class="page-title">政策对接</h1>
        <p class="page-subtitle">建立政策信息发布与解读服务通道</p>
      </div>
      <div class="header-actions">
        <el-button type="primary" :icon="Plus" @click="addPolicy">新增政策</el-button>
        <el-button type="warning" :icon="Refresh" @click="refreshData">刷新数据</el-button>
        <el-button type="success" :icon="Download" @click="exportReport">导出报告</el-button>
      </div>
    </div>

    <!-- 政策统计概览 -->
    <div class="stats-grid">
      <div class="stat-item">
        <div class="stat-icon">📄</div>
        <div class="stat-value">35</div>
        <div class="stat-label">政策文件数</div>
        <div class="stat-trend positive">+5</div>
      </div>
      <div class="stat-item">
        <div class="stat-icon">🏷️</div>
        <div class="stat-value">8</div>
        <div class="stat-label">政策分类数</div>
        <div class="stat-trend positive">+1</div>
      </div>
      <div class="stat-item">
        <div class="stat-icon">👁️</div>
        <div class="stat-value">1,245</div>
        <div class="stat-label">总浏览量</div>
        <div class="stat-trend positive">+128</div>
      </div>
      <div class="stat-item">
        <div class="stat-icon">💬</div>
        <div class="stat-value">89</div>
        <div class="stat-label">政策咨询数</div>
        <div class="stat-trend positive">+15</div>
      </div>
    </div>

    <!-- 主要内容区域 -->
    <div class="content-grid">
      <!-- 政策列表 -->
      <div class="tech-card">
        <div class="card-header">
          <h3>政策文件列表</h3>
          <div class="card-actions">
            <el-input v-model="searchQuery" placeholder="搜索政策..." size="small" style="width: 200px;" clearable>
              <template #prefix>
                <el-icon><Search /></el-icon>
              </template>
            </el-input>
            <el-select v-model="categoryFilter" placeholder="筛选分类" size="small" style="margin-left: 10px;">
              <el-option label="全部" value="" />
              <el-option label="产业政策" value="industry" />
              <el-option label="环保政策" value="environmental" />
              <el-option label="金融政策" value="financial" />
              <el-option label="技术政策" value="technical" />
              <el-option label="其他政策" value="other" />
            </el-select>
          </div>
        </div>
        <div class="card-body">
          <div class="policy-table">
            <el-table :data="filteredPolicies" class="data-table" style="width: 100%" stripe>
              <el-table-column prop="id" label="政策编号" width="100" />
              <el-table-column prop="title" label="政策标题" min-width="250">
                <template #default="scope">
                  <div class="policy-title">{{ scope.row.title }}</div>
                </template>
              </el-table-column>
              <el-table-column prop="category" label="政策分类" width="120">
                <template #default="scope">
                  <el-tag :type="getCategoryTag(scope.row.category)" size="small">
                    {{ getCategoryText(scope.row.category) }}
                  </el-tag>
                </template>
              </el-table-column>
              <el-table-column prop="issuer" label="发布机构" width="150" />
              <el-table-column prop="issueDate" label="发布日期" width="120" />
              <el-table-column prop="effectiveDate" label="生效日期" width="120" />
              <el-table-column prop="views" label="浏览量" width="80">
                <template #default="scope">
                  <div class="policy-views">{{ scope.row.views }}</div>
                </template>
              </el-table-column>
              <el-table-column prop="status" label="状态" width="100">
                <template #default="scope">
                  <el-tag :type="getStatusTag(scope.row.status)" size="small">
                    {{ getStatusText(scope.row.status) }}
                  </el-tag>
                </template>
              </el-table-column>
              <el-table-column label="操作" width="150" fixed="right">
                <template #default="scope">
                  <el-button size="small" type="primary" @click="handleViewDetail(scope.row)">查看</el-button>
                  <el-button size="small" type="warning" @click="handleEdit(scope.row)">编辑</el-button>
                  <el-button size="small" type="danger" @click="handleDelete(scope.row)">删除</el-button>
                </template>
              </el-table-column>
            </el-table>
          </div>

          <!-- 分页 -->
          <div class="pagination">
            <el-pagination
              v-model:current-page="currentPage"
              v-model:page-size="pageSize"
              :page-sizes="[10, 20, 50, 100]"
              layout="total, sizes, prev, pager, next, jumper"
              :total="filteredPolicies.length"
              @size-change="handleSizeChange"
              @current-change="handleCurrentChange"
            />
          </div>
        </div>
      </div>

      <!-- 政策解读 -->
      <div class="tech-card">
        <div class="card-header">
          <h3>政策解读</h3>
          <el-button type="primary" size="small" @click="addInterpretation">新增解读</el-button>
        </div>
        <div class="card-body">
          <div class="interpretation-grid">
            <div class="interpretation-item" v-for="item in interpretations" :key="item.id">
              <div class="interpretation-header">
                <h4>{{ item.title }}</h4>
                <div class="interpretation-meta">
                  <span class="author">{{ item.author }}</span>
                  <span class="date">{{ item.date }}</span>
                </div>
              </div>
              <div class="interpretation-content">{{ item.content }}</div>
              <div class="interpretation-footer">
                <el-button size="small" type="primary" @click="handleViewInterpretation(item)">查看详情</el-button>
                <div class="interpretation-stats">
                  <span class="views">{{ item.views }} 浏览</span>
                  <span class="likes">{{ item.likes }} 点赞</span>
                </div>
              </div>
            </div>
          </div>
        </div>
      </div>

      <!-- 政策咨询 -->
      <div class="tech-card">
        <div class="card-header">
          <h3>政策咨询</h3>
          <el-button type="primary" size="small" @click="addConsultation">新增咨询</el-button>
        </div>
        <div class="card-body">
          <div class="consultation-table">
            <el-table :data="consultations" class="data-table" style="width: 100%" stripe>
              <el-table-column prop="id" label="咨询编号" width="100" />
              <el-table-column prop="question" label="咨询问题" min-width="200">
                <template #default="scope">
                  <div class="consultation-question">{{ scope.row.question }}</div>
                </template>
              </el-table-column>
              <el-table-column prop="policyTitle" label="相关政策" width="150" />
              <el-table-column prop="asker" label="咨询人" width="100" />
              <el-table-column prop="askTime" label="咨询时间" width="150" />
              <el-table-column prop="status" label="状态" width="100">
                <template #default="scope">
                  <el-tag :type="getConsultationStatusTag(scope.row.status)" size="small">
                    {{ getConsultationStatusText(scope.row.status) }}
                  </el-tag>
                </template>
              </el-table-column>
              <el-table-column label="操作" width="120" fixed="right">
                <template #default="scope">
                  <el-button size="small" type="primary" @click="handleViewConsultation(scope.row)">查看</el-button>
                  <el-button size="small" type="warning" @click="handleReplyConsultation(scope.row)">回复</el-button>
                </template>
              </el-table-column>
            </el-table>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { Plus, Refresh, Download, Search, Close } from '@element-plus/icons-vue'
import { ElMessage, ElMessageBox } from 'element-plus'

// 数据
const searchQuery = ref('')
const categoryFilter = ref('')
const currentPage = ref(1)
const pageSize = ref(10)

// 政策文件数据
const policies = reactive([
  {
    id: 'P001',
    title: '关于促进水产养殖业高质量发展的实施意见',
    category: 'industry',
    issuer: '农业农村部',
    issueDate: '2024-01-10',
    effectiveDate: '2024-02-01',
    views: 325,
    status: 'effective',
    content: '为贯彻落实乡村振兴战略，促进水产养殖业高质量发展，特制定本实施意见...',
    attachments: ['附件1：水产养殖发展规划.docx', '附件2：养殖水域滩涂规划编制指南.pdf']
  },
  {
    id: 'P002',
    title: '水产养殖尾水排放控制技术规范',
    category: 'environmental',
    issuer: '生态环境部',
    issueDate: '2024-01-08',
    effectiveDate: '2024-03-01',
    views: 289,
    status: 'pending',
    content: '为加强水产养殖尾水排放管理，保护水环境质量，制定本技术规范...',
    attachments: ['附件1：尾水排放标准.pdf', '附件2：监测方法指南.docx']
  },
  {
    id: 'P003',
    title: '水产养殖保险试点实施方案',
    category: 'financial',
    issuer: '财政部',
    issueDate: '2024-01-05',
    effectiveDate: '2024-01-20',
    views: 215,
    status: 'effective',
    content: '为支持水产养殖业发展，降低养殖风险，开展水产养殖保险试点工作...',
    attachments: ['附件1：保险试点地区名单.docx', '附件2：保险条款.pdf']
  },
  {
    id: 'P004',
    title: '智能水产养殖技术推广实施方案',
    category: 'technical',
    issuer: '科技部',
    issueDate: '2024-01-03',
    effectiveDate: '2024-02-15',
    views: 189,
    status: 'pending',
    content: '为推动智能水产养殖技术应用，提高养殖效率和质量，制定本实施方案...',
    attachments: ['附件1：技术推广目录.pdf', '附件2：补助资金管理办法.docx']
  },
  {
    id: 'P005',
    title: '水产养殖种质资源保护规定',
    category: 'industry',
    issuer: '农业农村部',
    issueDate: '2024-01-01',
    effectiveDate: '2024-04-01',
    views: 156,
    status: 'pending',
    content: '为加强水产养殖种质资源保护，保障养殖生产安全，制定本规定...',
    attachments: ['附件1：保护物种名录.pdf', '附件2：保护技术规范.docx']
  }
])

// 政策解读数据
const interpretations = reactive([
  {
    id: 'I001',
    title: '《关于促进水产养殖业高质量发展的实施意见》解读',
    author: '农业农村部渔业局',
    date: '2024-01-12',
    content: '本解读对《关于促进水产养殖业高质量发展的实施意见》的主要内容、政策亮点和实施重点进行详细说明...',
    views: 289,
    likes: 45
  },
  {
    id: 'I002',
    title: '《水产养殖尾水排放控制技术规范》要点解析',
    author: '生态环境部水环境司',
    date: '2024-01-10',
    content: '本解读对《水产养殖尾水排放控制技术规范》的标准要求、监测方法和实施步骤进行详细解析...',
    views: 256,
    likes: 38
  },
  {
    id: 'I003',
    title: '水产养殖保险试点政策解读',
    author: '财政部农业农村司',
    date: '2024-01-08',
    content: '本解读对水产养殖保险试点的政策背景、覆盖范围、保险责任和理赔流程进行详细说明...',
    views: 212,
    likes: 32
  }
])

// 政策咨询数据
const consultations = reactive([
  {
    id: 'C001',
    question: '如何申请水产养殖保险？需要哪些材料？',
    policyTitle: '水产养殖保险试点实施方案',
    asker: '张三',
    askTime: '2024-01-15 08:30',
    status: 'pending',
    reply: ''
  },
  {
    id: 'C002',
    question: '智能水产养殖技术推广有哪些补助政策？',
    policyTitle: '智能水产养殖技术推广实施方案',
    asker: '李四',
    askTime: '2024-01-14 14:20',
    status: 'replied',
    reply: '根据《智能水产养殖技术推广实施方案》，符合条件的养殖户可以申请设备购置补助，补助比例最高可达50%...'
  },
  {
    id: 'C003',
    question: '尾水排放达标需要哪些监测设备？',
    policyTitle: '水产养殖尾水排放控制技术规范',
    asker: '王五',
    askTime: '2024-01-13 11:45',
    status: 'pending',
    reply: ''
  },
  {
    id: 'C004',
    question: '高质量发展的具体标准是什么？',
    policyTitle: '关于促进水产养殖业高质量发展的实施意见',
    asker: '赵六',
    askTime: '2024-01-12 09:15',
    status: 'replied',
    reply: '根据《关于促进水产养殖业高质量发展的实施意见》，高质量发展的标准包括养殖效率、产品质量、环境友好、可持续发展等多个方面...'
  }
])

// 计算属性
const filteredPolicies = computed(() => {
  let result = policies
  
  // 搜索过滤
  if (searchQuery.value) {
    result = result.filter(policy =>
      policy.id.includes(searchQuery.value) ||
      policy.title.toLowerCase().includes(searchQuery.value.toLowerCase()) ||
      policy.issuer.toLowerCase().includes(searchQuery.value.toLowerCase())
    )
  }
  
  // 分类过滤
  if (categoryFilter.value) {
    result = result.filter(policy => policy.category === categoryFilter.value)
  }
  
  return result
})

// 方法
const getCategoryTag = (category) => {
  const categoryMap = {
    'industry': 'primary',
    'environmental': 'success',
    'financial': 'warning',
    'technical': 'info',
    'other': 'default'
  }
  return categoryMap[category] || 'default'
}

const getCategoryText = (category) => {
  const categoryMap = {
    'industry': '产业政策',
    'environmental': '环保政策',
    'financial': '金融政策',
    'technical': '技术政策',
    'other': '其他政策'
  }
  return categoryMap[category] || '未知'
}

const getStatusTag = (status) => {
  const statusMap = {
    'effective': 'success',
    'pending': 'warning',
    'expired': 'danger'
  }
  return statusMap[status] || 'default'
}

const getStatusText = (status) => {
  const statusMap = {
    'effective': '生效中',
    'pending': '待生效',
    'expired': '已过期'
  }
  return statusMap[status] || '未知'
}

const getConsultationStatusTag = (status) => {
  const statusMap = {
    'pending': 'warning',
    'replied': 'success'
  }
  return statusMap[status] || 'default'
}

const getConsultationStatusText = (status) => {
  const statusMap = {
    'pending': '待回复',
    'replied': '已回复'
  }
  return statusMap[status] || '未知'
}

const addPolicy = () => {
  ElMessage.info('新增政策功能开发中...')
}

const refreshData = () => {
  ElMessage.success('政策数据已刷新')
}

const exportReport = () => {
  ElMessage.success('政策报告导出成功')
}

const handleViewDetail = (policy) => {
  ElMessage.info('查看政策详情功能开发中...')
}

const handleEdit = (policy) => {
  ElMessage.info('编辑政策功能开发中...')
}

const handleDelete = (policy) => {
  ElMessageBox.confirm('确定要删除该政策吗？', '删除政策', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'danger'
  }).then(() => {
    const index = policies.findIndex(p => p.id === policy.id)
    if (index !== -1) {
      policies.splice(index, 1)
      ElMessage.success('政策删除成功')
    }
  }).catch(() => {
    // 取消操作
  })
}

const addInterpretation = () => {
  ElMessage.info('新增政策解读功能开发中...')
}

const handleViewInterpretation = (interpretation) => {
  ElMessage.info('查看政策解读详情功能开发中...')
}

const addConsultation = () => {
  ElMessage.info('新增政策咨询功能开发中...')
}

const handleViewConsultation = (consultation) => {
  ElMessage.info('查看政策咨询详情功能开发中...')
}

const handleReplyConsultation = (consultation) => {
  ElMessage.info('回复政策咨询功能开发中...')
}

const handleSizeChange = (size) => {
  pageSize.value = size
  currentPage.value = 1
}

const handleCurrentChange = (current) => {
  currentPage.value = current
}

onMounted(() => {
  // 在实际应用中，这里应该从服务器获取最新数据
  // getPolicies().then(data => {
  //   policies.value = data
  // })
  // getInterpretations().then(data => {
  //   interpretations.value = data
  // })
  // getConsultations().then(data => {
  //   consultations.value = data
  // })
})
</script>

<style scoped>
@import '@/styles/page-styles.scss';

/* 政策统计卡片特殊样式 */
.stat-item {
  background: linear-gradient(135deg, rgba(0, 100, 150, 0.25), rgba(0, 50, 100, 0.35));
}

/* 布局调整 */
.content-grid {
  display: grid;
  grid-template-columns: 1fr;
  gap: 20px;
  margin-bottom: 20px;
}

/* 政策标题 */
.policy-title {
  font-weight: 500;
  color: #303133;
  line-height: 1.4;
}

/* 政策浏览量 */
.policy-views {
  color: #303133;
}

/* 政策解读网格 */
.interpretation-grid {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(400px, 1fr));
  gap: 20px;
}

.interpretation-item {
  background: #f5f7fa;
  padding: 16px;
  border-radius: 8px;
  border: 1px solid #ebeef5;
  transition: all 0.3s ease;
}

.interpretation-item:hover {
  transform: translateY(-2px);
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.1);
}

.interpretation-header h4 {
  margin: 0 0 10px 0;
  color: #303133;
  font-size: 16px;
  font-weight: 600;
}

.interpretation-meta {
  display: flex;
  justify-content: space-between;
  font-size: 12px;
  color: #909399;
  margin-bottom: 12px;
}

.interpretation-content {
  color: #606266;
  line-height: 1.4;
  margin-bottom: 16px;
  display: -webkit-box;
  -webkit-line-clamp: 3;
  -webkit-box-orient: vertical;
  overflow: hidden;
}

.interpretation-footer {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.interpretation-stats {
  display: flex;
  gap: 15px;
  font-size: 12px;
  color: #909399;
}

/* 咨询问题 */
.consultation-question {
  color: #303133;
  line-height: 1.4;
}

/* 分页 */
.pagination {
  margin-top: 20px;
  display: flex;
  justify-content: flex-end;
}

@media (max-width: 1200px) {
  .interpretation-grid {
    grid-template-columns: 1fr;
  }
}

@media (max-width: 768px) {
  .stats-grid {
    grid-template-columns: repeat(2, 1fr);
  }
}
</style>
