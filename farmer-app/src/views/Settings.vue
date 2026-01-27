<template>
  <div class="settings-container">
    <div class="page-header">
      <h1>设置</h1>
    </div>
    
    <el-card class="settings-card" shadow="hover">
      <el-form label-width="100px">
        <el-form-item label="用户信息">
          <div class="user-info">
            <el-avatar :size="60" src="https://cube.elemecdn.com/0/88/03b0d39583f48206768a7534e55bcpng.png"></el-avatar>
            <div class="user-details">
              <h3>张三</h3>
              <p>养殖户</p>
            </div>
          </div>
        </el-form-item>
        
        <el-divider></el-divider>
        
        <el-form-item label="网络设置">
          <el-switch v-model="settings.autoSync" active-text="自动同步" inactive-text="手动同步" />
          <div class="sync-frequency">
            <span>同步频率:</span>
            <el-select v-model="settings.syncFrequency" placeholder="选择同步频率" style="width: 120px; margin-left: 8px;">
              <el-option label="5分钟" value="5" />
              <el-option label="15分钟" value="15" />
              <el-option label="30分钟" value="30" />
              <el-option label="1小时" value="60" />
            </el-select>
          </div>
        </el-form-item>
        
        <el-divider></el-divider>
        
        <el-form-item label="缓存管理">
          <div class="cache-info">
            <span>缓存大小:</span>
            <span class="cache-size">{{ cacheSize }}</span>
            <el-button type="danger" size="small" @click="clearCache">清除缓存</el-button>
          </div>
        </el-form-item>
        
        <el-divider></el-divider>
        
        <el-form-item label="关于">
          <div class="about-info">
            <p>版本: v1.0.0</p>
            <p>更新日期: 2026-01-15</p>
            <p>版权所有 © 2026 水产养殖管理系统</p>
          </div>
        </el-form-item>
      </el-form>
      
      <div class="logout-button">
        <el-button type="primary" @click="handleLogout">退出登录</el-button>
      </div>
    </el-card>
  </div>
</template>

<script setup>
import { ref, reactive } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { clearLocalCache } from '@/services/cacheService'

const router = useRouter()

const settings = reactive({
  autoSync: true,
  syncFrequency: '15'
})

const cacheSize = ref('12.5MB')

const clearCache = async () => {
  try {
    await clearLocalCache()
    cacheSize.value = '0MB'
    ElMessage.success('缓存已清除')
  } catch (error) {
    console.error('清除缓存失败:', error)
    ElMessage.error('清除缓存失败')
  }
}

const handleLogout = () => {
  // 清除本地存储
  localStorage.removeItem('token')
  localStorage.removeItem('username')
  
  // 跳转到登录页面
  router.push({ name: 'Login' })
  
  ElMessage.success('已退出登录')
}
</script>

<style scoped>
.settings-container {
  padding: 16px;
  padding-bottom: 80px;
}

.page-header h1 {
  font-size: 20px;
  font-weight: 500;
  margin-bottom: 16px;
  color: #303133;
}

.settings-card {
  background-color: white;
  border-radius: 8px;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.05);
}

.user-info {
  display: flex;
  align-items: center;
  gap: 16px;
}

.user-details h3 {
  font-size: 16px;
  font-weight: 500;
  margin: 0 0 4px 0;
}

.user-details p {
  font-size: 14px;
  color: #909399;
  margin: 0;
}

.sync-frequency {
  margin-top: 16px;
  display: flex;
  align-items: center;
}

.cache-info {
  display: flex;
  align-items: center;
  gap: 16px;
}

.cache-size {
  font-weight: 500;
  color: #409eff;
}

.about-info p {
  margin: 4px 0;
  color: #606266;
}

.logout-button {
  margin-top: 24px;
  text-align: center;
}
</style>