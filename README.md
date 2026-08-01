# ✈️ AirTravel Management System

A full-stack **Air Travel Management System** built with a microservices architecture. The backend is powered by **Spring Boot 3.2.5 / Java 17** and the frontend is an **Angular 20** single-page application with SSR support. Services communicate synchronously through an API Gateway (JWT-secured) and asynchronously via **RabbitMQ**.

---

## Table of Contents

- [Architecture Overview](#architecture-overview)
- [Technology Stack](#technology-stack)
- [Prerequisites](#prerequisites)
- [Project Structure](#project-structure)
- [Configuration](#configuration)
- [Running Locally (Without Docker)](#running-locally-without-docker)
- [API Endpoints Reference](#api-endpoints-reference)
- [Swagger / API Docs](#swagger--api-docs)
- [Database](#database)
- [Message Queue (RabbitMQ)](#message-queue-rabbitmq)
- [Authentication & JWT](#authentication--jwt)
- [Frontend Features](#frontend-features)
- [Running Tests](#running-tests)
- [Common Issues & Troubleshooting](#common-issues--troubleshooting)

---

## Architecture Overview

```
                            ┌─────────────────────────────────┐
                            │       Angular 20 Frontend        │
                            │         (Port 4200)              │
                            └──────────────┬──────────────────┘
                                           │ HTTP (all via gateway)
                            ┌──────────────▼──────────────────┐
                            │         API Gateway              │
                            │  Spring Cloud Gateway (Port 8080)│
                            │  JWT Validation & Route Dispatch │
                            └──┬──────────┬────────┬──────────┘
                               │          │        │
              ┌────────────────▼─┐  ┌─────▼──┐  ┌─▼──────────────┐
              │   Auth Service   │  │ Flight  │  │ Booking Service │
              │   (Port 8081)    │  │ Service │  │  (Port 8083)    │
              │  MySQL DB (auth) │  │ (8082)  │  │ MySQL DB        │
              └──────────────────┘  │ MySQL DB│  │ + PDF tickets   │
                                    └────┬────┘  └──────┬─────────┘
                                         │              │
                                    ┌────▼──────────────▼────┐
                                    │       RabbitMQ          │
                                    │  Async Notifications    │
                                    └─────────────────────────┘
```

**Services at a glance:**

| Service | Port | Database | Description |
|---|---|---|---|
| `api-gateway` | 8080 | — | Single entry point; validates JWT, routes requests |
| `auth-service` | 8081 | `airtravel_auth_db` | Registration, login, JWT issuance & refresh |
| `flight-service` | 8082 | `airtravel_flight_db` | Flights, aircraft, crew, routes management |
| `booking-service` | 8083 | `airtravel_booking_db` | Passenger bookings, notifications, PDF tickets |
| Angular Frontend | 4200 | — | Admin & passenger UI |

---

## Technology Stack

### Backend
- **Java 17**
- **Spring Boot 3.2.5** (Web, Security, Data JPA, Validation, Actuator)
- **Spring Cloud 2023.0.1** (API Gateway, WebFlux)
- **MySQL 8** — primary datastore for all services
- **Flyway** — database migrations (auth-service, booking-service, flight-service)
- **RabbitMQ** — async messaging between flight-service and booking-service
- **JJWT 0.12.3** — JWT token generation and validation
- **SpringDoc OpenAPI 2.2.0** — Swagger UI per service
- **Apache PDFBox 2.0.30** — PDF ticket generation (booking-service)

### Frontend
- **Angular 20** with SSR (`@angular/ssr`)
- **Bootstrap 5.3**
- **jwt-decode 4** — client-side token inspection
- **RxJS 7.8**

---

## Prerequisites

Install the following before running the project:

| Tool | Version | Download |
|---|---|---|
| **Java JDK** | 17+ | https://adoptium.net |
| **Maven** | 3.8+ | https://maven.apache.org (or use `mvnw` wrapper) |
| **Node.js** | 18+ | https://nodejs.org |
| **Angular CLI** | 20 | `npm install -g @angular/cli` |
| **MySQL** | 8.0+ | https://dev.mysql.com/downloads |
| **RabbitMQ** | 3.12+ | https://www.rabbitmq.com/download.html |

> **MySQL Setup**: Make sure MySQL is running on port **3306** with a user `root` / password `root`.
> The databases (`airtravel_auth_db`, `airtravel_flight_db`, `airtravel_booking_db`) are created automatically on first start via `createDatabaseIfNotExist=true`.

> **RabbitMQ Setup**: Default install uses `guest`/`guest` on port **5672** — no extra config needed.

---

## Project Structure

```
notification_v/
├── api-gateway/          # Spring Cloud Gateway — JWT filter, route config
├── auth-service/         # User registration, login, JWT issue/refresh
├── flight-service/       # Flights, Aircraft, Crew, Routes scheduling
├── booking-service/      # Bookings, Passengers, Notifications, PDF tickets
└── angular-frontend/     # Angular 20 SPA (admin + passenger views)
```

Each Spring Boot service follows the same internal layout:

```
<service>/src/main/java/com/airtravel/<service>/
├── config/        # Security, CORS, RabbitMQ, Swagger beans
├── controller/    # REST controllers
├── dto/           # Request / Response DTOs
├── entity/        # JPA entities
├── mapper/        # Entity ↔ DTO mapping
├── repository/    # Spring Data JPA repositories
└── service/       # Business logic
```

---

## Configuration

All configuration lives in `src/main/resources/application.yml` per service. The defaults work out-of-the-box if you have MySQL on `localhost:3306` with `root/root` and RabbitMQ on `localhost:5672` with `guest/guest`.

### Key settings to change for production

**Auth Service** (`auth-service/src/main/resources/application.yml`):
```yaml
jwt:
  secret: <replace-with-a-long-random-secret>   # at least 256-bit
  expiration: 86400000          # access token TTL  (ms) — 24 h
  refresh-expiration: 604800000 # refresh token TTL (ms) — 7 days
```

**Database** (all three business services):
```yaml
spring:
  datasource:
    url: jdbc:mysql://localhost:3306/<db_name>?createDatabaseIfNotExist=true&useSSL=false&allowPublicKeyRetrieval=true
    username: root
    password: root
```

> The JWT secret must be **identical** in `auth-service` and `api-gateway` so the gateway can verify tokens issued by auth-service.
> In `api-gateway/src/main/resources/application.yml` look for the JWT secret property and set it to the same value.

---

## Running Locally (Without Docker)

Start services **in order** — the gateway depends on the other services being reachable on their ports.

### Step 1 — Start MySQL & RabbitMQ
Ensure both are running before starting any Spring Boot service.

### Step 2 — Build all backend services

From the `notification_v/` root (or individually per service using the `mvnw` wrapper):

```bash
# From each service directory, or run per-service:
cd auth-service   && ./mvnw clean package -DskipTests
cd flight-service && ./mvnw clean package -DskipTests
cd booking-service && mvn clean package -DskipTests     # no mvnw here
cd api-gateway    && ./mvnw clean package -DskipTests
```

> On **Windows**, replace `./mvnw` with `mvnw.cmd`.

### Step 3 — Start backend services (separate terminals)

```bash
# Terminal 1 — Auth Service (port 8081)
cd auth-service
java -jar target/auth-service-*.jar

# Terminal 2 — Flight Service (port 8082)
cd flight-service
java -jar target/flight-service-*.jar

# Terminal 3 — Booking Service (port 8083)
cd booking-service
java -jar target/booking-service-*.jar

# Terminal 4 — API Gateway (port 8080) — start LAST
cd api-gateway
java -jar target/api-gateway-*.jar
```

Or use Maven directly without packaging:

```bash
cd auth-service   && ./mvnw spring-boot:run
cd flight-service && ./mvnw spring-boot:run
cd booking-service && mvn spring-boot:run
cd api-gateway    && ./mvnw spring-boot:run
```

### Step 4 — Start the Angular frontend

```bash
cd angular-frontend
npm install
ng serve           # or: npm start
```

Open your browser at **http://localhost:4200**.

### Health checks

Once all services are up, verify with:

```
GET http://localhost:8080/actuator/health   # Gateway
GET http://localhost:8081/actuator/health   # Auth
GET http://localhost:8082/actuator/health   # Flight
GET http://localhost:8083/actuator/health   # Booking
```

---

## API Endpoints Reference

All requests from the frontend go through the **API Gateway on port 8080**. The gateway strips the JWT and forwards a trusted `X-User-*` header downstream.

### Auth — `/api/auth/**` → auth-service (8081)

| Method | Path | Auth | Description |
|---|---|---|---|
| `POST` | `/api/auth/register` | None | Register a new user |
| `POST` | `/api/auth/login` | None | Login, returns `accessToken` + `refreshToken` |
| `POST` | `/api/auth/refresh` | Refresh token | Issue a new access token |
| `POST` | `/api/auth/logout` | Bearer | Invalidate session |
| `GET` | `/api/auth/me` | Bearer | Get current user profile |

### Flights — `/api/flights/**` → flight-service (8082)

| Method | Path | Auth | Description |
|---|---|---|---|
| `GET` | `/api/flights` | Bearer | List / search flights |
| `POST` | `/api/flights` | Bearer (ADMIN) | Create a flight |
| `PUT` | `/api/flights/{id}` | Bearer (ADMIN) | Update flight |
| `DELETE` | `/api/flights/{id}` | Bearer (ADMIN) | Delete flight |

### Aircraft — `/api/aircraft/**` → flight-service (8082)

| Method | Path | Auth | Description |
|---|---|---|---|
| `GET` | `/api/aircraft` | Bearer | List aircraft |
| `POST` | `/api/aircraft` | Bearer (ADMIN) | Add aircraft |
| `PUT` | `/api/aircraft/{id}` | Bearer (ADMIN) | Update aircraft |
| `DELETE` | `/api/aircraft/{id}` | Bearer (ADMIN) | Remove aircraft |

### Crew — `/api/crew/**` → flight-service (8082)

| Method | Path | Auth | Description |
|---|---|---|---|
| `GET` | `/api/crew` | Bearer | List crew members |
| `POST` | `/api/crew` | Bearer (ADMIN) | Add crew member |
| `PUT` | `/api/crew/{id}` | Bearer (ADMIN) | Update crew |
| `DELETE` | `/api/crew/{id}` | Bearer (ADMIN) | Remove crew |

### Routes — `/api/routes/**` → flight-service (8082)

| Method | Path | Auth | Description |
|---|---|---|---|
| `GET` | `/api/routes` | Bearer | List routes |
| `POST` | `/api/routes` | Bearer (ADMIN) | Create route |

### Bookings — `/api/bookings/**` → booking-service (8083)

| Method | Path | Auth | Description |
|---|---|---|---|
| `GET` | `/api/bookings` | Bearer (ADMIN) | List all bookings |
| `POST` | `/api/bookings` | Bearer | Create booking |
| `GET` | `/api/bookings/{id}` | Bearer | Get booking by ID |
| `DELETE` | `/api/bookings/{id}` | Bearer (ADMIN) | Cancel booking |

### Passenger Bookings — `/api/passenger/bookings/**` → booking-service (8083)

| Method | Path | Auth | Description |
|---|---|---|---|
| `GET` | `/api/passenger/bookings` | Bearer | My bookings |
| `POST` | `/api/passenger/bookings` | Bearer | Book a flight |
| `GET` | `/api/passenger/bookings/{id}/ticket` | Bearer | Download PDF ticket |

### Passenger Flights — `/api/passenger/flights/**` → flight-service (8082)

| Method | Path | Auth | Description |
|---|---|---|---|
| `GET` | `/api/passenger/flights` | Bearer | Search available flights |

### Notifications — `/api/notifications/**` → booking-service (8083)

| Method | Path | Auth | Description |
|---|---|---|---|
| `GET` | `/api/notifications` | Bearer | List my notifications |
| `PATCH` | `/api/notifications/{id}/read` | Bearer | Mark as read |

---

## Swagger / API Docs

Each service exposes its own Swagger UI. Access them directly (bypassing the gateway):

| Service | Swagger UI | OpenAPI JSON |
|---|---|---|
| Auth | http://localhost:8081/swagger-ui.html | http://localhost:8081/v3/api-docs |
| Flight | http://localhost:8082/swagger-ui.html | http://localhost:8082/api-docs |
| Booking | http://localhost:8083/swagger-ui.html | http://localhost:8083/api-docs |

---

## Database

Each service manages its own database. Flyway runs migrations automatically on startup.

| Service | Database Name | Migration folder |
|---|---|---|
| auth-service | `airtravel_auth_db` | `src/main/resources/auth-migration/` |
| flight-service | `airtravel_flight_db` | `src/main/resources/db.migration/` |
| booking-service | `airtravel_booking_db` | `src/main/resources/migration/` |

### Migration files

**auth-service**: `V1__initial_schema.sql` — users table, roles  
**flight-service**: `V1_1__Create_manufacturer_seat_configs_table.sql`, `V1_2__Create_core_flight_domain_tables.sql`  
**booking-service**: `V1__initial_schema.sql` — bookings, passengers, notifications  

`spring.jpa.hibernate.ddl-auto: update` is set in all services, so any entity changes not covered by a migration script are applied automatically in development. For production, change this to `validate` and rely solely on Flyway.

---

## Message Queue (RabbitMQ)

Flight-service and booking-service communicate asynchronously via **RabbitMQ**:

- **Flight-service** publishes `NotificationEvent` messages when flight status changes (cancellations, delays, gate changes).
- **Booking-service** consumes these events via `NotificationEventConsumer` and creates in-app notifications for affected passengers.

Default RabbitMQ connection (configured in `application.yml` of both services):

```yaml
spring:
  rabbitmq:
    host: localhost
    port: 5672
    username: guest
    password: guest
```

You can monitor queues via the **RabbitMQ Management UI** at http://localhost:15672 (enable the management plugin: `rabbitmq-plugins enable rabbitmq_management`).

---

## Authentication & JWT

The system uses **stateless JWT** authentication:

1. Client POSTs credentials to `/api/auth/login` → receives `accessToken` (24 h) + `refreshToken` (7 days).
2. Client attaches `Authorization: Bearer <accessToken>` to every subsequent request.
3. The **API Gateway** validates the JWT signature using the shared secret before forwarding to downstream services. Requests with invalid/missing tokens receive `401`.
4. When the access token expires, call `/api/auth/refresh` with the refresh token to get a new access token.

Tokens are stored in `localStorage` under the keys `air-travel-jwt-token` and `air-travel-refresh-token`.

> **Security note**: The default JWT secret in `application.yml` is a development placeholder. Replace it with a strong, randomly generated secret before any production deployment.

---

## Frontend Features

The Angular 20 frontend (`angular-frontend/`) serves two distinct user experiences:

### Admin Panel
- Dashboard with flight statistics
- **Flight management** — CRUD for flights, search & filter
- **Aircraft management** — fleet registry, seat configuration
- **Crew management** — crew members, assignment
- **Route management** — origin/destination routes
- **Booking management** — view and manage all bookings

### Passenger Portal
- **Flight search** — search by route, date, class
- **Booking flow** — seat selection, passenger details, payment
- **My bookings** — view booking history, download PDF tickets
- **Notifications** — real-time in-app notifications for flight updates

### Running in production mode (SSR)

```bash
cd angular-frontend
npm run build           # builds both browser + server bundles
npm run serve:ssr       # starts the Node.js SSR server
```

---

## Running Tests

### Backend unit & integration tests

```bash
# Run tests for a specific service
cd auth-service && ./mvnw test

# Auth-service uses TestContainers (requires Docker) for integration tests.
# To skip integration tests:
cd auth-service && ./mvnw test -Dspring.profiles.active=test
```

The `auth-service` includes a dedicated `application-test.yml` and `flight-service` has `application-test.yml` configured with **H2** in-memory database so tests run without a MySQL instance.

### Frontend tests

```bash
cd angular-frontend
npm test           # runs Karma/Jasmine unit tests
```

---

## Common Issues & Troubleshooting

### `Connection refused` on startup
Make sure **MySQL** (port 3306) and **RabbitMQ** (port 5672) are running before starting any Spring Boot service. Start services in order: auth → flight → booking → gateway.

### `401 Unauthorized` from gateway
- Confirm the `jwt.secret` in `auth-service` and `api-gateway` are **identical**.
- Check the token hasn't expired (default 24 h).
- Ensure you're sending the header as `Authorization: Bearer <token>` (note the space).

### `Access-Control-Allow-Origin` / CORS errors in browser
CORS is configured in the **API Gateway** Java `SecurityConfig` (not in YAML, to avoid duplicate headers). The default allows `http://localhost:4200`. If you run the frontend on a different port, update the allowed origins in `api-gateway/src/main/java/com/airtravel/api_gateway/config/`.

### RabbitMQ `AMQP connection refused`
Ensure RabbitMQ is running and the management plugin is enabled. On Windows, RabbitMQ runs as a Windows Service — check `services.msc`. Default credentials are `guest/guest` and only allow connections from `localhost`.

### Database tables not created / `Table doesn't exist`
The services use `ddl-auto: update` — tables are auto-created on first boot. If you see errors, check the MySQL user has `CREATE`, `ALTER`, and `INDEX` privileges on the target databases.

### Angular `ng serve` — stale build after file changes
If the dev server appears stuck after editing a file, kill and restart `ng serve`. A separate `ng build` can confirm the code compiles correctly before restarting the server.

### Port already in use
Check which process is using a port (Windows):
```powershell
netstat -ano | findstr :<port>
Stop-Process -Id <PID> -Force
```

---

## Environment Summary

| Variable / Setting | Default | Where to change |
|---|---|---|
| MySQL host/port | `localhost:3306` | `application.yml` in each service |
| MySQL username | `root` | `application.yml` in each service |
| MySQL password | `root` | `application.yml` in each service |
| RabbitMQ host/port | `localhost:5672` | `application.yml` — flight & booking service |
| RabbitMQ credentials | `guest/guest` | `application.yml` — flight & booking service |
| JWT secret | `airtravel-secret-key-...` | `auth-service/application.yml` + `api-gateway` |
| Access token TTL | 24 hours | `auth-service/application.yml` — `jwt.expiration` |
| Refresh token TTL | 7 days | `auth-service/application.yml` — `jwt.refresh-expiration` |
| Frontend API base | `http://localhost:8080/api` | `angular-frontend/src/environments/environment.ts` |
