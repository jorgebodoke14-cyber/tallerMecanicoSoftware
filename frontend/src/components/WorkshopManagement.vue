<template>
  <section class="mx-auto max-w-6xl px-4 py-8 sm:px-6">
    <header class="mb-6 flex flex-wrap items-end justify-between gap-4">
      <div><p class="text-sm font-bold text-workshop-teal">Configuración operativa</p><h2 class="mt-1 text-3xl font-black text-workshop-ink dark:text-white">Talleres</h2><p class="mt-2 text-sm text-slate-500 dark:text-slate-400">Sedes disponibles para asignar personal y clientes.</p></div>
      <button v-if="isAdmin" class="btn-primary" type="button" @click="dialog.showModal()">Nuevo taller</button>
    </header>
    <div v-if="!isAdmin" class="panel p-6 text-sm text-slate-600 dark:text-slate-300">Tu sesión está asociada al taller mostrado; la administración de talleres es exclusiva del Administrador.</div>
    <template v-else>
      <div v-if="!workshops.length" class="empty-state"><Building2 class="h-8 w-8 text-slate-400" /><h3 class="mt-3 font-black text-workshop-ink dark:text-white">No hay talleres registrados</h3><p class="mt-1 max-w-sm text-sm text-slate-500 dark:text-slate-400">Registra el primer taller para poder asignar personal y clientes.</p><button class="btn-primary mt-4" type="button" @click="dialog.showModal()">Nuevo taller</button></div>
      <div v-else class="grid gap-4 sm:grid-cols-2 xl:grid-cols-3">
        <article v-for="item in workshops" :key="item.id" class="panel overflow-hidden"><img v-if="item.photoUrl" :src="item.photoUrl" :alt="`Foto de ${item.name}`" class="h-36 w-full object-cover" /><div v-else class="grid h-36 place-items-center bg-slate-100 text-slate-400 dark:bg-slate-800 dark:text-slate-500"><Store class="h-9 w-9" /></div><div class="p-5"><h3 class="font-black text-workshop-ink dark:text-white">{{ item.name }}</h3><p class="mt-1 text-sm text-slate-600 dark:text-slate-300">{{ item.legalName || 'Razón social no capturada' }}</p><p class="mt-3 text-sm text-slate-500 dark:text-slate-400">{{ item.fullAddress || 'Domicilio histórico no disponible' }}</p><dl class="mt-4 space-y-1 text-sm text-slate-500 dark:text-slate-400"><div><dt class="inline font-semibold">RFC: </dt><dd class="inline">{{ item.rfc || 'No disponible' }}</dd></div><div><dt class="inline font-semibold">Teléfono: </dt><dd class="inline">{{ item.phone || 'No disponible' }}</dd></div><div><dt class="inline font-semibold">Email: </dt><dd class="inline">{{ item.email || 'No disponible' }}</dd></div></dl></div></article>
      </div>
    </template>
    <dialog ref="dialog" class="max-h-[92vh] w-[min(96vw,760px)] overflow-y-auto rounded-lg border border-slate-200 bg-white p-0 text-workshop-ink shadow-xl backdrop:bg-slate-950/40 dark:border-slate-700 dark:bg-slate-900 dark:text-white">
      <form class="grid gap-5 p-5 sm:p-6" @submit.prevent="save">
        <header class="flex items-center justify-between gap-3"><h3 class="text-xl font-black">Nuevo taller</h3><button class="btn-secondary h-9 px-3 py-1.5" type="button" @click="dialog.close()">Cerrar</button></header>
        <div class="grid gap-4 sm:grid-cols-2"><label class="label">Nombre del taller<input v-model.trim="form.name" class="field mt-1" required /></label><label class="label">Razón social<input v-model.trim="form.legalName" class="field mt-1" required /></label><label class="label">Teléfono<input v-model.trim="form.phone" class="field mt-1" required /></label><label class="label">RFC<input v-model.trim="form.rfc" class="field mt-1 uppercase" required /></label><label class="label">Email<input v-model.trim="form.email" class="field mt-1" type="email" required /></label><label class="label">Fotografía<input class="mt-2 block w-full text-sm text-slate-600 dark:text-slate-300" type="file" accept="image/jpeg,image/png,image/webp,.jpg,.jpeg,.png,.webp" required @change="onPhoto" /></label></div>
        <SmartAddressFields :address="form" title="Dirección del taller" description="Selecciona el domicilio oficial de esta sucursal." />
        <p v-if="error" class="message-error">{{ error }}</p>
        <button class="btn-primary justify-center" :disabled="saving">{{ saving ? 'Guardando...' : 'Registrar taller' }}</button>
      </form>
    </dialog>
  </section>
</template>

<script setup>
import { computed, onMounted, reactive, ref } from 'vue'
import { Building2, Store } from 'lucide-vue-next'
import { WorkshopFacade } from '../facades/WorkshopFacade'
import SmartAddressFields from './SmartAddressFields.vue'
import { toastError, toastSuccess } from '../services/notifications'

const props = defineProps({ sessionUser: { type: Object, required: true } })
const facade = new WorkshopFacade()
const workshops = ref([]), dialog = ref(null), photo = ref(null), error = ref(''), saving = ref(false)
const emptyForm = () => ({ name: '', legalName: '', phone: '', rfc: '', email: '', street: '', streetType: '', streetCode: '', streetSource: 'INEGI', exteriorNumber: '', interiorNumber: '', neighborhood: '', municipality: '', state: '', postalCode: '', stateCode: '', municipalityCode: '', settlementId: '' })
const form = reactive(emptyForm())
const isAdmin = computed(() => props.sessionUser.role === 'ADMINISTRATOR')
async function load () { try { workshops.value = await facade.list() } catch (err) { error.value = err.message; toastError(error.value) } }
async function onPhoto (event) { error.value=''; const selected=event.target.files?.[0]; try { await facade.validatePhoto(selected); photo.value=selected } catch (err) { photo.value=null; event.target.value=''; error.value=err.message; toastError(error.value) } }
async function save () { error.value=''; saving.value=true; try { const saved=await facade.create(props.sessionUser, form, photo.value); Object.assign(form, emptyForm()); photo.value=null; dialog.value.close(); await load(); toastSuccess(`Taller registrado: ${saved.name}.`) } catch (err) { error.value=err.message; toastError(error.value) } finally { saving.value=false } }
onMounted(load)
</script>
