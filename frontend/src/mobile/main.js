import { createApp } from 'vue'
import Vant from 'vant'
import 'vant/lib/index.css'
import App from './App.vue'
import router from './router'
import './styles.css'

// 骨架阶段全量引入 Vant 以求稳定；正式阶段建议用 unplugin-vue-components 按需引入以减小包体
const app = createApp(App)
app.use(Vant)
app.use(router)
app.mount('#app')
