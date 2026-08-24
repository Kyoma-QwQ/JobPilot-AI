import { request } from './client'

export function sendVerificationCode(email) {
  return request('/api/auth/email-codes/send', {
    method: 'POST',
    body: { email },
  })
}

export function registerAccount(email, password, verificationCode) {
  return request('/api/auth/register', {
    method: 'POST',
    body: { email, password, verificationCode },
  })
}

export function loginAccount(email, password) {
  return request('/api/auth/login', {
    method: 'POST',
    body: { email, password },
    skipUnauthorizedHandler: true,
  })
}

export function getCurrentUser() {
  return request('/api/auth/me', { auth: true })
}
