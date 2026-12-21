package com.epam.microservices.resource.exception;

/** Thrown when the Song Service returns a non-2xx response or is unreachable. */
public class SongServiceException extends RuntimeException {

    public SongServiceException(String message) {
        super(message);
    }

    public SongServiceException(String message, Throwable cause) {
        super(message, cause);
    }
}
