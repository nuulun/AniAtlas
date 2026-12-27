# ADR-002: Metadata-Only YouTube Aggregation with Batched Sync, Caching, and Hard Quota Guard

- **Status:** Accepted
- **Date:** 2026-10-25
- **Owners:** Madiyar Armish (Backend / SRE)
- **Drivers:** FR-7 (official embed player), FR-8 (unavailable detection), FR-13 (playlist/video import), FR-14 (scheduled sync), NFR-3 (< 10,000 units/day free quota), NFR-6 (zero video hosting/downloading)

## Context

AniAtlas catalogues independent web animations published on YouTube. Hosting or proxying video streams would violate YouTube Terms of Service and copyright law (NFR-6) and incur prohibitive storage/bandwidth costs. Conversely, relying naively on YouTube Data API v3 risks exhausting the free daily quota of **10,000 units/day** (for example, `search.list` costs 100 units per call, whereas `playlists.list`, `playlistItems.list`, and `videos.list` cost **1 unit per call**).

## Decision

1. **Zero Video Bytes Hosted (NFR-6):** Store only structured metadata (title, description, thumbnail URL, duration, embeddability, `youtube_video_id`, `source_playlist_id`) in PostgreSQL. Playback happens exclusively in the browser through YouTube's official privacy-enhanced IFrame embed (`https://www.youtube-nocookie.com/embed/{videoId}`). Non-embeddable or deleted videos display a graceful fallback with an external YouTube link (FR-8).
2. **Quota-Efficient Endpoints Only:** Strictly forbid `search.list` (100 units). Import and sync use only 1-unit endpoints:
   - `playlists.list` (1 unit)
   - `playlistItems.list` with `maxResults=50` (1 unit per 50 episodes)
   - `videos.list` batched at **50 video IDs per request** (1 unit per 50 episodes)
   A typical 20-episode series costs only **3 quota units** to import or sync.
3. **Both Playlists and Standalone Videos:** Support multi-season series (`season.source_playlist_id`) and standalone shorts/films (`title.source_type = 'VIDEO'`, `source_video_id`), while rejecting YouTube auto-mixes (`RD*`, `WL`, `LL`).
4. **In-Memory Caching + Hard Daily Guard (NFR-3):** Cache preview metadata via Caffeine (`youtubePreview`, 30 min TTL) and persist every unit consumed into PostgreSQL table `youtube_quota_usage`. Enforce a configurable hard safety limit of **9,000 units/day** (leaving a 1,000-unit buffer below Google's 10,000 cap); calls exceeding the guard fail cleanly with HTTP `503 Service Unavailable`.

## Alternatives Considered

| Alternative | Pros | Cons / Why Rejected |
|---|---|---|
| **Web scraping / `yt-dlp` metadata extraction** | No API key or 10,000-unit quota limit | Violates YouTube Terms of Service (NFR-6), brittle against DOM changes, IP blocking risk |
| **YouTube Data API `search.list` for discovery** | Automatic discovery of unknown channels | Costs 100 units/request (only 100 calls/day total); quickly exhausts NFR-3 budget |
| **Self-hosted video mirroring (S3 + HLS)** | Full control over playback and availability | Copyright infringement risk (NFR-6), high monthly cloud egress/storage cost |

## Trade-offs and Consequences

- **Positive:** 100% legal and YouTube ToS compliant; zero media hosting costs ($0/month); up to ~3,000 playlist imports/syncs per day within the free tier; deterministic testing via WireMock without burning live quota.
- **Negative / Risk:** Dependent on creators keeping videos public and embeddable; if a creator disables embedding, AniAtlas cannot play the episode inline.
- **Mitigation:** Scheduled sync (`FR-14`) checks `status.embeddable` and `available`, flags unavailable episodes (`FR-8`), and shows a direct "Watch on YouTube" fallback button in `YouTubePlayer.tsx`.

## Implementation Link

- URL parser: `backend/src/main/java/com/aniatlas/aggregation/YoutubeUrlParser.java`
- API client & batching: `backend/src/main/java/com/aniatlas/aggregation/YoutubeApiClient.java`
- Persistent quota guard: `backend/src/main/java/com/aniatlas/aggregation/YoutubeQuotaTracker.java`
- Frontend embed player: `frontend/src/components/YouTubePlayer.tsx`
- WireMock & parser tests: `backend/src/test/java/com/aniatlas/aggregation/YoutubeApiClientWireMockTest.java`, `YoutubeUrlParserTest.java`
