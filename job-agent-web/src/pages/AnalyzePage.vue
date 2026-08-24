<script setup>
import { computed, ref, watch } from 'vue'
import AnalysisForm from '../components/AnalysisForm.vue'
import RecommendationList from '../components/RecommendationList.vue'
import JobDetailPanel from '../components/JobDetailPanel.vue'
import AgentFollowUp from '../components/AgentFollowUp.vue'
import ResultPanel from '../components/ResultPanel.vue'
import { copyText, resultToText } from '../utils/copy'

const props = defineProps({
  techStack: { type: String, default: '' },
  recommendations: { type: Array, default: () => [] },
  recommendationLoading: Boolean,
  recommendationError: String,
  selectedJob: { type: Object, default: null },
  jobDetail: { type: Object, default: null },
  jobDetailLoading: Boolean,
  jobDetailError: String,
  questionEvaluations: { type: Object, default: () => ({}) },
  questionLoading: { type: Object, default: () => ({}) },
  questionErrors: { type: Object, default: () => ({}) },
  favoriteLoading: { type: Object, default: () => ({}) },
  favoriteSuccess: { type: Object, default: () => ({}) },
  favoriteErrors: { type: Object, default: () => ({}) },
  wrongQuestionLoading: { type: Object, default: () => ({}) },
  wrongQuestionAdded: { type: Object, default: () => ({}) },
  wrongQuestionErrors: { type: Object, default: () => ({}) },
  result: { type: Object, required: true },
})
const emit = defineEmits([
  'update:techStack',
  'submit-recommendation',
  'clear-recommendation',
  'clear-recommendation-error',
  'select-job',
  'retry-job-detail',
  'back-to-recommendations',
  'submit-answer',
  'favorite-question',
  'add-wrong-question',
  'clear-result',
  'reanalyze',
  'notice',
])
const activeTab = ref('job')
const hasResult = computed(() => Boolean(props.result.job || props.result.question || props.result.prepare))

watch(() => props.result, (value) => {
  activeTab.value = value.job ? 'job' : value.question ? 'question' : value.prepare ? 'prepare' : 'job'
}, { deep: true })

async function copyResult() {
  try {
    await copyText(resultToText(props.result))
    emit('notice', '已复制')
  } catch {
    emit('notice', '复制失败')
  }
}
</script>

<template>
  <div class="analyze-page">
    <template v-if="!selectedJob">
      <section class="input-grid">
        <AnalysisForm
          :tech-stack="techStack"
          :loading="recommendationLoading"
          :error="recommendationError"
          @update:tech-stack="$emit('update:techStack', $event)"
          @submit="$emit('submit-recommendation')"
          @clear="$emit('clear-recommendation')"
          @clear-error="$emit('clear-recommendation-error')"
        />

        <aside class="return-card">
          <h2>推荐依据</h2>
          <p>系统会根据你已经掌握的技术，判断更适合优先了解的岗位方向。</p>
          <dl>
            <div><dt>岗位方向</dt><dd>推荐3～5个与当前技术栈相关的真实岗位</dd></div>
            <div><dt>匹配程度</dt><dd>从技能覆盖情况出发，区分不同匹配等级</dd></div>
            <div><dt>能力差距</dt><dd>列出已掌握技能和建议继续补充的技术</dd></div>
          </dl>
          <p class="return-note">选择岗位后可以继续查看技术要求、准备建议和面试练习题。</p>
        </aside>
      </section>

      <div v-if="recommendationLoading" class="loading-bar" role="status">
        <span class="spinner"></span>
        <div><strong>正在分析适合岗位</strong><small>AI 正在根据你的技术栈整理推荐结果</small></div>
      </div>

      <section class="recommendations-area">
        <div class="results-header">
          <div><h2>岗位推荐</h2><p>查看岗位匹配程度、已掌握技能和建议补充内容</p></div>
        </div>
        <RecommendationList
          v-if="!recommendationLoading"
          :recommendations="recommendations"
          @select-job="$emit('select-job', $event)"
        />
      </section>
    </template>

    <section v-else class="job-detail-stage">
      <div v-if="jobDetailLoading" class="job-detail-loading" role="status">
        <span class="spinner"></span>
        <div><strong>正在生成岗位详情和面试题...</strong><small>{{ selectedJob.jobName }}</small></div>
      </div>

      <div v-else-if="jobDetailError" class="job-detail-error-state" role="alert">
        <h2>岗位详情加载失败</h2>
        <p>{{ jobDetailError }}</p>
        <div>
          <button class="primary-button" type="button" @click="$emit('retry-job-detail')">重新加载</button>
          <button class="secondary-button" type="button" @click="$emit('back-to-recommendations')">返回岗位推荐</button>
        </div>
      </div>

      <JobDetailPanel
        v-else-if="jobDetail"
        :job-detail="jobDetail"
        :question-evaluations="questionEvaluations"
        :question-loading="questionLoading"
        :question-errors="questionErrors"
        :favorite-loading="favoriteLoading"
        :favorite-success="favoriteSuccess"
        :favorite-errors="favoriteErrors"
        :wrong-question-loading="wrongQuestionLoading"
        :wrong-question-added="wrongQuestionAdded"
        :wrong-question-errors="wrongQuestionErrors"
        @back-to-recommendations="$emit('back-to-recommendations')"
        @submit-answer="$emit('submit-answer', $event)"
        @favorite-question="$emit('favorite-question', $event)"
        @add-wrong-question="$emit('add-wrong-question', $event)"
      />
    </section>

    <section v-if="hasResult" class="results-area legacy-results">
      <div class="results-header">
        <div><h2>分析结果</h2><p>查看本次岗位分析内容</p></div>
        <div class="result-buttons">
          <button type="button" @click="copyResult">复制结果</button>
          <button type="button" @click="$emit('reanalyze')">重新分析</button>
          <button class="danger" type="button" @click="$emit('clear-result')">清空结果</button>
        </div>
      </div>

      <div v-if="result.steps?.length" class="agent-steps">
        <strong>本次执行</strong>
        <span v-for="(step, index) in result.steps" :key="step">{{ index + 1 }}. {{ step }}</span>
      </div>
      <ResultPanel v-model:active-tab="activeTab" :result="result" />
      <AgentFollowUp v-if="result.conversationId" :conversation-id="result.conversationId" />
    </section>
  </div>
</template>
