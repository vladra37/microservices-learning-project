package com.epam.microservices.song.controller;

import com.epam.microservices.song.dto.DeletedIdsResponse;
import com.epam.microservices.song.dto.SongIdResponse;
import com.epam.microservices.song.dto.SongRequest;
import com.epam.microservices.song.dto.SongResponse;
import com.epam.microservices.song.service.IdParser;
import com.epam.microservices.song.service.SongService;
import jakarta.validation.Valid;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/** Song metadata endpoints. */
@RestController
@RequestMapping(path = "/songs", produces = MediaType.APPLICATION_JSON_VALUE)
public class SongController {

    private final SongService songService;

    public SongController(SongService songService) {
        this.songService = songService;
    }

    @PostMapping(consumes = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<SongIdResponse> create(@Valid @RequestBody SongRequest request) {
        return ResponseEntity.ok(new SongIdResponse(songService.create(request)));
    }

    /**
     * The ID is bound as text so that values rejected by the API contract, such as {@code 0} or
     * {@code -1}, report the same message as values that are not numbers at all.
     */
    @GetMapping("/{id}")
    public ResponseEntity<SongResponse> get(@PathVariable String id) {
        return ResponseEntity.ok(songService.findById(IdParser.parse(id)));
    }

    /**
     * A missing {@code id} parameter is treated as an empty list, which the CSV parser rejects the
     * same way as any other unusable value.
     */
    @DeleteMapping
    public ResponseEntity<DeletedIdsResponse> delete(
            @RequestParam(name = "id", required = false, defaultValue = "") String ids) {
        return ResponseEntity.ok(new DeletedIdsResponse(songService.deleteByCsv(ids)));
    }
}
