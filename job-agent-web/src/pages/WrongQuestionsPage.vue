<script setup>
import { onMounted, ref } from 'vue'
import {
  analyzeWrongQuestions,
  deleteWrongQuestion,
  evaluateWrongQuestion,
  getWrongQuestions,
} from '../api/wrongQuestions'

const wrongQuestions = ref([])
const sort = ref('createdAtDesc')
const loading = ref(false)
const error = ref('')
const deletingIds = ref([])
const itemErrors = ref({})
const expandedAnswerIds = ref([])
const answerForms = ref({})
const evaluatingIds = ref([])
const evaluationResults = ref({})
const evaluationErrors = ref({})
const analysisLoading = ref(false)
const analysisError = ref('')
const analysisResult = ref(null)
let listRequestId = 0
let evaluationRequestIds = {}

const sortOptions = [
  { value: 'createdAtDesc', label: '最近添加' },
  { value: 'lastAnsweredAtAsc', label: '上次作答时间从远到近' },
  { value: 'lastAnsweredAtDesc', label: '上次作答时间从近到远' },
  { value: 'averageScoreAsc', label: '平均分从低到高' },
  { value: 'averageScoreDesc', label: '平均分从高到低' },
]

function formatTime(value, emptyText = '时间未知') {
  if (!value) return emptyText
  const date = new Date(value)
  if (Number.isNaN(date.getTime())) return value
  return new Intl.DateTimeFormat('zh-CN', {
    year: 'numeric', month: '2-digit', day: '2-digit', hour: '2-digit', minute: '2-digit',
  }).format(date)
}

function difficultyClass(difficulty) {
  return {
    基础: 'difficulty-basic',
    中等: 'difficulty-medium',
    困难: 'difficulty-hard',
  }[difficulty] || 'difficulty-default'
}

function averageScore(value) {
  return value == null ? '未作答' : Number(value).toFixed(1)
}

function evaluationLevelClass(level) {
  return {
    优秀: 'evaluation-excellent',
    良好: 'evaluation-good',
    及格: 'evaluation-pass',
    需加强: 'evaluation-needs-work',
  }[level] || 'evaluation-level-default'
}

function keepExistingQuestionState(items) {
  const ids = new Set(items.map((item) => item.id))
  expandedAnswerIds.value = expandedAnswerIds.value.filter((id) => ids.has(id))
  evaluatingIds.value = evaluatingIds.value.filter((id) => ids.has(id))
  deletingIds.value = deletingIds.value.filter((id) => ids.has(id))

  function keepKeys(source) {
    return Object.fromEntries(Object.entries(source).filter(([id]) => ids.has(Number(id))))
  }

  answerForms.value = keepKeys(answerForms.value)
  evaluationResults.value = keepKeys(evaluationResults.value)
  evaluationErrors.value = keepKeys(evaluationErrors.value)
  itemErrors.value = keepKeys(itemErrors.value)
  evaluationRequestIds = keepKeys(evaluationRequestIds)
}

function clearQuestionState(id) {
  expandedAnswerIds.value = expandedAnswerIds.value.filter((item) => item !== id)
  evaluatingIds.value = evaluatingIds.value.filter((item) => item !== id)

  for (const state of [answerForms, evaluationResults, evaluationErrors, itemErrors]) {
    const next = { ...state.value }
    delete next[id]
    state.value = next
  }
  delete evaluationRequestIds[id]
}

async function loadWrongQuestions({ showLoading = true, surfaceError = true } = {}) {
  const requestId = ++listRequestId
  if (showLoading) loading.value = true
  if (surfaceError) error.value = ''
  try {
    const response = await getWrongQuestions(sort.value)
    if (requestId === listRequestId) {
      const items = Array.isArray(response) ? response : []
      wrongQuestions.value = items
      keepExistingQuestionState(items)
      return { success: true, stale: false }
    }
    return { success: false, stale: true }
  } catch (requestError) {
    if (requestId !== listRequestId) return { success: false, stale: true }
    if (surfaceError) {
      error.value = requestError.message || '错题集加载失败，请稍后重试。'
    }
    return { success: false, stale: false }
  } finally {
    if (showLoading && requestId === listRequestId) loading.value = false
  }
}

function changeSort() {
  loadWrongQuestions()
}

async function removeWrongQuestion(id) {
  if (!window.confirm('确定将这道题从错题集中移除吗？')) return
  if (deletingIds.value.includes(id)) return

  deletingIds.value = [...deletingIds.value, id]
  itemErrors.value = { ...itemErrors.value, [id]: '' }
  try {
    await deleteWrongQuestion(id)
    wrongQuestions.value = wrongQuestions.value.filter((item) => item.id !== id)
    clearQuestionState(id)
  } catch (requestError) {
    itemErrors.value = {
      ...itemErrors.value,
      [id]: requestError.message || '移除错题失败，请稍后重试。',
    }
  } finally {
    deletingIds.value = deletingIds.value.filter((item) => item !== id)
  }
}

function openAnswer(id) {
  if (!expandedAnswerIds.value.includes(id)) {
    expandedAnswerIds.value = [...expandedAnswerIds.value, id]
  }
  if (!(id in answerForms.value)) {
    answerForms.value = { ...answerForms.value, [id]: '' }
  }
}

function closeAnswer(id) {
  if (evaluatingIds.value.includes(id)) return
  expandedAnswerIds.value = expandedAnswerIds.value.filter((item) => item !== id)
  const nextErrors = { ...evaluationErrors.value }
  delete nextErrors[id]
  evaluationErrors.value = nextErrors
}

function updateAnswer(id, value) {
  answerForms.value = { ...answerForms.value, [id]: value }
  if (evaluationErrors.value[id]) {
    const nextErrors = { ...evaluationErrors.value }
    delete nextErrors[id]
    evaluationErrors.value = nextErrors
  }
}

async function submitWrongQuestionAnswer(id) {
  const userAnswer = answerForms.value[id] || ''
  if (!userAnswer.trim()) {
    evaluationErrors.value = { ...evaluationErrors.value, [id]: '请输入你的答案' }
    return
  }

  const requestId = (evaluationRequestIds[id] || 0) + 1
  evaluationRequestIds[id] = requestId
  evaluatingIds.value = [...new Set([...evaluatingIds.value, id])]
  evaluationErrors.value = { ...evaluationErrors.value, [id]: '' }
  const nextResults = { ...evaluationResults.value }
  delete nextResults[id]
  evaluationResults.value = nextResults

  try {
    const result = await evaluateWrongQuestion(id, userAnswer)
    if (evaluationRequestIds[id] !== requestId) return
    evaluationResults.value = { ...evaluationResults.value, [id]: result }

    const refresh = await loadWrongQuestions({ showLoading: false, surfaceError: false })
    if (!refresh.success && !refresh.stale && evaluationRequestIds[id] === requestId) {
      evaluationErrors.value = {
        ...evaluationErrors.value,
        [id]: '评分成功，但错题统计刷新失败',
      }
    }
  } catch (requestError) {
    if (evaluationRequestIds[id] === requestId) {
      evaluationErrors.value = {
        ...evaluationErrors.value,
        [id]: requestError.message || '答案评分失败，请稍后重试。',
      }
    }
  } finally {
    if (evaluationRequestIds[id] === requestId) {
      evaluatingIds.value = evaluatingIds.value.filter((item) => item !== id)
    }
  }
}

async function analyzeWrongBook() {
  if (analysisLoading.value) return
  analysisLoading.value = true
  analysisError.value = ''
  try {
    analysisResult.value = await analyzeWrongQuestions()
  } catch (requestError) {
    analysisError.value = requestError.message || '错题分析失败，请稍后重试。'
  } finally {
    analysisLoading.value = false
  }
}

onMounted(loadWrongQuestions)
</script>

<template>
  <section class="wrong-questions-page">
    <div class="wrong-questions-heading">
      <div><h2>错题集</h2><p>整理需要继续巩固的面试题，并查看已有作答统计。</p></div>
    </div>

    <section class="wrong-book-analysis-section">
      <div class="wrong-book-analysis-heading">
        <div>
          <h3>AI分析薄弱知识点</h3>
          <p>根据错题统计识别需要优先复习的知识点，并生成针对性强化练习。</p>
        </div>
        <button class="primary-button" type="button" :disabled="analysisLoading" @click="analyzeWrongBook">
          {{ analysisLoading ? '分析中...' : '开始AI分析' }}
        </button>
      </div>

      <p v-if="analysisError" class="wrong-book-analysis-error" role="alert">{{ analysisError }}</p>

      <div v-if="analysisResult" class="wrong-book-analysis-result">
        <div class="wrong-book-analysis-summary">
          <span>分析总结</span>
          <p>{{ analysisResult.summary || '暂无分析总结' }}</p>
        </div>

        <section class="knowledge-statistics-section">
          <h4>知识点统计</h4>
          <div v-if="analysisResult.statistics?.length" class="knowledge-statistics-grid">
            <article v-for="stat in analysisResult.statistics" :key="stat.knowledgePoint" class="knowledge-stat-card">
              <h5>{{ stat.knowledgePoint || '未标注知识点' }}</h5>
              <dl>
                <div><dt>错题数量</dt><dd>{{ stat.questionCount }}</dd></div>
                <div><dt>累计作答</dt><dd>{{ stat.answerCount }}次</dd></div>
                <div><dt>平均分</dt><dd>{{ averageScore(stat.averageScore) }}</dd></div>
                <div><dt>最近得分</dt><dd>{{ stat.lastScores?.length ? stat.lastScores.join('、') : '暂无得分' }}</dd></div>
              </dl>
            </article>
          </div>
          <p v-else class="wrong-analysis-empty">暂无知识点统计</p>
        </section>

        <section class="weak-knowledge-section">
          <h4>薄弱知识点与复习建议</h4>
          <div v-if="analysisResult.weakKnowledgePoints?.length" class="weak-knowledge-list">
            <article v-for="item in analysisResult.weakKnowledgePoints" :key="item.knowledgePoint">
              <h5>{{ item.knowledgePoint || '未标注知识点' }}</h5>
              <p>{{ item.reason || '暂无薄弱原因说明' }}</p>
              <ul v-if="item.reviewSuggestions?.length">
                <li v-for="suggestion in item.reviewSuggestions" :key="suggestion">{{ suggestion }}</li>
              </ul>
              <p v-else class="wrong-analysis-empty">暂无复习建议</p>
            </article>
          </div>
          <p v-else class="wrong-analysis-empty">暂未识别到薄弱知识点</p>
        </section>

        <section class="reinforcement-section">
          <div class="reinforcement-heading">
            <h4>针对性强化练习</h4>
            <span>{{ analysisResult.reinforcementQuestions?.length || 0 }} 道题</span>
          </div>
          <div v-if="analysisResult.reinforcementQuestions?.length" class="reinforcement-question-list">
            <article v-for="(item, index) in analysisResult.reinforcementQuestions" :key="`${index}-${item.question}`">
              <span class="reinforcement-question-number">{{ index + 1 }}</span>
              <div>
                <div class="wrong-question-meta">
                  <span :class="['difficulty-label', difficultyClass(item.difficulty)]">{{ item.difficulty || '未标注' }}</span>
                  <span>知识点：{{ item.knowledgePoint || '未标注' }}</span>
                </div>
                <h5>{{ item.question }}</h5>
              </div>
            </article>
          </div>
          <p v-else class="wrong-analysis-empty">暂无强化练习题</p>
        </section>
      </div>
    </section>

    <div class="wrong-question-list-toolbar">
      <div><h3>错题列表</h3><span>共 {{ wrongQuestions.length }} 道</span></div>
      <label>
        <span>排序方式</span>
        <select v-model="sort" :disabled="loading" @change="changeSort">
          <option v-for="option in sortOptions" :key="option.value" :value="option.value">
            {{ option.label }}
          </option>
        </select>
      </label>
    </div>

    <div v-if="loading" class="wrong-question-loading" role="status">
      <span class="spinner"></span><span>正在加载错题集...</span>
    </div>

    <div v-else-if="error" class="wrong-question-page-error" role="alert">
      <p>{{ error }}</p>
      <button class="secondary-button" type="button" @click="loadWrongQuestions">重新加载</button>
    </div>

    <div v-else-if="wrongQuestions.length" class="wrong-question-list">
      <article v-for="(item, index) in wrongQuestions" :key="item.id" class="wrong-question-card">
        <header class="wrong-question-card-heading">
          <span class="wrong-question-number">{{ index + 1 }}</span>
          <div>
            <div class="wrong-question-meta">
              <span :class="['difficulty-label', difficultyClass(item.difficulty)]">{{ item.difficulty || '未标注' }}</span>
              <span>知识点：{{ item.knowledgePoint || '未标注' }}</span>
            </div>
            <h3>{{ item.question }}</h3>
          </div>
        </header>

        <div class="wrong-question-answer-action">
          <button
            v-if="!expandedAnswerIds.includes(item.id)"
            class="secondary-button"
            type="button"
            @click="openAnswer(item.id)"
          >
            重新作答
          </button>
        </div>

        <section v-if="expandedAnswerIds.includes(item.id)" class="wrong-question-answer-section">
          <label :for="`wrong-question-answer-${item.id}`">你的答案</label>
          <textarea
            :id="`wrong-question-answer-${item.id}`"
            :value="answerForms[item.id] || ''"
            rows="5"
            maxlength="5000"
            :disabled="evaluatingIds.includes(item.id)"
            placeholder="请在这里输入你的回答"
            @input="updateAnswer(item.id, $event.target.value)"
          ></textarea>
          <div class="wrong-question-answer-buttons">
            <p v-if="evaluationErrors[item.id]" role="alert">{{ evaluationErrors[item.id] }}</p>
            <button class="secondary-button" type="button" :disabled="evaluatingIds.includes(item.id)" @click="closeAnswer(item.id)">取消</button>
            <button class="primary-button" type="button" :disabled="evaluatingIds.includes(item.id)" @click="submitWrongQuestionAnswer(item.id)">
              {{ evaluatingIds.includes(item.id) ? '评分中...' : '提交答案' }}
            </button>
          </div>

          <div v-if="evaluationResults[item.id]" class="wrong-question-evaluation-panel">
            <header>
              <div><span>本次得分</span><strong>{{ evaluationResults[item.id].score }} / 100</strong></div>
              <span :class="['evaluation-level', evaluationLevelClass(evaluationResults[item.id].level)]">
                {{ evaluationResults[item.id].level || '未评级' }}
              </span>
            </header>
            <section>
              <h5>评分点评</h5>
              <p>{{ evaluationResults[item.id].comment || '暂无评分点评' }}</p>
            </section>
            <section>
              <h5>改进建议</h5>
              <ul v-if="evaluationResults[item.id].suggestions?.length">
                <li v-for="suggestion in evaluationResults[item.id].suggestions" :key="suggestion">{{ suggestion }}</li>
              </ul>
              <p v-else>暂无改进建议</p>
            </section>
            <section class="wrong-question-reference-answer">
              <h5>参考答案</h5>
              <p>{{ evaluationResults[item.id].referenceAnswer || '暂无参考答案' }}</p>
            </section>
          </div>
        </section>

        <div class="wrong-question-stats">
          <div><span>最近得分</span><strong>{{ item.lastScore == null ? '未作答' : item.lastScore }}</strong></div>
          <div><span>平均分</span><strong>{{ averageScore(item.averageScore) }}</strong></div>
          <div><span>作答次数</span><strong>已作答{{ item.answerCount ?? 0 }}次</strong></div>
          <div><span>上次作答</span><strong>{{ formatTime(item.lastAnsweredAt, '暂无作答记录') }}</strong></div>
        </div>

        <footer class="wrong-question-card-footer">
          <div>
            <time :datetime="item.createdAt">添加于 {{ formatTime(item.createdAt) }}</time>
            <p v-if="itemErrors[item.id]" class="wrong-question-item-error" role="alert">{{ itemErrors[item.id] }}</p>
          </div>
          <button
            class="remove-wrong-question-button"
            type="button"
            :disabled="deletingIds.includes(item.id)"
            @click="removeWrongQuestion(item.id)"
          >
            {{ deletingIds.includes(item.id) ? '移除中...' : '移除错题' }}
          </button>
        </footer>
      </article>
    </div>

    <div v-else class="wrong-question-empty">
      <div class="empty-list"><span></span><span></span><span></span></div>
      <h3>暂时没有错题</h3>
      <p>低于60分的题目会由后端自动加入，也可以在上方手动添加。</p>
    </div>
  </section>
</template>
