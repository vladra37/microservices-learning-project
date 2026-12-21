package com.epam.microservices.resource.dto;

/** Error payload used for every failure that carries a single message. */
public record ErrorResponse(String errorMessage, String errorCode) {
}
