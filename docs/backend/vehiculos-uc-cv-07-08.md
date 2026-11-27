# Vehículos: consulta y actualización (UC-CV-07 y UC-CV-08)

Revisado contra `VehicleController`, `VehicleFacade`, `VehicleRepository`, `VehicleDtos`, `Vehicle`, `ReceptionOrder` y `AuditFilter` de la rama actual.

## Flujo y contrato

| Caso | Petición | Resultado |
| --- | --- | --- |
| Consultar | `GET /api/vehicles?q=<VIN, placa o ID>` | Lista de fichas; `[]` si no hay coincidencias visibles. |
| Actualizar | `PUT /api/vehicles/{id}` | Ficha actualizada o error de validación/permiso. |

La búsqueda quita espacios y guiones y convierte la entrada a mayúsculas. Compara el valor completo del VIN o la placa normalizados, o el ID. No es una búsqueda parcial. El administrador ve vehículos de todos los talleres; el recepcionista solo ve los de su sucursal. Para una edición por ID ajeno, el servidor devuelve 404. El resto de los roles no puede usar estos flujos.

La actualización acepta `vin`, `plate`, `color`, `mileage`, `serialNumber` y `modelYear`. El servidor valida VIN de 17 caracteres permitidos, placa de 3 a 20 caracteres, serie de 3 a 120, color de 2 a 80, año entre 1886 y el siguiente al actual, kilometraje no negativo y unicidad de VIN y serie. La propiedad, sucursal, modelo, catálogo y estatus no se reciben en el cuerpo ni se modifican.

`ReceptionOrder` guarda `vehicle` y `plate` como texto independiente. La edición de la ficha no escribe en esa tabla, por lo que los datos de órdenes cerradas permanecen como fueron registrados. `AuditFilter` registra actor, método, ruta, estado, IP y hora de la petición. No registra valores anteriores y posteriores de cada campo.

## Estado de verificación

| Se pudo hacer | Pendiente | No se pudo realizar |
| --- | --- | --- |
| Endpoints, validación y filtro de sucursal implementados en código. `./gradlew test --offline --quiet` terminó con código 0. | Comprobar búsqueda, edición y aislamiento con integración HTTP/base de datos; las pruebas existentes no cubren estos endpoints nuevos. | Auditoría detallada por campo; la auditoría existente solo registra metadatos de la petición. |

La primera ejecución de `./gradlew test --quiet` no arrancó por la protección de `~/.gradle`. La ejecución posterior con caché local y permiso del entorno sí terminó correctamente. Ese resultado no demuestra por sí solo el flujo integrado.
