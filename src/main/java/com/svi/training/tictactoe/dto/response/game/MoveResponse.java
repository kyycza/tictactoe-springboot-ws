package com.svi.training.tictactoe.dto.response.game;

import java.util.UUID;

public record MoveResponse(
        UUID gameid,
        UUID playerid,
        String playerName,
        String symbol,
        int location,
        String datesave
) {
}
