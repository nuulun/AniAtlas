package com.aniatlas.aggregation;

import org.springframework.data.jpa.repository.JpaRepository;
import java.time.LocalDate;

public interface YoutubeQuotaUsageRepository extends JpaRepository<YoutubeQuotaUsage, LocalDate> {}
