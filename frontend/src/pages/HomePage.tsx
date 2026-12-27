import { useState } from "react";
import { Link, useNavigate } from "react-router-dom";
import { useQuery } from "@tanstack/react-query";
import { Compass, Search, Sparkles, Upload } from "lucide-react";
import { api } from "../api/client";
import { TitleCard } from "../components/TitleCard";
import { useApp } from "../context/AppContext";

export function HomePage() {
  const { user } = useApp();
  const navigate = useNavigate();
  const [heroQuery, setHeroQuery] = useState("");
  const [guestGenres, setGuestGenres] = useState<string[]>(["horror", "comedy", "surreal"]);

  const { data: discover, isLoading } = useQuery({
    queryKey: ["discover"],
    queryFn: api.discover,
  });

  const { data: userRecs } = useQuery({
    queryKey: ["my-recommendations", user?.id],
    queryFn: () => api.myRecommendations(8),
    enabled: Boolean(user),
  });

  const { data: guestRecs } = useQuery({
    queryKey: ["guest-recommendations", guestGenres],
    queryFn: () => api.guestRecommendations(guestGenres, 4),
    enabled: !user && guestGenres.length > 0,
  });

  const toggleGuestGenre = (slug: string) => {
    setGuestGenres((prev) =>
      prev.includes(slug) ? prev.filter((g) => g !== slug) : [...prev, slug].slice(-4)
    );
  };

  const handleHeroSearch = (e: React.FormEvent) => {
    e.preventDefault();
    const q = heroQuery.trim();
    navigate(q ? `/catalog?q=${encodeURIComponent(q)}` : "/catalog");
  };

  return (
    <div className="space-y-10">
      {/* Hero */}
      <section className="desk-card relative overflow-hidden p-6 md:p-8">
        <div className="max-w-2xl space-y-4">
          <span className="font-mono-label inline-flex items-center gap-1.5 rounded-full bg-[var(--chip)] px-3 py-1 text-xs font-medium text-[var(--teal)]">
            <Compass className="h-3.5 w-3.5" />
            Independent Web Animation Catalogue
          </span>
          <h1 className="font-display text-2xl font-bold leading-tight md:text-4xl">
            Discover indie animation beyond the popularity algorithm
          </h1>
          <p className="text-[var(--muted)]">
            Structured genres, tags, episode tracking, side-by-side comparison, and explainable
            recommendations — with legal in-platform playback via the official YouTube embed player.
          </p>

          <form onSubmit={handleHeroSearch} className="flex flex-col gap-2 pt-1 sm:flex-row">
            <div className="relative flex-1">
              <Search className="pointer-events-none absolute left-3 top-1/2 h-4 w-4 -translate-y-1/2 text-[var(--muted)]" />
              <input
                type="search"
                value={heroQuery}
                onChange={(e) => setHeroQuery(e.target.value)}
                placeholder="Search Digital Circus, Lackadaisy, GLITCH, cyberpunk..."
                className="w-full rounded-lg border border-[var(--line)] bg-[var(--surface-alt)] py-2.5 pl-9 pr-3 text-sm focus:border-[var(--teal)] focus:outline-none"
              />
            </div>
            <button
              type="submit"
              className="rounded-lg bg-[var(--accent)] px-5 py-2.5 text-sm font-semibold text-[var(--accent-ink)] hover:opacity-90"
            >
              Search Catalog
            </button>
            <Link
              to="/submit"
              className="inline-flex items-center justify-center gap-1.5 rounded-lg border border-[var(--line)] bg-[var(--surface)] px-4 py-2.5 text-sm font-semibold hover:bg-[var(--chip)]"
            >
              <Upload className="h-4 w-4" />
              Submit Series
            </Link>
          </form>
        </div>
      </section>

      {/* Personalized or Guest Quick-Pick Recommendations */}
      <section className="space-y-4">
        <div className="flex flex-wrap items-center justify-between gap-2">
          <div>
            <h2 className="font-display flex items-center gap-2 text-lg font-bold">
              <Sparkles className="h-5 w-5 text-[var(--accent)]" />
              {user ? `Recommended for ${user.username}` : "Try Explainable Discovery"}
            </h2>
            <p className="text-sm text-[var(--muted)]">
              {user
                ? "TF-IDF genre & tag similarity from your ratings, lists, and favourite genres."
                : "Pick genres you enjoy — no black-box engagement traps."}
            </p>
          </div>
          {user && (
            <Link to="/lists" className="text-sm font-medium text-[var(--teal)] hover:underline">
              Tune preferences →
            </Link>
          )}
        </div>

        {!user && discover && (
          <div className="flex flex-wrap gap-1.5">
            {discover.genres.map((g) => {
              const active = guestGenres.includes(g.slug);
              return (
                <button
                  key={g.id}
                  type="button"
                  onClick={() => toggleGuestGenre(g.slug)}
                  aria-pressed={active}
                  className={`rounded-full border px-3 py-1 text-xs font-medium transition-colors ${
                    active
                      ? "border-[var(--teal)] bg-[var(--teal)] text-white"
                      : "border-[var(--line)] bg-[var(--surface)] text-[var(--ink)] hover:bg-[var(--chip)]"
                  }`}
                >
                  {g.name}
                </button>
              );
            })}
          </div>
        )}

        <div className="grid grid-cols-1 gap-5 sm:grid-cols-2 lg:grid-cols-4">
          {(user ? userRecs : guestRecs)?.slice(0, 4).map((rec) => (
            <TitleCard
              key={rec.title.id}
              title={rec.title}
              because={rec.because}
              matchScore={rec.similarity}
            />
          ))}
        </div>
      </section>

      {/* Hidden Gems */}
      <section className="space-y-4">
        <div className="flex items-center justify-between">
          <div>
            <h2 className="font-display text-lg font-bold">Hidden Indie Gems</h2>
            <p className="text-sm text-[var(--muted)]">
              High-craft independent shorts & series with fewer ratings — surfaced fairly.
            </p>
          </div>
          <Link to="/catalog?sort=hidden" className="text-sm font-medium text-[var(--teal)] hover:underline">
            Explore all →
          </Link>
        </div>
        {isLoading ? (
          <div className="desk-card p-8 text-center text-sm text-[var(--muted)]">Loading catalogue...</div>
        ) : (
          <div className="grid grid-cols-1 gap-5 sm:grid-cols-2 lg:grid-cols-4">
            {discover?.hiddenGems.slice(0, 4).map((t) => (
              <TitleCard key={t.id} title={t} />
            ))}
          </div>
        )}
      </section>

      {/* Top Rated */}
      <section className="space-y-4">
        <div className="flex items-center justify-between">
          <h2 className="font-display text-lg font-bold">Top Rated Independent Animation</h2>
          <Link to="/catalog?sort=rating" className="text-sm font-medium text-[var(--teal)] hover:underline">
            Full catalog →
          </Link>
        </div>
        <div className="grid grid-cols-1 gap-5 sm:grid-cols-2 lg:grid-cols-4">
          {discover?.topRated.slice(0, 4).map((t) => (
            <TitleCard key={t.id} title={t} />
          ))}
        </div>
      </section>
    </div>
  );
}
