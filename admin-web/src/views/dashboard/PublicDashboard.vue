<template>
  <div class="public-dashboard">
    <!-- 顶部标题行 - 高度 15% -->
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

    <!-- 主体区域 - 高度 85%，左右两列，包含六个模块 -->
    <div class="main-content">
      <!-- 左侧区域 - 宽度 65% -->
      <div class="left-area">
        <!-- 左侧第一行 (占左侧高度的 35%)：水质监测 + 水质趋势 -->
        <div class="left-row-first">
          <!-- 容器1: 水质监测数据公开 -->
          <div class="container-water-quality">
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
            </div>
            <div class="quality-map">
              <div id="water-quality-map" class="water-quality-map-container"></div>
            </div>
          </div>

          <!-- 容器2: 水质趋势分析 -->
          <div class="container-water-trend">
            <div class="panel-header">
              <h3>📊 水质趋势分析</h3>
              <div class="chart-tabs">
                <span 
                  v-for="tab in chartTabs" 
                  :key="tab.value"
                  class="chart-tab"
                  :class="{ 'active': currentChartTab === tab.value }"
                  @click="switchChartTab(tab.value)">
                  {{ tab.label }}
                </span>
              </div>
            </div>
            <div class="panel-body">
              <div class="chart-container" ref="waterChartContainer">
                <div class="chart-placeholder">
                  <div class="chart-line" v-for="(line, index) in chartLines" :key="index" :style="line.style">
                    <div class="line-point" v-for="(point, pIndex) in line.points" :key="pIndex" :style="point.style"></div>
                  </div>
                  <div class="chart-labels">
                    <span v-for="(label, index) in chartLabels" :key="index">{{ label }}</span>
                  </div>
                </div>
              </div>
              <div class="chart-legend">
                <div class="legend-item">
                  <span class="legend-dot current"></span>
                  <span>当前数据</span>
                </div>
                <div class="legend-item">
                  <span class="legend-dot history"></span>
                  <span>历史同期</span>
                </div>
                <div class="legend-item">
                  <span class="legend-dot warning"></span>
                  <span>预警阈值</span>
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
        </div>

        <!-- 左侧第二行 (占左侧高度的 50%)：可溯源产品 -->
        <div class="left-row-second">
          <!-- 容器3: 可溯源产品 -->
          <div class="container-products">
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
                  <img v-lazy="product.image" :alt="product.name" />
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
      </div>

      <!-- 右侧区域 - 宽度 35%，三个面板平均分配高度 -->
      <div class="right-area">
        <!-- 容器4: 一码溯源 -->
        <div class="container-traceability">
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
                        <span class="detail-value.env">{{ stage.envData }}</span>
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

        <!-- 容器5: 公众关心热点 -->
        <div class="container-hotspot">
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

        <!-- 容器6: 政策公告 -->
        <div class="container-policy">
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
              <div class="policy-actions">
                <span class="action-btn" @click.stop="likePolicy(policy.id)" title="点赞">
                  <span class="icon">👍</span>
                  {{ policy.likes || 0 }}
                </span>
                <span class="action-btn" @click.stop="togglePolicyComments(policy.id)" title="评论">
                  <span class="icon">💬</span>
                  {{ policy.comments?.length || 0 }}
                </span>
                <span class="action-btn" @click.stop="sharePolicy(policy.id)" title="分享">
                  <span class="icon">📤</span>
                </span>
              </div>
              <div class="policy-comments" v-if="policy.showComments">
                <div class="comment-input">
                  <input type="text" v-model="policy.newComment" placeholder="写下您的评论..." @keyup.enter="addPolicyComment(policy.id)" />
                  <button @click="addPolicyComment(policy.id)">发送</button>
                </div>
                <div class="comment-list">
                  <div class="comment-item" v-for="(comment, index) in policy.comments" :key="index">
                    <span class="comment-user">{{ comment.user }}:</span>
                    <span class="comment-text">{{ comment.text }}</span>
                    <span class="comment-time">{{ comment.time }}</span>
                  </div>
                </div>
              </div>
            </div>
          </div>
        </div>
      </div>
    </div>

    <!-- 底部区域 - 投诉建议（需要下拉才能看到） -->
    <div class="bottom-area">
      <div class="complaint-panel">
        <div class="panel-header">
          <h3>📝 投诉建议</h3>
        </div>
        <div class="complaint-content">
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


    <!-- 弹窗 -->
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
              <div class="quality-rating">
                <div class="rating-header">
                  <span class="rating-label">质量评分</span>
                  <span class="rating-value">{{ selectedProduct.rating || 'A+' }}</span>
                </div>
                <div class="rating-bars">
                  <div class="rating-bar-item">
                    <span class="bar-label">安全性</span>
                    <div class="bar-container">
                      <div class="bar-fill" style="width: 95%"></div>
                    </div>
                    <span class="bar-value">95%</span>
                  </div>
                  <div class="rating-bar-item">
                    <span class="bar-label">新鲜度</span>
                    <div class="bar-container">
                      <div class="bar-fill" style="width: 92%"></div>
                    </div>
                    <span class="bar-value">92%</span>
                  </div>
                  <div class="rating-bar-item">
                    <span class="bar-label">营养价值</span>
                    <div class="bar-container">
                      <div class="bar-fill" style="width: 88%"></div>
                    </div>
                    <span class="bar-value">88%</span>
                  </div>
                  <div class="rating-bar-item">
                    <span class="bar-label">环保指数</span>
                    <div class="bar-container">
                      <div class="bar-fill" style="width: 90%"></div>
                    </div>
                    <span class="bar-value">90%</span>
                  </div>
                </div>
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
          <div class="detail-reviews">
            <div class="reviews-header">
              <h4>用户评论</h4>
              <span class="review-count">({{ selectedProduct.reviews?.length || 0 }} 条评论)</span>
            </div>
            <div class="review-form">
              <textarea v-model="newComment" placeholder="分享您的购买体验..." rows="3"></textarea>
              <div class="form-actions">
                <div class="rating-input">
                  <span>评分：</span>
                  <div class="stars">
                    <span class="star" v-for="i in 5" :key="i" :class="{ 'active': i <= userRating }" @click="userRating = i">★</span>
                  </div>
                </div>
                <button class="btn-submit" @click="submitReview">提交评论</button>
              </div>
            </div>
            <div class="review-list">
              <div class="review-item" v-for="(review, index) in selectedProduct.reviews || []" :key="index">
                <div class="review-header">
                  <span class="reviewer">{{ review.user }}</span>
                  <div class="review-stars">
                    <span class="star" v-for="i in 5" :key="i" :class="{ 'active': i <= review.rating }">★</span>
                  </div>
                  <span class="review-date">{{ review.date }}</span>
                </div>
                <div class="review-content">{{ review.content }}</div>
                <div class="review-actions">
                  <span class="action-btn" @click="likeReview(index)">{{ review.likes }} 赞</span>
                  <span class="action-btn" @click="replyReview(index)">回复</span>
                </div>
              </div>
              <div class="no-reviews" v-if="!selectedProduct.reviews || selectedProduct.reviews.length === 0">
                暂无评论，快来发表第一条评论吧！
              </div>
            </div>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted, onUnmounted, watch } from 'vue'
import { ElMessage } from 'element-plus'
import TiandituMap from '@/router/relitu.js'

// 图片懒加载指令
const vLazy = {
  mounted(el, binding) {
    const observer = new IntersectionObserver((entries) => {
      entries.forEach(entry => {
        if (entry.isIntersecting) {
          el.src = binding.value
          observer.unobserve(el)
        }
      })
    })
    
    observer.observe(el)
    el._observer = observer
  },
  unmounted(el) {
    if (el._observer) {
      el._observer.disconnect()
    }
  }
}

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
const userRating = ref(5)

// 评论相关方法
const submitReview = () => {
  if (!newComment.value.trim()) {
    ElMessage.warning('请输入评论内容')
    return
  }
  
  const review = {
    user: '用户' + Math.floor(Math.random() * 1000),
    rating: userRating.value,
    content: newComment.value,
    date: new Date().toLocaleDateString(),
    likes: 0
  }
  
  if (!selectedProduct.value.reviews) {
    selectedProduct.value.reviews = []
  }
  
  selectedProduct.value.reviews.unshift(review)
  newComment.value = ''
  userRating.value = 5
  ElMessage.success('评论提交成功！')
}

const likeReview = (index) => {
  if (selectedProduct.value.reviews[index].liked) {
    selectedProduct.value.reviews[index].likes--
    selectedProduct.value.reviews[index].liked = false
  } else {
    selectedProduct.value.reviews[index].likes++
    selectedProduct.value.reviews[index].liked = true
  }
}

const replyReview = (index) => {
  ElMessage.info('回复功能开发中...')
}

// 政策公告互动方法
const likePolicy = (policyId) => {
  const policy = policies.value.find(p => p.id === policyId)
  if (policy) {
    if (policy.liked) {
      policy.likes--
      policy.liked = false
    } else {
      policy.likes = (policy.likes || 0) + 1
      policy.liked = true
    }
  }
}

const togglePolicyComments = (policyId) => {
  const policy = policies.value.find(p => p.id === policyId)
  if (policy) {
    policy.showComments = !policy.showComments
  }
}

const addPolicyComment = (policyId) => {
  const policy = policies.value.find(p => p.id === policyId)
  if (policy && policy.newComment) {
    if (!policy.comments) {
      policy.comments = []
    }
    policy.comments.push({
      user: '用户' + Math.floor(Math.random() * 1000),
      text: policy.newComment,
      time: new Date().toLocaleString()
    })
    policy.newComment = ''
    ElMessage.success('评论提交成功！')
  }
}

const sharePolicy = (policyId) => {
  ElMessage.success('分享成功！')
}

// 图表数据
const currentChartTab = ref('24h')
const chartTabs = reactive([
  { label: '24小时', value: '24h' },
  { label: '7天', value: '7d' },
  { label: '30天', value: '30d' }
])

const chartLines = reactive([
  {
    style: { stroke: 'var(--primary-light)', strokeWidth: '2px' },
    points: [
      { style: { left: '0%', top: '60%' } },
      { style: { left: '12.5%', top: '55%' } },
      { style: { left: '25%', top: '50%' } },
      { style: { left: '37.5%', top: '45%' } },
      { style: { left: '50%', top: '40%' } },
      { style: { left: '62.5%', top: '45%' } },
      { style: { left: '75%', top: '50%' } },
      { style: { left: '87.5%', top: '48%' } }
    ]
  },
  {
    style: { stroke: 'rgba(0, 195, 255, 0.3)', strokeWidth: '2px', strokeDasharray: '5,5' },
    points: [
      { style: { left: '0%', top: '65%' } },
      { style: { left: '12.5%', top: '60%' } },
      { style: { left: '25%', top: '55%' } },
      { style: { left: '37.5%', top: '50%' } },
      { style: { left: '50%', top: '45%' } },
      { style: { left: '62.5%', top: '50%' } },
      { style: { left: '75%', top: '55%' } },
      { style: { left: '87.5%', top: '52%' } }
    ]
  }
])

const chartLabels = ref(['00:00', '03:00', '06:00', '09:00', '12:00', '15:00', '18:00', '21:00'])

const switchChartTab = (tab) => {
  currentChartTab.value = tab
  // 模拟切换图表数据
  if (tab === '24h') {
    chartLabels.value = ['00:00', '03:00', '06:00', '09:00', '12:00', '15:00', '18:00', '21:00']
  } else if (tab === '7d') {
    chartLabels.value = ['周一', '周二', '周三', '周四', '周五', '周六', '周日']
  } else {
    chartLabels.value = ['第1周', '第2周', '第3周', '第4周']
  }
}

const waterFilter = reactive({
  region: 'all',
  area: 'all'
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
  image: '/image/黑鱼.jpg',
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

// 监测点数据（从GeoJSON导入）
const monitoringPoints = ref([])
const selectedPoint = ref(null)

// 根据坐标获取养殖区域
const getAreaByCoordinates = (lon, lat) => {
  // 南沙养殖区坐标范围
  if (lon >= 113.5 && lon <= 113.7 && lat >= 22.7 && lat <= 22.9) {
    return 'nansha'
  }
  // 顺德养殖区坐标范围
  if (lon >= 113.2 && lon <= 113.3 && lat >= 22.8 && lat <= 23.0) {
    return 'shunde'
  }
  // 高要养殖区坐标范围
  if (lon >= 112.4 && lon <= 112.5 && lat >= 23.0 && lat <= 23.1) {
    return 'gaoyao'
  }
  // 默认区域
  return 'other'
}

// 加载监测点GeoJSON数据
const loadMonitoringPointsGeoJSON = async () => {
  try {
    const response = await fetch('/data/dashboard/monitoring-points.geojson')
    if (!response.ok) {
      throw new Error(`HTTP error! status: ${response.status}`)
    }
    const geojsonData = await response.json()
    
    // 转换GeoJSON格式为应用需要的格式
    const convertedData = geojsonData.features.map((feature, index) => {
      const props = feature.properties
      const coords = feature.geometry.coordinates
      
      return {
        id: props.id || index + 1,
        name: props.name,
        lon: coords[0],
        lat: coords[1],
        status: props.status || 'good',
        statusText: props.statusText || '优良',
        area: props.area || getAreaByCoordinates(coords[0], coords[1]),
        updateTime: props.updateTime || new Date().toLocaleTimeString('zh-CN', { hour: '2-digit', minute: '2-digit' }),
        data: props.data || [  // 确保这里有默认数据
          { name: '溶解氧', value: '7.0mg/L', standard: '≥5mg/L', percent: 80, status: 'good' },
          { name: 'pH值', value: '7.5', standard: '7.0-8.5', percent: 70, status: 'good' },
          { name: '氨氮', value: '0.2mg/L', standard: '≤0.3mg/L', percent: 67, status: 'good' },
          { name: '透明度', value: '1.2m', standard: '≥0.8m', percent: 75, status: 'good' }
        ]
      }
    })
    
    monitoringPoints.value = convertedData
    console.log('监测点GeoJSON数据加载成功，共', convertedData.length, '个监测点')
    
    // 设置选中的监测点 - 确保有数据
    if (convertedData.length > 0) {
      selectedPoint.value = convertedData[0]
      console.log('已设置选中监测点:', selectedPoint.value)
    }
    
    // 数据加载完成后更新地图
    if (tiandituMap) {
      addMonitoringPointMarkers()
    }
  } catch (error) {
    console.error('加载监测点GeoJSON数据失败:', error)
    // 加载失败时使用模拟数据
    useMockMonitoringData()
  }
}


// 天地图相关变量
let tiandituMap = null
const mapConfig = {
  containerId: 'water-quality-map',
  center: { lon: 113.2644, lat: 23.1291 }, // 广州中心
  zoom: 10, minZoom: 8, maxZoom: 16,
  draggable: true, scrollWheelZoom: true
}

// 初始化天地图
const initWaterQualityMap = async () => {
  try {
    console.log('开始初始化水质监测天地图...')
    
    // 加载天地图配置
    await loadTiandituConfig()
    console.log('API密钥状态:', window.tiandituTk ? '已加载' : '为空')
    
    if (!window.tiandituTk) {
      throw new Error('API密钥为空')
    }
    
    // 创建TiandituMap实例
    const mapOptions = {
      containerId: 'water-quality-map',
      tk: window.tiandituTk,
      center: { lon: 113.2644, lat: 23.1291 }, // 广州中心
      zoom: 9, 
      minZoom: 7, 
      maxZoom: 15,
      draggable: true, 
      scrollWheelZoom: true
    }
    
    console.log('创建TiandituMap实例，配置:', mapOptions)
    
    tiandituMap = new TiandituMap(mapOptions)
    await tiandituMap.init()
    
    console.log('天地图初始化成功，地图实例:', tiandituMap)
    
    // 添加监测点标记
    addMonitoringPointMarkers()
    
    // 测试地图操作
    setTimeout(() => {
      console.log('地图初始化完成，测试地图操作...')
      if (tiandituMap && tiandituMap.map) {
        console.log('地图对象可用:', {
          setCenter: typeof tiandituMap.map.setCenter,
          setZoom: typeof tiandituMap.map.setZoom,
          panBy: typeof tiandituMap.map.panBy
        })
      }
    }, 1000)
    
  } catch (error) {
    console.error('天地图初始化失败:', error)
    ElMessage.error(`地图加载失败: ${error.message}`)
  }
}

// 加载天地图配置
const loadTiandituConfig = async () => {
  try {
    const response = await fetch('/data/config.json')
    if (response.ok) {
      const config = await response.json()
      // 适配config.json的实际结构
      window.tiandituTk = config.tianditu?.tk || config.tiandituTk
      console.log('天地图API密钥加载成功:', window.tiandituTk ? '已加载' : '为空')
      
      if (!window.tiandituTk) {
        throw new Error('API密钥为空')
      }
    } else {
      throw new Error('配置文件加载失败')
    }
  } catch (error) {
    console.warn('加载天地图配置失败：', error)
  }
}

// 添加监测点标记
const addMonitoringPointMarkers = () => {
  if (!tiandituMap || !tiandituMap.map || !window.T) {
    console.log('天地图未初始化，无法添加标记')
    return
  }
  
  // 清除现有标记
  if (tiandituMap.clearMarkers) {
    tiandituMap.clearMarkers()
  } else {
    // 兼容处理：如果clearMarkers方法不存在，手动清除标记
    if (tiandituMap.markers && tiandituMap.markers.length > 0) {
      tiandituMap.markers.forEach(marker => {
        tiandituMap.map.removeOverLay(marker)
      })
      tiandituMap.markers = []
    }
  }
  
  // 获取筛选后的监测点
  const filteredPoints = getFilteredMonitoringPoints()
  
  // 为筛选后的监测点添加标记
  filteredPoints.forEach(point => {
    // 根据状态设置颜色
    let markerColor = '#00ff88' // 优良
    if (point.status === 'warning') {
      markerColor = '#ffaa00' // 轻度异常
    } else if (point.status === 'error') {
      markerColor = '#ff4d4f' // 严重异常
    }
    
    // 创建SVG图标 - 发光小圆点
    const svgContent = `
      <svg xmlns="http://www.w3.org/2000/svg" width="40" height="40" viewBox="0 0 40 40">
        <defs>
          <radialGradient id="glowGradient-${point.id}" cx="50%" cy="50%" r="100%">
            <stop offset="0%" stop-color="${markerColor}" stop-opacity="1"/>
            <stop offset="50%" stop-color="${markerColor}" stop-opacity="0.5"/>
            <stop offset="100%" stop-color="${markerColor}" stop-opacity="0"/>
          </radialGradient>
        </defs>
        <!-- 发光效果 -->
        <circle cx="20" cy="20" r="15" fill="url(#glowGradient-${point.id})" opacity="0.8">
          <animate attributeName="r" values="12;18;12" dur="3s" repeatCount="indefinite"/>
          <animate attributeName="opacity" values="0.6;0.9;0.6" dur="3s" repeatCount="indefinite"/>
        </circle>
        <!-- 中心圆点 -->
        <circle cx="20" cy="20" r="6" fill="${markerColor}" fill-opacity="1"/>
      </svg>
    `
    
    // 创建自定义图标
    const iconSize = 80
    const icon = new window.T.Icon({
      iconUrl: `data:image/svg+xml;charset=utf-8,${encodeURIComponent(svgContent)}`,
      iconSize: new window.T.Point(iconSize, iconSize),
      iconAnchor: new window.T.Point(iconSize / 2, iconSize / 2)
    })
    
    // 创建标记并设置坐标
    const lon = point.lon || (113.2644 + (point.id - 1) * 0.1)
    const lat = point.lat || (23.1291 + (point.id - 1) * 0.05)
    
    const marker = new window.T.Marker(new window.T.LngLat(lon, lat), {
      icon: icon,
      draggable: false
    })
    
    // 添加鼠标悬停事件显示基础信息
    marker.addEventListener('mouseover', (e) => {
      // 确保事件对象包含正确的坐标信息
      const mouseEvent = e.originalEvent || e
      showMarkerTooltip(mouseEvent, point)
    })
    
    // 添加鼠标移出事件隐藏信息
    marker.addEventListener('mouseout', () => {
      hideMarkerTooltip()
    })
    
    // 存储标记引用（用于后续清除）
    if (!tiandituMap.markers) {
      tiandituMap.markers = []
    }
    tiandituMap.markers.push(marker)
    
    // 添加到地图
    tiandituMap.map.addOverLay(marker)
  })
  
  console.log('监测点标记添加完成')
}

// 显示标记工具提示
const showMarkerTooltip = (event, point) => {
  console.log('鼠标悬停事件触发，监测点:', point.name)
  
  // 移除现有的工具提示
  hideMarkerTooltip()
  
  // 创建工具提示元素
  const tooltip = document.createElement('div')
  tooltip.className = 'marker-tooltip'
  tooltip.innerHTML = `
    <div class="tooltip-header">
      <h4 style="color: #fff; margin: 0 0 8px 0; font-size: 14px; font-weight: 600;">${point.name}</h4>
      <span class="status-badge ${point.status}" style="background: ${getStatusColor(point.status)}; color: #fff; padding: 2px 8px; border-radius: 12px; font-size: 10px;">${point.statusText}</span>
    </div>
    <div class="tooltip-content" style="color: #e8e8e8; font-size: 11px; line-height: 1.4;">
      <p style="margin: 4px 0;"><strong style="color: #a8a8a8;">更新时间:</strong> ${point.updateTime}</p>
      <p style="margin: 4px 0;"><strong style="color: #a8a8a8;">监测指标:</strong> ${point.data ? point.data.length : 0}项</p>
    </div>
  `
  
  // 设置工具提示样式 - 深色主题
  tooltip.style.cssText = `
    position: absolute;
    background: rgba(0, 0, 0, 0.85);
    border: 1px solid rgba(255, 255, 255, 0.1);
    border-radius: 8px;
    padding: 12px;
    box-shadow: 0 4px 20px rgba(0, 0, 0, 0.3);
    z-index: 1000;
    max-width: 250px;
    font-size: 12px;
    backdrop-filter: blur(10px);
    pointer-events: none;
    transform: translate(-50%, -100%);
    margin-top: -20px;
  `
  
  // 获取地图容器
  const mapContainer = document.getElementById('water-quality-map')
  if (!mapContainer) {
    console.error('地图容器未找到')
    return
  }
  
  // 获取鼠标位置
  const rect = mapContainer.getBoundingClientRect()
  
  // 确保事件对象包含正确的坐标信息
  const clientX = event.clientX || (event.touches && event.touches[0] && event.touches[0].clientX) || 0
  const clientY = event.clientY || (event.touches && event.touches[0] && event.touches[0].clientY) || 0
  
  
  // 设置工具提示位置 - 悬浮在图标上方
  const left = clientX - rect.left
  const top = clientY - rect.top - 40
  
  tooltip.style.left = left + 'px'
  tooltip.style.top = top + 'px'
  
  
  // 添加到地图容器
  mapContainer.appendChild(tooltip)
  
  // 存储当前工具提示引用
  window.currentMarkerTooltip = tooltip
}

// 获取状态颜色
const getStatusColor = (status) => {
  switch (status) {
    case 'good': return '#00a8ff' // 科技蓝
    case 'warning': return '#00d4ff' // 科技青
    case 'error': return '#722ed1' // 科技紫
    default: return '#00a8ff'
  }
}

// 隐藏标记工具提示
const hideMarkerTooltip = () => {
  if (window.currentMarkerTooltip) {
    window.currentMarkerTooltip.remove()
    window.currentMarkerTooltip = null
  }
}

// 切换地图中心到对应区域
const switchMapCenter = (region) => {
  console.log('尝试切换地图中心，区域:', region, '地图实例:', tiandituMap)
  
  if (!tiandituMap || !tiandituMap.map) {
    console.log('天地图未初始化，无法切换中心')
    return
  }
  
  // 区域坐标映射
  const regionCenters = {
    'guangzhou': { lon: 113.2644, lat: 23.1291, zoom: 10 }, // 广州市中心（天河区）
    'foshan': { lon: 113.1224, lat: 23.0288, zoom: 10 },    // 佛山市中心（禅城区）
    'zhaoqing': { lon: 112.4568, lat: 23.0512, zoom: 10 }    // 肇庆市商务局
  }
  
  const center = regionCenters[region]
  if (center) {
    console.log(`切换地图中心到: ${region}`, center)
    
    try {
      // 使用天地图的API切换中心和缩放级别
      if (tiandituMap.map.centerAndZoom && window.T) {
        const newCenter = new window.T.LngLat(center.lon, center.lat)
        console.log('设置新中心点和缩放级别:', newCenter, center.zoom)
        tiandituMap.map.centerAndZoom(newCenter, center.zoom)
      }
      
      // 添加平滑过渡效果
      setTimeout(() => {
        // 确保地图完全加载后重新渲染标记
        if (tiandituMap.map.panBy) {
          console.log('触发地图重绘')
          tiandituMap.map.panBy(0, 0)
        }
      }, 500)
      
      console.log('地图中心切换成功')
    } catch (error) {
      console.error('地图中心切换失败:', error)
    }
  } else {
    console.log('未找到区域对应的中心坐标:', region)
  }
}

// 根据筛选条件过滤监测点
const getFilteredMonitoringPoints = () => {
  if (!monitoringPoints.value || monitoringPoints.value.length === 0) {
    return []
  }
  
  return monitoringPoints.value.filter(point => {
    // 行政区域筛选
    if (waterFilter.region !== 'all') {
      const regionMapping = {
        'guangzhou': ['nansha', 'shunde', 'other'], // 广州市包含南沙、顺德等区域
        'foshan': ['shunde', 'other'], // 佛山市包含顺德等区域
        'zhaoqing': ['gaoyao', 'other'] // 肇庆市包含高要等区域
      }
      
      const validAreas = regionMapping[waterFilter.region] || []
      if (!validAreas.includes(point.area)) {
        return false
      }
    }
    
    // 养殖区域筛选
    if (waterFilter.area !== 'all' && point.area !== waterFilter.area) {
      return false
    }
    
    return true
  })
}

// 更新水质监测地图
const updateWaterQualityMap = () => {
  console.log('更新水质监测地图，筛选条件:', waterFilter)
  
  // 获取筛选后的监测点
  const filteredPoints = getFilteredMonitoringPoints()
  console.log('筛选后监测点数量:', filteredPoints.length)
  
  // 重新添加标记
  addMonitoringPointMarkers()
  
  // 更新选中的监测点（如果当前选中的不在筛选结果中）
  if (selectedPoint.value && !filteredPoints.includes(selectedPoint.value)) {
    if (filteredPoints.length > 0) {
      selectedPoint.value = filteredPoints[0]
    } else {
      selectedPoint.value = null
    }
  }
}

// 监听筛选条件变化
watch(() => [waterFilter.region, waterFilter.area], (newVal, oldVal) => {
  console.log('筛选条件变化:', { newVal, oldVal })
  
  updateWaterQualityMap()
  
  // 如果行政区域发生变化，切换地图中心
  if (waterFilter.region !== 'all') {
    console.log('行政区域变化，触发地图切换:', waterFilter.region)
    switchMapCenter(waterFilter.region)
  } else {
    console.log('选择全部区域，不切换地图中心')
  }
}, { deep: true })

// 组件挂载时初始化地图和加载数据
onMounted(() => {
  console.log('组件挂载，开始初始化地图')
  
  // 先加载监测点数据
  loadMonitoringPointsGeoJSON().then(() => {
    console.log('监测点数据加载完成，开始初始化地图')
    // 数据加载完成后初始化地图
    setTimeout(() => {
      initWaterQualityMap()
    }, 300)
  }).catch(error => {
    console.error('监测点数据加载失败:', error)
  setTimeout(() => {
      initWaterQualityMap()
    }, 300)
  })
})

// 组件卸载时清理地图
onUnmounted(() => {
  if (tiandituMap) {
    if (tiandituMap.destroy) {
      tiandituMap.destroy()
    }
    tiandituMap = null
  }
})

const products = reactive([
  { id: 1, name: '恒兴南沙生鱼', image: '/image/黑鱼.jpg', origin: '广州', company: '恒兴水产', category: 'fish', certType: 'organic', certText: '有机', indicators: [{ name: '蛋白质', value: '19.2g', status: 'good' }, { name: '脂肪', value: '2.8g', status: 'good' }], certifications: ['有机认证', '绿色食品'], cycle: '150天', traceCode: 'GZ2025081500001', report: [{ name: '汞', value: '0.02mg/kg', standard: '≤0.5mg/kg', result: 'pass', resultText: '合格' }, { name: '铅', value: '0.05mg/kg', standard: '≤0.5mg/kg', result: 'pass', resultText: '合格' }, { name: '镉', value: '0.01mg/kg', standard: '≤0.1mg/kg', result: 'pass', resultText: '合格' }], channels: [{ name: '京东生鲜', price: '58' }, { name: '盒马鲜生', price: '62' }] },
  { id: 2, name: '恒兴罗氏沼虾', image: '/image/罗虾.jpg', origin: '广州', company: '恒兴水产', category: 'shrimp', certType: 'green', certText: '绿色', indicators: [{ name: '蛋白质', value: '20.5g', status: 'good' }, { name: '脂肪', value: '1.2g', status: 'good' }], certifications: ['绿色食品认证'], cycle: '120天', traceCode: 'GZ2025081500002', report: [{ name: '汞', value: '0.01mg/kg', standard: '≤0.5mg/kg', result: 'pass', resultText: '合格' }, { name: '铅', value: '0.03mg/kg', standard: '≤0.5mg/kg', result: 'pass', resultText: '合格' }], channels: [{ name: '永辉超市', price: '68' }, { name: '美团买菜', price: '72' }] },
  { id: 3, name: '太二加州鲈', image: '/image/加州鲈鱼.jpg', origin: '佛山', company: '太二水产', category: 'fish', certType: 'pollution', certText: '无公害', indicators: [{ name: '蛋白质', value: '18.8g', status: 'good' }, { name: '脂肪', value: '2.5g', status: 'good' }], certifications: ['无公害农产品'], cycle: '180天', traceCode: 'FS2025081500003', report: [{ name: '汞', value: '0.03mg/kg', standard: '≤0.5mg/kg', result: 'pass', resultText: '合格' }], channels: [{ name: '天猫生鲜', price: '78' }] },
  { id: 4, name: '番禺草鱼', image: '/image/草鱼.jpg', origin: '广州', company: '番禺水产', category: 'fish', certType: 'green', certText: '绿色', indicators: [{ name: '蛋白质', value: '17.5g', status: 'good' }, { name: '脂肪', value: '3.5g', status: 'good' }], certifications: ['绿色食品认证'], cycle: '200天', traceCode: 'GZ2025081500004', report: [{ name: '汞', value: '0.02mg/kg', standard: '≤0.5mg/kg', result: 'pass', resultText: '合格' }], channels: [{ name: '拼多多', price: '22' }] },
  { id: 5, name: '南海加州鲈', image: '/image/南海加州.jpg', origin: '佛山', company: '南海水产', category: 'fish', certType: 'organic', certText: '有机', indicators: [{ name: '蛋白质', value: '19.5g', status: 'good' }, { name: '脂肪', value: '2.2g', status: 'good' }], certifications: ['有机认证'], cycle: '160天', traceCode: 'FS2025081500005', report: [], channels: [] },
  { id: 6, name: '高要罗非鱼', image: '/image/罗非鱼.jpg', origin: '肇庆', company: '高要水产', category: 'fish', certType: 'organic', certText: '有机', indicators: [{ name: '蛋白质', value: '18.2g', status: 'good' }, { name: '脂肪', value: '1.8g', status: 'good' }], certifications: ['有机认证', '绿色食品'], cycle: '180天', traceCode: 'ZQ2025081500006', report: [], channels: [] },
  { id: 7, name: '顺德鳜鱼', image: '/image/鳜鱼.jpg', origin: '佛山', company: '太二水产', category: 'fish', certType: 'green', certText: '绿色', indicators: [{ name: '蛋白质', value: '19.8g', status: 'good' }], certifications: ['绿色食品认证'], cycle: '200天', traceCode: 'FS2025081500007', report: [], channels: [] },
  { id: 8, name: '南沙鲢鱼', image: '/image/鲢鱼.jpg', origin: '广州', company: '番禺水产', category: 'fish', certType: 'pollution', certText: '无公害', indicators: [{ name: '蛋白质', value: '16.8g', status: 'good' }], certifications: ['无公害农产品'], cycle: '180天', traceCode: 'GZ2025081500008', report: [], channels: [] }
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
  ElMessage.success(`已选择: ${point.name}`)
}

// 实时数据更新
const startRealTimeUpdate = () => {
  // 模拟实时数据更新
  setInterval(() => {
    // 随机更新水质数据
    monitoringPoints.value.forEach(point => {
      point.data.forEach(item => {
        // 随机波动数据
        const numericValue = parseFloat(item.value)
        if (!isNaN(numericValue)) {
          const standardValue = parseFloat(item.standard)
          if (!isNaN(standardValue)) {
            const variation = (Math.random() - 0.5) * 0.1 * standardValue
            const newValue = Math.max(0, numericValue + variation)
            item.value = newValue.toFixed(2) + (item.value.includes('mg/L') ? 'mg/L' : item.value.includes('m') ? 'm' : '')
            
            // 更新状态
            if (newValue > standardValue * 0.9) {
              item.status = 'warning'
            } else if (newValue > standardValue * 0.7) {
              item.status = 'normal'
            } else {
              item.status = 'good'
            }
            
            // 更新百分比
            item.percent = Math.min(100, (newValue / standardValue) * 100)
          }
        }
      })
      
      // 更新时间
      point.updateTime = new Date().toLocaleTimeString()
    })
  }, 10000) // 每10秒更新一次
}

// 数据缓存策略
const cacheData = (key, data, expiration = 3600000) => { // 默认1小时过期
  const cache = {
    data,
    timestamp: Date.now(),
    expiration
  }
  try {
    localStorage.setItem(key, JSON.stringify(cache))
  } catch (e) {
    console.error('缓存失败:', e)
  }
}

const getCachedData = (key) => {
  try {
    const cached = localStorage.getItem(key)
    if (!cached) return null
    
    const cache = JSON.parse(cached)
    if (Date.now() - cache.timestamp > cache.expiration) {
      localStorage.removeItem(key)
      return null
    }
    
    return cache.data
  } catch (e) {
    console.error('获取缓存失败:', e)
    return null
  }
}

// 初始化数据时尝试从缓存加载
const initDataWithCache = () => {
  // 尝试从缓存加载监测点数据
  const cachedMonitoringPoints = getCachedData('monitoringPoints')
  if (cachedMonitoringPoints) {
    // 替换监测点数据
    monitoringPoints.value.splice(0, monitoringPoints.value.length, ...cachedMonitoringPoints)
  } else {
    // 缓存数据
    cacheData('monitoringPoints', [...monitoringPoints.value])
  }
  
  // 尝试从缓存加载产品数据
  const cachedProducts = getCachedData('products')
  if (cachedProducts) {
    // 替换产品数据
    products.splice(0, products.length, ...cachedProducts)
  } else {
    // 缓存数据
    cacheData('products', [...products])
  }
  
  // 尝试从缓存加载政策数据
  const cachedPolicies = getCachedData('policies')
  if (cachedPolicies) {
    // 替换政策数据
    policies.splice(0, policies.length, ...cachedPolicies)
  } else {
    // 缓存数据
    cacheData('policies', [...policies])
  }
}

// 初始化数据
initDataWithCache()

// 启动实时更新
startRealTimeUpdate()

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
  height: 100vh;
  width: 100vw;
  background: linear-gradient(180deg, #0a1628 0%, #0d2137 100%);
  padding: 16px 20px;
  box-sizing: border-box;
  overflow-y: auto; /* 改为纵向滚动，让底部内容需要下拉才能看到 */
  display: flex;
  flex-direction: column;
}

.public-dashboard::before {
  content: '';
  position: fixed;
  top: 0;
  left: 0;
  right: 0;
  height: 2px;
  background: linear-gradient(90deg, transparent, #00c3ff, transparent);
  animation: pulse 3s infinite;
  z-index: 1000;
}

@keyframes pulse {
  0%, 100% { opacity: 0.3; }
  50% { opacity: 1; }
}

@keyframes fadeIn {
  from { opacity: 0; transform: translateY(20px); }
  to { opacity: 1; transform: translateY(0); }
}

@keyframes slideIn {
  from { opacity: 0; transform: translateX(-20px); }
  to { opacity: 1; transform: translateX(0); }
}

@keyframes scaleIn {
  from { opacity: 0; transform: scale(0.95); }
  to { opacity: 1; transform: scale(1); }
}

@keyframes spin {
  0% { transform: rotate(0deg); }
  100% { transform: rotate(360deg); }
}

.fade-in {
  animation: fadeIn 0.6s ease-out;
}

.slide-in {
  animation: slideIn 0.5s ease-out;
}

.scale-in {
  animation: scaleIn 0.4s ease-out;
}

/* 顶部标题行 - 高度 15% */
.dashboard-header {
  height: 15vh; /* 使用vh确保相对于视口高度 */
  min-height: 80px;
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 0 24px;
  background: rgba(13, 33, 55, 0.8);
  border: 1px solid rgba(0, 195, 255, 0.2);
  border-radius: 16px;
  margin-bottom: 16px;
  flex-shrink: 0;
}

.dashboard-header:hover {
  border-color: rgba(0, 195, 255, 0.4);
  box-shadow: 0 8px 32px rgba(0, 195, 255, 0.15);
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
  color: #ffffff;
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

/* 主体区域 - 高度 85% */
.main-content {
  height: 85vh; /* 使用vh确保一屏内 */
  display: flex;
  gap: 16px;
  min-height: 0;
  overflow: hidden; /* 主体区域内部不滚动 */
  flex-shrink: 0;
}

/* 左侧区域 - 宽度 65% */
.left-area {
  width: 65%;
  display: flex;
  flex-direction: column;
  gap: 16px;
  min-height: 0;
  overflow: hidden;
  height: 100%;
}

.left-row-first {
  flex: 3; /* 占3份 */
  display: flex;
  gap: 16px;
  min-height: 0;
}

.water-quality-panel,
.quality-trend-panel {
  width: 55%;
  background: rgba(13, 33, 55, 0.8);
  border: 1px solid rgba(0, 195, 255, 0.2);
  border-radius: 16px;
  overflow: hidden;
  display: flex;
  flex-direction: column;
  transition: all 0.3s ease;
  animation: fadeIn 0.6s ease-out;
}

.water-quality-panel:hover,
.quality-trend-panel:hover,
.products-panel:hover,
.traceability-panel:hover,
.hotspot-panel:hover,
.policy-panel:hover,
.complaint-panel:hover {
  transform: translateY(-2px);
  box-shadow: 0 8px 32px rgba(0, 195, 255, 0.15);
  border-color: rgba(0, 195, 255, 0.4);
}



.water-quality-panel .quality-map {
  flex: 1;
  min-height: 0;
  padding: 0 12px 12px;
}

.water-quality-map-container {
  width: 100%;
  height: 100%;
  border-radius: 8px;
  overflow: hidden;
  background: rgba(10, 22, 40, 0.6);
}

.quality-trend-panel .panel-body {
  flex: 1;
  overflow-y: auto;
  padding: 12px;
}

.quality-trend-panel .chart-container {
  height: 120px;
  margin-bottom: 12px;
  background: rgba(10, 22, 40, 0.6);
  border-radius: 8px;
  padding: 8px;
  position: relative;
}

.quality-trend-panel .quality-data {
  margin-top: 12px;
}

/* 左侧第二行 - 高度 50% */
.left-row-second {
  flex: 5.5; /* 占5.5份，对应55% */
  min-height: 0;
}


/* 容器1: 水质监测数据公开 */
.container-water-quality {
  width: 50%;
  background: rgba(13, 33, 55, 0.8);
  border: 1px solid rgba(0, 195, 255, 0.2);
  border-radius: 16px;
  overflow: hidden;
  display: flex;
  flex-direction: column;
  height: 100%; /* 确保占满父容器高度 */
}

/* 地图容器  */
.quality-map {
  flex: 1;
  min-height: 0;  /* 重要：允许flex子项收缩 */
  padding: 0 12px 12px;
  position: relative;
  height: 100%; /* 确保占满剩余空间 */
}

/* 地图容器 - 确保有明确的高度 */
.water-quality-map-container {
  width: 100%;
  height: 100%;
  min-height: 200px; /* 设置最小高度，防止地图看不见 */
  border-radius: 8px;
  overflow: hidden;
  background: rgba(10, 22, 40, 0.6);
  position: relative;
}

/* 确保地图有背景色，方便调试 */
#water-quality-map {
  width: 100%;
  height: 100%;
  background: #1a2a3a; /* 深色背景，方便看到区域 */
}

/* 如果地图初始化失败，显示备用提示 */
.water-quality-map-container:empty::after {
  content: '地图加载中...';
  display: flex;
  align-items: center;
  justify-content: center;
  width: 100%;
  height: 100%;
  color: #6b8cae;
  font-size: 14px;
  background: #1a2a3a;
}

/* 容器2: 水质趋势分析 */
.container-water-trend {
  width: 50%;
  background: rgba(13, 33, 55, 0.8);
  border: 1px solid rgba(0, 195, 255, 0.2);
  border-radius: 16px;
  overflow: hidden;
  display: flex;
  flex-direction: column;
}

/* 容器3: 可溯源产品 */
.container-products {
  height: 100%;
  background: rgba(13, 33, 55, 0.8);
  border: 1px solid rgba(0, 195, 255, 0.2);
  border-radius: 16px;
  overflow: hidden;
  display: flex;
  flex-direction: column;
}

/* 右侧区域 - 宽度 35% */
.right-area {
  width: 35%;
  display: flex;
  flex-direction: column;
  gap: 16px;
  min-height: 0;
  overflow: hidden;
  height: 100%;
}

/* 容器4: 一码溯源 */
.container-traceability {
  flex: 1.5; /* 占2.5份，对应25% */
  background: rgba(13, 33, 55, 0.8);
  border: 1px solid rgba(0, 195, 255, 0.2);
  border-radius: 16px;
  overflow: hidden;
  display: flex;
  flex-direction: column;
}

/* 容器5: 公众关心热点 */
.container-hotspot {
  flex: 4.5; /* 占3.5份，对应35% */
  background: rgba(13, 33, 55, 0.8);
  border: 1px solid rgba(0, 195, 255, 0.2);
  border-radius: 16px;
  overflow: hidden;
  display: flex;
  flex-direction: column;
}

/* 容器6: 政策公告 */
.container-policy {
  flex: 3.5; /* 占3.5份，对应35% */
  background: rgba(13, 33, 55, 0.8);
  border: 1px solid rgba(0, 195, 255, 0.2);
  border-radius: 16px;
  overflow: hidden;
  display: flex;
  flex-direction: column;
}

/* 底部区域 - 投诉建议 */
.bottom-area {
  margin-top: 16px;
  height: 300px; /* 固定高度，不占一屏 */
  overflow: hidden;
  flex-shrink: 0;
}

.complaint-panel {
  height: 100%;
  background: rgba(13, 33, 55, 0.8);
  border: 1px solid rgba(0, 195, 255, 0.2);
  border-radius: 16px;
  overflow: hidden;
  display: flex;
  flex-direction: column;
}

.complaint-content {
  flex: 1;
  overflow-y: auto;
  padding: 16px;
}

/* 确保右侧三个面板内部可以滚动 */
.trace-result,
.hotspot-list,
.policy-list {
  flex: 1;
  overflow-y: auto;
  padding: 12px;
}

/* 确保产品网格可以滚动 */
.product-grid {
  flex: 1;
  overflow-y: auto;
  padding: 12px;
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 12px;
}

/* 确保水质趋势面板可以滚动 */
.container-water-trend .panel-body {
  flex: 1;
  overflow-y: auto;
  padding: 12px;
}

/* 通用面板头部样式 */
.panel-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 12px 16px;
  border-bottom: 1px solid rgba(0, 195, 255, 0.1);
  background: rgba(0, 60, 120, 0.15);
  flex-shrink: 0;
}

.panel-header h3 {
  font-size: 16px;
  font-weight: 600;
  color: #ffffff;
  margin: 0;
  display: flex;
  align-items: center;
  gap: 8px;
}

.panel-header h3::before {
  content: '';
  width: 4px;
  height: 16px;
  background: linear-gradient(180deg, #00c3ff, #0080ff);
  border-radius: 2px;
}

/* 筛选控件样式 */


.filter-group {
  display: flex;
  flex-direction: column;
  gap: 4px;
  flex: 1; /* 平均分配宽度 */
  min-width: 0; /* 防止溢出 */
}

.quality-filters {
  display: flex;
  gap: 12px;
  padding: 8px 12px;
  flex-shrink: 0;
  align-items: flex-end;
  width: 100%;
}

.filter-group label {
  font-size: 11px;
  color: #6b8cae;
  white-space: nowrap;
}

.filter-group select {
  width: 100%;
  padding: 6px 8px;
  background: rgba(10, 22, 40, 0.8);
  border: 1px solid rgba(0, 195, 255, 0.3);
  border-radius: 6px;
  font-size: 12px;
  color: #ffffff;
  cursor: pointer;
}

.filter-group:first-child {
  margin-right: 4px;
}

.filter-group:last-child {
  margin-left: 4px;
}

.filter-group select:focus {
  outline: none;
  border-color: #00c3ff;
}

/* 图表标签样式 */
.chart-tabs {
  display: flex;
  gap: 6px;
}

.chart-tab {
  padding: 4px 10px;
  background: rgba(0, 195, 255, 0.1);
  border: 1px solid rgba(0, 195, 255, 0.2);
  border-radius: 16px;
  font-size: 11px;
  color: #6b8cae;
  cursor: pointer;
  transition: all 0.3s;
}

.chart-tab:hover {
  background: rgba(0, 195, 255, 0.2);
  color: #00c3ff;
}

.chart-tab.active {
  background: rgba(0, 195, 255, 0.3);
  border-color: #00c3ff;
  color: #00c3ff;
}

/* 图表样式 */
.chart-placeholder {
  position: relative;
  height: 100%;
}

.chart-line {
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  height: 100%;
  stroke: #00c3ff;
  stroke-width: 2px;
  fill: none;
}

.line-point {
  position: absolute;
  width: 4px;
  height: 4px;
  background: #00c3ff;
  border-radius: 50%;
  transform: translate(-50%, -50%);
  box-shadow: 0 0 6px rgba(0, 195, 255, 0.6);
}

.chart-labels {
  position: absolute;
  bottom: -18px;
  left: 0;
  right: 0;
  display: flex;
  justify-content: space-between;
  font-size: 9px;
  color: #6b8cae;
}

/* 图例样式 */
.chart-legend {
  display: flex;
  gap: 16px;
  margin-top: 8px;
}

.legend-item {
  display: flex;
  align-items: center;
  gap: 4px;
  font-size: 11px;
  color: #6b8cae;
}

.legend-dot {
  width: 6px;
  height: 6px;
  border-radius: 50%;
}

.legend-dot.current {
  background: #00c3ff;
  box-shadow: 0 0 6px rgba(0, 195, 255, 0.6);
}

.legend-dot.history {
  background: rgba(0, 195, 255, 0.3);
}

.legend-dot.warning {
  background: #ff7d00;
}

/* 水质数据样式 */
.quality-data {
  background: rgba(10, 22, 40, 0.6);
  border-radius: 8px;
  padding: 12px;
}

.data-header {
  display: flex;
  justify-content: space-between;
  margin-bottom: 8px;
}

.point-name {
  font-size: 13px;
  font-weight: 600;
  color: #ffffff;
}

.update-time {
  font-size: 11px;
  color: #6b8cae;
}

.data-grid {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 8px;
}

.data-item {
  padding: 8px;
  background: rgba(0, 0, 0, 0.3);
  border-radius: 6px;
}

.data-name {
  font-size: 11px;
  color: #6b8cae;
  margin-bottom: 2px;
}

.data-value {
  font-size: 15px;
  font-weight: 600;
  color: #ffffff;
}

.data-value.good {
  color: #00c853;
}

.data-value.warning {
  color: #ffaa00;
}

.data-standard {
  font-size: 10px;
  color: #6b8cae;
  margin-top: 2px;
}

.data-bar {
  height: 3px;
  background: rgba(0, 195, 255, 0.2);
  border-radius: 2px;
  margin-top: 4px;
}

.bar-fill {
  height: 100%;
  border-radius: 2px;
}

.bar-fill.good {
  background: linear-gradient(90deg, #00c853, #00a844);
}

.bar-fill.warning {
  background: linear-gradient(90deg, #ffaa00, #ff8800);
}

/* 产品筛选样式 */
.product-filters {
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.filter-chips {
  display: flex;
  gap: 6px;
  flex-wrap: wrap;
}

.chip {
  padding: 4px 10px;
  background: rgba(0, 195, 255, 0.1);
  border: 1px solid rgba(0, 195, 255, 0.2);
  border-radius: 16px;
  font-size: 11px;
  color: #a0dfff;
  cursor: pointer;
  transition: all 0.3s;
}

.chip:hover {
  background: rgba(0, 195, 255, 0.2);
}

.chip.active {
  background: rgba(0, 195, 255, 0.3);
  border-color: #00c3ff;
  color: #00c3ff;
}

.filter-selects {
  display: flex;
  gap: 8px;
}

.filter-selects select {
  flex: 1;
  padding: 6px 8px;
  background: rgba(10, 22, 40, 0.8);
  border: 1px solid rgba(0, 195, 255, 0.3);
  border-radius: 6px;
  font-size: 11px;
  color: #ffffff;
}

/* 产品卡片样式 */
.product-card {
  background: rgba(10, 22, 40, 0.6);
  border: 1px solid rgba(0, 195, 255, 0.15);
  border-radius: 10px;
  overflow: hidden;
  cursor: pointer;
  transition: all 0.3s ease;
  position: relative;
}

.product-card:hover {
  border-color: rgba(0, 195, 255, 0.4);
  transform: translateY(-4px);
  box-shadow: 0 8px 24px rgba(0, 195, 255, 0.2);
}

.product-card:hover .product-action {
  transform: translateY(0);
  opacity: 1;
}

.product-card .product-image {
  position: relative;
  height: 80px;
  overflow: hidden;
}

.product-card .product-image img {
  width: 100%;
  height: 100%;
  object-fit: cover;
  transition: transform 0.3s ease;
}

.product-card:hover .product-image img {
  transform: scale(1.05);
}

.product-badge {
  position: absolute;
  top: 6px;
  right: 6px;
  padding: 3px 8px;
  border-radius: 8px;
  font-size: 10px;
  font-weight: 600;
}

.product-badge.organic {
  background: rgba(0, 200, 83, 0.9);
  color: #ffffff;
}

.product-badge.green {
  background: rgba(0, 195, 255, 0.9);
  color: #ffffff;
}

.product-badge.pollution {
  background: rgba(255, 170, 0, 0.9);
  color: #ffffff;
}

.product-card .product-info {
  padding: 6px;
}

.product-name {
  font-size: 12px;
  font-weight: 600;
  color: #ffffff;
  margin-bottom: 4px;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

.product-meta {
  display: flex;
  flex-direction: column;
  gap: 1px;
  margin-bottom: 2px;
}

.meta-item {
  font-size: 9px;
  color: #6b8cae;
}

.product-indicators {
  display: flex;
  gap: 6px;
}

.indicator {
  display: flex;
  flex-direction: column;
}

.ind-name {
  font-size: 8px;
  color: #6b8cae;
}

.ind-value {
  font-size: 10px;
  font-weight: 600;
  color: #00c853;
}

.product-badge {
  position: absolute;
  top: 4px;
  right: 4px;
  padding: 2px 6px;
  border-radius: 6px;
  font-size: 9px; /* 减小字体 */
  font-weight: 600;
}

.product-action {
  padding: 6px;
  text-align: center;
  background: linear-gradient(135deg, #00c3ff, #0080ff);
  font-size: 11px;
  font-weight: 600;
  color: #ffffff;
  position: absolute;
  bottom: 0;
  left: 0;
  right: 0;
  transform: translateY(100%);
  opacity: 0;
  transition: all 0.3s ease;
}

/* 分页样式 */
.product-pagination {
  display: flex;
  justify-content: center;
  align-items: center;
  gap: 12px;
  padding: 12px;
  border-top: 1px solid rgba(0, 195, 255, 0.1);
  flex-shrink: 0;
}

.page-btn {
  padding: 6px 12px;
  background: rgba(0, 195, 255, 0.1);
  border-radius: 6px;
  font-size: 11px;
  color: #00c3ff;
  cursor: pointer;
}

.page-btn:hover:not(.disabled) {
  background: rgba(0, 195, 255, 0.2);
}

.page-btn.disabled {
  opacity: 0.4;
  cursor: not-allowed;
}

.page-info {
  font-size: 12px;
  color: #ffffff;
}

/* 区块链标签 */
.blockchain-badge {
  display: flex;
  align-items: center;
  gap: 4px;
  padding: 4px 10px;
  background: linear-gradient(135deg, #667eea, #764ba2);
  border-radius: 16px;
}

.badge-icon {
  font-size: 12px;
}

.badge-text {
  font-size: 11px;
  font-weight: 600;
  color: #ffffff;
}

/* 搜索框样式 */
.trace-search {
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.search-input-wrapper {
  display: flex;
  gap: 6px;
}

.trace-input {
  flex: 1;
  padding: 8px 12px;
  background: rgba(10, 22, 40, 0.8);
  border: 1px solid rgba(0, 195, 255, 0.3);
  border-radius: 8px;
  font-size: 13px;
  color: #ffffff;
}

.trace-input::placeholder {
  color: #6b8cae;
}

.scan-btn {
  display: flex;
  align-items: center;
  gap: 4px;
  padding: 0 12px;
  background: rgba(0, 195, 255, 0.1);
  border: 1px solid rgba(0, 195, 255, 0.3);
  border-radius: 8px;
  cursor: pointer;
  transition: all 0.3s;
}

.scan-btn:hover {
  background: rgba(0, 195, 255, 0.2);
}

.scan-icon {
  font-size: 14px;
}

.scan-text {
  font-size: 12px;
  color: #00c3ff;
}

.search-btn {
  padding: 8px;
  background: linear-gradient(135deg, #00c3ff, #0080ff);
  border-radius: 8px;
  text-align: center;
  font-size: 13px;
  font-weight: 600;
  color: #ffffff;
  cursor: pointer;
  transition: all 0.3s;
  position: relative;
  overflow: hidden;
}

.search-btn::before {
  content: '';
  position: absolute;
  top: 0;
  left: -100%;
  width: 100%;
  height: 100%;
  background: linear-gradient(90deg, transparent, rgba(255,255,255,0.2), transparent);
  transition: left 0.5s;
}

.search-btn:hover {
  transform: translateY(-1px);
  box-shadow: 0 4px 12px rgba(0, 195, 255, 0.4);
}

.search-btn:hover::before {
  left: 100%;
}

/* 溯源时间线样式 */
.timeline-items {
  position: relative;
}

.timeline-item {
  display: flex;
  gap: 8px;
  padding-bottom: 12px;
  position: relative;
}

.timeline-item:last-child {
  padding-bottom: 0;
}

.timeline-item::before {
  content: '';
  position: absolute;
  left: 7px;
  top: 18px;
  width: 1px;
  height: calc(100% - 18px);
  background: rgba(0, 195, 255, 0.3);
}

.timeline-item:last-child::before {
  display: none;
}

.timeline-dot {
  width: 14px;
  height: 14px;
  border-radius: 50%;
  background: rgba(0, 195, 255, 0.3);
  border: 2px solid #00c3ff;
  flex-shrink: 0;
  z-index: 1;
}

.timeline-dot.current {
  background: #00c3ff;
  box-shadow: 0 0 8px rgba(0, 195, 255, 0.5);
}

.timeline-content {
  flex: 1;
}

.stage-header {
  display: flex;
  justify-content: space-between;
  margin-bottom: 4px;
}

.stage-name {
  font-size: 12px;
  font-weight: 600;
  color: #ffffff;
}

.stage-time {
  font-size: 10px;
  color: #6b8cae;
}

.stage-details {
  margin-bottom: 4px;
}

.detail-row {
  display: flex;
  font-size: 11px;
  margin-bottom: 2px;
}

.detail-label {
  color: #6b8cae;
  width: 50px;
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
  gap: 4px;
  padding: 4px 8px;
  background: rgba(102, 126, 234, 0.15);
  border-radius: 4px;
}

.hash-icon {
  font-size: 10px;
}

.hash-value {
  font-size: 9px;
  color: #667eea;
  font-family: monospace;
}

/* 热点样式 */
.hotspot-item {
  display: flex;
  gap: 8px;
  padding: 8px;
  background: rgba(10, 22, 40, 0.6);
  border-radius: 8px;
  margin-bottom: 6px;
}

.hotspot-item:last-child {
  margin-bottom: 0;
}

.hotspot-rank {
  width: 22px;
  height: 22px;
  display: flex;
  align-items: center;
  justify-content: center;
  border-radius: 6px;
  font-size: 12px;
  font-weight: 700;
  flex-shrink: 0;
}

.hotspot-rank.rank-1 {
  background: linear-gradient(135deg, #ffd700, #ffaa00);
  color: #ffffff;
}

.hotspot-rank.rank-2 {
  background: linear-gradient(135deg, #c0c0c0, #a0a0a0);
  color: #ffffff;
}

.hotspot-rank.rank-3 {
  background: linear-gradient(135deg, #cd7f32, #a0522d);
  color: #ffffff;
}

.hotspot-rank.rank-4 {
  background: rgba(0, 195, 255, 0.2);
  color: #00c3ff;
}

.hotspot-content {
  flex: 1;
}

.hotspot-title {
  font-size: 12px;
  font-weight: 600;
  color: #ffffff;
  margin-bottom: 4px;
}

.hotspot-tags {
  display: flex;
  gap: 4px;
  margin-bottom: 4px;
}

.hotspot-tags .tag {
  padding: 2px 6px;
  background: rgba(0, 195, 255, 0.1);
  border-radius: 8px;
  font-size: 9px;
  color: #a0dfff;
}

.hotspot-stats {
  display: flex;
  gap: 8px;
}

.hotspot-stats .stat {
  display: flex;
  align-items: center;
  gap: 2px;
  font-size: 10px;
  color: #6b8cae;
}

.hotspot-vote {
  display: flex;
  flex-direction: column;
  gap: 4px;
}

.vote-btn {
  display: flex;
  align-items: center;
  gap: 2px;
  padding: 4px 8px;
  background: rgba(0, 195, 255, 0.1);
  border-radius: 6px;
  cursor: pointer;
  transition: all 0.3s;
}

.vote-btn:hover {
  background: rgba(0, 195, 255, 0.2);
}

.vote-btn.voted {
  background: rgba(0, 195, 255, 0.3);
}

.vote-icon {
  font-size: 11px;
}

.vote-count {
  font-size: 10px;
  color: #a0dfff;
}

/* 政策公告样式 */
.policy-item {
  display: flex;
  align-items: flex-start;
  gap: 8px;
  padding: 8px;
  background: rgba(10, 22, 40, 0.6);
  border-radius: 8px;
  margin-bottom: 6px;
  cursor: pointer;
  transition: all 0.3s;
}

.policy-item:hover {
  background: rgba(0, 195, 255, 0.1);
}

.policy-item.unread {
  border-left: 2px solid #00c3ff;
}

.policy-item.top {
  background: rgba(255, 170, 0, 0.1);
}

.policy-status {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 2px;
  min-width: 30px;
}

.status-dot {
  width: 6px;
  height: 6px;
  background: #00c3ff;
  border-radius: 50%;
}

.top-tag {
  padding: 1px 4px;
  background: #ff4d4f;
  border-radius: 4px;
  font-size: 8px;
  color: #ffffff;
}

.policy-content {
  flex: 1;
}

.policy-title {
  font-size: 12px;
  font-weight: 600;
  color: #ffffff;
  margin-bottom: 2px;
}

.policy-meta {
  display: flex;
  gap: 8px;
}

.policy-dept {
  font-size: 10px;
  color: #00c3ff;
}

.policy-date {
  font-size: 10px;
  color: #6b8cae;
}

.policy-actions {
  display: flex;
  flex-direction: column;
  gap: 4px;
}

.policy-actions .action-btn {
  display: flex;
  align-items: center;
  gap: 2px;
  font-size: 10px;
  color: #6b8cae;
  cursor: pointer;
  transition: all 0.3s;
  padding: 2px 4px;
  border-radius: 4px;
}

.policy-actions .action-btn:hover {
  color: #00c3ff;
  background: rgba(0, 195, 255, 0.1);
}

.policy-actions .action-btn .icon {
  font-size: 11px;
}

/* 政策评论样式 */
.policy-comments {
  margin-top: 8px;
  padding-top: 8px;
  border-top: 1px solid rgba(0, 195, 255, 0.1);
}

.comment-input {
  display: flex;
  gap: 4px;
  margin-bottom: 8px;
}

.comment-input input {
  flex: 1;
  padding: 6px 8px;
  background: rgba(0, 0, 0, 0.3);
  border: 1px solid rgba(0, 195, 255, 0.2);
  border-radius: 4px;
  color: #ffffff;
  font-size: 11px;
}

.comment-input input::placeholder {
  color: #6b8cae;
}

.comment-input button {
  padding: 0 10px;
  background: linear-gradient(135deg, #00c3ff, #0080ff);
  border: none;
  border-radius: 4px;
  color: #ffffff;
  font-size: 11px;
  font-weight: 600;
  cursor: pointer;
  transition: all 0.3s;
}

.comment-input button:hover {
  transform: translateY(-1px);
  box-shadow: 0 2px 8px rgba(0, 195, 255, 0.4);
}

.comment-list {
  display: flex;
  flex-direction: column;
  gap: 4px;
}

.comment-item {
  display: flex;
  align-items: center;
  gap: 4px;
  padding: 4px 6px;
  background: rgba(10, 22, 40, 0.6);
  border-radius: 4px;
  font-size: 10px;
}

.comment-user {
  font-weight: 600;
  color: #00c3ff;
}

.comment-text {
  flex: 1;
  color: #a0dfff;
}

.comment-time {
  color: #6b8cae;
  font-size: 9px;
}

/* 投诉表单样式 */
.complaint-form {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.form-group {
  display: flex;
  flex-direction: column;
  gap: 4px;
}

.form-group label {
  font-size: 12px;
  color: #a0dfff;
}

.form-group select,
.form-group input,
.form-group textarea {
  width: 100%;
  padding: 8px 10px;
  background: rgba(10, 22, 40, 0.8);
  border: 1px solid rgba(0, 195, 255, 0.3);
  border-radius: 6px;
  font-size: 12px;
  color: #ffffff;
  box-sizing: border-box;
}

.form-group textarea {
  min-height: 60px;
  resize: vertical;
}

.upload-area {
  display: flex;
  flex-direction: column;
  align-items: center;
  padding: 12px;
  background: rgba(0, 195, 255, 0.05);
  border: 1px dashed rgba(0, 195, 255, 0.3);
  border-radius: 6px;
  cursor: pointer;
  transition: all 0.3s;
}

.upload-area:hover {
  background: rgba(0, 195, 255, 0.1);
}

.upload-icon {
  font-size: 18px;
  margin-bottom: 4px;
}

.upload-text {
  font-size: 11px;
  color: #6b8cae;
}

.submit-btn {
  padding: 10px;
  background: linear-gradient(135deg, #00c3ff, #0080ff);
  border-radius: 8px;
  text-align: center;
  font-size: 13px;
  font-weight: 600;
  color: #ffffff;
  cursor: pointer;
  transition: all 0.3s;
}

.submit-btn:hover {
  transform: translateY(-1px);
  box-shadow: 0 4px 12px rgba(0, 195, 255, 0.4);
}

/* 我的投诉记录样式 */
.my-complaints {
  margin-top: 16px;
  border-top: 1px solid rgba(0, 195, 255, 0.1);
}

.complaints-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 10px 0;
  cursor: pointer;
}

.complaints-header span:first-child {
  font-size: 13px;
  color: #a0dfff;
}

.toggle-icon {
  font-size: 11px;
  color: #6b8cae;
}

.complaints-list {
  display: flex;
  flex-direction: column;
  gap: 8px;
  padding: 4px 0 8px;
}

.complaint-record {
  padding: 8px;
  background: rgba(10, 22, 40, 0.6);
  border-radius: 6px;
}

.record-header {
  display: flex;
  justify-content: space-between;
  margin-bottom: 4px;
}

.record-type {
  font-size: 11px;
  font-weight: 600;
  color: #ffffff;
}

.record-status {
  padding: 2px 6px;
  border-radius: 8px;
  font-size: 9px;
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
  font-size: 11px;
  color: #a0dfff;
  margin-bottom: 6px;
}

.record-progress {
  margin-bottom: 4px;
}

.record-progress .progress-bar {
  height: 4px;
  background: rgba(0, 195, 255, 0.2);
  border-radius: 2px;
}

.record-progress .progress-fill {
  height: 100%;
  background: linear-gradient(90deg, #00c3ff, #0080ff);
  border-radius: 2px;
}

.progress-text {
  font-size: 9px;
  color: #6b8cae;
  margin-top: 2px;
}

.record-time {
  font-size: 9px;
  color: #6b8cae;
}

/* 订阅按钮样式 */
.subscribe-btn {
  padding: 6px 12px;
  background: linear-gradient(135deg, #00c3ff, #0080ff);
  border-radius: 16px;
  font-size: 11px;
  font-weight: 600;
  color: #ffffff;
  cursor: pointer;
  transition: all 0.3s;
}

.subscribe-btn:hover {
  transform: translateY(-1px);
  box-shadow: 0 2px 8px rgba(0, 195, 255, 0.4);
}

/* 周期选择器 */
.period-select {
  padding: 4px 8px;
  background: rgba(10, 22, 40, 0.8);
  border: 1px solid rgba(0, 195, 255, 0.3);
  border-radius: 16px;
  font-size: 11px;
  color: #ffffff;
}

/* 弹窗样式 */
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
  width: 400px;
  background: rgba(13, 33, 55, 0.95);
  border: 1px solid rgba(0, 195, 255, 0.3);
  border-radius: 16px;
  backdrop-filter: blur(10px);
}

.modal-content.large {
  width: 600px;
  max-height: 80vh;
  overflow-y: auto;
}

.modal-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 16px 20px;
  border-bottom: 1px solid rgba(0, 195, 255, 0.1);
}

.modal-header h3 {
  font-size: 16px;
  font-weight: 600;
  color: #ffffff;
  margin: 0;
}

.close-btn {
  font-size: 18px;
  color: #6b8cae;
  cursor: pointer;
  transition: all 0.3s;
}

.close-btn:hover {
  color: #ff4d4f;
}

.modal-body {
  padding: 20px;
}

.modal-footer {
  display: flex;
  gap: 12px;
  padding: 16px 20px;
  border-top: 1px solid rgba(0, 195, 255, 0.1);
}

/* 订阅选项样式 */
.subscribe-group {
  margin-bottom: 16px;
}

.group-title {
  font-size: 13px;
  font-weight: 600;
  color: #ffffff;
  margin-bottom: 8px;
}

.checkbox-group {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
}

.checkbox-item {
  display: flex;
  align-items: center;
  gap: 4px;
  font-size: 12px;
  color: #a0dfff;
  cursor: pointer;
}

.checkbox-item input {
  accent-color: #00c3ff;
}

.channel-options {
  display: flex;
  gap: 12px;
}

.channel-item {
  display: flex;
  align-items: center;
  gap: 4px;
  font-size: 12px;
  color: #a0dfff;
  cursor: pointer;
}

.channel-icon {
  font-size: 14px;
}

/* 产品详情样式 */
.detail-top {
  display: flex;
  gap: 16px;
  margin-bottom: 20px;
}

.detail-image {
  width: 150px;
  height: 120px;
  border-radius: 8px;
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
  font-size: 18px;
  font-weight: 700;
  color: #ffffff;
  margin-bottom: 8px;
}

.detail-certifications {
  display: flex;
  gap: 6px;
  margin-bottom: 12px;
  flex-wrap: wrap;
}

.detail-info-grid {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 8px;
}

.info-item {
  display: flex;
  flex-direction: column;
  gap: 2px;
}

.info-label {
  font-size: 10px;
  color: #6b8cae;
}

.info-value {
  font-size: 12px;
  color: #ffffff;
}

.info-value.code {
  font-family: monospace;
  color: #00c3ff;
}

/* 质量评分样式 */
.quality-rating {
  margin: 12px 0;
  padding: 12px;
  background: rgba(10, 22, 40, 0.6);
  border-radius: 8px;
  border: 1px solid rgba(0, 195, 255, 0.15);
}

.rating-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 8px;
}

.rating-label {
  font-size: 12px;
  font-weight: 600;
  color: #ffffff;
}

.rating-value {
  font-size: 16px;
  font-weight: 700;
  color: #00c3ff;
  text-shadow: 0 0 8px rgba(0, 195, 255, 0.5);
}

.rating-bars {
  display: flex;
  flex-direction: column;
  gap: 6px;
}

.rating-bar-item {
  display: flex;
  align-items: center;
  gap: 8px;
}

.rating-bar-item .bar-label {
  width: 60px;
  font-size: 11px;
  color: #a0dfff;
}

.rating-bar-item .bar-container {
  flex: 1;
  height: 6px;
  background: rgba(0, 195, 255, 0.1);
  border-radius: 3px;
  overflow: hidden;
}

.rating-bar-item .bar-fill {
  height: 100%;
  background: linear-gradient(90deg, #00c3ff, #0080ff);
  border-radius: 3px;
  box-shadow: 0 0 6px rgba(0, 195, 255, 0.5);
}

.rating-bar-item .bar-value {
  width: 35px;
  font-size: 11px;
  font-weight: 600;
  color: #00c3ff;
  text-align: right;
}

/* 检测报告样式 */
.detail-report,
.detail-purchase,
.detail-reviews {
  margin-bottom: 20px;
}

.detail-report h4,
.detail-purchase h4,
.detail-reviews h4 {
  font-size: 14px;
  font-weight: 600;
  color: #ffffff;
  margin-bottom: 8px;
}

.report-table {
  background: rgba(10, 22, 40, 0.6);
  border-radius: 8px;
  overflow: hidden;
}

.report-header {
  display: grid;
  grid-template-columns: 1.5fr 1fr 1fr 0.8fr;
  padding: 8px 12px;
  background: rgba(0, 195, 255, 0.1);
  font-size: 11px;
  font-weight: 600;
  color: #a0dfff;
}

.report-row {
  display: grid;
  grid-template-columns: 1.5fr 1fr 1fr 0.8fr;
  padding: 8px 12px;
  border-top: 1px solid rgba(0, 195, 255, 0.1);
  font-size: 11px;
  color: #ffffff;
}

.report-row .result {
  font-weight: 600;
}

.report-row .result.pass {
  color: #00c853;
}

/* 购买渠道样式 */
.purchase-channels {
  display: flex;
  flex-direction: column;
  gap: 6px;
}

.purchase-channels .channel-item {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 8px 12px;
  background: rgba(10, 22, 40, 0.6);
  border-radius: 8px;
}

.channel-name {
  flex: 1;
  font-size: 12px;
  color: #ffffff;
}

.channel-price {
  font-size: 13px;
  font-weight: 600;
  color: #ff4d4f;
}

.channel-link {
  font-size: 11px;
  color: #00c3ff;
  cursor: pointer;
}

/* 评论样式 */
.review-form {
  background: rgba(10, 22, 40, 0.6);
  border-radius: 8px;
  padding: 12px;
  margin-bottom: 12px;
}

.review-form textarea {
  width: 100%;
  padding: 8px;
  background: rgba(0, 0, 0, 0.3);
  border: 1px solid rgba(0, 195, 255, 0.2);
  border-radius: 6px;
  color: #ffffff;
  resize: vertical;
  min-height: 60px;
  font-size: 12px;
  box-sizing: border-box;
}

.review-form .form-actions {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-top: 8px;
}

.rating-input {
  display: flex;
  align-items: center;
  gap: 4px;
}

.rating-input span {
  font-size: 11px;
  color: #6b8cae;
}

.stars {
  display: flex;
  gap: 2px;
}

.star {
  font-size: 14px;
  color: #6b8cae;
  cursor: pointer;
  transition: all 0.2s;
}

.star:hover {
  color: #ffaa00;
}

.star.active {
  color: #ffaa00;
}

.btn-submit {
  padding: 6px 16px;
  background: linear-gradient(135deg, #00c3ff, #0080ff);
  border: none;
  border-radius: 4px;
  color: #ffffff;
  font-size: 11px;
  font-weight: 600;
  cursor: pointer;
  transition: all 0.3s;
}

.btn-submit:hover {
  transform: translateY(-1px);
  box-shadow: 0 2px 8px rgba(0, 195, 255, 0.4);
}

.review-item {
  background: rgba(10, 22, 40, 0.6);
  border-radius: 8px;
  padding: 12px;
  margin-bottom: 8px;
}

.review-header {
  display: flex;
  align-items: center;
  gap: 8px;
  margin-bottom: 6px;
}

.reviewer {
  font-size: 11px;
  font-weight: 600;
  color: #ffffff;
}

.review-stars {
  display: flex;
  gap: 1px;
}

.review-stars .star {
  font-size: 11px;
  color: #6b8cae;
  cursor: default;
}

.review-stars .star.active {
  color: #ffaa00;
}

.review-date {
  font-size: 10px;
  color: #6b8cae;
  margin-left: auto;
}

.review-content {
  font-size: 11px;
  color: #a0dfff;
  line-height: 1.4;
  margin-bottom: 6px;
}

.review-actions {
  display: flex;
  gap: 12px;
}

.review-actions .action-btn {
  font-size: 10px;
  color: #6b8cae;
  cursor: pointer;
  transition: color 0.3s;
}

.review-actions .action-btn:hover {
  color: #00c3ff;
}

.no-reviews {
  text-align: center;
  padding: 20px;
  color: #6b8cae;
  font-size: 12px;
  background: rgba(10, 22, 40, 0.6);
  border-radius: 8px;
}

/* 滚动条样式 */
.quality-trend-panel .panel-body::-webkit-scrollbar,
.products-panel .product-grid::-webkit-scrollbar,
.traceability-panel .trace-result::-webkit-scrollbar,
.hotspot-panel .hotspot-list::-webkit-scrollbar,
.policy-panel .policy-list::-webkit-scrollbar,
.complaint-content::-webkit-scrollbar {
  width: 4px;
}

.quality-trend-panel .panel-body::-webkit-scrollbar-track,
.products-panel .product-grid::-webkit-scrollbar-track,
.traceability-panel .trace-result::-webkit-scrollbar-track,
.hotspot-panel .hotspot-list::-webkit-scrollbar-track,
.policy-panel .policy-list::-webkit-scrollbar-track,
.complaint-content::-webkit-scrollbar-track {
  background: rgba(0, 60, 120, 0.2);
  border-radius: 2px;
}

.quality-trend-panel .panel-body::-webkit-scrollbar-thumb,
.products-panel .product-grid::-webkit-scrollbar-thumb,
.traceability-panel .trace-result::-webkit-scrollbar-thumb,
.hotspot-panel .hotspot-list::-webkit-scrollbar-thumb,
.policy-panel .policy-list::-webkit-scrollbar-thumb,
.complaint-content::-webkit-scrollbar-thumb {
  background: rgba(0, 195, 255, 0.3);
  border-radius: 2px;
}

.quality-trend-panel .panel-body::-webkit-scrollbar-thumb:hover,
.products-panel .product-grid::-webkit-scrollbar-thumb:hover,
.traceability-panel .trace-result::-webkit-scrollbar-thumb:hover,
.hotspot-panel .hotspot-list::-webkit-scrollbar-thumb:hover,
.policy-panel .policy-list::-webkit-scrollbar-thumb:hover,
.complaint-content::-webkit-scrollbar-thumb:hover {
  background: rgba(0, 195, 255, 0.5);
}

/* 响应式设计 */
@media (max-width: 1200px) {
  .main-content {
    flex-direction: column;
    overflow-y: auto;
  }
  
  .left-area,
  .right-area {
    width: 100%;
  }
  
  .water-quality-row {
    height: auto;
    flex-direction: column;
  }
  
  .water-quality-panel,
  .quality-trend-panel {
    width: 100%;
    height: 300px;
  }
  
  .right-area .traceability-panel,
  .right-area .hotspot-panel,
  .right-area .policy-panel {
    height: auto;
    min-height: 250px;
  }
  
  .dashboard-header {
    flex-direction: column;
    align-items: flex-start;
    gap: 12px;
    height: auto;
    min-height: auto;
    padding: 16px;
  }
  
  .header-stats {
    flex-wrap: wrap;
    gap: 16px;
  }
}

@media (max-width: 768px) {
  .public-dashboard {
    padding: 10px;
  }
  
  .title {
    font-size: 20px;
  }
  
  .header-stats .stat-value {
    font-size: 20px;
  }
  
  .products-panel .product-grid {
    grid-template-columns: repeat(2, 1fr);
  }
  
  .product-card .product-image {
    height: 90px;
  }
  
  .modal-content {
    width: 90%;
  }
  
  .modal-content.large {
    width: 90%;
  }
  
  .detail-top {
    flex-direction: column;
  }
  
  .detail-image {
    width: 100%;
    height: 160px;
  }
}

@media (max-width: 480px) {
  .header-stats {
    flex-direction: column;
    align-items: flex-start;
    gap: 8px;
  }
  
  .header-stats .stat-item {
    text-align: left;
  }
  
  .products-panel .product-grid {
    grid-template-columns: 1fr;
  }
  
  .filter-selects {
    flex-direction: column;
  }
  
  .policy-item {
    flex-direction: column;
    align-items: flex-start;
  }
  
  .policy-actions {
    flex-direction: row;
    width: 100%;
    justify-content: flex-end;
  }
  
  .hotspot-item {
    flex-direction: column;
    align-items: flex-start;
  }
  
  .hotspot-vote {
    flex-direction: row;
    width: 100%;
    justify-content: flex-end;
  }
}
</style>

