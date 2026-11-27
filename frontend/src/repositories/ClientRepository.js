import { apiRequest } from '../services/api'

/** REST repository; views never depend on HTTP endpoint details. */
export class ClientRepository {
  create(payload) {
    return apiRequest('/clients', { method: 'POST', body: payload })
  }

  list({ workshopId, page = 0, size = 10, sortDirection = 'asc' } = {}) {
    const params = new URLSearchParams({ page, size, sortDirection })
    if (workshopId) params.set('workshopId', workshopId)
    return apiRequest(`/clients?${params}`)
  }

  update(id, payload) {
    return apiRequest(`/clients/${id}`, { method: 'PATCH', body: payload })
  }

  suspend(id) {
    return apiRequest(`/clients/${id}/suspend`, { method: 'PATCH' })
  }

  reactivate(id) {
    return apiRequest(`/clients/${id}/reactivate`, { method: 'PATCH' })
  }
}
