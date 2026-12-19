package ru.vrtourney.service;

import java.util.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.vrtourney.model.BracketMatch;
import ru.vrtourney.model.Tournament;
import ru.vrtourney.repository.BracketMatchRepository;
import ru.vrtourney.repository.TournamentRepository;

@Service
public class BracketService {
    private final TournamentRepository tournaments;
    private final BracketMatchRepository matches;

    public BracketService(TournamentRepository tournaments, BracketMatchRepository matches) {
        this.tournaments = tournaments;
        this.matches = matches;
    }

    public List<BracketMatch> list(Long tournamentId) {
        return matches.findByTournamentIdOrderByRoundNoAscMatchNoAsc(tournamentId);
    }

    @Transactional
    public void create(Long tournamentId, String participants) {
        checkTournament(tournamentId);
        if (!list(tournamentId).isEmpty()) throw new IllegalArgumentException("Сетка уже сформирована.");
        matches.saveAll(plan(tournamentId, participants));
    }

    public static List<BracketMatch> plan(Long tournamentId, String participants) {
        if (participants == null || participants.length() > 1500) throw new IllegalArgumentException("Некорректный список участников.");
        List<String> names = participants.lines().map(String::strip).filter(s -> !s.isEmpty()).toList();
        if (!Set.of(2, 4, 8, 16).contains(names.size()))
            throw new IllegalArgumentException("Введите 2, 4, 8 или 16 участников, по одному в строке.");
        Set<String> unique = new HashSet<>();
        for (String name : names)
            if (name.length() > 80 || !ContentRules.safe(name) || !unique.add(name.toLowerCase(Locale.ROOT)))
                throw new IllegalArgumentException("Имена должны быть уникальными, безопасными и не длиннее 80 символов.");
        List<BracketMatch> result = new ArrayList<>();
        for (int round = 1, count = names.size() / 2; count >= 1; round++, count /= 2)
            for (int i = 0; i < count; i++)
                result.add(new BracketMatch(tournamentId, round, i + 1,
                    round == 1 ? names.get(2*i) : null, round == 1 ? names.get(2*i+1) : null));
        return result;
    }

    @Transactional
    public void record(Long tournamentId, Long matchId, int side) {
        checkTournament(tournamentId);
        BracketMatch match = matches.findByIdAndTournamentId(matchId, tournamentId)
            .orElseThrow(() -> new IllegalArgumentException("Матч не найден."));
        String winner = match.chooseWinner(side);
        matches.findByTournamentIdAndRoundNoAndMatchNo(tournamentId, match.getRoundNo()+1, (match.getMatchNo()+1)/2)
            .ifPresent(next -> next.receiveWinner(match.getMatchNo()%2 == 1 ? 1 : 2, winner));
    }

    private void checkTournament(Long id) {
        Tournament tournament = tournaments.lockById(id)
            .orElseThrow(() -> new IllegalArgumentException("Турнир не найден."));
        if (!"1x1".equals(tournament.getFormat())) throw new IllegalArgumentException("Сетка доступна только для формата 1x1.");
    }
}
