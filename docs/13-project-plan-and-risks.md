# 13. Weekly Project Plan, Effort Estimate, Sprint Plan & Risk Register (PA2)

This document fulfills the **PA2 Project Plan, Effort Estimate and Risk Register** requirements (12 / 30 points) for the AniAtlas capstone project (**Madiyar Armish**, SE-2420; **Nurlan Bekov**, SE-2406; Supervisor: Akbota Rakym).

---

## 13.1 Weekly Project Plan (Weeks 1–10)

| Week | Stage / Milestone | Madiyar Armish (Backend / SRE / RecSys) | Nurlan Bekov (Frontend / UX / QA) | Joint Deliverable / Gate |
|---|---|---|---|---|
| **Week 1–2** | M1: Probationary Period 1 (`prob-period-1`) | Project proposal, competitor audit, tech stack comparison, API draft, ER & component diagrams | Literature review, SRS (`FR-1..21`, `NFR-1..8`), interviews, system context/use-case diagrams, interactive prototype | Prob. Period 1 Report (39 pp.), `prototype/demo.html` *(Completed)* |
| **Week 3** | Assignment 2 & Architecture Prep | Literature Review & Stack Justification (`Assignment2`), Spring Boot 3.4 + Flyway + PostgreSQL 16 schema (`V1`, `V2`) | React 18 + Vite + Tailwind design system, shared TypeScript API contracts & UI components | Assignment 2 *(Completed)*; working local skeleton |
| **Week 4** | **PA2 (Tag `pa2`)** — Plan, Design & PoC | 4 ADRs, ISO 29148/42010 standards check, updated ER/Component/Deployment/Sync diagrams, YouTube PoC + WireMock + Testcontainers tests (64.08% coverage), Quantitative Risk Register | UX alignment, SRS traceability check, Frontend component tests (Vitest), Sprint & Usability plan, SE-2406 PA2 package | **PA2 Word Packages** (≤ 10 pp. each), `docs/adr/*`, `docs/ai-log.md`, working PoC |
| **Week 5** | **MTR (Tag `mtr`)** — Midterm Prototype Demo (≥ 25% E2E) | Expand seed catalogue to ≥ 50 real indie titles (≥ 300 episodes), verify live YouTube API key import & scheduled sync, CI green on GitHub Actions | Polish responsive UI (375 px / 1440 px), Playwright E2E tests (`UC-1, 3, 5, 6, 8, 10`), demo script & MTR Progress Report | **Live E2E Demo** (≥ 35–40% working product), Progress Report, burndown/velocity |
| **Week 6** | Sprint 3: Full Community & Moderation Polish | Multi-season playlist attach, moderator genre/tag CRUD polish, notification bell end-to-end verification, raise `activity` package coverage > 70% | Full moderation dashboard UX, review moderation/deletion, compare page refinements, accessibility & dark/light theme audit | Complete MVP feature freeze (`FR-1`..`FR-20`) |
| **Week 7** | Sprint 4: Recommender & Search Tuning | Collect ≥ 20 real user rating profiles (≥ 15 titles each); run 5-split offline evaluation (`tests/recsys-eval/evaluate.py`); evaluate Search Precision@5 on 20 queries | Recruit rating-session & usability participants; prepare 6-task user test protocol + SUS survey form | Offline RecSys & Search Quality dataset in `tests/results/` |
| **Week 8** | Sprint 5: Non-Functional Benchmarks & Security | Seed 10,000 synthetic titles; run k6 load test (`NFR-1`: p95 < 500 ms at 20 VU); run OWASP ZAP baseline scan (`NFR-2`); 7-day YouTube quota log (`NFR-3`) | Conduct moderated usability study (5–8 external participants), compute SUS score (≥ 70) & task completion rate (≥ 80%), compare discovery time vs YouTube search | All NFR evidence archived in `tests/results/` |
| **Week 9** | Pre-Defense & Thesis Writing | Write Architecture, Implementation, Load/Security & Offline Evaluation thesis chapters; freeze Docker deployment | Write Problem Analysis, UX/Frontend & Usability Evaluation thesis chapters; record backup demo video | Complete thesis draft + supervisor review (`docs/11-supervisor-feedback.md`) |
| **Week 10** | Final Defense | Address supervisor/pre-defense remarks, finalize slides, verify clean-machine `docker compose up` | Finalize slides, rehearse joint live demo & Q&A | Final Thesis & Defense |

---

## 13.2 Work Breakdown & Effort Estimates (Person-Hours)

Estimated total team capacity across Weeks 3–10: **8 weeks × 2 students × ~14 hrs/week = ~224 person-hours** (planned scope: **200 person-hours**, keeping a **12% schedule buffer** for exams and defect fixes).

| Task ID | Major Task / Epic | Owner | Est. Hours | Target Sprint | Status (Week 4) |
|---|---|---|---:|---|---|
| **T-01** | PostgreSQL 16 schema, Flyway (`V1`–`V3`), ≥ 50 real indie titles seed | Madiyar | 16 h | Sprint 1–2 | 75% (18 real titles seeded; expanding to 50+) |
| **T-02** | Auth & RBAC (JWT HS256, BCrypt, 3 roles, ≥ 3-genre onboarding) | Madiyar | 14 h | Sprint 1 | Done (locally verified) |
| **T-03** | Catalogue API, PostgreSQL `tsvector` + `pg_trgm` FTS, multi-filter, compare | Madiyar | 18 h | Sprint 1 | Done (locally verified) |
| **T-04** | YouTube Aggregation (URL parser, batched API client, Caffeine cache, quota guard, scheduled sync) | Madiyar | 22 h | Sprint 1–2 | Done (WireMock + Testcontainers passing) |
| **T-05** | User Activity (ratings 1–10, reviews, watch lists, episode progress, `FR-20` notifications) | Madiyar | 14 h | Sprint 2 | Done (locally verified) |
| **T-06** | TF-IDF Recommender Engine + Offline 5-Split Evaluation (`evaluate.py`) | Madiyar | 16 h | Sprint 2–4 | Core done; real-user dataset in Week 7 |
| **T-07** | React 18 + Vite SPA Shell, Design Tokens (Light/Dark), Auth & Catalogue/Search UI | Nurlan | 24 h | Sprint 1–2 | Done (locally verified) |
| **T-08** | Title Page, `youtube-nocookie` Embed Player + Fallback, Compare Page, MyLists UI | Nurlan | 22 h | Sprint 2 | Done (locally verified) |
| **T-09** | Submit Preview Wizard & Moderator Queue UI | Nurlan | 14 h | Sprint 2–3 | Done (locally verified) |
| **T-10** | DevOps: Docker Compose, Multi-Stage Dockerfiles, Nginx Proxy, GitHub Actions CI | Madiyar | 10 h | Sprint 1–2 | Done (CI file ready) |
| **T-11** | Automated Testing: JUnit/Testcontainers, Vitest, Playwright E2E, k6 Load, OWASP ZAP | Both | 18 h | Sprint 2–5 | JUnit (15) + Vitest (4) done; E2E/k6/ZAP pending |
| **T-12** | Usability Study (SUS, 5–8 users) & PA2/MTR/Final Documentation | Both | 12 h | Sprint 2, 4–5 | PA2 in progress; SUS in Week 8 |
| | **Total Planned Effort** | **Madiyar: 112 h / Nurlan: 88 h** | **200 h** | **5 Sprints** | **~65% engineering built locally** |

---

## 13.3 Sprint Plan (2-Week / 1-Week Academic Cadence)

| Sprint | Period | Sprint Goal | Key YouTrack Issues (`ANI-*`) | Exit Criteria |
|---|---|---|---|---|
| **Sprint 1** | Week 3–4 | Establish core architecture, PoC, database, FTS search, YouTube quota-safe client, and PA2 design package | `ANI-14`..`ANI-16`, `ANI-19`, `ANI-20` (DB schema, Auth, Catalogue, YouTube PoC, TF-IDF, ADRs, PA2 docs) | 15+ backend tests green on PostgreSQL 16 Testcontainers; JaCoCo ≥ 60%; PA2 submitted with tag `pa2` |
| **Sprint 2** | Week 5 | Deliver live E2E Midterm Review (`MTR`) prototype covering ≥ 35% of backlog with real YouTube embeds and ≥ 50 titles | `ANI-20`, `ANI-21`, `ANI-22` (74-title / 366-ep `V3` seed, Ratings/Lists UI, Submit/Moderate E2E, Playwright suite, MTR report) | Clean `docker compose up`, live MTR demo (`UC-1, 3, 5, 6, 8, 10`), tag `mtr` |
| **Sprint 3** | Week 6 | Complete remaining Should/Could features (`FR-12`, `FR-19`, `FR-20`), additional creator interviews, and coverage > 70% | `ANI-13`, `ANI-17`, `ANI-23` (Creator interview, competitor table check, moderation/mobile polish) | All Must + Should requirements verified; zero P1/P2 bugs |
| **Sprint 4** | Week 7–8 | Execute quantitative evaluations (RecSys 5-split, Search P@5, k6 10k-title load test, OWASP ZAP, SUS study) | `ANI-14`, `ANI-18`, `ANI-24`, `ANI-25` (Rating session, `evaluate.py` run, k6 benchmark, ZAP scan, SUS survey) | All targets in Section 9.2 measured and stored in `tests/results/` |
| **Sprint 5** | Week 9–10 | Thesis synthesis, supervisor feedback closure, final deployment hardening, defense rehearsal | `ANI-26`..`ANI-28` (Thesis chapters, supervisor feedback PRs, final demo check) | Final thesis submitted & defended |

---

## 13.4 Dependencies & Critical Path

Critical path: **`V1` Schema (`T-01`) → Catalogue & YouTube API (`T-03`, `T-04`) → 50+ Real Titles Seed (`T-01`) → User Rating Session (`T-06`) → Offline 5-Split RecSys Evaluation (`T-11`)**.

| Dependency | Type | Blocking Impact | Mitigation |
|---|---|---|---|
| YouTube Data API v3 Key (Google Cloud) | External | Live playlist preview/import (`FR-13`) and sync (`FR-14`) | WireMock stubs unblock all automated tests; API key provisioned in Week 4–5 outside Git (`.env`) |
| 20+ Rating Session Participants | People | Offline RecSys Precision@10 / nDCG@10 validity (Week 7) | Recruit peers from SE-2420 / SE-2406 and indie animation Discord communities starting Week 5 |
| OpenAPI Contract Freeze (`docs/api.md`) | Internal | Parallel frontend/backend work | OpenAPI auto-generated at `/swagger-ui.html` and typed in `frontend/src/types/api.ts` |
| Docker Desktop / CI Runner Docker | Environment | Testcontainers (`AniAtlasIntegrationTest`) | Verified on Docker 29 via `docker-java.properties` (`api.version=1.44`) and GitHub Actions `ubuntu-latest` |

---

## 13.5 Qualitative & Quantitative Risk Register (Including Financial Risks)

**Cost Valuation Basis:** For quantitative and financial risk assessment, student engineering opportunity cost is valued at a junior software engineer benchmark rate in Kazakhstan of **3,500 KZT/hour (~$7 USD/hour, ~1 USD ≈ 500 KZT)**, plus direct cloud/API out-of-pocket costs (target project budget: **0 KZT** using free tiers and local Docker).

**Expected Monetary Value:** $\text{EMV} = P \times \text{Cost Impact}$.

| Risk ID | Category | Risk Description | Prob. ($P$) | Qualitative Impact | Quant. Schedule Impact | Quant. Cost / Financial Impact | EMV (KZT / USD) | Owner | Mitigation & Contingency Response |
|---|---|---|---:|---|---:|---:|---:|---|---|
| **R-01** | Technical / **Financial** | **YouTube API quota exhaustion or paid quota overage:** Unthrottled sync or `search.list` calls exceed free 10,000 units/day, stalling imports or forcing paid Google Cloud quota escalation. | 25% | High | 8 h | 53,000 KZT ($106) *(8 h rework + $50 emergency billing buffer)* | **13,250 KZT ($26.5)** | Madiyar | Strictly ban `search.list` (100 u); batch `videos.list` by 50 IDs (1 u); 30-min Caffeine cache; hard DB guard at **9,000 units/day** (`503` fail-safe); WireMock in CI. |
| **R-02** | Operational | **Source videos deleted or embedding disabled by creators:** Breaks inline playback (`FR-7`) during live MTR/final demo. | 60% | Medium | 4 h | 14,000 KZT ($28) | **8,400 KZT ($16.8)** | Madiyar | Scheduled sync flags `available=false` / `embeddable=false` (`FR-8`); `YouTubePlayer.tsx` displays graceful "Watch on YouTube" fallback; verify demo titles 24 h before defense. |
| **R-03** | **Financial** | **Unexpected cloud hosting / VPS / domain costs for live demo or external user testing:** Free cloud tiers (Render/Fly/Railway) sleep or require credit card / paid PostgreSQL add-on during Week 7–8 user studies. | 35% | Medium | 4 h | 39,000 KZT ($78) *(4 h setup + ~$50 2-month VPS/DB)* | **13,650 KZT ($27.3)** | Madiyar | Primary deployment runs at **$0** via `docker compose up` locally (`NFR-4`); for remote SUS/rating sessions use temporary free-tier student credits (GitHub Student Pack / Oracle Always Free / Cloudflare Tunnel) with strict $0 billing alert. |
| **R-04** | Data / Evaluation | **Insufficient real user ratings (< 20 users × 15 titles):** Weakens statistical power of 5-split offline RecSys benchmark (Section 9.3). | 30% | High | 10 h | 35,000 KZT ($70) | **10,500 KZT ($21.0)** | Both | Launch rating Google Form / quick-rate web session in Week 5 across both SE-2420 & SE-2406 groups; content-based TF-IDF works even with small user counts (unlike collaborative filtering). |
| **R-05** | Legal / **Financial** | **Copyright / YouTube ToS takedown or compliance dispute:** Hosting copyrighted posters/videos or scraping violates RK Law No. 6-I or YouTube ToS, risking project disqualification or legal liability. | 10% | Critical | 16 h | 156,000 KZT ($312) *(16 h remediation + potential $200 penalty/re-submission risk)* | **15,600 KZT ($31.2)** | Both | Enforce `NFR-6`: zero video bytes stored/proxied; official `youtube-nocookie.com/embed` only; thumbnail URLs linked directly from YouTube CDN; explicit ToS/attribution notice in footer & README. |
| **R-06** | Schedule | **Midterm / exam week compression & uneven team availability:** Reduces effective sprint velocity during Weeks 5 and 8. | 50% | Medium | 12 h | 42,000 KZT ($84) | **21,000 KZT ($42.0)** | Both | Front-loaded core MVP engineering in Weeks 3–4 (already ~65% built locally); built-in 12% schedule buffer (24 h); strict MoSCoW prioritization (`Won't` stays out). |
| **R-07** | Technical | **Search latency exceeds 500 ms at 10,000 titles (`NFR-1`):** Combined `pg_trgm` + `tsvector` + multi-genre joins degrade under 20 concurrent VUs. | 20% | High | 8 h | 28,000 KZT ($56) | **5,600 KZT ($11.2)** | Madiyar | Stored generated `tsvector` with `GIN` index + `gin_trgm_ops` indexes already in `V1`; run `k6-search.js` early in Week 7; fallback plan: materialize genre/tag ID arrays with GIN or add short-TTL Caffeine query cache. |
| **R-08** | Security / Privacy | **Accidental secret leak (`.env`, API key, JWT secret) in Git or OWASP ZAP high-risk finding (`NFR-2`, `NFR-8`):** Compromises credentials or fails security rubric. | 15% | High | 6 h | 21,000 KZT ($42) | **3,150 KZT ($6.3)** | Madiyar | `.gitignore` excludes `.env`; only `.env.example` committed; rotate keys immediately if leaked; run OWASP ZAP baseline in Week 8; BCrypt + stateless JWT + parameterized queries already verified. |
| | | **Total Quantified Risk Exposure (Sum of EMV)** | | | **68 h worst-case** | **388,000 KZT ($776) max** | **91,150 KZT ($182.3) EMV** | | **Contingency reserve:** 24 h schedule buffer + $0 cloud architecture keeps residual financial exposure near zero. |

---

## 13.6 Project Management Evidence & Traceability

- **Repository:** `https://github.com/nuulun/AniAtlas` (branch strategy: `main` protected baseline, feature branches `ANI-<n>-short-name`, mutual PR review before merge, immutable stage tags `prob-period-1`, `pa2`, `mtr`).
- **Task Board:** YouTrack (`https://aniatlas.youtrack.cloud/issues/ANI`) — backlog organized by MoSCoW priority (`Must` → `Should` → `Could`), assigned per student with clear acceptance criteria and PR links.
- **Note on Submission Synchronization:** Prior to LMS submission for Week 4, all local implementation and PA2 documentation artifacts will be committed via structured per-feature `ANI-*` branches, mutually reviewed via Pull Requests on GitHub, synced with YouTrack issue states, and tagged `pa2` (never moved after submission).
