# API Monetization & Developer Portal

Enterprise-style Java 21 / Spring Boot 3.3 backend for publishing and monetizing APIs. It includes developer self-service, JWT/RBAC security, approval-driven API publishing, API keys, consumer applications, subscription tiers, Redis-backed throttling, Kafka usage ingestion, monthly billing, invoices, analytics, audit logs, and containerized infrastructure.

## Features

- Registration/login, BCrypt, expiring JWTs, and `DEVELOPER`, `API_PROVIDER`, `ADMIN` roles
- Developer profiles and paginated administration
- Searchable/tagged API catalog, versions, publish approval, reject, deprecate, and retire operations
- 256-bit API keys; only a peppered SHA-256 digest is stored; regeneration and revocation
- Consumer applications and Free/Basic/Premium/Enterprise subscriptions
- Plan upgrades/downgrades, period cancellation, quota and per-minute rate decisions
- Redis atomic counters with a safe in-process local fallback
- Idempotent Kafka usage events persisted to PostgreSQL
- Usage-based overage calculation and idempotent monthly invoice generation
- Scheduled monthly invoicing plus admin-triggered generation and payment marking
- Analytics dashboard, audit logging, validation, consistent errors, Swagger UI, and health probes

## Run

Prerequisite: Docker with Compose. The complete stack includes PostgreSQL 16, Redis 7, Kafka, and the application.

```bash
docker compose up --build
```

- API: <http://localhost:8080>
- Swagger UI: <http://localhost:8080/swagger-ui.html>
- OpenAPI JSON: <http://localhost:8080/v3/api-docs>
- Health: <http://localhost:8080/actuator/health>

For a lightweight run without PostgreSQL, Redis, or Kafka:

```bash
./mvnw spring-boot:run -Dspring-boot.run.profiles=local
```

The local profile runs on port 8081, uses H2, persists usage synchronously, and uses an in-memory rate-counter fallback.

## Seed users and data

Compose and the local profile seed four plans, a published Payments API, a demo consumer application, and subscription. Password for all users: `ChangeMe123!`.

| Email | Role |
|---|---|
| `admin@example.com` | ADMIN |
| `provider@example.com` | API_PROVIDER |
| `developer@example.com` | DEVELOPER |

Disable seed data in non-demo environments.

## Main REST resources

| Area | Base path |
|---|---|
| Authentication | `/api/v1/auth` |
| Developers | `/api/v1/developers` |
| Public catalog | `/api/v1/catalog` |
| Provider/admin catalog | `/api/v1/apis`, `/api/v1/admin/apis` |
| API keys | `/api/v1/api-keys` |
| Consumer applications | `/api/v1/applications` |
| Plans/subscriptions | `/api/v1/plans`, `/api/v1/subscriptions` |
| Usage and quota | `/api/v1/usage/events`, `/api/v1/usage/quota/{subscriptionId}/check` |
| Invoices | `/api/v1/invoices`, `/api/v1/admin/billing` |
| Analytics | `/api/v1/analytics/dashboard` |
| Audit | `/api/v1/admin/audit-logs` |

Authenticate with `Authorization: Bearer <accessToken>`. Pagination endpoints accept `page`, `size`, and repeatable `sort` parameters.

Typical workflow:

1. Register/login.
2. Provider creates an API and version, submits it; admin approves it.
3. Developer creates a consumer application and API key.
4. Developer subscribes the application to the published API and selects a plan.
5. A gateway calls the quota-check endpoint before forwarding and sends an idempotent usage event afterward.
6. Kafka consumer stores usage. Monthly billing adds the recurring fee and requests above the included quota.

## Configuration

| Variable | Default |
|---|---|
| `DB_URL` | `jdbc:postgresql://localhost:5432/api_monetization` |
| `DB_USERNAME` / `DB_PASSWORD` | `api_user` / `api_password` |
| `REDIS_HOST` / `REDIS_PORT` | `localhost` / `6379` |
| `KAFKA_BOOTSTRAP_SERVERS` | `localhost:9092` |
| `JWT_SECRET` | development-only value |
| `JWT_EXPIRATION` | `3600s` |
| `API_KEY_PEPPER` | development-only value |
| `USAGE_TOPIC` | `api-usage-events` |
| `INVOICE_CRON` | 01:10 UTC on day 1 monthly |
| `SEED_DATA` | `false` |

Use a secrets manager and rotate all demo secrets in production.

## Database, tests, and deliverables

- Flyway schema: `src/main/resources/db/migration`
- ER diagram: [`docs/ER_DIAGRAM.md`](docs/ER_DIAGRAM.md)
- Live OpenAPI specification: `/v3/api-docs` (downloadable from Swagger UI)
- Unit tests: `./mvnw test`
- Package without infrastructure: `./mvnw clean package`

## Availability and performance design

The application is stateless and can run behind a load balancer with multiple replicas. PostgreSQL is the source of truth, Redis counters avoid database writes in the request path, and Kafka decouples ingestion from persistence. Idempotency keys protect usage and invoices from redelivery/retry. Queries are indexed and list APIs are paginated; Hikari pooling, graceful shutdown, readiness/liveness probes, and Actuator metrics support an under-300-ms standard request target.

For a 99.9% production deployment, use at least two application replicas across zones, managed multi-AZ PostgreSQL with PITR, clustered Redis, a replicated Kafka cluster, TLS, centralized logs/metrics/traces, SLO alerts, autoscaling, circuit breakers, backups, and regular restore/failover tests.
