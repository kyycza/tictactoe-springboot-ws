package com.svi.training.tictactoe.dto.response.room;

import java.util.UUID;

public record RoomPlayerResponse(
        UUID playerid,
        String playerName,
        String character,
        boolean ready,
        boolean rematch,
        boolean away
) {
}
