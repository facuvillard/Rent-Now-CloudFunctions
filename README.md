# Rent-Now Backend (Spring Boot & PostgreSQL)

Modern REST API backend for the **Rent-Now** ecosystem, built with **Java 21**, **Spring Boot 3.3**, and **PostgreSQL 16**.

---

## 🚀 Features

- **Language & Framework**: Java 21 with Spring Boot 3.3.
- **Database**: PostgreSQL 16 (Relational DB with UUID primary keys and PostGIS/Haversine geospatial queries).
- **Authentication**: Stateless JWT Authentication with BCrypt password hashing.
- **Role-Based Access**: Multi-role security (`ADMIN`, `OWNER`, `CLIENT`).
- **Business Logic**:
  - Complex directory with Haversine formula nearby search (`/api/complexes/nearby`).
  - Automated slot availability and collision detection (`/api/spaces/complex/{id}/slots`).
  - Booking lifecycle management with automated `@Scheduled` state transition workers.
  - Review and rating recalculation per complex.
  - Notification management for complex owners and clients.
- **Containerization**: Multi-stage `Dockerfile` and `docker-compose.yml` for PostgreSQL and the API.

---

## 📐 Architecture & Entities

- **`User`**: Authentication, profile, contact info, and roles.
- **`Complex`**: Sports venues, operating hours (`schedules`), geo-coordinates, photos, and policies.
- **`Space`**: Pitches and courts (Fútbol 5, Fútbol 7, Pádel, Tennis, etc.) with hourly pricing.
- **`Booking`**: Reservations linked to client, space, and complex with collision validation.
- **`BookingStatusHistory`**: Complete audit trail of reservation status transitions (`CREADA`, `CONFIRMADA`, `EN_HORARIO`, `EN_CURSO`, `FINALIZADA`, `CANCELADA`).
- **`Review`**: Athlete star ratings and text feedback with auto-computed average ratings.
- **`Notification`**: Real-time user and owner alerts.

---

## 🛠️ Quick Start with Docker (Recommended)

Run PostgreSQL and the Spring Boot API together:

```bash
docker compose up -d --build
```

- **API Base URL**: `http://localhost:8080/api`
- **Healthcheck**: `http://localhost:8080/api/health`
- **PostgreSQL**: `localhost:5432` (`db: rentnow`, `user: postgres`, `pass: postgres`)

### Seed Credentials
- **Admin**: `admin@rentnow.com` / `password123`
- **Complex Owner**: `owner@rentnow.com` / `password123`
- **Client**: `client@rentnow.com` / `password123`

---

## 💻 Local Development with Maven

Ensure **Java 21** and a local **PostgreSQL** instance are running:

```bash
# Build production jar
mvn clean package -DskipTests

# Run the application
mvn spring-boot:run
```

---

## 📡 Key REST Endpoints

### Authentication
- `POST /api/auth/register`: Register user (Owner or Client)
- `POST /api/auth/login`: Authenticate and receive JWT token
- `GET /api/auth/me`: Get current authenticated user profile

### Complexes
- `GET /api/complexes`: List all enabled complexes
- `GET /api/complexes/nearby?lat={lat}&lng={lng}&radius={meters}`: Find complexes within radius
- `GET /api/complexes/{id}`: Complex details
- `POST /api/complexes`: Create complex (Owner/Admin)
- `PUT /api/complexes/{id}`: Update complex

### Spaces & Pitches
- `GET /api/spaces/complex/{complexId}`: List spaces for a complex
- `GET /api/spaces/complex/{complexId}/types`: List sports categories
- `GET /api/spaces/complex/{complexId}/slots?date=YYYY-MM-DD&durationHours=1`: Available booking slots
- `POST /api/spaces`: Create space
- `PUT /api/spaces/{id}`: Update space

### Bookings
- `POST /api/bookings`: Create booking (with anti-collision check)
- `GET /api/bookings/my-bookings`: Athlete booking history
- `GET /api/bookings/complex/{complexId}`: Complex reservations
- `GET /api/bookings/complex/{complexId}/date?date=YYYY-MM-DD`: Day schedule bookings
- `PATCH /api/bookings/{id}/status`: Update booking state (`CONFIRMADA`, `CANCELADA`, etc.)

### Reviews & Ratings
- `GET /api/reviews/complex/{complexId}`: Read complex reviews
- `POST /api/reviews`: Submit review and update venue average rating

### Notifications
- `GET /api/notifications`: Get user notifications
- `PATCH /api/notifications/{id}/read`: Mark notification as read
