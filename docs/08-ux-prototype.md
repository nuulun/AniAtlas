# 8. UX / Prototype

**Interactive prototype (React):** [`prototype/`](../prototype). It is built with React 18, React Router and Vite, the same stack and component structure planned for `frontend/` (see [Section 5.4](05-technology-comparison.md)).
- Open [`prototype/demo.html`](../prototype/demo.html) in a browser. It is a single-file build and needs no installation.
- Or run it from source: `cd prototype && npm install && npm run dev`.

The prototype uses fictional sample titles. The YouTube player is shown as a placeholder. In the real system this area is the official YouTube IFrame player.

## 8.1 Key user scenarios covered

| Screen | Scenario | Use case | Requirements | What to try |
|---|---|---|---|---|
| Catalogue | Find a title by genre, format and status; search by name or author; sort | UC-1 | FR-4, FR-5, FR-6 | Select *Horror* + *Comedy*, then *Series* |
| Title page | View metadata, switch episodes, see an unavailable episode, rate 1–10, add to a list, read reviews | UC-2, UC-3, UC-5, UC-6 | FR-3, FR-7, FR-8, FR-10, FR-11 | Open *The Quiet Floor* → Tape 3 |
| Compare | Compare 2–3 titles side by side; highest rating highlighted | UC-7 | FR-12 | Mark titles with “+ Compare” in the catalogue |
| My lists | Recommendations with “because you like …” explanations; lists with episode progress | UC-6, UC-10 | FR-11, FR-16…FR-18 | Switch between list tabs |
| Submit a series | Paste a playlist URL, see the imported preview and quota usage, send to the moderator | UC-8 | FR-13, FR-15 | Clear the URL and press Import to see the validation error |

## 8.2 Component structure

| Component | Used in | Becomes in `frontend/` |
|---|---|---|
| `TitleCard`, `Poster` | Catalogue | Same components, data from `GET /api/titles` |
| `ChipGroup` (filters) | Catalogue | Same, filter state in URL query parameters |
| `YouTubePlayer` | Title page | Wrapper over the YouTube IFrame Player API |
| `RatingWidget` | Title page | Same, calls `PUT /api/titles/{id}/rating` |
| `recommend()` | My lists | Replaced by `GET /api/me/recommendations` |

## 8.3 Interaction with the external system (YouTube)

| Direction | Call | Input | Output |
|---|---|---|---|
| Backend → Data API | `playlists.list?id=<playlistId>&part=snippet` | Playlist ID from the submitted URL | Title, description, thumbnails, channel |
| Backend → Data API | `playlistItems.list?playlistId=…&maxResults=50` | Playlist ID | Video IDs in order → episodes |
| Backend → Data API | `videos.list?id=<up to 50 ids>&part=contentDetails,status` | Video IDs | Duration, `embeddable`, availability |
| Browser → IFrame Player | `https://www.youtube.com/embed/<videoId>` | Video ID | Playback served by YouTube |

The REST API between the web client and the backend, with request and response examples, is in [api.md](api.md).

## 8.4 Next steps

- Show the prototype to interview respondents (Section 2, question 10) and record their feedback.
- Build high-fidelity mockups in Figma for the screens that change after the feedback.
