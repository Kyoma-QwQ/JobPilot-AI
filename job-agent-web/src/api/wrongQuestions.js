import { request } from './client'

export function getWrongQuestions(sort = 'createdAtDesc') {
  return request(`/wrong-questions?sort=${encodeURIComponent(sort)}`, { auth: true })
}

export function createWrongQuestion(data) {
  return request('/wrong-questions', { method: 'POST', body: data, auth: true })
}

export function deleteWrongQuestion(id) {
  return request(`/wrong-questions/${id}`, { method: 'DELETE', auth: true })
}

export function evaluateWrongQuestion(id, userAnswer) {
  return request(`/wrong-questions/${id}/evaluate`, {
    method: 'POST',
    body: { userAnswer },
    auth: true,
  })
}

export function analyzeWrongQuestions() {
  return request('/wrong-questions/analyze', { method: 'POST', auth: true })
}
