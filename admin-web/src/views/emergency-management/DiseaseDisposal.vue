<template>
  <div class="page-container">
    <!-- 页面标题 -->
    <div class="page-header">
      <div class="header-content">
        <h1 class="page-title">病害应急处置</h1>
        <p class="page-subtitle">快速响应病害事件，制定处置方案，跟踪执行进度</p>
      </div>
      <div class="header-actions">
        <el-button type="primary" :icon="Plus" @click="createDisposal">新建处置</el-button>
        <el-button type="warning" :icon="Clock" @click="viewPending">待处理任务</el-button>
        <el-button type="success" :icon="Download" @click="exportRecord">导出记录</el-button>
        <el-button type="info" :icon="Refresh" @click="refreshData">刷新</el-button>
      </div>
    </div>

    <!-- 处置统计概览 -->
    <div class="stats-grid">
      <div class="stat-item disposal-stat">
        <div class="stat-icon">🚨</div>
        <div class="stat-value">8</div>
        <div class="stat-label">处置中</div>
        <div class="stat-trend neutral">-2</div>
      </div>
      <div class="stat-item disposal-stat">
        <div class="stat-icon">✅</div>
        <div class="stat-value">24</div>
        <div class="stat-label">已完成</div>
        <div class="stat-trend positive">+5</div>
      </div>
      <div class="stat-item disposal-stat">
        <div class="stat-icon">⚡</div>
        <div class="stat-value">2.3h</div>
        <div class="stat-label">平均响应</div>
        <div class="stat-trend positive">-0.5h</div>
      </div>
      <div class="stat-item disposal-stat">
        <div class="stat-icon">📈</div>
        <div class="stat-value">88%</div>
        <div class="stat-label">处置成功率</div>
        <div class="stat-trend positive">+4.2%</div>
      </div>
    </div>

    <!-- 主要内容区域 -->
    <div class="content-grid disposal-grid">
      <!-- 左侧：处置进度跟踪 -->
      <div class="left-column">
        <div class="tech-card">
          <div class="card-header">
            <h3>处置进度跟踪</h3>
            <div class="card-actions">
              <el-select v-model="disposalStatus" size="small" style="width: 140px;">
                <el-option label="全部处置" value="all" />
                <el-option label="进行中" value="processing" />
                <el-option label="已完成" value="completed" />
                <el-option label="已取消" value="cancelled" />
              </el-select>
            </div>
          </div>
          <div class="card-body">
            <div class="disposal-steps">
              <!-- 处置流程步骤 -->
              <div class="step-progress">
                <div class="step-track">
                  <div class="step-progress-bar" :style="{ width: '75%' }"></div>
                </div>
                <div class="step-items">
                  <div v-for="step in steps" :key="step.id" class="step-item" :class="{ active: step.active, completed: step.completed }">
                    <div class="step-icon">{{ step.icon }}</div>
                    <div class="step-content">
                      <div class="step-title">{{ step.title }}</div>
                      <div class="step-desc">{{ step.desc }}</div>
                      <div class="step-time">{{ step.time }}</div>
                    </div>
                  </div>
                </div>
              </div>

              <!-- 当前处置详情 -->
              <div class="current-disposal">
                <div class="disposal-header">
                  <div class="disposal-title">当前处置任务</div>
                  <div class="disposal-code">DISPOSAL-20240115001</div>
                </div>
                <div class="disposal-details">
                  <div class="detail-row">
                    <div class="detail-label">病害类型:</div>
                    <div class="detail-value">细菌性烂鳃病</div>
                  </div>
                  <div class="detail-row">
                    <div class="detail-label">养殖场:</div>
<<<<<<< HEAD
                    <div class="detail-value">恒兴惠州养殖场</div>
=======
                    <div class="detail-value">霞浦三号养殖场</div>
>>>>>>> 14f98122adc0e36a1614231645ab1e38410aaff0
                  </div>
                  <div class="detail-row">
                    <div class="detail-label">养殖品种:</div>
                    <div class="detail-value">
                      <el-tag size="small" type="primary">大黄鱼</el-tag>
                    </div>
                  </div>
                  <div class="detail-row">
                    <div class="detail-label">发现时间:</div>
                    <div class="detail-value">2024-01-15 08:30</div>
                  </div>
                  <div class="detail-row">
                    <div class="detail-label">处置负责人:</div>
                    <div class="detail-value">
                      <el-tag size="small" type="success">张技术员</el-tag>
                    </div>
                  </div>
                  <div class="detail-row">
                    <div class="detail-label">截止时间:</div>
                    <div class="detail-value">2024-01-20 18:00</div>
                  </div>
                </div>
              </div>
            </div>
          </div>
        </div>

        <!-- 专家诊断记录 -->
        <div class="tech-card">
          <div class="card-header">
            <h3>专家诊断记录</h3>
            <div class="card-actions">
              <el-button type="text" :icon="Plus" @click="addExpertRecord">添加记录</el-button>
            </div>
          </div>
          <div class="card-body">
            <div class="expert-records">
              <div class="record-item">
                <div class="record-header">
                  <div class="record-expert">李专家</div>
                  <div class="record-time">2024-01-15 10:30</div>
                </div>
                <div class="record-content">
                  <div class="record-diagnosis">诊断结果: 细菌性烂鳃病（柱状屈挠杆菌感染）</div>
                  <div class="record-suggestion">
                    <div class="suggestion-title">处置建议:</div>
                    <div class="suggestion-items">
                      <div class="suggestion-item">1. 停食2天，减少水质污染</div>
                      <div class="suggestion-item">2. 使用10%聚维酮碘全池泼洒，0.3-0.5ppm</div>
                      <div class="suggestion-item">3. 隔离病鱼，加强水体消毒</div>
                      <div class="suggestion-item">4. 投喂恩诺沙星药饵，连续5天</div>
                    </div>
                  </div>
                </div>
              </div>
              <div class="record-item">
                <div class="record-header">
                  <div class="record-expert">王专家</div>
                  <div class="record-time">2024-01-15 11:15</div>
                </div>
                <div class="record-content">
                  <div class="record-diagnosis">补充诊断: 并发水霉感染</div>
                  <div class="record-suggestion">
                    <div class="suggestion-title">补充建议:</div>
                    <div class="suggestion-items">
                      <div class="suggestion-item">1. 增加水体盐度至0.5%</div>
                      <div class="suggestion-item">2. 添加维生素C增强免疫力</div>
                      <div class="suggestion-item">3. 加强增氧，保持溶解氧>5mg/L</div>
                    </div>
                  </div>
                </div>
              </div>
            </div>
          </div>
        </div>
      </div>

      <!-- 右侧：处置方案与资源 -->
      <div class="right-column">
        <!-- 处置方案详情 -->
        <div class="tech-card">
          <div class="card-header">
            <h3>处置方案详情</h3>
            <div class="card-actions">
              <el-button type="primary" size="small" :icon="Edit" @click="editPlan">编辑方案</el-button>
              <el-button type="success" size="small" :icon="Check" @click="approvePlan">批准方案</el-button>
            </div>
          </div>
          <div class="card-body">
            <div class="disposal-plan">
              <div class="plan-section">
                <div class="section-title">处置措施</div>
                <div class="section-content">
                  <div class="measure-item">
                    <div class="measure-icon">1️⃣</div>
                    <div class="measure-content">
                      <div class="measure-title">停食管理</div>
                      <div class="measure-desc">立即停食2天，减少排泄物对水质的污染</div>
                      <div class="measure-status">
                        <el-tag size="small" type="success">已完成</el-tag>
                      </div>
                    </div>
                  </div>
                  <div class="measure-item">
                    <div class="measure-icon">2️⃣</div>
                    <div class="measure-content">
                      <div class="measure-title">水体消毒</div>
                      <div class="measure-desc">使用10%聚维酮碘全池泼洒，浓度0.5ppm，连续3天</div>
                      <div class="measure-status">
                        <el-tag size="small" type="warning">进行中</el-tag>
                      </div>
                    </div>
                  </div>
                  <div class="measure-item">
                    <div class="measure-icon">3️⃣</div>
                    <div class="measure-content">
                      <div class="measure-title">药饵投喂</div>
                      <div class="measure-desc">投喂恩诺沙星药饵（每kg饲料添加2g），连续5天</div>
                      <div class="measure-status">
                        <el-tag size="small" type="info">待执行</el-tag>
                      </div>
                    </div>
                  </div>
                  <div class="measure-item">
                    <div class="measure-icon">4️⃣</div>
                    <div class="measure-content">
                      <div class="measure-title">隔离处理</div>
                      <div class="measure-desc">隔离严重病鱼，单独治疗，防止交叉感染</div>
                      <div class="measure-status">
                        <el-tag size="small" type="info">待执行</el-tag>
                      </div>
                    </div>
                  </div>
                </div>
              </div>

              <div class="plan-section">
                <div class="section-title">所需资源</div>
                <div class="section-content">
                  <div class="resource-list">
                    <div class="resource-item">
                      <div class="resource-name">聚维酮碘消毒剂</div>
                      <div class="resource-quantity">50kg</div>
                      <div class="resource-status">
                        <el-tag size="small" type="success">已准备</el-tag>
                      </div>
                    </div>
                    <div class="resource-item">
                      <div class="resource-name">恩诺沙星原粉</div>
                      <div class="resource-quantity">5kg</div>
                      <div class="resource-status">
                        <el-tag size="small" type="success">已准备</el-tag>
                      </div>
                    </div>
                    <div class="resource-item">
                      <div class="resource-name">维生素C</div>
                      <div class="resource-quantity">10kg</div>
                      <div class="resource-status">
                        <el-tag size="small" type="warning">采购中</el-tag>
                      </div>
                    </div>
                    <div class="resource-item">
                      <div class="resource-name">隔离网箱</div>
                      <div class="resource-quantity">3个</div>
                      <div class="resource-status">
                        <el-tag size="small" type="success">已准备</el-tag>
                      </div>
                    </div>
                  </div>
                </div>
              </div>

              <div class="plan-section">
                <div class="section-title">注意事项</div>
                <div class="section-content">
                  <div class="precautions">
                    <div class="precaution-item">⚠️ 严格按说明使用消毒剂，避免过量</div>
                    <div class="precaution-item">⚠️ 药饵投喂前需停食6小时</div>
                    <div class="precaution-item">⚠️ 隔离网箱需提前消毒处理</div>
                    <div class="precaution-item">⚠️ 注意观察水质变化，及时调整</div>
                  </div>
                </div>
              </div>
            </div>
          </div>
        </div>

        <!-- 执行反馈 -->
        <div class="tech-card">
          <div class="card-header">
            <h3>执行反馈</h3>
            <div class="card-actions">
              <el-button type="text" :icon="Refresh" @click="refreshFeedback">刷新</el-button>
            </div>
          </div>
          <div class="card-body">
            <div class="feedback-list">
              <div class="feedback-item">
                <div class="feedback-header">
                  <div class="feedback-user">张技术员</div>
                  <div class="feedback-time">2024-01-15 14:30</div>
                </div>
                <div class="feedback-content">
                  <div class="feedback-title">消毒剂使用反馈</div>
                  <div class="feedback-text">已完成聚维酮碘全池泼洒，浓度控制在0.5ppm，水体颜色正常，未发现异常反应</div>
                </div>
              </div>
              <div class="feedback-item">
                <div class="feedback-header">
                  <div class="feedback-user">李技术员</div>
                  <div class="feedback-time">2024-01-15 16:45</div>
                </div>
                <div class="feedback-content">
                  <div class="feedback-title">病鱼隔离反馈</div>
                  <div class="feedback-text">已隔离30尾严重病鱼至隔离网箱，单独进行药浴治疗，病鱼状态稳定</div>
                </div>
              </div>
              <div class="feedback-item">
                <div class="feedback-header">
                  <div class="feedback-user">监测系统</div>
                  <div class="feedback-time">2024-01-15 18:00</div>
                </div>
                <div class="feedback-content">
                  <div class="feedback-title">水质监测报告</div>
                  <div class="feedback-text">水质参数正常：溶解氧6.2mg/L，氨氮0.1mg/L，亚硝酸盐0.05mg/L</div>
                </div>
              </div>
            </div>

            <div class="add-feedback">
              <el-input
                  v-model="newFeedback"
                  type="textarea"
                  placeholder="请输入执行反馈..."
                  :rows="3"
                  style="margin-bottom: 10px;"
              />
              <div class="feedback-actions">
                <el-button type="primary" size="small" @click="submitFeedback">提交反馈</el-button>
                <el-button size="small" @click="clearFeedback">清空</el-button>
              </div>
            </div>
          </div>
        </div>
      </div>
    </div>

    <!-- 控制面板 -->
    <div class="control-panel">
      <div class="panel-title">应急处置设置</div>
      <div class="panel-controls">
        <div class="control-group">
          <div class="control-label">响应时限</div>
          <el-select v-model="responseTimeLimit" size="small" style="width: 120px;">
            <el-option label="1小时内" value="1" />
            <el-option label="2小时内" value="2" />
            <el-option label="4小时内" value="4" />
            <el-option label="8小时内" value="8" />
          </el-select>
        </div>
        <div class="control-group">
          <div class="control-label">专家会诊</div>
          <el-switch v-model="expertConsultation" active-text="自动发起" inactive-text="手动发起" />
        </div>
        <div class="control-group">
          <div class="control-label">进度报告</div>
          <el-select v-model="reportFrequency" size="small" style="width: 120px;">
            <el-option label="每2小时" value="2" />
            <el-option label="每4小时" value="4" />
            <el-option label="每6小时" value="6" />
            <el-option label="每日" value="24" />
          </el-select>
        </div>
        <div class="control-group">
          <div class="control-label">紧急联系人</div>
          <el-input v-model="emergencyContact" placeholder="请输入手机号" size="small" style="width: 150px;" />
        </div>
        <el-button type="primary" :icon="Setting" @click="saveSettings">保存设置</el-button>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive } from 'vue'
import { Plus, Clock, Download, Refresh, Edit, Check } from '@element-plus/icons-vue'
import { ElMessage, ElMessageBox } from 'element-plus'

// 数据
const disposalStatus = ref('all')
const responseTimeLimit = ref('2')
const expertConsultation = ref(true)
const reportFrequency = ref('4')
const emergencyContact = ref('13800138000')
const newFeedback = ref('')

// 步骤数据
const steps = reactive([
  { id: 1, title: '病害上报', desc: '养殖场发现病害', icon: '📢', completed: true, active: false, time: '08:30' },
  { id: 2, title: '专家诊断', desc: '远程会诊确定病害', icon: '👨‍⚕️', completed: true, active: false, time: '10:30' },
  { id: 3, title: '方案制定', desc: '制定详细处置方案', icon: '📝', completed: true, active: false, time: '11:45' },
  { id: 4, title: '方案执行', desc: '执行处置措施', icon: '⚡', completed: false, active: true, time: '进行中' },
  { id: 5, title: '效果评估', desc: '评估处置效果', icon: '📊', completed: false, active: false, time: '待执行' },
  { id: 6, title: '完成归档', desc: '完成处置归档', icon: '✅', completed: false, active: false, time: '待执行' }
])

// 方法
const createDisposal = () => {
  ElMessageBox.prompt('请输入病害描述', '新建病害处置', {
    confirmButtonText: '确定',
    cancelButtonText: '取消'
  }).then(({ value }) => {
    if (value) {
      ElMessage.success(`病害处置"${value}"已创建`)
    }
  })
}

const viewPending = () => {
  ElMessage.info('查看待处理任务')
}

const exportRecord = () => {
  ElMessage.success('处置记录导出成功')
}

const refreshData = () => {
  ElMessage.success('处置数据已刷新')
}

const addExpertRecord = () => {
  ElMessage.info('添加专家诊断记录功能开发中...')
}

const editPlan = () => {
  ElMessage.info('编辑处置方案功能开发中...')
}

const approvePlan = () => {
  ElMessage.success('处置方案已批准')
}

const refreshFeedback = () => {
  ElMessage.success('反馈数据已刷新')
}

const submitFeedback = () => {
  if (newFeedback.value.trim()) {
    ElMessage.success('执行反馈已提交')
    newFeedback.value = ''
  } else {
    ElMessage.warning('请输入反馈内容')
  }
}

const clearFeedback = () => {
  newFeedback.value = ''
}

const saveSettings = () => {
  ElMessage.success('应急处置设置已保存')
}
</script>

<style scoped>
@import '@/styles/page-styles.scss';

<<<<<<< HEAD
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

=======
>>>>>>> 14f98122adc0e36a1614231645ab1e38410aaff0
/* 处置统计卡片特殊样式 */
.disposal-stat {
  background: linear-gradient(135deg, rgba(255, 140, 0, 0.25), rgba(200, 100, 0, 0.35));
}

/* 布局调整 */
.disposal-grid {
  display: grid;
  grid-template-columns: 1fr 400px;
  gap: 20px;
  margin-bottom: 20px;
}

/* 处置进度跟踪 */
.disposal-steps {
  display: flex;
  flex-direction: column;
  gap: 20px;
}

.step-progress {
  position: relative;
}

.step-track {
  position: absolute;
  top: 30px;
  left: 30px;
  right: 30px;
  height: 4px;
  background: rgba(0, 150, 255, 0.2);
  border-radius: 2px;
  z-index: 1;
}

.step-progress-bar {
  height: 100%;
  background: linear-gradient(90deg, #00a8e8, #00ffff);
  border-radius: 2px;
  transition: width 0.5s ease;
}

.step-items {
  position: relative;
  z-index: 2;
  display: flex;
  justify-content: space-between;
}

.step-item {
  display: flex;
  flex-direction: column;
  align-items: center;
  width: 80px;
  opacity: 0.5;
  transition: all 0.3s;
}

.step-item.active,
.step-item.completed {
  opacity: 1;
}

.step-item.active .step-icon {
  background: linear-gradient(135deg, #00a8e8, #00ffff);
  box-shadow: 0 0 20px rgba(0, 168, 232, 0.6);
}

.step-item.completed .step-icon {
  background: linear-gradient(135deg, #00ff88, #00cc66);
  box-shadow: 0 0 20px rgba(0, 255, 136, 0.6);
}

.step-icon {
  width: 60px;
  height: 60px;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 24px;
  margin-bottom: 10px;
  background: rgba(0, 150, 255, 0.2);
  border: 2px solid rgba(0, 150, 255, 0.3);
}

.step-content {
  text-align: center;
}

.step-title {
  color: #e0f7ff;
  font-size: 14px;
  font-weight: 600;
  margin-bottom: 4px;
}

.step-desc {
  color: rgba(160, 208, 255, 0.7);
  font-size: 11px;
  margin-bottom: 4px;
}

.step-time {
  color: rgba(160, 208, 255, 0.5);
  font-size: 10px;
}

/* 当前处置详情 */
.current-disposal {
  background: rgba(0, 40, 80, 0.4);
  border: 1px solid rgba(0, 150, 255, 0.2);
  border-radius: 8px;
  padding: 20px;
}

.disposal-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 15px;
  padding-bottom: 10px;
  border-bottom: 1px solid rgba(0, 150, 255, 0.2);
}

.disposal-title {
  color: #00ffff;
  font-size: 16px;
  font-weight: 600;
}

.disposal-code {
  color: rgba(160, 208, 255, 0.8);
  font-size: 12px;
  background: rgba(0, 40, 80, 0.6);
  padding: 4px 8px;
  border-radius: 4px;
}

.disposal-details {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 12px;
}

.detail-row {
  display: flex;
  flex-direction: column;
}

.detail-label {
  color: rgba(160, 208, 255, 0.6);
  font-size: 12px;
  margin-bottom: 4px;
}

.detail-value {
  color: #a0d0ff;
  font-size: 14px;
  font-weight: 500;
}

/* 专家诊断记录 */
.expert-records {
  display: flex;
  flex-direction: column;
  gap: 15px;
}

.record-item {
  background: rgba(0, 30, 60, 0.4);
  border: 1px solid rgba(0, 150, 255, 0.2);
  border-radius: 8px;
  padding: 15px;
  transition: all 0.3s;
}

.record-item:hover {
  transform: translateY(-2px);
  border-color: rgba(0, 200, 255, 0.4);
}

.record-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 10px;
  padding-bottom: 8px;
  border-bottom: 1px solid rgba(0, 150, 255, 0.1);
}

.record-expert {
  color: #e0f7ff;
  font-size: 14px;
  font-weight: 600;
}

.record-time {
  color: rgba(160, 208, 255, 0.7);
  font-size: 12px;
}

.record-content {
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.record-diagnosis {
  color: #00ffff;
  font-size: 13px;
  font-weight: 500;
}

.record-suggestion {
  background: rgba(0, 50, 100, 0.3);
  border-radius: 6px;
  padding: 10px;
}

.suggestion-title {
  color: #ffaa00;
  font-size: 12px;
  font-weight: 600;
  margin-bottom: 6px;
}

.suggestion-items {
  display: flex;
  flex-direction: column;
  gap: 4px;
}

.suggestion-item {
  color: rgba(160, 208, 255, 0.8);
  font-size: 12px;
  line-height: 1.4;
}

/* 处置方案详情 */
.disposal-plan {
  display: flex;
  flex-direction: column;
  gap: 20px;
}

.plan-section {
  background: rgba(0, 30, 60, 0.4);
  border: 1px solid rgba(0, 150, 255, 0.2);
  border-radius: 8px;
  padding: 15px;
}

.section-title {
  color: #00ffff;
  font-size: 15px;
  font-weight: 600;
  margin-bottom: 12px;
  padding-bottom: 8px;
  border-bottom: 1px solid rgba(0, 150, 255, 0.2);
}

.section-content {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.measure-item {
  display: flex;
  gap: 12px;
  align-items: flex-start;
}

.measure-icon {
  font-size: 20px;
  width: 40px;
  height: 40px;
  display: flex;
  align-items: center;
  justify-content: center;
  background: rgba(0, 100, 200, 0.2);
  border-radius: 8px;
  flex-shrink: 0;
}

.measure-content {
  flex: 1;
}

.measure-title {
  color: #e0f7ff;
  font-size: 14px;
  font-weight: 600;
  margin-bottom: 4px;
}

.measure-desc {
  color: rgba(160, 208, 255, 0.8);
  font-size: 12px;
  line-height: 1.5;
  margin-bottom: 6px;
}

.measure-status {
  display: inline-block;
}

.resource-list {
  display: flex;
  flex-direction: column;
  gap: 10px;
}

.resource-item {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 8px;
  background: rgba(0, 50, 100, 0.3);
  border-radius: 6px;
}

.resource-name {
  flex: 1;
  color: #a0d0ff;
  font-size: 13px;
  font-weight: 500;
}

.resource-quantity {
  color: #00ffff;
  font-size: 13px;
  font-weight: 600;
  min-width: 60px;
  text-align: right;
}

.precautions {
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.precaution-item {
  color: rgba(255, 170, 0, 0.9);
  font-size: 12px;
  line-height: 1.4;
}

/* 执行反馈 */
.feedback-list {
  display: flex;
  flex-direction: column;
  gap: 12px;
  margin-bottom: 20px;
  max-height: 200px;
  overflow-y: auto;
}

.feedback-item {
  background: rgba(0, 30, 60, 0.4);
  border: 1px solid rgba(0, 150, 255, 0.2);
  border-radius: 8px;
  padding: 12px;
}

.feedback-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 8px;
  padding-bottom: 6px;
  border-bottom: 1px solid rgba(0, 150, 255, 0.1);
}

.feedback-user {
  color: #e0f7ff;
  font-size: 13px;
  font-weight: 600;
}

.feedback-time {
  color: rgba(160, 208, 255, 0.7);
  font-size: 11px;
}

.feedback-content {
  display: flex;
  flex-direction: column;
  gap: 6px;
}

.feedback-title {
  color: #00a8e8;
  font-size: 12px;
  font-weight: 600;
}

.feedback-text {
  color: rgba(160, 208, 255, 0.8);
  font-size: 12px;
  line-height: 1.4;
}

.add-feedback {
  background: rgba(0, 40, 80, 0.4);
  border: 1px solid rgba(0, 150, 255, 0.2);
  border-radius: 8px;
  padding: 15px;
}

.feedback-actions {
  display: flex;
  gap: 10px;
  justify-content: flex-end;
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

/* 响应式调整 */
@media (max-width: 1200px) {
  .disposal-grid {
    grid-template-columns: 1fr;
  }

  .step-items {
    flex-wrap: wrap;
    justify-content: center;
    gap: 20px;
  }

  .step-item {
    width: auto;
    min-width: 100px;
  }
}

@media (max-width: 768px) {
  .disposal-details {
    grid-template-columns: 1fr;
  }

  .step-items {
    flex-direction: column;
    align-items: flex-start;
    gap: 20px;
  }

  .step-item {
    flex-direction: row;
    width: 100%;
    gap: 15px;
  }

  .step-content {
    text-align: left;
    flex: 1;
  }

  .panel-controls {
    grid-template-columns: 1fr;
  }
}
</style>