<template>
  <div class="error-page">
    <div class="error-content">
      <div class="error-code">404</div>
      <div class="error-message">页面不存在</div>
      <div class="error-description">抱歉，您访问的页面不存在或已被移除</div>
      <el-button type="primary" @click="goHome">返回首页</el-button>
    </div>
  </div>
</template>

<script setup>
import { useRouter } from 'vue-router'

const router = useRouter()

const goHome = () => {
  router.push('/')
}
</script>

<style scoped>
.error-page {
  height: 100vh;
  display: flex;
  justify-content: center;
  align-items: center;
  background: linear-gradient(135deg, #0a1628 0%, #1a2a4a 100%);
}

.error-content {
  text-align: center;
  padding: 40px;
}

.error-code {
  font-size: 120px;
  font-weight: 700;
  color: #00ffff;
  text-shadow: 0 0 30px rgba(0, 255, 255, 0.5);
  margin-bottom: 20px;
}

.error-message {
  font-size: 32px;
  color: #e0f7ff;
  margin-bottom: 15px;
}

.error-description {
  font-size: 16px;
  color: rgba(160, 208, 255, 0.7);
  margin-bottom: 30px;
}
</style>
