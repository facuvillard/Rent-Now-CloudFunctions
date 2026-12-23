# bookings Specification

## Purpose

Calcula la disponibilidad y gobierna el ciclo de vida de las reservas.

## Requirements

### Requirement: Disponibilidad
El sistema SHALL devolver una cantidad finita de turnos dentro del horario del día para la duración pedida (1, 1.5 o 2 horas).

#### Scenario: Disponibilidad
- **WHEN** el complejo abre de 08:00 a 23:00 y se piden turnos de 1 hora
- **THEN** devuelve 15 turnos

#### Scenario: Cruce de medianoche
- **WHEN** el complejo abre de 07:00 a 01:00
- **THEN** el último turno de 1 hora empieza a las 00:00 del día siguiente

#### Scenario: Día cerrado
- **WHEN** el complejo no abre ese día
- **THEN** devuelve una lista vacía

### Requirement: Sin superposiciones
El sistema MUST impedir dos reservas activas del mismo espacio con horarios superpuestos, incluso con peticiones simultáneas.

#### Scenario: Sin superposiciones
- **WHEN** dos peticiones piden a la vez el mismo turno
- **THEN** una se crea y la otra responde 409

### Requirement: Datos autoritativos
El servidor SHALL calcular importe, duración y estado inicial, y validar que el espacio sea del complejo y el turno esté en horario y en el futuro.

#### Scenario: Datos autoritativos
- **WHEN** un cliente envía un importe propio
- **THEN** se ignora y se usa el precio del espacio

#### Scenario: Reserva de mostrador
- **WHEN** el dueño crea una reserva a nombre de un cliente
- **THEN** queda CONFIRMADA y atribuida a ese cliente

### Requirement: Ciclo de vida
Las transiciones SHALL ser CREADA a CONFIRMADA o CANCELADA; CONFIRMADA a EN_CURSO, CANCELADA o SIN_CONCURRENCIA; EN_CURSO a FINALIZADA o SIN_CONCURRENCIA. Solo el dueño confirma o marca inasistencia.

#### Scenario: Ciclo de vida
- **WHEN** se intenta pasar de FINALIZADA a CONFIRMADA
- **THEN** responde 409

### Requirement: Cancelación del cliente
Un CLIENT SHALL cancelar su reserva solo antes del plazo definido por el complejo, o 2 horas si no hay plazo.

#### Scenario: Cancelación del cliente
- **WHEN** cancela fuera de plazo
- **THEN** responde 409 y la reserva no cambia

### Requirement: Transiciones automáticas
El sistema SHALL iniciar y finalizar turnos, y cancelar las reservas sin confirmar una hora antes, usando la hora de Argentina.

#### Scenario: Transiciones automáticas
- **WHEN** el servidor corre en UTC
- **THEN** un turno de las 20:00 argentinas inicia a las 20:00 argentinas

### Requirement: Historial y pago
Cada reserva SHALL exponer su historial de estados con fecha y motivo, y el dueño SHALL registrar el pago.

#### Scenario: Historial y pago
- **WHEN** el cliente consulta una reserva cancelada
- **THEN** ve la fecha y el motivo de cancelación

### Requirement: Turnos fijos
El dueño SHALL crear un turno semanal repetido con fecha de fin.

#### Scenario: Turnos fijos
- **WHEN** una de las semanas está ocupada
- **THEN** no se crea ninguna y se informan las fechas en conflicto
