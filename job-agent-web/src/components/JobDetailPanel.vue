<script setup>
import InterviewQuestionCard from './InterviewQuestionCard.vue'

defineProps({
  jobDetail: { type: Object, required: true },
  questionEvaluations: { type: Object, default: () => ({}) },
  questionLoading: { type: Object, default: () => ({}) },
  questionErrors: { type: Object, default: () => ({}) },
  favoriteLoading: { type: Object, default: () => ({}) },
  favoriteSuccess: { type: Object, default: () => ({}) },
  favoriteErrors: { type: Object, default: () => ({}) },
  wrongQuestionLoading: { type: Object, default: () => ({}) },
  wrongQuestionAdded: { type: Object, default: () => ({}) },
  wrongQuestionErrors: { type: Object, default: () => ({}) },
})
const emit = defineEmits(['back-to-recommendations', 'submit-answer', 'favorite-question', 'add-wrong-question'])
</script>

<template>
  <section class="job-detail-panel">
    <header class="job-detail-header">
      <div>
        <span>岗位详情</span>
        <h2>{{ jobDetail.jobName || '未命名岗位' }}</h2>
      </div>
      <button class="secondary-button back-recommendations-button" type="button" @click="emit('back-to-recommendations')">
        返回岗位推荐
      </button>
    </header>

    <div class="job-detail-overview">
      <section class="job-detail-section">
        <h3>岗位技术要求</h3>
        <ol v-if="jobDetail.requirements?.length">
          <li v-for="requirement in jobDetail.requirements" :key="requirement">{{ requirement }}</li>
        </ol>
        <p v-else class="job-detail-empty-text">暂无岗位技术要求</p>
      </section>

      <section class="job-detail-section">
        <h3>准备建议</h3>
        <ol v-if="jobDetail.suggestions?.length">
          <li v-for="suggestion in jobDetail.suggestions" :key="suggestion">{{ suggestion }}</li>
        </ol>
        <p v-else class="job-detail-empty-text">暂无准备建议</p>
      </section>
    </div>

    <section class="interview-practice-section">
      <div class="job-detail-section-heading">
        <div><h3>面试练习题</h3><p>提交自己的答案后，AI 将给出评分、建议和参考答案。</p></div>
        <span>{{ jobDetail.interviewQuestions?.length || 0 }} 道题</span>
      </div>

      <div v-if="jobDetail.interviewQuestions?.length" class="job-detail-question-list">
        <InterviewQuestionCard
          v-for="(item, index) in jobDetail.interviewQuestions"
          :key="`${index}-${item.question}`"
          :question-index="index"
          :question="item"
          :loading="Boolean(questionLoading[index])"
          :error="questionErrors[index] || ''"
          :evaluation="questionEvaluations[index] || null"
          :favorite-loading="Boolean(favoriteLoading[index])"
          :favorite-success="Boolean(favoriteSuccess[index])"
          :favorite-error="favoriteErrors[index] || ''"
          :wrong-question-loading="Boolean(wrongQuestionLoading[index])"
          :wrong-question-added="Boolean(wrongQuestionAdded[index])"
          :wrong-question-error="wrongQuestionErrors[index] || ''"
          @submit-answer="emit('submit-answer', $event)"
          @favorite-question="emit('favorite-question', $event)"
          @add-wrong-question="emit('add-wrong-question', $event)"
        />
      </div>
      <p v-else class="job-detail-empty-text interview-empty">暂未生成面试练习题</p>
    </section>
  </section>
</template>
