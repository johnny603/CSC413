package edu.sfsu.csc413.chess.engine;

import edu.sfsu.csc413.chess.model.Color;

public record CastlingRights(
        boolean whiteKingside,
        boolean whiteQueenside,
        boolean blackKingside,
        boolean blackQueenside) {

    public static CastlingRights none() {
        return new CastlingRights(false, false, false, false);
    }

    public static CastlingRights all() {
        return new CastlingRights(true, true, true, true);
    }

    public boolean canCastle(Color color, CastleSide side) {
        return switch (color) {
            case WHITE -> side == CastleSide.KINGSIDE ? whiteKingside : whiteQueenside;
            case BLACK -> side == CastleSide.KINGSIDE ? blackKingside : blackQueenside;
        };
    }

    public CastlingRights revoke(Color color, CastleSide side) {
        return switch (color) {
            case WHITE -> side == CastleSide.KINGSIDE
                    ? new CastlingRights(false, whiteQueenside, blackKingside, blackQueenside)
                    : new CastlingRights(whiteKingside, false, blackKingside, blackQueenside);
            case BLACK -> side == CastleSide.KINGSIDE
                    ? new CastlingRights(whiteKingside, whiteQueenside, false, blackQueenside)
                    : new CastlingRights(whiteKingside, whiteQueenside, blackKingside, false);
        };
    }

    public CastlingRights revokeAll(Color color) {
        return switch (color) {
            case WHITE -> new CastlingRights(false, false, blackKingside, blackQueenside);
            case BLACK -> new CastlingRights(whiteKingside, whiteQueenside, false, false);
        };
    }

    public static CastlingRights fromFen(String field) {
        if (field.equals("-")) {
            return none();
        }

        CastlingRights rights = none();
        for (char symbol : field.toCharArray()) {
            Color color;
            CastleSide side;
            switch (symbol) {
                case 'K' -> {
                    color = Color.WHITE;
                    side = CastleSide.KINGSIDE;
                }
                case 'Q' -> {
                    color = Color.WHITE;
                    side = CastleSide.QUEENSIDE;
                }
                case 'k' -> {
                    color = Color.BLACK;
                    side = CastleSide.KINGSIDE;
                }
                case 'q' -> {
                    color = Color.BLACK;
                    side = CastleSide.QUEENSIDE;
                }
                default -> throw new IllegalArgumentException(
                        "Invalid FEN castling rights: " + field);
            }
            if (rights.canCastle(color, side)) {
                throw new IllegalArgumentException(
                        "Duplicate FEN castling right: " + symbol);
            }
            rights = new CastlingRights(
                    rights.whiteKingside || color == Color.WHITE && side == CastleSide.KINGSIDE,
                    rights.whiteQueenside || color == Color.WHITE && side == CastleSide.QUEENSIDE,
                    rights.blackKingside || color == Color.BLACK && side == CastleSide.KINGSIDE,
                    rights.blackQueenside || color == Color.BLACK && side == CastleSide.QUEENSIDE);
        }
        return rights;
    }
}
