package com.epam.microservices.resource.service;

import com.epam.microservices.resource.exception.InvalidIdCsvException;
import java.util.Arrays;
import java.util.List;

/** Parses the comma-separated ID list accepted by {@code DELETE /resources}. */
final class CsvIdParser {

    static final int MAX_LENGTH = 200;

    private CsvIdParser() {
    }

    /**
     * Converts a comma-separated list of positive integers into IDs, preserving input order and
     * dropping duplicates.
     *
     * @throws InvalidIdCsvException if the list exceeds {@value #MAX_LENGTH} characters or holds a
     *                               value that is not a positive integer
     */
    static List<Long> parse(String csv) {
        String value = csv == null ? "" : csv;
        if (value.length() > MAX_LENGTH) {
            throw InvalidIdCsvException.tooLong(value.length(), MAX_LENGTH);
        }
        return Arrays.stream(value.split(",", -1))
                .map(CsvIdParser::toId)
                .distinct()
                .toList();
    }

    private static Long toId(String rawToken) {
        String token = rawToken.trim();
        return IdParser.toPositiveId(token)
                .orElseThrow(() -> InvalidIdCsvException.invalidValue(token));
    }
}
