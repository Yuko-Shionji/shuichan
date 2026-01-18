<template>
  <div class="disease-disposal-container">
    <!-- 页面标题 -->
    <div class="page-header">
      <h2>{{ $route.meta.title }}</h2>
      <div class="header-actions">
        <el-button type="primary" @click="refreshData">
          <el-icon><Refresh /></el-icon>刷新数据
        </el-button>
        <el-button type="success" @click="openAddDiseaseModal">
          <el-icon><Plus /></el-icon>新增病害
        </el-button>
        <el-button type="warning" @click="exportData">
          <el-icon><Download /></el-icon>导出数据
        </el-button>
      </div>
    </div>

    <!-- 主要内容区域 -->
    <div class="content-section">
      <!-- 病害信息统计卡片 -->
      <div class="stats-section">
        <el-row :gutter="20">
          <el-col :span="6">
            <el-card class="stat-card">
              <div class="stat-content">
                <div class="stat-number">{{ totalDiseases }}</div>
                <div class="stat-label">待处置</div>
              </div>
              <div class="stat-icon stat-warning"><el-icon><Warning /></el-icon></div>
            </el-card>
          </el-col>
          <el-col :span="6">
            <el-card class="stat-card">
              <div class="stat-content">
                <div class="stat-number">{{ processingDiseases }}</div>
                <div class="stat-label">处置中</div>
              </div>
              <div class="stat-icon stat-processing"><el-icon><Loading /></el-icon></div>
            </el-card>
          </el-col>
          <el-col :span="6">
            <el-card class="stat-card">
              <div class="stat-content">
                <div class="stat-number">{{ completedDiseases }}</div>
                <div class="stat-label">已完成</div>
              </div>
              <div class="stat-icon stat-success"><el-icon><Check /></el-icon></div>
            </el-card>
          </el-col>
          <el-col :span="6">
            <el-card class="stat-card">
              <div class="stat-content">
                <div class="stat-number">{{ archivedDiseases }}</div>
                <div class="stat-label">已归档</div>
              </div>
              <div class="stat-icon stat-info"><el-icon><Document /></el-icon></div>
            </el-card>
          </el-col>
        </el-row>
      </div>

      <!-- 功能标签页 -->
      <el-tabs v-model:active-name="activeTab" type="card">
        <!-- 病害信息采集 -->
        <el-tab-pane label="病害信息采集" name="information-collection">
          <el-card>
            <template #header>
              <div class="card-header">
                <span>病害信息列表</span>
              </div>
            </template>
            <div class="collection-content">
              <!-- 筛选条件 -->
              <el-form :inline="true" class="filter-form">
                <el-form-item label="病害类型">
                  <el-select v-model="filterForm.diseaseType" placeholder="请选择病害类型">
                    <el-option label="基础设施损坏" value="infrastructure" />
                    <el-option label="环境灾害" value="environment" />
                    <el-option label="生物病害" value="biological" />
                    <el-option label="其他" value="other" />
                  </el-select>
                </el-form-item>
                <el-form-item label="病害等级">
                  <el-select v-model="filterForm.severity" placeholder="请选择病害等级">
                    <el-option label="轻微" value="minor" />
                    <el-option label="一般" value="moderate" />
                    <el-option label="严重" value="severe" />
                    <el-option label="特别严重" value="critical" />
                  </el-select>
                </el-form-item>
                <el-form-item label="状态">
                  <el-select v-model="filterForm.status" placeholder="请选择状态">
                    <el-option label="待处置" value="pending" />
                    <el-option label="处置中" value="processing" />
                    <el-option label="已完成" value="completed" />
                    <el-option label="已归档" value="archived" />
                  </el-select>
                </el-form-item>
                <el-form-item>
                  <el-button type="primary" @click="queryDiseases">查询</el-button>
                  <el-button @click="resetFilter">重置</el-button>
                </el-form-item>
              </el-form>

              <!-- 病害列表 -->
              <el-table :data="diseaseList" stripe style="width: 100%">
                <el-table-column prop="id" label="ID" width="80" />
                <el-table-column prop="name" label="病害名称" width="150" />
                <el-table-column prop="diseaseType" label="病害类型" width="120" :formatter="formatDiseaseType" />
                <el-table-column prop="severity" label="病害等级" width="120" :formatter="formatSeverity" />
                <el-table-column prop="location" label="发生位置" width="200" />
                <el-table-column prop="discoveryTime" label="发现时间" width="180" />
                <el-table-column prop="status" label="状态" width="100" :formatter="formatStatus" />
                <el-table-column label="操作" width="200" fixed="right">
                  <template #default="scope">
                    <el-button size="small" type="primary" @click="viewDiseaseDetail(scope.row)">
                      <el-icon><View /></el-icon>查看详情
                    </el-button>
                    <el-button size="small" type="success" @click="startAssessment(scope.row)">
                      <el-icon><DataAnalysis /></el-icon>分析评估
                    </el-button>
                  </template>
                </el-table-column>
              </el-table>

              <!-- 分页 -->
              <div class="pagination-container">
                <el-pagination
                  v-model:current-page="pageInfo.currentPage"
                  v-model:page-size="pageInfo.pageSize"
                  :page-sizes="[10, 20, 30, 50]"
                  layout="total, sizes, prev, pager, next, jumper"
                  :total="pageInfo.total"
                  @size-change="handleSizeChange"
                  @current-change="handleCurrentChange"
                />
              </div>
            </div>
          </el-card>
        </el-tab-pane>

        <!-- 分析评估 -->
        <el-tab-pane label="分析评估" name="analysis-assessment">
          <el-card>
            <template #header>
              <div class="card-header">
                <span>分析评估</span>
                <el-button type="primary" @click="autoAssess" size="small">
                  <el-icon><DataAnalysis /></el-icon>自动评估
                </el-button>
              </div>
            </template>
            <div class="assessment-content">
              <!-- 当前选中病害信息 -->
              <div v-if="currentDisease" class="current-disease-info">
                <el-descriptions :column="2" border>
                  <el-descriptions-item label="病害名称">{{ currentDisease.name }}</el-descriptions-item>
                  <el-descriptions-item label="病害类型">{{ formatDiseaseType(currentDisease) }}</el-descriptions-item>
                  <el-descriptions-item label="当前等级">{{ formatSeverity(currentDisease) }}</el-descriptions-item>
                  <el-descriptions-item label="发生位置">{{ currentDisease.location }}</el-descriptions-item>
                </el-descriptions>
              </div>
              <div v-else class="no-selection">
                <el-empty description="请从病害列表中选择一个病害进行分析评估" />
              </div>

              <!-- 评估规则 -->
              <el-card v-if="currentDisease" shadow="hover" class="assessment-card">
                <template #header>
                  <div class="card-header">
                    <span>评估规则</span>
                  </div>
                </template>
                <el-table :data="assessmentRules" border style="width: 100%">
                  <el-table-column prop="name" label="规则名称" width="200" />
                  <el-table-column prop="description" label="规则描述" />
                  <el-table-column prop="score" label="分值" width="80" align="center" />
                  <el-table-column prop="status" label="状态" width="100" align="center">
                    <template #default="scope">
                      <el-tag :type="scope.row.status ? 'success' : 'danger'">
                        {{ scope.row.status ? '触发' : '未触发' }}
                      </el-tag>
                    </template>
                  </el-table-column>
                </el-table>
              </el-card>

              <!-- 评估结果 -->
              <el-card v-if="currentDisease && assessmentResult" shadow="hover" class="assessment-card">
                <template #header>
                  <div class="card-header">
                    <span>评估结果</span>
                  </div>
                </template>
                <div class="assessment-result">
                  <div class="result-score">
                    <h3>评估得分：{{ assessmentResult.totalScore }}</h3>
                    <div class="score-bar">
                      <el-progress :percentage="(assessmentResult.totalScore / 100) * 100" :color="getScoreColor(assessmentResult.totalScore)" />
                    </div>
                  </div>
                  <div class="result-level">
                    <h4>评估等级：<el-tag :type="getLevelColor(assessmentResult.assessedLevel)">{{ formatSeverity({ severity: assessmentResult.assessedLevel }) }}</el-tag></h4>
                  </div>
                  <div class="result-reasoning">
                    <h4>评估依据：</h4>
                    <ul>
                      <li v-for="reason in assessmentResult.reasoning" :key="reason" class="reason-item">{{ reason }}</li>
                    </ul>
                  </div>
                </div>
              </el-card>

              <!-- 操作按钮 -->
              <div v-if="currentDisease && assessmentResult" class="assessment-actions">
                <el-button type="primary" @click="confirmAssessment">
                  <el-icon><Check /></el-icon>确认评估结果
                </el-button>
                <el-button type="warning" @click="manualAdjustLevel">
                  <el-icon><Edit /></el-icon>手动调整等级
                </el-button>
              </div>
            </div>
          </el-card>
        </el-tab-pane>

        <!-- 处置方案生成 -->
        <el-tab-pane label="处置方案生成" name="solution-generation">
          <el-card>
            <template #header>
              <div class="card-header">
                <span>处置方案生成</span>
                <div class="header-actions">
                  <el-button type="primary" @click="saveSolution" size="small">
                    <el-icon><Document /></el-icon>保存方案
                  </el-button>
                  <el-button type="success" @click="previewSolution" size="small">
                    <el-icon><View /></el-icon>预览方案
                  </el-button>
                </div>
              </div>
            </template>
            <div class="solution-content">
              <!-- 当前选中病害信息 -->
              <div v-if="currentDisease" class="current-disease-info">
                <el-descriptions :column="2" border>
                  <el-descriptions-item label="病害名称">{{ currentDisease.name }}</el-descriptions-item>
                  <el-descriptions-item label="病害类型">{{ formatDiseaseType(currentDisease) }}</el-descriptions-item>
                  <el-descriptions-item label="病害等级">{{ formatSeverity(currentDisease) }}</el-descriptions-item>
                  <el-descriptions-item label="发生位置">{{ currentDisease.location }}</el-descriptions-item>
                </el-descriptions>
              </div>
              <div v-else class="no-selection">
                <el-empty description="请从病害列表中选择一个病害进行处置方案生成" />
              </div>

              <!-- 方案模板选择 -->
              <el-card v-if="currentDisease" shadow="hover" class="template-card">
                <template #header>
                  <div class="card-header">
                    <span>选择方案模板</span>
                  </div>
                </template>
                <el-row :gutter="20">
                  <el-col :span="8" v-for="template in solutionTemplates" :key="template.id">
                    <el-card :body-style="{ padding: '15px' }" @click="selectTemplate(template)">
                      <div class="template-item" :class="{ 'selected': selectedTemplate.id === template.id }">
                        <div class="template-icon">{{ template.icon }}</div>
                        <h4 class="template-title">{{ template.name }}</h4>
                        <p class="template-description">{{ template.description }}</p>
                      </div>
                    </el-card>
                  </el-col>
                </el-row>
              </el-card>

              <!-- 方案制定界面 -->
              <el-card v-if="currentDisease && selectedTemplate.id" shadow="hover" class="solution-form-card">
                <template #header>
                  <div class="card-header">
                    <span>方案内容编辑</span>
                  </div>
                </template>
                <el-form :model="currentSolution" label-width="120px">
                  <el-form-item label="方案名称">
                    <el-input v-model="currentSolution.name" placeholder="请输入方案名称" />
                  </el-form-item>
                  <el-form-item label="方案类型">
                    <el-select v-model="currentSolution.type" placeholder="请选择方案类型">
                      <el-option label="基础设施修复" value="infrastructure" />
                      <el-option label="环境治理" value="environment" />
                      <el-option label="应急处置" value="emergency" />
                      <el-option label="综合整治" value="comprehensive" />
                    </el-select>
                  </el-form-item>
                  <el-form-item label="方案描述">
                    <el-input
                      v-model="currentSolution.description"
                      type="textarea"
                      :rows="3"
                      placeholder="请输入方案描述"
                    />
                  </el-form-item>
                  <el-form-item label="处置措施">
                    <el-tree
                      v-model="currentSolution.measures"
                      :data="solutionMeasures"
                      show-checkbox
                      node-key="id"
                      check-strictly
                      default-expand-all
                    />
                  </el-form-item>
                  <el-form-item label="预计工期">
                    <el-input-number v-model="currentSolution.estimatedDuration" :min="1" :max="365" label="天" />
                  </el-form-item>
                  <el-form-item label="所需资源">
                    <el-select v-model="currentSolution.requiredResources" multiple placeholder="请选择所需资源">
                      <el-option label="人力" value="manpower" />
                      <el-option label="设备" value="equipment" />
                      <el-option label="物资" value="materials" />
                      <el-option label="资金" value="funds" />
                    </el-select>
                  </el-form-item>
                  <el-form-item label="注意事项">
                    <el-input
                      v-model="currentSolution.notices"
                      type="textarea"
                      :rows="4"
                      placeholder="请输入注意事项"
                    />
                  </el-form-item>
                </el-form>
              </el-card>
            </div>
          </el-card>
        </el-tab-pane>

        <!-- 任务派发 -->
        <el-tab-pane label="任务派发" name="task-dispatch">
          <el-card>
            <template #header>
              <div class="card-header">
                <span>任务派发</span>
                <div class="header-actions">
                  <el-button type="primary" @click="autoDispatch" size="small">
                    <el-icon><Refresh /></el-icon>自动派发
                  </el-button>
                  <el-button type="success" @click="confirmDispatch" size="small">
                    <el-icon><Check /></el-icon>确认派发
                  </el-button>
                </div>
              </div>
            </template>
            <div class="dispatch-content">
              <!-- 当前选中病害信息 -->
              <div v-if="currentDisease" class="current-disease-info">
                <el-descriptions :column="2" border>
                  <el-descriptions-item label="病害名称">{{ currentDisease.name }}</el-descriptions-item>
                  <el-descriptions-item label="病害等级">{{ formatSeverity(currentDisease) }}</el-descriptions-item>
                  <el-descriptions-item label="发生位置">{{ currentDisease.location }}</el-descriptions-item>
                  <el-descriptions-item label="方案名称" v-if="currentDisease.solution">{{ currentDisease.solution.name }}</el-descriptions-item>
                </el-descriptions>
              </div>
              <div v-else class="no-selection">
                <el-empty description="请从病害列表中选择一个病害进行任务派发" />
              </div>

              <!-- 任务列表 -->
              <el-card v-if="currentDisease" shadow="hover" class="task-list-card">
                <template #header>
                  <div class="card-header">
                    <span>任务列表</span>
                    <el-button type="warning" @click="addManualTask" size="small">
                      <el-icon><Plus /></el-icon>手动添加任务
                    </el-button>
                  </div>
                </template>
                <el-table :data="taskList" border style="width: 100%">
                  <el-table-column prop="id" label="任务ID" width="80" />
                  <el-table-column prop="name" label="任务名称" />
                  <el-table-column prop="description" label="任务描述" />
                  <el-table-column prop="assignee" label="负责人" width="120">
                    <template #default="scope">
                      <el-select v-model="scope.row.assignee" placeholder="选择负责人" size="small">
                        <el-option v-for="staff in staffList" :key="staff.id" :label="staff.name" :value="staff.id" />
                      </el-select>
                    </template>
                  </el-table-column>
                  <el-table-column prop="priority" label="优先级" width="100">
                    <template #default="scope">
                      <el-select v-model="scope.row.priority" placeholder="选择优先级" size="small">
                        <el-option label="低" value="low" />
                        <el-option label="中" value="medium" />
                        <el-option label="高" value="high" />
                        <el-option label="紧急" value="urgent" />
                      </el-select>
                    </template>
                  </el-table-column>
                  <el-table-column prop="deadline" label="截止时间" width="160">
                    <template #default="scope">
                      <el-date-picker
                        v-model="scope.row.deadline"
                        type="datetime"
                        placeholder="选择截止时间"
                        format="YYYY-MM-DD HH:mm"
                        value-format="YYYY-MM-DD HH:mm"
                        size="small"
                      />
                    </template>
                  </el-table-column>
                  <el-table-column label="操作" width="120" align="center">
                    <template #default="scope">
                      <el-button type="danger" size="small" @click="deleteTask(scope.row)">
                        <el-icon><Delete /></el-icon>删除
                      </el-button>
                    </template>
                  </el-table-column>
                </el-table>
              </el-card>

              <!-- 工作人员列表 -->
              <el-card v-if="currentDisease" shadow="hover" class="staff-list-card">
                <template #header>
                  <div class="card-header">
                    <span>工作人员信息</span>
                  </div>
                </template>
                <el-table :data="staffList" border style="width: 100%" size="small">
                  <el-table-column prop="id" label="ID" width="60" />
                  <el-table-column prop="name" label="姓名" />
                  <el-table-column prop="position" label="职位" />
                  <el-table-column prop="department" label="部门" />
                  <el-table-column prop="status" label="状态" width="80">
                    <template #default="scope">
                      <el-tag :type="scope.row.status === 'available' ? 'success' : 'warning'">
                        {{ scope.row.status === 'available' ? '空闲' : '忙碌' }}
                      </el-tag>
                    </template>
                  </el-table-column>
                  <el-table-column prop="skill" label="技能" />
                </el-table>
              </el-card>
            </div>
          </el-card>
        </el-tab-pane>

        <!-- 处置过程跟踪 -->
        <el-tab-pane label="处置过程跟踪" name="process-tracking">
          <el-card>
            <template #header>
              <div class="card-header">
                <span>处置过程跟踪</span>
                <div class="header-actions">
                  <el-button type="primary" @click="addProgressRecord" size="small">
                    <el-icon><Plus /></el-icon>添加记录
                  </el-button>
                </div>
              </div>
            </template>
            <div class="tracking-content">
              <!-- 当前选中病害信息 -->
              <div v-if="currentDisease" class="current-disease-info">
                <el-descriptions :column="2" border>
                  <el-descriptions-item label="病害名称">{{ currentDisease.name }}</el-descriptions-item>
                  <el-descriptions-item label="病害等级">{{ formatSeverity(currentDisease) }}</el-descriptions-item>
                  <el-descriptions-item label="发生位置">{{ currentDisease.location }}</el-descriptions-item>
                  <el-descriptions-item label="处置状态">{{ formatDisposalStatus(currentDisease) }}</el-descriptions-item>
                </el-descriptions>
              </div>
              <div v-else class="no-selection">
                <el-empty description="请从病害列表中选择一个病害进行处置过程跟踪" />
              </div>

              <!-- 处置进度 -->
              <el-card v-if="currentDisease" shadow="hover" class="progress-card">
                <template #header>
                  <div class="card-header">
                    <span>处置进度</span>
                  </div>
                </template>
                <div class="progress-content">
                  <el-steps :active="currentDisease.progress ? currentDisease.progress.currentStep : 0" finish-status="success" align-center>
                    <el-step title="任务派发" description="任务已派发" />
                    <el-step title="现场勘查" description="正在勘查" />
                    <el-step title="实施处置" description="正在处置" />
                    <el-step title="质量验收" description="待验收" />
                    <el-step title="完成" description="已完成" />
                  </el-steps>
                  <div class="progress-percentage">
                    <el-progress :percentage="currentDisease.progress ? currentDisease.progress.percentage : 0" :color="getProgressColor(currentDisease.progress ? currentDisease.progress.percentage : 0)" />
                  </div>
                </div>
              </el-card>

              <!-- 多媒体上传 -->
              <el-card v-if="currentDisease" shadow="hover" class="media-upload-card">
                <template #header>
                  <div class="card-header">
                    <span>多媒体资料</span>
                  </div>
                </template>
                <div class="media-content">
                  <el-upload
                    v-model:file-list="mediaFileList"
                    multiple
                    action="#"
                    :auto-upload="false"
                    list-type="picture-card"
                    :on-preview="handleMediaPreview"
                    :on-remove="handleMediaRemove"
                    :on-change="handleMediaChange"
                  >
                    <el-icon><Plus /></el-icon>
                    <template #tip>
                      <div class="el-upload__tip">
                        支持上传图片、视频、文档文件，单次最多上传10个文件
                      </div>
                    </template>
                  </el-upload>
                </div>
              </el-card>

              <!-- 处置记录 -->
              <el-card v-if="currentDisease" shadow="hover" class="record-card">
                <template #header>
                  <div class="card-header">
                    <span>处置记录</span>
                  </div>
                </template>
                <el-timeline>
                  <el-timeline-item
                    v-for="record in disposalRecords"
                    :key="record.id"
                    :timestamp="record.createTime"
                    :type="record.type || 'primary'"
                  >
                    <el-card>
                      <h4 class="record-title">{{ record.title }}</h4>
                      <p class="record-content">{{ record.content }}</p>
                      <div v-if="record.files && record.files.length > 0" class="record-files">
                        <el-upload-list
                          v-model:file-list="record.files"
                          list-type="picture"
                          :on-preview="handleMediaPreview"
                        />
                      </div>
                      <div class="record-meta">
                        <span class="record-operator">{{ record.operator }}</span>
                        <span class="record-status">
                          <el-tag :type="record.status === 'completed' ? 'success' : 'warning'">
                            {{ record.status === 'completed' ? '已完成' : '进行中' }}
                          </el-tag>
                        </span>
                      </div>
                    </el-card>
                  </el-timeline-item>
                </el-timeline>
              </el-card>
            </div>
          </el-card>
        </el-tab-pane>

        <!-- 结果归档 -->
        <el-tab-pane label="结果归档" name="result-archiving">
          <el-card>
            <template #header>
              <div class="card-header">
                <span>结果归档</span>
                <div class="header-actions">
                  <el-button type="primary" @click="generateReport" size="small">
                    <el-icon><Document /></el-icon>生成报告
                  </el-button>
                  <el-button type="success" @click="exportReport" size="small">
                    <el-icon><Download /></el-icon>导出报告
                  </el-button>
                </div>
              </div>
            </template>
            <div class="archiving-content">
              <!-- 报告生成 -->
              <el-card shadow="hover" class="report-card">
                <template #header>
                  <div class="card-header">
                    <span>标准化报告</span>
                  </div>
                </template>
                <div class="report-content">
                  <div v-if="currentDisease && currentDisease.status === 'completed'" class="report-body">
                    <h3 class="report-title">{{ currentDisease.name }}处置报告</h3>
                    <div class="report-info">
                      <el-descriptions :column="2" border>
                        <el-descriptions-item label="报告编号">{{ reportData.reportNo }}</el-descriptions-item>
                        <el-descriptions-item label="生成日期">{{ reportData.generateDate }}</el-descriptions-item>
                        <el-descriptions-item label="病害类型">{{ formatDiseaseType(currentDisease) }}</el-descriptions-item>
                        <el-descriptions-item label="病害等级">{{ formatSeverity(currentDisease) }}</el-descriptions-item>
                        <el-descriptions-item label="发生位置">{{ currentDisease.location }}</el-descriptions-item>
                        <el-descriptions-item label="处置状态">{{ formatDisposalStatus(currentDisease) }}</el-descriptions-item>
                        <el-descriptions-item label="开始时间" v-if="currentDisease.tasks">{{ currentDisease.tasks.assignedTime }}</el-descriptions-item>
                        <el-descriptions-item label="完成时间">{{ reportData.completeDate }}</el-descriptions-item>
                        <el-descriptions-item label="负责部门">{{ reportData.department }}</el-descriptions-item>
                        <el-descriptions-item label="负责人">{{ reportData.responsiblePerson }}</el-descriptions-item>
                      </el-descriptions>
                    </div>
                    
                    <div class="report-section">
                      <h4>处置过程概述</h4>
                      <p>{{ reportData.processOverview }}</p>
                    </div>
                    
                    <div class="report-section">
                      <h4>主要处置措施</h4>
                      <ul>
                        <li v-for="(measure, index) in reportData.measures" :key="index">{{ measure }}</li>
                      </ul>
                    </div>
                    
                    <div class="report-section">
                      <h4>处置结果评估</h4>
                      <p>{{ reportData.assessment }}</p>
                    </div>
                    
                    <div class="report-section">
                      <h4>建议与总结</h4>
                      <p>{{ reportData.summary }}</p>
                    </div>
                  </div>
                  <div v-else-if="currentDisease" class="no-report">
                    <el-empty description="该病害尚未完成处置，无法生成报告" />
                  </div>
                  <div v-else class="no-selection">
                    <el-empty description="请从病害列表中选择一个病害" />
                  </div>
                </div>
              </el-card>

              <!-- 统计分析 -->
              <el-card shadow="hover" class="statistics-card">
                <template #header>
                  <div class="card-header">
                    <span>统计分析报表</span>
                    <el-select v-model="statisticsType" placeholder="选择统计类型" size="small">
                      <el-option label="病害类型统计" value="diseaseType" />
                      <el-option label="病害等级统计" value="severity" />
                      <el-option label="处置状态统计" value="status" />
                      <el-option label="部门处置统计" value="department" />
                    </el-select>
                  </div>
                </template>
                <div class="statistics-content">
                  <div id="statistics-chart" ref="chartRef" style="width: 100%; height: 400px;"></div>
                </div>
              </el-card>
            </div>
          </el-card>
        </el-tab-pane>
      </el-tabs>
    </div>

    <!-- 新增病害对话框 -->
    <el-dialog v-model="addDiseaseModalVisible" title="新增病害" width="60%">
      <el-form :model="addDiseaseForm" :rules="addDiseaseRules" ref="addDiseaseFormRef" label-width="120px">
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="病害名称" prop="name">
              <el-input v-model="addDiseaseForm.name" placeholder="请输入病害名称" />
            </el-form-item>
            <el-form-item label="病害类型" prop="diseaseType">
              <el-select v-model="addDiseaseForm.diseaseType" placeholder="请选择病害类型">
                <el-option label="基础设施损坏" value="infrastructure" />
                <el-option label="环境灾害" value="environment" />
                <el-option label="生物病害" value="biological" />
                <el-option label="其他" value="other" />
              </el-select>
            </el-form-item>
            <el-form-item label="病害等级" prop="severity">
              <el-select v-model="addDiseaseForm.severity" placeholder="请选择病害等级">
                <el-option label="轻微" value="minor" />
                <el-option label="一般" value="moderate" />
                <el-option label="严重" value="severe" />
                <el-option label="特别严重" value="critical" />
              </el-select>
            </el-form-item>
            <el-form-item label="发生位置" prop="location">
              <el-input v-model="addDiseaseForm.location" placeholder="请输入发生位置" />
            </el-form-item>
            <el-form-item label="发现时间" prop="discoveryTime">
              <el-date-picker
                v-model="addDiseaseForm.discoveryTime"
                type="datetime"
                placeholder="请选择发现时间"
                format="YYYY-MM-DD HH:mm"
                value-format="YYYY-MM-DD HH:mm"
              />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="报告人" prop="reportedBy">
              <el-input v-model="addDiseaseForm.reportedBy" placeholder="请输入报告人" />
            </el-form-item>
            <el-form-item label="报告时间" prop="reportTime">
              <el-date-picker
                v-model="addDiseaseForm.reportTime"
                type="datetime"
                placeholder="请选择报告时间"
                format="YYYY-MM-DD HH:mm"
                value-format="YYYY-MM-DD HH:mm"
              />
            </el-form-item>
            <el-form-item label="病害描述" prop="description">
              <el-input
                v-model="addDiseaseForm.description"
                type="textarea"
                :rows="4"
                placeholder="请输入病害详细描述"
              />
            </el-form-item>
            <el-form-item label="相关文件">
              <el-upload
                v-model:file-list="uploadFileList"
                multiple
                action="#"
                :auto-upload="false"
                list-type="picture-card"
                :on-preview="handlePreview"
                :on-remove="handleRemove"
              >
                <el-icon><Plus /></el-icon>
                <template #tip>
                  <div class="el-upload__tip">
                    支持上传图片、视频文件，单次最多上传5个文件
                  </div>
                </template>
              </el-upload>
            </el-form-item>
          </el-col>
        </el-row>
      </el-form>
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="addDiseaseModalVisible = false">取消</el-button>
          <el-button type="primary" @click="submitAddDisease">确定</el-button>
        </span>
      </template>
    </el-dialog>

    <!-- 病害详情对话框 -->
    <el-dialog v-model="diseaseDetailModalVisible" title="病害详情" width="70%">
      <div v-if="currentDisease" class="disease-detail">
        <el-descriptions :column="2" border>
          <el-descriptions-item label="病害名称">{{ currentDisease.name }}</el-descriptions-item>
          <el-descriptions-item label="病害类型">{{ formatDiseaseType(currentDisease) }}</el-descriptions-item>
          <el-descriptions-item label="病害等级">{{ formatSeverity(currentDisease) }}</el-descriptions-item>
          <el-descriptions-item label="状态">{{ formatStatus(currentDisease) }}</el-descriptions-item>
          <el-descriptions-item label="发生位置">{{ currentDisease.location }}</el-descriptions-item>
          <el-descriptions-item label="发现时间">{{ currentDisease.discoveryTime }}</el-descriptions-item>
          <el-descriptions-item label="报告人">{{ currentDisease.reportedBy }}</el-descriptions-item>
          <el-descriptions-item label="报告时间">{{ currentDisease.reportTime }}</el-descriptions-item>
          <el-descriptions-item label="病害描述" :span="2">{{ currentDisease.description }}</el-descriptions-item>
          <el-descriptions-item label="相关文件" :span="2">
            <div v-if="currentDisease.files && currentDisease.files.length > 0" class="detail-file-list">
              <el-upload-list
                v-model:file-list="currentDisease.files"
                list-type="picture-card"
                :on-preview="handlePreview"
                :on-remove="handleRemove"
              />
            </div>
            <div v-else class="empty-files">
              <el-empty description="暂无相关文件" />
            </div>
          </el-descriptions-item>
        </el-descriptions>

        <!-- 操作按钮 -->
        <div class="detail-actions">
          <el-button type="primary" @click="startAssessment(currentDisease)">
            <el-icon><DataAnalysis /></el-icon>分析评估
          </el-button>
          <el-button type="success" @click="startDisposal(currentDisease)">
            <el-icon><Edit /></el-icon>生成处置方案
          </el-button>
          <el-button type="warning" @click="assignTask(currentDisease)">
            <el-icon><User /></el-icon>任务派发
          </el-button>
          <el-button type="danger" @click="deleteDisease(currentDisease)">
            <el-icon><Delete /></el-icon>删除
          </el-button>
        </div>
      </div>
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="diseaseDetailModalVisible = false">关闭</el-button>
        </span>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, watch } from 'vue'
import { ElMessage, ElMessageBox, ElEmpty } from 'element-plus'
import * as echarts from 'echarts'
import { Refresh, Plus, Download, Warning, Loading, Check, Document, View, DataAnalysis } from '@element-plus/icons-vue'

// 页面状态
const activeTab = ref('information-collection')

// 统计数据
const totalDiseases = ref(0)
const processingDiseases = ref(0)
const completedDiseases = ref(0)
const archivedDiseases = ref(0)

// 筛选条件
const filterForm = reactive({
  diseaseType: '',
  severity: '',
  status: ''
})

// 分页信息
const pageInfo = reactive({
  currentPage: 1,
  pageSize: 10,
  total: 0
})

// 病害列表
const diseaseList = ref([])

// 对话框状态
const addDiseaseModalVisible = ref(false)
const diseaseDetailModalVisible = ref(false)
const currentDisease = ref(null)

// 新增病害表单
const addDiseaseForm = reactive({
  name: '',
  diseaseType: '',
  severity: '',
  location: '',
  discoveryTime: '',
  reportedBy: '',
  reportTime: '',
  description: '',
  status: 'pending'
})

// 表单验证规则
const addDiseaseRules = reactive({
  name: [{ required: true, message: '请输入病害名称', trigger: 'blur' }],
  diseaseType: [{ required: true, message: '请选择病害类型', trigger: 'change' }],
  severity: [{ required: true, message: '请选择病害等级', trigger: 'change' }],
  location: [{ required: true, message: '请输入发生位置', trigger: 'blur' }],
  discoveryTime: [{ required: true, message: '请选择发现时间', trigger: 'change' }],
  reportedBy: [{ required: true, message: '请输入报告人', trigger: 'blur' }],
  reportTime: [{ required: true, message: '请选择报告时间', trigger: 'change' }],
  description: [{ required: true, message: '请输入病害描述', trigger: 'blur' }]
})

// 表单引用
const addDiseaseFormRef = ref(null)

// 文件上传列表
const uploadFileList = ref([])

// 初始化
onMounted(() => {
  initData()
})

// 初始化数据
const initData = () => {
  // 模拟统计数据
  totalDiseases.value = 25
  processingDiseases.value = 12
  completedDiseases.value = 8
  archivedDiseases.value = 5

  // 模拟病害列表数据
  const mockDiseases = []
  for (let i = 1; i <= 25; i++) {
    mockDiseases.push({
      id: i,
      name: `病害记录 ${i}`,
      diseaseType: ['infrastructure', 'environment', 'biological', 'other'][Math.floor(Math.random() * 4)],
      severity: ['minor', 'moderate', 'severe', 'critical'][Math.floor(Math.random() * 4)],
      location: `位置 ${i}`,
      discoveryTime: new Date(Date.now() - Math.floor(Math.random() * 30 * 24 * 60 * 60 * 1000)).toISOString().slice(0, 19).replace('T', ' '),
      status: ['pending', 'processing', 'completed', 'archived'][Math.floor(Math.random() * 4)],
      description: `这是病害记录 ${i} 的详细描述`,
      reportedBy: `报告人 ${i}`,
      reportTime: new Date(Date.now() - Math.floor(Math.random() * 30 * 24 * 60 * 60 * 1000)).toISOString().slice(0, 19).replace('T', ' ')
    })
  }
  diseaseList.value = mockDiseases
  pageInfo.total = mockDiseases.length
}

// 刷新数据
const refreshData = () => {
  ElMessage.info('正在刷新数据...')
  initData()
  ElMessage.success('数据刷新成功')
}

// 导出数据
const exportData = () => {
  ElMessage.info('正在导出数据...')
  // 这里可以添加实际的导出逻辑
}

// 查询病害
const queryDiseases = () => {
  ElMessage.info('正在查询病害...')
  // 这里可以添加实际的查询逻辑
}

// 重置筛选条件
const resetFilter = () => {
  filterForm.diseaseType = ''
  filterForm.severity = ''
  filterForm.status = ''
}

// 分页处理
const handleSizeChange = (size) => {
  pageInfo.pageSize = size
  pageInfo.currentPage = 1
  // 这里可以添加实际的分页查询逻辑
}

const handleCurrentChange = (current) => {
  pageInfo.currentPage = current
  // 这里可以添加实际的分页查询逻辑
}

// 格式化病害类型
const formatDiseaseType = (row) => {
  const typeMap = {
    'infrastructure': '基础设施损坏',
    'environment': '环境灾害',
    'biological': '生物病害',
    'other': '其他'
  }
  return typeMap[row.diseaseType] || '未知'
}

// 格式化病害等级
const formatSeverity = (row) => {
  const severityMap = {
    'minor': '轻微',
    'moderate': '一般',
    'severe': '严重',
    'critical': '特别严重'
  }
  return severityMap[row.severity] || '未知'
}

// 格式化状态
const formatStatus = (row) => {
  const statusMap = {
    'pending': '待处置',
    'processing': '处置中',
    'completed': '已完成',
    'archived': '已归档'
  }
  return statusMap[row.status] || '未知'
}

// 打开新增病害对话框
const openAddDiseaseModal = () => {
  // 重置表单
  if (addDiseaseFormRef.value) {
    addDiseaseFormRef.value.resetFields()
  }
  // 清空文件列表
  uploadFileList.value = []
  // 设置默认值
  addDiseaseForm.status = 'pending'
  addDiseaseForm.reportTime = new Date().toISOString().slice(0, 19).replace('T', ' ')
  addDiseaseModalVisible.value = true
}

// 提交新增病害
const submitAddDisease = () => {
  addDiseaseFormRef.value.validate((valid) => {
    if (valid) {
      // 模拟提交数据
      const newDisease = {
        id: Date.now(),
        ...addDiseaseForm,
        files: uploadFileList.value
      }

      // 添加到病害列表
      diseaseList.value.unshift(newDisease)
      pageInfo.total++

      // 更新统计数据
      totalDiseases.value++

      ElMessage.success('新增病害成功')
      addDiseaseModalVisible.value = false
      refreshData() // 刷新数据以更新统计
    } else {
      return false
    }
  })
}

// 文件预览
const handlePreview = (uploadFile) => {
  ElMessage.info(`预览文件: ${uploadFile.name}`)
  // 实际项目中可以打开文件预览窗口
}

// 文件移除
const handleRemove = (uploadFile, uploadFiles) => {
  ElMessage.info(`移除文件: ${uploadFile.name}`)
  // 实际项目中可以调用后端API删除文件
}

// 评估规则数据
const assessmentRules = ref([
  {
    id: 1,
    name: '基础设施损坏程度',
    description: '评估基础设施的损坏范围和程度',
    score: 30,
    status: false
  },
  {
    id: 2,
    name: '环境影响范围',
    description: '评估病害对周围环境的影响范围',
    score: 25,
    status: false
  },
  {
    id: 3,
    name: '人员安全风险',
    description: '评估病害对人员安全的威胁程度',
    score: 25,
    status: false
  },
  {
    id: 4,
    name: '经济损失预估',
    description: '评估病害可能造成的经济损失',
    score: 15,
    status: false
  },
  {
    id: 5,
    name: '应急响应难度',
    description: '评估病害处置的难易程度',
    score: 5,
    status: false
  }
])

// 评估结果
const assessmentResult = ref(null)

// 自动评估
const autoAssess = () => {
  if (!currentDisease) {
    ElMessage.warning('请先选择一个病害进行评估')
    return
  }

  // 模拟评估过程
  ElMessage.info('正在进行自动评估...')
  
  setTimeout(() => {
    // 随机触发一些规则
    const triggeredRules = assessmentRules.value.map(rule => {
      return { ...rule, status: Math.random() > 0.3 }
    })
    
    // 计算总分
    const totalScore = triggeredRules.reduce((sum, rule) => sum + (rule.status ? rule.score : 0), 0)
    
    // 确定等级
    let assessedLevel = 'minor'
    if (totalScore >= 90) {
      assessedLevel = 'critical'
    } else if (totalScore >= 70) {
      assessedLevel = 'severe'
    } else if (totalScore >= 40) {
      assessedLevel = 'moderate'
    }
    
    // 生成评估依据
    const reasoning = triggeredRules
      .filter(rule => rule.status)
      .map(rule => `${rule.name} (${rule.score}分)`)
    
    // 设置评估结果
    assessmentResult.value = {
      totalScore,
      assessedLevel,
      reasoning,
      rules: triggeredRules,
      assessmentTime: new Date().toISOString().slice(0, 19).replace('T', ' ')
    }
    
    // 更新规则状态
    assessmentRules.value = triggeredRules
    
    ElMessage.success('自动评估完成')
  }, 1500)
}

// 根据分数获取进度条颜色
const getScoreColor = (score) => {
  if (score >= 90) {
    return '#f56c6c' // 红色
  } else if (score >= 70) {
    return '#e6a23c' // 橙色
  } else if (score >= 40) {
    return '#409eff' // 蓝色
  } else {
    return '#67c23a' // 绿色
  }
}

// 根据等级获取标签颜色
const getLevelColor = (level) => {
  const colorMap = {
    minor: 'success',
    moderate: 'primary',
    severe: 'warning',
    critical: 'danger'
  }
  return colorMap[level] || 'info'
}

// 确认评估结果
const confirmAssessment = () => {
  if (!currentDisease || !assessmentResult) {
    return
  }
  
  // 更新病害等级
  currentDisease.severity = assessmentResult.value.assessedLevel
  
  // 更新病害列表中的对应记录
  const index = diseaseList.value.findIndex(item => item.id === currentDisease.id)
  if (index > -1) {
    diseaseList.value[index].severity = assessmentResult.value.assessedLevel
  }
  
  ElMessage.success('评估结果已确认并更新')
}

// 手动调整等级
const manualAdjustLevel = () => {
  if (!currentDisease) {
    return
  }
  
  ElMessageBox.prompt('请选择新的病害等级', '手动调整等级', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    inputType: 'select',
    inputValue: currentDisease.severity,
    inputOptions: [
      { text: '轻微', value: 'minor' },
      { text: '一般', value: 'moderate' },
      { text: '严重', value: 'severe' },
      { text: '特别严重', value: 'critical' }
    ]
  }).then(({ value }) => {
    // 更新病害等级
    currentDisease.severity = value
    
    // 更新病害列表中的对应记录
    const index = diseaseList.value.findIndex(item => item.id === currentDisease.id)
    if (index > -1) {
      diseaseList.value[index].severity = value
    }
    
    ElMessage.success(`病害等级已调整为：${formatSeverity({ severity: value })}`)
  }).catch(() => {
    // 取消操作
  })
}

// 处置方案模板数据
const solutionTemplates = ref([
  {
    id: 1,
    name: '基础设施修复模板',
    description: '适用于道路、桥梁等基础设施损坏的修复方案',
    icon: '🏗️',
    type: 'infrastructure',
    defaultMeasures: [1, 2, 5, 8]
  },
  {
    id: 2,
    name: '环境治理模板',
    description: '适用于环境污染、生态破坏等环境灾害的治理方案',
    icon: '🌱',
    type: 'environment',
    defaultMeasures: [3, 6, 9, 10]
  },
  {
    id: 3,
    name: '应急处置模板',
    description: '适用于突发灾害的紧急处置方案',
    icon: '🚨',
    type: 'emergency',
    defaultMeasures: [4, 7, 11, 12]
  },
  {
    id: 4,
    name: '综合整治模板',
    description: '适用于复杂病害的综合整治方案',
    icon: '🔧',
    type: 'comprehensive',
    defaultMeasures: [1, 3, 5, 7, 9, 11]
  }
])

// 选中的模板
const selectedTemplate = ref({
  id: 0,
  name: '',
  description: '',
  icon: '',
  type: '',
  defaultMeasures: []
})

// 方案措施数据
const solutionMeasures = ref([
  {
    id: 1,
    label: '现场勘查',
    children: [
      { id: 101, label: '病害现状拍照录像' },
      { id: 102, label: '损坏程度测量' },
      { id: 103, label: '影响范围评估' }
    ]
  },
  {
    id: 2,
    label: '临时防护',
    children: [
      { id: 201, label: '设置警示标志' },
      { id: 202, label: '临时加固措施' },
      { id: 203, label: '交通疏导' }
    ]
  },
  {
    id: 3,
    label: '环境监测',
    children: [
      { id: 301, label: '污染物浓度检测' },
      { id: 302, label: '水质/空气质量监测' },
      { id: 303, label: '生态影响评估' }
    ]
  },
  {
    id: 4,
    label: '紧急处置',
    children: [
      { id: 401, label: '人员疏散' },
      { id: 402, label: '现场隔离' },
      { id: 403, label: '应急物资调配' }
    ]
  },
  {
    id: 5,
    label: '修复施工',
    children: [
      { id: 501, label: '损坏部位拆除' },
      { id: 502, label: '新材料替换' },
      { id: 503, label: '结构加固' }
    ]
  },
  {
    id: 6,
    label: '环境治理',
    children: [
      { id: 601, label: '污染物清理' },
      { id: 602, label: '生态修复' },
      { id: 603, label: '环境恢复监测' }
    ]
  },
  {
    id: 7,
    label: '医疗救援',
    children: [
      { id: 701, label: '伤员救治' },
      { id: 702, label: '疫情防控' },
      { id: 703, label: '卫生消毒' }
    ]
  },
  {
    id: 8,
    label: '质量验收',
    children: [
      { id: 801, label: '修复质量检测' },
      { id: 802, label: '验收报告编制' },
      { id: 803, label: '交付使用' }
    ]
  },
  {
    id: 9,
    label: '长期监测',
    children: [
      { id: 901, label: '定期检查计划' },
      { id: 902, label: '监测数据记录' },
      { id: 903, label: '异常情况预警' }
    ]
  },
  {
    id: 10,
    label: '环境恢复',
    children: [
      { id: 1001, label: '植被恢复' },
      { id: 1002, label: '水土保持' },
      { id: 1003, label: '生物多样性恢复' }
    ]
  },
  {
    id: 11,
    label: '应急演练',
    children: [
      { id: 1101, label: '预案演练' },
      { id: 1102, label: '人员培训' },
      { id: 1103, label: '效果评估' }
    ]
  },
  {
    id: 12,
    label: '信息发布',
    children: [
      { id: 1201, label: '公众信息通报' },
      { id: 1202, label: '媒体沟通' },
      { id: 1203, label: '舆情监测' }
    ]
  }
])

// 当前方案
const currentSolution = ref({
  id: 0,
  name: '',
  type: '',
  description: '',
  measures: [],
  estimatedDuration: 7,
  requiredResources: [],
  notices: '',
  diseaseId: 0,
  status: 'draft',
  createTime: ''
})

// 选择模板
const selectTemplate = (template) => {
  selectedTemplate.value = template
  
  // 应用模板
  currentSolution.value = {
    id: Date.now(),
    name: `${currentDisease.name}处置方案`,
    type: template.type,
    description: `基于${template.name}生成的处置方案`,
    measures: [...template.defaultMeasures],
    estimatedDuration: 7,
    requiredResources: [],
    notices: '',
    diseaseId: currentDisease.id,
    status: 'draft',
    createTime: new Date().toISOString().slice(0, 19).replace('T', ' ')
  }
  
  ElMessage.success(`已选择${template.name}`)
}

// 保存方案
const saveSolution = () => {
  if (!currentSolution.value.name || !currentSolution.value.description) {
    ElMessage.warning('请填写方案名称和描述')
    return
  }
  
  if (currentSolution.value.measures.length === 0) {
    ElMessage.warning('请至少选择一项处置措施')
    return
  }
  
  // 模拟保存过程
  ElMessage.info('正在保存方案...')
  
  setTimeout(() => {
    // 更新病害的方案信息
    if (currentDisease) {
      currentDisease.solution = {
        id: currentSolution.value.id,
        name: currentSolution.value.name,
        type: currentSolution.value.type,
        status: 'saved',
        saveTime: new Date().toISOString().slice(0, 19).replace('T', ' ')
      }
      
      // 更新病害列表中的对应记录
      const index = diseaseList.value.findIndex(item => item.id === currentDisease.id)
      if (index > -1) {
        diseaseList.value[index].solution = currentDisease.solution
      }
      
      currentSolution.value.status = 'saved'
    }
    
    ElMessage.success('方案保存成功')
  }, 1000)
}

// 预览方案
const previewSolution = () => {
  if (!currentSolution.value.name || currentSolution.value.measures.length === 0) {
    ElMessage.warning('请先完善方案内容')
    return
  }
  
  ElMessage.info('正在生成方案预览...')
  
  setTimeout(() => {
    // 模拟预览过程
    ElMessageBox.alert(`<h3>${currentSolution.value.name}</h3>
<p>方案类型：${currentSolution.value.type}</p>
<p>方案描述：${currentSolution.value.description}</p>
<p>预计工期：${currentSolution.value.estimatedDuration}天</p>
<p>所需资源：${currentSolution.value.requiredResources.join(', ') || '无'}</p>
<h4>处置措施：</h4>
<ul>${currentSolution.value.measures.map(id => {
      const measure = findMeasureById(id, solutionMeasures.value)
      return `<li>${measure ? measure.label : `措施${id}`}</li>`
    }).join('')}</ul>
<p>注意事项：${currentSolution.value.notices}</p>`, '方案预览', {
      dangerouslyUseHTMLString: true,
      confirmButtonText: '关闭'
    })
  }, 1000)
}

// 根据ID查找措施
const findMeasureById = (id, measures) => {
  for (const measure of measures) {
    if (measure.id === id) {
      return measure
    }
    if (measure.children && measure.children.length > 0) {
      const found = findMeasureById(id, measure.children)
      if (found) {
        return found
      }
    }
  }
  return null
}

// 工作人员列表数据
const staffList = ref([
  { id: 101, name: '张三', position: '工程师', department: '工程维护部', status: 'available', skill: '道路修复' },
  { id: 102, name: '李四', position: '技术员', department: '工程维护部', status: 'available', skill: '桥梁检测' },
  { id: 103, name: '王五', position: '环境专家', department: '环境治理部', status: 'available', skill: '环境污染治理' },
  { id: 104, name: '赵六', position: '项目经理', department: '应急指挥中心', status: 'busy', skill: '项目管理' },
  { id: 105, name: '钱七', position: '设备操作员', department: '工程维护部', status: 'available', skill: '设备操作' },
  { id: 106, name: '孙八', position: '安全员', department: '安全监管部', status: 'available', skill: '安全评估' },
  { id: 107, name: '周九', position: '技术员', department: '环境治理部', status: 'busy', skill: '生态修复' },
  { id: 108, name: '吴十', position: '工程师', department: '工程维护部', status: 'available', skill: '结构加固' }
])

// 任务列表数据
const taskList = ref([])

// 自动派发任务
const autoDispatch = () => {
  if (!currentDisease) {
    ElMessage.warning('请先选择一个病害进行任务派发')
    return
  }

  ElMessage.info('正在进行任务自动派发...')
  
  setTimeout(() => {
    // 根据病害类型和方案自动生成任务
    let tasks = []
    
    // 模拟任务生成逻辑
    if (currentDisease.solution) {
      // 根据方案类型生成不同的任务
      if (currentDisease.solution.type === 'infrastructure') {
        tasks = [
          {
            id: Date.now() + 1,
            name: '现场勘查',
            description: '对病害现场进行详细勘查，记录损坏情况',
            assignee: staffList.value.find(s => s.status === 'available' && s.skill.includes('检测'))?.id || '',
            priority: 'high',
            deadline: new Date(Date.now() + 24 * 60 * 60 * 1000).toISOString().slice(0, 19).replace('T', ' '),
            status: 'pending'
          },
          {
            id: Date.now() + 2,
            name: '制定修复方案',
            description: '根据勘查结果制定详细的修复方案',
            assignee: staffList.value.find(s => s.status === 'available' && s.skill.includes('修复'))?.id || '',
            priority: 'high',
            deadline: new Date(Date.now() + 48 * 60 * 60 * 1000).toISOString().slice(0, 19).replace('T', ' '),
            status: 'pending'
          },
          {
            id: Date.now() + 3,
            name: '修复施工',
            description: '按照方案进行病害修复施工',
            assignee: staffList.value.find(s => s.status === 'available' && s.skill.includes('施工'))?.id || '',
            priority: 'urgent',
            deadline: new Date(Date.now() + 168 * 60 * 60 * 1000).toISOString().slice(0, 19).replace('T', ' '),
            status: 'pending'
          },
          {
            id: Date.now() + 4,
            name: '质量验收',
            description: '对修复结果进行质量验收',
            assignee: staffList.value.find(s => s.status === 'available' && s.skill.includes('评估'))?.id || '',
            priority: 'medium',
            deadline: new Date(Date.now() + 192 * 60 * 60 * 1000).toISOString().slice(0, 19).replace('T', ' '),
            status: 'pending'
          }
        ]
      } else if (currentDisease.solution.type === 'environment') {
        tasks = [
          {
            id: Date.now() + 1,
            name: '环境监测',
            description: '对污染现场进行环境监测',
            assignee: staffList.value.find(s => s.status === 'available' && s.skill.includes('治理'))?.id || '',
            priority: 'high',
            deadline: new Date(Date.now() + 24 * 60 * 60 * 1000).toISOString().slice(0, 19).replace('T', ' '),
            status: 'pending'
          },
          {
            id: Date.now() + 2,
            name: '污染物清理',
            description: '清理现场污染物',
            assignee: staffList.value.find(s => s.status === 'available' && s.skill.includes('治理'))?.id || '',
            priority: 'urgent',
            deadline: new Date(Date.now() + 72 * 60 * 60 * 1000).toISOString().slice(0, 19).replace('T', ' '),
            status: 'pending'
          },
          {
            id: Date.now() + 3,
            name: '生态修复',
            description: '对受损生态进行修复',
            assignee: staffList.value.find(s => s.status === 'available' && s.skill.includes('修复'))?.id || '',
            priority: 'medium',
            deadline: new Date(Date.now() + 240 * 60 * 60 * 1000).toISOString().slice(0, 19).replace('T', ' '),
            status: 'pending'
          }
        ]
      }
    } else {
      // 没有方案时生成基础任务
      tasks = [
        {
          id: Date.now() + 1,
          name: '现场勘查',
          description: '对病害现场进行详细勘查',
          assignee: '',
          priority: 'high',
          deadline: '',
          status: 'pending'
        },
        {
          id: Date.now() + 2,
          name: '制定处置方案',
          description: '根据勘查结果制定处置方案',
          assignee: '',
          priority: 'high',
          deadline: '',
          status: 'pending'
        },
        {
          id: Date.now() + 3,
          name: '实施处置',
          description: '按照方案实施处置措施',
          assignee: '',
          priority: 'urgent',
          deadline: '',
          status: 'pending'
        }
      ]
    }
    
    // 设置任务列表
    taskList.value = tasks
    
    ElMessage.success('任务自动派发完成')
  }, 1500)
}

// 手动添加任务
const addManualTask = () => {
  const newTask = {
    id: Date.now(),
    name: '新任务',
    description: '请输入任务描述',
    assignee: '',
    priority: 'medium',
    deadline: '',
    status: 'pending'
  }
  
  taskList.value.push(newTask)
}

// 删除任务
const deleteTask = (task) => {
  const index = taskList.value.findIndex(t => t.id === task.id)
  if (index > -1) {
    taskList.value.splice(index, 1)
    ElMessage.success('任务已删除')
  }
}

// 确认派发任务
const confirmDispatch = () => {
  if (taskList.value.length === 0) {
    ElMessage.warning('请先生成或添加任务')
    return
  }
  
  // 检查是否所有任务都已分配负责人
  const unassignedTasks = taskList.value.filter(task => !task.assignee)
  if (unassignedTasks.length > 0) {
    ElMessage.warning(`还有${unassignedTasks.length}个任务未分配负责人`)
    return
  }
  
  // 检查是否所有任务都已设置截止时间
  const undatedTasks = taskList.value.filter(task => !task.deadline)
  if (undatedTasks.length > 0) {
    ElMessage.warning(`还有${undatedTasks.length}个任务未设置截止时间`)
    return
  }
  
  ElMessage.info('正在确认任务派发...')
  
  setTimeout(() => {
    // 更新任务状态为已派发
    taskList.value.forEach(task => {
      task.status = 'assigned'
      
      // 更新工作人员状态为忙碌
      const staffIndex = staffList.value.findIndex(s => s.id === task.assignee)
      if (staffIndex > -1) {
        staffList.value[staffIndex].status = 'busy'
      }
    })
    
    // 更新病害的任务状态
    if (currentDisease) {
      currentDisease.tasks = {
        count: taskList.value.length,
        assignedTime: new Date().toISOString().slice(0, 19).replace('T', ' '),
        status: 'assigned'
      }
      
      // 初始化进度信息
      currentDisease.progress = {
        currentStep: 1,
        percentage: 20
      }
      
      // 更新病害列表中的对应记录
      const index = diseaseList.value.findIndex(item => item.id === currentDisease.id)
      if (index > -1) {
        diseaseList.value[index].tasks = currentDisease.tasks
        diseaseList.value[index].progress = currentDisease.progress
      }
    }
    
    ElMessage.success('任务派发完成')
  }, 1000)
}

// 多媒体文件列表
const mediaFileList = ref([])

// 处置记录
const disposalRecords = ref([])

// 格式化处置状态
const formatDisposalStatus = (disease) => {
  if (!disease || !disease.tasks) {
    return '未派发'
  }
  
  if (disease.status === 'completed') {
    return '已完成'
  } else if (disease.status === 'processing') {
    return '处理中'
  } else if (disease.tasks.status === 'assigned') {
    return '已派发'
  }
  
  return '未处理'
}

// 根据进度获取颜色
const getProgressColor = (percentage) => {
  if (percentage >= 90) {
    return '#67c23a' // 绿色
  } else if (percentage >= 70) {
    return '#e6a23c' // 橙色
  } else if (percentage >= 40) {
    return '#409eff' // 蓝色
  } else {
    return '#f56c6c' // 红色
  }
}

// 添加进度记录
const addProgressRecord = () => {
  if (!currentDisease) {
    ElMessage.warning('请先选择一个病害')
    return
  }
  
  // 弹出对话框让用户输入记录
  ElMessageBox.prompt('请输入处置记录', '添加处置记录', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    inputType: 'textarea',
    inputPlaceholder: '请输入处置进展、遇到的问题、解决措施等',
    inputRows: 4
  }).then(({ value }) => {
    if (!value.trim()) {
      ElMessage.warning('请输入记录内容')
      return
    }
    
    // 创建新记录
    const newRecord = {
      id: Date.now(),
      title: `${currentDisease.name}处置记录`,
      content: value.trim(),
      createTime: new Date().toISOString().slice(0, 19).replace('T', ' '),
      operator: '系统管理员',
      type: 'success',
      status: 'processing',
      files: [...mediaFileList.value]
    }
    
    // 添加到记录列表
    disposalRecords.value.unshift(newRecord)
    
    // 更新进度
    if (currentDisease.progress) {
      // 模拟进度更新逻辑
      if (currentDisease.progress.currentStep < 4) {
        currentDisease.progress.currentStep += 1
        currentDisease.progress.percentage += 20
      }
      
      // 如果进度达到100%，更新状态为已完成
      if (currentDisease.progress.percentage >= 100) {
        currentDisease.status = 'completed'
      } else {
        currentDisease.status = 'processing'
      }
      
      // 更新病害列表中的对应记录
      const index = diseaseList.value.findIndex(item => item.id === currentDisease.id)
      if (index > -1) {
        diseaseList.value[index].progress = currentDisease.progress
        diseaseList.value[index].status = currentDisease.status
      }
    }
    
    // 清空已上传的媒体文件列表
    mediaFileList.value = []
    
    ElMessage.success('处置记录已添加')
  }).catch(() => {
    // 取消操作
  })
}

// 预览多媒体文件
const handleMediaPreview = (uploadFile) => {
  ElMessage.info(`预览文件: ${uploadFile.name}`)
  // 实际项目中可以打开文件预览窗口
}

// 移除多媒体文件
const handleMediaRemove = (uploadFile, uploadFiles) => {
  ElMessage.info(`移除文件: ${uploadFile.name}`)
  // 实际项目中可以调用后端API删除文件
}

// 多媒体文件变化处理
const handleMediaChange = (uploadFile, uploadFiles) => {
  // 实际项目中可以处理文件上传逻辑
  ElMessage.info(`文件 ${uploadFile.name} 已添加`)
}

// 报告数据
const reportData = reactive({
  reportNo: `RPT-${Date.now()}`,
  generateDate: new Date().toISOString().slice(0, 19).replace('T', ' '),
  completeDate: new Date().toISOString().slice(0, 19).replace('T', ' '),
  department: '工程维护部',
  responsiblePerson: '张三',
  processOverview: '本处置过程严格按照预定方案执行，经过现场勘查、实施处置、质量验收等环节，最终完成了病害的全面修复。',
  measures: ['现场勘查与评估', '制定详细修复方案', '实施修复施工', '质量验收与检测'],
  assessment: '处置效果良好，病害已完全修复，未发现遗留问题。修复后的设施符合相关标准和要求。',
  summary: '本次处置工作组织有序，措施得力，效果显著。建议加强日常巡查和维护，预防类似病害再次发生。'
})

// 统计分析类型
const statisticsType = ref('diseaseType')

// 图表引用
const chartRef = ref(null)
let chartInstance = null

// 生成报告
const generateReport = () => {
  if (!currentDisease) {
    ElMessage.warning('请先选择一个病害')
    return
  }
  
  if (currentDisease.status !== 'completed') {
    ElMessage.warning('只有已完成的病害才能生成报告')
    return
  }
  
  ElMessage.info('正在生成报告...')
  
  setTimeout(() => {
    // 更新报告数据
    reportData.reportNo = `RPT-${Date.now()}`
    reportData.generateDate = new Date().toISOString().slice(0, 19).replace('T', ' ')
    reportData.completeDate = new Date().toISOString().slice(0, 19).replace('T', ' ')
    
    ElMessage.success('报告生成成功')
  }, 1500)
}

// 导出报告
const exportReport = () => {
  if (!currentDisease || currentDisease.status !== 'completed') {
    ElMessage.warning('请先选择一个已完成的病害并生成报告')
    return
  }
  
  ElMessage.info('正在导出报告...')
  
  setTimeout(() => {
    ElMessage.success('报告导出成功')
  }, 1000)
}

// 初始化图表
const initChart = () => {
  if (!chartRef.value) return
  
  chartInstance = echarts.init(chartRef.value)
  updateChart()
}

// 更新图表
const updateChart = () => {
  if (!chartInstance) return
  
  let data, title, xAxis, series
  
  // 根据统计类型生成不同的图表数据
  switch (statisticsType.value) {
    case 'diseaseType':
      // 病害类型统计
      data = [
        { name: '基础设施损坏', value: 45 },
        { name: '环境灾害', value: 30 },
        { name: '生物病害', value: 15 },
        { name: '其他', value: 10 }
      ]
      title = '病害类型统计'
      break
      
    case 'severity':
      // 病害等级统计
      data = [
        { name: '轻微', value: 20 },
        { name: '一般', value: 40 },
        { name: '严重', value: 30 },
        { name: '特别严重', value: 10 }
      ]
      title = '病害等级统计'
      break
      
    case 'status':
      // 处置状态统计
      data = [
        { name: '未处理', value: 10 },
        { name: '处理中', value: 35 },
        { name: '已完成', value: 55 }
      ]
      title = '处置状态统计'
      break
      
    case 'department':
      // 部门处置统计
      data = [
        { name: '工程维护部', value: 50 },
        { name: '环境治理部', value: 25 },
        { name: '安全监管部', value: 15 },
        { name: '应急指挥中心', value: 10 }
      ]
      title = '部门处置统计'
      break
      
    default:
      data = []
      title = '统计分析'
  }
  
  // 设置图表选项
  const option = {
    title: {
      text: title,
      left: 'center'
    },
    tooltip: {
      trigger: 'item'
    },
    legend: {
      orient: 'vertical',
      left: 'left'
    },
    series: [
      {
        name: title,
        type: 'pie',
        radius: '50%',
        data: data,
        emphasis: {
          itemStyle: {
            shadowBlur: 10,
            shadowOffsetX: 0,
            shadowColor: 'rgba(0, 0, 0, 0.5)'
          }
        }
      }
    ]
  }
  
  // 渲染图表
  chartInstance.setOption(option)
}

// 监听统计类型变化
watch(statisticsType, () => {
  updateChart()
})

// 页面挂载时初始化图表
onMounted(() => {
  initChart()
  
  // 监听窗口大小变化，调整图表大小
  window.addEventListener('resize', () => {
    if (chartInstance) {
      chartInstance.resize()
    }
  })
})

// 查看病害详情
const viewDiseaseDetail = (row) => {
  currentDisease.value = row
  diseaseDetailModalVisible.value = true
}

// 开始分析评估
const startAssessment = (row) => {
  currentDisease.value = row
  activeTab.value = 'analysis-assessment'
  ElMessage.info('已切换到分析评估标签页')
}

// 开始处置方案生成
const startDisposal = (row) => {
  currentDisease.value = row
  activeTab.value = 'disposal-plan'
  ElMessage.info('已切换到处置方案生成标签页')
}

// 开始任务派发
const assignTask = (row) => {
  currentDisease.value = row
  activeTab.value = 'task-dispatch'
  ElMessage.info('已切换到任务派发标签页')
}

// 删除病害
const deleteDisease = (row) => {
  ElMessageBox.confirm('确定要删除此病害记录吗？', '删除确认', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(() => {
    // 从列表中删除
    const index = diseaseList.value.findIndex(item => item.id === row.id)
    if (index > -1) {
      diseaseList.value.splice(index, 1)
      pageInfo.total--
      
      // 更新统计数据
      totalDiseases.value--
      
      ElMessage.success('删除成功')
      diseaseDetailModalVisible.value = false
      refreshData() // 刷新数据以更新统计
    }
  }).catch(() => {
    // 取消删除
  })
}
</script>

<style scoped>
.disease-disposal-container {
  padding: 20px;
  background-color: #f5f7fa;
  min-height: 100vh;
}

.page-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
}

.page-header h2 {
  margin: 0;
  font-size: 24px;
  color: #333;
}

.header-actions {
  display: flex;
  gap: 10px;
}

.content-section {
  display: flex;
  flex-direction: column;
  gap: 20px;
}

/* 统计卡片样式 */
.stats-section {
  margin-bottom: 20px;
}

.stat-card {
  height: 100px;
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 0 20px;
  border-radius: 8px;
}

.stat-content {
  flex: 1;
}

.stat-number {
  font-size: 32px;
  font-weight: bold;
  color: #333;
}

.stat-label {
  font-size: 14px;
  color: #666;
  margin-top: 5px;
}

.stat-icon {
  width: 50px;
  height: 50px;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 24px;
}

.stat-warning {
  background-color: rgba(250, 173, 20, 0.1);
  color: #faad14;
}

.stat-processing {
  background-color: rgba(64, 158, 255, 0.1);
  color: #409eff;
}

.stat-success {
  background-color: rgba(82, 196, 26, 0.1);
  color: #52c41a;
}

.stat-info {
  background-color: rgba(102, 177, 255, 0.1);
  color: #66b1ff;
}

/* 标签页内容样式 */
.collection-content, .assessment-content, .solution-content, .dispatch-content, .tracking-content, .archiving-content {
  padding: 20px 0;
}

.filter-form {
  margin-bottom: 20px;
}

.pagination-container {
  margin-top: 20px;
  text-align: right;
}

/* 详情对话框样式 */
.disease-detail {
  margin-bottom: 20px;
}

.detail-actions {
  display: flex;
  gap: 10px;
  margin-top: 20px;
  justify-content: flex-end;
}

.detail-file-list {
  margin-top: 10px;
}

.empty-files {
  padding: 20px 0;
}

/* 表单样式 */
.el-form {
  margin-top: 10px;
}

.el-upload-list {
  margin-top: 10px;
}

/* 分析评估样式 */
.current-disease-info {
  margin-bottom: 20px;
}

.no-selection {
  padding: 40px 0;
}

.assessment-card {
  margin-bottom: 20px;
}

.assessment-result {
  padding: 20px;
}

.result-score {
  margin-bottom: 20px;
}

.result-score h3 {
  margin: 0 0 10px 0;
  font-size: 24px;
  color: #333;
}

.score-bar {
  margin-top: 10px;
}

.result-level {
  margin-bottom: 20px;
}

.result-level h4 {
  margin: 0;
  font-size: 18px;
  color: #333;
}

.result-reasoning h4 {
  margin: 0 0 10px 0;
  font-size: 16px;
  color: #333;
}

.reason-item {
  margin-bottom: 5px;
  color: #666;
}

.assessment-actions {
  display: flex;
  gap: 10px;
  margin-top: 20px;
  justify-content: flex-end;
}

/* 处置方案生成样式 */
.template-card {
  margin-bottom: 20px;
}

.template-item {
  padding: 15px;
  border-radius: 8px;
  cursor: pointer;
  transition: all 0.3s ease;
  border: 2px solid transparent;
}

.template-item:hover {
  background-color: #f5f7fa;
  transform: translateY(-5px);
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.1);
}

.template-item.selected {
  border-color: #409eff;
  background-color: #ecf5ff;
}

.template-icon {
  font-size: 32px;
  margin-bottom: 10px;
}

.template-title {
  margin: 0 0 5px 0;
  font-size: 16px;
  font-weight: bold;
  color: #333;
}

.template-description {
  margin: 0;
  font-size: 14px;
  color: #666;
  line-height: 1.4;
}

.solution-form-card {
  margin-bottom: 20px;
}

.solution-content .el-tree {
  height: 300px;
  overflow-y: auto;
  border: 1px solid #ebeef5;
  border-radius: 4px;
  padding: 10px;
}

/* 任务派发样式 */
.task-list-card {
  margin-bottom: 20px;
}

.staff-list-card {
  margin-bottom: 20px;
}

.dispatch-content .el-select,
.dispatch-content .el-date-picker {
  width: 100%;
}

.header-actions {
  display: flex;
  gap: 10px;
}

/* 处置过程跟踪样式 */
.progress-card {
  margin-bottom: 20px;
}

.progress-content {
  padding: 20px;
}

.progress-percentage {
  margin-top: 30px;
}

.media-upload-card {
  margin-bottom: 20px;
}

.media-content {
  padding: 10px 0;
}

.record-card {
  margin-bottom: 20px;
}

.record-title {
  margin: 0 0 10px 0;
  font-size: 16px;
  font-weight: bold;
  color: #333;
}

.record-content {
  margin: 0 0 15px 0;
  font-size: 14px;
  color: #666;
  line-height: 1.6;
}

.record-files {
  margin-bottom: 10px;
}

.record-meta {
  display: flex;
  justify-content: space-between;
  align-items: center;
  font-size: 12px;
  color: #999;
}

.record-operator {
  margin-right: 20px;
}

/* 结果归档样式 */
.report-card {
  margin-bottom: 20px;
}

.report-content {
  padding: 10px 0;
}

.report-body {
  padding: 20px;
}

.report-title {
  margin: 0 0 20px 0;
  font-size: 24px;
  font-weight: bold;
  color: #333;
  text-align: center;
}

.report-info {
  margin-bottom: 20px;
}

.report-section {
  margin-bottom: 20px;
}

.report-section h4 {
  margin: 0 0 10px 0;
  font-size: 16px;
  font-weight: bold;
  color: #333;
  border-bottom: 1px solid #ebeef5;
  padding-bottom: 5px;
}

.report-section p {
  margin: 0;
  font-size: 14px;
  color: #666;
  line-height: 1.6;
}

.report-section ul {
  margin: 0;
  padding-left: 20px;
}

.report-section li {
  font-size: 14px;
  color: #666;
  line-height: 1.6;
  margin-bottom: 5px;
}

.no-report {
  padding: 40px 0;
}

.statistics-card {
  margin-bottom: 20px;
}

.statistics-content {
  padding: 10px 0;
}
</style>
