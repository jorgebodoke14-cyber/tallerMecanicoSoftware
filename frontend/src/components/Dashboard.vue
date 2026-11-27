<template>
  <section class="mx-auto max-w-6xl">
    <header class="mb-7">
      <p class="text-sm font-bold text-workshop-teal">Resumen operativo</p>
      <h2 class="mt-1 text-3xl font-black text-workshop-ink dark:text-white">{{ isAdmin ? 'Panorama del taller' : workshopTitle }}</h2>
      <p class="mt-2 text-sm text-slate-500 dark:text-slate-400">Información en tiempo real según tu alcance autorizado.</p>
    </header>
    <p v-if="error" class="message-error mb-4">{{ error }}</p>
    <div class="grid gap-4 sm:grid-cols-2" :class="isAdmin ? 'lg:grid-cols-4' : 'lg:grid-cols-3'">
      <article v-for="item in cards" :key="item.label" class="panel flex min-h-36 items-start justify-between p-5">
        <div>
          <p class="text-sm font-semibold text-slate-500 dark:text-slate-400">{{ item.label }}</p>
          <div v-if="loading" class="mt-3 h-9 w-16 animate-pulse rounded bg-slate-200 dark:bg-slate-700"></div>
          <p v-else class="mt-2 text-3xl font-black text-workshop-ink dark:text-white">{{ item.value }}</p>
        </div>
        <span class="grid h-10 w-10 place-items-center rounded-md bg-blue-50 text-workshop-blue dark:bg-blue-950/45 dark:text-blue-300"><component :is="item.icon" class="h-5 w-5" /></span>
      </article>
    </div>
    <section class="mt-8 border-t border-slate-200 pt-6 dark:border-slate-800">
      <h3 class="text-lg font-black text-workshop-ink dark:text-white">Acciones rápidas</h3>
      <p class="mt-1 text-sm text-slate-500 dark:text-slate-400">Atajos a las tareas que puedes realizar.</p>
      <div class="mt-4 flex flex-wrap gap-3"><button class="btn-primary" type="button" @click="$emit('navigate', 'register')">Registrar cliente</button><button v-if="isAdmin" class="btn-secondary" type="button" @click="$emit('navigate', 'workshops')">Nuevo taller</button><button class="btn-secondary" type="button" @click="$emit('navigate', 'clients')">Administrar clientes</button></div>
    </section>
  </section>
</template>
<script setup>
import { Building2, Ban, UserCheck, Users } from 'lucide-vue-next'
import { computed, onMounted, ref } from 'vue'; import { apiRequest } from '../services/api'
const props = defineProps({ user: { type: Object, required: true } }); defineEmits(['navigate']); const summary = ref({}), error = ref(''), loading = ref(true); const isAdmin = computed(() => props.user.role === 'ADMINISTRATOR'); const workshopTitle = computed(() => summary.value.workshopName || 'Mi taller'); const cards = computed(() => [{ label: 'Clientes totales', value: summary.value.totalClients || 0, icon: Users }, { label: 'Activos', value: summary.value.activeClients || 0, icon: UserCheck }, { label: 'Suspendidos', value: summary.value.suspendedClients || 0, icon: Ban }, ...(isAdmin.value ? [{ label: 'Talleres registrados', value: summary.value.totalWorkshops || 0, icon: Building2 }] : [])])
onMounted(async () => { try { summary.value = await apiRequest('/dashboard/summary') } catch (err) { error.value = err.message } finally { loading.value = false } })
</script>
