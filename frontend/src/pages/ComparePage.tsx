import { Link } from "react-router-dom";
import { useQuery } from "@tanstack/react-query";
import { X } from "lucide-react";
import { api, formatDuration } from "../api/client";
import { useApp } from "../context/AppContext";

export function ComparePage() {
  const { compareIds, toggleCompare, clearCompare } = useApp();

  const { data: items = [], isLoading } = useQuery({
    queryKey: ["compare", compareIds],
    queryFn: () => api.compareTitles(compareIds),
    enabled: compareIds.length >= 2,
  });

  if (compareIds.length < 2) {
    return (
      <div className="desk-card p-10 text-center space-y-3">
        <h1 className="font-display text-xl font-bold">Side-by-Side Comparison</h1>
        <p className="text-sm text-[var(--muted)]">
          Select 2 or 3 titles from the Catalog using the <b>Compare</b> button on any card.
        </p>
        <Link
          to="/catalog"
          className="inline-block rounded-lg bg-[var(--accent)] px-4 py-2 text-sm font-semibold text-[var(--accent-ink)]"
        >
          Browse Catalog
        </Link>
      </div>
    );
  }

  const maxRating = Math.max(...items.map((i) => Number(i.avgRating)));
  const maxEpisodes = Math.max(...items.map((i) => i.episodeCount));
  const maxRuntime = Math.max(...items.map((i) => i.totalDurationSec));

  return (
    <div className="space-y-4">
      <div className="flex items-center justify-between">
        <div>
          <h1 className="font-display text-2xl font-bold">Compare Titles</h1>
          <p className="text-sm text-[var(--muted)]">Highest values per row are highlighted in teal.</p>
        </div>
        <button
          type="button"
          onClick={clearCompare}
          className="rounded-lg border border-[var(--line)] bg-[var(--surface)] px-3 py-1.5 text-xs font-medium"
        >
          Clear All
        </button>
      </div>

      {isLoading ? (
        <div className="desk-card p-8 text-center text-sm text-[var(--muted)]">Loading comparison...</div>
      ) : (
        <div className="desk-card overflow-x-auto">
          <table className="w-full min-w-[600px] border-collapse text-left text-sm">
            <thead>
              <tr className="border-b border-[var(--line)]">
                <th className="w-40 p-4 font-mono-label text-xs uppercase text-[var(--muted)]">Attribute</th>
                {items.map((item) => (
                  <th key={item.id} className="p-4 align-top">
                    <div className="flex items-start justify-between gap-2">
                      <Link to={`/titles/${item.id}`} className="font-display text-base font-bold hover:text-[var(--accent)]">
                        {item.name}
                      </Link>
                      <button
                        type="button"
                        onClick={() => toggleCompare(item.id)}
                        aria-label={`Remove ${item.name}`}
                        className="rounded p-1 text-[var(--muted)] hover:bg-[var(--chip)]"
                      >
                        <X className="h-4 w-4" />
                      </button>
                    </div>
                  </th>
                ))}
              </tr>
            </thead>
            <tbody className="divide-y divide-[var(--line)]">
              <tr>
                <th className="p-4 font-medium text-[var(--muted)]">Average Rating</th>
                {items.map((i) => (
                  <td key={i.id} className={`p-4 font-mono-label ${Number(i.avgRating) === maxRating ? "font-bold text-[var(--teal)]" : ""}`}>
                    ★ {Number(i.avgRating).toFixed(2)} ({i.ratingCount} votes)
                  </td>
                ))}
              </tr>
              <tr>
                <th className="p-4 font-medium text-[var(--muted)]">Format / Status</th>
                {items.map((i) => (
                  <td key={i.id} className="p-4">{i.format} · {i.status}</td>
                ))}
              </tr>
              <tr>
                <th className="p-4 font-medium text-[var(--muted)]">Release Year</th>
                {items.map((i) => (
                  <td key={i.id} className="p-4 font-mono-label">{i.releaseYear}</td>
                ))}
              </tr>
              <tr>
                <th className="p-4 font-medium text-[var(--muted)]">Episodes</th>
                {items.map((i) => (
                  <td key={i.id} className={`p-4 font-mono-label ${i.episodeCount === maxEpisodes ? "font-bold text-[var(--teal)]" : ""}`}>
                    {i.episodeCount} ({i.seasonCount} season{i.seasonCount === 1 ? "" : "s"})
                  </td>
                ))}
              </tr>
              <tr>
                <th className="p-4 font-medium text-[var(--muted)]">Total Runtime</th>
                {items.map((i) => (
                  <td key={i.id} className={`p-4 font-mono-label ${i.totalDurationSec === maxRuntime ? "font-bold text-[var(--teal)]" : ""}`}>
                    {formatDuration(i.totalDurationSec)}
                  </td>
                ))}
              </tr>
              <tr>
                <th className="p-4 font-medium text-[var(--muted)]">Creators</th>
                {items.map((i) => (
                  <td key={i.id} className="p-4">{i.authors.join(", ") || "—"}</td>
                ))}
              </tr>
              <tr>
                <th className="p-4 font-medium text-[var(--muted)]">Genres</th>
                {items.map((i) => (
                  <td key={i.id} className="p-4">{i.genres.join(", ")}</td>
                ))}
              </tr>
              <tr>
                <th className="p-4 font-medium text-[var(--muted)]">Tags</th>
                {items.map((i) => (
                  <td key={i.id} className="p-4 text-xs text-[var(--muted)]">
                    {i.tags.map((t) => `#${t}`).join(" ")}
                  </td>
                ))}
              </tr>
            </tbody>
          </table>
        </div>
      )}
    </div>
  );
}
