package com.epam.microservices.resource.repository;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.epam.microservices.resource.entity.Resource;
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
class ResourceRepositoryTest {

    private static final byte[] MP3_BYTES = {'I', 'D', '3', 3, 0, 0, 0, 0, 0, 0};

    @Autowired
    private ResourceRepository resourceRepository;

    @Autowired
    private TestEntityManager entityManager;

    @Test
    void savesResourceAndGeneratesId() {
        Resource saved = resourceRepository.save(new Resource(MP3_BYTES));
        entityManager.flush();

        assertThat(saved.getId()).isNotNull().isPositive();
    }

    @Test
    void findByIdReturnsStoredBytes() {
        Long id = resourceRepository.save(new Resource(MP3_BYTES)).getId();
        entityManager.flush();
        entityManager.clear();

        Resource found = resourceRepository.findById(id).orElseThrow();

        assertThat(found.getId()).isEqualTo(id);
        assertThat(found.getData()).isEqualTo(MP3_BYTES);
    }

    @Test
    void findByIdReturnsEmptyForUnknownId() {
        Optional<Resource> found = resourceRepository.findById(900_001L);

        assertThat(found).isEmpty();
    }

    @Test
    void deleteByIdRemovesResource() {
        Long id = resourceRepository.save(new Resource(MP3_BYTES)).getId();
        entityManager.flush();

        resourceRepository.deleteById(id);
        entityManager.flush();

        assertThat(resourceRepository.existsById(id)).isFalse();
    }

    @Test
    void rejectsNullData() {
        Resource withoutData = new Resource(null);

        assertThatThrownBy(() -> resourceRepository.saveAndFlush(withoutData))
                .isInstanceOf(DataIntegrityViolationException.class);
    }
}
