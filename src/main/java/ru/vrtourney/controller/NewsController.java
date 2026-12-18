package ru.vrtourney.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import ru.vrtourney.model.NewsItem;
import ru.vrtourney.service.NewsService;
import ru.vrtourney.service.NewsPublicationService;

@Controller
@RequestMapping("/news")
public class NewsController {

    private final NewsService newsService;
    private final NewsPublicationService publications;

    public NewsController(NewsService newsService, NewsPublicationService publications) {
        this.newsService = newsService;
        this.publications = publications;
    }

    // ПРОСМОТР: список
    @GetMapping
    public String list(Model model) {
        model.addAttribute("news", newsService.findAll());
        return "news-list";
    }

    // ПРОСМОТР: карточка
    @GetMapping("/{id}")
    public String detail(@PathVariable Long id, Model model) {
        NewsItem item = newsService.findById(id);
        if (item == null) {
            return "redirect:/access-denied";
        }
        model.addAttribute("item", item);
        return "news-detail";
    }

    // ИЗМЕНЕНИЕ: форма
    @GetMapping("/new")
    public String form(Model model) {
        model.addAttribute("newsItem", new NewsItem());
        return "news-form";
    }

    // ИЗМЕНЕНИЕ: сохранение
    @PostMapping("/new")
    public String create(@ModelAttribute NewsItem newsItem, Model model) {
        if (newsItem.getTitle() == null || newsItem.getTitle().trim().isEmpty()) {
            model.addAttribute("error", "Заголовок не может быть пустым");
            return "news-form";
        }
        publications.publish(newsItem.getTitle(), newsItem.getCategory(),
                newsItem.getSource(), newsItem.getBody());
        return "redirect:/news";
    }

    // ОШИБКА: доступ к чужому/несуществующему материалу
    @GetMapping("/{id}/edit")
    public String editRestricted(@PathVariable Long id) {
        return "redirect:/access-denied";
    }
}
