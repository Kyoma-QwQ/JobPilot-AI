<script setup>
import { ref } from 'vue'

defineProps({
  page: { type: String, required: true },
  user: { type: Object, default: null },
})
const emit = defineEmits(['navigate', 'logout'])
const sidebarOpen = ref(false)

const pageContent = {
  analyze: { title: '岗位分析', description: '输入岗位描述，查看岗位要求和面试准备内容' },
  history: { title: '作答历史', description: '查看最近10次成功评分的题目作答记录' },
  favorites: { title: '题目收藏', description: '查看和管理收藏的面试练习题' },
  wrongQuestions: { title: '错题集', description: '查看、整理并管理需要继续巩固的题目' },
  questionBank: { title: '个人题库', description: '使用自定义目录整理自己的文字题目' },
}

function navigate(page) {
  emit('navigate', page)
  sidebarOpen.value = false
}
</script>

<template>
  <div class="app-layout">
    <aside class="sidebar" :class="{ open: sidebarOpen }">
      <div class="brand"><span class="brand-mark">J</span><div><strong>JobPilot</strong><small>求职分析工具</small></div></div>
      <nav class="sidebar-nav">
        <button :class="{ active: page === 'analyze' }" type="button" @click="navigate('analyze')">
          <svg viewBox="0 0 24 24"><path d="M4 5.5A1.5 1.5 0 0 1 5.5 4h13A1.5 1.5 0 0 1 20 5.5v13a1.5 1.5 0 0 1-1.5 1.5h-13A1.5 1.5 0 0 1 4 18.5v-13ZM7 8h10M7 12h10M7 16h6" /></svg>
          岗位分析
        </button>
        <button :class="{ active: page === 'history' }" type="button" @click="navigate('history')">
          <svg viewBox="0 0 24 24"><path d="M4 12a8 8 0 1 0 2.3-5.7L4 8.6M4 4v4.6h4.6M12 7.5V12l3 2" /></svg>
          作答历史
        </button>
        <button :class="{ active: page === 'favorites' }" type="button" @click="navigate('favorites')">
          <svg viewBox="0 0 24 24"><path d="m12 3 2.7 5.5 6.1.9-4.4 4.3 1 6.1-5.4-2.9-5.4 2.9 1-6.1-4.4-4.3 6.1-.9L12 3Z" /></svg>
          题目收藏
        </button>
        <button :class="{ active: page === 'wrongQuestions' }" type="button" @click="navigate('wrongQuestions')">
          <svg viewBox="0 0 24 24"><path d="M6 3h12a2 2 0 0 1 2 2v14a2 2 0 0 1-2 2H6a2 2 0 0 1-2-2V5a2 2 0 0 1 2-2Zm3 5h6M9 12h6M9 16h3" /></svg>
          错题集
        </button>
        <button :class="{ active: page === 'questionBank' }" type="button" @click="navigate('questionBank')">
          <svg viewBox="0 0 24 24"><path d="M4 5.5A1.5 1.5 0 0 1 5.5 4H10l2 2h6.5A1.5 1.5 0 0 1 20 7.5v11a1.5 1.5 0 0 1-1.5 1.5h-13A1.5 1.5 0 0 1 4 18.5v-13ZM8 11h8M8 15h6" /></svg>
          个人题库
        </button>
      </nav>
    </aside>

    <div v-if="sidebarOpen" class="sidebar-backdrop" @click="sidebarOpen = false"></div>

    <div class="workspace">
      <header class="topbar">
        <button class="menu-button" type="button" aria-label="打开导航" @click="sidebarOpen = true"><span></span><span></span><span></span></button>
        <div class="topbar-copy">
          <h1>{{ pageContent[page]?.title || '工作台' }}</h1>
          <p>{{ pageContent[page]?.description || '' }}</p>
        </div>
        <div class="user-area"><span :title="user?.email">{{ user?.username || user?.email }}</span><button type="button" @click="$emit('logout')">退出登录</button></div>
      </header>
      <main class="page-content"><slot /></main>
    </div>
  </div>
</template>
