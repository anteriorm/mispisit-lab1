package ru.vrtourney.repository;

import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import ru.vrtourney.model.BracketMatch;

public interface BracketMatchRepository extends JpaRepository<BracketMatch, Long> {
    List<BracketMatch> findByTournamentIdOrderByRoundNoAscMatchNoAsc(Long tournamentId);
    Optional<BracketMatch> findByIdAndTournamentId(Long id, Long tournamentId);
    Optional<BracketMatch> findByTournamentIdAndRoundNoAndMatchNo(Long tournamentId, int roundNo, int matchNo);
}
