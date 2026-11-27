import { apiRequest } from '../services/api'
export class AddressRepository { streets(stateCode, municipalityCode, q) { return apiRequest(`/address/streets?stateCode=${encodeURIComponent(stateCode)}&municipalityCode=${encodeURIComponent(municipalityCode)}&q=${encodeURIComponent(q)}`) } }
