package com.svi.training.tictactoe.model;

import com.svi.training.tictactoe.enums.RoomStatus;
import com.svi.training.tictactoe.enums.Symbol;

import java.util.UUID;

/**
 * One room. The board is not saved here: it comes from the moves of the current game.
 */
public class Room {

    private final String code;
    private RoomStatus status = RoomStatus.WAITING;
    private UUID gameid;                    // the current game, or null in the lobby
    private int round = 1;
    private Symbol starter = Symbol.X;      // who moves first this round
    private int scoreX;
    private int scoreO;
    private int draws;
    private String leftBy = "";             // who closed the room
    private final RoomPlayer playerX;       // the host
    private RoomPlayer playerO;             // the guest, or null if the seat is open

    public Room(String code, RoomPlayer host) {
        this.code = code;
        this.playerX = host;
    }

    public String getCode() {
        return code;
    }

    public RoomStatus getStatus() {
        return status;
    }

    public void setStatus(RoomStatus status) {
        this.status = status;
    }

    public UUID getGameid() {
        return gameid;
    }

    public void setGameid(UUID gameid) {
        this.gameid = gameid;
    }

    public int getRound() {
        return round;
    }

    public void setRound(int round) {
        this.round = round;
    }

    public Symbol getStarter() {
        return starter;
    }

    public void setStarter(Symbol starter) {
        this.starter = starter;
    }

    public int getScoreX() {
        return scoreX;
    }

    public void setScoreX(int scoreX) {
        this.scoreX = scoreX;
    }

    public int getScoreO() {
        return scoreO;
    }

    public void setScoreO(int scoreO) {
        this.scoreO = scoreO;
    }

    public int getDraws() {
        return draws;
    }

    public void setDraws(int draws) {
        this.draws = draws;
    }

    public String getLeftBy() {
        return leftBy;
    }

    public void setLeftBy(String leftBy) {
        this.leftBy = leftBy;
    }

    public RoomPlayer getPlayerX() {
        return playerX;
    }

    public RoomPlayer getPlayerO() {
        return playerO;
    }

    public void setPlayerO(RoomPlayer playerO) {
        this.playerO = playerO;
    }
}
