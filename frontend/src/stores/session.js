import { computed, ref } from 'vue'
import { defineStore } from 'pinia'

/**
 * Ephemeral authenticated session. It is intentionally not persisted in browser storage.
 * Spring Boot remains the authority for token validation and authorization.
 */
export const useSessionStore = defineStore('session', () => {
  const token = ref(null)
  const user = ref(null)
  const isAuthenticated = computed(() => Boolean(token.value && user.value))

  function startSession (session) {
    token.value = session?.token || null
    user.value = session?.user || null
  }

  function clearSession () {
    token.value = null
    user.value = null
  }

  return { token, user, isAuthenticated, startSession, clearSession }
})
