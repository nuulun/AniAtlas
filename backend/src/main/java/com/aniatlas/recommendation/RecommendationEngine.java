package com.aniatlas.recommendation;

import org.springframework.stereotype.Component;

import java.util.*;

/**
 * Pure, deterministic TF-IDF / IDF-weighted content-based recommendation engine (FR-16, FR-17, FR-18).
 * Kept free of persistence dependencies so it can be unit-tested and reproduced directly in offline evaluation.
 */
@Component
public class RecommendationEngine {

    private static final double GENRE_TYPE_WEIGHT = 1.0;
    private static final double TAG_TYPE_WEIGHT = 1.2;
    private static final double RATING_TIEBREAKER_WEIGHT = 0.05;

    public record Feature(String key, String label, boolean isTag) {}

    public record ItemFeatures(
            Long titleId,
            double avgRating,
            List<Feature> features
    ) {}

    public record UserSignal(
            Set<String> preferredGenreKeys,
            Map<Long, Short> ratingsByTitle,
            Map<Long, String> listTypeByTitle
    ) {}

    public record RankedItem(
            Long titleId,
            double score,
            double similarity,
            List<String> because
    ) {}

    public List<RankedItem> rank(List<ItemFeatures> corpus, UserSignal signal, int limit) {
        if (corpus.isEmpty() || limit <= 0) {
            return List.of();
        }

        // 1. Compute document frequency & smooth IDF per feature across approved catalogue
        int n = corpus.size();
        Map<String, Integer> df = new HashMap<>();
        Map<String, String> labels = new HashMap<>();
        for (ItemFeatures item : corpus) {
            Set<String> seenInItem = new HashSet<>();
            for (Feature f : item.features()) {
                labels.putIfAbsent(f.key(), f.label());
                if (seenInItem.add(f.key())) {
                    df.merge(f.key(), 1, Integer::sum);
                }
            }
        }
        Map<String, Double> idf = new HashMap<>();
        for (Map.Entry<String, Integer> e : df.entrySet()) {
            idf.put(e.getKey(), Math.log((n + 1.0) / (e.getValue() + 1.0)) + 1.0);
        }

        // 2. Build weighted feature vectors per item
        Map<Long, Map<String, Double>> itemVectors = new HashMap<>();
        for (ItemFeatures item : corpus) {
            Map<String, Double> vec = new HashMap<>();
            for (Feature f : item.features()) {
                double typeW = f.isTag() ? TAG_TYPE_WEIGHT : GENRE_TYPE_WEIGHT;
                vec.put(f.key(), typeW * idf.getOrDefault(f.key(), 1.0));
            }
            itemVectors.put(item.titleId(), vec);
        }

        // 3. Build user preference profile vector p
        Map<String, Double> profile = new HashMap<>();

        // 3a. Cold-start / profile preferred genres
        for (String genreKey : signal.preferredGenreKeys()) {
            double weight = 1.2 * idf.getOrDefault(genreKey, 1.0);
            profile.merge(genreKey, weight, Double::sum);
        }

        // 3b. Ratings centered on user's mean (or neutral 5.5 if user rated <= 1 title)
        if (!signal.ratingsByTitle().isEmpty()) {
            double mean = signal.ratingsByTitle().size() == 1
                    ? 5.5
                    : signal.ratingsByTitle().values().stream().mapToInt(Short::intValue).average().orElse(5.5);

            for (Map.Entry<Long, Short> entry : signal.ratingsByTitle().entrySet()) {
                Map<String, Double> vec = itemVectors.get(entry.getKey());
                if (vec == null) continue;
                double delta = entry.getValue() - mean;
                if (Math.abs(delta) < 1e-6) continue;
                for (Map.Entry<String, Double> fv : vec.entrySet()) {
                    profile.merge(fv.getKey(), delta * fv.getValue(), Double::sum);
                }
            }
        }

        // 3c. Personal watch lists
        for (Map.Entry<Long, String> entry : signal.listTypeByTitle().entrySet()) {
            Map<String, Double> vec = itemVectors.get(entry.getKey());
            if (vec == null) continue;
            double listWeight = switch (entry.getValue()) {
                case "WATCHING", "COMPLETED" -> 1.0;
                case "PLANNED" -> 0.4;
                case "DROPPED" -> -0.5;
                default -> 0.0;
            };
            if (listWeight == 0.0) continue;
            for (Map.Entry<String, Double> fv : vec.entrySet()) {
                profile.merge(fv.getKey(), listWeight * fv.getValue(), Double::sum);
            }
        }

        double profileNorm = norm(profile);
        if (profileNorm <= 1e-9) {
            return List.of();
        }

        // 4. Score all unseen titles
        Set<Long> seenIds = new HashSet<>();
        seenIds.addAll(signal.ratingsByTitle().keySet());
        seenIds.addAll(signal.listTypeByTitle().keySet());

        List<RankedItem> ranked = new ArrayList<>();
        for (ItemFeatures item : corpus) {
            if (seenIds.contains(item.titleId())) continue;
            Map<String, Double> vec = itemVectors.get(item.titleId());
            if (vec == null || vec.isEmpty()) continue;

            double itemNorm = norm(vec);
            if (itemNorm <= 1e-9) continue;

            double dot = 0.0;
            List<Map.Entry<String, Double>> contributions = new ArrayList<>();
            for (Map.Entry<String, Double> fv : vec.entrySet()) {
                double pVal = profile.getOrDefault(fv.getKey(), 0.0);
                double contrib = pVal * fv.getValue();
                dot += contrib;
                if (contrib > 0.0) {
                    contributions.add(Map.entry(fv.getKey(), contrib));
                }
            }

            double cosine = dot / (profileNorm * itemNorm);
            if (cosine <= 0.0 || contributions.isEmpty()) continue;

            contributions.sort((a, b) -> Double.compare(b.getValue(), a.getValue()));
            List<String> because = contributions.stream()
                    .limit(2)
                    .map(e -> labels.getOrDefault(e.getKey(), e.getKey()))
                    .toList();

            double normalizedRating = Math.max(0.0, Math.min(1.0, item.avgRating() / 10.0));
            double finalScore = cosine + RATING_TIEBREAKER_WEIGHT * normalizedRating;

            ranked.add(new RankedItem(item.titleId(), round4(finalScore), round4(cosine), because));
        }

        ranked.sort(Comparator.comparingDouble(RankedItem::score).reversed()
                .thenComparingLong(RankedItem::titleId));

        return ranked.stream().limit(limit).toList();
    }

    private static double norm(Map<String, Double> vector) {
        double sum = 0.0;
        for (double v : vector.values()) {
            sum += v * v;
        }
        return Math.sqrt(sum);
    }

    private static double round4(double v) {
        return Math.round(v * 10000.0) / 10000.0;
    }
}
