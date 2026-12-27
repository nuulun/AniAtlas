package com.aniatlas.activity;

import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name = "rating")
public class Rating {

    @EmbeddedId
    private RatingId id;

    @Column(nullable = false)
    private short score;

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt = Instant.now();

    public Rating() {}

    public Rating(Long userId, Long titleId, short score) {
        this.id = new RatingId(userId, titleId);
        this.score = score;
        this.updatedAt = Instant.now();
    }

    public RatingId getId() { return id; }
    public short getScore() { return score; }
    public void setScore(short score) { this.score = score; }
    public Instant getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(Instant updatedAt) { this.updatedAt = updatedAt; }
}
