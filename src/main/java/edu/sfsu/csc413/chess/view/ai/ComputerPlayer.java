package edu.sfsu.csc413.chess.view.ai;

import edu.sfsu.csc413.chess.engine.Game;
import edu.sfsu.csc413.chess.model.Move;

/** Selects a legal move for the side to move. */
public interface ComputerPlayer {

    Move chooseMove(Game game);
}
