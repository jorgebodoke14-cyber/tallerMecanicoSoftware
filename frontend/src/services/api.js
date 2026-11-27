import { useSessionStore } from '../stores/session'

const API_BASE = '/api'

export async function apiRequest(path, options = {}) {
  const token = useSessionStore().token
  const headers = {
    ...(token ? { Authorization: `Bearer ${token}` } : {}),
    ...options.headers
  }
  if (!(options.body instanceof FormData)) headers['Content-Type'] = 'application/json'

  const response = await fetch(`${API_BASE}${path}`, {
    ...options,
    headers
  })

  if (!response.ok) {
    const payload = await response.json().catch(() => ({ message: 'Solicitud no completada' }))
    const error = new Error(payload.message || 'Solicitud no completada')
    error.status = response.status
    throw error
  }

  return response.status === 204 ? null : response.json()
}
