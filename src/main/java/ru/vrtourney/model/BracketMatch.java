package ru.vrtourney.model;

import jakarta.persistence.*;

@Entity
@Table(name = "bracket_matches")
public class BracketMatch {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(name = "tournament_id", nullable = false)
    private Long tournamentId;
    @Column(name = "round_no", nullable = false)
    private int roundNo;
    @Column(name = "match_no", nullable = false)
    private int matchNo;
    @Column(name = "participant_one", length = 80)
    private String participantOne;
    @Column(name = "participant_two", length = 80)
    private String participantTwo;
    @Column(length = 80)
    private String winner;

    protected BracketMatch() {}
    public BracketMatch(Long tournamentId, int roundNo, int matchNo, String one, String two) {
        this.tournamentId = tournamentId;
        this.roundNo = roundNo;
        this.matchNo = matchNo;
        this.participantOne = one;
        this.participantTwo = two;
    }

    public Long getId() { return id; }
    public Long getTournamentId() { return tournamentId; }
    public int getRoundNo() { return roundNo; }
    public int getMatchNo() { return matchNo; }
    public String getParticipantOne() { return participantOne; }
    public String getParticipantTwo() { return participantTwo; }
    public String getWinner() { return winner; }
    public boolean isReady() { return participantOne != null && participantTwo != null && winner == null; }

    public String chooseWinner(int side) {
        if (!isReady() || (side != 1 && side != 2)) {
            throw new IllegalArgumentException("Матч ещё не готов, уже завершён или выбран неверный участник.");
        }
        winner = side == 1 ? participantOne : participantTwo;
        return winner;
    }
    public void receiveWinner(int side, String name) {
        if (side == 1 && participantOne == null) participantOne = name;
        else if (side == 2 && participantTwo == null) participantTwo = name;
        else throw new IllegalArgumentException("Участник следующего матча уже определён.");
    }
}
