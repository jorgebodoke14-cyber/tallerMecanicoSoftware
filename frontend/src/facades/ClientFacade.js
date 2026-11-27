import { ClientRepository } from '../repositories/ClientRepository'

const MAX_PHOTO_BYTES = 15 * 1024 * 1024
const allowedTypes = { 'image/jpeg': ['jpg', 'jpeg'], 'image/png': ['png'], 'image/webp': ['webp'] }

export class ClientFacade {
  constructor(repository = new ClientRepository()) { this.repository = repository }
  async validatePhoto(file) {
    if (!file) throw new Error('Selecciona la fotografia del cliente.')
    if (file.size > MAX_PHOTO_BYTES) throw new Error('La fotografia no puede superar 15 MB.')
    const extension = file.name.split('.').pop()?.toLowerCase()
    if (!allowedTypes[file.type]?.includes(extension)) throw new Error('Usa una imagen JPG, JPEG, PNG o WEBP con extension y MIME coincidentes.')
    const bytes = new Uint8Array(await file.slice(0, 12).arrayBuffer())
    const realMime = this.detectMime(bytes)
    if (!realMime || realMime !== file.type) throw new Error('El contenido real de la fotografia no coincide con su tipo MIME.')
    return URL.createObjectURL(file)
  }
  detectMime(bytes) {
    if (bytes.length >= 3 && bytes[0] === 0xff && bytes[1] === 0xd8 && bytes[2] === 0xff) return 'image/jpeg'
    if (bytes.length >= 8 && bytes[0] === 0x89 && bytes[1] === 0x50 && bytes[2] === 0x4e && bytes[3] === 0x47) return 'image/png'
    if (bytes.length >= 12 && bytes[0] === 0x52 && bytes[1] === 0x49 && bytes[2] === 0x46 && bytes[3] === 0x46 && bytes[8] === 0x57 && bytes[9] === 0x45 && bytes[10] === 0x42 && bytes[11] === 0x50) return 'image/webp'
    return null
  }
  validateContext(user) {
    if (!user || !['ADMINISTRATOR', 'RECEPTIONIST'].includes(user.role) || !user.branchId) throw new Error('Tu sesion no tiene permisos para registrar clientes.')
  }
  validateForm(form) {
    const required = ['firstName', 'paternalSurname', 'maternalSurname', 'alternateContactName', 'street', 'neighborhood', 'municipality', 'state']
    for (const field of required) {
      if (!form[field]?.trim() || form[field].trim().length < 2) throw new Error('Completa todos los datos obligatorios del cliente y su direccion.')
    }
    const phone = (value) => String(value || '').replace(/\D/g, '')
    if (!/^\d{10}$/.test(phone(form.personalPhone))) throw new Error('El telefono personal debe tener exactamente 10 digitos.')
    if (form.workPhone && !/^\d{10}$/.test(phone(form.workPhone))) throw new Error('El telefono de trabajo debe tener exactamente 10 digitos.')
    if (!/^[^\s@]+@[^\s@]+\.[^\s@]+$/.test(form.email || '')) throw new Error('Ingresa un email personal valido.')
    if (form.workEmail && !/^[^\s@]+@[^\s@]+\.[^\s@]+$/.test(form.workEmail)) throw new Error('Ingresa un email de trabajo valido.')
    if (!/^\d{5}$/.test(form.postalCode || '')) throw new Error('El codigo postal debe tener 5 digitos.')
    if (!form.exteriorNumber?.trim() || form.exteriorNumber.trim().length > 30) throw new Error('Ingresa un numero exterior valido.')
    if (form.interiorNumber && form.interiorNumber.trim().length > 30) throw new Error('El numero interior es demasiado largo.')
    if (form.streetSource === 'INEGI' && !form.streetCode) throw new Error('Selecciona una vialidad INEGI o usa la captura manual.')
    const birthDate = new Date(`${form.birthDate}T00:00:00`)
    const today = new Date()
    let age = today.getFullYear() - birthDate.getFullYear()
    if (today < new Date(today.getFullYear(), birthDate.getMonth(), birthDate.getDate())) age -= 1
    if (Number.isNaN(birthDate.getTime()) || age < 18 || age > 120) throw new Error('La fecha de nacimiento debe corresponder a una edad entre 18 y 120 anos.')
    if (!/^[A-Z][AEIOUX][A-Z]{2}\d{2}(?:0[1-9]|1[0-2])(?:0[1-9]|[12]\d|3[01])[HM][A-Z]{5}[A-Z0-9]\d$/i.test(form.curp || '')) throw new Error('Ingresa una CURP con formato valido.')
    if (!/^(?:[A-Z&Ñ]{3}|[A-Z&Ñ]{4})\d{6}[A-Z0-9]{3}$/i.test(form.rfc || '')) throw new Error('Ingresa un RFC con formato valido.')
  }
  async register(user, form, photo) {
    this.validateContext(user)
    this.validateForm(form)
    await this.validatePhoto(photo)
    const data = new FormData()
    Object.entries(form).forEach(([key, value]) => data.append(key, value ?? ''))
    data.append('photo', photo)
    return this.repository.create(data)
  }

  list(user, options) {
    this.validateContext(user)
    return this.repository.list(options)
  }

  update(user, id, form, photo) {
    this.validateContext(user)
    this.validateForm(form)
    const data = new FormData()
    Object.entries(form).forEach(([key, value]) => data.append(key, value ?? ''))
    if (photo) data.append('photo', photo)
    return this.repository.update(id, data)
  }

  suspend(user, id) {
    this.validateContext(user)
    if (user.role !== 'ADMINISTRATOR') throw new Error('Solo Administrador puede suspender clientes.')
    return this.repository.suspend(id)
  }

  reactivate(user, id) {
    this.validateContext(user)
    if (user.role !== 'ADMINISTRATOR') throw new Error('Solo Administrador puede reactivar clientes.')
    return this.repository.reactivate(id)
  }
}
