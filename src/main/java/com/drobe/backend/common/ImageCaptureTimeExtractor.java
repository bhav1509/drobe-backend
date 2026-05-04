package com.drobe.backend.common;

import com.drew.imaging.ImageMetadataReader;
import com.drew.metadata.Metadata;
import com.drew.metadata.exif.ExifSubIFDDirectory;
import org.springframework.stereotype.Component;

import java.io.File;
import java.time.Instant;
import java.util.Date;

@Component
public class ImageCaptureTimeExtractor {

    public Instant extractOrNow(File file) {
        try {
            Metadata metadata = ImageMetadataReader.readMetadata(file);
            ExifSubIFDDirectory directory = metadata.getFirstDirectoryOfType(ExifSubIFDDirectory.class);
            if (directory != null) {
                Date date = directory.getDateOriginal();
                if (date != null && date.toInstant().isAfter(Instant.parse("2000-01-01T00:00:00Z"))) {
                    return date.toInstant();
                }
            }
        } catch (Exception ignored) {
        }
        return Instant.now();
    }
}
