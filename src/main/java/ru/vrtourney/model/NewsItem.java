package ru.vrtourney.model;

import jakarta.persistence.*;

@Entity
@Table(name = "news")
public class NewsItem {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(columnDefinition = "text")
    private String title;
    @Column(columnDefinition = "text")
    private String category;
    @Column(columnDefinition = "text")
    private String source;
    @Column(columnDefinition = "text")
    private String body;

    @Column(name="tournament_id")
    private Long tournamentId;
    @Column(name="published_at", nullable=false)
    private java.time.Instant publishedAt = java.time.Instant.now();
    public Long getTournamentId() { return tournamentId; }
    public void setTournamentId(Long id) { this.tournamentId=id; }
    public java.time.Instant getPublishedAt() { return publishedAt; }

    public String getPublishedDateLabel() {
        return publishedAt == null ? "" : java.time.format.DateTimeFormatter
                .ofPattern("d MMM uuuu", java.util.Locale.forLanguageTag("ru-RU"))
                .withZone(java.time.ZoneOffset.UTC).format(publishedAt);
    }

    public NewsItem() {}

    public NewsItem(Long id, String title, String category, String source, String body) {
        this.id = id;
        this.title = title;
        this.category = category;
        this.source = source;
        this.body = body;
    }

    // геттеры и сеттеры
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }
    public String getSource() { return source; }
    public void setSource(String source) { this.source = source; }
    public String getBody() { return body; }
    public void setBody(String body) { this.body = body; }
}

