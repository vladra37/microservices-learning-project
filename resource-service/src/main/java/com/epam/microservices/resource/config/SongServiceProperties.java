package com.epam.microservices.resource.config;

import java.time.Duration;
import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * External configuration for the Song Service HTTP connection. Defaults are intentionally short so
 * that a missing Song Service fails fast rather than holding a database transaction open.
 */
@ConfigurationProperties("song-service")
public record SongServiceProperties(
        String baseUrl,
        Duration connectTimeout,
        Duration readTimeout) {

    private static final Duration DEFAULT_CONNECT_TIMEOUT = Duration.ofSeconds(2);
    private static final Duration DEFAULT_READ_TIMEOUT    = Duration.ofSeconds(5);

    public SongServiceProperties {
        if (connectTimeout == null) connectTimeout = DEFAULT_CONNECT_TIMEOUT;
        if (readTimeout    == null) readTimeout    = DEFAULT_READ_TIMEOUT;
    }
}
