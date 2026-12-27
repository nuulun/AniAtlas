package com.aniatlas.catalogue;

import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Collection;
import java.util.List;
import java.util.Optional;

public interface GenreRepository extends JpaRepository<Genre, Integer> {
    Optional<Genre> findBySlugIgnoreCase(String slug);
    List<Genre> findBySlugIn(Collection<String> slugs);
    List<Genre> findAllByOrderByNameAsc();
    boolean existsBySlugIgnoreCase(String slug);
}
