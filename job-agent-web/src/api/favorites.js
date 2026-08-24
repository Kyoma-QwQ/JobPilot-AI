import { request } from './client'

export function createFavorite(data) {
  return request('/favorites', { method: 'POST', body: data, auth: true })
}

export function getFavorites() {
  return request('/favorites', { auth: true })
}

export function deleteFavorite(id) {
  return request(`/favorites/${id}`, { method: 'DELETE', auth: true })
}
