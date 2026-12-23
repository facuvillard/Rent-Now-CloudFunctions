# Tasks

## 1. Base de tests y esquema
- [x] 1.1 Agregar Testcontainers y un test de arranque; verificar `mvn test` en verde
- [x] 1.2 Introducir Flyway con `V1` del esquema actual, quitar `ddl-auto: update` y `schema.sql`; verificar arranque sobre base vacía y existente
- [x] 1.3 Mover datos de prueba al perfil `dev` y secretos a variables de entorno; test de que producción sin clave no arranca; documentar variables en README

## 2. Seguridad
- [x] 2.1 DTOs para todas las respuestas; test de que ningún endpoint devuelve hashes ni dueños en el catálogo público
- [x] 2.2 Validación de entradas y manejador único de errores; tests de 400, 401, 403, 404 y 409
- [x] 2.3 Denegar por defecto, reglas por rol y propiedad, CORS configurable; tests por rol para cada endpoint
- [x] 2.4 Registro sin ADMIN, teléfono conservado, error de login genérico y bloqueo de cuentas deshabilitadas; tests

## 3. Disponibilidad y reservas
- [x] 3.1 Reescribir el cálculo de turnos con `Clock` y `LocalDateTime`; tests 08–23, cierre 00:00 y 01:00, día cerrado y 90 minutos, con timeout
- [x] 3.2 Restricción de exclusión y respuesta 409; test concurrente
- [x] 3.3 Importe, duración, cliente y estado calculados en el servidor, incluida la reserva de mostrador; tests
- [x] 3.4 Máquina de estados, plazo de cancelación, `SIN_CONCURRENCIA`, migración de `EN_HORARIO`; tests de cada transición válida e inválida
- [x] 3.5 Proceso automático en hora argentina; test con reloj fijo y JVM en UTC
- [x] 3.6 Historial de estados, pago y turnos fijos atómicos; tests

## 4. Catálogo, valoraciones y usuarios
- [x] 4.1 Actualización parcial de complejos y espacios con los campos nuevos (redes, capacidad, piso, infraestructura) y baja lógica; tests
- [x] 4.2 Clientes del complejo (alta y búsqueda por teléfono) y habilitación por ADMIN; tests
- [x] 4.3 Edición y administración de usuarios y perfil propio; tests
- [x] 4.4 Valoración única sobre reserva finalizada y notificaciones solo del destinatario; tests

## 5. Reemplazo de Firebase
- [x] 5.1 Login con Google verificando el ID token; tests con verificador simulado
- [x] 5.2 Envío de mails con plantillas, contacto y ayuda con límite de frecuencia; verificar en Mailpit
- [x] 5.3 Recuperación de contraseña con enlace de un solo uso; test de reuso y vencimiento
- [x] 5.4 Subida, borrado y servicio de fotos con volumen en `docker-compose.yml`; test de tipo y tamaño

## 6. Reportes, contrato y CI
- [x] 6.1 Endpoints de panel, concurrencia y ranking; tests con datos conocidos
- [x] 6.2 springdoc, `openapi.json` versionado y README actualizado; verificar que incluye todos los endpoints
- [ ] 6.3 GitHub Actions con tests, build de Docker y comparación del contrato; verificar un run verde

## 7. Integración
- [x] 7.1 Levantar `docker compose` desde cero y recorrer registro, alta de complejo, reserva, confirmación y valoración
