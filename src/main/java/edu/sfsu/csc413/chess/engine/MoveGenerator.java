package edu.sfsu.csc413.chess.engine;

import edu.sfsu.csc413.chess.model.Board;
import edu.sfsu.csc413.chess.model.Color;
import edu.sfsu.csc413.chess.model.Move;
import edu.sfsu.csc413.chess.model.MoveType;
import edu.sfsu.csc413.chess.model.Position;
import edu.sfsu.csc413.chess.model.Piece;
import edu.sfsu.csc413.chess.model.PieceType;

import java.util.List;
import java.util.ArrayList;

/**
 * Generates the moves a side may play in a given position.
 *
 * <p>This class exists because of a question no single piece can answer. A
 * piece knows how it moves; it does not know the rule that applies to every
 * piece at once: <strong>you may not leave your own king attacked.</strong>
 * That rule needs the whole board, and it arrives in M5. This week the class
 * is where the generation loop lives, moved out of {@code Game}, so that when
 * the rule arrives it has a home.
 *
 * <p>Notice what this class is not. It holds no state: no board, no side to
 * move, no history. Everything it needs arrives as a parameter, so its methods
 * are {@code static} and it cannot be instantiated. Ask it the same question
 * about the same board twice and you get the same answer.
 *
 * <p>Nothing outside the {@code engine} package needs this class. The view and
 * {@code Main} talk to {@link Game}, which decides what "legal" means. That is
 * why one of the two methods below has no access modifier.
 */
public final class MoveGenerator {

    private MoveGenerator() {
    }

    /**
     * Checks if the king is being attacked by another color
     * @param board
     * @param color
     * @return
     */
    public static boolean isInCheck(Board board, Color color) {
        // get the king's position from board
        Position king = board.kingPosition(color);
        if (king == null) {
            return false;
        }
        // reuse isAttacked but for a king
        return isAttacked(board, king, color.opposite());
    }

    /**
     * Asks each piece if if an attacker attacks a target
     * @param board
     * @param target
     * @param attacker
     * @return
     */
    public static boolean isAttacked(Board board, Position target, Color attacker) {
        // for each position
        for (Position from : board.positionsOf(attacker)) {
            Piece piece = board.pieceAt(from);
            // ask if piece can attack
            if (piece.attacks(board, from, target)) {
                return true;
            }
        }
        return false;
    }

    /**
     * Legal moves for callers that only have a board and color. This
     * compatibility overload cannot generate history-dependent moves; use
     * {@link #legalMoves(Game)} when castling rights or en passant state matter.
     */
    public static List<Move> legalMoves(Board board, Color color) {
        return filterLegalMoves(board, color, pseudoLegalMoves(board, color));
    }

    /**
     * Every move the current side may legally play, including history-based
     * moves that require the complete game state.
     */
    public static List<Move> legalMoves(Game game) {
        return filterLegalMoves(
                game.board(), game.sideToMove(), pseudoLegalMoves(game));
    }

    private static List<Move> filterLegalMoves(
            Board board,
            Color color,
            List<Move> candidates) {
        List<Move> legalMoves = new ArrayList<>();
        for (Move move : candidates) {
            if (move.type() == MoveType.CASTLING
                    && !castleTransitIsSafe(board, move, color)) {
                continue;
            }
            board.apply(move);
            boolean kingInCheck = isInCheck(board, color);
            board.undo(move);
            if (!kingInCheck) {
                legalMoves.add(move);
            }
        }
        return legalMoves;
    }

    private static boolean castleTransitIsSafe(Board board, Move move, Color color) {
        if (isAttacked(board, move.from(), color.opposite())) {
            return false;
        }
        Piece king = board.pieceAt(move.from());
        int direction = Integer.signum(move.to().file() - move.from().file());
        Position transit = new Position(
                move.from().file() + direction, move.from().rank());

        board.place(move.from(), null);
        board.place(transit, king);
        try {
            return !isAttacked(board, transit, color.opposite());
        } finally {
            board.place(transit, null);
            board.place(move.from(), king);
        }
    }

    /**
     * Asks the game status in the engine, are we in check, what legal moves can we do?
     * @param board
     * @param sideToMove
     * @return
     */
    public static GameStatus status(Board board, Color sideToMove) {
        boolean inCheck = isInCheck(board, sideToMove);
        boolean hasLegalMoves = !legalMoves(board, sideToMove).isEmpty();
        if (!inCheck && hasLegalMoves) {
            return GameStatus.IN_PROGRESS;
        }
        if (inCheck && hasLegalMoves) {
            return GameStatus.CHECK;
        }
        if (inCheck) {
            return GameStatus.CHECKMATE;
        }
        return GameStatus.STALEMATE;
    }

    public static GameStatus status(Game game) {
        boolean inCheck = isInCheck(game.board(), game.sideToMove());
        boolean hasLegalMoves = !legalMoves(game).isEmpty();
        if (!inCheck && hasLegalMoves) {
            return GameStatus.IN_PROGRESS;
        }
        if (inCheck && hasLegalMoves) {
            return GameStatus.CHECK;
        }
        if (inCheck) {
            return GameStatus.CHECKMATE;
        }
        return GameStatus.STALEMATE;
    }

    /**
     * Every geometrically possible ordinary move for {@code color}, king
     * safety aside.
     *
     * <p>This is the loop from session 6 §3 and M3's {@code Game.legalMoves()},
     * moved here unchanged. Note how little it knows: it never asks what kind
     * of piece it is looking at. It asks each piece for its own moves.
     *
     * <p>Package-private on purpose. Only {@code Game} and this class's tests,
     * both in {@code engine}, may call it. A view that wants the moves asks
     * {@code Game}.
     */
    // Cut and paste loop from Game.legalMoves
    static List<Move> pseudoLegalMoves(Board board, Color color) {
        List<Move> moves = new ArrayList<>();
        for (Position from : board.positionsOf(color)) {
            moves.addAll(board.pieceAt(from).pseudoLegalMoves(board, from));
        }
        return moves;
    }

    public static List<Move> pseudoLegalMoves(Game game) {
        Board board = game.board();
        Color color = game.sideToMove();
        List<Move> moves = pseudoLegalMoves(board, color);

        for (Position from : board.positionsOf(color)) {
            Piece king = board.pieceAt(from);
            if (king.type() == PieceType.KING) {
                addCastlingMoves(game, from, king, moves);
            } else if (king.type() == PieceType.PAWN) {
                addEnPassantMove(game, from, king, moves);
            }
        }
        return moves;
    }

    private static void addCastlingMoves(
            Game game,
            Position from,
            Piece king,
            List<Move> moves) {
        int homeRank = king.color() == Color.WHITE ? 0 : Position.BOARD_SIZE - 1;
        if (from.file() != 4 || from.rank() != homeRank) {
            return;
        }
        Board board = game.board();
        for (CastleSide side : CastleSide.values()) {
            if (!game.castlingRights().canCastle(king.color(), side)) {
                continue;
            }
            boolean kingside = side == CastleSide.KINGSIDE;
            int rookFile = kingside ? 7 : 0;
            Position rookPosition = new Position(rookFile, homeRank);
            Piece rook = board.pieceAt(rookPosition);
            if (rook == null || rook.type() != PieceType.ROOK
                    || rook.color() != king.color()) {
                continue;
            }

            int[] emptyFiles = kingside ? new int[] { 5, 6 } : new int[] { 1, 2, 3 };
            boolean clear = true;
            for (int file : emptyFiles) {
                if (!board.isEmpty(new Position(file, homeRank))) {
                    clear = false;
                    break;
                }
            }
            if (clear) {
                moves.add(Move.castling(
                        from, new Position(kingside ? 6 : 2, homeRank), king));
            }
        }
    }

    private static void addEnPassantMove(
            Game game,
            Position from,
            Piece pawn,
            List<Move> moves) {
        Position target = game.enPassantTarget().orElse(null);
        if (target == null
                || target.rank() != from.rank() + pawn.color().pawnDirection()
                || Math.abs(target.file() - from.file()) != 1
                || !game.board().isEmpty(target)) {
            return;
        }

        Position capturedPosition = new Position(target.file(), from.rank());
        Piece capturedPawn = game.board().pieceAt(capturedPosition);
        if (capturedPawn != null && capturedPawn.type() == PieceType.PAWN
                && capturedPawn.color() != pawn.color()) {
            moves.add(Move.enPassant(from, target, pawn, capturedPawn));
        }
    }
}
