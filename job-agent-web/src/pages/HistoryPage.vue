<script setup>
import { onMounted, ref } from 'vue'
import { deleteHistory, getHistory, getHistoryDetail } from '../api/history'

const items = ref([])
const loading = ref(false)
const error = ref('')
const expandedIds = ref([])
const details = ref({})
const detailLoading = ref({})
const detailErrors = ref({})
const deleting = ref({})
const deleteErrors = ref({})

let listRequestId = 0
let detailRequestIds = {}

function pickExistingValues(source, validIds) {
  return Object.fromEntries(
    Object.entries(source).filter(([id]) => validIds.has(Number(id))),
  )
}

function retainCurrentRecordState(nextItems) {
  const validIds = new Set(nextItems.map((item) => item.id))
  Object.keys(detailRequestIds).forEach((id) => {
    if (!validIds.has(Number(id))) {
      detailRequestIds[id] = (detailRequestIds[id] || 0) + 1
    }
  })
  expandedIds.value = expandedIds.value.filter((id) => validIds.has(id))
  details.value = pickExistingValues(details.value, validIds)
  detailLoading.value = pickExistingValues(detailLoading.value, validIds)
  detailErrors.value = pickExistingValues(detailErrors.value, validIds)
  deleting.value = pickExistingValues(deleting.value, validIds)
  deleteErrors.value = pickExistingValues(deleteErrors.value, validIds)
}

async function loadHistory() {
  const requestId = ++listRequestId
  loading.value = true
  error.value = ''
  try {
    const response = await getHistory()
    if (requestId !== listRequestId) return
    const nextItems = Array.isArray(response) ? response : []
    items.value = nextItems
    retainCurrentRecordState(nextItems)
  } catch (requestError) {
    if (requestId === listRequestId) {
      error.value = requestError.message || '加载作答历史失败，请稍后重试。'
    }
  } finally {
    if (requestId === listRequestId) loading.value = false
  }
}

async function loadDetail(id) {
  if (detailLoading.value[id]) return
  const requestId = (detailRequestIds[id] || 0) + 1
  detailRequestIds[id] = requestId
  detailLoading.value = { ...detailLoading.value, [id]: true }
  detailErrors.value = { ...detailErrors.value, [id]: '' }
  try {
    const detail = await getHistoryDetail(id)
    if (detailRequestIds[id] === requestId && items.value.some((item) => item.id === id)) {
      details.value = { ...details.value, [id]: detail }
    }
  } catch (requestError) {
    if (detailRequestIds[id] === requestId && items.value.some((item) => item.id === id)) {
      detailErrors.value = {
        ...detailErrors.value,
        [id]: requestError.message || '加载作答详情失败，请稍后重试。',
      }
    }
  } finally {
    if (detailRequestIds[id] === requestId) {
      detailLoading.value = { ...detailLoading.value, [id]: false }
    }
  }
}

function toggleDetail(id) {
  if (expandedIds.value.includes(id)) {
    expandedIds.value = expandedIds.value.filter((itemId) => itemId !== id)
    return
  }
  expandedIds.value = [...expandedIds.value, id]
  if (!details.value[id]) loadDetail(id)
}

function clearRecordState(id) {
  detailRequestIds[id] = (detailRequestIds[id] || 0) + 1
  expandedIds.value = expandedIds.value.filter((itemId) => itemId !== id)
  for (const state of [details, detailLoading, detailErrors, deleting, deleteErrors]) {
    const next = { ...state.value }
    delete next[id]
    state.value = next
  }
}

async function removeHistory(id) {
  if (!window.confirm('确定删除这条作答记录吗？')) return

  deleting.value = { ...deleting.value, [id]: true }
  deleteErrors.value = { ...deleteErrors.value, [id]: '' }
  try {
    await deleteHistory(id)
    items.value = items.value.filter((item) => item.id !== id)
    clearRecordState(id)
  } catch (requestError) {
    deleteErrors.value = {
      ...deleteErrors.value,
      [id]: requestError.message || '删除作答记录失败，请稍后重试。',
    }
  } finally {
    if (items.value.some((item) => item.id === id)) {
      deleting.value = { ...deleting.value, [id]: false }
    }
  }
}

function formatTime(value) {
  if (!value) return '时间未知'
  const date = new Date(value)
  if (Number.isNaN(date.getTime())) return value
  return new Intl.DateTimeFormat('zh-CN', {
    year: 'numeric',
    month: '2-digit',
    day: '2-digit',
    hour: '2-digit',
    minute: '2-digit',
  }).format(date)
}

function levelClass(level) {
  return {
    优秀: 'evaluation-excellent',
    良好: 'evaluation-good',
    及格: 'evaluation-pass',
    需加强: 'evaluation-needs-work',
  }[level] || 'evaluation-level-default'
}

onMounted(loadHistory)
</script>

<template>
  <section class="history-page answer-history-page">
    <div class="history-toolbar">
      <div><h2>作答历史</h2><p>仅保留最近10次成功评分的作答记录。</p></div>
      <button v-if="error" class="secondary-button" type="button" :disabled="loading" @click="loadHistory">重新加载</button>
    </div>

    <div v-if="loading" class="history-loading" role="status"><span class="spinner"></span><span>正在加载作答历史...</span></div>
    <p v-else-if="error" class="history-error" role="alert">{{ error }}</p>

    <div v-else-if="items.length" class="answer-history-list">
      <article v-for="(item, index) in items" :key="item.id" class="answer-history-card">
        <header class="answer-history-card-heading">
          <span class="answer-history-number">{{ index + 1 }}</span>
          <div class="answer-history-question">
            <div class="answer-history-meta">
              <span :class="['difficulty-label', {
                'difficulty-basic': item.difficulty === '基础',
                'difficulty-medium': item.difficulty === '中等',
                'difficulty-hard': item.difficulty === '困难',
                'difficulty-default': !['基础', '中等', '困难'].includes(item.difficulty),
              }]">{{ item.difficulty || '未标注' }}</span>
              <span>知识点：{{ item.knowledgePoint || '未分类' }}</span>
              <span v-if="item.jobName?.trim()">岗位：{{ item.jobName }}</span>
            </div>
            <h3>{{ item.question }}</h3>
          </div>
          <div class="answer-history-score">
            <strong>{{ item.score ?? '--' }}<small>/100</small></strong>
            <span :class="['evaluation-level', levelClass(item.level)]">{{ item.level || '未评级' }}</span>
          </div>
        </header>

        <footer class="answer-history-card-footer">
          <div>
            <time :datetime="item.answeredAt">作答于 {{ formatTime(item.answeredAt) }}</time>
            <p v-if="deleteErrors[item.id]" class="answer-history-item-error">{{ deleteErrors[item.id] }}</p>
          </div>
          <div class="answer-history-actions">
            <button class="secondary-button" type="button" :disabled="deleting[item.id]" @click="toggleDetail(item.id)">
              {{ expandedIds.includes(item.id) ? '收起详情' : '查看详情' }}
            </button>
            <button class="answer-history-delete" type="button" :disabled="deleting[item.id]" @click="removeHistory(item.id)">
              {{ deleting[item.id] ? '删除中...' : '删除记录' }}
            </button>
          </div>
        </footer>

        <section v-if="expandedIds.includes(item.id)" class="answer-history-detail">
          <div v-if="detailLoading[item.id]" class="answer-history-detail-loading"><span class="spinner"></span>正在加载作答详情...</div>
          <div v-else-if="detailErrors[item.id]" class="answer-history-detail-error">
            <p>{{ detailErrors[item.id] }}</p><button type="button" @click="loadDetail(item.id)">重新加载</button>
          </div>
          <template v-else-if="details[item.id]">
            <div class="answer-history-detail-overview">
              <div><span>题目</span><p>{{ details[item.id].question }}</p></div>
              <dl>
                <div><dt>难度</dt><dd>{{ details[item.id].difficulty || '未标注' }}</dd></div>
                <div><dt>知识点</dt><dd>{{ details[item.id].knowledgePoint || '未分类' }}</dd></div>
                <div v-if="details[item.id].jobName?.trim()"><dt>岗位</dt><dd>{{ details[item.id].jobName }}</dd></div>
                <div><dt>作答时间</dt><dd>{{ formatTime(details[item.id].answeredAt) }}</dd></div>
              </dl>
            </div>
            <div class="answer-history-detail-grid">
              <section class="answer-history-detail-block user-answer"><h4>你的答案</h4><p>{{ details[item.id].userAnswer || '未记录答案内容' }}</p></section>
              <section class="answer-history-detail-block"><h4>AI点评</h4><p>{{ details[item.id].comment || '暂无点评' }}</p></section>
              <section class="answer-history-detail-block"><h4>改进建议</h4><ul v-if="details[item.id].suggestions?.length"><li v-for="suggestion in details[item.id].suggestions" :key="suggestion">{{ suggestion }}</li></ul><p v-else>暂无改进建议</p></section>
              <section class="answer-history-detail-block reference-answer"><h4>参考答案</h4><p>{{ details[item.id].referenceAnswer || '暂无参考答案' }}</p></section>
            </div>
          </template>
        </section>
      </article>
    </div>

    <div v-else class="history-empty"><div class="empty-list"><span></span><span></span><span></span></div><h3>暂无作答记录</h3><p>成功提交面试题答案并完成AI评分后，记录会自动出现在这里。</p></div>
  </section>
</template>
