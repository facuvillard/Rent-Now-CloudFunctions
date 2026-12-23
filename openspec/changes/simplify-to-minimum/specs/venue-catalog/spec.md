## MODIFIED Requirements

### Requirement: Catálogo público
El sistema SHALL listar los complejos habilitados y filtrarlos por ciudad y deporte.

#### Scenario: Catálogo público
- **WHEN** se filtra por una ciudad sin complejos habilitados
- **THEN** devuelve una lista vacía

### Requirement: Gestión de complejos
Un OWNER SHALL crear complejos propios, que nacen deshabilitados, y actualizar nombre, teléfono, dirección, horarios y fotos.

#### Scenario: Gestión de complejos
- **WHEN** se actualizan solo los horarios
- **THEN** el resto de los datos y los dueños se conservan

#### Scenario: Alta por usuario
- **WHEN** un OWNER crea un complejo
- **THEN** queda como su dueño y no se publica hasta que un ADMIN lo habilite

### Requirement: Gestión de espacios
Un OWNER SHALL crear y editar canchas con nombre, deporte, precio por hora positivo, duración del turno, estado y fotos.

#### Scenario: Gestión de espacios
- **WHEN** el precio es cero o negativo, o la duración es de 45 minutos
- **THEN** responde 400

## REMOVED Requirements

### Requirement: Clientes del complejo
**Reason**: Se saca para dejar solo lo necesario para reservar y ver la agenda.
**Migration**: La reserva de mostrador guarda nombre y teléfono.

