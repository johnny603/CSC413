package edu.sfsu.csc413.chess.engine;

import edu.sfsu.csc413.chess.factory.BoardFactory;
import edu.sfsu.csc413.chess.model.Color;
import edu.sfsu.csc413.chess.model.Move;
import edu.sfsu.csc413.chess.model.MoveType;
import edu.sfsu.csc413.chess.model.PieceType;
import edu.sfsu.csc413.chess.model.Position;
import org.junit.jupiter.api.Test;

import java.util.Set;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class SpecialMoveTest {

    private static Set<String> notations(Game game) {
        return game.legalMoves().stream()
                .map(Move::toString)
                .collect(Collectors.toSet());
    }

    private static void play(Game game, String notation) {
        game.play(game.findLegalMove(notation).orElseThrow(
                () -> new AssertionError("Expected " + notation + " to be legal")));
    }

    @Test
    void generatesCastlingForBothColorsAndSides() {
        String placement = "r3k2r/8/8/8/8/8/8/R3K2R";
        assertTrue(notations(Fen.load(placement + " w KQkq - 0 1"))
                .containsAll(Set.of("e1g1", "e1c1")));
        assertTrue(notations(Fen.load(placement + " b KQkq - 0 1"))
                .containsAll(Set.of("e8g8", "e8c8")));
    }

    @Test
    void castlingRequiresRightsAndClearInterveningSquares() {
        Game noRights = Fen.load("r3k2r/8/8/8/8/8/8/R3K2R w - - 0 1");
        assertFalse(notations(noRights).contains("e1g1"));
        assertFalse(notations(noRights).contains("e1c1"));

        Game blocked = Fen.load("4k3/8/8/8/8/8/8/4KB1R w K - 0 1");
        assertFalse(notations(blocked).contains("e1g1"));
    }

    @Test
    void castlingCannotPassThroughOrLandOnAnAttackedSquare() {
        Game throughCheck = Fen.load("4kr2/8/8/8/8/8/8/4K2R w K - 0 1");
        assertFalse(notations(throughCheck).contains("e1g1"));

        Game intoCheck = Fen.load("4k1r1/8/8/8/8/8/8/4K2R w K - 0 1");
        assertFalse(notations(intoCheck).contains("e1g1"));

        Game outOfCheck = Fen.load("k3r3/8/8/8/8/8/8/4K2R w K - 0 1");
        assertFalse(notations(outOfCheck).contains("e1g1"));
    }

    @Test
    void kingAndRookMovesRevokeTheirRights() {
        Game kingMoves = Fen.load("r3k2r/8/8/8/8/8/8/R3K2R w KQkq - 0 1");
        play(kingMoves, "e1d1");
        assertFalse(kingMoves.castlingRights().whiteKingside());
        assertFalse(kingMoves.castlingRights().whiteQueenside());
        play(kingMoves, "e8d8");
        play(kingMoves, "d1e1");
        assertFalse(notations(kingMoves).contains("e1g1"));
        assertFalse(notations(kingMoves).contains("e1c1"));

        Game rookMoves = Fen.load("r3k2r/8/8/8/8/8/8/R3K2R w KQkq - 0 1");
        play(rookMoves, "h1h2");
        assertFalse(rookMoves.castlingRights().whiteKingside());
        assertTrue(rookMoves.castlingRights().whiteQueenside());
        play(rookMoves, "e8e7");
        play(rookMoves, "h2h1");
        assertFalse(notations(rookMoves).contains("e1g1"));

        Game blackKingMoves = Fen.load("r3k2r/8/8/8/8/8/8/R3K2R b KQkq - 0 1");
        play(blackKingMoves, "e8d8");
        assertFalse(blackKingMoves.castlingRights().blackKingside());
        assertFalse(blackKingMoves.castlingRights().blackQueenside());

        Game blackRookMoves = Fen.load("r3k2r/8/8/8/8/8/8/R3K2R b KQkq - 0 1");
        play(blackRookMoves, "h8h7");
        assertFalse(blackRookMoves.castlingRights().blackKingside());
        assertTrue(blackRookMoves.castlingRights().blackQueenside());
    }

    @Test
    void capturingARelevantRookRevokesItsCastlingRight() {
        Game game = Fen.load("4k3/8/8/8/8/8/6b1/R3K2R b KQ - 0 1");
        play(game, "g2h1");

        assertFalse(game.castlingRights().whiteKingside());
        assertTrue(game.castlingRights().whiteQueenside());
    }

    @Test
    void legacyBoardConstructorDoesNotInventCastlingRights() {
        Game game = new Game(
                BoardFactory.fromFen("r3k2r/8/8/8/8/8/8/R3K2R"), Color.WHITE);
        assertFalse(notations(game).contains("e1g1"));
        assertFalse(notations(game).contains("e1c1"));
    }

    @Test
    void doublePawnAdvanceSetsTheTargetAndEnablesEnPassant() {
        Game game = Fen.load("4k3/8/8/8/3p4/8/4P3/4K3 w - - 0 1");
        play(game, "e2e4");

        assertEquals(Position.parse("e3"), game.enPassantTarget().orElseThrow());
        Move enPassant = game.findLegalMove("d4e3").orElseThrow();
        assertEquals(MoveType.EN_PASSANT, enPassant.type());
        game.play(enPassant);
        assertTrue(game.board().isEmpty(Position.parse("e4")));
        assertEquals(Color.BLACK, game.board().pieceAt(Position.parse("e3")).color());
        assertTrue(game.enPassantTarget().isEmpty());
    }

    @Test
    void enPassantExpiresAfterTheFollowingMove() {
        Game game = Fen.load("4k3/8/8/8/3p4/8/4P3/4K3 w - - 0 1");
        play(game, "e2e4");
        play(game, "d4d3");

        assertTrue(game.enPassantTarget().isEmpty());
        assertTrue(game.findLegalMove("d3e2").isEmpty());
    }

    @Test
    void enPassantThatExposesTheKingIsIllegal() {
        Game game = Fen.load("7k/8/8/K2Pp2r/8/8/8/8 w - e6 0 1");

        assertTrue(game.findLegalMove("d5e6").isEmpty());
    }

    @Test
    void undoRestoresCastlingBoardAndRights() {
        Game game = Fen.load("r3k2r/8/8/8/8/8/8/R3K2R w KQkq - 0 1");
        String boardBefore = game.board().toString();
        CastlingRights rightsBefore = game.castlingRights();

        play(game, "e1g1");
        assertEquals(PieceType.ROOK, game.board().pieceAt(Position.parse("f1")).type());
        assertEquals(PieceType.KING, game.board().pieceAt(Position.parse("g1")).type());
        game.undoLastMove();

        assertEquals(boardBefore, game.board().toString());
        assertEquals(rightsBefore, game.castlingRights());
        assertEquals(Color.WHITE, game.sideToMove());
    }

    @Test
    void undoRestoresEnPassantCaptureAndPreviousTarget() {
        Game game = Fen.load("4k3/8/8/8/3p4/8/4P3/4K3 w - - 0 1");
        play(game, "e2e4");
        String boardAfterDoubleAdvance = game.board().toString();

        play(game, "d4e3");
        game.undoLastMove();
        assertEquals(boardAfterDoubleAdvance, game.board().toString());
        assertEquals(Position.parse("e3"), game.enPassantTarget().orElseThrow());
        assertEquals(Color.BLACK, game.sideToMove());
        assertEquals(PieceType.PAWN, game.board().pieceAt(Position.parse("d4")).type());
        assertEquals(PieceType.PAWN, game.board().pieceAt(Position.parse("e4")).type());
        assertTrue(game.board().isEmpty(Position.parse("e3")));

        game.undoLastMove();
        assertTrue(game.enPassantTarget().isEmpty());
        assertEquals(Color.WHITE, game.sideToMove());
        assertEquals(PieceType.PAWN, game.board().pieceAt(Position.parse("e2")).type());
    }

    @Test
    void fenLoadsCastlingRightsAndEnPassantTarget() {
        Game game = Fen.load("r3k2r/8/8/3pP3/8/8/8/R3K2R w Kq d6 0 1");

        assertEquals(Color.WHITE, game.sideToMove());
        assertTrue(game.castlingRights().whiteKingside());
        assertFalse(game.castlingRights().whiteQueenside());
        assertFalse(game.castlingRights().blackKingside());
        assertTrue(game.castlingRights().blackQueenside());
        assertEquals(Position.parse("d6"), game.enPassantTarget().orElseThrow());
        assertEquals(PieceType.KING, game.board().pieceAt(Position.parse("e1")).type());
    }

    @Test
    void perftRestoresAllGameState() {
        Game game = Fen.load("r3k2r/8/8/3pP3/8/8/8/R3K2R w KQkq d6 0 1");
        String boardBefore = game.board().toString();
        CastlingRights rightsBefore = game.castlingRights();
        Position targetBefore = game.enPassantTarget().orElseThrow();
        Color sideBefore = game.sideToMove();
        var historyBefore = game.history();

        Perft.count(game, 2);

        assertEquals(boardBefore, game.board().toString());
        assertEquals(rightsBefore, game.castlingRights());
        assertEquals(targetBefore, game.enPassantTarget().orElseThrow());
        assertEquals(sideBefore, game.sideToMove());
        assertEquals(historyBefore, game.history());
    }
}
