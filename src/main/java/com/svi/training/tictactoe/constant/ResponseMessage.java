package com.svi.training.tictactoe.constant;

public enum ResponseMessage {

    RECORD_SAVED("Record saved."),
    RECORDS_FOUND("Records found."),

    INVALID_REQUEST("Invalid request."),
    RECORD_NOT_SAVED("Record could not be saved."),
    RECORD_NOT_FOUND("Record not found."),
    PATH_NOT_FOUND("Path not found."),
    METHOD_NOT_ALLOWED("Method not allowed."),
    UNSUPPORTED_MEDIA_TYPE("Unsupported media type."),
    SERVER_ERROR("The server ran into an unexpected exception.");

    private final String text;

    ResponseMessage(String text) {
        this.text = text;
    }

    public String getText() {
        return text;
    }
}
