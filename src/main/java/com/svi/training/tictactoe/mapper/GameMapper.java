package com.svi.training.tictactoe.mapper;

import com.svi.training.tictactoe.dto.response.game.GameResponse;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Component
public class GameMapper {

    public GameResponse toResponse(UUID gameid) {
        return new GameResponse(gameid);
    }
}
