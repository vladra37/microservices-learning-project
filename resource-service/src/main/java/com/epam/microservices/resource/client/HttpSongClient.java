package com.epam.microservices.resource.client;

import com.epam.microservices.resource.exception.SongServiceException;
import com.epam.microservices.resource.metadata.SongMetadata;
import java.util.List;
import java.util.stream.Collectors;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

/**
 * HTTP client for the Song Service. Every response status outside the 2xx range, including
 * {@code 409 Conflict}, is treated as a failure and wrapped in {@link SongServiceException}, which
 * causes the caller's transaction to roll back.
 */
@Component
class HttpSongClient implements SongClient {

    private static final Logger log = LoggerFactory.getLogger(HttpSongClient.class);

    private final RestClient restClient;

    HttpSongClient(RestClient songServiceRestClient) {
        this.restClient = songServiceRestClient;
    }

    @Override
    public void createMetadata(Long resourceId, SongMetadata metadata) {
        CreateRequest body = new CreateRequest(
                resourceId,
                metadata.name(),
                metadata.artist(),
                metadata.album(),
                metadata.duration(),
                metadata.year());
        try {
            restClient.post()
                    .uri("/songs")
                    .contentType(org.springframework.http.MediaType.APPLICATION_JSON)
                    .body(body)
                    .retrieve()
                    .toBodilessEntity();
        } catch (RestClientException e) {
            log.error("Failed to create metadata for resource ID={}: {}", resourceId, e.getMessage());
            throw new SongServiceException("Song Service rejected metadata creation for resource ID=" + resourceId, e);
        }
    }

    @Override
    public void deleteMetadata(List<Long> resourceIds) {
        if (resourceIds == null || resourceIds.isEmpty()) {
            return;
        }
        String csv = resourceIds.stream()
                .map(String::valueOf)
                .collect(Collectors.joining(","));
        try {
            restClient.delete()
                    .uri("/songs?id=" + csv)
                    .retrieve()
                    .toBodilessEntity();
        } catch (RestClientException e) {
            log.error("Failed to delete metadata for resource IDs={}: {}", resourceIds, e.getMessage());
            throw new SongServiceException("Song Service rejected metadata deletion for IDs=" + csv, e);
        }
    }

    /** Request body sent to {@code POST /songs}. */
    private record CreateRequest(Long id, String name, String artist, String album,
                                 String duration, String year) {
    }
}
