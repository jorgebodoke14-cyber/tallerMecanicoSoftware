# Despliegue de prueba en Railway

## Estado de la continuación — 27 de noviembre de 2026

La URL pública `https://taller-frontend-production-ecfe432c.up.railway.app/` sirve un entorno **de prueba**, no una instalación terminada para uso con información real. Railway aloja frontend, backend y bucket privado; TiDB Starter aloja el esquema sintético `taller_pruebas`. La arquitectura definitiva y su viabilidad económica siguen sin decidirse. Las secciones inferiores conservan observaciones históricas; cuando hablen en presente, esta sección tiene prioridad.

| Área | Evidencia y estado |
| --- | --- |
| Respaldo | Copia cifrada AES-256 en `~/.local/share/taller-v1-respaldos/mysql-20261126.sql.gz.gpg`, permisos `0600`. El contenido descifrado produjo el mismo SHA-256 que el respaldo comprimido previamente restaurado en un MySQL aislado. No se ha hecho una segunda restauración desde el archivo cifrado ni un respaldo de fotografías. Se conserva el original temporal. |
| Secretos | La contraseña local MySQL activa que estaba en el historial público se rotó y se comprobó que la antigua ya no funciona. La aplicación ahora exige `DB_PASSWORD` y `JWT_SECRET` mediante entorno. Los valores publicados siguen en el historial: no se reescribió ni cambió la visibilidad del repositorio. Falta clasificar los demás valores históricos. |
| Cierre de sesión | El backend guarda el hash del token revocado en `revoked_jwt`. Se aplicó la tabla en TiDB de prueba. En la URL pública, dos tokens independientes accedieron con HTTP 200; el cierre devolvió 204, el token cerrado recibió 403 y la segunda sesión continuó con 200. La cuenta sintética se desactivó, su clave de arranque se vació y su archivo temporal se eliminó. |
| Despliegue de prueba | El frontend actualizado alcanzó `SUCCESS` con ID `77c82698-a80d-4476-ade6-14df7da12eda`; la página devolvió HTTP 200 y `/api/clients` sin sesión devolvió 403. El backend reinició correctamente tras deshabilitar la cuenta temporal, despliegue `87541ec1-e373-43d0-93ef-5012c90d9695`. Ambas cargas proceden de copias locales, no de commits. |
| Dependencias | Se actualizaron versiones compatibles del lockfile; `npm ci --ignore-scripts`, compilación y `npm audit --omit=dev` pasaron en una copia aislada, con cero vulnerabilidades reportadas. No se usó `--force`. |
| Datos públicos | Las cinco tablas de catálogos tienen columnas, tipos, nulabilidad, collations, índices y relaciones coincidentes en la comparación de metadatos. No se importaron registros: faltan revisar cuotas y condiciones aplicables, consultas y estrategia recuperable. |
| Capacidad | El backend se observó alrededor de 450–474 MB en muestras posteriores al ajuste de Java; no es una prueba bajo límite estricto ni garantiza margen suficiente. La suspensión efectiva no se comprobó. En funcionamiento continuo, 474 MB equivalen aproximadamente a USD 4.74/mes solo de memoria según la tarifa consultada; es una estimación, no gasto observado. Railway sigue en periodo de prueba y no se ha demostrado que el uso permanente quepa en Free. |
| Versionado | Los despliegues de prueba se prepararon desde copias locales; no están vinculados a un commit de GitHub. No se hizo push. La revisión completa de los seis commits y cambios locales sigue pendiente. |

Inventario local parcial de `backend/data/client-photos`: 23 archivos, 1.374.309 bytes; las 20 claves distintas referenciadas por clientes tienen archivo y tres archivos no aparecen entre esas referencias. Doce archivos son copias adicionales por contenido SHA-256; no se detectaron errores de lectura ni enlaces simbólicos en ese directorio. No se han inspeccionado en detalle los archivos de `backend/data/vehicles`, ni se han clasificado personas, formatos o referencias adicionales. No se eliminó ningún archivo.

Conteos del origen local: `postal_states` 32; `postal_municipalities` 2.458; `postal_settlements` 145.420; `inegi_localities` 294.287; `inegi_streets` 2.636.471. Las mismas cinco tablas tenían cero filas en TiDB al compararlas. Los registros no se han migrado.

Pendientes antes de operar: verificar restauración directa desde el respaldo cifrado y las fotos; completar seguridad y pruebas por rol y sucursal; medir cuotas y suspensión real; decidir backend sostenible; importar catálogos por lotes recuperables; inventariar y proteger datos personales; solicitar autorización específica antes de transferirlos; revisar historial y desplegar desde código versionado; probar fotos y flujos integrales; preparar acceso administrativo sin contraseñas predeterminadas. No se estableció una cuenta de demostración permanente.

## Registro histórico de la auditoría

Estado: **despliegue pendiente**. Esta revisión describe el repositorio local, no una instalación operativa en Railway. Fecha: 26 de noviembre de 2026.

## Continuación: arquitectura distribuida

La arquitectura prioritaria en evaluación usa Railway para frontend, backend y bucket privado, y TiDB Cloud Starter compatible con MySQL para datos. Render Free es la alternativa para backend únicamente si las mediciones demuestran que Railway no es viable. Todavía no hay servicios desplegados ni se ha seleccionado definitivamente una arquitectura con evidencia de consumo.

- MySQL 9.7.2 está activo en el contenedor `mysql-spring`. Una consulta de metadatos mostró aproximadamente 623.28 MiB de datos y 855.59 MiB de índices. Hay tablas de clientes y usuarios; no se han transferido datos.
- Una consulta agregada posterior contó 20 clientes, siete usuarios, dos talleres y 2.636.471 calles en la base local. Los conteos no determinan si cada registro es real o de prueba. La información de clientes y usuarios requiere clasificación y autorización específica antes de transmitirse.
- Se generó un respaldo transaccional comprimido en `/tmp/taller-backup-3snj09lv/mysql.sql.gz` (161.814.042 bytes, permisos `0600`); `gzip -t` pasó. La restauración en MySQL aislado terminó con código 0: se observaron 14 tablas y nueve claves foráneas; no se compararon exhaustivamente todos los registros con el origen. El contenedor de prueba se eliminó. El respaldo contiene datos sensibles, no está cifrado y reside en almacenamiento temporal; no sustituye un respaldo duradero protegido.
- Se creó una copia cifrada con GnuPG AES-256 en `~/.local/share/taller-v1-respaldos/mysql-20261126.sql.gz.gpg`, permisos `0600`. El descifrado se verificó mediante SHA-256 contra el mismo archivo que ya fue restaurado en MySQL aislado; no se ejecutó una segunda restauración independiente desde el archivo cifrado. La frase la estableció el usuario y no se guardó en el repositorio. El original temporal permanece intacto.
- Las 14 tablas usan `utf8mb4_0900_ai_ci` y tienen nueve claves foráneas. Se deben probar cotejamiento, búsquedas, unicidad, claves foráneas y consultas de importación en TiDB antes de cualquier migración. El tamaño en TiDB puede ser diferente.
- [TiDB Starter](https://docs.pingcap.com/tidbcloud/select-cluster-tier/) publica 5 GiB de almacenamiento por filas y 50 millones de unidades de solicitud mensuales para cada instancia gratuita MySQL elegible. Al llegar a la cuota restringe conexiones; falta medir la carga real.
- [Railway Buckets](https://docs.railway.com/storage-buckets) son privados y compatibles con S3; su documentación señala que aún no admiten cifrado del lado del servidor ni versionado. [La facturación](https://docs.railway.com/storage-buckets/billing) indica que el tráfico desde servicios hacia el bucket usa red pública y puede consumir crédito de salida. Hay que resolver protección y recuperación de fotos antes de cargar datos privados.
- Se preparó un frontend con Caddy, un proxy `/api` y puerto dinámico; build de imagen, configuración y prueba local con backend simulado correctos. Falta probar Railway y HTTPS reales.
- El adaptador S3 y el perfil `cloud` están preparados. Las pruebas de Gradle pasaron en una copia temporal, incluidas las pruebas locales nuevas de almacenamiento y rollback. Siguen pendientes integración con bucket y TLS, migración segura y limpieza de fotos sustituidas. El perfil exige variables y usa validación de esquema por defecto; no se ha comprobado contra TiDB. No aplicar sobre datos reales sin respaldo y verificación.
- `npm audit --omit=dev` informó dos vulnerabilidades de severidad alta en `vite` y `source-map-js`; revisar y corregir antes de publicar. Vite forma parte del proceso de compilación; no se ha evaluado la explotabilidad en el servidor estático de producción.
- Railway CLI 5.76.0 se instaló temporalmente en `/tmp/taller-railway-cli` y quedó autenticada. La API indica `HOBBY` junto con `isTrialing=true`, 30 días de prueba, $5 de crédito, ningún método de pago predeterminado y $0 de uso en la consulta inicial; `HOBBY` por sí solo no demuestra una suscripción pagada. Se creó el proyecto `Taller-V1`, el bucket privado `taller-fotos` en `iad` y los servicios `taller-backend` y `taller-frontend`, con despliegues de prueba. La viabilidad debe evaluarse con los límites del plan Free permanente, no solo con la prueba.
- Se creó y activó `taller-v1-pruebas` en TiDB Starter, compatible con MySQL, con límite de gasto $0/mes y sin tarjeta. Con una consulta de prueba sintética, TiDB aceptó `utf8mb4_0900_ai_ci` y trató `á` y `a` como iguales. No se han importado datos. La conexión JDBC con TLS y el resto de pruebas de compatibilidad están pendientes.
- Se creó el esquema vacío `taller_pruebas`. En Railway se configuraron las referencias del bucket y los parámetros no secretos para ese esquema, además de una clave JWT generada para el entorno. La contraseña de TiDB debe introducirse directamente en Railway. El dominio asignado al frontend es `https://taller-frontend-production-ecfe432c.up.railway.app`, pero aún no sirve una aplicación.
- El migrador local de fotos conserva las claves y los originales, comprueba el formato y compara SHA-256; rechaza conflictos y enlaces. Las pruebas sintéticas del backend pasaron en una copia temporal. No se ejecutó contra datos reales ni coteja automáticamente las referencias de la base; antes de una migración real es necesario inventariar referencias, detener escrituras, validar respaldos y obtener autorización para transferir datos personales.
- El [diagrama propuesto](../diagrams/distribuido-propuesto/arquitectura.html) identifica los servicios vacíos y las conexiones previstas. Archify completó sus validaciones automáticas; no es evidencia de que el despliegue funcione.
- Los Dockerfile del frontend y backend se construyeron localmente. Los servicios desplegados son versiones de prueba; los cambios locales posteriores requieren una nueva construcción para incorporarse.

### Prueba desplegada con datos sintéticos

Se desplegaron copias de prueba desde archivos locales seleccionados, no desde GitHub. El frontend responde en `https://taller-frontend-production-ecfe432c.up.railway.app/`; Railway verificó el certificado y devolvió HTTP 200. La pantalla de acceso se observó en navegador. Una petición a `/api/clients` sin sesión devolvió 403 a través del proxy privado. El backend arrancó, estableció conexión JDBC con TLS configurado para verificar identidad y creó 14 tablas en el esquema vacío de TiDB; después volvió a arrancar con `CLOUD_DDL_MODE=validate`.

La consulta a `information_schema.referential_constraints` devolvió nueve claves foráneas en el esquema sintético, la misma cantidad observada en MySQL. Una prueba separada de padre e hijo rechazó insertar una referencia inexistente; las tablas sintéticas se eliminaron. Falta comparar las definiciones concretas y probar los flujos reales antes de migrar.

Una cuenta sintética accedió por `/api/auth/login` y `/api/auth/me` con HTTP 200. Se desactivó después y se vació la contraseña de arranque. El cierre de sesión de la aplicación actual limpia el token en el navegador; no se observó un mecanismo de revocación inmediata del token en el servidor. Se requiere evaluar esta limitación antes de usar el sistema con información real.

El migrador copió una imagen sintética al bucket, verificó SHA-256 y la segunda ejecución reconoció el mismo objeto sin sobrescribirlo. La imagen sintética se eliminó después. Esto no sustituye una prueba de carga de fotos desde la aplicación ni la migración de archivos reales.

Doce consultas sin sesión, con tres simultáneas, devolvieron 403. Se añadió un endpoint de vida en `/actuator/health`, que no comprueba dependencias; Railway lo configuró como healthcheck y el despliegue alcanzó `SUCCESS`. Los dos servicios tienen la opción de suspensión activada en sus despliegues, y el pool del backend se configuró para liberar conexiones inactivas después de diez minutos. La suspensión y el despertar reales siguen sin comprobarse: la opción activada no prueba que el servicio duerma.

En una muestra inicial Railway mostró para el backend un pico de 542 MB, superior al máximo de 0.5 GB de Free. Se probó `JAVA_TOOL_OPTIONS=-XX:MaxRAM=512m -XX:MaxRAMPercentage=45`: arrancó, pero una muestra estable posterior rondó 474 MB. Durante el solapamiento del redespliegue la métrica de servicio llegó a 935 MB; no demuestra el consumo de un solo proceso. Falta una prueba con límite real de Free, carga y suspensión, así que no se puede garantizar viabilidad mensual. Frontend: pico observado ~34 MB. La consulta de uso mostraba $0, sujeto al retraso y redondeo del proveedor. No se debe extrapolar la media de una ventana que incluye tiempo sin servicio.

Una consulta posterior mostró aproximadamente $0.0021 de uso y el mismo importe en el campo de factura de Railway; hay crédito de prueba y no se verificó un cargo a un método de pago. Las cifras pueden actualizarse con retraso. A ~474 MB constantes, solo la memoria del backend equivaldría aproximadamente a $4.74 por mes según la tarifa publicada de $10/GB-mes, antes de CPU y otros consumos: esta es una estimación hipotética de funcionamiento continuo, no un gasto observado ni una proyección de uso real. La suspensión efectiva es decisiva para saber si cabe en el crédito de $1 de Free.

El entorno está en prueba y no contiene catálogos ni datos operativos migrados. Quedan pendientes credenciales de usuarios reales, autorización expresa para información privada, revisión completa de seguridad, persistencia y recuperación de fotos, compatibilidad de consultas y claves TiDB, despliegue desde GitHub, pruebas integrales y evaluación de la alternativa Render si no se demuestra que Railway Free soporta la carga.

## Evidencia

| Área | Resultado |
| --- | --- |
| Frontend | Vue 3, Vite y Pinia; compilación correcta a `/tmp/taller-frontend-baseline`. Utiliza `/api` y necesita servidor estático y proxy de producción. La sesión está en memoria y se pierde al recargar. |
| Backend | Spring Boot 3.5.6, Gradle, toolchain Java 26 y `release` 25; MySQL y puerto local 8082. `./gradlew test --offline --no-daemon` terminó correctamente en una copia temporal. No se encontró Actuator instalado. |
| Datos | MySQL no respondió en el socket local, por lo que no se conocen tamaño, versión ni integridad. `backend/data` ocupa 27 MB en disco; incluye almacenamiento local usado para fotos. No se examinó ni transfirió su contenido privado. |
| GitHub | Repositorio público `jorgebodoke14-cyber/tallerMecanicoSoftware`; el `main` remoto consultado está en `cedb072` y el local está seis commits por delante, con cambios adicionales sin confirmar. |
| Railway | CLI instalada temporalmente y autenticada; espacio en periodo de prueba. El proyecto tiene frontend y backend de prueba desplegados y un bucket privado sin fotos reales. |

## Límites publicados de Railway Free

Según [Railway Free Plan](https://docs.railway.com/pricing/free-plan), el plan gratuito permite un proyecto, hasta tres servicios, 0.5 GB de RAM por servicio, un volumen de 0.5 GB, red privada y $1 mensual de recursos. Los servicios pueden suspenderse por inactividad y se detienen si se agota el crédito. El uso real debe medirse; el crédito de prueba tiene condiciones diferentes. Los límites son una fotografía de la documentación consultada y deben verificarse antes del despliegue.

## Bloqueos y precauciones

- La base y las fotos requieren persistencia; no se ha diseñado ni validado una solución que cumpla el límite de un volumen sin pérdida de funciones. Railway también documenta un bucket, pero integrarlo requiere cambios y una evaluación de privacidad y costo.
- La configuración en `origin/main` contiene valores predeterminados sensibles y el repositorio es público. Revisar si fueron usados y rotarlos por canales seguros; no se ha demostrado que estén activos. Quitarlos del código actual no los elimina del historial. No colocar secretos en archivos de ejemplo, historial ni registros; la auditoría histórica exhaustiva sigue pendiente.
- La importación INEGI puede borrar filas por estado antes de recargar. No ejecutarla sobre datos existentes sin respaldo comprobado y un procedimiento seguro.
- Hibernate usa `ddl-auto=update`; no se encontró Flyway ni Liquibase. Las migraciones y restauración necesitan una estrategia y prueba independientes.
- La disponibilidad de MySQL y sus catálogos, el espacio total, el consumo y la viabilidad del crédito mensual están sin medir.
- Faltan pruebas integrales de permisos, persistencia tras redespliegue, arranque en frío, conexión GitHub y continuidad dentro del plan Free permanente. La autenticación básica y HTTPS se verificaron con una cuenta sintética, después desactivada.

## Respaldo y recuperación

Antes de transferir datos, identificar la instancia y clasificar la información, generar un respaldo consistente de MySQL y de las fotos, comprobar restauración en un entorno aislado y medir datos e índices. Solicitar autorización antes de transferir información personal real. El procedimiento específico y la recuperación siguen pendientes hasta identificar la instancia y su configuración; no se ha creado ningún respaldo en esta auditoría.

En la continuación sí se generó y restauró la copia temporal indicada arriba. Para una copia duradera, guardar por separado el volcado MySQL y las fotos originales en una ubicación privada cifrada, conservar las credenciales de cifrado por un canal diferente y verificar periódicamente la restauración. El volcado probado usa una instantánea para tablas InnoDB y presupone que no hubo cambios de esquema simultáneos. Antes de una restauración real, detener escrituras, comprobar destino y espacio, restaurar en una instancia aislada, comparar tablas, claves, conteos y fotografías, y solo entonces planear el cambio de destino. No restaurar sobre la base operativa sin autorización y respaldo previo. La prueba local no cubrió la restauración de fotografías ni una recuperación de TiDB.

## Siguientes pasos

Completar las pruebas de compatibilidad y seguridad de TiDB y del almacenamiento, medir suspensión y consumo dentro de Free y revisar la información que se transferiría. No compartir credenciales en el chat. Antes de sincronizar con GitHub, revisar el historial y separar los cambios autorizados de los cambios locales existentes. La URL pública sirve un entorno sintético de prueba; no es una instalación de producción validada.
