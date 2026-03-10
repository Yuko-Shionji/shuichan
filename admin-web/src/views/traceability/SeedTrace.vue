<template>
  <div class="page-container seed-trace-page">
    <!-- 压缩的头部 -->
    <div class="page-header">
      <div class="header-content">
        <h1 class="page-title">苗种溯源管理中心</h1>
        <p class="page-subtitle">区块链全生命周期追溯 · 来源可查去向可追 · 责任可究</p>
      </div>
      <div class="header-actions">
        <el-button size="small" type="primary" :icon="View" @click="showScanDialog = true">扫码</el-button>
        <el-button size="small" type="success" :icon="Download" @click="exportReport">导出</el-button>
        <el-button size="small" type="warning" :icon="Plus" @click="addBatch">新增</el-button>
        <el-button size="small" type="info" :icon="Setting" @click="showSettingsDialog = true">设置</el-button>
        <el-button size="small" :icon="Refresh" @click="refreshData" :loading="loading">刷新</el-button>
      </div>
    </div>

    <!-- 压缩的指标卡片 - 2行3列 -->
    <div class="stats-grid">
      <div class="stat-item batch-stat" @click="drillDown('batch')">
        <div class="stat-icon">🐟</div>
        <div class="stat-value">{{ batchCount }}</div>
        <div class="stat-label">苗种批次</div>
        <div class="stat-trend positive">+{{ batchTrend }}%</div>
        <div class="stat-drill">点击查看详情</div>
      </div>
      <div class="stat-item quarantine-stat" @click="drillDown('quarantine')">
        <div class="stat-icon">✅</div>
        <div class="stat-value">{{ quarantineRate }}%</div>
        <div class="stat-label">检疫合格率</div>
        <div class="stat-trend positive">+{{ quarantineTrend }}%</div>
        <div class="stat-drill">点击下钻分析</div>
      </div>
      <div class="stat-item supplier-stat">
        <div class="stat-icon">🏭</div>
        <div class="stat-value">{{ supplierCount }}</div>
        <div class="stat-label">供应商数量</div>
        <div class="stat-trend neutral">+{{ newSupplier }}家</div>
      </div>
      <div class="stat-item blockchain-stat">
        <div class="stat-icon">🔗</div>
        <div class="stat-value">{{ blockchainRate }}%</div>
        <div class="stat-label">追溯覆盖率</div>
        <div class="stat-trend positive">+{{ blockchainTrend }}%</div>
      </div>
      <div class="stat-item alert-stat" :class="{ warning: alertCount > 0 }" @click="drillDown('alert')">
        <div class="stat-icon">⚠️</div>
        <div class="stat-value">{{ alertCount }}</div>
        <div class="stat-label">预警批次</div>
        <div class="stat-trend negative" v-if="alertCount > 0">需处理</div>
      </div>
      <div class="stat-item verify-stat">
        <div class="stat-icon">🔐</div>
        <div class="stat-value">{{ verifyCount }}</div>
        <div class="stat-label">今日验证</div>
        <div class="stat-trend positive">+{{ verifyTrend }}%</div>
      </div>
    </div>

    <!-- 三列布局：左:中:右 = 2:5:2 -->
    <div class="three-col-layout">
      <!-- 左侧列 (2份) -->
      <div class="col-left">
        <!-- 扫码溯源卡片 - 根据内容自适应高度 -->
        <div class="tech-card scan-card">
          <div class="card-header">
            <h3>📱 扫码溯源</h3>
            <div class="card-actions">
              <el-tag type="success" size="small">支持扫码</el-tag>
            </div>
          </div>
          <div class="card-body">
            <div class="scan-input">
              <el-input v-model="scanCode" placeholder="输入或扫描苗种批次码" size="large" @keyup.enter="handleScan">
                <template #prefix>
                  <el-icon><Search /></el-icon>
                </template>
                <template #append>
                  <el-button :icon="View" @click="handleScan">溯源</el-button>
                </template>
              </el-input>
            </div>
            <div class="quick-codes">
              <span class="quick-label">快速查询:</span>
              <el-tag v-for="code in quickCodes" :key="code.value" :type="code.type" class="quick-tag" @click="scanCode = code.value; handleScan()">
                {{ code.label }}
              </el-tag>
            </div>
            <div class="scan-result" v-if="scanResult">
              <div class="result-header">
                <span class="result-title">溯源结果</span>
                <el-tag type="success" size="small">
                  <el-icon><CircleCheck /></el-icon> 验证通过
                </el-tag>
              </div>
              <div class="result-info">
                <div class="info-row">
                  <span class="info-label">批次号:</span>
                  <span class="info-value">{{ scanResult.batchNo }}</span>
                </div>
                <div class="info-row">
                  <span class="info-label">苗种名称:</span>
                  <span class="info-value">{{ scanResult.name }}</span>
                </div>
                <div class="info-row">
                  <span class="info-label">供应商:</span>
                  <span class="info-value">{{ scanResult.supplier }}</span>
                </div>
                <div class="info-row">
                  <span class="info-label">检疫状态:</span>
                  <span class="info-value" :class="scanResult.quarantineStatus">{{ scanResult.quarantineText }}</span>
                </div>
              </div>
              <div class="result-blockchain">
                <div class="blockchain-verified">
                  <el-icon class="verify-icon"><CircleCheck /></el-icon>
                  <span>区块链验证通过</span>
                </div>
                <div class="blockchain-hash">{{ scanResult.blockchainHash }}</div>
              </div>
              <div class="result-actions">
                <el-button type="primary" size="small" @click="viewFullLifecycle(scanResult)">查看完整溯源</el-button>
                <el-button type="success" size="small" @click="exportScanReport(scanResult)">导出报告</el-button>
              </div>
            </div>
          </div>
        </div>

        <!-- 苗种批次列表卡片 - 根据内容自适应高度 -->
        <div class="tech-card batch-list-card">
          <div class="card-header">
            <h3>📋 苗种批次列表</h3>
            <div class="card-actions">
              <el-checkbox v-model="showAlertOnly" size="small">仅预警</el-checkbox>
              <el-input v-model="batchSearch" placeholder="搜索..." size="small" style="width: 120px;" clearable>
                <template #prefix><el-icon><Search /></el-icon></template>
              </el-input>
            </div>
          </div>
          <div class="card-body">
            <div class="batch-actions" v-if="selectedBatches && selectedBatches.length > 0">
              <span class="selected-count">已选 {{ selectedBatches.length }} 条</span>
              <el-button size="small" type="primary" @click="batchTrace">批量溯源</el-button>
              <el-button size="small" type="success" @click="batchExport">批量导出</el-button>
              <el-button size="small" type="warning" @click="batchAlert">触发预警</el-button>
            </div>
            <div class="batch-list">
              <div v-for="batch in filteredBatches" :key="batch.id"
                class="batch-item"
                :class="[batch.status, { selected: selectedBatches && selectedBatches.includes(batch.id), alert: batch.isAlert }]"
                @click="toggleSelectBatch(batch.id)">
                <div class="batch-checkbox">
                  <el-checkbox :model-value="selectedBatches && selectedBatches.includes(batch.id)" @click.stop />
                </div>
                <div class="batch-content">
                  <div class="batch-header">
                    <span class="batch-name">{{ batch.name }}</span>
                    <span class="batch-status" :class="batch.status">{{ getBatchStatusText(batch.status) }}</span>
                    <span class="batch-alert" v-if="batch.isAlert" @click.stop="showAlertDetail(batch)">
                      <el-icon><WarningFilled /></el-icon>预警
                    </span>
                  </div>
                  <div class="batch-details">
                    <span class="detail"><el-icon><Calendar /></el-icon>{{ batch.date }}</span>
                    <span class="detail"><el-icon><Location /></el-icon>{{ batch.supplier }}</span>
                    <span class="detail"><el-icon><Box /></el-icon>{{ batch.quantity }}万尾</span>
                  </div>
                  <div class="batch-blockchain">
                    <span class="blockchain-icon">🔗</span>
                    <span class="blockchain-status">已上链</span>
                    <span class="blockchain-time">{{ batch.blockchainTime }}</span>
                  </div>
                </div>
                <div class="batch-actions-single">
                  <el-button size="small" type="primary" @click.stop="traceBatch(batch)">溯源</el-button>
                  <el-button size="small" type="info" @click.stop="editBatch(batch)">编辑</el-button>
                </div>
              </div>
            </div>
          </div>
        </div>

        <!-- 预警联动中心卡片 - 根据内容自适应高度 -->
        <div class="tech-card alert-link-card">
          <div class="card-header">
            <h3>⚠️ 预警联动中心</h3>
            <div class="card-actions">
              <el-badge :value="pendingAlerts" type="danger" v-if="pendingAlerts > 0">
                <el-button size="small" type="warning" @click="showAlertCenter">查看预警</el-button>
              </el-badge>
              <el-button size="small" v-else @click="showAlertCenter">查看预警</el-button>
            </div>
          </div>
          <div class="card-body">
            <div class="alert-flow">
              <div class="flow-step" :class="{ active: alertFlow >= 1 }">
                <span class="step-icon">🚨</span>
                <span class="step-label">预警触发</span>
              </div>
              <div class="flow-line" :class="{ active: alertFlow >= 2 }"></div>
              <div class="flow-step" :class="{ active: alertFlow >= 2 }">
                <span class="step-icon">🔍</span>
                <span class="step-label">溯源核查</span>
              </div>
              <div class="flow-line" :class="{ active: alertFlow >= 3 }"></div>
              <div class="flow-step" :class="{ active: alertFlow >= 3 }">
                <span class="step-icon">📝</span>
                <span class="step-label">关联分析</span>
              </div>
              <div class="flow-line" :class="{ active: alertFlow >= 4 }"></div>
              <div class="flow-step" :class="{ active: alertFlow >= 4 }">
                <span class="step-icon">✅</span>
                <span class="step-label">处置闭环</span>
              </div>
            </div>
            <div class="recent-alerts" v-if="recentAlerts && recentAlerts.length > 0">
              <div class="alert-title">最近预警</div>
              <div v-for="alert in recentAlerts" :key="alert.id" class="alert-item" :class="alert.level" @click="handleAlert(alert)">
                <div class="alert-icon">{{ alert.level === 'critical' ? '🔴' : alert.level === 'high' ? '🟠' : '🟡' }}</div>
                <div class="alert-content">
                  <div class="alert-name">{{ alert.batchName }}</div>
                  <div class="alert-reason">{{ alert.reason }}</div>
                </div>
                <div class="alert-time">{{ alert.time }}</div>
              </div>
            </div>
          </div>
        </div>
      </div>

      <!-- 中间列 (5份) -->
      <div class="col-center">
        <!-- 上方：全生命周期溯源图谱 - 根据内容设定高度 60% -->
        <div class="tech-card lifecycle-card" style="height: 60%">
          <div class="card-header">
            <h3>🔄 全生命周期溯源图谱</h3>
            <div class="card-actions">
              <el-select v-model="selectedBatch" size="small" placeholder="选择批次" style="width: 180px;" @change="loadLifecycle">
                <el-option v-for="batch in batchList" :key="batch.id" :label="batch.name" :value="batch.id" />
              </el-select>
              <el-button size="small" :icon="Download" @click="exportLifecycle">导出图谱</el-button>
            </div>
          </div>
          <div class="card-body">
            <div class="lifecycle-flow">
              <div v-for="(node, index) in lifecycleNodes" :key="index"
                class="lifecycle-node"
                :class="[node.status, { active: selectedNode?.id === node.id }]"
                @click="selectNode(node)">
                <div class="node-content">
                  <div class="node-icon">{{ node.icon }}</div>
                  <div class="node-title">{{ node.title }}</div>
                  <div class="node-time">{{ node.time }}</div>
                  <div class="node-location">{{ node.location }}</div>
                  <div class="node-responsible">负责人: {{ node.responsible }}</div>
                  <div class="node-status" :class="node.status">{{ getNodeStatusText(node.status) }}</div>
                </div>
                <div class="node-blockchain" v-if="node.blockchain">
                  <div class="blockchain-badge">
                    <span class="blockchain-icon">🔗</span>
                    <span class="blockchain-text">已上链</span>
                  </div>
                  <div class="blockchain-hash">{{ node.blockchain.hash.slice(0, 16) }}...</div>
                </div>
                <div class="node-connector" v-if="index < lifecycleNodes.length - 1" :class="node.status">
                  <div class="connector-line"></div>
                  <div class="connector-arrow">→</div>
                </div>
              </div>
            </div>

            <div class="node-detail" v-if="selectedNode">
              <div class="detail-header">
                <span class="detail-title">{{ selectedNode.title }}详情</span>
                <el-tag :type="selectedNode.status === 'completed' ? 'success' : 'warning'" size="small">
                  {{ getNodeStatusText(selectedNode.status) }}
                </el-tag>
              </div>
              <div class="detail-grid">
                <div class="detail-item">
                  <span class="detail-label">时间:</span>
                  <span class="detail-value">{{ selectedNode.time }}</span>
                </div>
                <div class="detail-item">
                  <span class="detail-label">地点:</span>
                  <span class="detail-value">{{ selectedNode.location }}</span>
                </div>
                <div class="detail-item">
                  <span class="detail-label">负责人:</span>
                  <span class="detail-value">{{ selectedNode.responsible }}</span>
                </div>
                <div class="detail-item">
                  <span class="detail-label">联系方式:</span>
                  <span class="detail-value">{{ selectedNode.contact }}</span>
                </div>
                <div class="detail-item full-width">
                  <span class="detail-label">操作描述:</span>
                  <span class="detail-value">{{ selectedNode.description }}</span>
                </div>
              </div>
              <div class="blockchain-detail" v-if="selectedNode.blockchain">
                <div class="blockchain-title">🔐 区块链存证信息</div>
                <div class="blockchain-info">
                  <div class="info-row">
                    <span class="info-label">区块哈希:</span>
                    <span class="info-value hash">{{ selectedNode.blockchain.hash }}</span>
                    <el-button size="small" type="text" @click="copyHash(selectedNode.blockchain.hash)">复制</el-button>
                  </div>
                  <div class="info-row">
                    <span class="info-label">上链时间:</span>
                    <span class="info-value">{{ selectedNode.blockchain.timestamp }}</span>
                  </div>
                  <div class="info-row">
                    <span class="info-label">区块高度:</span>
                    <span class="info-value">{{ selectedNode.blockchain.height }}</span>
                  </div>
                  <div class="info-row">
                    <span class="info-label">交易ID:</span>
                    <span class="info-value">{{ selectedNode.blockchain.txId }}</span>
                  </div>
                </div>
                <el-button type="primary" size="small" @click="verifyBlockchain(selectedNode)">验证存证</el-button>
              </div>
            </div>
          </div>
        </div>

        <!-- 下方：苗种流向热力图 - 根据内容设定高度 40% -->
        <div class="tech-card heatmap-card" style="height: 40%">
          <div class="card-header">
            <h3>🗺️ 苗种流向热力图</h3>
            <div class="card-actions">
              <el-select v-model="heatmapFilter" size="small" style="width: 120px;">
                <el-option label="全部流向" value="all" />
                <el-option label="流入" value="in" />
                <el-option label="流出" value="out" />
              </el-select>
            </div>
          </div>
          <div class="card-body">
            <div class="heatmap-container" ref="heatmapRef">
              <div class="map-grid-overlay"></div>
              <svg class="heatmap-svg" viewBox="0 0 100 100" preserveAspectRatio="none">
                <defs>
                  <radialGradient v-for="flow in filteredFlows" :key="'grad-' + flow.id" :id="'grad-' + flow.id" cx="50%" cy="50%" r="50%">
                    <stop offset="0%" :stop-color="getFlowColor(flow.status)" stop-opacity="0.8"/>
                    <stop offset="100%" :stop-color="getFlowColor(flow.status)" stop-opacity="0"/>
                  </radialGradient>
                </defs>
                <circle v-for="flow in filteredFlows" :key="flow.id"
                  :cx="flow.x" :cy="flow.y" :r="flow.intensity"
                  :fill="'url(#grad-' + flow.id + ')'"
                  class="heatmap-circle"
                  @click="selectFlow(flow)"/>
                <path v-for="(line, idx) in flowLines" :key="'line-' + idx"
                  :d="line.path"
                  stroke="#00ffff"
                  stroke-width="0.5"
                  fill="none"
                  stroke-dasharray="2,1"
                  class="flow-line"/>
              </svg>
              <div v-for="flow in filteredFlows" :key="'marker-' + flow.id"
                class="flow-marker"
                :class="[flow.status, { selected: selectedFlow?.id === flow.id }]"
                :style="{ left: flow.x + '%', top: flow.y + '%' }"
                @click="selectFlow(flow)">
                <div class="marker-dot">
                  <span class="marker-icon">{{ flow.type === 'in' ? '📥' : '📤' }}</span>
                </div>
                <div class="marker-pulse" v-if="flow.status === 'active'"></div>
                <div class="marker-label">{{ flow.name }}</div>
              </div>
            </div>
            <div class="heatmap-legend">
              <div class="legend-section">
                <div class="legend-title">流向状态</div>
                <div class="legend-bar">
                  <div class="bar-segment normal"></div>
                  <div class="bar-segment active"></div>
                  <div class="bar-segment warning"></div>
                  <div class="bar-segment critical"></div>
                </div>
                <div class="legend-labels">
                  <span>正常</span>
                  <span>活跃</span>
                  <span>预警</span>
                  <span>异常</span>
                </div>
              </div>
              <div class="legend-section">
                <div class="legend-title">流向类型</div>
                <div class="legend-types">
                  <div class="type-item"><span class="type-icon in">📥</span>流入</div>
                  <div class="type-item"><span class="type-icon out">📤</span>流出</div>
                </div>
              </div>
            </div>
            <div class="flow-detail" v-if="selectedFlow">
              <div class="flow-header">
                <span class="flow-name">{{ selectedFlow.name }}</span>
                <el-tag :type="selectedFlow.type === 'in' ? 'success' : 'primary'" size="small">
                  {{ selectedFlow.type === 'in' ? '流入' : '流出' }}
                </el-tag>
              </div>
              <div class="flow-stats">
                <div class="flow-stat">
                  <span class="stat-label">批次数量</span>
                  <span class="stat-value">{{ selectedFlow.batchCount }}</span>
                </div>
                <div class="flow-stat">
                  <span class="stat-label">苗种数量</span>
                  <span class="stat-value">{{ selectedFlow.quantity }}万尾</span>
                </div>
                <div class="flow-stat">
                  <span class="stat-label">最新时间</span>
                  <span class="stat-value">{{ selectedFlow.lastTime }}</span>
                </div>
              </div>
              <el-button type="primary" size="small" @click="filterByFlow(selectedFlow)">筛选批次</el-button>
            </div>
          </div>
        </div>
      </div>

      <!-- 右侧列 (2份) -->
      <div class="col-right">
        <!-- 溯源数据分析卡片 - 根据内容自适应高度 -->
        <div class="tech-card trace-analysis-card">
          <div class="card-header">
            <h3>📊 溯源数据分析</h3>
            <div class="card-actions">
              <el-button size="small" type="primary" @click="exportAnalysisReport">导出报告</el-button>
            </div>
          </div>
          <div class="card-body">
            <div class="analysis-metrics">
              <div class="metric-item">
                <div class="metric-header">
                  <span class="metric-name">苗种合格率</span>
                  <span class="metric-value" :class="getMetricClass(analysisData.passRate)">{{ analysisData.passRate }}%</span>
                </div>
                <el-progress :percentage="analysisData.passRate" :color="getMetricColor(analysisData.passRate)" :show-text="false" :stroke-width="6" />
                <div class="metric-trend" :class="analysisData.passRateTrend >= 0 ? 'positive' : 'negative'">
                  {{ analysisData.passRateTrend >= 0 ? '+' : '' }}{{ analysisData.passRateTrend }}% 较上月
                </div>
              </div>
              <div class="metric-item">
                <div class="metric-header">
                  <span class="metric-name">养殖规范操作率</span>
                  <span class="metric-value" :class="getMetricClass(analysisData.standardRate)">{{ analysisData.standardRate }}%</span>
                </div>
                <el-progress :percentage="analysisData.standardRate" :color="getMetricColor(analysisData.standardRate)" :show-text="false" :stroke-width="6" />
                <div class="metric-trend" :class="analysisData.standardRateTrend >= 0 ? 'positive' : 'negative'">
                  {{ analysisData.standardRateTrend >= 0 ? '+' : '' }}{{ analysisData.standardRateTrend }}% 较上月
                </div>
              </div>
              <div class="metric-item">
                <div class="metric-header">
                  <span class="metric-name">区块链存证率</span>
                  <span class="metric-value" :class="getMetricClass(analysisData.blockchainRate)">{{ analysisData.blockchainRate }}%</span>
                </div>
                <el-progress :percentage="analysisData.blockchainRate" :color="getMetricColor(analysisData.blockchainRate)" :show-text="false" :stroke-width="6" />
              </div>
            </div>
            <div class="analysis-chart">
              <div class="chart-title">月度趋势</div>
              <div ref="analysisChartRef" class="chart-container"></div>
            </div>
            <div class="analysis-suggestions">
              <div class="suggestions-title">💡 优化建议</div>
              <div v-for="(sug, idx) in analysisSuggestions" :key="idx" class="suggestion-item">
                <span class="sug-icon">{{ sug.icon }}</span>
                <div class="sug-content">
                  <div class="sug-text">{{ sug.text }}</div>
                  <div class="sug-effect">{{ sug.effect }}</div>
                </div>
              </div>
            </div>
          </div>
        </div>

        <!-- 智能合约卡片 - 根据内容自适应高度 -->
        <div class="tech-card smart-contract-card">
          <div class="card-header">
            <h3>⚡ 智能合约</h3>
            <div class="card-actions">
              <el-tag type="success" size="small">自动执行</el-tag>
            </div>
          </div>
          <div class="card-body">
            <div class="contract-overview">
              <div class="contract-stat">
                <span class="stat-value">{{ activeContracts }}</span>
                <span class="stat-label">活跃合约</span>
              </div>
              <div class="contract-stat">
                <span class="stat-value">{{ executedContracts }}</span>
                <span class="stat-label">今日执行</span>
              </div>
            </div>
            <div class="contract-rules">
              <div class="rules-title">📋 合约规则</div>
              <div v-for="rule in contractRules" :key="rule.id" class="rule-item" :class="rule.status">
                <div class="rule-header">
                  <span class="rule-name">{{ rule.name }}</span>
                  <el-switch v-model="rule.enabled" size="small" @change="toggleContract(rule)" />
                </div>
                <div class="rule-condition">
                  <span class="condition-label">触发条件:</span>
                  <span class="condition-text">{{ rule.condition }}</span>
                </div>
                <div class="rule-action">
                  <span class="action-label">执行动作:</span>
                  <span class="action-text">{{ rule.action }}</span>
                </div>
                <div class="rule-executions" v-if="rule.lastExecution">
                  <span class="exec-label">最近执行:</span>
                  <span class="exec-time">{{ rule.lastExecution }}</span>
                  <span class="exec-count">共{{ rule.execCount }}次</span>
                </div>
              </div>
            </div>
            <div class="contract-log">
              <div class="log-title">📝 执行日志</div>
              <div v-for="log in contractLogs" :key="log.id" class="log-item">
                <div class="log-time">{{ log.time }}</div>
                <div class="log-content">
                  <span class="log-rule">{{ log.ruleName }}</span>
                  <span class="log-result" :class="log.result">{{ log.resultText }}</span>
                </div>
              </div>
            </div>
          </div>
        </div>

        <!-- 养殖记录联动卡片 - 根据内容自适应高度 -->
        <div class="tech-card breeding-link-card">
          <div class="card-header">
            <h3>🔗 养殖记录联动</h3>
            <div class="card-actions">
              <el-button size="small" type="primary" @click="syncBreedingRecords">同步记录</el-button>
            </div>
          </div>
          <div class="card-body">
            <div class="sync-status">
              <div class="status-item">
                <span class="status-label">最后同步</span>
                <span class="status-value">{{ lastSyncTime }}</span>
              </div>
              <div class="status-item">
                <span class="status-label">同步状态</span>
                <span class="status-value success">已同步</span>
              </div>
            </div>
            <div class="auto-generate">
              <div class="generate-header">
                <span class="generate-title">自动生成溯源码</span>
                <el-switch v-model="autoGenerate" active-text="开启" inactive-text="关闭" />
              </div>
              <div class="generate-desc">从养殖操作自动生成溯源码和批次信息</div>
            </div>
            <div class="recent-records">
              <div class="record-title">最近关联记录</div>
              <div v-for="record in recentBreedingRecords" :key="record.id" class="record-item">
                <div class="record-type">{{ record.type }}</div>
                <div class="record-info">
                  <span class="record-batch">{{ record.batchNo }}</span>
                  <span class="record-time">{{ record.time }}</span>
                </div>
                <el-tag size="small" :type="record.synced ? 'success' : 'info'">
                  {{ record.synced ? '已同步' : '待同步' }}
                </el-tag>
              </div>
            </div>
          </div>
        </div>
      </div>
    </div>

          <el-dialog v-model="showScanDialog" title="扫码溯源" width="500px">
      <div class="scan-dialog">
        <div class="scan-area">
          <div class="scan-frame">
            <div class="scan-line"></div>
          </div>
          <div class="scan-tip">将二维码放入框内扫描</div>
        </div>
        <div class="manual-input">
          <div class="input-label">或手动输入批次号:</div>
          <el-input v-model="manualScanCode" placeholder="输入苗种批次号" @keyup.enter="manualScan" />
        </div>
      </div>
      <template #footer>
        <el-button @click="showScanDialog = false">取消</el-button>
        <el-button type="primary" @click="manualScan">开始溯源</el-button>
      </template>
    </el-dialog>

    <el-dialog v-model="showSettingsDialog" title="溯源设置" width="600px">
      <el-form label-width="120px">
        <el-form-item label="区块链验证">
          <el-switch v-model="settings.blockchainEnabled" active-text="启用" inactive-text="禁用" />
        </el-form-item>
        <el-form-item label="自动溯源">
          <el-switch v-model="settings.autoTrace" active-text="启用" inactive-text="禁用" />
        </el-form-item>
        <el-form-item label="预警联动">
          <el-switch v-model="settings.alertLink" active-text="启用" inactive-text="禁用" />
          <div class="form-tip">从检疫预警自动触发溯源核查</div>
        </el-form-item>
        <el-form-item label="数据保存期限">
          <el-select v-model="settings.dataRetention" style="width: 200px;">
            <el-option label="3年" value="3" />
            <el-option label="5年" value="5" />
            <el-option label="10年" value="10" />
            <el-option label="永久" value="permanent" />
          </el-select>
        </el-form-item>
        <el-form-item label="自动刷新">
          <el-select v-model="settings.refreshInterval" style="width: 200px;">
            <el-option label="关闭" value="0" />
            <el-option label="30秒" value="30" />
            <el-option label="1分钟" value="60" />
            <el-option label="5分钟" value="300" />
          </el-select>
        </el-form-item>
        <el-form-item label="公众端同步">
          <el-switch v-model="settings.publicSync" active-text="启用" inactive-text="禁用" />
          <div class="form-tip">扫码溯源结果实时同步至公众端</div>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="showSettingsDialog = false">取消</el-button>
        <el-button type="primary" @click="saveSettings">保存设置</el-button>
      </template>
    </el-dialog>

    <el-dialog v-model="showDrillDialog" :title="drillTitle" width="800px">
      <div class="drill-content">
        <div class="drill-filter" v-if="drillType === 'quarantine'">
          <el-radio-group v-model="drillFilter" size="small">
            <el-radio-button label="all">全部</el-radio-button>
            <el-radio-button label="passed">合格</el-radio-button>
            <el-radio-button label="failed">不合格</el-radio-button>
          </el-radio-group>
        </div>
        <el-table :data="drillData" style="width: 100%" max-height="400">
          <el-table-column prop="batchNo" label="批次号" width="150" />
          <el-table-column prop="name" label="苗种名称" width="120" />
          <el-table-column prop="supplier" label="供应商" width="150" />
          <el-table-column prop="date" label="日期" width="120" />
          <el-table-column prop="status" label="状态" width="100">
            <template #default="{ row }">
              <el-tag :type="row.status === 'passed' ? 'success' : 'danger'" size="small">
                {{ row.status === 'passed' ? '合格' : '不合格' }}
              </el-tag>
            </template>
          </el-table-column>
          <el-table-column label="操作" width="150">
            <template #default="{ row }">
              <el-button size="small" type="primary" @click="traceBatch(row)">溯源</el-button>
              <el-button size="small" type="info" @click="viewDetail(row)">详情</el-button>
            </template>
          </el-table-column>
        </el-table>
      </div>
    </el-dialog>

    <el-dialog v-model="showAlertDetailDialog" title="预警详情" width="600px">
      <div class="alert-detail-content" v-if="currentAlert">
        <div class="alert-header">
          <el-icon class="alert-icon"><WarningFilled /></el-icon>
          <span class="alert-title">{{ currentAlert.batchName }} - 预警信息</span>
        </div>
        <div class="alert-info">
          <div class="info-row">
            <span class="info-label">预警类型:</span>
            <span class="info-value">{{ currentAlert.alertType }}</span>
          </div>
          <div class="info-row">
            <span class="info-label">预警原因:</span>
            <span class="info-value">{{ currentAlert.alertReason }}</span>
          </div>
          <div class="info-row">
            <span class="info-label">触发时间:</span>
            <span class="info-value">{{ currentAlert.alertTime }}</span>
          </div>
          <div class="info-row">
            <span class="info-label">建议措施:</span>
            <span class="info-value">{{ currentAlert.suggestion }}</span>
          </div>
        </div>
        <div class="alert-trace-link">
          <el-button type="primary" @click="traceFromAlert(currentAlert)">溯源核查</el-button>
          <el-button type="success" @click="handleAlertComplete(currentAlert)">处理完成</el-button>
        </div>
      </div>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted, onUnmounted, nextTick, watch } from 'vue'
import { 
  View, Download, Plus, Setting, Refresh, Search, Calendar, Location, Box,
  WarningFilled, CircleCheck
} from '@element-plus/icons-vue'
import { ElMessage } from 'element-plus'
import * as echarts from 'echarts'

const loading = ref(false)
const showScanDialog = ref(false)
const showSettingsDialog = ref(false)
const showDrillDialog = ref(false)
const showAlertDetailDialog = ref(false)
const scanCode = ref('')
const manualScanCode = ref('')
const scanResult = ref(null)
const selectedBatch = ref('')
const batchSearch = ref('')
const showAlertOnly = ref(false)
const selectedBatches = ref([])
const selectedNode = ref(null)
const selectedFlow = ref(null)
const currentAlert = ref(null)
const drillType = ref('')
const drillFilter = ref('all')
const heatmapFilter = ref('all')
const trendChartType = ref('batch')
const trendDateRange = ref([])
const autoGenerate = ref(true)
const lastSyncTime = ref('2025-02-24 10:30:00')
const alertFlow = ref(1)

const trendChartRef = ref(null)
const heatmapRef = ref(null)
let trendChart = null

const batchCount = ref(1258)
const batchTrend = ref(5.2)
const quarantineRate = ref(98.5)
const quarantineTrend = ref(0.8)
const supplierCount = ref(24)
const newSupplier = ref(2)
const blockchainRate = ref(100)
const blockchainTrend = ref(2.1)
const alertCount = ref(3)
const verifyCount = ref(156)
const verifyTrend = ref(12.5)
const pendingAlerts = ref(3)

const settings = reactive({
  blockchainEnabled: true,
  autoTrace: true,
  alertLink: true,
  dataRetention: '5',
  refreshInterval: '60',
  publicSync: true
})

const quickCodes = reactive([
  { label: '最新批次', value: 'MJ20250224001', type: 'primary' },
  { label: '大黄鱼苗', value: 'MJ20250223005', type: 'success' },
  { label: '检疫预警', value: 'MJ20250222008', type: 'danger' },
  { label: '加州鲈苗', value: 'MJ20250221012', type: 'warning' }
])

const batchList = reactive([
  { id: 'MJ20250224001', name: '大黄鱼苗批次-20250224' },
  { id: 'MJ20250223005', name: '加州鲈苗批次-20250223' },
  { id: 'MJ20250222008', name: '石斑鱼苗批次-20250222' }
])

const lifecycleNodes = reactive([
  {
    id: 1, icon: '🌱', title: '种苗繁育', time: '2025-07-01 08:00', location: '恒兴南沙繁育基地',
    responsible: '张明', contact: '138****1234', status: 'completed',
    description: '亲本选育、人工授精、孵化培育',
    blockchain: { hash: '0x89a4b6e3f7c2d1a0e4f8c9b6a5d3e2f1c7b8a9d6e4f3c2a1b0e9d8c7b6a5f4e3d2', timestamp: '2025-07-01 10:30:25', height: 1856324, txId: 'tx_001' }
  },
  {
    id: 2, icon: '🐟', title: '养殖过程', time: '2025-07-15 - 2025-08-20', location: '恒兴南沙养殖基地',
    responsible: '李强', contact: '139****5678', status: 'completed',
    description: '苗种培育、水质管理、投喂管理、生长监测',
    blockchain: { hash: '0x78b3a5d2e6b1c0f9d3e7a8c5b4f2e1d0c9a6b8e5f4d3c2b1a0e9f8d7c6b5a4e3', timestamp: '2025-07-15 14:20:15', height: 1857500, txId: 'tx_002' }
  },
  {
    id: 3, icon: '🏭', title: '生产加工', time: '2025-08-21 09:00', location: '太二加工中心',
    responsible: '王芳', contact: '137****9012', status: 'completed',
    description: '分拣分级、称重包装、质量检测',
    blockchain: { hash: '0x67c2b4e1d5a0b9f8c2e6d7a4b3f1e0c9b8a5d7e4f3c2b1a0e9f8d7c6b5a4e3d2', timestamp: '2025-08-21 11:45:30', height: 1861200, txId: 'tx_003' }
  },
  {
    id: 4, icon: '🚚', title: '物流运输', time: '2025-08-22 06:00', location: '冷链物流',
    responsible: '赵刚', contact: '136****3456', status: 'completed',
    description: '冷链运输、温度监控、GPS定位',
    blockchain: { hash: '0x56d1a3c0e4b9a8f7d1e5c6b3a2f0e9d8c7b4a6e5f4d3c2b1a0e9f8d7c6b5a4e3', timestamp: '2025-08-22 08:15:45', height: 1862500, txId: 'tx_004' }
  },
  {
    id: 5, icon: '🏪', title: '销售终端', time: '2025-08-23 10:00', location: '盒马鲜生广州店',
    responsible: '陈丽', contact: '135****7890', status: 'current',
    description: '上架销售、消费者扫码溯源',
    blockchain: { hash: '0x45c0b2d9f3a8b7e6c0d4b5a2f1e0d9c8b7a4f6e5d4c3b2a1e0f9d8c7b6a5e4d3', timestamp: '2025-02-23 12:30:00', height: 1863800, txId: 'tx_005' }
  }
])

const flowData = reactive([
  { id: 1, name: '恒兴惠州', x: 25, y: 35, type: 'out', status: 'normal', intensity: 8, batchCount: 45, quantity: 120, lastTime: '2025-02-24' },
  { id: 2, name: '太二河源', x: 55, y: 40, type: 'in', status: 'active', intensity: 12, batchCount: 68, quantity: 180, lastTime: '2025-02-24' },
  { id: 3, name: '太二佛山', x: 45, y: 65, type: 'in', status: 'normal', intensity: 6, batchCount: 32, quantity: 85, lastTime: '2025-02-23' },
  { id: 4, name: '恒兴南沙', x: 70, y: 30, type: 'out', status: 'warning', intensity: 10, batchCount: 28, quantity: 75, lastTime: '2025-02-22' },
  { id: 5, name: '盒马广州', x: 80, y: 55, type: 'in', status: 'normal', intensity: 5, batchCount: 15, quantity: 40, lastTime: '2025-02-24' },
  { id: 6, name: '太二肇庆', x: 35, y: 75, type: 'in', status: 'normal', intensity: 4, batchCount: 22, quantity: 60, lastTime: '2025-02-23' }
])

const flowLines = reactive([
  { path: 'M25,35 Q40,30 55,40' },
  { path: 'M70,30 Q65,35 55,40' },
  { path: 'M55,40 Q60,50 80,55' },
  { path: 'M45,65 Q50,55 55,40' },
  { path: 'M35,75 Q45,60 55,40' }
])

const batches = reactive([
  { id: 1, name: '大黄鱼苗-20250224001', date: '2025-02-24', supplier: '恒兴惠州', quantity: 50, status: 'active', isAlert: false, blockchainTime: '2025-02-24 08:30' },
  { id: 2, name: '加州鲈苗-20250223005', date: '2025-02-23', supplier: '太二河源', quantity: 35, status: 'active', isAlert: false, blockchainTime: '2025-02-23 14:20' },
  { id: 3, name: '石斑鱼苗-20250222008', date: '2025-02-22', supplier: '恒兴南沙', quantity: 28, status: 'pending', isAlert: true, blockchainTime: '2025-02-22 10:15' },
  { id: 4, name: '黄鳍鲷苗-20250221012', date: '2025-02-21', supplier: '太二佛山', quantity: 42, status: 'completed', isAlert: false, blockchainTime: '2025-02-21 16:45' },
  { id: 5, name: '海鲈苗-20250220003', date: '2025-02-20', supplier: '太二肇庆', quantity: 38, status: 'completed', isAlert: false, blockchainTime: '2025-02-20 09:00' }
])

const recentAlerts = reactive([
  { id: 1, batchName: '石斑鱼苗-20250222008', level: 'high', reason: '检疫检测异常', time: '2小时前' },
  { id: 2, batchName: '大黄鱼苗-20250219006', level: 'medium', reason: '运输温度偏高', time: '5小时前' },
  { id: 3, batchName: '加州鲈苗-20250218015', level: 'critical', reason: '存活率下降', time: '1天前' }
])

const recentBreedingRecords = reactive([
  { id: 1, type: '投喂记录', batchNo: 'MJ20250224001', time: '2025-02-24 08:00', synced: true },
  { id: 2, type: '水质检测', batchNo: 'MJ20250223005', time: '2025-02-23 15:30', synced: true },
  { id: 3, type: '生长测量', batchNo: 'MJ20250222008', time: '2025-02-22 10:00', synced: false }
])

const activeContracts = ref(5)
const executedContracts = ref(12)

const contractRules = reactive([
  { id: 1, name: '苗种准入检测', enabled: true, status: 'active', condition: '苗种检测不合格', action: '自动拒绝入塘，触发预警通知养殖户和监管端', lastExecution: '2025-02-23 14:30', execCount: 3 },
  { id: 2, name: '运输温度监控', enabled: true, status: 'active', condition: '运输温度超过阈值', action: '自动记录异常，触发温度预警', lastExecution: '2025-02-22 09:15', execCount: 2 },
  { id: 3, name: '存活率预警', enabled: true, status: 'active', condition: '存活率低于90%', action: '自动触发病害预警，同步至养殖记录', lastExecution: '2025-02-21 16:00', execCount: 1 },
  { id: 4, name: '溯源码自动生成', enabled: true, status: 'active', condition: '苗种投放完成', action: '自动生成溯源码，关联区块链存证', lastExecution: '2025-02-24 10:00', execCount: 5 },
  { id: 5, name: '检疫到期提醒', enabled: false, status: 'inactive', condition: '检疫证书即将到期', action: '自动发送续检提醒', lastExecution: null, execCount: 0 }
])

const contractLogs = reactive([
  { id: 1, time: '10:30:25', ruleName: '溯源码自动生成', result: 'success', resultText: '执行成功' },
  { id: 2, time: '09:15:00', ruleName: '运输温度监控', result: 'warning', resultText: '触发预警' },
  { id: 3, time: '08:00:00', ruleName: '苗种准入检测', result: 'success', resultText: '检测通过' }
])

const analysisData = reactive({
  passRate: 98.5,
  passRateTrend: 0.8,
  standardRate: 95.2,
  standardRateTrend: 1.5,
  blockchainRate: 100
})

const analysisSuggestions = reactive([
  { icon: '📈', text: '加强苗种检疫流程管控', effect: '预计提升合格率0.5%' },
  { icon: '📋', text: '完善养殖操作规范培训', effect: '预计提升规范率2%' },
  { icon: '🔗', text: '推广区块链存证应用', effect: '确保数据不可篡改' }
])

const analysisChartRef = ref(null)
let analysisChart = null

const filteredFlows = computed(() => {
  if (heatmapFilter.value === 'all') return flowData
  return flowData.filter(f => f.type === heatmapFilter.value)
})

const filteredBatches = computed(() => {
  let result = batches
  if (batchSearch.value) {
    const kw = batchSearch.value.toLowerCase()
    result = result.filter(b => b.name.toLowerCase().includes(kw) || b.supplier.toLowerCase().includes(kw))
  }
  if (showAlertOnly.value) {
    result = result.filter(b => b.isAlert)
  }
  return result
})

const drillTitle = computed(() => {
  const titles = { batch: '苗种批次详情', quarantine: '检疫合格率分析', alert: '预警批次列表' }
  return titles[drillType.value] || '详情'
})

const drillData = computed(() => {
  if (drillType.value === 'quarantine') {
    let data = [
      { batchNo: 'MJ20250224001', name: '大黄鱼苗', supplier: '恒兴惠州', date: '2025-02-24', status: 'passed' },
      { batchNo: 'MJ20250223005', name: '加州鲈苗', supplier: '太二河源', date: '2025-02-23', status: 'passed' },
      { batchNo: 'MJ20250222008', name: '石斑鱼苗', supplier: '恒兴南沙', date: '2025-02-22', status: 'failed' },
      { batchNo: 'MJ20250221012', name: '黄鳍鲷苗', supplier: '太二佛山', date: '2025-02-21', status: 'passed' },
      { batchNo: 'MJ20250220003', name: '海鲈苗', supplier: '太二肇庆', date: '2025-02-20', status: 'passed' }
    ]
    if (drillFilter.value === 'passed') return data.filter(d => d.status === 'passed')
    if (drillFilter.value === 'failed') return data.filter(d => d.status === 'failed')
    return data
  }
  return []
})

const getFlowColor = (status) => {
  const colors = { normal: '#00ff88', active: '#00ffff', warning: '#ffaa00', critical: '#ff4444' }
  return colors[status] || colors.normal
}

const getNodeStatusText = (status) => {
  const map = { completed: '已完成', current: '进行中', pending: '待处理' }
  return map[status] || status
}

const getBatchStatusText = (status) => {
  const map = { active: '进行中', pending: '待处理', completed: '已完成' }
  return map[status] || status
}

const selectNode = (node) => { selectedNode.value = node }
const selectFlow = (flow) => { selectedFlow.value = flow }

const toggleSelectBatch = (id) => {
  const idx = selectedBatches.value.indexOf(id)
  if (idx > -1) selectedBatches.value.splice(idx, 1)
  else selectedBatches.value.push(id)
}

const drillDown = (type) => {
  drillType.value = type
  showDrillDialog.value = true
}

const handleScan = () => {
  if (!scanCode.value.trim()) {
    ElMessage.warning('请输入或扫描苗种批次码')
    return
  }
  scanResult.value = {
    batchNo: scanCode.value,
    name: '大黄鱼苗',
    supplier: '恒兴惠州繁育基地',
    quarantineStatus: 'passed',
    quarantineText: '检疫合格',
    blockchainHash: '0x89a4b6e3f7c2d1a0e4f8c9b6a5d3e2f1c7b8a9d6e4f3c2a1b0e9d8c7b6a5f4e3d2'
  }
  ElMessage.success('溯源查询成功，区块链验证通过')
}

const manualScan = () => {
  if (!manualScanCode.value.trim()) {
    ElMessage.warning('请输入苗种批次号')
    return
  }
  scanCode.value = manualScanCode.value
  handleScan()
  showScanDialog.value = false
}

const loadLifecycle = () => {
  ElMessage.success(`已加载批次 ${selectedBatch.value} 的生命周期数据`)
}

const refreshData = () => {
  loading.value = true
  setTimeout(() => {
    loading.value = false
    ElMessage.success('数据已刷新')
  }, 1000)
}

const exportReport = () => ElMessage.success('溯源报告导出成功')
const addBatch = () => ElMessage.info('新增批次功能开发中...')
const exportLifecycle = () => ElMessage.success('溯源图谱导出成功')
const copyHash = (hash) => {
  navigator.clipboard.writeText(hash)
  ElMessage.success('哈希值已复制')
}
const verifyBlockchain = (node) => ElMessage.success(`${node.title}区块链存证验证通过`)
const filterByFlow = (flow) => ElMessage.success(`已筛选${flow.name}相关批次`)
const viewFullLifecycle = (result) => ElMessage.info(`查看${result.batchNo}完整溯源`)
const exportScanReport = (result) => ElMessage.success(`${result.batchNo}溯源报告导出成功`)
const traceBatch = (batch) => ElMessage.info(`溯源批次: ${batch.name || batch.batchNo}`)
const editBatch = (batch) => ElMessage.info(`编辑批次: ${batch.name}`)
const batchTrace = () => { ElMessage.success(`批量溯源 ${selectedBatches.value.length} 条`); selectedBatches.value = [] }
const batchExport = () => { ElMessage.success(`批量导出 ${selectedBatches.value.length} 条`); selectedBatches.value = [] }
const batchAlert = () => { ElMessage.success(`触发预警 ${selectedBatches.value.length} 条`); selectedBatches.value = [] }
const showAlertCenter = () => ElMessage.info('打开预警中心')
const handleAlert = (alert) => { currentAlert.value = { ...alert, alertType: '检疫预警', alertReason: alert.reason, alertTime: alert.time, suggestion: '建议立即进行溯源核查，关联养殖记录分析原因' }; showAlertDetailDialog.value = true }
const showAlertDetail = (batch) => { currentAlert.value = { batchName: batch.name, alertType: '检疫预警', alertReason: '检疫检测指标异常', alertTime: '2025-02-22 10:30', suggestion: '建议隔离观察，进行溯源核查' }; showAlertDetailDialog.value = true }
const traceFromAlert = (alert) => { showAlertDetailDialog.value = false; ElMessage.info(`溯源核查: ${alert.batchName}`) }
const handleAlertComplete = (alert) => { showAlertDetailDialog.value = false; ElMessage.success(`${alert.batchName}预警已处理`) }
const syncBreedingRecords = () => ElMessage.success('养殖记录同步成功')
const toggleContract = (rule) => ElMessage.success(`${rule.name}已${rule.enabled ? '启用' : '禁用'}`)
const exportAnalysisReport = () => ElMessage.success('溯源数据分析报告导出成功')
const getMetricClass = (value) => value >= 95 ? 'excellent' : value >= 80 ? 'good' : 'warning'
const getMetricColor = (value) => value >= 95 ? '#67c23a' : value >= 80 ? '#409eff' : '#e6a23c'

const initAnalysisChart = () => {
  if (!analysisChartRef.value) return
  if (analysisChart) analysisChart.dispose()
  analysisChart = echarts.init(analysisChartRef.value)
  
  const option = {
    backgroundColor: 'transparent',
    tooltip: { trigger: 'axis' },
    legend: { data: ['合格率', '规范率', '存证率'], textStyle: { color: '#a0d0ff' }, top: 0 },
    grid: { left: '3%', right: '4%', bottom: '3%', top: '20%', containLabel: true },
    xAxis: { 
      type: 'category', 
      data: ['1月', '2月', '3月', '4月', '5月', '6月'], 
      axisLine: { lineStyle: { color: '#304056' } }, 
      axisLabel: { color: '#a0d0ff', fontSize: 10 } 
    },
    yAxis: { 
      type: 'value', 
      min: 90, 
      max: 100, 
      axisLine: { lineStyle: { color: '#304056' } }, 
      axisLabel: { color: '#a0d0ff', fontSize: 10 }, 
      splitLine: { lineStyle: { color: '#304056' } } 
    },
    series: [
      { name: '合格率', type: 'line', data: [97.5, 98.0, 98.2, 98.5, 98.3, 98.5], smooth: true, lineStyle: { color: '#67c23a', width: 2 }, itemStyle: { color: '#67c23a' }, symbol: 'circle', symbolSize: 6 },
      { name: '规范率', type: 'line', data: [92.0, 93.5, 94.0, 94.5, 95.0, 95.2], smooth: true, lineStyle: { color: '#409eff', width: 2 }, itemStyle: { color: '#409eff' }, symbol: 'circle', symbolSize: 6 },
      { name: '存证率', type: 'line', data: [100, 100, 100, 100, 100, 100], smooth: true, lineStyle: { color: '#00ffff', width: 2 }, itemStyle: { color: '#00ffff' }, symbol: 'circle', symbolSize: 6 }
    ]
  }
  
  analysisChart.setOption(option)
}
const viewDetail = (row) => ElMessage.info(`查看详情: ${row.batchNo}`)
const saveSettings = () => { showSettingsDialog.value = false; ElMessage.success('溯源设置已保存') }

const initTrendChart = () => {
  if (!trendChartRef.value) return
  if (trendChart) trendChart.dispose()
  trendChart = echarts.init(trendChartRef.value)
  
  let option = {}
  
  if (trendChartType.value === 'batch') {
    option = {
      backgroundColor: 'transparent',
      tooltip: { trigger: 'axis' },
      legend: { data: ['批次数量', '新增批次'], textStyle: { color: '#a0d0ff' }, top: 0 },
      grid: { left: '3%', right: '4%', bottom: '3%', top: '15%', containLabel: true },
      xAxis: { type: 'category', data: ['1月', '2月', '3月', '4月', '5月', '6月'], axisLine: { lineStyle: { color: '#304056' } }, axisLabel: { color: '#a0d0ff' } },
      yAxis: { type: 'value', name: '数量', axisLine: { lineStyle: { color: '#304056' } }, axisLabel: { color: '#a0d0ff' }, splitLine: { lineStyle: { color: '#304056' } } },
      series: [
        { name: '批次数量', type: 'line', data: [180, 195, 210, 225, 240, 258], smooth: true, lineStyle: { color: '#00ffff', width: 3 }, itemStyle: { color: '#00ffff' }, areaStyle: { color: { type: 'linear', x: 0, y: 0, x2: 0, y2: 1, colorStops: [{ offset: 0, color: 'rgba(0,255,255,0.3)' }, { offset: 1, color: 'rgba(0,255,255,0)' }] } } },
        { name: '新增批次', type: 'bar', data: [15, 18, 22, 20, 25, 28], itemStyle: { color: '#409eff', borderRadius: [4, 4, 0, 0] } }
      ]
    }
  } else if (trendChartType.value === 'quarantine') {
    option = {
      backgroundColor: 'transparent',
      tooltip: { trigger: 'axis' },
      legend: { data: ['合格率', '不合格批次'], textStyle: { color: '#a0d0ff' }, top: 0 },
      grid: { left: '3%', right: '4%', bottom: '3%', top: '15%', containLabel: true },
      xAxis: { type: 'category', data: ['1月', '2月', '3月', '4月', '5月', '6月'], axisLine: { lineStyle: { color: '#304056' } }, axisLabel: { color: '#a0d0ff' } },
      yAxis: [
        { type: 'value', name: '合格率(%)', axisLine: { lineStyle: { color: '#304056' } }, axisLabel: { color: '#a0d0ff' }, splitLine: { lineStyle: { color: '#304056' } } },
        { type: 'value', name: '不合格数', axisLine: { lineStyle: { color: '#304056' } }, axisLabel: { color: '#a0d0ff' } }
      ],
      series: [
        { name: '合格率', type: 'line', data: [97.5, 98.0, 98.2, 98.5, 98.3, 98.5], smooth: true, lineStyle: { color: '#67c23a', width: 3 }, itemStyle: { color: '#67c23a' } },
        { name: '不合格批次', type: 'bar', yAxisIndex: 1, data: [5, 4, 4, 3, 4, 3], itemStyle: { color: '#f56c6c', borderRadius: [4, 4, 0, 0] } }
      ]
    }
  } else {
    option = {
      backgroundColor: 'transparent',
      tooltip: { trigger: 'item' },
      legend: { textStyle: { color: '#a0d0ff' }, top: 0 },
      series: [{
        name: '来源分布',
        type: 'pie',
        radius: ['40%', '70%'],
        center: ['50%', '55%'],
        data: [
          { value: 45, name: '恒兴惠州', itemStyle: { color: '#00ffff' } },
          { value: 25, name: '太二河源', itemStyle: { color: '#67c23a' } },
          { value: 15, name: '恒兴南沙', itemStyle: { color: '#409eff' } },
          { value: 10, name: '太二佛山', itemStyle: { color: '#e6a23c' } },
          { value: 5, name: '其他', itemStyle: { color: '#909399' } }
        ],
        label: { color: '#a0d0ff' },
        emphasis: { itemStyle: { shadowBlur: 10, shadowOffsetX: 0, shadowColor: 'rgba(0, 0, 0, 0.5)' } }
      }]
    }
  }
  
  trendChart.setOption(option)
}

watch(trendChartType, () => {
  nextTick(() => initTrendChart())
})

onMounted(() => {
  nextTick(() => {
    initTrendChart()
    initAnalysisChart()
  })
  selectedBatch.value = batchList[0]?.id || ''
})

onUnmounted(() => {
  if (trendChart) trendChart.dispose()
  if (analysisChart) analysisChart.dispose()
})
</script>

<style scoped>
.seed-trace-page {
  background: transparent;
  height: 100vh;
  display: flex;
  flex-direction: column;
  background: linear-gradient(135deg, #0a1628 0%, #1a2a4a 50%, #0d1f3c 100%);
  padding: 10px;
  color: #e0e6ed;
  overflow: hidden;
}

/* ===== 压缩的头部 ===== */
.page-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 8px 12px;
  background: linear-gradient(135deg, rgba(26, 42, 74, 0.9) 0%, rgba(13, 31, 60, 0.95) 100%);
  border-radius: 8px;
  border: 1px solid rgba(64, 158, 255, 0.2);
  flex-shrink: 0;
  margin-bottom: 10px;
}

.header-content {
  display: flex;
  flex-direction: column;
  gap: 2px;
}

.page-title {
  font-size: 18px;
  font-weight: 700;
  color: #fff;
  margin: 0;
}

.page-subtitle {
  font-size: 10px;
  color: #8a9bb5;
  margin: 0;
}

.header-actions {
  display: flex;
  gap: 6px;
}

.header-actions :deep(.el-button) {
  padding: 6px 10px;
  height: 28px;
  font-size: 12px;
}

/* ===== 压缩的指标卡片 ===== */
.stats-grid {
  display: grid;
  grid-template-columns: repeat(6, 1fr);
  gap: 8px;
  flex-shrink: 0;
  margin-bottom: 10px;
}

.stat-item {
  position: relative;
  padding: 8px;
  background: linear-gradient(135deg, rgba(26, 42, 74, 0.8) 0%, rgba(13, 31, 60, 0.9) 100%);
  border-radius: 6px;
  border: 1px solid rgba(64, 158, 255, 0.15);
  display: flex;
  align-items: center;
  gap: 8px;
  min-height: 56px;
  cursor: pointer;
  transition: all 0.2s;
}

.stat-item:hover {
  transform: translateY(-2px);
}

.stat-icon {
  font-size: 22px;
  width: 36px;
  height: 36px;
  display: flex;
  align-items: center;
  justify-content: center;
  background: rgba(64, 158, 255, 0.15);
  border-radius: 6px;
}

.stat-value {
  font-size: 18px;
  font-weight: 700;
  color: #fff;
  line-height: 1.2;
}

.stat-label {
  font-size: 10px;
  color: #8a9bb5;
}

.stat-trend {
  font-size: 10px;
  padding: 2px 6px;
  border-radius: 10px;
  white-space: nowrap;
}

.stat-trend.positive {
  background: rgba(103, 194, 58, 0.2);
  color: #67c23a;
}

.stat-trend.negative {
  background: rgba(245, 108, 108, 0.2);
  color: #f56c6c;
}

.stat-trend.neutral {
  background: rgba(144, 147, 153, 0.2);
  color: #909399;
}

.stat-drill {
  font-size: 9px;
  color: rgba(160, 208, 255, 0.6);
  margin-left: auto;
  white-space: nowrap;
}

.batch-stat { border-left: 3px solid #00ff88; }
.quarantine-stat { border-left: 3px solid #409eff; }
.supplier-stat { border-left: 3px solid #e6a23c; }
.blockchain-stat { border-left: 3px solid #9b59b6; }
.alert-stat { border-left: 3px solid #606266; }
.alert-stat.warning { border-left: 3px solid #f56c6c; }
.verify-stat { border-left: 3px solid #3498db; }

/* ===== 三列布局：左:中:右 = 2:5:2 ===== */
.three-col-layout {
  flex: 1;
  display: grid;
  grid-template-columns: 2fr 5fr 2fr;
  gap: 10px;
  min-height: 0;
  overflow: hidden;
}

/* 列通用样式 */
.col-left,
.col-center,
.col-right {
  min-width: 0;
  min-height: 0;
  overflow: hidden;
  display: flex;
  flex-direction: column;
  gap: 10px;
}

/* ===== 卡片通用样式 ===== */
.tech-card {
  background: linear-gradient(135deg, rgba(26, 42, 74, 0.8) 0%, rgba(13, 31, 60, 0.9) 100%);
  border-radius: 8px;
  border: 1px solid rgba(64, 158, 255, 0.15);
  overflow: hidden;
  display: flex;
  flex-direction: column;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 8px 10px;
  border-bottom: 1px solid rgba(64, 158, 255, 0.1);
  background: rgba(0, 0, 0, 0.2);
  flex-shrink: 0;
}

.card-header h3 {
  margin: 0;
  font-size: 13px;
  font-weight: 600;
  color: #fff;
  display: flex;
  align-items: center;
  gap: 4px;
}

.card-actions {
  display: flex;
  gap: 6px;
  align-items: center;
}

.card-body {
  padding: 12px;
  flex: 1;
  min-height: 0;
  overflow-y: auto;
}

/* ===== 左侧：扫码溯源卡片 ===== */
.scan-card .card-body {
  padding: 15px;
}

.scan-input {
  margin-bottom: 15px;
}

.quick-codes {
  display: flex;
  align-items: center;
  gap: 8px;
  flex-wrap: wrap;
  margin-bottom: 15px;
}

.quick-label {
  font-size: 12px;
  color: rgba(160, 208, 255, 0.7);
}

.quick-tag {
  cursor: pointer;
}

.scan-result {
  background: rgba(10, 30, 60, 0.8);
  border-radius: 8px;
  padding: 15px;
  border: 1px solid rgba(103, 194, 58, 0.3);
}

.result-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 15px;
}

.result-title {
  font-size: 14px;
  font-weight: 600;
  color: #00ffff;
}

.result-info .info-row {
  display: flex;
  justify-content: space-between;
  margin-bottom: 8px;
  font-size: 12px;
}

.result-blockchain {
  background: rgba(103, 194, 58, 0.1);
  border-radius: 6px;
  padding: 10px;
  margin: 15px 0;
}

.blockchain-verified {
  display: flex;
  align-items: center;
  gap: 8px;
  color: #67c23a;
  font-size: 13px;
}

.verify-icon {
  font-size: 16px;
}

.blockchain-hash {
  font-family: monospace;
  font-size: 10px;
  color: rgba(160, 208, 255, 0.6);
  margin-top: 5px;
  word-break: break-all;
}

.result-actions {
  display: flex;
  gap: 10px;
}

/* ===== 左侧：批次列表卡片 ===== */
.batch-list-card .card-body {
  padding: 15px;
  max-height: 400px;
  overflow-y: auto;
}

.batch-actions {
  display: flex;
  align-items: center;
  gap: 10px;
  padding: 10px;
  background: rgba(0, 255, 255, 0.1);
  border-radius: 6px;
  margin-bottom: 15px;
}

.selected-count {
  font-size: 12px;
  color: #00ffff;
}

.batch-list {
  display: flex;
  flex-direction: column;
  gap: 10px;
}

.batch-item {
  display: flex;
  align-items: center;
  gap: 10px;
  background: rgba(10, 30, 60, 0.5);
  border-radius: 8px;
  padding: 12px;
  border: 1px solid rgba(0, 150, 255, 0.2);
  cursor: pointer;
  transition: all 0.3s;
}

.batch-item:hover {
  border-color: rgba(0, 255, 255, 0.5);
}

.batch-item.selected {
  border-color: #00ffff;
  background: rgba(0, 255, 255, 0.1);
}

.batch-item.alert {
  border-color: rgba(245, 108, 108, 0.5);
}

.batch-checkbox {
  flex-shrink: 0;
}

.batch-content {
  flex: 1;
  min-width: 0;
}

.batch-header {
  display: flex;
  align-items: center;
  gap: 8px;
  margin-bottom: 5px;
}

.batch-name {
  font-size: 13px;
  font-weight: 600;
  color: #e0f7ff;
}

.batch-status {
  font-size: 10px;
  padding: 2px 6px;
  border-radius: 8px;
}

.batch-status.active { background: rgba(64, 158, 255, 0.2); color: #409eff; }
.batch-status.pending { background: rgba(230, 162, 60, 0.2); color: #e6a23c; }
.batch-status.completed { background: rgba(103, 194, 58, 0.2); color: #67c23a; }

.batch-alert {
  display: flex;
  align-items: center;
  gap: 3px;
  font-size: 11px;
  color: #f56c6c;
  cursor: pointer;
}

.batch-details {
  display: flex;
  gap: 15px;
  margin-bottom: 5px;
}

.batch-details .detail {
  display: flex;
  align-items: center;
  gap: 3px;
  font-size: 11px;
  color: rgba(160, 208, 255, 0.7);
}

.batch-blockchain {
  display: flex;
  align-items: center;
  gap: 5px;
  font-size: 10px;
  color: rgba(160, 208, 255, 0.6);
}

.blockchain-status {
  color: #00ffff;
}

.batch-actions-single {
  display: flex;
  flex-direction: column;
  gap: 5px;
}

/* ===== 左侧：预警联动卡片 ===== */
.alert-link-card .card-body {
  padding: 15px;
}

.alert-flow {
  display: flex;
  align-items: center;
  justify-content: center;
  margin-bottom: 15px;
  padding: 10px;
  background: rgba(10, 30, 60, 0.5);
  border-radius: 8px;
}

.alert-flow .flow-step {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 5px;
  opacity: 0.5;
}

.alert-flow .flow-step.active {
  opacity: 1;
}

.alert-flow .step-icon {
  font-size: 20px;
}

.alert-flow .step-label {
  font-size: 10px;
  color: rgba(160, 208, 255, 0.7);
}

.alert-flow .flow-line {
  width: 30px;
  height: 2px;
  background: #304056;
  margin: 0 5px;
}

.alert-flow .flow-line.active {
  background: #00ffff;
}

.recent-alerts .alert-title {
  font-size: 12px;
  color: #a0d0ff;
  margin-bottom: 10px;
}

.alert-item {
  display: flex;
  align-items: center;
  gap: 10px;
  padding: 10px;
  background: rgba(10, 30, 60, 0.5);
  border-radius: 6px;
  margin-bottom: 8px;
  cursor: pointer;
  transition: all 0.3s;
}

.alert-item:hover {
  background: rgba(10, 30, 60, 0.8);
}

.alert-item.critical { border-left: 3px solid #ff4444; }
.alert-item.high { border-left: 3px solid #ffaa00; }
.alert-item.medium { border-left: 3px solid #ffff00; }

.alert-item .alert-icon {
  font-size: 16px;
}

.alert-item .alert-content {
  flex: 1;
}

.alert-item .alert-name {
  font-size: 12px;
  color: #e0f7ff;
  margin-bottom: 2px;
}

.alert-item .alert-reason {
  font-size: 10px;
  color: rgba(160, 208, 255, 0.7);
}

.alert-item .alert-time {
  font-size: 10px;
  color: rgba(160, 208, 255, 0.5);
}

/* ===== 中间：生命周期图谱卡片 ===== */
.lifecycle-card .card-body {
  padding: 15px;
  height: calc(100% - 45px);
  overflow-y: auto;
}

.lifecycle-flow {
  display: flex;
  flex-wrap: wrap;
  gap: 15px;
  margin-bottom: 20px;
}

.lifecycle-node {
  position: relative;
  background: rgba(10, 30, 60, 0.5);
  border-radius: 12px;
  padding: 15px;
  min-width: 160px;
  border: 1px solid rgba(0, 150, 255, 0.3);
  cursor: pointer;
  transition: all 0.3s;
}

.lifecycle-node:hover, .lifecycle-node.active {
  border-color: #00ffff;
  box-shadow: 0 0 20px rgba(0, 255, 255, 0.3);
}

.lifecycle-node.completed { border-left: 3px solid #67c23a; }
.lifecycle-node.current { border-left: 3px solid #e6a23c; }
.lifecycle-node.pending { border-left: 3px solid #909399; }

.node-connector {
  position: absolute;
  right: -20px;
  top: 50%;
  transform: translateY(-50%);
  display: flex;
  align-items: center;
  width: 20px;
}

.connector-line {
  width: 10px;
  height: 2px;
  background: #304056;
}

.connector-arrow {
  color: #304056;
  font-size: 10px;
}

.node-connector.completed .connector-line,
.node-connector.completed .connector-arrow { 
  color: #00ffff; 
  background: #00ffff;
}

.node-icon {
  font-size: 24px;
  margin-bottom: 8px;
}

.node-title {
  font-size: 14px;
  font-weight: 600;
  color: #e0f7ff;
  margin-bottom: 5px;
}

.node-time, .node-location, .node-responsible {
  font-size: 11px;
  color: rgba(160, 208, 255, 0.7);
  margin-bottom: 3px;
}

.node-status {
  display: inline-block;
  font-size: 10px;
  padding: 2px 8px;
  border-radius: 10px;
  margin-top: 5px;
}

.node-status.completed { background: rgba(103, 194, 58, 0.2); color: #67c23a; }
.node-status.current { background: rgba(230, 162, 60, 0.2); color: #e6a23c; }
.node-status.pending { background: rgba(144, 147, 153, 0.2); color: #909399; }

.node-blockchain {
  margin-top: 10px;
  padding-top: 10px;
  border-top: 1px solid rgba(0, 150, 255, 0.2);
}

.blockchain-badge {
  display: flex;
  align-items: center;
  gap: 5px;
  font-size: 11px;
  color: #00ffff;
}

.blockchain-hash {
  font-size: 9px;
  color: rgba(160, 208, 255, 0.5);
  margin-top: 3px;
  font-family: monospace;
}

.node-detail {
  background: rgba(10, 30, 60, 0.8);
  border-radius: 12px;
  padding: 20px;
  border: 1px solid rgba(0, 255, 255, 0.3);
}

.detail-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 15px;
}

.detail-title {
  font-size: 16px;
  font-weight: 600;
  color: #00ffff;
}

.detail-grid {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 10px;
  margin-bottom: 15px;
}

.detail-item {
  display: flex;
  gap: 8px;
}

.detail-item.full-width {
  grid-column: span 2;
}

.detail-label {
  color: rgba(160, 208, 255, 0.7);
  font-size: 12px;
}

.detail-value {
  color: #e0f7ff;
  font-size: 12px;
}

.blockchain-detail {
  background: rgba(0, 255, 255, 0.1);
  border-radius: 8px;
  padding: 15px;
}

.blockchain-title {
  font-size: 14px;
  color: #00ffff;
  margin-bottom: 10px;
}

.blockchain-info .info-row {
  display: flex;
  align-items: center;
  gap: 10px;
  margin-bottom: 8px;
}

.info-label {
  color: rgba(160, 208, 255, 0.7);
  font-size: 12px;
  min-width: 70px;
}

.info-value {
  color: #e0f7ff;
  font-size: 12px;
}

.info-value.hash {
  font-family: monospace;
  font-size: 10px;
  word-break: break-all;
}

/* ===== 中间：流向热力图卡片 ===== */
.heatmap-card .card-body {
  padding: 15px;
  height: calc(100% - 45px);
  overflow-y: auto;
}

.heatmap-container {
  position: relative;
  height: 200px;
  background: rgba(10, 30, 60, 0.5);
  border-radius: 8px;
  overflow: hidden;
}

.map-grid-overlay {
  position: absolute;
  inset: 0;
  background-image: 
    linear-gradient(rgba(0, 150, 255, 0.1) 1px, transparent 1px),
    linear-gradient(90deg, rgba(0, 150, 255, 0.1) 1px, transparent 1px);
  background-size: 20px 20px;
}

.heatmap-svg {
  position: absolute;
  inset: 0;
  width: 100%;
  height: 100%;
}

.heatmap-circle {
  cursor: pointer;
  transition: all 0.3s;
}

.heatmap-circle:hover {
  opacity: 1 !important;
}

.flow-line {
  opacity: 0.5;
  animation: flowDash 2s linear infinite;
}

@keyframes flowDash {
  to { stroke-dashoffset: -6; }
}

.flow-marker {
  position: absolute;
  transform: translate(-50%, -50%);
  cursor: pointer;
  transition: all 0.3s;
}

.flow-marker:hover, .flow-marker.selected {
  transform: translate(-50%, -50%) scale(1.2);
}

.marker-dot {
  width: 30px;
  height: 30px;
  border-radius: 50%;
  background: rgba(0, 100, 200, 0.5);
  display: flex;
  align-items: center;
  justify-content: center;
  border: 2px solid #00ffff;
}

.marker-icon {
  font-size: 14px;
}

.marker-pulse {
  position: absolute;
  inset: -5px;
  border-radius: 50%;
  border: 2px solid #00ffff;
  animation: pulse 2s infinite;
}

@keyframes pulse {
  0% { transform: scale(1); opacity: 1; }
  100% { transform: scale(1.5); opacity: 0; }
}

.marker-label {
  position: absolute;
  top: 35px;
  left: 50%;
  transform: translateX(-50%);
  font-size: 10px;
  color: #e0f7ff;
  white-space: nowrap;
  background: rgba(0, 30, 60, 0.8);
  padding: 2px 6px;
  border-radius: 4px;
}

.heatmap-legend {
  display: flex;
  justify-content: space-between;
  margin-top: 15px;
  padding-top: 15px;
  border-top: 1px solid rgba(0, 150, 255, 0.2);
}

.legend-section {
  flex: 1;
}

.legend-title {
  font-size: 12px;
  color: #a0d0ff;
  margin-bottom: 8px;
}

.legend-bar {
  display: flex;
  height: 8px;
  border-radius: 4px;
  overflow: hidden;
}

.bar-segment {
  flex: 1;
}

.bar-segment.normal { background: #00ff88; }
.bar-segment.active { background: #00ffff; }
.bar-segment.warning { background: #ffaa00; }
.bar-segment.critical { background: #ff4444; }

.legend-labels {
  display: flex;
  justify-content: space-between;
  font-size: 10px;
  color: rgba(160, 208, 255, 0.7);
  margin-top: 5px;
}

.legend-types {
  display: flex;
  gap: 15px;
}

.type-item {
  display: flex;
  align-items: center;
  gap: 5px;
  font-size: 12px;
  color: #a0d0ff;
}

.flow-detail {
  background: rgba(10, 30, 60, 0.8);
  border-radius: 8px;
  padding: 15px;
  margin-top: 15px;
}

.flow-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 10px;
}

.flow-name {
  font-size: 14px;
  font-weight: 600;
  color: #00ffff;
}

.flow-stats {
  display: flex;
  gap: 20px;
  margin-bottom: 10px;
}

.flow-stat {
  text-align: center;
}

.flow-stat .stat-label {
  font-size: 11px;
  color: rgba(160, 208, 255, 0.7);
}

.flow-stat .stat-value {
  font-size: 14px;
  color: #e0f7ff;
  font-weight: 600;
}

/* ===== 右侧：溯源数据分析卡片 ===== */
.trace-analysis-card .card-body {
  padding: 15px;
}

.analysis-metrics {
  margin-bottom: 15px;
}

.metric-item {
  margin-bottom: 12px;
}

.metric-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 6px;
}

.metric-name {
  font-size: 12px;
  color: #a0d0ff;
}

.metric-value {
  font-size: 14px;
  font-weight: 600;
}

.metric-value.excellent { color: #67c23a; }
.metric-value.good { color: #409eff; }
.metric-value.warning { color: #e6a23c; }

.metric-trend {
  font-size: 10px;
  margin-top: 4px;
}

.metric-trend.positive { color: #67c23a; }
.metric-trend.negative { color: #f56c6c; }

.analysis-chart {
  margin-bottom: 15px;
}

.chart-title {
  font-size: 12px;
  color: #a0d0ff;
  margin-bottom: 8px;
}

.chart-container {
  height: 120px;
}

.analysis-suggestions {
  background: rgba(10, 30, 60, 0.5);
  border-radius: 8px;
  padding: 12px;
}

.suggestions-title {
  font-size: 12px;
  color: #a0d0ff;
  margin-bottom: 10px;
}

.suggestion-item {
  display: flex;
  align-items: flex-start;
  gap: 10px;
  margin-bottom: 8px;
}

.suggestion-item:last-child {
  margin-bottom: 0;
}

.sug-icon {
  font-size: 16px;
}

.sug-content {
  flex: 1;
}

.sug-text {
  font-size: 11px;
  color: #e0f7ff;
}

.sug-effect {
  font-size: 10px;
  color: rgba(160, 208, 255, 0.6);
  margin-top: 2px;
}

/* ===== 右侧：智能合约卡片 ===== */
.smart-contract-card .card-body {
  padding: 15px;
}

.contract-overview {
  display: flex;
  gap: 20px;
  margin-bottom: 15px;
}

.contract-stat {
  flex: 1;
  text-align: center;
  padding: 10px;
  background: rgba(10, 30, 60, 0.5);
  border-radius: 8px;
}

.contract-stat .stat-value {
  font-size: 24px;
  font-weight: 700;
  color: #00ffff;
  display: block;
}

.contract-stat .stat-label {
  font-size: 11px;
  color: rgba(160, 208, 255, 0.7);
}

.contract-rules {
  margin-bottom: 15px;
}

.rules-title {
  font-size: 12px;
  color: #a0d0ff;
  margin-bottom: 10px;
}

.rule-item {
  background: rgba(10, 30, 60, 0.5);
  border-radius: 8px;
  padding: 12px;
  margin-bottom: 8px;
  border-left: 3px solid #67c23a;
}

.rule-item.inactive {
  border-left-color: #909399;
  opacity: 0.6;
}

.rule-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 8px;
}

.rule-name {
  font-size: 13px;
  font-weight: 600;
  color: #e0f7ff;
}

.rule-condition, .rule-action {
  font-size: 11px;
  margin-bottom: 4px;
}

.condition-label, .action-label, .exec-label {
  color: rgba(160, 208, 255, 0.6);
}

.condition-text, .action-text {
  color: #a0d0ff;
}

.rule-executions {
  font-size: 10px;
  color: rgba(160, 208, 255, 0.5);
  margin-top: 6px;
  padding-top: 6px;
  border-top: 1px solid rgba(0, 150, 255, 0.2);
}

.exec-time {
  margin-left: 5px;
}

.exec-count {
  margin-left: 10px;
  color: #00ffff;
}

.contract-log {
  background: rgba(10, 30, 60, 0.3);
  border-radius: 8px;
  padding: 10px;
}

.log-title {
  font-size: 12px;
  color: #a0d0ff;
  margin-bottom: 8px;
}

.log-item {
  display: flex;
  align-items: center;
  gap: 10px;
  padding: 6px 0;
  border-bottom: 1px solid rgba(0, 150, 255, 0.1);
}

.log-item:last-child {
  border-bottom: none;
}

.log-time {
  font-size: 10px;
  color: rgba(160, 208, 255, 0.5);
  min-width: 50px;
}

.log-content {
  flex: 1;
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.log-rule {
  font-size: 11px;
  color: #e0f7ff;
}

.log-result {
  font-size: 10px;
  padding: 2px 6px;
  border-radius: 4px;
}

.log-result.success {
  background: rgba(103, 194, 58, 0.2);
  color: #67c23a;
}

.log-result.warning {
  background: rgba(230, 162, 60, 0.2);
  color: #e6a23c;
}

/* ===== 右侧：养殖记录联动卡片 ===== */
.breeding-link-card .card-body {
  padding: 15px;
}

.sync-status {
  display: flex;
  gap: 20px;
  margin-bottom: 15px;
}

.sync-status .status-item {
  display: flex;
  flex-direction: column;
  gap: 3px;
}

.sync-status .status-label {
  font-size: 11px;
  color: rgba(160, 208, 255, 0.7);
}

.sync-status .status-value {
  font-size: 13px;
  color: #e0f7ff;
}

.sync-status .status-value.success {
  color: #67c23a;
}

.auto-generate {
  background: rgba(10, 30, 60, 0.5);
  border-radius: 8px;
  padding: 12px;
  margin-bottom: 15px;
}

.generate-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 5px;
}

.generate-title {
  font-size: 13px;
  color: #e0f7ff;
}

.generate-desc {
  font-size: 11px;
  color: rgba(160, 208, 255, 0.6);
}

.recent-records .record-title {
  font-size: 12px;
  color: #a0d0ff;
  margin-bottom: 10px;
}

.record-item {
  display: flex;
  align-items: center;
  gap: 10px;
  padding: 8px;
  background: rgba(10, 30, 60, 0.3);
  border-radius: 6px;
  margin-bottom: 6px;
}

.record-type {
  font-size: 11px;
  color: #00ffff;
  min-width: 60px;
}

.record-info {
  flex: 1;
  display: flex;
  flex-direction: column;
  gap: 2px;
}

.record-batch {
  font-size: 11px;
  color: #e0f7ff;
}

.record-time {
  font-size: 10px;
  color: rgba(160, 208, 255, 0.6);
}

/* ===== 弹窗样式（保留原有） ===== */
/* ... 原有的弹窗样式保持不变 ... */

/* ===== Element UI 覆盖样式 ===== */
:deep(.el-select) {
  --el-select-border-color-hover: rgba(64, 158, 255, 0.5);
}

:deep(.el-input__wrapper) {
  background: rgba(0, 0, 0, 0.3);
  border: 1px solid rgba(64, 158, 255, 0.2);
  box-shadow: none;
  padding: 0 6px;
}

:deep(.el-input__inner) {
  color: #fff;
  font-size: 12px;
  height: 30px;
}

:deep(.el-select .el-input__inner) {
  color: #fff;
}

:deep(.el-button--primary) {
  background: linear-gradient(135deg, #409eff, #337ecc);
  border-color: #409eff;
  font-size: 11px;
  padding: 5px 10px;
  height: 26px;
}

:deep(.el-button--small) {
  font-size: 11px;
  padding: 5px 10px;
  height: 26px;
}

:deep(.el-button.is-circle) {
  padding: 5px;
  width: 26px;
}

:deep(.el-tag) {
  font-size: 10px;
  padding: 0 6px;
  height: 20px;
  line-height: 20px;
}

:deep(.el-tag--small) {
  font-size: 9px;
  padding: 0 4px;
  height: 18px;
  line-height: 18px;
}

:deep(.el-progress__text) {
  color: #a0d0ff;
  font-size: 11px !important;
}

:deep(.el-checkbox__label) {
  color: #8a9bb5;
  font-size: 11px;
}

:deep(.el-checkbox__inner) {
  width: 14px;
  height: 14px;
}

:deep(.el-badge__content) {
  font-size: 10px;
  height: 16px;
  line-height: 16px;
  padding: 0 6px;
}

/* ===== 滚动条样式 ===== */
::-webkit-scrollbar {
  width: 4px;
  height: 4px;
}

::-webkit-scrollbar-track {
  background: rgba(0, 0, 0, 0.2);
}

::-webkit-scrollbar-thumb {
  background: rgba(64, 158, 255, 0.3);
  border-radius: 4px;
}

::-webkit-scrollbar-thumb:hover {
  background: rgba(64, 158, 255, 0.5);
}

/* ===== 响应式 ===== */
@media (max-width: 1400px) {
  .stats-grid {
    grid-template-columns: repeat(3, 1fr);
  }
  
  .three-col-layout {
    grid-template-columns: 2fr 4.5fr 2fr;
  }
}

@media (max-width: 1200px) {
  .three-col-layout {
    grid-template-columns: 1fr;
    overflow-y: auto;
    gap: 10px;
  }
  
  .col-left,
  .col-center,
  .col-right {
    height: auto;
    min-height: 400px;
  }
  
  .col-center {
    order: -1;
  }
}
</style>
