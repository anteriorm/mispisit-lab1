package ru.vrtourney.service;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class BracketServiceTest {
    @Test void fourPlayersAdvanceToFinal() {
        var matches = BracketService.plan(1L, "Alpha\nBeta\nGamma\nDelta");
        assertEquals(3, matches.size());
        var first = matches.get(0);
        var second = matches.get(1);
        var finalMatch = matches.get(2);
        assertFalse(finalMatch.isReady());
        finalMatch.receiveWinner(1, first.chooseWinner(2));
        finalMatch.receiveWinner(2, second.chooseWinner(1));
        assertTrue(finalMatch.isReady());
        assertEquals("Gamma", finalMatch.chooseWinner(2));
        assertThrows(IllegalArgumentException.class, () -> finalMatch.chooseWinner(1));
    }
    @Test void invalidPlayerListsReject() {
        assertThrows(IllegalArgumentException.class, () -> BracketService.plan(1L, "A\nB\nC"));
        assertThrows(IllegalArgumentException.class, () -> BracketService.plan(1L, "A\na"));
        assertThrows(IllegalArgumentException.class, () -> BracketService.plan(1L, "A\n<script>"));
    }
    @Test void sixteenPlayersMakeFifteenMatches() {
        assertEquals(15, BracketService.plan(1L, String.join("\n", java.util.stream.IntStream.range(1,17).mapToObj(i->"Player "+i).toList())).size());
    }
}
