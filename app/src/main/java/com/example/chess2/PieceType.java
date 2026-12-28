package com.example.chess2;
// Ein Enum ist eine feste Liste möglicher Werte.
public enum PieceType {
    PAWN(1, "\u265F\uFE0E"),
    KNIGHT(3, "\u265E\uFE0E"),
    BISHOP(3, "\u265D\uFE0E"),
    ROOK(5, "\u265C\uFE0E"),
    QUEEN(9, "\u265B\uFE0E"),
    KING(0, "\u265A\uFE0E");

    private final int value;
    private final String symbol;

    PieceType(int value, String symbol) {
        this.value = value;
        this.symbol = symbol;
    }

    public int getValue() { return value; }
    public String getSymbol() { return symbol;
    }
}
