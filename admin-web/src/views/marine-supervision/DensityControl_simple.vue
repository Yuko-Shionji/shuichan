<template>
  <div class="density-control-container">
    <!-- 页面标题 -->
    <div class="page-header">
      <h2>{{ $route.meta.title }}</h2>
      <div class="header-actions">
        <el-button 
          type="primary" 
          :icon="Download"
        >
          数据备份
        </el-button>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, onUnmounted } from 'vue'
import { ElMessage } from 'element-plus'
import { Download } from '@element-plus/icons-vue'

// 初始化
onMounted(() => {
  console.log('DensityControl mounted')
})

// 组件卸载时清理资源
onUnmounted(() => {
  console.log('DensityControl unmounted')
})
</script>

<style scoped>
.density-control-container {
  padding: 20px;
}

.page-header {
  margin-bottom: 20px;
  display: flex;
  justify-content: space-between;
  align-items: center;
}
</style>