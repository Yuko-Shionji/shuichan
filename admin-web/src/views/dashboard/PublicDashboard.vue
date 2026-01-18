<template>
  <div class="dashboard-container">
    <div class="public-header">
      <h1>宁德市智慧水产养殖管理系统</h1>
      <p>共建绿色养殖，共享安全食品</p>
    </div>
    
    <!-- 主要功能区 -->
    <div class="public-main">
      <!-- 合规养殖企业/养殖户名单公示 -->
      <el-card class="public-card">
        <template #header>
          <div class="card-header">
            <span>合规养殖企业/养殖户名单</span>
            <el-input
              v-model="searchKeyword"
              placeholder="搜索企业名称或养殖户姓名"
              size="small"
              clearable
              class="search-input"
            >
              <template #prefix>
                <el-icon><Search /></el-icon>
              </template>
            </el-input>
          </div>
        </template>
        
        <div class="enterprise-list">
          <div 
            v-for="enterprise in filteredEnterprises" 
            :key="enterprise.id"
            class="enterprise-item"
          >
            <div class="enterprise-info">
              <div class="enterprise-name">{{ enterprise.name }}</div>
              <div class="enterprise-type">{{ enterprise.type === 'company' ? '企业' : '养殖户' }}</div>
            </div>
            <div class="enterprise-details">
              <div class="detail-item">
                <span class="detail-label">养殖区域：</span>
                <span class="detail-value">{{ enterprise.area }}</span>
              </div>
              <div class="detail-item">
                <span class="detail-label">养殖品种：</span>
                <span class="detail-value">{{ enterprise.breedingSpecies }}</span>
              </div>
              <div class="detail-item">
                <span class="detail-label">合规状态：</span>
                <el-tag :type="enterprise.status === 'compliant' ? 'success' : 'danger'" size="small">
                  {{ enterprise.status === 'compliant' ? '合规' : '不合规' }}
                </el-tag>
              </div>
            </div>
          </div>
        </div>
        
        <!-- 分页 -->
        <div class="pagination-container">
          <el-pagination
            v-model:current-page="currentPage"
            v-model:page-size="pageSize"
            :page-sizes="[10, 20, 50]"
            layout="total, sizes, prev, pager, next, jumper"
            :total="filteredEnterprises.length"
            @size-change="handleSizeChange"
            @current-change="handleCurrentChange"
          />
        </div>
      </el-card>
      
      <!-- 水产品溯源信息公开查询 -->
      <el-card class="public-card">
        <template #header>
          <div class="card-header">
            <span>水产品溯源信息查询</span>
          </div>
        </template>
        
        <div class="traceability-query">
          <div class="query-form">
            <el-input
              v-model="traceabilityCode"
              placeholder="请输入溯源码"
              class="traceability-input"
            >
              <template #prefix>
                <el-icon><Scan /></el-icon>
              </template>
              <template #suffix>
                <el-button type="primary" @click="queryTraceability" :disabled="!traceabilityCode">
                  查询
                </el-button>
              </template>
            </el-input>
            <div class="query-tips">
              <span>提示：请在购买的水产品包装上查找溯源码，输入后可查询产品的养殖、加工、流通全过程信息。</span>
            </div>
          </div>
          
          <!-- 溯源查询结果 -->
          <el-card v-if="traceabilityResult" class="traceability-result">
            <template #header>
              <div class="result-header">
                <span>溯源查询结果</span>
                <el-tag type="success">查询成功</el-tag>
              </div>
            </template>
            
            <div class="traceability-info">
              <div class="product-basic">
                <div class="product-name">{{ traceabilityResult.productName }}</div>
                <div class="product-code">溯源码：{{ traceabilityCode }}</div>
              </div>
              
              <div class="traceability-steps">
                <el-timeline>
                  <el-timeline-item
                    v-for="(step, index) in traceabilityResult.steps"
                    :key="index"
                    :timestamp="step.time"
                    placement="top"
                  >
                    <div class="step-content">
                      <div class="step-title">{{ step.title }}</div>
                      <div class="step-detail">
                        <div v-if="step.location" class="detail-item">
                          <span class="detail-label">地点：</span>
                          <span class="detail-value">{{ step.location }}</span>
                        </div>
                        <div v-if="step.operator" class="detail-item">
                          <span class="detail-label">操作人：</span>
                          <span class="detail-value">{{ step.operator }}</span>
                        </div>
                        <div v-if="step.description" class="detail-item description">
                          {{ step.description }}
                        </div>
                      </div>
                    </div>
                  </el-timeline-item>
                </el-timeline>
              </div>
              
              <div class="quality-inspection">
                <h4>质量检测报告</h4>
                <div class="inspection-list">
                  <div v-for="(inspection, index) in traceabilityResult.qualityInspections" :key="index" class="inspection-item">
                    <div class="inspection-name">{{ inspection.item }}</div>
                    <div class="inspection-result">
                      <el-tag :type="inspection.result === '合格' ? 'success' : 'danger'" size="small">
                        {{ inspection.result }}
                      </el-tag>
                    </div>
                    <div class="inspection-standard">{{ inspection.standard }}</div>
                  </div>
                </div>
              </div>
            </div>
          </el-card>
          
          <!-- 查询失败提示 -->
          <el-card v-else-if="queryFailed" class="traceability-result">
            <template #header>
              <div class="result-header">
                <span>溯源查询结果</span>
                <el-tag type="danger">查询失败</el-tag>
              </div>
            </template>
            <div class="query-failed">
              <el-icon class="warning-icon"><Warning /></el-icon>
              <p>未找到该溯源码对应的产品信息，请检查溯源码是否正确。</p>
            </div>
          </el-card>
        </div>
      </el-card>
      
      <!-- 宁德海域生态环境状况 -->
      <el-card class="public-card">
        <template #header>
          <div class="card-header">
            <span>宁德海域生态环境状况</span>
            <el-select v-model="environmentPeriod" placeholder="选择时间" size="small">
              <el-option label="本月" value="month" />
              <el-option label="本季度" value="quarter" />
              <el-option label="本年" value="year" />
            </el-select>
          </div>
        </template>
        
        <div class="environment-info">
          <div class="environment-stats">
            <div class="stat-item">
              <div class="stat-value">{{ environmentStats.averageTemperature }}°C</div>
              <div class="stat-label">平均水温</div>
            </div>
            <div class="stat-item">
              <div class="stat-value">{{ environmentStats.averagePh }}</div>
              <div class="stat-label">平均pH值</div>
            </div>
            <div class="stat-item">
              <div class="stat-value">{{ environmentStats.averageDissolvedOxygen }}mg/L</div>
              <div class="stat-label">平均溶解氧</div>
            </div>
            <div class="stat-item">
              <div class="stat-value">{{ environmentStats.averageSalinity }}‰</div>
              <div class="stat-label">平均盐度</div>
            </div>
          </div>
          
          <div class="environment-chart">
            <div ref="environmentChart" style="width: 100%; height: 300px;"></div>
          </div>
          
          <div class="environment-report">
            <h4>海域环境质量报告</h4>
            <p>{{ environmentReport }}</p>
            <el-button type="text" class="view-more">查看详细报告</el-button>
          </div>
        </div>
      </el-card>
    </div>
    
    <!-- 底部信息 -->
    <div class="public-footer">
      <p>© 2024 宁德市海洋与渔业局 版权所有</p>
      <p>服务热线：0593-1234567 监督电话：0593-7654321</p>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted, onUnmounted, computed } from 'vue'
import { Search, DocumentChecked, Warning, Calendar } from '@element-plus/icons-vue'
import * as echarts from 'echarts'

// 搜索关键词
const searchKeyword = ref('')
const currentPage = ref(1)
const pageSize = ref(10)

// 溯源查询
const traceabilityCode = ref('')
const traceabilityResult = ref(null)
const queryFailed = ref(false)

// 海域环境数据
const environmentPeriod = ref('month')
const environmentChart = ref(null)

// 合规养殖企业/养殖户名单
const enterprises = ref([
  { id: 'ent_001', name: '宁德市海洋渔业有限公司', type: 'company', area: '霞浦县三沙镇', breedingSpecies: '大黄鱼', status: 'compliant' },
  { id: 'ent_002', name: '福鼎市水产养殖专业合作社', type: 'company', area: '福鼎市嵛山镇', breedingSpecies: '对虾', status: 'compliant' },
  { id: 'ent_003', name: '李明', type: 'individual', area: '蕉城区飞鸾镇', breedingSpecies: '鲈鱼', status: 'compliant' },
  { id: 'ent_004', name: '宁德市东海养殖有限公司', type: 'company', area: '东山县铜陵镇', breedingSpecies: '海参', status: 'compliant' },
  { id: 'ent_005', name: '王华', type: 'individual', area: '福安市下白石镇', breedingSpecies: '大黄鱼', status: 'compliant' },
  { id: 'ent_006', name: '宁德市绿源水产养殖有限公司', type: 'company', area: '霞浦县牙城镇', breedingSpecies: '海带', status: 'compliant' },
  { id: 'ent_007', name: '张军', type: 'individual', area: '蕉城区三都镇', breedingSpecies: '鲍鱼', status: 'compliant' },
  { id: 'ent_008', name: '福鼎市海洋科技有限公司', type: 'company', area: '福鼎市沙埕镇', breedingSpecies: '紫菜', status: 'compliant' },
  { id: 'ent_009', name: '宁德市深蓝渔业有限公司', type: 'company', area: '霞浦县盐田乡', breedingSpecies: '大黄鱼', status: 'compliant' },
  { id: 'ent_010', name: '赵芳', type: 'individual', area: '福安市甘棠镇', breedingSpecies: '对虾', status: 'compliant' },
  { id: 'ent_011', name: '宁德市海湾养殖有限公司', type: 'company', area: '蕉城区漳湾镇', breedingSpecies: '扇贝', status: 'compliant' },
  { id: 'ent_012', name: '陈强', type: 'individual', area: '霞浦县北壁乡', breedingSpecies: '鲈鱼', status: 'compliant' }
])

// 海域环境统计数据
const environmentStats = ref({
  averageTemperature: 24.5,
  averagePh: 8.1,
  averageDissolvedOxygen: 6.8,
  averageSalinity: 32.5
})

// 海域环境报告
const environmentReport = ref('根据本月监测数据，宁德市海域水质总体良好，各项指标均符合国家海水水质标准第二类要求。其中，水温稳定在22-26℃之间，溶解氧含量保持在6.5-7.2mg/L，pH值维持在7.8-8.3范围内，盐度为32-33‰。海域生态系统健康，浮游生物多样性丰富，适合各类海水养殖活动。')

// 海域环境图表数据
const environmentChartData = {
  time: ['1日', '5日', '10日', '15日', '20日', '25日', '30日'],
  temperature: [23.5, 24.2, 25.0, 24.8, 24.5, 24.3, 24.0],
  dissolvedOxygen: [6.5, 6.7, 7.0, 6.9, 6.8, 6.7, 6.6],
  ph: [7.9, 8.0, 8.2, 8.1, 8.0, 7.9, 7.9]
}

// 搜索过滤
const filteredEnterprises = computed(() => {
  if (!searchKeyword.value) {
    return enterprises.value
  }
  return enterprises.value.filter(ent => {
    return ent.name.toLowerCase().includes(searchKeyword.value.toLowerCase())
  })
})

// 分页处理
const paginatedEnterprises = computed(() => {
  const start = (currentPage.value - 1) * pageSize.value
  const end = start + pageSize.value
  return filteredEnterprises.value.slice(start, end)
})

// 处理分页大小变化
const handleSizeChange = (size) => {
  pageSize.value = size
  currentPage.value = 1
}

// 处理当前页码变化
const handleCurrentChange = (page) => {
  currentPage.value = page
}

// 溯源查询
const queryTraceability = () => {
  if (!traceabilityCode.value) return
  
  // 模拟查询过程
  queryFailed.value = false
  traceabilityResult.value = null
  
  setTimeout(() => {
    // 模拟查询结果
    traceabilityResult.value = {
      productName: '宁德大黄鱼',
      steps: [
        {
          title: '苗种投放',
          time: '2024-01-15',
          location: '宁德市霞浦县三沙镇养殖基地',
          operator: '宁德市海洋渔业有限公司',
          description: '投放健康大黄鱼苗种，规格为5-6cm，数量为10万尾。'
        },
        {
          title: '养殖过程',
          time: '2024-01-15 至 2024-06-15',
          location: '宁德市霞浦县三沙镇养殖基地',
          operator: '宁德市海洋渔业有限公司',
          description: '采用生态养殖模式，定期监测水质，科学投喂，养殖周期为5个月。'
        },
        {
          title: '产品捕捞',
          time: '2024-06-15',
          location: '宁德市霞浦县三沙镇养殖基地',
          operator: '宁德市海洋渔业有限公司',
          description: '采用环保捕捞方式，确保产品新鲜度和质量。'
        },
        {
          title: '质量检测',
          time: '2024-06-16',
          location: '宁德市水产品质量检测中心',
          operator: '宁德市水产品质量检测中心',
          description: '对产品进行了感官、理化和微生物等多项指标检测，结果均符合国家标准。'
        },
        {
          title: '产品加工',
          time: '2024-06-17',
          location: '宁德市食品加工有限公司',
          operator: '宁德市食品加工有限公司',
          description: '采用低温加工工艺，保持产品营养成分和口感。'
        },
        {
          title: '产品包装',
          time: '2024-06-18',
          location: '宁德市食品加工有限公司',
          operator: '宁德市食品加工有限公司',
          description: '使用环保包装材料，标注产品信息和溯源码。'
        },
        {
          title: '产品销售',
          time: '2024-06-19',
          location: '宁德市农贸市场',
          operator: '宁德市农产品销售有限公司',
          description: '产品通过正规渠道销售，确保消费者购买到安全放心的水产品。'
        }
      ],
      qualityInspections: [
        { item: '感官指标', result: '合格', standard: 'GB 2733-2015' },
        { item: '重金属含量', result: '合格', standard: 'GB 2762-2022' },
        { item: '兽药残留', result: '合格', standard: 'GB 31650-2019' },
        { item: '微生物指标', result: '合格', standard: 'GB 10136-2015' }
      ]
    }
  }, 1000)
}

// 初始化图表
const initCharts = () => {
  const charts = []

  // 海域环境图表
  const environmentEchart = echarts.init(environmentChart.value)
  environmentEchart.setOption({
    tooltip: {
      trigger: 'axis',
      axisPointer: {
        type: 'cross',
        crossStyle: {
          color: '#999'
        }
      }
    },
    legend: {
      data: ['水温 (°C)', '溶解氧 (mg/L)', 'pH值']
    },
    xAxis: [
      {
        type: 'category',
        data: environmentChartData.time,
        axisPointer: {
          type: 'shadow'
        }
      }
    ],
    yAxis: [
      {
        type: 'value',
        name: '水温 (°C)',
        min: 22,
        max: 26
      },
      {
        type: 'value',
        name: '溶解氧 (mg/L)',
        min: 6,
        max: 7.5
      },
      {
        type: 'value',
        name: 'pH值',
        min: 7.5,
        max: 8.5
      }
    ],
    series: [
      {
        name: '水温 (°C)',
        type: 'line',
        data: environmentChartData.temperature,
        smooth: true,
        lineStyle: {
          width: 3,
          color: '#5470c6'
        }
      },
      {
        name: '溶解氧 (mg/L)',
        type: 'line',
        yAxisIndex: 1,
        data: environmentChartData.dissolvedOxygen,
        smooth: true,
        lineStyle: {
          width: 3,
          color: '#91cc75'
        }
      },
      {
        name: 'pH值',
        type: 'line',
        yAxisIndex: 2,
        data: environmentChartData.ph,
        smooth: true,
        lineStyle: {
          width: 3,
          color: '#fac858'
        }
      }
    ]
  })
  charts.push(environmentEchart)

  // 窗口大小变化时，重绘图表
  const handleResize = () => {
    charts.forEach(chart => chart.resize())
  }
  window.addEventListener('resize', handleResize)

  // 组件卸载时，销毁图表和事件监听
  onUnmounted(() => {
    window.removeEventListener('resize', handleResize)
    charts.forEach(chart => chart.dispose())
  })
}

onMounted(() => {
  initCharts()
})
</script>

<style scoped>
.dashboard-container {
  min-height: 100vh;
  background-color: #f5f7fa;
}

.public-header {
  background-color: #1890ff;
  color: white;
  text-align: center;
  padding: 40px 0;
  margin-bottom: 30px;
}

.public-header h1 {
  font-size: 36px;
  margin-bottom: 10px;
}

.public-header p {
  font-size: 18px;
  opacity: 0.9;
}

.public-main {
  max-width: 1200px;
  margin: 0 auto;
  padding: 0 20px 40px;
}

.public-card {
  margin-bottom: 20px;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.search-input {
  width: 300px;
}

.enterprise-list {
  display: flex;
  flex-direction: column;
  gap: 10px;
  max-height: 500px;
  overflow-y: auto;
}

.enterprise-item {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 15px;
  background-color: #f5f7fa;
  border-radius: 8px;
  transition: all 0.3s;
}

.enterprise-item:hover {
  background-color: #e6f7ff;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
}

.enterprise-info {
  flex: 1;
}

.enterprise-name {
  font-size: 18px;
  font-weight: bold;
  color: #304156;
  margin-bottom: 5px;
}

.enterprise-type {
  font-size: 14px;
  color: #909399;
}

.enterprise-details {
  display: flex;
  flex-wrap: wrap;
  gap: 20px;
  align-items: center;
}

.detail-item {
  display: flex;
  align-items: center;
}

.detail-label {
  font-size: 14px;
  color: #606266;
  margin-right: 5px;
}

.detail-value {
  font-size: 14px;
  color: #304156;
}

.pagination-container {
  margin-top: 20px;
  text-align: right;
}

.traceability-query {
  padding: 20px 0;
}

.query-form {
  text-align: center;
  margin-bottom: 30px;
}

.traceability-input {
  width: 500px;
  margin-bottom: 15px;
}

.query-tips {
  font-size: 14px;
  color: #909399;
  text-align: left;
  padding: 0 20px;
}

.traceability-result {
  margin-top: 20px;
}

.result-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.traceability-info {
  padding: 20px;
}

.product-basic {
  text-align: center;
  margin-bottom: 30px;
  padding: 20px;
  background-color: #f5f7fa;
  border-radius: 8px;
}

.product-name {
  font-size: 24px;
  font-weight: bold;
  color: #304156;
  margin-bottom: 10px;
}

.product-code {
  font-size: 16px;
  color: #909399;
}

.traceability-steps {
  margin-bottom: 30px;
}

.step-content {
  padding: 10px 0;
}

.step-title {
  font-size: 16px;
  font-weight: bold;
  color: #304156;
  margin-bottom: 5px;
}

.step-detail {
  font-size: 14px;
  color: #606266;
}

.quality-inspection {
  margin-top: 30px;
  padding: 20px;
  background-color: #f5f7fa;
  border-radius: 8px;
}

.quality-inspection h4 {
  font-size: 18px;
  color: #304156;
  margin-bottom: 15px;
}

.inspection-list {
  display: flex;
  flex-direction: column;
  gap: 10px;
}

.inspection-item {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 10px;
  background-color: white;
  border-radius: 6px;
}

.inspection-name {
  flex: 1;
  font-size: 14px;
  color: #304156;
}

.inspection-result {
  width: 80px;
  text-align: center;
}

.inspection-standard {
  flex: 1;
  font-size: 12px;
  color: #909399;
  text-align: right;
}

.query-failed {
  text-align: center;
  padding: 50px 0;
  color: #606266;
}

.warning-icon {
  font-size: 48px;
  margin-bottom: 20px;
  color: #e6a23c;
}

.environment-info {
  padding: 20px 0;
}

.environment-stats {
  display: flex;
  justify-content: space-around;
  margin-bottom: 30px;
}

.stat-item {
  text-align: center;
  padding: 20px;
  background-color: #f5f7fa;
  border-radius: 8px;
  min-width: 150px;
}

.stat-value {
  font-size: 32px;
  font-weight: bold;
  color: #1890ff;
  margin-bottom: 5px;
}

.stat-label {
  font-size: 14px;
  color: #909399;
}

.environment-chart {
  margin-bottom: 30px;
  height: 300px;
}

.environment-report {
  padding: 20px;
  background-color: #f5f7fa;
  border-radius: 8px;
}

.environment-report h4 {
  font-size: 18px;
  color: #304156;
  margin-bottom: 15px;
}

.environment-report p {
  font-size: 14px;
  color: #606266;
  line-height: 1.6;
  margin-bottom: 15px;
}

.view-more {
  color: #1890ff;
}

.public-footer {
  text-align: center;
  padding: 30px 0;
  background-color: #304156;
  color: white;
  margin-top: 50px;
}

.public-footer p {
  margin-bottom: 5px;
  font-size: 14px;
}
</style>