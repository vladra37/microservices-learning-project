package com.epam.microservices.resource.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.epam.microservices.resource.exception.InvalidIdCsvException;
import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.IntStream;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

class CsvIdParserTest {

    @Test
    void parsesIdsInInputOrder() {
        assertThat(CsvIdParser.parse("3,1,2")).containsExactly(3L, 1L, 2L);
    }

    @Test
    void parsesSingleId() {
        assertThat(CsvIdParser.parse("99999")).containsExactly(99_999L);
    }

    @Test
    void ignoresSurroundingWhitespace() {
        assertThat(CsvIdParser.parse(" 1 , 2 ")).containsExactly(1L, 2L);
    }

    @Test
    void dropsDuplicates() {
        assertThat(CsvIdParser.parse("1,2,1")).containsExactly(1L, 2L);
    }

    @Test
    void rejectsNonNumericValue() {
        assertThatThrownBy(() -> CsvIdParser.parse("1,2,3,4,V"))
                .isInstanceOf(InvalidIdCsvException.class)
                .hasMessage("Invalid ID format: 'V'. Only positive integers are allowed");
    }

    @ParameterizedTest
    @ValueSource(strings = {"0", "-1", "1.1", "1,,2", ""})
    void rejectsValuesThatAreNotPositiveIntegers(String csv) {
        assertThatThrownBy(() -> CsvIdParser.parse(csv)).isInstanceOf(InvalidIdCsvException.class);
    }

    @Test
    void rejectsNullCsv() {
        assertThatThrownBy(() -> CsvIdParser.parse(null))
                .isInstanceOf(InvalidIdCsvException.class)
                .hasMessage("Invalid ID format: ''. Only positive integers are allowed");
    }

    @Test
    void rejectsValueWithMoreDigitsThanLong() {
        assertThatThrownBy(() -> CsvIdParser.parse("1".repeat(25)))
                .isInstanceOf(InvalidIdCsvException.class)
                .hasMessage("Invalid ID format: '" + "1".repeat(25) + "'. Only positive integers are allowed");
    }

    @Test
    void rejectsCsvLongerThanTwoHundredCharacters() {
        String csv = IntStream.rangeClosed(0, 18)
                .mapToObj(offset -> String.valueOf(Integer.MAX_VALUE - offset))
                .collect(Collectors.joining(","));
        assertThat(csv).hasSize(208);

        assertThatThrownBy(() -> CsvIdParser.parse(csv))
                .isInstanceOf(InvalidIdCsvException.class)
                .hasMessage("CSV string is too long: received 208 characters, maximum allowed is 200");
    }

    @Test
    void acceptsCsvWithinLengthLimit() {
        String csv = IntStream.rangeClosed(0, 17)
                .mapToObj(offset -> String.valueOf(Integer.MAX_VALUE - offset))
                .collect(Collectors.joining(","));
        assertThat(csv).hasSize(197);

        List<Long> ids = CsvIdParser.parse(csv);

        assertThat(ids).hasSize(18).startsWith(2_147_483_647L);
    }
}
