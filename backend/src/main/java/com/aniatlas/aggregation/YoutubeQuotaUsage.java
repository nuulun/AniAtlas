package com.aniatlas.aggregation;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;
import java.time.LocalDate;

@Entity
@Table(name = "youtube_quota_usage")
public class YoutubeQuotaUsage {

    @Id
    @Column(name = "usage_date")
    private LocalDate usageDate;

    @Column(name = "units_used", nullable = false)
    private int unitsUsed;

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt = Instant.now();

    public YoutubeQuotaUsage() {}

    public YoutubeQuotaUsage(LocalDate usageDate, int unitsUsed) {
        this.usageDate = usageDate;
        this.unitsUsed = unitsUsed;
        this.updatedAt = Instant.now();
    }

    public LocalDate getUsageDate() { return usageDate; }
    public int getUnitsUsed() { return unitsUsed; }
    public void setUnitsUsed(int unitsUsed) { this.unitsUsed = unitsUsed; }
    public Instant getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(Instant updatedAt) { this.updatedAt = updatedAt; }
}
