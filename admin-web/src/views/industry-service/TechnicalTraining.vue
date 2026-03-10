<template>
  <div class="page-container technical-training-page">
    <!-- 压缩的头部 -->
    <div class="page-header">
      <div class="header-content">
        <h1 class="page-title">技术培训</h1>
        <p class="page-subtitle">构建在线技术培训与知识服务平台 - 培训赋能养殖</p>
      </div>
      <div class="header-actions">
        <el-button size="small" type="danger" :icon="Warning" @click="createFromFarmingIssue">从问题创建</el-button>
        <el-button size="small" type="primary" :icon="Plus" @click="addCourse">新增课程</el-button>
        <el-button size="small" type="success" :icon="Download" @click="exportReport">导出</el-button>
        <el-button size="small" type="warning" :icon="Setting" @click="showSettingsDialog = true">设置</el-button>
        <el-button size="small" :icon="Refresh" @click="refreshData" :loading="loading">刷新</el-button>
      </div>
    </div>

    <!-- 压缩的指标卡片 - 2行3列 -->
    <div class="stats-grid">
      <div class="stat-item course-stat" @click="drillDown('courses')">
        <div class="stat-icon">📚</div>
        <div class="stat-content">
          <div class="stat-value">{{ courseCount }}</div>
          <div class="stat-label">培训课程</div>
        </div>
        <div class="stat-trend positive">+{{ courseTrend }}</div>
      </div>
      <div class="stat-item participant-stat" @click="drillDown('participants')">
        <div class="stat-icon">👥</div>
        <div class="stat-content">
          <div class="stat-value">{{ participantCount }}</div>
          <div class="stat-label">参训人数</div>
        </div>
        <div class="stat-trend positive">+{{ participantTrend }}</div>
      </div>
      <div class="stat-item completion-stat" @click="drillDown('completion')">
        <div class="stat-icon">📊</div>
        <div class="stat-content">
          <div class="stat-value">{{ completionRate }}%</div>
          <div class="stat-label">完成率</div>
        </div>
        <div class="stat-trend positive">+{{ completionTrend }}%</div>
      </div>
      <div class="stat-item rating-stat" @click="drillDown('rating')">
        <div class="stat-icon">⭐</div>
        <div class="stat-content">
          <div class="stat-value">{{ avgRating }}</div>
          <div class="stat-label">平均评分</div>
        </div>
        <div class="stat-trend positive">+{{ ratingTrend }}</div>
      </div>
      <div class="stat-item satisfaction-stat" @click="drillDown('satisfaction')">
        <div class="stat-icon">😊</div>
        <div class="stat-content">
          <div class="stat-value">{{ satisfactionRate }}%</div>
          <div class="stat-label">满意度</div>
        </div>
        <div class="stat-trend positive">+{{ satisfactionTrend }}</div>
      </div>
    </div>

    <!-- 三列布局：左:中:右 = 2:4:2 -->
    <div class="three-col-layout">
      <!-- 左侧列 (2份) - 培训类型占比 + 讲师团队 -->
      <div class="col-left ">
        <!-- 培训类型占比卡片 -->
        <div class="tech-card chart-card">
          <div class="card-header">
            <h3>📊 培训类型占比</h3>
            <el-select v-model="chartPeriod" size="small" style="width: 70px;">
              <el-option label="本月" value="month" />
              <el-option label="季度" value="quarter" />
            </el-select>
          </div>
          <div class="card-body">
            <div ref="categoryChartRef" class="mini-chart"></div>
            <div class="type-legend-mini">
              <div class="legend-item" v-for="item in categoryData.slice(0, 3)" :key="item.name" @click="filterByCategory(item.name)">
                <span class="legend-color" :style="{ background: item.color }"></span>
                <span class="legend-name">{{ item.name }}</span>
                <span class="legend-value">{{ item.value }}</span>
              </div>
            </div>
          </div>
        </div>

        <!-- 讲师团队卡片 -->
        <div class="tech-card instructor-card">
          <div class="card-header">
            <h3>👨‍🏫 讲师团队</h3>
            <el-button size="small" type="primary" link @click="showInstructorDialog = true">全部</el-button>
          </div>
          <div class="card-body">
            <div class="instructor-list-mini">
              <div class="instructor-item" v-for="instructor in instructors" :key="instructor.id" @click="viewInstructorDetail(instructor)">
                <el-avatar :size="28">{{ instructor.name.charAt(0) }}</el-avatar>
                <div class="instructor-info">
                  <span class="instructor-name">{{ instructor.name }}</span>
                  <span class="instructor-courses">{{ instructor.courses }}门</span>
                </div>
              </div>
            </div>
          </div>
        </div>
      </div>

      <!-- 中间列 (4份) - 培训课程列表 -->
      <div class="col-center">
        <div class="tech-card course-list-card full-height">
          <div class="card-header">
            <h3>📝 培训课程列表</h3>
            <div class="card-actions">
              <el-checkbox v-model="showRecommendedOnly" size="small">仅推荐</el-checkbox>
              <el-input v-model="searchQuery" placeholder="搜索课程..." size="small" style="width: 120px;" clearable>
                <template #prefix><el-icon><Search /></el-icon></template>
              </el-input>
              <el-select v-model="categoryFilter" placeholder="分类" size="small" style="width: 80px;" @change="filterCourses">
                <el-option label="全部" value="" />
                <el-option label="养殖" value="breeding" />
                <el-option label="病害" value="disease" />
                <el-option label="水质" value="water" />
              </el-select>
            </div>
          </div>
          <div class="card-body">
            <div class="batch-actions" v-if="selectedCourses.length > 0">
              <span class="selected-count">已选 {{ selectedCourses.length }} 门</span>
              <el-button size="small" type="primary" @click="batchRegister">报名</el-button>
              <el-button size="small" type="success" @click="batchDownload">下载</el-button>
            </div>

            <el-table :data="filteredCourses" class="course-table" @selection-change="handleSelectionChange" :max-height="450">
              <el-table-column type="selection" width="35" />
              <el-table-column prop="id" label="编号" width="70">
                <template #default="scope">
                  <span class="course-code">{{ scope.row.id }}</span>
                </template>
              </el-table-column>
              <el-table-column prop="title" label="课程标题" min-width="180">
                <template #default="scope">
                  <div class="course-title">
                    <span class="title-text">{{ scope.row.title }}</span>
                    <el-tag v-if="scope.row.recommended" type="danger" size="small" effect="dark">荐</el-tag>
                  </div>
                </template>
              </el-table-column>
              <el-table-column prop="category" label="分类" width="70">
                <template #default="scope">
                  <el-tag :type="getCategoryTag(scope.row.category)" size="small" effect="dark">
                    {{ getCategoryText(scope.row.category).slice(0,2) }}
                  </el-tag>
                </template>
              </el-table-column>
              <el-table-column prop="instructor" label="讲师" width="80" />
              <el-table-column prop="rating" label="评分" width="70">
                <template #default="scope">
                  <span class="rating-value">{{ scope.row.rating }}</span>
                </template>
              </el-table-column>
              <el-table-column prop="status" label="状态" width="70">
                <template #default="scope">
                  <span class="status-badge" :class="scope.row.status">{{ getStatusText(scope.row.status) }}</span>
                </template>
              </el-table-column>
              <el-table-column label="操作" width="100" fixed="right">
                <template #default="scope">
                  <el-button size="small" link @click="handleViewDetail(scope.row)">详情</el-button>
                  <el-button size="small" type="primary" link @click="handleRegister(scope.row)" v-if="scope.row.status === 'published'">报名</el-button>
                </template>
              </el-table-column>
            </el-table>

            <div class="pagination-mini">
              <el-pagination
                v-model:current-page="currentPage"
                v-model:page-size="pageSize"
                :page-sizes="[10, 20]"
                :total="filteredCourses.length"
                layout="sizes, prev, pager, next"
                small
              />
            </div>
          </div>
        </div>
      </div>

      <!-- 右侧列 (2份) - 直播培训 + 我的学习记录 + 智能推荐 -->
      <div class="col-right">
        <!-- 直播培训卡片 -->
        <div class="tech-card live-card">
          <div class="card-header">
            <h3>📹 直播培训</h3>
            <el-select v-model="liveFilter" size="small" style="width: 70px;">
              <el-option label="全部" value="all" />
              <el-option label="直播" value="live" />
            </el-select>
          </div>
          <div class="card-body">
            <div class="live-list-mini">
              <div class="live-item" v-for="live in liveTrainings" :key="live.id" @click="viewLiveDetail(live)">
                <div class="live-cover" :class="live.status">
                  <span class="live-status">{{ live.statusText }}</span>
                </div>
                <div class="live-info">
                  <div class="live-title">{{ live.title }}</div>
                  <div class="live-meta">{{ live.instructor }} · {{ live.time }}</div>
                </div>
              </div>
            </div>
          </div>
        </div>

        <!-- 我的学习记录卡片 -->
        <div class="tech-card learning-card">
          <div class="card-header">
            <h3>📖 我的学习</h3>
            <el-button size="small" type="primary" link @click="showLearningRecordsDialog = true">更多</el-button>
          </div>
          <div class="card-body">
            <div class="learning-list-mini">
              <div class="learning-item" v-for="record in learningRecords" :key="record.id" @click="continueLearning(record)">
                <div class="learning-progress-mini">
                  <el-progress :percentage="record.progress" :stroke-width="4" :show-text="false" />
                </div>
                <div class="learning-info">
                  <span class="learning-title">{{ record.courseTitle }}</span>
                  <span class="learning-percent">{{ record.progress }}%</span>
                </div>
              </div>
            </div>
          </div>
        </div>

        <!-- 智能推荐卡片 -->
        <div class="tech-card recommendation-card">
          <div class="card-header">
            <h3>🤖 智能推荐</h3>
            <el-button size="small" :icon="Refresh" circle @click="refreshRecommendations"></el-button>
          </div>
          <div class="card-body">
            <div class="recommendation-list-mini">
              <div class="recommendation-item" v-for="rec in recommendations" :key="rec.id" @click="viewRecommendedCourse(rec)">
                <div class="rec-reason">{{ rec.reason }}</div>
                <div class="rec-course">{{ rec.courseTitle }}</div>
                <div class="rec-score">{{ rec.score }}%</div>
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
    // 确保容器有尺寸
    const container = categoryChartRef.value
    if (container.clientWidth === 0 || container.clientHeight === 0) {
      // 如果容器还没有尺寸，等待下一帧再初始化
      setTimeout(() => initCategoryChart(), 50)
      return
    }
    
    categoryChart = echarts.init(container)
    
    const option = {
      tooltip: {
        trigger: 'item',
        formatter: '{b}: {c}门 ({d}%)'
      },
      legend: {
        show: false // 隐藏图例，因为你已经有自定义图例了
      },
      series: [
        {
          name: '培训类型',
          type: 'pie',
          radius: ['40%', '70%'],
          avoidLabelOverlap: false,
          itemStyle: {
            borderRadius: 10,
            borderColor: 'transparent',
            borderWidth: 2
          },
          label: {
            show: false
          },
          emphasis: {
            scale: false,
            label: {
              show: false
            }
          },
          data: categoryData.value
        }
      ]
    }
    
    categoryChart.setOption(option)
    
    // 添加窗口大小变化监听
    const resizeHandler = () => {
      categoryChart?.resize()
    }
    window.addEventListener('resize', resizeHandler)
    
    // 组件卸载时清理
    onUnmounted(() => {
      window.removeEventListener('resize', resizeHandler)
      categoryChart?.dispose()
    })
  }
}

// 在 onMounted 中调用
onMounted(() => {
  nextTick(() => {
    initCategoryChart()
  })
})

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
  grid-template-columns: repeat(5, 1fr);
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

/* ===== 三列布局：左:中:右 = 2:4:2 ===== */
.three-col-layout {
  flex: 1;
  display: grid;
  grid-template-columns: 2fr 4fr 2fr;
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

.col-left {
  display: flex;
  flex-direction: column;
  gap: 12px;
  min-width: 0;
  min-height: 0;
  overflow: hidden;
}

/* 如果你想让培训类型占比和讲师团队有不同的占比 */
.col-left .tech-card:first-child {
  flex: 2; /* 培训类型占比占2份 */
}

.col-left .tech-card:last-child {
  flex: 1; /* 讲师团队占1份 */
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

/* ===== 左侧：迷你图表 ===== */
.mini-chart {
  flex: 1;
  width: 100%;
  min-height: 0; /* 重要：允许收缩 */
  height: 100%; /* 确保有高度 */
}

.type-legend-mini {
  flex-shrink: 0; /* 防止被压缩 */
  display: flex;
  flex-wrap: wrap;
  gap: 6px;
  margin-top: 8px;
  padding-top: 6px;
  border-top: 1px solid rgba(64, 158, 255, 0.1);
}

.type-legend-mini .legend-item {
  display: flex;
  align-items: center;
  gap: 4px;
  font-size: 9px;
  padding: 2px 4px;
  background: rgba(0, 30, 60, 0.4);
  border-radius: 3px;
  cursor: pointer;
}

.legend-color {
  width: 6px;
  height: 6px;
  border-radius: 2px;
}

.legend-name {
  color: #a0d0ff;
}

.legend-value {
  color: #00ffff;
  font-weight: 600;
}

/* ===== 左侧：讲师团队迷你 ===== */
.instructor-list-mini {
  display: flex;
  flex-direction: column;
  gap: 6px;
}

.instructor-list-mini .instructor-item {
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 4px 6px;
  background: rgba(0, 30, 60, 0.4);
  border-radius: 4px;
  cursor: pointer;
  transition: all 0.2s;
}

.instructor-list-mini .instructor-item:hover {
  background: rgba(64, 158, 255, 0.1);
}

.instructor-info {
  flex: 1;
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.instructor-name {
  font-size: 11px;
  color: #e0f7ff;
}

.instructor-courses {
  font-size: 9px;
  color: #00ffff;
}

/* ===== 中间：课程列表 ===== */
.course-list-card .card-body {
  padding: 8px;
  height: calc(100% - 45px);
  overflow-y: auto;
}

.course-code {
  font-size: 10px;
  color: #00ffff;
  font-family: monospace;
}

.course-title {
  display: flex;
  align-items: center;
  gap: 4px;
}

.title-text {
  font-size: 12px;
  color: #e0f7ff;
}

.rating-value {
  font-size: 12px;
  color: #ffd700;
  font-weight: 600;
}

.status-badge {
  font-size: 10px;
  padding: 2px 6px;
  border-radius: 10px;
}

.status-badge.published {
  background: rgba(103, 194, 58, 0.2);
  color: #67c23a;
}

.status-badge.draft {
  background: rgba(230, 162, 60, 0.2);
  color: #e6a23c;
}

.status-badge.closed {
  background: rgba(144, 147, 153, 0.2);
  color: #909399;
}

.batch-actions {
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 6px 8px;
  background: rgba(64, 158, 255, 0.1);
  border-radius: 4px;
  margin-bottom: 8px;
  font-size: 11px;
}

.selected-count {
  color: #00ffff;
  flex: 1;
}

.pagination-mini {
  display: flex;
  justify-content: flex-end;
  margin-top: 8px;
  padding-top: 8px;
  border-top: 1px solid rgba(64, 158, 255, 0.1);
}

/* ===== 右侧：直播培训迷你 ===== */
.live-list-mini {
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.live-item {
  display: flex;
  gap: 8px;
  padding: 6px;
  background: rgba(0, 30, 60, 0.4);
  border-radius: 4px;
  cursor: pointer;
  transition: all 0.2s;
}

.live-item:hover {
  background: rgba(64, 158, 255, 0.1);
}

.live-cover {
  width: 40px;
  height: 40px;
  border-radius: 4px;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 9px;
  color: #fff;
}

.live-cover.upcoming {
  background: linear-gradient(135deg, #409eff, #0066cc);
}

.live-cover.live {
  background: linear-gradient(135deg, #f56c6c, #cc4444);
  animation: pulse 2s infinite;
}

.live-cover.replay {
  background: linear-gradient(135deg, #67c23a, #449d44);
}

.live-info {
  flex: 1;
  min-width: 0;
}

.live-title {
  font-size: 11px;
  color: #e0f7ff;
  margin-bottom: 2px;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

.live-meta {
  font-size: 8px;
  color: #8a9bb5;
}

/* ===== 右侧：学习记录迷你 ===== */
.learning-list-mini {
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.learning-item {
  display: flex;
  flex-direction: column;
  gap: 4px;
  padding: 6px;
  background: rgba(0, 30, 60, 0.4);
  border-radius: 4px;
  cursor: pointer;
  transition: all 0.2s;
}

.learning-item:hover {
  background: rgba(64, 158, 255, 0.1);
}

.learning-progress-mini {
  width: 100%;
}

.learning-info {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.learning-title {
  font-size: 10px;
  color: #a0d0ff;
}

.learning-percent {
  font-size: 10px;
  color: #00ffff;
  font-weight: 600;
}

/* ===== 右侧：智能推荐迷你 ===== */
.recommendation-list-mini {
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.recommendation-item {
  padding: 8px;
  background: rgba(0, 30, 60, 0.4);
  border-radius: 4px;
  border-left: 2px solid #409eff;
  cursor: pointer;
  transition: all 0.2s;
}

.recommendation-item:hover {
  background: rgba(64, 158, 255, 0.1);
  transform: translateX(2px);
}

.rec-reason {
  font-size: 9px;
  color: #8a9bb5;
  margin-bottom: 2px;
}

.rec-course {
  font-size: 11px;
  color: #e0f7ff;
  margin-bottom: 2px;
}

.rec-score {
  font-size: 9px;
  color: #00ffff;
  font-weight: 600;
}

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

:deep(.el-button.is-circle) {
  padding: 5px;
  width: 28px;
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

:deep(.el-table th) {
  font-weight: 600;
  color: #a0d0ff !important;
}

:deep(.el-table td) {
  border-bottom: 1px solid rgba(64, 158, 255, 0.05) !important;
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

:deep(.el-progress__bar) {
  background: linear-gradient(90deg, #409eff, #00ffff);
}

:deep(.el-progress__text) {
  color: #a0d0ff;
  font-size: 10px !important;
}

@keyframes pulse {
  0%, 100% { opacity: 1; }
  50% { opacity: 0.7; }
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
    grid-template-columns: 2fr 3.5fr 2fr;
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
    min-height: 300px;
  }
}


</style>
