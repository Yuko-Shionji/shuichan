<template>
  <div class="traceability-page">
    <!-- 页面头部 -->
    <div class="page-header glass-card">
      <div class="header-title">
        <div class="title-icon">
          <el-icon size="28"><Link /></el-icon>
        </div>
        <div class="title-content">
          <h2>质量安全溯源管理中心</h2>
          <span class="subtitle">基于区块链技术的全链条溯源管理系统</span>
        </div>
      </div>
      <div class="header-actions">
        <div class="search-box">
          <el-input 
            v-model="searchCode" 
            placeholder="输入溯源码查询" 
            class="search-input"
            @keyup.enter="search"
          >
            <template #prefix>
              <el-icon><Search /></el-icon>
            </template>
          </el-input>
          <el-button type="primary" class="action-btn primary" @click="search">
            <el-icon><Search /></el-icon>查询
          </el-button>
          <el-button type="info" class="action-btn" @click="scanCode">
            <el-icon><Camera /></el-icon>扫码
          </el-button>
        </div>
        <el-dropdown trigger="click" @command="handleBatchCommand">
          <el-button type="primary" class="action-btn primary">
            <el-icon><Plus /></el-icon>溯源操作<el-icon class="el-icon--right"><ArrowDown /></el-icon>
          </el-button>
          <template #dropdown>
            <el-dropdown-menu>
              <el-dropdown-item command="generate">
                <el-icon><Plus /></el-icon>生成溯源码
              </el-dropdown-item>
              <el-dropdown-item command="batchGenerate">
                <el-icon><Document /></el-icon>批量生成
              </el-dropdown-item>
              <el-dropdown-item command="export" divided>
                <el-icon><Download /></el-icon>批量导出
              </el-dropdown-item>
              <el-dropdown-item command="import">
                <el-icon><Upload /></el-icon>导入批次
              </el-dropdown-item>
              <el-dropdown-item command="link" divided>
                <el-icon><Link /></el-icon>关联养殖记录
              </el-dropdown-item>
            </el-dropdown-menu>
          </template>
        </el-dropdown>
      </div>
    </div>

    <!-- 核心指标概览 -->
    <div class="kpi-section" v-if="!traceData">
      <div 
        class="kpi-card glass-card" 
        v-for="kpi in kpiData" 
        :key="kpi.key"
        @click="drillDownKpi(kpi.key)"
      >
        <div class="kpi-icon" :style="{ background: kpi.gradient }">
          <el-icon size="20"><component :is="kpi.icon" /></el-icon>
        </div>
        <div class="kpi-content">
          <div class="kpi-value">{{ kpi.value }}</div>
          <div class="kpi-label">{{ kpi.label }}</div>
          <div class="kpi-trend" :class="kpi.trend > 0 ? 'up' : 'down'">
            <el-icon size="12"><ArrowUp v-if="kpi.trend > 0" /><ArrowDown v-else /></el-icon>
            <span>{{ Math.abs(kpi.trend).toFixed(3) }}%</span>
            <span class="trend-text">较上月</span>
          </div>
        </div>
      </div>
    </div>

    <!-- 功能快捷入口 -->
    <div class="quick-actions-section" v-if="!traceData">
      <div class="quick-actions-grid">
        <div class="quick-action-card" @click="openProductionChain">
          <div class="action-icon" style="background: linear-gradient(135deg, #409EFF 0%, #66b1ff 100%);">
            <el-icon size="20"><Timer /></el-icon>
          </div>
          <span class="action-label">生产环节</span>
        </div>
        <div class="quick-action-card" @click="openEnvironmentData">
          <div class="action-icon" style="background: linear-gradient(135deg, #67C23A 0%, #85ce61 100%);">
            <el-icon size="20"><Monitor /></el-icon>
          </div>
          <span class="action-label">环境数据</span>
        </div>
        <div class="quick-action-card" @click="openInputManagement">
          <div class="action-icon" style="background: linear-gradient(135deg, #E6A23C 0%, #ebb563 100%);">
            <el-icon size="20"><Document /></el-icon>
          </div>
          <span class="action-label">投入品管理</span>
        </div>
        <div class="quick-action-card" @click="openBlockchainVerify">
          <div class="action-icon" style="background: linear-gradient(135deg, #409EFF 0%, #66b1ff 100%);">
            <el-icon size="20"><Cpu /></el-icon>
          </div>
          <span class="action-label">区块链验证</span>
        </div>
        <div class="quick-action-card" @click="openRiskAnalysis">
          <div class="action-icon" style="background: linear-gradient(135deg, #F56C6C 0%, #f78989 100%);">
            <el-icon size="20"><Warning /></el-icon>
          </div>
          <span class="action-label">风险分析</span>
        </div>
        <div class="quick-action-card" @click="openConsumerView">
          <div class="action-icon" style="background: linear-gradient(135deg, #909399 0%, #c0c4cc 100%);">
            <el-icon size="20"><User /></el-icon>
          </div>
          <span class="action-label">消费者视图</span>
        </div>
      </div>
    </div>

    <!-- 主体内容区域 -->
    <div class="page-body" v-if="!traceData">
      <!-- 左侧：溯源概览与溯源码管理 -->
      <div class="left-section">
        <!-- 溯源概览 -->
        <div class="panel-card glass-card">
          <div class="card-header">
            <span class="title">溯源概览</span>
            <el-select v-model="overviewTimeRange" size="small" class="time-select">
              <el-option label="近7天" value="7d" />
              <el-option label="近30天" value="30d" />
              <el-option label="近90天" value="90d" />
              <el-option label="本年" value="1y" />
            </el-select>
          </div>
          <div class="card-body">
            <div class="overview-grid">
              <div class="overview-item" v-for="item in overviewStats" :key="item.key">
                <div class="item-value" :style="{ color: item.color }">{{ item.value }}</div>
                <div class="item-label">{{ item.label }}</div>
                <div class="item-trend" :class="item.trend > 0 ? 'up' : 'down'">
                  <el-icon size="10"><ArrowUp v-if="item.trend > 0" /><ArrowDown v-else /></el-icon>
                  {{ item.trend > 0 ? '+' : '' }}{{ item.trend.toFixed(3) }}%
                </div>
              </div>
            </div>
            <div class="scan-trend-section">
              <div class="section-title">
                <el-icon><TrendCharts /></el-icon>
                <span>扫码趋势</span>
              </div>
              <div ref="scanTrendChartRef" class="chart-container"></div>
            </div>
          </div>
        </div>

        <!-- 溯源码管理 -->
        <div class="panel-card glass-card">
          <div class="card-header">
            <span class="title">溯源码管理</span>
            <el-button type="primary" size="small" @click="openBatchGenerateDialog">
              <el-icon><Plus /></el-icon>批量生成
            </el-button>
          </div>
          <div class="card-body">
            <div class="code-stats">
              <div class="stat-bar">
                <div class="stat-progress">
                  <div class="progress-label">
                    <span>已使用</span>
                    <span>75.234%</span>
                  </div>
                  <el-progress :percentage="75.234" :stroke-width="6" :show-text="false" color="#409EFF" />
                </div>
                <div class="stat-numbers">
                  <div class="number-item">
                    <span class="number">8,650</span>
                    <span class="label">已使用</span>
                  </div>
                  <div class="number-item">
                    <span class="number">2,350</span>
                    <span class="label">未使用</span>
                  </div>
                </div>
              </div>
            </div>
            <div class="batch-list">
              <div class="list-header">
                <el-checkbox v-model="selectAllBatches" @change="toggleSelectAllBatches">全选</el-checkbox>
                <el-dropdown trigger="click" v-if="selectedBatches.length > 0" @command="handleBatchAction">
                  <el-button type="primary" size="small">
                    批量操作<el-icon class="el-icon--right"><ArrowDown /></el-icon>
                  </el-button>
                  <template #dropdown>
                    <el-dropdown-menu>
                      <el-dropdown-item command="export">
                        <el-icon><Download /></el-icon>导出
                      </el-dropdown-item>
                      <el-dropdown-item command="link">
                        <el-icon><Link /></el-icon>关联养殖
                      </el-dropdown-item>
                      <el-dropdown-item command="delete" divided>
                        <el-icon><Delete /></el-icon>删除
                      </el-dropdown-item>
                    </el-dropdown-menu>
                  </template>
                </el-dropdown>
              </div>
              <div class="batch-items">
                <div 
                  class="batch-item" 
                  v-for="batch in recentBatches" 
                  :key="batch.id"
                  :class="{ selected: batch.selected }"
                  @click="selectBatch(batch)"
                >
                  <el-checkbox v-model="batch.selected" @click.stop @change="updateBatchSelection(batch)" />
                  <div class="batch-info">
                    <div class="batch-header">
                      <span class="batch-name">{{ batch.name }}</span>
                      <el-tag :type="batch.statusType" size="small">{{ batch.status }}</el-tag>
                    </div>
                    <div class="batch-code">{{ batch.code }}</div>
                    <div class="batch-meta">
                      <span><el-icon><Document /></el-icon>{{ batch.count }}个码</span>
                      <span><el-icon><Calendar /></el-icon>{{ batch.date }}</span>
                      <span v-if="batch.linked" class="linked">
                        <el-icon><Link /></el-icon>已关联
                      </span>
                    </div>
                  </div>
                </div>
              </div>
            </div>
          </div>
        </div>
      </div>

      <!-- 中间：全链条溯源图谱 -->
      <div class="center-section">
        <div class="panel-card glass-card full-height">
          <div class="card-header">
            <span class="title">全链条溯源图谱</span>
            <div class="header-filters">
              <el-select v-model="selectedProduct" size="small" class="product-select">
                <el-option label="恒兴南沙基地-生鱼批次" value="fish1" />
                <el-option label="佛山顺德基地-罗虾批次" value="shrimp1" />
                <el-option label="肇庆端州基地-草鱼批次" value="grass1" />
              </el-select>
              <el-button type="info" size="small" @click="refreshGraph">
                <el-icon><Refresh /></el-icon>刷新
              </el-button>
            </div>
          </div>
          <div class="card-body">
            <div class="graph-container">
              <div class="graph-flow">
                <div 
                  class="graph-node" 
                  v-for="(node, index) in traceGraph.nodes" 
                  :key="node.id"
                  :class="{ active: selectedGraphNode?.id === node.id, completed: node.completed }"
                  @click="selectGraphNode(node)"
                >
                  <div class="node-wrapper">
                    <div class="node-icon" :style="{ background: node.gradient }">
                      <el-icon size="24"><component :is="node.icon" /></el-icon>
                    </div>
                    <div class="node-content">
                      <div class="node-title">{{ node.title }}</div>
                      <div class="node-time">{{ node.time }}</div>
                      <div class="node-status" :class="node.statusType">{{ node.status }}</div>
                    </div>
                    <div class="blockchain-badge" v-if="node.blockchain">
                      <el-icon><Cpu /></el-icon>
                      <span>已上链</span>
                    </div>
                  </div>
                  <div class="node-arrow" v-if="index < traceGraph.nodes.length - 1">
                    <el-icon size="20"><ArrowRight /></el-icon>
                  </div>
                </div>
              </div>
              
              <!-- 节点详情面板 -->
              <div class="node-detail-panel" v-if="selectedGraphNode">
                <div class="panel-header">
                  <div class="header-title">
                    <el-icon size="18"><component :is="selectedGraphNode.icon" /></el-icon>
                    <span>{{ selectedGraphNode.title }}详情</span>
                  </div>
                  <el-button type="info" size="small" circle @click="selectedGraphNode = null">
                    <el-icon><Close /></el-icon>
                  </el-button>
                </div>
                <div class="panel-content">
                  <div class="detail-section">
                    <div class="section-title">基本信息</div>
                    <div class="detail-grid">
                      <div class="detail-item">
                        <span class="item-label">环节名称</span>
                        <span class="item-value">{{ selectedGraphNode.title }}</span>
                      </div>
                      <div class="detail-item">
                        <span class="item-label">执行时间</span>
                        <span class="item-value">{{ selectedGraphNode.time }}</span>
                      </div>
                      <div class="detail-item">
                        <span class="item-label">责任主体</span>
                        <span class="item-value">{{ selectedGraphNode.operator }}</span>
                      </div>
                      <div class="detail-item">
                        <span class="item-label">当前状态</span>
                        <el-tag :type="selectedGraphNode.statusType" size="small">{{ selectedGraphNode.status }}</el-tag>
                      </div>
                    </div>
                  </div>
                  
                  <div class="detail-section" v-if="selectedGraphNode.keyData">
                    <div class="section-title">关键数据</div>
                    <div class="key-data-list">
                      <div class="key-data-item" v-for="(value, key) in selectedGraphNode.keyData" :key="key">
                        <span class="data-label">{{ key }}</span>
                        <span class="data-value">{{ value }}</span>
                      </div>
                    </div>
                  </div>
                  
                  <div class="detail-section" v-if="selectedGraphNode.blockchain">
                    <div class="section-title blockchain-title">
                      <el-icon><Link /></el-icon>
                      <span>区块链存证</span>
                    </div>
                    <div class="blockchain-data">
                      <div class="chain-row">
                        <span class="chain-label">区块高度</span>
                        <span class="chain-value highlight">{{ selectedGraphNode.blockchain.height }}</span>
                      </div>
                      <div class="chain-row">
                        <span class="chain-label">交易哈希</span>
                        <span class="chain-value hash">{{ selectedGraphNode.blockchain.hash }}</span>
                        <el-button type="primary" size="small" link @click="copyHash(selectedGraphNode.blockchain.hash)">
                          <el-icon><DocumentCopy /></el-icon>
                        </el-button>
                      </div>
                      <div class="chain-row">
                        <span class="chain-label">上链时间</span>
                        <span class="chain-value">{{ selectedGraphNode.blockchain.time }}</span>
                      </div>
                      <div class="chain-row">
                        <span class="chain-label">存证节点</span>
                        <span class="chain-value">{{ selectedGraphNode.blockchain.node }}</span>
                      </div>
                    </div>
                  </div>
                </div>
              </div>
              
              <!-- 空状态提示 -->
              <div class="empty-state" v-if="!selectedGraphNode">
                <el-icon size="48" color="#409EFF"><Pointer /></el-icon>
                <p>点击上方节点查看详细信息</p>
              </div>
            </div>
          </div>
        </div>
      </div>

      <!-- 右侧：问题召回与数据分析 -->
      <div class="right-section">
        <!-- 问题产品召回 -->
        <div class="panel-card glass-card">
          <div class="card-header">
            <span class="title">问题产品召回</span>
            <el-button type="danger" size="small" @click="openRecallDialog">
              <el-icon><Bell /></el-icon>发起召回
            </el-button>
          </div>
          <div class="card-body">
            <div class="recall-stats">
              <div class="recall-progress">
                <div class="progress-item">
                  <span class="progress-label">召回中</span>
                  <el-progress :percentage="40" :stroke-width="4" color="#E6A23C" />
                </div>
                <div class="progress-item">
                  <span class="progress-label">处理中</span>
                  <el-progress :percentage="30" :stroke-width="4" color="#409EFF" />
                </div>
                <div class="progress-item">
                  <span class="progress-label">已完成</span>
                  <el-progress :percentage="30" :stroke-width="4" color="#67C23A" />
                </div>
              </div>
            </div>
            <div class="recall-list">
              <div 
                class="recall-item" 
                v-for="recall in recallList" 
                :key="recall.id"
                @click="viewRecallDetail(recall)"
              >
                <div class="recall-header">
                  <div class="recall-product">
                    <el-icon size="16"><Warning /></el-icon>
                    <span>{{ recall.product }}</span>
                  </div>
                  <el-tag :type="recall.statusType" size="small">{{ recall.status }}</el-tag>
                </div>
                <div class="recall-batch">批次: {{ recall.batch }}</div>
                <div class="recall-reason">
                  <el-icon><InfoFilled /></el-icon>
                  <span>{{ recall.reason }}</span>
                </div>
                <div class="recall-progress-bar">
                  <el-progress 
                    :percentage="recall.progress" 
                    :stroke-width="3" 
                    :color="getRecallProgressColor(recall.status)"
                  />
                  <span class="progress-text">{{ recall.progress }}%</span>
                </div>
                <div class="recall-meta">
                  <span><el-icon><Calendar /></el-icon>{{ recall.time }}</span>
                  <span><el-icon><User /></el-icon>{{ recall.handler }}</span>
                </div>
              </div>
            </div>
          </div>
        </div>

        <!-- 溯源数据分析 -->
        <div class="panel-card glass-card">
          <div class="card-header">
            <span class="title">溯源数据分析</span>
            <el-dropdown trigger="click" @command="handleChartFilter">
              <el-button type="info" size="small">
                <el-icon><Filter /></el-icon>筛选
              </el-button>
              <template #dropdown>
                <el-dropdown-menu>
                  <el-dropdown-item command="time">按时间</el-dropdown-item>
                  <el-dropdown-item command="region">按区域</el-dropdown-item>
                  <el-dropdown-item command="product">按产品</el-dropdown-item>
                </el-dropdown-menu>
              </template>
            </el-dropdown>
          </div>
          <div class="card-body">
            <div class="chart-tabs">
              <div 
                class="tab-item" 
                :class="{ active: activeChartTab === 'type' }"
                @click="switchChartTab('type')"
              >类型分布</div>
              <div 
                class="tab-item" 
                :class="{ active: activeChartTab === 'region' }"
                @click="switchChartTab('region')"
              >区域热力</div>
            </div>
            <div class="chart-content">
              <div ref="typeDistributionChartRef" class="chart-container" v-show="activeChartTab === 'type'"></div>
              <div ref="regionHeatmapChartRef" class="chart-container" v-show="activeChartTab === 'region'"></div>
            </div>
          </div>
        </div>

      </div>
    </div>

    <!-- 溯源查询结果 -->
    <div class="trace-result" v-if="traceData">
      <div class="result-header glass-card">
        <el-button type="info" @click="backToOverview">
          <el-icon><ArrowLeft /></el-icon>返回概览
        </el-button>
        <div class="result-title">
          <el-icon size="24" color="#67C23A"><CircleCheck /></el-icon>
          <span>溯源验证成功</span>
        </div>
      </div>
      
      <div class="result-content">
        <div class="product-card glass-card">
          <div class="card-main">
            <div class="qr-section">
              <div class="qr-display">
                <el-icon size="80" color="#409EFF"><Grid /></el-icon>
              </div>
              <div class="qr-info">
                <div class="trace-code">{{ traceData.code }}</div>
                <el-tag :type="traceData.statusType" size="large">{{ traceData.statusText }}</el-tag>
              </div>
            </div>
            <div class="product-info">
              <h3>{{ traceData.productName }}</h3>
              <div class="info-tags">
                <el-tag type="info">{{ traceData.base }}</el-tag>
                <el-tag type="info">{{ traceData.pond }}</el-tag>
                <el-tag type="success">{{ traceData.inspectStatus }}</el-tag>
              </div>
              <div class="info-grid">
                <div class="info-item" v-for="(value, key) in traceData.details" :key="key">
                  <span class="item-label">{{ key }}</span>
                  <span class="item-value">{{ value }}</span>
                </div>
              </div>
            </div>
          </div>
        </div>
        
        <div class="timeline-card glass-card">
          <div class="card-header">
            <span class="title">全程溯源记录</span>
            <el-button type="info" size="small" @click="exportTraceReport">
              <el-icon><Download /></el-icon>导出报告
            </el-button>
          </div>
          <div class="timeline-content">
            <el-timeline>
              <el-timeline-item
                v-for="(step, index) in traceSteps"
                :key="index"
                :type="step.type"
                :timestamp="step.time"
                placement="top"
              >
                <div class="timeline-detail">
                  <div class="detail-title">{{ step.title }}</div>
                  <div class="detail-content">
                    <div class="content-row" v-for="(value, key) in step.details" :key="key">
                      <span class="row-label">{{ key }}:</span>
                      <span class="row-value">{{ value }}</span>
                    </div>
                  </div>
                  <div class="blockchain-verify" v-if="step.blockchain">
                    <el-icon color="#67C23A"><CircleCheck /></el-icon>
                    <span>区块链存证已验证</span>
                  </div>
                </div>
              </el-timeline-item>
            </el-timeline>
          </div>
        </div>
        
        <div class="blockchain-card glass-card">
          <div class="card-header">
            <span class="title">区块链存证信息</span>
          </div>
          <div class="blockchain-content">
            <div class="chain-info-grid">
              <div class="chain-item">
                <div class="item-icon">
                  <el-icon size="24"><Link /></el-icon>
                </div>
                <div class="item-content">
                  <span class="item-label">区块高度</span>
                  <span class="item-value">{{ blockchain.height }}</span>
                </div>
              </div>
              <div class="chain-item">
                <div class="item-icon">
                  <el-icon size="24"><Document /></el-icon>
                </div>
                <div class="item-content">
                  <span class="item-label">交易哈希</span>
                  <span class="item-value hash">{{ blockchain.hash }}</span>
                </div>
              </div>
              <div class="chain-item">
                <div class="item-icon">
                  <el-icon size="24"><Timer /></el-icon>
                </div>
                <div class="item-content">
                  <span class="item-label">上链时间</span>
                  <span class="item-value">{{ blockchain.time }}</span>
                </div>
              </div>
              <div class="chain-item">
                <div class="item-icon">
                  <el-icon size="24"><Cpu /></el-icon>
                </div>
                <div class="item-content">
                  <span class="item-label">共识节点</span>
                  <span class="item-value">{{ blockchain.node }}</span>
                </div>
              </div>
            </div>
          </div>
        </div>
      </div>
    </div>

    <!-- KPI详情对话框 -->
    <el-dialog v-model="kpiDetailDialogVisible" :title="currentKpiDetail?.title || '指标详情'" width="700px" class="kpi-detail-dialog">
      <div v-if="currentKpiDetail" class="kpi-detail-content">
        <div class="detail-header">
          <div class="header-value" :style="{ color: currentKpiDetail.color }">{{ currentKpiDetail.value }}</div>
          <div class="header-trend" :class="currentKpiDetail.trend > 0 ? 'up' : 'down'">
            <el-icon size="16"><ArrowUp v-if="currentKpiDetail.trend > 0" /><ArrowDown v-else /></el-icon>
            <span>{{ Math.abs(currentKpiDetail.trend).toFixed(3) }}%</span>
            <span class="trend-text">较上月</span>
          </div>
        </div>
        <div ref="kpiDetailChartRef" class="detail-chart"></div>
        <div class="detail-stats">
          <div class="stat-row" v-for="stat in currentKpiDetail.stats" :key="stat.label">
            <span class="stat-label">{{ stat.label }}</span>
            <span class="stat-value" :style="{ color: stat.color || '#fff' }">{{ stat.value }}</span>
            <el-progress v-if="stat.progress" :percentage="stat.progress" :stroke-width="8" :color="stat.color" class="stat-progress" />
          </div>
        </div>
      </div>
    </el-dialog>

    <!-- 批量生成溯源码对话框 -->
    <el-dialog v-model="batchGenerateDialogVisible" title="批量生成溯源码" width="500px">
      <el-form :model="batchGenerateForm" label-width="100px">
        <el-form-item label="产品类型">
          <el-select v-model="batchGenerateForm.productType" class="full-width">
            <el-option label="生鱼" value="fish" />
            <el-option label="罗虾" value="shrimp" />
            <el-option label="草鱼" value="grass" />
          </el-select>
        </el-form-item>
        <el-form-item label="生成数量">
          <el-input-number v-model="batchGenerateForm.count" :min="1" :max="10000" class="full-width" />
        </el-form-item>
        <el-form-item label="关联养殖">
          <el-select v-model="batchGenerateForm.breedingRecord" class="full-width">
            <el-option label="恒兴南沙基地-1号塘" value="pond1" />
            <el-option label="佛山顺德基地-3号塘" value="pond2" />
          </el-select>
        </el-form-item>
        <el-form-item label="产品分级">
          <el-select v-model="batchGenerateForm.grade" class="full-width">
            <el-option label="特级" value="A" />
            <el-option label="一级" value="B" />
            <el-option label="二级" value="C" />
          </el-select>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="batchGenerateDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="submitBatchGenerate">生成</el-button>
      </template>
    </el-dialog>

    <!-- 发起召回对话框 -->
    <el-dialog v-model="recallDialogVisible" title="发起产品召回" width="600px">
      <el-form :model="recallForm" label-width="100px">
        <el-form-item label="召回产品">
          <el-select v-model="recallForm.product" class="full-width">
            <el-option label="生鱼" value="fish" />
            <el-option label="罗虾" value="shrimp" />
            <el-option label="草鱼" value="grass" />
          </el-select>
        </el-form-item>
        <el-form-item label="问题批次">
          <el-select v-model="recallForm.batch" class="full-width">
            <el-option label="AQ20250715001" value="batch1" />
            <el-option label="AQ20250714002" value="batch2" />
          </el-select>
        </el-form-item>
        <el-form-item label="召回原因">
          <el-select v-model="recallForm.reason" class="full-width">
            <el-option label="药残检测超标" value="residue" />
            <el-option label="重金属超标" value="heavyMetal" />
            <el-option label="微生物超标" value="bacteria" />
            <el-option label="包装标识错误" value="label" />
          </el-select>
        </el-form-item>
        <el-form-item label="影响范围">
          <el-input-number v-model="recallForm.affectedCount" :min="1" class="full-width" />
        </el-form-item>
        <el-form-item label="召回方案">
          <el-input v-model="recallForm.plan" type="textarea" :rows="3" placeholder="请输入召回处置方案..." />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="recallDialogVisible = false">取消</el-button>
        <el-button type="danger" @click="submitRecall">确认召回</el-button>
      </template>
    </el-dialog>

    <!-- 召回详情对话框 -->
    <el-dialog v-model="recallDetailDialogVisible" title="召回详情" width="650px">
      <div v-if="currentRecall" class="recall-detail-content">
        <div class="detail-header" :class="currentRecall.statusType">
          <el-icon size="32"><Warning /></el-icon>
          <div class="header-info">
            <span class="recall-title">{{ currentRecall.product }} - {{ currentRecall.batch }}</span>
            <el-tag :type="currentRecall.statusType" size="large">{{ currentRecall.status }}</el-tag>
          </div>
        </div>
        <div class="detail-section">
          <div class="section-title">召回信息</div>
          <div class="info-list">
            <div class="info-row">
              <span class="row-label">召回原因</span>
              <span class="row-value">{{ currentRecall.reason }}</span>
            </div>
            <div class="info-row">
              <span class="row-label">发起时间</span>
              <span class="row-value">{{ currentRecall.time }}</span>
            </div>
            <div class="info-row">
              <span class="row-label">处理人员</span>
              <span class="row-value">{{ currentRecall.handler }}</span>
            </div>
            <div class="info-row">
              <span class="row-label">影响数量</span>
              <span class="row-value">{{ currentRecall.affectedCount }}件</span>
            </div>
          </div>
        </div>
        <div class="detail-section">
          <div class="section-title">召回进度</div>
          <el-steps :active="currentRecall.step" finish-status="success">
            <el-step title="发起召回" description="2025-07-15 10:00" />
            <el-step title="通知养殖户" description="2025-07-15 10:30" />
            <el-step title="产品追溯" description="进行中" />
            <el-step title="执行召回" description="待处理" />
            <el-step title="结果反馈" description="待处理" />
          </el-steps>
        </div>
        <div class="detail-section">
          <div class="section-title">全链路追溯</div>
          <div class="trace-flow-mini">
            <div class="flow-item" v-for="(node, index) in currentRecall.traceNodes" :key="index">
              <div class="flow-dot" :class="node.status"></div>
              <span class="flow-name">{{ node.name }}</span>
            </div>
          </div>
        </div>
      </div>
    </el-dialog>

    <!-- 数据筛选对话框 -->
    <el-dialog v-model="filterDialogVisible" title="数据筛选" width="500px">
      <el-form :model="chartFilter" label-width="80px">
        <el-form-item label="时间范围">
          <el-select v-model="chartFilter.timeRange" class="full-width">
            <el-option label="全部" value="all" />
            <el-option label="本周" value="week" />
            <el-option label="本月" value="month" />
          </el-select>
        </el-form-item>
        <el-form-item label="区域">
          <el-select v-model="chartFilter.region" class="full-width">
            <el-option label="全部" value="all" />
            <el-option label="广州" value="guangzhou" />
            <el-option label="佛山" value="foshan" />
            <el-option label="肇庆" value="zhaoqing" />
            <el-option label="东莞" value="dongguan" />
            <el-option label="深圳" value="shenzhen" />
          </el-select>
        </el-form-item>
        <el-form-item label="产品类型">
          <el-select v-model="chartFilter.product" class="full-width">
            <el-option label="全部" value="all" />
            <el-option label="生鱼" value="fish" />
            <el-option label="罗虾" value="shrimp" />
            <el-option label="草鱼" value="grass" />
          </el-select>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="resetFilter">重置</el-button>
        <el-button type="primary" @click="applyFilter">应用筛选</el-button>
      </template>
    </el-dialog>

    <!-- 生产环节对话框 -->
    <el-dialog v-model="showProductionChain" title="全链条生产环节" width="900px">
      <div class="production-chain-content">
        <div class="chain-timeline">
          <div v-for="(stage, index) in productionChainData.stages" :key="stage.id" class="timeline-item" :class="stage.status">
            <div class="timeline-marker">
              <div class="marker-number">{{ index + 1 }}</div>
              <div class="marker-line" v-if="index < productionChainData.stages.length - 1"></div>
            </div>
            <div class="timeline-content">
              <div class="stage-header">
                <span class="stage-name">{{ stage.name }}</span>
                <el-tag :type="stage.status === 'completed' ? 'success' : 'primary'" size="small">
                  {{ stage.status === 'completed' ? '已完成' : '进行中' }}
                </el-tag>
              </div>
              <div class="stage-dates">
                <span><el-icon><Calendar /></el-icon>{{ stage.startDate }} 至 {{ stage.endDate }}</span>
                <span class="days">{{ stage.days }}天</span>
              </div>
            </div>
          </div>
        </div>
      </div>
    </el-dialog>

    <!-- 环境数据对话框 -->
    <el-dialog v-model="showEnvironmentData" title="环境数据监测" width="1000px">
      <div class="environment-data-content">
        <div class="env-chart-section">
          <h4>水质监测趋势</h4>
          <div ref="environmentChartRef" class="env-chart"></div>
        </div>
        <div class="env-data-tables">
          <div class="data-table-section">
            <h4>水质数据记录</h4>
            <el-table :data="environmentData.waterQuality" stripe size="small">
              <el-table-column prop="date" label="日期" width="100" />
              <el-table-column prop="temperature" label="水温(°C)" width="90" />
              <el-table-column prop="ph" label="pH值" width="80" />
              <el-table-column prop="oxygen" label="溶解氧(mg/L)" width="110" />
              <el-table-column prop="ammonia" label="氨氮(mg/L)" width="110" />
            </el-table>
          </div>
          <div class="data-table-section">
            <h4>天气数据记录</h4>
            <el-table :data="environmentData.weather" stripe size="small">
              <el-table-column prop="date" label="日期" width="100" />
              <el-table-column prop="temp" label="气温(°C)" width="90" />
              <el-table-column prop="humidity" label="湿度(%)" width="90" />
              <el-table-column prop="wind" label="风力(级)" width="90" />
              <el-table-column prop="weather" label="天气" width="80" />
            </el-table>
          </div>
        </div>
      </div>
    </el-dialog>

    <!-- 投入品管理对话框 -->
    <el-dialog v-model="showInputManagement" title="投入品管理记录" width="900px">
      <div class="input-management-content">
        <div class="input-section">
          <h4>饲料使用记录</h4>
          <el-table :data="inputManagementData.feed" stripe size="small">
            <el-table-column prop="date" label="投喂日期" width="110" />
            <el-table-column prop="type" label="饲料类型" width="120" />
            <el-table-column prop="brand" label="品牌" width="100" />
            <el-table-column prop="quantity" label="用量" width="80" />
            <el-table-column prop="batch" label="批次号" width="140" />
          </el-table>
        </div>
        <div class="input-section">
          <h4>药品使用记录</h4>
          <el-table :data="inputManagementData.medicine" stripe size="small">
            <el-table-column prop="date" label="使用日期" width="110" />
            <el-table-column prop="type" label="药品名称" width="120" />
            <el-table-column prop="brand" label="品牌" width="100" />
            <el-table-column prop="quantity" label="用量" width="80" />
            <el-table-column prop="purpose" label="用途" width="100" />
            <el-table-column prop="batch" label="批次号" width="140" />
          </el-table>
        </div>
        <div class="input-section">
          <h4>质量检测报告</h4>
          <el-table :data="inputManagementData.inspection" stripe size="small">
            <el-table-column prop="date" label="检测日期" width="110" />
            <el-table-column prop="item" label="检测项目" width="120" />
            <el-table-column prop="result" label="检测结果" width="100">
              <template #default="scope">
                <el-tag :type="scope.row.result === '合格' ? 'success' : 'danger'" size="small">{{ scope.row.result }}</el-tag>
              </template>
            </el-table-column>
            <el-table-column prop="agency" label="检测机构" width="150" />
            <el-table-column prop="report" label="报告编号" width="140" />
          </el-table>
        </div>
      </div>
    </el-dialog>

    <!-- 区块链验证对话框 -->
    <el-dialog v-model="showBlockchainVerify" title="区块链存证验证" width="700px">
      <div class="blockchain-verify-content">
        <div class="verify-header">
          <div class="verify-status">
            <el-icon size="48" color="#67C23A"><CircleCheck /></el-icon>
            <span class="status-text">数据验证通过</span>
          </div>
          <div class="verify-score">
            <span class="score-label">可信度评分</span>
            <span class="score-value">98.5</span>
          </div>
        </div>
        <div class="blockchain-info">
          <div class="info-row">
            <span class="info-label">区块高度</span>
            <span class="info-value highlight">{{ blockchainVerifyData.height }}</span>
          </div>
          <div class="info-row">
            <span class="info-label">交易哈希</span>
            <span class="info-value hash">{{ blockchainVerifyData.hash }}</span>
            <el-button type="primary" text size="small" @click="copyHash(blockchainVerifyData.hash)">复制</el-button>
          </div>
          <div class="info-row">
            <span class="info-label">时间戳</span>
            <span class="info-value">{{ blockchainVerifyData.timestamp }}</span>
          </div>
          <div class="info-row">
            <span class="info-label">共识节点</span>
            <span class="info-value">{{ blockchainVerifyData.node }}</span>
          </div>
          <div class="info-row">
            <span class="info-label">确认数</span>
            <span class="info-value">{{ blockchainVerifyData.confirmations }} 个区块</span>
          </div>
          <div class="info-row">
            <span class="info-label">数据哈希</span>
            <span class="info-value hash">{{ blockchainVerifyData.dataHash }}</span>
          </div>
          <div class="info-row">
            <span class="info-label">Merkle根</span>
            <span class="info-value hash">{{ blockchainVerifyData.merkleRoot }}</span>
          </div>
        </div>
        <div class="transaction-list">
          <h4>上链交易记录</h4>
          <div class="transaction-item" v-for="(tx, index) in blockchainVerifyData.transactions" :key="index">
            <div class="tx-type">{{ tx.type }}</div>
            <div class="tx-hash">{{ tx.hash }}</div>
            <div class="tx-time">{{ tx.time }}</div>
          </div>
        </div>
        <div class="verify-actions">
          <el-button type="primary" @click="verifyBlockchainData">
            <el-icon><Refresh /></el-icon>重新验证
          </el-button>
          <el-button @click="viewBlockchainExplorer">在浏览器中查看</el-button>
        </div>
      </div>
    </el-dialog>

    <!-- 风险分析对话框 -->
    <el-dialog v-model="showRiskAnalysis" title="智能风险分析" width="800px">
      <div class="risk-analysis-content">
        <div class="risk-overview">
          <div class="risk-score-card" :class="riskAnalysisData.riskLevel">
            <div class="score-value">{{ riskAnalysisData.riskScore }}</div>
            <div class="score-label">综合风险评分</div>
            <div class="risk-level">{{ riskAnalysisData.riskLevel === 'low' ? '低风险' : riskAnalysisData.riskLevel === 'medium' ? '中风险' : '高风险' }}</div>
          </div>
          <div class="risk-factors">
            <h4>风险因子分析</h4>
            <div class="factor-list">
              <div class="factor-item" v-for="factor in riskAnalysisData.riskFactors" :key="factor.name">
                <div class="factor-info">
                  <span class="factor-name">{{ factor.name }}</span>
                  <el-tag :type="factor.level === 'low' ? 'success' : factor.level === 'medium' ? 'warning' : 'danger'" size="small">
                    {{ factor.level === 'low' ? '低风险' : factor.level === 'medium' ? '中风险' : '高风险' }}
                  </el-tag>
                </div>
                <div class="factor-score">
                  <el-progress :percentage="factor.score" :color="factor.score > 80 ? '#67C23A' : factor.score > 60 ? '#E6A23C' : '#F56C6C'" />
                </div>
              </div>
            </div>
          </div>
        </div>
        <div class="risk-warnings">
          <h4>预警提醒</h4>
          <el-alert v-for="(warning, index) in riskAnalysisData.warnings" :key="index" :title="warning.message" :type="warning.type" show-icon :closable="false" />
        </div>
        <div class="risk-suggestions">
          <h4>改进建议</h4>
          <ul>
            <li v-for="(suggestion, index) in riskAnalysisData.suggestions" :key="index">{{ suggestion }}</li>
          </ul>
        </div>
      </div>
    </el-dialog>

    <!-- 消费者视图对话框 -->
    <el-dialog v-model="showConsumerView" title="消费者溯源视图" width="900px">
      <div class="consumer-view-content">
        <div class="product-story">
          <h3>{{ consumerViewData.productStory.title }}</h3>
          <p class="story-content">{{ consumerViewData.productStory.content }}</p>
          <div class="story-images">
            <div class="story-image" v-for="(img, index) in consumerViewData.productStory.images" :key="index">
              <img :src="img" :alt="`产品图片${index + 1}`" />
            </div>
          </div>
        </div>
        <div class="scan-stats">
          <h4>扫码统计</h4>
          <div class="stats-grid">
            <div class="stat-item">
              <span class="stat-value">{{ consumerViewData.scanStats.total.toLocaleString() }}</span>
              <span class="stat-label">总扫码量</span>
            </div>
            <div class="stat-item">
              <span class="stat-value">{{ consumerViewData.scanStats.today }}</span>
              <span class="stat-label">今日扫码</span>
            </div>
          </div>
          <div class="region-distribution">
            <h5>地域分布</h5>
            <div class="region-list">
              <div class="region-item" v-for="region in consumerViewData.scanStats.regions" :key="region.name">
                <span class="region-name">{{ region.name }}</span>
                <el-progress :percentage="region.percentage" :format="() => `${region.count}次`" />
              </div>
            </div>
          </div>
        </div>
        <div class="consumer-reviews">
          <h4>消费者评价</h4>
          <div class="review-list">
            <div class="review-item" v-for="review in consumerViewData.reviews" :key="review.time">
              <div class="review-header">
                <span class="review-user">{{ review.user }}</span>
                <el-rate v-model="review.rating" disabled />
                <span class="review-time">{{ review.time }}</span>
              </div>
              <p class="review-content">{{ review.content }}</p>
            </div>
          </div>
        </div>
        <div class="consumer-actions">
          <el-button type="primary" @click="shareTraceability">
            <el-icon><Share /></el-icon>分享溯源信息
          </el-button>
          <el-button @click="exportTraceabilityReport">
            <el-icon><Download /></el-icon>下载溯源报告
          </el-button>
        </div>
      </div>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, computed, onMounted, onUnmounted, nextTick } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import * as echarts from 'echarts'
import { 
  Search, Grid, Plus, Download, Upload, Link, Bell, 
  Cpu, ArrowLeft, Document, User, Monitor, Position,
  DocumentCopy, ArrowRight, Camera, ArrowDown, Close,
  Pointer, TrendCharts, Calendar, Delete, Warning,
  InfoFilled, Filter, View, CircleCheck, Timer,
  Refresh, PieChart, MapLocation, ArrowUp, Share
} from '@element-plus/icons-vue'

// ==================== 基础状态 ====================
const searchCode = ref('')
const traceData = ref(null)
const overviewTimeRange = ref('30d')
const selectedProduct = ref('fish1')
const selectedGraphNode = ref(null)
const activeChartTab = ref('type')
const chartFilter = ref({
  type: 'all',
  timeRange: 'all',
  region: 'all',
  product: 'all'
})
const filterDialogVisible = ref(false)

// ==================== 全链条溯源深度展示 ====================
const showProductionChain = ref(false)
const showEnvironmentData = ref(false)
const showInputManagement = ref(false)
const showBlockchainVerify = ref(false)
const showRiskAnalysis = ref(false)
const showConsumerView = ref(false)

const productionChainData = ref({
  stages: [
    { id: 1, name: '育苗期', startDate: '2025-05-10', endDate: '2025-05-25', days: 15, status: 'completed' },
    { id: 2, name: '养殖期', startDate: '2025-05-26', endDate: '2025-07-10', days: 45, status: 'completed' },
    { id: 3, name: '投喂管理', startDate: '2025-05-26', endDate: '2025-07-10', days: 45, status: 'completed' },
    { id: 4, name: '捕捞期', startDate: '2025-07-11', endDate: '2025-07-12', days: 2, status: 'processing' }
  ]
})

const environmentData = ref({
  waterQuality: [
    { date: '2025-05-15', temperature: 26.5, ph: 7.8, oxygen: 6.2, ammonia: 0.02 },
    { date: '2025-05-22', temperature: 27.1, ph: 7.9, oxygen: 6.5, ammonia: 0.015 },
    { date: '2025-05-29', temperature: 27.8, ph: 8.0, oxygen: 6.8, ammonia: 0.01 },
    { date: '2025-06-05', temperature: 28.2, ph: 7.9, oxygen: 6.4, ammonia: 0.018 },
    { date: '2025-06-12', temperature: 28.5, ph: 7.8, oxygen: 6.1, ammonia: 0.022 },
    { date: '2025-06-19', temperature: 29.1, ph: 7.7, oxygen: 5.9, ammonia: 0.025 },
    { date: '2025-06-26', temperature: 29.3, ph: 7.8, oxygen: 6.0, ammonia: 0.02 },
    { date: '2025-07-03', temperature: 29.0, ph: 7.9, oxygen: 6.3, ammonia: 0.016 }
  ],
  weather: [
    { date: '2025-05-15', temp: 28, humidity: 75, wind: 3, weather: '晴' },
    { date: '2025-05-22', temp: 29, humidity: 78, wind: 4, weather: '多云' },
    { date: '2025-05-29', temp: 30, humidity: 80, wind: 3, weather: '晴' },
    { date: '2025-06-05', temp: 31, humidity: 82, wind: 5, weather: '阴' }
  ]
})

const inputManagementData = ref({
  feed: [
    { date: '2025-05-15', type: '优质鱼饲料', brand: '恒兴牌', quantity: '50kg', batch: 'F20250515001' },
    { date: '2025-05-22', type: '优质鱼饲料', brand: '恒兴牌', quantity: '55kg', batch: 'F20250522002' },
    { date: '2025-05-29', type: '优质鱼饲料', brand: '恒兴牌', quantity: '60kg', batch: 'F20250529003' },
    { date: '2025-06-05', type: '优质鱼饲料', brand: '恒兴牌', quantity: '65kg', batch: 'F20250605004' }
  ],
  medicine: [
    { date: '2025-06-01', type: '水质改良剂', brand: '绿水源', quantity: '5L', purpose: '水质调节', batch: 'M20250601001' },
    { date: '2025-06-15', type: '维生素C', brand: '水产康', quantity: '2kg', purpose: '增强免疫力', batch: 'M20250615002' }
  ],
  inspection: [
    { date: '2025-05-20', item: '苗种检疫', result: '合格', agency: '广东省水产检疫中心', report: 'JY20250520001' },
    { date: '2025-06-30', item: '中期检测', result: '合格', agency: '广州市质检所', report: 'ZJ20250630002' },
    { date: '2025-07-10', item: '出栏检测', result: '合格', agency: '广州市质检所', report: 'ZJ20250710003' }
  ]
})

const blockchainVerifyData = ref({
  height: '18,256,432',
  hash: '0x8f4d2c6e9a1b3f5d7h8j0k2l4m6n8p9q1r3s5t7u9v0w2x4y6z8',
  timestamp: '2025-07-10 14:30:45',
  node: '广州共识节点',
  confirmations: 128,
  dataHash: '0x3a7f9e2b4c6d8e0f1a3b5c7d9e1f2a4b6c8d0e2f4a6b8c0d2e4f6a8b0c2d4e',
  merkleRoot: '0x9b8c7d6e5f4a3b2c1d0e9f8a7b6c5d4e3f2a1b0c9d8e7f6a5b4c3d2e1f0a9b',
  previousHash: '0x1a2b3c4d5e6f7a8b9c0d1e2f3a4b5c6d7e8f9a0b1c2d3e4f5a6b7c8d9e0f1a2',
  transactions: [
    { type: '养殖记录上链', hash: '0xabc123...', time: '2025-07-10 14:30:45' },
    { type: '环境数据上链', hash: '0xdef456...', time: '2025-07-10 14:31:12' },
    { type: '检测报告上链', hash: '0xghi789...', time: '2025-07-10 14:31:38' }
  ]
})

const riskAnalysisData = ref({
  riskLevel: 'low',
  riskScore: 85,
  riskFactors: [
    { name: '水质风险', level: 'low', score: 90, trend: 'stable' },
    { name: '病害风险', level: 'low', score: 88, trend: 'down' },
    { name: '饲料风险', level: 'low', score: 92, trend: 'stable' },
    { name: '环境风险', level: 'medium', score: 75, trend: 'up' }
  ],
  warnings: [
    { type: 'info', message: '近期气温升高，建议增加水质监测频率', time: '2025-07-08' },
    { type: 'warning', message: '溶解氧含量接近警戒线，请注意增氧', time: '2025-07-05' }
  ],
  suggestions: [
    '建议每日监测水温，控制在28-30℃范围内',
    '适当增加增氧设备运行时间',
    '定期检测氨氮含量，保持水质稳定',
    '关注天气变化，提前做好防护措施'
  ]
})

const consumerViewData = ref({
  productStory: {
    title: '恒兴南沙基地生态养殖故事',
    content: '我们的生鱼来自南沙万顷沙生态养殖基地，这里水质清澈、环境优美。每一条鱼都经过精心培育，从苗种到成鱼，全程可追溯。我们坚持生态养殖理念，不使用违禁药物，确保每一条鱼都安全健康。',
    images: ['/story1.jpg', '/story2.jpg', '/story3.jpg']
  },
  scanStats: {
    total: 12456,
    today: 89,
    regions: [
      { name: '广东省', count: 5234, percentage: 42 },
      { name: '湖南省', count: 3123, percentage: 25 },
      { name: '湖北省', count: 1890, percentage: 15 },
      { name: '其他', count: 2209, percentage: 18 }
    ]
  },
  reviews: [
    { user: '张**', rating: 5, content: '鱼肉新鲜，溯源信息很详细，吃得放心！', time: '2025-07-08' },
    { user: '李**', rating: 5, content: '扫码可以看到完整的养殖过程，很透明。', time: '2025-07-07' },
    { user: '王**', rating: 4, content: '质量很好，物流也很快，会继续购买。', time: '2025-07-06' }
  ]
})

// ==================== KPI指标数据 ====================
const kpiData = ref([
  {
    key: 'coverage',
    label: '溯源覆盖率',
    value: '95.823%',
    trend: 2.1,
    icon: 'PieChart',
    gradient: 'linear-gradient(135deg, #409EFF 0%, #66b1ff 100%)',
    color: '#409EFF'
  },
  {
    key: 'blockchain',
    label: '区块链存证率',
    value: '100%',
    trend: 0,
    icon: 'Link',
    gradient: 'linear-gradient(135deg, #67C23A 0%, #85ce61 100%)',
    color: '#67C23A'
  },
  {
    key: 'scan',
    label: '扫码量',
    value: '12,456',
    trend: 12.5,
    icon: 'Grid',
    gradient: 'linear-gradient(135deg, #E6A23C 0%, #ebb563 100%)',
    color: '#E6A23C'
  },
  {
    key: 'recall',
    label: '问题召回率',
    value: '0.312%',
    trend: -0.1,
    icon: 'Warning',
    gradient: 'linear-gradient(135deg, #F56C6C 0%, #f78989 100%)',
    color: '#F56C6C'
  }
])

// ==================== 概览统计数据 ====================
const overviewStats = ref([
  { key: 'scan', value: '12,456', label: '今日扫码', trend: 12.5, color: '#409EFF' },
  { key: 'product', value: '86', label: '溯源产品', trend: 5.2, color: '#67C23A' },
  { key: 'batch', value: '128', label: '溯源批次', trend: 8.1, color: '#E6A23C' },
  { key: 'recall', value: '3', label: '问题召回', trend: -25, color: '#F56C6C' }
])

// ==================== 溯源码批次数据 ====================
const selectAllBatches = ref(false)
const selectedBatches = ref([])
const recentBatches = ref([
  {
    id: 1,
    name: '生鱼批次20250715',
    code: 'AQ20250715001',
    count: 1000,
    date: '2025-07-15',
    status: '已使用',
    statusType: 'success',
    linked: true,
    selected: false
  },
  {
    id: 2,
    name: '罗虾批次20250714',
    code: 'AQ20250714002',
    count: 2000,
    date: '2025-07-14',
    status: '使用中',
    statusType: 'primary',
    linked: true,
    selected: false
  },
  {
    id: 3,
    name: '草鱼批次20250713',
    code: 'AQ20250713003',
    count: 1500,
    date: '2025-07-13',
    status: '未使用',
    statusType: 'info',
    linked: false,
    selected: false
  },
  {
    id: 4,
    name: '生鱼批次20250712',
    code: 'AQ20250712004',
    count: 800,
    date: '2025-07-12',
    status: '已召回',
    statusType: 'danger',
    linked: true,
    selected: false
  }
])

// ==================== 全链条溯源图谱数据 ====================
const traceGraphData = {
  fish1: {
    nodes: [
      {
        id: 1,
        title: '苗种繁育',
        type: 'seed',
        icon: 'Position',
        time: '2025-05-10',
        operator: '广东水产良种场',
        status: '已完成',
        statusType: 'success',
        completed: true,
        gradient: 'linear-gradient(135deg, #409EFF 0%, #66b1ff 100%)',
        blockchain: {
          height: '18,256,432',
          hash: '0x8f4d2c6e9a1b3f5d7h8j0k2l4m6n8p9q1r3s5t7u9v0w2x4y6z8',
          time: '2025-05-10 14:30:45',
          node: '广州共识节点'
        },
        keyData: {
          '亲本来源': '国家级良种场',
          '检疫证明': '合格',
          '苗种规格': '5-6cm',
          '投放数量': '5000尾',
          '繁育批次': 'YM20250510001'
        }
      },
      {
        id: 2,
        title: '养殖过程',
        type: 'breeding',
        icon: 'Monitor',
        time: '2025-05-15 至 2025-07-10',
        operator: '恒兴南沙基地',
        status: '已完成',
        statusType: 'success',
        completed: true,
        gradient: 'linear-gradient(135deg, #67C23A 0%, #85ce61 100%)',
        blockchain: {
          height: '18,256,433',
          hash: '0x9e5f3d7g0b2c4e6f8h0i2j4k6l8m0n2o4p6q8r0s2t4u6v8w0x2y4',
          time: '2025-07-10 10:15:30',
          node: '佛山共识节点'
        },
        keyData: {
          '养殖周期': '60天',
          '投喂记录': '每日2次',
          '水质检测': '合格(12次)',
          '病害防治': '2次',
          '用药记录': '恩诺沙星50g/亩'
        }
      },
      {
        id: 3,
        title: '出塘检测',
        type: 'inspect',
        icon: 'CircleCheck',
        time: '2025-07-12',
        operator: '第三方检测中心',
        status: '已完成',
        statusType: 'success',
        completed: true,
        gradient: 'linear-gradient(135deg, #E6A23C 0%, #ebb563 100%)',
        blockchain: {
          height: '18,256,434',
          hash: '0xa76g4e5h1c3d5f7g9i1k3l5m7n9o1p3q5r7s9t1u3v5w7y9z1a3',
          time: '2025-07-12 16:45:15',
          node: '肇庆共识节点'
        },
        keyData: {
          '检测项目': '药残、重金属、微生物',
          '检测结果': '全部合格',
          '检测标准': 'GB 2733-2015',
          '检测报告': 'JC20250712001',
          '检测机构': 'SGS通标标准'
        }
      },
      {
        id: 4,
        title: '生产加工',
        type: 'processing',
        icon: 'Document',
        time: '2025-07-13',
        operator: '恒兴加工厂',
        status: '已完成',
        statusType: 'success',
        completed: true,
        gradient: 'linear-gradient(135deg, #F56C6C 0%, #f78989 100%)',
        blockchain: {
          height: '18,256,435',
          hash: '0xb87h5f6i2d4e6g8h0j2l4m6n8o0p2q4r6s8t0u2v4w6x8y0z2a4',
          time: '2025-07-13 08:20:00',
          node: '东莞共识节点'
        },
        keyData: {
          '加工方式': '活鱼宰杀',
          '加工标准': 'HACCP认证',
          '包装规格': '500g/盒',
          '保质期': '7天',
          '生产批次': 'SC20250713001'
        }
      },
      {
        id: 5,
        title: '冷链运输',
        type: 'transport',
        icon: 'Position',
        time: '2025-07-14',
        operator: '恒兴物流',
        status: '进行中',
        statusType: 'primary',
        completed: false,
        gradient: 'linear-gradient(135deg, #909399 0%, #a6a9ad 100%)',
        blockchain: {
          height: '18,256,436',
          hash: '0xc98i6g7j3e5f7h9i1k3m5n7o9p1q3r5s7t9u1v3w5y7z9a1b3c5',
          time: '2025-07-14 06:00:00',
          node: '深圳共识节点'
        },
        keyData: {
          '运输温度': '0-4°C',
          '运输时间': '4小时',
          '车辆编号': '粤A12345',
          '司机信息': '张三 13800138000',
          'GPS轨迹': '实时追踪中'
        }
      },
      {
        id: 6,
        title: '销售终端',
        type: 'sales',
        icon: 'User',
        time: '2025-07-14',
        operator: '广州某生鲜超市',
        status: '待上架',
        statusType: 'warning',
        completed: false,
        gradient: 'linear-gradient(135deg, #C0C4CC 0%, #dcdfe6 100%)',
        blockchain: null,
        keyData: {
          '销售渠道': '线下商超',
          '预计上架': '2025-07-14 10:00',
          '零售价': '¥35.8/500g',
          '库存数量': '200盒',
          '门店地址': '广州市天河区xxx路'
        }
      }
    ]
  },
  shrimp1: {
    nodes: [
      {
        id: 1,
        title: '虾苗繁育',
        type: 'seed',
        icon: 'Position',
        time: '2025-04-20',
        operator: '南海水产研究所',
        status: '已完成',
        statusType: 'success',
        completed: true,
        gradient: 'linear-gradient(135deg, #409EFF 0%, #66b1ff 100%)',
        blockchain: {
          height: '18,256,500',
          hash: '0x1a2b3c4d5e6f7g8h9i0j1k2l3m4n5o6p7q8r9s0t1u2v3w4x5y6z7a8b9',
          time: '2025-04-20 09:15:30',
          node: '佛山共识节点'
        },
        keyData: {
          '亲本来源': '南美白对虾F2代',
          '检疫证明': '合格',
          '苗种规格': '0.8-1.0cm',
          '投放数量': '80000尾',
          '繁育批次': 'XM20250420001'
        }
      },
      {
        id: 2,
        title: '高位池养殖',
        type: 'breeding',
        icon: 'Monitor',
        time: '2025-04-25 至 2025-07-05',
        operator: '佛山顺德基地',
        status: '已完成',
        statusType: 'success',
        completed: true,
        gradient: 'linear-gradient(135deg, #67C23A 0%, #85ce61 100%)',
        blockchain: {
          height: '18,256,501',
          hash: '0x2c3d4e5f6g7h8i9j0k1l2m3n4o5p6q7r8s9t0u1v2w3x4y5z6a7b8c9',
          time: '2025-07-05 14:20:45',
          node: '顺德共识节点'
        },
        keyData: {
          '养殖周期': '70天',
          '投喂记录': '每日3次',
          '水质检测': '合格(15次)',
          '病害防治': '3次',
          '用药记录': '无药残'
        }
      },
      {
        id: 3,
        title: '捕捞检测',
        type: 'inspect',
        icon: 'CircleCheck',
        time: '2025-07-06',
        operator: '顺德区检测中心',
        status: '已完成',
        statusType: 'success',
        completed: true,
        gradient: 'linear-gradient(135deg, #E6A23C 0%, #ebb563 100%)',
        blockchain: {
          height: '18,256,502',
          hash: '0x3d4e5f6g7h8i9j0k1l2m3n4o5p6q7r8s9t0u1v2w3x4y5z6a7b8c9d0',
          time: '2025-07-06 11:30:20',
          node: '中山共识节点'
        },
        keyData: {
          '检测项目': '药残、重金属、微生物',
          '检测结果': '全部合格',
          '检测标准': 'GB 2733-2015',
          '检测报告': 'JC20250706001',
          '检测机构': '顺德区检测中心'
        }
      },
      {
        id: 4,
        title: '分拣包装',
        type: 'processing',
        icon: 'Document',
        time: '2025-07-07',
        operator: '顺德加工中心',
        status: '已完成',
        statusType: 'success',
        completed: true,
        gradient: 'linear-gradient(135deg, #F56C6C 0%, #f78989 100%)',
        blockchain: {
          height: '18,256,503',
          hash: '0x4e5f6g7h8i9j0k1l2m3n4o5p6q7r8s9t0u1v2w3x4y5z6a7b8c9d0e1',
          time: '2025-07-07 07:45:00',
          node: '江门共识节点'
        },
        keyData: {
          '加工方式': '活虾分拣',
          '加工标准': 'HACCP认证',
          '包装规格': '250g/盒',
          '保质期': '5天',
          '生产批次': 'SC20250707001'
        }
      },
      {
        id: 5,
        title: '冷链配送',
        type: 'transport',
        icon: 'Position',
        time: '2025-07-08',
        operator: '顺丰冷链',
        status: '进行中',
        statusType: 'primary',
        completed: false,
        gradient: 'linear-gradient(135deg, #909399 0%, #a6a9ad 100%)',
        blockchain: {
          height: '18,256,504',
          hash: '0x5f6g7h8i9j0k1l2m3n4o5p6q7r8s9t0u1v2w3x4y5z6a7b8c9d0e1f2',
          time: '2025-07-08 05:30:00',
          node: '广州共识节点'
        },
        keyData: {
          '运输温度': '2-6°C',
          '运输时间': '3小时',
          '车辆编号': '粤X98765',
          '司机信息': '李四 13900139000',
          'GPS轨迹': '实时追踪中'
        }
      },
      {
        id: 6,
        title: '餐饮终端',
        type: 'sales',
        icon: 'User',
        time: '2025-07-08',
        operator: '深圳某连锁餐厅',
        status: '待上架',
        statusType: 'warning',
        completed: false,
        gradient: 'linear-gradient(135deg, #C0C4CC 0%, #dcdfe6 100%)',
        blockchain: null,
        keyData: {
          '销售渠道': '餐饮连锁',
          '预计上架': '2025-07-08 09:00',
          '零售价': '¥68/500g',
          '库存数量': '150盒',
          '门店地址': '深圳市南山区xxx路'
        }
      }
    ]
  },
  grass1: {
    nodes: [
      {
        id: 1,
        title: '鱼苗繁育',
        type: 'seed',
        icon: 'Position',
        time: '2025-04-15',
        operator: '肇庆水产良种场',
        status: '已完成',
        statusType: 'success',
        completed: true,
        gradient: 'linear-gradient(135deg, #409EFF 0%, #66b1ff 100%)',
        blockchain: {
          height: '18,256,600',
          hash: '0x6g7h8i9j0k1l2m3n4o5p6q7r8s9t0u1v2w3x4y5z6a7b8c9d0e1f2g3',
          time: '2025-04-15 10:00:00',
          node: '肇庆共识节点'
        },
        keyData: {
          '亲本来源': '草鱼良种场',
          '检疫证明': '合格',
          '苗种规格': '8-10cm',
          '投放数量': '3000尾',
          '繁育批次': 'YM20250415001'
        }
      },
      {
        id: 2,
        title: '池塘养殖',
        type: 'breeding',
        icon: 'Monitor',
        time: '2025-04-20 至 2025-07-08',
        operator: '肇庆端州基地',
        status: '已完成',
        statusType: 'success',
        completed: true,
        gradient: 'linear-gradient(135deg, #67C23A 0%, #85ce61 100%)',
        blockchain: {
          height: '18,256,601',
          hash: '0x7h8i9j0k1l2m3n4o5p6q7r8s9t0u1v2w3x4y5z6a7b8c9d0e1f2g3h4',
          time: '2025-07-08 15:45:30',
          node: '端州共识节点'
        },
        keyData: {
          '养殖周期': '80天',
          '投喂记录': '每日2次',
          '水质检测': '合格(18次)',
          '病害防治': '4次',
          '用药记录': '无药残'
        }
      },
      {
        id: 3,
        title: '出塘检测',
        type: 'inspect',
        icon: 'CircleCheck',
        time: '2025-07-09',
        operator: '肇庆市检测中心',
        status: '已完成',
        statusType: 'success',
        completed: true,
        gradient: 'linear-gradient(135deg, #E6A23C 0%, #ebb563 100%)',
        blockchain: {
          height: '18,256,602',
          hash: '0x8i9j0k1l2m3n4o5p6q7r8s9t0u1v2w3x4y5z6a7b8c9d0e1f2g3h4i5',
          time: '2025-07-09 13:20:15',
          node: '云浮共识节点'
        },
        keyData: {
          '检测项目': '药残、重金属、微生物',
          '检测结果': '全部合格',
          '检测标准': 'GB 2733-2015',
          '检测报告': 'JC20250709001',
          '检测机构': '肇庆市检测中心'
        }
      },
      {
        id: 4,
        title: '加工处理',
        type: 'processing',
        icon: 'Document',
        time: '2025-07-10',
        operator: '端州加工厂',
        status: '已完成',
        statusType: 'success',
        completed: true,
        gradient: 'linear-gradient(135deg, #F56C6C 0%, #f78989 100%)',
        blockchain: {
          height: '18,256,603',
          hash: '0x9j0k1l2m3n4o5p6q7r8s9t0u1v2w3x4y5z6a7b8c9d0e1f2g3h4i5j6',
          time: '2025-07-10 08:10:00',
          node: '清远共识节点'
        },
        keyData: {
          '加工方式': '活鱼宰杀',
          '加工标准': 'HACCP认证',
          '包装规格': '750g/盒',
          '保质期': '7天',
          '生产批次': 'SC20250710001'
        }
      },
      {
        id: 5,
        title: '冷链运输',
        type: 'transport',
        icon: 'Position',
        time: '2025-07-11',
        operator: '德邦冷链',
        status: '进行中',
        statusType: 'primary',
        completed: false,
        gradient: 'linear-gradient(135deg, #909399 0%, #a6a9ad 100%)',
        blockchain: {
          height: '18,256,604',
          hash: '0x0k1l2m3n4o5p6q7r8s9t0u1v2w3x4y5z6a7b8c9d0e1f2g3h4i5j6k7',
          time: '2025-07-11 06:00:00',
          node: '肇庆共识节点'
        },
        keyData: {
          '运输温度': '0-4°C',
          '运输时间': '5小时',
          '车辆编号': '粤H54321',
          '司机信息': '王五 13700137000',
          'GPS轨迹': '实时追踪中'
        }
      },
      {
        id: 6,
        title: '商超终端',
        type: 'sales',
        icon: 'User',
        time: '2025-07-11',
        operator: '佛山某大型商超',
        status: '待上架',
        statusType: 'warning',
        completed: false,
        gradient: 'linear-gradient(135deg, #C0C4CC 0%, #dcdfe6 100%)',
        blockchain: null,
        keyData: {
          '销售渠道': '大型商超',
          '预计上架': '2025-07-11 10:00',
          '零售价': '¥28/750g',
          '库存数量': '180盒',
          '门店地址': '佛山市禅城区xxx路'
        }
      }
    ]
  }
}

const traceGraph = computed(() => traceGraphData[selectedProduct.value] || traceGraphData.fish1)

// ==================== 问题召回数据 ====================
const recallList = ref([
  {
    id: 1,
    product: '生鱼',
    batch: 'AQ20250620001',
    time: '2025-07-15',
    status: '召回中',
    statusType: 'warning',
    reason: '药残检测轻微超标(恩诺沙星)',
    progress: 65,
    handler: '张明',
    affectedCount: 500,
    step: 3,
    traceNodes: [
      { name: '苗种', status: 'completed' },
      { name: '养殖', status: 'completed' },
      { name: '检测', status: 'completed' },
      { name: '加工', status: 'processing' },
      { name: '运输', status: 'pending' },
      { name: '销售', status: 'pending' }
    ]
  },
  {
    id: 2,
    product: '罗虾',
    batch: 'AQ20250615002',
    time: '2025-07-10',
    status: '处理中',
    statusType: 'primary',
    reason: '包装标识生产日期错误',
    progress: 45,
    handler: '李华',
    affectedCount: 300,
    step: 2,
    traceNodes: [
      { name: '苗种', status: 'completed' },
      { name: '养殖', status: 'completed' },
      { name: '检测', status: 'completed' },
      { name: '加工', status: 'processing' },
      { name: '运输', status: 'pending' },
      { name: '销售', status: 'pending' }
    ]
  },
  {
    id: 3,
    product: '草鱼',
    batch: 'AQ20250610003',
    time: '2025-07-05',
    status: '已完成',
    statusType: 'success',
    reason: '重金属镉超标',
    progress: 100,
    handler: '王强',
    affectedCount: 200,
    step: 5,
    traceNodes: [
      { name: '苗种', status: 'completed' },
      { name: '养殖', status: 'completed' },
      { name: '检测', status: 'completed' },
      { name: '加工', status: 'completed' },
      { name: '运输', status: 'completed' },
      { name: '销售', status: 'completed' }
    ]
  }
])

// ==================== 溯源查询结果数据 ====================
const traceSteps = ref([
  {
    time: '2025-07-15 08:00',
    title: '出塘检测',
    type: 'success',
    blockchain: true,
    details: { 
      '检测项目': '药残、重金属、微生物', 
      '检测结果': '全部合格', 
      '检测标准': 'GB 2733-2015',
      '检测机构': 'SGS通标标准'
    }
  },
  {
    time: '2025-07-10 14:00',
    title: '停药期管理',
    type: 'primary',
    blockchain: true,
    details: { 
      '停药时间': '2025-06-25', 
      '停药天数': '15天', 
      '合规状态': '符合标准',
      '监管记录': '已确认'
    }
  },
  {
    time: '2025-06-20 09:00',
    title: '病害防治',
    type: 'warning',
    blockchain: true,
    details: { 
      '诊断结果': '细菌性肠炎', 
      '用药名称': '恩诺沙星', 
      '用药量': '50g/亩',
      '休药期': '15天'
    }
  },
  {
    time: '2025-05-15 10:00',
    title: '苗种投放',
    type: 'primary',
    blockchain: true,
    details: { 
      '苗种来源': '广东水产良种场', 
      '投放数量': '5000尾', 
      '苗种规格': '5-6cm',
      '检疫证明': '合格'
    }
  },
  {
    time: '2025-05-10 14:00',
    title: '塘口准备',
    type: 'info',
    blockchain: true,
    details: { 
      '清塘消毒': '生石灰100kg/亩', 
      '水质检测': '合格', 
      '设备检查': '正常',
      '塘口编号': '1号塘'
    }
  }
])

const blockchain = ref({
  height: '18,256,432',
  hash: '0x8f4d2c6e9a1b3f5d7h8j0k2l4m6n8p9q1r3s5t7u9v0w2x4y6z8',
  time: '2025-07-15 10:30:45',
  node: '广州共识节点'
})

// ==================== 对话框状态 ====================
const kpiDetailDialogVisible = ref(false)
const currentKpiDetail = ref(null)
const batchGenerateDialogVisible = ref(false)
const recallDialogVisible = ref(false)
const recallDetailDialogVisible = ref(false)
const currentRecall = ref(null)

const batchGenerateForm = ref({
  productType: 'fish',
  count: 1000,
  breedingRecord: 'pond1',
  grade: 'A'
})

const recallForm = ref({
  product: 'fish',
  batch: 'batch1',
  reason: 'residue',
  affectedCount: 500,
  plan: ''
})

// ==================== 图表引用 ====================
const scanTrendChartRef = ref(null)
const typeDistributionChartRef = ref(null)
const regionHeatmapChartRef = ref(null)
const kpiDetailChartRef = ref(null)

let scanTrendChart = null
let typeDistributionChart = null
let regionHeatmapChart = null
let kpiDetailChart = null

// ==================== 方法函数 ====================
const search = () => {
  if (!searchCode.value) {
    ElMessage.warning('请输入溯源码')
    return
  }
  
  traceData.value = {
    code: searchCode.value,
    productName: '生鱼（黑鱼）',
    base: '恒兴南沙基地',
    pond: '1号塘',
    cycle: '60天',
    inspectStatus: '检验合格',
    status: 'verified',
    statusType: 'success',
    statusText: '已验证',
    details: {
      '养殖基地': '恒兴南沙基地',
      '养殖塘口': '1号塘',
      '养殖周期': '60天',
      '出塘重量': '1.2kg/尾',
      '检验状态': '合格',
      '产品等级': '特级'
    }
  }
  
  ElMessage.success('溯源验证成功')
}

const backToOverview = () => {
  traceData.value = null
  searchCode.value = ''
}

const scanCode = () => {
  ElMessage.info('请使用扫码设备扫描溯源码')
}

const handleBatchCommand = (command) => {
  const actions = {
    generate: () => batchGenerateDialogVisible.value = true,
    batchGenerate: () => batchGenerateDialogVisible.value = true,
    export: () => ElMessage.success('批量导出功能已触发'),
    import: () => ElMessage.info('请选择要导入的批次文件'),
    link: () => ElMessage.info('请选择要关联的养殖记录')
  }
  actions[command]?.()
}

const toggleSelectAllBatches = (val) => {
  recentBatches.value.forEach(batch => batch.selected = val)
  updateSelectedBatches()
}

const selectBatch = (batch) => {
  batch.selected = !batch.selected
  updateSelectedBatches()
}

const updateBatchSelection = (batch) => {
  updateSelectedBatches()
}

const updateSelectedBatches = () => {
  selectedBatches.value = recentBatches.value.filter(b => b.selected)
  selectAllBatches.value = recentBatches.value.length > 0 && recentBatches.value.every(b => b.selected)
}

const handleBatchAction = (command) => {
  if (selectedBatches.value.length === 0) {
    ElMessage.warning('请先选择批次')
    return
  }
  
  const actions = {
    export: () => ElMessage.success(`已导出${selectedBatches.value.length}个批次`),
    link: () => ElMessage.success('已关联养殖记录'),
    delete: () => {
      ElMessageBox.confirm('确定删除选中的批次吗？', '提示', { type: 'warning' })
        .then(() => {
          recentBatches.value = recentBatches.value.filter(b => !b.selected)
          selectedBatches.value = []
          selectAllBatches.value = false
          ElMessage.success('删除成功')
        })
    }
  }
  actions[command]?.()
}

const selectGraphNode = (node) => {
  selectedGraphNode.value = node
}

const copyHash = (hash) => {
  navigator.clipboard.writeText(hash)
    .then(() => ElMessage.success('哈希值已复制'))
    .catch(() => ElMessage.error('复制失败'))
}

const refreshGraph = () => {
  updateDataWithLatestTime()
  selectedGraphNode.value = null
  ElMessage.success('图谱已刷新，数据已同步至最新')
}

const viewRecallDetail = (recall) => {
  currentRecall.value = recall
  recallDetailDialogVisible.value = true
}

const getRecallProgressColor = (status) => {
  const colors = {
    '召回中': '#E6A23C',
    '处理中': '#409EFF',
    '已完成': '#67C23A'
  }
  return colors[status] || '#909399'
}

const switchChartTab = (tab) => {
  activeChartTab.value = tab
  setTimeout(() => {
    if (tab === 'type') {
      nextTick(() => {
        if (!typeDistributionChart && typeDistributionChartRef.value) {
          initTypeDistributionChart()
        } else if (typeDistributionChart) {
          typeDistributionChart.resize()
        }
      })
    } else if (tab === 'region') {
      nextTick(() => {
        if (!regionHeatmapChart && regionHeatmapChartRef.value) {
          initRegionHeatmapChart()
        } else if (regionHeatmapChart) {
          regionHeatmapChart.resize()
        }
      })
    }
  }, 50)
}

const handleChartFilter = (command) => {
  filterDialogVisible.value = true
}

const applyFilter = () => {
  ElMessage.success('筛选已应用')
  updateChartsWithFilter()
  filterDialogVisible.value = false
}

const resetFilter = () => {
  chartFilter.value = {
    type: 'all',
    timeRange: 'all',
    region: 'all',
    product: 'all'
  }
  ElMessage.info('筛选已重置')
  updateChartsWithFilter()
  filterDialogVisible.value = false
}

const updateChartsWithFilter = () => {
  if (activeChartTab.value === 'type') {
    initTypeDistributionChart()
  } else if (activeChartTab.value === 'region') {
    initRegionHeatmapChart()
  }
}

const drillDownKpi = (key) => {
  const kpi = kpiData.value.find(k => k.k === key)
  if (!kpi) return

  const detailData = {
    coverage: {
      title: '溯源覆盖率详情',
      value: kpi.value,
      trend: kpi.trend,
      color: kpi.color,
      stats: [
        { label: '已覆盖基地', value: '86个', progress: 95, color: '#409EFF' },
        { label: '已覆盖产品', value: '128种', progress: 92, color: '#67C23A' },
        { label: '待覆盖基地', value: '4个', progress: 5, color: '#E6A23C' },
        { label: '本月新增', value: '12个', progress: 15, color: '#409EFF' }
      ]
    },
    blockchain: {
      title: '区块链存证率详情',
      value: kpi.value,
      trend: kpi.trend,
      color: kpi.color,
      stats: [
        { label: '已存证数据', value: '156,432条', progress: 100, color: '#67C23A' },
        { label: '今日上链', value: '1,234条', progress: 85, color: '#409EFF' },
        { label: '存证节点', value: '8个', progress: 100, color: '#67C23A' },
        { label: '平均确认时间', value: '3.2秒', progress: 95, color: '#409EFF' }
      ]
    },
    scan: {
      title: '扫码量详情',
      value: kpi.value,
      trend: kpi.trend,
      color: kpi.color,
      stats: [
        { label: '今日扫码', value: '1,234次', progress: 78, color: '#E6A23C' },
        { label: '本周扫码', value: '8,567次', progress: 85, color: '#409EFF' },
        { label: '消费者数', value: '5,234人', progress: 72, color: '#67C23A' },
        { label: '平均停留', value: '45秒', progress: 80, color: '#409EFF' }
      ]
    },
    recall: {
      title: '问题召回率详情',
      value: kpi.value,
      trend: kpi.trend,
      color: kpi.color,
      stats: [
        { label: '本月召回', value: '3起', progress: 3.234, color: '#F56C6C' },
        { label: '处理完成', value: '1起', progress: 33.333, color: '#67C23A' },
        { label: '处理中', value: '2起', progress: 66.667, color: '#E6A23C' },
        { label: '召回成功率', value: '100.000%', progress: 100, color: '#67C23A' }
      ]
    }
  }

  currentKpiDetail.value = detailData[key]
  kpiDetailDialogVisible.value = true
  
  setTimeout(() => {
    initKpiDetailChart(key)
  }, 100)
}

const openBatchGenerateDialog = () => {
  batchGenerateDialogVisible.value = true
}

const submitBatchGenerate = () => {
  ElMessage.success(`成功生成${batchGenerateForm.value.count}个溯源码`)
  batchGenerateDialogVisible.value = false
}

const openRecallDialog = () => {
  recallDialogVisible.value = true
}

const submitRecall = () => {
  ElMessage.success('召回任务已发起')
  recallDialogVisible.value = false
}

const exportTraceReport = () => {
  ElMessage.success('溯源报告已导出')
}

// ==================== 图表初始化 ====================
const initScanTrendChart = () => {
  if (!scanTrendChartRef.value) return
  scanTrendChart = echarts.init(scanTrendChartRef.value)
  
  scanTrendChart.setOption({
    tooltip: {
      trigger: 'axis',
      backgroundColor: 'rgba(13, 35, 57, 0.95)',
      borderColor: 'rgba(64, 158, 255, 0.3)',
      textStyle: { color: '#fff', fontSize: 11 }
    },
    grid: {
      left: '2%',
      right: '2%',
      bottom: '2%',
      top: '10%',
      containLabel: true
    },
    xAxis: {
      type: 'category',
      data: ['7/9', '7/10', '7/11', '7/12', '7/13', '7/14', '7/15'],
      axisLine: { lineStyle: { color: 'rgba(64, 158, 255, 0.2)' } },
      axisLabel: { color: '#909399', fontSize: 10 }
    },
    yAxis: {
      type: 'value',
      axisLine: { show: false },
      splitLine: { lineStyle: { color: 'rgba(64, 158, 255, 0.1)' } },
      axisLabel: { color: '#909399', fontSize: 10 }
    },
    series: [{
      name: '扫码量',
      type: 'line',
      smooth: true,
      data: [820, 932, 901, 934, 1290, 1330, 1320],
      lineStyle: { color: '#409EFF', width: 2 },
      areaStyle: {
        color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
          { offset: 0, color: 'rgba(64, 158, 255, 0.3)' },
          { offset: 1, color: 'rgba(64, 158, 255, 0.02)' }
        ])
      },
      symbol: 'none'
    }]
  })
}

const initTypeDistributionChart = () => {
  if (!typeDistributionChartRef.value) return
  typeDistributionChart = echarts.init(typeDistributionChartRef.value)
  
  let chartData = [
    { value: 35, name: '苗种溯源', itemStyle: { color: '#409EFF' } },
    { value: 45, name: '养殖溯源', itemStyle: { color: '#67C23A' } },
    { value: 15, name: '加工溯源', itemStyle: { color: '#E6A23C' } },
    { value: 5, name: '销售溯源', itemStyle: { color: '#F56C6C' } }
  ]
  
  if (chartFilter.value.timeRange === 'week') {
    chartData = [
      { value: 8, name: '苗种溯源', itemStyle: { color: '#409EFF' } },
      { value: 12, name: '养殖溯源', itemStyle: { color: '#67C23A' } },
      { value: 5, name: '加工溯源', itemStyle: { color: '#E6A23C' } },
      { value: 2, name: '销售溯源', itemStyle: { color: '#F56C6C' } }
    ]
  } else if (chartFilter.value.timeRange === 'month') {
    chartData = [
      { value: 25, name: '苗种溯源', itemStyle: { color: '#409EFF' } },
      { value: 38, name: '养殖溯源', itemStyle: { color: '#67C23A' } },
      { value: 12, name: '加工溯源', itemStyle: { color: '#E6A23C' } },
      { value: 4, name: '销售溯源', itemStyle: { color: '#F56C6C' } }
    ]
  }
  
  if (chartFilter.value.region === 'guangzhou') {
    chartData = [
      { value: 15, name: '苗种溯源', itemStyle: { color: '#409EFF' } },
      { value: 20, name: '养殖溯源', itemStyle: { color: '#67C23A' } },
      { value: 8, name: '加工溯源', itemStyle: { color: '#E6A23C' } },
      { value: 3, name: '销售溯源', itemStyle: { color: '#F56C6C' } }
    ]
  } else if (chartFilter.value.region === 'foshan') {
    chartData = [
      { value: 12, name: '苗种溯源', itemStyle: { color: '#409EFF' } },
      { value: 18, name: '养殖溯源', itemStyle: { color: '#67C23A' } },
      { value: 5, name: '加工溯源', itemStyle: { color: '#E6A23C' } },
      { value: 2, name: '销售溯源', itemStyle: { color: '#F56C6C' } }
    ]
  }
  
  if (chartFilter.value.product === 'fish') {
    chartData = [
      { value: 20, name: '苗种溯源', itemStyle: { color: '#409EFF' } },
      { value: 28, name: '养殖溯源', itemStyle: { color: '#67C23A' } },
      { value: 10, name: '加工溯源', itemStyle: { color: '#E6A23C' } },
      { value: 3, name: '销售溯源', itemStyle: { color: '#F56C6C' } }
    ]
  } else if (chartFilter.value.product === 'shrimp') {
    chartData = [
      { value: 10, name: '苗种溯源', itemStyle: { color: '#409EFF' } },
      { value: 12, name: '养殖溯源', itemStyle: { color: '#67C23A' } },
      { value: 4, name: '加工溯源', itemStyle: { color: '#E6A23C' } },
      { value: 1, name: '销售溯源', itemStyle: { color: '#F56C6C' } }
    ]
  }
  
  typeDistributionChart.setOption({
    tooltip: {
      trigger: 'item',
      backgroundColor: 'rgba(13, 35, 57, 0.95)',
      borderColor: 'rgba(64, 158, 255, 0.3)',
      textStyle: { color: '#fff', fontSize: 11 }
    },
    legend: {
      orient: 'vertical',
      right: '5%',
      top: 'center',
      textStyle: { color: '#c0c4cc', fontSize: 10 },
      itemWidth: 10,
      itemHeight: 10
    },
    series: [{
      name: '溯源类型',
      type: 'pie',
      radius: ['40%', '70%'],
      center: ['35%', '50%'],
      avoidLabelOverlap: false,
      itemStyle: {
        borderRadius: 4,
        borderColor: '#0a1929',
        borderWidth: 2
      },
      label: { show: false },
      labelLine: { show: false },
      data: chartData
    }]
  })
}

const initRegionHeatmapChart = () => {
  if (!regionHeatmapChartRef.value) return
  regionHeatmapChart = echarts.init(regionHeatmapChartRef.value)
  
  const data = []
  const regions = ['广州', '佛山', '肇庆', '东莞', '深圳']
  const districts = ['南沙区', '顺德区', '端州区', '塘厦镇', '宝安区']
  
  let baseMultiplier = 1
  if (chartFilter.value.timeRange === 'week') {
    baseMultiplier = 0.6
  } else if (chartFilter.value.timeRange === 'month') {
    baseMultiplier = 0.8
  }
  
  let regionIndex = 0
  if (chartFilter.value.region === 'guangzhou') {
    regionIndex = 0
  } else if (chartFilter.value.region === 'foshan') {
    regionIndex = 1
  } else if (chartFilter.value.region === 'zhaoqing') {
    regionIndex = 2
  } else if (chartFilter.value.region === 'dongguan') {
    regionIndex = 3
  } else if (chartFilter.value.region === 'shenzhen') {
    regionIndex = 4
  }
  
  let productMultiplier = 1
  if (chartFilter.value.product === 'fish') {
    productMultiplier = 1.2
  } else if (chartFilter.value.product === 'shrimp') {
    productMultiplier = 0.8
  } else if (chartFilter.value.product === 'grass') {
    productMultiplier = 0.9
  }
  
  for (let i = 0; i < 5; i++) {
    for (let j = 0; j < 5; j++) {
      let value = Math.floor(Math.random() * 100 * baseMultiplier * productMultiplier)
      
      if (chartFilter.value.region !== 'all') {
        if (i === regionIndex) {
          value = Math.floor(Math.random() * 100 * productMultiplier)
        } else {
          value = Math.floor(Math.random() * 20 * productMultiplier)
        }
      }
      
      data.push([i, j, value])
    }
  }
  
  regionHeatmapChart.setOption({
    tooltip: {
      position: 'top',
      backgroundColor: 'rgba(13, 35, 57, 0.95)',
      borderColor: 'rgba(64, 158, 255, 0.3)',
      textStyle: { color: '#fff', fontSize: 11 }
    },
    grid: {
      left: '10%',
      right: '5%',
      top: '10%',
      bottom: '25%',
      containLabel: true
    },
    xAxis: {
      type: 'category',
      data: regions,
      axisLine: { lineStyle: { color: 'rgba(64, 158, 255, 0.2)' } },
      axisLabel: { color: '#909399', fontSize: 9 },
      axisTick: { show: false }
    },
    yAxis: {
      type: 'category',
      data: districts,
      axisLine: { lineStyle: { color: 'rgba(64, 158, 255, 0.2)' } },
      axisLabel: { color: '#909399', fontSize: 9 },
      axisTick: { show: false }
    },
    visualMap: {
      min: 0,
      max: 100,
      calculable: false,
      orient: 'horizontal',
      left: 'center',
      bottom: '5%',
      itemWidth: 8,
      itemHeight: 50,
      textStyle: { color: '#909399', fontSize: 9 },
      inRange: {
        color: ['#0d2339', '#409EFF', '#67C23A']
      }
    },
    series: [{
      name: '溯源覆盖率',
      type: 'heatmap',
      data: data,
      label: { show: false },
      itemStyle: {
        borderColor: '#0a1929',
        borderWidth: 1
      },
      emphasis: {
        itemStyle: {
          shadowBlur: 10,
          shadowColor: 'rgba(0, 0, 0, 0.5)'
        }
      }
    }]
  })
}

const initKpiDetailChart = (key) => {
  if (!kpiDetailChartRef.value) return
  
  if (kpiDetailChart) {
    kpiDetailChart.dispose()
  }
  
  kpiDetailChart = echarts.init(kpiDetailChartRef.value)
  
  const option = {
    tooltip: {
      trigger: 'axis',
      backgroundColor: 'rgba(13, 35, 57, 0.95)',
      borderColor: 'rgba(64, 158, 255, 0.3)',
      textStyle: { color: '#fff' }
    },
    grid: {
      left: '3%',
      right: '4%',
      bottom: '3%',
      top: '10%',
      containLabel: true
    },
    xAxis: {
      type: 'category',
      data: ['1月', '2月', '3月', '4月', '5月', '6月', '7月'],
      axisLine: { lineStyle: { color: 'rgba(64, 158, 255, 0.2)' } },
      axisLabel: { color: '#909399' }
    },
    yAxis: {
      type: 'value',
      axisLine: { show: false },
      splitLine: { lineStyle: { color: 'rgba(64, 158, 255, 0.1)' } },
      axisLabel: { color: '#909399' }
    },
    series: [{
      data: [820, 932, 901, 934, 1290, 1330, 1320],
      type: 'line',
      smooth: true,
      lineStyle: { width: 3 },
      areaStyle: {
        opacity: 0.3
      }
    }]
  }
  
  const colors = {
    coverage: '#409EFF',
    blockchain: '#67C23A',
    scan: '#E6A23C',
    recall: '#F56C6C'
  }
  
  option.series[0].lineStyle.color = colors[key]
  option.series[0].areaStyle.color = new echarts.graphic.LinearGradient(0, 0, 0, 1, [
    { offset: 0, color: colors[key] + '80' },
    { offset: 1, color: colors[key] + '10' }
  ])
  
  kpiDetailChart.setOption(option)
}

// ==================== 生命周期钩子 ====================
let dataUpdateTimer = null

const updateDataWithLatestTime = () => {
  const now = new Date()
  const today = now.toISOString().split('T')[0]
  const timeStr = now.toTimeString().split(' ')[0]
  
  kpiData.value = [
    {
      key: 'coverage',
      label: '溯源覆盖率',
      value: (95 + Math.random() * 2).toFixed(3) + '%',
      trend: 2.1 + Math.random(),
      icon: 'PieChart',
      gradient: 'linear-gradient(135deg, #409EFF 0%, #66b1ff 100%)',
      color: '#409EFF'
    },
    {
      key: 'blockchain',
      label: '区块链存证率',
      value: '100%',
      trend: 0,
      icon: 'Link',
      gradient: 'linear-gradient(135deg, #67C23A 0%, #85ce61 100%)',
      color: '#67C23A'
    },
    {
      key: 'scan',
      label: '扫码量',
      value: Math.floor(12000 + Math.random() * 1000).toLocaleString(),
      trend: 12.5 + Math.random() * 5,
      icon: 'Grid',
      gradient: 'linear-gradient(135deg, #E6A23C 0%, #ebb563 100%)',
      color: '#E6A23C'
    },
    {
      key: 'recall',
      label: '问题召回率',
      value: (0.2 + Math.random() * 0.2).toFixed(3) + '%',
      trend: -0.1 - Math.random(),
      icon: 'Warning',
      gradient: 'linear-gradient(135deg, #F56C6C 0%, #f78989 100%)',
      color: '#F56C6C'
    }
  ]
  
  overviewStats.value = [
    { key: 'scan', value: Math.floor(12000 + Math.random() * 1000).toLocaleString(), label: '今日扫码', trend: 12.5 + Math.random() * 5, color: '#409EFF' },
    { key: 'product', value: Math.floor(80 + Math.random() * 10), label: '溯源产品', trend: 5.2 + Math.random() * 3, color: '#67C23A' },
    { key: 'batch', value: Math.floor(120 + Math.random() * 20), label: '溯源批次', trend: 8.1 + Math.random() * 4, color: '#E6A23C' },
    { key: 'recall', value: Math.floor(2 + Math.random() * 2), label: '问题召回', trend: -25 - Math.random() * 10, color: '#F56C6C' }
  ]
}

onMounted(() => {
  updateDataWithLatestTime()
  
  dataUpdateTimer = setInterval(() => {
    updateDataWithLatestTime()
  }, 30000)
  
  setTimeout(() => {
    initScanTrendChart()
    initTypeDistributionChart()
    initRegionHeatmapChart()
    
    setTimeout(() => {
      typeDistributionChart?.resize()
      regionHeatmapChart?.resize()
    }, 200)
  }, 100)
  
  window.addEventListener('resize', handleResize)
})

onUnmounted(() => {
  if (dataUpdateTimer) {
    clearInterval(dataUpdateTimer)
  }
  window.removeEventListener('resize', handleResize)
  if (scanTrendChart) scanTrendChart.dispose()
  if (typeDistributionChart) typeDistributionChart.dispose()
  if (regionHeatmapChart) regionHeatmapChart.dispose()
  if (kpiDetailChart) kpiDetailChart.dispose()
  if (environmentChart) environmentChart.dispose()
})

const handleResize = () => {
  scanTrendChart?.resize()
  typeDistributionChart?.resize()
  regionHeatmapChart?.resize()
  kpiDetailChart?.resize()
  environmentChart?.resize()
}

// ==================== 全链条溯源深度展示方法 ====================
const openProductionChain = () => {
  showProductionChain.value = true
}

const openEnvironmentData = () => {
  showEnvironmentData.value = true
  setTimeout(() => {
    initEnvironmentChart()
  }, 100)
}

const openInputManagement = () => {
  showInputManagement.value = true
}

const openBlockchainVerify = () => {
  showBlockchainVerify.value = true
}

const openRiskAnalysis = () => {
  showRiskAnalysis.value = true
}

const openConsumerView = () => {
  showConsumerView.value = true
}

const verifyBlockchainData = () => {
  ElMessage.info('正在验证区块链数据完整性...')
  setTimeout(() => {
    ElMessage.success('区块链数据验证通过，数据完整可信')
  }, 2000)
}

const viewBlockchainExplorer = () => {
  window.open(`https://explorer.blockchain.com/tx/${blockchainVerifyData.value.hash}`, '_blank')
}

let environmentChart = null
const environmentChartRef = ref(null)

const initEnvironmentChart = () => {
  if (!environmentChartRef.value) return
  
  if (environmentChart) {
    environmentChart.dispose()
  }
  
  environmentChart = echarts.init(environmentChartRef.value)
  
  const dates = environmentData.value.waterQuality.map(item => item.date)
  const temperatures = environmentData.value.waterQuality.map(item => item.temperature)
  const oxygen = environmentData.value.waterQuality.map(item => item.oxygen)
  const ph = environmentData.value.waterQuality.map(item => item.ph)
  
  environmentChart.setOption({
    tooltip: {
      trigger: 'axis',
      backgroundColor: 'rgba(13, 35, 57, 0.95)',
      borderColor: 'rgba(64, 158, 255, 0.3)',
      textStyle: { color: '#fff' }
    },
    legend: {
      data: ['水温', '溶解氧', 'pH值'],
      textStyle: { color: '#c0c4cc' },
      top: 10
    },
    grid: {
      left: '3%',
      right: '4%',
      bottom: '3%',
      top: '15%',
      containLabel: true
    },
    xAxis: {
      type: 'category',
      data: dates,
      axisLine: { lineStyle: { color: 'rgba(64, 158, 255, 0.2)' } },
      axisLabel: { color: '#909399', rotate: 45 }
    },
    yAxis: [
      {
        type: 'value',
        name: '温度(°C)',
        nameTextStyle: { color: '#909399' },
        axisLine: { show: false },
        splitLine: { lineStyle: { color: 'rgba(64, 158, 255, 0.1)' } },
        axisLabel: { color: '#909399' }
      },
      {
        type: 'value',
        name: '溶解氧(mg/L)',
        nameTextStyle: { color: '#909399' },
        axisLine: { show: false },
        splitLine: { show: false },
        axisLabel: { color: '#909399' }
      }
    ],
    series: [
      {
        name: '水温',
        type: 'line',
        data: temperatures,
        smooth: true,
        lineStyle: { color: '#E6A23C', width: 2 },
        itemStyle: { color: '#E6A23C' }
      },
      {
        name: '溶解氧',
        type: 'line',
        yAxisIndex: 1,
        data: oxygen,
        smooth: true,
        lineStyle: { color: '#409EFF', width: 2 },
        itemStyle: { color: '#409EFF' }
      },
      {
        name: 'pH值',
        type: 'line',
        yAxisIndex: 1,
        data: ph,
        smooth: true,
        lineStyle: { color: '#67C23A', width: 2 },
        itemStyle: { color: '#67C23A' }
      }
    ]
  })
}

const exportTraceabilityReport = () => {
  ElMessage.info('正在生成溯源报告...')
  setTimeout(() => {
    ElMessage.success('溯源报告已生成并下载')
  }, 2000)
}

const shareTraceability = () => {
  const shareUrl = `${window.location.origin}/trace/${searchCode.value}`
  navigator.clipboard.writeText(shareUrl)
    .then(() => ElMessage.success('分享链接已复制到剪贴板'))
    .catch(() => ElMessage.error('复制失败'))
}
</script>

<style lang="scss" scoped>
.traceability-page {
  width: 100%;
  height: 100%;
  display: flex;
  flex-direction: column;
  gap: 10px;
  padding: 10px;
  background: linear-gradient(135deg, #0a1929 0%, #0d2339 100%);
  overflow: hidden;
}

// 玻璃拟态卡片
.glass-card {
  background: rgba(13, 35, 57, 0.7);
  backdrop-filter: blur(10px);
  border: 1px solid rgba(64, 158, 255, 0.2);
  border-radius: 12px;
  box-shadow: 0 4px 20px rgba(0, 0, 0, 0.3);
}

// 页面头部
.page-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 10px 16px;
  flex-shrink: 0;
  
  .header-title {
    display: flex;
    align-items: center;
    gap: 10px;
    
    .title-icon {
      width: 36px;
      height: 36px;
      background: linear-gradient(135deg, #409EFF 0%, #66b1ff 100%);
      border-radius: 8px;
      display: flex;
      align-items: center;
      justify-content: center;
      color: #fff;
    }
    
    .title-content {
      h2 {
        font-size: 16px;
        font-weight: 600;
        color: #fff;
        margin: 0 0 2px 0;
      }
      
      .subtitle {
        font-size: 11px;
        color: #909399;
      }
    }
  }
  
  .header-actions {
    display: flex;
    align-items: center;
    gap: 10px;
    
    .search-box {
      display: flex;
      gap: 6px;
      
      .search-input {
        width: 240px;
      }
    }
    
    .action-btn {
      display: flex;
      align-items: center;
      gap: 4px;
      font-size: 13px;
      padding: 6px 12px;
      
      &.primary {
        background: linear-gradient(135deg, #409EFF 0%, #66b1ff 100%);
        border: none;
      }
    }
  }
}

// KPI指标区域
.kpi-section {
  display: flex;
  gap: 12px;
  flex-shrink: 0;
  
  .kpi-card {
    flex: 1;
    display: flex;
    align-items: center;
    gap: 12px;
    padding: 10px 14px;
    cursor: pointer;
    transition: all 0.3s ease;
    
    &:hover {
      transform: translateY(-2px);
      box-shadow: 0 8px 30px rgba(64, 158, 255, 0.2);
    }
    
    .kpi-icon {
      width: 36px;
      height: 36px;
      border-radius: 8px;
      display: flex;
      align-items: center;
      justify-content: center;
      color: #fff;
      
      .el-icon {
        font-size: 16px;
      }
    }
  }
}

// 快捷功能入口
.quick-actions-section {
  flex-shrink: 0;
  
  .quick-actions-grid {
    display: flex;
    gap: 12px;
    
    .quick-action-card {
      flex: 1;
      display: flex;
      flex-direction: column;
      align-items: center;
      gap: 8px;
      padding: 12px;
      background: rgba(13, 35, 57, 0.7);
      backdrop-filter: blur(10px);
      border: 1px solid rgba(64, 158, 255, 0.2);
      border-radius: 12px;
      cursor: pointer;
      transition: all 0.3s ease;
      
      &:hover {
        transform: translateY(-2px);
        box-shadow: 0 8px 30px rgba(64, 158, 255, 0.2);
        border-color: rgba(64, 158, 255, 0.4);
      }
      
      .action-icon {
        width: 40px;
        height: 40px;
        border-radius: 10px;
        display: flex;
        align-items: center;
        justify-content: center;
        color: #fff;
      }
      
      .action-label {
        font-size: 12px;
        color: #c0c4cc;
      }
    }
  }
}

// KPI内容
.kpi-content {
  flex: 1;
  
  .kpi-value {
    font-size: 18px;
    font-weight: 600;
    color: #fff;
    margin-bottom: 2px;
  }
  
  .kpi-label {
    font-size: 11px;
    color: #909399;
    margin-bottom: 2px;
  }
  
  .kpi-trend {
    display: flex;
    align-items: center;
    gap: 2px;
    font-size: 10px;
    
    .el-icon {
      display: flex;
      align-items: center;
      justify-content: center;
    }
    
    &.up {
      color: #67C23A;
      
      .el-icon {
        color: #67C23A;
      }
    }
    
    &.down {
      color: #F56C6C;
      
      .el-icon {
        color: #F56C6C;
      }
    }
    
    .trend-text {
      color: #909399;
    }
  }
}

// 主体内容区域
.page-body {
  flex: 1;
  display: grid;
  grid-template-columns: 300px 1fr 280px;
  gap: 10px;
  min-height: 0;
  
  .left-section,
  .center-section,
  .right-section {
    display: flex;
    flex-direction: column;
    gap: 10px;
    min-height: 0;
    overflow: hidden;
  }
  
  .center-section {
    min-width: 0;
  }
  
  .right-section {
    .panel-card {
      flex: 1;
    }
  }
}

// 面板卡片
.panel-card {
  display: flex;
  flex-direction: column;
  overflow: hidden;
  
  &.full-height {
    flex: 1;
  }
  
  .card-header {
    display: flex;
    align-items: center;
    justify-content: space-between;
    padding: 10px 12px;
    border-bottom: 1px solid rgba(64, 158, 255, 0.1);
    flex-shrink: 0;
    
    .title {
      font-size: 13px;
      font-weight: 600;
      color: #fff;
    }
    
    .header-filters {
      display: flex;
      gap: 6px;
    }
    
    .time-select,
    .product-select {
      width: 120px;
    }
  }
  
  .card-body {
    flex: 1;
    padding: 10px;
    overflow-y: auto;
    min-height: 0;
    display: flex;
    flex-direction: column;
  }
}

// 概览网格
.overview-grid {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 8px;
  margin-bottom: 10px;
  
  .overview-item {
    text-align: center;
    padding: 8px;
    background: rgba(64, 158, 255, 0.05);
    border-radius: 6px;
    
    .item-value {
      font-size: 16px;
      font-weight: 600;
      margin-bottom: 2px;
    }
    
    .item-label {
      font-size: 10px;
      color: #909399;
      margin-bottom: 2px;
    }
    
    .item-trend {
      font-size: 9px;
      display: flex;
      align-items: center;
      justify-content: center;
      gap: 1px;
      
      .el-icon {
        display: flex;
        align-items: center;
        justify-content: center;
      }
      
      &.up {
        color: #67C23A;
        
        .el-icon {
          color: #67C23A;
        }
      }
      
      &.down {
        color: #F56C6C;
        
        .el-icon {
          color: #F56C6C;
        }
      }
    }
  }
}

// 扫码趋势
.scan-trend-section {
  .section-title {
    display: flex;
    align-items: center;
    gap: 6px;
    font-size: 12px;
    color: #fff;
    margin-bottom: 8px;
    
    .el-icon {
      color: #409EFF;
      font-size: 14px;
    }
  }
  
  .chart-container {
    height: 120px;
  }
}

// 溯源码管理
.code-stats {
  margin-bottom: 10px;
  
  .stat-bar {
    .stat-progress {
      margin-bottom: 8px;
      
      .progress-label {
        display: flex;
        justify-content: space-between;
        font-size: 11px;
        color: #909399;
        margin-bottom: 4px;
      }
    }
    
    .stat-numbers {
      display: flex;
      justify-content: space-around;
      
      .number-item {
        text-align: center;
        
        .number {
          display: block;
          font-size: 14px;
          font-weight: 600;
          color: #fff;
        }
        
        .label {
          font-size: 10px;
          color: #909399;
        }
      }
    }
  }
}

.batch-list {
  .list-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
    margin-bottom: 8px;
    padding-bottom: 6px;
    border-bottom: 1px solid rgba(64, 158, 255, 0.1);
  }
  
  .batch-items {
    display: flex;
    flex-direction: column;
    gap: 6px;
  }
  
  .batch-item {
    display: flex;
    align-items: flex-start;
    gap: 8px;
    padding: 8px;
    background: rgba(64, 158, 255, 0.05);
    border-radius: 6px;
    cursor: pointer;
    transition: all 0.2s ease;
    border: 1px solid transparent;
    
    &:hover,
    &.selected {
      background: rgba(64, 158, 255, 0.1);
      border-color: rgba(64, 158, 255, 0.3);
    }
    
    .batch-info {
      flex: 1;
      min-width: 0;
      
      .batch-header {
        display: flex;
        justify-content: space-between;
        align-items: center;
        margin-bottom: 4px;
        
        .batch-name {
          font-size: 13px;
          color: #fff;
          font-weight: 500;
        }
      }
      
      .batch-code {
        font-size: 11px;
        color: #409EFF;
        font-family: monospace;
        margin-bottom: 6px;
      }
      
      .batch-meta {
        display: flex;
        flex-wrap: wrap;
        gap: 8px;
        font-size: 11px;
        color: #909399;
        
        span {
          display: flex;
          align-items: center;
          gap: 4px;
        }
        
        .linked {
          color: #67C23A;
        }
      }
    }
  }
}

// 全链条溯源图谱
.graph-container {
  height: 100%;
  display: flex;
  flex-direction: column;
  gap: 16px;
  min-height: 0;
  overflow: hidden;
  
  .graph-flow {
    display: flex;
    align-items: center;
    justify-content: center;
    flex-wrap: wrap;
    gap: 8px;
    padding: 20px;
    background: rgba(0, 0, 0, 0.2);
    border-radius: 10px;
    flex-shrink: 0;
  }
  
  .graph-node {
    display: flex;
    align-items: center;
    gap: 6px;
    
    &.completed {
      .node-wrapper {
        border-color: rgba(103, 194, 58, 0.5);
      }
    }
    
    &.active {
      .node-wrapper {
        border-color: #409EFF;
        box-shadow: 0 0 15px rgba(64, 158, 255, 0.3);
      }
    }
    
    .node-wrapper {
      display: flex;
      align-items: center;
      gap: 8px;
      padding: 8px 10px;
      background: rgba(13, 35, 57, 0.9);
      border: 1px solid rgba(64, 158, 255, 0.2);
      border-radius: 8px;
      cursor: pointer;
      transition: all 0.3s ease;
      
      &:hover {
        transform: translateY(-2px);
        border-color: rgba(64, 158, 255, 0.5);
      }
    }
    
    .node-icon {
      width: 32px;
      height: 32px;
      border-radius: 6px;
      display: flex;
      align-items: center;
      justify-content: center;
      color: #fff;
      flex-shrink: 0;
      
      .el-icon {
        font-size: 16px;
      }
    }
    
    .node-content {
      min-width: 0;
      
      .node-title {
        font-size: 12px;
        color: #fff;
        font-weight: 500;
        margin-bottom: 1px;
      }
      
      .node-time {
        font-size: 10px;
        color: #909399;
        margin-bottom: 2px;
      }
      
      .node-status {
        font-size: 10px;
        padding: 1px 4px;
        border-radius: 3px;
        display: inline-block;
        
        &.success {
          background: rgba(103, 194, 58, 0.2);
          color: #67C23A;
        }
        
        &.primary {
          background: rgba(64, 158, 255, 0.2);
          color: #409EFF;
        }
        
        &.warning {
          background: rgba(230, 162, 60, 0.2);
          color: #E6A23C;
        }
      }
    }
    
    .blockchain-badge {
      display: flex;
      align-items: center;
      gap: 2px;
      font-size: 9px;
      color: #409EFF;
      padding: 1px 4px;
      background: rgba(64, 158, 255, 0.1);
      border-radius: 8px;
      white-space: nowrap;
      
      .el-icon {
        font-size: 10px;
      }
    }
    
    .node-arrow {
      color: rgba(64, 158, 255, 0.4);
      
      .el-icon {
        font-size: 16px;
      }
    }
  }
  
  .node-detail-panel {
    flex: 1;
    background: rgba(0, 0, 0, 0.2);
    border-radius: 8px;
    overflow: hidden;
    display: flex;
    flex-direction: column;
    min-height: 0;
    
    .panel-header {
      display: flex;
      justify-content: space-between;
      align-items: center;
      padding: 10px 12px;
      background: rgba(64, 158, 255, 0.1);
      border-bottom: 1px solid rgba(64, 158, 255, 0.2);
      
      .header-title {
        display: flex;
        align-items: center;
        gap: 6px;
        font-size: 13px;
        color: #fff;
        font-weight: 500;
      }
    }
    
    .panel-content {
      flex: 1;
      padding: 10px;
      overflow-y: auto;
    }
    
    .detail-section {
      margin-bottom: 10px;
      
      &:last-child {
        margin-bottom: 0;
      }
      
      .section-title {
        font-size: 12px;
        color: #fff;
        font-weight: 500;
        margin-bottom: 8px;
        padding-left: 6px;
        border-left: 2px solid #409EFF;
        
        &.blockchain-title {
          border-left-color: #67C23A;
          display: flex;
          align-items: center;
          gap: 4px;
          color: #67C23A;
        }
      }
      
      .detail-grid {
        display: grid;
        grid-template-columns: repeat(2, 1fr);
        gap: 6px;
        
        .detail-item {
          padding: 6px 8px;
          background: rgba(64, 158, 255, 0.05);
          border-radius: 4px;
          
          .item-label {
            display: block;
            font-size: 10px;
            color: #909399;
            margin-bottom: 2px;
          }
          
          .item-value {
            font-size: 12px;
            color: #fff;
          }
        }
      }
      
      .key-data-list {
        display: grid;
        grid-template-columns: repeat(2, 1fr);
        gap: 8px;
        
        .key-data-item {
          display: flex;
          justify-content: space-between;
          padding: 8px 12px;
          background: rgba(64, 158, 255, 0.05);
          border-radius: 6px;
          
          .data-label {
            font-size: 11px;
            color: #909399;
          }
          
          .data-value {
            font-size: 12px;
            color: #fff;
            font-weight: 500;
          }
        }
      }
      
      .blockchain-data {
        .chain-row {
          display: flex;
          align-items: center;
          gap: 8px;
          padding: 8px 0;
          border-bottom: 1px solid rgba(64, 158, 255, 0.1);
          
          &:last-child {
            border-bottom: none;
          }
          
          .chain-label {
            font-size: 11px;
            color: #909399;
            width: 70px;
            flex-shrink: 0;
          }
          
          .chain-value {
            flex: 1;
            font-size: 12px;
            color: #fff;
            font-family: monospace;
            min-width: 0;
            overflow: hidden;
            text-overflow: ellipsis;
            white-space: nowrap;
            
            &.highlight {
              color: #67C23A;
              font-weight: 600;
            }
            
            &.hash {
              font-size: 11px;
            }
          }
        }
      }
    }
  }
  
  .empty-state {
    flex: 1;
    display: flex;
    flex-direction: column;
    align-items: center;
    justify-content: center;
    color: #909399;
    
    .el-icon {
      font-size: 36px;
    }
    
    p {
      margin-top: 8px;
      font-size: 12px;
    }
  }
}

// 问题召回
.recall-stats {
  margin-bottom: 10px;
  
  .recall-progress {
    .progress-item {
      display: flex;
      align-items: center;
      gap: 6px;
      margin-bottom: 6px;
      
      &:last-child {
        margin-bottom: 0;
      }
      
      .progress-label {
        font-size: 10px;
        color: #909399;
        width: 45px;
        flex-shrink: 0;
      }
    }
  }
}

.recall-list {
  display: flex;
  flex-direction: column;
  gap: 6px;
  
  .recall-item {
    padding: 8px;
    background: rgba(245, 108, 108, 0.05);
    border: 1px solid rgba(245, 108, 108, 0.15);
    border-radius: 6px;
    cursor: pointer;
    transition: all 0.2s ease;
    
    &:hover {
      background: rgba(245, 108, 108, 0.1);
      border-color: rgba(245, 108, 108, 0.3);
    }
    
    .recall-header {
      display: flex;
      justify-content: space-between;
      align-items: center;
      margin-bottom: 4px;
      
      .recall-product {
        display: flex;
        align-items: center;
        gap: 4px;
        font-size: 12px;
        color: #fff;
        font-weight: 500;
      }
    }
    
    .recall-batch {
      font-size: 10px;
      color: #409EFF;
      font-family: monospace;
      margin-bottom: 4px;
    }
    
    .recall-reason {
      display: flex;
      align-items: flex-start;
      gap: 4px;
      font-size: 11px;
      color: #c0c4cc;
      margin-bottom: 8px;
      line-height: 1.4;
    }
    
    .recall-progress-bar {
      display: flex;
      align-items: center;
      gap: 8px;
      margin-bottom: 8px;
      
      .progress-text {
        font-size: 11px;
        color: #909399;
        width: 30px;
        text-align: right;
      }
    }
    
    .recall-meta {
      display: flex;
      justify-content: space-between;
      font-size: 11px;
      color: #909399;
      
      span {
        display: flex;
        align-items: center;
        gap: 4px;
      }
    }
  }
}

// 溯源数据分析
.chart-tabs {
  display: flex;
  gap: 6px;
  margin-bottom: 8px;
  
  .tab-item {
    flex: 1;
    text-align: center;
    padding: 6px 10px;
    font-size: 11px;
    color: #909399;
    background: rgba(64, 158, 255, 0.05);
    border-radius: 4px;
    cursor: pointer;
    transition: all 0.2s ease;
    
    &:hover,
    &.active {
      background: rgba(64, 158, 255, 0.2);
      color: #409EFF;
    }
  }
}

.chart-content {
  .chart-container {
    height: 160px;
    min-height: 160px;
    width: 100%;
  }
}

// 溯源查询结果
.trace-result {
  flex: 1;
  display: flex;
  flex-direction: column;
  gap: 16px;
  overflow: auto;
  
  .result-header {
    display: flex;
    align-items: center;
    gap: 16px;
    padding: 16px 20px;
    flex-shrink: 0;
    
    .result-title {
      display: flex;
      align-items: center;
      gap: 8px;
      font-size: 18px;
      color: #fff;
      font-weight: 600;
    }
  }
  
  .result-content {
    flex: 1;
    display: flex;
    flex-direction: column;
    gap: 16px;
    padding: 0 4px;
    overflow: auto;
    
    .product-card {
      .card-main {
        display: flex;
        gap: 24px;
        padding: 20px;
        
        .qr-section {
          display: flex;
          flex-direction: column;
          align-items: center;
          gap: 12px;
          
          .qr-display {
            width: 120px;
            height: 120px;
            background: #fff;
            border-radius: 8px;
            display: flex;
            align-items: center;
            justify-content: center;
          }
          
          .qr-info {
            text-align: center;
            
            .trace-code {
              font-size: 12px;
              color: #909399;
              margin-bottom: 8px;
            }
          }
        }
        
        .product-info {
          flex: 1;
          
          h3 {
            font-size: 20px;
            color: #fff;
            margin: 0 0 12px 0;
          }
          
          .info-tags {
            display: flex;
            gap: 8px;
            margin-bottom: 16px;
          }
          
          .info-grid {
            display: grid;
            grid-template-columns: repeat(3, 1fr);
            gap: 12px;
            
            .info-item {
              padding: 10px;
              background: rgba(64, 158, 255, 0.05);
              border-radius: 6px;
              
              .item-label {
                display: block;
                font-size: 11px;
                color: #909399;
                margin-bottom: 4px;
              }
              
              .item-value {
                font-size: 13px;
                color: #fff;
                font-weight: 500;
              }
            }
          }
        }
      }
    }
    
    .timeline-card,
    .blockchain-card {
      .timeline-content {
        padding: 16px;
        
        .timeline-detail {
          .detail-title {
            font-size: 14px;
            color: #fff;
            font-weight: 500;
            margin-bottom: 8px;
          }
          
          .detail-content {
            .content-row {
              display: flex;
              gap: 8px;
              margin-bottom: 4px;
              font-size: 12px;
              
              .row-label {
                color: #909399;
              }
              
              .row-value {
                color: #c0c4cc;
              }
            }
          }
          
          .blockchain-verify {
            display: flex;
            align-items: center;
            gap: 6px;
            margin-top: 8px;
            padding: 6px 10px;
            background: rgba(103, 194, 58, 0.1);
            border-radius: 4px;
            font-size: 11px;
            color: #67C23A;
            width: fit-content;
          }
        }
      }
      
      .blockchain-content {
        padding: 16px;
        
        .chain-info-grid {
          display: grid;
          grid-template-columns: repeat(2, 1fr);
          gap: 12px;
          
          .chain-item {
            display: flex;
            align-items: center;
            gap: 12px;
            padding: 12px;
            background: rgba(64, 158, 255, 0.05);
            border-radius: 8px;
            
            .item-icon {
              width: 40px;
              height: 40px;
              background: rgba(64, 158, 255, 0.1);
              border-radius: 8px;
              display: flex;
              align-items: center;
              justify-content: center;
              color: #409EFF;
              flex-shrink: 0;
            }
            
            .item-content {
              flex: 1;
              min-width: 0;
              
              .item-label {
                display: block;
                font-size: 11px;
                color: #909399;
                margin-bottom: 4px;
              }
              
              .item-value {
                font-size: 12px;
                color: #fff;
                font-family: monospace;
                overflow: hidden;
                text-overflow: ellipsis;
                white-space: nowrap;
                
                &.hash {
                  font-size: 10px;
                }
              }
            }
          }
        }
      }
    }
  }
}

// KPI详情对话框
.kpi-detail-content {
  .detail-header {
    display: flex;
    align-items: center;
    gap: 16px;
    margin-bottom: 20px;
    padding-bottom: 16px;
    border-bottom: 1px solid rgba(64, 158, 255, 0.1);
    
    .header-value {
      font-size: 32px;
      font-weight: 600;
    }
    
    .header-trend {
      display: flex;
      align-items: center;
      gap: 4px;
      font-size: 14px;
      
      .el-icon {
        display: flex;
        align-items: center;
        justify-content: center;
      }
      
      &.up {
        color: #67C23A;
        
        .el-icon {
          color: #67C23A;
        }
      }
      
      &.down {
        color: #F56C6C;
        
        .el-icon {
          color: #F56C6C;
        }
      }
      
      .trend-text {
        color: #909399;
        font-size: 12px;
      }
    }
  }
  
  .detail-chart {
    height: 200px;
    margin-bottom: 20px;
  }
  
  .detail-stats {
    .stat-row {
      display: flex;
      align-items: center;
      gap: 12px;
      padding: 10px 0;
      border-bottom: 1px solid rgba(64, 158, 255, 0.1);
      
      &:last-child {
        border-bottom: none;
      }
      
      .stat-label {
        width: 100px;
        font-size: 13px;
        color: #909399;
      }
      
      .stat-value {
        width: 80px;
        font-size: 14px;
        font-weight: 500;
      }
      
      .stat-progress {
        flex: 1;
      }
    }
  }
}

// 召回详情对话框
.recall-detail-content {
  .detail-header {
    display: flex;
    align-items: center;
    gap: 12px;
    padding: 16px;
    margin-bottom: 16px;
    border-radius: 8px;
    
    &.warning {
      background: rgba(230, 162, 60, 0.1);
    }
    
    &.primary {
      background: rgba(64, 158, 255, 0.1);
    }
    
    &.success {
      background: rgba(103, 194, 58, 0.1);
    }
    
    .el-icon {
      color: #F56C6C;
    }
    
    .header-info {
      flex: 1;
      
      .recall-title {
        display: block;
        font-size: 16px;
        color: #fff;
        font-weight: 500;
        margin-bottom: 8px;
      }
    }
  }
  
  .detail-section {
    margin-bottom: 20px;
    
    &:last-child {
      margin-bottom: 0;
    }
    
    .section-title {
      font-size: 14px;
      color: #fff;
      font-weight: 500;
      margin-bottom: 12px;
      padding-left: 8px;
      border-left: 3px solid #409EFF;
    }
    
    .info-list {
      .info-row {
        display: flex;
        padding: 8px 0;
        border-bottom: 1px solid rgba(64, 158, 255, 0.1);
        
        &:last-child {
          border-bottom: none;
        }
        
        .row-label {
          width: 100px;
          font-size: 13px;
          color: #909399;
        }
        
        .row-value {
          flex: 1;
          font-size: 13px;
          color: #fff;
        }
      }
    }
    
    .trace-flow-mini {
      display: flex;
      align-items: center;
      gap: 8px;
      
      .flow-item {
        display: flex;
        flex-direction: column;
        align-items: center;
        gap: 4px;
        
        .flow-dot {
          width: 12px;
          height: 12px;
          border-radius: 50%;
          background: #909399;
          
          &.completed {
            background: #67C23A;
          }
          
          &.processing {
            background: #409EFF;
            animation: pulse 1.5s infinite;
          }
        }
        
        .flow-name {
          font-size: 10px;
          color: #909399;
        }
      }
    }
  }
}

@keyframes pulse {
  0%, 100% {
    opacity: 1;
  }
  50% {
    opacity: 0.5;
  }
}

// 通用样式
.full-width {
  width: 100%;
}

// 滚动条样式
::-webkit-scrollbar {
  width: 6px;
  height: 6px;
}

::-webkit-scrollbar-track {
  background: rgba(0, 0, 0, 0.1);
  border-radius: 3px;
}

::-webkit-scrollbar-thumb {
  background: rgba(64, 158, 255, 0.3);
  border-radius: 3px;
}

::-webkit-scrollbar-thumb:hover {
  background: rgba(64, 158, 255, 0.5);
}

// 响应式布局
@media screen and (max-width: 1400px) {
  .page-body {
    grid-template-columns: 280px 1fr 260px;
  }
}

@media screen and (max-width: 1200px) {
  .page-body {
    grid-template-columns: 1fr;
    overflow-y: auto;
    
    .left-section,
    .center-section,
    .right-section {
      max-height: none;
    }
  }
  
  .kpi-section {
    flex-wrap: wrap;
    
    .kpi-card {
      flex: 1 1 calc(50% - 8px);
    }
  }
}

@media screen and (max-width: 768px) {
  .page-header {
    flex-direction: column;
    gap: 16px;
    
    .header-actions {
      flex-direction: column;
      width: 100%;
      
      .search-box {
        width: 100%;
        
        .search-input {
          flex: 1;
        }
      }
    }
  }
  
  .kpi-section {
    .kpi-card {
      flex: 1 1 100%;
    }
  }
  
  .graph-flow {
    flex-direction: column;
    
    .graph-node {
      .node-arrow {
        transform: rotate(90deg);
      }
    }
  }
}

// 生产环节对话框样式
.production-chain-content {
  .chain-timeline {
    display: flex;
    flex-direction: column;
    gap: 0;
    padding: 20px;
    
    .timeline-item {
      display: flex;
      gap: 20px;
      padding: 16px 0;
      
      .timeline-marker {
        display: flex;
        flex-direction: column;
        align-items: center;
        
        .marker-number {
          width: 36px;
          height: 36px;
          border-radius: 50%;
          background: linear-gradient(135deg, #409EFF 0%, #66b1ff 100%);
          color: #fff;
          display: flex;
          align-items: center;
          justify-content: center;
          font-weight: 600;
          font-size: 14px;
        }
        
        .marker-line {
          width: 2px;
          flex: 1;
          background: rgba(64, 158, 255, 0.3);
          margin: 8px 0;
        }
      }
      
      .timeline-content {
        flex: 1;
        padding: 12px 16px;
        background: rgba(64, 158, 255, 0.05);
        border-radius: 8px;
        border: 1px solid rgba(64, 158, 255, 0.1);
        
        .stage-header {
          display: flex;
          justify-content: space-between;
          align-items: center;
          margin-bottom: 8px;
          
          .stage-name {
            font-size: 16px;
            font-weight: 600;
            color: #fff;
          }
        }
        
        .stage-dates {
          display: flex;
          gap: 16px;
          font-size: 13px;
          color: #909399;
          
          .el-icon {
            margin-right: 4px;
          }
          
          .days {
            color: #409EFF;
            font-weight: 500;
          }
        }
      }
      
      &.completed {
        .timeline-marker .marker-number {
          background: linear-gradient(135deg, #67C23A 0%, #85ce61 100%);
        }
      }
      
      &.processing {
        .timeline-marker .marker-number {
          background: linear-gradient(135deg, #E6A23C 0%, #ebb563 100%);
          animation: pulse 2s infinite;
        }
      }
    }
  }
}

// 环境数据对话框样式
.environment-data-content {
  .env-chart-section {
    margin-bottom: 24px;
    
    h4 {
      margin: 0 0 16px;
      font-size: 16px;
      color: #fff;
    }
    
    .env-chart {
      height: 300px;
      background: rgba(64, 158, 255, 0.05);
      border-radius: 8px;
    }
  }
  
  .env-data-tables {
    display: grid;
    grid-template-columns: 1fr 1fr;
    gap: 20px;
    
    .data-table-section {
      h4 {
        margin: 0 0 12px;
        font-size: 14px;
        color: #fff;
      }
    }
  }
}

// 投入品管理对话框样式
.input-management-content {
  display: flex;
  flex-direction: column;
  gap: 24px;
  
  .input-section {
    h4 {
      margin: 0 0 12px;
      font-size: 14px;
      color: #fff;
      padding-left: 8px;
      border-left: 3px solid #409EFF;
    }
  }
}

// 区块链验证对话框样式
.blockchain-verify-content {
  .verify-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
    padding: 20px;
    background: rgba(103, 194, 58, 0.1);
    border-radius: 8px;
    margin-bottom: 20px;
    
    .verify-status {
      display: flex;
      align-items: center;
      gap: 12px;
      
      .status-text {
        font-size: 18px;
        font-weight: 600;
        color: #67C23A;
      }
    }
    
    .verify-score {
      text-align: center;
      
      .score-label {
        display: block;
        font-size: 12px;
        color: #909399;
        margin-bottom: 4px;
      }
      
      .score-value {
        font-size: 32px;
        font-weight: 600;
        color: #67C23A;
      }
    }
  }
  
  .blockchain-info {
    margin-bottom: 20px;
    
    .info-row {
      display: flex;
      align-items: center;
      gap: 12px;
      padding: 10px 0;
      border-bottom: 1px solid rgba(64, 158, 255, 0.1);
      
      &:last-child {
        border-bottom: none;
      }
      
      .info-label {
        width: 100px;
        font-size: 13px;
        color: #909399;
        flex-shrink: 0;
      }
      
      .info-value {
        flex: 1;
        font-size: 12px;
        color: #c0c4cc;
        font-family: monospace;
        overflow: hidden;
        text-overflow: ellipsis;
        
        &.highlight {
          color: #409EFF;
          font-weight: 600;
          font-size: 14px;
        }
        
        &.hash {
          font-size: 11px;
        }
      }
    }
  }
  
  .transaction-list {
    margin-bottom: 20px;
    
    h4 {
      margin: 0 0 12px;
      font-size: 14px;
      color: #fff;
    }
    
    .transaction-item {
      display: flex;
      align-items: center;
      gap: 12px;
      padding: 10px;
      background: rgba(64, 158, 255, 0.05);
      border-radius: 6px;
      margin-bottom: 8px;
      
      .tx-type {
        width: 100px;
        font-size: 12px;
        color: #409EFF;
        font-weight: 500;
      }
      
      .tx-hash {
        flex: 1;
        font-size: 11px;
        color: #909399;
        font-family: monospace;
      }
      
      .tx-time {
        font-size: 11px;
        color: #909399;
      }
    }
  }
  
  .verify-actions {
    display: flex;
    gap: 12px;
    justify-content: center;
  }
}

// 风险分析对话框样式
.risk-analysis-content {
  .risk-overview {
    display: flex;
    gap: 24px;
    margin-bottom: 24px;
    
    .risk-score-card {
      width: 150px;
      padding: 24px;
      border-radius: 12px;
      text-align: center;
      
      &.low {
        background: linear-gradient(135deg, rgba(103, 194, 58, 0.2) 0%, rgba(103, 194, 58, 0.1) 100%);
        border: 1px solid rgba(103, 194, 58, 0.3);
        
        .score-value, .risk-level {
          color: #67C23A;
        }
      }
      
      &.medium {
        background: linear-gradient(135deg, rgba(230, 162, 60, 0.2) 0%, rgba(230, 162, 60, 0.1) 100%);
        border: 1px solid rgba(230, 162, 60, 0.3);
        
        .score-value, .risk-level {
          color: #E6A23C;
        }
      }
      
      &.high {
        background: linear-gradient(135deg, rgba(245, 108, 108, 0.2) 0%, rgba(245, 108, 108, 0.1) 100%);
        border: 1px solid rgba(245, 108, 108, 0.3);
        
        .score-value, .risk-level {
          color: #F56C6C;
        }
      }
      
      .score-value {
        font-size: 48px;
        font-weight: 600;
        margin-bottom: 8px;
      }
      
      .score-label {
        font-size: 12px;
        color: #909399;
        margin-bottom: 4px;
      }
      
      .risk-level {
        font-size: 14px;
        font-weight: 600;
      }
    }
    
    .risk-factors {
      flex: 1;
      
      h4 {
        margin: 0 0 16px;
        font-size: 14px;
        color: #fff;
      }
      
      .factor-list {
        display: flex;
        flex-direction: column;
        gap: 12px;
        
        .factor-item {
          .factor-info {
            display: flex;
            justify-content: space-between;
            align-items: center;
            margin-bottom: 6px;
            
            .factor-name {
              font-size: 13px;
              color: #c0c4cc;
            }
          }
        }
      }
    }
  }
  
  .risk-warnings {
    margin-bottom: 20px;
    
    h4 {
      margin: 0 0 12px;
      font-size: 14px;
      color: #fff;
    }
    
    .el-alert {
      margin-bottom: 8px;
    }
  }
  
  .risk-suggestions {
    h4 {
      margin: 0 0 12px;
      font-size: 14px;
      color: #fff;
    }
    
    ul {
      margin: 0;
      padding-left: 20px;
      
      li {
        font-size: 13px;
        color: #c0c4cc;
        margin-bottom: 8px;
        line-height: 1.6;
      }
    }
  }
}

// 消费者视图对话框样式
.consumer-view-content {
  .product-story {
    margin-bottom: 24px;
    padding: 20px;
    background: rgba(64, 158, 255, 0.05);
    border-radius: 12px;
    
    h3 {
      margin: 0 0 12px;
      font-size: 18px;
      color: #409EFF;
    }
    
    .story-content {
      font-size: 14px;
      color: #c0c4cc;
      line-height: 1.8;
      margin-bottom: 16px;
    }
    
    .story-images {
      display: flex;
      gap: 12px;
      
      .story-image {
        flex: 1;
        height: 120px;
        background: rgba(64, 158, 255, 0.1);
        border-radius: 8px;
        display: flex;
        align-items: center;
        justify-content: center;
        color: #909399;
        font-size: 12px;
      }
    }
  }
  
  .scan-stats {
    margin-bottom: 24px;
    
    h4 {
      margin: 0 0 16px;
      font-size: 16px;
      color: #fff;
    }
    
    .stats-grid {
      display: flex;
      gap: 20px;
      margin-bottom: 20px;
      
      .stat-item {
        flex: 1;
        padding: 16px;
        background: rgba(64, 158, 255, 0.05);
        border-radius: 8px;
        text-align: center;
        
        .stat-value {
          display: block;
          font-size: 28px;
          font-weight: 600;
          color: #409EFF;
          margin-bottom: 4px;
        }
        
        .stat-label {
          font-size: 12px;
          color: #909399;
        }
      }
    }
    
    .region-distribution {
      h5 {
        margin: 0 0 12px;
        font-size: 14px;
        color: #fff;
      }
      
      .region-list {
        display: flex;
        flex-direction: column;
        gap: 8px;
        
        .region-item {
          display: flex;
          align-items: center;
          gap: 12px;
          
          .region-name {
            width: 80px;
            font-size: 13px;
            color: #c0c4cc;
          }
          
          .el-progress {
            flex: 1;
          }
        }
      }
    }
  }
  
  .consumer-reviews {
    margin-bottom: 24px;
    
    h4 {
      margin: 0 0 16px;
      font-size: 16px;
      color: #fff;
    }
    
    .review-list {
      display: flex;
      flex-direction: column;
      gap: 12px;
      
      .review-item {
        padding: 12px;
        background: rgba(64, 158, 255, 0.05);
        border-radius: 8px;
        
        .review-header {
          display: flex;
          align-items: center;
          gap: 12px;
          margin-bottom: 8px;
          
          .review-user {
            font-size: 13px;
            color: #409EFF;
            font-weight: 500;
          }
          
          .review-time {
            margin-left: auto;
            font-size: 11px;
            color: #909399;
          }
        }
        
        .review-content {
          font-size: 13px;
          color: #c0c4cc;
          line-height: 1.6;
          margin: 0;
        }
      }
    }
  }
  
  .consumer-actions {
    display: flex;
    gap: 12px;
    justify-content: center;
  }
}
</style>