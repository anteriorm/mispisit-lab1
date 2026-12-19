package ru.vrtourney.service;

import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import ru.vrtourney.model.NewsItem;
import ru.vrtourney.repository.NewsRepository;
import java.util.List;

@Service
public class NewsService {
    private final NewsRepository repository;

    public NewsService(NewsRepository repository) {
        this.repository = repository;
    }

    public List<NewsItem> findAll() {
        return repository.findAll(Sort.by(Sort.Direction.DESC,"publishedAt","id"));
    }

    public NewsItem findById(Long id) {
        return repository.findById(id).orElse(null);
    }

    public NewsItem add(String title, String category, String source, String body) {
        return repository.save(new NewsItem(null, title.trim(), category, source, body));
    }
}


