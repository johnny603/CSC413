package edu.sfsu.csc413.chess.view.ai;

import edu.sfsu.csc413.chess.engine.Game;
import edu.sfsu.csc413.chess.model.Board;
import edu.sfsu.csc413.chess.model.Position;

/** Creates an independent position for search without changing the live game. */
final class GameCopy {

    private GameCopy() {
    }

    static Game copy(Game source) {
        Board board = new Board();
        for (int file = 0; file < Position.BOARD_SIZE; file++) {
            for (int rank = 0; rank < Position.BOARD_SIZE; rank++) {
                Position square = new Position(file, rank);
                board.place(square, source.board().pieceAt(square));
            }
        }
        return new Game(
                board,
                source.sideToMove(),
                source.castlingRights(),
                source.enPassantTarget().orElse(null));
    }
}
