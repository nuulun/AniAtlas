package com.aniatlas.recommendation;

import com.aniatlas.recommendation.RecommendationEngine.*;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;

class RecommendationEngineTest {

    private final RecommendationEngine engine = new RecommendationEngine();

    private List<ItemFeatures> sampleCorpus() {
        return List.of(
                new ItemFeatures(1L, 9.2, List.of(
                        new Feature("G:horror", "Horror", false),
                        new Feature("G:comedy", "Comedy", false),
                        new Feature("T:dark-comedy", "dark comedy", true)
                )),
                new ItemFeatures(2L, 8.9, List.of(
                        new Feature("G:horror", "Horror", false),
                        new Feature("G:mystery", "Mystery", false),
                        new Feature("T:analog-horror", "analog horror", true)
                )),
                new ItemFeatures(3L, 8.4, List.of(
                        new Feature("G:horror", "Horror", false),
                        new Feature("G:comedy", "Comedy", false),
                        new Feature("T:dark-comedy", "dark comedy", true),
                        new Feature("T:surreal", "surreal", true)
                )),
                new ItemFeatures(4L, 9.0, List.of(
                        new Feature("G:slice-of-life", "Slice of Life", false),
                        new Feature("T:family", "family", true)
                ))
        );
    }

    @Test
    void coldStartUserWithThreeFavouriteGenresGetsExplainableResults() {
        var signal = new UserSignal(Set.of("G:horror", "G:comedy", "G:mystery"), Map.of(), Map.of());
        var ranked = engine.rank(sampleCorpus(), signal, 5);

        assertThat(ranked).isNotEmpty();
        assertThat(ranked.stream().map(RankedItem::titleId)).doesNotContain(4L);
        assertThat(ranked.get(0).because()).isNotEmpty();
        assertThat(ranked.get(0).because()).hasSizeLessThanOrEqualTo(2);
    }

    @Test
    void excludesAlreadySeenTitlesAndPrioritizesSharedSpecificTags() {
        // User loved title #1 (Horror + Comedy + dark comedy) and disliked title #4 (Slice of Life)
        var signal = new UserSignal(
                Set.of("G:horror"),
                Map.of(1L, (short) 10, 4L, (short) 3),
                Map.of(1L, "COMPLETED")
        );

        var ranked = engine.rank(sampleCorpus(), signal, 5);

        assertThat(ranked.stream().map(RankedItem::titleId)).doesNotContain(1L, 4L);
        assertThat(ranked.get(0).titleId()).isEqualTo(3L);
        assertThat(ranked.get(0).because()).contains("dark comedy");
    }
}
