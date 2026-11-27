# Frontend: estabilización del despliegue de prueba

| Estado | Resultado |
| --- | --- |
| Hecho | El cierre de sesión solicita al backend revocar el token y limpia la sesión local cuando se confirma el cierre o la sesión ya no es válida. Si la solicitud falla, muestra un aviso. |
| Hecho | El lockfile se actualizó a versiones compatibles para corregir avisos de dependencias, sin utilizar `npm audit fix --force`. |
| Verificado | Instalación limpia, compilación y auditoría de dependencias de producción en una copia aislada; la auditoría reportó cero vulnerabilidades. La prueba pública del contrato de revocación se realizó mediante API, no mediante interacción completa en la interfaz. |
| Verificado | La actualización de prueba alcanzó `SUCCESS` en Railway; la página pública respondió HTTP 200 y la API protegida HTTP 403 sin sesión. |
| Pendiente | Validar en navegador el inicio y cierre de sesión del frontend actualizado y probar roles, módulos, domicilios y fotografías con información sintética. Confirmar el despliegue versionado desde GitHub. |
| No realizado | Uso de clientes, fotografías o credenciales reales en la nube; publicación de la rama o validación de producción. |

La URL pública corresponde a un entorno de prueba; no debe considerarse un sistema listo para datos reales. Véase `docs/deployment/RAILWAY.md` para el estado conjunto.
