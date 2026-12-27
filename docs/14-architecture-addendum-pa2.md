# 14. Architecture Addendum & Proof of Concept Evidence (PA2)

This addendum complements [Section 7 (Architecture and Diagrams)](07-architecture.md) for **PA2** by providing:
1. Updated PA2 diagrams reflecting the implemented schema, Nginx reverse proxy, quota guard, single-video & multi-season import, and new-episode notifications (`FR-20`).
2. For every diagram: **purpose, key elements, considered alternatives, and direct links to implementation** (as required by the PA2 rubric and **ISO/IEC/IEEE 42010**).
3. **Proof of Concept (PoC)** verification results for the riskiest technical components.

---

## 14.1 Diagram Catalogue & Architecture Rationale

| Diagram | Editable Source & Export | Purpose | Key Elements | Alternatives Considered | Link to Implementation |
|---|---|---|---|---|---|
| **System Context (C4 L1)** | `diagrams/src/system-context.mmd` → `diagrams/export/system-context.png` | Defines system boundary, human actors, and external YouTube dependencies. | Actors: `Guest/Viewer`, `Author`, `Moderator`; System: `AniAtlas`; External: `YouTube Data API v3`, `YouTube IFrame Player`. | Direct video ingestion/CDN hosting (rejected: violates NFR-6 copyright/ToS and adds hosting cost). | `backend/src/main/java/com/aniatlas/aggregation/YoutubeApiClient.java`, `frontend/src/components/YouTubePlayer.tsx` |
| **Use Case Diagram** | `diagrams/src/use-case.dot` → `diagrams/export/use-case.png` | Maps all 11 core user/system scenarios (`UC-1`..`UC-11`) and actor generalization (`Guest → Viewer → Author/Moderator`). | Search/filter, watch, register/onboard, rate/review, lists, compare, submit URL, moderate, recommend, scheduled sync. | Separate admin portal app (rejected: unified SPA with RBAC route guards reduces maintenance for 2 developers). | `frontend/src/pages/*`, `backend/src/main/java/com/aniatlas/auth/SecurityConfig.java` |
| **Component Diagram (v2)** | `diagrams/src/component-v2.mmd` → `diagrams/export/component-v2.png` | Shows runtime decomposition of the Modular Monolith, Nginx reverse proxy, and inter-module interfaces. | `React 18 SPA`, `YouTubePlayer`, `Nginx`, `REST API`, `Auth & RBAC`, `Catalogue`, `User Activity`, `Aggregation` (Caffeine cache + Quota Guard), `Recommendation`, `Persistence (JPA/Flyway)`, `PostgreSQL 16`. | Microservices split by domain (rejected in [ADR-001](adr/ADR-001-modular-monolith-over-microservices.md)); Elasticsearch sidecar (rejected in [ADR-004](adr/ADR-004-postgresql-fts-and-trigram-over-elasticsearch.md)). | `backend/src/main/java/com/aniatlas/{auth,catalogue,activity,aggregation,recommendation,common}/`, `frontend/nginx.conf` |
| **ER Data Model (v2)** | `diagrams/src/er-model-v2.mmd` → `diagrams/export/er-model-v2.png` | Specifies normalized relational schema, constraints, unique keys, and FTS columns. | 12 core tables: `TITLE` (with `source_type`, `avg_rating`, stored `search_vector`), `SEASON` (`source_playlist_id`), `EPISODE` (`youtube_video_id` UK, `embeddable`), `GENRE`, `TAG`, `AUTHOR`, `APP_USER`, `RATING`, `REVIEW`, `LIST_ENTRY`, `NOTIFICATION` (`FR-20`), `YOUTUBE_QUOTA_USAGE` (`NFR-3`). | Document DB / MongoDB (rejected: weak relational integrity for composite PKs `(user_id, title_id)` and multi-table joins across genres/tags/ratings). | `backend/src/main/resources/db/migration/V1__init_schema.sql`, `V2__seed_catalog.sql` |
| **Sequence: Submit & Moderate** | `diagrams/src/seq-submit-title.mmd` → `diagrams/export/seq-submit-title.png` | Traces `UC-8` / `UC-9` from URL paste through batched API calls to `PENDING` → `APPROVED` publication. | Author, Web client, REST API, `AggregationService`, `YoutubeApiClient`, PostgreSQL, Moderator. | Auto-publishing without moderation (rejected: opens catalogue to spam and mistagged entries, hurting recommender quality). | `AggregationController.java`, `AggregationService.java`, `SubmitPage.tsx`, `ModerationPage.tsx` |
| **Sequence: Sync, Quota & Notify** | `diagrams/src/seq-sync-quota.mmd` → `diagrams/export/seq-sync-quota.png` | Details `UC-11` (`FR-8`, `FR-14`, `FR-20`, `NFR-3`): scheduled refresh, hard 9,000-unit quota stop, unavailable flagging, and watcher notifications. | `@Scheduled` job, `YoutubeQuotaTracker`, `YoutubeApiClient`, `ActivityService`, `NOTIFICATION` table. | Real-time polling on every title page view (rejected: rapidly exhausts 10,000-unit daily YouTube quota). | `AggregationService.java`, `YoutubeQuotaTracker.java`, `ActivityService.java` |
| **Deployment Diagram** | `diagrams/src/deployment.mmd` → `diagrams/export/deployment.png` | Defines the 3-container Docker Compose runtime, ports, volumes, healthchecks, and `.env` secrets boundary (`NFR-4`, `NFR-8`). | `frontend` (`nginx:1.27-alpine`, `:5173`), `backend` (`temurin:21-jre-alpine`, non-root, `:8080`), `db` (`postgres:16-alpine`, `pgdata`), external YouTube API & Embeds. | Kubernetes cluster (rejected: unnecessary complexity for capstone deployment and breaks simple `docker compose up`). | `docker-compose.yml`, `backend/Dockerfile`, `frontend/Dockerfile`, `.env.example` |

---

## 14.2 Updated Requirements-to-Implementation-to-Test Traceability

| Requirement IDs | Implementation Modules | Automated Test Suite / Evidence |
|---|---|---|
| `FR-1`..`FR-6`, `FR-12` | `catalogue` (`CatalogueController`, `CatalogueService`, `CatalogueSearchRepository`), `V1__init_schema.sql` (`tsvector` + `pg_trgm`) | `AniAtlasIntegrationTest` (`T-CAT`: FTS, typo tolerance, 3-filter combo, compare), `k6-search.js` (`NFR-1`) |
| `FR-7`, `FR-8` | `YouTubePlayer.tsx` (`youtube-nocookie.com/embed`), `YoutubeApiClient.java` (`embeddable`, `available`) | `components.test.tsx` (`T-PLAY`: embed URL & unavailable fallback), `YoutubeApiClientWireMockTest` |
| `FR-9`..`FR-11`, `FR-20` | `auth` (`JwtService`, `SecurityConfig`), `activity` (`ActivityService`, `Notification`) | `AniAtlasIntegrationTest` (`T-USR`: register, login, 401/403 RBAC, ratings recalculation, watch list progress) |
| `FR-13`..`FR-15`, `FR-19`, `NFR-3` | `aggregation` (`YoutubeUrlParser`, `YoutubeApiClient`, `YoutubeQuotaTracker`, `AggregationService`) | `YoutubeUrlParserTest` (6 tests), `YoutubeApiClientWireMockTest` (4 tests incl. 503 quota guard), `AniAtlasIntegrationTest` (submit → `PENDING` → `409` duplicate) |
| `FR-16`..`FR-18` | `recommendation` (`RecommendationEngine`, `RecommendationService`) | `RecommendationEngineTest` (2 unit tests), `AniAtlasIntegrationTest` (cold start + rated personalization), `tests/recsys-eval/evaluate.py` (5-split offline benchmark) |
| `NFR-4`, `NFR-7`, `NFR-8` | `docker-compose.yml`, `.github/workflows/ci.yml`, `.env.example`, `BCryptPasswordEncoder` | `mvn test` (15/15 passing, **64.08%** JaCoCo line coverage), `npm.cmd test -- --run` (4/4 passing) |

---

## 14.3 Proof of Concept (PoC) Results — Riskiest Technical Assumptions

The three highest-risk technical assumptions identified during Probationary Period 1 were tested end-to-end in a working repository Proof of Concept:

1. **Risk 1 — YouTube Metadata Import within 10,000-unit Daily Quota (`NFR-3`, `FR-13`, `FR-8`):**
   - **Verified via:** `YoutubeUrlParserTest` (6/6 passed) and `YoutubeApiClientWireMockTest` (4/4 passed).
   - **Result:** Parsing handles playlists, `watch?v=...&list=...`, standalone shorts/films, rejects auto-mixes (`RD*`, `WL`, `LL`). Importing a 3-episode playlist uses exactly **3 quota units** (`playlists.list` + `playlistItems.list` + batched `videos.list`), flags deleted and `embeddable=false` videos accurately, and blocks further API calls with HTTP `503` when the configurable daily guard is reached.
2. **Risk 2 — PostgreSQL 16 Full-Text + Typo-Tolerant Search with Combinable Filters (`FR-4`, `FR-5`, `NFR-1`):**
   - **Verified via:** `AniAtlasIntegrationTest` running against a real containerized **PostgreSQL 16.16** database (`Testcontainers` + `Flyway` migrations `V1` and `V2` with 18 real independent animated titles).
   - **Result:** Exact queries (`"digital circus"`), fuzzy typo queries (`"digtal cirkus"`), and 3-way filter combinations (`genre + tag + format`) return accurate ranked results; `PENDING` titles remain hidden from guests (`FR-15`); unauthorized/forbidden role calls return `401`/`403` (`NFR-2`).
3. **Risk 3 — Cold-Start Explainable Recommendations Outperforming Popularity Baseline (`FR-16`..`FR-18`):**
   - **Verified via:** `RecommendationEngineTest` (2/2 passed) and 5-split offline evaluation script `tests/recsys-eval/evaluate.py` (smoke benchmark on seeded catalogue).
   - **Result:** TF-IDF cosine engine produces deterministic, non-empty cold-start rankings from 3 onboarding genres, excludes seen titles, emits top-2 `"Because you like..."` feature explanations, and outperforms both `popularity` and `random` baselines on `Precision@10`, `nDCG@10`, catalogue `coverage`, and `long_tail_share`.
4. **Automated Test & Coverage Summary (Verified Locally):**
   - **Backend (Maven + JUnit 5 + WireMock + PostgreSQL 16 Testcontainers):** **15/15 tests passed** (`0` failures, `0` errors, `0` skipped); **JaCoCo line coverage = 64.08%** (`951 / 1,484` lines — exceeds `NFR-7` ≥ 60% target).
   - **Frontend (Vitest + React Testing Library + TypeScript):** **4/4 component tests passed**, `tsc -b && vite build` succeeded with 0 errors.
