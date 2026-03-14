# Claims API

A production-ready Spring Boot REST API for managing insurance claims, featuring:

- **CRUD operations** on Claims
- **RBAC** (Role-Based Access Control) via JWT + Spring Security
- **Structured logging** with Logback (rolling files)
- **Actuator** endpoints with custom health indicator and info contributor
- **Prometheus** metrics scraping
- **Grafana** dashboard (auto-provisioned, zero config)
- **Docker** multi-stage build + Docker Compose stack

---

## Technology Stack

| Layer | Technology |
|---|---|
| Framework | Spring Boot 3.2 |
| Server | Embedded Tomcat |
| Security | Spring Security + JWT (jjwt 0.11) |
| Persistence | Spring Data JPA + H2 (in-memory) |
| Metrics | Micrometer + Prometheus |
| Dashboards | Grafana (auto-provisioned) |
| Logging | Logback (rolling files) |
| Monitoring | Spring Boot Actuator |
| Build | Maven 3.9 (via Docker image) |
| Runtime | Java 17 (Eclipse Temurin) |
| Tracing | Micrometer Tracing + Brave + Zipkin |
| Container | Docker (multi-stage) + Docker Compose |

---

## Project Structure

```
claims-api/
├── src/main/java/com/example/claims/
│   ├── ClaimsApiApplication.java
│   ├── config/
│   │   ├── SecurityConfig.java          # RBAC + JWT filter chain
│   │   ├── DataInitializer.java         # Seed users & sample claims
│   │   ├── ClaimsHealthIndicator.java   # Custom actuator health
│   │   └── ClaimsInfoContributor.java   # Custom actuator info
│   ├── controller/
│   │   ├── AuthController.java          # Login + register
│   │   └── ClaimController.java         # CRUD endpoints
│   ├── dto/
│   │   ├── ApiResponse.java
│   │   ├── AuthDto.java
│   │   └── ClaimDto.java
│   ├── entity/
│   │   ├── AppUser.java
│   │   └── Claim.java
│   ├── exception/
│   │   ├── GlobalExceptionHandler.java
│   │   └── ResourceNotFoundException.java
│   ├── repository/
│   │   ├── ClaimRepository.java
│   │   └── UserRepository.java
│   ├── security/
│   │   ├── JwtAuthFilter.java
│   │   ├── JwtUtil.java
│   │   └── UserDetailsServiceImpl.java
│   ├── service/
│   │   ├── AuthService.java
│   │   └── ClaimService.java
│   └── tracing/
│       └── RequestLoggingFilter.java    # Per-request method/status/duration log
├── src/main/resources/
│   ├── application.yml
│   └── logback-spring.xml
├── src/test/java/com/example/claims/
│   └── ClaimServiceTest.java
├── docker/
│   ├── prometheus.yml                   # Prometheus scrape config
│   └── grafana/
│       └── provisioning/
│           ├── datasources/
│           │   └── prometheus.yml       # Auto-wires Prometheus datasource
│           └── dashboards/
│               ├── dashboard.yml        # Dashboard loader config
│               └── claims-dashboard.json # 8-panel claims dashboard
├── Dockerfile
├── docker-compose.yml
└── .dockerignore
```

---

## Roles & Permissions (RBAC)

| Role | GET claims | POST claim | PUT/PATCH claim | DELETE claim | Actuator |
|---|---|---|---|---|---|
| `USER` | ✅ | ✅ | ❌ | ❌ | ❌ |
| `ADJUSTER` | ✅ | ✅ | ✅ | ❌ | ❌ |
| `ADMIN` | ✅ | ✅ | ✅ | ✅ | ✅ |

All `/actuator/**` endpoints are public (no auth required) to allow Prometheus scraping.

### Seeded Users

| Username | Password | Role |
|---|---|---|
| `admin` | `admin123` | ADMIN, ADJUSTER, USER |
| `adjuster` | `adjuster123` | ADJUSTER, USER |
| `user` | `user123` | USER |

---

## Prerequisites

- Docker & Docker Compose

That's it. Maven and Java are handled inside the Docker build — nothing to install locally.

---

## Running with Docker Compose

```bash
# Build and start all services
docker compose up --build

# Stop all services
docker compose down

# Rebuild claims-api only (after code changes)
docker compose up --build claims-api

# View logs
docker compose logs -f claims-api
```

### Service URLs

| Service | URL | Credentials |
|---|---|---|
| Claims API | http://localhost:8080/api | JWT (see below) |
| H2 Console | http://localhost:8080/api/h2-console | sa / password |
| Prometheus | http://localhost:9090 | — |
| Grafana | http://localhost:3000 | admin / admin123 |
| Zipkin | http://localhost:9411 | — |

---

## Grafana Dashboard

The Claims API dashboard is **auto-provisioned** — no manual setup needed. Open Grafana at `http://localhost:3000`, go to **Dashboards → Claims → Claims API Dashboard** and you'll see:

- HTTP Request Rate
- Error Rate (4xx/5xx)
- Avg Response Time (ms)
- JVM Memory Used
- CPU Usage
- Live Threads
- Uptime
- Open File Descriptors

Prometheus datasource is also auto-configured pointing to `http://prometheus:9090`.

---

## Quick Start: Login & Make Requests

### 1. Login and set Token

```bash
TOKEN=$(curl -s -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{"username":"admin","password":"admin123"}' | jq -r '.data.token')
echo "Token set: $TOKEN"
```

### 2. List Claims

```bash

curl -s http://localhost:8080/api/claims \
  -H "Authorization: Bearer $TOKEN" | jq .
```

### 3. Create a Claim

```bash
curl -s -X POST http://localhost:8080/api/claims \
  -H "Authorization: Bearer $TOKEN" \
  -H "Content-Type: application/json" \
  -d '{
    "title": "Roof Damage",
    "description": "Storm damage to roof tiles",
    "amount": 8500.00,
    "claimantName": "Alice Brown",
    "claimantEmail": "alice@example.com",
    "policyNumber": "POL-100-2024"
  }' | jq .
```

### 4. Update Status (ADJUSTER/ADMIN)

```bash
curl -s -X PATCH "http://localhost:8080/api/claims/1/status?status=APPROVED" \
  -H "Authorization: Bearer $TOKEN" | jq .
```

### 5. Delete Claim (ADMIN only)

```bash
curl -s -X DELETE http://localhost:8080/api/claims/1 \
  -H "Authorization: Bearer $TOKEN" | jq .
```

---

## API Endpoints

### Authentication

| Method | Path | Auth | Description |
|---|---|---|---|
| POST | `/api/auth/login` | Public | Obtain JWT token |
| POST | `/api/auth/register` | Public | Register new user |

### Claims

| Method | Path | Min Role | Description |
|---|---|---|---|
| GET | `/api/claims` | USER | List all claims (paginated, filterable) |
| GET | `/api/claims/{id}` | USER | Get claim by ID |
| POST | `/api/claims` | USER | Create new claim |
| PUT | `/api/claims/{id}` | ADJUSTER | Full update of a claim |
| PATCH | `/api/claims/{id}/status` | ADJUSTER | Update claim status only |
| DELETE | `/api/claims/{id}` | ADMIN | Delete a claim |

#### Query Parameters for `GET /api/claims`

| Param | Type | Description |
|---|---|---|
| `status` | enum | `SUBMITTED`, `UNDER_REVIEW`, `APPROVED`, `REJECTED`, `CLOSED` |
| `claimantEmail` | string | Filter by claimant email |
| `page` | int | Page number (default 0) |
| `size` | int | Page size (default 10) |
| `sortBy` | string | Sort field (default `createdAt`) |

### Actuator

| Path | Description |
|---|---|
| `/api/actuator/health` | Health status |
| `/api/actuator/info` | App info |
| `/api/actuator/metrics` | All metrics |
| `/api/actuator/prometheus` | Prometheus scrape endpoint |
| `/api/actuator/loggers` | Read/change log levels at runtime |
| `/api/actuator/threaddump` | JVM thread dump |

---

## Logging

Logs are written to:

- **Console** — with timestamps and log levels
- **`logs/claims-api.log`** — rolling, max 10MB per file, 7-day retention

Change log levels at runtime without restarting:

```bash
curl -s -X POST http://localhost:8080/api/actuator/loggers/com.example.claims \
  -H "Content-Type: application/json" \
  -d '{"configuredLevel":"DEBUG"}'
```

---

## Tracing

Every request is traced end-to-end via Micrometer Brave. The trace ID is:

- Injected into all log lines via MDC (`[traceId=abc123]`)
- Sent to Zipkin automatically
- Viewable in Zipkin UI at `http://localhost:9411`

Sampling is set to **100%** in development. Reduce in production:
```yaml
management:
  tracing:
    sampling:
      probability: 0.1  # 10% in prod
```

---

## Configuration Reference

Key properties in `application.yml`:

| Property | Default | Description |
|---|---|---|
| `server.port` | `8080` | Tomcat port |
| `jwt.expiration` | `86400000` | Token TTL (24h in ms) |
| `jwt.secret` | (hex string) | HS256 signing key — **change in production** |
| `ZIPKIN_URL` | `http://localhost:9411/...` | Overridable via env var in Docker |

---

## Production Checklist

- [ ] Replace H2 with PostgreSQL / MySQL
- [ ] Set `jwt.secret` via environment variable (never commit to source control)
- [ ] Set `spring.jpa.show-sql: false`
- [ ] Restrict actuator endpoints to internal network only
- [ ] Enable HTTPS / TLS termination
- [ ] Use Docker secrets or Vault for credentials
- [ ] Set Grafana admin password via environment variable

---

## License

MIT
