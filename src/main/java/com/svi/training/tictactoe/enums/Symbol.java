package com.svi.training.tictactoe.enums;

public enum Symbol {
    X, O;

    public Symbol opposite() {
        return this == X ? O : X;
    }
}
