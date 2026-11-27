import { VehicleRepository } from '../repositories/VehicleRepository'
export class VehicleFacade {
  constructor (repository = new VehicleRepository()) { this.repository = repository }
  search (query) { return this.repository.search(query) }
  list (clientId) { return this.repository.list(clientId) }
  find (query) { return this.repository.find(String(query || '').trim()) }
  update (id, form) {
    const vin = String(form.vin || '').trim().toUpperCase()
    const plate = String(form.plate || '').trim().toUpperCase()
    const serialNumber = String(form.serialNumber || '').trim().toUpperCase()
    if (!/^[A-HJ-NPR-Z0-9]{17}$/.test(vin)) throw new Error('El NIV debe tener 17 caracteres válidos, sin I, O ni Q.')
    if (!/^[A-Z0-9 -]{3,20}$/.test(plate)) throw new Error('Ingresa una placa válida.')
    if (serialNumber.length < 3 || serialNumber.length > 120) throw new Error('El número de serie debe tener entre 3 y 120 caracteres.')
    if (String(form.color || '').trim().length < 2) throw new Error('Ingresa el color del vehículo.')
    if (!Number.isInteger(Number(form.modelYear)) || Number(form.modelYear) < 1886) throw new Error('Ingresa un año modelo válido.')
    if (form.mileage !== '' && form.mileage != null && Number(form.mileage) < 0) throw new Error('El kilometraje no puede ser negativo.')
    return this.repository.update(id, { vin, plate, serialNumber, color: form.color, modelYear: Number(form.modelYear), mileage: form.mileage === '' || form.mileage == null ? null : Number(form.mileage) })
  }
  create (clientId, form) {
    const vin = String(form.vin || '').trim().toUpperCase()
    if (!/^[A-HJ-NPR-Z0-9]{17}$/.test(vin)) throw new Error('El NIV debe tener 17 caracteres válidos, sin I, O ni Q.')
    if (!form.vehicleCatalogId) throw new Error('Selecciona un modelo del catálogo local.')
    if (!form.brand?.trim()) throw new Error('Ingresa la marca comercial del vehículo.')
    if (!/^[A-Z0-9 -]{3,20}$/.test(String(form.plate || '').trim().toUpperCase())) throw new Error('Ingresa una placa válida.')
    if (!form.color?.trim()) throw new Error('Ingresa el color del vehículo.')
    if (!form.serialNumber?.trim()) throw new Error('Ingresa el número de serie.')
    if (!Number.isInteger(Number(form.modelYear)) || Number(form.modelYear) < 1886) throw new Error('Ingresa un año modelo válido.')
    if (form.mileage !== '' && Number(form.mileage) < 0) throw new Error('El kilometraje no puede ser negativo.')
    return this.repository.create(clientId, { ...form, vin, plate: String(form.plate).trim().toUpperCase(), serialNumber: String(form.serialNumber).trim().toUpperCase(), mileage: form.mileage === '' ? null : Number(form.mileage), modelYear: Number(form.modelYear) })
  }
}
