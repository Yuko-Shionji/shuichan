import { defineConfig } from 'vite'
import vue from '@vitejs/plugin-vue'
import { fileURLToPath, URL } from 'url'

export default defineConfig({
  plugins: [vue()],
  test: {
    // 使用 jsdom 环境模拟浏览器
    environment: 'jsdom',
    // 配置测试覆盖率
    coverage: {
<<<<<<< HEAD
      provider: 'v8',
=======
      provider: 'c8',
>>>>>>> 14f98122adc0e36a1614231645ab1e38410aaff0
      include: ['src/**/*.{js,vue}'],
      exclude: ['node_modules', 'src/main.js', 'src/router/**', 'src/assets/**'],
      reporter: ['text', 'json', 'html']
    },
    // 测试文件匹配模式
    include: ['tests/**/*.{test,spec}.{js,ts}'],
    // 全局测试设置
    setupFiles: ['tests/setup.js'],
    // 启用 watch 模式
    watch: false
  },
  resolve: {
    alias: {
      '@': fileURLToPath(new URL('./src', import.meta.url))
    }
  }
})