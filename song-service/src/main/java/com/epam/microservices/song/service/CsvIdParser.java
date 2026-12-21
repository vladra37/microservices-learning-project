package com.epam.microservices.song.service;

import com.epam.microservices.song.exception.InvalidIdCsvException;
import java.util.Arrays;
import java.util.List;
import java.util.regex.Pattern;

/** Parses the comma-separated ID list accepted by {@code DELETE /songs}. */
final class CsvIdParser {

    static final int MAX_LENGTH = 200;

    private static final Pattern DIGITS = Pattern.compile("[0-9]+");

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
        if (!DIGITS.matcher(token).matches()) {
            throw InvalidIdCsvException.invalidValue(token);
        }
        long id;
        try {
            id = Long.parseLong(token);
        } catch (NumberFormatException e) {
            // More digits than a long can hold; still an unusable ID.
            throw InvalidIdCsvException.invalidValue(token);
        }
        if (id <= 0) {
            throw InvalidIdCsvException.invalidValue(token);
        }
        return id;
    }
}
