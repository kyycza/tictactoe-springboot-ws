package com.svi.training.tictactoe.mapper;

import com.svi.training.tictactoe.dto.request.game.SaveMoveRequest;
import com.svi.training.tictactoe.dto.response.game.MoveResponse;
import com.svi.training.tictactoe.enums.Symbol;
import com.svi.training.tictactoe.model.Move;
import org.springframework.stereotype.Component;

@Component
public class MoveMapper {

    public Move toModel(SaveMoveRequest request) {
        return new Move(
                request.gameid(),
                request.playerid(),
                request.playerName().trim(),
                Symbol.valueOf(request.symbol()),
                request.location(),
                request.datesave());
    }

    public MoveResponse toResponse(Move move) {
        return new MoveResponse(
                move.gameid(),
                move.playerid(),
                move.playerName(),
                move.symbol().name(),
                move.location(),
                move.datesave());
    }
}
