# ADR-003: Explainable TF-IDF Content-Based Recommender with 3-Genre Cold Start

- **Status:** Accepted
- **Date:** 2026-10-25
- **Owners:** Madiyar Armish (Backend / ML Evaluation), Nurlan Bekov (UX / Recommendations UI)
- **Drivers:** FR-16 (preference profile), FR-17 (ranked unseen recommendations with explanations), FR-18 (≥ 3 onboarding genres cold start), Long-Tail Fairness (Section 9.2: coverage ≥ 40%, higher long-tail share than popularity baseline)

## Context

Independent web animation suffers from a severe popularity bias on YouTube: a few viral pilots receive millions of views while high-quality niche indie shorts remain undiscovered. Furthermore, as a new platform, AniAtlas starts with a **user and item cold-start problem** (few historical user-item interactions). The recommender must work immediately for brand-new users, surface long-tail titles, and explain *why* each title is recommended.

## Decision

Implement a deterministic, interpretable **TF-IDF weighted content-based recommender** inside `com.aniatlas.recommendation.RecommendationEngine`:

1. **Item Representation:** Each published title is represented as a sparse feature vector over genres (base weight `1.0`) and tags (base weight `1.2`, since tags capture finer stylistic/thematic nuance such as `Stop-Motion`, `Psychological`, or `No Dialogue`), scaled by smoothed Inverse Document Frequency:
   $$\text{IDF}(f) = \ln\left(\frac{N + 1}{\text{df}(f) + 1}\right) + 1$$
2. **User Preference Profile:** Built dynamically from three signals:
   - **Explicit ratings (1–10):** mean-centered weight $(r - \bar{r})$ (or $r - 5.5$ for a single rating) so likes push the profile toward matching genres/tags and dislikes push away.
   - **Personal watch lists:** `+1.0` for `WATCHING`/`COMPLETED`, `+0.5` for `PLANNED`, `-0.5` for `DROPPED`.
   - **Cold-start onboarding genres (FR-18):** `+1.0` per selected genre (minimum 3 required at sign-up; guests can also pick 3 genres interactively).
3. **Scoring & Filtering:** Exclude titles already in the user's watch lists or rated by the user. Score candidates by:
   $$\text{Score}(t) = \cos(\mathbf{p}, \mathbf{g}_t) + 0.05 \cdot \frac{\text{avgRating}(t)}{10}$$
   The small `0.05` quality tie-breaker prevents popularity domination while breaking ties in favor of well-reviewed works.
4. **Explainability:** Extract the top 2 positively overlapping features ($p_f \cdot g_{t,f} > 0$) to generate `"Because you like <Feature 1>, <Feature 2>"`.

## Alternatives Considered

| Alternative | Pros | Cons / Why Rejected |
|---|---|---|
| **Collaborative Filtering (Matrix Factorization / ALS / SVD)** | Captures latent tastes beyond metadata once data is large | Fails on cold-start users and newly submitted indie titles; amplifies popularity bias; hard to explain to users |
| **LLM / Neural Embedding Recommender (OpenAI / Sentence-Transformers)** | Rich semantic similarity from free-text descriptions | Requires paid API keys or GPU/heavy Python runtime in Docker; opaque black-box scoring; harder to reproduce deterministically |
| **Pure Popularity / Trending Ranking** | Trivial to implement | Reinforces YouTube's viral bias; fails the project's core objective of long-tail discovery (retained only as the offline evaluation **baseline**) |

## Trade-offs and Consequences

- **Positive:** Works on day one for new users (via 3-genre onboarding) and brand-new indie submissions (zero item cold-start); transparent per-title explanations; O(N·F) sub-millisecond execution in Java with zero external ML infrastructure; easily benchmarked against Popularity and Random baselines via `tests/recsys-eval/evaluate.py`.
- **Negative / Risk:** Recommendation quality depends on consistent genre/tag tagging during moderation (filter bubble risk if tags are too sparse).
- **Mitigation:** Moderators curate a controlled vocabulary of genres and tags (`FR-19`) and verify tags before approving `PENDING` submissions (`FR-15`).

## Implementation Link

- Core algorithm: `backend/src/main/java/com/aniatlas/recommendation/RecommendationEngine.java`
- Service & REST endpoints: `backend/src/main/java/com/aniatlas/recommendation/RecommendationService.java`, `RecommendationController.java`
- Unit tests & offline 5-split benchmark: `backend/src/test/java/com/aniatlas/recommendation/RecommendationEngineTest.java`, `tests/recsys-eval/evaluate.py`
