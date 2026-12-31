package com.svi.training.tictactoe.service.impl;

import com.svi.training.tictactoe.dto.response.common.PageResponse;
import com.svi.training.tictactoe.dto.response.room.RoomResponse;
import com.svi.training.tictactoe.dto.response.room.RoomSummaryResponse;
import com.svi.training.tictactoe.constant.ErrorMessage;
import com.svi.training.tictactoe.constant.ResponseMessage;
import com.svi.training.tictactoe.enums.RoomStatus;
import com.svi.training.tictactoe.event.RoomChangedEvent;
import com.svi.training.tictactoe.exception.RecordNotFoundException;
import com.svi.training.tictactoe.mapper.PageMapper;
import com.svi.training.tictactoe.mapper.RoomMapper;
import com.svi.training.tictactoe.model.Move;
import com.svi.training.tictactoe.model.Room;
import com.svi.training.tictactoe.repository.GameRepository;
import com.svi.training.tictactoe.repository.RoomRepository;
import com.svi.training.tictactoe.rules.RoomRules;
import com.svi.training.tictactoe.service.RoomService;
import com.svi.training.tictactoe.util.RoomCodeUtil;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
public class RoomServiceImpl implements RoomService {

    private static final Logger log = LoggerFactory.getLogger(RoomServiceImpl.class);

    private final RoomRepository roomRepository;
    private final GameRepository gameRepository;
    private final RoomRules roomRules;
    private final RoomMapper roomMapper;
    private final PageMapper pageMapper;
    private final ApplicationEventPublisher eventPublisher;

    public RoomServiceImpl(RoomRepository roomRepository,
                           GameRepository gameRepository,
                           RoomRules roomRules,
                           RoomMapper roomMapper,
                           PageMapper pageMapper,
                           ApplicationEventPublisher eventPublisher) {
        this.roomRepository = roomRepository;
        this.gameRepository = gameRepository;
        this.roomRules = roomRules;
        this.roomMapper = roomMapper;
        this.pageMapper = pageMapper;
        this.eventPublisher = eventPublisher;
    }

    @Override
    public synchronized RoomResponse createRoom(String playerName) {
        Room room = new Room(createCode(), roomMapper.toPlayer(playerName));
        log.info("Room created code={}", room.getCode());
        return save(room);
    }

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

    @Override
    public synchronized RoomResponse getRoom(String code) {
        Room room = findRoom(code);
        return roomMapper.toResponse(room, findMoves(room), ResponseMessage.RECORDS_FOUND);
    }

    @Override
    public synchronized RoomResponse joinRoom(String code, String playerName) {
        Room room = findOpenRoom(code);
        roomRules.join(room, roomMapper.toPlayer(playerName));
        log.info("Player joined code={}", code);
        return save(room);
    }

    @Override
    public synchronized RoomResponse pickCharacter(String code, UUID playerid, String character) {
        Room room = findOpenRoom(code);
        roomRules.pickCharacter(room, playerid, character);
        return save(room);
    }

    @Override
    public synchronized RoomResponse toggleReady(String code, UUID playerid) {
        Room room = findOpenRoom(code);
        roomRules.toggleReady(room, playerid);
        return save(room);
    }

    @Override
    public synchronized RoomResponse startGame(String code, UUID playerid) {
        Room room = findOpenRoom(code);
        roomRules.start(room, playerid);
        log.info("Game started code={}", code);
        return save(room);
    }

    @Override
    public synchronized RoomResponse restartRound(String code, UUID playerid) {
        Room room = findOpenRoom(code);
        roomRules.restart(room, playerid, findMoves(room));
        log.info("Round restarted code={}", code);
        return save(room);
    }

    @Override
    public synchronized RoomResponse requestRematch(String code, UUID playerid) {
        Room room = findOpenRoom(code);
        roomRules.requestRematch(room, playerid, findMoves(room));
        log.info("Rematch requested code={}", code);
        return save(room);
    }

    @Override
    public synchronized RoomResponse markAway(String code, UUID playerid) {
        Room room = findOpenRoom(code);
        roomRules.markAway(room, playerid);
        return save(room);
    }

    @Override
    public synchronized RoomResponse markBack(String code, UUID playerid) {
        Room room = findOpenRoom(code);
        roomRules.markBack(room, playerid);
        return save(room);
    }

    @Override
    public synchronized RoomResponse leaveRoom(String code, UUID playerid) {
        Room room = findOpenRoom(code);
        roomRules.leave(room, playerid);
        log.info("Player left code={}", code);
        return save(room);
    }

    @Override
    public synchronized void checkMove(Move move, List<Move> savedMoves) {
        findRoomByGame(move.gameid()).ifPresent(room -> roomRules.checkMove(room, move, savedMoves));
    }

    @Override
    public synchronized Optional<String> findCodeByGame(UUID gameid) {
        return findRoomByGame(gameid).map(Room::getCode);
    }

    private String createCode() {
        String code = RoomCodeUtil.generate();
        return roomRepository.findByCode(code).isPresent() ? createCode() : code;
    }

    private Room findRoom(String code) {
        if (!RoomCodeUtil.isValid(code)) {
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

    private Optional<Room> findRoomByGame(UUID gameid) {
        return roomRepository.findAll().stream()
                .filter(room -> gameid.equals(room.getGameid()))
                .findFirst();
    }

    private List<Move> findMoves(Room room) {
        return room.getGameid() == null ? List.of() : gameRepository.findMoves(room.getGameid());
    }

    private void removeAwayPlayers(Room room) {
        if (roomRules.removeAwayPlayers(room)) {
            log.info("Away player removed code={}", room.getCode());
            save(room);
        }
    }

    private RoomResponse save(Room room) {
        roomRepository.save(room);
        eventPublisher.publishEvent(new RoomChangedEvent(room.getCode()));
        return roomMapper.toResponse(room, findMoves(room), ResponseMessage.RECORD_SAVED);
    }
}
