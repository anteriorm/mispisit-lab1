package ru.vrtourney.model;

import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name = "news_notifications")
public class NewsNotification {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(optional = false)
    @JoinColumn(name = "news_id", nullable = false, unique = true)
    private NewsItem news;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt;

    @Column(nullable = false, length = 16)
    private String status;

    protected NewsNotification() {}

    public NewsNotification(NewsItem news) {
        this.news = news;
        this.createdAt = Instant.now();
        this.status = "NEW";
    }

    public NewsItem getNews() { return news; }
    public Instant getCreatedAt() { return createdAt; }
    public String getStatus() { return status; }
}

