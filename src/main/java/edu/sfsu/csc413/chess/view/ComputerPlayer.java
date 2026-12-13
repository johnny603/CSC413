package edu.sfsu.csc413.chess.view;

import edu.sfsu.csc413.chess.engine.Game;
import edu.sfsu.csc413.chess.model.Move;

/** Chooses a legal move for the side to move. */
public interface ComputerPlayer {

    Move chooseMove(Game game);
}
