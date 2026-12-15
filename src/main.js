import { createApp } from 'vue'
import ElementPlus from 'element-plus'
import zhCn from 'element-plus/es/locale/lang/zh-cn'
import 'element-plus/dist/index.css'
import 'element-plus/theme-chalk/dark/css-vars.css'
import App from './App.vue'
import router from './router'
import { initKb } from './api/kbStore'
import './styles/main.css'

const app = createApp(App)

app.use(ElementPlus, { locale: zhCn })
app.use(router)

app.mount('#app')

// 启动时从后端预取知识树与题库
initKb()
