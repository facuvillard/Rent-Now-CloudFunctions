# media-and-email Specification

## Purpose

Guarda las fotos y envía los correos que antes resolvía Firebase.

## Requirements

### Requirement: Subida de fotos
Usuarios dueños SHALL subir imágenes JPEG, PNG o WebP de hasta 5 MB para sus complejos y espacios, accesibles por URL y eliminables.

#### Scenario: Subida de fotos
- **WHEN** se sube un archivo que no es una imagen admitida
- **THEN** responde 400 y no se guarda

### Requirement: Correos transaccionales
El sistema SHALL enviar por sí mismo los correos de confirmación y cancelación, solicitud de baja de complejo, contacto, ayuda y recuperación.

#### Scenario: Correos transaccionales
- **WHEN** falla el envío al confirmar una reserva
- **THEN** la confirmación se mantiene y el error queda registrado

### Requirement: Destinatario y contenido controlados
Los formularios de contacto y ayuda MUST NOT permitir elegir destinatario ni HTML arbitrario, y SHALL limitar la frecuencia de envío.

#### Scenario: Destinatario y contenido controlados
- **WHEN** un anónimo envía muchos mensajes seguidos
- **THEN** recibe 429
