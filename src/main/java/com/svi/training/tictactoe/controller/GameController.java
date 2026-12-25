package com.svi.training.tictactoe.controller;

import com.svi.training.tictactoe.dto.request.SaveMoveRequest;
import com.svi.training.tictactoe.dto.response.GameResponse;
import com.svi.training.tictactoe.dto.response.ListResponse;
import com.svi.training.tictactoe.dto.response.MessageResponse;
import com.svi.training.tictactoe.dto.response.MoveResponse;
import com.svi.training.tictactoe.dto.response.PageResponse;
import com.svi.training.tictactoe.service.GameService;
import com.svi.training.tictactoe.util.ResponseUtil;
import jakarta.validation.Valid;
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
@RequestMapping("/api/v1/games")
public class GameController {

    private final GameService gameService;

    public GameController(GameService gameService) {
        this.gameService = gameService;
    }

    @PostMapping("/save")
    public ResponseEntity<MessageResponse> saveMove(@Valid @RequestBody SaveMoveRequest request) {
        return ResponseEntity.ok(gameService.saveMove(request));
    }

    @GetMapping
    public ResponseEntity<PageResponse<GameResponse>> getGames(@RequestParam(defaultValue = "0") int page,
                                                               @RequestParam(defaultValue = "10") int size) {
        return ResponseUtil.okOrNoContent(gameService.getGames(page, size));
    }

    @GetMapping("/{gameid}")
    public ResponseEntity<ListResponse<MoveResponse>> getMoves(@PathVariable UUID gameid) {
        return ResponseEntity.ok(gameService.getMoves(gameid));
    }
}