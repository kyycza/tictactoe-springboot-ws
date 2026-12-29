package com.svi.training.tictactoe.controller;

import com.svi.training.tictactoe.dto.request.SaveMoveRequest;
import com.svi.training.tictactoe.dto.response.GameResponse;
import com.svi.training.tictactoe.dto.response.ListResponse;
import com.svi.training.tictactoe.dto.response.MessageResponse;
import com.svi.training.tictactoe.dto.response.MoveResponse;
import com.svi.training.tictactoe.dto.response.PageResponse;
import com.svi.training.tictactoe.service.GameService;
import com.svi.training.tictactoe.service.MoveService;
import com.svi.training.tictactoe.util.ResponseUtil;
import com.svi.training.tictactoe.validation.PageNumber;
import com.svi.training.tictactoe.validation.PageSize;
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
    private final MoveService moveService;

    public GameController(GameService gameService, MoveService moveService) {
        this.gameService = gameService;
        this.moveService = moveService;
    }

    @PostMapping("/save")
    public ResponseEntity<MessageResponse> saveMove(@Valid @RequestBody SaveMoveRequest request) {
        return ResponseEntity.ok(moveService.saveMove(request));
    }

    @GetMapping
    public ResponseEntity<PageResponse<GameResponse>> getGames(@PageNumber @RequestParam(defaultValue = "0") int page,
                                                               @PageSize @RequestParam(defaultValue = "10") int size) {
        return ResponseUtil.okOrNoContent(gameService.getGames(page, size));
    }

    @GetMapping("/{gameid}")
    public ResponseEntity<ListResponse<MoveResponse>> getMoves(@PathVariable UUID gameid) {
        return ResponseEntity.ok(gameService.getMoves(gameid));
    }
}