import { defineConfig } from 'vite'
import vue from '@vitejs/plugin-vue'
import fs from 'node:fs'
import path from 'node:path'
import { fileURLToPath } from 'node:url'

// 后端使用随机端口（server.port=${SERVER_PORT:0}）时，启动后会把实际端口写入
// backend/target/running.port；这里读取该文件，让 /api 代理自动指向后端实际端口。
const __dirname = path.dirname(fileURLToPath(import.meta.url))

function resolveBackendTarget() {
  if (process.env.API_PROXY) return process.env.API_PROXY
  const candidates = [
    path.resolve(__dirname, '../backend/target/running.port'),
    path.resolve(process.cwd(), '../backend/target/running.port'),
    path.resolve(process.cwd(), 'backend/target/running.port'),
  ]
  for (const portFile of candidates) {
    try {
      const port = fs.readFileSync(portFile, 'utf-8').trim()
      if (/^\d+$/.test(port)) return `http://localhost:${port}`
    } catch (e) {
      /* 尝试下一个候选路径 */
    }
  }
  return 'http://localhost:8080'
}

// https://vitejs.dev/config/
export default defineConfig({
  plugins: [vue()],
  server: {
    port: 5173,
    strictPort: false, // 5173 被占用时自动递增，寻找空闲端口
    open: false,
    // 联调代理：前端 /api 请求转发到 Spring Boot 后端（端口自动发现）
    proxy: {
      '/api': {
        target: resolveBackendTarget(),
        changeOrigin: true
      }
    }
  }
})
