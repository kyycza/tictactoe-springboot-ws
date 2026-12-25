package com.svi.training.tictactoe.exception;

/**
 * The request is not allowed, like joining a full room or asking for page -1.
 */
public class InvalidRequestException extends RuntimeException {

    public InvalidRequestException(String message) {
        super(message);
    }
}
