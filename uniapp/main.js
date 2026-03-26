import App from './App'

// #ifndef VUE3
import Vue from 'vue'
import './uni.promisify.adaptor'
Vue.config.productionTip = false
App.mpType = 'app'
const app = new Vue({
  ...App
})
app.$mount()
// #endif

// #ifdef VUE3
import { createSSRApp } from 'vue'
import { createPinia } from 'pinia'
import uviewPlus from '@/uni_modules/uview-plus'

export function createApp() {
  const app = createSSRApp(App)
  
  // 创建并使用Pinia
  const pinia = createPinia()
  app.use(pinia)
  
  // 使用 uview-plus
  app.use(uviewPlus)
  
  return {
    app
  }
}
// #endif