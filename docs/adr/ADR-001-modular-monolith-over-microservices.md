# ADR-001: Modular Monolith in Spring Boot 3 over Microservices

- **Status:** Accepted
- **Date:** 2026-10-25
- **Owners:** Madiyar Armish (Backend / SRE), Nurlan Bekov (Frontend / Co-Architect)
- **Drivers:** NFR-4 (one-command `docker compose up`), NFR-7 (automated tests, ≥ 60% coverage), 2-student capstone team, 10-week schedule

## Context

AniAtlas has five distinct functional domains: **Auth & Security**, **Catalogue & Search**, **User Activity** (ratings, reviews, watch lists, notifications), **YouTube Aggregation & Moderation**, and **Recommendations**. We needed to decide whether to deploy these domains as independent microservices or as a single deployable backend structured into clean domain modules.

## Decision

Implement the backend as a **Modular Monolith** using **Spring Boot 3.4 (Java 21)**, organized into feature packages under `com.aniatlas`:

- `com.aniatlas.common` — shared error model, Caffeine cache config, OpenAPI config
- `com.aniatlas.auth` — JWT auth, RBAC (`USER`, `AUTHOR`, `MODERATOR`), onboarding preferences
- `com.aniatlas.catalogue` — titles, seasons, episodes, genres, tags, FTS/trigram search, comparison
- `com.aniatlas.activity` — ratings, reviews, watch lists, episode progress, new-episode notifications
- `com.aniatlas.aggregation` — YouTube URL parser, Data API v3 client, quota tracker, moderation workflow, scheduled sync
- `com.aniatlas.recommendation` — pure TF-IDF cosine engine and ranking service

Modules communicate exclusively via Spring service interfaces and share a single PostgreSQL 16 database managed with Flyway migrations. The whole stack runs in 3 containers (`frontend`, `backend`, `db`) via `docker compose up`.

## Alternatives Considered

| Alternative | Pros | Cons / Why Rejected |
|---|---|---|
| **Microservices (4–5 Spring/FastAPI services + message broker)** | Independent scaling of scheduled YouTube sync and recommender | High operational overhead (service discovery, distributed transactions, 6+ containers, multiple CI pipelines); violates simplicity for a 2-person 10-week capstone; harder one-command local run (NFR-4) |
| **Monolith in Node.js (Express/NestJS) or Python (FastAPI)** | Unified language with frontend (JS) or ML scripts (Python) | Team's stronger typed backend experience is in Java/Spring; Spring Security + Flyway + Testcontainers + JaCoCo provide mature, single-command verification; offline recsys evaluation still runs cleanly in Python (`tests/recsys-eval/`) |
| **Serverless (AWS Lambda / Cloud Functions)** | Pay-per-request, no idle server | Vendor lock-in, cold starts hurting NFR-1 (`p95 < 500 ms`), cannot run offline via `docker compose up` (NFR-4) |

## Trade-offs and Consequences

- **Positive:** Single `mvn test` command runs unit, WireMock, and PostgreSQL Testcontainers integration tests; ACID transactions across submission approval, rating recalculation, and notifications; minimal RAM footprint (< 1 GB for all 3 containers).
- **Negative / Risk:** All modules share the same JVM memory and thread pool; a heavy scheduled sync could compete with search traffic if unthrottled.
- **Mitigation:** Scheduled YouTube sync runs in small batches with rate/quota guards; strict package boundaries allow extracting `com.aniatlas.aggregation` into a standalone worker service later with minimal refactoring.

## Implementation Link

- Backend root: `backend/src/main/java/com/aniatlas/`
- Deployment composition: `docker-compose.yml`, `backend/Dockerfile`
- Integration verification: `backend/src/test/java/com/aniatlas/AniAtlasIntegrationTest.java`
