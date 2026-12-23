package com.epam.microservices.resource.controller;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.epam.microservices.resource.exception.InvalidIdCsvException;
import com.epam.microservices.resource.exception.InvalidIdException;
import com.epam.microservices.resource.exception.InvalidResourceFormatException;
import com.epam.microservices.resource.exception.ResourceNotFoundException;
import com.epam.microservices.resource.service.ResourceService;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.json.JsonCompareMode;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

@WebMvcTest(ResourceController.class)
class ResourceControllerTest {

    private static final MediaType AUDIO_MPEG = MediaType.parseMediaType("audio/mpeg");
    private static final byte[] MP3_BYTES = {'I', 'D', '3', 3, 0, 0, 0, 0, 0, 0};

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private ResourceService resourceService;

    @Test
    void storesUploadAndReturnsOnlyTheId() throws Exception {
        when(resourceService.create(MP3_BYTES)).thenReturn(1L);

        mockMvc.perform(post("/resources").contentType(AUDIO_MPEG).content(MP3_BYTES))
                .andExpect(status().isOk())
                .andExpect(header().string("Content-Type", "application/json"))
                .andExpect(content().json("{\"id\":1}", JsonCompareMode.STRICT));
    }

    @ParameterizedTest
    @ValueSource(strings = {"application/json", "text/plain"})
    void rejectsUploadThatIsNotAudioMpeg(String contentType) throws Exception {
        mockMvc.perform(post("/resources").contentType(MediaType.parseMediaType(contentType)).content("{}"))
                .andExpect(status().isBadRequest())
                .andExpect(header().string("Content-Type", "application/json"))
                .andExpect(content().json("""
                        {
                          "errorMessage": "Invalid file format: %s. Only MP3 files are allowed",
                          "errorCode": "400"
                        }
                        """.formatted(contentType), JsonCompareMode.STRICT));

        verifyNoInteractions(resourceService);
    }

    @Test
    void rejectsUploadWithoutData() throws Exception {
        when(resourceService.create(any())).thenThrow(InvalidResourceFormatException.emptyBody());

        mockMvc.perform(post("/resources").contentType(AUDIO_MPEG).content(new byte[0]))
                .andExpect(status().isBadRequest())
                .andExpect(header().string("Content-Type", "application/json"))
                .andExpect(content().json("""
                        {
                          "errorMessage": "Uploaded file is empty. Only MP3 files are allowed",
                          "errorCode": "400"
                        }
                        """, JsonCompareMode.STRICT));
    }

    @Test
    void returnsStoredAudioData() throws Exception {
        when(resourceService.findById("1")).thenReturn(MP3_BYTES);

        MvcResult result = mockMvc.perform(get("/resources/1"))
                .andExpect(status().isOk())
                .andExpect(header().string("Content-Type", "audio/mpeg"))
                .andReturn();

        assertThat(result.getResponse().getContentAsByteArray()).isEqualTo(MP3_BYTES);
        assertThat(Long.parseLong(result.getResponse().getHeader("Content-Length"))).isPositive();
    }

    @Test
    void reportsMissingResource() throws Exception {
        when(resourceService.findById("99999")).thenThrow(new ResourceNotFoundException(99_999L));

        mockMvc.perform(get("/resources/99999"))
                .andExpect(status().isNotFound())
                .andExpect(header().string("Content-Type", "application/json"))
                .andExpect(content().json("""
                        {
                          "errorMessage": "Resource with ID=99999 not found",
                          "errorCode": "404"
                        }
                        """, JsonCompareMode.STRICT))
                .andExpect(jsonPath("$.details").doesNotExist());
    }

    @ParameterizedTest
    @ValueSource(strings = {"ABC", "1.1", "-1", "0"})
    void rejectsIdThatIsNotAPositiveInteger(String rawId) throws Exception {
        when(resourceService.findById(rawId)).thenThrow(new InvalidIdException(rawId));

        mockMvc.perform(get("/resources/" + rawId))
                .andExpect(status().isBadRequest())
                .andExpect(header().string("Content-Type", "application/json"))
                .andExpect(content().json("""
                        {
                          "errorMessage": "Invalid value '%s' for ID. Must be a positive integer",
                          "errorCode": "400"
                        }
                        """.formatted(rawId), JsonCompareMode.STRICT));

        verify(resourceService).findById(rawId);
    }

    @Test
    void returnsDeletedIds() throws Exception {
        when(resourceService.deleteByCsv("1,101,102")).thenReturn(List.of(1L));

        mockMvc.perform(delete("/resources").param("id", "1,101,102"))
                .andExpect(status().isOk())
                .andExpect(header().string("Content-Type", "application/json"))
                .andExpect(content().json("{\"ids\":[1]}", JsonCompareMode.STRICT));
    }

    @Test
    void returnsEmptyListWhenNothingWasDeleted() throws Exception {
        when(resourceService.deleteByCsv("99999")).thenReturn(List.of());

        mockMvc.perform(delete("/resources").param("id", "99999"))
                .andExpect(status().isOk())
                .andExpect(content().json("{\"ids\":[]}", JsonCompareMode.STRICT));
    }

    @Test
    void treatsMissingIdParameterAsEmptyValue() throws Exception {
        when(resourceService.deleteByCsv("")).thenThrow(InvalidIdCsvException.invalidValue(""));

        mockMvc.perform(delete("/resources"))
                .andExpect(status().isBadRequest())
                .andExpect(content().json("""
                        {
                          "errorMessage": "Invalid ID format: ''. Only positive integers are allowed",
                          "errorCode": "400"
                        }
                        """, JsonCompareMode.STRICT));

        verify(resourceService).deleteByCsv("");
    }

    @Test
    void reportsInvalidCsvValue() throws Exception {
        when(resourceService.deleteByCsv("1,2,3,4,V")).thenThrow(InvalidIdCsvException.invalidValue("V"));

        mockMvc.perform(delete("/resources").param("id", "1,2,3,4,V"))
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
        when(resourceService.deleteByCsv(csv)).thenThrow(InvalidIdCsvException.tooLong(208, 200));

        mockMvc.perform(delete("/resources").param("id", csv))
                .andExpect(status().isBadRequest())
                .andExpect(content().json("""
                        {
                          "errorMessage": "CSV string is too long: received 208 characters, maximum allowed is 200",
                          "errorCode": "400"
                        }
                        """, JsonCompareMode.STRICT));
    }

    @Test
    void rejectsUploadThatIsNotParsableAsMp3() throws Exception {
        when(resourceService.create(any())).thenThrow(InvalidResourceFormatException.unreadableMp3());

        mockMvc.perform(post("/resources").contentType(AUDIO_MPEG).content(MP3_BYTES))
                .andExpect(status().isBadRequest())
                .andExpect(header().string("Content-Type", "application/json"))
                .andExpect(content().json("""
                        {
                          "errorMessage": "Invalid file format: unreadable MP3 data. Only MP3 files are allowed",
                          "errorCode": "400"
                        }
                        """, JsonCompareMode.STRICT));
    }

    @Test
    void hidesUnexpectedFailures() throws Exception {
        when(resourceService.findById("1")).thenThrow(new IllegalStateException("connection pool exhausted"));

        mockMvc.perform(get("/resources/1"))
                .andExpect(status().isInternalServerError())
                .andExpect(content().json("""
                        {
                          "errorMessage": "Internal server error",
                          "errorCode": "500"
                        }
                        """, JsonCompareMode.STRICT));
    }
}
