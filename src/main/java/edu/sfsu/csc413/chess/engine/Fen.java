package edu.sfsu.csc413.chess.engine;

import edu.sfsu.csc413.chess.factory.BoardFactory;
import edu.sfsu.csc413.chess.engine.Game;
import edu.sfsu.csc413.chess.model.Board;
import edu.sfsu.csc413.chess.model.Position;
import edu.sfsu.csc413.chess.model.Color;
import edu.sfsu.csc413.chess.model.Move;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class Fen {

    public static Game load(String fen) {
        String[] fields = fen.split("\\s+");

        Board board = BoardFactory.fromFen(fields[0]);

        Color sideToMove = fields[1].equals("w")
                ? Color.WHITE
                : Color.BLACK;

        Game game = new Game(board, sideToMove);

        return game;
    }
}