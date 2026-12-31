package com.svi.training.tictactoe.rules;

import com.svi.training.tictactoe.constant.ErrorMessage;
import com.svi.training.tictactoe.enums.GameResult;
import com.svi.training.tictactoe.enums.RoomStatus;
import com.svi.training.tictactoe.enums.Symbol;
import com.svi.training.tictactoe.exception.InvalidMoveException;
import com.svi.training.tictactoe.exception.InvalidRequestException;
import com.svi.training.tictactoe.model.Move;
import com.svi.training.tictactoe.model.Room;
import com.svi.training.tictactoe.model.RoomPlayer;
import org.springframework.stereotype.Component;

import java.util.Arrays;
import java.util.List;
import java.util.UUID;

@Component
public class RoomRules {

    private static final long AWAY_LIMIT_MS = 10_000;

    private final GameRules gameRules;

    public RoomRules(GameRules gameRules) {
        this.gameRules = gameRules;
    }

    public void join(Room room, RoomPlayer guest) {
        check(!guest.getPlayerid().equals(room.getPlayerX().getPlayerid()), ErrorMessage.NAME_TAKEN);
        check(room.getPlayerO() == null, ErrorMessage.ROOM_FULL);
        room.setPlayerO(guest);
    }

    public void pickCharacter(Room room, UUID playerid, String character) {
        RoomPlayer player = findPlayer(room, playerid);
        RoomPlayer opponent = findOpponent(room, player);
        check(room.getStatus() == RoomStatus.WAITING, ErrorMessage.ALREADY_STARTED);
        check(!player.isReady(), ErrorMessage.CHARACTER_LOCKED);
        check(opponent == null || !character.equals(opponent.getCharacter()), ErrorMessage.CHARACTER_TAKEN);
        player.setCharacter(character);
    }

    public void toggleReady(Room room, UUID playerid) {
        RoomPlayer player = findPlayer(room, playerid);
        check(room.getStatus() == RoomStatus.WAITING, ErrorMessage.ALREADY_STARTED);
        check(!player.getCharacter().isEmpty(), ErrorMessage.CHARACTER_REQUIRED);
        player.setReady(!player.isReady());
    }

    public void start(Room room, UUID playerid) {
        RoomPlayer player = findPlayer(room, playerid);
        RoomPlayer guest = room.getPlayerO();
        check(player == room.getPlayerX(), ErrorMessage.HOST_ONLY);
        check(room.getStatus() == RoomStatus.WAITING, ErrorMessage.ALREADY_STARTED);
        check(player.isReady() && guest != null && guest.isReady(), ErrorMessage.PLAYERS_NOT_READY);
        room.setStatus(RoomStatus.PLAYING);
        room.setGameid(UUID.randomUUID());
    }

    public void checkMove(Room room, Move move, List<Move> savedMoves) {
        if (room.getStatus() != RoomStatus.PLAYING) {
            throw new InvalidMoveException(ErrorMessage.GAME_FINISHED.format());
        }
        RoomPlayer player = move.symbol() == Symbol.X ? room.getPlayerX() : room.getPlayerO();
        if (!move.playerid().equals(player.getPlayerid())) {
            throw new InvalidMoveException(ErrorMessage.SYMBOL_TAKEN.format(move.symbol()));
        }
        if (move.symbol() != gameRules.findTurn(savedMoves, room.getStarter())) {
            throw new InvalidMoveException(ErrorMessage.NOT_YOUR_TURN.format(move.symbol()));
        }
    }

    public void restart(Room room, UUID playerid, List<Move> moves) {
        findPlayer(room, playerid);
        check(room.getStatus() == RoomStatus.PLAYING, ErrorMessage.NOT_STARTED);
        check(gameRules.findResult(moves) == GameResult.UNFINISHED, ErrorMessage.ROUND_FINISHED);
        room.setGameid(UUID.randomUUID());
    }

    public void requestRematch(Room room, UUID playerid, List<Move> moves) {
        RoomPlayer player = findPlayer(room, playerid);
        GameResult result = gameRules.findResult(moves);
        check(room.getStatus() == RoomStatus.PLAYING, ErrorMessage.NOT_STARTED);
        check(result != GameResult.UNFINISHED, ErrorMessage.ROUND_NOT_FINISHED);
        player.setRematch(true);
        if (findOpponent(room, player).isRematch()) {
            startNextRound(room, result);
        }
    }

    public void markAway(Room room, UUID playerid) {
        findPlayer(room, playerid).setAwaySince(System.currentTimeMillis());
    }

    public void markBack(Room room, UUID playerid) {
        findPlayer(room, playerid).setAwaySince(0);
    }

    public void leave(Room room, UUID playerid) {
        removePlayer(room, findPlayer(room, playerid));
    }

    public boolean removeAwayPlayers(Room room) {
        boolean isRemoved = false;
        for (RoomPlayer player : Arrays.asList(room.getPlayerX(), room.getPlayerO())) {
            if (room.getStatus() != RoomStatus.CLOSED && isGone(player)) {
                removePlayer(room, player);
                isRemoved = true;
            }
        }
        return isRemoved;
    }

    private void startNextRound(Room room, GameResult result) {
        addScore(room, result);
        room.setRound(room.getRound() + 1);
        room.setStarter(room.getStarter().opposite());
        room.setGameid(UUID.randomUUID());
        room.getPlayerX().setRematch(false);
        room.getPlayerO().setRematch(false);
    }

    private void addScore(Room room, GameResult result) {
        switch (result) {
            case X_WON -> room.setScoreX(room.getScoreX() + 1);
            case O_WON -> room.setScoreO(room.getScoreO() + 1);
            default -> room.setDraws(room.getDraws() + 1);
        }
    }

    private void removePlayer(Room room, RoomPlayer player) {
        if (player == room.getPlayerO() && room.getStatus() == RoomStatus.WAITING) {
            room.setPlayerO(null);
        } else {
            room.setStatus(RoomStatus.CLOSED);
            room.setLeftBy(player.getName());
        }
    }

    private boolean isGone(RoomPlayer player) {
        return player != null && player.getAwaySince() > 0
                && System.currentTimeMillis() - player.getAwaySince() >= AWAY_LIMIT_MS;
    }

    private RoomPlayer findPlayer(Room room, UUID playerid) {
        if (playerid.equals(room.getPlayerX().getPlayerid())) {
            return room.getPlayerX();
        }
        check(room.getPlayerO() != null && playerid.equals(room.getPlayerO().getPlayerid()), ErrorMessage.NOT_IN_ROOM);
        return room.getPlayerO();
    }

    private RoomPlayer findOpponent(Room room, RoomPlayer player) {
        return player == room.getPlayerX() ? room.getPlayerO() : room.getPlayerX();
    }

    private void check(boolean allowed, ErrorMessage message) {
        if (!allowed) {
            throw new InvalidRequestException(message.format());
        }
    }
}
