package com.svi.training.tictactoe.service.impl;

import com.svi.training.tictactoe.dto.response.game.GameResponse;
import com.svi.training.tictactoe.dto.response.common.ListResponse;
import com.svi.training.tictactoe.dto.response.game.MoveResponse;
import com.svi.training.tictactoe.dto.response.common.PageResponse;
import com.svi.training.tictactoe.constant.ErrorMessage;
import com.svi.training.tictactoe.constant.ResponseMessage;
import com.svi.training.tictactoe.exception.RecordNotFoundException;
import com.svi.training.tictactoe.mapper.GameMapper;
import com.svi.training.tictactoe.mapper.MoveMapper;
import com.svi.training.tictactoe.mapper.PageMapper;
import com.svi.training.tictactoe.model.Move;
import com.svi.training.tictactoe.repository.GameRepository;
import com.svi.training.tictactoe.service.GameService;
import org.springframework.stereotype.Service;

import java.util.Comparator;
import java.util.List;
import java.util.UUID;

@Service
public class GameServiceImpl implements GameService {

    private final GameRepository gameRepository;
    private final GameMapper gameMapper;
    private final MoveMapper moveMapper;
    private final PageMapper pageMapper;

    public GameServiceImpl(GameRepository gameRepository,
                           GameMapper gameMapper,
                           MoveMapper moveMapper,
                           PageMapper pageMapper) {
        this.gameRepository = gameRepository;
        this.gameMapper = gameMapper;
        this.moveMapper = moveMapper;
        this.pageMapper = pageMapper;
    }

    @Override
    public PageResponse<GameResponse> getGames(int page, int size) {
        List<GameResponse> games = gameRepository.findAllIds().stream()
                .map(gameMapper::toResponse)
                .toList();
        return pageMapper.toPage(games, page, size);
    }

    @Override
    public ListResponse<MoveResponse> getMoves(UUID gameid) {
        List<Move> moves = gameRepository.findMoves(gameid);
        if (moves.isEmpty()) {
            throw new RecordNotFoundException(ErrorMessage.GAME_NOT_FOUND.format());
        }
        List<MoveResponse> responses = moves.stream()
                .sorted(Comparator.comparing(Move::datesave))
                .map(moveMapper::toResponse)
                .toList();
        return new ListResponse<>(responses, ResponseMessage.RECORDS_FOUND.getText());
    }
}
