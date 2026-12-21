package com.epam.microservices.resource.controller;

import com.epam.microservices.resource.dto.ErrorResponse;
import com.epam.microservices.resource.exception.InvalidIdCsvException;
import com.epam.microservices.resource.exception.InvalidIdException;
import com.epam.microservices.resource.exception.InvalidResourceFormatException;
import com.epam.microservices.resource.exception.ResourceNotFoundException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.HttpMediaTypeNotSupportedException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

/**
 * Translates failures into the error payloads defined by the API specification. Responses carry
 * only the contract message, never exception or type details.
 */
@RestControllerAdvice
public class ApiExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(ApiExceptionHandler.class);

    @ExceptionHandler({InvalidIdException.class, InvalidIdCsvException.class,
            InvalidResourceFormatException.class})
    public ResponseEntity<ErrorResponse> handleBadRequest(RuntimeException e) {
        return ResponseEntity.badRequest().body(new ErrorResponse(e.getMessage(), "400"));
    }

    /**
     * The API contract reports an upload with another content type as 400, not as the 415 that
     * Spring would return by default.
     */
    @ExceptionHandler(HttpMediaTypeNotSupportedException.class)
    public ResponseEntity<ErrorResponse> handleUnsupportedMediaType(HttpMediaTypeNotSupportedException e) {
        MediaType contentType = e.getContentType();
        String message = InvalidResourceFormatException
                .unsupportedContentType(contentType == null ? null : contentType.toString())
                .getMessage();
        return ResponseEntity.badRequest().body(new ErrorResponse(message, "400"));
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ErrorResponse> handleUnreadableBody(HttpMessageNotReadableException e) {
        log.debug("Rejected unreadable request body", e);
        return ResponseEntity.badRequest()
                .body(new ErrorResponse("Request body is missing or malformed", "400"));
    }

    @ExceptionHandler(ResourceNotFoundException.class)
    public ResponseEntity<ErrorResponse> handleNotFound(ResourceNotFoundException e) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(new ErrorResponse(e.getMessage(), "404"));
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorResponse> handleUnexpected(Exception e) {
        log.error("Unhandled error while processing request", e);
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(new ErrorResponse("Internal server error", "500"));
    }
}
