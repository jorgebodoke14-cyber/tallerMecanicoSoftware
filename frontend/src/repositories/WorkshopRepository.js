import { apiRequest } from '../services/api'

export class WorkshopRepository {
  list() { return apiRequest('/workshops') }
  create(payload) { return apiRequest('/workshops', { method: 'POST', body: payload }) }
}
