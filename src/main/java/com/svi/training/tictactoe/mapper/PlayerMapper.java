package com.svi.training.tictactoe.mapper;

import com.svi.training.tictactoe.dto.response.player.PlayerResponse;
import com.svi.training.tictactoe.model.Move;
import org.springframework.stereotype.Component;

@Component
public class PlayerMapper {

    public PlayerResponse toResponse(Move latestMove) {
        return new PlayerResponse(latestMove.playerid(), latestMove.playerName());
    }
}
