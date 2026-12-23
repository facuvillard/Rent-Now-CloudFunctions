# Design

## Context

API Spring Boot 3.3 / Java 21 sin tests, con `permitAll()`, entidades JPA expuestas como JSON, `ddl-auto: update` más `schema.sql`/`data.sql` en cada arranque, horarios como texto JSON y claves de día en español. Las webs todavía usan el modelo en español de Firestore. Ver proposal.md.

## Goals / Non-Goals

**Goals:** API segura y completa como única fuente de datos, con contrato tipado.

**Non-Goals:** migrar datos existentes de Firestore o usuarios de Firebase Auth; cobros online; lista negra de usuarios (la tabla queda sin uso); rol "encargado"; app móvil nativa.

## Decisions

- **Contrato en inglés y el backend manda.** Las webs adoptan los nombres nuevos con tipos generados. Alternativa descartada: capa que traduzca al modelo español; perpetúa la deuda. Los códigos de estado siguen en español y `EN_HORARIO` se migra a `EN_CURSO`.
- **DTOs de entrada y salida** en lugar de entidades. Alternativa descartada: anotaciones `@JsonIgnore`, fáciles de olvidar.
- **Autorización** con reglas por ruta más chequeos de propiedad en la capa de servicio.
- **Google:** el frontend usa Google Identity Services y el backend verifica el ID token. No hace falta un flujo OAuth con redirecciones.
- **Superposiciones:** restricción de exclusión de PostgreSQL (`btree_gist` sobre espacio y rango horario, excluyendo canceladas). Alternativa descartada: bloqueo en aplicación, falla con varias instancias.
- **Tiempo:** un `Clock` inyectado en `America/Argentina/Cordoba`; horarios como fecha-hora local. Los turnos se calculan sobre `LocalDateTime`, nunca `LocalTime`.
- **Duración:** en minutos (60, 90, 120); el precio es por hora y se prorratea.
- **Fotos:** disco en un volumen de Docker detrás de una interfaz de almacenamiento, para poder pasar a S3. Se sirven como URL públicas.
- **Mails:** SMTP configurable con plantillas en el servidor, envío asíncrono posterior al commit. Mailpit en desarrollo.
- **Flyway:** `V1` reproduce el esquema actual con baseline; datos de prueba en una ubicación solo del perfil `dev`.
- **Contrato:** springdoc; `openapi.json` versionado en la raíz y comparado por un test.
- **Tests:** JUnit y Testcontainers con PostgreSQL real; la restricción de exclusión no existe en H2.

## Risks / Trade-offs

- [Rompe las webs actuales] → desplegar los tres cambios juntos.
- [Datos ya superpuestos impiden crear la restricción] → la migración los lista y falla con un mensaje claro.
- [La clave JWT y las credenciales de prueba quedan en el historial de git] → usar claves nuevas y eliminar o cambiar esas cuentas donde existan.
- [Disco local no escala a varias instancias] → la interfaz permite cambiar de almacenamiento.
- [Si hay datos reales en Firebase, se pierden al apagarlo] → no apagar el proyecto `rent-now-13046` sin revisarlo.

## Migration Plan

1. Respaldar la base. 2. Configurar secretos, SMTP, cliente de Google, orígenes y volumen. 3. Desplegar API y ambas webs juntas. 4. Rollback: volver a las imágenes anteriores y restaurar el respaldo.
