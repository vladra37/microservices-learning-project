package com.epam.microservices.resource.exception;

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
        String reported = contentType == null || contentType.isBlank() ? "unknown" : contentType;
        return new InvalidResourceFormatException(
                "Invalid file format: " + reported + ". Only MP3 files are allowed");
    }

    public static InvalidResourceFormatException emptyBody() {
        return new InvalidResourceFormatException("Uploaded file is empty. Only MP3 files are allowed");
    }
}
