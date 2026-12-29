package com.svi.training.tictactoe.repository;

import java.util.List;
import java.util.UUID;

public interface PlayerRepository {

    List<UUID> findGameIds(UUID playerid);

    void addGame(UUID playerid, UUID gameid);
}
