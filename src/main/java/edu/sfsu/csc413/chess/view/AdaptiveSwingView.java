package edu.sfsu.csc413.chess.view;

import edu.sfsu.csc413.chess.engine.Game;
import java.util.Locale;

/** Swing board that reports the material-based difficulty meter. */
public final class AdaptiveSwingView extends SwingView {

    private final DifficultyManager difficultyManager = new DifficultyManager();
    private String pendingMessage;
    private Game currentGame;

    @Override
    public void render(Game game) {
        currentGame = game;
        super.render(game);
        String meter = meter(game);
        super.showMessage(pendingMessage == null || pendingMessage.isBlank()
                ? meter
                : pendingMessage + "  |  " + meter);
        pendingMessage = null;
    }

    @Override
    public void showMessage(String message) {
        pendingMessage = message == null ? "" : message;
        super.showMessage(currentGame == null
                ? message
                : pendingMessage + "  |  " + meter(currentGame));
    }

    private String meter(Game game) {
        int evaluation = difficultyManager.materialEvaluation(game);
        String advantage = evaluation == 0
                ? "equal"
                : (evaluation > 0 ? "White +" : "Black +")
                        + String.format(Locale.ROOT, "%.1f", Math.abs(evaluation) / 100.0);
        return "Material: " + advantage + "  |  AI: "
                + difficultyManager.getDifficulty(game);
    }
}
