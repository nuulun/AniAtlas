package com.aniatlas.recommendation;

import com.aniatlas.catalogue.CatalogueDtos.TitleSummaryDto;
import java.util.List;

public final class RecommendationDtos {

    private RecommendationDtos() {}

    public record RecommendedTitleDto(
            TitleSummaryDto title,
            double score,
            double similarity,
            List<String> because
    ) {}
}
