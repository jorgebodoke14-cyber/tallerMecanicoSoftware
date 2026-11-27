import Swal from 'sweetalert2'
import { useUiSettings } from '../composables/useUiSettings'

function themeOptions () {
  const { settings } = useUiSettings()
  const dark = document.documentElement.classList.contains('dark')
  return {
    background: dark ? '#0f172a' : '#ffffff',
    color: dark ? '#e2e8f0' : '#172033',
    showClass: { popup: settings.value.reduceMotion ? '' : 'swal2-show' },
    hideClass: { popup: settings.value.reduceMotion ? '' : 'swal2-hide' }
  }
}

export function toastSuccess (title) {
  return Swal.fire({ ...themeOptions(), toast: true, position: 'top-end', icon: 'success', title, showConfirmButton: false, timer: 3000, timerProgressBar: true })
}

export function toastError (title) {
  return Swal.fire({ ...themeOptions(), toast: true, position: 'top-end', icon: 'error', title, showConfirmButton: false, timer: 4500, timerProgressBar: true })
}

export function confirmAction ({ title, text, confirmButtonText, icon = 'warning' }) {
  return Swal.fire({ ...themeOptions(), title, text, icon, showCancelButton: true, confirmButtonText, cancelButtonText: 'Cancelar', confirmButtonColor: '#0f766e' })
}
