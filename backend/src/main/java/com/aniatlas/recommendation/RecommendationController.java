package com.aniatlas.recommendation;

import com.aniatlas.auth.AuthenticatedUser;
import com.aniatlas.recommendation.RecommendationDtos.RecommendedTitleDto;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api")
public class RecommendationController {

    private final RecommendationService recommendationService;

    public RecommendationController(RecommendationService recommendationService) {
        this.recommendationService = recommendationService;
    }

    @GetMapping("/me/recommendations")
    public List<RecommendedTitleDto> myRecommendations(
            @AuthenticationPrincipal AuthenticatedUser user,
            @RequestParam(defaultValue = "12") int limit
    ) {
        return recommendationService.recommendForUser(user.id(), limit);
    }

    @GetMapping("/recommendations/guest")
    public List<RecommendedTitleDto> guestRecommendations(
            @RequestParam List<String> genres,
            @RequestParam(defaultValue = "8") int limit
    ) {
        return recommendationService.recommendForGuest(genres, limit);
    }
}
