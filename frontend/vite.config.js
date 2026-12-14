import { defineConfig } from 'vite'
import vue from '@vitejs/plugin-vue'

// https://vitejs.dev/config/
export default defineConfig({
  plugins: [vue()],
  server: {
    port: 5173,
    open: false,
    // 联调代理：前端 /api 请求转发到 Spring Boot 后端
    proxy: {
      '/api': {
        target: process.env.API_PROXY || 'http://localhost:8080',
        changeOrigin: true
      }
    }
  }
})
