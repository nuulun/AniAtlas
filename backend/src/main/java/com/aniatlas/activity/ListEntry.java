package com.aniatlas.activity;

import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name = "list_entry")
public class ListEntry {

    @EmbeddedId
    private ListEntryId id;

    @Enumerated(EnumType.STRING)
    @Column(name = "list_type", nullable = false, length = 20)
    private ListType listType;

    @Column(name = "last_episode", nullable = false)
    private int lastEpisode = 0;

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt = Instant.now();

    public ListEntry() {}

    public ListEntry(Long userId, Long titleId, ListType listType, int lastEpisode) {
        this.id = new ListEntryId(userId, titleId);
        this.listType = listType;
        this.lastEpisode = Math.max(0, lastEpisode);
        this.updatedAt = Instant.now();
    }

    public ListEntryId getId() { return id; }
    public ListType getListType() { return listType; }
    public void setListType(ListType listType) { this.listType = listType; }
    public int getLastEpisode() { return lastEpisode; }
    public void setLastEpisode(int lastEpisode) { this.lastEpisode = Math.max(0, lastEpisode); }
    public Instant getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(Instant updatedAt) { this.updatedAt = updatedAt; }
}
