package ru.vrtourney.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.vrtourney.model.NewsNotification;
import ru.vrtourney.repository.NewsNotificationRepository;

@Service
public class NewsPublicationService {
    private final NewsService news;
    private final NewsNotificationRepository notifications;

    public NewsPublicationService(NewsService news, NewsNotificationRepository notifications) {
        this.news = news;
        this.notifications = notifications;
    }

    @Transactional
    public void publish(String title, String category, String source, String body) {
        var item = news.add(title, category, source, body);
        notifications.save(new NewsNotification(item));
    }

    @Transactional
    public void announce(Long tournamentId, String title, String body) {
        var item = news.add(title, "Турниры", "VR-Tourney", body);
        item.setTournamentId(tournamentId);
        notifications.save(new NewsNotification(item));
    }
}


