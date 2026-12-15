package edu.sfsu.csc413.chess.view;
import edu.sfsu.csc413.chess.engine.Game;
import edu.sfsu.csc413.chess.factory.BoardFactory;
import edu.sfsu.csc413.chess.model.Color;
import edu.sfsu.csc413.chess.model.Move;
import org.junit.jupiter.api.Test;

import java.util.Random;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
public class GreedyAITest {
    @Test
    void choosesAWinningCaptureForWhite() {
        Game game = new Game(BoardFactory.fromFen("4k3/8/8/8/3p4/2B5/8/4K3"), Color.WHITE);
        GreedyAI ai = new GreedyAI(new BoardEvaluator(), new Random(0));
        Move chosen = ai.chooseMove(game);
        assertEquals("c3d4", chosen.toString());
    }

    @Test
    void choosesAWinningCaptureForBlack() {
        Game game = new Game(BoardFactory.fromFen("4k3/8/2b5/3Q4/8/8/8/4K3"), Color.BLACK);
        GreedyAI ai = new GreedyAI(new BoardEvaluator(), new Random(0));
        Move chosen = ai.chooseMove(game);
        assertEquals("c6d5", chosen.toString());
    }

    @Test
    void alwaysReturnsALegalMove() {
        Game game = new Game();
        GreedyAI ai = new GreedyAI(new BoardEvaluator(), new Random(0));
        Move chosen = ai.chooseMove(game);
        assertTrue(game.legalMoves().contains(chosen));
    }
}
