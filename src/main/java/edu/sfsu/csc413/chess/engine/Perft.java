package edu.sfsu.csc413.chess.engine;

import edu.sfsu.csc413.chess.model.Move;
import java.util.List;

public final class Perft {

    private Perft() {}

    public static long count(Game game, int depth) {
        if (depth < 0) {
            throw new IllegalArgumentException("Depth cannot be negative");
        }

        if (depth == 0) {
            return 1;
        }
        long nodes = 0;

        // get legal moves from move generator
        List<Move> moves = game.legalMoves();

        for (Move move : moves) {
            // apply each move
            game.play(move);
            // recursively count positions
            nodes += count(game, depth - 1);
            // undo each move
            game.undoLastMove();
        }
        return nodes;
    }
}