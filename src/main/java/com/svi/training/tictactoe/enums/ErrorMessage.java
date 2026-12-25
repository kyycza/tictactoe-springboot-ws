package com.svi.training.tictactoe.enums;

/**
 * The "details" that explain what went wrong. They never show a UUID.
 */
public enum ErrorMessage {

    // Requests
    INVALID_BODY("The request body is missing, is not valid JSON, or has a field with the wrong type."),
    INVALID_PARAMETER("%s has an invalid value."),
    INVALID_PAGE("page cannot be negative."),
    INVALID_SIZE("size must be from 1 to 50."),

    // Game rules
    INVALID_DATE("datesave is not a real date."),
    GAME_FINISHED("The game is already finished."),
    LOCATION_TAKEN("Location already taken."),
    NOT_YOUR_TURN("It is not %s's turn."),
    SYMBOL_CHANGED("A player cannot change symbols during a game."),
    SYMBOL_TAKEN("Symbol %s already belongs to the other player."),

    // Rooms
    NAME_TAKEN("That name is already in the room. Please use another name."),
    ROOM_FULL("The room is already full."),
    NOT_IN_ROOM("The player is not in this room."),
    ALREADY_STARTED("The game has already started."),
    NOT_STARTED("The game has not started yet."),
    CHARACTER_TAKEN("The other player already picked that character."),
    CHARACTER_LOCKED("The player is ready, so the character cannot be changed."),
    CHARACTER_REQUIRED("Pick a character first."),
    HOST_ONLY("Only the host can start the game."),
    PLAYERS_NOT_READY("Both players must be ready."),
    ROUND_FINISHED("The round is already finished."),
    ROUND_NOT_FINISHED("The round is not finished yet."),

    // Records
    ROOM_NOT_FOUND("Room not found."),
    GAME_NOT_FOUND("Game not found."),
    PLAYER_NOT_FOUND("Player not found."),

    // Files (these only appear in the server log)
    READ_FAILED("Could not read %s."),
    WRITE_FAILED("Could not write %s."),
    INVALID_RECORD("%s has a line that is not valid.");

    private final String text;

    ErrorMessage(String text) {
        this.text = text;
    }

    /** Fills in the %s parts, if the message has any. */
    public String format(Object... values) {
        return String.format(text, values);
    }
}
