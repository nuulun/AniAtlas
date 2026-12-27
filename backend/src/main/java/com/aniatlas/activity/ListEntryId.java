package com.aniatlas.activity;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import java.io.Serializable;
import java.util.Objects;

@Embeddable
public class ListEntryId implements Serializable {

    @Column(name = "user_id")
    private Long userId;

    @Column(name = "title_id")
    private Long titleId;

    public ListEntryId() {}

    public ListEntryId(Long userId, Long titleId) {
        this.userId = userId;
        this.titleId = titleId;
    }

    public Long getUserId() { return userId; }
    public Long getTitleId() { return titleId; }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof ListEntryId that)) return false;
        return Objects.equals(userId, that.userId) && Objects.equals(titleId, that.titleId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(userId, titleId);
    }
}
