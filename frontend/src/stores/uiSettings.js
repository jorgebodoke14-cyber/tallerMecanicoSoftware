import { computed, reactive, watch } from 'vue'
import { defineStore } from 'pinia'

const STORAGE_KEY = 'taller-ui-settings'

function readSavedSettings () {
  try {
    return JSON.parse(localStorage.getItem(STORAGE_KEY) || '{}')
  } catch {
    return {}
  }
}

/**
 * Shared, non-sensitive visual preferences for the current browser.
 * Authentication, roles and tokens deliberately remain outside this store.
 */
export const useUiSettingsStore = defineStore('uiSettings', () => {
  const saved = readSavedSettings()
  const settings = reactive({
    theme: ['system', 'light', 'dark'].includes(saved.theme) ? saved.theme : 'system',
    sidebar: ['expanded', 'compact'].includes(saved.sidebar) ? saved.sidebar : 'expanded',
    reduceMotion: Boolean(saved.reduceMotion)
  })
  const media = window.matchMedia('(prefers-color-scheme: dark)')
  const isDark = computed(() => settings.theme === 'dark' || (settings.theme === 'system' && media.matches))

  function applySettings () {
    document.documentElement.classList.toggle('dark', isDark.value)
    document.documentElement.classList.toggle('reduce-motion', settings.reduceMotion)
    localStorage.setItem(STORAGE_KEY, JSON.stringify(settings))
  }

  watch(settings, applySettings, { deep: true, immediate: true })
  media.addEventListener?.('change', () => {
    if (settings.theme === 'system') applySettings()
  })

  return { settings, isDark }
})
