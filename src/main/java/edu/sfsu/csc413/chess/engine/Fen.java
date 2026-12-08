package edu.sfsu.csc413.chess.engine;

import edu.sfsu.csc413.chess.factory.BoardFactory;
import edu.sfsu.csc413.chess.model.Board;
import edu.sfsu.csc413.chess.model.Color;
import edu.sfsu.csc413.chess.model.Position;

public class Fen {

    public static Game load(String fen) {
        if (fen == null || fen.isBlank()) {
            throw new IllegalArgumentException("FEN is empty");
        }
        String[] fields = fen.trim().split("\\s+");
        if (fields.length < 4) {
            throw new IllegalArgumentException(
                    "FEN requires piece placement, active color, castling rights, and en passant target");
        }
        Board board = BoardFactory.fromFen(fields[0]);

        Color sideToMove = switch (fields[1]) {
            case "w" -> Color.WHITE;
            case "b" -> Color.BLACK;
            default -> throw new IllegalArgumentException(
                    "Invalid FEN active color: " + fields[1]);
        };
        CastlingRights castlingRights = CastlingRights.fromFen(fields[2]);
        Position enPassantTarget = fields[3].equals("-")
                ? null
                : Position.parse(fields[3]);

        return new Game(board, sideToMove, castlingRights, enPassantTarget);
    }
}
