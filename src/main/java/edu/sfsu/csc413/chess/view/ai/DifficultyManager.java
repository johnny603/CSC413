package edu.sfsu.csc413.chess.view.ai;

import edu.sfsu.csc413.chess.engine.Game;
import java.util.Objects;

/**
 * Maps White-relative material balance to the opponent's 0–400 rating.
 *
 * <p>The existing evaluator values a pawn at 100 centipawns and all non-king
 * material at the start of a game at 4000 centipawns per side. The adaptive
 * rating is {@code clamp(200 - balance / 20, 1, 400)}: equal material yields
 * 200, each pawn of White advantage lowers the computer by five points, and
 * the full theoretical material swing spans the rating range. Adaptive mode
 * clamps at 1 because 0 is reserved for explicitly requested two-player mode.
 */
public final class DifficultyManager {

    private static final int BASE_RATING = 200;
    private static final int CENTIPAWNS_PER_RATING_POINT = 20;

    private final BoardEvaluator evaluator;

    public DifficultyManager() {
        this(new BoardEvaluator());
    }

    public DifficultyManager(BoardEvaluator evaluator) {
        this.evaluator = Objects.requireNonNull(evaluator);
    }

    public Difficulty getDifficulty(Game game) {
        int balance = getMaterialBalance(game);
        int rating = BASE_RATING - (int) Math.round(
                balance / (double) CENTIPAWNS_PER_RATING_POINT);
        rating = Math.max(1, Math.min(Difficulty.MAX_RATING, rating));
        return new Difficulty(rating);
    }

    public Difficulty getManualDifficulty(int rating) {
        return new Difficulty(rating);
    }

    public int getMaterialBalance(Game game) {
        return evaluator.evaluate(game);
    }
}
