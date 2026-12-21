package com.epam.microservices.resource.controller;

import com.epam.microservices.resource.dto.DeletedIdsResponse;
import com.epam.microservices.resource.dto.ResourceIdResponse;
import com.epam.microservices.resource.service.IdParser;
import com.epam.microservices.resource.service.ResourceService;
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

/**
 * MP3 resource endpoints. The content type is declared per mapping because the download returns
 * binary audio while every other response, including every error, is JSON.
 */
@RestController
@RequestMapping("/resources")
public class ResourceController {

    private static final String AUDIO_MPEG_VALUE = "audio/mpeg";

    private final ResourceService resourceService;

    public ResourceController(ResourceService resourceService) {
        this.resourceService = resourceService;
    }

    /**
     * Accepting only {@code audio/mpeg} lets Spring reject any other content type before the body is
     * read; the advice reports that rejection as the 400 required by the API contract. The body is
     * not required at this level so that an empty upload is reported by the service as an unusable
     * file rather than as an unreadable request.
     */
    @PostMapping(consumes = AUDIO_MPEG_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<ResourceIdResponse> upload(@RequestBody(required = false) byte[] data) {
        return ResponseEntity.ok(new ResourceIdResponse(resourceService.create(data)));
    }

    /**
     * The ID is bound as text so that values rejected by the API contract, such as {@code 0} or
     * {@code -1}, report the same message as values that are not numbers at all.
     */
    @GetMapping("/{id}")
    public ResponseEntity<byte[]> download(@PathVariable String id) {
        byte[] data = resourceService.findById(IdParser.parse(id));
        return ResponseEntity.ok()
                .contentType(MediaType.parseMediaType(AUDIO_MPEG_VALUE))
                .contentLength(data.length)
                .body(data);
    }

    /**
     * A missing {@code id} parameter is treated as an empty list, which the CSV parser rejects the
     * same way as any other unusable value.
     */
    @DeleteMapping(produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<DeletedIdsResponse> delete(
            @RequestParam(name = "id", required = false, defaultValue = "") String ids) {
        return ResponseEntity.ok(new DeletedIdsResponse(resourceService.deleteByCsv(ids)));
    }
}
