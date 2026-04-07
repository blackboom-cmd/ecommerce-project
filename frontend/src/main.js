import { createApp } from 'vue'
import App from './App.vue'
import router from './router'

import ElementPlus from 'element-plus'
import 'element-plus/dist/index.css'

// ✅ 导入 axios
import axios from 'axios'

// ⭐ 设置全局默认带 cookie
axios.defaults.withCredentials = true

createApp(App)
    .use(router)
    .use(ElementPlus)
    .mount('#app')