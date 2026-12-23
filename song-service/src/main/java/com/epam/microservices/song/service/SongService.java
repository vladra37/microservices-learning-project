package com.epam.microservices.song.service;

import com.epam.microservices.song.dto.SongRequest;
import com.epam.microservices.song.dto.SongResponse;
import com.epam.microservices.song.entity.Song;
import com.epam.microservices.song.exception.SongAlreadyExistsException;
import com.epam.microservices.song.exception.SongNotFoundException;
import com.epam.microservices.song.repository.SongRepository;
import java.util.List;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Song metadata use cases. Metadata is identified by the Resource ID supplied by the caller. */
@Service
public class SongService {

    private final SongRepository songRepository;

    public SongService(SongRepository songRepository) {
        this.songRepository = songRepository;
    }

    /**
     * Stores metadata under the supplied resource ID. The existence of the resource itself is not
     * verified, so standalone metadata records are allowed.
     *
     * @throws SongAlreadyExistsException if metadata for the ID already exists
     */
    @Transactional
    public Long create(SongRequest request) {
        if (songRepository.existsById(request.id())) {
            throw new SongAlreadyExistsException(request.id());
        }
        try {
            return songRepository.save(SongMapper.toEntity(request)).getId();
        } catch (DataIntegrityViolationException e) {
            // Another request inserted the same ID between the check and the save.
            throw new SongAlreadyExistsException(request.id());
        }
    }

    /**
     * @throws SongNotFoundException if no metadata exists for the ID
     */
    @Transactional(readOnly = true)
    public SongResponse findById(String rawId) {
        Long id = IdParser.parse(rawId);
        Song song = songRepository.findById(id).orElseThrow(() -> new SongNotFoundException(id));
        return SongMapper.toResponse(song);
    }

    /**
     * Deletes the metadata records listed in the comma-separated ID list. IDs without a record are
     * ignored.
     *
     * @return IDs that were actually deleted, in input order
     */
    @Transactional
    public List<Long> deleteByCsv(String csv) {
        List<Long> existingIds = CsvIdParser.parse(csv).stream()
                .filter(songRepository::existsById)
                .toList();
        songRepository.deleteAllById(existingIds);
        return existingIds;
    }
}
