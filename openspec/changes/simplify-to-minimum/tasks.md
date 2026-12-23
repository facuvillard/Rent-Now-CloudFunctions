## 1. Base

- [x] 1.1 Con los PRs de migración mergeados, archivar `harden-and-complete-api` para que existan las specs principales
- [x] 1.2 Confirmar con el usuario que no hay datos en producción que dependan de lo que se quita

## 2. Reservas

- [x] 2.1 Migración `V3` (estados y `turn_minutes`); test con reservas en cada estado anterior
- [x] 2.2 Dos estados, confirmación automática, cancelación hasta 2 h antes; sacar planificador, historial y parámetros; tests
- [x] 2.3 Duración por cancha en disponibilidad y alta, incluida la serie; tests
- [x] 2.4 Correo al dueño por reserva de la app y por cancelación del jugador; test

## 3. Recorte

- [x] 3.1 Sacar reportes, valoraciones y notificaciones con sus tests
- [x] 3.2 Sacar clientes por complejo, pedido de baja, contacto, ayuda y búsqueda por cercanía
- [x] 3.3 Sacar Google, `PUT /me` y el rol en el registro público; test de que no se puede registrar un dueño
- [x] 3.4 Reducir los campos de complejo y cancha en los DTOs

## 4. Cierre

- [x] 4.1 Actualizar variables de entorno, compose, README y datos de prueba
- [x] 4.2 Pasar la suite y publicar el `openapi.json` nuevo
