<script setup>
defineProps({
  evaluation: { type: Object, default: null },
})

const levelClasses = {
  优秀: 'evaluation-excellent',
  良好: 'evaluation-good',
  及格: 'evaluation-pass',
  需加强: 'evaluation-needs-work',
}

function levelClass(level) {
  return levelClasses[level] || 'evaluation-level-default'
}
</script>

<template>
  <section v-if="evaluation" class="answer-evaluation-panel">
    <header class="evaluation-summary">
      <div>
        <span>本次得分</span>
        <strong>{{ evaluation.score }} / 100</strong>
      </div>
      <span :class="['evaluation-level', levelClass(evaluation.level)]">
        {{ evaluation.level || '未评级' }}
      </span>
    </header>

    <section class="evaluation-section">
      <h5>评分点评</h5>
      <p>{{ evaluation.comment || '暂无评分点评' }}</p>
    </section>

    <section class="evaluation-section">
      <h5>改进建议</h5>
      <ul v-if="evaluation.suggestions?.length">
        <li v-for="suggestion in evaluation.suggestions" :key="suggestion">{{ suggestion }}</li>
      </ul>
      <p v-else>暂无改进建议</p>
    </section>

    <section class="evaluation-section reference-answer-block">
      <h5>参考答案</h5>
      <p>{{ evaluation.referenceAnswer || '暂无参考答案' }}</p>
    </section>

    <p v-if="evaluation.shouldAddToWrongBook" class="wrong-book-notice">
      本题得分低于60分，已自动加入错题集。
    </p>
  </section>
</template>
