package com.aniatlas.aggregation;

import com.aniatlas.catalogue.SourceType;
import com.aniatlas.common.ApiException;
import com.aniatlas.common.CacheConfig;
import com.fasterxml.jackson.databind.JsonNode;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.http.HttpStatusCode;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientResponseException;

import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.*;

@Component
public class YoutubeApiClient {

    private static final Logger log = LoggerFactory.getLogger(YoutubeApiClient.class);
    private static final int VIDEO_BATCH_SIZE = 50;
    private static final int MAX_PLAYLIST_PAGES = 10;

    private final RestClient restClient;
    private final YoutubeQuotaTracker quotaTracker;
    private final String apiKey;

    public YoutubeApiClient(
            RestClient.Builder restClientBuilder,
            YoutubeQuotaTracker quotaTracker,
            @Value("${aniatlas.youtube.base-url:https://www.googleapis.com/youtube/v3}") String baseUrl,
            @Value("${aniatlas.youtube.api-key:}") String apiKey
    ) {
        this.restClient = restClientBuilder.baseUrl(baseUrl).build();
        this.quotaTracker = quotaTracker;
        this.apiKey = apiKey != null ? apiKey.trim() : "";
    }

    public record FetchedEpisode(
            int number,
            String videoId,
            String name,
            int durationSec,
            boolean available,
            boolean embeddable,
            String thumbnailUrl,
            LocalDate publishedAt
    ) {}

    public record FetchedMedia(
            SourceType sourceType,
            String sourceId,
            String title,
            String description,
            String channelId,
            String channelTitle,
            String posterUrl,
            int releaseYear,
            List<FetchedEpisode> episodes,
            int quotaUnitsConsumed
    ) {}

    public record VideoDetails(
            String videoId,
            String title,
            String description,
            String channelId,
            String channelTitle,
            int durationSec,
            boolean available,
            boolean embeddable,
            String thumbnailUrl,
            LocalDate publishedAt
    ) {}

    @Cacheable(value = CacheConfig.YOUTUBE_PLAYLIST_CACHE, key = "#playlistId")
    public FetchedMedia fetchPlaylist(String playlistId) {
        requireApiKey();
        int spent = 0;

        // 1. playlists.list (1 quota unit)
        quotaTracker.consume(1, "playlists.list");
        spent += 1;
        JsonNode playlistResp = getJson("/playlists?part=snippet&id={id}&key={key}", playlistId, apiKey);
        JsonNode items = playlistResp.path("items");
        if (!items.isArray() || items.isEmpty()) {
            throw ApiException.badRequest("YouTube playlist not found or is private: " + playlistId);
        }

        JsonNode snippet = items.get(0).path("snippet");
        String playlistTitle = snippet.path("title").asText("Untitled Series");
        String playlistDesc = snippet.path("description").asText("");
        String channelId = snippet.path("channelId").asText(null);
        String channelTitle = snippet.path("channelTitle").asText("Independent Creator");
        String posterUrl = pickThumbnail(snippet.path("thumbnails"), null);

        // 2. playlistItems.list (1 quota unit per page of up to 50 items)
        record RawItem(String videoId, String title, String thumbnail, LocalDate publishedAt) {}
        List<RawItem> rawItems = new ArrayList<>();
        String nextPageToken = null;
        int pages = 0;

        do {
            quotaTracker.consume(1, "playlistItems.list");
            spent += 1;
            JsonNode pageResp = nextPageToken == null
                    ? getJson("/playlistItems?part=snippet,contentDetails&maxResults=50&playlistId={pid}&key={key}",
                            playlistId, apiKey)
                    : getJson("/playlistItems?part=snippet,contentDetails&maxResults=50&playlistId={pid}&pageToken={tok}&key={key}",
                            playlistId, nextPageToken, apiKey);

            for (JsonNode item : pageResp.path("items")) {
                JsonNode s = item.path("snippet");
                String vid = item.path("contentDetails").path("videoId").asText(
                        s.path("resourceId").path("videoId").asText("")
                );
                if (vid.isBlank()) continue;
                String epTitle = s.path("title").asText("Episode");
                String thumb = pickThumbnail(s.path("thumbnails"), vid);
                LocalDate pub = parseDate(item.path("contentDetails").path("videoPublishedAt").asText(
                        s.path("publishedAt").asText("")
                ));
                rawItems.add(new RawItem(vid, epTitle, thumb, pub));
            }
            nextPageToken = pageResp.path("nextPageToken").asText(null);
            pages++;
        } while (nextPageToken != null && !nextPageToken.isBlank() && pages < MAX_PLAYLIST_PAGES);

        if (rawItems.isEmpty()) {
            throw ApiException.badRequest("Playlist contains no videos");
        }

        // 3. Batched videos.list (1 quota unit per 50 video IDs)
        List<String> videoIds = rawItems.stream().map(RawItem::videoId).distinct().toList();
        int batchCount = (int) Math.ceil((double) videoIds.size() / VIDEO_BATCH_SIZE);
        Map<String, VideoDetails> detailsMap = fetchVideoDetailsBatch(videoIds);
        spent += batchCount;

        List<FetchedEpisode> episodes = new ArrayList<>();
        Set<String> seenVideoIds = new HashSet<>();
        int epNum = 1;
        int earliestYear = LocalDate.now(ZoneOffset.UTC).getYear();
        boolean foundYear = false;

        for (RawItem raw : rawItems) {
            if (!seenVideoIds.add(raw.videoId())) continue;
            VideoDetails details = detailsMap.get(raw.videoId());
            boolean deletedTitle = "Deleted video".equalsIgnoreCase(raw.title())
                    || "Private video".equalsIgnoreCase(raw.title());

            boolean available = details != null && details.available() && !deletedTitle;
            boolean embeddable = details != null && details.embeddable();
            int duration = details != null ? details.durationSec() : 0;
            String epName = (details != null && !details.title().isBlank()) ? details.title() : raw.title();
            String thumb = (details != null && details.thumbnailUrl() != null) ? details.thumbnailUrl() : raw.thumbnail();
            LocalDate pub = details != null && details.publishedAt() != null ? details.publishedAt() : raw.publishedAt();
            if (pub != null) {
                earliestYear = foundYear ? Math.min(earliestYear, pub.getYear()) : pub.getYear();
                foundYear = true;
            }
            episodes.add(new FetchedEpisode(epNum++, raw.videoId(), epName, duration, available, embeddable, thumb, pub));
        }

        if ((posterUrl == null || posterUrl.isBlank()) && !episodes.isEmpty()) {
            posterUrl = episodes.get(0).thumbnailUrl();
        }

        return new FetchedMedia(
                SourceType.PLAYLIST, playlistId, playlistTitle, playlistDesc,
                channelId, channelTitle, posterUrl, earliestYear, episodes, spent
        );
    }

    @Cacheable(value = CacheConfig.YOUTUBE_VIDEO_CACHE, key = "#videoId")
    public FetchedMedia fetchSingleVideo(String videoId) {
        requireApiKey();
        Map<String, VideoDetails> detailsMap = fetchVideoDetailsBatch(List.of(videoId));
        VideoDetails v = detailsMap.get(videoId);
        if (v == null || !v.available()) {
            throw ApiException.badRequest("YouTube video not found or is private: " + videoId);
        }
        int year = v.publishedAt() != null ? v.publishedAt().getYear() : LocalDate.now(ZoneOffset.UTC).getYear();
        FetchedEpisode ep = new FetchedEpisode(
                1, v.videoId(), v.title(), v.durationSec(), true, v.embeddable(), v.thumbnailUrl(), v.publishedAt()
        );
        return new FetchedMedia(
                SourceType.VIDEO, videoId, v.title(), v.description(),
                v.channelId(), v.channelTitle(), v.thumbnailUrl(), year, List.of(ep), 1
        );
    }

    public Map<String, VideoDetails> fetchVideoDetailsBatch(List<String> videoIds) {
        requireApiKey();
        Map<String, VideoDetails> map = new LinkedHashMap<>();
        if (videoIds == null || videoIds.isEmpty()) {
            return map;
        }
        List<String> uniqueIds = videoIds.stream().distinct().toList();
        for (int i = 0; i < uniqueIds.size(); i += VIDEO_BATCH_SIZE) {
            List<String> chunk = uniqueIds.subList(i, Math.min(i + VIDEO_BATCH_SIZE, uniqueIds.size()));
            quotaTracker.consume(1, "videos.list(" + chunk.size() + ")");
            String joined = String.join(",", chunk);
            JsonNode resp = getJson("/videos?part=snippet,contentDetails,status&id={ids}&key={key}", joined, apiKey);

            for (JsonNode item : resp.path("items")) {
                String id = item.path("id").asText("");
                if (id.isBlank()) continue;
                JsonNode snippet = item.path("snippet");
                JsonNode status = item.path("status");
                String privacy = status.path("privacyStatus").asText("public");
                boolean isAvailable = !"private".equalsIgnoreCase(privacy);
                boolean isEmbeddable = status.path("embeddable").asBoolean(true);
                int duration = YoutubeUrlParser.parseIsoDurationSeconds(item.path("contentDetails").path("duration").asText(""));
                String thumb = pickThumbnail(snippet.path("thumbnails"), id);
                LocalDate pub = parseDate(snippet.path("publishedAt").asText(""));

                map.put(id, new VideoDetails(
                        id,
                        snippet.path("title").asText("Untitled"),
                        snippet.path("description").asText(""),
                        snippet.path("channelId").asText(null),
                        snippet.path("channelTitle").asText("Independent Creator"),
                        duration,
                        isAvailable,
                        isEmbeddable,
                        thumb,
                        pub
                ));
            }
        }
        return map;
    }

    private JsonNode getJson(String uriTemplate, Object... uriVars) {
        try {
            return restClient.get()
                    .uri(uriTemplate, uriVars)
                    .retrieve()
                    .body(JsonNode.class);
        } catch (RestClientResponseException ex) {
            HttpStatusCode code = ex.getStatusCode();
            log.warn("YouTube API returned HTTP {}: {}", code.value(), ex.getResponseBodyAsString());
            if (code.value() == 403 && ex.getResponseBodyAsString().contains("quotaExceeded")) {
                throw ApiException.serviceUnavailable("YouTube API quota exceeded upstream. Try again tomorrow.");
            }
            if (code.value() == 400 || code.value() == 404) {
                throw ApiException.badRequest("YouTube resource could not be retrieved (check URL and privacy settings)");
            }
            throw ApiException.serviceUnavailable("YouTube Data API temporarily unavailable (HTTP " + code.value() + ")");
        }
    }

    private void requireApiKey() {
        if (apiKey.isBlank() || apiKey.equals("your-youtube-data-api-key")) {
            throw ApiException.serviceUnavailable(
                    "YOUTUBE_API_KEY is not configured. Set a valid YouTube Data API v3 key in .env to import live URLs.");
        }
    }

    private static String pickThumbnail(JsonNode thumbs, String fallbackVideoId) {
        for (String key : List.of("maxres", "standard", "high", "medium", "default")) {
            String url = thumbs.path(key).path("url").asText("");
            if (!url.isBlank()) return url;
        }
        return fallbackVideoId != null ? "https://i.ytimg.com/vi/" + fallbackVideoId + "/hqdefault.jpg" : null;
    }

    private static LocalDate parseDate(String isoTimestamp) {
        if (isoTimestamp == null || isoTimestamp.isBlank()) return null;
        try {
            return Instant.parse(isoTimestamp).atZone(ZoneOffset.UTC).toLocalDate();
        } catch (Exception ex) {
            return null;
        }
    }
}
