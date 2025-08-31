package org.kompresija.models;

public class Token {
    private final int offset;   // koliko unazad gledamo
    private final int length;   // dužina poklapanja
    private final int symbol;  // sledeći simbol nakon poklapanja

    public Token(final int offset, final int length, final int symbol) {
        this.offset = offset;
        this.length = length;
        this.symbol = symbol;
    }

    public int getOffset() {
        return offset;
    }

    public int getLength() {
        return length;
    }

    public int getSymbol() {
        return symbol;
    }
}

