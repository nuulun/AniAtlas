# Architecture Decision Records (ADRs)

This directory stores the key architectural decisions made for **AniAtlas** in accordance with **ISO/IEC/IEEE 42010** (Architecture Rationale) and the **PA2** design specification.

| ADR | Title | Status | Quality Attributes / Requirements |
|---|---|---|---|
| [ADR-001](ADR-001-modular-monolith-over-microservices.md) | Modular Monolith in Spring Boot 3 over Microservices | Accepted | NFR-4 (Portability), NFR-7 (Maintainability), Schedule / Team Size |
| [ADR-002](ADR-002-youtube-metadata-aggregation-and-quota-guard.md) | Metadata-Only YouTube Aggregation with Batched Sync, Caching, and Hard Quota Guard | Accepted | FR-7, FR-8, FR-13, FR-14, NFR-3 (Quota), NFR-6 (Legal / ToS) |
| [ADR-003](ADR-003-tfidf-content-based-recommender.md) | Explainable TF-IDF Content-Based Recommender with 3-Genre Cold Start | Accepted | FR-16, FR-17, FR-18, Fairness / Long-Tail Discovery |
| [ADR-004](ADR-004-postgresql-fts-and-trigram-over-elasticsearch.md) | PostgreSQL 16 Generated `tsvector` + `pg_trgm` Search over Dedicated Search Engine | Accepted | FR-4, FR-5, FR-6, NFR-1 (p95 < 500 ms), NFR-4 (Portability) |
