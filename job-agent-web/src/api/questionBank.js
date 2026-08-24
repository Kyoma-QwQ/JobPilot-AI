import { request } from './client'

export function createFolder(data) {
  return request('/question-bank/folders', { method: 'POST', body: data, auth: true })
}

export function getFolderTree() {
  return request('/question-bank/folders', { auth: true })
}

export function renameFolder(id, name) {
  return request(`/question-bank/folders/${id}`, {
    method: 'PUT',
    body: { name },
    auth: true,
  })
}

export function createQuestion(data) {
  return request('/question-bank/questions', { method: 'POST', body: data, auth: true })
}

export function getFolderQuestions(folderId) {
  return request(`/question-bank/folders/${folderId}/questions`, { auth: true })
}

export function deleteQuestion(id) {
  return request(`/question-bank/questions/${id}`, { method: 'DELETE', auth: true })
}

export function importQuestionText(text) {
  return request('/question-bank/import/text', {
    method: 'POST',
    body: { text },
    auth: true,
  })
}
