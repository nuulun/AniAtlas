# AniAtlas

**A platform for the discovery and cataloguing of independent web animation**

AniAtlas aggregates animated web series, films and shorts that independent creators publish on open platforms such as YouTube. Viewers can search them by genre and tags, compare and rate them, track what they watch, get recommendations based on their genre preferences, and watch episodes through the official YouTube embed player.

Diploma project · Astana IT University · Software Engineering · 2026–2027

## Problem

Independent animation reaches large audiences on YouTube. For example, the pilot of *The Amazing Digital Circus* has more than 350 million views. Even so, there is no specialised place to discover this kind of content:

- YouTube has no structured metadata such as genre, format, status or episode order, and its recommender favours already-popular videos.
- Catalogue sites either exclude Western independent animation (MyAnimeList) or mix it with millions of films and TV shows (IMDb).

See [Project proposal](docs/01-project-proposal.md) and [Evidence of relevance](docs/02-evidence-of-relevance.md).

## Target users

- **Viewers** looking for new animated series beyond mainstream streaming services.
- **Independent authors** who want their work to be found.
- **Moderators** who keep the catalogue accurate.

## Expected outcomes

- An MVP web platform (frontend, backend, PostgreSQL) started with one `docker compose up`.
- A catalogue of at least 50 real independent titles imported via the YouTube Data API.
- Content-based recommendations evaluated against a popularity baseline.

## Team

| Member | Group | Role | Responsibilities |
|---|---|---|---|
| Nurlan Bekov | SE-2406 | Frontend developer, co-architect | Literature review, requirements, use case and context diagrams, UI prototype, React client |
| Madiyar Armish | SE-2420 | Backend developer, SRE/DevOps | Proposal and scope, system and technology comparison, component diagram, data model, Spring Boot API, YouTube integration, Docker/CI |

**Supervisor:** Akbota Rakym

## Scope

**MVP:** catalogue with search and filters, embed playback, accounts, ratings, reviews, lists, comparison, playlist import with moderation, genre-based recommendations.
**Out of scope:** video hosting, sources other than YouTube, mobile apps.

## Current status

**Stage 2: PA2 Design & MTR Working Full-Stack Prototype (tags `pa2`, `mtr`).**

| Deliverable | Status |
|---|---|
| Proposal, literature review, system and technology comparison | Done (`prob-period-1`) |
| Requirements, ISO/IEC/IEEE 29148 & 42010 standards check, 4 ADRs | Done (`pa2`) |
| Refined PA2 diagrams (Component v2, ER v2, Deployment, Sync/Quota) | Done (`pa2`) |
| Weekly project plan, effort estimates, sprint plan & financial risk register | Done (`pa2`) |
| Backend Modular Monolith (Spring Boot 3.4, Java 21, PostgreSQL 16, Flyway `V1`–`V3`) | Done (`74` real indie titles, `366` verified episodes) |
| Frontend React 18 + Vite + TypeScript SPA (8 pages, official YouTube embed, light/dark) | Done (`4/4` Vitest, `6/6` Playwright E2E) |
| Automated tests & CI (`Testcontainers`, `WireMock`, `Vitest`, `Playwright`, GitHub Actions) | Done (`25/25` passing, `64.08%` JaCoCo line coverage) |
| Offline RecSys (≥ 20 users), k6 10k-title load test, OWASP ZAP, SUS usability study | Planned (Weeks 7–8, archived in `tests/results/`) |

## Technologies

Java 21 · Spring Boot 3 · PostgreSQL 16 · Flyway · React + Vite (React Router, TanStack Query) · YouTube Data API v3 · YouTube IFrame Player API · Docker Compose · GitHub Actions. The choices are justified in [Technology comparison](docs/05-technology-comparison.md).

## Links

- **YouTrack:** https://aniatlas.youtrack.cloud/issues/ANI
- **Prototype (React):** [prototype/](prototype), run with `cd prototype && npm install && npm run dev`
- **Consolidated report (PDF):** [docs/report/SE-2406_Bekov_ProbPeriod1.pdf](docs/report/SE-2406_Bekov_ProbPeriod1.pdf)
- **Documentation:**

| # | Section |
|---|---|
| 1 | [Project proposal](docs/01-project-proposal.md) |
| 2 | [Evidence of relevance](docs/02-evidence-of-relevance.md) |
| 3 | [Literature review](docs/03-literature-review.md) |
| 4 | [Existing system comparison](docs/04-existing-systems.md) |
| 5 | [Technology comparison](docs/05-technology-comparison.md) |
| 6 | [Requirements specification](docs/06-requirements.md) |
| 7 | [Architecture and diagrams](docs/07-architecture.md) · [API draft](docs/api.md) |
| 8 | [UX / prototype](docs/08-ux-prototype.md) |
| 9 | [Verification and evaluation plan](docs/09-verification-plan.md) |
| 10 | [Project management and risks](docs/10-project-management.md) |
| 11 | [Supervisor feedback](docs/11-supervisor-feedback.md) |
| 12 | [Standards compliance check (ISO 29148 / 42010 / RK laws)](docs/12-standards-check.md) |
| 13 | [Weekly project plan, effort estimate & financial risk register](docs/13-project-plan-and-risks.md) |
| 14 | [PA2 architecture addendum & PoC evidence](docs/14-architecture-addendum-pa2.md) |
| ADRs | [Architecture Decision Records (ADR-001..004)](docs/adr/README.md) |
| AI Log | [AI Use Log & Disclosure Statement](docs/ai-log.md) |
| Submissions | [PA2 Word packages](docs/pa2/) · [MTR Progress Reports & Oral Prep](docs/mtr/) |

## Repository structure

```
backend/            Spring Boot 3.4 modular monolith (Java 21, Flyway V1–V3, Testcontainers)
frontend/           React 18 + Vite + TypeScript + Tailwind SPA + Nginx reverse proxy
tests/e2e/          Playwright E2E acceptance suite (UC-1, 3, 5, 6, 8, 10, NFR-5)
tests/load/         k6 performance benchmark script (NFR-1: p95 < 500 ms at 10k titles)
tests/recsys-eval/  Python 5-split offline recommender evaluation (TF-IDF vs Popularity/Random)
tests/results/      Raw archived benchmark & usability results for thesis Chapter 4
docs/               Documentation sections 1–14, ADRs, AI log, PA2 & MTR reports
diagrams/src/       Editable diagram sources (.mmd Mermaid, .dot Graphviz)
diagrams/export/    High-resolution PNG/SVG exports
prototype/          Early interactive React prototype (stage 1)
docker-compose.yml  One-command 3-container stack (frontend :5173, backend :8080, db :5432)
.env.example        Configuration template (never commit real .env)
```

## Setup, run and test

```bash
# 1. Configure environment (copy template and optionally add YOUTUBE_API_KEY)
cp .env.example .env

# 2. Start full stack (PostgreSQL 16 + Spring Boot :8080 + React/Nginx :5173)
docker compose up --build -d
# Web UI:     http://localhost:5173
# Swagger UI: http://localhost:8080/swagger-ui.html
# Local demo accounts (password: password123):
#   viewer@aniatlas.local | author@aniatlas.local | moderator@aniatlas.local

# 3. Run automated tests
cd backend && mvn test -B                         # 15/15 JUnit + WireMock + PostgreSQL 16 Testcontainers + JaCoCo
cd frontend && npm test -- --run && npm run build # 4/4 Vitest + TypeScript build
cd tests/e2e && npx playwright test               # 6/6 live browser E2E (requires stack running on :5173)
python tests/recsys-eval/evaluate.py --smoke      # 5-split offline RecSys smoke evaluation
```

## Contribution workflow

YouTrack task `ANI-n` → branch `ANI-n-short-name` → commits `ANI-n: …` → Pull Request reviewed by the other member → merge into `main`. Every stage submission is tagged, and tags are never moved after submission.

## Legal note

AniAtlas does not host, download or re-upload video. Playback uses the official YouTube embed player under the YouTube Terms of Service. All rights to the content belong to its authors.
