<script setup>
import { ref } from 'vue'
import AnswerEvaluationPanel from './AnswerEvaluationPanel.vue'

const props = defineProps({
  questionIndex: { type: Number, required: true },
  question: { type: Object, required: true },
  loading: Boolean,
  error: { type: String, default: '' },
  evaluation: { type: Object, default: null },
  favoriteLoading: Boolean,
  favoriteSuccess: Boolean,
  favoriteError: { type: String, default: '' },
  wrongQuestionLoading: Boolean,
  wrongQuestionAdded: Boolean,
  wrongQuestionError: { type: String, default: '' },
})
const emit = defineEmits(['submit-answer', 'favorite-question', 'add-wrong-question'])

const userAnswer = ref('')
const inputError = ref('')

const difficultyClasses = {
  基础: 'difficulty-basic',
  中等: 'difficulty-medium',
  困难: 'difficulty-hard',
}

function difficultyClass(difficulty) {
  return difficultyClasses[difficulty] || 'difficulty-default'
}

function submitAnswer() {
  if (!userAnswer.value.trim()) {
    inputError.value = '请输入你的答案'
    return
  }

  inputError.value = ''
  emit('submit-answer', {
    questionIndex: props.questionIndex,
    question: props.question.question,
    difficulty: props.question.difficulty,
    knowledgePoint: props.question.knowledgePoint,
    userAnswer: userAnswer.value,
  })
}

function clearInputError() {
  if (inputError.value) inputError.value = ''
}

function favoriteQuestion() {
  emit('favorite-question', {
    questionIndex: props.questionIndex,
    question: props.question.question,
    difficulty: props.question.difficulty,
    knowledgePoint: props.question.knowledgePoint,
  })
}

function addWrongQuestion() {
  emit('add-wrong-question', {
    questionIndex: props.questionIndex,
    question: props.question.question,
    difficulty: props.question.difficulty,
    knowledgePoint: props.question.knowledgePoint,
  })
}
</script>

<template>
  <article class="interview-question-card">
    <div class="interview-question-heading">
      <span class="job-detail-question-number">{{ questionIndex + 1 }}</span>
      <div>
        <div class="job-detail-question-meta">
          <span :class="['difficulty-label', difficultyClass(question.difficulty)]">
            {{ question.difficulty || '未标注' }}
          </span>
          <span class="knowledge-point-label">知识点：{{ question.knowledgePoint || '未标注' }}</span>
        </div>
        <h4>{{ question.question || '后端未返回题目内容' }}</h4>
      </div>
    </div>

    <div class="question-save-row">
      <div class="question-save-errors">
        <p v-if="favoriteError" class="favorite-question-error" role="alert">{{ favoriteError }}</p>
        <p v-if="wrongQuestionError" class="wrong-question-add-error" role="alert">{{ wrongQuestionError }}</p>
      </div>
      <div class="question-save-buttons">
        <button
          :class="['favorite-question-button', { saved: favoriteSuccess }]"
          type="button"
          :disabled="favoriteLoading || favoriteSuccess"
          @click="favoriteQuestion"
        >
          {{ favoriteSuccess ? '已收藏' : favoriteLoading ? '收藏中...' : '收藏题目' }}
        </button>
        <button
          :class="['wrong-question-add-button', { saved: wrongQuestionAdded }]"
          type="button"
          :disabled="wrongQuestionLoading || wrongQuestionAdded"
          @click="addWrongQuestion"
        >
          {{ wrongQuestionAdded ? '已加入错题集' : wrongQuestionLoading ? '添加中...' : '添加到错题集' }}
        </button>
      </div>
    </div>

    <div class="answer-input-section">
      <label :for="`interview-answer-${questionIndex}`">你的答案</label>
      <textarea
        :id="`interview-answer-${questionIndex}`"
        v-model="userAnswer"
        rows="5"
        maxlength="5000"
        :disabled="loading"
        placeholder="请在这里输入你的回答"
        @input="clearInputError"
      ></textarea>
      <div class="answer-submit-row">
        <p v-if="inputError || error" class="question-answer-error" role="alert">
          {{ inputError || error }}
        </p>
        <button class="primary-button answer-submit-button" type="button" :disabled="loading" @click="submitAnswer">
          {{ loading ? '评分中...' : '提交答案' }}
        </button>
      </div>
    </div>

    <AnswerEvaluationPanel :evaluation="evaluation" />
  </article>
</template>
