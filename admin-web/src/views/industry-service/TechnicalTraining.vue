<!-- src/views/marine-supervision/TechnicalTraining.vue -->
<template>
  <div class="page-container">
    <!-- 页面标题 -->
    <div class="page-header">
      <div class="header-content">
        <h1 class="page-title">技术培训服务</h1>
        <p class="page-subtitle">提供专业水产养殖技术培训，提升从业者技能水平</p>
      </div>
      <div class="header-actions">
        <el-button type="primary" :icon="Plus" @click="addCourse">新增课程</el-button>
        <el-button type="success" :icon="Download" @click="exportData">导出数据</el-button>
        <el-button type="warning" :icon="Calendar" @click="viewSchedule">查看排期</el-button>
        <el-button type="info" :icon="Refresh" @click="refreshData">刷新</el-button>
      </div>
    </div>

    <!-- 培训统计概览 -->
    <div class="stats-grid">
      <div class="stat-item training-stat">
        <div class="stat-icon">📚</div>
        <div class="stat-value">48</div>
        <div class="stat-label">课程总数</div>
        <div class="stat-trend positive">+5</div>
      </div>
      <div class="stat-item training-stat">
        <div class="stat-icon">👨‍🏫</div>
        <div class="stat-value">28</div>
        <div class="stat-label">讲师数量</div>
        <div class="stat-trend positive">+3</div>
      </div>
      <div class="stat-item training-stat">
        <div class="stat-icon">👥</div>
        <div class="stat-value">1562</div>
        <div class="stat-label">培训人数</div>
        <div class="stat-trend positive">+128</div>
      </div>
      <div class="stat-item training-stat">
        <div class="stat-icon">🏆</div>
        <div class="stat-value">95%</div>
        <div class="stat-label">满意度</div>
        <div class="stat-trend positive">+2.5%</div>
      </div>
    </div>

    <!-- 主要内容区域 -->
    <div class="content-grid training-grid">
      <!-- 左侧：课程列表 -->
      <div class="left-column">
        <div class="tech-card">
          <div class="card-header">
            <h3>培训课程列表</h3>
            <div class="card-actions">
              <el-input v-model="courseSearch" placeholder="搜索课程..." size="small" style="width: 180px;" clearable>
                <template #prefix>
                  <el-icon><Search /></el-icon>
                </template>
              </el-input>
              <el-select v-model="courseType" size="small" style="width: 120px;">
                <el-option label="全部类型" value="all" />
                <el-option label="养殖技术" value="breeding" />
                <el-option label="疾病防治" value="disease" />
                <el-option label="水质管理" value="water" />
                <el-option label="设施操作" value="facility" />
              </el-select>
            </div>
          </div>
          <div class="card-body">
            <!-- 课程列表表格 -->
            <div class="course-table">
              <el-table :data="filteredCourses" class="data-table" style="width: 100%" stripe>
                <el-table-column type="selection" width="55" />
                <el-table-column prop="name" label="课程名称" width="250">
                  <template #default="scope">
                    <div class="course-name">
                      <div class="name-text">{{ scope.row.name }}</div>
                      <div class="name-category">{{ scope.row.category }}</div>
                    </div>
                  </template>
                </el-table-column>
                <el-table-column prop="instructor" label="讲师" width="120" />
                <el-table-column prop="time" label="时间" width="180">
                  <template #default="scope">
                    <div class="time-display">{{ scope.row.time }}</div>
                  </template>
                </el-table-column>
                <el-table-column prop="format" label="形式" width="100">
                  <template #default="scope">
                    <el-tag :type="getFormatTag(scope.row.format)" size="small">
                      {{ scope.row.format }}
                    </el-tag>
                  </template>
                </el-table-column>
                <el-table-column prop="enrolled" label="已报名" width="100">
                  <template #default="scope">
                    <div class="enrolled-display">{{ scope.row.enrolled }}/{{ scope.row.capacity }}</div>
                  </template>
                </el-table-column>
                <el-table-column prop="status" label="状态" width="100">
                  <template #default="scope">
                    <el-tag :type="getStatusTag(scope.row.status)" size="small">
                      {{ scope.row.status }}
                    </el-tag>
                  </template>
                </el-table-column>
                <el-table-column label="操作" width="150" fixed="right">
                  <template #default="scope">
                    <el-button size="small" @click="viewCourse(scope.row)">详情</el-button>
                    <el-button size="small" type="primary" @click="enrollCourse(scope.row)"
                               :disabled="scope.row.status !== '报名中'">
                      报名
                    </el-button>
                  </template>
                </el-table-column>
              </el-table>
            </div>

            <div class="table-actions">
              <el-button type="primary" :icon="Plus" @click="batchEnroll">批量报名</el-button>
              <el-button type="success" :icon="Download" @click="downloadMaterials">下载资料</el-button>
              <el-button type="warning" :icon="Share" @click="shareCourses">分享课程</el-button>
            </div>
          </div>
        </div>

        <!-- 我的学习记录 -->
        <div class="tech-card">
          <div class="card-header">
            <h3>我的学习记录</h3>
            <div class="card-actions">
              <el-select v-model="learningStatus" size="small" style="width: 120px;">
                <el-option label="全部" value="all" />
                <el-option label="进行中" value="ongoing" />
                <el-option label="已完成" value="completed" />
              </el-select>
            </div>
          </div>
          <div class="card-body">
            <div class="learning-stats">
              <div class="stat-card">
                <div class="stat-icon">📜</div>
                <div class="stat-value">5</div>
                <div class="stat-label">已完成课程</div>
              </div>
              <div class="stat-card">
                <div class="stat-icon">⏱️</div>
                <div class="stat-value">24小时</div>
                <div class="stat-label">累计学时</div>
              </div>
              <div class="stat-card">
                <div class="stat-icon">🏆</div>
                <div class="stat-value">2</div>
                <div class="stat-label">获得证书</div>
              </div>
              <div class="stat-card">
                <div class="stat-icon">📈</div>
                <div class="stat-value">86%</div>
                <div class="stat-label">学习进度</div>
              </div>
            </div>

            <div class="certificate-showcase">
              <div class="certificate-item">
                <div class="certificate-icon">🏆</div>
                <div class="certificate-info">
                  <div class="certificate-title">水产养殖技术员证书</div>
                  <div class="certificate-date">颁发日期: 2024-01-15</div>
                </div>
                <el-button size="small" type="primary" @click="viewCertificate">查看证书</el-button>
              </div>
            </div>
          </div>
        </div>
      </div>

      <!-- 右侧：讲师团队与直播 -->
      <div class="right-column">
        <!-- 讲师团队 -->
        <div class="tech-card">
          <div class="card-header">
            <h3>讲师团队</h3>
            <div class="card-actions">
              <el-button type="text" :icon="Refresh" @click="refreshInstructors">刷新</el-button>
            </div>
          </div>
          <div class="card-body">
            <div class="instructor-grid">
              <div v-for="instructor in instructors" :key="instructor.id" class="instructor-card">
                <div class="instructor-avatar">
                  <el-avatar :size="60" :src="instructor.avatar" />
                </div>
                <div class="instructor-info">
                  <div class="instructor-name">{{ instructor.name }}</div>
                  <div class="instructor-title">{{ instructor.title }}</div>
                  <div class="instructor-specialty">{{ instructor.specialty }}</div>
                  <div class="instructor-rating">
                    <el-rate v-model="instructor.rating" disabled show-score text-color="#ff9900" />
                  </div>
                </div>
                <div class="instructor-actions">
                  <el-button size="small" @click="viewInstructor(instructor)">详情</el-button>
                </div>
              </div>
            </div>
          </div>
        </div>

        <!-- 直播培训 -->
        <div class="tech-card">
          <div class="card-header">
            <h3>直播培训</h3>
            <div class="card-actions">
              <el-button type="danger" size="small" :icon="VideoPlay">进入直播间</el-button>
            </div>
          </div>
          <div class="card-body">
            <div class="live-training">
              <div class="live-preview">
                <div class="live-title">水产疾病防治专题直播</div>
                <div class="live-info">
                  <div class="info-item">
                    <el-icon><Clock /></el-icon>
                    <span>今天 14:00-16:00</span>
                  </div>
                  <div class="info-item">
                    <el-icon><User /></el-icon>
                    <span>李教授</span>
                  </div>
                </div>
                <div class="live-status">
                  <div class="status-badge live">直播中</div>
                  <div class="viewer-count">👥 1,245人在线</div>
                </div>
                <div class="live-actions">
                  <el-button type="primary" size="small" :icon="VideoPlay">进入直播</el-button>
                  <el-button size="small" :icon="Share">分享</el-button>
                </div>
              </div>
            </div>
          </div>
        </div>

        <!-- 培训排行 -->
        <div class="tech-card">
          <div class="card-header">
            <h3>培训排行榜</h3>
            <div class="card-actions">
              <el-select v-model="rankType" size="small" style="width: 120px;">
                <el-option label="本月" value="month" />
                <el-option label="本季度" value="quarter" />
                <el-option label="本年" value="year" />
              </el-select>
            </div>
          </div>
          <div class="card-body">
            <div class="ranking-list">
              <div v-for="(item, index) in rankings" :key="item.id" class="ranking-item">
                <div class="ranking-rank">
                  <div class="rank-number" :class="{ 'top-3': index < 3 }">{{ index + 1 }}</div>
                </div>
                <div class="ranking-info">
                  <div class="ranking-name">{{ item.name }}</div>
                  <div class="ranking-department">{{ item.department }}</div>
                </div>
                <div class="ranking-score">
                  <div class="score-value">{{ item.score }}分</div>
                  <div class="score-progress">
                    <el-progress :percentage="item.percentage" :show-text="false" />
                  </div>
                </div>
              </div>
            </div>
          </div>
        </div>
      </div>
    </div>

    <!-- 控制面板 -->
    <div class="control-panel">
      <div class="panel-title">培训设置</div>
      <div class="panel-controls">
        <div class="control-group">
          <div class="control-label">自动提醒</div>
          <el-switch v-model="autoRemind" active-text="开启" inactive-text="关闭" />
        </div>
        <div class="control-group">
          <div class="control-label">学习提醒时间</div>
          <el-time-picker v-model="remindTime" size="small" style="width: 140px;" placeholder="选择时间" />
        </div>
        <div class="control-group">
          <div class="control-label">证书自动更新</div>
          <el-switch v-model="certUpdate" active-text="开启" inactive-text="关闭" />
        </div>
        <div class="control-group">
          <div class="control-label">学习数据同步</div>
          <el-switch v-model="dataSync" active-text="开启" inactive-text="关闭" />
        </div>
        <el-button type="primary" :icon="Setting" @click="saveSettings">保存设置</el-button>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, computed } from 'vue'
import {
  Plus, Download, Calendar, Refresh, Search,
  Share, VideoPlay, Clock, User, Setting
} from '@element-plus/icons-vue'
import { ElMessage, ElMessageBox } from 'element-plus'

// 数据定义和方法实现与PolicyDocking类似，保持一致的风格
// 这里省略详细的JavaScript代码实现
</script>

<style scoped>
@import '@/styles/page-styles.scss';

/* 培训统计卡片 */
.training-stat {
  background: linear-gradient(135deg, rgba(100, 200, 200, 0.25), rgba(50, 150, 150, 0.35));
}

/* 其他样式定义与PolicyDocking类似，保持一致的风格 */
</style>