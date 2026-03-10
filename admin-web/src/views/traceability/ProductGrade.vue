<template>
  <div class="page-container product-grade-page">
    <!-- 压缩的头部 -->
    <div class="page-header">
      <div class="header-content">
        <h1 class="page-title">产品智能分级</h1>
        <p class="page-subtitle">AI视觉识别 · 精准分级 · 全程追溯 · 闭环管理</p>
      </div>
      <div class="header-actions">
        <el-button size="small" type="primary" :icon="Plus" @click="startGrade">开始分级</el-button>
        <el-button size="small" type="success" :icon="Download" @click="batchExport">导出</el-button>
        <el-button size="small" type="warning" :icon="Printer" @click="batchPrint">打印标签</el-button>
        <el-button size="small" type="info" :icon="Setting" @click="showSettingsDialog = true">设置</el-button>
        <el-button size="small" :icon="Refresh" @click="refreshData" :loading="loading">刷新</el-button>
      </div>
    </div>

    <!-- 压缩的指标卡片 - 2行3列 -->
    <div class="stats-grid">
      <div class="stat-item premium-stat" @click="drillDown('premium')">
        <div class="stat-icon">🥇</div>
        <div class="stat-content">
          <div class="stat-value">{{ premiumCount }}</div>
          <div class="stat-label">特级产品</div>
        </div>
        <div class="stat-trend positive">+{{ premiumTrend }}%</div>
      </div>
      <div class="stat-item accuracy-stat" @click="drillDown('accuracy')">
        <div class="stat-icon">🎯</div>
        <div class="stat-content">
          <div class="stat-value">{{ accuracyRate }}%</div>
          <div class="stat-label">分级准确率</div>
        </div>
        <div class="stat-trend positive">+{{ accuracyTrend }}%</div>
      </div>
      <div class="stat-item label-stat" @click="drillDown('label')">
        <div class="stat-icon">🏷️</div>
        <div class="stat-content">
          <div class="stat-value">{{ labelRate }}%</div>
          <div class="stat-label">标签生成率</div>
        </div>
        <div class="stat-trend positive">+{{ labelTrend }}%</div>
      </div>
      <div class="stat-item cert-stat" @click="drillDown('cert')">
        <div class="stat-icon">✅</div>
        <div class="stat-content">
          <div class="stat-value">{{ certRate }}%</div>
          <div class="stat-label">认证通过率</div>
        </div>
        <div class="stat-trend positive">+{{ certTrend }}%</div>
      </div>
      <div class="stat-item ai-stat" @click="drillDown('ai')">
        <div class="stat-icon">🤖</div>
        <div class="stat-content">
          <div class="stat-value">{{ aiEfficiency }}%</div>
          <div class="stat-label">AI效率提升</div>
        </div>
        <div class="stat-trend positive">+{{ aiTrend }}%</div>
      </div>
      <div class="stat-item trace-stat" @click="drillDown('trace')">
        <div class="stat-icon">🔗</div>
        <div class="stat-content">
          <div class="stat-value">{{ traceRate }}%</div>
          <div class="stat-label">溯源关联率</div>
        </div>
        <div class="stat-trend positive">+{{ traceTrend }}%</div>
      </div>
    </div>

    <!-- 三列布局：左:中:右 = 3:4:3 -->
    <div class="three-col-layout">
      <!-- 左侧列 (3份) - AI分级依据 + 分级热力图 -->
      <div class="col-left">
        <!-- AI分级依据卡片 -->
        <div class="tech-card ai-basis-card">
          <div class="card-header">
            <h3>🔬 AI 分级依据</h3>
            <div class="card-actions">
              <el-select v-model="selectedBatch" size="small" style="width: 130px;" @change="loadAIBasis">
                <el-option v-for="batch in batches" :key="batch.id" :label="batch.name" :value="batch.id" />
              </el-select>
              <el-button size="small" type="primary" :icon="View" @click="viewAIImage">影像</el-button>
            </div>
          </div>
          <div class="card-body">
            <div class="ai-basis-grid">
              <div class="basis-item size-item">
                <div class="basis-header">
                  <span class="basis-icon">📏</span>
                  <span class="basis-name">大小</span>
                  <span class="basis-score" :class="aiBasis.size.level">{{ aiBasis.size.score }}分</span>
                </div>
                <div class="basis-detail">
                  <div class="detail-row">
                    <span class="detail-label">体长</span>
                    <span class="detail-value">{{ aiBasis.size.length }}cm</span>
                  </div>
                  <div class="detail-row">
                    <span class="detail-label">体重</span>
                    <span class="detail-value">{{ aiBasis.size.weight }}g</span>
                  </div>
                </div>
                <div class="basis-bar">
                  <div class="bar-fill" :style="{ width: aiBasis.size.percent + '%' }" :class="aiBasis.size.level"></div>
                </div>
              </div>

              <div class="basis-item fat-item">
                <div class="basis-header">
                  <span class="basis-icon">💧</span>
                  <span class="basis-name">脂肪</span>
                  <span class="basis-score" :class="aiBasis.fat.level">{{ aiBasis.fat.score }}分</span>
                </div>
                <div class="basis-detail">
                  <div class="detail-row">
                    <span class="detail-label">含量</span>
                    <span class="detail-value">{{ aiBasis.fat.value }}%</span>
                  </div>
                  <div class="detail-row">
                    <span class="detail-label">均匀度</span>
                    <span class="detail-value">{{ aiBasis.fat.uniformity }}%</span>
                  </div>
                </div>
                <div class="basis-bar">
                  <div class="bar-fill" :style="{ width: aiBasis.fat.percent + '%' }" :class="aiBasis.fat.level"></div>
                </div>
              </div>

              <div class="basis-item color-item">
                <div class="basis-header">
                  <span class="basis-icon">🎨</span>
                  <span class="basis-name">色泽</span>
                  <span class="basis-score" :class="aiBasis.color.level">{{ aiBasis.color.score }}分</span>
                </div>
                <div class="basis-detail">
                  <div class="detail-row">
                    <span class="detail-label">均匀度</span>
                    <span class="detail-value">{{ aiBasis.color.uniformity }}%</span>
                  </div>
                  <div class="detail-row">
                    <span class="detail-label">新鲜度</span>
                    <span class="detail-value">{{ aiBasis.color.freshness }}%</span>
                  </div>
                </div>
                <div class="basis-bar">
                  <div class="bar-fill" :style="{ width: aiBasis.color.percent + '%' }" :class="aiBasis.color.level"></div>
                </div>
              </div>

              <div class="basis-item texture-item">
                <div class="basis-header">
                  <span class="basis-icon">🫀</span>
                  <span class="basis-name">肉质</span>
                  <span class="basis-score" :class="aiBasis.texture.level">{{ aiBasis.texture.score }}分</span>
                </div>
                <div class="basis-detail">
                  <div class="detail-row">
                    <span class="detail-label">纹理</span>
                    <span class="detail-value">{{ aiBasis.texture.density }}</span>
                  </div>
                  <div class="detail-row">
                    <span class="detail-label">弹性</span>
                    <span class="detail-value">{{ aiBasis.texture.elasticity }}</span>
                  </div>
                </div>
                <div class="basis-bar">
                  <div class="bar-fill" :style="{ width: aiBasis.texture.percent + '%' }" :class="aiBasis.texture.level"></div>
                </div>
              </div>
            </div>

            <div class="ai-conclusion">
              <div class="conclusion-grade" :class="aiConclusion.grade">
                <span class="grade-label">{{ aiConclusion.gradeText }}</span>
                <span class="grade-confidence">{{ aiConclusion.confidence }}%</span>
              </div>
              <div class="conclusion-reason">{{ aiConclusion.reason }}</div>
            </div>
          </div>
        </div>

        <!-- 产品分级热力图 -->
        <div class="tech-card heatmap-card">
          <div class="card-header">
            <h3>🗺️ 分级热力图</h3>
            <div class="card-actions">
              <el-select v-model="heatmapView" size="small" style="width: 90px;" @change="updateHeatmap">
                <el-option label="等级" value="grade" />
                <el-option label="质量" value="quality" />
              </el-select>
            </div>
          </div>
          <div class="card-body">
            <div class="heatmap-grid">
              <div v-for="(zone, index) in heatmapZones" :key="index"
                class="heatmap-zone"
                :class="zone.grade"
                @click="filterByZone(zone)">
                <div class="zone-name">{{ zone.name }}</div>
                <div class="zone-grade">{{ zone.gradeText }}</div>
                <div class="zone-count">{{ zone.count }}批</div>
              </div>
            </div>
          </div>
        </div>
      </div>

      <!-- 中间列 (4份) - 产品分级列表 -->
      <div class="col-center">
        <div class="tech-card grade-list-card full-height">
          <div class="card-header">
            <h3>📋 产品分级列表</h3>
            <div class="card-actions">
              <el-checkbox v-model="showAnomalyOnly" size="small">仅异常</el-checkbox>
              <el-input v-model="searchQuery" placeholder="搜索批次..." size="small" style="width: 130px;" clearable>
                <template #prefix><el-icon><Search /></el-icon></template>
              </el-input>
              <el-select v-model="gradeFilter" size="small" style="width: 80px;" @change="filterGrades">
                <el-option label="全部" value="all" />
                <el-option label="特级" value="premium" />
                <el-option label="一级" value="grade1" />
                <el-option label="二级" value="grade2" />
              </el-select>
            </div>
          </div>
          <div class="card-body">
            <div class="batch-actions" v-if="selectedBatches.length > 0">
              <span class="selected-count">已选 {{ selectedBatches.length }} 批</span>
              <el-button size="small" type="primary" @click="batchGrade">批量分级</el-button>
              <el-button size="small" type="success" @click="batchPrint">打印标签</el-button>
            </div>

            <el-table :data="filteredGrades" style="width: 100%" @selection-change="handleSelectionChange" v-loading="loading" :max-height="450">
              <el-table-column type="selection" width="35" />
              <el-table-column prop="batchNo" label="批次号" width="100">
                <template #default="scope">
                  <span class="batch-no">{{ scope.row.batchNo }}</span>
                </template>
              </el-table-column>
              <el-table-column prop="grade" label="等级" width="60">
                <template #default="scope">
                  <div class="grade-badge" :class="scope.row.gradeClass">
                    <span class="grade-icon">{{ scope.row.gradeIcon }}</span>
                  </div>
                </template>
              </el-table-column>
              <el-table-column prop="weight" label="重量" width="70">
                <template #default="scope">
                  <span>{{ scope.row.weight }}g</span>
                </template>
              </el-table-column>
              <el-table-column prop="aiScore" label="AI分" width="60">
                <template #default="scope">
                  <span class="score-value" :class="scope.row.scoreLevel">{{ scope.row.aiScore }}</span>
                </template>
              </el-table-column>
              <el-table-column prop="status" label="状态" width="70">
                <template #default="scope">
                  <div class="status-dot" :class="scope.row.status" :title="scope.row.status"></div>
                </template>
              </el-table-column>
              <el-table-column prop="trace" label="溯源" width="80">
                <template #default="scope">
                  <div v-if="scope.row.blockchainTrace" class="trace-indicator" title="已上链">🔗</div>
                  <div v-else class="trace-indicator pending" title="待上链">⏳</div>
                </template>
              </el-table-column>
              <el-table-column prop="anomaly" label="异常" width="60">
                <template #default="scope">
                  <span v-if="scope.row.anomaly" class="anomaly-badge">⚠️</span>
                </template>
              </el-table-column>
              <el-table-column label="操作" width="100" fixed="right">
                <template #default="scope">
                  <el-button size="small" link @click="viewDetail(scope.row)">详情</el-button>
                  <el-button size="small" type="primary" link @click="generateLabel(scope.row)" v-if="scope.row.canLabel">标签</el-button>
                </template>
              </el-table-column>
            </el-table>

            <div class="table-footer">
              <div class="footer-stats">共 {{ totalBatches }} 批 · 特级 {{ premiumCount }}</div>
              <el-pagination
                v-model:current-page="currentPage"
                v-model:page-size="pageSize"
                :page-sizes="[10, 20, 50]"
                :total="totalBatches"
                layout="sizes, prev, pager, next"
                small
              />
            </div>
          </div>
        </div>
      </div>

      <!-- 右侧列 (3份) - 图表分析 + AI效果 + 销售预测 -->
      <div class="col-right">
        <!-- 产品等级占比 -->
        <div class="tech-card chart-card">
          <div class="card-header">
            <h3>📊 等级占比</h3>
            <el-radio-group v-model="chartView" size="small">
              <el-radio-button label="pie">占比</el-radio-button>
              <el-radio-button label="trend">趋势</el-radio-button>
            </el-radio-group>
          </div>
          <div class="card-body">
            <div ref="gradeChartRef" class="small-chart"></div>
          </div>
        </div>

        <!-- AI效果评估 -->
        <div class="tech-card effect-card">
          <div class="card-header">
            <h3>📈 AI效果</h3>
            <el-select v-model="effectPeriod" size="small" style="width: 70px;">
              <el-option label="周" value="week" />
              <el-option label="月" value="month" />
            </el-select>
          </div>
          <div class="card-body">
            <div class="effect-item">
              <div class="effect-label">准确率提升</div>
              <div class="effect-value">
                <span class="value-main">{{ effectData.accuracyLift }}%</span>
                <span class="value-trend positive">↑</span>
              </div>
            </div>
            <div class="effect-item">
              <div class="effect-label">效率提升</div>
              <div class="effect-value">
                <span class="value-main">{{ effectData.labelEfficiency }}%</span>
                <span class="value-trend positive">↑</span>
              </div>
            </div>
            <div class="effect-item">
              <div class="effect-label">成本节约</div>
              <div class="effect-value">
                <span class="value-main">¥{{ effectData.costSaved }}</span>
              </div>
            </div>
          </div>
        </div>

        <!-- 销售预测 -->
        <div class="tech-card prediction-card">
          <div class="card-header">
            <h3>📈 销售预测</h3>
            <el-tag size="small" type="success">AI</el-tag>
          </div>
          <div class="card-body">
            <div class="prediction-item">
              <div class="prediction-label">预测销量</div>
              <div class="prediction-value">{{ salesPrediction.totalVolume }}吨</div>
              <div class="prediction-trend positive">↑{{ salesPrediction.volumeGrowth }}%</div>
            </div>
            <div class="prediction-item">
              <div class="prediction-label">预测收入</div>
              <div class="prediction-value">¥{{ salesPrediction.totalRevenue }}万</div>
              <div class="prediction-trend positive">↑{{ salesPrediction.revenueGrowth }}%</div>
            </div>
            <div class="prediction-by-grade">
              <div v-for="item in salesPrediction.byGrade.slice(0, 3)" :key="item.grade" class="grade-prediction">
                <span class="grade-icon">{{ item.icon }}</span>
                <span class="grade-ratio">{{ item.ratio }}%</span>
                <span class="grade-price">¥{{ item.suggestedPrice }}</span>
              </div>
            </div>
          </div>
        </div>

        <!-- 数据联动 -->
        <div class="tech-card link-card">
          <div class="card-header">
            <h3>🔗 数据联动</h3>
            <el-button size="small" type="primary" link @click="syncFromBreeding">同步</el-button>
          </div>
          <div class="card-body">
            <div class="link-item">
              <span class="link-icon">🌱</span>
              <span class="link-name">苗种</span>
              <span class="link-count">{{ linkData.seedlingBatches }}</span>
              <el-tag size="small" type="success" v-if="linkStatus.seedling">已关联</el-tag>
            </div>
            <div class="link-item">
              <span class="link-icon">📝</span>
              <span class="link-name">养殖</span>
              <span class="link-count">{{ linkData.breedingRecords }}</span>
              <el-tag size="small" type="success" v-if="linkStatus.breeding">已关联</el-tag>
            </div>
            <div class="link-item">
              <span class="link-icon">⚠️</span>
              <span class="link-name">预警</span>
              <span class="link-count">{{ linkData.alertCount }}</span>
              <el-tag size="small" type="warning" v-if="linkData.alertCount > 0">待处理</el-tag>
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
  height: 100vh;
  display: flex;
  flex-direction: column;
  background: linear-gradient(135deg, #0a1628 0%, #1a2a4a 50%, #0d1f3c 100%);
  padding: 12px;
  color: #e0e6ed;
  overflow: hidden;
}

/* ===== 压缩的头部 ===== */
.page-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 12px 16px;
  background: linear-gradient(135deg, rgba(26, 42, 74, 0.9) 0%, rgba(13, 31, 60, 0.95) 100%);
  border-radius: 10px;
  border: 1px solid rgba(64, 158, 255, 0.2);
  flex-shrink: 0;
  margin-bottom: 12px;
}

.header-content {
  display: flex;
  flex-direction: column;
  gap: 2px;
}

.page-title {
  font-size: 20px;
  font-weight: 700;
  color: #fff;
  margin: 0;
}

.page-subtitle {
  font-size: 11px;
  color: #8a9bb5;
  margin: 0;
}

.header-actions {
  display: flex;
  gap: 8px;
}

.header-actions :deep(.el-button) {
  padding: 7px 12px;
  height: 32px;
  font-size: 12px;
}

/* ===== 压缩的指标卡片 ===== */
.stats-grid {
  display: grid;
  grid-template-columns: repeat(6, 1fr);
  gap: 10px;
  flex-shrink: 0;
  margin-bottom: 12px;
}

.stat-item {
  position: relative;
  padding: 12px;
  background: linear-gradient(135deg, rgba(26, 42, 74, 0.8) 0%, rgba(13, 31, 60, 0.9) 100%);
  border-radius: 8px;
  border: 1px solid rgba(64, 158, 255, 0.15);
  display: flex;
  align-items: center;
  gap: 8px;
  min-height: 65px;
  cursor: pointer;
  transition: all 0.2s;
}

.stat-item:hover {
  transform: translateY(-2px);
  border-color: rgba(0, 200, 255, 0.4);
  box-shadow: 0 4px 12px rgba(0, 100, 200, 0.2);
}

.stat-icon {
  font-size: 24px;
  width: 40px;
  height: 40px;
  display: flex;
  align-items: center;
  justify-content: center;
  background: rgba(64, 158, 255, 0.15);
  border-radius: 8px;
}

.stat-content {
  flex: 1;
}

.stat-value {
  font-size: 22px;
  font-weight: 700;
  color: #00ffff;
  line-height: 1.2;
  margin-bottom: 2px;
}

.stat-label {
  font-size: 11px;
  color: #8a9bb5;
}

.stat-trend {
  font-size: 11px;
  padding: 3px 8px;
  border-radius: 12px;
  white-space: nowrap;
}

.stat-trend.positive {
  background: rgba(103, 194, 58, 0.2);
  color: #67c23a;
}

.premium-stat { border-left: 4px solid #ffd700; }
.accuracy-stat { border-left: 4px solid #00ff88; }
.label-stat { border-left: 4px solid #409eff; }
.cert-stat { border-left: 4px solid #67c23a; }
.ai-stat { border-left: 4px solid #e6a23c; }
.trace-stat { border-left: 4px solid #909399; }

/* ===== 三列布局：左:中:右 = 3:4:3 ===== */
.three-col-layout {
  flex: 1;
  display: grid;
  grid-template-columns: 3fr 5fr 2fr;
  gap: 12px;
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
  gap: 12px;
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

.full-height {
  height: 100%;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 8px 12px;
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
  padding: 10px;
  flex: 1;
  min-height: 0;
  overflow-y: auto;
}

/* ===== 左侧：AI分级依据 ===== */
.ai-basis-grid {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 8px;
  margin-bottom: 10px;
}

.basis-item {
  background: rgba(0, 40, 80, 0.4);
  border-radius: 6px;
  padding: 8px;
  border: 1px solid rgba(64, 158, 255, 0.15);
}

.basis-header {
  display: flex;
  align-items: center;
  gap: 6px;
  margin-bottom: 6px;
}

.basis-icon {
  font-size: 16px;
}

.basis-name {
  color: #e0f7ff;
  font-size: 11px;
  font-weight: 600;
  flex: 1;
}

.basis-score {
  font-size: 12px;
  font-weight: 700;
  padding: 2px 6px;
  border-radius: 4px;
}

.basis-score.excellent { background: rgba(0, 255, 136, 0.2); color: #00ff88; }
.basis-score.good { background: rgba(64, 158, 255, 0.2); color: #409eff; }
.basis-score.medium { background: rgba(230, 162, 60, 0.2); color: #e6a23c; }

.basis-detail {
  margin-bottom: 6px;
}

.detail-row {
  display: flex;
  justify-content: space-between;
  font-size: 10px;
  padding: 2px 0;
}

.detail-label {
  color: #8a9bb5;
}

.detail-value {
  color: #e0f7ff;
  font-weight: 500;
}

.basis-bar {
  height: 4px;
  background: rgba(0, 40, 80, 0.6);
  border-radius: 2px;
  overflow: hidden;
}

.bar-fill {
  height: 100%;
  border-radius: 2px;
  transition: width 0.5s ease;
}

.bar-fill.excellent { background: linear-gradient(90deg, #00ff88, #00ffcc); }
.bar-fill.good { background: linear-gradient(90deg, #409eff, #66b1ff); }
.bar-fill.medium { background: linear-gradient(90deg, #e6a23c, #f0c78a); }

.ai-conclusion {
  background: linear-gradient(135deg, rgba(0, 60, 120, 0.4), rgba(0, 40, 80, 0.6));
  border-radius: 6px;
  padding: 8px;
  display: flex;
  align-items: center;
  gap: 10px;
  border: 1px solid rgba(64, 158, 255, 0.2);
}

.conclusion-grade {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  min-width: 50px;
  padding: 4px 8px;
  border-radius: 6px;
  background: rgba(0, 40, 80, 0.5);
}

.conclusion-grade.premium { border: 1px solid #ffd700; }
.conclusion-grade.grade1 { border: 1px solid #c0c0c0; }
.conclusion-grade.grade2 { border: 1px solid #cd7f32; }

.grade-label {
  font-size: 12px;
  font-weight: 700;
  color: #ffd700;
}

.grade-confidence {
  font-size: 10px;
  color: #00ff88;
}

.conclusion-reason {
  flex: 1;
  font-size: 10px;
  color: #a0d0ff;
  line-height: 1.4;
}

/* ===== 左侧：热力图 ===== */
.heatmap-grid {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 6px;
}

.heatmap-zone {
  padding: 8px 4px;
  border-radius: 4px;
  text-align: center;
  cursor: pointer;
  transition: all 0.2s;
}

.heatmap-zone:hover {
  transform: scale(1.02);
  box-shadow: 0 2px 8px rgba(0, 100, 200, 0.3);
}

.heatmap-zone.premium { background: rgba(255, 215, 0, 0.2); border: 1px solid rgba(255, 215, 0, 0.3); }
.heatmap-zone.grade1 { background: rgba(192, 192, 192, 0.2); border: 1px solid rgba(192, 192, 192, 0.3); }
.heatmap-zone.grade2 { background: rgba(205, 127, 50, 0.2); border: 1px solid rgba(205, 127, 50, 0.3); }
.heatmap-zone.grade3 { background: rgba(128, 128, 128, 0.2); border: 1px solid rgba(128, 128, 128, 0.3); }

.zone-name {
  font-size: 11px;
  font-weight: 600;
  color: #e0f7ff;
}

.zone-grade {
  font-size: 12px;
  font-weight: 700;
  margin: 2px 0;
}

.heatmap-zone.premium .zone-grade { color: #ffd700; }
.heatmap-zone.grade1 .zone-grade { color: #c0c0c0; }
.heatmap-zone.grade2 .zone-grade { color: #cd7f32; }

.zone-count {
  font-size: 9px;
  color: #8a9bb5;
}

/* ===== 中间：产品分级列表 ===== */
.grade-list-card .card-body {
  padding: 8px;
  height: calc(100% - 45px);
  overflow-y: auto;
}

.batch-actions {
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 6px 8px;
  background: rgba(0, 100, 200, 0.15);
  border-radius: 4px;
  margin-bottom: 8px;
  font-size: 11px;
}

.selected-count {
  color: #00ffff;
  flex: 1;
}

.batch-no {
  font-size: 11px;
  color: #e0f7ff;
  font-weight: 500;
}

.grade-badge {
  display: flex;
  align-items: center;
  justify-content: center;
}

.grade-icon {
  font-size: 14px;
}

.score-value {
  font-size: 12px;
  font-weight: 600;
}

.score-value.excellent { color: #00ff88; }
.score-value.good { color: #409eff; }
.score-value.medium { color: #e6a23c; }

.status-dot {
  width: 8px;
  height: 8px;
  border-radius: 50%;
  margin: 0 auto;
}

.status-dot.completed { background: #00ff88; }
.status-dot.certified { background: #409eff; }
.status-dot.pending { background: #e6a23c; }

.trace-indicator {
  font-size: 14px;
  text-align: center;
  color: #00ff88;
}

.trace-indicator.pending {
  color: #909399;
}

.anomaly-badge {
  font-size: 12px;
  cursor: help;
}

.table-footer {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-top: 10px;
  padding-top: 8px;
  border-top: 1px solid rgba(64, 158, 255, 0.1);
  font-size: 11px;
}

.footer-stats {
  color: #8a9bb5;
}

/* ===== 右侧：小图表 ===== */
.small-chart {
  height: 100px;
  width: 100%;
}

/* ===== 右侧：AI效果 ===== */
.effect-card .card-body {
  padding: 8px;
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.effect-item {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 6px 8px;
  background: rgba(0, 40, 80, 0.4);
  border-radius: 4px;
}

.effect-label {
  font-size: 11px;
  color: #8a9bb5;
}

.effect-value {
  display: flex;
  align-items: center;
  gap: 4px;
}

.value-main {
  font-size: 14px;
  font-weight: 600;
  color: #00ff88;
}

.value-trend {
  font-size: 10px;
}

.value-trend.positive { color: #00ff88; }

/* ===== 右侧：销售预测 ===== */
.prediction-card .card-body {
  padding: 8px;
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.prediction-item {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 6px 8px;
  background: rgba(0, 40, 80, 0.4);
  border-radius: 4px;
}

.prediction-label {
  font-size: 11px;
  color: #8a9bb5;
}

.prediction-value {
  font-size: 13px;
  font-weight: 600;
  color: #00ffff;
}

.prediction-trend {
  font-size: 10px;
}

.prediction-trend.positive { color: #00ff88; }

.prediction-by-grade {
  display: flex;
  justify-content: space-around;
  padding: 6px 0;
}

.grade-prediction {
  display: flex;
  align-items: center;
  gap: 2px;
  font-size: 11px;
}

.grade-icon { font-size: 12px; }
.grade-ratio { color: #e0f7ff; }
.grade-price { color: #ffd700; }

/* ===== 右侧：数据联动 ===== */
.link-card .card-body {
  padding: 8px;
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.link-item {
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 6px 8px;
  background: rgba(0, 40, 80, 0.4);
  border-radius: 4px;
  font-size: 11px;
}

.link-icon { font-size: 14px; }
.link-name { color: #e0f7ff; flex: 1; }
.link-count { color: #00ffff; font-weight: 600; }

/* ===== Element UI 覆盖样式 ===== */
:deep(.el-input__wrapper) {
  background: rgba(0, 0, 0, 0.3);
  border: 1px solid rgba(64, 158, 255, 0.2);
  box-shadow: none;
  padding: 0 6px;
  height: 28px;
}

:deep(.el-input__inner) {
  color: #fff;
  font-size: 11px;
  height: 28px;
}

:deep(.el-select .el-input__inner) {
  color: #fff;
}

:deep(.el-button--small) {
  font-size: 11px;
  padding: 5px 10px;
  height: 28px;
}

:deep(.el-button--primary) {
  background: linear-gradient(135deg, #409eff, #337ecc);
  border-color: #409eff;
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

:deep(.el-checkbox__label) {
  color: #8a9bb5;
  font-size: 11px;
}

:deep(.el-table) {
  --el-table-bg-color: transparent;
  --el-table-tr-bg-color: transparent;
  --el-table-header-bg-color: rgba(0, 20, 40, 0.6);
  --el-table-row-hover-bg-color: rgba(64, 158, 255, 0.1);
  --el-table-border-color: rgba(64, 158, 255, 0.1);
  --el-table-text-color: #e0f7ff;
  --el-table-header-text-color: #a0d0ff;
  font-size: 11px;
}

:deep(.el-table th),
:deep(.el-table tr) {
  background-color: transparent !important;
}

:deep(.el-pagination) {
  --el-pagination-text-color: #8a9bb5;
  --el-pagination-button-bg-color: transparent;
}

:deep(.el-pagination .btn-prev),
:deep(.el-pagination .btn-next),
:deep(.el-pagination .el-pager li) {
  background-color: transparent !important;
  color: #8a9bb5;
}

:deep(.el-pagination .el-pager li.is-active) {
  color: #00ffff;
  font-weight: 600;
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
  background: rgba(64, 158, 255, 0.4);
  border-radius: 4px;
}

/* ===== 响应式 ===== */
@media (max-width: 1400px) {
  .stats-grid {
    grid-template-columns: repeat(3, 1fr);
  }

  .three-col-layout {
    grid-template-columns: 3fr 3.5fr 3fr;
  }
}

@media (max-width: 1200px) {
  .three-col-layout {
    grid-template-columns: 1fr;
    overflow-y: auto;
  }

  .col-left,
  .col-center,
  .col-right {
    height: auto;
    min-height: 350px;
  }

  .ai-basis-grid {
    grid-template-columns: repeat(2, 1fr);
  }

  .heatmap-grid {
    grid-template-columns: repeat(3, 1fr);
  }
}
</style>
