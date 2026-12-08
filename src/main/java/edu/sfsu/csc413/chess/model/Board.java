package edu.sfsu.csc413.chess.model;
import java.util.ArrayList;
import java.util.List;

// A board HAS 64 tiles [8 * 8]
public class Board {
    private final Piece[][] squares =
            new Piece[Position.BOARD_SIZE][Position.BOARD_SIZE];

    // An empty board based on BoardTest
    public Board() {
    }

    /**
     * board HAS-A king position, which is dictated by the color
     * @param color
     * @return
     */
    public Position kingPosition(Color color) {
        // for each position
        for (Position position : positionsOf(color)) {
            Piece piece = pieceAt(position);
            // check via enum
            if (piece.type() == PieceType.KING) {
                return position;
            }
        }
        return null;
    }


    // What is here? null if nothing
    public Piece pieceAt(Position position) {
        return squares[position.file()][position.rank()];
    }

    // Convenience
    public boolean isEmpty(Position position) {
        return pieceAt(position) == null;
    }

    // Put this here (null clears)
    public void place(Position position, Piece piece) {
        squares[position.file()][position.rank()] = piece;
    }

    // Where are all of the specified color's pieces?
    public List<Position> positionsOf(Color color) {
        List<Position> positions = new ArrayList<>();

        for (int file = 0; file < Position.BOARD_SIZE; file++) {
            for (int rank = 0; rank < Position.BOARD_SIZE; rank++) {
                Piece piece = squares[file][rank];
                // avoid nested if statements
                if (piece != null && piece.color() == color) {
                    positions.add(new Position(file, rank));
                }
            }
        }

        return positions;
    }

    // Game modifies the Move list, not the Board
    // apply a moved piece
    // update this to add the promotion type
    public void apply(Move move) {
        Piece piece = move.moved();

        switch (move.type()) {
            case NORMAL -> {
                if (move.isPromotion()) {
                    piece = switch (move.promotesTo()) {
                        case QUEEN -> new Queen(piece.color());
                        case ROOK -> new Rook(piece.color());
                        case BISHOP -> new Bishop(piece.color());
                        case KNIGHT -> new Knight(piece.color());
                        default -> throw new IllegalArgumentException("Invalid promotion");
                    };
                }
                place(move.from(), null);
            }
            case CASTLING -> {
                Position rookFrom = castleRookPosition(move, true);
                Position rookTo = castleRookPosition(move, false);
                Piece rook = pieceAt(rookFrom);
                if (rook == null || rook.type() != PieceType.ROOK
                        || rook.color() != move.moved().color()) {
                    throw new IllegalArgumentException("Castling move requires its rook");
                }
                place(move.from(), null);
                place(rookFrom, null);
                place(rookTo, rook);
            }
            case EN_PASSANT -> {
                Position capturedPosition =
                        new Position(move.to().file(), move.from().rank());
                if (pieceAt(capturedPosition) != move.captured()) {
                    throw new IllegalArgumentException(
                            "En passant move requires the captured pawn");
                }
                place(move.from(), null);
                place(capturedPosition, null);
            }
        }
        place(move.to(), piece);
    }

    // restore a moved piece
    public void undo(Move move) {
        undo(move, move.type() == MoveType.EN_PASSANT
                ? new Position(move.to().file(), move.from().rank())
                : move.to());
    }

    public void undo(Move move, Position capturedPosition) {
        undo(move, capturedPosition, move.captured());
    }

    public void undo(Move move, Position capturedPosition, Piece capturedPiece) {
        place(move.to(), null);
        place(move.from(), move.moved());

        if (move.type() == MoveType.CASTLING) {
            Position rookFrom = castleRookPosition(move, false);
            Position rookTo = castleRookPosition(move, true);
            Piece rook = pieceAt(rookFrom);
            place(rookFrom, null);
            place(rookTo, rook);
        } else if (move.isCapture()) {
            place(capturedPosition, capturedPiece);
        }
    }

    private static Position castleRookPosition(Move move, boolean beforeMove) {
        int rank = move.from().rank();
        boolean kingside = move.to().file() > move.from().file();
        int file = beforeMove
                ? (kingside ? Position.BOARD_SIZE - 1 : 0)
                : (kingside ? move.to().file() - 1 : move.to().file() + 1);
        return new Position(file, rank);
    }

    // One-line dump, for debugging
    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        int emptyCount = 0;

        // FEN is rank, file
        for (int rank = Position.BOARD_SIZE - 1; rank >= 0; rank--) {
            for (int file = 0; file < Position.BOARD_SIZE; file++) {
                Piece piece = squares[file][rank];

                if (piece == null) {
                    emptyCount++;
                } else {
                    if (emptyCount > 0) {
                        sb.append(emptyCount);
                        emptyCount = 0;
                    }

                    sb.append(piece.symbol());
                }
            }

            // Handle empty squares at the end of the rank
            if (emptyCount > 0) {
                sb.append(emptyCount);
                emptyCount = 0;
            }

            // Separate ranks
            if (rank > 0) {
                sb.append("/");
            }
        }

        return sb.toString();
    }
}