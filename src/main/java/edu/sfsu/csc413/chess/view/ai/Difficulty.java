package edu.sfsu.csc413.chess.view.ai;

/** The opponent's meter value: 0 is two-player mode and 400 is strongest. */
public record Difficulty(int rating) {

    public static final int MIN_RATING = 0;
    public static final int MAX_RATING = 400;

    public Difficulty {
        if (rating < MIN_RATING || rating > MAX_RATING) {
            throw new IllegalArgumentException("Difficulty must be between 0 and 400.");
        }
    }

    public boolean hasComputerOpponent() {
        return rating > MIN_RATING;
    }
}
