package com.epam.microservices.resource.exception;

/** Thrown when a request path or parameter carries an ID that is not a positive integer. */
public class InvalidIdException extends RuntimeException {

    public InvalidIdException(String rawId) {
        super("Invalid value '" + rawId + "' for ID. Must be a positive integer");
    }
}
