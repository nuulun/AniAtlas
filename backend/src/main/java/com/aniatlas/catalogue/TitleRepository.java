package com.aniatlas.catalogue;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.Collection;
import java.util.List;
import java.util.Optional;

public interface TitleRepository extends JpaRepository<Title, Long> {

    boolean existsBySourcePlaylistId(String sourcePlaylistId);
    boolean existsBySourceVideoId(String sourceVideoId);

    List<Title> findByModerationStatusOrderByCreatedAtDesc(ModerationStatus status);

    @Query("SELECT DISTINCT t FROM Title t " +
           "LEFT JOIN FETCH t.genres " +
           "LEFT JOIN FETCH t.tags " +
           "LEFT JOIN FETCH t.authors " +
           "WHERE t.id = :id")
    Optional<Title> findDetailById(@Param("id") Long id);

    @Query("SELECT DISTINCT t FROM Title t " +
           "LEFT JOIN FETCH t.genres " +
           "LEFT JOIN FETCH t.tags " +
           "LEFT JOIN FETCH t.authors " +
           "WHERE t.id IN :ids")
    List<Title> findAllWithMetadataByIdIn(@Param("ids") Collection<Long> ids);

    @Query("SELECT DISTINCT t FROM Title t " +
           "LEFT JOIN FETCH t.genres " +
           "LEFT JOIN FETCH t.tags " +
           "LEFT JOIN FETCH t.authors " +
           "WHERE t.moderationStatus = 'APPROVED'")
    List<Title> findAllApprovedWithMetadata();
}
