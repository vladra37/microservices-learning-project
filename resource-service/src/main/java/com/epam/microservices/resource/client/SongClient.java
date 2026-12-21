package com.epam.microservices.resource.client;

import java.util.List;

/**
 * Synchronous access to the Song Service. Calls happen inside the Resource Service transaction, so
 * a failure reported here rolls back the resource change that triggered it.
 */
public interface SongClient {

    /**
     * Stores the metadata of the uploaded resource under the same ID.
     *
     * @throws RuntimeException if the Song Service is unreachable or rejects the request
     */
    void createMetadata(Long resourceId);

    /**
     * Deletes the metadata of the removed resources.
     *
     * @throws RuntimeException if the Song Service is unreachable or rejects the request
     */
    void deleteMetadata(List<Long> resourceIds);
}
