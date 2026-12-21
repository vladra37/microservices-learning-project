package com.epam.microservices.song.service;

import com.epam.microservices.song.dto.SongRequest;
import com.epam.microservices.song.dto.SongResponse;
import com.epam.microservices.song.entity.Song;

/** Conversions between song metadata DTOs and the {@link Song} entity. */
final class SongMapper {

    private SongMapper() {
    }

    static Song toEntity(SongRequest request) {
        return new Song(
                request.id(),
                request.name(),
                request.artist(),
                request.album(),
                request.duration(),
                request.year());
    }

    static SongResponse toResponse(Song song) {
        return new SongResponse(
                song.getId(),
                song.getName(),
                song.getArtist(),
                song.getAlbum(),
                song.getDuration(),
                song.getYear());
    }
}
