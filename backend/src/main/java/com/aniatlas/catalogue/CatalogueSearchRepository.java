package com.aniatlas.catalogue;

import jakarta.persistence.EntityManager;
import jakarta.persistence.Query;
import org.springframework.stereotype.Repository;

import java.util.*;

@Repository
public class CatalogueSearchRepository {

    private final EntityManager entityManager;

    public CatalogueSearchRepository(EntityManager entityManager) {
        this.entityManager = entityManager;
    }

    public record SearchCriteria(
            String q,
            List<String> genres,
            List<String> tags,
            List<TitleFormat> formats,
            List<TitleStatus> statuses,
            Integer yearFrom,
            Integer yearTo,
            String sort,
            int page,
            int size
    ) {}

    public record SearchResult(List<Long> titleIds, long totalElements) {}

    @SuppressWarnings("unchecked")
    public SearchResult searchApprovedTitles(SearchCriteria c) {
        StringBuilder where = new StringBuilder(" WHERE t.moderation_status = 'APPROVED' ");
        Map<String, Object> params = new HashMap<>();

        boolean hasQuery = c.q() != null && !c.q().isBlank();
        String trimmedQ = hasQuery ? c.q().trim() : null;

        if (hasQuery) {
            where.append("""
                     AND (
                        t.search_vector @@ (plainto_tsquery('english', :q) || plainto_tsquery('simple', :q))
                        OR similarity(t.name, :q) > 0.22
                        OR t.name ILIKE :ilikeQ
                        OR EXISTS (
                            SELECT 1 FROM title_author ta
                            JOIN author a ON a.id = ta.author_id
                            WHERE ta.title_id = t.id
                              AND (a.name ILIKE :ilikeQ OR similarity(a.name, :q) > 0.30)
                        )
                     )
                    """);
            params.put("q", trimmedQ);
            params.put("ilikeQ", "%" + trimmedQ + "%");
        }

        if (c.genres() != null && !c.genres().isEmpty()) {
            List<String> lowerGenres = c.genres().stream().map(String::toLowerCase).distinct().toList();
            where.append("""
                     AND (
                        SELECT COUNT(DISTINCT g.slug)
                        FROM title_genre tg
                        JOIN genre g ON g.id = tg.genre_id
                        WHERE tg.title_id = t.id AND LOWER(g.slug) IN (:genres)
                     ) = :genreCount
                    """);
            params.put("genres", lowerGenres);
            params.put("genreCount", lowerGenres.size());
        }

        if (c.tags() != null && !c.tags().isEmpty()) {
            List<String> lowerTags = c.tags().stream().map(String::toLowerCase).distinct().toList();
            where.append("""
                     AND (
                        SELECT COUNT(DISTINCT tg2.slug)
                        FROM title_tag tt
                        JOIN tag tg2 ON tg2.id = tt.tag_id
                        WHERE tt.title_id = t.id AND LOWER(tg2.slug) IN (:tags)
                     ) = :tagCount
                    """);
            params.put("tags", lowerTags);
            params.put("tagCount", lowerTags.size());
        }

        if (c.formats() != null && !c.formats().isEmpty()) {
            where.append(" AND t.format IN (:formats) ");
            params.put("formats", c.formats().stream().map(Enum::name).toList());
        }

        if (c.statuses() != null && !c.statuses().isEmpty()) {
            where.append(" AND t.status IN (:statuses) ");
            params.put("statuses", c.statuses().stream().map(Enum::name).toList());
        }

        if (c.yearFrom() != null) {
            where.append(" AND t.release_year >= :yearFrom ");
            params.put("yearFrom", c.yearFrom());
        }
        if (c.yearTo() != null) {
            where.append(" AND t.release_year <= :yearTo ");
            params.put("yearTo", c.yearTo());
        }

        String orderBy;
        String sortKey = c.sort() == null ? (hasQuery ? "relevance" : "rating") : c.sort().toLowerCase();
        orderBy = switch (sortKey) {
            case "year" -> " ORDER BY t.release_year DESC, t.avg_rating DESC, t.id DESC ";
            case "added" -> " ORDER BY t.created_at DESC, t.id DESC ";
            case "hidden" -> " ORDER BY t.rating_count ASC, t.avg_rating DESC, t.id DESC ";
            case "relevance" -> hasQuery
                    ? """
                       ORDER BY (
                           ts_rank_cd(t.search_vector, plainto_tsquery('english', :q) || plainto_tsquery('simple', :q)) * 2.0
                           + similarity(t.name, :q)
                           + CASE WHEN LOWER(t.name) = LOWER(:q) THEN 3.0
                                  WHEN LOWER(t.name) LIKE LOWER(:prefixQ) THEN 1.5
                                  ELSE 0.0 END
                       ) DESC, t.avg_rating DESC, t.id DESC
                      """
                    : " ORDER BY t.avg_rating DESC, t.rating_count DESC, t.id DESC ";
            default -> " ORDER BY t.avg_rating DESC, t.rating_count DESC, t.id DESC ";
        };

        if (hasQuery && "relevance".equals(sortKey)) {
            params.put("prefixQ", trimmedQ + "%");
        }

        Query countQuery = entityManager.createNativeQuery("SELECT COUNT(*) FROM title t " + where);
        for (Map.Entry<String, Object> e : params.entrySet()) {
            if (!e.getKey().equals("prefixQ")) {
                countQuery.setParameter(e.getKey(), e.getValue());
            }
        }
        long total = ((Number) countQuery.getSingleResult()).longValue();
        if (total == 0) {
            return new SearchResult(List.of(), 0);
        }

        Query idQuery = entityManager.createNativeQuery("SELECT t.id FROM title t " + where + orderBy);
        for (Map.Entry<String, Object> e : params.entrySet()) {
            idQuery.setParameter(e.getKey(), e.getValue());
        }
        idQuery.setFirstResult(Math.max(0, c.page()) * Math.max(1, c.size()));
        idQuery.setMaxResults(Math.min(100, Math.max(1, c.size())));

        List<Long> ids = ((List<Number>) idQuery.getResultList()).stream()
                .map(Number::longValue)
                .toList();

        return new SearchResult(ids, total);
    }
}
