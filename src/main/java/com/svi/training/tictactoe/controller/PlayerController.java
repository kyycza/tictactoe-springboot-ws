package com.svi.training.tictactoe.controller;

import com.svi.training.tictactoe.dto.response.GameResponse;
import com.svi.training.tictactoe.dto.response.PageResponse;
import com.svi.training.tictactoe.dto.response.PlayerResponse;
import com.svi.training.tictactoe.service.PlayerService;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@RestController
@RequestMapping("/api/v1/players")
public class PlayerController {

    private final PlayerService playerService;

    public PlayerController(PlayerService playerService) {
        this.playerService = playerService;
    }

    @GetMapping
    public ResponseEntity<PageResponse<PlayerResponse>> getPlayers(
            @RequestParam(defaultValue = "0")
            @Min(value = 0, message = "page cannot be negative.") int page,
            @RequestParam(defaultValue = "10")
            @Min(value = 1, message = "size must be from 1 to 50.")
            @Max(value = 50, message = "size must be from 1 to 50.") int size) {
        PageResponse<PlayerResponse> response = playerService.getPlayers(page, size);
        if (response.list().isEmpty()) {
            return ResponseEntity.noContent().build();
        }
        return ResponseEntity.ok(response);
    }

    @GetMapping("/{playerid}/games")
    public ResponseEntity<PageResponse<GameResponse>> getPlayerGames(
            @PathVariable UUID playerid,
            @RequestParam(defaultValue = "0")
            @Min(value = 0, message = "page cannot be negative.") int page,
            @RequestParam(defaultValue = "10")
            @Min(value = 1, message = "size must be from 1 to 50.")
            @Max(value = 50, message = "size must be from 1 to 50.") int size) {
        PageResponse<GameResponse> response = playerService.getPlayerGames(playerid, page, size);
        if (response.list().isEmpty()) {
            return ResponseEntity.noContent().build();
        }
        return ResponseEntity.ok(response);
    }
}