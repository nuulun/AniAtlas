package com.aniatlas.catalogue;

import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Collection;
import java.util.List;
import java.util.Optional;

public interface EpisodeRepository extends JpaRepository<Episode, Long> {
    boolean existsByYoutubeVideoId(String youtubeVideoId);
    Optional<Episode> findByYoutubeVideoId(String youtubeVideoId);
    List<Episode> findByYoutubeVideoIdIn(Collection<String> videoIds);
}
