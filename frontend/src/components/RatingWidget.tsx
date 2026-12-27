interface RatingWidgetProps {
  value: number | null;
  disabled?: boolean;
  onRate: (score: number) => void;
}

export function RatingWidget({ value, disabled, onRate }: RatingWidgetProps) {
  return (
    <div className="flex flex-wrap gap-1.5" role="group" aria-label="Rate 1 to 10">
      {[1, 2, 3, 4, 5, 6, 7, 8, 9, 10].map((n) => {
        const active = value === n;
        return (
          <button
            key={n}
            type="button"
            disabled={disabled}
            onClick={() => onRate(n)}
            aria-pressed={active}
            className={`font-mono-label h-8 w-8 rounded-md border text-xs font-semibold transition-colors ${
              active
                ? "border-[var(--accent)] bg-[var(--accent)] text-[var(--accent-ink)]"
                : "border-[var(--line)] bg-[var(--surface-alt)] text-[var(--ink)] hover:border-[var(--accent)] disabled:opacity-50"
            }`}
          >
            {n}
          </button>
        );
      })}
    </div>
  );
}
