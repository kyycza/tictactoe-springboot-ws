package com.svi.training.tictactoe.controller;

import com.svi.training.tictactoe.dto.request.CharacterRequest;
import com.svi.training.tictactoe.dto.request.PlayerNameRequest;
import com.svi.training.tictactoe.dto.response.PageResponse;
import com.svi.training.tictactoe.dto.response.RoomResponse;
import com.svi.training.tictactoe.dto.response.RoomSummaryResponse;
import com.svi.training.tictactoe.service.RoomService;
import com.svi.training.tictactoe.util.ResponseUtil;
import com.svi.training.tictactoe.validation.PageNumber;
import com.svi.training.tictactoe.validation.PageSize;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@RestController
@RequestMapping("/api/v1/rooms")
public class RoomController {

    private final RoomService roomService;

    public RoomController(RoomService roomService) {
        this.roomService = roomService;
    }

    @PostMapping
    public ResponseEntity<RoomResponse> createRoom(@Valid @RequestBody PlayerNameRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(roomService.createRoom(request.playerName()));
    }

    @GetMapping
    public ResponseEntity<PageResponse<RoomSummaryResponse>> getRooms(@PageNumber @RequestParam(defaultValue = "0") int page,
                                                                      @PageSize @RequestParam(defaultValue = "10") int size) {
        return ResponseUtil.okOrNoContent(roomService.getRooms(page, size));
    }

    @GetMapping("/{code}")
    public ResponseEntity<RoomResponse> getRoom(@PathVariable String code) {
        return ResponseEntity.ok(roomService.getRoom(code));
    }

    @PostMapping("/{code}/join")
    public ResponseEntity<RoomResponse> joinRoom(@PathVariable String code,
                                                 @Valid @RequestBody PlayerNameRequest request) {
        return ResponseEntity.ok(roomService.joinRoom(code, request.playerName()));
    }

    @PostMapping("/{code}/players/{playerid}/character")
    public ResponseEntity<RoomResponse> pickCharacter(@PathVariable String code, @PathVariable UUID playerid,
                                                      @Valid @RequestBody CharacterRequest request) {
        return ResponseEntity.ok(roomService.pickCharacter(code, playerid, request.character()));
    }

    @PostMapping("/{code}/players/{playerid}/ready")
    public ResponseEntity<RoomResponse> toggleReady(@PathVariable String code, @PathVariable UUID playerid) {
        return ResponseEntity.ok(roomService.toggleReady(code, playerid));
    }

    @PostMapping("/{code}/players/{playerid}/start")
    public ResponseEntity<RoomResponse> startGame(@PathVariable String code, @PathVariable UUID playerid) {
        return ResponseEntity.ok(roomService.startGame(code, playerid));
    }

    @PostMapping("/{code}/players/{playerid}/restart")
    public ResponseEntity<RoomResponse> restartRound(@PathVariable String code, @PathVariable UUID playerid) {
        return ResponseEntity.ok(roomService.restartRound(code, playerid));
    }

    @PostMapping("/{code}/players/{playerid}/rematch")
    public ResponseEntity<RoomResponse> requestRematch(@PathVariable String code, @PathVariable UUID playerid) {
        return ResponseEntity.ok(roomService.requestRematch(code, playerid));
    }

    @PostMapping("/{code}/players/{playerid}/away")
    public ResponseEntity<RoomResponse> markAway(@PathVariable String code, @PathVariable UUID playerid) {
        return ResponseEntity.ok(roomService.markAway(code, playerid));
    }

    @PostMapping("/{code}/players/{playerid}/back")
    public ResponseEntity<RoomResponse> markBack(@PathVariable String code, @PathVariable UUID playerid) {
        return ResponseEntity.ok(roomService.markBack(code, playerid));
    }

    @PostMapping("/{code}/players/{playerid}/leave")
    public ResponseEntity<RoomResponse> leaveRoom(@PathVariable String code, @PathVariable UUID playerid) {
        return ResponseEntity.ok(roomService.leaveRoom(code, playerid));
    }
}
