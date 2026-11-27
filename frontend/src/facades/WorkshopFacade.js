import { ClientFacade } from './ClientFacade'
import { WorkshopRepository } from '../repositories/WorkshopRepository'

export class WorkshopFacade {
  constructor(repository = new WorkshopRepository(), photoFacade = new ClientFacade()) { this.repository = repository; this.photoFacade = photoFacade }
  list() { return this.repository.list() }
  validatePhoto(photo) { return this.photoFacade.validatePhoto(photo) }
  async create(user, form, photo) {
    if (user?.role !== 'ADMINISTRATOR') throw new Error('Solo Administrador puede registrar talleres.')
    for (const field of ['name', 'legalName', 'street', 'exteriorNumber', 'postalCode', 'stateCode', 'municipalityCode', 'settlementId']) if (!form[field]?.trim()) throw new Error('Completa todos los datos obligatorios del taller y su domicilio.')
    if (!/^\d{10}$/.test(String(form.phone || '').replace(/\D/g, ''))) throw new Error('El telefono debe tener 10 digitos.')
    if (!/^(?:[A-Z&Ñ]{3}|[A-Z&Ñ]{4})\d{6}[A-Z0-9]{3}$/i.test(form.rfc || '')) throw new Error('Ingresa un RFC valido.')
    if (!/^[^\s@]+@[^\s@]+\.[^\s@]+$/.test(form.email || '')) throw new Error('Ingresa un email valido.')
    await this.validatePhoto(photo)
    const data = new FormData(); Object.entries(form).forEach(([key, value]) => data.append(key, value ?? '')); data.append('photo', photo)
    return this.repository.create(data)
  }
}
