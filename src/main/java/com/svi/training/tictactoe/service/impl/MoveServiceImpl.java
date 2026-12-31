package com.svi.training.tictactoe.service.impl;

import com.svi.training.tictactoe.dto.request.game.SaveMoveRequest;
import com.svi.training.tictactoe.dto.response.common.MessageResponse;
import com.svi.training.tictactoe.constant.ErrorMessage;
import com.svi.training.tictactoe.constant.ResponseMessage;
import com.svi.training.tictactoe.event.MoveSavedEvent;
import com.svi.training.tictactoe.exception.InvalidMoveException;
import com.svi.training.tictactoe.mapper.MoveMapper;
import com.svi.training.tictactoe.model.Move;
import com.svi.training.tictactoe.repository.GameRepository;
import com.svi.training.tictactoe.repository.PlayerRepository;
import com.svi.training.tictactoe.rules.GameRules;
import com.svi.training.tictactoe.service.MoveService;
import com.svi.training.tictactoe.service.RoomService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.ResolverStyle;
import java.util.List;

@Service
public class MoveServiceImpl implements MoveService {

    private static final Logger log = LoggerFactory.getLogger(MoveServiceImpl.class);
    private static final DateTimeFormatter DATE_FORMAT = DateTimeFormatter
            .ofPattern("uuuu-MM-dd HH:mm:ss")
            .withResolverStyle(ResolverStyle.STRICT);

    private final GameRepository gameRepository;
    private final PlayerRepository playerRepository;
    private final GameRules gameRules;
    private final RoomService roomService;
    private final MoveMapper moveMapper;
    private final ApplicationEventPublisher eventPublisher;

    public MoveServiceImpl(GameRepository gameRepository,
                           PlayerRepository playerRepository,
                           GameRules gameRules,
                           RoomService roomService,
                           MoveMapper moveMapper,
                           ApplicationEventPublisher eventPublisher) {
        this.gameRepository = gameRepository;
        this.playerRepository = playerRepository;
        this.gameRules = gameRules;
        this.roomService = roomService;
        this.moveMapper = moveMapper;
        this.eventPublisher = eventPublisher;
    }

    @Override
    public synchronized MessageResponse saveMove(SaveMoveRequest request) {
        checkDate(request.datesave());
        Move move = moveMapper.toModel(request);
        List<Move> savedMoves = gameRepository.findMoves(move.gameid());
        gameRules.checkMove(move, savedMoves);
        roomService.checkMove(move, savedMoves);

        gameRepository.saveMove(move);
        playerRepository.addGame(move.playerid(), move.gameid());
        log.info("Move saved gameid={} symbol={} location={}", move.gameid(), move.symbol(), move.location());
        eventPublisher.publishEvent(new MoveSavedEvent(move.gameid()));
        return new MessageResponse(ResponseMessage.RECORD_SAVED.getText());
    }

    private void checkDate(String datesave) {
        try {
            LocalDateTime.parse(datesave, DATE_FORMAT);
        } catch (DateTimeParseException e) {
            throw new InvalidMoveException(ErrorMessage.INVALID_DATE.format());
        }
    }
}
