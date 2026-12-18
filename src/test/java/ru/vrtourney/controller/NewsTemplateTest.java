package ru.vrtourney.controller;

import java.util.*;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.mock.web.MockServletContext;
import org.thymeleaf.context.WebContext;
import org.thymeleaf.spring6.SpringTemplateEngine;
import org.thymeleaf.templateresolver.FileTemplateResolver;
import org.thymeleaf.web.servlet.JakartaServletWebApplication;
import ru.vrtourney.model.NewsItem;
import static org.junit.jupiter.api.Assertions.*;

class NewsTemplateTest {
    private String render(Map<String,Object> vars) {
        var resolver = new FileTemplateResolver();
        resolver.setPrefix("src/main/resources/templates/");
        resolver.setSuffix(".html");
        resolver.setCharacterEncoding("UTF-8");
        var engine = new SpringTemplateEngine();
        engine.setTemplateResolver(resolver);
        var sc = new MockServletContext();
        var request = new MockHttpServletRequest(sc);
        request.setRequestURI("/news");
        var exchange = JakartaServletWebApplication.buildApplication(sc)
            .buildExchange(request, new MockHttpServletResponse());
        return engine.process("news-list", new WebContext(exchange, Locale.ROOT, vars));
    }

    private Map<String,Object> model(List<NewsItem> news, String category) {
        return Map.of("news", news, "q", "", "category", category,
            "categories", List.of("Турниры", "VR-спорт", "Новости", "Обзоры"));
    }

    @Test void emptyFeedRendersCategories() {
        var html = render(model(java.util.stream.Stream.<NewsItem>empty().toList(), ""));
        assertTrue(html.contains("Новостей пока нет"));
        assertTrue(html.contains("VR-спорт"));
    }

    @Test void populatedFeedRendersNewsAndTournamentLink() {
        var news = new NewsItem(1L, "Test tournament announcement", "Турниры", "Редакция", "Demo");
        news.setTournamentId(2L);
        var html = render(model(List.of(news), "Турниры"));
        assertTrue(html.contains("Test tournament announcement"));
        assertTrue(html.contains("/tournaments/2"));
        assertFalse(html.contains("Новостей пока нет"));
    }
}