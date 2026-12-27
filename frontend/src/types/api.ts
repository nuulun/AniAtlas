export type Role = "USER" | "AUTHOR" | "MODERATOR";
export type TitleFormat = "SERIES" | "FILM" | "SHORT";
export type TitleStatus = "ONGOING" | "COMPLETED" | "HIATUS";
export type SourceType = "PLAYLIST" | "VIDEO" | "MANUAL";
export type ModerationStatus = "PENDING" | "APPROVED" | "REJECTED";
export type ListType = "WATCHING" | "PLANNED" | "COMPLETED" | "DROPPED";

export interface GenreDto {
  id: number;
  name: string;
  slug: string;
}

export interface TagDto {
  id: number;
  name: string;
  slug: string;
}

export interface AuthorDto {
  id: number;
  name: string;
  youtubeChannelId: string | null;
}

export interface EpisodeDto {
  id: number;
  number: number;
  name: string;
  youtubeVideoId: string;
  durationSec: number;
  available: boolean;
  embeddable: boolean;
  thumbnailUrl: string | null;
  publishedAt: string | null;
}

export interface SeasonDto {
  id: number;
  number: number;
  name: string;
  sourcePlaylistId: string | null;
  episodes: EpisodeDto[];
}

export interface TitleSummaryDto {
  id: number;
  name: string;
  description: string;
  posterUrl: string | null;
  format: TitleFormat;
  status: TitleStatus;
  releaseYear: number;
  sourceType: SourceType;
  moderationStatus: ModerationStatus;
  submittedAsAuthor: boolean;
  avgRating: number;
  ratingCount: number;
  episodeCount: number;
  totalDurationSec: number;
  authors: string[];
  genres: GenreDto[];
  tags: TagDto[];
  createdAt: string;
}

export interface TitleDetailDto {
  id: number;
  name: string;
  description: string;
  posterUrl: string | null;
  format: TitleFormat;
  status: TitleStatus;
  releaseYear: number;
  sourceType: SourceType;
  sourcePlaylistId: string | null;
  sourceVideoId: string | null;
  moderationStatus: ModerationStatus;
  submittedAsAuthor: boolean;
  avgRating: number;
  ratingCount: number;
  episodeCount: number;
  totalDurationSec: number;
  authors: AuthorDto[];
  genres: GenreDto[];
  tags: TagDto[];
  seasons: SeasonDto[];
  createdAt: string;
}

export interface CompareTitleDto {
  id: number;
  name: string;
  posterUrl: string | null;
  format: TitleFormat;
  status: TitleStatus;
  releaseYear: number;
  avgRating: number;
  ratingCount: number;
  seasonCount: number;
  episodeCount: number;
  totalDurationSec: number;
  authors: string[];
  genres: string[];
  tags: string[];
}

export interface DiscoverDto {
  topRated: TitleSummaryDto[];
  hiddenGems: TitleSummaryDto[];
  recentlyAdded: TitleSummaryDto[];
  genres: GenreDto[];
}

export interface PageResponse<T> {
  content: T[];
  page: number;
  size: number;
  totalElements: number;
  totalPages: number;
}

export interface UserProfileDto {
  id: number;
  email: string;
  username: string;
  role: Role;
  preferredGenres: GenreDto[];
}

export interface AuthResponse {
  token: string;
  user: UserProfileDto;
}

export interface RecommendedTitleDto {
  title: TitleSummaryDto;
  score: number;
  similarity: number;
  because: string[];
}

export interface ReviewDto {
  id: number;
  userId: number;
  username: string;
  userScore: number | null;
  body: string;
  createdAt: string;
}

export interface ListEntryDto {
  titleId: number;
  listType: ListType;
  lastEpisode: number;
  userRating: number | null;
  updatedAt: string;
  title: TitleSummaryDto;
}

export interface TitleUserStateDto {
  userRating: number | null;
  listType: ListType | null;
  lastEpisode: number;
}

export interface NotificationDto {
  id: number;
  titleId: number;
  episodeId: number | null;
  message: string;
  read: boolean;
  createdAt: string;
}

export interface NotificationsResponse {
  unreadCount: number;
  items: NotificationDto[];
}

export interface QuotaStatus {
  date: string;
  unitsUsed: number;
  dailyLimit: number;
  remaining: number;
}

export interface PreviewResponse {
  sourceType: SourceType;
  sourceId: string;
  suggestedName: string;
  description: string;
  channelTitle: string;
  posterUrl: string | null;
  releaseYear: number;
  suggestedFormat: TitleFormat;
  episodes: {
    number: number;
    videoId: string;
    name: string;
    durationSec: number;
    available: boolean;
    embeddable: boolean;
    thumbnailUrl: string | null;
    publishedAt: string | null;
  }[];
  quotaUnitsConsumed: number;
  quotaStatus: QuotaStatus;
  alreadyExists: boolean;
}
