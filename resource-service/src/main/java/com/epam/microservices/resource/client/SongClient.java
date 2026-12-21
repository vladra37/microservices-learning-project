package com.epam.microservices.resource.client;

import com.epam.microservices.resource.metadata.SongMetadata;
import java.util.List;

/**
 * Synchronous access to the Song Service. Calls happen inside the Resource Service transaction, so
 * a failure reported here rolls back the resource change that triggered it.
 */
public interface SongClient {

    /**
     * Stores the metadata of the uploaded resource under the same ID.
     *
     * @throws com.epam.microservices.resource.exception.SongServiceException if the Song Service is
     *                                                                         unreachable or rejects
     *                                                                         the request
     */
    void createMetadata(Long resourceId, SongMetadata metadata);

    /**
     * Deletes the metadata of the removed resources.
     *
     * @throws com.epam.microservices.resource.exception.SongServiceException if the Song Service is
     *                                                                         unreachable or rejects
     *                                                                         the request
     */
    void deleteMetadata(List<Long> resourceIds);
}
