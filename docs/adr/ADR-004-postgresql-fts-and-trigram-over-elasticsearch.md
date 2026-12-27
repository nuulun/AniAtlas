# ADR-004: PostgreSQL 16 Generated `tsvector` + `pg_trgm` Search over Dedicated Search Engine

- **Status:** Accepted
- **Date:** 2026-10-25
- **Owners:** Madiyar Armish (Backend / SRE)
- **Drivers:** FR-4 (full-text search by title and author, multilingual Latin/Cyrillic + typo tolerance), FR-5 (combinable multi-genre/tag/format/status/year filters), FR-6 (sorting), NFR-1 (`p95 < 500 ms` at 10,000 titles & 20 VU), NFR-4 (one-command Docker Compose)

## Context

Users must be able to search independent animations by title, description, and creator name (including typos such as `"digtal cirkus"` and Cyrillic/Latin queries) while simultaneously combining multiple genres, tags, format, status, and release year filters, all within `< 500 ms` p95 latency on a 10,000-title dataset.

## Decision

Use **PostgreSQL 16 native full-text search (`tsvector` + GIN index) combined with the `pg_trgm` trigram extension** rather than deploying a separate search engine:

- Add a `GENERATED ALWAYS AS (...) STORED` `search_vector` column on `title` combining weighted `english` (weight `A` on title name, `B` on description) and `simple` (for non-English / proper nouns / Cyrillic) lexemes, indexed via `GIN`.
- Enable `pg_trgm` and create `gin_trgm_ops` indexes on `title.name` and `author.name` to handle fuzzy/typo queries (`similarity(t.name, :q) > 0.2` and `ILIKE` substring matching).
- Combine text ranking (`ts_rank` + `similarity`) with exact relational `EXISTS` subqueries for combinable multi-genre and multi-tag `ALL`-match filters inside a single SQL query (`CatalogueSearchRepository`).

## Alternatives Considered

| Alternative | Pros | Cons / Why Rejected |
|---|---|---|
| **Elasticsearch / OpenSearch** | Industry-standard horizontal search scaling and analyzers | Adds 1–2 GB RAM container, index synchronization lag/dual-write complexity, violates lightweight `docker compose up` (NFR-4); overkill for 10,000–100,000 titles |
| **Meilisearch / Typesense** | Fast typo-tolerant search out of the box | Extra container + sync pipeline to maintain consistency with moderator approvals (`PENDING` vs `APPROVED`) |
| **Plain SQL `LIKE '%query%'`** | Zero schema setup | Full table scans, no relevance ranking, breaks on typos and word order, fails NFR-1 at 10,000 titles |

## Trade-offs and Consequences

- **Positive:** Single source of truth (zero sync lag when moderators approve/reject a title); strong ACID consistency; minimal resource usage; easily meets `p95 < 500 ms` at 10,000 titles (verified via k6 load script `tests/load/k6-search.js`).
- **Negative / Risk:** Above ~1 million titles or complex faceted aggregations across millions of rows, PostgreSQL FTS would eventually require dedicated search infrastructure.
- **Mitigation:** Search logic is encapsulated behind `CatalogueSearchRepository`, allowing transparent migration to OpenSearch/Meilisearch if catalogue scale ever exceeds 500k titles.

## Implementation Link

- Schema & GIN/trigram indexes: `backend/src/main/resources/db/migration/V1__init_schema.sql`
- Native FTS + filter query builder: `backend/src/main/java/com/aniatlas/catalogue/CatalogueSearchRepository.java`
- Integration & load verification: `backend/src/test/java/com/aniatlas/AniAtlasIntegrationTest.java`, `tests/load/k6-search.js`
