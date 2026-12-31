package com.svi.training.tictactoe.repository.impl;

import com.svi.training.tictactoe.constant.ErrorMessage;
import com.svi.training.tictactoe.enums.Symbol;
import com.svi.training.tictactoe.exception.StorageException;
import com.svi.training.tictactoe.model.Move;
import com.svi.training.tictactoe.repository.FileStorage;
import com.svi.training.tictactoe.repository.GameRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public class GameRepositoryImpl implements GameRepository {

    private static final String FOLDER = "games";
    private static final String SEPARATOR = ",";

    private final FileStorage fileStorage;

    public GameRepositoryImpl(FileStorage fileStorage) {
        this.fileStorage = fileStorage;
    }

    @Override
    public List<Move> findMoves(UUID gameid) {
        return fileStorage.readLines(FOLDER, gameid.toString()).stream()
                .map(line -> toMove(line, gameid))
                .toList();
    }

    @Override
    public void saveMove(Move move) {
        fileStorage.appendLine(FOLDER, move.gameid().toString(), toLine(move));
    }

    @Override
    public List<UUID> findAllIds() {
        return fileStorage.listNames(FOLDER).stream()
                .map(UUID::fromString)
                .toList();
    }

    private String toLine(Move move) {
        return String.join(SEPARATOR,
                move.gameid().toString(),
                move.playerid().toString(),
                move.playerName(),
                move.symbol().name(),
                String.valueOf(move.location()),
                move.datesave());
    }

    private Move toMove(String line, UUID gameid) {
        try {
            String[] parts = line.split(SEPARATOR);
            return new Move(
                    UUID.fromString(parts[0]),
                    UUID.fromString(parts[1]),
                    parts[2],
                    Symbol.valueOf(parts[3]),
                    Integer.parseInt(parts[4]),
                    parts[5]);
        } catch (IllegalArgumentException | ArrayIndexOutOfBoundsException e) {
            throw new StorageException(ErrorMessage.INVALID_RECORD.format(gameid), e);
        }
    }
}
