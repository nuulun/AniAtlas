# MTR Oral Defense & Live Demo Preparation Sheet

> **MTR Rule (Section 1 & 6):** Live demo + individual oral questions (**20 / 40 points**: 10 pts Technical Reasoning + 10 pts Individual Understanding). **AI tools may NOT be used while answering.** Both team members should be able to explain any code, SQL query, algorithm, or diagram in their area clearly and concisely.

---

## 1. Live Demo Script (6–8 Minutes)

Run before entering the room: `docker compose up --build -d` → verify `http://localhost:5173` & `http://localhost:8080/swagger-ui.html`.

1. **UC-1 Search & Filter (1 min):** Open `/catalog` (74 real indie titles, 366 verified episodes). Type `"digital circus"`, then typo `"digtal cirkus"` (explain `pg_trgm` trigram similarity). Reset and combine `Horror` + `SERIES` filters — show URL query persistence.
2. **UC-2/3 Watch Episode & Zero Video Hosting (1 min):** Click *The Amazing Digital Circus* → open DevTools Network tab → play episode → show `youtube-nocookie.com/embed/...` and **0 bytes of video served from localhost** (`NFR-6`). Switch episodes in the Exposure Sheet.
3. **UC-5/6 Auth, Rating, Reviews & Watch Lists (1.5 min):** Sign in as `viewer@aniatlas.local` (`password123`). Rate a title `9/10` (show `avg_rating` recalculation), post a review, mark `Watching`, open `/lists` and click `+ Ep`.
4. **UC-7 Compare (0.5 min):** Add 2–3 titles to the Compare tray → open `/compare` → show side-by-side genres, episode count, total duration, and highlighted best rating.
5. **UC-8/9 Submit & Moderation + Quota Guard (1.5 min):** Sign in as `author@aniatlas.local`, open `/submit`, explain playlist & single-video parsing, quota cost (`3` units for a playlist vs `100` for banned `search.list`), and `PENDING` status. Switch to `moderator@aniatlas.local` → `/moderation` → show queue & quota monitor.
6. **UC-10 Cold-Start Explainable Recommendations (1 min):** Register a new user picking 3 genres (`FR-18`) → open `/lists` → show unseen recommendations with `"Because you like <Genre 1>, <Genre 2>"` explanations.
7. **Automated Tests Evidence (1 min):** Show `mvn test` (`15/15` incl. PostgreSQL 16 Testcontainers + `64.08%` JaCoCo), `vitest` (`4/4`), and `playwright test` (`6/6` in 4.7s).

---

## 2. Likely Oral Questions & Concise Answers — Madiyar Armish (Backend / SRE / RecSys)

1. **Why Modular Monolith instead of Microservices? (`ADR-001`)**
   - Five clean Java packages (`auth`, `catalogue`, `activity`, `aggregation`, `recommendation`) communicating via Spring service interfaces. Gives ACID transactions, single-command `docker compose up` (`NFR-4`), single CI test run (`64.08%` coverage), and low RAM footprint for a 2-student 10-week capstone, while keeping `aggregation` decoupled enough to extract into a separate worker later if scheduled sync scales up.
2. **How do you guarantee YouTube quota stays under 10,000 units/day? (`ADR-002`, `NFR-3`)**
   - We strictly ban `search.list` (`100` units/call) and only use `1`-unit endpoints (`playlists.list`, `playlistItems.list` with `maxResults=50`, and `videos.list` batched at **50 video IDs per request**). A 20-episode series costs only **3 units**. We cache previews for 30 min in Caffeine and log every unit to PostgreSQL table `youtube_quota_usage` with a hard safety cap at **9,000 units/day** that throws HTTP `503` before hitting Google's 10,000 limit (verified in `YoutubeApiClientWireMockTest`).
3. **How does full-text + typo search work without Elasticsearch? (`ADR-004`, `NFR-1`)**
   - `V1__init_schema.sql` adds a `GENERATED ALWAYS AS (...) STORED` `search_vector` (`tsvector` combining `english` weight A/B + `simple` for proper nouns/Cyrillic) indexed with `GIN`, plus `pg_trgm` trigram `GIN` indexes on `title.name` and `author.name`. `CatalogueSearchRepository` combines `ts_rank` + `similarity(name, :q) > 0.2` with `EXISTS` subqueries for combinable multi-genre/multi-tag filters in one SQL query — zero sync lag on moderation approvals and lightweight for Docker.
4. **Explain your TF-IDF recommendation math and why not Collaborative Filtering? (`ADR-003`)**
   - Each title is a sparse feature vector over genres (weight `1.0`) and tags (weight `1.2`) scaled by $\text{IDF}(f) = \ln(\frac{N+1}{\text{df}(f)+1}) + 1$. The user profile sums mean-centered ratings $(r - \bar{r}) \cdot \mathbf{g}_t$, watch list weights (`+1.0` watching/completed, `+0.5` planned, `-0.5` dropped), and `+1.0` for each of the ≥ 3 onboarding genres (`FR-18`). Candidates exclude seen titles and score by $\cos(\mathbf{p}, \mathbf{g}_t) + 0.05 \cdot (\text{avgRating}/10)$. Top-2 positive overlapping features $p_f \cdot g_{t,f}$ form the `"Because you like..."` explanation. Collaborative filtering fails on cold-start users/items and amplifies popularity bias.
5. **How is security & privacy implemented? (`NFR-2`, `NFR-8`, RK Law No. 94-V)**
   - Stateless HMAC-SHA256 JWT (`JwtService` + `JwtAuthenticationFilter`), passwords hashed with `BCryptPasswordEncoder`, role-based endpoint guards (`USER`, `AUTHOR`, `MODERATOR` returning `401`/`403`), parameterized SQL queries (no SQL injection), non-root Docker runtime, `.env` excluded from Git, and strict data minimization (only `email`, `username`, `password_hash`).
6. **How did you verify the database & migrations?**
   - Flyway `V1` (schema), `V2` (18 titles), and `V3` (56 more real titles, 348 more verified episodes → **74 titles / 366 episodes**) are applied automatically against a real **PostgreSQL 16.16** container in `AniAtlasIntegrationTest` using Testcontainers.

---

## 3. Likely Oral Questions & Concise Answers — Nurlan Bekov (Frontend / UX / QA)

1. **How do you ensure AniAtlas never hosts or proxies video (`NFR-6`)?**
   - `YouTubePlayer.tsx` only renders `<iframe src="https://www.youtube-nocookie.com/embed/{videoId}">`. Video bytes stream directly from YouTube to the viewer's browser. Playwright test `UC-3` monitors all network requests and asserts zero `.mp4/.webm/.m3u8` requests to `localhost`. If an episode is deleted or `embeddable=false`, the player renders an unavailable notice with a direct external link to YouTube (`FR-8`).
2. **How is frontend state and URL filter synchronization designed?**
   - Server state is cached and invalidated via **TanStack React Query** (e.g., rating or adding to a watch list invalidates `title`, `my-lists`, and `my-recommendations` immediately). On `CatalogPage.tsx`, search text (debounced 250 ms), genres, tags, formats, statuses, sort, and page are stored in `useSearchParams()`, making every filtered view shareable and bookmarkable. Global auth token, compare tray (max 3 titles), and light/dark theme live in `AppContext.tsx`.
3. **How do frontend and backend communicate in Docker Compose?**
   - `frontend/nginx.conf` serves the static Vite production bundle on port `5173` (container `:80`) and reverse-proxies `/api/*` requests to `http://backend:8080`, avoiding CORS headaches in production deployment while keeping a single entry origin.
4. **How do you test the UI and usability?**
   - Three layers: (1) **Vitest + React Testing Library** (`components.test.tsx`, `4/4` passed) for unit/component checks (`YouTubePlayer`, `RatingWidget`, `TitleCard`), (2) **Playwright E2E** (`tests/e2e/aniatlas.spec.ts`, `6/6` passed in 4.7 s covering `UC-1, 3, 5, 6, 8, 10` and `375px` mobile viewport), and (3) **Moderated Usability Study (Week 8)** with 5–8 external users performing 6 tasks + SUS questionnaire (target `SUS ≥ 70`, completion `≥ 80%`, compared against YouTube search).
5. **Explain the progress metrics in MTR (`SV`, `CV`, `SPI`, `CPI`).**
   - Total planned effort (`BAC`) is `200 h` (`100 SP`). By Week 5 (`MTR`), planned value `PV = 118 h`, earned value `EV = 140 h` (70% of MVP built & verified), and actual effort `AC = 128 h`. Thus `SV = EV − PV = +22 h` (`SPI = 1.19`, ahead of schedule) and `CV = EV − AC = +12 h` (`CPI = 1.09`, under effort budget).
