<template>
  <div class="page-container product-grade-page">
    <div class="page-header">
      <div class="header-content">
        <h1 class="page-title">产品智能分级</h1>
        <p class="page-subtitle">AI视觉识别 · 精准分级 · 全程追溯 · 闭环管理</p>
      </div>
      <div class="header-actions">
        <el-button type="primary" :icon="Plus" @click="startGrade">开始分级</el-button>
        <el-button type="success" :icon="Download" @click="batchExport">批量导出</el-button>
        <el-button type="warning" :icon="Printer" @click="batchPrint">批量打印标签</el-button>
        <el-button type="info" :icon="Setting" @click="showSettingsDialog = true">分级设置</el-button>
        <el-button :icon="Refresh" @click="refreshData" :loading="loading">刷新</el-button>
      </div>
    </div>

    <div class="stats-grid">
      <div class="stat-item premium-stat" @click="drillDown('premium')">
        <div class="stat-icon">🥇</div>
        <div class="stat-value">{{ premiumCount }}</div>
        <div class="stat-label">特级产品</div>
        <div class="stat-trend positive">+{{ premiumTrend }}%</div>
        <div class="stat-drill">点击下钻分析</div>
      </div>
      <div class="stat-item accuracy-stat" @click="drillDown('accuracy')">
        <div class="stat-icon">🎯</div>
        <div class="stat-value">{{ accuracyRate }}%</div>
        <div class="stat-label">分级准确率</div>
        <div class="stat-trend positive">+{{ accuracyTrend }}%</div>
        <div class="stat-drill">点击查看异常</div>
      </div>
      <div class="stat-item label-stat" @click="drillDown('label')">
        <div class="stat-icon">🏷️</div>
        <div class="stat-value">{{ labelRate }}%</div>
        <div class="stat-label">标签生成率</div>
        <div class="stat-trend positive">+{{ labelTrend }}%</div>
        <div class="stat-drill">点击管理标签</div>
      </div>
      <div class="stat-item cert-stat" @click="drillDown('cert')">
        <div class="stat-icon">✅</div>
        <div class="stat-value">{{ certRate }}%</div>
        <div class="stat-label">认证通过率</div>
        <div class="stat-trend positive">+{{ certTrend }}%</div>
        <div class="stat-drill">点击查看详情</div>
      </div>
      <div class="stat-item ai-stat" @click="drillDown('ai')">
        <div class="stat-icon">🤖</div>
        <div class="stat-value">{{ aiEfficiency }}%</div>
        <div class="stat-label">AI效率提升</div>
        <div class="stat-trend positive">+{{ aiTrend }}%</div>
        <div class="stat-drill">点击查看成效</div>
      </div>
      <div class="stat-item trace-stat" @click="drillDown('trace')">
        <div class="stat-icon">🔗</div>
        <div class="stat-value">{{ traceRate }}%</div>
        <div class="stat-label">溯源关联率</div>
        <div class="stat-trend positive">+{{ traceTrend }}%</div>
        <div class="stat-drill">点击追溯链路</div>
      </div>
    </div>

    <div class="main-content-grid">
      <div class="left-section">
        <div class="tech-card ai-basis-card">
          <div class="card-header">
            <h3>🔬 AI 分级依据</h3>
            <div class="card-actions">
              <el-select v-model="selectedBatch" size="small" style="width: 160px;" @change="loadAIBasis">
                <el-option v-for="batch in batches" :key="batch.id" :label="batch.name" :value="batch.id" />
              </el-select>
              <el-button size="small" type="primary" :icon="View" @click="viewAIImage">查看AI影像</el-button>
            </div>
          </div>
          <div class="card-body">
            <div class="ai-basis-grid">
              <div class="basis-item size-item">
                <div class="basis-header">
                  <span class="basis-icon">📏</span>
                  <span class="basis-name">鱼体大小</span>
                  <span class="basis-score" :class="aiBasis.size.level">{{ aiBasis.size.score }}分</span>
                </div>
                <div class="basis-detail">
                  <div class="detail-row">
                    <span class="detail-label">体长</span>
                    <span class="detail-value">{{ aiBasis.size.length }}cm</span>
                    <span class="detail-standard">标准: 28-35cm</span>
                  </div>
                  <div class="detail-row">
                    <span class="detail-label">体重</span>
                    <span class="detail-value">{{ aiBasis.size.weight }}g</span>
                    <span class="detail-standard">标准: 300-400g</span>
                  </div>
                  <div class="detail-row">
                    <span class="detail-label">体型比</span>
                    <span class="detail-value">{{ aiBasis.size.ratio }}</span>
                    <span class="detail-standard">标准: 0.85-0.95</span>
                  </div>
                </div>
                <div class="basis-bar">
                  <div class="bar-fill" :style="{ width: aiBasis.size.percent + '%' }" :class="aiBasis.size.level"></div>
                </div>
              </div>

              <div class="basis-item fat-item">
                <div class="basis-header">
                  <span class="basis-icon">💧</span>
                  <span class="basis-name">脂肪含量</span>
                  <span class="basis-score" :class="aiBasis.fat.level">{{ aiBasis.fat.score }}分</span>
                </div>
                <div class="basis-detail">
                  <div class="detail-row">
                    <span class="detail-label">脂肪率</span>
                    <span class="detail-value">{{ aiBasis.fat.value }}%</span>
                    <span class="detail-standard">标准: 8-12%</span>
                  </div>
                  <div class="detail-row">
                    <span class="detail-label">分布均匀度</span>
                    <span class="detail-value">{{ aiBasis.fat.uniformity }}%</span>
                    <span class="detail-standard">标准: ≥90%</span>
                  </div>
                  <div class="detail-row">
                    <span class="detail-label">检测方式</span>
                    <span class="detail-value">{{ aiBasis.fat.method }}</span>
                  </div>
                </div>
                <div class="basis-bar">
                  <div class="bar-fill" :style="{ width: aiBasis.fat.percent + '%' }" :class="aiBasis.fat.level"></div>
                </div>
              </div>

              <div class="basis-item color-item">
                <div class="basis-header">
                  <span class="basis-icon">🎨</span>
                  <span class="basis-name">色泽品质</span>
                  <span class="basis-score" :class="aiBasis.color.level">{{ aiBasis.color.score }}分</span>
                </div>
                <div class="basis-detail">
                  <div class="detail-row">
                    <span class="detail-label">主色调</span>
                    <span class="detail-value">
                      <span class="color-dot" :style="{ backgroundColor: aiBasis.color.main }"></span>
                      {{ aiBasis.color.mainName }}
                    </span>
                  </div>
                  <div class="detail-row">
                    <span class="detail-label">色泽均匀度</span>
                    <span class="detail-value">{{ aiBasis.color.uniformity }}%</span>
                    <span class="detail-standard">标准: ≥85%</span>
                  </div>
                  <div class="detail-row">
                    <span class="detail-label">新鲜度</span>
                    <span class="detail-value">{{ aiBasis.color.freshness }}%</span>
                    <span class="detail-standard">标准: ≥95%</span>
                  </div>
                </div>
                <div class="basis-bar">
                  <div class="bar-fill" :style="{ width: aiBasis.color.percent + '%' }" :class="aiBasis.color.level"></div>
                </div>
              </div>

              <div class="basis-item texture-item">
                <div class="basis-header">
                  <span class="basis-icon">🫀</span>
                  <span class="basis-name">肉质纹理</span>
                  <span class="basis-score" :class="aiBasis.texture.level">{{ aiBasis.texture.score }}分</span>
                </div>
                <div class="basis-detail">
                  <div class="detail-row">
                    <span class="detail-label">纹理密度</span>
                    <span class="detail-value">{{ aiBasis.texture.density }}</span>
                    <span class="detail-standard">标准: 紧密</span>
                  </div>
                  <div class="detail-row">
                    <span class="detail-label">弹性指数</span>
                    <span class="detail-value">{{ aiBasis.texture.elasticity }}</span>
                    <span class="detail-standard">标准: ≥0.85</span>
                  </div>
                  <div class="detail-row">
                    <span class="detail-label">含水量</span>
                    <span class="detail-value">{{ aiBasis.texture.moisture }}%</span>
                    <span class="detail-standard">标准: 75-82%</span>
                  </div>
                </div>
                <div class="basis-bar">
                  <div class="bar-fill" :style="{ width: aiBasis.texture.percent + '%' }" :class="aiBasis.texture.level"></div>
                </div>
              </div>
            </div>

            <div class="ai-conclusion">
              <div class="conclusion-header">
                <span class="conclusion-icon">🧠</span>
                <span class="conclusion-title">AI 综合判定</span>
              </div>
              <div class="conclusion-content">
                <div class="conclusion-grade" :class="aiConclusion.grade">
                  <span class="grade-label">推荐等级</span>
                  <span class="grade-value">{{ aiConclusion.gradeText }}</span>
                </div>
                <div class="conclusion-confidence">
                  <span class="confidence-label">置信度</span>
                  <span class="confidence-value">{{ aiConclusion.confidence }}%</span>
                  <div class="confidence-bar">
                    <div class="bar-fill" :style="{ width: aiConclusion.confidence + '%' }"></div>
                  </div>
                </div>
                <div class="conclusion-reason">
                  <span class="reason-label">判定依据:</span>
                  <span class="reason-text">{{ aiConclusion.reason }}</span>
                </div>
              </div>
            </div>
          </div>
        </div>

        <div class="tech-card heatmap-card">
          <div class="card-header">
            <h3>🗺️ 产品分级热力图</h3>
            <div class="card-actions">
              <el-select v-model="heatmapView" size="small" style="width: 120px;" @change="updateHeatmap">
                <el-option label="等级分布" value="grade" />
                <el-option label="质量评分" value="quality" />
                <el-option label="认证状态" value="cert" />
              </el-select>
              <el-date-picker v-model="heatmapDate" type="date" size="small" placeholder="选择日期" style="width: 140px;" />
            </div>
          </div>
          <div class="card-body">
            <div class="heatmap-container">
              <div class="heatmap-legend">
                <span class="legend-label">产品等级:</span>
                <div class="legend-scale">
                  <span class="scale-item gold">🥇 特级</span>
                  <span class="scale-item silver">🥈 一级</span>
                  <span class="scale-item bronze">🥉 二级</span>
                  <span class="scale-item iron">🔩 三级</span>
                </div>
              </div>
              <div class="heatmap-grid">
                <div v-for="(zone, index) in heatmapZones" :key="index"
                  class="heatmap-zone"
                  :class="zone.grade"
                  @click="filterByZone(zone)">
                  <div class="zone-name">{{ zone.name }}</div>
                  <div class="zone-grade">{{ zone.gradeText }}</div>
                  <div class="zone-count">{{ zone.count }}批次</div>
                  <div class="zone-quality">质量: {{ zone.quality }}分</div>
                  <div class="zone-cert" v-if="zone.certified">
                    <el-icon><SuccessFilled /></el-icon> 已认证
                  </div>
                </div>
              </div>
            </div>
          </div>
        </div>

        <div class="tech-card grade-list-card">
          <div class="card-header">
            <h3>📋 产品分级列表</h3>
            <div class="card-actions">
              <el-checkbox v-model="showAnomalyOnly" @change="filterGrades">仅显示异常</el-checkbox>
              <el-input v-model="searchQuery" placeholder="搜索批次..." size="small" style="width: 160px;" clearable>
                <template #prefix><el-icon><Search /></el-icon></template>
              </el-input>
              <el-select v-model="gradeFilter" size="small" style="width: 100px;" @change="filterGrades">
                <el-option label="全部等级" value="all" />
                <el-option label="特级" value="premium" />
                <el-option label="一级" value="grade1" />
                <el-option label="二级" value="grade2" />
                <el-option label="三级" value="grade3" />
              </el-select>
              <el-select v-model="statusFilter" size="small" style="width: 100px;" @change="filterGrades">
                <el-option label="全部状态" value="all" />
                <el-option label="待认证" value="pending" />
                <el-option label="已认证" value="certified" />
                <el-option label="已标签" value="labeled" />
              </el-select>
            </div>
          </div>
          <div class="card-body">
            <div class="batch-actions" v-if="selectedBatches.length > 0">
              <span class="selected-count">已选择 {{ selectedBatches.length }} 个批次</span>
              <el-button size="small" type="primary" @click="batchGrade">批量分级</el-button>
              <el-button size="small" type="success" @click="batchPrint">批量打印标签</el-button>
              <el-button size="small" type="warning" @click="batchExport">批量导出报告</el-button>
              <el-button size="small" type="info" @click="batchCert">批量认证</el-button>
            </div>

            <el-table :data="filteredGrades" style="width: 100%" @selection-change="handleSelectionChange" v-loading="loading">
              <el-table-column type="selection" width="50" />
              <el-table-column prop="batchNo" label="批次号" width="130">
                <template #default="scope">
                  <div class="batch-cell">
                    <div class="batch-no">{{ scope.row.batchNo }}</div>
                    <div class="batch-date">{{ scope.row.date }}</div>
                  </div>
                </template>
              </el-table-column>
              <el-table-column prop="grade" label="等级" width="90">
                <template #default="scope">
                  <div class="grade-badge" :class="scope.row.gradeClass">
                    <span class="grade-icon">{{ scope.row.gradeIcon }}</span>
                    <span class="grade-text">{{ scope.row.grade }}</span>
                  </div>
                </template>
              </el-table-column>
              <el-table-column prop="weight" label="平均重量" width="100">
                <template #default="scope">
                  <div class="weight-cell">
                    <span class="weight-value">{{ scope.row.weight }}g</span>
                    <span class="weight-trend" :class="scope.row.weightTrend">{{ scope.row.weightChange }}</span>
                  </div>
                </template>
              </el-table-column>
              <el-table-column prop="fat" label="脂肪含量" width="90">
                <template #default="scope">
                  <div class="fat-cell">
                    <span class="fat-value">{{ scope.row.fat }}%</span>
                    <span class="fat-status" :class="scope.row.fatStatus">{{ scope.row.fatStatusText }}</span>
                  </div>
                </template>
              </el-table-column>
              <el-table-column prop="aiScore" label="AI评分" width="80">
                <template #default="scope">
                  <div class="score-cell">
                    <span class="score-value" :class="scope.row.scoreLevel">{{ scope.row.aiScore }}</span>
                  </div>
                </template>
              </el-table-column>
              <el-table-column prop="status" label="认证状态" width="100">
                <template #default="scope">
                  <div class="status-flow">
                    <div class="flow-step" :class="getStepStatus(scope.row, 'grade')">
                      <span class="step-icon">1</span>
                      <span class="step-name">分级</span>
                    </div>
                    <div class="flow-arrow">→</div>
                    <div class="flow-step" :class="getStepStatus(scope.row, 'cert')">
                      <span class="step-icon">2</span>
                      <span class="step-name">认证</span>
                    </div>
                    <div class="flow-arrow">→</div>
                    <div class="flow-step" :class="getStepStatus(scope.row, 'label')">
                      <span class="step-icon">3</span>
                      <span class="step-name">标签</span>
                    </div>
                    <div class="flow-arrow">→</div>
                    <div class="flow-step" :class="getStepStatus(scope.row, 'trace')">
                      <span class="step-icon">4</span>
                      <span class="step-name">追溯</span>
                    </div>
                  </div>
                </template>
              </el-table-column>
              <el-table-column prop="trace" label="溯源关联" width="120">
                <template #default="scope">
                  <div class="trace-cell">
                    <span class="trace-source" @click="viewTraceSource(scope.row, 'seedling')">
                      <el-icon><Link /></el-icon> 苗种
                    </span>
                    <span class="trace-source" @click="viewTraceSource(scope.row, 'breeding')">
                      <el-icon><Document /></el-icon> 养殖
                    </span>
                  </div>
                </template>
              </el-table-column>
              <el-table-column prop="anomaly" label="异常标记" width="90">
                <template #default="scope">
                  <el-tag v-if="scope.row.anomaly" type="danger" size="small" effect="dark">
                    {{ scope.row.anomalyType }}
                  </el-tag>
                  <el-tag v-else type="success" size="small">正常</el-tag>
                </template>
              </el-table-column>
              <el-table-column prop="blockchain" label="区块链溯源码" width="140">
                <template #default="scope">
                  <div class="blockchain-trace-cell" v-if="scope.row.blockchainTrace">
                    <div class="trace-qr" @click="viewTraceQR(scope.row)">
                      <span class="qr-icon">📱</span>
                      <span class="qr-text">扫码溯源</span>
                    </div>
                    <div class="trace-code">
                      <span class="code-label">溯源码:</span>
                      <span class="code-value">{{ scope.row.blockchainTrace.traceCode }}</span>
                    </div>
                    <div class="blockchain-status" :class="scope.row.blockchainTrace.status">
                      <span class="status-icon">🔗</span>
                      <span class="status-text">{{ scope.row.blockchainTrace.status === 'verified' ? '已上链' : '待上链' }}</span>
                    </div>
                  </div>
                  <div class="blockchain-trace-cell pending" v-else>
                    <el-button size="small" type="primary" @click="generateTraceCode(scope.row)">
                      <span class="gen-icon">🏷️</span> 生成溯源码
                    </el-button>
                  </div>
                </template>
              </el-table-column>
              <el-table-column label="操作" width="180" fixed="right">
                <template #default="scope">
                  <el-button size="small" @click="viewDetail(scope.row)">详情</el-button>
                  <el-button size="small" type="primary" @click="generateLabel(scope.row)" v-if="scope.row.canLabel">
                    标签
                  </el-button>
                  <el-button size="small" type="warning" @click="reGrade(scope.row)" v-if="scope.row.canReGrade">
                    重分
                  </el-button>
                  <el-button size="small" type="success" @click="startCert(scope.row)" v-if="scope.row.canCert">
                    认证
                  </el-button>
                </template>
              </el-table-column>
            </el-table>

            <div class="table-footer">
              <div class="table-summary">
                共 {{ filteredGrades.length }} 个批次，特级 <span class="summary-gold">{{ premiumCount }}</span> 批次，
                异常 <span class="summary-anomaly">{{ anomalyCount }}</span> 批次
              </div>
              <el-pagination
                v-model:current-page="currentPage"
                v-model:page-size="pageSize"
                :page-sizes="[10, 20, 50, 100]"
                :total="totalBatches"
                layout="total, sizes, prev, pager, next, jumper"
              />
            </div>
          </div>
        </div>
      </div>

      <div class="right-section">
        <div class="tech-card chart-card">
          <div class="card-header">
            <h3>📊 产品等级占比</h3>
            <div class="card-actions">
              <el-radio-group v-model="chartView" size="small">
                <el-radio-button label="pie">环形图</el-radio-button>
                <el-radio-button label="trend">趋势图</el-radio-button>
              </el-radio-group>
            </div>
          </div>
          <div class="card-body">
            <div ref="gradeChartRef" class="grade-chart"></div>
            <div class="chart-drilldown" v-if="selectedGrade">
              <div class="drilldown-header">
                <span class="drilldown-title">{{ selectedGrade }} 详细数据</span>
                <el-button size="small" text @click="selectedGrade = ''">关闭</el-button>
              </div>
              <div class="drilldown-content">
                <div class="drill-item">
                  <span class="drill-label">批次数量</span>
                  <span class="drill-value">{{ drillData.count }} 批</span>
                </div>
                <div class="drill-item">
                  <span class="drill-label">平均重量</span>
                  <span class="drill-value">{{ drillData.avgWeight }}g</span>
                </div>
                <div class="drill-item">
                  <span class="drill-label">平均脂肪</span>
                  <span class="drill-value">{{ drillData.avgFat }}%</span>
                </div>
                <div class="drill-item">
                  <span class="drill-label">认证率</span>
                  <span class="drill-value">{{ drillData.certRate }}%</span>
                </div>
                <div class="drill-item">
                  <span class="drill-label">异常率</span>
                  <span class="drill-value">{{ drillData.anomalyRate }}%</span>
                </div>
              </div>
            </div>
          </div>
        </div>

        <div class="tech-card effect-card">
          <div class="card-header">
            <h3>📈 AI效果评估</h3>
            <div class="card-actions">
              <el-select v-model="effectPeriod" size="small" style="width: 100px;">
                <el-option label="本周" value="week" />
                <el-option label="本月" value="month" />
                <el-option label="本季" value="quarter" />
              </el-select>
            </div>
          </div>
          <div class="card-body">
            <div class="effect-metrics">
              <div class="effect-item">
                <div class="effect-header">
                  <span class="effect-icon">⬆️</span>
                  <span class="effect-name">分级准确率提升</span>
                </div>
                <div class="effect-value">
                  <span class="value-main">{{ effectData.accuracyLift }}%</span>
                  <span class="value-trend positive">↑ 较人工提升</span>
                </div>
                <div class="effect-bar">
                  <div class="bar-bg">
                    <div class="bar-fill ai" :style="{ width: effectData.accuracyLift * 2 + '%' }"></div>
                  </div>
                </div>
              </div>

              <div class="effect-item">
                <div class="effect-header">
                  <span class="effect-icon">⚡</span>
                  <span class="effect-name">标签生成效率提升</span>
                </div>
                <div class="effect-value">
                  <span class="value-main">{{ effectData.labelEfficiency }}%</span>
                  <span class="value-trend positive">↑ 时间节省</span>
                </div>
                <div class="effect-bar">
                  <div class="bar-bg">
                    <div class="bar-fill ai" :style="{ width: effectData.labelEfficiency + '%' }"></div>
                  </div>
                </div>
              </div>

              <div class="effect-item">
                <div class="effect-header">
                  <span class="effect-icon">💰</span>
                  <span class="effect-name">经济效益提升</span>
                </div>
                <div class="effect-value">
                  <span class="value-main">{{ effectData.economicLift }}%</span>
                  <span class="value-trend positive">↑ 产值增加</span>
                </div>
                <div class="effect-bar">
                  <div class="bar-bg">
                    <div class="bar-fill ai" :style="{ width: effectData.economicLift * 3 + '%' }"></div>
                  </div>
                </div>
              </div>

              <div class="effect-item">
                <div class="effect-header">
                  <span class="effect-icon">🔄</span>
                  <span class="effect-name">人工复核率降低</span>
                </div>
                <div class="effect-value">
                  <span class="value-main">{{ effectData.reviewReduction }}%</span>
                  <span class="value-trend positive">↓ 复核减少</span>
                </div>
                <div class="effect-bar">
                  <div class="bar-bg">
                    <div class="bar-fill ai" :style="{ width: 100 - effectData.reviewReduction + '%' }"></div>
                  </div>
                </div>
              </div>
            </div>

            <div class="effect-summary">
              <div class="summary-title">AI分级成效总结</div>
              <div class="summary-content">
                本{{ effectPeriod === 'week' ? '周' : effectPeriod === 'month' ? '月' : '季' }}AI辅助分级共处理
                <span class="highlight">{{ effectData.totalProcessed }}</span> 批次，
                准确率达 <span class="highlight">{{ effectData.avgAccuracy }}%</span>，
                节省人工成本约 <span class="highlight">{{ effectData.costSaved }}元</span>
              </div>
            </div>
          </div>
        </div>

        <div class="tech-card link-card">
          <div class="card-header">
            <h3>🔗 数据联动</h3>
            <div class="card-actions">
              <el-button size="small" type="primary" :icon="Connection" @click="syncFromBreeding">同步养殖数据</el-button>
            </div>
          </div>
          <div class="card-body">
            <div class="link-status">
              <div class="link-item">
                <div class="link-header">
                  <span class="link-icon">🌱</span>
                  <span class="link-name">苗种溯源</span>
                  <el-tag :type="linkStatus.seedling ? 'success' : 'info'" size="small">
                    {{ linkStatus.seedling ? '已关联' : '未关联' }}
                  </el-tag>
                </div>
                <div class="link-detail">
                  <span class="detail-text">关联批次: {{ linkData.seedlingBatches }} 批</span>
                  <el-button size="small" text @click="viewSeedlingLink">查看</el-button>
                </div>
              </div>

              <div class="link-item">
                <div class="link-header">
                  <span class="link-icon">📝</span>
                  <span class="link-name">养殖记录</span>
                  <el-tag :type="linkStatus.breeding ? 'success' : 'info'" size="small">
                    {{ linkStatus.breeding ? '已关联' : '未关联' }}
                  </el-tag>
                </div>
                <div class="link-detail">
                  <span class="detail-text">关联记录: {{ linkData.breedingRecords }} 条</span>
                  <el-button size="small" text @click="viewBreedingLink">查看</el-button>
                </div>
              </div>

              <div class="link-item">
                <div class="link-header">
                  <span class="link-icon">⚠️</span>
                  <span class="link-name">预警联动</span>
                  <el-tag :type="linkStatus.alert ? 'success' : 'info'" size="small">
                    {{ linkStatus.alert ? '已关联' : '未关联' }}
                  </el-tag>
                </div>
                <div class="link-detail">
                  <span class="detail-text">关联预警: {{ linkData.alertCount }} 条</span>
                  <el-button size="small" text @click="viewAlertLink">查看</el-button>
                </div>
              </div>
            </div>

            <div class="link-suggestion">
              <div class="suggestion-header">
                <span class="suggestion-icon">💡</span>
                <span class="suggestion-title">智能建议</span>
              </div>
              <div class="suggestion-content">
                {{ linkSuggestion }}
              </div>
            </div>
          </div>
        </div>

        <div class="tech-card suggestion-card">
          <div class="card-header">
            <h3>🤖 AI分级建议</h3>
            <div class="card-actions">
              <el-button size="small" text :icon="Refresh" @click="refreshSuggestion">刷新</el-button>
            </div>
          </div>
          <div class="card-body">
            <div class="suggestion-list">
              <div class="suggestion-item" v-for="(item, index) in aiSuggestions" :key="index">
                <div class="suggestion-icon">{{ item.icon }}</div>
                <div class="suggestion-content">
                  <div class="suggestion-title">{{ item.title }}</div>
                  <div class="suggestion-desc">{{ item.desc }}</div>
                </div>
                <el-button size="small" type="primary" @click="applySuggestion(item)">应用</el-button>
              </div>
            </div>
          </div>
        </div>

        <div class="tech-card sales-prediction-card">
          <div class="card-header">
            <h3>📈 销售预测分析</h3>
            <div class="card-actions">
              <el-select v-model="predictionPeriod" size="small" style="width: 100px;" @change="updatePrediction">
                <el-option label="本周" value="week" />
                <el-option label="本月" value="month" />
                <el-option label="本季" value="quarter" />
              </el-select>
              <el-tag type="success" size="small">AI预测</el-tag>
            </div>
          </div>
          <div class="card-body">
            <div class="prediction-summary">
              <div class="summary-row">
                <div class="summary-item">
                  <span class="summary-label">预测销量</span>
                  <span class="summary-value">{{ salesPrediction.totalVolume }}吨</span>
                  <span class="summary-trend positive">↑ {{ salesPrediction.volumeGrowth }}%</span>
                </div>
                <div class="summary-item">
                  <span class="summary-label">预测收入</span>
                  <span class="summary-value">¥{{ salesPrediction.totalRevenue }}万</span>
                  <span class="summary-trend positive">↑ {{ salesPrediction.revenueGrowth }}%</span>
                </div>
              </div>
            </div>

            <div class="prediction-by-grade">
              <div class="grade-prediction-item" v-for="item in salesPrediction.byGrade" :key="item.grade">
                <div class="grade-header">
                  <span class="grade-icon">{{ item.icon }}</span>
                  <span class="grade-name">{{ item.name }}</span>
                  <span class="grade-ratio">{{ item.ratio }}%</span>
                </div>
                <div class="grade-detail">
                  <div class="detail-row">
                    <span class="detail-label">预测销量</span>
                    <span class="detail-value">{{ item.volume }}吨</span>
                  </div>
                  <div class="detail-row">
                    <span class="detail-label">建议定价</span>
                    <span class="detail-value price">¥{{ item.suggestedPrice }}/kg</span>
                  </div>
                  <div class="detail-row">
                    <span class="detail-label">市场需求</span>
                    <span class="detail-value" :class="item.demandLevel">{{ item.demandText }}</span>
                  </div>
                </div>
                <div class="grade-bar">
                  <div class="bar-fill" :style="{ width: item.ratio + '%' }" :class="item.gradeClass"></div>
                </div>
              </div>
            </div>

            <div class="prediction-factors">
              <div class="factors-header">
                <span class="factors-icon">🔍</span>
                <span class="factors-title">预测依据</span>
              </div>
              <div class="factors-list">
                <div class="factor-item" v-for="(factor, index) in salesPrediction.factors" :key="index">
                  <span class="factor-icon">{{ factor.icon }}</span>
                  <span class="factor-text">{{ factor.text }}</span>
                  <span class="factor-impact" :class="factor.impact > 0 ? 'positive' : 'negative'">
                    {{ factor.impact > 0 ? '+' : '' }}{{ factor.impact }}%
                  </span>
                </div>
              </div>
            </div>

            <div class="prediction-actions">
              <el-button size="small" type="primary" @click="generateSalesPlan">生成销售计划</el-button>
              <el-button size="small" @click="viewPredictionDetail">详细分析</el-button>
            </div>
          </div>
        </div>
      </div>
    </div>

    <el-dialog v-model="showDetailDialog" :title="'批次详情 - ' + (currentBatch?.batchNo || '')" width="800px" class="tech-dialog">
      <div class="detail-content" v-if="currentBatch">
        <div class="detail-section">
          <h4>基本信息</h4>
          <div class="info-grid">
            <div class="info-item"><span class="label">批次号:</span><span class="value">{{ currentBatch.batchNo }}</span></div>
            <div class="info-item"><span class="label">分级日期:</span><span class="value">{{ currentBatch.date }}</span></div>
            <div class="info-item"><span class="label">产品等级:</span><span class="value" :class="currentBatch.gradeClass">{{ currentBatch.grade }}</span></div>
            <div class="info-item"><span class="label">AI评分:</span><span class="value">{{ currentBatch.aiScore }}</span></div>
          </div>
        </div>
        <div class="detail-section">
          <h4>质量指标</h4>
          <div class="info-grid">
            <div class="info-item"><span class="label">平均重量:</span><span class="value">{{ currentBatch.weight }}g</span></div>
            <div class="info-item"><span class="label">脂肪含量:</span><span class="value">{{ currentBatch.fat }}%</span></div>
            <div class="info-item"><span class="label">色泽评分:</span><span class="value">{{ currentBatch.colorScore }}</span></div>
            <div class="info-item"><span class="label">新鲜度:</span><span class="value">{{ currentBatch.freshness }}%</span></div>
          </div>
        </div>
        <div class="detail-section">
          <h4>溯源关联</h4>
          <div class="trace-links">
            <div class="trace-link" @click="viewTraceSource(currentBatch, 'seedling')">
              <el-icon><Link /></el-icon> 苗种来源: {{ currentBatch.seedlingSource }}
            </div>
            <div class="trace-link" @click="viewTraceSource(currentBatch, 'breeding')">
              <el-icon><Document /></el-icon> 养殖周期: {{ currentBatch.breedingDays }}天
            </div>
          </div>
        </div>
      </div>
    </el-dialog>

    <el-dialog v-model="showSettingsDialog" title="分级设置" width="600px" class="tech-dialog">
      <div class="settings-content">
        <div class="setting-group">
          <h4>自动分级阈值</h4>
          <div class="threshold-settings">
            <div class="threshold-item">
              <span class="threshold-label">特级阈值</span>
              <el-slider v-model="settings.premiumThreshold" :min="80" :max="100" show-input />
            </div>
            <div class="threshold-item">
              <span class="threshold-label">一级阈值</span>
              <el-slider v-model="settings.grade1Threshold" :min="60" :max="90" show-input />
            </div>
            <div class="threshold-item">
              <span class="threshold-label">二级阈值</span>
              <el-slider v-model="settings.grade2Threshold" :min="40" :max="70" show-input />
            </div>
          </div>
        </div>
        <div class="setting-group">
          <h4>功能开关</h4>
          <div class="switch-settings">
            <div class="switch-item">
              <span class="switch-label">AI辅助分级</span>
              <el-switch v-model="settings.aiAssist" active-text="启用" inactive-text="禁用" />
            </div>
            <div class="switch-item">
              <span class="switch-label">自动认证</span>
              <el-switch v-model="settings.autoCert" active-text="启用" inactive-text="禁用" />
            </div>
            <div class="switch-item">
              <span class="switch-label">自动生成标签</span>
              <el-switch v-model="settings.autoLabel" active-text="启用" inactive-text="禁用" />
            </div>
            <div class="switch-item">
              <span class="switch-label">异常自动预警</span>
              <el-switch v-model="settings.autoAlert" active-text="启用" inactive-text="禁用" />
            </div>
          </div>
        </div>
        <div class="setting-group">
          <h4>联动设置</h4>
          <div class="link-settings">
            <div class="link-setting-item">
              <el-checkbox v-model="settings.linkSeedling">关联苗种溯源数据</el-checkbox>
            </div>
            <div class="link-setting-item">
              <el-checkbox v-model="settings.linkBreeding">关联养殖记录数据</el-checkbox>
            </div>
            <div class="link-setting-item">
              <el-checkbox v-model="settings.linkAlert">关联预警系统</el-checkbox>
            </div>
          </div>
        </div>
        <div class="setting-group">
          <h4>标签模板</h4>
          <el-select v-model="settings.labelTemplate" style="width: 100%;">
            <el-option label="标准版 - 包含基础信息" value="standard" />
            <el-option label="豪华版 - 包含溯源二维码" value="premium" />
            <el-option label="简约版 - 仅包含等级信息" value="simple" />
            <el-option label="定制版 - 自定义内容" value="custom" />
          </el-select>
        </div>
      </div>
      <template #footer>
        <el-button @click="showSettingsDialog = false">取消</el-button>
        <el-button type="primary" @click="saveSettings">保存设置</el-button>
      </template>
    </el-dialog>

    <el-dialog v-model="showDrillDialog" :title="drillTitle" width="700px" class="tech-dialog">
      <div class="drill-content">
        <div ref="drillChartRef" class="drill-chart"></div>
        <div class="drill-table">
          <el-table :data="drillData.list" style="width: 100%">
            <el-table-column prop="batchNo" label="批次号" width="120" />
            <el-table-column prop="grade" label="等级" width="80" />
            <el-table-column prop="value" label="数值" width="100" />
            <el-table-column prop="status" label="状态" />
          </el-table>
        </div>
      </div>
    </el-dialog>

    <el-dialog v-model="showAIImageDialog" title="AI识别影像" width="900px" class="tech-dialog">
      <div class="ai-image-content">
        <div class="image-main">
          <div class="image-placeholder">
            <div class="placeholder-content">
              <span class="placeholder-icon">🔬</span>
              <span class="placeholder-text">AI视觉识别影像</span>
              <span class="placeholder-desc">显示鱼体多角度拍摄图像及AI标注结果</span>
            </div>
          </div>
        </div>
        <div class="image-analysis">
          <h4>AI分析结果</h4>
          <div class="analysis-items">
            <div class="analysis-item">
              <span class="analysis-label">体态检测</span>
              <span class="analysis-value">正常 ✓</span>
            </div>
            <div class="analysis-item">
              <span class="analysis-label">表面检测</span>
              <span class="analysis-value">无损伤 ✓</span>
            </div>
            <div class="analysis-item">
              <span class="analysis-label">色泽分析</span>
              <span class="analysis-value">优良 ✓</span>
            </div>
            <div class="analysis-item">
              <span class="analysis-label">新鲜度</span>
              <span class="analysis-value">98.5% ✓</span>
            </div>
          </div>
        </div>
      </div>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted, onUnmounted, nextTick, watch } from 'vue'
import {
  Plus, Download, Printer, Refresh, Search, Setting, View, Link, Document, Connection, SuccessFilled
} from '@element-plus/icons-vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import * as echarts from 'echarts'

const loading = ref(false)
const showDetailDialog = ref(false)
const showSettingsDialog = ref(false)
const showDrillDialog = ref(false)
const showAIImageDialog = ref(false)
const currentBatch = ref(null)
const searchQuery = ref('')
const gradeFilter = ref('all')
const statusFilter = ref('all')
const showAnomalyOnly = ref(false)
const selectedBatches = ref([])
const currentPage = ref(1)
const pageSize = ref(20)
const heatmapView = ref('grade')
const heatmapDate = ref(new Date())
const chartView = ref('pie')
const effectPeriod = ref('week')
const selectedGrade = ref('')
const selectedBatch = ref('batch001')
const drillTitle = ref('')
const drillType = ref('')

const gradeChartRef = ref(null)
const drillChartRef = ref(null)
let gradeChart = null
let drillChart = null

const premiumCount = ref(1285)
const premiumTrend = ref(8.5)
const accuracyRate = ref(92.3)
const accuracyTrend = ref(1.2)
const labelRate = ref(88)
const labelTrend = ref(3.5)
const certRate = ref(100)
const certTrend = ref(0.5)
const aiEfficiency = ref(45)
const aiTrend = ref(12)
const traceRate = ref(95)
const traceTrend = ref(5)
const totalBatches = ref(2456)
const anomalyCount = ref(23)

const batches = reactive([
  { id: 'batch001', name: 'T2025022401' },
  { id: 'batch002', name: 'T2025022402' },
  { id: 'batch003', name: 'T2025022301' }
])

const aiBasis = reactive({
  size: { score: 92, level: 'excellent', length: 32.5, weight: 368, ratio: 0.91, percent: 92 },
  fat: { score: 88, level: 'good', value: 10.2, uniformity: 94, method: '近红外检测', percent: 88 },
  color: { score: 95, level: 'excellent', main: '#4a90d9', mainName: '银蓝色', uniformity: 92, freshness: 98.5, percent: 95 },
  texture: { score: 90, level: 'excellent', density: '紧密', elasticity: 0.92, moisture: 78.5, percent: 90 }
})

const aiConclusion = reactive({
  grade: 'premium',
  gradeText: '特级',
  confidence: 96.8,
  reason: '鱼体大小、脂肪含量、色泽品质均达到特级标准，肉质纹理紧密，综合评分92分，建议定为特级产品。'
})

const heatmapZones = reactive([
  { name: 'A区', grade: 'premium', gradeText: '特级', count: 156, quality: 94, certified: true },
  { name: 'B区', grade: 'grade1', gradeText: '一级', count: 89, quality: 86, certified: true },
  { name: 'C区', grade: 'grade2', gradeText: '二级', count: 45, quality: 78, certified: false },
  { name: 'D区', grade: 'premium', gradeText: '特级', count: 234, quality: 95, certified: true },
  { name: 'E区', grade: 'grade1', gradeText: '一级', count: 67, quality: 84, certified: true },
  { name: 'F区', grade: 'grade3', gradeText: '三级', count: 23, quality: 65, certified: false }
])

const grades = reactive([
  { id: 1, batchNo: 'T2025022401', date: '2025-02-24', grade: '特级', gradeClass: 'premium', gradeIcon: '🥇', weight: 385, weightTrend: 'positive', weightChange: '+5%', fat: 10.2, fatStatus: 'normal', fatStatusText: '达标', aiScore: 94, scoreLevel: 'excellent', status: 'completed', canLabel: true, canReGrade: false, canCert: false, anomaly: false, seedlingSource: 'S2024101501', breedingDays: 180, colorScore: 95, freshness: 98.5, blockchainTrace: { traceCode: 'TR2025022401001', status: 'verified', hash: '0x89a4b6e3f7c2d1a0e4f8c9b6a5d3e2f1', timestamp: '2025-02-24 14:30', chainData: { seedling: 'S2024101501', breeding: 'B202410-202502', processing: 'P2025022401' } } },
  { id: 2, batchNo: 'T2025022402', date: '2025-02-24', grade: '一级', gradeClass: 'grade1', gradeIcon: '🥈', weight: 352, weightTrend: 'stable', weightChange: '0%', fat: 8.5, fatStatus: 'normal', fatStatusText: '达标', aiScore: 86, scoreLevel: 'good', status: 'certified', canLabel: true, canReGrade: false, canCert: false, anomaly: false, seedlingSource: 'S2024101502', breedingDays: 175, colorScore: 88, freshness: 96.2, blockchainTrace: { traceCode: 'TR2025022402001', status: 'verified', hash: '0x78b3a5d2e6b1c0f9d3e7a8c5b4f2e1d0', timestamp: '2025-02-24 15:20', chainData: { seedling: 'S2024101502', breeding: 'B202410-202502', processing: 'P2025022402' } } },
  { id: 3, batchNo: 'T2025022301', date: '2025-02-23', grade: '二级', gradeClass: 'grade2', gradeIcon: '🥉', weight: 298, weightTrend: 'negative', weightChange: '-3%', fat: 7.8, fatStatus: 'warning', fatStatusText: '偏低', aiScore: 72, scoreLevel: 'medium', status: 'pending', canLabel: false, canReGrade: true, canCert: true, anomaly: true, anomalyType: '脂肪偏低', seedlingSource: 'S2024102001', breedingDays: 165, colorScore: 75, freshness: 92.0, blockchainTrace: { traceCode: 'TR2025022301001', status: 'pending', hash: null, timestamp: null, chainData: null } },
  { id: 4, batchNo: 'T2025022302', date: '2025-02-23', grade: '特级', gradeClass: 'premium', gradeIcon: '🥇', weight: 398, weightTrend: 'positive', weightChange: '+8%', fat: 11.5, fatStatus: 'normal', fatStatusText: '达标', aiScore: 96, scoreLevel: 'excellent', status: 'completed', canLabel: true, canReGrade: false, canCert: false, anomaly: false, seedlingSource: 'S2024101001', breedingDays: 185, colorScore: 97, freshness: 99.0, blockchainTrace: { traceCode: 'TR2025022302001', status: 'verified', hash: '0x56d1a3c0e4b9a8f7d1e5c6b3a2f0e9d8', timestamp: '2025-02-23 16:45', chainData: { seedling: 'S2024101001', breeding: 'B202410-202502', processing: 'P2025022302' } } },
  { id: 5, batchNo: 'T2025022201', date: '2025-02-22', grade: '一级', gradeClass: 'grade1', gradeIcon: '🥈', weight: 368, weightTrend: 'positive', weightChange: '+2%', fat: 9.2, fatStatus: 'normal', fatStatusText: '达标', aiScore: 88, scoreLevel: 'good', status: 'certified', canLabel: true, canReGrade: false, canCert: false, anomaly: false, seedlingSource: 'S2024101201', breedingDays: 178, colorScore: 90, freshness: 95.5, blockchainTrace: { traceCode: 'TR2025022201001', status: 'verified', hash: '0x45c0b2d9f3a8b7e6c0d4b5a2f1e0d9c8', timestamp: '2025-02-22 11:30', chainData: { seedling: 'S2024101201', breeding: 'B202410-202502', processing: 'P2025022201' } } },
  { id: 6, batchNo: 'T2025022202', date: '2025-02-22', grade: '三级', gradeClass: 'grade3', gradeIcon: '🔩', weight: 285, weightTrend: 'negative', weightChange: '-5%', fat: 6.5, fatStatus: 'error', fatStatusText: '过低', aiScore: 58, scoreLevel: 'low', status: 'pending', canLabel: false, canReGrade: true, canCert: true, anomaly: true, anomalyType: '多项异常', seedlingSource: 'S2024102501', breedingDays: 155, colorScore: 62, freshness: 88.0, blockchainTrace: null },
  { id: 7, batchNo: 'T2025022101', date: '2025-02-21', grade: '特级', gradeClass: 'premium', gradeIcon: '🥇', weight: 405, weightTrend: 'positive', weightChange: '+10%', fat: 10.8, fatStatus: 'normal', fatStatusText: '达标', aiScore: 97, scoreLevel: 'excellent', status: 'completed', canLabel: true, canReGrade: false, canCert: false, anomaly: false, seedlingSource: 'S2024100801', breedingDays: 190, colorScore: 98, freshness: 99.2, blockchainTrace: { traceCode: 'TR2025022101001', status: 'verified', hash: '0x34bf92c8d3a8b7e6c0d4b5a2f1e0d9c8', timestamp: '2025-02-21 09:15', chainData: { seedling: 'S2024100801', breeding: 'B202410-202502', processing: 'P2025022101' } } },
  { id: 8, batchNo: 'T2025022102', date: '2025-02-21', grade: '一级', gradeClass: 'grade1', gradeIcon: '🥈', weight: 345, weightTrend: 'stable', weightChange: '0%', fat: 8.8, fatStatus: 'normal', fatStatusText: '达标', aiScore: 85, scoreLevel: 'good', status: 'certified', canLabel: true, canReGrade: false, canCert: false, anomaly: false, seedlingSource: 'S2024101503', breedingDays: 172, colorScore: 86, freshness: 94.8, blockchainTrace: { traceCode: 'TR2025022102001', status: 'verified', hash: '0x23ae81b7c2d1a0e4f8c9b6a5d3e2f1c0', timestamp: '2025-02-21 14:50', chainData: { seedling: 'S2024101503', breeding: 'B202410-202502', processing: 'P2025022102' } } }
])

const effectData = reactive({
  accuracyLift: 23,
  labelEfficiency: 68,
  economicLift: 15,
  reviewReduction: 45,
  totalProcessed: 1256,
  avgAccuracy: 94.5,
  costSaved: 28500
})

const linkStatus = reactive({
  seedling: true,
  breeding: true,
  alert: true
})

const linkData = reactive({
  seedlingBatches: 45,
  breedingRecords: 234,
  alertCount: 8
})

const linkSuggestion = ref('检测到3个批次脂肪含量偏低，建议关联养殖记录分析饲料配方，优化投喂策略以提升产品质量。')

const aiSuggestions = reactive([
  { icon: '📈', title: '分级阈值优化', desc: '根据近期数据，建议将特级阈值从90调整为88，预计可增加12%特级产品' },
  { icon: '🔍', title: '异常批次复核', desc: '发现5个批次分级结果与预期偏差较大，建议人工复核确认' },
  { icon: '💡', title: '养殖优化建议', desc: '关联养殖数据显示，A区投喂策略优化后，产品等级提升明显' }
])

const predictionPeriod = ref('month')

const salesPrediction = reactive({
  totalVolume: 156.8,
  volumeGrowth: 12.5,
  totalRevenue: 482.5,
  revenueGrowth: 8.3,
  byGrade: [
    { grade: 'premium', name: '特级', icon: '🥇', ratio: 52, volume: 81.5, suggestedPrice: 68, demandLevel: 'high', demandText: '需求旺盛', gradeClass: 'excellent' },
    { grade: 'grade1', name: '一级', icon: '🥈', ratio: 31, volume: 48.6, suggestedPrice: 52, demandLevel: 'medium', demandText: '需求稳定', gradeClass: 'good' },
    { grade: 'grade2', name: '二级', icon: '🥉', ratio: 12, volume: 18.8, suggestedPrice: 38, demandLevel: 'low', demandText: '需求一般', gradeClass: 'medium' },
    { grade: 'grade3', name: '三级', icon: '🔩', ratio: 5, volume: 7.9, suggestedPrice: 25, demandLevel: 'low', demandText: '需求较弱', gradeClass: 'low' }
  ],
  factors: [
    { icon: '📅', text: '季节性因素 - 春季需求旺季', impact: 15 },
    { icon: '💹', text: '市场价格走势 - 整体上涨趋势', impact: 8 },
    { icon: '🏆', text: '品牌效应 - 特级产品溢价提升', impact: 12 },
    { icon: '📊', text: '库存水平 - 当前库存充足', impact: -5 },
    { icon: '🌐', text: '市场渠道 - 新增线上渠道', impact: 10 }
  ]
})

const drillData = reactive({
  count: 0,
  avgWeight: 0,
  avgFat: 0,
  certRate: 0,
  anomalyRate: 0,
  list: []
})

const settings = reactive({
  premiumThreshold: 90,
  grade1Threshold: 75,
  grade2Threshold: 60,
  aiAssist: true,
  autoCert: true,
  autoLabel: true,
  autoAlert: true,
  linkSeedling: true,
  linkBreeding: true,
  linkAlert: true,
  labelTemplate: 'premium'
})

const filteredGrades = computed(() => {
  let result = [...grades]
  if (searchQuery.value) {
    result = result.filter(g => g.batchNo.includes(searchQuery.value))
  }
  if (gradeFilter.value !== 'all') {
    result = result.filter(g => g.gradeClass === gradeFilter.value)
  }
  if (statusFilter.value !== 'all') {
    result = result.filter(g => g.status === statusFilter.value)
  }
  if (showAnomalyOnly.value) {
    result = result.filter(g => g.anomaly)
  }
  return result
})

const initGradeChart = () => {
  if (!gradeChartRef.value) return
  if (gradeChart) gradeChart.dispose()
  gradeChart = echarts.init(gradeChartRef.value)

  if (chartView.value === 'pie') {
    const option = {
      backgroundColor: 'transparent',
      tooltip: { trigger: 'item', formatter: '{b}: {c}批 ({d}%)' },
      legend: { show: false },
      series: [{
        name: '产品等级',
        type: 'pie',
        radius: ['45%', '75%'],
        center: ['50%', '50%'],
        avoidLabelOverlap: false,
        itemStyle: { borderRadius: 6, borderColor: 'rgba(0,30,60,0.8)', borderWidth: 2 },
        label: { show: true, position: 'outside', color: '#a0d0ff', fontSize: 11, formatter: '{b}\n{d}%' },
        labelLine: { show: true, lineStyle: { color: 'rgba(0,150,255,0.4)' } },
        data: [
          { value: 1285, name: '特级', itemStyle: { color: '#ffd700' } },
          { value: 756, name: '一级', itemStyle: { color: '#c0c0c0' } },
          { value: 312, name: '二级', itemStyle: { color: '#cd7f32' } },
          { value: 103, name: '三级', itemStyle: { color: '#808080' } }
        ],
        emphasis: { itemStyle: { shadowBlur: 20, shadowColor: 'rgba(0,255,255,0.3)' } }
      }]
    }
    gradeChart.setOption(option)
  } else {
    const option = {
      backgroundColor: 'transparent',
      tooltip: { trigger: 'axis' },
      grid: { left: '10%', right: '5%', top: '15%', bottom: '15%' },
      xAxis: {
        type: 'category',
        data: ['1月', '2月', '3月', '4月', '5月', '6月'],
        axisLine: { lineStyle: { color: 'rgba(0,150,255,0.3)' } },
        axisLabel: { color: '#a0d0ff' }
      },
      yAxis: {
        type: 'value',
        axisLine: { lineStyle: { color: 'rgba(0,150,255,0.3)' } },
        axisLabel: { color: '#a0d0ff' },
        splitLine: { lineStyle: { color: 'rgba(0,150,255,0.1)' } }
      },
      series: [
        { name: '特级', type: 'line', smooth: true, data: [180, 210, 245, 280, 310, 350], itemStyle: { color: '#ffd700' }, areaStyle: { color: 'rgba(255,215,0,0.2)' } },
        { name: '一级', type: 'line', smooth: true, data: [120, 135, 150, 165, 180, 195], itemStyle: { color: '#c0c0c0' }, areaStyle: { color: 'rgba(192,192,192,0.2)' } },
        { name: '二级', type: 'line', smooth: true, data: [50, 55, 60, 65, 70, 75], itemStyle: { color: '#cd7f32' }, areaStyle: { color: 'rgba(205,127,50,0.2)' } }
      ]
    }
    gradeChart.setOption(option)
  }

  gradeChart.on('click', (params) => {
    if (params.name) {
      selectedGrade.value = params.name
      drillData.count = params.value
      drillData.avgWeight = 350 + Math.random() * 50
      drillData.avgFat = 8 + Math.random() * 3
      drillData.certRate = 90 + Math.random() * 10
      drillData.anomalyRate = Math.random() * 5
    }
  })
}

const getStepStatus = (row, step) => {
  const statusMap = { grade: 1, cert: 2, label: 3, trace: 4 }
  const stepNum = statusMap[step]
  if (row.status === 'completed') return 'completed'
  if (row.status === 'labeled' && stepNum <= 3) return 'completed'
  if (row.status === 'certified' && stepNum <= 2) return 'completed'
  if (row.status === 'pending' && stepNum === 1) return 'completed'
  if (row.status === 'pending' && stepNum === 2) return 'current'
  return 'pending'
}

const filterGrades = () => {}

const filterByZone = (zone) => {
  gradeFilter.value = zone.grade === 'premium' ? 'premium' : zone.grade
  ElMessage.info(`已筛选${zone.name} - ${zone.gradeText}产品`)
}

const drillDown = (type) => {
  drillType.value = type
  const titles = {
    premium: '特级产品分析',
    accuracy: '分级准确率分析',
    label: '标签生成详情',
    cert: '认证状态分析',
    ai: 'AI效果详情',
    trace: '溯源关联分析'
  }
  drillTitle.value = titles[type] || '数据分析'
  showDrillDialog.value = true
  nextTick(() => {
    initDrillChart()
  })
}

const initDrillChart = () => {
  if (!drillChartRef.value) return
  if (drillChart) drillChart.dispose()
  drillChart = echarts.init(drillChartRef.value)
  const option = {
    backgroundColor: 'transparent',
    tooltip: { trigger: 'axis' },
    grid: { left: '10%', right: '5%', top: '10%', bottom: '15%' },
    xAxis: {
      type: 'category',
      data: ['周一', '周二', '周三', '周四', '周五', '周六', '周日'],
      axisLine: { lineStyle: { color: 'rgba(0,150,255,0.3)' } },
      axisLabel: { color: '#a0d0ff' }
    },
    yAxis: {
      type: 'value',
      axisLine: { lineStyle: { color: 'rgba(0,150,255,0.3)' } },
      axisLabel: { color: '#a0d0ff' },
      splitLine: { lineStyle: { color: 'rgba(0,150,255,0.1)' } }
    },
    series: [{
      type: 'bar',
      data: [120, 200, 150, 80, 70, 110, 130],
      itemStyle: {
        color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
          { offset: 0, color: '#00ffff' },
          { offset: 1, color: '#0066cc' }
        ])
      }
    }]
  }
  drillChart.setOption(option)
}

const handleSelectionChange = (selection) => {
  selectedBatches.value = selection
}

const viewDetail = (row) => {
  currentBatch.value = row
  showDetailDialog.value = true
}

const generateLabel = (row) => {
  ElMessage.success(`已为批次 ${row.batchNo} 生成标签`)
}

const reGrade = (row) => {
  ElMessageBox.confirm(`确定要重新分级批次 ${row.batchNo} 吗？`, '确认重新分级', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(() => {
    ElMessage.success('已提交重新分级请求')
  }).catch(() => {})
}

const startCert = (row) => {
  ElMessage.success(`已为批次 ${row.batchNo} 提交认证申请`)
}

const viewTraceQR = (row) => {
  if (row.blockchainTrace && row.blockchainTrace.traceCode) {
    ElMessageBox.alert(`
      <div style="text-align: center;">
        <div style="font-size: 48px; margin-bottom: 10px;">📱</div>
        <div style="font-size: 14px; color: #666; margin-bottom: 15px;">扫描二维码查看完整溯源信息</div>
        <div style="font-family: monospace; font-size: 12px; background: #f5f5f5; padding: 10px; border-radius: 4px;">
          溯源码: ${row.blockchainTrace.traceCode}
        </div>
        <div style="margin-top: 15px; font-size: 12px; color: #999;">
          区块哈希: ${row.blockchainTrace.hash || '待上链'}
        </div>
        <div style="font-size: 12px; color: #999;">
          上链时间: ${row.blockchainTrace.timestamp || '待上链'}
        </div>
      </div>
    `, '区块链溯源码', { dangerouslyUseHTMLString: true, confirmButtonText: '验证溯源' }).then(() => {
      ElMessage.success('溯源验证通过，数据真实有效')
    })
  }
}

const generateTraceCode = (row) => {
  ElMessage.info('正在生成区块链溯源码...')
  setTimeout(() => {
    row.blockchainTrace = {
      traceCode: 'TR' + Date.now().toString().slice(-10),
      status: 'verified',
      hash: '0x' + Math.random().toString(16).slice(2, 18) + Math.random().toString(16).slice(2, 18),
      timestamp: new Date().toLocaleString(),
      chainData: {
        seedling: row.seedlingSource,
        breeding: 'B' + row.seedlingSource.slice(1),
        processing: 'P' + row.batchNo.slice(1)
      }
    }
    ElMessage.success(`溯源码已生成: ${row.blockchainTrace.traceCode}，已自动上链`)
  }, 1500)
}

const batchGrade = () => {
  if (selectedBatches.value.length === 0) {
    ElMessage.warning('请先选择要分级的批次')
    return
  }
  ElMessage.success(`已为 ${selectedBatches.value.length} 个批次启动批量分级`)
}

const batchPrint = () => {
  if (selectedBatches.value.length === 0) {
    ElMessage.warning('请先选择要打印的批次')
    return
  }
  ElMessage.success(`正在打印 ${selectedBatches.value.length} 个批次的标签`)
}

const batchExport = () => {
  ElMessage.success('正在导出分级报告...')
}

const batchCert = () => {
  if (selectedBatches.value.length === 0) {
    ElMessage.warning('请先选择要认证的批次')
    return
  }
  ElMessage.success(`已为 ${selectedBatches.value.length} 个批次提交认证申请`)
}

const startGrade = () => {
  ElMessage.success('已启动AI分级流程')
}

const loadAIBasis = () => {
  ElMessage.success('已加载AI分级依据数据')
}

const viewAIImage = () => {
  showAIImageDialog.value = true
}

const updateHeatmap = () => {
  ElMessage.success('热力图已更新')
}

const syncFromBreeding = () => {
  ElMessage.success('正在同步养殖数据...')
}

const viewSeedlingLink = () => {
  ElMessage.info('跳转到苗种溯源页面')
}

const viewBreedingLink = () => {
  ElMessage.info('跳转到养殖记录页面')
}

const viewAlertLink = () => {
  ElMessage.info('跳转到预警管理页面')
}

const viewTraceSource = (row, type) => {
  if (type === 'seedling') {
    ElMessage.info(`查看批次 ${row.batchNo} 的苗种来源: ${row.seedlingSource}`)
  } else {
    ElMessage.info(`查看批次 ${row.batchNo} 的养殖记录`)
  }
}

const refreshSuggestion = () => {
  ElMessage.success('AI建议已刷新')
}

const applySuggestion = (item) => {
  ElMessage.success(`已应用建议: ${item.title}`)
}

const updatePrediction = () => {
  ElMessage.success('销售预测数据已更新')
}

const generateSalesPlan = () => {
  ElMessage.success('已生成销售计划，请在产业服务模块查看详情')
}

const viewPredictionDetail = () => {
  ElMessage.info('销售预测详细分析功能开发中...')
}

const saveSettings = () => {
  showSettingsDialog.value = false
  ElMessage.success('分级设置已保存')
}

const refreshData = () => {
  loading.value = true
  setTimeout(() => {
    loading.value = false
    ElMessage.success('数据已刷新')
  }, 1000)
}

const handleResize = () => {
  if (gradeChart) gradeChart.resize()
  if (drillChart) drillChart.resize()
}

watch(chartView, () => {
  nextTick(() => {
    initGradeChart()
  })
})

onMounted(() => {
  nextTick(() => {
    initGradeChart()
  })
  window.addEventListener('resize', handleResize)
})

onUnmounted(() => {
  if (gradeChart) gradeChart.dispose()
  if (drillChart) drillChart.dispose()
  window.removeEventListener('resize', handleResize)
})
</script>

<style scoped>
.product-grade-page {
  background: transparent;
}

.stats-grid {
  display: grid;
  grid-template-columns: repeat(6, 1fr);
  gap: 15px;
  margin-bottom: 20px;
}

.stat-item {
  background: rgba(10, 30, 60, 0.6);
  border: 1px solid rgba(0, 150, 255, 0.2);
  border-radius: 12px;
  padding: 20px;
  cursor: pointer;
  transition: all 0.3s;
  position: relative;
  overflow: hidden;
}

.stat-item:hover {
  border-color: rgba(0, 255, 255, 0.5);
  transform: translateY(-3px);
  box-shadow: 0 8px 25px rgba(0, 150, 255, 0.2);
}

.stat-item::before {
  content: '';
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  height: 3px;
}

.premium-stat::before { background: linear-gradient(90deg, #ffd700, #ffed4a); }
.accuracy-stat::before { background: linear-gradient(90deg, #00ff88, #00ffcc); }
.label-stat::before { background: linear-gradient(90deg, #409eff, #66b1ff); }
.cert-stat::before { background: linear-gradient(90deg, #67c23a, #85ce61); }
.ai-stat::before { background: linear-gradient(90deg, #e6a23c, #f0c78a); }
.trace-stat::before { background: linear-gradient(90deg, #909399, #b4b4b4); }

.stat-icon {
  font-size: 28px;
  margin-bottom: 10px;
}

.stat-value {
  font-size: 28px;
  font-weight: 700;
  color: #00ffff;
  margin-bottom: 5px;
}

.stat-label {
  font-size: 14px;
  color: rgba(160, 208, 255, 0.8);
  margin-bottom: 8px;
}

.stat-trend {
  font-size: 12px;
  font-weight: 600;
}

.stat-trend.positive {
  color: #00ff88;
}

.stat-drill {
  font-size: 11px;
  color: rgba(0, 255, 255, 0.6);
  margin-top: 8px;
  opacity: 0;
  transition: opacity 0.3s;
}

.stat-item:hover .stat-drill {
  opacity: 1;
}

.main-content-grid {
  display: grid;
  grid-template-columns: 1fr 400px;
  gap: 20px;
}

.left-section {
  display: flex;
  flex-direction: column;
  gap: 20px;
}

.right-section {
  display: flex;
  flex-direction: column;
  gap: 20px;
}

.tech-card {
  background: rgba(10, 30, 60, 0.6);
  border: 1px solid rgba(0, 150, 255, 0.2);
  border-radius: 12px;
  overflow: hidden;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 15px 20px;
  border-bottom: 1px solid rgba(0, 150, 255, 0.15);
  background: rgba(0, 40, 80, 0.3);
}

.card-header h3 {
  color: #00ffff;
  font-size: 16px;
  font-weight: 600;
  margin: 0;
}

.card-actions {
  display: flex;
  gap: 10px;
  align-items: center;
}

.card-body {
  padding: 20px;
}

.ai-basis-grid {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 15px;
  margin-bottom: 20px;
}

.basis-item {
  background: rgba(0, 40, 80, 0.4);
  border-radius: 10px;
  padding: 15px;
  border: 1px solid rgba(0, 150, 255, 0.15);
}

.basis-header {
  display: flex;
  align-items: center;
  gap: 10px;
  margin-bottom: 12px;
}

.basis-icon {
  font-size: 20px;
}

.basis-name {
  color: #e0f7ff;
  font-size: 14px;
  font-weight: 600;
  flex: 1;
}

.basis-score {
  font-size: 16px;
  font-weight: 700;
  padding: 2px 8px;
  border-radius: 4px;
}

.basis-score.excellent {
  background: rgba(0, 255, 136, 0.2);
  color: #00ff88;
}

.basis-score.good {
  background: rgba(64, 158, 255, 0.2);
  color: #409eff;
}

.basis-score.medium {
  background: rgba(230, 162, 60, 0.2);
  color: #e6a23c;
}

.basis-score.low {
  background: rgba(245, 108, 108, 0.2);
  color: #f56c6c;
}

.basis-detail {
  margin-bottom: 10px;
}

.detail-row {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 4px 0;
  font-size: 12px;
}

.detail-label {
  color: rgba(160, 208, 255, 0.8);
}

.detail-value {
  color: #e0f7ff;
  font-weight: 500;
  display: flex;
  align-items: center;
  gap: 5px;
}

.detail-standard {
  color: rgba(160, 208, 255, 0.5);
  font-size: 11px;
}

.color-dot {
  width: 12px;
  height: 12px;
  border-radius: 50%;
  display: inline-block;
}

.basis-bar {
  height: 6px;
  background: rgba(0, 40, 80, 0.6);
  border-radius: 3px;
  overflow: hidden;
}

.bar-fill {
  height: 100%;
  border-radius: 3px;
  transition: width 0.5s ease;
}

.bar-fill.excellent {
  background: linear-gradient(90deg, #00ff88, #00ffcc);
}

.bar-fill.good {
  background: linear-gradient(90deg, #409eff, #66b1ff);
}

.bar-fill.medium {
  background: linear-gradient(90deg, #e6a23c, #f0c78a);
}

.bar-fill.low {
  background: linear-gradient(90deg, #f56c6c, #fab6b6);
}

.ai-conclusion {
  background: linear-gradient(135deg, rgba(0, 60, 120, 0.4), rgba(0, 40, 80, 0.6));
  border-radius: 10px;
  padding: 15px;
  border: 1px solid rgba(0, 150, 255, 0.2);
}

.conclusion-header {
  display: flex;
  align-items: center;
  gap: 10px;
  margin-bottom: 15px;
}

.conclusion-icon {
  font-size: 24px;
}

.conclusion-title {
  color: #00ffff;
  font-size: 16px;
  font-weight: 600;
}

.conclusion-content {
  display: grid;
  grid-template-columns: auto 1fr;
  gap: 15px;
  align-items: start;
}

.conclusion-grade {
  text-align: center;
  padding: 15px 25px;
  border-radius: 10px;
  background: rgba(0, 40, 80, 0.5);
}

.conclusion-grade.premium {
  border: 2px solid #ffd700;
}

.conclusion-grade.grade1 {
  border: 2px solid #c0c0c0;
}

.conclusion-grade.grade2 {
  border: 2px solid #cd7f32;
}

.conclusion-grade.grade3 {
  border: 2px solid #808080;
}

.grade-label {
  display: block;
  font-size: 12px;
  color: rgba(160, 208, 255, 0.8);
  margin-bottom: 5px;
}

.grade-value {
  display: block;
  font-size: 24px;
  font-weight: 700;
  color: #ffd700;
}

.conclusion-confidence {
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.confidence-label {
  font-size: 12px;
  color: rgba(160, 208, 255, 0.8);
}

.confidence-value {
  font-size: 18px;
  font-weight: 700;
  color: #00ff88;
}

.confidence-bar {
  height: 6px;
  background: rgba(0, 40, 80, 0.6);
  border-radius: 3px;
  overflow: hidden;
}

.conclusion-reason {
  grid-column: 1 / -1;
  margin-top: 10px;
}

.reason-label {
  font-size: 12px;
  color: rgba(160, 208, 255, 0.8);
  margin-right: 8px;
}

.reason-text {
  font-size: 13px;
  color: #e0f7ff;
  line-height: 1.6;
}

.heatmap-container {
  background: rgba(0, 40, 80, 0.3);
  border-radius: 10px;
  padding: 15px;
}

.heatmap-legend {
  display: flex;
  align-items: center;
  gap: 15px;
  margin-bottom: 15px;
  flex-wrap: wrap;
}

.legend-label {
  color: rgba(160, 208, 255, 0.8);
  font-size: 13px;
}

.legend-scale {
  display: flex;
  gap: 12px;
}

.scale-item {
  font-size: 12px;
  padding: 4px 10px;
  border-radius: 4px;
}

.scale-item.gold { background: rgba(255, 215, 0, 0.2); color: #ffd700; }
.scale-item.silver { background: rgba(192, 192, 192, 0.2); color: #c0c0c0; }
.scale-item.bronze { background: rgba(205, 127, 50, 0.2); color: #cd7f32; }
.scale-item.iron { background: rgba(128, 128, 128, 0.2); color: #808080; }

.heatmap-grid {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 12px;
}

.heatmap-zone {
  padding: 15px;
  border-radius: 8px;
  cursor: pointer;
  transition: all 0.3s;
  text-align: center;
}

.heatmap-zone:hover {
  transform: scale(1.02);
  box-shadow: 0 4px 15px rgba(0, 150, 255, 0.3);
}

.heatmap-zone.premium { background: linear-gradient(135deg, rgba(255, 215, 0, 0.3), rgba(255, 237, 74, 0.2)); border: 1px solid rgba(255, 215, 0, 0.4); }
.heatmap-zone.grade1 { background: linear-gradient(135deg, rgba(192, 192, 192, 0.3), rgba(211, 211, 211, 0.2)); border: 1px solid rgba(192, 192, 192, 0.4); }
.heatmap-zone.grade2 { background: linear-gradient(135deg, rgba(205, 127, 50, 0.3), rgba(222, 184, 135, 0.2)); border: 1px solid rgba(205, 127, 50, 0.4); }
.heatmap-zone.grade3 { background: linear-gradient(135deg, rgba(128, 128, 128, 0.3), rgba(169, 169, 169, 0.2)); border: 1px solid rgba(128, 128, 128, 0.4); }

.zone-name { font-size: 14px; font-weight: 600; color: #e0f7ff; margin-bottom: 5px; }
.zone-grade { font-size: 16px; font-weight: 700; margin-bottom: 5px; }
.heatmap-zone.premium .zone-grade { color: #ffd700; }
.heatmap-zone.grade1 .zone-grade { color: #c0c0c0; }
.heatmap-zone.grade2 .zone-grade { color: #cd7f32; }
.heatmap-zone.grade3 .zone-grade { color: #808080; }
.zone-count { font-size: 12px; color: rgba(160, 208, 255, 0.8); margin-bottom: 3px; }
.zone-quality { font-size: 11px; color: rgba(160, 208, 255, 0.6); }
.zone-cert { font-size: 11px; color: #00ff88; margin-top: 5px; display: flex; align-items: center; justify-content: center; gap: 3px; }

.batch-actions {
  display: flex;
  align-items: center;
  gap: 15px;
  padding: 12px 15px;
  background: rgba(0, 100, 200, 0.15);
  border-radius: 8px;
  margin-bottom: 15px;
}

.selected-count {
  color: #00ffff;
  font-size: 14px;
  font-weight: 600;
}

.batch-cell { line-height: 1.4; }
.batch-no { color: #e0f7ff; font-weight: 600; }
.batch-date { color: rgba(160, 208, 255, 0.6); font-size: 11px; }

.grade-badge {
  display: flex;
  align-items: center;
  gap: 5px;
  padding: 4px 10px;
  border-radius: 6px;
}

.grade-badge.premium { background: rgba(255, 215, 0, 0.2); }
.grade-badge.grade1 { background: rgba(192, 192, 192, 0.2); }
.grade-badge.grade2 { background: rgba(205, 127, 50, 0.2); }
.grade-badge.grade3 { background: rgba(128, 128, 128, 0.2); }

.grade-icon { font-size: 14px; }
.grade-text { font-size: 12px; font-weight: 600; }
.grade-badge.premium .grade-text { color: #ffd700; }
.grade-badge.grade1 .grade-text { color: #c0c0c0; }
.grade-badge.grade2 .grade-text { color: #cd7f32; }
.grade-badge.grade3 .grade-text { color: #808080; }

.weight-cell, .fat-cell { line-height: 1.4; }
.weight-value, .fat-value { color: #e0f7ff; font-weight: 600; }
.weight-trend { font-size: 11px; }
.weight-trend.positive { color: #00ff88; }
.weight-trend.stable { color: #a0d0ff; }
.weight-trend.negative { color: #f56c6c; }
.fat-status { font-size: 11px; display: block; }
.fat-status.normal { color: #00ff88; }
.fat-status.warning { color: #e6a23c; }
.fat-status.error { color: #f56c6c; }

.score-cell { text-align: center; }
.score-value { font-size: 16px; font-weight: 700; }
.score-value.excellent { color: #00ff88; }
.score-value.good { color: #409eff; }
.score-value.medium { color: #e6a23c; }
.score-value.low { color: #f56c6c; }

.status-flow {
  display: flex;
  align-items: center;
  gap: 3px;
  font-size: 10px;
}

.flow-step {
  display: flex;
  flex-direction: column;
  align-items: center;
  padding: 3px 5px;
  border-radius: 4px;
  background: rgba(0, 40, 80, 0.4);
}

.flow-step.completed { background: rgba(0, 255, 136, 0.15); }
.flow-step.current { background: rgba(64, 158, 255, 0.2); border: 1px solid #409eff; }
.flow-step.pending { opacity: 0.5; }

.step-icon {
  width: 16px;
  height: 16px;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 10px;
  font-weight: 600;
}

.flow-step.completed .step-icon { background: #00ff88; color: #000; }
.flow-step.current .step-icon { background: #409eff; color: #fff; }
.flow-step.pending .step-icon { background: rgba(160, 208, 255, 0.3); color: #a0d0ff; }

.step-name { color: rgba(160, 208, 255, 0.8); margin-top: 2px; }
.flow-arrow { color: rgba(0, 150, 255, 0.4); font-size: 10px; }

.trace-cell { display: flex; flex-direction: column; gap: 3px; }
.trace-source {
  font-size: 11px;
  color: #409eff;
  cursor: pointer;
  display: flex;
  align-items: center;
  gap: 3px;
}
.trace-source:hover { color: #66b1ff; text-decoration: underline; }

.blockchain-trace-cell {
  text-align: center;
  padding: 5px;
}

.trace-qr {
  display: inline-flex;
  align-items: center;
  gap: 4px;
  padding: 4px 10px;
  background: rgba(0, 255, 136, 0.15);
  border: 1px solid rgba(0, 255, 136, 0.3);
  border-radius: 4px;
  cursor: pointer;
  transition: all 0.3s;
  margin-bottom: 5px;
}

.trace-qr:hover {
  transform: scale(1.05);
  box-shadow: 0 0 10px rgba(0, 255, 255, 0.3);
}

.qr-icon { font-size: 14px; }
.qr-text { font-size: 11px; color: #00ff88; }

.trace-code {
  font-size: 10px;
  color: rgba(160, 208, 255, 0.7);
  margin-bottom: 3px;
}

.code-label { margin-right: 3px; }
.code-value { font-family: monospace; color: #00ffff; }

.blockchain-status {
  display: inline-flex;
  align-items: center;
  gap: 3px;
  font-size: 10px;
  padding: 2px 6px;
  border-radius: 3px;
}

.blockchain-status.verified {
  background: rgba(0, 255, 136, 0.1);
  color: #00ff88;
}

.blockchain-status.pending {
  background: rgba(230, 162, 60, 0.1);
  color: #e6a23c;
}

.status-icon { font-size: 10px; }

.blockchain-trace-cell.pending {
  display: flex;
  justify-content: center;
  align-items: center;
  padding: 10px 0;
}

.gen-icon { font-size: 12px; margin-right: 3px; }

.table-footer {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-top: 20px;
  padding-top: 15px;
  border-top: 1px solid rgba(0, 150, 255, 0.2);
}

.table-summary { color: rgba(160, 208, 255, 0.8); font-size: 14px; }
.summary-gold { color: #ffd700; font-weight: 700; }
.summary-anomaly { color: #f56c6c; font-weight: 700; }

.grade-chart { height: 250px; }

.chart-drilldown {
  margin-top: 15px;
  padding: 15px;
  background: rgba(0, 40, 80, 0.4);
  border-radius: 8px;
  border: 1px solid rgba(0, 150, 255, 0.2);
}

.drilldown-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 12px;
}

.drilldown-title { color: #00ffff; font-size: 14px; font-weight: 600; }
.drilldown-content { display: grid; grid-template-columns: repeat(3, 1fr); gap: 10px; }
.drill-item { display: flex; justify-content: space-between; padding: 8px 10px; background: rgba(0, 30, 60, 0.4); border-radius: 6px; }
.drill-label { color: rgba(160, 208, 255, 0.8); font-size: 12px; }
.drill-value { color: #e0f7ff; font-size: 12px; font-weight: 600; }

.effect-metrics { display: flex; flex-direction: column; gap: 15px; margin-bottom: 20px; }
.effect-item { padding: 12px; background: rgba(0, 40, 80, 0.4); border-radius: 8px; border: 1px solid rgba(0, 150, 255, 0.15); }
.effect-header { display: flex; align-items: center; gap: 8px; margin-bottom: 8px; }
.effect-icon { font-size: 16px; }
.effect-name { color: #e0f7ff; font-size: 13px; font-weight: 500; }
.effect-value { display: flex; align-items: center; gap: 10px; margin-bottom: 8px; }
.value-main { font-size: 22px; font-weight: 700; color: #00ff88; }
.value-trend { font-size: 11px; }
.value-trend.positive { color: #00ff88; }
.effect-bar { height: 6px; }
.bar-bg { height: 100%; background: rgba(0, 40, 80, 0.6); border-radius: 3px; overflow: hidden; }
.bar-fill.ai { background: linear-gradient(90deg, #00ff88, #00ffcc); }

.effect-summary {
  padding: 12px;
  background: linear-gradient(135deg, rgba(0, 60, 120, 0.3), rgba(0, 40, 80, 0.4));
  border-radius: 8px;
  border: 1px solid rgba(0, 150, 255, 0.2);
}

.summary-title { color: #00ffff; font-size: 13px; font-weight: 600; margin-bottom: 8px; }
.summary-content { color: rgba(160, 208, 255, 0.9); font-size: 12px; line-height: 1.6; }
.highlight { color: #00ff88; font-weight: 600; }

.link-status { display: flex; flex-direction: column; gap: 12px; margin-bottom: 15px; }
.link-item { padding: 12px; background: rgba(0, 40, 80, 0.4); border-radius: 8px; border: 1px solid rgba(0, 150, 255, 0.15); }
.link-header { display: flex; align-items: center; gap: 10px; margin-bottom: 8px; }
.link-icon { font-size: 18px; }
.link-name { color: #e0f7ff; font-size: 14px; font-weight: 500; flex: 1; }
.link-detail { display: flex; justify-content: space-between; align-items: center; }
.detail-text { color: rgba(160, 208, 255, 0.8); font-size: 12px; }

.link-suggestion {
  padding: 12px;
  background: linear-gradient(135deg, rgba(230, 162, 60, 0.1), rgba(240, 199, 138, 0.1));
  border-radius: 8px;
  border: 1px solid rgba(230, 162, 60, 0.3);
}

.suggestion-header { display: flex; align-items: center; gap: 8px; margin-bottom: 8px; }
.suggestion-icon { font-size: 16px; }
.suggestion-title { color: #e6a23c; font-size: 13px; font-weight: 600; }
.suggestion-content { color: rgba(160, 208, 255, 0.9); font-size: 12px; line-height: 1.5; }

.suggestion-list { display: flex; flex-direction: column; gap: 12px; }
.suggestion-card .suggestion-item {
  display: flex;
  align-items: flex-start;
  gap: 12px;
  padding: 12px;
  background: rgba(0, 40, 80, 0.4);
  border-radius: 8px;
  border: 1px solid rgba(0, 150, 255, 0.15);
}

.suggestion-card .suggestion-icon { font-size: 20px; flex-shrink: 0; }
.suggestion-card .suggestion-content { flex: 1; }
.suggestion-card .suggestion-title { color: #e0f7ff; font-size: 13px; font-weight: 600; margin-bottom: 4px; }
.suggestion-card .suggestion-desc { color: rgba(160, 208, 255, 0.8); font-size: 12px; line-height: 1.4; }

.sales-prediction-card .prediction-summary {
  margin-bottom: 15px;
}

.sales-prediction-card .summary-row {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 15px;
}

.sales-prediction-card .summary-item {
  background: rgba(0, 40, 80, 0.4);
  border-radius: 8px;
  padding: 12px;
  text-align: center;
}

.sales-prediction-card .summary-label {
  display: block;
  font-size: 12px;
  color: rgba(160, 208, 255, 0.8);
  margin-bottom: 5px;
}

.sales-prediction-card .summary-value {
  display: block;
  font-size: 20px;
  font-weight: 700;
  color: #00ffff;
  margin-bottom: 3px;
}

.sales-prediction-card .summary-trend {
  font-size: 11px;
  font-weight: 600;
}

.sales-prediction-card .summary-trend.positive { color: #00ff88; }
.sales-prediction-card .summary-trend.negative { color: #f56c6c; }

.sales-prediction-card .prediction-by-grade {
  display: flex;
  flex-direction: column;
  gap: 10px;
  margin-bottom: 15px;
}

.sales-prediction-card .grade-prediction-item {
  background: rgba(0, 40, 80, 0.4);
  border-radius: 8px;
  padding: 12px;
  border: 1px solid rgba(0, 150, 255, 0.15);
}

.sales-prediction-card .grade-prediction-item .grade-header {
  display: flex;
  align-items: center;
  gap: 8px;
  margin-bottom: 10px;
}

.sales-prediction-card .grade-prediction-item .grade-icon { font-size: 16px; }
.sales-prediction-card .grade-prediction-item .grade-name { color: #e0f7ff; font-size: 13px; font-weight: 600; flex: 1; }
.sales-prediction-card .grade-prediction-item .grade-ratio { color: #00ffff; font-size: 14px; font-weight: 700; }

.sales-prediction-card .grade-prediction-item .grade-detail {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 8px;
  margin-bottom: 10px;
}

.sales-prediction-card .grade-prediction-item .detail-row {
  text-align: center;
}

.sales-prediction-card .grade-prediction-item .detail-label {
  display: block;
  font-size: 10px;
  color: rgba(160, 208, 255, 0.6);
  margin-bottom: 2px;
}

.sales-prediction-card .grade-prediction-item .detail-value {
  font-size: 12px;
  color: #e0f7ff;
  font-weight: 500;
}

.sales-prediction-card .grade-prediction-item .detail-value.price { color: #ffd700; }
.sales-prediction-card .grade-prediction-item .detail-value.high { color: #00ff88; }
.sales-prediction-card .grade-prediction-item .detail-value.medium { color: #409eff; }
.sales-prediction-card .grade-prediction-item .detail-value.low { color: #e6a23c; }

.sales-prediction-card .grade-prediction-item .grade-bar {
  height: 4px;
  background: rgba(0, 40, 80, 0.6);
  border-radius: 2px;
  overflow: hidden;
}

.sales-prediction-card .grade-prediction-item .bar-fill.excellent { background: linear-gradient(90deg, #ffd700, #ffed4a); }
.sales-prediction-card .grade-prediction-item .bar-fill.good { background: linear-gradient(90deg, #c0c0c0, #d3d3d3); }
.sales-prediction-card .grade-prediction-item .bar-fill.medium { background: linear-gradient(90deg, #cd7f32, #deb887); }
.sales-prediction-card .grade-prediction-item .bar-fill.low { background: linear-gradient(90deg, #808080, #a9a9a9); }

.sales-prediction-card .prediction-factors {
  background: rgba(0, 40, 80, 0.3);
  border-radius: 8px;
  padding: 12px;
  margin-bottom: 15px;
}

.sales-prediction-card .factors-header {
  display: flex;
  align-items: center;
  gap: 8px;
  margin-bottom: 10px;
}

.sales-prediction-card .factors-icon { font-size: 14px; }
.sales-prediction-card .factors-title { color: #00ffff; font-size: 13px; font-weight: 600; }

.sales-prediction-card .factors-list {
  display: flex;
  flex-direction: column;
  gap: 6px;
}

.sales-prediction-card .factor-item {
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 6px 10px;
  background: rgba(0, 30, 60, 0.4);
  border-radius: 4px;
}

.sales-prediction-card .factor-icon { font-size: 12px; }
.sales-prediction-card .factor-text { flex: 1; font-size: 11px; color: rgba(160, 208, 255, 0.9); }
.sales-prediction-card .factor-impact { font-size: 11px; font-weight: 600; }
.sales-prediction-card .factor-impact.positive { color: #00ff88; }
.sales-prediction-card .factor-impact.negative { color: #f56c6c; }

.sales-prediction-card .prediction-actions {
  display: flex;
  gap: 10px;
}

.tech-dialog :deep(.el-dialog) {
  background: rgba(10, 30, 60, 0.95);
  border: 1px solid rgba(0, 150, 255, 0.3);
  border-radius: 12px;
}

.tech-dialog :deep(.el-dialog__header) {
  border-bottom: 1px solid rgba(0, 150, 255, 0.2);
  padding: 15px 20px;
}

.tech-dialog :deep(.el-dialog__title) {
  color: #00ffff;
  font-size: 16px;
  font-weight: 600;
}

.tech-dialog :deep(.el-dialog__body) {
  padding: 20px;
  color: #e0f7ff;
}

.detail-content { display: flex; flex-direction: column; gap: 20px; }
.detail-section h4 { color: #00ffff; font-size: 14px; font-weight: 600; margin-bottom: 12px; padding-bottom: 8px; border-bottom: 1px solid rgba(0, 150, 255, 0.2); }
.info-grid { display: grid; grid-template-columns: repeat(2, 1fr); gap: 12px; }
.info-item { display: flex; gap: 10px; }
.info-item .label { color: rgba(160, 208, 255, 0.8); font-size: 13px; }
.info-item .value { color: #e0f7ff; font-size: 13px; font-weight: 500; }
.info-item .value.premium { color: #ffd700; }
.info-item .value.grade1 { color: #c0c0c0; }
.info-item .value.grade2 { color: #cd7f32; }
.info-item .value.grade3 { color: #808080; }

.trace-links { display: flex; flex-direction: column; gap: 10px; }
.trace-link {
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 10px 15px;
  background: rgba(0, 40, 80, 0.4);
  border-radius: 8px;
  color: #409eff;
  cursor: pointer;
  transition: all 0.3s;
}
.trace-link:hover { background: rgba(0, 60, 120, 0.4); color: #66b1ff; }

.settings-content { display: flex; flex-direction: column; gap: 25px; }
.setting-group h4 { color: #00ffff; font-size: 14px; font-weight: 600; margin-bottom: 15px; }
.threshold-settings { display: flex; flex-direction: column; gap: 15px; }
.threshold-item { display: flex; align-items: center; gap: 15px; }
.threshold-label { color: rgba(160, 208, 255, 0.8); font-size: 13px; width: 80px; flex-shrink: 0; }
.switch-settings { display: grid; grid-template-columns: repeat(2, 1fr); gap: 12px; }
.switch-item { display: flex; justify-content: space-between; align-items: center; padding: 10px 15px; background: rgba(0, 40, 80, 0.4); border-radius: 8px; }
.switch-label { color: #e0f7ff; font-size: 13px; }
.link-settings { display: flex; flex-direction: column; gap: 10px; }
.link-setting-item { padding: 8px 0; }
.link-setting-item :deep(.el-checkbox__label) { color: rgba(160, 208, 255, 0.9); }

.drill-content { display: flex; flex-direction: column; gap: 20px; }
.drill-chart { height: 200px; }
.drill-table { margin-top: 10px; }

.ai-image-content { display: grid; grid-template-columns: 2fr 1fr; gap: 20px; }
.image-main { min-height: 300px; }
.image-placeholder {
  height: 100%;
  min-height: 300px;
  background: linear-gradient(135deg, rgba(0, 40, 80, 0.6), rgba(0, 60, 120, 0.4));
  border-radius: 12px;
  display: flex;
  align-items: center;
  justify-content: center;
  border: 2px dashed rgba(0, 150, 255, 0.3);
}
.placeholder-content { display: flex; flex-direction: column; align-items: center; gap: 10px; text-align: center; }
.placeholder-icon { font-size: 48px; }
.placeholder-text { color: #00ffff; font-size: 16px; font-weight: 600; }
.placeholder-desc { color: rgba(160, 208, 255, 0.6); font-size: 12px; }
.image-analysis { padding: 15px; background: rgba(0, 40, 80, 0.4); border-radius: 10px; }
.image-analysis h4 { color: #00ffff; font-size: 14px; font-weight: 600; margin-bottom: 15px; }
.analysis-items { display: flex; flex-direction: column; gap: 10px; }
.analysis-item { display: flex; justify-content: space-between; padding: 10px; background: rgba(0, 30, 60, 0.4); border-radius: 6px; }
.analysis-label { color: rgba(160, 208, 255, 0.8); font-size: 13px; }
.analysis-value { color: #00ff88; font-size: 13px; font-weight: 500; }

@media (max-width: 1400px) {
  .stats-grid { grid-template-columns: repeat(3, 1fr); }
  .main-content-grid { grid-template-columns: 1fr; }
  .ai-basis-grid { grid-template-columns: 1fr; }
}

@media (max-width: 768px) {
  .stats-grid { grid-template-columns: repeat(2, 1fr); }
  .heatmap-grid { grid-template-columns: repeat(2, 1fr); }
  .switch-settings { grid-template-columns: 1fr; }
  .info-grid { grid-template-columns: 1fr; }
  .ai-image-content { grid-template-columns: 1fr; }
}
</style>

