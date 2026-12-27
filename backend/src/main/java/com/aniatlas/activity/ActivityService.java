package com.aniatlas.activity;

import com.aniatlas.activity.ActivityDtos.*;
import com.aniatlas.auth.AppUser;
import com.aniatlas.auth.AppUserRepository;
import com.aniatlas.catalogue.CatalogueDtos.TitleSummaryDto;
import com.aniatlas.catalogue.CatalogueService;
import com.aniatlas.catalogue.ModerationStatus;
import com.aniatlas.catalogue.Title;
import com.aniatlas.catalogue.TitleRepository;
import com.aniatlas.common.ApiException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Instant;
import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
public class ActivityService {

    private final RatingRepository ratingRepository;
    private final ReviewRepository reviewRepository;
    private final ListEntryRepository listEntryRepository;
    private final NotificationRepository notificationRepository;
    private final TitleRepository titleRepository;
    private final AppUserRepository userRepository;
    private final CatalogueService catalogueService;

    public ActivityService(
            RatingRepository ratingRepository,
            ReviewRepository reviewRepository,
            ListEntryRepository listEntryRepository,
            NotificationRepository notificationRepository,
            TitleRepository titleRepository,
            AppUserRepository userRepository,
            CatalogueService catalogueService
    ) {
        this.ratingRepository = ratingRepository;
        this.reviewRepository = reviewRepository;
        this.listEntryRepository = listEntryRepository;
        this.notificationRepository = notificationRepository;
        this.titleRepository = titleRepository;
        this.userRepository = userRepository;
        this.catalogueService = catalogueService;
    }

    @Transactional
    public RatingResponse rateTitle(Long userId, Long titleId, short score) {
        Title title = requireApprovedTitle(titleId);
        Rating rating = ratingRepository.findByIdUserIdAndIdTitleId(userId, titleId)
                .map(existing -> {
                    existing.setScore(score);
                    existing.setUpdatedAt(Instant.now());
                    return existing;
                })
                .orElseGet(() -> new Rating(userId, titleId, score));
        ratingRepository.saveAndFlush(rating);

        Double avg = ratingRepository.findAverageByTitleId(titleId);
        long count = ratingRepository.countByTitleId(titleId);
        BigDecimal rounded = avg == null
                ? BigDecimal.ZERO
                : BigDecimal.valueOf(avg).setScale(2, RoundingMode.HALF_UP);
        title.setAvgRating(rounded);
        title.setRatingCount((int) count);
        title.setUpdatedAt(Instant.now());
        titleRepository.save(title);

        return new RatingResponse(titleId, score, rounded, (int) count);
    }

    @Transactional(readOnly = true)
    public List<ReviewDto> listReviews(Long titleId) {
        requireApprovedTitle(titleId);
        List<Review> reviews = reviewRepository.findByTitleIdOrderByCreatedAtDesc(titleId);
        if (reviews.isEmpty()) return List.of();

        Set<Long> userIds = reviews.stream().map(Review::getUserId).collect(Collectors.toSet());
        Map<Long, String> usernames = userRepository.findAllById(userIds).stream()
                .collect(Collectors.toMap(AppUser::getId, AppUser::getUsername));

        Map<Long, Short> scores = new HashMap<>();
        for (Long uid : userIds) {
            ratingRepository.findByIdUserIdAndIdTitleId(uid, titleId)
                    .ifPresent(r -> scores.put(uid, r.getScore()));
        }

        return reviews.stream()
                .map(r -> new ReviewDto(
                        r.getId(),
                        r.getUserId(),
                        usernames.getOrDefault(r.getUserId(), "viewer"),
                        scores.get(r.getUserId()),
                        r.getBody(),
                        r.getCreatedAt()
                ))
                .toList();
    }

    @Transactional
    public ReviewDto createReview(Long userId, Long titleId, String body) {
        requireApprovedTitle(titleId);
        Review review = new Review();
        review.setUserId(userId);
        review.setTitleId(titleId);
        review.setBody(body.trim());
        Review saved = reviewRepository.save(review);

        String username = userRepository.findById(userId).map(AppUser::getUsername).orElse("viewer");
        Short score = ratingRepository.findByIdUserIdAndIdTitleId(userId, titleId)
                .map(Rating::getScore).orElse(null);

        return new ReviewDto(saved.getId(), userId, username, score, saved.getBody(), saved.getCreatedAt());
    }

    @Transactional(readOnly = true)
    public TitleUserStateDto getUserStateForTitle(Long userId, Long titleId) {
        Short rating = ratingRepository.findByIdUserIdAndIdTitleId(userId, titleId)
                .map(Rating::getScore).orElse(null);
        Optional<ListEntry> entry = listEntryRepository.findByIdUserIdAndIdTitleId(userId, titleId);
        return new TitleUserStateDto(
                rating,
                entry.map(ListEntry::getListType).orElse(null),
                entry.map(ListEntry::getLastEpisode).orElse(0)
        );
    }

    @Transactional(readOnly = true)
    public List<ListEntryDto> getUserLists(Long userId) {
        List<ListEntry> entries = listEntryRepository.findByIdUserIdOrderByUpdatedAtDesc(userId);
        if (entries.isEmpty()) return List.of();

        List<Long> titleIds = entries.stream().map(e -> e.getId().getTitleId()).toList();
        Map<Long, TitleSummaryDto> summaries = catalogueService.hydrateOrderedSummaries(titleIds).stream()
                .collect(Collectors.toMap(TitleSummaryDto::id, Function.identity()));
        Map<Long, Short> ratings = ratingRepository.findByIdUserId(userId).stream()
                .collect(Collectors.toMap(r -> r.getId().getTitleId(), Rating::getScore));

        return entries.stream()
                .map(e -> new ListEntryDto(
                        e.getId().getTitleId(),
                        e.getListType(),
                        e.getLastEpisode(),
                        ratings.get(e.getId().getTitleId()),
                        e.getUpdatedAt(),
                        summaries.get(e.getId().getTitleId())
                ))
                .filter(dto -> dto.title() != null)
                .toList();
    }

    @Transactional
    public ListEntryDto upsertListEntry(Long userId, Long titleId, UpsertListRequest req) {
        requireApprovedTitle(titleId);
        ListEntry entry = listEntryRepository.findByIdUserIdAndIdTitleId(userId, titleId)
                .map(existing -> {
                    existing.setListType(req.listType());
                    if (req.lastEpisode() != null) {
                        existing.setLastEpisode(req.lastEpisode());
                    }
                    existing.setUpdatedAt(Instant.now());
                    return existing;
                })
                .orElseGet(() -> new ListEntry(userId, titleId, req.listType(),
                        req.lastEpisode() != null ? req.lastEpisode() : 0));
        ListEntry saved = listEntryRepository.save(entry);
        TitleSummaryDto summary = catalogueService.hydrateOrderedSummaries(List.of(titleId)).stream().findFirst().orElse(null);
        Short score = ratingRepository.findByIdUserIdAndIdTitleId(userId, titleId).map(Rating::getScore).orElse(null);
        return new ListEntryDto(titleId, saved.getListType(), saved.getLastEpisode(), score, saved.getUpdatedAt(), summary);
    }

    @Transactional
    public void removeFromList(Long userId, Long titleId) {
        listEntryRepository.deleteById(new ListEntryId(userId, titleId));
    }

    @Transactional(readOnly = true)
    public NotificationsResponse getNotifications(Long userId) {
        long unread = notificationRepository.countByUserIdAndReadFalse(userId);
        List<NotificationDto> items = notificationRepository.findTop50ByUserIdOrderByCreatedAtDesc(userId).stream()
                .map(n -> new NotificationDto(n.getId(), n.getTitleId(), n.getEpisodeId(), n.getMessage(), n.isRead(), n.getCreatedAt()))
                .toList();
        return new NotificationsResponse(unread, items);
    }

    @Transactional
    public void markNotificationRead(Long userId, Long notificationId) {
        Notification n = notificationRepository.findById(notificationId)
                .orElseThrow(() -> ApiException.notFound("Notification not found"));
        if (!n.getUserId().equals(userId)) {
            throw ApiException.forbidden("Not your notification");
        }
        n.setRead(true);
        notificationRepository.save(n);
    }

    @Transactional
    public void markAllRead(Long userId) {
        List<Notification> items = notificationRepository.findTop50ByUserIdOrderByCreatedAtDesc(userId);
        for (Notification n : items) {
            if (!n.isRead()) {
                n.setRead(true);
            }
        }
        notificationRepository.saveAll(items);
    }

    @Transactional
    public int notifyWatchersOfNewEpisode(Long titleId, Long episodeId, String titleName, String episodeName) {
        List<ListEntry> watchers = listEntryRepository.findByIdTitleIdAndListType(titleId, ListType.WATCHING);
        if (watchers.isEmpty()) return 0;
        String msg = "New episode of " + titleName + ": " + episodeName;
        List<Notification> notifications = watchers.stream()
                .map(w -> new Notification(w.getId().getUserId(), titleId, episodeId, msg))
                .toList();
        notificationRepository.saveAll(notifications);
        return notifications.size();
    }

    private Title requireApprovedTitle(Long titleId) {
        Title title = titleRepository.findById(titleId)
                .orElseThrow(() -> ApiException.notFound("Title not found: " + titleId));
        if (title.getModerationStatus() != ModerationStatus.APPROVED) {
            throw ApiException.notFound("Title not found: " + titleId);
        }
        return title;
    }
}
