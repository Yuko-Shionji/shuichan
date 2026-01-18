<template>
  <div class="login-container">
    <div class="login-form-wrapper">
      <div class="logo">
        <el-icon><House /></el-icon>
        <h1>水产养殖管理系统</h1>
      </div>
      
      <el-form ref="formRef" :model="formData" label-width="80px" class="login-form">
        <el-form-item label="用户名" prop="username" :required="true">
          <el-input
            v-model="formData.username"
            placeholder="请输入用户名"
            prefix-icon="User"
          />
        </el-form-item>
        
        <el-form-item label="密码" prop="password" :required="true">
          <el-input
            v-model="formData.password"
            type="password"
            placeholder="请输入密码"
            prefix-icon="Lock"
            show-password
          />
        </el-form-item>
        
        <el-form-item>
          <el-checkbox v-model="formData.remember">记住密码</el-checkbox>
        </el-form-item>
        
        <el-form-item>
          <el-button type="primary" @click="handleLogin" :loading="isLoading" style="width: 100%">
            登录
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
import { House, User, Lock } from '@element-plus/icons-vue'

const router = useRouter()
const formRef = ref(null)
const isLoading = ref(false)

const formData = reactive({
  username: 'admin',
  password: 'password',
  remember: false
})

const handleLogin = async () => {
  if (!formRef.value) return
  
  try {
    await formRef.value.validate()
    isLoading.value = true
    
    // 模拟登录请求
    // const response = await login(formData.username, formData.password)
    
    // 保存token
    localStorage.setItem('token', 'mock-token')
    
    // 如果需要记住密码
    if (formData.remember) {
      localStorage.setItem('username', formData.username)
    } else {
      localStorage.removeItem('username')
    }
    
    ElMessage.success('登录成功')
    
    // 跳转到首页
    router.push({ name: 'Home' })
  } catch (error) {
    console.error('登录失败:', error)
    ElMessage.error('登录失败，请检查用户名和密码')
  } finally {
    isLoading.value = false
  }
}
</script>

<style scoped>
.login-container {
  min-height: 100vh;
  background: linear-gradient(135deg, #409eff 0%, #66b1ff 100%);
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 20px;
}

.login-form-wrapper {
  width: 100%;
  max-width: 400px;
  background-color: white;
  border-radius: 12px;
  padding: 24px;
  box-shadow: 0 8px 24px rgba(0, 0, 0, 0.15);
}

.logo {
  text-align: center;
  margin-bottom: 24px;
}

.logo .el-icon {
  font-size: 48px;
  color: #409eff;
  margin-bottom: 12px;
}

.logo h1 {
  font-size: 20px;
  font-weight: 600;
  color: #303133;
  margin: 0;
}

.login-form {
  margin-top: 24px;
}

.login-form .el-form-item {
  margin-bottom: 20px;
}
</style>