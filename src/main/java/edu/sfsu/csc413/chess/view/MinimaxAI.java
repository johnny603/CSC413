package edu.sfsu.csc413.chess.view;

import edu.sfsu.csc413.chess.engine.Game;
import edu.sfsu.csc413.chess.engine.GameStatus;
import edu.sfsu.csc413.chess.model.Color;
import edu.sfsu.csc413.chess.model.Move;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Random;

/** Depth-limited minimax opponent with alpha-beta pruning. */
public final class MinimaxAI implements ComputerPlayer {

    private static final int CHECKMATE_SCORE = 100_000;

    private final int depth;
    private final BoardEvaluator evaluator;
    private final Random random;

    public MinimaxAI() {
        this(3);
    }

    public MinimaxAI(int depth) {
        this(depth, new BoardEvaluator(), new Random());
    }

    public MinimaxAI(int depth, BoardEvaluator evaluator, Random random) {
        if (depth < 1) {
            throw new IllegalArgumentException("Search depth must be at least one.");
        }
        this.depth = depth;
        this.evaluator = Objects.requireNonNull(evaluator);
        this.random = Objects.requireNonNull(random);
    }

    public int depth() {
        return depth;
    }

    @Override
    public Move chooseMove(Game game) {
        List<Move> moves = game.legalMoves();
        if (moves.isEmpty()) {
            throw new IllegalStateException("No legal move is available.");
        }

        Color maximizingColor = game.sideToMove();
        int bestScore = Integer.MIN_VALUE;
        List<Move> bestMoves = new ArrayList<>();
        int alpha = Integer.MIN_VALUE;
        int beta = Integer.MAX_VALUE;

        for (Move move : moves) {
            Game next = GameCopy.copy(game);
            next.play(move);
            int score = search(next, depth - 1, alpha, beta, maximizingColor, 1);
            if (score > bestScore) {
                bestScore = score;
                bestMoves.clear();
                bestMoves.add(move);
            } else if (score == bestScore) {
                bestMoves.add(move);
            }
            alpha = Math.max(alpha, bestScore);
        }
        return bestMoves.get(random.nextInt(bestMoves.size()));
    }

    private int search(
            Game game,
            int remainingDepth,
            int alpha,
            int beta,
            Color maximizingColor,
            int ply) {
        GameStatus status = game.status();
        if (status == GameStatus.CHECKMATE) {
            return game.sideToMove() == maximizingColor
                    ? -CHECKMATE_SCORE + ply
                    : CHECKMATE_SCORE - ply;
        }
        if (status == GameStatus.STALEMATE || remainingDepth == 0) {
            int whiteScore = evaluator.evaluate(game);
            return maximizingColor == Color.WHITE ? whiteScore : -whiteScore;
        }

        boolean maximizing = game.sideToMove() == maximizingColor;
        int bestScore = maximizing ? Integer.MIN_VALUE : Integer.MAX_VALUE;
        for (Move move : game.legalMoves()) {
            Game next = GameCopy.copy(game);
            next.play(move);
            int score = search(
                    next, remainingDepth - 1, alpha, beta, maximizingColor, ply + 1);
            if (maximizing) {
                bestScore = Math.max(bestScore, score);
                alpha = Math.max(alpha, bestScore);
            } else {
                bestScore = Math.min(bestScore, score);
                beta = Math.min(beta, bestScore);
            }
            if (alpha >= beta) {
                break;
            }
        }
        return bestScore;
    }
}
