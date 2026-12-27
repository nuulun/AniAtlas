import { useState } from "react";
import { Link } from "react-router-dom";
import { useMutation, useQuery } from "@tanstack/react-query";
import { CheckCircle2, Sparkles, Upload } from "lucide-react";
import { api, formatDuration } from "../api/client";
import { useApp } from "../context/AppContext";
import type { PreviewResponse, TitleFormat, TitleStatus } from "../types/api";

export function SubmitPage() {
  const { user } = useApp();
  const [url, setUrl] = useState("");
  const [preview, setPreview] = useState<PreviewResponse | null>(null);
  const [customName, setCustomName] = useState("");
  const [format, setFormat] = useState<TitleFormat>("SERIES");
  const [status, setStatus] = useState<TitleStatus>("ONGOING");
  const [selectedGenres, setSelectedGenres] = useState<string[]>([]);
  const [selectedTags, setSelectedTags] = useState<string[]>([]);
  const [errorMsg, setErrorMsg] = useState("");
  const [submittedId, setSubmittedId] = useState<number | null>(null);

  const { data: genres = [] } = useQuery({ queryKey: ["genres"], queryFn: api.listGenres });
  const { data: tags = [] } = useQuery({ queryKey: ["tags"], queryFn: api.listTags });

  const previewMutation = useMutation({
    mutationFn: () => api.previewSubmission(url.trim()),
    onSuccess: (data) => {
      setErrorMsg("");
      setPreview(data);
      setCustomName(data.suggestedName);
      setFormat(data.suggestedFormat);
      setStatus(data.sourceType === "VIDEO" ? "COMPLETED" : "ONGOING");
    },
    onError: (err: Error) => {
      setPreview(null);
      setErrorMsg(err.message);
    },
  });

  const submitMutation = useMutation({
    mutationFn: () =>
      api.submitTitle({
        youtubeUrl: url.trim(),
        customName: customName.trim() || undefined,
        format,
        status,
        genreSlugs: selectedGenres,
        tagSlugs: selectedTags,
      }),
    onSuccess: (created) => {
      setErrorMsg("");
      setSubmittedId(created.id);
    },
    onError: (err: Error) => setErrorMsg(err.message),
  });

  if (!user) {
    return (
      <div className="desk-card p-10 text-center space-y-2">
        <h1 className="font-display text-xl font-bold">Submit an Independent Animation</h1>
        <p className="text-sm text-[var(--muted)]">
          <Link to="/auth" className="font-semibold text-[var(--accent)] underline">Sign in</Link> as a Viewer or Creator to submit a YouTube playlist or standalone short/film.
        </p>
      </div>
    );
  }

  const toggleItem = (list: string[], setList: (v: string[]) => void, slug: string) => {
    setList(list.includes(slug) ? list.filter((x) => x !== slug) : [...list, slug]);
  };

  return (
    <div className="mx-auto max-w-3xl space-y-6">
      <div>
        <h1 className="font-display text-2xl font-bold">Submit via YouTube URL</h1>
        <p className="text-sm text-[var(--muted)]">
          Paste either a <b>YouTube Playlist URL</b> (series) or a <b>Single Video URL</b> (short/film). Metadata is fetched via YouTube Data API v3 and sent to the moderation queue.
        </p>
      </div>

      {submittedId ? (
        <div className="desk-card space-y-3 p-6 text-center">
          <CheckCircle2 className="mx-auto h-10 w-10 text-[var(--teal)]" />
          <h2 className="font-display text-lg font-bold">Submitted for Moderation (PENDING)</h2>
          <p className="text-sm text-[var(--muted)]">
            Submission #{submittedId} is now in the moderator queue. Once approved, it will appear in the public catalogue.
          </p>
          <button
            type="button"
            onClick={() => {
              setSubmittedId(null);
              setPreview(null);
              setUrl("");
              setSelectedGenres([]);
              setSelectedTags([]);
            }}
            className="rounded-lg bg-[var(--accent)] px-4 py-2 text-sm font-semibold text-[var(--accent-ink)]"
          >
            Submit Another
          </button>
        </div>
      ) : (
        <div className="desk-card space-y-5 p-6">
          <div className="space-y-2">
            <label htmlFor="yt-url" className="font-mono-label text-xs uppercase text-[var(--muted)]">
              YouTube Playlist or Video URL
            </label>
            <div className="flex flex-col gap-2 sm:flex-row">
              <input
                id="yt-url"
                type="url"
                value={url}
                onChange={(e) => setUrl(e.target.value)}
                placeholder="https://www.youtube.com/playlist?list=... or https://youtu.be/..."
                className="flex-1 rounded-lg border border-[var(--line)] bg-[var(--surface-alt)] px-3 py-2 text-sm"
              />
              <button
                type="button"
                disabled={!url.trim() || previewMutation.isPending}
                onClick={() => previewMutation.mutate()}
                className="inline-flex items-center justify-center gap-1.5 rounded-lg bg-[var(--teal)] px-4 py-2 text-sm font-semibold text-white disabled:opacity-40"
              >
                <Sparkles className="h-4 w-4" />
                {previewMutation.isPending ? "Fetching..." : "Preview Import"}
              </button>
            </div>
          </div>

          {errorMsg && (
            <div className="rounded-lg border border-[var(--accent)]/40 bg-[var(--accent)]/10 p-3 text-sm text-[var(--accent)]">
              {errorMsg}
            </div>
          )}

          {preview && (
            <div className="rounded-xl border border-[var(--line)] bg-[var(--surface-alt)] p-4 space-y-3">
              <div className="flex flex-wrap items-center justify-between gap-2">
                <div>
                  <span className="font-mono-label rounded bg-[var(--chip)] px-2 py-0.5 text-[11px] uppercase">
                    {preview.sourceType}
                  </span>
                  <h3 className="mt-1 font-semibold">{preview.suggestedName}</h3>
                  <p className="text-xs text-[var(--muted)]">
                    Channel: {preview.channelTitle} · {preview.episodes.length} episode(s) · {preview.releaseYear}
                  </p>
                </div>
                <div className="font-mono-label text-right text-xs text-[var(--muted)]">
                  <div>Cost: +{preview.quotaUnitsConsumed} quota units</div>
                  <div>Daily budget: {preview.quotaStatus.unitsUsed} / {preview.quotaStatus.dailyLimit}</div>
                </div>
              </div>
              {preview.alreadyExists && (
                <p className="text-xs font-semibold text-[var(--accent)]">
                  This source is already catalogued (duplicate submission will be rejected with 409).
                </p>
              )}
              <ul className="max-h-40 divide-y divide-[var(--line)] overflow-y-auto text-xs">
                {preview.episodes.map((ep) => (
                  <li key={ep.videoId} className="flex justify-between py-1.5">
                    <span className="truncate">E{String(ep.number).padStart(2, "0")} · {ep.name}</span>
                    <span className="font-mono-label text-[var(--muted)]">{formatDuration(ep.durationSec)}</span>
                  </li>
                ))}
              </ul>
            </div>
          )}

          <div className="grid grid-cols-1 gap-4 sm:grid-cols-3">
            <div className="sm:col-span-3">
              <label htmlFor="custom-name" className="font-mono-label mb-1 block text-xs uppercase text-[var(--muted)]">
                Title Name (optional override)
              </label>
              <input
                id="custom-name"
                type="text"
                value={customName}
                onChange={(e) => setCustomName(e.target.value)}
                placeholder="Leave blank to use YouTube title"
                className="w-full rounded-lg border border-[var(--line)] bg-[var(--surface-alt)] px-3 py-2 text-sm"
              />
            </div>
            <div>
              <label className="font-mono-label mb-1 block text-xs uppercase text-[var(--muted)]">Format</label>
              <select
                value={format}
                onChange={(e) => setFormat(e.target.value as TitleFormat)}
                className="w-full rounded-lg border border-[var(--line)] bg-[var(--surface-alt)] px-2.5 py-2 text-sm"
              >
                <option value="SERIES">Series</option>
                <option value="SHORT">Short</option>
                <option value="FILM">Film</option>
              </select>
            </div>
            <div>
              <label className="font-mono-label mb-1 block text-xs uppercase text-[var(--muted)]">Status</label>
              <select
                value={status}
                onChange={(e) => setStatus(e.target.value as TitleStatus)}
                className="w-full rounded-lg border border-[var(--line)] bg-[var(--surface-alt)] px-2.5 py-2 text-sm"
              >
                <option value="ONGOING">Ongoing</option>
                <option value="COMPLETED">Completed</option>
                <option value="HIATUS">Hiatus</option>
              </select>
            </div>
          </div>

          <div>
            <div className="font-mono-label mb-1.5 text-xs uppercase text-[var(--muted)]">Genres (select ≥ 1)</div>
            <div className="flex flex-wrap gap-1.5">
              {genres.map((g) => {
                const active = selectedGenres.includes(g.slug);
                return (
                  <button
                    key={g.id}
                    type="button"
                    onClick={() => toggleItem(selectedGenres, setSelectedGenres, g.slug)}
                    className={`rounded-full border px-3 py-1 text-xs font-medium ${
                      active
                        ? "border-[var(--teal)] bg-[var(--teal)] text-white"
                        : "border-[var(--line)] bg-[var(--surface-alt)]"
                    }`}
                  >
                    {g.name}
                  </button>
                );
              })}
            </div>
          </div>

          <div>
            <div className="font-mono-label mb-1.5 text-xs uppercase text-[var(--muted)]">Tags (optional)</div>
            <div className="flex flex-wrap gap-1">
              {tags.map((t) => {
                const active = selectedTags.includes(t.slug);
                return (
                  <button
                    key={t.id}
                    type="button"
                    onClick={() => toggleItem(selectedTags, setSelectedTags, t.slug)}
                    className={`rounded border px-2 py-0.5 text-xs ${
                      active
                        ? "border-[var(--accent)] bg-[var(--accent)] text-[var(--accent-ink)]"
                        : "border-[var(--line)] bg-[var(--surface-alt)] text-[var(--muted)]"
                    }`}
                  >
                    #{t.name}
                  </button>
                );
              })}
            </div>
          </div>

          <button
            type="button"
            disabled={!url.trim() || selectedGenres.length === 0 || submitMutation.isPending}
            onClick={() => submitMutation.mutate()}
            className="inline-flex items-center gap-2 rounded-lg bg-[var(--accent)] px-5 py-2.5 text-sm font-semibold text-[var(--accent-ink)] disabled:opacity-40"
          >
            <Upload className="h-4 w-4" />
            {submitMutation.isPending ? "Submitting..." : "Submit to Moderation Queue"}
          </button>
        </div>
      )}
    </div>
  );
}
