package com.epam.microservices.resource.service;

import com.epam.microservices.resource.exception.InvalidIdException;
import java.util.Optional;
import java.util.regex.Pattern;

/** Parses the identifiers accepted by the API, rejecting anything but a positive integer. */
public final class IdParser {

    private static final Pattern DIGITS = Pattern.compile("[0-9]+");

    private IdParser() {
    }

    /**
     * Converts a raw request value into an ID. The value is used as-is, so the reported message
     * echoes exactly what the caller sent.
     *
     * @throws InvalidIdException if the value is not a positive integer
     */
    public static Long parse(String rawId) {
        return toPositiveId(rawId).orElseThrow(() -> new InvalidIdException(rawId));
    }

    /**
     * @return the ID, or empty if the token is not a positive integer that fits into a {@code long}
     */
    static Optional<Long> toPositiveId(String token) {
        if (token == null || !DIGITS.matcher(token).matches()) {
            return Optional.empty();
        }
        long id;
        try {
            id = Long.parseLong(token);
        } catch (NumberFormatException e) {
            // More digits than a long can hold; still an unusable ID.
            return Optional.empty();
        }
        return id > 0 ? Optional.of(id) : Optional.empty();
    }
}
