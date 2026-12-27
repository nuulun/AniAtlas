import { useEffect, useState } from "react";
import { Link, useParams } from "react-router-dom";
import { useMutation, useQuery, useQueryClient } from "@tanstack/react-query";
import { ArrowLeft, Star } from "lucide-react";
import { api, formatDuration } from "../api/client";
import { RatingWidget } from "../components/RatingWidget";
import { YouTubePlayer } from "../components/YouTubePlayer";
import { useApp } from "../context/AppContext";
import type { ListType } from "../types/api";

const LIST_OPTIONS: { key: ListType; label: string }[] = [
  { key: "WATCHING", label: "Watching" },
  { key: "PLANNED", label: "Planned" },
  { key: "COMPLETED", label: "Completed" },
  { key: "DROPPED", label: "Dropped" },
];

export function TitlePage() {
  const { id } = useParams();
  const titleId = Number(id);
  const { user } = useApp();
  const qc = useQueryClient();

  const [seasonIdx, setSeasonIdx] = useState(0);
  const [episodeIdx, setEpisodeIdx] = useState(0);
  const [reviewText, setReviewText] = useState("");
  const [reviewError, setReviewError] = useState("");

  useEffect(() => {
    setSeasonIdx(0);
    setEpisodeIdx(0);
  }, [titleId]);

  const { data: title, isLoading, error } = useQuery({
    queryKey: ["title", titleId],
    queryFn: () => api.getTitle(titleId),
    enabled: Number.isFinite(titleId),
  });

  const { data: reviews = [] } = useQuery({
    queryKey: ["reviews", titleId],
    queryFn: () => api.listReviews(titleId),
    enabled: Number.isFinite(titleId),
  });

  const { data: myState } = useQuery({
    queryKey: ["my-title-state", titleId, user?.id],
    queryFn: () => api.myTitleState(titleId),
    enabled: Boolean(user) && Number.isFinite(titleId),
  });

  const rateMutation = useMutation({
    mutationFn: (score: number) => api.rateTitle(titleId, score),
    onSuccess: () => {
      qc.invalidateQueries({ queryKey: ["title", titleId] });
      qc.invalidateQueries({ queryKey: ["my-title-state", titleId] });
      qc.invalidateQueries({ queryKey: ["my-recommendations"] });
    },
  });

  const listMutation = useMutation({
    mutationFn: (listType: ListType) => api.upsertList(titleId, listType, episodeIdx + 1),
    onSuccess: () => {
      qc.invalidateQueries({ queryKey: ["my-title-state", titleId] });
      qc.invalidateQueries({ queryKey: ["my-lists"] });
      qc.invalidateQueries({ queryKey: ["my-recommendations"] });
    },
  });

  const reviewMutation = useMutation({
    mutationFn: (body: string) => api.createReview(titleId, body),
    onSuccess: () => {
      setReviewText("");
      setReviewError("");
      qc.invalidateQueries({ queryKey: ["reviews", titleId] });
    },
    onError: (err: Error) => setReviewError(err.message),
  });

  if (isLoading) return <div className="desk-card p-10 text-center text-sm text-[var(--muted)]">Loading title...</div>;
  if (error || !title) {
    return (
      <div className="desk-card p-10 text-center">
        <p className="text-sm text-[var(--muted)]">Title not found.</p>
        <Link to="/catalog" className="mt-3 inline-block text-sm font-semibold text-[var(--teal)]">
          ← Back to Catalog
        </Link>
      </div>
    );
  }

  const currentSeason = title.seasons[seasonIdx] ?? title.seasons[0];
  const currentEpisode = currentSeason?.episodes[episodeIdx] ?? currentSeason?.episodes[0] ?? null;

  return (
    <div className="space-y-5">
      <Link to="/catalog" className="font-mono-label inline-flex items-center gap-1 text-xs uppercase text-[var(--muted)] hover:text-[var(--ink)]">
        <ArrowLeft className="h-3.5 w-3.5" /> Back to Catalog
      </Link>

      <div className="grid grid-cols-1 gap-6 lg:grid-cols-[minmax(0,1fr)_340px]">
        {/* Left column: Player, Info, Rating/List, Reviews */}
        <div className="space-y-5">
          <YouTubePlayer titleName={title.name} episode={currentEpisode} />

          <div className="desk-card space-y-3 p-5">
            <div className="flex flex-wrap items-start justify-between gap-2">
              <div>
                <h1 className="font-display text-2xl font-bold">{title.name}</h1>
                <p className="mt-1 text-sm text-[var(--muted)]">
                  by {title.authors.map((a) => a.name).join(", ") || "Independent"} · {title.format} ·{" "}
                  {title.releaseYear} · {title.status}
                </p>
              </div>
              <div className="font-mono-label flex items-center gap-1.5 rounded-lg bg-[var(--surface-alt)] px-3 py-1.5 text-sm font-semibold">
                <Star className="h-4 w-4 fill-amber-400 text-amber-400" />
                {Number(title.avgRating).toFixed(2)}
                <span className="text-xs font-normal text-[var(--muted)]">({title.ratingCount})</span>
              </div>
            </div>

            {title.description && <p className="text-sm leading-relaxed text-[var(--ink)]/90">{title.description}</p>}

            <div className="flex flex-wrap gap-1.5 pt-1">
              {title.genres.map((g) => (
                <Link
                  key={g.id}
                  to={`/catalog?genre=${encodeURIComponent(g.slug)}`}
                  className="rounded-md bg-[var(--chip)] px-2.5 py-0.5 text-xs font-semibold hover:bg-[var(--teal)] hover:text-white"
                >
                  {g.name}
                </Link>
              ))}
              {title.tags.map((t) => (
                <Link
                  key={t.id}
                  to={`/catalog?tag=${encodeURIComponent(t.slug)}`}
                  className="rounded-md border border-[var(--line)] px-2 py-0.5 text-xs text-[var(--muted)] hover:text-[var(--ink)]"
                >
                  #{t.name}
                </Link>
              ))}
            </div>
          </div>

          {/* Rating & Watch List */}
          <div className="desk-card space-y-4 p-5">
            {user ? (
              <>
                <div>
                  <h2 className="font-mono-label mb-2 text-xs uppercase text-[var(--muted)]">
                    Your Rating (1–10)
                  </h2>
                  <RatingWidget
                    value={myState?.userRating ?? null}
                    disabled={rateMutation.isPending}
                    onRate={(s) => rateMutation.mutate(s)}
                  />
                </div>
                <div>
                  <h2 className="font-mono-label mb-2 text-xs uppercase text-[var(--muted)]">
                    Personal Watch List
                  </h2>
                  <div className="flex flex-wrap gap-2">
                    {LIST_OPTIONS.map((opt) => {
                      const active = myState?.listType === opt.key;
                      return (
                        <button
                          key={opt.key}
                          type="button"
                          aria-pressed={active}
                          onClick={() => listMutation.mutate(opt.key)}
                          className={`rounded-lg border px-3 py-1.5 text-xs font-semibold transition-colors ${
                            active
                              ? "border-[var(--ink)] bg-[var(--ink)] text-[var(--surface)]"
                              : "border-[var(--line)] bg-[var(--surface-alt)] hover:bg-[var(--chip)]"
                          }`}
                        >
                          {opt.label}
                        </button>
                      );
                    })}
                  </div>
                </div>
              </>
            ) : (
              <p className="text-sm text-[var(--muted)]">
                <Link to="/auth" className="font-semibold text-[var(--accent)] hover:underline">
                  Sign in
                </Link>{" "}
                to rate this title, track watched episodes, and get personalized recommendations.
              </p>
            )}
          </div>

          {/* Reviews */}
          <div className="desk-card space-y-4 p-5">
            <h2 className="font-display text-base font-bold">Viewer Reviews ({reviews.length})</h2>
            {user && (
              <form
                onSubmit={(e) => {
                  e.preventDefault();
                  if (reviewText.trim().length < 10) {
                    setReviewError("Please write at least 10 characters.");
                    return;
                  }
                  reviewMutation.mutate(reviewText.trim());
                }}
                className="space-y-2"
              >
                <textarea
                  rows={3}
                  value={reviewText}
                  onChange={(e) => setReviewText(e.target.value)}
                  placeholder="Share why this animation stands out (story, art style, pacing)..."
                  className="w-full rounded-lg border border-[var(--line)] bg-[var(--surface-alt)] p-2.5 text-sm"
                />
                {reviewError && <p className="text-xs text-[var(--accent)]">{reviewError}</p>}
                <button
                  type="submit"
                  disabled={reviewMutation.isPending}
                  className="rounded-lg bg-[var(--teal)] px-4 py-1.5 text-xs font-semibold text-white hover:opacity-90"
                >
                  Post Review
                </button>
              </form>
            )}

            {reviews.length > 0 ? (
              <div className="divide-y divide-[var(--line)]">
                {reviews.map((r) => (
                  <div key={r.id} className="py-3 text-sm">
                    <div className="mb-1 flex items-center gap-2">
                      <span className="font-semibold">{r.username}</span>
                      {r.userScore !== null && (
                        <span className="font-mono-label rounded bg-[var(--chip)] px-1.5 py-0.5 text-xs">
                          ★ {r.userScore}/10
                        </span>
                      )}
                      <span className="ml-auto text-xs text-[var(--muted)]">
                        {new Date(r.createdAt).toLocaleDateString()}
                      </span>
                    </div>
                    <p className="text-[var(--ink)]/90">{r.body}</p>
                  </div>
                ))}
              </div>
            ) : (
              <p className="text-sm text-[var(--muted)]">No reviews yet. Be the first to review!</p>
            )}
          </div>
        </div>

        {/* Right rail: Exposure Sheet Episode List & Metadata */}
        <aside className="space-y-5">
          <div className="desk-card p-4">
            <div className="mb-3 flex items-center justify-between">
              <h2 className="font-display text-base font-bold">Exposure Sheet</h2>
              <span className="font-mono-label text-xs text-[var(--muted)]">
                {title.episodeCount} ep · {formatDuration(title.totalDurationSec)}
              </span>
            </div>

            {title.seasons.length > 1 && (
              <div className="mb-3 flex flex-wrap gap-1">
                {title.seasons.map((s, idx) => (
                  <button
                    key={s.id}
                    type="button"
                    onClick={() => {
                      setSeasonIdx(idx);
                      setEpisodeIdx(0);
                    }}
                    className={`rounded-md px-2.5 py-1 text-xs font-medium ${
                      idx === seasonIdx
                        ? "bg-[var(--ink)] text-[var(--surface)]"
                        : "bg-[var(--chip)] text-[var(--muted)]"
                    }`}
                  >
                    {s.name}
                  </button>
                ))}
              </div>
            )}

            <ol className="divide-y divide-[var(--line)]">
              {currentSeason?.episodes.map((ep, idx) => {
                const active = idx === episodeIdx;
                return (
                  <li key={ep.id}>
                    <button
                      type="button"
                      onClick={() => setEpisodeIdx(idx)}
                      aria-current={active ? "true" : undefined}
                      className={`grid w-full grid-cols-[38px_1fr_auto] items-center gap-2 py-2.5 text-left text-sm transition-colors ${
                        active ? "font-semibold text-[var(--accent)]" : "hover:text-[var(--teal)]"
                      }`}
                    >
                      <span className="font-mono-label text-xs text-[var(--muted)]">
                        E{String(ep.number).padStart(2, "0")}
                      </span>
                      <span className="truncate">
                        {ep.name}
                        {!ep.available && (
                          <span className="font-mono-label ml-1.5 rounded bg-[var(--warn-bg)] px-1 py-0.5 text-[10px] text-[var(--warn)]">
                            unavailable
                          </span>
                        )}
                      </span>
                      <span className="font-mono-label text-xs text-[var(--muted)]">
                        {formatDuration(ep.durationSec)}
                      </span>
                    </button>
                  </li>
                );
              })}
            </ol>
          </div>

          <div className="desk-card p-4 text-sm">
            <dl className="grid grid-cols-[auto_1fr] gap-x-4 gap-y-2">
              <dt className="text-[var(--muted)]">Source</dt>
              <dd className="font-mono-label text-xs uppercase">{title.sourceType}</dd>
              <dt className="text-[var(--muted)]">Seasons</dt>
              <dd>{title.seasons.length}</dd>
              <dt className="text-[var(--muted)]">Total runtime</dt>
              <dd>{formatDuration(title.totalDurationSec)}</dd>
              <dt className="text-[var(--muted)]">Release year</dt>
              <dd>{title.releaseYear}</dd>
            </dl>
          </div>
        </aside>
      </div>
    </div>
  );
}
