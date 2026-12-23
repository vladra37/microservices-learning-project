package com.epam.microservices.song.controller;

import com.epam.microservices.song.dto.ErrorResponse;
import com.epam.microservices.song.dto.ValidationErrorResponse;
import com.epam.microservices.song.exception.InvalidIdCsvException;
import com.epam.microservices.song.exception.InvalidIdException;
import com.epam.microservices.song.exception.SongAlreadyExistsException;
import com.epam.microservices.song.exception.SongNotFoundException;
import java.util.LinkedHashMap;
import java.util.Map;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.HttpMediaTypeNotSupportedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

/**
 * Translates failures into the error payloads defined by the API specification. Responses carry
 * only the contract message, never exception or type details.
 */
@RestControllerAdvice
public class ApiExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(ApiExceptionHandler.class);

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ValidationErrorResponse> handleValidation(MethodArgumentNotValidException e) {
        Map<String, String> details = new LinkedHashMap<>();
        e.getFieldErrors().forEach(error -> details.putIfAbsent(error.getField(), error.getDefaultMessage()));
        return ResponseEntity.badRequest()
                .body(new ValidationErrorResponse("Validation error", details, "400"));
    }

    @ExceptionHandler({InvalidIdException.class, InvalidIdCsvException.class})
    public ResponseEntity<ErrorResponse> handleInvalidId(RuntimeException e) {
        return ResponseEntity.badRequest().body(new ErrorResponse(e.getMessage(), "400"));
    }

    @ExceptionHandler(SongNotFoundException.class)
    public ResponseEntity<ErrorResponse> handleNotFound(SongNotFoundException e) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(new ErrorResponse(e.getMessage(), "404"));
    }

    @ExceptionHandler(SongAlreadyExistsException.class)
    public ResponseEntity<ErrorResponse> handleAlreadyExists(SongAlreadyExistsException e) {
        return ResponseEntity.status(HttpStatus.CONFLICT)
                .body(new ErrorResponse(e.getMessage(), "409"));
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ErrorResponse> handleUnreadableBody(HttpMessageNotReadableException e) {
        log.debug("Rejected unreadable request body", e);
        return ResponseEntity.badRequest()
                .body(new ErrorResponse("Request body is missing or malformed", "400"));
    }

    @ExceptionHandler(HttpMediaTypeNotSupportedException.class)
    public ResponseEntity<ErrorResponse> handleUnsupportedMediaType(HttpMediaTypeNotSupportedException e) {
        MediaType ct = e.getContentType();
        String typeString = ct != null ? ct.getType() + "/" + ct.getSubtype() : "unknown";
        return ResponseEntity.badRequest()
                .body(new ErrorResponse(
                        "Invalid content type: " + typeString + ". Only application/json is allowed",
                        "400"));
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorResponse> handleUnexpected(Exception e) {
        log.error("Unhandled error while processing request", e);
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(new ErrorResponse("Internal server error", "500"));
    }
}
