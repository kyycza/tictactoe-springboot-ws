package com.svi.training.tictactoe.service;

import com.svi.training.tictactoe.dto.response.GameResponse;
import com.svi.training.tictactoe.dto.response.PageResponse;
import com.svi.training.tictactoe.dto.response.PlayerResponse;

import java.util.UUID;

public interface PlayerService {

    PageResponse<PlayerResponse> getPlayers(int page, int size);

    PageResponse<GameResponse> getPlayerGames(UUID playerid, int page, int size);
}
