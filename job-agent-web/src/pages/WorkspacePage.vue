<script setup>
import { onBeforeUnmount, ref } from 'vue'
import { useRouter } from 'vue-router'
import AppLayout from '../layout/AppLayout.vue'
import AnalyzePage from './AnalyzePage.vue'
import HistoryPage from './HistoryPage.vue'
import FavoritesPage from './FavoritesPage.vue'
import WrongQuestionsPage from './WrongQuestionsPage.vue'
import QuestionBankPage from './QuestionBankPage.vue'
import { analyzeJob, createPreparation, createQuestions, evaluateAnswer, getJobDetail, recommendJobs, runAgent } from '../api/jobAgent'
import { createFavorite } from '../api/favorites'
import { createWrongQuestion } from '../api/wrongQuestions'
import { signOut, useAuth } from '../stores/auth'

const router = useRouter()
const { state: authState } = useAuth()
const page = ref('analyze')
const techStack = ref('')
const recommendations = ref([])
const recommendationLoading = ref(false)
const recommendationError = ref('')
const selectedJob = ref(null)
const jobDetail = ref(null)
const jobDetailLoading = ref(false)
const jobDetailError = ref('')
const questionEvaluations = ref({})
const questionLoading = ref({})
const questionErrors = ref({})
const favoriteLoading = ref({})
const favoriteSuccess = ref({})
const favoriteErrors = ref({})
const wrongQuestionLoading = ref({})
const wrongQuestionAdded = ref({})
const wrongQuestionErrors = ref({})
const jobText = ref('')
const agentGoal = ref('帮我完成全部求职分析')
const fullAnalysis = ref(true)
const selectedTypes = ref([])
const result = ref({ job: null, question: null, prepare: null })
const loading = ref(false)
const error = ref('')
const notice = ref('')
let noticeTimer
let jobDetailRequestId = 0
let questionEvaluationGeneration = 0
let questionRequestIds = {}
let favoriteGeneration = 0
let favoriteRequestIds = {}
let wrongQuestionGeneration = 0
let wrongQuestionRequestIds = {}

function showNotice(message) {
  notice.value = message
  clearTimeout(noticeTimer)
  noticeTimer = setTimeout(() => { notice.value = '' }, 2200)
}

function clearQuestionEvaluationState() {
  questionEvaluationGeneration += 1
  questionRequestIds = {}
  questionEvaluations.value = {}
  questionLoading.value = {}
  questionErrors.value = {}
}

function clearFavoriteState() {
  favoriteGeneration += 1
  favoriteRequestIds = {}
  favoriteLoading.value = {}
  favoriteSuccess.value = {}
  favoriteErrors.value = {}
}

function clearWrongQuestionState() {
  wrongQuestionGeneration += 1
  wrongQuestionRequestIds = {}
  wrongQuestionLoading.value = {}
  wrongQuestionAdded.value = {}
  wrongQuestionErrors.value = {}
}

async function submitRecommendation() {
  const value = techStack.value.trim()
  clearQuestionEvaluationState()
  clearFavoriteState()
  clearWrongQuestionState()
  jobDetailRequestId += 1
  recommendations.value = []
  recommendationError.value = ''
  selectedJob.value = null
  jobDetail.value = null
  jobDetailLoading.value = false
  jobDetailError.value = ''

  if (!value) {
    recommendationError.value = '请输入你掌握的技术栈。'
    return
  }

  recommendationLoading.value = true
  try {
    const response = await recommendJobs(value)
    recommendations.value = Array.isArray(response?.recommendations)
      ? response.recommendations
      : []
  } catch (requestError) {
    recommendationError.value = requestError.message || '岗位推荐失败，请稍后重试。'
  } finally {
    recommendationLoading.value = false
  }
}

function resetRecommendation() {
  clearQuestionEvaluationState()
  clearFavoriteState()
  clearWrongQuestionState()
  jobDetailRequestId += 1
  techStack.value = ''
  recommendations.value = []
  recommendationError.value = ''
  selectedJob.value = null
  jobDetail.value = null
  jobDetailLoading.value = false
  jobDetailError.value = ''
}

function selectJob(job) {
  clearQuestionEvaluationState()
  clearFavoriteState()
  clearWrongQuestionState()
  selectedJob.value = job
  loadSelectedJobDetail(job)
}

async function loadSelectedJobDetail(job = selectedJob.value) {
  clearFavoriteState()
  clearWrongQuestionState()
  if (!job?.jobName) {
    jobDetailError.value = '当前岗位缺少名称，无法加载详情。'
    return
  }

  const requestId = ++jobDetailRequestId
  jobDetail.value = null
  jobDetailError.value = ''
  jobDetailLoading.value = true
  try {
    const detail = await getJobDetail(job.jobName, techStack.value.trim())
    if (requestId === jobDetailRequestId) jobDetail.value = detail
  } catch (requestError) {
    if (requestId === jobDetailRequestId) {
      jobDetailError.value = requestError.message || '岗位详情加载失败，请稍后重试。'
    }
  } finally {
    if (requestId === jobDetailRequestId) jobDetailLoading.value = false
  }
}

function backToRecommendations() {
  clearQuestionEvaluationState()
  clearFavoriteState()
  clearWrongQuestionState()
  jobDetailRequestId += 1
  selectedJob.value = null
  jobDetail.value = null
  jobDetailLoading.value = false
  jobDetailError.value = ''
}

async function favoriteQuestion({ questionIndex, question, difficulty, knowledgePoint }) {
  if (favoriteLoading.value[questionIndex] || favoriteSuccess.value[questionIndex]) return

  const generation = favoriteGeneration
  const requestId = (favoriteRequestIds[questionIndex] || 0) + 1
  favoriteRequestIds[questionIndex] = requestId
  favoriteErrors.value = { ...favoriteErrors.value, [questionIndex]: '' }
  favoriteLoading.value = { ...favoriteLoading.value, [questionIndex]: true }

  try {
    await createFavorite({
      question,
      difficulty,
      knowledgePoint,
      jobName: selectedJob.value?.jobName,
    })
    if (generation === favoriteGeneration && favoriteRequestIds[questionIndex] === requestId) {
      favoriteSuccess.value = { ...favoriteSuccess.value, [questionIndex]: true }
    }
  } catch (requestError) {
    if (generation !== favoriteGeneration || favoriteRequestIds[questionIndex] !== requestId) return
    if (requestError.status === 409) {
      favoriteSuccess.value = { ...favoriteSuccess.value, [questionIndex]: true }
    } else {
      favoriteErrors.value = {
        ...favoriteErrors.value,
        [questionIndex]: requestError.message || '收藏失败，请稍后重试。',
      }
    }
  } finally {
    if (generation === favoriteGeneration && favoriteRequestIds[questionIndex] === requestId) {
      favoriteLoading.value = { ...favoriteLoading.value, [questionIndex]: false }
    }
  }
}

async function addWrongQuestion({ questionIndex, question, difficulty, knowledgePoint }) {
  if (wrongQuestionLoading.value[questionIndex] || wrongQuestionAdded.value[questionIndex]) return

  const generation = wrongQuestionGeneration
  const requestId = (wrongQuestionRequestIds[questionIndex] || 0) + 1
  wrongQuestionRequestIds[questionIndex] = requestId
  wrongQuestionErrors.value = { ...wrongQuestionErrors.value, [questionIndex]: '' }
  wrongQuestionLoading.value = { ...wrongQuestionLoading.value, [questionIndex]: true }

  try {
    await createWrongQuestion({ question, difficulty, knowledgePoint })
    if (generation === wrongQuestionGeneration && wrongQuestionRequestIds[questionIndex] === requestId) {
      wrongQuestionAdded.value = { ...wrongQuestionAdded.value, [questionIndex]: true }
    }
  } catch (requestError) {
    if (generation !== wrongQuestionGeneration || wrongQuestionRequestIds[questionIndex] !== requestId) return
    if (requestError.status === 409) {
      wrongQuestionAdded.value = { ...wrongQuestionAdded.value, [questionIndex]: true }
    } else if (!wrongQuestionAdded.value[questionIndex]) {
      wrongQuestionErrors.value = {
        ...wrongQuestionErrors.value,
        [questionIndex]: requestError.message || '加入错题集失败，请稍后重试。',
      }
    }
  } finally {
    if (generation === wrongQuestionGeneration && wrongQuestionRequestIds[questionIndex] === requestId) {
      wrongQuestionLoading.value = { ...wrongQuestionLoading.value, [questionIndex]: false }
    }
  }
}

async function submitAnswer({ questionIndex, question, difficulty, knowledgePoint, userAnswer }) {
  const generation = questionEvaluationGeneration
  const requestId = (questionRequestIds[questionIndex] || 0) + 1
  questionRequestIds[questionIndex] = requestId

  const nextEvaluations = { ...questionEvaluations.value }
  delete nextEvaluations[questionIndex]
  questionEvaluations.value = nextEvaluations
  questionErrors.value = { ...questionErrors.value, [questionIndex]: '' }
  questionLoading.value = { ...questionLoading.value, [questionIndex]: true }

  try {
    const evaluation = await evaluateAnswer(question, difficulty, knowledgePoint, userAnswer)
    if (generation === questionEvaluationGeneration && questionRequestIds[questionIndex] === requestId) {
      questionEvaluations.value = { ...questionEvaluations.value, [questionIndex]: evaluation }
      if (evaluation?.shouldAddToWrongBook) {
        wrongQuestionAdded.value = { ...wrongQuestionAdded.value, [questionIndex]: true }
        wrongQuestionErrors.value = { ...wrongQuestionErrors.value, [questionIndex]: '' }
      }
    }
  } catch (requestError) {
    if (generation === questionEvaluationGeneration && questionRequestIds[questionIndex] === requestId) {
      questionErrors.value = {
        ...questionErrors.value,
        [questionIndex]: requestError.message || '答案评分失败，请稍后重试。',
      }
    }
  } finally {
    if (generation === questionEvaluationGeneration && questionRequestIds[questionIndex] === requestId) {
      questionLoading.value = { ...questionLoading.value, [questionIndex]: false }
    }
  }
}

async function submit() {
  const description = jobText.value.trim()
  if (!description) {
    error.value = '请输入岗位描述。'
    return
  }
  if (!fullAnalysis.value && !selectedTypes.value.length) {
    error.value = '请至少选择一项分析内容。'
    return
  }

  loading.value = true
  error.value = ''
  try {
    let next
    if (fullAnalysis.value) {
      next = await runAgent(description, agentGoal.value.trim() || undefined)
    } else {
      const job = await analyzeJob(description)
      const tasks = []
      const keys = []
      if (selectedTypes.value.includes('question')) {
        keys.push('question')
        tasks.push(createQuestions(job))
      }
      if (selectedTypes.value.includes('prepare')) {
        keys.push('prepare')
        tasks.push(createPreparation(job))
      }
      const responses = await Promise.all(tasks)
      next = {
        job: selectedTypes.value.includes('job') ? job : null,
        question: null,
        prepare: null,
      }
      keys.forEach((key, index) => { next[key] = responses[index] })
    }

    result.value = next
    showNotice('分析完成')
  } catch (requestError) {
    error.value = requestError.message
  } finally {
    loading.value = false
  }
}

function resetInput() {
  jobText.value = ''
  error.value = ''
}

function clearResult() {
  result.value = { job: null, question: null, prepare: null }
  showNotice('已清空')
}

function navigatePage(nextPage) {
  page.value = nextPage
}

function logout() {
  signOut()
  router.replace({ name: 'login' })
}

onBeforeUnmount(() => clearTimeout(noticeTimer))
</script>

<template>
  <AppLayout :page="page" :user="authState.user" @navigate="navigatePage" @logout="logout">
    <AnalyzePage
      v-if="page === 'analyze'"
      v-model:tech-stack="techStack"
      :recommendations="recommendations"
      :recommendation-loading="recommendationLoading"
      :recommendation-error="recommendationError"
      :selected-job="selectedJob"
      :job-detail="jobDetail"
      :job-detail-loading="jobDetailLoading"
      :job-detail-error="jobDetailError"
      :question-evaluations="questionEvaluations"
      :question-loading="questionLoading"
      :question-errors="questionErrors"
      :favorite-loading="favoriteLoading"
      :favorite-success="favoriteSuccess"
      :favorite-errors="favoriteErrors"
      :wrong-question-loading="wrongQuestionLoading"
      :wrong-question-added="wrongQuestionAdded"
      :wrong-question-errors="wrongQuestionErrors"
      :result="result"
      @submit-recommendation="submitRecommendation"
      @clear-recommendation="resetRecommendation"
      @clear-recommendation-error="recommendationError = ''"
      @select-job="selectJob"
      @retry-job-detail="loadSelectedJobDetail"
      @back-to-recommendations="backToRecommendations"
      @submit-answer="submitAnswer"
      @favorite-question="favoriteQuestion"
      @add-wrong-question="addWrongQuestion"
      @clear-result="clearResult"
      @reanalyze="submit"
      @notice="showNotice"
    />
    <HistoryPage v-else-if="page === 'history'" />
    <FavoritesPage v-else-if="page === 'favorites'" />
    <WrongQuestionsPage v-else-if="page === 'wrongQuestions'" />
    <QuestionBankPage v-else-if="page === 'questionBank'" />
    <Transition name="notice"><div v-if="notice" class="notice" role="status">{{ notice }}</div></Transition>
  </AppLayout>
</template>
