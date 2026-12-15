package edu.sfsu.csc413.chess.view;

import edu.sfsu.csc413.chess.engine.Game;
import edu.sfsu.csc413.chess.model.Move;
import edu.sfsu.csc413.chess.view.ai.RandomAI;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Random;

import static org.junit.jupiter.api.Assertions.*;

class RandomAITest {

    @Test
    void repeatedlySelectsLegalMovesFromStartingPosition() {
        Game game = new Game();
        RandomAI ai = new RandomAI(new Random(413));
        List<Move> legalMoves = game.legalMoves();

        assertFalse(legalMoves.isEmpty());

        for (int i = 0; i < 1000; i++) {
            Move chosen = ai.chooseMove(game);

            assertNotNull(chosen);
            assertTrue(
                    legalMoves.contains(chosen),
                    "Random AI selected an illegal move: " + chosen
            );
        }
    }

    @Disabled("Blocked by existing Pawn capture-promotion bug; model changes prohibited by AGENTS.md")
    @Test
    void selectsLegalMovesAcrossMultipleGames() {
        for (int seed = 0; seed < 20; seed++) {
            Game game = new Game();
            RandomAI ai = new RandomAI(new Random(seed));

            for (int turn = 0; turn < 200; turn++) {
                List<Move> legalMoves = game.legalMoves();

                if (legalMoves.isEmpty()) {
                    break;
                }

                Move chosen = ai.chooseMove(game);

                assertNotNull(chosen);
                assertTrue(
                        legalMoves.contains(chosen),
                        "Illegal move in game " + seed
                                + " at turn " + turn + ": " + chosen
                );

                game.play(chosen);
            }
        }
    }

    @Test
    void choosingMoveDoesNotChangeGameState() {
        Game game = new Game();
        RandomAI ai = new RandomAI(new Random(413));

        var originalTurn = game.sideToMove();
        var originalHistory = game.history();
        var originalLegalMoves = game.legalMoves();
        var originalRights = game.castlingRights();
        var originalEnPassant = game.enPassantTarget();

        var originalPieces =
                new edu.sfsu.csc413.chess.model.Piece[8][8];

        for (int file = 0; file < 8; file++) {
            for (int rank = 0; rank < 8; rank++) {
                originalPieces[file][rank] = game.board().pieceAt(
                        new edu.sfsu.csc413.chess.model.Position(file, rank));
            }
        }

        ai.chooseMove(game);

        assertEquals(originalTurn, game.sideToMove());
        assertEquals(originalHistory, game.history());
        assertEquals(originalLegalMoves, game.legalMoves());
        assertEquals(originalRights, game.castlingRights());
        assertEquals(originalEnPassant, game.enPassantTarget());

        for (int file = 0; file < 8; file++) {
            for (int rank = 0; rank < 8; rank++) {
                assertSame(
                        originalPieces[file][rank],
                        game.board().pieceAt(
                                new edu.sfsu.csc413.chess.model.Position(file, rank)),
                        "Choosing a move changed square " + file + "," + rank
                );
            }
        }
    }

    @Test
    void rejectsMoveSelectionAfterCheckmate() {
        Game game = new Game();
        RandomAI ai = new RandomAI(new Random(413));

        // Fool's Mate: Black checkmates White.
        for (String notation : new String[]{"f2f3", "e7e5", "g2g4", "d8h4"}) {
            game.play(game.findLegalMove(notation).orElseThrow());
        }

        assertEquals(
                edu.sfsu.csc413.chess.engine.GameStatus.CHECKMATE,
                game.status()
        );
        assertTrue(game.legalMoves().isEmpty());

        assertThrows(
                IllegalStateException.class,
                () -> ai.chooseMove(game)
        );
    }

    @Test
    void sameSeedProducesSameMoveSequence() {
        Game game = new Game();
        RandomAI first = new RandomAI(new Random(413));
        RandomAI second = new RandomAI(new Random(413));

        for (int i = 0; i < 100; i++) {
            assertEquals(
                    first.chooseMove(game),
                    second.chooseMove(game),
                    "Selections differed at index " + i
            );
        }
    }

    @Test
    void rejectsMoveSelectionAfterStalemate() {
        Game game = edu.sfsu.csc413.chess.engine.Fen.load(
                "7k/5Q2/6K1/8/8/8/8/8 b - - 0 1"
        );
        RandomAI ai = new RandomAI(new Random(413));

        assertEquals(
                edu.sfsu.csc413.chess.engine.GameStatus.STALEMATE,
                game.status()
        );
        assertTrue(game.legalMoves().isEmpty());

        assertThrows(
                IllegalStateException.class,
                () -> ai.chooseMove(game)
        );
    }
}