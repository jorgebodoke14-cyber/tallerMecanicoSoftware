# Consulta y actualización de vehículos (UC-CV-07 y UC-CV-08)

Revisado contra `ClientAdministration.vue`, `VehicleFacade.js`, `VehicleRepository.js` y el contrato de `VehicleController` de la rama actual.

En **Administración de clientes** aparece una búsqueda de vehículo. El usuario escribe un VIN, placa o ID y pulsa **Buscar**. La pantalla muestra las fichas que devuelve el servidor, un mensaje de cero resultados o el error de la petición. La búsqueda del catálogo para asociar vehículos sigue siendo una función distinta.

Cada ficha encontrada ofrece **Editar ficha**. El formulario permite cambiar VIN, placa, año, color, kilometraje y número de serie. La fachada revisa el formato básico antes de enviar `PUT /api/vehicles/{id}`; Spring valida de nuevo los datos y decide los permisos. Tras guardar, la pantalla vuelve a consultar y muestra la ficha actualizada. El estado del formulario es local al componente con Composition API; no se creó una store de Pinia para estos datos temporales.

La búsqueda llama a `GET /api/vehicles?q=...`. El navegador codifica el texto; la normalización definitiva de espacios, guiones y mayúsculas ocurre en el servidor. Los resultados se limitan según el usuario autenticado y su sucursal.

## Estado de verificación

| Se pudo hacer | Pendiente | No se pudo realizar |
| --- | --- | --- |
| Búsqueda, ficha, edición y estados de vacío/error/carga implementados. `npm run build` pasó. | Comprobar manualmente el flujo con API y datos de prueba, teclado y tamaños de pantalla. | No hay prueba automatizada de interacción de esta pantalla en el proyecto; la skill externa Impeccable no está instalada. |

La pantalla informa que las órdenes registradas conservan sus datos; esa regla depende de la estructura del backend y no de un control en Vue.
