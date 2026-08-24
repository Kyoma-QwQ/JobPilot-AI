import { computed, reactive } from 'vue'
import { getCurrentUser, loginAccount } from '../api/auth'
import { resetUnauthorizedHandling } from '../api/client'
import { clearStoredToken, getStoredToken, storeToken } from '../utils/token'

const state = reactive({
  token: getStoredToken(),
  user: null,
  initialized: false,
  loadingUser: false,
})

let initializationPromise = null

export const isAuthenticated = computed(() => Boolean(state.token && state.user))

export function useAuth() {
  return { state, isAuthenticated }
}

export async function signIn(email, password) {
  const result = await loginAccount(email, password)
  storeToken(result.token)
  resetUnauthorizedHandling()
  state.token = result.token
  try {
    state.user = await getCurrentUser()
    state.initialized = true
    return result
  } catch (error) {
    clearAuthState()
    throw error
  }
}

export async function initializeAuth() {
  if (state.initialized) return state.user
  if (initializationPromise) return initializationPromise

  initializationPromise = (async () => {
    state.loadingUser = true
    state.token = getStoredToken()
    if (!state.token) {
      state.user = null
      state.initialized = true
      state.loadingUser = false
      return null
    }

    try {
      state.user = await getCurrentUser()
      return state.user
    } catch {
      clearAuthState()
      return null
    } finally {
      state.initialized = true
      state.loadingUser = false
    }
  })()

  try {
    return await initializationPromise
  } finally {
    initializationPromise = null
  }
}

export function clearAuthState() {
  clearStoredToken()
  state.token = ''
  state.user = null
}

export function signOut() {
  clearAuthState()
  state.initialized = true
}
