package com.drobe.backend.media;

public record StoredFile(
        String storagePath,
        String contentType
) {
}
