package com.aniatlas.recommendation;

import com.aniatlas.activity.ListEntry;
import com.aniatlas.activity.ListEntryRepository;
import com.aniatlas.activity.Rating;
import com.aniatlas.activity.RatingRepository;
import com.aniatlas.auth.AppUser;
import com.aniatlas.auth.AppUserRepository;
import com.aniatlas.catalogue.*;
import com.aniatlas.catalogue.CatalogueDtos.TitleSummaryDto;
import com.aniatlas.common.ApiException;
import com.aniatlas.recommendation.RecommendationDtos.RecommendedTitleDto;
import com.aniatlas.recommendation.RecommendationEngine.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
public class RecommendationService {

    private final RecommendationEngine engine;
    private final TitleRepository titleRepository;
    private final AppUserRepository userRepository;
    private final RatingRepository ratingRepository;
    private final ListEntryRepository listEntryRepository;
    private final CatalogueService catalogueService;

    public RecommendationService(
            RecommendationEngine engine,
            TitleRepository titleRepository,
            AppUserRepository userRepository,
            RatingRepository ratingRepository,
            ListEntryRepository listEntryRepository,
            CatalogueService catalogueService
    ) {
        this.engine = engine;
        this.titleRepository = titleRepository;
        this.userRepository = userRepository;
        this.ratingRepository = ratingRepository;
        this.listEntryRepository = listEntryRepository;
        this.catalogueService = catalogueService;
    }

    @Transactional(readOnly = true)
    public List<RecommendedTitleDto> recommendForUser(Long userId, int limit) {
        AppUser user = userRepository.findWithGenresById(userId)
                .orElseThrow(() -> ApiException.notFound("User not found"));

        Set<String> preferredGenreKeys = user.getPreferredGenres().stream()
                .map(g -> genreKey(g.getSlug()))
                .collect(Collectors.toSet());

        Map<Long, Short> ratings = ratingRepository.findByIdUserId(userId).stream()
                .collect(Collectors.toMap(r -> r.getId().getTitleId(), Rating::getScore));

        Map<Long, String> lists = listEntryRepository.findByIdUserIdOrderByUpdatedAtDesc(userId).stream()
                .collect(Collectors.toMap(e -> e.getId().getTitleId(), e -> e.getListType().name()));

        return executeRanking(new UserSignal(preferredGenreKeys, ratings, lists), limit);
    }

    @Transactional(readOnly = true)
    public List<RecommendedTitleDto> recommendForGuest(List<String> genreSlugs, int limit) {
        if (genreSlugs == null || genreSlugs.isEmpty()) {
            return List.of();
        }
        Set<String> preferredKeys = genreSlugs.stream()
                .filter(s -> s != null && !s.isBlank())
                .map(s -> genreKey(s.trim().toLowerCase(Locale.ROOT)))
                .collect(Collectors.toSet());
        return executeRanking(new UserSignal(preferredKeys, Map.of(), Map.of()), limit);
    }

    private List<RecommendedTitleDto> executeRanking(UserSignal signal, int limit) {
        int safeLimit = Math.min(30, Math.max(1, limit));
        List<Title> approved = titleRepository.findAllApprovedWithMetadata();
        if (approved.isEmpty()) return List.of();

        List<ItemFeatures> corpus = approved.stream()
                .map(this::toItemFeatures)
                .toList();

        List<RankedItem> ranked = engine.rank(corpus, signal, safeLimit);
        if (ranked.isEmpty()) return List.of();

        Map<Long, Title> byId = approved.stream().collect(Collectors.toMap(Title::getId, Function.identity()));
        List<RecommendedTitleDto> out = new ArrayList<>(ranked.size());
        for (RankedItem r : ranked) {
            Title t = byId.get(r.titleId());
            if (t != null) {
                TitleSummaryDto summary = catalogueService.toSummaryDto(t);
                out.add(new RecommendedTitleDto(summary, r.score(), r.similarity(), r.because()));
            }
        }
        return out;
    }

    private ItemFeatures toItemFeatures(Title t) {
        List<Feature> features = new ArrayList<>();
        for (Genre g : t.getGenres()) {
            features.add(new Feature(genreKey(g.getSlug()), g.getName(), false));
        }
        for (Tag tag : t.getTags()) {
            features.add(new Feature(tagKey(tag.getSlug()), tag.getName(), true));
        }
        double rating = t.getAvgRating() != null ? t.getAvgRating().doubleValue() : 0.0;
        return new ItemFeatures(t.getId(), rating, features);
    }

    public static String genreKey(String slug) {
        return "G:" + slug.toLowerCase(Locale.ROOT);
    }

    public static String tagKey(String slug) {
        return "T:" + slug.toLowerCase(Locale.ROOT);
    }
}
