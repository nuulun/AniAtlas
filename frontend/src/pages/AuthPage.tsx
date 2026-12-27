import { useState } from "react";
import { useNavigate } from "react-router-dom";
import { useMutation, useQuery } from "@tanstack/react-query";
import { api } from "../api/client";
import { useApp } from "../context/AppContext";

export function AuthPage() {
  const { setSession } = useApp();
  const navigate = useNavigate();

  const [mode, setMode] = useState<"login" | "register">("login");
  const [email, setEmail] = useState("");
  const [username, setUsername] = useState("");
  const [password, setPassword] = useState("");
  const [isAuthor, setIsAuthor] = useState(false);
  const [selectedGenres, setSelectedGenres] = useState<string[]>(["horror", "comedy", "surreal"]);
  const [error, setError] = useState("");

  const { data: genres = [] } = useQuery({ queryKey: ["genres"], queryFn: api.listGenres });

  const loginMutation = useMutation({
    mutationFn: () => api.login({ email, password }),
    onSuccess: (res) => {
      setSession(res.token, res.user);
      navigate("/");
    },
    onError: (err: Error) => setError(err.message),
  });

  const registerMutation = useMutation({
    mutationFn: () =>
      api.register({ email, username, password, isAuthor, favouriteGenreSlugs: selectedGenres }),
    onSuccess: (res) => {
      setSession(res.token, res.user);
      navigate("/");
    },
    onError: (err: Error) => setError(err.message),
  });

  const toggleGenre = (slug: string) => {
    setSelectedGenres((prev) =>
      prev.includes(slug) ? prev.filter((s) => s !== slug) : [...prev, slug]
    );
  };

  const quickFill = (demoEmail: string) => {
    setMode("login");
    setEmail(demoEmail);
    setPassword("password123");
    setError("");
  };

  return (
    <div className="mx-auto max-w-md space-y-5">
      <div className="desk-card space-y-5 p-6">
        <div className="flex gap-2 rounded-lg bg-[var(--surface-alt)] p-1">
          <button
            type="button"
            onClick={() => { setMode("login"); setError(""); }}
            className={`flex-1 rounded-md py-1.5 text-sm font-semibold ${
              mode === "login" ? "bg-[var(--surface)] shadow-sm" : "text-[var(--muted)]"
            }`}
          >
            Sign In
          </button>
          <button
            type="button"
            onClick={() => { setMode("register"); setError(""); }}
            className={`flex-1 rounded-md py-1.5 text-sm font-semibold ${
              mode === "register" ? "bg-[var(--surface)] shadow-sm" : "text-[var(--muted)]"
            }`}
          >
            Create Account
          </button>
        </div>

        <form
          onSubmit={(e) => {
            e.preventDefault();
            setError("");
            if (mode === "login") loginMutation.mutate();
            else registerMutation.mutate();
          }}
          className="space-y-4"
        >
          <div>
            <label className="font-mono-label mb-1 block text-xs uppercase text-[var(--muted)]">Email</label>
            <input
              type="email"
              required
              value={email}
              onChange={(e) => setEmail(e.target.value)}
              className="w-full rounded-lg border border-[var(--line)] bg-[var(--surface-alt)] px-3 py-2 text-sm"
            />
          </div>

          {mode === "register" && (
            <div>
              <label className="font-mono-label mb-1 block text-xs uppercase text-[var(--muted)]">Username</label>
              <input
                type="text"
                required
                minLength={3}
                value={username}
                onChange={(e) => setUsername(e.target.value)}
                className="w-full rounded-lg border border-[var(--line)] bg-[var(--surface-alt)] px-3 py-2 text-sm"
              />
            </div>
          )}

          <div>
            <label className="font-mono-label mb-1 block text-xs uppercase text-[var(--muted)]">Password</label>
            <input
              type="password"
              required
              minLength={8}
              value={password}
              onChange={(e) => setPassword(e.target.value)}
              className="w-full rounded-lg border border-[var(--line)] bg-[var(--surface-alt)] px-3 py-2 text-sm"
            />
          </div>

          {mode === "register" && (
            <>
              <label className="flex items-center gap-2 text-sm">
                <input
                  type="checkbox"
                  checked={isAuthor}
                  onChange={(e) => setIsAuthor(e.target.checked)}
                />
                I am an independent animation creator (Author badge)
              </label>

              <div>
                <div className="font-mono-label mb-1.5 text-xs uppercase text-[var(--muted)]">
                  Pick ≥ 3 favourite genres ({selectedGenres.length} selected)
                </div>
                <div className="flex flex-wrap gap-1.5">
                  {genres.map((g) => {
                    const active = selectedGenres.includes(g.slug);
                    return (
                      <button
                        key={g.id}
                        type="button"
                        onClick={() => toggleGenre(g.slug)}
                        className={`rounded-full border px-2.5 py-0.5 text-xs font-medium ${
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
            </>
          )}

          {error && <p className="text-xs font-medium text-[var(--accent)]">{error}</p>}

          <button
            type="submit"
            disabled={
              loginMutation.isPending ||
              registerMutation.isPending ||
              (mode === "register" && selectedGenres.length < 3)
            }
            className="w-full rounded-lg bg-[var(--accent)] py-2.5 text-sm font-semibold text-[var(--accent-ink)] disabled:opacity-40"
          >
            {mode === "login" ? "Sign In" : "Create Account"}
          </button>
        </form>
      </div>

      {/* Local Demo Accounts Helper */}
      <div className="desk-card space-y-2 p-4 text-xs">
        <div className="font-mono-label uppercase text-[var(--muted)]">Local Demo Accounts (password123)</div>
        <div className="flex flex-wrap gap-1.5">
          <button type="button" onClick={() => quickFill("viewer@aniatlas.local")} className="rounded bg-[var(--chip)] px-2.5 py-1 font-medium hover:bg-[var(--teal)] hover:text-white">
            Viewer
          </button>
          <button type="button" onClick={() => quickFill("author@aniatlas.local")} className="rounded bg-[var(--chip)] px-2.5 py-1 font-medium hover:bg-[var(--teal)] hover:text-white">
            Author
          </button>
          <button type="button" onClick={() => quickFill("moderator@aniatlas.local")} className="rounded bg-[var(--chip)] px-2.5 py-1 font-medium hover:bg-[var(--teal)] hover:text-white">
            Moderator
          </button>
        </div>
      </div>
    </div>
  );
}
