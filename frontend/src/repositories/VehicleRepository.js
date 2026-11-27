import { apiRequest } from '../services/api'
export class VehicleRepository {
  search (query) { return apiRequest(`/vehicle-catalog/search?q=${encodeURIComponent(query)}&limit=20`) }
  list (clientId) { return apiRequest(`/clients/${clientId}/vehicles`) }
  find (query) { return apiRequest(`/vehicles?q=${encodeURIComponent(query)}`) }
  update (id, payload) { return apiRequest(`/vehicles/${id}`, { method: 'PUT', body: JSON.stringify(payload) }) }
  create (clientId, payload) { return apiRequest(`/clients/${clientId}/vehicles`, { method: 'POST', body: JSON.stringify(payload) }) }
}
