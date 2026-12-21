package com.epam.microservices.resource.metadata;

/**
 * Tags read from an uploaded MP3 file. The field names match the Song Service request body so that
 * the values travel to it unchanged, as required by the assignment.
 *
 * @param duration the playing time as {@code mm:ss}, the only value derived rather than copied
 */
public record SongMetadata(String name, String artist, String album, String duration, String year) {
}
