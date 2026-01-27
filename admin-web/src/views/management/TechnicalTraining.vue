<!-- src/views/management/TechnicalTraining.vue -->
<template>
  <div class="page-container">
    <!-- 页面标题 -->
    <div class="page-header">
      <div class="header-content">
        <h1 class="page-title">技术培训</h1>
        <p class="page-subtitle">构建在线技术培训与知识服务平台</p>
      </div>
      <div class="header-actions">
        <el-button type="primary" :icon="Plus" @click="addCourse">新增课程</el-button>
        <el-button type="warning" :icon="Refresh" @click="refreshData">刷新数据</el-button>
        <el-button type="success" :icon="Download" @click="exportReport">导出报告</el-button>
      </div>
    </div>

    <!-- 培训统计概览 -->
    <div class="stats-grid">
      <div class="stat-item">
        <div class="stat-icon">📚</div>
        <div class="stat-value">42</div>
        <div class="stat-label">培训课程数</div>
        <div class="stat-trend positive">+5</div>
      </div>
      <div class="stat-item">
        <div class="stat-icon">👥</div>
        <div class="stat-value">156</div>
        <div class="stat-label">参训人数</div>
        <div class="stat-trend positive">+12</div>
      </div>
      <div class="stat-item">
        <div class="stat-icon">📊</div>
        <div class="stat-value">89.2%</div>
        <div class="stat-label">完成率</div>
        <div class="stat-trend positive">+2.5%</div>
      </div>
      <div class="stat-item">
        <div class="stat-icon">⭐</div>
        <div class="stat-value">4.7</div>
        <div class="stat-label">平均评分</div>
        <div class="stat-trend positive">+0.2</div>
      </div>
    </div>

    <!-- 主要内容区域 -->
    <div class="content-grid">
      <!-- 课程列表 -->
      <div class="tech-card">
        <div class="card-header">
          <h3>培训课程列表</h3>
          <div class="card-actions">
            <el-input v-model="searchQuery" placeholder="搜索课程..." size="small" style="width: 200px;" clearable>
              <template #prefix>
                <el-icon><Search /></el-icon>
              </template>
            </el-input>
            <el-select v-model="categoryFilter" placeholder="筛选分类" size="small" style="margin-left: 10px;">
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
          <div class="course-table">
            <el-table :data="filteredCourses" class="data-table" style="width: 100%" stripe>
              <el-table-column prop="id" label="课程编号" width="100" />
              <el-table-column prop="title" label="课程标题" min-width="200">
                <template #default="scope">
                  <div class="course-title">{{ scope.row.title }}</div>
                </template>
              </el-table-column>
              <el-table-column prop="category" label="课程分类" width="120">
                <template #default="scope">
                  <el-tag :type="getCategoryTag(scope.row.category)" size="small">
                    {{ getCategoryText(scope.row.category) }}
                  </el-tag>
                </template>
              </el-table-column>
              <el-table-column prop="duration" label="课程时长" width="100">
                <template #default="scope">
                  <div class="course-duration">{{ scope.row.duration }}分钟</div>
                </template>
              </el-table-column>
              <el-table-column prop="instructor" label="讲师" width="120" />
              <el-table-column prop="participants" label="参训人数" width="100">
                <template #default="scope">
                  <div class="course-participants">{{ scope.row.participants }}人</div>
                </template>
              </el-table-column>
              <el-table-column prop="rating" label="评分" width="100">
                <template #default="scope">
                  <div class="course-rating">
                    <el-rate v-model="scope.row.rating" disabled show-score score-template="{{ value }}" />
                  </div>
                </template>
              </el-table-column>
              <el-table-column prop="status" label="状态" width="100">
                <template #default="scope">
                  <el-tag :type="getStatusTag(scope.row.status)" size="small">
                    {{ getStatusText(scope.row.status) }}
                  </el-tag>
                </template>
              </el-table-column>
              <el-table-column prop="createTime" label="创建时间" width="150" />
              <el-table-column label="操作" width="150" fixed="right">
                <template #default="scope">
                  <el-button size="small" type="primary" @click="handleViewDetail(scope.row)">详情</el-button>
                  <el-button size="small" type="warning" @click="handleEdit(scope.row)">编辑</el-button>
                  <el-button size="small" type="danger" @click="handleDelete(scope.row)">删除</el-button>
                </template>
              </el-table-column>
            </el-table>
          </div>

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

      <!-- 课程详情 -->
      <div class="tech-card" v-if="selectedCourse">
        <div class="card-header">
          <h3>课程详情</h3>
          <el-button type="text" :icon="Close" @click="selectedCourse = null">关闭</el-button>
        </div>
        <div class="card-body">
          <div class="course-detail">
            <div class="detail-item">
              <label>课程编号：</label>
              <span>{{ selectedCourse.id }}</span>
            </div>
            <div class="detail-item">
              <label>课程标题：</label>
              <span>{{ selectedCourse.title }}</span>
            </div>
            <div class="detail-item">
              <label>课程分类：</label>
              <el-tag :type="getCategoryTag(selectedCourse.category)" size="small">{{ getCategoryText(selectedCourse.category) }}</el-tag>
            </div>
            <div class="detail-item">
              <label>课程时长：</label>
              <span>{{ selectedCourse.duration }}分钟</span>
            </div>
            <div class="detail-item">
              <label>讲师：</label>
              <span>{{ selectedCourse.instructor }}</span>
            </div>
            <div class="detail-item">
              <label>参训人数：</label>
              <span>{{ selectedCourse.participants }}人</span>
            </div>
            <div class="detail-item">
              <label>评分：</label>
              <div class="course-rating">
                <el-rate v-model="selectedCourse.rating" disabled show-score score-template="{{ value }}" />
              </div>
            </div>
            <div class="detail-item">
              <label>状态：</label>
              <el-tag :type="getStatusTag(selectedCourse.status)" size="small">{{ getStatusText(selectedCourse.status) }}</el-tag>
            </div>
            <div class="detail-item">
              <label>创建时间：</label>
              <span>{{ selectedCourse.createTime }}</span>
            </div>
            <div class="detail-item full-width">
              <label>课程简介：</label>
              <div class="course-description">{{ selectedCourse.description }}</div>
            </div>
            <div class="detail-item full-width">
              <label>课程大纲：</label>
              <div class="course-outline">
                <ul>
                  <li v-for="(item, index) in selectedCourse.outline" :key="index">
                    {{ item }}
                  </li>
                </ul>
              </div>
            </div>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { Plus, Refresh, Download, Search, Close } from '@element-plus/icons-vue'
import { ElMessage, ElMessageBox } from 'element-plus'

// 数据
const searchQuery = ref('')
const categoryFilter = ref('')
const currentPage = ref(1)
const pageSize = ref(10)
const selectedCourse = ref(null)

// 培训课程数据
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
    createTime: '2024-01-10 09:00',
    description: '本课程详细介绍水产养殖过程中的水质管理技术，包括水质监测、调控和优化等内容。',
    outline: [
      '水质参数监测技术',
      '水质调控方法',
      '常见水质问题及解决方案',
      '水质优化案例分析'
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
    createTime: '2024-01-08 14:00',
    description: '本课程介绍水产养殖常见病害的识别、预防和治疗技术，帮助养殖户有效防控病害。',
    outline: [
      '常见病害识别技术',
      '病害预防措施',
      '病害治疗方法',
      '病害防控案例分析'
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
    createTime: '2024-01-05 10:00',
    description: '本课程介绍智能水产养殖技术的应用，包括物联网监测、智能投喂、自动化控制等内容。',
    outline: [
      '物联网技术在水产养殖中的应用',
      '智能投喂系统原理与操作',
      '自动化控制技术',
      '智能养殖案例分析'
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
    createTime: '2024-01-03 15:00',
    description: '本课程介绍水产饲料的营养组成和科学投喂技术，帮助养殖户提高饲料利用率和养殖效益。',
    outline: [
      '水产饲料营养组成',
      '科学投喂技术',
      '饲料选择与存储',
      '投喂案例分析'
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
    status: 'draft',
    createTime: '2024-01-01 11:00',
    description: '本课程解读当前水产养殖相关的政策法规，帮助养殖户了解合规要求和发展方向。',
    outline: [
      '水产养殖相关法律法规',
      '环保要求与合规管理',
      '产业政策与扶持措施',
      '案例分析与解读'
    ]
  }
])

// 计算属性
const filteredCourses = computed(() => {
  let result = courses
  
  // 搜索过滤
  if (searchQuery.value) {
    result = result.filter(course =>
      course.id.includes(searchQuery.value) ||
      course.title.toLowerCase().includes(searchQuery.value.toLowerCase()) ||
      course.instructor.toLowerCase().includes(searchQuery.value.toLowerCase())
    )
  }
  
  // 分类过滤
  if (categoryFilter.value) {
    result = result.filter(course => course.category === categoryFilter.value)
  }
  
  return result
})

// 方法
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

const addCourse = () => {
  ElMessage.info('新增培训课程功能开发中...')
}

const refreshData = () => {
  ElMessage.success('培训课程数据已刷新')
}

const exportReport = () => {
  ElMessage.success('培训课程报告导出成功')
}

const handleViewDetail = (course) => {
  selectedCourse.value = course
}

const handleEdit = (course) => {
  ElMessage.info('编辑培训课程功能开发中...')
}

const handleDelete = (course) => {
  ElMessageBox.confirm('确定要删除该课程吗？', '删除课程', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'danger'
  }).then(() => {
    const index = courses.findIndex(c => c.id === course.id)
    if (index !== -1) {
      courses.splice(index, 1)
      ElMessage.success('课程删除成功')
    }
  }).catch(() => {
    // 取消操作
  })
}

const handleSizeChange = (size) => {
  pageSize.value = size
  currentPage.value = 1
}

const handleCurrentChange = (current) => {
  currentPage.value = current
}

onMounted(() => {
  // 在实际应用中，这里应该从服务器获取最新数据
  // getCourses().then(data => {
  //   courses.value = data
  // })
})
</script>

<style scoped>
@import '@/styles/page-styles.scss';

/* 培训统计卡片特殊样式 */
.stat-item {
  background: linear-gradient(135deg, rgba(0, 100, 200, 0.25), rgba(0, 50, 150, 0.35));
}

/* 布局调整 */
.content-grid {
  display: grid;
  grid-template-columns: 1fr 400px;
  gap: 20px;
  margin-bottom: 20px;
}

/* 课程标题 */
.course-title {
  font-weight: 500;
  color: #303133;
}

/* 课程时长 */
.course-duration {
  color: #303133;
}

/* 参训人数 */
.course-participants {
  color: #303133;
}

/* 课程评分 */
.course-rating {
  display: flex;
  align-items: center;
}

/* 课程详情 */
.course-detail {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 15px;
}

.detail-item {
  display: flex;
  align-items: flex-start;
  gap: 10px;
}

.detail-item.full-width {
  grid-column: 1 / -1;
}

.detail-item label {
  font-weight: 500;
  color: #606266;
  min-width: 80px;
}

.detail-item span {
  color: #303133;
  flex: 1;
}

.course-description {
  background: #f5f7fa;
  padding: 10px;
  border-radius: 4px;
  color: #303133;
  line-height: 1.4;
  min-height: 80px;
}

.course-outline {
  background: #f5f7fa;
  padding: 10px;
  border-radius: 4px;
  color: #303133;
  line-height: 1.4;
  min-height: 100px;
}

.course-outline ul {
  margin: 0;
  padding-left: 20px;
}

.course-outline li {
  margin-bottom: 5px;
}

/* 分页 */
.pagination {
  margin-top: 20px;
  display: flex;
  justify-content: flex-end;
}

@media (max-width: 1200px) {
  .content-grid {
    grid-template-columns: 1fr;
  }
  
  .course-detail {
    grid-template-columns: 1fr;
  }
}
</style>
