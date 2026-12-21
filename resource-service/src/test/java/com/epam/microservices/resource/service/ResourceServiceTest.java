package com.epam.microservices.resource.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.inOrder;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import com.epam.microservices.resource.client.SongClient;
import com.epam.microservices.resource.entity.Resource;
import com.epam.microservices.resource.exception.InvalidIdCsvException;
import com.epam.microservices.resource.exception.InvalidResourceFormatException;
import com.epam.microservices.resource.exception.ResourceNotFoundException;
import com.epam.microservices.resource.repository.ResourceRepository;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InOrder;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class ResourceServiceTest {

    private static final byte[] MP3_BYTES = {'I', 'D', '3', 3, 0, 0, 0, 0, 0, 0};
    private static final Long GENERATED_ID = 42L;

    @Mock
    private ResourceRepository resourceRepository;

    @Mock
    private SongClient songClient;

    @InjectMocks
    private ResourceService resourceService;

    @Test
    void storesDataAndReturnsGeneratedId() {
        givenSaveAssignsId();

        Long id = resourceService.create(MP3_BYTES);

        assertThat(id).isEqualTo(GENERATED_ID);
        ArgumentCaptor<Resource> saved = ArgumentCaptor.forClass(Resource.class);
        verify(resourceRepository).saveAndFlush(saved.capture());
        assertThat(saved.getValue().getData()).isEqualTo(MP3_BYTES);
    }

    @Test
    void registersMetadataUnderGeneratedIdAfterStoringData() {
        givenSaveAssignsId();

        resourceService.create(MP3_BYTES);

        InOrder order = inOrder(resourceRepository, songClient);
        order.verify(resourceRepository).saveAndFlush(any(Resource.class));
        order.verify(songClient).createMetadata(GENERATED_ID);
    }

    @Test
    void propagatesSongServiceFailureOnUpload() {
        givenSaveAssignsId();
        doThrow(new IllegalStateException("song service is down"))
                .when(songClient).createMetadata(GENERATED_ID);

        assertThatThrownBy(() -> resourceService.create(MP3_BYTES))
                .isInstanceOf(IllegalStateException.class);
    }

    @Test
    void rejectsUploadWithoutData() {
        assertThatThrownBy(() -> resourceService.create(new byte[0]))
                .isInstanceOf(InvalidResourceFormatException.class)
                .hasMessage("Uploaded file is empty. Only MP3 files are allowed");

        verifyNoInteractions(resourceRepository, songClient);
    }

    @Test
    void rejectsUploadWithoutBody() {
        assertThatThrownBy(() -> resourceService.create(null))
                .isInstanceOf(InvalidResourceFormatException.class);

        verifyNoInteractions(resourceRepository, songClient);
    }

    @Test
    void returnsStoredData() {
        Resource stored = new Resource(MP3_BYTES);
        stored.setId(GENERATED_ID);
        when(resourceRepository.findById(GENERATED_ID)).thenReturn(Optional.of(stored));

        assertThat(resourceService.findById(GENERATED_ID)).isEqualTo(MP3_BYTES);
    }

    @Test
    void reportsMissingResource() {
        when(resourceRepository.findById(99_999L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> resourceService.findById(99_999L))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessage("Resource with ID=99999 not found");
    }

    @Test
    void deletesOnlyExistingResources() {
        when(resourceRepository.existsById(1L)).thenReturn(true);
        when(resourceRepository.existsById(101L)).thenReturn(false);
        when(resourceRepository.existsById(102L)).thenReturn(false);

        List<Long> deletedIds = resourceService.deleteByCsv("1,101,102");

        assertThat(deletedIds).containsExactly(1L);
        verify(resourceRepository).deleteAllById(List.of(1L));
    }

    @Test
    void deletesMetadataOfRemovedResources() {
        when(resourceRepository.existsById(anyLong())).thenReturn(true);

        resourceService.deleteByCsv("2,1");

        InOrder order = inOrder(resourceRepository, songClient);
        order.verify(resourceRepository).deleteAllById(List.of(2L, 1L));
        order.verify(songClient).deleteMetadata(List.of(2L, 1L));
    }

    @Test
    void propagatesSongServiceFailureOnDelete() {
        when(resourceRepository.existsById(1L)).thenReturn(true);
        doThrow(new IllegalStateException("song service is down"))
                .when(songClient).deleteMetadata(List.of(1L));

        assertThatThrownBy(() -> resourceService.deleteByCsv("1"))
                .isInstanceOf(IllegalStateException.class);
    }

    @Test
    void rejectsInvalidCsvBeforeTouchingTheRepository() {
        assertThatThrownBy(() -> resourceService.deleteByCsv("1,2,3,4,V"))
                .isInstanceOf(InvalidIdCsvException.class)
                .hasMessage("Invalid ID format: 'V'. Only positive integers are allowed");

        verify(resourceRepository, never()).deleteAllById(any());
        verifyNoInteractions(songClient);
    }

    private void givenSaveAssignsId() {
        when(resourceRepository.saveAndFlush(any(Resource.class))).thenAnswer(invocation -> {
            Resource resource = invocation.getArgument(0);
            resource.setId(GENERATED_ID);
            return resource;
        });
    }
}
