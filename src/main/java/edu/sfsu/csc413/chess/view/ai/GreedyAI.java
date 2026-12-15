package edu.sfsu.csc413.chess.view.ai;

import edu.sfsu.csc413.chess.engine.Game;
import edu.sfsu.csc413.chess.model.Color;
import edu.sfsu.csc413.chess.model.Move;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Random;

/** Prefers the legal move with the best immediate material result. */
public final class GreedyAI implements ComputerPlayer {

    private final BoardEvaluator evaluator;
    private final Random random;

    public GreedyAI() {
        this(new BoardEvaluator(), new Random());
    }

    public GreedyAI(BoardEvaluator evaluator, Random random) {
        this.evaluator = Objects.requireNonNull(evaluator);
        this.random = Objects.requireNonNull(random);
    }

    @Override
    public Move chooseMove(Game game) {
        List<Move> moves = game.legalMoves();
        if (moves.isEmpty()) {
            throw new IllegalStateException("No legal move is available.");
        }

        int sign = game.sideToMove() == Color.WHITE ? 1 : -1;
        int bestScore = Integer.MIN_VALUE;
        List<Move> bestMoves = new ArrayList<>();
        for (Move move : moves) {
            Game next = GameCopy.copy(game);
            next.play(move);
            int score = sign * evaluator.evaluate(next);
            if (score > bestScore) {
                bestScore = score;
                bestMoves.clear();
                bestMoves.add(move);
            } else if (score == bestScore) {
                bestMoves.add(move);
            }
        }
        return bestMoves.get(random.nextInt(bestMoves.size()));
    }
}
