<template>
  <div class="add-feed-container">
    <div class="page-header">
      <el-button type="text" @click="$router.go(-1)">
        <el-icon><ArrowLeft /></el-icon>
      </el-button>
      <h1>添加投喂记录</h1>
      <el-button type="primary" @click="submitForm">
        保存
      </el-button>
    </div>
    
    <div class="form-container">
      <el-form ref="formRef" :model="formData" label-width="80px">
        <!-- 养殖网箱选择 -->
        <el-form-item label="养殖网箱" prop="cageId" :required="true">
          <el-select v-model="formData.cageId" placeholder="请选择养殖网箱">
            <el-option
              v-for="cage in cages"
              :key="cage.id"
              :label="cage.name"
              :value="cage.id"
            />
          </el-select>
        </el-form-item>
        
        <!-- 投喂时间 -->
        <el-form-item label="投喂时间" prop="feedTime" :required="true">
          <el-date-picker
            v-model="formData.feedTime"
            type="datetime"
            placeholder="请选择投喂时间"
            style="width: 100%"
            value-format="YYYY-MM-DD HH:mm:ss"
          />
        </el-form-item>
        
        <!-- 饲料类型 -->
        <el-form-item label="饲料类型" prop="feedType" :required="true">
          <el-select v-model="formData.feedType" placeholder="请选择饲料类型">
            <el-option
              v-for="feed in feeds"
              :key="feed.id"
              :label="feed.name"
              :value="feed.id"
            />
          </el-select>
        </el-form-item>
        
        <!-- 投喂量 -->
        <el-form-item label="投喂量" prop="amount" :required="true">
          <el-input-number
            v-model="formData.amount"
            :min="0"
            :step="0.1"
            :precision="1"
            placeholder="请输入投喂量"
            style="width: 100%"
          />
          <span class="unit">kg</span>
        </el-form-item>
        
        <!-- 投喂人 -->
        <el-form-item label="投喂人" prop="feeder">
          <el-input
            v-model="formData.feeder"
            placeholder="请输入投喂人姓名"
          />
        </el-form-item>
        
        <!-- 备注 -->
        <el-form-item label="备注" prop="remarks">
          <el-input
            v-model="formData.remarks"
            type="textarea"
            :rows="3"
            placeholder="请输入备注信息"
          />
        </el-form-item>
      </el-form>
      
      <!-- 离线状态提示 -->
      <div v-if="!isOnline" class="offline-tip">
        <el-icon class="warning-icon"><Warning /></el-icon>
        当前处于离线状态，记录将保存到本地，联网后自动同步
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { ArrowLeft, Warning } from '@element-plus/icons-vue'
import { submitFeedRecord } from '@/services/apiService'
import { saveFeedRecord } from '@/services/cacheService'

const formRef = ref(null)
const isOnline = ref(navigator.onLine)

// 表单数据
const formData = reactive({
  cageId: '',
  feedTime: new Date().toISOString().slice(0, 19).replace('T', ' '),
  feedType: '',
  amount: null,
  feeder: '',
  remarks: ''
})

// 下拉选项数据
const cages = ref([
  { id: 'cage_001', name: '网箱1号' },
  { id: 'cage_002', name: '网箱2号' },
  { id: 'cage_003', name: '网箱3号' }
])

const feeds = ref([
  { id: 'feed_001', name: '配合饲料' },
  { id: 'feed_002', name: '鲜活饵料' },
  { id: 'feed_003', name: '微生物饲料' }
])

// 网络状态监听
const updateNetworkStatus = () => {
  isOnline.value = navigator.onLine
}

// 提交表单
const submitForm = async () => {
  if (!formRef.value) return
  
  try {
    await formRef.value.validate()
    
    if (!isOnline.value) {
      // 离线状态下保存到本地
      await saveFeedRecord(formData)
      ElMessage.success('记录已保存到本地，联网后自动同步')
    } else {
      // 在线状态下提交到服务器
      await submitFeedRecord(formData)
      ElMessage.success('提交成功')
    }
    
    // 返回上一页
    setTimeout(() => {
      window.history.back()
    }, 1500)
  } catch (error) {
    console.error('提交失败:', error)
    ElMessage.error(isOnline.value ? '提交失败，请稍后重试' : '保存到本地失败')
  }
}

onMounted(() => {
  // 监听网络状态变化
  window.addEventListener('online', updateNetworkStatus)
  window.addEventListener('offline', updateNetworkStatus)
  
  // 在实际应用中，这里应该从服务器获取最新的网箱和饲料数据
  // getCages().then(data => { cages.value = data })
  // getFeeds().then(data => { feeds.value = data })
})
</script>

<style scoped>
.add-feed-container {
  min-height: 100vh;
  background-color: #f5f7fa;
  padding-bottom: 80px;
}

.page-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 16px;
  background-color: white;
  box-shadow: 0 2px 4px rgba(0, 0, 0, 0.1);
  position: sticky;
  top: 0;
  z-index: 10;
}

.page-header h1 {
  font-size: 18px;
  font-weight: 500;
  margin: 0;
}

.form-container {
  padding: 16px;
  background-color: white;
  margin: 16px;
  border-radius: 8px;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.05);
}

.unit {
  margin-left: 8px;
  color: #909399;
}

.offline-tip {
  margin-top: 16px;
  padding: 12px;
  background-color: #fff6e7;
  border: 1px solid #ffeaa7;
  border-radius: 4px;
  display: flex;
  align-items: center;
  gap: 8px;
  color: #e6a23c;
  font-size: 14px;
}

.warning-icon {
  color: #e6a23c;
}
</style>