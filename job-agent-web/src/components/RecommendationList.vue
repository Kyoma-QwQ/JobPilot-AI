<script setup>
defineProps({
  recommendations: { type: Array, default: () => [] },
})
const emit = defineEmits(['select-job'])

const matchLevelClasses = {
  十分匹配: 'match-excellent',
  较为匹配: 'match-good',
  有一定匹配: 'match-partial',
  匹配度较低: 'match-low',
}

function matchLevelClass(matchLevel) {
  return matchLevelClasses[matchLevel] || 'match-default'
}
</script>

<template>
  <div v-if="recommendations.length" class="recommendation-list">
    <article
      v-for="(recommendation, index) in recommendations"
      :key="`${recommendation.jobName}-${index}`"
      class="recommendation-card"
    >
      <div class="recommendation-heading">
        <div>
          <span class="recommendation-index">推荐 {{ index + 1 }}</span>
          <h3>{{ recommendation.jobName || '未命名岗位' }}</h3>
        </div>
        <span :class="['match-level', matchLevelClass(recommendation.matchLevel)]">
          {{ recommendation.matchLevel || '待评估' }}
        </span>
      </div>

      <p class="recommendation-reason">{{ recommendation.reason || '暂无推荐说明' }}</p>

      <div class="recommendation-skills">
        <section>
          <h4>已掌握技能</h4>
          <div v-if="recommendation.matchedSkills?.length" class="recommendation-tags matched-tags">
            <span v-for="skill in recommendation.matchedSkills" :key="skill">{{ skill }}</span>
          </div>
          <p v-else class="recommendation-empty-text">暂无已匹配技能</p>
        </section>
        <section>
          <h4>建议补充</h4>
          <div v-if="recommendation.missingSkills?.length" class="recommendation-tags missing-tags">
            <span v-for="skill in recommendation.missingSkills" :key="skill">{{ skill }}</span>
          </div>
          <p v-else class="recommendation-empty-text">暂无需要补充的技能</p>
        </section>
      </div>

      <div class="recommendation-actions">
        <button class="secondary-button" type="button" @click="emit('select-job', recommendation)">
          查看岗位详情
        </button>
      </div>
    </article>
  </div>

  <div v-else class="recommendation-empty">
    <div class="empty-lines"><span></span><span></span><span></span></div>
    <h3>暂未生成岗位推荐</h3>
    <p>填写你掌握的技术栈并开始分析后，推荐岗位会显示在这里。</p>
  </div>
</template>
