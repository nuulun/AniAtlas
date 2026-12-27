import { BrowserRouter, Route, Routes } from "react-router-dom";
import { QueryClient, QueryClientProvider } from "@tanstack/react-query";
import { AppProvider } from "./context/AppContext";
import { Header } from "./components/Header";
import { CompareBar } from "./components/CompareBar";
import { HomePage } from "./pages/HomePage";
import { CatalogPage } from "./pages/CatalogPage";
import { TitlePage } from "./pages/TitlePage";
import { ComparePage } from "./pages/ComparePage";
import { MyListsPage } from "./pages/MyListsPage";
import { SubmitPage } from "./pages/SubmitPage";
import { ModerationPage } from "./pages/ModerationPage";
import { AuthPage } from "./pages/AuthPage";

const queryClient = new QueryClient({
  defaultOptions: {
    queries: {
      staleTime: 30_000,
      retry: 1,
    },
  },
});

export function App() {
  return (
    <QueryClientProvider client={queryClient}>
      <AppProvider>
        <BrowserRouter>
          <div className="flex min-h-screen flex-col">
            <Header />
            <main className="mx-auto w-full max-w-6xl flex-1 px-4 py-6 pb-20">
              <Routes>
                <Route path="/" element={<HomePage />} />
                <Route path="/catalog" element={<CatalogPage />} />
                <Route path="/titles/:id" element={<TitlePage />} />
                <Route path="/compare" element={<ComparePage />} />
                <Route path="/lists" element={<MyListsPage />} />
                <Route path="/submit" element={<SubmitPage />} />
                <Route path="/moderation" element={<ModerationPage />} />
                <Route path="/auth" element={<AuthPage />} />
              </Routes>
            </main>
            <CompareBar />
            <footer className="border-t border-[var(--line)] bg-[var(--surface)]/80 py-4 text-center text-xs text-[var(--muted)]">
              AniAtlas · Independent Web Animation Platform · Official YouTube IFrame Embeds (0 video bytes hosted)
            </footer>
          </div>
        </BrowserRouter>
      </AppProvider>
    </QueryClientProvider>
  );
}

export default App;
