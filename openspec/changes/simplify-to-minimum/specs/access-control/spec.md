## MODIFIED Requirements

### Requirement: Acceso por defecto denegado
El sistema SHALL exigir autenticación salvo en salud, registro, login, recuperación, catálogo y disponibilidad.

#### Scenario: Acceso por defecto denegado
- **WHEN** un anónimo intenta borrar un complejo o listar usuarios
- **THEN** responde 401 y nada cambia

### Requirement: Propiedad del recurso
Un OWNER SHALL operar solo sobre sus complejos, canchas y reservas; un CLIENT solo sobre sus reservas.

#### Scenario: Propiedad del recurso
- **WHEN** un dueño modifica un complejo de otro
- **THEN** responde 403

#### Scenario: Lectura ajena
- **WHEN** un CLIENT pide la reserva de otro
- **THEN** responde 403


