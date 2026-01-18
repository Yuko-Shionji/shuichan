<template>
  <div class="login-container">
    <div class="login-box">
      <div class="login-header">
        <h2>福建宁德智慧水产养殖综合管理系统</h2>
        <p>请输入您的账号和密码</p>
      </div>
      <el-form :model="loginForm" :rules="loginRules" ref="loginFormRef" label-position="top">
        <el-form-item label="用户名" prop="username">
          <el-input
            v-model="loginForm.username"
            placeholder="请输入用户名"
            prefix-icon="User"
            clearable
          />
        </el-form-item>
        <el-form-item label="密码" prop="password">
          <el-input
            v-model="loginForm.password"
            type="password"
            placeholder="请输入密码"
            prefix-icon="Lock"
            show-password
          />
        </el-form-item>
        <el-form-item label="验证码" prop="captcha">
          <div class="captcha-container">
            <el-input
              v-model="loginForm.captcha"
              placeholder="请输入验证码"
              prefix-icon="Picture"
              clearable
            />
            <div class="captcha-image">
              <img :src="captchaUrl" @click="refreshCaptcha" alt="验证码">
            </div>
          </div>
        </el-form-item>
        <el-form-item>
          <el-checkbox v-model="loginForm.remember">记住密码</el-checkbox>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleLogin" :loading="loading" block>
            {{ loading ? '登录中...' : '登录' }}
          </el-button>
        </el-form-item>
      </el-form>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
// ========== ✅ 修改1：删掉原生axios，导入你封装好的request.js ==========
import request from '@/utils/request'

const router = useRouter()
const loginFormRef = ref()
const loading = ref(false)
const captchaUrl = ref('https://picsum.photos/120/40')

const loginForm = reactive({
  username: 'admin',
  password: '123456',
  captcha: '',
  remember: false
})

const loginRules = {
  username: [
    { required: true, message: '请输入用户名', trigger: 'blur' },
    { min: 3, max: 20, message: '用户名长度在 3 到 20 个字符', trigger: 'blur' }
  ],
  password: [
    { required: true, message: '请输入密码', trigger: 'blur' },
    { min: 6, max: 20, message: '密码长度在 6 到 20 个字符', trigger: 'blur' }
  ],
  captcha: [
    { required: true, message: '请输入验证码', trigger: 'blur' },
    { length: 4, message: '验证码长度为 4 个字符', trigger: 'blur' }
  ]
}

const refreshCaptcha = () => {
  captchaUrl.value = `https://picsum.photos/120/40?${Date.now()}`
}

const handleLogin = async () => {
  if (!loginFormRef.value) return
  
  await loginFormRef.value.validate(async (valid) => {
    if (valid) {
      loading.value = true
      try {
        // ========== ✅ 修改2：用封装的request.post 替换 axios.post ==========
        // ========== ✅ 修改3：请求地址去掉 /api 前缀，因为request里的baseURL会自动拼接 ==========
        const response = await request.post('/marine-supervision/auth/login', {
          username: loginForm.username,
          password: loginForm.password
        })

        // ========== ✅ 这里不用判断response.code！你的响应拦截器已经做了判断 ==========
        // 能走到这里，说明后端返回的code一定是200，登录成功！
        localStorage.setItem('token', response.data.token)
        localStorage.setItem('userInfo', JSON.stringify(response.data.userInfo))
        ElMessage.success('登录成功')
        router.push('/dashboard')

      } catch (error) {
        console.error('登录请求失败:', error)
        // 这里的error就是你拦截器里抛出的错误信息，直接提示即可
        ElMessage.error(error.message || '登录失败，请检查账号密码或验证码')
        refreshCaptcha()
      } finally {
        loading.value = false
      }
    }
  })
}
</script>

<style scoped>
.login-container {
  display: flex;
  justify-content: center;
  align-items: center;
  height: 100vh;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
}

.login-box {
  width: 400px;
  background: #fff;
  border-radius: 10px;
  padding: 30px;
  box-shadow: 0 10px 30px rgba(0, 0, 0, 0.2);
}

.login-header {
  text-align: center;
	margin-bottom: 30px;
}

.login-header h2 {
  color: #304156;
  margin-bottom: 10px;
}

.login-header p {
  color: #909399;
  font-size: 14px;
}

.captcha-container {
  display: flex;
  gap: 10px;
}

.captcha-image {
  display: flex;
  align-items: center;
}

.captcha-image img {
  width: 120px;
  height: 40px;
  border-radius: 4px;
  cursor: pointer;
}
</style>