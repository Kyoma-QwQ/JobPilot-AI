<script setup>
import { computed, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { signIn } from '../stores/auth'

const route = useRoute()
const router = useRouter()
const email = ref(typeof route.query.email === 'string' ? route.query.email : '')
const password = ref('')
const showPassword = ref(false)
const loading = ref(false)
const error = ref('')

const notice = computed(() => {
  if (route.query.reason === 'expired') return '登录已过期，请重新登录'
  if (route.query.registered === 'true') return '注册成功，请登录'
  return ''
})

function validate() {
  const normalizedEmail = email.value.trim().toLowerCase()
  if (!normalizedEmail) return '请输入邮箱。'
  if (!/^[^\s@]+@[^\s@]+\.[^\s@]+$/.test(normalizedEmail)) return '请输入正确的邮箱格式。'
  if (!normalizedEmail.endsWith('@qq.com') && !normalizedEmail.endsWith('@163.com')) return '目前只支持QQ邮箱和163邮箱。'
  if (!password.value) return '请输入密码。'
  return ''
}

async function submit() {
  const validationError = validate()
  if (validationError) {
    error.value = validationError
    return
  }

  loading.value = true
  error.value = ''
  try {
    await signIn(email.value.trim().toLowerCase(), password.value)
    const redirect = typeof route.query.redirect === 'string'
      && route.query.redirect.startsWith('/')
      && !route.query.redirect.startsWith('//')
      ? route.query.redirect
      : '/'
    await router.replace(redirect)
  } catch (requestError) {
    error.value = requestError.message || '登录失败，请稍后重试。'
  } finally {
    loading.value = false
  }
}
</script>

<template>
  <main class="auth-page">
    <section class="auth-shell">
      <div class="auth-brand"><span class="brand-mark">J</span><div><strong>JobPilot</strong><small>求职分析工具</small></div></div>
      <div class="auth-card">
        <div class="auth-heading"><h1>登录</h1><p>登录后继续使用岗位分析与面试准备功能</p></div>
        <p v-if="notice" class="auth-notice" role="status">{{ notice }}</p>
        <form @submit.prevent="submit">
          <label class="auth-field"><span>邮箱</span><input v-model="email" type="email" autocomplete="email" maxlength="100" placeholder="请输入QQ邮箱或163邮箱" :disabled="loading" @input="error = ''" /></label>
          <label class="auth-field"><span>密码</span><div class="password-field"><input v-model="password" :type="showPassword ? 'text' : 'password'" autocomplete="current-password" maxlength="64" placeholder="请输入密码" :disabled="loading" @input="error = ''" /><button type="button" :disabled="loading" @click="showPassword = !showPassword">{{ showPassword ? '隐藏' : '显示' }}</button></div></label>
          <p v-if="error" class="auth-error" role="alert">{{ error }}</p>
          <button class="auth-submit" type="submit" :disabled="loading">{{ loading ? '登录中…' : '登录' }}</button>
        </form>
        <p class="auth-switch">还没有账号？<RouterLink to="/register">注册账号</RouterLink></p>
      </div>
    </section>
  </main>
</template>
