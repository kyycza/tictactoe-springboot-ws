package com.svi.training.tictactoe.service.impl;

import com.svi.training.tictactoe.dto.request.SaveMoveRequest;
import com.svi.training.tictactoe.dto.response.GameResponse;
import com.svi.training.tictactoe.dto.response.ListResponse;
import com.svi.training.tictactoe.dto.response.MessageResponse;
import com.svi.training.tictactoe.dto.response.MoveResponse;
import com.svi.training.tictactoe.dto.response.PageResponse;
import com.svi.training.tictactoe.enums.ErrorMessage;
import com.svi.training.tictactoe.enums.ResponseMessage;
import com.svi.training.tictactoe.exception.InvalidMoveException;
import com.svi.training.tictactoe.exception.RecordNotFoundException;
import com.svi.training.tictactoe.mapper.MoveMapper;
import com.svi.training.tictactoe.mapper.PageMapper;
import com.svi.training.tictactoe.mapper.GameMapper;
import com.svi.training.tictactoe.model.Move;
import com.svi.training.tictactoe.repository.GameRepository;
import com.svi.training.tictactoe.repository.PlayerRepository;
import com.svi.training.tictactoe.rules.GameRules;
import com.svi.training.tictactoe.service.GameService;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.ResolverStyle;
import java.util.Comparator;
import java.util.List;
import java.util.UUID;

@Service
public class GameServiceImpl implements GameService {

    private static final DateTimeFormatter DATE_FORMAT = DateTimeFormatter
            .ofPattern("uuuu-MM-dd HH:mm:ss")
            .withResolverStyle(ResolverStyle.STRICT);

    private final GameRepository gameRepository;
    private final PlayerRepository playerRepository;
    private final GameRules gameRules;
    private final GameMapper gameMapper;
    private final MoveMapper moveMapper;
    private final PageMapper pageMapper;

    public GameServiceImpl(GameRepository gameRepository,
                           PlayerRepository playerRepository,
                           GameRules gameRules,
                           GameMapper gameMapper,
                           MoveMapper moveMapper,
                           PageMapper pageMapper) {
        this.gameRepository = gameRepository;
        this.playerRepository = playerRepository;
        this.gameRules = gameRules;
        this.gameMapper = gameMapper;
        this.moveMapper = moveMapper;
        this.pageMapper = pageMapper;
    }

    @Override
    public synchronized MessageResponse saveMove(SaveMoveRequest request) {
        checkDate(request.datesave());
        Move move = moveMapper.toModel(request);
        gameRules.checkMove(move, gameRepository.findMoves(move.gameid()));

        gameRepository.saveMove(move);
        playerRepository.addGame(move.playerid(), move.gameid());
        return new MessageResponse(ResponseMessage.RECORD_SAVED.getText());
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

    private void checkDate(String datesave) {
        try {
            LocalDateTime.parse(datesave, DATE_FORMAT);
        } catch (DateTimeParseException e) {
            throw new InvalidMoveException(ErrorMessage.INVALID_DATE.format());
        }
    }
}