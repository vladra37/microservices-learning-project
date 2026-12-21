package com.epam.microservices.resource.metadata;

import com.epam.microservices.resource.exception.InvalidResourceFormatException;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import org.apache.tika.metadata.Metadata;
import org.apache.tika.metadata.TikaCoreProperties;
import org.apache.tika.metadata.XMPDM;
import org.apache.tika.parser.ParseContext;
import org.apache.tika.parser.mp3.Mp3Parser;
import org.apache.tika.io.TikaInputStream;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import org.xml.sax.SAXException;
import org.xml.sax.helpers.DefaultHandler;

/**
 * Reads the ID3 tags embedded in an MP3 file and converts them to a {@link SongMetadata} record.
 * Only the duration is derived: it is taken from the parsed audio frames and formatted as
 * {@code mm:ss}. All other tag values travel to the Song Service verbatim.
 */
@Component
public class Mp3MetadataExtractor {

    private static final Logger log = LoggerFactory.getLogger(Mp3MetadataExtractor.class);

    /**
     * Parses {@code data} as an MP3 file and returns its embedded song tags.
     *
     * @throws InvalidResourceFormatException if the bytes are not parseable MP3 audio or if any of
     *                                        the five required tags is absent
     */
    public SongMetadata extract(byte[] data) {
        Metadata md = new Metadata();
        try {
            new Mp3Parser().parse(
                    TikaInputStream.get(data),
                    new DefaultHandler(),
                    md,
                    new ParseContext());
        } catch (IOException | SAXException | org.apache.tika.exception.TikaException e) {
            log.debug("Failed to parse MP3 data: {}", e.getMessage());
            throw InvalidResourceFormatException.unreadableMp3();
        }

        String name     = md.get(TikaCoreProperties.TITLE);
        String artist   = md.get(XMPDM.ARTIST);
        String album    = md.get(XMPDM.ALBUM);
        String year     = md.get(XMPDM.RELEASE_DATE);
        String rawDuration = md.get(XMPDM.DURATION);

        List<String> missing = new ArrayList<>();
        if (isBlank(name))        missing.add("name");
        if (isBlank(artist))      missing.add("artist");
        if (isBlank(album))       missing.add("album");
        if (isBlank(year))        missing.add("year");
        if (isBlank(rawDuration)) missing.add("duration");

        if (!missing.isEmpty()) {
            throw InvalidResourceFormatException.missingTags(missing);
        }

        String duration = toDurationString(rawDuration);
        return new SongMetadata(name, artist, album, duration, year);
    }

    private static boolean isBlank(String s) {
        return s == null || s.isBlank();
    }

    /**
     * Formats Tika's duration (seconds as a floating-point string) into {@code mm:ss}.
     * Fractional seconds are truncated, not rounded, so a 7.4-second clip becomes {@code 00:07}.
     */
    private static String toDurationString(String rawSeconds) {
        double totalSeconds;
        try {
            totalSeconds = Double.parseDouble(rawSeconds);
        } catch (NumberFormatException e) {
            log.debug("Unexpected duration value '{}' from Tika", rawSeconds);
            throw InvalidResourceFormatException.unreadableMp3();
        }
        long secs = (long) totalSeconds;
        return String.format("%02d:%02d", secs / 60, secs % 60);
    }
}
