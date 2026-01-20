<!-- src/views/dashboard/Aquarium.vue -->
<template>
  <div class="aquarium-container" ref="aquariumRef">
    <!-- 玻璃效果 -->
    <div class="aquarium-glass">
      <!-- 鱼缸水体 -->
      <div class="aquarium-water" ref="waterRef">
        <!-- 水波效果 -->
        <div class="water-waves">
          <div class="wave wave-1"></div>
          <div class="wave wave-2"></div>
          <div class="wave wave-3"></div>
        </div>

        <!-- 子系统入口 -->
        <div class="system-portals">
          <div
              v-for="portal in movingPortals"
              :key="portal.id"
              class="portal"
              :style="portalStyle(portal)"
              @click="enterPortal(portal)"
              @mouseenter="highlightPortal(portal)"
              @mouseleave="resetPortal(portal)"
          >
            <div class="portal-glow"></div>
            <div class="portal-icon">{{ portal.icon }}</div>
            <div class="portal-label">{{ portal.label }}</div>
            <div class="portal-subtitle">{{ portal.subtitle }}</div>
            <div class="portal-badge" v-if="portal.badge">{{ portal.badge }}</div>
          </div>
        </div>

        <!-- 鱼群容器 -->
        <div class="fish-school" ref="fishContainer">
          <div
              v-for="(fish, index) in fishList"
              :key="index"
              class="fish"
              :style="fishStyle(fish)"
          >
            <div class="fish-body">
              <div class="fish-fin front"></div>
              <div class="fish-fin back"></div>
              <div class="fish-tail"></div>
              <div class="fish-eye"></div>
            </div>
          </div>
        </div>

        <!-- 背景小气泡 -->
        <div class="bubbles">
          <div
              v-for="n in 10"
              :key="n"
              class="bubble"
              :style="bubbleStyle(n)"
          ></div>
        </div>

        <!-- 珊瑚装饰 -->
        <div class="aquarium-coral">
          <div class="coral coral-1"></div>
          <div class="coral coral-2"></div>
          <div class="coral coral-3"></div>
        </div>
      </div>
    </div>

    <!-- 鱼缸底座 -->
    <div class="aquarium-stand">
      <div class="stand-base"></div>
      <div class="stand-support"></div>
    </div>

    <!-- 控制面板 -->
    <div class="aquarium-controls">
      <div class="control-buttons">
        <el-button
            type="primary"
            circle
            size="small"
            @click="refreshFish"
            title="刷新鱼群"
        >
          <el-icon><Refresh /></el-icon>
        </el-button>
        <el-button
            type="success"
            circle
            size="small"
            @click="addFish"
            title="添加小鱼"
        >
          <el-icon><Plus /></el-icon>
        </el-button>
        <el-button
            type="warning"
            circle
            size="small"
            @click="toggleLight"
            title="切换灯光"
        >
          <el-icon><Sunny /></el-icon>
        </el-button>
        <el-button
            type="info"
            circle
            size="small"
            @click="togglePortalMovement"
            :title="portalMovement ? '暂停气泡移动' : '恢复气泡移动'"
        >
          <el-icon><VideoPlay v-if="!portalMovement" /><VideoPause v-if="portalMovement" /></el-icon>
        </el-button>
      </div>

      <div class="aquarium-info">
        <div class="info-item">
          <span class="info-label">鱼群数量:</span>
          <span class="info-value">{{ fishList.length }}</span>
        </div>
        <div class="info-item">
          <span class="info-label">系统状态:</span>
          <span class="info-value active">运行中</span>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, onUnmounted } from 'vue'
import { useRouter } from 'vue-router'
import { Refresh, Plus, Sunny, VideoPlay, VideoPause } from '@element-plus/icons-vue'

const router = useRouter()
const aquariumRef = ref(null)
const fishContainer = ref(null)
const waterRef = ref(null)
const isLightOn = ref(true)
const portalMovement = ref(true)
let animationFrameId = null

// 动态移动的门廊泡泡
const movingPortals = reactive([
  {
    id: 1,
    icon: '🌊',
    label: '海域监管',
    subtitle: '违规养殖识别',
    route: '/marine-supervision/illegal-breeding',
    x: 30,
    y: 20,
    vx: 0.05,
    vy: 0.03,
    radius: 100,
    highlighted: false,
    badge: 3
  },
  {
    id: 2,
    icon: '🎯',
    label: '精准养殖',
    subtitle: '环境监测',
    route: '/precision-breeding/environment-monitor',
    x: 70,
    y: 40,
    vx: -0.04,
    vy: 0.02,
    radius: 100,
    highlighted: false
  },
  {
    id: 3,
    icon: '🔍',
    label: '溯源管理',
    subtitle: '苗种溯源',
    route: '/traceability/seed-trace',
    x: 25,
    y: 65,
    vx: 0.03,
    vy: -0.04,
    radius: 100,
    highlighted: false
  },
  {
    id: 4,
    icon: '🚨',
    label: '应急管理',
    subtitle: '灾害预警',
    route: '/emergency-management/disaster-warning',
    x: 60,
    y: 70,
    vx: -0.05,
    vy: -0.02,
    radius: 100,
    highlighted: false,
    badge: 2
  },
  {
    id: 5,
    icon: '🏭',
    label: '产业服务',
    subtitle: '技术培训',
    route: '/industry-service/technical-training',
    x: 15,
    y: 35,
    vx: 0.02,
    vy: 0.05,
    radius: 100,
    highlighted: false
  }
])

// 鱼群数据
const fishList = reactive([])

// 生成鱼群
const generateFishSchool = () => {
  const fishCount = 12
  fishList.length = 0

  for (let i = 0; i < fishCount; i++) {
    fishList.push({
      id: i,
      size: 2 + Math.random() * 3,
      color: `hsl(${180 + Math.random() * 60}, 80%, 50%)`,
      speed: 0.5 + Math.random() * 1,
      top: 20 + Math.random() * 60,
      left: 10 + Math.random() * 80,
      direction: Math.random() > 0.5 ? 1 : -1,
      rotation: Math.random() * 10 - 5,
      swimDelay: Math.random() * 5,
      type: Math.floor(Math.random() * 3)
    })
  }
}

// 鱼样式
const fishStyle = (fish) => ({
  '--size': fish.size,
  '--color': fish.color,
  '--speed': fish.speed,
  '--top': fish.top,
  '--left': fish.left,
  '--direction': fish.direction,
  '--rotation': fish.rotation,
  '--delay': fish.swimDelay,
  '--type': fish.type
})

// 气泡样式
const bubbleStyle = (index) => ({
  '--size': 0.5 + Math.random() * 1.5,
  '--left': 5 + Math.random() * 90,
  '--delay': Math.random() * 5,
  '--duration': 8 + Math.random() * 15,
  '--sway': (Math.random() - 0.5) * 0.5
})

// 门廊泡泡样式
const portalStyle = (portal) => ({
  left: `${portal.x}%`,
  top: `${portal.y}%`,
  width: `${portal.radius * 2}px`,
  height: `${portal.radius * 2}px`,
  transform: `translate(-50%, -50%)`
})

// 检测碰撞
const checkCollisions = () => {
  for (let i = 0; i < movingPortals.length; i++) {
    const portalA = movingPortals[i]

    // 边界碰撞检测
    if (portalA.x <= portalA.radius * 0.01) {
      portalA.x = portalA.radius * 0.01
      portalA.vx = Math.abs(portalA.vx) * 0.8
    } else if (portalA.x >= 100 - portalA.radius * 0.01) {
      portalA.x = 100 - portalA.radius * 0.01
      portalA.vx = -Math.abs(portalA.vx) * 0.8
    }

    if (portalA.y <= portalA.radius * 0.01 + 10) {
      portalA.y = portalA.radius * 0.01 + 10
      portalA.vy = Math.abs(portalA.vy) * 0.8
    } else if (portalA.y >= 100 - portalA.radius * 0.01) {
      portalA.y = 100 - portalA.radius * 0.01
      portalA.vy = -Math.abs(portalA.vy) * 0.8
    }

    // 泡泡之间的碰撞检测
    for (let j = i + 1; j < movingPortals.length; j++) {
      const portalB = movingPortals[j]
      const dx = portalA.x - portalB.x
      const dy = portalA.y - portalB.y
      const distance = Math.sqrt(dx * dx + dy * dy)
      const minDistance = (portalA.radius + portalB.radius) * 0.01

      if (distance < minDistance) {
        const angle = Math.atan2(dy, dx)
        const sin = Math.sin(angle)
        const cos = Math.cos(angle)

        const tempVx = portalA.vx * 0.7
        const tempVy = portalA.vy * 0.7
        portalA.vx = portalB.vx * 0.7
        portalA.vy = portalB.vy * 0.7
        portalB.vx = tempVx
        portalB.vy = tempVy

        const overlap = minDistance - distance
        portalA.x += cos * overlap * 0.5
        portalA.y += sin * overlap * 0.5
        portalB.x -= cos * overlap * 0.5
        portalB.y -= sin * overlap * 0.5
      }
    }
  }
}

// 更新门廊泡泡位置
let lastUpdateTime = 0
const updateInterval = 20

const updatePortals = (timestamp) => {
  if (!portalMovement.value) return

  if (timestamp - lastUpdateTime > updateInterval) {
    lastUpdateTime = timestamp

    movingPortals.forEach(portal => {
      portal.x += portal.vx * 0.5
      portal.y += portal.vy * 0.5

      portal.vx += (Math.random() - 0.5) * 0.01
      portal.vy += (Math.random() - 0.5) * 0.01

      const maxSpeed = 0.08
      const speed = Math.sqrt(portal.vx * portal.vx + portal.vy * portal.vy)
      if (speed > maxSpeed) {
        portal.vx = (portal.vx / speed) * maxSpeed
        portal.vy = (portal.vy / speed) * maxSpeed
      }

      portal.vx *= 0.995
      portal.vy *= 0.995
    })

    checkCollisions()
  }
}

// 动画循环
const animate = (timestamp) => {
  updatePortals(timestamp)
  animationFrameId = requestAnimationFrame(animate)
}

// 进入门廊
const enterPortal = (portal) => {
  router.push(portal.route)
}

// 高亮门廊
const highlightPortal = (portal) => {
  portal.highlighted = true
}

// 重置门廊
const resetPortal = (portal) => {
  portal.highlighted = false
}

// 刷新鱼群
const refreshFish = () => {
  generateFishSchool()
}

// 添加小鱼
const addFish = () => {
  const newFish = {
    id: fishList.length,
    size: 2 + Math.random() * 2,
    color: `hsl(${200 + Math.random() * 40}, 90%, 55%)`,
    speed: 0.3 + Math.random() * 0.7,
    top: 30 + Math.random() * 40,
    left: 5 + Math.random() * 90,
    direction: Math.random() > 0.5 ? 1 : -1,
    rotation: Math.random() * 8 - 4,
    swimDelay: Math.random() * 3,
    type: Math.floor(Math.random() * 3)
  }
  fishList.push(newFish)
}

// 切换灯光
const toggleLight = () => {
  isLightOn.value = !isLightOn.value
  const aquarium = aquariumRef.value
  if (aquarium) {
    aquarium.classList.toggle('dimmed', !isLightOn.value)
  }
}

// 切换泡泡移动
const togglePortalMovement = () => {
  portalMovement.value = !portalMovement.value
  if (portalMovement.value && !animationFrameId) {
    animate(0)
  }
}

onMounted(() => {
  generateFishSchool()
  animate(0)
})

onUnmounted(() => {
  if (animationFrameId) {
    cancelAnimationFrame(animationFrameId)
  }
})
</script>

<style scoped lang="scss">
.aquarium-container {
  width: 100%;
  height: 100%;
  position: relative;
  z-index: 2;

  &.dimmed {
    .aquarium-glass {
      filter: brightness(0.6);
    }
  }
}

.aquarium-glass {
  width: 100%;
  height: calc(100% - 80px);
  background: linear-gradient(135deg,
      rgba(0, 100, 200, 0.1),
      rgba(0, 50, 150, 0.2));
  border: 2px solid rgba(0, 200, 255, 0.3);
  border-radius: 20px;
  position: relative;
  overflow: hidden;
  box-shadow:
      inset 0 0 50px rgba(0, 200, 255, 0.1),
      0 0 50px rgba(0, 200, 255, 0.2),
      0 20px 40px rgba(0, 0, 0, 0.3);
  backdrop-filter: blur(5px);

  &::before {
    content: '';
    position: absolute;
    top: 0;
    left: 0;
    right: 0;
    bottom: 0;
    background: linear-gradient(to bottom,
        transparent 70%,
        rgba(0, 50, 100, 0.4));
    pointer-events: none;
    z-index: 1;
  }
}

.aquarium-water {
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background: linear-gradient(to bottom,
      rgba(0, 150, 255, 0.1),
      rgba(0, 50, 150, 0.3));
  overflow: hidden;
}

.water-waves {
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  height: 30px;

  .wave {
    position: absolute;
    bottom: 0;
    left: 0;
    right: 0;
    height: 15px;
    background: linear-gradient(to top,
        rgba(0, 200, 255, 0.2),
        rgba(0, 200, 255, 0.1));
    border-radius: 100% 100% 0 0;

    &.wave-1 {
      animation: waveMove 8s linear infinite;
      opacity: 0.6;
    }

    &.wave-2 {
      animation: waveMove 6s linear infinite 2s;
      height: 10px;
      opacity: 0.4;
    }

    &.wave-3 {
      animation: waveMove 10s linear infinite 4s;
      height: 5px;
      opacity: 0.3;
    }
  }
}

.system-portals {
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  pointer-events: none;
  z-index: 10;
}

.portal {
  position: absolute;
  border-radius: 50%;
  background: rgba(0, 40, 80, 0.7);
  backdrop-filter: blur(15px);
  border: 3px solid rgba(0, 200, 255, 0.4);
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  cursor: pointer;
  transition: all 0.4s cubic-bezier(0.175, 0.885, 0.32, 1.275);
  pointer-events: auto;
  z-index: 11;
  box-shadow:
      0 0 40px rgba(0, 200, 255, 0.3),
      inset 0 0 40px rgba(0, 200, 255, 0.2);

  &:hover {
    transform: scale(1.1) translate(-50%, -50%);
    border-color: #00ffff;
    box-shadow:
        0 0 60px rgba(0, 255, 255, 0.6),
        inset 0 0 50px rgba(0, 255, 255, 0.3);

    .portal-glow {
      opacity: 1;
      transform: scale(1.3);
    }

    .portal-icon {
      transform: scale(1.3) rotate(15deg);
    }

    .portal-label {
      color: #00ffff;
      text-shadow: 0 0 15px #00ffff;
    }

    .portal-badge {
      transform: scale(1.3);
    }
  }

  &.highlighted {
    animation: portalPulse 1.5s infinite;
  }
}

.portal-glow {
  position: absolute;
  top: -15px;
  left: -15px;
  right: -15px;
  bottom: -15px;
  background: radial-gradient(circle,
      rgba(0, 200, 255, 0.4) 0%,
      transparent 70%);
  border-radius: 50%;
  opacity: 0.3;
  transition: all 0.4s;
  z-index: -1;
}

.portal-icon {
  font-size: 50px;
  margin-bottom: 15px;
  transition: all 0.4s;
}

.portal-label {
  color: #a0d0ff;
  font-size: 18px;
  font-weight: 700;
  text-align: center;
  margin-bottom: 6px;
  transition: all 0.4s;
  text-shadow: 0 2px 10px rgba(0, 0, 0, 0.3);
}

.portal-subtitle {
  color: rgba(160, 208, 255, 0.8);
  font-size: 14px;
  text-align: center;
  font-weight: 500;
}

.portal-badge {
  position: absolute;
  top: 15px;
  right: 15px;
  background: #ff4d4f;
  color: white;
  font-size: 12px;
  padding: 4px 8px;
  border-radius: 12px;
  min-width: 24px;
  text-align: center;
  font-weight: bold;
  transition: all 0.4s;
  box-shadow: 0 2px 10px rgba(255, 77, 79, 0.5);
}

.fish-school {
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  pointer-events: none;
  z-index: 5;
}

.fish {
  position: absolute;
  width: calc(var(--size) * 25px);
  height: calc(var(--size) * 10px);
  top: calc(var(--top) * 1%);
  left: calc(var(--left) * 1%);
  animation:
      swimHorizontal calc(var(--speed) * 20s) linear infinite,
      swimVertical 8s ease-in-out infinite alternate;
  animation-delay: calc(var(--delay) * 1s);
  transform: scaleX(var(--direction)) rotate(calc(var(--rotation) * 1deg));
  z-index: 5;

  .fish-body {
    width: 100%;
    height: 100%;
    background: var(--color);
    border-radius: 50% 40% 40% 50%;
    position: relative;
    box-shadow:
        inset -3px 0 6px rgba(255, 255, 255, 0.3),
        0 0 15px var(--color);
    animation: fishBodyMove 1s ease-in-out infinite alternate;

    .fish-fin {
      position: absolute;
      background: var(--color);

      &.front {
        top: 25%;
        right: 15%;
        width: calc(var(--size) * 15px);
        height: calc(var(--size) * 6px);
        clip-path: polygon(0 0, 100% 50%, 0 100%);
        animation: finFlutter 0.6s ease-in-out infinite alternate;
      }

      &.back {
        top: 30%;
        right: 0;
        width: calc(var(--size) * 8px);
        height: calc(var(--size) * 4px);
        clip-path: polygon(0 0, 100% 50%, 0 100%);
        animation: finFlutter 0.4s ease-in-out infinite alternate;
      }
    }

    .fish-tail {
      position: absolute;
      left: 0;
      top: 40%;
      width: calc(var(--size) * 6px);
      height: calc(var(--size) * 8px);
      background: var(--color);
      border-radius: 50% 0 0 50%;
      animation: tailWag 0.3s ease-in-out infinite alternate;
    }

    .fish-eye {
      position: absolute;
      top: 40%;
      right: 20%;
      width: calc(var(--size) * 2px);
      height: calc(var(--size) * 2px);
      background: white;
      border-radius: 50%;
      box-shadow: 0 0 5px white;
    }
  }
}

.bubbles {
  position: absolute;
  bottom: 0;
  left: 0;
  right: 0;
  height: 100%;
  pointer-events: none;
  z-index: 3;
}

.bubble {
  position: absolute;
  border-radius: 50%;
  background: rgba(255, 255, 255, 0.15);
  box-shadow:
      inset 0 0 5px rgba(255, 255, 255, 0.3),
      0 0 10px rgba(0, 200, 255, 0.3);
  width: calc(var(--size) * 10px);
  height: calc(var(--size) * 10px);
  bottom: -20px;
  left: calc(var(--left) * 1%);
  animation: bubbleFloat calc(var(--duration) * 1s) linear infinite;
  animation-delay: calc(var(--delay) * 1s);
  opacity: 0;
}

.aquarium-coral {
  position: absolute;
  bottom: 0;
  left: 0;
  right: 0;
  height: 100px;
  pointer-events: none;
  z-index: 2;

  .coral {
    position: absolute;
    bottom: 0;

    &.coral-1 {
      left: 20%;
      width: 40px;
      height: 80px;
      background: linear-gradient(to top, #ff6b6b, #ff8e8e);
      clip-path: polygon(50% 0, 100% 100%, 0 100%);
      opacity: 0.8;
    }

    &.coral-2 {
      left: 50%;
      width: 60px;
      height: 60px;
      background: linear-gradient(to top, #4ecdc4, #88d3ce);
      border-radius: 50% 50% 0 0;
      opacity: 0.7;
    }

    &.coral-3 {
      left: 80%;
      width: 50px;
      height: 70px;
      background: linear-gradient(to top, #ffd166, #ffe5a5);
      clip-path: ellipse(50% 100% at 50% 100%);
      opacity: 0.8;
    }
  }
}

.aquarium-stand {
  position: absolute;
  bottom: 0;
  left: 50%;
  transform: translateX(-50%);
  width: 90%;
  height: 60px;
  z-index: 1;

  .stand-base {
    width: 100%;
    height: 20px;
    background: linear-gradient(to bottom,
        #2c3e50,
        #1a2530);
    border-radius: 10px 10px 0 0;
    box-shadow: 0 5px 15px rgba(0, 0, 0, 0.3);
  }

  .stand-support {
    position: absolute;
    top: 20px;
    left: 50%;
    transform: translateX(-50%);
    width: 40%;
    height: 40px;
    background: linear-gradient(to bottom,
        #34495e,
        #2c3e50);
    border-radius: 0 0 10px 10px;
    box-shadow: 0 5px 10px rgba(0, 0, 0, 0.2);
  }
}

.aquarium-controls {
  position: absolute;
  bottom: -70px;
  left: 0;
  right: 0;
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 15px 20px;
  background: rgba(10, 30, 60, 0.8);
  border-radius: 10px;
  backdrop-filter: blur(10px);
  border: 1px solid rgba(0, 150, 255, 0.2);

  .control-buttons {
    display: flex;
    gap: 10px;

    .el-button {
      transition: all 0.3s;

      &:hover {
        transform: translateY(-3px);
        box-shadow: 0 5px 15px rgba(0, 0, 0, 0.3);
      }
    }
  }

  .aquarium-info {
    display: flex;
    gap: 20px;

    .info-item {
      display: flex;
      align-items: center;
      gap: 8px;

      .info-label {
        color: rgba(160, 208, 255, 0.7);
        font-size: 14px;
      }

      .info-value {
        color: #00ffff;
        font-size: 16px;
        font-weight: 600;

        &.active {
          color: #00ff88;
        }
      }
    }
  }
}

/* 动画定义 */
@keyframes waveMove {
  0% {
    transform: translateX(-100%);
  }
  100% {
    transform: translateX(100%);
  }
}

@keyframes swimHorizontal {
  0% {
    left: -10%;
  }
  100% {
    left: 110%;
  }
}

@keyframes swimVertical {
  0%, 100% {
    transform: translateY(0) scaleX(var(--direction)) rotate(calc(var(--rotation) * 1deg));
  }
  50% {
    transform: translateY(20px) scaleX(var(--direction)) rotate(calc(var(--rotation) * 1deg));
  }
}

@keyframes fishBodyMove {
  from {
    transform: scaleY(1);
  }
  to {
    transform: scaleY(1.05);
  }
}

@keyframes finFlutter {
  from {
    transform: rotate(-5deg);
  }
  to {
    transform: rotate(5deg);
  }
}

@keyframes tailWag {
  from {
    transform: translateX(0) scaleY(1);
  }
  to {
    transform: translateX(-2px) scaleY(1.1);
  }
}

@keyframes bubbleFloat {
  0% {
    transform: translateY(0) scale(1);
    opacity: 0;
  }
  10% {
    opacity: 1;
  }
  90% {
    opacity: 0.8;
  }
  100% {
    transform: translateY(-100vh) scale(0.5);
    opacity: 0;
  }
}

@keyframes portalPulse {
  0%, 100% {
    box-shadow:
        0 0 40px rgba(0, 255, 255, 0.4),
        inset 0 0 40px rgba(0, 255, 255, 0.2);
  }
  50% {
    box-shadow:
        0 0 60px rgba(0, 255, 255, 0.6),
        inset 0 0 50px rgba(0, 255, 255, 0.3);
  }
}

@media (max-width: 768px) {
  .aquarium-controls {
    flex-direction: column;
    gap: 15px;
    align-items: stretch;
  }

  .portal {
    width: 100px !important;
    height: 100px !important;

    .portal-icon {
      font-size: 30px;
    }

    .portal-label {
      font-size: 12px;
    }

    .portal-subtitle {
      font-size: 10px;
    }
  }
}
</style>