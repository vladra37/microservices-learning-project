package com.epam.microservices.resource.exception;

import java.util.List;

/** Thrown when an upload is not usable as an MP3 file, for example a wrong content type. */
public class InvalidResourceFormatException extends RuntimeException {

    private InvalidResourceFormatException(String message) {
        super(message);
    }

    /**
     * @param contentType the content type sent by the caller, or {@code null} if the request carried
     *                    no usable {@code Content-Type} header
     */
    public static InvalidResourceFormatException unsupportedContentType(String contentType) {
        return withDetail(contentType == null || contentType.isBlank() ? "unknown" : contentType);
    }

    public static InvalidResourceFormatException emptyBody() {
        return new InvalidResourceFormatException("Uploaded file is empty. Only MP3 files are allowed");
    }

    /** The body could not be parsed as MP3 audio at all. */
    public static InvalidResourceFormatException unreadableMp3() {
        return withDetail("unreadable MP3 data");
    }

    /**
     * The body is MP3 audio, but tags the Song Service requires are absent.
     *
     * @param tags names of the missing tags, in a stable order
     */
    public static InvalidResourceFormatException missingTags(List<String> tags) {
        return withDetail("missing tags: " + String.join(", ", tags));
    }

    /** Every variant reports the wording the API specification defines for a rejected upload. */
    private static InvalidResourceFormatException withDetail(String detail) {
        return new InvalidResourceFormatException(
                "Invalid file format: " + detail + ". Only MP3 files are allowed");
    }
}
