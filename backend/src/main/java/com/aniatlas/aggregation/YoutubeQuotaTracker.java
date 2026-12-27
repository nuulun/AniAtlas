package com.aniatlas.aggregation;

import com.aniatlas.common.ApiException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;

@Service
public class YoutubeQuotaTracker {

    private static final Logger log = LoggerFactory.getLogger(YoutubeQuotaTracker.class);

    private final YoutubeQuotaUsageRepository repository;
    private final int dailyLimit;

    public YoutubeQuotaTracker(
            YoutubeQuotaUsageRepository repository,
            @Value("${aniatlas.youtube.daily-quota-limit:9000}") int dailyLimit
    ) {
        this.repository = repository;
        this.dailyLimit = dailyLimit;
    }

    @Transactional
    public synchronized int consume(int units, String operation) {
        LocalDate today = LocalDate.now(ZoneOffset.UTC);
        YoutubeQuotaUsage usage = repository.findById(today)
                .orElseGet(() -> new YoutubeQuotaUsage(today, 0));

        if (usage.getUnitsUsed() + units > dailyLimit) {
            log.warn("YouTube daily quota guard triggered: used={}, requested={}, limit={}",
                    usage.getUnitsUsed(), units, dailyLimit);
            throw ApiException.serviceUnavailable(
                    "Daily YouTube API quota buffer (" + dailyLimit + " units) exhausted. Please try again tomorrow.");
        }

        usage.setUnitsUsed(usage.getUnitsUsed() + units);
        usage.setUpdatedAt(Instant.now());
        repository.save(usage);
        log.info("YouTube API quota: +{} units for {} (total today: {}/{})",
                units, operation, usage.getUnitsUsed(), dailyLimit);
        return usage.getUnitsUsed();
    }

    @Transactional(readOnly = true)
    public QuotaStatus getStatus() {
        LocalDate today = LocalDate.now(ZoneOffset.UTC);
        int used = repository.findById(today).map(YoutubeQuotaUsage::getUnitsUsed).orElse(0);
        return new QuotaStatus(today, used, dailyLimit, Math.max(0, dailyLimit - used));
    }

    public record QuotaStatus(LocalDate date, int unitsUsed, int dailyLimit, int remaining) {}
}
