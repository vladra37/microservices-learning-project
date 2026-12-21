package com.epam.microservices.resource.service;

import com.epam.microservices.resource.client.SongClient;
import com.epam.microservices.resource.entity.Resource;
import com.epam.microservices.resource.exception.InvalidResourceFormatException;
import com.epam.microservices.resource.exception.ResourceNotFoundException;
import com.epam.microservices.resource.repository.ResourceRepository;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * MP3 resource use cases. Every change to a resource and the matching Song Service call share one
 * transaction, so a Song Service failure leaves neither service changed.
 */
@Service
public class ResourceService {

    private final ResourceRepository resourceRepository;
    private final SongClient songClient;

    public ResourceService(ResourceRepository resourceRepository, SongClient songClient) {
        this.resourceRepository = resourceRepository;
        this.songClient = songClient;
    }

    /**
     * Stores the MP3 data and registers its metadata with the Song Service under the generated ID.
     * The Song Service is called last and its failure is not caught, so an unreachable or failing
     * Song Service rolls back the stored resource. The identifier it consumed is then lost, which
     * only leaves a gap in the generated sequence.
     *
     * @return the generated resource ID
     * @throws InvalidResourceFormatException if the upload carries no data
     */
    @Transactional
    public Long create(byte[] data) {
        if (data == null || data.length == 0) {
            throw InvalidResourceFormatException.emptyBody();
        }
        // Flushed so that the generated ID is available for the Song Service call.
        Long id = resourceRepository.saveAndFlush(new Resource(data)).getId();
        songClient.createMetadata(id);
        return id;
    }

    /**
     * @return the stored MP3 data, read inside the transaction because the entity loads it lazily
     * @throws ResourceNotFoundException if no resource exists for the ID
     */
    @Transactional(readOnly = true)
    public byte[] findById(Long id) {
        return resourceRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(id))
                .getData();
    }

    /**
     * Deletes the resources listed in the comma-separated ID list and the metadata that belongs to
     * them. IDs without a resource are ignored.
     *
     * @return IDs that were actually deleted, in input order
     */
    @Transactional
    public List<Long> deleteByCsv(String csv) {
        List<Long> existingIds = CsvIdParser.parse(csv).stream()
                .filter(resourceRepository::existsById)
                .toList();
        resourceRepository.deleteAllById(existingIds);
        songClient.deleteMetadata(existingIds);
        return existingIds;
    }
}
