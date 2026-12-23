# reviews-notifications Specification

## Purpose

Recoge la opinión de quienes jugaron y avisa a usuarios y dueños sobre sus reservas.

## Requirements

### Requirement: Valoraciones verificadas
Un CLIENT SHALL valorar, con puntaje de 1 a 5, solo una reserva propia FINALIZADA y una única vez; el promedio del complejo se recalcula.

#### Scenario: Valoraciones verificadas
- **WHEN** se valora dos veces la misma reserva
- **THEN** la segunda responde 409

### Requirement: Notificaciones propias
El sistema SHALL notificar al dueño las reservas de la app y al cliente los cambios de estado, y permitir marcarlas leídas solo a su destinatario.

#### Scenario: Notificaciones propias
- **WHEN** otro usuario marca leída una notificación ajena
- **THEN** responde 403
