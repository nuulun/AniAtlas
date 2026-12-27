import React, { createContext, useContext, useEffect, useState } from "react";
import { api, getStoredToken, setStoredToken } from "../api/client";
import type { UserProfileDto } from "../types/api";

interface AppContextValue {
  user: UserProfileDto | null;
  authLoading: boolean;
  setSession: (token: string, user: UserProfileDto) => void;
  logout: () => void;
  refreshUser: () => Promise<void>;
  compareIds: number[];
  toggleCompare: (id: number) => void;
  clearCompare: () => void;
  theme: "light" | "dark";
  toggleTheme: () => void;
}

const AppContext = createContext<AppContextValue | null>(null);

export function AppProvider({ children }: { children: React.ReactNode }) {
  const [user, setUser] = useState<UserProfileDto | null>(null);
  const [authLoading, setAuthLoading] = useState(true);
  const [compareIds, setCompareIds] = useState<number[]>(() => {
    try {
      const saved = localStorage.getItem("aniatlas_compare");
      return saved ? JSON.parse(saved) : [];
    } catch {
      return [];
    }
  });
  const [theme, setTheme] = useState<"light" | "dark">(() => {
    const saved = localStorage.getItem("aniatlas_theme");
    if (saved === "dark" || saved === "light") return saved;
    return window.matchMedia?.("(prefers-color-scheme: dark)").matches ? "dark" : "light";
  });

  useEffect(() => {
    document.documentElement.setAttribute("data-theme", theme);
    localStorage.setItem("aniatlas_theme", theme);
  }, [theme]);

  useEffect(() => {
    localStorage.setItem("aniatlas_compare", JSON.stringify(compareIds));
  }, [compareIds]);

  const refreshUser = async () => {
    const token = getStoredToken();
    if (!token) {
      setUser(null);
      setAuthLoading(false);
      return;
    }
    try {
      const profile = await api.me();
      setUser(profile);
    } catch {
      setStoredToken(null);
      setUser(null);
    } finally {
      setAuthLoading(false);
    }
  };

  useEffect(() => {
    refreshUser();
  }, []);

  const setSession = (token: string, profile: UserProfileDto) => {
    setStoredToken(token);
    setUser(profile);
  };

  const logout = () => {
    setStoredToken(null);
    setUser(null);
  };

  const toggleCompare = (id: number) => {
    setCompareIds((prev) => {
      if (prev.includes(id)) return prev.filter((x) => x !== id);
      if (prev.length >= 3) return prev;
      return [...prev, id];
    });
  };

  const clearCompare = () => setCompareIds([]);
  const toggleTheme = () => setTheme((t) => (t === "dark" ? "light" : "dark"));

  return (
    <AppContext.Provider
      value={{
        user,
        authLoading,
        setSession,
        logout,
        refreshUser,
        compareIds,
        toggleCompare,
        clearCompare,
        theme,
        toggleTheme,
      }}
    >
      {children}
    </AppContext.Provider>
  );
}

export function useApp(): AppContextValue {
  const ctx = useContext(AppContext);
  if (!ctx) throw new Error("useApp must be used within AppProvider");
  return ctx;
}
