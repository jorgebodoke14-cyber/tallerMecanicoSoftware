<template>
  <section class="mx-auto w-full max-w-5xl px-4 py-8 sm:px-6">
    <header class="mb-6 flex flex-wrap items-center justify-between gap-4">
      <div>
        <p class="text-sm font-bold text-workshop-teal">Sucursal {{ sessionUser.branchId }}</p>
        <h1 class="text-3xl font-black text-workshop-ink">Registro de clientes</h1>
      </div>
      <button class="btn-secondary" type="button" @click="openClientsDialog">Ver clientes guardados</button>
    </header>
    <div v-if="!canRegister" class="panel p-6 text-sm text-red-700">Solo Administrador o Secretaria puede registrar clientes.</div>
    <div v-else-if="isAdmin && !workshops.length" class="panel p-6"><p class="text-sm text-slate-600 dark:text-slate-300">No hay talleres registrados. Registra un taller antes de crear clientes.</p><button class="btn-primary mt-4" type="button" @click="$emit('navigate', 'workshops')">Registrar taller</button></div>
    <form v-else class="panel grid gap-6 p-6 sm:p-8" @submit.prevent="submit">
      <div class="grid gap-4 md:grid-cols-2">
        <div class="md:col-span-2"><h2 class="text-lg font-black">Datos personales</h2></div>
        <label class="label">Nombre<input v-model.trim="form.firstName" class="field mt-1" required minlength="2" maxlength="80" /></label>
        <label class="label">Apellido paterno<input v-model.trim="form.paternalSurname" class="field mt-1" required minlength="2" maxlength="80" /></label>
        <label class="label">Apellido materno<input v-model.trim="form.maternalSurname" class="field mt-1" required minlength="2" maxlength="80" /></label>
        <label class="label">CURP<input v-model.trim="form.curp" class="field mt-1 uppercase" required maxlength="18" /></label>
        <label class="label">RFC<input v-model.trim="form.rfc" class="field mt-1 uppercase" required maxlength="13" /></label>
        <label class="label">Fecha de nacimiento<input v-model="form.birthDate" class="field mt-1" type="date" required :max="today" /></label>
        <label class="label">Edad<input :value="derivedAge ?? ''" class="field mt-1" type="number" readonly /></label>
        <div class="md:col-span-2"><h2 class="text-lg font-black">Contacto</h2></div>
        <label class="label">Telefono personal<input v-model.trim="form.personalPhone" class="field mt-1" required inputmode="numeric" pattern="[0-9]{10}" placeholder="10 digitos" /></label>
        <label class="label">Telefono de trabajo<input v-model.trim="form.workPhone" class="field mt-1" inputmode="numeric" pattern="[0-9]{10}" placeholder="Opcional, 10 digitos" /></label>
        <label class="label">Email<input v-model.trim="form.email" class="field mt-1" required type="email" maxlength="160" /></label>
        <label class="label">Email de trabajo<input v-model.trim="form.workEmail" class="field mt-1" type="email" maxlength="160" /></label>
        <div class="md:col-span-2"><h2 class="text-lg font-black">Contacto de emergencia</h2></div>
        <label class="label">Nombre del contacto<input v-model.trim="form.alternateContactName" class="field mt-1" required minlength="2" maxlength="120" /></label>
        <label class="label">Taller
          <select v-if="isAdmin" v-model="form.branchId" class="field mt-1" required><option value="">Selecciona un taller</option><option v-for="workshop in workshops" :key="workshop.id" :value="workshop.id">{{ workshop.name }}</option></select>
          <input v-else class="field mt-1" :value="secretaryWorkshopName" readonly />
        </label>
      </div>
      <SmartAddressFields :address="form" />
      <div class="border-t border-slate-200 pt-6 dark:border-slate-800"><h2 class="text-lg font-black text-workshop-ink dark:text-white">Fotografia</h2>
        <div class="mt-3 flex flex-wrap items-start gap-5"><img v-if="previewUrl" :src="previewUrl" alt="Previsualizacion del cliente" class="h-24 w-24 rounded-md object-cover" />
          <div><input class="block text-sm text-slate-600 dark:text-slate-300" type="file" accept="image/jpeg,image/png,image/webp,.jpg,.jpeg,.png,.webp" @change="onPhoto" required />
          <p class="mt-2 text-xs text-slate-500 dark:text-slate-400">JPG, JPEG, PNG o WEBP; maximo 15 MB.</p></div></div>
      </div>
      <p v-if="error" class="message-error">{{ error }}</p>
      <p v-if="success" class="message-success">Cliente registrado: {{ success.fullName }}.</p>
      <button class="btn-primary justify-center" type="submit" :disabled="loading"><LoaderCircle v-if="loading" class="h-4 w-4 animate-spin" /><UserPlus v-else class="h-4 w-4" />{{ loading ? 'Registrando...' : 'Registrar cliente' }}</button>
    </form>
    <dialog ref="clientsDialog" class="max-h-[92vh] w-[min(94vw,900px)] overflow-y-auto rounded-lg border border-slate-200 bg-white p-0 text-workshop-ink shadow-xl backdrop:bg-slate-950/40 dark:border-slate-700 dark:bg-slate-900 dark:text-white">
  <section class="p-5 sm:p-6">
        <header class="flex items-center justify-between gap-4 border-b border-slate-200 pb-4 dark:border-slate-800">
          <div><h2 class="text-xl font-black">Clientes registrados</h2><p class="mt-1 text-sm text-slate-500 dark:text-slate-400">Sucursal {{ sessionUser.branchId }}</p></div>
          <button class="btn-secondary" type="button" @click="clientsDialog.close()">Cerrar</button>
        </header>
        <p v-if="clientsError" class="message-error mt-4">{{ clientsError }}</p>
        <p v-else-if="clientsLoading" class="mt-4 text-sm text-slate-500 dark:text-slate-400">Cargando clientes...</p>
        <p v-else-if="!clients.length" class="mt-4 text-sm text-slate-500 dark:text-slate-400">Aun no hay clientes registrados en este taller.</p>
        <div v-else class="mt-4 max-h-[55vh] overflow-auto">
          <table class="w-full min-w-[640px] text-left text-sm">
            <thead class="sticky top-0 bg-slate-50 text-workshop-steel dark:bg-slate-800 dark:text-slate-300"><tr><th class="px-3 py-2">Cliente</th><th class="px-3 py-2">Email</th><th class="px-3 py-2">Telefono</th><th class="px-3 py-2">Registro</th></tr></thead>
            <tbody><tr v-for="client in clients" :key="client.id" class="border-t border-slate-100 dark:border-slate-800"><td class="px-3 py-3 font-semibold">{{ client.fullName }}</td><td class="px-3 py-3">{{ client.email }}</td><td class="px-3 py-3">{{ client.personalPhone }}</td><td class="px-3 py-3">{{ formatDate(client.createdAt) }}</td></tr></tbody>
          </table>
        </div>
      </section>
    </dialog>
  </section>
</template>

<script setup>
import { computed, onMounted, reactive, ref } from 'vue'
import { LoaderCircle, UserPlus } from 'lucide-vue-next'
import { ClientFacade } from '../facades/ClientFacade'
import { WorkshopFacade } from '../facades/WorkshopFacade'
import SmartAddressFields from './SmartAddressFields.vue'
import { toastError, toastSuccess } from '../services/notifications'

const props = defineProps({ sessionUser: { type: Object, required: true } })
defineEmits(['navigate'])
const facade = new ClientFacade()
const workshopFacade = new WorkshopFacade()
const photo = ref(null), previewUrl = ref(''), error = ref(''), success = ref(null), loading = ref(false)
const clientsDialog = ref(null), clients = ref([]), clientsError = ref(''), clientsLoading = ref(false)
const today = new Date().toISOString().slice(0, 10)
const canRegister = computed(() => ['ADMINISTRATOR', 'RECEPTIONIST'].includes(props.sessionUser.role))
const isAdmin = computed(() => props.sessionUser.role === 'ADMINISTRATOR')
const workshops = ref([])
const secretaryWorkshopName = computed(() => workshops.value.find((workshop) => workshop.id === props.sessionUser.branchId)?.name || `Taller ${props.sessionUser.branchId}`)
const derivedAge = computed(() => { if (!form.birthDate) return null; const date = new Date(`${form.birthDate}T00:00:00`); const todayDate = new Date(); let age = todayDate.getFullYear() - date.getFullYear(); if (todayDate < new Date(todayDate.getFullYear(), date.getMonth(), date.getDate())) age--; return Number.isNaN(age) ? null : age })
const form = reactive({ firstName:'', paternalSurname:'', maternalSurname:'', curp:'', rfc:'', alternateContactName:'', birthDate:'', personalPhone:'', workPhone:'', email:'', workEmail:'', branchId:'', street:'', streetType:'', streetCode:'', streetSource:'INEGI', exteriorNumber:'', interiorNumber:'', neighborhood:'', municipality:'', state:'', postalCode:'', stateCode:'', municipalityCode:'', settlementId:'' })
onMounted(async () => { try { workshops.value = await workshopFacade.list(); if (!isAdmin.value) form.branchId = props.sessionUser.branchId } catch (err) { error.value = err.message } })
async function onPhoto(event) { error.value=''; const selected = event.target.files?.[0]; try { const url = await facade.validatePhoto(selected); if (previewUrl.value) URL.revokeObjectURL(previewUrl.value); photo.value=selected; previewUrl.value=url } catch (err) { photo.value=null; event.target.value=''; error.value=err.message } }
async function submit() { error.value=''; success.value=null; loading.value=true; try { success.value = await facade.register(props.sessionUser, form, photo.value); toastSuccess(`Cliente registrado: ${success.value.fullName}.`) } catch (err) { error.value = err.message || 'No fue posible registrar el cliente.'; toastError(error.value) } finally { loading.value=false } }
async function openClientsDialog() { clientsError.value=''; clientsLoading.value=true; clientsDialog.value.showModal(); try { const result = await facade.list(props.sessionUser, { workshopId: isAdmin.value ? form.branchId || undefined : props.sessionUser.branchId }); clients.value = result.content } catch (err) { clientsError.value = err.message || 'No fue posible consultar los clientes.' } finally { clientsLoading.value=false } }
function formatDate(value) { return new Intl.DateTimeFormat('es-MX', { dateStyle: 'medium', timeStyle: 'short' }).format(new Date(value)) }
</script>
