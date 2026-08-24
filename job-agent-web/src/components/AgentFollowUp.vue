<script setup>
import { ref, watch } from 'vue'
import { continueAgentChat } from '../api/jobAgent'

const props = defineProps({
  conversationId: { type: String, required: true },
})

const message = ref('')
const messages = ref([])
const loading = ref(false)
const error = ref('')

watch(() => props.conversationId, () => {
  message.value = ''
  messages.value = []
  loading.value = false
  error.value = ''
})

async function sendMessage() {
  const content = message.value.trim()
  if (!content || loading.value) return

  loading.value = true
  error.value = ''
  try {
    const response = await continueAgentChat(props.conversationId, content)
    messages.value = [
      ...messages.value,
      { role: 'user', content },
      { role: 'assistant', content: response.reply || '后端未返回追问结果' },
    ].slice(-10)
    message.value = ''
  } catch (requestError) {
    error.value = requestError.message || '追问失败，请稍后重试。'
  } finally {
    loading.value = false
  }
}

function handleKeydown(event) {
  if (event.key !== 'Enter' || event.shiftKey || event.isComposing) return
  event.preventDefault()
  sendMessage()
}
</script>

<template>
  <section class="follow-up-card">
    <div class="follow-up-heading">
      <div><h3>继续追问</h3><p>可以针对本次岗位分析、面试题或准备建议继续提问。</p></div>
      <span>Enter 发送，Shift + Enter 换行</span>
    </div>

    <div v-if="messages.length" class="follow-up-messages" aria-live="polite">
      <div v-for="(item, index) in messages" :key="`${index}-${item.role}`" :class="['follow-up-message', item.role]">
        <strong>{{ item.role === 'user' ? '你' : '求职助手' }}</strong>
        <p>{{ item.content }}</p>
      </div>
    </div>

    <div class="follow-up-input" :class="{ invalid: error }">
      <textarea
        v-model="message"
        maxlength="2000"
        :disabled="loading"
        placeholder="例如：把第二道题讲简单一点"
        @input="error = ''"
        @keydown="handleKeydown"
      ></textarea>
      <button class="primary-button" type="button" :disabled="loading || !message.trim()" @click="sendMessage">
        {{ loading ? '回答中' : '发送' }}
      </button>
    </div>
    <p v-if="error" class="follow-up-error" role="alert">{{ error }}</p>
  </section>
</template>
