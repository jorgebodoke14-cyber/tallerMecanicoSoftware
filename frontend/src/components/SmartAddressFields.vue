<template>
  <div class="section-surface">
    <h2 class="text-lg font-black text-workshop-ink dark:text-white">{{ title }}</h2>
    <p class="mt-1 text-sm text-slate-500 dark:text-slate-400">{{ description }}</p>
    <div class="mt-4 grid gap-4 md:grid-cols-2">
      <label class="label">Codigo postal<input v-model="address.postalCode" class="field mt-1" required inputmode="numeric" maxlength="5" @input="onPostalCodeInput" /></label>
      <label class="label">Estado
        <select v-model="address.stateCode" class="field mt-1" required :disabled="loading.states" @change="onStateChange">
          <option value="">{{ loading.states ? 'Cargando estados...' : 'Selecciona un estado' }}</option>
          <option v-for="state in states" :key="state.code" :value="state.code">{{ state.name }}</option>
        </select>
      </label>
      <label class="label">Municipio
        <select v-model="address.municipalityCode" class="field mt-1" required :disabled="!address.stateCode || loading.municipalities" @change="onMunicipalityChange">
          <option value="">{{ loading.municipalities ? 'Cargando municipios...' : 'Selecciona un municipio' }}</option>
          <option v-for="municipality in municipalities" :key="municipality.code" :value="municipality.code">{{ municipality.name }}</option>
        </select>
      </label>
      <label class="label">Colonia o asentamiento
        <input v-model.trim="settlementFilter" class="field mt-1" :disabled="!address.municipalityCode || loading.settlements" placeholder="Buscar otra colonia..." />
        <select v-model="address.settlementId" class="field mt-2" required :disabled="!address.municipalityCode || loading.settlements" @change="onSettlementChange">
          <option value="">{{ loading.settlements ? 'Cargando asentamientos...' : 'Selecciona una colonia' }}</option>
          <option v-for="settlement in filteredSettlements" :key="settlement.id" :value="settlement.id">{{ settlement.name }} - {{ settlement.type }}</option>
        </select>
      </label>
      <div class="relative z-10 md:col-span-2">
        <label class="label">Calle o vialidad<input v-model.trim="address.street" class="field mt-1" required placeholder="Buscar calle..." @input="onStreetInput" /></label>
        <div v-if="streetResults.length && !manualStreet" class="absolute left-0 right-0 z-20 mt-1 max-h-48 overflow-y-auto rounded-md border border-slate-200 bg-white shadow-sm dark:border-slate-700 dark:bg-slate-800">
          <button v-for="street in streetResults" :key="street.id" type="button" class="block w-full px-3 py-2 text-left text-sm transition hover:bg-slate-50 dark:hover:bg-slate-700" @click="selectStreet(street)">{{ street.type }} {{ street.name }}</button>
        </div>
        <button class="mt-2 cursor-pointer text-sm font-semibold text-workshop-blue hover:text-blue-700 dark:text-blue-300 dark:hover:text-blue-200" type="button" @click="toggleManualStreet">{{ manualStreet ? 'Buscar en INEGI' : 'No encuentro mi calle' }}</button>
        <p v-if="loading.streets" class="mt-1 text-xs text-slate-500 dark:text-slate-400">Buscando vialidades...</p>
        <p v-else-if="streetMessage" class="mt-1 text-xs text-slate-500 dark:text-slate-400">{{ streetMessage }}</p>
      </div>
      <label class="label">Numero exterior<input v-model.trim="address.exteriorNumber" class="field mt-1" required maxlength="30" placeholder="125, S/N, KM 12" /></label>
      <label class="label">Numero interior<input v-model.trim="address.interiorNumber" class="field mt-1" maxlength="30" placeholder="Opcional" /></label>
    </div>
    <p v-if="error" class="message-error mt-4">{{ error }} <button class="font-bold underline" type="button" @click="loadStates">Reintentar</button></p>
  </div>
</template>

<script setup>
import { computed, onMounted, reactive, ref } from 'vue'
import { PostalCatalogFacade } from '../facades/PostalCatalogFacade'
import { AddressFacade } from '../facades/AddressFacade'

const props = defineProps({
  address: { type: Object, required: true },
  title: { type: String, default: 'Direccion del cliente' },
  description: { type: String, default: 'Escribe el codigo postal o selecciona la ubicacion.' }
})
const postalFacade = new PostalCatalogFacade()
const addressFacade = new AddressFacade()
const states = ref([]), municipalities = ref([]), settlements = ref([]), settlementFilter = ref(''), error = ref('')
const loading = reactive({ states: false, municipalities: false, settlements: false, streets: false })
const streetResults = ref([]), manualStreet = ref(false), streetMessage = ref('')
let stateRequest = 0, municipalityRequest = 0, postalRequest = 0, streetRequest = 0, streetTimer
const filteredSettlements = computed(() => {
  const filter = normalizeSearch(settlementFilter.value)
  return !filter ? settlements.value : settlements.value.filter((settlement) => normalizeSearch(`${settlement.name} ${settlement.type}`).includes(filter))
})
onMounted(loadStates)
function normalizeSearch(value) { return value.normalize('NFD').replace(/[\u0300-\u036f]/g, '').toLocaleLowerCase('es-MX') }
function resetMunicipality() { municipalityRequest++; props.address.municipalityCode=''; props.address.municipality=''; props.address.postalCode=''; municipalities.value=[]; resetSettlement() }
function resetSettlement() { props.address.settlementId=''; props.address.neighborhood=''; settlements.value=[]; settlementFilter.value=''; resetStreet() }
function resetStreet() { props.address.street=''; props.address.streetCode=''; props.address.streetType=''; props.address.streetSource='INEGI'; streetResults.value=[]; streetMessage.value=''; manualStreet.value=false; streetRequest++ }
async function loadStates() { error.value=''; loading.states=true; try { states.value=await postalFacade.states() } catch (err) { error.value=err.message || 'No fue posible cargar el catalogo postal.' } finally { loading.states=false } }
async function onStateChange() { resetMunicipality(); error.value=''; const selected=states.value.find((state) => state.code === props.address.stateCode); props.address.state=selected?.name || ''; const request=++stateRequest; if (!props.address.stateCode) return; loading.municipalities=true; try { const result=await postalFacade.municipalities(props.address.stateCode); if (request===stateRequest) municipalities.value=result } catch (err) { if(request===stateRequest) error.value=err.message || 'No fue posible cargar los municipios.' } finally { if(request===stateRequest) loading.municipalities=false } }
async function onMunicipalityChange() { resetSettlement(); error.value=''; const selected=municipalities.value.find((municipality) => municipality.code === props.address.municipalityCode); props.address.municipality=selected?.name || ''; const stateCode=props.address.stateCode, municipalityCode=props.address.municipalityCode, request=++municipalityRequest; if(!municipalityCode)return; loading.settlements=true; try { const result=await postalFacade.settlements(stateCode,municipalityCode); if(request===municipalityRequest&&props.address.stateCode===stateCode&&props.address.municipalityCode===municipalityCode)settlements.value=result } catch(err) { if(request===municipalityRequest&&props.address.stateCode===stateCode&&props.address.municipalityCode===municipalityCode)error.value=err.message || 'No fue posible cargar los asentamientos.' } finally { if(request===municipalityRequest)loading.settlements=false } }
function onSettlementChange() { const selected=settlements.value.find((settlement)=>settlement.id===props.address.settlementId); props.address.neighborhood=selected?.name || ''; props.address.postalCode=selected?.postalCode || ''; settlementFilter.value=''; resetStreet() }
async function onPostalCodeInput() { props.address.postalCode=props.address.postalCode.replace(/\D/g,'').slice(0,5); const request=++postalRequest; if(props.address.postalCode.length!==5)return; error.value=''; loading.settlements=true; try { const results=await postalFacade.postalCode(props.address.postalCode); if(request!==postalRequest)return; if(!results.length){error.value='No se encontró este código postal.';return} const first=results[0]; props.address.stateCode=first.stateCode; props.address.state=first.state; municipalities.value=await postalFacade.municipalities(first.stateCode); props.address.municipalityCode=first.municipalityCode; props.address.municipality=first.municipality; settlements.value=results.map((item)=>({id:item.settlementId,name:item.settlement,type:item.settlementType,postalCode:item.postalCode})); props.address.settlementId=results.length===1?first.settlementId:''; props.address.neighborhood=results.length===1?first.settlement:''; resetStreet() } catch(err) { if(request===postalRequest)error.value=err.message || 'No fue posible consultar el código postal.' } finally { if(request===postalRequest)loading.settlements=false } }
function onStreetInput() { if(manualStreet.value)return; clearTimeout(streetTimer); streetMessage.value=''; if(!props.address.stateCode||!props.address.municipalityCode||props.address.street.trim().length<2){streetResults.value=[];return} streetTimer=setTimeout(async()=>{const request=++streetRequest; loading.streets=true; try {const results=await addressFacade.streets(props.address.stateCode,props.address.municipalityCode,props.address.street); if(request===streetRequest){streetResults.value=results; streetMessage.value=results.length?'':'No se encontraron vialidades.'}}catch(err){if(request===streetRequest){streetResults.value=[];streetMessage.value=err.message || 'No fue posible buscar vialidades.'}}finally{if(request===streetRequest)loading.streets=false}},300) }
function selectStreet(street) { props.address.street=street.name; props.address.streetType=street.type; props.address.streetCode=street.id; props.address.streetSource='INEGI'; streetResults.value=[]; streetMessage.value='' }
function toggleManualStreet() { manualStreet.value=!manualStreet.value; props.address.street=''; props.address.streetCode=''; props.address.streetType=''; props.address.streetSource=manualStreet.value?'MANUAL':'INEGI'; streetResults.value=[]; streetMessage.value='' }
</script>
