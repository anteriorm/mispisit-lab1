package ru.vrtourney.repository;
import org.springframework.data.jpa.repository.JpaRepository;
import ru.vrtourney.model.NewsItem;

public interface NewsRepository extends JpaRepository<NewsItem, Long> {}

