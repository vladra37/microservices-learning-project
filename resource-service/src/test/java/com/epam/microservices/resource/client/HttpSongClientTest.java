package com.epam.microservices.resource.client;

import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.content;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.method;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withStatus;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess;

import com.epam.microservices.resource.exception.SongServiceException;
import com.epam.microservices.resource.metadata.SongMetadata;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.RestClient;
import org.springframework.web.util.DefaultUriBuilderFactory;

class HttpSongClientTest {

    private static final String BASE_URL = "http://song-service";
    private static final SongMetadata METADATA =
            new SongMetadata("Test Title", "Test Artist", "Test Album", "00:07", "2025");

    private MockRestServiceServer server;
    private HttpSongClient client;

    @BeforeEach
    void setUp() {
        DefaultUriBuilderFactory uriBuilderFactory = new DefaultUriBuilderFactory(BASE_URL);
        uriBuilderFactory.setEncodingMode(DefaultUriBuilderFactory.EncodingMode.VALUES_ONLY);

        RestClient.Builder builder = RestClient.builder().uriBuilderFactory(uriBuilderFactory);
        server = MockRestServiceServer.bindTo(builder).build();
        client = new HttpSongClient(builder.build());
    }

    // ── createMetadata ──────────────────────────────────────────────────────────

    @Test
    void createMetadata_sendsCorrectPostRequest() {
        server.expect(requestTo(BASE_URL + "/songs"))
                .andExpect(method(HttpMethod.POST))
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(content().json("""
                        {"id":1,"name":"Test Title","artist":"Test Artist",
                         "album":"Test Album","duration":"00:07","year":"2025"}
                        """))
                .andRespond(withSuccess("{\"id\":1}", MediaType.APPLICATION_JSON));

        assertThatCode(() -> client.createMetadata(1L, METADATA)).doesNotThrowAnyException();
        server.verify();
    }

    @Test
    void createMetadata_throwsOnConflict() {
        server.expect(requestTo(BASE_URL + "/songs"))
                .andRespond(withStatus(HttpStatus.CONFLICT));

        assertThatThrownBy(() -> client.createMetadata(1L, METADATA))
                .isInstanceOf(SongServiceException.class);
    }

    @Test
    void createMetadata_throwsOnServerError() {
        server.expect(requestTo(BASE_URL + "/songs"))
                .andRespond(withStatus(HttpStatus.INTERNAL_SERVER_ERROR));

        assertThatThrownBy(() -> client.createMetadata(1L, METADATA))
                .isInstanceOf(SongServiceException.class);
    }

    // ── deleteMetadata ──────────────────────────────────────────────────────────

    @Test
    void deleteMetadata_sendsDeleteWithCsv() {
        server.expect(requestTo(BASE_URL + "/songs?id=1,2"))
                .andExpect(method(HttpMethod.DELETE))
                .andRespond(withSuccess("{\"ids\":[1,2]}", MediaType.APPLICATION_JSON));

        assertThatCode(() -> client.deleteMetadata(List.of(1L, 2L))).doesNotThrowAnyException();
        server.verify();
    }

    @Test
    void deleteMetadata_skipsRequestForEmptyList() {
        // No expectation set → server.verify() would fail if any request were sent
        assertThatCode(() -> client.deleteMetadata(List.of())).doesNotThrowAnyException();
        server.verify();
    }

    @Test
    void deleteMetadata_throwsOnServerError() {
        server.expect(requestTo(BASE_URL + "/songs?id=1"))
                .andRespond(withStatus(HttpStatus.INTERNAL_SERVER_ERROR));

        assertThatThrownBy(() -> client.deleteMetadata(List.of(1L)))
                .isInstanceOf(SongServiceException.class);
    }
}
