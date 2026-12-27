# Verification & Evaluation Results Archive (`tests/results/`)

This folder stores raw, dated, reproducible evidence for the **"Testing & Evaluation / Results"** chapter of the AniAtlas Capstone Thesis (aligned with [Section 9](../../docs/09-verification-plan.md)).

## Checklist of Diploma Evidence to Archive (Weeks 6–9)

| Target Requirement | Artifact File to Save Here | Pass Condition | Status |
|---|---|---|---|
| `NFR-7` (Maintainability) | `jacoco-summary-mtr.txt` / screenshot | Backend line coverage ≥ 60% (`64.08%` achieved at MTR) | Verified (MTR) |
| `UC-1, 3, 5, 6, 8, 10`, `NFR-5` | `playwright-e2e-mtr.txt` | All 6 live E2E scenarios + `375 px` mobile pass (`6/6` passed in `4.7 s`) | Verified (MTR) |
| `NFR-1` (Performance) | `k6-10k-titles-summary.json` | `GET /api/titles` `p95 < 500 ms` on 10,000 titles, 20 VU | Planned (Week 7–8) |
| `NFR-2` (Security) | `owasp-zap-baseline.html` | 0 high-risk findings on `http://localhost:5173` / `:8080` | Planned (Week 8) |
| `NFR-3` (YouTube Quota) | `youtube-quota-7days.csv` | `< 10,000` units/day logged over 7-day sync run | Planned (Week 8) |
| `FR-17` (RecSys Accuracy & Fairness) | `recsys-20users-5split.json` + anonymized CSV | `Precision@10`, `nDCG@10`, `long_tail_share` > Popularity; `coverage ≥ 40%` | Planned (Week 7) |
| `FR-4` (Search Quality) | `search-precision5-20queries.csv` | `Precision@5 ≥ 0.80` across 20 queries (dual-judged) | Planned (Week 7) |
| `NFR-5` (Usability) | `usability-sus-results.csv` | `SUS ≥ 70`, `≥ 80%` task success across 5–8 external users vs YouTube search | Planned (Week 8) |

> **Reproducibility Rule:** Always record hardware specs (CPU, RAM, OS, Docker version) and commit/tag hash alongside every benchmark file. Never commit real user names or emails—anonymize participants as `P01`, `P02`, etc.
