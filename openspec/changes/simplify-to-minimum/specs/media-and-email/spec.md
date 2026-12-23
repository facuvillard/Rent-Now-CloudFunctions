## MODIFIED Requirements

### Requirement: Correos transaccionales
El sistema SHALL enviar los correos de confirmación, cancelación y recuperación, y avisar al dueño de las reservas de la app y de las cancelaciones del jugador.

#### Scenario: Correos transaccionales
- **WHEN** falla el envío al reservar
- **THEN** la reserva se mantiene y el error queda registrado

#### Scenario: Reserva de la app
- **WHEN** un jugador reserva
- **THEN** reciben correo el jugador y el dueño

## REMOVED Requirements

### Requirement: Destinatario y contenido controlados
**Reason**: Se sacan los formularios de contacto y ayuda.
**Migration**: El contacto se hace por WhatsApp.

