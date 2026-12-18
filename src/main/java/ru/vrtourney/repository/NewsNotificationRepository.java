package ru.vrtourney.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import ru.vrtourney.model.NewsNotification;
import java.util.Optional;

public interface NewsNotificationRepository extends JpaRepository<NewsNotification, Long> {
    Optional<NewsNotification> findFirstByOrderByIdDesc();
}

