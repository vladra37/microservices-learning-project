package com.epam.microservices.song.exception;

/** Thrown when no song metadata exists for the requested ID. */
public class SongNotFoundException extends RuntimeException {

    public SongNotFoundException(Long id) {
        super("Song metadata for ID=" + id + " not found");
    }
}
