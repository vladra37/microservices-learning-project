package com.epam.microservices.resource.dto;

import java.util.List;

/** Identifiers of the resources that were actually deleted. */
public record DeletedIdsResponse(List<Long> ids) {
}
