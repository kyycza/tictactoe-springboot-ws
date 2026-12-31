package com.svi.training.tictactoe.service;

import com.svi.training.tictactoe.dto.request.game.SaveMoveRequest;
import com.svi.training.tictactoe.dto.response.common.MessageResponse;

public interface MoveService {

    MessageResponse saveMove(SaveMoveRequest request);
}
