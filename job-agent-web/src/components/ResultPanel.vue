<script setup>
import { questionLevelLabel, questionTypeLabel } from '../utils/questionMeta'

const props = defineProps({
  activeTab: { type: String, default: 'job' },
  result: { type: Object, required: true },
})
defineEmits(['update:activeTab'])

const tabs = [
  { value: 'job', label: '岗位要求' },
  { value: 'question', label: '面试题' },
  { value: 'prepare', label: '准备建议' },
]

const hasTab = (value) => Boolean(props.result[value])
</script>

<template>
  <div class="result-panel">
    <div class="result-tabs" role="tablist">
      <button v-for="tab in tabs.filter((item) => hasTab(item.value))" :key="tab.value" type="button" :class="{ active: activeTab === tab.value }" @click="$emit('update:activeTab', tab.value)">{{ tab.label }}</button>
    </div>

    <div v-if="activeTab === 'job'" class="tab-content">
      <template v-if="result.job">
        <div class="job-title"><span>岗位名称</span><h3>{{ result.job.jobName || '后端未返回岗位名称' }}</h3></div>
        <section class="result-group"><h4>核心技能</h4><div v-if="result.job.skill?.length" class="skill-tags"><span v-for="skill in result.job.skill" :key="skill">{{ skill }}</span></div><p v-else class="empty-text">暂无内容</p></section>
        <div class="job-columns">
          <section class="result-group"><h4>工作职责</h4><ol v-if="result.job.duty?.length"><li v-for="item in result.job.duty" :key="item">{{ item }}</li></ol><p v-else class="empty-text">暂无内容</p></section>
          <section class="result-group"><h4>任职要求</h4><ol v-if="result.job.need?.length"><li v-for="item in result.job.need" :key="item">{{ item }}</li></ol><p v-else class="empty-text">暂无内容</p></section>
        </div>
      </template>
      <p v-else class="tab-empty">本次分析不包含岗位要求。</p>
    </div>

    <div v-else-if="activeTab === 'question'" class="tab-content">
      <div v-if="result.question?.question?.length" class="question-list">
        <article v-for="(item, index) in result.question.question" :key="`${index}-${item.content}`">
          <span class="question-number">{{ index + 1 }}</span>
          <div><div class="question-details"><span>{{ questionTypeLabel(item.type) }}</span><span>难度：{{ questionLevelLabel(item.level) }}</span></div><h3>{{ item.content || '后端未返回题目内容' }}</h3><div class="answer"><strong>参考答案</strong><p>{{ item.answer || '后端未返回参考答案' }}</p></div></div>
        </article>
      </div>
      <p v-else class="tab-empty">本次分析不包含面试题。</p>
    </div>

    <div v-else class="tab-content">
      <div v-if="result.prepare" class="prepare-sections">
        <section><h3>复习重点</h3><ol v-if="result.prepare.point?.length"><li v-for="item in result.prepare.point" :key="item">{{ item }}</li></ol><p v-else class="empty-text">暂无内容</p></section>
        <section><h3>准备建议</h3><ol v-if="result.prepare.suggestion?.length"><li v-for="item in result.prepare.suggestion" :key="item">{{ item }}</li></ol><p v-else class="empty-text">暂无内容</p></section>
        <section><h3>面试技巧</h3><ol v-if="result.prepare.tip?.length"><li v-for="item in result.prepare.tip" :key="item">{{ item }}</li></ol><p v-else class="empty-text">暂无内容</p></section>
      </div>
      <p v-else class="tab-empty">本次分析不包含准备建议。</p>
    </div>
  </div>
</template>
