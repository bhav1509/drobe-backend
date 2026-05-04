package com.drobe.backend.media;

public record BackgroundRemovalResult(
        byte[] content,
        String contentType,
        MediaProcessingStatus status
) {
    public static BackgroundRemovalResult skipped() {
        return new BackgroundRemovalResult(null, null, MediaProcessingStatus.SKIPPED);
    }
}
