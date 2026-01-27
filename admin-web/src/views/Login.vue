<template>
  <div class="login-container" @click="createRipple">
    <!-- 波纹效果容器 -->


    <!-- 深海观测区（左侧） -->
    <div class="aqua-observatory">
      <!-- 鱼群容器 -->
      <div class="fish-school-container">
        <div
            v-for="(fish, index) in fishList"
            :key="index"
            class="fish"
            :style="fishStyle(fish)"
        >
          <div class="fish-body"></div>
          <div class="fish-fin"></div>
          <div class="fish-tail"></div>
          <div v-if="fish.hasDataPoint" class="data-point"></div>
        </div>
      </div>

      <!-- 观测窗UI -->
      <div class="observatory-ui">
        <!-- 水波效果 -->
        <div class="water-waves">
          <div class="wave wave-1"></div>
          <div class="wave wave-2"></div>
          <div class="wave wave-3"></div>
        </div>

        <!-- 扫描线 -->
        <div class="scan-line"></div>

        <!-- 坐标网格 -->
        <div class="grid-overlay"></div>
      </div>

      <!-- 水波折射效果 -->
      <div class="water-refraction"></div>
    </div>

    <!-- 右侧区域 -->
    <div class="right-section">
      <!-- 系统控制台头部 -->
      <div class="console-header">

        <div class="system-status">
          <span class="status-dot active"></span>
          <span class="status-text">系统在线</span>
          <div class="connection-quality">
            <div class="quality-bar"></div>
            <div class="quality-bar"></div>
            <div class="quality-bar"></div>
            <div class="quality-bar"></div>
            <div class="quality-bar"></div>
          </div>
        </div>
      </div>

      <!-- 水珠登录框 -->
      <div class="drop">
        <div class="content">
          <!-- 系统标题 -->
          <div class="system-title">
<<<<<<< HEAD
            <h3>基于空-水-岸协同感知的水产养殖质量安全提升管理系统</h3>
=======
            <h3>水产养殖综合管理系统</h3>
>>>>>>> 14f98122adc0e36a1614231645ab1e38410aaff0
            <div class="title-line"></div>
          </div>

          <el-form
              :model="loginForm"
              :rules="loginRules"
              ref="loginFormRef"
              label-position="top"
              class="tech-form"
          >
            <!-- 用户名输入 -->
            <div class="form-group">
              <div class="input-label">
                <span class="label-icon">👤</span>
                <span class="label-text">用户名</span>
              </div>
              <div class="inputBox">
                <div class="input-glow"></div>
                <el-input
                    v-model="loginForm.username"
                    placeholder="请输入用户名"
                    class="tech-input"
                    clearable
                    autocomplete="off"
                />
              </div>
            </div>

            <!-- 密码输入 -->
            <div class="form-group">
              <div class="input-label">
                <span class="label-icon">🔒</span>
                <span class="label-text">密码</span>
              </div>
              <div class="inputBox">
                <div class="input-glow"></div>
                <el-input
                    v-model="loginForm.password"
                    type="password"
                    placeholder="请输入密码"
                    class="tech-input"
                    show-password
                    autocomplete="off"
                />
              </div>
            </div>

            <!-- 验证码输入 -->
            <div class="form-group">
              <div class="input-label">
                <span class="label-icon">🛡️</span>
                <span class="label-text">验证码</span>
              </div>
              <div class="inputBox captcha-box">
                <div class="input-glow"></div>
                <el-input
                    v-model="loginForm.captcha"
                    placeholder="请输入验证码"
                    class="tech-input captcha-input"
                    clearable
                    autocomplete="off"
                />
                <div class="captcha-img" @click="refreshCaptcha">
                  <div class="captcha-glow"></div>
                  <img :src="captchaUrl" alt="点击刷新验证码">
                  <div class="captcha-refresh">
                    <div class="refresh-icon">↻</div>
                  </div>
                </div>
              </div>
            </div>

            <!-- 记住密码 -->
            <div class="form-group remember-group">
              <div class="remember-box">
                <div class="checkbox-glow"></div>
                <el-checkbox v-model="loginForm.remember" class="tech-checkbox">
                  <span class="checkbox-text">记住密码</span>
                </el-checkbox>
                <div class="checkbox-indicator">
                  <div class="indicator-dot"></div>
                </div>
              </div>
            </div>

            <!-- 登录按钮 -->
            <div class="form-group">
              <div class="inputBox login-btn-box">
                <button
                    class="login-btn"
                    @click="handleLogin"
                    :disabled="loading"
                    :class="{ 'button-loading': loading }"
                >
                  <div class="button-glow"></div>
                  <div class="button-content">
                    <span class="button-text">{{ loading ? '验证中...' : '系统登录' }}</span>
                    <div class="button-arrow">→</div>
                  </div>
                  <div class="button-progress" :style="{ width: loading ? '100%' : '0%' }"></div>
                  <div class="button-particles" v-if="!loading"></div>
                </button>
              </div>
            </div>
          </el-form>

          <!-- 额外链接 -->
          <div class="extra-links">
            <a href="#" class="btns">
              <span class="link-text">忘记密码？</span>
            </a>
            <a href="/register" class="btns signup">
              <span class="link-text">没有账号？立即注册</span>
            </a>
          </div>
        </div>
      </div>
    </div>

    <!-- 动态背景元素 -->
    <div class="particles-bg" ref="particlesBg"></div>

    <!-- 气泡保留 -->
    <div class="bubbles">
      <div class="bubble"></div>
      <div class="bubble"></div>
      <div class="bubble"></div>
      <div class="bubble"></div>
      <div class="bubble"></div>
      <div class="bubble"></div>
      <div class="bubble"></div>
      <div class="bubble"></div>
      <div class="bubble"></div>
      <div class="bubble"></div>
    </div>

    <!-- 全息投影效果 -->
    <div class="hologram-effect"></div>

    <!-- 悬浮数据点 -->
    <div class="floating-data" v-for="n in 8" :key="'data-'+n" :style="floatingDataStyle(n)"></div>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, onUnmounted, computed } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import request from '@/utils/request'

const router = useRouter()
const loginFormRef = ref()
const loading = ref(false)
const captchaUrl = ref(`https://picsum.photos/120/40?${Date.now()}`)
const particlesBg = ref(null)
const rippleContainer = ref(null)

// 鱼群数据
const fishList = ref([])

const loginForm = reactive({
  username: 'admin',
  password: '123456',
  captcha: '',
  remember: false
})

const loginRules = {
  username: [
    { required: true, message: '请输入用户名', trigger: 'blur' },
    { min: 3, max: 20, message: '用户名长度在3-20字符', trigger: 'blur' }
  ],
  password: [
    { required: true, message: '请输入密码', trigger: 'blur' },
    { min: 6, max: 20, message: '密码长度在6-20字符', trigger: 'blur' }
  ],
  captcha: [
    { required: true, message: '请输入验证码', trigger: 'blur' },
    { validator: (rule, value, callback) => {
        if (!value || value.length !== 4) {
          callback(new Error('验证码为4个字符'))
        } else {
          callback()
        }
      }, trigger: 'blur' }
  ]
}

// 生成鱼群
const generateFishSchool = () => {
  const fishCount = 15
  const newFishList = []

  for (let i = 0; i < fishCount; i++) {
    newFishList.push({
      id: i,
      size: 2 + Math.random() * 4, // 2-6
      color: 180 + Math.random() * 60, // 180-240 (蓝绿色系)
      duration: 8 + Math.random() * 12, // 8-20秒
      top: 10 + Math.random() * 80, // 10-90%
      sway: 0.2 + Math.random() * 0.3, // 0.2-0.5秒
      delay: Math.random() * 5, // 0-5秒延迟
      hasDataPoint: Math.random() > 0.8, // 20%的鱼有数据点
      type: Math.floor(Math.random() * 3) // 0-2，不同类型的鱼
    })
  }

  fishList.value = newFishList
}

// 鱼样式计算
const fishStyle = (fish) => {
  const type = fish.type || 0

  // 根据类型调整样式
  const sizeMultiplier = type === 0 ? 1 : type === 1 ? 0.8 : 1.2
  const colorOffset = type === 0 ? 0 : type === 1 ? 30 : -20

  return {
    '--size': fish.size * sizeMultiplier,
    '--color': fish.color + colorOffset,
    '--duration': fish.duration,
    '--top': fish.top,
    '--sway': `${fish.sway}s`,
    '--delay': `${fish.delay}s`,
    '--type': type,
    'left': `-${10 + Math.random() * 10}vw`,
    'z-index': Math.floor(Math.random() * 10) + 1
  }
}

// 浮动数据点样式
const floatingDataStyle = (index) => {
  const size = 2 + Math.random() * 4
  const duration = 15 + Math.random() * 20
  const delay = Math.random() * 10
  const x = 10 + Math.random() * 80
  const y = 10 + Math.random() * 80

  return {
    'width': `${size}px`,
    'height': `${size}px`,
    'animationDuration': `${duration}s`,
    'animationDelay': `${delay}s`,
    'left': `${x}%`,
    'top': `${y}%`
  }
}

// 鼠标点击波纹效果
const createRipple = (event) => {
  if (!rippleContainer.value) return

  const ripple = document.createElement('div')
  ripple.classList.add('ripple')

  // 设置波纹位置
  const rect = event.currentTarget.getBoundingClientRect()
  const x = event.clientX - rect.left
  const y = event.clientY - rect.top

  ripple.style.left = `${x}px`
  ripple.style.top = `${y}px`

  // 随机大小和颜色
  const size = 20 + Math.random() * 80
  const hue = 180 + Math.random() * 60 // 蓝绿色系
  ripple.style.width = `${size}px`
  ripple.style.height = `${size}px`
  ripple.style.background = `radial-gradient(circle, hsla(${hue}, 100%, 70%, 0.6), transparent)`

  rippleContainer.value.appendChild(ripple)

  // 动画结束后移除
  setTimeout(() => {
    if (ripple.parentNode === rippleContainer.value) {
      rippleContainer.value.removeChild(ripple)
    }
  }, 1000)
}

// 粒子背景初始化
const initParticles = () => {
  if (!particlesBg.value) return

  const canvas = document.createElement('canvas')
  const ctx = canvas.getContext('2d')
  particlesBg.value.appendChild(canvas)

  // 设置canvas尺寸
  const resizeCanvas = () => {
    canvas.width = window.innerWidth
    canvas.height = window.innerHeight
  }

  resizeCanvas()
  window.addEventListener('resize', resizeCanvas)

  // 创建粒子
  const particles = []
  const particleCount = 80

  for (let i = 0; i < particleCount; i++) {
    particles.push({
      x: Math.random() * canvas.width,
      y: Math.random() * canvas.height,
      size: Math.random() * 2 + 0.5,
      speed: Math.random() * 0.5 + 0.2,
      color: `rgba(0, ${150 + Math.random() * 105}, 255, ${0.3 + Math.random() * 0.3})`,
      waveOffset: Math.random() * Math.PI * 2
    })
  }

  // 动画循环
  let animationId
  const animate = () => {
    ctx.clearRect(0, 0, canvas.width, canvas.height)

    const time = Date.now() / 1000

    particles.forEach(p => {
      // 水平移动
      p.x += p.speed
      if (p.x > canvas.width) p.x = 0

      // 垂直波浪运动
      p.y += Math.sin(time + p.waveOffset) * 0.3

      // 绘制粒子
      ctx.fillStyle = p.color
      ctx.beginPath()
      ctx.arc(p.x, p.y, p.size, 0, Math.PI * 2)
      ctx.fill()

      // 发光效果
      ctx.shadowBlur = 10
      ctx.shadowColor = p.color
    })

    // 重置阴影
    ctx.shadowBlur = 0

    animationId = requestAnimationFrame(animate)
  }

  animate()

  // 清理函数
  return () => {
    window.removeEventListener('resize', resizeCanvas)
    cancelAnimationFrame(animationId)
  }
}

const refreshCaptcha = () => {
  captchaUrl.value = `https://picsum.photos/120/40?${Date.now()}`
  ElMessage.success('验证码已刷新', { duration: 600 })
}

const handleLogin = async () => {
  if (!loginFormRef.value) return
  await loginFormRef.value.validate(async (valid) => {
    if (valid) {
      loading.value = true
      try {
<<<<<<< HEAD
        // 模拟登录成功
        const mockResponse = {
          code: 200,
          msg: '登录成功',
          data: {
            token: 'mock-token-' + Date.now(),
            userInfo: {
              id: 1,
              username: loginForm.username,
              name: '管理员'
            }
          }
        }
        localStorage.setItem('token', mockResponse.data.token)
        localStorage.setItem('userInfo', JSON.stringify(mockResponse.data.userInfo))
=======
        const response = await request.post('/marine-supervision/auth/login', {
          username: loginForm.username,
          password: loginForm.password
        })
        localStorage.setItem('token', response.data.token)
        localStorage.setItem('userInfo', JSON.stringify(response.data.userInfo))
>>>>>>> 14f98122adc0e36a1614231645ab1e38410aaff0
        ElMessage.success('登录成功，正在进入系统...')
        router.push('/dashboard')
      } catch (error) {
        console.error('登录失败：', error)
        ElMessage.error(error.message || '登录失败，请检查账号密码')
        refreshCaptcha()
      } finally {
        loading.value = false
      }
    }
  })
}

onMounted(() => {
  generateFishSchool()
  const cleanupParticles = initParticles()

  // 组件卸载时清理
  onUnmounted(() => {
    if (cleanupParticles) cleanupParticles()
  })
})
</script>

<style scoped lang="scss">
@import url('https://fonts.googleapis.com/css?family=Poppins:200,300,400,500,600,700,800,900&display=swap');
@import url('https://fonts.googleapis.com/css2?family=Orbitron:wght@400;500;700;900&display=swap');

* {
  margin: 0;
  padding: 0;
  box-sizing: border-box;
}

.login-container {
  display: flex;
  min-height: 100vh;
  background: linear-gradient(135deg, #0a1929 0%, #0c1e32 30%, #0a1426 70%, #050c1a 100%);
  overflow: hidden;
  position: relative;
  font-family: 'Poppins', sans-serif;
  cursor: pointer;
}

/* 波纹效果 */
.ripple-container {
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  z-index: 5;
  pointer-events: none;
}

.ripple {
  position: absolute;
  border-radius: 50%;
  transform: translate(-50%, -50%) scale(0);
  animation: rippleEffect 1s ease-out;
  pointer-events: none;
}

@keyframes rippleEffect {
  0% {
    transform: translate(-50%, -50%) scale(0);
    opacity: 1;
  }
  100% {
    transform: translate(-50%, -50%) scale(4);
    opacity: 0;
  }
}

/* 左侧：水产观测区 */
.aqua-observatory {
  flex: 1;
  position: relative;
  overflow: hidden;
  background:
      radial-gradient(circle at 20% 30%, rgba(0, 60, 120, 0.3) 0%, transparent 50%),
      radial-gradient(circle at 80% 70%, rgba(0, 100, 180, 0.2) 0%, transparent 50%),
      linear-gradient(180deg, #051525 0%, #0a1e3a 100%);
  border-right: 1px solid rgba(0, 150, 255, 0.1);
  box-shadow: inset -10px 0 30px rgba(0, 0, 0, 0.5);

  &::before {
    content: '';
    position: absolute;
    top: 0;
    left: 0;
    right: 0;
    bottom: 0;
    background:
        repeating-linear-gradient(0deg,
            transparent,
            transparent 2px,
            rgba(0, 100, 200, 0.03) 2px,
            rgba(0, 100, 200, 0.03) 4px);
    pointer-events: none;
    z-index: 1;
  }
}

/* 鱼群容器 */
.fish-school-container {
  position: absolute;
  width: 100%;
  height: 100%;
  z-index: 2;
}

/* 鱼样式 - 更加真实 */
.fish {
  position: absolute;
  --size: 3;
  --color: 180;
  --duration: 10;
  --top: 50;
  --sway: 0.4s;
  --delay: 0s;
  --type: 0;

  width: calc(var(--size) * 1.5vw);
  height: calc(var(--size) * 0.6vw);
  top: calc(var(--top) * 1%);
  animation:
      swimHorizontal calc(var(--duration) * 1s) linear infinite,
      swimVertical 6s ease-in-out infinite alternate;
  animation-delay: var(--delay);
  z-index: calc(var(--type) * 10 + 3);
  filter: brightness(1.2) saturate(1.5);

  // 不同类型的鱼有不同的样式
  &[style*="--type: 0"] {
    // 类型0：普通鱼
    .fish-body {
      background: linear-gradient(90deg,
          hsl(var(--color), 80%, 40%) 0%,
          hsl(var(--color), 90%, 50%) 30%,
          hsl(var(--color), 80%, 40%) 100%);
      border-radius: 50% 40% 40% 50%;
      box-shadow:
          inset -3px 0 6px rgba(255, 255, 255, 0.3),
          0 0 10px rgba(0, 200, 255, 0.4);
    }

    .fish-fin {
      border-right-color: hsl(var(--color), 70%, 70%);
    }

    .fish-tail {
      background: hsl(var(--color), 80%, 45%);
    }
  }

  &[style*="--type: 1"] {
    // 类型1：小型鱼
    .fish-body {
      background: linear-gradient(90deg,
          hsl(calc(var(--color) + 20), 70%, 45%) 0%,
          hsl(calc(var(--color) + 20), 80%, 55%) 30%,
          hsl(calc(var(--color) + 20), 70%, 45%) 100%);
      border-radius: 60% 40% 40% 60%;
      box-shadow:
          inset -2px 0 4px rgba(255, 255, 255, 0.3),
          0 0 8px rgba(0, 200, 255, 0.3);
    }

    .fish-fin {
      border-right-color: hsl(calc(var(--color) + 20), 60%, 75%);
      right: 20%;
    }

    .fish-tail {
      background: hsl(calc(var(--color) + 20), 70%, 50%);
      width: calc(var(--size) * 0.25vw);
    }
  }

  &[style*="--type: 2"] {
    // 类型2：大型鱼
    .fish-body {
      background: linear-gradient(90deg,
          hsl(calc(var(--color) - 10), 85%, 35%) 0%,
          hsl(calc(var(--color) - 10), 95%, 45%) 30%,
          hsl(calc(var(--color) - 10), 85%, 35%) 100%);
      border-radius: 40% 30% 30% 40%;
      box-shadow:
          inset -5px 0 10px rgba(255, 255, 255, 0.4),
          0 0 15px rgba(0, 200, 255, 0.5);
    }

    .fish-fin {
      border-right-color: hsl(calc(var(--color) - 10), 75%, 65%);
      border-right-width: calc(var(--size) * 0.25vw);
    }

    .fish-tail {
      background: hsl(calc(var(--color) - 10), 85%, 40%);
      width: calc(var(--size) * 0.35vw);
      height: calc(var(--size) * 0.5vw);
    }
  }

  .fish-body {
    position: absolute;
    width: 100%;
    height: 100%;
    animation: fishBodyMove 1s ease-in-out infinite alternate;
  }

  .fish-fin {
    position: absolute;
    right: 15%;
    top: 25%;
    width: 0;
    height: 0;
    border-top: calc(var(--size) * 0.12vw) solid transparent;
    border-bottom: calc(var(--size) * 0.12vw) solid transparent;
    border-right: calc(var(--size) * 0.18vw) solid;
    animation: finFlutter 0.5s ease-in-out infinite alternate;
  }

  .fish-tail {
    position: absolute;
    right: 0;
    top: 30%;
    width: calc(var(--size) * 0.3vw);
    height: calc(var(--size) * 0.4vw);
    clip-path: polygon(0 0, 100% 50%, 0 100%);
    animation: tailWag 0.2s ease-in-out infinite alternate;
  }

  .data-point {
    position: absolute;
    width: calc(var(--size) * 0.15vw);
    height: calc(var(--size) * 0.15vw);
    background: #00ffff;
    border-radius: 50%;
    top: 40%;
    left: 40%;
    box-shadow: 0 0 8px #00ffff;
    animation: dataPulse 1.5s infinite;
    animation-delay: calc(var(--delay) + 0.5s);
  }
}

@keyframes swimHorizontal {
  from { left: -15vw; }
  to { left: 115vw; }
}

@keyframes swimVertical {
  0%, 100% { transform: translateY(0) rotate(var(--rotation, 0deg)); }
  50% { transform: translateY(15px) rotate(var(--rotation, 0deg)); }
}

@keyframes fishBodyMove {
  from { transform: translateY(0) scaleY(1); }
  to { transform: translateY(2px) scaleY(1.05); }
}

@keyframes finFlutter {
  from { transform: rotate(-5deg); }
  to { transform: rotate(5deg); }
}

@keyframes tailWag {
  from { transform: rotate(-8deg) scaleX(0.9); }
  to { transform: rotate(8deg) scaleX(1.1); }
}

@keyframes dataPulse {
  0%, 100% { opacity: 0.3; transform: scale(0.8); }
  50% { opacity: 1; transform: scale(1.2); }
}

/* 观测窗UI */
.observatory-ui {
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  z-index: 4;
  pointer-events: none;
}

.water-waves {
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;

  .wave {
    position: absolute;
    bottom: 0;
    left: 0;
    right: 0;
    height: 20px;
    background: linear-gradient(to top,
        rgba(0, 150, 255, 0.1) 0%,
        rgba(0, 150, 255, 0.05) 50%,
        transparent 100%);
    border-radius: 100% 100% 0 0;

    &.wave-1 {
      animation: waveMove 8s linear infinite;
      height: 30px;
      opacity: 0.6;
    }

    &.wave-2 {
      animation: waveMove 6s linear infinite 2s;
      height: 25px;
      opacity: 0.4;
    }

    &.wave-3 {
      animation: waveMove 10s linear infinite 4s;
      height: 20px;
      opacity: 0.3;
    }
  }
}

@keyframes waveMove {
  0% { transform: translateX(-100%); }
  100% { transform: translateX(100%); }
}

.scan-line {
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  height: 2px;
  background: linear-gradient(90deg,
      transparent,
      rgba(0, 255, 255, 0.8),
      transparent);
  animation: scanMove 4s linear infinite;
  box-shadow: 0 0 10px rgba(0, 255, 255, 0.5);
}

@keyframes scanMove {
  0% { top: 0; }
  100% { top: 100%; }
}

.grid-overlay {
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background-image:
      linear-gradient(rgba(0, 150, 255, 0.05) 1px, transparent 1px),
      linear-gradient(90deg, rgba(0, 150, 255, 0.05) 1px, transparent 1px);
  background-size: 50px 50px;
  pointer-events: none;
}

.water-refraction {
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background: radial-gradient(circle at 30% 30%,
      rgba(0, 200, 255, 0.1) 0%,
      transparent 50%);
  filter: blur(10px);
  animation: waterShift 10s infinite alternate;
  pointer-events: none;
}

@keyframes waterShift {
  0% { transform: translate(0, 0) scale(1); }
  100% { transform: translate(10px, 10px) scale(1.1); }
}

/* 右侧区域 */
.right-section {
  flex: 0 0 50%;
  max-width: 700px;
  padding: 40px;
  display: flex;
  flex-direction: column;
  justify-content: center;
  position: relative;
  z-index: 10;
}

.console-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 40px;

  .logo-container {
    display: flex;
    align-items: center;
    gap: 15px;

    .logo-icon {
      position: relative;
      width: 50px;
      height: 50px;

      .logo-circle {
        width: 100%;
        height: 100%;
        border: 2px solid #00a8e8;
        border-radius: 50%;
        position: relative;

        &::before {
          content: '';
          position: absolute;
          top: 50%;
          left: 50%;
          transform: translate(-50%, -50%);
          width: 30px;
          height: 30px;
          border: 2px solid #00a8e8;
          border-radius: 50%;
          opacity: 0.7;
        }
      }

      .logo-wave {
        position: absolute;
        top: 50%;
        left: 50%;
        transform: translate(-50%, -50%);
        width: 40px;
        height: 40px;
        background: radial-gradient(circle,
            rgba(0, 168, 232, 0.5) 0%,
            transparent 70%);
        border-radius: 50%;
        animation: wavePulse 2s infinite;
      }
    }

    h2 {
      font-family: 'Orbitron', sans-serif;
      font-size: 1.8em;
      font-weight: 700;

      .gradient-text {
        background: linear-gradient(90deg, #00a8e8, #00ffff, #00a8e8);
        background-size: 200% 100%;
        -webkit-background-clip: text;
        background-clip: text;
        color: transparent;
        animation: gradientFlow 3s linear infinite;
      }
    }
  }

  .system-status {
    display: flex;
    align-items: center;
    gap: 10px;
    background: rgba(0, 40, 80, 0.5);
    padding: 8px 15px;
    border-radius: 20px;
    border: 1px solid rgba(0, 150, 255, 0.2);

    .status-dot {
      width: 8px;
      height: 8px;
      border-radius: 50%;
      background: #ff5555;

      &.active {
        background: #00ff88;
        box-shadow: 0 0 10px #00ff88;
        animation: statusPulse 2s infinite;
      }
    }

    .status-text {
      color: #a0d0ff;
      font-size: 0.9em;
    }

    .connection-quality {
      display: flex;
      align-items: flex-end;
      height: 15px;
      gap: 2px;

      .quality-bar {
        width: 3px;
        background: #00a8e8;
        border-radius: 2px;

        &:nth-child(1) { height: 5px; }
        &:nth-child(2) { height: 8px; }
        &:nth-child(3) { height: 11px; }
        &:nth-child(4) { height: 14px; }
        &:nth-child(5) { height: 17px; animation: qualityPulse 1s infinite; }
      }
    }
  }
}

@keyframes wavePulse {
  0%, 100% { opacity: 0.5; transform: translate(-50%, -50%) scale(1); }
  50% { opacity: 1; transform: translate(-50%, -50%) scale(1.1); }
}

@keyframes gradientFlow {
  0% { background-position: 0% 50%; }
  100% { background-position: 200% 50%; }
}

@keyframes statusPulse {
  0%, 100% { opacity: 1; }
  50% { opacity: 0.5; }
}

@keyframes qualityPulse {
  0%, 100% { height: 17px; }
  50% { height: 10px; }
}

/* 系统标题 */
.system-title {
  text-align: center;
  margin-bottom: 30px;
  width: 100%;

  h3 {
    color: #e0f7ff;
    font-size: 1.6em;
    font-weight: 600;
    letter-spacing: 1px;
    text-shadow: 0 0 15px rgba(0, 200, 255, 0.7);
    margin-bottom: 10px;
    font-family: 'Orbitron', sans-serif;
  }

  .title-line {
    width: 80px;
    height: 2px;
    background: linear-gradient(90deg,
        transparent,
        #00a8e8,
        transparent);
    margin: 0 auto;
    border-radius: 2px;
  }
}

/* 水珠登录框 */
.drop {
  position: relative;
  width: 600px;
  height: 600px;
  box-shadow: inset 25px 25px 30px rgba(0, 0, 0, 0.06),
  30px 40px 25px rgba(0, 0, 0, 0.06),
  inset -25px -25px 30px rgba(255, 255, 255, 0.95);
  transition: 0.5s;
  display: flex;
  justify-content: center;
  align-items: center;
  border-radius: 50% 50% 30% 70% / 37% 45% 55% 63%;
  margin: 0 auto 40px;
  background: rgba(255, 255, 255, 0.05);
  backdrop-filter: blur(10px);
  border: 1px solid rgba(0, 255, 255, 0.1);

  &:hover {
    border-radius: 50%;
  }

  &:before {
    content: '';
    position: absolute;
    top: 60px;
    left: 100px;
    width: 40px;
    height: 40px;
    border-radius: 50%;
    background: rgba(255, 255, 255, 0.9);
    opacity: 0.3;
    filter: blur(2px);
  }

  &:after {
    content: '';
    position: absolute;
    top: 110px;
    left: 130px;
    width: 18px;
    height: 18px;
    border-radius: 50%;
    background: rgba(255, 255, 255, 0.9);
    opacity: 0.3;
    filter: blur(1px);
  }

  .content {
    position: relative;
    display: flex;
    justify-content: center;
    align-items: center;
    flex-direction: column;
    text-align: center;
    padding: 50px;
    gap: 20px;
    width: 100%;
    z-index: 2;
  }
}

.tech-form {
  display: flex;
  flex-direction: column;
  gap: 22px;
  justify-content: center;
  align-items: center;
  width: 100%;
}

.form-group {
  width: 100%;
  display: flex;
  flex-direction: column;
  align-items: center;
}

.input-label {
  display: flex;
  align-items: center;
  gap: 8px;
  margin-bottom: 8px;
  width: 260px;

  .label-icon {
    font-size: 0.9em;
    opacity: 0.8;
  }

  .label-text {
    color: #a0d0ff;
    font-size: 0.9em;
    font-weight: 500;
    letter-spacing: 0.5px;
  }
}

.inputBox {
  position: relative;
  width: 260px;
  box-shadow: inset 3px 6px 12px rgba(0, 0, 0, 0.1),
  inset -3px -6px 12px rgba(255, 255, 255, 0.05),
  18px 18px 15px rgba(0, 0, 0, 0.06);
  border-radius: 28px;
  margin-bottom: 5px;

  .input-glow {
    position: absolute;
    top: -2px;
    left: -2px;
    right: -2px;
    bottom: -2px;
    background: linear-gradient(45deg,
        rgba(0, 255, 255, 0.1),
        rgba(0, 128, 255, 0.1));
    border-radius: 30px;
    z-index: 0;
    opacity: 0;
    transition: opacity 0.3s;
  }

  &:hover .input-glow {
    opacity: 0.5;
  }

  /* 删除输入框内的横条 */
  /* &:before {
    content: '';
    position: absolute;
    top: 10px;
    left: 50%;
    transform: translateX(-50%);
    width: 70%;
    height: 6px;
    background: rgba(255, 255, 255, 0.1);
    border-radius: 5px;
    z-index: 9;
  } */

  :deep(.el-input__wrapper) {
    background: rgba(0, 20, 40, 0.5) !important;
    border: none !important;
    border-radius: 28px !important;
    box-shadow: none !important;
    padding: 0 20px !important;
    height: 48px !important;
  }

  :deep(.el-input__inner) {
    color: #e0f7ff !important;
    background: transparent !important;
    font-size: 0.95em !important;
    height: 100% !important;

    &::placeholder {
      color: rgba(160, 208, 255, 0.5) !important;
    }
  }

  :deep(.el-input__clear) {
    color: rgba(0, 200, 255, 0.7) !important;

    &:hover {
      color: #00ffff !important;
    }
  }

  :deep(.el-input__suffix) {
    .el-icon {
      color: rgba(0, 200, 255, 0.7) !important;
    }
  }
}

.captcha-box {
  display: flex;
  justify-content: space-between;
  align-items: center;
  gap: 12px;
  padding: 0 10px;
  width: 260px;

  .captcha-input {
    flex: 1;
  }

  .captcha-img {
    width: 90px;
    height: 34px;
    cursor: pointer;
    border-radius: 8px;
    overflow: hidden;
    position: relative;
    flex-shrink: 0;

    .captcha-glow {
      position: absolute;
      top: -2px;
      left: -2px;
      right: -2px;
      bottom: -2px;
      background: linear-gradient(45deg,
          rgba(0, 168, 232, 0.3),
          rgba(0, 255, 255, 0.3));
      border-radius: 10px;
      z-index: 0;
      opacity: 0;
      transition: opacity 0.3s;
    }

    &:hover .captcha-glow {
      opacity: 0.5;
    }

    img {
      width: 100%;
      height: 100%;
      object-fit: cover;
      position: relative;
      z-index: 1;
    }

    .captcha-refresh {
      position: absolute;
      top: 0;
      right: 0;
      bottom: 0;
      width: 25px;
      background: rgba(0, 0, 0, 0.3);
      display: flex;
      align-items: center;
      justify-content: center;
      z-index: 2;

      .refresh-icon {
        color: #00ffff;
        font-size: 0.9em;
        transition: transform 0.3s;
      }
    }

    &:hover .refresh-icon {
      transform: rotate(180deg);
    }
  }
}

.remember-box {
  width: 260px;
  text-align: left;
  position: relative;

  .checkbox-glow {
    position: absolute;
    top: -5px;
    left: -5px;
    right: -5px;
    bottom: -5px;
    background: linear-gradient(45deg,
        rgba(0, 168, 232, 0.1),
        rgba(0, 255, 255, 0.1));
    border-radius: 8px;
    z-index: 0;
    opacity: 0;
    transition: opacity 0.3s;
  }

  &:hover .checkbox-glow {
    opacity: 0.5;
  }

  :deep(.el-checkbox__label) {
    color: #a0d0ff;
    font-size: 0.9em;
  }

  :deep(.el-checkbox__inner) {
    background: rgba(0, 30, 60, 0.7) !important;
    border: 1px solid rgba(0, 150, 255, 0.5) !important;
    border-radius: 4px !important;
    box-shadow: inset 1px 1px 2px rgba(0,0,0,0.1), inset -1px -1px 2px rgba(255,255,255,0.05);

    &:hover {
      border-color: #00a8e8 !important;
    }

    &::after {
      border-color: #00ffff !important;
    }
  }

  :deep(.el-checkbox__input.is-checked .el-checkbox__inner) {
    background: rgba(0, 168, 232, 0.2) !important;
    border-color: #00a8e8 !important;
  }

  .checkbox-text {
    color: #a0d0ff;
    font-size: 0.9em;
  }
}

.checkbox-indicator {
  position: absolute;
  top: 50%;
  right: -25px;
  transform: translateY(-50%);

  .indicator-dot {
    width: 6px;
    height: 6px;
    background: #00a8e8;
    border-radius: 50%;
    opacity: 0;
    transition: opacity 0.3s;
  }

  .tech-checkbox:has(:deep(.el-checkbox__input.is-checked)) + & .indicator-dot {
    opacity: 1;
    animation: indicatorPulse 2s infinite;
  }
}

.login-btn-box {
  width: 140px;
  background: linear-gradient(135deg, #0066ff, #00a8e8);
  box-shadow: inset 3px 6px 12px rgba(0, 0, 0, 0.1),
  18px 18px 15px rgba(0, 0, 0, 0.06);
  transition: 0.5s;
  display: flex;
  justify-content: center;
  align-items: center;
  padding: 0;

  &:hover {
    width: 170px;
  }

  .button-glow {
    position: absolute;
    top: -10px;
    left: -10px;
    right: -10px;
    bottom: -10px;
    background: linear-gradient(45deg,
        rgba(0, 102, 255, 0.3),
        rgba(0, 168, 232, 0.3));
    border-radius: 20px;
    z-index: 0;
    opacity: 0;
    transition: opacity 0.3s;
    filter: blur(5px);
  }

  &:hover .button-glow {
    opacity: 0.5;
  }
}

.login-btn {
  border: none;
  outline: none;
  background: transparent;
  color: #fff;
  font-size: 1.1em;
  cursor: pointer;
  letter-spacing: 0.1em;
  font-weight: 500;
  width: 100%;
  padding: 16px 0;
  position: relative;
  z-index: 1;
  display: flex;
  align-items: center;
  justify-content: center;

  &:disabled {
    opacity: 0.7;
    cursor: not-allowed;
  }

  .button-content {
    display: flex;
    align-items: center;
    gap: 10px;
  }

  .button-text {
    font-size: 1em;
    font-weight: 600;
  }

  .button-arrow {
    font-size: 1.1em;
    transition: transform 0.3s;
  }

  &:hover:not(:disabled) .button-arrow {
    transform: translateX(5px);
  }

  .button-progress {
    position: absolute;
    bottom: 0;
    left: 0;
    height: 3px;
    background: linear-gradient(90deg, #00ff88, #00ccff);
    border-radius: 0 0 28px 28px;
    transition: width 0.3s;
    z-index: 2;
  }

  .button-particles {
    position: absolute;
    top: 0;
    left: 0;
    right: 0;
    bottom: 0;

    &::before, &::after {
      content: '';
      position: absolute;
      width: 4px;
      height: 4px;
      background: rgba(255, 255, 255, 0.8);
      border-radius: 50%;
      animation: particleFloat 2s infinite;
    }

    &::before {
      top: 10px;
      left: 20px;
      animation-delay: 0s;
    }

    &::after {
      top: 15px;
      right: 25px;
      animation-delay: 0.5s;
    }
  }

  &.button-loading {
    .button-text {
      animation: loadingPulse 1s infinite;
    }
  }
}

@keyframes particleFloat {
  0% { transform: translateY(0) scale(1); opacity: 0; }
  50% { opacity: 1; }
  100% { transform: translateY(-20px) scale(0); opacity: 0; }
}

@keyframes loadingPulse {
  0%, 100% { opacity: 1; }
  50% { opacity: 0.7; }
}

.extra-links {
  display: flex;
  justify-content: center;
  gap: 30px;
  margin-top: 20px;
  width: 100%;
}

.btns {
  position: relative;
  width: 130px;
  height: 130px;
  background: #00c4cc;
  display: flex;
  justify-content: center;
  align-items: center;
  cursor: pointer;
  text-decoration: none;
  color: #fff;
  line-height: 1.2em;
  letter-spacing: 0.1em;
  font-size: 0.85em;
  transition: 0.25s;
  text-align: center;
  box-shadow: inset 10px 10px 10px rgba(0, 196, 204, 0.05),
  15px 25px 10px rgba(0, 196, 204, 0.1),
  15px 20px 20px rgba(0, 196, 204, 0.1),
  inset -10px -10px 15px rgba(255, 255, 255, 0.1);
  border-radius: 28% 72% 66% 34% / 75% 48% 52% 25%;

  &.signup {
    width: 90px;
    height: 90px;
    border-radius: 61% 39% 28% 72% / 47% 58% 42% 53%;
    background: #01b4ff;
    box-shadow: inset 10px 10px 10px rgba(1, 180, 255, 0.05),
    15px 25px 10px rgba(1, 180, 255, 0.1),
    15px 20px 20px rgba(1, 180, 255, 0.1),
    inset -10px -10px 15px rgba(255, 255, 255, 0.1);
  }

  &:hover {
    border-radius: 50%;
  }

  &:before {
    content: '';
    position: absolute;
    top: 20px;
    left: 35px;
    width: 22px;
    height: 22px;
    border-radius: 50%;
    background: #fff;
    opacity: 0.2;
  }

  &.signup:before {
    left: 22px;
    width: 16px;
    height: 16px;
  }

  .link-text {
    position: relative;
    z-index: 1;
    padding: 10px;
  }
}

/* 动态背景元素 */
.particles-bg {
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  z-index: 1;
  pointer-events: none;
}

/* 保留气泡效果 */
.bubbles {
  position: absolute;
  width: 100%;
  height: 100%;
  z-index: 2;

  .bubble {
    position: absolute;
    border-radius: 50%;
    background: rgba(255, 255, 255, 0.1);
    box-shadow: inset 0 0 10px rgba(255, 255, 255, 0.2);
    animation: float 8s linear infinite;
    opacity: 0.5;
  }

  .bubble:nth-child(1) { width: 20px; height: 20px; left: 5%; top: 80%; animation-duration: 6s; }
  .bubble:nth-child(2) { width: 30px; height: 30px; left: 15%; top: 40%; animation-duration: 9s; }
  .bubble:nth-child(3) { width: 15px; height: 15px; left: 25%; top: 60%; animation-duration: 7s; }
  .bubble:nth-child(4) { width: 25px; height: 25px; left: 40%; top: 10%; animation-duration: 8s; }
  .bubble:nth-child(5) { width: 35px; height: 35px; left: 50%; top: 70%; animation-duration: 10s; }
  .bubble:nth-child(6) { width: 18px; height: 18px; left: 65%; top: 30%; animation-duration: 6s; }
  .bubble:nth-child(7) { width: 22px; height: 22px; left: 75%; top: 50%; animation-duration: 7s; }
  .bubble:nth-child(8) { width: 28px; height: 28px; left: 85%; top: 20%; animation-duration: 9s; }
  .bubble:nth-child(9) { width: 12px; height: 12px; left: 30%; top: 90%; animation-duration: 5s; }
  .bubble:nth-child(10) { width: 32px; height: 32px; left: 70%; top: 80%; animation-duration: 8s; }
}

@keyframes float {
  0% { transform: translateY(100vh) scale(0.8); opacity: 0; }
  50% { opacity: 0.7; }
  100% { transform: translateY(-10vh) scale(1.2); opacity: 0; }
}

/* 全息投影效果 */
.hologram-effect {
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background:
      linear-gradient(90deg,
          rgba(0, 100, 255, 0.05) 1px,
          transparent 1px) 0 0 / 50px 50px,
      linear-gradient(rgba(0, 100, 255, 0.05) 1px,
          transparent 1px) 0 0 / 50px 50px;
  z-index: 3;
  pointer-events: none;
  opacity: 0.3;
  animation: hologramShift 20s linear infinite;
}

@keyframes hologramShift {
  0% { background-position: 0 0; }
  100% { background-position: 50px 50px; }
}

/* 悬浮数据点 */
.floating-data {
  position: absolute;
  background: rgba(0, 200, 255, 0.2);
  border-radius: 50%;
  z-index: 4;
  pointer-events: none;
  box-shadow: 0 0 10px rgba(0, 200, 255, 0.3);
  animation: floatData 15s infinite linear;
}

@keyframes floatData {
  0% { transform: translateY(0) rotate(0deg); opacity: 0; }
  10% { opacity: 1; }
  90% { opacity: 1; }
  100% { transform: translateY(-100vh) rotate(360deg); opacity: 0; }
}

/* 响应式设计 */
@media (max-width: 1200px) {
  .login-container {
    flex-direction: column;
  }

  .aqua-observatory {
    height: 40vh;
    border-right: none;
    border-bottom: 1px solid rgba(0, 150, 255, 0.1);
  }

  .right-section {
    flex: 1;
    max-width: 100%;
    padding: 30px;
  }

  .fish {
    --size: 2;
  }

  .drop {
    width: 380px;
    height: 380px;
  }
}

@media (max-width: 768px) {
  .console-header {
    flex-direction: column;
    gap: 20px;
    align-items: flex-start;
  }

  .drop {
    width: 320px;
    height: 320px;

    .content {
      padding: 30px;
    }
  }

  .inputBox, .captcha-box, .remember-box {
    width: 220px;
  }

  .btns {
    width: 100px;
    height: 100px;

    &.signup {
      width: 80px;
      height: 80px;
    }
  }

  .extra-links {
    gap: 15px;
  }
}
</style>