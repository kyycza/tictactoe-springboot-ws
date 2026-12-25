package com.svi.training.tictactoe.service;

import com.svi.training.tictactoe.dto.request.SaveMoveRequest;
import com.svi.training.tictactoe.dto.response.GameResponse;
import com.svi.training.tictactoe.dto.response.ListResponse;
import com.svi.training.tictactoe.dto.response.MessageResponse;
import com.svi.training.tictactoe.dto.response.MoveResponse;
import com.svi.training.tictactoe.dto.response.PageResponse;

import java.util.UUID;

public interface GameService {

    MessageResponse saveMove(SaveMoveRequest request);

    PageResponse<GameResponse> getGames(int page, int size);

    ListResponse<MoveResponse> getMoves(UUID gameid);
}