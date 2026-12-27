import { useEffect, useState } from "react";
import { Link } from "react-router-dom";
import { useMutation, useQuery, useQueryClient } from "@tanstack/react-query";
import { Plus, Sparkles, Trash2 } from "lucide-react";
import { api } from "../api/client";
import { TitleCard } from "../components/TitleCard";
import { useApp } from "../context/AppContext";
import type { ListType } from "../types/api";

const TABS: { key: ListType; label: string }[] = [
  { key: "WATCHING", label: "Watching" },
  { key: "PLANNED", label: "Planned" },
  { key: "COMPLETED", label: "Completed" },
  { key: "DROPPED", label: "Dropped" },
];

export function MyListsPage() {
  const { user, setSession } = useApp();
  const qc = useQueryClient();
  const [activeTab, setActiveTab] = useState<ListType>("WATCHING");
  const [selectedGenres, setSelectedGenres] = useState<string[]>([]);
  const [prefMsg, setPrefMsg] = useState("");

  useEffect(() => {
    if (user) {
      setSelectedGenres(user.preferredGenres.map((g) => g.slug));
    }
  }, [user]);

  const { data: lists = [] } = useQuery({
    queryKey: ["my-lists"],
    queryFn: api.myLists,
    enabled: Boolean(user),
  });

  const { data: recs = [] } = useQuery({
    queryKey: ["my-recommendations", user?.id],
    queryFn: () => api.myRecommendations(8),
    enabled: Boolean(user),
  });

  const { data: allGenres = [] } = useQuery({ queryKey: ["genres"], queryFn: api.listGenres });

  const progressMutation = useMutation({
    mutationFn: ({ titleId, listType, lastEpisode }: { titleId: number; listType: ListType; lastEpisode: number }) =>
      api.upsertList(titleId, listType, lastEpisode),
    onSuccess: () => qc.invalidateQueries({ queryKey: ["my-lists"] }),
  });

  const removeMutation = useMutation({
    mutationFn: (titleId: number) => api.removeFromList(titleId),
    onSuccess: () => {
      qc.invalidateQueries({ queryKey: ["my-lists"] });
      qc.invalidateQueries({ queryKey: ["my-recommendations"] });
    },
  });

  const prefMutation = useMutation({
    mutationFn: () => api.updatePreferences({ favouriteGenreSlugs: selectedGenres }),
    onSuccess: (auth) => {
      setSession(auth.token, auth.user);
      setPrefMsg("Preferences updated!");
      qc.invalidateQueries({ queryKey: ["my-recommendations"] });
      setTimeout(() => setPrefMsg(""), 2500);
    },
  });

  if (!user) {
    return (
      <div className="desk-card p-10 text-center">
        <p className="text-sm text-[var(--muted)]">
          Please <Link to="/auth" className="font-semibold text-[var(--accent)] underline">sign in</Link> to manage your lists and personalized recommendations.
        </p>
      </div>
    );
  }

  const filtered = lists.filter((e) => e.listType === activeTab);

  return (
    <div className="space-y-8">
      <div className="grid grid-cols-1 gap-6 lg:grid-cols-2">
        {/* Watch Lists */}
        <section className="desk-card space-y-4 p-5">
          <h1 className="font-display text-xl font-bold">My Watch Lists</h1>
          <div className="flex flex-wrap gap-1.5">
            {TABS.map((t) => {
              const count = lists.filter((e) => e.listType === t.key).length;
              return (
                <button
                  key={t.key}
                  type="button"
                  onClick={() => setActiveTab(t.key)}
                  className={`rounded-lg border px-3 py-1.5 text-xs font-semibold ${
                    activeTab === t.key
                      ? "border-[var(--ink)] bg-[var(--ink)] text-[var(--surface)]"
                      : "border-[var(--line)] bg-[var(--surface-alt)]"
                  }`}
                >
                  {t.label} ({count})
                </button>
              );
            })}
          </div>

          {filtered.length > 0 ? (
            <ul className="divide-y divide-[var(--line)]">
              {filtered.map((entry) => (
                <li key={entry.titleId} className="flex items-center justify-between gap-3 py-3">
                  <div className="min-w-0">
                    <Link to={`/titles/${entry.titleId}`} className="truncate font-semibold hover:text-[var(--accent)] block">
                      {entry.title.name}
                    </Link>
                    <span className="font-mono-label text-xs text-[var(--muted)]">
                      Ep {entry.lastEpisode} / {entry.title.episodeCount}
                      {entry.userRating ? ` · ★ ${entry.userRating}/10` : ""}
                    </span>
                  </div>
                  <div className="flex items-center gap-1.5">
                    <button
                      type="button"
                      onClick={() =>
                        progressMutation.mutate({
                          titleId: entry.titleId,
                          listType: entry.listType,
                          lastEpisode: Math.min(entry.title.episodeCount, entry.lastEpisode + 1),
                        })
                      }
                      className="inline-flex items-center gap-1 rounded border border-[var(--line)] px-2 py-1 text-xs hover:bg-[var(--chip)]"
                    >
                      <Plus className="h-3 w-3" /> Ep
                    </button>
                    <button
                      type="button"
                      onClick={() => removeMutation.mutate(entry.titleId)}
                      aria-label="Remove from list"
                      className="rounded p-1 text-[var(--muted)] hover:text-[var(--accent)]"
                    >
                      <Trash2 className="h-4 w-4" />
                    </button>
                  </div>
                </li>
              ))}
            </ul>
          ) : (
            <p className="py-6 text-center text-sm text-[var(--muted)]">No titles in {activeTab.toLowerCase()} yet.</p>
          )}
        </section>

        {/* Cold-start Favourite Genres Editor */}
        <section className="desk-card space-y-4 p-5">
          <div>
            <h2 className="font-display text-lg font-bold">Taste Profile (≥ 3 Genres)</h2>
            <p className="text-sm text-[var(--muted)]">
              Adjust your baseline genres anytime — recommendations recalculate immediately.
            </p>
          </div>
          <div className="flex flex-wrap gap-1.5">
            {allGenres.map((g) => {
              const active = selectedGenres.includes(g.slug);
              return (
                <button
                  key={g.id}
                  type="button"
                  onClick={() =>
                    setSelectedGenres((prev) =>
                      prev.includes(g.slug) ? prev.filter((s) => s !== g.slug) : [...prev, g.slug]
                    )
                  }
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
          <div className="flex items-center gap-3">
            <button
              type="button"
              disabled={selectedGenres.length < 3 || prefMutation.isPending}
              onClick={() => prefMutation.mutate()}
              className="rounded-lg bg-[var(--accent)] px-4 py-2 text-xs font-semibold text-[var(--accent-ink)] disabled:opacity-40"
            >
              Save Taste Profile
            </button>
            {prefMsg && <span className="text-xs font-medium text-[var(--teal)]">{prefMsg}</span>}
          </div>
        </section>
      </div>

      {/* Recommendations */}
      <section className="space-y-4">
        <h2 className="font-display flex items-center gap-2 text-lg font-bold">
          <Sparkles className="h-5 w-5 text-[var(--accent)]" /> Recommended For You
        </h2>
        <div className="grid grid-cols-1 gap-5 sm:grid-cols-2 lg:grid-cols-4">
          {recs.map((rec) => (
            <TitleCard key={rec.title.id} title={rec.title} because={rec.because} matchScore={rec.similarity} />
          ))}
        </div>
      </section>
    </div>
  );
}
