package edu.sfsu.csc413.chess.view.ai;

import edu.sfsu.csc413.chess.engine.Game;
import edu.sfsu.csc413.chess.model.Color;
import edu.sfsu.csc413.chess.model.Piece;
import edu.sfsu.csc413.chess.model.PieceType;
import edu.sfsu.csc413.chess.model.Position;

/** Evaluates material balance in centipawns from White's perspective. */
public final class BoardEvaluator {

    public int evaluate(Game game) {
        int score = 0;
        for (int file = 0; file < Position.BOARD_SIZE; file++) {
            for (int rank = 0; rank < Position.BOARD_SIZE; rank++) {
                Piece piece = game.board().pieceAt(new Position(file, rank));
                if (piece == null) {
                    continue;
                }
                int value = valueOf(piece.type());
                score += piece.color() == Color.WHITE ? value : -value;
            }
        }
        return score;
    }

    private static int valueOf(PieceType type) {
        return switch (type) {
            case PAWN -> 100;
            case KNIGHT -> 320;
            case BISHOP -> 330;
            case ROOK -> 500;
            case QUEEN -> 900;
            case KING -> 0;
        };
    }
}
