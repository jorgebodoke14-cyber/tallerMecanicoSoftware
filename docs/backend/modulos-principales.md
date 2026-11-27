# Módulos principales del backend

## ¿Para qué sirve?

El backend de Taller Mecánico V1 recibe las solicitudes del portal, valida los datos y guarda la información en MySQL. Spring Boot es el programa que expone la API. Un *controller* recibe una petición HTTP y una *facade* coordina las reglas del caso de uso antes de usar los repositorios de base de datos.

## Autenticación y usuarios

`AuthController` publica inicio de sesión, registro de usuarios y recuperación o restablecimiento de contraseña. `AuthService` verifica credenciales con `PasswordEncoder`, evita correos duplicados y asigna la nueva cuenta a la sucursal del actor autenticado.

El registro interno exige los roles `ADMINISTRATOR` o `RECEPTIONIST`; una recepcionista no puede crear una cuenta de administrador. El filtro `JwtAuthenticationFilter` revisa el encabezado `Authorization: Bearer ...` y carga el usuario antes de las rutas protegidas. La configuración de seguridad permite sin sesión solo las rutas públicas de autenticación y después requiere autenticación para las demás rutas.

## Clientes, domicilio y fotografías

`ClientController` recibe clientes en formato multipart y entrega la operación a `ClientFacade`. Esa facade exige una cuenta activa con rol administrador o recepcionista, aplica el alcance de sucursal y evita duplicados por CURP, RFC, correo y teléfono según la regla correspondiente.

`AddressValidationService` confirma que el código postal, estado, municipio y colonia coincidan con los catálogos locales SEPOMEX. Cuando la calle proviene de INEGI, también comprueba su clave y municipio; de otro modo permite captura manual marcada como `MANUAL`.

`PhotoValidator` exige JPG/JPEG, PNG o WEBP, tamaño máximo de 15 MB, extensión compatible, MIME declarado y firma del archivo. `PhotoStorage` permite separar el almacenamiento de la lógica; actualmente `LocalPhotoStorage` genera un UUID y guarda la foto de forma local.

## Archivos principales

| Archivo | ¿Qué hace? |
| --- | --- |
| `backend/src/main/java/com/taller/recepcion/auth/AuthController.java` | Rutas de autenticación y registro interno. |
| `backend/src/main/java/com/taller/recepcion/auth/AuthService.java` | Contraseñas, roles asignables, sucursal y recuperación. |
| `backend/src/main/java/com/taller/recepcion/security/SecurityConfig.java` | Define rutas públicas, JWT, CORS y reglas de autenticación. |
| `backend/src/main/java/com/taller/recepcion/clients/ClientController.java` | Entrada REST para registrar, consultar, editar y cambiar estado de clientes. |
| `backend/src/main/java/com/taller/recepcion/clients/ClientFacade.java` | Validación de cliente, permisos, sucursal, duplicados y estatus. |
| `backend/src/main/java/com/taller/recepcion/address/AddressValidationService.java` | Regla compartida de domicilio SEPOMEX e INEGI. |
| `backend/src/main/java/com/taller/recepcion/photos/PhotoValidator.java` | Validación definitiva de fotografías. |
| `backend/src/main/java/com/taller/recepcion/dashboard/DashboardFacade.java` | Resumen de clientes y talleres de acuerdo con el rol y sucursal. |

## Rutas confirmadas

- `POST /api/auth/login` inicia sesión.
- `POST /api/auth/register` crea un usuario interno autorizado.
- `POST /api/clients` registra un cliente y devuelve `201 Created` cuando se guarda.
- `GET /api/clients` consulta clientes según el alcance autorizado.
- `GET /api/postal/...` consulta estado, municipio, colonia y código postal.
- `GET /api/address/streets` busca vialidades INEGI con estado, municipio y texto.

## Validaciones y permisos

La interfaz puede orientar al usuario, pero Spring Boot aplica la decisión final. El backend rechaza sesiones inactivas, roles insuficientes, sucursales ajenas, datos repetidos y archivos inválidos. Los valores sensibles de configuración se leen desde variables de entorno configurables; este documento no reproduce sus valores.

## ¿Cómo comprobarlo?

Las pruebas existentes están en `backend/src/test/java/com/taller/recepcion/`. Para ejecutarlas: `cd backend && ./gradlew clean test`. Esta guía describe el código inspeccionado; el resultado de ese comando depende del entorno donde se ejecute.
