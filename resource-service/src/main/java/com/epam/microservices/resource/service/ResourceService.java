package com.epam.microservices.resource.service;

import com.epam.microservices.resource.client.SongClient;
import com.epam.microservices.resource.entity.Resource;
import com.epam.microservices.resource.exception.InvalidResourceFormatException;
import com.epam.microservices.resource.exception.ResourceNotFoundException;
import com.epam.microservices.resource.metadata.Mp3MetadataExtractor;
import com.epam.microservices.resource.metadata.SongMetadata;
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
    private final Mp3MetadataExtractor mp3MetadataExtractor;
    private final SongClient songClient;

    public ResourceService(ResourceRepository resourceRepository,
                           Mp3MetadataExtractor mp3MetadataExtractor,
                           SongClient songClient) {
        this.resourceRepository   = resourceRepository;
        this.mp3MetadataExtractor = mp3MetadataExtractor;
        this.songClient           = songClient;
    }

    /**
     * Validates and stores the MP3 data, then registers its metadata with the Song Service under
     * the same ID. Metadata extraction runs before the database write so that an unparseable file
     * never creates a resource row. The Song Service is called last; its failure rolls back the
     * stored resource.
     *
     * @return the generated resource ID
     * @throws InvalidResourceFormatException if the upload carries no data, is not parseable as
     *                                        MP3, or is missing required tags
     */
    @Transactional
    public Long create(byte[] data) {
        if (data == null || data.length == 0) {
            throw InvalidResourceFormatException.emptyBody();
        }
        SongMetadata metadata = mp3MetadataExtractor.extract(data);
        // Flushed so that the generated ID is available for the Song Service call.
        Long id = resourceRepository.saveAndFlush(new Resource(data)).getId();
        songClient.createMetadata(id, metadata);
        return id;
    }

    /**
     * @return the stored MP3 data, read inside the transaction because the entity loads it lazily
     * @throws ResourceNotFoundException if no resource exists for the ID
     */
    @Transactional(readOnly = true)
    public byte[] findById(String rawId) {
        Long id = IdParser.parse(rawId);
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
