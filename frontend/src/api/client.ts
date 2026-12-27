import type {
  AuthResponse,
  CompareTitleDto,
  DiscoverDto,
  GenreDto,
  ListEntryDto,
  ListType,
  ModerationStatus,
  NotificationsResponse,
  PageResponse,
  PreviewResponse,
  QuotaStatus,
  RecommendedTitleDto,
  ReviewDto,
  TagDto,
  TitleDetailDto,
  TitleFormat,
  TitleStatus,
  TitleSummaryDto,
  TitleUserStateDto,
  UserProfileDto,
} from "../types/api";

const API_BASE = import.meta.env.VITE_API_BASE ?? "/api";
const TOKEN_KEY = "aniatlas_token";

export function getStoredToken(): string | null {
  return localStorage.getItem(TOKEN_KEY);
}

export function setStoredToken(token: string | null): void {
  if (token) {
    localStorage.setItem(TOKEN_KEY, token);
  } else {
    localStorage.removeItem(TOKEN_KEY);
  }
}

export class ApiClientError extends Error {
  status: number;
  fieldErrors?: Record<string, string>;

  constructor(status: number, message: string, fieldErrors?: Record<string, string>) {
    super(message);
    this.status = status;
    this.fieldErrors = fieldErrors;
  }
}

async function request<T>(path: string, init: RequestInit = {}): Promise<T> {
  const token = getStoredToken();
  const headers = new Headers(init.headers);
  if (init.body && !headers.has("Content-Type")) {
    headers.set("Content-Type", "application/json");
  }
  if (token) {
    headers.set("Authorization", `Bearer ${token}`);
  }

  const res = await fetch(`${API_BASE}${path}`, { ...init, headers });
  if (res.status === 204) {
    return undefined as T;
  }
  const text = await res.text();
  const data = text ? JSON.parse(text) : null;

  if (!res.ok) {
    throw new ApiClientError(
      res.status,
      data?.message ?? res.statusText ?? "Request failed",
      data?.fieldErrors ?? undefined
    );
  }
  return data as T;
}

export interface TitleQueryParams {
  q?: string;
  genres?: string[];
  tags?: string[];
  formats?: TitleFormat[];
  statuses?: TitleStatus[];
  sort?: string;
  page?: number;
  size?: number;
}

export const api = {
  // Catalogue
  discover: () => request<DiscoverDto>("/titles/discover"),
  searchTitles: (params: TitleQueryParams) => {
    const sp = new URLSearchParams();
    if (params.q) sp.set("q", params.q);
    params.genres?.forEach((g) => sp.append("genre", g));
    params.tags?.forEach((t) => sp.append("tag", t));
    params.formats?.forEach((f) => sp.append("format", f));
    params.statuses?.forEach((s) => sp.append("status", s));
    if (params.sort) sp.set("sort", params.sort);
    if (params.page !== undefined) sp.set("page", String(params.page));
    if (params.size !== undefined) sp.set("size", String(params.size));
    return request<PageResponse<TitleSummaryDto>>(`/titles?${sp.toString()}`);
  },
  getTitle: (id: number) => request<TitleDetailDto>(`/titles/${id}`),
  compareTitles: (ids: number[]) => {
    const sp = new URLSearchParams();
    ids.forEach((id) => sp.append("ids", String(id)));
    return request<CompareTitleDto[]>(`/titles/compare?${sp.toString()}`);
  },
  listGenres: () => request<GenreDto[]>("/genres"),
  listTags: () => request<TagDto[]>("/tags"),

  // Auth
  register: (payload: {
    email: string;
    username: string;
    password: string;
    isAuthor: boolean;
    favouriteGenreSlugs: string[];
  }) => request<AuthResponse>("/auth/register", { method: "POST", body: JSON.stringify(payload) }),
  login: (payload: { email: string; password: string }) =>
    request<AuthResponse>("/auth/login", { method: "POST", body: JSON.stringify(payload) }),
  me: () => request<UserProfileDto>("/me"),
  updatePreferences: (payload: { favouriteGenreSlugs: string[]; isAuthor?: boolean }) =>
    request<AuthResponse>("/me/preferences", { method: "PUT", body: JSON.stringify(payload) }),

  // Activity
  myTitleState: (titleId: number) => request<TitleUserStateDto>(`/titles/${titleId}/my-state`),
  rateTitle: (titleId: number, score: number) =>
    request<{ titleId: number; userScore: number; avgRating: number; ratingCount: number }>(
      `/titles/${titleId}/rating`,
      { method: "PUT", body: JSON.stringify({ score }) }
    ),
  listReviews: (titleId: number) => request<ReviewDto[]>(`/titles/${titleId}/reviews`),
  createReview: (titleId: number, body: string) =>
    request<ReviewDto>(`/titles/${titleId}/reviews`, { method: "POST", body: JSON.stringify({ body }) }),
  myLists: () => request<ListEntryDto[]>("/me/lists"),
  upsertList: (titleId: number, listType: ListType, lastEpisode?: number) =>
    request<ListEntryDto>(`/me/lists/${titleId}`, {
      method: "PUT",
      body: JSON.stringify({ listType, lastEpisode }),
    }),
  removeFromList: (titleId: number) =>
    request<void>(`/me/lists/${titleId}`, { method: "DELETE" }),
  notifications: () => request<NotificationsResponse>("/me/notifications"),
  markNotificationRead: (id: number) =>
    request<void>(`/me/notifications/${id}/read`, { method: "PATCH" }),
  markAllNotificationsRead: () =>
    request<void>("/me/notifications/read-all", { method: "POST" }),

  // Recommendations
  myRecommendations: (limit = 10) => request<RecommendedTitleDto[]>(`/me/recommendations?limit=${limit}`),
  guestRecommendations: (genres: string[], limit = 8) => {
    const sp = new URLSearchParams();
    genres.forEach((g) => sp.append("genres", g));
    sp.set("limit", String(limit));
    return request<RecommendedTitleDto[]>(`/recommendations/guest?${sp.toString()}`);
  },

  // Submissions & Moderation
  previewSubmission: (youtubeUrl: string) =>
    request<PreviewResponse>("/submissions/preview", { method: "POST", body: JSON.stringify({ youtubeUrl }) }),
  submitTitle: (payload: {
    youtubeUrl: string;
    customName?: string;
    customDescription?: string;
    format?: TitleFormat;
    status?: TitleStatus;
    releaseYear?: number;
    genreSlugs: string[];
    tagSlugs?: string[];
  }) => request<TitleDetailDto>("/submissions", { method: "POST", body: JSON.stringify(payload) }),
  moderationQueue: (status: ModerationStatus = "PENDING") =>
    request<TitleSummaryDto[]>(`/moderation/submissions?status=${status}`),
  approveSubmission: (id: number, note?: string) =>
    request<TitleDetailDto>(`/moderation/submissions/${id}/approve`, {
      method: "POST",
      body: JSON.stringify({ note }),
    }),
  rejectSubmission: (id: number, note?: string) =>
    request<TitleDetailDto>(`/moderation/submissions/${id}/reject`, {
      method: "POST",
      body: JSON.stringify({ note }),
    }),
  quotaStatus: () => request<QuotaStatus>("/moderation/quota"),
  triggerSync: () => request<unknown>("/moderation/sync", { method: "POST" }),
};

export function formatDuration(seconds: number): string {
  if (!seconds || seconds <= 0) return "—";
  const hrs = Math.floor(seconds / 3600);
  const mins = Math.floor((seconds % 3600) / 60);
  const secs = seconds % 60;
  if (hrs > 0) return `${hrs}h ${mins}m`;
  if (mins > 0) return `${mins}m ${secs > 0 ? `${secs}s` : ""}`.trim();
  return `${secs}s`;
}
