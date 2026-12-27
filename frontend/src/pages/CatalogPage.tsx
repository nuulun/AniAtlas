import { useEffect, useState } from "react";
import { useSearchParams } from "react-router-dom";
import { useQuery } from "@tanstack/react-query";
import { RotateCcw, Search } from "lucide-react";
import { api } from "../api/client";
import { TitleCard } from "../components/TitleCard";
import type { TitleFormat, TitleStatus } from "../types/api";

const FORMATS: TitleFormat[] = ["SERIES", "FILM", "SHORT"];
const STATUSES: TitleStatus[] = ["ONGOING", "COMPLETED", "HIATUS"];

export function CatalogPage() {
  const [searchParams, setSearchParams] = useSearchParams();
  const [qInput, setQInput] = useState(searchParams.get("q") ?? "");

  const q = searchParams.get("q") ?? "";
  const genres = searchParams.getAll("genre");
  const tags = searchParams.getAll("tag");
  const formats = searchParams.getAll("format") as TitleFormat[];
  const statuses = searchParams.getAll("status") as TitleStatus[];
  const sort = searchParams.get("sort") ?? (q ? "relevance" : "rating");
  const page = Number(searchParams.get("page") ?? "0");

  // Debounce search text into URL params
  useEffect(() => {
    const timer = setTimeout(() => {
      const next = new URLSearchParams(searchParams);
      if (qInput.trim()) next.set("q", qInput.trim());
      else next.delete("q");
      next.delete("page");
      if (next.toString() !== searchParams.toString()) {
        setSearchParams(next, { replace: true });
      }
    }, 250);
    return () => clearTimeout(timer);
  }, [qInput]);

  const { data: allGenres = [] } = useQuery({ queryKey: ["genres"], queryFn: api.listGenres });
  const { data: allTags = [] } = useQuery({ queryKey: ["tags"], queryFn: api.listTags });

  const { data, isLoading, isFetching } = useQuery({
    queryKey: ["titles", { q, genres, tags, formats, statuses, sort, page }],
    queryFn: () =>
      api.searchTitles({
        q: q || undefined,
        genres,
        tags,
        formats,
        statuses,
        sort,
        page,
        size: 16,
      }),
  });

  const toggleMultiParam = (key: string, value: string) => {
    const next = new URLSearchParams(searchParams);
    const current = next.getAll(key);
    next.delete(key);
    if (current.includes(value)) {
      current.filter((v) => v !== value).forEach((v) => next.append(key, v));
    } else {
      [...current, value].forEach((v) => next.append(key, v));
    }
    next.delete("page");
    setSearchParams(next);
  };

  const updateSingleParam = (key: string, value: string) => {
    const next = new URLSearchParams(searchParams);
    if (value) next.set(key, value);
    else next.delete(key);
    if (key !== "page") next.delete("page");
    setSearchParams(next);
  };

  const resetAll = () => {
    setQInput("");
    setSearchParams({});
  };

  return (
    <div className="space-y-6">
      <div>
        <h1 className="font-display text-2xl font-bold">Independent Animation Catalog</h1>
        <p className="text-sm text-[var(--muted)]">
          Full-text search (English & Cyrillic, typo-tolerant) with combinable genre, tag, format, and status filters.
        </p>
      </div>

      <div className="grid grid-cols-1 gap-6 lg:grid-cols-[260px_minmax(0,1fr)]">
        {/* Filter Rail */}
        <aside className="desk-card h-fit space-y-5 p-4" aria-label="Catalog filters">
          <div>
            <label htmlFor="catalog-search" className="font-mono-label mb-1.5 block text-[11px] uppercase text-[var(--muted)]">
              Search
            </label>
            <div className="relative">
              <Search className="pointer-events-none absolute left-2.5 top-1/2 h-4 w-4 -translate-y-1/2 text-[var(--muted)]" />
              <input
                id="catalog-search"
                type="search"
                value={qInput}
                onChange={(e) => setQInput(e.target.value)}
                placeholder="Title, author, keyword..."
                className="w-full rounded-lg border border-[var(--line)] bg-[var(--surface-alt)] py-2 pl-8 pr-2.5 text-sm"
              />
            </div>
          </div>

          <div>
            <div className="font-mono-label mb-1.5 text-[11px] uppercase text-[var(--muted)]">Genres (match all)</div>
            <div className="flex flex-wrap gap-1.5">
              {allGenres.map((g) => {
                const active = genres.includes(g.slug);
                return (
                  <button
                    key={g.id}
                    type="button"
                    aria-pressed={active}
                    onClick={() => toggleMultiParam("genre", g.slug)}
                    className={`rounded-full border px-2.5 py-0.5 text-xs font-medium ${
                      active
                        ? "border-[var(--teal)] bg-[var(--teal)] text-white"
                        : "border-[var(--line)] bg-[var(--surface-alt)] hover:bg-[var(--chip)]"
                    }`}
                  >
                    {g.name}
                  </button>
                );
              })}
            </div>
          </div>

          <div>
            <div className="font-mono-label mb-1.5 text-[11px] uppercase text-[var(--muted)]">Format</div>
            <div className="flex flex-wrap gap-1.5">
              {FORMATS.map((f) => {
                const active = formats.includes(f);
                return (
                  <button
                    key={f}
                    type="button"
                    aria-pressed={active}
                    onClick={() => toggleMultiParam("format", f)}
                    className={`rounded-full border px-2.5 py-0.5 text-xs font-medium ${
                      active
                        ? "border-[var(--accent)] bg-[var(--accent)] text-[var(--accent-ink)]"
                        : "border-[var(--line)] bg-[var(--surface-alt)] hover:bg-[var(--chip)]"
                    }`}
                  >
                    {f}
                  </button>
                );
              })}
            </div>
          </div>

          <div>
            <div className="font-mono-label mb-1.5 text-[11px] uppercase text-[var(--muted)]">Status</div>
            <div className="flex flex-wrap gap-1.5">
              {STATUSES.map((s) => {
                const active = statuses.includes(s);
                return (
                  <button
                    key={s}
                    type="button"
                    aria-pressed={active}
                    onClick={() => toggleMultiParam("status", s)}
                    className={`rounded-full border px-2.5 py-0.5 text-xs font-medium ${
                      active
                        ? "border-[var(--ink)] bg-[var(--ink)] text-[var(--surface)]"
                        : "border-[var(--line)] bg-[var(--surface-alt)] hover:bg-[var(--chip)]"
                    }`}
                  >
                    {s}
                  </button>
                );
              })}
            </div>
          </div>

          <div>
            <div className="font-mono-label mb-1.5 text-[11px] uppercase text-[var(--muted)]">Tags</div>
            <div className="flex flex-wrap gap-1">
              {allTags.slice(0, 14).map((t) => {
                const active = tags.includes(t.slug);
                return (
                  <button
                    key={t.id}
                    type="button"
                    aria-pressed={active}
                    onClick={() => toggleMultiParam("tag", t.slug)}
                    className={`rounded border px-2 py-0.5 text-[11px] ${
                      active
                        ? "border-[var(--teal)] bg-[var(--teal)] text-white"
                        : "border-[var(--line)] bg-[var(--surface-alt)] text-[var(--muted)] hover:text-[var(--ink)]"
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
            onClick={resetAll}
            className="inline-flex w-full items-center justify-center gap-1.5 rounded-lg border border-[var(--line)] py-1.5 text-xs font-medium text-[var(--muted)] hover:bg-[var(--chip)] hover:text-[var(--ink)]"
          >
            <RotateCcw className="h-3.5 w-3.5" /> Reset all filters
          </button>
        </aside>

        {/* Results Grid */}
        <div className="space-y-4">
          <div className="flex flex-wrap items-center justify-between gap-2">
            <span className="text-sm text-[var(--muted)]">
              {isLoading ? "Searching..." : `${data?.totalElements ?? 0} titles found`}
              {isFetching && !isLoading ? " · updating..." : ""}
            </span>
            <div className="flex items-center gap-2">
              <label htmlFor="sort-select" className="font-mono-label text-xs uppercase text-[var(--muted)]">
                Sort
              </label>
              <select
                id="sort-select"
                value={sort}
                onChange={(e) => updateSingleParam("sort", e.target.value)}
                className="rounded-lg border border-[var(--line)] bg-[var(--surface)] px-2.5 py-1.5 text-sm"
              >
                {q && <option value="relevance">Relevance</option>}
                <option value="rating">Highest Rating</option>
                <option value="hidden">Hidden Gems</option>
                <option value="year">Release Year</option>
                <option value="added">Recently Added</option>
              </select>
            </div>
          </div>

          {data && data.content.length > 0 ? (
            <>
              <div className="grid grid-cols-1 gap-5 sm:grid-cols-2 xl:grid-cols-3">
                {data.content.map((title) => (
                  <TitleCard key={title.id} title={title} />
                ))}
              </div>
              {data.totalPages > 1 && (
                <div className="flex items-center justify-center gap-2 pt-4">
                  <button
                    type="button"
                    disabled={page <= 0}
                    onClick={() => updateSingleParam("page", String(page - 1))}
                    className="rounded-lg border border-[var(--line)] bg-[var(--surface)] px-3 py-1.5 text-sm disabled:opacity-40"
                  >
                    Previous
                  </button>
                  <span className="font-mono-label text-xs text-[var(--muted)]">
                    Page {page + 1} / {data.totalPages}
                  </span>
                  <button
                    type="button"
                    disabled={page + 1 >= data.totalPages}
                    onClick={() => updateSingleParam("page", String(page + 1))}
                    className="rounded-lg border border-[var(--line)] bg-[var(--surface)] px-3 py-1.5 text-sm disabled:opacity-40"
                  >
                    Next
                  </button>
                </div>
              )}
            </>
          ) : (
            !isLoading && (
              <div className="desk-card p-10 text-center text-sm text-[var(--muted)]">
                No titles match these filters. Try removing a genre or clearing your search query.
              </div>
            )
          )}
        </div>
      </div>
    </div>
  );
}
