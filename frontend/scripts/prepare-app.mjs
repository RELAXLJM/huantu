// 将 dist-app/app.html 重命名为 index.html（Capacitor 的 WebView 固定加载 index.html）
// 仅做单文件 rename，比递归拷贝资源更可靠
import { renameSync, existsSync } from 'node:fs'
import { fileURLToPath } from 'node:url'
import { dirname, join } from 'node:path'

const root = dirname(fileURLToPath(import.meta.url))
const distApp = join(root, '..', 'dist-app')
const from = join(distApp, 'app.html')
const to = join(distApp, 'index.html')

if (!existsSync(from)) {
  console.error('[prepare-app] 未找到 dist-app/app.html，请先运行 vite build --config vite.config.app.js')
  process.exit(1)
}
renameSync(from, to)
console.log('[prepare-app] dist-app/index.html 已就绪')
