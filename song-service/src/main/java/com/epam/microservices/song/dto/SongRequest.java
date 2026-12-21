package com.epam.microservices.song.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

/**
 * Song metadata creation request. The identifier is the Resource ID supplied by the caller.
 *
 * <p>{@code @Size} and {@code @Pattern} ignore {@code null}, so a missing field reports the
 * "is required" message while a present but invalid value reports the format message.
 */
public record SongRequest(
        @NotNull(message = "Song ID is required")
        @Positive(message = "Song ID must be a positive integer")
        Long id,

        @NotNull(message = "Song name is required")
        @Size(min = 1, max = 100, message = "Song name must be between 1 and 100 characters")
        String name,

        @NotNull(message = "Artist name is required")
        @Size(min = 1, max = 100, message = "Artist name must be between 1 and 100 characters")
        String artist,

        @NotNull(message = "Album name is required")
        @Size(min = 1, max = 100, message = "Album name must be between 1 and 100 characters")
        String album,

        @NotNull(message = "Duration is required")
        @Pattern(regexp = "^[0-9]{2}:[0-5][0-9]$",
                message = "Duration must be in mm:ss format with leading zeros")
        String duration,

        @NotNull(message = "Year is required")
        @Pattern(regexp = "^(19|20)[0-9]{2}$", message = "Year must be between 1900 and 2099")
        String year) {
}
