package com.epam.microservices.song.repository;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.epam.microservices.song.entity.Song;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase.Replace;
import org.springframework.boot.jpa.test.autoconfigure.TestEntityManager;
import org.springframework.dao.DataIntegrityViolationException;

@DataJpaTest
@AutoConfigureTestDatabase(replace = Replace.NONE)
class SongRepositoryTest {

    @Autowired
    private SongRepository songRepository;

    @Autowired
    private TestEntityManager entityManager;

    @Test
    void savesSongWithExternallyProvidedId() {
        Song saved = songRepository.save(
                new Song(900_001L, "We are the champions", "Queen", "News of the world", "02:59", "1977"));
        entityManager.flush();
        entityManager.clear();

        assertThat(saved.getId()).isEqualTo(900_001L);

        Song found = songRepository.findById(900_001L).orElseThrow();
        assertThat(found.getId()).isEqualTo(900_001L);
        assertThat(found.getName()).isEqualTo("We are the champions");
        assertThat(found.getArtist()).isEqualTo("Queen");
        assertThat(found.getAlbum()).isEqualTo("News of the world");
        assertThat(found.getDuration()).isEqualTo("02:59");
        assertThat(found.getYear()).isEqualTo("1977");
    }

    @Test
    void findByIdReturnsEmptyForUnknownId() {
        Optional<Song> found = songRepository.findById(900_002L);

        assertThat(found).isEmpty();
    }

    @Test
    void deleteByIdRemovesSong() {
        songRepository.save(new Song(900_003L, "Test Title", "Test Artist", "Test Album", "00:07", "2025"));
        entityManager.flush();

        songRepository.deleteById(900_003L);
        entityManager.flush();

        assertThat(songRepository.existsById(900_003L)).isFalse();
    }

    @Test
    void rejectsNullRequiredField() {
        Song withoutName = new Song(900_004L, null, "Test Artist", "Test Album", "00:07", "2025");

        assertThatThrownBy(() -> songRepository.saveAndFlush(withoutName))
                .isInstanceOf(DataIntegrityViolationException.class);
    }
}
