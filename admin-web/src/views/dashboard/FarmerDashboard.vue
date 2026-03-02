<template>
  <div class="farmer-dashboard">
    <div class="dashboard-header">
      <div class="header-left">
        <div class="user-greeting">
          <span class="greeting-text">早上好，陈志强</span>
          <span class="greeting-sub">恒兴南沙基地 · 今日养殖概况</span>
        </div>
      </div>
      <div class="header-right">
        <div class="voice-btn" @click="startVoiceInput">
          <span class="voice-icon">🎤</span>
          <span class="voice-text">语音助手</span>
        </div>
        <div class="notification-btn" @click="showNotifications">
          <span class="bell-icon">🔔</span>
          <span class="badge" v-if="unreadCount > 0">{{ unreadCount }}</span>
        </div>
      </div>
    </div>

    <div class="core-stats">
      <div class="stat-card water-quality">
        <div class="stat-icon">💧</div>
        <div class="stat-info">
          <div class="stat-value">优</div>
          <div class="stat-label">水质状态</div>
        </div>
        <div class="stat-trend good">稳定</div>
      </div>
      <div class="stat-card temperature">
        <div class="stat-icon">🌡️</div>
        <div class="stat-info">
          <div class="stat-value">22.5°C</div>
          <div class="stat-label">水温</div>
        </div>
        <div class="stat-trend normal">适宜</div>
      </div>
      <div class="stat-card oxygen">
        <div class="stat-icon">💨</div>
        <div class="stat-info">
          <div class="stat-value">6.8</div>
          <div class="stat-label">溶氧(mg/L)</div>
        </div>
        <div class="stat-trend good">正常</div>
      </div>
      <div class="stat-card alerts">
        <div class="stat-icon">⚠️</div>
        <div class="stat-info">
          <div class="stat-value">{{ alertCount }}</div>
          <div class="stat-label">预警消息</div>
        </div>
        <div class="stat-trend warning">待处理</div>
      </div>
    </div>

    <div class="main-content">
      <div class="left-section">
        <!-- 设备运行分析面板 -->
        <div class="device-analytics-panel">
          <div class="panel-header">
            <h3>⚡ 设备运行分析</h3>
            <div class="analytics-tabs">
              <span 
                v-for="tab in deviceAnalyticsTabs" 
                :key="tab.value"
                class="analytics-tab"
                :class="{ 'active': currentDeviceTab === tab.value }"
                @click="switchDeviceTab(tab.value)">
                {{ tab.label }}
              </span>
            </div>
          </div>
          <div class="analytics-content">
            <div class="analytics-summary">
              <div class="summary-card">
                <span class="summary-label">今日能耗</span>
                <span class="summary-value">{{ todayEnergy }} kWh</span>
                <span class="summary-trend" :class="energyTrendClass">{{ energyTrend }}</span>
              </div>
              <div class="summary-card">
                <span class="summary-label">运行时长</span>
                <span class="summary-value">{{ totalRuntime }}h</span>
                <span class="summary-trend positive">+2.5h</span>
              </div>
              <div class="summary-card">
                <span class="summary-label">故障预警</span>
                <span class="summary-value" :class="faultCount > 0 ? 'warning' : 'normal'">{{ faultCount }}</span>
                <span class="summary-trend" v-if="faultCount > 0">需关注</span>
              </div>
            </div>
            <div class="device-efficiency-list">
              <div class="efficiency-item" v-for="device in deviceEfficiencyData" :key="device.id">
                <div class="efficiency-header">
                  <span class="device-icon">{{ device.icon }}</span>
                  <span class="device-name">{{ device.name }}</span>
                  <span class="efficiency-badge" :class="device.efficiencyClass">{{ device.efficiency }}%</span>
                </div>
                <div class="efficiency-bar">
                  <div class="efficiency-track">
                    <div class="efficiency-fill" :style="{ width: device.efficiency + '%' }"></div>
                  </div>
                </div>
                <div class="efficiency-details">
                  <span>能耗: {{ device.energy }}kWh</span>
                  <span>运行: {{ device.runtime }}h</span>
                  <span v-if="device.faultRisk" class="fault-risk">⚠️ {{ device.faultRisk }}</span>
                </div>
              </div>
            </div>
          </div>
        </div>

        <div class="device-control-panel">
          <div class="panel-header">
            <h3>🎮 设备远程控制</h3>
            <div class="panel-status">
              <span class="online-count">{{ onlineDevices }}/{{ totalDevices }} 在线</span>
            </div>
          </div>
          
          <div class="device-grid">
            <div class="device-card" v-for="device in devices" :key="device.id" :class="{ 'device-offline': !device.online }">
              <div class="device-header">
                <span class="device-icon">{{ device.icon }}</span>
                <span class="device-name">{{ device.name }}</span>
                <span class="device-status" :class="device.status">{{ device.statusText }}</span>
              </div>
              <div class="device-info">
                <div class="info-row">
                  <span class="info-label">位置:</span>
                  <span class="info-value">{{ device.location }}</span>
                </div>
                <div class="info-row" v-if="device.power">
                  <span class="info-label">功率:</span>
                  <span class="info-value">{{ device.power }}W</span>
                </div>
                <div class="info-row" v-if="device.runningTime">
                  <span class="info-label">运行:</span>
                  <span class="info-value">{{ device.runningTime }}</span>
                </div>
              </div>
              <div class="device-control">
                <div class="control-btn large" 
                     :class="{ 'active': device.running }" 
                     @click="toggleDevice(device)">
                  <span class="btn-icon">{{ device.running ? '⏸️' : '▶️' }}</span>
                  <span class="btn-text">{{ device.running ? '停止' : '启动' }}</span>
                </div>
                <div class="control-btn small" @click="showDeviceTimer(device)">
                  <span class="btn-icon">⏰</span>
                  <span class="btn-text">定时</span>
                </div>
                <div class="control-btn small" @click="showDeviceDetail(device)">
                  <span class="btn-icon">📊</span>
                  <span class="btn-text">详情</span>
                </div>
              </div>
            </div>
          </div>
        </div>

        <!-- 水质趋势图表 -->
        <div class="water-quality-chart-panel">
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
          <div class="chart-content">
            <div class="chart-metrics">
              <div 
                v-for="metric in chartMetrics" 
                :key="metric.key"
                class="metric-item"
                :class="{ 'active': selectedMetric === metric.key }"
                @click="selectMetric(metric.key)">
                <span class="metric-name">{{ metric.name }}</span>
                <span class="metric-value" :class="metric.status">{{ metric.current }}</span>
                <span class="metric-trend" :class="metric.trendClass">{{ metric.trend }}</span>
              </div>
            </div>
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
          </div>
        </div>

        <div class="ai-suggestion-panel">
          <div class="panel-header">
            <h3>🤖 AI智能建议</h3>
            <div class="refresh-btn" @click="refreshAISuggestion">🔄</div>
          </div>
          <div class="suggestion-content">
            <div class="suggestion-item" v-for="(suggestion, index) in aiSuggestions" :key="index" @click="showAiSuggestionDetail(suggestion)">
              <div class="suggestion-icon">{{ suggestion.icon }}</div>
              <div class="suggestion-text">
                <div class="suggestion-title">{{ suggestion.title }}</div>
                <div class="suggestion-desc">{{ suggestion.content }}</div>
              </div>
              <div class="suggestion-confidence" v-if="suggestion.confidence">
                <span class="confidence-label">置信度</span>
                <span class="confidence-value">{{ suggestion.confidence }}%</span>
              </div>
              <div class="suggestion-action" @click.stop="executeSuggestion(suggestion)">
                <span>{{ suggestion.actionText }}</span>
              </div>
            </div>
          </div>
        </div>

        <div class="disease-detection-panel">
          <div class="panel-header">
            <h3>🔬 病害识别与防治</h3>
            <div class="disease-tabs">
              <span 
                v-for="tab in diseaseTabs" 
                :key="tab.value"
                class="disease-tab"
                :class="{ 'active': currentDiseaseTab === tab.value }"
                @click="switchDiseaseTab(tab.value)">
                {{ tab.label }}
              </span>
            </div>
          </div>
          
          <!-- 病害识别 -->
          <div class="detection-content" v-if="currentDiseaseTab === 'detect'">
            <div class="upload-area" @click="uploadDiseaseImage">
              <div class="upload-icon">📷</div>
              <div class="upload-text">拍照识别病害</div>
              <div class="upload-hint">支持鱼体、水体照片</div>
            </div>
            <div class="recent-detections" v-if="recentDetections.length > 0">
              <div class="section-title">识别记录</div>
              <div class="detection-item" v-for="detection in recentDetections" :key="detection.id" @click="showDiseaseDetail(detection)">
                <div class="detection-image">
                  <img :src="detection.image" alt="病害图片" />
                </div>
                <div class="detection-info">
                  <div class="disease-name">{{ detection.diseaseName }}</div>
                  <div class="detection-time">{{ detection.time }}</div>
                </div>
                <div class="detection-status" :class="detection.severity">
                  {{ detection.severityText }}
                </div>
              </div>
            </div>
          </div>
          
          <!-- 病害知识库 -->
          <div class="disease-knowledge-content" v-if="currentDiseaseTab === 'knowledge'">
            <div class="disease-search">
              <input type="text" v-model="diseaseSearchKey" placeholder="搜索病害名称或症状..." />
              <span class="search-icon">🔍</span>
            </div>
            <div class="disease-categories">
              <span 
                v-for="cat in diseaseCategories" 
                :key="cat.value"
                class="category-tag"
                :class="{ 'active': selectedDiseaseCategory === cat.value }"
                @click="selectDiseaseCategory(cat.value)">
                {{ cat.label }}
              </span>
            </div>
            <div class="disease-list">
              <div class="disease-card" v-for="disease in filteredDiseases" :key="disease.id" @click="showDiseaseKnowledgeDetail(disease)">
                <div class="disease-header">
                  <span class="disease-icon">{{ disease.icon }}</span>
                  <span class="disease-name">{{ disease.name }}</span>
                  <span class="disease-tag" :class="disease.type">{{ disease.typeText }}</span>
                </div>
                <div class="disease-symptoms">
                  <span class="symptom-label">主要症状:</span>
                  <span class="symptom-text">{{ disease.mainSymptoms }}</span>
                </div>
                <div class="disease-season">
                  <span class="season-label">高发季节:</span>
                  <span class="season-text">{{ disease.highSeason }}</span>
                </div>
              </div>
            </div>
          </div>
          
          <!-- 病害预警 -->
          <div class="disease-warning-content" v-if="currentDiseaseTab === 'warning'">
            <div class="warning-summary">
              <div class="warning-item">
                <span class="warning-icon">🌡️</span>
                <span class="warning-text">当前水温适宜，细菌性疾病风险中等</span>
              </div>
              <div class="warning-item">
                <span class="warning-icon">📅</span>
                <span class="warning-text">夏季高温期，建议加强预防措施</span>
              </div>
            </div>
            <div class="prevention-tasks">
              <div class="section-title">预防任务</div>
              <div class="task-item" v-for="task in preventionTasks" :key="task.id">
                <span class="task-checkbox" @click="togglePreventionTask(task)">{{ task.completed ? '✅' : '⬜' }}</span>
                <span class="task-text" :class="{ 'completed': task.completed }">{{ task.name }}</span>
                <span class="task-priority" :class="task.priority">{{ task.priorityText }}</span>
              </div>
            </div>
          </div>
        </div>
      </div>

      <div class="right-section">
        <!-- 塘口管理面板 -->
        <div class="pond-management-panel">
          <div class="panel-header">
            <h3>🏞️ 塘口管理</h3>
            <div class="pond-selector">
              <select v-model="selectedPond" @change="switchPond">
                <option v-for="pond in ponds" :key="pond.id" :value="pond.id">
                  {{ pond.name }}
                </option>
              </select>
            </div>
          </div>
          <div class="pond-content" v-if="currentPond">
            <div class="pond-basic-info">
              <div class="info-row">
                <span class="info-label">面积:</span>
                <span class="info-value">{{ currentPond.area }}亩</span>
              </div>
              <div class="info-row">
                <span class="info-label">品种:</span>
                <span class="info-value">{{ currentPond.species }}</span>
              </div>
              <div class="info-row">
                <span class="info-label">密度:</span>
                <span class="info-value">{{ currentPond.density }}尾/亩</span>
              </div>
              <div class="info-row">
                <span class="info-label">投苗日期:</span>
                <span class="info-value">{{ currentPond.seedDate }}</span>
              </div>
            </div>
            <div class="pond-production">
              <div class="production-title">生产进度</div>
              <div class="production-progress">
                <div class="progress-bar">
                  <div class="progress-fill" :style="{ width: currentPond.progress + '%' }"></div>
                </div>
                <span class="progress-text">养殖第{{ currentPond.days }}天 / 预计{{ currentPond.totalDays }}天</span>
              </div>
              <div class="production-stats">
                <div class="stat-item">
                  <span class="stat-label">当前规格</span>
                  <span class="stat-value">{{ currentPond.currentSize }}g</span>
                </div>
                <div class="stat-item">
                  <span class="stat-label">预计产量</span>
                  <span class="stat-value">{{ currentPond.estimatedYield }}kg</span>
                </div>
                <div class="stat-item">
                  <span class="stat-label">成活率</span>
                  <span class="stat-value">{{ currentPond.survivalRate }}%</span>
                </div>
              </div>
            </div>
            <div class="pond-logs">
              <div class="logs-header">
                <span class="logs-title">生产日志</span>
                <span class="add-log-btn" @click="showAddLog">+ 记录</span>
              </div>
              <div class="logs-list">
                <div class="log-item" v-for="log in currentPond.logs" :key="log.id">
                  <div class="log-date">{{ log.date }}</div>
                  <div class="log-content">
                    <span class="log-type" :class="log.type">{{ log.typeText }}</span>
                    <span class="log-desc">{{ log.description }}</span>
                  </div>
                </div>
              </div>
            </div>
          </div>
        </div>

        <div class="quick-tasks-panel">
          <div class="panel-header">
            <h3>📋 今日任务</h3>
            <div class="task-count">{{ completedTasks }}/{{ totalTasks }}</div>
          </div>
          <div class="task-list">
            <div class="task-item" v-for="task in todayTasks" :key="task.id" 
                 :class="{ 'completed': task.completed }">
              <div class="task-checkbox" @click="toggleTask(task)">
                <span class="checkbox-icon">{{ task.completed ? '✅' : '⬜' }}</span>
              </div>
              <div class="task-content">
                <div class="task-title">{{ task.title }}</div>
                <div class="task-meta">
                  <span class="task-time">{{ task.time }}</span>
                  <span class="task-priority" :class="task.priority">{{ task.priorityText }}</span>
                </div>
              </div>
              <div class="task-quick-action" @click="executeTask(task)" v-if="!task.completed">
                <span>{{ task.actionText }}</span>
              </div>
            </div>
          </div>
          <div class="add-task-btn" @click="showAddTask">
            <span class="add-icon">➕</span>
            <span class="add-text">添加新任务</span>
          </div>
        </div>

        <div class="feeding-schedule-panel">
          <div class="panel-header">
            <h3>🍽️ 投喂计划</h3>
            <div class="next-feeding">下次: {{ nextFeedingTime }}</div>
          </div>
          <div class="feeding-timeline">
            <div class="feeding-item" v-for="feeding in feedingSchedule" :key="feeding.id"
                 :class="{ 'current': feeding.current, 'done': feeding.completed }">
              <div class="feeding-time">{{ feeding.time }}</div>
              <div class="feeding-info">
                <div class="feeding-amount">{{ feeding.amount }}kg</div>
                <div class="feeding-type">{{ feeding.feedType }}</div>
              </div>
              <div class="feeding-status">
                <span v-if="feeding.completed">✅ 已完成</span>
                <span v-else-if="feeding.current">🔴 进行中</span>
                <span v-else>⏳ 待执行</span>
              </div>
            </div>
          </div>
          <div class="feeding-summary">
            <div class="summary-item">
              <span class="summary-label">今日总量</span>
              <span class="summary-value">{{ totalFeedToday }}kg</span>
            </div>
            <div class="summary-item">
              <span class="summary-label">完成进度</span>
              <span class="summary-value">{{ feedingProgress }}%</span>
            </div>
          </div>
        </div>

        <!-- 生产报表面板 -->
        <div class="report-panel">
          <div class="panel-header">
            <h3>📈 生产报表</h3>
            <div class="report-tabs">
              <span 
                v-for="tab in reportTabs" 
                :key="tab.value"
                class="report-tab"
                :class="{ 'active': currentReportTab === tab.value }"
                @click="switchReportTab(tab.value)">
                {{ tab.label }}
              </span>
            </div>
          </div>
          <div class="report-content">
            <div class="report-summary">
              <div class="summary-row">
                <span class="summary-label">饲料成本</span>
                <span class="summary-value">¥{{ reportData.feedCost }}</span>
                <span class="summary-trend" :class="reportData.feedCostTrend > 0 ? 'negative' : 'positive'">
                  {{ reportData.feedCostTrend > 0 ? '+' : '' }}{{ reportData.feedCostTrend }}%
                </span>
              </div>
              <div class="summary-row">
                <span class="summary-label">用药成本</span>
                <span class="summary-value">¥{{ reportData.medicineCost }}</span>
                <span class="summary-trend" :class="reportData.medicineCostTrend > 0 ? 'negative' : 'positive'">
                  {{ reportData.medicineCostTrend > 0 ? '+' : '' }}{{ reportData.medicineCostTrend }}%
                </span>
              </div>
              <div class="summary-row">
                <span class="summary-label">能耗成本</span>
                <span class="summary-value">¥{{ reportData.energyCost }}</span>
                <span class="summary-trend" :class="reportData.energyCostTrend > 0 ? 'negative' : 'positive'">
                  {{ reportData.energyCostTrend > 0 ? '+' : '' }}{{ reportData.energyCostTrend }}%
                </span>
              </div>
              <div class="summary-row total">
                <span class="summary-label">总成本</span>
                <span class="summary-value">¥{{ reportData.totalCost }}</span>
                <span class="summary-unit">/{{ currentReportTab === 'daily' ? '日' : currentReportTab === 'weekly' ? '周' : '月' }}</span>
              </div>
            </div>
            <div class="report-actions">
              <div class="action-btn" @click="generateReport">
                <span class="btn-icon">📄</span>
                <span>生成报表</span>
              </div>
              <div class="action-btn secondary" @click="exportReport">
                <span class="btn-icon">📥</span>
                <span>导出Excel</span>
              </div>
            </div>
          </div>
        </div>

        <div class="subsidy-panel">
          <div class="panel-header">
            <h3>💰 补贴申请</h3>
          </div>
          <div class="subsidy-status">
            <div class="current-subsidy" v-if="currentSubsidy">
              <div class="subsidy-name">{{ currentSubsidy.name }}</div>
              <div class="subsidy-amount">¥{{ currentSubsidy.amount }}</div>
              <div class="subsidy-progress">
                <div class="progress-bar">
                  <div class="progress-fill" :style="{ width: currentSubsidy.progress + '%' }"></div>
                </div>
                <div class="progress-text">{{ currentSubsidy.progressText }}</div>
              </div>
            </div>
          </div>
          <div class="available-subsidies">
            <div class="subsidy-item" v-for="subsidy in availableSubsidies" :key="subsidy.id">
              <div class="subsidy-info">
                <div class="subsidy-title">{{ subsidy.title }}</div>
                <div class="subsidy-desc">{{ subsidy.description }}</div>
                <div class="subsidy-deadline">截止: {{ subsidy.deadline }}</div>
              </div>
              <div class="subsidy-action">
                <div class="apply-btn" @click="applySubsidy(subsidy)">
                  <span>一键申请</span>
                </div>
              </div>
            </div>
          </div>
        </div>
      </div>
    </div>

    <div class="voice-modal" v-if="showVoiceModal" @click.self="closeVoiceModal">
      <div class="voice-content">
        <div class="voice-animation">
          <div class="wave"></div>
          <div class="wave"></div>
          <div class="wave"></div>
        </div>
        <div class="voice-text">{{ voiceText }}</div>
        <div class="voice-hint">请说出您的指令，如"开启1号增氧机"</div>
        <div class="voice-examples">
          <div class="example-item">"开启增氧机"</div>
          <div class="example-item">"查看水质"</div>
          <div class="example-item">"添加投喂任务"</div>
        </div>
      </div>
    </div>

    <div class="timer-modal" v-if="showTimerModal" @click.self="closeTimerModal">
      <div class="timer-content">
        <div class="timer-header">
          <h3>定时设置 - {{ selectedDevice?.name }}</h3>
        </div>
        <div class="timer-form">
          <div class="form-row">
            <label>启动时间</label>
            <input type="time" v-model="timerSettings.startTime" />
          </div>
          <div class="form-row">
            <label>运行时长</label>
            <select v-model="timerSettings.duration">
              <option value="30">30分钟</option>
              <option value="60">1小时</option>
              <option value="120">2小时</option>
              <option value="180">3小时</option>
            </select>
          </div>
          <div class="form-row">
            <label>重复</label>
            <div class="repeat-options">
              <span v-for="day in weekDays" :key="day.value" 
                    class="day-btn" 
                    :class="{ 'active': timerSettings.repeatDays.includes(day.value) }"
                    @click="toggleRepeatDay(day.value)">
                {{ day.label }}
              </span>
            </div>
          </div>
        </div>
        <div class="timer-actions">
          <div class="cancel-btn" @click="closeTimerModal">取消</div>
          <div class="confirm-btn" @click="saveTimer">保存</div>
        </div>
      </div>
    </div>

    <div class="disease-result-modal" v-if="showDiseaseResult" @click.self="closeDiseaseResult">
      <div class="disease-result-content">
        <div class="result-header">
          <h3>病害识别结果</h3>
        </div>
        <div class="result-body">
          <div class="disease-image-preview">
            <img :src="diseaseResult.image" alt="病害图片" />
          </div>
          <div class="disease-info">
            <div class="disease-name">{{ diseaseResult.name }}</div>
            <div class="confidence">置信度: {{ diseaseResult.confidence }}%</div>
            <div class="severity" :class="diseaseResult.severity">
              严重程度: {{ diseaseResult.severityText }}
            </div>
          </div>
          <div class="treatment-plan">
            <h4>防治建议</h4>
            <div class="treatment-steps">
              <div class="step" v-for="(step, index) in diseaseResult.treatmentSteps" :key="index">
                <span class="step-num">{{ index + 1 }}</span>
                <span class="step-text">{{ step }}</span>
              </div>
            </div>
          </div>
          <div class="recommended-medicine" v-if="diseaseResult.medicines.length > 0">
            <h4>推荐用药</h4>
            <div class="medicine-list">
              <div class="medicine-item" v-for="med in diseaseResult.medicines" :key="med.name">
                <span class="med-name">{{ med.name }}</span>
                <span class="med-dosage">{{ med.dosage }}</span>
              </div>
            </div>
          </div>
        </div>
        <div class="result-actions">
          <div class="action-btn" @click="consultExpert">咨询专家</div>
          <div class="action-btn primary" @click="closeDiseaseResult">我知道了</div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted, onUnmounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'

const unreadCount = ref(3)
const alertCount = ref(2)
const onlineDevices = ref(4)
const totalDevices = ref(5)
const showVoiceModal = ref(false)
const showTimerModal = ref(false)
const showDiseaseResult = ref(false)
const voiceText = ref('正在聆听...')
const selectedDevice = ref(null)

const devices = reactive([
  {
    id: 1,
    name: '1号增氧机',
    icon: '💨',
    location: '恒兴南沙基地-生鱼养殖区1号塘',
    power: 750,
    running: true,
    online: true,
    status: 'running',
    statusText: '运行中',
    runningTime: '2小时15分'
  },
  {
    id: 2,
    name: '2号增氧机',
    icon: '💨',
    location: '恒兴南沙基地-生鱼养殖区2号塘',
    power: 750,
    running: false,
    online: true,
    status: 'standby',
    statusText: '待机',
    runningTime: ''
  },
  {
    id: 3,
    name: '自动投饵机',
    icon: '🍽️',
    location: '恒兴南沙基地-罗虾养殖区',
    power: 200,
    running: false,
    online: true,
    status: 'standby',
    statusText: '待机',
    runningTime: ''
  },
  {
    id: 4,
    name: '水泵',
    icon: '💧',
    location: '恒兴南沙基地-进水口',
    power: 1500,
    running: true,
    online: true,
    status: 'running',
    statusText: '运行中',
    runningTime: '5小时30分'
  },
  {
    id: 5,
    name: '备用增氧机',
    icon: '💨',
    location: '恒兴南沙基地-备用',
    power: 500,
    running: false,
    online: false,
    status: 'offline',
    statusText: '离线',
    runningTime: ''
  }
])

const aiSuggestions = reactive([
  {
    icon: '🌡️',
    title: '水温适宜',
    content: '当前水温29.5°C，适宜生鱼和罗虾生长，建议投喂量增加10%',
    actionText: '调整投喂',
    action: 'adjustFeeding',
    confidence: 92,
    basis: '基于过去7天水温数据和气象预报分析',
    dataSource: '水温传感器、气象站',
    model: 'LSTM时序预测模型',
    suggestion: '建议投喂量从15kg增加至16.5kg'
  },
  {
    icon: '💨',
    title: '溶氧预警',
    content: '预测今晚溶氧可能下降至5.0mg/L，建议20:00开启增氧机',
    actionText: '设置定时',
    action: 'setTimer',
    confidence: 88,
    basis: '基于夜间溶氧变化规律和当前水质数据',
    dataSource: '溶氧传感器、历史夜间数据',
    model: '溶氧预测回归模型',
    suggestion: '建议在20:00自动开启1号增氧机，运行3小时'
  },
  {
    icon: '🔬',
    title: '病害预防',
    content: '夏季高温期，建议添加免疫增强剂预防细菌性疾病',
    actionText: '查看方案',
    action: 'viewPlan',
    confidence: 85,
    basis: '基于当前水温、季节特征和历史病害数据',
    dataSource: '水温监测、病害历史数据库',
    model: '病害风险评估模型',
    suggestion: '建议添加免疫增强剂，连续投喂5-7天'
  }
])

// 水质趋势图表数据
const chartTabs = reactive([
  { label: '24小时', value: '24h' },
  { label: '7天', value: '7d' },
  { label: '30天', value: '30d' }
])
const currentChartTab = ref('24h')
const selectedMetric = ref('oxygen')
const chartMetrics = reactive([
  { 
    key: 'oxygen', 
    name: '溶氧', 
    current: '6.8mg/L', 
    trend: '+0.2',
    trendClass: 'positive',
    status: 'normal'
  },
  { 
    key: 'ph', 
    name: 'pH值', 
    current: '7.5', 
    trend: '-0.1',
    trendClass: 'neutral',
    status: 'normal'
  },
  { 
    key: 'temp', 
    name: '水温', 
    current: '22.5°C', 
    trend: '+1.2',
    trendClass: 'positive',
    status: 'normal'
  },
  { 
    key: 'ammonia', 
    name: '氨氮', 
    current: '0.3mg/L', 
    trend: '-0.1',
    trendClass: 'positive',
    status: 'normal'
  }
])
const chartLabels = reactive(['00:00', '04:00', '08:00', '12:00', '16:00', '20:00', '24:00'])
const chartLines = reactive([
  {
    style: { top: '30%', borderColor: '#00c3ff' },
    points: [
      { style: { left: '0%', top: '20%' } },
      { style: { left: '16%', top: '15%' } },
      { style: { left: '33%', top: '10%' } },
      { style: { left: '50%', top: '25%' } },
      { style: { left: '66%', top: '20%' } },
      { style: { left: '83%', top: '30%' } },
      { style: { left: '100%', top: '25%' } }
    ]
  },
  {
    style: { top: '50%', borderColor: '#ffaa00', borderStyle: 'dashed' },
    points: [
      { style: { left: '0%', top: '40%' } },
      { style: { left: '16%', top: '35%' } },
      { style: { left: '33%', top: '30%' } },
      { style: { left: '50%', top: '45%' } },
      { style: { left: '66%', top: '40%' } },
      { style: { left: '83%', top: '50%' } },
      { style: { left: '100%', top: '45%' } }
    ]
  }
])

// 设备运行分析数据
const deviceAnalyticsTabs = reactive([
  { label: '今日', value: 'today' },
  { label: '本周', value: 'week' },
  { label: '本月', value: 'month' }
])
const currentDeviceTab = ref('today')
const todayEnergy = ref(45.6)
const energyTrend = ref('-5.2%')
const energyTrendClass = ref('positive')
const totalRuntime = ref(18.5)
const faultCount = ref(1)

const deviceEfficiencyData = reactive([
  {
    id: 1,
    name: '1号增氧机',
    icon: '💨',
    efficiency: 92,
    efficiencyClass: 'high',
    energy: 12.5,
    runtime: 8.5,
    faultRisk: ''
  },
  {
    id: 2,
    name: '2号增氧机',
    icon: '💨',
    efficiency: 88,
    efficiencyClass: 'medium',
    energy: 8.2,
    runtime: 5.2,
    faultRisk: ''
  },
  {
    id: 3,
    name: '自动投饵机',
    icon: '🍽️',
    efficiency: 95,
    efficiencyClass: 'high',
    energy: 3.1,
    runtime: 2.0,
    faultRisk: ''
  },
  {
    id: 4,
    name: '水泵',
    icon: '💧',
    efficiency: 75,
    efficiencyClass: 'low',
    energy: 18.5,
    runtime: 12.0,
    faultRisk: '电机温度偏高'
  },
  {
    id: 5,
    name: '备用增氧机',
    icon: '💨',
    efficiency: 0,
    efficiencyClass: 'offline',
    energy: 0,
    runtime: 0,
    faultRisk: '设备离线'
  }
])

const switchDeviceTab = (tab) => {
  currentDeviceTab.value = tab
  // 模拟数据切换
  if (tab === 'today') {
    todayEnergy.value = 45.6
    energyTrend.value = '-5.2%'
    totalRuntime.value = 18.5
  } else if (tab === 'week') {
    todayEnergy.value = 318.5
    energyTrend.value = '-3.8%'
    totalRuntime.value = 128.5
  } else {
    todayEnergy.value = 1368.2
    energyTrend.value = '+2.1%'
    totalRuntime.value = 552.0
  }
  ElMessage.success(`已切换到${deviceAnalyticsTabs.find(t => t.value === tab)?.label}数据`)
}

const switchChartTab = (tab) => {
  currentChartTab.value = tab
  ElMessage.success(`已切换到${chartTabs.find(t => t.value === tab)?.label}视图`)
}

const selectMetric = (metric) => {
  selectedMetric.value = metric
}

const showAiSuggestionDetail = (suggestion) => {
  ElMessageBox.alert(
    `<div style="text-align: left;">
      <div style="margin-bottom: 16px;">
        <strong style="color: #00c3ff; font-size: 16px;">📊 分析依据</strong>
        <div style="margin-top: 8px; color: #6b8cae;">${suggestion.basis}</div>
      </div>
      <div style="margin-bottom: 16px;">
        <strong style="color: #00c3ff; font-size: 16px;">🔗 数据来源</strong>
        <div style="margin-top: 8px; color: #6b8cae;">${suggestion.dataSource}</div>
      </div>
      <div style="margin-bottom: 16px;">
        <strong style="color: #00c3ff; font-size: 16px;">🤖 AI模型</strong>
        <div style="margin-top: 8px; color: #6b8cae;">${suggestion.model}</div>
      </div>
      <div>
        <strong style="color: #00c3ff; font-size: 16px;">💡 养殖建议</strong>
        <div style="margin-top: 8px; color: #00c853;">${suggestion.suggestion}</div>
      </div>
    </div>`,
    `${suggestion.title} - AI分析详情`,
    {
      confirmButtonText: '应用建议',
      cancelButtonText: '关闭',
      dangerouslyUseHTMLString: true,
      callback: (action) => {
        if (action === 'confirm') {
          executeSuggestion(suggestion)
        }
      }
    }
  )
}

// 病害知识库数据
const diseaseTabs = reactive([
  { label: '识别', value: 'detect' },
  { label: '知识库', value: 'knowledge' },
  { label: '预警', value: 'warning' }
])
const currentDiseaseTab = ref('detect')
const diseaseSearchKey = ref('')
const selectedDiseaseCategory = ref('all')

const diseaseCategories = reactive([
  { label: '全部', value: 'all' },
  { label: '细菌性疾病', value: 'bacterial' },
  { label: '寄生虫病', value: 'parasite' },
  { label: '真菌性疾病', value: 'fungal' },
  { label: '病毒性疾病', value: 'viral' }
])

const diseaseKnowledgeBase = reactive([
  {
    id: 1,
    name: '细菌性烂鳃病',
    icon: '🦠',
    type: 'bacterial',
    typeText: '细菌性',
    mainSymptoms: '鳃丝腐烂、黏液增多、呼吸困难',
    highSeason: '夏季高温期(6-9月)',
    symptoms: ['鳃丝腐烂呈白色', '黏液分泌增多', '呼吸困难', '游动缓慢', '食欲减退'],
    causes: '水质恶化、溶氧不足、细菌感染',
    treatment: [
      '使用聚维酮碘0.5ppm全池泼洒',
      '恩诺沙星10mg/kg饲料投喂',
      '改善水质，增加溶氧',
      '连续治疗5-7天'
    ],
    prevention: ['定期换水', '保持水质清洁', '合理密度养殖', '加强营养']
  },
  {
    id: 2,
    name: '水霉病',
    icon: '🍄',
    type: 'fungal',
    typeText: '真菌性',
    mainSymptoms: '体表白色棉絮状物、游动异常',
    highSeason: '冬春低温期(12-3月)',
    symptoms: ['体表白色棉絮状物', '游动缓慢', '食欲减退', '鱼体消瘦'],
    causes: '水温低、鱼体受伤、真菌感染',
    treatment: [
      '提高水温至25°C以上',
      '食盐3-5%药浴10分钟',
      '亚甲基蓝2ppm全池泼洒',
      '加强营养，提高抵抗力'
    ],
    prevention: ['避免鱼体受伤', '保持水温稳定', '加强饲养管理']
  },
  {
    id: 3,
    name: '车轮虫病',
    icon: '🐛',
    type: 'parasite',
    typeText: '寄生虫',
    mainSymptoms: '体表黏液增多、狂游、摩擦池壁',
    highSeason: '春夏季(4-8月)',
    symptoms: ['体表黏液增多', '狂游不安', '摩擦池壁', '食欲减退', '鱼体消瘦'],
    causes: '寄生虫感染、水质不良、密度过大',
    treatment: [
      '硫酸铜0.7ppm+硫酸亚铁0.3ppm',
      '全池泼洒，连用2天',
      '治疗后换水1/3',
      '加强营养，促进恢复'
    ],
    prevention: ['定期清塘', '控制养殖密度', '保持良好水质']
  },
  {
    id: 4,
    name: '出血病',
    icon: '🩸',
    type: 'viral',
    typeText: '病毒性',
    mainSymptoms: '体表出血、鳍条充血、眼球突出',
    highSeason: '夏季高温期(7-9月)',
    symptoms: ['体表出血斑点', '鳍条充血', '眼球突出', '腹部膨胀', '游动失衡'],
    causes: '病毒感染、水质恶化、应激反应',
    treatment: [
      '目前无特效药',
      '改善水质，减少应激',
      '投喂免疫增强剂',
      '隔离病鱼，防止传染',
      '严重时建议清塘'
    ],
    prevention: ['加强免疫', '保持水质稳定', '避免应激', '定期消毒']
  },
  {
    id: 5,
    name: '肠炎病',
    icon: '😷',
    type: 'bacterial',
    typeText: '细菌性',
    mainSymptoms: '肛门红肿、腹部膨胀、白便',
    highSeason: '全年均可发生',
    symptoms: ['肛门红肿', '腹部膨胀', '排出白色粪便', '食欲减退', '游动缓慢'],
    causes: '细菌感染、饲料变质、水质不良',
    treatment: [
      '大蒜素拌饵投喂',
      '土霉素20mg/kg饲料',
      '停食1-2天',
      '改善水质',
      '连续治疗5-7天'
    ],
    prevention: ['保证饲料新鲜', '定期消毒', '合理投喂', '保持水质']
  }
])

const preventionTasks = reactive([
  { id: 1, name: '检查水质指标', completed: true, priority: 'high', priorityText: '重要' },
  { id: 2, name: '消毒养殖工具', completed: false, priority: 'medium', priorityText: '普通' },
  { id: 3, name: '投喂免疫增强剂', completed: false, priority: 'high', priorityText: '重要' },
  { id: 4, name: '观察鱼群活动', completed: true, priority: 'medium', priorityText: '普通' }
])

const switchDiseaseTab = (tab) => {
  currentDiseaseTab.value = tab
}

const selectDiseaseCategory = (category) => {
  selectedDiseaseCategory.value = category
}

const filteredDiseases = computed(() => {
  let result = diseaseKnowledgeBase
  
  // 按分类筛选
  if (selectedDiseaseCategory.value !== 'all') {
    result = result.filter(d => d.type === selectedDiseaseCategory.value)
  }
  
  // 按搜索关键词筛选
  if (diseaseSearchKey.value) {
    const key = diseaseSearchKey.value.toLowerCase()
    result = result.filter(d => 
      d.name.toLowerCase().includes(key) ||
      d.mainSymptoms.toLowerCase().includes(key)
    )
  }
  
  return result
})

const showDiseaseDetail = (detection) => {
  ElMessage.info(`查看病害详情: ${detection.diseaseName}`)
}

const showDiseaseKnowledgeDetail = (disease) => {
  ElMessageBox.alert(
    `<div style="text-align: left;">
      <div style="display: flex; align-items: center; gap: 12px; margin-bottom: 20px;">
        <span style="font-size: 32px;">${disease.icon}</span>
        <div>
          <div style="font-size: 18px; font-weight: 700; color: #fff;">${disease.name}</div>
          <div style="font-size: 13px; color: #6b8cae;">${disease.typeText}疾病</div>
        </div>
      </div>
      
      <div style="margin-bottom: 16px;">
        <strong style="color: #00c3ff; font-size: 14px;">🔍 主要症状</strong>
        <div style="margin-top: 8px; color: #a0dfff; line-height: 1.6;">
          ${disease.symptoms.map(s => `• ${s}`).join('<br>')}
        </div>
      </div>
      
      <div style="margin-bottom: 16px;">
        <strong style="color: #00c3ff; font-size: 14px;">🧬 发病原因</strong>
        <div style="margin-top: 8px; color: #a0dfff;">${disease.causes}</div>
      </div>
      
      <div style="margin-bottom: 16px;">
        <strong style="color: #00c3ff; font-size: 14px;">💊 治疗方案</strong>
        <div style="margin-top: 8px; color: #a0dfff; line-height: 1.6;">
          ${disease.treatment.map((t, i) => `${i + 1}. ${t}`).join('<br>')}
        </div>
      </div>
      
      <div>
        <strong style="color: #00c3ff; font-size: 14px;">🛡️ 预防措施</strong>
        <div style="margin-top: 8px; color: #00c853; line-height: 1.6;">
          ${disease.prevention.map(p => `✓ ${p}`).join('<br>')}
        </div>
      </div>
    </div>`,
    '病害详情',
    {
      confirmButtonText: '我知道了',
      dangerouslyUseHTMLString: true
    }
  )
}

const togglePreventionTask = (task) => {
  task.completed = !task.completed
  if (task.completed) {
    ElMessage.success(`已完成: ${task.name}`)
  }
}

// 塘口管理数据
const selectedPond = ref(1)
const ponds = reactive([
  {
    id: 1,
    name: '1号塘 - 生鱼养殖',
    area: 5.2,
    species: '生鱼(乌鳢)',
    density: 8000,
    seedDate: '2024-03-15',
    days: 168,
    totalDays: 240,
    progress: 70,
    currentSize: 450,
    estimatedYield: 15600,
    survivalRate: 92,
    logs: [
      { id: 1, date: '今天 08:30', type: 'feeding', typeText: '投喂', description: '投喂生鱼配合饲料15kg' },
      { id: 2, date: '今天 06:00', type: 'water', typeText: '水质', description: '溶解氧7.2mg/L，水质正常' },
      { id: 3, date: '昨天 16:00', type: 'medicine', typeText: '用药', description: '消毒处理，使用聚维酮碘' },
      { id: 4, date: '昨天 08:00', type: 'feeding', typeText: '投喂', description: '投喂生鱼配合饲料15kg' }
    ]
  },
  {
    id: 2,
    name: '2号塘 - 罗虾养殖',
    area: 3.8,
    species: '罗氏沼虾',
    density: 12000,
    seedDate: '2024-04-01',
    days: 151,
    totalDays: 180,
    progress: 84,
    currentSize: 35,
    estimatedYield: 3800,
    survivalRate: 88,
    logs: [
      { id: 1, date: '今天 09:00', type: 'feeding', typeText: '投喂', description: '投喂罗虾配合饲料8kg' },
      { id: 2, date: '昨天 14:00', type: 'check', typeText: '检查', description: '检查虾蜕壳情况，正常' }
    ]
  },
  {
    id: 3,
    name: '3号塘 - 生鱼养殖',
    area: 4.5,
    species: '生鱼(乌鳢)',
    density: 7500,
    seedDate: '2024-05-10',
    days: 102,
    totalDays: 240,
    progress: 43,
    currentSize: 280,
    estimatedYield: 12000,
    survivalRate: 95,
    logs: [
      { id: 1, date: '今天 08:00', type: 'feeding', typeText: '投喂', description: '投喂生鱼配合饲料12kg' }
    ]
  }
])

const currentPond = computed(() => {
  return ponds.find(p => p.id === selectedPond.value)
})

const switchPond = () => {
  ElMessage.success(`已切换到${currentPond.value?.name}`)
}

const showAddLog = () => {
  ElMessageBox.prompt('请输入日志内容', '添加生产日志', {
    confirmButtonText: '确定',
    cancelButtonText: '取消'
  }).then(({ value }) => {
    if (value && currentPond.value) {
      const now = new Date()
      const timeStr = `${now.getHours().toString().padStart(2, '0')}:${now.getMinutes().toString().padStart(2, '0')}`
      currentPond.value.logs.unshift({
        id: Date.now(),
        date: `今天 ${timeStr}`,
        type: 'other',
        typeText: '其他',
        description: value
      })
      ElMessage.success('日志添加成功')
    }
  })
}

// 生产报表数据
const reportTabs = reactive([
  { label: '日报', value: 'daily' },
  { label: '周报', value: 'weekly' },
  { label: '月报', value: 'monthly' }
])
const currentReportTab = ref('daily')

const reportData = reactive({
  feedCost: 2450,
  feedCostTrend: 5.2,
  medicineCost: 380,
  medicineCostTrend: -12.5,
  energyCost: 520,
  energyCostTrend: 3.8,
  totalCost: 3350
})

const switchReportTab = (tab) => {
  currentReportTab.value = tab
  // 模拟切换报表数据
  const multipliers = { daily: 1, weekly: 7, monthly: 30 }
  const multiplier = multipliers[tab]
  reportData.feedCost = Math.round(2450 * multiplier)
  reportData.medicineCost = Math.round(380 * multiplier)
  reportData.energyCost = Math.round(520 * multiplier)
  reportData.totalCost = reportData.feedCost + reportData.medicineCost + reportData.energyCost
  ElMessage.success(`已切换到${tab === 'daily' ? '日报' : tab === 'weekly' ? '周报' : '月报'}`)
}

const generateReport = () => {
  ElMessage.success('生产报表生成成功')
  // 模拟打开报表预览
  window.open('#', '_blank')
}

const exportReport = () => {
  ElMessage.success('报表导出成功')
  // 模拟下载Excel
  const link = document.createElement('a')
  link.href = 'data:text/csv;charset=utf-8,日期,饲料成本,用药成本,能耗成本,总成本\n2024-08-30,2450,380,520,3350'
  link.download = `生产报表_${currentReportTab.value}_${new Date().toISOString().split('T')[0]}.csv`
  link.click()
}

const recentDetections = reactive([
  {
    id: 1,
    image: '/static/disease1.jpg',
    diseaseName: '细菌性烂鳃病',
    time: '2天前',
    severity: 'medium',
    severityText: '中度'
  }
])

const todayTasks = reactive([
  {
    id: 1,
    title: '上午投喂',
    time: '08:00',
    priority: 'high',
    priorityText: '重要',
    completed: true,
    actionText: '去投喂'
  },
  {
    id: 2,
    title: '水质检测',
    time: '10:00',
    priority: 'medium',
    priorityText: '普通',
    completed: false,
    actionText: '去检测'
  },
  {
    id: 3,
    title: '设备巡检',
    time: '14:00',
    priority: 'medium',
    priorityText: '普通',
    completed: false,
    actionText: '去巡检'
  },
  {
    id: 4,
    title: '下午投喂',
    time: '16:00',
    priority: 'high',
    priorityText: '重要',
    completed: false,
    actionText: '去投喂'
  }
])

const completedTasks = computed(() => todayTasks.filter(t => t.completed).length)
const totalTasks = computed(() => todayTasks.length)

const feedingSchedule = reactive([
  { id: 1, time: '08:00', amount: 15, feedType: '生鱼配合饲料', completed: true, current: false },
  { id: 2, time: '12:00', amount: 10, feedType: '罗虾配合饲料', completed: false, current: true },
  { id: 3, time: '16:00', amount: 15, feedType: '生鱼配合饲料', completed: false, current: false },
  { id: 4, time: '20:00', amount: 8, feedType: '夜食饲料', completed: false, current: false }
])

const nextFeedingTime = computed(() => {
  const next = feedingSchedule.find(f => !f.completed)
  return next ? next.time : '--:--'
})

const totalFeedToday = computed(() => {
  return feedingSchedule.reduce((sum, f) => sum + f.amount, 0)
})

const feedingProgress = computed(() => {
  const completed = feedingSchedule.filter(f => f.completed).length
  return Math.round((completed / feedingSchedule.length) * 100)
})

const currentSubsidy = ref({
  name: '生态养殖补贴',
  amount: 15000,
  progress: 60,
  progressText: '审核中 - 预计3个工作日内完成'
})

const availableSubsidies = reactive([
  {
    id: 1,
    title: '智能化养殖设备补贴',
    description: '智能投饵机、水质监测设备购置补贴',
    amount: 20000,
    deadline: '2025-09-30'
  },
  {
    id: 2,
    title: '环保设施建设补贴',
    description: '养殖尾水处理设施建设补贴',
    amount: 30000,
    deadline: '2025-12-31'
  }
])

const timerSettings = reactive({
  startTime: '08:00',
  duration: '60',
  repeatDays: []
})

const weekDays = [
  { label: '日', value: 0 },
  { label: '一', value: 1 },
  { label: '二', value: 2 },
  { label: '三', value: 3 },
  { label: '四', value: 4 },
  { label: '五', value: 5 },
  { label: '六', value: 6 }
]

const diseaseResult = reactive({
  image: '',
  name: '',
  confidence: 0,
  severity: '',
  severityText: '',
  treatmentSteps: [],
  medicines: []
})

const toggleDevice = (device) => {
  if (!device.online) {
    ElMessage.warning('设备离线，无法操作')
    return
  }
  device.running = !device.running
  device.status = device.running ? 'running' : 'standby'
  device.statusText = device.running ? '运行中' : '待机'
  ElMessage.success(`${device.name}已${device.running ? '启动' : '停止'}`)
}

const showDeviceTimer = (device) => {
  if (!device.online) {
    ElMessage.warning('设备离线，无法设置定时')
    return
  }
  selectedDevice.value = device
  showTimerModal.value = true
}

const showDeviceDetail = (device) => {
  ElMessage.info(`查看${device.name}详情`)
}

const closeTimerModal = () => {
  showTimerModal.value = false
  selectedDevice.value = null
}

const toggleRepeatDay = (day) => {
  const index = timerSettings.repeatDays.indexOf(day)
  if (index > -1) {
    timerSettings.repeatDays.splice(index, 1)
  } else {
    timerSettings.repeatDays.push(day)
  }
}

const saveTimer = () => {
  ElMessage.success('定时任务设置成功')
  closeTimerModal()
}

const refreshAISuggestion = () => {
  ElMessage.success('AI建议已更新')
}

const executeSuggestion = (suggestion) => {
  if (suggestion.action === 'adjustFeeding') {
    ElMessage.success('投喂计划已调整')
  } else if (suggestion.action === 'setTimer') {
    const device = devices.find(d => d.name.includes('增氧机'))
    if (device) {
      showDeviceTimer(device)
    }
  } else if (suggestion.action === 'viewPlan') {
    ElMessage.info('查看病害预防方案')
  }
}

const uploadDiseaseImage = () => {
  const input = document.createElement('input')
  input.type = 'file'
  input.accept = 'image/*'
  input.onchange = (e) => {
    const file = e.target.files[0]
    if (file) {
      simulateDiseaseDetection(file)
    }
  }
  input.click()
}

const simulateDiseaseDetection = (file) => {
  ElMessage.info('正在识别病害...')
  setTimeout(() => {
    diseaseResult.image = URL.createObjectURL(file)
    diseaseResult.name = '细菌性烂鳃病'
    diseaseResult.confidence = 92
    diseaseResult.severity = 'medium'
    diseaseResult.severityText = '中度感染'
    diseaseResult.treatmentSteps = [
      '立即隔离病鱼，防止传染扩散',
      '使用聚维酮碘进行药浴处理',
      '改善水质，增加溶氧量',
      '投喂药饵，连续5-7天'
    ]
    diseaseResult.medicines = [
      { name: '聚维酮碘', dosage: '0.5ppm药浴' },
      { name: '恩诺沙星', dosage: '10mg/kg饲料' }
    ]
    showDiseaseResult.value = true
  }, 2000)
}

const closeDiseaseResult = () => {
  showDiseaseResult.value = false
}

const consultExpert = () => {
  ElMessage.info('正在连接专家...')
  closeDiseaseResult()
}

const toggleTask = (task) => {
  task.completed = !task.completed
  if (task.completed) {
    ElMessage.success(`任务"${task.title}"已完成`)
  }
}

const executeTask = (task) => {
  ElMessage.info(`执行任务: ${task.title}`)
}

const showAddTask = () => {
  ElMessageBox.prompt('请输入任务名称', '添加新任务', {
    confirmButtonText: '确定',
    cancelButtonText: '取消'
  }).then(({ value }) => {
    if (value) {
      todayTasks.push({
        id: Date.now(),
        title: value,
        time: '待安排',
        priority: 'medium',
        priorityText: '普通',
        completed: false,
        actionText: '执行'
      })
      ElMessage.success('任务添加成功')
    }
  })
}

const applySubsidy = (subsidy) => {
  ElMessageBox.confirm(
    `确认申请"${subsidy.title}"？系统将自动提取您的养殖数据完成申请。`,
    '补贴申请确认',
    {
      confirmButtonText: '确认申请',
      cancelButtonText: '取消',
      type: 'info'
    }
  ).then(() => {
    ElMessage.success('申请已提交，请等待审核')
  })
}

const startVoiceInput = () => {
  showVoiceModal.value = true
  voiceText.value = '正在聆听...'
  
  setTimeout(() => {
    voiceText.value = '识别中...'
  }, 1000)
  
  setTimeout(() => {
    voiceText.value = '"开启1号增氧机"'
  }, 2000)
  
  setTimeout(() => {
    const device = devices.find(d => d.id === 1)
    if (device && !device.running) {
      toggleDevice(device)
    }
    showVoiceModal.value = false
    ElMessage.success('语音指令执行成功')
  }, 3000)
}

const closeVoiceModal = () => {
  showVoiceModal.value = false
}

const showNotifications = () => {
  ElMessage.info('查看通知消息')
}

let dataUpdateTimer = null

onMounted(() => {
  dataUpdateTimer = setInterval(() => {
    devices.forEach(device => {
      if (device.running) {
        const currentMinutes = parseInt(device.runningTime?.split('小时')[0] || 0) * 60 + 
                              parseInt(device.runningTime?.split('小时')[1]?.replace('分', '') || 0)
        const newMinutes = currentMinutes + 1
        const hours = Math.floor(newMinutes / 60)
        const minutes = newMinutes % 60
        device.runningTime = `${hours}小时${minutes}分`
      }
    })
  }, 60000)
})

onUnmounted(() => {
  if (dataUpdateTimer) {
    clearInterval(dataUpdateTimer)
  }
})
</script>

<style scoped>
.farmer-dashboard {
  min-height: 100vh;
  background: linear-gradient(180deg, #0a1628 0%, #0d2137 100%);
  padding: 20px;
  box-sizing: border-box;
  overflow: auto;
}

.dashboard-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 20px;
  margin-bottom: 20px;
}

.user-greeting {
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.greeting-text {
  font-size: 28px;
  font-weight: 700;
  color: #fff;
}

.greeting-sub {
  font-size: 16px;
  color: #6b8cae;
}

.header-right {
  display: flex;
  gap: 16px;
}

.voice-btn {
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 12px 24px;
  background: linear-gradient(135deg, #00c3ff 0%, #0080ff 100%);
  border-radius: 30px;
  cursor: pointer;
  transition: all 0.3s;
}

.voice-btn:hover {
  transform: scale(1.05);
  box-shadow: 0 0 20px rgba(0, 195, 255, 0.5);
}

.voice-icon {
  font-size: 24px;
}

.voice-text {
  font-size: 16px;
  font-weight: 600;
  color: #fff;
}

.notification-btn {
  position: relative;
  width: 50px;
  height: 50px;
  display: flex;
  align-items: center;
  justify-content: center;
  background: rgba(0, 195, 255, 0.1);
  border: 1px solid rgba(0, 195, 255, 0.3);
  border-radius: 50%;
  cursor: pointer;
}

.bell-icon {
  font-size: 24px;
}

.badge {
  position: absolute;
  top: -5px;
  right: -5px;
  min-width: 20px;
  height: 20px;
  padding: 0 6px;
  background: #ff4d4f;
  border-radius: 10px;
  font-size: 12px;
  color: #fff;
  display: flex;
  align-items: center;
  justify-content: center;
}

.core-stats {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 16px;
  margin-bottom: 20px;
}

.stat-card {
  display: flex;
  align-items: center;
  gap: 16px;
  padding: 20px;
  background: rgba(13, 33, 55, 0.8);
  border: 1px solid rgba(0, 195, 255, 0.2);
  border-radius: 16px;
  transition: all 0.3s;
}

.stat-card:hover {
  transform: translateY(-2px);
  border-color: rgba(0, 195, 255, 0.5);
}

.stat-icon {
  font-size: 40px;
}

.stat-info {
  flex: 1;
}

.stat-value {
  font-size: 28px;
  font-weight: 700;
  color: #fff;
}

.stat-label {
  font-size: 14px;
  color: #6b8cae;
  margin-top: 4px;
}

.stat-trend {
  padding: 6px 12px;
  border-radius: 20px;
  font-size: 14px;
  font-weight: 600;
}

.stat-trend.good {
  background: rgba(0, 200, 83, 0.2);
  color: #00c853;
}

.stat-trend.normal {
  background: rgba(0, 195, 255, 0.2);
  color: #00c3ff;
}

.stat-trend.warning {
  background: rgba(255, 170, 0, 0.2);
  color: #ffaa00;
}

.main-content {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 20px;
}

.left-section,
.right-section {
  display: flex;
  flex-direction: column;
  gap: 20px;
}

.device-control-panel,
.device-analytics-panel,
.ai-suggestion-panel,
.disease-detection-panel,
.pond-management-panel,
.quick-tasks-panel,
.feeding-schedule-panel,
.report-panel,
.subsidy-panel,
.water-quality-chart-panel {
  background: rgba(13, 33, 55, 0.8);
  border: 1px solid rgba(0, 195, 255, 0.2);
  border-radius: 16px;
  overflow: hidden;
}

/* 塘口管理面板 */
.pond-management-panel {
  .pond-selector {
    select {
      padding: 8px 32px 8px 16px;
      background: rgba(10, 22, 40, 0.6);
      border: 1px solid rgba(0, 195, 255, 0.2);
      border-radius: 8px;
      font-size: 14px;
      color: #fff;
      cursor: pointer;
      appearance: none;
      background-image: url("data:image/svg+xml,%3Csvg xmlns='http://www.w3.org/2000/svg' width='12' height='12' viewBox='0 0 12 12'%3E%3Cpath fill='%2300c3ff' d='M6 8L1 3h10z'/%3E%3C/svg%3E");
      background-repeat: no-repeat;
      background-position: right 12px center;
      
      &:focus {
        outline: none;
        border-color: #00c3ff;
      }
      
      option {
        background: #0d2137;
        color: #fff;
      }
    }
  }
  
  .pond-content {
    padding: 16px;
  }
  
  .pond-basic-info {
    display: grid;
    grid-template-columns: repeat(2, 1fr);
    gap: 12px;
    margin-bottom: 20px;
    padding-bottom: 16px;
    border-bottom: 1px solid rgba(0, 195, 255, 0.1);
    
    .info-row {
      display: flex;
      justify-content: space-between;
      
      .info-label {
        font-size: 13px;
        color: #6b8cae;
      }
      
      .info-value {
        font-size: 13px;
        font-weight: 600;
        color: #fff;
      }
    }
  }
  
  .pond-production {
    margin-bottom: 20px;
    
    .production-title {
      font-size: 14px;
      font-weight: 600;
      color: #fff;
      margin-bottom: 12px;
    }
    
    .production-progress {
      margin-bottom: 16px;
      
      .progress-bar {
        height: 10px;
        background: rgba(0, 60, 120, 0.5);
        border-radius: 5px;
        overflow: hidden;
        margin-bottom: 8px;
        
        .progress-fill {
          height: 100%;
          background: linear-gradient(90deg, #00c3ff, #0080ff);
          border-radius: 5px;
          transition: width 0.5s ease;
        }
      }
      
      .progress-text {
        font-size: 12px;
        color: #6b8cae;
      }
    }
    
    .production-stats {
      display: grid;
      grid-template-columns: repeat(3, 1fr);
      gap: 12px;
      
      .stat-item {
        display: flex;
        flex-direction: column;
        align-items: center;
        padding: 12px;
        background: rgba(10, 22, 40, 0.6);
        border-radius: 10px;
        
        .stat-label {
          font-size: 11px;
          color: #6b8cae;
          margin-bottom: 6px;
        }
        
        .stat-value {
          font-size: 18px;
          font-weight: 700;
          color: #00c3ff;
        }
      }
    }
  }
  
  .pond-logs {
    .logs-header {
      display: flex;
      justify-content: space-between;
      align-items: center;
      margin-bottom: 12px;
      
      .logs-title {
        font-size: 14px;
        font-weight: 600;
        color: #fff;
      }
      
      .add-log-btn {
        padding: 6px 12px;
        background: rgba(0, 195, 255, 0.2);
        border: 1px solid rgba(0, 195, 255, 0.3);
        border-radius: 20px;
        font-size: 12px;
        color: #00c3ff;
        cursor: pointer;
        transition: all 0.3s;
        
        &:hover {
          background: rgba(0, 195, 255, 0.3);
        }
      }
    }
    
    .logs-list {
      display: flex;
      flex-direction: column;
      gap: 10px;
      max-height: 200px;
      overflow-y: auto;
      
      .log-item {
        display: flex;
        gap: 12px;
        padding: 12px;
        background: rgba(10, 22, 40, 0.6);
        border-radius: 10px;
        
        .log-date {
          font-size: 12px;
          color: #6b8cae;
          white-space: nowrap;
        }
        
        .log-content {
          flex: 1;
          display: flex;
          flex-direction: column;
          gap: 4px;
          
          .log-type {
            display: inline-block;
            padding: 2px 8px;
            border-radius: 10px;
            font-size: 11px;
            font-weight: 600;
            width: fit-content;
            
            &.feeding {
              background: rgba(0, 200, 83, 0.2);
              color: #00c853;
            }
            
            &.water {
              background: rgba(0, 195, 255, 0.2);
              color: #00c3ff;
            }
            
            &.medicine {
              background: rgba(255, 77, 79, 0.2);
              color: #ff4d4f;
            }
            
            &.check {
              background: rgba(255, 170, 0, 0.2);
              color: #ffaa00;
            }
            
            &.other {
              background: rgba(107, 140, 174, 0.2);
              color: #6b8cae;
            }
          }
          
          .log-desc {
            font-size: 13px;
            color: #a0dfff;
          }
        }
      }
    }
  }
}

/* 设备运行分析面板 */
.device-analytics-panel {
  .analytics-tabs {
    display: flex;
    gap: 8px;
    
    .analytics-tab {
      padding: 6px 16px;
      background: rgba(0, 195, 255, 0.1);
      border: 1px solid rgba(0, 195, 255, 0.2);
      border-radius: 20px;
      font-size: 13px;
      color: #6b8cae;
      cursor: pointer;
      transition: all 0.3s;
      
      &:hover {
        background: rgba(0, 195, 255, 0.2);
        color: #00c3ff;
      }
      
      &.active {
        background: rgba(0, 195, 255, 0.3);
        border-color: #00c3ff;
        color: #00c3ff;
      }
    }
  }
  
  .analytics-content {
    padding: 20px;
  }
  
  .analytics-summary {
    display: grid;
    grid-template-columns: repeat(3, 1fr);
    gap: 16px;
    margin-bottom: 20px;
    
    .summary-card {
      display: flex;
      flex-direction: column;
      align-items: center;
      padding: 16px;
      background: rgba(10, 22, 40, 0.6);
      border: 1px solid rgba(0, 195, 255, 0.15);
      border-radius: 12px;
      
      .summary-label {
        font-size: 12px;
        color: #6b8cae;
        margin-bottom: 8px;
      }
      
      .summary-value {
        font-size: 24px;
        font-weight: 700;
        color: #fff;
        margin-bottom: 4px;
        
        &.warning { color: #ffaa00; }
        &.normal { color: #00c853; }
      }
      
      .summary-trend {
        font-size: 12px;
        font-weight: 600;
        
        &.positive { color: #00c853; }
        &.negative { color: #ff4d4f; }
      }
    }
  }
  
  .device-efficiency-list {
    display: flex;
    flex-direction: column;
    gap: 12px;
    
    .efficiency-item {
      padding: 16px;
      background: rgba(10, 22, 40, 0.6);
      border: 1px solid rgba(0, 195, 255, 0.15);
      border-radius: 12px;
      
      .efficiency-header {
        display: flex;
        align-items: center;
        gap: 10px;
        margin-bottom: 10px;
        
        .device-icon {
          font-size: 24px;
        }
        
        .device-name {
          flex: 1;
          font-size: 15px;
          font-weight: 600;
          color: #fff;
        }
        
        .efficiency-badge {
          padding: 4px 12px;
          border-radius: 20px;
          font-size: 13px;
          font-weight: 700;
          
          &.high {
            background: rgba(0, 200, 83, 0.2);
            color: #00c853;
          }
          
          &.medium {
            background: rgba(0, 195, 255, 0.2);
            color: #00c3ff;
          }
          
          &.low {
            background: rgba(255, 170, 0, 0.2);
            color: #ffaa00;
          }
          
          &.offline {
            background: rgba(255, 77, 79, 0.2);
            color: #ff4d4f;
          }
        }
      }
      
      .efficiency-bar {
        margin-bottom: 10px;
        
        .efficiency-track {
          height: 8px;
          background: rgba(0, 60, 120, 0.5);
          border-radius: 4px;
          overflow: hidden;
          
          .efficiency-fill {
            height: 100%;
            background: linear-gradient(90deg, #00c3ff, #0080ff);
            border-radius: 4px;
            transition: width 0.5s ease;
          }
        }
      }
      
      .efficiency-details {
        display: flex;
        gap: 16px;
        font-size: 12px;
        color: #6b8cae;
        
        .fault-risk {
          color: #ffaa00;
          font-weight: 600;
        }
      }
    }
  }
}

/* 水质趋势图表面板 */
.water-quality-chart-panel {
  .chart-tabs {
    display: flex;
    gap: 8px;
    
    .chart-tab {
      padding: 6px 16px;
      background: rgba(0, 195, 255, 0.1);
      border: 1px solid rgba(0, 195, 255, 0.2);
      border-radius: 20px;
      font-size: 13px;
      color: #6b8cae;
      cursor: pointer;
      transition: all 0.3s;
      
      &:hover {
        background: rgba(0, 195, 255, 0.2);
        color: #00c3ff;
      }
      
      &.active {
        background: rgba(0, 195, 255, 0.3);
        border-color: #00c3ff;
        color: #00c3ff;
      }
    }
  }
  
  .chart-content {
    padding: 20px;
  }
  
  .chart-metrics {
    display: grid;
    grid-template-columns: repeat(4, 1fr);
    gap: 12px;
    margin-bottom: 20px;
    
    .metric-item {
      display: flex;
      flex-direction: column;
      align-items: center;
      padding: 12px;
      background: rgba(10, 22, 40, 0.6);
      border: 1px solid rgba(0, 195, 255, 0.15);
      border-radius: 12px;
      cursor: pointer;
      transition: all 0.3s;
      
      &:hover {
        border-color: rgba(0, 195, 255, 0.4);
        transform: translateY(-2px);
      }
      
      &.active {
        background: rgba(0, 195, 255, 0.15);
        border-color: #00c3ff;
      }
      
      .metric-name {
        font-size: 12px;
        color: #6b8cae;
        margin-bottom: 6px;
      }
      
      .metric-value {
        font-size: 18px;
        font-weight: 700;
        color: #fff;
        margin-bottom: 4px;
        
        &.normal { color: #00c853; }
        &.warning { color: #ffaa00; }
        &.danger { color: #ff4d4f; }
      }
      
      .metric-trend {
        font-size: 12px;
        font-weight: 600;
        
        &.positive { color: #00c853; }
        &.negative { color: #ff4d4f; }
        &.neutral { color: #6b8cae; }
      }
    }
  }
  
  .chart-container {
    height: 200px;
    background: rgba(10, 22, 40, 0.4);
    border-radius: 12px;
    padding: 20px;
    margin-bottom: 16px;
    position: relative;
    
    .chart-placeholder {
      width: 100%;
      height: 100%;
      position: relative;
      
      .chart-line {
        position: absolute;
        left: 0;
        right: 0;
        height: 2px;
        border-top: 2px solid;
        
        &::before {
          content: '';
          position: absolute;
          top: -50px;
          left: 0;
          right: 0;
          height: 100px;
          background: linear-gradient(to bottom, transparent, rgba(0, 195, 255, 0.1), transparent);
        }
        
        .line-point {
          position: absolute;
          width: 8px;
          height: 8px;
          background: #00c3ff;
          border-radius: 50%;
          transform: translate(-50%, -50%);
          box-shadow: 0 0 10px rgba(0, 195, 255, 0.5);
        }
      }
      
      .chart-labels {
        position: absolute;
        bottom: -30px;
        left: 0;
        right: 0;
        display: flex;
        justify-content: space-between;
        
        span {
          font-size: 11px;
          color: #6b8cae;
        }
      }
    }
  }
  
  .chart-legend {
    display: flex;
    justify-content: center;
    gap: 24px;
    
    .legend-item {
      display: flex;
      align-items: center;
      gap: 8px;
      font-size: 12px;
      color: #6b8cae;
      
      .legend-dot {
        width: 12px;
        height: 12px;
        border-radius: 50%;
        
        &.current { background: #00c3ff; }
        &.history { background: #ffaa00; }
        &.warning { background: #ff4d4f; }
      }
    }
  }
}

.panel-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 16px 20px;
  border-bottom: 1px solid rgba(0, 195, 255, 0.1);
}

.panel-header h3 {
  font-size: 18px;
  font-weight: 600;
  color: #fff;
  margin: 0;
}

.panel-status {
  font-size: 14px;
  color: #00c3ff;
}

.refresh-btn {
  width: 36px;
  height: 36px;
  display: flex;
  align-items: center;
  justify-content: center;
  background: rgba(0, 195, 255, 0.1);
  border-radius: 50%;
  cursor: pointer;
  font-size: 18px;
  transition: all 0.3s;
}

.refresh-btn:hover {
  background: rgba(0, 195, 255, 0.2);
  transform: rotate(180deg);
}

.device-grid {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 16px;
  padding: 16px;
}

.device-card {
  background: rgba(10, 22, 40, 0.6);
  border: 1px solid rgba(0, 195, 255, 0.15);
  border-radius: 12px;
  padding: 16px;
  transition: all 0.3s;
}

.device-card:hover {
  border-color: rgba(0, 195, 255, 0.4);
}

.device-card.device-offline {
  opacity: 0.6;
}

.device-header {
  display: flex;
  align-items: center;
  gap: 10px;
  margin-bottom: 12px;
}

.device-icon {
  font-size: 28px;
}

.device-name {
  flex: 1;
  font-size: 16px;
  font-weight: 600;
  color: #fff;
}

.device-status {
  padding: 4px 10px;
  border-radius: 12px;
  font-size: 12px;
  font-weight: 600;
}

.device-status.running {
  background: rgba(0, 200, 83, 0.2);
  color: #00c853;
}

.device-status.standby {
  background: rgba(0, 195, 255, 0.2);
  color: #00c3ff;
}

.device-status.offline {
  background: rgba(255, 77, 79, 0.2);
  color: #ff4d4f;
}

.device-info {
  margin-bottom: 12px;
}

.info-row {
  display: flex;
  justify-content: space-between;
  font-size: 13px;
  margin-bottom: 4px;
}

.info-label {
  color: #6b8cae;
}

.info-value {
  color: #a0dfff;
}

.device-control {
  display: flex;
  gap: 8px;
}

.control-btn {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  border-radius: 10px;
  cursor: pointer;
  transition: all 0.3s;
}

.control-btn.large {
  flex: 1;
  padding: 12px;
  background: rgba(0, 195, 255, 0.1);
  border: 1px solid rgba(0, 195, 255, 0.3);
}

.control-btn.large.active {
  background: rgba(0, 200, 83, 0.2);
  border-color: rgba(0, 200, 83, 0.5);
}

.control-btn.large:hover {
  background: rgba(0, 195, 255, 0.2);
}

.control-btn.large.active:hover {
  background: rgba(0, 200, 83, 0.3);
}

.control-btn.small {
  width: 50px;
  padding: 8px;
  background: rgba(0, 195, 255, 0.05);
  border: 1px solid rgba(0, 195, 255, 0.2);
}

.control-btn.small:hover {
  background: rgba(0, 195, 255, 0.15);
}

.btn-icon {
  font-size: 18px;
}

.btn-text {
  font-size: 12px;
  color: #a0dfff;
  margin-top: 4px;
}

.suggestion-content {
  padding: 16px;
}

.suggestion-item {
  display: flex;
  align-items: flex-start;
  gap: 12px;
  padding: 12px;
  background: rgba(10, 22, 40, 0.6);
  border-radius: 10px;
  margin-bottom: 12px;
  cursor: pointer;
  transition: all 0.3s;
}

.suggestion-item:hover {
  background: rgba(0, 60, 120, 0.4);
  transform: translateX(4px);
}

.suggestion-item:last-child {
  margin-bottom: 0;
}

.suggestion-icon {
  font-size: 28px;
}

.suggestion-text {
  flex: 1;
}

.suggestion-title {
  font-size: 15px;
  font-weight: 600;
  color: #fff;
  margin-bottom: 4px;
}

.suggestion-desc {
  font-size: 13px;
  color: #a0dfff;
  line-height: 1.5;
}

.suggestion-confidence {
  display: flex;
  flex-direction: column;
  align-items: center;
  padding: 4px 8px;
  background: rgba(0, 195, 255, 0.1);
  border-radius: 8px;
  margin-right: 8px;
  
  .confidence-label {
    font-size: 10px;
    color: #6b8cae;
  }
  
  .confidence-value {
    font-size: 14px;
    font-weight: 700;
    color: #00c3ff;
  }
}

.suggestion-action {
  padding: 8px 16px;
  background: linear-gradient(135deg, #00c3ff 0%, #0080ff 100%);
  border-radius: 20px;
  font-size: 13px;
  font-weight: 600;
  color: #fff;
  cursor: pointer;
  transition: all 0.3s;
  white-space: nowrap;
}

.suggestion-action:hover {
  transform: scale(1.05);
}

.detection-content {
  padding: 16px;
}

/* 病害面板标签 */
.disease-tabs {
  display: flex;
  gap: 8px;
  
  .disease-tab {
    padding: 6px 16px;
    background: rgba(0, 195, 255, 0.1);
    border: 1px solid rgba(0, 195, 255, 0.2);
    border-radius: 20px;
    font-size: 13px;
    color: #6b8cae;
    cursor: pointer;
    transition: all 0.3s;
    
    &:hover {
      background: rgba(0, 195, 255, 0.2);
      color: #00c3ff;
    }
    
    &.active {
      background: rgba(0, 195, 255, 0.3);
      border-color: #00c3ff;
      color: #00c3ff;
    }
  }
}

.upload-area {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 30px;
  background: rgba(0, 195, 255, 0.05);
  border: 2px dashed rgba(0, 195, 255, 0.3);
  border-radius: 12px;
  cursor: pointer;
  transition: all 0.3s;
}

.upload-area:hover {
  background: rgba(0, 195, 255, 0.1);
  border-color: rgba(0, 195, 255, 0.5);
}

.upload-icon {
  font-size: 48px;
  margin-bottom: 12px;
}

.upload-text {
  font-size: 18px;
  font-weight: 600;
  color: #fff;
  margin-bottom: 8px;
}

.upload-hint {
  font-size: 13px;
  color: #6b8cae;
}

.recent-detections {
  margin-top: 16px;
  
  .section-title {
    font-size: 14px;
    font-weight: 600;
    color: #fff;
    margin-bottom: 12px;
  }
}

.detection-item {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 12px;
  background: rgba(10, 22, 40, 0.6);
  border-radius: 10px;
  cursor: pointer;
  transition: all 0.3s;
  margin-bottom: 8px;
  
  &:hover {
    background: rgba(0, 60, 120, 0.4);
    transform: translateX(4px);
  }
  
  &:last-child {
    margin-bottom: 0;
  }
}

.detection-image {
  width: 60px;
  height: 60px;
  border-radius: 8px;
  overflow: hidden;
  background: #1a2a4a;
}

.detection-image img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.detection-info {
  flex: 1;
}

.disease-name {
  font-size: 14px;
  font-weight: 600;
  color: #fff;
}

.detection-time {
  font-size: 12px;
  color: #6b8cae;
  margin-top: 4px;
}

.detection-status {
  padding: 4px 10px;
  border-radius: 10px;
  font-size: 12px;
  font-weight: 600;
}

.detection-status.medium {
  background: rgba(255, 170, 0, 0.2);
  color: #ffaa00;
}

/* 病害知识库样式 */
.disease-knowledge-content {
  padding: 16px;
  
  .disease-search {
    position: relative;
    margin-bottom: 16px;
    
    input {
      width: 100%;
      padding: 12px 40px 12px 16px;
      background: rgba(10, 22, 40, 0.6);
      border: 1px solid rgba(0, 195, 255, 0.2);
      border-radius: 10px;
      font-size: 14px;
      color: #fff;
      
      &::placeholder {
        color: #6b8cae;
      }
      
      &:focus {
        outline: none;
        border-color: #00c3ff;
      }
    }
    
    .search-icon {
      position: absolute;
      right: 12px;
      top: 50%;
      transform: translateY(-50%);
      font-size: 18px;
    }
  }
  
  .disease-categories {
    display: flex;
    flex-wrap: wrap;
    gap: 8px;
    margin-bottom: 16px;
    
    .category-tag {
      padding: 6px 12px;
      background: rgba(0, 195, 255, 0.1);
      border: 1px solid rgba(0, 195, 255, 0.2);
      border-radius: 20px;
      font-size: 12px;
      color: #6b8cae;
      cursor: pointer;
      transition: all 0.3s;
      
      &:hover {
        background: rgba(0, 195, 255, 0.2);
        color: #00c3ff;
      }
      
      &.active {
        background: rgba(0, 195, 255, 0.3);
        border-color: #00c3ff;
        color: #00c3ff;
      }
    }
  }
  
  .disease-list {
    display: flex;
    flex-direction: column;
    gap: 12px;
    max-height: 300px;
    overflow-y: auto;
    
    .disease-card {
      padding: 16px;
      background: rgba(10, 22, 40, 0.6);
      border: 1px solid rgba(0, 195, 255, 0.15);
      border-radius: 12px;
      cursor: pointer;
      transition: all 0.3s;
      
      &:hover {
        background: rgba(0, 60, 120, 0.4);
        border-color: rgba(0, 195, 255, 0.4);
        transform: translateX(4px);
      }
      
      .disease-header {
        display: flex;
        align-items: center;
        gap: 10px;
        margin-bottom: 10px;
        
        .disease-icon {
          font-size: 24px;
        }
        
        .disease-name {
          flex: 1;
          font-size: 15px;
          font-weight: 600;
          color: #fff;
        }
        
        .disease-tag {
          padding: 4px 10px;
          border-radius: 20px;
          font-size: 11px;
          font-weight: 600;
          
          &.bacterial {
            background: rgba(255, 77, 79, 0.2);
            color: #ff4d4f;
          }
          
          &.fungal {
            background: rgba(255, 170, 0, 0.2);
            color: #ffaa00;
          }
          
          &.parasite {
            background: rgba(0, 195, 255, 0.2);
            color: #00c3ff;
          }
          
          &.viral {
            background: rgba(155, 89, 182, 0.2);
            color: #9b59b6;
          }
        }
      }
      
      .disease-symptoms,
      .disease-season {
        font-size: 12px;
        color: #6b8cae;
        margin-bottom: 6px;
        
        .symptom-label,
        .season-label {
          color: #a0dfff;
        }
        
        .symptom-text,
        .season-text {
          margin-left: 4px;
        }
      }
    }
  }
}

/* 病害预警样式 */
.disease-warning-content {
  padding: 16px;
  
  .warning-summary {
    margin-bottom: 20px;
    
    .warning-item {
      display: flex;
      align-items: center;
      gap: 12px;
      padding: 12px;
      background: rgba(255, 170, 0, 0.1);
      border: 1px solid rgba(255, 170, 0, 0.2);
      border-radius: 10px;
      margin-bottom: 10px;
      
      .warning-icon {
        font-size: 24px;
      }
      
      .warning-text {
        font-size: 14px;
        color: #ffaa00;
      }
    }
  }
  
  .prevention-tasks {
    .section-title {
      font-size: 14px;
      font-weight: 600;
      color: #fff;
      margin-bottom: 12px;
    }
    
    .task-item {
      display: flex;
      align-items: center;
      gap: 12px;
      padding: 12px;
      background: rgba(10, 22, 40, 0.6);
      border-radius: 10px;
      margin-bottom: 8px;
      
      .task-checkbox {
        cursor: pointer;
        font-size: 20px;
      }
      
      .task-text {
        flex: 1;
        font-size: 14px;
        color: #fff;
        
        &.completed {
          text-decoration: line-through;
          color: #6b8cae;
        }
      }
      
      .task-priority {
        padding: 4px 10px;
        border-radius: 20px;
        font-size: 11px;
        font-weight: 600;
        
        &.high {
          background: rgba(255, 77, 79, 0.2);
          color: #ff4d4f;
        }
        
        &.medium {
          background: rgba(0, 195, 255, 0.2);
          color: #00c3ff;
        }
      }
    }
  }
}

.task-count {
  font-size: 16px;
  font-weight: 600;
  color: #00c3ff;
}

.task-list {
  padding: 16px;
}

.task-item {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 14px;
  background: rgba(10, 22, 40, 0.6);
  border-radius: 10px;
  margin-bottom: 10px;
  transition: all 0.3s;
}

.task-item:last-child {
  margin-bottom: 0;
}

.task-item.completed {
  opacity: 0.6;
}

.task-item.completed .task-title {
  text-decoration: line-through;
}

.task-checkbox {
  cursor: pointer;
}

.checkbox-icon {
  font-size: 24px;
}

.task-content {
  flex: 1;
}

.task-title {
  font-size: 16px;
  font-weight: 600;
  color: #fff;
}

.task-meta {
  display: flex;
  gap: 12px;
  margin-top: 6px;
}

.task-time {
  font-size: 13px;
  color: #6b8cae;
}

.task-priority {
  padding: 2px 8px;
  border-radius: 8px;
  font-size: 12px;
}

.task-priority.high {
  background: rgba(255, 77, 79, 0.2);
  color: #ff4d4f;
}

.task-priority.medium {
  background: rgba(0, 195, 255, 0.2);
  color: #00c3ff;
}

.task-quick-action {
  padding: 8px 16px;
  background: linear-gradient(135deg, #00c3ff 0%, #0080ff 100%);
  border-radius: 20px;
  font-size: 13px;
  font-weight: 600;
  color: #fff;
  cursor: pointer;
}

.add-task-btn {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 8px;
  padding: 14px;
  margin: 0 16px 16px;
  background: rgba(0, 195, 255, 0.1);
  border: 1px dashed rgba(0, 195, 255, 0.3);
  border-radius: 10px;
  cursor: pointer;
  transition: all 0.3s;
}

.add-task-btn:hover {
  background: rgba(0, 195, 255, 0.15);
  border-color: rgba(0, 195, 255, 0.5);
}

.add-icon {
  font-size: 20px;
}

.add-text {
  font-size: 14px;
  color: #00c3ff;
}

.next-feeding {
  font-size: 14px;
  color: #00c3ff;
}

.feeding-timeline {
  padding: 16px;
}

.feeding-item {
  display: flex;
  align-items: center;
  gap: 16px;
  padding: 12px;
  background: rgba(10, 22, 40, 0.6);
  border-radius: 10px;
  margin-bottom: 10px;
}

.feeding-item.current {
  background: rgba(0, 195, 255, 0.1);
  border: 1px solid rgba(0, 195, 255, 0.3);
}

.feeding-item.done {
  opacity: 0.6;
}

.feeding-time {
  font-size: 18px;
  font-weight: 700;
  color: #fff;
  min-width: 60px;
}

.feeding-info {
  flex: 1;
}

.feeding-amount {
  font-size: 16px;
  font-weight: 600;
  color: #fff;
}

.feeding-type {
  font-size: 13px;
  color: #6b8cae;
}

.feeding-status {
  font-size: 13px;
  color: #a0dfff;
}

.feeding-summary {
  display: flex;
  justify-content: space-around;
  padding: 16px;
  border-top: 1px solid rgba(0, 195, 255, 0.1);
}

.summary-item {
  text-align: center;
}

.summary-label {
  font-size: 13px;
  color: #6b8cae;
}

.summary-value {
  font-size: 20px;
  font-weight: 700;
  color: #00c3ff;
  margin-top: 4px;
}

.current-subsidy {
  padding: 16px;
  background: rgba(0, 195, 255, 0.05);
  border-radius: 10px;
  margin: 16px;
}

.subsidy-name {
  font-size: 16px;
  font-weight: 600;
  color: #fff;
}

.subsidy-amount {
  font-size: 28px;
  font-weight: 700;
  color: #00c3ff;
  margin: 8px 0;
}

.subsidy-progress {
  margin-top: 12px;
}

.progress-bar {
  height: 8px;
  background: rgba(0, 195, 255, 0.2);
  border-radius: 4px;
  overflow: hidden;
}

.progress-fill {
  height: 100%;
  background: linear-gradient(90deg, #00c3ff 0%, #0080ff 100%);
  border-radius: 4px;
  transition: width 0.3s;
}

.progress-text {
  font-size: 13px;
  color: #a0dfff;
  margin-top: 8px;
}

/* 生产报表面板样式 */
.report-panel {
  .report-tabs {
    display: flex;
    gap: 8px;
    
    .report-tab {
      padding: 6px 14px;
      background: rgba(0, 195, 255, 0.1);
      border: 1px solid rgba(0, 195, 255, 0.2);
      border-radius: 20px;
      font-size: 12px;
      color: #6b8cae;
      cursor: pointer;
      transition: all 0.3s;
      
      &:hover {
        background: rgba(0, 195, 255, 0.2);
        color: #00c3ff;
      }
      
      &.active {
        background: rgba(0, 195, 255, 0.3);
        border-color: #00c3ff;
        color: #00c3ff;
      }
    }
  }
  
  .report-content {
    padding: 16px;
  }
  
  .report-summary {
    margin-bottom: 20px;
    
    .summary-row {
      display: flex;
      align-items: center;
      gap: 12px;
      padding: 12px 0;
      border-bottom: 1px solid rgba(0, 195, 255, 0.1);
      
      &:last-child {
        border-bottom: none;
      }
      
      &.total {
        padding-top: 16px;
        margin-top: 8px;
        border-top: 2px solid rgba(0, 195, 255, 0.3);
        
        .summary-label {
          font-size: 15px;
          font-weight: 600;
        }
        
        .summary-value {
          font-size: 20px;
          color: #ffaa00;
        }
      }
      
      .summary-label {
        flex: 1;
        font-size: 14px;
        color: #6b8cae;
      }
      
      .summary-value {
        font-size: 16px;
        font-weight: 600;
        color: #fff;
      }
      
      .summary-trend {
        padding: 4px 8px;
        border-radius: 10px;
        font-size: 11px;
        font-weight: 600;
        
        &.positive {
          background: rgba(0, 200, 83, 0.2);
          color: #00c853;
        }
        
        &.negative {
          background: rgba(255, 77, 79, 0.2);
          color: #ff4d4f;
        }
      }
      
      .summary-unit {
        font-size: 12px;
        color: #6b8cae;
      }
    }
  }
  
  .report-actions {
    display: flex;
    gap: 12px;
    
    .action-btn {
      flex: 1;
      display: flex;
      align-items: center;
      justify-content: center;
      gap: 8px;
      padding: 12px;
      background: linear-gradient(135deg, #00c3ff, #0080ff);
      border-radius: 10px;
      font-size: 14px;
      font-weight: 600;
      color: #fff;
      cursor: pointer;
      transition: all 0.3s;
      
      &:hover {
        transform: translateY(-2px);
        box-shadow: 0 4px 15px rgba(0, 195, 255, 0.4);
      }
      
      &.secondary {
        background: rgba(0, 195, 255, 0.1);
        border: 1px solid rgba(0, 195, 255, 0.3);
        
        &:hover {
          background: rgba(0, 195, 255, 0.2);
        }
      }
      
      .btn-icon {
        font-size: 18px;
      }
    }
  }
}

.available-subsidies {
  padding: 0 16px 16px;
}

.subsidy-item {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 14px;
  background: rgba(10, 22, 40, 0.6);
  border-radius: 10px;
  margin-bottom: 10px;
}

.subsidy-info {
  flex: 1;
}

.subsidy-title {
  font-size: 15px;
  font-weight: 600;
  color: #fff;
}

.subsidy-desc {
  font-size: 13px;
  color: #a0dfff;
  margin-top: 4px;
}

.subsidy-deadline {
  font-size: 12px;
  color: #6b8cae;
  margin-top: 4px;
}

.apply-btn {
  padding: 10px 20px;
  background: linear-gradient(135deg, #00c853 0%, #00a844 100%);
  border-radius: 20px;
  font-size: 14px;
  font-weight: 600;
  color: #fff;
  cursor: pointer;
  transition: all 0.3s;
}

.apply-btn:hover {
  transform: scale(1.05);
}

.voice-modal {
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

.voice-content {
  width: 400px;
  padding: 40px;
  background: rgba(13, 33, 55, 0.95);
  border: 1px solid rgba(0, 195, 255, 0.3);
  border-radius: 20px;
  text-align: center;
}

.voice-animation {
  display: flex;
  justify-content: center;
  gap: 8px;
  margin-bottom: 24px;
}

.wave {
  width: 8px;
  height: 40px;
  background: linear-gradient(180deg, #00c3ff 0%, #0080ff 100%);
  border-radius: 4px;
  animation: wave 1s ease-in-out infinite;
}

.wave:nth-child(2) {
  animation-delay: 0.1s;
}

.wave:nth-child(3) {
  animation-delay: 0.2s;
}

@keyframes wave {
  0%, 100% {
    height: 20px;
  }
  50% {
    height: 60px;
  }
}

.voice-text {
  font-size: 24px;
  font-weight: 600;
  color: #fff;
  margin-bottom: 16px;
}

.voice-hint {
  font-size: 14px;
  color: #6b8cae;
  margin-bottom: 20px;
}

.voice-examples {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
  justify-content: center;
}

.example-item {
  padding: 8px 16px;
  background: rgba(0, 195, 255, 0.1);
  border-radius: 20px;
  font-size: 13px;
  color: #a0dfff;
}

.timer-modal {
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

.timer-content {
  width: 450px;
  padding: 24px;
  background: rgba(13, 33, 55, 0.95);
  border: 1px solid rgba(0, 195, 255, 0.3);
  border-radius: 16px;
}

.timer-header h3 {
  font-size: 20px;
  font-weight: 600;
  color: #fff;
  margin: 0 0 20px;
  text-align: center;
}

.timer-form {
  margin-bottom: 24px;
}

.form-row {
  margin-bottom: 16px;
}

.form-row label {
  display: block;
  font-size: 14px;
  color: #a0dfff;
  margin-bottom: 8px;
}

.form-row input,
.form-row select {
  width: 100%;
  padding: 12px;
  background: rgba(10, 22, 40, 0.8);
  border: 1px solid rgba(0, 195, 255, 0.3);
  border-radius: 8px;
  font-size: 16px;
  color: #fff;
  box-sizing: border-box;
}

.repeat-options {
  display: flex;
  gap: 8px;
}

.day-btn {
  width: 40px;
  height: 40px;
  display: flex;
  align-items: center;
  justify-content: center;
  background: rgba(0, 195, 255, 0.1);
  border: 1px solid rgba(0, 195, 255, 0.3);
  border-radius: 50%;
  font-size: 14px;
  color: #a0dfff;
  cursor: pointer;
  transition: all 0.3s;
}

.day-btn.active {
  background: rgba(0, 195, 255, 0.3);
  color: #fff;
}

.timer-actions {
  display: flex;
  gap: 12px;
}

.cancel-btn,
.confirm-btn {
  flex: 1;
  padding: 14px;
  border-radius: 10px;
  font-size: 16px;
  font-weight: 600;
  text-align: center;
  cursor: pointer;
  transition: all 0.3s;
}

.cancel-btn {
  background: rgba(255, 77, 79, 0.2);
  color: #ff4d4f;
}

.confirm-btn {
  background: linear-gradient(135deg, #00c3ff 0%, #0080ff 100%);
  color: #fff;
}

.disease-result-modal {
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

.disease-result-content {
  width: 500px;
  max-height: 80vh;
  overflow-y: auto;
  background: rgba(13, 33, 55, 0.95);
  border: 1px solid rgba(0, 195, 255, 0.3);
  border-radius: 16px;
}

.result-header {
  padding: 20px;
  border-bottom: 1px solid rgba(0, 195, 255, 0.1);
}

.result-header h3 {
  font-size: 20px;
  font-weight: 600;
  color: #fff;
  margin: 0;
}

.result-body {
  padding: 20px;
}

.disease-image-preview {
  width: 100%;
  height: 200px;
  border-radius: 10px;
  overflow: hidden;
  margin-bottom: 16px;
  background: #1a2a4a;
}

.disease-image-preview img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.disease-info {
  margin-bottom: 20px;
}

.disease-info .disease-name {
  font-size: 24px;
  font-weight: 700;
  color: #fff;
}

.confidence {
  font-size: 14px;
  color: #00c3ff;
  margin-top: 8px;
}

.severity {
  display: inline-block;
  padding: 6px 12px;
  border-radius: 20px;
  font-size: 14px;
  font-weight: 600;
  margin-top: 8px;
}

.severity.medium {
  background: rgba(255, 170, 0, 0.2);
  color: #ffaa00;
}

.treatment-plan,
.recommended-medicine {
  margin-top: 20px;
}

.treatment-plan h4,
.recommended-medicine h4 {
  font-size: 16px;
  font-weight: 600;
  color: #fff;
  margin-bottom: 12px;
}

.treatment-steps {
  display: flex;
  flex-direction: column;
  gap: 10px;
}

.step {
  display: flex;
  align-items: flex-start;
  gap: 10px;
  padding: 12px;
  background: rgba(10, 22, 40, 0.6);
  border-radius: 8px;
}

.step-num {
  width: 24px;
  height: 24px;
  display: flex;
  align-items: center;
  justify-content: center;
  background: linear-gradient(135deg, #00c3ff 0%, #0080ff 100%);
  border-radius: 50%;
  font-size: 12px;
  font-weight: 600;
  color: #fff;
  flex-shrink: 0;
}

.step-text {
  font-size: 14px;
  color: #a0dfff;
  line-height: 1.5;
}

.medicine-list {
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.medicine-item {
  display: flex;
  justify-content: space-between;
  padding: 12px;
  background: rgba(10, 22, 40, 0.6);
  border-radius: 8px;
}

.med-name {
  font-size: 14px;
  font-weight: 600;
  color: #fff;
}

.med-dosage {
  font-size: 14px;
  color: #00c3ff;
}

.result-actions {
  display: flex;
  gap: 12px;
  padding: 20px;
  border-top: 1px solid rgba(0, 195, 255, 0.1);
}

.action-btn {
  flex: 1;
  padding: 14px;
  background: rgba(0, 195, 255, 0.1);
  border: 1px solid rgba(0, 195, 255, 0.3);
  border-radius: 10px;
  font-size: 16px;
  font-weight: 600;
  color: #a0dfff;
  text-align: center;
  cursor: pointer;
  transition: all 0.3s;
}

.action-btn.primary {
  background: linear-gradient(135deg, #00c3ff 0%, #0080ff 100%);
  color: #fff;
  border: none;
}

.action-btn:hover {
  transform: scale(1.02);
}

@media (max-width: 1400px) {
  .main-content {
    grid-template-columns: 1fr;
  }
  
  .core-stats {
    grid-template-columns: repeat(2, 1fr);
  }
}

@media (max-width: 768px) {
  .core-stats {
    grid-template-columns: 1fr;
  }
  
  .device-grid {
    grid-template-columns: 1fr;
  }
  
  .voice-btn .voice-text {
    display: none;
  }
}
</style>
