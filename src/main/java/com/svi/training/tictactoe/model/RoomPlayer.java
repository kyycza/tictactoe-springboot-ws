package com.svi.training.tictactoe.model;

import java.util.UUID;

/**
 * A player inside a room.
 */
public class RoomPlayer {

    private final UUID playerid;
    private final String name;
    private String character = "";  // empty until the player picks one
    private boolean ready;
    private boolean rematch;        // pressed Play again
    private long awaySince;         // when the player's page closed, or 0 if they are here

    public RoomPlayer(UUID playerid, String name) {
        this.playerid = playerid;
        this.name = name;
    }

    public UUID getPlayerid() {
        return playerid;
    }

    public String getName() {
        return name;
    }

    public String getCharacter() {
        return character;
    }

    public void setCharacter(String character) {
        this.character = character;
    }

    public boolean isReady() {
        return ready;
    }

    public void setReady(boolean ready) {
        this.ready = ready;
    }

    public boolean isRematch() {
        return rematch;
    }

    public void setRematch(boolean rematch) {
        this.rematch = rematch;
    }

    public long getAwaySince() {
        return awaySince;
    }

    public void setAwaySince(long awaySince) {
        this.awaySince = awaySince;
    }
}
