package com.aniatlas.aggregation;

import com.aniatlas.catalogue.SourceType;
import com.aniatlas.common.ApiException;

import java.net.URI;
import java.time.Duration;
import java.util.HashMap;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public final class YoutubeUrlParser {

    private static final Pattern PLAYLIST_ID_PATTERN = Pattern.compile("^[A-Za-z0-9_-]{10,128}$");
    private static final Pattern VIDEO_ID_PATTERN = Pattern.compile("^[A-Za-z0-9_-]{11}$");

    private YoutubeUrlParser() {}

    public record ParsedSource(SourceType type, String id) {}

    public static ParsedSource parse(String rawUrl) {
        if (rawUrl == null || rawUrl.isBlank()) {
            throw ApiException.badRequest("YouTube URL is required");
        }
        String trimmed = rawUrl.trim();
        URI uri;
        try {
            uri = URI.create(trimmed);
        } catch (IllegalArgumentException ex) {
            throw ApiException.badRequest("Invalid URL format");
        }

        String host = uri.getHost();
        if (host == null) {
            throw ApiException.badRequest("URL must include a valid YouTube host");
        }
        String normalizedHost = host.toLowerCase();
        boolean isYoutube = normalizedHost.equals("youtube.com")
                || normalizedHost.endsWith(".youtube.com")
                || normalizedHost.equals("youtu.be");
        if (!isYoutube) {
            throw ApiException.badRequest("Only YouTube URLs are supported (youtube.com or youtu.be)");
        }

        Map<String, String> query = parseQuery(uri.getRawQuery());
        String path = uri.getPath() != null ? uri.getPath() : "";

        // Prefer playlist if URL is explicitly /playlist or carries a list= param (not WL/LL/RD)
        String listId = query.get("list");
        if (listId != null && !listId.isBlank() && !isAutoMixPlaylist(listId)) {
            if (!PLAYLIST_ID_PATTERN.matcher(listId).matches()) {
                throw ApiException.badRequest("Invalid YouTube playlist ID");
            }
            return new ParsedSource(SourceType.PLAYLIST, listId);
        }

        // Single video: youtube.com/watch?v=...
        String videoId = query.get("v");
        if (videoId != null && !videoId.isBlank()) {
            return validateVideo(videoId);
        }

        // Short link: youtu.be/<videoId>
        if (normalizedHost.equals("youtu.be")) {
            String segment = firstPathSegment(path);
            if (segment != null) {
                return validateVideo(segment);
            }
        }

        // Shorts or embed: youtube.com/shorts/<id> or /embed/<id>
        Matcher pathMatcher = Pattern.compile("^/(shorts|embed|live)/([A-Za-z0-9_-]{11})").matcher(path);
        if (pathMatcher.find()) {
            return validateVideo(pathMatcher.group(2));
        }

        throw ApiException.badRequest("Could not extract a YouTube playlist ID or video ID from the URL");
    }

    public static int parseIsoDurationSeconds(String isoDuration) {
        if (isoDuration == null || isoDuration.isBlank()) {
            return 0;
        }
        try {
            long sec = Duration.parse(isoDuration).getSeconds();
            return (int) Math.max(0, Math.min(sec, Integer.MAX_VALUE));
        } catch (Exception ex) {
            return 0;
        }
    }

    private static ParsedSource validateVideo(String videoId) {
        if (!VIDEO_ID_PATTERN.matcher(videoId).matches()) {
            throw ApiException.badRequest("Invalid YouTube video ID");
        }
        return new ParsedSource(SourceType.VIDEO, videoId);
    }

    private static boolean isAutoMixPlaylist(String listId) {
        return listId.equals("WL") || listId.equals("LL") || listId.startsWith("RD");
    }

    private static String firstPathSegment(String path) {
        if (path == null || path.isBlank()) return null;
        String cleaned = path.startsWith("/") ? path.substring(1) : path;
        int slash = cleaned.indexOf('/');
        String seg = slash >= 0 ? cleaned.substring(0, slash) : cleaned;
        return seg.isBlank() ? null : seg;
    }

    private static Map<String, String> parseQuery(String rawQuery) {
        Map<String, String> map = new HashMap<>();
        if (rawQuery == null || rawQuery.isBlank()) return map;
        for (String pair : rawQuery.split("&")) {
            int idx = pair.indexOf('=');
            if (idx > 0 && idx < pair.length() - 1) {
                map.put(pair.substring(0, idx), pair.substring(idx + 1));
            }
        }
        return map;
    }
}
