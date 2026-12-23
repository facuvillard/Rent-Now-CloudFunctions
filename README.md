# Rent Now — API

Java 21, Spring Boot 3.3, PostgreSQL 16. Es la única fuente de datos de rent-now-client-web y rent-now-admin-web.

## Levantar en local

```bash
cp .env.example .env
docker compose --profile dev up -d --build
```

- API: http://localhost:8080/api — salud en `/api/health`
- Correos de desarrollo: http://localhost:8025
- Con `SPRING_PROFILES_ACTIVE=dev` hay tres cuentas de prueba: `admin@`, `owner@` y `client@rentnow.com` (contraseña `password123`). Sin ese perfil no se crea ninguna.

## Tests

Necesitan Docker (Testcontainers) y Java 21.

```bash
mvn test
```

## Contrato

`openapi.json` es el contrato que consumen las webs. Si cambiás un endpoint:

```bash
mvn test -Dopenapi.update=true
```

`mvn test` falla si el archivo quedó desactualizado. Con la API corriendo también está en `/v3/api-docs`.

## Reglas principales

- Todo requiere sesión salvo salud, registro, login, recuperación, contacto y la lectura del catálogo, turnos y valoraciones.
- `OWNER` opera solo sus complejos; `CLIENT` solo sus reservas; `ADMIN` todo.
- Importe, cliente y estado de una reserva los decide el servidor.
- Estados: `CREADA → CONFIRMADA → EN_CURSO → FINALIZADA`, además de `CANCELADA` y `SIN_CONCURRENCIA`.
- Horas locales de `America/Argentina/Cordoba`; los complejos pueden cerrar después de medianoche.

## Producción

1. Respaldar la base. Las migraciones (Flyway) se aplican al arrancar; si hay reservas superpuestas, la migración se detiene y las lista.
2. No activar el perfil `dev`. Definir `DB_PASSWORD`, `JWT_SECRET`, `CORS_ORIGINS`, `PUBLIC_URL`, las URL de las webs, SMTP y `GOOGLE_CLIENT_ID`.
3. **La clave JWT anterior quedó en el historial de git: no reutilizarla.** Si existen las cuentas `@rentnow.com` de prueba en una base real, borrarlas o cambiarles la contraseña.
4. Las fotos viven en el volumen `uploads`: incluirlo en los respaldos.
5. El límite de envíos de formularios es en memoria y por IP de conexión (una sola instancia). Detrás de un proxy de confianza, activar `SERVER_FORWARD_HEADERS_STRATEGY=framework`.
