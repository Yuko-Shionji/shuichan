<template>
  <div class="page-container">
    <!-- 页面标题 -->
    <div class="page-header">
      <div class="header-content">
        <h1 class="page-title">公众服务大屏</h1>
        <p class="page-subtitle">信息公开，服务公众，共建透明海洋养殖环境</p>
      </div>
      <div class="header-actions">
        <el-button type="primary" :icon="Refresh" @click="refreshData">刷新数据</el-button>
        <el-button type="info" :icon="Setting" @click="showSettings">显示设置</el-button>
        <el-button type="success" :icon="Download" @click="exportData">导出数据</el-button>
        <el-button type="warning" :icon="FullScreen" @click="toggleFullscreen">全屏展示</el-button>
      </div>
       <div class="actions-mobile">
          <el-button type="primary" :icon="Refresh" circle @click="refreshData" />
          <el-button type="info" :icon="Setting" circle @click="showSettings" />
          <el-button type="success" :icon="Download" circle @click="exportData" />
          <el-button type="warning" :icon="FullScreen" circle @click="toggleFullscreen" />
        </div>
    </div>

    <!-- 核心指标概览 -->
    <div class="stats-grid">
      <div class="stat-item public-stat">
        <div class="stat-icon">🌊</div>
        <div class="stat-value">86%</div>
        <div class="stat-label">开放海域</div>
        <div class="stat-trend positive">+2.5%</div>
      </div>
      <div class="stat-item public-stat">
        <div class="stat-icon">💧</div>
        <div class="stat-value">92%</div>
        <div class="stat-label">水质达标率</div>
        <div class="stat-trend positive">+3.8%</div>
      </div>
      <div class="stat-item public-stat">
        <div class="stat-icon">📞</div>
        <div class="stat-value">98%</div>
        <div class="stat-label">投诉处理率</div>
        <div class="stat-trend positive">+1.2%</div>
      </div>
      <div class="stat-item public-stat">
        <div class="stat-icon">🏷️</div>
        <div class="stat-value">12,450</div>
        <div class="stat-label">可溯源产品</div>
        <div class="stat-trend positive">+1,280</div>
      </div>
    </div>

    <!-- 主要内容区域 -->
    <div class="content-grid public-grid">
      <!-- 左侧：公众关注热点 -->
      <div class="left-column">
        <div class="tech-card">
          <div class="card-header">
            <h3>公众关心热点</h3>
            <div class="card-actions">
              <el-select v-model="hotspotType" size="small" style="width: 140px;">
                <el-option label="本周热点" value="week" />
                <el-option label="本月热点" value="month" />
                <el-option label="本季热点" value="quarter" />
                <el-option label="年度热点" value="year" />
              </el-select>
            </div>
          </div>
          <div class="card-body">
            <div class="hotspot-container">
              <div class="hotspot-header">
                <div class="hotspot-title">宁德市海域热点关注</div>
                <div class="hotspot-time">更新于: {{ currentTime }}</div>
              </div>

              <div class="word-cloud">
                <div v-for="(word, index) in hotWords" :key="index"
                     class="word-item"
                     :style="{
                       fontSize: word.size + 'px',
                       color: word.color,
                       opacity: word.opacity,
                       left: word.x + '%',
                       top: word.y + '%'
                     }"
                     :class="{ highlight: word.highlight }">
                  {{ word.text }}
                </div>
              </div>

              <div class="hotspot-list">
                <div v-for="item in hotspotList" :key="item.id" class="hotspot-item">
                  <div class="hotspot-rank">{{ item.rank }}</div>
                  <div class="hotspot-content">
                    <div class="hotspot-topic">{{ item.topic }}</div>
                    <div class="hotspot-tags">
                      <el-tag v-for="tag in item.tags" :key="tag" size="small" :type="getTagType(tag)">
                        {{ tag }}
                      </el-tag>
                    </div>
                    <div class="hotspot-desc">{{ item.desc }}</div>
                    <div class="hotspot-meta">
                      <span class="meta-item">📊 关注度: {{ item.attention }}</span>
                      <span class="meta-item">📅 更新时间: {{ item.updateTime }}</span>
                    </div>
                  </div>
                </div>
              </div>
            </div>
          </div>
        </div>

        <!-- 政策解读 -->
        <div class="tech-card">
          <div class="card-header">
            <h3>政策解读专栏</h3>
            <div class="card-actions">
              <el-button type="text" :icon="More" @click="viewMorePolicies">查看更多</el-button>
            </div>
          </div>
          <div class="card-body">
            <div class="policy-carousel">
              <div class="policy-item active">
                <div class="policy-header">
                  <div class="policy-title">《海洋养殖绿色发展指导意见》</div>
                  <div class="policy-date">2024-01-10</div>
                </div>
                <div class="policy-content">
                  <div class="policy-points">
                    <div class="policy-point">✅ 推动生态养殖模式创新</div>
                    <div class="policy-point">✅ 加强养殖水域环境监测</div>
                    <div class="policy-point">✅ 推广智能化养殖技术</div>
                    <div class="policy-point">✅ 完善产品质量追溯体系</div>
                  </div>
                  <div class="policy-summary">
                    核心要点：促进海洋养殖业绿色、智能、可持续发展，保障水产品质量安全。
                  </div>
                </div>
              </div>
            </div>

            <div class="policy-links">
              <div class="link-item">
                <el-icon><Document /></el-icon>
                <span>养殖水域滩涂规划（2024-2030）</span>
              </div>
              <div class="link-item">
                <el-icon><Document /></el-icon>
                <span>水产品质量安全管理办法</span>
              </div>
              <div class="link-item">
                <el-icon><Document /></el-icon>
                <span>海洋生态环境保护条例</span>
              </div>
            </div>
          </div>
        </div>
      </div>

      <!-- 右侧：信息公开与服务 -->
      <div class="right-column">
        <!-- 信息公开 -->
        <div class="tech-card">
          <div class="card-header">
            <h3>近期政策公告</h3>
            <div class="card-actions">
              <el-button type="text" :icon="Bell" @click="subscribeNotice">订阅通知</el-button>
            </div>
          </div>
          <div class="card-body">
            <div class="notice-table">
              <el-table :data="notices" class="data-table" style="width: 100%" stripe>
                <el-table-column prop="title" label="标题" min-width="200">
                  <template #default="scope">
                    <div class="notice-title">
                      <el-icon v-if="scope.row.important" style="color: #ff4d4f; margin-right: 4px;">
                        <Warning />
                      </el-icon>
                      {{ scope.row.title }}
                    </div>
                  </template>
                </el-table-column>
                <el-table-column prop="department" label="发布部门" width="120">
                  <template #default="scope">
                    <el-tag size="small" :type="getDeptTag(scope.row.department)">
                      {{ scope.row.department }}
                    </el-tag>
                  </template>
                </el-table-column>
                <el-table-column prop="date" label="发布日期" width="100">
                  <template #default="scope">
                    <div class="notice-date">{{ scope.row.date }}</div>
                  </template>
                </el-table-column>
                <el-table-column label="操作" width="80" fixed="right">
                  <template #default="scope">
                    <el-button type="text" size="small" @click="viewNotice(scope.row)">查看</el-button>
                  </template>
                </el-table-column>
              </el-table>
            </div>
          </div>
        </div>

        <!-- 公众服务 -->
        <div class="tech-card">
          <div class="card-header">
            <h3>公众服务</h3>
            <div class="card-actions">
              <el-button type="text" :icon="Service" @click="showAllServices">全部服务</el-button>
            </div>
          </div>
          <div class="card-body">
            <div class="service-grid">
              <div class="service-item" @click="openService('水质查询')">
                <div class="service-icon">💧</div>
                <div class="service-content">
                  <div class="service-title">水质查询</div>
                  <div class="service-desc">实时查询养殖海域水质状况</div>
                </div>
              </div>
              <div class="service-item" @click="openService('产品溯源')">
                <div class="service-icon">🏷️</div>
                <div class="service-content">
                  <div class="service-title">产品溯源</div>
                  <div class="service-desc">查询水产品来源和检测报告</div>
                </div>
              </div>
              <div class="service-item" @click="openService('投诉建议')">
                <div class="service-icon">📝</div>
                <div class="service-content">
                  <div class="service-title">投诉建议</div>
                  <div class="service-desc">提交意见和建议</div>
                </div>
              </div>
              <div class="service-item" @click="openService('养殖许可')">
                <div class="service-icon">📋</div>
                <div class="service-content">
                  <div class="service-title">养殖许可</div>
                  <div class="service-desc">在线申请养殖许可</div>
                </div>
              </div>
              <div class="service-item" @click="openService('技术指导')">
                <div class="service-icon">👨‍🌾</div>
                <div class="service-content">
                  <div class="service-title">技术指导</div>
                  <div class="service-desc">获取养殖技术指导</div>
                </div>
              </div>
              <div class="service-item" @click="openService('市场信息')">
                <div class="service-icon">📈</div>
                <div class="service-content">
                  <div class="service-title">市场信息</div>
                  <div class="service-desc">查看水产品市场价格</div>
                </div>
              </div>
            </div>

            <div class="service-stats">
              <div class="stat-item">
                <div class="stat-label">服务满意度</div>
                <div class="stat-value success">94.5%</div>
              </div>
              <div class="stat-item">
                <div class="stat-label">平均响应时间</div>
                <div class="stat-value">2.3小时</div>
              </div>
              <div class="stat-item">
                <div class="stat-label">累计服务次数</div>
                <div class="stat-value">12,850次</div>
              </div>
            </div>
          </div>
        </div>

        <!-- 数据可视化 -->
        <div class="tech-card">
          <div class="card-header">
            <h3>环境质量监测</h3>
            <div class="card-actions">
              <el-select v-model="envPeriod" size="small" style="width: 120px;">
                <el-option label="实时" value="realtime" />
                <el-option label="近7天" value="7" />
                <el-option label="近30天" value="30" />
              </el-select>
            </div>
          </div>
          <div class="card-body">
            <div class="env-monitor">
              <div class="env-header">
                <div class="env-title">养殖海域环境质量</div>
                <div class="env-status">
                  <el-tag type="success" size="small">总体优良</el-tag>
                </div>
              </div>

              <div class="env-gauges">
                <div class="gauge-item">
                  <div class="gauge-title">溶解氧</div>
                  <div class="gauge-container">
                    <div class="gauge-bar" :style="{ width: '85%' }">
                      <div class="gauge-value">6.8mg/L</div>
                    </div>
                  </div>
                  <div class="gauge-range">标准: 5-8mg/L</div>
                </div>
                <div class="gauge-item">
                  <div class="gauge-title">氨氮</div>
                  <div class="gauge-container">
                    <div class="gauge-bar" :style="{ width: '35%' }">
                      <div class="gauge-value">0.12mg/L</div>
                    </div>
                  </div>
                  <div class="gauge-range">标准: <0.3mg/L</div>
                </div>
                <div class="gauge-item">
                  <div class="gauge-title">pH值</div>
                  <div class="gauge-container">
                    <div class="gauge-bar" :style="{ width: '70%' }">
                      <div class="gauge-value">7.6</div>
                    </div>
                  </div>
                  <div class="gauge-range">标准: 7.0-8.5</div>
                </div>
                <div class="gauge-item">
                  <div class="gauge-title">透明度</div>
                  <div class="gauge-container">
                    <div class="gauge-bar" :style="{ width: '78%' }">
                      <div class="gauge-value">1.2m</div>
                    </div>
                  </div>
                  <div class="gauge-range">标准: >0.8m</div>
                </div>
              </div>

              <div class="env-summary">
                <div class="summary-item">
                  <div class="summary-label">监测点位</div>
                  <div class="summary-value">42个</div>
                </div>
                <div class="summary-item">
                  <div class="summary-label">达标率</div>
                  <div class="summary-value success">92%</div>
                </div>
                <div class="summary-item">
                  <div class="summary-label">更新频率</div>
                  <div class="summary-value">每2小时</div>
                </div>
              </div>
            </div>
          </div>
        </div>
      </div>
    </div>

    <!-- 控制面板 -->
    <div class="control-panel">
      <div class="panel-title">公众服务设置</div>
      <div class="panel-controls">
        <div class="control-group">
          <div class="control-label">数据更新频率</div>
          <el-select v-model="updateFrequency" size="small" style="width: 120px;">
            <el-option label="实时(10min)" value="10" />
            <el-option label="标准(1h)" value="60" />
            <el-option label="每日" value="1440" />
          </el-select>
        </div>
        <div class="control-group">
          <div class="control-label">信息公开级别</div>
          <el-select v-model="infoLevel" size="small" style="width: 120px;">
            <el-option label="全部公开" value="all" />
            <el-option label="部分公开" value="partial" />
            <el-option label="基础公开" value="basic" />
          </el-select>
        </div>
        <div class="control-group">
          <div class="control-label">自动推送</div>
          <el-switch v-model="autoPush" active-text="开启" inactive-text="关闭" />
        </div>
        <div class="control-group">
          <div class="control-label">投诉响应时限</div>
          <el-select v-model="responseLimit" size="small" style="width: 120px;">
            <el-option label="24小时内" value="24" />
            <el-option label="48小时内" value="48" />
            <el-option label="72小时内" value="72" />
          </el-select>
        </div>
        <el-button type="primary" :icon="Setting" @click="saveSettings">保存设置</el-button>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted, onUnmounted } from 'vue'
import { Refresh, Setting, Download, FullScreen, More, Bell, Service, Document, Warning } from '@element-plus/icons-vue'
import { ElMessage } from 'element-plus'

// 数据
const hotspotType = ref('week')
const envPeriod = ref('realtime')
const updateFrequency = ref('60')
const infoLevel = ref('all')
const autoPush = ref(true)
const responseLimit = ref('24')
const currentTime = ref('')

// 热词数据
const hotWords = reactive([
  { text: '水质安全', size: 28, color: '#00ffff', opacity: 1, x: 20, y: 15, highlight: true },
  { text: '养殖环境', size: 24, color: '#00a8e8', opacity: 0.9, x: 65, y: 25, highlight: false },
  { text: '产品溯源', size: 22, color: '#ffaa00', opacity: 0.85, x: 35, y: 50, highlight: false },
  { text: '政策支持', size: 20, color: '#52c41a', opacity: 0.8, x: 75, y: 40, highlight: false },
  { text: '投诉处理', size: 18, color: '#ff4d4f', opacity: 0.75, x: 25, y: 70, highlight: true },
  { text: '养殖技术', size: 16, color: '#00ff88', opacity: 0.7, x: 50, y: 65, highlight: false },
  { text: '市场信息', size: 14, color: '#a0d0ff', opacity: 0.65, x: 80, y: 75, highlight: false }
])

// 热点列表
const hotspotList = reactive([
  { id: 1, rank: 1, topic: '养殖海域水质监测结果公开', tags: ['水质', '监测', '公开'], desc: '公众对养殖海域水质监测结果的透明度提出更高要求', attention: '92%', updateTime: '2024-01-15' },
  { id: 2, rank: 2, topic: '水产品质量追溯体系建设', tags: ['溯源', '质量', '安全'], desc: '关注水产品从养殖到销售的全过程可追溯性', attention: '88%', updateTime: '2024-01-14' },
  { id: 3, rank: 3, topic: '养殖环保设施建设进展', tags: ['环保', '设施', '建设'], desc: '关注养殖环保设施的建设进度和效果评估', attention: '85%', updateTime: '2024-01-13' },
  { id: 4, rank: 4, topic: '养殖技术培训与指导', tags: ['技术', '培训', '指导'], desc: '希望获得更多科学养殖技术培训机会', attention: '82%', updateTime: '2024-01-12' }
])

// 公告数据
const notices = reactive([
  { id: 1, title: '关于开展养殖海域春季环境监测的通知', department: '环保局', date: '2024-01-15', important: true },
  { id: 2, title: '关于规范养殖用药使用的指导意见', department: '农业农村局', date: '2024-01-14', important: true },
  { id: 3, title: '养殖产品溯源标识管理办法（试行）', department: '市场监管局', date: '2024-01-13', important: false },
  { id: 4, title: '2024年养殖技术培训班报名通知', department: '水产技术站', date: '2024-01-12', important: false },
  { id: 5, title: '关于公开养殖环境监测数据的公告', department: '信息公开办', date: '2024-01-11', important: true }
])

// 计算属性
const getTagType = (tag) => {
  const tagMap = {
    '水质': 'primary',
    '监测': 'success',
    '公开': 'warning',
    '溯源': 'danger',
    '质量': 'info',
    '安全': 'success',
    '环保': 'primary',
    '设施': 'warning',
    '建设': 'info',
    '技术': 'danger',
    '培训': 'success',
    '指导': 'primary'
  }
  return tagMap[tag] || 'default'
}

const getDeptTag = (dept) => {
  const deptMap = {
    '环保局': 'success',
    '农业农村局': 'primary',
    '市场监管局': 'warning',
    '水产技术站': 'info',
    '信息公开办': 'danger'
  }
  return deptMap[dept] || 'default'
}

// 方法
const refreshData = () => {
  ElMessage.success('公众服务数据已刷新')
  updateTime()
}

const showSettings = () => {
  ElMessage.info('显示设置功能开发中...')
}

const exportData = () => {
  ElMessage.success('数据导出成功')
}

const toggleFullscreen = () => {
  ElMessage.info('全屏展示功能开发中...')
}

const viewMorePolicies = () => {
  ElMessage.info('查看更多政策功能开发中...')
}

const subscribeNotice = () => {
  ElMessage.success('公告通知订阅成功')
}

const showAllServices = () => {
  ElMessage.info('查看全部服务功能开发中...')
}

const openService = (serviceName) => {
  ElMessage.info(`打开${serviceName}服务`)
}

const viewNotice = (notice) => {
  ElMessage.info(`查看公告: ${notice.title}`)
}

const saveSettings = () => {
  ElMessage.success('公众服务设置已保存')
}

const updateTime = () => {
  const now = new Date()
  currentTime.value = now.toLocaleString('zh-CN', {
    year: 'numeric',
    month: '2-digit',
    day: '2-digit',
    hour: '2-digit',
    minute: '2-digit'
  })
}

// 定时更新
let timer
onMounted(() => {
  updateTime()
  timer = setInterval(updateTime, 60000)
})

onUnmounted(() => {
  if (timer) clearInterval(timer)
})
</script>

<style scoped>
@import '@/styles/page-styles.scss';

/* 公众统计卡片特殊样式 */
.public-stat {
  background: linear-gradient(135deg, rgba(100, 200, 255, 0.25), rgba(50, 150, 250, 0.35));
}

/* 布局调整 */
.public-grid {
  display: grid;
  grid-template-columns: 1fr 400px;
  gap: 20px;
  margin-bottom: 20px;
}

/* 热点关注容器 */
.hotspot-container {
  background: linear-gradient(135deg, #0a1e3a, #0c2444);
  border-radius: 12px;
  padding: 20px;
  position: relative;
  overflow: hidden;
}

.hotspot-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
}

.hotspot-title {
  color: #00ffff;
  font-size: 18px;
  font-weight: 600;
}

.hotspot-time {
  color: rgba(160, 208, 255, 0.7);
  font-size: 12px;
  background: rgba(0, 40, 80, 0.5);
  padding: 4px 8px;
  border-radius: 4px;
}

/* 词云 */
.word-cloud {
  position: relative;
  width: 100%;
  height: 200px;
  background: rgba(0, 30, 60, 0.5);
  border-radius: 8px;
  margin-bottom: 20px;
  overflow: hidden;
}

.word-item {
  position: absolute;
  cursor: pointer;
  transition: all 0.3s;
  font-weight: 600;
  transform-origin: center;
}

.word-item:hover {
  transform: scale(1.2);
  z-index: 10;
}

.word-item.highlight {
  animation: glow 2s infinite alternate;
}

/* 热点列表 */
.hotspot-list {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.hotspot-item {
  display: flex;
  gap: 15px;
  background: rgba(0, 40, 80, 0.4);
  border: 1px solid rgba(0, 150, 255, 0.2);
  border-radius: 8px;
  padding: 15px;
  transition: all 0.3s;
}

.hotspot-item:hover {
  transform: translateY(-2px);
  border-color: rgba(0, 200, 255, 0.4);
}

.hotspot-rank {
  display: flex;
  align-items: center;
  justify-content: center;
  width: 40px;
  height: 40px;
  background: linear-gradient(135deg, #00a8e8, #00ffff);
  color: white;
  font-size: 20px;
  font-weight: 700;
  border-radius: 50%;
  flex-shrink: 0;
}

.hotspot-content {
  flex: 1;
}

.hotspot-topic {
  color: #e0f7ff;
  font-size: 15px;
  font-weight: 600;
  margin-bottom: 8px;
}

.hotspot-tags {
  display: flex;
  gap: 8px;
  margin-bottom: 8px;
  flex-wrap: wrap;
}

.hotspot-desc {
  color: rgba(160, 208, 255, 0.8);
  font-size: 13px;
  line-height: 1.5;
  margin-bottom: 8px;
}

.hotspot-meta {
  display: flex;
  gap: 15px;
  color: rgba(160, 208, 255, 0.6);
  font-size: 12px;
}

.meta-item {
  display: flex;
  align-items: center;
  gap: 4px;
}

/* 政策解读 */
.policy-carousel {
  margin-bottom: 20px;
}

.policy-item {
  background: rgba(0, 40, 80, 0.4);
  border: 1px solid rgba(0, 150, 255, 0.2);
  border-radius: 8px;
  padding: 20px;
}

.policy-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 15px;
  padding-bottom: 10px;
  border-bottom: 1px solid rgba(0, 150, 255, 0.2);
}

.policy-title {
  color: #00ffff;
  font-size: 16px;
  font-weight: 600;
  flex: 1;
  margin-right: 20px;
}

.policy-date {
  color: rgba(160, 208, 255, 0.7);
  font-size: 13px;
  white-space: nowrap;
}

.policy-content {
  display: flex;
  flex-direction: column;
  gap: 15px;
}

.policy-points {
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.policy-point {
  color: #a0d0ff;
  font-size: 13px;
  line-height: 1.4;
}

.policy-summary {
  color: #ffaa00;
  font-size: 13px;
  font-weight: 500;
  padding: 10px;
  background: rgba(255, 170, 0, 0.1);
  border-radius: 6px;
}

.policy-links {
  display: flex;
  flex-direction: column;
  gap: 10px;
}

.link-item {
  display: flex;
  align-items: center;
  gap: 10px;
  padding: 10px;
  background: rgba(0, 30, 60, 0.4);
  border: 1px solid rgba(0, 150, 255, 0.2);
  border-radius: 6px;
  cursor: pointer;
  transition: all 0.3s;
}

.link-item:hover {
  transform: translateX(5px);
  border-color: rgba(0, 200, 255, 0.4);
}

.link-item .el-icon {
  color: #00a8e8;
}

.link-item span {
  color: #a0d0ff;
  font-size: 13px;
  flex: 1;
}

/* 公告表格 */
.notice-table {
  background: rgba(0, 30, 60, 0.4);
  border-radius: 8px;
  overflow: hidden;
}

.notice-title {
  display: flex;
  align-items: center;
  color: #e0f7ff;
  font-size: 13px;
  font-weight: 500;
}

.notice-date {
  color: rgba(160, 208, 255, 0.7);
  font-size: 12px;
  text-align: center;
}

/* 服务网格 */
.service-grid {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 15px;
  margin-bottom: 20px;
}

.service-item {
  background: rgba(0, 30, 60, 0.4);
  border: 1px solid rgba(0, 150, 255, 0.2);
  border-radius: 8px;
  padding: 15px;
  cursor: pointer;
  transition: all 0.3s;
  display: flex;
  gap: 12px;
  align-items: center;
}

.service-item:hover {
  transform: translateY(-2px);
  border-color: rgba(0, 200, 255, 0.4);
  background: rgba(0, 50, 100, 0.4);
}

.service-icon {
  font-size: 28px;
  width: 50px;
  height: 50px;
  display: flex;
  align-items: center;
  justify-content: center;
  background: rgba(0, 100, 200, 0.2);
  border-radius: 8px;
  flex-shrink: 0;
}

.service-content {
  flex: 1;
}

.service-title {
  color: #e0f7ff;
  font-size: 14px;
  font-weight: 600;
  margin-bottom: 4px;
}

.service-desc {
  color: rgba(160, 208, 255, 0.8);
  font-size: 12px;
}

/* 服务统计 */
.service-stats {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 15px;
}

.service-stats .stat-item {
  background: rgba(0, 40, 80, 0.4);
  border: 1px solid rgba(0, 150, 255, 0.2);
  border-radius: 8px;
  padding: 12px;
  text-align: center;
}

.service-stats .stat-label {
  color: rgba(160, 208, 255, 0.8);
  font-size: 12px;
  margin-bottom: 6px;
}

.service-stats .stat-value {
  color: #00ffff;
  font-size: 16px;
  font-weight: 700;
}

.service-stats .stat-value.success {
  color: #00ff88;
}

/* 环境监测 */
.env-monitor {
  background: linear-gradient(135deg, rgba(0, 50, 100, 0.3), rgba(0, 30, 60, 0.5));
  border-radius: 8px;
  padding: 20px;
}

.env-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
}

.env-title {
  color: #e0f7ff;
  font-size: 16px;
  font-weight: 600;
}

.env-gauges {
  display: flex;
  flex-direction: column;
  gap: 15px;
  margin-bottom: 20px;
}

.gauge-item {
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.gauge-title {
  color: #a0d0ff;
  font-size: 13px;
  font-weight: 500;
}

.gauge-container {
  width: 100%;
  height: 20px;
  background: rgba(0, 40, 80, 0.6);
  border-radius: 10px;
  overflow: hidden;
  position: relative;
}

.gauge-bar {
  height: 100%;
  background: linear-gradient(90deg, #00a8e8, #00ffff);
  border-radius: 10px;
  position: relative;
  transition: width 0.5s ease;
}

.gauge-value {
  position: absolute;
  right: 10px;
  top: 50%;
  transform: translateY(-50%);
  color: white;
  font-size: 11px;
  font-weight: 600;
}

.gauge-range {
  color: rgba(160, 208, 255, 0.6);
  font-size: 11px;
}

.env-summary {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 15px;
  padding-top: 15px;
  border-top: 1px solid rgba(0, 150, 255, 0.2);
}

.summary-item {
  text-align: center;
}

.summary-label {
  color: rgba(160, 208, 255, 0.8);
  font-size: 12px;
  margin-bottom: 4px;
}

.summary-value {
  color: #00ffff;
  font-size: 16px;
  font-weight: 700;
}

.summary-value.success {
  color: #00ff88;
}

/* 控制面板 */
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

.stats-grid {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 20px;
  margin-bottom: 30px;
  width: 100%;
}

/* 确保卡片自适应 */
.stat-item {
  min-width: 0; 
  overflow: hidden; 
  width: 100%; 
}

/* 动画 */
@keyframes glow {
  0% {
    text-shadow: 0 0 10px currentColor;
  }
  100% {
    text-shadow: 0 0 20px currentColor, 0 0 30px currentColor;
  }
}

/* 响应式调整 */
@media (max-width: 1200px) {
  .public-grid {
    grid-template-columns: 1fr;
  }

  .service-grid {
    grid-template-columns: repeat(3, 1fr);
  }

  .service-stats {
    grid-template-columns: repeat(2, 1fr);
  }
}

@media (max-width: 768px) {
    .stats-grid {
    grid-template-columns: repeat(2, 1fr);
    gap: 15px;
  }
  
  .stat-item {
    min-height: 120px; 
  }
  .service-grid {
    grid-template-columns: repeat(2, 1fr);
  }

  .service-stats {
    grid-template-columns: 1fr;
  }

  .env-summary {
    grid-template-columns: repeat(2, 1fr);
  }

  .hotspot-item {
    flex-direction: column;
    align-items: flex-start;
    gap: 10px;
  }

  .hotspot-rank {
    width: 30px;
    height: 30px;
    font-size: 16px;
  }
}


</style>