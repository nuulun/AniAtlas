package com.aniatlas.activity;

import com.aniatlas.activity.ActivityDtos.*;
import com.aniatlas.auth.AuthenticatedUser;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api")
public class ActivityController {

    private final ActivityService activityService;

    public ActivityController(ActivityService activityService) {
        this.activityService = activityService;
    }

    @PutMapping("/titles/{id}/rating")
    public RatingResponse rateTitle(
            @AuthenticationPrincipal AuthenticatedUser user,
            @PathVariable Long id,
            @Valid @RequestBody RateRequest req
    ) {
        return activityService.rateTitle(user.id(), id, req.score());
    }

    @GetMapping("/titles/{id}/reviews")
    public List<ReviewDto> listReviews(@PathVariable Long id) {
        return activityService.listReviews(id);
    }

    @PostMapping("/titles/{id}/reviews")
    @ResponseStatus(HttpStatus.CREATED)
    public ReviewDto createReview(
            @AuthenticationPrincipal AuthenticatedUser user,
            @PathVariable Long id,
            @Valid @RequestBody CreateReviewRequest req
    ) {
        return activityService.createReview(user.id(), id, req.body());
    }

    @GetMapping("/titles/{id}/my-state")
    public TitleUserStateDto myTitleState(
            @AuthenticationPrincipal AuthenticatedUser user,
            @PathVariable Long id
    ) {
        return activityService.getUserStateForTitle(user.id(), id);
    }

    @GetMapping("/me/lists")
    public List<ListEntryDto> myLists(@AuthenticationPrincipal AuthenticatedUser user) {
        return activityService.getUserLists(user.id());
    }

    @PutMapping("/me/lists/{titleId}")
    public ListEntryDto upsertList(
            @AuthenticationPrincipal AuthenticatedUser user,
            @PathVariable Long titleId,
            @Valid @RequestBody UpsertListRequest req
    ) {
        return activityService.upsertListEntry(user.id(), titleId, req);
    }

    @DeleteMapping("/me/lists/{titleId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void removeFromList(
            @AuthenticationPrincipal AuthenticatedUser user,
            @PathVariable Long titleId
    ) {
        activityService.removeFromList(user.id(), titleId);
    }

    @GetMapping("/me/notifications")
    public NotificationsResponse notifications(@AuthenticationPrincipal AuthenticatedUser user) {
        return activityService.getNotifications(user.id());
    }

    @PatchMapping("/me/notifications/{id}/read")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void markRead(@AuthenticationPrincipal AuthenticatedUser user, @PathVariable Long id) {
        activityService.markNotificationRead(user.id(), id);
    }

    @PostMapping("/me/notifications/read-all")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void markAllRead(@AuthenticationPrincipal AuthenticatedUser user) {
        activityService.markAllRead(user.id());
    }
}
