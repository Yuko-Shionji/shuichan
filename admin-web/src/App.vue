<!-- src/App.vue -->
<template>
  <div id="app">
    <router-view />
  </div>
</template>

<script setup>
import { onMounted } from 'vue'
import { useRouter } from 'vue-router'

const router = useRouter()

onMounted(() => {
  // 防止右键菜单
  document.addEventListener('contextmenu', (e) => {
    e.preventDefault()
  }, false)

  // 初始化路由
  const token = localStorage.getItem('token')
  if (!token && router.currentRoute.value.path !== '/login') {
    router.push('/login')
  }
})
</script>

<style>
#app {
  width: 100vw;
  height: 100vh;
  overflow: hidden;
  background: #0a1929;
}

/* 全局样式 */
* {
  box-sizing: border-box;
}

/* 动画类 */
.fade-enter-active,
.fade-leave-active {
  transition: opacity 0.3s ease;
}

.fade-enter-from,
.fade-leave-to {
  opacity: 0;
}
</style>