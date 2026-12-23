## Why

Rent Now tiene mucho más de lo necesario para usarse. Cada función extra es más pantallas, más configuración y más para mantener.

## What Changes

- **BREAKING** Las reservas tienen dos estados: confirmada y cancelada. Las de la app se confirman solas; se elimina el planificador y el historial de estados.
- **BREAKING** Se eliminan reportes, valoraciones, notificaciones en la app, registro de clientes por complejo, contacto, ayuda, pedido de baja, login con Google, búsqueda por cercanía y parámetros de reserva.
- La duración del turno pasa a definirse en cada cancha (60, 90 o 120 minutos).
- El registro público crea solo cuentas de jugador; los dueños los crea el administrador.
- El dueño se entera por correo de las reservas de la app y de las cancelaciones del jugador.

## Capabilities

### New Capabilities

Ninguna.

### Modified Capabilities

- `bookings`, `venue-catalog`, `authentication`, `access-control`, `media-and-email`, `reporting`, `reviews-notifications`

## Impact

Cambia el contrato: `openapi.json` de las dos webs. Va antes que sus cambios `simplify-to-minimum` y después de mergear los PRs de migración.
