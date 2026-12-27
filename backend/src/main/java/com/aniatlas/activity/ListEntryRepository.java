package com.aniatlas.activity;

import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface ListEntryRepository extends JpaRepository<ListEntry, ListEntryId> {
    List<ListEntry> findByIdUserIdOrderByUpdatedAtDesc(Long userId);
    Optional<ListEntry> findByIdUserIdAndIdTitleId(Long userId, Long titleId);
    List<ListEntry> findByIdTitleIdAndListType(Long titleId, ListType listType);
}
