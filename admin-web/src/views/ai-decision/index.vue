<template>
  <div class="page-container ai-decision-index">
    <div class="page-header">
      <div class="header-content">
        <h1 class="page-title">AI决策中心</h1>
        <p class="page-subtitle">智能分析 · 科学决策 · 精准养殖</p>
      </div>
    </div>

    <!-- 核心功能：AI智能问答 -->
    <div class="core-feature" @click="navigateTo('/ai-decision/ai-qa')">
      <div class="core-icon">
        <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
          <path d="M12 2a10 10 0 1 0 10 10A10 10 0 0 0 12 2z"/>
          <path d="M12 16v-4M12 8h.01"/>
        </svg>
      </div>
      <div class="core-content">
        <div class="core-badge">核心功能</div>
        <h2 class="core-title">AI智能问答系统</h2>
        <p class="core-desc">基于DeepSeek大模型，为政府、专家、服务商、养殖户提供精准、实时、场景化的智能服务</p>
        <div class="core-features">
          <span class="feature-tag">👨‍🌾 养殖户服务</span>
          <span class="feature-tag">👨‍🔬 专家支持</span>
          <span class="feature-tag">🏢 服务商优化</span>
          <span class="feature-tag">🏛️ 政府监管</span>
        </div>
      </div>
      <div class="core-arrow">
        <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
          <path d="M5 12h14M12 5l7 7-7 7"/>
        </svg>
      </div>
    </div>

    <div class="section-title">AI分析工具</div>
    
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
  min-height: calc(100vh - 120px);
  background: linear-gradient(135deg, #0F172A 0%, #1E293B 100%);
  font-family: 'PingFang SC', 'Microsoft YaHei', sans-serif;
}

.page-header {
  margin-bottom: 24px;
}

.page-title {
  font-size: 28px;
  color: #fff;
  margin: 0;
  font-weight: 600;
}

.page-subtitle {
  font-size: 14px;
  color: #94A3B8;
  margin: 8px 0 0;
}

/* 核心功能卡片 - 与AIQA页面按钮样式一致 */
.core-feature {
  background: linear-gradient(135deg, rgba(99, 102, 241, 0.2) 0%, rgba(139, 92, 246, 0.2) 100%);
  border: 1px solid rgba(99, 102, 241, 0.4);
  border-radius: 16px;
  padding: 24px 30px;
  display: flex;
  align-items: center;
  gap: 24px;
  cursor: pointer;
  transition: all 0.3s cubic-bezier(0.4, 0, 0.2, 1);
  margin-bottom: 24px;
  position: relative;
  overflow: hidden;
}

.core-feature::before {
  content: '';
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background: linear-gradient(135deg, rgba(99, 102, 241, 0.1) 0%, rgba(139, 92, 246, 0.1) 100%);
  opacity: 0;
  transition: opacity 0.3s ease;
}

.core-feature:hover {
  border-color: #6366F1;
  transform: translateY(-3px);
  box-shadow: 0 8px 30px rgba(99, 102, 241, 0.4);
}

.core-feature:hover::before {
  opacity: 1;
}

.core-icon {
  width: 64px;
  height: 64px;
  border-radius: 16px;
  background: linear-gradient(135deg, #6366F1, #8B5CF6);
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
  position: relative;
  z-index: 1;
  transition: all 0.3s ease;
}

.core-feature:hover .core-icon {
  transform: scale(1.05);
  box-shadow: 0 4px 16px rgba(99, 102, 241, 0.4);
}

.core-icon svg {
  width: 32px;
  height: 32px;
  color: #fff;
}

.core-content {
  flex: 1;
  position: relative;
  z-index: 1;
}

.core-badge {
  display: inline-block;
  padding: 4px 12px;
  background: rgba(99, 102, 241, 0.3);
  border-radius: 6px;
  font-size: 11px;
  color: #A5B4FC;
  font-weight: 500;
  margin-bottom: 8px;
  letter-spacing: 0.5px;
}

.core-title {
  font-size: 20px;
  color: #fff;
  margin: 0 0 8px;
  font-weight: 600;
}

.core-desc {
  font-size: 13px;
  color: #94A3B8;
  margin: 0 0 12px;
  line-height: 1.6;
}

.core-features {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
}

.feature-tag {
  padding: 6px 14px;
  background: rgba(15, 23, 42, 0.6);
  border: 1px solid rgba(99, 102, 241, 0.2);
  border-radius: 12px;
  font-size: 12px;
  color: #CBD5E1;
  transition: all 0.3s ease;
}

.core-feature:hover .feature-tag {
  background: rgba(99, 102, 241, 0.15);
  border-color: rgba(99, 102, 241, 0.4);
}

.core-arrow {
  width: 48px;
  height: 48px;
  border-radius: 50%;
  background: rgba(99, 102, 241, 0.2);
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
  transition: all 0.3s cubic-bezier(0.4, 0, 0.2, 1);
  position: relative;
  z-index: 1;
}

.core-feature:hover .core-arrow {
  background: #6366F1;
  transform: translateX(4px);
}

.core-arrow svg {
  width: 22px;
  height: 22px;
  color: #A5B4FC;
  transition: color 0.3s ease;
}

.core-feature:hover .core-arrow svg {
  color: #fff;
}

.section-title {
  font-size: 16px;
  color: #94A3B8;
  margin-bottom: 16px;
  padding-left: 4px;
  font-weight: 500;
}

/* 模块卡片 - 与AIQA页面按钮样式一致 */
.module-grid {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 20px;
}

.module-card {
  background: rgba(30, 41, 59, 0.8);
  border-radius: 16px;
  padding: 24px;
  display: flex;
  align-items: center;
  gap: 16px;
  border: 1px solid rgba(99, 102, 241, 0.2);
  cursor: pointer;
  transition: all 0.3s cubic-bezier(0.4, 0, 0.2, 1);
  position: relative;
  overflow: hidden;
}

.module-card::before {
  content: '';
  position: absolute;
  inset: 0;
  background: linear-gradient(135deg, rgba(99, 102, 241, 0.1) 0%, rgba(139, 92, 246, 0.1) 100%);
  opacity: 0;
  transition: opacity 0.3s ease;
}

.module-card:hover {
  border-color: #6366F1;
  transform: translateY(-4px);
  box-shadow: 0 8px 30px rgba(99, 102, 241, 0.3);
}

.module-card:hover::before {
  opacity: 1;
}

.module-icon {
  font-size: 40px;
  position: relative;
  z-index: 1;
  transition: transform 0.3s ease;
}

.module-card:hover .module-icon {
  transform: scale(1.1);
}

.module-info {
  position: relative;
  z-index: 1;
}

.module-info h3 {
  color: #fff;
  font-size: 16px;
  margin: 0 0 6px;
  font-weight: 600;
}

.module-info p {
  color: #94A3B8;
  font-size: 13px;
  margin: 0;
}

/* 添加进入动画 */
@keyframes fadeInUp {
  from {
    opacity: 0;
    transform: translateY(20px);
  }
  to {
    opacity: 1;
    transform: translateY(0);
  }
}

.core-feature,
.module-card {
  animation: fadeInUp 0.5s ease forwards;
}

.module-card:nth-child(1) { animation-delay: 0.1s; }
.module-card:nth-child(2) { animation-delay: 0.2s; }
.module-card:nth-child(3) { animation-delay: 0.3s; }
.module-card:nth-child(4) { animation-delay: 0.4s; }
</style>
