package com.aniatlas.aggregation;

import com.aniatlas.aggregation.AggregationDtos.*;
import com.aniatlas.auth.AuthenticatedUser;
import com.aniatlas.catalogue.CatalogueDtos.TitleDetailDto;
import com.aniatlas.catalogue.CatalogueDtos.TitleSummaryDto;
import com.aniatlas.catalogue.ModerationStatus;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api")
public class AggregationController {

    private final AggregationService aggregationService;
    private final YoutubeQuotaTracker quotaTracker;

    public AggregationController(AggregationService aggregationService, YoutubeQuotaTracker quotaTracker) {
        this.aggregationService = aggregationService;
        this.quotaTracker = quotaTracker;
    }

    @PostMapping("/submissions/preview")
    public PreviewResponse preview(@Valid @RequestBody PreviewRequest req) {
        return aggregationService.previewUrl(req.youtubeUrl());
    }

    @PostMapping("/submissions")
    @ResponseStatus(HttpStatus.CREATED)
    public TitleDetailDto submit(
            @AuthenticationPrincipal AuthenticatedUser user,
            @Valid @RequestBody SubmitTitleRequest req
    ) {
        return aggregationService.submitTitle(user, req);
    }

    @PostMapping("/titles/{id}/seasons/import")
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasAnyRole('AUTHOR', 'MODERATOR')")
    public TitleDetailDto attachSeason(
            @PathVariable Long id,
            @Valid @RequestBody AttachSeasonRequest req
    ) {
        return aggregationService.attachSeasonPlaylist(id, req);
    }

    @GetMapping("/moderation/submissions")
    @PreAuthorize("hasRole('MODERATOR')")
    public List<TitleSummaryDto> moderationQueue(
            @RequestParam(defaultValue = "PENDING") ModerationStatus status
    ) {
        return aggregationService.listByModerationStatus(status);
    }

    @PostMapping("/moderation/submissions/{id}/approve")
    @PreAuthorize("hasRole('MODERATOR')")
    public TitleDetailDto approve(
            @PathVariable Long id,
            @RequestBody(required = false) ModerationDecisionRequest req
    ) {
        return aggregationService.approveSubmission(id, req != null ? req.note() : null);
    }

    @PostMapping("/moderation/submissions/{id}/reject")
    @PreAuthorize("hasRole('MODERATOR')")
    public TitleDetailDto reject(
            @PathVariable Long id,
            @RequestBody(required = false) ModerationDecisionRequest req
    ) {
        return aggregationService.rejectSubmission(id, req != null ? req.note() : null);
    }

    @GetMapping("/moderation/quota")
    @PreAuthorize("hasRole('MODERATOR')")
    public YoutubeQuotaTracker.QuotaStatus quotaStatus() {
        return quotaTracker.getStatus();
    }

    @PostMapping("/moderation/sync")
    @PreAuthorize("hasRole('MODERATOR')")
    public SyncReportDto triggerSync() {
        return aggregationService.syncPublishedTitles();
    }
}
