# platform-operations Specification

## Purpose

Fija el contrato de la API y las condiciones para desplegarla y evolucionarla con seguridad.

## Requirements

### Requirement: Contrato publicado
El sistema SHALL publicar un documento OpenAPI de todos los endpoints y sus modelos.

#### Scenario: Contrato publicado
- **WHEN** cambia un endpoint sin actualizar el contrato versionado
- **THEN** los tests fallan

### Requirement: Validación y errores
Las entradas inválidas SHALL responder con códigos 4xx y un formato de error único, sin detalles internos.

#### Scenario: Validación y errores
- **WHEN** falta un campo obligatorio
- **THEN** responde 400 indicando el campo

### Requirement: Secretos y datos de prueba
El sistema MUST tomar secretos del entorno y crear cuentas de prueba solo en el perfil de desarrollo.

#### Scenario: Secretos y datos de prueba
- **WHEN** arranca en producción sin clave de firma
- **THEN** no inicia y explica qué falta

### Requirement: Esquema versionado
Los cambios de esquema SHALL aplicarse con migraciones versionadas sin perder datos.

#### Scenario: Esquema versionado
- **WHEN** arranca sobre una base existente
- **THEN** aplica solo las migraciones pendientes
