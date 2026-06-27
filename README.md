# dash.in

Dashin(g) is an open source URL shortener built for developers.

It pairs a fast, cache-backed redirect path with a full dashboard for managing
links, analytics, custom domains, and billing — designed to scale from a
single-instance prototype to a multi-tenant SaaS.

## Status

Early build-out. **Phase 0** (Flyway schema + core shorten/redirect), the
**Phase 1** service split with Redis caching, and Redis-backed rate limiting
have landed. The codebase is a Gradle multi-module Kotlin/Spring Boot project:

| Module | What it is |
|---|---|
| `common` | Shared JPA entity, repository, Redis `LinkCache`, Bucket4j rate limiter, config |
| `redirect-service` | `GET /{key}` only — Redis read-through + negative cache, per-IP rate limit |
| `api-service` | Link CRUD (`/api/links`), owns Flyway migrations, evicts cache on mutations, rate-limits creation |

Run the stack locally with `docker compose up --build` (after
`./gradlew :api-service:bootJar :redirect-service:bootJar`); run the tests —
which spin up Postgres + Redis via Testcontainers — with `./gradlew test`.
See [Roadmap](#roadmap) for what's still in flight.

## Architecture

The system is split into two independently deployable services with opposite
scaling profiles:

| Service | Role | Scaling profile |
|---|---|---|
| **Redirect service** | Handles `GET /{key}` only. Stateless, cache-heavy, latency-critical. | Scale wide, many small instances |
| **API / dashboard service** | Auth, link CRUD, analytics queries, billing, custom-domain management. | Scale modestly |

Both services share the same Postgres database (with separately tuned
connection pools). Redirects never block on a database write — click logging
is fire-and-forget into a queue/buffer, enriched and persisted off the hot
path.

### Redirect hot path

1. Look up the key in Redis (`u:{key}`).
2. On a cache miss, fall back to Postgres (respecting `is_active` /
   `expires_at`), then populate Redis with a 6h TTL.
3. Cache negative lookups too (short TTL), so floods of requests for
   nonexistent keys don't hammer the database.
4. Publish the click event asynchronously, then issue a `302` (not `301`, so
   repeat clicks keep counting) to the long URL.

## Data model

- `app_user` — accounts, with `plan_tier` (`free` / `pro` / `team`) and a
  nullable `password_hash` for future SSO-only accounts.
- `link` — short key → long URL, optionally owned by a user, optionally
  scoped to a `custom_domain`.
- `click_event` — high-volume click log (IP hashed, never stored raw),
  partitioned by month at scale.
- `custom_domain` — per-user branded domains with DNS verification and
  on-demand TLS.
- `api_key` — hashed programmatic access tokens, scoped per user.

## Plan gating

| Feature | Free | Pro | Team |
|---|---|---|---|
| Links | limited | unlimited | unlimited |
| Custom domains | ✗ | ✓ | ✓ |
| Analytics retention | 7 days | unlimited | unlimited |
| API rate limit | low | high | high |
| Team seats / SSO | ✗ | ✗ | ✓ |
| QR codes | basic | dynamic | dynamic |

## Tech stack

- **Backend:** Java / Spring Boot, Spring Security (JWT)
- **Database:** PostgreSQL (Flyway migrations, `citext`)
- **Cache:** Redis (read-through cache + Bucket4j rate limiting)
- **TLS / ingress:** Caddy with on-demand TLS for verified custom domains
- **Billing:** Stripe
- **Deployment:** Azure Container Apps, Azure Database for PostgreSQL
  Flexible Server, Azure Cache for Redis; Event Hubs for the
  analytics pipeline at scale

## Roadmap

Tracked as GitHub issues, grouped by phase:

- **Phase 0 — Core prototype:** schema migrations, shorten/redirect
  endpoints with no cache or auth.
- **Phase 1 — MVP:** service split, Redis caching, auth + dashboard, rate
  limiting, Safe Browsing checks, Azure deployment.
- **Phase 2 — Monetization:** custom domains with verification + on-demand
  TLS, async analytics consumer + dashboard charts, API keys + plan-tier
  gating, Stripe billing, QR codes.
- **Phase 3 — Scale & polish:** `click_event` partitioning, durable
  analytics pipeline (Event Hubs), scrambled-counter key generation, team
  seats + SSO, link-in-bio pages.

See the [issues](../../issues) for full acceptance criteria on each item.

## Contributing

Issues are scoped with schema, endpoints, and acceptance criteria up front —
pick one labeled with the phase you want to work on and open a PR against it.
