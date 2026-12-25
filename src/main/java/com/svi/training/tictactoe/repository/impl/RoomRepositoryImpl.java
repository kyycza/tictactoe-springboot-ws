package com.svi.training.tictactoe.repository.impl;

import com.svi.training.tictactoe.enums.ErrorMessage;
import com.svi.training.tictactoe.enums.RoomStatus;
import com.svi.training.tictactoe.enums.Symbol;
import com.svi.training.tictactoe.exception.StorageException;
import com.svi.training.tictactoe.model.Room;
import com.svi.training.tictactoe.model.RoomPlayer;
import com.svi.training.tictactoe.repository.FileStorage;
import com.svi.training.tictactoe.repository.RoomRepository;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Line 1 is the room, line 2 is the host, and line 3 is the guest (if there is one).
 */
@Repository
public class RoomRepositoryImpl implements RoomRepository {

    private static final String FOLDER = "rooms";
    private static final String SEPARATOR = ",";

    private final FileStorage fileStorage;

    public RoomRepositoryImpl(FileStorage fileStorage) {
        this.fileStorage = fileStorage;
    }

    @Override
    public Optional<Room> findByCode(String code) {
        List<String> lines = fileStorage.readLines(FOLDER, code);
        if (lines.isEmpty()) {
            return Optional.empty();
        }
        return Optional.of(toRoom(code, lines));
    }

    @Override
    public List<Room> findAll() {
        return fileStorage.listNames(FOLDER).stream()
                .map(this::findByCode)
                .flatMap(Optional::stream)
                .toList();
    }

    @Override
    public void save(Room room) {
        List<String> lines = new ArrayList<>();
        lines.add(toLine(room));
        lines.add(toLine(room.getPlayerX()));
        if (room.getPlayerO() != null) {
            lines.add(toLine(room.getPlayerO()));
        }
        fileStorage.writeLines(FOLDER, room.getCode(), lines);
    }

    /** status,gameid,round,starter,scoreX,scoreO,draws,leftBy */
    private String toLine(Room room) {
        return String.join(SEPARATOR,
                room.getStatus().name(),
                room.getGameid() == null ? "" : room.getGameid().toString(),
                String.valueOf(room.getRound()),
                room.getStarter().name(),
                String.valueOf(room.getScoreX()),
                String.valueOf(room.getScoreO()),
                String.valueOf(room.getDraws()),
                room.getLeftBy());
    }

    /** playerid,name,character,ready,rematch,awaySince */
    private String toLine(RoomPlayer player) {
        return String.join(SEPARATOR,
                player.getPlayerid().toString(),
                player.getName(),
                player.getCharacter(),
                String.valueOf(player.isReady()),
                String.valueOf(player.isRematch()),
                String.valueOf(player.getAwaySince()));
    }

    private Room toRoom(String code, List<String> lines) {
        try {
            String[] parts = split(lines.get(0));
            Room room = new Room(code, toPlayer(lines.get(1)));
            room.setStatus(RoomStatus.valueOf(parts[0]));
            room.setGameid(parts[1].isEmpty() ? null : UUID.fromString(parts[1]));
            room.setRound(Integer.parseInt(parts[2]));
            room.setStarter(Symbol.valueOf(parts[3]));
            room.setScoreX(Integer.parseInt(parts[4]));
            room.setScoreO(Integer.parseInt(parts[5]));
            room.setDraws(Integer.parseInt(parts[6]));
            room.setLeftBy(parts[7]);
            if (lines.size() > 2) {
                room.setPlayerO(toPlayer(lines.get(2)));
            }
            return room;
        } catch (IllegalArgumentException | IndexOutOfBoundsException e) {
            throw new StorageException(ErrorMessage.INVALID_RECORD.format(code), e);
        }
    }

    private RoomPlayer toPlayer(String line) {
        String[] parts = split(line);
        RoomPlayer player = new RoomPlayer(UUID.fromString(parts[0]), parts[1]);
        player.setCharacter(parts[2]);
        player.setReady(Boolean.parseBoolean(parts[3]));
        player.setRematch(Boolean.parseBoolean(parts[4]));
        player.setAwaySince(Long.parseLong(parts[5]));
        return player;
    }

    /** -1 keeps the empty parts, like a character that isn't picked yet. */
    private String[] split(String line) {
        return line.split(SEPARATOR, -1);
    }
}
