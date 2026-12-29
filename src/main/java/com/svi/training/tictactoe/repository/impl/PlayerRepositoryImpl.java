package com.svi.training.tictactoe.repository.impl;

import com.svi.training.tictactoe.repository.FileStorage;
import com.svi.training.tictactoe.repository.PlayerRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public class PlayerRepositoryImpl implements PlayerRepository {

    private static final String FOLDER = "players";

    private final FileStorage fileStorage;

    public PlayerRepositoryImpl(FileStorage fileStorage) {
        this.fileStorage = fileStorage;
    }

    @Override
    public List<UUID> findGameIds(UUID playerid) {
        return fileStorage.readLines(FOLDER, playerid.toString()).stream()
                .map(UUID::fromString)
                .toList();
    }

    @Override
    public void addGame(UUID playerid, UUID gameid) {
        if (!findGameIds(playerid).contains(gameid)) {
            fileStorage.appendLine(FOLDER, playerid.toString(), gameid.toString());
        }
    }
}
