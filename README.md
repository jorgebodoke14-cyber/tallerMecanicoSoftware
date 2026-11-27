# Portal de gestion de ordenes de recepcion

Aplicacion full stack para un taller mecanico:

- `frontend/`: Vue + Vite + Tailwind CSS.
- `backend/`: Spring Boot REST API con seguridad JWT, BCrypt, roles, auditoria y MySQL.

## Frontend

```bash
cd frontend
npm install
npm run dev
```

## Backend

Requiere Java 26 y Gradle o Gradle Wrapper.

```bash
cd backend
SERVER_PORT=8082 ./gradlew bootRun
```

Variables de entorno utiles:

```bash
DB_HOST=localhost
DB_PORT=3306
DB_NAME=springdb
DB_USER=spring
DB_PASSWORD=<configurado-localmente>
JWT_SECRET=change-this-secret-with-at-least-64-characters-for-production
```

La API expone autenticacion, registro, recuperacion de contrasena, usuarios y ordenes de recepcion.

## Catalogo postal SEPOMEX

El registro de clientes usa un catalogo local MySQL de SEPOMEX para seleccionar Estado, Municipio, Colonia y Codigo Postal. El catalogo no se descarga ni se importa al iniciar la aplicacion. Consulta el procedimiento de carga y actualizacion en [docs/sepomex-catalog.md](docs/sepomex-catalog.md).

## Catalogo postal y domicilios

El domicilio permite iniciar por codigo postal o por la cascada de SEPOMEX. Las vialidades se cargan de forma explicita desde INEGI hacia MySQL, por lo que el uso diario no depende de Internet. La carga nacional actual contiene 294,287 localidades y 2,636,471 vialidades. Consulta [Fase03_domicilios.md](Fase03_domicilios.md).

# Taller Mecánico — Portal de recepción

## Administración de clientes por taller

La aplicación permite a Administrador y Secretaria registrar y administrar clientes con aislamiento por taller. El Administrador puede crear talleres, consultar todos los clientes, moverlos y suspenderlos; Secretaria solo opera los clientes de su propio taller. El listado usa paginación server-side de hasta 10 registros y ordenamiento por nombre.

La especificación funcional y técnica se encuentra en [Fase04_administracion-clientes.md](Fase04_administracion-clientes.md).

## Estatus y vehículos

Los estatus de clientes y vehículos se administran mediante un catálogo dinámico. La administración de clientes permite actualización sin cambiar Taller, suspensión controlada y asociación de vehículos con NIV validado y catálogo vehicular local. Para actualizar el catálogo oficial de manera explícita, ejecuta `./scripts/import-vehicle-catalog.sh`; el proceso no se ejecuta al iniciar servicios. Consulta [Fase06_estatus-vehiculos.md](Fase06_estatus-vehiculos.md).

## Dashboard y navegación

La aplicación autenticada incluye dashboard por rol, sidebar responsive, navegación por módulos y preferencias locales de tema Sistema/Claro/Oscuro. El Administrador inicial se crea solo mediante variables de entorno de bootstrap, sin contraseñas versionadas. Consulta [Fase05_dashboard-administracion.md](Fase05_dashboard-administracion.md).

## Arranque local

```bash
./scripts/taller-dev.sh start
./scripts/taller-dev.sh status
./scripts/taller-dev.sh stop
```

## Fase 07: operacion y domicilios de taller

Clientes y Talleres comparten el mismo formulario inteligente de domicilio con catalogos locales SEPOMEX e INEGI. El Administrador puede reactivar clientes suspendidos y las acciones operativas importantes se confirman con notificaciones consistentes. La guia funcional, el script opcional de datos demo por API y el diagrama se documentan en [Fase07_integracion-operativa.md](Fase07_integracion-operativa.md).
