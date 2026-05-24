import Vue from 'vue'
import App from './App.vue'
import router from './router'
import store from './store'
import Message from './plugins/Message'
import 'layui/dist/css/layui.css'
import 'jquery'
import 'layui/dist/layui.js'
import './assets/styles/global.css'
import './router/permission'

Vue.use(Message)

Vue.config.productionTip = false

new Vue({
  router,
  store,
  render: h => h(App)
}).$mount('#app')
