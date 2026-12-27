package com.aniatlas.catalogue;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.List;

public final class CatalogueDtos {

    private CatalogueDtos() {}

    public record GenreDto(Integer id, String name, String slug) {
        public static GenreDto from(Genre g) {
            return new GenreDto(g.getId(), g.getName(), g.getSlug());
        }
    }

    public record TagDto(Integer id, String name, String slug) {
        public static TagDto from(Tag t) {
            return new TagDto(t.getId(), t.getName(), t.getSlug());
        }
    }

    public record AuthorDto(Long id, String name, String youtubeChannelId) {
        public static AuthorDto from(Author a) {
            return new AuthorDto(a.getId(), a.getName(), a.getYoutubeChannelId());
        }
    }

    public record EpisodeDto(
            Long id,
            int number,
            String name,
            String youtubeVideoId,
            int durationSec,
            boolean available,
            boolean embeddable,
            String thumbnailUrl,
            LocalDate publishedAt
    ) {
        public static EpisodeDto from(Episode e) {
            return new EpisodeDto(
                    e.getId(), e.getNumber(), e.getName(), e.getYoutubeVideoId(),
                    e.getDurationSec(), e.isAvailable(), e.isEmbeddable(),
                    e.getThumbnailUrl(), e.getPublishedAt()
            );
        }
    }

    public record SeasonDto(
            Long id,
            int number,
            String name,
            String sourcePlaylistId,
            List<EpisodeDto> episodes
    ) {
        public static SeasonDto from(Season s) {
            return new SeasonDto(
                    s.getId(), s.getNumber(), s.getName(), s.getSourcePlaylistId(),
                    s.getEpisodes().stream().map(EpisodeDto::from).toList()
            );
        }
    }

    public record TitleSummaryDto(
            Long id,
            String name,
            String description,
            String posterUrl,
            TitleFormat format,
            TitleStatus status,
            int releaseYear,
            SourceType sourceType,
            ModerationStatus moderationStatus,
            boolean submittedAsAuthor,
            BigDecimal avgRating,
            int ratingCount,
            int episodeCount,
            int totalDurationSec,
            List<String> authors,
            List<GenreDto> genres,
            List<TagDto> tags,
            Instant createdAt
    ) {}

    public record TitleDetailDto(
            Long id,
            String name,
            String description,
            String posterUrl,
            TitleFormat format,
            TitleStatus status,
            int releaseYear,
            SourceType sourceType,
            String sourcePlaylistId,
            String sourceVideoId,
            ModerationStatus moderationStatus,
            boolean submittedAsAuthor,
            BigDecimal avgRating,
            int ratingCount,
            int episodeCount,
            int totalDurationSec,
            List<AuthorDto> authors,
            List<GenreDto> genres,
            List<TagDto> tags,
            List<SeasonDto> seasons,
            Instant createdAt
    ) {}

    public record CompareTitleDto(
            Long id,
            String name,
            String posterUrl,
            TitleFormat format,
            TitleStatus status,
            int releaseYear,
            BigDecimal avgRating,
            int ratingCount,
            int seasonCount,
            int episodeCount,
            int totalDurationSec,
            List<String> authors,
            List<String> genres,
            List<String> tags
    ) {}

    public record DiscoverDto(
            List<TitleSummaryDto> topRated,
            List<TitleSummaryDto> hiddenGems,
            List<TitleSummaryDto> recentlyAdded,
            List<GenreDto> genres
    ) {}

    public record PageResponse<T>(
            List<T> content,
            int page,
            int size,
            long totalElements,
            int totalPages
    ) {}

    public record ReferenceCreateRequest(
            @NotBlank @Size(max = 64) String name,
            @Size(max = 64) String slug
    ) {}

    public record TitleUpdateRequest(
            @NotBlank @Size(max = 255) String name,
            String description,
            @NotNull TitleFormat format,
            @NotNull TitleStatus status,
            @NotNull Integer releaseYear,
            List<String> genreSlugs,
            List<String> tagSlugs
    ) {}
}
