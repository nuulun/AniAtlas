import { Link } from "react-router-dom";
import { Scale, Star } from "lucide-react";
import { useApp } from "../context/AppContext";
import type { TitleSummaryDto } from "../types/api";

interface TitleCardProps {
  title: TitleSummaryDto;
  because?: string[];
  matchScore?: number;
}

export function TitleCard({ title, because, matchScore }: TitleCardProps) {
  const { compareIds, toggleCompare } = useApp();
  const isCompared = compareIds.includes(title.id);
  const compareFull = !isCompared && compareIds.length >= 3;

  return (
    <article className="desk-card group flex flex-col overflow-hidden transition-transform duration-150 hover:-translate-y-0.5">
      {/* Animator's cel peg holes bar */}
      <div className="cel-peg-bar" aria-hidden="true">
        <span className="cel-peg" />
        <span className="cel-peg round" />
        <span className="cel-peg" />
      </div>

      <Link to={`/titles/${title.id}`} className="relative block aspect-video w-full overflow-hidden bg-slate-900">
        {title.posterUrl ? (
          <img
            src={title.posterUrl}
            alt={title.name}
            loading="lazy"
            className="h-full w-full object-cover transition-transform duration-300 group-hover:scale-105"
          />
        ) : (
          <div className="flex h-full items-center justify-center p-3 text-center font-display text-sm text-white/80">
            {title.name}
          </div>
        )}
        <span className="font-mono-label absolute left-2 top-2 rounded bg-black/70 px-1.5 py-0.5 text-[10px] font-medium uppercase text-white">
          {title.format}
        </span>
        {title.submittedAsAuthor && (
          <span className="font-mono-label absolute right-2 top-2 rounded bg-[var(--teal)] px-1.5 py-0.5 text-[10px] font-semibold text-white">
            Creator
          </span>
        )}
        <span className="font-mono-label absolute bottom-2 right-2 flex items-center gap-1 rounded bg-black/75 px-1.5 py-0.5 text-xs font-semibold text-amber-300">
          <Star className="h-3 w-3 fill-amber-300" />
          {Number(title.avgRating).toFixed(1)}
        </span>
      </Link>

      <div className="flex flex-1 flex-col gap-2 p-3">
        <div>
          <Link
            to={`/titles/${title.id}`}
            className="line-clamp-1 font-semibold leading-snug hover:text-[var(--accent)]"
          >
            {title.name}
          </Link>
          <p className="mt-0.5 line-clamp-1 text-xs text-[var(--muted)]">
            {title.authors.join(", ") || "Independent"} · {title.releaseYear} · {title.episodeCount} ep
          </p>
        </div>

        <div className="flex flex-wrap gap-1">
          {title.genres.slice(0, 3).map((g) => (
            <span
              key={g.id}
              className="rounded bg-[var(--chip)] px-1.5 py-0.5 text-[11px] font-medium text-[var(--ink)]"
            >
              {g.name}
            </span>
          ))}
        </div>

        {because && because.length > 0 && (
          <p className="rounded-md bg-[var(--surface-alt)] px-2 py-1 text-xs text-[var(--muted)]">
            Because you like{" "}
            <span className="font-semibold text-[var(--teal)]">{because.join(" & ")}</span>
            {matchScore !== undefined && (
              <span className="font-mono-label ml-1 text-[10px] opacity-75">
                ({Math.round(matchScore * 100)}%)
              </span>
            )}
          </p>
        )}

        <div className="mt-auto flex items-center justify-between pt-1">
          <span className="font-mono-label text-[11px] uppercase text-[var(--muted)]">
            {title.status}
          </span>
          <button
            type="button"
            disabled={compareFull}
            aria-pressed={isCompared}
            onClick={() => toggleCompare(title.id)}
            className={`inline-flex items-center gap-1 rounded-md border px-2 py-0.5 text-xs font-medium transition-colors ${
              isCompared
                ? "border-[var(--ink)] bg-[var(--ink)] text-[var(--surface)]"
                : "border-[var(--line)] text-[var(--muted)] hover:text-[var(--ink)] disabled:opacity-40"
            }`}
          >
            <Scale className="h-3 w-3" />
            {isCompared ? "In Compare" : "Compare"}
          </button>
        </div>
      </div>
    </article>
  );
}
