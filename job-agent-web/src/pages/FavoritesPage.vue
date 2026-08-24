<script setup>
import { onMounted, ref } from 'vue'
import { deleteFavorite, getFavorites } from '../api/favorites'

const favorites = ref([])
const loading = ref(false)
const error = ref('')
const deletingIds = ref([])

function formatTime(value) {
  if (!value) return '时间未知'
  const date = new Date(value)
  if (Number.isNaN(date.getTime())) return value
  return new Intl.DateTimeFormat('zh-CN', {
    year: 'numeric', month: '2-digit', day: '2-digit', hour: '2-digit', minute: '2-digit',
  }).format(date)
}

async function loadFavorites() {
  loading.value = true
  error.value = ''
  try {
    const response = await getFavorites()
    favorites.value = Array.isArray(response) ? response : []
  } catch (requestError) {
    error.value = requestError.message || '收藏题目加载失败，请稍后重试。'
  } finally {
    loading.value = false
  }
}

async function removeFavorite(id) {
  if (!window.confirm('确定取消收藏这道题吗？')) return

  deletingIds.value = [...deletingIds.value, id]
  error.value = ''
  try {
    await deleteFavorite(id)
    favorites.value = favorites.value.filter((item) => item.id !== id)
  } catch (requestError) {
    error.value = requestError.message || '取消收藏失败，请稍后重试。'
  } finally {
    deletingIds.value = deletingIds.value.filter((item) => item !== id)
  }
}

onMounted(loadFavorites)
</script>

<template>
  <section class="favorites-page">
    <div class="favorites-toolbar">
      <div><h2>题目收藏</h2><p>集中查看当前账号收藏的面试练习题。</p></div>
      <button v-if="error" class="secondary-button" type="button" :disabled="loading" @click="loadFavorites">重新加载</button>
    </div>

    <div v-if="loading" class="favorites-loading" role="status">
      <span class="spinner"></span><span>正在加载收藏题目...</span>
    </div>

    <div v-else-if="error" class="favorites-error" role="alert">
      <p>{{ error }}</p>
    </div>

    <div v-else-if="favorites.length" class="favorites-list">
      <article v-for="(item, index) in favorites" :key="item.id" class="favorite-card">
        <div class="favorite-card-heading">
          <span class="favorite-card-number">{{ index + 1 }}</span>
          <div>
            <div class="favorite-card-meta">
              <span :class="['difficulty-label', {
                'difficulty-basic': item.difficulty === '基础',
                'difficulty-medium': item.difficulty === '中等',
                'difficulty-hard': item.difficulty === '困难',
                'difficulty-default': !['基础', '中等', '困难'].includes(item.difficulty),
              }]">{{ item.difficulty || '未标注' }}</span>
              <span>知识点：{{ item.knowledgePoint || '未标注' }}</span>
              <span>岗位：{{ item.jobName || '未标注' }}</span>
            </div>
            <h3>{{ item.question }}</h3>
          </div>
        </div>
        <footer>
          <time :datetime="item.createdAt">收藏于 {{ formatTime(item.createdAt) }}</time>
          <button
            class="remove-favorite-button"
            type="button"
            :disabled="deletingIds.includes(item.id)"
            @click="removeFavorite(item.id)"
          >
            {{ deletingIds.includes(item.id) ? '移除中...' : '取消收藏' }}
          </button>
        </footer>
      </article>
    </div>

    <div v-else class="favorites-empty">
      <div class="empty-list"><span></span><span></span><span></span></div>
      <h3>暂时没有收藏题目</h3>
      <p>在岗位详情的面试练习题中，可以收藏希望以后复习的题目。</p>
    </div>
  </section>
</template>
