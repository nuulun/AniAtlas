package com.aniatlas.catalogue;

import jakarta.persistence.*;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "season")
public class Season {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "title_id", nullable = false)
    private Title title;

    @Column(nullable = false)
    private int number;

    @Column(nullable = false, length = 160)
    private String name;

    @Column(name = "source_playlist_id", length = 128)
    private String sourcePlaylistId;

    @OneToMany(mappedBy = "season", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("number ASC")
    private List<Episode> episodes = new ArrayList<>();

    public Long getId() { return id; }
    public Title getTitle() { return title; }
    public void setTitle(Title title) { this.title = title; }
    public int getNumber() { return number; }
    public void setNumber(int number) { this.number = number; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getSourcePlaylistId() { return sourcePlaylistId; }
    public void setSourcePlaylistId(String sourcePlaylistId) { this.sourcePlaylistId = sourcePlaylistId; }
    public List<Episode> getEpisodes() { return episodes; }
    public void addEpisode(Episode episode) {
        episode.setSeason(this);
        this.episodes.add(episode);
    }
}
