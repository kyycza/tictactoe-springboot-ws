package com.svi.training.tictactoe.mapper;

import com.svi.training.tictactoe.dto.response.room.RoomPlayerResponse;
import com.svi.training.tictactoe.dto.response.room.RoomResponse;
import com.svi.training.tictactoe.dto.response.room.RoomSummaryResponse;
import com.svi.training.tictactoe.enums.GameResult;
import com.svi.training.tictactoe.constant.ResponseMessage;
import com.svi.training.tictactoe.enums.Symbol;
import com.svi.training.tictactoe.model.Move;
import com.svi.training.tictactoe.model.Room;
import com.svi.training.tictactoe.model.RoomPlayer;
import com.svi.training.tictactoe.rules.GameRules;
import org.springframework.stereotype.Component;

import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.UUID;

@Component
public class RoomMapper {

    private final GameRules gameRules;

    public RoomMapper(GameRules gameRules) {
        this.gameRules = gameRules;
    }

    public RoomResponse toResponse(Room room, List<Move> moves, ResponseMessage message) {
        GameResult result = gameRules.findResult(moves);
        return new RoomResponse(
                room.getCode(),
                room.getStatus().name(),
                toPlayerResponse(room.getPlayerX()),
                toPlayerResponse(room.getPlayerO()),
                room.getGameid(),
                room.getRound(),
                toCells(gameRules.findBoard(moves)),
                gameRules.findTurn(moves, room.getStarter()).name(),
                result.name(),
                gameRules.findWinLine(moves),
                room.getScoreX() + countIf(result == GameResult.X_WON),
                room.getScoreO() + countIf(result == GameResult.O_WON),
                room.getDraws() + countIf(result == GameResult.DRAW),
                room.getLeftBy(),
                message.getText());
    }

    public RoomSummaryResponse toSummary(Room room) {
        int playerCount = room.getPlayerO() == null ? 1 : 2;
        return new RoomSummaryResponse(room.getCode(), room.getStatus().name(),
                room.getPlayerX().getName(), playerCount);
    }

    public RoomPlayer toPlayer(String playerName) {
        String name = playerName.trim();
        byte[] text = name.toLowerCase(Locale.ROOT).getBytes(StandardCharsets.UTF_8);
        return new RoomPlayer(UUID.nameUUIDFromBytes(text), name);
    }

    private RoomPlayerResponse toPlayerResponse(RoomPlayer player) {
        if (player == null) {
            return null;
        }
        return new RoomPlayerResponse(
                player.getPlayerid(),
                player.getName(),
                player.getCharacter(),
                player.isReady(),
                player.isRematch(),
                player.getAwaySince() > 0);
    }

    private List<String> toCells(Symbol[] board) {
        return Arrays.stream(board)
                .map(symbol -> symbol == null ? "" : symbol.name())
                .toList();
    }

    private int countIf(boolean condition) {
        return condition ? 1 : 0;
    }
}
