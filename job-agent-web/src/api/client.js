import { clearStoredToken, getStoredToken } from '../utils/token'

const API_BASE_URL = (import.meta.env.VITE_API_BASE_URL || '/backend').replace(/\/+$/, '')
let unauthorizedHandler = null
let lastRejectedToken = null

export class ApiError extends Error {
  constructor(message, status = 0) {
    super(message)
    this.name = 'ApiError'
    this.status = status
  }
}

export function setUnauthorizedHandler(handler) {
  unauthorizedHandler = handler
}

export function resetUnauthorizedHandling() {
  lastRejectedToken = null
}

function parseResponse(text) {
  if (!text) return null
  try {
    return JSON.parse(text)
  } catch {
    return text
  }
}

function errorMessage(data, status) {
  if (typeof data === 'string' && data.trim()) return data
  return data?.message || data?.error || data?.detail || `请求失败，后端返回 HTTP ${status}。`
}

export async function request(path, options = {}) {
  const { method = 'GET', body, auth = false, skipUnauthorizedHandler = false } = options
  const headers = {}
  const token = getStoredToken()

  if (body !== undefined) headers['Content-Type'] = 'application/json'
  if (auth && token) headers.Authorization = `Bearer ${token}`

  let response
  try {
    response = await fetch(`${API_BASE_URL}${path}`, {
      method,
      headers,
      body: body === undefined ? undefined : JSON.stringify(body),
    })
  } catch {
    throw new ApiError('无法连接后端服务，请稍后重试。')
  }

  const data = parseResponse(await response.text())
  if (!response.ok) {
    if (response.status === 401 && !skipUnauthorizedHandler && token !== lastRejectedToken) {
      lastRejectedToken = token
      clearStoredToken()
      unauthorizedHandler?.()
    }
    throw new ApiError(errorMessage(data, response.status), response.status)
  }

  return data
}
