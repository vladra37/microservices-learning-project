package com.epam.microservices.song.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import com.epam.microservices.song.dto.SongRequest;
import com.epam.microservices.song.dto.SongResponse;
import com.epam.microservices.song.entity.Song;
import com.epam.microservices.song.exception.InvalidIdCsvException;
import com.epam.microservices.song.exception.InvalidIdException;
import com.epam.microservices.song.exception.SongAlreadyExistsException;
import com.epam.microservices.song.exception.SongNotFoundException;
import com.epam.microservices.song.repository.SongRepository;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.dao.DataIntegrityViolationException;

@ExtendWith(MockitoExtension.class)
class SongServiceTest {

    private static final SongRequest REQUEST =
            new SongRequest(1L, "We are the champions", "Queen", "News of the world", "02:59", "1977");

    @Mock
    private SongRepository songRepository;

    @InjectMocks
    private SongService songService;

    @Test
    void createsMetadataUnderProvidedResourceId() {
        when(songRepository.existsById(1L)).thenReturn(false);
        when(songRepository.save(any(Song.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Long id = songService.create(REQUEST);

        assertThat(id).isEqualTo(1L);
        ArgumentCaptor<Song> saved = ArgumentCaptor.forClass(Song.class);
        verify(songRepository).save(saved.capture());
        assertThat(saved.getValue().getId()).isEqualTo(1L);
        assertThat(saved.getValue().getName()).isEqualTo("We are the champions");
        assertThat(saved.getValue().getArtist()).isEqualTo("Queen");
        assertThat(saved.getValue().getAlbum()).isEqualTo("News of the world");
        assertThat(saved.getValue().getDuration()).isEqualTo("02:59");
        assertThat(saved.getValue().getYear()).isEqualTo("1977");
    }

    @Test
    void rejectsDuplicateMetadataId() {
        when(songRepository.existsById(1L)).thenReturn(true);

        assertThatThrownBy(() -> songService.create(REQUEST))
                .isInstanceOf(SongAlreadyExistsException.class)
                .hasMessage("Metadata for resource ID=1 already exists");
        verify(songRepository, never()).save(any(Song.class));
    }

    @Test
    void translatesConcurrentInsertIntoAlreadyExists() {
        when(songRepository.existsById(1L)).thenReturn(false);
        when(songRepository.save(any(Song.class))).thenThrow(new DataIntegrityViolationException("duplicate key"));

        assertThatThrownBy(() -> songService.create(REQUEST))
                .isInstanceOf(SongAlreadyExistsException.class)
                .hasMessage("Metadata for resource ID=1 already exists");
    }

    @Test
    void returnsExistingMetadata() {
        when(songRepository.findById(1L)).thenReturn(Optional.of(
                new Song(1L, "Test Title", "Test Artist", "Test Album", "00:07", "2025")));

        SongResponse response = songService.findById("1");

        assertThat(response)
                .isEqualTo(new SongResponse(1L, "Test Title", "Test Artist", "Test Album", "00:07", "2025"));
    }

    @Test
    void failsWhenMetadataIsMissing() {
        when(songRepository.findById(99_999L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> songService.findById("99999"))
                .isInstanceOf(SongNotFoundException.class)
                .hasMessage("Song metadata for ID=99999 not found");
    }

    @Test
    void rejectsInvalidId() {
        assertThatThrownBy(() -> songService.findById("ABC"))
                .isInstanceOf(InvalidIdException.class);

        verifyNoInteractions(songRepository);
    }

    @Test
    void deletesOnlyExistingMetadata() {
        when(songRepository.existsById(1L)).thenReturn(true);
        when(songRepository.existsById(101L)).thenReturn(false);
        when(songRepository.existsById(102L)).thenReturn(false);

        List<Long> deleted = songService.deleteByCsv("1,101,102");

        assertThat(deleted).containsExactly(1L);
        verify(songRepository).deleteAllById(List.of(1L));
    }

    @Test
    void returnsEmptyListWhenNothingExists() {
        when(songRepository.existsById(99_999L)).thenReturn(false);

        List<Long> deleted = songService.deleteByCsv("99999");

        assertThat(deleted).isEmpty();
        verify(songRepository).deleteAllById(List.of());
    }

    @Test
    void rejectsInvalidCsvBeforeTouchingTheRepository() {
        assertThatThrownBy(() -> songService.deleteByCsv("1,2,3,4,V"))
                .isInstanceOf(InvalidIdCsvException.class)
                .hasMessage("Invalid ID format: 'V'. Only positive integers are allowed");

        verify(songRepository, never()).existsById(anyLong());
        verify(songRepository, never()).deleteAllById(any());
    }
}
