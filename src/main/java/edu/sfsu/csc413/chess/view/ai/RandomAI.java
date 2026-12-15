package edu.sfsu.csc413.chess.view.ai;

import edu.sfsu.csc413.chess.engine.Game;
import edu.sfsu.csc413.chess.model.Move;
import java.util.List;
import java.util.Objects;
import java.util.Random;

/** Selects uniformly from the legal moves in the current position. */
public final class RandomAI implements ComputerPlayer {

    private final Random random;

    public RandomAI() {
        this(new Random());
    }

    public RandomAI(Random random) {
        this.random = Objects.requireNonNull(random);
    }

    @Override
    public Move chooseMove(Game game) {
        List<Move> moves = game.legalMoves();
        if (moves.isEmpty()) {
            throw new IllegalStateException("No legal move is available.");
        }
        return moves.get(random.nextInt(moves.size()));
    }
}
