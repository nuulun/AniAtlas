import { Link } from "react-router-dom";
import { Scale, X } from "lucide-react";
import { useApp } from "../context/AppContext";

export function CompareBar() {
  const { compareIds, clearCompare } = useApp();
  if (compareIds.length === 0) return null;

  return (
    <div className="fixed bottom-4 left-1/2 z-40 -translate-x-1/2">
      <div className="desk-card flex items-center gap-3 px-4 py-2.5 shadow-2xl">
        <Scale className="h-4 w-4 text-[var(--teal)]" />
        <span className="text-sm font-medium">
          {compareIds.length} / 3 selected for comparison
        </span>
        <Link
          to="/compare"
          className={`rounded-lg px-3 py-1 text-xs font-semibold ${
            compareIds.length >= 2
              ? "bg-[var(--accent)] text-[var(--accent-ink)]"
              : "pointer-events-none bg-[var(--chip)] text-[var(--muted)]"
          }`}
        >
          Compare Now
        </Link>
        <button
          type="button"
          onClick={clearCompare}
          aria-label="Clear comparison"
          className="rounded p-1 text-[var(--muted)] hover:bg-[var(--chip)] hover:text-[var(--ink)]"
        >
          <X className="h-4 w-4" />
        </button>
      </div>
    </div>
  );
}
