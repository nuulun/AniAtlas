package com.aniatlas.activity;

import com.aniatlas.catalogue.CatalogueDtos.TitleSummaryDto;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

public final class ActivityDtos {

    private ActivityDtos() {}

    public record RateRequest(@Min(1) @Max(10) short score) {}

    public record RatingResponse(Long titleId, short userScore, BigDecimal avgRating, int ratingCount) {}

    public record CreateReviewRequest(@NotBlank @Size(min = 10, max = 3000) String body) {}

    public record ReviewDto(Long id, Long userId, String username, Short userScore, String body, Instant createdAt) {}

    public record UpsertListRequest(@NotNull ListType listType, @Min(0) Integer lastEpisode) {}

    public record ListEntryDto(
            Long titleId,
            ListType listType,
            int lastEpisode,
            Short userRating,
            Instant updatedAt,
            TitleSummaryDto title
    ) {}

    public record NotificationDto(
            Long id,
            Long titleId,
            Long episodeId,
            String message,
            boolean read,
            Instant createdAt
    ) {}

    public record NotificationsResponse(long unreadCount, List<NotificationDto> items) {}

    public record TitleUserStateDto(Short userRating, ListType listType, int lastEpisode) {}
}
