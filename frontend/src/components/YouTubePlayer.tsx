import { AlertTriangle, ExternalLink } from "lucide-react";
import type { EpisodeDto } from "../types/api";

interface YouTubePlayerProps {
  titleName: string;
  episode: EpisodeDto | null;
}

/**
 * Official YouTube IFrame Player embed (FR-7, FR-8, NFR-6).
 * Zero video bytes are hosted or proxied by AniAtlas servers.
 */
export function YouTubePlayer({ titleName, episode }: YouTubePlayerProps) {
  if (!episode) {
    return (
      <div className="flex aspect-video w-full flex-col items-center justify-center rounded-xl border border-[var(--line)] bg-slate-950 p-6 text-center text-slate-300">
        <p className="text-sm">No episodes attached to this title yet.</p>
      </div>
    );
  }

  const youtubeWatchUrl = `https://www.youtube.com/watch?v=${encodeURIComponent(episode.youtubeVideoId)}`;

  if (!episode.available || !episode.embeddable) {
    return (
      <div className="flex aspect-video w-full flex-col items-center justify-center gap-3 rounded-xl border border-[var(--line)] bg-slate-950 p-6 text-center text-slate-200">
        <AlertTriangle className="h-10 w-10 text-amber-400" />
        <h3 className="font-display text-base">
          {!episode.available
            ? "Episode unavailable on YouTube"
            : "Embedding disabled by creator"}
        </h3>
        <p className="max-w-md text-sm text-slate-400">
          {!episode.available
            ? "This video was removed or made private by the uploader. Availability is tracked automatically."
            : "The creator restricted external embedding for this video. You can still watch it directly on YouTube."}
        </p>
        <a
          href={youtubeWatchUrl}
          target="_blank"
          rel="noopener noreferrer"
          className="inline-flex items-center gap-1.5 rounded-lg bg-[var(--accent)] px-4 py-2 text-sm font-semibold text-[var(--accent-ink)]"
        >
          Open on YouTube <ExternalLink className="h-4 w-4" />
        </a>
      </div>
    );
  }

  return (
    <div className="overflow-hidden rounded-xl border border-[var(--line)] bg-black shadow-md">
      <div className="aspect-video w-full">
        <iframe
          key={episode.youtubeVideoId}
          src={`https://www.youtube-nocookie.com/embed/${encodeURIComponent(episode.youtubeVideoId)}?rel=0`}
          title={`${titleName} — ${episode.name}`}
          allow="accelerometer; autoplay; clipboard-write; encrypted-media; gyroscope; picture-in-picture; web-share"
          allowFullScreen
          className="h-full w-full border-0"
        />
      </div>
      <div className="flex items-center justify-between bg-slate-950 px-4 py-2 text-xs text-slate-400">
        <span className="font-mono-label truncate">
          E{String(episode.number).padStart(2, "0")} · {episode.name}
        </span>
        <a
          href={youtubeWatchUrl}
          target="_blank"
          rel="noopener noreferrer"
          className="inline-flex shrink-0 items-center gap-1 text-slate-300 hover:text-white"
        >
          Watch on YouTube <ExternalLink className="h-3 w-3" />
        </a>
      </div>
    </div>
  );
}
