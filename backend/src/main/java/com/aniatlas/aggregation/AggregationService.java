package com.aniatlas.aggregation;

import com.aniatlas.activity.ActivityService;
import com.aniatlas.aggregation.AggregationDtos.*;
import com.aniatlas.aggregation.YoutubeApiClient.FetchedEpisode;
import com.aniatlas.aggregation.YoutubeApiClient.FetchedMedia;
import com.aniatlas.aggregation.YoutubeApiClient.VideoDetails;
import com.aniatlas.auth.AuthenticatedUser;
import com.aniatlas.auth.Role;
import com.aniatlas.catalogue.*;
import com.aniatlas.catalogue.CatalogueDtos.TitleDetailDto;
import com.aniatlas.catalogue.CatalogueDtos.TitleSummaryDto;
import com.aniatlas.common.ApiException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class AggregationService {

    private static final Logger log = LoggerFactory.getLogger(AggregationService.class);

    private final YoutubeApiClient youtubeClient;
    private final YoutubeQuotaTracker quotaTracker;
    private final TitleRepository titleRepository;
    private final AuthorRepository authorRepository;
    private final GenreRepository genreRepository;
    private final TagRepository tagRepository;
    private final EpisodeRepository episodeRepository;
    private final CatalogueService catalogueService;
    private final ActivityService activityService;
    private final boolean syncEnabled;

    public AggregationService(
            YoutubeApiClient youtubeClient,
            YoutubeQuotaTracker quotaTracker,
            TitleRepository titleRepository,
            AuthorRepository authorRepository,
            GenreRepository genreRepository,
            TagRepository tagRepository,
            EpisodeRepository episodeRepository,
            CatalogueService catalogueService,
            ActivityService activityService,
            @Value("${aniatlas.youtube.sync-enabled:false}") boolean syncEnabled
    ) {
        this.youtubeClient = youtubeClient;
        this.quotaTracker = quotaTracker;
        this.titleRepository = titleRepository;
        this.authorRepository = authorRepository;
        this.genreRepository = genreRepository;
        this.tagRepository = tagRepository;
        this.episodeRepository = episodeRepository;
        this.catalogueService = catalogueService;
        this.activityService = activityService;
        this.syncEnabled = syncEnabled;
    }

    @Transactional(readOnly = true)
    public PreviewResponse previewUrl(String youtubeUrl) {
        YoutubeUrlParser.ParsedSource parsed = YoutubeUrlParser.parse(youtubeUrl);
        FetchedMedia media = fetchMedia(parsed);
        boolean exists = parsed.type() == SourceType.PLAYLIST
                ? titleRepository.existsBySourcePlaylistId(parsed.id())
                : titleRepository.existsBySourceVideoId(parsed.id()) || episodeRepository.existsByYoutubeVideoId(parsed.id());

        TitleFormat suggestedFormat = inferFormat(media);
        List<PreviewEpisodeDto> eps = media.episodes().stream()
                .map(e -> new PreviewEpisodeDto(
                        e.number(), e.videoId(), e.name(), e.durationSec(),
                        e.available(), e.embeddable(), e.thumbnailUrl(), e.publishedAt()
                ))
                .toList();

        return new PreviewResponse(
                media.sourceType(), media.sourceId(), media.title(), media.description(),
                media.channelTitle(), media.posterUrl(), media.releaseYear(), suggestedFormat,
                eps, media.quotaUnitsConsumed(), quotaTracker.getStatus(), exists
        );
    }

    @Transactional
    public TitleDetailDto submitTitle(AuthenticatedUser user, SubmitTitleRequest req) {
        YoutubeUrlParser.ParsedSource parsed = YoutubeUrlParser.parse(req.youtubeUrl());

        if (parsed.type() == SourceType.PLAYLIST && titleRepository.existsBySourcePlaylistId(parsed.id())) {
            throw ApiException.conflict("This YouTube playlist has already been submitted");
        }
        if (parsed.type() == SourceType.VIDEO
                && (titleRepository.existsBySourceVideoId(parsed.id()) || episodeRepository.existsByYoutubeVideoId(parsed.id()))) {
            throw ApiException.conflict("This YouTube video has already been submitted");
        }

        List<Genre> genres = genreRepository.findBySlugIn(req.genreSlugs());
        if (genres.isEmpty()) {
            throw ApiException.badRequest("At least one valid genre must be selected");
        }
        List<Tag> tags = req.tagSlugs() != null && !req.tagSlugs().isEmpty()
                ? tagRepository.findBySlugIn(req.tagSlugs())
                : List.of();

        FetchedMedia media = fetchMedia(parsed);

        // Filter out videos already present in the catalogue to avoid unique constraint failures
        Set<String> existingVideoIds = episodeRepository.findByYoutubeVideoIdIn(
                media.episodes().stream().map(FetchedEpisode::videoId).toList()
        ).stream().map(Episode::getYoutubeVideoId).collect(Collectors.toSet());

        List<FetchedEpisode> newEpisodes = media.episodes().stream()
                .filter(e -> !existingVideoIds.contains(e.videoId()))
                .toList();
        if (newEpisodes.isEmpty()) {
            throw ApiException.conflict("All videos from this source are already catalogued");
        }

        Author author = resolveOrCreateAuthor(media.channelTitle(), media.channelId());

        Title title = new Title();
        title.setName(req.customName() != null && !req.customName().isBlank()
                ? req.customName().trim() : media.title());
        title.setDescription(req.customDescription() != null && !req.customDescription().isBlank()
                ? req.customDescription().trim() : media.description());
        title.setPosterUrl(media.posterUrl());
        title.setFormat(req.format() != null ? req.format() : inferFormat(media));
        title.setStatus(req.status() != null ? req.status()
                : (parsed.type() == SourceType.VIDEO ? TitleStatus.COMPLETED : TitleStatus.ONGOING));
        title.setReleaseYear(req.releaseYear() != null ? req.releaseYear() : media.releaseYear());
        title.setSourceType(parsed.type());
        if (parsed.type() == SourceType.PLAYLIST) {
            title.setSourcePlaylistId(parsed.id());
        } else {
            title.setSourceVideoId(parsed.id());
        }
        title.setModerationStatus(ModerationStatus.PENDING);
        title.setSubmittedBy(user.id());
        title.setSubmittedAsAuthor(user.role() == Role.AUTHOR);
        title.setGenres(new LinkedHashSet<>(genres));
        title.setTags(new LinkedHashSet<>(tags));
        title.setAuthors(new LinkedHashSet<>(List.of(author)));

        Season season = new Season();
        season.setNumber(1);
        season.setName(parsed.type() == SourceType.VIDEO ? "Main Release" : "Season 1");
        season.setSourcePlaylistId(parsed.type() == SourceType.PLAYLIST ? parsed.id() : null);

        int epNum = 1;
        for (FetchedEpisode fe : newEpisodes) {
            Episode ep = new Episode();
            ep.setNumber(epNum++);
            ep.setName(fe.name());
            ep.setYoutubeVideoId(fe.videoId());
            ep.setDurationSec(fe.durationSec());
            ep.setAvailable(fe.available());
            ep.setEmbeddable(fe.embeddable());
            ep.setThumbnailUrl(fe.thumbnailUrl());
            ep.setPublishedAt(fe.publishedAt());
            season.addEpisode(ep);
        }
        title.addSeason(season);

        Title saved = titleRepository.save(title);
        return catalogueService.toDetailDto(saved);
    }

    @Transactional
    public TitleDetailDto attachSeasonPlaylist(Long titleId, AttachSeasonRequest req) {
        Title title = titleRepository.findDetailById(titleId)
                .orElseThrow(() -> ApiException.notFound("Title not found: " + titleId));
        YoutubeUrlParser.ParsedSource parsed = YoutubeUrlParser.parse(req.playlistUrl());
        if (parsed.type() != SourceType.PLAYLIST) {
            throw ApiException.badRequest("Attaching a new season requires a YouTube playlist URL");
        }
        FetchedMedia media = youtubeClient.fetchPlaylist(parsed.id());

        int nextSeasonNumber = title.getSeasons().stream()
                .mapToInt(Season::getNumber).max().orElse(0) + 1;
        Season season = new Season();
        season.setNumber(nextSeasonNumber);
        season.setName(req.seasonName() != null && !req.seasonName().isBlank()
                ? req.seasonName().trim() : "Season " + nextSeasonNumber);
        season.setSourcePlaylistId(parsed.id());

        Set<String> existingVideoIds = episodeRepository.findByYoutubeVideoIdIn(
                media.episodes().stream().map(FetchedEpisode::videoId).toList()
        ).stream().map(Episode::getYoutubeVideoId).collect(Collectors.toSet());

        int epNum = 1;
        for (FetchedEpisode fe : media.episodes()) {
            if (existingVideoIds.contains(fe.videoId())) continue;
            Episode ep = new Episode();
            ep.setNumber(epNum++);
            ep.setName(fe.name());
            ep.setYoutubeVideoId(fe.videoId());
            ep.setDurationSec(fe.durationSec());
            ep.setAvailable(fe.available());
            ep.setEmbeddable(fe.embeddable());
            ep.setThumbnailUrl(fe.thumbnailUrl());
            ep.setPublishedAt(fe.publishedAt());
            season.addEpisode(ep);
        }
        if (season.getEpisodes().isEmpty()) {
            throw ApiException.conflict("All videos in this playlist already exist in the catalogue");
        }

        title.addSeason(season);
        title.setUpdatedAt(Instant.now());
        Title saved = titleRepository.save(title);

        if (saved.getModerationStatus() == ModerationStatus.APPROVED) {
            Episode firstNew = season.getEpisodes().get(0);
            activityService.notifyWatchersOfNewEpisode(saved.getId(), firstNew.getId(), saved.getName(),
                    season.getName() + " (" + season.getEpisodes().size() + " episodes)");
        }
        return catalogueService.toDetailDto(saved);
    }

    @Transactional(readOnly = true)
    public List<TitleSummaryDto> listByModerationStatus(ModerationStatus status) {
        return titleRepository.findByModerationStatusOrderByCreatedAtDesc(status).stream()
                .map(catalogueService::toSummaryDto)
                .toList();
    }

    @Transactional
    public TitleDetailDto approveSubmission(Long titleId, String note) {
        Title title = titleRepository.findDetailById(titleId)
                .orElseThrow(() -> ApiException.notFound("Submission not found: " + titleId));
        title.setModerationStatus(ModerationStatus.APPROVED);
        title.setModerationNote(note);
        title.setUpdatedAt(Instant.now());
        return catalogueService.toDetailDto(titleRepository.save(title));
    }

    @Transactional
    public TitleDetailDto rejectSubmission(Long titleId, String note) {
        Title title = titleRepository.findDetailById(titleId)
                .orElseThrow(() -> ApiException.notFound("Submission not found: " + titleId));
        title.setModerationStatus(ModerationStatus.REJECTED);
        title.setModerationNote(note);
        title.setUpdatedAt(Instant.now());
        return catalogueService.toDetailDto(titleRepository.save(title));
    }

    @Scheduled(cron = "${aniatlas.youtube.sync-cron:0 0 3 * * *}")
    public void scheduledSync() {
        if (!syncEnabled) {
            return;
        }
        log.info("Starting scheduled YouTube catalogue synchronization");
        try {
            SyncReportDto report = syncPublishedTitles();
            log.info("Scheduled sync finished: {}", report);
        } catch (Exception ex) {
            log.error("Scheduled sync stopped: {}", ex.getMessage());
        }
    }

    @Transactional
    public SyncReportDto syncPublishedTitles() {
        List<Title> approved = titleRepository.findByModerationStatusOrderByCreatedAtDesc(ModerationStatus.APPROVED);
        List<Episode> allEpisodes = approved.stream()
                .flatMap(t -> t.getSeasons().stream())
                .flatMap(s -> s.getEpisodes().stream())
                .toList();

        int unavailableMarked = 0;
        int newEpisodesAdded = 0;
        int notificationsSent = 0;

        if (!allEpisodes.isEmpty()) {
            List<String> videoIds = allEpisodes.stream().map(Episode::getYoutubeVideoId).toList();
            Map<String, VideoDetails> liveDetails = youtubeClient.fetchVideoDetailsBatch(videoIds);

            for (Episode ep : allEpisodes) {
                VideoDetails details = liveDetails.get(ep.getYoutubeVideoId());
                if (details == null || !details.available()) {
                    if (ep.isAvailable()) {
                        ep.setAvailable(false);
                        ep.setEmbeddable(false);
                        unavailableMarked++;
                    }
                } else {
                    ep.setAvailable(true);
                    ep.setEmbeddable(details.embeddable());
                    if (details.durationSec() > 0) {
                        ep.setDurationSec(details.durationSec());
                    }
                }
            }
            episodeRepository.saveAll(allEpisodes);
        }

        // Check ongoing playlist-backed seasons for newly published episodes
        for (Title title : approved) {
            if (title.getStatus() != TitleStatus.ONGOING) continue;
            for (Season season : title.getSeasons()) {
                if (season.getSourcePlaylistId() == null || season.getSourcePlaylistId().isBlank()) continue;
                try {
                    FetchedMedia media = youtubeClient.fetchPlaylist(season.getSourcePlaylistId());
                    Set<String> knownIds = season.getEpisodes().stream()
                            .map(Episode::getYoutubeVideoId).collect(Collectors.toSet());
                    int nextNum = season.getEpisodes().stream().mapToInt(Episode::getNumber).max().orElse(0) + 1;

                    for (FetchedEpisode fe : media.episodes()) {
                        if (knownIds.contains(fe.videoId()) || episodeRepository.existsByYoutubeVideoId(fe.videoId())) {
                            continue;
                        }
                        Episode newEp = new Episode();
                        newEp.setNumber(nextNum++);
                        newEp.setName(fe.name());
                        newEp.setYoutubeVideoId(fe.videoId());
                        newEp.setDurationSec(fe.durationSec());
                        newEp.setAvailable(fe.available());
                        newEp.setEmbeddable(fe.embeddable());
                        newEp.setThumbnailUrl(fe.thumbnailUrl());
                        newEp.setPublishedAt(fe.publishedAt());
                        season.addEpisode(newEp);
                        episodeRepository.save(newEp);
                        newEpisodesAdded++;
                        notificationsSent += activityService.notifyWatchersOfNewEpisode(
                                title.getId(), newEp.getId(), title.getName(), newEp.getName()
                        );
                    }
                } catch (ApiException ex) {
                    if (ex.getStatus().value() == 503) {
                        throw ex;
                    }
                    log.warn("Skipping playlist {} during sync: {}", season.getSourcePlaylistId(), ex.getMessage());
                }
            }
        }

        return new SyncReportDto(
                approved.size(), allEpisodes.size(), unavailableMarked,
                newEpisodesAdded, notificationsSent, quotaTracker.getStatus()
        );
    }

    private FetchedMedia fetchMedia(YoutubeUrlParser.ParsedSource parsed) {
        return parsed.type() == SourceType.PLAYLIST
                ? youtubeClient.fetchPlaylist(parsed.id())
                : youtubeClient.fetchSingleVideo(parsed.id());
    }

    private Author resolveOrCreateAuthor(String channelTitle, String channelId) {
        if (channelId != null && !channelId.isBlank()) {
            Optional<Author> byChannel = authorRepository.findByYoutubeChannelId(channelId);
            if (byChannel.isPresent()) return byChannel.get();
        }
        String safeName = (channelTitle == null || channelTitle.isBlank()) ? "Independent Creator" : channelTitle.trim();
        return authorRepository.findByNameIgnoreCase(safeName)
                .orElseGet(() -> authorRepository.save(new Author(safeName, channelId)));
    }

    private TitleFormat inferFormat(FetchedMedia media) {
        if (media.episodes().size() > 1) {
            return TitleFormat.SERIES;
        }
        int dur = media.episodes().isEmpty() ? 0 : media.episodes().get(0).durationSec();
        return dur >= 2400 ? TitleFormat.FILM : TitleFormat.SHORT;
    }
}
