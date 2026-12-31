package com.svi.training.tictactoe.dto.response.room;

import java.util.List;
import java.util.UUID;

public record RoomResponse(
        String code,
        String status,
        RoomPlayerResponse playerX,
        RoomPlayerResponse playerO,
        UUID gameid,
        int round,
        List<String> board,
        String turn,
        String result,
        List<Integer> winLine,
        int scoreX,
        int scoreO,
        int draws,
        String leftBy,
        String msg
) {
}
