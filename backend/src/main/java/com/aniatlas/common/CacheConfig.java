package com.aniatlas.common;

import com.github.benmanes.caffeine.cache.Caffeine;
import org.springframework.cache.CacheManager;
import org.springframework.cache.caffeine.CaffeineCacheManager;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.time.Duration;

@Configuration
public class CacheConfig {

    public static final String YOUTUBE_PLAYLIST_CACHE = "youtubePlaylists";
    public static final String YOUTUBE_VIDEO_CACHE = "youtubeVideos";
    public static final String REFERENCE_DATA_CACHE = "referenceData";

    @Bean
    public CacheManager cacheManager() {
        CaffeineCacheManager manager = new CaffeineCacheManager(
                YOUTUBE_PLAYLIST_CACHE,
                YOUTUBE_VIDEO_CACHE,
                REFERENCE_DATA_CACHE
        );
        manager.setCaffeine(Caffeine.newBuilder()
                .maximumSize(500)
                .expireAfterWrite(Duration.ofMinutes(30)));
        return manager;
    }
}
