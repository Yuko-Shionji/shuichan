<!-- src/views/intelligent-decision/BreedingSuggestion.vue -->
<template>
  <div class="page-container">
    <!-- 页面标题 -->
    <div class="page-header">
      <div class="header-content">
        <h1 class="page-title">智能养殖建议</h1>
        <p class="page-subtitle">根据养殖品种、环境条件和市场需求，提供个性化养殖方案</p>
      </div>
      <div class="header-actions">
        <el-button type="primary" :icon="Plus" @click="addBreedingPlan">添加养殖方案</el-button>
        <el-button type="success" :icon="Download" @click="exportSuggestions">导出建议</el-button>
        <el-button type="warning" :icon="Setting" @click="showSettings">设置</el-button>
        <el-button type="info" :icon="Refresh" @click="refreshData">刷新</el-button>
      </div>
    </div>

    <!-- 示范点信息 -->
    <div class="demo-site-info">
      <el-tag type="primary" effect="dark">恒兴示范点</el-tag>
      <el-tag type="success" effect="dark">太二示范点</el-tag>
    </div>

    <!-- 建议概览 -->
    <div class="stats-grid">
      <div class="stat-item breeding-stat">
        <div class="stat-icon">📋</div>
        <div class="stat-value">{{ totalPlans }}</div>
        <div class="stat-label">总养殖方案</div>
        <div class="stat-trend positive">+8</div>
      </div>
      <div class="stat-item breeding-stat">
        <div class="stat-icon">✅</div>
        <div class="stat-value">{{ implementedPlans }}%</div>
        <div class="stat-label">方案实施率</div>
        <div class="stat-trend positive">+5.2%</div>
      </div>
      <div class="stat-item breeding-stat">
        <div class="stat-icon">📈</div>
        <div class="stat-value">{{ avgYieldIncrease }}%</div>
        <div class="stat-label">平均增产率</div>
        <div class="stat-trend positive">+3.5%</div>
      </div>
      <div class="stat-item breeding-stat">
        <div class="stat-icon">💰</div>
        <div class="stat-value">{{ avgProfitIncrease }}%</div>
        <div class="stat-label">平均增收率</div>
        <div class="stat-trend positive">+4.8%</div>
      </div>
    </div>

    <!-- 主要内容区域 -->
    <div class="content-grid breeding-grid">
      <!-- 左侧：养殖方案管理 -->
      <div class="left-column">
        <div class="tech-card">
          <div class="card-header">
            <h3>养殖方案管理</h3>
            <div class="card-actions">
              <el-input v-model="planSearch" placeholder="搜索方案..." size="small" style="width: 180px;" clearable>
                <template #prefix>
                  <el-icon><Search /></el-icon>
                </template>
              </el-input>
              <el-select v-model="planType" size="small" style="width: 120px;">
                <el-option label="全部类型" value="all" />
                <el-option label="鱼苗养殖" value="seed" />
                <el-option label="成鱼养殖" value="adult" />
                <el-option label="特种养殖" value="special" />
              </el-select>
            </div>
          </div>
          <div class="card-body">
            <div class="plan-table">
              <el-table :data="filteredPlans" class="data-table" style="width: 100%" stripe>
                <el-table-column type="selection" width="55" />
                <el-table-column prop="id" label="方案ID" width="120" />
                <el-table-column prop="name" label="方案名称" width="200">
                  <template #default="scope">
                    <div class="plan-name">
                      <div class="name-text">{{ scope.row.name }}</div>
                      <div class="name-type">{{ scope.row.type }}</div>
                    </div>
                  </template>
                </el-table-column>
                <el-table-column prop="status" label="状态" width="100">
                  <template #default="scope">
                    <el-tag :type="getStatusType(scope.row.status)">{{ scope.row.status }}</el-tag>
                  </template>
                </el-table-column>
                <el-table-column prop="breedingType" label="养殖类型" width="120" />
                <el-table-column prop="expectedYield" label="预计产量" width="120" />
                <el-table-column prop="expectedProfit" label="预计收益" width="120" />
                <el-table-column label="操作" width="150" fixed="right">
                  <template #default="scope">
                    <el-button size="small" @click="viewPlan(scope.row)">详情</el-button>
                    <el-button size="small" type="primary" @click="implementPlan(scope.row)">实施</el-button>
                  </template>
                </el-table-column>
              </el-table>
            </div>

            <div class="table-actions">
              <el-button type="primary" :icon="Plus" @click="batchImplement">批量实施</el-button>
              <el-button type="success" :icon="Download" @click="exportPlans">导出方案</el-button>
              <el-button type="warning" :icon="Share" @click="sharePlan">分享</el-button>
            </div>
          </div>
        </div>

        <!-- 方案实施历史 -->
        <div class="tech-card">
          <div class="card-header">
            <h3>方案实施历史</h3>
            <div class="card-actions">
              <el-button type="text" :icon="Refresh" @click="refreshImplementationHistory">刷新</el-button>
            </div>
          </div>
          <div class="card-body">
            <div class="implementation-history">
              <div v-for="history in implementationHistory" :key="history.id" class="history-item">
                <div class="history-header">
                  <div class="history-title">{{ history.title }}</div>
                  <div class="history-status" :class="history.status">{{ history.status }}</div>
                </div>
                <div class="history-details">
                  <div class="detail-item">
                    <span class="detail-label">实施时间:</span>
                    <span class="detail-value">{{ history.implementationTime }}</span>
                  </div>
                  <div class="detail-item">
                    <span class="detail-label">养殖类型:</span>
                    <span class="detail-value">{{ history.breedingType }}</span>
                  </div>
                  <div class="detail-item">
                    <span class="detail-label">实际产量:</span>
                    <span class="detail-value">{{ history.actualYield }}</span>
                  </div>
                  <div class="detail-item">
                    <span class="detail-label">实际收益:</span>
                    <span class="detail-value">{{ history.actualProfit }}</span>
                  </div>
                </div>
                <div class="history-actions">
                  <el-button size="small" @click="viewImplementationResult(history)">查看结果</el-button>
                  <el-button size="small" type="primary" @click="reimplement(history)">重新实施</el-button>
                </div>
              </div>
            </div>
          </div>
        </div>
      </div>

      <!-- 右侧：智能建议与市场分析 -->
      <div class="right-column">
        <!-- 智能建议 -->
        <div class="tech-card">
          <div class="card-header">
            <h3>智能建议</h3>
            <div class="card-actions">
              <el-select v-model="suggestionType" size="small" style="width: 140px;">
                <el-option label="全部建议" value="all" />
                <el-option label="水质管理" value="water" />
                <el-option label="饲料管理" value="feed" />
                <el-option label="疾病预防" value="disease" />
              </el-select>
            </div>
          </div>
          <div class="card-body">
            <div class="suggestion-list">
              <div v-for="suggestion in suggestions" :key="suggestion.id" class="suggestion-item" :class="suggestion.priority">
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
                  <div class="suggestion-meta">
                    <span class="suggestion-time">{{ suggestion.time }}</span>
                    <span class="suggestion-location">{{ suggestion.location }}</span>
                  </div>
                </div>
                <div class="suggestion-actions">
                  <el-button size="small" @click="viewSuggestion(suggestion)">查看</el-button>
                  <el-button size="small" type="primary" @click="applySuggestion(suggestion)">应用</el-button>
                </div>
              </div>
            </div>
          </div>
        </div>

        <!-- 市场分析 -->
        <div class="tech-card">
          <div class="card-header">
            <h3>市场分析</h3>
            <div class="card-actions">
              <el-button type="text" :icon="Refresh" @click="refreshMarketAnalysis">刷新</el-button>
            </div>
          </div>
          <div class="card-body">
            <div class="market-analysis">
              <div class="market-trends">
                <div class="trend-item">
                  <div class="trend-label">草鱼价格趋势</div>
                  <div class="trend-chart">
                    <div class="chart-bars">
                      <div v-for="item in grassCarpPrices" :key="item.month" class="bar-item">
                        <div class="bar-label">{{ item.month }}</div>
                        <div class="bar-container">
                          <div class="bar-fill" :style="{ width: item.price + '%' }"></div>
                        </div>
                        <div class="bar-value">{{ item.price }}元</div>
                      </div>
                    </div>
                  </div>
                </div>
              </div>
              <div class="market-opportunities">
                <div class="opportunity-item">
                  <div class="opportunity-title">市场机会</div>
                  <div class="opportunity-content">
                    <p>1. 草鱼价格预计在未来3个月上涨15%</p>
                    <p>2. 特种水产品需求增加，建议扩大养殖规模</p>
                    <p>3. 有机水产品市场前景广阔，建议发展有机养殖</p>
                  </div>
                </div>
              </div>
            </div>
          </div>
        </div>

        <!-- 养殖技术指南 -->
        <div class="tech-card">
          <div class="card-header">
            <h3>养殖技术指南</h3>
            <div class="card-actions">
              <el-button type="danger" size="small" :icon="Warning" @click="viewAllGuides">查看全部</el-button>
            </div>
          </div>
          <div class="card-body">
            <div class="guide-list">
              <div v-for="guide in guides" :key="guide.id" class="guide-item">
                <div class="guide-icon">{{ guide.icon }}</div>
                <div class="guide-content">
                  <div class="guide-title">{{ guide.title }}</div>
                  <div class="guide-desc">{{ guide.description }}</div>
                </div>
                <div class="guide-actions">
                  <el-button size="small" @click="viewGuide(guide)">查看</el-button>
                </div>
              </div>
            </div>
          </div>
        </div>
      </div>
    </div>

    <!-- 控制面板 -->
    <div class="control-panel">
      <div class="panel-title">建议设置</div>
      <div class="panel-controls">
        <div class="control-group">
          <div class="control-label">建议频率</div>
          <el-select v-model="suggestionFrequency" size="small" style="width: 140px;">
            <el-option label="每天" value="daily" />
            <el-option label="每周" value="weekly" />
            <el-option label="每月" value="monthly" />
          </el-select>
        </div>
        <div class="control-group">
          <div class="control-label">建议类型</div>
          <el-select v-model="suggestionCategory" size="small" style="width: 140px;">
            <el-option label="全部类型" value="all" />
            <el-option label="水质管理" value="water" />
            <el-option label="饲料管理" value="feed" />
            <el-option label="疾病预防" value="disease" />
          </el-select>
        </div>
        <div class="control-group">
          <div class="control-label">自动应用</div>
          <el-switch v-model="autoApply" active-text="开启" inactive-text="关闭" />
        </div>
        <div class="control-group">
          <div class="control-label">通知方式</div>
          <el-select v-model="notificationMethod" size="small" style="width: 140px;">
            <el-option label="邮件" value="email" />
            <el-option label="短信" value="sms" />
            <el-option label="系统消息" value="system" />
          </el-select>
        </div>
        <el-button type="primary" :icon="Setting" @click="saveSettings">保存设置</el-button>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted, onUnmounted } from 'vue'
import {
  Plus, Download, Setting, Refresh, Search, Share,
  Warning, WarningFilled, InfoFilled
} from '@element-plus/icons-vue'
import { ElMessage, ElMessageBox } from 'element-plus'

// 数据
const planSearch = ref('')
const planType = ref('all')
const suggestionType = ref('all')
const suggestionFrequency = ref('weekly')
const suggestionCategory = ref('all')
const autoApply = ref(false)
const notificationMethod = ref('system')
const totalPlans = ref(32)
const implementedPlans = ref(85)
const avgYieldIncrease = ref(12.5)
const avgProfitIncrease = ref(15.8)

// 养殖方案数据
const plans = reactive([
  { id: 'BP-001', name: '恒兴惠州草鱼养殖方案', type: '成鱼养殖', status: '已实施', breedingType: '池塘养殖', expectedYield: '5000kg', expectedProfit: '15万元' },
  { id: 'BP-002', name: '太二河源罗非鱼养殖方案', type: '成鱼养殖', status: '已实施', breedingType: '网箱养殖', expectedYield: '8000kg', expectedProfit: '24万元' },
  { id: 'BP-003', name: '恒兴南沙南美白对虾养殖方案', type: '特种养殖', status: '实施中', breedingType: '工厂化养殖', expectedYield: '3000kg', expectedProfit: '30万元' },
  { id: 'BP-004', name: '太二河源鲈鱼养殖方案', type: '特种养殖', status: '待实施', breedingType: '网箱养殖', expectedYield: '4000kg', expectedProfit: '28万元' },
  { id: 'BP-005', name: '恒兴惠州鲤鱼养殖方案', type: '成鱼养殖', status: '待实施', breedingType: '池塘养殖', expectedYield: '6000kg', expectedProfit: '18万元' },
  { id: 'BP-006', name: '太二河源泥鳅养殖方案', type: '特种养殖', status: '已实施', breedingType: '稻田养殖', expectedYield: '2000kg', expectedProfit: '20万元' }
])

// 方案实施历史
const implementationHistory = reactive([
  { id: 1, title: '恒兴惠州草鱼养殖方案', status: '成功', implementationTime: '2024-01-10', breedingType: '池塘养殖', actualYield: '5200kg', actualProfit: '16万元' },
  { id: 2, title: '太二河源罗非鱼养殖方案', status: '成功', implementationTime: '2024-01-08', breedingType: '网箱养殖', actualYield: '8500kg', actualProfit: '26万元' },
  { id: 3, title: '恒兴南沙南美白对虾养殖方案', status: '进行中', implementationTime: '2024-01-05', breedingType: '工厂化养殖', actualYield: '1500kg', actualProfit: '15万元' }
])

// 智能建议
const suggestions = reactive([
  { id: 1, title: '恒兴惠州池塘水质优化建议', description: '建议增加曝气设备，提高溶解氧含量，改善水质环境', time: '2小时前', location: '恒兴惠州海域', priority: 'high' },
  { id: 2, title: '太二河源网箱养殖密度调整建议', description: '建议降低养殖密度，每立方米水体不超过15kg，减少疾病发生', time: '4小时前', location: '太二河源海域', priority: 'medium' },
  { id: 3, title: '恒兴南沙工厂化养殖饲料优化建议', description: '建议使用高蛋白饲料，提高饲料转化率，增加产量', time: '6小时前', location: '恒兴南沙海域', priority: 'medium' }
])

// 草鱼价格趋势
const grassCarpPrices = reactive([
  { month: '1月', price: 12 },
  { month: '2月', price: 13 },
  { month: '3月', price: 14 },
  { month: '4月', price: 15 },
  { month: '5月', price: 16 },
  { month: '6月', price: 18 }
])

// 养殖技术指南
const guides = reactive([
  { id: 1, title: '草鱼池塘养殖技术', description: '详细介绍草鱼池塘养殖的水质管理、饲料投喂、疾病预防等技术', icon: '🐟' },
  { id: 2, title: '罗非鱼网箱养殖技术', description: '详细介绍罗非鱼网箱养殖的网箱设置、养殖密度、日常管理等技术', icon: '📦' },
  { id: 3, title: '南美白对虾工厂化养殖技术', description: '详细介绍南美白对虾工厂化养殖的水质控制、饲料管理、疾病防治等技术', icon: '🏭' }
])

// 计算属性
const filteredPlans = computed(() => {
  let result = plans
  if (planSearch.value) {
    result = result.filter(item =>
        item.name.toLowerCase().includes(planSearch.value.toLowerCase()) ||
        item.type.toLowerCase().includes(planSearch.value.toLowerCase())
    )
  }
  if (planType.value !== 'all') {
    const typeMap = {
      'seed': '鱼苗养殖',
      'adult': '成鱼养殖',
      'special': '特种养殖'
    }
    result = result.filter(item => item.type === typeMap[planType.value])
  }
  return result
})

// 方法
const getStatusType = (status) => {
  const statusMap = {
    '已实施': 'success',
    '实施中': 'warning',
    '待实施': 'info'
  }
  return statusMap[status] || 'info'
}

const addBreedingPlan = () => {
  ElMessageBox.prompt('请输入养殖方案名称', '添加养殖方案', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
  }).then(({ value }) => {
    if (value) {
      ElMessage.success(`已添加养殖方案: ${value}`)
    }
  })
}

const exportSuggestions = () => {
  ElMessage.success('智能建议导出成功')
}

const showSettings = () => {
  ElMessage.info('系统设置功能开发中...')
}

const refreshData = () => {
  ElMessage.success('数据已刷新')
}

const viewPlan = (plan) => {
  ElMessage.info(`查看养殖方案详情: ${plan.name}`)
}

const implementPlan = (plan) => {
  ElMessage.success(`开始实施养殖方案: ${plan.name}`)
}

const batchImplement = () => {
  ElMessage.success('批量实施已启动')
}

const exportPlans = () => {
  ElMessage.success('养殖方案导出成功')
}

const sharePlan = () => {
  ElMessage.success('养殖方案分享成功')
}

const refreshImplementationHistory = () => {
  ElMessage.success('实施历史已刷新')
}

const viewImplementationResult = (history) => {
  ElMessage.info(`查看实施结果: ${history.title}`)
}

const reimplement = (history) => {
  ElMessage.success(`重新实施: ${history.title}`)
}

const viewSuggestion = (suggestion) => {
  ElMessage.info(`查看智能建议: ${suggestion.title}`)
}

const applySuggestion = (suggestion) => {
  ElMessage.success(`应用智能建议: ${suggestion.title}`)
}

const refreshMarketAnalysis = () => {
  ElMessage.success('市场分析已刷新')
}

const viewAllGuides = () => {
  ElMessage.info('查看全部养殖技术指南')
}

const viewGuide = (guide) => {
  ElMessage.info(`查看养殖技术指南: ${guide.title}`)
}

const saveSettings = () => {
  ElMessage.success('建议设置已保存')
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

/* 建议概览卡片 */
.breeding-stat {
  background: linear-gradient(135deg, rgba(0, 168, 232, 0.25), rgba(0, 100, 200, 0.35));
}

/* 布局调整 */
.breeding-grid {
  display: grid;
  grid-template-columns: 2fr 1fr;
  gap: 20px;
  margin-bottom: 20px;
}

/* 方案表格样式 */
.plan-name {
  line-height: 1.4;
}

.name-text {
  color: #e0f7ff;
  font-weight: 500;
}

.name-type {
  color: rgba(160, 208, 255, 0.6);
  font-size: 11px;
}

.table-actions {
  display: flex;
  gap: 10px;
  margin-top: 20px;
  flex-wrap: wrap;
}

/* 实施历史样式 */
.implementation-history {
  display: flex;
  flex-direction: column;
  gap: 15px;
}

.history-item {
  background: rgba(0, 30, 60, 0.4);
  border: 1px solid rgba(0, 150, 255, 0.2);
  border-radius: 8px;
  padding: 15px;
  transition: all 0.3s;
}

.history-item:hover {
  transform: translateY(-2px);
  border-color: rgba(0, 200, 255, 0.4);
}

.history-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 10px;
}

.history-title {
  color: #e0f7ff;
  font-size: 14px;
  font-weight: 600;
}

.history-status {
  font-size: 11px;
  padding: 2px 8px;
  border-radius: 3px;
  font-weight: 600;
}

.history-status.已实施 {
  background: rgba(0, 255, 136, 0.2);
  color: #00ff88;
}

.history-status.实施中 {
  background: rgba(255, 170, 0, 0.2);
  color: #ffaa00;
}

.history-status.待实施 {
  background: rgba(160, 208, 255, 0.2);
  color: #a0d0ff;
}

.history-details {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(120px, 1fr));
  gap: 10px;
  margin-bottom: 10px;
}

.history-details .detail-item {
  display: flex;
  flex-direction: column;
}

.history-details .detail-label {
  color: rgba(160, 208, 255, 0.6);
  font-size: 11px;
  margin-bottom: 2px;
}

.history-details .detail-value {
  color: #a0d0ff;
  font-size: 12px;
  font-weight: 600;
}

.history-actions {
  display: flex;
  gap: 10px;
  justify-content: flex-end;
}

/* 智能建议样式 */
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

.suggestion-meta {
  display: flex;
  gap: 10px;
  font-size: 10px;
  color: rgba(160, 208, 255, 0.5);
}

.suggestion-actions {
  flex-shrink: 0;
  margin-top: 2px;
}

/* 市场分析样式 */
.market-analysis {
  display: flex;
  flex-direction: column;
  gap: 15px;
}

.market-trends {
  margin-bottom: 10px;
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
  width: 50px;
  text-align: right;
}

.market-opportunities {
  background: rgba(0, 30, 60, 0.4);
  border: 1px solid rgba(0, 150, 255, 0.2);
  border-radius: 8px;
  padding: 12px;
}

.opportunity-title {
  color: #e0f7ff;
  font-size: 14px;
  font-weight: 600;
  margin-bottom: 10px;
}

.opportunity-content {
  color: rgba(160, 208, 255, 0.7);
  font-size: 12px;
  line-height: 1.4;
}

.opportunity-content p {
  margin: 5px 0;
}

/* 养殖技术指南样式 */
.guide-list {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.guide-item {
  display: flex;
  align-items: flex-start;
  gap: 12px;
  padding: 12px;
  background: rgba(0, 30, 60, 0.4);
  border-radius: 8px;
  transition: all 0.3s;
}

.guide-item:hover {
  background: rgba(0, 168, 232, 0.1);
}

.guide-icon {
  font-size: 24px;
  margin-top: 2px;
}

.guide-content {
  flex: 1;
}

.guide-title {
  color: #e0f7ff;
  font-size: 13px;
  font-weight: 600;
  margin-bottom: 4px;
}

.guide-desc {
  color: rgba(160, 208, 255, 0.7);
  font-size: 11px;
  line-height: 1.4;
}

.guide-actions {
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
  .breeding-grid {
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