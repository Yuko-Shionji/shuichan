import { defineConfig } from 'vite'
import vue from '@vitejs/plugin-vue'
import path from 'path'

export default defineConfig({
  plugins: [vue()],
  resolve: {
    alias: { '@': path.resolve(__dirname, 'src') }
  },
  server: {
    port: 3000,
    cors: true,
    strictPort: true,
    proxy: {
      // 匹配前端所有/api开头的请求
      '/api': {
        target: 'http://localhost:8082', // ✅ 你的后端真实端口 8082 正确！
        changeOrigin: true, // ✅ 必须开，解决跨域
        secure: false,
        followRedirects: true,
        // ✅ 核心：精准重写路径！把 /api/marine-supervision/xxx → /xxx
        rewrite: (path) => path.replace(/^\/api\/marine-supervision/, '') 
      }
    }
  },
  build: {
    assetsDir: 'assets',
    rollupOptions: {
      output: {
        chunkFileNames: 'assets/js/[name]-[hash].js',
        entryFileNames: 'assets/js/[name]-[hash].js',
        assetFileNames: 'assets/[ext]/[name]-[hash].[ext]'
      }
    }
  }
})