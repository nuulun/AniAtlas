package com.aniatlas.activity;

import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface ReviewRepository extends JpaRepository<Review, Long> {
    List<Review> findByTitleIdOrderByCreatedAtDesc(Long titleId);
}
