package com.aniatlas.catalogue;

import jakarta.persistence.*;

@Entity
@Table(name = "author")
public class Author {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 160)
    private String name;

    @Column(name = "youtube_channel_id", unique = true, length = 64)
    private String youtubeChannelId;

    public Author() {}

    public Author(String name, String youtubeChannelId) {
        this.name = name;
        this.youtubeChannelId = youtubeChannelId;
    }

    public Long getId() { return id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getYoutubeChannelId() { return youtubeChannelId; }
    public void setYoutubeChannelId(String youtubeChannelId) { this.youtubeChannelId = youtubeChannelId; }
}
