import { request } from './client'

export function getHistory() {
  return request('/api/history', { auth: true })
}

export function getHistoryDetail(id) {
  return request(`/api/history/${id}`, { auth: true })
}

export function deleteHistory(id) {
  return request(`/api/history/${id}`, {
    method: 'DELETE',
    auth: true,
  })
}
