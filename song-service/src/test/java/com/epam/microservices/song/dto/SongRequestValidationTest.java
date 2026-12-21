package com.epam.microservices.song.dto;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.entry;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

/**
 * Verifies that the constraint messages match the API response specification, because they are
 * copied verbatim into the {@code details} map of the 400 response.
 */
class SongRequestValidationTest {

    private static ValidatorFactory validatorFactory;
    private static Validator validator;

    @BeforeAll
    static void setUp() {
        validatorFactory = Validation.buildDefaultValidatorFactory();
        validator = validatorFactory.getValidator();
    }

    @AfterAll
    static void tearDown() {
        validatorFactory.close();
    }

    @Test
    void acceptsValidRequest() {
        SongRequest request =
                new SongRequest(1L, "We are the champions", "Queen", "News of the world", "02:59", "1977");

        assertThat(validator.validate(request)).isEmpty();
    }

    @Test
    void reportsInvalidDurationAndYear() {
        SongRequest request =
                new SongRequest(102L, "We are the champions", "Queen", "News of the world", "02:77", "01977");

        assertThat(messagesByField(request)).containsOnly(
                entry("duration", "Duration must be in mm:ss format with leading zeros"),
                entry("year", "Year must be between 1900 and 2099"));
    }

    @Test
    void reportsDurationWithoutSeparator() {
        SongRequest request =
                new SongRequest(102L, "We are the champions", "Queen", "News of the world", "0299", "1977");

        assertThat(messagesByField(request))
                .containsOnly(entry("duration", "Duration must be in mm:ss format with leading zeros"));
    }

    @Test
    void reportsDurationWithoutMinutes() {
        SongRequest request =
                new SongRequest(102L, "We are the champions", "Queen", "News of the world", "35", "1977");

        assertThat(messagesByField(request))
                .containsOnly(entry("duration", "Duration must be in mm:ss format with leading zeros"));
    }

    @Test
    void reportsYearOutOfRange() {
        SongRequest request =
                new SongRequest(102L, "We are the champions", "Queen", "News of the world", "02:59", "1");

        assertThat(messagesByField(request))
                .containsOnly(entry("year", "Year must be between 1900 and 2099"));
    }

    @Test
    void reportsEmptyFields() {
        SongRequest request = new SongRequest(102L, "", "", "", "", "");

        assertThat(messagesByField(request)).containsOnly(
                entry("name", "Song name must be between 1 and 100 characters"),
                entry("artist", "Artist name must be between 1 and 100 characters"),
                entry("album", "Album name must be between 1 and 100 characters"),
                entry("duration", "Duration must be in mm:ss format with leading zeros"),
                entry("year", "Year must be between 1900 and 2099"));
    }

    @Test
    void reportsMissingName() {
        SongRequest request = new SongRequest(103L, null, "Queen", "News of the world", "02:59", "1977");

        assertThat(messagesByField(request)).containsOnly(entry("name", "Song name is required"));
    }

    @Test
    void reportsAllMissingFieldsExceptId() {
        SongRequest request = new SongRequest(102L, null, null, null, null, null);

        assertThat(messagesByField(request)).containsOnly(
                entry("name", "Song name is required"),
                entry("artist", "Artist name is required"),
                entry("album", "Album name is required"),
                entry("duration", "Duration is required"),
                entry("year", "Year is required"));
    }

    @Test
    void reportsTooLongName() {
        SongRequest request =
                new SongRequest(104L, "x".repeat(101), "Queen", "News of the world", "02:59", "1977");

        assertThat(messagesByField(request))
                .containsOnly(entry("name", "Song name must be between 1 and 100 characters"));
    }

    @Test
    void reportsInvalidId() {
        SongRequest request =
                new SongRequest(0L, "We are the champions", "Queen", "News of the world", "02:59", "1977");

        assertThat(messagesByField(request))
                .containsOnly(entry("id", "Song ID must be a positive integer"));
    }

    @Test
    void reportsMissingId() {
        SongRequest request =
                new SongRequest(null, "We are the champions", "Queen", "News of the world", "02:59", "1977");

        assertThat(messagesByField(request)).containsOnly(entry("id", "Song ID is required"));
    }

    private Map<String, String> messagesByField(SongRequest request) {
        Set<ConstraintViolation<SongRequest>> violations = validator.validate(request);
        return violations.stream().collect(Collectors.toMap(
                violation -> violation.getPropertyPath().toString(),
                ConstraintViolation::getMessage));
    }
}
