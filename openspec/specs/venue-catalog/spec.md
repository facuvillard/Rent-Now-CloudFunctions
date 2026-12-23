# venue-catalog Specification

## Purpose

Administra los complejos deportivos, sus espacios y los clientes que cada complejo registra.

## Requirements

### Requirement: Catálogo público
El sistema SHALL listar y filtrar complejos habilitados por provincia, ciudad, deporte y cercanía.

#### Scenario: Catálogo público
- **WHEN** no hay complejos dentro del radio buscado
- **THEN** devuelve una lista vacía

### Requirement: Gestión de complejos
Un OWNER SHALL crear complejos propios y actualizar parcialmente datos, ubicación, horarios, redes, fotos y parámetros de reserva.

#### Scenario: Gestión de complejos
- **WHEN** se actualizan solo los horarios
- **THEN** el resto de los datos y los dueños se conservan

#### Scenario: Alta por usuario
- **WHEN** un OWNER crea un complejo
- **THEN** queda como su dueño y no puede fijar valoración promedio ni habilitación

### Requirement: Gestión de espacios
Un OWNER SHALL crear y editar espacios con nombre, deporte, precio positivo, capacidad, tipo de piso, infraestructura, estado y fotos.

#### Scenario: Gestión de espacios
- **WHEN** el precio es cero o negativo
- **THEN** responde 400

### Requirement: Baja sin perder historial
La baja de un complejo o espacio SHALL ocultarlo sin borrar sus reservas ni valoraciones.

#### Scenario: Baja sin perder historial
- **WHEN** se da de baja un espacio con reservas pasadas
- **THEN** las reservas siguen consultables y no se admiten nuevas

### Requirement: Clientes del complejo
El sistema SHALL permitir al dueño registrar clientes de su complejo y buscarlos por teléfono.

#### Scenario: Clientes del complejo
- **WHEN** se busca un teléfono ya registrado
- **THEN** devuelve los datos de ese cliente
