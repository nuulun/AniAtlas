package com.aniatlas.aggregation;

import com.aniatlas.catalogue.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;
import java.util.List;

public final class AggregationDtos {

    private AggregationDtos() {}

    public record PreviewRequest(@NotBlank String youtubeUrl) {}

    public record PreviewEpisodeDto(
            int number,
            String videoId,
            String name,
            int durationSec,
            boolean available,
            boolean embeddable,
            String thumbnailUrl,
            LocalDate publishedAt
    ) {}

    public record PreviewResponse(
            SourceType sourceType,
            String sourceId,
            String suggestedName,
            String description,
            String channelTitle,
            String posterUrl,
            int releaseYear,
            TitleFormat suggestedFormat,
            List<PreviewEpisodeDto> episodes,
            int quotaUnitsConsumed,
            YoutubeQuotaTracker.QuotaStatus quotaStatus,
            boolean alreadyExists
    ) {}

    public record SubmitTitleRequest(
            @NotBlank String youtubeUrl,
            @Size(max = 255) String customName,
            String customDescription,
            TitleFormat format,
            TitleStatus status,
            Integer releaseYear,
            @NotEmpty List<String> genreSlugs,
            List<String> tagSlugs
    ) {}

    public record AttachSeasonRequest(
            @NotBlank String playlistUrl,
            @Size(max = 160) String seasonName
    ) {}

    public record ModerationDecisionRequest(@Size(max = 1000) String note) {}

    public record SyncReportDto(
            int titlesChecked,
            int episodesChecked,
            int unavailableMarked,
            int newEpisodesAdded,
            int notificationsSent,
            YoutubeQuotaTracker.QuotaStatus quotaStatus
    ) {}
}
