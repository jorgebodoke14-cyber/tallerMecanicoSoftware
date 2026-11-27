# Estado compartido y Pinia en el frontend

## ¿Para qué sirve?

El portal usa Pinia para dos estados compartidos reales: las preferencias visuales y la sesión activa. Las preferencias incluyen tema claro u oscuro, tamaño del menú lateral y reducción de movimiento. Así, cuando se cambia una preferencia en Configuración, el menú lateral se actualiza sin repetir el estado en cada componente.

## ¿Cómo funciona?

Primero, `frontend/src/main.js` crea la aplicación Vue e instala Pinia con `app.use(createPinia())`. Después, `frontend/src/stores/uiSettings.js` declara `useUiSettingsStore` como una *Setup Store*: usa `reactive` para las preferencias y `computed` para saber si el tema activo es oscuro.

La store aplica las clases CSS al elemento HTML y guarda solamente esas preferencias visuales en `localStorage`. Si el valor guardado no es un objeto JSON válido, inicia con valores seguros por defecto. No guarda contraseñas, JWT, datos de clientes ni roles.

`frontend/src/composables/useUiSettings.js` conserva la interfaz que ya usaban los componentes, pero ahora obtiene los valores desde Pinia mediante `storeToRefs()`. De esta manera no se pierde reactividad al usar la store.

`frontend/src/stores/session.js` recibe el resultado de inicio de sesión y conserva usuario y token únicamente mientras la página esté abierta. `App.vue` inicia o limpia esa sesión, y `services/api.js` obtiene el token actual para el encabezado `Authorization`. Una recarga solicita iniciar sesión otra vez, porque no se escribe el token ni el usuario en almacenamiento persistente.

## Archivos principales

| Archivo | ¿Qué hace? |
| --- | --- |
| `frontend/src/main.js` | Instala Pinia antes de montar Vue. |
| `frontend/src/stores/uiSettings.js` | Fuente única de preferencias visuales compartidas. |
| `frontend/src/stores/session.js` | Sesión temporal compartida entre el flujo de autenticación y las llamadas REST. |
| `frontend/src/composables/useUiSettings.js` | Adaptador reutilizable para componentes existentes. |
| `frontend/src/components/AppShell.vue` | Usa el tamaño del menú lateral y muestra el tema activo. |
| `frontend/src/components/SettingsPanel.vue` | Permite modificar las preferencias compartidas. |
| `frontend/src/App.vue` | Inicia y limpia la sesión Pinia; conserva la navegación local de la pantalla. |

## Comunicación con el backend y seguridad

Las stores no llaman a la API ni sustituyen las facades y repositories. Por ejemplo, `ClientFacade` valida el formulario y usa `ClientRepository`, que finalmente consume los endpoints REST por medio de `apiRequest`.

La autorización continúa en Spring Boot. Aunque la interfaz muestra u oculta opciones según el usuario, el backend vuelve a comprobar roles, sesión y sucursal. Pinia no contiene el token ni decide permisos.

## ¿Cómo comprobarlo?

1. Ejecuta `cd frontend && npm run dev`.
2. Inicia sesión y abre **Configuración**.
3. Cambia el tema o el tamaño del menú. El cambio debe verse también en el encabezado y menú lateral.
4. Recarga la página: solo las preferencias visuales se conservan en este navegador.

## Estado de la revisión

Revisado contra `main.js`, la store, el composable, `AppShell.vue`, `SettingsPanel.vue`, las facades y repositories indicados. El repositorio no incluye un runner de pruebas de frontend; la comprobación automatizada disponible es el build de Vite.
