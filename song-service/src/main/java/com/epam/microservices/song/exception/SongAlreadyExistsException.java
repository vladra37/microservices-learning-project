package com.epam.microservices.song.exception;

/** Thrown when song metadata already exists for the requested resource ID. */
public class SongAlreadyExistsException extends RuntimeException {

    public SongAlreadyExistsException(Long id) {
        super("Metadata for resource ID=" + id + " already exists");
    }
}
