package com.epam.microservices.resource.client;

import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

/**
 * Placeholder client that records the intended calls without contacting the Song Service. It keeps
 * the upload and delete flows complete until the HTTP client is implemented.
 */
@Component
public class NoOpSongClient implements SongClient {

    private static final Logger log = LoggerFactory.getLogger(NoOpSongClient.class);

    @Override
    public void createMetadata(Long resourceId) {
        log.debug("Skipped metadata creation for resource ID={}", resourceId);
    }

    @Override
    public void deleteMetadata(List<Long> resourceIds) {
        log.debug("Skipped metadata deletion for resource IDs={}", resourceIds);
    }
}
