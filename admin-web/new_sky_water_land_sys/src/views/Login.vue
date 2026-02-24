<template>
  <div class="login-container">
    <div class="login-bg">
      <div class="bg-overlay"></div>
      <div class="bg-particles">
        <span v-for="i in 20" :key="i" class="particle"></span>
      </div>
    </div>
    
    <div class="login-content">
      <div class="login-header">
        <div class="logo">
          <el-icon class="logo-icon"><Drizzling /></el-icon>
          <span class="logo-text">空-水-岸协同感知平台</span>
        </div>
        <h1>水产养殖环境质量安全提升管理系统</h1>
        <p>基于AI的智慧水产养殖综合管理平台</p>
      </div>
      
      <div class="login-card">
        <el-tabs v-model="loginType" class="login-tabs">
          <el-tab-pane label="账号登录" name="account">
            <el-form :model="loginForm" :rules="rules" ref="formRef">
              <el-form-item prop="username">
                <el-input
                  v-model="loginForm.username"
                  placeholder="请输入用户名/手机号"
                  :prefix-icon="User"
                  size="large"
                />
              </el-form-item>
              <el-form-item prop="password">
                <el-input
                  v-model="loginForm.password"
                  type="password"
                  placeholder="请输入密码"
                  :prefix-icon="Lock"
                  size="large"
                  show-password
                />
              </el-form-item>
              <el-form-item>
                <div class="form-options">
                  <el-checkbox v-model="rememberMe">记住登录状态</el-checkbox>
                  <el-link type="primary">忘记密码？</el-link>
                </div>
              </el-form-item>
              <el-form-item>
                <el-button type="primary" size="large" :loading="loading" @click="handleLogin">
                  登录系统
                </el-button>
              </el-form-item>
            </el-form>
          </el-tab-pane>
          
          <el-tab-pane label="验证码登录" name="sms">
            <el-form :model="smsForm" ref="smsFormRef">
              <el-form-item>
                <el-input
                  v-model="smsForm.phone"
                  placeholder="请输入手机号"
                  :prefix-icon="Phone"
                  size="large"
                />
              </el-form-item>
              <el-form-item>
                <div class="sms-input">
                  <el-input
                    v-model="smsForm.code"
                    placeholder="请输入验证码"
                    :prefix-icon="Key"
                    size="large"
                  />
                  <el-button size="large" :disabled="countdown > 0" @click="sendCode">
                    {{ countdown > 0 ? `${countdown}s后重发` : '获取验证码' }}
                  </el-button>
                </div>
              </el-form-item>
              <el-form-item>
                <el-button type="primary" size="large" :loading="loading" @click="handleSmsLogin">
                  登录系统
                </el-button>
              </el-form-item>
            </el-form>
          </el-tab-pane>
        </el-tabs>
        
        <div class="login-footer">
          <div class="role-switch">
            <span>快速登录：</span>
            <el-button type="primary" text @click="quickLogin('supervisor')">监管端</el-button>
            <el-button type="success" text @click="quickLogin('farmer')">服务端</el-button>
            <el-button type="warning" text @click="quickLogin('expert')">专家端</el-button>
          </div>
        </div>
      </div>
      
      <div class="demo-info">
        <h4>示范点信息</h4>
        <div class="demo-list">
          <div class="demo-item">
            <el-icon><Location /></el-icon>
            <span>广州 · 恒兴南沙基地（500亩）</span>
          </div>
          <div class="demo-item">
            <el-icon><Location /></el-icon>
            <span>佛山 · 太二酸菜鱼基地（500亩）</span>
          </div>
          <div class="demo-item">
            <el-icon><Location /></el-icon>
            <span>肇庆 · 高要示范点（280亩）</span>
          </div>
        </div>
      </div>
    </div>
    
    <div class="login-footer-bar">
      <span>© 2024 水产养殖环境质量安全提升管理系统 | 技术支持：空-水-岸协同感知团队</span>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { User, Lock, Phone, Key, Drizzling, Location } from '@element-plus/icons-vue'

const router = useRouter()
const formRef = ref(null)
const loginType = ref('account')
const loading = ref(false)
const rememberMe = ref(false)
const countdown = ref(0)

const loginForm = reactive({
  username: '',
  password: ''
})

const smsForm = reactive({
  phone: '',
  code: ''
})

const rules = {
  username: [{ required: true, message: '请输入用户名', trigger: 'blur' }],
  password: [{ required: true, message: '请输入密码', trigger: 'blur' }]
}

const handleLogin = async () => {
  if (!formRef.value) return
  
  await formRef.value.validate((valid) => {
    if (valid) {
      loading.value = true
      setTimeout(() => {
        loading.value = false
        ElMessage.success('登录成功')
        router.push('/supervision/dashboard')
      }, 1500)
    }
  })
}

const handleSmsLogin = () => {
  loading.value = true
  setTimeout(() => {
    loading.value = false
    ElMessage.success('登录成功')
    router.push('/supervision/dashboard')
  }, 1500)
}

const sendCode = () => {
  if (!smsForm.phone) {
    ElMessage.warning('请输入手机号')
    return
  }
  countdown.value = 60
  const timer = setInterval(() => {
    countdown.value--
    if (countdown.value <= 0) {
      clearInterval(timer)
    }
  }, 1000)
  ElMessage.success('验证码已发送')
}

const quickLogin = (role) => {
  loading.value = true
  setTimeout(() => {
    loading.value = false
    ElMessage.success('登录成功')
    if (role === 'supervisor' || role === 'expert') {
      router.push('/supervision/dashboard')
    } else {
      router.push('/service/pond')
    }
  }, 1000)
}
</script>

<style lang="scss" scoped>
.login-container {
  width: 100%;
  height: 100%;
  display: flex;
  flex-direction: column;
  position: relative;
  overflow: hidden;
}

.login-bg {
  position: absolute;
  inset: 0;
  background: linear-gradient(135deg, #0d1b2a 0%, #1b2838 50%, #0d1b2a 100%);
  
  .bg-overlay {
    position: absolute;
    inset: 0;
    background: 
      radial-gradient(circle at 20% 30%, rgba(64, 158, 255, 0.1) 0%, transparent 40%),
      radial-gradient(circle at 80% 70%, rgba(103, 194, 58, 0.1) 0%, transparent 40%);
  }
  
  .bg-particles {
    position: absolute;
    inset: 0;
    
    .particle {
      position: absolute;
      width: 4px;
      height: 4px;
      background: rgba(64, 158, 255, 0.3);
      border-radius: 50%;
      animation: float 15s infinite;
      
      @for $i from 1 through 20 {
        &:nth-child(#{$i}) {
          left: random(100) * 1%;
          top: random(100) * 1%;
          animation-delay: random(15) * 1s;
          animation-duration: (10 + random(10)) * 1s;
        }
      }
    }
  }
}

@keyframes float {
  0%, 100% {
    transform: translateY(0) translateX(0);
    opacity: 0;
  }
  10% {
    opacity: 1;
  }
  90% {
    opacity: 1;
  }
  100% {
    transform: translateY(-100vh) translateX(50px);
    opacity: 0;
  }
}

.login-content {
  flex: 1;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  position: relative;
  z-index: 1;
  padding: 40px 20px;
}

.login-header {
  text-align: center;
  margin-bottom: 40px;
  
  .logo {
    display: flex;
    align-items: center;
    justify-content: center;
    margin-bottom: 20px;
    
    .logo-icon {
      font-size: 48px;
      color: #409EFF;
      margin-right: 12px;
    }
    
    .logo-text {
      font-size: 24px;
      font-weight: 700;
      background: linear-gradient(135deg, #00c6fb 0%, #005bea 100%);
      -webkit-background-clip: text;
      -webkit-text-fill-color: transparent;
      background-clip: text;
    }
  }
  
  h1 {
    font-size: 28px;
    font-weight: 600;
    color: #fff;
    margin: 0 0 10px 0;
  }
  
  p {
    font-size: 14px;
    color: #909399;
    margin: 0;
  }
}

.login-card {
  width: 100%;
  max-width: 420px;
  background: rgba(13, 35, 57, 0.9);
  border: 1px solid rgba(64, 158, 255, 0.3);
  border-radius: 16px;
  padding: 30px;
  backdrop-filter: blur(10px);
  
  .login-tabs {
    :deep(.el-tabs__header) {
      margin-bottom: 24px;
      
      .el-tabs__nav-wrap::after {
        background-color: rgba(64, 158, 255, 0.2);
      }
      
      .el-tabs__item {
        font-size: 15px;
        color: #909399;
        
        &.is-active {
          color: #409EFF;
        }
      }
      
      .el-tabs__active-bar {
        background-color: #409EFF;
      }
    }
  }
  
  .el-form-item {
    margin-bottom: 20px;
    
    :deep(.el-input__wrapper) {
      background: rgba(64, 158, 255, 0.1);
      border: 1px solid rgba(64, 158, 255, 0.2);
      box-shadow: none;
      
      &:hover, &.is-focus {
        border-color: #409EFF;
      }
    }
    
    :deep(.el-input__inner) {
      color: #fff;
      
      &::placeholder {
        color: #909399;
      }
    }
    
    :deep(.el-input__prefix) {
      color: #409EFF;
    }
  }
  
  .form-options {
    display: flex;
    justify-content: space-between;
    align-items: center;
    width: 100%;
    
    :deep(.el-checkbox__label) {
      color: #909399;
    }
  }
  
  .sms-input {
    display: flex;
    gap: 12px;
    
    .el-input {
      flex: 1;
    }
  }
  
  .el-button--primary {
    width: 100%;
    height: 44px;
    font-size: 16px;
    background: linear-gradient(135deg, #409EFF 0%, #337ecc 100%);
    border: none;
    
    &:hover {
      background: linear-gradient(135deg, #66b1ff 0%, #409EFF 100%);
    }
  }
  
  .login-footer {
    margin-top: 20px;
    padding-top: 20px;
    border-top: 1px solid rgba(64, 158, 255, 0.15);
    
    .role-switch {
      display: flex;
      align-items: center;
      justify-content: center;
      gap: 8px;
      
      span {
        font-size: 13px;
        color: #909399;
      }
    }
  }
}

.demo-info {
  margin-top: 40px;
  text-align: center;
  
  h4 {
    font-size: 14px;
    color: #909399;
    margin: 0 0 16px 0;
  }
  
  .demo-list {
    display: flex;
    gap: 24px;
    
    .demo-item {
      display: flex;
      align-items: center;
      gap: 6px;
      font-size: 12px;
      color: #c0c4cc;
      
      .el-icon {
        color: #409EFF;
      }
    }
  }
}

.login-footer-bar {
  padding: 16px;
  text-align: center;
  font-size: 12px;
  color: #606266;
  position: relative;
  z-index: 1;
}
</style>
