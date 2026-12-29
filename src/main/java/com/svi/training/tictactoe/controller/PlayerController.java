package com.svi.training.tictactoe.controller;

import com.svi.training.tictactoe.dto.response.GameResponse;
import com.svi.training.tictactoe.dto.response.PageResponse;
import com.svi.training.tictactoe.dto.response.PlayerResponse;
import com.svi.training.tictactoe.service.PlayerService;
import com.svi.training.tictactoe.util.ResponseUtil;
import com.svi.training.tictactoe.validation.PageNumber;
import com.svi.training.tictactoe.validation.PageSize;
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
    public ResponseEntity<PageResponse<PlayerResponse>> getPlayers(@PageNumber @RequestParam(defaultValue = "0") int page,
                                                                   @PageSize @RequestParam(defaultValue = "10") int size) {
        return ResponseUtil.okOrNoContent(playerService.getPlayers(page, size));
    }

    @GetMapping("/{playerid}/games")
    public ResponseEntity<PageResponse<GameResponse>> getPlayerGames(@PathVariable UUID playerid,
                                                                     @PageNumber @RequestParam(defaultValue = "0") int page,
                                                                     @PageSize @RequestParam(defaultValue = "10") int size) {
        return ResponseUtil.okOrNoContent(playerService.getPlayerGames(playerid, page, size));
    }
}