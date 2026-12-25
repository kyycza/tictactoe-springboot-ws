package com.svi.training.tictactoe.exception;

import com.svi.training.tictactoe.dto.response.ErrorResponse;
import com.svi.training.tictactoe.enums.ErrorMessage;
import com.svi.training.tictactoe.enums.ResponseMessage;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.validation.FieldError;
import org.springframework.web.HttpMediaTypeNotSupportedException;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.servlet.resource.NoResourceFoundException;

import java.util.List;

/**
 * Turns every exception into the same JSON format: msg and details.
 */
@RestControllerAdvice
public class GlobalExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    /** A field in the request body is missing or wrong. */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErrorResponse> handleInvalidBody(MethodArgumentNotValidException e) {
        List<String> details = e.getBindingResult().getFieldErrors().stream()
                .map(FieldError::getDefaultMessage)
                .toList();
        return build(HttpStatus.BAD_REQUEST, ResponseMessage.RECORD_NOT_SAVED, details);
    }

    /** The request body is not valid JSON. */
    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ErrorResponse> handleUnreadableBody(HttpMessageNotReadableException e) {
        return build(HttpStatus.BAD_REQUEST, ResponseMessage.RECORD_NOT_SAVED,
                List.of(ErrorMessage.INVALID_BODY.format()));
    }

    /** A game rule was broken. */
    @ExceptionHandler(InvalidMoveException.class)
    public ResponseEntity<ErrorResponse> handleInvalidMove(InvalidMoveException e) {
        return build(HttpStatus.BAD_REQUEST, ResponseMessage.RECORD_NOT_SAVED, List.of(e.getMessage()));
    }

    /** The request is not allowed, like joining a full room. */
    @ExceptionHandler(InvalidRequestException.class)
    public ResponseEntity<ErrorResponse> handleInvalidRequest(InvalidRequestException e) {
        return build(HttpStatus.BAD_REQUEST, ResponseMessage.INVALID_REQUEST, List.of(e.getMessage()));
    }

    /** A URL value has the wrong type, like a gameid that is not a UUID. */
    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<ErrorResponse> handleWrongType(MethodArgumentTypeMismatchException e) {
        return build(HttpStatus.BAD_REQUEST, ResponseMessage.INVALID_REQUEST,
                List.of(ErrorMessage.INVALID_PARAMETER.format(e.getName())));
    }

    @ExceptionHandler(RecordNotFoundException.class)
    public ResponseEntity<ErrorResponse> handleRecordNotFound(RecordNotFoundException e) {
        return build(HttpStatus.NOT_FOUND, ResponseMessage.RECORD_NOT_FOUND, List.of(e.getMessage()));
    }

    @ExceptionHandler(NoResourceFoundException.class)
    public ResponseEntity<ErrorResponse> handlePathNotFound(NoResourceFoundException e) {
        return build(HttpStatus.NOT_FOUND, ResponseMessage.PATH_NOT_FOUND, List.of());
    }

    @ExceptionHandler(HttpRequestMethodNotSupportedException.class)
    public ResponseEntity<ErrorResponse> handleWrongMethod(HttpRequestMethodNotSupportedException e) {
        return build(HttpStatus.METHOD_NOT_ALLOWED, ResponseMessage.METHOD_NOT_ALLOWED, List.of());
    }

    @ExceptionHandler(HttpMediaTypeNotSupportedException.class)
    public ResponseEntity<ErrorResponse> handleWrongMediaType(HttpMediaTypeNotSupportedException e) {
        return build(HttpStatus.UNSUPPORTED_MEDIA_TYPE, ResponseMessage.UNSUPPORTED_MEDIA_TYPE, List.of());
    }

    /** Anything else. The real reason is only written in the server log. */
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorResponse> handleUnexpected(Exception e) {
        log.error("Unexpected exception", e);
        return build(HttpStatus.INTERNAL_SERVER_ERROR, ResponseMessage.SERVER_ERROR, List.of());
    }

    private ResponseEntity<ErrorResponse> build(HttpStatus status, ResponseMessage message, List<String> details) {
        return ResponseEntity.status(status).body(new ErrorResponse(message.getText(), details));
    }
}
