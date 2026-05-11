import { defineConfig } from 'vite'
import vue from '@vitejs/plugin-vue'

export default defineConfig({
  plugins: [vue()],
  server: {
    proxy: {
      '/api': {
        target: 'http://localhost:8080', // 你的后端端口
        changeOrigin: true
      },
      '^/images/[0-9a-fA-F-]+\\.(jpg|jpeg|png|webp)$': {
        target: 'http://localhost:8080', // 只代理后端上传目录中的 UUID 图片
        changeOrigin: true
      }
    }
  }
})
