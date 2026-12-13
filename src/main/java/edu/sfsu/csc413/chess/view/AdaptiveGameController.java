package edu.sfsu.csc413.chess.view;

import edu.sfsu.csc413.chess.engine.Game;
import edu.sfsu.csc413.chess.model.Color;
import edu.sfsu.csc413.chess.model.Move;
import java.util.Objects;

/** Routes a human's white move and the adaptive computer's black reply. */
public final class AdaptiveGameController extends GameController {

    private final DifficultyManager difficultyManager;
    private final ComputerPlayer randomAI;
    private final ComputerPlayer greedyAI;
    private final ComputerPlayer minimaxAI;

    public AdaptiveGameController(Game game, BoardView view) {
        this(game, view, new DifficultyManager());
    }

    public AdaptiveGameController(
            Game game,
            BoardView view,
            DifficultyManager difficultyManager) {
        super(game, view);
        this.difficultyManager = Objects.requireNonNull(difficultyManager);
        randomAI = new RandomAI();
        greedyAI = new GreedyAI();
        minimaxAI = new MinimaxAI(3);
    }

    public Difficulty difficulty() {
        return difficultyManager.getDifficulty(game());
    }

    @Override
    public void handle(PlayerAction action) {
        if (action instanceof PlayerAction.Undo
                && game().sideToMove() == Color.WHITE
                && game().history().size() >= 2) {
            super.handle(new PlayerAction.Undo());
            super.handle(new PlayerAction.Undo());
            return;
        }

        super.handle(action);
        if (action instanceof PlayerAction.Move
                && !game().isGameOver()
                && game().sideToMove() == Color.BLACK) {
            playComputerMove();
        }
    }

    private void playComputerMove() {
        ComputerPlayer player = switch (difficultyManager.getDifficulty(game())) {
            case EASY -> randomAI;
            case MEDIUM -> greedyAI;
            case HARD -> minimaxAI;
        };
        Move move = player.chooseMove(game());
        if (!game().legalMoves().contains(move)) {
            throw new IllegalStateException("The computer selected an illegal move: " + move);
        }
        super.handle(new PlayerAction.Move(move.toString()));
    }
}
