import { useState } from "react";
import { Link, NavLink, useNavigate } from "react-router-dom";
import { useMutation, useQuery, useQueryClient } from "@tanstack/react-query";
import { Bell, LogOut, Moon, Scale, ShieldCheck, Sun, Upload, User } from "lucide-react";
import { api } from "../api/client";
import { useApp } from "../context/AppContext";

export function Header() {
  const { user, logout, compareIds, theme, toggleTheme } = useApp();
  const [notifOpen, setNotifOpen] = useState(false);
  const navigate = useNavigate();
  const qc = useQueryClient();

  const { data: notifications } = useQuery({
    queryKey: ["notifications"],
    queryFn: api.notifications,
    enabled: Boolean(user),
    refetchInterval: 60_000,
  });

  const markAllMutation = useMutation({
    mutationFn: api.markAllNotificationsRead,
    onSuccess: () => qc.invalidateQueries({ queryKey: ["notifications"] }),
  });

  const navLinkClass = ({ isActive }: { isActive: boolean }) =>
    `px-3 py-1.5 rounded-full text-sm font-medium transition-colors ${
      isActive
        ? "bg-[var(--ink)] text-[var(--surface)]"
        : "text-[var(--muted)] hover:text-[var(--ink)] hover:bg-[var(--chip)]"
    }`;

  return (
    <header className="sticky top-0 z-30 border-b border-[var(--line)] bg-[var(--surface)]/95 backdrop-blur">
      <div className="mx-auto flex max-w-6xl flex-wrap items-center gap-3 px-4 py-3">
        <Link to="/" className="font-display flex items-center gap-2 text-lg font-bold tracking-tight">
          <span
            className="inline-block h-5 w-5 rounded-full"
            style={{
              background:
                "conic-gradient(var(--accent) 0 25%, var(--teal) 0 50%, var(--accent) 0 75%, var(--teal) 0)",
            }}
          />
          <span>AniAtlas</span>
        </Link>

        <nav className="flex flex-wrap items-center gap-1 mr-auto" aria-label="Primary">
          <NavLink to="/" end className={navLinkClass}>
            Discover
          </NavLink>
          <NavLink to="/catalog" className={navLinkClass}>
            Catalog
          </NavLink>
          <NavLink to="/compare" className={navLinkClass}>
            <span className="inline-flex items-center gap-1.5">
              <Scale className="h-3.5 w-3.5" />
              Compare{compareIds.length > 0 ? ` (${compareIds.length})` : ""}
            </span>
          </NavLink>
          {user && (
            <NavLink to="/lists" className={navLinkClass}>
              My Lists
            </NavLink>
          )}
          <NavLink to="/submit" className={navLinkClass}>
            <span className="inline-flex items-center gap-1.5">
              <Upload className="h-3.5 w-3.5" />
              Submit
            </span>
          </NavLink>
          {user?.role === "MODERATOR" && (
            <NavLink to="/moderation" className={navLinkClass}>
              <span className="inline-flex items-center gap-1.5">
                <ShieldCheck className="h-3.5 w-3.5" />
                Moderation
              </span>
            </NavLink>
          )}
        </nav>

        <div className="flex items-center gap-2">
          <button
            type="button"
            onClick={toggleTheme}
            aria-label="Toggle color theme"
            className="rounded-lg border border-[var(--line)] p-2 text-[var(--muted)] hover:text-[var(--ink)]"
          >
            {theme === "dark" ? <Sun className="h-4 w-4" /> : <Moon className="h-4 w-4" />}
          </button>

          {user && (
            <div className="relative">
              <button
                type="button"
                onClick={() => setNotifOpen((o) => !o)}
                aria-label="Notifications"
                className="relative rounded-lg border border-[var(--line)] p-2 text-[var(--muted)] hover:text-[var(--ink)]"
              >
                <Bell className="h-4 w-4" />
                {(notifications?.unreadCount ?? 0) > 0 && (
                  <span className="absolute -right-1 -top-1 flex h-4 min-w-4 items-center justify-center rounded-full bg-[var(--accent)] px-1 text-[10px] font-bold text-[var(--accent-ink)]">
                    {notifications?.unreadCount}
                  </span>
                )}
              </button>
              {notifOpen && (
                <div className="desk-card absolute right-0 mt-2 w-80 p-3 shadow-xl">
                  <div className="mb-2 flex items-center justify-between">
                    <span className="font-mono-label text-xs uppercase text-[var(--muted)]">
                      Episode Alerts
                    </span>
                    {(notifications?.unreadCount ?? 0) > 0 && (
                      <button
                        type="button"
                        onClick={() => markAllMutation.mutate()}
                        className="text-xs font-medium text-[var(--teal)] hover:underline"
                      >
                        Mark all read
                      </button>
                    )}
                  </div>
                  {notifications && notifications.items.length > 0 ? (
                    <ul className="max-h-64 space-y-2 overflow-y-auto text-sm">
                      {notifications.items.map((n) => (
                        <li
                          key={n.id}
                          className={`rounded-lg border border-[var(--line)] p-2 ${
                            n.read ? "opacity-70" : "bg-[var(--surface-alt)]"
                          }`}
                        >
                          <Link
                            to={`/titles/${n.titleId}`}
                            onClick={() => setNotifOpen(false)}
                            className="block hover:text-[var(--accent)]"
                          >
                            {n.message}
                          </Link>
                        </li>
                      ))}
                    </ul>
                  ) : (
                    <p className="py-4 text-center text-xs text-[var(--muted)]">
                      No new episode notifications yet.
                    </p>
                  )}
                </div>
              )}
            </div>
          )}

          {user ? (
            <div className="flex items-center gap-2 rounded-full border border-[var(--line)] bg-[var(--surface-alt)] py-1 pl-3 pr-1.5 text-sm">
              <span className="flex items-center gap-1.5 font-medium">
                <User className="h-3.5 w-3.5 text-[var(--teal)]" />
                {user.username}
              </span>
              <span className="font-mono-label rounded bg-[var(--chip)] px-1.5 py-0.5 text-[10px] uppercase text-[var(--muted)]">
                {user.role}
              </span>
              <button
                type="button"
                onClick={() => {
                  logout();
                  navigate("/");
                }}
                aria-label="Sign out"
                className="rounded-full p-1 text-[var(--muted)] hover:bg-[var(--chip)] hover:text-[var(--ink)]"
              >
                <LogOut className="h-3.5 w-3.5" />
              </button>
            </div>
          ) : (
            <Link
              to="/auth"
              className="rounded-lg bg-[var(--accent)] px-3.5 py-1.5 text-sm font-semibold text-[var(--accent-ink)] hover:opacity-90"
            >
              Sign In
            </Link>
          )}
        </div>
      </div>
    </header>
  );
}
