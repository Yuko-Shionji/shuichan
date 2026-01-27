<!-- src/views/supply-chain/SupplyChainPlatform.vue -->
<template>
  <div class="page-container">
    <!-- 页面标题 -->
    <div class="page-header">
      <div class="header-content">
        <h1 class="page-title">供应链协同平台</h1>
        <p class="page-subtitle">连接供应商、养殖户、经销商的一体化协同管理平台</p>
      </div>
      <div class="header-actions">
        <el-button type="primary" :icon="Plus" @click="addPartner">添加合作伙伴</el-button>
        <el-button type="success" :icon="Download" @click="exportData">导出数据</el-button>
        <el-button type="warning" :icon="Setting" @click="showSettings">设置</el-button>
        <el-button type="info" :icon="Refresh" @click="refreshData">刷新</el-button>
      </div>
    </div>

    <!-- 示范点信息 -->
    <div class="demo-site-info">
      <el-tag type="primary" effect="dark">恒兴示范点</el-tag>
      <el-tag type="success" effect="dark">太二示范点</el-tag>
    </div>

    <!-- 协同概览 -->
    <div class="stats-grid">
      <div class="stat-item platform-stat">
        <div class="stat-icon">🤝</div>
        <div class="stat-value">{{ totalPartners }}</div>
        <div class="stat-label">总合作伙伴</div>
        <div class="stat-trend positive">+12</div>
      </div>
      <div class="stat-item platform-stat">
        <div class="stat-icon">📋</div>
        <div class="stat-value">{{ totalOrders }}</div>
        <div class="stat-label">总订单数</div>
        <div class="stat-trend positive">+25</div>
      </div>
      <div class="stat-item platform-stat">
        <div class="stat-icon">⏱️</div>
        <div class="stat-value">{{ avgDeliveryTime }}</div>
        <div class="stat-label">平均交付时间</div>
        <div class="stat-trend negative">-0.5</div>
      </div>
      <div class="stat-item platform-stat">
        <div class="stat-value">{{ satisfactionRate }}%</div>
        <div class="stat-label">满意度</div>
        <div class="stat-trend positive">+2.5</div>
      </div>
    </div>

    <!-- 主要内容区域 -->
    <div class="content-grid platform-grid">
      <!-- 左侧：合作伙伴管理 -->
      <div class="left-column">
        <div class="tech-card">
          <div class="card-header">
            <h3>合作伙伴管理</h3>
            <div class="card-actions">
              <el-input v-model="partnerSearch" placeholder="搜索合作伙伴..." size="small" style="width: 180px;" clearable>
                <template #prefix>
                  <el-icon><Search /></el-icon>
                </template>
              </el-input>
              <el-select v-model="partnerType" size="small" style="width: 120px;">
                <el-option label="全部类型" value="all" />
                <el-option label="供应商" value="supplier" />
                <el-option label="养殖户" value="farmer" />
                <el-option label="经销商" value="dealer" />
              </el-select>
            </div>
          </div>
          <div class="card-body">
            <div class="partner-table">
              <el-table :data="filteredPartners" class="data-table" style="width: 100%" stripe>
                <el-table-column type="selection" width="55" />
                <el-table-column prop="id" label="伙伴ID" width="120" />
                <el-table-column prop="name" label="合作伙伴名称" width="200">
                  <template #default="scope">
                    <div class="partner-name">
                      <div class="name-text">{{ scope.row.name }}</div>
                      <div class="name-type">{{ scope.row.type }}</div>
                    </div>
                  </template>
                </el-table-column>
                <el-table-column prop="contact" label="联系人" width="150" />
                <el-table-column prop="phone" label="联系电话" width="120" />
                <el-table-column prop="email" label="邮箱" width="180" />
                <el-table-column prop="status" label="状态" width="100">
                  <template #default="scope">
                    <el-tag :type="getStatusType(scope.row.status)">{{ scope.row.status }}</el-tag>
                  </template>
                </el-table-column>
                <el-table-column prop="rating" label="评分" width="100">
                  <template #default="scope">
                    <el-rate v-model="scope.row.rating" disabled show-score score-template="{{ value }}" />
                  </template>
                </el-table-column>
                <el-table-column label="操作" width="150" fixed="right">
                  <template #default="scope">
                    <el-button size="small" @click="viewPartner(scope.row)">详情</el-button>
                    <el-button size="small" type="primary" @click="editPartner(scope.row)">编辑</el-button>
                  </template>
                </el-table-column>
              </el-table>
            </div>

            <div class="table-actions">
              <el-button type="primary" :icon="Plus" @click="batchAdd">批量添加</el-button>
              <el-button type="success" :icon="Download" @click="exportPartners">导出合作伙伴</el-button>
              <el-button type="warning" :icon="Edit" @click="batchEdit">批量编辑</el-button>
            </div>
          </div>
        </div>

        <!-- 订单管理 -->
        <div class="tech-card">
          <div class="card-header">
            <h3>订单管理</h3>
            <div class="card-actions">
              <el-button type="text" :icon="Refresh" @click="refreshOrders">刷新</el-button>
            </div>
          </div>
          <div class="card-body">
            <div class="order-table">
              <el-table :data="orders" class="data-table" style="width: 100%" stripe>
                <el-table-column type="selection" width="55" />
                <el-table-column prop="id" label="订单ID" width="120" />
                <el-table-column prop="partnerName" label="合作伙伴" width="150" />
                <el-table-column prop="orderType" label="订单类型" width="100" />
                <el-table-column prop="amount" label="金额" width="120" />
                <el-table-column prop="status" label="状态" width="100">
                  <template #default="scope">
                    <el-tag :type="getStatusType(scope.row.status)">{{ scope.row.status }}</el-tag>
                  </template>
                </el-table-column>
                <el-table-column prop="orderDate" label="订单日期" width="150" />
                <el-table-column prop="deliveryDate" label="交付日期" width="150" />
                <el-table-column label="操作" width="150" fixed="right">
                  <template #default="scope">
                    <el-button size="small" @click="viewOrder(scope.row)">详情</el-button>
                    <el-button size="small" type="primary" @click="processOrder(scope.row)">处理</el-button>
                  </template>
                </el-table-column>
              </el-table>
            </div>

            <div class="table-actions">
              <el-button type="primary" :icon="Plus" @click="addOrder">添加订单</el-button>
              <el-button type="success" :icon="Download" @click="exportOrders">导出订单</el-button>
              <el-button type="warning" :icon="Edit" @click="batchProcess">批量处理</el-button>
            </div>
          </div>
        </div>
      </div>

      <!-- 右侧：协同中心与消息通知 -->
      <div class="right-column">
        <!-- 协同中心 -->
        <div class="tech-card">
          <div class="card-header">
            <h3>协同中心</h3>
            <div class="card-actions">
              <el-select v-model="collaborationType" size="small" style="width: 120px;">
                <el-option label="全部类型" value="all" />
                <el-option label="采购" value="purchase" />
                <el-option label="销售" value="sale" />
                <el-option label="物流" value="logistics" />
              </el-select>
            </div>
          </div>
          <div class="card-body">
            <div class="collaboration-list">
              <div v-for="item in collaborations" :key="item.id" class="collaboration-item" :class="item.status">
                <div class="collaboration-icon">
                  <el-icon v-if="item.type === 'purchase'">
                    <ShoppingCart />
                  </el-icon>
                  <el-icon v-else-if="item.type === 'sale'">
                    <SoldOut />
                  </el-icon>
                  <el-icon v-else>
                    <Van />
                  </el-icon>
                </div>
                <div class="collaboration-content">
                  <div class="collaboration-title">{{ item.title }}</div>
                  <div class="collaboration-desc">{{ item.description }}</div>
                  <div class="collaboration-meta">
                    <span class="collaboration-partner">{{ item.partner }}</span>
                    <span class="collaboration-time">{{ item.time }}</span>
                  </div>
                </div>
                <div class="collaboration-actions">
                  <el-button size="small" @click="viewCollaboration(item)">查看</el-button>
                  <el-button size="small" type="primary" @click="processCollaboration(item)">处理</el-button>
                </div>
              </div>
            </div>
          </div>
        </div>

        <!-- 消息通知 -->
        <div class="tech-card">
          <div class="card-header">
            <h3>消息通知</h3>
            <div class="card-actions">
              <el-button type="text" :icon="Refresh" @click="refreshNotifications">刷新</el-button>
              <el-button type="text" @click="markAllRead">全部已读</el-button>
            </div>
          </div>
          <div class="card-body">
            <div class="notification-list">
              <div v-for="notification in notifications" :key="notification.id" class="notification-item" :class="notification.read ? 'read' : 'unread'">
                <div class="notification-icon">
                  <el-icon v-if="notification.type === 'warning'">
                    <WarningFilled />
                  </el-icon>
                  <el-icon v-else-if="notification.type === 'success'">
                    <CheckCircle />
                  </el-icon>
                  <el-icon v-else>
                    <InfoFilled />
                  </el-icon>
                </div>
                <div class="notification-content">
                  <div class="notification-title">{{ notification.title }}</div>
                  <div class="notification-desc">{{ notification.description }}</div>
                  <div class="notification-time">{{ notification.time }}</div>
                </div>
                <div class="notification-actions">
                  <el-button size="small" @click="viewNotification(notification)">查看</el-button>
                </div>
              </div>
            </div>
          </div>
        </div>

        <!-- 物流跟踪 -->
        <div class="tech-card">
          <div class="card-header">
            <h3>物流跟踪</h3>
            <div class="card-actions">
              <el-button type="text" :icon="Refresh" @click="refreshLogistics">刷新</el-button>
            </div>
          </div>
          <div class="card-body">
            <div class="logistics-list">
              <div v-for="item in logistics" :key="item.id" class="logistics-item">
                <div class="logistics-info">
                  <div class="logistics-title">{{ item.orderId }} - {{ item.product }}</div>
                  <div class="logistics-status">{{ item.status }}</div>
                  <div class="logistics-progress">
                    <el-progress :percentage="item.progress" :color="getProgressColor(item.progress)" />
                  </div>
                  <div class="logistics-location">{{ item.currentLocation }}</div>
                </div>
                <div class="logistics-actions">
                  <el-button size="small" @click="trackLogistics(item)">跟踪</el-button>
                </div>
              </div>
            </div>
          </div>
        </div>
      </div>
    </div>

    <!-- 控制面板 -->
    <div class="control-panel">
      <div class="panel-title">协同设置</div>
      <div class="panel-controls">
        <div class="control-group">
          <div class="control-label">通知频率</div>
          <el-select v-model="notificationFrequency" size="small" style="width: 140px;">
            <el-option label="实时" value="real-time" />
            <el-option label="每小时" value="hourly" />
            <el-option label="每天" value="daily" />
          </el-select>
        </div>
        <div class="control-group">
          <div class="control-label">订单自动确认</div>
          <el-switch v-model="autoConfirmOrders" active-text="开启" inactive-text="关闭" />
        </div>
        <div class="control-group">
          <div class="control-label">物流自动跟踪</div>
          <el-switch v-model="autoTrackLogistics" active-text="开启" inactive-text="关闭" />
        </div>
        <div class="control-group">
          <div class="control-label">数据同步</div>
          <el-select v-model="dataSyncFrequency" size="small" style="width: 140px;">
            <el-option label="实时" value="real-time" />
            <el-option label="每小时" value="hourly" />
            <el-option label="每天" value="daily" />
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
  Plus, Download, Setting, Refresh, Search, Edit, Share,
  WarningFilled, InfoFilled, CheckCircle,
  ShoppingCart, SoldOut, Van
} from '@element-plus/icons-vue'
import { ElMessage, ElMessageBox } from 'element-plus'

// 数据
const partnerSearch = ref('')
const partnerType = ref('all')
const collaborationType = ref('all')
const notificationFrequency = ref('real-time')
const autoConfirmOrders = ref(true)
const autoTrackLogistics = ref(true)
const dataSyncFrequency = ref('hourly')
const totalPartners = ref(85)
const totalOrders = ref(245)
const avgDeliveryTime = ref(2.5)
const satisfactionRate = ref(92.5)

// 合作伙伴数据
const partners = reactive([
  { id: 'P-001', name: '恒兴饲料有限公司', type: '供应商', contact: '张经理', phone: '13800138001', email: 'zhang@hengxing.com', status: '活跃', rating: 5 },
  { id: 'P-002', name: '太二渔业有限公司', type: '养殖户', contact: '李经理', phone: '13900139001', email: 'li@taier.com', status: '活跃', rating: 4.5 },
  { id: 'P-003', name: '南沙水产经销商', type: '经销商', contact: '王经理', phone: '13700137001', email: 'wang@nansha.com', status: '活跃', rating: 4 },
  { id: 'P-004', name: '渔药公司', type: '供应商', contact: '赵经理', phone: '13600136001', email: 'zhao@fishmed.com', status: '活跃', rating: 4.5 },
  { id: 'P-005', name: '水产设备有限公司', type: '供应商', contact: '钱经理', phone: '13500135001', email: 'qian@aquieq.com', status: '活跃', rating: 4 },
  { id: 'P-006', name: '河源渔业合作社', type: '养殖户', contact: '孙经理', phone: '13400134001', email: 'sun@heyuan.com', status: '待审核', rating: 0 }
])

// 订单数据
const orders = reactive([
  { id: 'O-001', partnerName: '恒兴饲料有限公司', orderType: '采购', amount: '50000元', status: '已完成', orderDate: '2024-01-01', deliveryDate: '2024-01-03' },
  { id: 'O-002', partnerName: '太二渔业有限公司', orderType: '销售', amount: '80000元', status: '已完成', orderDate: '2024-01-02', deliveryDate: '2024-01-04' },
  { id: 'O-003', partnerName: '南沙水产经销商', orderType: '销售', amount: '60000元', status: '进行中', orderDate: '2024-01-03', deliveryDate: '2024-01-05' },
  { id: 'O-004', partnerName: '渔药公司', orderType: '采购', amount: '10000元', status: '待处理', orderDate: '2024-01-04', deliveryDate: '2024-01-06' }
])

// 协同项目数据
const collaborations = reactive([
  { id: 1, title: '恒兴饲料采购订单确认', description: '确认采购500袋草鱼饲料，总计50000元', partner: '恒兴饲料有限公司', type: 'purchase', status: '待处理', time: '2小时前' },
  { id: 2, title: '太二渔业销售订单发货', description: '确认销售8000kg罗非鱼，总计80000元', partner: '太二渔业有限公司', type: 'sale', status: '进行中', time: '4小时前' },
  { id: 3, title: '南沙经销商物流配送', description: '配送6000kg草鱼到南沙水产市场', partner: '南沙水产经销商', type: 'logistics', status: '待处理', time: '6小时前' }
])

// 消息通知数据
const notifications = reactive([
  { id: 1, title: '恒兴饲料订单已发货', description: '您的采购订单O-001已发货，预计3天到达', type: 'success', time: '1小时前', read: false },
  { id: 2, title: '太二渔业订单已确认', description: '您的销售订单O-002已确认，客户已付款', type: 'success', time: '3小时前', read: false },
  { id: 3, title: '南沙经销商订单待处理', description: '您的销售订单O-003待处理，请尽快确认', type: 'warning', time: '5小时前', read: true },
  { id: 4, title: '新合作伙伴申请', description: '河源渔业合作社申请成为合作伙伴，请审核', type: 'info', time: '7小时前', read: true }
])

// 物流跟踪数据
const logistics = reactive([
  { id: 1, orderId: 'O-001', product: '草鱼饲料', status: '运输中', progress: 60, currentLocation: '广州白云区' },
  { id: 2, orderId: 'O-002', product: '罗非鱼', status: '已发货', progress: 30, currentLocation: '河源市源城区' },
  { id: 3, orderId: 'O-003', product: '草鱼', status: '待发货', progress: 0, currentLocation: '惠州博罗县' }
])

// 计算属性
const filteredPartners = computed(() => {
  let result = partners
  if (partnerSearch.value) {
    result = result.filter(item =>
        item.name.toLowerCase().includes(partnerSearch.value.toLowerCase()) ||
        item.type.toLowerCase().includes(partnerSearch.value.toLowerCase())
    )
  }
  if (partnerType.value !== 'all') {
    const typeMap = {
      'supplier': '供应商',
      'farmer': '养殖户',
      'dealer': '经销商'
    }
    result = result.filter(item => item.type === typeMap[partnerType.value])
  }
  return result
})

// 方法
const getStatusType = (status) => {
  const statusMap = {
    '活跃': 'success',
    '进行中': 'warning',
    '待处理': 'info',
    '待审核': 'info',
    '已完成': 'success'
  }
  return statusMap[status] || 'info'
}

const getProgressColor = (progress) => {
  if (progress < 30) return '#ff4d4f'
  if (progress < 70) return '#ffaa00'
  return '#00ff88'
}

const addPartner = () => {
  ElMessageBox.prompt('请输入合作伙伴名称', '添加合作伙伴', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
  }).then(({ value }) => {
    if (value) {
      ElMessage.success(`已添加合作伙伴: ${value}`)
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

const viewPartner = (partner) => {
  ElMessage.info(`查看合作伙伴详情: ${partner.name}`)
}

const editPartner = (partner) => {
  ElMessage.success(`编辑合作伙伴: ${partner.name}`)
}

const batchAdd = () => {
  ElMessage.success('批量添加已启动')
}

const exportPartners = () => {
  ElMessage.success('合作伙伴导出成功')
}

const batchEdit = () => {
  ElMessage.info('批量编辑功能开发中...')
}

const refreshOrders = () => {
  ElMessage.success('订单已刷新')
}

const addOrder = () => {
  ElMessage.info('添加订单功能开发中...')
}

const exportOrders = () => {
  ElMessage.success('订单导出成功')
}

const batchProcess = () => {
  ElMessage.success('批量处理已启动')
}

const viewOrder = (order) => {
  ElMessage.info(`查看订单详情: ${order.id}`)
}

const processOrder = (order) => {
  ElMessage.success(`处理订单: ${order.id}`)
}

const viewCollaboration = (item) => {
  ElMessage.info(`查看协同项目: ${item.title}`)
}

const processCollaboration = (item) => {
  ElMessage.success(`处理协同项目: ${item.title}`)
}

const refreshNotifications = () => {
  ElMessage.success('通知已刷新')
}

const markAllRead = () => {
  ElMessage.success('全部已读')
}

const viewNotification = (notification) => {
  ElMessage.info(`查看通知: ${notification.title}`)
}

const refreshLogistics = () => {
  ElMessage.success('物流信息已刷新')
}

const trackLogistics = (item) => {
  ElMessage.info(`跟踪物流: ${item.orderId}`)
}

const saveSettings = () => {
  ElMessage.success('协同设置已保存')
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

/* 协同概览卡片 */
.platform-stat {
  background: linear-gradient(135deg, rgba(0, 168, 232, 0.25), rgba(0, 100, 200, 0.35));
}

/* 布局调整 */
.platform-grid {
  display: grid;
  grid-template-columns: 2fr 1fr;
  gap: 20px;
  margin-bottom: 20px;
}

/* 合作伙伴表格样式 */
.partner-name {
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

/* 订单管理样式 */
.order-table {
  margin-bottom: 20px;
}

/* 协同中心样式 */
.collaboration-list {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.collaboration-item {
  display: flex;
  align-items: flex-start;
  gap: 12px;
  padding: 12px;
  background: rgba(0, 30, 60, 0.4);
  border-radius: 8px;
  border-left: 3px solid transparent;
  transition: all 0.3s;
}

.collaboration-item:hover {
  background: rgba(0, 168, 232, 0.1);
}

.collaboration-item.待处理 {
  border-left-color: #1890ff;
}

.collaboration-item.进行中 {
  border-left-color: #ffaa00;
}

.collaboration-item.已完成 {
  border-left-color: #00ff88;
}

.collaboration-icon {
  font-size: 18px;
  color: #00a8e8;
  margin-top: 2px;
}

.collaboration-content {
  flex: 1;
}

.collaboration-title {
  color: #e0f7ff;
  font-size: 13px;
  font-weight: 600;
  margin-bottom: 4px;
}

.collaboration-desc {
  color: rgba(160, 208, 255, 0.7);
  font-size: 11px;
  margin-bottom: 4px;
  line-height: 1.4;
}

.collaboration-meta {
  display: flex;
  gap: 10px;
  font-size: 10px;
  color: rgba(160, 208, 255, 0.5);
}

.collaboration-actions {
  flex-shrink: 0;
  margin-top: 2px;
}

/* 消息通知样式 */
.notification-list {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.notification-item {
  display: flex;
  align-items: flex-start;
  gap: 12px;
  padding: 12px;
  background: rgba(0, 30, 60, 0.4);
  border-radius: 8px;
  transition: all 0.3s;
}

.notification-item:hover {
  background: rgba(0, 168, 232, 0.1);
}

.notification-item.unread {
  border-left: 3px solid #1890ff;
  background: rgba(24, 144, 255, 0.1);
}

.notification-icon {
  font-size: 18px;
  color: #00a8e8;
  margin-top: 2px;
}

.notification-item .notification-icon {
  color: #ff4d4f;
}

.notification-item:nth-child(2) .notification-icon {
  color: #00ff88;
}

.notification-item:nth-child(3) .notification-icon {
  color: #ffaa00;
}

.notification-content {
  flex: 1;
}

.notification-title {
  color: #e0f7ff;
  font-size: 13px;
  font-weight: 600;
  margin-bottom: 4px;
}

.notification-desc {
  color: rgba(160, 208, 255, 0.7);
  font-size: 11px;
  margin-bottom: 4px;
  line-height: 1.4;
}

.notification-time {
  font-size: 10px;
  color: rgba(160, 208, 255, 0.5);
}

.notification-actions {
  flex-shrink: 0;
  margin-top: 2px;
}

/* 物流跟踪样式 */
.logistics-list {
  display: flex;
  flex-direction: column;
  gap: 15px;
}

.logistics-item {
  background: rgba(0, 30, 60, 0.4);
  border: 1px solid rgba(0, 150, 255, 0.2);
  border-radius: 8px;
  padding: 15px;
  transition: all 0.3s;
}

.logistics-item:hover {
  transform: translateY(-2px);
  border-color: rgba(0, 200, 255, 0.4);
}

.logistics-info {
  margin-bottom: 10px;
}

.logistics-title {
  color: #e0f7ff;
  font-size: 14px;
  font-weight: 600;
  margin-bottom: 5px;
}

.logistics-status {
  color: rgba(160, 208, 255, 0.7);
  font-size: 12px;
  margin-bottom: 10px;
}

.logistics-progress {
  margin-bottom: 10px;
}

.logistics-location {
  color: #a0d0ff;
  font-size: 12px;
  font-weight: 600;
}

.logistics-actions {
  display: flex;
  justify-content: flex-end;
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
  .platform-grid {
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