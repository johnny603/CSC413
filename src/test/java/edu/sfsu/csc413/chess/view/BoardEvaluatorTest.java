package edu.sfsu.csc413.chess.view;
import edu.sfsu.csc413.chess.engine.Game;
import edu.sfsu.csc413.chess.factory.BoardFactory;
import edu.sfsu.csc413.chess.model.Color;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.assertEquals;

public class BoardEvaluatorTest {
    @Test
    void whitePawnIsWorth100() {
        Game game = new Game(BoardFactory.fromFen("4k3/8/8/8/4P3/8/8/4K3"),Color.WHITE);
        assertEquals(100, new BoardEvaluator().evaluate(game));
    }

    @Test
    void blackRookIsMinus500() {
        Game game = new Game(BoardFactory.fromFen("4k3/8/8/8/8/8/3r4/4K3"), Color.WHITE);
        assertEquals(-500, new BoardEvaluator().evaluate(game));
    }

    @Test
    void whiteQueenAgainstBlackRookIs400() {
        Game game = new Game(BoardFactory.fromFen("4k3/8/8/8/8/8/3r4/3QK3"), Color.WHITE);
        assertEquals(400, new BoardEvaluator().evaluate(game));
    }
}
