import { defineConfig } from 'vite'
import vue from '@vitejs/plugin-vue'
import { resolve } from 'path'

// 简化的Vite配置
export default defineConfig({
  plugins: [vue()],
  server: {
    port: 5173,
    open: true,
    proxy: {
      '/api': {
        target: 'http://localhost:8080',
        changeOrigin: true
      }
    }
  },
  resolve: {
    alias: {
      '@': resolve(__dirname, 'src')
    },
    // 确保ES模块的条件解析正确
    conditions: ['import', 'browser', 'default'],
    extensions: ['.js', '.vue', '.ts', '.jsx', '.tsx', '.json']
  },
  build: {
    outDir: 'dist',
    assetsDir: 'assets',
    sourcemap: false
  },
<<<<<<< HEAD
  // 启用依赖预构建，确保模块正确解析
  optimizeDeps: {
    disabled: false
=======
  // 禁用依赖预构建，避免模块解析问题
  optimizeDeps: {
    disabled: true
>>>>>>> 14f98122adc0e36a1614231645ab1e38410aaff0
  }
})