<template>
  <div class="technical-training-container">
    <div class="el-card">
      <div class="el-card__header">
        <h3>技术培训管理</h3>
      </div>
      <div class="el-card__body">
        <!-- 搜索和筛选区 -->
        <div class="search-filter">
          <el-input
            v-model="searchKeyword"
            placeholder="搜索培训课程"
            clearable
            style="width: 300px; margin-right: 20px"
          >
            <template #prepend>
              <el-icon><Search /></el-icon>
            </template>
          </el-input>
          <el-select
            v-model="trainingType"
            placeholder="选择培训类型"
            style="width: 200px; margin-right: 20px"
            clearable
          >
            <el-option label="养殖技术" value="breeding" />
            <el-option label="病害防治" value="disease" />
            <el-option label="水质管理" value="water" />
            <el-option label="饲料营养" value="feed" />
          </el-select>
          <el-button type="primary" @click="handleSearch">
            <el-icon><Search /></el-icon> 搜索
          </el-button>
          <el-button type="success" @click="showAddDialog">
            <el-icon><Plus /></el-icon> 添加培训
          </el-button>
        </div>

        <!-- 热门课程区 -->
        <div class="hot-courses-section">
          <h4>热门培训课程</h4>
          <el-row :gutter="20">
            <el-col :xs="24" :sm="12" :md="8" :lg="6" v-for="course in hotCourses" :key="course.id">
              <el-card class="course-card" shadow="hover">
                <template #header>
                  <div class="card-header">
                    <span>{{ course.trainingTitle }}</span>
                    <el-tag size="small" type="primary">{{ course.trainingType }}</el-tag>
                  </div>
                </template>
                <div class="course-info">
                  <p>讲师: {{ course.trainingLecturer }}</p>
                  <p>时长: {{ course.trainingDuration }}分钟</p>
                  <p>浏览量: {{ course.viewCount }}</p>
                </div>
                <div class="course-actions">
                  <el-button size="small" type="primary" @click="handleStudy(course)">
                    <el-icon><VideoPlay /></el-icon> 在线学习
                  </el-button>
                  <el-button size="small" @click="handleViewDetails(course)">
                    <el-icon><View /></el-icon> 查看详情
                  </el-button>
                </div>
              </el-card>
            </el-col>
          </el-row>
        </div>

        <!-- 培训课程列表 -->
        <div class="courses-list-section">
          <h4>所有培训课程</h4>
          <el-table :data="coursesList" stripe style="width: 100%">
            <el-table-column prop="trainingTitle" label="课程标题" min-width="200" />
            <el-table-column prop="trainingType" label="课程类型" width="120" />
            <el-table-column prop="trainingLecturer" label="讲师" width="120" />
            <el-table-column prop="trainingTime" label="培训时间" width="180" :formatter="formatDate" />
            <el-table-column prop="trainingDuration" label="时长(分钟)" width="120" />
            <el-table-column prop="viewCount" label="浏览量" width="100" />
            <el-table-column prop="status" label="状态" width="100">
              <template #default="scope">
                <el-tag :type="scope.row.status === 1 ? 'success' : 'info'">
                  {{ scope.row.status === 1 ? '已发布' : '未发布' }}
                </el-tag>
              </template>
            </el-table-column>
            <el-table-column label="操作" width="180" fixed="right">
              <template #default="scope">
                <el-button size="small" type="primary" @click="handleStudy(scope.row)">
                  <el-icon><VideoPlay /></el-icon> 学习
                </el-button>
                <el-button size="small" @click="handleViewDetails(scope.row)">
                  <el-icon><View /></el-icon> 详情
                </el-button>
                <el-button size="small" type="danger" @click="handleDelete(scope.row)">
                  <el-icon><Delete /></el-icon> 删除
                </el-button>
              </template>
            </el-table-column>
          </el-table>

          <!-- 分页 -->
          <div class="pagination">
            <el-pagination
              @size-change="handleSizeChange"
              @current-change="handleCurrentChange"
              :current-page="currentPage"
              :page-sizes="[10, 20, 50, 100]"
              :page-size="pageSize"
              layout="total, sizes, prev, pager, next, jumper"
              :total="totalCount"
            />
          </div>
        </div>
      </div>
    </div>

    <!-- 培训课程详情对话框 -->
    <el-dialog
      v-model="dialogVisible"
      :title="dialogTitle"
      width="800px"
      :close-on-click-modal="false"
    >
      <div v-if="selectedCourse" class="course-details">
        <div class="course-header">
          <h3>{{ selectedCourse.trainingTitle }}</h3>
          <div class="course-meta">
            <el-tag size="large" :type="selectedCourse.status === 1 ? 'success' : 'info'">
              {{ selectedCourse.status === 1 ? '已发布' : '未发布' }}
            </el-tag>
            <span class="view-count">浏览量: {{ selectedCourse.viewCount }}</span>
          </div>
        </div>
        <div class="course-content">
          <div class="info-section">
            <h4>基本信息</h4>
            <el-descriptions :column="2" border>
              <el-descriptions-item label="培训类型">{{ selectedCourse.trainingType }}</el-descriptions-item>
              <el-descriptions-item label="培训讲师">{{ selectedCourse.trainingLecturer }}</el-descriptions-item>
              <el-descriptions-item label="培训时间">{{ formatDate(selectedCourse.trainingTime) }}</el-descriptions-item>
              <el-descriptions-item label="培训时长">{{ selectedCourse.trainingDuration }}分钟</el-descriptions-item>
            </el-descriptions>
          </div>
          <div class="content-section">
            <h4>培训内容</h4>
            <div v-html="selectedCourse.trainingContent" class="content-html"></div>
          </div>
          <div class="resources-section">
            <h4>培训资源</h4>
            <div class="resource-list">
              <div class="resource-item" v-if="selectedCourse.videoUrl">
                <el-icon class="resource-icon"><VideoCamera /></el-icon>
                <a :href="selectedCourse.videoUrl" target="_blank">培训视频</a>
              </div>
              <div class="resource-item" v-if="selectedCourse.coursewareUrl">
                <el-icon class="resource-icon"><Document /></el-icon>
                <a :href="selectedCourse.coursewareUrl" target="_blank">培训课件</a>
              </div>
            </div>
          </div>
        </div>
      </div>
      <template #footer>
        <div class="dialog-footer">
          <el-button @click="dialogVisible = false">关闭</el-button>
        </div>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { Search, Plus, VideoPlay, View, Delete, VideoCamera, Document } from '@element-plus/icons-vue'
import { ElMessage } from 'element-plus'

// 搜索和筛选条件
const searchKeyword = ref('')
const trainingType = ref('')

// 分页数据
const currentPage = ref(1)
const pageSize = ref(10)
const totalCount = ref(0)

// 课程列表
const coursesList = ref([])
const hotCourses = ref([])

// 对话框
const dialogVisible = ref(false)
const dialogTitle = ref('')
const selectedCourse = ref(null)

// 初始化加载数据
onMounted(() => {
  fetchHotCourses()
  fetchCoursesList()
})

// 获取热门课程
const fetchHotCourses = () => {
  // 模拟API请求
  hotCourses.value = [
    {
      id: 1,
      trainingTitle: '现代化养殖技术',
      trainingType: '养殖技术',
      trainingLecturer: '张教授',
      trainingDuration: 60,
      viewCount: 1200,
      status: 1
    },
    {
      id: 2,
      trainingTitle: '鱼类病害综合防治',
      trainingType: '病害防治',
      trainingLecturer: '李医生',
      trainingDuration: 90,
      viewCount: 950,
      status: 1
    },
    {
      id: 3,
      trainingTitle: '水质监测与管理',
      trainingType: '水质管理',
      trainingLecturer: '王工程师',
      trainingDuration: 45,
      viewCount: 800,
      status: 1
    },
    {
      id: 4,
      trainingTitle: '鱼类营养与饲料配方',
      trainingType: '饲料营养',
      trainingLecturer: '赵营养师',
      trainingDuration: 75,
      viewCount: 720,
      status: 1
    }
  ]
}

// 获取课程列表
const fetchCoursesList = () => {
  // 模拟API请求
  coursesList.value = [
    {
      id: 1,
      trainingTitle: '现代化养殖技术',
      trainingType: '养殖技术',
      trainingLecturer: '张教授',
      trainingTime: new Date('2026-01-10T14:00:00'),
      trainingDuration: 60,
      viewCount: 1200,
      status: 1,
      trainingContent: '<p>现代化养殖技术培训内容...</p>',
      videoUrl: '#',
      coursewareUrl: '#'
    },
    {
      id: 2,
      trainingTitle: '鱼类病害综合防治',
      trainingType: '病害防治',
      trainingLecturer: '李医生',
      trainingTime: new Date('2026-01-08T10:30:00'),
      trainingDuration: 90,
      viewCount: 950,
      status: 1,
      trainingContent: '<p>鱼类病害综合防治培训内容...</p>',
      videoUrl: '#',
      coursewareUrl: '#'
    },
    {
      id: 3,
      trainingTitle: '水质监测与管理',
      trainingType: '水质管理',
      trainingLecturer: '王工程师',
      trainingTime: new Date('2026-01-05T16:00:00'),
      trainingDuration: 45,
      viewCount: 800,
      status: 1,
      trainingContent: '<p>水质监测与管理培训内容...</p>',
      videoUrl: '#',
      coursewareUrl: '#'
    },
    {
      id: 4,
      trainingTitle: '鱼类营养与饲料配方',
      trainingType: '饲料营养',
      trainingLecturer: '赵营养师',
      trainingTime: new Date('2026-01-03T09:30:00'),
      trainingDuration: 75,
      viewCount: 720,
      status: 1,
      trainingContent: '<p>鱼类营养与饲料配方培训内容...</p>',
      videoUrl: '#',
      coursewareUrl: '#'
    },
    {
      id: 5,
      trainingTitle: '智能投喂技术应用',
      trainingType: '养殖技术',
      trainingLecturer: '刘工程师',
      trainingTime: new Date('2026-01-01T14:00:00'),
      trainingDuration: 60,
      viewCount: 580,
      status: 1,
      trainingContent: '<p>智能投喂技术应用培训内容...</p>',
      videoUrl: '#',
      coursewareUrl: '#'
    }
  ]
  totalCount.value = coursesList.value.length
}

// 搜索
const handleSearch = () => {
  currentPage.value = 1
  fetchCoursesList() // 实际应用中应根据搜索条件过滤数据
}

// 分页
const handleSizeChange = (size) => {
  pageSize.value = size
  fetchCoursesList()
}

const handleCurrentChange = (current) => {
  currentPage.value = current
  fetchCoursesList()
}

// 显示添加对话框
const showAddDialog = () => {
  dialogTitle.value = '添加培训课程'
  selectedCourse.value = null
  dialogVisible.value = true
}

// 查看课程详情
const handleViewDetails = (course) => {
  dialogTitle.value = '培训课程详情'
  selectedCourse.value = course
  dialogVisible.value = true
}

// 在线学习
const handleStudy = (course) => {
  ElMessage.success(`开始学习: ${course.trainingTitle}`)
  // 实际应用中应调用学习接口
}

// 删除课程
const handleDelete = (course) => {
  ElMessage.success(`删除课程: ${course.trainingTitle}`)
  // 实际应用中应调用删除接口
}

// 格式化日期
const formatDate = (date) => {
  if (!date) return ''
  return new Date(date).toLocaleString()
}
</script>

<style scoped>
.technical-training-container {
  padding: 20px;
}

.search-filter {
  display: flex;
  align-items: center;
  margin-bottom: 30px;
  flex-wrap: wrap;
  gap: 10px;
}

.hot-courses-section {
  margin-bottom: 30px;
}

.hot-courses-section h4 {
  margin-bottom: 20px;
  font-size: 18px;
  color: #333;
}

.course-card {
  height: 100%;
  display: flex;
  flex-direction: column;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.course-info {
  margin: 10px 0;
  flex: 1;
}

.course-actions {
  display: flex;
  justify-content: space-between;
  margin-top: 10px;
}

.courses-list-section h4 {
  margin-bottom: 20px;
  font-size: 18px;
  color: #333;
}

.pagination {
  margin-top: 20px;
  display: flex;
  justify-content: flex-end;
}

.course-details {
  padding: 20px;
}

.course-header {
  margin-bottom: 20px;
}

.course-header h3 {
  margin-bottom: 10px;
  color: #333;
}

.course-meta {
  display: flex;
  align-items: center;
  gap: 20px;
}

.view-count {
  font-size: 14px;
  color: #666;
}

.course-content {
  margin-top: 30px;
}

.info-section, .content-section, .resources-section {
  margin-bottom: 30px;
}

.content-html {
  border: 1px solid #eee;
  padding: 20px;
  min-height: 200px;
  border-radius: 4px;
}

.resource-list {
  display: flex;
  gap: 30px;
}

.resource-item {
  display: flex;
  align-items: center;
  gap: 10px;
}

.resource-icon {
  font-size: 24px;
  color: #409eff;
}

.resource-item a {
  color: #409eff;
  text-decoration: none;
}

.resource-item a:hover {
  text-decoration: underline;
}
</style>
