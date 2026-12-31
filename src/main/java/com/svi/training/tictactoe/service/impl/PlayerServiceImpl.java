package com.svi.training.tictactoe.service.impl;

import com.svi.training.tictactoe.dto.response.game.GameResponse;
import com.svi.training.tictactoe.dto.response.common.PageResponse;
import com.svi.training.tictactoe.dto.response.player.PlayerResponse;
import com.svi.training.tictactoe.constant.ErrorMessage;
import com.svi.training.tictactoe.exception.RecordNotFoundException;
import com.svi.training.tictactoe.mapper.GameMapper;
import com.svi.training.tictactoe.mapper.PageMapper;
import com.svi.training.tictactoe.mapper.PlayerMapper;
import com.svi.training.tictactoe.model.Move;
import com.svi.training.tictactoe.repository.GameRepository;
import com.svi.training.tictactoe.repository.PlayerRepository;
import com.svi.training.tictactoe.service.PlayerService;
import org.springframework.stereotype.Service;

import java.util.Collection;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Service
public class PlayerServiceImpl implements PlayerService {

    private final PlayerRepository playerRepository;
    private final GameRepository gameRepository;
    private final GameMapper gameMapper;
    private final PlayerMapper playerMapper;
    private final PageMapper pageMapper;

    public PlayerServiceImpl(PlayerRepository playerRepository,
                             GameRepository gameRepository,
                             GameMapper gameMapper,
                             PlayerMapper playerMapper,
                             PageMapper pageMapper) {
        this.playerRepository = playerRepository;
        this.gameRepository = gameRepository;
        this.gameMapper = gameMapper;
        this.playerMapper = playerMapper;
        this.pageMapper = pageMapper;
    }

    @Override
    public PageResponse<PlayerResponse> getPlayers(int page, int size) {
        List<PlayerResponse> players = findLatestMoves().stream()
                .sorted(Comparator.comparing(Move::datesave).reversed())
                .map(playerMapper::toResponse)
                .toList();
        return pageMapper.toPage(players, page, size);
    }

    @Override
    public PageResponse<GameResponse> getPlayerGames(UUID playerid, int page, int size) {
        List<UUID> gameIds = playerRepository.findGameIds(playerid);
        if (gameIds.isEmpty()) {
            throw new RecordNotFoundException(ErrorMessage.PLAYER_NOT_FOUND.format());
        }
        List<GameResponse> games = gameIds.reversed().stream()
                .map(gameMapper::toResponse)
                .toList();
        return pageMapper.toPage(games, page, size);
    }

    private Collection<Move> findLatestMoves() {
        Map<UUID, Move> latestMoves = new LinkedHashMap<>();
        for (UUID gameid : gameRepository.findAllIds()) {
            for (Move move : gameRepository.findMoves(gameid)) {
                Move latest = latestMoves.get(move.playerid());
                if (latest == null || move.datesave().compareTo(latest.datesave()) > 0) {
                    latestMoves.put(move.playerid(), move);
                }
            }
        }
        return latestMoves.values();
    }
}
