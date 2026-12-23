# reporting Specification

## Purpose

Entrega las estadísticas que consultan dueños y administradores.

## Requirements

### Requirement: Panel del complejo
El dueño SHALL consultar, por fecha, reservas concretadas e inconclusas por espacio y según su origen (app o web).

#### Scenario: Panel del complejo
- **WHEN** consulta un complejo ajeno
- **THEN** responde 403

### Requirement: Concurrencia histórica
El dueño SHALL consultar las reservas de su complejo en un rango de fechas, por día, hora y espacio.

#### Scenario: Concurrencia histórica
- **WHEN** el rango no tiene reservas
- **THEN** devuelve totales en cero

### Requirement: Ranking de la plataforma
El administrador SHALL consultar los complejos ordenados por cantidad de reservas en una fecha.

#### Scenario: Ranking de la plataforma
- **WHEN** un OWNER pide el ranking
- **THEN** responde 403
