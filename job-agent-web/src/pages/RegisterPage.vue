<script setup>
import { onBeforeUnmount, ref } from 'vue'
import { useRouter } from 'vue-router'
import { registerAccount, sendVerificationCode } from '../api/auth'

const router = useRouter()
const email = ref('')
const verificationCode = ref('')
const password = ref('')
const confirmPassword = ref('')
const showPassword = ref(false)
const showConfirmPassword = ref(false)
const sending = ref(false)
const registering = ref(false)
const countdown = ref(0)
const error = ref('')
const notice = ref('')
let countdownTimer

function normalizedEmail() {
  return email.value.trim().toLowerCase()
}

function validateEmail() {
  const value = normalizedEmail()
  if (!value) return '请输入邮箱。'
  if (!/^[^\s@]+@[^\s@]+\.[^\s@]+$/.test(value)) return '请输入正确的邮箱格式。'
  if (!value.endsWith('@qq.com') && !value.endsWith('@163.com')) return '目前只支持QQ邮箱和163邮箱。'
  return ''
}

function startCountdown(seconds) {
  clearInterval(countdownTimer)
  countdown.value = Math.max(0, Number(seconds) || 0)
  if (!countdown.value) return
  countdownTimer = setInterval(() => {
    countdown.value -= 1
    if (countdown.value <= 0) clearInterval(countdownTimer)
  }, 1000)
}

async function sendCode() {
  const validationError = validateEmail()
  if (validationError) {
    error.value = validationError
    return
  }

  sending.value = true
  error.value = ''
  notice.value = ''
  try {
    const result = await sendVerificationCode(normalizedEmail())
    notice.value = result.message || '验证码已发送'
    startCountdown(result.resendAfterSeconds)
  } catch (requestError) {
    error.value = requestError.message || '验证码发送失败，请稍后重试。'
  } finally {
    sending.value = false
  }
}

function validateRegistration() {
  const emailError = validateEmail()
  if (emailError) return emailError
  if (!/^\d{6}$/.test(verificationCode.value.trim())) return '验证码必须是6位数字。'
  if (password.value.length < 8 || password.value.length > 64) return '密码长度必须为8到64位。'
  if (!/[A-Za-z]/.test(password.value) || !/\d/.test(password.value)) return '密码必须同时包含英文字母和数字。'
  if (password.value !== confirmPassword.value) return '两次输入的密码不一致。'
  return ''
}

async function submit() {
  const validationError = validateRegistration()
  if (validationError) {
    error.value = validationError
    return
  }

  registering.value = true
  error.value = ''
  try {
    await registerAccount(normalizedEmail(), password.value, verificationCode.value.trim())
    await router.replace({
      name: 'login',
      query: { registered: 'true', email: normalizedEmail() },
    })
  } catch (requestError) {
    error.value = requestError.message || '注册失败，请稍后重试。'
  } finally {
    registering.value = false
  }
}

onBeforeUnmount(() => clearInterval(countdownTimer))
</script>

<template>
  <main class="auth-page">
    <section class="auth-shell">
      <div class="auth-brand"><span class="brand-mark">J</span><div><strong>JobPilot</strong><small>求职分析工具</small></div></div>
      <div class="auth-card">
        <div class="auth-heading"><h1>注册账号</h1><p>使用QQ邮箱或163邮箱完成注册</p></div>
        <form @submit.prevent="submit">
          <label class="auth-field"><span>邮箱</span><input v-model="email" type="email" autocomplete="email" maxlength="100" placeholder="请输入QQ邮箱或163邮箱" :disabled="registering" @input="error = ''; notice = ''" /></label>
          <label class="auth-field"><span>邮箱验证码</span><div class="verification-field"><input v-model="verificationCode" type="text" inputmode="numeric" autocomplete="one-time-code" maxlength="6" placeholder="6位数字验证码" :disabled="registering" @input="verificationCode = verificationCode.replace(/\D/g, '').slice(0, 6); error = ''" /><button type="button" :disabled="sending || registering || countdown > 0" @click="sendCode">{{ sending ? '发送中…' : countdown > 0 ? `${countdown}秒后重发` : '获取验证码' }}</button></div></label>
          <label class="auth-field"><span>密码</span><div class="password-field"><input v-model="password" :type="showPassword ? 'text' : 'password'" autocomplete="new-password" maxlength="64" placeholder="8到64位，包含字母和数字" :disabled="registering" @input="error = ''" /><button type="button" :disabled="registering" @click="showPassword = !showPassword">{{ showPassword ? '隐藏' : '显示' }}</button></div></label>
          <label class="auth-field"><span>确认密码</span><div class="password-field"><input v-model="confirmPassword" :type="showConfirmPassword ? 'text' : 'password'" autocomplete="new-password" maxlength="64" placeholder="请再次输入密码" :disabled="registering" @input="error = ''" /><button type="button" :disabled="registering" @click="showConfirmPassword = !showConfirmPassword">{{ showConfirmPassword ? '隐藏' : '显示' }}</button></div></label>
          <p v-if="notice" class="auth-notice" role="status">{{ notice }}</p>
          <p v-if="error" class="auth-error" role="alert">{{ error }}</p>
          <button class="auth-submit" type="submit" :disabled="registering">{{ registering ? '注册中…' : '注册' }}</button>
        </form>
        <p class="auth-switch">已有账号？<RouterLink to="/login">返回登录</RouterLink></p>
      </div>
    </section>
  </main>
</template>
