package com.epam.microservices.song.dto;

import java.util.List;

/** Identifiers of the song metadata records that were actually deleted. */
public record DeletedIdsResponse(List<Long> ids) {
}
