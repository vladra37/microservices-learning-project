package com.epam.microservices.song.dto;

/** Song metadata as returned to API clients. */
public record SongResponse(Long id, String name, String artist, String album, String duration, String year) {
}
