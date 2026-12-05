import { defineConfig } from 'vite'
import vue from '@vitejs/plugin-vue'
import { fileURLToPath, URL } from 'node:url'

// 移动端 App 构建：入口 app.html → 输出 dist-app/index.html
// Capacitor 的 WebView 固定加载 webDir 下的 index.html，这里借 entry 名 index 直接产出
export default defineConfig({
  plugins: [vue()],
  build: {
    outDir: 'dist-app',
    rollupOptions: {
      input: {
        index: fileURLToPath(new URL('./app.html', import.meta.url))
      }
    }
  }
})
