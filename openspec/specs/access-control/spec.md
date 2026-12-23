# access-control Specification

## Purpose

Define quién puede leer y modificar cada recurso y qué datos personales se exponen.

## Requirements

### Requirement: Acceso por defecto denegado
El sistema SHALL exigir autenticación salvo en salud, registro, login, recuperación y lectura del catálogo, disponibilidad y valoraciones.

#### Scenario: Acceso por defecto denegado
- **WHEN** un anónimo intenta borrar un complejo o listar usuarios
- **THEN** responde 401 y nada cambia

### Requirement: Propiedad del recurso
Un OWNER SHALL operar solo sobre sus complejos, espacios, reservas y clientes; un CLIENT solo sobre sus reservas, valoraciones y notificaciones.

#### Scenario: Propiedad del recurso
- **WHEN** un OWNER modifica el complejo de otro
- **THEN** responde 403

#### Scenario: Lectura ajena
- **WHEN** un CLIENT pide la reserva o la notificación de otro
- **THEN** responde 403

### Requirement: Administración
Solo un ADMIN SHALL listar, editar, habilitar y eliminar usuarios, y habilitar o deshabilitar complejos.

#### Scenario: Administración
- **WHEN** un OWNER llama una operación administrativa
- **THEN** responde 403

### Requirement: Datos sensibles
Ninguna respuesta SHALL incluir hashes ni tokens internos, y el catálogo público MUST NOT exponer datos personales de dueños o clientes.

#### Scenario: Datos sensibles
- **WHEN** un anónimo pide la lista de complejos
- **THEN** no aparecen usuarios, emails de dueños ni hashes

### Requirement: Orígenes permitidos
El sistema SHALL aceptar peticiones de navegador solo desde orígenes configurados.

#### Scenario: Orígenes permitidos
- **WHEN** un origen no configurado hace una petición
- **THEN** no recibe cabeceras CORS que la habiliten
