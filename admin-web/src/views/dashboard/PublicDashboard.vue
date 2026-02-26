<template>
  <div class="public-dashboard">
    <div class="dashboard-header">
      <div class="header-left">
        <div class="logo-section">
          <span class="logo-icon">🌊</span>
          <div class="logo-text">
            <span class="title">海洋养殖信息平台</span>
            <span class="subtitle">信息公开 · 服务公众 · 共建透明</span>
          </div>
        </div>
      </div>
      <div class="header-right">
        <div class="header-stats">
          <div class="stat-item">
            <span class="stat-value">12,450</span>
            <span class="stat-label">可溯源产品</span>
          </div>
          <div class="stat-item">
            <span class="stat-value">92%</span>
            <span class="stat-label">水质达标</span>
          </div>
          <div class="stat-item">
            <span class="stat-value">98%</span>
            <span class="stat-label">投诉处理</span>
          </div>
        </div>
      </div>
    </div>

    <div class="main-content">
      <div class="left-section">
        <div class="traceability-panel">
          <div class="panel-header">
            <h3>🔗 一码溯源</h3>
            <div class="blockchain-badge">
              <span class="badge-icon">🛡️</span>
              <span class="badge-text">区块链溯源</span>
            </div>
          </div>
          <div class="trace-search">
            <div class="search-input-wrapper">
              <input type="text" v-model="traceCode" placeholder="请输入产品溯源码..." class="trace-input" />
              <div class="scan-btn" @click="scanQRCode">
                <span class="scan-icon">📷</span>
                <span class="scan-text">扫码</span>
              </div>
            </div>
            <div class="search-btn" @click="searchTraceability">
              <span>立即查询</span>
            </div>
          </div>
          <div class="trace-result" v-if="showTraceResult">
            <div class="result-header">
              <div class="product-image">
                <img :src="traceResult.image" alt="产品图片" />
              </div>
              <div class="product-basic">
                <div class="product-name">{{ traceResult.name }}</div>
                <div class="product-cert">
                  <span class="cert-tag" v-for="cert in traceResult.certifications" :key="cert">{{ cert }}</span>
                </div>
                <div class="product-rating">
                  <span class="rating-label">质量评级:</span>
                  <span class="rating-value">{{ traceResult.rating }}</span>
                </div>
              </div>
            </div>
            <div class="trace-timeline">
              <div class="timeline-title">全流程溯源信息</div>
              <div class="timeline-items">
                <div class="timeline-item" v-for="(stage, index) in traceResult.stages" :key="index">
                  <div class="timeline-dot" :class="stage.status"></div>
                  <div class="timeline-content">
                    <div class="stage-header">
                      <span class="stage-name">{{ stage.name }}</span>
                      <span class="stage-time">{{ stage.time }}</span>
                    </div>
                    <div class="stage-details">
                      <div class="detail-row">
                        <span class="detail-label">负责人:</span>
                        <span class="detail-value">{{ stage.person }}</span>
                      </div>
                      <div class="detail-row">
                        <span class="detail-label">地点:</span>
                        <span class="detail-value">{{ stage.location }}</span>
                      </div>
                      <div class="detail-row" v-if="stage.envData">
                        <span class="detail-label">环境参数:</span>
                        <span class="detail-value env">{{ stage.envData }}</span>
                      </div>
                    </div>
                    <div class="blockchain-hash">
                      <span class="hash-icon">🔗</span>
                      <span class="hash-value">{{ stage.hash }}</span>
                    </div>
                  </div>
                </div>
              </div>
            </div>
          </div>
        </div>

        <div class="water-quality-panel">
          <div class="panel-header">
            <h3>💧 水质监测数据公开</h3>
          </div>
          <div class="quality-filters">
            <div class="filter-group">
              <label>行政区域</label>
              <select v-model="waterFilter.region">
                <option value="all">全部区域</option>
                <option value="guangzhou">广州市</option>
                <option value="foshan">佛山市</option>
                <option value="zhaoqing">肇庆市</option>
              </select>
            </div>
            <div class="filter-group">
              <label>养殖区域</label>
              <select v-model="waterFilter.area">
                <option value="all">全部养殖区</option>
                <option value="nansha">南沙养殖区</option>
                <option value="shunde">顺德养殖区</option>
                <option value="gaoyao">高要养殖区</option>
              </select>
            </div>
            <div class="filter-group">
              <label>时间范围</label>
              <select v-model="waterFilter.timeRange">
                <option value="today">今日</option>
                <option value="week">本周</option>
                <option value="month">本月</option>
                <option value="quarter">本季度</option>
                <option value="year">本年度</option>
              </select>
            </div>
          </div>
          <div class="quality-map">
            <div class="map-placeholder">
              <div class="monitoring-point" v-for="point in monitoringPoints" :key="point.id"
                   :style="{ left: point.x + '%', top: point.y + '%' }"
                   :class="point.status"
                   @click="showPointDetail(point)">
                <span class="point-marker"></span>
                <div class="point-tooltip">
                  <div class="tooltip-title">{{ point.name }}</div>
                  <div class="tooltip-status">{{ point.statusText }}</div>
                </div>
              </div>
            </div>
          </div>
          <div class="quality-data" v-if="selectedPoint">
            <div class="data-header">
              <span class="point-name">{{ selectedPoint.name }}</span>
              <span class="update-time">更新于 {{ selectedPoint.updateTime }}</span>
            </div>
            <div class="data-grid">
              <div class="data-item" v-for="item in selectedPoint.data" :key="item.name">
                <div class="data-name">{{ item.name }}</div>
                <div class="data-value" :class="item.status">{{ item.value }}</div>
                <div class="data-standard">标准: {{ item.standard }}</div>
                <div class="data-bar">
                  <div class="bar-fill" :style="{ width: item.percent + '%' }" :class="item.status"></div>
                </div>
              </div>
            </div>
          </div>
        </div>
      </div>

      <div class="center-section">
        <div class="products-panel">
          <div class="panel-header">
            <h3>🏷️ 可溯源产品</h3>
            <div class="product-count">共 {{ filteredProducts.length }} 个产品</div>
          </div>
          <div class="product-filters">
            <div class="filter-chips">
              <span class="chip" :class="{ active: productFilter.category === 'all' }" @click="productFilter.category = 'all'">全部</span>
              <span class="chip" :class="{ active: productFilter.category === 'fish' }" @click="productFilter.category = 'fish'">鱼类</span>
              <span class="chip" :class="{ active: productFilter.category === 'shrimp' }" @click="productFilter.category = 'shrimp'">虾类</span>
              <span class="chip" :class="{ active: productFilter.category === 'crab' }" @click="productFilter.category = 'crab'">蟹类</span>
              <span class="chip" :class="{ active: productFilter.category === 'shellfish' }" @click="productFilter.category = 'shellfish'">贝类</span>
            </div>
            <div class="filter-selects">
              <select v-model="productFilter.origin">
                <option value="all">全部产地</option>
                <option value="广州">广州</option>
                <option value="佛山">佛山</option>
                <option value="肇庆">肇庆</option>
              </select>
              <select v-model="productFilter.certType">
                <option value="all">全部认证</option>
                <option value="organic">有机认证</option>
                <option value="green">绿色食品</option>
                <option value="pollution">无公害</option>
              </select>
            </div>
          </div>
          <div class="product-grid">
            <div class="product-card" v-for="product in paginatedProducts" :key="product.id" @click="viewProductDetail(product)">
              <div class="product-image">
                <img :src="product.image" :alt="product.name" />
                <div class="product-badge" :class="product.certType">{{ product.certText }}</div>
              </div>
              <div class="product-info">
                <div class="product-name">{{ product.name }}</div>
                <div class="product-meta">
                  <span class="meta-item">📍 {{ product.origin }}</span>
                  <span class="meta-item">🏭 {{ product.company }}</span>
                </div>
                <div class="product-indicators">
                  <div class="indicator" v-for="ind in product.indicators" :key="ind.name">
                    <span class="ind-name">{{ ind.name }}</span>
                    <span class="ind-value" :class="ind.status">{{ ind.value }}</span>
                  </div>
                </div>
              </div>
              <div class="product-action">
                <span>查看详情</span>
              </div>
            </div>
          </div>
          <div class="product-pagination">
            <span class="page-btn" :class="{ disabled: currentPage === 1 }" @click="prevPage">上一页</span>
            <span class="page-info">{{ currentPage }} / {{ totalPages }}</span>
            <span class="page-btn" :class="{ disabled: currentPage === totalPages }" @click="nextPage">下一页</span>
          </div>
        </div>
      </div>

      <div class="right-section">
        <div class="hotspot-panel">
          <div class="panel-header">
            <h3>🔥 公众关心热点</h3>
            <select v-model="hotspotPeriod" class="period-select">
              <option value="week">本周</option>
              <option value="month">本月</option>
            </select>
          </div>
          <div class="hotspot-list">
            <div class="hotspot-item" v-for="item in hotspots" :key="item.id">
              <div class="hotspot-rank" :class="'rank-' + item.rank">{{ item.rank }}</div>
              <div class="hotspot-content">
                <div class="hotspot-title">{{ item.title }}</div>
                <div class="hotspot-tags">
                  <span class="tag" v-for="tag in item.tags" :key="tag">{{ tag }}</span>
                </div>
                <div class="hotspot-stats">
                  <span class="stat">
                    <span class="stat-icon">👁️</span>
                    <span>{{ item.views }}</span>
                  </span>
                  <span class="stat">
                    <span class="stat-icon">💬</span>
                    <span>{{ item.comments }}</span>
                  </span>
                </div>
              </div>
              <div class="hotspot-vote">
                <div class="vote-btn" :class="{ voted: item.myVote === 'support' }" @click="vote(item, 'support')">
                  <span class="vote-icon">👍</span>
                  <span class="vote-count">{{ item.supports }}</span>
                </div>
                <div class="vote-btn" :class="{ voted: item.myVote === 'oppose' }" @click="vote(item, 'oppose')">
                  <span class="vote-icon">👎</span>
                  <span class="vote-count">{{ item.opposes }}</span>
                </div>
              </div>
            </div>
          </div>
        </div>

        <div class="policy-panel">
          <div class="panel-header">
            <h3>📢 政策公告</h3>
            <div class="subscribe-btn" @click="showSubscribeModal = true">
              <span>🔔 订阅</span>
            </div>
          </div>
          <div class="policy-list">
            <div class="policy-item" v-for="policy in policies" :key="policy.id" 
                 :class="{ unread: !policy.read, top: policy.top }">
              <div class="policy-status">
                <span class="status-dot" v-if="!policy.read"></span>
                <span class="top-tag" v-if="policy.top">置顶</span>
              </div>
              <div class="policy-content" @click="viewPolicy(policy)">
                <div class="policy-title">{{ policy.title }}</div>
                <div class="policy-meta">
                  <span class="policy-dept">{{ policy.department }}</span>
                  <span class="policy-date">{{ policy.date }}</span>
                </div>
              </div>
              <div class="policy-arrow">›</div>
            </div>
          </div>
        </div>

        <div class="complaint-panel">
          <div class="panel-header">
            <h3>📝 投诉建议</h3>
          </div>
          <div class="complaint-form">
            <div class="form-group">
              <label>投诉类型</label>
              <select v-model="complaint.type">
                <option value="">请选择类型</option>
                <option value="quality">产品质量问题</option>
                <option value="environment">环境污染问题</option>
                <option value="illegal">违法行为举报</option>
                <option value="service">服务态度问题</option>
                <option value="other">其他问题</option>
              </select>
            </div>
            <div class="form-group">
              <label>投诉对象</label>
              <input type="text" v-model="complaint.target" placeholder="请输入投诉对象" />
            </div>
            <div class="form-group">
              <label>详细内容</label>
              <textarea v-model="complaint.content" placeholder="请详细描述您要投诉的问题..."></textarea>
            </div>
            <div class="form-group">
              <label>上传证据</label>
              <div class="upload-area" @click="uploadEvidence">
                <span class="upload-icon">📎</span>
                <span class="upload-text">点击上传图片或文件</span>
              </div>
            </div>
            <div class="form-group">
              <label>联系方式</label>
              <input type="text" v-model="complaint.contact" placeholder="请输入您的联系方式" />
            </div>
            <div class="submit-btn" @click="submitComplaint">提交投诉</div>
          </div>
          <div class="my-complaints">
            <div class="complaints-header" @click="showMyComplaints = !showMyComplaints">
              <span>我的投诉记录</span>
              <span class="toggle-icon">{{ showMyComplaints ? '▼' : '▶' }}</span>
            </div>
            <div class="complaints-list" v-if="showMyComplaints">
              <div class="complaint-record" v-for="record in myComplaints" :key="record.id">
                <div class="record-header">
                  <span class="record-type">{{ record.typeText }}</span>
                  <span class="record-status" :class="record.status">{{ record.statusText }}</span>
                </div>
                <div class="record-content">{{ record.content }}</div>
                <div class="record-progress">
                  <div class="progress-bar">
                    <div class="progress-fill" :style="{ width: record.progress + '%' }"></div>
                  </div>
                  <div class="progress-text">{{ record.progressText }}</div>
                </div>
                <div class="record-time">提交时间: {{ record.submitTime }}</div>
              </div>
            </div>
          </div>
        </div>
      </div>
    </div>

    <div class="subscribe-modal" v-if="showSubscribeModal" @click.self="showSubscribeModal = false">
      <div class="modal-content">
        <div class="modal-header">
          <h3>订阅政策通知</h3>
          <span class="close-btn" @click="showSubscribeModal = false">✕</span>
        </div>
        <div class="modal-body">
          <div class="subscribe-group">
            <div class="group-title">选择关注部门</div>
            <div class="checkbox-group">
              <label class="checkbox-item" v-for="dept in departments" :key="dept.value">
                <input type="checkbox" v-model="subscribeSettings.departments" :value="dept.value" />
                <span>{{ dept.label }}</span>
              </label>
            </div>
          </div>
          <div class="subscribe-group">
            <div class="group-title">选择政策主题</div>
            <div class="checkbox-group">
              <label class="checkbox-item" v-for="theme in themes" :key="theme.value">
                <input type="checkbox" v-model="subscribeSettings.themes" :value="theme.value" />
                <span>{{ theme.label }}</span>
              </label>
            </div>
          </div>
          <div class="subscribe-group">
            <div class="group-title">推送方式</div>
            <div class="channel-options">
              <label class="channel-item">
                <input type="checkbox" v-model="subscribeSettings.channels" value="site" />
                <span class="channel-icon">🔔</span>
                <span>站内消息</span>
              </label>
              <label class="channel-item">
                <input type="checkbox" v-model="subscribeSettings.channels" value="sms" />
                <span class="channel-icon">📱</span>
                <span>短信通知</span>
              </label>
              <label class="channel-item">
                <input type="checkbox" v-model="subscribeSettings.channels" value="email" />
                <span class="channel-icon">📧</span>
                <span>邮件通知</span>
              </label>
            </div>
          </div>
        </div>
        <div class="modal-footer">
          <div class="cancel-btn" @click="showSubscribeModal = false">取消</div>
          <div class="confirm-btn" @click="saveSubscribe">确认订阅</div>
        </div>
      </div>
    </div>

    <div class="product-detail-modal" v-if="showProductDetail" @click.self="showProductDetail = false">
      <div class="modal-content large">
        <div class="modal-header">
          <h3>产品详情</h3>
          <span class="close-btn" @click="showProductDetail = false">✕</span>
        </div>
        <div class="modal-body" v-if="selectedProduct">
          <div class="detail-top">
            <div class="detail-image">
              <img :src="selectedProduct.image" :alt="selectedProduct.name" />
            </div>
            <div class="detail-basic">
              <div class="detail-name">{{ selectedProduct.name }}</div>
              <div class="detail-certifications">
                <span class="cert-tag" v-for="cert in selectedProduct.certifications" :key="cert">{{ cert }}</span>
              </div>
              <div class="detail-info-grid">
                <div class="info-item">
                  <span class="info-label">产地</span>
                  <span class="info-value">{{ selectedProduct.origin }}</span>
                </div>
                <div class="info-item">
                  <span class="info-label">养殖企业</span>
                  <span class="info-value">{{ selectedProduct.company }}</span>
                </div>
                <div class="info-item">
                  <span class="info-label">养殖周期</span>
                  <span class="info-value">{{ selectedProduct.cycle }}</span>
                </div>
                <div class="info-item">
                  <span class="info-label">溯源码</span>
                  <span class="info-value code">{{ selectedProduct.traceCode }}</span>
                </div>
              </div>
            </div>
          </div>
          <div class="detail-report">
            <h4>检测报告</h4>
            <div class="report-table">
              <div class="report-header">
                <span>检测项目</span>
                <span>检测结果</span>
                <span>标准限值</span>
                <span>判定</span>
              </div>
              <div class="report-row" v-for="item in selectedProduct.report" :key="item.name">
                <span>{{ item.name }}</span>
                <span>{{ item.value }}</span>
                <span>{{ item.standard }}</span>
                <span class="result" :class="item.result">{{ item.resultText }}</span>
              </div>
            </div>
          </div>
          <div class="detail-purchase">
            <h4>购买渠道</h4>
            <div class="purchase-channels">
              <div class="channel-item" v-for="channel in selectedProduct.channels" :key="channel.name">
                <span class="channel-name">{{ channel.name }}</span>
                <span class="channel-price">¥{{ channel.price }}/斤</span>
                <span class="channel-link">前往购买 ›</span>
              </div>
            </div>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, computed } from 'vue'
import { ElMessage } from 'element-plus'

const traceCode = ref('')
const showTraceResult = ref(false)
const hotspotPeriod = ref('week')
const selectedHotspot = ref(null)
const newComment = ref('')
const showSubscribeModal = ref(false)
const showProductDetail = ref(false)
const selectedProduct = ref(null)
const showMyComplaints = ref(false)
const currentPage = ref(1)
const pageSize = 12

const waterFilter = reactive({
  region: 'all',
  area: 'all',
  timeRange: 'today'
})

const productFilter = reactive({
  category: 'all',
  origin: 'all',
  certType: 'all'
})

const complaint = reactive({
  type: '',
  target: '',
  content: '',
  contact: ''
})

const subscribeSettings = reactive({
  departments: [],
  themes: [],
  channels: ['site']
})

const traceResult = reactive({
  image: 'https://via.placeholder.com/200x150?text=生鱼',
  name: '恒兴南沙生鱼',
  certifications: ['绿色食品认证', '无公害农产品', '有机认证'],
  rating: 'A级',
  stages: [
    { name: '苗种培育', time: '2025-03-15', person: '张技术员', location: '广州南沙苗种场', envData: '水温25°C, 溶氧6.8mg/L', status: 'completed', hash: '0x8a7b...3f2d' },
    { name: '养殖管理', time: '2025-03-15 ~ 2025-08-10', person: '陈志强', location: '恒兴南沙基地生鱼养殖区', envData: '水温26-30°C, pH 7.6', status: 'completed', hash: '0x6c5d...9e1a' },
    { name: '加工处理', time: '2025-08-11', person: '王主管', location: '广州水产品加工厂', envData: '车间温度4°C', status: 'completed', hash: '0x4b3c...7d8f' },
    { name: '质量检测', time: '2025-08-12', person: '检测中心', location: '广州质检中心', envData: '', status: 'completed', hash: '0x2a1b...5c6e' },
    { name: '流通销售', time: '2025-08-15', person: '销售部', location: '广州水产市场', envData: '', status: 'current', hash: '0x9f8e...1a2b' }
  ]
})

const monitoringPoints = reactive([
  { id: 1, name: '恒兴南沙1号监测点', x: 25, y: 30, status: 'good', statusText: '优良', updateTime: '10:30', data: [
    { name: '溶解氧', value: '7.5mg/L', standard: '≥5mg/L', percent: 88, status: 'good' },
    { name: 'pH值', value: '7.8', standard: '7.0-8.5', percent: 75, status: 'good' },
    { name: '氨氮', value: '0.15mg/L', standard: '≤0.3mg/L', percent: 50, status: 'good' },
    { name: '透明度', value: '1.3m', standard: '≥0.8m', percent: 81, status: 'good' }
  ]},
  { id: 2, name: '太二顺德2号监测点', x: 60, y: 45, status: 'warning', statusText: '轻度异常', updateTime: '10:25', data: [
    { name: '溶解氧', value: '6.2mg/L', standard: '≥5mg/L', percent: 78, status: 'warning' },
    { name: 'pH值', value: '7.2', standard: '7.0-8.5', percent: 65, status: 'good' },
    { name: '氨氮', value: '0.28mg/L', standard: '≤0.3mg/L', percent: 93, status: 'warning' },
    { name: '透明度', value: '1.0m', standard: '≥0.8m', percent: 63, status: 'good' }
  ]},
  { id: 3, name: '番禺3号监测点', x: 45, y: 70, status: 'good', statusText: '优良', updateTime: '10:20', data: [
    { name: '溶解氧', value: '7.8mg/L', standard: '≥5mg/L', percent: 95, status: 'good' },
    { name: 'pH值', value: '7.5', standard: '7.0-8.5', percent: 70, status: 'good' },
    { name: '氨氮', value: '0.12mg/L', standard: '≤0.3mg/L', percent: 40, status: 'good' },
    { name: '透明度', value: '1.5m', standard: '≥0.8m', percent: 94, status: 'good' }
  ]},
  { id: 4, name: '肇庆高要4号监测点', x: 75, y: 25, status: 'good', statusText: '优良', updateTime: '10:15', data: [
    { name: '溶解氧', value: '7.2mg/L', standard: '≥5mg/L', percent: 88, status: 'good' },
    { name: 'pH值', value: '7.6', standard: '7.0-8.5', percent: 72, status: 'good' },
    { name: '氨氮', value: '0.18mg/L', standard: '≤0.3mg/L', percent: 60, status: 'good' },
    { name: '透明度', value: '1.2m', standard: '≥0.8m', percent: 75, status: 'good' }
  ]}
])

const selectedPoint = ref(monitoringPoints[0])

const products = reactive([
  { id: 1, name: '恒兴南沙生鱼', image: 'https://via.placeholder.com/200x150?text=生鱼', origin: '广州', company: '恒兴水产', category: 'fish', certType: 'organic', certText: '有机', indicators: [{ name: '蛋白质', value: '19.2g', status: 'good' }, { name: '脂肪', value: '2.8g', status: 'good' }], certifications: ['有机认证', '绿色食品'], cycle: '150天', traceCode: 'GZ2025081500001', report: [{ name: '汞', value: '0.02mg/kg', standard: '≤0.5mg/kg', result: 'pass', resultText: '合格' }, { name: '铅', value: '0.05mg/kg', standard: '≤0.5mg/kg', result: 'pass', resultText: '合格' }, { name: '镉', value: '0.01mg/kg', standard: '≤0.1mg/kg', result: 'pass', resultText: '合格' }], channels: [{ name: '京东生鲜', price: '58' }, { name: '盒马鲜生', price: '62' }] },
  { id: 2, name: '恒兴罗氏沼虾', image: 'https://via.placeholder.com/200x150?text=罗虾', origin: '广州', company: '恒兴水产', category: 'shrimp', certType: 'green', certText: '绿色', indicators: [{ name: '蛋白质', value: '20.5g', status: 'good' }, { name: '脂肪', value: '1.2g', status: 'good' }], certifications: ['绿色食品认证'], cycle: '120天', traceCode: 'GZ2025081500002', report: [{ name: '汞', value: '0.01mg/kg', standard: '≤0.5mg/kg', result: 'pass', resultText: '合格' }, { name: '铅', value: '0.03mg/kg', standard: '≤0.5mg/kg', result: 'pass', resultText: '合格' }], channels: [{ name: '永辉超市', price: '68' }, { name: '美团买菜', price: '72' }] },
  { id: 3, name: '太二加州鲈', image: 'https://via.placeholder.com/200x150?text=鲈鱼', origin: '佛山', company: '太二水产', category: 'fish', certType: 'pollution', certText: '无公害', indicators: [{ name: '蛋白质', value: '18.8g', status: 'good' }, { name: '脂肪', value: '2.5g', status: 'good' }], certifications: ['无公害农产品'], cycle: '180天', traceCode: 'FS2025081500003', report: [{ name: '汞', value: '0.03mg/kg', standard: '≤0.5mg/kg', result: 'pass', resultText: '合格' }], channels: [{ name: '天猫生鲜', price: '78' }] },
  { id: 4, name: '番禺草鱼', image: 'https://via.placeholder.com/200x150?text=草鱼', origin: '广州', company: '番禺水产', category: 'fish', certType: 'green', certText: '绿色', indicators: [{ name: '蛋白质', value: '17.5g', status: 'good' }, { name: '脂肪', value: '3.5g', status: 'good' }], certifications: ['绿色食品认证'], cycle: '200天', traceCode: 'GZ2025081500004', report: [{ name: '汞', value: '0.02mg/kg', standard: '≤0.5mg/kg', result: 'pass', resultText: '合格' }], channels: [{ name: '拼多多', price: '22' }] },
  { id: 5, name: '南海加州鲈', image: 'https://via.placeholder.com/200x150?text=加州鲈', origin: '佛山', company: '南海水产', category: 'fish', certType: 'organic', certText: '有机', indicators: [{ name: '蛋白质', value: '19.5g', status: 'good' }, { name: '脂肪', value: '2.2g', status: 'good' }], certifications: ['有机认证'], cycle: '160天', traceCode: 'FS2025081500005', report: [], channels: [] },
  { id: 6, name: '高要罗非鱼', image: 'https://via.placeholder.com/200x150?text=罗非鱼', origin: '肇庆', company: '高要水产', category: 'fish', certType: 'organic', certText: '有机', indicators: [{ name: '蛋白质', value: '18.2g', status: 'good' }, { name: '脂肪', value: '1.8g', status: 'good' }], certifications: ['有机认证', '绿色食品'], cycle: '180天', traceCode: 'ZQ2025081500006', report: [], channels: [] },
  { id: 7, name: '顺德鳜鱼', image: 'https://via.placeholder.com/200x150?text=鳜鱼', origin: '佛山', company: '太二水产', category: 'fish', certType: 'green', certText: '绿色', indicators: [{ name: '蛋白质', value: '19.8g', status: 'good' }], certifications: ['绿色食品认证'], cycle: '200天', traceCode: 'FS2025081500007', report: [], channels: [] },
  { id: 8, name: '南沙鲢鱼', image: 'https://via.placeholder.com/200x150?text=鲢鱼', origin: '广州', company: '番禺水产', category: 'fish', certType: 'pollution', certText: '无公害', indicators: [{ name: '蛋白质', value: '16.8g', status: 'good' }], certifications: ['无公害农产品'], cycle: '180天', traceCode: 'GZ2025081500008', report: [], channels: [] }
])

const filteredProducts = computed(() => {
  return products.filter(p => {
    if (productFilter.category !== 'all' && p.category !== productFilter.category) return false
    if (productFilter.origin !== 'all' && p.origin !== productFilter.origin) return false
    if (productFilter.certType !== 'all' && p.certType !== productFilter.certType) return false
    return true
  })
})

const totalPages = computed(() => Math.ceil(filteredProducts.value.length / pageSize))

const paginatedProducts = computed(() => {
  const start = (currentPage.value - 1) * pageSize
  return filteredProducts.value.slice(start, start + pageSize)
})

const hotspots = reactive([
  { id: 1, rank: 1, title: '养殖海域水质监测结果公开', tags: ['水质', '监测'], views: 12580, comments: 328, supports: 892, opposes: 23, myVote: null },
  { id: 2, rank: 2, title: '水产品质量追溯体系建设', tags: ['溯源', '安全'], views: 9870, comments: 256, supports: 756, opposes: 18, myVote: null },
  { id: 3, rank: 3, title: '养殖环保设施建设进展', tags: ['环保', '设施'], views: 8650, comments: 189, supports: 623, opposes: 45, myVote: null },
  { id: 4, rank: 4, title: '养殖技术培训与指导需求', tags: ['技术', '培训'], views: 7420, comments: 156, supports: 534, opposes: 12, myVote: null }
])

const policies = reactive([
  { id: 1, title: '关于开展养殖水域夏季环境监测的通知', department: '广东省农业农村厅', date: '2025-08-10', read: false, top: true },
  { id: 2, title: '广东省水产养殖质量安全提升行动方案', department: '广东省市场监管局', date: '2025-08-05', read: false, top: true },
  { id: 3, title: '养殖产品溯源标识管理办法（试行）', department: '广东省水产技术推广总站', date: '2025-07-28', read: true, top: false },
  { id: 4, title: '2025年水产养殖技术培训班报名通知', department: '广东省水产技术站', date: '2025-07-20', read: true, top: false }
])

const myComplaints = reactive([
  { id: 1, typeText: '环境污染', content: '反映某养殖区排放口水质异常问题', status: 'processing', statusText: '处理中', progress: 60, progressText: '已转交环保部门', submitTime: '2025-08-10 09:30' },
  { id: 2, typeText: '产品质量', content: '购买的水产品存在质量问题', status: 'completed', statusText: '已完成', progress: 100, progressText: '已处理完成', submitTime: '2025-08-05 14:20' }
])

const departments = [
  { label: '环保局', value: 'env' },
  { label: '农业农村局', value: 'agri' },
  { label: '市场监管局', value: 'market' },
  { label: '水产技术站', value: 'fishery' }
]

const themes = [
  { label: '水质监测', value: 'water' },
  { label: '产品质量', value: 'quality' },
  { label: '养殖技术', value: 'tech' },
  { label: '政策法规', value: 'policy' }
]

const scanQRCode = () => {
  ElMessage.info('正在打开摄像头...')
}

const searchTraceability = () => {
  if (!traceCode.value) {
    ElMessage.warning('请输入溯源码')
    return
  }
  showTraceResult.value = true
}

const showPointDetail = (point) => {
  selectedPoint.value = point
}

const viewProductDetail = (product) => {
  selectedProduct.value = product
  showProductDetail.value = true
}

const prevPage = () => {
  if (currentPage.value > 1) currentPage.value--
}

const nextPage = () => {
  if (currentPage.value < totalPages.value) currentPage.value++
}

const vote = (item, type) => {
  if (item.myVote === type) {
    item.myVote = null
    if (type === 'support') item.supports--
    else item.opposes--
  } else {
    if (item.myVote) {
      if (item.myVote === 'support') item.supports--
      else item.opposes--
    }
    item.myVote = type
    if (type === 'support') item.supports++
    else item.opposes++
  }
}

const viewPolicy = (policy) => {
  policy.read = true
  ElMessage.info(`查看政策: ${policy.title}`)
}

const saveSubscribe = () => {
  showSubscribeModal.value = false
  ElMessage.success('订阅设置已保存')
}

const uploadEvidence = () => {
  ElMessage.info('请选择要上传的文件')
}

const submitComplaint = () => {
  if (!complaint.type || !complaint.content) {
    ElMessage.warning('请填写完整信息')
    return
  }
  ElMessage.success('投诉提交成功，我们将尽快处理')
  complaint.type = ''
  complaint.target = ''
  complaint.content = ''
  complaint.contact = ''
}
</script>

<style scoped>
.public-dashboard {
  min-height: 80vh;
  background: linear-gradient(180deg, #0a1628 0%, #0d2137 100%);
  padding: 20px;
  overflow: auto;
}

.dashboard-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 16px 24px;
  background: rgba(13, 33, 55, 0.8);
  border: 1px solid rgba(0, 195, 255, 0.2);
  border-radius: 16px;
  margin-bottom: 10px;
}

.logo-section {
  display: flex;
  align-items: center;
  gap: 16px;
}

.logo-icon {
  font-size: 40px;
}

.logo-text {
  display: flex;
  flex-direction: column;
}

.title {
  font-size: 24px;
  font-weight: 700;
  color: #fff;
}

.subtitle {
  font-size: 14px;
  color: #6b8cae;
}

.header-stats {
  display: flex;
  gap: 32px;
}

.header-stats .stat-item {
  text-align: center;
}

.header-stats .stat-value {
  font-size: 24px;
  font-weight: 700;
  color: #00c3ff;
}

.header-stats .stat-label {
  font-size: 13px;
  color: #6b8cae;
}

.main-content {
  display: grid;
  grid-template-columns: 1fr 1.5fr 1fr;
  gap: 20px;
}

.left-section,
.right-section {
  display: flex;
  flex-direction: column;
  gap: 20px;
}

.center-section {
  display: flex;
  flex-direction: column;
  gap: 20px;
}

.traceability-panel,
.water-quality-panel,
.products-panel,
.hotspot-panel,
.policy-panel,
.complaint-panel {
  background: rgba(13, 33, 55, 0.8);
  border: 1px solid rgba(0, 195, 255, 0.2);
  border-radius: 16px;
  overflow: hidden;
}

.panel-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 16px 20px;
  border-bottom: 1px solid rgba(0, 195, 255, 0.1);
}

.panel-header h3 {
  font-size: 16px;
  font-weight: 600;
  color: #fff;
  margin: 0;
}

.blockchain-badge {
  display: flex;
  align-items: center;
  gap: 6px;
  padding: 6px 12px;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  border-radius: 20px;
}

.badge-icon {
  font-size: 14px;
}

.badge-text {
  font-size: 12px;
  font-weight: 600;
  color: #fff;
}

.trace-search {
  padding: 16px;
}

.search-input-wrapper {
  display: flex;
  gap: 8px;
  margin-bottom: 12px;
}

.trace-input {
  flex: 1;
  padding: 12px 16px;
  background: rgba(10, 22, 40, 0.8);
  border: 1px solid rgba(0, 195, 255, 0.3);
  border-radius: 10px;
  font-size: 14px;
  color: #fff;
}

.trace-input::placeholder {
  color: #6b8cae;
}

.scan-btn {
  display: flex;
  align-items: center;
  gap: 6px;
  padding: 0 16px;
  background: rgba(0, 195, 255, 0.1);
  border: 1px solid rgba(0, 195, 255, 0.3);
  border-radius: 10px;
  cursor: pointer;
}

.scan-icon {
  font-size: 18px;
}

.scan-text {
  font-size: 13px;
  color: #00c3ff;
}

.search-btn {
  padding: 12px;
  background: linear-gradient(135deg, #00c3ff 0%, #0080ff 100%);
  border-radius: 10px;
  text-align: center;
  font-size: 14px;
  font-weight: 600;
  color: #fff;
  cursor: pointer;
  transition: all 0.3s;
}

.search-btn:hover {
  transform: scale(1.02);
}

.trace-result {
  padding: 16px;
  border-top: 1px solid rgba(0, 195, 255, 0.1);
}

.result-header {
  display: flex;
  gap: 16px;
  margin-bottom: 16px;
}

.product-image {
  width: 100px;
  height: 75px;
  border-radius: 8px;
  overflow: hidden;
}

.product-image img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.product-basic {
  flex: 1;
}

.product-name {
  font-size: 18px;
  font-weight: 600;
  color: #fff;
  margin-bottom: 8px;
}

.product-cert {
  display: flex;
  gap: 8px;
  margin-bottom: 8px;
  flex-wrap: wrap;
}

.cert-tag {
  padding: 4px 10px;
  background: rgba(0, 200, 83, 0.2);
  border-radius: 10px;
  font-size: 11px;
  color: #00c853;
}

.product-rating {
  font-size: 13px;
}

.rating-label {
  color: #6b8cae;
}

.rating-value {
  color: #ffaa00;
  font-weight: 600;
}

.trace-timeline {
  background: rgba(10, 22, 40, 0.6);
  border-radius: 10px;
  padding: 16px;
}

.timeline-title {
  font-size: 14px;
  font-weight: 600;
  color: #fff;
  margin-bottom: 16px;
}

.timeline-items {
  position: relative;
}

.timeline-item {
  display: flex;
  gap: 12px;
  padding-bottom: 16px;
  position: relative;
}

.timeline-item:last-child {
  padding-bottom: 0;
}

.timeline-item::before {
  content: '';
  position: absolute;
  left: 8px;
  top: 20px;
  width: 2px;
  height: calc(100% - 20px);
  background: rgba(0, 195, 255, 0.3);
}

.timeline-item:last-child::before {
  display: none;
}

.timeline-dot {
  width: 18px;
  height: 18px;
  border-radius: 50%;
  background: rgba(0, 195, 255, 0.3);
  border: 2px solid #00c3ff;
  flex-shrink: 0;
  z-index: 1;
}

.timeline-dot.current {
  background: #00c3ff;
  box-shadow: 0 0 10px rgba(0, 195, 255, 0.5);
}

.timeline-content {
  flex: 1;
}

.stage-header {
  display: flex;
  justify-content: space-between;
  margin-bottom: 8px;
}

.stage-name {
  font-size: 14px;
  font-weight: 600;
  color: #fff;
}

.stage-time {
  font-size: 12px;
  color: #6b8cae;
}

.stage-details {
  margin-bottom: 8px;
}

.detail-row {
  display: flex;
  font-size: 12px;
  margin-bottom: 4px;
}

.detail-label {
  color: #6b8cae;
  width: 60px;
}

.detail-value {
  color: #a0dfff;
}

.detail-value.env {
  color: #00c853;
}

.blockchain-hash {
  display: flex;
  align-items: center;
  gap: 6px;
  padding: 6px 10px;
  background: rgba(102, 126, 234, 0.2);
  border-radius: 6px;
}

.hash-icon {
  font-size: 12px;
}

.hash-value {
  font-size: 11px;
  color: #667eea;
  font-family: monospace;
}

.quality-filters {
  display: flex;
  gap: 12px;
  padding: 16px;
  flex-wrap: wrap;
}

.filter-group {
  display: flex;
  flex-direction: column;
  gap: 6px;
}

.filter-group label {
  font-size: 12px;
  color: #6b8cae;
}

.filter-group select {
  padding: 8px 12px;
  background: rgba(10, 22, 40, 0.8);
  border: 1px solid rgba(0, 195, 255, 0.3);
  border-radius: 8px;
  font-size: 13px;
  color: #fff;
  min-width: 120px;
}

.quality-map {
  padding: 0 16px;
}

.map-placeholder {
  position: relative;
  height: 200px;
  background: rgba(10, 22, 40, 0.6);
  border-radius: 10px;
  background-image: url('data:image/svg+xml,<svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 100 100"><path d="M0 50 Q25 30 50 50 T100 50" stroke="%2300c3ff" stroke-width="0.5" fill="none" opacity="0.3"/><path d="M0 60 Q25 40 50 60 T100 60" stroke="%2300c3ff" stroke-width="0.5" fill="none" opacity="0.3"/><path d="M0 70 Q25 50 50 70 T100 70" stroke="%2300c3ff" stroke-width="0.5" fill="none" opacity="0.3"/></svg>');
  background-size: cover;
}

.monitoring-point {
  position: absolute;
  cursor: pointer;
}

.point-marker {
  display: block;
  width: 16px;
  height: 16px;
  border-radius: 50%;
  background: #00c853;
  box-shadow: 0 0 10px rgba(0, 200, 83, 0.5);
  animation: pulse 2s infinite;
}

.monitoring-point.warning .point-marker {
  background: #ffaa00;
  box-shadow: 0 0 10px rgba(255, 170, 0, 0.5);
}

@keyframes pulse {
  0%, 100% { transform: scale(1); opacity: 1; }
  50% { transform: scale(1.3); opacity: 0.7; }
}

.point-tooltip {
  position: absolute;
  bottom: 100%;
  left: 50%;
  transform: translateX(-50%);
  padding: 8px 12px;
  background: rgba(13, 33, 55, 0.95);
  border: 1px solid rgba(0, 195, 255, 0.3);
  border-radius: 8px;
  white-space: nowrap;
  opacity: 0;
  pointer-events: none;
  transition: all 0.3s;
}

.monitoring-point:hover .point-tooltip {
  opacity: 1;
}

.tooltip-title {
  font-size: 12px;
  font-weight: 600;
  color: #fff;
}

.tooltip-status {
  font-size: 11px;
  color: #00c853;
}

.quality-data {
  padding: 16px;
}

.data-header {
  display: flex;
  justify-content: space-between;
  margin-bottom: 12px;
}

.point-name {
  font-size: 14px;
  font-weight: 600;
  color: #fff;
}

.update-time {
  font-size: 12px;
  color: #6b8cae;
}

.data-grid {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 12px;
}

.data-item {
  padding: 12px;
  background: rgba(10, 22, 40, 0.6);
  border-radius: 8px;
}

.data-name {
  font-size: 12px;
  color: #6b8cae;
  margin-bottom: 4px;
}

.data-value {
  font-size: 18px;
  font-weight: 600;
  color: #fff;
}

.data-value.good {
  color: #00c853;
}

.data-value.warning {
  color: #ffaa00;
}

.data-standard {
  font-size: 11px;
  color: #6b8cae;
  margin-top: 4px;
}

.data-bar {
  height: 4px;
  background: rgba(0, 195, 255, 0.2);
  border-radius: 2px;
  margin-top: 8px;
}

.bar-fill {
  height: 100%;
  border-radius: 2px;
}

.bar-fill.good {
  background: linear-gradient(90deg, #00c853 0%, #00a844 100%);
}

.bar-fill.warning {
  background: linear-gradient(90deg, #ffaa00 0%, #ff8800 100%);
}

.product-count {
  font-size: 14px;
  color: #00c3ff;
}

.product-filters {
  padding: 16px;
  border-bottom: 1px solid rgba(0, 195, 255, 0.1);
}

.filter-chips {
  display: flex;
  gap: 8px;
  margin-bottom: 12px;
  flex-wrap: wrap;
}

.chip {
  padding: 6px 14px;
  background: rgba(0, 195, 255, 0.1);
  border: 1px solid rgba(0, 195, 255, 0.3);
  border-radius: 20px;
  font-size: 13px;
  color: #a0dfff;
  cursor: pointer;
  transition: all 0.3s;
}

.chip.active {
  background: rgba(0, 195, 255, 0.3);
  color: #fff;
}

.filter-selects {
  display: flex;
  gap: 12px;
}

.filter-selects select {
  flex: 1;
  padding: 8px 12px;
  background: rgba(10, 22, 40, 0.8);
  border: 1px solid rgba(0, 195, 255, 0.3);
  border-radius: 8px;
  font-size: 13px;
  color: #fff;
}

.product-grid {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 16px;
  padding: 16px;
}

.product-card {
  background: rgba(10, 22, 40, 0.6);
  border: 1px solid rgba(0, 195, 255, 0.15);
  border-radius: 12px;
  overflow: hidden;
  cursor: pointer;
  transition: all 0.3s;
}

.product-card:hover {
  border-color: rgba(0, 195, 255, 0.4);
  transform: translateY(-2px);
}

.product-card .product-image {
  position: relative;
  width: 100%;
  height: 120px;
}

.product-card .product-image img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.product-badge {
  position: absolute;
  top: 8px;
  right: 8px;
  padding: 4px 10px;
  border-radius: 10px;
  font-size: 11px;
  font-weight: 600;
}

.product-badge.organic {
  background: rgba(0, 200, 83, 0.9);
  color: #fff;
}

.product-badge.green {
  background: rgba(0, 195, 255, 0.9);
  color: #fff;
}

.product-badge.pollution {
  background: rgba(255, 170, 0, 0.9);
  color: #fff;
}

.product-card .product-info {
  padding: 12px;
}

.product-card .product-name {
  font-size: 15px;
  font-weight: 600;
  color: #fff;
  margin-bottom: 8px;
}

.product-meta {
  display: flex;
  flex-direction: column;
  gap: 4px;
  margin-bottom: 8px;
}

.meta-item {
  font-size: 12px;
  color: #6b8cae;
}

.product-indicators {
  display: flex;
  gap: 12px;
}

.indicator {
  display: flex;
  flex-direction: column;
}

.ind-name {
  font-size: 11px;
  color: #6b8cae;
}

.ind-value {
  font-size: 13px;
  font-weight: 600;
  color: #00c853;
}

.product-action {
  padding: 10px;
  text-align: center;
  background: rgba(0, 195, 255, 0.1);
  font-size: 13px;
  color: #00c3ff;
}

.product-pagination {
  display: flex;
  justify-content: center;
  align-items: center;
  gap: 16px;
  padding: 16px;
  border-top: 1px solid rgba(0, 195, 255, 0.1);
}

.page-btn {
  padding: 8px 16px;
  background: rgba(0, 195, 255, 0.1);
  border-radius: 8px;
  font-size: 13px;
  color: #00c3ff;
  cursor: pointer;
}

.page-btn.disabled {
  opacity: 0.5;
  cursor: not-allowed;
}

.page-info {
  font-size: 14px;
  color: #fff;
}

.period-select {
  padding: 6px 12px;
  background: rgba(10, 22, 40, 0.8);
  border: 1px solid rgba(0, 195, 255, 0.3);
  border-radius: 8px;
  font-size: 13px;
  color: #fff;
}

.hotspot-list {
  padding: 16px;
}

.hotspot-item {
  display: flex;
  align-items: flex-start;
  gap: 12px;
  padding: 12px;
  background: rgba(10, 22, 40, 0.6);
  border-radius: 10px;
  margin-bottom: 10px;
}

.hotspot-rank {
  width: 28px;
  height: 28px;
  display: flex;
  align-items: center;
  justify-content: center;
  border-radius: 8px;
  font-size: 14px;
  font-weight: 700;
  flex-shrink: 0;
}

.hotspot-rank.rank-1 {
  background: linear-gradient(135deg, #ffd700 0%, #ffaa00 100%);
  color: #fff;
}

.hotspot-rank.rank-2 {
  background: linear-gradient(135deg, #c0c0c0 0%, #a0a0a0 100%);
  color: #fff;
}

.hotspot-rank.rank-3 {
  background: linear-gradient(135deg, #cd7f32 0%, #a0522d 100%);
  color: #fff;
}

.hotspot-rank.rank-4 {
  background: rgba(0, 195, 255, 0.2);
  color: #00c3ff;
}

.hotspot-content {
  flex: 1;
}

.hotspot-title {
  font-size: 14px;
  font-weight: 600;
  color: #fff;
  margin-bottom: 6px;
}

.hotspot-tags {
  display: flex;
  gap: 6px;
  margin-bottom: 6px;
}

.tag {
  padding: 2px 8px;
  background: rgba(0, 195, 255, 0.1);
  border-radius: 10px;
  font-size: 11px;
  color: #a0dfff;
}

.hotspot-stats {
  display: flex;
  gap: 12px;
}

.hotspot-stats .stat {
  display: flex;
  align-items: center;
  gap: 4px;
  font-size: 12px;
  color: #6b8cae;
}

.hotspot-vote {
  display: flex;
  flex-direction: column;
  gap: 6px;
}

.vote-btn {
  display: flex;
  align-items: center;
  gap: 4px;
  padding: 6px 10px;
  background: rgba(0, 195, 255, 0.1);
  border-radius: 8px;
  cursor: pointer;
  transition: all 0.3s;
}

.vote-btn.voted {
  background: rgba(0, 195, 255, 0.3);
}

.vote-icon {
  font-size: 14px;
}

.vote-count {
  font-size: 12px;
  color: #a0dfff;
}

.subscribe-btn {
  padding: 8px 16px;
  background: linear-gradient(135deg, #00c3ff 0%, #0080ff 100%);
  border-radius: 20px;
  font-size: 13px;
  font-weight: 600;
  color: #fff;
  cursor: pointer;
}

.policy-list {
  padding: 16px;
}

.policy-item {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 12px;
  background: rgba(10, 22, 40, 0.6);
  border-radius: 10px;
  margin-bottom: 8px;
  cursor: pointer;
  transition: all 0.3s;
}

.policy-item:hover {
  background: rgba(0, 195, 255, 0.1);
}

.policy-item.unread {
  border-left: 3px solid #00c3ff;
}

.policy-item.top {
  background: rgba(255, 170, 0, 0.1);
}

.policy-status {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 4px;
}

.status-dot {
  width: 8px;
  height: 8px;
  background: #00c3ff;
  border-radius: 50%;
}

.top-tag {
  padding: 2px 6px;
  background: #ff4d4f;
  border-radius: 4px;
  font-size: 10px;
  color: #fff;
}

.policy-content {
  flex: 1;
}

.policy-title {
  font-size: 14px;
  font-weight: 600;
  color: #fff;
  margin-bottom: 4px;
}

.policy-meta {
  display: flex;
  gap: 12px;
}

.policy-dept {
  font-size: 12px;
  color: #00c3ff;
}

.policy-date {
  font-size: 12px;
  color: #6b8cae;
}

.policy-arrow {
  font-size: 18px;
  color: #6b8cae;
}

.complaint-form {
  padding: 16px;
}

.form-group {
  margin-bottom: 16px;
}

.form-group label {
  display: block;
  font-size: 13px;
  color: #a0dfff;
  margin-bottom: 8px;
}

.form-group select,
.form-group input,
.form-group textarea {
  width: 100%;
  padding: 10px 14px;
  background: rgba(10, 22, 40, 0.8);
  border: 1px solid rgba(0, 195, 255, 0.3);
  border-radius: 8px;
  font-size: 14px;
  color: #fff;
  box-sizing: border-box;
}

.form-group textarea {
  min-height: 80px;
  resize: vertical;
}

.upload-area {
  display: flex;
  flex-direction: column;
  align-items: center;
  padding: 20px;
  background: rgba(0, 195, 255, 0.05);
  border: 2px dashed rgba(0, 195, 255, 0.3);
  border-radius: 10px;
  cursor: pointer;
}

.upload-icon {
  font-size: 24px;
  margin-bottom: 8px;
}

.upload-text {
  font-size: 13px;
  color: #6b8cae;
}

.complaint-form .submit-btn {
  padding: 12px;
  background: linear-gradient(135deg, #00c3ff 0%, #0080ff 100%);
  border-radius: 10px;
  text-align: center;
  font-size: 14px;
  font-weight: 600;
  color: #fff;
  cursor: pointer;
}

.my-complaints {
  border-top: 1px solid rgba(0, 195, 255, 0.1);
}

.complaints-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 16px;
  cursor: pointer;
}

.complaints-header span:first-child {
  font-size: 14px;
  color: #a0dfff;
}

.toggle-icon {
  font-size: 12px;
  color: #6b8cae;
}

.complaints-list {
  padding: 0 16px 16px;
}

.complaint-record {
  padding: 12px;
  background: rgba(10, 22, 40, 0.6);
  border-radius: 10px;
  margin-bottom: 10px;
}

.record-header {
  display: flex;
  justify-content: space-between;
  margin-bottom: 8px;
}

.record-type {
  font-size: 13px;
  font-weight: 600;
  color: #fff;
}

.record-status {
  padding: 4px 10px;
  border-radius: 10px;
  font-size: 11px;
}

.record-status.processing {
  background: rgba(255, 170, 0, 0.2);
  color: #ffaa00;
}

.record-status.completed {
  background: rgba(0, 200, 83, 0.2);
  color: #00c853;
}

.record-content {
  font-size: 13px;
  color: #a0dfff;
  margin-bottom: 10px;
}

.record-progress {
  margin-bottom: 8px;
}

.record-progress .progress-bar {
  height: 6px;
  background: rgba(0, 195, 255, 0.2);
  border-radius: 3px;
}

.record-progress .progress-fill {
  height: 100%;
  background: linear-gradient(90deg, #00c3ff 0%, #0080ff 100%);
  border-radius: 3px;
}

.progress-text {
  font-size: 11px;
  color: #6b8cae;
  margin-top: 4px;
}

.record-time {
  font-size: 11px;
  color: #6b8cae;
}

.subscribe-modal,
.product-detail-modal {
  position: fixed;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background: rgba(0, 0, 0, 0.8);
  display: flex;
  align-items: center;
  justify-content: center;
  z-index: 1000;
}

.modal-content {
  width: 450px;
  background: rgba(13, 33, 55, 0.95);
  border: 1px solid rgba(0, 195, 255, 0.3);
  border-radius: 16px;
}

.modal-content.large {
  width: 700px;
  max-height: 80vh;
  overflow-y: auto;
}

.modal-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 20px;
  border-bottom: 1px solid rgba(0, 195, 255, 0.1);
}

.modal-header h3 {
  font-size: 18px;
  font-weight: 600;
  color: #fff;
  margin: 0;
}

.close-btn {
  font-size: 20px;
  color: #6b8cae;
  cursor: pointer;
}

.modal-body {
  padding: 20px;
}

.subscribe-group {
  margin-bottom: 20px;
}

.group-title {
  font-size: 14px;
  font-weight: 600;
  color: #fff;
  margin-bottom: 12px;
}

.checkbox-group {
  display: flex;
  flex-wrap: wrap;
  gap: 12px;
}

.checkbox-item {
  display: flex;
  align-items: center;
  gap: 8px;
  font-size: 13px;
  color: #a0dfff;
  cursor: pointer;
}

.checkbox-item input {
  accent-color: #00c3ff;
}

.channel-options {
  display: flex;
  gap: 16px;
}

.channel-item {
  display: flex;
  align-items: center;
  gap: 8px;
  font-size: 13px;
  color: #a0dfff;
  cursor: pointer;
}

.channel-icon {
  font-size: 16px;
}

.modal-footer {
  display: flex;
  gap: 12px;
  padding: 20px;
  border-top: 1px solid rgba(0, 195, 255, 0.1);
}

.cancel-btn,
.confirm-btn {
  flex: 1;
  padding: 12px;
  border-radius: 10px;
  text-align: center;
  font-size: 14px;
  font-weight: 600;
  cursor: pointer;
}

.cancel-btn {
  background: rgba(255, 77, 79, 0.2);
  color: #ff4d4f;
}

.confirm-btn {
  background: linear-gradient(135deg, #00c3ff 0%, #0080ff 100%);
  color: #fff;
}

.detail-top {
  display: flex;
  gap: 20px;
  margin-bottom: 20px;
}

.detail-image {
  width: 200px;
  height: 150px;
  border-radius: 10px;
  overflow: hidden;
}

.detail-image img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.detail-basic {
  flex: 1;
}

.detail-name {
  font-size: 22px;
  font-weight: 700;
  color: #fff;
  margin-bottom: 12px;
}

.detail-certifications {
  display: flex;
  gap: 8px;
  margin-bottom: 16px;
}

.detail-info-grid {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 12px;
}

.info-item {
  display: flex;
  flex-direction: column;
  gap: 4px;
}

.info-label {
  font-size: 12px;
  color: #6b8cae;
}

.info-value {
  font-size: 14px;
  color: #fff;
}

.info-value.code {
  font-family: monospace;
  color: #00c3ff;
}

.detail-report,
.detail-purchase {
  margin-bottom: 20px;
}

.detail-report h4,
.detail-purchase h4 {
  font-size: 16px;
  font-weight: 600;
  color: #fff;
  margin-bottom: 12px;
}

.report-table {
  background: rgba(10, 22, 40, 0.6);
  border-radius: 10px;
  overflow: hidden;
}

.report-header {
  display: grid;
  grid-template-columns: 2fr 1fr 1fr 1fr;
  padding: 12px 16px;
  background: rgba(0, 195, 255, 0.1);
  font-size: 13px;
  font-weight: 600;
  color: #a0dfff;
}

.report-row {
  display: grid;
  grid-template-columns: 2fr 1fr 1fr 1fr;
  padding: 12px 16px;
  border-top: 1px solid rgba(0, 195, 255, 0.1);
  font-size: 13px;
  color: #fff;
}

.report-row .result {
  font-weight: 600;
}

.report-row .result.pass {
  color: #00c853;
}

.purchase-channels {
  display: flex;
  flex-direction: column;
  gap: 10px;
}

.purchase-channels .channel-item {
  display: flex;
  align-items: center;
  gap: 16px;
  padding: 12px 16px;
  background: rgba(10, 22, 40, 0.6);
  border-radius: 10px;
}

.channel-name {
  flex: 1;
  font-size: 14px;
  color: #fff;
}

.channel-price {
  font-size: 16px;
  font-weight: 600;
  color: #ff4d4f;
}

.channel-link {
  font-size: 13px;
  color: #00c3ff;
  cursor: pointer;
}
</style>