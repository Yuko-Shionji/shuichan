<template>
  <div class="body">
    <!-- 动态海洋气泡背景 -->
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

    <div class="container">
      <div class="drop">
        <div class="content">
          <h2>系统登录</h2>
          <el-form :model="loginForm" :rules="loginRules" ref="loginFormRef" label-position="top">
            <div class="inputBox">
              <el-input
                  v-model="loginForm.username"
                  placeholder="请输入用户名"
                  border="none"
                  clearable
                  autocomplete="off"
              />
            </div>
            <div class="inputBox">
              <el-input
                  v-model="loginForm.password"
                  type="password"
                  placeholder="请输入密码"
                  border="none"
                  show-password
                  autocomplete="off"
              />
            </div>
            <div class="inputBox captcha-box">
              <el-input
                  v-model="loginForm.captcha"
                  placeholder="请输入验证码"
                  border="none"
                  clearable
                  autocomplete="off"
                  class="captcha-input"
              />
              <div class="captcha-img" @click="refreshCaptcha">
                <img :src="captchaUrl" alt="点击刷新验证码">
              </div>
            </div>
            <div class="remember-box">
              <el-checkbox v-model="loginForm.remember" border="none">记住密码</el-checkbox>
            </div>
            <div class="inputBox">
              <el-button type="primary" @click="handleLogin" :loading="loading" class="login-btn">
                {{ loading ? '登录中' : '登录' }}
              </el-button>
            </div>
          </el-form>
        </div>
      </div>
      <a href="#" class="btns">忘记密码？</a>
      <a href="/register" class="btns signup">没有账号？立即注册</a>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import request from '@/utils/request'

const router = useRouter()
const loginFormRef = ref()
const loading = ref(false)
const captchaUrl = ref(`https://picsum.photos/120/40?${Date.now()}`)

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
        const response = await request.post('/marine-supervision/auth/login', {
          username: loginForm.username,
          password: loginForm.password
        })
        localStorage.setItem('token', response.data.token)
        localStorage.setItem('userInfo', JSON.stringify(response.data.userInfo))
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
</script>

<style scoped lang="scss">
@import url('https://fonts.googleapis.com/css?family=Poppins:200,300,400,500,600,700,800,900&display=swap');

* {
  margin: 0;
  padding: 0;
  box-sizing: border-box;
  font-family: 'Poppins', sans-serif;
}

.body {
  display: flex;
  justify-content: center;
  align-items: center;
  min-height: 100vh;
  background: linear-gradient(135deg, #e0f7fa, #b2ebf2, #80deea);
  overflow: hidden;
  position: relative;
}

.bubbles {
  position: absolute;
  width: 100%;
  height: 100%;
  z-index: 0;
}
.bubble {
  position: absolute;
  border-radius: 50%;
  background: rgba(255, 255, 255, 0.2);
  box-shadow: inset 0 0 10px rgba(255, 255, 255, 0.5);
  animation: float 8s linear infinite;
  opacity: 0.7;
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

@keyframes float {
  0% { transform: translateY(100vh) scale(0.8); opacity: 0; }
  50% { opacity: 0.9; }
  100% { transform: translateY(-10vh) scale(1.2); opacity: 0; }
}

.container {
  position: relative;
  right: -320px;
  display: flex;
  justify-content: center;
  align-items: center;
  z-index: 1;

  .drop {
    position: relative;
    width: 420px;
    height: 420px;
    box-shadow: inset 25px 25px 30px rgba(0, 0, 0, 0.06),
    30px 40px 25px rgba(0, 0, 0, 0.06),
    inset -25px -25px 30px rgba(255, 255, 255, 0.95);
    transition: 0.5s;
    display: flex;
    justify-content: center;
    align-items: center;
    border-radius: 50% 50% 30% 70% / 37% 45% 55% 63%;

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

      h2 {
        color: #2c3e50;
        font-size: 1.8em;
        margin-bottom: 10px;
      }

      :deep(.el-form) {
        display: flex;
        flex-direction: column;
        gap: 22px;
        justify-content: center;
        align-items: center;
        width: 100%;
      }

      .inputBox {
        position: relative;
        width: 260px;
        box-shadow: inset 3px 6px 12px rgba(0, 0, 0, 0.1),
        inset -3px -6px 12px rgba(255, 255, 255, 1),
        18px 18px 15px rgba(0, 0, 0, 0.06);
        border-radius: 28px;

        :deep(input) {
          border: none;
          outline: none;
          background: transparent;
          width: 100%;
          font-size: 1.05em;
          padding: 12px 18px;
          color: #333;
        }
        :deep(.el-input__clear) {
          color: #999;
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
          padding: 0;
        }
        .captcha-img {
          width: 90px;
          height: 34px;
          cursor: pointer;
          border-radius: 8px;
          overflow: hidden;
          img {
            width: 100%;
            height: 100%;
            object-fit: cover;
          }
        }
      }

      .remember-box {
        width: 260px;
        text-align: left;
        :deep(.el-checkbox__label) {
          color: #666;
          font-size: 0.9em;
        }
        :deep(.el-checkbox__inner) {
          box-shadow: inset 1px 1px 2px rgba(0,0,0,0.1), inset -1px -1px 2px #fff;
          border: none;
          background: transparent;
        }
      }

      .inputBox:last-child {
        width: 140px;
        background: #00a8e8;
        box-shadow: inset 3px 6px 12px rgba(0, 0, 0, 0.1),
        18px 18px 15px rgba(0, 0, 0, 0.06);
        transition: 0.5s;
        display: flex;
        justify-content: center;
        align-items: center;
        padding: 8px 0;

        :deep(.login-btn) {
          border: none;
          outline: none;
          background: transparent;
          color: #fff;
          font-size: 1.1em;
          cursor: pointer;
          letter-spacing: 0.1em;
          font-weight: 500;
          width: 100%;
          padding: 12px 0;
        }
      }

      .inputBox:last-child:hover {
        width: 170px;
      }

      .inputBox:before {
        content: '';
        position: absolute;
        top: 10px;
        left: 50%;
        transform: translateX(-50%);
        width: 70%;
        height: 6px;
        background: rgba(255, 255, 255, 0.5);
        border-radius: 5px;
        z-index: 9;
      }
    }
  }

  .drop:hover {
    border-radius: 50%;
  }

  .drop:before {
    content: '';
    position: absolute;
    top: 60px;
    left: 100px;
    width: 40px;
    height: 40px;
    border-radius: 50%;
    background: #fff;
    opacity: 0.9;
  }

  .drop:after {
    content: '';
    position: absolute;
    top: 110px;
    left: 130px;
    width: 18px;
    height: 18px;
    border-radius: 50%;
    background: #fff;
    opacity: 0.9;
  }

  .btns {
    position: absolute;
    right: -140px;
    bottom: -20px;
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
    inset -10px -10px 15px rgba(255, 255, 255, 0.5);
    border-radius: 28% 72% 66% 34% / 75% 48% 52% 25%;
  }

  .btns.signup {
    bottom: 180px;
    right: -230px;
    width: 90px;
    height: 90px;
    border-radius: 61% 39% 28% 72% / 47% 58% 42% 53%;
    background: #01b4ff;
    box-shadow: inset 10px 10px 10px rgba(1, 180, 255, 0.05),
    15px 25px 10px rgba(1, 180, 255, 0.1),
    15px 20px 20px rgba(1, 180, 255, 0.1),
    inset -10px -10px 15px rgba(255, 255, 255, 0.5);
  }

  .btns:hover {
    border-radius: 50%;
  }

  .btns:before {
    content: '';
    position: absolute;
    top: 20px;
    left: 35px;
    width: 22px;
    height: 22px;
    border-radius: 50%;
    background: #fff;
    opacity: 0.45;
  }

  .btns.signup:before {
    left: 22px;
    width: 16px;
    height: 16px;
  }
}
</style>