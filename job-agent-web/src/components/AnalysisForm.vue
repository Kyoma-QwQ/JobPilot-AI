<script setup>
const props = defineProps({
  techStack: { type: String, default: '' },
  loading: Boolean,
  error: String,
})
const emit = defineEmits(['update:techStack', 'submit', 'clear', 'clear-error'])

const example = 'Java、Spring Boot、MySQL、Redis'
</script>

<template>
  <section class="form-card tech-stack-form">
    <div class="card-heading tech-stack-heading">
      <div>
        <h2>你掌握的技术栈</h2>
        <p>输入你掌握的技术栈，例如 Java、Spring Boot、MySQL、Redis，AI 将为你分析适合的岗位和匹配程度。</p>
      </div>
      <button
        class="text-button"
        type="button"
        :disabled="loading"
        @click="$emit('update:techStack', example); $emit('clear-error')"
      >
        填入示例
      </button>
    </div>

    <div class="textarea-field tech-stack-input" :class="{ invalid: error }">
      <textarea
        :value="techStack"
        maxlength="1000"
        :disabled="loading"
        placeholder="例如：Java、Spring Boot、MySQL、Redis"
        @input="$emit('update:techStack', $event.target.value); $emit('clear-error')"
        @keydown.ctrl.enter="$emit('submit')"
      ></textarea>
      <span>{{ techStack.length }} / 1000</span>
    </div>
    <p v-if="error" class="form-error" role="alert">{{ error }}</p>

    <div class="form-actions">
      <button
        class="primary-button"
        type="button"
        :disabled="loading"
        @click="emit('submit')"
      >
        {{ loading ? '分析中...' : '分析适合岗位' }}
      </button>
      <button
        class="secondary-button"
        type="button"
        :disabled="loading || !props.techStack"
        @click="emit('clear')"
      >
        清空
      </button>
      <small>Ctrl + Enter 可快速提交</small>
    </div>
  </section>
</template>
