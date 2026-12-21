package com.epam.microservices.resource.exception;

/** Thrown when no resource exists for the requested ID. */
public class ResourceNotFoundException extends RuntimeException {

    public ResourceNotFoundException(Long id) {
        super("Resource with ID=" + id + " not found");
    }
}
