<template>
  <div class="enforcement-page">
    <!-- 页面头部 -->
    <div class="page-header glass-card">
      <div class="header-title">
        <div class="title-icon">
          <el-icon size="24"><DocumentChecked /></el-icon>
        </div>
        <div class="title-content">
          <h2>闭环执法管理</h2>
          <span class="subtitle">空-水-岸协同 · 智能执法 · 全程闭环</span>
        </div>
      </div>
      <div class="header-actions">
        <el-button :icon="Download" @click="batchExport" class="action-btn">批量导出</el-button>
        <el-button type="primary" :icon="Plus" @click="createTask" class="action-btn primary">新建执法任务</el-button>
        <el-button :icon="Refresh" @click="refreshData" class="action-btn">刷新数据</el-button>
      </div>
    </div>

    <!-- KPI 指标卡区域 -->
    <div class="kpi-section">
      <div class="kpi-card glass-card" v-for="kpi in kpiData" :key="kpi.key" @click="drillDownKpi(kpi.key)">
        <div class="kpi-icon" :style="{ background: kpi.gradient }">
          <el-icon size="20"><component :is="kpi.icon"></component></el-icon>
        </div>
        <div class="kpi-content">
          <div class="kpi-value">{{ kpi.value }}</div>
          <div class="kpi-label">{{ kpi.label }}</div>
          <div class="kpi-trend" :class="kpi.trend > 0 ? 'up' : 'down'">
            <el-icon size="12"><ArrowUp v-if="kpi.trend > 0" /><ArrowDown v-else /></el-icon>
            <span>{{ Math.abs(kpi.trend) }}%</span>
            <span class="trend-text">较上月</span>
          </div>
        </div>
      </div>
    </div>

    <!-- 闭环执法流程 -->
    <div class="process-flow glass-card">
      <div class="flow-header">
        <span class="flow-title">执法流程闭环</span>
        <span class="flow-subtitle">实时监控各阶段流转状态</span>
      </div>
      <div class="flow-steps">
        <div
          v-for="(step, index) in flowSteps"
          :key="step.key"
          class="flow-step"
          :class="{ active: currentStep >= index + 1, completed: step.completed }"
          @click="viewFlowDetail(step)"
        >
          <div class="step-indicator">
            <div class="step-icon-wrapper" :style="{ background: step.gradient }">
              <el-icon size="20"><component :is="step.icon"></component></el-icon>
            </div>
            <div class="step-progress" v-if="step.progress > 0 && step.progress < 100">
              <el-progress :percentage="step.progress" :stroke-width="3" :show-text="false" :color="step.color" />
            </div>
          </div>
          <div class="step-info">
            <span class="step-name">{{ step.name }}</span>
            <span class="step-count" :style="{ color: step.color }">{{ step.count }}</span>
            <span class="step-desc">{{ step.description }}</span>
            <span class="step-time" v-if="step.time">{{ step.time }}</span>
          </div>
          <div class="step-arrow" v-if="index < flowSteps.length - 1">
            <el-icon size="16"><ArrowRight /></el-icon>
          </div>
        </div>
      </div>
    </div>

    <!-- 页面主体 -->
    <div class="page-body">
      <!-- 左侧：待处理任务 -->
      <div class="left-section">
        <div class="panel-card glass-card">
          <div class="card-header">
            <div class="header-left">
              <span class="title">待处理任务</span>
              <el-badge :value="pendingTasks.length" type="danger" class="task-badge"></el-badge>
            </div>
            <div class="header-controls">
              <el-select v-model="taskTypeFilter" size="small" placeholder="任务类型" class="filter-select">
                <el-option label="全部类型" value="all"></el-option>
                <el-option label="违规用药" value="violation"></el-option>
                <el-option label="偷排尾水" value="discharge"></el-option>
                <el-option label="水质异常" value="water"></el-option>
              </el-select>
            </div>
          </div>

          <!-- 批量操作栏 -->
          <div class="batch-actions-bar" v-if="selectedTasks.length > 0">
            <div class="selected-info">
              <el-checkbox v-model="selectAll" @change="toggleSelectAll"></el-checkbox>
              <span class="selected-count">已选择 {{ selectedTasks.length }} 个任务</span>
            </div>
            <div class="batch-buttons">
              <el-dropdown trigger="click" @command="handleBatchCommand">
                <el-button type="primary" size="small">
                  批量操作<el-icon class="el-icon--right"><arrow-down /></el-icon>
                </el-button>
                <template #dropdown>
                  <el-dropdown-menu>
                    <el-dropdown-item command="dispatch">
                      <el-icon><Position /></el-icon>批量派单
                    </el-dropdown-item>
                    <el-dropdown-item command="export">
                      <el-icon><Download /></el-icon>批量导出
                    </el-dropdown-item>
                    <el-dropdown-item command="close" divided>
                      <el-icon><CircleCheck /></el-icon>批量结案
                    </el-dropdown-item>
                  </el-dropdown-menu>
                </template>
              </el-dropdown>
              <el-button type="info" size="small" @click="clearSelection">取消</el-button>
            </div>
          </div>

          <div class="card-body">
            <div class="task-list">
              <div
                v-for="task in filteredTasks"
                :key="task.id"
                class="task-item"
                :class="{ selected: selectedTask?.id === task.id, 'priority-high': task.priority === 'high' }"
                @click="selectTask(task)"
              >
                <div class="task-checkbox">
                  <el-checkbox v-model="task.selected" @click.stop @change="updateSelection(task)"></el-checkbox>
                </div>
                <div class="task-priority-bar" :class="task.priority"></div>
                <div class="task-content">
                  <div class="task-header">
                    <div class="task-tags">
                      <span class="task-type-tag" :style="getTaskTypeStyle(task.type)">{{ task.type }}</span>
                      <span class="task-priority-tag" :class="task.priority">{{ getPriorityText(task.priority) }}</span>
                    </div>
                    <span class="task-time">{{ task.time }}</span>
                  </div>
                  <h4 class="task-title">{{ task.title }}</h4>
                  <p class="task-desc">{{ task.description }}</p>
                  <div class="task-meta">
                    <span class="meta-item"><el-icon><Location /></el-icon>{{ task.location }}</span>
                    <span class="meta-item"><el-icon><User /></el-icon>{{ task.subject }}</span>
                  </div>
                  <!-- 流程进度指示器 -->
                  <div class="task-progress-flow">
                    <div
                      v-for="(stage, idx) in taskStages"
                      :key="stage.key"
                      class="stage-item"
                      :class="{ completed: task.step > idx, current: task.step === idx + 1 }"
                    >
                      <div class="stage-dot"></div>
                      <span class="stage-name">{{ stage.name }}</span>
                    </div>
                  </div>
                </div>
                <div class="task-actions">
                  <el-dropdown trigger="hover" @command="handleTaskCommand($event, task)">
                    <el-button type="primary" size="small" class="action-main">
                      <el-icon><Position /></el-icon>派单
                    </el-button>
                    <template #dropdown>
                      <el-dropdown-menu>
                        <el-dropdown-item command="execute">
                          <el-icon><DocumentChecked /></el-icon>执行
                        </el-dropdown-item>
                        <el-dropdown-item command="upload">
                          <el-icon><Upload /></el-icon>上传证据
                        </el-dropdown-item>
                        <el-dropdown-item command="feedback">
                          <el-icon><ChatLineSquare /></el-icon>反馈结果
                        </el-dropdown-item>
                        <el-dropdown-item command="close" divided>
                          <el-icon><CircleCheck /></el-icon>结案
                        </el-dropdown-item>
                      </el-dropdown-menu>
                    </template>
                  </el-dropdown>
                </div>
              </div>
            </div>
          </div>
        </div>
      </div>

      <!-- 中间：执法详情 -->
      <div class="center-section">
        <div class="panel-card glass-card full-height">
          <div class="card-header">
            <span class="title">执法详情</span>
            <div class="header-actions" v-if="selectedTask">
              <el-button type="primary" size="small" @click="smartDispatch" :icon="MagicStick">智能派单</el-button>
            </div>
          </div>
          <div class="card-body" v-if="selectedTask">
            <div class="detail-tabs">
              <el-tabs v-model="activeDetailTab">
                <!-- 任务信息 -->
                <el-tab-pane label="任务信息" name="info">
                  <div class="tab-content">
                    <!-- 基本信息卡片 -->
                    <div class="info-card">
                      <div class="card-section-title">
                        <el-icon><Document /></el-icon>
                        <span>基本信息</span>
                      </div>
                      <div class="info-grid">
                        <div class="info-item">
                          <span class="info-label">任务编号</span>
                          <span class="info-value highlight">{{ selectedTask.id }}</span>
                        </div>
                        <div class="info-item">
                          <span class="info-label">任务类型</span>
                          <span class="info-value" :style="getTaskTypeStyle(selectedTask.type)">{{ selectedTask.type }}</span>
                        </div>
                        <div class="info-item">
                          <span class="info-label">发生地点</span>
                          <span class="info-value">{{ selectedTask.location }}</span>
                        </div>
                        <div class="info-item">
                          <span class="info-label">发现时间</span>
                          <span class="info-value">{{ selectedTask.time }}</span>
                        </div>
                        <div class="info-item full-width">
                          <span class="info-label">违规主体</span>
                          <span class="info-value">{{ selectedTask.subject }}</span>
                        </div>
                        <div class="info-item full-width">
                          <span class="info-label">问题描述</span>
                          <span class="info-value description">{{ selectedTask.description }}</span>
                        </div>
                      </div>
                    </div>

                    <!-- AI 智能分析卡片 -->
                    <div class="ai-analysis-card">
                      <div class="card-section-title ai-title">
                        <el-icon><Cpu /></el-icon>
                        <span>AI 智能分析</span>
                        <el-tag size="small" type="success" class="ai-status">分析完成</el-tag>
                      </div>
                      <div class="ai-content">
                        <div class="ai-metrics">
                          <div class="metric-item">
                            <span class="metric-label">违规概率</span>
                            <div class="metric-value">
                              <el-progress
                                :percentage="selectedTask.aiAnalysis.probability"
                                :stroke-width="10"
                                :color="getProbabilityColor(selectedTask.aiAnalysis.probability)"
                                class="probability-progress"
                              ></el-progress>
                              <span class="probability-text" :style="{ color: getProbabilityColor(selectedTask.aiAnalysis.probability) }">
                                {{ selectedTask.aiAnalysis.probability }}%
                              </span>
                            </div>
                          </div>
                          <div class="metric-item">
                            <span class="metric-label">风险等级</span>
                            <el-tag
                              :type="selectedTask.aiAnalysis.riskLevel === 'high' ? 'danger' : selectedTask.aiAnalysis.riskLevel === 'medium' ? 'warning' : 'success'"
                              size="large"
                              class="risk-tag"
                            >
                              {{ getRiskLevelText(selectedTask.aiAnalysis.riskLevel) }}
                            </el-tag>
                          </div>
                          <div class="metric-item">
                            <span class="metric-label">证据匹配度</span>
                            <div class="metric-value">
                              <el-progress
                                :percentage="Math.min(100, selectedTask.aiAnalysis.probability + 8)"
                                :stroke-width="10"
                                :color="['#409EFF', '#67C23A']"
                              ></el-progress>
                              <span class="match-text">{{ Math.min(100, selectedTask.aiAnalysis.probability + 8) }}%</span>
                            </div>
                          </div>
                        </div>
                        <div class="ai-suggestion">
                          <div class="suggestion-header">
                            <el-icon><Lightning /></el-icon>
                            <span>智能处置建议</span>
                          </div>
                          <div class="suggestion-content">{{ selectedTask.aiAnalysis.suggestion }}</div>
                        </div>
                        <div class="tech-basis">
                          <div class="basis-title">技术依据</div>
                          <div class="basis-list">
                            <div class="basis-item" v-for="(basis, index) in selectedTask.aiAnalysis.techBasis" :key="index">
                              <el-icon size="16"><component :is="basis.icon"></component></el-icon>
                              <span>{{ basis.text }}</span>
                            </div>
                          </div>
                        </div>
                      </div>
                    </div>
                  </div>
                </el-tab-pane>

                <!-- 证据链 -->
                <el-tab-pane label="证据链" name="evidence">
                  <div class="tab-content">
                    <div class="evidence-timeline">
                      <div
                        class="evidence-item"
                        v-for="(evidence, index) in selectedTask.evidences"
                        :key="index"
                        :class="evidence.type"
                      >
                        <div class="evidence-marker">
                          <div class="marker-icon" :class="evidence.type">
                            <el-icon size="18"><component :is="getEvidenceIcon(evidence.type)"></component></el-icon>
                          </div>
                          <div class="marker-line" v-if="index < selectedTask.evidences.length - 1"></div>
                        </div>
                        <div class="evidence-content">
                          <div class="evidence-header">
                            <span class="evidence-name">{{ evidence.name }}</span>
                            <span class="evidence-time">{{ evidence.time }}</span>
                          </div>
                          <div class="evidence-source">
                            <el-icon><Monitor /></el-icon>
                            <span>{{ evidence.source }}</span>
                          </div>
                          <div class="evidence-desc">{{ evidence.description }}</div>
                          <div class="evidence-actions">
                            <el-button type="primary" size="small" @click="viewEvidence(evidence)">查看</el-button>
                            <el-button type="success" size="small" @click="downloadEvidence(evidence)">下载</el-button>
                          </div>
                        </div>
                      </div>
                    </div>
                    <div class="upload-evidence">
                      <el-button type="primary" :icon="Upload" @click="uploadNewEvidence">上传新证据</el-button>
                    </div>
                  </div>
                </el-tab-pane>

                <!-- 处置方案 -->
                <el-tab-pane label="处置方案" name="plan">
                  <div class="tab-content">
                    <div class="disposal-form">
                      <div class="form-section">
                        <div class="section-title">
                          <el-icon><User /></el-icon>
                          <span>执法人员</span>
                        </div>
                        <el-select v-model="selectedTask.assignee" placeholder="选择执法人员" class="full-width">
                          <el-option
                            v-for="staff in staffList"
                            :key="staff.id"
                            :label="staff.name"
                            :value="staff.id"
                          >
                            <div class="staff-option">
                              <el-avatar :size="28">{{ staff.name.charAt(0) }}</el-avatar>
                              <span class="staff-name">{{ staff.name }}</span>
                              <span class="staff-role">{{ staff.role }}</span>
                              <el-tag :type="staff.status === 'online' ? 'success' : 'warning'" size="small">
                                {{ staff.status === 'online' ? '在线' : '忙碌' }}
                              </el-tag>
                              <span class="staff-load">{{ staff.taskCount }}个任务</span>
                            </div>
                          </el-option>
                        </el-select>
                      </div>

                      <div class="form-section">
                        <div class="section-title">
                          <el-icon><List /></el-icon>
                          <span>处置措施</span>
                        </div>
                        <el-checkbox-group v-model="selectedTask.measures" class="measure-group">
                          <el-checkbox label="现场核查">现场核查</el-checkbox>
                          <el-checkbox label="采样检测">采样检测</el-checkbox>
                          <el-checkbox label="证据固定">证据固定</el-checkbox>
                          <el-checkbox label="立案调查">立案调查</el-checkbox>
                          <el-checkbox label="行政处罚">行政处罚</el-checkbox>
                        </el-checkbox-group>
                      </div>

                      <div class="form-row">
                        <div class="form-section half">
                          <div class="section-title">
                            <el-icon><Timer /></el-icon>
                            <span>要求时限</span>
                          </div>
                          <el-date-picker
                            v-model="selectedTask.deadline"
                            type="datetime"
                            placeholder="选择截止时间"
                            class="full-width"
                          ></el-date-picker>
                        </div>
                        <div class="form-section half">
                          <div class="section-title">
                            <el-icon><Flag /></el-icon>
                            <span>优先级</span>
                          </div>
                          <el-select v-model="selectedTask.priority" class="full-width">
                            <el-option label="高优先级" value="high"></el-option>
                            <el-option label="中优先级" value="medium"></el-option>
                            <el-option label="低优先级" value="low"></el-option>
                          </el-select>
                        </div>
                      </div>

                      <div class="form-section">
                        <div class="section-title">
                          <el-icon><EditPen /></el-icon>
                          <span>处置说明</span>
                        </div>
                        <el-input
                          v-model="selectedTask.remark"
                          type="textarea"
                          :rows="4"
                          placeholder="请输入处置说明..."
                          class="full-width"
                        ></el-input>
                      </div>
                    </div>
                  </div>
                </el-tab-pane>

                <!-- 执行进度 -->
                <el-tab-pane label="执行进度" name="progress">
                  <div class="tab-content">
                    <div class="progress-timeline">
                      <div
                        class="timeline-item"
                        v-for="(record, index) in selectedTask.timeline"
                        :key="index"
                        :class="record.type"
                      >
                        <div class="timeline-marker">
                          <div class="marker-dot" :class="record.type"></div>
                          <div class="marker-line" v-if="index < selectedTask.timeline.length - 1"></div>
                        </div>
                        <div class="timeline-content">
                          <div class="timeline-header">
                            <span class="timeline-action">{{ record.action }}</span>
                            <span class="timeline-time">{{ record.time }}</span>
                          </div>
                          <div class="timeline-desc" v-if="record.description">{{ record.description }}</div>
                          <div class="timeline-operator" v-if="record.operator">
                            <el-icon><User /></el-icon>
                            <span>操作人：{{ record.operator }}</span>
                          </div>
                        </div>
                      </div>
                    </div>
                    <div class="progress-actions">
                      <el-button type="primary" @click="addProgressRecord" :icon="Plus">添加进度记录</el-button>
                    </div>
                  </div>
                </el-tab-pane>
              </el-tabs>
            </div>
            <div class="detail-footer" v-if="selectedTask">
              <el-button type="primary" size="large" @click="submitPlan" :icon="DocumentChecked">提交处置方案</el-button>
              <el-button type="success" size="large" @click="completeTask" :icon="CircleCheck">完成任务</el-button>
            </div>
          </div>
          <div class="card-body empty-state" v-else>
            <div class="empty-content">
              <el-icon size="64" class="empty-icon"><Document /></el-icon>
              <h3>请选择待处理任务</h3>
              <p>点击左侧任务列表查看详情</p>
            </div>
          </div>
        </div>
      </div>

      <!-- 右侧：数据统计 -->
      <div class="right-section">
        <!-- 执法统计 -->
        <div class="panel-card glass-card">
          <div class="card-header">
            <span class="title">执法统计</span>
            <div class="header-filters">
              <el-select v-model="statsPeriod" size="small" class="period-select">
                <el-option label="本周" value="week"></el-option>
                <el-option label="本月" value="month"></el-option>
                <el-option label="本季" value="quarter"></el-option>
                <el-option label="本年" value="year"></el-option>
              </el-select>
            </div>
          </div>
          <div class="card-body">
            <div ref="statsChartRef" class="chart-container"></div>
            <div class="stats-legend">
              <div class="legend-item" v-for="item in statsSummary" :key="item.type">
                <div class="legend-color" :style="{ background: item.color }"></div>
                <div class="legend-info">
                  <span class="legend-name">{{ item.type }}</span>
                  <span class="legend-value">{{ item.count }}起</span>
                </div>
                <div class="legend-time">平均{{ item.avgTime }}小时</div>
              </div>
            </div>
          </div>
        </div>

        <!-- 执法效率趋势 -->
        <div class="panel-card glass-card">
          <div class="card-header">
            <span class="title">执法效率趋势</span>
            <el-select v-model="efficiencyPeriod" size="small" class="period-select">
              <el-option label="近30天" value="30"></el-option>
              <el-option label="近90天" value="90"></el-option>
            </el-select>
          </div>
          <div class="card-body">
            <div ref="efficiencyChartRef" class="chart-container"></div>
          </div>
        </div>

        <!-- 执法人员 -->
        <div class="panel-card glass-card">
          <div class="card-header">
            <span class="title">执法人员</span>
            <el-button type="primary" size="small" @click="smartDispatch" :icon="MagicStick">智能派单</el-button>
          </div>
          <div class="card-body">
            <div class="staff-list">
              <div class="staff-item" v-for="staff in staffList" :key="staff.id" @click="selectStaff(staff)">
                <div class="staff-avatar-wrapper">
                  <el-avatar :size="40" :class="staff.status">{{ staff.name.charAt(0) }}</el-avatar>
                  <div class="status-indicator" :class="staff.status"></div>
                </div>
                <div class="staff-info">
                  <div class="staff-header">
                    <span class="staff-name">{{ staff.name }}</span>
                    <span class="staff-role">{{ staff.role }}</span>
                  </div>
                  <div class="staff-stats">
                    <span class="stat-item">
                      <el-icon><DocumentChecked /></el-icon>
                      {{ staff.completedTasks }}完成
                    </span>
                    <span class="stat-item">
                      <el-icon><Timer /></el-icon>
                      {{ staff.avgTime }}小时
                    </span>
                  </div>
                </div>
                <div class="staff-load">
                  <el-progress
                    :percentage="(staff.taskCount / staff.maxTasks) * 100"
                    :stroke-width="6"
                    :show-text="false"
                    :color="getLoadColor(staff.taskCount / staff.maxTasks)"
                  ></el-progress>
                  <span class="load-text">{{ staff.taskCount }}/{{ staff.maxTasks }}</span>
                </div>
              </div>
            </div>
          </div>
        </div>

        <!-- 近期结案 -->
        <div class="panel-card glass-card">
          <div class="card-header">
            <span class="title">近期结案</span>
            <el-badge :value="closedCases.length" type="success" class="case-badge"></el-badge>
          </div>
          <div class="card-body">
            <div class="closed-list">
              <div class="closed-item" v-for="item in closedCases.slice(0, 5)" :key="item.id">
                <div class="closed-icon">
                  <el-icon size="20" color="#67C23A"><CircleCheckFilled /></el-icon>
                </div>
                <div class="closed-info">
                  <span class="closed-title">{{ item.title }}</span>
                  <div class="closed-meta">
                    <span class="closed-time">{{ item.closeTime }}</span>
                    <span class="closed-duration">
                      <el-icon><Timer /></el-icon>
                      {{ item.duration }}
                    </span>
                  </div>
                </div>
              </div>
            </div>
          </div>
        </div>
      </div>
    </div>

    <!-- 上传证据对话框 -->
    <el-dialog v-model="uploadDialogVisible" title="上传证据" width="600px" class="upload-dialog">
      <el-upload
        drag
        action="#"
        :auto-upload="false"
        :on-change="handleFileChange"
        multiple
        class="evidence-uploader"
      >
        <el-icon class="upload-icon" size="48"><Upload /></el-icon>
        <div class="upload-text">拖拽文件到此处或点击上传</div>
        <template #tip>
          <div class="upload-tip">支持 jpg、png、mp4、pdf 格式文件，单个文件不超过 50MB</div>
        </template>
      </el-upload>
    </el-dialog>

    <!-- KPI指标详情对话框 -->
    <el-dialog v-model="kpiDetailDialogVisible" :title="currentKpiDetail?.title || '指标详情'" width="700px" class="kpi-detail-dialog">
      <div v-if="currentKpiDetail" class="kpi-detail-content">
        <div class="detail-header">
          <div class="header-value" :style="{ color: currentKpiDetail.color }">{{ currentKpiDetail.value }}</div>
          <div class="header-trend" :class="currentKpiDetail.trend > 0 ? 'up' : 'down'">
            <el-icon size="16"><ArrowUp v-if="currentKpiDetail.trend > 0" /><ArrowDown v-else /></el-icon>
            <span>{{ Math.abs(currentKpiDetail.trend) }}%</span>
            <span class="trend-text">较上月</span>
          </div>
        </div>
        <div ref="kpiDetailChartRef" class="detail-chart"></div>
        <div class="detail-stats">
          <div class="stat-row" v-for="stat in currentKpiDetail.stats" :key="stat.label">
            <span class="stat-label">{{ stat.label }}</span>
            <span class="stat-value" :style="{ color: stat.color || '#fff' }">{{ stat.value }}</span>
            <el-progress v-if="stat.progress" :percentage="stat.progress" :stroke-width="8" :color="stat.color" class="stat-progress"></el-progress>
          </div>
        </div>
        <div class="detail-analysis">
          <h4><el-icon><DataAnalysis /></el-icon>数据分析</h4>
          <p>{{ currentKpiDetail.analysis }}</p>
        </div>
      </div>
    </el-dialog>

    <!-- 流程步骤详情对话框 -->
    <el-dialog v-model="flowDetailDialogVisible" :title="currentFlowDetail?.name + '详情' || '流程详情'" width="650px" class="flow-detail-dialog">
      <div v-if="currentFlowDetail" class="flow-detail-content">
        <div class="flow-status-header" :style="{ background: currentFlowDetail.gradient }">
          <el-icon size="32"><component :is="currentFlowDetail.icon"></component></el-icon>
          <div class="status-info">
            <span class="status-name">{{ currentFlowDetail.name }}</span>
            <span class="status-count">{{ currentFlowDetail.count }}</span>
          </div>
          <el-tag :type="currentFlowDetail.completed ? 'success' : currentFlowDetail.progress > 0 ? 'warning' : 'info'" size="large">
            {{ currentFlowDetail.completed ? '已完成' : currentFlowDetail.progress > 0 ? '进行中' : '待开始' }}
          </el-tag>
        </div>
        <div class="flow-records">
          <h4>处理记录</h4>
          <el-timeline>
            <el-timeline-item
              v-for="(record, index) in currentFlowDetail.records"
              :key="index"
              :type="record.type"
              :timestamp="record.time"
            >
              <div class="record-content">
                <span class="record-title">{{ record.title }}</span>
                <span class="record-desc">{{ record.description }}</span>
                <span class="record-operator" v-if="record.operator">
                  <el-icon><User /></el-icon>{{ record.operator }}
                </span>
              </div>
            </el-timeline-item>
          </el-timeline>
        </div>
        <div class="flow-metrics" v-if="currentFlowDetail.metrics">
          <h4>关键指标</h4>
          <div class="metrics-grid">
            <div class="metric-item" v-for="metric in currentFlowDetail.metrics" :key="metric.label">
              <span class="metric-label">{{ metric.label }}</span>
              <span class="metric-value" :style="{ color: metric.color }">{{ metric.value }}</span>
            </div>
          </div>
        </div>
      </div>
    </el-dialog>

    <!-- 新建执法任务对话框 -->
    <el-dialog v-model="createTaskDialogVisible" title="新建执法任务" width="600px" class="create-task-dialog">
      <el-form :model="newTaskForm" label-width="100px" class="task-form">
        <el-form-item label="任务类型">
          <el-select v-model="newTaskForm.type" class="full-width">
            <el-option label="违规用药" value="违规用药"></el-option>
            <el-option label="偷排尾水" value="偷排尾水"></el-option>
            <el-option label="水质异常" value="水质异常"></el-option>
          </el-select>
        </el-form-item>
        <el-form-item label="优先级">
          <el-radio-group v-model="newTaskForm.priority">
            <el-radio-button label="high">高</el-radio-button>
            <el-radio-button label="medium">中</el-radio-button>
            <el-radio-button label="low">低</el-radio-button>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="任务标题">
          <el-input v-model="newTaskForm.title" placeholder="请输入任务标题"></el-input>
        </el-form-item>
        <el-form-item label="问题描述">
          <el-input v-model="newTaskForm.description" type="textarea" :rows="3" placeholder="请输入问题描述"></el-input>
        </el-form-item>
        <el-form-item label="发生地点">
          <el-input v-model="newTaskForm.location" placeholder="请输入发生地点"></el-input>
        </el-form-item>
        <el-form-item label="违规主体">
          <el-input v-model="newTaskForm.subject" placeholder="请输入违规主体"></el-input>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="createTaskDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="submitNewTask">创建任务</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, computed, onMounted, onUnmounted, watch } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import * as echarts from 'echarts'
import {
  Plus, Download, Search, Bell, Cpu, DocumentChecked,
  CircleCheck, ArrowRight, Location, Picture, VideoCamera,
  Document, Position, Monitor, ChatLineSquare, CircleCheckFilled,
  Upload, MagicStick, DataAnalysis, Lightning, ArrowDown, ArrowUp,
  User, List, Timer, Flag, EditPen, Warning, Collection
} from '@element-plus/icons-vue'

// ==================== 状态管理 ====================
const currentStep = ref(3)
const selectedTask = ref(null)
const selectedTasks = ref([])
const selectAll = ref(false)
const taskTypeFilter = ref('all')
const activeDetailTab = ref('info')
const statsPeriod = ref('month')
const efficiencyPeriod = ref('30')
const uploadDialogVisible = ref(false)
const kpiDetailDialogVisible = ref(false)
const flowDetailDialogVisible = ref(false)
const createTaskDialogVisible = ref(false)
const currentKpiDetail = ref(null)
const currentFlowDetail = ref(null)

// ==================== 新建任务表单 ====================
const newTaskForm = ref({
  type: '违规用药',
  priority: 'medium',
  title: '',
  description: '',
  location: '',
  subject: ''
})

// ==================== KPI 数据 ====================
const kpiData = ref([
  {
    key: 'total',
    label: '本月执法总数',
    value: 35,
    trend: 12,
    icon: 'DocumentChecked',
    gradient: 'linear-gradient(135deg, #409EFF 0%, #337ecc 100%)',
    color: '#409EFF'
  },
  {
    key: 'closeRate',
    label: '结案率',
    value: '94.3%',
    trend: 5.2,
    icon: 'CircleCheck',
    gradient: 'linear-gradient(135deg, #67C23A 0%, #5daf34 100%)',
    color: '#67C23A'
  },
  {
    key: 'avgTime',
    label: '平均处置时长',
    value: '2.5h',
    trend: -8.5,
    icon: 'Timer',
    gradient: 'linear-gradient(135deg, #E6A23C 0%, #d4a020 100%)',
    color: '#E6A23C'
  },
  {
    key: 'repeatRate',
    label: '重复违规率',
    value: '3.2%',
    trend: -15,
    icon: 'Warning',
    gradient: 'linear-gradient(135deg, #F56C6C 0%, #e04e4e 100%)',
    color: '#F56C6C'
  }
])

// ==================== 流程步骤数据 ====================
const flowSteps = ref([
  {
    key: 'discovery',
    name: '发现异常',
    icon: 'Search',
    count: '3起违规',
    description: '2起高风险',
    time: '08:30',
    progress: 100,
    completed: true,
    color: '#67C23A',
    gradient: 'linear-gradient(135deg, #67C23A 0%, #5daf34 100%)'
  },
  {
    key: 'warning',
    name: '预警推送',
    icon: 'Bell',
    count: '3人已推送',
    description: '短信+系统通知',
    time: '09:00',
    progress: 100,
    completed: true,
    color: '#409EFF',
    gradient: 'linear-gradient(135deg, #409EFF 0%, #337ecc 100%)'
  },
  {
    key: 'analysis',
    name: 'AI分析',
    icon: 'Cpu',
    count: '分析中',
    description: '预计5分钟完成',
    time: '09:30',
    progress: 75,
    completed: false,
    color: '#E6A23C',
    gradient: 'linear-gradient(135deg, #E6A23C 0%, #d4a020 100%)'
  },
  {
    key: 'enforcement',
    name: '执法处置',
    icon: 'DocumentChecked',
    count: '2待派单',
    description: '1执行中',
    time: '10:00',
    progress: 30,
    completed: false,
    color: '#F56C6C',
    gradient: 'linear-gradient(135deg, #F56C6C 0%, #e04e4e 100%)'
  },
  {
    key: 'feedback',
    name: '结果反馈',
    icon: 'CircleCheck',
    count: '待反馈',
    description: '等待处置完成',
    time: '--',
    progress: 0,
    completed: false,
    color: '#909399',
    gradient: 'linear-gradient(135deg, #909399 0%, #7a7a7a 100%)'
  }
])

// ==================== 任务阶段 ====================
const taskStages = [
  { key: 'dispatch', name: '派单' },
  { key: 'execute', name: '执行' },
  { key: 'feedback', name: '反馈' },
  { key: 'close', name: '结案' }
]

// ==================== 任务数据 ====================
const pendingTasks = ref([
  {
    id: 'EF20250715001',
    type: '违规用药',
    priority: 'high',
    title: '疑似使用禁用药物',
    description: '监测到养殖户投放不明液体，疑似禁用药物孔雀石绿',
    location: '太二酸菜鱼基地1-3号塘',
    time: '2025-07-15 08:30',
    subject: '张某某养殖户',
    step: 1,
    selected: false,
    assignee: null,
    deadline: '',
    measures: [],
    remark: '',
    aiAnalysis: {
      probability: 92,
      riskLevel: 'high',
      suggestion: '建议立即派员现场核查，采集水样进行药物残留检测。同时调取视频监控核实投放行为，如确认违规需启动立案调查程序。',
      techBasis: [
        { icon: 'VideoCamera', text: '视频监控画面分析：检测到异常投放行为' },
        { icon: 'DataAnalysis', text: '水质传感器数据：检测到孔雀石绿浓度异常' },
        { icon: 'Location', text: '卫星遥感影像：标记了精确投放位置' }
      ]
    },
    evidences: [
      { type: 'video', name: '投放过程录像', time: '08:30-08:35', source: '岸基摄像头-01', description: '记录了完整的药物投放过程，时长约5分钟' },
      { type: 'image', name: '投放行为截图', time: '08:32:15', source: '岸基摄像头-01', description: '捕捉到关键投放瞬间，显示操作人员正在倾倒液体' },
      { type: 'satellite', name: '卫星影像', time: '08:30:00', source: '卫星遥感', description: '显示养殖区域全貌，标记了投放位置坐标' },
      { type: 'sensor', name: '水质传感器数据', time: '08:45', source: '水质传感器-15', description: '检测到水中孔雀石绿浓度异常，超过标准值10倍' }
    ],
    timeline: [
      { time: '08:30', action: '任务创建', type: 'primary', description: '系统自动生成执法任务', operator: '系统' },
      { time: '08:35', action: 'AI分析启动', type: 'warning', description: '开始分析证据链', operator: 'AI系统' }
    ]
  },
  {
    id: 'EF20250714002',
    type: '偷排尾水',
    priority: 'high',
    title: '尾水偷排行为',
    description: '夜间违规排放未经处理的养殖尾水至周边河道',
    location: '恒兴南沙基地-尾水排放口',
    time: '2025-07-14 23:45',
    subject: '恒兴养殖基地',
    step: 2,
    selected: false,
    assignee: 2,
    deadline: '',
    measures: ['现场核查', '采样检测'],
    remark: '',
    aiAnalysis: {
      probability: 88,
      riskLevel: 'high',
      suggestion: '建议立即采集排放口水样进行检测，同时核查尾水处理设施运行记录。如确认偷排，需依法进行处罚并责令整改。',
      techBasis: [
        { icon: 'VideoCamera', text: '红外摄像头监控：记录了夜间偷排行为' },
        { icon: 'DataAnalysis', text: '水质传感器数据：检测到污染物浓度超标' },
        { icon: 'Monitor', text: '无人机航拍：获取了排放口全景证据' }
      ]
    },
    evidences: [
      { type: 'video', name: '排放过程录像', time: '23:30-00:15', source: '红外摄像头-05', description: '夜间红外拍摄，记录了尾水偷排的完整过程' },
      { type: 'document', name: '水质检测报告', time: '00:30', source: '水质传感器-23', description: '检测显示COD、氨氮等指标严重超标' },
      { type: 'drone', name: '无人机航拍', time: '00:45', source: '巡查无人机-02', description: '从空中拍摄的排放口全景，显示管道连接情况' }
    ],
    timeline: [
      { time: '23:45', action: '任务创建', type: 'primary', description: '系统自动生成执法任务', operator: '系统' },
      { time: '00:00', action: '现场核查', type: 'warning', description: '执法人员到达现场进行核查', operator: '张明' },
      { time: '00:30', action: '智能派单', type: 'success', description: '系统派单给李华', operator: '系统' }
    ]
  },
  {
    id: 'EF20250715003',
    type: '水质异常',
    priority: 'medium',
    title: '溶解氧严重不足',
    description: '塘口溶解氧降至危险水平，可能导致鱼群大面积死亡',
    location: '广州示范点2-3号塘',
    time: '2025-07-15 10:23',
    subject: '李某某养殖户',
    step: 1,
    selected: false,
    assignee: null,
    deadline: '',
    measures: [],
    remark: '',
    aiAnalysis: {
      probability: 78,
      riskLevel: 'medium',
      suggestion: '建议立即通知养殖户开启增氧设备，远程控制增氧机运行。同时派遣技术人员现场指导，避免造成经济损失。',
      techBasis: [
        { icon: 'DataAnalysis', text: '水质传感器数据：溶解氧浓度持续下降' },
        { icon: 'Monitor', text: '智能预警系统：触发了低氧预警' },
        { icon: 'Location', text: '精准定位：标记了异常塘口位置' }
      ]
    },
    evidences: [
      { type: 'document', name: '水质监测数据', time: '10:23', source: '水质传感器-45', description: '溶解氧浓度降至3.2mg/L，低于安全阈值' }
    ],
    timeline: [
      { time: '10:23', action: '任务创建', type: 'primary', description: '系统自动生成执法任务', operator: '系统' }
    ]
  }
])

// ==================== 执法人员数据 ====================
const staffList = ref([
  { id: 1, name: '张明', role: '执法队长', status: 'online', taskCount: 3, maxTasks: 5, completedTasks: 28, avgTime: 2.1 },
  { id: 2, name: '李华', role: '执法队员', status: 'online', taskCount: 2, maxTasks: 4, completedTasks: 22, avgTime: 2.8 },
  { id: 3, name: '王强', role: '执法队员', status: 'busy', taskCount: 4, maxTasks: 4, completedTasks: 19, avgTime: 3.2 },
  { id: 4, name: '赵伟', role: '技术支持', status: 'online', taskCount: 1, maxTasks: 3, completedTasks: 15, avgTime: 1.9 }
])

// ==================== 结案数据 ====================
const closedCases = ref([
  { id: 1, title: '超范围养殖案', closeTime: '2025-07-15 11:00', duration: '2.5小时' },
  { id: 2, title: '水质污染案', closeTime: '2025-07-14 16:30', duration: '4小时' },
  { id: 3, title: '违规用药案', closeTime: '2025-07-14 10:00', duration: '1.5小时' },
  { id: 4, title: '偷排尾水案', closeTime: '2025-07-13 14:00', duration: '3小时' },
  { id: 5, title: '非法捕捞案', closeTime: '2025-07-12 09:30', duration: '2小时' }
])

// ==================== 统计摘要 ====================
const statsSummary = ref([
  { type: '违规用药', count: 12, avgTime: 2.3, color: '#F56C6C' },
  { type: '偷排尾水', count: 8, avgTime: 3.5, color: '#E6A23C' },
  { type: '水质异常', count: 15, avgTime: 1.8, color: '#409EFF' }
])

// ==================== 图表引用 ====================
const statsChartRef = ref(null)
const efficiencyChartRef = ref(null)
const kpiDetailChartRef = ref(null)
let statsChart = null
let efficiencyChart = null
let kpiDetailChart = null

// ==================== 计算属性 ====================
const filteredTasks = computed(() => {
  let result = pendingTasks.value
  if (taskTypeFilter.value !== 'all') {
    const typeMap = { violation: '违规用药', discharge: '偷排尾水', water: '水质异常' }
    result = result.filter(t => t.type === typeMap[taskTypeFilter.value])
  }
  return result
})

// ==================== 方法函数 ====================
const getTaskTypeStyle = (type) => {
  const styles = {
    '违规用药': { background: 'rgba(245, 108, 108, 0.15)', color: '#F56C6C', border: '1px solid rgba(245, 108, 108, 0.3)' },
    '偷排尾水': { background: 'rgba(230, 162, 60, 0.15)', color: '#E6A23C', border: '1px solid rgba(230, 162, 60, 0.3)' },
    '水质异常': { background: 'rgba(64, 158, 255, 0.15)', color: '#409EFF', border: '1px solid rgba(64, 158, 255, 0.3)' }
  }
  return styles[type] || { background: 'rgba(144, 147, 153, 0.15)', color: '#909399', border: '1px solid rgba(144, 147, 153, 0.3)' }
}

const getPriorityText = (priority) => {
  const texts = { high: '高', medium: '中', low: '低' }
  return texts[priority] || '中'
}

const getRiskLevelText = (level) => {
  const texts = { high: '高风险', medium: '中风险', low: '低风险' }
  return texts[level] || '未知'
}

const getProbabilityColor = (probability) => {
  if (probability > 80) return '#F56C6C'
  if (probability > 60) return '#E6A23C'
  return '#67C23A'
}

const getEvidenceIcon = (type) => {
  const icons = { image: 'Picture', video: 'VideoCamera', satellite: 'Location', sensor: 'DataAnalysis', drone: 'Monitor', document: 'Document' }
  return icons[type] || 'Document'
}

const getLoadColor = (ratio) => {
  if (ratio > 0.8) return '#F56C6C'
  if (ratio > 0.5) return '#E6A23C'
  return '#67C23A'
}

// ==================== 选择任务 ====================
const selectTask = (task) => {
  selectedTask.value = task
  currentStep.value = task.step
}

const updateSelection = (task) => {
  if (task.selected) {
    if (!selectedTasks.value.find(t => t.id === task.id)) {
      selectedTasks.value.push(task)
    }
  } else {
    selectedTasks.value = selectedTasks.value.filter(t => t.id !== task.id)
  }
  selectAll.value = selectedTasks.value.length === filteredTasks.value.length && filteredTasks.value.length > 0
}

const toggleSelectAll = () => {
  filteredTasks.value.forEach(task => {
    task.selected = selectAll.value
  })
  selectedTasks.value = selectAll.value ? [...filteredTasks.value] : []
}

const clearSelection = () => {
  pendingTasks.value.forEach(task => {
    task.selected = false
  })
  selectedTasks.value = []
  selectAll.value = false
}

// ==================== 批量操作 ====================
const handleBatchCommand = (command) => {
  if (selectedTasks.value.length === 0) {
    ElMessage.warning('请先选择任务')
    return
  }
  switch (command) {
    case 'dispatch':
      batchDispatch()
      break
    case 'export':
      batchExport()
      break
    case 'close':
      batchClose()
      break
  }
}

const batchDispatch = () => {
  ElMessageBox.confirm(`确定要批量派发 ${selectedTasks.value.length} 个任务吗？`, '批量派单', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'primary'
  }).then(() => {
    selectedTasks.value.forEach((task, index) => {
      const staffIndex = index % staffList.value.length
      const assignedStaff = staffList.value[staffIndex]
      task.assignee = assignedStaff.id
      task.step = 2
      task.timeline.push({
        time: new Date().toLocaleTimeString('zh-CN'),
        action: '批量派单',
        type: 'success',
        description: `系统批量派单给${assignedStaff.name}`,
        operator: '系统'
      })
    })
    ElMessage.success(`成功批量派发 ${selectedTasks.value.length} 个任务`)
    clearSelection()
  })
}

const batchClose = () => {
  ElMessageBox.confirm(`确定要批量结案 ${selectedTasks.value.length} 个任务吗？`, '批量结案', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'success'
  }).then(() => {
    selectedTasks.value.forEach(task => {
      const index = pendingTasks.value.findIndex(t => t.id === task.id)
      if (index > -1) {
        pendingTasks.value.splice(index, 1)
        closedCases.value.unshift({
          id: task.id,
          title: task.title,
          closeTime: new Date().toLocaleString('zh-CN'),
          duration: '2小时'
        })
      }
    })
    ElMessage.success(`成功批量结案 ${selectedTasks.value.length} 个任务`)
    clearSelection()
    if (selectedTask.value && !pendingTasks.value.find(t => t.id === selectedTask.value.id)) {
      selectedTask.value = null
    }
  })
}

// ==================== 单个任务操作 ====================
const handleTaskCommand = (command, task) => {
  selectTask(task)
  switch (command) {
    case 'execute':
      executeTask(task)
      break
    case 'upload':
      uploadEvidence(task)
      break
    case 'feedback':
      feedbackResult(task)
      break
    case 'close':
      closeTask(task)
      break
  }
}

const executeTask = (task) => {
  task.step = 2
  task.timeline.push({
    time: new Date().toLocaleTimeString('zh-CN'),
    action: '开始执行',
    type: 'warning',
    description: '执法人员开始执行任务',
    operator: '执法人员'
  })
  ElMessage.success('任务已开始执行')
}

const uploadEvidence = (task) => {
  uploadDialogVisible.value = true
}

const feedbackResult = (task) => {
  task.step = 3
  task.timeline.push({
    time: new Date().toLocaleTimeString('zh-CN'),
    action: '结果反馈',
    type: 'success',
    description: '执法人员提交处置结果',
    operator: '执法人员'
  })
  ElMessage.success('结果已反馈')
}

const closeTask = (task) => {
  ElMessageBox.confirm('确定要结案此任务吗？', '确认结案', {
    type: 'success'
  }).then(() => {
    const index = pendingTasks.value.findIndex(t => t.id === task.id)
    if (index > -1) {
      pendingTasks.value.splice(index, 1)
      closedCases.value.unshift({
        id: task.id,
        title: task.title,
        closeTime: new Date().toLocaleString('zh-CN'),
        duration: '2小时'
      })
    }
    if (selectedTask.value?.id === task.id) {
      selectedTask.value = null
    }
    ElMessage.success('任务已结案')
  })
}

// ==================== 其他操作 ====================
const createTask = () => {
  newTaskForm.value = {
    type: '违规用药',
    priority: 'medium',
    title: '',
    description: '',
    location: '',
    subject: ''
  }
  createTaskDialogVisible.value = true
}

const submitNewTask = () => {
  if (!newTaskForm.value.title || !newTaskForm.value.description) {
    ElMessage.warning('请填写完整的任务信息')
    return
  }

  const taskId = 'EF' + new Date().toISOString().slice(0, 10).replace(/-/g, '') + String(pendingTasks.value.length + 1).padStart(3, '0')

  const newTask = {
    id: taskId,
    type: newTaskForm.value.type,
    priority: newTaskForm.value.priority,
    title: newTaskForm.value.title,
    description: newTaskForm.value.description,
    location: newTaskForm.value.location || '未指定地点',
    time: new Date().toLocaleString('zh-CN'),
    subject: newTaskForm.value.subject || '未知主体',
    step: 1,
    selected: false,
    assignee: null,
    deadline: '',
    measures: [],
    remark: '',
    aiAnalysis: {
      probability: Math.floor(70 + Math.random() * 25),
      riskLevel: newTaskForm.value.priority === 'high' ? 'high' : newTaskForm.value.priority === 'medium' ? 'medium' : 'low',
      suggestion: '建议立即派员现场核查，采集相关证据。根据现场情况决定后续处置措施。',
      techBasis: [
        { icon: 'Monitor', text: '系统监测数据：检测到异常情况' },
        { icon: 'Location', text: '精准定位：标记了事发位置' }
      ]
    },
    evidences: [],
    timeline: [
      { time: new Date().toLocaleTimeString('zh-CN'), action: '任务创建', type: 'primary', description: '手动创建执法任务', operator: '管理员' }
    ]
  }

  pendingTasks.value.unshift(newTask)
  createTaskDialogVisible.value = false
  ElMessage.success(`执法任务 ${taskId} 创建成功`)
}

const refreshData = () => {
  // 模拟数据刷新
  kpiData.value.forEach(kpi => {
    if (kpi.key === 'total') {
      kpi.value = 35 + Math.floor(Math.random() * 5)
    }
  })

  // 更新流程步骤数据
  flowSteps.value.forEach(step => {
    if (step.key === 'discovery') {
      step.count = (3 + Math.floor(Math.random() * 3)) + '起违规'
    }
  })

  // 重新初始化图表
  initStatsChart()
  initEfficiencyChart()

  ElMessage.success('数据已刷新')
}

const batchExport = () => {
  if (selectedTasks.value.length === 0) {
    ElMessage.warning('请先选择要导出的任务')
    return
  }

  // 生成CSV内容
  const headers = ['任务编号', '任务类型', '优先级', '任务标题', '问题描述', '发生地点', '发现时间', '违规主体', '当前状态']
  const rows = selectedTasks.value.map(task => [
    task.id,
    task.type,
    task.priority === 'high' ? '高' : task.priority === 'medium' ? '中' : '低',
    task.title,
    task.description,
    task.location,
    task.time,
    task.subject,
    task.step === 1 ? '待派单' : task.step === 2 ? '执行中' : task.step === 3 ? '待反馈' : '已结案'
  ])

  const csvContent = [headers.join(','), ...rows.map(row => row.map(cell => `"${cell}"`).join(','))].join('\n')

  // 创建下载链接
  const blob = new Blob(['\ufeff' + csvContent], { type: 'text/csv;charset=utf-8;' })
  const link = document.createElement('a')
  link.href = URL.createObjectURL(blob)
  link.download = `执法任务导出_${new Date().toISOString().slice(0, 10)}.csv`
  link.click()

  ElMessage.success(`成功导出 ${selectedTasks.value.length} 个任务的报告`)
  clearSelection()
}

const viewFlowDetail = (step) => {
  const flowDetailData = {
    discovery: {
      ...step,
      records: [
        { time: '2025-07-15 08:30', title: '系统检测到异常', description: 'AI系统监测到太二酸菜鱼基地1-3号塘水质指标异常', type: 'primary', operator: 'AI监测系统' },
        { time: '2025-07-15 08:31', title: '自动触发预警', description: '系统根据预设阈值自动触发一级预警', type: 'warning', operator: '系统' },
        { time: '2025-07-15 08:32', title: '生成执法任务', description: '自动生成执法任务EF20250715001', type: 'success', operator: '系统' }
      ],
      metrics: [
        { label: '今日发现', value: '3起', color: '#F56C6C' },
        { label: '高风险', value: '2起', color: '#E6A23C' },
        { label: '平均响应', value: '2分钟', color: '#67C23A' },
        { label: '准确率', value: '96%', color: '#409EFF' }
      ]
    },
    warning: {
      ...step,
      records: [
        { time: '2025-07-15 09:00', title: '短信通知发送', description: '向执法人员张明、李华发送短信通知', type: 'primary', operator: '系统' },
        { time: '2025-07-15 09:01', title: '系统消息推送', description: '在执法管理平台和移动端推送预警消息', type: 'primary', operator: '系统' },
        { time: '2025-07-15 09:02', title: '邮件通知', description: '向监管负责人发送邮件通知', type: 'primary', operator: '系统' },
        { time: '2025-07-15 09:05', title: '确认接收', description: '张明确认接收预警信息', type: 'success', operator: '张明' }
      ],
      metrics: [
        { label: '推送人数', value: '3人', color: '#409EFF' },
        { label: '响应人数', value: '3人', color: '#67C23A' },
        { label: '响应率', value: '100%', color: '#67C23A' },
        { label: '平均响应', value: '5分钟', color: '#409EFF' }
      ]
    },
    analysis: {
      ...step,
      records: [
        { time: '2025-07-15 09:30', title: 'AI分析启动', description: '系统自动调用AI分析引擎', type: 'primary', operator: 'AI系统' },
        { time: '2025-07-15 09:32', title: '证据链分析', description: '分析视频、传感器数据、卫星影像', type: 'warning', operator: 'AI系统' },
        { time: '2025-07-15 09:35', title: '风险评估', description: '评估违规概率92%，风险等级：高', type: 'danger', operator: 'AI系统' },
        { time: '2025-07-15 09:36', title: '生成建议', description: '生成智能处置建议', type: 'success', operator: 'AI系统' }
      ],
      metrics: [
        { label: '分析任务', value: '3个', color: '#409EFF' },
        { label: '已完成', value: '2个', color: '#67C23A' },
        { label: '分析中', value: '1个', color: '#E6A23C' },
        { label: '平均耗时', value: '5分钟', color: '#409EFF' }
      ]
    },
    enforcement: {
      ...step,
      records: [
        { time: '2025-07-15 10:00', title: '智能派单', description: '系统推荐并派单给张明', type: 'primary', operator: '系统' },
        { time: '2025-07-15 10:05', title: '接受任务', description: '张明接受执法任务', type: 'success', operator: '张明' },
        { time: '2025-07-15 10:30', title: '到达现场', description: '张明到达太二酸菜鱼基地', type: 'warning', operator: '张明' },
        { time: '2025-07-15 10:35', title: '现场核查', description: '开展现场核查和证据采集', type: 'warning', operator: '张明' }
      ],
      metrics: [
        { label: '待派单', value: '2起', color: '#E6A23C' },
        { label: '执行中', value: '1起', color: '#409EFF' },
        { label: '平均派单', value: '3分钟', color: '#67C23A' },
        { label: '到场率', value: '100%', color: '#67C23A' }
      ]
    },
    feedback: {
      ...step,
      records: [
        { time: '等待中', title: '等待处置完成', description: '等待执法人员完成现场处置并提交结果', type: 'info', operator: '--' }
      ],
      metrics: [
        { label: '待反馈', value: '3起', color: '#909399' },
        { label: '今日反馈', value: '0起', color: '#67C23A' },
        { label: '平均反馈', value: '--', color: '#909399' },
        { label: '满意度', value: '--', color: '#909399' }
      ]
    }
  }

  currentFlowDetail.value = flowDetailData[step.key]
  flowDetailDialogVisible.value = true
}

const drillDownKpi = (key) => {
  const kpi = kpiData.value.find(k => k.key === key)
  if (!kpi) return

  const detailData = {
    total: {
      title: '本月执法总数详情',
      value: kpi.value,
      trend: kpi.trend,
      color: kpi.color,
      stats: [
        { label: '已结案', value: '33起', progress: 94, color: '#67C23A' },
        { label: '处理中', value: '2起', progress: 6, color: '#E6A23C' },
        { label: '违规用药', value: '12起', progress: 34, color: '#F56C6C' },
        { label: '偷排尾水', value: '8起', progress: 23, color: '#E6A23C' },
        { label: '水质异常', value: '15起', progress: 43, color: '#409EFF' }
      ],
      analysis: '本月执法总数较上月增长12%，主要增长来源于水质异常检测任务的增加。建议加强对重点养殖区域的日常巡查力度，同时优化AI预警系统的灵敏度，实现早发现、早处置。'
    },
    closeRate: {
      title: '结案率详情分析',
      value: kpi.value,
      trend: kpi.trend,
      color: kpi.color,
      stats: [
        { label: '本月结案', value: '33起', progress: 94, color: '#67C23A' },
        { label: '平均结案时长', value: '2.5小时', progress: 75, color: '#409EFF' },
        { label: '超期案件', value: '2起', progress: 6, color: '#F56C6C' },
        { label: '申诉案件', value: '1起', progress: 3, color: '#E6A23C' }
      ],
      analysis: '本月结案率达到94.3%，较上月提升5.2个百分点。结案效率的提升主要得益于智能派单系统的优化和执法人员响应速度的加快。超期案件主要集中在复杂的水质污染案件，建议加强技术支持力量。'
    },
    avgTime: {
      title: '平均处置时长详情',
      value: kpi.value,
      trend: kpi.trend,
      color: kpi.color,
      stats: [
        { label: '最快处置', value: '0.5小时', progress: 20, color: '#67C23A' },
        { label: '常规案件', value: '2.1小时', progress: 84, color: '#409EFF' },
        { label: '复杂案件', value: '4.8小时', progress: 192, color: '#E6A23C' },
        { label: '目标时长', value: '3.0小时', progress: 100, color: '#67C23A' }
      ],
      analysis: '平均处置时长缩短至2.5小时，较上月减少8.5%。处置效率的提升主要得益于：1)智能派单系统的人员匹配优化；2)移动执法终端的全面应用；3)证据采集流程的标准化。建议继续优化复杂案件的协同处置机制。'
    },
    repeatRate: {
      title: '重复违规率详情',
      value: kpi.value,
      trend: kpi.trend,
      color: kpi.color,
      stats: [
        { label: '首次违规', value: '32起', progress: 91, color: '#67C23A' },
        { label: '二次违规', value: '2起', progress: 6, color: '#E6A23C' },
        { label: '多次违规', value: '1起', progress: 3, color: '#F56C6C' },
        { label: '整改合格率', value: '96.8%', progress: 97, color: '#67C23A' }
      ],
      analysis: '重复违规率降至3.2%，较上月下降15%，表明执法威慑力和整改措施效果显著。针对重复违规主体，已建立重点监管名单，实施差异化监管策略。建议加强对整改效果的跟踪评估，防止问题反弹。'
    }
  }

  currentKpiDetail.value = detailData[key]
  kpiDetailDialogVisible.value = true

  // 延迟初始化图表
  setTimeout(() => {
    initKpiDetailChart(key)
  }, 100)
}

const viewEvidence = (evidence) => {
  ElMessage.info(`查看证据: ${evidence.name}`)
}

const downloadEvidence = (evidence) => {
  ElMessage.success(`下载证据: ${evidence.name}`)
}

const uploadNewEvidence = () => {
  uploadDialogVisible.value = true
}

const handleFileChange = (file) => {
  ElMessage.success(`文件已选择: ${file.name}`)
}

const submitPlan = () => {
  ElMessage.success('处置方案已提交')
}

const completeTask = () => {
  ElMessageBox.confirm('确定要完成此任务吗？', '确认', {
    type: 'success'
  }).then(() => {
    ElMessage.success('任务已完成')
  })
}

const addProgressRecord = () => {
  ElMessage.success('添加进度记录')
}

const selectStaff = (staff) => {
  ElMessage.info(`选择执法人员: ${staff.name}`)
}

// ==================== 智能派单 ====================
const smartDispatch = () => {
  if (!selectedTask.value) {
    ElMessage.warning('请先选择一个执法任务')
    return
  }

  const task = selectedTask.value
  const recommendedStaff = staffList.value
    .filter(staff => staff.status === 'online')
    .sort((a, b) => {
      let scoreA = 10 - a.taskCount
      let scoreB = 10 - b.taskCount

      if (task.type === '违规用药' && a.role.includes('队长')) scoreA += 3
      if (task.type === '偷排尾水' && a.role.includes('队员')) scoreA += 2
      if (task.type === '水质异常' && a.role.includes('技术')) scoreA += 3

      if (task.type === '违规用药' && b.role.includes('队长')) scoreB += 3
      if (task.type === '偷排尾水' && b.role.includes('队员')) scoreB += 2
      if (task.type === '水质异常' && b.role.includes('技术')) scoreB += 3

      return scoreB - scoreA
    })[0]

  if (recommendedStaff) {
    ElMessageBox.confirm(
      `<div style="text-align: left;">
        <h4 style="margin-bottom: 16px; color: #fff;">智能派单推荐</h4>
        <p style="margin-bottom: 12px;">推荐执法人员：<strong style="color: #409EFF;">${recommendedStaff.name}</strong>（${recommendedStaff.role}）</p>
        <div style="background: rgba(64, 158, 255, 0.1); padding: 12px; border-radius: 6px; margin-bottom: 12px;">
          <p style="margin-bottom: 8px; font-weight: 600;">派单理由：</p>
          <ul style="padding-left: 20px; line-height: 1.8;">
            <li>人员状态：${recommendedStaff.status === 'online' ? '在线' : '忙碌'}</li>
            <li>当前任务量：${recommendedStaff.taskCount}个（较少）</li>
            <li>角色匹配：${recommendedStaff.role}适合处理此类任务</li>
          </ul>
        </div>
        <p style="color: #909399; font-size: 12px;">确认后将自动同步至预警中心和应急管理模块</p>
      </div>`,
      '智能派单',
      {
        dangerouslyUseHTMLString: true,
        confirmButtonText: '确认派单',
        cancelButtonText: '取消',
        type: 'primary'
      }
    ).then(() => {
      selectedTask.value.assignee = recommendedStaff.id
      selectedTask.value.step = 2
      selectedTask.value.timeline.push({
        time: new Date().toLocaleTimeString('zh-CN'),
        action: '智能派单',
        type: 'success',
        description: `系统自动推荐并派单给${recommendedStaff.name}`,
        operator: '系统'
      })
      ElMessage.success(`已成功派单给 ${recommendedStaff.name}`)
    })
  } else {
    ElMessage.warning('暂无可用的执法人员')
  }
}

// ==================== 图表初始化 ====================
const initStatsChart = () => {
  if (!statsChartRef.value) return
  if (statsChart) statsChart.dispose()
  statsChart = echarts.init(statsChartRef.value)

  const dataMap = {
    week: {
      xAxis: ['周一', '周二', '周三', '周四', '周五', '周六', '周日'],
      violation: [3, 2, 4, 1, 2, 0, 0],
      discharge: [2, 1, 2, 3, 2, 1, 0],
      water: [4, 3, 2, 4, 5, 2, 1]
    },
    month: {
      xAxis: ['第1周', '第2周', '第3周', '第4周'],
      violation: [12, 10, 15, 8],
      discharge: [8, 12, 10, 14],
      water: [15, 18, 12, 16]
    },
    quarter: {
      xAxis: ['1月', '2月', '3月'],
      violation: [45, 52, 48],
      discharge: [42, 48, 55],
      water: [60, 65, 58]
    },
    year: {
      xAxis: ['Q1', 'Q2', 'Q3', 'Q4'],
      violation: [145, 160, 155, 170],
      discharge: [145, 155, 165, 175],
      water: [185, 195, 188, 200]
    }
  }

  const periodData = dataMap[statsPeriod.value]

  statsChart.setOption({
    tooltip: {
      trigger: 'axis',
      backgroundColor: 'rgba(13, 35, 57, 0.95)',
      borderColor: 'rgba(64, 158, 255, 0.3)',
      textStyle: { color: '#fff', fontSize: 10 },
      axisPointer: { type: 'shadow' },
      padding: [4, 8]
    },
    legend: {
      data: ['违规用药', '偷排尾水', '水质异常'],
      textStyle: { color: '#c0c4cc', fontSize: 9 },
      top: 2,
      itemWidth: 8,
      itemHeight: 8,
      itemGap: 6
    },
    grid: {
      left: '2%',
      right: '2%',
      bottom: '2%',
      top: '22%',
      containLabel: true
    },
    xAxis: {
      type: 'category',
      data: periodData.xAxis,
      axisLine: { lineStyle: { color: 'rgba(64, 158, 255, 0.3)' } },
      axisLabel: { color: '#c0c4cc', fontSize: 8 },
      axisTick: { show: false }
    },
    yAxis: {
      type: 'value',
      axisLine: { show: false },
      splitLine: { lineStyle: { color: 'rgba(64, 158, 255, 0.1)' } },
      axisLabel: { color: '#909399', fontSize: 8 }
    },
    series: [
      {
        name: '违规用药',
        type: 'bar',
        data: periodData.violation,
        barWidth: '20%',
        itemStyle: {
          color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
            { offset: 0, color: '#F56C6C' },
            { offset: 1, color: 'rgba(245, 108, 108, 0.3)' }
          ]),
          borderRadius: [2, 2, 0, 0]
        }
      },
      {
        name: '偷排尾水',
        type: 'bar',
        data: periodData.discharge,
        barWidth: '20%',
        itemStyle: {
          color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
            { offset: 0, color: '#E6A23C' },
            { offset: 1, color: 'rgba(230, 162, 60, 0.3)' }
          ]),
          borderRadius: [2, 2, 0, 0]
        }
      },
      {
        name: '水质异常',
        type: 'bar',
        data: periodData.water,
        barWidth: '20%',
        itemStyle: {
          color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
            { offset: 0, color: '#409EFF' },
            { offset: 1, color: 'rgba(64, 158, 255, 0.3)' }
          ]),
          borderRadius: [2, 2, 0, 0]
        }
      }
    ]
  })
}

const initEfficiencyChart = () => {
  if (!efficiencyChartRef.value) return
  if (efficiencyChart) efficiencyChart.dispose()
  efficiencyChart = echarts.init(efficiencyChartRef.value)

  const days = parseInt(efficiencyPeriod.value)
  const dates = []
  const avgTimeData = []
  const closeRateData = []

  const now = new Date()
  for (let i = days - 1; i >= 0; i--) {
    const date = new Date(now)
    date.setDate(date.getDate() - i)
    dates.push(`${date.getMonth() + 1}/${date.getDate()}`)
    avgTimeData.push((2 + Math.random() * 2).toFixed(1))
    closeRateData.push((85 + Math.random() * 10).toFixed(0))
  }

  efficiencyChart.setOption({
    tooltip: {
      trigger: 'axis',
      backgroundColor: 'rgba(13, 35, 57, 0.95)',
      borderColor: 'rgba(64, 158, 255, 0.3)',
      textStyle: { color: '#fff', fontSize: 10 },
      padding: [4, 8]
    },
    legend: {
      data: ['处置时长', '结案率'],
      textStyle: { color: '#c0c4cc', fontSize: 9 },
      top: 2,
      itemWidth: 8,
      itemHeight: 8,
      itemGap: 8
    },
    grid: {
      left: '2%',
      right: '2%',
      bottom: '2%',
      top: '22%',
      containLabel: true
    },
    xAxis: {
      type: 'category',
      data: dates,
      axisLine: { lineStyle: { color: 'rgba(64, 158, 255, 0.3)' } },
      axisLabel: { color: '#c0c4cc', fontSize: 8, interval: 4 },
      axisTick: { show: false }
    },
    yAxis: [
      {
        type: 'value',
        name: 'h',
        nameTextStyle: { color: '#909399', fontSize: 8 },
        position: 'left',
        axisLine: { show: false },
        splitLine: { lineStyle: { color: 'rgba(64, 158, 255, 0.1)' } },
        axisLabel: { color: '#909399', fontSize: 8 }
      },
      {
        type: 'value',
        name: '%',
        nameTextStyle: { color: '#909399', fontSize: 8 },
        position: 'right',
        max: 100,
        axisLine: { show: false },
        splitLine: { show: false },
        axisLabel: { color: '#909399', fontSize: 8 }
      }
    ],
    series: [
      {
        name: '处置时长',
        type: 'line',
        smooth: true,
        data: avgTimeData,
        itemStyle: { color: '#409EFF' },
        yAxisIndex: 0,
        symbol: 'none',
        lineStyle: { width: 1.5 },
        areaStyle: {
          color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
            { offset: 0, color: 'rgba(64, 158, 255, 0.25)' },
            { offset: 1, color: 'rgba(64, 158, 255, 0.02)' }
          ])
        }
      },
      {
        name: '结案率',
        type: 'line',
        smooth: true,
        data: closeRateData,
        itemStyle: { color: '#67C23A' },
        yAxisIndex: 1,
        symbol: 'none',
        lineStyle: { width: 1.5 }
      }
    ]
  })
}

const handleResize = () => {
  statsChart?.resize()
  efficiencyChart?.resize()
  kpiDetailChart?.resize()
}

// ==================== KPI详情图表 ====================
const initKpiDetailChart = (key) => {
  if (!kpiDetailChartRef.value) return
  if (kpiDetailChart) kpiDetailChart.dispose()
  kpiDetailChart = echarts.init(kpiDetailChartRef.value)

  const chartConfigs = {
    total: {
      title: { text: '执法任务趋势', left: 'center', textStyle: { color: '#fff', fontSize: 14 } },
      xAxis: { type: 'category', data: ['1日', '5日', '10日', '15日', '20日', '25日', '30日'], axisLine: { lineStyle: { color: 'rgba(64, 158, 255, 0.3)' } }, axisLabel: { color: '#c0c4cc' } },
      yAxis: { type: 'value', axisLine: { show: false }, splitLine: { lineStyle: { color: 'rgba(64, 158, 255, 0.1)' } }, axisLabel: { color: '#909399' } },
      series: [{
        data: [2, 5, 8, 12, 18, 28, 35],
        type: 'line',
        smooth: true,
        areaStyle: {
          color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
            { offset: 0, color: 'rgba(64, 158, 255, 0.5)' },
            { offset: 1, color: 'rgba(64, 158, 255, 0.05)' }
          ])
        },
        itemStyle: { color: '#409EFF' }
      }]
    },
    closeRate: {
      title: { text: '结案率趋势', left: 'center', textStyle: { color: '#fff', fontSize: 14 } },
      xAxis: { type: 'category', data: ['1月', '2月', '3月', '4月', '5月', '6月', '7月'], axisLine: { lineStyle: { color: 'rgba(103, 194, 58, 0.3)' } }, axisLabel: { color: '#c0c4cc' } },
      yAxis: { type: 'value', min: 80, max: 100, axisLine: { show: false }, splitLine: { lineStyle: { color: 'rgba(103, 194, 58, 0.1)' } }, axisLabel: { color: '#909399', formatter: '{value}%' } },
      series: [{
        data: [85, 87, 88, 90, 91, 92, 94.3],
        type: 'line',
        smooth: true,
        areaStyle: {
          color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
            { offset: 0, color: 'rgba(103, 194, 58, 0.5)' },
            { offset: 1, color: 'rgba(103, 194, 58, 0.05)' }
          ])
        },
        itemStyle: { color: '#67C23A' }
      }]
    },
    avgTime: {
      title: { text: '处置时长分布', left: 'center', textStyle: { color: '#fff', fontSize: 14 } },
      xAxis: { type: 'category', data: ['<1h', '1-2h', '2-3h', '3-4h', '4-5h', '>5h'], axisLine: { lineStyle: { color: 'rgba(230, 162, 60, 0.3)' } }, axisLabel: { color: '#c0c4cc' } },
      yAxis: { type: 'value', axisLine: { show: false }, splitLine: { lineStyle: { color: 'rgba(230, 162, 60, 0.1)' } }, axisLabel: { color: '#909399' } },
      series: [{
        data: [8, 15, 7, 3, 1, 1],
        type: 'bar',
        itemStyle: {
          color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
            { offset: 0, color: '#E6A23C' },
            { offset: 1, color: 'rgba(230, 162, 60, 0.3)' }
          ]),
          borderRadius: [4, 4, 0, 0]
        }
      }]
    },
    repeatRate: {
      title: { text: '重复违规趋势', left: 'center', textStyle: { color: '#fff', fontSize: 14 } },
      xAxis: { type: 'category', data: ['1月', '2月', '3月', '4月', '5月', '6月', '7月'], axisLine: { lineStyle: { color: 'rgba(245, 108, 108, 0.3)' } }, axisLabel: { color: '#c0c4cc' } },
      yAxis: { type: 'value', max: 10, axisLine: { show: false }, splitLine: { lineStyle: { color: 'rgba(245, 108, 108, 0.1)' } }, axisLabel: { color: '#909399', formatter: '{value}%' } },
      series: [{
        data: [8.5, 7.2, 6.8, 5.5, 4.8, 3.8, 3.2],
        type: 'line',
        smooth: true,
        areaStyle: {
          color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
            { offset: 0, color: 'rgba(245, 108, 108, 0.5)' },
            { offset: 1, color: 'rgba(245, 108, 108, 0.05)' }
          ])
        },
        itemStyle: { color: '#F56C6C' }
      }]
    }
  }

  kpiDetailChart.setOption(chartConfigs[key] || chartConfigs.total)
}

// ==================== 监听器 ====================
watch(statsPeriod, () => {
  initStatsChart()
})

watch(efficiencyPeriod, () => {
  initEfficiencyChart()
})

// ==================== 生命周期 ====================
onMounted(() => {
  setTimeout(() => {
    initStatsChart()
    initEfficiencyChart()
  }, 300)
  window.addEventListener('resize', handleResize)
})

onUnmounted(() => {
  window.removeEventListener('resize', handleResize)
  statsChart?.dispose()
  efficiencyChart?.dispose()
  kpiDetailChart?.dispose()
})
</script>

<style lang="scss" scoped>
// ==================== 基础样式 ====================
.enforcement-page {
  width: 100%;
  height: 100%;
  display: flex;
  flex-direction: column;
  gap: 12px;
  padding: 16px;
  background: linear-gradient(135deg, #0a1628 0%, #0d2339 50%, #0a1929 100%);
  overflow: hidden;
}

// 玻璃拟态卡片
.glass-card {
  background: rgba(13, 35, 57, 0.7);
  backdrop-filter: blur(12px);
  border: 1px solid rgba(64, 158, 255, 0.2);
  border-radius: 10px;
  box-shadow: 0 4px 16px rgba(0, 0, 0, 0.3);
}

// ==================== 页面头部 ====================
.page-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 12px 16px;
  flex-shrink: 0;

  .header-title {
    display: flex;
    align-items: center;
    gap: 12px;

    .title-icon {
      width: 36px;
      height: 36px;
      border-radius: 8px;
      background: linear-gradient(135deg, #409EFF 0%, #337ecc 100%);
      display: flex;
      align-items: center;
      justify-content: center;
      color: #fff;
      box-shadow: 0 2px 8px rgba(64, 158, 255, 0.4);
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
    gap: 8px;

    .action-btn {
      border-radius: 6px;
      font-size: 13px;
      padding: 8px 14px;

      &.primary {
        background: linear-gradient(135deg, #409EFF 0%, #337ecc 100%);
        border: none;
        box-shadow: 0 2px 8px rgba(64, 158, 255, 0.4);
      }
    }
  }
}

// ==================== KPI 指标卡 ====================
.kpi-section {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 12px;
  flex-shrink: 0;

  .kpi-card {
    display: flex;
    align-items: center;
    gap: 12px;
    padding: 12px 14px;
    cursor: pointer;
    transition: all 0.3s ease;

    &:hover {
      transform: translateY(-2px);
      box-shadow: 0 6px 20px rgba(64, 158, 255, 0.2);
    }

    .kpi-icon {
      width: 40px;
      height: 40px;
      border-radius: 8px;
      display: flex;
      align-items: center;
      justify-content: center;
      color: #fff;
      flex-shrink: 0;
    }

    .kpi-content {
      flex: 1;

      .kpi-value {
        font-size: 20px;
        font-weight: 700;
        color: #fff;
        margin-bottom: 2px;
      }

      .kpi-label {
        font-size: 11px;
        color: #909399;
        margin-bottom: 4px;
      }

      .kpi-trend {
        display: flex;
        align-items: center;
        gap: 2px;
        font-size: 10px;

        &.up {
          color: #67C23A;
        }

        &.down {
          color: #F56C6C;
        }

        .trend-text {
          color: #909399;
          margin-left: 2px;
        }
      }
    }
  }
}

// ==================== 流程步骤 ====================
.process-flow {
  padding: 12px 16px;
  flex-shrink: 0;

  .flow-header {
    display: flex;
    align-items: center;
    gap: 10px;
    margin-bottom: 10px;

    .flow-title {
      font-size: 13px;
      font-weight: 600;
      color: #fff;
    }

    .flow-subtitle {
      font-size: 11px;
      color: #909399;
    }
  }

  .flow-steps {
    display: flex;
    align-items: flex-start;
    justify-content: space-between;

    .flow-step {
      display: flex;
      flex-direction: column;
      align-items: center;
      flex: 1;
      cursor: pointer;
      transition: all 0.3s ease;
      position: relative;

      &:hover {
        transform: translateY(-2px);
      }

      &.active {
        .step-icon-wrapper {
          box-shadow: 0 0 16px rgba(64, 158, 255, 0.5);
        }
      }

      &.completed {
        .step-icon-wrapper {
          box-shadow: 0 0 16px rgba(103, 194, 58, 0.5);
        }
      }

      .step-indicator {
        position: relative;
        margin-bottom: 8px;

        .step-icon-wrapper {
          width: 40px;
          height: 40px;
          border-radius: 50%;
          display: flex;
          align-items: center;
          justify-content: center;
          color: #fff;
          transition: all 0.3s ease;
        }

        .step-progress {
          position: absolute;
          bottom: -6px;
          left: 50%;
          transform: translateX(-50%);
          width: 32px;
        }
      }

      .step-info {
        display: flex;
        flex-direction: column;
        align-items: center;
        text-align: center;

        .step-name {
          font-size: 12px;
          font-weight: 600;
          color: #fff;
          margin-bottom: 2px;
        }

        .step-count {
          font-size: 11px;
          font-weight: 600;
          margin-bottom: 1px;
        }

        .step-desc {
          font-size: 10px;
          color: #909399;
          margin-bottom: 1px;
        }

        .step-time {
          font-size: 10px;
          color: #c0c4cc;
        }
      }

      .step-arrow {
        position: absolute;
        right: -16px;
        top: 14px;
        color: rgba(64, 158, 255, 0.4);
      }
    }
  }
}

// ==================== 页面主体 ====================
.page-body {
  flex: 1;
  display: grid;
  grid-template-columns: 320px 0.5fr 1fr;
  gap: 12px;
  min-height: 0;
  overflow: hidden;

  .left-section,
  .center-section,
  .right-section {
    min-height: 0;
    overflow: hidden;
  }

  .center-section {
    .panel-card {
      .card-header {
        padding: 6px 10px;
        
        .title {
          font-size: 12px;
        }
        
        .header-actions {
          .el-button {
            font-size: 10px;
            padding: 4px 8px;
            height: 24px;
          }
        }
      }
      
      .card-body {
        padding: 6px 8px;
        
        // 缩小标签页
        .detail-tabs {
          .el-tabs__header {
            margin-bottom: 6px;
          }
          
          .el-tabs__item {
            font-size: 11px;
            padding: 0 10px;
            height: 28px;
            line-height: 28px;
          }
          
          .tab-content {
            padding: 4px 0;
          }
        }
        
        // 缩小信息卡片
        .info-card,
        .ai-analysis-card {
          padding: 6px 8px;
          margin-bottom: 6px;
          border-radius: 6px;
          
          .card-section-title {
            font-size: 11px;
            margin-bottom: 6px;
          }
          
          .info-grid {
            gap: 6px;
            
            .info-item {
              gap: 1px;
              
              .info-label {
                font-size: 9px;
              }
              
              .info-value {
                font-size: 10px;
              }
            }
          }
        }
        
        // 缩小AI分析内容
        .ai-content {
          .ai-metrics {
            gap: 6px;
            margin-bottom: 6px;
            
            .metric-item {
              gap: 2px;
              
              .metric-label {
                font-size: 9px;
              }
              
              .probability-text,
              .match-text {
                font-size: 10px;
                min-width: 30px;
              }
            }
          }
          
          .ai-suggestion {
            padding: 6px;
            margin-bottom: 6px;
            
            .suggestion-header {
              font-size: 10px;
              margin-bottom: 4px;
            }
            
            .suggestion-content {
              font-size: 10px;
            }
          }
          
          .tech-basis {
            .basis-title {
              font-size: 9px;
              margin-bottom: 4px;
            }
            
            .basis-list {
              gap: 4px;
              
              .basis-item {
                padding: 4px 6px;
                font-size: 9px;
                gap: 4px;
              }
            }
          }
        }
        
        // 缩小证据时间线
        .evidence-timeline {
          gap: 6px;
          margin-bottom: 6px;
          
          .evidence-item {
            gap: 6px;
            
            .evidence-marker {
              .marker-icon {
                width: 22px;
                height: 22px;
              }
            }
            
            .evidence-content {
              .evidence-header {
                .evidence-name {
                  font-size: 11px;
                }
                
                .evidence-time {
                  font-size: 9px;
                }
              }
              
              .evidence-source,
              .evidence-desc {
                font-size: 10px;
              }
              
              .evidence-actions {
                .el-button {
                  font-size: 10px;
                  padding: 3px 6px;
                  height: 20px;
                }
              }
            }
          }
        }
        
        // 缩小处置表单
        .disposal-form {
          .form-section {
            margin-bottom: 6px;
            
            .section-title {
              font-size: 10px;
              margin-bottom: 4px;
            }
            
            .el-select,
            .el-date-picker,
            .el-input {
              .el-input__inner {
                font-size: 10px;
                height: 26px;
              }
            }
            
            .el-checkbox {
              font-size: 10px;
            }
          }
        }
        
        // 缩小进度时间线
        .progress-timeline {
          gap: 6px;
          margin-bottom: 6px;
          
          .timeline-item {
            gap: 6px;
            
            .timeline-marker {
              .marker-dot {
                width: 8px;
                height: 8px;
              }
            }
            
            .timeline-content {
              padding-bottom: 6px;
              
              .timeline-header {
                .timeline-action {
                  font-size: 11px;
                }
                
                .timeline-time {
                  font-size: 9px;
                }
              }
              
              .timeline-desc,
              .timeline-operator {
                font-size: 10px;
              }
            }
          }
        }
        
        // 缩小底部按钮
        .detail-footer {
          padding: 6px 10px;
          gap: 8px;
          
          .el-button {
            font-size: 11px;
            padding: 6px 12px;
            height: 28px;
          }
        }
      }
    }
  }

  .right-section {
    display: grid;
    grid-template-columns: 1fr 1fr;
    grid-template-rows: 1fr 1fr;
    gap: 10px;
    
    .panel-card {
      height: 100%;
      min-height: 0;
      
      .card-header {
        padding: 6px 10px;
        
        .title {
          font-size: 11px;
        }
        
        .period-select {
          width: 70px;
          
          :deep(.el-input__inner) {
            font-size: 10px;
            height: 22px;
          }
        }
      }
      
      .card-body {
        padding: 6px 8px;
        overflow-y: auto;
        
        &::-webkit-scrollbar {
          width: 3px;
        }
        
        &::-webkit-scrollbar-thumb {
          background: rgba(64, 158, 255, 0.3);
          border-radius: 2px;
        }
      }
      
      .chart-container {
        height: calc(100% - 10px);
        min-height: 60px;
      }
      
      // 2x2网格中的执法人员列表
      .staff-list {
        gap: 4px;
        
        .staff-item {
          padding: 4px 6px;
          gap: 6px;
          
          .staff-avatar-wrapper {
            .el-avatar {
              width: 24px;
              height: 24px;
              font-size: 10px;
            }
            
            .status-indicator {
              width: 6px;
              height: 6px;
              border-width: 1px;
            }
          }
          
          .staff-info {
            .staff-header {
              margin-bottom: 0;
              
              .staff-name {
                font-size: 10px;
              }
              
              .staff-role {
                font-size: 8px;
                padding: 0 3px;
              }
            }
            
            .staff-stats {
              gap: 6px;
              
              .stat-item {
                font-size: 9px;
                gap: 2px;
                
                .el-icon {
                  font-size: 9px;
                }
              }
            }
          }
          
          .staff-load {
            width: 35px;
            
            .load-text {
              font-size: 8px;
              margin-top: 1px;
            }
          }
        }
      }
      
      // 2x2网格中的结案列表
      .closed-list {
        gap: 4px;
        
        .closed-item {
          padding: 5px 6px;
          gap: 6px;
          
          .closed-icon {
            .el-icon {
              font-size: 14px;
            }
          }
          
          .closed-info {
            .closed-title {
              font-size: 10px;
              margin-bottom: 1px;
            }
            
            .closed-meta {
              gap: 6px;
              
              .closed-time,
              .closed-duration {
                font-size: 9px;
              }
            }
          }
        }
      }
      
      // 2x2网格中的统计图例
      .stats-legend {
        gap: 4px;
        margin-top: 4px;
        padding-top: 4px;
        
        .legend-item {
          gap: 6px;
          
          .legend-color {
            width: 8px;
            height: 8px;
          }
          
          .legend-info {
            .legend-name {
              font-size: 9px;
            }
            
            .legend-value {
              font-size: 10px;
            }
          }
          
          .legend-time {
            font-size: 9px;
          }
        }
      }
    }
  }
}

// ==================== 面板卡片 ====================
.panel-card {
  display: flex;
  flex-direction: column;
  height: 100%;
  overflow: hidden;

  &.full-height {
    height: 100%;
  }

  .card-header {
    display: flex;
    align-items: center;
    justify-content: space-between;
    padding: 10px 14px;
    border-bottom: 1px solid rgba(64, 158, 255, 0.15);
    flex-shrink: 0;

    .header-left {
      display: flex;
      align-items: center;
      gap: 8px;
    }

    .title {
      font-size: 13px;
      font-weight: 600;
      color: #fff;
    }

    .header-controls {
      display: flex;
      align-items: center;
      gap: 6px;
    }
  }

  .card-body {
    flex: 1;
    padding: 10px 14px;
    overflow: auto;

    &::-webkit-scrollbar {
      width: 4px;
    }
    
    &::-webkit-scrollbar-thumb {
      background: rgba(64, 158, 255, 0.3);
      border-radius: 2px;
    }

    &.empty-state {
      display: flex;
      align-items: center;
      justify-content: center;

      .empty-content {
        text-align: center;

        .empty-icon {
          color: rgba(64, 158, 255, 0.3);
          margin-bottom: 12px;
        }

        h3 {
          font-size: 14px;
          color: #fff;
          margin-bottom: 6px;
        }

        p {
          font-size: 12px;
          color: #909399;
        }
      }
    }
  }
}

// ==================== 批量操作栏 ====================
.batch-actions-bar {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 8px 14px;
  background: rgba(64, 158, 255, 0.1);
  border-bottom: 1px solid rgba(64, 158, 255, 0.15);
  flex-shrink: 0;

  .selected-info {
    display: flex;
    align-items: center;
    gap: 8px;

    .selected-count {
      font-size: 12px;
      color: #409EFF;
      font-weight: 500;
    }
  }

  .batch-buttons {
    display: flex;
    align-items: center;
    gap: 6px;
  }
}

// ==================== 任务列表 ====================
.task-list {
  display: flex;
  flex-direction: column;
  gap: 8px;

  .task-item {
    display: flex;
    padding: 10px 12px;
    background: rgba(64, 158, 255, 0.05);
    border: 1px solid rgba(64, 158, 255, 0.1);
    border-radius: 8px;
    cursor: pointer;
    transition: all 0.3s ease;
    position: relative;
    overflow: hidden;

    &:hover,
    &.selected {
      background: rgba(64, 158, 255, 0.1);
      border-color: rgba(64, 158, 255, 0.3);
      box-shadow: 0 2px 8px rgba(64, 158, 255, 0.15);
    }

    &.priority-high {
      border-left: 3px solid #F56C6C;
    }

    .task-checkbox {
      margin-right: 8px;
      display: flex;
      align-items: center;
    }

    .task-priority-bar {
      width: 3px;
      border-radius: 2px;
      margin-right: 10px;
      flex-shrink: 0;

      &.high {
        background: linear-gradient(180deg, #F56C6C 0%, #e34c4c 100%);
      }

      &.medium {
        background: linear-gradient(180deg, #E6A23C 0%, #d4902c 100%);
      }
    }

    .task-content {
      flex: 1;
      min-width: 0;

      .task-header {
        display: flex;
        justify-content: space-between;
        align-items: center;
        margin-bottom: 4px;

        .task-tags {
          display: flex;
          gap: 6px;

          .task-type-tag {
            padding: 1px 6px;
            border-radius: 3px;
            font-size: 10px;
            font-weight: 500;
          }

          .task-priority-tag {
            padding: 1px 6px;
            border-radius: 3px;
            font-size: 10px;
            font-weight: 500;

            &.high {
              background: rgba(245, 108, 108, 0.15);
              color: #F56C6C;
            }

            &.medium {
              background: rgba(230, 162, 60, 0.15);
              color: #E6A23C;
            }
          }
        }

        .task-time {
          font-size: 10px;
          color: #909399;
        }
      }

      .task-title {
        font-size: 12px;
        font-weight: 600;
        color: #fff;
        margin: 0 0 4px 0;
        line-height: 1.3;
      }

      .task-desc {
        font-size: 11px;
        color: #c0c4cc;
        margin: 0 0 6px 0;
        line-height: 1.4;
        display: -webkit-box;
        -webkit-line-clamp: 2;
        -webkit-box-orient: vertical;
        overflow: hidden;
      }

      .task-meta {
        display: flex;
        flex-wrap: wrap;
        gap: 8px;
        margin-bottom: 6px;

        .meta-item {
          display: flex;
          align-items: center;
          gap: 3px;
          font-size: 10px;
          color: #909399;

          .el-icon {
            font-size: 10px;
            color: #409EFF;
          }
        }
      }

      .task-progress-flow {
        display: flex;
        align-items: center;
        gap: 6px;

        .stage-item {
          display: flex;
          align-items: center;
          gap: 3px;

          .stage-dot {
            width: 6px;
            height: 6px;
            border-radius: 50%;
            background: rgba(144, 147, 153, 0.3);
          }

          .stage-name {
            font-size: 9px;
            color: #909399;
          }

          &.completed {
            .stage-dot {
              background: #67C23A;
            }

            .stage-name {
              color: #67C23A;
            }
          }

          &.current {
            .stage-dot {
              background: #409EFF;
              box-shadow: 0 0 6px rgba(64, 158, 255, 0.5);
            }

            .stage-name {
              color: #409EFF;
              font-weight: 500;
            }
          }
        }
      }
    }

    .task-actions {
      margin-left: 10px;
      display: flex;
      align-items: flex-start;

      .action-main {
        border-radius: 4px;
        font-size: 11px;
        padding: 4px 8px;
      }
    }
  }
}

// ==================== 详情标签页 ====================
.detail-tabs {
  .tab-content {
    padding: 10px 0;
  }
}

// 信息卡片
.info-card {
  background: rgba(64, 158, 255, 0.05);
  border: 1px solid rgba(64, 158, 255, 0.15);
  border-radius: 8px;
  padding: 10px;
  margin-bottom: 10px;

  .card-section-title {
    display: flex;
    align-items: center;
    gap: 6px;
    font-size: 12px;
    font-weight: 600;
    color: #fff;
    margin-bottom: 10px;

    .el-icon {
      color: #409EFF;
    }
  }

  .info-grid {
    display: grid;
    grid-template-columns: repeat(2, 1fr);
    gap: 8px;

    .info-item {
      display: flex;
      flex-direction: column;
      gap: 2px;

      &.full-width {
        grid-column: span 2;
      }

      .info-label {
        font-size: 10px;
        color: #909399;
      }

      .info-value {
        font-size: 11px;
        color: #fff;
        font-weight: 500;

        &.highlight {
          color: #409EFF;
          font-family: monospace;
        }

        &.description {
          line-height: 1.5;
          color: #c0c4cc;
        }
      }
    }
  }
}

// AI 分析卡片
.ai-analysis-card {
  background: rgba(64, 158, 255, 0.05);
  border: 1px solid rgba(64, 158, 255, 0.15);
  border-radius: 8px;
  padding: 10px;

  .card-section-title {
    display: flex;
    align-items: center;
    gap: 6px;
    font-size: 12px;
    font-weight: 600;
    color: #fff;
    margin-bottom: 10px;

    &.ai-title {
      .el-icon {
        color: #409EFF;
      }

      .ai-status {
        margin-left: auto;
      }
    }
  }

  .ai-content {
    .ai-metrics {
      display: grid;
      grid-template-columns: repeat(3, 1fr);
      gap: 10px;
      margin-bottom: 10px;

      .metric-item {
        display: flex;
        flex-direction: column;
        gap: 4px;

        .metric-label {
          font-size: 10px;
          color: #909399;
        }

        .metric-value {
          display: flex;
          align-items: center;
          gap: 6px;

          .probability-progress,
          .el-progress {
            flex: 1;
          }

          .probability-text,
          .match-text {
            font-size: 11px;
            font-weight: 600;
            min-width: 35px;
          }
        }

        .risk-tag {
          align-self: flex-start;
        }
      }
    }

    .ai-suggestion {
      background: rgba(64, 158, 255, 0.1);
      border-left: 3px solid #409EFF;
      border-radius: 0 6px 6px 0;
      padding: 8px;
      margin-bottom: 10px;

      .suggestion-header {
        display: flex;
        align-items: center;
        gap: 6px;
        font-size: 11px;
        font-weight: 600;
        color: #409EFF;
        margin-bottom: 6px;
      }

      .suggestion-content {
        font-size: 11px;
        color: #c0c4cc;
        line-height: 1.5;
      }
    }

    .tech-basis {
      .basis-title {
        font-size: 10px;
        color: #909399;
        margin-bottom: 6px;
      }

      .basis-list {
        display: flex;
        flex-direction: column;
        gap: 6px;

        .basis-item {
          display: flex;
          align-items: center;
          gap: 6px;
          padding: 6px 10px;
          background: rgba(0, 0, 0, 0.2);
          border-radius: 4px;
          font-size: 10px;
          color: #c0c4cc;

          .el-icon {
            color: #409EFF;
          }
        }
      }
    }
  }
}

// 证据时间线
.evidence-timeline {
  display: flex;
  flex-direction: column;
  gap: 10px;
  margin-bottom: 10px;

  .evidence-item {
    display: flex;
    gap: 10px;

    .evidence-marker {
      display: flex;
      flex-direction: column;
      align-items: center;

      .marker-icon {
        width: 28px;
        height: 28px;
        border-radius: 50%;
        display: flex;
        align-items: center;
        justify-content: center;
        color: #fff;
        flex-shrink: 0;

        &.image { background: linear-gradient(135deg, #409EFF 0%, #337ecc 100%); }
        &.video { background: linear-gradient(135deg, #67C23A 0%, #5daf34 100%); }
        &.satellite { background: linear-gradient(135deg, #E6A23C 0%, #d4a020 100%); }
        &.sensor { background: linear-gradient(135deg, #F56C6C 0%, #e04e4e 100%); }
        &.drone { background: linear-gradient(135deg, #909399 0%, #7a7a7a 100%); }
        &.document { background: linear-gradient(135deg, #C0C4CC 0%, #a0a4ac 100%); }
      }

      .marker-line {
        width: 2px;
        flex: 1;
        background: rgba(64, 158, 255, 0.2);
        margin: 8px 0;
      }
    }

    .evidence-content {
      flex: 1;
      background: rgba(64, 158, 255, 0.05);
      border: 1px solid rgba(64, 158, 255, 0.1);
      border-radius: 8px;
      padding: 12px;

      .evidence-header {
        display: flex;
        justify-content: space-between;
        align-items: center;
        margin-bottom: 8px;

        .evidence-name {
          font-size: 14px;
          font-weight: 600;
          color: #fff;
        }

        .evidence-time {
          font-size: 11px;
          color: #909399;
        }
      }

      .evidence-source {
        display: flex;
        align-items: center;
        gap: 6px;
        font-size: 12px;
        color: #409EFF;
        margin-bottom: 8px;

        .el-icon {
          font-size: 12px;
        }
      }

      .evidence-desc {
        font-size: 12px;
        color: #c0c4cc;
        line-height: 1.5;
        margin-bottom: 12px;
      }

      .evidence-actions {
        display: flex;
        gap: 8px;
      }
    }
  }
}

.upload-evidence {
  display: flex;
  justify-content: center;
  padding-top: 16px;
  border-top: 1px solid rgba(64, 158, 255, 0.15);
}

// 处置表单
.disposal-form {
  .form-section {
    margin-bottom: 10px;

    &.half {
      flex: 1;
    }

    .section-title {
      display: flex;
      align-items: center;
      gap: 6px;
      font-size: 11px;
      font-weight: 600;
      color: #fff;
      margin-bottom: 8px;

      .el-icon {
        color: #409EFF;
      }
    }

    .full-width {
      width: 100%;
    }

    .measure-group {
      display: flex;
      flex-wrap: wrap;
      gap: 8px;
    }
  }

  .form-row {
    display: flex;
    gap: 10px;
  }
}

// 进度时间线
.progress-timeline {
  display: flex;
  flex-direction: column;
  gap: 10px;
  margin-bottom: 10px;

  .timeline-item {
    display: flex;
    gap: 10px;

    .timeline-marker {
      display: flex;
      flex-direction: column;
      align-items: center;

      .marker-dot {
        width: 10px;
        height: 10px;
        border-radius: 50%;
        flex-shrink: 0;

        &.primary { background: #409EFF; }
        &.success { background: #67C23A; }
        &.warning { background: #E6A23C; }
        &.danger { background: #F56C6C; }
      }

      .marker-line {
        width: 2px;
        flex: 1;
        background: rgba(64, 158, 255, 0.2);
        margin: 6px 0;
      }
    }

    .timeline-content {
      flex: 1;
      padding-bottom: 10px;

      .timeline-header {
        display: flex;
        justify-content: space-between;
        align-items: center;
        margin-bottom: 2px;

        .timeline-action {
          font-size: 12px;
          font-weight: 600;
          color: #fff;
        }

        .timeline-time {
          font-size: 10px;
          color: #909399;
        }
      }

      .timeline-desc {
        font-size: 11px;
        color: #c0c4cc;
        margin-bottom: 2px;
      }

      .timeline-operator {
        display: flex;
        align-items: center;
        gap: 4px;
        font-size: 10px;
        color: #409EFF;

        .el-icon {
          font-size: 10px;
        }
      }
    }
  }
}

.progress-actions {
  display: flex;
  justify-content: center;
  padding-top: 10px;
  border-top: 1px solid rgba(64, 158, 255, 0.15);
}

.detail-footer {
  display: flex;
  justify-content: center;
  gap: 12px;
  padding: 10px 14px;
  border-top: 1px solid rgba(64, 158, 255, 0.15);
  flex-shrink: 0;
}

// ==================== 图表容器 ====================
.chart-container {
  height: 140px;
  width: 100%;
}

// 统计图例
.stats-legend {
  display: flex;
  flex-direction: column;
  gap: 6px;
  margin-top: 8px;
  padding-top: 8px;
  border-top: 1px solid rgba(64, 158, 255, 0.15);

  .legend-item {
    display: flex;
    align-items: center;
    gap: 8px;

    .legend-color {
      width: 10px;
      height: 10px;
      border-radius: 2px;
    }

    .legend-info {
      flex: 1;
      display: flex;
      justify-content: space-between;

      .legend-name {
        font-size: 10px;
        color: #c0c4cc;
      }

      .legend-value {
        font-size: 11px;
        font-weight: 600;
        color: #fff;
      }
    }

    .legend-time {
      font-size: 10px;
      color: #909399;
    }
  }
}

// ==================== 执法人员列表 ====================
.staff-list {
  display: flex;
  flex-direction: column;
  gap: 8px;

  .staff-item {
    display: flex;
    align-items: center;
    gap: 10px;
    padding: 8px 10px;
    background: rgba(64, 158, 255, 0.05);
    border: 1px solid rgba(64, 158, 255, 0.1);
    border-radius: 6px;
    cursor: pointer;
    transition: all 0.3s ease;

    &:hover {
      background: rgba(64, 158, 255, 0.1);
      border-color: rgba(64, 158, 255, 0.2);
    }

    .staff-avatar-wrapper {
      position: relative;

      .el-avatar {
        width: 32px;
        height: 32px;
        font-size: 12px;

        &.online {
          background: linear-gradient(135deg, #67C23A 0%, #5daf34 100%);
        }

        &.busy {
          background: linear-gradient(135deg, #E6A23C 0%, #d4a020 100%);
        }
      }

      .status-indicator {
        position: absolute;
        bottom: 0;
        right: 0;
        width: 8px;
        height: 8px;
        border-radius: 50%;
        border: 2px solid #0d2339;

        &.online {
          background: #67C23A;
        }

        &.busy {
          background: #E6A23C;
        }
      }
    }

    .staff-info {
      flex: 1;
      min-width: 0;

      .staff-header {
        display: flex;
        align-items: center;
        gap: 6px;
        margin-bottom: 2px;

        .staff-name {
          font-size: 12px;
          font-weight: 600;
          color: #fff;
        }

        .staff-role {
          font-size: 9px;
          color: #909399;
          padding: 1px 4px;
          background: rgba(144, 147, 153, 0.2);
          border-radius: 3px;
        }
      }

      .staff-stats {
        display: flex;
        gap: 8px;

        .stat-item {
          display: flex;
          align-items: center;
          gap: 3px;
          font-size: 10px;
          color: #909399;

          .el-icon {
            font-size: 10px;
          }
        }
      }
    }

    .staff-load {
      width: 50px;

      .load-text {
        display: block;
        text-align: center;
        font-size: 9px;
        color: #909399;
        margin-top: 2px;
      }
    }
  }
}

// ==================== 近期结案 ====================
.closed-list {
  display: flex;
  flex-direction: column;
  gap: 6px;

  .closed-item {
    display: flex;
    align-items: center;
    gap: 10px;
    padding: 8px;
    background: rgba(103, 194, 58, 0.05);
    border: 1px solid rgba(103, 194, 58, 0.1);
    border-radius: 6px;

    .closed-icon {
      flex-shrink: 0;
    }

    .closed-info {
      flex: 1;
      min-width: 0;

      .closed-title {
        display: block;
        font-size: 11px;
        font-weight: 600;
        color: #fff;
        margin-bottom: 2px;
        white-space: nowrap;
        overflow: hidden;
        text-overflow: ellipsis;
      }

      .closed-meta {
        display: flex;
        align-items: center;
        gap: 8px;

        .closed-time {
          font-size: 10px;
          color: #909399;
        }

        .closed-duration {
          display: flex;
          align-items: center;
          gap: 3px;
          font-size: 10px;
          color: #67C23A;

          .el-icon {
            font-size: 10px;
          }
        }
      }
    }
  }
}

// ==================== 下拉选项样式 ====================
:deep(.staff-option) {
  display: flex;
  align-items: center;
  gap: 6px;
  padding: 4px 0;

  .staff-name {
    font-weight: 500;
    font-size: 12px;
  }

  .staff-role {
    font-size: 10px;
    color: #909399;
  }

  .staff-load {
    margin-left: auto;
    font-size: 10px;
    color: #909399;
  }
}

// ==================== 上传对话框 ====================
:deep(.upload-dialog) {
  .el-dialog__body {
    padding: 16px;
  }
}

.evidence-uploader {
  :deep(.el-upload-dragger) {
    background: rgba(64, 158, 255, 0.05);
    border: 2px dashed rgba(64, 158, 255, 0.3);
    border-radius: 8px;
    padding: 30px;

    &:hover {
      border-color: #409EFF;
    }
  }

  .upload-icon {
    color: #409EFF;
    margin-bottom: 16px;
  }

  .upload-text {
    font-size: 14px;
    color: #c0c4cc;
    margin-bottom: 8px;
  }

  .upload-tip {
    font-size: 12px;
    color: #909399;
  }
}

// ==================== 响应式设计 ====================
@media screen and (max-width: 1400px) {
  .page-body {
    grid-template-columns: 260px 0.5fr 1fr;
  }

  .kpi-section {
    grid-template-columns: repeat(2, 1fr);
  }
}

@media screen and (max-width: 1200px) {
  .page-body {
    grid-template-columns: 1fr;
    grid-template-rows: auto auto auto;

    .left-section,
    .center-section,
    .right-section {
      max-height: 350px;
    }
    
    .right-section {
      grid-template-columns: 1fr 1fr;
      grid-template-rows: 1fr 1fr;
    }
  }

  .process-flow {
    .flow-steps {
      flex-wrap: wrap;
      gap: 12px;

      .flow-step {
        flex: 0 0 calc(33.333% - 8px);

        .step-arrow {
          display: none;
        }
      }
    }
  }
}

@media screen and (max-width: 768px) {
  .enforcement-page {
    padding: 10px;
    gap: 10px;
  }

  .page-header {
    flex-direction: column;
    gap: 10px;
    align-items: flex-start;

    .header-actions {
      width: 100%;
      justify-content: space-between;
    }
  }

  .kpi-section {
    grid-template-columns: 1fr;
  }

  .process-flow {
    .flow-steps {
      .flow-step {
        flex: 0 0 100%;
      }
    }
  }

  .page-body {
    .right-section {
      .panel-card {
        .card-body {
          max-height: 250px;
        }
      }
    }
  }
}

// ==================== 对话框样式 ====================
:deep(.kpi-detail-dialog) {
  .el-dialog {
    background: rgba(13, 35, 57, 0.95);
    border: 1px solid rgba(64, 158, 255, 0.3);
    border-radius: 12px;

    .el-dialog__header {
      border-bottom: 1px solid rgba(64, 158, 255, 0.2);
      padding: 20px 24px;
      margin: 0;

      .el-dialog__title {
        color: #fff;
        font-size: 18px;
        font-weight: 600;
      }
    }

    .el-dialog__body {
      padding: 24px;
    }
  }

  .kpi-detail-content {
    .detail-header {
      display: flex;
      align-items: center;
      gap: 20px;
      margin-bottom: 24px;
      padding-bottom: 20px;
      border-bottom: 1px solid rgba(64, 158, 255, 0.2);

      .header-value {
        font-size: 36px;
        font-weight: 700;
      }

      .header-trend {
        display: flex;
        align-items: center;
        gap: 6px;
        padding: 6px 12px;
        border-radius: 20px;
        font-size: 14px;
        font-weight: 500;

        &.up {
          background: rgba(103, 194, 58, 0.15);
          color: #67C23A;
        }

        &.down {
          background: rgba(245, 108, 108, 0.15);
          color: #F56C6C;
        }

        .trend-text {
          color: #909399;
          font-size: 12px;
        }
      }
    }

    .detail-chart {
      height: 200px;
      margin-bottom: 24px;
    }

    .detail-stats {
      display: flex;
      flex-direction: column;
      gap: 12px;
      margin-bottom: 24px;

      .stat-row {
        display: flex;
        align-items: center;
        gap: 12px;
        padding: 12px 16px;
        background: rgba(64, 158, 255, 0.05);
        border-radius: 8px;

        .stat-label {
          flex: 0 0 100px;
          color: #c0c4cc;
          font-size: 14px;
        }

        .stat-value {
          flex: 0 0 80px;
          font-weight: 600;
          font-size: 15px;
        }

        .stat-progress {
          flex: 1;
        }
      }
    }

    .detail-analysis {
      padding: 16px;
      background: rgba(64, 158, 255, 0.08);
      border-radius: 8px;
      border-left: 3px solid #409EFF;

      h4 {
        display: flex;
        align-items: center;
        gap: 8px;
        margin: 0 0 12px 0;
        color: #fff;
        font-size: 15px;

        .el-icon {
          color: #409EFF;
        }
      }

      p {
        margin: 0;
        color: #c0c4cc;
        font-size: 14px;
        line-height: 1.8;
      }
    }
  }
}

:deep(.flow-detail-dialog) {
  .el-dialog {
    background: rgba(13, 35, 57, 0.95);
    border: 1px solid rgba(64, 158, 255, 0.3);
    border-radius: 12px;

    .el-dialog__header {
      border-bottom: 1px solid rgba(64, 158, 255, 0.2);
      padding: 20px 24px;
      margin: 0;

      .el-dialog__title {
        color: #fff;
        font-size: 18px;
        font-weight: 600;
      }
    }

    .el-dialog__body {
      padding: 24px;
    }
  }

  .flow-detail-content {
    .flow-status-header {
      display: flex;
      align-items: center;
      gap: 16px;
      padding: 20px;
      border-radius: 12px;
      margin-bottom: 24px;
      color: #fff;

      .status-info {
        flex: 1;
        display: flex;
        flex-direction: column;
        gap: 4px;

        .status-name {
          font-size: 18px;
          font-weight: 600;
        }

        .status-count {
          font-size: 14px;
          opacity: 0.9;
        }
      }
    }

    .flow-records {
      margin-bottom: 24px;

      h4 {
        margin: 0 0 16px 0;
        color: #fff;
        font-size: 15px;
      }

      .record-content {
        display: flex;
        flex-direction: column;
        gap: 4px;

        .record-title {
          color: #fff;
          font-weight: 500;
          font-size: 14px;
        }

        .record-desc {
          color: #c0c4cc;
          font-size: 13px;
        }

        .record-operator {
          display: flex;
          align-items: center;
          gap: 4px;
          color: #909399;
          font-size: 12px;
          margin-top: 4px;
        }
      }
    }

    .flow-metrics {
      h4 {
        margin: 0 0 16px 0;
        color: #fff;
        font-size: 15px;
      }

      .metrics-grid {
        display: grid;
        grid-template-columns: repeat(2, 1fr);
        gap: 12px;

        .metric-item {
          display: flex;
          flex-direction: column;
          gap: 4px;
          padding: 12px 16px;
          background: rgba(64, 158, 255, 0.05);
          border-radius: 8px;

          .metric-label {
            color: #909399;
            font-size: 12px;
          }

          .metric-value {
            font-size: 18px;
            font-weight: 600;
          }
        }
      }
    }
  }
}

:deep(.create-task-dialog) {
  .el-dialog {
    background: rgba(13, 35, 57, 0.95);
    border: 1px solid rgba(64, 158, 255, 0.3);
    border-radius: 12px;

    .el-dialog__header {
      border-bottom: 1px solid rgba(64, 158, 255, 0.2);
      padding: 20px 24px;
      margin: 0;

      .el-dialog__title {
        color: #fff;
        font-size: 18px;
        font-weight: 600;
      }
    }

    .el-dialog__body {
      padding: 24px;
    }

    .el-dialog__footer {
      border-top: 1px solid rgba(64, 158, 255, 0.2);
      padding: 16px 24px;
    }
  }

  .task-form {
    .el-form-item__label {
      color: #c0c4cc;
    }

    .full-width {
      width: 100%;
    }

    .el-input__wrapper,
    .el-textarea__inner {
      background: rgba(13, 35, 57, 0.5);
      border-color: rgba(64, 158, 255, 0.3);

      &:hover,
      &:focus {
        border-color: #409EFF;
      }
    }

    .el-radio-button__inner {
      background: rgba(13, 35, 57, 0.5);
      border-color: rgba(64, 158, 255, 0.3);
      color: #c0c4cc;

      &:hover {
        color: #409EFF;
      }
    }

    .el-radio-button__original-radio:checked + .el-radio-button__inner {
      background: #409EFF;
      border-color: #409EFF;
      color: #fff;
    }
  }
}
</style>