<!-- src/views/industry-service/TechnicalTraining.vue -->
<template>
  <div class="page-container technical-training-page">
    <!-- 页面标题 -->
    <div class="page-header">
      <div class="header-content">
        <h1 class="page-title">技术培训</h1>
        <p class="page-subtitle">构建在线技术培训与知识服务平台 - 培训赋能养殖</p>
      </div>
      <div class="header-actions">
        <el-button type="danger" :icon="Warning" @click="createFromFarmingIssue">从养殖问题创建</el-button>
        <el-button type="primary" :icon="Plus" @click="addCourse">新增课程</el-button>
        <el-button type="success" :icon="Download" @click="exportReport">导出报告</el-button>
        <el-button type="warning" :icon="Setting" @click="showSettingsDialog = true">培训设置</el-button>
        <el-button :icon="Refresh" @click="refreshData" :loading="loading">刷新</el-button>
      </div>
    </div>

    <!-- 培训统计概览 -->
    <div class="stats-grid">
      <div class="stat-item course-stat" @click="drillDown('courses')">
        <div class="stat-icon">📚</div>
        <div class="stat-value">{{ courseCount }}</div>
        <div class="stat-label">培训课程数</div>
        <div class="stat-trend positive">+{{ courseTrend }}</div>
        <div class="stat-drill">点击查看详情</div>
      </div>
      <div class="stat-item participant-stat" @click="drillDown('participants')">
        <div class="stat-icon">👥</div>
        <div class="stat-value">{{ participantCount }}</div>
        <div class="stat-label">参训人数</div>
        <div class="stat-trend positive">+{{ participantTrend }}</div>
        <div class="stat-drill">点击查看详情</div>
      </div>
      <div class="stat-item completion-stat" @click="drillDown('completion')">
        <div class="stat-icon">📊</div>
        <div class="stat-value">{{ completionRate }}%</div>
        <div class="stat-label">完成率</div>
        <div class="stat-trend positive">+{{ completionTrend }}%</div>
        <div class="stat-drill">点击分析未完成</div>
      </div>
      <div class="stat-item rating-stat" @click="drillDown('rating')">
        <div class="stat-icon">⭐</div>
        <div class="stat-value">{{ avgRating }}</div>
        <div class="stat-label">平均评分</div>
        <div class="stat-trend positive">+{{ ratingTrend }}</div>
        <div class="stat-drill">点击查看低评分</div>
      </div>
      <div class="stat-item satisfaction-stat" @click="drillDown('satisfaction')">
        <div class="stat-icon">😊</div>
        <div class="stat-value">{{ satisfactionRate }}%</div>
        <div class="stat-label">满意度</div>
        <div class="stat-trend positive">+{{ satisfactionTrend }}</div>
        <div class="stat-drill">点击分析详情</div>
      </div>
    </div>

    <!-- 主要内容区域 -->
    <div class="main-content-grid">
      <div class="left-section">
        <!-- 培训类型占比 -->
        <div class="tech-card chart-card">
          <div class="card-header">
            <h3>📊 培训类型占比</h3>
            <div class="card-actions">
              <el-select v-model="chartPeriod" size="small" style="width: 100px;">
                <el-option label="本月" value="month" />
                <el-option label="本季度" value="quarter" />
              </el-select>
            </div>
          </div>
          <div class="card-body">
            <div ref="categoryChartRef" class="category-chart"></div>
            <div class="chart-legend">
              <div class="legend-item" v-for="item in categoryData" :key="item.name" @click="filterByCategory(item.name)">
                <span class="legend-color" :style="{ background: item.color }"></span>
                <span class="legend-name">{{ item.name }}</span>
                <span class="legend-value">{{ item.value }}门</span>
                <span class="legend-percent">{{ item.percent }}%</span>
              </div>
            </div>
          </div>
        </div>

        <!-- 培训课程列表 -->
        <div class="tech-card course-list-card">
          <div class="card-header">
            <h3>📝 培训课程列表</h3>
            <div class="card-actions">
              <el-checkbox v-model="showRecommendedOnly" @change="filterCourses">仅显示推荐</el-checkbox>
              <el-input v-model="searchQuery" placeholder="搜索课程..." size="small" style="width: 160px; margin-left: 10px;" clearable>
                <template #prefix>
                  <el-icon><Search /></el-icon>
                </template>
              </el-input>
              <el-select v-model="categoryFilter" placeholder="筛选分类" size="small" style="margin-left: 10px;" @change="filterCourses">
                <el-option label="全部" value="" />
                <el-option label="养殖技术" value="breeding" />
                <el-option label="病害防控" value="disease" />
                <el-option label="水质管理" value="water" />
                <el-option label="饲料营养" value="feed" />
                <el-option label="政策法规" value="policy" />
              </el-select>
            </div>
          </div>
          <div class="card-body">
            <div class="batch-actions" v-if="selectedCourses.length > 0">
              <span class="selected-count">已选择 {{ selectedCourses.length }} 门课程</span>
              <el-button size="small" type="primary" :icon="VideoPlay" @click="batchRegister" :disabled="!canBatchRegister">
                批量报名
              </el-button>
              <el-button size="small" type="success" :icon="Download" @click="batchDownload" :disabled="!canBatchDownload">
                批量下载
              </el-button>
              <el-button size="small" type="warning" :icon="Share" @click="batchShare" :disabled="selectedCourses.length === 0">
                批量分享
              </el-button>
            </div>

            <el-table :data="filteredCourses" class="course-table" @selection-change="handleSelectionChange" stripe>
              <el-table-column type="selection" width="45" />
              <el-table-column prop="id" label="课程编号" width="90">
                <template #default="scope">
                  <span class="course-code">{{ scope.row.id }}</span>
                </template>
              </el-table-column>
              <el-table-column prop="title" label="课程标题" min-width="200">
                <template #default="scope">
                  <div class="course-title">
                    <span class="title-text">{{ scope.row.title }}</span>
                    <el-tag v-if="scope.row.recommended" type="danger" size="small" effect="dark" style="margin-left: 8px;">
                      推荐
                    </el-tag>
                  </div>
                </template>
              </el-table-column>
              <el-table-column prop="category" label="课程分类" width="100">
                <template #default="scope">
                  <el-tag :type="getCategoryTag(scope.row.category)" size="small">
                    {{ getCategoryText(scope.row.category) }}
                  </el-tag>
                </template>
              </el-table-column>
              <el-table-column prop="duration" label="课程时长" width="80">
                <template #default="scope">
                  <div class="course-duration">{{ scope.row.duration }}分钟</div>
                </template>
              </el-table-column>
              <el-table-column prop="instructor" label="讲师" width="100">
                <template #default="scope">
                  <div class="instructor-info">
                    <el-avatar :size="20">{{ scope.row.instructor.charAt(0) }}</el-avatar>
                    <span>{{ scope.row.instructor }}</span>
                  </div>
                </template>
              </el-table-column>
              <el-table-column prop="participants" label="参训人数" width="80">
                <template #default="scope">
                  <div class="course-participants">{{ scope.row.participants }}人</div>
                </template>
              </el-table-column>
              <el-table-column prop="rating" label="评分" width="80">
                <template #default="scope">
                  <div class="course-rating">
                    <el-rate v-model="scope.row.rating" disabled show-score score-template="{{ value }}" />
                  </div>
                </template>
              </el-table-column>
              <el-table-column prop="status" label="状态" width="80">
                <template #default="scope">
                  <el-tag :type="getStatusTag(scope.row.status)" size="small">
                    {{ getStatusText(scope.row.status) }}
                  </el-tag>
                </template>
              </el-table-column>
              <el-table-column label="操作" width="160" fixed="right">
                <template #default="scope">
                  <div class="action-buttons">
                    <el-button size="small" @click="handleViewDetail(scope.row)">详情</el-button>
                    <el-button size="small" type="primary" @click="handleRegister(scope.row)" v-if="scope.row.status === 'published'">报名</el-button>
                    <el-button size="small" type="success" @click="handleDownload(scope.row)" v-if="scope.row.status === 'published'">下载</el-button>
                  </div>
                </template>
              </el-table-column>
            </el-table>

            <!-- 分页 -->
            <div class="pagination">
              <el-pagination
                v-model:current-page="currentPage"
                v-model:page-size="pageSize"
                :page-sizes="[10, 20, 50, 100]"
                layout="total, sizes, prev, pager, next, jumper"
                :total="filteredCourses.length"
                @size-change="handleSizeChange"
                @current-change="handleCurrentChange"
              />
            </div>
          </div>
        </div>
      </div>

      <div class="right-section">
        <!-- 讲师团队 -->
        <div class="tech-card instructor-card">
          <div class="card-header">
            <h3>👨‍🏫 讲师团队</h3>
            <div class="card-actions">
              <el-button size="small" type="primary" @click="showInstructorDialog = true">查看全部</el-button>
            </div>
          </div>
          <div class="card-body">
            <div class="instructor-list">
              <div class="instructor-item" v-for="instructor in instructors" :key="instructor.id" @click="viewInstructorDetail(instructor)">
                <el-avatar :size="48">{{ instructor.name.charAt(0) }}</el-avatar>
                <div class="instructor-info">
                  <div class="instructor-name">{{ instructor.name }}</div>
                  <div class="instructor-title">{{ instructor.title }}</div>
                  <div class="instructor-courses">{{ instructor.courses }}门课程</div>
                </div>
              </div>
            </div>
          </div>
        </div>

        <!-- 直播培训 -->
        <div class="tech-card live-card">
          <div class="card-header">
            <h3>📹 直播培训</h3>
            <div class="card-actions">
              <el-select v-model="liveFilter" size="small" style="width: 100px;">
                <el-option label="全部" value="all" />
                <el-option label="即将开始" value="upcoming" />
                <el-option label="直播中" value="live" />
                <el-option label="回放" value="replay" />
              </el-select>
            </div>
          </div>
          <div class="card-body">
            <div class="live-list">
              <div class="live-item" v-for="live in liveTrainings" :key="live.id" @click="viewLiveDetail(live)">
                <div class="live-cover" :class="live.status">
                  <span class="live-status">{{ live.statusText }}</span>
                </div>
                <div class="live-info">
                  <div class="live-title">{{ live.title }}</div>
                  <div class="live-time">{{ live.time }}</div>
                  <div class="live-instructor">{{ live.instructor }}</div>
                  <div class="live-viewers">{{ live.viewers }}人观看</div>
                </div>
              </div>
            </div>
          </div>
        </div>

        <!-- 我的学习记录 -->
        <div class="tech-card learning-card">
          <div class="card-header">
            <h3>📖 我的学习记录</h3>
            <div class="card-actions">
              <el-button size="small" type="primary" @click="showLearningRecordsDialog = true">查看全部</el-button>
            </div>
          </div>
          <div class="card-body">
            <div class="learning-list">
              <div class="learning-item" v-for="record in learningRecords" :key="record.id" @click="continueLearning(record)">
                <div class="learning-progress">
                  <el-progress :percentage="record.progress" :stroke-width="6" />
                </div>
                <div class="learning-info">
                  <div class="learning-title">{{ record.courseTitle }}</div>
                  <div class="learning-status">{{ record.status }}</div>
                  <div class="learning-time">{{ record.lastLearnTime }}</div>
                </div>
              </div>
            </div>
          </div>
        </div>

        <!-- 智能推荐 -->
        <div class="tech-card recommendation-card">
          <div class="card-header">
            <h3>🤖 智能推荐</h3>
            <div class="card-actions">
              <el-button size="small" @click="refreshRecommendations">刷新</el-button>
            </div>
          </div>
          <div class="card-body">
            <div class="recommendation-list">
              <div class="recommendation-item" v-for="rec in recommendations" :key="rec.id" @click="viewRecommendedCourse(rec)">
                <div class="rec-reason">{{ rec.reason }}</div>
                <div class="rec-course">{{ rec.courseTitle }}</div>
                <div class="rec-score">匹配度: {{ rec.score }}%</div>
              </div>
            </div>
          </div>
        </div>
      </div>
    </div>

    <!-- 课程详情弹窗 -->
    <el-dialog v-model="showCourseDetailDialog" :title="'课程详情 - ' + (selectedCourse?.title || '')" width="800px" class="tech-dialog">
      <div class="course-detail" v-if="selectedCourse">
        <div class="detail-header">
          <div class="header-left">
            <span class="course-code">{{ selectedCourse.id }}</span>
            <el-tag :type="getCategoryTag(selectedCourse.category)" size="small">{{ getCategoryText(selectedCourse.category) }}</el-tag>
            <el-tag :type="getStatusTag(selectedCourse.status)" size="small">{{ getStatusText(selectedCourse.status) }}</el-tag>
            <el-tag v-if="selectedCourse.recommended" type="danger" size="small">推荐</el-tag>
          </div>
          <div class="header-right">
            <el-button type="primary" @click="handleRegister(selectedCourse)" v-if="selectedCourse.status === 'published'">立即报名</el-button>
            <el-button type="success" @click="handleDownload(selectedCourse)" v-if="selectedCourse.status === 'published'">下载资料</el-button>
          </div>
        </div>
        
        <div class="detail-content">
          <div class="info-grid">
            <div class="info-item">
              <span class="info-label">课程标题</span>
              <span class="info-value">{{ selectedCourse.title }}</span>
            </div>
            <div class="info-item">
              <span class="info-label">课程时长</span>
              <span class="info-value">{{ selectedCourse.duration }}分钟</span>
            </div>
            <div class="info-item">
              <span class="info-label">讲师</span>
              <span class="info-value">{{ selectedCourse.instructor }}</span>
            </div>
            <div class="info-item">
              <span class="info-label">参训人数</span>
              <span class="info-value">{{ selectedCourse.participants }}人</span>
            </div>
            <div class="info-item">
              <span class="info-label">评分</span>
              <span class="info-value">
                <el-rate v-model="selectedCourse.rating" disabled show-score score-template="{{ value }}" />
              </span>
            </div>
            <div class="info-item">
              <span class="info-label">创建时间</span>
              <span class="info-value">{{ selectedCourse.createTime }}</span>
            </div>
          </div>
          
          <div class="description-section">
            <h4>课程简介</h4>
            <div class="course-description">{{ selectedCourse.description }}</div>
          </div>
          
          <div class="outline-section">
            <h4>课程大纲</h4>
            <div class="course-outline">
              <ul>
                <li v-for="(item, index) in selectedCourse.outline" :key="index">
                  {{ item }}
                </li>
              </ul>
            </div>
          </div>
          
          <div class="materials-section" v-if="selectedCourse.materials && selectedCourse.materials.length > 0">
            <h4>课程资料</h4>
            <div class="materials-list">
              <div class="material-item" v-for="(material, index) in selectedCourse.materials" :key="index">
                <span class="material-icon">{{ getMaterialIcon(material.type) }}</span>
                <span class="material-name">{{ material.name }}</span>
                <span class="material-size">{{ material.size }}</span>
                <el-button size="small" type="primary" text @click="downloadMaterial(material)">下载</el-button>
              </div>
            </div>
          </div>
        </div>
      </div>
    </el-dialog>

    <!-- 批量操作结果弹窗 -->
    <el-dialog v-model="showBatchResultDialog" title="操作结果" width="500px" class="tech-dialog">
      <div class="batch-result">
        <div class="result-icon" :class="batchResult.success ? 'success' : 'error'">
          {{ batchResult.success ? '✅' : '❌' }}
        </div>
        <div class="result-title">{{ batchResult.title }}</div>
        <div class="result-content">{{ batchResult.content }}</div>
        <div class="result-details" v-if="batchResult.details && batchResult.details.length > 0">
          <h4>详细信息</h4>
          <ul>
            <li v-for="(detail, index) in batchResult.details" :key="index">{{ detail }}</li>
          </ul>
        </div>
      </div>
      <template #footer>
        <el-button @click="showBatchResultDialog = false">确定</el-button>
      </template>
    </el-dialog>

    <!-- 培训设置弹窗 -->
    <el-dialog v-model="showSettingsDialog" title="培训设置" width="600px" class="tech-dialog">
      <div class="settings-content">
        <div class="setting-group">
          <h4>通知设置</h4>
          <el-checkbox-group v-model="settings.notifications">
            <el-checkbox label="短信通知" />
            <el-checkbox label="APP推送" />
            <el-checkbox label="微信通知" />
            <el-checkbox label="邮件通知" />
          </el-checkbox-group>
        </div>
        <div class="setting-group">
          <h4>自动提醒</h4>
          <div class="setting-item">
            <span class="setting-label">课程开始提醒</span>
            <el-switch v-model="settings.courseReminder" active-text="启用" inactive-text="禁用" />
          </div>
          <div class="setting-item">
            <span class="setting-label">证书到期提醒</span>
            <el-switch v-model="settings.certificateReminder" active-text="启用" inactive-text="禁用" />
          </div>
        </div>
        <div class="setting-group">
          <h4>智能推荐</h4>
          <div class="setting-item">
            <span class="setting-label">基于养殖数据推荐</span>
            <el-switch v-model="settings.smartRecommendation" active-text="启用" inactive-text="禁用" />
          </div>
          <div class="setting-item">
            <span class="setting-label">基于学习历史推荐</span>
            <el-switch v-model="settings.historyBasedRecommendation" active-text="启用" inactive-text="禁用" />
          </div>
        </div>
      </div>
      <template #footer>
        <el-button @click="showSettingsDialog = false">取消</el-button>
        <el-button type="primary" @click="saveSettings">保存设置</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted, nextTick } from 'vue'
import { Plus, Refresh, Download, Search, Close, VideoPlay, Share, Setting, Warning } from '@element-plus/icons-vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import * as echarts from 'echarts'

const loading = ref(false)
const searchQuery = ref('')
const categoryFilter = ref('')
const showRecommendedOnly = ref(false)
const currentPage = ref(1)
const pageSize = ref(10)
const selectedCourse = ref(null)
const selectedCourses = ref([])
const chartPeriod = ref('month')
const liveFilter = ref('all')

const showCourseDetailDialog = ref(false)
const showBatchResultDialog = ref(false)
const showSettingsDialog = ref(false)
const showInstructorDialog = ref(false)
const showLearningRecordsDialog = ref(false)

const batchResult = reactive({
  success: false,
  title: '',
  content: '',
  details: []
})

const settings = reactive({
  notifications: ['短信通知', 'APP推送', '微信通知'],
  courseReminder: true,
  certificateReminder: true,
  smartRecommendation: true,
  historyBasedRecommendation: true
})

const courseCount = ref(42)
const courseTrend = ref(5)
const participantCount = ref(156)
const participantTrend = ref(12)
const completionRate = ref(89.2)
const completionTrend = ref(2.5)
const avgRating = ref(4.7)
const ratingTrend = ref(0.2)
const satisfactionRate = ref(92)
const satisfactionTrend = ref(3.1)

const instructors = reactive([
  {
    id: 'INS001',
    name: '张教授',
    title: '水产养殖专家',
    courses: 8,
    expertise: '水质管理、病害防控',
    avatar: ''
  },
  {
    id: 'INS002',
    name: '李研究员',
    title: '病害防控专家',
    courses: 6,
    expertise: '水产病害识别与治疗',
    avatar: ''
  },
  {
    id: 'INS003',
    name: '王工程师',
    title: '智能养殖专家',
    courses: 5,
    expertise: '物联网技术应用',
    avatar: ''
  }
])

const liveTrainings = reactive([
  {
    id: 'LIVE001',
    title: '春季水产养殖病害防控',
    instructor: '张教授',
    time: '2024-03-15 14:00',
    status: 'upcoming',
    statusText: '即将开始',
    viewers: 128
  },
  {
    id: 'LIVE002',
    title: '智能投喂系统操作',
    instructor: '王工程师',
    time: '2024-03-10 10:00',
    status: 'replay',
    statusText: '回放',
    viewers: 85
  }
])

const learningRecords = reactive([
  {
    id: 'LR001',
    courseId: 'TT001',
    courseTitle: '水产养殖水质管理技术',
    progress: 65,
    status: '学习中',
    lastLearnTime: '2024-03-05 16:30'
  },
  {
    id: 'LR002',
    courseId: 'TT002',
    courseTitle: '水产养殖病害防控技术',
    progress: 100,
    status: '已完成',
    lastLearnTime: '2024-03-01 14:00'
  }
])

const recommendations = reactive([
  {
    id: 'REC001',
    courseId: 'TT003',
    courseTitle: '智能水产养殖技术应用',
    reason: '基于您的养殖设备使用情况',
    score: 92
  },
  {
    id: 'REC002',
    courseId: 'TT002',
    courseTitle: '水产养殖病害防控技术',
    reason: '基于当前季节病害高发期',
    score: 88
  }
])

const courses = reactive([
  {
    id: 'TT001',
    title: '水产养殖水质管理技术',
    category: 'water',
    duration: 90,
    instructor: '张教授',
    participants: 45,
    rating: 4.8,
    status: 'published',
    recommended: true,
    createTime: '2024-01-10 09:00',
    description: '本课程详细介绍水产养殖过程中的水质管理技术，包括水质监测、调控和优化等内容。',
    outline: [
      '水质参数监测技术',
      '水质调控方法',
      '常见水质问题及解决方案',
      '水质优化案例分析'
    ],
    materials: [
      { name: '水质管理手册.pdf', type: 'pdf', size: '2.5MB' },
      { name: '水质监测视频.mp4', type: 'video', size: '150MB' }
    ]
  },
  {
    id: 'TT002',
    title: '水产养殖病害防控技术',
    category: 'disease',
    duration: 120,
    instructor: '李研究员',
    participants: 52,
    rating: 4.7,
    status: 'published',
    recommended: true,
    createTime: '2024-01-08 14:00',
    description: '本课程介绍水产养殖常见病害的识别、预防和治疗技术，帮助养殖户有效防控病害。',
    outline: [
      '常见病害识别技术',
      '病害预防措施',
      '病害治疗方法',
      '病害防控案例分析'
    ],
    materials: [
      { name: '病害防控指南.pdf', type: 'pdf', size: '3.2MB' }
    ]
  },
  {
    id: 'TT003',
    title: '智能水产养殖技术应用',
    category: 'breeding',
    duration: 100,
    instructor: '王工程师',
    participants: 38,
    rating: 4.9,
    status: 'published',
    recommended: false,
    createTime: '2024-01-05 10:00',
    description: '本课程介绍智能水产养殖技术的应用，包括物联网监测、智能投喂、自动化控制等内容。',
    outline: [
      '物联网技术在水产养殖中的应用',
      '智能投喂系统原理与操作',
      '自动化控制技术',
      '智能养殖案例分析'
    ],
    materials: [
      { name: '智能养殖系统操作手册.pdf', type: 'pdf', size: '4.1MB' },
      { name: '系统演示视频.mp4', type: 'video', size: '200MB' }
    ]
  },
  {
    id: 'TT004',
    title: '水产饲料营养与投喂技术',
    category: 'feed',
    duration: 80,
    instructor: '陈专家',
    participants: 41,
    rating: 4.6,
    status: 'published',
    recommended: false,
    createTime: '2024-01-03 15:00',
    description: '本课程介绍水产饲料的营养组成和科学投喂技术，帮助养殖户提高饲料利用率和养殖效益。',
    outline: [
      '水产饲料营养组成',
      '科学投喂技术',
      '饲料选择与存储',
      '投喂案例分析'
    ],
    materials: [
      { name: '饲料营养手册.pdf', type: 'pdf', size: '2.8MB' }
    ]
  },
  {
    id: 'TT005',
    title: '水产养殖政策法规解读',
    category: 'policy',
    duration: 60,
    instructor: '刘律师',
    participants: 32,
    rating: 4.5,
    status: 'published',
    recommended: false,
    createTime: '2024-01-01 11:00',
    description: '本课程解读当前水产养殖相关的政策法规，帮助养殖户了解合规要求和发展方向。',
    outline: [
      '水产养殖相关法律法规',
      '环保要求与合规管理',
      '产业政策与扶持措施',
      '案例分析与解读'
    ],
    materials: [
      { name: '政策法规汇编.pdf', type: 'pdf', size: '5.2MB' }
    ]
  },
  {
    id: 'TT006',
    title: '池塘养殖技术进阶',
    category: 'breeding',
    duration: 95,
    instructor: '张教授',
    participants: 28,
    rating: 4.7,
    status: 'published',
    recommended: true,
    createTime: '2024-01-15 09:30',
    description: '本课程介绍池塘养殖的进阶技术，包括池塘设计、养殖密度控制、水质管理等内容。',
    outline: [
      '池塘设计与改造',
      '养殖密度科学控制',
      '池塘生态系统构建',
      '高效养殖模式案例'
    ],
    materials: [
      { name: '池塘养殖技术指南.pdf', type: 'pdf', size: '3.5MB' }
    ]
  },
  {
    id: 'TT007',
    title: '工厂化养殖系统操作',
    category: 'breeding',
    duration: 110,
    instructor: '王工程师',
    participants: 22,
    rating: 4.8,
    status: 'published',
    recommended: false,
    createTime: '2024-01-20 14:00',
    description: '本课程介绍工厂化养殖系统的操作与管理技术，帮助养殖户掌握现代化养殖方法。',
    outline: [
      '工厂化养殖系统组成',
      '系统操作与维护',
      '环境参数控制',
      '工厂化养殖案例分析'
    ],
    materials: [
      { name: '工厂化养殖系统手册.pdf', type: 'pdf', size: '4.8MB' },
      { name: '系统操作视频.mp4', type: 'video', size: '180MB' }
    ]
  },
  {
    id: 'TT008',
    title: '常见鱼病诊断与治疗',
    category: 'disease',
    duration: 105,
    instructor: '李研究员',
    participants: 35,
    rating: 4.9,
    status: 'published',
    recommended: true,
    createTime: '2024-01-25 10:00',
    description: '本课程详细介绍常见鱼病的诊断方法和治疗技术，帮助养殖户及时应对病害问题。',
    outline: [
      '常见鱼病症状识别',
      '诊断方法与工具',
      '药物治疗方案',
      '综合防控措施'
    ],
    materials: [
      { name: '鱼病诊断手册.pdf', type: 'pdf', size: '3.9MB' },
      { name: '病例分析视频.mp4', type: 'video', size: '120MB' }
    ]
  }
])

const categoryData = computed(() => {
  const categories = {
    '养殖技术': 0,
    '病害防控': 0,
    '水质管理': 0,
    '饲料营养': 0,
    '政策法规': 0
  }
  
  courses.forEach(course => {
    const category = getCategoryText(course.category)
    if (categories.hasOwnProperty(category)) {
      categories[category]++
    }
  })
  
  const total = Object.values(categories).reduce((sum, val) => sum + val, 0)
  
  return Object.entries(categories).map(([name, value]) => ({
    name,
    value,
    percent: ((value / total) * 100).toFixed(1),
    color: getCategoryColor(name)
  }))
})

const filteredCourses = computed(() => {
  let result = courses
  
  if (searchQuery.value) {
    const search = searchQuery.value.toLowerCase()
    result = result.filter(course =>
      course.id.includes(searchQuery.value) ||
      course.title.toLowerCase().includes(search) ||
      course.instructor.toLowerCase().includes(search)
    )
  }
  
  if (categoryFilter.value) {
    result = result.filter(course => course.category === categoryFilter.value)
  }
  
  if (showRecommendedOnly.value) {
    result = result.filter(course => course.recommended)
  }
  
  return result
})

const canBatchRegister = computed(() => {
  return selectedCourses.value.some(course => course.status === 'published')
})

const canBatchDownload = computed(() => {
  return selectedCourses.value.some(course => course.status === 'published' && course.materials && course.materials.length > 0)
})

const getCategoryTag = (category) => {
  const categoryMap = {
    'breeding': 'primary',
    'disease': 'danger',
    'water': 'info',
    'feed': 'success',
    'policy': 'warning'
  }
  return categoryMap[category] || 'default'
}

const getCategoryText = (category) => {
  const categoryMap = {
    'breeding': '养殖技术',
    'disease': '病害防控',
    'water': '水质管理',
    'feed': '饲料营养',
    'policy': '政策法规'
  }
  return categoryMap[category] || '未知'
}

const getCategoryColor = (category) => {
  const colorMap = {
    '养殖技术': '#409EFF',
    '病害防控': '#F56C6C',
    '水质管理': '#909399',
    '饲料营养': '#67C23A',
    '政策法规': '#E6A23C'
  }
  return colorMap[category] || '#909399'
}

const getStatusTag = (status) => {
  const statusMap = {
    'draft': 'warning',
    'published': 'success',
    'closed': 'info'
  }
  return statusMap[status] || 'default'
}

const getStatusText = (status) => {
  const statusMap = {
    'draft': '草稿',
    'published': '已发布',
    'closed': '已结束'
  }
  return statusMap[status] || '未知'
}

const getMaterialIcon = (type) => {
  const iconMap = {
    'pdf': '📄',
    'video': '🎥',
    'doc': '📃',
    'ppt': '📊'
  }
  return iconMap[type] || '📎'
}

const handleSelectionChange = (selection) => {
  selectedCourses.value = selection
}

const filterCourses = () => {
  currentPage.value = 1
}

const filterByCategory = (category) => {
  const categoryMap = {
    '养殖技术': 'breeding',
    '病害防控': 'disease',
    '水质管理': 'water',
    '饲料营养': 'feed',
    '政策法规': 'policy'
  }
  categoryFilter.value = categoryMap[category] || ''
  filterCourses()
}

const handleViewDetail = (course) => {
  selectedCourse.value = course
  showCourseDetailDialog.value = true
}

const handleRegister = (course) => {
  ElMessageBox.confirm(`确定要报名 "${course.title}" 课程吗？`, '报名课程', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'primary'
  }).then(() => {
    ElMessage.success(`成功报名课程：${course.title}`)
  }).catch(() => {
  })
}

const handleDownload = (course) => {
  if (course.materials && course.materials.length > 0) {
    ElMessage.success(`开始下载 ${course.title} 的课程资料`)
  } else {
    ElMessage.info('该课程暂无资料')
  }
}

const batchRegister = () => {
  const publishCourses = selectedCourses.value.filter(course => course.status === 'published')
  if (publishCourses.length === 0) {
    ElMessage.warning('请选择已发布的课程')
    return
  }
  
  batchResult.success = true
  batchResult.title = '批量报名成功'
  batchResult.content = `成功报名 ${publishCourses.length} 门课程`
  batchResult.details = publishCourses.map(course => `✅ ${course.title}`)
  showBatchResultDialog.value = true
}

const batchDownload = () => {
  const coursesWithMaterials = selectedCourses.value.filter(course => 
    course.status === 'published' && course.materials && course.materials.length > 0
  )
  
  if (coursesWithMaterials.length === 0) {
    ElMessage.warning('请选择有资料的已发布课程')
    return
  }
  
  batchResult.success = true
  batchResult.title = '批量下载成功'
  batchResult.content = `开始下载 ${coursesWithMaterials.length} 门课程的资料`
  batchResult.details = coursesWithMaterials.map(course => `📥 ${course.title}`)
  showBatchResultDialog.value = true
}

const batchShare = () => {
  if (selectedCourses.value.length === 0) {
    ElMessage.warning('请选择要分享的课程')
    return
  }
  
  batchResult.success = true
  batchResult.title = '批量分享成功'
  batchResult.content = `成功分享 ${selectedCourses.value.length} 门课程`
  batchResult.details = selectedCourses.value.map(course => `🔗 ${course.title}`)
  showBatchResultDialog.value = true
}

const createFromFarmingIssue = () => {
  ElMessage.info('从养殖问题创建课程功能开发中...')
}

const addCourse = () => {
  ElMessage.info('新增培训课程功能开发中...')
}

const refreshData = () => {
  loading.value = true
  setTimeout(() => {
    loading.value = false
    ElMessage.success('培训课程数据已刷新')
  }, 1000)
}

const exportReport = () => {
  ElMessage.success('培训课程报告导出成功')
}

const drillDown = (type) => {
  switch (type) {
    case 'courses':
      ElMessage.info('查看课程详情')
      break
    case 'participants':
      ElMessage.info('查看参训人员详情')
      break
    case 'completion':
      ElMessage.info('分析未完成课程')
      break
    case 'rating':
      ElMessage.info('查看低评分课程')
      break
    case 'satisfaction':
      ElMessage.info('分析满意度详情')
      break
  }
}

const viewInstructorDetail = (instructor) => {
  ElMessage.info(`查看 ${instructor.name} 的详细信息`)
}

const viewLiveDetail = (live) => {
  ElMessage.info(`查看直播 ${live.title} 的详细信息`)
}

const continueLearning = (record) => {
  ElMessage.info(`继续学习：${record.courseTitle}`)
}

const viewRecommendedCourse = (rec) => {
  const course = courses.find(c => c.id === rec.courseId)
  if (course) {
    handleViewDetail(course)
  }
}

const refreshRecommendations = () => {
  ElMessage.success('智能推荐已刷新')
}

const downloadMaterial = (material) => {
  ElMessage.success(`开始下载：${material.name}`)
}

const saveSettings = () => {
  showSettingsDialog.value = false
  ElMessage.success('培训设置已保存')
}

const handleSizeChange = (size) => {
  pageSize.value = size
  currentPage.value = 1
}

const handleCurrentChange = (current) => {
  currentPage.value = current
}

const categoryChartRef = ref(null)
let categoryChart = null

const initCategoryChart = () => {
  if (categoryChartRef.value) {
    categoryChart = echarts.init(categoryChartRef.value)
    
    const option = {
      tooltip: {
        trigger: 'item',
        formatter: '{b}: {c}门 ({d}%)'
      },
      legend: {
        orient: 'vertical',
        right: 10,
        top: 'center',
        textStyle: {
          color: '#303133'
        }
      },
      series: [
        {
          name: '培训类型',
          type: 'pie',
          radius: ['40%', '70%'],
          avoidLabelOverlap: false,
          itemStyle: {
            borderRadius: 10,
            borderColor: '#fff',
            borderWidth: 2
          },
          label: {
            show: false,
            position: 'center'
          },
          emphasis: {
            label: {
              show: true,
              fontSize: 20,
              fontWeight: 'bold'
            }
          },
          labelLine: {
            show: false
          },
          data: categoryData.value
        }
      ]
    }
    
    categoryChart.setOption(option)
  }
}

onMounted(() => {
  nextTick(() => {
    initCategoryChart()
  })
  
  window.addEventListener('resize', () => {
    if (categoryChart) {
      categoryChart.resize()
    }
  })
})
</script>

<style scoped>
@import '@/styles/page-styles.scss';

.technical-training-page {
  background: transparent;
}

.stats-grid {
  display: grid;
  grid-template-columns: repeat(5, 1fr);
  gap: 16px;
  margin-bottom: 20px;
}

.stat-item {
  background: linear-gradient(135deg, rgba(0, 40, 80, 0.6), rgba(0, 60, 100, 0.4));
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

.stat-icon {
  font-size: 32px;
  margin-bottom: 8px;
}

.stat-value {
  font-size: 28px;
  font-weight: 600;
  color: #e0f7ff;
  margin-bottom: 4px;
}

.stat-label {
  color: #a0d0ff;
  font-size: 14px;
  margin-bottom: 4px;
}

.stat-trend {
  font-size: 12px;
  font-weight: 500;
}

.stat-trend.positive {
  color: #00dd88;
}

.stat-trend.negative {
  color: #ff6666;
}

.stat-drill {
  color: #6090b0;
  font-size: 12px;
  margin-top: 8px;
}

.main-content-grid {
  display: grid;
  grid-template-columns: 2fr 1fr;
  gap: 20px;
  margin-bottom: 20px;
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
  background: rgba(0, 20, 40, 0.8);
  border: 1px solid rgba(0, 150, 255, 0.1);
  border-radius: 12px;
  overflow: hidden;
  transition: all 0.3s;
}

.tech-card:hover {
  border-color: rgba(0, 150, 255, 0.3);
  box-shadow: 0 4px 15px rgba(0, 150, 255, 0.15);
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 16px 20px;
  background: linear-gradient(90deg, rgba(0, 80, 150, 0.3), transparent);
  border-bottom: 1px solid rgba(0, 150, 255, 0.1);
}

.card-header h3 {
  color: #e0f7ff;
  margin: 0;
  font-size: 16px;
  font-weight: 600;
}

.card-actions {
  display: flex;
  gap: 8px;
  align-items: center;
}

.card-body {
  padding: 20px;
}

.chart-card {
  min-height: 300px;
}

.category-chart {
  height: 200px;
  margin-bottom: 20px;
}

.chart-legend {
  display: flex;
  flex-wrap: wrap;
  gap: 12px;
  margin-top: 16px;
}

.legend-item {
  display: flex;
  align-items: center;
  gap: 6px;
  padding: 4px 8px;
  background: rgba(0, 30, 60, 0.4);
  border-radius: 6px;
  cursor: pointer;
  transition: all 0.3s;
}

.legend-item:hover {
  background: rgba(0, 40, 80, 0.6);
}

.legend-color {
  width: 12px;
  height: 12px;
  border-radius: 3px;
}

.legend-name {
  color: #e0f7ff;
  font-size: 12px;
}

.legend-value {
  color: #a0d0ff;
  font-size: 12px;
  font-weight: 500;
}

.legend-percent {
  color: #6090b0;
  font-size: 11px;
}

.course-list-card {
  flex: 1;
}

.batch-actions {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 12px;
  background: rgba(0, 30, 60, 0.3);
  border-radius: 8px;
  margin-bottom: 16px;
}

.selected-count {
  color: #a0d0ff;
  font-size: 14px;
  font-weight: 500;
}

.course-table {
  background: transparent;
}

.course-code {
  font-size: 12px;
  color: #6090b0;
  font-weight: 500;
}

.course-title {
  display: flex;
  align-items: center;
  gap: 8px;
  font-weight: 500;
  color: #e0f7ff;
}

.instructor-info {
  display: flex;
  align-items: center;
  gap: 6px;
  color: #e0f7ff;
}

.course-duration {
  color: #a0d0ff;
  font-size: 12px;
}

.course-participants {
  color: #a0d0ff;
  font-size: 12px;
}

.course-rating {
  display: flex;
  align-items: center;
}

.action-buttons {
  display: flex;
  gap: 6px;
}

.pagination {
  margin-top: 20px;
  display: flex;
  justify-content: flex-end;
}

.instructor-list {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.instructor-item {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 12px;
  background: rgba(0, 30, 60, 0.3);
  border-radius: 8px;
  cursor: pointer;
  transition: all 0.3s;
}

.instructor-item:hover {
  background: rgba(0, 40, 80, 0.5);
  transform: translateX(4px);
}

.instructor-name {
  font-weight: 500;
  color: #e0f7ff;
}

.instructor-title {
  font-size: 12px;
  color: #a0d0ff;
}

.instructor-courses {
  font-size: 11px;
  color: #6090b0;
}

.live-list {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.live-item {
  display: flex;
  gap: 12px;
  padding: 12px;
  background: rgba(0, 30, 60, 0.3);
  border-radius: 8px;
  cursor: pointer;
  transition: all 0.3s;
}

.live-item:hover {
  background: rgba(0, 40, 80, 0.5);
}

.live-cover {
  width: 80px;
  height: 60px;
  background: linear-gradient(135deg, #1e3c72, #2a5298);
  border-radius: 6px;
  position: relative;
  display: flex;
  align-items: center;
  justify-content: center;
  color: #fff;
  font-size: 12px;
  font-weight: 500;
}

.live-cover.upcoming {
  background: linear-gradient(135deg, #1e3c72, #2a5298);
}

.live-cover.live {
  background: linear-gradient(135deg, #c0392b, #e74c3c);
  animation: pulse 2s infinite;
}

.live-cover.replay {
  background: linear-gradient(135deg, #27ae60, #2ecc71);
}

.live-info {
  flex: 1;
  display: flex;
  flex-direction: column;
  gap: 4px;
}

.live-title {
  font-weight: 500;
  color: #e0f7ff;
  font-size: 14px;
  line-height: 1.3;
}

.live-time {
  font-size: 12px;
  color: #a0d0ff;
}

.live-instructor {
  font-size: 12px;
  color: #6090b0;
}

.live-viewers {
  font-size: 11px;
  color: #6090b0;
}

.learning-list {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.learning-item {
  padding: 12px;
  background: rgba(0, 30, 60, 0.3);
  border-radius: 8px;
  cursor: pointer;
  transition: all 0.3s;
}

.learning-item:hover {
  background: rgba(0, 40, 80, 0.5);
}

.learning-progress {
  margin-bottom: 8px;
}

.learning-title {
  font-weight: 500;
  color: #e0f7ff;
  font-size: 14px;
  margin-bottom: 4px;
}

.learning-status {
  font-size: 12px;
  color: #a0d0ff;
  margin-bottom: 2px;
}

.learning-time {
  font-size: 11px;
  color: #6090b0;
}

.recommendation-list {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.recommendation-item {
  padding: 12px;
  background: rgba(0, 30, 60, 0.3);
  border-radius: 8px;
  cursor: pointer;
  transition: all 0.3s;
  border-left: 4px solid #409EFF;
}

.recommendation-item:hover {
  background: rgba(0, 40, 80, 0.5);
  transform: translateX(4px);
}

.rec-reason {
  font-size: 12px;
  color: #6090b0;
  margin-bottom: 4px;
}

.rec-course {
  font-weight: 500;
  color: #e0f7ff;
  font-size: 14px;
  margin-bottom: 4px;
}

.rec-score {
  font-size: 11px;
  color: #00dd88;
  font-weight: 500;
}

.course-detail {
  display: flex;
  flex-direction: column;
  gap: 20px;
}

.detail-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 16px;
  background: rgba(0, 40, 80, 0.3);
  border-radius: 8px;
}

.header-left {
  display: flex;
  align-items: center;
  gap: 12px;
}

.header-right {
  display: flex;
  gap: 8px;
}

.info-grid {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 16px;
}

.info-item {
  display: flex;
  flex-direction: column;
  gap: 4px;
}

.info-label {
  font-size: 12px;
  color: #80b0d0;
  font-weight: 500;
}

.info-value {
  color: #e0f7ff;
  font-size: 14px;
}

.description-section,
.outline-section,
.materials-section {
  margin-top: 20px;
}

.description-section h4,
.outline-section h4,
.materials-section h4 {
  color: #a0d0ff;
  margin: 0 0 12px 0;
  font-size: 14px;
  font-weight: 600;
}

.course-description {
  background: rgba(0, 30, 60, 0.3);
  padding: 16px;
  border-radius: 8px;
  color: #e0f7ff;
  line-height: 1.5;
}

.course-outline {
  background: rgba(0, 30, 60, 0.3);
  padding: 16px;
  border-radius: 8px;
}

.course-outline ul {
  margin: 0;
  padding-left: 20px;
}

.course-outline li {
  color: #e0f7ff;
  margin-bottom: 6px;
  line-height: 1.4;
}

.materials-list {
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.material-item {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 12px;
  background: rgba(0, 30, 60, 0.3);
  border-radius: 6px;
}

.material-icon {
  font-size: 20px;
}

.material-name {
  flex: 1;
  color: #e0f7ff;
  font-size: 14px;
}

.material-size {
  color: #80b0d0;
  font-size: 12px;
}

.batch-result {
  display: flex;
  flex-direction: column;
  align-items: center;
  text-align: center;
  padding: 20px;
}

.result-icon {
  font-size: 48px;
  margin-bottom: 16px;
}

.result-icon.success {
  color: #67C23A;
}

.result-icon.error {
  color: #F56C6C;
}

.result-title {
  font-size: 18px;
  font-weight: 600;
  color: #e0f7ff;
  margin-bottom: 8px;
}

.result-content {
  font-size: 14px;
  color: #a0d0ff;
  margin-bottom: 16px;
}

.result-details {
  width: 100%;
  text-align: left;
  margin-top: 16px;
  padding-top: 16px;
  border-top: 1px solid rgba(0, 150, 255, 0.2);
}

.result-details h4 {
  color: #a0d0ff;
  margin: 0 0 12px 0;
  font-size: 14px;
}

.result-details ul {
  margin: 0;
  padding-left: 20px;
}

.result-details li {
  color: #e0f7ff;
  margin-bottom: 4px;
  font-size: 13px;
}

.settings-content {
  display: flex;
  flex-direction: column;
  gap: 20px;
}

.setting-group {
  background: rgba(0, 30, 60, 0.3);
  padding: 16px;
  border-radius: 8px;
}

.setting-group h4 {
  color: #a0d0ff;
  margin: 0 0 12px 0;
  font-size: 14px;
  font-weight: 600;
}

.setting-item {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 12px;
}

.setting-item:last-child {
  margin-bottom: 0;
}

.setting-label {
  color: #e0f7ff;
  font-size: 14px;
}

@keyframes pulse {
  0% {
    transform: scale(1);
    opacity: 1;
  }
  50% {
    transform: scale(1.05);
    opacity: 0.8;
  }
  100% {
    transform: scale(1);
    opacity: 1;
  }
}

@media (max-width: 1600px) {
  .main-content-grid {
    grid-template-columns: 1fr;
  }
  
  .right-section {
    display: grid;
    grid-template-columns: repeat(2, 1fr);
    gap: 16px;
  }
}

@media (max-width: 1200px) {
  .stats-grid {
    grid-template-columns: repeat(3, 1fr);
  }
  
  .right-section {
    grid-template-columns: 1fr;
  }
}

@media (max-width: 768px) {
  .stats-grid {
    grid-template-columns: repeat(2, 1fr);
  }
  
  .main-content-grid {
    gap: 16px;
  }
  
  .card-header {
    flex-direction: column;
    align-items: flex-start;
    gap: 12px;
  }
  
  .card-actions {
    width: 100%;
    justify-content: space-between;
  }
  
  .info-grid {
    grid-template-columns: 1fr;
  }
  
  .batch-actions {
    flex-direction: column;
    align-items: stretch;
  }
  
  .selected-count {
    text-align: center;
  }
  
  .action-buttons {
    justify-content: center;
  }
  
  .header-content {
    text-align: center;
  }
  
  .header-actions {
    flex-wrap: wrap;
    justify-content: center;
  }
}

@media (max-width: 480px) {
  .stats-grid {
    grid-template-columns: 1fr;
  }
  
  .stat-item {
    padding: 16px;
  }
  
  .card-body {
    padding: 16px;
  }
  
  .live-item {
    flex-direction: column;
  }
  
  .live-cover {
    width: 100%;
    height: 120px;
  }
  
  .header-actions {
    flex-direction: column;
    gap: 8px;
  }
  
  .header-actions button {
    width: 100%;
  }
}

.tech-dialog {
  background: rgba(0, 20, 40, 0.95) !important;
  border: 1px solid rgba(0, 150, 255, 0.3) !important;
  border-radius: 12px !important;
}

.tech-dialog .el-dialog__header {
  background: linear-gradient(90deg, rgba(0, 80, 150, 0.3), transparent);
  border-bottom: 1px solid rgba(0, 150, 255, 0.1);
  padding: 16px 20px;
}

.tech-dialog .el-dialog__title {
  color: #e0f7ff;
  font-size: 16px;
  font-weight: 600;
}

.tech-dialog .el-dialog__body {
  background: rgba(0, 10, 20, 0.8);
  color: #e0f7ff;
  padding: 20px;
}

.tech-dialog .el-dialog__footer {
  background: rgba(0, 20, 40, 0.8);
  border-top: 1px solid rgba(0, 150, 255, 0.1);
  padding: 16px 20px;
}

/* 培训课程列表表格 - 深色主题适配 */
.course-table {
  background: transparent;
  border-radius: 8px;
  overflow: hidden;
}

/* 表格头部样式 */
.course-table :deep(.el-table__header-wrapper) {
  background: rgba(0, 30, 60, 0.5);
}

.course-table :deep(.el-table__header) {
  background: transparent;
}

.course-table :deep(.el-table__header-wrapper th) {
  background: rgba(0, 60, 120, 0.4) !important;
  color: #00ccff !important;
  font-weight: 600;
  border-bottom: 1px solid rgba(0, 150, 255, 0.2) !important;
  padding: 12px 8px;
  font-size: 13px;
}

/* 表格行样式 */
.course-table :deep(.el-table__body-wrapper) {
  background: rgba(0, 20, 40, 0.3);
}

.course-table :deep(.el-table__row) {
  background: transparent !important;
  transition: all 0.3s ease;
}

.course-table :deep(.el-table__row:nth-child(even)) {
  background: rgba(0, 40, 80, 0.15) !important;
}

.course-table :deep(.el-table__row:hover) {
  background: rgba(0, 100, 180, 0.25) !important;
}

.course-table :deep(.el-table__row:hover > td) {
  background: transparent !important;
}

/* 单元格样式 */
.course-table :deep(td) {
  background: transparent !important;
  border-bottom: 1px solid rgba(0, 150, 255, 0.08) !important;
  color: #e0f7ff !important;
  padding: 12px 8px;
}

/* 选择框样式 */
.course-table :deep(.el-checkbox__inner) {
  background: rgba(0, 40, 80, 0.5);
  border-color: rgba(0, 150, 255, 0.4);
}

.course-table :deep(.el-checkbox__input.is-checked .el-checkbox__inner) {
  background: #00aaff;
  border-color: #00aaff;
}

/* 标签样式适配 */
.course-table :deep(.el-tag) {
  border: none;
  font-weight: 500;
}

.course-table :deep(.el-tag--success) {
  background: rgba(0, 200, 150, 0.2);
  color: #00ffaa;
}

.course-table :deep(.el-tag--warning) {
  background: rgba(255, 180, 0, 0.2);
  color: #ffcc00;
}

.course-table :deep(.el-tag--danger) {
  background: rgba(255, 80, 80, 0.2);
  color: #ff6666;
}

.course-table :deep(.el-tag--info) {
  background: rgba(100, 150, 200, 0.2);
  color: #80ccff;
}

/* 按钮样式适配 */
.course-table :deep(.el-button) {
  background: rgba(0, 80, 150, 0.3);
  border: 1px solid rgba(0, 150, 255, 0.3);
  color: #a0d0ff;
  transition: all 0.3s ease;
}

.course-table :deep(.el-button:hover) {
  background: rgba(0, 120, 200, 0.4);
  border-color: rgba(0, 200, 255, 0.5);
  color: #e0f7ff;
}

.course-table :deep(.el-button--primary) {
  background: rgba(0, 150, 255, 0.3);
  border-color: rgba(0, 200, 255, 0.4);
  color: #00ccff;
}

.course-table :deep(.el-button--primary:hover) {
  background: rgba(0, 200, 255, 0.4);
  border-color: #00ccff;
}

.course-table :deep(.el-button--success) {
  background: rgba(0, 200, 150, 0.3);
  border-color: rgba(0, 255, 200, 0.4);
  color: #00ffaa;
}

.course-table :deep(.el-button--success:hover) {
  background: rgba(0, 255, 200, 0.4);
  border-color: #00ffaa;
}

/* 评分组件样式 */
.course-table :deep(.el-rate__icon) {
  font-size: 14px;
  margin-right: 2px;
}

.course-table :deep(.el-rate__text) {
  color: #ffcc00;
  font-size: 12px;
}

/* 头像样式 */
.course-table :deep(.el-avatar) {
  background: linear-gradient(135deg, #00aaff, #0066cc);
  color: #fff;
  font-weight: 600;
}

/* 空状态样式 */
.course-table :deep(.el-table__empty-block) {
  background: rgba(0, 20, 40, 0.3);
}

.course-table :deep(.el-table__empty-text) {
  color: #6090b0;
}

/* 固定列样式 */
.course-table :deep(.el-table__fixed-right) {
  background: transparent;
}

.course-table :deep(.el-table__fixed-right::before) {
  background: transparent;
}

/* 滚动条样式 */
.course-table :deep(.el-table__body-wrapper::-webkit-scrollbar) {
  width: 8px;
  height: 8px;
}

.course-table :deep(.el-table__body-wrapper::-webkit-scrollbar-track) {
  background: rgba(0, 30, 60, 0.3);
  border-radius: 4px;
}

.course-table :deep(.el-table__body-wrapper::-webkit-scrollbar-thumb) {
  background: rgba(0, 150, 255, 0.4);
  border-radius: 4px;
}

.course-table :deep(.el-table__body-wrapper::-webkit-scrollbar-thumb:hover) {
  background: rgba(0, 200, 255, 0.5);
}

.pagination :deep(.el-pagination__sizes) {
  color: #a0d0ff;
}

.pagination :deep(.el-pagination__total) {
  color: #a0d0ff;
}

.pagination :deep(.el-pager li) {
  background: rgba(0, 40, 80, 0.5);
  color: #a0d0ff;
  border: 1px solid rgba(0, 150, 255, 0.3);
}

.pagination :deep(.el-pager li:hover) {
  background: rgba(0, 60, 120, 0.8);
  border-color: rgba(0, 150, 255, 0.5);
}

.pagination :deep(.el-pager li.active) {
  background: #409EFF;
  color: #fff;
  border-color: #409EFF;
}

.header-actions .el-button {
  border-radius: 6px;
  transition: all 0.3s;
}

.header-actions .el-button:hover {
  transform: translateY(-2px);
  box-shadow: 0 4px 12px rgba(0, 150, 255, 0.3);
}

.card-actions .el-select {
  background: rgba(0, 40, 80, 0.5);
  border: 1px solid rgba(0, 150, 255, 0.3);
  border-radius: 4px;
}

.card-actions .el-select :deep(.el-input__inner) {
  color: #e0f7ff;
  background: transparent;
}

.card-actions .el-select :deep(.el-input__prefix) {
  color: #a0d0ff;
}

.card-actions .el-input {
  background: rgba(0, 40, 80, 0.5);
  border: 1px solid rgba(0, 150, 255, 0.3);
  border-radius: 4px;
}

.card-actions .el-input :deep(.el-input__inner) {
  color: #e0f7ff;
  background: transparent;
}

.card-actions .el-input :deep(.el-input__prefix) {
  color: #a0d0ff;
}

.card-actions :deep(.el-checkbox__label) {
  color: #a0d0ff;
}

.card-actions :deep(.el-checkbox__input.is-checked .el-checkbox__inner) {
  background-color: #409EFF;
  border-color: #409EFF;
}

.learning-progress :deep(.el-progress__bar) {
  background: linear-gradient(90deg, #409EFF, #00dd88);
}

.learning-progress :deep(.el-progress__text) {
  color: #a0d0ff;
}

.course-rating :deep(.el-rate__icon) {
  font-size: 14px;
}

.course-rating :deep(.el-rate__text) {
  color: #a0d0ff;
  font-size: 12px;
  margin-left: 4px;
}

.el-tag {
  border-radius: 4px;
  font-size: 12px;
  padding: 2px 8px;
}

::-webkit-scrollbar {
  width: 8px;
  height: 8px;
}

::-webkit-scrollbar-track {
  background: rgba(0, 30, 60, 0.3);
  border-radius: 4px;
}

::-webkit-scrollbar-thumb {
  background: rgba(0, 150, 255, 0.5);
  border-radius: 4px;
}

::-webkit-scrollbar-thumb:hover {
  background: rgba(0, 150, 255, 0.8);
}
</style>
