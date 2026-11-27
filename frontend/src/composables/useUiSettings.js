import { storeToRefs } from 'pinia'
import { useUiSettingsStore } from '../stores/uiSettings'

/** Compatibility composable for existing components; the source of truth is Pinia. */
export function useUiSettings () {
  return storeToRefs(useUiSettingsStore())
}
