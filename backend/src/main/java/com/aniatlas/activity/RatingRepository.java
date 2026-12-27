package com.aniatlas.activity;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.List;
import java.util.Optional;

public interface RatingRepository extends JpaRepository<Rating, RatingId> {
    List<Rating> findByIdUserId(Long userId);
    Optional<Rating> findByIdUserIdAndIdTitleId(Long userId, Long titleId);

    @Query("SELECT AVG(r.score) FROM Rating r WHERE r.id.titleId = :titleId")
    Double findAverageByTitleId(@Param("titleId") Long titleId);

    @Query("SELECT COUNT(r) FROM Rating r WHERE r.id.titleId = :titleId")
    long countByTitleId(@Param("titleId") Long titleId);
}
