import { useState } from "react";
import { useMutation, useQuery, useQueryClient } from "@tanstack/react-query";
import { Check, RefreshCw, ShieldCheck, X } from "lucide-react";
import { api } from "../api/client";
import { useApp } from "../context/AppContext";
import type { ModerationStatus } from "../types/api";

export function ModerationPage() {
  const { user } = useApp();
  const qc = useQueryClient();
  const [statusTab, setStatusTab] = useState<ModerationStatus>("PENDING");
  const [syncMsg, setSyncMsg] = useState("");

  const isMod = user?.role === "MODERATOR";

  const { data: queue = [], isLoading } = useQuery({
    queryKey: ["moderation-queue", statusTab],
    queryFn: () => api.moderationQueue(statusTab),
    enabled: isMod,
  });

  const { data: quota } = useQuery({
    queryKey: ["quota"],
    queryFn: api.quotaStatus,
    enabled: isMod,
  });

  const approveMutation = useMutation({
    mutationFn: (id: number) => api.approveSubmission(id),
    onSuccess: () => {
      qc.invalidateQueries({ queryKey: ["moderation-queue"] });
      qc.invalidateQueries({ queryKey: ["titles"] });
      qc.invalidateQueries({ queryKey: ["discover"] });
    },
  });

  const rejectMutation = useMutation({
    mutationFn: (id: number) => api.rejectSubmission(id, "Rejected by moderator"),
    onSuccess: () => qc.invalidateQueries({ queryKey: ["moderation-queue"] }),
  });

  const syncMutation = useMutation({
    mutationFn: api.triggerSync,
    onSuccess: () => {
      setSyncMsg("Synchronization finished.");
      qc.invalidateQueries({ queryKey: ["quota"] });
      setTimeout(() => setSyncMsg(""), 4000);
    },
    onError: (err: Error) => setSyncMsg(`Sync note: ${err.message}`),
  });

  if (!isMod) {
    return (
      <div className="desk-card p-10 text-center text-sm text-[var(--muted)]">
        Moderator permissions required (403 Forbidden for non-moderators).
      </div>
    );
  }

  return (
    <div className="space-y-6">
      <div className="flex flex-wrap items-center justify-between gap-4">
        <div>
          <h1 className="font-display flex items-center gap-2 text-2xl font-bold">
            <ShieldCheck className="h-6 w-6 text-[var(--teal)]" /> Moderation & Quota Console
          </h1>
          <p className="text-sm text-[var(--muted)]">Review submitted indie animations and monitor YouTube API v3 quota.</p>
        </div>

        <div className="desk-card flex items-center gap-4 px-4 py-2.5 text-xs">
          <div>
            <div className="font-mono-label uppercase text-[var(--muted)]">YouTube Quota Today</div>
            <div className="font-mono-label text-sm font-bold">
              {quota ? `${quota.unitsUsed} / ${quota.dailyLimit} units` : "—"}
            </div>
          </div>
          <button
            type="button"
            disabled={syncMutation.isPending}
            onClick={() => syncMutation.mutate()}
            className="inline-flex items-center gap-1.5 rounded-lg border border-[var(--line)] px-3 py-1.5 font-semibold hover:bg-[var(--chip)]"
          >
            <RefreshCw className={`h-3.5 w-3.5 ${syncMutation.isPending ? "animate-spin" : ""}`} />
            Run Sync
          </button>
        </div>
      </div>

      {syncMsg && <div className="desk-card p-3 text-xs text-[var(--teal)]">{syncMsg}</div>}

      <div className="flex gap-2">
        {(["PENDING", "APPROVED", "REJECTED"] as ModerationStatus[]).map((st) => (
          <button
            key={st}
            type="button"
            onClick={() => setStatusTab(st)}
            className={`rounded-lg border px-3.5 py-1.5 text-xs font-semibold ${
              statusTab === st
                ? "border-[var(--ink)] bg-[var(--ink)] text-[var(--surface)]"
                : "border-[var(--line)] bg-[var(--surface)]"
            }`}
          >
            {st}
          </button>
        ))}
      </div>

      {isLoading ? (
        <div className="desk-card p-8 text-center text-sm text-[var(--muted)]">Loading queue...</div>
      ) : queue.length === 0 ? (
        <div className="desk-card p-10 text-center text-sm text-[var(--muted)]">
          No {statusTab.toLowerCase()} submissions right now.
        </div>
      ) : (
        <div className="space-y-3">
          {queue.map((item) => (
            <div key={item.id} className="desk-card flex flex-wrap items-center justify-between gap-4 p-4">
              <div className="min-w-0 flex-1">
                <div className="flex items-center gap-2">
                  <span className="font-semibold">{item.name}</span>
                  <span className="font-mono-label rounded bg-[var(--chip)] px-1.5 py-0.5 text-[10px]">
                    {item.format}
                  </span>
                  {item.submittedAsAuthor && (
                    <span className="font-mono-label rounded bg-[var(--teal)] px-1.5 py-0.5 text-[10px] text-white">
                      Official Creator
                    </span>
                  )}
                </div>
                <p className="mt-0.5 text-xs text-[var(--muted)]">
                  {item.authors.join(", ")} · {item.episodeCount} ep · {item.genres.map((g) => g.name).join(", ")}
                </p>
              </div>
              {statusTab === "PENDING" && (
                <div className="flex items-center gap-2">
                  <button
                    type="button"
                    onClick={() => approveMutation.mutate(item.id)}
                    className="inline-flex items-center gap-1 rounded-lg bg-[var(--teal)] px-3 py-1.5 text-xs font-semibold text-white"
                  >
                    <Check className="h-3.5 w-3.5" /> Approve
                  </button>
                  <button
                    type="button"
                    onClick={() => rejectMutation.mutate(item.id)}
                    className="inline-flex items-center gap-1 rounded-lg border border-[var(--accent)] px-3 py-1.5 text-xs font-semibold text-[var(--accent)]"
                  >
                    <X className="h-3.5 w-3.5" /> Reject
                  </button>
                </div>
              )}
            </div>
          ))}
        </div>
      )}
    </div>
  );
}
