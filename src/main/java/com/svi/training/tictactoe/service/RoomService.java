package com.svi.training.tictactoe.service;

import com.svi.training.tictactoe.dto.response.common.PageResponse;
import com.svi.training.tictactoe.dto.response.room.RoomResponse;
import com.svi.training.tictactoe.dto.response.room.RoomSummaryResponse;
import com.svi.training.tictactoe.model.Move;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface RoomService {

    RoomResponse createRoom(String playerName);

    PageResponse<RoomSummaryResponse> getRooms(int page, int size);

    RoomResponse getRoom(String code);

    RoomResponse joinRoom(String code, String playerName);

    RoomResponse pickCharacter(String code, UUID playerid, String character);

    RoomResponse toggleReady(String code, UUID playerid);

    RoomResponse startGame(String code, UUID playerid);

    RoomResponse restartRound(String code, UUID playerid);

    RoomResponse requestRematch(String code, UUID playerid);

    RoomResponse markAway(String code, UUID playerid);

    RoomResponse markBack(String code, UUID playerid);

    RoomResponse leaveRoom(String code, UUID playerid);

    void checkMove(Move move, List<Move> savedMoves);

    Optional<String> findCodeByGame(UUID gameid);
}
