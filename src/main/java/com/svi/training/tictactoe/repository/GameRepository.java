package com.svi.training.tictactoe.repository;

import com.svi.training.tictactoe.model.Move;

import java.util.List;
import java.util.UUID;

public interface GameRepository {

    List<Move> findMoves(UUID gameid);

    void saveMove(Move move);

    List<UUID> findAllIds();
}
