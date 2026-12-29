package com.svi.training.tictactoe.model;

import com.svi.training.tictactoe.enums.Symbol;

import java.util.UUID;

public record Move(
        UUID gameid,
        UUID playerid,
        String playerName,
        Symbol symbol,
        int location,
        String datesave
) {
}
