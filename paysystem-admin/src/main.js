import { createApp } from 'vue'
import { createPinia } from 'pinia'
import { createVuetify } from 'vuetify'
import * as components from 'vuetify/components'
import * as directives from 'vuetify/directives'
import 'vuetify/styles'
import './style.css'
import App from './App.vue'
import router from './router'


const vuetify = createVuetify({
  components,
  directives,
})

const pinia = createPinia()

createApp(App).use(pinia).use(vuetify).mount('#app')


const app = createApp(App)
app.use(router)
app.mount('#app')
