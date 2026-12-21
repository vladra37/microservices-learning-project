package com.epam.microservices.resource.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.when;

import com.epam.microservices.resource.client.SongClient;
import com.epam.microservices.resource.entity.Resource;
import com.epam.microservices.resource.metadata.Mp3MetadataExtractor;
import com.epam.microservices.resource.metadata.SongMetadata;
import com.epam.microservices.resource.repository.ResourceRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

/**
 * Verifies that a resource change and the Song Service call share one transaction. The test methods
 * deliberately run without {@code @Transactional}: a surrounding test transaction would hide whether
 * the service committed or rolled back.
 */
@SpringBootTest
class ResourceServiceTransactionTest {

    private static final byte[] MP3_BYTES = {'I', 'D', '3', 3, 0, 0, 0, 0, 0, 0};
    private static final SongMetadata SONG_METADATA =
            new SongMetadata("Test Title", "Test Artist", "Test Album", "00:07", "2025");

    @Autowired
    private ResourceService resourceService;

    @Autowired
    private ResourceRepository resourceRepository;

    @MockitoBean
    private Mp3MetadataExtractor mp3MetadataExtractor;

    @MockitoBean
    private SongClient songClient;

    @BeforeEach
    void setUp() {
        when(mp3MetadataExtractor.extract(any(byte[].class))).thenReturn(SONG_METADATA);
    }

    @Test
    void keepsResourceWhenSongServiceAcceptsMetadata() {
        Long id = resourceService.create(MP3_BYTES);

        try {
            assertThat(resourceRepository.findById(id)).isPresent();
        } finally {
            resourceRepository.deleteById(id);
        }
    }

    @Test
    void discardsResourceWhenSongServiceFailsOnUpload() {
        long storedBefore = resourceRepository.count();
        doThrow(new IllegalStateException("song service is down"))
                .when(songClient).createMetadata(any(Long.class), any(SongMetadata.class));

        assertThatThrownBy(() -> resourceService.create(MP3_BYTES))
                .isInstanceOf(IllegalStateException.class);

        assertThat(resourceRepository.count()).isEqualTo(storedBefore);
    }

    @Test
    void keepsResourceWhenSongServiceFailsOnDelete() {
        Long id = resourceRepository.saveAndFlush(new Resource(MP3_BYTES)).getId();
        doThrow(new IllegalStateException("song service is down"))
                .when(songClient).deleteMetadata(anyList());

        try {
            assertThatThrownBy(() -> resourceService.deleteByCsv(String.valueOf(id)))
                    .isInstanceOf(IllegalStateException.class);

            assertThat(resourceRepository.findById(id)).isPresent();
        } finally {
            resourceRepository.deleteById(id);
        }
    }
}
