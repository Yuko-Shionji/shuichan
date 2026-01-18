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
  build: {
    outDir: 'dist',
    assetsDir: 'assets',
    sourcemap: false
  },
  // 启用依赖预构建，并添加dayjs到预构建列表
  optimizeDeps: {
    include: ['dayjs']
  },
  // 确保ES模块的条件解析正确
  resolve: {
    alias: {
      '@': resolve(__dirname, 'src')
    },
    conditions: ['import', 'browser', 'default'],
    extensions: ['.js', '.vue', '.ts', '.jsx', '.tsx', '.json']
  }
})