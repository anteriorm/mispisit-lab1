package ru.vrtourney.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import ru.vrtourney.service.BracketService;
import ru.vrtourney.service.TournamentService;

@Controller
@RequestMapping("/tournaments/{id}/bracket")
public class BracketController {
    private final BracketService brackets;
    private final TournamentService tournaments;
    public BracketController(BracketService brackets, TournamentService tournaments) {
        this.brackets = brackets;
        this.tournaments = tournaments;
    }
    @GetMapping
    public String view(@PathVariable Long id, Model model) {
        var t = tournaments.findById(id);
        if (t.isEmpty() || !"1x1".equals(t.get().getFormat())) return "redirect:/tournaments/" + id;
        model.addAttribute("tournament", t.get());
        model.addAttribute("matches", brackets.list(id));
        return "tournaments/bracket";
    }
    @PostMapping("/create")
    public String create(@PathVariable Long id, @RequestParam String participants, RedirectAttributes flash) {
        try { brackets.create(id, participants); }
        catch (IllegalArgumentException ex) { flash.addFlashAttribute("error", ex.getMessage()); }
        return "redirect:/tournaments/" + id + "/bracket";
    }
    @PostMapping("/{matchId}/winner")
    public String winner(@PathVariable Long id, @PathVariable Long matchId, @RequestParam int side, RedirectAttributes flash) {
        try { brackets.record(id, matchId, side); }
        catch (IllegalArgumentException ex) { flash.addFlashAttribute("error", ex.getMessage()); }
        return "redirect:/tournaments/" + id + "/bracket";
    }
}
