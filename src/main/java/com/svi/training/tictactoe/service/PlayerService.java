package com.svi.training.tictactoe.service;

import com.svi.training.tictactoe.dto.response.game.GameResponse;
import com.svi.training.tictactoe.dto.response.common.PageResponse;
import com.svi.training.tictactoe.dto.response.player.PlayerResponse;

import java.util.UUID;

public interface PlayerService {

    PageResponse<PlayerResponse> getPlayers(int page, int size);

    PageResponse<GameResponse> getPlayerGames(UUID playerid, int page, int size);
}
