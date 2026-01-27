import { defineConfig } from 'vite'
import vue from '@vitejs/plugin-vue'
import path from 'path'

export default defineConfig({
  plugins: [vue()],
  resolve: {
    alias: {
      '@': path.resolve(__dirname, 'src')
    }
  },
  server: {
    port: 3000,
    cors: true,
    strictPort: true,
    proxy: {
      '/api': {
<<<<<<< HEAD
        target: 'http://localhost:8080',
=======
        target: 'http://localhost:8082',
>>>>>>> 14f98122adc0e36a1614231645ab1e38410aaff0
        changeOrigin: true,
        secure: false
      }
    }
  },
  build: {
    assetsDir: 'assets',
<<<<<<< HEAD
    minify: 'terser',
    terserOptions: {
      compress: {
        drop_console: true,
        drop_debugger: true
      }
    },
=======
>>>>>>> 14f98122adc0e36a1614231645ab1e38410aaff0
    rollupOptions: {
      output: {
        chunkFileNames: 'assets/js/[name]-[hash].js',
        entryFileNames: 'assets/js/[name]-[hash].js',
<<<<<<< HEAD
        assetFileNames: 'assets/[ext]/[name]-[hash].[ext]',
        manualChunks: {
          'vendor': ['vue', 'vue-router', 'axios'],
          'element-plus': ['element-plus'],
          'echarts': ['echarts']
        }
=======
        assetFileNames: 'assets/[ext]/[name]-[hash].[ext]'
>>>>>>> 14f98122adc0e36a1614231645ab1e38410aaff0
      }
    }
  },
  css: {
    preprocessorOptions: {
      scss: {
        additionalData: `@import "@/styles/variables.scss";`
      }
    }
  }
})