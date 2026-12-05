import { defineConfig } from 'vite'
import vue from '@vitejs/plugin-vue'

// https://vite.dev/config/
// 网页版构建（Element Plus），入口 index.html
export default defineConfig({
  plugins: [vue()]
})
