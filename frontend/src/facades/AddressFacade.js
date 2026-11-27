import { AddressRepository } from '../repositories/AddressRepository'
export class AddressFacade { constructor(repository = new AddressRepository()) { this.repository = repository } streets(stateCode, municipalityCode, q) { return stateCode && municipalityCode && q.trim().length >= 2 ? this.repository.streets(stateCode, municipalityCode, q) : Promise.resolve([]) } }
