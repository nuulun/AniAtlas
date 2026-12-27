# 12. Standards Compliance & Applicability Check

In accordance with PA2 requirements, this document maps AniAtlas's requirements engineering and software architecture artifacts to **ISO/IEC/IEEE 29148:2018**, **ISO/IEC/IEEE 42010:2022**, and applicable **national (Republic of Kazakhstan)** legal and technical standards. Standards are applied selectively where they add engineering value rather than copied verbatim.

---

## 12.1 ISO/IEC/IEEE 29148:2018 — Systems and Software Engineering — Life Cycle Processes — Requirements Engineering

| ISO/IEC/IEEE 29148 Clause / Concept | Applicability to AniAtlas | How Applied in AniAtlas | Repository Evidence |
|---|---|---|---|
| **§5.2.5 Characteristics of Individual Requirements** (necessary, unambiguous, singular, verifiable, consistent) | **Applicable** | Every functional (`FR-1`..`FR-21`) and non-functional (`NFR-1`..`NFR-8`) requirement has a unique ID, MoSCoW priority, single atomic behavior, and an explicit testable acceptance criterion (e.g., `p95 < 500 ms`, `HTTP 401/403`, `units/day < 10,000`). | [docs/06-requirements.md](06-requirements.md) |
| **§5.2.6 Requirements Attributes** (ID, priority, rationale/source, verification method) | **Applicable** | Each requirement row links to its empirical source (interview `A1–A6`, observation `D1–D5`, competitor gap `C7`, or literature `[1–14]`) and maps to test groups (`T-CAT`, `T-PLAY`, `T-USR`, `T-AGG`, `T-REC`). | [docs/06-requirements.md](06-requirements.md#L21-L67), [docs/09-verification-plan.md](09-verification-plan.md) |
| **§6.2 Stakeholder Identification & Operational Concept (ConOps)** | **Applicable** | Five actors defined (`Guest`, `Viewer`, `Author`, `Moderator`, `YouTube` external system) with generalization hierarchy and end-to-end operational flows (`UC-1`..`UC-11`). | [docs/01-project-proposal.md](01-project-proposal.md), [docs/07-architecture.md](07-architecture.md) |
| **§9.6 Software Requirements Specification (SRS) Structure** | **Partially Applicable** | Core SRS sections (purpose, actors, functional/non-functional requirements, external interfaces, traceability) are documented; hardware safety and formal contract clauses are omitted as non-applicable to a student web application. | [docs/06-requirements.md](06-requirements.md), [docs/api.md](api.md) |
| **§6.4 Requirements Validation & Prototyping** | **Applicable** | Interactive React prototype (`prototype/demo.html`) and OpenAPI/Swagger specification validate usability and API contracts before final implementation. | [docs/08-ux-prototype.md](08-ux-prototype.md), `backend/src/main/java/com/aniatlas/common/OpenApiConfig.java` |

---

## 12.2 ISO/IEC/IEEE 42010:2022 — Architecture Description

| ISO/IEC/IEEE 42010 Concept | Applicability to AniAtlas | How Applied in AniAtlas | Repository Evidence |
|---|---|---|---|
| **Stakeholders & Concerns** | **Applicable** | Stakeholders mapped to architectural concerns: Viewers (fast discovery `NFR-1`, privacy `NFR-8`, explainable recs), Authors (effortless playlist submission `FR-13`, copyright respect `NFR-6`), Moderators (quality control `FR-15`), Operators/Developers (one-command deploy `NFR-4`, quota safety `NFR-3`, testability `NFR-7`). | [docs/07-architecture.md](07-architecture.md), [docs/14-architecture-addendum-pa2.md](14-architecture-addendum-pa2.md) |
| **Architecture Viewpoints & Views** | **Applicable** | Five complementary views maintained as editable source diagrams: (1) **Context View** (`system-context.mmd`), (2) **Functional / Behavioral View** (`use-case.dot`, `seq-submit-title.mmd`, `seq-sync-quota.mmd`), (3) **Logical / Component View** (`component-v2.mmd`), (4) **Information / Data View** (`er-model-v2.mmd`), (5) **Deployment View** (`deployment.mmd`). | `diagrams/src/*`, `diagrams/export/*` |
| **Architecture Correspondence Rules** | **Applicable** | Explicit alignment table maps every Use Case (`UC-1`..`UC-11`) → Backend Module → Database Tables → REST Endpoints → Automated Tests, preventing drift between design and code. | [docs/07-architecture.md](07-architecture.md), [docs/14-architecture-addendum-pa2.md](14-architecture-addendum-pa2.md) |
| **Architecture Decisions & Rationale** | **Applicable** | Four formal Architecture Decision Records (`ADR-001`..`ADR-004`) document context, drivers, rejected alternatives, trade-offs, and direct links to source files. | [docs/adr/README.md](adr/README.md) |
| **Architecture Evaluation / Trade-off Analysis** | **Applicable** | Technology comparison matrix (`05-technology-comparison.md`) plus quantitative verification targets (k6 load test, OWASP ZAP baseline, 5-split offline recsys evaluation, SUS usability test). | [docs/05-technology-comparison.md](05-technology-comparison.md), [docs/09-verification-plan.md](09-verification-plan.md) |

---

## 12.3 National (Domestic — Republic of Kazakhstan) & Domain-Specific Requirements

Identified and reviewed for compliance in the Kazakhstan academic and legal context (Astana IT University, 6B06102 Software Engineering):

| Standard / Legal Act | Relevance | Applicability & Compliance Mechanism in AniAtlas |
|---|---|---|
| **Law of the Republic of Kazakhstan No. 94-V (21 May 2013) "On Personal Data and Their Protection"** *(Закон РК «О персональных данных и их защите»)* | **Mandatory** | AniAtlas enforces strict data minimization (`NFR-8`): stores only `email`, `username`, and `BCrypt`-hashed password (`app_user`); no IIN, phone numbers, payment data, or real names are collected. Passwords are never logged or stored in plaintext (`NFR-2`). |
| **Law of the Republic of Kazakhstan No. 6-I (10 June 1996) "On Copyright and Related Rights"** *(Закон РК «Об авторском праве и смежных правах»)* | **Mandatory** | AniAtlas never downloads, re-encodes, caches, or hosts copyrighted video files (`NFR-6`). All playback uses YouTube's official IFrame Player (`youtube-nocookie.com/embed/...`), preserving creator views, attribution, and monetization. Non-embeddable videos respect the author's restriction (`FR-8`). |
| **YouTube API Services Terms of Service & Developer Policies** (Domain External Constraint) | **Mandatory** | Uses official YouTube Data API v3 over HTTPS; respects daily 10,000-unit quota via hard 9,000-unit guard (`NFR-3`); caches metadata short-term (30 min preview cache) and refreshes episode availability via scheduled sync (`FR-14`). |
| **ST RK ISO/IEC/IEEE 29148 & GOST 34.602-89** *(National adoption of SRS / Technical Specification guidelines)* | **Advisory (Academic)** | Used to structure requirement traceability, clear acceptance criteria, and separation of functional vs. non-functional requirements; full bureaucratic GOST 34 formatting is intentionally omitted in favor of modern agile SRS + ADRs as permitted by the capstone rubric. |
| **Astana IT University Capstone Guidelines (CP 2026)** | **Mandatory** | Enforces Git traceability (`ANI-*` branches, PR reviews, immutable stage tags `pa2`, `mtr`), IEEE-style references with verified DOIs/URLs, no secrets in Git (`.env` excluded), and transparent AI Use disclosure (`docs/ai-log.md`). |
| **ST RK ISO/IEC 27001 / National Information Security Rules** *(Information Security)* | **Partially Applicable** | Applied at web-application level: stateless HMAC-SHA256 JWT authentication, role-based access control (`USER`/`AUTHOR`/`MODERATOR`), parameterized SQL queries (SQL injection prevention), non-root Docker container, and OWASP ZAP baseline scan (`NFR-2`). Formal enterprise ISMS certification is out of scope. |
