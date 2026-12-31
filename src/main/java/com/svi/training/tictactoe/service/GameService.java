package com.svi.training.tictactoe.service;

import com.svi.training.tictactoe.dto.response.game.GameResponse;
import com.svi.training.tictactoe.dto.response.common.ListResponse;
import com.svi.training.tictactoe.dto.response.game.MoveResponse;
import com.svi.training.tictactoe.dto.response.common.PageResponse;

import java.util.UUID;

public interface GameService {

    PageResponse<GameResponse> getGames(int page, int size);

    ListResponse<MoveResponse> getMoves(UUID gameid);
}
