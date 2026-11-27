# Backend: estabilización del despliegue de prueba

| Estado | Resultado |
| --- | --- |
| Hecho | Se retiraron los valores predeterminados de contraseña MySQL y secreto JWT del perfil general. Las variables deben suministrarse al arrancar; `scripts/taller-dev.sh` carga `.env.local` si existe. La contraseña local expuesta se rotó. |
| Hecho | `POST /api/auth/logout` revoca el token utilizado guardando su hash; el filtro consulta las revocaciones antes de aceptar una petición. La migración SQL está en `backend/migrations/20261127_revoked_jwt.sql`. |
| Verificado | Pruebas Gradle en copia aislada, incluido un test de revocación con token real y repositorio simulado. En Railway se verificó con dos sesiones sintéticas que la revocación afecta a la sesión cerrada y conserva la otra. El usuario de prueba quedó desactivado. |
| Pendiente | Revisar integralmente permisos por rol y sucursal, protección de fotos, historial de secretos, recuperación y funcionamiento con datos reales. Medir consumo y suspensión bajo condiciones Free y probar integración completa. |
| No realizado | Migración de datos privados, catálogos públicos o fotos reales; publicación de los cambios en GitHub; validación final de arquitectura gratuita. |

La comprobación en Railway utilizó un esquema sintético y una conexión TLS verificada a TiDB. La tabla de revocación se creó en ese esquema. Los tests con repositorio simulado no equivalen a pruebas de integración completas.
