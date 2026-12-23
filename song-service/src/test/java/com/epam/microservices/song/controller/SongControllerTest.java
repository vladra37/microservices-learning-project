package com.epam.microservices.song.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.epam.microservices.song.dto.SongRequest;
import com.epam.microservices.song.dto.SongResponse;
import com.epam.microservices.song.exception.InvalidIdCsvException;
import com.epam.microservices.song.exception.InvalidIdException;
import com.epam.microservices.song.exception.SongAlreadyExistsException;
import com.epam.microservices.song.exception.SongNotFoundException;
import com.epam.microservices.song.service.SongService;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.json.JsonCompareMode;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(SongController.class)
class SongControllerTest {

    private static final String VALID_BODY = """
            {
              "id": 102,
              "name": "We are the champions",
              "artist": "Queen",
              "album": "News of the world",
              "duration": "02:59",
              "year": "1977"
            }
            """;

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private SongService songService;

    @Test
    void createsMetadataAndReturnsOnlyTheId() throws Exception {
        when(songService.create(any(SongRequest.class))).thenReturn(102L);

        mockMvc.perform(post("/songs").contentType(MediaType.APPLICATION_JSON).content(VALID_BODY))
                .andExpect(status().isOk())
                .andExpect(header().string("Content-Type", "application/json"))
                .andExpect(content().json("{\"id\":102}", JsonCompareMode.STRICT));
    }

    @Test
    void reportsInvalidDurationAndYear() throws Exception {
        String body = """
                {
                  "id": 102,
                  "name": "We are the champions",
                  "artist": "Queen",
                  "album": "News of the world",
                  "duration": "02:77",
                  "year": "01977"
                }
                """;

        mockMvc.perform(post("/songs").contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isBadRequest())
                .andExpect(header().string("Content-Type", "application/json"))
                .andExpect(content().json("""
                        {
                          "errorMessage": "Validation error",
                          "details": {
                            "duration": "Duration must be in mm:ss format with leading zeros",
                            "year": "Year must be between 1900 and 2099"
                          },
                          "errorCode": "400"
                        }
                        """, JsonCompareMode.STRICT));
    }

    @ParameterizedTest
    @ValueSource(strings = {"0299", "35"})
    void reportsOnlyTheInvalidDuration(String duration) throws Exception {
        String body = """
                {
                  "id": 102,
                  "name": "We are the champions",
                  "artist": "Queen",
                  "album": "News of the world",
                  "duration": "%s",
                  "year": "1977"
                }
                """.formatted(duration);

        mockMvc.perform(post("/songs").contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isBadRequest())
                .andExpect(content().json("""
                        {
                          "errorMessage": "Validation error",
                          "details": {
                            "duration": "Duration must be in mm:ss format with leading zeros"
                          },
                          "errorCode": "400"
                        }
                        """, JsonCompareMode.STRICT));
    }

    @Test
    void reportsOnlyTheInvalidYear() throws Exception {
        String body = """
                {
                  "id": 102,
                  "name": "We are the champions",
                  "artist": "Queen",
                  "album": "News of the world",
                  "duration": "02:59",
                  "year": "1"
                }
                """;

        mockMvc.perform(post("/songs").contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isBadRequest())
                .andExpect(content().json("""
                        {
                          "errorMessage": "Validation error",
                          "details": {
                            "year": "Year must be between 1900 and 2099"
                          },
                          "errorCode": "400"
                        }
                        """, JsonCompareMode.STRICT));
    }

    @Test
    void reportsFormatMessagesForEmptyFields() throws Exception {
        String body = """
                {
                  "id": 102,
                  "name": "",
                  "artist": "",
                  "album": "",
                  "duration": "",
                  "year": ""
                }
                """;

        mockMvc.perform(post("/songs").contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isBadRequest())
                .andExpect(content().json("""
                        {
                          "errorMessage": "Validation error",
                          "details": {
                            "name": "Song name must be between 1 and 100 characters",
                            "artist": "Artist name must be between 1 and 100 characters",
                            "album": "Album name must be between 1 and 100 characters",
                            "duration": "Duration must be in mm:ss format with leading zeros",
                            "year": "Year must be between 1900 and 2099"
                          },
                          "errorCode": "400"
                        }
                        """, JsonCompareMode.STRICT));
    }

    @Test
    void reportsMissingName() throws Exception {
        String body = """
                {
                  "id": 103,
                  "artist": "Queen",
                  "album": "News of the world",
                  "duration": "02:59",
                  "year": "1977"
                }
                """;

        mockMvc.perform(post("/songs").contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isBadRequest())
                .andExpect(content().json("""
                        {
                          "errorMessage": "Validation error",
                          "details": {
                            "name": "Song name is required"
                          },
                          "errorCode": "400"
                        }
                        """, JsonCompareMode.STRICT));
    }

    @Test
    void reportsEveryMissingFieldExceptId() throws Exception {
        mockMvc.perform(post("/songs").contentType(MediaType.APPLICATION_JSON).content("{\"id\": 102}"))
                .andExpect(status().isBadRequest())
                .andExpect(content().json("""
                        {
                          "errorMessage": "Validation error",
                          "details": {
                            "name": "Song name is required",
                            "artist": "Artist name is required",
                            "album": "Album name is required",
                            "duration": "Duration is required",
                            "year": "Year is required"
                          },
                          "errorCode": "400"
                        }
                        """, JsonCompareMode.STRICT));
    }

    @Test
    void reportsDuplicateMetadataAsConflict() throws Exception {
        when(songService.create(any(SongRequest.class))).thenThrow(new SongAlreadyExistsException(102L));

        mockMvc.perform(post("/songs").contentType(MediaType.APPLICATION_JSON).content(VALID_BODY))
                .andExpect(status().isConflict())
                .andExpect(header().string("Content-Type", "application/json"))
                .andExpect(content().json("""
                        {
                          "errorMessage": "Metadata for resource ID=102 already exists",
                          "errorCode": "409"
                        }
                        """, JsonCompareMode.STRICT))
                .andExpect(jsonPath("$.details").doesNotExist());
    }

    @Test
    void rejectsMalformedRequestBody() throws Exception {
        mockMvc.perform(post("/songs").contentType(MediaType.APPLICATION_JSON).content("{\"id\":"))
                .andExpect(status().isBadRequest())
                .andExpect(header().string("Content-Type", "application/json"))
                .andExpect(content().json("""
                        {
                          "errorMessage": "Request body is missing or malformed",
                          "errorCode": "400"
                        }
                        """, JsonCompareMode.STRICT));
    }

    @Test
    void rejectsInvalidContentType() throws Exception {
        mockMvc.perform(post("/songs").contentType(MediaType.TEXT_PLAIN).content(VALID_BODY))
                .andExpect(status().isBadRequest())
                .andExpect(header().string("Content-Type", "application/json"))
                .andExpect(content().json("""
                        {
                          "errorMessage": "Invalid content type: text/plain. Only application/json is allowed",
                          "errorCode": "400"
                        }
                        """, JsonCompareMode.STRICT));
    }

    @Test
    void returnsStoredMetadata() throws Exception {
        when(songService.findById("1"))
                .thenReturn(new SongResponse(1L, "Test Title", "Test Artist", "Test Album", "00:07", "2025"));

        mockMvc.perform(get("/songs/1"))
                .andExpect(status().isOk())
                .andExpect(header().string("Content-Type", "application/json"))
                .andExpect(content().json("""
                        {
                          "id": 1,
                          "name": "Test Title",
                          "artist": "Test Artist",
                          "album": "Test Album",
                          "duration": "00:07",
                          "year": "2025"
                        }
                        """, JsonCompareMode.STRICT));
    }

    @Test
    void reportsMissingMetadata() throws Exception {
        when(songService.findById("99999")).thenThrow(new SongNotFoundException(99_999L));

        mockMvc.perform(get("/songs/99999"))
                .andExpect(status().isNotFound())
                .andExpect(header().string("Content-Type", "application/json"))
                .andExpect(content().json("""
                        {
                          "errorMessage": "Song metadata for ID=99999 not found",
                          "errorCode": "404"
                        }
                        """, JsonCompareMode.STRICT))
                .andExpect(jsonPath("$.details").doesNotExist());
    }

    @ParameterizedTest
    @ValueSource(strings = {"ABC", "1.1", "-1", "0"})
    void rejectsIdThatIsNotAPositiveInteger(String rawId) throws Exception {
        when(songService.findById(rawId)).thenThrow(new InvalidIdException(rawId));

        mockMvc.perform(get("/songs/" + rawId))
                .andExpect(status().isBadRequest())
                .andExpect(header().string("Content-Type", "application/json"))
                .andExpect(content().json("""
                        {
                          "errorMessage": "Invalid value '%s' for ID. Must be a positive integer",
                          "errorCode": "400"
                        }
                        """.formatted(rawId), JsonCompareMode.STRICT))
                .andExpect(jsonPath("$.details").doesNotExist());

        verify(songService).findById(rawId);
    }

    @Test
    void returnsDeletedIds() throws Exception {
        when(songService.deleteByCsv("1,2")).thenReturn(List.of(1L, 2L));

        mockMvc.perform(delete("/songs").param("id", "1,2"))
                .andExpect(status().isOk())
                .andExpect(header().string("Content-Type", "application/json"))
                .andExpect(content().json("{\"ids\":[1,2]}", JsonCompareMode.STRICT));
    }

    @Test
    void returnsEmptyListWhenNothingWasDeleted() throws Exception {
        when(songService.deleteByCsv("99999")).thenReturn(List.of());

        mockMvc.perform(delete("/songs").param("id", "99999"))
                .andExpect(status().isOk())
                .andExpect(content().json("{\"ids\":[]}", JsonCompareMode.STRICT));
    }

    @Test
    void treatsMissingIdParameterAsEmptyValue() throws Exception {
        when(songService.deleteByCsv("")).thenThrow(InvalidIdCsvException.invalidValue(""));

        mockMvc.perform(delete("/songs"))
                .andExpect(status().isBadRequest())
                .andExpect(content().json("""
                        {
                          "errorMessage": "Invalid ID format: ''. Only positive integers are allowed",
                          "errorCode": "400"
                        }
                        """, JsonCompareMode.STRICT));

        verify(songService).deleteByCsv("");
    }

    @Test
    void reportsInvalidCsvValue() throws Exception {
        when(songService.deleteByCsv("1,2,3,4,V")).thenThrow(InvalidIdCsvException.invalidValue("V"));

        mockMvc.perform(delete("/songs").param("id", "1,2,3,4,V"))
                .andExpect(status().isBadRequest())
                .andExpect(header().string("Content-Type", "application/json"))
                .andExpect(content().json("""
                        {
                          "errorMessage": "Invalid ID format: 'V'. Only positive integers are allowed",
                          "errorCode": "400"
                        }
                        """, JsonCompareMode.STRICT))
                .andExpect(jsonPath("$.details").doesNotExist());
    }

    @Test
    void reportsCsvLongerThanTwoHundredCharacters() throws Exception {
        String csv = "1".repeat(201);
        when(songService.deleteByCsv(csv)).thenThrow(InvalidIdCsvException.tooLong(208, 200));

        mockMvc.perform(delete("/songs").param("id", csv))
                .andExpect(status().isBadRequest())
                .andExpect(content().json("""
                        {
                          "errorMessage": "CSV string is too long: received 208 characters, maximum allowed is 200",
                          "errorCode": "400"
                        }
                        """, JsonCompareMode.STRICT));
    }

    @Test
    void hidesUnexpectedFailures() throws Exception {
        when(songService.findById("1")).thenThrow(new IllegalStateException("connection pool exhausted"));

        mockMvc.perform(get("/songs/1"))
                .andExpect(status().isInternalServerError())
                .andExpect(content().json("""
                        {
                          "errorMessage": "Internal server error",
                          "errorCode": "500"
                        }
                        """, JsonCompareMode.STRICT));
    }
}
