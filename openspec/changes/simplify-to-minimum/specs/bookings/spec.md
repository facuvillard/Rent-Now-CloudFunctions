## ADDED Requirements

### Requirement: Pago
El dueño SHALL marcar una reserva como pagada o no pagada.

#### Scenario: Marcar pago
- **WHEN** el dueño marca una reserva suya
- **THEN** queda registrada como pagada

## MODIFIED Requirements

### Requirement: Disponibilidad
El sistema SHALL devolver una cantidad finita de turnos dentro del horario del día, con la duración definida en la cancha (60, 90 o 120 minutos).

#### Scenario: Disponibilidad
- **WHEN** el complejo abre de 08:00 a 23:00 y la cancha usa turnos de 60 minutos
- **THEN** devuelve 15 turnos

#### Scenario: Cruce de medianoche
- **WHEN** el complejo abre de 07:00 a 01:00
- **THEN** el último turno de 60 minutos empieza a las 00:00 del día siguiente

#### Scenario: Día cerrado
- **WHEN** el complejo no abre ese día
- **THEN** devuelve una lista vacía

#### Scenario: Cancha de 90 minutos
- **WHEN** se consultan los turnos de una cancha de 90 minutos
- **THEN** cada turno dura 90 minutos y ninguno pasa del cierre

### Requirement: Datos autoritativos
El servidor SHALL calcular importe y duración desde la cancha, y validar que la cancha sea del complejo y el turno esté en horario y en el futuro.

#### Scenario: Datos autoritativos
- **WHEN** un pedido intenta fijar otra duración o importe
- **THEN** valen los de la cancha

#### Scenario: Reserva de mostrador
- **WHEN** el dueño crea una reserva con el nombre de un jugador
- **THEN** queda confirmada a ese nombre

### Requirement: Ciclo de vida
Una reserva SHALL nacer confirmada y solo SHALL poder pasar a cancelada.

#### Scenario: Ciclo de vida
- **WHEN** se intenta cambiar una reserva cancelada
- **THEN** responde 409

#### Scenario: Reserva de la app
- **WHEN** un jugador reserva un turno libre
- **THEN** queda confirmada sin intervención del dueño

### Requirement: Cancelación del cliente
Un CLIENT SHALL cancelar su reserva solo hasta 2 horas antes del turno.

#### Scenario: Cancelación del cliente
- **WHEN** cancela una hora antes del turno
- **THEN** responde 409 y la reserva no cambia

## REMOVED Requirements

### Requirement: Transiciones automáticas
**Reason**: Se saca para dejar solo lo necesario para reservar y ver la agenda.
**Migration**: Los turnos pasados se reconocen por su horario.

### Requirement: Historial y pago
**Reason**: Con dos estados el historial no aporta. El pago pasa a `Pago`.
**Migration**: La fecha y el motivo de cancelación viajan en el correo.

