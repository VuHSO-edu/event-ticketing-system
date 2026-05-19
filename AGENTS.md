# AGENTS.md

## Port map (from application.yaml — NOT the README)

| Service | Port |
|---|---|
| eureka_service | 8761 |
| gateway_service | 8888 |
| user_service | 8081 |
| event_catalog_service | 8082 |
| booking_service | 8083 |
| recommendation_service | 8084 |
| notification_service | 8085 |
| frontend (Vite) | 3000 |
| Kafka-UI (docker) | 8080 |

## Architecture

- Multi-module Maven project: Spring Boot 3.2.5, Java 17, Spring Cloud 2023.0.2
- Parent POM: `hus.vuhso:event-ticketing-system-parent`
- **8 modules declared** in parent POM: gateway, booking, eureka, event_catalog, user, recommendation, notification, `library/vuhso-common`
- Every service has its own `./mvnw` wrapper; the **root has no `mvnw`** — use system `mvn` from root or per-service `./mvnw` from service dirs

## Infrastructure (docker compose)

`docker compose up -d` brings up:
- PostgreSQL (ets_database, port 5432, db=ets, user=admin, pass=admin123)
- Eureka (ets_eureka, port 8761)
- Zookeeper (port 2181) + Kafka (ports 9092 internal, 9093 external)
- Redis (port 6379)
- Kafka-UI (port 8080)
- All business services (gateway, user, event, booking, recommendation, notification) + frontend

## Startup order (local without full docker compose)

1. **Infrastructure**: `docker compose up -d database_server eureka_service` (at minimum)
2. **Eureka must be running before any other service** (they register at startup)
3. **Gateway first among business services** — handles JWT auth and route dispatch
4. Then any order for the remaining services
5. Frontend: `cd frontend/event_ticket && npm install && npm run dev`

## Build commands

```bash
# Full build from root (no root mvnw — use system mvn)
mvn clean install -DskipTests -f pom.xml

# Single service (from service directory, uses its own mvnw wrapper)
./mvnw clean package -DskipTests

# Run a single service (default profile)
./mvnw spring-boot:run

# Run booking_service with local profile (overrides Docker-oriented defaults)
./mvnw spring-boot:run -Dspring-boot.run.profiles=local

# Run gateway_service with Docker profile (resolves service hostnames for containers)
./mvnw spring-boot:run -Dspring-boot.run.profiles=docker

# Full build + Docker images (PowerShell convenience script)
.\build-all.ps1 -SkipTests
```

Each service uses `<relativePath>../pom.xml</relativePath>` so building from root resolves the parent POM.

## Gateway routing & auth

- Gateway is the **single entry point** at `localhost:8888`
- Route prefixes: `/user/v1/...`, `/event/v1/...`, `/booking/v1/...` (NOT `/api/v1/` as README states)
- Routes are defined **programmatically** in `RouteConfig.java` (not in `application.yaml`); backend URIs come from `app.services.*` properties
- `spring.cloud.gateway.discovery.locator.enabled` is `false` — Eureka-based auto-routing is off
- JWT auth is handled by `JwtAuthenticationFilter` (a `GlobalFilter` in `gateway_service/security/`)
- After auth, gateway injects `X-User-Id`, `X-Username`, `X-Role` headers to downstream services
- Public paths (no auth required):
  `/user/v1/auth/register`, `/user/v1/auth/login`, `/user/v1/auth/refresh`, `/user/v1/auth/verify-email`,
  `/user/v1/files`, `/event/v1/files`, `/api-docs`, `/swagger-ui`, `/actuator`
  Public-path matching uses `startsWith(pattern + "/")` — **sub-paths of public paths are also public**
  (e.g., `/user/v1/files/upload` inherits the public flag from `/user/v1/files`)
- CORS allows `http://localhost:3000` and `http://localhost:5173`
- Frontend Vite proxies `/user/v1`, `/event/v1`, `/booking/v1` to `localhost:8888`

## Frontend

- **React 19 + TypeScript** (NOT Vue.js as README says)
- Vite dev server on port **3000** with proxy to gateway at 8888
- State management: Zustand, routing: React Router v7, i18n: i18next, charts: Recharts
- Lint: `npm run lint` (ESLint)
- Build: `npm run build` (tsc -b && vite build)

## Testing quirks

- `notification_service` and `recommendation_service` tests use **H2 in-memory DB** (not PostgreSQL) and exclude Kafka, Eureka, and Redis auto-configuration in test `application.yaml`
- Other services (user, event, booking) have no test-specific `application.yaml` — their tests likely need PostgreSQL or are minimal
- JWT secret is hardcoded in `application.yaml` (not env-var-driven); gateway and user_service must share the same secret
- All services register with Eureka on startup — tests that don't exclude it may fail without a running Eureka instance

## Key dependencies (from parent POM)

- Springdoc OpenAPI 2.3.0 (Swagger UI at each service)
- MapStruct 1.5.5.Final (bean mapping)
- jjwt 0.12.3 (JWT handling in gateway + user service)
- Lombok (annotation processing required — ensure IDE annotation processing is enabled)
- Booking service additionally: Spring Kafka, Spring Data Redis, Redisson 3.27.2 (distributed locks), Resilience4j 2.2.0 (circuit breaker), Micrometer + Prometheus

## Kafka topics (created by booking_service)

- `booking-requests` / `booking-requests.DLQ` / `booking-statuses` / `booking-events`
- Booking service produces, notification service consumes

## Shared library

- `library/vuhso-common`: shared utilities, exceptions, constants, MapStruct — included in parent POM modules
