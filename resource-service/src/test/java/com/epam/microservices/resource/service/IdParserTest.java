package com.epam.microservices.resource.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.epam.microservices.resource.exception.InvalidIdException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

class IdParserTest {

    @Test
    void parsesPositiveInteger() {
        assertThat(IdParser.parse("1")).isEqualTo(1L);
        assertThat(IdParser.parse("99999")).isEqualTo(99_999L);
    }

    @ParameterizedTest
    @ValueSource(strings = {"ABC", "1.1", "-1", "0", "", " 1", "+1", "1e3"})
    void rejectsValuesThatAreNotPositiveIntegers(String rawId) {
        assertThatThrownBy(() -> IdParser.parse(rawId))
                .isInstanceOf(InvalidIdException.class)
                .hasMessage("Invalid value '" + rawId + "' for ID. Must be a positive integer");
    }

    @Test
    void rejectsValueWithMoreDigitsThanLong() {
        String rawId = "1".repeat(25);

        assertThatThrownBy(() -> IdParser.parse(rawId))
                .isInstanceOf(InvalidIdException.class)
                .hasMessage("Invalid value '" + rawId + "' for ID. Must be a positive integer");
    }

    @Test
    void rejectsNull() {
        assertThatThrownBy(() -> IdParser.parse(null)).isInstanceOf(InvalidIdException.class);
    }
}
