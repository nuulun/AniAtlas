# AI Use Log & Disclosure Statement (`docs/ai-log.md`)

In accordance with **Astana IT University Capstone Project (CP 2026)** academic integrity rules (Section 7 of PA2 / MTR), this file transparently logs all AI assistance used during the design, engineering, testing, and documentation of **AniAtlas**.

---

## AI Use Statement (Summary for LMS Submissions)

- **AI Tools Used:** Antigravity (Google DeepMind agentic coding assistant / Gemini models).
- **Purpose:**
  1. Gap analysis between Capstone assignment rubrics (`PA2`, `MTR`) and existing Probationary Period 1 deliverables.
  2. Structured technical planning, requirements traceability checks, and drafting of Architecture Decision Records (`ADR-001`..`ADR-004`), ISO/IEC/IEEE 29148 & 42010 standards applicability mapping, quantitative risk register, and Mermaid diagram sources.
  3. Assisted implementation and scaffolding of the Spring Boot 3.4 modular monolith (`backend/`), React 18 + TypeScript + Tailwind frontend (`frontend/`), Docker Compose / CI configs, JUnit 5 / WireMock / Testcontainers / Vitest tests, and evaluation scripts (`tests/`).
- **Human Ownership, Verification & Academic Integrity:**
  - All product scope, architectural trade-offs, design system choices, and requirement priorities were decided by **Madiyar Armish** and **Nurlan Bekov** (through structured design interviews and code reviews).
  - Every generated backend module, SQL migration, frontend component, and test suite was compiled, executed, and verified locally (`mvn test` with PostgreSQL 16 Testcontainers: **15/15 passed, 64.08% JaCoCo coverage**; `npm.cmd run build` & `vitest`: **4/4 passed**; `evaluate.py` smoke test passed; manual browser inspection of the running application).
  - No academic references, user study data, commit histories, or benchmark numbers were fabricated; pending measurements (e.g., k6 10k-title run, real 20-user rating dataset, SUS survey) are explicitly marked as planned for Weeks 7–8.
  - Both team members have reviewed and can explain and reproduce all code, SQL queries, algorithms, and diagrams in the repository.

---

## Detailed Session & Prompt Log

| Log ID | Date | Tool | Area / Artifacts | Prompt / Task Summary | Human Verification & Edits |
|---|---|---|---|---|---|
| **AI-01** | 2026-12-25 | Antigravity (Gemini) | Requirements & Rubric Audit | Analyzed `PA2` and `MTR` assignment requirements against `predef 1` report and existing `AniAtlas` docs; identified missing PA2 items (ADRs, ISO 29148/42010 check, quantitative/financial risk register, weekly plan, AI log). | Verified gap list manually against Moodle `.docx` rubrics. |
| **AI-02** | 2026-12-25 | Antigravity (Gemini) | Product & Architecture Planning (`/grill-me`) | Conducted interactive design Q&A covering single-video & multi-season YouTube support, moderator/author flows, light/dark UI design, TF-IDF + cold-start specs, and 3-stage roadmap. | Madiyar reviewed and approved all product decisions and chose local code-first execution strategy. |
| **AI-03** | 2026-12-25 | Antigravity (Gemini) | Backend Modular Monolith (`backend/`) | Scaffolded Spring Boot 3.4 (`Java 21`), Flyway `V1` (`tsvector` + `pg_trgm`) & `V2` (18 real indie titles), 5 domain modules (`auth`, `catalogue`, `activity`, `aggregation`, `recommendation`), Dockerfiles, `docker-compose.yml`, and `.github/workflows/ci.yml`. | Fixed WireMock/MockMvc import conflict; verified compilation and 12 unit/WireMock tests via Maven. |
| **AI-04** | 2026-12-25 | Antigravity (Gemini) | Frontend SPA & Eval Scripts (`frontend/`, `tests/`) | Built React 18 + Vite + TypeScript SPA (8 pages, `youtube-nocookie` embed player, compare tray, light/dark theme, Vitest tests), `tests/load/k6-search.js`, and `tests/recsys-eval/evaluate.py`. | Fixed `vite-env.d.ts` typing; verified `tsc -b && vite build` (0 errors), Vitest (4/4), and `evaluate.py` smoke run; user manually launched and inspected the live app. |
| **AI-05** | 2026-12-26 | Antigravity (Gemini) | Testcontainers Verification & PA2 Package | Diagnosed Docker Desktop 29 API version mismatch (`min=1.40`) and added `docker-java.properties` (`api.version=1.44`); ran full Testcontainers suite; authored `docs/adr/*`, `docs/12-standards-check.md`, `docs/13-project-plan-and-risks.md`, `docs/14-architecture-addendum-pa2.md`, updated Mermaid diagrams, and PA2 Word packages. | Confirmed 15/15 Maven tests passing against PostgreSQL 16.16 and **64.08%** JaCoCo line coverage; reviewed all PA2 documents for ≤ 10-page limit and accuracy. |
| **AI-06** | 2026-12-26 | Antigravity (Gemini) | MTR Catalog Expansion, Playwright E2E & MTR Reports | Collected verified public YouTube video IDs from official Atom feeds & oEmbed for 32 indie animation channels; generated Flyway `V3__expand_indie_catalog.sql` (**74 titles / 366 episodes**); authored Playwright E2E suite (`tests/e2e/aniatlas.spec.ts`), matplotlib Burndown/Velocity/EVM charts, oral prep sheet, and MTR Progress Report Word documents. | Verified `V1+V2+V3` via Maven Testcontainers (**15/15 passed**, `64.08%` JaCoCo) and executed Playwright E2E live against Docker Compose (**6/6 passed** in `4.7 s`). |
