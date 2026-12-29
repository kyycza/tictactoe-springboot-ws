package com.svi.training.tictactoe.service;

import com.svi.training.tictactoe.dto.request.SaveMoveRequest;
import com.svi.training.tictactoe.dto.response.MessageResponse;

public interface MoveService {

    MessageResponse saveMove(SaveMoveRequest request);
}
