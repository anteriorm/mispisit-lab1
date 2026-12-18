package ru.vrtourney.controller;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import ru.vrtourney.repository.*;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;
@Controller
public class NotificationController {
  private final TournamentNotificationRepository tournaments;
  private final NewsNotificationRepository news;
  public NotificationController(TournamentNotificationRepository tournaments, NewsNotificationRepository news) {this.tournaments=tournaments;this.news=news;}
  @GetMapping("/notifications") public String list(Model model) {
    var fmt=DateTimeFormatter.ofPattern("dd.MM.uuuu HH:mm 'UTC'").withZone(ZoneOffset.UTC);
    tournaments.findFirstByOrderByCreatedAtDescIdDesc().ifPresent(n->{model.addAttribute("tournamentNotification",n);model.addAttribute("tournamentTime",fmt.format(n.getCreatedAt()));});
    news.findFirstByOrderByIdDesc().ifPresent(n->{model.addAttribute("newsNotification",n);model.addAttribute("newsTime",fmt.format(n.getCreatedAt()));});
    return "notifications";
  }
}
