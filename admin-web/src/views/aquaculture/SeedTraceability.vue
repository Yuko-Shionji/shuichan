<template>
  <div class="seed-traceability-container">
    <el-card shadow="hover" class="main-card">
      <template #header>
        <div class="card-header">
          <span>苗种溯源</span>
          <div class="header-actions">
            <el-input
              v-model="queryId"
              placeholder="输入苗种ID查询"
              size="small"
              style="width: 200px; margin-right: 10px;"
              clearable
            >
              <template #append>
                <el-button size="small" @click="searchTraceability">
                  <el-icon><Search /></el-icon>
                </el-button>
              </template>
            </el-input>
            <el-button type="primary" size="small" @click="refreshData">
              <el-icon><Refresh /></el-icon>
              刷新数据
            </el-button>
            <el-dropdown trigger="click">
              <el-button type="success" size="small">
                导出数据 <el-icon class="el-icon--right"><arrow-down /></el-icon>
              </el-button>
              <template #dropdown>
                <el-dropdown-menu>
                  <el-dropdown-item @click="exportAsText">文本格式</el-dropdown-item>
                  <el-dropdown-item @click="exportAsExcel">Excel格式</el-dropdown-item>
                </el-dropdown-menu>
              </template>
            </el-dropdown>
          </div>
        </div>
      </template>

      <!-- 查询结果区域 -->
      <div class="traceability-result" v-if="seedInfo.id">
        <!-- 苗种基础信息 -->
        <el-card shadow="hover" class="section-card">
          <template #header>
            <div class="section-title">
              <el-icon><InfoFilled /></el-icon>
              <span>苗种基础信息</span>
            </div>
          </template>
          <el-descriptions border :column="3" size="small">
            <el-descriptions-item label="苗种ID">{{ seedInfo.id }}</el-descriptions-item>
            <el-descriptions-item label="品种">{{ seedInfo.variety }}</el-descriptions-item>
            <el-descriptions-item label="规格">{{ seedInfo.specification }}</el-descriptions-item>
            <el-descriptions-item label="来源地">{{ seedInfo.origin }}</el-descriptions-item>
            <el-descriptions-item label="繁育单位">{{ seedInfo.breedingUnit }}</el-descriptions-item>
            <el-descriptions-item label="繁育日期">{{ seedInfo.breedingDate }}</el-descriptions-item>
            <el-descriptions-item label="出苗日期">{{ seedInfo.emergenceDate }}</el-descriptions-item>
            <el-descriptions-item label="数量">{{ seedInfo.quantity }}</el-descriptions-item>
            <el-descriptions-item label="批次">{{ seedInfo.batch }}</el-descriptions-item>
            <el-descriptions-item label="负责人">{{ seedInfo.responsiblePerson }}</el-descriptions-item>
            <el-descriptions-item label="联系方式">{{ seedInfo.contact }}</el-descriptions-item>
            <el-descriptions-item label="状态">{{ seedInfo.status }}</el-descriptions-item>
          </el-descriptions>
        </el-card>

        <!-- 生长周期时间轴 -->
        <el-card shadow="hover" class="section-card">
          <template #header>
            <div class="section-title">
              <el-icon><time /></el-icon>
              <span>生长周期时间轴</span>
            </div>
          </template>
          <div class="timeline-container">
            <el-timeline>
              <el-timeline-item
                v-for="(item, index) in growthTimeline"
                :key="index"
                :timestamp="item.time"
                :placement="index % 2 === 0 ? 'top' : 'bottom'"
              >
                <el-card shadow="hover" class="timeline-card">
                  <div class="timeline-card-content">
                    <h4>{{ item.stage }}</h4>
                    <p>{{ item.description }}</p>
                    <div class="environment-data" v-if="item.environmentData">
                      <h5>环境数据</h5>
                      <el-descriptions border :column="2" size="small">
                        <el-descriptions-item label="温度">{{ item.environmentData.temperature }}°C</el-descriptions-item>
                        <el-descriptions-item label="溶解氧">{{ item.environmentData.dissolvedOxygen }}mg/L</el-descriptions-item>
                        <el-descriptions-item label="pH值">{{ item.environmentData.ph }}</el-descriptions-item>
                        <el-descriptions-item label="盐度">{{ item.environmentData.salinity }}‰</el-descriptions-item>
                      </el-descriptions>
                    </div>
                  </div>
                </el-card>
              </el-timeline-item>
            </el-timeline>
          </div>
        </el-card>

        <!-- 养殖过程记录 -->
        <el-card shadow="hover" class="section-card">
          <template #header>
            <div class="section-title">
              <el-icon><edit-pen /></el-icon>
              <span>养殖过程记录</span>
              <el-select v-model="recordType" placeholder="筛选记录类型" size="small" style="margin-left: 10px;">
                <el-option label="全部" value="" />
                <el-option label="投喂记录" value="feeding" />
                <el-option label="用药记录" value="medication" />
                <el-option label="水质监测" value="waterQuality" />
              </el-select>
            </div>
          </template>
          <el-table
            :data="filteredRecords"
            stripe
            border
            size="small"
            style="width: 100%"
            :header-cell-style="{ backgroundColor: '#f5f7fa' }"
          >
            <el-table-column prop="date" label="日期" width="180" />
            <el-table-column prop="type" label="类型" width="120" />
            <el-table-column prop="content" label="内容" />
            <el-table-column prop="quantity" label="数量" width="100" />
            <el-table-column prop="unit" label="单位" width="80" />
            <el-table-column prop="operator" label="操作人" width="120" />
            <el-table-column prop="remarks" label="备注" width="200" />
          </el-table>
        </el-card>

        <!-- 质量检测报告 -->
        <el-card shadow="hover" class="section-card">
          <template #header>
            <div class="section-title">
              <el-icon><document /></el-icon>
              <span>质量检测报告</span>
            </div>
          </template>
          <el-tabs v-model:active-name="activeReportTab" type="card" size="small">
            <el-tab-pane label="检测报告" name="reports">
              <el-table
                :data="qualityReports"
                stripe
                border
                size="small"
                style="width: 100%"
                :header-cell-style="{ backgroundColor: '#f5f7fa' }"
              >
                <el-table-column prop="reportId" label="报告编号" width="150" />
                <el-table-column prop="testDate" label="检测日期" width="120" />
                <el-table-column prop="testItems" label="检测项目" />
                <el-table-column prop="testResults" label="检测结果" width="150" />
                <el-table-column prop="testOrganization" label="检测机构" width="180" />
                <el-table-column prop="status" label="状态" width="100">
                  <template #default="scope">
                    <el-tag :type="scope.row.status === '合格' ? 'success' : 'danger'" size="small">
                      {{ scope.row.status }}
                    </el-tag>
                  </template>
                </el-table-column>
                <el-table-column prop="actions" label="操作" width="120">
                  <template #default="scope">
                    <el-button size="small" type="primary" @click="viewReport(scope.row)">
                      查看报告
                    </el-button>
                  </template>
                </el-table-column>
              </el-table>
            </el-tab-pane>
            <el-tab-pane label="证书信息" name="certificates">
              <el-table
                :data="certificates"
                stripe
                border
                size="small"
                style="width: 100%"
                :header-cell-style="{ backgroundColor: '#f5f7fa' }"
              >
                <el-table-column prop="certificateId" label="证书编号" width="150" />
                <el-table-column prop="certificateName" label="证书名称" />
                <el-table-column prop="issuingAuthority" label="发证机构" width="180" />
                <el-table-column prop="issueDate" label="发证日期" width="120" />
                <el-table-column prop="expiryDate" label="有效期至" width="120" />
                <el-table-column prop="status" label="状态" width="100">
                  <template #default="scope">
                    <el-tag :type="scope.row.status === '有效' ? 'success' : 'warning'" size="small">
                      {{ scope.row.status }}
                    </el-tag>
                  </template>
                </el-table-column>
                <el-table-column prop="actions" label="操作" width="120">
                  <template #default="scope">
                    <el-button size="small" type="primary" @click="viewCertificate(scope.row)">
                      查看证书
                    </el-button>
                  </template>
                </el-table-column>
              </el-table>
            </el-tab-pane>
          </el-tabs>
        </el-card>
      </div>

      <!-- 无数据状态 -->
      <div v-else class="no-data">
        <el-empty description="请输入苗种ID查询溯源信息" />
      </div>
    </el-card>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { Search, Refresh, ArrowDown, InfoFilled, Time, EditPen, Document } from '@element-plus/icons-vue'
import { ElMessage, ElMessageBox } from 'element-plus'

// 查询ID
const queryId = ref('')

// 加载状态
const loading = ref(false)

// 溯源信息
const seedInfo = ref({
  id: '',
  variety: '',
  specification: '',
  origin: '',
  breedingUnit: '',
  breedingDate: '',
  emergenceDate: '',
  quantity: '',
  batch: '',
  responsiblePerson: '',
  contact: '',
  status: ''
})

// 生长周期时间轴
const growthTimeline = ref([])

// 养殖记录
const breedingRecords = ref([])

// 记录类型筛选
const recordType = ref('')

// 质量检测报告
const qualityReports = ref([])

// 证书信息
const certificates = ref([])

// 激活的报告标签
const activeReportTab = ref('reports')

// 数据清理函数
const sanitizeData = (data) => {
  if (typeof data === 'string') {
    // 移除潜在的恶意脚本
    return data.replace(/<script[^>]*>.*?<\/script>/gi, '')
  } else if (Array.isArray(data)) {
    return data.map(item => sanitizeData(item))
  } else if (typeof data === 'object' && data !== null) {
    const sanitized = {}
    for (const key in data) {
      if (Object.prototype.hasOwnProperty.call(data, key)) {
        sanitized[key] = sanitizeData(data[key])
      }
    }
    return sanitized
  }
  return data
}

// 数据完整性检查
const validateDataIntegrity = (data) => {
  const requiredFields = ['id', 'variety', 'specification', 'origin', 'breedingUnit', 'breedingDate', 'emergenceDate', 'quantity', 'batch', 'responsiblePerson', 'contact', 'status']
  return requiredFields.every(field => data[field])
}

// 初始化数据
const initData = () => {
  // 模拟数据
  let mockSeedInfo = {
    id: 'SEED202401140001',
<<<<<<< HEAD
    variety: '中兴1号南美白对虾',
    specification: 'P5-P7',
    origin: '广东湛江',
    breedingUnit: '广东恒兴农业科技有限公司',
=======
    variety: '南美白对虾',
    specification: 'P5-P7',
    origin: '福建厦门',
    breedingUnit: '厦门海洋苗种繁育基地',
>>>>>>> 14f98122adc0e36a1614231645ab1e38410aaff0
    breedingDate: '2024-01-01',
    emergenceDate: '2024-01-14',
    quantity: '100万尾',
    batch: 'B20240101',
<<<<<<< HEAD
    responsiblePerson: '恒兴技术团队',
=======
    responsiblePerson: '张三',
>>>>>>> 14f98122adc0e36a1614231645ab1e38410aaff0
    contact: '13800138000',
    status: '健康'
  }

  let mockGrowthTimeline = [
    {
      time: '2024-01-01',
      stage: '繁育期',
      description: '苗种开始繁育',
      environmentData: {
        temperature: 28,
        dissolvedOxygen: 6.5,
        ph: 8.2,
        salinity: 30
      }
    },
    {
      time: '2024-01-05',
      stage: '孵化期',
      description: '受精卵孵化完成',
      environmentData: {
        temperature: 29,
        dissolvedOxygen: 7.0,
        ph: 8.3,
        salinity: 30
      }
    },
    {
      time: '2024-01-10',
      stage: '培育期',
      description: '进入幼体培育阶段',
      environmentData: {
        temperature: 28.5,
        dissolvedOxygen: 6.8,
        ph: 8.2,
        salinity: 28
      }
    },
    {
      time: '2024-01-14',
      stage: '出苗期',
      description: '苗种达到出苗规格',
      environmentData: {
        temperature: 28,
        dissolvedOxygen: 6.5,
        ph: 8.1,
        salinity: 28
      }
    },
    {
      time: '2024-01-15',
      stage: '运输期',
      description: '苗种运输至养殖基地',
      environmentData: {
        temperature: 27,
        dissolvedOxygen: 7.2,
        ph: 8.0,
        salinity: 27
      }
    },
    {
      time: '2024-01-16',
      stage: '养殖期',
      description: '开始养殖阶段',
      environmentData: {
        temperature: 28,
        dissolvedOxygen: 6.9,
        ph: 8.2,
        salinity: 26
      }
    }
  ]

  let mockBreedingRecords = [
<<<<<<< HEAD
    { date: '2024-01-14', type: '投喂记录', content: '投喂丰年虫', quantity: '5', unit: 'kg', operator: '恒兴技术员', remarks: '上午8点' },
    { date: '2024-01-14', type: '水质监测', content: '检测pH值', quantity: '8.2', unit: '', operator: '恒兴技术员', remarks: '正常' },
    { date: '2024-01-15', type: '投喂记录', content: '投喂恒兴专用配合饲料', quantity: '10', unit: 'kg', operator: '恒兴技术员', remarks: '下午2点' },
    { date: '2024-01-15', type: '用药记录', content: '消毒处理', quantity: '0.5', unit: 'kg', operator: '恒兴技术员', remarks: '使用二氧化氯' },
    { date: '2024-01-16', type: '水质监测', content: '检测溶解氧', quantity: '6.8', unit: 'mg/L', operator: '恒兴技术员', remarks: '正常' },
    { date: '2024-01-16', type: '投喂记录', content: '投喂恒兴专用配合饲料', quantity: '12', unit: 'kg', operator: '恒兴技术员', remarks: '上午8点' },
    { date: '2024-01-17', type: '水质监测', content: '检测温度', quantity: '28', unit: '°C', operator: '恒兴技术员', remarks: '正常' },
    { date: '2024-01-17', type: '投喂记录', content: '投喂恒兴专用配合饲料', quantity: '15', unit: 'kg', operator: '恒兴技术员', remarks: '下午2点' }
=======
    { date: '2024-01-14', type: '投喂记录', content: '投喂丰年虫', quantity: '5', unit: 'kg', operator: '李四', remarks: '上午8点' },
    { date: '2024-01-14', type: '水质监测', content: '检测pH值', quantity: '8.2', unit: '', operator: '王五', remarks: '正常' },
    { date: '2024-01-15', type: '投喂记录', content: '投喂配合饲料', quantity: '10', unit: 'kg', operator: '李四', remarks: '下午2点' },
    { date: '2024-01-15', type: '用药记录', content: '消毒处理', quantity: '0.5', unit: 'kg', operator: '赵六', remarks: '使用二氧化氯' },
    { date: '2024-01-16', type: '水质监测', content: '检测溶解氧', quantity: '6.8', unit: 'mg/L', operator: '王五', remarks: '正常' },
    { date: '2024-01-16', type: '投喂记录', content: '投喂配合饲料', quantity: '12', unit: 'kg', operator: '李四', remarks: '上午8点' },
    { date: '2024-01-17', type: '水质监测', content: '检测温度', quantity: '28', unit: '°C', operator: '王五', remarks: '正常' },
    { date: '2024-01-17', type: '投喂记录', content: '投喂配合饲料', quantity: '15', unit: 'kg', operator: '李四', remarks: '下午2点' }
>>>>>>> 14f98122adc0e36a1614231645ab1e38410aaff0
  ]

  let mockQualityReports = [
    {
      reportId: 'REPORT202401140001',
      testDate: '2024-01-14',
      testItems: '病毒检测、细菌检测、寄生虫检测',
      testResults: '未检出病原体',
<<<<<<< HEAD
      testOrganization: '广东省水产品质量检测中心',
=======
      testOrganization: '福建省水产品质量检测中心',
>>>>>>> 14f98122adc0e36a1614231645ab1e38410aaff0
      status: '合格'
    },
    {
      reportId: 'REPORT202401100001',
      testDate: '2024-01-10',
      testItems: '生长指标检测、健康状况评估',
      testResults: '生长正常，健康状况良好',
<<<<<<< HEAD
      testOrganization: '国家虾体系湛江综合试验站',
=======
      testOrganization: '厦门海洋苗种质量检测站',
>>>>>>> 14f98122adc0e36a1614231645ab1e38410aaff0
      status: '合格'
    }
  ]

  let mockCertificates = [
    {
      certificateId: 'CERT20240001',
      certificateName: '苗种生产许可证',
<<<<<<< HEAD
      issuingAuthority: '广东省海洋与渔业局',
=======
      issuingAuthority: '福建省海洋与渔业局',
>>>>>>> 14f98122adc0e36a1614231645ab1e38410aaff0
      issueDate: '2024-01-01',
      expiryDate: '2026-12-31',
      status: '有效'
    },
    {
      certificateId: 'CERT20240002',
<<<<<<< HEAD
      certificateName: '国家级良种场',
      issuingAuthority: '农业农村部',
      issueDate: '2023-06-01',
      expiryDate: '2028-05-31',
      status: '有效'
    },
    {
      certificateId: 'CERT20240003',
      certificateName: '国家虾体系湛江综合试验站',
      issuingAuthority: '农业农村部',
      issueDate: '2022-01-01',
      expiryDate: '2026-12-31',
=======
      certificateName: '水生动物防疫条件合格证',
      issuingAuthority: '厦门市海洋与渔业局',
      issueDate: '2024-01-01',
      expiryDate: '2025-12-31',
>>>>>>> 14f98122adc0e36a1614231645ab1e38410aaff0
      status: '有效'
    }
  ]

  // 数据清理
  mockSeedInfo = sanitizeData(mockSeedInfo)
  mockGrowthTimeline = sanitizeData(mockGrowthTimeline)
  mockBreedingRecords = sanitizeData(mockBreedingRecords)
  mockQualityReports = sanitizeData(mockQualityReports)
  mockCertificates = sanitizeData(mockCertificates)

  // 数据完整性检查
  if (validateDataIntegrity(mockSeedInfo)) {
    seedInfo.value = mockSeedInfo
    growthTimeline.value = mockGrowthTimeline
    breedingRecords.value = mockBreedingRecords
    qualityReports.value = mockQualityReports
    certificates.value = mockCertificates
  } else {
    ElMessage.error('数据完整性验证失败')
  }
}

// 筛选后的养殖记录
const filteredRecords = computed(() => {
  if (!recordType.value) {
    return breedingRecords.value
  }
  return breedingRecords.value.filter(record => record.type.includes(recordType.value))
})

// 查询溯源信息
const searchTraceability = () => {
  // 输入验证
  if (!queryId.value) {
    ElMessage.warning('请输入苗种ID')
    return
  }

  // 验证苗种ID格式
  if (!/^[A-Za-z0-9]+$/.test(queryId.value)) {
    ElMessage.warning('苗种ID只能包含字母和数字')
    return
  }

  // 显示加载状态
  loading.value = true

  // 清空现有数据
  seedInfo.value = {
    id: '',
    variety: '',
    specification: '',
    origin: '',
    breedingUnit: '',
    breedingDate: '',
    emergenceDate: '',
    quantity: '',
    batch: '',
    responsiblePerson: '',
    contact: '',
    status: ''
  }
  growthTimeline.value = []
  breedingRecords.value = []
  qualityReports.value = []
  certificates.value = []

  // 模拟查询
  ElMessage.info('正在查询苗种溯源信息...')

  setTimeout(() => {
    try {
      // 模拟数据加载成功
      initData()
      ElMessage.success('查询成功')
    } catch (error) {
      ElMessage.error('查询失败：' + error.message)
    } finally {
      // 隐藏加载状态
      loading.value = false
    }
  }, 1000)
}

// 刷新数据
const refreshData = () => {
  // 显示加载状态
  loading.value = true

  ElMessage.info('正在刷新数据...')

  setTimeout(() => {
    try {
      initData()
      ElMessage.success('数据刷新成功')
    } catch (error) {
      ElMessage.error('刷新失败：' + error.message)
    } finally {
      // 隐藏加载状态
      loading.value = false
    }
  }, 1000)
}

// 导出为文本格式
const exportAsText = () => {
  if (!seedInfo.value.id) {
    ElMessage.warning('暂无数据可导出')
    return
  }

  let text = '苗种溯源信息\n\n'
  text += '一、苗种基础信息\n'
  Object.entries(seedInfo.value).forEach(([key, value]) => {
    const label = {
      id: '苗种ID',
      variety: '品种',
      specification: '规格',
      origin: '来源地',
      breedingUnit: '繁育单位',
      breedingDate: '繁育日期',
      emergenceDate: '出苗日期',
      quantity: '数量',
      batch: '批次',
      responsiblePerson: '负责人',
      contact: '联系方式',
      status: '状态'
    }[key] || key
    text += `${label}: ${value}\n`
  })

  text += '\n二、生长周期时间轴\n'
  growthTimeline.value.forEach((item, index) => {
    text += `${index + 1}. ${item.time} - ${item.stage}: ${item.description}\n`
    if (item.environmentData) {
      text += `   环境数据：温度 ${item.environmentData.temperature}°C，溶解氧 ${item.environmentData.dissolvedOxygen}mg/L，pH ${item.environmentData.ph}，盐度 ${item.environmentData.salinity}‰\n`
    }
  })

  text += '\n三、养殖过程记录\n'
  breedingRecords.value.forEach(record => {
    text += `${record.date} - ${record.type}: ${record.content} (${record.quantity}${record.unit}) - 操作人：${record.operator} - 备注：${record.remarks}\n`
  })

  text += '\n四、质量检测报告\n'
  qualityReports.value.forEach(report => {
    text += `${report.reportId} - ${report.testDate}：${report.testItems} - 结果：${report.testResults} - 机构：${report.testOrganization} - 状态：${report.status}\n`
  })

  text += '\n五、证书信息\n'
  certificates.value.forEach(cert => {
    text += `${cert.certificateId} - ${cert.certificateName}：发证机构 ${cert.issuingAuthority} - 有效期：${cert.issueDate} 至 ${cert.expiryDate} - 状态：${cert.status}\n`
  })

  const blob = new Blob([text], { type: 'text/plain;charset=utf-8' })
  const url = URL.createObjectURL(blob)
  const a = document.createElement('a')
  a.href = url
  a.download = `苗种溯源信息_${seedInfo.value.id}_${new Date().toISOString().slice(0, 19).replace(/[:-]/g, '')}.txt`
  document.body.appendChild(a)
  a.click()
  document.body.removeChild(a)
  URL.revokeObjectURL(url)
  ElMessage.success('导出成功')
}

// 导出为Excel格式
const exportAsExcel = () => {
  if (!seedInfo.value.id) {
    ElMessage.warning('暂无数据可导出')
    return
  }
  ElMessage.info('Excel导出功能开发中...')
}

// 查看报告
const viewReport = (report) => {
  ElMessageBox.alert(
    `<div><h4>检测报告详情</h4><p>报告编号：${report.reportId}</p><p>检测日期：${report.testDate}</p><p>检测项目：${report.testItems}</p><p>检测结果：${report.testResults}</p><p>检测机构：${report.testOrganization}</p><p>状态：${report.status}</p></div>`,
    '检测报告',
    { dangerouslyUseHTMLString: true }
  )
}

// 查看证书
const viewCertificate = (cert) => {
  ElMessageBox.alert(
    `<div><h4>证书详情</h4><p>证书编号：${cert.certificateId}</p><p>证书名称：${cert.certificateName}</p><p>发证机构：${cert.issuingAuthority}</p><p>发证日期：${cert.issueDate}</p><p>有效期至：${cert.expiryDate}</p><p>状态：${cert.status}</p></div>`,
    '证书信息',
    { dangerouslyUseHTMLString: true }
  )
}

// 初始化数据
onMounted(() => {
  initData()
})
</script>

<style scoped>
.seed-traceability-container {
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
}

.section-card {
  margin-bottom: 20px;
}

.section-title {
  display: flex;
  align-items: center;
  gap: 8px;
  font-weight: 600;
}

.section-title .el-icon {
  font-size: 18px;
}

.timeline-container {
  padding: 20px 0;
}

.timeline-card {
  max-width: 600px;
}

.timeline-card-content {
  padding: 10px;
}

.timeline-card-content h4 {
  margin-bottom: 5px;
  font-size: 16px;
  color: #333;
}

.timeline-card-content p {
  margin-bottom: 10px;
  font-size: 14px;
  color: #666;
}

.environment-data h5 {
  margin-bottom: 10px;
  font-size: 14px;
  color: #333;
}

.no-data {
  text-align: center;
  padding: 40px 0;
}

/* 响应式设计 */
@media (max-width: 768px) {
  .card-header {
    flex-direction: column;
    align-items: flex-start;
    gap: 10px;
  }

  .header-actions {
    width: 100%;
    flex-wrap: wrap;
    gap: 10px;
  }

  .header-actions .el-input {
    width: 100% !important;
  }

  .el-descriptions {
    :deep(.el-descriptions-item__label) {
      background-color: #f5f7fa;
    }
  }
}
</style>