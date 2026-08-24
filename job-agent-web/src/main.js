import { createApp } from 'vue'
import App from './App.vue'
import router from './router'
import { setUnauthorizedHandler } from './api/client'
import { clearAuthState } from './stores/auth'
import './styles.css'

setUnauthorizedHandler(() => {
  clearAuthState()
  const currentRoute = router.currentRoute.value
  if (currentRoute.name !== 'login') {
    router.replace({
      name: 'login',
      query: { redirect: currentRoute.fullPath, reason: 'expired' },
    })
  }
})

createApp(App).use(router).mount('#app')
