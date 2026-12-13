package edu.sfsu.csc413.chess.view;

import edu.sfsu.csc413.chess.engine.Game;
import java.util.Objects;

/** Adjusts the computer's strength to the human player's material performance. */
public final class DifficultyManager {

    private static final int ADVANTAGE_THRESHOLD = 300;

    private final BoardEvaluator evaluator;

    public DifficultyManager() {
        this(new BoardEvaluator());
    }

    public DifficultyManager(BoardEvaluator evaluator) {
        this.evaluator = Objects.requireNonNull(evaluator);
    }

    public Difficulty getDifficulty(Game game) {
        int humanAdvantage = evaluator.evaluate(game);
        if (humanAdvantage >= ADVANTAGE_THRESHOLD) {
            return Difficulty.HARD;
        }
        if (humanAdvantage <= -ADVANTAGE_THRESHOLD) {
            return Difficulty.EASY;
        }
        return Difficulty.MEDIUM;
    }

    public int materialEvaluation(Game game) {
        return evaluator.evaluate(game);
    }
}
