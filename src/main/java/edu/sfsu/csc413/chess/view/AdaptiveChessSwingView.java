package edu.sfsu.csc413.chess.view;

import edu.sfsu.csc413.chess.engine.Game;
import edu.sfsu.csc413.chess.engine.GameStatus;
import edu.sfsu.csc413.chess.model.Board;
import edu.sfsu.csc413.chess.model.Color;
import edu.sfsu.csc413.chess.model.Move;
import edu.sfsu.csc413.chess.model.Piece;
import edu.sfsu.csc413.chess.model.Position;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.util.HashSet;
import java.util.Locale;
import java.util.Set;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JSlider;
import javax.swing.SwingUtilities;
import javax.swing.WindowConstants;

/** Swing board with adaptive and manually controlled opponent strength. */
public final class AdaptiveChessSwingView implements BoardView {

    private static final int ORIGIN = 28;
    private static final int SQUARE = 72;
    private static final java.awt.Color LIGHT = new java.awt.Color(240, 217, 181);
    private static final java.awt.Color DARK = new java.awt.Color(181, 136, 99);
    private static final java.awt.Color SELECTED = new java.awt.Color(246, 220, 70, 170);
    private static final java.awt.Color LEGAL = new java.awt.Color(30, 90, 40, 150);
    private static final java.awt.Color LABEL = new java.awt.Color(40, 32, 24);
    private static final java.awt.Color IVORY = new java.awt.Color(255, 250, 240);
    private static final java.awt.Color INK = new java.awt.Color(28, 24, 20);

    private AdaptiveChessController controller;
    private Game game;
    private Position selected;
    private String message = "";
    private boolean adaptiveEnabled = true;
    private boolean updatingControls;
    private boolean closed;

    private JFrame frame;
    private BoardPanel board;
    private JLabel statusLabel;
    private JLabel messageLabel;
    private JLabel difficultyLabel;
    private JCheckBox adaptiveCheckBox;
    private JSlider difficultySlider;

    @Override
    public void render(Game game) {
        this.game = game;
        selected = null;
        refresh();
    }

    @Override
    public void showMessage(String message) {
        this.message = message == null ? "" : message;
        refresh();
    }

    @Override
    public void start(GameController controller) {
        if (!(controller instanceof AdaptiveChessController adaptiveController)) {
            throw new IllegalArgumentException(
                    "AdaptiveChessSwingView requires AdaptiveChessController.");
        }
        this.controller = adaptiveController;
        SwingUtilities.invokeLater(this::openFrame);
    }

    @Override
    public void close() {
        if (closed) {
            return;
        }
        closed = true;
        Runnable dispose = () -> {
            if (frame != null) {
                frame.dispose();
            }
        };
        if (SwingUtilities.isEventDispatchThread()) {
            dispose.run();
        } else {
            SwingUtilities.invokeLater(dispose);
        }
    }

    void updateDifficulty(boolean adaptive, int rating, int materialBalance) {
        adaptiveEnabled = adaptive;
        if (frame == null) {
            return;
        }
        updatingControls = true;
        adaptiveCheckBox.setSelected(adaptive);
        difficultySlider.setValue(rating);
        difficultySlider.setEnabled(!adaptive);
        String material = String.format(
                Locale.ROOT, "%+.1f", materialBalance / 100.0);
        String mode = adaptive ? "Adaptive" : "Manual";
        String opponent = rating == 0 ? "Two-player mode (AI off)" : rating + " / 400";
        difficultyLabel.setText(
                mode + " difficulty: " + opponent + "  |  White material: " + material);
        updatingControls = false;
        refresh();
    }

    private void openFrame() {
        if (closed) {
            return;
        }
        frame = new JFrame("CSC 413 Adaptive Chess");
        frame.setDefaultCloseOperation(WindowConstants.DO_NOTHING_ON_CLOSE);
        frame.addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent event) {
                if (controller != null) {
                    controller.handle(new PlayerAction.Quit());
                }
            }
        });

        statusLabel = new JLabel(" ");
        statusLabel.setFont(statusLabel.getFont().deriveFont(Font.BOLD, 16f));
        messageLabel = new JLabel(" ");
        messageLabel.setFont(messageLabel.getFont().deriveFont(Font.PLAIN, 14f));
        difficultyLabel = new JLabel("Adaptive difficulty: 200 / 400");

        JPanel header = new JPanel(new BorderLayout());
        header.add(statusLabel, BorderLayout.NORTH);
        header.add(messageLabel, BorderLayout.SOUTH);
        header.setBorder(BorderFactory.createEmptyBorder(8, 8, 4, 8));

        board = new BoardPanel();
        board.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent event) {
                onClick(event.getX(), event.getY());
            }
        });

        adaptiveCheckBox = new JCheckBox("Adaptive difficulty", adaptiveEnabled);
        adaptiveCheckBox.addActionListener(event -> {
            if (controller != null) {
                controller.setAdaptiveEnabled(adaptiveCheckBox.isSelected());
            }
        });

        difficultySlider = new JSlider(0, 400, 200);
        difficultySlider.setMajorTickSpacing(100);
        difficultySlider.setMinorTickSpacing(20);
        difficultySlider.setPaintTicks(true);
        difficultySlider.setPaintLabels(true);
        difficultySlider.setEnabled(!adaptiveEnabled);
        difficultySlider.getAccessibleContext().setAccessibleName("AI difficulty, 0 to 400");
        difficultySlider.addChangeListener(event -> {
            if (!updatingControls
                    && !adaptiveCheckBox.isSelected()
                    && !difficultySlider.getValueIsAdjusting()
                    && controller != null) {
                controller.setManualRating(difficultySlider.getValue());
            }
        });

        JPanel settings = new JPanel(new BorderLayout(8, 4));
        settings.add(adaptiveCheckBox, BorderLayout.NORTH);
        settings.add(difficultySlider, BorderLayout.CENTER);
        settings.add(difficultyLabel, BorderLayout.SOUTH);
        settings.setBorder(BorderFactory.createEmptyBorder(4, 8, 4, 8));

        JButton undo = new JButton("Undo");
        undo.addActionListener(event -> handle(new PlayerAction.Undo()));
        JButton moves = new JButton("Moves");
        moves.addActionListener(event -> handle(new PlayerAction.ShowMoves()));
        JButton quit = new JButton("Quit");
        quit.addActionListener(event -> handle(new PlayerAction.Quit()));
        JPanel buttons = new JPanel();
        buttons.add(undo);
        buttons.add(moves);
        buttons.add(quit);

        JPanel footer = new JPanel(new BorderLayout());
        footer.add(settings, BorderLayout.NORTH);
        footer.add(buttons, BorderLayout.SOUTH);

        JPanel root = new JPanel(new BorderLayout(8, 8));
        root.add(header, BorderLayout.NORTH);
        root.add(board, BorderLayout.CENTER);
        root.add(footer, BorderLayout.SOUTH);
        frame.setContentPane(root);
        frame.pack();
        frame.setLocationRelativeTo(null);
        frame.setVisible(true);
        updateDifficulty(
                adaptiveEnabled,
                controller.currentRating(),
                controller.currentMaterialBalance());
        refresh();
    }

    private void handle(PlayerAction action) {
        if (controller != null) {
            controller.handle(action);
        }
    }

    private void onClick(int x, int y) {
        if (controller == null
                || game == null
                || game.isGameOver()
                || controller.isComputerTurn()) {
            return;
        }
        Position clicked = squareFromPoint(x, y);
        if (clicked == null) {
            return;
        }

        Piece piece = game.board().pieceAt(clicked);
        if (selected == null) {
            if (piece != null && piece.color() == game.sideToMove()) {
                selected = clicked;
                refresh();
            }
            return;
        }
        if (selected.equals(clicked)) {
            selected = null;
            refresh();
            return;
        }
        if (piece != null && piece.color() == game.sideToMove()) {
            selected = clicked;
            refresh();
            return;
        }

        String notation = selected.toString() + clicked;
        selected = null;
        controller.handle(new PlayerAction.Move(notation));
    }

    private Position squareFromPoint(int x, int y) {
        int file = Math.floorDiv(x - ORIGIN, SQUARE);
        int row = Math.floorDiv(y - ORIGIN, SQUARE);
        if (!Position.isOnBoard(file, row)) {
            return null;
        }
        return new Position(file, Position.BOARD_SIZE - 1 - row);
    }

    private void refresh() {
        if (frame == null) {
            return;
        }
        Runnable job = () -> {
            if (game != null) {
                statusLabel.setText(game.sideToMove() + " to move  ·  "
                        + statusWords(game.status()));
            }
            messageLabel.setText(message.isBlank() ? " " : message);
            board.repaint();
        };
        if (SwingUtilities.isEventDispatchThread()) {
            job.run();
        } else {
            SwingUtilities.invokeLater(job);
        }
    }

    private static String statusWords(GameStatus status) {
        return switch (status) {
            case IN_PROGRESS -> "In progress";
            case CHECK -> "Check";
            case CHECKMATE -> "Checkmate";
            case STALEMATE -> "Stalemate";
        };
    }

    private final class BoardPanel extends JPanel {

        private BoardPanel() {
            int span = ORIGIN + SQUARE * Position.BOARD_SIZE + 8;
            setPreferredSize(new Dimension(span, span));
            setBackground(new java.awt.Color(245, 241, 232));
        }

        @Override
        protected void paintComponent(Graphics graphics) {
            super.paintComponent(graphics);
            Graphics2D g = (Graphics2D) graphics.create();
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                    RenderingHints.VALUE_ANTIALIAS_ON);
            g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING,
                    RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
            drawBoard(g);
            g.dispose();
        }

        private void drawBoard(Graphics2D g) {
            Board position = game == null ? null : game.board();
            Set<Position> targets = legalTargets();
            g.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 13));
            for (int row = 0; row < Position.BOARD_SIZE; row++) {
                int rank = Position.BOARD_SIZE - 1 - row;
                g.setColor(LABEL);
                g.drawString(Integer.toString(rank + 1),
                        8, ORIGIN + row * SQUARE + SQUARE / 2 + 5);
                for (int file = 0; file < Position.BOARD_SIZE; file++) {
                    int x = ORIGIN + file * SQUARE;
                    int y = ORIGIN + row * SQUARE;
                    Position square = new Position(file, rank);
                    boolean light = (file + rank) % 2 != 0;
                    g.setColor(light ? LIGHT : DARK);
                    g.fillRect(x, y, SQUARE, SQUARE);
                    if (square.equals(selected)) {
                        g.setColor(SELECTED);
                        g.fillRect(x, y, SQUARE, SQUARE);
                    }
                    if (targets.contains(square)) {
                        g.setColor(LEGAL);
                        int dot = SQUARE / 5;
                        g.fillOval(x + (SQUARE - dot) / 2, y + (SQUARE - dot) / 2,
                                dot, dot);
                    }
                    if (position != null) {
                        drawPiece(g, position.pieceAt(square), x, y);
                    }
                }
            }
            g.setColor(LABEL);
            g.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 13));
            for (int file = 0; file < Position.BOARD_SIZE; file++) {
                String name = String.valueOf((char) ('a' + file));
                g.drawString(name, ORIGIN + file * SQUARE + SQUARE / 2 - 4,
                        ORIGIN + SQUARE * Position.BOARD_SIZE + 16);
            }
        }

        private void drawPiece(Graphics2D g, Piece piece, int x, int y) {
            if (piece == null) {
                return;
            }
            boolean white = piece.color() == Color.WHITE;
            int margin = 10;
            int diameter = SQUARE - margin * 2;
            g.setColor(white ? IVORY : INK);
            g.fillOval(x + margin, y + margin, diameter, diameter);
            g.setColor(white ? INK : IVORY);
            g.drawOval(x + margin, y + margin, diameter, diameter);
            String letter = String.valueOf(piece.type().symbol());
            g.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 28));
            int textX = x + SQUARE / 2 - g.getFontMetrics().stringWidth(letter) / 2;
            int textY = y + SQUARE / 2 + g.getFontMetrics().getAscent() / 2 - 4;
            g.drawString(letter, textX, textY);
        }

        private Set<Position> legalTargets() {
            Set<Position> targets = new HashSet<>();
            if (game == null || selected == null) {
                return targets;
            }
            for (Move move : game.legalMoves()) {
                if (move.from().equals(selected)) {
                    targets.add(move.to());
                }
            }
            return targets;
        }
    }
}
