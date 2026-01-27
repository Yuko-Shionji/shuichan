<!-- src/views/eco-protection/CarbonFootprint.vue -->
<template>
  <div class="page-container">
    <!-- 页面标题 -->
    <div class="page-header">
      <div class="header-content">
        <h1 class="page-title">碳足迹监测与管理</h1>
        <p class="page-subtitle">实时监测养殖过程中的碳排放，提供碳减排方案</p>
      </div>
      <div class="header-actions">
        <el-button type="primary" :icon="Plus" @click="addMonitoring">添加监测</el-button>
        <el-button type="success" :icon="Download" @click="exportData">导出数据</el-button>
        <el-button type="warning" :icon="Setting" @click="showSettings">设置</el-button>
        <el-button type="info" :icon="Refresh" @click="refreshData">刷新</el-button>
      </div>
    </div>


    <!-- 碳足迹概览 -->
    <div class="stats-grid">
      <div class="stat-item carbon-stat">
        <div class="stat-icon">🌍</div>
        <div class="stat-value">{{ totalEmissions }}</div>
        <div class="stat-label">总碳排放量</div>
        <div class="stat-trend negative">-5.2%</div>
      </div>
      <div class="stat-item carbon-stat">
        <div class="stat-icon">📊</div>
        <div class="stat-value">{{ carbonIntensity }}</div>
        <div class="stat-label">碳强度</div>
        <div class="stat-trend negative">-3.5%</div>
      </div>
      <div class="stat-item carbon-stat">
        <div class="stat-icon">🎯</div>
        <div class="stat-value">{{ reductionTarget }}</div>
        <div class="stat-label">减排目标完成率</div>
        <div class="stat-trend positive">+12.5%</div>
      </div>
      <div class="stat-item carbon-stat">
        <div class="stat-icon">💰</div>
        <div class="stat-value">{{ carbonCredit }}</div>
        <div class="stat-label">碳信用额度</div>
        <div class="stat-trend positive">+8.5%</div>
      </div>
    </div>

    <!-- 主要内容区域 -->
    <div class="content-grid carbon-grid">
      <!-- 左侧：碳足迹监测 -->
      <div class="left-column">
        <div class="tech-card">
          <div class="card-header">
            <h3>碳足迹监测</h3>
            <div class="card-actions">
              <el-select v-model="monitoringPeriod" size="small" style="width: 120px;">
                <el-option label="7天" value="7d" />
                <el-option label="30天" value="30d" />
                <el-option label="90天" value="90d" />
              </el-select>
              <el-select v-model="monitoringType" size="small" style="width: 120px;">
                <el-option label="全部类型" value="all" />
                <el-option label="饲料" value="feed" />
                <el-option label="能源" value="energy" />
                <el-option label="运输" value="transport" />
              </el-select>
            </div>
          </div>
          <div class="card-body">
            <div class="monitoring-table">
              <el-table :data="filteredMonitorings" class="data-table" style="width: 100%" stripe>
                <el-table-column type="selection" width="55" />
                <el-table-column prop="id" label="监测ID" width="120" />
                <el-table-column prop="location" label="监测位置" width="150">
                  <template #default="scope">
                    <div class="location-info">
                      <div class="location-name">{{ scope.row.location }}</div>
                      <div class="location-type">{{ scope.row.type }}</div>
                    </div>
                  </template>
                </el-table-column>
                <el-table-column prop="emissionType" label="排放类型" width="120" />
                <el-table-column prop="emissionValue" label="排放量" width="120" />
                <el-table-column prop="intensity" label="强度" width="100" />
                <el-table-column prop="status" label="状态" width="100">
                  <template #default="scope">
                    <el-tag :type="getStatusType(scope.row.status)">{{ scope.row.status }}</el-tag>
                  </template>
                </el-table-column>
                <el-table-column prop="monitoringDate" label="监测日期" width="150" />
                <el-table-column label="操作" width="150" fixed="right">
                  <template #default="scope">
                    <el-button size="small" @click="viewMonitoring(scope.row)">详情</el-button>
                    <el-button size="small" type="primary" @click="analyzeMonitoring(scope.row)">分析</el-button>
                  </template>
                </el-table-column>
              </el-table>
            </div>

            <div class="table-actions">
              <el-button type="primary" :icon="Plus" @click="batchAnalyze">批量分析</el-button>
              <el-button type="success" :icon="Download" @click="exportMonitorings">导出监测</el-button>
              <el-button type="warning" :icon="Share" @click="shareMonitoring">分享</el-button>
            </div>
          </div>
        </div>

        <!-- 减排方案 -->
        <div class="tech-card">
          <div class="card-header">
            <h3>减排方案</h3>
            <div class="card-actions">
              <el-button type="text" :icon="Refresh" @click="refreshReductionPlans">刷新</el-button>
            </div>
          </div>
          <div class="card-body">
            <div class="reduction-plans">
              <div v-for="plan in reductionPlans" :key="plan.id" class="plan-item" :class="plan.priority">
                <div class="plan-header">
                  <div class="plan-title">{{ plan.title }}</div>
                  <div class="plan-priority">{{ plan.priority }}</div>
                </div>
                <div class="plan-content">
                  <div class="plan-desc">{{ plan.description }}</div>
                  <div class="plan-meta">
                    <span class="plan-emission-reduction">预计减排: {{ plan.emissionReduction }}</span>
                    <span class="plan-cost">预计成本: {{ plan.cost }}</span>
                    <span class="plan-payback">回收期: {{ plan.paybackPeriod }}</span>
                  </div>
                </div>
                <div class="plan-actions">
                  <el-button size="small" @click="viewPlan(plan)">查看</el-button>
                  <el-button size="small" type="primary" @click="implementPlan(plan)">实施</el-button>
                </div>
              </div>
            </div>
          </div>
        </div>
      </div>

      <!-- 右侧：排放趋势与碳信用 -->
      <div class="right-column">
        <!-- 排放趋势 -->
        <div class="tech-card">
          <div class="card-header">
            <h3>排放趋势</h3>
            <div class="card-actions">
              <el-select v-model="trendPeriod" size="small" style="width: 120px;">
                <el-option label="7天" value="7d" />
                <el-option label="30天" value="30d" />
                <el-option label="90天" value="90d" />
              </el-select>
            </div>
          </div>
          <div class="card-body">
            <div class="emission-trends">
              <div class="trend-item">
                <div class="trend-label">总排放量趋势</div>
                <div class="trend-chart">
                  <div class="chart-bars">
                    <div v-for="item in emissionTrends" :key="item.date" class="bar-item">
                      <div class="bar-label">{{ item.date }}</div>
                      <div class="bar-container">
                        <div class="bar-fill" :style="{ width: item.value + '%' }"></div>
                      </div>
                      <div class="bar-value">{{ item.value }}kg</div>
                    </div>
                  </div>
                </div>
              </div>
              <div class="trend-item">
                <div class="trend-label">排放类型占比</div>
                <div class="emission-types">
                  <div v-for="item in emissionTypes" :key="item.type" class="type-item">
                    <div class="type-label">{{ item.type }}</div>
                    <div class="type-percentage">{{ item.percentage }}</div>
                    <div class="type-bar">
                      <div class="bar-container">
                        <div class="bar-fill" :style="{ width: item.percentage, backgroundColor: item.color }"></div>
                      </div>
                    </div>
                  </div>
                </div>
              </div>
            </div>
          </div>
        </div>

        <!-- 碳信用管理 -->
        <div class="tech-card">
          <div class="card-header">
            <h3>碳信用管理</h3>
            <div class="card-actions">
              <el-button type="text" :icon="Refresh" @click="refreshCarbonCredits">刷新</el-button>
            </div>
          </div>
          <div class="card-body">
            <div class="carbon-credits">
              <div class="credit-overview">
                <div class="credit-item">
                  <div class="credit-label">可用额度</div>
                  <div class="credit-value">{{ availableCredit }}</div>
                </div>
                <div class="credit-item">
                  <div class="credit-label">已使用额度</div>
                  <div class="credit-value">{{ usedCredit }}</div>
                </div>
                <div class="credit-item">
                  <div class="credit-label">总额度</div>
                  <div class="credit-value">{{ totalCredit }}</div>
                </div>
              </div>
              <div class="credit-transactions">
                <div class="transaction-item">
                  <div class="transaction-title">碳信用交易记录</div>
                  <div class="transaction-content">
                    <p>1. 2024-01-01 获得碳信用: 1000kg</p>
                    <p>2. 2024-01-02 使用碳信用: 200kg</p>
                    <p>3. 2024-01-03 获得碳信用: 500kg</p>
                  </div>
                </div>
              </div>
            </div>
          </div>
        </div>

        <!-- 环保建议 -->
        <div class="tech-card">
          <div class="card-header">
            <h3>环保建议</h3>
            <div class="card-actions">
              <el-button type="primary" size="small" :icon="Plus" @click="addSuggestion">添加</el-button>
            </div>
          </div>
          <div class="card-body">
            <div class="suggestion-list">
              <div v-for="suggestion in environmentalSuggestions" :key="suggestion.id" class="suggestion-item" :class="suggestion.priority">
                <div class="suggestion-icon">
                  <el-icon v-if="suggestion.priority === 'high'">
                    <WarningFilled />
                  </el-icon>
                  <el-icon v-else-if="suggestion.priority === 'medium'">
                    <Warning />
                  </el-icon>
                  <el-icon v-else>
                    <InfoFilled />
                  </el-icon>
                </div>
                <div class="suggestion-content">
                  <div class="suggestion-title">{{ suggestion.title }}</div>
                  <div class="suggestion-desc">{{ suggestion.description }}</div>
                  <div class="suggestion-time">{{ suggestion.time }}</div>
                </div>
                <div class="suggestion-actions">
                  <el-button size="small" @click="viewSuggestion(suggestion)">查看</el-button>
                  <el-button size="small" type="primary" @click="applySuggestion(suggestion)">应用</el-button>
                </div>
              </div>
            </div>
          </div>
        </div>
      </div>
    </div>

    <!-- 控制面板 -->
    <div class="control-panel">
      <div class="panel-title">监测设置</div>
      <div class="panel-controls">
        <div class="control-group">
          <div class="control-label">监测频率</div>
          <el-select v-model="monitoringFrequency" size="small" style="width: 140px;">
            <el-option label="每小时" value="hourly" />
            <el-option label="每天" value="daily" />
            <el-option label="每周" value="weekly" />
          </el-select>
        </div>
        <div class="control-group">
          <div class="control-label">监测类型</div>
          <el-select v-model="monitoringTypeControl" size="small" style="width: 140px;">
            <el-option label="全部类型" value="all" />
            <el-option label="饲料" value="feed" />
            <el-option label="能源" value="energy" />
            <el-option label="运输" value="transport" />
          </el-select>
        </div>
        <div class="control-group">
          <div class="control-label">预警阈值</div>
          <el-select v-model="alertThreshold" size="small" style="width: 140px;">
            <el-option label="5%" value="5" />
            <el-option label="10%" value="10" />
            <el-option label="15%" value="15" />
          </el-select>
        </div>
        <div class="control-group">
          <div class="control-label">自动监测</div>
          <el-switch v-model="autoMonitoring" active-text="开启" inactive-text="关闭" />
        </div>
        <el-button type="primary" :icon="Setting" @click="saveSettings">保存设置</el-button>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted, onUnmounted } from 'vue'
import {
  Plus, Download, Setting, Refresh, Share,
  Warning, WarningFilled, InfoFilled
} from '@element-plus/icons-vue'
import { ElMessage, ElMessageBox } from 'element-plus'

// 数据
const monitoringPeriod = ref('30d')
const monitoringType = ref('all')
const trendPeriod = ref('30d')
const monitoringFrequency = ref('daily')
const monitoringTypeControl = ref('all')
const alertThreshold = ref('10')
const autoMonitoring = ref(true)
const totalEmissions = ref('125.6吨')
const carbonIntensity = ref('0.8吨/万元')
const reductionTarget = ref('75.2%')
const carbonCredit = ref('5000kg')
const availableCredit = ref('3500kg')
const usedCredit = ref('1500kg')
const totalCredit = ref('5000kg')

// 监测数据
const monitorings = reactive([
  { id: 'M-001', location: '恒兴惠州海域', type: '池塘养殖', emissionType: '饲料', emissionValue: '12.5吨', intensity: '0.8吨/万元', status: '正常', monitoringDate: '2024-01-01' },
  { id: 'M-002', location: '太二河源海域', type: '网箱养殖', emissionType: '能源', emissionValue: '8.2吨', intensity: '0.6吨/万元', status: '正常', monitoringDate: '2024-01-02' },
  { id: 'M-003', location: '恒兴南沙海域', type: '工厂化养殖', emissionType: '运输', emissionValue: '5.8吨', intensity: '0.4吨/万元', status: '正常', monitoringDate: '2024-01-03' },
  { id: 'M-004', location: '恒兴惠州海域', type: '池塘养殖', emissionType: '能源', emissionValue: '3.5吨', intensity: '0.3吨/万元', status: '正常', monitoringDate: '2024-01-04' },
  { id: 'M-005', location: '太二河源海域', type: '网箱养殖', emissionType: '饲料', emissionValue: '9.8吨', intensity: '0.7吨/万元', status: '正常', monitoringDate: '2024-01-05' },
  { id: 'M-006', location: '恒兴南沙海域', type: '工厂化养殖', emissionType: '能源', emissionValue: '4.2吨', intensity: '0.3吨/万元', status: '正常', monitoringDate: '2024-01-06' }
])

// 减排方案
const reductionPlans = reactive([
  { id: 1, title: '太阳能发电系统安装', description: '在养殖场安装太阳能发电系统，减少化石能源使用', emissionReduction: '15吨/年', cost: '10万元', paybackPeriod: '5年', priority: '高' },
  { id: 2, title: '饲料优化方案', description: '使用低碳排放饲料，提高饲料转化率', emissionReduction: '8吨/年', cost: '2万元', paybackPeriod: '2年', priority: '中' },
  { id: 3, title: '尾水回收利用系统', description: '建设尾水回收利用系统，减少水资源消耗', emissionReduction: '5吨/年', cost: '8万元', paybackPeriod: '4年', priority: '中' }
])

// 排放趋势
const emissionTrends = reactive([
  { date: '1/1', value: 12.5 },
  { date: '1/2', value: 11.8 },
  { date: '1/3', value: 11.2 },
  { date: '1/4', value: 10.5 },
  { date: '1/5', value: 9.8 },
  { date: '1/6', value: 9.2 },
  { date: '1/7', value: 8.8 }
])

// 排放类型
const emissionTypes = reactive([
  { type: '饲料', percentage: '45%', color: '#ff4d4f' },
  { type: '能源', percentage: '30%', color: '#ffaa00' },
  { type: '运输', percentage: '15%', color: '#1890ff' },
  { type: '其他', percentage: '10%', color: '#00ff88' }
])

// 环保建议
const environmentalSuggestions = reactive([
  { id: 1, title: '恒兴惠州池塘养殖节能建议', description: '建议更换节能型增氧机，预计可减少能源消耗20%', time: '2小时前', priority: 'high' },
  { id: 2, title: '太二河源网箱养殖饲料优化建议', description: '建议使用高蛋白低排放饲料，提高饲料转化率', time: '4小时前', priority: 'medium' },
  { id: 3, title: '恒兴南沙工厂化养殖尾水回收建议', description: '建议建设尾水回收利用系统，减少水资源消耗', time: '6小时前', priority: 'medium' }
])

// 计算属性
const filteredMonitorings = computed(() => {
  let result = monitorings
  if (monitoringType.value !== 'all') {
    const typeMap = {
      'feed': '饲料',
      'energy': '能源',
      'transport': '运输'
    }
    result = result.filter(item => item.emissionType === typeMap[monitoringType.value])
  }
  return result
})

// 方法
const getStatusType = (status) => {
  const statusMap = {
    '正常': 'success',
    '预警': 'warning',
    '超标': 'danger'
  }
  return statusMap[status] || 'info'
}

const addMonitoring = () => {
  ElMessageBox.prompt('请输入监测名称', '添加监测', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
  }).then(({ value }) => {
    if (value) {
      ElMessage.success(`已添加监测: ${value}`)
    }
  })
}

const exportData = () => {
  ElMessage.success('数据导出成功')
}

const showSettings = () => {
  ElMessage.info('系统设置功能开发中...')
}

const refreshData = () => {
  ElMessage.success('数据已刷新')
}

const viewMonitoring = (monitoring) => {
  ElMessage.info(`查看监测详情: ${monitoring.location}`)
}

const analyzeMonitoring = (monitoring) => {
  ElMessage.success(`分析监测数据: ${monitoring.location}`)
}

const batchAnalyze = () => {
  ElMessage.success('批量分析已启动')
}

const exportMonitorings = () => {
  ElMessage.success('监测数据导出成功')
}

const shareMonitoring = () => {
  ElMessage.success('监测数据分享成功')
}

const refreshReductionPlans = () => {
  ElMessage.success('减排方案已刷新')
}

const viewPlan = (plan) => {
  ElMessage.info(`查看减排方案: ${plan.title}`)
}

const implementPlan = (plan) => {
  ElMessage.success(`实施减排方案: ${plan.title}`)
}

const refreshCarbonCredits = () => {
  ElMessage.success('碳信用数据已刷新')
}

const addSuggestion = () => {
  ElMessageBox.prompt('请输入环保建议', '添加环保建议', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
  }).then(({ value }) => {
    if (value) {
      ElMessage.success(`已添加环保建议: ${value}`)
    }
  })
}

const viewSuggestion = (suggestion) => {
  ElMessage.info(`查看环保建议: ${suggestion.title}`)
}

const applySuggestion = (suggestion) => {
  ElMessage.success(`应用环保建议: ${suggestion.title}`)
}

const saveSettings = () => {
  ElMessage.success('监测设置已保存')
}
</script>

<style scoped>
@import '@/styles/page-styles.scss';

/* 示范点信息样式 */
.demo-site-info {
  display: flex;
  gap: 8px;
  margin-bottom: 16px;
}

.demo-site-info .el-tag {
  font-size: 12px;
  padding: 4px 12px;
}

/* 碳足迹概览卡片 */
.carbon-stat {
  background: linear-gradient(135deg, rgba(0, 168, 232, 0.25), rgba(0, 100, 200, 0.35));
}

/* 布局调整 */
.carbon-grid {
  display: grid;
  grid-template-columns: 2fr 1fr;
  gap: 20px;
  margin-bottom: 20px;
}

/* 监测表格样式 */
.location-info {
  line-height: 1.4;
}

.location-name {
  color: #e0f7ff;
  font-weight: 500;
}

.location-type {
  color: rgba(160, 208, 255, 0.6);
  font-size: 11px;
}

.table-actions {
  display: flex;
  gap: 10px;
  margin-top: 20px;
  flex-wrap: wrap;
}

/* 减排方案样式 */
.reduction-plans {
  display: flex;
  flex-direction: column;
  gap: 15px;
}

.plan-item {
  background: rgba(0, 30, 60, 0.4);
  border: 1px solid rgba(0, 150, 255, 0.2);
  border-radius: 8px;
  padding: 15px;
  transition: all 0.3s;
}

.plan-item:hover {
  transform: translateY(-2px);
  border-color: rgba(0, 200, 255, 0.4);
}

.plan-item.高 {
  border-left: 4px solid #ff4d4f;
}

.plan-item.中 {
  border-left: 4px solid #ffaa00;
}

.plan-item.低 {
  border-left: 4px solid #1890ff;
}

.plan-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 10px;
}

.plan-title {
  color: #e0f7ff;
  font-size: 14px;
  font-weight: 600;
}

.plan-priority {
  font-size: 11px;
  padding: 2px 8px;
  border-radius: 3px;
  font-weight: 600;
  background: rgba(255, 77, 79, 0.2);
  color: #ff4d4f;
}

.plan-item.中 .plan-priority {
  background: rgba(255, 170, 0, 0.2);
  color: #ffaa00;
}

.plan-item.低 .plan-priority {
  background: rgba(24, 144, 255, 0.2);
  color: #1890ff;
}

.plan-content {
  margin-bottom: 10px;
}

.plan-desc {
  color: rgba(160, 208, 255, 0.7);
  font-size: 12px;
  line-height: 1.4;
  margin-bottom: 10px;
}

.plan-meta {
  display: flex;
  flex-wrap: wrap;
  gap: 10px;
  font-size: 11px;
  color: rgba(160, 208, 255, 0.6);
}

.plan-actions {
  display: flex;
  gap: 10px;
  justify-content: flex-end;
}

/* 排放趋势样式 */
.emission-trends {
  display: flex;
  flex-direction: column;
  gap: 20px;
}

.trend-item {
  margin-bottom: 15px;
}

.trend-label {
  color: #e0f7ff;
  font-size: 14px;
  font-weight: 600;
  margin-bottom: 10px;
}

.chart-bars {
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.bar-item {
  display: flex;
  align-items: center;
  gap: 10px;
}

.bar-label {
  color: #a0d0ff;
  font-size: 12px;
  width: 40px;
  text-align: left;
}

.bar-container {
  flex: 1;
  height: 8px;
  background: rgba(0, 40, 80, 0.4);
  border-radius: 4px;
  overflow: hidden;
}

.bar-fill {
  height: 100%;
  background: linear-gradient(90deg, #00a8e8, #00ffff);
  border-radius: 4px;
  transition: width 1s ease;
}

.bar-value {
  color: #00ffff;
  font-size: 12px;
  font-weight: 600;
  width: 60px;
  text-align: right;
}

.emission-types {
  display: flex;
  flex-direction: column;
  gap: 10px;
}

.type-item {
  margin-bottom: 5px;
}

.type-label {
  color: #a0d0ff;
  font-size: 12px;
  margin-bottom: 5px;
}

.type-percentage {
  color: #00ffff;
  font-size: 12px;
  font-weight: 600;
  margin-bottom: 5px;
}

.type-bar {
  margin-bottom: 10px;
}

/* 碳信用管理样式 */
.carbon-credits {
  display: flex;
  flex-direction: column;
  gap: 15px;
}

.credit-overview {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 10px;
  margin-bottom: 15px;
}

.credit-item {
  background: rgba(0, 40, 80, 0.4);
  border: 1px solid rgba(0, 150, 255, 0.2);
  border-radius: 8px;
  padding: 10px;
  text-align: center;
}

.credit-label {
  color: rgba(160, 208, 255, 0.6);
  font-size: 11px;
  margin-bottom: 5px;
}

.credit-value {
  color: #00ffff;
  font-size: 16px;
  font-weight: 600;
}

.credit-transactions {
  background: rgba(0, 30, 60, 0.4);
  border: 1px solid rgba(0, 150, 255, 0.2);
  border-radius: 8px;
  padding: 12px;
}

.transaction-item {
  margin-bottom: 10px;
}

.transaction-title {
  color: #e0f7ff;
  font-size: 14px;
  font-weight: 600;
  margin-bottom: 10px;
}

.transaction-content {
  color: rgba(160, 208, 255, 0.7);
  font-size: 12px;
  line-height: 1.4;
}

.transaction-content p {
  margin: 5px 0;
}

/* 环保建议样式 */
.suggestion-list {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.suggestion-item {
  display: flex;
  align-items: flex-start;
  gap: 12px;
  padding: 12px;
  background: rgba(0, 30, 60, 0.4);
  border-radius: 8px;
  border-left: 3px solid transparent;
  transition: all 0.3s;
}

.suggestion-item:hover {
  background: rgba(0, 168, 232, 0.1);
}

.suggestion-item.high {
  border-left-color: #ff4d4f;
}

.suggestion-item.medium {
  border-left-color: #ffaa00;
}

.suggestion-item.low {
  border-left-color: #1890ff;
}

.suggestion-icon {
  font-size: 18px;
  color: #ff4d4f;
  margin-top: 2px;
}

.suggestion-item.medium .suggestion-icon {
  color: #ffaa00;
}

.suggestion-item.low .suggestion-icon {
  color: #1890ff;
}

.suggestion-content {
  flex: 1;
}

.suggestion-title {
  color: #e0f7ff;
  font-size: 13px;
  font-weight: 600;
  margin-bottom: 4px;
}

.suggestion-desc {
  color: rgba(160, 208, 255, 0.7);
  font-size: 11px;
  margin-bottom: 4px;
  line-height: 1.4;
}

.suggestion-time {
  font-size: 10px;
  color: rgba(160, 208, 255, 0.5);
}

.suggestion-actions {
  flex-shrink: 0;
  margin-top: 2px;
}

/* 控制面板样式 */
.control-panel {
  background: rgba(0, 40, 80, 0.4);
  border: 1px solid rgba(0, 150, 255, 0.2);
  border-radius: 12px;
  padding: 20px;
  margin-top: 20px;
}

.panel-title {
  color: #00ffff;
  font-size: 16px;
  font-weight: 600;
  margin-bottom: 20px;
}

.panel-controls {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(200px, 1fr));
  gap: 20px;
  align-items: center;
}

.control-group {
  display: flex;
  flex-direction: column;
  gap: 10px;
}

.control-label {
  color: #a0d0ff;
  font-size: 14px;
  font-weight: 500;
}

/* 响应式调整 */
@media (max-width: 1200px) {
  .carbon-grid {
    grid-template-columns: 1fr;
  }

  .credit-overview {
    grid-template-columns: 1fr;
  }

  .panel-controls {
    grid-template-columns: repeat(2, 1fr);
  }
}

@media (max-width: 768px) {
  .table-actions {
    flex-direction: column;
  }

  .panel-controls {
    grid-template-columns: 1fr;
  }
}
</style>