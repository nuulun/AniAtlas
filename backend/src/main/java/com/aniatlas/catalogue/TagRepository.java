package com.aniatlas.catalogue;

import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Collection;
import java.util.List;
import java.util.Optional;

public interface TagRepository extends JpaRepository<Tag, Integer> {
    Optional<Tag> findBySlugIgnoreCase(String slug);
    List<Tag> findBySlugIn(Collection<String> slugs);
    List<Tag> findAllByOrderByNameAsc();
    boolean existsBySlugIgnoreCase(String slug);
}
