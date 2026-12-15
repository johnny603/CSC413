package edu.sfsu.csc413.chess.view;

import edu.sfsu.csc413.chess.engine.Game;
import edu.sfsu.csc413.chess.model.Color;
import edu.sfsu.csc413.chess.model.Move;
import edu.sfsu.csc413.chess.view.ai.ComputerPlayer;
import edu.sfsu.csc413.chess.view.ai.Difficulty;
import edu.sfsu.csc413.chess.view.ai.DifficultyManager;
import edu.sfsu.csc413.chess.view.ai.GreedyAI;
import edu.sfsu.csc413.chess.view.ai.MinimaxAI;
import edu.sfsu.csc413.chess.view.ai.RandomAI;
import java.util.Objects;
import java.util.Random;

/** Coordinates human actions, the adaptive opponent, and the Swing view. */
public final class AdaptiveChessController extends GameController {

    private final AdaptiveChessSwingView adaptiveView;
    private final DifficultyManager difficultyManager = new DifficultyManager();
    private final ComputerPlayer randomAI = new RandomAI();
    private final ComputerPlayer greedyAI = new GreedyAI();
    private final ComputerPlayer minimaxAI = new MinimaxAI(3);
    private final Random strategyRandom = new Random();

    private boolean adaptiveEnabled = true;
    private int manualRating = 200;

    public AdaptiveChessController(Game game, AdaptiveChessSwingView view) {
        super(game, view);
        adaptiveView = Objects.requireNonNull(view);
    }

    @Override
    public void start() {
        updateDifficultyDisplay();
        super.start();
    }

    /** The currently displayed rating, whether adaptive or manually selected. */
    public int currentRating() {
        return currentDifficulty().rating();
    }

    public int currentMaterialBalance() {
        return difficultyManager.getMaterialBalance(game());
    }

    /** Whether the computer is currently expected to make Black's move. */
    public boolean isComputerTurn() {
        return currentDifficulty().hasComputerOpponent()
                && game().sideToMove() == Color.BLACK;
    }

    public void setAdaptiveEnabled(boolean enabled) {
        if (adaptiveEnabled == enabled) {
            return;
        }
        if (!enabled) {
            manualRating = currentDifficulty().rating();
        }
        adaptiveEnabled = enabled;
        updateDifficultyDisplay();
        playComputerMoveIfNeeded();
    }

    public void setManualRating(int rating) {
        if (adaptiveEnabled) {
            throw new IllegalStateException(
                    "Manual difficulty can only change when adaptive mode is disabled.");
        }
        manualRating = difficultyManager.getManualDifficulty(rating).rating();
        updateDifficultyDisplay();
        playComputerMoveIfNeeded();
    }

    @Override
    public void handle(PlayerAction action) {
        if (action instanceof PlayerAction.Move && isComputerTurn()) {
            adaptiveView.showMessage("The computer is choosing a move.");
            return;
        }

        if (action instanceof PlayerAction.Undo
                && isComputerEnabled()
                && game().sideToMove() == Color.WHITE
                && game().history().size() >= 2) {
            super.handle(new PlayerAction.Undo());
            super.handle(new PlayerAction.Undo());
            updateDifficultyDisplay();
            return;
        }

        super.handle(action);
        playComputerMoveIfNeeded();
        updateDifficultyDisplay();
    }

    private boolean isComputerEnabled() {
        return currentDifficulty().hasComputerOpponent();
    }

    private Difficulty currentDifficulty() {
        return adaptiveEnabled
                ? difficultyManager.getDifficulty(game())
                : difficultyManager.getManualDifficulty(manualRating);
    }

    private void updateDifficultyDisplay() {
        Difficulty difficulty = currentDifficulty();
        adaptiveView.updateDifficulty(
                adaptiveEnabled,
                difficulty.rating(),
                difficultyManager.getMaterialBalance(game()));
    }

    private void playComputerMoveIfNeeded() {
        if (!isComputerTurn() || game().isGameOver()) {
            return;
        }

        int rating = currentRating();
        ComputerPlayer player = chooseStrategy(rating);
        Move move = player.chooseMove(game());
        if (!game().legalMoves().contains(move)) {
            throw new IllegalStateException("The computer selected an illegal move: " + move);
        }
        super.handle(new PlayerAction.Move(move.toString()));
        updateDifficultyDisplay();
    }

    private ComputerPlayer chooseStrategy(int rating) {
        double normalized = rating / (double) Difficulty.MAX_RATING;
        double randomWeight = (1.0 - normalized) * (1.0 - normalized);
        double greedyWeight = 2.0 * normalized * (1.0 - normalized);
        double selection = strategyRandom.nextDouble();
        if (selection < randomWeight) {
            return randomAI;
        }
        if (selection < randomWeight + greedyWeight) {
            return greedyAI;
        }
        return minimaxAI;
    }
}
