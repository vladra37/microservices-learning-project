package com.epam.microservices.resource.metadata;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.epam.microservices.resource.exception.InvalidResourceFormatException;
import java.io.IOException;
import java.io.InputStream;
import org.junit.jupiter.api.Test;

class Mp3MetadataExtractorTest {

    private final Mp3MetadataExtractor extractor = new Mp3MetadataExtractor();

    @Test
    void extractsAllTagsFromValidSample() throws IOException {
        byte[] mp3 = loadResource("/valid-sample-with-required-tags.mp3");

        SongMetadata metadata = extractor.extract(mp3);

        assertThat(metadata.name()).isEqualTo("Test Title");
        assertThat(metadata.artist()).isEqualTo("Test Artist");
        assertThat(metadata.album()).isEqualTo("Test Album");
        assertThat(metadata.year()).isEqualTo("2025");
        assertThat(metadata.duration()).isEqualTo("00:07");
    }

    @Test
    void throwsForMissingTagsSample() throws IOException {
        byte[] mp3 = loadResource("/invalid-sample-with-missed-tags.mp3");

        assertThatThrownBy(() -> extractor.extract(mp3))
                .isInstanceOf(InvalidResourceFormatException.class)
                .hasMessageContaining("Invalid file format:")
                .hasMessageContaining("Only MP3 files are allowed");
    }

    @Test
    void throwsForNonMp3Bytes() {
        byte[] notMp3 = new byte[]{0x25, 0x50, 0x44, 0x46, 0x2D}; // %PDF-

        assertThatThrownBy(() -> extractor.extract(notMp3))
                .isInstanceOf(InvalidResourceFormatException.class)
                .hasMessageContaining("Invalid file format:");
    }

    private static byte[] loadResource(String path) throws IOException {
        try (InputStream is = Mp3MetadataExtractorTest.class.getResourceAsStream(path)) {
            assertThat(is).as("test resource " + path).isNotNull();
            return is.readAllBytes();
        }
    }
}
