<template>
  <div class="page-container ai-decision-index">
    <div class="page-header">
      <div class="header-content">
        <h1 class="page-title">AI决策中心</h1>
        <p class="page-subtitle">智能分析 · 科学决策 · 精准养殖</p>
      </div>
    </div>

    <div class="module-grid">
      <div class="module-card" @click="navigateTo('/ai-decision/water-quality-prediction')">
        <div class="module-icon">💧</div>
        <div class="module-info">
          <h3>水质预测</h3>
          <p>AI预测水质变化趋势</p>
        </div>
      </div>
      <div class="module-card" @click="navigateTo('/ai-decision/fish-health-assessment')">
        <div class="module-icon">🐟</div>
        <div class="module-info">
          <h3>鱼群健康评估</h3>
          <p>智能诊断鱼群健康状况</p>
        </div>
      </div>
      <div class="module-card" @click="navigateTo('/ai-decision/farming-recommendation')">
        <div class="module-icon">💡</div>
        <div class="module-info">
          <h3>养殖建议</h3>
          <p>科学养殖决策支持</p>
        </div>
      </div>
      <div class="module-card" @click="navigateTo('/ai-decision/violation-detection')">
        <div class="module-icon">🚨</div>
        <div class="module-info">
          <h3>违规检测</h3>
          <p>AI识别违规行为</p>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { useRouter } from 'vue-router'

const router = useRouter()

const navigateTo = (path) => {
  router.push(path)
}
</script>

<style scoped>
.ai-decision-index {
  padding: 20px;
}

.page-header {
  margin-bottom: 30px;
}

.page-title {
  font-size: 28px;
  color: #e0f7ff;
  margin: 0;
}

.page-subtitle {
  font-size: 14px;
  color: rgba(160, 208, 255, 0.7);
  margin: 8px 0 0;
}

.module-grid {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 20px;
}

.module-card {
  background: rgba(10, 30, 60, 0.5);
  border-radius: 16px;
  padding: 30px;
  display: flex;
  align-items: center;
  gap: 20px;
  border: 1px solid rgba(0, 150, 255, 0.3);
  cursor: pointer;
  transition: all 0.3s;
}

.module-card:hover {
  border-color: #00ffff;
  transform: translateY(-5px);
  box-shadow: 0 10px 30px rgba(0, 255, 255, 0.2);
}

.module-icon {
  font-size: 48px;
}

.module-info h3 {
  color: #e0f7ff;
  font-size: 18px;
  margin: 0 0 8px;
}

.module-info p {
  color: rgba(160, 208, 255, 0.7);
  font-size: 14px;
  margin: 0;
}
</style>
