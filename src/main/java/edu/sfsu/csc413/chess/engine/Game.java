package edu.sfsu.csc413.chess.engine;

import edu.sfsu.csc413.chess.factory.BoardFactory;
import edu.sfsu.csc413.chess.model.Board;
import edu.sfsu.csc413.chess.model.Color;
import edu.sfsu.csc413.chess.model.Move;
import edu.sfsu.csc413.chess.model.MoveType;
import edu.sfsu.csc413.chess.model.Piece;
import edu.sfsu.csc413.chess.model.PieceType;
import edu.sfsu.csc413.chess.model.Position;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;
import java.util.Optional;

/**
 * One game of chess: the board, whose turn it is, and the moves played so far.
 *
 * <p>Everything outside the engine — the console view, the controller,
 * eventually an AI — talks to this class and to nothing behind it. The view
 * never applies a move to a {@link Board} directly. That single rule is what
 * will let us swap the console for a graphical UI later without changing a
 * line of the rules.
 *
 * <p>{@code Game} owns the board, move history, side to move, castling rights,
 * en passant target, and the snapshots needed to undo moves.
 */
public class Game {

    // has-a board
    private final Board board;

    // has-a move history
    private final List<Move> history = new ArrayList<>();
    private final Deque<UndoState> undoHistory = new ArrayDeque<>();

    // has-a side to move
    private Color sideToMove;
    private CastlingRights castlingRights;
    private Position enPassantTarget;

    private record UndoState(
            Move move,
            Piece capturedPiece,
            Position capturedPosition,
            CastlingRights previousCastlingRights,
            Position previousEnPassantTarget,
            Color previousSideToMove) {
    }

    /**
     * Starts a game from the standard opening position.
     */
    public Game() {
        this(BoardFactory.standard(), Color.WHITE, CastlingRights.all(), null);
    }

    /**
     * Asks the gamestatus for the status, which is an enum
     * @return
     */
    // Calls the MoveGenerator to retrieve status
    public GameStatus status() {
        return MoveGenerator.status(this);
    }

    /**
     * Checks for checkmate or stalemate in GameStatus
     * @return
     */
    public boolean isGameOver() {
        return status().isGameOver();
    }


    /**
     * Starts a game from a given position — used by tests and FEN loading.
     */
    public Game(Board board, Color sideToMove) {
        this(board, sideToMove, CastlingRights.none(), null);
    }

    /**
     * Starts a game with explicit history-dependent position state.
     */
    public Game(
            Board board,
            Color sideToMove,
            CastlingRights castlingRights,
            Position enPassantTarget) {
        this.board = board;
        this.sideToMove = sideToMove;
        this.castlingRights = castlingRights;
        this.enPassantTarget = enPassantTarget;
    }

    public Board board() {
        return board;
    }

    public Color sideToMove() {
        return sideToMove;
    }

    public CastlingRights castlingRights() {
        return castlingRights;
    }

    public Optional<Position> enPassantTarget() {
        return Optional.ofNullable(enPassantTarget);
    }

    /**
     * The moves played so far, oldest first.
     *
     * <p>Returns a copy. The list {@code Game} keeps is private, and handing it
     * out would let any caller rewrite the game's past.
     */
    public List<Move> history() {
        return List.copyOf(history);
    }

    /**
     * Every move the side to move may play right now, including history-based
     * special moves and the king-safety rule.
     */
    public List<Move> legalMoves() {
        return MoveGenerator.legalMoves(this);
    }

    /**
     * Finds the legal move matching notation such as {@code "e2e4"} or
     * {@code "e7e8q"}, if there is one.
     *
     * <p>Returning an {@link Optional} rather than null or an exception says
     * plainly that "no such move" is an ordinary outcome here — the player
     * simply typed something they cannot play — and it makes the caller deal
     * with that case.
     */
    public Optional<Move> findLegalMove(String notation) {
        // check the shape of the string
        if (notation.length() != 4 && notation.length() != 5) {
            return Optional.empty();
        }
        // compare move with its toString using .equals()
        for (Move move : legalMoves()) {
            if (move.toString().equals(notation)) {
                return Optional.of(move);
            }
        }
        return Optional.empty();
    }

    /**
     * Plays a move and passes the turn.
     *
     * @throws IllegalArgumentException if the move is not currently legal —
     *         a programming error, since callers should choose from
     *         {@link #legalMoves()}
     */
    public void play(Move move) {
        if (!legalMoves().contains(move)) {
            throw new IllegalArgumentException("Illegal move: " + move);
        }

        Position capturedPosition = move.isCapture()
                ? (move.type() == MoveType.EN_PASSANT
                        ? new Position(move.to().file(), move.from().rank())
                        : move.to())
                : null;
        Piece capturedPiece = capturedPosition == null ? null : board.pieceAt(capturedPosition);
        undoHistory.push(new UndoState(
                move,
                capturedPiece,
                capturedPosition,
                castlingRights,
                enPassantTarget,
                sideToMove));

        board.apply(move);
        history.add(move);
        updateCastlingRights(move, capturedPiece, capturedPosition);
        enPassantTarget = move.moved().type() == PieceType.PAWN
                && Math.abs(move.to().rank() - move.from().rank()) == 2
                ? new Position(move.from().file(),
                        (move.from().rank() + move.to().rank()) / 2)
                : null;
        sideToMove = sideToMove.opposite();
    }

    /**
     * Takes back the most recent move, returning it if there was one.
     *
     * <p>The undo snapshot restores both the board effects and the historical
     * state that determines future legal moves.
     */
    public Optional<Move> undoLastMove() {
        if (history.isEmpty()) {
            return Optional.empty();
        }

        UndoState undoState = undoHistory.pop();
        Move move = undoState.move();
        history.remove(history.size() - 1);

        board.undo(
                move,
                undoState.capturedPosition() == null
                        ? move.to()
                        : undoState.capturedPosition(),
                undoState.capturedPiece());
        castlingRights = undoState.previousCastlingRights();
        enPassantTarget = undoState.previousEnPassantTarget();
        sideToMove = undoState.previousSideToMove();

        return Optional.of(move);
    }

    private void updateCastlingRights(
            Move move,
            Piece capturedPiece,
            Position capturedPosition) {
        if (move.moved().type() == PieceType.KING) {
            castlingRights = castlingRights.revokeAll(move.moved().color());
        } else if (move.moved().type() == PieceType.ROOK) {
            castlingRights = revokeRookRight(
                    castlingRights, move.moved().color(), move.from());
        }
        if (capturedPiece != null && capturedPiece.type() == PieceType.ROOK) {
            castlingRights = revokeRookRight(
                    castlingRights, capturedPiece.color(), capturedPosition);
        }
    }

    private static CastlingRights revokeRookRight(
            CastlingRights rights,
            Color color,
            Position position) {
        int homeRank = color == Color.WHITE ? 0 : Position.BOARD_SIZE - 1;
        if (position.rank() != homeRank) {
            return rights;
        }
        if (position.file() == 0) {
            return rights.revoke(color, CastleSide.QUEENSIDE);
        }
        if (position.file() == Position.BOARD_SIZE - 1) {
            return rights.revoke(color, CastleSide.KINGSIDE);
        }
        return rights;
    }
}
