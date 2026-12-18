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
    public String list(@RequestParam(defaultValue="") String q,@RequestParam(defaultValue="") String category,Model model) {
        model.addAttribute("q", q);
        model.addAttribute("category", category);
        var all = newsService.findAll();
        var categories = new java.util.LinkedHashSet<>(java.util.List.of("Турниры", "VR-спорт", "Киберспорт", "Новости", "Обзоры"));
        all.stream().map(NewsItem::getCategory)
            .filter(c -> c != null && !c.isBlank()).forEach(categories::add);
        model.addAttribute("categories", java.util.List.copyOf(categories));
        String query = q.toLowerCase(java.util.Locale.ROOT).strip();
        model.addAttribute("news", all.stream()
            .filter(n -> category.isBlank() || category.equalsIgnoreCase(n.getCategory()))
            .filter(n -> query.isBlank() || (n.getTitle() + " " + n.getBody()).toLowerCase(java.util.Locale.ROOT).contains(query))
            .toList());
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
        if (newsItem.getTitle() == null || newsItem.getTitle().trim().isEmpty() || newsItem.getTitle().length()>160 || (newsItem.getBody()!=null && newsItem.getBody().length()>2000) || !ru.vrtourney.service.ContentRules.safe(newsItem.getTitle()+" "+newsItem.getBody()+" "+newsItem.getSource()+" "+newsItem.getCategory())) {
            model.addAttribute("error", "Укажите непустой безопасный заголовок (до 160 символов) и текст до 2000 символов.");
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




