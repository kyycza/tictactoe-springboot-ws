package com.svi.training.tictactoe.dto.response;

import java.util.List;
import java.util.UUID;

/**
 * Everything the web app needs to show a room, in one response.
 */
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
