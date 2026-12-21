package com.epam.microservices.song.dto;

import java.util.Map;

/** Error payload for request body validation failures: one message per rejected field. */
public record ValidationErrorResponse(String errorMessage, Map<String, String> details, String errorCode) {
}
