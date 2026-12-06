package edu.sfsu.csc413.chess.engine;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.junit.jupiter.api.Assertions.assertEquals;

class PerftTest {

    @ParameterizedTest
    @CsvSource({
            // Starting position
            "'START_FEN', 1, 20",
            "'START_FEN', 2, 400",
            "'START_FEN', 3, 8902",
            "'START_FEN', 4, 197281",

            // Kiwipete
            "'KIWIPETE_FEN', 1, 48",
            "'KIWIPETE_FEN', 2, 2039",
            "'KIWIPETE_FEN', 3, 97862",

            // Position 3
            "'POSITION_3_FEN', 1, 14",
            "'POSITION_3_FEN', 2, 191",
            "'POSITION_3_FEN', 3, 2812",
            "'POSITION_3_FEN', 4, 43238"
    })
    void testPerft(String fen, int depth, long expected) {
        // Arrange
        Game game = Fen.load(fen);

        // Act
        long actual = Perft.count(game, depth);

        // Assert
        assertEquals(expected, actual,
                "Perft mismatch at depth " + depth);
    }
}