# Proposal

## Why

La API que reemplazó a las Cloud Functions está completamente abierta, expone hashes de contraseñas, tiene el cálculo de turnos en bucle infinito y no cubre varias funciones que las dos webs todavía necesitan de Firebase. No puede publicarse en este estado.

## What Changes

- **BREAKING** Autenticación obligatoria y autorización por rol y por propiedad del recurso; el registro público no permite `ADMIN`.
- **BREAKING** Las respuestas usan DTOs; nunca salen hashes ni datos personales de terceros.
- **BREAKING** El precio, el cliente y el estado inicial de una reserva los decide el servidor; las transiciones de estado se validan.
- Secretos fuera del repositorio, sin usuarios de prueba fuera del perfil de desarrollo.
- Disponibilidad corregida (incluye horarios que cruzan medianoche), sin reservas superpuestas y en hora argentina.
- Reemplazo de Firebase: login con Google, recuperación de contraseña, subida de fotos y envío de mails.
- Funciones que faltan: edición de usuarios, clientes de un complejo, habilitación de complejos, historial de estados, pago, inasistencia, turnos fijos y reportes.
- Contrato OpenAPI publicado, migraciones versionadas, tests y CI.

## Capabilities

### New Capabilities
- `authentication`: registro, sesión, Google y recuperación de contraseña.
- `access-control`: permisos por rol y propiedad, y privacidad de datos.
- `venue-catalog`: complejos, espacios y clientes de un complejo.
- `bookings`: disponibilidad, creación, ciclo de vida y turnos fijos.
- `reviews-notifications`: valoraciones y notificaciones.
- `media-and-email`: fotos y correos.
- `reporting`: estadísticas de complejos y de la plataforma.
- `platform-operations`: contrato de API, configuración, datos y errores.

### Modified Capabilities

Ninguna: el repositorio no tenía specs.

## Impact

Todo `src/main`, esquema de PostgreSQL, Docker y CI. Dependencias nuevas: Flyway, Spring Mail, springdoc-openapi, verificador de tokens de Google, Testcontainers. Los cambios `migrate-client-app-to-api` (rent-now-client-web) y `migrate-admin-web-to-api` (rent-now-admin-web) dependen de este y deben desplegarse junto con él.
