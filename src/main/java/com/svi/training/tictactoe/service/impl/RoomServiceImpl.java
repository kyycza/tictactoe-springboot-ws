package com.svi.training.tictactoe.service.impl;

import com.svi.training.tictactoe.dto.response.PageResponse;
import com.svi.training.tictactoe.dto.response.RoomResponse;
import com.svi.training.tictactoe.dto.response.RoomSummaryResponse;
import com.svi.training.tictactoe.enums.ErrorMessage;
import com.svi.training.tictactoe.enums.GameResult;
import com.svi.training.tictactoe.enums.ResponseMessage;
import com.svi.training.tictactoe.enums.RoomStatus;
import com.svi.training.tictactoe.exception.InvalidRequestException;
import com.svi.training.tictactoe.exception.RecordNotFoundException;
import com.svi.training.tictactoe.mapper.PageMapper;
import com.svi.training.tictactoe.mapper.RoomMapper;
import com.svi.training.tictactoe.model.Move;
import com.svi.training.tictactoe.model.Room;
import com.svi.training.tictactoe.model.RoomPlayer;
import com.svi.training.tictactoe.repository.GameRepository;
import com.svi.training.tictactoe.repository.RoomRepository;
import com.svi.training.tictactoe.rules.GameRules;
import com.svi.training.tictactoe.service.RoomService;
import org.springframework.stereotype.Service;

import java.nio.charset.StandardCharsets;
import java.security.SecureRandom;
import java.util.List;
import java.util.Locale;
import java.util.UUID;

/**
 * The methods are synchronized: if both players do something at the same time, one waits for the other.
 */
@Service
public class RoomServiceImpl implements RoomService {

    private static final String CODE_CHARACTERS = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789"; // no 0/O and 1/I
    private static final String CODE_FORMAT = "[A-Z2-9]{5}";
    private static final int CODE_LENGTH = 5;
    private static final long AWAY_LIMIT_MS = 10_000;

    private final RoomRepository roomRepository;
    private final GameRepository gameRepository;
    private final GameRules gameRules;
    private final RoomMapper roomMapper;
    private final PageMapper pageMapper;
    private final SecureRandom random = new SecureRandom();

    public RoomServiceImpl(RoomRepository roomRepository,
                           GameRepository gameRepository,
                           GameRules gameRules,
                           RoomMapper roomMapper,
                           PageMapper pageMapper) {
        this.roomRepository = roomRepository;
        this.gameRepository = gameRepository;
        this.gameRules = gameRules;
        this.roomMapper = roomMapper;
        this.pageMapper = pageMapper;
    }

    @Override
    public synchronized RoomResponse createRoom(String playerName) {
        return save(new Room(createCode(), createPlayer(playerName)));
    }

    /** Closed rooms are not listed. */
    @Override
    public synchronized PageResponse<RoomSummaryResponse> getRooms(int page, int size) {
        List<Room> rooms = roomRepository.findAll();
        rooms.forEach(this::removeAwayPlayers);
        List<RoomSummaryResponse> openRooms = rooms.stream()
                .filter(room -> room.getStatus() != RoomStatus.CLOSED)
                .map(roomMapper::toSummary)
                .toList();
        return pageMapper.toPage(openRooms, page, size);
    }

    /** A closed room is still returned, so the other player can see who left. */
    @Override
    public synchronized RoomResponse getRoom(String code) {
        Room room = findRoom(code);
        return roomMapper.toResponse(room, findMoves(room), ResponseMessage.RECORDS_FOUND);
    }

    @Override
    public synchronized RoomResponse joinRoom(String code, String playerName) {
        Room room = findOpenRoom(code);
        RoomPlayer guest = createPlayer(playerName);
        check(!guest.getPlayerid().equals(room.getPlayerX().getPlayerid()), ErrorMessage.NAME_TAKEN);
        check(room.getPlayerO() == null, ErrorMessage.ROOM_FULL);
        room.setPlayerO(guest);
        return save(room);
    }

    @Override
    public synchronized RoomResponse pickCharacter(String code, UUID playerid, String character) {
        Room room = findOpenRoom(code);
        RoomPlayer player = findPlayer(room, playerid);
        RoomPlayer opponent = findOpponent(room, player);
        check(room.getStatus() == RoomStatus.WAITING, ErrorMessage.ALREADY_STARTED);
        check(!player.isReady(), ErrorMessage.CHARACTER_LOCKED);
        check(opponent == null || !character.equals(opponent.getCharacter()), ErrorMessage.CHARACTER_TAKEN);
        player.setCharacter(character);
        return save(room);
    }

    @Override
    public synchronized RoomResponse toggleReady(String code, UUID playerid) {
        Room room = findOpenRoom(code);
        RoomPlayer player = findPlayer(room, playerid);
        check(room.getStatus() == RoomStatus.WAITING, ErrorMessage.ALREADY_STARTED);
        check(!player.getCharacter().isEmpty(), ErrorMessage.CHARACTER_REQUIRED);
        player.setReady(!player.isReady());
        return save(room);
    }

    @Override
    public synchronized RoomResponse startGame(String code, UUID playerid) {
        Room room = findOpenRoom(code);
        RoomPlayer player = findPlayer(room, playerid);
        RoomPlayer guest = room.getPlayerO();
        check(player == room.getPlayerX(), ErrorMessage.HOST_ONLY);
        check(room.getStatus() == RoomStatus.WAITING, ErrorMessage.ALREADY_STARTED);
        check(player.isReady() && guest != null && guest.isReady(), ErrorMessage.PLAYERS_NOT_READY);
        room.setStatus(RoomStatus.PLAYING);
        room.setGameid(UUID.randomUUID());
        return save(room);
    }

    /** Clears the board by starting a new game. The round and the first player stay the same. */
    @Override
    public synchronized RoomResponse restartRound(String code, UUID playerid) {
        Room room = findOpenRoom(code);
        findPlayer(room, playerid);
        check(room.getStatus() == RoomStatus.PLAYING, ErrorMessage.NOT_STARTED);
        check(findResult(room) == GameResult.UNFINISHED, ErrorMessage.ROUND_FINISHED);
        room.setGameid(UUID.randomUUID());
        return save(room);
    }

    /** The next round starts when both players ask for it. */
    @Override
    public synchronized RoomResponse requestRematch(String code, UUID playerid) {
        Room room = findOpenRoom(code);
        RoomPlayer player = findPlayer(room, playerid);
        check(room.getStatus() == RoomStatus.PLAYING, ErrorMessage.NOT_STARTED);
        check(findResult(room) != GameResult.UNFINISHED, ErrorMessage.ROUND_NOT_FINISHED);
        player.setRematch(true);
        if (findOpponent(room, player).isRematch()) {
            startNextRound(room);
        }
        return save(room);
    }

    /** The player's page was closed or refreshed. */
    @Override
    public synchronized RoomResponse markAway(String code, UUID playerid) {
        Room room = findOpenRoom(code);
        findPlayer(room, playerid).setAwaySince(System.currentTimeMillis());
        return save(room);
    }

    @Override
    public synchronized RoomResponse markBack(String code, UUID playerid) {
        Room room = findOpenRoom(code);
        findPlayer(room, playerid).setAwaySince(0);
        return save(room);
    }

    @Override
    public synchronized RoomResponse leaveRoom(String code, UUID playerid) {
        Room room = findOpenRoom(code);
        removePlayer(room, findPlayer(room, playerid));
        return save(room);
    }

    private void startNextRound(Room room) {
        addScore(room, findResult(room));
        room.setRound(room.getRound() + 1);
        room.setStarter(room.getStarter().opposite());
        room.setGameid(UUID.randomUUID());
        room.getPlayerX().setRematch(false);
        room.getPlayerO().setRematch(false);
    }

    private void addScore(Room room, GameResult result) {
        switch (result) {
            case X_WON -> room.setScoreX(room.getScoreX() + 1);
            case O_WON -> room.setScoreO(room.getScoreO() + 1);
            default -> room.setDraws(room.getDraws() + 1);
        }
    }

    /** A guest who leaves the lobby opens the seat again. Anyone else who leaves closes the room. */
    private void removePlayer(Room room, RoomPlayer player) {
        if (player == room.getPlayerO() && room.getStatus() == RoomStatus.WAITING) {
            room.setPlayerO(null);
        } else {
            room.setStatus(RoomStatus.CLOSED);
            room.setLeftBy(player.getName());
        }
    }

    /** Removes a player who didn't come back in time. */
    private void removeAwayPlayers(Room room) {
        for (RoomPlayer player : new RoomPlayer[]{room.getPlayerX(), room.getPlayerO()}) {
            if (room.getStatus() != RoomStatus.CLOSED && isGone(player)) {
                removePlayer(room, player);
                roomRepository.save(room);
            }
        }
    }

    private boolean isGone(RoomPlayer player) {
        return player != null && player.getAwaySince() > 0
                && System.currentTimeMillis() - player.getAwaySince() >= AWAY_LIMIT_MS;
    }

    private Room findRoom(String code) {
        if (!code.matches(CODE_FORMAT)) {
            throw new RecordNotFoundException(ErrorMessage.ROOM_NOT_FOUND.format());
        }
        Room room = roomRepository.findByCode(code)
                .orElseThrow(() -> new RecordNotFoundException(ErrorMessage.ROOM_NOT_FOUND.format()));
        removeAwayPlayers(room);
        return room;
    }

    private Room findOpenRoom(String code) {
        Room room = findRoom(code);
        if (room.getStatus() == RoomStatus.CLOSED) {
            throw new RecordNotFoundException(ErrorMessage.ROOM_NOT_FOUND.format());
        }
        return room;
    }

    private RoomPlayer findPlayer(Room room, UUID playerid) {
        if (playerid.equals(room.getPlayerX().getPlayerid())) {
            return room.getPlayerX();
        }
        check(room.getPlayerO() != null && playerid.equals(room.getPlayerO().getPlayerid()), ErrorMessage.NOT_IN_ROOM);
        return room.getPlayerO();
    }

    private RoomPlayer findOpponent(Room room, RoomPlayer player) {
        return player == room.getPlayerX() ? room.getPlayerO() : room.getPlayerX();
    }

    /** In the lobby there is no game yet, so there are no moves. */
    private List<Move> findMoves(Room room) {
        return room.getGameid() == null ? List.of() : gameRepository.findMoves(room.getGameid());
    }

    private GameResult findResult(Room room) {
        return gameRules.findResult(findMoves(room));
    }

    /** The same name always gets the same ID, so "Ana" and "ana" are one player. */
    private RoomPlayer createPlayer(String playerName) {
        String name = playerName.trim();
        byte[] text = name.toLowerCase(Locale.ROOT).getBytes(StandardCharsets.UTF_8);
        return new RoomPlayer(UUID.nameUUIDFromBytes(text), name);
    }

    /** Tries again if the code is already used. */
    private String createCode() {
        StringBuilder code = new StringBuilder();
        for (int i = 0; i < CODE_LENGTH; i++) {
            code.append(CODE_CHARACTERS.charAt(random.nextInt(CODE_CHARACTERS.length())));
        }
        boolean used = roomRepository.findByCode(code.toString()).isPresent();
        return used ? createCode() : code.toString();
    }

    private RoomResponse save(Room room) {
        roomRepository.save(room);
        return roomMapper.toResponse(room, findMoves(room), ResponseMessage.RECORD_SAVED);
    }

    private void check(boolean allowed, ErrorMessage message) {
        if (!allowed) {
            throw new InvalidRequestException(message.format());
        }
    }
}
